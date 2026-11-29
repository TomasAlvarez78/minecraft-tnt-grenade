package com.sexto.tntgrenade;

import com.sexto.tntgrenade.command.TntGrenadeCommands;
import com.sexto.tntgrenade.config.TntGrenadeConfigManager;
import com.sexto.tntgrenade.net.ThrowTntPayload;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TntGrenadeMod implements ModInitializer {
	public static final String MOD_ID = "tnt_grenade";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		TntGrenadeConfigManager.load();
		ThrowTntPayload.registerServer();
		TntGrenadeHandler.register();
		TntGrenadeCommands.register();
		LOGGER.info("TNT Grenade mod initialized.");
	}
}
