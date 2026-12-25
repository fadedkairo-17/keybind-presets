package keybindpresets;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;

/** Makes Mod Menu's config button open the Key Binds screen. Only Mod Menu loads this class. */
public final class ModMenuSupport implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> new KeyBindsScreen(parent, Minecraft.getInstance().options);
	}
}
