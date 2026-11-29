package com.sexto.tntgrenade.net;

import com.sexto.tntgrenade.TntGrenadeHandler;
import com.sexto.tntgrenade.TntGrenadeMod;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Lightweight client-to-server packet sent when the player presses the throw TNT keybind ('R').
 */
public record ThrowTntPayload() implements CustomPacketPayload {
	public static final ThrowTntPayload INSTANCE = new ThrowTntPayload();
	public static final CustomPacketPayload.Type<ThrowTntPayload> TYPE = new CustomPacketPayload.Type<>(
		Identifier.fromNamespaceAndPath(TntGrenadeMod.MOD_ID, "throw_tnt")
	);
	public static final StreamCodec<RegistryFriendlyByteBuf, ThrowTntPayload> CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void registerServer() {
		PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
		ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) ->
			context.server().execute(() ->
				TntGrenadeHandler.tryThrowFromKeybind(context.player(), context.player().level())
			)
		);
	}
}
