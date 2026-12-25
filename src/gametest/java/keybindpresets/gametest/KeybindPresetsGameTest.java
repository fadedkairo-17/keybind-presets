package keybindpresets.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.gui.ModsScreen;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Objects;
import keybindpresets.KeybindPresets;
import keybindpresets.PresetStore;
import keybindpresets.adapter.Game;
import keybindpresets.screen.SwitchPresetScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import org.jspecify.annotations.Nullable;

/** Plays through the mod with real mouse clicks and key presses, checking the game's keys as it goes. */
public final class KeybindPresetsGameTest implements FabricClientGameTest {
	private static final String SPACE = "key.keyboard.space";
	private static final String J = "key.keyboard.j";
	private static final String H = "key.keyboard.h";

	@Override
	public void runTest(ClientGameTestContext context) {
		if (FabricLoader.getInstance().isModLoaded("modmenu")) {
			playThroughModMenu(context);
		}

		context.clickScreenButton("menu.options");
		context.clickScreenButton("options.controls");
		click(context, "Key Binds...");
		context.waitForScreen(KeyBindsScreen.class);
		check("first run makes a backup", List.of("Original"), presets(context).names());
		checkButton(context, "Preset: Original");
		context.takeScreenshot("1-key-binds-screen");

		// Rebind Jump the way a player does: click its button, press the new key.
		click(context, "Space");
		context.getInput().pressKey(InputConstants.KEY_J);
		context.waitTick();
		check("jump rebound", J, jump(context));
		checkButton(context, "Preset: Original (changed)");
		check("keys can be reset", true, find(context, "Reset Keys").active);

		click(context, "+ Save current");
		context.getInput().typeChars("original");
		context.waitTick();
		check("duplicate name can't be saved", false, find(context, "Save").active);
		context.takeScreenshot("2-name-taken");
		for (int i = 0; i < "original".length(); i++) {
			context.getInput().pressKey(InputConstants.KEY_BACKSPACE);
		}
		context.getInput().typeChars("PvP");
		context.getInput().pressKey(InputConstants.KEY_RETURN);
		context.waitForScreen(KeyBindsScreen.class);
		check("preset saved", List.of("Original", "PvP"), presets(context).names());
		checkButton(context, "Preset: PvP");

		click(context, "Preset: PvP");
		context.takeScreenshot("3-dropdown");
		click(context, "Original");
		context.waitForScreen(KeyBindsScreen.class);
		check("switched back", SPACE, jump(context));
		checkButton(context, "Preset: Original");
		checkButton(context, "Space");
		check("nothing left to reset", false, find(context, "Reset Keys").active);
		check("switch is saved to options.txt", true, optionsFile(context).contains("key_key.jump:" + SPACE));

		// Clicking away closes the list without changing anything.
		click(context, "Preset: Original");
		context.getInput().setCursorPos(5, 5);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitForScreen(KeyBindsScreen.class);
		check("clicking away changes nothing", SPACE, jump(context));

		click(context, "Edit");
		context.takeScreenshot("4-edit-screen");
		clickLast(context, "Rename");
		context.getInput().typeChars("2");
		context.waitTick();
		click(context, "Save");
		check("renamed", List.of("Original", "PvP2"), presets(context).names());

		context.runOnClient(mc -> {
			mc.options.keyJump.setKey(InputConstants.getKey(H));
			KeyMapping.resetMapping();
		});
		clickLast(context, "Overwrite");
		context.takeScreenshot("5-confirm-overwrite");
		click(context, "Overwrite");
		check("overwritten", H, presets(context).keys("PvP2").get("key.jump"));

		click(context, "+ Save current");
		context.getInput().typeChars("Spare");
		context.waitTick();
		click(context, "Save");
		clickLast(context, "Delete");
		click(context, "Cancel");
		check("cancel keeps it", List.of("Original", "PvP2", "Spare"), presets(context).names());
		clickLast(context, "Delete");
		click(context, "Delete");
		check("deleted", List.of("Original", "PvP2"), presets(context).names());
		click(context, "Done");
		context.waitForScreen(KeyBindsScreen.class);
		checkButton(context, "Preset: None");

		// The narrowest screen the game supports.
		context.runOnClient(mc -> mc.options.guiScale().set(2));
		context.getInput().resizeWindow(640, 480);
		context.waitTicks(2);
		context.takeScreenshot("6-smallest-screen");
		click(context, "Edit");
		context.takeScreenshot("7-smallest-edit-screen");
		click(context, "Done");

		// More presets than fit, one with the longest name allowed: the list has to scroll.
		String longest = "W".repeat(PresetStore.MAX_NAME_LENGTH);
		context.runOnClient(mc -> {
			for (int i = 1; i <= 15; i++) {
				KeybindPresets.saveCurrentAs("Extra " + i);
			}
			KeybindPresets.saveCurrentAs(longest);
			KeybindPresets.switchTo("Original");
			KeybindPresets.switchTo(longest);
		});
		click(context, "Preset: " + longest);
		context.getInput().scroll(-50);
		context.waitTicks(2);
		context.takeScreenshot("10-many-presets");
		click(context, "Extra 15");
		context.waitForScreen(KeyBindsScreen.class);
		check("picked after scrolling", "Extra 15", presets(context).active());
		context.setScreen(() -> null);

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(60);
			context.getInput().pressKey(KeybindPresets.SWITCH_KEY);
			context.waitForScreen(SwitchPresetScreen.class);
			context.takeScreenshot("8-in-game-switcher");
			click(context, "Original");
			context.waitForScreen(null);
			check("switched in game", SPACE, jump(context));
			checkJumpKeyWorks(context, InputConstants.KEY_SPACE, InputConstants.KEY_H);

			context.getInput().pressKey(KeybindPresets.SWITCH_KEY);
			context.waitForScreen(SwitchPresetScreen.class);
			click(context, "PvP2");
			context.waitForScreen(null);
			checkJumpKeyWorks(context, InputConstants.KEY_H, InputConstants.KEY_SPACE);
			context.takeScreenshot("9-switched-message");

			// Presets never touch the hotkey itself.
			context.runOnClient(mc -> {
				KeybindPresets.SWITCH_KEY.setKey(InputConstants.getKey("key.keyboard.o"));
				KeyMapping.resetMapping();
				KeybindPresets.switchTo("Original");
			});
			check("hotkey kept", "key.keyboard.o", context.computeOnClient(mc -> KeybindPresets.SWITCH_KEY.saveString()));
			check("hotkey not stored", false, presets(context).keys("Original").containsKey("key.keybindpresets.switch"));
		}
	}

	private static void playThroughModMenu(ClientGameTestContext context) {
		context.setScreen(() -> ModMenuApi.createModsScreen(null));
		context.getInput().typeChars("Keybind Presets");
		context.waitTicks(2);
		clickAt(context, 60, 85);
		context.takeScreenshot("0-mod-menu");

		// The config button has no label in older versions, but it's always in the same corner.
		clickAt(context, context.computeOnClient(mc -> mc.getWindow().getGuiScaledWidth()) - 14, 58);
		context.waitForScreen(KeyBindsScreen.class);
		checkButton(context, "Preset: Original");
		click(context, "Done");
		context.waitForScreen(ModsScreen.class);

		click(context, "Website");
		context.waitForScreen(ConfirmLinkScreen.class);
		context.takeScreenshot("0-mod-menu-website");
		String shown = context.computeOnClient(mc -> Game.screen().getNarrationMessage().getString());
		check("website goes to Modrinth", true, shown.contains("https://modrinth.com/project/keybindpresets-fadedkairo_17"));
		context.setScreen(() -> null);
	}

	private static void checkJumpKeyWorks(ClientGameTestContext context, int works, int doesNot) {
		context.getInput().holdKey(doesNot);
		context.waitTick();
		check("old jump key is dead", false, context.computeOnClient(mc -> mc.options.keyJump.isDown()));
		context.getInput().releaseKey(doesNot);
		context.getInput().holdKey(works);
		context.waitTick();
		check("new jump key works", true, context.computeOnClient(mc -> mc.options.keyJump.isDown()));
		context.getInput().releaseKey(works);
		context.waitTick();
	}

	private static PresetStore presets(ClientGameTestContext context) {
		return context.computeOnClient(mc -> Objects.requireNonNull(KeybindPresets.store()));
	}

	private static String jump(ClientGameTestContext context) {
		return context.computeOnClient(mc -> mc.options.keyJump.saveString());
	}

	private static String optionsFile(ClientGameTestContext context) {
		try {
			return Files.readString(context.computeOnClient(mc -> mc.gameDirectory.toPath().resolve("options.txt")));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static void check(String what, Object expected, Object actual) {
		if (!expected.equals(actual)) {
			throw new AssertionError(what + ": expected " + expected + " but got " + actual);
		}
		KeybindPresets.LOGGER.info("[check] {}: ok", what);
	}

	private static void checkButton(ClientGameTestContext context, String label) {
		context.waitTicks(2);
		find(context, label);
		KeybindPresets.LOGGER.info("[check] shows \"{}\": ok", label);
	}

	private static void click(ClientGameTestContext context, String label) {
		click(context, find(context, label));
	}

	private static void clickLast(ClientGameTestContext context, String label) {
		context.waitTick();
		AbstractWidget button = context.computeOnClient(mc -> Objects.requireNonNull(find(Game.screen(), label, true), label));
		click(context, button);
	}

	private static void click(ClientGameTestContext context, AbstractWidget button) {
		clickAt(context, button.getX() + button.getWidth() / 2.0, button.getY() + button.getHeight() / 2.0);
	}

	private static void clickAt(ClientGameTestContext context, double x, double y) {
		double scale = context.computeOnClient(mc -> (double) mc.getWindow().getGuiScale());
		context.getInput().setCursorPos(x * scale, y * scale);
		context.waitTick();
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(2);
	}

	private static AbstractWidget find(ClientGameTestContext context, String label) {
		context.waitTick();
		return context.computeOnClient(mc -> {
			AbstractWidget found = find(Game.screen(), label, false);
			if (found == null) {
				throw new AssertionError("No button \"" + label + "\" on " + Game.screen());
			}
			return found;
		});
	}

	private static @Nullable AbstractWidget find(ContainerEventHandler parent, String label, boolean last) {
		AbstractWidget found = null;
		for (GuiEventListener child : parent.children()) {
			AbstractWidget match = null;
			if (child instanceof Button button && button.getMessage().getString().equals(label)) {
				match = button;
			} else if (child instanceof ContainerEventHandler container) {
				match = find(container, label, last);
			}
			if (match != null) {
				if (!last) {
					return match;
				}
				found = match;
			}
		}
		return found;
	}
}
