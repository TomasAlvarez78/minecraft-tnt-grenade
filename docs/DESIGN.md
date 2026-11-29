# TNT Grenade — Gameplay Design

## Concept (KISS)
Turn vanilla **TNT** (`Items.TNT`) into a throwable grenade without adding extra items, crafting recipes, or custom textures.

## Controls & Interaction Rules
| Player Action (Holding TNT) | Result |
| :--- | :--- |
| Right-click solid, placeable block face (not sneaking) | Places a normal vanilla TNT block |
| Right-click interactive block (Chest, Door, Button, etc., not sneaking) | Normal vanilla block interaction (does **not** throw) |
| Right-click open air / out of reach / non-placeable spot | Throws a primed TNT grenade |
| Sneak + Right-click anywhere (air or block) | Throws a primed TNT grenade (overrides placement) |
| Spectator mode | Ignored (`PASS`) |

## Physics & Balance Constants
- **Fuse duration:** `60` ticks (`3.0` seconds)
- **Throw speed:** `1.25` blocks/tick (snowball-like arc)
- **Upward arc boost:** `+0.15` blocks/tick Y velocity
- **Player momentum inheritance:** `0.25x` player movement velocity
- **Spawn forward offset:** `0.5` blocks in front of player eye position (`eyeY - 0.15`)
- **Throw cooldown:** `10` ticks (`0.5` seconds) to prevent accidental stack dumping
- **Item consumption:** Consumes `1` TNT in Survival/Adventure; unlimited in Creative
- **Audio feedback:** `SoundEvents.TNT_PRIMED` + `SoundEvents.SNOWBALL_THROW`
