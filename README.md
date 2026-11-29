# CloudOpt (Fabric, Minecraft 1.21.4)

PvP / DonutSMP optimizer. Join us: https://discord.gg/CloudOpt

## Build
1. Install JDK 21.
2. In this folder run `gradle wrapper --gradle-version 8.12` once (or just open the folder in IntelliJ IDEA, which sets Gradle up for you).
3. `./gradlew build` -> jar appears in `build/libs/cloudopt-1.0.0.jar` (use the one without `-sources`).
4. Drop the jar in your `mods` folder with Fabric Loader + Fabric API for 1.21.4.

## Keys (rebindable under "CloudOpt")
- J: toggle optimizer on/off (off restores your original settings)
- K: cycle profile (PvP, DonutSMP, Balanced, Potato)
- Right Shift: settings menu

## Strictly performance/visual: no combat advantages.
