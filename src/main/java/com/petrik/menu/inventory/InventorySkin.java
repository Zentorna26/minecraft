package com.petrik.menu.inventory;

import com.petrik.menu.ui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.AbstractInventoryScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;

/** The riveted factory panel. Every slot stays where the game puts it. */
public final class InventorySkin {
	private static final int VANILLA_SLOTS = 46;

	private InventorySkin() {
	}

	public static boolean open() {
		return MinecraftClient.getInstance().currentScreen instanceof AbstractInventoryScreen<?>;
	}

	public static void panel(DrawContext context, PlayerScreenHandler handler, int x, int y) {
		context.fill(x - 4, y - 4, x + 180, y + 170, 0xFF0A1217);
		context.fill(x - 3, y - 3, x + 179, y + 169, Theme.COPPER_DARK);
		context.fill(x - 1, y - 1, x + 177, y + 167, Theme.PANEL);
		rivet(context, x + 1, y + 1);
		rivet(context, x + 172, y + 1);
		rivet(context, x + 1, y + 161);
		rivet(context, x + 172, y + 161);

		Theme.box(context, x + 26, y + 7, 50, 72, Theme.LINE, Theme.FIELD);
		context.fill(x + 7, y + 139, x + 169, y + 140, Theme.COPPER_DARK);
		arrow(context, x + 137, y + 32);

		int count = Math.min(VANILLA_SLOTS, handler.slots.size());
		for (int i = 0; i < count; i++) {
			Slot slot = handler.slots.get(i);
			if (!slot.isEnabled()) continue;
			boolean result = i == PlayerScreenHandler.CRAFTING_RESULT_ID;
			Theme.box(context, x + slot.x - 1, y + slot.y - 1, 18, 18, result ? Theme.COPPER : Theme.LINE, result ? Theme.PANEL_HOVER : Theme.FIELD);
		}
	}

	static void rivet(DrawContext context, int x, int y) {
		context.fill(x, y, x + 3, y + 4, Theme.COPPER_DARK);
		context.fill(x, y, x + 3, y + 3, Theme.COPPER);
	}

	private static void arrow(DrawContext context, int x, int y) {
		context.fill(x, y + 4, x + 7, y + 6, Theme.COPPER);
		for (int i = 0; i < 5; i++) context.fill(x + 7 + i, y + i, x + 8 + i, y + 10 - i, Theme.COPPER);
	}

	public static void highlight(DrawContext context, int x, int y) {
		RenderLayer layer = RenderLayer.getGuiOverlay();
		context.fill(layer, x, y, x + 16, y + 16, 0x30F2A255);
		context.fill(layer, x - 1, y - 1, x + 17, y, Theme.COPPER);
		context.fill(layer, x - 1, y + 16, x + 17, y + 17, Theme.COPPER);
		context.fill(layer, x - 1, y, x, y + 16, Theme.COPPER);
		context.fill(layer, x + 16, y, x + 17, y + 16, Theme.COPPER);
	}

	public static void recipeButton(DrawContext context, int x, int y, int width, int height, boolean selected) {
		Theme.button(context, x, y, width, height, true, selected);
		int left = x + (width - 11) / 2;
		int top = y + (height - 11) / 2;
		context.fill(left, top, left + 11, top + 11, 0xFF3F7A48);
		context.fill(left, top, left + 2, top + 11, 0xFF285132);
		context.fill(left + 2, top + 9, left + 11, top + 10, Theme.TEXT);
		context.fill(left + 5, top + 2, left + 9, top + 6, Theme.COPPER);
	}
}
