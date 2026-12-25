# Keybind Presets

A client-side Fabric mod for Minecraft. Save your keybinds as presets and switch between them with a click.

## Download

Get the file for your version from the [releases page](../../releases) and put it in your `mods` folder. You also need [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api).

| Minecraft | File ends with | Fabric Loader |
|---|---|---|
| 1.21.4 | `+mc1.21.4.jar` | 0.19.3 or newer |
| 1.21.11 | `+mc1.21.11.jar` | 0.19.3 or newer |
| 26.1.2 | `+mc26.1.2.jar` | 0.19.3 or newer |
| 26.2 | `+mc26.2.jar` | 0.19.3 or newer |
| 26.3 | `+mc26.3.jar` | 0.19.3 or newer |
| 26.4 and 26.4.1 | `+mc26.4.jar` | 0.20.0 or newer |

## Using it

Go to Options > Controls > Key Binds. The bar at the top has:

- **Preset**: click it and pick a preset to switch to it.
- **+ Save current**: saves the keys you're using now under a name.
- **Edit**: rename, overwrite or delete presets.

While playing, press `K` to open the preset list. You can rebind it like any other key.

If you have [Mod Menu](https://modrinth.com/mod/modmenu), the config button on Keybind Presets opens the same screen. Mod Menu is optional.

Good to know:

- The first time you run the mod, it saves your keys as "Original".
- If you change a key after switching, the preset shows "(changed)". Use Edit > Overwrite to keep the change, because switching away drops it.
- The `K` hotkey is never part of a preset.
- If a preset has no key saved for a mod, that mod's keys stay as they are.
- Presets are stored in `config/keybindpresets.json`. Copy that file to another profile to use them there, even on a different Minecraft version.

## Building

Gradle has to run on Java 25, so point `JAVA_HOME` at a JDK 25 first.

- `gradlew build` makes a jar for every version, in `versions/<version>/build/libs`.
- `gradlew test` checks the preset logic.
- `gradlew :26.4:clientGameTest` plays through the mod in the real game with the finished jar. Swap in any other version. It runs with Mod Menu installed; add `-PwithoutModMenu` to leave it out.

Almost all of the code is in `src` and shared by every version. The few parts of the game that differ between versions are behind the small classes in `adapters`, and `versions/<version>/gradle.properties` says which adapters a version uses.
