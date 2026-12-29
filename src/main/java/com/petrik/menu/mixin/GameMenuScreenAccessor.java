package com.petrik.menu.mixin;

import net.minecraft.client.gui.screen.GameMenuScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameMenuScreen.class)
public interface GameMenuScreenAccessor {
	@Accessor("showMenu")
	boolean petrik$showMenu();

	@Invoker("disconnect")
	void petrik$disconnect();
}
