package ir.mmd.mcdev.moretools.test.client

import ir.mmd.mcdev.moretools.EntityTypes
import ir.mmd.mcdev.moretools.Items
import ir.mmd.mcdev.moretools.ThrownCactusSpear
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext
import net.minecraft.client.CameraType
import net.minecraft.server.MinecraftServer
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.animal.cow.Cow
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.slf4j.LoggerFactory

/**
 * Drives a real client in a real singleplayer world: holds the spear, charges and throws it with the
 * mouse, jabs with it, and takes screenshots of each step. Checks the server state after each step and
 * fails at the end if anything was wrong (after all screenshots were taken).
 */
@Suppress("unused")
class CactusSpearClientGameTest : FabricClientGameTest {
	private val log = LoggerFactory.getLogger("more-tools-test")
	private val failures = mutableListOf<String>()
	
	private fun check(ok: Boolean, what: String) {
		if (ok) log.info("PASS: {}", what) else {
			log.error("FAIL: {}", what); failures += what
		}
	}
	
	private data class State(val spears: Int, val droppedSpears: Int, val spearsInInventory: Int, val cowHealth: Float?, val cowPoisonAmplifier: Int?)
	
	private fun state(server: TestServerContext): State = server.computeOnServer<State, RuntimeException> { s: MinecraftServer ->
		val level = s.overworld()
		val player = s.playerList.players[0]
		val box = AABB.ofSize(player.position(), 256.0, 256.0, 256.0)
		val cow = level.getEntitiesOfClass(Cow::class.java, box) { true }.firstOrNull()
		State(
			level.getEntities(EntityTypes.CACTUS_SPEAR, box) { true }.size,
			level.getEntitiesOfClass(ItemEntity::class.java, box) { it.item.item == Items.CACTUS_SPEAR }.size,
			(0 until player.inventory.containerSize).count { player.inventory.getItem(it).item == Items.CACTUS_SPEAR },
			cow?.health,
			cow?.getEffect(MobEffects.POISON)?.amplifier
		)
	}
	
	private fun camera(ctx: ClientGameTestContext, type: CameraType) {
		ctx.runOnClient<RuntimeException> { it.options.cameraType = type }
		ctx.waitTicks(2)
	}
	
	private fun shot(ctx: ClientGameTestContext, name: String) {
		val path = ctx.takeScreenshot(name)
		log.info("SCREENSHOT {} -> {}", name, path)
	}
	
	override fun runTest(ctx: ClientGameTestContext) {
		ctx.worldBuilder().create().use { sp ->
			val server = sp.server
			sp.connection.waitForChunksRender()
			
			val base = server.computeOnServer<Vec3, RuntimeException> { it.playerList.players[0].position() }
			val x = Math.floor(base.x) + 0.5
			val y = base.y
			val z = Math.floor(base.z) + 0.5
			fun cmd(command: String) = server.runCommand(command)
			fun tp(yaw: Float, pitch: Float) = cmd("tp @a $x $y $z $yaw $pitch")
			fun giveSpear(item: String = "more-tools:cactus_spear") {
				cmd("item replace entity @a hotbar.0 with $item")
				ctx.input.pressKey { it.keyHotbarSlots[0] }
				ctx.waitTicks(5)
			}
			fun summonSturdyCow(dz: Double) =
				cmd("summon minecraft:cow $x $y ${z + dz} {NoAI:1b,Rotation:[180f,0f],attributes:[{id:\"minecraft:max_health\",base:200.0d}],Health:200f}")
			
			fun clearEntities() {
				cmd("kill @e[type=!player]")
				cmd("kill @e[type=minecraft:item]")
			}
			
			cmd("gamemode survival @a")
			cmd("difficulty peaceful")
			cmd("time set noon")
			cmd("weather clear")
			clearEntities()
			tp(0f, 0f)
			ctx.waitTicks(20)
			
			// 1. Holding it: the vanilla iron spear and the cactus spear in the same views.
			for ((item, label) in listOf("minecraft:iron_spear" to "vanilla_iron_spear", "more-tools:cactus_spear" to "cactus_spear")) {
				giveSpear(item)
				ctx.waitTicks(30)
				shot(ctx, "01_firstperson_idle_" + label)
				camera(ctx, CameraType.THIRD_PERSON_FRONT)
				shot(ctx, "02_thirdperson_front_idle_" + label)
				camera(ctx, CameraType.THIRD_PERSON_BACK)
				shot(ctx, "03_thirdperson_back_idle_" + label)
				camera(ctx, CameraType.FIRST_PERSON)
			}
			
			// Reference for the throw pose: a vanilla trident being charged (same pitch as the cactus throw below; the trident is removed afterwards).
			giveSpear("minecraft:trident")
			tp(0f, 10f)
			ctx.waitTicks(30)
			ctx.input.holdKey { it.keyUse }
			ctx.waitTicks(15)
			shot(ctx, "04_firstperson_charging_vanilla_trident")
			camera(ctx, CameraType.THIRD_PERSON_FRONT)
			shot(ctx, "05_thirdperson_front_charging_vanilla_trident")
			camera(ctx, CameraType.THIRD_PERSON_BACK)
			shot(ctx, "06_thirdperson_back_charging_vanilla_trident")
			camera(ctx, CameraType.FIRST_PERSON)
			ctx.input.releaseKey { it.keyUse }
			ctx.waitTicks(5)
			cmd("kill @e[type=minecraft:trident]")
			
			// 2. Throw at a 200 HP cow 5 blocks ahead: charge pose, flight, hit, poison, nothing left over.
			summonSturdyCow(5.0)
			giveSpear()
			tp(0f, 10f)
			ctx.waitTicks(30)
			ctx.input.holdKey { it.keyUse }
			ctx.waitTicks(15)
			shot(ctx, "07_firstperson_charging_cactus_spear")
			camera(ctx, CameraType.THIRD_PERSON_FRONT)
			shot(ctx, "08_thirdperson_front_charging_cactus_spear")
			camera(ctx, CameraType.THIRD_PERSON_BACK)
			shot(ctx, "09_thirdperson_back_charging_cactus_spear")
			val beforeThrow = state(server)
			check(beforeThrow.spearsInInventory == 1, "spear still in the hotbar while charging (got ${beforeThrow.spearsInInventory})")
			check(beforeThrow.spears == 0, "nothing thrown while still charging")
			ctx.input.releaseKey { it.keyUse }
			ctx.waitTick()
			shot(ctx, "10_thirdperson_back_right_after_throw")
			camera(ctx, CameraType.FIRST_PERSON)
			ctx.waitTicks(20)
			shot(ctx, "11_after_thrown_hit_cow_poisoned")
			val afterHit = state(server)
			log.info("after thrown hit: {}", afterHit)
			check(afterHit.spearsInInventory == 0, "throw took the spear out of the survival inventory")
			check(afterHit.spears == 0, "thrown spear entity is gone after hitting the cow")
			check(afterHit.droppedSpears == 0, "no cactus spear item on the ground after the hit")
			check(afterHit.cowHealth != null && afterHit.cowHealth in 145f..150f, "cow took 50 damage from the thrown spear (health ${afterHit.cowHealth})")
			check(afterHit.cowPoisonAmplifier == 1, "cow got Poison II from the thrown spear (amplifier ${afterHit.cowPoisonAmplifier})")
			
			// 3. Flight look: a spear drifting slowly across the view (no gravity) so it can be seen up close.
			clearEntities()
			tp(0f, 0f)
			ctx.waitTicks(40) // let the cow's death puff fade
			server.runOnServer<RuntimeException> { s ->
				val level = s.overworld()
				for ((dy, vy) in listOf(0.0 to 0.0, 1.2 to 0.012)) {
					val spear = ThrownCactusSpear(EntityTypes.CACTUS_SPEAR, level)
					spear.setPos(x + 1.5, y + 1.2 + dy, z + 3.5)
					spear.isNoGravity = true
					spear.deltaMovement = Vec3(-0.02, vy, 0.0)
					level.addFreshEntity(spear)
				}
			}
			ctx.waitTicks(25)
			shot(ctx, "12_inflight_closeup_cactus_spear")
			cmd("kill @e[type=more-tools:cactus_spear]")
			
			// A real throw, first person, one screenshot per tick of the flight.
			giveSpear()
			tp(0f, -10f)
			ctx.waitTicks(30)
			ctx.input.holdKey { it.keyUse }
			ctx.waitTicks(15)
			ctx.input.releaseKey { it.keyUse }
			for (t in 1..4) {
				ctx.waitTick()
				shot(ctx, "13_real_throw_in_flight_tick_" + t)
			}
			ctx.waitTicks(60)
			val afterSkyThrow = state(server)
			check(afterSkyThrow.spears == 0 && afterSkyThrow.droppedSpears == 0, "spear thrown upwards broke on landing and left nothing (state $afterSkyThrow)")
			
			// 4. Throw into the ground with nothing to hit: it must break on landing.
			giveSpear()
			tp(0f, 35f)
			ctx.waitTicks(30)
			ctx.input.holdKey { it.keyUse }
			ctx.waitTicks(15)
			ctx.input.releaseKey { it.keyUse }
			ctx.waitTick()
			shot(ctx, "15_miss_right_after_throw")
			ctx.waitTicks(30)
			shot(ctx, "16_miss_after_landing_nothing_left")
			val afterMiss = state(server)
			log.info("after miss: {}", afterMiss)
			check(afterMiss.spearsInInventory == 0, "miss: throw took the spear out of the inventory")
			check(afterMiss.spears == 0, "miss: spear entity is gone after landing")
			check(afterMiss.droppedSpears == 0, "miss: nothing to pick up after landing")
			
			// 5. Left-click jab on a 200 HP cow 3 blocks ahead: 50 damage, Poison II, the spear breaks.
			clearEntities()
			summonSturdyCow(3.0)
			giveSpear()
			tp(0f, 17f)
			ctx.waitTicks(40)
			ctx.input.pressKey { it.keyAttack }
			ctx.waitTicks(2)
			shot(ctx, "17_melee_jab_spear_breaks")
			ctx.waitTicks(10)
			shot(ctx, "18_after_melee_cow_poisoned")
			val afterMelee = state(server)
			log.info("after melee: {}", afterMelee)
			check(afterMelee.spearsInInventory == 0, "melee jab broke the spear")
			check(afterMelee.droppedSpears == 0, "melee: nothing dropped")
			check(afterMelee.cowHealth != null && afterMelee.cowHealth in 145f..150f, "melee jab did 50 damage (health ${afterMelee.cowHealth})")
			check(afterMelee.cowPoisonAmplifier == 1, "melee jab gave Poison II (amplifier ${afterMelee.cowPoisonAmplifier})")
		}
		
		if (failures.isNotEmpty()) throw AssertionError("Cactus spear client test failures:\n" + failures.joinToString("\n"))
		log.info("Cactus spear client test: all checks passed")
	}
}
