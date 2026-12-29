package com.petrik.menu.mixin;

import com.petrik.menu.ui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CheckboxWidget.class)
public abstract class CheckboxWidgetMixin extends ClickableWidget {
	private CheckboxWidgetMixin(int x, int y, int width, int height, Text message) {
		super(x, y, width, height, message);
	}

	@Shadow
	private boolean checked;

	@Shadow
	private boolean showMessage;

	@Inject(method = "renderButton", at = @At("HEAD"), cancellable = true)
	private void petrik$render(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (!Theme.styled()) return;
		int x = this.getX();
		int y = this.getY();
		Theme.box(context, x, y, 20, this.height, this.isSelected() ? Theme.COPPER : Theme.LINE, Theme.FIELD);
		if (this.checked) context.fill(x + 5, y + 5, x + 15, y + this.height - 5, Theme.COPPER);
		if (this.showMessage) {
			context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, this.getMessage(), x + 24, y + (this.height - 8) / 2, Theme.TEXT);
		}
		ci.cancel();
	}
}
