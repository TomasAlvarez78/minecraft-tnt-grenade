package com.sexto.tntgrenade.client;

import com.sexto.tntgrenade.config.TntGrenadeConfig;
import com.sexto.tntgrenade.config.TntGrenadeConfigManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Native Minecraft 26.3 settings screen for TNT Grenade.
 * Uses ON/OFF toggle buttons and validated [min..max] text input boxes.
 * Saving applies changes immediately without restarting Minecraft.
 */
public class TntGrenadeConfigScreen extends Screen {
	private static final int COLOR_TEXT_VALID = 0xFFE0E0E0;
	private static final int COLOR_TEXT_INVALID = 0xFFFF5555;
	private static final int TOGGLE_WIDTH = 176;
	private static final int LABEL_WIDTH = 212;
	private static final int INPUT_WIDTH = 74;
	private static final int HINT_WIDTH = 62;
	private static final int ROW_HEIGHT = 20;

	private final Screen parent;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 28, 34);
	private final List<ValidatedField> fields = new ArrayList<>();

	private TntGrenadeConfig draft;
	private CycleButton<Boolean> airThrowButton;
	private CycleButton<Boolean> sneakThrowButton;
	private CycleButton<Boolean> keybindThrowButton;
	private CycleButton<Boolean> consumeSurvivalButton;
	private StringWidget statusLabel;
	private Button saveButton;

	public TntGrenadeConfigScreen(Screen parent) {
		super(Component.translatable("screen.tnt_grenade.config.title"));
		this.parent = parent;
		this.draft = TntGrenadeConfigManager.get().copy();
	}

	@Override
	protected void init() {
		this.fields.clear();
		this.layout.addTitleHeader(this.title, this.font);

		LinearLayout body = LinearLayout.vertical().spacing(6);

		// 1. Toggle Grid (2x2)
		GridLayout toggles = new GridLayout();
		toggles.columnSpacing(8).rowSpacing(4);
		GridLayout.RowHelper toggleRows = toggles.createRowHelper(2);

		this.airThrowButton = toggleRows.addChild(
			CycleButton.onOffBuilder(this.draft.enableAirThrow)
				.withTooltip(value -> Tooltip.create(Component.literal("Right-click TNT into open air or non-placeable spots to throw.")))
				.create(0, 0, TOGGLE_WIDTH, ROW_HEIGHT, Component.literal("Air Throw"), (btn, val) -> this.draft.enableAirThrow = val)
		);

		this.sneakThrowButton = toggleRows.addChild(
			CycleButton.onOffBuilder(this.draft.enableSneakThrow)
				.withTooltip(value -> Tooltip.create(Component.literal("Hold Sneak + Right-click TNT even when aiming at a block to throw.")))
				.create(0, 0, TOGGLE_WIDTH, ROW_HEIGHT, Component.literal("Sneak Throw"), (btn, val) -> this.draft.enableSneakThrow = val)
		);

		this.keybindThrowButton = toggleRows.addChild(
			CycleButton.onOffBuilder(this.draft.enableKeybindThrow)
				.withTooltip(value -> Tooltip.create(Component.literal("Press the Throw TNT keybind (default: R) while holding TNT.")))
				.create(0, 0, TOGGLE_WIDTH, ROW_HEIGHT, Component.literal("Keybind (R)"), (btn, val) -> this.draft.enableKeybindThrow = val)
		);

		this.consumeSurvivalButton = toggleRows.addChild(
			CycleButton.onOffBuilder(this.draft.consumeInSurvival)
				.withTooltip(value -> Tooltip.create(Component.literal("Consume 1 TNT per throw in Survival/Adventure mode.")))
				.create(0, 0, TOGGLE_WIDTH, ROW_HEIGHT, Component.literal("Consume TNT"), (btn, val) -> this.draft.consumeInSurvival = val)
		);

		body.addChild(toggles, LayoutSettings::alignHorizontallyCenter);

		// 2. Validated [min..max] numeric text input rows
		LinearLayout inputs = LinearLayout.vertical().spacing(4);

		addIntField(
			inputs,
			"Fuse Ticks",
			TntGrenadeConfig.MIN_FUSE_TICKS,
			TntGrenadeConfig.MAX_FUSE_TICKS,
			this.draft.fuseTicks,
			v -> this.draft.fuseTicks = v,
			v -> String.format(Locale.ROOT, "%.2fs", v / 20.0),
			"Time before thrown TNT explodes (20 ticks = 1.0s)."
		);

		addIntField(
			inputs,
			"Cooldown Ticks",
			TntGrenadeConfig.MIN_COOLDOWN_TICKS,
			TntGrenadeConfig.MAX_COOLDOWN_TICKS,
			this.draft.cooldownTicks,
			v -> this.draft.cooldownTicks = v,
			v -> String.format(Locale.ROOT, "%.2fs", v / 20.0),
			"Delay between throws (0 = no cooldown, 20 ticks = 1.0s)."
		);

		addDoubleField(
			inputs,
			"Throw Speed",
			TntGrenadeConfig.MIN_THROW_SPEED,
			TntGrenadeConfig.MAX_THROW_SPEED,
			this.draft.throwSpeed,
			v -> this.draft.throwSpeed = v,
			v -> "blk/tick",
			"Forward launch speed (1.25 feels like a snowball)."
		);

		addDoubleField(
			inputs,
			"Upward Arc",
			TntGrenadeConfig.MIN_UPWARD_ARC_BOOST,
			TntGrenadeConfig.MAX_UPWARD_ARC_BOOST,
			this.draft.upwardArcBoost,
			v -> this.draft.upwardArcBoost = v,
			v -> "blk/tick",
			"Extra upward velocity for a natural grenade lob arc."
		);

		addDoubleField(
			inputs,
			"Momentum Transfer",
			TntGrenadeConfig.MIN_PLAYER_MOMENTUM_FACTOR,
			TntGrenadeConfig.MAX_PLAYER_MOMENTUM_FACTOR,
			this.draft.playerMomentumFactor,
			v -> this.draft.playerMomentumFactor = v,
			v -> String.format(Locale.ROOT, "%.0f%%", v * 100.0),
			"How much of your running/jumping speed transfers to the thrown TNT."
		);

		body.addChild(inputs, LayoutSettings::alignHorizontallyCenter);

		// 3. Live validation / status message
		this.statusLabel = new StringWidget(360, 14, Component.empty(), this.font);
		body.addChild(this.statusLabel, LayoutSettings::alignHorizontallyCenter);

		this.layout.addToContents(body);

		// 4. Footer buttons
		LinearLayout footer = LinearLayout.horizontal().spacing(8);
		footer.addChild(
			Button.builder(Component.literal("Reset Defaults"), btn -> resetDraftToDefaults())
				.width(108)
				.build()
		);
		footer.addChild(
			Button.builder(CommonComponents.GUI_CANCEL, btn -> onClose())
				.width(96)
				.build()
		);
		this.saveButton = footer.addChild(
			Button.builder(Component.literal("Save & Done"), btn -> saveAndClose())
				.width(116)
				.build()
		);
		this.layout.addToFooter(footer);

		this.layout.visitWidgets(this::addRenderableWidget);
		this.repositionElements();
		revalidateAll();
	}

	@Override
	protected void repositionElements() {
		this.layout.arrangeElements();
	}

	@Override
	public void onClose() {
		if (this.minecraft != null) {
			this.minecraft.gui.setScreen(this.parent);
		}
	}

	private void addIntField(
		LinearLayout parentLayout,
		String label,
		int min,
		int max,
		int initialValue,
		IntConsumer setter,
		java.util.function.IntFunction<String> hintFormatter,
		String tooltipText
	) {
		LinearLayout row = LinearLayout.horizontal().spacing(6);
		String rangeLabel = label + " [" + min + ".." + max + "]";
		StringWidget nameWidget = new StringWidget(LABEL_WIDTH, ROW_HEIGHT, Component.literal(rangeLabel), this.font);
		EditBox box = new EditBox(this.font, INPUT_WIDTH, ROW_HEIGHT, Component.literal(label));
		box.setMaxLength(10);
		box.setTooltip(Tooltip.create(Component.literal(tooltipText)));
		StringWidget hintWidget = new StringWidget(HINT_WIDTH, ROW_HEIGHT, Component.literal(hintFormatter.apply(initialValue)), this.font);

		ValidatedField field = new ValidatedField(
			label,
			box,
			hintWidget,
			text -> {
				try {
					int parsed = Integer.parseInt(text.trim());
					if (parsed < min || parsed > max) {
						return ValidationResult.error(label + " must be between " + min + " and " + max);
					}
					setter.accept(parsed);
					return ValidationResult.ok(hintFormatter.apply(parsed));
				} catch (NumberFormatException e) {
					return ValidationResult.error(label + " must be a whole number (" + min + ".." + max + ")");
				}
			},
			() -> String.valueOf(initialValue)
		);

		box.setValue(String.valueOf(initialValue));
		box.setResponder(text -> revalidateAll());
		this.fields.add(field);

		row.addChild(nameWidget);
		row.addChild(box);
		row.addChild(hintWidget);
		parentLayout.addChild(row);
	}

	private void addDoubleField(
		LinearLayout parentLayout,
		String label,
		double min,
		double max,
		double initialValue,
		DoubleConsumer setter,
		java.util.function.DoubleFunction<String> hintFormatter,
		String tooltipText
	) {
		LinearLayout row = LinearLayout.horizontal().spacing(6);
		String rangeLabel = String.format(Locale.ROOT, "%s [%.2f..%.2f]", label, min, max);
		StringWidget nameWidget = new StringWidget(LABEL_WIDTH, ROW_HEIGHT, Component.literal(rangeLabel), this.font);
		EditBox box = new EditBox(this.font, INPUT_WIDTH, ROW_HEIGHT, Component.literal(label));
		box.setMaxLength(10);
		box.setTooltip(Tooltip.create(Component.literal(tooltipText)));
		StringWidget hintWidget = new StringWidget(HINT_WIDTH, ROW_HEIGHT, Component.literal(hintFormatter.apply(initialValue)), this.font);

		String formattedInit = String.format(Locale.ROOT, "%.2f", initialValue);
		ValidatedField field = new ValidatedField(
			label,
			box,
			hintWidget,
			text -> {
				try {
					double parsed = Double.parseDouble(text.trim());
					if (!Double.isFinite(parsed) || parsed < min || parsed > max) {
						return ValidationResult.error(String.format(Locale.ROOT, "%s must be between %.2f and %.2f", label, min, max));
					}
					setter.accept(parsed);
					return ValidationResult.ok(hintFormatter.apply(parsed));
				} catch (NumberFormatException e) {
					return ValidationResult.error(String.format(Locale.ROOT, "%s must be a number (%.2f..%.2f)", label, min, max));
				}
			},
			() -> formattedInit
		);

		box.setValue(formattedInit);
		box.setResponder(text -> revalidateAll());
		this.fields.add(field);

		row.addChild(nameWidget);
		row.addChild(box);
		row.addChild(hintWidget);
		parentLayout.addChild(row);
	}

	private void revalidateAll() {
		String firstError = null;
		for (ValidatedField field : this.fields) {
			ValidationResult result = field.validator.apply(field.box.getValue());
			if (result.valid) {
				field.box.setTextColor(COLOR_TEXT_VALID);
				field.hint.setMessage(Component.literal(result.hint).withStyle(ChatFormatting.GRAY));
			} else {
				field.box.setTextColor(COLOR_TEXT_INVALID);
				field.hint.setMessage(Component.literal("Invalid").withStyle(ChatFormatting.RED));
				if (firstError == null) {
					firstError = result.errorMessage;
				}
			}
		}

		if (firstError == null) {
			this.statusLabel.setMessage(
				Component.literal("Changes apply immediately on Save (no restart needed).").withStyle(ChatFormatting.GREEN)
			);
			this.saveButton.active = true;
		} else {
			this.statusLabel.setMessage(Component.literal(firstError).withStyle(ChatFormatting.RED));
			this.saveButton.active = false;
		}
	}

	private void resetDraftToDefaults() {
		TntGrenadeConfig defaults = TntGrenadeConfig.defaults();
		this.draft = defaults.copy();
		this.airThrowButton.setValue(defaults.enableAirThrow);
		this.sneakThrowButton.setValue(defaults.enableSneakThrow);
		this.keybindThrowButton.setValue(defaults.enableKeybindThrow);
		this.consumeSurvivalButton.setValue(defaults.consumeInSurvival);

		// Reset text boxes in order of registration
		String[] defaultTexts = new String[] {
			String.valueOf(defaults.fuseTicks),
			String.valueOf(defaults.cooldownTicks),
			String.format(Locale.ROOT, "%.2f", defaults.throwSpeed),
			String.format(Locale.ROOT, "%.2f", defaults.upwardArcBoost),
			String.format(Locale.ROOT, "%.2f", defaults.playerMomentumFactor)
		};
		for (int i = 0; i < Math.min(this.fields.size(), defaultTexts.length); i++) {
			this.fields.get(i).box.setValue(defaultTexts[i]);
		}
		revalidateAll();
	}

	private void saveAndClose() {
		revalidateAll();
		if (!this.saveButton.active) {
			return;
		}
		TntGrenadeConfigManager.save(this.draft);
		onClose();
	}

	private record ValidationResult(boolean valid, String hint, String errorMessage) {
		static ValidationResult ok(String hint) {
			return new ValidationResult(true, hint, null);
		}

		static ValidationResult error(String message) {
			return new ValidationResult(false, "", message);
		}
	}

	private record ValidatedField(
		String label,
		EditBox box,
		StringWidget hint,
		java.util.function.Function<String, ValidationResult> validator,
		java.util.function.Supplier<String> initialText
	) {
	}
}
