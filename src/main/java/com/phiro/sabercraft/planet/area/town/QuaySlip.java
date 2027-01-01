package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.DockKit.AIR;
import static com.phiro.sabercraft.planet.area.town.DockKit.COPING;
import static com.phiro.sabercraft.planet.area.town.DockKit.QUAY_WALL;
import static com.phiro.sabercraft.planet.area.town.DockKit.STONE;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/**
 * Phase 34: the old slipway (z 276..282, from the quay at x 310 down eastwards, half a block with every block, to a bank of silt that leads on to the sea floor) and
 * the lift tower south of it (the platform is an actor: 4 x 4, its shaft's middle at {@link #LIFT_X}, {@link #LIFT_Z}, feet from {@link #LIFT_FOOT} to 86).
 */
public final class QuaySlip {
	static final int END = 343;
	static final double LIFT_X = 335.0;
	static final double LIFT_Z = 288.0;
	static final int LIFT_FOOT = 67;
	/** How high the wheel hangs over which the platform's rope runs. */
	public static final double LIFT_WHEEL = 96.0 - 0.55;

	private QuaySlip() {
	}

	/** Twice the height of the slip's surface in a column. */
	static int halves(int x) {
		return 172 - Math.clamp(x - 310, 0, END - 310);
	}

	static double surface(double x) {
		return 86.0 - Math.clamp(x - 310.5, 0.0, END - 310.0) * 0.5;
	}

	static void build(Canvas c) {
		slip(c);
		bank(c);
		rails(c);
		things(c);
		lift(c);
	}

	private static void slip(Canvas c) {
		DockKit.level(c, 306, 275, 310, 283, 85, 112, DockKit.PROMENADE, STONE);

		for (int x = 311; x <= END; x++) {
			int halves = halves(x);
			int base = Math.floorDiv(halves, 2) - 1;

			for (int z = 275; z <= 283; z++) {
				boolean side = z == 275 || z == 283;
				boolean inside = x <= (z == 275 ? 326 : 331);

				if (side) {
					// Within the quay its wall, beyond it a kerb.
					int top = inside ? 85 : base + 1;
					c.clear(x, top + 1, z, x, 112, z);
					c.down(x, top, z, QUAY_WALL);
					c.set(x, top, z, inside ? COPING.at(x, top, z) : Noise.hash(x, 4, z, 15) < 0.16F ? OsmaraBlocks.QUAY.slab() : OsmaraBlocks.QUAY.full());
					continue;
				}

				c.clear(x, base + 1, z, x, 112, z);
				float r = Noise.hash(x, 5, z, 16);
				// Planks between the rails, ribs of stone, weed where the water stood longest.
				boolean low = base < 80;
				boolean rail = z == 278 || z == 280;
				OsmaraBlocks.Family family = z >= 278 && z <= 280 && r < 0.62F ? OsmaraBlocks.DRIFTWOOD : OsmaraBlocks.QUAY;
				c.down(x, base, z, QUAY_WALL);

				if (low && !rail && r > 0.66F) {
					c.set(x, base, z, r > 0.84F ? OsmaraBlocks.ALGAE_CRUST : OsmaraBlocks.BARNACLE_STONE);
				} else {
					c.set(x, base, z, x % 4 == 0 ? OsmaraBlocks.QUAY_BLOCK.state() : family.full());
				}

				if ((halves & 1) == 1) {
					c.set(x, base + 1, z, family.slab());
				}
			}
		}

		DockKit.face(c, 311, 58, 275, 331, 84, 275, QUAY_WALL);
		DockKit.face(c, 311, 58, 283, 331, 84, 283, QUAY_WALL);
		// A bridge over it carries the way along the edge.
		for (int z = 275; z <= 283; z++) {
			c.fill(322, 85, z, 324, 85, z, OsmaraBlocks.DRIFTWOOD.full());

			if (Math.abs(z - 279) <= 2) {
				c.fill(322, 86, z, 324, 86, z, OsmaraBlocks.DRIFTWOOD.slab());
			}
		}

		c.fill(321, 84, 275, 321, 84, 283, Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), Direction.Axis.Z));
		c.fill(325, 84, 275, 325, 84, 283, Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), Direction.Axis.Z));
		DockKit.rail(c, "railing_rope", 321.9, 275, 321.9, 283, 86.0, 0, 101);
		DockKit.rail(c, "railing_rope", 325.1, 275, 325.1, 283, 86.0, 0, 102);
		DockKit.rail(c, "railing", 311, 275.2, 321, 275.2, 86, 0, 103);
		DockKit.rail(c, "railing", 311, 283.8, 321, 283.8, 86, 0, 104);
		DockKit.rail(c, "railing", 325.1, 283.8, 330.1, 283.8, 86, 0, 105);
	}

	/** Silt and gravel the tide heaped up against the slip's foot; it carries one down to the south, where the basin begins. */
	private static void bank(Canvas c) {
		for (int x = 332; x <= 351; x++) {
			for (int z = 268; z <= 299; z++) {
				boolean slip = x <= END && z >= 275 && z <= 283;
				double head = Math.hypot(x + 0.5 - QuayEdge.LAMP_X, z + 0.5 - QuayEdge.LAMP_Z);

				if (slip || head < 7.5) {
					continue;
				}

				double d = Math.hypot(Math.max(0, x - 346), Math.max(0.0, Math.max(276 - z, z - 282)));
				double h = 69.5 - 0.5 * d - (x > 346 ? 0.0 : Math.max(0, 339 - x) * 0.35);
				h = Math.min(h, 61.5 + (352 - x));
				int halves = (int) Math.floor(h * 2.0 + DockKit.NOISE.fbm(x, z, 6.0, 2) * 0.7);
				int base = Math.floorDiv(halves, 2) - 1;

				if (!c.open(x, base, z) || base < 58) {
					continue;
				}

				float r = Noise.hash(x, 6, z, 17);
				OsmaraBlocks.Cube top = r < 0.5F ? OsmaraBlocks.SEAFLOOR : r < 0.72F ? OsmaraBlocks.SHELL_GRIT : r < 0.9F ? OsmaraBlocks.DRIED_MUD : OsmaraBlocks.RIPPLE_SAND;
				c.down(x, base, z, (a, b, e) -> OsmaraBlocks.SEAFLOOR.state());
				c.set(x, base, z, top);

				if ((halves & 1) == 1) {
					c.set(x, base + 1, z, OsmaraBlocks.MASONRY.slab());
				}
			}
		}
	}

	private static void rails(Canvas c) {
		int[] kinds = {0, 0, 0, 1, 0, 0, 2, 3};

		for (int i = 0; i < 8; i++) {
			double x = 312.5 + i * 4.0;
			c.prop("slip_rail_4", x, surface(x), 279.5, -90.0F, kinds[i]);
		}

		// The cradle at its head, a boat on it that was to go in the next day.
		c.prop("slip_cradle", 314.1, surface(314.1) - 0.1, 279.5, 90.0F, 0);
		c.prop("boat_fishing", 314.2, surface(314.1) + 0.5, 279.5, -90.0F, 1);
		c.prop("winch", 308.2, 86, 279.5, -90.0F, 2);
		DockKit.line(c, "span_wire", 308.3, 86.62, 279.5, 311.45, 86.08, 279.5);
		// Another one down at the edge of the fog: it hauls in what lies adrift (see m8.Raft).
		c.prop("winch", 341.0, surface(341.0) - 0.19, 281.5, -90.0F, 2);
	}

	private static void things(Canvas c) {
		c.prop("rope_coil", 307.4, 86, 277.6, 0.0F, 2);
		c.prop("barrel_open", 309.6, 86, 276.4, 0.0F, 4);
		c.prop("ladder_leaning", 311.6, 85.5, 276.5, 0.0F, 2);
		c.prop("workbench", 307.6, 86, 282.0, 90.0F, 2);
		c.prop("shore_prop", 313.1, surface(313.1), 281.6, 0.0F, 0);
		c.prop("shore_prop", 316.1, surface(316.1), 281.8, 0.0F, 1);
		// Crabs live between the stones, further down than anyone goes.
		int[][] holes = {{329, 276}, {333, 282}, {337, 276}, {340, 282}, {336, 281}};

		for (int[] at : holes) {
			double y = surface(at[0] + 0.5);
			c.prop("shells", at[0] + 0.5, y, at[1] + 0.5, at[0] * 40.0F, at[0]);
		}

		c.prop("boat_row_broken", 330.8, surface(330.8) - 0.2, 281.2, -70.0F, 1);
		c.prop("anchor", 338.6, surface(338.6), 276.9, 120.0F, 0);
		c.prop("chain_big", 335.0, surface(335.0), 277.4, 90.0F, 1);
		c.prop("net_heap", 326.4, surface(326.4), 276.8, 30.0F, 0);
		c.prop("tide_mark", 324.5, 82.0, 276.5, 0.0F, 1);
		c.prop("tide_mark", 327.5, 80.0, 282.5, 180.0F, 0);
		c.prop("vines_wall", 316.5, 84.6, 276.5, 0.0F, 3);
		c.prop("rock_cluster", 349.0, c.ground(349.0, 277.0), 277.0, 0.0F, 5);
		c.prop("rock_big", 350.0, c.ground(350.0, 281.0), 281.0, 80.0F, 2);
		c.prop("sign_post", 341.9, c.ground(341.9, 285.4), 285.4, 200.0F, 1);
		c.mark("town.slip.top", 309.4, 86, 279.5, -90);
		c.mark("town.slip.middle", 327.5, c.ground(327.5, 279.5), 279.5, -90);
		c.mark("town.slip.foot", 345.5, c.ground(345.5, 292.5), 292.5, -40);
		c.mark("town.slip.pip", 322.5, c.ground(322.5, 277.0), 277.0, -80);
		c.mark("crabs.town.1", 337.5, c.ground(337.5, 281.4), 281.4, 90);
	}

	/** Four lattice posts, wheels on top, a cabin for the man at the lever; the shaft itself stays empty for the platform. */
	private static void lift(Canvas c) {
		int x0 = 332;
		int x1 = 337;
		int z0 = 285;
		int z1 = 290;
		// Its foot: a slab in the silt.
		c.fill(x0, LIFT_FOOT - 1, z0, x1 + 1, LIFT_FOOT - 1, z1, DockKit.DECK);

		for (int x = x0; x <= x1 + 1; x++) {
			for (int z = z0; z <= z1; z++) {
				c.down(x, LIFT_FOOT - 2, z, QUAY_WALL);
				c.clear(x, LIFT_FOOT, z, x, 100, z);
			}
		}

		c.clear(333, LIFT_FOOT, 286, 336, 100, 289);

		for (int x : new int[] {x0, x1}) {
			for (int z : new int[] {z0, z1}) {
				DockKit.girder(c, x + 0.5, LIFT_FOOT, z + 0.5, x + 0.5, 93, z + 0.5, 1, 4, false, false);
				c.solid(new AABB(x + 0.15, LIFT_FOOT, z + 0.15, x + 0.85, 93, z + 0.85));
			}
		}

		for (int y : new int[] {74, 81}) {
			DockKit.girder(c, x0 + 0.5, y, z0 + 0.5, x1 + 0.5, y, z0 + 0.5, 0, 4, false, false);
			DockKit.girder(c, x0 + 0.5, y, z1 + 0.5, x1 + 0.5, y, z1 + 0.5, 0, 4, false, false);
			DockKit.girder(c, x1 + 0.5, y, z0 + 0.5, x1 + 0.5, y, z1 + 0.5, 0, 4, false, false);
		}

		// The head: beams, two wheels, a tin roof against the salt.
		c.walls(x0, 93, z0, x1, 93, z1, OsmaraBlocks.HULL_RUST);
		// Two joists between the posts, on them the beam the wheels hang from; the rope comes down to the quay, where one hauls.
		c.fill(x0, 96, z0 + 1, x0, 96, z1 - 1, Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), Direction.Axis.Z));
		c.fill(x1, 96, z0 + 1, x1, 96, z1 - 1, Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), Direction.Axis.Z));
		c.fill(330, 96, 287, 336, 96, 288, Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), Direction.Axis.X));
		c.prop("hoist_rig", 335.0, 96.0 - 0.001, 288.0, 180.0F, 4 + 16 * 10);
		c.mark("rope.town.lift", 331.0, LIFT_WHEEL, 288.0, 90);

		// The roof: one half of it has gone with some winter.
		for (int x : new int[] {x0, x1}) {
			for (int z : new int[] {z0, z1}) {
				c.fill(x, 94, z, x, 96, z, Blocks.STRIPPED_WARPED_STEM);
			}
		}

		c.fill(x0, 97, z0, x1, 97, z0, Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), Direction.Axis.X));
		c.fill(x0, 97, z1, x1, 97, z1, Building.axis(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), Direction.Axis.X));

		for (int z = z0 - 1; z <= z1 + 1; z++) {
			int up = Math.min(z - z0 + 1, z1 + 1 - z);

			for (int x = x0 - 1; x <= x1 + 1; x++) {
				if (z > 287 && (x > 334 || Noise.hash(x, 98, z, 19) < 0.35F) || Noise.hash(x, 98, z, 20) < 0.06F) {
					if (x == x0 || x == x1 || x == 334) {
						c.set(x, 97 + up, z, OsmaraBlocks.DRIFTWOOD.stairs(z <= 287 ? Direction.SOUTH : Direction.NORTH));
					}

					continue;
				}

				c.set(x, 97 + up, z, OsmaraBlocks.ROOF_SEA.stairs(z <= 287 ? Direction.SOUTH : Direction.NORTH));
			}
		}

		// Its landing on the quay, the lever, the bell to call it.
		c.fill(331, 85, 285, 331, 85, 290, OsmaraBlocks.IMP_HAZARD);
		c.fill(330, 85, 285, 330, 85, 290, OsmaraBlocks.DECK_PLATE);
		DockKit.rail(c, "railing", 331.9, 284, 331.9, 286, 86, 1, 106);
		DockKit.rail(c, "railing", 331.9, 290, 331.9, 292, 86, 1, 107);
		c.prop("console", 329.5, 86, 291.5, 90.0F, 2);
		c.prop("sign_hanging", 332.5, 89.4, 284.5, 180.0F, 13);
		c.prop("winch", 339.6, LIFT_FOOT, 286.4, 90.0F, 2);
		c.prop("cargo_pallet", 338.28, c.ground(338.28, 289.2), 289.2, 0.0F, 0);
		c.mark("town.quay.lift.top", 330.2, 86, 288.0, -90);
		c.mark("town.quay.lift.foot", 339.6, c.ground(339.6, 287.8), 287.8, 90);
	}
}
