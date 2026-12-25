package keybindpresets.adapter;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

/** Draws text, boxes and widgets. Colors are ARGB. */
public final class Canvas {
	private final GuiGraphics graphics;
	private final int mouseX;
	private final int mouseY;
	private final float delta;

	Canvas(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		this.graphics = graphics;
		this.mouseX = mouseX;
		this.mouseY = mouseY;
		this.delta = delta;
	}

	public void text(Font font, String text, int x, int y, int color) {
		this.graphics.drawString(font, text, x, y, color);
	}

	public void text(Font font, Component text, int x, int y, int color) {
		this.graphics.drawString(font, text, x, y, color);
	}

	public void centeredText(Font font, Component text, int centerX, int y, int color) {
		this.graphics.drawCenteredString(font, text, centerX, y, color);
	}

	public void fill(int left, int top, int right, int bottom, int color) {
		this.graphics.fill(left, top, right, bottom, color);
	}

	/** Nothing outside this box is drawn until {@link #endClip}. */
	public void clip(int left, int top, int right, int bottom) {
		this.graphics.enableScissor(left, top, right, bottom);
	}

	public void endClip() {
		this.graphics.disableScissor();
	}

	public void widget(AbstractWidget widget) {
		widget.render(this.graphics, this.mouseX, this.mouseY, this.delta);
	}
}
