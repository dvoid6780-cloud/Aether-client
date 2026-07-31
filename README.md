# Aether Client — Minecraft 1.8.9 Forge mod

A clean, minimalistic utility client: animated ClickGUI, module system with
settings and keybinds, and an in-game HUD (ArrayList, keystrokes, FPS, coords).

## Requirements

- **Java 8 JDK** (ForgeGradle for 1.8.9 does not work on newer JDKs)
- **Gradle 4.10.3** (or the wrapper, see below)

## Setup in VS Code

```bash
cd aether-client

# one-time: generate the wrapper so you don't need Gradle installed globally
gradle wrapper --gradle-version 4.10.3

# generate the decompiled Minecraft workspace (slow the first time, ~5-10 min)
./gradlew setupDecompWorkspace

# build the mod
./gradlew build
```

The finished mod lands in `build/libs/aether-client-1.0.0.jar`.

## Installing

1. Install **Minecraft Forge 1.8.9 (11.15.1.2318)**.
2. Drop `aether-client-1.0.0.jar` into `.minecraft/mods/`.
3. Launch the 1.8.9 Forge profile.

## Running from VS Code

`./gradlew runClient` launches Minecraft with the mod loaded, so you can iterate
without reinstalling the jar each time.

## Default keys

| Key      | Action        |
| -------- | ------------- |
| `RSHIFT` | Open ClickGUI |
| `R`      | KillAura      |
| `LCTRL`  | Sprint        |
| `B`      | Fullbright    |

In the ClickGUI: **left click** toggles a module, **right click** expands its
settings, **drag** moves a slider, **scroll** scrolls the list.

## Project layout

```
src/main/java/dev/aether/client/
├── AetherClient.java          mod entry point, key handling, tick loop
├── module/
│   ├── Module.java            base class for every module
│   ├── ModuleManager.java     registry + dispatch
│   ├── Category.java          Combat / Movement / Render / Player / World / HUD
│   ├── Setting.java           boolean / number / mode settings
│   └── modules/               the modules themselves
├── gui/
│   ├── ClickGui.java          animated GuiScreen
│   └── HudRenderer.java       ArrayList, keystrokes, FPS, coordinates
└── util/RenderUtil.java       drawing + easing helpers
```

## Adding your own module

```java
public class Example extends Module {

    private final Setting speed = Setting.number("Speed", 1.0D, 0.1D, 5.0D);

    public Example() {
        super("Example", "Does something.", Category.PLAYER, Keyboard.KEY_G);
        this.addSettings(this.speed);
    }

    @Override
    public void onTick() {
        // runs every client tick while enabled
    }
}
```

Then register it in `ModuleManager`'s constructor:

```java
this.modules.add(new Example());
```

## Note

Modules like KillAura and NoFall are detectable and will get you banned on
servers that run anticheat. Test on singleplayer or a server you own.
