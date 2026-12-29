package com.petrik.menu.mixin;

import com.petrik.menu.ui.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.WorldGenerationProgressTracker;
import net.minecraft.client.gui.screen.LevelLoadingScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelLoadingScreen.class)
public abstract class LevelLoadingScreenMixin extends Screen {
	@Shadow @Final private WorldGenerationProgressTracker progressProvider;
	@Shadow private long lastNarrationTime;

	@Unique
	private final Text petrik$tip = Text.translatable("petrik.tip." + (int) (Math.random() * 3));

	private LevelLoadingScreenMixin(Text title) {
		super(title);
	}

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void petrik$render(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		ci.cancel();
		long now = Util.getMeasuringTimeMs();
		if (now - this.lastNarrationTime > 2000L) {
			this.lastNarrationTime = now;
			this.narrateScreenIfNarrationEnabled(true);
		}

		Theme.scene(context, this.width, this.height);
		int margin = Math.max(12, this.width / 18);
		int inner = this.width - margin * 2;
		if (this.client.getServer() != null) {
			Text name = Theme.titleText(this.client.getServer().getSaveProperties().getLevelName());
			Theme.title(context, this.textRenderer, name, margin, 26, Theme.fit(this.textRenderer, name, inner / 2, 1.8f));
		}
		context.drawText(this.textRenderer, Text.translatable("petrik.preparing"), margin, 48, Theme.MINT, false);

		int top = this.height - 46;
		context.fill(0, top, this.width, this.height, Theme.PANEL_DEEP);
		context.fill(0, top, this.width, top + 1, Theme.LINE);
		int percent = Math.max(0, Math.min(100, this.progressProvider.getProgressPercentage()));
		String label = percent + "%";
		context.drawText(this.textRenderer, label, this.width - margin - this.textRenderer.getWidth(label), top + 9, Theme.COPPER, false);
		context.drawText(this.textRenderer, this.petrik$tip, margin, top + 9, Theme.TEXT_SOFT, false);

		int y = top + 24;
		Theme.box(context, margin, y, inner, 11, Theme.LINE, Theme.FIELD);
		int filled = (inner - 4) * percent / 100;
		for (int x = 0; x < filled; x += 8) {
			context.fill(margin + 2 + x, y + 2, margin + 2 + Math.min(x + 7, filled), y + 9, Theme.COPPER);
		}
	}
}
