package keybindpresets.mixin;

import keybindpresets.KeybindPresets;
import keybindpresets.screen.PresetBar;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsSubScreen.class)
abstract class OptionsSubScreenMixin extends Screen {
	@Shadow
	@Final
	public HeaderAndFooterLayout layout;

	private OptionsSubScreenMixin(Component title) {
		super(title);
	}

	/** Swaps the Key Binds screen's title for the title with the preset bar under it. */
	@Inject(method = "addTitle", at = @At("HEAD"), cancellable = true)
	private void keybindpresets$addPresetBar(CallbackInfo ci) {
		if ((Object) this instanceof KeyBindsScreen && KeybindPresets.store() != null) {
			PresetBar.addTo(this, this.layout, this.font);
			ci.cancel();
		}
	}
}
