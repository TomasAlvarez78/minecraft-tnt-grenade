package com.sexto.tntgrenade.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.sexto.tntgrenade.config.TntGrenadeConfig;
import com.sexto.tntgrenade.config.TntGrenadeConfigManager;
import java.util.Locale;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * Registers /tntgrenade commands so settings can be inspected, modified, reloaded, or reset live in-game.
 */
public final class TntGrenadeCommands {
	private TntGrenadeCommands() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> registerCommands(dispatcher));
	}

	private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
		var setNode = Commands.literal("set")
			.then(Commands.literal("enableAirThrow")
				.then(Commands.argument("value", BoolArgumentType.bool())
					.executes(ctx -> update(ctx.getSource(), "enableAirThrow", BoolArgumentType.getBool(ctx, "value"),
						c -> c.enableAirThrow = BoolArgumentType.getBool(ctx, "value")))))
			.then(Commands.literal("enableSneakThrow")
				.then(Commands.argument("value", BoolArgumentType.bool())
					.executes(ctx -> update(ctx.getSource(), "enableSneakThrow", BoolArgumentType.getBool(ctx, "value"),
						c -> c.enableSneakThrow = BoolArgumentType.getBool(ctx, "value")))))
			.then(Commands.literal("enableKeybindThrow")
				.then(Commands.argument("value", BoolArgumentType.bool())
					.executes(ctx -> update(ctx.getSource(), "enableKeybindThrow", BoolArgumentType.getBool(ctx, "value"),
						c -> c.enableKeybindThrow = BoolArgumentType.getBool(ctx, "value")))))
			.then(Commands.literal("consumeInSurvival")
				.then(Commands.argument("value", BoolArgumentType.bool())
					.executes(ctx -> update(ctx.getSource(), "consumeInSurvival", BoolArgumentType.getBool(ctx, "value"),
						c -> c.consumeInSurvival = BoolArgumentType.getBool(ctx, "value")))))
			.then(Commands.literal("fuseTicks")
				.then(Commands.argument("value", IntegerArgumentType.integer(TntGrenadeConfig.MIN_FUSE_TICKS, TntGrenadeConfig.MAX_FUSE_TICKS))
					.executes(ctx -> {
						int value = IntegerArgumentType.getInteger(ctx, "value");
						return update(ctx.getSource(), "fuseTicks", formatTicks(value), c -> c.fuseTicks = value);
					})))
			.then(Commands.literal("cooldownTicks")
				.then(Commands.argument("value", IntegerArgumentType.integer(TntGrenadeConfig.MIN_COOLDOWN_TICKS, TntGrenadeConfig.MAX_COOLDOWN_TICKS))
					.executes(ctx -> {
						int value = IntegerArgumentType.getInteger(ctx, "value");
						return update(ctx.getSource(), "cooldownTicks", formatTicks(value), c -> c.cooldownTicks = value);
					})))
			.then(Commands.literal("throwSpeed")
				.then(Commands.argument("value", DoubleArgumentType.doubleArg(TntGrenadeConfig.MIN_THROW_SPEED, TntGrenadeConfig.MAX_THROW_SPEED))
					.executes(ctx -> {
						double value = DoubleArgumentType.getDouble(ctx, "value");
						return update(ctx.getSource(), "throwSpeed", String.format(Locale.ROOT, "%.2f", value), c -> c.throwSpeed = value);
					})))
			.then(Commands.literal("upwardArcBoost")
				.then(Commands.argument("value", DoubleArgumentType.doubleArg(TntGrenadeConfig.MIN_UPWARD_ARC_BOOST, TntGrenadeConfig.MAX_UPWARD_ARC_BOOST))
					.executes(ctx -> {
						double value = DoubleArgumentType.getDouble(ctx, "value");
						return update(ctx.getSource(), "upwardArcBoost", String.format(Locale.ROOT, "%.2f", value), c -> c.upwardArcBoost = value);
					})))
			.then(Commands.literal("playerMomentumFactor")
				.then(Commands.argument("value", DoubleArgumentType.doubleArg(TntGrenadeConfig.MIN_PLAYER_MOMENTUM_FACTOR, TntGrenadeConfig.MAX_PLAYER_MOMENTUM_FACTOR))
					.executes(ctx -> {
						double value = DoubleArgumentType.getDouble(ctx, "value");
						return update(ctx.getSource(), "playerMomentumFactor", String.format(Locale.ROOT, "%.2f", value), c -> c.playerMomentumFactor = value);
					})));

		dispatcher.register(Commands.literal("tntgrenade")
			.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
			.then(Commands.literal("show").executes(ctx -> show(ctx.getSource())))
			.then(setNode)
			.then(Commands.literal("reload").executes(ctx -> {
				TntGrenadeConfigManager.load();
				ctx.getSource().sendSuccess(() -> Component.literal("Reloaded TNT Grenade config from disk."), true);
				return show(ctx.getSource());
			}))
			.then(Commands.literal("reset").executes(ctx -> {
				TntGrenadeConfigManager.resetToDefaults();
				ctx.getSource().sendSuccess(() -> Component.literal("Reset TNT Grenade config to defaults."), true);
				return show(ctx.getSource());
			})));
	}

	private static int update(CommandSourceStack source, String name, Object displayValue, Consumer<TntGrenadeConfig> mutator) {
		TntGrenadeConfig draft = TntGrenadeConfigManager.get().copy();
		mutator.accept(draft);
		TntGrenadeConfigManager.save(draft);
		source.sendSuccess(() -> Component.literal("Set TNT Grenade " + name + " = " + displayValue), true);
		return 1;
	}

	private static int show(CommandSourceStack source) {
		TntGrenadeConfig c = TntGrenadeConfigManager.get();
		String summary = String.format(
			Locale.ROOT,
			"TNT Grenade Config:\n"
				+ "  enableAirThrow=%s, enableSneakThrow=%s, enableKeybindThrow=%s, consumeInSurvival=%s\n"
				+ "  fuseTicks=%s, cooldownTicks=%s\n"
				+ "  throwSpeed=%.2f, upwardArcBoost=%.2f, playerMomentumFactor=%.2f",
			c.enableAirThrow,
			c.enableSneakThrow,
			c.enableKeybindThrow,
			c.consumeInSurvival,
			formatTicks(c.fuseTicks),
			formatTicks(c.cooldownTicks),
			c.throwSpeed,
			c.upwardArcBoost,
			c.playerMomentumFactor
		);
		source.sendSuccess(() -> Component.literal(summary), false);
		return 1;
	}

	private static String formatTicks(int ticks) {
		return String.format(Locale.ROOT, "%dt (%.2fs)", ticks, ticks / 20.0);
	}
}
