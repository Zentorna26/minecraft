package com.petrik.menu.mixin;

import com.petrik.menu.ui.Theme;
import net.minecraft.client.gui.widget.TabNavigationWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(TabNavigationWidget.class)
public abstract class TabNavigationWidgetMixin {
	@ModifyConstant(method = "render", constant = @Constant(intValue = 0xFF000000), require = 0)
	private int petrik$bar(int color) {
		return Theme.styled() ? Theme.PANEL_DEEP : color;
	}
}
