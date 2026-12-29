package com.petrik.menu.inventory;

import com.petrik.menu.mixin.CreativeInventoryScreenAccessor;
import com.petrik.menu.ui.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemGroup;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

/** The same factory panel for the creative inventory and its tabs. */
public final class CreativeSkin {
	static final int WIDTH = 195;
	static final int HEIGHT = 136;

	private CreativeSkin() {
	}

	static ItemGroup.Type tabType() {
		return CreativeInventoryScreenAccessor.petrik$selectedTab().getType();
	}

	public static void panel(DrawContext context, ScreenHandler handler, int x, int y) {
		context.fill(x - 3, y - 3, x + WIDTH + 3, y + HEIGHT + 3, 0xFF0A1217);
		context.fill(x - 2, y - 2, x + WIDTH + 2, y + HEIGHT + 2, Theme.COPPER_DARK);
		context.fill(x, y, x + WIDTH, y + HEIGHT, Theme.PANEL);
		InventorySkin.rivet(context, x + 2, y + 2);
		InventorySkin.rivet(context, x + WIDTH - 5, y + 2);
		InventorySkin.rivet(context, x + 2, y + HEIGHT - 6);
		InventorySkin.rivet(context, x + WIDTH - 5, y + HEIGHT - 6);

		ItemGroup.Type type = tabType();
		if (type == ItemGroup.Type.INVENTORY) {
			Theme.box(context, x + 72, y + 5, 34, 45, Theme.LINE, Theme.FIELD);
		} else {
			Theme.box(context, x + 174, y + 17, 14, 112, Theme.LINE, Theme.FIELD);
		}
		if (type == ItemGroup.Type.SEARCH) Theme.box(context, x + 79, y + 3, 92, 13, Theme.LINE, Theme.FIELD);

		for (Slot slot : handler.slots) {
			// The game parks the slots it does not need far outside the window.
			if (slot.x < 0 || slot.y < 0 || !slot.isEnabled()) continue;
			int left = x + slot.x - 1;
			int top = y + slot.y - 1;
			boolean delete = slot.x == 173 && slot.y == 112;
			Theme.box(context, left, top, 18, 18, delete ? 0xFF8F3524 : Theme.LINE, Theme.FIELD);
			if (delete) {
				for (int i = 0; i < 8; i++) {
					context.fill(left + 5 + i, top + 5 + i, left + 6 + i, top + 6 + i, Theme.DANGER);
					context.fill(left + 12 - i, top + 5 + i, left + 13 - i, top + 6 + i, Theme.DANGER);
				}
			}
		}
	}

	public static void scrollBar(DrawContext context, int x, int y, boolean active) {
		context.fill(x, y, x + 12, y + 15, active ? Theme.COPPER_DARK : Theme.LINE_OFF);
		context.fill(x, y, x + 12, y + 13, active ? Theme.COPPER : Theme.LINE);
	}

	/** The chosen tab grows into the window; the others sit behind its frame. */
	public static void tab(DrawContext context, int x, int y, boolean top, boolean selected) {
		int left = x + 1;
		int right = x + 25;
		if (!selected) {
			int from = top ? y + 3 : y + 6;
			int to = top ? y + 27 : y + 29;
			context.fill(left, from, right, to, Theme.LINE);
			context.fill(left + 1, from + 1, right - 1, to - 1, Theme.PANEL_DEEP);
			return;
		}
		int from = top ? y : y + 4;
		int to = top ? y + 28 : y + 32;
		context.fill(left, from, right, to, Theme.COPPER_DARK);
		context.fill(left + 2, top ? from + 2 : from, right - 2, top ? to : to - 2, Theme.PANEL);
	}
}
