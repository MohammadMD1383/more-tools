package ir.mmd.mcdev.moretools.client

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import ir.mmd.mcdev.moretools.Items
import ir.mmd.mcdev.moretools.ThrownCactusSpear
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.state.EntityRenderState
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.AABB

class CactusSpearRenderState : EntityRenderState() {
	@JvmField var yRot = 0.0f
	@JvmField var xRot = 0.0f
	@JvmField val item = ItemStackRenderState()
}

/**
 * Draws the flying spear with the cactus spear's own long in-hand item model (the item definition's
 * fallback case), pointed along its flight direction. No trident model or texture is involved.
 */
class CactusSpearRenderer(context: EntityRendererProvider.Context) : EntityRenderer<ThrownCactusSpear, CactusSpearRenderState>(context) {
	companion object {
		const val SCALE = 1.5f
	}
	
	private val itemModelResolver = context.itemModelResolver
	private val stack by lazy { ItemStack(Items.CACTUS_SPEAR) }
	
	override fun createRenderState() = CactusSpearRenderState()
	
	override fun extractRenderState(entity: ThrownCactusSpear, state: CactusSpearRenderState, partialTicks: Float) {
		super.extractRenderState(entity, state, partialTicks)
		state.yRot = entity.getYRot(partialTicks)
		state.xRot = entity.getXRot(partialTicks)
		itemModelResolver.updateForNonLiving(state.item, stack, ItemDisplayContext.NONE, entity)
	}
	
	override fun submit(state: CactusSpearRenderState, poseStack: PoseStack, submitNodeCollector: SubmitNodeCollector, camera: CameraRenderState) {
		poseStack.pushPose()
		// Same yaw/pitch frame as the vanilla arrow and trident renderers: the flight direction is local +X.
		poseStack.rotateDegrees(Axis.YP, state.yRot - 90.0f)
		poseStack.rotateDegrees(Axis.ZP, state.xRot)
		// In this frame the item sprite's tip sits at local (-x, +y) (the generated item model faces -Z);
		// turn that diagonal onto +X so the tip leads.
		poseStack.rotateDegrees(Axis.ZP, TIP_ROTATION)
		poseStack.scale(SCALE, SCALE, SCALE)
		state.item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor)
		poseStack.popPose()
		super.submit(state, poseStack, submitNodeCollector, camera)
	}
	
	override fun getBoundingBoxForCulling(entity: ThrownCactusSpear, partialTicks: Float): AABB =
		super.getBoundingBoxForCulling(entity, partialTicks).inflate(1.5)
}

private const val TIP_ROTATION = -135.0f
