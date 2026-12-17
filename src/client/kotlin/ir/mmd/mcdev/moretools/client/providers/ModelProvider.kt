package ir.mmd.mcdev.moretools.client.providers

import ir.mmd.mcdev.moretools.Items
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.minecraft.client.data.models.BlockModelGenerators
import net.minecraft.client.data.models.ItemModelGenerators
import net.minecraft.client.data.models.model.ItemModelUtils
import net.minecraft.client.data.models.model.ModelLocationUtils
import net.minecraft.client.data.models.model.ModelTemplates
import net.minecraft.client.data.models.model.TextureMapping
import net.minecraft.client.renderer.item.ClientItem
import net.minecraft.client.renderer.item.properties.select.DisplayContext
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemDisplayContext

class ModelProvider(output: FabricPackOutput) : FabricModelProvider(output) {
	override fun generateBlockStateModels(blockModelGenerators: BlockModelGenerators) {
	}
	
	override fun generateItemModels(itemModelGenerators: ItemModelGenerators) {
		itemModelGenerators.generateSpear(Items.LAPIS_SPEAR)
		itemModelGenerators.generateSpear(Items.AMETHYST_SPEAR)
		itemModelGenerators.generateSpear(Items.EMERALD_SPEAR)
		itemModelGenerators.generateSpear(Items.OBSIDIAN_SPEAR)
		itemModelGenerators.generateSpear(Items.QUARTZ_SPEAR)
		itemModelGenerators.generateThrowableSpear(Items.CACTUS_SPEAR)

		//@formatter:off
		itemModelGenerators.generateFlatItem(Items.LAPIS_SWORD,             ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.LAPIS_PICKAXE,           ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.LAPIS_AXE,               ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.LAPIS_SHOVEL,            ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.LAPIS_HOE,               ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.LAPIS_HELMET,            ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.LAPIS_CHESTPLATE,        ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.LAPIS_LEGGINGS,          ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.LAPIS_BOOTS,             ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.LAPIS_HORSE_ARMOR,       ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.LAPIS_NAUTILUS_ARMOR,    ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.LAPIS_WOLF_ARMOR,        ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.AMETHYST_SWORD,          ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.AMETHYST_PICKAXE,        ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.AMETHYST_AXE,            ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.AMETHYST_SHOVEL,         ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.AMETHYST_HOE,            ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.AMETHYST_HELMET,         ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.AMETHYST_CHESTPLATE,     ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.AMETHYST_LEGGINGS,       ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.AMETHYST_BOOTS,          ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.AMETHYST_HORSE_ARMOR,    ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.AMETHYST_NAUTILUS_ARMOR, ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.AMETHYST_WOLF_ARMOR,     ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.EMERALD_SWORD,           ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.EMERALD_PICKAXE,         ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.EMERALD_AXE,             ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.EMERALD_SHOVEL,          ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.EMERALD_HOE,             ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.EMERALD_HELMET,          ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.EMERALD_CHESTPLATE,      ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.EMERALD_LEGGINGS,        ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.EMERALD_BOOTS,           ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.EMERALD_HORSE_ARMOR,     ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.EMERALD_NAUTILUS_ARMOR,  ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.EMERALD_WOLF_ARMOR,      ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.OBSIDIAN_SWORD,          ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.OBSIDIAN_PICKAXE,        ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.OBSIDIAN_AXE,            ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.OBSIDIAN_SHOVEL,         ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.OBSIDIAN_HOE,            ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.OBSIDIAN_HELMET,         ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.OBSIDIAN_CHESTPLATE,     ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.OBSIDIAN_LEGGINGS,       ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.OBSIDIAN_BOOTS,          ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.OBSIDIAN_HORSE_ARMOR,    ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.OBSIDIAN_NAUTILUS_ARMOR, ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.OBSIDIAN_WOLF_ARMOR,     ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.QUARTZ_SWORD,            ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.QUARTZ_PICKAXE,          ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.QUARTZ_AXE,              ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.QUARTZ_SHOVEL,           ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.QUARTZ_HOE,              ModelTemplates.FLAT_HANDHELD_ITEM)
		itemModelGenerators.generateFlatItem(Items.QUARTZ_HELMET,           ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.QUARTZ_CHESTPLATE,       ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.QUARTZ_LEGGINGS,         ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.QUARTZ_BOOTS,            ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.GLASS_HELMET,            ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.GLASS_CHESTPLATE,        ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.GLASS_LEGGINGS,          ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.GLASS_BOOTS,             ModelTemplates.FLAT_ITEM)

		itemModelGenerators.generateFlatItem(Items.QUARTZ_HORSE_ARMOR,      ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.QUARTZ_NAUTILUS_ARMOR,   ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.QUARTZ_WOLF_ARMOR,       ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.LEATHER_WOLF_ARMOR,      ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.COPPER_WOLF_ARMOR,       ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.IRON_WOLF_ARMOR,         ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.GOLD_WOLF_ARMOR,         ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.DIAMOND_WOLF_ARMOR,      ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.NETHERITE_WOLF_ARMOR,    ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.CHAINMAIL_HORSE_ARMOR,   ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.CHAINMAIL_NAUTILUS_ARMOR, ModelTemplates.FLAT_ITEM)
		itemModelGenerators.generateFlatItem(Items.CHAINMAIL_WOLF_ARMOR,    ModelTemplates.FLAT_ITEM)
		//@formatter:on
	}
}

/**
 * Vanilla [ItemModelGenerators.generateSpear] (flat icon in GUI/ground/frames, the long "_in_hand"
 * spear model in hands) plus a "_throwing" model while the item is being used, i.e. while a throw is
 * charging. "_throwing" (a hand-written model next to the textures) only changes the third-person
 * transforms: the trident-throw arm pose raises the arm 180 degrees, which would otherwise point the
 * spear backwards and down behind the player (vanilla's trident does the same flip in trident_throwing).
 */
private fun ItemModelGenerators.generateThrowableSpear(item: Item) {
	val flatModel = ItemModelUtils.plainModel(createFlatItemModel(item, ModelTemplates.FLAT_ITEM))
	val inHandModel = ItemModelUtils.plainModel(
		ModelTemplates.SPEAR_IN_HAND.create(item, TextureMapping.layer0(TextureMapping.getItemTexture(item, "_in_hand")), modelOutput)
	)
	val throwingModel = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item, "_throwing"))
	val handModel = ItemModelUtils.conditional(ItemModelUtils.isUsingItem(), throwingModel, inHandModel)
	itemModelOutput.accept(
		item,
		ItemModelUtils.select(
			DisplayContext(),
			handModel,
			ItemModelUtils.`when`(listOf(ItemDisplayContext.GUI, ItemDisplayContext.GROUND, ItemDisplayContext.FIXED, ItemDisplayContext.ON_SHELF), flatModel)
		),
		ClientItem.Properties(true, false, 1.95f)
	)
}
