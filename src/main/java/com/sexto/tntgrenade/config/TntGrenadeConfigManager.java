package com.sexto.tntgrenade.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.sexto.tntgrenade.TntGrenadeMod;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Loads, validates, saves, and hot-reloads {@link TntGrenadeConfig} from config/tnt_grenade.json.
 */
public final class TntGrenadeConfigManager {
	public static final String FILE_NAME = "tnt_grenade.json";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static volatile TntGrenadeConfig active = TntGrenadeConfig.defaults();

	private TntGrenadeConfigManager() {
	}

	public static TntGrenadeConfig get() {
		return active;
	}

	public static Path getConfigPath() {
		return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
	}

	/**
	 * Loads config from the standard Fabric config directory, creating a default file if absent.
	 */
	public static TntGrenadeConfig load() {
		TntGrenadeConfig loaded = loadFromPath(getConfigPath());
		active = loaded;
		TntGrenadeMod.LOGGER.info(
			"Loaded TNT Grenade config (air={}, sneak={}, keybind={}, fuse={}t, cooldown={}t, speed={})",
			loaded.enableAirThrow,
			loaded.enableSneakThrow,
			loaded.enableKeybindThrow,
			loaded.fuseTicks,
			loaded.cooldownTicks,
			loaded.throwSpeed
		);
		return loaded;
	}

	/**
	 * Applies updated config immediately in-memory and writes it to disk (zero restart required).
	 */
	public static TntGrenadeConfig save(TntGrenadeConfig updated) {
		TntGrenadeConfig sanitized = (updated != null ? updated.copy() : TntGrenadeConfig.defaults()).sanitize();
		active = sanitized;
		saveToPath(getConfigPath(), sanitized);
		return sanitized;
	}

	/**
	 * Sets an in-memory config without touching disk (useful for isolated automated GameTests).
	 */
	public static void setInMemory(TntGrenadeConfig updated) {
		active = (updated != null ? updated.copy() : TntGrenadeConfig.defaults()).sanitize();
	}

	public static TntGrenadeConfig resetToDefaults() {
		return save(TntGrenadeConfig.defaults());
	}

	public static TntGrenadeConfig loadFromPath(Path path) {
		if (!Files.exists(path)) {
			TntGrenadeConfig defaults = TntGrenadeConfig.defaults();
			saveToPath(path, defaults);
			return defaults;
		}

		try {
			String raw = Files.readString(path, StandardCharsets.UTF_8);
			TntGrenadeConfig parsed = GSON.fromJson(raw, TntGrenadeConfig.class);
			if (parsed == null) {
				TntGrenadeMod.LOGGER.warn("Empty config file at {}; restoring defaults.", path);
				TntGrenadeConfig defaults = TntGrenadeConfig.defaults();
				saveToPath(path, defaults);
				return defaults;
			}
			return parsed.sanitize();
		} catch (IOException | JsonParseException e) {
			TntGrenadeMod.LOGGER.error("Failed to read TNT Grenade config at {}; falling back to defaults.", path, e);
			return TntGrenadeConfig.defaults();
		}
	}

	public static void saveToPath(Path path, TntGrenadeConfig config) {
		TntGrenadeConfig sanitized = (config != null ? config.copy() : TntGrenadeConfig.defaults()).sanitize();
		try {
			Path parent = path.getParent();
			if (parent != null) {
				Files.createDirectories(parent);
			}
			Files.writeString(path, GSON.toJson(sanitized) + System.lineSeparator(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			TntGrenadeMod.LOGGER.error("Failed to write TNT Grenade config to {}", path, e);
		}
	}
}
