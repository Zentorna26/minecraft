package com.petrik.menu.mixin;

import com.petrik.menu.ui.Theme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.Style;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** While a restyled menu is drawing, ordinary text uses the mod's font. In-game text keeps the usual one. */
@Mixin(TextRenderer.class)
public abstract class TextRendererMixin {
	@ModifyVariable(method = "getFontStorage", at = @At("HEAD"), argsOnly = true)
	private Identifier petrik$font(Identifier id) {
		return Theme.styled() && Style.DEFAULT_FONT_ID.equals(id) ? Theme.UI_FONT : id;
	}
}
