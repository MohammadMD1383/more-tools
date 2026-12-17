package ir.mmd.mcdev.moretools

import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemUseAnimation
import net.minecraft.world.level.Level

/**
 * A one-use spear made from cactus.
 *
 * - **Left click** is the vanilla spear jab: the item is built with [Item.Properties.spear], so it
 *   keeps the spear's PIERCING_WEAPON / ATTACK_RANGE / stab swing animation and in-hand model. The
 *   jab damages the stack by 1 (WEAPON component), which at durability 1 breaks it with the vanilla
 *   break sound and particles.
 * - **Holding right click** charges a trident-style throw (TRIDENT use animation), and releasing
 *   after [THROW_THRESHOLD_TICKS] throws a [ThrownCactusSpear]. The spear's own charge/lunge attack
 *   (KINETIC_WEAPON) is removed from the item in [Items], so right click never lunges.
 *
 * Unlike [net.minecraft.world.item.TridentItem] there is no "next damage would break it" guard, so a
 * durability-1 spear can be thrown. The thrown stack is taken out of the hand right away (survival),
 * and the projectile can never be picked up again.
 */
class CactusSpearItem(properties: Properties) : Item(properties) {
	companion object {
		/** Total damage, melee and thrown. Melee gets it from the ATTACK_DAMAGE attribute (player base 1 + 49 from [ToolMaterials.CACTUS]). */
		const val DAMAGE = 50.0f
		const val POISON_TICKS = 5 * 20
		/** Poison II. */
		const val POISON_AMPLIFIER = 1
		const val THROW_THRESHOLD_TICKS = 10
		const val THROW_POWER = 2.5f
		
		fun poison(target: LivingEntity, source: Entity?) {
			target.addEffect(MobEffectInstance(MobEffects.POISON, POISON_TICKS, POISON_AMPLIFIER), source)
		}
	}
	
	override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult {
		player.startUsingItem(hand)
		return InteractionResult.CONSUME
	}
	
	override fun getUseAnimation(itemStack: ItemStack) = ItemUseAnimation.TRIDENT
	
	override fun getUseDuration(itemStack: ItemStack, user: LivingEntity) = 72000
	
	override fun releaseUsing(itemStack: ItemStack, level: Level, entity: LivingEntity, remainingTime: Int): Boolean {
		if (entity !is Player) return false
		if (getUseDuration(itemStack, entity) - remainingTime < THROW_THRESHOLD_TICKS) return false
		
		entity.awardStat(Stats.ITEM_USED.get(this))
		if (level is ServerLevel) {
			// Removes the spear from the hand (kept only for players with infinite materials, i.e. creative).
			val thrown = itemStack.consumeAndReturn(1, entity)
			val spear = Projectile.spawnProjectileFromRotation(
				{ lvl, owner, stack -> ThrownCactusSpear(lvl, owner, stack) },
				level, thrown, entity, 0.0f, THROW_POWER, 1.0f
			)
			level.playSound(null, spear, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0f, 1.0f)
		}
		return true
	}
	
	/** Called by the vanilla melee/stab path before the WEAPON component damages (and breaks) the stack. */
	override fun hurtEnemy(itemStack: ItemStack, mob: LivingEntity, attacker: LivingEntity) {
		poison(mob, attacker)
	}
}
