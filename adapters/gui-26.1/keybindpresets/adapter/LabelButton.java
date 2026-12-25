package keybindpresets.adapter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** A normal button that draws its own label. */
public abstract class LabelButton extends Button.Plain {
	protected LabelButton(int width, Component message, OnPress onPress) {
		super(0, 0, width, DEFAULT_HEIGHT, message, onPress, DEFAULT_NARRATION);
	}

	protected abstract void drawLabel(Canvas canvas);

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		extractDefaultSprite(graphics);
		drawLabel(new Canvas(graphics, mouseX, mouseY, delta));
	}
}
