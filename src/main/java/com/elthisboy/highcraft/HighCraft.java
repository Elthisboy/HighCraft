package com.elthisboy.highcraft;

import com.elthisboy.highcraft.init.ItemGroupInit;
import net.fabricmc.api.ModInitializer;

import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HighCraft implements ModInitializer {
	public static final String MOD_ID = "highcraft";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Loading...");

		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.
		ItemGroupInit.load();

		LOGGER.info("HighCraft: Mental Journey loaded");
	}
	public static Identifier id(String path){
		return Identifier.of(MOD_ID,path);
	}

}