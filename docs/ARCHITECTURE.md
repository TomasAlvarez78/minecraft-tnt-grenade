# Architecture — TNT Grenade (Minecraft 26.3 + Fabric)

## Minecraft 26.3 Key Conventions
- **Unobfuscated Vanilla Code:** Starting in Minecraft 26.1+, Mojang ships unobfuscated Java Edition classes with official names (`Level`, `PrimedTnt`, `InteractionResult`, `Vec3`, etc.).
- **Fabric Loom Plugin:** Uses `net.fabricmc.fabric-loom` with standard Gradle `implementation` dependencies and `jar` task (no `modImplementation` / `remapJar` / Yarn mappings).
- **Java Version:** JDK 25 (`options.release = 25`).
- **Split Environment Source Sets:** `loom.splitEnvironmentSourceSets()` enforces compile-time separation between common/server (`src/main`) and client-only (`src/client`) code.

## Package Layout
```text
src/
├── main/java/com/sexto/tntgrenade/
│   ├── TntGrenadeMod.java        # ModInitializer entrypoint
│   ├── TntGrenadeHandler.java    # UseItemCallback + UseBlockCallback (sneak-throw)
│   └── TntGrenadeMath.java       # Pure math for throw velocity & spawn offset
├── client/java/com/sexto/tntgrenade/client/
│   └── TntGrenadeClient.java     # ClientModInitializer entrypoint
├── test/java/com/sexto/tntgrenade/
│   └── ...                       # Fast JUnit 5 pure-logic unit tests
└── gametest/java/com/sexto/tntgrenade/
    └── ...                       # Server GameTests & Client Screenshot GameTests
```
