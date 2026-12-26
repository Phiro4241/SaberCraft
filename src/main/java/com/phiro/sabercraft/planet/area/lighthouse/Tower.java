package com.phiro.sabercraft.planet.area.lighthouse;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the lighthouse itself, round, three storeys and the lamp room on top. A shaft runs through
 * its middle from the lens down to a stone in the floor of the lowest room: light can fall through it.
 * Behind the lens a hatch leads down into a small round chamber that hangs outside under the gallery.
 */
final class Tower {
	/** The middle cell of the tower. */
	static final int CX = 472;
	static final int CZ = 226;
	static final double MX = CX + 0.5;
	static final double MZ = CZ + 0.5;
	/** The feet's height in each storey: round room, workshop, watch room, lamp room; the chamber behind the lens. */
	static final int ROOM = 113;
	static final int SHOP = 119;
	static final int WATCH = 125;
	static final int LAMP = 132;
	static final int BEHIND = 127;
	private static final double[] INNER = {6.4, 5.9, 5.4, 5.45};
	private static final Paint BASE = Canvas.worn(5101, 0.2F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.MASONRY, OsmaraBlocks.SHELFSTONE);
	private static final Paint WHITE = Canvas.worn(5102, 0.1F, OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.MASONRY, Blocks.END_STONE);
	private static final Paint BAND = Canvas.worn(5103, 0.16F, OsmaraBlocks.PLASTER_ROSE, OsmaraBlocks.PLASTER_SAND, OsmaraBlocks.MASONRY);
	private static final Paint STONE = Canvas.worn(5104, 0.15F, OsmaraBlocks.MASONRY, Blocks.END_STONE, OsmaraBlocks.SHELFSTONE);
	private static final Paint BOARDS = Canvas.worn(5105, 0.12F, OsmaraBlocks.DRIFTWOOD, Blocks.STRIPPED_CRIMSON_HYPHAE);
	private static final Style STYLE = Style.stone(OsmaraBlocks.ROOF_SEA, 5106).wood(OsmaraBlocks.DRIFTWOOD).stone(OsmaraBlocks.MASONRY);

	private Tower() {
	}

	static double r(int x, int z) {
		return Math.hypot(x - CX, z - CZ);
	}

	/** Degrees from the east, clockwise as seen from above (90: south). */
	static double angle(int x, int z) {
		return (Math.toDegrees(Math.atan2(z - CZ, x - CX)) + 360.0) % 360.0;
	}

	/** How thick the tower is at a height (to its outside). */
	private static double outer(int y) {
		return y < ROOM ? 8.3 : y < ROOM + 2 ? 7.9 : y < SHOP - 1 ? 7.5 : y < WATCH - 1 ? 7.1 : y < LAMP - 3 ? 6.7 : y < LAMP - 2 ? 7.1 : y < LAMP - 1 ? 7.9 : 8.9;
	}

	static void build(Canvas c) {
		shell(c);
		stairs(c);
		chamber(c);
		lampRoom(c);
		openings(c);
	}

	private static void shell(Canvas c) {
		int reach = 10;

		for (int x = CX - reach; x <= CX + reach; x++) {
			for (int z = CZ - reach; z <= CZ + reach; z++) {
				double r = r(x, z);

				if (r <= 8.3) {
					c.set(x, ROOM - 1, z, r > 6.4 ? BASE.at(x, ROOM - 1, z) : floor(x, ROOM - 1, z));
					c.set(x, ROOM - 2, z, BASE.at(x, ROOM - 2, z));
					c.down(x, ROOM - 3, z, BASE);
				}

				for (int y = ROOM; y < LAMP; y++) {
					double inner = INNER[y < SHOP ? 0 : y < WATCH ? 1 : 2];
					boolean ceiling = y == SHOP - 1 || y == WATCH - 1 || y == LAMP - 1;

					if (r <= inner) {
						if (!ceiling) {
							c.air(x, y, z);
						} else if (r <= 1.5) {
							// The light's shaft.
							c.air(x, y, z);
						} else {
							c.set(x, y, z, r < 2.3 ? OsmaraBlocks.MASONRY.full() : BOARDS.at(x, y, z));
						}
					} else if (r <= outer(y)) {
						c.set(x, y, z, y < ROOM + 2 ? BASE.at(x, y, z) : y >= LAMP - 3 ? STONE.at(x, y, z) : y >= 120 && y <= 124 ? BAND.at(x, y, z) : WHITE.at(x, y, z));
					}
				}
			}
		}

		// Beams under the ceilings, across the shaft's rim.
		for (int y : new int[] {SHOP - 2, WATCH - 2}) {
			double inner = INNER[y < SHOP ? 0 : 1];

			for (int i = -7; i <= 7; i++) {
				for (int s = -1; s <= 1; s += 2) {
					if (Math.hypot(i, 2 * s) <= inner + 0.4) {
						c.set(CX + 2 * s, y, CZ + i, Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z));
					}
				}
			}
		}
	}

	private static BlockState floor(int x, int y, int z) {
		double r = r(x, z);
		// Round the stone in the middle a ring of tiles, flags beyond it; a strip of boards leads from the door (one hears where one walks).
		return r < 2.6 ? OsmaraBlocks.TILES_FLOOR.state() : Math.abs(z - CZ) < 1 && x < CX ? OsmaraBlocks.DRIFTWOOD.full()
				: Noise.hash(x, y, z, 511) < 0.75 ? OsmaraBlocks.MASONRY.full() : Blocks.END_STONE.defaultBlockState();
	}

	/**
	 * A stair along the inside of the wall, two cells wide, from the feet's height {@code y0} up to {@code y1}, from the angle
	 * {@code a0} on over {@code span} degrees; it opens the ceiling where a head needs it.
	 */
	private static void wallStair(Canvas c, double rIn, double rOut, int y0, int y1, double a0, double span) {
		int halves = (y1 - y0) * 2;

		for (int x = CX - 8; x <= CX + 8; x++) {
			for (int z = CZ - 8; z <= CZ + 8; z++) {
				double r = r(x, z);

				if (r < rIn || r > rOut) {
					continue;
				}

				double t = (angle(x, z) - a0 + 720.0) % 360.0 / span;

				if (t >= 1.0) {
					continue;
				}

				int half = Math.min(halves, (int) (t * halves) + 1);
				// The step's cell and whether it fills its lower half only.
				int cell = y0 + (half - 1) / 2;
				boolean low = half % 2 == 1;
				c.clear(x, cell + 1, z, x, Math.min(y1 + 2, cell + 3), z);
				c.set(x, cell, z, low ? OsmaraBlocks.MASONRY.slab() : OsmaraBlocks.MASONRY.full());

				if (cell - 1 >= y0 && c.open(x, cell - 1, z)) {
					c.set(x, cell - 1, z, cell - 1 == y0 || r > rOut - 1.0 ? OsmaraBlocks.MASONRY.full() : OsmaraBlocks.MASONRY.topSlab());
				}
			}
		}
	}

	private static void stairs(Canvas c) {
		wallStair(c, 4.3, 6.4, ROOM, SHOP, 205, 165);
		wallStair(c, 3.9, 5.9, SHOP, WATCH, 118, 170);
		// To the lamp room it is steep: a ship's stair along the south side.
		int z = CZ + 4;

		for (int i = 0; i < 7; i++) {
			int x = CX - 3 + i;
			int y = WATCH + i;
			c.clear(x, y, z, x, Math.min(LAMP + 2, y + 3), z);
			c.set(x, y, z, OsmaraBlocks.DRIFTWOOD.stairs(Direction.EAST));

			if (i > 0) {
				c.set(x, y - 1, z, OsmaraBlocks.DRIFTWOOD.stairs(Direction.WEST, true));
			}
		}

		// Rails: round the shaft and round the stairs' openings.
		BlockState rail = OsmaraBlocks.DRIFTWOOD.fence.defaultBlockState();

		for (int storey = 1; storey <= 2; storey++) {
			int feet = storey == 1 ? SHOP : WATCH;

			for (int x = CX - 3; x <= CX + 3; x++) {
				for (int zz = CZ - 3; zz <= CZ + 3; zz++) {
					double r = r(x, zz);

					if (r > 1.5 && r < 2.4) {
						c.set(x, feet, zz, rail);
					}
				}
			}
		}

		for (int x = CX - 7; x <= CX + 7; x++) {
			for (int zz = CZ - 7; zz <= CZ + 7; zz++) {
				double r = r(x, zz);

				if (r > 3.3 && r < 4.3 && c.isAir(x, SHOP, zz) && !c.open(x, SHOP - 1, zz) && beside(c, x, SHOP - 1, zz, 4.3, 6.4) && angle(x, zz) > 270 && angle(x, zz) < 352) {
					c.set(x, SHOP, zz, rail);
				}

				if (r > 2.9 && r < 3.9 && c.isAir(x, WATCH, zz) && !c.open(x, WATCH - 1, zz) && beside(c, x, WATCH - 1, zz, 3.9, 5.9) && angle(x, zz) > 180 && angle(x, zz) < 270) {
					c.set(x, WATCH, zz, rail);
				}
			}
		}
	}

	/** Whether a hole in the floor lies next to a cell. */
	private static boolean beside(Canvas c, int x, int y, int z, double from, double to) {
		for (Direction d : Direction.Plane.HORIZONTAL) {
			int px = x + d.getStepX();
			int pz = z + d.getStepZ();

			if (r(px, pz) >= from && r(px, pz) <= to && c.open(px, y, pz)) {
				return true;
			}
		}

		return false;
	}

	/** The round chamber under the gallery's east side, and the closed ladder shaft that leads to it from behind the lens. */
	private static void chamber(Canvas c) {
		double cx = CX + 10.0;

		for (int x = CX + 5; x <= CX + 14; x++) {
			for (int z = CZ - 4; z <= CZ + 4; z++) {
				double r = Math.hypot(x - cx, z - CZ);

				for (int y = BEHIND - 6; y <= BEHIND + 4; y++) {
					// Below it a pointed corbel that runs into the tower's wall; above it a small roof.
					double most = y < BEHIND - 1 ? 3.6 - (BEHIND - 1 - y) * 0.62 : y <= BEHIND + 3 ? 3.6 : 2.9;

					if (y < BEHIND - 1) {
						most = Math.hypot(x - cx + (BEHIND - 1 - y) * 0.75, z - CZ) <= most ? 99 : -1;

						if (most > 0 && r(x, z) > INNER[2]) {
							c.set(x, y, z, STONE.at(x, y, z));
						}

						continue;
					}

					if (r > most || r(x, z) <= INNER[2] && r > 2.5) {
						continue;
					}

					boolean inside = r <= 2.5 && y >= BEHIND && y < BEHIND + 3;

					if (inside) {
						c.air(x, y, z);
					} else if (y == BEHIND + 4) {
						c.set(x, y, z, r(x, z) > 8.9 ? OsmaraBlocks.ROOF_SEA.slab() : STONE.at(x, y, z));
					} else {
						c.set(x, y, z, y == BEHIND - 1 && r <= 2.5 ? BOARDS.at(x, y, z) : y == BEHIND + 3 ? r <= 2.5 ? OsmaraBlocks.DRIFTWOOD.full() : OsmaraBlocks.ROOF_SEA.full() : WHITE.at(x, y, z));
					}
				}
			}
		}

		// Its eaves, half a block wide.
		for (int x = CX + 8; x <= CX + 15; x++) {
			for (int z = CZ - 5; z <= CZ + 5; z++) {
				double r = Math.hypot(x - cx, z - CZ);

				if (r > 3.6 && r <= 4.5 && r(x, z) > 8.9 && c.isAir(x, BEHIND + 3, z)) {
					c.set(x, BEHIND + 3, z, OsmaraBlocks.ROOF_SEA.slab());
				}
			}
		}

		// The shaft beside the watch room, closed with boards.
		int sx = CX + 5;
		c.fill(sx - 1, WATCH, CZ - 1, sx, LAMP - 1, CZ + 1, OsmaraBlocks.DRIFTWOOD);
		c.fill(sx, BEHIND, CZ, sx, LAMP - 1, CZ, Blocks.AIR);
		c.set(sx, BEHIND - 1, CZ, OsmaraBlocks.DRIFTWOOD.full());
		Climb.hold(c, sx, BEHIND, CZ, LAMP - 1);
		c.clear(sx + 1, BEHIND, CZ, sx + 3, BEHIND + 1, CZ);
		c.set(sx + 1, BEHIND + 2, CZ, Blocks.STRIPPED_CRIMSON_STEM);
		c.set(sx + 2, BEHIND + 2, CZ, Blocks.STRIPPED_CRIMSON_STEM);
		c.fill(sx + 1, BEHIND - 1, CZ, sx + 2, BEHIND - 1, CZ, OsmaraBlocks.DRIFTWOOD);
	}

	private static void lampRoom(Canvas c) {
		BlockState glass = Blocks.GLASS.defaultBlockState();

		for (int x = CX - 10; x <= CX + 10; x++) {
			for (int z = CZ - 10; z <= CZ + 10; z++) {
				double r = r(x, z);
				double a = angle(x, z);
				boolean back = a < 34 || a > 326;

				if (r <= INNER[3]) {
					c.clear(x, LAMP, z, x, LAMP + 6, z);

					if (r > 1.5 && c.get(x, LAMP - 1, z).is(Blocks.CRIMSON_PLANKS) | c.get(x, LAMP - 1, z).is(Blocks.STRIPPED_CRIMSON_HYPHAE)) {
						c.set(x, LAMP - 1, z, r < 2.3 ? OsmaraBlocks.GRATING.state() : OsmaraBlocks.DECK_PLATE.state());
					}
				} else if (r <= 6.4) {
					// (No rib in the west: there the light goes out, through one wide window.)
					boolean rib = Math.abs((a + 11.25) % 22.5 - 11.25) < 4.2 && Math.abs(a - 180.0) > 10.0;
					c.set(x, LAMP, z, STONE.at(x, LAMP, z));

					for (int y = LAMP + 1; y <= LAMP + 5; y++) {
						c.set(x, y, z, back ? y == LAMP + 5 ? STONE.at(x, y, z) : WHITE.at(x, y, z) : rib ? OsmaraBlocks.STEEL.full() : glass);
					}

					c.set(x, LAMP + 6, z, OsmaraBlocks.STEEL.full());
				} else if (r <= 8.9) {
					// The gallery round it.
					c.clear(x, LAMP, z, x, LAMP + 3, z);
					c.set(x, LAMP - 1, z, r > 8.0 ? OsmaraBlocks.MASONRY.full() : Noise.hash(x, 1, z, 512) < 0.12 ? OsmaraBlocks.GRATING.state() : OsmaraBlocks.DECK_PLATE.state());

					if (r > 8.0) {
						c.set(x, LAMP, z, OsmaraBlocks.QUAY.fence);

						// Knobs under its rim.
						if (c.isAir(x, LAMP - 2, z) && Noise.hash(x, 2, z, 513) < 0.4) {
							c.set(x, LAMP - 2, z, OsmaraBlocks.MASONRY.wall);
						}
					}
				}
			}
		}

		// (The opening of the ship's stair stays open.)
		c.clear(CX, LAMP - 1, CZ + 4, CX + 2, LAMP - 1, CZ + 4);
		c.set(CX + 2, LAMP - 2, CZ + 4, OsmaraBlocks.DRIFTWOOD.stairs(Direction.EAST));
		c.set(CX + 3, LAMP - 1, CZ + 4, OsmaraBlocks.DRIFTWOOD.stairs(Direction.EAST));
		c.fill(CX, LAMP, CZ + 3, CX + 2, LAMP, CZ + 3, OsmaraBlocks.QUAY.fence);
		c.set(CX - 1, LAMP, CZ + 4, OsmaraBlocks.QUAY.fence);
		// The lens stands on thick glass over the shaft.
		c.fill(CX - 1, LAMP - 1, CZ - 1, CX + 1, LAMP - 1, CZ + 1, Blocks.GLASS);
		// The hatch behind the mirrors.
		c.air(CX + 5, LAMP - 1, CZ);
		Climb.hold(c, CX + 5, LAMP - 1, CZ, LAMP - 1);
		int top = Building.cone(c, MX, LAMP + 7, MZ, 6.4, 7, STYLE.gable().over(1));
		c.prop("weather_vane", MX, top + 1, MZ, 40, 0);

		// Inside, the roof is a dome of ribs.
		for (int x = CX - 5; x <= CX + 5; x++) {
			for (int z = CZ - 5; z <= CZ + 5; z++) {
				if (r(x, z) <= INNER[3] && c.isAir(x, LAMP + 6, z) && (x == CX || z == CZ)) {
					c.set(x, LAMP + 6, z, Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState().setValue(BlockStateProperties.AXIS, x == CX ? Direction.Axis.Z : Direction.Axis.X));
				}
			}
		}

		// The door to the gallery: west, a little south of the lens' ray.
		door(c, 202, LAMP);
	}

	/** A doorway through a round wall at an angle: 1 wide, 2 high, all the way through; a door leaf stands open inside. */
	private static void door(Canvas c, double angle, int feet) {
		double cos = Math.cos(Math.toRadians(angle));
		double sin = Math.sin(Math.toRadians(angle));

		for (double r = 5.0; r <= 7.6; r += 0.2) {
			int x = (int) Math.floor(MX + cos * r);
			int z = (int) Math.floor(MZ + sin * r);
			c.clear(x, feet, z, x, feet + 1, z);
		}
	}

	private static void openings(Canvas c) {
		// The house door, west: a stone arch, two steps.
		int x = CX - 7;
		c.clear(x - 1, ROOM, CZ, CX - 5, ROOM + 1, CZ);

		for (int i = x - 1; i <= x; i++) {
			c.set(i, ROOM + 2, CZ, OsmaraBlocks.MASONRY.full());
		}

		c.set(x, ROOM, CZ, OsmaraBlocks.DRIFTWOOD.door(Direction.EAST, false, true));
		c.set(x, ROOM + 1, CZ, OsmaraBlocks.DRIFTWOOD.door(Direction.EAST, true, true));
		c.overlay("light.door.shut", () -> {
			c.set(x, ROOM, CZ, OsmaraBlocks.DRIFTWOOD.door(Direction.EAST, false, false));
			c.set(x, ROOM + 1, CZ, OsmaraBlocks.DRIFTWOOD.door(Direction.EAST, true, false));
		});

		for (int s = -1; s <= 1; s += 2) {
			c.fill(x - 1, ROOM, CZ + s, x - 1, ROOM + 2, CZ + s, OsmaraBlocks.QUAY.full());
		}

		c.fill(x - 1, ROOM + 3, CZ - 1, x - 1, ROOM + 3, CZ + 1, OsmaraBlocks.QUAY.full());
		c.fill(x - 2, ROOM + 3, CZ - 1, x - 2, ROOM + 3, CZ + 1, OsmaraBlocks.ROOF_SEA.stairs(Direction.EAST));
		c.fill(x - 2, ROOM - 1, CZ - 1, x - 2, ROOM - 1, CZ + 1, OsmaraBlocks.MASONRY.full());
		c.fill(x - 3, ROOM - 1, CZ - 1, x - 3, ROOM - 1, CZ + 1, OsmaraBlocks.MASONRY.stairs(Direction.EAST));

		// Windows, none over the other: deep, each a slot one or two high.
		hole(c, 85, ROOM + 1, 2, 1);
		hole(c, 95, ROOM + 1, 2, 1);
		hole(c, 131, ROOM + 1, 2, 1);
		hole(c, 139, ROOM + 1, 2, 1);
		hole(c, 48, ROOM + 1, 1, 0);
		hole(c, 236, ROOM + 1, 1, 0);
		hole(c, 0, ROOM + 2, 1, 0);
		hole(c, 200, SHOP + 1, 2, 0);
		hole(c, 330, SHOP + 1, 2, 1);
		hole(c, 70, SHOP + 1, 2, 1);
		hole(c, 262, SHOP + 4, 1, 0);
		hole(c, 160, SHOP + 2, 1, 0);
		hole(c, 100, WATCH + 1, 2, 0);
		hole(c, 180, WATCH + 1, 2, 1);
		hole(c, 300, WATCH + 1, 2, 0);
		// The chamber looks out to the open sea.
		c.fill(CX + 13, BEHIND + 1, CZ, CX + 13, BEHIND + 1, CZ, Blocks.GLASS_PANE);
		c.fill(CX + 10, BEHIND + 1, CZ + 3, CX + 10, BEHIND + 1, CZ + 3, Blocks.GLASS_PANE);
	}

	/** A window through the round wall: the pane sits in the middle of it, a sill inside, a shutter beside it outside. */
	private static void hole(Canvas c, double angle, int y, int high, int shutter) {
		double cos = Math.cos(Math.toRadians(angle));
		double sin = Math.sin(Math.toRadians(angle));
		double inner = INNER[y < SHOP ? 0 : y < WATCH ? 1 : 2];
		int px = Integer.MIN_VALUE;
		int pz = 0;

		for (double r = inner - 0.3; r <= outer(y) + 0.6; r += 0.15) {
			int x = (int) Math.floor(MX + cos * r);
			int z = (int) Math.floor(MZ + sin * r);

			for (int h = 0; h < high; h++) {
				if (!c.open(x, y + h, z)) {
					boolean first = px == Integer.MIN_VALUE || px == x && pz == z;
					c.set(x, y + h, z, first ? Blocks.GLASS_PANE.defaultBlockState() : Blocks.AIR.defaultBlockState());

					if (h == high - 1 && first) {
						px = x;
						pz = z;
					}
				}
			}
		}

		if (shutter > 0 && px != Integer.MIN_VALUE) {
			Direction out = Math.abs(cos) > Math.abs(sin) ? cos > 0 ? Direction.EAST : Direction.WEST : sin > 0 ? Direction.SOUTH : Direction.NORTH;
			int ox = (int) Math.floor(MX + cos * (outer(y) + 0.7));
			int oz = (int) Math.floor(MZ + sin * (outer(y) + 0.7));

			// (Only where there is a wall it is made fast to.)
			if (c.isAir(ox, y - 1, oz) && !c.open(ox - out.getStepX(), y - 1, oz - out.getStepZ())) {
				c.set(ox, y - 1, oz, Building.shutter(OsmaraBlocks.DRIFTWOOD, out, false, true));
			}
		}
	}
}
