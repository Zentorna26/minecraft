package com.petrik.menu.mixin;

import com.petrik.menu.inventory.InventorySkin;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
	@Inject(method = "drawSlotHighlight", at = @At("HEAD"), cancellable = true)
	private static void petrik$highlight(DrawContext context, int x, int y, int z, CallbackInfo ci) {
		if (!InventorySkin.open()) return;
		InventorySkin.highlight(context, x, y);
		ci.cancel();
	}
}
