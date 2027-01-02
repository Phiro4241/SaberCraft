package com.phiro.sabercraft.planet.area.dusk;

import static com.phiro.sabercraft.planet.area.dusk.Plans.DECK;
import static com.phiro.sabercraft.planet.area.dusk.Plans.GROUND;
import static com.phiro.sabercraft.planet.area.dusk.Plans.X;
import static com.phiro.sabercraft.planet.area.dusk.Plans.Z;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.dusk.Soft.Plan;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;

/** Phase 34: outside: the crown of antennas that one sees from everywhere, the pad, the rope way up the cliff, rails, pipes and lamps on the roofs. */
final class DuskGear {
	/** How the needles lean, as the model does. */
	private static final double LEAN = Math.toRadians(11.0);
	private static final double PIECE = 8.6;

	private DuskGear() {
	}

	static void build(Canvas c) {
		crown(c);
		deck(c);
		pad(c);
		path(c);
		ropeWay(c);
		roofs(c);
		lamps(c);
	}

	/** The swept way from the gate to the rope way and the pad: even, so that nobody has to climb. */
	private static void path(Canvas c) {
		for (int x = 655; x <= 706; x++) {
			for (int z = 100; z <= 111; z++) {
				if (!swept(x, z)) {
					continue;
				}

				if (c.land(x, z) > GROUND - 1 || c.open(x, GROUND, z)) {
					c.clear(x, GROUND, z, x, GROUND + 6, z);
				}

				for (int y = Math.min(c.land(x, z), GROUND - 2); y < GROUND; y++) {
					c.set(x, y, z, y == GROUND - 1 && Math.floorMod(x, 6) == 0 ? OsmaraBlocks.GRATING : OsmaraBlocks.FORT_CONCRETE);
				}
			}
		}
	}

	/** Where they keep the snow away. */
	static boolean swept(int x, int z) {
		return x >= 656 && x < 684 && z >= 108 && z <= 110 || x >= 683 && x <= 700 && z >= 106 && z <= 109 && (x < 695 || z < 109) || x >= 698 && x <= 705 && z >= 103 && z <= 107;
	}

	// --- The crown -----------------------------------------------------------------------------------

	private static void crown(Canvas c) {
		double r0 = 23.6;
		double y0 = 154.6;

		for (int i = 0; i < 12; i++) {
			double angle = 15.0 + i * 30.0;

			for (int k = 0; k < 6; k++) {
				double along = (k + 0.5) * PIECE;
				double r = r0 + Math.sin(LEAN) * along;
				c.prop("dusk_needle", Plans.x(angle, r), y0 + Math.cos(LEAN) * along, Plans.z(angle, r), Soft.yaw(angle), k);
			}

			// (Only the lowest piece is within reach.)
			for (double along = -0.9; along < 7.0; along++) {
				double r = r0 + Math.sin(LEAN) * (along + 0.5);
				double half = along < 0.3 ? 1.1 : 0.85;
				double y = y0 + Math.cos(LEAN) * along;
				c.solid(new AABB(Plans.x(angle, r) - half, y, Plans.z(angle, r) - half, Plans.x(angle, r) + half, y + 1.0, Plans.z(angle, r) + half));
			}
		}

		// The rings: where the needles are 28.2, 31.6 and 25 away from the middle.
		double[] radii = {28.2, 31.6, 25.0};

		for (int kind = 0; kind < 3; kind++) {
			double y = y0 + (radii[kind] - r0) / Math.tan(LEAN);

			for (int i = 0; i < 24; i++) {
				double angle = 7.5 + i * 15.0;
				c.prop("dusk_ring", Plans.x(angle, radii[kind]), y, Plans.z(angle, radii[kind]), Soft.yaw(angle), kind);
			}
		}

		double low = y0 + (25.0 - r0) / Math.tan(LEAN);
		double high = y0 + (28.2 - r0) / Math.tan(LEAN);
		double top = y0 + (31.6 - r0) / Math.tan(LEAN);

		// Wires crosswise between the rings, and to the observation room's roof.
		for (int i = 0; i < 12; i++) {
			double a = 15.0 + i * 30.0;
			double b = a + 30.0;
			Building.span(c, "span_cable", Plans.x(a, 28.2), high, Plans.z(a, 28.2), Plans.x(b, 31.6), top, Plans.z(b, 31.6), 0);

			if (i % 2 == 0) {
				Building.span(c, "span_cable", Plans.x(a, 27.6), high, Plans.z(a, 27.6), Plans.x(a, 8.0), 168.2, Plans.z(a, 8.0), 1);
			} else if (i != 7) {
				// (Not over the deck the shuttle stands on.)
				Building.span(c, "span_cable", Plans.x(a, 25.0), low, Plans.z(a, 25.0), Plans.x(a, 13.0), 164.6, Plans.z(a, 13.0), 1);
			}
		}
	}

	private static void deck(Canvas c) {
		for (int i = 0; i < 12; i++) {
			double angle = i * 30.0;

			if (i == 0 || i == 5 || i == 10) {
				c.prop("dusk_buttress", Plans.x(angle, 16.6), DECK, Plans.z(angle, 16.6), Soft.yaw(angle));
			}
		}

		// A railing at the edge (the shoulder of the drum lies outside of it).
		for (int k = 0; k < 90; k++) {
			double angle = k * 4.0;

			if (Math.abs(angle - 47.6) < 8.0) {
				continue;
			}

			int x = (int) Math.floor(Plans.x(angle, 19.7));
			int z = (int) Math.floor(Plans.z(angle, 19.7));

			if (c.isAir(x, DECK, z) && !c.isAir(x, DECK - 1, z)) {
				c.set(x, DECK, z, Blocks.IRON_BARS);
			}
		}

		c.prop("dish", Plans.x(110.0, 16.5), DECK, Plans.z(110.0, 16.5), Soft.yaw(110.0));
		c.prop("air_unit", Plans.x(200.0, 16.4), DECK, Plans.z(200.0, 16.4), Soft.yaw(200.0), 1);
		c.prop("air_unit", Plans.x(285.0, 16.4), DECK, Plans.z(285.0, 16.4), Soft.yaw(285.0), 0);
	}

	// --- The pad -------------------------------------------------------------------------------------

	private static void pad(Canvas c) {
		Plan pad = Plans.PAD;
		Soft.fill(c, pad, 137, 139, (x, y, z) -> {
			double r = Math.hypot(x + 0.5 - 712.0, z + 0.5 - 99.0);
			return y < 139 ? r > 10.0 ? OsmaraBlocks.IMP_PANEL_DARK.state() : OsmaraBlocks.FORT_CONCRETE.state() : (r > 10.0 ? OsmaraBlocks.IMP_HAZARD : r > 6.6 && r < 7.6 ? OsmaraBlocks.IMP_LIGHT
					: r < 6.6 ? OsmaraBlocks.DECK_PLATE : OsmaraBlocks.FORT_CONCRETE).state();
		});

		// Legs down to the rock, braces between them.
		for (int i = 0; i < 8; i++) {
			double a = Math.toRadians(22.5 + i * 45.0);
			int x = (int) Math.floor(712.0 + Math.cos(a) * 8.6);
			int z = (int) Math.floor(99.0 + Math.sin(a) * 8.6);

			for (int px = x; px <= x + 1; px++) {
				for (int pz = z; pz <= z + 1; pz++) {
					for (int y = 136; y > c.land(px, pz) - 2; y--) {
						c.set(px, y, pz, OsmaraBlocks.FORT_CONCRETE);
					}
				}
			}

			c.line(712.0 + Math.cos(a) * 8.6, 129.0, 99.0 + Math.sin(a) * 8.6, 712.0 + Math.cos(a) * 3.0, 136.5, 99.0 + Math.sin(a) * 3.0, 0.7, (px, py, pz) -> c.isAir(px, py, pz) ? OsmaraBlocks.STEEL.full()
					: null);
		}

		for (int i = 0; i < 10; i++) {
			double a = 36.0 * i + 9.0;

			if (a > 220.0 && a < 320.0) {
				continue;
			}

			Building.lamp(c, "landing_light", Soft.px(712.0, a, 10.4), GROUND, Soft.pz(99.0, a, 10.4), Soft.yaw(a + 180.0));
		}

		c.prop("pad_number", 712.0, GROUND, 103.6, 180.0F, 2);
	}

	// --- The rope way --------------------------------------------------------------------------------

	/** The feet's height at the foot of the cliff, where the cabin waits. */
	static int low(Canvas c) {
		return c.land(688, 128) + 1;
	}

	private static void ropeWay(Canvas c) {
		int low = low(c);
		// Below: a small landing among the rocks.
		Plan foot = Plan.cells(684, 125, 693, 133, 3);
		Soft.each(foot, (x, z, d) -> {
			c.clear(x, low, z, x, low + 9, z);

			for (int y = Math.min(c.land(x, z), low) - 1; y < low; y++) {
				c.set(x, y, z, y == low - 1 ? OsmaraBlocks.FORT_CONCRETE : OsmaraBlocks.SHELFSTONE_DARK);
			}
		});
		c.prop("dusk_pulley", 688.5, low, 131.6, 180.0F);
		c.prop("dusk_cabin", 688.5, low, 128.6, 90.0F);
		Building.lamp(c, "landing_post", 685.2, low, 131.6, 0.0F);
		c.prop("dusk_crate", 692.0, low, 127.4, 80.0F, 1);
		c.prop("dusk_crate", 692.2, low, 129.4, 95.0F, 2);
		// Above: a platform over the edge, on struts, a slot in it for the cabin.
		c.fill(683, 137, 108, 694, 138, 117, (x, y, z) -> z >= 113 && x >= 687 && x <= 690 ? null : (y == 138 ? OsmaraBlocks.FORT_CONCRETE : OsmaraBlocks.IMP_PANEL_DARK).state());
		c.fill(683, 139, 108, 694, 139, 117, (x, y, z) -> (x == 683 || x == 694 || z == 117 || z >= 112 && x >= 686 && x <= 691 ? OsmaraBlocks.IMP_HAZARD : OsmaraBlocks.DECK_PLATE).state());
		c.clear(683, GROUND, 108, 694, GROUND + 7, 118);
		c.clear(687, 134, 113, 690, 139, 118);

		for (int x : new int[] {683, 694}) {
			c.line(x + 0.5, 136.5, 117.0, x + 0.5, 127.0, 111.0, 0.7, (px, py, pz) -> OsmaraBlocks.STEEL.full());
			c.set(x, 136, 112, OsmaraBlocks.STEEL.full());
			Building.railing(c, Blocks.IRON_BARS.defaultBlockState(), 0.0, new int[] {x, GROUND, 109}, new int[] {x, GROUND, 117});
		}

		Building.railing(c, Blocks.IRON_BARS.defaultBlockState(), 0.0, new int[] {683, GROUND, 117}, new int[] {686, GROUND, 117});
		Building.railing(c, Blocks.IRON_BARS.defaultBlockState(), 0.0, new int[] {691, GROUND, 117}, new int[] {694, GROUND, 117});
		c.prop("dusk_pulley", 688.5, GROUND, 110.6, 0.0F);
		Building.lamp(c, "landing_post", 684.4, GROUND, 109.0, 0.0F);
		Building.lamp(c, "landing_post", 693.4, GROUND, 116.2, 0.0F);
		c.prop("dusk_terminal", 692.4, GROUND, 111.4, 90.0F);

		for (double side : new double[] {-0.1, 0.12}) {
			Building.span(c, "span_cable", 688.5 + side, 144.5, 111.0, 688.5 + side, low + 4.6, 129.0, 0);
		}
	}

	// --- Roofs and walls -----------------------------------------------------------------------------

	private static void top(Canvas c, String id, double x, double z, double yaw, int variant) {
		double y = c.ground(x, z);
		BlockState under = c.get((int) Math.floor(x), (int) y - 1, (int) Math.floor(z));
		boolean half = under.hasProperty(BlockStateProperties.SLAB_TYPE) && under.getValue(BlockStateProperties.SLAB_TYPE) == SlabType.BOTTOM;
		c.prop(id, x, half ? y - 0.5 : y, z, (float) yaw, variant);
	}

	private static void roofs(Canvas c) {
		// What opens the doors, for whoever knows how.
		c.prop("dusk_terminal", 672.6, GROUND, 108.6, 0.0F);
		c.prop("dusk_terminal", 711.4, GROUND, 37.2, -90.0F);
		top(c, "vent_roof", 626.5, 58.5, 0, 0);
		top(c, "vent_roof", 626.5, 74.5, 40, 1);
		top(c, "air_unit", 630.5, 66.5, 90, 2);
		top(c, "vent_roof", 664.5, 33.5, 0, 1);
		top(c, "dish", 673.5, 31.5, 200, 0);
		top(c, "antenna", 675.5, 28.5, 30, 1);
		top(c, "vent_roof", 712.5, 66.5, 0, 2);
		top(c, "air_unit", 709.5, 74.5, 0, 0);
		top(c, "exhaust", 718.5, 60.5, 0, 0);
		top(c, "vent_roof", 668.5, 99.5, 0, 0);
		top(c, "air_unit", 662.5, 96.5, 20, 1);
		top(c, "antenna", 689.0, 89.0, 0, 0);
		top(c, "wind_sock", 647.0, 43.0, 0, 0);
		// Pipes and cables on the outside: along the ward, up the archive, behind the laboratory.
		Building.run(c, "pipe", 7, Direction.WEST, new int[] {615, 140, 57}, new int[] {615, 145, 57}, new int[] {615, 145, 52});
		Building.run(c, "cable", 0, Direction.EAST, new int[] {727, 140, 62}, new int[] {727, 147, 62}, new int[] {727, 147, 76});
		Building.run(c, "pipe", 7, Direction.NORTH, new int[] {662, 144, 19}, new int[] {674, 144, 19}, new int[] {674, 151, 19});
		Building.run(c, "pipe", 3, Direction.NORTH, new int[] {662, 145, 19}, new int[] {675, 145, 19}, new int[] {675, 151, 19});
		c.prop("vent_wall", 664.5, 148.0, 19.5, 180.0F, 1);
		c.prop("fan_wall", 670.5, 147.0, 19.5, 180.0F, 0);
		c.prop("junction_box", 727.5, 141.0, 66.5, -90.0F, 0);
	}

	/** The same white balls of light as inside, along the ways between the houses. */
	private static void lamps(Canvas c) {
		double[][] at = {{663.4, 110.4}, {672.6, 110.4}, {657.5, 109.6}, {678.6, 109.6}, {697.8, 104.6}, {699.4, 91.0}, {650.4, 103.6}, {641.4, 101.4}, {623.6, 100.8}, {618.6, 90.6}, {612.6, 78.4}, {612.8, 62.6},
				{612.6, 46.6}, {617.8, 34.4}, {624.6, 27.6}, {631.0, 12.6}, {648.6, 11.6}, {666.4, 16.6}, {683.6, 20.6}, {700.4, 21.6}, {713.8, 36.0}, {713.8, 42.8}, {729.0, 54.6}, {729.2, 70.6}, {730.5, 84.6}};

		for (double[] spot : at) {
			lamp(c, spot[0], spot[1]);
		}
	}

	static void lamp(Canvas c, double x, double z) {
		lamp(c, x, z, c.ground(x, z));
	}

	static void lamp(Canvas c, double x, double z, double y) {
		c.prop("dusk_lamp", x, y, z, 0.0F);
		Building.light(c, x, y + 2.0, z, 13);
	}
}
