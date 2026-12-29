package com.petrik.menu.ui;

import java.text.DateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.CreditsScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.gui.screen.ingame.BookScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Colours, shared drawing and the switch that says whether the current screen is restyled. */
public final class Theme {
	public static final Identifier SCENE = new Identifier("petrik", "textures/gui/scene.png");
	public static final Identifier UI_FONT = new Identifier("petrik", "ui");
	public static final Identifier TITLE_FONT = new Identifier("petrik", "title");

	public static final int TEXT = 0xFFF4E9D8;
	public static final int TEXT_DISABLED = 0xFF8FA3A2;
	public static final int TEXT_SOFT = 0xFFC5D3CC;
	public static final int MINT = 0xFF9FD6C4;
	public static final int DARK_TEXT = 0xFF1B1410;
	public static final int DANGER = 0xFFFFA48C;
	public static final int PANEL = 0xFF17292F;
	public static final int PANEL_HOVER = 0xFF25424A;
	public static final int PANEL_OFF = 0xFF131F24;
	public static final int PANEL_DEEP = 0xFF101E24;
	public static final int FIELD = 0xFF0E1B26;
	public static final int LINE = 0xFF35565C;
	public static final int LINE_OFF = 0xFF243A3F;
	public static final int COPPER = 0xFFF2A255;
	public static final int COPPER_HOVER = 0xFFFFBE78;
	public static final int COPPER_DARK = 0xFFA9552A;

	private static boolean styled;
	private static boolean backgroundDrawn;

	private Theme() {
	}

	/** Called when a screen starts drawing. */
	public static void begin(Screen screen) {
		styled = shouldStyle(screen);
		backgroundDrawn = false;
	}

	public static void end() {
		styled = false;
	}

	public static boolean styled() {
		return styled;
	}

	/** Menus of the game itself, Mod Menu, Sodium and Iris. Inventories, chat and other mods stay untouched. */
	private static boolean shouldStyle(Screen screen) {
		if (screen instanceof HandledScreen || screen instanceof ChatScreen || screen instanceof BookScreen
				|| screen instanceof BookEditScreen || screen instanceof AbstractSignEditScreen || screen instanceof CreditsScreen) {
			return false;
		}
		String name = screen.getClass().getName();
		return name.startsWith("net.minecraft.") || name.startsWith("com.petrik.")
				|| name.startsWith("com.terraformersmc.modmenu.") || name.startsWith("me.jellysquid.mods.sodium.")
				|| name.startsWith("net.coderbot.iris.") || name.startsWith("net.irisshaders.");
	}

	/** The artwork, scaled to cover the window, with the ground kept at the bottom. */
	public static void scene(DrawContext context, int width, int height) {
		float scale = Math.max(width / 320f, height / 180f);
		int w = (int) Math.ceil(320 * scale);
		int h = (int) Math.ceil(180 * scale);
		context.drawTexture(SCENE, (width - w) * 3 / 4, height - h, w, h, 0f, 0f, 320, 180, 320, 180);
		backgroundDrawn = true;
	}

	/** Backdrop of the settings and other ordinary menus. */
	public static void background(DrawContext context) {
		MinecraftClient client = MinecraftClient.getInstance();
		int width = context.getScaledWindowWidth();
		int height = context.getScaledWindowHeight();
		if (client.world != null) {
			context.fill(0, 0, width, height, 0xA80A141B);
			backgroundDrawn = true;
		} else {
			scene(context, width, height);
			context.fill(0, 0, width, height, 0xB80A141B);
		}
	}

	/** Some screens rely on their list to paint the backdrop. */
	public static void ensureBackground(DrawContext context) {
		if (!backgroundDrawn) background(context);
	}

	public static void box(DrawContext context, int x, int y, int width, int height, int line, int fill) {
		context.fill(x, y, x + width, y + height, line);
		context.fill(x + 1, y + 1, x + width - 1, y + height - 1, fill);
	}

	public static void button(DrawContext context, int x, int y, int width, int height, boolean active, boolean selected) {
		if (!active) box(context, x, y, width, height, LINE_OFF, PANEL_OFF);
		else if (selected) box(context, x, y, width, height, COPPER, PANEL_HOVER);
		else box(context, x, y, width, height, LINE, PANEL);
	}

	public static void primary(DrawContext context, int x, int y, int width, int height, boolean active, boolean selected) {
		context.fill(x, y, x + width, y + height, active ? COPPER_DARK : LINE_OFF);
		context.fill(x, y, x + width, y + height - 2, active ? (selected ? COPPER_HOVER : COPPER) : PANEL_OFF);
	}

	public static MutableText titleText(String text) {
		return Text.literal(text).styled(style -> style.withFont(TITLE_FONT));
	}

	/** Heading letters with the copper edge underneath. */
	public static void title(DrawContext context, TextRenderer renderer, Text text, int x, int y, float scale) {
		context.getMatrices().push();
		context.getMatrices().translate(x, y, 0);
		context.getMatrices().scale(scale, scale, 1);
		context.drawText(renderer, text, 0, 1, COPPER_DARK, false);
		context.draw();
		context.drawText(renderer, text, 0, 0, TEXT, false);
		context.draw();
		context.getMatrices().pop();
	}

	/** Largest scale, up to max, at which the text is no wider than the space. */
	public static float fit(TextRenderer renderer, Text text, int space, float max) {
		return Math.min(max, space / (float) Math.max(1, renderer.getWidth(text)));
	}

	public static Text ago(long time) {
		long minutes = Math.max(0, (System.currentTimeMillis() - time) / 60000L);
		if (minutes < 1) return Text.translatable("petrik.time.now");
		if (minutes < 60) return Text.translatable("petrik.time.minutes", minutes);
		LocalDate day = Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()).toLocalDate();
		long days = ChronoUnit.DAYS.between(day, LocalDate.now());
		if (days <= 0 || minutes < 360) return Text.translatable("petrik.time.hours", minutes / 60);
		if (days == 1) return Text.translatable("petrik.time.yesterday");
		if (days < 7) return Text.translatable("petrik.time.days", days);
		return Text.literal(DateFormat.getDateInstance(DateFormat.SHORT).format(new Date(time)));
	}

	public static boolean hasModMenu() {
		return FabricLoader.getInstance().isModLoaded("modmenu");
	}

	public static void openMods(Screen parent) {
		try {
			Object screen = Class.forName("com.terraformersmc.modmenu.api.ModMenuApi")
					.getMethod("createModsScreen", Screen.class).invoke(null, parent);
			MinecraftClient.getInstance().setScreen((Screen) screen);
		} catch (ReflectiveOperationException | LinkageError e) {
			org.slf4j.LoggerFactory.getLogger("petrik").warn("Could not open the mod list", e);
		}
	}
}
