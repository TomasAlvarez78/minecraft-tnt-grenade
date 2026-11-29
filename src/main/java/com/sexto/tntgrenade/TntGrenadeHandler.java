package com.sexto.tntgrenade;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Handles throwing vanilla TNT as a grenade:
 * <ul>
 *   <li>Right-clicking TNT when not targeting a placeable block (open air / placement failed).</li>
 *   <li>Sneak + right-clicking TNT even while looking at a block.</li>
 * </ul>
 * Normal non-sneaking placement on solid blocks and interactions with chests/doors remain untouched.
 */
public final class TntGrenadeHandler {
	private TntGrenadeHandler() {
	}

	public static void register() {
		// Option A: Right-click when not placeable (air / out of reach / failed placement)
		UseItemCallback.EVENT.register(TntGrenadeHandler::tryThrowTnt);

		// Option B: Sneak + right-click while looking at a block throws instead of placing
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (!player.isShiftKeyDown()) {
				return InteractionResult.PASS;
			}
			return tryThrowTnt(player, level, hand);
		});
	}

	public static InteractionResult tryThrowTnt(Player player, Level level, InteractionHand hand) {
		if (player.isSpectator()) {
			return InteractionResult.PASS;
		}

		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(Items.TNT)) {
			return InteractionResult.PASS;
		}

		if (player.getCooldowns().isOnCooldown(stack)) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			Vec3 lookAngle = player.getLookAngle();
			Vec3 spawnPos = TntGrenadeMath.calculateSpawnPosition(player.getEyePosition(), lookAngle);
			Vec3 throwVelocity = TntGrenadeMath.calculateThrowVelocity(lookAngle, player.getDeltaMovement());

			PrimedTnt grenade = new PrimedTnt(level, spawnPos.x, spawnPos.y, spawnPos.z, player);
			grenade.setFuse(TntGrenadeMath.DEFAULT_FUSE_TICKS);
			grenade.setDeltaMovement(throwVelocity);
			level.addFreshEntity(grenade);

			float throwPitch = 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F);
			level.playSound(
				null,
				player.getX(),
				player.getY(),
				player.getZ(),
				SoundEvents.SNOWBALL_THROW,
				SoundSource.PLAYERS,
				0.6F,
				throwPitch
			);
			level.playSound(
				null,
				spawnPos.x,
				spawnPos.y,
				spawnPos.z,
				SoundEvents.TNT_PRIMED,
				SoundSource.PLAYERS,
				1.0F,
				1.0F
			);

			if (!player.isCreative()) {
				stack.consume(1, player);
			}
			player.getCooldowns().addCooldown(stack, TntGrenadeMath.COOLDOWN_TICKS);
			player.awardStat(Stats.ITEM_USED.get(Items.TNT));
		}

		return InteractionResult.SUCCESS;
	}
}
