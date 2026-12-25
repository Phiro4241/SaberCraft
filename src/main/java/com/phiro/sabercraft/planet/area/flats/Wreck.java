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
		panels(c);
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
				for (int y = GROUND; y <= 70; y++) {
					double u = p.u(x + 0.5, y + 0.5, z + 0.5);

					if (u < p.u0 - 0.6 || u > p.u1 - (p == STERN ? 0.7 : -0.4)) {
						continue;
					}

					double s = p.s(x + 0.5, y + 0.5, z + 0.5);
					double v = p.v(x + 0.5, y + 0.5, z + 0.5);
					double depth = Ship.depth(u, s, v);

					boolean end = p == STERN && u > p.u1 - 1.4;

					if (depth < (end ? 0.7 : -0.15)) {
						continue;
					}

					double gap = Ship.gap(p, u, s, v);

					if (gap + (Noise.hash(x, y, z, 310) - 0.5) * 0.5 > 0.1) {
						continue;
					}

					if (depth < 0.9 && !end) {
						// Between the smooth skin and the shell: nothing to see, but nobody puts the head in there.
						c.set(x, y, z, Blocks.BARRIER);
					} else if (p == BOW && u < Ship.BRIDGE - 0.2 && depth < 1.6) {
						c.set(x, y, z, Blocks.BARRIER);
					} else if (!(p == BOW && u < Ship.BRIDGE - 0.2) && (depth < 1.85 || end)) {
						c.set(x, y, z, gap > -0.95 || window(p, u, s, v) || !end && pokes(p, x, y, z) ? Blocks.BARRIER.defaultBlockState() : shell(x, y, z, u, v));
					} else if (depth < 2.3 && !(p == BOW && u < Ship.BRIDGE - 0.2)) {
						// Behind the smooth lining.
						c.set(x, y, z, Blocks.BARRIER);
					} else {
						BlockState in = inside(p, x, y, z, u, s, v);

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

					if (Math.abs(v - m[1]) < 1.12 && Math.abs(u - at - 0.5) < 1.08) {
						return true;
					}
				}
			}
		}

		return false;
	}

	/** Whether a corner of a cell would stand out through the lining. */
	private static boolean pokes(Part p, int x, int y, int z) {
		for (int i = 0; i < 8; i++) {
			double xx = x + (i & 1);
			double yy = y + (i >> 1 & 1);
			double zz = z + (i >> 2);

			if (Ship.depth(p.u(xx, yy, zz), p.s(xx, yy, zz), p.v(xx, yy, zz)) > Ship.IN - 0.08) {
				return true;
			}
		}

		return false;
	}

	/** The shell keeps light and people out; one sees it only through holes. */
	private static BlockState shell(int x, int y, int z, double u, double v) {
		return v < HOLD + 1.2 && Noise.hash(x, y, z, 311) < 0.5F ? OsmaraBlocks.SALT_DIRTY.state() : Noise.hash(x / 2, y / 2, z / 2, 312) < 0.4F ? OsmaraBlocks.HULL_RUST.state() : OsmaraBlocks.HULL_GREY.state();
	}

	/** The salt that came in, or null: air (floors and walls are smooth panels: {@link Decks}). */
	private static BlockState inside(Part p, int x, int y, int z, double u, double s, double v) {
		if (v > MAIN - 0.7) {
			return null;
		}

		double salt = p == BOW ? GROUND + (26.0 - u) * 0.30 + 0.5 * Math.sin(s * 0.8 + u * 0.5) : u < BAY0 ? GROUND + Math.max(0.0, 59.4 - u) * 1.35 + 0.4 * Math.sin(s * 0.9) : 0.0;
		return y + 0.5 < salt ? OsmaraBlocks.SALT_DIRTY.state() : null;
	}

	// --- Panels --------------------------------------------------------------------------------------

	/** Floors, bulkheads, lining: their props, and what one stands on and bumps into. */
	private static void panels(Canvas c) {
		for (int i = 0; i < Decks.PANELS.size(); i++) {
			Decks.Panel p = Decks.PANELS.get(i);

			if (p.kind() == Decks.Kind.FLOOR) {
				floor(c, p);
			} else if (p.kind() == Decks.Kind.WALL) {
				wall(c, p);
			}

			Vec3 foot = Decks.foot(p);

			if (!c.prop("wreck_panel", foot.x, foot.y, foot.z, 0, i)) {
				com.phiro.sabercraft.SaberCraft.LOGGER.warn("Wreck: no room for panel {} at {}", p, foot);
			}
		}
	}

	private static void floor(Canvas c, Decks.Panel p) {
		each(p.part(), p.u0(), p.u1(), (x, z) -> {
			double h = p.part().height(x + 0.5, z + 0.5, p.v0());
			double u = p.part().u(x + 0.5, h, z + 0.5);
			double s = p.part().s(x + 0.5, h, z + 0.5);

			if (h < GROUND + 0.05 || !Decks.floor(p, u, s) || Ship.depth(u, s, p.v0()) < 1.6) {
				return;
			}

			double salt = p.style() == Decks.Style.GRATE ? 0.0 : Decks.salt(p.part(), p.v0(), u, s);
			h += salt > 0.05 ? salt : 0.0;
			int y = (int) Math.floor(h);

			if (h - y > 0.03) {
				c.solid(new AABB(x, y, z, x + 1, h, z + 1));
			}

			if (y > GROUND && c.isAir(x, y - 1, z)) {
				c.set(x, y - 1, z, Blocks.BARRIER);
			}
		});
	}

	private static void wall(Canvas c, Decks.Panel p) {
		double from = p.across() ? -7.0 : p.u0();
		double to = p.across() ? 7.0 : p.u1();

		for (double v = p.v0() + 0.1; v < p.v1(); v += 0.25) {
			for (double a = from; a <= to; a += 0.25) {
				double u = p.across() ? p.u0() : a;
				double s = p.across() ? a : p.s0();

				if (Decks.passage(p, a, v) || Ship.depth(u, s, v) < 1.8) {
					continue;
				}

				Vec3 at = p.part().at(u, s, v);
				int x = (int) Math.floor(at.x);
				int y = (int) Math.floor(at.y);
				int z = (int) Math.floor(at.z);

				if (y >= GROUND && c.isAir(x, y, z)) {
					c.set(x, y, z, Blocks.BARRIER);
				}
			}
		}
	}

	private interface Spot {
		void at(int x, int z);
	}

	/** Every column of the map under a stretch of the ship. */
	private static void each(Part p, double u0, double u1, Spot spot) {
		Vec3 a = p.at(u0, 0, 0);
		Vec3 b = p.at(u1, 0, 0);

		for (int x = (int) Math.floor(Math.min(a.x, b.x)) - 4; x <= Math.max(a.x, b.x) + 4; x++) {
			for (int z = (int) Math.floor(Math.min(a.z, b.z)) - 9; z <= Math.max(a.z, b.z) + 9; z++) {
				spot.at(x, z);
			}
		}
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

		// Behind the great cabin a ladder to the upper walk.
		Vec3 at = BOW.at(25.1, -3.6, MAIN);
		int x = (int) Math.floor(at.x);
		int z = (int) Math.floor(at.z);
		int from = (int) Math.floor(BOW.height(x + 0.5, z + 0.5, MAIN));
		int to = (int) Math.floor(BOW.height(x + 0.5, z + 0.5, UPPER));

		for (int y = from + 1; y <= to + 1; y++) {
			c.set(x, y, z, OsmaraBlocks.CLIMB.full());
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
