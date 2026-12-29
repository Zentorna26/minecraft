package com.petrik.menu.mixin;

import com.petrik.menu.inventory.InventorySkin;
import com.petrik.menu.ui.Theme;
import net.minecraft.client.gui.tooltip.TooltipBackgroundRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(TooltipBackgroundRenderer.class)
public abstract class TooltipBackgroundRendererMixin {
	@ModifyConstant(method = "render", constant = @Constant(intValue = 0xF0100010), require = 0)
	private static int petrik$fill(int color) {
		return petrik$themed() ? 0xF00A1217 : color;
	}

	@ModifyConstant(method = "render", constant = @Constant(intValue = 0x505000FF), require = 0)
	private static int petrik$borderTop(int color) {
		return petrik$themed() ? Theme.COPPER : color;
	}

	@ModifyConstant(method = "render", constant = @Constant(intValue = 0x5028007F), require = 0)
	private static int petrik$borderBottom(int color) {
		return petrik$themed() ? Theme.COPPER_DARK : color;
	}

	@Unique
	private static boolean petrik$themed() {
		return Theme.styled() || InventorySkin.open();
	}
}
