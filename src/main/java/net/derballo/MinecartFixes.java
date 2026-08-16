package net.derballo;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MinecartFixes implements ModInitializer {
	public static final String MOD_ID = "minecartfixes";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("My code is loaded.");
	}
}