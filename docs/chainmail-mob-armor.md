# Chainmail mob armor (horse, nautilus, wolf)

Status: phase 1 (textures + items, no recipes yet).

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
  The holes are backed with dark steel instead of being transparent; an open-mesh (transparent) variant is kept in
  `src/gametest/resources` only for comparison screenshots.

## Gotchas
- `/tp ... facing x y z` aims from the feet, not the eyes; the client test computes yaw/pitch itself.
- 26.4: `options.hideGui` is gone; use `gui.hud.toggle()`.
- `ChainmailMobArmorClientGameTest` saves angle screenshots (front, back, sides, 3/4, high) for each mob.
