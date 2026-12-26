# Cesium Hydroxide

All-in-one optimization mod for Minecraft Java Edition (Fabric, client side), written from scratch.

**Status: 0.2.0, experimental. Target: Minecraft 26.2.**

## Features

| Module | Status | Inspired by |
|---|---|---|
| Entity distance culling | 0.1 | Entity Culling |
| Block entity distance culling | 0.1 | Entity Culling, More Culling |
| Particle reduction | 0.1 | - |
| Occlusion culling (hidden behind walls) | 0.2 | Entity Culling, More Culling |
| HUD / text batching | planned | ImmediatelyFast |
| Skip redundant client work | planned | BadOptimizations |
| Game logic | planned | Lithium |
| Memory usage | planned | FerriteCore |
| Chunk loading / generation threading | planned | C2ME |
| Terrain renderer | planned (long term) | Sodium |

No code from those mods is included.

## Build

Needs JDK 25 and Gradle 9.5.1:

    gradle build

The jar is written to `build/libs/`. GitHub Actions also builds it on every push.
For the dev client: `gradle runClient`.

## Config

`config/cesium-hydroxide.properties` (created on first launch, restart after editing).

| Key | Default |
|---|---|
| entityCulling / entityDistance | true / 64 blocks |
| blockEntityCulling / blockEntityDistance | true / 48 blocks |
| occlusionCulling | true |
| particleReduction / particlePercent / particleDistance | true / 50 / 32 blocks |

Both culling modules turn off when the Entity Culling mod is installed.

## Known limits

- Entity types that override `Entity#shouldRender` without calling it are not culled.
- Particle reduction also affects gameplay-relevant particles. Set `particlePercent=100` to keep all nearby ones.

## License

MIT
