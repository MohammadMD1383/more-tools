# Cactus spear

A single-use spear: 50 damage and Poison II (5 s) on a melee jab or a throw, then it is gone.

## Behaviour

| Input | Result |
| :--- | :--- |
| Left click | Vanilla spear jab (`PIERCING_WEAPON`, stab animation, spear model). 50 damage, Poison II for 100 ticks, then the spear breaks with the vanilla break sound and particles. |
| Hold right click (>= 10 ticks), release | Trident-style charge and throw. The stack shrinks on release (creative keeps it, like vanilla). The thrown `more-tools:cactus_spear` entity deals 50 damage + Poison II, then shatters. |
| Short right click (< 10 ticks) | Nothing. |

The thrown spear shatters on an entity hit, a block hit, landing, or after 30 s. It never drops an item and cannot be picked up (`pickup = DISALLOWED`, `tryPickup` returns false).

## Implementation

- `CactusSpearItem` extends `Item`, not `TridentItem`. `TridentItem` refuses to throw at durability 1 (`nextDamageWillBreak`), which is why the earlier attempt needed durability 2. The use animation is `TRIDENT`, so the charge arm pose and first-person charge animation are the vanilla trident ones.
- The properties come from vanilla `Item.Properties.spear(...)` with the iron spear's timing numbers and `ToolMaterials.CACTUS` (durability 1, attack bonus 49, so 1 + 49 = 50). Then `KINETIC_WEAPON` (the charge/lunge attack) and `USE_EFFECTS` are removed, and `ENCHANTABLE` is removed so the enchanting table and anvil books do nothing.
- `ThrownCactusSpear` extends `AbstractArrow` (not `ThrownTrident`) and has its own entity type.
- Client: `CactusSpearRenderer` draws the spear's own in-hand item model along the flight direction. It does not use the trident model or texture. It is registered from `MainClient` only, so a dedicated server never loads it.
- Item model: the vanilla spear setup (flat icon in GUI, ground and frames, long `_in_hand` model in hands), plus `cactus_spear_throwing` while charging. That model only flips the third-person transform by 180 degrees on X, because the trident-throw arm pose raises the arm by 180 degrees. Without the flip the spear points backwards (vanilla's `trident_throwing` does the same).
- Textures: the lapis spear textures with only the head recoloured to cactus green.

## Tests

- `./gradlew runGameTest` (also part of `build`): `src/gametest/kotlin/.../CactusSpearGameTests.kt`. It checks components, damage, the anvil, the recipe, that a throw consumes the item, shatters on hit and on a miss, that a short tap does not throw, and the melee jab damage, poison and break.
- `./gradlew runClientGameTest`: `CactusSpearClientGameTest` plays it in a real client and saves screenshots under `build/run/clientGameTest/screenshots`. Headless runs need `SDL_VIDEO_FORCE_EGL=1` under Xvfb.
