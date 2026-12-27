# Violet Client

Client-side Fabric HUD starter for Minecraft Java 1.21.11.

## Features
- Purple HUD panel
- FPS counter
- Left/right CPS counter (polls mouse-button transitions)
- W/A/S/D, Space and Shift keystrokes

## Requirements
- Minecraft Java 1.21.11
- Java 21
- Fabric Loader 0.18.1 or newer
- Fabric API 0.141.1+1.21.11

## Build
Run `gradle build` from this folder with Gradle 8.14+ installed. The remapped mod jar should be in `build/libs/`.

This source package has not been compiled or tested in a Minecraft runtime. Build and test it before using it in a live game. Install the resulting JAR (not this ZIP) in `.minecraft/mods` alongside Fabric API.


Build workflow: `.github/workflows/build-violet-client.yml`.
