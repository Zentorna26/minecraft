package com.petrik.menu.mixin;

import com.petrik.menu.inventory.InventorySkin;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TexturedButtonWidget.class)
public abstract class TexturedButtonWidgetMixin extends ClickableWidget {
	@Shadow @Final protected Identifier texture;

	private TexturedButtonWidgetMixin(int x, int y, int width, int height, Text message) {
		super(x, y, width, height, message);
	}

	@Inject(method = "renderButton", at = @At("HEAD"), cancellable = true)
	private void petrik$recipeBook(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (!InventorySkin.open() || !this.texture.getPath().equals("textures/gui/recipe_button.png")) return;
		InventorySkin.recipeButton(context, this.getX(), this.getY(), this.width, this.height, this.isSelected());
		ci.cancel();
	}
}
