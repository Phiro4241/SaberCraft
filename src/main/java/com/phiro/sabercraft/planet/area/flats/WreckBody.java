package com.phiro.sabercraft.planet.area.flats;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.flats.Ship.Part;

import static com.phiro.sabercraft.planet.area.flats.Ship.BOW;
import static com.phiro.sabercraft.planet.area.flats.Ship.HOLD;
import static com.phiro.sabercraft.planet.area.flats.Ship.MAIN;
import static com.phiro.sabercraft.planet.area.flats.Ship.NAVE;
import static com.phiro.sabercraft.planet.area.flats.Ship.STERN;

/**
 * Phase 34: what one stands on and bumps into in the great wreck: hull ({@link Hull}), bulkheads and floors ({@link Decks}), the girders of its open middle,
 * each measured in eighths of a block at the very places where they are drawn. Nothing else is solid here, and nothing one sees is not.
 */
final class WreckBody {
	/** A cell is measured in so many parts each way. */
	private static final int N = 8;
	/** Glass and thin plates stop people as if they were this thick. */
	private static final double PANE = 0.2;

	private final Part part;
	private final boolean[] full = new boolean[N * N * N];
	private final double[] row = new double[1];
	private final List<Decks.Panel> walls = new ArrayList<>();

	private WreckBody(Part part) {
		this.part = part;
		Decks.PANELS.stream().filter(p -> p.part() == part && p.kind() == Decks.Kind.WALL).forEach(this.walls::add);
	}

	static void build(Canvas c) {
		new WreckBody(BOW).cells(c);
		new WreckBody(STERN).cells(c);
		new WreckBody(NAVE).cells(c);
		drifts(c);

		for (Decks.Panel p : Decks.PANELS) {
			if (p.kind() == Decks.Kind.FLOOR) {
				floor(c, p);
			}
		}
	}

	private void cells(Canvas c) {
		Part p = this.part;
		Vec3 a = p.at(p.u0, 0, 0);
		Vec3 b = p.at(p.u1, 0, 0);
		int x0 = (int) Math.floor(Math.min(a.x, b.x)) - (p == NAVE ? 9 : 4);
		int x1 = (int) Math.ceil(Math.max(a.x, b.x)) + (p == NAVE ? 9 : 4);
		int z0 = (int) Math.floor(Math.min(a.z, b.z)) - 11;
		int z1 = (int) Math.ceil(Math.max(a.z, b.z)) + 11;

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int y = Wreck.GROUND; y <= 70; y++) {
					this.cell(c, x, y, z);
				}
			}
		}
	}

	private void cell(Canvas c, int x, int y, int z) {
		Part p = this.part;
		double u = p.u(x + 0.5, y + 0.5, z + 0.5);
		double end = p == STERN ? p.u1 + 2.6 : p.u1 + 0.9;

		if (u < p.u0 - 1.4 || u > end) {
			return;
		}

		double s = p.s(x + 0.5, y + 0.5, z + 0.5);
		double v = p.v(x + 0.5, y + 0.5, z + 0.5);
		double depth = Ship.depth(u, s, v);

		if (depth < -0.9 && !(p == STERN && u > p.u1 - 0.5)) {
			return;
		}

		int n = this.measure(x, y, z, u, depth);
		boolean aboard = p != NAVE && depth > 0.0 && u > p.u0 - 0.6 && u < p.u1 + 0.4;

		if (n == 0) {
			if (aboard) {
				BlockState in = salt(p, x, y, z, u, s, v);

				if (in != null) {
					c.set(x, y, z, in);
				} else if (!c.isAir(x, y, z)) {
					c.air(x, y, z);
				}
			}

			return;
		}

		if (!aboard && !c.open(x, y, z)) {
			// (Half under the salt.)
			return;
		}

		if (n == N * N * N && p != NAVE && this.hidden(x, y, z)) {
			c.set(x, y, z, shell(x, y, z, v));
			return;
		}

		BlockState in = aboard && this.aboard(x, y, z) ? salt(p, x, y, z, u, s, v) : null;

		if (in != null) {
			c.set(x, y, z, in);
			return;
		}

		c.set(x, y, z, Blocks.AIR);
		this.boxes(c, x, y, z);
	}

	// --- Measuring -----------------------------------------------------------------------------------

	private int measure(int x, int y, int z, double um, double depth) {
		Part p = this.part;
		boolean hull = p == NAVE ? Math.abs(depth) < 2.0 : depth < Ship.in(um) + 0.9 || um > p.u1 - 2.0;
		boolean wall = false;

		for (Decks.Panel w : this.walls) {
			wall |= w.across() ? Math.abs(um - w.u0()) < 1.05 : um > w.u0() - 1.0 && um < w.u1() + 1.0;
		}

		if (!hull && !wall) {
			return 0;
		}

		int n = 0;

		for (int i = 0; i < N * N * N; i++) {
			double xx = x + ((i & 7) + 0.5) / N;
			double zz = z + ((i >> 3 & 7) + 0.5) / N;
			double yy = y + ((i >> 6) + 0.5) / N;
			double u = p.u(xx, yy, zz);
			double s = p.s(xx, yy, zz);
			double v = p.v(xx, yy, zz);
			this.full[i] = p == NAVE ? this.girder(u, s, v) : hull && this.hull(u, s, v) || wall && this.wall(u, s, v);
			n += this.full[i] ? 1 : 0;
		}

		return n;
	}

	/** Between skin and lining, where a piece of the hull is left; the panes; the stern's end with its engines. */
	private boolean hull(double u, double s, double v) {
		if (this.part == STERN && u > Ship.TRANSOM0) {
			return Ship.stern(u, s, v);
		}

		double depth = Ship.depth(u, s, v, this.row);

		if (depth < 0.0 || depth > Ship.in(u) || u < -0.5) {
			return false;
		}

		Hull hull = Hull.of(this.part);
		int side = s < 0.0 ? -1 : 1;
		return hull.at(side, u, this.row[0]) || depth > Ship.PANE - PANE / 2.0 && depth < Ship.PANE + PANE / 2.0 && hull.glass(side, (int) Math.floor(u * 2.0), (int) Math.floor(this.row[0] * 2.0));
	}

	private boolean wall(double u, double s, double v) {
		for (Decks.Panel w : this.walls) {
			if (v < w.v0() || v > w.v1()) {
				continue;
			}

			if (w.across() ? Math.abs(u - w.u0()) <= Decks.WALL && !Decks.passage(w, s, v) && Ship.depth(u, s, v) > 0.4
					: Math.abs(s - w.s0()) <= Decks.WALL && u >= w.u0() && u <= w.u1() && !Decks.passage(w, u, v)) {
				return true;
			}
		}

		return false;
	}

	/** The open middle: a girder, or a plate that still hangs there. */
	private boolean girder(double u, double s, double v) {
		double depth = Ship.depth(u, s, v, this.row);
		int side = s < 0.0 ? -1 : 1;
		int i = (int) Math.round((u - Ship.FRAME_FIRST) / Ship.FRAME_EVERY);

		if (i >= 0 && i < Ship.FRAMES && Math.abs(u - Ship.frame(i)) < Ship.GIRDER_HALF && depth > -0.05 && depth < Ship.GIRDER_DEEP && !Ship.brokenFrame(i, side, Math.floor(this.row[0]) + 0.5)) {
			return true;
		}

		return Math.abs(depth) < PANE / 2.0 && Hull.of(NAVE).at(side, u, this.row[0]);
	}

	/** Whether a whole cell lies well inside the hull, so that a cube in it is seen by nobody. */
	private boolean hidden(int x, int y, int z) {
		for (int i = 0; i < 8; i++) {
			double xx = x + (i & 1);
			double yy = y + (i >> 1 & 1);
			double zz = z + (i >> 2);
			double u = this.part.u(xx, yy, zz);
			double s = this.part.s(xx, yy, zz);
			double depth = Ship.depth(u, s, this.part.v(xx, yy, zz), this.row);

			if (depth < 0.05 || depth > Ship.in(u) - 0.05 || !Hull.of(this.part).at(s < 0.0 ? -1 : 1, u, this.row[0])) {
				return false;
			}
		}

		return true;
	}

	/** Whether no corner of a cell stands out of the hull. */
	private boolean aboard(int x, int y, int z) {
		for (int i = 0; i < 8; i++) {
			double xx = x + (i & 1);
			double yy = y + (i >> 1 & 1);
			double zz = z + (i >> 2);

			if (Ship.depth(this.part.u(xx, yy, zz), this.part.s(xx, yy, zz), this.part.v(xx, yy, zz)) < 0.02) {
				return false;
			}
		}

		return true;
	}

	/** What was measured, as few boxes. */
	private void boxes(Canvas c, int x, int y, int z) {
		boolean[] left = this.full.clone();

		for (int i = 0; i < left.length; i++) {
			if (!left[i]) {
				continue;
			}

			int xa = i & 7;
			int za = i >> 3 & 7;
			int ya = i >> 6;
			int xb = xa + 1;
			int zb = za + 1;
			int yb = ya + 1;

			while (xb < N && left[ya << 6 | za << 3 | xb]) {
				xb++;
			}

			while (zb < N && all(left, xa, xb, ya, yb, zb, zb + 1)) {
				zb++;
			}

			while (yb < N && all(left, xa, xb, yb, yb + 1, za, zb)) {
				yb++;
			}

			for (int yy = ya; yy < yb; yy++) {
				for (int zz = za; zz < zb; zz++) {
					for (int xx = xa; xx < xb; xx++) {
						left[yy << 6 | zz << 3 | xx] = false;
					}
				}
			}

			c.solid(new AABB(x + xa / (double) N, y + ya / (double) N, z + za / (double) N, x + xb / (double) N, y + yb / (double) N, z + zb / (double) N));
		}
	}

	private static boolean all(boolean[] left, int xa, int xb, int ya, int yb, int za, int zb) {
		for (int y = ya; y < yb; y++) {
			for (int z = za; z < zb; z++) {
				for (int x = xa; x < xb; x++) {
					if (!left[y << 6 | z << 3 | x]) {
						return false;
					}
				}
			}
		}

		return true;
	}

	// --- Cubes ---------------------------------------------------------------------------------------

	/** In the hull, seen by nobody: it keeps the light out. */
	private static BlockState shell(int x, int y, int z, double v) {
		return v < HOLD + 1.2 && Noise.hash(x, y, z, 311) < 0.5F ? OsmaraBlocks.SALT_DIRTY.state() : Noise.hash(x / 2, y / 2, z / 2, 312) < 0.4F ? OsmaraBlocks.HULL_RUST.state() : OsmaraBlocks.HULL_GREY.state();
	}

	/** The salt that came in under the bow's floor, or null. (At the torn ends it lies in drifts: {@link #drift}.) */
	private static BlockState salt(Part p, int x, int y, int z, double u, double s, double v) {
		if (p != BOW || v > MAIN - 0.9) {
			return null;
		}

		double salt = Wreck.GROUND + (22.0 - u) * 0.30 + 0.5 * Math.sin(s * 0.8 + u * 0.5);
		return y + 0.5 < salt ? OsmaraBlocks.SALT_DIRTY.state() : null;
	}

	/**
	 * The wind has laid salt against both torn ends, up to the floor of the main deck: from the great cabin one walks down into the open middle, and from there up
	 * into the galley.
	 */
	private static void drifts(Canvas c) {
		drift(c, BOW, 26.4, -1.4, 1);
		drift(c, STERN, 57.8, -0.6, -1);
	}

	/** A drift: highest at {@code u}, falling away outwards ({@code way}) and to its sides, steep inwards. */
	private static void drift(Canvas c, Part p, double u0, double s0, int way) {
		for (int x = (int) Math.floor(p.at(u0, 0, 0).x) - 14; x <= p.at(u0, 0, 0).x + 14; x++) {
			for (int z = (int) Math.floor(p.base.z) - 9; z <= p.base.z + 9; z++) {
				double u = p.u(x + 0.5, p.base.y + MAIN, z + 0.5);
				double s = z + 0.5 - p.base.z - s0;
				double out = (u - u0) * way;
				// (Its foot winds a little.)
				double across = Math.abs(s + 0.5 * Math.sin(out * 0.55)) / (4.4 - Math.min(0.0, out) * 0.2 + Math.max(0.0, out) * 0.12);
				double top = p.height(x + 0.5, z + 0.5, MAIN) - Decks.THICK - 0.05 - Wreck.GROUND;
				double high = Math.min(top, top + 0.3 - (out > 0.0 ? out * 0.47 : -out * 1.15)) * Math.clamp(1.35 - 1.35 * across * across, 0.0, 1.0) + 0.06 * Math.sin(u * 1.7 + s * 2.3);

				if (high < 0.2) {
					continue;
				}

				int whole = (int) Math.floor(high);
				int rest = (int) Math.round((high - whole) * 8.0);

				for (int y = Wreck.GROUND; y <= Wreck.GROUND + whole; y++) {
					if (!c.open(x, y, z) && !c.get(x, y, z).is(Blocks.BARRIER)) {
						continue;
					}

					if (y < Wreck.GROUND + whole || rest == 8) {
						c.set(x, y, z, Noise.hash(x, y, z, 313) < 0.2F ? OsmaraBlocks.SALT_DIRTY : OsmaraBlocks.SALT);
					} else if (rest > 0 && c.isAir(x, y, z)) {
						c.set(x, y, z, OsmaraBlocks.layer(rest));
					}
				}
			}
		}
	}

	// --- Floors --------------------------------------------------------------------------------------

	private static final double GRID = 0.25;

	private static void floor(Canvas c, Decks.Panel p) {
		Part part = p.part();
		Vec3 a = part.at(p.u0(), 0, p.v0());
		Vec3 b = part.at(p.u1(), 0, p.v0());

		for (int i = (int) Math.floor((a.x - 0.3) * 2.0); i <= (int) Math.ceil((b.x + 0.3) * 2.0); i++) {
			for (int k = (int) Math.floor((a.z - 9.0) * 2.0); k <= (int) Math.ceil((a.z + 9.0) * 2.0); k++) {
				double x = i / 2.0;
				double z = k / 2.0;
				double[] top = {top(p, x, z), top(p, x + GRID, z), top(p, x, z + GRID), top(p, x + GRID, z + GRID)};

				if (!Double.isNaN(top[0] + top[1] + top[2] + top[3]) && Math.abs(top[0] - top[3]) + Math.abs(top[1] - top[2]) < 0.14) {
					slab(c, p, x, z, 2.0 * GRID, (top[0] + top[1] + top[2] + top[3]) / 4.0);
					continue;
				}

				for (int e = 0; e < 4; e++) {
					if (!Double.isNaN(top[e])) {
						slab(c, p, x + (e & 1) * GRID, z + (e >> 1) * GRID, GRID, top[e]);
					}
				}
			}
		}
	}

	private static void slab(Canvas c, Decks.Panel p, double x, double z, double size, double top) {
		double low = p.part().height(x + size / 2.0, z + size / 2.0, p.v0()) - (p.style() == Decks.Style.GRATE ? 0.15 : Decks.THICK);

		if (top > Wreck.GROUND + 0.03) {
			c.solid(new AABB(x, Math.max(Wreck.GROUND, low), z, x + size, top, z + size));
		}
	}

	/** How high one stands on a floor there, its salt and all; NaN: no floor. */
	private static double top(Decks.Panel p, double x, double z) {
		double h = p.part().height(x + GRID / 2.0, z + GRID / 2.0, p.v0());
		double u = p.part().u(x + GRID / 2.0, h, z + GRID / 2.0);
		double s = p.part().s(x + GRID / 2.0, h, z + GRID / 2.0);

		if (!Decks.laid(p, u, s)) {
			return Double.NaN;
		}

		return h + (p.style() == Decks.Style.GRATE ? 0.0 : Decks.salt(p.part(), p.v0(), u, s));
	}
}
