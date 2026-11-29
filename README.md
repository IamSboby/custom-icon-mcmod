# Icon Modifier

A client-side Fabric mod to change the Minecraft window/taskbar icon while playing.

## Use

Install the JAR matching your exact Minecraft version. Use Fabric Loader 0.18.4+ for 1.x, or 0.19.5+ for 26.x.
Open **Options > Window icon**, or the configuration button in optional **Mod Menu**.
Paste a PNG's path and choose **Import PNG**, or drag the file onto this screen.
The mod validates and copies it to your instance as `icon.png` and applies it immediately.
The previous image is backed up as `icon.previous.png` (one previous import).

You can also place `icon.png` directly in the instance directory (or `mods/` as fallback)
and press **Reload icon.png**. **Restore original** restores the vanilla window icon
and persists that choice until the next import/reload. Existing `logo.png` users
must rename their image to `icon.png`.

PNG limit: 4 MiB and 1024 × 1024 pixels. Recommended: square 32 or 64 pixels, RGBA.
Windows and X11 window icons are the intended targets. GLFW does not support
changing the macOS Dock icon or Wayland window icon this way. This does not change
the launcher's instance artwork. Invalid images leave the current icon intact.

## Build and compatibility

Use JDK 21 for Minecraft 1.x, or JDK 25 for Minecraft 26.x, and the included Gradle wrapper:

```
./gradlew build -Pmc=1.21.1
```

Targets: 1.20.1, 1.20.4, 1.20.6, 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.11, 26.1.2, 26.2 and 26.3. Pinned dependencies are in `versions.json`. Minecraft 26.x uses unobfuscated Mojang APIs; 26.3 has a separate SDL window-icon backend.
Every artifact declares its exact Minecraft version; no untested version ranges.
Minecraft 1.20.1 and 1.20.4 artifacts target Java 17; the 1.21.x builds target Java 21, and 26.x builds target Java 25.
Output: `build/<minecraft>/libs/icon-modifier-3.0.0+mc<minecraft>.jar`.
Compilation does not replace an in-game smoke test. See `VERIFICATION.md`.

## Modrinth API publishing

Build and inspect every target first. Set `MODRINTH_TOKEN` privately in the process
environment with create-version permission, then run:

```
pwsh -File scripts/verify-artifacts.ps1
node scripts/publish-modrinth.mjs
node scripts/publish-modrinth.mjs --publish
```

The first command preflights without publishing. The second uploads beta releases
via Modrinth's API, checks duplicate version hashes and verifies each uploaded SHA-512.
It never prints the token. Do not commit credentials.

## Project

- [Modrinth](https://modrinth.com/mod/icon-modifier)
- [Source](https://github.com/IamSboby/custom-icon-mcmod)
- License: MIT; original authors retained in `fabric.mod.json` and `LICENSE`.

The requested move to the free ReversalMC GitHub organization (display name Reversal) is pending account setup.
