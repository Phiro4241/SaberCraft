package com.phiro.sabercraft.planet.area.dusk;

import static com.phiro.sabercraft.planet.area.dusk.Plans.DECK;
import static com.phiro.sabercraft.planet.area.dusk.Plans.GROUND;
import static com.phiro.sabercraft.planet.area.dusk.Plans.LOW;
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

/** Phase 34: the wings round the drum: lobby, ward, laboratory, archive, staff rooms, hangar, the two stair towers, and what lies on their roofs. */
final class DuskWings {
	private static final BlockState GLASS = Blocks.GLASS.defaultBlockState();
	private static final BlockState AIR = Blocks.AIR.defaultBlockState();

	private DuskWings() {
	}

	// --- Bodies --------------------------------------------------------------------------------------

	/** All the white bodies, still without rooms. */
	static void shells(Canvas c) {
		body(c, Plans.WARD.grow(2), 145, 5, 11, Soft.shoulder(4.6, 9.0, 0.0));
		body(c, Plans.PLAY.grow(2), 143, 4, 12, Soft.shoulder(5.0, 8.5, 0.0));
		body(c, Plans.QUIET.grow(2), 142, 4, 13, Soft.shoulder(4.4, 7.0, 0.0));
		body(c, Plans.LOBBY.grow(2), 152, 6, 14, Soft.shoulder(3.4, 5.0, 0.0));
		body(c, Plans.LAB.grow(2), 152, 4, 15, Soft.shoulder(3.0, 6.0, 0.0));
		body(c, Plans.ARCHIVE.grow(2), 150, 5, 16, Soft.shoulder(3.6, 7.0, 0.0));
		body(c, Plans.STAFF.grow(2), 146, 7, 17, d -> 1.0);
		body(c, Plans.HANGAR.grow(2), 149, 5, 18, Soft.shoulder(5.6, 8.0, 0.0));

		// What stands on the roofs, and the bridges to it.
		bridge(c, 180.0, 22.0, 27.0, 4.0, 153);
		bridge(c, 313.0, 22.0, 32.0, 3.4, 152);
		bridge(c, 0.0, 22.0, 33.0, 4.0, 152);
		bridge(c, 270.0, 22.0, 26.0, 4.0, 152);
		upper(c, Plans.LOUNGE.grow(1.7), 146, 151, Soft.shoulder(3.4, 7.7, 0.0), 19);
		upper(c, Plans.OFFICE.grow(1.7), 147, 151, Soft.shoulder(4.0, 9.7, 0.0), 20);
		upper(c, Plans.CHILD.grow(1.6), 147, 150, Soft.shoulder(3.4, 5.6, 0.0), 22);
		body(c, Plans.STAIR_A.grow(2.2), 160, 8, 24, Soft.shoulder(4.6, 9.2, 0.0));
		body(c, Plans.STAIR_B.grow(2.2), 154, 8, 25, Soft.shoulder(4.0, 9.2, 0.0));
	}

	private static void body(Canvas c, Plan plan, int top, int seam, int seed, java.util.function.DoubleUnaryOperator roof) {
		Paint skin = Soft.white(GROUND, seam);
		Soft.fill(c, plan, 139, top, skin);
		Soft.roof(c, plan, top + 1, roof, skin);
	}

	private static void upper(Canvas c, Plan plan, int y0, int top, java.util.function.DoubleUnaryOperator roof, int seed) {
		Paint skin = Soft.white(y0, 40);
		Soft.fill(c, plan, y0, top, skin);
		Soft.roof(c, plan, top + 1, roof, skin);
	}

	private static void bridge(Canvas c, double angle, double r0, double r1, double half, int top) {
		Paint skin = Soft.white(GROUND, 5);
		Soft.way(c, X, Z, angle, r0, r1, half, 139, top, (x, y, z) -> c.isAir(x, y, z) ? skin.at(x, y, z) : null);
		Soft.way(c, X, Z, angle, r0, r1, half - 1.0, top + 1, top + 1, (x, y, z) -> c.isAir(x, y, z) ? Soft.slab() : null);
	}

	/**
	 * Windows in a shell two cells thick: glass on the inside, a deep reveal outside; between two angles (seen from the plan's middle), an upright of
	 * {@code solid} degrees every {@code every}.
	 */
	static void band(Canvas c, Plan plan, int y0, int y1, double a0, double a1, double every, double solid, BlockState glass) {
		Soft.each(plan.grow(2.05), (x, z, d) -> {
			double in = plan.cell(x, z);
			double a = Soft.angle(plan.x(), plan.z(), x + 0.5, z + 0.5);

			if (in < 0.0 || !Soft.between(a, a0, a1) || Math.floorMod((int) Math.round((a - a0) * 10.0), (int) Math.round(every * 10.0)) < solid * 10.0) {
				return;
			}

			for (int y = y0; y <= y1; y++) {
				c.set(x, y, z, in < 1.0 ? glass : AIR);
			}
		});
	}

	/** An inner wall. */
	static void wall(Canvas c, int x0, int z0, int x1, int z1, int y, int top, Object band) {
		c.fill(x0, y, z0, x1, top, z1, Plans.soft(y, band));
	}

	/** A white tube round a way through the open between two houses (the way itself is cleared after): windows on its long sides. */
	static void tube(Canvas c, int x0, int z0, int x1, int z1, int y, int high, boolean east) {
		Paint skin = Soft.white(GROUND, 9);
		int px = east ? 0 : 2;
		int pz = east ? 2 : 0;
		c.fill(x0 - px, y - 3, z0 - pz, x1 + px, y + high + 1, z1 + pz, (x, yy, z) -> {
			if (!c.open(x, yy, z)) {
				return null;
			}

			int out = east ? Math.max(z0 - z, z - z1) : Math.max(x0 - x, x - x1);

			if (yy == y + high + 1 && out == 2 || yy == y - 3 && out > 0) {
				return null;
			}

			return yy == y + 1 && out == 1 || yy == y + 1 && out == 2 ? out == 1 ? Blocks.GLASS.defaultBlockState() : null : skin.at(x, yy, z);
		});
	}

	static void door(Canvas c, int x0, int z0, int x1, int z1, int y, int high) {
		c.clear(x0, y, z0, x1, y + high - 1, z1);
		c.fill(x0, y - 1, z0, x1, y - 1, z1, OsmaraBlocks.WARD_TILE);
	}

	// --- Rooms ---------------------------------------------------------------------------------------

	static void rooms(Canvas c) {
		lobby(c);
		ward(c);
		laboratory(c);
		archive(c);
		staff(c);
		hangar(c);
		upstairs(c);
		stairs(c);
	}

	private static void lobby(Canvas c) {
		Plan plan = Plans.LOBBY;
		int y = GROUND;
		Soft.each(plan, (x, z, d) -> {
			double r = Math.hypot(x + 0.5 - X, z + 0.5 - Z);

			if (r < Plans.DRUM) {
				return;
			}

			c.clear(x, y, z, x, 152, z);
			c.set(x, y - 1, z, d > -1.2 || Math.abs(x + 0.5 - 668.0) < 3.0 ? OsmaraBlocks.WARD_TILE.state() : Plans.plate(x, z));

			// The gallery: along the drum and down the west side.
			if (r < 27.2 || x <= 659 && z <= 100) {
				c.set(x, UPPER - 1, z, Blocks.CONCRETE.white());
				c.set(x, UPPER - 2, z, Soft.topSlab());
			}
		});
		Soft.lining(c, plan, y, 152, Plans.soft(y, null));
		Soft.cove(c, plan, 153, 2.2, 4.0);
		// The drum's own wall, seen from here: the round one, with a frame of light round its way in.
		Soft.ring(c, X, Z, 22.0, 23.3, 50.0, 130.0, y, 152, (px, py, pz) -> c.open(px, py, pz) && Math.hypot(px + 0.5 - X, pz + 0.5 - Z) > 23.0 ? null
				: (py == y || py == UPPER - 1 ? OsmaraBlocks.IMP_PANEL.state() : Blocks.SMOOTH_QUARTZ.defaultBlockState()));
		// The front, all glass, and the gate in its middle.
		band(c, plan, y + 1, 150, 28.0, 152.0, 15.5, 2.8, GLASS);
		c.fill(664, y, 106, 671, y + 5, 107, OsmaraBlocks.IMP_PANEL);
		c.fill(664, y + 5, 107, 671, y + 5, 107, OsmaraBlocks.IMP_STRIP);
		c.clear(666, y, 106, 669, y + 3, 107);
		c.fill(666, y - 1, 104, 669, y - 1, 109, OsmaraBlocks.GRATING);
		// A stair up to the gallery along the east side.
		for (int i = 0; i < 16; i++) {
			int z = 103 - i;
			int up = y + i / 2;

			for (int x = 677; x <= 679; x++) {
				if (plan.cell(x, z) < 0.0 && Math.hypot(x + 0.5 - X, z + 0.5 - Z) >= Plans.DRUM) {
					c.clear(x, up, z, x, up + 3, z);
					c.set(x, up, z, i % 2 == 0 ? OsmaraBlocks.STEEL.slab() : OsmaraBlocks.STEEL.full());

					if (up > y) {
						c.set(x, up - 1, z, Blocks.SMOOTH_QUARTZ);
					}
				}
			}
		}

		// A window at the gallery's west end that does not quite shut.
		c.fill(655, UPPER, 97, 655, UPPER + 2, 98, Blocks.GLASS);
		c.clear(654, UPPER, 97, 654, UPPER + 2, 98);
	}

	private static void ward(Canvas c) {
		Plan plan = Plans.WARD;
		int y = GROUND;
		Soft.room(c, plan, y, 146, (px, py, pz) -> (px <= 621 ? pz % 7 < 2 ? OsmaraBlocks.SHELF_MOSS : OsmaraBlocks.HEATH : px == 622 ? OsmaraBlocks.IMP_PANEL
				: OsmaraBlocks.WARD_TILE).state());
		Soft.fill(c, plan, y - 1, y - 1, (px, py, pz) -> px >= 623 && px <= 635 && (px == 623 || px == 635) ? OsmaraBlocks.WARD_TILE.state()
				: px >= 623 ? Plans.plate(px, pz) : null);
		Soft.lining(c, plan, y, 146, Plans.tiled(y));
		Soft.cove(c, plan, 147, 3.0, 5.0);
		// The garden behind glass on the west side: outside glass, inside glass.
		c.fill(622, y, 48, 622, 146, 85, (px, py, pz) -> !c.isAir(px, py, pz) ? null : py == y ? OsmaraBlocks.IMP_PANEL.state()
				: py > y + 4 ? Blocks.SMOOTH_QUARTZ.defaultBlockState() : Math.floorMod(pz - 48, 6) == 0 ? OsmaraBlocks.IMP_PANEL.state() : GLASS);

		for (int z = 54; z <= 79; z++) {
			if (Math.floorMod(z - 54, 6) > 3) {
				continue;
			}

			c.fill(617, y + 1, z, 617, y + 4, z, Blocks.GLASS);
			c.clear(616, y + 1, z, 616, y + 4, z);
		}

		// The rooms on the east side: day room, entrance, treatment.
		wall(c, 636, 48, 636, 85, y, 146, OsmaraBlocks.WARD_TILE_STRIPE);
		wall(c, 637, 61, 642, 61, y, 146, null);
		wall(c, 637, 71, 642, 71, y, 146, null);
		door(c, 636, 64, 636, 67, y, 4);
		door(c, 622, 66, 622, 67, y, 3);
		door(c, 639, 61, 640, 61, y, 3);
		door(c, 636, 53, 636, 54, y, 3);
		door(c, 636, 80, 636, 81, y, 3);
		door(c, 639, 71, 640, 71, y, 3);
		c.fill(636, y + 1, 74, 636, y + 3, 77, Blocks.GLASS);
		c.fill(636, y + 1, 56, 636, y + 3, 58, Blocks.GLASS);

		// The children's room in the north, the quiet room in the south.
		Soft.room(c, Plans.PLAY, y, 145, (px, py, pz) -> Blocks.CONCRETE.white().defaultBlockState());
		Soft.lining(c, Plans.PLAY, y, 145, Plans.soft(y, OsmaraBlocks.PLASTER_BLUE));
		Soft.cove(c, Plans.PLAY, 146, 3.0, 5.5);
		band(c, Plans.PLAY, y + 1, y + 3, 170.0, 280.0, 36.0, 12.0, GLASS);
		door(c, 628, 45, 630, 49, y, 3);

		Soft.room(c, Plans.QUIET, y, 144, Plans.PLATES);
		Soft.lining(c, Plans.QUIET, y, 144, Plans.soft(y, null));
		Soft.cove(c, Plans.QUIET, 145, 2.6, 4.6);
		band(c, Plans.QUIET, y + 1, y + 2, 60.0, 130.0, 70.0, 0.0, GLASS);
		door(c, 629, 84, 630, 88, y, 3);
	}

	private static void laboratory(Canvas c) {
		Plan plan = Plans.LAB;
		int y = GROUND;
		Soft.room(c, plan, y, 145, (px, py, pz) -> (pz <= 28 ? OsmaraBlocks.IMP_FLOOR : pz == 30 ? OsmaraBlocks.GRATING : OsmaraBlocks.WARD_TILE).state());
		Soft.lining(c, plan, y, 145, Plans.tiled(y));
		Soft.cove(c, plan, 146, 1.6, 3.0);
		// A glass wall: before it one works, behind it is what one works on.
		c.fill(657, y, 29, 679, 145, 29, (px, py, pz) -> !c.isAir(px, py, pz) ? null : py == y || py > y + 4 || Math.floorMod(px - 657, 5) == 1 ? OsmaraBlocks.IMP_PANEL.state() : GLASS);
		door(c, 667, 29, 668, 29, y, 3);
		// The control room of the antennas over it, open to the north and up.
		Soft.room(c, Plans.CONTROL, UPPER, 152, (px, py, pz) -> (pz % 4 == 0 ? OsmaraBlocks.GRATING : OsmaraBlocks.IMP_FLOOR).state());
		Soft.lining(c, Plans.CONTROL, UPPER, 152, (px, py, pz) -> (py == UPPER + 4 ? OsmaraBlocks.IMP_STRIP : c.random(px, py, pz, 8) < 0.2F ? OsmaraBlocks.MACHINE : OsmaraBlocks.IMP_PANEL).state());
		Soft.cove(c, Plans.CONTROL, 153, 1.4, 3.0);
		band(c, new Plan(668.0, 34.0, 10.5, 11.0, 7.0), UPPER + 1, UPPER + 3, 205.0, 335.0, 18.5, 3.0, GLASS);
	}

	private static void archive(Canvas c) {
		Plan plan = Plans.ARCHIVE;
		int y = GROUND;
		Soft.room(c, plan, y, 150, Canvas.mix(4, OsmaraBlocks.IMP_FLOOR));
		Soft.lining(c, plan, y, 150, Plans.soft(y, null));
		Soft.cove(c, plan, 151, 2.4, 4.0);
		// A gallery half way up, all round, one stair of rungs.
		Soft.each(plan, (x, z, d) -> {
			if (d > -2.6) {
				c.set(x, 145, z, OsmaraBlocks.STEEL.topSlab());
			}
		});
		// A round light far above.
		Soft.fill(c, Plan.circle(plan.x(), plan.z(), 2.6), 151, 158, Blocks.AIR);
		Soft.fill(c, Plan.circle(plan.x(), plan.z(), 2.6), 153, 153, Blocks.GLASS);
		tube(c, 653, 25, 655, 27, y, 3, true);
		c.clear(652, y, 25, 657, y + 2, 27);
		c.fill(652, y - 1, 25, 657, y - 1, 27, OsmaraBlocks.WARD_TILE);
		// From the stair on to the gallery: there it winds past at this height (the floor below lies three blocks above its steps).
		tube(c, 644, 32, 646, 35, y + 6, 3, false);
		c.clear(644, y + 6, 31, 646, y + 8, 35);
		c.fill(644, y + 5, 32, 646, y + 5, 34, OsmaraBlocks.WARD_TILE);
		c.fill(644, y + 5, 35, 646, y + 5, 35, OsmaraBlocks.STEEL.slab());
	}

	private static void staff(Canvas c) {
		Plan plan = Plans.STAFF;
		int y = GROUND;
		Soft.room(c, plan, y, 144, Plans.PLATES);
		Soft.lining(c, plan, y, 144, Plans.soft(y, OsmaraBlocks.PLASTER_BLUE));
		// The staff's rooms: canteen, bunks, washroom, changing room with the staff entrance.
		wall(c, 686, 36, 708, 36, y, 144, null);
		wall(c, 700, 27, 700, 47, y, 144, null);
		wall(c, 701, 42, 708, 42, y, 144, null);
		c.fill(701, y - 1, 27, 708, y - 1, 35, OsmaraBlocks.TILES_SEA);
		Soft.each(plan, (x, z, d) -> {
			if (x > 700 && z < 36 || x > 700 && z > 42) {
				c.set(x, y - 1, z, OsmaraBlocks.WARD_TILE);
			}
		});
		door(c, 692, 36, 693, 36, y, 3);
		door(c, 700, 39, 700, 40, y, 3);
		door(c, 700, 44, 700, 45, y, 3);
		door(c, 700, 32, 700, 33, y, 3);
		door(c, 704, 36, 705, 36, y, 3);
		// The way in for the staff, east.
		c.fill(709, y, 37, 710, y + 4, 41, OsmaraBlocks.IMP_PANEL);
		c.clear(709, y, 38, 710, y + 2, 40);
		// Windows.
		band(c, plan, y + 1, y + 2, 255.0, 285.0, 10.0, 2.5, GLASS);
		c.fill(709, y + 1, 29, 709, y + 2, 32, Blocks.GLASS);
		c.clear(710, y + 1, 29, 710, y + 2, 32);
		// From the laboratory.
		tube(c, 681, 32, 684, 34, y, 3, true);
		c.clear(680, y, 32, 687, y + 2, 34);
		c.fill(680, y - 1, 32, 687, y - 1, 34, OsmaraBlocks.WARD_TILE);
	}

	private static void hangar(Canvas c) {
		Plan plan = Plans.HANGAR;
		int y = GROUND;
		Soft.room(c, plan, y, 151, (px, py, pz) -> (px == 704 || px == 720 ? OsmaraBlocks.IMP_HAZARD : px > 704 && px < 720 ? c.random(px / 3, 0, pz / 3, 6) < 0.3F ? OsmaraBlocks.DECK_PLATE
				: OsmaraBlocks.FORT_CONCRETE : OsmaraBlocks.IMP_FLOOR).state());
		Soft.lining(c, plan, y, 151, (px, py, pz) -> Math.floorMod(pz, 8) < 2 ? OsmaraBlocks.FORT_CONCRETE.state() : py < y + 3 ? OsmaraBlocks.IMP_PANEL.state()
				: py == y + 8 ? OsmaraBlocks.IMP_STRIP.state() : Blocks.SMOOTH_QUARTZ.defaultBlockState());
		Soft.cove(c, plan, 152, 3.6, 7.0);
		// Ribs under the roof.
		for (int z = 58; z <= 82; z += 8) {
			for (int x = 700; x <= 724; x++) {
				for (int yy = 151; yy > 146; yy--) {
					if (c.isAir(x, yy, z) && !c.isAir(x, yy + 1, z)) {
						c.set(x, yy, z, OsmaraBlocks.FORT.full());
						break;
					}
				}
			}
		}

		// The great door to the pad.
		c.fill(703, y, 86, 721, y + 8, 87, OsmaraBlocks.IMP_PANEL_DARK);
		c.fill(704, y, 86, 720, y + 7, 87, Blocks.AIR);
		c.fill(704, y + 7, 87, 720, y + 7, 87, OsmaraBlocks.IMP_HAZARD);
		c.fill(704, y - 1, 86, 720, y - 1, 88, OsmaraBlocks.IMP_HAZARD);
		// Windows high in the east.
		for (int z = 60; z <= 79; z++) {
			if (Math.floorMod(z, 8) >= 2) {
				c.set(725, y + 5, z, Blocks.GLASS);
				c.set(725, y + 6, z, Blocks.GLASS);
				c.clear(726, y + 5, z, 726, y + 6, z);
			}
		}

		// The catwalk along the west wall, a stair down from it.
		c.fill(700, UPPER - 1, 58, 702, UPPER - 1, 70, OsmaraBlocks.GRATING);

		for (int i = 0; i < 8; i++) {
			c.fill(700, UPPER - 1 - i, 71 + i, 701, UPPER - 1 - i, 71 + i, OsmaraBlocks.STEEL.stairs(Direction.NORTH));

			if (i < 7) {
				c.fill(700, UPPER - 2 - i, 71 + i, 701, UPPER - 2 - i, 71 + i, OsmaraBlocks.STEEL.stairs(Direction.SOUTH, true));
			}
		}
	}

	private static void upstairs(Canvas c) {
		int y = UPPER;
		// The lounge over the ward's entrance, with a glass floor to look down.
		Soft.room(c, Plans.LOUNGE, y, 151, (px, py, pz) -> {
			double r = Math.hypot(px + 0.5 - 639.0, pz + 0.5 - 66.0);
			return r < 1.9 ? Blocks.GLASS.defaultBlockState() : r < 2.9 ? OsmaraBlocks.WARD_TILE.state() : Blocks.CONCRETE.white().defaultBlockState();
		});
		Soft.fill(c, Plan.circle(639.0, 66.0, 1.9), 145, 146, Blocks.AIR);
		Soft.lining(c, Plans.LOUNGE, y, 151, Plans.soft(y, null));
		Soft.cove(c, Plans.LOUNGE, 152, 2.6, 5.0);
		band(c, Plans.LOUNGE, y + 1, y + 2, 120.0, 240.0, 30.0, 6.0, GLASS);

		// The director's room and the little room behind it.
		Soft.room(c, Plans.OFFICE, y, 151, Plans.PLATES);
		Soft.lining(c, Plans.OFFICE, y, 151, Plans.soft(y, null));
		Soft.cove(c, Plans.OFFICE, 152, 3.0, 6.0);
		band(c, Plans.OFFICE, y + 1, y + 3, 20.0, 110.0, 30.0, 5.0, GLASS);
		Soft.room(c, Plans.CHILD, y, 150, Canvas.mix(7, Blocks.CONCRETE.white()));
		Soft.lining(c, Plans.CHILD, y, 150, Plans.soft(y, OsmaraBlocks.PLASTER_BLUE));
		Soft.cove(c, Plans.CHILD, 151, 2.6, 3.8);
		band(c, Plans.CHILD, y + 1, y + 2, 300.0, 345.0, 45.0, 0.0, GLASS);
		double turn = Soft.angle(694.0, 38.0, 706.0, 30.0);
		Soft.way(c, 694.0, 38.0, turn, 7.0, 11.4, 0.8, y, y + 1, Soft.AIR);

		// The roof terrace of the staff wing: paved, a low wall round it, a door from the director's room.
		Soft.each(Plans.STAFF.grow(2), (x, z, d) -> {
			if (Plans.OFFICE.cell(x, z) > 1.6 && Plans.CHILD.cell(x, z) > 1.5 && Math.hypot(x + 0.5 - X, z + 0.5 - Z) > Plans.DRUM) {
				if (c.isAir(x, y, z)) {
					c.set(x, y - 1, z, OsmaraBlocks.FORT_CONCRETE);

					if (d > -1.1) {
						c.set(x, y, z, Soft.slab());
					}
				}
			}
		});
		c.clear(701, y, 38, 704, y + 2, 39);
		// Her window: north, over the roofs and the masts.
		band(c, Plans.OFFICE, y + 1, y + 3, 246.0, 294.0, 12.0, 2.0, GLASS);
		// A low hatch in the little dome, behind the air unit.
		c.clear(704, y, 33, 705, y + 1, 36);
	}

	private static void stairs(Canvas c) {
		tower(c, Plans.STAIR_A, 227.6, new int[] {LOW, GROUND, UPPER, DECK}, 160);
		tower(c, Plans.STAIR_B, 47.6, new int[] {LOW, GROUND, UPPER}, 153);
	}

	/** A round stair: landings towards the drum, between them it winds up along the wall round a white column. */
	private static void tower(Canvas c, Plan plan, double door, int[] storeys, int top) {
		Soft.fill(c, plan.grow(2.2), storeys[0] - 2, 138, OsmaraBlocks.FORT_CONCRETE);
		Soft.room(c, plan, storeys[0], top, Canvas.mix(8, OsmaraBlocks.IMP_FLOOR));
		Soft.lining(c, plan, storeys[0], top, (x, y, z) -> {
			double a = Soft.angle(plan.x(), plan.z(), x + 0.5, z + 0.5) % 45.0;
			return y < GROUND - 1 ? OsmaraBlocks.FORT_CONCRETE.state() : a < 7.0 ? OsmaraBlocks.IMP_PANEL.state() : Blocks.SMOOTH_QUARTZ.defaultBlockState();
		});

		for (int i = 0; i < storeys.length - 1; i++) {
			Works.curved(c, plan.x(), plan.z(), 2.4, 7.0, storeys[i], storeys[i + 1], door + 42.0, 276.0, OsmaraBlocks.STEEL, Blocks.SMOOTH_QUARTZ.defaultBlockState());
		}

		for (int i = 1; i < storeys.length; i++) {
			int y = storeys[i];
			Soft.ring(c, plan.x(), plan.z(), 2.4, 7.0, door - 42.0, door + 42.0, y - 1, y - 1, (px, py, pz) -> Blocks.CONCRETE.white().defaultBlockState());
			Soft.ring(c, plan.x(), plan.z(), 2.4, 7.0, door - 42.0, door + 42.0, y, y + 3, Soft.AIR);
		}

		int high = storeys[storeys.length - 1] + 1;
		Soft.fill(c, Plan.circle(plan.x(), plan.z(), 2.4), storeys[0], high, (x, y, z) -> (Math.floorMod(y, 4) == 1 ? OsmaraBlocks.IMP_STRIP.state() : Blocks.SMOOTH_QUARTZ.defaultBlockState()));
		Soft.cove(c, plan, top + 1, 3.0, 6.0);
	}
}
