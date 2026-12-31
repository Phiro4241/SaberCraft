package com.phiro.sabercraft.client.voyage.flight;

import java.util.function.IntUnaryOperator;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.voyage.craft.Ties;

/**
 * Phase 34: what the fighters of a star destroyer stand in when they do not fly: a rack of steel, one berth over the
 * other, each with a platform to climb in from, two arms that hold the ball, rests under the wings and a lamp that says
 * whether it is taken. It is why they are there, and beside it one sees how large such a hall is.
 */
final class Racks {
	/** One berth: how wide, how high. (A fighter is 5.4 wide, 6 high and 4.9 long.) */
	static final float WIDE = 9.4F;
	static final float HIGH = 8.8F;
	private static final float DEEP = 3.5F;

	private Racks() {
	}

	/**
	 * So many berths beside and over each other; the foot of the middle at 0, open to +z. metal: a colour as it looks in
	 * that light; bright: that light is all there is (else the sun's); full: how many of 100 berths are taken.
	 */
	static void rack(MeshBuilder b, int seed, int columns, int tiers, int full, boolean bright, IntUnaryOperator metal) {
		float x0 = -columns * WIDE * 0.5F;
		float top = tiers * HIGH;

		for (int c = 0; c <= columns; c++) {
			float x = x0 + c * WIDE;

			for (int side = -1; side <= 1; side += 2) {
				metal(b, bright).colour(metal.applyAsInt(0x9A9CA2)).tile(ShipsTiles.WEDGE_FINE, 5.0F).box(x - 0.42, -0.6, side * DEEP - 0.42, x + 0.42, top + 0.8, side * DEEP + 0.42, MeshBuilder.ALL & ~MeshBuilder.DOWN);
			}

			// Ties across, one slanting: it carries something.
			b.fit(ShipsTiles.PLATE).colour(metal.applyAsInt(0x7C7E84));

			for (int t = 0; t < tiers; t++) {
				b.pipe(0.16F, 4, x, t * HIGH + 0.3F, -DEEP, x, (t + 1) * HIGH - 0.6F, DEEP);
			}

			b.box(x - 0.3, top + 0.1, -DEEP, x + 0.3, top + 0.7, DEEP);
		}

		for (int t = 0; t < tiers; t++) {
			for (int c = 0; c < columns; c++) {
				berth(b, x0 + (c + 0.5F) * WIDE, t * HIGH, hash(seed, c, t), full, bright, metal);
			}
		}

		// The rail over it that takes them out, and its trolley.
		metal(b, bright).colour(metal.applyAsInt(0x86888E)).tile(ShipsTiles.WEDGE_FINE, 6.0F).box(x0 - 0.6, top + 0.7, 1.2, -x0 + 0.6, top + 1.5, 2.2);
		float at = x0 + 2.0F + hash(seed, 9, 9) % 100 * 0.01F * (columns * WIDE - 4.0F);
		b.colour(metal.applyAsInt(0xB8923C)).tile(ShipsTiles.STRIPES, 3.0F).box(at - 1.4, top - 0.2, 0.8, at + 1.4, top + 0.9, 2.6);
		b.fit(ShipsTiles.PLATE).colour(metal.applyAsInt(0x5E6066)).pipe(0.12F, 4, at, top - 0.2F, 1.7F, at, top - 2.2F - hash(seed, 8, 8) % 20 * 0.1F, 1.7F);
	}

	private static void berth(MeshBuilder b, float x, float y, int h, int full, boolean bright, IntUnaryOperator metal) {
		boolean taken = h % 100 < full;
		// (Here and there one end of the platform has come down.)
		boolean torn = h / 100 % 9 == 0;
		b.push().translate(x, y, 0.0);

		if (torn) {
			b.translate(-WIDE * 0.5F, 0.0F, 0.0F).rotateZ(-7.0F).translate(WIDE * 0.5F, 0.0F, 0.0F);
		}

		float w = WIDE * 0.5F - 0.42F;
		metal(b, bright).colour(metal.applyAsInt(0x74767C)).tile(ShipsTiles.CAPITAL_TRENCH, 6.0F).box(-w, -0.55, -DEEP, w, 0.0, DEEP + 0.9);
		b.colour(metal.applyAsInt(0xC8C0A8)).tile(ShipsTiles.STRIPES, 2.6F).box(-w, -0.5, DEEP + 0.9, w, 0.12, DEEP + 1.05);
		// What the wings stand on, and the arms that hold the ball from behind.
		b.colour(metal.applyAsInt(0x5E6066)).tile(ShipsTiles.WEDGE_FINE, 3.0F);

		for (int side = -1; side <= 1; side += 2) {
			b.box(side * 2.65 - 0.5, 0.0, -1.7, side * 2.65 + 0.5, 0.75, 1.7);
			b.fit(ShipsTiles.PLATE).pipe(0.22F, 4, side * 1.5F, 6.6F, -DEEP, side * 1.0F, 5.2F, -1.9F, side * 0.7F, 4.4F, -1.2F).tile(ShipsTiles.WEDGE_FINE, 3.0F);
		}

		b.box(-1.8, 6.2, -DEEP - 0.2, 1.8, 7.0, -DEEP + 0.4);
		// Its lamp: green when somebody stands in it, amber when it is free; many have gone out.
		if (h / 7 % 3 > 0) {
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(taken ? 0x58D080 : 0xE09038).box(w - 0.9, 7.3, DEEP - 0.1, w - 0.1, 7.7, DEEP + 0.5);
		}

		if (taken) {
			b.layer(Layer.SOLID).worldLight().white();
			b.push().translate(0.0, 3.72, 0.0);

			if (torn) {
				b.rotateY(9.0F);
			}

			Ties.fighter(b, 0, 0.0F, y > HIGH * 1.5F ? 0 : 1, 0.0F);
			b.pop();
		}

		b.pop();
		metal(b, bright).white();
	}

	private static MeshBuilder metal(MeshBuilder b, boolean bright) {
		b.layer(Layer.SOLID);
		return bright ? b.fullBright() : b.worldLight();
	}

	private static int hash(int a, int c, int d) {
		int h = a * 73856093 ^ c * 19349663 ^ d * 83492791;
		h ^= h >>> 13;
		h *= 0x5bd1e995;
		return h >>> 9;
	}
}
