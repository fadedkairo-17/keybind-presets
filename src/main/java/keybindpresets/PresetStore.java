package keybindpresets;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;

/**
 * The saved presets and the file they live in. Knows nothing about Minecraft: a preset is a map from
 * a keybind's name ("key.jump") to the key it is bound to ("key.keyboard.space").
 */
public final class PresetStore {
	public static final int MAX_NAME_LENGTH = 32;
	public static final String BACKUP_NAME = "Original";

	public enum NameProblem {
		EMPTY, TOO_LONG, TAKEN
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	private static final class SaveFile {
		@Nullable String active;
		@Nullable Map<String, Map<String, String>> presets;
	}

	private final Path file;
	private final Map<String, Map<String, String>> presets = new LinkedHashMap<>();
	@Nullable
	private String active;

	private PresetStore(Path file) {
		this.file = file;
	}

	/** Reads the file, or on the first run creates it with a backup of the current keys. */
	public static PresetStore load(Path file, Map<String, String> currentKeys) {
		PresetStore store = new PresetStore(file);
		if (Files.exists(file)) {
			try {
				store.read();
				return store;
			} catch (JsonParseException e) {
				store.setBrokenFileAside();
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		}
		store.create(BACKUP_NAME, currentKeys);
		return store;
	}

	public List<String> names() {
		return List.copyOf(presets.keySet());
	}

	public Map<String, String> keys(String name) {
		return Map.copyOf(require(name));
	}

	/** The preset last switched to, or null if there is none. */
	@Nullable
	public String active() {
		return active;
	}

	public void setActive(String name) {
		require(name);
		active = name;
		write();
	}

	/** Why a name can't be used, or null if it can. {@code renaming} is the preset being renamed, if any. */
	@Nullable
	public NameProblem checkName(String name, @Nullable String renaming) {
		String clean = name.strip();
		if (clean.isEmpty()) {
			return NameProblem.EMPTY;
		}
		if (clean.length() > MAX_NAME_LENGTH) {
			return NameProblem.TOO_LONG;
		}
		for (String existing : presets.keySet()) {
			if (existing.equalsIgnoreCase(clean) && !existing.equals(renaming)) {
				return NameProblem.TAKEN;
			}
		}
		return null;
	}

	public void create(String name, Map<String, String> currentKeys) {
		requireUsable(name, null);
		String clean = name.strip();
		presets.put(clean, new TreeMap<>(currentKeys));
		active = clean;
		write();
	}

	/** Keys the preset has for mods that aren't loaded right now are kept. */
	public void overwrite(String name, Map<String, String> currentKeys) {
		require(name).putAll(currentKeys);
		active = name;
		write();
	}

	public void rename(String oldName, String newName) {
		require(oldName);
		requireUsable(newName, oldName);
		String clean = newName.strip();
		Map<String, Map<String, String>> reordered = new LinkedHashMap<>();
		presets.forEach((name, keys) -> reordered.put(name.equals(oldName) ? clean : name, keys));
		presets.clear();
		presets.putAll(reordered);
		if (oldName.equals(active)) {
			active = clean;
		}
		write();
	}

	public void delete(String name) {
		require(name);
		presets.remove(name);
		if (name.equals(active)) {
			active = null;
		}
		write();
	}

	/** Whether the current keys differ from the active preset. Keys the preset doesn't mention don't count. */
	public boolean isChanged(Map<String, String> currentKeys) {
		if (active == null) {
			return false;
		}
		Map<String, String> saved = presets.get(active);
		for (Map.Entry<String, String> entry : currentKeys.entrySet()) {
			String savedKey = saved.get(entry.getKey());
			if (savedKey != null && !savedKey.equals(entry.getValue())) {
				return true;
			}
		}
		return false;
	}

	private Map<String, String> require(String name) {
		Map<String, String> keys = presets.get(name);
		if (keys == null) {
			throw new IllegalArgumentException("No preset called " + name);
		}
		return keys;
	}

	private void requireUsable(String name, @Nullable String renaming) {
		NameProblem problem = checkName(name, renaming);
		if (problem != null) {
			throw new IllegalArgumentException("Can't use preset name '" + name + "': " + problem);
		}
	}

	private void read() throws IOException {
		SaveFile data = GSON.fromJson(Files.readString(file), SaveFile.class);
		if (data == null || data.presets == null) {
			throw new JsonParseException("No presets in " + file);
		}
		data.presets.forEach((name, keys) -> {
			if (keys != null) {
				Map<String, String> clean = new TreeMap<>();
				keys.forEach((bind, key) -> {
					if (key != null) {
						clean.put(bind, key);
					}
				});
				presets.put(name, clean);
			}
		});
		active = data.active != null && presets.containsKey(data.active) ? data.active : null;
	}

	/** Writes to a temporary file first, so a crash mid-save can't leave half a file behind. */
	private void write() {
		SaveFile data = new SaveFile();
		data.active = active;
		data.presets = presets;
		try {
			Files.createDirectories(file.toAbsolutePath().getParent());
			Path temp = file.resolveSibling(file.getFileName() + ".tmp");
			Files.writeString(temp, GSON.toJson(data));
			Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private void setBrokenFileAside() {
		presets.clear();
		try {
			Path aside = file.resolveSibling(file.getFileName() + ".broken-" + System.currentTimeMillis());
			Files.move(file, aside);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
