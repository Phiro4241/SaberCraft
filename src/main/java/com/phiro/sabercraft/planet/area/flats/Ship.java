package com.phiro.sabercraft.planet.area.flats;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Noise;

/**
 * Phase 34: how the great wreck lies on the salt: a passenger ship, broken in three; each part leans its own way. Pure numbers,
 * used by the builder ({@link Wreck}) and by the client's models of its skin, frames and seats, so that everything meets.
 *
 * <p>Aboard, a place is told by {@code u} (blocks from the nose on), {@code s} (to the side, positive: what was starboard, the south) and {@code v} (up from the
 * ship's axis). The floors lie at {@link #MAIN}, {@link #UPPER} and {@link #HOLD}.
 */
public final class Ship {
	public static final double MAIN = -0.6;
	public static final double UPPER = 3.7;
	public static final double HOLD = -4.7;
	/** Half the width, the height over and the depth under the axis, where the ship is widest. */
	public static final double W = 8.2;
	public static final double HIGH = 9.8;
	public static final double DEEP = 6.6;
	/** So many points has a side of the section, from the keel to the ridge (about a block apart). */
	public static final int ROWS = 26;
	/** The free frames of the middle part, and how far apart they stand. */
	public static final int FRAMES = 6;
	public static final double FRAME_FIRST = 31.0;
	public static final double FRAME_EVERY = 4.4;

	/** A part of it: from where to where, where its first point's axis is, the way it runs (degrees, 0 east, 90 south), what it lost of its level. */
	public static final class Part {
		public final int index;
		public final double u0;
		public final double u1;
		public final Vec3 base;
		/** Along the ship, to its side, up. */
		public final Vec3 along;
		public final Vec3 side;
		public final Vec3 up;

		Part(int index, double u0, double u1, double x, double y, double z, double way, double pitch, double roll) {
			this.index = index;
			this.u0 = u0;
			this.u1 = u1;
			this.base = new Vec3(x, y, z);
			double a = Math.toRadians(way);
			double p = Math.toRadians(pitch);
			double r = Math.toRadians(roll);
			this.along = new Vec3(Math.cos(a) * Math.cos(p), Math.sin(p), Math.sin(a) * Math.cos(p));
			Vec3 level = new Vec3(-Math.sin(a), 0.0, Math.cos(a));
			// (Up: along x level, turned so that it looks up.)
			Vec3 high = level.cross(this.along).scale(-1.0);

			if (high.y < 0.0) {
				high = high.scale(-1.0);
			}

			this.side = level.scale(Math.cos(r)).add(high.scale(Math.sin(r)));
			this.up = high.scale(Math.cos(r)).subtract(level.scale(Math.sin(r)));
		}

		public Vec3 at(double u, double s, double v) {
			return this.base.add(this.along.scale(u - this.u0)).add(this.side.scale(s)).add(this.up.scale(v));
		}

		public double u(double x, double y, double z) {
			return this.u0 + (x - this.base.x) * this.along.x + (y - this.base.y) * this.along.y + (z - this.base.z) * this.along.z;
		}

		public double s(double x, double y, double z) {
			return (x - this.base.x) * this.side.x + (y - this.base.y) * this.side.y + (z - this.base.z) * this.side.z;
		}

		public double v(double x, double y, double z) {
			return (x - this.base.x) * this.up.x + (y - this.base.y) * this.up.y + (z - this.base.z) * this.up.z;
		}

		/** How high a level of the ship lies over a spot of the map. */
		public double height(double x, double z, double v) {
			return this.base.y + (v - (x - this.base.x) * this.up.x - (z - this.base.z) * this.up.z) / this.up.y;
		}

		/** The yaw of someone who looks along the ship: to the nose, or away from it. */
		public float yaw(boolean toNose) {
			double k = toNose ? -1.0 : 1.0;
			return (float) Math.toDegrees(Math.atan2(-this.along.x * k, this.along.z * k));
		}
	}

	/** The bow with the bridge and the great cabin; the open frames in the middle; the stern with the hold and the engines. */
	public static final Part BOW = new Part(0, 0.0, 28.5, 360.6, 55.2, 565.2, 0.0, 3.0, 6.0);
	public static final Part NAVE = new Part(1, 29.5, 54.5, 394.6, 56.6, 555.4, 47.0, 1.0, -6.0);
	public static final Part STERN = new Part(2, 55.0, 79.5, 423.4, 57.8, 574.6, 0.0, -2.0, -6.0);
	private static final Part[] PARTS = {BOW, NAVE, STERN};

	/** The section's points at full size: side, height. */
	private static final double[][] SECTION = new double[ROWS + 1][2];

	static {
		// Evenly spaced along the curve.
		int n = 4000;
		double[] s = new double[n + 1];
		double[] v = new double[n + 1];
		double[] run = new double[n + 1];

		for (int i = 0; i <= n; i++) {
			double t = i / (double) n;
			v[i] = -DEEP * Math.cos(Math.PI * t) * (t < 0.5 ? 1.0 : 0.0) + HIGH * -Math.cos(Math.PI * t) * (t < 0.5 ? 0.0 : 1.0);
			s[i] = wide(v[i], W, HIGH, DEEP);
			run[i] = i == 0 ? 0.0 : run[i - 1] + Math.hypot(s[i] - s[i - 1], v[i] - v[i - 1]);
		}

		int k = 0;

		for (int j = 0; j <= ROWS; j++) {
			double want = run[n] * j / ROWS;

			while (k < n && run[k] < want) {
				k++;
			}

			SECTION[j][0] = s[k];
			SECTION[j][1] = v[k];
		}

		SECTION[0][0] = 0.0;
		SECTION[ROWS][0] = 0.0;
	}

	private Ship() {
	}

	public static Part part(int index) {
		return PARTS[index];
	}

	private static double wide(double v, double w, double high, double deep) {
		return v < 0.0 ? w * Math.sqrt(Math.max(0.0, 1.0 - Math.pow(-v / deep, 3.2))) : w * Math.max(0.0, 1.0 - Math.pow(v / high, 1.75));
	}

	/** How far the ship tapers at a place: the width, the height, the depth as shares of the full ones. */
	private static double taper(double u, int what) {
		if (u < 11.0) {
			double t = Noise.clamp((11.0 - u) / 11.5, 0.0, 1.0);
			return 1.0 - Math.pow(t, what == 0 ? 2.4 : what == 1 ? 1.7 : 2.0) * (what == 2 ? 0.9 : 1.0);
		}

		if (u > 73.0) {
			double t = (u - 73.0) / 7.0;
			return 1.0 - t * t * (what == 1 ? 0.30 : 0.16);
		}

		return 1.0;
	}

	/** Half the width at a height. */
	public static double wide(double u, double v) {
		return wide(v, W * taper(u, 0), HIGH * taper(u, 1), DEEP * taper(u, 2));
	}

	public static double high(double u) {
		return HIGH * taper(u, 1);
	}

	/** A point of the skin: {@code row} 0 (keel) to {@link #ROWS} (ridge), side -1 or 1; {@code out} blocks outside of it. Returns side and height. */
	public static double[] skin(double u, double row, int side, double out) {
		int j = Math.min(ROWS - 1, (int) row);
		double t = row - j;
		double s = Noise.lerp(t, SECTION[j][0], SECTION[j + 1][0]) * taper(u, 0);
		double v = Noise.lerp(t, SECTION[j][1], SECTION[j + 1][1]);
		v *= taper(u, v < 0.0 ? 2 : 1);

		if (out != 0.0) {
			double[] a = SECTION[Math.max(0, (int) Math.floor(row - 0.5))];
			double[] b = SECTION[Math.min(ROWS, (int) Math.floor(row - 0.5) + 2)];
			double ds = b[0] - a[0];
			double dv = b[1] - a[1];
			double l = Math.max(1.0E-6, Math.hypot(ds, dv));
			s += dv / l * out;
			v -= ds / l * out;
		}

		return new double[] {s * side, v};
	}

	/** How deep a point lies inside the skin (blocks; negative: outside). */
	public static double depth(double u, double s, double v) {
		return depth(u, s, v, new double[1]);
	}

	/** The same; {@code row} gets the row of the skin it lies behind. */
	static double depth(double u, double s, double v, double[] row) {
		double a = Math.abs(s);
		double best = Double.MAX_VALUE;
		double tw = taper(u, 0);
		double th = taper(u, 1);
		double td = taper(u, 2);

		for (int j = 0; j < ROWS; j++) {
			double as = SECTION[j][0] * tw;
			double av = SECTION[j][1] * (SECTION[j][1] < 0.0 ? td : th);
			double es = SECTION[j + 1][0] * tw - as;
			double ev = SECTION[j + 1][1] * (SECTION[j + 1][1] < 0.0 ? td : th) - av;
			double t = Noise.clamp(((a - as) * es + (v - av) * ev) / Math.max(1.0E-9, es * es + ev * ev), 0.0, 1.0);
			double ds = a - as - es * t;
			double dv = v - av - ev * t;
			double d = ds * ds + dv * dv;

			if (d < best) {
				best = d;
				row[0] = j + t;
			}
		}

		best = Math.sqrt(best) / slant(u);
		return v > -DEEP * td && v < HIGH * th && a < wide(u, v) ? best : -best;
	}

	/** So deep inside the skin lies the smooth lining of the rooms: between them is room for the cells that keep light and people out. */
	public static final double IN = 2.45;

	/** The same at a place: the bridge's walls are thin (nothing to hide there: it is all windows). */
	public static double in(double u) {
		return u < BRIDGE ? 0.95 : IN;
	}

	/** The bulkhead behind the bridge. */
	public static final double BRIDGE = 7.6;

	/** How much further the lining lies in towards the nose, where the skin runs aslant. */
	private static double slant(double u) {
		double slope = u < 11.0 ? W * (taper(u + 0.5, 0) - taper(u - 0.5, 0)) : 0.0;
		return Math.sqrt(1.0 + slope * slope * 0.6);
	}

	/** A point of the lining (side, height). Where its two sides meet under the ridge or over the keel it ends: all rows beyond lie in that point. */
	public static double[] lining(double u, double row, int side, double in) {
		double[] q = skin(u, row, 1, -in * slant(u));

		if (q[0] >= 0.0) {
			return new double[] {q[0] * side, q[1]};
		}

		double beyond = row;
		double before = row;
		double step = row > ROWS / 2.0 ? -0.5 : 0.5;

		while (before > 0.0 && before < ROWS + 0.01 && skin(u, before, 1, -in * slant(u))[0] < 0.0) {
			beyond = before;
			before += step;
		}

		for (int i = 0; i < 12; i++) {
			double middle = (before + beyond) / 2.0;

			if (skin(u, middle, 1, -in * slant(u))[0] < 0.0) {
				beyond = middle;
			} else {
				before = middle;
			}
		}

		return new double[] {0.0, skin(u, before, 1, -in * slant(u))[1]};
	}

	/** Half the width of a room at a height: where a point lies so deep inside. */
	public static double half(double u, double v, double deep) {
		if (depth(u, 0.0, v) < deep) {
			return 0.0;
		}

		double a = 0.0;
		double b = W;

		for (int i = 0; i < 18; i++) {
			double m = (a + b) / 2.0;

			if (depth(u, m, v) >= deep) {
				a = m;
			} else {
				b = m;
			}
		}

		return a;
	}

	/** The three shots into the stern's starboard side, one straight row, steeply down: along, row, radius. Whoever goes round the ship sees them. */
	public static final double[][] SHOTS = {{72.4, 15.0, 1.0}, {74.9, 13.4, 1.5}, {77.4, 11.8, 1.0}};
	/** Holes in the skin: part, along, side, height, radius. The first ones were shot into it from outside, the others are rust and salt. */
	private static final double[][] HOLES = {
			shot(0), shot(1), shot(2), {2, 71.6, 3.2, 8.0, 1.5}, {2, 60.6, 7.2, 2.6, 1.0}, {0, 21.4, 6.0, 5.0, 1.4},
			{0, 17.6, -4.4, 6.6, 1.5}, {0, 4.6, -4.4, 2.0, 1.2}, {2, 66.4, -1.6, 9.2, 2.4}, {2, 77.6, -6.0, 4.4, 1.3}, {0, 14.4, 7.9, -2.0, 1.0}, {2, 59.0, -5.4, 5.0, 1.1}};

	private static double[] shot(int i) {
		double[] q = skin(SHOTS[i][0], SHOTS[i][1], 1, 0.0);
		return new double[] {2, SHOTS[i][0], q[0], q[1], SHOTS[i][2]};
	}

	/** How far a point of the starboard skin is from the edge of the nearest shot (blocks; negative: in it). */
	public static double shot(Part part, double u, double s, double v) {
		double least = 99.0;

		for (int i = 0; i < SHOTS.length && part == STERN && s > 0.0; i++) {
			double[] h = HOLES[i];
			least = Math.min(least, Math.sqrt((u - h[1]) * (u - h[1]) + (s - h[2]) * (s - h[2]) + (v - h[3]) * (v - h[3])) - h[4]);
		}

		return least;
	}

	/** What is laid on the skin outside: along, row, size, 1: the ship's sign, 0: scorched. (Round the shots it is black.) */
	public static final double[][] MARKS = {{16.0, 17.2, 4.4, 1}, {SHOTS[1][0], SHOTS[1][1], 7.0, 0}, {SHOTS[0][0], SHOTS[0][1], 5.0, 0}, {SHOTS[2][0], SHOTS[2][1], 5.0, 0},
			{66.4, 17.6, 2.4, 0}, {60.6, 13.8, 4.4, 0}, {71.6, 19.0, 5.0, 0}};

	/** Behind the stern's end: along, to the side, height: the foot of the prop that closes it. */
	public static final double[] TRANSOM = {82.4, 0.0, -1.0};
	/** From here on the stern is closed: plates that bulge out a little, and the bells of the dead engines (side, height, radius). */
	static final double TRANSOM0 = 78.4;
	public static final double TRANSOM1 = 79.62;
	public static final double[][] BELLS = {{-3.9, 0.4, 1.25}, {0.0, 1.6, 1.7}, {3.9, 0.4, 1.25}};

	/** How far the stern's end stands out at a point of it: {@code t} 0 in the middle, 1 at the rim. */
	public static double bulge(double t, double v) {
		return 0.75 * (1.0 - t * t) * Math.clamp((v + 6.0) / 5.0, 0.0, 1.0) * Math.clamp((high(79.5) - v) / 5.0, 0.0, 1.0);
	}

	/** Whether a point lies in the stern's end or in one of its bells. */
	static boolean stern(double u, double s, double v) {
		double wide = v > -DEEP && v < HIGH ? wide(Math.min(u, 79.5), v) : 0.0;

		if (Math.abs(s) < wide && u < TRANSOM1 + bulge(Math.abs(s) / wide, v)) {
			return true;
		}

		for (double[] bell : BELLS) {
			if (u < 81.45 && Math.hypot(s - bell[0], v - bell[1]) < bell[2] * 1.06) {
				return true;
			}
		}

		return false;
	}

	/** Where such a picture's prop stands: outside before it. */
	public static Vec3 markFoot(Part p, int index, int side) {
		double[] at = MARKS[index];
		double[] f = skin(at[0], at[1], side, 0.9);
		return p.at(at[0], f[0], f[1]).subtract(0.0, at[2] * 0.7, 0.0);
	}

	private static double wild(double s, double v) {
		return 1.6 * Math.sin(s * 0.9 + v * 0.7) + 1.1 * Math.sin(v * 1.7 - s * 0.6) + 0.5 * Math.sin(s * 2.9 + v * 2.3);
	}

	/** How far a point lies inside a gap (blocks; negative: how far beside one): torn ends, holes. The doors: {@link #door}. */
	public static double gap(Part part, double u, double s, double v) {
		double most = -99.0;

		if (part == BOW) {
			// (The roof reaches further than the floor.)
			most = u - (26.7 + wild(s, v) * 0.36 + Math.max(0.0, v) * 0.10);
		} else if (part == STERN) {
			most = 56.7 - wild(s, v) * 0.36 - Math.max(0.0, v - 3.0) * 0.12 - u;
		}

		for (double[] h : HOLES) {
			if (h[0] == part.index) {
				double d = Math.sqrt((u - h[1]) * (u - h[1]) + (s - h[2]) * (s - h[2]) + (v - h[3]) * (v - h[3]));

				if (d < h[4] + 2.5) {
					most = Math.max(most, h[4] - d + 0.35 * Math.sin(Math.atan2(v - h[3], u - h[1]) * 5.0 + h[1]) * h[4] * 0.6);
				}
			}
		}

		return most;
	}

	/** The hold in the stern: open from side to side, from the salt to the roof. */
	public static final double BAY0 = 62.4;
	public static final double BAY1 = 70.8;
	/** The passengers' door on the port side: along, and the rows its opening takes (the hull leans in: inside it ends lower than outside). */
	public static final double DOOR0 = 9.0;
	public static final double DOOR1 = 12.0;
	private static final int DOOR_LOW = 23;
	private static final int DOOR_HIGH = 34;
	private static final int BAY_HIGH = 32;

	/** Whether a piece of the {@link Hull} belongs to an opening that was built so. */
	static boolean door(Part part, int side, int i, int j) {
		return part == BOW ? side < 0 && i >= DOOR0 * 2.0 && i < DOOR1 * 2.0 && j >= DOOR_LOW && j < DOOR_HIGH
				: part == STERN && i >= Math.ceil(BAY0 * 2.0 + 1.0) && i < Math.floor(BAY1 * 2.0 - 1.0) && j < BAY_HIGH;
	}

	/** Whether a piece lies beside such an opening: its edge is straight. */
	static boolean neat(Part part, int side, int i, int j) {
		return door(part, side, i + 1, j) || door(part, side, i - 1, j) || door(part, side, i, j + 1) || door(part, side, i, j - 1);
	}

	/** Whether a piece of the {@link Hull} is glass: the windows of the great cabin, of the galley, of the room of the engines; the bridge's great panes. */
	static boolean glass(Part part, int i, int j) {
		int u = Math.floorDiv(i, 2);

		if (part == BOW) {
			return canopy(part, u, j / 2) || j >= 26 && j < 30 && u >= 13 && u <= 24 && u % 2 == 1 || j >= 37 && j < 39 && u >= 15 && u <= 23 && u % 4 == 3;
		}

		return part == STERN && j >= 26 && j < 30 && (u == 58 || u == 60);
	}

	/** Whether a piece (a block along, a row) belongs to the bridge's glass. */
	public static boolean canopy(Part part, int u, int row) {
		return part == BOW && u >= 2 && u <= 6 && row >= 13 && row <= 16 + (u >= 4 ? 1 : 0);
	}

	/** So deep behind the skin sit the panes of the windows. */
	public static final double PANE = 0.12;
	/** How deep a girder of the middle part is, and half how wide. */
	public static final double GIRDER_DEEP = 0.95;
	public static final double GIRDER_HALF = 0.26;

	/** Where a frame of the middle part stands. */
	public static double frame(int i) {
		return FRAME_FIRST + i * FRAME_EVERY;
	}

	/** Which way the skin looks at a row: the angle of its normal over the level, in the ship's own axes (degrees), for windows set into it. */
	public static double lean(double u, double row) {
		double[] a = skin(u, row - 0.5, 1, 0.0);
		double[] b = skin(u, row + 0.5, 1, 0.0);
		return Math.toDegrees(Math.atan2(a[0] - b[0], b[1] - a[1]));
	}

	// --- Pieces: where the models of skin and frames hang --------------------------------------------

	/** The rows of the pieces of a side, from below to the ridge. */
	public static final int[] ROW_CUTS = {3, 10, 18, ROWS};
	/** So long is a piece of the skin. */
	public static final int PIECE = 4;
	public static final int FRAME_PIECES = 6;

	/** How many pieces the skin of a closed part has: along, times three rows, times two sides. */
	public static int pieces(Part p) {
		return pieceCount(p) * 6;
	}

	private static int pieceCount(Part p) {
		return (int) Math.ceil((p.u1 - pieceFrom(p, 0)) / PIECE);
	}

	/** Where along the ship a piece begins; its rows, its side. */
	public static int pieceFrom(Part p, int piece) {
		return (p == BOW ? -1 : (int) Math.floor(p.u0)) + piece / 6 * PIECE;
	}

	/** The foot of a piece: outside before it, a little lower than its lowest edge (null: nothing left of it). */
	public static @org.jspecify.annotations.Nullable Vec3 pieceFoot(Part p, int piece) {
		int band = piece % 6 / 2;
		int side = piece % 2 == 0 ? -1 : 1;
		double u = Math.min(pieceFrom(p, piece) + PIECE / 2.0, p.u1 - 0.5);
		return foot(p, u, side, ROW_CUTS[band], ROW_CUTS[band + 1], 0.9);
	}

	private static Vec3 foot(Part p, double u, int side, int row0, int row1, double out) {
		double low = Double.MAX_VALUE;

		for (int row = row0; row <= row1; row++) {
			for (int e = -1; e <= 1; e++) {
				double[] q = skin(u + e * 2.0, row, side, 0.0);
				low = Math.min(low, p.at(u + e * 2.0, q[0], q[1]).y);
			}
		}

		// Outside: beside its widest row, so that the foot stands in the open.
		double[] q = skin(u, out > 0.0 ? Math.clamp(12, row0, row1) : (row0 + row1) / 2.0, side, out);
		Vec3 at = p.at(u, q[0], q[1]);
		return new Vec3(at.x, Math.max(Wreck.GROUND + 0.02, low - 0.55), at.z);
	}

	/** A frame's piece: 0 to 2 the northern side from below to the ridge, 3 to 5 the southern. */
	public static Vec3 frameFoot(int frame, int piece) {
		return foot(NAVE, frame(frame), piece < 3 ? -1 : 1, ROW_CUTS[piece % 3], ROW_CUTS[piece % 3 + 1], -1.7);
	}

	/** Between two frames: plates and bars. */
	public static Vec3 bayFoot(int bay, int side, int band) {
		return foot(NAVE, frame(bay) + FRAME_EVERY / 2.0, side, ROW_CUTS[band], ROW_CUTS[band + 1], -1.2);
	}

	/** Whether a frame has lost its piece there. */
	public static boolean brokenFrame(int frame, int side, double row) {
		return frame == 3 && side > 0 && row > 19.4 || frame == 5 && side < 0 && row > 14.2 || frame == 0 && side > 0 && row > 22.6 && row < 25.0;
	}

	/** Whether plates still hang on the middle part at a point (positive: yes, about blocks). */
	public static double plate(double u, double s, double v) {
		double w = wild(u * 0.9 + (s > 0 ? 7.0 : 0.0), v * 0.8);
		double low = -1.4 + w * 0.9 - v;
		double roof = v > 5.0 ? 1.1 - Math.hypot((u - (s > 0 ? 37.0 : 46.0)) * 0.42, v - 7.6) + w * 0.25 : -9.0;
		double middle = v > -2.0 && v < 5.0 ? 1.0 - Math.hypot((u - (s > 0 ? 50.6 : 34.4)) * 0.5, (v - 1.6) * 0.6) + w * 0.3 : -9.0;
		return Math.max(low, Math.max(roof, middle));
	}

	/** How the smooth skin is bent where it is torn: blocks outwards. */
	public static double bend(double u, double s, double v, double gap) {
		double near = Noise.clamp(1.0 + gap / 1.6, 0.0, 1.0);
		return near * near * (0.25 + 0.55 * Math.sin(u * 2.3 + s * 1.1 + v * 1.9));
	}
}
