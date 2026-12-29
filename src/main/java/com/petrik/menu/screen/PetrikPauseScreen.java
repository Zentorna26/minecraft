package com.petrik.menu.screen;

import java.util.List;

import com.petrik.menu.mixin.GameMenuScreenAccessor;
import com.petrik.menu.mixin.ScreenAccessor;
import com.petrik.menu.ui.MenuButton;
import com.petrik.menu.ui.MenuButton.Kind;
import com.petrik.menu.ui.Theme;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.OpenToLanScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.screen.advancement.AdvancementsScreen;
import net.minecraft.client.gui.screen.multiplayer.SocialInteractionsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.text.Text;

public class PetrikPauseScreen extends GameMenuScreen {
	private MenuButton resume;
	private MenuButton advancements;
	private MenuButton stats;
	private MenuButton mods;
	private MenuButton options;
	private MenuButton lan;
	private MenuButton leave;

	public PetrikPauseScreen() {
		super(true);
	}

	@Override
	protected void init() {
		this.resume = this.button("petrik.resume", Kind.PRIMARY, () -> {
			this.client.setScreen(null);
			this.client.mouse.lockCursor();
		});
		this.advancements = this.button("petrik.advancements", Kind.NORMAL,
				() -> this.client.setScreen(new AdvancementsScreen(this.client.player.networkHandler.getAdvancementHandler())));
		this.stats = this.button("petrik.stats", Kind.NORMAL,
				() -> this.client.setScreen(new StatsScreen(this, this.client.player.getStatHandler())));
		this.mods = Theme.hasModMenu() ? this.button("petrik.mods", Kind.NORMAL, () -> Theme.openMods(this)) : null;
		this.options = this.button("petrik.options", Kind.NORMAL, () -> this.client.setScreen(new OptionsScreen(this, this.client.options)));
		boolean canOpen = this.client.isIntegratedServerRunning() && !this.client.getServer().isRemote();
		this.lan = canOpen
				? this.button("petrik.lan", Kind.NORMAL, () -> this.client.setScreen(new OpenToLanScreen(this)))
				: this.button("petrik.social", Kind.NORMAL, () -> this.client.setScreen(new SocialInteractionsScreen()));
		this.leave = this.button(this.client.isInSingleplayer() ? "petrik.save_quit" : "petrik.disconnect", Kind.NORMAL, () -> {
			this.leave.active = false;
			this.client.getAbuseReportContext().tryShowDraftScreen(this.client, this,
					() -> ((GameMenuScreenAccessor) (GameMenuScreen) this).petrik$disconnect(), true);
		});
	}

	private MenuButton button(String key, Kind kind, Runnable action) {
		return this.addDrawableChild(new MenuButton(Text.translatable(key), kind, false, b -> action.run()));
	}

	private int panel() {
		return Math.min(260, Math.max(168, this.width * 36 / 100));
	}

	private void layout() {
		int x = Math.max(12, this.width / 18);
		int w = this.panel() - x - 14;
		int y = Math.max(58, this.height * 24 / 100);
		this.resume.place(x, y, w, 24);
		this.advancements.place(x, y += 28, w, 20);
		this.stats.place(x, y += 24, w, 20);
		y += 24;
		if (this.mods != null) {
			int small = w * 2 / 5 - 2;
			this.mods.place(x, y, small, 20);
			this.options.place(x + small + 4, y, w - small - 4, 20);
		} else {
			this.options.place(x, y, w, 20);
		}
		this.lan.place(x, y + 24, w, 20);
		this.leave.place(x, Math.max(y + 52, this.height - 34), w, 20);
	}

	private String worldName() {
		if (this.client.getServer() != null) return this.client.getServer().getSaveProperties().getLevelName();
		return this.client.getCurrentServerEntry() != null ? this.client.getCurrentServerEntry().name : "";
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		this.layout();
		int panel = this.panel();
		context.fill(panel, 0, this.width, this.height, 0x8C0A141B);
		context.fill(0, 0, panel, this.height, Theme.PANEL_DEEP);
		context.fill(panel - 1, 0, panel, this.height, Theme.LINE);

		int x = this.resume.getX();
		int top = this.resume.getY();
		Text title = Text.translatable("petrik.pause").styled(style -> style.withFont(Theme.TITLE_FONT));
		Theme.title(context, this.textRenderer, title, x, top - 40, Theme.fit(this.textRenderer, title, this.resume.getWidth(), 2f));
		context.drawText(this.textRenderer, this.textRenderer.trimToWidth(this.worldName(), this.resume.getWidth()), x, top - 15, Theme.MINT, false);

		for (Drawable drawable : List.copyOf(((ScreenAccessor) (Screen) this).petrik$drawables())) {
			drawable.render(context, mouseX, mouseY, delta);
		}
	}
}
