package keybindpresets.mixin;

import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyBindsScreen.class)
abstract class KeyBindsScreenMixin {
	@Shadow
	private KeyBindsList keyBindsList;

	/** This runs when coming back from the preset list, so the rows and Reset Keys match the keys just switched to. */
	@Inject(method = "repositionElements", at = @At("TAIL"))
	private void keybindpresets$showCurrentKeys(CallbackInfo ci) {
		this.keyBindsList.resetMappingAndUpdateButtons();
	}
}
