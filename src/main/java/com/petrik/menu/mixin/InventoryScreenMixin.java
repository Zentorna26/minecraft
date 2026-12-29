package com.petrik.menu.mixin;

import com.petrik.menu.inventory.InventorySkin;
import com.petrik.menu.ui.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/** If another mod already replaces one of these spots, that part keeps the other mod's look. */
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {
	@Redirect(method = "drawBackground", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIIIII)V"))
	private void petrik$panel(DrawContext context, Identifier texture, int x, int y, int u, int v, int width, int height) {
		InventorySkin.panel(context, ((InventoryScreen) (Object) this).getScreenHandler(), x, y);
	}

	@ModifyArg(method = "drawForeground", require = 0, index = 1, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)I"))
	private Text petrik$title(Text title) {
		return title.copy().styled(style -> style.withFont(Theme.UI_FONT));
	}

	@ModifyArg(method = "drawForeground", require = 0, index = 4, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)I"))
	private int petrik$titleColor(int color) {
		return Theme.MINT;
	}
}
