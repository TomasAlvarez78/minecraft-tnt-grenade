package com.sexto.tntgrenade.config;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TntGrenadeConfigTest {
	private static final double EPSILON = 1.0e-6;

	@Test
	void defaultsMatchExpectedValues() {
		TntGrenadeConfig config = TntGrenadeConfig.defaults();

		assertTrue(config.enableAirThrow);
		assertTrue(config.enableSneakThrow);
		assertTrue(config.enableKeybindThrow);
		assertTrue(config.consumeInSurvival);
		assertEquals(60, config.fuseTicks);
		assertEquals(10, config.cooldownTicks);
		assertEquals(1.25, config.throwSpeed, EPSILON);
		assertEquals(0.15, config.upwardArcBoost, EPSILON);
		assertEquals(0.25, config.playerMomentumFactor, EPSILON);
	}

	@Test
	void sanitizeClampsOutOfRangeAndNonFiniteValues() {
		TntGrenadeConfig low = new TntGrenadeConfig();
		low.fuseTicks = -50;
		low.cooldownTicks = -10;
		low.throwSpeed = -5.0;
		low.upwardArcBoost = -1.0;
		low.playerMomentumFactor = Double.NaN;
		low.sanitize();

		assertEquals(TntGrenadeConfig.MIN_FUSE_TICKS, low.fuseTicks);
		assertEquals(TntGrenadeConfig.MIN_COOLDOWN_TICKS, low.cooldownTicks);
		assertEquals(TntGrenadeConfig.MIN_THROW_SPEED, low.throwSpeed, EPSILON);
		assertEquals(TntGrenadeConfig.MIN_UPWARD_ARC_BOOST, low.upwardArcBoost, EPSILON);
		assertEquals(0.25, low.playerMomentumFactor, EPSILON);

		TntGrenadeConfig high = new TntGrenadeConfig();
		high.fuseTicks = 9999;
		high.cooldownTicks = 9999;
		high.throwSpeed = 50.0;
		high.upwardArcBoost = 10.0;
		high.playerMomentumFactor = Double.POSITIVE_INFINITY;
		high.sanitize();

		assertEquals(TntGrenadeConfig.MAX_FUSE_TICKS, high.fuseTicks);
		assertEquals(TntGrenadeConfig.MAX_COOLDOWN_TICKS, high.cooldownTicks);
		assertEquals(TntGrenadeConfig.MAX_THROW_SPEED, high.throwSpeed, EPSILON);
		assertEquals(TntGrenadeConfig.MAX_UPWARD_ARC_BOOST, high.upwardArcBoost, EPSILON);
		assertEquals(0.25, high.playerMomentumFactor, EPSILON);
	}

	@Test
	void jsonSaveAndLoadRoundTripPreservesAllFields(@TempDir Path tempDir) {
		Path file = tempDir.resolve("tnt_grenade.json");
		TntGrenadeConfig custom = TntGrenadeConfig.defaults();
		custom.enableAirThrow = false;
		custom.enableSneakThrow = false;
		custom.enableKeybindThrow = true;
		custom.consumeInSurvival = false;
		custom.fuseTicks = 120;
		custom.cooldownTicks = 0;
		custom.throwSpeed = 2.10;
		custom.upwardArcBoost = 0.35;
		custom.playerMomentumFactor = 0.75;

		TntGrenadeConfigManager.saveToPath(file, custom);
		assertTrue(Files.exists(file));

		TntGrenadeConfig loaded = TntGrenadeConfigManager.loadFromPath(file);
		assertFalse(loaded.enableAirThrow);
		assertFalse(loaded.enableSneakThrow);
		assertTrue(loaded.enableKeybindThrow);
		assertFalse(loaded.consumeInSurvival);
		assertEquals(120, loaded.fuseTicks);
		assertEquals(0, loaded.cooldownTicks);
		assertEquals(2.10, loaded.throwSpeed, EPSILON);
		assertEquals(0.35, loaded.upwardArcBoost, EPSILON);
		assertEquals(0.75, loaded.playerMomentumFactor, EPSILON);
	}

	@Test
	void missingOrCorruptedJsonFallsBackCleanlyToDefaults(@TempDir Path tempDir) throws Exception {
		Path missingFile = tempDir.resolve("missing.json");
		TntGrenadeConfig created = TntGrenadeConfigManager.loadFromPath(missingFile);
		assertTrue(Files.exists(missingFile));
		assertEquals(60, created.fuseTicks);

		Path corruptFile = tempDir.resolve("corrupt.json");
		Files.writeString(corruptFile, "{ not valid json !!!", StandardCharsets.UTF_8);
		TntGrenadeConfig fallback = TntGrenadeConfigManager.loadFromPath(corruptFile);
		assertEquals(60, fallback.fuseTicks);
		assertTrue(fallback.enableAirThrow);
	}
}
