package com.petrik.menu.mixin;

import com.petrik.menu.ui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TabButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TabButtonWidget.class)
public abstract class TabButtonWidgetMixin extends ClickableWidget {
	private TabButtonWidgetMixin(int x, int y, int width, int height, Text message) {
		super(x, y, width, height, message);
	}

	@Shadow
	public abstract boolean isCurrentTab();

	@Inject(method = "renderButton", at = @At("HEAD"), cancellable = true)
	private void petrik$render(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (!Theme.styled()) return;
		int x = this.getX();
		int y = this.getY();
		boolean current = this.isCurrentTab();
		context.fill(x + 1, y + 2, x + this.width - 1, y + this.height, current || this.isSelected() ? Theme.PANEL_HOVER : Theme.PANEL);
		if (current) context.fill(x + 1, y + this.height - 2, x + this.width - 1, y + this.height, Theme.COPPER);
		this.drawScrollableText(context, MinecraftClient.getInstance().textRenderer, 4, current ? Theme.TEXT : Theme.TEXT_SOFT);
		ci.cancel();
	}
}
