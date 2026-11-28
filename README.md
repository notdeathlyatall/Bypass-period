# Bypass Period

A lightweight, client-side Fabric mod that adds a **Bypass** button to the screens
servers use to make you read a dialog or download their resource pack.

- No configuration, no menu, no keybind. The button appears automatically on the
  supported screens and disappears with them.
- The resource pack is never downloaded, installed or applied: Bypass presses the
  screen's own *Decline* path, so the server receives a normal `DECLINED` status.
- **Accept** and **Decline** keep working exactly as they do in vanilla.

## What gets a Bypass button

| Screen | Versions | Bypass does |
| --- | --- | --- |
| Server resource pack prompt | 1.8.9, 1.12.2 | Declines the pack (`DECLINED`), like pressing *No* |
| Server resource pack prompt | 1.21.11, 26.3 | Declines the pack, like pressing *No* / *Disconnect* |
| Server dialog screen | 1.21.11, 26.3 | Closes the dialog, the same way Escape closes it |

Buttons are only added to those screens. Unrelated confirmations (quitting, chat
links, dialog warnings, …) are left untouched.

Server dialogs only exist in 1.21.9 and newer, so on 1.8.9 and 1.12.2 the mod only
handles the resource pack prompt.

## Supported targets

| Module | Minecraft | Loader | Mappings | Jar |
| --- | --- | --- | --- | --- |
| `v1_8_9` | 1.8.9 | Fabric 0.20.1 | Legacy Fabric Yarn | `bypass-period-1.8.9-1.0.0.jar` |
| `v1_12_2` | 1.12.2 | Fabric 0.20.1 | Legacy Fabric Yarn | `bypass-period-1.12.2-1.0.0.jar` |
| `v1_21_11` | 1.21.11 | Fabric 0.20.1 | Fabric Yarn | `bypass-period-1.21.11-1.0.0.jar` |
| `v26_3` | 26.3 | Fabric 0.20.1 | none (unobfuscated) | `bypass-period-26.3-1.0.0.jar` |

Each jar is self-contained: the shared code in `common/` is compiled into every
version module, so there is no extra dependency to install.

## Building

The build runs on **Java 25** (Loom 1.19.6 requires it) and uses the included
Gradle 9.9.3 wrapper.

```bash
./gradlew build
```

Finished jars end up in `v1_8_9/build/libs`, `v1_12_2/build/libs`,
`v1_21_11/build/libs` and `v26_3/build/libs`. A single target can be built with:

```bash
./gradlew :v1_21_11:build
```

Drop the jar for your game version into `.minecraft/mods` together with
[Fabric Loader](https://fabricmc.net/use/).

## How it works

- `common/` decides which screen classes are supported. Screens are matched by
  class name so the same code compiles for every Minecraft version.
- One `Screen` mixin per version appends the button after the screen is laid out,
  positioned under the screen's own controls, and skips screens that already have
  it so refreshes and re-layouts cannot duplicate it.
- On 1.21.11 and 26.3 the pack prompt screens are recognised directly
  (`ConfirmServerResourcePackScreen`, `PackConfirmScreen`). On 1.8.9 and 1.12.2
  vanilla opens a plain `ConfirmScreen`, so the pack packet handler announces the
  prompt and the `setScreen` hook marks that one screen.
- Declining reuses vanilla logic: on 1.8.9/1.12.2 through the `ConfirmScreen`
  button id, on 1.21.11/26.3 through the `ConfirmScreen` callback. Nothing is sent
  to the server that the Decline button would not send.

## Privacy

Completely client-side. No telemetry, analytics or tracking, no network requests
of any kind, no player data collected or transmitted, no background threads or
services. The only I/O is the vanilla resource pack status packet, which is the
same packet Decline sends.

## Status

`./gradlew build` succeeds for all four targets and the produced jars contain the
mod classes, the mixins and the mixin configuration. The mixin targets were
verified against the mapped Minecraft jars for each version. The mod has not been
run in a live game from this environment (no display is available), so button
placement and click behaviour in-game are untested.

## License

MIT, see [LICENSE](LICENSE).
