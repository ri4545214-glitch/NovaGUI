# NovaGUI

A client-side Fabric Click GUI starter mod for Minecraft Java 1.21.11.

## Features
- Right Shift opens the GUI.
- Draggable dark interface with Modules, Appearance, Settings and Config tabs.
- Circular HSB color wheel and six accent presets.
- Animated opening transition with adjustable speed.
- JSON configuration stored at `.minecraft/config/novagui.json`.

## Current limitations
HUD, Sprint and Fullbright switches are UI/config foundations only; gameplay behavior is not implemented yet. Background blur is a stored preference and does not apply a shader. This GUI targets desktop Java Edition input; MJ Launcher must expose a keyboard for Right Shift.

## Build
Requires JDK 21 and internet access for the first Gradle dependency download.

```bash
gradle build
```

The remapped JAR should be in `build/libs/novagui-1.0.0.jar`.

## Install in MJ Launcher
1. Create/select a Minecraft Java 1.21.11 profile with Fabric Loader.
2. Install Fabric API for 1.21.11.
3. Put the built JAR in that profile's `mods` folder.
4. Launch and press **Right Shift** in-game.

## License
MIT
