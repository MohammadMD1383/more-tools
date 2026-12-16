package ir.mmd.mcdev.moretools.test

import ir.mmd.mcdev.moretools.CactusSpearItem
import ir.mmd.mcdev.moretools.EntityTypes
import ir.mmd.mcdev.moretools.Items
import ir.mmd.mcdev.moretools.id
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.resources.ResourceKey
import net.minecraft.world.InteractionHand
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EntityTypes as VanillaEntityTypes
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.animal.cow.Cow
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.arrow.AbstractArrow
import net.minecraft.world.inventory.AnvilMenu
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.item.enchantment.ItemEnchantments
import net.minecraft.world.level.GameType
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

@Suppress("unused")
class CactusSpearGameTests {
	private fun floor(helper: GameTestHelper) {
		for (x in 0..7) for (z in 0..7) helper.setBlock(x, 0, z, Blocks.STONE)
	}
	
	/** A cow that survives a 50-damage hit (200 HP) and stands still, so damage and poison can be measured. */
	private fun sturdyTarget(helper: GameTestHelper, pos: BlockPos): Cow {
		val cow = helper.spawn(VanillaEntityTypes.COW, pos)
		cow.setNoAi(true)
		cow.getAttribute(Attributes.MAX_HEALTH)!!.baseValue = 200.0
		cow.health = 200.0f
		return cow
	}
	
	private fun testArea(helper: GameTestHelper): AABB = helper.getBounds().inflate(1.0)
	
	private fun spears(helper: GameTestHelper) =
		helper.level.getEntities(EntityTypes.CACTUS_SPEAR, testArea(helper)) { true }
	
	private fun droppedSpears(helper: GameTestHelper) =
		helper.level.getEntitiesOfClass(ItemEntity::class.java, testArea(helper)) { it.item.item == Items.CACTUS_SPEAR }
	
	private fun survivalPlayerWithSpear(helper: GameTestHelper, relative: Vec3, yaw: Float, pitch: Float): Pair<Player, ItemStack> {
		val player = helper.makeMockPlayer(GameType.SURVIVAL)
		val abs = helper.absoluteVec(relative)
		player.snapTo(abs.x, abs.y, abs.z, yaw, pitch)
		player.yHeadRot = yaw // the jab aims along the head rotation
		val stack = ItemStack(Items.CACTUS_SPEAR)
		player.setItemInHand(InteractionHand.MAIN_HAND, stack)
		return player to stack
	}
	
	private fun assertHitWithPoison(helper: GameTestHelper, target: LivingEntity, what: String) {
		// 200 - 50 = 150; Poison II may already have ticked once or twice (1 damage every 12 ticks).
		helper.assertValueInBetween(147.0f, target.health, 150.0f, "$what: target health after a 50-damage hit")
		val poison = target.getEffect(MobEffects.POISON)
		helper.assertTrue(poison != null, "$what: target is not poisoned")
		helper.assertValueEqual(poison!!.amplifier, CactusSpearItem.POISON_AMPLIFIER, "$what: poison amplifier")
		helper.assertTrue(poison.duration in 60..CactusSpearItem.POISON_TICKS, "$what: poison duration ${poison.duration} not about 5 s")
	}
	
	@GameTest(maxTicks = 100)
	fun itemIsAOneUseSpearWithoutChargeAttackOrEnchantments(helper: GameTestHelper) {
		val stack = ItemStack(Items.CACTUS_SPEAR)
		helper.assertValueEqual(stack.maxDamage, 1, "max damage")
		helper.assertTrue(stack.has(DataComponents.PIERCING_WEAPON), "vanilla spear jab (PIERCING_WEAPON) missing")
		helper.assertTrue(stack.has(DataComponents.ATTACK_RANGE), "vanilla spear ATTACK_RANGE missing")
		helper.assertFalse(stack.has(DataComponents.KINETIC_WEAPON), "spear charge attack (KINETIC_WEAPON) must be removed")
		helper.assertFalse(stack.has(DataComponents.ENCHANTABLE), "must not be enchantable")
		var attackDamage = 0.0
		stack.forEachModifier(EquipmentSlot.MAINHAND) { attribute, modifier ->
			if (attribute == Attributes.ATTACK_DAMAGE) attackDamage += modifier.amount()
		}
		helper.assertValueEqual(attackDamage + 1.0, CactusSpearItem.DAMAGE.toDouble(), "melee damage (item modifier + player base 1)")
		
		// Anvil + Sharpness book must not produce a result.
		val sharpness = helper.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS)
		val book = ItemStack(net.minecraft.world.item.Items.ENCHANTED_BOOK)
		val enchantments = ItemEnchantments.Mutable(ItemEnchantments.EMPTY)
		enchantments.set(sharpness, 1)
		book.set(DataComponents.STORED_ENCHANTMENTS, enchantments.toImmutable())
		val player = helper.makeMockPlayer(GameType.SURVIVAL)
		player.experienceLevel = 100
		val anvil = AnvilMenu(1, player.inventory, ContainerLevelAccess.create(helper.level, helper.absolutePos(BlockPos(1, 1, 1))))
		anvil.slots[AnvilMenu.INPUT_SLOT].set(stack.copy())
		anvil.slots[AnvilMenu.ADDITIONAL_SLOT].set(book)
		anvil.createResult()
		val result = anvil.slots[AnvilMenu.RESULT_SLOT].item
		helper.assertTrue(result.isEmpty || EnchantmentHelper.getEnchantmentsForCrafting(result).isEmpty, "anvil applied a book to the cactus spear: $result")
		
		val recipe = helper.level.server.recipeManager.byKey(ResourceKey.create(Registries.RECIPE, id("cactus_spear")))
		helper.assertTrue(recipe.isPresent, "cactus_spear recipe missing")
		helper.succeed()
	}
	
	@GameTest(maxTicks = 100)
	fun throwConsumesItemAndShattersOnEntityHit(helper: GameTestHelper) {
		floor(helper)
		val cow = sturdyTarget(helper, BlockPos(4, 1, 6))
		// Eyes at y = 1 + 1.62, cow body centre about 4.6 blocks ahead and 0.9 lower.
		val (player, stack) = survivalPlayerWithSpear(helper, Vec3(4.5, 1.0, 1.5), 0.0f, 11.0f)
		val thrown = Items.CACTUS_SPEAR.releaseUsing(stack, helper.level, player, 72000 - 20)
		helper.assertTrue(thrown, "releaseUsing refused to throw a durability-1 spear")
		helper.assertTrue(stack.isEmpty && player.mainHandItem.isEmpty, "survival player kept the thrown spear")
		helper.assertValueEqual(spears(helper).size, 1, "thrown spear entities right after the throw")
		helper.assertTrue(spears(helper).all { it.pickup == AbstractArrow.Pickup.DISALLOWED }, "thrown spear is pickable")
		
		helper.succeedWhen {
			helper.assertValueEqual(spears(helper).size, 0, "thrown spear still exists")
			helper.assertValueEqual(droppedSpears(helper).size, 0, "a cactus spear item was dropped")
			assertHitWithPoison(helper, cow, "thrown hit")
		}
	}
	
	@GameTest(maxTicks = 100)
	fun thrownSpearShattersOnMissWithoutDropping(helper: GameTestHelper) {
		floor(helper)
		val (player, stack) = survivalPlayerWithSpear(helper, Vec3(4.5, 1.0, 1.5), 0.0f, 35.0f)
		Items.CACTUS_SPEAR.releaseUsing(stack, helper.level, player, 72000 - 20)
		helper.assertTrue(player.mainHandItem.isEmpty, "survival player kept the thrown spear")
		helper.assertValueEqual(spears(helper).size, 1, "thrown spear entities right after the throw")
		helper.succeedWhen {
			helper.assertValueEqual(spears(helper).size, 0, "thrown spear did not break after landing")
			helper.assertValueEqual(droppedSpears(helper).size, 0, "a cactus spear item was dropped")
		}
	}
	
	@GameTest(maxTicks = 40)
	fun shortTapDoesNotThrow(helper: GameTestHelper) {
		val (player, stack) = survivalPlayerWithSpear(helper, Vec3(4.5, 1.0, 1.5), 0.0f, 0.0f)
		helper.assertFalse(Items.CACTUS_SPEAR.releaseUsing(stack, helper.level, player, 72000 - 3), "threw after a 3-tick charge")
		helper.assertTrue(!stack.isEmpty, "spear consumed without a throw")
		helper.succeed()
	}
	
	@GameTest(maxTicks = 100)
	fun meleeJabDeals50PoisonsAndBreaksTheSpear(helper: GameTestHelper) {
		floor(helper)
		val cow = sturdyTarget(helper, BlockPos(4, 1, 4))
		// Aim low enough to hit the cow 3 blocks ahead but not the floor within the 4.5-block jab reach.
		val (player, stack) = survivalPlayerWithSpear(helper, Vec3(4.5, 1.0, 1.5), 0.0f, 15.0f)
		// A mock player is never ticked: apply the held item's attribute modifiers and a full attack charge by hand.
		stack.forEachModifier(EquipmentSlot.MAINHAND) { attribute, modifier -> player.getAttribute(attribute)?.addTransientModifier(modifier) }
		LivingEntity::class.java.getDeclaredField("attackStrengthTicker").apply { isAccessible = true }.setInt(player, 1000)
		
		stack.get(DataComponents.PIERCING_WEAPON)!!.attack(player, EquipmentSlot.MAINHAND)
		
		helper.assertTrue(player.mainHandItem.isEmpty, "the spear did not break after one jab")
		assertHitWithPoison(helper, cow, "melee jab")
		helper.succeed()
	}
}
