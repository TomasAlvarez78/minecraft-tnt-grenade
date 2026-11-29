# TNT Grenade (Minecraft 26.3 + Fabric)

A lightweight, KISS Fabric mod for **Minecraft Java Edition 26.3** that lets you throw vanilla **TNT** like a grenade when right-clicking into the air (or whenever TNT is not placeable), or while sneaking.

## Prerequisites
- **JDK 25** (managed via SDKMAN — see `.sdkmanrc`)
- **Gradle Wrapper** (`./gradlew` included, Gradle 9.8.2)

## Common Commands
```zsh
# Build mod jar & run JUnit 5 unit tests
./gradlew build

# Run fast JUnit 5 tests only
./gradlew test

# Run headless Minecraft 26.3 Server GameTests
./gradlew runGameTest

# Run automated Client GameTests (with screenshots)
./gradlew runClientGameTest

# Launch a dev Minecraft 26.3 client
./gradlew runClient

# Copy built jar into Prism Launcher's Fabric 26.3 instance
./gradlew deployToPrism
```

## Documentation
- [docs/PLAN.md](docs/PLAN.md) — Overall research & project roadmap
- [docs/DESIGN.md](docs/DESIGN.md) — TNT Grenade gameplay specification
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — Code layout & Minecraft 26.3 conventions
- [docs/TESTING.md](docs/TESTING.md) — Multi-layer automated & manual testing guide
