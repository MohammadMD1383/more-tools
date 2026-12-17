package ir.mmd.mcdev.moretools

import net.minecraft.core.particles.ItemParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.arrow.AbstractArrow
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3

/**
 * The flying cactus spear. Its own entity (not ThrownTrident), so it renders with its own renderer
 * and has none of the trident's pickup or loyalty logic.
 *
 * It breaks on its first contact with anything (entity, block or the ground) and never turns back
 * into an item: [pickup] is DISALLOWED, [tryPickup] always fails and it never drops anything.
 */
class ThrownCactusSpear : AbstractArrow {
	companion object {
		/** Safety net: a spear that somehow never hits anything (e.g. flying out of the loaded area) still goes away. */
		const val MAX_LIFETIME_TICKS = 20 * 30
	}
	
	constructor(type: EntityType<out ThrownCactusSpear>, level: Level) : super(type, level) {
		pickup = Pickup.DISALLOWED
	}
	
	constructor(level: Level, owner: LivingEntity, stack: ItemStack) : super(EntityTypes.CACTUS_SPEAR, owner, level, stack, null) {
		pickup = Pickup.DISALLOWED
	}
	
	override fun tick() {
		super.tick()
		if (!isRemoved && !level().isClientSide() && (isInGround() || tickCount > MAX_LIFETIME_TICKS)) {
			shatter()
		}
	}
	
	/** Only one target, like the trident: the spear breaks on the first entity it touches. */
	override fun findHitEntities(from: Vec3, to: Vec3): Collection<EntityHitResult> =
		findHitEntity(from, to)?.let { listOf(it) } ?: emptyList()
	
	override fun onHitEntity(hitResult: EntityHitResult) {
		if (isRemoved) return
		val target = hitResult.entity
		val owner: Entity? = getOwner()
		val damageSource = damageSources().trident(this, owner ?: this)
		val wasHurt = target.hurtOrSimulate(damageSource, CactusSpearItem.DAMAGE)
		if (wasHurt && target is LivingEntity) {
			if (!level().isClientSide()) CactusSpearItem.poison(target, owner ?: this)
			doKnockback(target, damageSource)
			doPostHurtEffects(target)
		}
		shatter()
	}
	
	override fun onHitBlock(hitResult: BlockHitResult) {
		if (isRemoved) return
		// Keeps vanilla block reactions (target block, bell, pointed dripstone, ...).
		super.onHitBlock(hitResult)
		shatter()
	}
	
	/** Breaks the spear where it is: vanilla item-break sound and item particles, then removal. */
	fun shatter() {
		val level = level()
		if (level is ServerLevel && !isRemoved) {
			level.sendParticles(
				ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(pickupItemStackOrigin.takeUnless { it.isEmpty } ?: defaultPickupItem)),
				x, y, z, 16, 0.15, 0.15, 0.15, 0.08
			)
			level.playSound(null, x, y, z, SoundEvents.ITEM_BREAK, soundSource, 0.8f, 0.8f + level.random.nextFloat() * 0.4f)
			discard()
		}
	}
	
	override fun tryPickup(player: Player) = false
	
	override fun playerTouch(player: Player) = Unit
	
	override fun getDefaultPickupItem() = ItemStack(Items.CACTUS_SPEAR)
	
	override fun getWeaponItem(): ItemStack = pickupItemStackOrigin
	
	override fun getDefaultHitGroundSoundEvent(): SoundEvent = SoundEvents.TRIDENT_HIT_GROUND
	
	override fun getWaterInertia() = 0.99f
	
	override fun shouldRender(camX: Double, camY: Double, camZ: Double) = true
}
