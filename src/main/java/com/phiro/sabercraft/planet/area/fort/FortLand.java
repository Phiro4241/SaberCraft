package com.phiro.sabercraft.planet.area.fort;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/** Phase 34: the ground of the Customs Fort and what lies before it: the road, the forecourt, the loading yard with its crane, the wreck one looks from. */
final class FortLand {
	private FortLand() {
	}

	static void ground(Canvas c) {
		Paint rock = Works.rock(3);

		// The fort's own ground, level at 106.
		for (int x = 384; x <= 441; x++) {
			for (int z = 85; z <= 134; z++) {
				int land = c.land(x, z);

				if (land < 99 || x > 421 && Math.hypot(x - 432, z - 112) > 11 && land > 104 && z < 104) {
					continue;
				}

				c.fill(x, Math.min(land, 104), z, x, 104, z, rock);
				c.set(x, 105, z, OsmaraBlocks.QUAY_BLOCK);
				c.clear(x, 106, z, x, Math.max(107, land + 2), z);
			}
		}

		// The service yard behind, two lower.
		Paint dirt = Canvas.mix(12, OsmaraBlocks.ROAD, OsmaraBlocks.ROAD, OsmaraBlocks.SHELL_GRIT, OsmaraBlocks.DECK_PLATE);

		for (int x = 384; x <= 404; x++) {
			for (int z = 72; z <= 84; z++) {
				if (c.land(x, z) >= 99) {
					c.fill(x, Math.min(c.land(x, z), 102), z, x, 102, z, rock);
					c.set(x, 103, z, dirt.at(x, 103, z));
					c.clear(x, 104, z, x, 108, z);
				}
			}
		}

		loading(c, rock);
		forecourt(c, rock);
	}

	/** Lays a floor under {@code feet} on a box, cut into the land or carried by it; the land's edge round it is taken down in steps. */
	private static void flat(Canvas c, int x0, int z0, int x1, int z1, int feet, Paint floor, Paint rock) {
		for (int x = x0 - 3; x <= x1; x++) {
			for (int z = z0 - 3; z <= z1 + 3; z++) {
				int out = Math.max(Math.max(x0 - x, 0), Math.max(Math.max(z0 - z, z - z1), 0));
				int land = c.land(x, z);

				if (out == 0) {
					c.fill(x, Math.min(land, feet - 2), z, x, feet - 2, z, rock);
					c.set(x, feet - 1, z, floor.at(x, feet - 1, z));
					c.clear(x, feet, z, x, feet + 8, z);
				} else if (land > feet - 1 + out / 2) {
					int to = feet - 1 + out / 2;
					BlockState top = c.get(x, land, z);
					c.clear(x, to + 1, z, x, land + 1, z);
					c.set(x, to, z, top);
				}
			}
		}
	}

	// --- Before the wall -----------------------------------------------------------------------------

	/** Concrete slabs with worn joints. */
	static Paint slabs(int seed, int every) {
		return (x, y, z) -> {
			double gone = Works.noise(x * 0.16 + seed, 4.0, z * 0.16);

			if (gone > 0.45) {
				return Noise.hash(x, y, z, seed) < 0.6F ? OsmaraBlocks.COBBLES.state() : OsmaraBlocks.SHELL_GRIT.state();
			}

			if (Math.floorMod(x + (Math.floorDiv(z, every) & 1) * 2, every) == 0 || Math.floorMod(z, every) == 0) {
				return Noise.hash(x, y, z, seed) < 0.25F ? OsmaraBlocks.COBBLES.state() : OsmaraBlocks.FORT_CONCRETE_STAINED.state();
			}

			return Noise.hash(x, y, z, seed + 1) < 0.06F ? OsmaraBlocks.FORT_CONCRETE_STAINED.state() : OsmaraBlocks.FORT.full();
		};
	}

	private static void loading(Canvas c, Paint rock) {
		flat(c, 367, 87, 383, 101, 105, slabs(31, 5), rock);

		// Rails of the crane, sunk into the yard.
		for (int x = 368; x <= 382; x++) {
			c.set(x, 104, 88, OsmaraBlocks.DECK_PLATE);
			c.set(x, 104, 94, OsmaraBlocks.DECK_PLATE);
		}

		c.fill(373, 104, 90, 378, 104, 93, OsmaraBlocks.IMP_HAZARD);
		c.fill(374, 104, 90, 377, 104, 93, OsmaraBlocks.DECK_PLATE);

		// A fence of posts and bars round it; one field was cut open.
		for (int z = 86; z <= 102; z++) {
			fencePost(c, 366, z, z % 4 == 2, z == 98 || z == 99);
		}

		for (int x = 367; x <= 383; x++) {
			fencePost(c, x, 86, x % 4 == 2, false);
		}

		for (int x = 366; x <= 377; x++) {
			fencePost(c, x, 102, x % 4 == 2, x == 372);
		}

		// Two steps up to the forecourt.
		for (int x = 375; x <= 377; x++) {
			c.fill(x, 103, 102, x, 104, 103, OsmaraBlocks.FORT_CONCRETE_STAINED);
			c.set(x, 105, 102, OsmaraBlocks.FORT.slab());
			c.set(x, 105, 103, OsmaraBlocks.FORT.full());
			c.clear(x, 106, 102, x, 109, 103);
		}

		c.prop("container", 368.9, 105, 98.4, 0, 2);
		c.prop("container", 371.7, 105, 98.9, 180, 4);
		c.prop("container", 369.7, 107.5, 98.6, 3, 11);
		c.prop("container_open", 381.6, 105, 98.6, 180, 5);
		c.prop("cargo_pallet", 370.4, 105, 91.5, 0, 0);
		c.prop("cargo_pallet", 374.4, 105, 87.9, 90, 3);
		c.prop("cargo_pallet", 381.6, 105, 91.8, 90, 1);
		c.prop("crate_imperial", 381.6, 105, 89.4, 20, 0);
		c.prop("crate_imperial", 382.4, 105, 88.4, 90, 1);
		c.prop("crate_imperial", 380.52, 105.87, 89.84, 205, 2);
		c.prop("crate_stack", 368.5, 105, 88.3, 0, 1);
		c.prop("drum", 377.2, 105, 100.6, 0, 1);
		c.prop("drum", 378.1, 105, 100.9, 0, 2);
		c.prop("handcart", 375.6, 105, 99.9, 120, 0);
		c.prop("scale_floor", 368.3, 105, 92.3, -90, 1);
		c.prop("chain_pile", 377.4, 105, 96.2, 0);
		Building.lamp(c, "floodlight", 367.6, 105, 94.5, -90, 0);
	}

	private static void fencePost(Canvas c, int x, int z, boolean post, boolean cut) {
		int y = Math.max(c.top(x, z, 112), c.land(x, z) - 1) + 1;
		c.set(x, y - 1, z, OsmaraBlocks.FORT_CONCRETE_STAINED);

		if (cut) {
			return;
		}

		if (post) {
			c.set(x, y, z, OsmaraBlocks.FORT.wall);
			c.set(x, y + 1, z, OsmaraBlocks.FORT.wall);
			c.set(x, y + 2, z, OsmaraBlocks.FORT.slab());
		} else {
			c.set(x, y, z, Blocks.IRON_BARS);
			c.set(x, y + 1, z, Blocks.IRON_BARS);
		}
	}

	private static void forecourt(Canvas c, Paint rock) {
		flat(c, 373, 104, 383, 120, 106, slabs(17, 6), rock);
		Building.street(c, Building.Street.TRACK, 4.5, 5, new double[] {362, 104, 131}, new double[] {367, 104, 127}, new double[] {372, 105, 119}, new double[] {376, 106, 113});

		// The way in: worn dark by wheels, a yellow line on both sides.
		for (int x = 374; x <= 383; x++) {
			for (int z = 110; z <= 114; z++) {
				c.set(x, 105, z, z == 111 || z == 113 ? OsmaraBlocks.FORT_CONCRETE_STAINED : OsmaraBlocks.DECK_PLATE);
			}
		}

		// Teeth of concrete that keep wagons on the road.
		int[][] teeth = {{373, 107}, {371, 109}, {373, 104}, {374, 118}, {377, 120}, {380, 120}, {371, 122}};

		for (int[] t : teeth) {
			int y = c.top(t[0], t[1], 110) + 1;
			c.fill(t[0], y - 1, t[1], t[0], y, t[1], OsmaraBlocks.FORT_CONCRETE);
			c.set(t[0], y + 1, t[1], OsmaraBlocks.FORT.wall);
		}
	}

	// --- The wreck ------------------------------------------------------------------------------------

	/** The axis of the wreck at a z: it slid up the hill and buried its nose there; its stern stands in the air. */
	private static double axis(double z) {
		return 110.6 + (z - 58.0) * 0.5;
	}

	private static double radius(double z) {
		return z < 64 ? 3.2 + (z - 57.0) * 0.23 : 4.8;
	}

	static void wreck(Canvas c) {
		double cx = 369.5;
		Paint rock = Works.rock(8);

		// The crag its stern lies on.
		for (int x = 363; x <= 377; x++) {
			for (int z = 68; z <= 85; z++) {
				double d = Math.hypot((x + 0.5 - cx - 0.4) / 5.6, (z + 0.5 - 77.0) / 7.4);
				double h = 103.0 + 11.5 * (1.0 - d * d) + Works.noise(x * 0.23, 2.0, z * 0.23) * 3.2;

				for (int y = c.land(x, z); y <= h; y++) {
					c.set(x, y, z, y > h - 1.0 && Works.noise(x * 0.2, 7.0, z * 0.2) > 0.05 ? OsmaraBlocks.SALT_TURF.state() : rock.at(x, y, z));
				}
			}
		}

		Paint skin = (x, y, z) -> {
			float r = Noise.hash(x, y, z, 55);
			double band = (x - cx) * 0.2 + z;

			if (Math.floorMod((int) Math.floor(band), 11) == 3) {
				return OsmaraBlocks.HULL_TEAL.state();
			}

			return (r < 0.52F ? OsmaraBlocks.HULL_WHITE : r < 0.8F ? OsmaraBlocks.HULL_GREY : OsmaraBlocks.HULL_RUST).state();
		};

		for (int z = 57; z <= 85; z++) {
			double cy = axis(z + 0.5);
			double r = radius(z + 0.5);
			int floor = (int) Math.floor((cy - 3.4) * 2.0);

			for (int x = 363; x <= 376; x++) {
				for (int y = (int) (cy - r - 1); y <= cy + r + 1; y++) {
					double d = Math.hypot(x + 0.5 - cx, (y + 0.5 - cy) * 1.05);

					if (d > r) {
						continue;
					}

					boolean torn = z >= 83 && Noise.hash(x, y / 2, 3, 57) < 0.36F * (z - 82) && y > cy - 2.0;
					boolean hole = Works.noise(x * 0.27 + 3.0, y * 0.27, z * 0.27) > 0.4 && y > cy - 2.5;

					if (d > r - 1.0) {
						// (Buried plates stay as the land is.)
						if (!torn && !hole && (y > c.land(x, z) || d > r - 0.95)) {
							c.set(x, y, z, skin.at(x, y, z));
						} else {
							c.air(x, y, z);
						}
					} else if (y * 2 < floor) {
						c.set(x, y, z, OsmaraBlocks.HULL_GREY);
					} else if (d > r - 1.7 && Math.floorMod(z, 5) == 2 && y > cy - 2.6) {
						c.set(x, y, z, OsmaraBlocks.STEEL.full());
					} else {
						c.air(x, y, z);
					}
				}
			}

			// The deck, climbing half a block with every cell.
			for (int x = 367; x <= 371; x++) {
				int y = Math.floorDiv(floor, 2);
				c.set(x, y, z, Math.floorMod(floor, 2) == 1 ? OsmaraBlocks.STEEL.slab() : Blocks.AIR.defaultBlockState());
				c.set(x, y - 1, z, Noise.hash(x, 0, z, 9) < 0.14F ? OsmaraBlocks.GRATING : OsmaraBlocks.DECK_PLATE);
			}
		}

		// Its nose is shut by the hill; a tear in its side lets one in, over plates that fell out of it.
		for (int z = 64; z <= 67; z++) {
			int y = (int) Math.floor(axis(z + 0.5) - 3.4);

			for (int k = 0; k < 3; k++) {
				c.air(373, y + k, z);
				c.air(374, y + k, z);
				c.air(372, y + k, z);
			}

			c.set(372, y - 1, z, OsmaraBlocks.DECK_PLATE);
		}

		for (int k = 0; k < 6; k++) {
			for (int z = 65; z <= 66; z++) {
				int x = 373 + k;
				int feet = 110 - k;
				int land = c.land(x, z);

				if (feet - 1 > land) {
					c.set(x, feet - 1, z, k % 2 == 0 ? OsmaraBlocks.STEEL.stairs(Direction.WEST) : OsmaraBlocks.STEEL.stairs(Direction.WEST));
					c.fill(x, land + 1, z, x, feet - 2, z, rock);
				}

				c.clear(x, feet, z, x, feet + 2, z);
			}
		}

		// The open stern: a platform where somebody sat and counted the guards.
		c.fill(366, 120, 84, 372, 120, 85, OsmaraBlocks.DECK_PLATE);
		c.fill(367, 119, 83, 371, 119, 83, OsmaraBlocks.DECK_PLATE);
		c.clear(367, 120, 83, 371, 123, 83);
		c.clear(367, 121, 84, 371, 123, 85);
		c.set(366, 121, 85, OsmaraBlocks.HULL_RUST);
		c.set(372, 121, 85, OsmaraBlocks.HULL_GREY);
		c.set(366, 122, 85, OsmaraBlocks.HULL_WHITE);
		// Up on its back: a nest of plates behind a torn sheet, from which one sees over crane and wall.
		c.fill(371, 120, 84, 371, 128, 84, OsmaraBlocks.STEEL.full());
		c.clear(370, 121, 83, 370, 131, 84);
		c.fill(366, 128, 79, 371, 128, 84, OsmaraBlocks.DECK_PLATE);
		c.clear(367, 129, 79, 371, 132, 84);
		c.air(370, 128, 84);
		Building.ladder(c, 370, 121, 84, Direction.WEST, 128);

		for (int z = 79; z <= 84; z++) {
			c.set(372, 128, z, OsmaraBlocks.HULL_GREY);
			c.set(372, 129, z, z == 79 ? OsmaraBlocks.HULL_RUST.state() : Blocks.AIR.defaultBlockState());
			c.set(365, 128, z, OsmaraBlocks.HULL_WHITE);
		}

		for (int x = 367; x <= 371; x++) {
			c.set(x, 129, 85, x == 368 ? OsmaraBlocks.HULL_GREY.state() : OsmaraBlocks.STEEL.slab());
		}

		// Its tail fin still stands: rungs lead up to a lookout across its top.
		for (int y = 128; y <= 134; y++) {
			for (int z = 75 + (y - 128) / 2; z <= 83 + (y - 128) / 3; z++) {
				if (Noise.hash(368, y, z, 58) > 0.06F || z > 79) {
					c.set(368, y, z, skin.at(368, y, z));
				}
			}
		}

		c.fill(367, 134, 80, 372, 134, 85, OsmaraBlocks.DECK_PLATE);
		c.set(372, 134, 85, OsmaraBlocks.GRATING);
		c.set(370, 134, 80, OsmaraBlocks.GRATING);
		c.fill(369, 133, 82, 370, 133, 82, OsmaraBlocks.STEEL.full());
		c.set(371, 133, 82, OsmaraBlocks.STEEL.stairs(Direction.WEST, true));
		c.fill(367, 135, 79, 367, 135, 80, OsmaraBlocks.HULL_TEAL);
		c.fill(368, 135, 79, 368, 136, 79, OsmaraBlocks.HULL_WHITE);
		c.air(367, 134, 82);
		Building.ladder(c, 367, 129, 82, Direction.WEST, 134);
		c.prop("cushions", 370.3, 135, 84.3, 0, 2);
		c.prop("crate_small", 368.6, 135, 80.6, 10, 2);
		c.prop("tarp_heap", 370.4, 129, 80.6, 90, 1);
		c.prop("engine_nacelle", 361.6, c.ground(361.6, 95.4), 95.4, 38, 1);
		c.prop("bedroll", 367.8, 120, 83.4, 90, 0);
		c.prop("lantern_off", 367.6, 121, 84.4, 30, 0);
		c.prop("crate_small", 367.5, 121, 85.3, 10, 1);
		c.prop("cups", 367.5, 121.45, 85.3, 0, 1);
		c.prop("scrap_heap", 369.4, 107.6, 60.5, 0, 6);
		c.prop("crate_metal", 368.0, 109.6, 64.4, 30, 2);
		c.prop("scrap_big", 376.0, c.ground(376, 70), 70.6, 40, 3);
		c.prop("chain_hung", 370.4, 118.4, 76.5, 0, 1);
		c.prop("scrap_heap", 379.0, c.ground(379, 63), 63.0, 40, 8);
		c.prop("hull_segment", 378.5, c.ground(378, 75), 75.5, 70, 1);
	}

	/** Grass, stones and old things between the fort and the wreck. */
	static void wild(Canvas c) {
		for (int x = 362; x <= 383; x++) {
			for (int z = 57; z <= 140; z++) {
				float r = c.random(x, 1, z, 401);
				int y = c.top(x, z, 125);

				if (r < 0.03F && c.isAir(x, y + 1, z) && c.get(x, y, z) == OsmaraBlocks.SALT_TURF.state()) {
					String[] ids = {"tuft", "tuft", "tuft", "tuft_flower", "shrub_dry", "rock_small", "lichen"};
					c.prop(ids[(int) (r / 0.03F * ids.length)], x + 0.5, y + 1, z + 0.5, r * 9000.0F);
				}
			}
		}
	}
}
