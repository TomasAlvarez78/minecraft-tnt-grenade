package com.sexto.tntgrenade.config;

/**
 * Validated configuration model for TNT Grenade, persisted as JSON in config/tnt_grenade.json.
 * Min/max constants are shared between disk sanitization, /tntgrenade commands, and the GUI screen.
 */
public final class TntGrenadeConfig {
	public static final int MIN_FUSE_TICKS = 10;
	public static final int MAX_FUSE_TICKS = 200;

	public static final int MIN_COOLDOWN_TICKS = 0;
	public static final int MAX_COOLDOWN_TICKS = 200;

	public static final double MIN_THROW_SPEED = 0.25;
	public static final double MAX_THROW_SPEED = 3.00;

	public static final double MIN_UPWARD_ARC_BOOST = 0.00;
	public static final double MAX_UPWARD_ARC_BOOST = 0.60;

	public static final double MIN_PLAYER_MOMENTUM_FACTOR = 0.00;
	public static final double MAX_PLAYER_MOMENTUM_FACTOR = 1.00;

	public boolean enableAirThrow = true;
	public boolean enableSneakThrow = true;
	public boolean enableKeybindThrow = true;
	public boolean consumeInSurvival = true;

	public int fuseTicks = 60;
	public int cooldownTicks = 10;
	public double throwSpeed = 1.25;
	public double upwardArcBoost = 0.15;
	public double playerMomentumFactor = 0.25;

	public static TntGrenadeConfig defaults() {
		return new TntGrenadeConfig();
	}

	public TntGrenadeConfig copy() {
		TntGrenadeConfig copy = new TntGrenadeConfig();
		copy.enableAirThrow = this.enableAirThrow;
		copy.enableSneakThrow = this.enableSneakThrow;
		copy.enableKeybindThrow = this.enableKeybindThrow;
		copy.consumeInSurvival = this.consumeInSurvival;
		copy.fuseTicks = this.fuseTicks;
		copy.cooldownTicks = this.cooldownTicks;
		copy.throwSpeed = this.throwSpeed;
		copy.upwardArcBoost = this.upwardArcBoost;
		copy.playerMomentumFactor = this.playerMomentumFactor;
		return copy;
	}

	/**
	 * Clamps numeric values into safe bounds and repairs NaN/Infinity values from manual JSON edits.
	 */
	public TntGrenadeConfig sanitize() {
		this.fuseTicks = clampInt(this.fuseTicks, MIN_FUSE_TICKS, MAX_FUSE_TICKS);
		this.cooldownTicks = clampInt(this.cooldownTicks, MIN_COOLDOWN_TICKS, MAX_COOLDOWN_TICKS);
		this.throwSpeed = clampDouble(this.throwSpeed, MIN_THROW_SPEED, MAX_THROW_SPEED, 1.25);
		this.upwardArcBoost = clampDouble(this.upwardArcBoost, MIN_UPWARD_ARC_BOOST, MAX_UPWARD_ARC_BOOST, 0.15);
		this.playerMomentumFactor = clampDouble(
			this.playerMomentumFactor,
			MIN_PLAYER_MOMENTUM_FACTOR,
			MAX_PLAYER_MOMENTUM_FACTOR,
			0.25
		);
		return this;
	}

	private static int clampInt(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}

	private static double clampDouble(double value, double min, double max, double fallback) {
		if (!Double.isFinite(value)) {
			return fallback;
		}
		return Math.max(min, Math.min(max, value));
	}
}
