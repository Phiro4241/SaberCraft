package com.phiro.sabercraft.planet.area.fort;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Loose;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/** Phase 34: what changes at the Customs Fort (overlays): doors, alarm, darkness, the yard's machines breaking, the fort after its fall. */
final class FortChange {
	private FortChange() {
	}

	static void build(Canvas c, Lamps lamps) {
		doors(c);
		c.overlay("fort.alarm", lamps::ring);
		c.overlay("fort.dark", () -> lamps.out(1.0, 1));
		// (The grilles before the droids' shed, drawn shut and bolted.)
		c.overlay("fort.shed.shut", () -> {
			for (int x = 395; x <= 398; x += 3) {
				Loose.take(c, "fort_grille", x, 104, 80.7);
				c.prop("fort_grille_shut", x, 104, 80.75, 0, 0);
			}
		});
		yard(c);
		crane(c);
		c.overlay("fort.ruined", () -> ruin(c, lamps));
	}

	private static void doors(Canvas c) {
		c.overlay("fort.gate.open", () -> c.fill(388, 106, 110, 388, 109, 114, Blocks.AIR));
		// Somebody holds it: a gap as high as a man.
		c.overlay("fort.gate.half", () -> c.fill(388, 106, 110, 388, 107, 114, Blocks.AIR));
		c.overlay("fort.cells.open", () -> {
			for (int i = 0; i < 6; i++) {
				int x = FortCells.CELL_X[i % 3];
				int z = i < 3 ? 109 : 115;
				c.fill(x + 1, 99, z, x + 2, 101, z, Blocks.AIR);
			}
		});

		for (int i = 0; i < 6; i++) {
			int x = FortCells.CELL_X[i % 3];
			int z = i < 3 ? 109 : 115;
			c.overlay("fort.cell." + (i + 1) + ".open", () -> c.fill(x + 1, 99, z, x + 2, 101, z, Blocks.AIR));
		}

		c.overlay("fort.elin.open", () -> c.fill(426, 99, 112, 426, 100, 112, Blocks.AIR));
		c.overlay("open.fort.hole", () -> c.fill(384, 104, 82, 384, 105, 82, Blocks.AIR));
		c.overlay("open.fort.grate", () -> c.fill(410, 88, 123, 410, 89, 123, Blocks.AIR));
		// The doors inside, as the story needs them shut: armour in the frames.
		c.overlay("fort.shut.stair", () -> c.fill(421, 106, 103, 421, 108, 103, OsmaraBlocks.IMP_HAZARD));
		c.overlay("fort.shut.vaults", () -> c.fill(402, 99, 111, 402, 101, 113, OsmaraBlocks.IMP_HAZARD));
		c.overlay("fort.shut.garage", () -> {
			c.fill(397, 106, 125, 400, 109, 125, OsmaraBlocks.HULL_YELLOW);
			c.fill(402, 106, 125, 405, 107, 125, OsmaraBlocks.HULL_YELLOW);
		});
	}

	private static void yard(Canvas c) {
		for (int i = 0; i < 3; i++) {
			double[] at = FortYard.COUPLINGS[i];
			c.overlay("fort.coupling." + (i + 1) + ".burst", () -> burst(c, at));
		}

		for (int i = 0; i < FortYard.COVER.length; i++) {
			double[] at = FortYard.COVER[i];
			c.overlay("fort.cover." + (i + 1) + ".broken", () -> {
				Lamps.remove(c, at[0], 106, at[1], 1);
				c.prop("fort_barricade_broken", at[0], 106, at[1], (float) at[2], 0);
			});
		}

		c.overlay("fort.magnet.low", () -> {
			Lamps.remove(c, 408.0, 115.6, 112.0, 2);
			c.prop("fort_magnet_cable", 408.0, 115.0, 112.0, 15, 0);
			c.prop("fort_magnet", 408.0, 109.0, 112.0, 15, 0);
		});
		c.overlay("fort.magnet.gone", () -> {
			Lamps.remove(c, 408.0, 115.6, 112.0, 2);
			c.prop("fort_magnet_cable", 408.0, 115.6, 112.0, 15, 0);
		});
	}

	private static void burst(Canvas c, double[] at) {
		Lamps.remove(c, at[0], 106, at[1], 1);
		c.air((int) at[0], 109, (int) at[1]);
		c.prop("fort_coupling_burst", at[0], 106, at[1], 0, 0);
	}

	private static void crane(Canvas c) {
		// The crate is on its way (the story moves another one), or it stands in the store.
		c.overlay("fort.crate.away", () -> clearLift(c));
		c.overlay("fort.crate.landed", () -> {
			clearLift(c);
			c.prop("fort_lift", FortGear.LIFT_IN[0], FortGear.LIFT_IN[1], FortGear.LIFT_IN[2], 0, 0);
			FortGear.cables(c, FortGear.LIFT_IN);
			FortGear.trolley(c, FortGear.LIFT_IN[0]);
		});
	}

	private static void clearLift(Canvas c) {
		double[] at = FortGear.LIFT_LOW;
		Lamps.remove(c, at[0], at[1], at[2], 1);

		for (int y = 105; y <= 122; y++) {
			for (int x = 376; x <= 377; x++) {
				if (OsmaraBlocks.anchor(c.get(x, y, 91))) {
					Lamps.remove(c, x, y, 91, 0);
				}
			}
		}

		c.fill(375, 123, 90, 377, 124, 92, Blocks.AIR);

		for (int z : new int[] {89, 93}) {
			c.fill(375, 123, z, 377, 123, z, OsmaraBlocks.STEEL.slab());
		}
	}

	// --- After its fall ------------------------------------------------------------------------------

	private static void ruin(Canvas c, Lamps lamps) {
		lamps.out(0.8, 2);

		// The gate: one leaf torn down, the other bent.
		c.fill(388, 106, 110, 388, 110, 114, Blocks.AIR);
		c.fill(388, 109, 114, 388, 110, 114, OsmaraBlocks.IMP_PANEL_DARK);
		c.set(388, 110, 113, OsmaraBlocks.IMP_HAZARD);
		c.prop("fort_beam", 391.4, 106, 113.4, 65, 0);
		c.prop("fort_scorch", 389.0, 106, 111.8, 0, 1);
		c.prop("rubble", 387.0, 106, 113.8, 0, 2);

		// The yard: the magnet lies where it fell, the couplings are burst, the plates are broken.
		Lamps.remove(c, 408.0, 115.6, 112.0, 2);
		c.prop("fort_magnet_fallen", 409.4, 106, 113.4, 40, 0);
		c.prop("fort_magnet_cable", 407.6, 116.4, 112.0, 0, 0);

		for (double[] at : FortYard.COUPLINGS) {
			burst(c, at);
		}

		for (double[] at : FortYard.COVER) {
			Lamps.remove(c, at[0], 106, at[1], 1);
			c.prop("fort_barricade_broken", at[0], 106, at[1], (float) at[2], 0);
		}

		for (int i = 0; i < 16; i++) {
			double x = 396.5 + c.random(i, 1, 1, 401) * 23.0;
			double z = 102.5 + c.random(i, 2, 1, 401) * 18.0;

			if (c.isAir((int) x, 106, (int) z)) {
				c.prop(i % 4 == 0 ? "rubble" : i % 4 == 1 ? "tuft" : "fort_scorch", x, 106, z, i * 57, i);
			}
		}

		// The control room's glass is gone, one of its corners with it.
		for (int z = 107; z <= 117; z++) {
			for (int y = 113; y <= 115; y++) {
				if (c.get(395, y, z).is(Blocks.TINTED_GLASS)) {
					c.air(395, y, z);
				}
			}
		}

		for (int x = 392; x <= 396; x++) {
			for (int y = 111; y <= 118; y++) {
				for (int z = 114; z <= 121; z++) {
					double d = Math.hypot(Math.hypot((x - 395) * 1.1, (y - 116) * 0.8), z - 118.5);

					if (d < 2.6 + Noise.hash(x, y, z, 402) * 0.9 && !c.isAir(x, y, z)) {
						c.air(x, y, z);
					}
				}
			}
		}

		c.prop("fort_beam", 396.6, 106, 118.4, 25, 1);
		c.prop("rubble_big", 396.4, 106, 119.6, 0, 1);
		c.prop("fort_soot", 394.5, 109.0, 116.5, -90, 1);

		// A hole in the hall's roof, its beam hangs into the garage.
		for (int x = 402; x <= 407; x++) {
			for (int z = 127; z <= 132; z++) {
				for (int y = 110; y <= 113; y++) {
					if (Math.hypot(x - 404.5, z - 129.5) < 1.9 + Noise.hash(x, 7, z, 403) * 1.2) {
						c.air(x, y, z);
					}
				}
			}
		}

		Lamps.remove(c, 403.5, 109.0, 129.5, 0);
		c.prop("rubble_big", 404.6, 106, 130.8, 50, 2);
		c.prop("fort_beam", 404.0, 107.2, 128.4, 70, 2);

		// The light's crown burned: half its glass is out.
		for (int x = 424; x <= 441; x++) {
			for (int z = 104; z <= 121; z++) {
				for (int y = 119; y <= 121; y++) {
					if (c.get(x, y, z).is(Blocks.TINTED_GLASS) && Noise.hash(x / 2, y, z / 2, 404) < 0.6F) {
						c.air(x, y, z);
					}
				}
			}
		}

		Loose.clear(c, 419, 114, 99, 446, 126, 126, true, Blocks.AIR.defaultBlockState());

		// Nobody hangs banners any more; the sign over the gate was taken down with a rope.
		Lamps.remove(c, 380.5, 113.1, 112.5, 0);
		Lamps.remove(c, 394.5, 110.3, 107.9, 0);
		Lamps.remove(c, 394.5, 110.3, 117.2, 0);
		Lamps.remove(c, 420.5, 110.8, 107.5, 0);
		c.prop("fort_banner", 415.0, 106.1, 107.4, 0, 1);
		c.prop("fort_soot", 380.5, 113.2, 112.5, 90, 0);
		c.prop("span_rope", 381.95, 114.0, 113.6, 0, 1);

		for (int i = 0; i < 6; i++) {
			int x = FortCells.CELL_X[i % 3];
			int z = i < 3 ? 109 : 115;
			c.fill(x + 1, 99, z, x + 2, 101, z, Blocks.AIR);
		}

		c.fill(426, 99, 112, 426, 100, 112, Blocks.AIR);
		c.set(383, 118, 104, OsmaraBlocks.FORT.stairs(Direction.EAST));
	}
}
