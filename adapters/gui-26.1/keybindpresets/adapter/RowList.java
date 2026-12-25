package keybindpresets.adapter;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;

/** A scrolling list of rows with buttons on them. */
public abstract class RowList extends ContainerObjectSelectionList<RowList.Row> {
	protected RowList(Minecraft minecraft, int rowHeight) {
		super(minecraft, 0, 0, 0, rowHeight);
	}

	public void place(int x, int y, int width, int height) {
		updateSizeAndPosition(width, height, x, y);
	}

	public abstract static class Row extends ContainerObjectSelectionList.Entry<Row> {
		private final List<Button> buttons;

		protected Row(List<Button> buttons) {
			this.buttons = buttons;
		}

		protected abstract void draw(Canvas canvas, int x, int y, int width, int height);

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float delta) {
			draw(new Canvas(graphics, mouseX, mouseY, delta), getX(), getY(), getWidth(), getHeight());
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
