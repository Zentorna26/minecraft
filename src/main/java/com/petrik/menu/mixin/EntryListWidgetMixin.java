package com.petrik.menu.mixin;

import com.petrik.menu.ui.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.EntryListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Settings, key bindings, languages, servers: every scrolling list gets a dark panel instead of dirt. */
@Mixin(EntryListWidget.class)
public abstract class EntryListWidgetMixin {
	@Shadow protected int top;
	@Shadow protected int bottom;
	@Shadow protected int left;
	@Shadow protected int right;
	@Shadow protected int width;
	@Shadow private boolean renderBackground;
	@Shadow private boolean renderHorizontalShadows;

	@Unique
	private boolean petrik$themed;

	@Inject(method = "render", at = @At("HEAD"))
	private void petrik$panel(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (!Theme.styled()) return;
		if (this.renderBackground || this.renderHorizontalShadows) {
			this.petrik$themed = true;
			this.renderBackground = false;
			this.renderHorizontalShadows = false;
		}
		if (!this.petrik$themed) return;
		Theme.ensureBackground(context);
		context.fill(this.left, this.top, this.right, this.bottom, 0x8C101E24);
		context.fill(this.left, this.top - 1, this.right, this.top, Theme.LINE);
		context.fill(this.left, this.bottom, this.right, this.bottom + 1, Theme.LINE);
	}

	@Inject(method = "drawSelectionHighlight", at = @At("HEAD"), cancellable = true)
	private void petrik$selection(DrawContext context, int y, int entryWidth, int entryHeight, int borderColor, int fillColor, CallbackInfo ci) {
		if (!Theme.styled()) return;
		int x = this.left + (this.width - entryWidth) / 2;
		Theme.box(context, x, y - 2, entryWidth, entryHeight + 4, Theme.COPPER, Theme.PANEL_HOVER);
		ci.cancel();
	}

	@ModifyConstant(method = "render", constant = @Constant(intValue = 0xFF000000), require = 0)
	private int petrik$scrollTrack(int color) {
		return Theme.styled() ? Theme.PANEL_DEEP : color;
	}

	@ModifyConstant(method = "render", constant = @Constant(intValue = 0xFF808080), require = 0)
	private int petrik$scrollShade(int color) {
		return Theme.styled() ? Theme.COPPER_DARK : color;
	}

	@ModifyConstant(method = "render", constant = @Constant(intValue = 0xFFC0C0C0), require = 0)
	private int petrik$scrollBar(int color) {
		return Theme.styled() ? Theme.COPPER : color;
	}
}
