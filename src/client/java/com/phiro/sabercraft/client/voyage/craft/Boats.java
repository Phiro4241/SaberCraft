package com.phiro.sabercraft.client.voyage.craft;

import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;

/**
 * Phase 34: craft that go over the fog: the boat with its great lamp, and the harbour's skiffs. Zero is
 * the middle at the height of the fog (boat) or of the ground under it (skiff), the bow at +z.
 */
public final class Boats {
	/** Where the boat's lamp burns. */
	public static final Vec3 LAMP = new Vec3(0.0, 1.92, 2.62);
	/** Hull of the boat: rail, side, bilge, keel. */
	private static final float[][] HULL = {Loft.half(-2.95F, 0.84F, 0.98F, 0.80F, 0.42F, 0.52F, 0.02F, 0.0F, -0.12F), Loft.half(-1.90F, 1.06F, 0.94F, 1.02F, 0.36F, 0.66F, -0.14F, 0.0F, -0.32F),
			Loft.half(-0.40F, 1.16F, 0.92F, 1.12F, 0.32F, 0.72F, -0.20F, 0.0F, -0.40F), Loft.half(1.10F, 1.06F, 0.98F, 1.00F, 0.38F, 0.60F, -0.14F, 0.0F, -0.36F),
			Loft.half(2.30F, 0.70F, 1.14F, 0.62F, 0.56F, 0.32F, 0.08F, 0.0F, -0.14F), Loft.half(3.05F, 0.26F, 1.36F, 0.21F, 0.86F, 0.09F, 0.44F, 0.0F, 0.26F),
			Loft.half(3.32F, 0.05F, 1.50F, 0.04F, 1.18F, 0.02F, 0.92F, 0.0F, 0.80F)};

	private Boats() {
	}

	/** For the preview tool. */
	static void preview(MeshBuilder b) {
		fogboat(b, 0.6F, true, 2, 1.0F, 10.0F);
	}

	static void previewSkiff(MeshBuilder b) {
		skiff(b, 0, 0.4F, true, 2, 1.0F);
	}

	/** The fog boat. throttle 0..1, lamp: burns; steer: degrees of its wheel. */
	public static void fogboat(MeshBuilder b, float throttle, boolean lamp, int detail, float seconds, float steer) {
		fogboat(b, throttle, lamp, detail, seconds, steer, 0x4E7A78);
	}

	/** The same in another paint (the boats that lie at the stilt village). */
	public static void fogboat(MeshBuilder b, float throttle, boolean lamp, int detail, float seconds, float steer, int paint) {
		b.layer(Layer.SOLID).worldLight().white().twoSided(true);
		b.colour(paint);
		Loft.skin(b, 0.8F, new int[] {ShipsTiles.PLANK_PAINT}, 3, 0, 1, false, HULL);
		Loft.skin(b, 0.8F, new int[] {ShipsTiles.PLANK_PAINT}, 5, 5, 6, false, HULL);
		b.white();
		Loft.skin(b, 0.8F, new int[] {ShipsTiles.PLANK}, 7, 1, 5, false, HULL);
		b.twoSided(false);
		b.fit(ShipsTiles.PLANK);
		Loft.cap(b, ShipsTiles.PLANK, HULL[0], false);
		Loft.cap(b, ShipsTiles.PLANK, HULL[0], true);

		// Deck, thwart, locker at the stern.
		for (int i = 0; i < 6; i++) {
			float x = -0.96F + i * 0.32F;
			b.tile(ShipsTiles.PLANK, 0.9F).box(x + 0.01, 0.28, -2.9, x + 0.31, 0.335, Math.abs(x + 0.16) < 0.3 ? 2.35 : Math.abs(x + 0.16) < 0.6 ? 1.95 : 1.1, MeshBuilder.UP | MeshBuilder.EAST | MeshBuilder.WEST | MeshBuilder.SOUTH);
		}

		b.fit(ShipsTiles.PLANK).box(-1.05, 0.68, 0.55, 1.05, 0.74, 0.90).box(-0.05, 0.33, 0.66, 0.05, 0.68, 0.78);

		// Rail of rope along the edge, posts.
		b.fit(ShipsTiles.ROPE);

		for (int side = -1; side <= 1; side += 2) {
			b.pipe(0.055F, 6, side * 0.84F, 0.99F, -2.95F, side * 1.06F, 0.95F, -1.9F, side * 1.16F, 0.93F, -0.4F, side * 1.06F, 0.99F, 1.1F, side * 0.70F, 1.15F, 2.3F, side * 0.26F, 1.37F, 3.05F,
					side * 0.05F, 1.51F, 3.32F);

			if (detail > 1) {
				// Old tyres of rope as fenders, on lines.
				for (int i = 0; i < 3; i++) {
					float z = -1.7F + i * 1.35F;
					float x = side * (1.13F + (i == 1 ? 0.04F : 0.0F));
					b.push().translate(x, 0.55, z).rotateZ(90.0F);
					b.ring(0.0F, -side * 0.07F, 0.0F, 0.10F, 0.22F, 9, side < 0);
					b.pop();
					b.pipe(0.012F, 3, x + side * 0.07F, 0.74F, z, side * 1.12F, 0.95F, z);
				}
			}
		}

		// The lifters along the keel: coils that hold it on the fog.
		for (int i = 0; i < 4; i++) {
			float z = -1.9F + i * 1.1F;
			b.fit(ShipsTiles.COPPER).can(new Vector3f(-0.42F, -0.24F, z), new Vector3f(0.84F, 0.0F, 0.0F), 0.13F, 0.13F, 8, 2.0F, true, true);
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(Speeder.shade(0x7CF0E0, 0.6F + 0.2F * throttle + 0.1F * (float) Math.sin(seconds * 6.0 + i)));
			b.box(-0.30, -0.40, z - 0.08, 0.30, -0.36, z + 0.08);
			b.layer(Layer.SOLID).worldLight().white();
		}

		engine(b, throttle, seconds, detail);
		wheel(b, steer, detail);
		lamp(b, lamp, seconds, detail);

		if (detail > 1) {
			clutter(b);
		}
	}

	/** An old engine under a hood at the stern, its pipe, its screw of light. */
	private static void engine(MeshBuilder b, float throttle, float seconds, int detail) {
		b.fit(ShipsTiles.PLATE_PAINT).colour(0xB8563A).box(-0.42, 0.33, -2.86, 0.42, 0.86, -2.12);
		b.white().fit(ShipsTiles.GRATING).box(-0.34, 0.862, -2.78, 0.34, 0.868, -2.20, MeshBuilder.UP);
		b.fit(ShipsTiles.BRASS).box(-0.45, 0.80, -2.89, 0.45, 0.86, -2.09, MeshBuilder.NORTH | MeshBuilder.SOUTH | MeshBuilder.EAST | MeshBuilder.WEST);
		b.fit(ShipsTiles.COPPER).pipe(0.06F, 7, -0.28F, 0.6F, -2.2F, -0.60F, 0.75F, -2.3F, -0.66F, 1.55F, -2.42F, -0.72F, 1.75F, -2.62F);
		b.fit(ShipsTiles.RUST).can(new Vector3f(-0.74F, 1.72F, -2.60F), new Vector3f(-0.07F, 0.13F, -0.16F), 0.085F, 0.10F, 7, 1.0F, false, false);
		b.fit(ShipsTiles.BRASS);
		Loft.drum(b, 0.0F, 0.30F, -3.42F, -2.90F, 0.28F, 0.22F, 10, false, false);
		b.fit(ShipsTiles.PLATE).box(-0.03, -0.25, -3.62, 0.03, 0.75, -3.30);
		float power = 0.35F + 0.65F * throttle;
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(Speeder.shade(0x8FF4E6, power));
		b.push().translate(0.0, 0.30, -3.38).rotateZ(seconds * (90.0F + 700.0F * throttle) % 360.0F);
		Loft.disc(b, 0.0F, 0.0F, 0.0F, 0.26F, false);
		b.pop();
		Loft.halo(b, 0.0F, 0.30F, -3.5F, 0.6F + 0.3F * throttle, Speeder.shade(0x54D8C8, 0.5F * power));
	}

	/** The wheel stand before whoever steers. */
	private static void wheel(MeshBuilder b, float steer, int detail) {
		b.fit(ShipsTiles.PLANK).box(-0.24, 0.33, -0.86, 0.24, 1.12, -0.62);
		b.fit(ShipsTiles.BRASS).box(-0.27, 1.12, -0.90, 0.27, 1.16, -0.58);
		b.push().translate(0.0, 1.16, -0.74).rotateX(-28.0F);
		b.fit(ShipsTiles.PLATE).box(-0.24, 0.0, -0.02, 0.24, 0.24, 0.04);
		b.fit(ShipsTiles.GAUGES).box(-0.21, 0.02, -0.028, 0.21, 0.22, -0.02, MeshBuilder.NORTH);
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.GAUGES_GLOW).box(-0.21, 0.02, -0.034, 0.21, 0.22, -0.02, MeshBuilder.NORTH);
		b.layer(Layer.SOLID).worldLight().pop();
		b.push().translate(0.0, 0.98, -0.94).rotateX(-14.0F).rotateZ(steer * 3.0F);
		b.fit(ShipsTiles.BRASS);

		for (int i = 0; i < 8; i++) {
			double a0 = i * Math.PI / 4.0;
			double a1 = (i + 1) * Math.PI / 4.0;
			b.pipe(0.022F, 4, (float) Math.cos(a0) * 0.24F, (float) Math.sin(a0) * 0.24F, 0.0F, (float) Math.cos(a1) * 0.24F, (float) Math.sin(a1) * 0.24F, 0.0F);

			if (detail > 1 && i % 2 == 0) {
				b.fit(ShipsTiles.LEATHER).pipe(0.018F, 4, 0.0F, 0.0F, 0.0F, (float) Math.cos(a0) * 0.33F, (float) Math.sin(a0) * 0.33F, 0.0F).fit(ShipsTiles.BRASS);
			}
		}

		b.pop();
	}

	/** The great lamp on its bent post at the bow. */
	private static void lamp(MeshBuilder b, boolean lamp, float seconds, int detail) {
		b.fit(ShipsTiles.PLATE).pipe(0.05F, 6, 0.0F, 0.30F, 1.55F, 0.0F, 1.65F, 1.72F, 0.0F, 2.22F, 2.05F, 0.0F, 2.36F, 2.60F);
		b.fit(ShipsTiles.ROPE).pipe(0.014F, 3, 0.0F, 2.2F, 2.05F, 0.35F, 1.2F, 2.9F).pipe(0.014F, 3, 0.0F, 2.2F, 2.05F, -0.35F, 1.2F, 2.9F);
		float x = 0.0F;
		float y = (float) LAMP.y;
		float z = (float) LAMP.z;
		b.push().translate(0.0, 2.36, 2.60).rotateX((float) Math.sin(seconds * 1.3) * 3.0F).rotateZ((float) Math.sin(seconds * 0.9 + 1.0) * 3.0F).translate(0.0, -2.36, -2.60);
		b.fit(ShipsTiles.BRASS).pipe(0.02F, 4, x, 2.36F, z, x, 2.20F, z);
		b.can(new Vector3f(x, y + 0.20F, z), new Vector3f(0.0F, 0.10F, 0.0F), 0.24F, 0.08F, 8, 2.0F, true, true);
		b.can(new Vector3f(x, y - 0.26F, z), new Vector3f(0.0F, 0.06F, 0.0F), 0.14F, 0.19F, 8, 2.0F, true, true);

		for (int i = 0; i < 4; i++) {
			double a = Math.PI / 4.0 + i * Math.PI / 2.0;
			float px = (float) Math.cos(a) * 0.185F;
			float pz = (float) Math.sin(a) * 0.185F;
			b.box(x + px - 0.012, y - 0.2, z + pz - 0.012, x + px + 0.012, y + 0.2, z + pz + 0.012);
		}

		if (lamp) {
			float f = 0.94F + 0.06F * (float) Math.sin(seconds * 13.0) * (float) Math.sin(seconds * 7.0);
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(Speeder.shade(0xFFFFFF, f)).can(new Vector3f(x, y - 0.20F, z), new Vector3f(0.0F, 0.40F, 0.0F), 0.15F, 0.15F, 8, 2.0F, false, false);
			b.pop();
			Loft.halo(b, x, y, z, 0.95F, Speeder.shade(0xFFB860, 0.6F * f));
		} else {
			b.fit(ShipsTiles.CANOPY).can(new Vector3f(x, y - 0.20F, z), new Vector3f(0.0F, 0.40F, 0.0F), 0.15F, 0.15F, 8, 2.0F, false, false);
			b.pop();
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** What lies about on a boat that works. */
	private static void clutter(MeshBuilder b) {
		b.fit(ShipsTiles.CRATE).box(0.36, 0.335, 1.05, 0.86, 0.72, 1.50);
		b.fit(ShipsTiles.NET).box(0.33, 0.70, 1.02, 0.89, 0.79, 1.53);
		b.fit(ShipsTiles.CANVAS).colour(0xB9A27E);
		b.can(new Vector3f(-0.72F, 0.44F, -0.2F), new Vector3f(0.0F, 0.0F, 0.95F), 0.11F, 0.11F, 8, 2.0F, true, true);
		b.white().fit(ShipsTiles.ROPE);

		for (int i = 0; i < 3; i++) {
			b.ring(-0.55F, 0.35F + i * 0.03F, 1.32F, 0.10F, 0.26F - i * 0.03F, 10, true);
		}

		// A boathook in its rests, a bell.
		b.fit(ShipsTiles.PLANK).pipe(0.022F, 5, 0.92F, 0.82F, -1.9F, 0.98F, 0.80F, 0.9F);
		b.fit(ShipsTiles.BRASS).pipe(0.018F, 4, 0.98F, 0.80F, 0.9F, 0.98F, 0.80F, 1.08F, 0.98F, 0.92F, 1.12F);
		b.pipe(0.014F, 4, 0.0F, 1.62F, 1.71F, 0.18F, 1.6F, 1.72F, 0.18F, 1.55F, 1.72F);
		b.can(new Vector3f(0.18F, 1.56F, 1.72F), new Vector3f(0.0F, -0.15F, 0.0F), 0.03F, 0.09F, 8, 1.0F, true, false);
	}

	/** A harbour skiff: a flat loading boat with a mast, a sail of old canvas as a sunshade and a load. */
	public static void skiff(MeshBuilder b, int kind, float throttle, boolean lamp, int detail, float seconds) {
		int[] paints = {0x3F6E78, 0xA8523A, 0x8A8A4E, 0x5A5A7A};
		int main = paints[Math.floorMod(kind, paints.length)];
		float[][] hull = {Loft.half(-4.2F, 1.10F, 1.05F, 1.06F, 0.62F, 0.70F, 0.42F, 0.0F, 0.36F), Loft.half(-2.6F, 1.36F, 1.02F, 1.32F, 0.52F, 0.92F, 0.24F, 0.0F, 0.18F),
				Loft.half(1.6F, 1.36F, 1.05F, 1.30F, 0.55F, 0.88F, 0.26F, 0.0F, 0.20F), Loft.half(3.5F, 0.90F, 1.22F, 0.82F, 0.80F, 0.46F, 0.52F, 0.0F, 0.46F),
				Loft.half(4.5F, 0.22F, 1.46F, 0.18F, 1.20F, 0.10F, 1.02F, 0.0F, 0.96F)};
		b.layer(Layer.SOLID).worldLight().colour(main);
		Loft.skin(b, 1.0F, new int[] {ShipsTiles.PLATE_PAINT, ShipsTiles.PLANK_PAINT}, 3 + kind, 0, 1, false, hull);
		Loft.skin(b, 1.0F, new int[] {ShipsTiles.PLATE_PAINT, ShipsTiles.PLANK_PAINT}, 5 + kind, 5, 6, false, hull);
		b.white();
		Loft.skin(b, 1.0F, new int[] {ShipsTiles.RUST, ShipsTiles.PLATE}, 9 + kind, 1, 5, false, hull);
		Loft.cap(b, ShipsTiles.RUST, hull[0], false);
		// The deck, a coaming round it.
		b.tile(ShipsTiles.PLANK, 1.0F).box(-1.32, 0.96, -4.15, 1.32, 1.0, 1.7).prism(new float[] {-1.3F, 1.7F, -0.86F, 3.45F, -0.2F, 4.35F, 0.2F, 4.35F, 0.86F, 3.45F, 1.3F, 1.7F}, 0.98F, 1.02F, true, true);
		b.fit(ShipsTiles.STRIPES).box(-1.38, 1.0, -4.2, -1.28, 1.14, 1.7).box(1.28, 1.0, -4.2, 1.38, 1.14, 1.7);

		for (int side = -1; side <= 1; side += 2) {
			b.fit(ShipsTiles.PLATE);
			Loft.drum(b, side * 1.15F, 0.42F, -4.9F, -3.4F, 0.30F, 0.34F, 10, false, true);
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(Speeder.shade(0xFFC27A, 0.4F + 0.6F * throttle));
			Loft.disc(b, side * 1.15F, 0.42F, -4.86F, 0.27F, false);
			b.fit(ShipsTiles.JET_GLOW).colour(Speeder.shade(0x7CF0E0, 0.65F)).box(side * 0.8 - 0.12, 0.10, -2.6, side * 0.8 + 0.12, 0.16, 1.6, MeshBuilder.DOWN | MeshBuilder.EAST | MeshBuilder.WEST);
			b.layer(Layer.SOLID).worldLight().white();
			Loft.halo(b, side * 1.15F, 0.42F, -5.0F, 0.7F, Speeder.shade(0xFF9A48, 0.35F + 0.4F * throttle));

			if (detail > 0) {
				b.fit(ShipsTiles.PLATE);

				for (int i = 0; i < 4; i++) {
					b.box(side * 1.30 - 0.025, 1.0, -3.9 + i * 1.6, side * 1.30 + 0.025, 1.72, -3.85 + i * 1.6);
				}

				b.fit(ShipsTiles.ROPE).cable(new Vector3f(side * 1.30F, 1.7F, -3.88F), new Vector3f(side * 1.30F, 1.7F, -2.28F), 0.1F, 0.02F);
				b.cable(new Vector3f(side * 1.30F, 1.7F, -2.28F), new Vector3f(side * 1.30F, 1.7F, -0.68F), 0.1F, 0.02F);
				b.cable(new Vector3f(side * 1.30F, 1.7F, -0.68F), new Vector3f(side * 1.30F, 1.7F, 0.92F), 0.1F, 0.02F);
			}
		}

		// The wheelhouse: a hut of planks with a lamp.
		b.fit(ShipsTiles.PLANK_PAINT).colour(main).box(-0.8, 1.0, -3.9, 0.8, 2.0, -2.6);
		b.white().fit(ShipsTiles.CANOPY).box(-0.72, 2.0, -3.8, 0.72, 2.55, -2.7);
		b.fit(ShipsTiles.PLATE).box(-0.92, 2.55, -4.05, 0.92, 2.64, -2.4);

		for (int i = 0; i < 4; i++) {
			b.box((i & 1) * 1.5 - 0.80, 2.0, (i >> 1) * 1.2 - 3.9, (i & 1) * 1.5 - 0.70, 2.56, (i >> 1) * 1.2 - 3.8);
		}

		// Mast with a sail.
		b.fit(ShipsTiles.PLANK).pipe(0.06F, 6, 0.0F, 1.0F, 0.9F, 0.0F, 4.6F, 0.75F);
		b.pipe(0.04F, 5, -1.5F, 4.1F, 0.8F, 1.5F, 4.1F, 0.8F).pipe(0.04F, 5, -1.4F, 2.7F, 1.7F, 1.4F, 2.7F, 1.7F);
		b.fit(ShipsTiles.SAIL).twoSided(true);
		float swell = 0.16F + 0.06F * (float) Math.sin(seconds * 1.7 + kind);
		int n = detail > 0 ? 4 : 1;

		for (int i = 0; i < n; i++) {
			float t0 = i / (float) n;
			float t1 = (i + 1) / (float) n;
			float s0 = swell * (float) Math.sin(Math.PI * t0);
			float s1 = swell * (float) Math.sin(Math.PI * t1);
			b.quad(new Vector3f(-1.45F, 4.1F - 1.4F * t0, 0.8F + 0.9F * t0 + s0), new Vector3f(1.45F, 4.1F - 1.4F * t0, 0.8F + 0.9F * t0 + s0), new Vector3f(1.43F, 4.1F - 1.4F * t1, 0.8F + 0.9F * t1 + s1),
					new Vector3f(-1.43F, 4.1F - 1.4F * t1, 0.8F + 0.9F * t1 + s1), 0.0F, t0, 1.0F, t1, new Vector3f(0.0F, 0.4F, 1.0F));
		}

		b.twoSided(false);

		// The load.
		if (kind % 2 == 0) {
			b.fit(ShipsTiles.CARGO).box(-0.9, 1.0, -1.9, 0.1, 1.9, -0.9).fit(ShipsTiles.CRATE).box(0.2, 1.0, -1.8, 1.0, 1.7, -1.0).box(-0.6, 1.9, -1.8, 0.0, 2.4, -1.2);
		} else {
			b.fit(ShipsTiles.PONTOON).colour(0xC8A04A).can(new Vector3f(-0.5F, 1.0F, -1.3F), new Vector3f(0.0F, 0.95F, 0.0F), 0.36F, 0.36F, 10, 2.0F, false, true);
			b.colour(0x7A9A9A).can(new Vector3f(0.45F, 1.0F, -1.5F), new Vector3f(0.0F, 0.95F, 0.0F), 0.36F, 0.36F, 10, 2.0F, false, true).white();
			b.fit(ShipsTiles.NET).box(-0.9, 1.0, -0.6, 0.9, 1.4, 0.3);
		}

		// Lamps at the bow and on the hut, the bow closed with a grating, arms to the engines.
		b.fit(ShipsTiles.BRASS).pipe(0.025F, 4, 0.0F, 1.0F, 3.1F, 0.0F, 1.5F, 3.6F, 0.0F, 1.82F, 4.0F, 0.0F, 1.80F, 4.19F).box(-0.12, 1.74, 4.07, 0.12, 1.79, 4.31).box(-0.11, 1.46, 4.08, 0.11, 1.50, 4.30);
		b.fit(ShipsTiles.PLATE).box(-1.2, 0.36, -4.25, 1.2, 0.50, -4.0).box(-1.2, 0.40, -3.7, 1.2, 0.52, -3.5);

		if (lamp) {
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).box(-0.09, 1.5, 4.1, 0.09, 1.74, 4.28).box(-0.08, 2.64, -3.3, 0.08, 2.84, -3.14);
			Loft.halo(b, 0.0F, 1.62F, 4.2F, 0.8F, Speeder.shade(0xFFB860, 0.55F));
			Loft.halo(b, 0.0F, 2.74F, -3.22F, 0.7F, Speeder.shade(0xFFB860, 0.45F));
		}

		b.fit(EffectsTiles.DOT).fit(InteriorAtlas.WHITE).layer(Layer.SOLID).worldLight().white();
	}
}
