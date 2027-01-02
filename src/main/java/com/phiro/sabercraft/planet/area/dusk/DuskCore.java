package com.phiro.sabercraft.planet.area.dusk;

import static com.phiro.sabercraft.planet.area.dusk.Plans.DECK;
import static com.phiro.sabercraft.planet.area.dusk.Plans.GROUND;
import static com.phiro.sabercraft.planet.area.dusk.Plans.LOW;
import static com.phiro.sabercraft.planet.area.dusk.Plans.TOP;
import static com.phiro.sabercraft.planet.area.dusk.Plans.UPPER;
import static com.phiro.sabercraft.planet.area.dusk.Plans.X;
import static com.phiro.sabercraft.planet.area.dusk.Plans.Z;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.dusk.Soft.Plan;
import com.phiro.sabercraft.planet.area.fort.Works;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: the drum in the middle: the reactor below, the great hall, the round corridors on two storeys, the deck, the observation room on top. */
final class DuskCore {
	private DuskCore() {
	}

	/** The drum as one white body (rooms are cut out of it afterwards). */
	static void shell(Canvas c) {
		Paint skin = Soft.white(GROUND, 5);
		Soft.fill(c, Plans.DRUM_PLAN, 114, 139, OsmaraBlocks.FORT_CONCRETE);
		Soft.fill(c, Plans.DRUM_PLAN, 140, 152, skin);
		Soft.roof(c, Plans.DRUM_PLAN, 153, Soft.shoulder(3.0, 2.6, 0.0), skin);

		// Upright ribs, twelve of them: they carry the arms of the antennas.
		for (int i = 0; i < 12; i++) {
			double angle = 15.0 + i * 30.0;
			Soft.way(c, X, Z, angle, 22.0, 24.6, 1.3, 139, 152, (x, y, z) -> c.open(x, y, z) || y > 146 ? skin.at(x, y, z) : null);
			Soft.way(c, X, Z, angle, 21.0, 23.8, 1.3, 153, 155, skin);
		}
	}

	static void build(Canvas c) {
		reactor(c);
		hall(c);
		corridors(c);
		observation(c);
	}

	// --- The reactor ---------------------------------------------------------------------------------

	private static void reactor(Canvas c) {
		Plan walk = Plan.circle(X, Z, Plans.WALK);
		Plan pit = Plan.circle(X, Z, Plans.PIT);
		Soft.fill(c, walk, LOW, 137, Blocks.AIR);
		Soft.lining(c, walk, LOW, 137, (x, y, z) -> {
			double a = Soft.angle(X, Z, x + 0.5, z + 0.5) % 18.0;
			return (a < 3.2 ? OsmaraBlocks.FORT_CONCRETE : y == LOW + 4 ? OsmaraBlocks.IMP_STRIP : c.random(x, y, z, 21) < 0.16F ? OsmaraBlocks.MACHINE : y > LOW + 4 ? OsmaraBlocks.IMP_PANEL_DARK : OsmaraBlocks.IMP_PANEL).state();
		});
		// The floor: a dark ring, a line of hazard paint at its edge, gratings where the cables run.
		Soft.fill(c, walk, LOW - 1, LOW - 1, (x, y, z) -> {
			double r = Math.hypot(x + 0.5 - X, z + 0.5 - Z);
			double a = Soft.angle(X, Z, x + 0.5, z + 0.5);
			boolean cable = Math.abs((a - 54.0) % 72.0) < 4.5 * 12.0 / r;
			return (r < Plans.PIT + 1.2 ? OsmaraBlocks.IMP_HAZARD : cable ? OsmaraBlocks.GRATING : r > 15.6 ? OsmaraBlocks.IMP_FLOOR : OsmaraBlocks.FORT_CONCRETE).state();
		});
		// The pit: rings of light going down, water of light at its bottom.
		Soft.fill(c, pit.grow(1.0), 115, LOW - 2, OsmaraBlocks.IMP_PANEL_DARK);
		Soft.fill(c, pit, 117, LOW - 1, Blocks.AIR);
		Soft.fill(c, pit, 116, 116, OsmaraBlocks.CORE_GLASS);
		Soft.lining(c, pit, 117, LOW - 2, (x, y, z) -> y % 4 == 2 ? OsmaraBlocks.IMP_STRIP.state() : (x + z) % 5 == 0 ? OsmaraBlocks.MACHINE.state() : OsmaraBlocks.IMP_PANEL_DARK.state());
		// The core: a column of light in a cage of rings.
		Soft.fill(c, Plan.circle(X, Z, 2.3), 117, 119, OsmaraBlocks.CORE_GLASS);
		Soft.fill(c, Plan.circle(X, Z, 1.8), 120, 134, Blocks.BARRIER);
		Soft.fill(c, Plan.circle(X, Z, 3.6), 135, 137, OsmaraBlocks.IMP_PANEL_DARK);
		Soft.fill(c, Plan.circle(X, Z, 3.6), 117, 119, OsmaraBlocks.IMP_PANEL_DARK);
		Soft.fill(c, Plan.circle(X, Z, 3.3), 127, 127, OsmaraBlocks.IMP_PANEL_DARK);
	}

	// --- The great hall ------------------------------------------------------------------------------

	private static void hall(Canvas c) {
		Plan hall = Plan.circle(X, Z, Plans.HALL);
		Soft.fill(c, hall, GROUND, 153, Blocks.AIR);
		Soft.fill(c, hall, 138, 139, (x, y, z) -> {
			double r = Math.hypot(x + 0.5 - X, z + 0.5 - Z);
			double a = Soft.angle(X, Z, x + 0.5, z + 0.5);
			boolean spoke = Math.abs((a + 45.0) % 90.0 - 45.0) < 40.0 / r;
			return (r < 2.2 ? OsmaraBlocks.GRATING : r > 5.0 && r < 6.0 ? OsmaraBlocks.IMP_HAZARD : r > 13.4 ? OsmaraBlocks.GRATING : spoke && r > 6.0 ? OsmaraBlocks.DECK_PLATE
					: r < 5.0 ? OsmaraBlocks.IMP_FLOOR : OsmaraBlocks.FORT_CONCRETE).state();
		});
		// Its wall: ribs of concrete, dark plates and machines between them, a cornice of light.
		Soft.lining(c, hall, GROUND, 153, (x, y, z) -> {
			double a = Soft.angle(X, Z, x + 0.5, z + 0.5) % 22.5;
			boolean rib = a < 4.5 || a > 18.0;
			return (rib ? OsmaraBlocks.FORT_CONCRETE : y == 147 ? OsmaraBlocks.IMP_STRIP : y == GROUND ? OsmaraBlocks.IMP_HAZARD : c.random(x, y, z, 23) < 0.12F ? OsmaraBlocks.MACHINE
					: y > 147 || y < GROUND + 3 ? OsmaraBlocks.IMP_PANEL_DARK : OsmaraBlocks.IMP_PANEL).state();
		});
		// Ribs that lean in under the ceiling.
		for (int i = 0; i < 8; i++) {
			double angle = 22.5 + i * 45.0;

			for (int k = 0; k < 4; k++) {
				int out = k;
				Soft.way(c, X, Z, angle, Plans.HALL - 1.2 - k * 0.95, Plans.HALL + 0.2, 0.9, 150 + k, 150 + k, (x, y, z) -> OsmaraBlocks.FORT_CONCRETE.state());
				Soft.way(c, X, Z, angle, Plans.HALL - 1.2 - k * 0.95, Plans.HALL - 0.2 - k * 0.95, 0.9, 149 + k, 149 + k,
						(x, y, z) -> c.isAir(x, y, z) ? OsmaraBlocks.FORT.topSlab() : null);

				if (out == 3) {
					Soft.way(c, X, Z, angle, 0.0, Plans.HALL, 0.9, 153, 153, (x, y, z) -> OsmaraBlocks.FORT_CONCRETE.state());
				}
			}
		}

		// The eye in the ceiling: a shaft up to the hatch in the floor of the room above (see DuskShaft).
		Plan eye = Plan.circle(X, Z, 3.0);
		Soft.fill(c, eye.grow(1.2), 153, 157, OsmaraBlocks.IMP_PANEL_DARK);
		Soft.fill(c, eye, 153, 156, Blocks.AIR);
	}

	/** Windows from the upper corridor into the hall; doors into it. */
	static void openings(Canvas c) {
		for (int i = 0; i < 8; i++) {
			double angle = 22.5 + i * 45.0;

			if (i == 1 || i == 5) {
				continue;
			}

			for (int s = -1; s <= 1; s += 2) {
				Soft.way(c, X, Z, angle + s * 11.0, 14.2, 18.0, 1.6, UPPER + 1, UPPER + 3, (x, y, z) -> {
					double r = Math.hypot(x + 0.5 - X, z + 0.5 - Z);
					return r < 15.0 || r >= 17.0 ? null : r > 16.0 ? Blocks.GLASS.defaultBlockState() : Blocks.AIR.defaultBlockState();
				});
			}
		}
	}

	/** A round door through the hall's wall: {@code material} null opens it. */
	static void portal(Canvas c, double angle, double r0, double r1, double wide, int y0, Paint material) {
		double middle = y0 + wide - 0.9;
		double ax = Math.cos(Math.toRadians(angle));
		double az = Math.sin(Math.toRadians(angle));

		for (int x = (int) (X - r1 - 6); x <= X + r1 + 6; x++) {
			for (int z = (int) (Z - r1 - 6); z <= Z + r1 + 6; z++) {
				double dx = x + 0.5 - X;
				double dz = z + 0.5 - Z;
				double r = Math.hypot(dx, dz);

				if (r < r0 || r >= r1 || dx * ax + dz * az < 0.0) {
					continue;
				}

				double off = dz * ax - dx * az;

				for (int y = y0; y <= y0 + 2 * wide; y++) {
					if (Math.hypot(off, y + 0.5 - middle) < wide) {
						BlockState state = material.at(x, y, z);

						if (state != null) {
							c.set(x, y, z, state);
						}
					}
				}
			}
		}
	}

	// --- The round corridors -------------------------------------------------------------------------

	private static void corridors(Canvas c) {
		corridor(c, GROUND, 144, 31);
		corridor(c, UPPER, 152, 32);
	}

	private static void corridor(Canvas c, int y, int top, int seed) {
		Soft.ring(c, X, Z, Plans.RING_IN, Plans.RING_OUT, 0.0, 360.0, y, top, Soft.AIR);
		Soft.ring(c, X, Z, Plans.RING_IN, Plans.RING_OUT, 0.0, 360.0, y - 1, y - 1, (x, yy, z) -> {
			double r = Math.hypot(x + 0.5 - X, z + 0.5 - Z);
			return r < Plans.RING_IN + 0.9 || r >= Plans.RING_OUT - 0.9 ? OsmaraBlocks.WARD_TILE.state() : (int) (Soft.angle(X, Z, x + 0.5, z + 0.5) / 7.5) % 2 == 0 ? Blocks.CONCRETE.white().defaultBlockState()
					: Blocks.SMOOTH_QUARTZ.defaultBlockState();
		});

		// The inner wall is the hall's: dark plates, covered with white; here and there a cover is missing.
		Soft.ring(c, X, Z, 16.0, Plans.RING_IN, 0.0, 360.0, y, top, (x, yy, z) -> {
			double a = Soft.angle(X, Z, x + 0.5, z + 0.5);
			boolean gone = Works.noise(a * 0.16 + seed, 0.5, yy * 0.05) > 0.47;
			return gone ? Plans.bare(seed).at(x, yy, z) : yy == y ? OsmaraBlocks.IMP_PANEL.state() : yy == top ? OsmaraBlocks.IMP_STRIP.state() : Blocks.SMOOTH_QUARTZ.defaultBlockState();
		});
		// The outer wall: white, a band of colour, soft pilasters.
		Soft.ring(c, X, Z, Plans.RING_OUT, Plans.RING_OUT + 1.0, 0.0, 360.0, y, top, Plans.soft(y, OsmaraBlocks.WARD_TILE_STRIPE));

		for (int i = 0; i < 24; i++) {
			double angle = 7.5 + i * 15.0;
			Soft.way(c, X, Z, angle, Plans.RING_OUT - 0.9, Plans.RING_OUT + 0.4, 0.45, top, top, (x, yy, z) -> c.isAir(x, yy, z) ? Soft.stairs(out(x, z), true) : null);
		}
	}

	/** Away from the middle, along an axis. */
	static Direction out(int x, int z) {
		double dx = x + 0.5 - X;
		double dz = z + 0.5 - Z;
		return Math.abs(dx) >= Math.abs(dz) ? dx > 0 ? Direction.EAST : Direction.WEST : dz > 0 ? Direction.SOUTH : Direction.NORTH;
	}

	// --- On top --------------------------------------------------------------------------------------

	private static void observation(Canvas c) {
		Plan room = Plans.OBSERVATION;
		Plan shell = room.grow(1.5);
		// The deck round it, open to the wind.
		Soft.ring(c, X, Z, 13.0, 20.4, 0.0, 360.0, DECK - 1, DECK - 1, (x, y, z) -> {
			// (Where the shuttle stands: a pad of plates with its painted ring, no gratings.)
			double pad = Math.hypot(x + 0.5 - 657.9, z + 0.5 - 52.2);

			if (pad < 6.0) {
				return (pad < 4.3 ? OsmaraBlocks.DECK_PLATE : pad < 5.2 ? OsmaraBlocks.IMP_HAZARD : OsmaraBlocks.FORT_CONCRETE).state();
			}

			double a = Soft.angle(X, Z, x + 0.5, z + 0.5) % 30.0;
			return (Math.abs(a - 15.0) < 2.6 ? OsmaraBlocks.GRATING : OsmaraBlocks.FORT_CONCRETE).state();
		});
		Soft.ring(c, X, Z, 13.0, 20.4, 0.0, 360.0, DECK, DECK + 4, Soft.AIR);

		// The round room: a foot, a band of glass all round, a lid.
		Soft.fill(c, shell, DECK, 163, Soft.white(DECK, 20));
		Soft.fill(c, room, TOP, 163, Blocks.AIR);
		Soft.fill(c, room, TOP - 1, TOP - 1, (x, y, z) -> {
			double r = Math.hypot(x + 0.5 - X, z + 0.5 - Z);
			return r < 4.2 ? OsmaraBlocks.IMP_PANEL.state() : r > 7.4 && r < 8.4 || r > 10.7 ? OsmaraBlocks.WARD_TILE.state()
					: (r < 7.5 ? Blocks.SMOOTH_QUARTZ : Blocks.CONCRETE.white()).defaultBlockState();
		});
		Soft.ring(c, X, Z, 12.0, 13.5, 0.0, 360.0, TOP + 1, TOP + 4, (x, y, z) -> {
			double r = Math.hypot(x + 0.5 - X, z + 0.5 - Z);
			double a = (Soft.angle(X, Z, x + 0.5, z + 0.5) + 7.5) % 30.0;
			return a < 3.4 ? null : r < 12.6 ? Blocks.GLASS.defaultBlockState() : Blocks.AIR.defaultBlockState();
		});
		// (The eye goes through both floors.)
		Soft.fill(c, Plan.circle(X, Z, 3.0), 154, TOP - 2, Blocks.AIR);
		Soft.roof(c, Plan.circle(X, Z, 14.6), 164, Soft.shoulder(4.0, 9.0, 0.0), Soft.white(163, 40));
		Soft.cove(c, room, 164, 2.0, 4.0);
	}

	/** The wall between two round rooms and the drum is cut last: here lie the ways out of the corridors. */
	static void ways(Canvas c) {
		// Ground floor: lobby, ward, laboratory, hangar, staff rooms, both stairs.
		Soft.way(c, X, Z, 90.0, 20.0, 24.0, 2.6, GROUND, 143, Soft.AIR);
		Soft.way(c, X, Z, 180.0, 20.0, 27.0, 2.6, GROUND, 143, Soft.AIR);
		Soft.way(c, X, Z, 270.0, 20.0, 26.0, 2.1, GROUND, 143, Soft.AIR);
		Soft.way(c, X, Z, 0.0, 20.0, 33.0, 2.1, GROUND, 142, Soft.AIR);
		Soft.way(c, X, Z, 313.0, 20.0, 31.0, 1.6, GROUND, 142, Soft.AIR);
		// Upper floor.
		Soft.way(c, X, Z, 90.0, 20.0, 24.0, 2.6, UPPER, 151, Soft.AIR);
		Soft.way(c, X, Z, 180.0, 20.0, 25.0, 1.6, UPPER, 150, Soft.AIR);
		Soft.way(c, X, Z, 270.0, 20.0, 26.0, 1.6, UPPER, 150, Soft.AIR);
		Soft.way(c, X, Z, 0.0, 20.0, 33.0, 1.6, UPPER, 150, Soft.AIR);
		Soft.way(c, X, Z, 313.0, 20.0, 33.0, 1.6, UPPER, 150, Soft.AIR);

		for (double angle : new double[] {47.6, 227.6}) {
			Soft.way(c, X, Z, angle, 20.0, 26.0, 1.6, GROUND, 142, Soft.AIR);
			Soft.way(c, X, Z, angle, 20.0, 26.0, 1.6, UPPER, 150, Soft.AIR);
			Soft.way(c, X, Z, angle, 23.0, 26.0, 1.6, LOW, 132, Soft.AIR);
		}

		Soft.way(c, X, Z, 47.6, 19.0, 26.0, 1.6, DECK, 158, Soft.AIR);
	}
}
