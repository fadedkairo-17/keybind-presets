package keybindpresets.screen;

import java.util.List;
import java.util.function.Consumer;
import keybindpresets.KeybindPresets;
import keybindpresets.adapter.Canvas;
import keybindpresets.adapter.RowList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** A scrolling list with one button per preset. The active preset is green. */
final class PresetPickList extends RowList {
	static final int ROW_HEIGHT = 21;
	static final int PADDING = 4;
	private static final int SCROLLBAR_SPACE = 10;

	PresetPickList(Minecraft minecraft, Consumer<String> onPick) {
		super(minecraft, ROW_HEIGHT);
		this.centerListVertically = false;
		String active = KeybindPresets.store().active();
		for (String preset : KeybindPresets.store().names()) {
			addEntry(new PresetRow(preset, preset.equals(active), onPick));
		}
	}

	int heightForAllRows() {
		return getItemCount() * ROW_HEIGHT + PADDING;
	}

	@Override
	public int getRowWidth() {
		return this.width - (maxScrollAmount() > 0 ? 2 * SCROLLBAR_SPACE : 4);
	}

	@Override
	protected int scrollBarX() {
		return getRight() - 7;
	}

	private static final class PresetRow extends RowList.Row {
		private final Button button;

		PresetRow(String preset, boolean active, Consumer<String> onPick) {
			this(Button.builder(active ? Component.literal(preset).withStyle(ChatFormatting.GREEN) : Component.literal(preset), b -> onPick.accept(preset)).build());
		}

		private PresetRow(Button button) {
			super(List.of(button));
			this.button = button;
		}

		@Override
		protected void draw(Canvas canvas, int x, int y, int width, int height) {
			this.button.setRectangle(width, Button.DEFAULT_HEIGHT, x, y);
			canvas.widget(this.button);
		}
	}
}
