package com.petrik.menu.screen;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.petrik.menu.mixin.ScreenAccessor;
import com.petrik.menu.ui.MenuButton;
import com.petrik.menu.ui.MenuButton.Kind;
import com.petrik.menu.ui.Theme;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerWarningScreen;
import net.minecraft.client.gui.screen.option.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.resource.language.LanguageDefinition;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.level.storage.LevelSummary;

/** Extends the game's own title screen, so other mods still recognise it as one. */
public class PetrikTitleScreen extends TitleScreen {
	private static final Text COPYRIGHT = Text.literal("Copyright Mojang AB. Do not distribute!");

	private MenuButton continueButton;
	private MenuButton singleplayer;
	private MenuButton multiplayer;
	private MenuButton mods;
	private MenuButton options;
	private MenuButton quit;
	private MenuButton language;
	private CompletableFuture<List<LevelSummary>> worlds;
	private LevelSummary lastWorld;
	private Identifier skin;

	public PetrikTitleScreen() {
		super(false);
	}

	@Override
	protected void init() {
		this.lastWorld = null;
		this.continueButton = this.addDrawableChild(new MenuButton(Text.translatable("petrik.continue"), Kind.PRIMARY, false, b -> this.continueGame()));
		this.continueButton.setDetail(Text.translatable("petrik.continue.none"));
		this.continueButton.active = false;
		this.singleplayer = this.button("petrik.singleplayer", () -> this.client.setScreen(new SelectWorldScreen(this)));
		this.multiplayer = this.button("petrik.multiplayer", () -> this.client.setScreen(
				this.client.options.skipMultiplayerWarning ? new MultiplayerScreen(this) : new MultiplayerWarningScreen(this)));
		this.multiplayer.active = this.client.isMultiplayerEnabled();
		this.mods = Theme.hasModMenu() ? this.button("petrik.mods", () -> Theme.openMods(this)) : null;
		this.options = this.button("petrik.options", () -> this.client.setScreen(new OptionsScreen(this, this.client.options)));
		this.quit = this.button("petrik.quit", () -> this.client.scheduleStop());

		LanguageDefinition current = this.client.getLanguageManager().getLanguage(this.client.getLanguageManager().getLanguage());
		Text name = current == null ? Text.literal("English") : current.getDisplayText();
		this.language = this.addDrawableChild(new MenuButton(Text.translatable("petrik.language", name), Kind.NORMAL, true,
				b -> this.client.setScreen(new LanguageOptionsScreen(this, this.client.options, this.client.getLanguageManager()))));

		this.skin = this.client.getSkinProvider().loadSkin(this.client.getSession().getProfile());
		this.loadWorlds();
	}

	private MenuButton button(String key, Runnable action) {
		return this.addDrawableChild(new MenuButton(Text.translatable(key), Kind.NORMAL, false, b -> action.run()));
	}

	private void loadWorlds() {
		try {
			this.worlds = this.client.getLevelStorage().loadSummaries(this.client.getLevelStorage().getLevelList());
		} catch (Exception e) {
			this.worlds = null;
		}
	}

	private void checkWorlds() {
		if (this.worlds == null || !this.worlds.isDone()) return;
		if (!this.worlds.isCompletedExceptionally() && !this.worlds.isCancelled()) {
			this.lastWorld = this.worlds.join().stream().max(Comparator.comparingLong(LevelSummary::getLastPlayed)).orElse(null);
			if (this.lastWorld != null) {
				this.continueButton.active = true;
				this.continueButton.setDetail(Text.literal(this.lastWorld.getDisplayName() + ", ").append(Theme.ago(this.lastWorld.getLastPlayed()).getString().toLowerCase()));
			}
		}
		this.worlds = null;
	}

	private void continueGame() {
		LevelSummary world = this.lastWorld;
		if (world == null) return;
		if (world.isUnavailable() || world.isDifferentVersion() || world.requiresConversion()) {
			// The world list explains the problem and offers a backup.
			this.client.setScreen(new SelectWorldScreen(this));
			return;
		}
		this.client.setScreenAndRender(new MessageScreen(Text.translatable("selectWorld.data_read")));
		this.client.createIntegratedServerLoader().start(this, world.getName());
	}

	private int left() {
		return Math.max(12, this.width / 18);
	}

	private int column() {
		return Math.min(230, Math.max(140, this.width * 33 / 100));
	}

	/** Runs every frame, because Mod Menu moves the buttons of every title screen. */
	private void layout() {
		int x = this.left();
		int w = this.column();
		int y = Math.max(72, this.height * 30 / 100);
		this.continueButton.place(x, y, w, 28);
		this.singleplayer.place(x, y += 32, w, 20);
		this.multiplayer.place(x, y += 24, w, 20);
		y += 24;
		if (this.mods != null) {
			int small = w * 2 / 5 - 2;
			this.mods.place(x, y, small, 20);
			this.options.place(x + small + 4, y, w - small - 4, 20);
		} else {
			this.options.place(x, y, w, 20);
		}
		this.quit.place(x, y + 24, w * 2 / 5 + 14, 20);
		int lw = Math.min(170, this.textRenderer.getWidth(this.language.getMessage()) + 16);
		this.language.place(this.width - lw - 12, this.height - 38, lw, 20);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		this.checkWorlds();
		this.layout();
		Theme.scene(context, this.width, this.height);

		int x = this.left();
		int bottom = this.continueButton.getY();
		Text first = Theme.titleText("Petrik");
		Text second = Theme.titleText("Kapustochka");
		float scale = Theme.fit(this.textRenderer, second, this.column(), 3f);
		int line = Math.round(scale * 11);
		int y = bottom - 18 - line * 2;
		Theme.title(context, this.textRenderer, first, x, y, scale);
		Theme.title(context, this.textRenderer, second, x, y + line, scale);
		context.drawText(this.textRenderer, Text.translatable("petrik.subtitle"), x, bottom - 14, Theme.MINT, false);

		String nick = this.client.getSession().getUsername();
		int nickWidth = this.textRenderer.getWidth(nick) + 32;
		int nickX = this.width - nickWidth - 12;
		Theme.box(context, nickX, 12, nickWidth, 24, Theme.LINE, Theme.PANEL);
		PlayerSkinDrawer.draw(context, this.skin, nickX + 4, 16, 16);
		context.drawText(this.textRenderer, nick, nickX + 25, 20, Theme.TEXT, false);

		context.drawText(this.textRenderer, "Minecraft " + SharedConstants.getGameVersion().getName() + ", Fabric", x, this.height - 13, Theme.TEXT, false);
		context.drawText(this.textRenderer, COPYRIGHT, this.width - this.textRenderer.getWidth(COPYRIGHT) - 12, this.height - 13, Theme.TEXT, false);

		for (Drawable drawable : List.copyOf(((ScreenAccessor) (Screen) this).petrik$drawables())) {
			drawable.render(context, mouseX, mouseY, delta);
		}
	}
}
