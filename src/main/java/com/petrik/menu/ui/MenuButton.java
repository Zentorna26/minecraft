package com.petrik.menu.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuButton extends ButtonWidget {
	public enum Kind { NORMAL, PRIMARY, DANGER }

	private final Kind kind;
	private final boolean centered;
	private Text detail;

	public MenuButton(Text message, Kind kind, boolean centered, PressAction action) {
		super(0, 0, 100, 20, message, action, DEFAULT_NARRATION_SUPPLIER);
		this.kind = kind;
		this.centered = centered;
	}

	public void setDetail(Text detail) {
		this.detail = detail;
	}

	public MenuButton place(int x, int y, int width, int height) {
		this.setX(x);
		this.setY(y);
		this.setWidth(width);
		this.height = height;
		return this;
	}

	@Override
	protected void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
		int x = this.getX();
		int y = this.getY();
		boolean primary = this.kind == Kind.PRIMARY;
		if (primary) Theme.primary(context, x, y, this.width, this.height, this.active, this.isSelected());
		else Theme.button(context, x, y, this.width, this.height, this.active, this.isSelected());

		int color = !this.active ? Theme.TEXT_DISABLED : primary ? Theme.DARK_TEXT : this.kind == Kind.DANGER ? Theme.DANGER : Theme.TEXT;
		TextRenderer renderer = MinecraftClient.getInstance().textRenderer;
		int bottom = y + this.height - (primary ? 2 : 0);
		if (this.detail != null) {
			this.line(context, renderer, this.getMessage(), y + 2, y + 13, color);
			this.line(context, renderer, this.detail, y + 13, y + 24, color);
		} else {
			this.line(context, renderer, this.getMessage(), y, bottom, color);
		}
	}

	private void line(DrawContext context, TextRenderer renderer, Text text, int top, int bottom, int color) {
		int pad = this.centered ? 3 : 6;
		int left = this.getX() + pad;
		int right = this.getX() + this.width - pad;
		if (!this.centered && renderer.getWidth(text) <= right - left) {
			context.drawText(renderer, text, left, (top + bottom - 9) / 2 + 1, color, false);
			return;
		}
		if (renderer.getWidth(text) <= right - left) {
			context.drawText(renderer, text, (left + right - renderer.getWidth(text)) / 2, (top + bottom - 9) / 2 + 1, color, false);
			return;
		}
		drawScrollableText(context, renderer, text, left, top, right, bottom, color);
	}
}
