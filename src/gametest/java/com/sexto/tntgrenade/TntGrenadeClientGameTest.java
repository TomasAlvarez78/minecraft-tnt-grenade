package com.sexto.tntgrenade;

import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.phys.AABB;

@SuppressWarnings("UnstableApiUsage")
public class TntGrenadeClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getConnection().waitForChunksRender();

			// Give player TNT and switch to Survival so consumption & throw are both exercised
			singleplayer.getServer().runCommand("gamemode survival @p");
			singleplayer.getServer().runCommand("clear @p");
			singleplayer.getServer().runCommand("give @p minecraft:tnt 16");
			singleplayer.getServer().runCommand("time set day");
			context.waitTicks(5);

			// Aim up into open sky so TNT is not placeable, then right-click to throw
			context.getInput().lookAt(-20.0F, 0.0F);
			context.waitTicks(2);
			context.getInput().pressKey(options -> options.keyUse);

			// Sync packets and let the thrown TNT fly forward into clear camera view
			singleplayer.getConnection().waitForServerboundPackets();
			singleplayer.getConnection().waitForClientboundEntityUpdates(EntityTypes.TNT);
			context.waitTicks(4);

			// Assert PrimedTnt actually spawned in the server world
			int tntCount = singleplayer.getServer().computeOnServer(server -> {
				var player = server.getPlayerList().getPlayers().getFirst();
				AABB searchBox = player.getBoundingBox().inflate(32.0);
				List<PrimedTnt> entities = player.level().getEntitiesOfClass(PrimedTnt.class, searchBox);
				return entities.size();
			});

			if (tntCount < 1) {
				throw new AssertionError("Expected at least 1 airborne PrimedTnt entity in client GameTest, found " + tntCount);
			}

			// Capture a screenshot of the airborne TNT grenade for visual inspection
			context.takeScreenshot("tnt-grenade-airborne");
		}
	}
}
