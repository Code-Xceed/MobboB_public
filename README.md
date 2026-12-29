# MobboB

Client-side Fabric mod for Minecraft that synchronizes players, villagers, animals, and mobs to a shared dance and music loop.

## Requirements

- Minecraft Java Edition: `26.1`, `26.1.1`, `26.1.2`, `26.2`, `26.3`, `26.4`, `26.4.1`
- Fabric Loader `0.20.1+`
- Java `25`

No Fabric API or server installation is required.

## Usage

- Press **K** in-game to open the settings overlay (`config/mobbob.properties`).
- Adjust animation intensity, music volume, music radius, and active entity groups.

## Build

```bash
./gradlew -Pmc_ver=26.4.1 :fabric:build
```

Built JARs are written to `fabric/build/libs/`.

## License

Licensed under the [MIT License](LICENSE).
