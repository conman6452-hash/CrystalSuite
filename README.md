# CrystalSuite — Fabric 1.21.11

A client-side Minecraft Java mod with a compact, dark, two-column PvP ClickGUI inspired by the supplied screenshot. The default GUI key is **Right Shift**.

## Included modules

- **AutoCrystal** — attacks nearby end crystals and attempts to place a crystal when the crosshair is over obsidian or bedrock and an end crystal is in the hotbar.
- **AutoTotem** — swaps a totem from the hotbar into the offhand when health plus absorption reaches the configured threshold.
- **TriggerBot** — attacks a living entity under the crosshair when the vanilla attack cooldown is ready.
- **FastPlace** — repeats block-use attempts while right-click is held. Server-side placement limits still apply.
- **AutoSprint** — sprints while forward is held.
- **Fullbright** and **AntiHunger** — GUI placeholders for future implementation; currently toggling them does not change game behavior.

The GUI has category navigation, module cards, enabled-state switches, a search box, and simple per-module settings for AutoTotem, AutoCrystal, and FastPlace. The GUI is intentionally modeled on the reference's layout and color palette, not a pixel-for-pixel copy of LiquidBounce branding/assets.

## Requirements

- Minecraft Java **1.21.11**
- Fabric Loader **0.18.1 or newer**
- Fabric API **0.141.1+1.21.11**
- Java **21**

## Build

Open this folder as a Gradle project in IntelliJ IDEA (or another Gradle-capable IDE), allow Gradle to sync, then run the `build` task. The output jar will be in `build/libs/`.

The project uses Fabric Loom 1.14.1 and Yarn mappings `1.21.11+build.6`. If your Gradle installation is older than the Loom plugin supports, update the Gradle wrapper/tooling in the IDE.

## Install

1. Install Fabric Loader for Minecraft 1.21.11.
2. Install the matching Fabric API jar.
3. Copy `crystalsuite-1.0.0.jar` from `build/libs/` into your `.minecraft/mods` folder.
4. Launch the Fabric 1.21.11 profile.
5. Press **Right Shift** to open the GUI.
6. To change the key, open **Options → Controls → Key Binds** and find **CrystalSuite: Click GUI**.

## Notes

- Combat automation is client-side and depends on server behavior, latency, inventory contents, and server rules. Some multiplayer servers prohibit automation or may reject actions; use only where permitted.
- AutoTotem currently searches the hotbar only.
- FastPlace does not bypass vanilla or server-side action-rate limits.
- This source project has not been compiled in this environment because a Gradle installation is not available here. Build it with Gradle/IntelliJ and check any mapping/API errors against your installed 1.21.11 toolchain.
