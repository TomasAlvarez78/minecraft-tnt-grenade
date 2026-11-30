# Testing Guide

## 1. Pure Logic Unit Tests (JUnit 5)
Fast (<2s), no Minecraft launch required:
```zsh
./gradlew test
```

## 2. Headless Minecraft 26.3 Server GameTests
Launches an automated headless Minecraft 26.3 server, executes `@GameTest` assertions in-world, and exits with code 0 on pass:
```zsh
./gradlew runGameTest
```

## 3. Automated Client GameTests & Screenshots
Boots a test Minecraft 26.3 client, runs `FabricClientGameTest` scenarios, and saves screenshots for visual inspection:
```zsh
./gradlew runClientGameTest
```

## 4. Interactive Dev Client
```zsh
./gradlew runClient
```

## 5. Prism Launcher Playtesting
Deploy the built `.jar` directly into your `Fabric 26.3` Prism Launcher instance:
```zsh
./gradlew deployToPrism

# Or point to a custom Prism Launcher mods directory:
./gradlew deployToPrism -PprismModsDir="/path/to/PrismLauncher/instances/Fabric 26.3/minecraft/mods"
```
Default macOS target directory:
`~/Library/Application Support/PrismLauncher/instances/Fabric 26.3/minecraft/mods/`
