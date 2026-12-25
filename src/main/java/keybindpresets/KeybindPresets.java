package keybindpresets;

import java.io.UncheckedIOException;
import java.nio.file.Path;
import keybindpresets.adapter.Game;
import keybindpresets.screen.SwitchPresetScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class KeybindPresets implements ClientModInitializer {
	public static final String MOD_ID = "keybindpresets";
	public static final Logger LOGGER = LoggerFactory.getLogger("Keybind Presets");
	public static final KeyMapping SWITCH_KEY = Game.registerKey(MOD_ID, "switch", "key.keyboard.k");

	@Nullable
	private static PresetStore store;

	@Override
	public void onInitializeClient() {
		// By now every mod has registered its keybinds and the player's own keys are loaded.
		ClientLifecycleEvents.CLIENT_STARTED.register(minecraft -> loadStore());
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> openSwitcherIfPressed());
	}

	/** Null if the presets file couldn't be read, in which case the mod stays out of the way. */
	@Nullable
	public static PresetStore store() {
		return store;
	}

	public static void switchTo(String preset) {
		Keybinds.apply(store.keys(preset));
		save(() -> store.setActive(preset));
	}

	public static void saveCurrentAs(String name) {
		save(() -> store.create(name, Keybinds.current()));
	}

	public static void overwriteWithCurrent(String preset) {
		save(() -> store.overwrite(preset, Keybinds.current()));
	}

	public static void rename(String preset, String newName) {
		save(() -> store.rename(preset, newName));
	}

	public static void delete(String preset) {
		save(() -> store.delete(preset));
	}

	/** The active preset as shown on the Key Binds screen, such as "Preset: PvP (changed)". */
	public static Component activeLabel() {
		String active = store.active();
		Component name;
		if (active == null) {
			name = Component.translatable("keybindpresets.bar.none");
		} else if (store.isChanged(Keybinds.current())) {
			name = Component.translatable("keybindpresets.bar.changed", active);
		} else {
			name = Component.literal(active);
		}
		return Component.translatable("keybindpresets.bar.preset", name);
	}

	private static void loadStore() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("keybindpresets.json");
		try {
			store = PresetStore.load(file, Keybinds.current());
		} catch (UncheckedIOException e) {
			LOGGER.error("Couldn't open {}, so presets are off until the next start", file, e);
		}
	}

	private static void openSwitcherIfPressed() {
		while (SWITCH_KEY.consumeClick()) {
			if (store != null && Game.screen() == null) {
				Game.open(new SwitchPresetScreen());
			}
		}
	}

	/** A full or locked disk shouldn't crash the game, so tell the player instead. */
	private static void save(Runnable change) {
		try {
			change.run();
		} catch (UncheckedIOException e) {
			LOGGER.error("Couldn't save presets", e);
			Game.showError(Component.translatable("keybindpresets.error.title"), Component.translatable("keybindpresets.error.save"));
		}
	}
}
