package com.sexto.tntgrenade.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.sexto.tntgrenade.TntGrenadeMod;
import com.sexto.tntgrenade.config.TntGrenadeConfigManager;
import com.sexto.tntgrenade.net.ThrowTntPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;

public class TntGrenadeClient implements ClientModInitializer {
	public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
		Identifier.fromNamespaceAndPath(TntGrenadeMod.MOD_ID, "main")
	);

	private static KeyMapping throwTntKey;
	private static KeyMapping openConfigKey;

	@Override
	public void onInitializeClient() {
		throwTntKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.tnt_grenade.throw",
			InputConstants.KEY_R,
			KEY_CATEGORY
		));

		openConfigKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.tnt_grenade.config",
			InputConstants.KEY_K,
			KEY_CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openConfigKey.consumeClick()) {
				if (client.gui.screen() == null) {
					client.gui.setScreen(new TntGrenadeConfigScreen(null));
				}
			}

			while (throwTntKey.consumeClick()) {
				if (client.player == null || client.gui.screen() != null || client.player.isSpectator()) {
					continue;
				}
				if (!TntGrenadeConfigManager.get().enableKeybindThrow) {
					continue;
				}
				if (!ClientPlayNetworking.canSend(ThrowTntPayload.TYPE)) {
					continue;
				}

				for (InteractionHand hand : InteractionHand.values()) {
					ItemStack stack = client.player.getItemInHand(hand);
					if (stack.is(Items.TNT) && !client.player.getCooldowns().isOnCooldown(stack)) {
						ClientPlayNetworking.send(ThrowTntPayload.INSTANCE);
						client.player.swing(hand, SwingAnimation.DEFAULT, false);
						break;
					}
				}
			}
		});
	}

	public static KeyMapping getThrowTntKey() {
		return throwTntKey;
	}

	public static KeyMapping getOpenConfigKey() {
		return openConfigKey;
	}
}
