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
| Server resource pack prompt | all supported versions | Declines the pack (`DECLINED`), like pressing *No* |
| Server dialog screen | 1.21.8 and newer | Closes the dialog, the same way Escape closes it |

Buttons are only added to those screens. Unrelated confirmations (quitting, chat
links, dialog warnings, …) are left untouched.

Server dialogs only exist from 1.21.6 on, so the 1.8.9, 1.12.2, 1.21.1, 1.21.4
and 1.21.5 jars handle the resource pack prompt only.

## Supported targets

One jar per version; use the one that matches your game.

| Module | Minecraft | Loader | Mappings | Jar |
| --- | --- | --- | --- | --- |
| `v1_8_9` | 1.8.9 | 0.20.1 | Legacy Fabric Yarn | `bypass-period-1.8.9-1.0.0.jar` |
| `v1_12_2` | 1.12.2 | 0.20.1 | Legacy Fabric Yarn | `bypass-period-1.12.2-1.0.0.jar` |
| `v1_21_1` | 1.21.1 | 0.20.1 | Fabric Yarn | `bypass-period-1.21.1-1.0.0.jar` |
| `v1_21_4` | 1.21.4 | 0.20.1 | Fabric Yarn | `bypass-period-1.21.4-1.0.0.jar` |
| `v1_21_5` | 1.21.5 | 0.20.1 | Fabric Yarn | `bypass-period-1.21.5-1.0.0.jar` |
| `v1_21_8` | 1.21.8 | 0.20.1 | Fabric Yarn | `bypass-period-1.21.8-1.0.0.jar` |
| `v1_21_10` | 1.21.10 | 0.20.1 | Fabric Yarn | `bypass-period-1.21.10-1.0.0.jar` |
| `v1_21_11` | 1.21.11 | 0.20.1 | Fabric Yarn | `bypass-period-1.21.11-1.0.0.jar` |
| `v26_1` | 26.1 – 26.1.2 | 0.20.1 | none (unobfuscated) | `bypass-period-26.1-1.0.0.jar` |
| `v26_2` | 26.2 | 0.20.1 | none (unobfuscated) | `bypass-period-26.2-1.0.0.jar` |
| `v26_3` | 26.3 | 0.20.1 | none (unobfuscated) | `bypass-period-26.3-1.0.0.jar` |

Each jar is self-contained: the shared code is compiled into every version
module, so there is no extra dependency to install.

1.21.10 and 1.21.11 need separate jars because 1.21.11 changed how screens are
laid out; 1.21.4 and 1.21.5 are separate for the same reason they are separate
everywhere else. The 26.1 jar is built against 26.1.2 and covers the whole
26.1.x line.

## Building

The build runs on **Java 25** (Loom 1.19.6 requires it) and uses the included
Gradle 9.9.3 wrapper.

```bash
./gradlew build
```

Finished jars end up in `<module>/build/libs`. A single target can be built with:

```bash
./gradlew :v1_21_8:build
```

Drop the jar for your game version into `.minecraft/mods` together with
[Fabric Loader](https://fabricmc.net/use/).

## Releasing

`.github/workflows/release.yml` builds every target and publishes a GitHub release.

```bash
git tag v1.0.0
git push origin v1.0.0
```

Pushing a `v*` tag builds all eleven jars and attaches them to the release with
generated release notes. Running the workflow by hand from the Actions tab builds
and uploads the jars as a workflow artifact without publishing anything.

## How it works

- `common/` holds the version-independent logic: which screen is a pack prompt or
  a dialog, and the attach hook the packet handlers use.
- Vanilla lays a screen out inside the call that opens it, so the button cannot be
  added by a plain `init` hook when the screen is opened from a packet. Instead
  the packet handlers mark the screen that vanilla actually switched to and attach
  the button once it is complete; screen re-layouts (window resize) re-attach it
  from the screen mixin.
- Screens are recognised by object identity, never by class name. At runtime
  Minecraft classes are intermediary or obfuscated, so their names carry no
  meaning, and a screen is only marked when vanilla switched to it for that
  packet - unrelated confirmations never get a button.
- 1.8.9 and 1.12.2 build their resource pack prompt one tick after the packet, so
  there the packet handler announces the prompt and the `setScreen` hook marks
  the ConfirmScreen that follows.
- Declining reuses vanilla logic: on 1.8.9/1.12.2 through the `ConfirmScreen`
  button id, on 1.21.x/26.x through the `ConfirmScreen` callback. Nothing is sent
  to the server that the Decline button would not send.
- A screen keeps one button: re-layouts reposition the existing widget instead of
  adding another.

Shared mixin sources live in `shared-1_21-screen`, `shared-1_21-net`,
`shared-1_21-net-dialog`, `shared-26-screen` and `shared-26-net*`; each module
pulls in the ones that match its screen API.

## Privacy

Completely client-side. No telemetry, analytics or tracking, no network requests
of any kind, no player data collected or transmitted, no background threads or
services. The only I/O is the vanilla resource pack status packet, which is the
same packet Decline sends.

## Status

`./gradlew build` succeeds for all eleven targets, and the produced jars contain
the mod classes, the mixins and the mixin configuration. The mixin targets,
shadowed fields and mixin descriptors were checked against the mapped Minecraft
jars of every supported version, and no jar lists a mixin class it does not
contain. The mod has not been run in a live game from this environment (no
display is available), so button placement and click behaviour in-game are
untested.

## License

MIT, see [LICENSE](LICENSE).
