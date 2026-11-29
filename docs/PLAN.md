# Minecraft Java Modding — Research & Implementation Plan

> **Verdict: Yes — we can design, implement, compile, generate assets/data, and automatically test Minecraft Java 26.3 Fabric mods end-to-end on this Mac**, including headless in-world GameTests, automated client screenshots for visual inspection, and direct `.jar` deployment into your Prism Launcher instance.

---

## 1. Local Environment Audit

| Component | Current Status | Requirement for MC 26.3 Dev | Action Needed |
| :--- | :--- | :--- | :--- |
| **OS** | macOS (Apple Silicon, Homebrew at `/opt/homebrew/bin/brew`) | Supported | None |
| **Java (`java` / `javac`)** | OpenJDK **17.0.11** via **SDKMAN** (`/Users/sexto/.sdkman/...`) | **JDK 25** (class file 69.0) | Install JDK 25 via SDKMAN (`sdk install java 25-tem`) or Homebrew (`brew install --cask temurin@25`) |
| **Gradle** | Not globally installed | **Gradle 9.6.0+** (via Gradle Wrapper) | Use project-local `./gradlew` (no global install needed) |
| **Project Directory** | `/Users/sexto/dev/minecraft-mod-test` | Git repo + Fabric Gradle project | Scaffold project here |
| **Minecraft Launcher** | **Prism Launcher** (Microsoft account) | Playtesting exported `.jar` | Instance ready at `/Users/sexto/Library/Application Support/PrismLauncher/instances/Fabric 26.3` |

> **Prism Launcher Playtesting:**
> Built mod `.jar` files from `build/libs/` can be deployed directly into your Prism Launcher instance at `/Users/sexto/Library/Application Support/PrismLauncher/instances/Fabric 26.3/minecraft/mods/` for live playtesting with your Microsoft account.

---

## 2. Target Platform: Minecraft 26.3 + Fabric

### Why Minecraft 26.3 (*Wilderness Bound*) is Ideal
1. **Unobfuscated Vanilla Codebase (26.1+):** Mojang removed obfuscation from Minecraft Java Edition. Classes, methods, and fields ship with official Mojang names natively — no more Yarn vs. Mojmap remapping mismatches or `remapJar` complexity.
2. **Modern Data-Driven APIs:** Mechanics like furnace fuel, brewing fuel, and compostables are clean `DataComponents`.
3. **Matches Your Existing Prism Setup:** Directly targets your existing `Fabric 26.3` Prism Launcher instance.

### Toolchain Versions (Minecraft 26.3 + Fabric)
- **Minecraft:** `26.3`
- **Java:** `JDK 25`
- **Gradle Wrapper:** `9.6.0`+
- **Fabric Loom:** `net.fabricmc.fabric-loom` `1.17` (unobfuscated plugin ID; uses standard `implementation` and `jar` tasks instead of `modImplementation`/`remapJar`)
- **Fabric Loader:** `0.19.5`+
- **Fabric API:** `0.160.7+26.3`+ (verify latest patch on Modrinth/Maven when scaffolding)

---

## 3. Testing & Verification Strategy (5 Layers)

```mermaid
flowchart LR
    L1["1. JUnit 5 Unit Tests\n(./gradlew test)\nMilliseconds"] --> L2["2. DataGen Validation\n(./gradlew runDatagen)\nJSON / Assets Check"]
    L2 --> L3["3. Headless Server GameTest\n(./gradlew runGameTestServer)\nReal In-World Logic"]
    L3 --> L4["4. Client GameTest + Screenshots\n(./gradlew runClientGameTest)\nAI Visual Inspection"]
    L4 --> L5["5. Prism Launcher Deploy\n(build/libs/*.jar -> mods/)\nLive Playtest"]
```

1. **Layer 1 — Pure Logic Unit Tests (`./gradlew test`):**
   - Uses JUnit 5 to test math, custom codecs, config parsing, and state machines without booting Minecraft (<2 seconds).
2. **Layer 2 — Data Generation & Resource Validation (`./gradlew runDatagen`):**
   - Generates blockstates, item models, recipes, loot tables, tags, and translations from Java providers to eliminate hand-written JSON typos and missing textures.
3. **Layer 3 — Headless In-World Server GameTests (`./gradlew runGameTestServer`):**
   - Spins up a headless Minecraft 26.3 server via Gradle, places custom blocks, spawns entities, simulates ticks/interactions, asserts expected world state, and exits with pass/fail status.
   - Fully autonomous for AI iteration.
4. **Layer 4 — Automated Client GameTests + Visual Verification (`./gradlew runClientGameTest`):**
   - Uses `fabric-client-gametest-api-v1` to boot a test client, load a world, render blocks/items/GUIs, and capture screenshots via `context.takeScreenshot("test-name")`.
   - I can inspect the saved PNG screenshots directly to verify textures, 3D models, lighting, and UI alignment.
5. **Layer 5 — Interactive Playtesting (Dev Client & Prism Launcher):**
   - Quick dev iteration: `./gradlew runClient`
   - Real launcher test: `./gradlew build` produces `build/libs/<modid>-<version>.jar`, which can be copied (manually or via a convenience Gradle task) into:
     `/Users/sexto/Library/Application Support/PrismLauncher/instances/Fabric 26.3/minecraft/mods/`

---

## 4. Multi-Agent Architecture

For small-to-medium mods, **one main coordinator + on-demand subagents** keeps overhead low. For larger multi-system mods, we can activate a full **Modular Agent Roster** (via `define_subagent` or `/teamwork`):

```mermaid
flowchart TD
    Coord["Coordinator (Main Agent)\nArchitecture, Integration, Review, User Sync"]
    Coord --> Core["Gameplay & Core Engineer\nBlocks, Items, Entities, Mixins, Networking"]
    Coord --> Assets["Assets & DataGen Specialist\n16x16 Pixel Art Textures, Models, Sounds, Recipes, Lang"]
    Coord --> QA["QA & GameTest Engineer\nJUnit, Server GameTests, Client Screenshot Tests, Visual Check"]
    Coord --> Docs["Docs & Research Specialist\nMC 26.3 API Lookups, Design Docs, Changelog"]
```

| Role | Responsibilities | When to Spawn |
| :--- | :--- | :--- |
| **Coordinator (Main Agent)** | Owns the plan, `build.gradle`, registries, integration, and final checks | Always active |
| **Research / API Lookup Agent** (`research`) | Inspects MC 26.3 decompiled sources & Fabric API classes so we use exact 26.3 signatures | When working with unfamiliar 26.3 APIs |
| **Gameplay Engineer** | Implements a vertical feature slice (e.g., block + block entity + networking + screen) | Parallel feature development |
| **Asset & DataGen Specialist** | Generates 16×16 pixel-art PNG textures (Python/Pillow or image-gen + nearest-neighbor downscaling), JSON models, and DataGen providers | When adding visual items, blocks, mobs, or UI |
| **QA & GameTest Engineer** | Writes `@GameTest` suites, runs `runGameTestServer` & `runClientGameTest`, inspects screenshots, reports regressions | After each feature milestone |

We can also add a project-local rule file (e.g., `.agents/rules/minecraft-26-3.md`) documenting 26.3 unobfuscated conventions, DataGen patterns, and test commands so every agent automatically follows them.

---

## 5. Project & Documentation Layout

```text
minecraft-mod-test/
├── README.md                  # Quickstart: prerequisites, build, runClient, Prism Launcher deploy
├── docs/
│   ├── PLAN.md                # This master research & roadmap document
│   ├── DESIGN.md              # Mod concept, gameplay loop, items/blocks/entities catalog
│   ├── ARCHITECTURE.md        # Package layout, registries, networking, DataGen, Mixin policy
│   ├── TESTING.md             # How to run JUnit, Server GameTests, Client Screenshot Tests
│   └── API_NOTES_26_3.md      # Verified Minecraft 26.3 + Fabric API patterns & gotchas
├── src/
│   ├── main/                  # Common/server mod code & static resources
│   ├── client/                # Client-only rendering, screens, keybinds (split sources)
│   ├── datagen/               # Automated JSON generator providers
│   ├── test/                  # Fast JUnit 5 unit tests
│   └── gametest/              # Server GameTests + Client Screenshot GameTests
└── CHANGELOG.md
```

---

## 6. Phased Implementation Roadmap

### Phase 0: Environment & Project Scaffold
1. Install **JDK 25** via SDKMAN (keeping Java 17 installed alongside it) and verify `java -version`.
2. Initialize Git repo in `/Users/sexto/dev/minecraft-mod-test`.
3. Create Gradle `9.6.0` wrapper + `build.gradle` targeting **Minecraft 26.3** + **Fabric** (`fabric-loom 1.17`, split `main`/`client` sources, `datagen`, `gametest`).
4. Add a convenience Gradle task or script to copy the built `.jar` to your Prism Launcher `Fabric 26.3/minecraft/mods/` folder (optional/explicitly invoked).
5. Create the remaining `docs/` files (`README.md`, `DESIGN.md`, `ARCHITECTURE.md`, `TESTING.md`) and project agent rules.
6. Verify `./gradlew build` compiles cleanly and fetches 26.3 unobfuscated sources.

### Phase 1: Vertical Slice & Test Harness Proof-of-Concept
1. Implement 1 minimal custom item + 1 custom block (with a generated 16×16 pixel-art texture) + DataGen for its model, loot table, and crafting recipe.
2. Write and run all automated test layers:
   - 1 **JUnit 5** test (`./gradlew test`)
   - 1 **Server GameTest** (`./gradlew runGameTestServer`) verifying in-world block placement and interaction
   - 1 **Client GameTest** (`./gradlew runClientGameTest`) capturing a screenshot for visual inspection
3. Launch in `./gradlew runClient` and/or drop the `.jar` into your Prism Launcher `Fabric 26.3` instance to confirm end-to-end playability.

### Phase 2: Design & Feature Implementation (Your Actual Mod)
1. Flesh out `docs/DESIGN.md` with your actual mod concept.
2. Build features in vertical slices (code + assets + DataGen + GameTests), delegating to specialized subagents as needed.

### Phase 3: Polish, Visual QA & Packaging
1. Run the full verification suite and visually inspect all screenshots.
2. Test the final release `.jar` inside your Prism Launcher `Fabric 26.3` instance.
3. Update `CHANGELOG.md` and `README.md`.

---

## 7. Next Steps / Quick Confirmations

1. **JDK 25 Setup:** Confirm you'd like to install **JDK 25** via SDKMAN (leaving your current Java 17 intact) and kick off **Phase 0** in `/Users/sexto/dev/minecraft-mod-test`.
2. **Mod Concept:** Start with the Phase 0 + Phase 1 proof-of-concept template first, or jump straight into a specific mod idea you already have?
