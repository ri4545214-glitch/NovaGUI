# NovaGUI

A client-side Fabric Click GUI mod for Minecraft Java 1.21.11.

## Working modules

- **HUD** — displays live FPS, XYZ coordinates, health, hunger and optional movement speed in blocks per second.
- **Sprint** — automatically sprints while moving forward, when the player is not sneaking, blocked, riding or flying.
- **Fullbright** — temporarily sets the vanilla gamma option to maximum and restores the previous value when disabled.
- **Speed HUD** — adds a live blocks-per-second readout to the compact HUD panel.

## GUI features

- Press **Right Shift** to open or close the GUI.
- Draggable dark interface with Modules, Combat, Extras, Appearance, Settings and Config tabs.
- Animated accent particles, smooth panel opening, and persistent settings.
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

## Extra HUD modules

Ten optional modules can be toggled in the Extras tab: Direction HUD, World Clock, Armor Status, Effect Count, Target Info, Keystrokes, World Info, Motion Readout, Extra Coordinates, and Animated Watermark. Their values are saved in `novagui.json`.

## License

MIT


## Combat modules

The Combat tab includes configurable entity ESP (players/mobs, 2D/3D outlines, glow, theme color, invisibility filter and range) plus optional PvP assistance:

- **Aimbot** — smoothly aims at the nearest visible player in range.
- **Auto Mace** — selects a hotbar mace and attacks while falling for a smash hit.
- **Shield Breaker** — switches to a hotbar axe and attacks a player who is actively blocking.
- **Mace Aim** — adjusts aim above the target while a mace is held.

These options are disabled by default. Use only in single-player, private testing, or servers where combat automation is allowed; public servers may prohibit it.


## Multiplayer fair-play protection

NovaGUI automatically disables entity ESP, aimbot, auto mace, shield breaker, mace aim, auto sprint and fullbright when connected to a multiplayer server. These settings are saved as disabled so they do not silently reactivate later. Cosmetic UI and informational HUD options remain available. This safeguard is intended to reduce rule violations; it cannot guarantee that a server will permit every client mod or prevent bans. Always check the server's published rules and use only approved mods.
