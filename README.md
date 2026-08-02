# Skillbound Farming

Planting, crop harvesting, bone-meal interactions, and placement-aware progression.

This repository is one independently buildable component of the **Skillbound** modular RPG suite for Minecraft 1.20.1 on Fabric.

## Highlights

- Server-authoritative gameplay logic
- Java 17 and Fabric API
- Stable skillbound content namespace for save compatibility
- Explicit dependency boundary through Skillbound Core
- Independently verified Gradle release

## Requirements

- Minecraft 1.20.1
- Fabric Loader 0.16.10 or newer
- Fabric API
- Java 17
- Skillbound Core 0.6.0 at runtime

## Build

`powershell
.\gradlew.bat build --no-daemon
`

The release jar is generated in uild/libs/.

## Portfolio context

Skillbound began as an integrated RPG overhaul and was re-architected into focused repositories so each system has a clear entrypoint, dependency boundary, and release artifact. The full suite includes progression, combat, equipment, prayer, professions, world generation, pets, tasks, trapping, sailing, and interface systems.

## License

MIT License. See [LICENSE](LICENSE).