package com.phiro.sabercraft.planet.area.flats;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.flats.Ship.Part;

import static com.phiro.sabercraft.planet.area.flats.Ship.BAY0;
import static com.phiro.sabercraft.planet.area.flats.Ship.BAY1;
import static com.phiro.sabercraft.planet.area.flats.Ship.BOW;
import static com.phiro.sabercraft.planet.area.flats.Ship.HOLD;
import static com.phiro.sabercraft.planet.area.flats.Ship.MAIN;
import static com.phiro.sabercraft.planet.area.flats.Ship.NAVE;
import static com.phiro.sabercraft.planet.area.flats.Ship.STERN;
import static com.phiro.sabercraft.planet.area.flats.Ship.UPPER;

/**
 * Phase 34: the great wreck's body: inner shell, floors, walls and stairs in cubes, inside the smooth skin the client draws ({@code WreckModels}); every floor
 * lies as crooked as its part ({@link Ship}). What stands in the rooms: {@link WreckRooms}.
 */
final class Wreck {
	/** The feet on the salt. */
	static final int GROUND = 52;
	static final Canvas.Paint WALL = Canvas.mix(301, OsmaraBlocks.LINER_WALL);
	static final Canvas.Paint LOW = Canvas.mix(302, OsmaraBlocks.LINER_LOW);
	static final BlockState AIR = Blocks.AIR.defaultBlockState();

	private Wreck() {
	}

	static void build(Canvas c) {
		body(c, BOW);
		body(c, STERN);
		nave(c);
		skin(c);
		ramp(c);
		stairs(c);
	}

	// --- Shell, floors, walls ----------------------------------------------------------------------

	private static void body(Canvas c, Part p) {
		Vec3 a = p.at(p.u0, 0, 0);
		Vec3 b = p.at(p.u1, 0, 0);
		int x0 = (int) Math.floor(Math.min(a.x, b.x)) - 5;
		int x1 = (int) Math.ceil(Math.max(a.x, b.x)) + 5;
		int z0 = (int) Math.floor(Math.min(a.z, b.z)) - 11;
		int z1 = (int) Math.ceil(Math.max(a.z, b.z)) + 11;

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				double main = level(p, x, z, MAIN);
				double upper = level(p, x, z, UPPER);

				for (int y = GROUND; y <= 70; y++) {
					double u = p.u(x + 0.5, y + 0.5, z + 0.5);

					if (u < p.u0 - 0.6 || u > p.u1 + 0.4) {
						continue;
					}

					double s = p.s(x + 0.5, y + 0.5, z + 0.5);
					double v = p.v(x + 0.5, y + 0.5, z + 0.5);
					double depth = Ship.depth(u, s, v);

					boolean end = p == STERN && u > p.u1 - 1.4;

					if (depth < (end ? 0.7 : -0.15)) {
						continue;
					}

					double gap = Ship.gap(p, u, s, v) + (Noise.hash(x, y, z, 310) - 0.5) * 0.5;

					if (gap > 0.1) {
						continue;
					}

					if (depth < 0.95 && !end) {
						// Between the smooth skin and the shell: nothing to see, but nobody puts the head in there.
						c.set(x, y, z, Blocks.BARRIER);
					} else if (depth < 2.1 || end) {
						c.set(x, y, z, window(p, u, s, v) ? Blocks.BARRIER.defaultBlockState() : shell(p, x, y, z, u, v));
					} else {
						BlockState in = inside(p, x, y, z, u, s, v, main, upper);

						if (in != null) {
							c.set(x, y, z, in);
						} else if (!c.isAir(x, y, z)) {
							c.air(x, y, z);
						}
					}
				}
			}
		}
	}

	/** The feet on a level of the ship over a cell, in half blocks. */
	static double level(Part p, int x, int z, double v) {
		return Math.round(p.height(x + 0.5, z + 0.5, v) * 2.0) / 2.0;
	}

	/** Whether a cell of the shell is a window. */
	private static boolean window(Part p, double u, double s, double v) {
		for (int row = 13; row <= 18; row++) {
			int uu = (int) Math.floor(u + 0.25);

			for (int k = 0; k < 2; k++) {
				int at = uu - k;

				if (Ship.window(p, at, row) || Ship.canopy(p, at, row)) {
					double[] m = Ship.skin(at + 0.5, row + 0.5, 1, -1.4);

					if (Math.abs(v - m[1]) < 0.72 && Math.abs(u - at - 0.5) < 0.72) {
						return true;
					}
				}
			}
		}

		return false;
	}

	/** What one sees of the hull from inside. */
	private static BlockState shell(Part p, int x, int y, int z, double u, double v) {
		if (v < MAIN - 0.8 || u > BAY0 - 0.4 && u < BAY1 + 0.4 || u > 73.8) {
			// Hold, engines: bare ribs and plates.
			return v < HOLD + 1.2 && Noise.hash(x, y, z, 311) < 0.5F ? OsmaraBlocks.SALT_DIRTY.state()
					: Math.floorMod((int) Math.floor(u), 4) == 0 ? OsmaraBlocks.HULL_RUST.state() : Noise.hash(x / 2, y / 2, z / 2, 312) < 0.24F ? OsmaraBlocks.HULL_RUST.state() : OsmaraBlocks.HULL_GREY.state();
		}

		double up = v < UPPER - 0.9 ? v - MAIN : v - UPPER;
		return up < 0.9 ? LOW.at(x, y, z) : WALL.at(x, y, z);
	}

	/** A cell of a room: floor, wall, or null: air. */
	private static BlockState inside(Part p, int x, int y, int z, double u, double s, double v, double main, double upper) {
		boolean bay = p == STERN && u > BAY0 && u < BAY1;
		boolean pit = p == STERN && u > 74.8 && u < 78.0 && Math.abs(s) < 3.2;
		int m = (int) Math.floor(main);
		int up = (int) Math.floor(upper);

		// The floors.
		if (!bay && !pit) {
			if (y == m - 1) {
				return p == BOW && u > 7 || p == STERN && u < BAY0 ? OsmaraBlocks.LINER_FLOOR.state() : OsmaraBlocks.DECK_PLATE.state();
			}

			if (y == m && main - m > 0.25) {
				return OsmaraBlocks.STEEL.slab();
			}
		}

		if (!bay && !(p == STERN && u > 73.8)) {
			boolean light = p == BOW && Math.hypot(u - 17.4, s + 1.2) < 1.7 + Noise.hash(x, 7, z, 313) * 0.7;

			if (y == up - 1 && !light) {
				return OsmaraBlocks.DECK_PLATE.state();
			}

			if (y == up && upper - up > 0.25 && !light) {
				return OsmaraBlocks.STEEL.slab();
			}
		}

		if (p == BOW) {
			return bow(x, y, z, u, s, v);
		}

		return stern(x, y, z, u, s, v, bay);
	}

	private static BlockState wall(int x, int y, int z, double up) {
		return up < 0.9 ? LOW.at(x, y, z) : WALL.at(x, y, z);
	}

	private static BlockState bow(int x, int y, int z, double u, double s, double v) {
		if (v < MAIN - 0.6) {
			// The hold under the cabin: full of salt that came in through the tear.
			double salt = GROUND + (26.0 - u) * 0.30 + 0.5 * Math.sin(s * 0.8 + u * 0.5);
			return y + 0.5 < salt ? OsmaraBlocks.SALT_DIRTY.state() : null;
		}

		if (v < UPPER - 0.6) {
			double up = v - MAIN;
			boolean plain = Math.abs(u - 7.6) < 0.56 && !(Math.abs(s) < 1.0 && up < 2.4) || Math.abs(u - 12.4) < 0.56 && !(Math.abs(s) < 1.2 && up < 2.4)
					|| Math.abs(u - 24.4) < 0.56 && !(Math.abs(s) < 1.7 && up < 2.6) || u > 7.6 && u < 12.4 && Math.abs(s - 1.7) < 0.56 && !(u > 9.2 && u < 10.7 && up < 2.4);
			return plain ? wall(x, y, z, up) : null;
		}

		double up = v - UPPER;
		// The luggage room in front of the upper walk: its door is blocked; at its side one gets through.
		return Math.abs(u - 13.4) < 0.56 && !(Math.abs(s) < 0.9 && up < 2.3) && s < 3.3 || Math.abs(u - 7.6) < 0.56 ? wall(x, y, z, up) : null;
	}

	private static BlockState stern(int x, int y, int z, double u, double s, double v, boolean bay) {
		if (bay) {
			return null;
		}

		if (Math.abs(u - BAY0) < 0.62 || Math.abs(u - BAY1) < 0.62) {
			boolean front = u < 66;
			boolean door = v > MAIN - 0.3 && v < MAIN + 2.4 && s < -4.0 && s > -5.8;
			boolean low = front && v < HOLD + 2.6 && Math.abs(s - 1.0) < 1.1;
			return door || low ? null : v > MAIN - 0.8 && v < MAIN + 0.4 && !front ? OsmaraBlocks.HULL_YELLOW.state() : OsmaraBlocks.HULL_GREY.state();
		}

		if (v < MAIN - 0.6 && u < BAY0) {
			double salt = GROUND + Math.max(0.0, 59.4 - u) * 1.35 + 0.4 * Math.sin(s * 0.9);
			return y + 0.5 < salt ? OsmaraBlocks.SALT_DIRTY.state() : null;
		}

		if (v > MAIN - 0.6 && v < UPPER - 0.6) {
			double up = v - MAIN;

			if (Math.abs(u - 73.9) < 0.6 && !(s > -5.2 && s < -3.8 && up < 2.4)) {
				return OsmaraBlocks.HULL_GREY.state();
			}

			return null;
		}

		return u > BAY1 && u < 73.8 && v > UPPER - 0.6 && Math.abs(u - 73.4) < 0.56 ? OsmaraBlocks.HULL_GREY.state() : null;
	}

	// --- What one goes up by -----------------------------------------------------------------------

	/** Fills a column with steps: solid below a height in half blocks. */
	private static void step(Canvas c, int x, int z, double feet, int from, Canvas.Paint under, boolean slab) {
		int f = (int) Math.floor(feet);

		for (int y = f + (feet - f > 0.25 ? 1 : 0); y < f + 4; y++) {
			if (!c.isAir(x, y, z)) {
				c.air(x, y, z);
			}
		}

		for (int y = from; y < f; y++) {
			c.set(x, y, z, under.at(x, y, z));
		}

		if (feet - f > 0.25) {
			c.set(x, f, z, slab ? OsmaraBlocks.STEEL.slab() : OsmaraBlocks.layer(4));
		}
	}

	/** The passengers' ramp on the north side: it was let down, properly. */
	private static void ramp(Canvas c) {
		double top = BOW.height(BOW.at(10.4, -7.0, MAIN).x, BOW.at(10.4, -7.0, MAIN).z, MAIN);

		for (int x = 360; x <= 382; x++) {
			for (int z = 546; z <= 562; z++) {
				double y = top;
				double u = BOW.u(x + 0.5, y, z + 0.5);
				double s = BOW.s(x + 0.5, y, z + 0.5);

				if (u < 9.0 || u > 11.8 || s > -5.8 || s < -14.0) {
					continue;
				}

				double t = Noise.clamp((-7.2 - s) / 5.6, 0.0, 1.0);
				double feet = Math.round((top + (GROUND - top) * t) * 2.0) / 2.0;

				if (feet > GROUND) {
					step(c, x, z, feet, (int) Math.floor(feet) - 1, Canvas.mix(1, OsmaraBlocks.HULL_GREY), true);
				}
			}
		}
	}

	private static void stairs(Canvas c) {
		// In the hold, along the front wall: from the salt up to the walk under the roof, a step a cell.
		for (int x = 420; x <= 450; x++) {
			for (int z = 562; z <= 584; z++) {
				double u = STERN.u(x + 0.5, 55.0, z + 0.5);
				double s = STERN.s(x + 0.5, 55.0, z + 0.5);

				if (u > BAY0 + 0.6 && u < BAY0 + 2.3 && s > -4.3 && s < 2.6) {
					double end = level(STERN, x, z, MAIN);
					double feet = Math.min(end, GROUND + Math.floor(2.7 - s));

					if (feet < end) {
						c.set(x, (int) feet - 1 + (feet > GROUND ? 0 : 0), z, OsmaraBlocks.HULL_GREY.state());
						c.set(x, (int) feet, z, OsmaraBlocks.STEEL.stairs(Direction.NORTH));
					}
				}
			}
		}

		// The walk across the hold, high in its northern side.
		for (int x = 424; x <= 448; x++) {
			for (int z = 556; z <= 580; z++) {
				double feet = level(STERN, x, z, MAIN);
				double u = STERN.u(x + 0.5, feet, z + 0.5);
				double s = STERN.s(x + 0.5, feet, z + 0.5);

				if (u > BAY0 - 0.6 && u < BAY1 + 0.6 && s < -3.9 && s > -6.0) {
					int f = (int) Math.floor(feet);
					c.set(x, f - 1, z, OsmaraBlocks.GRATING.state());

					for (int y = f; y < f + 3; y++) {
						if (!c.isAir(x, y, z)) {
							c.air(x, y, z);
						}
					}

					if (feet - f > 0.25) {
						c.set(x, f, z, OsmaraBlocks.STEEL.slab());
					}
				}
			}
		}

		// Behind the great cabin a ladder to the upper walk.
		Vec3 at = BOW.at(25.1, -3.6, MAIN);
		int x = (int) Math.floor(at.x);
		int z = (int) Math.floor(at.z);
		int from = (int) Math.floor(level(BOW, x, z, MAIN));
		int to = (int) Math.floor(level(BOW, x, z, UPPER));

		for (int y = from - 1; y <= to + 2; y++) {
			if (y <= to) {
				c.set(x - 1, y, z, y < to ? WALL.at(x, y, z) : OsmaraBlocks.DECK_PLATE.state());
			}

			c.set(x, y, z, y < from ? OsmaraBlocks.DECK_PLATE.state() : y <= to ? Canvas.facing(Blocks.LADDER, Direction.EAST) : AIR);
		}
	}

	// --- The open frames ---------------------------------------------------------------------------

	/** Cells that let nobody through, along a line. */
	static void thick(Canvas c, Vec3 a, Vec3 b, double half) {
		int n = Math.max(1, (int) Math.ceil(a.distanceTo(b) / 0.5));

		for (int i = 0; i <= n; i++) {
			Vec3 at = a.lerp(b, i / (double) n);

			if (at.y > GROUND - 0.4) {
				c.solid(new AABB(at.x - half, at.y - half, at.z - half, at.x + half, at.y + half, at.z + half));
			}
		}
	}

	private static void nave(Canvas c) {
		for (int i = 0; i < Ship.FRAMES; i++) {
			double u = Ship.frame(i);

			for (int side = -1; side <= 1; side += 2) {
				Vec3 before = null;

				for (int row = 0; row <= Ship.ROWS; row++) {
					double[] q = Ship.skin(u, row, side, -0.45);
					Vec3 at = NAVE.at(u, q[0], q[1]);

					if (before != null && !Ship.brokenFrame(i, side, row)) {
						thick(c, before, at, 0.4);
					}

					before = at;
				}
			}

			// Its pieces hang on cells inside of it.
			for (int piece = 0; piece < Ship.FRAME_PIECES; piece++) {
				Vec3 foot = Ship.frameFoot(i, piece);
				c.prop("wreck_frame", foot.x, foot.y, foot.z, 0, i * 16 + piece);
			}
		}

		// What is left of the plates and the long bars between the frames.
		for (int bay = 0; bay < Ship.FRAMES - 1; bay++) {
			for (int side = -1; side <= 1; side += 2) {
				for (int k = 0; k < 3; k++) {
					Vec3 foot = Ship.bayFoot(bay, side, k);
					c.prop("wreck_bay", foot.x, foot.y, foot.z, 0, bay * 8 + k * 2 + (side > 0 ? 1 : 0));
				}
			}
		}

		// The low plates stand in the way.
		for (int x = 380; x <= 424; x++) {
			for (int z = 546; z <= 590; z++) {
				for (int y = GROUND; y <= 66; y++) {
					double u = NAVE.u(x + 0.5, y + 0.5, z + 0.5);

					if (u < Ship.frame(0) || u > Ship.frame(Ship.FRAMES - 1)) {
						continue;
					}

					double s = NAVE.s(x + 0.5, y + 0.5, z + 0.5);
					double v = NAVE.v(x + 0.5, y + 0.5, z + 0.5);

					if (Math.abs(Ship.depth(u, s, v)) < 0.5 && Ship.plate(u, s, v) > 0.0 && c.isAir(x, y, z)) {
						c.set(x, y, z, Blocks.BARRIER);
					}
				}
			}
		}
	}

	/** The smooth skin of the closed parts, in pieces. */
	private static void skin(Canvas c) {
		for (Part p : new Part[] {BOW, STERN}) {
			for (int piece = 0; piece < Ship.pieces(p); piece++) {
				Vec3 foot = Ship.pieceFoot(p, piece);

				if (foot != null) {
					c.prop("wreck_skin", foot.x, foot.y, foot.z, 0, piece * 4 + p.index);
				}
			}
		}
	}
}
