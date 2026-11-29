package com.sexto.tntgrenade.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * Optional Mod Menu integration.
 * Fabric only loads this entrypoint when Mod Menu is installed, so TNT Grenade works cleanly with or without Mod Menu.
 */
public class TntGrenadeModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return TntGrenadeConfigScreen::new;
	}
}
