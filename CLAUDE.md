# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview
- **Type**: Fabric Minecraft Mod (Kotlin, JVM)
- **Minecraft Version**: 26.4 (Java 25)
- **Build System**: Gradle (kts)

## Codebase Architecture
* Minecraft's **compiled** jars are in `~/.gradle/caches/fabric-loom/26.4/`. There is no readable sources jar: `./gradlew genSources` fills Loom's content-addressed cache, which is not greppable. Use the **jdx** and **Vineflower** recipes in `docs/minecraft-internals.md`.
- **Registration**: All items are registered in `src/main/kotlin/ir/mmd/mcdev/moretools/Items.kt`. Use `ItemIds.kt` for managing ResourceKeys.
- **Materials**: Custom tool and armor material properties are defined in `ToolMaterials.kt` and `ArmorMaterials.kt`.
- **Lapis enchantments**: Four data-driven enchantments (`data/more-tools/enchantment/lapis_*.json`) whose custom effects live in `effects/`: `LapisConfig.kt` (all probabilities + magnitude bounds — the only balancing file), `LapisValueEffect.kt` / `LapisEntityEffect.kt` (vanilla-dispatched effect types), `LapisLoot.kt` (Fabric `MODIFY_DROPS` handler for the two drop bonuses). All Lapis items ship pre-enchanted via `Items.lapisMagic()` (delayed component, see `docs/minecraft-internals.md`).
- **Glass armor**: Four armor pieces (durability 1, zero defense) granting a set-bonus **vanilla Invisibility** (`effects/GlassInvisibility.kt` helpers + `effects/GlassArmorInvisibility.kt` event-driven reconcile + one `@ModifyExpressionValue` on `getVisibilityPercent` in `LivingEntityMixin` that neutralizes armor cover — the reason mobs can't see the wearer). See `docs/glass-armor.md` before touching any of it.
- **Data Generation**: The mod uses Fabric Data Generation. Generated files (JSON, recipes, lang) are located in `src/main/generated/`. When adding new items, ensure the data generation tasks are run.

## Useful Documentation
Read these only when the task calls for them.

- `README.md`: Player-facing overview (gameplay numbers, pros/cons). Keep code internals out of it —
  technical facts belong in `docs/`, not the README.
- `docs/new-item-guide.md`: Mandatory reading when adding new items to the mod.
- `docs/minecraft-vanilla-materials.md`: Vanilla stat tables — material-level stats, per-item `damage`/`attackSpeed`, the attack-damage formula, and the nine `spear()` parameters. §6 holds the same tables for this mod's materials/items. Read when balancing a new material.
- `docs/minecraft-internals.md`: Non-obvious API constraints and gotchas (enchantability cannot be 0, removing a data component, tags are additive-only, inspecting vanilla bytecode, verifying datagen output) plus how each special ability is wired (emerald XP, obsidian fire/slow, quartz mining rules). Read when something behaves unexpectedly or you need to check a vanilla implementation detail.
- `docs/glass-armor.md`: The Glass Armor set-bonus mechanic — equipment-change/mob-effect event semantics, the invisibility hook, texture/equipment-asset notes, and 26.3's new `MOB_VISIBILITY` alternative to the mixin. Read when changing Glass Armor behavior or touching effect-based set bonuses.
- `docs/checklist.md`: Broad per-item test matrix.
- `docs/vanilla-enchantment-system-26.2.md`: Complete vanilla enchantment inventory (all 43 enchantments, 31 effect components, execution traces, Lapis-feasibility analysis) from the 26.2 jars. Read when designing any enchantment-related feature.
- `docs/lapis-effect-building-blocks.md`: Per-item vanilla-enchantment applicability + concrete per-level effect ranges, used as reference bounds for the Lapis enchantments. Read when picking Lapis effects/numbers or rebalancing `LapisConfig`.
- `docs/lapis-enchantments.md`: The implemented Lapis enchantments — component wiring, per-effect chances/bounds and their vanilla references, and how the pre-shipped magic works. Read when changing Lapis magic behavior or balancing.

## Development Tasks
- **Build**: `./gradlew build`. Datagen: `./gradlew runDatagen` — always re-run after touching items or providers, and verify the output counts (see `docs/minecraft-internals.md`); datagen does not warn about a provider you forgot.
- **Run the two as separate invocations.** `./gradlew build runDatagen` fails configuration validation: `:sourcesJar` consumes `src/main/generated` (runDatagen's output) without declaring a dependency on it. Do `./gradlew runDatagen` first, then `./gradlew build`.
- **Minecraft's internal code**: read the recipes in `docs/minecraft-internals.md` (§ Inspecting vanilla code) — `jdx` against the loom jars, or decompile with Vineflower when you need to grep a whole class.
- **Toolchain layout deviates from the Fabric example**: the Loom version is pinned in `build.gradle.kts`, not `gradle.properties`. There is deliberately no `mappings` dependency — 26.x is unobfuscated, so sources are Mojang-named (`Identifier`, not `ResourceLocation`; `ItemEnchantments`, not Yarn names). Don't reintroduce a `mappings` line or a `yarn_mappings` property.
- **Sandboxed shells**: Gradle needs to write to `~/.gradle`; in a sandboxed shell it fails with `Read-only file system` on a `.lck` file. Re-run the gradle command with the sandbox disabled.

## Documenting your experience
Whatever task you do here, record what you had to *discover* — in `CLAUDE.md` or under `docs/` — so the next agent doesn't have to rediscover it.

Keep this sustainable rather than ever-growing:

1. **Short and precise.** Facts and constraints, not narrative.
2. **No duplication.** If the code or an existing doc already states it, link to that instead of restating it. Correct what is wrong rather than appending next to it.
3. **Split by topic, loaded on demand.** Put it in the file whose subject it matches (or a new one), then reference it from `CLAUDE.md` with a note about *when* to read it. `CLAUDE.md` is the always-loaded root, so it stays an index — details live in `docs/`.
