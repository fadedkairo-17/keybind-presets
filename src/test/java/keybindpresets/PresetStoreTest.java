package keybindpresets;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PresetStoreTest {
	@TempDir
	Path dir;
	Path file;

	static final Map<String, String> PVP = Map.of("key.jump", "key.keyboard.space", "key.sneak", "key.keyboard.left.shift");
	static final Map<String, String> BUILD = Map.of("key.jump", "key.keyboard.j", "key.sneak", "key.keyboard.c");

	@BeforeEach
	void setUp() {
		file = dir.resolve("config").resolve("keybindpresets.json");
	}

	@Test
	void firstRunBacksUpCurrentKeysAsOriginal() {
		PresetStore store = PresetStore.load(file, PVP);
		assertEquals(List.of("Original"), store.names());
		assertEquals("Original", store.active());
		assertEquals(PVP, store.keys("Original"));
		assertTrue(Files.exists(file));
	}

	@Test
	void laterRunsDoNotTouchTheBackup() {
		PresetStore.load(file, PVP);
		PresetStore again = PresetStore.load(file, BUILD);
		assertEquals(PVP, again.keys("Original"));
	}

	@Test
	void deletedOriginalStaysDeleted() {
		PresetStore.load(file, PVP).delete("Original");
		PresetStore again = PresetStore.load(file, PVP);
		assertEquals(List.of(), again.names());
		assertNull(again.active());
	}

	@Test
	void savedPresetsSurviveARestartInOrder() {
		PresetStore store = PresetStore.load(file, PVP);
		store.create("Zed", BUILD);
		store.create("Alpha", PVP);
		PresetStore again = PresetStore.load(file, PVP);
		assertEquals(List.of("Original", "Zed", "Alpha"), again.names());
		assertEquals(BUILD, again.keys("Zed"));
		assertEquals("Alpha", again.active());
	}

	@Test
	void savedPresetIsACopy() {
		Map<String, String> live = new java.util.HashMap<>(PVP);
		PresetStore store = PresetStore.load(file, PVP);
		store.create("Mine", live);
		live.put("key.jump", "key.keyboard.x");
		assertEquals("key.keyboard.space", store.keys("Mine").get("key.jump"));
	}

	@Test
	void rejectsBlankLongAndDuplicateNames() {
		PresetStore store = PresetStore.load(file, PVP);
		assertEquals(PresetStore.NameProblem.EMPTY, store.checkName("   ", null));
		assertEquals(PresetStore.NameProblem.TOO_LONG, store.checkName("x".repeat(PresetStore.MAX_NAME_LENGTH + 1), null));
		assertEquals(PresetStore.NameProblem.TAKEN, store.checkName(" original ", null));
		assertNull(store.checkName("PvP", null));
		assertThrows(IllegalArgumentException.class, () -> store.create("ORIGINAL", BUILD));
		assertEquals(PVP, store.keys("Original"));
	}

	@Test
	void renameKeepsPositionKeysAndActive() {
		PresetStore store = PresetStore.load(file, PVP);
		store.create("B", BUILD);
		store.setActive("Original");
		store.rename("Original", "Main");
		assertEquals(List.of("Main", "B"), store.names());
		assertEquals("Main", store.active());
		assertEquals(PVP, store.keys("Main"));
	}

	@Test
	void renameCanChangeOnlyTheCapitals() {
		PresetStore store = PresetStore.load(file, PVP);
		assertNull(store.checkName("ORIGINAL", "Original"));
		store.rename("Original", "ORIGINAL");
		assertEquals(List.of("ORIGINAL"), store.names());
	}

	@Test
	void deletingAnotherPresetKeepsTheActiveOne() {
		PresetStore store = PresetStore.load(file, PVP);
		store.create("B", BUILD);
		store.delete("Original");
		assertEquals("B", store.active());
		store.delete("B");
		assertNull(store.active());
	}

	@Test
	void overwriteReplacesKeysButKeepsKeysOfModsNotLoadedNow() {
		PresetStore store = PresetStore.load(file, Map.of("key.jump", "key.keyboard.space", "key.othermod.zoom", "key.keyboard.z"));
		store.overwrite("Original", Map.of("key.jump", "key.keyboard.j"));
		assertEquals(Map.of("key.jump", "key.keyboard.j", "key.othermod.zoom", "key.keyboard.z"), store.keys("Original"));
		assertEquals("Original", store.active());
	}

	@Test
	void changedOnlyWhenAKeyThePresetKnowsIsDifferent() {
		PresetStore store = PresetStore.load(file, PVP);
		assertFalse(store.isChanged(PVP));
		assertTrue(store.isChanged(BUILD));
		Map<String, String> withNewMod = new java.util.HashMap<>(PVP);
		withNewMod.put("key.newmod.open", "key.keyboard.o");
		assertFalse(store.isChanged(withNewMod));
		store.delete("Original");
		assertFalse(store.isChanged(PVP));
	}

	@Test
	void brokenFileIsKeptAsideNotErased() throws Exception {
		Files.createDirectories(file.getParent());
		Files.writeString(file, "{ this is not json");
		PresetStore store = PresetStore.load(file, PVP);
		assertEquals(List.of("Original"), store.names());
		try (var files = Files.list(file.getParent())) {
			Path kept = files.filter(p -> p.getFileName().toString().contains("broken")).findFirst().orElseThrow();
			assertEquals("{ this is not json", Files.readString(kept));
		}
	}

	@Test
	void handEditedFileWithNullsOrMissingPartsStillLoads() throws Exception {
		Files.createDirectories(file.getParent());
		Files.writeString(file, "{\"active\":\"Gone\",\"presets\":{\"A\":{\"key.jump\":null,\"key.sneak\":\"key.keyboard.c\"},\"B\":null}}");
		PresetStore store = PresetStore.load(file, PVP);
		assertEquals(List.of("A"), store.names());
		assertEquals(Map.of("key.sneak", "key.keyboard.c"), store.keys("A"));
		assertNull(store.active());
	}
}
