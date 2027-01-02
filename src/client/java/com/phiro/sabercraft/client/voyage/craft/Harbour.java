package com.phiro.sabercraft.client.voyage.craft;

import org.joml.Vector3f;

import com.phiro.sabercraft.voyage.StepUp;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;

/** Phase 34: things of the harbour that move or shine: goods lift, crates, lamps, the wheels of the wind farms. */
public final class Harbour {
	private Harbour() {
	}

	static void preview(MeshBuilder b) {
		lift(b, 1.0F, 2, true, 12.0F);
		b.translate(4.0, 0.0, 0.0);
		crate(b, 0, 2);
		b.translate(1.6, 0.0, 0.3);
		crate(b, 1, 2);
		b.translate(1.8, 0.0, -0.4);
		crate(b, 2, 2);
		b.translate(-3.0, 0.0, -3.0);
		lamp(b, 0, true, 2, 1.0F);
		b.translate(1.5, 0.0, 0.0);
		lamp(b, 1, true, 2, 1.0F);
	}

	static void previewWheel(MeshBuilder b) {
		b.translate(0.0, 6.0, 0.0);
		windwheel(b, 25.0F, 0, 2);
	}

	/** The tray of the crane at the customs fort (its prop, but it moves), under so many blocks of cable. */
	public static void tray(MeshBuilder b, float over) {
		b.layer(Layer.SOLID).worldLight().white();
		com.phiro.sabercraft.client.planet.PropModels.Model model = com.phiro.sabercraft.client.planet.PropModels.of("fort_lift");

		if (model != null) {
			model.draw(b, 0);
		}

		b.layer(Layer.SOLID).worldLight().white().fit(ShipsTiles.PLATE);

		for (float y = 4.2F; y < over - 0.01F; y += 4.0F) {
			b.box(-0.045, y, -0.045, 0.045, Math.min(over, y + 4.0F), 0.045);
		}
	}

	/** A goods lift: a floor of planks 4 x 4 in an iron frame, rails on two sides, chains to a yoke. Zero: the middle of its floor. */
	public static void lift(MeshBuilder b, float seconds, int detail, boolean lamp, float over) {
		b.layer(Layer.SOLID).worldLight().white();
		b.tile(ShipsTiles.PLANK, 1.0F).box(-1.92, -0.12, -1.92, 1.92, 0.0, 1.92);
		b.fit(ShipsTiles.PLATE);

		for (int side = -1; side <= 1; side += 2) {
			b.box(side * 1.96 - 0.06, -0.24, -2.02, side * 1.96 + 0.06, 0.03, 2.02).box(-2.02, -0.24, side * 1.96 - 0.06, 2.02, 0.03, side * 1.96 + 0.06);
			b.box(side * 0.7 - 0.08, -0.34, -1.9, side * 0.7 + 0.08, -0.12, 1.9);
		}

		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				b.fit(ShipsTiles.PLATE).box(sx * 1.92 - 0.06, 0.0, sz * 1.92 - 0.06, sx * 1.92 + 0.06, 2.9, sz * 1.92 + 0.06);
				b.fit(ShipsTiles.ROPE).pipe(0.028F, 4, sx * 1.92F, 2.9F, sz * 1.92F, 0.0F, 4.4F, 0.0F);
			}

			// Rails left and right, open to the front and the back.
			b.fit(ShipsTiles.PLATE).box(sx * 1.92 - 0.035, 1.02, -1.92, sx * 1.92 + 0.035, 1.10, 1.92).box(sx * 1.92 - 0.03, 0.52, -1.92, sx * 1.92 + 0.03, 0.58, 1.92);
			b.fit(ShipsTiles.STRIPES).box(sx * 1.92 - 0.04, 0.03, -1.86, sx * 1.92 + 0.04, 0.22, 1.86);
			b.fit(ShipsTiles.PLATE).box(sx * 1.92 - 0.05, 2.84, -1.96, sx * 1.92 + 0.05, 2.94, 1.96).box(-1.96, 2.84, sx * 1.92 - 0.05, 1.96, 2.94, sx * 1.92 + 0.05);
		}

		b.fit(ShipsTiles.RUST).can(new Vector3f(0.0F, 4.3F, 0.0F), new Vector3f(0.0F, 0.35F, 0.0F), 0.16F, 0.16F, 8, 2.0F, true, true);

		// The rope, up to the wheel it runs over: piece by piece from the hook, so that it goes along with the lift.
		b.fit(ShipsTiles.ROPE);

		for (float y = 4.6F; y < over - 0.01F; y += 4.0F) {
			b.pipe(0.05F, 5, 0.0F, y, 0.0F, 0.0F, Math.min(over, y + 4.0F), 0.0F);
		}

		// The lever, a lamp under the frame.
		if (detail > 0) {
			b.fit(ShipsTiles.PLATE).box(1.55, 0.0, 1.45, 1.78, 0.95, 1.68).fit(ShipsTiles.BRASS).pipe(0.03F, 5, 1.665F, 0.95F, 1.565F, 1.665F, 1.28F, 1.45F);
			b.fit(ShipsTiles.LEATHER).box(1.62, 1.25, 1.40, 1.71, 1.36, 1.49);
		}

		if (lamp) {
			b.fit(ShipsTiles.BRASS).box(-0.10, 2.70, -1.98, 0.10, 2.84, -1.80);
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).box(-0.08, 2.48, -1.97, 0.08, 2.70, -1.81);
			Loft.halo(b, 0.0F, 2.58F, -1.89F, 0.7F, Speeder.shade(0xFFB860, 0.55F));
		}
	}

	/** Boxes: 0 a crate of boards, 1 a drum, 2 a long case under a net. */
	public static void crate(MeshBuilder b, int kind, int detail) {
		b.layer(Layer.SOLID).worldLight().white();

		if (kind == 3) {
			stand(b, detail);
			b.white();
			return;
		}

		switch (Math.floorMod(kind, 3)) {
			case 0 -> {
				b.fit(ShipsTiles.CRATE).box(-0.5, 0.0, -0.5, 0.5, 1.0, 0.5);

				if (detail > 1) {
					b.fit(ShipsTiles.ROPE).box(-0.515, 0.0, -0.05, 0.515, 1.015, 0.05);
				}
			}
			case 1 -> {
				b.fit(ShipsTiles.PONTOON).colour(0xC8A04A).can(new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(0.0F, 1.05F, 0.0F), 0.40F, 0.40F, 12, 3.0F, false, true);
				b.fit(ShipsTiles.PLATE).white().can(new Vector3f(0.0F, 0.32F, 0.0F), new Vector3f(0.0F, 0.05F, 0.0F), 0.42F, 0.42F, 12, 3.0F, true, true);
				b.can(new Vector3f(0.0F, 0.70F, 0.0F), new Vector3f(0.0F, 0.05F, 0.0F), 0.42F, 0.42F, 12, 3.0F, true, true);
			}
			default -> {
				b.fit(ShipsTiles.CARGO).colour(0x7E9A96).box(-0.55, 0.0, -1.0, 0.55, 0.85, 1.0);
				b.white().fit(ShipsTiles.NET).box(-0.57, 0.35, -1.02, 0.57, 0.90, 0.35);
			}
		}

		b.white();
	}

	/**
	 * A stout crate one can stand on: boards on a frame, iron round the corners, rope handles, a low step before it (at -z). Its
	 * measures are those of {@link com.phiro.sabercraft.voyage.StepUp}.
	 */
	private static void stand(MeshBuilder b, int detail) {
		float w = 0.8F;
		float d = 0.63F;
		float h = (float) StepUp.HIGH;
		boards(b, -w, -d, w, d, 0.0F, h, 5, 3, detail);
		b.fit(CommonTiles.IRON);

		for (int x = -1; x <= 1; x += 2) {
			for (int z = -1; z <= 1; z += 2) {
				// An angle of iron up every edge, over the top's corner and under it, with its bolts.
				float ex = x * (w + 0.012F);
				float ez = z * (d + 0.012F);
				b.box(Math.min(ex, ex - x * 0.13F), 0.0, Math.min(ez, ez - z * 0.02F), Math.max(ex, ex - x * 0.13F), h + 0.008, Math.max(ez, ez - z * 0.02F));
				b.box(Math.min(ex, ex - x * 0.02F), 0.0, Math.min(ez, ez - z * 0.13F), Math.max(ex, ex - x * 0.02F), h + 0.008, Math.max(ez, ez - z * 0.13F));

				if (detail > 1) {
					for (int i = 0; i < 3; i++) {
						double y = 0.1 + i * 0.21;
						b.box(ex - x * 0.075 - 0.016, y - 0.016, ez - 0.012 * (z < 0 ? 1 : 0), ex - x * 0.075 + 0.016, y + 0.016, ez + 0.012 * (z > 0 ? 1 : 0));
						b.box(ex - 0.012 * (x < 0 ? 1 : 0), y - 0.016, ez - z * 0.075 - 0.016, ex + 0.012 * (x > 0 ? 1 : 0), y + 0.016, ez - z * 0.075 + 0.016);
					}
				}
			}

			// A handle of rope at either end.
			b.fit(ShipsTiles.ROPE).pipe(0.022F, 5, x * (w + 0.01F), 0.43F, -0.17F, x * (w + 0.06F), 0.36F, -0.13F, x * (w + 0.075F), 0.32F, 0.0F, x * (w + 0.06F), 0.36F, 0.13F, x * (w + 0.01F), 0.43F, 0.17F);
			b.fit(CommonTiles.IRON);
		}

		// The step.
		float z = (float) (StepUp.STEP - StepUp.CRATE);
		boards(b, -0.45F, z - 0.2F, 0.45F, z + 0.19F, 0.0F, (float) StepUp.LOW, 2, 2, detail);
	}

	/** A box of boards: dark within, a frame at the edges, boards with gaps between them on top and round the sides. */
	private static void boards(MeshBuilder b, float x0, float z0, float x1, float z1, float y0, float y1, int across, int up, int detail) {
		b.fit(CommonTiles.BOARD_BROWN).colour(0xFF4A3A2C).box(x0 + 0.03, y0, z0 + 0.03, x1 - 0.03, y1 - 0.035, z1 - 0.03);
		int[] tints = {0xFFE8D8C0, 0xFFD8C4A6, 0xFFF2E4CC, 0xFFCDB898, 0xFFE0CCAE};
		float top = (z1 - z0) / across;

		for (int i = 0; i < across; i++) {
			b.colour(tints[i % 5]).box(x0, y1 - 0.04, z0 + i * top + 0.006, x1, y1, z0 + (i + 1) * top - 0.006);
		}

		float high = (y1 - 0.045F - y0) / up;

		for (int i = 0; i < up; i++) {
			double a = y0 + i * high + 0.006;
			double c = y0 + (i + 1) * high - 0.006;
			b.colour(tints[(i + 2) % 5]).box(x0 + 0.004, a, z0 + 0.004, x1 - 0.004, c, z0 + 0.032).box(x0 + 0.004, a, z1 - 0.032, x1 - 0.004, c, z1 - 0.004);
			b.colour(tints[(i + 4) % 5]).box(x0 + 0.004, a, z0 + 0.034, x0 + 0.032, c, z1 - 0.034).box(x1 - 0.032, a, z0 + 0.034, x1 - 0.004, c, z1 - 0.034);
		}

		b.white();
	}

	/** Lamps: 0 an iron post with its lamp, 1 one to carry, standing, 2 one that hangs from above (zero: its hook). */
	public static void lamp(MeshBuilder b, int kind, boolean on, int detail, float seconds) {
		b.layer(Layer.SOLID).worldLight().white();
		float y = switch (Math.floorMod(kind, 3)) {
			case 0 -> 3.05F;
			case 1 -> 0.22F;
			default -> -0.72F;
		};
		float z = 0.0F;

		if (kind % 3 == 0) {
			b.fit(ShipsTiles.PLATE).can(new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(0.0F, 0.45F, 0.0F), 0.22F, 0.13F, 8, 2.0F, false, true);
			b.pipe(0.07F, 6, 0.0F, 0.4F, 0.0F, 0.0F, 3.1F, 0.0F, 0.0F, 3.65F, 0.18F, 0.0F, 3.72F, 0.62F);
			b.fit(ShipsTiles.BRASS).box(-0.10, 1.9, -0.10, 0.10, 1.98, 0.10);
			z = 0.62F;
			b.pipe(0.02F, 4, 0.0F, 3.72F, z, 0.0F, y + 0.34F, z);
		} else if (kind % 3 == 1) {
			b.fit(ShipsTiles.BRASS).pipe(0.014F, 4, -0.14F, 0.42F, 0.0F, -0.12F, 0.62F, 0.0F, 0.12F, 0.62F, 0.0F, 0.14F, 0.42F, 0.0F);
		} else {
			b.fit(ShipsTiles.ROPE).pipe(0.018F, 4, 0.0F, 0.0F, 0.0F, 0.0F, y + 0.30F, 0.0F);
		}

		b.fit(ShipsTiles.BRASS);
		b.can(new Vector3f(0.0F, y + 0.20F, z), new Vector3f(0.0F, 0.14F, 0.0F), 0.20F, 0.05F, 8, 2.0F, true, true);
		b.can(new Vector3f(0.0F, y - 0.22F, z), new Vector3f(0.0F, 0.05F, 0.0F), 0.14F, 0.17F, 8, 2.0F, true, true);

		for (int i = 0; i < 4; i++) {
			double a = Math.PI / 4.0 + i * Math.PI / 2.0;
			float px = (float) Math.cos(a) * 0.15F;
			float pz = (float) Math.sin(a) * 0.15F;
			b.box(px - 0.012, y - 0.18, z + pz - 0.012, px + 0.012, y + 0.2, z + pz + 0.012);
		}

		if (on) {
			float f = 0.93F + 0.07F * (float) Math.sin(seconds * 11.0) * (float) Math.sin(seconds * 4.7);
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(Speeder.shade(0xFFFFFF, f)).can(new Vector3f(0.0F, y - 0.17F, z), new Vector3f(0.0F, 0.37F, 0.0F), 0.12F, 0.12F, 8, 2.0F, false, false);
			Loft.halo(b, 0.0F, y, z, 0.8F, Speeder.shade(0xFFB860, 0.6F * f));
		} else {
			b.fit(ShipsTiles.CANOPY).can(new Vector3f(0.0F, y - 0.17F, z), new Vector3f(0.0F, 0.37F, 0.0F), 0.12F, 0.12F, 8, 2.0F, false, false);
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/**
	 * The wheel of a wind farm: ten vanes of cloth and slats round a hub, a tail to turn it into the wind.
	 * Zero: the middle of the hub; it looks to +z; 4.2 blocks from the hub to a vane's end.
	 */
	public static void windwheel(MeshBuilder b, float turned, int paint, int detail) {
		int[] colours = {0xD8B070, 0xB4553C, 0x5E8C86, 0xE4E0D0};
		int colour = colours[Math.floorMod(paint, colours.length)];
		b.layer(Layer.SOLID).worldLight().white();
		// Gear house and the tail.
		b.fit(ShipsTiles.RUST).can(new Vector3f(0.0F, 0.0F, -1.3F), new Vector3f(0.0F, 0.0F, 1.1F), 0.34F, 0.40F, 10, 3.0F, true, true);
		b.fit(ShipsTiles.PLATE).pipe(0.07F, 5, 0.0F, 0.0F, -1.2F, 0.0F, 0.15F, -4.4F).can(new Vector3f(0.0F, -0.75F, -0.75F), new Vector3f(0.0F, 0.6F, 0.0F), 0.26F, 0.26F, 8, 2.0F, true, true);
		b.fit(ShipsTiles.PLANK_PAINT).colour(colour).twoSided(true);
		b.quad(new Vector3f(0.0F, 0.95F, -3.4F), new Vector3f(0.0F, 1.25F, -5.4F), new Vector3f(0.0F, -0.85F, -5.4F), new Vector3f(0.0F, -0.45F, -3.4F), 0, 0, 1, 1, new Vector3f(1.0F, 0.0F, 0.0F));
		b.white().push().rotateZ(turned);
		b.fit(ShipsTiles.BRASS).twoSided(false).can(new Vector3f(0.0F, 0.0F, -0.25F), new Vector3f(0.0F, 0.0F, 0.6F), 0.32F, 0.12F, 10, 3.0F, true, true);
		int vanes = 10;

		for (int i = 0; i < vanes; i++) {
			b.push().rotateZ(i * 360.0F / vanes);
			b.fit(ShipsTiles.PLATE).box(-0.035, 0.25, -0.035, 0.035, 4.2, 0.035);
			// A vane stands askew to the wind.
			b.push().rotateY(-28.0F);
			b.fit(ShipsTiles.SAIL).twoSided(true);

			if (i % 5 == 0) {
				b.colour(colour);
			}

			b.quad(new Vector3f(0.05F, 4.15F, 0.0F), new Vector3f(0.98F, 4.0F, 0.0F), new Vector3f(0.55F, 1.1F, 0.0F), new Vector3f(0.05F, 1.0F, 0.0F), 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, 1.0F));
			b.white().twoSided(false).pop();
			b.pop();
		}

		if (detail > 0) {
			b.fit(ShipsTiles.PLATE);

			for (int i = 0; i < vanes; i++) {
				double a0 = Math.toRadians(i * 360.0 / vanes);
				double a1 = Math.toRadians((i + 1) * 360.0 / vanes);
				b.pipe(0.03F, 3, (float) Math.sin(a0) * 2.5F, (float) Math.cos(a0) * 2.5F, 0.0F, (float) Math.sin(a1) * 2.5F, (float) Math.cos(a1) * 2.5F, 0.0F);
			}
		}

		b.fit(InteriorAtlas.WHITE).pop();
		b.white();
	}
}
