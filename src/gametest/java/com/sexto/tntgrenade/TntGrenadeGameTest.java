package com.sexto.tntgrenade;

import com.sexto.tntgrenade.config.TntGrenadeConfig;
import com.sexto.tntgrenade.config.TntGrenadeConfigManager;
import java.util.List;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class TntGrenadeGameTest {

	@GameTest(maxTicks = 120)
	public void throwTntInAirSpawnsMovingGrenadeAndExplodes(GameTestHelper helper) {
		TntGrenadeConfigManager.setInMemory(TntGrenadeConfig.defaults());
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
		player.setPos(playerPos.x, playerPos.y, playerPos.z);
		player.setYRot(0.0F);
		player.setXRot(-10.0F);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TNT, 2));

		InteractionResult result = UseItemCallback.EVENT.invoker()
			.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND);

		if (result != InteractionResult.SUCCESS) {
			throw helper.assertionException(Component.literal("Expected SUCCESS from UseItemCallback, got " + result));
		}

		ItemStack remaining = player.getItemInHand(InteractionHand.MAIN_HAND);
		if (remaining.getCount() != 1) {
			throw helper.assertionException(Component.literal("Expected 1 TNT remaining in survival, got " + remaining.getCount()));
		}

		List<PrimedTnt> grenades = helper.getEntities(EntityTypes.TNT);
		if (grenades.size() != 1) {
			throw helper.assertionException(Component.literal("Expected exactly 1 PrimedTnt entity, found " + grenades.size()));
		}

		PrimedTnt grenade = grenades.getFirst();
		if (grenade.getFuse() != TntGrenadeMath.DEFAULT_FUSE_TICKS) {
			throw helper.assertionException(Component.literal(
				"Expected fuse " + TntGrenadeMath.DEFAULT_FUSE_TICKS + ", got " + grenade.getFuse()
			));
		}

		double speed = grenade.getDeltaMovement().length();
		if (speed < 1.0) {
			throw helper.assertionException(Component.literal("Expected thrown grenade speed >= 1.0, got " + speed));
		}

		helper.runAfterDelay(TntGrenadeMath.DEFAULT_FUSE_TICKS + 5L, () -> {
			if (!grenade.isRemoved()) {
				throw helper.assertionException(Component.literal("Expected thrown PrimedTnt to have exploded after fuse elapsed"));
			}
			helper.succeed();
		});
	}

	@GameTest
	public void creativePlayerDoesNotConsumeTnt(GameTestHelper helper) {
		TntGrenadeConfigManager.setInMemory(TntGrenadeConfig.defaults());
		Player player = helper.makeMockPlayer(GameType.CREATIVE);
		Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
		player.setPos(playerPos.x, playerPos.y, playerPos.z);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TNT, 1));

		InteractionResult result = UseItemCallback.EVENT.invoker()
			.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND);

		if (result != InteractionResult.SUCCESS) {
			throw helper.assertionException(Component.literal("Expected SUCCESS for creative throw, got " + result));
		}

		ItemStack remaining = player.getItemInHand(InteractionHand.MAIN_HAND);
		if (remaining.getCount() != 1) {
			throw helper.assertionException(Component.literal("Creative player should not consume TNT, count=" + remaining.getCount()));
		}

		List<PrimedTnt> grenades = helper.getEntities(EntityTypes.TNT);
		if (grenades.size() != 1) {
			throw helper.assertionException(Component.literal("Expected 1 PrimedTnt from creative player, found " + grenades.size()));
		}

		helper.succeed();
	}

	@GameTest
	public void cooldownBlocksImmediateSecondThrow(GameTestHelper helper) {
		TntGrenadeConfigManager.setInMemory(TntGrenadeConfig.defaults());
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
		player.setPos(playerPos.x, playerPos.y, playerPos.z);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TNT, 3));

		InteractionResult first = UseItemCallback.EVENT.invoker()
			.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND);
		InteractionResult second = UseItemCallback.EVENT.invoker()
			.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND);

		if (first != InteractionResult.SUCCESS) {
			throw helper.assertionException(Component.literal("First throw should return SUCCESS, got " + first));
		}
		if (second != InteractionResult.PASS) {
			throw helper.assertionException(Component.literal("Second immediate throw should be blocked by cooldown (PASS), got " + second));
		}

		int remaining = player.getItemInHand(InteractionHand.MAIN_HAND).getCount();
		if (remaining != 2) {
			throw helper.assertionException(Component.literal("Expected 2 TNT remaining after cooldown block, got " + remaining));
		}

		List<PrimedTnt> grenades = helper.getEntities(EntityTypes.TNT);
		if (grenades.size() != 1) {
			throw helper.assertionException(Component.literal("Expected only 1 PrimedTnt after cooldown block, found " + grenades.size()));
		}

		helper.succeed();
	}

	@GameTest
	public void sneakRightClickOnBlockThrowsInsteadOfPlacing(GameTestHelper helper) {
		TntGrenadeConfigManager.setInMemory(TntGrenadeConfig.defaults());
		BlockPos basePos = new BlockPos(2, 1, 2);
		BlockPos abovePos = basePos.above();
		helper.setBlock(basePos, Blocks.STONE);
		helper.setBlock(abovePos, Blocks.AIR);

		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 2.0, 0.5));
		player.setPos(playerPos.x, playerPos.y, playerPos.z);
		player.setShiftKeyDown(true);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TNT, 2));

		BlockPos absBase = helper.absolutePos(basePos);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absBase), Direction.UP, absBase, false);

		InteractionResult result = UseBlockCallback.EVENT.invoker()
			.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, hit);

		if (result != InteractionResult.SUCCESS) {
			throw helper.assertionException(Component.literal("Sneak right-click on block should return SUCCESS, got " + result));
		}

		helper.assertBlockPresent(Blocks.AIR, abovePos);
		List<PrimedTnt> grenades = helper.getEntities(EntityTypes.TNT);
		if (grenades.size() != 1) {
			throw helper.assertionException(Component.literal("Expected 1 PrimedTnt from sneak-throw, found " + grenades.size()));
		}

		helper.succeed();
	}

	@GameTest
	public void normalRightClickOnSolidBlockPlacesTntWithoutThrowing(GameTestHelper helper) {
		TntGrenadeConfigManager.setInMemory(TntGrenadeConfig.defaults());
		BlockPos basePos = new BlockPos(2, 1, 2);
		BlockPos abovePos = basePos.above();
		helper.setBlock(basePos, Blocks.STONE);
		helper.setBlock(abovePos, Blocks.AIR);

		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 2.0, 0.5));
		player.setPos(playerPos.x, playerPos.y, playerPos.z);
		player.setShiftKeyDown(false);
		ItemStack tntStack = new ItemStack(Items.TNT, 2);
		player.setItemInHand(InteractionHand.MAIN_HAND, tntStack);

		BlockPos absBase = helper.absolutePos(basePos);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absBase), Direction.UP, absBase, false);

		InteractionResult blockCallbackResult = UseBlockCallback.EVENT.invoker()
			.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, hit);
		if (blockCallbackResult != InteractionResult.PASS) {
			throw helper.assertionException(Component.literal("Non-sneaking UseBlockCallback must PASS, got " + blockCallbackResult));
		}

		helper.placeAt(player, tntStack, basePos, Direction.UP);
		helper.assertBlockPresent(Blocks.TNT, abovePos);
		helper.assertEntityNotPresent(EntityTypes.TNT);
		helper.succeed();
	}

	@GameTest
	public void spectatorPlayerCannotThrowTnt(GameTestHelper helper) {
		TntGrenadeConfigManager.setInMemory(TntGrenadeConfig.defaults());
		Player player = helper.makeMockPlayer(GameType.SPECTATOR);
		Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
		player.setPos(playerPos.x, playerPos.y, playerPos.z);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TNT, 1));

		InteractionResult result = UseItemCallback.EVENT.invoker()
			.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND);

		if (result != InteractionResult.PASS) {
			throw helper.assertionException(Component.literal("Spectator should get PASS, got " + result));
		}
		helper.assertEntityNotPresent(EntityTypes.TNT);
		helper.succeed();
	}

	@GameTest
	public void disablingSneakThrowBlocksSneakThrow(GameTestHelper helper) {
		TntGrenadeConfig custom = TntGrenadeConfig.defaults();
		custom.enableSneakThrow = false;
		TntGrenadeConfigManager.setInMemory(custom);
		try {
			BlockPos basePos = new BlockPos(2, 1, 2);
			helper.setBlock(basePos, Blocks.STONE);
			Player player = helper.makeMockPlayer(GameType.SURVIVAL);
			Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 2.0, 0.5));
			player.setPos(playerPos.x, playerPos.y, playerPos.z);
			player.setShiftKeyDown(true);
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TNT, 2));

			BlockPos absBase = helper.absolutePos(basePos);
			BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absBase), Direction.UP, absBase, false);

			InteractionResult result = UseBlockCallback.EVENT.invoker()
				.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, hit);
			if (result != InteractionResult.PASS) {
				throw helper.assertionException(Component.literal("Disabled sneak throw should return PASS, got " + result));
			}
			helper.assertEntityNotPresent(EntityTypes.TNT);
			helper.succeed();
		} finally {
			TntGrenadeConfigManager.setInMemory(TntGrenadeConfig.defaults());
		}
	}

	@GameTest
	public void disablingAirThrowBlocksAirThrow(GameTestHelper helper) {
		TntGrenadeConfig custom = TntGrenadeConfig.defaults();
		custom.enableAirThrow = false;
		TntGrenadeConfigManager.setInMemory(custom);
		try {
			Player player = helper.makeMockPlayer(GameType.SURVIVAL);
			Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
			player.setPos(playerPos.x, playerPos.y, playerPos.z);
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TNT, 2));

			InteractionResult result = UseItemCallback.EVENT.invoker()
				.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND);
			if (result != InteractionResult.PASS) {
				throw helper.assertionException(Component.literal("Disabled air throw should return PASS, got " + result));
			}
			helper.assertEntityNotPresent(EntityTypes.TNT);
			helper.succeed();
		} finally {
			TntGrenadeConfigManager.setInMemory(TntGrenadeConfig.defaults());
		}
	}

	@GameTest
	public void customFuseAndZeroCooldownTakeEffectLive(GameTestHelper helper) {
		TntGrenadeConfig custom = TntGrenadeConfig.defaults();
		custom.fuseTicks = 120;
		custom.cooldownTicks = 0;
		TntGrenadeConfigManager.setInMemory(custom);
		try {
			Player player = helper.makeMockPlayer(GameType.SURVIVAL);
			Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
			player.setPos(playerPos.x, playerPos.y, playerPos.z);
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TNT, 3));

			InteractionResult first = UseItemCallback.EVENT.invoker()
				.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND);
			InteractionResult second = UseItemCallback.EVENT.invoker()
				.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND);

			if (first != InteractionResult.SUCCESS || second != InteractionResult.SUCCESS) {
				throw helper.assertionException(Component.literal("Zero cooldown should allow two immediate throws, got " + first + ", " + second));
			}

			List<PrimedTnt> grenades = helper.getEntities(EntityTypes.TNT);
			if (grenades.size() != 2) {
				throw helper.assertionException(Component.literal("Expected 2 PrimedTnt entities with 0 cooldown, found " + grenades.size()));
			}
			for (PrimedTnt grenade : grenades) {
				if (grenade.getFuse() != 120) {
					throw helper.assertionException(Component.literal("Expected custom fuse 120, got " + grenade.getFuse()));
				}
			}
			helper.succeed();
		} finally {
			TntGrenadeConfigManager.setInMemory(TntGrenadeConfig.defaults());
		}
	}

	@GameTest
	public void keybindThrowRespectsToggleAndWorksFromOffhand(GameTestHelper helper) {
		TntGrenadeConfig disabled = TntGrenadeConfig.defaults();
		disabled.enableKeybindThrow = false;
		TntGrenadeConfigManager.setInMemory(disabled);
		try {
			Player player = helper.makeMockPlayer(GameType.SURVIVAL);
			Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
			player.setPos(playerPos.x, playerPos.y, playerPos.z);
			player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TNT, 2));

			InteractionResult blocked = TntGrenadeHandler.tryThrowFromKeybind(player, helper.getLevel());
			if (blocked != InteractionResult.PASS) {
				throw helper.assertionException(Component.literal("Expected PASS when keybind throw is disabled, got " + blocked));
			}

			TntGrenadeConfig enabled = TntGrenadeConfig.defaults();
			enabled.enableKeybindThrow = true;
			TntGrenadeConfigManager.setInMemory(enabled);

			InteractionResult thrown = TntGrenadeHandler.tryThrowFromKeybind(player, helper.getLevel());
			if (thrown != InteractionResult.SUCCESS) {
				throw helper.assertionException(Component.literal("Expected SUCCESS from offhand keybind throw, got " + thrown));
			}
			if (player.getItemInHand(InteractionHand.OFF_HAND).getCount() != 1) {
				throw helper.assertionException(Component.literal("Expected 1 TNT remaining in offhand"));
			}
			List<PrimedTnt> grenades = helper.getEntities(EntityTypes.TNT);
			if (grenades.size() != 1) {
				throw helper.assertionException(Component.literal("Expected 1 PrimedTnt from keybind throw, found " + grenades.size()));
			}
			helper.succeed();
		} finally {
			TntGrenadeConfigManager.setInMemory(TntGrenadeConfig.defaults());
		}
	}
}
