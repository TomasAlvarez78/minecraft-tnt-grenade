package com.sexto.tntgrenade;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TntGrenadeMod implements ModInitializer {
	public static final String MOD_ID = "tnt_grenade";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		TntGrenadeHandler.register();
		LOGGER.info("TNT Grenade mod initialized.");
	}
}
