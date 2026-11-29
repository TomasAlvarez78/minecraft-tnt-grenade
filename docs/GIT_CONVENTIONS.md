# Git & Conventional Commits Guide

This repository follows the [Conventional Commits 1.0.0](https://www.conventionalcommits.org/) specification so history stays readable and easy to turn into changelogs.

## Commit Message Format
```text
<type>(<optional-scope>): <imperative lowercase summary>

<optional body explaining why>
```

### Allowed Types
| Type | When to Use |
| :--- | :--- |
| `feat` | New user-facing gameplay feature, keybind, command, or UI |
| `fix` | Bug fix in mod behavior, networking, or persistence |
| `docs` | Documentation-only changes (`README.md`, `docs/`, rules) |
| `test` | Adding or updating JUnit 5 tests, Server GameTests, or Client GameTests |
| `refactor` | Code restructuring without behavior changes |
| `chore` | Tooling, Gradle config, `.gitignore`, SDKMAN, dependencies |
| `build` | Build system or Mod Menu / Fabric Loom configuration changes |

### Common Scopes
- `grenade` — core TNT throw & detonation mechanics
- `config` — JSON persistence, validation, and `/tntgrenade` commands
- `ui` — in-game settings screen and Mod Menu integration
- `input` — keybinds (`R`, `K`)
- `net` — client-to-server networking payloads
- `build` — Gradle, Fabric Loom, dependencies, Prism deploy task
- `docs` — documentation files

### Examples
- `chore(build): scaffold Fabric 26.3 Gradle project with JDK 25`
- `feat(config): add live JSON persistence and /tntgrenade commands`
- `feat(input): add R keybind and C2S packet to throw TNT grenades`
- `feat(ui): add K settings screen with validated min/max inputs and Mod Menu hook`
- `test(config): add JUnit 5, Server GameTest, and Client UI screenshot tests`

### Hygiene Rules
- Keep each commit atomic (one logical change per commit).
- Never commit `build/`, `.gradle/`, `run/`, or `log/` directories.
- Run `./gradlew test` and `./gradlew runGameTest` before committing gameplay or config changes.
