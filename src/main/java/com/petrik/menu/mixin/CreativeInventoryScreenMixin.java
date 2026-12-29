package com.petrik.menu.mixin;

import com.petrik.menu.inventory.CreativeSkin;
import com.petrik.menu.ui.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CreativeInventoryScreen.class)
public abstract class CreativeInventoryScreenMixin {
	/** The window itself, then the scroll bar. */
	@Redirect(method = "drawBackground", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIIIII)V"))
	private void petrik$window(DrawContext context, Identifier texture, int x, int y, int u, int v, int width, int height) {
		if (texture.getPath().endsWith("/tabs.png")) CreativeSkin.scrollBar(context, x, y, u < 244);
		else CreativeSkin.panel(context, ((CreativeInventoryScreen) (Object) this).getScreenHandler(), x, y);
	}

	@Redirect(method = "renderTabIcon", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIIIII)V"))
	private void petrik$tab(DrawContext context, Identifier texture, int x, int y, int u, int v, int width, int height) {
		CreativeSkin.tab(context, x, y, v < 64, v % 64 >= 32);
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
