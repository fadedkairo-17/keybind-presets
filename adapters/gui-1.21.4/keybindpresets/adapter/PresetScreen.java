package keybindpresets.adapter;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.lwjgl.opengl.GL11;

/** A screen whose drawing and input work the same in every version of the game. */
public abstract class PresetScreen extends Screen {
	protected PresetScreen(Component title) {
		super(title);
	}

	/** Another screen to keep showing behind this one. */
	protected @Nullable Screen behind() {
		return null;
	}

	/** Draws over the background, under the widgets. */
	protected void drawUnder(Canvas canvas) {
	}

	/** Draws over the widgets. */
	protected void drawOver(Canvas canvas) {
	}

	/** Returns true if the click was dealt with and shouldn't reach the widgets. */
	protected boolean onClick(double x, double y) {
		return false;
	}

	/** Returns true if Enter was dealt with and shouldn't reach the widgets. */
	protected boolean onEnter() {
		return false;
	}

	protected final void resizeBehind() {
		behind().resize(this.minecraft, this.width, this.height);
	}

	/** True for screens that belong to the running game, which get a see-through background. */
	public boolean isInGameUi() {
		return false;
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		Screen behind = behind();
		if (behind != null) {
			// This also draws that screen's own background.
			behind.render(graphics, -1, -1, delta);
			graphics.flush();
			RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT);
		} else if (isInGameUi()) {
			renderTransparentBackground(graphics);
		} else {
			super.renderBackground(graphics, mouseX, mouseY, delta);
		}
		drawUnder(new Canvas(graphics, mouseX, mouseY, delta));
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		drawOver(new Canvas(graphics, mouseX, mouseY, delta));
	}

	@Override
	public boolean mouseClicked(double x, double y, int button) {
		return onClick(x, y) || super.mouseClicked(x, y, button);
	}

	@Override
	public boolean keyPressed(int key, int scancode, int modifiers) {
		boolean enter = key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER;
		return enter && onEnter() || super.keyPressed(key, scancode, modifiers);
	}
}
