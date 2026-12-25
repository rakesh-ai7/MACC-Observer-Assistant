# MACC Observer Assistant 2.0.0 (Fabric, Minecraft 1.21)

**Status: not yet compiled or tested in game.** Build it first and expect to fix errors.

## Build (JDK 21)
- VS Code terminal: `./gradlew build` (Windows: `.\gradlew.bat build`). First run downloads Gradle and Minecraft.
- Or push to GitHub: the included Actions workflow builds the JAR and uploads it as `mod-jar`.
- JAR: `build/libs/macc_observer_assistant-2.0.0.jar`. Put it in `mods/` with Fabric API for 1.21.

## Controls (all changeable in Options > Controls)
| Key | Action |
|---|---|
| V | Smart placement on/off |
| ] / [ | Next / previous direction |
| Left Alt + wheel | Rotate |
| B | Restore vanilla placement |
| G | Ghost preview on/off |
| H | Manual / Automatic |
| R | Six-direction selector |
| K | Settings |

## Automatic rules
- SURFACE: output/piston head points away from the clicked face (observer watches that block).
- CAMERA: vanilla camera-based orientation.
- TOWARD_PLAYER: output/piston head points toward you.
Rotating by hand switches to Manual.

## Multiplayer
The server needs the mod and Fabric API. The client sends only a direction id; the server builds and validates the state.
Without the mod on the server, placement stays vanilla and the HUD says so.
Server-side block toggles come from the server's config.

## Limitations
- Sodium, Iris and MACC VISION compatibility is untested; the ghost may look different under shaders.
- The ghost uses the block's standard model, drawn full-bright.
- The preview refreshes 20 times a second and hides while any screen is open.
- Aiming at a chest or similar without sneaking opens it, even though a preview shows.

## Test checklist
- [ ] Each of the 5 blocks in all 6 directions (check F3 `facing`)
- [ ] Manual rotation, each automatic rule
- [ ] Preview matches the placed block; red box where blocked
- [ ] Settings persist after restart; V/B give vanilla behaviour
- [ ] Dedicated server with and without the mod
- [ ] Sodium + Iris, with and without MACC VISION
