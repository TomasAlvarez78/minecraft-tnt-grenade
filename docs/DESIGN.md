# TNT Grenade — Gameplay & Config Design

## Concept (KISS)
Turn vanilla **TNT** (`Items.TNT`) into a customizable throwable grenade without adding extra items, crafting recipes, or custom textures.

## Controls & Interaction Rules
| Player Action (Holding TNT) | Result |
| :--- | :--- |
| Right-click solid, placeable block face (not sneaking) | Places a normal vanilla TNT block |
| Right-click interactive block (Chest, Door, Button, etc., not sneaking) | Normal vanilla block interaction (does **not** throw) |
| Right-click open air / out of reach / non-placeable spot | Throws a primed TNT grenade *(if `enableAirThrow` is ON)* |
| Sneak + Right-click anywhere (air or block) | Throws a primed TNT grenade *(if `enableSneakThrow` is ON)* |
| Press **`R`** (main hand or offhand holds TNT) | Throws a primed TNT grenade immediately *(if `enableKeybindThrow` is ON)* |
| Press **`K`** (or use **Mod Menu**) | Opens the live **TNT Grenade Settings** screen (no restart needed) |
| Spectator mode | Ignored (`PASS`) |

## Configurable Parameters (`config/tnt_grenade.json`)
| Option | Type | Default | Min | Max | Notes |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `enableAirThrow` | boolean | `true` | — | — | Toggle open-air right-click throws |
| `enableSneakThrow` | boolean | `true` | — | — | Toggle sneak + right-click throws |
| `enableKeybindThrow` | boolean | `true` | — | — | Toggle `R` keybind throws |
| `consumeInSurvival` | boolean | `true` | — | — | Consume 1 TNT per throw in Survival/Adventure |
| `fuseTicks` | int | `60` (`3.0s`) | `10` (`0.5s`) | `200` (`10.0s`) | 20 ticks = 1.0 second |
| `cooldownTicks` | int | `10` (`0.5s`) | `0` (`0.0s`) | `200` (`10.0s`) | 0 disables throw cooldown |
| `throwSpeed` | double | `1.25` | `0.25` | `3.00` | Forward launch speed (blocks/tick) |
| `upwardArcBoost` | double | `0.15` | `0.00` | `0.60` | Upward lob boost (blocks/tick) |
| `playerMomentumFactor` | double | `0.25` | `0.00` | `1.00` | Fraction of player motion inherited |
