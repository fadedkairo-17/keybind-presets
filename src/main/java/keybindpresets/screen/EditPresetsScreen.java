package keybindpresets.screen;

import java.util.List;
import keybindpresets.KeybindPresets;
import keybindpresets.adapter.Canvas;
import keybindpresets.adapter.Game;
import keybindpresets.adapter.PresetScreen;
import keybindpresets.adapter.RowList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Rename, overwrite or delete presets. */
final class EditPresetsScreen extends PresetScreen {
	private static final int ROW_HEIGHT = 24;
	private static final int GAP = 4;

	private final Screen parent;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
	private PresetList list;

	EditPresetsScreen(Screen parent) {
		super(Component.translatable("keybindpresets.edit.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.layout.addTitleHeader(this.title, this.font);
		this.list = this.layout.addToContents(new PresetList(this.minecraft));
		LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
		footer.addChild(Button.builder(Component.translatable("keybindpresets.bar.save"),
				button -> Game.open(NamePresetScreen.forNewPreset(this))).build());
		footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).build());
		this.layout.visitWidgets(this::addRenderableWidget);
		repositionElements();
	}

	/** Also runs on coming back from naming or confirming, so the rows are rebuilt here. */
	@Override
	protected void repositionElements() {
		this.list.showPresets();
		this.layout.arrangeElements();
		this.list.updateSize(this.width, this.layout);
	}

	@Override
	protected void drawOver(Canvas canvas) {
		if (KeybindPresets.store().names().isEmpty()) {
			canvas.centeredText(this.font, Component.translatable("keybindpresets.empty"), this.width / 2, this.list.getY() + 12, 0xFFA0A0A0);
		}
	}

	@Override
	public void onClose() {
		Game.open(this.parent);
	}

	private void confirm(String action, String preset, Runnable onYes) {
		Game.open(new ConfirmScreen(yes -> {
			if (yes) {
				onYes.run();
			}
			Game.open(this);
		}, Component.translatable("keybindpresets." + action + ".title", preset), Component.translatable("keybindpresets." + action + ".message"),
				Component.translatable("keybindpresets.edit." + action), CommonComponents.GUI_CANCEL));
	}

	private final class PresetList extends RowList {
		PresetList(Minecraft minecraft) {
			super(minecraft, ROW_HEIGHT);
		}

		void showPresets() {
			replaceEntries(KeybindPresets.store().names().stream().<RowList.Row>map(PresetRow::new).toList());
		}

		@Override
		public int getRowWidth() {
			return Math.min(340, this.width - 30);
		}
	}

	private final class PresetRow extends RowList.Row {
		private static final int PADDING = 2;

		private final Component name;
		private final List<Button> buttons;

		PresetRow(String preset) {
			this(preset, List.of(
					button("rename", 50, () -> Game.open(NamePresetScreen.forRenaming(EditPresetsScreen.this, preset))),
					button("overwrite", 60, () -> confirm("overwrite", preset, () -> KeybindPresets.overwriteWithCurrent(preset))),
					button("delete", 46, () -> confirm("delete", preset, () -> KeybindPresets.delete(preset)))));
		}

		private PresetRow(String preset, List<Button> buttons) {
			super(buttons);
			boolean active = preset.equals(KeybindPresets.store().active());
			this.name = active ? Component.literal(preset).withStyle(ChatFormatting.GREEN) : Component.literal(preset);
			this.buttons = buttons;
		}

		private static Button button(String action, int width, Runnable onPress) {
			return Button.builder(Component.translatable("keybindpresets.edit." + action), b -> onPress.run()).width(width).build();
		}

		@Override
		protected void draw(Canvas canvas, int x, int y, int width, int height) {
			int right = x + width - PADDING;
			for (Button button : this.buttons.reversed()) {
				button.setPosition(right - button.getWidth(), y + PADDING);
				canvas.widget(button);
				right = button.getX() - GAP;
			}
			canvas.clip(x + PADDING, y, right, y + height);
			canvas.text(EditPresetsScreen.this.font, this.name, x + PADDING, y + height / 2 - 4, 0xFFFFFFFF);
			canvas.endClip();
		}
	}
}
