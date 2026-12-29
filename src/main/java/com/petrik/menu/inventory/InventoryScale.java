package com.petrik.menu.inventory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

import com.petrik.menu.mixin.HandledScreenAccessor;
import com.petrik.menu.ui.MenuButton;
import com.petrik.menu.ui.MenuButton.Kind;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.util.Window;
import net.minecraft.item.ItemGroup;
import net.minecraft.text.Text;
import org.slf4j.LoggerFactory;

/**
 * The player's own size for the inventory window. While it is open the game's interface scale is
 * changed, so slots, the cursor, tooltips and item lists of other mods all stay in agreement.
 */
public final class InventoryScale {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("petrik-menu.properties");
	private static final String KEY = "inventory_size";
	/** Window with its frame, in interface pixels. */
	private static final int NEED_WIDTH = 184;
	private static final int NEED_HEIGHT = 174;
	/** The creative one is wider and has tabs above and below. */
	private static final int NEED_WIDTH_CREATIVE = 201;
	private static final int NEED_HEIGHT_CREATIVE = 194;

	/** Steps above or below the normal interface scale. */
	private static int steps;
	private static boolean applied;

	private InventoryScale() {
	}

	public static void register() {
		load();
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen.getClass() == InventoryScreen.class || screen.getClass() == CreativeInventoryScreen.class) addControls(screen);
		});
	}

	private static void addControls(Screen screen) {
		boolean creative = screen instanceof CreativeInventoryScreen;
		int panelWidth = creative ? CreativeSkin.WIDTH : 176;
		int panelHeight = creative ? CreativeSkin.HEIGHT : 166;
		HandledScreenAccessor place = (HandledScreenAccessor) screen;
		MenuButton smaller = new MenuButton(Text.literal("-"), Kind.NORMAL, true, b -> change(-1));
		MenuButton bigger = new MenuButton(Text.literal("+"), Kind.NORMAL, true, b -> change(1));
		smaller.setTooltip(Tooltip.of(Text.translatable("petrik.inventory.smaller")));
		bigger.setTooltip(Tooltip.of(Text.translatable("petrik.inventory.bigger")));
		smaller.active = scaleFor(steps - 1) < scaleFor(steps);
		bigger.active = scaleFor(steps + 1) > scaleFor(steps);
		Screens.getButtons(screen).addAll(List.of(smaller, bigger));

		// The window slides sideways when the recipe book opens.
		ScreenEvents.beforeRender(screen).register((s, context, mouseX, mouseY, delta) -> {
			if (creative) {
				// The search field needs that spot; Ctrl + wheel still works there.
				boolean free = CreativeSkin.tabType() != ItemGroup.Type.SEARCH;
				smaller.visible = free;
				bigger.visible = free;
				smaller.place(place.petrik$x() + 141, place.petrik$y() + 3, 13, 12);
				bigger.place(place.petrik$x() + 156, place.petrik$y() + 3, 13, 12);
				return;
			}
			smaller.place(place.petrik$x() + 137, place.petrik$y() + 62, 15, 16);
			bigger.place(place.petrik$x() + 154, place.petrik$y() + 62, 15, 16);
		});
		ScreenMouseEvents.allowMouseScroll(screen).register((s, mouseX, mouseY, horizontal, vertical) -> {
			boolean inside = mouseX >= place.petrik$x() && mouseX < place.petrik$x() + panelWidth
					&& mouseY >= place.petrik$y() && mouseY < place.petrik$y() + panelHeight;
			if (!inside || vertical == 0 || !Screen.hasControlDown()) return true;
			change(vertical > 0 ? 1 : -1);
			return false;
		});
	}

	/** Makes the window one step bigger or smaller and remembers it. */
	public static void change(int by) {
		int current = scaleFor(steps);
		if (scaleFor(steps + by) == current) return;
		// Count from what is really on the screen, in case the window got smaller since.
		steps = current + by - normalScale();
		save();
		MinecraftClient client = MinecraftClient.getInstance();
		client.send(() -> {
			Screen screen = client.currentScreen;
			if (!isInventory(screen)) return;
			Window window = client.getWindow();
			window.setScaleFactor(scaleFor(steps));
			applied = true;
			screen.resize(client, window.getScaledWidth(), window.getScaledHeight());
		});
	}

	/** Called just before a screen opens or closes. */
	public static void onScreen(Screen next) {
		MinecraftClient client = MinecraftClient.getInstance();
		boolean inventory = isInventory(next);
		if (inventory && steps != 0) {
			client.getWindow().setScaleFactor(scaleFor(steps));
			applied = true;
		} else if (!inventory && applied) {
			client.getWindow().setScaleFactor(normalScale());
			applied = false;
		}
	}

	/** Keeps the chosen size when the game window is resized with the inventory open. */
	public static double onResize(double normal) {
		if (steps == 0 || !isInventory(MinecraftClient.getInstance().currentScreen)) return normal;
		applied = true;
		return scaleFor(steps);
	}

	private static boolean isInventory(Screen screen) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (screen instanceof CreativeInventoryScreen) return true;
		return screen != null && screen.getClass() == InventoryScreen.class
				&& client.interactionManager != null && !client.interactionManager.hasCreativeInventory();
	}

	private static int normalScale() {
		MinecraftClient client = MinecraftClient.getInstance();
		return client.getWindow().calculateScaleFactor(client.options.getGuiScale().getValue(), client.forcesUnicodeFont());
	}

	private static int scaleFor(int steps) {
		MinecraftClient client = MinecraftClient.getInstance();
		Window window = client.getWindow();
		int normal = normalScale();
		boolean creative = client.interactionManager != null && client.interactionManager.hasCreativeInventory();
		int max = Math.max(normal, Math.min(window.getFramebufferWidth() / (creative ? NEED_WIDTH_CREATIVE : NEED_WIDTH),
				window.getFramebufferHeight() / (creative ? NEED_HEIGHT_CREATIVE : NEED_HEIGHT)));
		return Math.max(1, Math.min(max, normal + steps));
	}

	private static void load() {
		if (!Files.isRegularFile(FILE)) return;
		Properties properties = new Properties();
		try (Reader reader = Files.newBufferedReader(FILE)) {
			properties.load(reader);
			steps = Math.max(-8, Math.min(8, Integer.parseInt(properties.getProperty(KEY, "0").trim())));
		} catch (IOException | IllegalArgumentException e) {
			LoggerFactory.getLogger("petrik").warn("Could not read {}", FILE, e);
		}
	}

	private static void save() {
		Properties properties = new Properties();
		properties.setProperty(KEY, Integer.toString(steps));
		try (Writer writer = Files.newBufferedWriter(FILE)) {
			properties.store(writer, "Petrik Kapustochka Menu");
		} catch (IOException e) {
			LoggerFactory.getLogger("petrik").warn("Could not save {}", FILE, e);
		}
	}
}
