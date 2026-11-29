# Verification

## Checked results — 2026-11-29

GitHub Actions run [46252910742](https://github.com/IamSboby/custom-icon-mcmod/actions/runs/46252910742)
completed successfully for all 11 targets at source commit
`74b99d271abdaab04e38d501a3ae60883b16c367`.
Each build runs the six decoder tests. No in-game smoke test is claimed.

## Automated scope

The build matrix targets Minecraft 1.20.1, 1.20.4, 1.20.6, 1.21.1, 1.21.4,
1.21.5, 1.21.8, 1.21.11, 26.1.2, 26.2 and 26.3.

Each target compiles against its actual Minecraft classes and runs six PNG tests:
RGBA decoding with transparency, rejecting a fake PNG, rejecting a file over 4 MiB,
rejecting dimensions above 1024, recovering from truncated input, and releasing
resources when the consumer throws before decoding another valid image.

`pwsh -File scripts/verify-artifacts.ps1` checks exact Minecraft/version metadata,
required classes and resources, Java bytecode level, six passing tests and SHA-512.
It writes `verification.json`. The publisher rejects missing verification or changed JARs.

## Runtime checks still required

Compilation and decoder tests do not establish in-game behavior. Before marking
these releases stable, test each version on supported operating systems:

1. Start with no icon.png; the vanilla icon and game startup must remain normal.
2. Start with a valid icon.png and confirm the actual OS window icon changes.
3. Open Options > Window icon; also test Mod Menu when installed.
4. Import by path and file drop, reload, restore original, and restart.
5. Try missing, invalid, truncated and oversized images; keep the working icon.
6. Confirm the previous imported icon is recoverable from icon.previous.png.
7. Resize the game and check keyboard focus, escape/back, text and buttons.
8. Verify both native backends: GLFW through 26.2, SDL on 26.3.

The Modrinth publisher deliberately uses the beta channel. Organization creation,
repository transfer and publishing require authenticated access and are separate
from the build checks. No successful build should be described as a successful upload.
