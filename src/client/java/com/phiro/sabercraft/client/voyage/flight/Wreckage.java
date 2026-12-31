package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.joml.Vector3f;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.voyage.craft.Destroyer;
import com.phiro.sabercraft.client.voyage.craft.Ties;

/**
 * Phase 34: the three star destroyers that lie one behind the other, each only a piece of what it was: one has
 * lost its point, the next one both ends and its whole back, of the last one the stern is left with the city
 * and the bridge on it. The way through them ({@link Route}) runs inside; this is everything round it: plates
 * and craters, decks where the hull broke, the open trench with its terraces, engines, the tower; and what a
 * ship touches that comes from outside.
 *
 * <p>Each piece is a wedge like the {@link Destroyer}, in its own measure: moved and rolled a little.
 */
final class Wreckage extends Hulk {
	/** Half the height of the edge; how much wider, higher and deeper a wedge gets with every block. */
	private static final float EDGE = 22.0F;
	private static final float SPREAD = 0.31F;
	private static final float UP = 0.060F;
	private static final float DOWN = 0.052F;
	/** The rooms behind the walls of the way are so deep. */
	static final float ROOMS = 10.0F;
	/** A trench opens above the way: a slope first, then terraces, so much wider with every block up. */
	private static final float BEACH = 15.0F;
	private static final float TERRACE = 0.8F;

	private static final float CELL = 15.0F;
	private static final float DECK = 11.0F;
	private static final float PLATE_X = 32.0F;
	private static final float PLATE_Z = 38.0F;
	private static final float PIT = 9.0F;
	/** How thick the armour is where one sees its edge. */
	private static final float PLATE = 2.4F;
	private static final float ROW = 20.0F;

	private static final Destroyer.Look LOOK = Destroyer.Look.DEAD;
	private static final int DEEP = 0x34363B;
	/** What the planet and the stars throw onto the side the sun does not reach. */
	private static final float FILL = 0.56F;

	/** One piece: from and to along the way, where its point was, moved and rolled. */
	private record Part(float from, float to, float point, float x, float y, float roll) {
		float half(float z) {
			return SPREAD * (z - this.point);
		}

		float roof(float x, float z) {
			return EDGE + Math.max(0.0F, UP * (z - this.point) - Math.abs(x) * UP / SPREAD);
		}

		float keel(float x, float z) {
			return -EDGE - Math.max(0.0F, DOWN * (z - this.point) - Math.abs(x) * DOWN / SPREAD);
		}

		/** From the world into its own measure (z stays). */
		Vector3f in(double wx, double wy, double wz) {
			double c = Math.cos(Math.toRadians(this.roll));
			double s = Math.sin(Math.toRadians(this.roll));
			double dx = wx - this.x;
			double dy = wy - this.y;
			return new Vector3f((float) (dx * c + dy * s), (float) (dy * c - dx * s), (float) wz);
		}

		Vec3 out(double lx, double ly, double lz) {
			double c = Math.cos(Math.toRadians(this.roll));
			double s = Math.sin(Math.toRadians(this.roll));
			return new Vec3(lx * c - ly * s, lx * s + ly * c, lz);
		}

		MeshBuilder pen(MeshBuilder b) {
			return b.translate(this.x, this.y, 0.0).rotateZ(this.roll);
		}
	}

	private static final Part[] PARTS = {new Part(1489.0F, 1990.0F, 790.0F, 0.0F, 17.0F, 7.0F), new Part(2110.0F, 2762.0F, 1130.0F, 4.0F, 9.0F, -4.0F), new Part(2888.0F, 3562.0F, 1566.0F, -4.0F, 6.0F, 4.0F)};
	/** Where something struck them: piece, x, z, how large, on the back (1) or below (0). */
	private static final float[][] CRATERS = {{0, -120, 1640, 70, 1}, {0, 170, 1840, 95, 1}, {0, 40, 1700, 60, 0}, {0, -190, 1900, 80, 0}, {1, 260, 2230, 100, 1}, {1, -300, 2480, 130, 1}, {1, 330, 2660, 90, 1}, {1, -60, 2300, 120, 0}, {1, 200, 2620, 110, 0},
			{2, 410, 3080, 120, 1}, {2, -430, 3300, 110, 1}, {2, -60, 3040, 130, 0}, {2, 300, 3380, 140, 0}};
	/** The city of the last one, tier by tier: stern and bow end, half widths there, foot and top. */
	private static final float[][] CITY = {{3546, 2962, 296, 104, 60, 204}, {3550, 3066, 232, 84, 200, 246}, {3552, 3168, 172, 74, 242, 288}, {3554, 3256, 128, 70, 284, 330}};
	/** Neck and bridge: x0 y0 z0 x1 y1 z1. */
	private static final float[][] TOWER = {{-96, 326, 3290, 96, 452, 3500}, {-204, 448, 3258, 118, 516, 3522}, {-170, 512, 3300, 104, 552, 3480}};

	private final Route way;
	/** Along the middle piece, at each ring and side: the wall's edge there (x, y) and the end of the slope. */
	private final float[][][] rim;

	Wreckage(Route way) {
		super(new Vec3(0.0, 20.0, 2530.0), 0.0, 1.0, null);
		this.way = way;
		this.rim = new float[way.rings][][];
		Part p = PARTS[1];

		for (int i = 0; i < way.rings; i++) {
			float half = way.sector(i);

			if (way.at[i].z < p.from - 24.0F || way.at[i].z > p.to + 24.0F) {
				continue;
			}

			this.rim[i] = new float[2][];

			for (int k = 0; k < 2; k++) {
				double s = k == 0 ? -1.0 : 1.0;
				// (The wall ends with its last whole piece.)
				double last = way.rim(i);
				Vec3 edge = way.at[i].add(way.left[i].scale(s * Math.sin(last) * way.wide[i])).add(way.up[i].scale(Math.cos(last) * way.wide[i]));
				Vec3 beach = way.at[i].add(way.left[i].scale(s * Math.sin(half + 0.06) * (way.wide[i] + BEACH))).add(way.up[i].scale(Math.cos(half + 0.06) * (way.wide[i] + BEACH)));
				Vector3f a = p.in(edge.x, edge.y, edge.z);
				Vector3f c = p.in(beach.x, beach.y, beach.z);
				this.rim[i][k] = new float[] {(float) s * a.x, a.y, (float) s * c.x, c.y};
			}
		}
	}

	/** Whether there is a ship round the way at that place, not the space between two. */
	static boolean within(double z) {
		for (Part p : PARTS) {
			if (z >= p.from && z <= p.to) {
				return true;
			}
		}

		return false;
	}

	private int ring(float z) {
		int best = 0;

		for (int i = 0; i < this.way.rings; i++) {
			if (Math.abs(this.way.at[i].z - z) < Math.abs(this.way.at[best].z - z)) {
				best = i;
			}
		}

		return best;
	}

	/** How far to a side (its own measure, counted outwards) the trench is open at a height; -999: not at all. */
	private float trench(int side, int ring, float y) {
		float[][] r = this.rim[ring];

		if (r == null) {
			return -999.0F;
		}

		float[] e = r[side < 0 ? 0 : 1];
		return y < e[1] ? -999.0F : y < e[3] ? Mth.lerp((y - e[1]) / Math.max(0.1F, e[3] - e[1]), e[0], e[2]) : e[2] + (y - e[3]) * TERRACE;
	}

	/** Where the back begins beside the trench. */
	private float brink(int side, float z) {
		int ring = this.ring(z);
		Part p = PARTS[1];
		float x = 0.0F;

		// (Where the terraces come up through the back.)
		for (int i = 0; i < 6; i++) {
			x = this.trench(side, ring, p.roof(x, z));
		}

		return Math.max(0.0F, x);
	}

	// --- To bump into ------------------------------------------------------------------------------------------

	@Override
	@org.jspecify.annotations.Nullable Vec3 touch(Vec3 world, double room) {
		float m = (float) room;

		for (int k = 0; k < PARTS.length; k++) {
			Part p = PARTS[k];

			if (world.z < p.from - m || world.z > p.to + m) {
				continue;
			}

			Vector3f l = p.in(world.x, world.y, world.z);
			float side = l.x < 0.0F ? -1.0F : 1.0F;
			float far = Math.abs(l.x);
			float z = Mth.clamp(l.z, p.from, p.to);

			if (far < p.half(z) + m && l.y < p.roof(l.x, z) + m && l.y > p.keel(l.x, z) - m) {
				Route.Place on = this.way.find(world);

				if (on.out() < this.way.wide(on.along()) + 0.5) {
					// (In the way itself, or at one of its mouths.)
					return null;
				}

				if (k == 1 && far < this.trench((int) side, this.ring(l.z), l.y) - m) {
					return null;
				}

				Vector3f best = new Vector3f(0.0F, p.roof(l.x, z) + m - l.y, 0.0F);
				best = shorter(best, 0.0F, p.keel(l.x, z) - m - l.y, 0.0F);
				best = shorter(best, side * (p.half(z) + m - far), 0.0F, 0.0F);
				best = shorter(best, 0.0F, 0.0F, p.from - m - l.z);
				best = shorter(best, 0.0F, 0.0F, p.to + m - l.z);
				return p.out(best.x, best.y, best.z);
			}

			if (k == 2) {
				for (float[] t : CITY) {
					float w = t[3] + (t[2] - t[3]) * (l.z - t[1]) / (t[0] - t[1]);

					if (l.z > t[1] - m && l.z < t[0] + m && far < w + m && l.y > t[4] && l.y < t[5] + m) {
						Vector3f best = new Vector3f(0.0F, t[5] + m - l.y, 0.0F);
						best = shorter(best, side * (w + m - far), 0.0F, 0.0F);
						best = shorter(best, 0.0F, 0.0F, t[1] - m - l.z);
						best = shorter(best, 0.0F, 0.0F, t[0] + m - l.z);
						return p.out(best.x, best.y, best.z);
					}
				}

				for (float[] t : TOWER) {
					if (l.x > t[0] - m && l.x < t[3] + m && l.y > t[1] - m && l.y < t[4] + m && l.z > t[2] - m && l.z < t[5] + m) {
						Vector3f best = new Vector3f(0.0F, t[4] + m - l.y, 0.0F);
						best = shorter(best, t[3] + m - l.x, 0.0F, 0.0F);
						best = shorter(best, t[0] - m - l.x, 0.0F, 0.0F);
						best = shorter(best, 0.0F, 0.0F, t[2] - m - l.z);
						best = shorter(best, 0.0F, 0.0F, t[5] + m - l.z);
						return p.out(best.x, best.y, best.z);
					}
				}
			}
		}

		return null;
	}

	private static Vector3f shorter(Vector3f best, float x, float y, float z) {
		return x * x + y * y + z * z < best.lengthSquared() ? new Vector3f(x, y, z) : best;
	}

	// --- Drawing -------------------------------------------------------------------------------------------------

	private static MeshBuilder hull(MeshBuilder b) {
		return b.layer(Layer.SOLID).worldLight();
	}

	private static int shade(int colour, float k) {
		return Sparks.shade(colour, Math.min(1.0F, k));
	}

	/** Burnt metal has holes: something dark lies behind it. */
	private static void behind(MeshBuilder b, Vector3f out, float far, Vector3f... points) {
		List<Vector3f> back = new ArrayList<>();

		for (Vector3f p : points) {
			back.add(new Vector3f(p).add(new Vector3f(out).mul(-far)));
		}

		hull(b).colour(0x4A4C52).fit(ShipsTiles.CAPITAL_TRENCH);

		if (back.size() == 4) {
			b.quad(back.get(0), back.get(1), back.get(2), back.get(3), 0, 0, 1, 1, out);
		} else {
			b.tile(ShipsTiles.CAPITAL_TRENCH, 26.0F).polyFacing(back, out);
		}
	}

	private static int hash(int a, int c, int d, int e) {
		int h = a * 73856093 ^ c * 19349663 ^ d * 83492791 ^ e * 49979687;
		h ^= h >>> 13;
		h *= 0x5bd1e995;
		return h >>> 9;
	}

	/** One of the three. */
	void draw(MeshBuilder b, int k) {
		b.space(SpaceSky.SUN, FILL).push();
		Part p = PARTS[k];
		p.pen(b);

		for (int up = 0; up < 2; up++) {
			for (int side = -1; side <= 1; side += 2) {
				this.armour(b, k, side, up == 1);
			}
		}

		for (int side = -1; side <= 1; side += 2) {
			seam(b, p, side, 5L + k);
		}

		this.section(b, k, true);

		if (k < 2) {
			this.section(b, k, false);
		} else {
			this.stern(b, p);
			city(b, p);
			tower(b);
		}

		if (k == 1) {
			this.terraces(b, -1);
			this.terraces(b, 1);
		}

		b.pop();
		hull(b).white();
	}

	// ... the plates ...

	private static float crater(int k, float x, float z, boolean up) {
		float in = 0.0F;

		for (float[] c : CRATERS) {
			if (c[0] == k && c[4] > 0.5F == up) {
				in = Math.max(in, 1.0F - (float) Math.hypot(x - c[1], z - c[2]) / c[3]);
			}
		}

		return in;
	}

	/** Whether that plate has gone. */
	private static boolean gone(int k, int side, boolean up, int i, int j) {
		Part p = PARTS[k];
		float z = p.from + (j + 0.5F) * PLATE_Z;
		float in = crater(k, side * (i + 0.5F) * PLATE_X, z, up);
		int h = hash(k * 4 + (up ? 2 : 0) + (side + 1) / 2, i, j, 7) % 100;
		float end = Math.min(z - p.from, p.to - z);
		return h < 5 + (in > 0.0F ? 30 + in * 130 : 0) + (end < 46.0F ? 26 : 0);
	}

	private Vector3f plate(Part p, int side, boolean up, float x, float z, float in) {
		float w = p.half(z);
		float least = p == PARTS[1] && up ? this.brink(side, z) : 0.0F;
		float at = Math.min(w, Math.max(least, x));
		return new Vector3f(side * at, up ? p.roof(at, z) - in : p.keel(at, z) + in, z);
	}

	private void armour(MeshBuilder b, int k, int side, boolean up) {
		Part p = PARTS[k];
		int columns = Mth.ceil(p.half(p.to) / PLATE_X);
		int rows = Mth.ceil((p.to - p.from) / PLATE_Z);
		Vector3f out = new Vector3f(side * (up ? UP : DOWN) / SPREAD, up ? 1.0F : -1.0F, -(up ? UP : DOWN)).normalize();

		for (int j = 0; j < rows; j++) {
			float z0 = p.from + j * PLATE_Z;
			float z1 = Math.min(p.to, z0 + PLATE_Z);

			for (int i = 0; i < columns; i++) {
				Vector3f[] c = {this.plate(p, side, up, i * PLATE_X, z0, 0.0F), this.plate(p, side, up, (i + 1) * PLATE_X, z0, 0.0F), this.plate(p, side, up, (i + 1) * PLATE_X, z1, 0.0F), this.plate(p, side, up, i * PLATE_X, z1, 0.0F)};

				if (Math.abs(c[1].x - c[0].x) + Math.abs(c[2].x - c[3].x) < 0.5F) {
					continue;
				}

				int h = hash(k * 4 + (up ? 2 : 0) + (side + 1) / 2, i, j, 3);
				float in = crater(k, side * (i + 0.5F) * PLATE_X, (z0 + z1) * 0.5F, up);
				float soot = in > -0.35F ? 0.62F + Math.max(0.0F, -in) : 1.0F;

				if (gone(k, side, up, i, j)) {
					this.pit(b, k, side, up, i, j, c, out, h, soot);
					continue;
				}

				int tone = h % 8;
				int tint = shade(up ? tone < 3 ? LOOK.grey() : LOOK.pale() : LOOK.belly(), (0.90F + 0.025F * tone) * Math.min(1.0F, soot));
				hull(b).colour(tint);
				boolean end = j == 0 || j == rows - 1;

				if (end) {
					// (What is left of it at the break: longer here, shorter there.)
					float more = (h >> 4) % 17 - 4.0F;
					Vector3f on = new Vector3f(0.0F, 0.0F, j == 0 ? -more : more);
					c[j == 0 ? 0 : 2].add(on);
					c[j == 0 ? 1 : 3].add(new Vector3f(on).mul(0.3F + (h >> 9) % 10 * 0.1F));
				} else if (h % 23 == 4) {
					// Bent up at one corner.
					c[(h >> 5) % 4].add(new Vector3f(out).mul(4.0F + (h >> 7) % 5));
					end = true;
				}

				int tile = in > 0.0F || h % 29 == 3 ? ShipsTiles.BURNT : ShipsTiles.WEDGE_PLATE;

				if (tile == ShipsTiles.BURNT) {
					behind(b, out, 1.2F, c);
					hull(b).colour(tint);
				}

				float size = tile == ShipsTiles.BURNT ? 15.0F : tone % 2 == 0 ? 38.0F : 27.0F;

				if (end) {
					// (No longer flat, and one sees how thick it is.)
					slab(b, c, out, PLATE, tile, size, tint);
				} else {
					b.twoSided(tile == ShipsTiles.BURNT).tile(tile, size).polyFacing(List.of(c), out).twoSided(false);
				}

				if (h % 13 == 5) {
					// A housing, a hatch, the foot of a gun.
					Vector3f m = new Vector3f(c[0]).add(c[1]).add(c[2]).add(c[3]).mul(0.25F);
					float s = 2.0F + (h >> 6) % 5;
					float y = (up ? 1.0F : -1.0F) * (1.5F + (h >> 8) % 4);
					hull(b).colour(shade(LOOK.grey(), 0.8F * soot)).tile(ShipsTiles.WEDGE_FINE, 13.0F).box(m.x - s, Math.min(m.y - y, m.y + y), m.z - s * 1.8F, m.x + s, Math.max(m.y - y, m.y + y), m.z + s * 1.8F);
				}
			}
		}

		hull(b).white();
	}

	/** Where a plate has gone: what lies below it, and the edges of those round it. */
	private void pit(MeshBuilder b, int k, int side, boolean up, int i, int j, Vector3f[] c, Vector3f out, int h, float soot) {
		Vector3f down = new Vector3f(0.0F, up ? -PIT : PIT, 0.0F);
		Vector3f[] d = new Vector3f[4];

		for (int n = 0; n < 4; n++) {
			d[n] = new Vector3f(c[n]).add(down);
		}

		int kind = h % 5;
		hull(b).colour(shade(kind == 0 ? 0x8A7A6C : kind < 3 ? 0x74777D : 0x9A9CA0, Math.min(1.0F, soot + 0.1F))).tile(kind == 0 ? ShipsTiles.RUST : kind == 1 ? ShipsTiles.INNER : kind == 2 ? ShipsTiles.CAPITAL_TRENCH : ShipsTiles.DECKS, kind == 1 ? 11.0F : 26.0F);
		int last = Mth.ceil((PARTS[k].to - PARTS[k].from) / PLATE_Z) - 1;
		// (At a break one looks in below it.)
		b.twoSided(j == 0 || j == last).polyFacing(List.of(d), out).twoSided(false);
		int[][] next = {{i, j - 1}, {i + 1, j}, {i, j + 1}, {i - 1, j}};

		for (int n = 0; n < 4; n++) {
			if (next[n][1] < 0 || next[n][1] > last) {
				continue;
			}

			if (next[n][0] >= 0 && gone(k, side, up, next[n][0], next[n][1])) {
				continue;
			}

			Vector3f p = c[n];
			Vector3f q = c[(n + 1) % 4];

			if (p.distanceSquared(q) < 0.2F) {
				continue;
			}

			Vector3f to = new Vector3f(c[0]).add(c[1]).add(c[2]).add(c[3]).mul(0.25F).sub(new Vector3f(p).add(q).mul(0.5F));
			// The armour, as thick as it is, and what carries it.
			Vector3f p1 = new Vector3f(p).lerp(d[n], PLATE / PIT);
			Vector3f q1 = new Vector3f(q).lerp(d[(n + 1) % 4], PLATE / PIT);
			b.colour(shade(0xA6A8AE, Math.min(1.0F, soot + 0.15F))).tile(ShipsTiles.PLATE, 12.0F).polyFacing(List.of(p, q, q1, p1), to);
			b.colour(0x5E6066).tile(ShipsTiles.CAPITAL_TRENCH, 14.0F).twoSided(j == 0 || j == last).polyFacing(List.of(p1, q1, d[(n + 1) % 4], d[n]), to).twoSided(false);
		}

		// Girders across it, one of them hanging loose.
		if (h % 3 > 0) {
			Vector3f a = new Vector3f(c[0]).lerp(c[1], 0.5F).add(new Vector3f(down).mul(0.35F));
			Vector3f e = new Vector3f(c[3]).lerp(c[2], 0.5F).add(new Vector3f(down).mul(h % 3 == 1 ? 0.35F : 0.95F));
			b.fit(ShipsTiles.PLATE).colour(0x86888E).pipe(0.9F, 4, a.x, a.y, a.z, e.x, e.y, e.z);
			a = new Vector3f(c[0]).lerp(c[3], 0.4F).add(new Vector3f(down).mul(0.35F));
			e = new Vector3f(c[1]).lerp(c[2], 0.6F).add(new Vector3f(down).mul(0.35F));
			b.pipe(0.7F, 4, a.x, a.y, a.z, e.x, e.y, e.z);
		}
	}

	/** The seam round the edge, set back between the plates: dead machines in it. */
	private static void seam(MeshBuilder b, Part p, int side, long seed) {
		float turn = (float) Math.toDegrees(Math.atan(SPREAD));
		float l = (p.to - p.from) * (float) Math.sqrt(1.0 + SPREAD * SPREAD);
		b.push().translate(side * p.half(p.from), 0.0, p.from).rotateY(side * turn);
		Vector3f out = new Vector3f(side, 0.0F, 0.0F);
		float y = EDGE - 5.0F;

		for (int up = -1; up <= 1; up += 2) {
			hull(b).colour(LOOK.grey()).tile(ShipsTiles.WEDGE_PLATE, 27.0F).polyFacing(List.of(new Vector3f(0.0F, up * y, 0.0F), new Vector3f(0.0F, up * y, l), new Vector3f(0.0F, up * EDGE, l), new Vector3f(0.0F, up * EDGE, 0.0F)), out);
			b.colour(DEEP).tile(ShipsTiles.CAPITAL_TRENCH, 16.0F).polyFacing(List.of(new Vector3f(0.0F, up * y, 0.0F), new Vector3f(0.0F, up * y, l), new Vector3f(-side * 16.0F, up * y, l), new Vector3f(-side * 16.0F, up * y, 0.0F)), new Vector3f(0.0F, -up, 0.0F));
		}

		b.colour(0x7C7E84).tile(ShipsTiles.DECKS, 30.0F).polyFacing(List.of(new Vector3f(-side * 14.0F, -y, 0.0F), new Vector3f(-side * 14.0F, -y, l), new Vector3f(-side * 14.0F, y, l), new Vector3f(-side * 14.0F, y, 0.0F)), out);
		Random r = new Random(seed * 17L + side);

		for (float z = 2.0F; z < l - 24.0F;) {
			float w = 5.0F + r.nextFloat() * 20.0F;
			float h = 2.0F + r.nextFloat() * 6.0F;
			float m = (r.nextFloat() - 0.5F) * 2.0F * (y - h);
			float in = 1.0F + r.nextFloat() * 9.0F;
			int kind = r.nextInt(6);
			hull(b).colour(kind < 2 ? LOOK.dark() : shade(LOOK.grey(), 0.8F)).tile(kind % 2 == 0 ? ShipsTiles.WEDGE_FINE : ShipsTiles.CAPITAL_TRENCH, 14.0F);
			b.box(Math.min(-side * in, -side * 14.0F), m - h, z, Math.max(-side * in, -side * 14.0F), m + h, z + w, MeshBuilder.ALL & ~(side > 0 ? MeshBuilder.WEST : MeshBuilder.EAST));
			z += w * (0.6F + r.nextFloat() * 0.8F);
		}

		b.pop();
		hull(b).white();
	}

	// ... where it broke ...

	/** What is left of all its decks at a break, and what sticks out of them. */
	private void section(MeshBuilder b, int k, boolean start) {
		Part p = PARTS[k];
		float at = start ? p.from : p.to;
		float to = start ? -1.0F : 1.0F;
		int ring = this.ring(at);
		Vector3f hole = p.in(this.way.at[ring].x, this.way.at[ring].y, at);
		float room = this.way.wide[ring] + ROOMS;
		float half = p.half(at);
		int columns = Mth.ceil(half / CELL);
		int low = Mth.floor(p.keel(0.0F, at) / DECK);
		int high = Mth.ceil(p.roof(0.0F, at) / DECK);
		Vector3f out = new Vector3f(0.0F, 0.0F, to);
		float[][] deep = new float[columns * 2][high - low];

		for (int j = low; j < high; j++) {
			Random r = new Random(hash(k * 2 + (start ? 1 : 0), j, 5, 11));
			float d = r.nextFloat() * 20.0F;

			for (int i = -columns; i < columns; i++) {
				if (r.nextInt(3) == 0) {
					d = Mth.clamp(d + (r.nextFloat() - 0.5F) * 34.0F, 0.0F, 30.0F);
				}

				deep[i + columns][j - low] = d;
			}
		}

		boolean[][] open = new boolean[columns * 2][high - low];

		for (int j = low; j < high; j++) {
			for (int i = -columns; i < columns; i++) {
				float x0 = Mth.clamp(i * CELL, -half, half);
				float x1 = Mth.clamp((i + 1) * CELL, -half, half);
				float y0 = j * DECK;
				float y1 = y0 + DECK;
				float mx = (x0 + x1) * 0.5F;
				float my = (y0 + y1) * 0.5F;
				open[i + columns][j - low] = x1 - x0 >= 0.5F && y0 <= Math.max(p.roof(x0, at), p.roof(x1, at)) && y1 >= Math.min(p.keel(x0, at), p.keel(x1, at)) && Math.hypot(mx - hole.x, my - hole.y) >= room + 1.0F
						&& (k != 1 || Math.abs(mx) >= this.trench(mx < 0.0F ? -1 : 1, ring, my) + 2.0F);
			}
		}

		for (int j = low; j < high; j++) {
			for (int i = -columns; i < columns; i++) {
				int m = i + columns;
				int n = j - low;

				if (!open[m][n]) {
					continue;
				}

				float x0 = Mth.clamp(i * CELL, -half, half);
				float x1 = Mth.clamp((i + 1) * CELL, -half, half);
				float y0 = j * DECK;
				float y1 = y0 + DECK;
				float a0 = Math.max(y0, p.keel(x0, at));
				float a1 = Math.max(y0, p.keel(x1, at));
				float c0 = Math.max(a0, Math.min(y1, p.roof(x0, at)));
				float c1 = Math.max(a1, Math.min(y1, p.roof(x1, at)));
				float d = deep[m][n];
				float z = at - to * d;
				int h = hash(k * 2 + (start ? 1 : 0), i, j, 13);
				int kind = h % 12;
				float dark = 1.0F - d * 0.012F;
				hull(b).colour(shade(kind == 0 ? 0xB89E88 : kind < 5 ? 0xD0D2D8 : 0xBCBEC4, dark));
				int tile = kind == 0 ? ShipsTiles.RUST : kind < 4 ? ShipsTiles.CORRIDOR : kind == 4 ? ShipsTiles.INNER : kind == 5 ? ShipsTiles.BURNT : ShipsTiles.DECKS;
				Vector3f[] c = {new Vector3f(x0, a0, z), new Vector3f(x1, a1, z), new Vector3f(x1, c1, z), new Vector3f(x0, c0, z)};

				if (tile == ShipsTiles.BURNT) {
					int tint = shade(0xBCBEC4, dark);
					behind(b, out, 0.6F, c);
					hull(b).colour(tint);
				}

				picture(b, tile, h, c, out);

				if (tile == ShipsTiles.CORRIDOR && h % 5 < 2) {
					// (Some of its lamps still burn.)
					b.layer(Layer.GLOW).fullBright().colour(h % 3 == 0 ? 0x90301C : 0xA07C48);
					picture(b, ShipsTiles.CORRIDOR_GLOW, h, c, out);
					hull(b);
				}

				// Its floor: as deep as the deeper one of the two decks it parts, and thick where it broke off.
				boolean under = n > 0 && open[m][n - 1];
				boolean cut = a0 != y0 || a1 != y0;
				floor(b, x0, x1, a0, a1, at, at - to * (cut || !under ? d : Math.max(d, deep[m][n - 1])), dark, h);

				if (n + 1 >= high - low || !open[m][n + 1]) {
					// (Nothing above it but the back, or the way: its ceiling.)
					floor(b, x0, x1, c0 - THICK, c1 - THICK, at, z, dark, h >> 3);
				}

				// Its walls: between two rooms, and to where there is none.
				for (int side = 0; side < 2; side++) {
					int o = m + (side == 0 ? -1 : 1);
					boolean next = o >= 0 && o < columns * 2 && open[o][n];

					if (next && side == 0) {
						continue;
					}

					float wall = side == 0 ? x0 : x1;
					float lower = side == 0 ? a0 : a1;
					float upper = side == 0 ? c0 : c1;
					float far = next ? Math.max(d, deep[o][n]) : d;
					// (Here and there a wall still stands as far as the break.)
					float near = !next ? 0.0F : h % 4 == 1 ? (h >> 5) % 7 : Math.min(d, deep[o][n]);

					if (!next && Math.abs(wall) > half - 1.0F) {
						// (At the seam round the edge: as far in as that is set back.)
						wall -= Math.signum(wall) * 14.2F;

						if (wall > x1 || wall < x0) {
							wall = side == 0 ? x0 + 0.6F : x1 - 0.6F;
						}
					}

					if (far - near > 0.6F && upper - lower > 0.5F) {
						partition(b, wall, lower, upper, at - to * near, at - to * far, to, shade(0x86888E, dark));
					}
				}

				if (h % 7 == 3 && d > 9.0F && !cut && c0 - a0 > 9.0F) {
					// What stood in there: a machine, a cupboard, a row of consoles.
					float w = 1.4F + (h >> 7) % 4 * 0.6F;
					float mx = (x0 + x1) * 0.5F + (h >> 4) % 5 - 2.0F;
					float mz = at - to * (d - 2.2F);
					b.colour(shade((h >> 9) % 3 == 0 ? 0x8E7462 : 0x9A9CA2, dark)).tile(ShipsTiles.INNER, 9.0F).box(mx - w, a0 + THICK, mz - 2.0F, mx + w, a0 + THICK + 2.5F + (h >> 6) % 5, mz + 2.0F, MeshBuilder.ALL & ~MeshBuilder.DOWN);
				}
			}
		}

		// The mouth of the way: a torn collar round it, so that nothing gapes.
		this.collar(b, k, ring, hole, room, at + to * 0.9F, to);
		Random r = new Random(at > 0 ? (long) at * 31L : 1L);

		for (int n = 0; n < 40; n++) {
			float x = (r.nextFloat() * 2.0F - 1.0F) * half * 0.94F;
			float foot = p.keel(x, at) + 3.0F;
			float y = foot + (p.roof(x, at) - 6.0F - foot) * r.nextFloat();
			float far = (float) Math.hypot(x - hole.x, y - hole.y);
			float reach = far < 62.0F ? 5.0F : 10.0F + r.nextFloat() * 30.0F;

			if (far < room + 2.0F || k == 1 && Math.abs(x) < this.trench(x < 0.0F ? -1 : 1, ring, y) + 4.0F) {
				continue;
			}

			float bx = far < 62.0F ? 0.0F : (r.nextFloat() - 0.5F) * 9.0F;
			float by = far < 62.0F ? 0.0F : (r.nextFloat() - 0.5F) * 9.0F;
			b.fit(n % 3 == 0 ? ShipsTiles.RUST : ShipsTiles.PLATE).colour(n % 4 == 0 ? 0x8A7060 : 0x7E8086).pipe(0.6F + r.nextFloat() * 1.0F, 4, x, y, at - to * 24.0F, x + bx * 0.3F, y + by * 0.3F, at + to * reach * 0.7F, x + bx, y + by, at + to * reach);
		}

		hull(b).white();
	}

	/** Half as thick are the floors and walls between the decks. */
	private static final float THICK = 0.65F;

	/** A floor from the break inwards, seen from above, from below, and where it tore. */
	private static void floor(MeshBuilder b, float x0, float x1, float a0, float a1, float at, float back, float dark, int h) {
		if (Math.abs(at - back) > 0.8F) {
			b.colour(shade(0x7A7C82, dark)).tile(ShipsTiles.CAPITAL_TRENCH, 16.0F).polyFacing(List.of(new Vector3f(x0, a0 + THICK, back), new Vector3f(x1, a1 + THICK, back), new Vector3f(x1, a1 + THICK, at), new Vector3f(x0, a0 + THICK, at)), new Vector3f(0.0F, 1.0F, 0.0F));
			b.colour(shade(0x64666C, dark)).tile(ShipsTiles.DECKS, 30.0F).polyFacing(List.of(new Vector3f(x0, a0 - THICK, back), new Vector3f(x1, a1 - THICK, back), new Vector3f(x1, a1 - THICK, at), new Vector3f(x0, a0 - THICK, at)), new Vector3f(0.0F, -1.0F, 0.0F));
		}

		// (The edge: bright metal, lower here and there where it is bent.)
		b.colour(h % 6 == 0 ? 0x8A7466 : 0xAEB0B6).fit(ShipsTiles.PLATE).polyFacing(List.of(new Vector3f(x0, a0 - THICK, at), new Vector3f(x1, a1 - THICK, at), new Vector3f(x1, a1 + THICK, at), new Vector3f(x0, a0 + THICK, at)), new Vector3f(0.0F, 0.0F, at - back));
	}

	/** A wall between two rooms, seen from both and where it tore. */
	private static void partition(MeshBuilder b, float x, float y0, float y1, float near, float far, float to, int colour) {
		for (int side = -1; side <= 1; side += 2) {
			float at = x + side * THICK;
			b.colour(colour).tile(ShipsTiles.CORRIDOR, DECK * 0.5F).polyFacing(List.of(new Vector3f(at, y0, near), new Vector3f(at, y0, far), new Vector3f(at, y1, far), new Vector3f(at, y1, near)), new Vector3f(side, 0.0F, 0.0F));
		}

		b.colour(0xA2A4AA).fit(ShipsTiles.PLATE).polyFacing(List.of(new Vector3f(x - THICK, y0, near), new Vector3f(x + THICK, y0, near), new Vector3f(x + THICK, y1, near), new Vector3f(x - THICK, y1, near)), new Vector3f(0.0F, 0.0F, to));
	}

	/** A plate with its thickness: its face, its back, and the edge all round (corners in order; bent across one half). */
	private static void slab(MeshBuilder b, Vector3f[] c, Vector3f out, float thick, int tile, float size, int colour) {
		Vector3f[] d = new Vector3f[4];

		for (int n = 0; n < 4; n++) {
			d[n] = new Vector3f(c[n]).add(new Vector3f(out).mul(-thick));
		}

		Vector3f back = new Vector3f(out).negate();
		hull(b).colour(colour).tile(tile, size).polyFacing(List.of(c[0], c[1], c[2]), out).polyFacing(List.of(c[0], c[2], c[3]), out);
		b.colour(shade(colour, 0.62F)).tile(ShipsTiles.INNER, 18.0F).polyFacing(List.of(d[0], d[1], d[2]), back).polyFacing(List.of(d[0], d[2], d[3]), back);
		b.colour(0xA6A8AE).tile(ShipsTiles.PLATE, 12.0F);
		Vector3f m = new Vector3f(c[0]).add(c[1]).add(c[2]).add(c[3]).mul(0.25F);

		for (int n = 0; n < 4; n++) {
			Vector3f q = c[(n + 1) % 4];

			if (c[n].distanceSquared(q) > 0.2F) {
				b.polyFacing(List.of(c[n], q, d[(n + 1) % 4], d[n]), new Vector3f(c[n]).add(q).mul(0.5F).sub(m));
			}
		}
	}

	/** A cell of a deck: low corners first; what a tile shows of it: a corridor, or three small decks out of eight. */
	private static void picture(MeshBuilder b, int tile, int h, Vector3f[] c, Vector3f out) {
		float u = tile == ShipsTiles.DECKS ? h % 2 * 0.5F : 0.0F;
		float v = tile == ShipsTiles.DECKS ? h / 2 % 6 / 8.0F : 0.0F;
		b.fit(tile).quad(c[0], c[1], c[2], c[3], u, tile == ShipsTiles.DECKS ? v + 0.375F : 1.0F, tile == ShipsTiles.DECKS ? u + 0.5F : 1.0F, v, out);
	}

	/** Torn plates round the mouth of the way, bent out, each with its thickness; behind them the shaft it runs in. */
	private void collar(MeshBuilder b, int k, int ring, Vector3f at, float r, float z, float to) {
		int n = 24;
		float in = this.way.wide[ring] - 1.0F;

		for (int i = 0; i < n; i++) {
			float a = Mth.TWO_PI * i / n;
			float c = Mth.TWO_PI * (i + 1) / n;
			float mid = (a + c) * 0.5F;

			if (k == 1) {
				float x = at.x + Mth.cos(mid) * (r + 6.0F);
				float y = at.y + Mth.sin(mid) * (r + 6.0F);

				if (Math.abs(x) < this.trench(x < 0.0F ? -1 : 1, ring, y) + 4.0F) {
					continue;
				}
			}

			// The shaft: what one sees behind the walls where they are gone.
			Vector3f p = new Vector3f(at.x + Mth.cos(a) * r, at.y + Mth.sin(a) * r, z);
			Vector3f q = new Vector3f(at.x + Mth.cos(c) * r, at.y + Mth.sin(c) * r, z);
			hull(b).colour(0x5C5E64).tile(i % 4 == 1 ? ShipsTiles.DECKS : ShipsTiles.CAPITAL_TRENCH, 22.0F);
			b.polyFacing(List.of(p, q, new Vector3f(q).add(0.0F, 0.0F, -to * 34.0F), new Vector3f(p).add(0.0F, 0.0F, -to * 34.0F)), new Vector3f(-Mth.cos(mid), -Mth.sin(mid), 0.0F));
			int h = hash(i, 3, (int) z, 1);

			// (Two plates one behind the other: the outer one bent, the inner one closes what lies between it and the way.)
			for (int row = 0; row < 2; row++) {
				float r0 = row == 0 ? in : r - 1.0F;
				float r1 = row == 0 ? r + 2.0F : r + 14.0F + h % 7;
				float up = row == 0 ? -2.6F : -0.4F;
				float bent = row == 0 ? 0.0F : (h >> 4) % 5 * 1.3F;
				Vector3f[] s = {new Vector3f(at.x + Mth.cos(a) * r0, at.y + Mth.sin(a) * r0, z + to * (up + bent)), new Vector3f(at.x + Mth.cos(c) * r0, at.y + Mth.sin(c) * r0, z + to * (up + bent * 0.7F)), new Vector3f(at.x + Mth.cos(c) * r1, at.y + Mth.sin(c) * r1, z + to * up), new Vector3f(at.x + Mth.cos(a) * r1, at.y + Mth.sin(a) * r1, z + to * up)};
				int tile = row == 1 && i % 6 == 0 ? ShipsTiles.RUST : row == 1 && h % 3 == 0 ? ShipsTiles.WEDGE_PLATE : ShipsTiles.CAPITAL_TRENCH;
				slab(b, s, new Vector3f(0.0F, 0.0F, to), row == 0 ? 1.2F : 1.8F, tile, tile == ShipsTiles.WEDGE_PLATE ? 27.0F : 14.0F, row == 0 ? 0x66686E : i % 5 == 0 ? 0x7E7066 : 0x94969C);
			}
		}
	}

	// ... the open trench ...

	/** From the walls of the way up to the back: a slope of rubble, then deck after deck, laid open. */
	private void terraces(MeshBuilder b, int side) {
		Part p = PARTS[1];
		int k = side < 0 ? 0 : 1;

		for (int i = 0; i + 1 < this.way.rings; i++) {
			float[][] a = this.rim[i];
			float[][] c = this.rim[i + 1];
			float z0 = (float) this.way.at[i].z;
			float z1 = (float) this.way.at[i + 1].z;

			if (a == null || c == null || z1 < p.from || z0 > p.to) {
				continue;
			}

			int h = hash(i, side, 2, 9);
			Vector3f p0 = new Vector3f(side * a[k][0], a[k][1], z0);
			Vector3f p1 = new Vector3f(side * c[k][0], c[k][1], z1);
			// (It runs on under the first terrace.)
			Vector3f q1 = new Vector3f(side * (c[k][2] + 14.0F), c[k][3] - 0.5F, z1);
			Vector3f q0 = new Vector3f(side * (a[k][2] + 14.0F), a[k][3] - 0.5F, z0);

			if (h % 3 == 0) {
				behind(b, new Vector3f(0.0F, 1.0F, 0.0F), 0.3F, p0, p1, q1, q0);
			}

			hull(b).colour(h % 4 == 0 ? 0x7E7066 : 0x84868C).tile(h % 3 == 0 ? ShipsTiles.BURNT : h % 3 == 1 ? ShipsTiles.INNER : ShipsTiles.CAPITAL_TRENCH, 14.0F).twoSided(true);
			b.polyFacing(List.of(p0, p1, q1), new Vector3f(0.0F, 1.0F, 0.0F)).polyFacing(List.of(p0, q1, q0), new Vector3f(0.0F, 1.0F, 0.0F)).twoSided(false);

			if (h % 3 == 1) {
				float t = 0.35F + h % 7 * 0.08F;
				Vector3f m = new Vector3f(p0).lerp(q0, t);
				float s = 0.8F + (h >> 4) % 4 * 0.5F;
				b.push().translate(m.x, m.y, m.z).rotateY(h % 90).rotateZ(h % 50 - 25).colour(0x8A8C92).tile(ShipsTiles.WEDGE_FINE, 9.0F).box(-s * 1.6F, -s, -s * 0.8F, s * 1.6F, s * 0.6F, s * 0.8F).pop();
			}
		}

		int rows = Math.round((p.to - p.from) / ROW);

		for (int row = 0; row < rows; row++) {
			float z0 = p.from + row * ROW;
			float z1 = row == rows - 1 ? p.to : z0 + ROW;
			// (A hangar that lost its outer wall: three decks high.)
			int first = side > 0 ? 9 : 20;
			boolean bay = row >= first && row < first + 4;
			float y = this.terrace(side, row)[1];

			for (int j = 0; j < 24; j++) {
				float y0 = y + j * DECK;
				float x0 = this.front(side, row, j);
				float top = Math.min(y0 + DECK, p.roof(x0, z0) - 1.0F);

				if (top < y0 + 1.0F) {
					break;
				}

				int h = hash(row, j, side, 23);

				if (bay && j >= 1 && j <= 3) {
					if (j == 1) {
						bay(b, side, x0, y0, z0, z1, x0 + 74.0F, y0 + DECK * 3.0F, row, first, 4);
					}

					continue;
				}

				boolean room = h % 6 == 0;
				float face = room ? x0 + 9.0F : x0;
				float back = x0 + (bay && j == 4 ? 80.0F : 22.0F);
				float dim = 0.78F + 0.22F * Math.min(1.0F, j / 6.0F);
				int kind = (h >> 4) % 9;
				int tile = kind == 0 ? ShipsTiles.RUST : kind < 5 ? ShipsTiles.CORRIDOR : kind < 7 ? ShipsTiles.DECKS : ShipsTiles.CAPITAL_TRENCH;
				Vector3f in = new Vector3f(-side, 0.0F, 0.0F);
				hull(b).colour(shade(kind == 0 ? 0xB09882 : kind < 5 ? 0xC8CAD0 : 0xB0B2B8, dim));

				for (int half = 0; half < 2; half++) {
					float za = half == 0 ? z0 : (z0 + z1) * 0.5F;
					float zb = half == 0 ? (z0 + z1) * 0.5F : z1;
					Vector3f[] c = {new Vector3f(side * face, y0, za), new Vector3f(side * face, y0, zb), new Vector3f(side * face, top, zb), new Vector3f(side * face, top, za)};
					picture(b, tile, h + half, c, in);

					if (tile == ShipsTiles.CORRIDOR && (h >> 8) % 4 == 0) {
						b.layer(Layer.GLOW).fullBright();
						int before = h % 3 == 0 ? 0x90301C : 0xA07C48;
						b.colour(before);
						picture(b, ShipsTiles.CORRIDOR_GLOW, h + half, c, in);
						hull(b).colour(shade(0xC8CAD0, dim));
					}
				}

				// The floor above it, its edge, and its ends where the next one stands further back.
				b.colour(shade(0x86888E, dim)).fit(ShipsTiles.CAPITAL_TRENCH).twoSided(room || bay).quad(new Vector3f(side * x0, top, z0), new Vector3f(side * x0, top, z1), new Vector3f(side * back, top, z1), new Vector3f(side * back, top, z0), 0, 0, 1, 1, new Vector3f(0.0F, 1.0F, 0.0F)).twoSided(false);
				b.colour(shade(0xC4C6CC, dim)).fit(ShipsTiles.PLATE).quad(new Vector3f(side * (x0 - 0.05F), top - 1.0F, z0), new Vector3f(side * (x0 - 0.05F), top - 1.0F, z1), new Vector3f(side * (x0 - 0.05F), top + 0.1F, z1), new Vector3f(side * (x0 - 0.05F), top + 0.1F, z0), 0, 0, 1, 0.1F, in);

				for (int end = 0; end < 2; end++) {
					int next = row + (end == 0 ? -1 : 1);
					// (Those next to it do not lie quite as high: the deck above and the one below count.)
					float other = next < 0 || next >= rows ? back : Math.max(this.front(side, next, j), this.front(side, next, j + 1)) + 9.0F;

					if (other <= x0 + 0.5F) {
						continue;
					}

					float z = end == 0 ? z0 : z1;
					float to = Math.min(back, other + 1.0F);
					b.colour(shade(0x9A9CA2, dim)).fit(ShipsTiles.DECKS).quad(new Vector3f(side * x0, y0, z), new Vector3f(side * to, y0, z), new Vector3f(side * to, top, z), new Vector3f(side * x0, top, z), 0, 0.375F, 0.5F, 0, new Vector3f(0.0F, 0.0F, end == 0 ? -1.0F : 1.0F));
				}

				if (h % 11 == 3) {
					// A girder that hangs out over the edge.
					float z = z0 + 6.0F + h % 8;
					b.fit(ShipsTiles.PLATE).colour(0x86888E).pipe(0.7F, 4, side * (x0 + 8.0F), top + 0.6F, z, side * (x0 - 4.0F), top + 0.4F, z + 1.0F, side * (x0 - 7.0F), top - 3.0F, z + 2.0F);
				}
			}
		}

		hull(b).white();
	}

	/** Where the terraces begin at a piece of the trench: how far out, how high. */
	private float[] terrace(int side, int row) {
		Part p = PARTS[1];
		float z0 = p.from + row * ROW;
		float x = 0.0F;
		float y = 999.0F;

		for (int i = 0; i < this.way.rings; i++) {
			if (this.rim[i] != null && this.way.at[i].z > z0 - 4.0F && this.way.at[i].z < z0 + ROW + 4.0F) {
				x = Math.max(x, this.rim[i][side < 0 ? 0 : 1][2]);
				y = Math.min(y, this.rim[i][side < 0 ? 0 : 1][3]);
			}
		}

		return new float[] {x, y - 2.0F};
	}

	private float front(int side, int row, int j) {
		return this.terrace(side, row)[0] + j * DECK * TERRACE + hash(row, j, side, 21) % 5;
	}

	/** A quarter of a hangar: floor and roof, its back wall, racks with what still hangs in them. */
	private static void bay(MeshBuilder b, int side, float x0, float y0, float z0, float z1, float x1, float y1, int row, int first, int rows) {
		Vector3f in = new Vector3f(-side, 0.0F, 0.0F);
		hull(b).colour(0x8E9096).tile(ShipsTiles.CORRIDOR, 15.0F).polyFacing(List.of(new Vector3f(side * x1, y0, z0), new Vector3f(side * x1, y0, z1), new Vector3f(side * x1, y1, z1), new Vector3f(side * x1, y1, z0)), in);
		b.colour(0x72747A).tile(ShipsTiles.CAPITAL_TRENCH, 18.0F).polyFacing(List.of(new Vector3f(side * x0, y0, z0), new Vector3f(side * x0, y0, z1), new Vector3f(side * x1, y0, z1), new Vector3f(side * x1, y0, z0)), new Vector3f(0.0F, 1.0F, 0.0F));
		b.polyFacing(List.of(new Vector3f(side * x0, y1, z0), new Vector3f(side * x0, y1, z1), new Vector3f(side * x1, y1, z1), new Vector3f(side * x1, y1, z0)), new Vector3f(0.0F, -1.0F, 0.0F));
		// The lip of it: warning paint.
		b.colour(0xC8C0A8).tile(ShipsTiles.STRIPES, 4.0F).polyFacing(List.of(new Vector3f(side * (x0 - 0.1F), y0 - 1.6F, z0), new Vector3f(side * (x0 - 0.1F), y0 - 1.6F, z1), new Vector3f(side * (x0 - 0.1F), y0 + 0.2F, z1), new Vector3f(side * (x0 - 0.1F), y0 + 0.2F, z0)), in);
		b.colour(0x94969C).tile(ShipsTiles.WEDGE_FINE, 13.0F);

		for (int end = 0; end < 2; end++) {
			if (row == (end == 0 ? first : first + rows - 1)) {
				float z = end == 0 ? z0 : z1;
				b.polyFacing(List.of(new Vector3f(side * x0, y0, z), new Vector3f(side * x1, y0, z), new Vector3f(side * x1, y1, z), new Vector3f(side * x0, y1, z)), new Vector3f(0.0F, 0.0F, end == 0 ? 1.0F : -1.0F));
			}
		}

		// The rack its fighters stood in, a second one behind it; one of them lies on the floor before it.
		float mz = (z0 + z1) * 0.5F;

		for (int n = 0; n < 2; n++) {
			b.push().translate(side * (x0 + 22.0F + n * 30.0F), y0 + 0.6, mz).rotateY(side > 0 ? -90.0F : 90.0F);
			Racks.rack(b, row * 5 + n + (side > 0 ? 100 : 0), 2, 3, n == 0 ? 55 : 35, false, colour -> colour);
			b.pop();
		}

		if (row % 4 == 2) {
			b.push().translate(side * (x0 + 8.0F), y0 + 3.4, mz + 2.0F).rotateY(40.0F).rotateZ(24.0F).rotateX(12.0F);
			hull(b).white();
			Ties.fighter(b, 0, 0.0F, 1, 0.0F);
			b.pop();
		}

		hull(b).white();
	}

	// ... the last one ...

	private void stern(MeshBuilder b, Part p) {
		float at = p.to;
		int ring = this.way.rings - 1;
		Vector3f hole = p.in(this.way.at[ring].x, this.way.at[ring].y, at);
		float room = 48.0F;
		float half = p.half(at);
		float cell = 26.0F;
		int columns = Mth.ceil(half / cell);
		int low = Mth.floor(p.keel(0.0F, at) / cell);
		int high = Mth.ceil(p.roof(0.0F, at) / cell);
		Vector3f out = new Vector3f(0.0F, 0.0F, 1.0F);

		for (int j = low; j < high; j++) {
			for (int i = -columns; i < columns; i++) {
				float x0 = Mth.clamp(i * cell, -half, half);
				float x1 = Mth.clamp((i + 1) * cell, -half, half);
				float y0 = j * cell;
				float a0 = Math.max(y0, p.keel(x0, at));
				float a1 = Math.max(y0, p.keel(x1, at));
				float c0 = Math.min(y0 + cell, p.roof(x0, at));
				float c1 = Math.min(y0 + cell, p.roof(x1, at));

				if (x1 - x0 < 0.5F || c0 <= a0 && c1 <= a1 || Math.hypot((x0 + x1) * 0.5F - hole.x, y0 + cell * 0.5F - hole.y) < room + 6.0F) {
					continue;
				}

				c0 = Math.max(a0, c0);
				c1 = Math.max(a1, c1);
				int h = hash(i, j, 77, 5);
				float z = at - 14.0F;
				hull(b).colour(shade(h % 6 == 0 ? 0x5A5C62 : 0x74767C, 0.9F + h % 5 * 0.04F)).tile(h % 9 == 0 ? ShipsTiles.DECKS : ShipsTiles.CAPITAL_TRENCH, 26.0F).polyFacing(List.of(new Vector3f(x0, a0, z), new Vector3f(x1, a1, z), new Vector3f(x1, c1, z), new Vector3f(x0, c0, z)), out);

				if (h % 3 == 0 && c0 - a0 > 14.0F && c1 - a1 > 14.0F) {
					float w = 3.0F + h % 7;
					b.colour(shade(LOOK.grey(), 0.8F)).tile(ShipsTiles.WEDGE_FINE, 16.0F).box(x0 + 3.0, a0 + 3.0, z - 1.0, x0 + 3.0 + w * 1.6, a0 + 3.0 + w, z + 3.0 + h % 8, MeshBuilder.ALL & ~MeshBuilder.NORTH);
				}
			}
		}

		// The bell of the engine one comes out of: burnt out, open to its other end.
		int n = 24;
		hull(b).colour(LOOK.grey()).fit(ShipsTiles.WEDGE_FINE).can(new Vector3f(hole.x, hole.y, at - 18.0F), new Vector3f(0.0F, 0.0F, 28.0F), 56.0F, 53.0F, n, 10.0F, false, false);
		b.colour(0x4E4C4C).fit(ShipsTiles.CAPITAL_TRENCH).twoSided(true).can(new Vector3f(hole.x, hole.y, at - 22.0F), new Vector3f(0.0F, 0.0F, 50.0F), room, 55.0F, n, 9.0F, false, false).twoSided(false);
		b.colour(0x5C5A58).fit(ShipsTiles.CAPITAL_TRENCH).can(new Vector3f(hole.x, hole.y, at + 8.0F), new Vector3f(0.0F, 0.0F, 20.0F), 52.6F, 55.4F, n, 9.0F, false, false);

		for (int side = -1; side <= 1; side += 2) {
			b.push().translate(side * 178.0, 4.0, at).rotateY(180.0F);
			Destroyer.jet(b, LOOK, 0.0F, 0.0F, -10.0F, 46.0F);
			Destroyer.jet(b, LOOK, side * 86.0F, 52.0F, -4.0F, 15.0F);
			Destroyer.jet(b, LOOK, side * 86.0F, -48.0F, -4.0F, 15.0F);
			b.pop();
		}

		// The rim of the plates over it.
		for (int side = -1; side <= 1; side += 2) {
			for (int up = -1; up <= 1; up += 2) {
				float mid = up > 0 ? p.roof(0.0F, at) : p.keel(0.0F, at);
				hull(b).colour(LOOK.pale()).tile(ShipsTiles.WEDGE_PLATE, 27.0F);
				b.polyFacing(List.of(new Vector3f(0.0F, mid, at), new Vector3f(side * half, up * EDGE, at), new Vector3f(side * half, up * (EDGE - 4.0F), at), new Vector3f(0.0F, mid - up * 6.0F, at)), out);
				b.colour(DEEP).tile(ShipsTiles.CAPITAL_TRENCH, 16.0F).polyFacing(List.of(new Vector3f(0.0F, mid - up * 6.0F, at), new Vector3f(side * half, up * (EDGE - 4.0F), at), new Vector3f(side * half, up * (EDGE - 4.0F), at - 14.0F), new Vector3f(0.0F, mid - up * 6.0F, at - 14.0F)), new Vector3f(0.0F, -up, 0.0F));
			}
		}

		hull(b).white();
	}

	/** A wall in cells, some of them broken in. */
	private static void wall(MeshBuilder b, Vector3f p, Vector3f q, Vector3f r, Vector3f s, Vector3f out, int seed, float hurt) {
		int across = Math.max(1, Math.round(p.distance(q) / 34.0F));
		int up = Math.max(1, Math.round(p.distance(s) / 24.0F));

		for (int i = 0; i < across; i++) {
			for (int j = 0; j < up; j++) {
				List<Vector3f> cell = new ArrayList<>();
				float[][] at = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};

				for (float[] a : at) {
					float u = a[0] / across;
					float v = a[1] / up;
					cell.add(new Vector3f(p).lerp(q, u).lerp(new Vector3f(s).lerp(r, u), v));
				}

				int h = hash(seed, i, j, 41);

				if (h % 100 < hurt * 100.0F) {
					Vector3f in = new Vector3f(out).mul(-5.0F);
					List<Vector3f> back = new ArrayList<>();

					for (Vector3f c : cell) {
						back.add(new Vector3f(c).add(in));
					}

					hull(b).colour(0x86888E).tile(ShipsTiles.DECKS, 26.0F).polyFacing(back, out);

					for (int e = 0; e < 4; e++) {
						Vector3f m = new Vector3f(cell.get(0)).add(cell.get(2)).mul(0.5F).sub(new Vector3f(cell.get(e)).add(cell.get((e + 1) % 4)).mul(0.5F));
						b.colour(0x6A6C72).fit(ShipsTiles.CAPITAL_TRENCH).polyFacing(List.of(cell.get(e), cell.get((e + 1) % 4), back.get((e + 1) % 4), back.get(e)), m);
					}
				} else {
					if (h % 31 == 2) {
						behind(b, out, 1.0F, cell.toArray(new Vector3f[0]));
					}

					hull(b).colour(shade(h % 5 == 0 ? LOOK.grey() : LOOK.pale(), 0.80F + h % 6 * 0.025F)).tile(h % 31 == 2 ? ShipsTiles.BURNT : ShipsTiles.WEDGE_FINE, h % 31 == 2 ? 14.0F : 26.0F).polyFacing(cell, out);
				}
			}
		}
	}

	/** The city of the last one, tier on tier. */
	private static void city(MeshBuilder b, Part p) {
		for (int k = 0; k < CITY.length; k++) {
			float[] t = CITY[k];
			float lean = k == 0 ? 34.0F : 16.0F;
			float in = 5.0F;
			float foot = k == 0 ? 20.0F : t[4] - 2.0F;

			for (int side = -1; side <= 1; side += 2) {
				wall(b, new Vector3f(side * t[2], foot, t[0]), new Vector3f(side * t[3], foot, t[1]), new Vector3f(side * (t[3] - in), t[5], t[1] + lean), new Vector3f(side * (t[2] - in), t[5], t[0]), new Vector3f(side, 0.12F, -0.32F).normalize(), k * 2 + side, 0.09F);
			}

			wall(b, new Vector3f(-t[3], foot, t[1]), new Vector3f(t[3], foot, t[1]), new Vector3f(t[3] - in, t[5], t[1] + lean), new Vector3f(-t[3] + in, t[5], t[1] + lean), new Vector3f(0.0F, 0.5F, -1.0F).normalize(), k * 2 + 31, 0.12F);
			wall(b, new Vector3f(-t[2], foot, t[0]), new Vector3f(t[2], foot, t[0]), new Vector3f(t[2] - in, t[5], t[0]), new Vector3f(-t[2] + in, t[5], t[0]), new Vector3f(0.0F, 0.0F, 1.0F), k * 2 + 47, 0.06F);
			hull(b).colour(LOOK.grey()).tile(ShipsTiles.WEDGE_PLATE, 32.0F).polyFacing(List.of(new Vector3f(-t[2] + in, t[5], t[0]), new Vector3f(t[2] - in, t[5], t[0]), new Vector3f(t[3] - in, t[5], t[1] + lean), new Vector3f(-t[3] + in, t[5], t[1] + lean)), new Vector3f(0.0F, 1.0F, 0.0F));
			// Machines along its ledges.
			Random r = new Random(k * 71L + 3L);
			float until = k + 1 < CITY.length ? CITY[k + 1][1] : TOWER[0][2];

			for (int i = 0; i < 44; i++) {
				boolean front = i % 3 == 0;
				float z = front ? t[1] + lean + 6.0F + (until - t[1] - lean - 12.0F) * r.nextFloat() : until + (t[0] - 12.0F - until) * r.nextFloat();
				float w = t[3] + (t[2] - t[3]) * (z - t[1]) / (t[0] - t[1]) - in - 5.0F;
				float inner = front || k + 1 >= CITY.length ? 0.0F : CITY[k + 1][3] + (CITY[k + 1][2] - CITY[k + 1][3]) * (z - CITY[k + 1][1]) / (CITY[k + 1][0] - CITY[k + 1][1]) + 5.0F;
				float x = (r.nextBoolean() ? 1.0F : -1.0F) * (inner + (w - inner) * r.nextFloat());
				float s = 2.0F + r.nextFloat() * 7.0F;
				hull(b).colour(r.nextInt(3) == 0 ? LOOK.dark() : shade(LOOK.grey(), 0.86F)).tile(ShipsTiles.WEDGE_FINE, 15.0F).box(x - s, t[5] - 0.5, z - s * 1.3, x + s, t[5] + 2.0 + r.nextFloat() * 9.0, z + s * 1.3, MeshBuilder.ALL & ~MeshBuilder.DOWN);
			}
		}

		// The great guns beside it, turned anywhere.
		for (int side = -1; side <= 1; side += 2) {
			for (int i = 0; i < 4; i++) {
				float z = 3110.0F + i * 118.0F;
				float w = CITY[0][3] + (CITY[0][2] - CITY[0][3]) * (z - CITY[0][1]) / (CITY[0][0] - CITY[0][1]);
				float x = side * (w + 56.0F);
				float y = p.roof(x, z);
				hull(b).colour(LOOK.grey()).fit(ShipsTiles.WEDGE_FINE).can(new Vector3f(x, y - 12.0F, z), new Vector3f(0.0F, 20.0F, 0.0F), 36.0F, 31.0F, 14, 8.0F, false, true);
				b.push().translate(x, y + 8.0, z).rotateY(side * (40.0F + i * 61.0F)).colour(shade(LOOK.pale(), 0.92F)).tile(ShipsTiles.WEDGE_FINE, 16.0F).box(-15.0, 0.0, -14.0, 15.0, 15.0, 13.0, MeshBuilder.ALL & ~MeshBuilder.DOWN);

				if (i != 2) {
					for (int g = -1; g <= 1; g += 2) {
						b.fit(ShipsTiles.PLATE).colour(LOOK.dark()).pipe(2.2F, 6, g * 7.0F, 8.0F, 12.0F, g * 7.0F, 5.0F + i, 48.0F);
					}
				}

				b.pop();
			}
		}

		hull(b).white();
	}

	/** The neck and the bridge laid across it: one end of it has gone, and one of the two domes. */
	private static void tower(MeshBuilder b) {
		float[] n = TOWER[0];
		float[] h = TOWER[1];
		float[] c = TOWER[2];

		for (int side = -1; side <= 1; side += 2) {
			wall(b, new Vector3f(side * n[3], n[1], n[5]), new Vector3f(side * n[3] * 0.8F, n[1], n[2]), new Vector3f(side * n[3] * 0.62F, h[1] + 2.0F, n[2] + 34.0F), new Vector3f(side * n[3] * 0.80F, h[1] + 2.0F, n[5]), new Vector3f(side, 0.2F, -0.1F).normalize(), 61 + side, 0.08F);

			for (int i = 0; i < 3; i++) {
				float z = 3345.0F + i * 52.0F;
				hull(b).colour(LOOK.grey()).tile(ShipsTiles.WEDGE_FINE, 18.0F).box(Math.min(side * 62.0F, side * 90.0F), n[1] - 2.0, z, Math.max(side * 62.0F, side * 90.0F), h[1], z + 15.0, MeshBuilder.ALL & ~MeshBuilder.DOWN);
			}
		}

		wall(b, new Vector3f(-n[3] * 0.8F, n[1], n[2]), new Vector3f(n[3] * 0.8F, n[1], n[2]), new Vector3f(n[3] * 0.62F, h[1] + 2.0F, n[2] + 34.0F), new Vector3f(-n[3] * 0.62F, h[1] + 2.0F, n[2] + 34.0F), new Vector3f(0.0F, 0.3F, -1.0F).normalize(), 67, 0.10F);
		wall(b, new Vector3f(-n[3], n[1], n[5]), new Vector3f(n[3], n[1], n[5]), new Vector3f(n[3] * 0.8F, h[1] + 2.0F, n[5]), new Vector3f(-n[3] * 0.8F, h[1] + 2.0F, n[5]), new Vector3f(0.0F, 0.0F, 1.0F), 69, 0.06F);

		// The bridge: from above six-cornered, its front set back at the end.
		float[][] plan = {{h[0], h[5] - 12.0F}, {h[0], h[2] + 66.0F}, {h[0] + 52.0F, h[2] + 14.0F}, {-34.0F, h[2]}, {34.0F, h[2]}, {h[3], h[2] + 14.0F}, {h[3], h[5] - 12.0F}, {34.0F, h[5]}, {-34.0F, h[5]}};
		int count = plan.length;
		List<Vector3f> top = new ArrayList<>();
		List<Vector3f> low = new ArrayList<>();

		for (int i = 0; i < count; i++) {
			float[] p = plan[i];
			float[] q = plan[(i + 1) % count];
			top.add(new Vector3f(p[0] * 0.95F, h[4], p[1]));
			low.add(new Vector3f(p[0] * 0.92F, h[1], p[1]));

			if (i == 5) {
				continue;
			}

			Vector3f out = new Vector3f(q[1] - p[1], 0.0F, p[0] - q[0]).normalize();
			Vector3f middle = new Vector3f((p[0] + q[0]) * 0.5F, 0.0F, (p[1] + q[1]) * 0.5F - 3390.0F);

			if (out.dot(middle) < 0.0F) {
				out.negate();
			}

			// (Two halves, out and in again; between them the row of windows, dark.)
			float y = h[1] + 38.0F;
			wall(b, new Vector3f(p[0] * 0.92F, h[1], p[1]), new Vector3f(q[0] * 0.92F, h[1], q[1]), new Vector3f(q[0], y - 6.0F, q[1]), new Vector3f(p[0], y - 6.0F, p[1]), out, 71 + i, 0.07F);
			hull(b).colour(0x2A2D33).tile(ShipsTiles.CAPITAL_TRENCH, 12.0F).polyFacing(List.of(new Vector3f(p[0] * 0.985F, y - 6.0F, p[1]), new Vector3f(q[0] * 0.985F, y - 6.0F, q[1]), new Vector3f(q[0] * 0.985F, y + 2.0F, q[1]), new Vector3f(p[0] * 0.985F, y + 2.0F, p[1])), out);
			wall(b, new Vector3f(p[0], y + 2.0F, p[1]), new Vector3f(q[0], y + 2.0F, q[1]), new Vector3f(q[0] * 0.95F, h[4], q[1]), new Vector3f(p[0] * 0.95F, h[4], p[1]), new Vector3f(out).add(0.0F, 0.2F, 0.0F).normalize(), 83 + i, 0.07F);
		}

		hull(b).colour(LOOK.grey()).tile(ShipsTiles.WEDGE_PLATE, 28.0F).polyFacing(top, new Vector3f(0.0F, 1.0F, 0.0F));
		b.colour(LOOK.dark()).tile(ShipsTiles.CAPITAL_TRENCH, 18.0F).polyFacing(low, new Vector3f(0.0F, -1.0F, 0.0F));
		// Where the other end broke off: its decks, and girders.
		b.colour(0xA4A6AC).tile(ShipsTiles.DECKS, 26.0F).polyFacing(List.of(new Vector3f(h[3] - 2.0F, h[1], h[2] + 14.0F), new Vector3f(h[3] - 2.0F, h[1], h[5] - 12.0F), new Vector3f(h[3] - 2.0F, h[4], h[5] - 12.0F), new Vector3f(h[3] - 2.0F, h[4], h[2] + 14.0F)), new Vector3f(1.0F, 0.0F, 0.0F));
		Random r = new Random(5L);

		for (int i = 0; i < 22; i++) {
			float y = h[1] + 4.0F + r.nextFloat() * 58.0F;
			float z = h[2] + 24.0F + r.nextFloat() * 210.0F;
			float l = 10.0F + r.nextFloat() * 50.0F;
			b.fit(i % 3 == 0 ? ShipsTiles.RUST : ShipsTiles.PLATE).colour(0x7E8086).pipe(0.9F + r.nextFloat() * 1.4F, 4, h[3] - 6.0F, y, z, h[3] + l * 0.6F, y - 1.0F, z, h[3] + l, y - 3.0F - r.nextFloat() * 12.0F, z + (r.nextFloat() - 0.5F) * 14.0F);
		}

		// On it a lower house, the array in the middle, and the domes.
		hull(b).colour(shade(LOOK.pale(), 0.86F)).tile(ShipsTiles.WEDGE_FINE, 22.0F).box(c[0], h[4] - 1.0, c[2], c[3], c[4], c[5], MeshBuilder.ALL & ~MeshBuilder.DOWN);
		b.colour(LOOK.grey()).box(-46.0, c[4] - 1.0, 3330.0, 46.0, c[4] + 24.0, 3450.0, MeshBuilder.ALL & ~MeshBuilder.DOWN);

		for (int i = -2; i <= 2; i++) {
			b.fit(ShipsTiles.PLATE).colour(0x86888E).pipe(1.8F, 4, i * 16.0F, c[4] + 20.0F, 3390.0F, i * (i == 1 ? 34.0F : 18.0F), c[4] + (i == 1 ? 40.0F : 76.0F - Math.abs(i) * 14.0F), 3390.0F);
		}

		b.colour(LOOK.grey()).fit(ShipsTiles.WEDGE_FINE).can(new Vector3f(-112.0F, c[4] - 2.0F, 3398.0F), new Vector3f(0.0F, 12.0F, 0.0F), 22.0F, 18.0F, 12, 6.0F, false, false);
		b.colour(LOOK.pale()).fit(ShipsTiles.WEDGE_PLATE).sphere(new Vector3f(-112.0F, c[4] + 38.0F, 3398.0F), 34.0F, 14, 9);
		b.colour(LOOK.grey()).fit(ShipsTiles.CAPITAL_TRENCH).twoSided(true).can(new Vector3f(70.0F, c[4] - 2.0F, 3398.0F), new Vector3f(3.0F, 16.0F, 0.0F), 22.0F, 26.0F, 12, 6.0F, false, false).twoSided(false);
		hull(b).white();
	}

	// --- What drifts -------------------------------------------------------------------------------------------

	/** Large scraps between the three and before the first: they turn slowly, beside the way. */
	void drift(MeshBuilder b, Vec3 eye, float seconds) {
		float[][] fields = {{1400.0F, 1480.0F, 62.0F, 12}, {2000.0F, 2100.0F, 74.0F, 16}, {2772.0F, 2880.0F, 76.0F, 16}, {3600.0F, 3700.0F, 84.0F, 10}};

		for (int f = 0; f < fields.length; f++) {
			float[] field = fields[f];

			if (Math.abs(eye.z - (field[0] + field[1]) * 0.5) > 620.0) {
				continue;
			}

			Random r = new Random(900L + f);

			for (int i = 0; i < field[3]; i++) {
				float z = field[0] + (field[1] - field[0]) * r.nextFloat();
				double a = r.nextDouble() * Math.PI * 2.0;
				float size = 2.0F + r.nextFloat() * 8.0F;
				double far = field[2] + size + r.nextDouble() * r.nextDouble() * 170.0;
				Vec3 at = this.way.at(this.way.find(new Vec3(0.0, 15.0, z)).along());
				float spin = (r.nextFloat() - 0.5F) * 14.0F;
				int kind = r.nextInt(4);
				b.push().translate(at.x + Math.cos(a) * far, at.y + Math.sin(a) * far, z).rotateY(r.nextFloat() * 360.0F + seconds * spin).rotateX(r.nextFloat() * 360.0F + seconds * spin * 0.6F);
				hull(b);

				if (kind == 0) {
					b.fit(ShipsTiles.PLATE).colour(0x86888E).pipe(0.5F, 4, 0.0F, 0.0F, -size * 1.6F, size * 0.2F, 0.0F, size * 0.6F, size * 0.9F, 0.0F, size * 1.4F);
				} else {
					b.colour(kind == 1 ? LOOK.pale() : LOOK.grey()).tile(kind == 3 ? ShipsTiles.DECKS : ShipsTiles.WEDGE_PLATE, kind == 3 ? 16.0F : 27.0F).box(-size, -size * 0.10F, -size * 0.8F, size, size * 0.10F, size * 0.8F);

					if (kind == 2) {
						b.colour(LOOK.dark()).tile(ShipsTiles.WEDGE_FINE, 9.0F).box(-size * 0.4F, 0.0, -size * 0.5F, size * 0.2F, size * 0.5F, size * 0.1F);
					}
				}

				b.pop();
			}
		}

		// The last lamps of the tower and at the breaks: they come and go.
		float[][] lamps = {{2, -204, 520, 3300}, {2, -112, 590, 3398}, {2, 0, 634, 3390}, {2, 110, 330, 3270}, {0, 150, 40, 1486}, {0, -120, -20, 1486}, {1, 210, 40, 2106}, {1, -170, 60, 2106}, {2, 190, 60, 2884}, {2, -240, 20, 2884}};
		b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.DOT);

		for (int i = 0; i < lamps.length; i++) {
			float[] l = lamps[i];
			float on = flicker(seconds, i * 3.7F);
			Part p = PARTS[(int) l[0]];
			Vec3 at = p.out(l[1], l[2], l[3]).add(p.x, p.y, 0.0);
			double far = at.distanceTo(eye);

			if (on < 0.05F || far > 2600.0) {
				continue;
			}

			Vector3f to = at.subtract(eye).normalize().toVector3f();
			Vector3f u = new Vector3f(to).cross(0.0F, 1.0F, 0.0F).normalize();
			Vector3f v = new Vector3f(u).cross(to);
			b.colour(Sparks.shade(0xFF4A30, on));
			Sparks.board(b, (float) at.x, (float) at.y, (float) at.z, 6.0F + (float) far * 0.008F, 0.0F, u, v, to.negate());
		}

		b.twoSided(false);
		hull(b).white();
	}

	/** An old warning light: it blinks, stumbles, stays dark for a while. */
	static float flicker(float seconds, float phase) {
		float t = seconds + phase;
		float beat = t % 2.4F;
		float on = beat < 0.5F ? 1.0F : beat < 0.62F ? 0.2F : beat < 0.8F ? 0.8F : 0.0F;
		// (A bad contact.)
		int tick = (int) Math.floor(t * 14.0F);
		return hash(tick, (int) (phase * 10.0F), 1, 2) % 9 == 0 ? on * 0.25F : Math.floorMod((int) (t / 2.4F) * 7 + (int) phase, 5) == 0 ? 0.0F : on;
	}
}
