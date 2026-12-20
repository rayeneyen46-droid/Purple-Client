# Purple Client — Minecraft Java 1.21.11 (Fabric)

Lightweight client-side HUD: left/right CPS, current FPS, and WASD/Space indicators.

## Build
Requires Java 21 and Gradle. Run `gradle build`; output is in `build/libs/`.

The GitHub Actions workflow builds on pushes to `main` and can also be started manually from the Actions tab. Download the `Purple-Client-JAR` artifact from a successful workflow run.

FPS is measured, not forced to 126; actual performance depends on the computer and game settings.
