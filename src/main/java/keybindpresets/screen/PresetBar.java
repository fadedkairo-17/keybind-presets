package keybindpresets.screen;

import keybindpresets.KeybindPresets;
import keybindpresets.adapter.Canvas;
import keybindpresets.adapter.Game;
import keybindpresets.adapter.LabelButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The row of preset buttons under the Key Binds title. */
public final class PresetBar {
	private static final int HEADER_HEIGHT = 56;

	private PresetBar() {
	}

	public static void addTo(Screen screen, HeaderAndFooterLayout layout, Font font) {
		layout.setHeaderHeight(HEADER_HEIGHT);
		LinearLayout header = layout.addToHeader(LinearLayout.vertical().spacing(6));
		header.defaultCellSetting().alignHorizontallyCenter();
		header.addChild(new StringWidget(screen.getTitle(), font));

		LinearLayout bar = header.addChild(LinearLayout.horizontal().spacing(4));
		bar.addChild(new ActivePresetButton(button -> Game.open(new PresetDropdownScreen(screen, button))));
		bar.addChild(Button.builder(Component.translatable("keybindpresets.bar.save"),
				button -> Game.open(NamePresetScreen.forNewPreset(screen))).width(100).build());
		bar.addChild(Button.builder(Component.translatable("keybindpresets.bar.edit"),
				button -> Game.open(new EditPresetsScreen(screen))).width(50).build());
	}

	/** Keeps its own label right, whatever just changed the keys. */
	private static final class ActivePresetButton extends LabelButton {
		private static final int ARROW_SPACE = 14;

		ActivePresetButton(OnPress onPress) {
			super(150, KeybindPresets.activeLabel(), onPress);
		}

		@Override
		protected void drawLabel(Canvas canvas) {
			setMessage(KeybindPresets.activeLabel());
			int textY = getY() + (getHeight() - 8) / 2;
			Font font = Minecraft.getInstance().font;
			canvas.text(font, "▼", getRight() - ARROW_SPACE + 2, textY, 0xFFFFFFFF);
			String label = getMessage().getString();
			int room = getWidth() - ARROW_SPACE - 8;
			if (font.width(label) > room) {
				label = font.plainSubstrByWidth(label, room - font.width("...")) + "...";
			}
			canvas.text(font, label, getX() + 6, textY, 0xFFFFFFFF);
		}
	}
}
