package keybindpresets.adapter;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/** The parts of the game that are called differently from version to version. */
public final class Game {
	private static final SystemToast.SystemToastId ERROR = new SystemToast.SystemToastId();

	private Game() {
	}

	/** Takes the key's name because key numbers changed in Minecraft 26.3. */
	public static KeyMapping registerKey(String modId, String name, String defaultKey) {
		int key = InputConstants.getKey(defaultKey).getValue();
		return KeyBindingHelper.registerKeyBinding(new KeyMapping("key." + modId + "." + name, key, KeyMapping.Category.register(Identifier.fromNamespaceAndPath(modId, "main"))));
	}

	public static @Nullable Screen screen() {
		return Minecraft.getInstance().screen;
	}

	public static void open(@Nullable Screen screen) {
		Minecraft.getInstance().setScreen(screen);
	}

	/** Shows a message above the hotbar. */
	public static void showMessage(Component message) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player != null) {
			minecraft.player.displayClientMessage(message, true);
		}
	}

	public static void showError(Component title, Component message) {
		SystemToast.addOrUpdate(Minecraft.getInstance().getToastManager(), ERROR, title, message);
	}
}
