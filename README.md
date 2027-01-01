# OG CLIENT (Minecraft 26.4, Fabric)

**Status: source only, not yet compiled or tested in game.**

## Build
With JDK 25: `./gradlew build` (Windows: `gradlew.bat build`).
Or push this folder to GitHub: the included workflow builds it; download "Artifacts" from the Actions tab.
The jar is in `build/libs/` (use the one without `-sources`).

## Install
1. Install Fabric Loader for Minecraft 26.4.
2. Put the OG CLIENT jar and Fabric API (0.169.4+26.4) in `.minecraft/mods`.

## Use
R opens the panel (change it with the Settings button). Left click toggles, right click sets a module key,
typing searches, category headers drag. Configs are in `.minecraft/config/og-client/`.

## Private-world modules
Fullbright, Auto Clicker, Hitboxes, Player ESP, Item ESP and Tracers run only in a single-player world
that is not opened to LAN.

## Compatibility
26.4 only.

## Not built yet
Aim assist, combo counter, freelook, speed trainer, custom name tags, crosshair, player highlights,
minimap, custom main menu, loading screen, animated logo, resizable windows, per-module settings,
custom colour picker.
