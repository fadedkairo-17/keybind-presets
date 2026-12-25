package keybindpresets;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Reads and changes the game's own keybinds, including ones added by other mods. */
final class Keybinds {
	private Keybinds() {
	}

	static Map<String, String> current() {
		Map<String, String> keys = new HashMap<>();
		for (KeyMapping keybind : Minecraft.getInstance().options.keyMappings) {
			if (isPresetable(keybind)) {
				keys.put(keybind.getName(), keybind.saveString());
			}
		}
		return keys;
	}

	/** Keybinds the preset doesn't mention are left as they are. */
	static void apply(Map<String, String> keys) {
		Minecraft minecraft = Minecraft.getInstance();
		for (KeyMapping keybind : minecraft.options.keyMappings) {
			String key = keys.get(keybind.getName());
			if (key == null || !isPresetable(keybind)) {
				continue;
			}
			try {
				keybind.setKey(InputConstants.getKey(key));
			} catch (IllegalArgumentException e) {
				KeybindPresets.LOGGER.warn("Leaving {} alone, the preset has an unknown key: {}", keybind.getName(), key);
			}
		}
		KeyMapping.resetMapping();
		minecraft.options.save();
	}

	/** The switch hotkey stays out of presets, so a preset can never take it away. */
	private static boolean isPresetable(KeyMapping keybind) {
		return keybind != KeybindPresets.SWITCH_KEY;
	}
}
