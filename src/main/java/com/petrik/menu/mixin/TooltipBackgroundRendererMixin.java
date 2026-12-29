package com.petrik.menu.mixin;

import com.petrik.menu.inventory.InventorySkin;
import com.petrik.menu.ui.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipBackgroundRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws its own box instead of changing the game's colours, because Architectury changes those too. */
@Mixin(TooltipBackgroundRenderer.class)
public abstract class TooltipBackgroundRendererMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private static void petrik$render(DrawContext context, int x, int y, int width, int height, int z, CallbackInfo ci) {
		if (!Theme.styled() && !InventorySkin.open()) return;
		context.fill(x - 4, y - 4, x + width + 4, y + height + 4, z, Theme.COPPER_DARK);
		context.fill(x - 4, y - 4, x + width + 4, y + height + 3, z, Theme.COPPER);
		context.fill(x - 3, y - 3, x + width + 3, y + height + 3, z, 0xFF0A1217);
		ci.cancel();
	}
}
