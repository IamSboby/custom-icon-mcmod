# Icon Modifier

Give your Minecraft window its own icon. **Icon Modifier 3.0.0** is a client-side Fabric mod that lets you import a PNG and change the window/taskbar icon from inside the game.

## Change your icon in three steps

1. Install the JAR for your **exact Minecraft version** in your instance's `mods` folder.
2. Open **Options → Window icon**, or the mod's configuration screen through **Mod Menu**.
3. Paste a PNG file path and select **Import PNG**, or drag a PNG onto the screen.

The image is saved as **`icon.png`** in your instance folder and applied immediately. The menu includes English and Spanish translations.

## In-game controls

| Control | What it does |
| --- | --- |
| Import PNG | Validates and imports a PNG from a path or drag-and-drop. |
| Reload icon.png | Applies the image currently saved in your instance. |
| Open instance folder | Opens the folder where your icon is stored. |
| Restore original | Restores Minecraft's original window icon. This choice persists until you import or reload another icon. |

Importing backs up the previous `icon.png` as `icon.previous.png` (one previous image).

## Using an existing image

Place **`icon.png`** in your instance's main folder. The mod also checks `mods/icon.png` as a fallback. Use **Reload icon.png** after changing the file.

**Upgrading from an older release?** Rename `logo.png` to `icon.png`.

Use a PNG no larger than **4 MiB** and **1024 × 1024 pixels**. A square 32 × 32 or 64 × 64 image with transparency is recommended.

## Downloads and requirements

There are **11 separate Fabric builds** for:

**1.20.1 · 1.20.4 · 1.20.6 · 1.21.1 · 1.21.4 · 1.21.5 · 1.21.8 · 1.21.11 · 26.1.2 · 26.2 · 26.3**

Use only the file listed for your exact version; these are not continuous compatibility ranges.

- **Fabric Loader:** 0.18.4+ for Minecraft 1.x; 0.19.5+ for Minecraft 26.x.
- **Fabric API:** not required.
- **Mod Menu:** optional.
- **Client-side only:** install it on the computer running Minecraft.

[Download on Modrinth](https://modrinth.com/mod/icon-modifier/versions)

## Platform support and beta status

The mod changes the operating-system window icon and, where supported by the desktop, its taskbar icon. It does not change Minecraft textures or the launcher's instance artwork.

Windows and Linux/X11 are the intended targets. macOS Dock and Wayland icon behavior are not supported targets. Minecraft 26.3 uses an SDL backend; earlier builds use GLFW.

**3.0.0 is a beta.** All 11 builds passed compilation and PNG tests, and uploaded file hashes were verified. The menu and native icon behavior still need in-game testing on each platform.

[Source code](https://github.com/ReversalMC/custom-icon-mcmod) · [Report an issue](https://github.com/ReversalMC/custom-icon-mcmod/issues)
