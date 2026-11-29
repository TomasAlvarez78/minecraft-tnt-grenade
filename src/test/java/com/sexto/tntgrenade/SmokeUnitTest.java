package com.sexto.tntgrenade;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SmokeUnitTest {
	@Test
	void modIdMatchesConvention() {
		assertEquals("tnt_grenade", TntGrenadeMod.MOD_ID);
	}
}
