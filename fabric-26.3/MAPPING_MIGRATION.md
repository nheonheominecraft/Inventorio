# Yarn → Mojang mappings migration for the 26.3 port

## Why this step is required

Minecraft 26.1 and later ships unobfuscated Mojang-named classes. Inventorio's
shared code and Fabric layer were written against Yarn names for Minecraft
1.21.1. The CI compile currently reports 1,510 Kotlin mapping errors across 45
files, before the real 26.3 API changes can be addressed.

The recommended tool for this project is **Ravel**, the IntelliJ IDEA plugin.
It supports Java, Kotlin, mixins, and access wideners. Loom's
`migrateMappings` task does not migrate Kotlin source.

References:
- https://docs.fabricmc.net/develop/porting/mappings/index
- https://github.com/badasintended/ravel

## Run Ravel on this branch

1. Make sure your local clone is on `port/26.3-fabric`. Do not run this on
   `main`.
2. Open the repository root (the directory containing the original
   `settings.gradle.kts`) in IntelliJ IDEA and import it as a Gradle project.
   Do not open only `fabric-26.3/`; the legacy 1.21.1 modules are needed to
   resolve the old source names.
3. Install the **Ravel** plugin from the JetBrains Marketplace and restart IDEA.
4. Open a source file from `src/main/kotlin` and choose
   **Refactor → Remap Using Ravel**.
5. Add the mapping chain in this order:
   - Yarn 1.21.1+build.3 Tiny v2: source namespace `named`, destination
     namespace `official`.
   - Mojang 1.21.1 client mappings: source namespace `target`, destination
     namespace `source`.
   Ravel 0.3+ can download both mapping files from the dialog.
6. Select the `1.21.1-common` and `1.21.1-fabric` modules for the remap.
   These cover the shared sources and the Fabric-specific sources used by the
   26.3 port. Do not select the 1.20.6 or NeoForge-only modules.
7. Commit the mapping changes to this branch. Search for `TODO(Ravel)` and
   leave those in place for now; they identify references Ravel could not
   resolve automatically.

## After remapping

The 26.3 build deliberately compiles against the 26.3 game and current Fabric
toolchain. Remapping only changes names; it does **not** make 1.21.1 APIs
compatible with 26.3. After the source mapping pass, CI will expose the actual
API migration errors (inventory, screen handlers, networking, rendering,
recipes, registries, and mixins), which can then be fixed against 26.3.

YARRP is a separate blocker. Inventorio uses it for runtime data-pack resources
including the Deep Pockets enchantment and recipe. The published YARRP v0.2.0
binary targets 1.20.6–1.21.1, so the 26.3 port must use a 26.3-compatible
YARRP source port or an equivalent implementation. Do not add the old binary
as though it were compatible.
