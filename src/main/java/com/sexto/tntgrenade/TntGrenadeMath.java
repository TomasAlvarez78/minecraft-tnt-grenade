package com.sexto.tntgrenade;

import com.sexto.tntgrenade.config.TntGrenadeConfig;
import net.minecraft.world.phys.Vec3;

/**
 * Pure math helpers for TNT Grenade trajectory and spawn position.
 * Kept free of Minecraft server state so it can be verified with millisecond JUnit 5 tests.
 */
public final class TntGrenadeMath {
	/** 3.0 seconds (vanilla TNT default is 80 ticks / 4.0 seconds). */
	public static final int DEFAULT_FUSE_TICKS = 60;
	/** Forward launch speed in blocks per tick (snowball-like arc). */
	public static final double THROW_SPEED = 1.25;
	/** Slight upward lob boost in blocks per tick so throws arc naturally. */
	public static final double UPWARD_ARC_BOOST = 0.15;
	/** Fraction of the throwing player's current motion inherited by the grenade. */
	public static final double PLAYER_MOMENTUM_FACTOR = 0.25;
	/** Distance in front of eye position to spawn the PrimedTnt so it doesn't clip the player. */
	public static final double SPAWN_FORWARD_OFFSET = 0.5;
	/** Vertical offset from eye level to match hand/throw height. */
	public static final double SPAWN_VERTICAL_OFFSET = -0.15;
	/** Cooldown in ticks (0.5 seconds) to prevent accidental stack dumping. */
	public static final int COOLDOWN_TICKS = 10;

	private TntGrenadeMath() {
	}

	/**
	 * Computes the initial velocity vector using default physics constants.
	 */
	public static Vec3 calculateThrowVelocity(Vec3 lookAngle, Vec3 playerVelocity) {
		return calculateThrowVelocity(lookAngle, playerVelocity, TntGrenadeConfig.defaults());
	}

	/**
	 * Computes the initial velocity vector of a thrown TNT grenade using live config values.
	 */
	public static Vec3 calculateThrowVelocity(Vec3 lookAngle, Vec3 playerVelocity, TntGrenadeConfig config) {
		double length = lookAngle.length();
		Vec3 direction = length > 1.0e-6 ? lookAngle.scale(1.0 / length) : new Vec3(0.0, 0.0, 1.0);

		return direction
			.scale(config.throwSpeed)
			.add(0.0, config.upwardArcBoost, 0.0)
			.add(playerVelocity.scale(config.playerMomentumFactor));
	}

	/**
	 * Computes the world spawn position slightly in front of the player's eyes.
	 */
	public static Vec3 calculateSpawnPosition(Vec3 eyePosition, Vec3 lookAngle) {
		double length = lookAngle.length();
		Vec3 direction = length > 1.0e-6 ? lookAngle.scale(1.0 / length) : Vec3.ZERO;

		return eyePosition
			.add(0.0, SPAWN_VERTICAL_OFFSET, 0.0)
			.add(direction.scale(SPAWN_FORWARD_OFFSET));
	}
}
