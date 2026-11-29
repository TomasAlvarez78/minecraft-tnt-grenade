package com.sexto.tntgrenade;

import com.sexto.tntgrenade.config.TntGrenadeConfig;
import com.sexto.tntgrenade.config.TntGrenadeConfigManager;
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
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Handles throwing vanilla TNT as a grenade via:
 * <ul>
 *   <li>Right-clicking TNT when not targeting a placeable block (if {@code enableAirThrow} is on).</li>
 *   <li>Sneak + right-clicking TNT on blocks (if {@code enableSneakThrow} is on).</li>
 *   <li>Pressing the dedicated throw keybind 'R' (if {@code enableKeybindThrow} is on).</li>
 * </ul>
 * Normal non-sneaking placement on solid blocks and interactions with chests/doors remain untouched.
 */
public final class TntGrenadeHandler {
	private TntGrenadeHandler() {
	}

	public static void register() {
		// Air / non-placeable right-click throw
		UseItemCallback.EVENT.register((player, level, hand) -> {
			if (!TntGrenadeConfigManager.get().enableAirThrow) {
				return InteractionResult.PASS;
			}
			return tryThrowTnt(player, level, hand, "air-right-click");
		});

		// Sneak + right-click on a block throws instead of placing
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (!TntGrenadeConfigManager.get().enableSneakThrow || !player.isShiftKeyDown()) {
				return InteractionResult.PASS;
			}
			return tryThrowTnt(player, level, hand, "sneak-right-click");
		});
	}

	/**
	 * Attempts to throw TNT from whichever hand holds it (main hand first, then offhand)
	 * in response to the dedicated throw keybind ('R').
	 */
	public static InteractionResult tryThrowFromKeybind(Player player, Level level) {
		if (!TntGrenadeConfigManager.get().enableKeybindThrow) {
			return InteractionResult.PASS;
		}
		for (InteractionHand hand : InteractionHand.values()) {
			if (player.getItemInHand(hand).is(Items.TNT)) {
				InteractionResult result = tryThrowTnt(player, level, hand, "keybind");
				if (result == InteractionResult.SUCCESS) {
					player.swing(hand, SwingAnimation.DEFAULT, true);
				}
				return result;
			}
		}
		return InteractionResult.PASS;
	}

	public static InteractionResult tryThrowTnt(Player player, Level level, InteractionHand hand) {
		return tryThrowTnt(player, level, hand, "direct");
	}

	private static InteractionResult tryThrowTnt(Player player, Level level, InteractionHand hand, String trigger) {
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

		TntGrenadeConfig config = TntGrenadeConfigManager.get();

		if (!level.isClientSide()) {
			Vec3 lookAngle = player.getLookAngle();
			Vec3 spawnPos = TntGrenadeMath.calculateSpawnPosition(player.getEyePosition(), lookAngle);
			Vec3 throwVelocity = TntGrenadeMath.calculateThrowVelocity(lookAngle, player.getDeltaMovement(), config);

			PrimedTnt grenade = new PrimedTnt(level, spawnPos.x, spawnPos.y, spawnPos.z, player);
			grenade.setFuse(config.fuseTicks);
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

			if (config.consumeInSurvival && !player.isCreative()) {
				stack.consume(1, player);
			}
			if (config.cooldownTicks > 0) {
				player.getCooldowns().addCooldown(stack, config.cooldownTicks);
			}
			player.awardStat(Stats.ITEM_USED.get(Items.TNT));

			TntGrenadeMod.LOGGER.debug(
				"Player {} threw TNT grenade via {} (fuse={}t, cooldown={}t, speed={}, remaining={})",
				player.getName().getString(),
				trigger,
				config.fuseTicks,
				config.cooldownTicks,
				config.throwSpeed,
				stack.getCount()
			);
		}

		return InteractionResult.SUCCESS;
	}
}
