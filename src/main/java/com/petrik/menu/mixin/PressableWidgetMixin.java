package com.petrik.menu.mixin;

import com.petrik.menu.ui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PressableWidget.class)
public abstract class PressableWidgetMixin extends ClickableWidget {
	private PressableWidgetMixin(int x, int y, int width, int height, Text message) {
		super(x, y, width, height, message);
	}

	@Inject(method = "renderButton", at = @At("HEAD"), cancellable = true)
	private void petrik$render(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (!Theme.styled()) return;
		Theme.button(context, this.getX(), this.getY(), this.width, this.height, this.active, this.isSelected());
		this.drawScrollableText(context, MinecraftClient.getInstance().textRenderer, 4, this.active ? Theme.TEXT : Theme.TEXT_DISABLED);
		ci.cancel();
	}
}
