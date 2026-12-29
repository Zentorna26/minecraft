package com.petrik.menu.dev;

import java.util.ArrayDeque;
import java.util.Deque;

import com.petrik.menu.inventory.InventoryScale;
import com.petrik.menu.mixin.CreativeInventoryScreenAccessor;
import com.petrik.menu.screen.PetrikTitleScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.LevelLoadingScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.ControlsOptionsScreen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.screen.option.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.option.SoundOptionsScreen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.GameMode;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import org.lwjgl.glfw.GLFW;

/** Walks through the menus in CI and saves a picture of each. Not part of the released jar. */
public final class Shots {
	private record Step(String name, Runnable open, int delay) {
	}

	private static final Deque<Step> STEPS = new ArrayDeque<>();
	private static Step current;
	private static int ticks;
	private static boolean loadingShot;

	public static void start() {
		MinecraftClient mc = MinecraftClient.getInstance();
		add("01_title_uk", () -> { }, 60);
		add("02_options", () -> mc.setScreen(new OptionsScreen(mc.currentScreen, mc.options)), 20);
		add("03_video", () -> mc.setScreen(new VideoOptionsScreen(mc.currentScreen, mc.options)), 20);
		add("04_sound", () -> mc.setScreen(new SoundOptionsScreen(mc.currentScreen, mc.options)), 20);
		add("05_controls", () -> mc.setScreen(new ControlsOptionsScreen(mc.currentScreen, mc.options)), 20);
		add("06_keys", () -> mc.setScreen(new KeybindsScreen(mc.currentScreen, mc.options)), 20);
		add("07_language", () -> mc.setScreen(new LanguageOptionsScreen(mc.currentScreen, mc.options, mc.getLanguageManager())), 20);
		add("08_servers", () -> mc.setScreen(new MultiplayerScreen(mc.currentScreen)), 20);
		add("08b_mods", () -> com.petrik.menu.ui.Theme.openMods(mc.currentScreen), 40);
		add("08c_sodium", () -> {
			try {
				var constructor = Class.forName("me.jellysquid.mods.sodium.client.gui.SodiumOptionsGUI").getDeclaredConstructors()[0];
				constructor.setAccessible(true);
				mc.setScreen((net.minecraft.client.gui.screen.Screen) constructor.newInstance(mc.currentScreen));
			} catch (ReflectiveOperationException e) {
				System.out.println("[petrik] no Sodium: " + e);
			}
		}, 30);
		add("09_create", () -> CreateWorldScreen.create(mc, mc.currentScreen), 60);
		add("11_pause", () -> mc.createIntegratedServerLoader().createAndStart("demo", MinecraftServer.DEMO_LEVEL_INFO,
				GeneratorOptions.DEMO_OPTIONS, WorldPresets::createDemoOptions), 40);
		add("12_video_ingame", () -> mc.setScreen(new VideoOptionsScreen(mc.currentScreen, mc.options)), 20);
		add("12b_inventory", () -> {
			var items = mc.player.getInventory();
			items.setStack(0, new ItemStack(Items.IRON_PICKAXE));
			items.setStack(2, new ItemStack(Items.TORCH, 48));
			items.setStack(9, new ItemStack(Items.COPPER_INGOT, 64));
			items.setStack(10, new ItemStack(Items.IRON_INGOT, 38));
			items.setStack(13, new ItemStack(Items.CRAFTING_TABLE, 3));
			items.setStack(20, new ItemStack(Items.REDSTONE, 12));
			mc.setScreen(new InventoryScreen(mc.player));
			// Rest the pointer on the copper ingots.
			GLFW.glfwSetCursorPos(mc.getWindow().getHandle(), 640 + (8 + 8 - 88) * 3, 360 + (84 + 8 - 83) * 3);
		}, 20);
		add("12c_inventory_big", () -> InventoryScale.change(1), 20);
		add("12d_inventory_small", () -> {
			InventoryScale.change(-1);
			InventoryScale.change(-1);
		}, 20);
		add("12e_after", () -> {
			System.out.println("[petrik] scale in inventory " + mc.getWindow().getScaleFactor());
			mc.setScreen(null);
			System.out.println("[petrik] scale after " + mc.getWindow().getScaleFactor());
			InventoryScale.change(1);
			InventoryScale.change(1);
			mc.setScreen(new InventoryScreen(mc.player));
			System.out.println("[petrik] scale reopened " + mc.getWindow().getScaleFactor());
			mc.setScreen(new GameMenuScreen(true));
			System.out.println("[petrik] scale in pause " + mc.getWindow().getScaleFactor());
		}, 20);
		add("12f_creative_wait", () -> {
			mc.setScreen(null);
			mc.getServer().execute(() -> mc.getServer().getPlayerManager().getPlayerList().get(0).changeGameMode(GameMode.CREATIVE));
		}, 20);
		add("12g_creative", () -> {
			mc.options.getGuiScale().setValue(2);
			mc.onResolutionChanged();
			mc.setScreen(new InventoryScreen(mc.player));
		}, 20);
		add("12h_creative_click_minus", () -> {
			press("-");
			mc.getToastManager().clear();
		}, 4);
		add("12h_creative_click_plus", () -> {
			System.out.println("[petrik] scale after minus " + mc.getWindow().getScaleFactor());
			press("+");
			mc.getToastManager().clear();
		}, 4);
		add("12i_creative_search", () -> tab(ItemGroup.Type.SEARCH), 20);
		add("12j_creative_own", () -> tab(ItemGroup.Type.INVENTORY), 20);
		add("12k_survival_again", () -> {
			mc.setScreen(null);
			System.out.println("[petrik] scale after creative " + mc.getWindow().getScaleFactor());
			mc.getServer().execute(() -> mc.getServer().getPlayerManager().getPlayerList().get(0).changeGameMode(GameMode.SURVIVAL));
			mc.options.getGuiScale().setValue(0);
			mc.onResolutionChanged();
		}, 20);
		add("13_title_continue", () -> {
			mc.world.disconnect();
			mc.disconnect();
			mc.setScreen(new TitleScreen());
		}, 60);
		add("14_worlds", () -> mc.setScreen(new SelectWorldScreen(mc.currentScreen)), 60);
		language("ru_ru", "15_title_ru");
		add("16_worlds_ru", () -> mc.setScreen(new SelectWorldScreen(mc.currentScreen)), 60);
		language("en_us", "17_title_en");
		ClientTickEvents.END_CLIENT_TICK.register(Shots::tick);
	}

	private static void press(String label) {
		MinecraftClient mc = MinecraftClient.getInstance();
		for (var child : mc.currentScreen.children()) {
			if (child instanceof ClickableWidget button && button.getMessage().getString().equals(label)) {
				System.out.println("[petrik] pressed " + label + ": " + mc.currentScreen.mouseClicked(button.getX() + 5, button.getY() + 5, 0));
				return;
			}
		}
		System.out.println("[petrik] no button " + label);
	}

	private static void tab(ItemGroup.Type type) {
		var screen = (CreativeInventoryScreenAccessor) MinecraftClient.getInstance().currentScreen;
		ItemGroups.getGroups().stream().filter(group -> group.getType() == type).findFirst().ifPresent(screen::petrik$setSelectedTab);
	}

	private static void language(String code, String name) {
		add(name, () -> {
			MinecraftClient mc = MinecraftClient.getInstance();
			mc.getLanguageManager().setLanguage(code);
			mc.options.language = code;
			mc.reloadResources();
			mc.setScreen(new TitleScreen());
		}, 60);
	}

	private static void add(String name, Runnable open, int delay) {
		STEPS.add(new Step(name, open, delay));
	}

	private static void tick(MinecraftClient mc) {
		if (mc.currentScreen instanceof LevelLoadingScreen && !loadingShot && ticks++ > 15) {
			loadingShot = true;
			shoot(mc, "10_loading");
		}
		if (mc.getOverlay() != null) {
			ticks = 0;
			return;
		}
		if (current == null) {
			if (!(mc.currentScreen instanceof PetrikTitleScreen)) return;
			next(mc);
			return;
		}
		if (current.name.equals("11_pause")) {
			if (mc.player == null || mc.currentScreen instanceof LevelLoadingScreen) return;
			if (!(mc.currentScreen instanceof GameMenuScreen)) {
				if (mc.currentScreen == null) mc.setScreen(new GameMenuScreen(true));
				ticks = 0;
				return;
			}
		}
		if (++ticks < current.delay) return;
		shoot(mc, current.name);
		next(mc);
	}

	private static void next(MinecraftClient mc) {
		ticks = 0;
		current = STEPS.poll();
		if (current == null) mc.scheduleStop();
		else current.open.run();
	}

	private static void shoot(MinecraftClient mc, String name) {
		ScreenshotRecorder.saveScreenshot(mc.runDirectory, name + ".png", mc.getFramebuffer(), text -> { });
		System.out.println("[petrik] shot " + name);
	}
}
