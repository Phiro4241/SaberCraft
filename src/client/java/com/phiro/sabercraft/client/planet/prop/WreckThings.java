package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.OldquayTiles;
import com.phiro.sabercraft.client.interior.tiles.OutpostsTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.area.flats.Leaning;
import com.phiro.sabercraft.planet.area.flats.Ship;
import com.phiro.sabercraft.planet.area.flats.Ship.Part;

/**
 * Phase 34: what stands and hangs in the great wreck, in the ship's own crooked axes: x to starboard, y up, +z to the nose. Variant = number x 4 + part, + 4096 x
 * quarter turns (1: the front to starboard, 2: to the stern, 3: to port); placed unturned.
 */
final class WreckThings {
	private static final int CREAM = 0xFFEDE4CF;
	private static final int GREEN = 0xFF5F978E;

	private WreckThings() {
	}

	static void init() {
		PropModels.add("wreck_thing", (b, v) -> {
			int tilt = Leaning.tilt(v);
			b.push();

			if (tilt < 3) {
				basis(b, Ship.part(tilt));
			} else {
				b.rotateX(((tilt - 3) / 7 - 3) * 10.0F).rotateZ(((tilt - 3) % 7 - 3) * 10.0F);
			}

			b.rotateY((float) Leaning.yaw(v)).translate(0.0, -Leaning.sunk(v), 0.0);
			PropModels.of(Leaning.thing(v)).draw(b, Leaning.variant(v));
			b.pop();
		});
		add("wreck_seats", WreckThings::seats);
		add("wreck_mugs", WreckThings::mugs);
		add("wreck_galley", WreckThings::galley);
		add("wreck_core", WreckThings::core);
		add("wreck_bridge", WreckThings::bridge);
		add("wreck_hooks", WreckThings::hooks);
		add("wreck_sheet", WreckThings::sheet);
		add("wreck_ladder", WreckThings::ladder);
		add("wreck_rail", WreckThings::rail);
		add("wreck_boat", WreckThings::boat);
		add("wreck_engine", WreckThings::engine);
		add("wreck_bench", WreckThings::bench);
		add("wreck_lamp", WreckThings::lamp);
		add("wreck_transom", WreckThings::transom);
		add("wreck_glow", WreckThings::glow);
		PropModels.add("wreck_mark", Kit.of(WreckThings::mark));
		PropModels.add("wreck_cables", Kit.of(WreckThings::cables));
	}

	private static void basis(com.phiro.sabercraft.client.interior.MeshBuilder b, Part p) {
		b.basis(p.side.toVector3f(), p.up.toVector3f(), p.along.scale(-1.0).toVector3f());
	}

	/** A shape in the axes of a part of the ship; it gets a kit with its own number. */
	private static void add(String id, java.util.function.Consumer<Kit> shape) {
		PropModels.add(id, Kit.of(k -> {
			k.b.push();
			basis(k.b, Ship.part(k.v & 3));
			k.b.rotateY((k.v >> 12 & 3) * 90.0F);
			shape.accept(k.other(k.v >> 2 & 1023));
			k.b.pop();
		}));
	}

	// --- The great cabin -------------------------------------------------------------------------------

	/** Two small seats side by side, their belts; the number says what was left on them. */
	private static void seats(Kit k) {
		int n = k.v;
		k.mat(CommonTiles.STEEL, 0xFFB8B4A8);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(s * 0.5, 0.03, -0.34, s * 0.5, 0.03, 0.34, 0.09, 0.05);
			k.beam(s * 0.5, 0.05, -0.2, s * 0.5, 0.30, -0.12, 0.05, 0.05);
			k.beam(s * 0.5, 0.05, 0.22, s * 0.5, 0.30, 0.16, 0.05, 0.05);
		}

		k.beam(-0.62, 0.29, 0.0, 0.62, 0.29, 0.0, 0.07, 0.05);

		for (int i = 0; i < 2; i++) {
			double x = i == 0 ? -0.31 : 0.31;
			int id = n * 2 + i;
			float chance = Noise.hash(id, 3, 8, 351);
			// The shell, then the cushions.
			k.mat(CommonTiles.PAINT, Kit.shade(0xFFE6DCC4, 0.9 + chance * 0.1)).at(x, 0.32, 0, 0, 0, 0);
			k.bev(-0.29, 0.0, -0.27, 0.29, 0.07, 0.29, 0.03).end();
			k.at(x, 0.36, -0.25, 0, -12, 0).mat(CommonTiles.PAINT, Kit.shade(0xFFE6DCC4, 0.9 + chance * 0.1)).bev(-0.29, -0.02, -0.06, 0.29, 0.66, 0.0, 0.04);
			k.mat(OutpostsTiles.SEAT_CLOTH, Kit.shade(0xFFFFFFFF, 0.92 + chance * 0.12)).bev(-0.24, 0.05, -0.01, 0.24, 0.60, 0.07, 0.03);
			k.mat(OutpostsTiles.SEAT_CLOTH).bev(-0.17, 0.63, -0.03, 0.17, 0.80, 0.05, 0.03).end();
			k.mat(OutpostsTiles.SEAT_CLOTH, Kit.shade(0xFFFFFFFF, 0.90 + chance * 0.12)).bev(x - 0.25, 0.38, -0.20, x + 0.25, 0.46, 0.27, 0.03);
			belts(k, x, id, chance);
		}

		k.mat(CommonTiles.PAINT, GREEN);

		for (double x : new double[] {-0.62, 0.0, 0.62}) {
			k.bev(x - 0.03, 0.55, -0.20, x + 0.03, 0.60, 0.20, 0.015);
			k.box(x - 0.02, 0.34, -0.19, x + 0.02, 0.56, -0.12);
		}

		switch (n) {
			case 2 -> {
				// One had to stay buckled in: somebody small had meant it well.
				k.at(0.31, 0.45, 0.02, 0);
				HomeThings.doll(k.other(3), 3);
				k.end();
			}
			case 4 -> {
				k.mat(HomeTiles.QUILT, 0xFFE8DCC8).both(true).surface(8, 6, (a, b) -> {
					double x = -0.60 + 0.52 * a;
					double z = -0.16 + 0.55 * b;
					double y = 0.485 + 0.03 * Math.sin(a * 9 + b * 4) - (b > 0.75 ? (b - 0.75) * 1.3 : 0);
					return Kit.p(x, y, z);
				});
				k.both(false);
			}
			case 6 -> {
				k.mat(CommonTiles.LEATHER, 0xFF8A6A58);

				for (int s = 0; s < 2; s++) {
					k.at(-0.42 + s * 0.17, 0.02, 0.42 - s * 0.03, 8 - s * 14).bev(-0.045, 0, -0.10, 0.045, 0.05, 0.10, 0.02).bev(-0.045, 0.04, -0.10, 0.045, 0.12, -0.01, 0.02).end();
				}
			}
			case 9 -> k.mat(HomeTiles.BOOK_COVER, 0xFF8FA6B0).at(0.28, 0.47, 0.03, 24).box(-0.12, 0, -0.09, 0.12, 0.03, 0.09).end();
			case 11 -> k.mat(OldquayTiles.PAPER_BOAT).at(-0.31, 0.47, 0.05, 40).box(-0.10, 0, -0.03, 0.10, 0.05, 0.03).box(-0.02, 0.05, -0.015, 0.02, 0.12, 0.015).end();
			default -> {
				if (Noise.hash(n, 5, 5, 352) < 0.5) {
					k.b.layer(com.phiro.sabercraft.client.interior.MeshBuilder.Layer.SOLID);
					k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, n % 2 == 0 ? -0.3 : 0.32, 0.466, 0.02, 0.42);
				}
			}
		}
	}

	/** Shoulder and lap straps of one seat. */
	private static void belts(Kit k, double x, int id, float chance) {
		boolean cut = id == 27;
		boolean closed = id == 5;
		k.b.twoSided(true);

		for (int s = -1; s <= 1; s += 2) {
			double top = x + s * 0.12;

			if (cut && s > 0) {
				// Cut off with a blade; its other half lies on the floor.
				strap(k, 0.055, top, 1.0, -0.40, top + 0.01, 0.80, -0.27, top + 0.03, 0.70, -0.235);
				strap(k, 0.055, x + 0.30, 0.012, 0.44, x + 0.20, 0.014, 0.52, x + 0.02, 0.012, 0.50, x - 0.08, 0.016, 0.60);
				continue;
			}

			if (closed) {
				strap(k, 0.055, top, 1.0, -0.40, top, 0.86, -0.255, x + s * 0.09, 0.74, 0.03, x + s * 0.03, 0.60, 0.15);
				strap(k, 0.055, x + s * 0.25, 0.44, -0.16, x + s * 0.20, 0.54, 0.05, x + s * 0.03, 0.58, 0.16);
			} else {
				double lay = (chance - 0.5) * 0.12;
				strap(k, 0.055, top, 1.0, -0.40, top, 0.90, -0.275, top - s * 0.04 + lay, 0.62, -0.20, x - s * 0.06 + lay, 0.475, -0.05, x - s * 0.13 + lay, 0.472, 0.18, x - s * 0.16 + lay, 0.38,
						0.30, x - s * 0.15 + lay, 0.26 - chance * 0.1, 0.305);
				buckle(k, x - s * 0.15 + lay, 0.22 - chance * 0.1, 0.31, false);
			}
		}

		if (closed) {
			buckle(k, x, 0.585, 0.175, true);
		}

		k.b.twoSided(false);
	}

	/** A ribbon through points (x, y, z). */
	private static void strap(Kit k, double wide, double... xyz) {
		int n = xyz.length / 3;
		k.mat(OutpostsTiles.BELT_WEB);
		double run = 0.0;

		for (int i = 0; i + 1 < n; i++) {
			Vector3f a = Kit.p(xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]);
			Vector3f b = Kit.p(xyz[i * 3 + 3], xyz[i * 3 + 4], xyz[i * 3 + 5]);
			Vector3f along = new Vector3f(b).sub(a);
			double l = along.length();
			Vector3f side = Math.abs(along.y) + Math.abs(along.z) > Math.abs(along.x) ? Kit.p(wide / 2, 0, 0) : Kit.p(0, 0, wide / 2);
			double u1 = Math.min(1.0, run + l * 1.6);
			k.quad(new Vector3f(a).sub(side), new Vector3f(b).sub(side), new Vector3f(b).add(side), new Vector3f(a).add(side), run, 0.45, u1, 0.03);
			run = u1 >= 0.999 ? 0.0 : u1;
		}
	}

	private static void buckle(Kit k, double x, double y, double z, boolean shut) {
		double u = shut ? 0.03 : 0.53;
		k.mat(OutpostsTiles.BELT_WEB).onSouth(x - 0.05, y - 0.05, x + 0.05, y + 0.05, z, u, 0.55, u + 0.44, 0.95);
	}

	/** A folding bench along the hull with rolled blankets under nets: two long (along the ship). */
	private static void bench(Kit k) {
		k.mat(CommonTiles.PAINT, 0xFFD8CDB2).bev(-0.32, 0.36, -1.0, 0.28, 0.44, 1.0, 0.03);
		k.mat(CommonTiles.STEEL, 0xFFB0AA9A);

		for (int s = -1; s <= 1; s += 2) {
			k.beam(-0.24, 0.0, s * 0.8, -0.20, 0.37, s * 0.8, 0.05, 0.05);
		}

		for (int i = 0; i < 3; i++) {
			if (k.r(i) < 0.72) {
				k.mat(HomeTiles.KNIT, k.pick(i + 5, Kit.CLOTHS)).at(-0.02, 0.60, -0.62 + i * 0.62, k.r(i + 9, -12, 12)).tube(0.14, 8, false, -0.24, 0, 0, 0.24, 0, 0);
				k.mat(OutpostsTiles.BELT_WEB).tube(0.146, 8, false, -0.03, 0, 0, 0.03, 0, 0).end();
			}
		}
	}

	/**
	 * What still glimmers aboard, on its own small cells: 0 a strip in the floor, two long, its arrows pointing to the front; 1 bars beside a door (its middle at the
	 * foot, seen from the front) and a lamp over it; 2 a lamp on a wall (its back at z = 0); 3 the same with a lit sign under it: up here.
	 */
	private static void glow(Kit k) {
		int amber = 0xFFFFB24A;

		switch (k.v & 3) {
			case 0 -> {
				k.mat(CommonTiles.STEEL, 0xFF8E8A80).bev(-0.07, 0.0, -1.0, 0.07, 0.018, 1.0, 0.008);
				k.bright().mat(CommonTiles.PAINT, amber);

				for (int i = 0; i < 4; i++) {
					if (k.r(i + 60) < 0.12) {
						continue;
					}

					double z = -0.78 + i * 0.5;
					k.onTop(-0.03, z - 0.14, 0.03, z + 0.10, 0.0205, 0, 0, 0.2, 1);
					k.quad(Kit.p(-0.055, 0.021, z + 0.10), Kit.p(0.055, 0.021, z + 0.10), Kit.p(0.0, 0.021, z + 0.20), Kit.p(0.0, 0.021, z + 0.20), 0, 0, 0.3, 0.3);
				}

				k.lit();
			}
			case 1 -> {
				double w = 0.9 + (k.v >> 2 & 15) * 0.1;

				for (int side = -1; side <= 1; side += 2) {
					k.mat(CommonTiles.STEEL, 0xFF8E8A80).box(side * w - 0.045, 0.25, 0.0, side * w + 0.045, 1.75, 0.035);

					for (int i = 0; i < 5; i++) {
						boolean dead = k.r(i * 2 + side + 70) < 0.2;
						(dead ? k.lit() : k.bright()).mat(CommonTiles.PAINT, dead ? 0xFF5E5246 : amber).box(side * w - 0.025, 0.32 + i * 0.28, 0.03, side * w + 0.025, 0.52 + i * 0.28, 0.045);
					}

					k.lit();
				}
			}
			default -> {
				k.mat(CommonTiles.PAINT, 0xFFC9BFA8).box(-0.16, -0.10, 0.0, 0.16, 0.10, 0.05);
				k.bright().mat(CommonTiles.PAINT, amber).bev(-0.11, -0.055, 0.05, 0.11, 0.055, 0.12, 0.03).lit();
				k.mat(CommonTiles.STEEL, 0xFF8E8A80);

				for (int i = -1; i <= 1; i++) {
					k.tube(0.008, 4, false, i * 0.07, -0.08, 0.05, i * 0.07, -0.06, 0.135, i * 0.07, 0.06, 0.135, i * 0.07, 0.08, 0.05);
				}

				if ((k.v & 3) == 3) {
					// Somebody who climbs, and the way: up.
					k.mat(CommonTiles.PAINT, 0xFF2F5A58).box(-0.24, -0.66, 0.0, 0.24, -0.18, 0.03);
					k.bright().mat(CommonTiles.PAINT, 0xFFBFF4E6);
					k.box(-0.17, -0.62, 0.03, -0.145, -0.22, 0.036).box(0.0, -0.62, 0.03, 0.025, -0.22, 0.036);

					for (int i = 0; i < 5; i++) {
						k.box(-0.15, -0.58 + i * 0.08, 0.03, 0.005, -0.56 + i * 0.08, 0.036);
					}

					k.box(0.115, -0.60, 0.03, 0.145, -0.36, 0.036);
					k.quad(Kit.p(0.13, -0.24, 0.037), Kit.p(0.065, -0.37, 0.037), Kit.p(0.195, -0.37, 0.037), Kit.p(0.195, -0.37, 0.037), 0, 0, 0.3, 0.3);
					k.lit();
				}
			}
		}
	}

	private static void lamp(Kit k) {
		// Under the ceiling: a round dead lamp in a ring.
		k.mat(CommonTiles.PAINT, 0xFFC9BFA8).latheAt(0, -0.12, 0, 10, 0.0, 0.02, 0.36, 0.02, 0.36, 0.12, 0.30, 0.14);
		k.mat(CommonTiles.LAMP_DEAD, 0xFFDDE2DA).disc(0, -0.105, 0, 0.29, 10, false);
	}

	/** Sheets on a wall (their back at z = 0, seen from +z): the list, drawings. */
	private static void sheet(Kit k) {
		switch (k.v % 3) {
			case 0 -> {
				k.mat(CommonTiles.WOOD_BROWN).box(-0.36, -0.5, 0.0, 0.36, 0.5, 0.03);
				k.mat(OutpostsTiles.LIST28).onSouth(-0.31, -0.44, 0.31, 0.44, 0.036, 0, 0, 1, 1);
				k.mat(CommonTiles.STEEL).box(-0.08, 0.40, 0.03, 0.08, 0.48, 0.06);
				k.mat(CommonTiles.ROPE).tube(0.006, 4, false, 0.2, 0.46, 0.05, 0.30, 0.1, 0.05, 0.29, -0.3, 0.05);
				k.mat(CommonTiles.WOOD_PAINTED, 0xFFB65A44).tube(0.014, 5, false, 0.29, -0.28, 0.05, 0.30, -0.42, 0.05);
			}
			case 1 -> {
				k.mat(OutpostsTiles.KID_SCRATCH);
				k.onSouth(-1.1, -0.45, 1.1, 0.45, 0.012, 0, 0, 1, 1);
			}
			default -> {
				k.mat(OldquayTiles.KIDS_A).at(-0.3, 0, 0, 0, 0, 4).quarter(0, -0.22, -0.2, 0.22, 0.2, 0.012).end();
				k.mat(OldquayTiles.KIDS_B).at(0.28, 0.06, 0, 0, 0, -6).quarter(3, -0.2, -0.2, 0.2, 0.2, 0.013).end();
			}
		}
	}

	/** Small, carved from a piece of a crate, a mast and a sail of tin; half in salt. */
	private static void boat(Kit k) {
		k.at(0, 0.03, 0, 34, 6, -14);
		k.mat(CommonTiles.BOARD_BROWN, 0xFFE6C49A).surface(10, 5, (a, b) -> {
			double t = a * 2 - 1;
			double w = 0.085 * (1 - Math.pow(Math.abs(t), 2.6));
			double g = Math.PI * b;
			return Kit.p(t * 0.23, 0.07 + 0.03 * t * t - Math.sin(g) * 0.075 * (1 - 0.6 * t * t), -Math.cos(g) * w);
		});
		k.mat(CommonTiles.BOARD_BROWN, 0xFFC89E72).both(true).surface(10, 1, (a, b) -> {
			double t = a * 2 - 1;
			double w = 0.085 * (1 - Math.pow(Math.abs(t), 2.6));
			return Kit.p(t * 0.23, 0.066 + 0.03 * t * t, w * (1 - b * 2));
		});
		k.both(false);
		k.mat(CommonTiles.WOOD_GREY).tube(0.009, 5, false, 0.02, 0.06, 0, 0.03, 0.36, 0);
		k.mat(HomeTiles.COPPER, 0xFFE8D8C0).both(true).surface(3, 3, (a, b) -> Kit.p(0.03 - 0.16 * a * b, 0.34 - 0.24 * b, 0.03 * Math.sin(a * 3) * b));
		k.both(false);
		k.mat(CommonTiles.BOARD_BROWN, 0xFF9A6A48).box(-0.13, 0.065, -0.03, -0.09, 0.10, 0.03).end();
		k.mat(CommonTiles.GRAIN).heap(-0.10, 0.0, 0.03, 0.26, 0.09, 0.20, 5, 0.3);
	}

	// --- The galley ------------------------------------------------------------------------------------

	/** A rack on the wall (its back at z = 0): twenty-eight small mugs, one large; one hook more than was needed. */
	private static void mugs(Kit k) {
		k.mat(CommonTiles.WOOD_PAINTED, 0xFFDCE6DC).box(-1.0, -0.72, 0.0, 1.0, 0.78, 0.035);
		k.mat(CommonTiles.WOOD_BROWN);

		for (int row = 0; row < 5; row++) {
			k.box(-0.96, 0.60 - row * 0.29, 0.035, 0.96, 0.645 - row * 0.29, 0.07);
		}

		for (int i = 0; i < 30; i++) {
			int row = i / 6;
			double x = -0.80 + i % 6 * 0.32;
			double y = 0.615 - row * 0.29;
			k.mat(CommonTiles.IRON).tube(0.008, 4, false, x, y, 0.06, x, y - 0.01, 0.13, x, y + 0.025, 0.15);

			if (i == 28) {
				continue;
			}

			boolean large = i == 29;
			double r = large ? 0.062 : 0.045;
			double h = large ? 0.13 : 0.088;
			int[] paints = {0xFFF2ECDD, 0xFF7FB0AC, 0xFFD88A5E, 0xFFE6C46A, 0xFF7D96B8, 0xFFC2706A};
			int colour = large ? 0xFFB9BEC0 : paints[(int) (Noise.hash(i, 2, 6, 353) * 6)];
			// They hang by their handles: straight down, whatever the ship says.
			k.at(x, y - 0.02, 0.125, 0, 0, 9 + Noise.hash(i, 3, 6, 353) * 5);
			k.mat(HomeTiles.ENAMEL, colour).bow(0, 0, 0, 0, -h * 0.72, 0, large ? 0.045 : 0.035, 0, 0, 0.008, 5, 4);
			k.at(-r - 0.002, -h - 0.004, 0, 0, 0, -4);
			k.mat(HomeTiles.ENAMEL, colour).lathe(9, 0.0, 0.004, r * 0.9, 0.0, r, 0.02, r, h, r * 0.9, h, r * 0.86, 0.02, 0.0, 0.015);
			k.end().end();
		}

		// Little names under the hooks.
		k.mat(CommonTiles.SCRIPT, 0xFF5A5048);

		for (int row = 0; row < 5; row++) {
			k.onSouth(-0.94, 0.605 - row * 0.29, 0.94, 0.64 - row * 0.29, 0.0715, 0, 0.47, 1, 0.62);
		}
	}

	/** Worktop and lockers along a wall (its back at z = 0, 3.4 long along x). */
	private static void galley(Kit k) {
		for (int i = 0; i < 4; i++) {
			double x = -1.7 + i * 0.85;
			k.mat(CommonTiles.PAINT, 0xFFDDD3BC).box(x, 0, 0.0, x + 0.85, 0.86, 0.56);

			if (i != 2) {
				k.mat(OutpostsTiles.GALLEY_DOOR).onSouth(x + 0.03, 0.08, x + 0.82, 0.82, 0.565, 0, 0, 1, 1);
			} else {
				// Its door hangs open.
				k.mat(CommonTiles.IRON, 0xFF3A3A3C).onSouth(x + 0.05, 0.08, x + 0.80, 0.82, 0.566, 0, 0, 1, 1);
				k.mat(HomeTiles.PRESERVES).onSouth(x + 0.10, 0.12, x + 0.74, 0.44, 0.568, 0, 0, 1, 0.5);
				k.mat(OutpostsTiles.GALLEY_DOOR).at(x + 0.03, 0, 0.57, 62).both(true).onSouth(0, 0.08, 0.79, 0.82, 0, 0, 0, 1, 1);
				k.both(false).end();
			}

			// Above.
			k.mat(CommonTiles.PAINT, 0xFFDDD3BC).box(x, 1.55, 0.0, x + 0.85, 2.15, 0.34);
			k.mat(OutpostsTiles.GALLEY_DOOR).onSouth(x + 0.03, 1.58, x + 0.82, 2.12, 0.345, 0, 0, 1, 1);
		}

		k.mat(CommonTiles.STEEL, 0xFFD8D8D0).bev(-1.74, 0.86, 0.0, 1.74, 0.92, 0.62, 0.02);
		// Two round sinks, a tap; a hot plate.
		for (int i = 0; i < 2; i++) {
			k.mat(CommonTiles.STEEL, 0xFF8E9294).disc(-1.2 + i * 0.52, 0.925, 0.32, 0.21, 12, true);
			k.mat(CommonTiles.STEEL).hoop(-1.2 + i * 0.52, 0.925, 0.32, 0.21, 0.014, 12, 4, 1);
		}

		k.mat(HarbourTiles.BRONZE).tube(0.022, 6, false, -0.94, 0.92, 0.10, -0.94, 1.18, 0.10, -0.94, 1.22, 0.20, -0.94, 1.14, 0.28);

		for (int i = 0; i < 2; i++) {
			k.mat(CommonTiles.IRON).latheAt(0.65 + i * 0.56, 0.92, 0.32, 12, 0.0, 0.03, 0.20, 0.03, 0.21, 0.0);
		}

		k.mat(CommonTiles.PIPE, 0xFFC8B08A).tube(0.03, 6, false, 1.68, 0.9, 0.08, 1.68, 1.6, 0.08);
		// A rail before the sinks, and on it a cloth hung up to dry.
		k.mat(CommonTiles.STEEL).bar(-1.3, 0.8, 0.68, -0.62, 0.8, 0.68, 0.012, 0.012, 6);

		for (int s = 0; s < 2; s++) {
			k.bar(-1.3 + s * 0.68, 0.8, 0.68, -1.3 + s * 0.68, 0.8, 0.56, 0.012, 0.012, 5);
		}

		k.mat(HomeTiles.LINEN, 0xFFE8DCC8).both(true).surface(6, 7, (a, b) -> Kit.p(-1.16 + 0.42 * a, b < 0.15 ? 0.815 : 0.815 - 0.46 * (b - 0.15), b < 0.15 ? 0.66 + 0.27 * b : 0.7 + 0.012 * Math.sin(a * 14) * b), null, 0, 0, 1, 1).both(false);
	}

	// --- Core, bridge, engines ---------------------------------------------------------------------------

	/** The ship's memory: a column with glass rods, some of them still glimmer; a desk with a screen before it. */
	private static void core(Kit k) {
		k.mat(CommonTiles.MACHINE, 0xFFC4C4B8).post(0, 0, 0, 0.72, 0.62, 0.58, 10);
		k.mat(CommonTiles.PAINT, GREEN).post(0, 0, 0.72, 0.82, 0.66, 0.66, 10);
		k.mat(CommonTiles.PAINT, GREEN).post(0, 0, 2.02, 2.16, 0.66, 0.66, 10);
		k.mat(CommonTiles.MACHINE, 0xFFC4C4B8).post(0, 0, 2.16, 3.6, 0.52, 0.40, 10);

		for (int i = 0; i < 9; i++) {
			double a = Math.PI * 2 * i / 9;
			boolean lit = i == 1 || i == 2 || i == 5;
			double x = Math.cos(a) * 0.38;
			double z = Math.sin(a) * 0.38;

			if (i == 7) {
				continue;
			}

			if (lit) {
				k.bright().mat(CommonTiles.LAMP_DEAD, 0xFF8FF0DC);
			} else {
				k.mat(CommonTiles.LAMP_DEAD, 0xFF6C8884);
			}

			k.post(x, z, 0.82, 2.02, 0.055, 0.055, 6);
			k.lit();
		}

		k.glass(OutpostsTiles.TANK_GLASS, 0xBFE0D8, 90).both(true).surface(12, 1, (a, b) -> Kit.p(Math.cos(a * Math.PI * 1.55) * 0.58, 2.02 - 1.2 * b, Math.sin(a * Math.PI * 1.55) * 0.58));
		k.lit();

		// The desk.
		k.mat(CommonTiles.PAINT_PANEL, 0xFFB9C0B2).box(-0.62, 0, 0.72, 0.62, 0.78, 1.12);
		k.at(0, 0.78, 0.92, 0, -58, 0).mat(CommonTiles.PAINT, 0xFF7C8C86).bev(-0.62, -0.18, -0.05, 0.62, 0.34, 0.05, 0.03);
		k.bright().mat(OutpostsTiles.LOG_SCREEN, 0xFFE8F4F0).onSouth(-0.42, -0.08, 0.10, 0.30, 0.056, 0, 0, 1, 1);
		k.lit().mat(CommonTiles.SWITCHES).onSouth(0.16, -0.08, 0.54, 0.30, 0.056, 0, 0, 1, 1).end();

		// What hangs out of it.
		int[] wires = {0xFFB05A40, 0xFF4F7F86, 0xFFC8A24E, 0xFF55585A};

		for (int i = 0; i < 4; i++) {
			k.mat(CommonTiles.PAINT, wires[i]).soft(0.018, 4, 0.5, 2.3 + i * 0.12, -0.1 + i * 0.09, 0.78 + i * 0.05, 2.1, 0.0 + i * 0.1, 0.82 - i * 0.04, 1.2 - i * 0.16, 0.1 + i * 0.08, 0.70 + i * 0.04, 0.7 - i * 0.1, 0.16 + i * 0.05);
		}

		k.mat(CommonTiles.CABLES).beam(-0.3, 3.4, -0.2, -1.2, 3.75, -0.9, 0.26, 0.1);
	}

	/** Two seats before a long dead desk (front of the desk to the seats: they look to the nose, +z). */
	private static void bridge(Kit k) {
		k.mat(CommonTiles.PAINT_PANEL, 0xFF9FB0A8).bev(-1.7, 0.0, 1.25, 1.7, 0.66, 1.95, 0.05);
		k.at(0, 0.66, 1.62, 180, -40, 0).mat(CommonTiles.PAINT, 0xFF60706C).bev(-1.7, -0.34, -0.06, 1.7, 0.40, 0.04, 0.03);

		for (int i = 0; i < 5; i++) {
			int tile = i == 2 ? CommonTiles.SCREEN : i % 2 == 0 ? CommonTiles.SWITCHES : CommonTiles.GAUGES;
			k.mat(tile, i == 2 ? 0xFF4A5854 : 0xFFC8C8BC).onSouth(-1.62 + i * 0.66, -0.22, -1.04 + i * 0.66, 0.30, 0.046, 0, 0, 1, 1);
		}

		k.end();

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 0.82, 0, 0.15, s * -6);
			k.mat(CommonTiles.STEEL, 0xFFA8A498).post(0, 0, 0, 0.40, 0.10, 0.07, 8);
			k.mat(CommonTiles.LEATHER, 0xFF9A6E56).bev(-0.31, 0.40, -0.30, 0.31, 0.52, 0.32, 0.05);
			k.at(0, 0.5, -0.28, 0, -10, 0).mat(CommonTiles.LEATHER, 0xFF9A6E56).bev(-0.30, 0, -0.08, 0.30, 0.78, 0.06, 0.05).bev(-0.18, 0.80, -0.07, 0.18, 1.02, 0.05, 0.05).end();
			k.mat(CommonTiles.STEEL).bev(-0.38, 0.66, -0.24, -0.31, 0.71, 0.18, 0.02).bev(0.31, 0.66, -0.24, 0.38, 0.71, 0.18, 0.02);
			// (What the armrests stand on: a bracket from the seat's edge.)
			k.bev(-0.36, 0.42, -0.04, -0.30, 0.67, 0.02, 0.01).bev(0.30, 0.42, -0.04, 0.36, 0.67, 0.02, 0.01);
			// The yoke.
			k.mat(CommonTiles.IRON).tube(0.03, 6, false, 0, 0.58, 1.2, 0, 0.80, 0.86);
			k.mat(CommonTiles.IRON).bow(-0.17, 0.92, 0.82, 0.17, 0.92, 0.82, 0, -0.14, 0.02, 0.022, 6, 5);

			if (s < 0) {
				// A coat over the back, a scarf.
				k.mat(HomeTiles.FABRIC_WAVE, 0xFF6E8494).both(true).surface(6, 4, (a, b) -> Kit.p(-0.34 + 0.68 * a, 1.30 - 0.72 * b + 0.02 * Math.sin(a * 14), -0.50 - 0.10 * b + 0.02 * Math.cos(a * 11)));
				k.both(false);
			}

			k.end();
		}

		// The girder under the ridge, a lamp on a rod from it.
		k.mat(CommonTiles.PAINT, 0xFF7F9690);

		for (double u = 2.05; u < 7.5; u += 0.55) {
			k.beam(0, ridge(u), BRIDGE_U - u, 0, ridge(u + 0.55), BRIDGE_U - u - 0.55, 0.36, 0.20);
		}

		k.mat(CommonTiles.STEEL, 0xFFA8A498).tube(0.022, 6, false, 0, ridge(6.2), BRIDGE_U - 6.2, 0, 4.4, BRIDGE_U - 6.2);
		k.at(0, 4.4, BRIDGE_U - 6.2, 0);
		lamp(k);
		k.end();
	}

	/** Where the bridge's prop stands along the ship. */
	private static final double BRIDGE_U = 4.6;

	/** How high the bridge's lining is under the ridge, from its floor. */
	private static double ridge(double u) {
		return Ship.lining(u, Ship.ROWS - 0.1, 1, 0.95)[1] - Ship.MAIN;
	}

	/** The luggage room's wall (its back at z = 0): twenty-eight hooks in four rows, a picture over each; one small bundle. */
	private static void hooks(Kit k) {
		for (int row = 0; row < 4; row++) {
			double y = 1.45 - row * 0.36;
			k.mat(CommonTiles.WOOD_BROWN).box(-0.92, y - 0.05, 0, 0.92, y + 0.05, 0.03);

			for (int i = 0; i < 7; i++) {
				double x = -0.78 + i * 0.26;
				int n = row * 7 + i;
				k.mat(CommonTiles.IRON).tube(0.009, 4, false, x, y + 0.01, 0.03, x, y - 0.03, 0.09, x, y + 0.01, 0.11);
				double u = (n * 7 % 16 % 4) * 0.25;
				double w = (n * 7 % 16 / 4) * 0.25;
				k.mat(OldquayTiles.HOOK_SIGNS).onSouth(x - 0.075, y + 0.06, x + 0.075, y + 0.21, 0.02, u, w, u + 0.25, w + 0.25);
			}
		}

		// The one that was forgotten.
		k.at(-0.78 + 4 * 0.26, 0.72, 0.12, 0, 0, 7);
		k.mat(CommonTiles.ROPE).tube(0.008, 4, false, 0, 0, 0, -0.03, -0.13, 0.01).tube(0.008, 4, false, 0, 0, 0, 0.03, -0.13, 0.01);
		k.mat(HomeTiles.FABRIC_FLOWER, 0xFFE8D8C4).ball(0, -0.25, 0.02, 0.125, 0.14, 0.10, 9, 6, -90, 90);
		k.mat(HomeTiles.FABRIC_FLOWER, 0xFFD8C4AC).box(-0.04, -0.13, -0.01, 0.04, -0.08, 0.05);
		k.end();
	}

	/** Five high; its foot at the lower deck. */
	private static void ladder(Kit k) {
		k.mat(CommonTiles.PAINT, 0xFFC8A24E);

		for (int s = -1; s <= 1; s += 2) {
			k.tube(0.035, 6, false, s * 0.24, 0, 0, s * 0.24, 5.2, 0, s * 0.24, 5.3, -0.25);
		}

		for (int i = 0; i < 14; i++) {
			if (i != 8) {
				k.tube(0.022, 5, false, -0.24, 0.3 + i * 0.36, 0, 0.24, 0.3 + i * 0.36, 0);
			}
		}
	}

	/** A railing along the ship, four long; odd: bent and torn at its end. */
	private static void rail(Kit k) {
		boolean torn = k.v % 2 == 1;
		k.mat(CommonTiles.PAINT, 0xFFC8A24E);

		for (int i = 0; i <= 2; i++) {
			double z = -2 + i * 2.0;
			double lean = torn && i == 2 ? 0.35 : 0.0;
			k.tube(0.03, 5, false, 0, 0, z, lean, 0.98, z);
		}

		for (double y : new double[] {0.52, 0.98}) {
			if (torn) {
				k.tube(0.026, 5, false, 0, y, -2, 0, y, 0, 0.12, y - 0.04, 1.0, 0.36, y - 0.1, 2.0, 0.60, y - 0.45, 2.5);
			} else {
				k.tube(0.026, 5, false, 0, y, -2, 0, y, 2);
			}
		}
	}

	/** The great machine in its pit: three drums on a bed, pipes; one is torn open from outside (starboard). */
	private static void engine(Kit k) {
		k.mat(CommonTiles.MACHINE, 0xFFB8B4A8).bev(-2.7, 0, -1.3, 2.7, 1.0, 1.3, 0.12);

		for (int i = 0; i < 3; i++) {
			double x = -1.75 + i * 1.75;
			boolean torn = i == 2;
			k.at(x, 2.0, 0, 0, 90, 0);
			k.mat(torn ? CommonTiles.RUST : HarbourTiles.NACELLE, torn ? 0xFFC0A090 : 0xFFD8D4C8).lathe(14, 0.0, -1.35, 0.72, -1.35, 0.82, -1.2, 0.82, 1.1, 0.72, 1.3, 0.0, 1.3);
			k.mat(CommonTiles.PAINT, 0xFFC8A24E).lathe(14, 0.84, -0.7, 0.87, -0.7, 0.87, -0.5, 0.84, -0.5).lathe(14, 0.84, 0.5, 0.87, 0.5, 0.87, 0.7, 0.84, 0.7);
			k.mat(HarbourTiles.ENGINE_FAN).disc(0, 1.305, 0, 0.66, 14, true).end();

			if (torn) {
				k.mat(CommonTiles.IRON, 0xFF1E1C1C).at(x + 0.55, 2.62, 0.1, 0, 0, -48).disc(0, 0.06, 0, 0.46, 9, true);
				k.mat(CommonTiles.RUST, 0xFF8A6A58);
				k.b.twoSided(true);

				for (int j = 0; j < 9; j++) {
					double a = Math.PI * 2 * j / 9;
					double b = a + 0.6;
					double out = 0.62 + 0.18 * Noise.hash(j, 1, 1, 354);
					k.quad(Kit.p(Math.cos(a) * 0.45, 0.06, Math.sin(a) * 0.45), Kit.p(Math.cos((a + b) / 2) * out, 0.26, Math.sin((a + b) / 2) * out),
							Kit.p(Math.cos((a + b) / 2) * out, 0.26, Math.sin((a + b) / 2) * out), Kit.p(Math.cos(b) * 0.45, 0.06, Math.sin(b) * 0.45), 0, 0, 0.5, 0.5);
				}

				k.b.twoSided(false);
				k.end();
			}
		}

		k.mat(CommonTiles.PIPE, 0xFFC8A088).tube(0.16, 8, false, -2.9, 0.5, 1.0, -2.9, 3.6, 1.0, -1.2, 4.2, 1.0, 1.0, 4.2, 1.0);
		k.mat(CommonTiles.PIPE, 0xFF9AAEB0).tube(0.11, 7, false, -1.75, 2.8, 0.4, -1.75, 3.5, 0.4, 0.0, 3.7, 0.4, 0.0, 2.8, 0.4);
	}

	/** An engine's bell at the stern, looking aft (-z), its throat at the foot. */
	private static void bell(Kit k) {
		k.at(0, 0, 0, 0, -90, 0);
		k.mat(HarbourTiles.HEAT_METAL, 0xFFD8CCC0).lathe(18, 1.15, -0.3, 1.05, 0.0, 1.10, 0.4, 1.45, 1.1, 1.75, 1.75, 1.92, 2.3);
		k.mat(CommonTiles.STEEL, 0xFFC4BCB0).lathe(18, 1.92, 2.3, 2.0, 2.34, 1.96, 2.42, 1.84, 2.36);
		k.mat(HarbourTiles.SOOTY, 0xFF6A6260).lathe(18, 1.84, 2.36, 1.66, 1.75, 1.36, 1.1, 1.0, 0.4, 0.0, 0.3);
		k.mat(CommonTiles.STEEL, 0xFF9A9288);

		for (int i = 0; i < 9; i++) {
			double a = Math.PI * 2 * i / 9;
			k.beam(Math.cos(a) * 1.12, 0.1, Math.sin(a) * 1.12, Math.cos(a) * 1.78, 1.75, Math.sin(a) * 1.78, 0.10, 0.10);
		}

		k.end();
	}

	// --- Unturned: laid on the skin ----------------------------------------------------------------------

	/** The stern's end, seen from behind: plates in two colours with a slight bulge, three dead engines (its foot: {@link Ship#TRANSOM}). */
	private static void transom(Kit k) {
		double u = Ship.TRANSOM[0];
		double foot = Ship.TRANSOM[2];

		for (int side = -1; side <= 1; side += 2) {
			for (int row = 2; row < Ship.ROWS; row++) {
				double[] low = Ship.skin(79.5, row, side, 0.03);
				double[] high = Ship.skin(79.5, row + 1, side, 0.03);
				int n = 5;
				// The rim, where the skin ends.
				double[] low0 = Ship.skin(78.9, row, side, 0.03);
				double[] high0 = Ship.skin(78.9, row + 1, side, 0.03);
				k.mat(CommonTiles.RUST, 0xFFD8C8B8);
				Vector3f r0 = Kit.p(high0[0], high0[1] - foot, u - 78.9);
				Vector3f r1 = Kit.p(low0[0], low0[1] - foot, u - 78.9);
				Vector3f r2 = Kit.p(low[0], low[1] - foot, u - Ship.TRANSOM1);
				Vector3f r3 = Kit.p(high[0], high[1] - foot, u - Ship.TRANSOM1);

				if (side > 0) {
					k.quad(r0, r1, r2, r3, 0, 0, 0.7, 1);
				} else {
					k.quad(r3, r2, r1, r0, 0, 0, 0.7, 1);
				}

				for (int i = 0; i < n; i++) {
					double a = i / (double) n;
					double b = (i + 1.0) / n;
					Vector3f[] q = new Vector3f[4];

					for (int e = 0; e < 4; e++) {
						double t = e < 2 ? a : b;
						double[] at = e == 0 || e == 3 ? high : low;
						q[e] = Kit.p(at[0] * t, at[1] - foot, u - Ship.TRANSOM1 - Ship.bulge(t, at[1]));
					}

					float chance = com.phiro.sabercraft.planet.Noise.hash(i / 2, row / 2, side, 347);
					int base = row < 8 ? 0xFF9E4A3C : row >= 10 && row < 12 ? GREEN : CREAM;
					k.mat(chance > 0.86 ? CommonTiles.RUST : row < 8 ? HarbourTiles.HULL_LOW : HarbourTiles.HULL_PLATE, Kit.shade(base, 0.86 + 0.12 * chance));
					double v1 = 1.0 - row % 2 * 0.5;

					if (side > 0) {
						k.quad(q[3], q[2], q[1], q[0], i % 2 * 0.5, v1 - 0.5, i % 2 * 0.5 + 0.5, v1);
					} else {
						k.quad(q[0], q[1], q[2], q[3], i % 2 * 0.5, v1 - 0.5, i % 2 * 0.5 + 0.5, v1);
					}
				}
			}
		}

		for (double[] bell : Ship.BELLS) {
			k.at(bell[0], bell[1] - foot, u - 79.75).size(bell[2] / 1.92);
			bell(k);
			k.end();
		}
	}

	/**
	 * Pictures on the hull's outside (variant: number x 8 + side (4: starboard) + part): scorch marks where something struck, the ship's sign. Their places:
	 * {@link Ship#MARKS}.
	 */
	private static void mark(Kit k) {
		Part p = Ship.part(k.v & 3);
		int side = (k.v & 4) != 0 ? 1 : -1;
		double[] at = Ship.MARKS[(k.v >> 3) % Ship.MARKS.length];
		boolean sign = at[3] > 0.0;
		double size = at[2];
		Vec3 real = Ship.markFoot(p, (k.v >> 3) % Ship.MARKS.length, side);
		k.glass(sign ? OutpostsTiles.LINER_EMBLEM : OutpostsTiles.SCORCH, 0xFFFFFF, sign ? 225 : 215);
		int n = sign ? 6 : 12;
		k.surface(n, n, (a, b) -> {
			double u = at[0] + (side > 0 ? 0.5 - a : a - 0.5) * -size;
			double row = at[1] + (0.5 - b) * size;
			// (They lie over each other here and there.)
			double[] q = Ship.skin(u, row, side, 0.035 + ((k.v >> 3) % Ship.MARKS.length) * 0.007);
			Vec3 w = p.at(u, q[0], q[1]);
			return Kit.p(w.x - real.x, w.y - real.y, w.z - real.z);
		}, sign ? null : (i, j) -> {
			// (Not over the hole itself.)
			double u = at[0] + (side > 0 ? 0.5 - (i + 0.5) / n : (i + 0.5) / n - 0.5) * -size;
			double[] q = Ship.skin(u, at[1] + (0.5 - (j + 0.5) / n) * size, side, 0.0);
			return Ship.gap(p, u, q[0], q[1]) > -0.45;
		}, 0, 0, 1, 1);
		k.lit();
	}

	/** Torn cables that hang down, whatever the ship says (unturned). */
	private static void cables(Kit k) {
		int[] colours = {0xFF55585A, 0xFFB05A40, 0xFF4F7F86, 0xFF6A5A48, 0xFFC8A24E};
		int n = 3 + k.kind(3);

		for (int i = 0; i < n; i++) {
			double x = k.r(i * 3, -0.45, 0.45);
			double z = k.r(i * 3 + 1, -0.45, 0.45);
			double l = k.r(i * 3 + 2, 0.7, 2.6);
			double sway = k.r(i + 40, -0.16, 0.16);
			k.mat(CommonTiles.PAINT, colours[i % 5]).soft(0.02, 4, x, 1.0, z, x + sway * 0.4, 1.0 - l * 0.35, z + sway * 0.3, x + sway, 1.0 - l * 0.7, z - sway * 0.5, x + sway * 1.5, 1.0 - l, z);
			k.mat(HomeTiles.COPPER).tube(0.012, 4, false, x + sway * 1.5, 1.0 - l, z, x + sway * 1.6 + 0.03, 0.9 - l, z + 0.02);
		}
	}
}
