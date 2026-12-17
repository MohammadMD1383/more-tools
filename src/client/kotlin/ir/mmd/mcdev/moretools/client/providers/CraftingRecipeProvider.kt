package ir.mmd.mcdev.moretools.client.providers

import ir.mmd.mcdev.moretools.RecipeIds
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider
import net.minecraft.advancements.Advancement
import net.minecraft.core.HolderLookup
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.recipes.RecipeProvider.getHasName
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.level.ItemLike
import java.util.concurrent.CompletableFuture
import ir.mmd.mcdev.moretools.Items as MyItems

class CraftingRecipeProvider(
	output: FabricPackOutput,
	registriesFuture: CompletableFuture<HolderLookup.Provider>,
) : FabricRecipeProvider(output, registriesFuture) {
	private inline fun recipeProvider(
		recipes: BootstrapContext<Recipe<*>>,
		advancements: BootstrapContext<Advancement>,
		crossinline block: RecipeProvider.(RecipeOutput) -> Unit
	): RecipeProvider {
		return object : RecipeProvider(recipes, advancements) {
			override fun buildRecipes() = block(output)
		}
	}
	
	private fun RecipeProvider.craftingRecipe(
		category: RecipeCategory,
		material: ItemLike,
		outcome: ItemLike,
		pattern: List<String>,
		output: RecipeOutput
	) {
		shaped(category, outcome).apply {
			pattern.forEach(::pattern)
			define('X', material)
			if (pattern.any { 'S' in it }) define('S', Items.STICK)
			unlockedBy(getHasName(material), has(material))
			save(output)
		}
	}
	
	private fun RecipeProvider.allCraftingRecipe(
		material: ItemLike,
		output: RecipeOutput,
		
		sword: ItemLike? = null,
		spear: ItemLike? = null,
		
		pickaxe: ItemLike? = null,
		axe: ItemLike? = null,
		shovel: ItemLike? = null,
		hoe: ItemLike? = null,
		
		helmet: ItemLike? = null,
		chestplate: ItemLike? = null,
		leggings: ItemLike? = null,
		boots: ItemLike? = null,
		
		nautilus: ItemLike? = null,
		horse: ItemLike? = null,
		wolf: ItemLike? = null,
	) {
		sword?.let {
			craftingRecipe(
				RecipeCategory.COMBAT,
				material,
				it,
				listOf("X", "X", "S"),
				output
			)
		}
		
		spear?.let {
			craftingRecipe(
				RecipeCategory.COMBAT,
				material,
				it,
				listOf("  X", " S ", "S  "),
				output
			)
		}
		
		pickaxe?.let {
			craftingRecipe(
				RecipeCategory.TOOLS,
				material,
				it,
				listOf("XXX", " S ", " S "),
				output
			)
		}
		
		axe?.let {
			craftingRecipe(
				RecipeCategory.TOOLS,
				material,
				it,
				listOf("XX", "XS", " S"),
				output
			)
		}
		
		shovel?.let {
			craftingRecipe(
				RecipeCategory.TOOLS,
				material,
				it,
				listOf("X", "S", "S"),
				output
			)
		}
		
		hoe?.let {
			craftingRecipe(
				RecipeCategory.TOOLS,
				material,
				it,
				listOf("XX", " S", " S"),
				output
			)
		}
		
		helmet?.let {
			craftingRecipe(
				RecipeCategory.COMBAT,
				material,
				it,
				listOf("XXX", "X X"),
				output
			)
		}
		
		chestplate?.let {
			craftingRecipe(
				RecipeCategory.COMBAT,
				material,
				it,
				listOf("X X", "XXX", "XXX"),
				output
			)
		}
		
		leggings?.let {
			craftingRecipe(
				RecipeCategory.COMBAT,
				material,
				it,
				listOf("XXX", "X X", "X X"),
				output
			)
		}
		
		boots?.let {
			craftingRecipe(
				RecipeCategory.COMBAT,
				material,
				it,
				listOf("X X", "X X"),
				output
			)
		}
		
		nautilus?.let {
			craftingRecipe(
				RecipeCategory.COMBAT,
				material,
				it,
				listOf(" XX", " XX", "XXX"),
				output
			)
		}
		
		horse?.let {
			craftingRecipe(
				RecipeCategory.COMBAT,
				material,
				it,
				listOf("X X", "XXX", "X X"),
				output
			)
		}
		
		wolf?.let {
			craftingRecipe(
				RecipeCategory.COMBAT,
				material,
				it,
				listOf("X  ", "XXX", "X X"),
				output
			)
		}
	}
	
	override fun createRecipeProvider(
		registries: HolderLookup.Provider,
		recipes: BootstrapContext<Recipe<*>>,
		advancements: BootstrapContext<Advancement>
	) = recipeProvider(recipes, advancements) { output ->
		allCraftingRecipe(
			Items.LAPIS_LAZULI, output,
			sword = MyItems.LAPIS_SWORD,
			spear = MyItems.LAPIS_SPEAR,
			pickaxe = MyItems.LAPIS_PICKAXE,
			axe = MyItems.LAPIS_AXE,
			shovel = MyItems.LAPIS_SHOVEL,
			hoe = MyItems.LAPIS_HOE,
			helmet = MyItems.LAPIS_HELMET,
			chestplate = MyItems.LAPIS_CHESTPLATE,
			leggings = MyItems.LAPIS_LEGGINGS,
			boots = MyItems.LAPIS_BOOTS,
			nautilus = MyItems.LAPIS_NAUTILUS_ARMOR,
			horse = MyItems.LAPIS_HORSE_ARMOR,
			wolf = MyItems.LAPIS_WOLF_ARMOR
		)
		
		allCraftingRecipe(
			Items.AMETHYST_SHARD, output,
			sword = MyItems.AMETHYST_SWORD,
			spear = MyItems.AMETHYST_SPEAR,
			pickaxe = MyItems.AMETHYST_PICKAXE,
			axe = MyItems.AMETHYST_AXE,
			shovel = MyItems.AMETHYST_SHOVEL,
			hoe = MyItems.AMETHYST_HOE,
			helmet = MyItems.AMETHYST_HELMET,
			chestplate = MyItems.AMETHYST_CHESTPLATE,
			leggings = MyItems.AMETHYST_LEGGINGS,
			boots = MyItems.AMETHYST_BOOTS,
			nautilus = MyItems.AMETHYST_NAUTILUS_ARMOR,
			horse = MyItems.AMETHYST_HORSE_ARMOR,
			wolf = MyItems.AMETHYST_WOLF_ARMOR
		)
		
		allCraftingRecipe(
			Items.EMERALD, output,
			sword = MyItems.EMERALD_SWORD,
			spear = MyItems.EMERALD_SPEAR,
			pickaxe = MyItems.EMERALD_PICKAXE,
			axe = MyItems.EMERALD_AXE,
			shovel = MyItems.EMERALD_SHOVEL,
			hoe = MyItems.EMERALD_HOE,
			helmet = MyItems.EMERALD_HELMET,
			chestplate = MyItems.EMERALD_CHESTPLATE,
			leggings = MyItems.EMERALD_LEGGINGS,
			boots = MyItems.EMERALD_BOOTS,
			nautilus = MyItems.EMERALD_NAUTILUS_ARMOR,
			horse = MyItems.EMERALD_HORSE_ARMOR,
			wolf = MyItems.EMERALD_WOLF_ARMOR
		)
		
		allCraftingRecipe(
			Items.OBSIDIAN, output,
			sword = MyItems.OBSIDIAN_SWORD,
			spear = MyItems.OBSIDIAN_SPEAR,
			pickaxe = MyItems.OBSIDIAN_PICKAXE,
			axe = MyItems.OBSIDIAN_AXE,
			shovel = MyItems.OBSIDIAN_SHOVEL,
			hoe = MyItems.OBSIDIAN_HOE,
			helmet = MyItems.OBSIDIAN_HELMET,
			chestplate = MyItems.OBSIDIAN_CHESTPLATE,
			leggings = MyItems.OBSIDIAN_LEGGINGS,
			boots = MyItems.OBSIDIAN_BOOTS,
			nautilus = MyItems.OBSIDIAN_NAUTILUS_ARMOR,
			horse = MyItems.OBSIDIAN_HORSE_ARMOR,
			wolf = MyItems.OBSIDIAN_WOLF_ARMOR
		)
		
		allCraftingRecipe(
			Items.QUARTZ, output,
			sword = MyItems.QUARTZ_SWORD,
			spear = MyItems.QUARTZ_SPEAR,
			pickaxe = MyItems.QUARTZ_PICKAXE,
			axe = MyItems.QUARTZ_AXE,
			shovel = MyItems.QUARTZ_SHOVEL,
			hoe = MyItems.QUARTZ_HOE,
			helmet = MyItems.QUARTZ_HELMET,
			chestplate = MyItems.QUARTZ_CHESTPLATE,
			leggings = MyItems.QUARTZ_LEGGINGS,
			boots = MyItems.QUARTZ_BOOTS,
			nautilus = MyItems.QUARTZ_NAUTILUS_ARMOR,
			horse = MyItems.QUARTZ_HORSE_ARMOR,
			wolf = MyItems.QUARTZ_WOLF_ARMOR
		)
		
		allCraftingRecipe(
			Items.GLASS, output,
			helmet = MyItems.GLASS_HELMET,
			chestplate = MyItems.GLASS_CHESTPLATE,
			leggings = MyItems.GLASS_LEGGINGS,
			boots = MyItems.GLASS_BOOTS
		)
		
		// Chainmail for the player (vanilla items) and for horses, nautiluses and wolves, all from iron chains.
		// All seven save as more-tools:chainmail_* (datagen keeps the mod namespace even for vanilla results),
		// so nothing collides with vanilla data.
		allCraftingRecipe(
			Items.IRON_CHAIN, output,
			helmet = Items.CHAINMAIL_HELMET,
			chestplate = Items.CHAINMAIL_CHESTPLATE,
			leggings = Items.CHAINMAIL_LEGGINGS,
			boots = Items.CHAINMAIL_BOOTS,
			horse = MyItems.CHAINMAIL_HORSE_ARMOR,
			nautilus = MyItems.CHAINMAIL_NAUTILUS_ARMOR,
			wolf = MyItems.CHAINMAIL_WOLF_ARMOR
		)
		
		// Same shape as the vanilla spears ("  X", " S ", "S  "), with a cactus as the head.
		craftingRecipe(RecipeCategory.COMBAT, Items.CACTUS, MyItems.CACTUS_SPEAR, listOf("  X", " S ", "S  "), output)
		
		allCraftingRecipe(Items.LEATHER, output, wolf = MyItems.LEATHER_WOLF_ARMOR)
		allCraftingRecipe(Items.COPPER_INGOT, output, wolf = MyItems.COPPER_WOLF_ARMOR)
		allCraftingRecipe(Items.IRON_INGOT, output, wolf = MyItems.IRON_WOLF_ARMOR)
		allCraftingRecipe(Items.GOLD_INGOT, output, wolf = MyItems.GOLD_WOLF_ARMOR)
		allCraftingRecipe(Items.DIAMOND, output, wolf = MyItems.DIAMOND_WOLF_ARMOR)
		
		SmithingTransformRecipeBuilder.smithing(
			Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
			Ingredient.of(MyItems.DIAMOND_WOLF_ARMOR),
			Ingredient.of(Items.NETHERITE_INGOT),
			RecipeCategory.MISC,
			MyItems.NETHERITE_WOLF_ARMOR
		)
			.unlocks(getHasName(Items.NETHERITE_INGOT), has(Items.NETHERITE_INGOT))
			.save(output, RecipeIds.NETHERITE_WOLF_ARMOR_SMITHING)
	}
	
	override fun getName() = "More Tools Recipes"
}