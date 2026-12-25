package keybindpresets.screen;

import keybindpresets.KeybindPresets;
import keybindpresets.adapter.Canvas;
import keybindpresets.adapter.Game;
import keybindpresets.adapter.PresetScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** The preset list opened with the hotkey while playing. */
public final class SwitchPresetScreen extends PresetScreen {
	private static final int LIST_WIDTH = 200;

	private HeaderAndFooterLayout layout;
	private PresetPickList list;

	public SwitchPresetScreen() {
		super(Component.translatable("keybindpresets.switch.title"));
	}

	/** The game also calls this on coming back from the edit screen, so the list is always up to date. */
	@Override
	protected void init() {
		this.layout = new HeaderAndFooterLayout(this);
		this.layout.addTitleHeader(this.title, this.font);
		this.list = addRenderableWidget(new PresetPickList(this.minecraft, this::pick));
		LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
		footer.addChild(Button.builder(Component.translatable("keybindpresets.edit.title"),
				button -> Game.open(new EditPresetsScreen(this))).width(96).build());
		footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose()).width(96).build());
		this.layout.visitWidgets(this::addRenderableWidget);
		this.layout.arrangeElements();
		int height = Math.min(Math.max(this.list.heightForAllRows(), PresetPickList.ROW_HEIGHT), this.layout.getContentHeight());
		this.list.place((this.width - LIST_WIDTH) / 2, this.layout.getHeaderHeight(), LIST_WIDTH, height);
	}

	@Override
	protected void drawOver(Canvas canvas) {
		if (KeybindPresets.store().names().isEmpty()) {
			canvas.centeredText(this.font, Component.translatable("keybindpresets.empty"), this.width / 2, this.list.getY() + 7, 0xFFA0A0A0);
		}
	}

	/** The game carries on behind it, so switching mid-game doesn't pause anything. */
	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}

	private void pick(String preset) {
		KeybindPresets.switchTo(preset);
		onClose();
		Game.showMessage(Component.translatable("keybindpresets.switch.done", preset));
	}
}
