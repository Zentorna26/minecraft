package com.petrik.menu.mixin;

import com.petrik.menu.ui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SliderWidget.class)
public abstract class SliderWidgetMixin extends ClickableWidget {
	private SliderWidgetMixin(int x, int y, int width, int height, Text message) {
		super(x, y, width, height, message);
	}

	@Shadow
	protected double value;

	@Inject(method = "renderButton", at = @At("HEAD"), cancellable = true)
	private void petrik$render(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (!Theme.styled()) return;
		int x = this.getX();
		int y = this.getY();
		int handle = x + (int) (this.value * (this.width - 6));
		Theme.box(context, x, y, this.width, this.height, this.isSelected() ? Theme.COPPER : Theme.LINE, Theme.FIELD);
		context.fill(x + 1, y + 1, handle, y + this.height - 1, 0xFF5A3A26);
		context.fill(handle, y, handle + 6, y + this.height, Theme.COPPER_DARK);
		context.fill(handle, y, handle + 6, y + this.height - 2, this.isSelected() ? Theme.COPPER_HOVER : Theme.COPPER);
		this.drawScrollableText(context, MinecraftClient.getInstance().textRenderer, 4, this.active ? Theme.TEXT : Theme.TEXT_DISABLED);
		ci.cancel();
	}
}
