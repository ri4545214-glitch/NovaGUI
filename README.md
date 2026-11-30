# NovaGUI

A client-side Fabric Click GUI mod for Minecraft Java 1.21.11.

## Working modules

- **HUD** — displays live FPS, XYZ coordinates, health and hunger.
- **Sprint** — automatically sprints while moving forward, when the player is not sneaking, blocked, riding or flying.
- **Fullbright** — temporarily sets the vanilla gamma option to maximum and restores the previous value when disabled.

## GUI features

- Press **Right Shift** to open or close the GUI.
- Draggable dark interface with Modules, Appearance, Settings and Config tabs.
- Circular HSB color wheel and six accent presets.
- Animated opening transition with adjustable speed.
- Settings are saved to `.minecraft/config/novagui.json`.

## Build

Requires JDK 21 and internet access for Gradle dependencies.

```bash
gradle build
```

The mod JAR is generated in `build/libs/`.

GitHub Actions also builds the project on pushes and pull requests to `main`. Download the build artifact from the Actions run.

## Install in MJ Launcher

1. Create/select a Minecraft Java 1.21.11 profile with Fabric Loader.
2. Install Fabric API for 1.21.11.
3. Put the NovaGUI JAR in that profile's `mods` folder.
4. Launch and press **Right Shift** in-game.

## Notes

- This is a client-side utility mod. Sprint behavior is local and cannot bypass server movement rules.
- Fullbright changes the local vanilla gamma option; it does not grant server-side permissions or reveal information blocked by server rules.
- The Background blur toggle remains a saved UI preference; a blur shader is not implemented yet.

## License

MIT
