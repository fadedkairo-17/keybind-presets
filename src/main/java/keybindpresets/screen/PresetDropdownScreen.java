package keybindpresets.screen;

import keybindpresets.KeybindPresets;
import keybindpresets.adapter.Canvas;
import keybindpresets.adapter.Game;
import keybindpresets.adapter.PresetScreen;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The preset list hanging off a button, with the screen it came from still showing behind it. */
final class PresetDropdownScreen extends PresetScreen {
	private static final int BOTTOM_MARGIN = 8;

	private final Screen parent;
	private final AbstractWidget anchor;
	private PresetPickList list;

	PresetDropdownScreen(Screen parent, AbstractWidget anchor) {
		super(Component.translatable("keybindpresets.switch.title"));
		this.parent = parent;
		this.anchor = anchor;
	}

	@Override
	public void added() {
		super.added();
		this.parent.clearFocus();
	}

	@Override
	protected void init() {
		this.list = addRenderableWidget(new PresetPickList(this.minecraft, preset -> {
			KeybindPresets.switchTo(preset);
			onClose();
		}));
		repositionElements();
	}

	@Override
	protected void repositionElements() {
		resizeBehind();
		int top = this.anchor.getBottom() + 1;
		int height = Math.min(this.list.heightForAllRows(), this.height - top - BOTTOM_MARGIN);
		this.list.place(this.anchor.getX(), top, this.anchor.getWidth(), Math.max(height, PresetPickList.ROW_HEIGHT));
	}

	@Override
	protected Screen behind() {
		return this.parent;
	}

	@Override
	protected void drawUnder(Canvas canvas) {
		int left = this.list.getX() - 1;
		int top = this.list.getY() - 1;
		canvas.fill(left, top, this.list.getRight() + 1, this.list.getBottom() + 1, 0xFFA0A0A0);
		canvas.fill(left + 1, top + 1, this.list.getRight(), this.list.getBottom(), 0xFF101010);
		if (KeybindPresets.store().names().isEmpty()) {
			canvas.centeredText(this.font, Component.translatable("keybindpresets.empty"),
					this.list.getX() + this.list.getWidth() / 2, this.list.getY() + 7, 0xFFA0A0A0);
		}
	}

	@Override
	protected boolean onClick(double x, double y) {
		if (this.list.isMouseOver(x, y)) {
			return false;
		}
		onClose();
		return true;
	}

	/** Scrolls from anywhere, because the mouse is usually still on the button that opened this. */
	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		return this.list.mouseScrolled(x, y, scrollX, scrollY);
	}

	@Override
	public void onClose() {
		Game.open(this.parent);
	}
}
