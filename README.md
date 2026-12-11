# Cat Jump Barrels

A retro arcade platformer inspired by the Atari 2600 *Donkey Kong*, written in Kotlin with Compose Multiplatform. Runs on desktop (Windows, macOS, Linux) and in the browser (WebAssembly with a JavaScript fallback).

[![Build](https://github.com/PedroGM80/CatJumpsBarrels/actions/workflows/build-and-deploy.yml/badge.svg?branch=develop)](https://github.com/PedroGM80/CatJumpsBarrels/actions/workflows/build-and-deploy.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF.svg?logo=kotlin)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4.svg)](https://www.jetbrains.com/compose-multiplatform/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**[Play in your browser](https://pedrogm80.github.io/CatJumpsBarrels/)**

![Gameplay](screenShot.png)

## The game

Guide the cat from the bottom of a rusty industrial tower to the top while the boss throws barrels down the girders. Climb ladders, jump barrels, grab the golden fish and reach the goal to advance.

- **4 stages that loop with rising difficulty**: Night Shift, Rusty Sunset, Toxic Fog and Blood Moon. Each one has its own ladder layout, ambient color and barrel rate. From level 2 the middle ladders are broken, so the short way up is gone.
- **Golden fish power-up**: for a few seconds the cat smashes barrels on contact for bonus points.
- **3 lives** with a short invincibility window after each hit.
- **Synthesized audio**: music and sound effects generated in code (Java Sound on desktop, Web Audio in the browser).
- **Local high scores** with player names.
- **Touch controls** in the web version on phones and tablets.

### Controls

| Key | Action |
|-----|--------|
| `←` `→` / `A` `D` | Move |
| `↑` `↓` / `W` `S` | Climb / descend ladders |
| `Space` | Jump |
| `P` | Pause |
| `Esc` | Quit menu |
| `R` | Restart after game over |

### Scoring

| Action | Points |
|--------|--------|
| Jump over a barrel | 100 |
| Grab the golden fish | 100 |
| Smash a barrel while powered up | 300 |
| Reach the goal | 1000 |

## Running it

Requires JDK 17 or newer. The Gradle wrapper downloads everything else.

```bash
# Desktop
./gradlew :composeApp:run

# Browser (dev server with hot reload, Wasm)
./gradlew :webApp:wasmJsBrowserDevelopmentRun

# Web build for publishing (Wasm + JS fallback)
./gradlew :webApp:composeCompatibilityBrowserDistribution
# output: webApp/build/dist/composeWebCompatibility/productionExecutable

# Desktop installers
./gradlew :composeApp:packageDmg     # macOS
./gradlew :composeApp:packageMsi     # Windows
./gradlew :composeApp:packageDeb     # Linux
./gradlew :composeApp:packageUberJarForCurrentOS
```

On Windows use `gradlew.bat`.

## Tests

```bash
./gradlew jvmTest desktopTest
```

Besides unit tests, the suite includes:

- **Level walkthrough**: a scripted player climbs levels 1-8 to prove every layout can be completed.
- **Bot playthrough**: a bot plays 30 minutes of game time against the real `ViewModel`, checking invariants (lives, score, level, entity bounds) and reporting per-level stats used to tune difficulty.
- **Pause and invincibility timing**: timers run on the game clock, so pausing or switching tabs freezes them.

## Architecture

Clean Architecture split into Gradle modules:

```
model         Entities, game state, level designs, constants (pure Kotlin)
input         Input abstraction
domain        Use cases: player update, barrel spawning, collisions...
data          Persistence (high scores) per platform
presentation  ViewModels, fixed-step 60 Hz game loop
composeApp    Compose UI, renderer, audio, desktop entry point
webApp        Browser entry point, touch controls
core          Shared utilities
```

- The game loop runs at a fixed 60 Hz step driven by `withFrameNanos`, independent of the display refresh rate.
- All gameplay timers use the game clock rather than wall time.
- Dependency injection with Koin; state exposed through `StateFlow` and coroutines.
- `webMain` source sets share the browser code between the `js` and `wasmJs` targets.

## CI/CD

GitHub Actions (`.github/workflows/build-and-deploy.yml`):

- Runs the tests and builds desktop packages on Linux, macOS and Windows for every push and pull request.
- Builds the web version and a zip ready to upload to itch.io.
- Deploys the web version to GitHub Pages on every push to `develop`.
- Attaches all packages to a GitHub Release when one is published.

Dependabot keeps Gradle dependencies and Actions up to date.

## Credits

- Developed by Pedro Gallego Morales ([TeckelSoft](https://github.com/PedroGM80))
- Font: Press Start 2P (Google Fonts)
- Inspired by *Donkey Kong* for the Atari 2600 (Coleco, 1982). Original concept by Nintendo.

## License

[MIT](LICENSE)
