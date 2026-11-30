# Verification — 3.0.1 beta

All eleven targets passed the GitHub build matrix, with six PNG tests and two bundled-translation tests per target.
CI: https://github.com/ReversalMC/custom-icon-mcmod/actions/runs/46523856241

## Observed in Minecraft 26.3 on Windows

- Options button and menu display readable English labels without Fabric API.
- Standard blurred Minecraft menu background appears.
- Choose image opens the native Windows PNG dialog.
- Cancel leaves the image and status unchanged.
- Selecting a valid PNG imports it and reports success.
- Restore displays Minecraft's original window icon; Reload reapplies the custom icon.

Spanish fallback text is covered by automated tests; it has not yet been visually inspected. Open folder was corrected after a confirmed HeadlessException; its new behavior has not been visually checked. Drag-and-drop and every other Minecraft/OS combination require further runtime testing.

Build success and unit tests do not establish full runtime compatibility. Releases remain beta. Verification JSON records archive hashes, exact version metadata and bytecode targets separately from runtime checks.
