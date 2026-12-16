package ir.mmd.mcdev.moretools

import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory

object EntityIds {
	@JvmStatic val CACTUS_SPEAR: ResourceKey<EntityType<*>> = ResourceKey.create(Registries.ENTITY_TYPE, id("cactus_spear"))
}

object EntityTypes {
	/** Forces the registrations below to run during mod init (see [Items.init]). */
	fun init() = Unit
	
	/** Same parameters as the vanilla thrown trident. */
	@JvmStatic val CACTUS_SPEAR: EntityType<ThrownCactusSpear> = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		EntityIds.CACTUS_SPEAR,
		EntityType.Builder.of({ type: EntityType<ThrownCactusSpear>, level -> ThrownCactusSpear(type, level) }, MobCategory.MISC)
			.noLootTable()
			.sized(0.5f, 0.5f)
			.eyeHeight(0.13f)
			.clientTrackingRange(4)
			.updateInterval(20)
			.build(EntityIds.CACTUS_SPEAR)
	)
}
