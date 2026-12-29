package com.petrik.menu.mixin;

import java.util.List;

import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(WorldListWidget.class)
public interface WorldListWidgetInvoker {
	@Invoker("tryGet")
	List<LevelSummary> petrik$tryGet();

	@Invoker("show")
	void petrik$show(List<LevelSummary> levels);

	@Accessor("levels")
	List<LevelSummary> petrik$levels();
}
