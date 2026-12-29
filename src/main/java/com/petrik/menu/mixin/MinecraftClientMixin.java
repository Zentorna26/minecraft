package com.petrik.menu.mixin;

import com.petrik.menu.inventory.InventoryScale;
import com.petrik.menu.screen.PetrikPauseScreen;
import com.petrik.menu.screen.PetrikTitleScreen;
import com.petrik.menu.screen.PetrikWorldsScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
	@Shadow
	public ClientWorld world;

	/** Swaps the game's own screens for the custom ones, wherever they are opened from. */
	@ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
	private Screen petrik$swap(Screen screen) {
		Screen next = this.petrik$replacement(screen);
		InventoryScale.onScreen(next);
		return next;
	}

	@ModifyArg(method = "onResolutionChanged", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/Window;setScaleFactor(D)V"))
	private double petrik$keepInventorySize(double scale) {
		return InventoryScale.onResize(scale);
	}

	@Unique
	private Screen petrik$replacement(Screen screen) {
		if (screen == null) return this.world == null ? new PetrikTitleScreen() : null;
		if (screen.getClass() == TitleScreen.class) return new PetrikTitleScreen();
		if (screen.getClass() == SelectWorldScreen.class) return new PetrikWorldsScreen(((SelectWorldScreenAccessor) screen).petrik$parent());
		if (screen.getClass() == GameMenuScreen.class && ((GameMenuScreenAccessor) screen).petrik$showMenu()) return new PetrikPauseScreen();
		return screen;
	}
}
