# Bypass Period

<p align="center"><img src="logo.png" alt="Bypass Period" width="420"></p>

A lightweight, client-side Fabric mod that adds a **Bypass** button to the screens
servers use to make you read a dialog or download their resource pack.

- No keybind. The button appears automatically on the supported screens and
  disappears with them; every protection has a toggle in Mod Menu (or in
  `config/bypass-period.properties`).
- The resource pack is never downloaded, installed or applied. Bypass answers the
  prompt by reporting the pack as accepted and loaded, so a server that requires
  its pack does not disconnect you for declining.
- **Accept** and **Decline** keep working exactly as they do in vanilla.

## What gets a Bypass button

| Screen | Versions | Bypass does |
| --- | --- | --- |
| Server resource pack prompt | all supported versions | Reports the pack as accepted and loaded, then closes the prompt. Nothing is downloaded |
| Server dialog screen | 1.21.8 and newer | Closes the dialog, the same way Escape closes it |

Buttons are only added to those screens. Unrelated confirmations (quitting, chat
links, dialog warnings, …) are left untouched.

Server dialogs only exist from 1.21.6 on, so the 1.8.9, 1.12.2, 1.21.1, 1.21.4
and 1.21.5 jars handle the resource pack prompt only.

Resource packs had no "required" flag before 1.17, so 1.8.9 and 1.12.2 keep the
plain decline path: on those versions declining a pack cannot get you kicked.
From 1.21.1 on, Bypass never sends `DECLINED` for a pack, which is what servers
use as the reason to disconnect a player.

## Protections

Every protection has its own toggle. The defaults favour not breaking multiplayer,
so the switches that change how a server negotiates with the client start off.

| Toggle | Default | What it does | Versions |
| --- | --- | --- | --- |
| `spoof-vanilla` | on | Answers `minecraft:brand` with a vanilla name and rebuilds the outgoing brand payload, so the server does not see Fabric | all |
| `brand-name` | `vanilla` | The brand string used above | all |
| `channel-spoofing` | off | Drops outgoing custom payloads outside the `minecraft` namespace unless they are whitelisted | all |
| `known-pack-filtering` | off | Answers the configuration handshake with an empty known-pack list, so no built-in pack ids are sent | 1.21.1+ |
| `block-local-urls` | on | Declines server packs hosted on `localhost`, loopback, private, link-local or multicast addresses | all |
| `isolate-pack-cache` | off | Moves `resourcepacks` to `resourcepacks/accounts/<profile id>` | 1.21.1+ |
| `bypass-server-packs` | on | Shows the Bypass button on pack prompts | all |
| `chat-signing` | `vanilla` | `never` suppresses the chat session update, so no message is ever signed | 1.21.1+ |
| `block-telemetry` | on | Gives Mojang's telemetry pipeline a no-op sender | 1.21.1+ |
| `mod-whitelist` | empty | Comma separated channels or `namespace*` prefixes that channel spoofing leaves alone | all |

Four items from the feature list are not in this release, because they cannot be
implemented without either another mod's internals or handling account
credentials: an account manager (session tokens), stripping server shader
overrides, key resolution protection, and the Meteor Client fix.

## Configuring

Install [Mod Menu](https://modrinth.com/mod/modmenu) and use its config button for
the mod. Mod Menu is optional: it is only `suggests`ed in the metadata, so the mod
loads and works without it, and the 1.8.9 and 1.12.2 targets have no Mod Menu
build at all.

Every toggle is also a line in `config/bypass-period.properties`, which is
written on first launch:

```properties
spoof-vanilla=true
brand-name=vanilla
channel-spoofing=false
known-pack-filtering=false
block-local-urls=true
isolate-pack-cache=false
bypass-server-packs=true
chat-signing=vanilla
block-telemetry=true
mod-whitelist=
```

Toggles changed in Mod Menu apply immediately and are written back to the file.
Toggles edited by hand are read when the game starts.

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
- Bypass answers the pack prompt itself: it sends the pack's own id with
  `ACCEPTED` and `SUCCESSFULLY_LOADED` and returns to the screen that was open
  before the prompt (vanilla's answer restores it too). The pack is never
  fetched, so nothing changes visually, and the server sees a normal accepted
  pack instead of a decline.
- **Accept** and **Decline** are untouched: they still run vanilla's own code, so
  accepting downloads and applies the pack as always, and declining still sends
  `DECLINED` (and still gets you kicked on a server that requires it - that is
  vanilla's behaviour, not the button's).
- 1.8.9/1.12.2 keep the plain decline path through the `ConfirmScreen` button id;
  those versions have no required packs, so there is nothing to avoid there.
- A screen keeps one button: re-layouts reposition the existing widget instead of
  adding another.

Shared mixin sources live in `shared-1_21-screen`, `shared-1_21-net`,
`shared-1_21-net-dialog`, `shared-26-screen` and `shared-26-net*`; each module
pulls in the ones that match its screen API.

## Privacy

Completely client-side. The mod itself makes no network requests, collects no
player data and starts no background threads or services; its only I/O is the
config file. With `block-telemetry` on (the default), Minecraft's own telemetry
pipeline is handed a no-op sender as well. The only packets the mod sends are the
vanilla resource pack status packets, which are the same ones Decline sends.

## Status

The protections were added on top of the button: `shared-brand`, the
`*-net-protect` modules, the per-family config screens and the Mod Menu
entrypoints. All eleven targets compile, and every method, constructor, field and
packet class the new mixins touch was resolved against the mapped Minecraft jars
of the matching version instead of being guessed.

`./gradlew build` succeeds for all eleven targets, and the produced jars contain
the mod classes, the mixins and the mixin configuration, with the resource pack
status packet and its `ACCEPTED`/`SUCCESSFULLY_LOADED` constants remapped to the
intermediary names of each version. The mixin targets,
shadowed fields and mixin descriptors were checked against the mapped Minecraft
jars of every supported version, and no jar lists a mixin class it does not
contain. The mod has not been run in a live game from this environment (no
display is available), so button placement and click behaviour in-game are
untested.

## License

MIT, see [LICENSE](LICENSE).
