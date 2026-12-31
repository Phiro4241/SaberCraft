package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.DockKit.AIR;
import static com.phiro.sabercraft.planet.area.town.DockKit.NOTHING;

import java.util.HashSet;
import java.util.Set;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Loose;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.area.tech.TechKit;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Phase 34: what changes in this half of the town. Each method is one overlay's content (public so that the preview can show it:
 * {@code --sample town com.phiro.sabercraft.planet.area.town.DockChanges#water}).
 */
public final class DockChanges {
	private DockChanges() {
	}

	static void build(Canvas c) {
		c.overlay("town.quay.lamp.lit", () -> lampLit(c));
		c.overlay("town.lamps.out", () -> lampsOut(c));
		c.overlay("town.checkpoint.gone", () -> checkpointGone(c));
		c.overlay("town.barricades", () -> barricades(c));
		// (What the harbour office plans on before the ninth mission.)
		c.overlay("town.office.plan", () -> c.prop("plan_table", 323.0, 86, 254.1, 0.0F, 0));
		c.overlay("town.damaged", () -> damaged(c));
		c.overlay("town.water", () -> water(c));
		c.overlay("town.festive", () -> festive(c));
		c.overlay("town.cups", () -> c.prop("cup_row", QuayEdge.LAMP_X, QuayEdge.LAMP_Y - 1.5, QuayEdge.LAMP_Z + 2.25, 0.0F, 0));
		c.overlay("town.dock.shut", () -> shut(c));
	}

	/** {@code town.quay.lamp.lit}: the great lamp burns. */
	public static void lampLit(Canvas c) {
		int y = QuayEdge.LAMP_Y + 7;
		c.set(344, y, 264, NOTHING);
		c.prop("quay_lamp_head_lit", QuayEdge.LAMP_X, QuayEdge.LAMP_Y + 7.3, QuayEdge.LAMP_Z, -90.0F, 0);

		for (int[] at : new int[][] {{342, y, 264}, {346, y, 264}, {344, y, 262}, {344, y, 266}, {344, y + 3, 264}, {341, 88, 264}, {348, 88, 264}, {344, 88, 261}, {344, 88, 268}}) {
			if (c.isAir(at[0], at[1], at[2])) {
				c.set(at[0], at[1], at[2], Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 15));
			}
		}

		// Its light goes along the whole mole to the promenade.
		Building.light(c, 335, 88, 264, 14);
		Building.light(c, 330, 88, 264, 12);
		Building.light(c, 325, 89, 264, 11);
	}

	/** {@code town.lamps.out}: every lamp outdoors is dead. */
	public static void lampsOut(Canvas c) {
		DockLamps.out(c);
	}

	/** {@code town.checkpoint.gone}: the Empire's things are carried off; somebody has begun to sweep. */
	public static void checkpointGone(Canvas c) {
		int y = 86;
		DockKit.sweep(c, 294, y, 236, 297, y + 1, 240);
		DockKit.sweep(c, 299, y, 240, 300, y + 4, 243);
		DockKit.sweep(c, 298, y, 242, 298, y + 3, 243);
		DockKit.sweep(c, 291, y, 233, 291, y + 2, 233);
		DockKit.sweep(c, 298, 92, 241, 298, 94, 241);
		DockKit.sweep(c, 293, y, 231, 296, y + 3, 234);
		c.fill(297, y, 230, 297, y + 3, 234, (x, yy, z) -> z >= 232 && z <= 233 && (yy == y + 1 || yy == y + 2) ? null : OsmaraBlocks.QUAY_BLOCK.state());
		c.fill(293, y - 1, 231, 296, y - 1, 234, OsmaraBlocks.QUAY);
		c.set(294, y + 4, 232, OsmaraBlocks.QUAY_BLOCK);
		c.set(295, y + 2, 235, OsmaraBlocks.QUAY.full());
		c.prop("harbour_book", 294.0, y, 232.2, -90.0F, 1);
		c.prop("chair_wood", 295.6, y, 232.8, 70.0F, 0);
		c.prop("bucket", 296.2, y, 234.2, 0.0F, 0);
		c.prop("broom", 296.5, y, 233.5, 90.0F, 0);
		c.prop("crate_open", 293.6, y, 234.3, 90.0F, 4);
		Building.lamp(c, "lantern", 296.3, y, 231.6, 0.0F, 1);
		c.prop("drawings", 298.5, y + 1.2, 231.4, -90.0F, 3);
		Building.join(c, 291, y, 229, 300, y + 5, 243);
	}

	/** {@code town.barricades}: the gate and the head of the slip are closed with whatever could be carried, a way of one block left. */
	public static void barricades(Canvas c) {
		int y = 86;
		// 3: before the gate's passage.
		c.prop("handcart", 299.8, y, 236.7, 80.0F, 1);
		c.prop("sacks", 299.7, y, 238.2, 90.0F, 0);
		c.prop("sacks", 299.8, y + 0.45, 238.1, 84.0F, 1);
		c.prop("crate_stack", 299.6, y, 234.6, 95.0F, 0);
		c.prop("barrel", 298.55, y, 236.3, 0.0F, 1);
		// 4: at the head of the slip, beside the boat on it (what stands there leaves the line of Bo's net free, x 310.2).
		c.prop("crate_stack", 311.7, c.ground(311.7, 282.3), 282.3, 86.0F, 1);
		c.prop("cargo_pallet", 311.6, c.ground(311.6, 281.2), 281.2, 98.0F, 1);
		c.prop("sacks", 309.0, y, 280.2, 90.0F, 2);
		c.prop("crab_pots", 308.9, y, 281.2, -90.0F, 2);
		c.fill(312, y - 2, 281, 312, y, 283, (x, yy, z) -> c.isAir(x, yy, z) && z % 2 != 0 ? OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState() : null);
		// Along the plaza, towards the mole.
		c.prop("container", 322.0, y, 261.3, 95.0F, 1);
		c.prop("anchor_big", 323.8, y, 267.6, 10.0F, 1);
		c.prop("table_plank", 324.8, y, 265.8, 88.0F, 0);
		c.prop("sacks", 323.6, y, 263.0, 5.0F, 1);

		for (double[] at : new double[][] {{308.6, 278.4}, {321.0, 266.8}, {300.8, 240.6}}) {
			Building.lamp(c, "campfire", at[0], y, at[1], 0.0F, 1);
		}

		c.prop("gas_bottles", 308.0, y, 281.0, 90.0F, 1);
		c.prop("practice_rack", 307.6, y, 277.0, 90.0F, 1);
		Building.join(c, 306, y - 1, 275, 313, y + 2, 283);
	}

	/** {@code town.damaged}: after the attack: the container has come down on the street, holes in walls and roofs, soot, things half burnt. */
	public static void damaged(Canvas c) {
		// The crane's load.
		DockKit.sweep(c, 303, 90, 239, 308, 97, 246);
		c.prop("container", 306.4, 85.6, 245.6, 58.0F, 5);
		c.prop("rubble_big", 303.4, 86, 246.6, 20.0F, 2);
		c.prop("rubble", 309.6, 86, 246.9, 70.0F, 5);
		// A hole in the dock's wall, one in the gate's roof, one in the workshop.
		crater(c, 292.5, 88.5, 226.0, 2.3);
		crater(c, 296.5, 96.5, 233.0, 2.6);
		Loose.clear(c, 289, 88, 226, 304, 104, 240, true, AIR);
		crater(c, 315.4, 88.0, 252.4, 1.7);
		crater(c, 326.6, 91.5, 257.0, 2.2);
		crater(c, 312.5, 88.6, 268.6, 1.8);
		crater(c, 313.6, 91.4, 259.2, 1.9);
		// (What hung on the wall of the dock's office.)
		c.set(289, 88, 226, NOTHING);
		c.prop("rubble_big", 294.8, 86, 226.4, 0.0F, 1);
		c.prop("rubble", 317.2, 86, 252.4, 0.0F, 9);
		c.prop("rubble_big", 324.0, 86, 260.0, 60.0F, 7);
		c.prop("rubble", 314.0, 86, 268.4, 0.0F, 3);

		// Soot on the quay.
		for (int x = 306; x <= 331; x++) {
			for (int z = 243; z <= 298; z++) {
				if (OsmaraBlocks.cubeOf(c.get(x, 85, z)) != null && c.open(x, 86, z) && DockKit.NOISE.fbm(x + 9, z + 31, 5.0, 2) > 0.46) {
					c.set(x, 85, z, Noise.hash(x, 85, z, 41) < 0.6F ? OsmaraBlocks.SHELFSTONE_DARK : OsmaraBlocks.COBBLES_WET);
				}
			}
		}

		c.prop("tarp_heap", 319.8, 86, 268.4, 40.0F, 1);
		c.prop("boat_row_broken", 317.4, 86, 262.0, 100.0F, 1);
		c.prop("scrap_heap", 327.8, 86, 293.4, 0.0F, 4);
		c.prop("campfire", 318.8, 86, 269.8, 0.0F, 1);
		Building.light(c, 319, 87, 270, 10);
		c.prop("shell_big", 344.0, c.ground(344.0, 288.0), 288.0, 40.0F, 1);
		c.prop("scrap_heap", 339.0, 80, 214.0, 0.0F, 8);
		Building.join(c, 291, 80, 222, 328, 100, 270);
	}

	private static void crater(Canvas c, double cx, double cy, double cz, double r) {
		int n = (int) Math.ceil(r) + 1;

		for (int x = (int) cx - n; x <= cx + n; x++) {
			for (int y = (int) cy - n; y <= cy + n; y++) {
				for (int z = (int) cz - n; z <= cz + n; z++) {
					double d = Math.sqrt((x + 0.5 - cx) * (x + 0.5 - cx) + (y + 0.5 - cy) * (y + 0.5 - cy) + (z + 0.5 - cz) * (z + 0.5 - cz)) + (Noise.hash(x, y, z, 42) - 0.5) * 0.9;

					if (y < 86 || c.isAir(x, y, z)) {
						continue;
					}

					if (d < r) {
						c.set(x, y, z, AIR);
					} else if (d < r + 0.9 && !c.open(x, y, z)) {
						c.set(x, y, z, Noise.hash(x, y, z, 43) < 0.5F ? OsmaraBlocks.SHELFSTONE_DARK.state() : Blocks.CRACKED_NETHER_BRICKS.defaultBlockState());
					}
				}
			}
		}
	}

	/** {@code town.water}: a hand of water: round the pad in the dock, in hollows of the slip's foot, in pools on the sea floor. */
	public static void water(Canvas c) {
		Set<Long> dry = dry(c);
		// By its edge a little chair somebody has whittled.
		c.prop("chair_little", 312.55, 80, 222.1, 90.0F, 3);

		for (int x = 306; x <= 343; x++) {
			for (int z = 209; z <= 239; z++) {
				double d = Math.hypot(x + 0.5 - DockYard.PAD_X, z + 0.5 - DockYard.PAD_Z);

				if (d > 12.6 && !(x < 313 && z > 224) && !(x < 314 && z > 232)) {
					shallow(c, dry, x, 79, z);
				}
			}
		}

		for (int x = 331; x <= 351; x++) {
			for (int z = 210; z <= 298; z++) {
				int y = c.top(x, z, 72);

				if (y < 72 && y > 55 && DockKit.NOISE.fbm(x * 1.0, z * 1.0, 7.0, 2) > 0.02) {
					shallow(c, dry, x, y, z);
				}
			}
		}
	}

	/** {@code town.water}, beyond the town: wide shallow sheets of it on the level places before the quays. */
	public static void sea(Canvas c) {
		Set<Long> dry = dry(c);

		for (int x = 353; x <= 428; x++) {
			for (int z = 204; z <= 420; z++) {
				if (x < 373 && z > 321) {
					continue;
				}

				int y = c.top(x, z, 72);

				if (y < 72 && y > 50 && DockKit.NOISE.fbm(x * 1.0, z * 1.0, 11.0, 2) > (z > 262 && z < 324 ? -0.34 : -0.06)) {
					shallow(c, dry, x, y, z);
				}
			}
		}
	}

	/**
	 * The cells whose ground stays dry, because something stands or is painted on it that would lie on the water otherwise: a trolley,
	 * an arrow. (What is large goes down into it.)
	 */
	private static Set<Long> dry(Canvas c) {
		Set<Long> dry = new HashSet<>();

		for (OsmaraMap.Prop p : c.props()) {
			double[] room = TechKit.room(p);

			if (room == null || Math.min(room[3] - room[0], room[5] - room[2]) > 3.5 || Math.abs(p.y() - Math.rint(p.y())) > 0.15) {
				continue;
			}

			for (int x = (int) Math.floor(room[0] - 0.2); x <= room[3] + 0.2; x++) {
				for (int z = (int) Math.floor(room[2] - 0.2); z <= room[5] + 0.2; z++) {
					dry.add(BlockPos.asLong(x, (int) Math.rint(p.y()) - 1, z));
				}
			}
		}

		// (A lit crate and a trolley, which come with the town's technology once all this is built.)
		for (int[] at : new int[][] {{340, 233}, {341, 233}, {340, 234}, {341, 234}, {316, 236}, {317, 236}, {318, 236}, {316, 237}, {317, 237}, {318, 237}}) {
			dry.add(BlockPos.asLong(at[0], 79, at[1]));
		}

		return dry;
	}

	/** Water a hand deep instead of the ground's topmost block, where all round it is solid (the water never runs). */
	private static void shallow(Canvas c, Set<Long> dry, int x, int y, int z) {
		BlockState wet = OsmaraBlocks.QUAY.slab().setValue(BlockStateProperties.WATERLOGGED, true);

		if (dry.contains(BlockPos.asLong(x, y, z)) || OsmaraBlocks.cubeOf(c.get(x, y, z)) == null && c.get(x, y, z) != OsmaraBlocks.QUAY.full() || c.open(x, y - 1, z) || !c.open(x, y + 1, z)) {
			return;
		}

		// What evens the ground out up to the next step looks like what is under it: it would be snow on water.
		BlockState over = c.get(x, y + 1, z);
		boolean film = over.is(Blocks.SNOW);

		if (film && over.getValue(BlockStateProperties.LAYERS) > 5) {
			return;
		}

		for (Direction side : Direction.Plane.HORIZONTAL) {
			BlockState beside = c.get(x + side.getStepX(), y, z + side.getStepZ());

			if (c.open(x + side.getStepX(), y, z + side.getStepZ()) && beside != wet) {
				return;
			}
		}

		c.set(x, y, z, wet);

		if (film) {
			c.set(x, y + 1, z, NOTHING);
		}
	}

	/** {@code town.festive}: strings of lamps from the masts to the mole, cloth, a long table by the edge. */
	public static void festive(Canvas c) {
		double y = 86;
		Building.lights(c, 320.02, 91.0, 259.0, 325.0, 89.6, 268.8, 1, 12);
		Building.lights(c, 325.0, 89.6, 260.8, 344.5, 94.6, 264.5, 2, 12);
		Building.lights(c, 325.0, 89.6, 268.8, 344.5, 94.6, 264.5, 1, 12);
		Building.lights(c, 313.0, 90.0, 268.0, 325.0, 89.6, 268.8, 2, 12);
		Building.lights(c, 316.5, 90.4, 256.0, 319.6, 91.0, 256.0, 1, 11);
		Building.lights(c, 330.0, 89.6, 284.8, 322.5, 90.0, 292.0, 2, 12);
		Building.pole(c, 322.5, 90.0, 292.0);
		Building.pole(c, 306.4, 90.0, 229.0);
		Building.pole(c, 330.0, 88.4, 261.4);
		Building.span(c, "span_flags", 298.4, 94.0, 238.5, 306.4, 90.0, 229.0, 2);
		Building.span(c, "span_flags", 298.4, 94.0, 241.5, 312.0, 90.6, 249.6, 5);
		Building.span(c, "span_flags", 320.02, 91.4, 257.6, 330.0, 88.4, 261.4, 8);
		c.prop("table_long", 317.6, y, 263.3, 0.0F, 1);
		c.prop("table_long", 320.3, y, 263.4, 2.0F, 2);
		c.prop("table_long", 317.6, y, 266.8, -3.0F, 3);

		for (int i = 0; i < 3; i++) {
			double x = i == 2 ? 317.6 : 317.6 + i * 2.7;
			double z = i == 2 ? 266.8 : 263.35;
			c.prop("bench_wood", x, y, z + 0.95, 0.0F, i);
			c.prop("bench_wood", x, y, z - 0.95, 180.0F, i + 1);
			c.prop("plates", x - 0.8, y + 0.76, z, 0.0F, i);
			c.prop("meal", x - 0.1, y + 0.76, z + 0.15, 0.0F, i);
			c.prop("bread", x + 0.6, y + 0.76, z, 30.0F, i);
			Building.lamp(c, "candles", x + 1.0, y + 0.76, z, 0.0F, 1);
		}

		c.prop("stage_set", 312.4, y, 262.0, -75.0F, 2);
		Building.light(c, 314, 87, 262, 11);
		c.prop("barrel", 315.8, y, 259.0, 0.0F, 0);
		c.prop("banner", 316.5, 89.4, 251.5, -90.0F, 6);
		c.prop("banner", 316.5, 89.4, 255.0, -90.0F, 9);
	}

	/** {@code town.dock.shut}: both leaves of the sea gate closed (nobody has seen that since the water went). */
	public static void shut(Canvas c) {
		c.clear(343, DockBasin.FLOOR, 203, 346, 91, 236);
		DockBasin.gates(c, true);
		// (The cables on the leaf that has run out of its recess.)
		c.set(342, 83, 205, NOTHING);
		c.set(342, 83, 208, NOTHING);
	}
}
