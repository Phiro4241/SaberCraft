package com.phiro.sabercraft.client.voyage.craft;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;

/**
 * Phase 34: a speeder of the harbour: the keel of a small boat between two floats, a brass engine drum
 * from a winch behind the saddle, copper exhausts, a harbour lamp at the bow. The middle of its
 * underside is the zero, its nose points to +z; one sits at about (0, 0.66, -0.05).
 */
public final class Speeder {
	/** Main and second colour of the paints. */
	private static final int[][] PAINTS = {{0x5E8C86, 0xE2B25A}, {0xB4553C, 0xE8D8B8}, {0xD8A83E, 0x3E4A52}, {0x5A78A8, 0xE4E0D0}, {0x7E9A58, 0xD8C08A}, {0x8A5A86, 0xE6C070},
			{0xD6D2C4, 0xB4553C}, {0x3C4046, 0xC8502E}, {0x46586A, 0x7CE0D0}};
	private static final float[][] KEEL = {Loft.half(-1.36F, 0.0F, 0.66F, 0.17F, 0.62F, 0.16F, 0.42F, 0.0F, 0.34F), Loft.half(-0.95F, 0.0F, 0.64F, 0.24F, 0.60F, 0.23F, 0.34F, 0.0F, 0.22F),
			Loft.half(-0.30F, 0.0F, 0.58F, 0.27F, 0.55F, 0.26F, 0.29F, 0.0F, 0.16F), Loft.half(0.45F, 0.0F, 0.60F, 0.25F, 0.57F, 0.23F, 0.31F, 0.0F, 0.18F),
			Loft.half(1.10F, 0.0F, 0.68F, 0.17F, 0.64F, 0.14F, 0.42F, 0.0F, 0.31F), Loft.half(1.62F, 0.0F, 0.80F, 0.055F, 0.77F, 0.045F, 0.62F, 0.0F, 0.56F),
			Loft.half(1.86F, 0.0F, 0.90F, 0.02F, 0.88F, 0.015F, 0.80F, 0.0F, 0.78F)};
	private static final float[][] FLOAT = {Loft.half(-1.02F, 0.0F, 0.33F, 0.05F, 0.31F, 0.05F, 0.22F, 0.0F, 0.19F), Loft.half(-0.70F, 0.0F, 0.36F, 0.115F, 0.33F, 0.11F, 0.15F, 0.0F, 0.08F),
			Loft.half(0.35F, 0.0F, 0.36F, 0.125F, 0.33F, 0.115F, 0.14F, 0.0F, 0.07F), Loft.half(0.95F, 0.0F, 0.39F, 0.085F, 0.36F, 0.08F, 0.22F, 0.0F, 0.16F),
			Loft.half(1.28F, 0.0F, 0.46F, 0.02F, 0.45F, 0.02F, 0.40F, 0.0F, 0.38F)};
	private static final int[] PLANKS = {ShipsTiles.PLANK_PAINT};
	private static final int[] TAR = {ShipsTiles.PLANK};

	/** How far the handlebar is turned while the next one is drawn, degrees (+ = right). */
	public static float steer;

	private Speeder() {
	}

	/** For the preview tool. */
	static void preview(MeshBuilder b) {
		draw(b, 0, 0.8F, true, 2, 1.0F);
	}

	/**
	 * Draws one: throttle 0..1 how hard its engine works, lamp: whether the lamp at its bow burns, detail
	 * as for actors, seconds: a clock for what flickers.
	 */
	public static void draw(MeshBuilder b, int paint, float throttle, boolean lamp, int detail, float seconds) {
		int[] colours = PAINTS[Math.floorMod(paint, PAINTS.length)];
		int main = colours[0];
		int second = colours[1];
		b.layer(Layer.SOLID).worldLight();

		if (detail == 0) {
			b.fit(ShipsTiles.PLANK_PAINT).colour(main).box(-0.24, 0.2, -1.2, 0.24, 0.62, 1.5);
			b.fit(ShipsTiles.BRASS).white().box(-0.28, 0.4, -1.55, 0.28, 0.95, -0.7);
			b.fit(ShipsTiles.PONTOON).colour(second).box(-0.72, 0.1, -0.9, -0.5, 0.36, 1.1);
			b.box(0.5, 0.1, -0.9, 0.72, 0.36, 1.1);
			b.white();
			fire(b, throttle, seconds);
			return;
		}

		// The keel: painted above, tarred planks below.
		b.colour(main);
		Loft.skin(b, 0.62F, PLANKS, 3, 0, 2, true, KEEL);
		Loft.skin(b, 0.62F, PLANKS, 3, 4, 6, true, KEEL);
		b.white();
		Loft.skin(b, 0.62F, TAR, 5, 2, 4, true, KEEL);
		Loft.cap(b, ShipsTiles.PLANK, KEEL[0], false);
		// A rubbing strake of rope along the edge.
		b.fit(ShipsTiles.ROPE);

		for (int side = -1; side <= 1; side += 2) {
			b.pipe(0.032F, 5, side * 0.20F, 0.60F, -1.3F, side * 0.27F, 0.56F, -0.3F, side * 0.25F, 0.58F, 0.45F, side * 0.17F, 0.65F, 1.10F, side * 0.05F, 0.78F, 1.66F);
		}

		// Floats, their struts, the shine of the lifters under them.
		for (int side = -1; side <= 1; side += 2) {
			float[][] shell = Loft.moved(FLOAT, 1.0F, side * 0.62F, 0.0F, 0.0F);
			b.colour(second);
			Loft.skin(b, 0.55F, new int[] {ShipsTiles.PONTOON}, 11 + side, 0, 2, true, shell);
			Loft.skin(b, 0.55F, new int[] {ShipsTiles.PONTOON}, 13 + side, 4, 6, true, shell);
			b.white();
			Loft.skin(b, 0.55F, new int[] {ShipsTiles.RUST}, 17 + side, 2, 4, true, shell);
			b.fit(ShipsTiles.PLATE);
			b.pipe(0.030F, 5, side * 0.22F, 0.46F, 0.62F, side * 0.44F, 0.52F, 0.55F, side * 0.62F, 0.34F, 0.50F);
			b.pipe(0.030F, 5, side * 0.23F, 0.44F, -0.52F, side * 0.44F, 0.50F, -0.52F, side * 0.62F, 0.34F, -0.55F);
			b.fit(ShipsTiles.COPPER);
			b.pipe(0.020F, 4, side * 0.60F, 0.35F, -0.45F, side * 0.66F, 0.44F, 0.0F, side * 0.60F, 0.35F, 0.42F);
			// Foot board.
			b.fit(ShipsTiles.GRATING).box(side > 0 ? 0.24 : -0.44, 0.30, -0.18, side > 0 ? 0.44 : -0.24, 0.33, 0.22);
			float pulse = 0.55F + 0.20F * throttle + 0.10F * (float) Math.sin(seconds * 9.0 + side);
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(shade(0x7CF0E0, pulse));
			b.box(side * 0.62 - 0.075, 0.055, -0.72, side * 0.62 + 0.075, 0.095, 0.72, MeshBuilder.DOWN | MeshBuilder.EAST | MeshBuilder.WEST);
			b.layer(Layer.SOLID).worldLight().white();
		}

		// The engine: a brass drum in its cradle, its mouth, its fire.
		b.fit(ShipsTiles.BRASS);
		Loft.drum(b, 0.0F, 0.70F, -1.56F, -0.80F, 0.27F, 0.30F, 12, false, false);
		b.fit(ShipsTiles.RUST);
		Loft.drum(b, 0.0F, 0.70F, -1.72F, -1.56F, 0.19F, 0.27F, 12, false, false);
		b.fit(ShipsTiles.PLATE);
		Loft.drum(b, 0.0F, 0.70F, -0.80F, -0.70F, 0.33F, 0.31F, 12, false, false);
		b.push().translate(0.0, 0.70, -0.70);
		b.rotateZ(seconds * (60.0F + 520.0F * throttle) % 360.0F).fit(ShipsTiles.INTAKE);
		Loft.disc(b, 0.0F, 0.0F, 0.0F, 0.305F, true);
		b.pop();
		b.fit(ShipsTiles.PLATE).box(-0.31, 0.42, -1.30, 0.31, 0.52, -1.18);
		b.box(-0.31, 0.42, -0.98, 0.31, 0.52, -0.86);

		for (int side = -1; side <= 1; side += 2) {
			b.fit(ShipsTiles.COPPER);
			b.pipe(0.042F, 6, side * 0.22F, 0.88F, -0.92F, side * 0.34F, 0.90F, -1.05F, side * 0.36F, 0.74F, -1.45F, side * 0.32F, 0.80F, -1.86F);
			b.pipe(0.034F, 6, side * 0.25F, 0.74F, -0.95F, side * 0.40F, 0.66F, -1.10F, side * 0.40F, 0.56F, -1.45F, side * 0.34F, 0.58F, -1.78F);
			// A tail fin like a boat's rudder.
			b.fit(ShipsTiles.PLATE_PAINT).colour(main);
			b.push().translate(side * 0.17, 0.92, -1.42).rotateZ(-side * 24.0F);
			b.box(-0.014, 0.0, -0.40, 0.014, 0.34, -0.06);
			b.fit(ShipsTiles.STRIPES).white().box(-0.016, 0.26, -0.41, 0.016, 0.35, -0.05);
			b.pop();
		}

		// The saddle, a rolled blanket behind it.
		b.white().fit(ShipsTiles.LEATHER);
		b.box(-0.17, 0.57, -0.52, 0.17, 0.675, 0.24);
		b.box(-0.15, 0.62, -0.66, 0.15, 0.80, -0.50);
		b.box(-0.10, 0.58, 0.24, 0.10, 0.66, 0.42);

		if (detail > 1) {
			b.fit(ShipsTiles.CANVAS).colour(second).can(new Vector3f(-0.27F, 1.06F, -1.02F), new Vector3f(0.54F, 0.0F, 0.0F), 0.085F, 0.085F, 8, 1.0F, true, true);
			b.white().fit(ShipsTiles.ROPE);
			b.box(-0.17, 0.965, -1.115, -0.13, 1.155, -0.925).box(0.13, 0.965, -1.115, 0.17, 1.155, -0.925);
		}

		// Handlebar, instruments, the little screen.
		b.fit(ShipsTiles.PLATE);
		b.pipe(0.030F, 5, 0.0F, 0.58F, 0.72F, 0.0F, 0.90F, 0.60F);
		b.push().translate(0.0, 0.0, 0.64).rotateY(-steer).translate(0.0, 0.0, -0.64);
		b.pipe(0.022F, 5, -0.36F, 1.02F, 0.44F, -0.16F, 0.96F, 0.58F, 0.16F, 0.96F, 0.58F, 0.36F, 1.02F, 0.44F);
		b.fit(ShipsTiles.LEATHER);
		b.pipe(0.030F, 5, -0.38F, 1.026F, 0.425F, -0.27F, 0.993F, 0.505F).pipe(0.030F, 5, 0.27F, 0.993F, 0.505F, 0.38F, 1.026F, 0.425F);
		b.push().translate(0.0, 0.93, 0.62).rotateX(-38.0F);
		b.fit(ShipsTiles.PLATE).box(-0.17, -0.09, 0.0, 0.17, 0.09, 0.05);
		b.fit(ShipsTiles.GAUGES).box(-0.15, -0.08, -0.012, 0.15, 0.08, 0.0, MeshBuilder.NORTH);
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.GAUGES_GLOW).box(-0.15, -0.08, -0.016, 0.15, 0.08, 0.0, MeshBuilder.NORTH);
		b.layer(Layer.SOLID).worldLight().pop();
		b.fit(ShipsTiles.BRASS).pipe(0.014F, 4, -0.20F, 0.98F, 0.70F, -0.15F, 1.24F, 0.60F, 0.15F, 1.24F, 0.60F, 0.20F, 0.98F, 0.70F);
		b.layer(Layer.GLASS).colourAlpha(0x5096B4B8).fit(com.phiro.sabercraft.client.interior.InteriorAtlas.WHITE).twoSided(true);
		b.quad(new Vector3f(-0.15F, 1.235F, 0.60F), new Vector3f(0.15F, 1.235F, 0.60F), new Vector3f(0.195F, 0.98F, 0.70F), new Vector3f(-0.195F, 0.98F, 0.70F), 0, 0, 1, 1, new Vector3f(0, 0, 1));
		b.layer(Layer.SOLID).worldLight().white().twoSided(false);

		b.pop();

		// The harbour lamp at the bow.
		b.fit(ShipsTiles.BRASS);
		b.pipe(0.018F, 4, 0.0F, 0.74F, 1.28F, 0.0F, 0.88F, 1.34F);
		b.box(-0.085, 0.86, 1.25, 0.085, 0.885, 1.43).box(-0.085, 1.045, 1.25, 0.085, 1.07, 1.43);
		b.can(new Vector3f(0.0F, 1.07F, 1.34F), new Vector3f(0.0F, 0.06F, 0.0F), 0.07F, 0.02F, 6, 1.0F, false, true);

		if (lamp) {
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).box(-0.068, 0.885, 1.268, 0.068, 1.045, 1.412, MeshBuilder.EAST | MeshBuilder.WEST | MeshBuilder.NORTH | MeshBuilder.SOUTH);
			b.layer(Layer.SOLID).worldLight();
			Loft.halo(b, 0.0F, 0.965F, 1.34F, 0.34F, shade(0xFFB860, 0.55F));
		} else {
			b.fit(ShipsTiles.CANOPY).box(-0.068, 0.885, 1.268, 0.068, 1.045, 1.412, MeshBuilder.EAST | MeshBuilder.WEST | MeshBuilder.NORTH | MeshBuilder.SOUTH);
		}

		fire(b, throttle, seconds);
	}

	/** Only a shape of light: the ghost of a ride. */
	public static void ghost(MeshBuilder b, float seconds) {
		ghost(b, 0x7CE8FF, seconds);
	}

	public static void ghost(MeshBuilder b, int light, float seconds) {
		float pulse = 0.34F + 0.06F * (float) Math.sin(seconds * 4.0);
		b.layer(Layer.LIGHT).fullBright().twoSided(true).colour(shade(light, pulse * 0.45F));
		int[] pale = {com.phiro.sabercraft.client.interior.InteriorAtlas.WHITE};
		Loft.skin(b, 4.0F, pale, 1, 0, 6, true, KEEL);
		Loft.skin(b, 4.0F, pale, 1, 0, 6, true, Loft.moved(FLOAT, 1.0F, 0.62F, 0.0F, 0.0F));
		Loft.skin(b, 4.0F, pale, 1, 0, 6, true, Loft.moved(FLOAT, 1.0F, -0.62F, 0.0F, 0.0F));
		b.fit(com.phiro.sabercraft.client.interior.InteriorAtlas.WHITE);
		Loft.drum(b, 0.0F, 0.70F, -1.56F, -0.70F, 0.27F, 0.31F, 8, true, true);
		b.box(-0.20, 0.70, -0.42, 0.20, 1.24, -0.12).box(-0.13, 1.28, -0.38, 0.13, 1.54, -0.12);
		b.colour(shade(light, pulse));
		b.pipe(0.02F, 4, 0.0F, 0.67F, -1.3F, 0.0F, 0.62F, 0.4F, 0.0F, 0.90F, 1.86F, 0.0F, 0.34F, 1.1F, 0.0F, 0.16F, -0.3F, 0.0F, 0.34F, -1.36F);
		b.twoSided(false).layer(Layer.SOLID).worldLight().white();
	}

	/** The lamp at the bow of such a light: seen from far away. */
	public static void ghostLamp(MeshBuilder b, float seconds) {
		float flicker = 0.9F + 0.1F * (float) Math.sin(seconds * 9.0) * (float) Math.sin(seconds * 5.3);
		Loft.halo(b, 0.0F, 0.965F, 1.34F, 0.55F, shade(0xFFC070, 0.9F * flicker));
		Loft.halo(b, 0.0F, 0.965F, 1.34F, 1.9F, shade(0xFFA048, 0.42F * flicker));
	}

	/** The fire of the drum and of the pipes. */
	private static void fire(MeshBuilder b, float throttle, float seconds) {
		float flicker = 0.88F + 0.12F * (float) Math.sin(seconds * 41.0) * (float) Math.sin(seconds * 23.0);
		float power = (0.30F + 0.70F * throttle) * flicker;
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(shade(0xFFC27A, 0.35F + 0.65F * power));
		Loft.disc(b, 0.0F, 0.70F, -1.70F, 0.20F, false);
		b.layer(Layer.LIGHT).fullBright().fit(com.phiro.sabercraft.client.interior.tiles.EffectsTiles.STREAK).twoSided(true).colour(shade(0xFF9A48, power));
		float length = 0.25F + 1.05F * throttle * flicker;
		// (Two crossed flames; their bright end at the nozzle.)
		b.quad(new Vector3f(-0.22F, 0.70F, -1.70F), new Vector3f(0.22F, 0.70F, -1.70F), new Vector3f(0.22F, 0.70F, -1.70F - length), new Vector3f(-0.22F, 0.70F, -1.70F - length), 0, 0, 1, 1,
				new Vector3f(0, 1, 0));
		b.quad(new Vector3f(0.0F, 0.92F, -1.70F), new Vector3f(0.0F, 0.48F, -1.70F), new Vector3f(0.0F, 0.48F, -1.70F - length), new Vector3f(0.0F, 0.92F, -1.70F - length), 0, 0, 1, 1,
				new Vector3f(1, 0, 0));
		b.twoSided(false).layer(Layer.SOLID).worldLight().white();
	}

	static int shade(int rgb, float f) {
		return com.phiro.sabercraft.client.planet.Puffs.shade(rgb, Math.clamp(f, 0.0F, 1.0F));
	}
}
