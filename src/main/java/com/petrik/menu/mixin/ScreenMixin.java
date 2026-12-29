package com.petrik.menu.mixin;

import com.petrik.menu.ui.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
	@Inject(method = "renderWithTooltip", at = @At("HEAD"))
	private void petrik$begin(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		Theme.begin((Screen) (Object) this);
	}

	@Inject(method = "renderWithTooltip", at = @At("RETURN"))
	private void petrik$end(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		Theme.end();
	}

	@Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
	private void petrik$background(DrawContext context, CallbackInfo ci) {
		if (!Theme.styled()) return;
		Theme.background(context);
		ci.cancel();
	}

	@Inject(method = "renderBackgroundTexture", at = @At("HEAD"), cancellable = true)
	private void petrik$texture(DrawContext context, CallbackInfo ci) {
		if (!Theme.styled()) return;
		Theme.scene(context, context.getScaledWindowWidth(), context.getScaledWindowHeight());
		context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), 0xB80A141B);
		ci.cancel();
	}
}
