package keybindpresets.screen;

import java.util.function.Consumer;
import keybindpresets.KeybindPresets;
import keybindpresets.PresetStore;
import keybindpresets.adapter.Canvas;
import keybindpresets.adapter.Game;
import keybindpresets.adapter.PresetScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** Asks for a preset's name. Save stays greyed out until the name can be used. */
final class NamePresetScreen extends PresetScreen {
	private static final int WIDTH = 204;

	private final Screen parent;
	@Nullable
	private final String renaming;
	private final Consumer<String> onNamed;
	private final LinearLayout layout = LinearLayout.vertical().spacing(8);
	private EditBox nameBox;
	private Button saveButton;

	private NamePresetScreen(Screen parent, Component title, @Nullable String renaming, Consumer<String> onNamed) {
		super(title);
		this.parent = parent;
		this.renaming = renaming;
		this.onNamed = onNamed;
	}

	static NamePresetScreen forNewPreset(Screen parent) {
		return new NamePresetScreen(parent, Component.translatable("keybindpresets.name.save"), null, KeybindPresets::saveCurrentAs);
	}

	static NamePresetScreen forRenaming(Screen parent, String preset) {
		return new NamePresetScreen(parent, Component.translatable("keybindpresets.name.rename", preset), preset,
				newName -> KeybindPresets.rename(preset, newName));
	}

	@Override
	protected void init() {
		this.layout.defaultCellSetting().alignHorizontallyCenter();
		this.layout.addChild(new StringWidget(this.title, this.font));
		this.nameBox = this.layout.addChild(new EditBox(this.font, WIDTH, 20, Component.translatable("keybindpresets.name.field")));
		this.nameBox.setMaxLength(PresetStore.MAX_NAME_LENGTH);
		if (this.renaming != null) {
			this.nameBox.setValue(this.renaming);
		}
		LinearLayout buttons = this.layout.addChild(LinearLayout.horizontal().spacing(4), settings -> settings.paddingTop(12));
		this.saveButton = buttons.addChild(Button.builder(Component.translatable("keybindpresets.name.confirm"), button -> submit()).width(100).build());
		buttons.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose()).width(100).build());
		this.nameBox.setResponder(name -> this.saveButton.active = problem() == null);
		this.saveButton.active = problem() == null;
		this.layout.visitWidgets(this::addRenderableWidget);
		repositionElements();
	}

	@Override
	protected void setInitialFocus() {
		setInitialFocus(this.nameBox);
	}

	@Override
	protected void repositionElements() {
		this.layout.arrangeElements();
		FrameLayout.centerInRectangle(this.layout, getRectangle());
	}

	@Override
	protected void drawOver(Canvas canvas) {
		if (problem() == PresetStore.NameProblem.TAKEN) {
			canvas.centeredText(this.font, Component.translatable("keybindpresets.name.taken"), this.width / 2, this.nameBox.getBottom() + 5, 0xFFFF5555);
		}
	}

	@Override
	protected boolean onEnter() {
		if (getFocused() != this.nameBox) {
			return false;
		}
		submit();
		return true;
	}

	@Override
	public void onClose() {
		Game.open(this.parent);
	}

	private PresetStore.@Nullable NameProblem problem() {
		return KeybindPresets.store().checkName(this.nameBox.getValue(), this.renaming);
	}

	private void submit() {
		if (problem() == null) {
			this.onNamed.accept(this.nameBox.getValue());
			onClose();
		}
	}
}
