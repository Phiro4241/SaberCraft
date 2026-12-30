package com.phiro.sabercraft.client.voyage.craft;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;

/**
 * Phase 34: the small ships of the seventh mission, all of our own design: the petrel (a rescue cutter of the
 * old coast that learnt to fly, with a lamp on its fin) and what the blockade sends after her: things that
 * look like what a deep sea would send. Noses to +z, zero the middle.
 */
public final class Stormcraft {
	private static final int WHITE = InteriorAtlas.WHITE;
	/** The wing with the crooked seam. */
	private static final int SEAM = -1;
	/** The petrel: her middle over the ground when she stands on her skids. */
	public static final float PETREL_HIGH = 2.3F;
	/** Where her two guns end (x to both sides). */
	public static final float GUN_X = 3.35F;
	public static final float GUN_Y = 0.55F;
	public static final float GUN_Z = 3.6F;
	/** Her paints: hull, accent, keel. 0: the player's, 1: the racer's, 2: a third. */
	private static final int[][] PAINTS = {{0xE9E1CE, 0xD9622B, 0x8A3B2C}, {0xBE4030, 0xF0EADC, 0x3A4A58}, {0x5E8C92, 0xE8C25A, 0x5A4238}};
	private static final int STEEL = 0x6B7580;
	private static final int DARK = 0x3C444D;
	private static final int COLD = 0xDCEBFF;

	private Stormcraft() {
	}

	static void previewPetrel(MeshBuilder b) {
		b.translate(0.0, PETREL_HIGH, 0.0);
		petrel(b, 0, 1.0F, 0.0F, 2, 1.0F, 0.0F, true);
	}

	static void previewPetrelFlying(MeshBuilder b) {
		b.translate(0.0, 4.0, 0.0);
		petrel(b, 1, 0.0F, 0.9F, 2, 1.0F, 0.0F, true);
	}

	static void previewFoes(MeshBuilder b) {
		b.translate(-6.0, 4.0, 0.0);
		sprat(b, 0.8F, 2, 1.0F);
		b.translate(8.0, 0.0, 0.0);
		angler(b, 0.8F, 3, 2, 1.0F);
	}

	static void previewNetter(MeshBuilder b) {
		b.translate(-5.0, 4.0, 0.0);
		netter(b, 1, 0.8F, 2, 1.0F);
		b.translate(6.0, 0.0, 0.0);
		cleaner(b, 0.6F, 2, 1.0F);
		b.translate(4.5, 0.0, 0.0);
		mine(b, 2, 0.1F);
	}

	static void previewBlade(MeshBuilder b) {
		b.translate(0.0, 6.0, 0.0);
		blade(b, 1.0F, 2, 1.0F);
	}

	// --- The petrel ----------------------------------------------------------------------------------------

	/** A frame of her hull, like a boat's: the rail, the chine, the keel. */
	private static float[] frame(float z, float wide, float rail, float chine, float keel) {
		return Loft.half(z, wide * 0.80F, rail, wide, rail - 0.16F, wide * 0.92F, chine, wide * 0.50F, chine - (chine - keel) * 0.68F, 0.0F, keel);
	}

	private static final float[][] HULL = {frame(-4.3F, 0.62F, 0.62F, 0.05F, -0.38F), frame(-3.0F, 0.96F, 0.60F, -0.14F, -0.76F), frame(-0.8F, 1.10F, 0.56F, -0.22F, -0.92F), frame(1.6F, 1.00F, 0.58F, -0.18F, -0.88F),
			frame(3.4F, 0.70F, 0.70F, -0.02F, -0.62F), frame(4.7F, 0.36F, 0.86F, 0.22F, -0.20F), frame(5.5F, 0.10F, 1.00F, 0.58F, 0.36F)};

	/**
	 * The petrel. legs 0..1: how far her skids are out; power 0..1: her engines; detail 3: seen by the one who sits
	 * in her (no roof, no glass); lean: -1..1 how hard she turns (her rudder and flaps follow); lamp: the light on her fin.
	 */
	public static void petrel(MeshBuilder b, int paint, float legs, float power, int detail, float seconds, float lean, boolean lamp) {
		int[] p = PAINTS[Math.floorMod(paint, PAINTS.length)];
		b.push();
		b.layer(Layer.SOLID).worldLight();
		// Planks above, a painted stripe, the keel in anti-fouling red.
		b.colour(p[0]);
		Loft.skin(b, 1.3F, new int[] {ShipsTiles.PLATE_PAINT}, 3, 1, 2, false, HULL);
		Loft.skin(b, 1.3F, new int[] {ShipsTiles.PLATE_PAINT}, 5, 7, 8, false, HULL);
		b.colour(p[1]);
		Loft.skin(b, 1.3F, new int[] {ShipsTiles.PLATE_PAINT}, 3, 0, 1, false, HULL);
		Loft.skin(b, 1.3F, new int[] {ShipsTiles.PLATE_PAINT}, 5, 8, 9, false, HULL);
		b.colour(p[2]);
		Loft.skin(b, 1.3F, new int[] {ShipsTiles.PLATE_PAINT, ShipsTiles.PLATE_PAINT, ShipsTiles.RUST}, 7, 2, 7, false, HULL);
		b.white();
		Loft.cap(b, ShipsTiles.FIGHTER_DARK, HULL[0], false);
		// Her deck.
		Loft.deck(b, ShipsTiles.PLANK, 1.1F, HULL, 0.50F, -4.2F, 4.6F, 0.05F);

		if (detail < 3) {
			house(b, p, detail);
		}

		if (detail > 0) {
			gear(b, p, detail, seconds);
		}

		for (int side = -1; side <= 1; side += 2) {
			wing(b, side, p, power, detail, seconds, lean);
		}

		fin(b, p, detail, seconds, lean, lamp);

		if (legs > 0.02F) {
			float foot = -PETREL_HIGH + (1.0F - legs) * 1.2F;

			for (int side = -1; side <= 1; side += 2) {
				float x = side * 1.15F;
				b.fit(ShipsTiles.PLATE).colour(0xB8B4AC).pipe(0.08F, 6, side * 0.62F, -0.5F, 1.5F, x, foot + 0.16F, 1.9F).pipe(0.08F, 6, side * 0.62F, -0.5F, -2.1F, x, foot + 0.16F, -2.4F);
				b.fit(ShipsTiles.PLANK_PAINT).colour(p[1]).box(x - 0.11, foot, -3.1, x + 0.11, foot + 0.17, 2.6);
				b.fit(ShipsTiles.PLATE).colour(0xB8B4AC).pipe(0.09F, 6, x, foot + 0.08F, 2.55F, x, foot + 0.42F, 3.2F);
			}
		}

		b.pop();
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** The wheelhouse: she was a boat, and nobody ever saw a reason to change that. */
	private static void house(MeshBuilder b, int[] p, int detail) {
		float y0 = 0.50F;
		float y1 = 1.52F;
		Vector3f[] low = {new Vector3f(-0.72F, y0, 1.95F), new Vector3f(0.72F, y0, 1.95F), new Vector3f(0.78F, y0, -0.95F), new Vector3f(-0.78F, y0, -0.95F)};
		Vector3f[] high = {new Vector3f(-0.50F, y1, 1.20F), new Vector3f(0.50F, y1, 1.20F), new Vector3f(0.62F, y1 + 0.06F, -0.80F), new Vector3f(-0.62F, y1 + 0.06F, -0.80F)};
		Vector3f[] out = {new Vector3f(0.0F, 0.4F, 1.0F), new Vector3f(1.0F, 0.2F, 0.0F), new Vector3f(0.0F, 0.0F, -1.0F), new Vector3f(-1.0F, 0.2F, 0.0F)};

		for (int i = 0; i < 4; i++) {
			int k = (i + 1) % 4;
			b.colour(p[0]).fit(ShipsTiles.PLATE_PAINT).quad(high[i], high[k], low[k], low[i], 0.0F, 0.0F, 1.0F, 1.0F, out[i]);
			Vector3f n = new Vector3f(out[i]).normalize().mul(0.012F);

			if (i == 2) {
				// (The door at the back.)
				b.colour(p[2]).fit(ShipsTiles.PLANK_PAINT).box(-0.26, y0 + 0.04, -0.975, 0.26, y1 - 0.14, -0.92, MeshBuilder.NORTH);
				continue;
			}

			// Panes between narrow bars.
			int panes = i == 0 ? 2 : 3;

			for (int w = 0; w < panes; w++) {
				float u0 = 0.09F + w * (0.82F / panes) + 0.025F;
				float u1 = 0.09F + (w + 1) * (0.82F / panes) - 0.025F;
				b.white().fit(ShipsTiles.CANOPY).quad(on(high, low, i, k, u0, 0.16F).add(n), on(high, low, i, k, u1, 0.16F).add(n), on(high, low, i, k, u1, 0.66F).add(n), on(high, low, i, k, u0, 0.66F).add(n), 0.0F, 0.0F, 1.0F, 1.0F, out[i]);
			}
		}

		// The roof hangs over a little; a searchlight on it.
		b.colour(p[1]).fit(ShipsTiles.PLATE_PAINT).prism(new float[] {-0.60F, 1.38F, 0.60F, 1.38F, 0.72F, -0.92F, -0.72F, -0.92F}, y1 + 0.01F, y1 + 0.10F, true, true);

		if (detail > 0) {
			b.white().fit(ShipsTiles.BRASS).can(new Vector3f(0.0F, y1 + 0.27F, 0.62F), new Vector3f(0.0F, 0.0F, 0.42F), 0.17F, 0.22F, 9, 1.0F, true, false);
			b.fit(ShipsTiles.PLATE).pipe(0.04F, 5, 0.0F, y1 + 0.08F, 0.80F, 0.0F, y1 + 0.22F, 0.80F);
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(0xFFE9BC);
			Loft.disc(b, 0.0F, y1 + 0.27F, 1.03F, 0.18F, true);
			b.layer(Layer.SOLID).worldLight().white();
			// The horn, and an aerial somebody has mended with wire.
			b.fit(ShipsTiles.BRASS).can(new Vector3f(0.34F, y1 + 0.17F, 0.3F), new Vector3f(0.02F, 0.0F, 0.42F), 0.04F, 0.10F, 7, 1.0F, true, false);
			b.fit(ShipsTiles.PLATE).pipe(0.018F, 4, -0.42F, y1 + 0.08F, -0.6F, -0.50F, y1 + 0.95F, -0.92F).pipe(0.030F, 4, -0.445F, y1 + 0.38F, -0.70F, -0.465F, y1 + 0.52F, -0.76F);
		}
	}

	private static Vector3f on(Vector3f[] high, Vector3f[] low, int i, int k, float u, float v) {
		return new Vector3f(high[i]).lerp(high[k], u).lerp(new Vector3f(low[i]).lerp(low[k], u), v);
	}

	/** What a rescue boat carries: rope along the rail, rings, a winch at the stern, a bow light. */
	private static void gear(MeshBuilder b, int[] p, int detail, float seconds) {
		for (int side = -1; side <= 1; side += 2) {
			if (detail > 1) {
				float[] rope = new float[27];

				for (int i = 0; i < 9; i++) {
					float z = -3.4F + i * 0.95F;
					rope[i * 3] = side * (Loft.width(HULL, z, 0.40F) + 0.05F);
					rope[i * 3 + 1] = i % 2 == 0 ? 0.42F : 0.22F;
					rope[i * 3 + 2] = z;
				}

				b.fit(ShipsTiles.ROPE).colour(0xE4D6B4).pipe(0.035F, 4, rope);
			}

			// A life ring on the house's side.
			int parts = detail > 1 ? 12 : 6;

			for (int i = 0; i < parts; i++) {
				double a = Math.PI * 2.0 * i / parts;
				double c = Math.PI * 2.0 * (i + 1) / parts;
				boolean band = i * 4 / parts % 2 == 0;
				float x = side * 0.80F;
				b.fit(ShipsTiles.CANVAS).colour(band ? 0xD9622B : 0xF2ECDE).pipe(0.075F, 5, x, 0.98F + (float) Math.sin(a) * 0.27F, -1.35F + (float) Math.cos(a) * 0.27F, x, 0.98F + (float) Math.sin(c) * 0.27F,
						-1.35F + (float) Math.cos(c) * 0.27F);
			}
		}

		b.white();
		// The post it hangs on, the winch with its rope.
		b.fit(ShipsTiles.PLATE).box(-0.84, 0.50, -1.42, 0.84, 0.60, -1.30).box(-0.80, 0.55, -1.40, -0.74, 1.26, -1.32).box(0.74, 0.55, -1.40, 0.80, 1.26, -1.32);
		b.fit(ShipsTiles.ROPE).colour(0xD8C8A0).can(new Vector3f(-0.34F, 0.80F, -3.3F), new Vector3f(0.68F, 0.0F, 0.0F), 0.22F, 0.22F, 9, 2.0F, false, false);
		b.fit(ShipsTiles.BRASS).white().can(new Vector3f(-0.42F, 0.80F, -3.3F), new Vector3f(0.08F, 0.0F, 0.0F), 0.32F, 0.32F, 9, 1.0F, true, true).can(new Vector3f(0.34F, 0.80F, -3.3F), new Vector3f(0.08F, 0.0F, 0.0F), 0.32F, 0.32F, 9, 1.0F, true, true);

		if (detail > 1) {
			b.fit(ShipsTiles.CRATE).colour(0xC8A878).box(-0.52, 0.50, -2.5, -0.06, 0.80, -2.0).fit(ShipsTiles.CANVAS).colour(p[1]).can(new Vector3f(0.12F, 0.62F, -2.25F), new Vector3f(0.46F, 0.0F, 0.06F), 0.12F, 0.12F, 7, 1.0F, true, true);
			// Bow rail.
			b.fit(ShipsTiles.BRASS).white();

			for (int side = -1; side <= 1; side += 2) {
				b.pipe(0.028F, 4, side * 0.66F, 1.02F, 2.7F, side * 0.44F, 1.16F, 4.0F, 0.0F, 1.30F, 5.3F).pipe(0.024F, 4, side * 0.60F, 0.62F, 3.2F, side * 0.60F, 1.06F, 3.2F).pipe(0.024F, 4, side * 0.36F, 0.74F, 4.3F, side * 0.37F, 1.20F, 4.3F);
			}
		}

		// Side lights: red to port, green to starboard. (Left is +x.)
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(0xFF4A38).box(0.66, 0.92, 1.66, 0.76, 1.06, 1.78).colour(0x58FF8C).box(-0.76, 0.92, 1.66, -0.66, 1.06, 1.78);
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** Gull wings: up to the bend with the engine in it, then down to the tip. */
	private static void wing(MeshBuilder b, int side, int[] p, float power, int detail, float seconds, float lean) {
		// x, y, front z, back z, half as thick
		float[][] s = {{0.92F, 0.30F, 1.75F, -2.25F, 0.16F}, {3.35F, 1.42F, 1.05F, -1.95F, 0.13F}, {5.35F, 0.78F, 0.05F, -2.05F, 0.09F}, {7.0F, 0.12F, -1.05F, -2.20F, 0.04F}};

		for (int i = 0; i < 3; i++) {
			float[] a = s[i];
			float[] c = s[i + 1];
			float along = (float) Math.hypot(c[0] - a[0], c[1] - a[1]);
			Vector3f up = new Vector3f(-side * (c[1] - a[1]) / along, (c[0] - a[0]) / along, 0.0F);

			for (int face = -1; face <= 1; face += 2) {
				Vector3f n = new Vector3f(up).mul(face);
				Vector3f af = point(side, a, 2, n, 0.35F);
				Vector3f am = middle(side, a, n);
				Vector3f ab = point(side, a, 3, n, 0.20F);
				Vector3f cf = point(side, c, 2, n, 0.35F);
				Vector3f cm = middle(side, c, n);
				Vector3f cb = point(side, c, 3, n, 0.20F);
				boolean tip = i == 2;
				b.colour(tip ? p[1] : p[0]);
				Loft.piece(b, 1.4F, new int[] {ShipsTiles.PLATE_PAINT}, 11 + i * 3 + face, af, cf, cm, am, new Vector3f(n).add(0.0F, 0.0F, 0.25F));
				b.colour(i == 1 && face > 0 ? p[1] : i == 0 ? 0xC8C2B4 : p[0]);
				Loft.piece(b, 1.4F, new int[] {ShipsTiles.PLATE_PAINT, ShipsTiles.PLATE_PAINT, ShipsTiles.PLATE}, 23 + i * 3 + face, am, cm, cb, ab, new Vector3f(n).add(0.0F, 0.0F, -0.1F));

				if (i == 1 && side == SEAM && p == PAINTS[0] && detail > 1) {
					seam(b, new Vector3f[] {af, am, ab}, new Vector3f[] {cf, cm, cb}, n);
				}
			}

			// The front edge, rubbed bright; the back edge.
			b.colour(0xCFC8B8).fit(ShipsTiles.PLATE);
			b.quad(point(side, a, 2, up, 0.35F), point(side, c, 2, up, 0.35F), point(side, c, 2, new Vector3f(up).negate(), 0.35F), point(side, a, 2, new Vector3f(up).negate(), 0.35F), 0, 0, 1, 0.3F, new Vector3f(0.0F, 0.0F, 1.0F));
			b.fit(ShipsTiles.FIGHTER_DARK).white();
			b.quad(point(side, a, 3, up, 0.20F), point(side, c, 3, up, 0.20F), point(side, c, 3, new Vector3f(up).negate(), 0.20F), point(side, a, 3, new Vector3f(up).negate(), 0.20F), 0, 0, 1, 0.3F, new Vector3f(0.0F, 0.0F, -1.0F));

			// A flap on the outer wing that follows the stick.
			if (i == 1 && detail > 0) {
				Vector3f hinge = new Vector3f(side * (a[0] * 0.75F + c[0] * 0.25F), a[1] * 0.75F + c[1] * 0.25F, -2.0F);
				b.push().translate(hinge.x, hinge.y, hinge.z).rotateZ((float) Math.toDegrees(Math.atan2(c[1] - a[1], side * (c[0] - a[0]))) + (side < 0 ? 180.0F : 0.0F)).rotateX(side * lean * 26.0F);
				b.colour(p[2]).fit(ShipsTiles.PLATE_PAINT).box(side > 0 ? 0.0 : -1.35, -0.045, -0.55, side > 0 ? 1.35 : 0.0, 0.045, 0.02).white();
				b.pop();
			}
		}

		if (detail > 1) {
			// Struts, as on everything that was first built of wood.
			b.fit(ShipsTiles.PLATE).colour(0xB8B0A0).pipe(0.05F, 5, side * 0.86F, -0.10F, 0.5F, side * 2.5F, 0.98F, 0.35F).pipe(0.05F, 5, side * 0.86F, -0.10F, -1.3F, side * 2.5F, 0.98F, -1.2F).white();
		}

		// The engine in the bend: a drum with a brass lip.
		float x = side * 3.35F;
		float y = 1.12F;
		int sides = detail > 1 ? 14 : detail > 0 ? 9 : 6;
		b.colour(p[0]).fit(ShipsTiles.PLATE_PAINT).can(new Vector3f(x, y, -1.5F), new Vector3f(0.0F, 0.0F, 2.7F), 0.62F, 0.66F, sides, 4.0F, false, false);
		b.white().fit(ShipsTiles.BRASS).can(new Vector3f(x, y, 1.15F), new Vector3f(0.0F, 0.0F, 0.18F), 0.70F, 0.66F, sides, 3.0F, true, false);
		b.fit(ShipsTiles.INTAKE).can(new Vector3f(x, y, 1.02F), new Vector3f(0.0F, 0.0F, 0.22F), 0.58F, 0.58F, sides, 1.0F, false, true);
		b.fit(ShipsTiles.FIGHTER_DARK).can(new Vector3f(x, y, -2.9F), new Vector3f(0.0F, 0.0F, 1.45F), 0.40F, 0.60F, sides, 3.0F, false, false);
		b.colour(p[1]).fit(ShipsTiles.PLATE_PAINT).can(new Vector3f(x, y, -0.35F), new Vector3f(0.0F, 0.0F, 0.42F), 0.655F, 0.665F, sides, 4.0F, false, false).white();
		float flicker = 0.92F + 0.08F * (float) Math.sin(seconds * 39.0 + side * 2.0);
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(Speeder.shade(0xC8FFEC, 0.10F + 0.90F * power * flicker));
		Loft.disc(b, x, y, -2.88F, 0.38F, false);

		if (power > 0.05F) {
			b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.STREAK).colour(Speeder.shade(0x54E0C0, 0.95F * power * flicker));
			float l = 0.8F + 2.8F * power;
			b.quad(new Vector3f(x - 0.40F, y, -2.86F), new Vector3f(x + 0.40F, y, -2.86F), new Vector3f(x + 0.32F, y, -2.86F - l), new Vector3f(x - 0.32F, y, -2.86F - l), 0, 0, 1, 1, new Vector3f(0.0F, 1.0F, 0.0F));
			b.quad(new Vector3f(x, y + 0.40F, -2.86F), new Vector3f(x, y - 0.40F, -2.86F), new Vector3f(x, y - 0.32F, -2.86F - l), new Vector3f(x, y + 0.32F, -2.86F - l), 0, 0, 1, 1, new Vector3f(1.0F, 0.0F, 0.0F));
			b.twoSided(false);
		}

		b.layer(Layer.SOLID).worldLight().white();
		// The gun under it: once it shot lines over to ships in need.
		b.fit(ShipsTiles.FIGHTER_DARK).box(x - 0.16, GUN_Y - 0.14, -0.6, x + 0.16, GUN_Y + 0.16, 0.9);
		b.fit(ShipsTiles.PLATE).pipe(0.10F, detail > 1 ? 7 : 4, x, GUN_Y, 0.8F, x, GUN_Y, 2.5F).pipe(0.065F, detail > 1 ? 6 : 3, x, GUN_Y, 2.4F, x, GUN_Y, GUN_Z);
		b.fit(ShipsTiles.BRASS).can(new Vector3f(x, GUN_Y, 2.42F), new Vector3f(0.0F, 0.0F, 0.16F), 0.14F, 0.14F, 7, 1.0F, true, true);
	}

	/** One seam across her wing that somebody drew who had never done it before. (She was ready a day earlier for it.) */
	private static void seam(MeshBuilder b, Vector3f[] in, Vector3f[] out, Vector3f n) {
		float[] line = new float[3 * 19];

		for (int i = 0; i < 19; i++) {
			float v = i / 18.0F;
			float u = 0.42F + 0.035F * (float) Math.sin(i * 1.9) + 0.03F * (float) Math.sin(i * 0.7 + 1.0) + 0.05F * v;
			int half = v < 0.5F ? 0 : 1;
			Vector3f at = new Vector3f(in[half]).lerp(in[half + 1], v * 2.0F - half).lerp(new Vector3f(out[half]).lerp(out[half + 1], v * 2.0F - half), u);
			line[i * 3] = at.x;
			line[i * 3 + 1] = at.y;
			line[i * 3 + 2] = at.z;
			// (Drops where it went too slowly.)
			float drop = i % 4 == 1 ? 0.042F : i % 3 == 0 ? 0.034F : 0.0F;

			if (drop > 0.0F) {
				b.fit(ShipsTiles.PLATE_PAINT).colour(0xF4F0E8).box(at.x - drop, at.y - drop, at.z - drop, at.x + drop, at.y + drop, at.z + drop);
			}
		}

		float[] burnt = line.clone();

		for (int i = 0; i < 19; i++) {
			burnt[i * 3] -= n.x * 0.06F;
			burnt[i * 3 + 1] -= n.y * 0.06F;
		}

		b.fit(ShipsTiles.PLATE_PAINT).colour(0x5C4A40).pipe(0.075F, 6, burnt).colour(0xE8E2D6).pipe(0.03F, 5, line).white();
	}

	private static Vector3f point(int side, float[] s, int end, Vector3f n, float thin) {
		return new Vector3f(side * s[0], s[1], s[end]).add(new Vector3f(n).mul(s[4] * thin));
	}

	private static Vector3f middle(int side, float[] s, Vector3f n) {
		return new Vector3f(side * s[0], s[1], s[2] * 0.68F + s[3] * 0.32F).add(new Vector3f(n).mul(s[4]));
	}

	/** The high fin with the rudder, and what makes a rescue boat one: the lamp on top of it. */
	private static void fin(MeshBuilder b, int[] p, int detail, float seconds, float lean, boolean lamp) {
		for (int side = -1; side <= 1; side += 2) {
			b.colour(p[0]).fit(ShipsTiles.PLATE_PAINT).quad(new Vector3f(side * 0.05F, 2.75F, -4.35F), new Vector3f(side * 0.05F, 2.75F, -3.75F), new Vector3f(side * 0.13F, 0.52F, -2.55F), new Vector3f(side * 0.13F, 0.52F, -4.25F), 0, 0, 1, 1,
					new Vector3f(side, 0.0F, 0.0F));
			b.colour(p[1]).fit(ShipsTiles.PLATE_PAINT).quad(new Vector3f(side * 0.075F, 2.22F, -4.33F), new Vector3f(side * 0.075F, 2.22F, -3.48F), new Vector3f(side * 0.105F, 1.62F, -3.16F), new Vector3f(side * 0.105F, 1.62F, -4.30F), 0, 0, 1, 0.5F,
					new Vector3f(side, 0.0F, 0.0F));
		}

		b.fit(ShipsTiles.PLATE).colour(0xCFC8B8).quad(new Vector3f(-0.05F, 2.75F, -3.75F), new Vector3f(0.05F, 2.75F, -3.75F), new Vector3f(0.13F, 0.52F, -2.55F), new Vector3f(-0.13F, 0.52F, -2.55F), 0, 0, 0.2F, 1, new Vector3f(0.0F, 0.4F, 1.0F));
		b.push().translate(0.0, 0.0, -4.3).rotateY(lean * -24.0F);
		b.colour(p[2]).fit(ShipsTiles.PLANK_PAINT).box(-0.05, 0.62, -0.62, 0.05, 2.62, 0.02).white();
		b.pop();
		// Small level fins low at the stern.
		b.colour(p[0]).fit(ShipsTiles.PLATE_PAINT).prism(new float[] {-2.1F, -4.75F, -2.1F, -4.15F, -0.5F, -3.2F, 0.5F, -3.2F, 2.1F, -4.15F, 2.1F, -4.75F}, 0.30F, 0.38F, true, true).white();
		// The lamp: a cage of brass.
		b.fit(ShipsTiles.BRASS).box(-0.17, 2.75, -4.22, 0.17, 2.81, -3.88).box(-0.17, 3.14, -4.22, 0.17, 3.20, -3.88).box(-0.05, 3.20, -4.10, 0.05, 3.28, -4.00);

		if (detail > 0) {
			for (int i = 0; i < 4; i++) {
				float x = i % 2 == 0 ? -0.15F : 0.15F;
				float z = i < 2 ? -4.20F : -3.90F;
				b.pipe(0.018F, 4, x, 2.80F, z, x, 3.15F, z);
			}
		}

		if (lamp) {
			float breath = 0.88F + 0.12F * (float) Math.sin(seconds * 2.1);
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(Speeder.shade(0xFFD28A, breath)).box(-0.10, 2.82, -4.15, 0.10, 3.12, -3.95);
			Loft.halo(b, 0.0F, 2.97F, -4.05F, 1.25F, Speeder.shade(0xE09A48, 0.62F * breath));
		}
	}

	/** Where her cloth hangs over: half its outline as seen from above, from the bow to the stern (x, z). */
	private static final float[][] RIM = {{0.0F, 6.0F}, {0.75F, 5.75F}, {3.7F, 3.95F}, {7.35F, -0.75F}, {7.35F, -2.5F}, {3.6F, -3.35F}, {2.45F, -5.1F}, {0.0F, -5.25F}};
	private static final int ROUND = 72;
	private static final int IN = 9;
	private static final int DOWN = 5;
	/** The map of how high the cloth lies: from x -10 and z -16, a value every quarter of a block. */
	private static final float CELL = 0.25F;
	private static final int WIDE = 81;
	private static final int LONG = 101;
	private static final float SLOPE = 0.42F;
	private static float @Nullable [] tent;
	/** x and z of the outline, all the way round. */
	private static final float[][] EDGE = edge();

	private static float[][] edge() {
		List<float[]> all = new ArrayList<>(List.of(RIM));

		for (int i = RIM.length - 2; i > 0; i--) {
			all.add(new float[] {-RIM[i][0], RIM[i][1]});
		}

		float[] far = new float[all.size() + 1];

		for (int i = 0; i < all.size(); i++) {
			float[] p = all.get(i);
			float[] q = all.get((i + 1) % all.size());
			far[i + 1] = far[i] + (float) Math.hypot(q[0] - p[0], q[1] - p[1]);
		}

		float[][] edge = new float[ROUND][];

		for (int i = 0, k = 0; i < ROUND; i++) {
			float at = far[all.size()] * i / ROUND;

			while (far[k + 1] < at) {
				k++;
			}

			float t = (at - far[k]) / (far[k + 1] - far[k]);
			float[] p = all.get(k);
			float[] q = all.get((k + 1) % all.size());
			edge[i] = new float[] {p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t};
		}

		return edge;
	}

	/** How high a cloth lies that is stretched over everything she has (her middle is zero). */
	private static float[] tent() {
		if (tent != null) {
			return tent;
		}

		float[] high = new float[WIDE * LONG];
		Arrays.fill(high, -PETREL_HIGH);
		petrel(new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
			if (layer != Layer.SOLID) {
				return;
			}

			for (int i = 0; i <= 12; i++) {
				for (int k = 0; k <= 12; k++) {
					float u = i / 12.0F;
					float v = k / 12.0F;
					float[] at = new float[3];

					for (int n = 0; n < 3; n++) {
						at[n] = (p[n] * (1.0F - u) + p[5 + n] * u) * (1.0F - v) + (p[15 + n] * (1.0F - u) + p[10 + n] * u) * v;
					}

					int x = Math.round((at[0] + 10.0F) / CELL);
					int z = Math.round((at[2] + 16.0F) / CELL);

					// (A little wider than it is: the cloth is stiff.)
					for (int c = 0; c < 25; c++) {
						int bx = x + c % 5 - 2;
						int bz = z + c / 5 - 2;

						if (bx >= 0 && bx < WIDE && bz >= 0 && bz < LONG) {
							high[bz * WIDE + bx] = Math.max(high[bz * WIDE + bx], at[1]);
						}
					}
				}
			}
		}), 0, 1.0F, 0.0F, 1, 0.0F, 0.0F, true);

		// From every height a slope down to all sides: once from this corner, once from the other.
		for (int way = 1; way >= -1; way -= 2) {
			for (int n = 0; n < high.length; n++) {
				int c = way > 0 ? n : high.length - 1 - n;
				int x = c % WIDE;
				int z = c / WIDE;

				for (int[] by : new int[][] {{-1, 0}, {0, -1}, {-1, -1}, {1, -1}, {-2, -1}, {2, -1}, {-1, -2}, {1, -2}}) {
					int bx = x + by[0] * way;
					int bz = z + by[1] * way;

					if (bx >= 0 && bx < WIDE && bz >= 0 && bz < LONG) {
						high[c] = Math.max(high[c], high[bz * WIDE + bx] - SLOPE * CELL * (float) Math.hypot(by[0], by[1]));
					}
				}
			}
		}

		tent = high;
		return high;
	}

	private static float tent(float x, float z) {
		float[] high = tent();
		float fx = Mth.clamp((x + 10.0F) / CELL, 0.0F, WIDE - 1.001F);
		float fz = Mth.clamp((z + 16.0F) / CELL, 0.0F, LONG - 1.001F);
		int ix = (int) fx;
		int iz = (int) fz;
		float u = fx - ix;
		float v = fz - iz;
		int at = iz * WIDE + ix;
		return Math.max(-PETREL_HIGH, (high[at] * (1.0F - u) + high[at + 1] * u) * (1.0F - v) + (high[at + WIDE] * (1.0F - u) + high[at + WIDE + 1] * u) * v);
	}

	/**
	 * An old sail over her, cut so that it hangs down to the hip all round; on the side where somebody works under her
	 * it is thrown back over the wing. pulled 0..1: it is drawn off over her stern.
	 */
	public static void drape(MeshBuilder b, float pulled, float seconds) {
		if (pulled >= 1.0F) {
			return;
		}

		Vector3f[][] at = new Vector3f[ROUND][IN + DOWN + 1];
		float way = pulled * pulled * 15.0F;
		float ground = -PETREL_HIGH + 0.03F;

		for (int i = 0; i < ROUND; i++) {
			float ex = EDGE[i][0];
			float ez = EDGE[i][1];
			float spine = Mth.clamp(ez * 0.8F, -4.05F, 4.4F);
			float out = (float) Math.hypot(ex, ez - spine);
			float nx = ex / out;
			float nz = (ez - spine) / out;
			// (To the right of her bow, left as one looks at it: there it is thrown back.)
			float open = Mth.clamp(1.6F - 0.42F * (float) Math.hypot(ex + 3.4F, ez - 3.6F), 0.0F, 1.0F);
			float rim = tent(ex, ez) + 0.12F;
			float hem = Mth.lerp(open, -PETREL_HIGH + 1.12F + 0.10F * (float) Math.sin(i * 0.9) + 0.06F * (float) Math.sin(i * 2.3), rim - 0.22F);

			for (int k = 0; k <= IN + DOWN; k++) {
				float x;
				float y;
				float z;

				if (k <= IN) {
					float t = k / (float) IN;
					x = ex * t;
					z = spine + (ez - spine) * t;
					y = 0.12F + 0.03F * (float) (Math.sin(x * 2.9F + z) + Math.sin(z * 2.3F - x)) * t;
				} else {
					// What hangs down, in folds.
					float t = (k - IN) / (float) DOWN;
					float fold = (0.05F + 0.16F * t) * (float) (Math.sin(i * 1.5707963) * 0.7 + Math.sin(i * 0.73) * 0.4) * (1.0F - 0.6F * open);
					float bulge = 0.10F + 0.14F * (float) Math.sqrt(t) + fold;
					x = ex + nx * bulge;
					z = ez + nz * bulge;
					y = (hem - rim) * t;
				}

				float over = k <= IN ? tent(x, z) : rim;

				if (pulled > 0.0F) {
					float gone = Mth.clamp(pulled * 2.4F, 0.0F, 1.0F);
					x *= 1.0F - 0.45F * pulled;
					z = Math.max(-9.5F - (k % 3) * 0.35F, z - way);
					over = Mth.lerp(gone, over, tent(x, z));
					y = Mth.lerp(gone * 0.7F, y, 0.12F) + 0.10F * gone * (float) Math.sin(seconds * 9.0F + k + i);

					if (z < -5.5F) {
						// (Behind her it falls to the ground, in a heap.)
						float fall = Mth.clamp((-5.5F - z) / 2.2F, 0.0F, 1.0F);
						over = Mth.lerp(fall, over, ground + Math.abs((float) Math.sin(i * 1.7F + k * 2.1F)) * 0.8F * pulled);
						y *= 1.0F - fall;
					}
				}

				at[i][k] = new Vector3f(x, Math.max(ground, over + y), z);
			}
		}

		b.layer(Layer.SOLID).worldLight().twoSided(true).fit(ShipsTiles.CANVAS);

		for (int i = 0; i < ROUND; i++) {
			Vector3f[] one = at[i];
			Vector3f[] two = at[(i + 1) % ROUND];

			for (int k = 0; k < IN + DOWN; k++) {
				Vector3f p = one[k];
				Vector3f q = two[k];
				Vector3f r = two[k + 1];
				Vector3f t = one[k + 1];
				Vector3f n = new Vector3f(r).sub(p).cross(new Vector3f(q).sub(t));

				if (n.lengthSquared() < 1.0E-8F) {
					continue;
				}

				n.normalize();
				Vector3f away = new Vector3f((p.x + r.x) * 0.5F, k < IN ? 4.0F : 0.0F, k < IN ? 0.0F : (p.z + r.z) * 0.5F);

				if (n.dot(away) < 0.0F) {
					n.negate();
				}

				boolean patch = (i / 6 * 5 + k / 4 * 3) % 7 == 0;
				int colour = k == IN + DOWN - 1 ? 0x9A7B52 : patch ? 0xA88F6A : 0xC4B596;
				float u1 = k < IN ? 0.35F + 0.65F * k / IN : 1.0F;
				b.colour(colour).quad(p, q, r, t, 0.0F, 0.0F, u1, 1.0F, n);
			}
		}

		b.twoSided(false).white();
	}

	/** The flap in her keel open, and what somebody lying under it is at: a pump on its last two hoses. (her middle is zero) */
	public static void belly(MeshBuilder b, float seconds) {
		float swing = 0.8F * (float) Math.sin(seconds * 1.3F);
		b.layer(Layer.SOLID).worldLight();
		b.fit(ShipsTiles.INTAKE).colour(0x14171A).box(-0.30, -0.93, 1.05, 0.30, -0.86, 2.05).white();
		// The flap hangs from its hinge.
		b.push().translate(0.0, -0.92, 1.02).rotateX(82.0F + swing * 0.4F);
		b.fit(ShipsTiles.PLATE_PAINT).colour(PAINTS[0][2]).box(-0.31, -0.02, 0.0, 0.31, 0.02, 0.56).fit(ShipsTiles.PLATE).colour(0xB8B4AC).box(-0.25, 0.02, 0.06, 0.25, 0.035, 0.50).white();
		b.pop();
		b.push().translate(0.02, -0.92, 1.72).rotateZ(swing);
		b.fit(ShipsTiles.FIGHTER_DARK).white().pipe(0.028F, 5, -0.10F, 0.02F, -0.05F, -0.15F, -0.18F, -0.02F, -0.09F, -0.32F, 0.0F).colour(0xB25A34).pipe(0.024F, 5, 0.12F, 0.02F, 0.10F, 0.17F, -0.16F, 0.05F, 0.10F, -0.32F, 0.02F);
		b.fit(ShipsTiles.PLATE).colour(0xC8C2B4).box(-0.17, -0.50, -0.11, 0.17, -0.31, 0.11);
		b.fit(ShipsTiles.BRASS).white().can(new Vector3f(-0.10F, -0.44F, 0.0F), new Vector3f(0.0F, -0.12F, 0.0F), 0.055F, 0.045F, 7, 1.0F, true, true).can(new Vector3f(0.17F, -0.41F, 0.0F), new Vector3f(0.07F, 0.0F, 0.0F), 0.05F, 0.05F, 7, 1.0F, true, true);
		b.pop();
		// A lamp clipped to the edge.
		b.fit(ShipsTiles.PLATE).colour(0x4A5058).box(0.30, -1.02, 1.90, 0.36, -0.88, 1.98).white();
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(0xFFE2A8).box(0.27, -1.12, 1.87, 0.39, -1.02, 2.01);
		Loft.halo(b, 0.33F, -1.08F, 1.94F, 0.85F, 0xA87A3E);
		b.layer(Layer.SOLID).worldLight().white();
	}

	static void previewDrape(MeshBuilder b) {
		b.translate(0.0, PETREL_HIGH, 0.0);
		petrel(b, 0, 1.0F, 0.0F, 2, 1.0F, 0.0F, false);
		drape(b, 0.0F, 1.0F);
		b.translate(20.0, 0.0, 0.0);
		petrel(b, 0, 1.0F, 0.0F, 2, 1.0F, 0.0F, false);
		drape(b, 0.55F, 1.0F);
	}

	/**
	 * The wheelhouse as seen by the one who stands at the wheel. dials: shield, hull, heat (0..1), or null: no power;
	 * turn: the wheel, in degrees; hang: how the whistle's string hangs, in degrees.
	 */
	public static void wheelhouse(MeshBuilder b, float @Nullable [] dials, boolean low, boolean hot, float turn, float hang, float seconds) {
		b.layer(Layer.SOLID).worldLight();
		// The posts of the front window, the beam over it, the sill.
		b.fit(ShipsTiles.PLATE_PAINT).colour(0xE9E1CE);

		for (int side = -1; side <= 1; side += 2) {
			b.pipe(0.045F, 6, side * 0.74F, 0.50F, 1.72F, side * 0.54F, 1.76F, 1.22F).pipe(0.05F, 6, side * 0.80F, 0.50F, -0.1F, side * 0.66F, 1.80F, -0.1F);
		}

		b.pipe(0.028F, 5, 0.0F, 0.74F, 1.70F, 0.0F, 1.76F, 1.28F);
		b.colour(0xD9622B).box(-0.72, 1.74, 0.92, 0.72, 1.83, 1.34);
		b.fit(ShipsTiles.PLANK).colour(0xB08A62).box(-0.74, 0.44, 1.28, 0.74, 0.74, 1.76);
		b.fit(ShipsTiles.PLANK).colour(0x8E6C4C).box(-0.74, 0.40, 1.20, 0.74, 0.47, 1.30);
		// Three dials with a needle each: shield, hull, heat; they shine a little.
		boolean dead = dials == null;
		int[] colour = {0x8CD0F0, low ? 0xFF5A40 : 0xA8E08C, hot ? 0xFF4A38 : 0xF0B860};

		for (int i = 0; i < 3; i++) {
			// (x to the left.)
			float x = 0.46F - i * 0.46F + (i == 1 ? 0.0F : 0.0F);
			float y = i == 1 ? 0.845F : 0.80F;
			b.layer(Layer.SOLID).worldLight().fit(ShipsTiles.BRASS).white().can(new Vector3f(x, y, 1.34F), new Vector3f(0.0F, -0.02F, -0.06F), 0.115F, 0.115F, 12, 1.0F, true, true);
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(Speeder.shade(dead ? 0x000000 : 0xF2E6C8, dead ? 0.0F : 0.62F)).can(new Vector3f(x, y - 0.02F, 1.278F), new Vector3f(0.0F, -0.002F, -0.006F), 0.094F, 0.094F, 12, 1.0F, false, true);

			if (dials != null) {
				double a = Math.toRadians(-120.0 + 240.0 * Mth.clamp(dials[i], 0.0F, 1.0F));
				float nx = -(float) Math.sin(a) * 0.08F;
				float ny = (float) Math.cos(a) * 0.08F;
				b.colour(0x40201A).pipe(0.008F, 4, x, y - 0.022F, 1.266F, x + nx, y - 0.022F + ny, 1.264F);
				b.colour(colour[i]).box(x - 0.03, y - 0.165, 1.262, x + 0.03, y - 0.135, 1.274);
			}
		}

		// The wheel follows one's hands.
		b.layer(Layer.SOLID).worldLight().push().translate(0.0, 0.60, 1.08).rotateX(-24.0F).rotateZ(turn);
		int parts = 14;
		b.fit(ShipsTiles.PLANK).colour(0x9C6E46);

		for (int i = 0; i < parts; i++) {
			double a = Math.PI * 2.0 * i / parts;
			double c = Math.PI * 2.0 * (i + 1) / parts;
			b.pipe(0.018F, 5, (float) Math.cos(a) * 0.20F, (float) Math.sin(a) * 0.20F, 0.0F, (float) Math.cos(c) * 0.20F, (float) Math.sin(c) * 0.20F, 0.0F);
		}

		for (int i = 0; i < 6; i++) {
			double a = Math.PI * i / 3.0;
			b.pipe(0.013F, 4, 0.0F, 0.0F, 0.0F, (float) Math.cos(a) * 0.265F, (float) Math.sin(a) * 0.265F, 0.0F);
		}

		b.fit(ShipsTiles.BRASS).white().can(new Vector3f(0.0F, 0.0F, -0.03F), new Vector3f(0.0F, 0.0F, 0.06F), 0.045F, 0.045F, 9, 1.0F, true, true);
		b.pop();
		// A whistle on a string: it hangs the way the ship leans.
		float swing = (float) Math.toRadians(hang + 3.0F * Mth.sin(seconds * 2.7F));
		float wx = 0.33F + (float) Math.sin(swing) * 0.26F;
		float wy = 1.74F - (float) Math.cos(swing) * 0.26F;
		b.fit(ShipsTiles.ROPE).colour(0xC8B48C).pipe(0.006F, 3, 0.33F, 1.74F, 1.16F, wx, wy, 1.16F);
		b.fit(ShipsTiles.BRASS).white().can(new Vector3f(wx, wy, 1.16F), new Vector3f((float) Math.sin(swing) * 0.10F, -(float) Math.cos(swing) * 0.10F, 0.0F), 0.018F, 0.022F, 7, 1.0F, true, true);
	}
	/** The spots of the petrel's wing tips, for the threads of vapour behind her. */
	public static Vector3f tip(int side) {
		return new Vector3f(side * 7.0F, 0.12F, -2.2F);
	}

	// --- The others --------------------------------------------------------------------------------------------

	private static float[] oval(float z, float y, float rx, float ry) {
		return Loft.half(z, 0.0F, y + ry, rx * 0.70F, y + ry * 0.72F, rx, y, rx * 0.70F, y - ry * 0.72F, 0.0F, y - ry);
	}

	/** A sprat: small, one eye, never alone. Its tail beats as it flies. */
	public static void sprat(MeshBuilder b, float power, int detail, float seconds) {
		b.push();
		b.layer(Layer.SOLID).worldLight().colour(STEEL);

		if (detail == 0) {
			b.fit(ShipsTiles.FIGHTER_DARK).box(-0.5, -0.8, -1.6, 0.5, 0.8, 2.2);
		} else {
			float[][] body = {oval(-2.0F, 0.0F, 0.20F, 0.42F), oval(-0.9F, 0.0F, 0.52F, 0.86F), oval(0.7F, 0.0F, 0.66F, 1.0F), oval(2.0F, -0.04F, 0.50F, 0.70F), oval(2.55F, -0.06F, 0.36F, 0.46F)};
			Loft.skin(b, 1.0F, new int[] {ShipsTiles.FIGHTER, ShipsTiles.FIGHTER_DARK}, 3, body);
			Loft.cap(b, ShipsTiles.FIGHTER_DARK, body[4], true);
			Loft.cap(b, ShipsTiles.FIGHTER_DARK, body[0], false);
			// Gills.
			b.colour(DARK).fit(ShipsTiles.FIGHTER_DARK);

			for (int side = -1; side <= 1; side += 2) {
				for (int i = 0; i < 3; i++) {
					b.box(side > 0 ? 0.52 : -0.68, -0.5, 0.85 - i * 0.34, side > 0 ? 0.68 : -0.52, 0.45, 0.97 - i * 0.34);
				}
			}
		}

		float beat = (float) Math.sin(seconds * 13.0) * 17.0F;
		b.push().translate(0.0, 0.0, -1.8).rotateY(beat);
		b.colour(STEEL).fit(ShipsTiles.FIGHTER);

		for (int side = -1; side <= 1; side += 2) {
			Vector3f n = new Vector3f(side, 0.0F, 0.0F);
			float x = side * 0.045F;

			for (int up = -1; up <= 1; up += 2) {
				b.polyFacing(List.of(new Vector3f(x, 0.0F, 0.1F), new Vector3f(x, up * 0.35F, 0.0F), new Vector3f(x, up * 1.75F, -1.55F), new Vector3f(x, up * 0.35F, -0.95F), new Vector3f(x, 0.0F, -0.72F)), n);
			}
		}

		b.colour(0xA83A2E).fit(ShipsTiles.PLATE_PAINT).box(-0.055, 1.30, -1.50, 0.055, 1.62, -1.18).box(-0.055, -1.62, -1.50, 0.055, -1.30, -1.18);
		b.pop();
		// Side fins, swept back, a gun under each.
		b.colour(STEEL).fit(ShipsTiles.FIGHTER);

		for (int side = -1; side <= 1; side += 2) {
			float s = side;
			b.prism(new float[] {s * 0.55F, -0.6F, s * 0.55F, 0.9F, s * 1.95F, -0.7F, s * 1.75F, -1.25F}, -0.05F, 0.05F, true, true);

			if (detail > 0) {
				b.fit(ShipsTiles.FIGHTER_DARK).pipe(0.07F, 5, s * 1.2F, -0.12F, -0.6F, s * 1.2F, -0.12F, 1.7F).fit(ShipsTiles.FIGHTER);
			}
		}

		// The eye: cold white, a red ring about it.
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(0xFF4030);
		Loft.disc(b, 0.0F, 0.02F, 2.57F, 0.36F, true);
		b.colour(COLD);
		Loft.disc(b, 0.0F, 0.02F, 2.585F, 0.24F, true);
		float flicker = 0.9F + 0.1F * (float) Math.sin(seconds * 43.0);
		Loft.halo(b, 0.0F, 0.0F, -2.2F, 0.8F + 0.5F * power, Speeder.shade(0xFF4A38, 0.6F * power * flicker));
		Loft.halo(b, 0.0F, 0.0F, 2.75F, 0.75F, 0x5A7088);
		b.pop();
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** An angler: a fat hull with a lower jaw, a lure on a rod before it, mines under its belly (so many are left). */
	public static void angler(MeshBuilder b, float power, int mines, int detail, float seconds) {
		b.push();
		b.layer(Layer.SOLID).worldLight().colour(0x59626B);
		float[][] body = {oval(-4.2F, 0.1F, 0.7F, 0.7F), oval(-2.6F, 0.2F, 1.7F, 1.5F), oval(-0.2F, 0.3F, 2.4F, 2.1F), oval(1.9F, 0.55F, 2.1F, 1.7F), oval(3.3F, 0.95F, 1.45F, 0.95F)};
		Loft.skin(b, 1.5F, new int[] {ShipsTiles.FIGHTER, ShipsTiles.CAPITAL, ShipsTiles.FIGHTER_DARK}, 9, body);
		Loft.cap(b, ShipsTiles.FIGHTER_DARK, body[4], true);
		Loft.cap(b, ShipsTiles.FIGHTER_DARK, body[0], false);
		// The jaw.
		b.push().translate(0.0, -0.75, 0.9).rotateX(12.0F + 3.0F * (float) Math.sin(seconds * 1.3));
		b.colour(DARK).fit(ShipsTiles.CAPITAL_TRENCH).prism(new float[] {-1.9F, 0.0F, -1.35F, 3.0F, -0.5F, 3.7F, 0.5F, 3.7F, 1.35F, 3.0F, 1.9F, 0.0F}, -0.35F, 0.05F, true, true);

		if (detail > 0) {
			b.colour(0xC8CED6).fit(ShipsTiles.FIGHTER);

			for (int i = 0; i < 7; i++) {
				float t = -1.0F + i / 3.0F;
				float x = t * 1.45F;
				float z = 3.45F - Math.abs(t) * 1.1F;
				b.can(new Vector3f(x, 0.0F, z), new Vector3f(0.0F, 0.75F + 0.2F * (i % 2), 0.12F), 0.13F, 0.02F, 4, 1.0F, false, false);
			}
		}

		b.pop();
		// Light in its throat.
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.CAPITAL_TRENCH_GLOW).colour(0xFF5A42).box(-1.1, -0.25, 3.28, 1.1, 0.55, 3.36);
		b.layer(Layer.SOLID).worldLight().colour(0x59626B);
		// The rod, and what hangs on it.
		float bob = 0.18F * (float) Math.sin(seconds * 2.3);
		b.fit(ShipsTiles.PLATE).pipe(0.09F, 5, 0.0F, 1.9F, 1.6F, 0.0F, 3.6F, 2.8F, 0.0F, 3.9F + bob, 4.8F, 0.0F, 3.1F + bob, 5.9F);
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(COLD).sphere(new Vector3f(0.0F, 2.9F + bob, 5.95F), 0.30F, 8, 6);
		Loft.halo(b, 0.0F, 2.9F + bob, 5.95F, 2.3F, 0x7C98B8);
		b.colour(0x59626B);

		for (int side = -1; side <= 1; side += 2) {
			// Small eyes, stubby fins, an engine on each.
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(0xFF4030).box(side * 1.62 - 0.12, 1.02, 2.7, side * 1.62 + 0.12, 1.26, 2.92);
			b.layer(Layer.SOLID).worldLight().colour(0x59626B).fit(ShipsTiles.FIGHTER).prism(new float[] {side * 2.0F, -1.8F, side * 2.0F, 0.6F, side * 3.8F, -1.2F, side * 3.6F, -2.6F}, 0.1F, 0.3F, true, true);
			b.fit(ShipsTiles.FIGHTER_DARK).can(new Vector3f(side * 2.7F, -0.1F, -2.9F), new Vector3f(0.0F, 0.0F, 2.2F), 0.42F, 0.50F, 8, 2.0F, false, true);
			Loft.halo(b, side * 2.7F, -0.1F, -3.0F, 1.0F, Speeder.shade(0xFF5038, 0.75F * power));
			b.colour(0x59626B);
		}

		for (int i = 0; i < Math.min(mines, 4); i++) {
			b.push().translate(i % 2 == 0 ? -0.7 : 0.7, -2.2, -1.9 + i / 2 * 1.7).scale(0.55F, 0.55F, 0.55F);
			mine(b, Math.min(detail, 1), 0.0F);
			b.pop();
		}

		b.pop();
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** One of two that carry a net between them; side: at which of its sides (-1, 1) the net begins. */
	public static void netter(MeshBuilder b, int side, float power, int detail, float seconds) {
		b.push();
		b.layer(Layer.SOLID).worldLight().colour(STEEL);
		float[][] body = {oval(-3.0F, 0.0F, 0.35F, 0.35F), oval(-1.4F, 0.0F, 0.85F, 0.62F), oval(1.2F, 0.0F, 0.80F, 0.58F), oval(2.9F, 0.0F, 0.30F, 0.26F)};
		Loft.skin(b, 1.2F, new int[] {ShipsTiles.FIGHTER}, 5, body);
		Loft.cap(b, ShipsTiles.FIGHTER_DARK, body[3], true);
		Loft.cap(b, ShipsTiles.FIGHTER_DARK, body[0], false);
		// Two sickles, one over and one under it, that hold the net's edge.
		int parts = detail > 0 ? 7 : 3;

		for (int up = -1; up <= 1; up += 2) {
			for (int i = 0; i < parts; i++) {
				Vector3f p = sickle(side, up, i / (float) parts);
				Vector3f q = sickle(side, up, (i + 1) / (float) parts);
				float r = 0.24F - 0.17F * i / parts;
				b.fit(i % 2 == 0 ? ShipsTiles.FIGHTER : ShipsTiles.FIGHTER_DARK).pipe(r, 6, p.x, p.y, p.z, q.x, q.y, q.z);
			}

			Vector3f tip = sickle(side, up, 1.0F);
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(0xFFB0A0).box(tip.x - 0.13, tip.y - 0.13, tip.z - 0.13, tip.x + 0.13, tip.y + 0.13, tip.z + 0.13);
			Loft.halo(b, tip.x, tip.y, tip.z, 1.0F, 0xA83A2C);
			b.colour(STEEL);
		}

		b.colour(0xA83A2E).fit(ShipsTiles.PLATE_PAINT).prism(new float[] {-side * 0.7F, -1.6F, -side * 0.7F, 0.7F, -side * 2.1F, -0.9F, -side * 1.9F, -2.0F}, -0.06F, 0.06F, true, true);
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(COLD).box(-0.34, 0.30, 1.75, 0.34, 0.42, 2.0);
		Loft.halo(b, 0.0F, 0.0F, -3.2F, 1.0F, Speeder.shade(0xFF5038, 0.8F * power));
		b.pop();
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** Where its sickles go: t 0..1 from the hull to the tip. */
	public static Vector3f sickle(int side, int up, float t) {
		double a = Math.toRadians(190.0 - 150.0 * t);
		return new Vector3f(side * (0.5F + 2.6F * t), up * (0.35F + 3.3F * (float) Math.sin(Math.min(1.0, t * 1.15) * Math.PI * 0.5)), (float) (-Math.cos(a) * 1.9 - 1.5));
	}

	/** A mine; near 0..1: how soon it goes off. */
	public static void mine(MeshBuilder b, int detail, float near) {
		b.layer(Layer.SOLID).worldLight().colour(0x3E464E).fit(ShipsTiles.CAPITAL_TRENCH).sphere(new Vector3f(), 1.15F, detail > 1 ? 11 : 7, detail > 1 ? 8 : 5);
		b.colour(0x8C949C).fit(ShipsTiles.FIGHTER);
		double g = Math.PI * (3.0 - Math.sqrt(5.0));
		int spikes = detail > 0 ? 12 : 6;

		for (int i = 0; i < spikes; i++) {
			double y = 1.0 - 2.0 * (i + 0.5) / spikes;
			double r = Math.sqrt(1.0 - y * y);
			Vector3f n = new Vector3f((float) (Math.cos(g * i) * r), (float) y, (float) (Math.sin(g * i) * r));
			b.can(new Vector3f(n).mul(1.05F), new Vector3f(n).mul(0.55F), 0.13F, 0.05F, 5, 1.0F, false, true);
		}

		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(near > 0.5F ? 0xFFFFFF : 0xFF3A28).can(new Vector3f(0.0F, -0.13F, 0.0F), new Vector3f(0.0F, 0.26F, 0.0F), 1.19F, 1.19F, detail > 1 ? 14 : 8, 1.0F, false, false);
		Loft.halo(b, 0.0F, 0.0F, 0.0F, 2.0F + near * 2.0F, Speeder.shade(0xE03A24, 0.45F + 0.55F * near));
	}

	/** A cleaner: a ring with claws that lives in the relay and clings to whatever does not belong there. */
	public static void cleaner(MeshBuilder b, float open, int detail, float seconds) {
		b.push();
		b.layer(Layer.SOLID).worldLight().colour(0xC8CED4).fit(ShipsTiles.STATION);
		int parts = detail > 1 ? 12 : 8;
		b.push().rotateZ(seconds * 40.0F);

		for (int i = 0; i < parts; i++) {
			double a = Math.PI * 2.0 * i / parts;
			double c = Math.PI * 2.0 * (i + 1) / parts;
			b.colour(i % 4 == 0 ? 0xA83A2E : 0xC8CED4).pipe(0.24F, 5, (float) Math.cos(a) * 1.35F, (float) Math.sin(a) * 1.35F, 0.0F, (float) Math.cos(c) * 1.35F, (float) Math.sin(c) * 1.35F, 0.0F);
		}

		b.pop();
		b.colour(0x6A727A).fit(ShipsTiles.FIGHTER_DARK).sphere(new Vector3f(0.0F, 0.0F, -0.1F), 0.62F, 9, 6);

		for (int i = 0; i < 5; i++) {
			double a = Math.PI * 2.0 * i / 5.0 + 0.3;
			float r = 0.55F + 1.25F * open;
			float cx = (float) Math.cos(a);
			float cy = (float) Math.sin(a);
			b.colour(0x8C949C).fit(ShipsTiles.PLATE).pipe(0.08F, 4, cx * 0.5F, cy * 0.5F, 0.1F, cx * r, cy * r, 1.0F, cx * r * 0.72F, cy * r * 0.72F, 2.0F);
		}

		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(COLD).sphere(new Vector3f(0.0F, 0.0F, 0.38F), 0.26F, 8, 5);
		Loft.halo(b, 0.0F, 0.0F, 0.6F, 1.1F, 0x6E88A8);
		b.pop();
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** A black ship without a lamp: a broken ring with a needle through it. glow: the one red line in it. */
	public static void blade(MeshBuilder b, float glow, int detail, float seconds) {
		b.push();
		b.layer(Layer.SOLID).worldLight().colour(0x2A2C32);
		float[][] needle = {oval(-5.0F, 0.0F, 0.18F, 0.18F), oval(-3.2F, 0.0F, 0.55F, 0.42F), oval(-0.4F, 0.0F, 0.72F, 0.52F), oval(3.6F, -0.05F, 0.40F, 0.30F), oval(8.4F, -0.12F, 0.05F, 0.05F)};
		Loft.skin(b, 1.4F, new int[] {ShipsTiles.FIGHTER_DARK, ShipsTiles.FIGHTER}, 13, needle);
		Loft.cap(b, ShipsTiles.FIGHTER_DARK, needle[0], false);
		// The ring stands across it, a piece of it missing below to the left.
		int parts = detail > 1 ? 30 : 16;

		for (int i = 0; i < parts; i++) {
			float t0 = i / (float) parts;
			float t1 = (i + 1) / (float) parts;
			double a = Math.toRadians(-20.0 + 290.0 * t0);
			double c = Math.toRadians(-20.0 + 290.0 * t1);
			float w = 0.30F + 0.75F * (float) Math.sin(Math.PI * (t0 + t1) * 0.5F);
			float r = 4.3F;
			Vector3f p = new Vector3f((float) Math.cos(a) * r, (float) Math.sin(a) * r, -1.2F);
			Vector3f q = new Vector3f((float) Math.cos(c) * r, (float) Math.sin(c) * r, -1.2F);
			Vector3f po = new Vector3f(p.x, p.y, 0.0F).normalize();
			Vector3f qo = new Vector3f(q.x, q.y, 0.0F).normalize();
			Vector3f pt = new Vector3f(p).add(new Vector3f(po).mul(0.42F));
			Vector3f qt = new Vector3f(q).add(new Vector3f(qo).mul(0.42F));
			Vector3f pf = new Vector3f(p).add(0.0F, 0.0F, w);
			Vector3f qf = new Vector3f(q).add(0.0F, 0.0F, w);
			Vector3f pb = new Vector3f(p).add(0.0F, 0.0F, -w * 1.6F);
			Vector3f qb = new Vector3f(q).add(0.0F, 0.0F, -w * 1.6F);
			Vector3f pi = new Vector3f(p).sub(new Vector3f(po).mul(0.16F));
			Vector3f qi = new Vector3f(q).sub(new Vector3f(qo).mul(0.16F));
			b.fit(i % 3 == 0 ? ShipsTiles.FIGHTER : ShipsTiles.FIGHTER_DARK);
			b.quad(pt, qt, qf, pf, 0, 0, 0.5F, 1, new Vector3f(po).add(0.0F, 0.0F, 1.0F));
			b.quad(pt, qt, qb, pb, 0, 0, 0.5F, 1, new Vector3f(po).add(0.0F, 0.0F, -0.6F));
			b.quad(pi, qi, qf, pf, 0, 0, 0.5F, 1, new Vector3f(po).negate().add(0.0F, 0.0F, 0.4F));
			b.quad(pi, qi, qb, pb, 0, 0, 0.5F, 1, new Vector3f(po).negate().add(0.0F, 0.0F, -0.4F));

			if (glow > 0.02F && i % 5 != 4) {
				b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(Speeder.shade(0xFF2A20, glow));
				Vector3f o = new Vector3f(po).mul(-0.17F);
				b.pipe(0.045F, 4, p.x + o.x, p.y + o.y, p.z + 0.1F, q.x + o.x, q.y + o.y, q.z + 0.1F);
				b.layer(Layer.SOLID).worldLight().colour(0x2A2C32);
			}
		}

		// Spokes.
		b.fit(ShipsTiles.FIGHTER_DARK);

		for (double angle : new double[] {10.0, 96.0, 182.0}) {
			double a = Math.toRadians(angle);
			b.pipe(0.14F, 5, (float) Math.cos(a) * 0.5F, (float) Math.sin(a) * 0.4F, -0.8F, (float) Math.cos(a) * 4.3F, (float) Math.sin(a) * 4.3F, -1.3F);
		}

		Loft.halo(b, 0.0F, 0.0F, -5.2F, 1.1F, Speeder.shade(0xB02418, 0.6F * glow));
		b.pop();
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** Lumps of what people left in the wreck: a chair, a cup rack, a coat, a crate, a door. */
	public static void leftover(MeshBuilder b, int kind) {
		Random r = new Random(kind * 17L);
		b.layer(Layer.SOLID).fullBright();

		switch (Math.floorMod(kind, 5)) {
			case 0 -> {
				b.colour(0x8A7A68).fit(ShipsTiles.LEATHER).box(-0.5, 0.0, -0.5, 0.5, 0.18, 0.5).box(-0.5, 0.18, -0.5, 0.5, 1.1, -0.32);
				b.colour(0x8C9098).fit(ShipsTiles.PLATE).pipe(0.05F, 4, 0.0F, 0.0F, 0.0F, 0.0F, -0.7F, 0.0F).box(-0.3, -0.78, -0.3, 0.3, -0.70, 0.3);
			}
			case 1 -> b.colour(0xB8A078).fit(ShipsTiles.CRATE).box(-0.7, -0.6, -0.7, 0.7, 0.6, 0.7);
			case 2 -> b.colour(0xA4A8AC).fit(ShipsTiles.PLATE).box(-0.75, -1.4, -0.08, 0.75, 1.4, 0.08).colour(0x5A6068).box(-0.5, 0.4, -0.10, 0.5, 1.0, 0.10);
			case 3 -> b.colour(0x6A7684).fit(ShipsTiles.CANVAS).twoSided(true).quad(new Vector3f(-0.8F, 0.9F, 0.1F), new Vector3f(0.7F, 1.0F, -0.2F), new Vector3f(0.9F, -0.9F, 0.3F), new Vector3f(-0.7F, -1.0F, -0.1F), 0, 0, 1, 1,
					new Vector3f(0.0F, 0.0F, 1.0F)).twoSided(false);
			default -> {
				b.colour(0x9A948C).fit(ShipsTiles.CAPITAL_TRENCH).box(-0.9, -0.12, -0.5, 0.9, 0.12, 0.5);
				b.colour(0xB0A8A0).fit(ShipsTiles.PLATE).pipe(0.07F, 4, -1.4F, 0.1F, 0.0F, 0.2F, 0.2F, 0.1F, 1.5F + r.nextFloat(), 0.9F, 0.2F);
			}
		}

		b.white();
	}
}
