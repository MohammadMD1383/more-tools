# Chainmail mob armor (horse, nautilus, wolf)

Status: complete (textures, items and recipes), released in 1.5.0.

## Wiring
- Material: `MyArmorMaterials.CHAINMAIL` (vanilla chainmail stats, repaired with `#repairs_chain_armor`), asset `more-tools:chainmail`.
- Items: `chainmail_horse_armor`, `chainmail_nautilus_armor`, `chainmail_wolf_armor` via `Properties.horseArmor/nautilusArmor/wolfArmor`.
- Equipment asset `assets/more-tools/equipment/chainmail.json` has only `horse_body`, `nautilus_body`, `wolf_body` layers
  (textures in `textures/entity/equipment/<layer>/chainmail.png`).

## Rendering facts (MC 26.4)
- Body armor goes through `EquipmentLayerRenderer` with `RenderTypes.armorCutoutNoCull`: alpha 0 pixels are see-through
  (the mob shows through), there is no partial alpha, and inner faces render too (no culling).
- Horse armor model = `AbstractEquineModel` inflated by 0.1 (64x64 texture). Wolf armor = `AdultWolfModel` body/legs inflated (64x32).
  Nautilus armor = `NautilusArmorModel` (two stacked shell boxes, 128x128).
- Chainmail textures are generated from the vanilla iron templates: metal areas become the vanilla chainmail 1px checker
  using GLOBAL texture parity (local face parity breaks at seams), straps/leather keep their pixels, cube edges get a light rim.
  Since Mohammad's feedback the holes between the links are real alpha=0 pixels, exactly like vanilla
  `humanoid/chainmail.png` (checker of ~148/164 gray link pixels with transparent holes). The earlier dark-steel-backed
  variant is kept in `src/gametest/resources` (chainmail_open_mesh_preview, name kept) only for comparison screenshots;
  it is not part of the mod jar.
  Item icons stay opaque inside the outline, like vanilla chainmail item icons.

## Gotchas
- `/tp ... facing x y z` aims from the feet, not the eyes; the client test computes yaw/pitch itself.
- 26.4: `options.hideGui` is gone; use `gui.hud.toggle()`.
- `ChainmailMobArmorClientGameTest` saves angle screenshots (front, back, sides, 3/4, high) for each mob.

## Recipes
- `CraftingRecipeProvider`: `allCraftingRecipe(Items.IRON_CHAIN, ..., helmet/chestplate/leggings/boots = Items.CHAINMAIL_*,
  horse/nautilus/wolf = MyItems.CHAINMAIL_*_ARMOR)`. Ingredient is `minecraft:iron_chain`.
- Datagen writes all seven under the mod namespace: `data/more-tools/recipe/chainmail_*.json` (+ matching
  `advancement/recipes/combat/chainmail_*.json`), even though the four player pieces are vanilla items. Vanilla has no
  chainmail crafting recipe, so there is no collision.
- `ChainmailGameTests` (server): each of the 7 iron-chain patterns resolves to `more-tools:chainmail_*` and assembles the
  expected item; the same pattern with iron ingots does not match it; the 3 mob armors give 4 body armor, BODY slot,
  asset `more-tools:chainmail`. Like vanilla, only wolf armor is damageable (240) and repairable (iron ingot).
