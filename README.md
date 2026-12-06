# FX Instant Mace Switch (Fabric, client-side)

- **K** toggles the mod (default OFF); HUD shows `Mace Switch: ON/OFF` top-left.
- When ON, left-clicking a player: finds a Mace in hotbar slots 1-9 -> selects it -> vanilla attack
  runs in the same call (exactly once) -> previous slot restored.
- Mace already held, or none in hotbar -> plain vanilla attack.

## Build
1. Open https://fabricmc.net/develop/ , pick your Minecraft version, and copy the
   `loader_version`, `loom_version`, `fabric_api_version` into `gradle.properties`.
2. Add the Gradle wrapper: `gradle wrapper` (or copy it from the Fabric template).
3. `./gradlew build` -> jar in `build/libs/`.

## If it fails to compile
Names move between 26.x snapshots. Likely spots: `KeyMapping.Category`, `KeyMappingHelper`,
`HudElementRegistry`, `Inventory#getSelectedSlot/setSelectedSlot`, and the `Minecraft#startAttack` target.
