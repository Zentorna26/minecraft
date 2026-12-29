package com.petrik.menu;

import com.petrik.menu.inventory.InventoryScale;
import net.fabricmc.api.ClientModInitializer;

public final class PetrikMenu implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		InventoryScale.register();
		if (Boolean.getBoolean("petrik.shots")) {
			// Development only: this class is left out of the released jar.
			try {
				Class.forName("com.petrik.menu.dev.Shots").getMethod("start").invoke(null);
			} catch (ReflectiveOperationException e) {
				throw new RuntimeException(e);
			}
		}
	}
}
