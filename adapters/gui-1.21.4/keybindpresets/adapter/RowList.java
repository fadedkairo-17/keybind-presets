package keybindpresets.adapter;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;

/** A scrolling list of rows with buttons on them. */
public abstract class RowList extends ContainerObjectSelectionList<RowList.Row> {
	/** The game leaves this much space around a row's contents, and draws rows without it. */
	private static final int PADDING = 2;

	protected RowList(Minecraft minecraft, int rowHeight) {
		super(minecraft, 0, 0, 0, rowHeight);
		// Moves the rows up so that a row is clickable exactly where it's drawn.
		this.headerHeight = -PADDING;
	}

	public void place(int x, int y, int width, int height) {
		setSize(width, height);
		setPosition(x, y);
		refreshScrollAmount();
	}

	@Override
	protected int contentHeight() {
		return super.contentHeight() + PADDING;
	}

	public abstract static class Row extends ContainerObjectSelectionList.Entry<Row> {
		private final List<Button> buttons;

		protected Row(List<Button> buttons) {
			this.buttons = buttons;
		}

		protected abstract void draw(Canvas canvas, int x, int y, int width, int height);

		@Override
		public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
			draw(new Canvas(graphics, mouseX, mouseY, delta), left - PADDING, top, width, height + 2 * PADDING);
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return this.buttons;
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return this.buttons;
		}
	}
}
