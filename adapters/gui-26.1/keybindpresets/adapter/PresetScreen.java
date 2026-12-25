package keybindpresets.adapter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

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
		behind().resize(this.width, this.height);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		Screen behind = behind();
		if (behind == null) {
			super.extractBackground(graphics, mouseX, mouseY, delta);
		} else {
			behind.extractBackground(graphics, mouseX, mouseY, delta);
			graphics.nextStratum();
			behind.extractRenderState(graphics, -1, -1, delta);
			graphics.nextStratum();
		}
		drawUnder(new Canvas(graphics, mouseX, mouseY, delta));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		drawOver(new Canvas(graphics, mouseX, mouseY, delta));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		return onClick(event.x(), event.y()) || super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		return event.isConfirmation() && onEnter() || super.keyPressed(event);
	}
}
