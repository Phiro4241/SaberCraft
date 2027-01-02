package com.phiro.sabercraft.planet.area.town;

import static com.phiro.sabercraft.planet.area.town.TownKit.G;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Building.Style;
import com.phiro.sabercraft.planet.Building.Window;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Phase 34: the bell tower: an old stone shaft with a stair along its wall, the ringer's home in a ship's cabin that sits on it, the open bell chamber, and over it a
 * ship's bow set on end.
 */
final class TownTower {
	private static final double CX = 260.5;
	private static final double CZ = 250.5;
	private static final int FOOT = TownGround.SQUARE;
	/** The feet's height in the ringer's home and at the bell. */
	static final int HOME = FOOT + 18;
	static final int BELL = HOME + 4;
	private static final int EAVES = BELL + 7;
	private static final double SPIRE = 17.0;

	private TownTower() {
	}

	/** Distance in an octagon. */
	private static double oct(int x, int z) {
		double dx = Math.abs(x + 0.5 - CX);
		double dz = Math.abs(z + 0.5 - CZ);
		return Math.max(Math.max(dx, dz), (dx + dz) * 0.72);
	}

	private static void ring(Canvas c, double in, double out, int y0, int y1, Paint paint) {
		for (int x = 252; x <= 269; x++) {
			for (int z = 242; z <= 259; z++) {
				double d = oct(x, z);

				if (d > in && d <= out) {
					for (int y = y0; y <= y1; y++) {
						BlockState state = paint.at(x, y, z);

						if (state != null) {
							c.set(x, y, z, state);
						}
					}
				}
			}
		}
	}

	private static BlockState masonry(int x, int y, int z) {
		if ((y - FOOT) % 9 == 8) {
			return OsmaraBlocks.QUAY.full();
		}

		if (y < FOOT + 3) {
			return TownGround.OLD_WALLS.at(x, y, z);
		}

		// Plates from a hull where the stone broke out.
		if (Math.hypot((x + z) * 0.7 - 358.5, y - 97.5) < 2.6 && z > 250 || Math.hypot((x - z) * 0.7 - 11.0, y - 92.5) < 2.0) {
			return Noise.hash(x, y, z, 3) < 0.4F ? OsmaraBlocks.HULL_RUST.state() : OsmaraBlocks.HULL_TEAL.state();
		}

		return TownGround.WALLS.at(x, y, z);
	}

	static void build(Canvas c) {
		Style stone = Style.stone(OsmaraBlocks.ROOF_SEA, 71);
		// The hill is cut away round its foot.
		TownKit.open(c, 254, FOOT + 5, 244, 266, 256);

		for (int x = 252; x <= 269; x++) {
			for (int z = 242; z <= 259; z++) {
				if (oct(x, z) <= 6.2) {
					c.down(x, FOOT - 2, z, TownGround.OLD_WALLS);

					if (oct(x, z) <= 5.1) {
						c.set(x, FOOT - 1, z, OsmaraBlocks.TILES_FLOOR);
						c.clear(x, FOOT, z, x, FOOT + 20, z);
					}
				}
			}
		}

		ring(c, 4.1, 5.1, FOOT, HOME - 2, TownTower::masonry);
		// A foot that slopes outwards.
		ring(c, 5.1, 6.1, FOOT - 1, FOOT, (x, y, z) -> c.open(x, y, z) || y < FOOT ? OsmaraBlocks.QUAY.full() : null);
		ring(c, 5.1, 6.1, FOOT + 1, FOOT + 1, (x, y, z) -> c.open(x, y, z) ? OsmaraBlocks.QUAY.stairs(towards(x, z)) : null);
		stair(c);
		Building.door(c, Building.Door.ARCH, 265, FOOT, 250, Direction.EAST, stone, 1);
		// (No door: the ringer has never locked anything.)
		c.clear(265, FOOT, 250, 265, FOOT + 1, 250);
		c.prop("door_cords", 265.5, FOOT, 250.5, -90, 5);
		c.clear(266, FOOT, 249, 267, FOOT + 2, 251);
		windows(c, stone);
		home(c);
		chamber(c);
		spire(c);
		around(c);
		c.zone("in.tower", 255.4, FOOT, 245.4, 265.6, HOME - 1, 255.6, true);
		c.zone("in.tower.home", 254, HOME, 244, 267, BELL - 1, 257, true);
	}

	/** The side of the tower's middle seen from a cell. */
	private static Direction towards(int x, int z) {
		double dx = CX - x - 0.5;
		double dz = CZ - z - 0.5;
		return Math.abs(dx) > Math.abs(dz) ? dx > 0 ? Direction.EAST : Direction.WEST : dz > 0 ? Direction.SOUTH : Direction.NORTH;
	}

	/** The stair along the wall, two wide, half a block a step; in its middle the shaft stays open for the ropes. */
	private static void stair(Canvas c) {
		int rise = 9;

		for (int x = 256; x <= 264; x++) {
			for (int z = 246; z <= 254; z++) {
				double d = oct(x, z);

				// (A low wall along the open side, so that nobody who runs up falls down the shaft; its middle stays free for the ropes.)
				boolean edge = d < 1.9 && d > 0.6;

				if (d > 4.1 || d < 1.9 && !edge) {
					continue;
				}

				double turn = (Math.atan2(z + 0.5 - CZ, x + 0.5 - CX) / (Math.PI * 2.0) - 0.1 + 2.0) % 1.0;

				for (int k = 0; k < 3; k++) {
					int half = (int) Math.floor((k + turn) * rise * 2.0) + 1;

					if (half > (HOME - FOOT) * 2) {
						continue;
					}

					// (Where the floor above opens nobody may have to step up with the head still under its edge.)
					if (k == 1 && turn > 0.68 && turn < 0.75) {
						half = turn < 0.71 ? 30 : 31;
					}

					int y = FOOT + (half - 1) / 2;

					if (edge) {
						if (half > 4) {
							c.set(x, y, z, OsmaraBlocks.MASONRY.block.defaultBlockState());
							c.set(x, y + 1, z, OsmaraBlocks.MASONRY.block.defaultBlockState());

							if (half % 2 == 0) {
								c.set(x, y + 2, z, OsmaraBlocks.MASONRY.slab());
							}
						}

						continue;
					}

					c.set(x, y, z, half % 2 == 1 ? OsmaraBlocks.MASONRY.slab() : OsmaraBlocks.MASONRY.topSlab());
				}
			}
		}

		// The shaft: crates of a hoist at the bottom, lanterns and ropes in the air.
		c.prop("crate_stack", CX - 0.6, FOOT, CZ + 0.3, 30, 1);
		c.prop("rope_coil", CX + 0.9, FOOT, CZ - 0.8, 0, 2);
		Building.lamp(c, "lantern", CX + 1.2, FOOT, CZ + 0.9, 40, 1);

		for (int i = 0; i < 3; i++) {
			Building.light(c, CX, FOOT + 5 + i * 5, CZ, 11);
		}

		// Lamps on the outer wall, a quarter turn from one to the next, each at a hand's height above its step.
		Building.lamp(c, "lamp_wall", CX + 1.0, FOOT + 4, CZ + 4.0, 180, 0);
		Building.lamp(c, "lamp_wall", CX - 4.0, FOOT + 6, CZ + 1.0, -90, 1);
		Building.lamp(c, "lamp_wall", CX - 1.0, FOOT + 8, CZ - 4.0, 0, 0);
		Building.lamp(c, "lamp_wall", CX + 4.0, FOOT + 10, CZ - 1.0, 90, 1);
		Building.lamp(c, "lamp_wall", CX + 1.0, FOOT + 13, CZ + 4.0, 180, 1);
		Building.lamp(c, "lamp_wall", CX - 4.0, FOOT + 15, CZ + 1.0, -90, 0);

		Building.lamp(c, "lantern_hung", CX + 0.5, HOME - 3, CZ + 0.5, 0, 0);
		Building.span(c, "span_rope", CX, FOOT + 1.2, CZ, CX + 0.12, FOOT + 8, CZ, 1);
		Building.span(c, "span_rope", CX + 0.12, FOOT + 8, CZ, CX, HOME - 1.2, CZ, 1);
	}

	private static void windows(Canvas c, Style s) {
		Building.window(c, Window.TALL, 260, FOOT + 9, 245, Direction.NORTH, s, 1);
		Building.window(c, Window.TALL, 255, FOOT + 6, 250, Direction.WEST, s, 2);
		Building.window(c, Window.TALL, 260, FOOT + 3, 255, Direction.SOUTH, s, 3);
		Building.window(c, Window.TALL, 265, FOOT + 11, 250, Direction.EAST, s, 4);
		Building.window(c, Window.TALL, 260, FOOT + 12, 255, Direction.SOUTH, s, 5);
		Building.window(c, Window.SMALL, 263, FOOT + 5, 246, Direction.NORTH, s, 6);
		// Old mooring rings high up: once the water stood there.
		TownKit.wall(c, "tide_mark", 266, FOOT + 6, 252, Direction.EAST, 1);
		TownKit.wall(c, "mooring_ring", 266, FOOT + 4, 248, Direction.EAST, 0);
		Building.run(c, "cable", 0, Direction.EAST, new int[] {266, FOOT + 3, 253}, new int[] {266, FOOT + 14, 253});
		Building.run(c, "pipe", 3, Direction.NORTH, new int[] {258, FOOT, 244}, new int[] {258, FOOT + 14, 244});
	}

	/** The ringer's home: a ship's deckhouse on brackets, two beds in it. One has been made for twenty-two years. */
	private static void home(Canvas c) {
		Style s = Style.boards(OsmaraBlocks.BOATWOOD, OsmaraBlocks.ROOF_SEA, 73);
		Paint planks = (x, y, z) -> y == HOME + 1 && Noise.hash(x, y, z, 5) < 0.2F ? OsmaraBlocks.DRIFTWOOD.full() : OsmaraBlocks.BOATWOOD.full();
		ring(c, 5.1, 6.2, HOME - 2, HOME - 2, (x, y, z) -> OsmaraBlocks.BOATWOOD.stairs(towards(x, z), true));
		ring(c, -1, 6.2, HOME - 1, HOME - 1, (x, y, z) -> OsmaraBlocks.DRIFTWOOD.full());
		ring(c, -1, 5.2, HOME, HOME + 2, (x, y, z) -> TownKit.AIR);
		ring(c, 5.2, 6.2, HOME, HOME + 2, (x, y, z) -> corner(x, z) ? TownKit.BEAM : planks.at(x, y, z));

		for (int x = 256; x <= 264; x++) {
			for (int z = 246; z <= 254; z++) {
				double d = oct(x, z);
				double turn = (Math.atan2(z + 0.5 - CZ, x + 0.5 - CX) / (Math.PI * 2.0) - 0.1 + 2.0) % 1.0;

				if (d <= 4.1 && d >= 1.9 && turn > 0.68) {
					c.air(x, HOME - 1, z);
					// (The last steps lie in the floor.)
					int half = (int) Math.floor((1 + turn) * 18.0) + 1;
					int y = FOOT + (half - 1) / 2;

					if (y == HOME - 1) {
						c.set(x, y, z, half % 2 == 1 ? OsmaraBlocks.MASONRY.slab() : OsmaraBlocks.MASONRY.topSlab());
					}
				} else if (d <= 4.1 && d >= 1.4 && turn > 0.6 && turn <= 0.68 && oct(x, z) > 1.9 && (x != 260 || z > 246)) {
					c.set(x, HOME, z, OsmaraBlocks.BOATWOOD.fence);
				} else if (d < 1.9 && d > 1.2 && x >= 261 && z < 251) {
					c.set(x, HOME, z, OsmaraBlocks.BOATWOOD.fence);
				}
			}
		}

		c.air(261, HOME - 1, 251);
		c.set(261, HOME - 1, 251, Building.shutter(OsmaraBlocks.DRIFTWOOD, Direction.EAST, true, true));
		Building.window(c, Window.WIDE, 254, HOME + 1, 251, Direction.WEST, s, 1);
		Building.window(c, Window.SHUTTERED, 260, HOME + 1, 256, Direction.SOUTH, s, 2);
		Building.window(c, Window.WIDE, 266, HOME + 1, 250, Direction.EAST, s, 3);
		Building.window(c, Window.PORTHOLE, 263, HOME + 1, 244, Direction.NORTH, s, 4);
		Building.window(c, Window.PORTHOLE, 258, HOME + 1, 244, Direction.NORTH, s, 5);
		// Two beds, a shelf between them, a picture of a boy.
		TownKit.bed(c, "bed_wood", 256, HOME, 248, Direction.WEST, 2, "tower.bed");
		TownKit.bed(c, "bed_child", 255, HOME, 252, Direction.WEST, 3, null);
		TownKit.against(c, "table_side", 255, HOME, 250, Direction.EAST, 0, 2);
		Building.lamp(c, "lamp_table", 255.35, HOME + 0.6, 250.4, 0, 1);
		TownKit.wall(c, "picture", 255, HOME + 1.2, 250, Direction.EAST, 4);
		c.prop("toy_boat", 257.0, HOME, 253.6, 40, 2);
		TownKit.against(c, "stove_small", 258, HOME, 255, Direction.NORTH, 0, 1);
		TownKit.wall(c, "shelf_crockery", 260, HOME + 0.2, 255, Direction.NORTH, 2);
		c.prop("table_round", 259.7, HOME, 253.6, 0, 1);
		c.prop("cups", 259.7, HOME + 0.77, 253.6, 60, 1);
		TownKit.seat(c, "chair_wood", 258.8, HOME, 253.3, -70, 1, null);
		c.prop("chair_wood", 260.7, HOME, 253.8, 100, 1);
		c.prop("rug_round", 259.3, HOME, 250.2, 0, 1);
		TownKit.against(c, "chest", 257, HOME, 246, Direction.SOUTH, 0.2, 0);
		TownKit.wall(c, "clock_wall", 264, HOME + 1.4, 254, Direction.WEST, 1);
		c.prop("fog_horn", 264.6, HOME, 253.2, -90, 2);
		Building.lamp(c, "lantern_hung", 259.5, HOME + 2, 248.8, 0, 1);
		Building.light(c, 261.5, HOME + 2, 252.5, 10);
		// How tall his son was, cut into the wood beside the ladder.
		c.prop("found_notch", 259.4, HOME + 1.78, 245.004, 0, 0);
		// Up to the bell.
		Building.ladder(c, 260, HOME, 245, Direction.SOUTH, BELL - 1);
		TownKit.mark(c, "tower.home", 258.6, HOME, 250.4, 90);
		TownKit.mark(c, "tower.ladder", 260.5, HOME, 246.6, 180);
		TownKit.mark(c, "tower.rope", 260.4, HOME, 251.8, -120);
	}

	private static boolean corner(int x, int z) {
		double a = Math.toDegrees(Math.atan2(z + 0.5 - CZ, x + 0.5 - CX)) + 360.0 + 22.5;
		double off = Math.abs((a % 45.0) - 0.0);
		return Math.min(off, 45.0 - off) < 6.5;
	}

	/** The open chamber: eight pillars, a low wall, the bell on two beams. */
	private static void chamber(Canvas c) {
		ring(c, -1, 6.2, BELL - 1, BELL - 1, (x, y, z) -> oct(x, z) > 5.2 ? OsmaraBlocks.QUAY.full() : (x + z) % 5 == 0 ? OsmaraBlocks.BOATWOOD.full() : OsmaraBlocks.DRIFTWOOD.full());
		ring(c, -1, 7.0, BELL, EAVES + 1, (x, y, z) -> TownKit.AIR);
		ring(c, 6.2, 7.2, BELL - 1, BELL - 1, (x, y, z) -> OsmaraBlocks.QUAY.stairs(towards(x, z), true));
		ring(c, 5.2, 6.2, BELL, BELL, (x, y, z) -> corner(x, z) || Noise.hash(x, y, z, 9) < 0.86F ? OsmaraBlocks.MASONRY.full() : OsmaraBlocks.MASONRY.slab());
		ring(c, 5.2, 6.2, BELL + 1, EAVES - 2, (x, y, z) -> corner(x, z) ? y == EAVES - 2 ? OsmaraBlocks.QUAY.full() : OsmaraBlocks.MASONRY.full() : null);
		ring(c, 5.2, 6.2, EAVES - 1, EAVES - 1, (x, y, z) -> OsmaraBlocks.QUAY.full());
		ring(c, 5.2, 6.2, EAVES - 2, EAVES - 2, (x, y, z) -> {
			if (corner(x, z)) {
				return null;
			}

			boolean beside = corner(x + 1, z) || corner(x - 1, z) || corner(x, z + 1) || corner(x, z - 1);
			return beside ? OsmaraBlocks.QUAY.topSlab() : null;
		});

		for (int x = 258; x <= 262; x += 4) {
			c.fill(x, BELL + 5, 245, x, BELL + 5, 255, Building.axis(TownKit.BEAM, Direction.Axis.Z));
			c.set(x, BELL + 4, 245, OsmaraBlocks.DRIFTWOOD.stairs(Direction.NORTH, true));
			c.set(x, BELL + 4, 255, OsmaraBlocks.DRIFTWOOD.stairs(Direction.SOUTH, true));
		}

		c.prop("bell_great", CX, BELL + 3.3, CZ, 0, 0);
		// (Its rope comes down to the ringer through a hole.)
		c.air(260, BELL - 1, 251);
		// The ladder comes up in the north.
		Building.ladder(c, 260, BELL - 1, 245, Direction.SOUTH, BELL - 1);
		c.set(259, BELL, 245, OsmaraBlocks.BOATWOOD.fence);
		c.set(261, BELL, 245, OsmaraBlocks.BOATWOOD.fence);
		c.prop("bench_wood", 256.6, BELL, 251.5, -90, 1);
		// (Where he has his bread at noon, with the whole harbour before him.)
		c.prop("crate_small", 261.8, BELL, 252.4, -60, 0);
		c.prop("broom", 257.3, BELL, 254.0, 200, 0);
		TownKit.wall(c, "nest_boxes", 264, BELL + 0.0, 246, Direction.WEST, 2);
		Building.lamp(c, "lantern_hung", 257.5, BELL + 5, 247.5, 0, 0);
		Building.lamp(c, "lantern_hung", 264.5, BELL + 5, 253.0, 0, 0);
		Building.light(c, CX - 3, BELL + 4, CZ, 13);
		Building.light(c, CX + 3, BELL + 4, CZ, 13);
		TownKit.mark(c, "tower.bell", 263.6, BELL, 250.2, 90);
		c.mark("view.1", 264.7, BELL, 251.4, -95);
		c.mark("find.town.1", 256.6, BELL, 248.4, 140);
		c.prop("chest", 256.2, BELL, 247.6, -60, 2);
	}

	/** The spire: a boat's bow standing on end, its stem to the sea. */
	private static void spire(Canvas c) {
		ring(c, 6.2, 7.2, EAVES - 1, EAVES - 1, (x, y, z) -> OsmaraBlocks.BOATWOOD.stairs(towards(x, z), false));

		for (int x = 251; x <= 272; x++) {
			for (int z = 241; z <= 260; z++) {
				int shown = Integer.MIN_VALUE;

				for (int y = EAVES; y <= EAVES + (int) SPIRE; y++) {
					double here = skin(x, z, y + 0.5);

					if (here > 1.0) {
						continue;
					}

					// Hollow; planks where a neighbour is outside.
					boolean shell = skin(x + 1, z, y + 0.5) > 1.0 || skin(x - 1, z, y + 0.5) > 1.0 || skin(x, z + 1, y + 0.5) > 1.0 || skin(x, z - 1, y + 0.5) > 1.0 || skin(x, z, y + 1.5) > 1.0;

					if (!shell) {
						if (y == EAVES) {
							c.set(x, y, z, OsmaraBlocks.DRIFTWOOD.full());
						}

						continue;
					}

					boolean rib = (y - EAVES) % 5 == 4;
					float r = Noise.hash(x / 2, y, z / 2, 31);
					BlockState plank = (y - EAVES) % 5 == 2 && r < 0.8F ? OsmaraBlocks.DRIFTWOOD.full() : r < 0.07F ? OsmaraBlocks.HULL_RUST.state() : OsmaraBlocks.BOATWOOD.full();
					c.set(x, y, z, rib ? OsmaraBlocks.QUAY_BLOCK.state() : plank);
					shown = y;
				}

				if (shown > EAVES && shown < EAVES + SPIRE - 1 && skin(x, z, shown + 0.9) <= 1.0) {
					c.set(x, shown + 1, z, OsmaraBlocks.BOATWOOD.slab());
				}
			}
		}

		// The stem: a timber along the edge that looks to the sea, up to the point.
		for (int y = EAVES; y <= EAVES + (int) SPIRE; y++) {
			double h = (y - EAVES + 0.5) / SPIRE;
			double edge = CX + lean(h) + half(h) * 1.12;
			c.set((int) Math.floor(edge), y, 250, Building.axis(TownKit.BEAM, Direction.Axis.Y));
		}

		int tip = EAVES + (int) SPIRE;
		c.prop("weather_vane", CX + lean(1.0) + 0.2, tip + 1, CZ, 30, 0);

		for (Direction side : Direction.Plane.HORIZONTAL) {
			double h = 5.5 / SPIRE;
			int x = (int) Math.floor(CX + lean(h) + side.getStepX() * (half(h) + 0.9));
			int z = (int) Math.floor(CZ + side.getStepZ() * (half(h) + 0.6));

			if (side != Direction.EAST) {
				c.prop("porthole_lit", x + 0.5, EAVES + 5, z + 0.5, Building.yaw(side), 1);
			}
		}

		Building.light(c, CX + 7.5, EAVES + 3, CZ, 6);
	}

	private static double lean(double h) {
		return 1.6 * h * h;
	}

	private static double half(double h) {
		return 5.7 * Math.pow(Math.max(0.0, 1.0 - Math.pow(Math.min(1.0, h), 1.55)), 0.86) + 0.35;
	}

	/** Above 1: outside of the bow. */
	private static double skin(int x, int z, double y) {
		double h = (y - EAVES) / SPIRE;

		if (h > 1.02 || h < 0.0) {
			return 2.0;
		}

		double w = half(h);
		double dx = x + 0.5 - CX - lean(h);
		double dz = Math.abs(z + 0.5 - CZ);
		// Sharp to the front, round behind.
		double narrow = dx > 0 ? 1.0 - 0.55 * Math.pow(Math.min(1.0, dx / (w * 1.12)), 2.0) : 1.0;
		return Math.max(Math.abs(dx) / (dx > 0 ? w * 1.12 : w), Math.hypot(dx > 0 ? 0 : dx / w, dz / (w * narrow)));
	}

	private static void around(Canvas c) {
		TownKit.wall(c, "lamp_wall", 266, FOOT + 2.2, 252, Direction.EAST, 0);
		TownKit.wall(c, "sign_hanging", 266, FOOT + 3.4, 247, Direction.EAST, 10);
		c.prop("bench_stone", 263.6, FOOT, 244.0, 180, 1);
		TownKit.mark(c, "idle.4", 263.6, FOOT, 243.4, 180);
		TownKit.mark(c, "tower.foot", 267.4, FOOT, 248.2, 60);
		c.prop("anchor_big", 257.5, FOOT, 243.4, 80, 0);
	}
}
