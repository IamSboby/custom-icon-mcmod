# Icon Modifier 3.0.1

- Fix untranslated menu keys when running without Fabric API.
- Restore Minecraft's normal menu background, with version-specific rendering adapters.
- Add a native PNG file picker; cancellation leaves the icon unchanged.
- Improve English/Spanish labels and arrange the main selection button above optional path controls.
- Fix Open folder on Minecraft 26.x, where AWT is headless.
- Preserve validation, backup, drag-and-drop, immediate application and restoration.

This update is in beta testing. Compilation does not prove runtime compatibility on every platform.

# Icon Modifier 3.0.0

- In-game configuration from Options > Window icon, also available in Mod Menu.
- Import a PNG by pasting its file path or dropping it on the configuration screen.
- Use `icon.png` in the instance directory, with `mods/icon.png` as fallback.
- Reload immediately, open the instance directory, or restore Minecraft's original icon.
- Preserve the previous imported icon as `icon.previous.png`.
- Reject oversized and invalid PNGs; release native buffers on every error path.
- Separate Fabric artifacts and exact Minecraft requirements for each build target.
- English and Spanish interface. Fabric API is no longer required.

These builds are beta until runtime smoke tests have been completed on each supported OS/version.
