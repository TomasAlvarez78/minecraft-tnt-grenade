package com.sexto.tntgrenade;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TntGrenadeMathTest {
	private static final double EPSILON = 1.0e-6;

	@Test
	void horizontalThrowAppliesSpeedAndUpwardArc() {
		Vec3 velocity = TntGrenadeMath.calculateThrowVelocity(new Vec3(1.0, 0.0, 0.0), Vec3.ZERO);

		assertEquals(TntGrenadeMath.THROW_SPEED, velocity.x, EPSILON);
		assertEquals(TntGrenadeMath.UPWARD_ARC_BOOST, velocity.y, EPSILON);
		assertEquals(0.0, velocity.z, EPSILON);
	}

	@Test
	void unnormalizedLookVectorIsNormalizedBeforeScaling() {
		Vec3 velocity = TntGrenadeMath.calculateThrowVelocity(new Vec3(0.0, 0.0, 5.0), Vec3.ZERO);

		assertEquals(0.0, velocity.x, EPSILON);
		assertEquals(TntGrenadeMath.UPWARD_ARC_BOOST, velocity.y, EPSILON);
		assertEquals(TntGrenadeMath.THROW_SPEED, velocity.z, EPSILON);
	}

	@Test
	void zeroLookVectorDoesNotProduceNaN() {
		Vec3 velocity = TntGrenadeMath.calculateThrowVelocity(Vec3.ZERO, Vec3.ZERO);

		assertFalse(Double.isNaN(velocity.x));
		assertFalse(Double.isNaN(velocity.y));
		assertFalse(Double.isNaN(velocity.z));
		assertTrue(velocity.length() > 0.0);
	}

	@Test
	void playerMomentumIsInheritedByConfiguredFactor() {
		Vec3 playerVelocity = new Vec3(0.8, 0.4, -0.4);
		Vec3 velocity = TntGrenadeMath.calculateThrowVelocity(new Vec3(1.0, 0.0, 0.0), playerVelocity);

		assertEquals(TntGrenadeMath.THROW_SPEED + 0.8 * TntGrenadeMath.PLAYER_MOMENTUM_FACTOR, velocity.x, EPSILON);
		assertEquals(TntGrenadeMath.UPWARD_ARC_BOOST + 0.4 * TntGrenadeMath.PLAYER_MOMENTUM_FACTOR, velocity.y, EPSILON);
		assertEquals(-0.4 * TntGrenadeMath.PLAYER_MOMENTUM_FACTOR, velocity.z, EPSILON);
	}

	@Test
	void spawnPositionOffsetsForwardAndSlightlyBelowEyes() {
		Vec3 eyePos = new Vec3(10.0, 65.62, -4.0);
		Vec3 spawnPos = TntGrenadeMath.calculateSpawnPosition(eyePos, new Vec3(0.0, 0.0, 1.0));

		assertEquals(10.0, spawnPos.x, EPSILON);
		assertEquals(65.62 + TntGrenadeMath.SPAWN_VERTICAL_OFFSET, spawnPos.y, EPSILON);
		assertEquals(-4.0 + TntGrenadeMath.SPAWN_FORWARD_OFFSET, spawnPos.z, EPSILON);
	}
}
