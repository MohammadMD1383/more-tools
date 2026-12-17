package ir.mmd.mcdev.moretools.client

import ir.mmd.mcdev.moretools.EntityIds
import ir.mmd.mcdev.moretools.Items
import net.fabricmc.api.ClientModInitializer
import net.minecraft.client.core.registries.BuiltInClientRegistries
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.core.Registry

class MainClient : ClientModInitializer {
	@Suppress("unused")
	private fun load(noop: Any) = Unit
	
	override fun onInitializeClient() {
		load(Items)
		// 26.4 keeps entity renderers in a client registry keyed by the entity type id (Fabric dropped EntityRendererRegistry).
		Registry.register(
			BuiltInClientRegistries.ENTITY_RENDERER,
			EntityIds.CACTUS_SPEAR.identifier(),
			EntityRendererProvider { CactusSpearRenderer(it) }
		)
	}
}
