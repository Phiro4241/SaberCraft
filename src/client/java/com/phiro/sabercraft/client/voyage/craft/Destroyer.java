package com.phiro.sabercraft.client.voyage.craft;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.joml.Vector3f;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.voyage.flight.SpaceSky;

/**
 * Phase 34: a star destroyer: a flat wedge nearly twice as long as it is wide, a deep seam full of machines
 * round its edge, on its back a city that rises in steps to the tower with the bridge laid across and two
 * domes on it, heavy guns beside the city, a lit hangar and the bulge of the reactor below, three large
 * engines and four small ones at the stern. Our own model; 320 long, the bow at +z.
 *
 * <p>Whole ({@link #whole}), broken ({@link #stern}, {@link #bow}), and its single parts for the wreck one
 * flies through. Lit by the sun of the space sky: the pen must lie as the ship does when it is drawn.
 */
public final class Destroyer {
	public static final float BOW = 190.0F;
	public static final float STERN = -130.0F;
	public static final float HALF = 98.0F;
	/** How much the back rises and the belly sinks from the edge to the middle at the stern. */
	public static final float RISE = 19.0F;
	public static final float SINK = 17.0F;
	/** Half the height of its edge; how thick the plates are there. */
	public static final float EDGE = 3.0F;
	private static final float LIP = 0.9F;
	private static final float LENGTH = BOW - STERN;

	private static final int PALE = 0xDDE1E6;
	private static final int GREY = 0xC2C7CE;
	private static final int BELLY = 0xB4B9C1;
	private static final int DARK = 0x70757E;
	private static final int DEEP = 0x3E4249;
	private static final int WARM = 0xFFF0D0;
	private static final int COLD = 0xBFE4FF;
	/** What the planet and the stars throw onto the side the sun does not reach. */
	private static final float FILL = 0.42F;

	private Destroyer() {
	}

	static void previewWhole(MeshBuilder b) {
		b.scale(0.055F, 0.055F, 0.055F).translate(0.0, 40.0, 0.0);
		whole(b);
	}

	static void previewBelow(MeshBuilder b) {
		b.scale(0.055F, 0.055F, 0.055F).translate(0.0, 90.0, 0.0).rotateZ(180.0F);
		whole(b);
	}

	static void previewStern(MeshBuilder b) {
		b.scale(0.055F, 0.055F, 0.055F).translate(0.0, 40.0, 0.0);
		stern(b);
	}

	static void previewBow(MeshBuilder b) {
		b.scale(0.055F, 0.055F, 0.055F).translate(0.0, 40.0, 0.0);
		bow(b);
	}

	// --- Its shape ----------------------------------------------------------------------------------------

	/** Half its width at a place along it. */
	public static float half(float z) {
		return HALF * (BOW - z) / LENGTH;
	}

	/** How high its back is there, how low its belly. */
	public static float roof(float x, float z) {
		return EDGE + RISE * Math.max(0.0F, (BOW - z) / LENGTH - Math.abs(x) / HALF);
	}

	public static float keel(float x, float z) {
		return -EDGE - SINK * Math.max(0.0F, (BOW - z) / LENGTH - Math.abs(x) / HALF);
	}

	/** A piece of the back (up) or the belly between two lines across and two along (x >= 0, mirrored by side), cut off at the edge; null: nothing is left of it. */
	public static List<Vector3f> piece(int side, boolean up, float x0, float x1, float z0, float z1) {
		float[][] at = {{x0, z0}, {x1, z0}, {x1, z1}, {x0, z1}};
		List<Vector3f> out = new ArrayList<>();

		for (int i = 0; i < 4; i++) {
			float[] p = at[i];
			float[] q = at[(i + 1) % 4];
			float dp = half(p[1]) - p[0];
			float dq = half(q[1]) - q[0];

			if (dp >= 0.0F) {
				out.add(on(side, up, p[0], p[1]));
			}

			if (dp > 0.0F != dq > 0.0F && dp != dq) {
				float t = dp / (dp - dq);
				Vector3f cut = on(side, up, p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t);

				if (out.isEmpty() || out.getLast().distanceSquared(cut) > 1.0E-4F) {
					out.add(cut);
				}
			}
		}

		if (out.size() > 1 && out.getFirst().distanceSquared(out.getLast()) < 1.0E-4F) {
			out.removeLast();
		}

		return out.size() < 3 ? null : out;
	}

	private static Vector3f on(int side, boolean up, float x, float z) {
		return new Vector3f(side * x, up ? roof(x, z) : keel(x, z), z);
	}

	/** Which way the back or the belly faces there. */
	public static Vector3f out(int side, boolean up) {
		float k = up ? RISE : SINK;
		return new Vector3f(side * k / HALF, up ? 1.0F : -1.0F, k / LENGTH).normalize();
	}

	/** The neck and the bridge: x0 y0 z0 x1 y1 z1. */
	private static final float[][] TOWER = {{-16.0F, 42.0F, -119.0F, 16.0F, 63.0F, -78.0F}, {-32.0F, 62.0F, -121.0F, 32.0F, 72.6F, -84.0F}, {-26.0F, 72.0F, -115.0F, 26.0F, 84.0F, -101.0F}};

	/** Whether a place (with that much room round it) is in the ship: the shortest way out, or null. */
	public static @org.jspecify.annotations.Nullable Vector3f touch(float x, float y, float z, float m) {
		if (z < STERN - m || z > BOW + m) {
			return null;
		}

		float side = x < 0.0F ? -1.0F : 1.0F;
		float far = Math.abs(x);
		Vector3f best = null;

		if (far < half(z) + m && y < roof(x, z) + m && y > keel(x, z) - m) {
			best = shorter(best, 0.0F, roof(x, z) + m - y, 0.0F);
			best = shorter(best, 0.0F, keel(x, z) - m - y, 0.0F);
			best = shorter(best, side * (half(z) + m - far), 0.0F, 0.0F);
			best = shorter(best, 0.0F, 0.0F, STERN - m - z);
			return best;
		}

		for (float[] t : TIERS) {
			float w = t[3] + (t[2] - t[3]) * (t[1] - z) / (t[1] - t[0]);

			if (z > t[0] - m && z < t[1] + m && far < w + m && y > 0.0F && y < t[5] + m) {
				best = shorter(best, 0.0F, t[5] + m - y, 0.0F);
				best = shorter(best, side * (w + m - far), 0.0F, 0.0F);
				best = shorter(best, 0.0F, 0.0F, t[1] + m - z);
				return shorter(best, 0.0F, 0.0F, t[0] - m - z);
			}
		}

		for (float[] t : TOWER) {
			if (x > t[0] - m && x < t[3] + m && y > t[1] - m && y < t[4] + m && z > t[2] - m && z < t[5] + m) {
				best = shorter(best, side * (t[3] + m - far), 0.0F, 0.0F);
				best = shorter(best, 0.0F, t[4] + m - y, 0.0F);
				best = shorter(best, 0.0F, 0.0F, t[5] + m - z);
				return shorter(best, 0.0F, 0.0F, t[2] - m - z);
			}
		}

		return null;
	}

	private static Vector3f shorter(Vector3f best, float x, float y, float z) {
		Vector3f v = new Vector3f(x, y, z);
		return best == null || v.lengthSquared() < best.lengthSquared() ? v : best;
	}

	// --- What it is made of --------------------------------------------------------------------------------

	/** Colours and lights: as it was built, or burnt out. */
	public record Look(boolean lit, int pale, int grey, int belly, int dark) {
		public static final Look NEW = new Look(true, PALE, GREY, BELLY, DARK);
		public static final Look DEAD = new Look(false, 0x9A9CA0, 0x84868B, 0x74777D, 0x4C4F55);
	}

	private static MeshBuilder hull(MeshBuilder b) {
		return b.layer(Layer.SOLID).worldLight();
	}

	private static int shade(int colour, float k) {
		return Speeder.shade(colour, Math.min(1.0F, k));
	}

	/** A flat wall of small plates, its windows lit. */
	private static void wall(MeshBuilder b, Look look, int tint, float scale, List<Vector3f> points, Vector3f out) {
		// (Darker than the armour: the city stands out against it, its windows against the wall.)
		hull(b).colour(shade(tint, 0.80F)).tile(ShipsTiles.WEDGE_FINE, scale).polyFacing(points, out);

		if (look.lit) {
			b.layer(Layer.GLOW).fullBright().colour(WARM).tile(ShipsTiles.WEDGE_GLOW, scale).polyFacing(points, out);
			hull(b);
		}
	}

	private static void plate(MeshBuilder b, int tint, float scale, List<Vector3f> points, Vector3f out) {
		hull(b).colour(tint).tile(ShipsTiles.WEDGE_PLATE, scale).polyFacing(points, out);
	}

	private static void box(MeshBuilder b, int tint, int tile, float scale, double x0, double y0, double z0, double x1, double y1, double z1) {
		hull(b).colour(tint).tile(tile, scale).box(x0, y0, z0, x1, y1, z1);
	}

	private static void shine(MeshBuilder b, int tint, int tile, float scale, double x0, double y0, double z0, double x1, double y1, double z1) {
		b.layer(Layer.GLOW).fullBright().colour(tint).tile(tile, scale).box(x0, y0, z0, x1, y1, z1);
		hull(b).white();
	}

	// --- The wedge ------------------------------------------------------------------------------------------

	/** How far to the bow the hull still is, at a place across it (for broken ones). */
	private interface End {
		float at(float x);
	}

	/** Large plates of armour, each a little lighter or darker than its neighbours; between two places along it. */
	private static void armour(MeshBuilder b, Look look, float from, End to, long seed) {
		float wide = 14.0F;
		float deep = 20.0F;

		for (int side = -1; side <= 1; side += 2) {
			for (int up = 0; up < 2; up++) {
				Vector3f out = out(side, up == 1);
				Random random = new Random(seed * 31L + side * 7 + up);

				for (int i = 0; i * wide < HALF; i++) {
					// (The seams of one row do not meet those of the next.)
					float shift = i % 3 * 6.5F;
					float end = Math.min(BOW, to.at(side * (i + 0.5F) * wide));

					for (float z = from - shift; z < end; z += deep) {
						float z0 = Math.max(from, z);
						float z1 = Math.min(end, z + deep);
						int tone = random.nextInt(8);

						if (z1 - z0 < 0.01F) {
							continue;
						}

						List<Vector3f> points = piece(side, up == 1, i * wide, (i + 1) * wide, z0, z1);

						if (points == null) {
							continue;
						}

						int tint = up == 0 ? look.belly : tone < 2 ? look.grey : look.pale;
						hull(b).colour(shade(tint, tone == 7 ? 0.84F : 0.93F + 0.02F * tone));

						if (look.lit || random.nextInt(9) > 0) {
							b.tile(ShipsTiles.WEDGE_PLATE, tone % 2 == 0 ? 20.0F : 14.0F).polyFacing(points, out);
						} else {
							b.twoSided(true).tile(ShipsTiles.BURNT, 9.0F).polyFacing(points, out).twoSided(false);
						}

						if (look.lit && tone > 4) {
							b.layer(Layer.GLOW).fullBright().colour(WARM).tile(ShipsTiles.WEDGE_LIGHTS, 20.0F).polyFacing(points, out);
						}
					}
				}
			}
		}

		hull(b).white();
	}

	/** A place at its edge: so far from the stern's corner along it, so far in, at a height. */
	private static Vector3f edge(int side, float along, float in, float y) {
		float l = (float) Math.sqrt(HALF * HALF + LENGTH * LENGTH);
		float dx = -HALF / l;
		float dz = LENGTH / l;
		return new Vector3f(side * (HALF + dx * along - dz * in), y, STERN + dz * along + dx * in);
	}

	/** A block at the edge (its back is not seen). */
	private static void block(MeshBuilder b, int side, float a0, float a1, float in0, float in1, float y0, float y1) {
		Vector3f out = new Vector3f(side * LENGTH, 0.0F, HALF).normalize();
		Vector3f on = new Vector3f(-side * HALF, 0.0F, LENGTH).normalize();
		b.polyFacing(List.of(edge(side, a0, in0, y0), edge(side, a1, in0, y0), edge(side, a1, in0, y1), edge(side, a0, in0, y1)), out);
		b.polyFacing(List.of(edge(side, a0, in0, y1), edge(side, a1, in0, y1), edge(side, a1, in1, y1), edge(side, a0, in1, y1)), new Vector3f(0.0F, 1.0F, 0.0F));
		b.polyFacing(List.of(edge(side, a0, in0, y0), edge(side, a1, in0, y0), edge(side, a1, in1, y0), edge(side, a0, in1, y0)), new Vector3f(0.0F, -1.0F, 0.0F));
		b.polyFacing(List.of(edge(side, a1, in0, y0), edge(side, a1, in1, y0), edge(side, a1, in1, y1), edge(side, a1, in0, y1)), on);
		b.polyFacing(List.of(edge(side, a0, in0, y0), edge(side, a0, in1, y0), edge(side, a0, in1, y1), edge(side, a0, in0, y1)), new Vector3f(on).negate());
	}

	/** The seam round its edge: set back between the plates, machines of every size in it, rows of windows, a few guns, one bay on each side. */
	private static void seam(MeshBuilder b, Look look, int side, float from, float to, long seed) {
		float l = (float) Math.sqrt(HALF * HALF + LENGTH * LENGTH);
		float a0 = (from - STERN) / LENGTH * l;
		float a1 = (to - STERN) / LENGTH * l;
		float y = EDGE - LIP;
		Vector3f out = new Vector3f(side * LENGTH, 0.0F, HALF).normalize();
		Random random = new Random(seed * 17L + side);

		for (int up = -1; up <= 1; up += 2) {
			// The plates' own edge, pale, and the shadow under it.
			hull(b).colour(up > 0 ? look.pale : look.grey).tile(ShipsTiles.WEDGE_PLATE, 14.0F);
			b.polyFacing(List.of(edge(side, a0, 0.0F, up * y), edge(side, a1, 0.0F, up * y), edge(side, a1, 0.0F, up * EDGE), edge(side, a0, 0.0F, up * EDGE)), out);
			b.colour(DEEP).tile(ShipsTiles.CAPITAL_TRENCH, 8.0F);
			b.polyFacing(List.of(edge(side, a0, 0.0F, up * y), edge(side, a1, 0.0F, up * y), edge(side, a1, 5.0F, up * y), edge(side, a0, 5.0F, up * y)), new Vector3f(0.0F, -up, 0.0F));
		}

		List<Vector3f> back = List.of(edge(side, a0, 4.6F, -y), edge(side, a1, 4.6F, -y), edge(side, a1, 4.6F, y), edge(side, a0, 4.6F, y));
		b.colour(DARK).tile(ShipsTiles.CAPITAL_TRENCH, 7.0F).polyFacing(back, out);

		if (look.lit) {
			b.layer(Layer.GLOW).fullBright().colour(WARM).tile(ShipsTiles.WEDGE_GLOW, 9.0F).polyFacing(back, out);
			hull(b);
		}

		for (float a = a0 + 1.0F; a < a1 - 3.0F;) {
			float w = 1.0F + random.nextFloat() * 5.5F;
			float h = 0.5F + random.nextFloat() * 1.4F;
			float m = (random.nextFloat() - 0.5F) * 2.0F * (y - h);
			float in = 0.4F + random.nextFloat() * 3.2F;
			int kind = random.nextInt(6);
			hull(b).colour(kind < 2 ? look.dark : kind < 5 ? shade(look.grey, 0.78F) : look.grey).tile(kind % 2 == 0 ? ShipsTiles.WEDGE_FINE : ShipsTiles.CAPITAL_TRENCH, 5.0F);
			block(b, side, a, Math.min(a1, a + w), in, 4.6F, m - h, m + h);
			a += w * (0.55F + random.nextFloat() * 0.7F);
		}

		// The bay: a tall frame let into both plates, light in it.
		float bay = 0.46F * l;

		if (bay > a0 && bay + 20.0F < a1) {
			hull(b).colour(look.grey).tile(ShipsTiles.WEDGE_FINE, 6.0F);
			block(b, side, bay - 2.0F, bay, -0.8F, 5.0F, -5.6F, 5.6F);
			block(b, side, bay + 18.0F, bay + 20.0F, -0.8F, 5.0F, -5.6F, 5.6F);
			block(b, side, bay, bay + 18.0F, -0.8F, 5.0F, 4.0F, 5.6F);
			block(b, side, bay, bay + 18.0F, -0.8F, 5.0F, -5.6F, -4.0F);
			List<Vector3f> gate = List.of(edge(side, bay, 0.35F, -4.0F), edge(side, bay + 18.0F, 0.35F, -4.0F), edge(side, bay + 18.0F, 0.35F, 4.0F), edge(side, bay, 0.35F, 4.0F));
			b.colour(DEEP).tile(ShipsTiles.CAPITAL_TRENCH, 5.0F).polyFacing(gate, out);

			if (look.lit) {
				b.layer(Layer.GLOW).fullBright().colour(COLD).tile(ShipsTiles.STATION_GLOW, 4.0F).polyFacing(gate, out);
			}
		}

		hull(b).white();
	}

	/** The wall at its stern, set back a little between the plates, and the engines in it. */
	private static void back(MeshBuilder b, Look look) {
		float z = STERN + 4.5F;
		hull(b).colour(DARK).tile(ShipsTiles.CAPITAL_TRENCH, 9.0F);

		for (int side = -1; side <= 1; side += 2) {
			List<Vector3f> wall = List.of(new Vector3f(0.0F, roof(0.0F, STERN) - 0.6F, z), new Vector3f(side * (HALF - 3.0F), EDGE - 0.6F, z), new Vector3f(side * (HALF - 3.0F), -EDGE + 0.6F, z), new Vector3f(0.0F, keel(0.0F, STERN) + 0.6F, z));
			hull(b).colour(DARK).tile(ShipsTiles.CAPITAL_TRENCH, 9.0F).polyFacing(wall, new Vector3f(0.0F, 0.0F, -1.0F));

			if (look.lit) {
				b.layer(Layer.GLOW).fullBright().colour(WARM).tile(ShipsTiles.WEDGE_GLOW, 12.0F).polyFacing(wall, new Vector3f(0.0F, 0.0F, -1.0F));
			}

			for (int up = -1; up <= 1; up += 2) {
				// The rim of the plates that stand out over it: seen from behind, and its inner side.
				float mid = up > 0 ? roof(0.0F, STERN) : keel(0.0F, STERN);
				Vector3f p = new Vector3f(0.0F, mid, STERN);
				Vector3f q = new Vector3f(side * HALF, up * EDGE, STERN);
				hull(b).colour(up > 0 ? look.pale : look.grey).tile(ShipsTiles.WEDGE_PLATE, 14.0F);
				b.polyFacing(List.of(p, q, new Vector3f(q).add(0.0F, -up * LIP, 0.0F), new Vector3f(p).add(0.0F, -up * 1.4F, 0.0F)), new Vector3f(0.0F, 0.0F, -1.0F));
				b.colour(DEEP).tile(ShipsTiles.CAPITAL_TRENCH, 8.0F);
				b.polyFacing(List.of(new Vector3f(p).add(0.0F, -up * 1.4F, 0.0F), new Vector3f(q).add(0.0F, -up * LIP, 0.0F), new Vector3f(q).add(-side * 3.0F, -up * LIP, 4.5F), new Vector3f(p).add(0.0F, -up * 1.4F, 4.5F)),
						new Vector3f(0.0F, -up, 0.0F));
			}
		}

		Random random = new Random(91L);

		for (int i = 0; i < 90; i++) {
			float x = (random.nextFloat() * 2.0F - 1.0F) * 84.0F;
			float top = roof(x, STERN) - 2.4F;
			float low = keel(x, STERN) + 2.4F;
			float y = low + (top - low) * random.nextFloat();
			float w = 0.8F + random.nextFloat() * 3.2F;
			float h = 0.5F + random.nextFloat() * 1.6F;
			hull(b).colour(random.nextInt(3) == 0 ? shade(look.grey, 0.8F) : look.dark).tile(random.nextInt(2) == 0 ? ShipsTiles.WEDGE_FINE : ShipsTiles.CAPITAL_TRENCH, 6.0F);
			b.box(x - w, Math.max(low, y - h), z - 0.6 - random.nextFloat() * 2.4, x + w, Math.min(top, y + h), z + 1.0, MeshBuilder.ALL & ~MeshBuilder.SOUTH);
		}

		jet(b, look, 0.0F, 1.0F, STERN, 13.0F);
		jet(b, look, 38.0F, 0.6F, STERN, 11.4F);
		jet(b, look, -38.0F, 0.6F, STERN, 11.4F);

		for (int i = 0; i < 4; i++) {
			jet(b, look, i % 2 == 0 ? 19.6F : -19.6F, i < 2 ? 11.6F : -10.4F, STERN + 1.0F, 3.7F);
		}

		hull(b).white();
	}

	/** An engine that looks out of the stern: its ring, its bell, the fire in it. */
	public static void jet(MeshBuilder b, Look look, float x, float y, float z, float r) {
		int sides = r > 6.0F ? 24 : 12;
		hull(b).colour(look.grey).fit(ShipsTiles.WEDGE_FINE).can(new Vector3f(x, y, z + 5.5F), new Vector3f(0.0F, 0.0F, -5.0F - r * 0.12F), r * 1.12F, r * 1.05F, sides, 8.0F, false, false);
		b.colour(look.dark).fit(ShipsTiles.CAPITAL_TRENCH).can(new Vector3f(x, y, z + 0.4F), new Vector3f(0.0F, 0.0F, -r * 0.72F), r * 0.96F, r * 1.10F, sides, 8.0F, false, false);
		// (Its inner side: from the lip back in to the fire.)
		b.colour(DEEP).fit(ShipsTiles.CAPITAL_TRENCH).cylinder(new Vector3f(x, y, z - r * 0.32F), new Vector3f(0.0F, 0.0F, r * 0.62F), r * 1.10F, r * 0.72F, sides, 8.0F, false, false).twoSided(true)
				.can(new Vector3f(x, y, z - r * 0.32F), new Vector3f(0.0F, 0.0F, r * 0.62F), r * 1.08F, r * 0.74F, sides, 8.0F, false, false).twoSided(false);

		if (look.lit) {
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(0xE4F4FF);
			Loft.disc(b, x, y, z + r * 0.06F, r * 0.92F, false);
			Loft.halo(b, x, y, z - r * 0.6F, r * 2.3F, 0x4A88BE);
			b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(com.phiro.sabercraft.client.interior.tiles.EffectsTiles.STREAK).colour(0x24486C);
			b.quad(new Vector3f(x - r * 0.7F, y, z - r * 4.0F), new Vector3f(x + r * 0.7F, y, z - r * 4.0F), new Vector3f(x + r * 0.8F, y, z - r * 0.4F), new Vector3f(x - r * 0.8F, y, z - r * 0.4F), 0, 0, 1, 1, new Vector3f(0.0F, 1.0F, 0.0F));
			b.quad(new Vector3f(x, y - r * 0.7F, z - r * 4.0F), new Vector3f(x, y + r * 0.7F, z - r * 4.0F), new Vector3f(x, y + r * 0.8F, z - r * 0.4F), new Vector3f(x, y - r * 0.8F, z - r * 0.4F), 0, 0, 1, 1, new Vector3f(1.0F, 0.0F, 0.0F));
			b.twoSided(false);
		} else {
			b.fit(ShipsTiles.INTAKE).colour(0x303236);
			Loft.disc(b, x, y, z + r * 0.06F, r * 0.92F, false);
		}

		hull(b).white();
	}

	// --- What stands on it ------------------------------------------------------------------------------------

	/** The tiers of the city: from (stern) and to (bow) along it, half widths there, foot and top. */
	private static final float[][] TIERS = {{-128.5F, 34.0F, 47.0F, 9.0F, 10.0F, 25.5F}, {-126.5F, 2.0F, 37.0F, 10.0F, 25.5F, 31.5F}, {-124.0F, -32.0F, 28.0F, 11.0F, 31.5F, 37.5F}, {-121.0F, -62.0F, 20.5F, 11.5F, 37.5F, 43.5F}};

	/** Half the width of the lowest tier at a place, 0 before it. */
	public static float city(float z) {
		float[] t = TIERS[0];
		return z > t[1] ? 0.0F : t[3] + (t[2] - t[3]) * (t[1] - z) / (t[1] - t[0]);
	}

	/** The city on its back: four tiers, each one shorter and narrower, ledges with machines on them, walls full of windows. */
	public static void city(MeshBuilder b, Look look) {
		Random random = new Random(41L);

		for (int k = 0; k < TIERS.length; k++) {
			float[] t = TIERS[k];
			float in = 1.6F;
			float low = t[4];
			float high = t[5];
			int tint = k % 2 == 0 ? look.grey : look.pale;
			float slope = k == 0 ? 9.0F : 5.0F;
			Vector3f[][] c = new Vector3f[2][2];

			for (int side = 0; side < 2; side++) {
				int s = side * 2 - 1;
				// (Foot and top; stern, bow.)
				Vector3f a0 = new Vector3f(s * t[2], low, t[0]);
				Vector3f a1 = new Vector3f(s * t[3], low, t[1]);
				Vector3f h0 = new Vector3f(s * (t[2] - in), high, t[0]);
				Vector3f h1 = new Vector3f(s * (t[3] - in), high, t[1] - slope);
				c[side] = new Vector3f[] {h0, h1};
				Vector3f out = new Vector3f(s, 0.25F, (t[2] - t[3]) / (t[1] - t[0])).normalize();
				wall(b, look, tint, 9.0F, List.of(a0, a1, h1, h0), out);
				// A rim round its top.
				hull(b).colour(look.pale).tile(ShipsTiles.WEDGE_PLATE, 8.0F);
				b.polyFacing(List.of(h0, h1, new Vector3f(h1).add(s * 0.5F, 0.9F, 0.2F), new Vector3f(h0).add(s * 0.5F, 0.9F, 0.0F)), out);
				b.polyFacing(List.of(new Vector3f(h0).add(-s * 0.4F, 0.0F, 0.0F), new Vector3f(h1).add(-s * 0.4F, 0.0F, 0.0F), new Vector3f(h1).add(s * 0.5F, 0.9F, 0.2F), new Vector3f(h0).add(s * 0.5F, 0.9F, 0.0F)), new Vector3f(-s, 1.0F, 0.0F).normalize());

				// Buttresses along the wall, and boxes on the ledge below them.
				int count = Math.round((t[1] - t[0]) / 11.0F);

				for (int i = 0; i < count; i++) {
					float f = (i + 0.3F + random.nextFloat() * 0.4F) / count;
					float z = t[0] + (t[1] - t[0]) * f;
					float x = t[2] + (t[3] - t[2]) * f;
					float w = 0.7F + random.nextFloat() * 1.8F;
					float deep = 0.6F + random.nextFloat() * 1.8F;
					float top = low + (high - low) * (0.35F + 0.6F * random.nextFloat());
					hull(b).colour(shade(tint, 0.84F + 0.16F * random.nextFloat())).tile(ShipsTiles.WEDGE_FINE, 6.0F);
					b.box(Math.min(s * (x - 1.4F), s * (x + deep)), low - 1.0, z - w, Math.max(s * (x - 1.4F), s * (x + deep)), top, z + w, MeshBuilder.ALL & ~MeshBuilder.DOWN);
				}
			}

			List<Vector3f> front = List.of(new Vector3f(-t[3], low, t[1]), new Vector3f(t[3], low, t[1]), c[1][1], c[0][1]);
			wall(b, look, tint, 9.0F, front, new Vector3f(0.0F, slope / (high - low), 1.0F).normalize());
			wall(b, look, look.dark, 9.0F, List.of(new Vector3f(-t[2], low, t[0]), new Vector3f(t[2], low, t[0]), c[1][0], c[0][0]), new Vector3f(0.0F, 0.0F, -1.0F));
			plate(b, look.pale, 12.0F, List.of(c[0][0], c[1][0], c[1][1], c[0][1]), new Vector3f(0.0F, 1.0F, 0.0F));

			// On the roof before the next tier: vents, housings, low masts.
			float until = k + 1 < TIERS.length ? TIERS[k + 1][1] : -84.0F;

			for (int i = 0; i < 16; i++) {
				float z = until + 1.5F + (t[1] - slope - until - 3.0F) * random.nextFloat();
				float w = t[3] + (t[2] - t[3]) * (t[1] - z) / (t[1] - t[0]) - in - 2.0F;
				float x = (random.nextFloat() * 2.0F - 1.0F) * w;
				float s = 0.5F + random.nextFloat() * 1.7F;
				hull(b).colour(random.nextInt(3) == 0 ? look.dark : look.grey).tile(random.nextInt(2) == 0 ? ShipsTiles.WEDGE_FINE : ShipsTiles.CAPITAL_TRENCH, 5.0F);
				b.box(x - s, high - 0.2, z - s * 1.2, x + s, high + 0.5 + random.nextFloat() * 1.4, z + s * 1.2, MeshBuilder.ALL & ~MeshBuilder.DOWN);
			}
		}

		// The street down the middle, from the city's front to the bow.
		hull(b).colour(look.grey);
	}

	/** The spine on its back, from before the city to the bow; to: where it ends. */
	private static void spine(MeshBuilder b, Look look, float to) {
		Random random = new Random(57L);

		for (float z = 30.0F; z < Math.min(to, 168.0F); z += 6.0F) {
			float w = 2.9F - (z - 30.0F) * 0.012F;
			float y = roof(0.0F, z + 6.0F) - 0.5F;
			box(b, random.nextInt(3) == 0 ? look.dark : look.grey, ShipsTiles.WEDGE_FINE, 6.0F, -w, y, z, w, y + 1.5 + random.nextFloat() * 0.9, z + 5.4);
		}

		hull(b).white();
	}

	/** The tower: its foot, the neck, the bridge across it, two domes, the array between them. */
	public static void tower(MeshBuilder b, Look look) {
		// The neck: broad below, its front leaning back.
		float[][] foot = {{16.0F, -119.0F, 43.0F}, {13.0F, -118.0F, 52.0F}, {11.5F, -117.0F, 63.0F}};
		float[] front = {-74.0F, -84.0F, -88.0F};

		for (int i = 0; i + 1 < foot.length; i++) {
			float[] p = foot[i];
			float[] q = foot[i + 1];

			for (int side = -1; side <= 1; side += 2) {
				wall(b, look, look.pale, 8.0F, List.of(new Vector3f(side * p[0], p[2], p[1]), new Vector3f(side * p[0] * 0.8F, p[2], front[i]), new Vector3f(side * q[0] * 0.8F, q[2], front[i + 1]), new Vector3f(side * q[0], q[2], q[1])),
						new Vector3f(side, 0.2F, 0.05F).normalize());
				// Ribs up its flanks.
				hull(b).colour(look.grey).tile(ShipsTiles.WEDGE_FINE, 5.0F);

				for (int k = 0; k < 3; k++) {
					float z = -112.0F + k * 9.0F;
					b.box(Math.min(side * (q[0] * 0.86F), side * (p[0] * 0.98F)), p[2] - 0.5, z, Math.max(side * (q[0] * 0.86F), side * (p[0] * 0.98F)), q[2] - 0.6, z + 3.0, MeshBuilder.ALL & ~MeshBuilder.DOWN);
				}
			}

			wall(b, look, look.pale, 8.0F, List.of(new Vector3f(-p[0] * 0.8F, p[2], front[i]), new Vector3f(p[0] * 0.8F, p[2], front[i]), new Vector3f(q[0] * 0.8F, q[2], front[i + 1]), new Vector3f(-q[0] * 0.8F, q[2], front[i + 1])),
					new Vector3f(0.0F, 0.5F, 1.0F).normalize());
			wall(b, look, look.dark, 8.0F, List.of(new Vector3f(-p[0], p[2], p[1]), new Vector3f(p[0], p[2], p[1]), new Vector3f(q[0], q[2], q[1]), new Vector3f(-q[0], q[2], q[1])), new Vector3f(0.0F, 0.0F, -1.0F));
		}

		// The bridge: six-cornered from ahead, its brow drawn forward in the middle.
		float[][] head = {Loft.half(-121.0F, 24.0F, 72.5F, 31.0F, 68.0F, 27.0F, 62.5F), Loft.half(-98.0F, 25.0F, 72.5F, 32.0F, 68.0F, 28.0F, 62.0F), Loft.half(-84.5F, 15.0F, 70.8F, 18.5F, 67.8F, 15.5F, 64.0F)};
		int points = (head[0].length - 1) / 2;

		for (int f = 0; f + 1 < head.length; f++) {
			for (int e = 0; e < points; e++) {
				int g = (e + 1) % points;
				Vector3f p = at(head[f], e);
				Vector3f q = at(head[f + 1], e);
				Vector3f r = at(head[f + 1], g);
				Vector3f s = at(head[f], g);
				Vector3f out = new Vector3f(p).add(q).add(r).add(s).mul(0.25F).sub(0.0F, 67.5F, -103.0F);
				boolean top = out.y > 3.0F && Math.abs(out.x) < 6.0F;

				for (List<Vector3f> half : List.of(List.of(p, q, r), List.of(p, r, s))) {
					Vector3f n = new Vector3f(half.get(1)).sub(half.get(0)).cross(new Vector3f(half.get(2)).sub(half.get(0)));

					if (n.lengthSquared() < 1.0E-5F) {
						continue;
					}

					n.normalize();

					if (n.dot(out) < 0.0F) {
						n.negate();
					}

					if (top) {
						plate(b, look.pale, 10.0F, half, n);
					} else {
						wall(b, look, look.pale, 9.0F, half, n);
					}
				}
			}
		}

		List<Vector3f> brow = new ArrayList<>();
		List<Vector3f> nape = new ArrayList<>();

		for (int i = 0; i < points; i++) {
			brow.add(at(head[2], i));
			nape.add(at(head[0], i));
		}

		plate(b, look.grey, 8.0F, brow, new Vector3f(0.0F, 0.0F, 1.0F));
		wall(b, look, look.dark, 8.0F, nape, new Vector3f(0.0F, 0.0F, -1.0F));
		// Its windows: one dark band with light behind it across the brow, and along the slanting sides.
		hull(b).colour(DEEP).tile(ShipsTiles.CAPITAL_TRENCH, 4.0F).box(-13.0, 66.4, -84.6, 13.0, 68.8, -83.9);

		if (look.lit) {
			for (int i = 0; i < 13; i++) {
				shine(b, WARM, ShipsTiles.LAMP, 2.0F, -12.2 + i * 1.92, 67.0, -83.95, -10.9 + i * 1.92, 68.2, -83.8);
			}
		}

		for (int side = -1; side <= 1; side += 2) {
			// A dome of flat facets on its stand.
			hull(b).colour(look.grey).fit(ShipsTiles.WEDGE_FINE).can(new Vector3f(side * 19.5F, 72.0F, -108.0F), new Vector3f(0.0F, 3.0F, 0.0F), 4.0F, 2.8F, 10, 6.0F, false, false);
			b.colour(look.pale).fit(ShipsTiles.WEDGE_PLATE).sphere(new Vector3f(side * 19.5F, 79.2F, -108.0F), 5.6F, 12, 8);
			box(b, look.dark, ShipsTiles.CAPITAL_TRENCH, 3.0F, side * 19.5 - 5.9, 78.8, -108.6, side * 19.5 + 5.9, 79.6, -107.4);
			// Behind the domes: low housings.
			box(b, look.grey, ShipsTiles.WEDGE_FINE, 6.0F, side * 19.5 - 4.5, 72.2, -119.0, side * 19.5 + 4.5, 74.6, -114.5);
			hull(b).colour(look.dark).fit(ShipsTiles.PLATE).pipe(0.22F, 5, side * 8.5F, 72.0F, -112.0F, side * 8.5F, 84.0F, -112.6F).pipe(0.16F, 4, side * 11.0F, 72.0F, -104.0F, side * 11.0F, 79.0F, -104.3F);
		}

		// The array between them: a comb of plates on a stand.
		box(b, look.grey, ShipsTiles.WEDGE_FINE, 6.0F, -7.0, 72.2, -116.0, 7.0, 74.8, -100.0);
		box(b, look.dark, ShipsTiles.CAPITAL_TRENCH, 4.0F, -1.2, 74.8, -109.6, 1.2, 78.0, -107.4);

		for (int i = 0; i < 5; i++) {
			box(b, look.pale, ShipsTiles.WEDGE_FINE, 5.0F, -5.6 + i * 2.4, 78.0, -110.0, -4.0 + i * 2.4, 83.0 - Math.abs(i - 2) * 0.9, -107.0);
		}

		if (look.lit) {
			lamp(b, 8.5F, 84.4F, -112.6F, 0xFF5A48, 2.4F);
			lamp(b, -8.5F, 84.4F, -112.6F, 0xFF5A48, 2.4F);
		}

		hull(b).white();
	}

	private static Vector3f at(float[] frame, int i) {
		return new Vector3f(frame[1 + i * 2], frame[2 + i * 2], frame[0]);
	}

	private static void lamp(MeshBuilder b, float x, float y, float z, int colour, float r) {
		float s = r * 0.12F;
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(colour).box(x - s, y - s, z - s, x + s, y + s, z + s);
		Loft.halo(b, x, y, z, r, Speeder.shade(colour, 0.7F));
	}

	/** A heavy turret with two long barrels, its foot at 0; turned round y. */
	public static void turret(MeshBuilder b, Look look, float x, float y, float z, float size, float turn, float up) {
		b.push().translate(x, y, z).rotateY(turn).scale(size, size, size);
		hull(b).colour(look.dark).fit(ShipsTiles.CAPITAL_TRENCH).can(new Vector3f(0.0F, -1.2F, 0.0F), new Vector3f(0.0F, 1.9F, 0.0F), 2.2F, 2.0F, 12, 6.0F, false, true);
		b.colour(look.pale).tile(ShipsTiles.WEDGE_FINE, 3.0F).box(-1.5, 0.6, -1.7, 1.5, 2.0, 1.4).colour(look.grey).box(-1.0, 2.0, -1.4, 1.0, 2.4, 0.8);
		b.push().translate(0.0, 1.3, 1.0).rotateX(-up);

		for (int side = -1; side <= 1; side += 2) {
			b.colour(look.grey).fit(ShipsTiles.PLATE).pipe(0.34F, 7, side * 0.8F, 0.0F, 0.0F, side * 0.8F, 0.0F, 2.4F);
			b.colour(look.dark).pipe(0.22F, 6, side * 0.8F, 0.0F, 2.4F, side * 0.8F, 0.0F, 6.2F).pipe(0.30F, 6, side * 0.8F, 0.0F, 5.4F, side * 0.8F, 0.0F, 6.4F);
		}

		b.pop();
		b.white().pop();
	}

	private static void turrets(MeshBuilder b, Look look, float to) {
		for (int side = -1; side <= 1; side += 2) {
			for (int i = 0; i < 4; i++) {
				float z = -104.0F + i * 21.0F;
				float x = city(z) + 9.5F;

				if (z > to) {
					continue;
				}

				// (On a round step of the armour.)
				float y = roof(x, z);
				hull(b).colour(look.grey).fit(ShipsTiles.WEDGE_FINE).can(new Vector3f(side * x, y - 2.5F, z), new Vector3f(0.0F, 3.6F, 0.0F), 6.4F, 5.6F, 14, 8.0F, false, true);
				turret(b, look, side * x, y + 1.6F, z, 1.9F, look.lit ? side * (16.0F + i * 5.0F) : side * (70.0F - i * 33.0F), look.lit ? 6.0F : -4.0F);
			}
		}

		hull(b).white();
	}

	/** Below: the great hangar, the small one before it, the dome of the reactor, machines round them. */
	private static void under(MeshBuilder b, Look look, float to) {
		float[][] bays = {{13.0F, -22.0F, 34.0F}, {6.0F, 52.0F, 68.0F}};

		for (float[] bay : bays) {
			if (bay[2] > to) {
				continue;
			}

			float w = bay[0];
			float y = keel(0.0F, bay[1]) - 0.4F;
			float rim = y - 1.6F;
			float high = keel(w + 4.0F, bay[2]) + 1.0F;
			hull(b).colour(look.grey).tile(ShipsTiles.WEDGE_FINE, 8.0F);
			b.box(-w - 4.0, rim, bay[1] - 4.0, -w, high, bay[2] + 4.0).box(w, rim, bay[1] - 4.0, w + 4.0, high, bay[2] + 4.0);
			b.box(-w, rim, bay[1] - 4.0, w, high, bay[1]).box(-w, rim, bay[2], w, high, bay[2] + 4.0);
			// Inside: dark walls, light from its decks, racks across it.
			float deep = keel(w, bay[2]) + 0.8F;
			b.colour(DEEP).tile(ShipsTiles.CAPITAL_TRENCH, 6.0F).box(-w, deep - 0.1, bay[1], w, deep, bay[2], MeshBuilder.DOWN);

			if (look.lit) {
				b.layer(Layer.GLOW).fullBright().colour(COLD).tile(ShipsTiles.STATION_GLOW, 7.0F).box(-w, deep - 0.1, bay[1], w, deep, bay[2], MeshBuilder.DOWN);
				shine(b, WARM, ShipsTiles.LAMP, 3.0F, -w - 0.05, y - 1.0, bay[1] + 2.0, -w + 0.15, y - 0.5, bay[2] - 2.0);
				shine(b, WARM, ShipsTiles.LAMP, 3.0F, w - 0.15, y - 1.0, bay[1] + 2.0, w + 0.05, y - 0.5, bay[2] - 2.0);
			}

			for (float z = bay[1] + 7.0F; z < bay[2] - 3.0F; z += 9.0F) {
				box(b, look.dark, ShipsTiles.CAPITAL_TRENCH, 4.0F, -w, y + 0.2, z, w, y + 1.2, z + 1.2);
			}
		}

		float z = -66.0F;
		float y = keel(0.0F, z);
		hull(b).colour(look.grey).fit(ShipsTiles.WEDGE_FINE).can(new Vector3f(0.0F, y + 5.0F, z), new Vector3f(0.0F, -6.4F, 0.0F), 19.0F, 17.6F, 28, 10.0F, false, false);
		b.colour(look.belly).fit(ShipsTiles.WEDGE_PLATE).push().translate(0.0, y - 1.0, z).scale(1.0F, 0.62F, 1.0F).sphere(new Vector3f(), 15.8F, 22, 12).pop();
		b.colour(look.dark).fit(ShipsTiles.CAPITAL_TRENCH).can(new Vector3f(0.0F, y - 0.8F, z), new Vector3f(0.0F, -0.8F, 0.0F), 17.6F, 15.2F, 28, 10.0F, false, false);
		Random random = new Random(77L);

		for (int i = 0; i < 70; i++) {
			float cz = -120.0F + random.nextFloat() * 220.0F;
			float x = (random.nextFloat() * 2.0F - 1.0F) * half(cz) * 0.6F;
			float s = 0.6F + random.nextFloat() * 2.2F;

			if (cz > to - 6.0F || Math.hypot(x, cz - z) < 21.0 || Math.abs(x) < 20.0F && cz > -29.0F && cz < 76.0F) {
				continue;
			}

			float low = keel(x, cz);
			hull(b).colour(random.nextInt(3) == 0 ? look.dark : look.grey).tile(random.nextInt(2) == 0 ? ShipsTiles.WEDGE_FINE : ShipsTiles.CAPITAL_TRENCH, 5.0F);
			b.box(x - s, low - 0.3 - random.nextFloat() * 0.9, cz - s * 1.8, x + s, low + 1.6, cz + s * 1.8, MeshBuilder.ALL & ~MeshBuilder.UP);
		}

		hull(b).white();
	}

	/** Low blocks on the armour, so that it looks as large as it is; none under the city. */
	private static void clutter(MeshBuilder b, Look look, float from, float to, int count) {
		Random random = new Random(23L);

		for (int i = 0; i < count; i++) {
			float z = from + (to - from) * random.nextFloat();
			float x = (random.nextFloat() * 2.0F - 1.0F) * half(z) * 0.94F;
			float s = 0.5F + random.nextFloat() * 1.8F;

			if (Math.abs(x) < city(z) + 3.0F || half(z) - Math.abs(x) < 4.0F || Math.abs(x) < 5.0F) {
				continue;
			}

			float y = roof(x, z);
			hull(b).colour(random.nextInt(4) == 0 ? look.dark : random.nextBoolean() ? look.grey : look.pale).tile(random.nextInt(2) == 0 ? ShipsTiles.WEDGE_FINE : ShipsTiles.WEDGE_PLATE, 6.0F);
			b.box(x - s, y - 1.6, z - s * 1.7, x + s, y + 0.3 + random.nextFloat() * 0.8, z + s * 1.7, MeshBuilder.ALL & ~MeshBuilder.DOWN);
		}

		hull(b).white();
	}

	/** The point of its bow: a small blunt block between the plates. */
	private static void tip(MeshBuilder b, Look look) {
		box(b, look.grey, ShipsTiles.WEDGE_FINE, 5.0F, -1.6, -2.0, BOW - 12.0, 1.6, 2.0, BOW - 4.0);
		hull(b).white();
	}

	// --- Whole and broken ---------------------------------------------------------------------------------------

	/** As it was built. */
	public static void whole(MeshBuilder b) {
		whole(b, FILL);
	}

	/** {@code fill}: how bright it is on the side away from the sun; less than nothing: lit as the pen is set already. */
	public static void whole(MeshBuilder b, float fill) {
		if (fill >= 0.0F) {
			b.space(SpaceSky.SUN, fill);
		}

		Look look = Look.NEW;
		armour(b, look, STERN, x -> BOW, 1L);
		seam(b, look, 1, STERN, BOW - 6.0F, 1L);
		seam(b, look, -1, STERN, BOW - 6.0F, 1L);
		back(b, look);
		tip(b, look);
		spine(b, look, BOW);
		city(b, look);
		tower(b, look);
		turrets(b, look, BOW);
		under(b, look, BOW);
		clutter(b, look, STERN + 4.0F, BOW - 24.0F, 130);
		hull(b).white();
	}

	/** Where it broke, at a place across it: steps, no two alike. */
	private static float torn(float x, float where, long seed) {
		int i = Mth.floor(x / 14.0F);
		return where + (Math.floorMod(i * 7919 + (int) seed * 104729, 97) / 97.0F - 0.5F) * 34.0F;
	}

	/** How thick the armour is, and how high a deck, where one looks into them. */
	private static final float ARMOUR = 1.5F;
	private static final float DECK = 7.0F;

	/** The rooms of one column of the cut, deck over deck, each as deep as it broke, with floors and walls that have an edge. */
	private static void rooms(MeshBuilder b, float x0, float x1, float z, int column, boolean toBow, long seed) {
		float to = toBow ? 1.0F : -1.0F;
		Vector3f out = new Vector3f(0.0F, 0.0F, to);
		float low = Math.min(keel(x0, z), keel(x1, z));
		float high = Math.max(roof(x0, z), roof(x1, z));

		for (int j = Mth.floor(low / DECK); j * DECK < high; j++) {
			float a0 = Math.max(j * DECK, keel(x0, z));
			float a1 = Math.max(j * DECK, keel(x1, z));
			float c0 = Math.min((j + 1) * DECK, roof(x0, z));
			float c1 = Math.min((j + 1) * DECK, roof(x1, z));

			if (c0 - a0 < 0.2F && c1 - a1 < 0.2F) {
				continue;
			}

			c0 = Math.max(a0, c0);
			c1 = Math.max(a1, c1);
			int h = Math.floorMod((column * 73856093 ^ j * 19349663 ^ (int) seed * 83492791) >> 4, 9973);
			float back = z - to * (2.5F + h % 11);
			float dark = 1.0F - Math.abs(back - z) * 0.03F;
			boolean corridor = h % 4 == 1;
			hull(b).colour(shade(h % 9 == 0 ? 0xA88C76 : 0xB4B4B8, dark)).fit(corridor ? ShipsTiles.CORRIDOR : ShipsTiles.DECKS);
			float v = corridor ? 0.0F : h % 6 / 8.0F;
			b.quad(new Vector3f(x0, a0, back), new Vector3f(x1, a1, back), new Vector3f(x1, c1, back), new Vector3f(x0, c0, back), 0.0F, corridor ? 1.0F : v + 0.25F, corridor ? 1.0F : 0.5F, v, out);

			if (corridor && h % 3 == 0) {
				b.layer(Layer.GLOW).fullBright().colour(0xA07C48).fit(ShipsTiles.CORRIDOR_GLOW).quad(new Vector3f(x0, a0, back), new Vector3f(x1, a1, back), new Vector3f(x1, c1, back), new Vector3f(x0, c0, back), 0.0F, 1.0F, 1.0F, 0.0F, out);
				hull(b);
			}

			b.colour(shade(0x86888E, dark)).tile(ShipsTiles.CAPITAL_TRENCH, 12.0F);
			b.polyFacing(List.of(new Vector3f(x0, a0, back), new Vector3f(x1, a1, back), new Vector3f(x1, a1, z), new Vector3f(x0, a0, z)), new Vector3f(0.0F, 1.0F, 0.0F));
			b.colour(shade(0x66686E, dark)).polyFacing(List.of(new Vector3f(x0, c0, back), new Vector3f(x1, c1, back), new Vector3f(x1, c1, z), new Vector3f(x0, c0, z)), new Vector3f(0.0F, -1.0F, 0.0F));
			b.colour(shade(0x767880, dark)).polyFacing(List.of(new Vector3f(x0, a0, back), new Vector3f(x0, c0, back), new Vector3f(x0, c0, z), new Vector3f(x0, a0, z)), new Vector3f(1.0F, 0.0F, 0.0F));
			b.polyFacing(List.of(new Vector3f(x1, a1, back), new Vector3f(x1, c1, back), new Vector3f(x1, c1, z), new Vector3f(x1, a1, z)), new Vector3f(-1.0F, 0.0F, 0.0F));
			// (Where floor and wall tore.)
			b.colour(0xA2A4AA).fit(ShipsTiles.PLATE).polyFacing(List.of(new Vector3f(x0, a0 - 0.35F, z), new Vector3f(x1, a1 - 0.35F, z), new Vector3f(x1, a1 + 0.35F, z), new Vector3f(x0, a0 + 0.35F, z)), out);
			b.polyFacing(List.of(new Vector3f(x0 - 0.3F, a0, z), new Vector3f(x0 + 0.3F, a0, z), new Vector3f(x0 + 0.3F, c0, z), new Vector3f(x0 - 0.3F, c0, z)), out);
		}
	}

	/** The cut through it: floors one over the other, beams and pipes that stand out. toBow: whether one looks at it from the bow's side. */
	private static void section(MeshBuilder b, Look look, End end, boolean toBow, long seed) {
		Random random = new Random(seed);
		Vector3f out = new Vector3f(0.0F, 0.0F, toBow ? 1.0F : -1.0F);

		for (int i = -7; i < 7; i++) {
			float x0 = i * 14.0F;
			float x1 = x0 + 14.0F;
			float z = end.at((i + 0.5F) * 14.0F);
			float w = half(z);

			if (Math.min(Math.abs(x0), Math.abs(x1)) > w - 1.0F) {
				continue;
			}

			float a = Mth.clamp(x0, -w, w);
			float c = Mth.clamp(x1, -w, w);
			rooms(b, a, c, z, i, toBow, seed);
			// The armour over and under them, as thick as it is.
			float front = z + out.z * 0.06F;
			hull(b).colour(0xB0B2B8).tile(ShipsTiles.PLATE, 8.0F);
			b.polyFacing(List.of(new Vector3f(a, roof(a, z) - ARMOUR, front), new Vector3f(c, roof(c, z) - ARMOUR, front), new Vector3f(c, roof(c, z), front), new Vector3f(a, roof(a, z), front)), out);
			b.polyFacing(List.of(new Vector3f(a, keel(a, z), front), new Vector3f(c, keel(c, z), front), new Vector3f(c, keel(c, z) + ARMOUR, front), new Vector3f(a, keel(a, z) + ARMOUR, front)), out);

			// The wall of a step to the next one.
			float next = end.at((i + 1.5F) * 14.0F);

			if (x1 < w && Math.abs(next - z) > 0.5F) {
				float n0 = Math.min(next, z);
				float n1 = Math.max(next, z);
				b.colour(0x8E8E92).tile(ShipsTiles.CAPITAL_TRENCH, 16.0F).twoSided(true).polyFacing(List.of(new Vector3f(x1, keel(x1, n0), n0), new Vector3f(x1, keel(x1, n1), n1), new Vector3f(x1, roof(x1, n1), n1), new Vector3f(x1, roof(x1, n0), n0)), new Vector3f(1.0F, 0.0F, 0.0F)).twoSided(false);
			}

			for (int k = 0; k < 7; k++) {
				float x = a + (c - a) * random.nextFloat();
				float low = keel(x, z);
				float y = low + (roof(x, z) - low) * random.nextFloat();
				float far = (toBow ? 1 : -1) * (3.0F + random.nextFloat() * 11.0F);
				b.fit(random.nextInt(3) == 0 ? ShipsTiles.RUST : ShipsTiles.PLATE).colour(random.nextInt(3) == 0 ? 0x8A7060 : 0x7E8086);
				b.pipe(0.25F + random.nextFloat() * 0.45F, 4, x, y, z - far * 0.4F, x + (float) random.nextGaussian(), y + (float) random.nextGaussian(), z + far, x + (float) random.nextGaussian() * 3.0F, y + (float) random.nextGaussian() * 3.0F, z + far * 1.35F);
			}
		}

		hull(b).white();
	}

	/** The greater part of a dead one: its bow is broken off. */
	public static void stern(MeshBuilder b) {
		b.space(SpaceSky.SUN, FILL * 0.6F);
		Look look = Look.DEAD;
		End end = x -> torn(x, 58.0F, 3L);
		armour(b, look, STERN, end, 2L);
		seam(b, look, 1, STERN, end.at(half(58.0F)) - 4.0F, 2L);
		seam(b, look, -1, STERN, end.at(-half(58.0F)) - 4.0F, 2L);
		section(b, look, end, true, 5L);
		back(b, look);
		spine(b, look, 36.0F);
		city(b, look);
		tower(b, look);
		turrets(b, look, 40.0F);
		under(b, look, 40.0F);
		clutter(b, look, STERN + 4.0F, 34.0F, 90);
		hull(b).white();
	}

	/** The bow of a dead one. */
	public static void bow(MeshBuilder b) {
		b.space(SpaceSky.SUN, FILL * 0.6F);
		Look look = Look.DEAD;
		End end = x -> torn(x, 74.0F, 9L);

		for (int i = -7; i < 7; i++) {
			// (From its broken end on: column by column.)
			int column = i;
			float from = end.at((i + 0.5F) * 14.0F);
			int side = i < 0 ? -1 : 1;
			float x0 = Math.min(Math.abs(i), Math.abs(i + 1)) * 14.0F;
			Random random = new Random(column * 31L);

			for (float z = from; z < BOW; z += 20.0F) {
				for (int up = 0; up < 2; up++) {
					List<Vector3f> points = piece(side, up == 1, x0, x0 + 14.0F, z, Math.min(BOW, z + 20.0F));

					if (points != null) {
						hull(b).colour(shade(up == 1 ? look.pale : look.belly, 0.82F + 0.18F * random.nextFloat())).twoSided(true);
						b.tile(random.nextInt(8) == 0 ? ShipsTiles.BURNT : ShipsTiles.WEDGE_PLATE, 14.0F).polyFacing(points, out(side, up == 1)).twoSided(false);
					}
				}
			}
		}

		seam(b, look, 1, 84.0F, BOW - 6.0F, 4L);
		seam(b, look, -1, 80.0F, BOW - 6.0F, 4L);
		section(b, look, end, false, 6L);
		tip(b, look);
		clutter(b, look, 96.0F, BOW - 24.0F, 40);
		hull(b).white();
	}
}
