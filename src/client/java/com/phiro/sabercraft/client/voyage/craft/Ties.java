package com.phiro.sabercraft.client.voyage.craft;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;

/**
 * Phase 34: the small ships of the Empire, all of one family: a ball with a round window of eight panes, held
 * between two dark wings by short stout arms. The fighter has flat six-cornered wings taller than they are long;
 * the interceptor's are bent and run out into four points ahead of the pilot; the bomber has two hulls side by side
 * and wings that fold round them. Bright frames round dark panels, so that one knows them against black space as well
 * as against the clouds, two red engines behind. They look to +z, the middle of the ball is the origin.
 */
public final class Ties {
	private static final int HULL = 0xC2CAD4;
	private static final int FRAME = 0xD4DAE2;
	private static final int DARK = 0x6A727E;
	/** The panels' own tile is nearly black already. */
	private static final int PANEL = 0xD8DEEC;
	private static final int RUST = 0xA08C82;
	private static final int RED = 0xB4402E;
	/** Where a wing of a fighter stands. */
	private static final float WING = 2.45F;

	private Ties() {
	}

	private static MeshBuilder solid(MeshBuilder b) {
		return b.layer(Layer.SOLID).worldLight();
	}

	/** The ball: window, frame round it, hatch, chin guns, engines. */
	private static void ball(MeshBuilder b, int hull, float power, int detail, float seconds, boolean warm) {
		solid(b).colour(hull).fit(ShipsTiles.TIE_HULL).sphere(new Vector3f(), 1.10F, detail > 1 ? 16 : detail > 0 ? 10 : 7, detail > 1 ? 10 : detail > 0 ? 7 : 5);
		int sides = detail > 1 ? 16 : 10;
		// The window: the ball is cut off in front, a dark ring runs round the cut.
		b.colour(DARK).fit(ShipsTiles.FIGHTER_DARK).can(new Vector3f(0.0F, 0.0F, 0.70F), new Vector3f(0.0F, 0.0F, 0.42F), 0.93F, 0.79F, sides, 4.0F, false, true);
		b.white().fit(ShipsTiles.TIE_WINDOW);
		Loft.disc(b, 0.0F, 0.0F, 1.135F, 0.78F, true);

		if (detail > 0) {
			// The hatch on top, two guns under the chin.
			b.colour(hull).fit(ShipsTiles.FIGHTER).can(new Vector3f(0.0F, 0.98F, -0.12F), new Vector3f(0.0F, 0.17F, 0.0F), 0.46F, 0.40F, detail > 1 ? 10 : 6, 2.0F, false, true);

			for (int side = -1; side <= 1; side += 2) {
				b.colour(DARK).fit(ShipsTiles.FIGHTER_DARK).pipe(0.075F, 5, side * 0.34F, -0.88F, 0.45F, side * 0.34F, -0.90F, 1.42F);
			}
		}

		// Behind: a flat plate, two red engines in it.
		solid(b).colour(DARK).fit(ShipsTiles.FIGHTER_DARK).can(new Vector3f(0.0F, 0.0F, -0.86F), new Vector3f(0.0F, 0.0F, -0.27F), 0.74F, 0.62F, sides, 3.0F, false, true);
		float flicker = 0.9F + 0.1F * (float) Math.sin(seconds * 41.0);
		int fire = warm ? 0xFFC060 : 0xFF5444;
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(Speeder.shade(fire, 0.35F + 0.65F * power * flicker));
		Loft.disc(b, -0.31F, 0.0F, -1.145F, 0.20F, false);
		Loft.disc(b, 0.31F, 0.0F, -1.145F, 0.20F, false);

		if (power > 0.02F) {
			Loft.halo(b, 0.0F, 0.0F, -1.35F, 1.0F + 0.7F * power, Speeder.shade(warm ? 0xFF9A40 : 0xFF3A28, 0.6F * power * flicker));
		}

		solid(b).white();
	}

	/** An arm from the ball to a wing: thick at the ball, thinner in the middle, and a socket. */
	private static void arm(MeshBuilder b, int hull, int side, float from, float to, float r, int detail) {
		int sides = detail > 1 ? 12 : detail > 0 ? 8 : 5;
		float middle = from + (to - from) * 0.55F;
		solid(b).colour(hull).fit(ShipsTiles.TIE_HULL).can(new Vector3f(side * from, 0.0F, 0.0F), new Vector3f(side * (middle - from), 0.0F, 0.0F), r * 1.35F, r * 0.80F, sides, 3.0F, false, false);
		b.can(new Vector3f(side * middle, 0.0F, 0.0F), new Vector3f(side * (to - middle), 0.0F, 0.0F), r * 0.80F, r * 1.05F, sides, 3.0F, false, false);

		if (detail > 0) {
			b.colour(DARK).fit(ShipsTiles.FIGHTER_DARK).can(new Vector3f(side * (middle - 0.07F), 0.0F, 0.0F), new Vector3f(side * 0.14F, 0.0F, 0.0F), r * 0.98F, r * 0.98F, sides, 3.0F, true, true);
		}
	}

	/** A bar of a frame, square, from one place to another. */
	private static void bar(MeshBuilder b, float r, Vector3f p, Vector3f q) {
		b.pipe(r, 4, p.x, p.y, p.z, q.x, q.y, q.z);
	}

	/** A field of a wing between its hub and two corners, seen from both sides: its ribs run along the outer edge. */
	private static void field(MeshBuilder b, Vector3f hub, Vector3f p, Vector3f q, Vector3f out) {
		for (int face = -1; face <= 1; face += 2) {
			Vector3f n = new Vector3f(out).mul(face);
			Vector3f o = new Vector3f(n).mul(0.05F);
			b.patch(java.util.List.of(new float[] {hub.x + o.x, hub.y + o.y, hub.z + o.z, 0.5F, 1.0F}, new float[] {p.x + o.x, p.y + o.y, p.z + o.z, 0.0F, 0.0F}, new float[] {q.x + o.x, q.y + o.y, q.z + o.z, 1.0F, 0.0F}), n);
		}
	}

	/** The six-cornered wing. */
	private static void wing(MeshBuilder b, int frame, int panel, float high, float deep, int detail) {
		float[][] p = {{0.0F, deep}, {high, deep * 0.52F}, {high, -deep * 0.52F}, {0.0F, -deep}, {-high, -deep * 0.52F}, {-high, deep * 0.52F}};
		Vector3f hub = new Vector3f();
		Vector3f out = new Vector3f(1.0F, 0.0F, 0.0F);
		solid(b).colour(panel).fit(ShipsTiles.SOLAR);

		for (int i = 0; i < 6; i++) {
			field(b, hub, new Vector3f(0.0F, p[i][0], p[i][1]), new Vector3f(0.0F, p[(i + 1) % 6][0], p[(i + 1) % 6][1]), out);
		}

		b.colour(frame).fit(ShipsTiles.TIE_HULL);

		for (int i = 0; i < 6; i++) {
			Vector3f a = new Vector3f(0.0F, p[i][0], p[i][1]);
			bar(b, detail > 0 ? 0.13F : 0.16F, a, new Vector3f(0.0F, p[(i + 1) % 6][0], p[(i + 1) % 6][1]));
			bar(b, 0.095F, new Vector3f(a).mul(0.12F), a);
		}

		int sides = 6;
		b.can(new Vector3f(-0.17F, 0.0F, 0.0F), new Vector3f(0.34F, 0.0F, 0.0F), 0.66F, 0.66F, sides, 3.0F, true, true);

		if (detail > 0) {
			b.colour(DARK).fit(ShipsTiles.FIGHTER_DARK).can(new Vector3f(-0.25F, 0.0F, 0.0F), new Vector3f(0.50F, 0.0F, 0.0F), 0.36F, 0.36F, sides, 2.0F, true, true);
		}
	}

	/** The usual one; kind 1: one built to ram (a prow of iron, its frames rusty, its wings turned in a little). */
	public static void fighter(MeshBuilder b, int kind, float power, int detail, float seconds) {
		boolean ram = kind == 1;
		int hull = ram ? RUST : HULL;
		ball(b, hull, power, detail, seconds, ram);

		if (ram) {
			b.white().fit(ShipsTiles.RUST).can(new Vector3f(0.0F, -0.1F, 0.95F), new Vector3f(0.0F, -0.1F, 1.9F), 0.60F, 0.05F, 6, 2.0F, false, false);
			b.fit(ShipsTiles.PLATE_PAINT).colour(0xC83A26);

			for (int i = 0; i < 6; i++) {
				double a = i * Math.PI / 3.0;
				b.pipe(0.08F, 4, (float) Math.cos(a) * 1.0F, (float) Math.sin(a) * 1.0F, 0.3F, (float) Math.cos(a) * 0.35F, (float) Math.sin(a) * 0.35F - 0.1F, 2.0F);
			}
		}

		for (int side = -1; side <= 1; side += 2) {
			arm(b, hull, side, 0.90F, WING, 0.40F, detail);
			b.push().translate(side * WING, 0.0, 0.0);

			if (ram) {
				b.rotateY(side * -14.0F);
			}

			wing(b, ram ? 0xB08A78 : FRAME, ram ? 0xE0B8A8 : PANEL, 2.85F, 2.30F, detail);
			b.pop();
		}

		if (ram && seconds % 0.5F < 0.22F) {
			Loft.halo(b, 0.0F, -0.2F, 2.9F, 1.3F, 0xD03018);
		}

		solid(b).white();
	}

	/** What is left of one that has flown into something: 0: the ball with one wing, its other arm torn off; 1: the wing that is missing. */
	public static void broken(MeshBuilder b, int part, int detail, float seconds) {
		if (part == 1) {
			// (Its middle is the wing's: it turns over itself.)
			wing(b, FRAME, PANEL, 2.85F, 2.30F, detail);
			b.colour(DARK).fit(ShipsTiles.FIGHTER_DARK).can(new Vector3f(-0.2F, 0.0F, 0.0F), new Vector3f(-0.75F, 0.1F, 0.05F), 0.36F, 0.24F, 6, 2.0F, false, true);
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(0xFF8A3C);
			b.box(-1.0, -0.1, -0.12, -0.9, 0.2, 0.2);
			solid(b).white();
			return;
		}

		ball(b, HULL, 0.0F, detail, seconds, false);
		arm(b, HULL, 1, 0.90F, WING, 0.40F, detail);
		b.push().translate(WING, 0.0, 0.0).rotateZ(9.0F);
		wing(b, FRAME, PANEL, 2.85F, 2.30F, detail);
		b.pop();
		// The stump of the other arm, and what burns in it.
		solid(b).colour(DARK).fit(ShipsTiles.FIGHTER_DARK).can(new Vector3f(-0.90F, 0.0F, 0.0F), new Vector3f(-0.62F, 0.12F, 0.0F), 0.54F, 0.30F, 7, 3.0F, false, true);
		float flicker = 0.75F + 0.25F * (float) Math.sin(seconds * 53.0) * (float) Math.sin(seconds * 31.0);
		Loft.halo(b, -1.7F, 0.1F, 0.0F, 2.3F, Speeder.shade(0xFF8438, flicker));
		Loft.halo(b, -1.55F, 0.1F, 0.0F, 1.0F, Speeder.shade(0xFFE0A0, flicker));
		solid(b).white();
	}

	/** The points of an interceptor's wing (x counted outwards): root behind, root ahead, the point, the heel. */
	private static Vector3f[] dagger(int side, int up) {
		return new Vector3f[] {new Vector3f(side * 2.35F, 0.0F, -1.95F), new Vector3f(side * 2.35F, 0.0F, 0.55F), claw(side, up), new Vector3f(side * 1.62F, up * 2.45F, -1.55F)};
	}

	/** Where the points of its wings are (side, up: -1, 1): what it carries with another hangs there. */
	public static Vector3f claw(int side, int up) {
		return new Vector3f(side * 1.55F, up * 2.65F, 3.25F);
	}

	/** An interceptor: bent wings with four points ahead, red bars on them, a gun at each. */
	public static void interceptor(MeshBuilder b, float power, int detail, float seconds) {
		ball(b, HULL, power, detail, seconds, false);

		for (int side = -1; side <= 1; side += 2) {
			arm(b, HULL, side, 0.90F, 2.35F, 0.40F, detail);

			for (int up = -1; up <= 1; up += 2) {
				Vector3f[] p = dagger(side, up);
				Vector3f n = new Vector3f(p[1]).sub(p[0]).cross(new Vector3f(p[3]).sub(p[0])).normalize();
				solid(b).colour(PANEL).fit(ShipsTiles.SOLAR);

				for (int face = -1; face <= 1; face += 2) {
					Vector3f to = new Vector3f(n).mul(face);
					Vector3f o = new Vector3f(to).mul(0.05F);
					b.patch(java.util.List.of(new float[] {p[0].x + o.x, p[0].y + o.y, p[0].z + o.z, 0.0F, 1.0F}, new float[] {p[1].x + o.x, p[1].y + o.y, p[1].z + o.z, 0.55F, 1.0F}, new float[] {p[2].x + o.x, p[2].y + o.y, p[2].z + o.z, 1.0F, 0.1F},
							new float[] {p[3].x + o.x, p[3].y + o.y, p[3].z + o.z, 0.05F, 0.0F}), to);
				}

				b.colour(FRAME).fit(ShipsTiles.TIE_HULL);

				for (int i = 0; i < 4; i++) {
					bar(b, i == 1 ? 0.15F : 0.12F, p[i], p[(i + 1) % 4]);
				}

				bar(b, 0.09F, p[0], new Vector3f(p[2]).lerp(p[3], 0.55F));
				b.colour(RED).fit(ShipsTiles.PLATE_PAINT);
				bar(b, 0.105F, new Vector3f(p[1]).lerp(p[2], 0.42F), new Vector3f(p[0]).lerp(p[3], 0.62F));

				if (detail > 0) {
					b.colour(DARK).fit(ShipsTiles.FIGHTER_DARK).pipe(0.08F, 5, p[2].x, p[2].y, p[2].z - 0.4F, p[2].x, p[2].y, p[2].z + 0.55F);
				}

				b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(0xFF9080).box(p[2].x - 0.09, p[2].y - 0.09, p[2].z + 0.5, p[2].x + 0.09, p[2].y + 0.09, p[2].z + 0.66);
				Loft.halo(b, p[2].x, p[2].y, p[2].z + 0.6F, 0.7F, 0x90301F);
			}

			solid(b).colour(FRAME).fit(ShipsTiles.TIE_HULL).can(new Vector3f(side * 2.20F, 0.0F, -0.3F), new Vector3f(side * 0.34F, 0.0F, 0.0F), 0.62F, 0.50F, 6, 3.0F, true, true);
		}

		solid(b).white();
	}

	/** One of a pair that carries a net between them; nothing but the lights at its claws tell it from another. */
	public static void netter(MeshBuilder b, int side, float power, int detail, float seconds) {
		interceptor(b, power, detail, seconds);

		for (int up = -1; up <= 1; up += 2) {
			Vector3f tip = claw(side, up);
			Loft.halo(b, tip.x, tip.y, tip.z, 1.2F, 0xC04830);
		}
	}

	/** A bomber: two hulls side by side, mines (so many are left) below the second one; beacon 0..1: the false distress light on its back. */
	public static void bomber(MeshBuilder b, float power, int mines, float beacon, int detail, float seconds) {
		int sides = detail > 1 ? 16 : detail > 0 ? 10 : 6;

		for (int side = -1; side <= 1; side += 2) {
			// (The pilot sits in the one, what falls out of it lies in the other.)
			boolean pilot = side > 0;
			float x = side * 1.62F;
			solid(b).colour(HULL).fit(ShipsTiles.TIE_HULL).can(new Vector3f(x, 0.0F, -2.6F), new Vector3f(0.0F, 0.0F, 4.7F), 1.38F, 1.38F, sides, 5.0F, false, false);
			b.can(new Vector3f(x, 0.0F, 2.1F), new Vector3f(0.0F, 0.0F, 0.85F), 1.38F, 1.02F, sides, 5.0F, false, true);
			b.can(new Vector3f(x, 0.0F, -2.6F), new Vector3f(0.0F, 0.0F, -0.8F), 1.38F, 0.95F, sides, 5.0F, false, true);
			b.colour(DARK).fit(ShipsTiles.FIGHTER_DARK).can(new Vector3f(x, 0.0F, 0.9F), new Vector3f(0.0F, 0.0F, 0.35F), 1.44F, 1.44F, sides, 6.0F, true, true).can(new Vector3f(x, 0.0F, -1.9F), new Vector3f(0.0F, 0.0F, 0.35F), 1.44F, 1.44F, sides, 6.0F, true, true);
			b.can(new Vector3f(x, 0.0F, 2.85F), new Vector3f(0.0F, 0.0F, 0.22F), 1.04F, 0.92F, sides, 4.0F, false, true);

			if (pilot) {
				b.white().fit(ShipsTiles.TIE_WINDOW);
				Loft.disc(b, x, 0.0F, 3.10F, 0.92F, true);
			} else {
				// (Shut: a round lid with a bolt in its middle.)
				b.colour(HULL).fit(ShipsTiles.TIE_HULL).can(new Vector3f(x, 0.0F, 3.02F), new Vector3f(0.0F, 0.0F, 0.16F), 0.80F, 0.66F, sides, 4.0F, false, true);
				b.colour(DARK).fit(ShipsTiles.FIGHTER_DARK).can(new Vector3f(x, 0.0F, 3.14F), new Vector3f(0.0F, 0.0F, 0.14F), 0.26F, 0.20F, 8, 2.0F, false, true);
			}

			float flicker = 0.92F + 0.08F * (float) Math.sin(seconds * 37.0 + side);
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(Speeder.shade(0xFF5444, 0.35F + 0.65F * power * flicker));
			Loft.disc(b, x - 0.38F, 0.0F, -3.42F, 0.26F, false);
			Loft.disc(b, x + 0.38F, 0.0F, -3.42F, 0.26F, false);

			if (power > 0.02F) {
				Loft.halo(b, x, 0.0F, -3.7F, 1.6F, Speeder.shade(0xFF3A28, 0.6F * power * flicker));
			}

			// The wing: three panels, the upper and the lower one bent in over the hulls.
			arm(b, HULL, side, 2.8F, 4.05F, 0.46F, detail);
			Vector3f[][] w = {{new Vector3f(side * 4.1F, -1.35F, -2.5F), new Vector3f(side * 4.1F, -1.35F, 2.1F), new Vector3f(side * 4.1F, 1.35F, 2.1F), new Vector3f(side * 4.1F, 1.35F, -2.5F)},
					{new Vector3f(side * 4.1F, 1.35F, -2.5F), new Vector3f(side * 4.1F, 1.35F, 2.1F), new Vector3f(side * 2.55F, 3.25F, 1.55F), new Vector3f(side * 2.55F, 3.25F, -2.1F)},
					{new Vector3f(side * 4.1F, -1.35F, -2.5F), new Vector3f(side * 4.1F, -1.35F, 2.1F), new Vector3f(side * 2.55F, -3.25F, 1.55F), new Vector3f(side * 2.55F, -3.25F, -2.1F)}};

			for (Vector3f[] p : w) {
				Vector3f n = new Vector3f(p[1]).sub(p[0]).cross(new Vector3f(p[3]).sub(p[0])).normalize();
				solid(b).colour(PANEL).fit(ShipsTiles.SOLAR);

				for (int face = -1; face <= 1; face += 2) {
					Vector3f o = new Vector3f(n).mul(face * 0.06F);
					b.quad(new Vector3f(p[0]).add(o), new Vector3f(p[1]).add(o), new Vector3f(p[2]).add(o), new Vector3f(p[3]).add(o), 0, 1, 1, 0, new Vector3f(n).mul(face));
				}

				b.colour(FRAME).fit(ShipsTiles.TIE_HULL);

				for (int i = 0; i < 4; i++) {
					bar(b, 0.15F, p[i], p[(i + 1) % 4]);
				}

				bar(b, 0.11F, new Vector3f(p[0]).lerp(p[1], 0.5F), new Vector3f(p[3]).lerp(p[2], 0.5F));
			}

			b.can(new Vector3f(side * 3.95F, 0.0F, -0.2F), new Vector3f(side * 0.34F, 0.0F, 0.0F), 0.72F, 0.60F, 6, 3.0F, true, true);
		}

		// What holds the two together.
		solid(b).colour(DARK).fit(ShipsTiles.FIGHTER_DARK).box(-0.7, -0.55, -1.9, 0.7, 0.55, 1.2);
		b.colour(HULL).fit(ShipsTiles.FIGHTER).box(-0.42, 0.5, -1.2, 0.42, 1.0, 0.4);

		if (beacon > 0.01F) {
			// (A lifeboat's lamp. It is none.)
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(Speeder.shade(0xE8FFF0, 0.3F + 0.7F * beacon)).sphere(new Vector3f(0.0F, 1.35F, -0.4F), 0.34F, 8, 6);
			Loft.halo(b, 0.0F, 1.35F, -0.4F, 3.4F, Speeder.shade(0x8CD8A8, beacon));
		}

		for (int i = 0; i < Math.min(mines, 4); i++) {
			b.push().translate(-1.62 + (i % 2 == 0 ? -0.5 : 0.5), -1.75, -1.5 + i / 2 * 1.7).scale(0.50F, 0.50F, 0.50F);
			Stormcraft.mine(b, Math.min(detail, 1), 0.0F);
			b.pop();
		}

		solid(b).white();
	}

	static void previewFighter(MeshBuilder b) {
		b.translate(0.0, 4.0, 0.0);
		fighter(b, 0, 1.0F, 2, 0.3F);
	}

	static void previewRam(MeshBuilder b) {
		b.translate(0.0, 4.0, 0.0);
		fighter(b, 1, 1.0F, 2, 0.1F);
	}

	static void previewBroken(MeshBuilder b) {
		b.translate(-2.0, 4.0, 0.0);
		broken(b, 0, 2, 0.3F);
		b.translate(-7.0, 0.0, 0.0).rotateZ(24.0F);
		broken(b, 1, 2, 0.3F);
	}

	static void previewInterceptor(MeshBuilder b) {
		b.translate(0.0, 4.0, 0.0);
		interceptor(b, 1.0F, 2, 0.3F);
	}

	static void previewBomber(MeshBuilder b) {
		b.translate(0.0, 4.0, 0.0);
		bomber(b, 1.0F, 4, 1.0F, 2, 0.3F);
	}
}
