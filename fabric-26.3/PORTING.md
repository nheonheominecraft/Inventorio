# Inventorio 26.3 Fabric port

This is an isolated Fabric-only Gradle build. The original multi-version build is
left intact on this branch so the legacy project configuration remains available
for reference.

## Target toolchain

- Minecraft 26.3
- Java 25
- Gradle 9.8.2
- Fabric Loom 1.19-SNAPSHOT
- Fabric Loader 0.20.1
- Fabric API 0.169.4+26.3
- Fabric Language Kotlin 1.14.3+kotlin.2.5.0
- Cloth Config 26.3.172
- Mod Menu 21.0.3

## Migration status

The build points at the original common sources and the latest Fabric source set
(1.21.1) as migration input. Those sources still use Yarn names and old Minecraft
APIs, so this is not a working 26.3 build yet. The compile errors are expected
until the sources and mixins are migrated to Mojang mappings and the 26.3 APIs.

## Known blocker: YARRP

Inventorio uses RubixDev/YARRP for runtime data-pack registration, including the
Deep Pockets enchantment and recipe. The public YARRP v0.2.0 release targets
Minecraft 1.20.6–1.21.1 only. It needs a compatible 26.3 implementation or a
replacement before Inventorio's runtime resources can work.

## Porting rules

- Keep this build isolated from the historical multi-version build.
- Preserve the existing gameplay behaviour and configuration defaults.
- Migrate mixins one at a time and verify each target method and injection point.
- Do not mark the port complete until both client and dedicated-server launches
  and the inventory/networking flows have been tested.
