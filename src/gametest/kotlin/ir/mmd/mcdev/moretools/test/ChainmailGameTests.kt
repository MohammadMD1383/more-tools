package ir.mmd.mcdev.moretools.test

import ir.mmd.mcdev.moretools.Items
import ir.mmd.mcdev.moretools.id
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items as VanillaItems
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.RecipeType

@Suppress("unused")
class ChainmailGameTests {
	private data class Case(val name: String, val pattern: List<String>, val result: Item)
	
	private val cases = listOf(
		Case("chainmail_helmet", listOf("XXX", "X X"), VanillaItems.CHAINMAIL_HELMET),
		Case("chainmail_chestplate", listOf("X X", "XXX", "XXX"), VanillaItems.CHAINMAIL_CHESTPLATE),
		Case("chainmail_leggings", listOf("XXX", "X X", "X X"), VanillaItems.CHAINMAIL_LEGGINGS),
		Case("chainmail_boots", listOf("X X", "X X"), VanillaItems.CHAINMAIL_BOOTS),
		Case("chainmail_horse_armor", listOf("X X", "XXX", "X X"), Items.CHAINMAIL_HORSE_ARMOR),
		Case("chainmail_nautilus_armor", listOf(" XX", " XX", "XXX"), Items.CHAINMAIL_NAUTILUS_ARMOR),
		Case("chainmail_wolf_armor", listOf("X  ", "XXX", "X X"), Items.CHAINMAIL_WOLF_ARMOR),
	)
	
	private fun input(pattern: List<String>, material: Item): CraftingInput {
		val width = pattern.maxOf { it.length }
		val items = pattern.flatMap { row ->
			(0 until width).map { x -> if (x < row.length && row[x] == 'X') ItemStack(material) else ItemStack.EMPTY }
		}
		return CraftingInput.of(width, pattern.size, items)
	}
	
	@GameTest(maxTicks = 100)
	fun allSevenChainmailRecipesCraftFromIronChain(helper: GameTestHelper) {
		val manager = helper.level.server.recipeManager
		for (case in cases) {
			val key = ResourceKey.create(Registries.RECIPE, id(case.name))
			helper.assertTrue(manager.byKey(key).isPresent, "recipe more-tools:${case.name} missing")
			
			val grid = input(case.pattern, VanillaItems.IRON_CHAIN)
			val found = manager.getRecipeFor(RecipeType.CRAFTING, grid, helper.level)
			helper.assertTrue(found.isPresent, "${case.name}: iron chain pattern ${case.pattern} matches no crafting recipe")
			helper.assertValueEqual(found.get().id(), key, "${case.name}: matched recipe id")
			val result = found.get().value().assemble(grid)
			helper.assertTrue(result.item == case.result, "${case.name}: crafted ${result} instead of ${case.result}")
			helper.assertValueEqual(result.count, 1, "${case.name}: crafted count")
			
			// Iron ingots must not craft chainmail.
			val ingots = manager.getRecipeFor(RecipeType.CRAFTING, input(case.pattern, VanillaItems.IRON_INGOT), helper.level)
			helper.assertTrue(ingots.isEmpty || ingots.get().id() != key, "${case.name}: iron ingots matched the chainmail recipe")
		}
		helper.succeed()
	}
	
	@GameTest(maxTicks = 100)
	fun chainmailMobArmorsHaveVanillaChainmailStats(helper: GameTestHelper) {
		val mobArmors = mapOf(
			"horse" to Items.CHAINMAIL_HORSE_ARMOR,
			"nautilus" to Items.CHAINMAIL_NAUTILUS_ARMOR,
			"wolf" to Items.CHAINMAIL_WOLF_ARMOR,
		)
		for ((mob, item) in mobArmors) {
			val stack = ItemStack(item)
			var armor = 0.0
			stack.forEachModifier(EquipmentSlot.BODY) { attribute, modifier ->
				if (attribute == Attributes.ARMOR) armor += modifier.amount()
			}
			// Vanilla chainmail body defense is 4 (same as the vanilla wolf armor).
			helper.assertValueEqual(armor, 4.0, "$mob armor: body armor points")
			helper.assertValueEqual(stack.maxStackSize, 1, "$mob armor: max stack size")
			
			val equippable = stack.get(DataComponents.EQUIPPABLE)
			helper.assertTrue(equippable != null, "$mob armor: EQUIPPABLE missing")
			helper.assertValueEqual(equippable!!.slot(), EquipmentSlot.BODY, "$mob armor: equipment slot")
			helper.assertTrue(
				equippable.assetId().map { it.identifier() }.orElse(null) == Identifier.fromNamespaceAndPath("more-tools", "chainmail"),
				"$mob armor: equipment asset ${equippable.assetId()} is not more-tools:chainmail"
			)
		}
		
		// Like vanilla: only wolf armor takes damage (chainmail durability 15 x 16 = 240) and is repaired with iron ingots.
		val wolf = ItemStack(Items.CHAINMAIL_WOLF_ARMOR)
		helper.assertValueEqual(wolf.maxDamage, 240, "wolf armor: durability")
		val repairable = wolf.get(DataComponents.REPAIRABLE)
		helper.assertTrue(repairable != null, "wolf armor: REPAIRABLE missing")
		helper.assertTrue(repairable!!.isValidRepairItem(ItemStack(VanillaItems.IRON_INGOT)), "wolf armor: iron ingot is not a repair item")
		helper.assertFalse(repairable.isValidRepairItem(ItemStack(VanillaItems.DIAMOND)), "wolf armor: diamond must not repair it")
		for (item in listOf(Items.CHAINMAIL_HORSE_ARMOR, Items.CHAINMAIL_NAUTILUS_ARMOR)) {
			helper.assertFalse(ItemStack(item).isDamageableItem, "$item: horse/nautilus armor is not damageable in vanilla")
		}
		helper.succeed()
	}
}
