package com.petrik.menu.mixin;

import com.petrik.menu.ui.Theme;
import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(TextFieldWidget.class)
public abstract class TextFieldWidgetMixin {
	@ModifyArg(method = "renderButton", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V", ordinal = 0), index = 4)
	private int petrik$border(int color) {
		if (!Theme.styled()) return color;
		return ((TextFieldWidget) (Object) this).isFocused() ? Theme.COPPER : Theme.LINE;
	}

	@ModifyArg(method = "renderButton", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V", ordinal = 1), index = 4)
	private int petrik$fill(int color) {
		return Theme.styled() ? Theme.FIELD : color;
	}
}
