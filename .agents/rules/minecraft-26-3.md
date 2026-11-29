# Minecraft 26.3 + Fabric Project Rules

- **Target Environment:** Minecraft Java Edition `26.3` (unobfuscated), Fabric Loader `0.20.1+`, Fabric Loom `net.fabricmc.fabric-loom`, JDK `25`.
- **Unobfuscated Names & 26.3 APIs:** Always use official Mojang class/method names (`Level`, `InteractionResult`, `PrimedTnt`, `EntityTypes.TNT`, `Vec3`, `Items`). Note 26.3-specific APIs: built-in entity types live on `EntityTypes` (plural), active screen is `client.gui.screen()` / `client.gui.setScreen(...)`, entity arm swing is `swing(hand, SwingAnimation.DEFAULT, sendToSelf)`, commands use `Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)`, keybinds use `KeyMappingHelper.registerKeyMapping` with `KeyMapping.Category`, and networking uses `PayloadTypeRegistry.serverboundPlay()`. Never use legacy Yarn names.
- **Standard Gradle Scopes:** Use `implementation` (not legacy `modImplementation`) and `jar` (not `remapJar`).
- **Split Sources:** Never import client-only classes (`net.minecraft.client.*`) inside `src/main/`. Put client-only code in `src/client/`.
- **Spectator & Side Guards:** Fabric callbacks (`UseItemCallback`, `UseBlockCallback`) fire before vanilla spectator checks and on both logical sides — always guard `player.isSpectator()` and gate world mutations with `!level.isClientSide()`.
- **Verification Gate:** Before finishing any feature change, run `./gradlew test` and `./gradlew runGameTest` to verify compilation, unit logic, and in-world behavior.
- **Git Hygiene:** Always use **Conventional Commits** following `docs/GIT_CONVENTIONS.md` (`<type>(<scope>): <description>`). Keep commits atomic and never commit `build/`, `.gradle/`, `run/`, or `log/`.
