package ir.mmd.mcdev.moretools.test.client

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions
import net.minecraft.client.CameraType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import org.slf4j.LoggerFactory
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Visual check of the chainmail horse/nautilus/wolf armor in a real client: each mob (NoAI) is photographed
 * from eight directions around it plus a high angle, with the HUD hidden and the player in spectator mode.
 * Also takes comparison shots: next to vanilla chainmail and iron armor, and against an open-mesh preview
 * texture (a test-only equipment asset in src/gametest/resources, not shipped in the mod).
 * Run: ./gradlew runClientGameTest under a display (xvfb-run); screenshots go to build/run/clientGameTest/screenshots.
 */
@Suppress("unused")
class ChainmailMobArmorClientGameTest : FabricClientGameTest {
	private val log = LoggerFactory.getLogger("more-tools-test")
	
	private fun shot(ctx: ClientGameTestContext, name: String) {
		val path = ctx.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix().withSize(1600, 1200))
		log.info("SCREENSHOT {} -> {}", name, path)
	}
	
	/** Angle 0 = in front of a mob facing south (+z); positive angles go round to the mob's left (+x). */
	private val angles = listOf(
		"1_front" to 0.0, "2_front_left_3q" to 45.0, "3_left" to 90.0, "4_back_left_3q" to 135.0,
		"5_back" to 180.0, "6_back_right_3q" to 225.0, "7_right" to 270.0, "8_front_right_3q" to 315.0,
	)
	
	/** Body-armor item NBT, optionally rendered with another equipment asset. */
	private fun armor(item: String, asset: String? = null): String =
		if (asset == null) """{id:"$item",count:1}"""
		else """{id:"$item",count:1,components:{"minecraft:equippable":{slot:"body",asset_id:"$asset"}}}"""
	
	override fun runTest(ctx: ClientGameTestContext) {
		ctx.worldBuilder().create().use { sp ->
			val server = sp.server
			sp.connection.waitForChunksRender()
			val base = server.computeOnServer<Vec3, RuntimeException> { it.playerList.players[0].position() }
			val x = Math.floor(base.x) + 0.5
			val y = Math.floor(base.y)
			val z = Math.floor(base.z) + 0.5
			fun cmd(command: String) = server.runCommand(command)
			fun f(d: Double) = String.format(Locale.ROOT, "%.3f", d)
			
			/** Puts the camera (the eyes) at (ex, ey, ez) looking at (tx, ty, tz). "tp ... facing" aims from the feet of a console source, so compute the angles here. */
			fun look(ex: Double, ey: Double, ez: Double, tx: Double, ty: Double, tz: Double) {
				val dx = tx - ex; val dy = ty - ey; val dz = tz - ez
				val yaw = Math.toDegrees(atan2(-dx, dz))
				val pitch = Math.toDegrees(-atan2(dy, hypot(dx, dz)))
				cmd("tp @a ${f(ex)} ${f(ey - 1.62)} ${f(ez)} ${f(yaw)} ${f(pitch)}")
			}
			
			/** Removes every non-player entity without death particles. */
			fun clear() {
				server.runOnServer<RuntimeException> { s -> s.overworld().allEntities.filter { it !is Player }.forEach { it.discard() } }
				ctx.waitTicks(5)
			}
			
			/** Orbits the camera round (cx, cy, cz) at [dist], [eyeUp] above the look-at point, then one high-angle shot. */
			fun orbit(prefix: String, cx: Double, cy: Double, cz: Double, dist: Double, eyeUp: Double) {
				for ((label, deg) in angles) {
					val a = Math.toRadians(deg)
					look(cx + sin(a) * dist, cy + eyeUp, cz + cos(a) * dist, cx, cy, cz)
					cmd("time set noon")
					ctx.waitTicks(20)
					shot(ctx, prefix + "_" + label)
				}
				val a = Math.toRadians(30.0)
				look(cx + sin(a) * dist * 0.75, cy + dist * 0.85, cz + cos(a) * dist * 0.75, cx, cy, cz)
				ctx.waitTicks(20)
				shot(ctx, prefix + "_9_top_3q")
			}
			
			ctx.runOnClient<RuntimeException> {
				if (!it.gui.hud.isHidden) it.gui.hud.toggle() // F1
				it.options.cameraType = CameraType.FIRST_PERSON
				it.options.fov().set(55)
			}
			cmd("gamemode spectator @a")
			cmd("difficulty peaceful")
			cmd("time set noon")
			cmd("weather clear")
			clear()
			val xi = x.toInt(); val yi = y.toInt(); val zi = z.toInt()
			cmd("fill ${xi - 14} $yi ${zi - 14} ${xi + 14} ${yi + 10} ${zi + 14} air")
			cmd("fill ${xi - 14} ${yi - 1} ${zi - 14} ${xi + 14} ${yi - 1} ${zi + 14} grass_block")
			ctx.waitTicks(20)
			val mob = "NoAI:1b,Invulnerable:1b,PersistenceRequired:1b"
			
			// 1. Horse (brown).
			cmd("summon minecraft:horse $x $y $z {$mob,Rotation:[0f,0f],Variant:3,Tame:1b,equipment:{body:${armor("more-tools:chainmail_horse_armor")}}}")
			ctx.waitTicks(10)
			orbit("horse", x, y + 1.15, z, 3.9, 0.55)
			clear()
			
			// 2. Wolf: pale (the default variant) and black.
			for ((prefix, variant) in listOf("wolf" to "minecraft:pale", "wolf_black" to "minecraft:black")) {
				cmd("summon minecraft:wolf $x $y $z {$mob,Rotation:[0f,0f],variant:\"$variant\",equipment:{body:${armor("more-tools:chainmail_wolf_armor")}}}")
				ctx.waitTicks(10)
				orbit(prefix, x, y + 0.55, z, 1.9, 0.35)
				clear()
			}
			
			// 3. Nautilus in a clear glass-walled pool, camera in the water with night vision. The model's head points to -z at yaw 0, hence 180.
			cmd("fill ${xi - 6} ${yi - 1} ${zi - 6} ${xi + 6} ${yi + 6} ${zi + 6} glass")
			cmd("fill ${xi - 5} $yi ${zi - 5} ${xi + 5} ${yi + 6} ${zi + 5} water")
			cmd("fill ${xi - 5} ${yi - 1} ${zi - 5} ${xi + 5} ${yi - 1} ${zi + 5} sand")
			cmd("effect give @a minecraft:night_vision infinite 0 true")
			ctx.waitTicks(20)
			cmd("summon minecraft:nautilus $x ${y + 2.0} $z {$mob,Rotation:[180f,0f],equipment:{body:${armor("more-tools:chainmail_nautilus_armor")}}}")
			ctx.waitTicks(10)
			orbit("nautilus", x, y + 2.5, z, 3.0, 0.5)
			clear()
			
			// ... and out of the water, floating, for an unobstructed look.
			cmd("fill ${xi - 6} ${yi - 1} ${zi - 6} ${xi + 6} ${yi + 6} ${zi + 6} air")
			cmd("fill ${xi - 6} ${yi - 1} ${zi - 6} ${xi + 6} ${yi - 1} ${zi + 6} grass_block")
			cmd("effect clear @a")
			ctx.waitTicks(20)
			cmd("summon minecraft:nautilus $x ${y + 1.0} $z {$mob,NoGravity:1b,Rotation:[180f,0f],equipment:{body:${armor("more-tools:chainmail_nautilus_armor")}}}")
			ctx.waitTicks(10)
			orbit("nautilus_air", x, y + 1.5, z, 3.0, 0.5)
			clear()
			
			// 4. Family look: vanilla chainmail on an armor stand next to the three, and the vanilla iron versions for comparison.
			cmd("summon minecraft:armor_stand ${x - 4.0} $y $z {Rotation:[20f,0f],equipment:{head:{id:\"minecraft:chainmail_helmet\",count:1},chest:{id:\"minecraft:chainmail_chestplate\",count:1},legs:{id:\"minecraft:chainmail_leggings\",count:1},feet:{id:\"minecraft:chainmail_boots\",count:1}}}")
			cmd("summon minecraft:horse ${x - 1.6} $y ${z - 0.5} {$mob,Rotation:[25f,0f],Variant:3,Tame:1b,equipment:{body:${armor("more-tools:chainmail_horse_armor")}}}")
			cmd("summon minecraft:wolf ${x + 0.6} $y ${z + 1.0} {$mob,Rotation:[20f,0f],equipment:{body:${armor("more-tools:chainmail_wolf_armor")}}}")
			cmd("summon minecraft:nautilus ${x + 2.6} ${y + 0.7} $z {$mob,NoGravity:1b,Rotation:[200f,0f],equipment:{body:${armor("more-tools:chainmail_nautilus_armor")}}}")
			ctx.waitTicks(10)
			look(x - 0.6, y + 2.0, z + 7.0, x - 0.6, y + 0.9, z)
			ctx.waitTicks(25)
			shot(ctx, "family_with_vanilla_chainmail")
			clear()
			cmd("summon minecraft:horse ${x - 3.2} $y ${z - 0.5} {$mob,Rotation:[25f,0f],Variant:3,Tame:1b,equipment:{body:${armor("minecraft:iron_horse_armor")}}}")
			cmd("summon minecraft:horse ${x - 0.2} $y ${z - 0.5} {$mob,Rotation:[25f,0f],Variant:3,Tame:1b,equipment:{body:${armor("more-tools:chainmail_horse_armor")}}}")
			cmd("summon minecraft:nautilus ${x + 2.2} ${y + 0.7} ${z + 0.4} {$mob,NoGravity:1b,Rotation:[200f,0f],equipment:{body:${armor("minecraft:iron_nautilus_armor")}}}")
			cmd("summon minecraft:nautilus ${x + 4.6} ${y + 0.7} ${z + 0.4} {$mob,NoGravity:1b,Rotation:[200f,0f],equipment:{body:${armor("more-tools:chainmail_nautilus_armor")}}}")
			cmd("summon minecraft:wolf ${x + 6.4} $y ${z + 1.0} {$mob,Rotation:[20f,0f],equipment:{body:${armor("more-tools:iron_wolf_armor")}}}")
			cmd("summon minecraft:wolf ${x + 7.6} $y ${z + 1.0} {$mob,Rotation:[20f,0f],equipment:{body:${armor("more-tools:chainmail_wolf_armor")}}}")
			ctx.waitTicks(10)
			look(x + 2.2, y + 2.2, z + 8.5, x + 2.2, y + 0.9, z)
			ctx.waitTicks(25)
			shot(ctx, "compare_iron_vs_chainmail")
			clear()
			
			// 5. Design option: the shipped (dark-backed) mail vs an open-mesh preview where the gaps show the mob.
			val preview = "more-tools:chainmail_open_mesh_preview"
			for ((i, asset) in listOf(null, preview).withIndex()) {
				val vx = x - 1.8 + i * 3.6
				cmd("summon minecraft:horse $vx $y ${z - 2.0} {$mob,Rotation:[60f,0f],Variant:3,Tame:1b,equipment:{body:${armor("more-tools:chainmail_horse_armor", asset)}}}")
				cmd("summon minecraft:wolf ${vx - 0.7} $y ${z + 0.8} {$mob,Rotation:[40f,0f],equipment:{body:${armor("more-tools:chainmail_wolf_armor", asset)}}}")
				cmd("summon minecraft:wolf ${vx + 0.7} $y ${z + 0.8} {$mob,Rotation:[40f,0f],variant:\"minecraft:black\",equipment:{body:${armor("more-tools:chainmail_wolf_armor", asset)}}}")
			}
			ctx.waitTicks(10)
			look(x, y + 2.2, z + 6.5, x, y + 0.8, z - 0.4)
			ctx.waitTicks(25)
			shot(ctx, "option_backed_left_vs_open_mesh_right")
			clear()
		}
		log.info("Chainmail mob armor client test: screenshots taken")
	}
}
