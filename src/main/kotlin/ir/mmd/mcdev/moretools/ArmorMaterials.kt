package ir.mmd.mcdev.moretools

import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.ItemTags as VanillaItemTags
import net.minecraft.world.item.equipment.ArmorMaterial
import net.minecraft.world.item.equipment.ArmorMaterials.makeDefense

object ArmorMaterials {
	//@formatter:off
	@JvmStatic val LAPIS    = ArmorMaterial( 9, makeDefense(1, 3, 4, 2,  5),  1, SoundEvents.ARMOR_EQUIP_GOLD,      0f, 0.00f, ItemTags.LAPIS_TOOL_MATERIALS,    EquipmentAssets.LAPIS)
	@JvmStatic val AMETHYST = ArmorMaterial(19, makeDefense(2, 5, 6, 2,  5), 28, SoundEvents.ARMOR_EQUIP_DIAMOND,   0f, 0.00f, ItemTags.AMETHYST_TOOL_MATERIALS, EquipmentAssets.AMETHYST)
	@JvmStatic val EMERALD  = ArmorMaterial(21, makeDefense(3, 6, 8, 3, 11),  3, SoundEvents.ARMOR_EQUIP_DIAMOND,   0f, 0.00f, ItemTags.EMERALD_TOOL_MATERIALS,  EquipmentAssets.EMERALD)
	@JvmStatic val OBSIDIAN = ArmorMaterial(25, makeDefense(3, 6, 8, 3, 11),  1, SoundEvents.ARMOR_EQUIP_NETHERITE, 1f, 0.15f, ItemTags.OBSIDIAN_TOOL_MATERIALS, EquipmentAssets.OBSIDIAN)
	@JvmStatic val QUARTZ   = ArmorMaterial(29, makeDefense(1, 3, 5, 2,  7), 10, SoundEvents.ARMOR_EQUIP_DIAMOND,   0f, 0.00f, ItemTags.QUARTZ_TOOL_MATERIALS,   EquipmentAssets.QUARTZ)
	@JvmStatic val GLASS    = ArmorMaterial( 1, makeDefense(0, 0, 0, 0,  0),  1, SoundEvents.ARMOR_EQUIP_LEATHER,   0f, 0.00f, ItemTags.GLASS_TOOL_MATERIALS,    EquipmentAssets.GLASS)
	//@formatter:on
	
	/** Vanilla chainmail's stats, but with this mod's own equipment asset: vanilla's "minecraft:chainmail"
	 * asset only has humanoid layers, so horse/nautilus/wolf armor needs body layers of its own. */
	@JvmStatic val CHAINMAIL = ArmorMaterial(15, makeDefense(1, 4, 5, 2, 4), 12, SoundEvents.ARMOR_EQUIP_CHAIN, 0f, 0.00f, VanillaItemTags.REPAIRS_CHAIN_ARMOR, EquipmentAssets.CHAINMAIL)
}
