# Icon Modifier

Change Minecraft's window and taskbar icon from inside the game.

## In-game controls

Open **Options → Window icon**. If you use Mod Menu, its configuration button opens the same screen.

- **Import PNG:** paste a file path or drop a PNG onto the screen. It is saved as `icon.png` in your instance folder.
- **Reload icon.png:** apply an image you placed in the instance folder yourself.
- **Open instance folder:** quickly find where to place your image.
- **Restore original:** restore Minecraft's original window icon. This choice persists until you import or reload an icon.

The previous imported icon is backed up as `icon.previous.png`.

## Installation

Install Fabric Loader and the file matching your exact Minecraft version. Fabric API is not required. Mod Menu is optional.

Place `icon.png` in your instance's main folder, or in `mods/` as a fallback. The filename is **icon.png**, replacing the old `logo.png` convention.

Use a PNG up to 4 MiB and 1024 × 1024 pixels; 32 × 32 or 64 × 64 with transparency is recommended.

## Platform support

This changes the operating-system window icon, not the launcher's instance artwork. Intended for Windows and Linux/X11. macOS Dock and Wayland window icons are not supported by GLFW's window-icon API.

Version 3.0.0 is a beta. Download only the artifact listed for your exact Minecraft version.
