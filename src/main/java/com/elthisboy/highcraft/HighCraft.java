package com.elthisboy.highcraft;

import com.elthisboy.highcraft.init.BlockInit;
import com.elthisboy.highcraft.init.ItemGroupInit;
import com.elthisboy.highcraft.init.ItemInit;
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

		BlockInit.load();
		ItemInit.load();
		ItemGroupInit.load();

		LOGGER.info("HighCraft: Mental Journey loaded");
	}
	public static Identifier id(String path){
		return Identifier.of(MOD_ID,path);
	}

}