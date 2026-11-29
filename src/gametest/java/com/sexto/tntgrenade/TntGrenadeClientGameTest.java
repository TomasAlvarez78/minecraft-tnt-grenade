package com.sexto.tntgrenade;

import com.sexto.tntgrenade.client.TntGrenadeClient;
import com.sexto.tntgrenade.client.TntGrenadeConfigScreen;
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

			// Give player TNT in Survival mode
			singleplayer.getServer().runCommand("gamemode survival @p");
			singleplayer.getServer().runCommand("clear @p");
			singleplayer.getServer().runCommand("give @p minecraft:tnt 16");
			singleplayer.getServer().runCommand("time set day");
			context.waitTicks(5);

			// 1. Test the 'R' throw keybind over C2S networking
			context.getInput().lookAt(-20.0F, 0.0F);
			context.waitTicks(2);
			context.getInput().pressKey(TntGrenadeClient.getThrowTntKey());

			singleplayer.getConnection().waitForServerboundPackets();
			singleplayer.getConnection().waitForClientboundEntityUpdates(EntityTypes.TNT);
			context.waitTicks(4);

			int tntCount = singleplayer.getServer().computeOnServer(server -> {
				var player = server.getPlayerList().getPlayers().getFirst();
				AABB searchBox = player.getBoundingBox().inflate(32.0);
				List<PrimedTnt> entities = player.level().getEntitiesOfClass(PrimedTnt.class, searchBox);
				return entities.size();
			});

			if (tntCount < 1) {
				throw new AssertionError("Expected at least 1 airborne PrimedTnt from R keybind in client GameTest, found " + tntCount);
			}

			context.takeScreenshot("tnt-grenade-r-keybind");

			// 2. Test the 'K' keybind opens TntGrenadeConfigScreen and capture UI screenshot
			context.getInput().pressKey(TntGrenadeClient.getOpenConfigKey());
			context.waitForScreen(TntGrenadeConfigScreen.class);
			context.waitTicks(2);
			context.takeScreenshot("tnt-grenade-config-screen");

			// Close the config screen cleanly
			context.runOnClient(client -> client.gui.setScreen(null));
			context.waitTicks(1);
		}
	}
}
