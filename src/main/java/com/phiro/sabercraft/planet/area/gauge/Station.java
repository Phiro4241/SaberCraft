package com.phiro.sabercraft.planet.area.gauge;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/** Phase 34: Gauge 9: the walls, floors and ways of the station under the salt. */
public final class Station {
	/** The feet on the salt, in the office, at the engine, in the cellar. */
	static final int GROUND = 52;
	static final int A = 44;
	static final int B = 38;
	static final int C = 32;
	static final Canvas.Paint LOW = Canvas.mix(391, OsmaraBlocks.GAUGE_LOW);
	static final Canvas.Paint HIGH = Canvas.mix(392, OsmaraBlocks.GAUGE_HIGH);
	static final Canvas.Paint FLOOR = Canvas.mix(393, OsmaraBlocks.GAUGE_FLOOR);
	static final Canvas.Paint HULL = Canvas.worn(394, 0.3F, OsmaraBlocks.HULL_GREY, OsmaraBlocks.HULL_RUST);

	private Station() {
	}

	public static void build(Canvas c) {
		rooms(c);
		Rooms.furnish(c);
		Outside.build(c);
		marks(c);
	}

	/** A room: walls round it (green below, cream above), floor under it, ceiling over it. */
	private static void room(Canvas c, int x0, int y, int z0, int x1, int z1, int high) {
		for (int x = x0 - 1; x <= x1 + 1; x++) {
			for (int z = z0 - 1; z <= z1 + 1; z++) {
				boolean in = x >= x0 && x <= x1 && z >= z0 && z <= z1;

				for (int k = -1; k <= high; k++) {
					if (in && k >= 0 && k < high) {
						c.air(x, y + k, z);
					} else if (k < 0) {
						c.set(x, y + k, z, FLOOR.at(x, y + k, z));
					} else if (k == high) {
						c.set(x, y + k, z, HULL.at(x, y + k, z));
					} else {
						c.set(x, y + k, z, (k == 0 ? LOW : HIGH).at(x, y + k, z));
					}
				}
			}
		}
	}

	private static void rooms(Canvas c) {
		// Cellar first, the rest above it.
		room(c, 161, C, 631, 167, 638, 4);
		tank(c);
		room(c, 158, B, 631, 167, 638, 5);
		round(c, 172.5, B, 626.5, 4.6, 5);
		room(c, 160, A, 631, 167, 638, 3);
		room(c, 161, A, 625, 167, 629, 3);

		// The shaft.
		for (int y = C - 1; y <= GROUND + 2; y++) {
			for (int x = 170; x <= 174; x++) {
				for (int z = 633; z <= 637; z++) {
					boolean in = x >= 171 && x <= 173 && z >= 634 && z <= 636;
					boolean floor = y == A - 1 || y == B - 1 || y == C - 1 || y == GROUND - 1;

					if (in && !floor || in && y > C - 1 && x == 171 && z == 635) {
						c.air(x, y, z);
					} else {
						c.set(x, y, z, in ? FLOOR.at(x, y, z) : HIGH.at(x, y, z));
					}
				}
			}
		}

		Building.ladder(c, 171, C, 635, Direction.EAST, GROUND);

		// Ways out of the shaft: thick walls.
		door(c, 168, A, 634, 170, 634);
		door(c, 168, B, 634, 170, 634);
		door(c, 172, B, 631, 172, 633);
		door(c, 164, A, 630, 164, 630);
		door(c, 168, C, 634, 170, 634);
		c.solid(new net.minecraft.world.phys.AABB(169.0, C, 634.0, 169.2, C + 2, 635.0));
		c.prop("gauge_bulkhead", 169.5, C, 634.5, -90, 0);
		c.overlay("gauge.cellar.open", () -> {
			c.clear(169, C, 634, 169, C + 1, 634);
			// The door stands open against the shaft's wall.
			c.prop("gauge_bulkhead", 171.5, C, 636.5, -90, 0);
		});
		// The hatch house.
		door(c, 174, GROUND, 635, 174, 635);
		c.fill(170, GROUND + 3, 633, 174, GROUND + 3, 637, HULL);
		c.zone("in.gauge", 157, C - 1, 621, 178, GROUND - 0.5, 640, true);
	}

	private static void door(Canvas c, int x0, int y, int z0, int x1, int z1) {
		c.clear(x0, y, z0, x1, y + 1, z1);
		c.fill(x0, y - 1, z0, x1, y - 1, z1, FLOOR);
	}

	private static void round(Canvas c, double cx, int y, double cz, double radius, int high) {
		for (int x = (int) (cx - radius - 2); x <= cx + radius + 2; x++) {
			for (int z = (int) (cz - radius - 2); z <= cz + radius + 2; z++) {
				double d = Math.hypot(x + 0.5 - cx, z + 0.5 - cz);

				if (d > radius + 1.2) {
					continue;
				}

				for (int k = -1; k <= high; k++) {
					boolean in = d < radius;

					if (in && k >= 0 && k < high) {
						c.air(x, y + k, z);
					} else {
						c.set(x, y + k, z, (k < 0 ? FLOOR : k == high ? HULL : k == 0 ? LOW : HIGH).at(x, y + k, z));
					}
				}
			}
		}
	}

	/** The last of the old sea: a tank west of the cellar, behind glass. */
	private static void tank(Canvas c) {
		for (int x = 149; x <= 160; x++) {
			for (int z = 628; z <= 641; z++) {
				for (int y = 27; y <= 36; y++) {
					boolean wall = x == 149 || z == 628 || z == 641 || y == 27 || y == 36;
					boolean glass = x == 160 && y >= C && y <= C + 2 && z >= 632 && z <= 637;
					c.set(x, y, z, wall ? HULL.at(x, y, z) : glass ? Blocks.BARRIER.defaultBlockState() : x == 160 ? LOW.at(x, y, z) : y > 34 ? Blocks.AIR.defaultBlockState() : Blocks.WATER.defaultBlockState());
				}
			}
		}
	}

	private static void marks(Canvas c) {
		c.mark("travel.gauge9", 190.5, c.ground(190.5, 624.5), 624.5, 62);
		c.mark("gauge.mast", 165.5, Outside.feet(c, 165.5, 642.5), 642.5, -135);
		c.mark("gauge.hatch", 177.5, c.ground(177.5, 635.5, 54), 635.5, 90);
		c.mark("gauge.shaft", 172.5, A, 635.5, 90);
		c.mark("gauge.office", 165.5, A, 634.5, 90);
		c.mark("gauge.table.seat", 162.5, A, 637.6, 0);
		c.mark("gauge.window", 161.6, A, 632.5, 90);
		c.mark("gauge.bed", 161.7, A + 0.55, 626.2, 0);
		c.mark("gauge.engine", 164.5, B, 634.5, 90);
		c.mark("gauge.core", 172.5, B, 627.5, 180);
		c.mark("gauge.cellar", 163.5, C, 634.5, 90);
		c.mark("find.gauge.1", 199.5, c.ground(199.5, 660.5), 660.5, 0);
		c.mark("find.gauge.2", 166.5, A, 625.5, 0);
		c.mark("find.gauge.3", 158.5, B, 637.5, 0);
		c.mark("find.gauge.4", 139.5, c.ground(139.5, 612.5), 612.5, 0);
		c.mark("gauge.core.seat", 172.5, B, 625.1, 180);
		c.mark("gauge.bench.seat", 164.6, C, 635.0, 90);
		c.mark("gauge.board", 164.0, B, 637.0, 0);
		c.mark("gauge.last", 141.0, c.ground(141.0, 611.0), 611.0, 60);
		c.zone("area.gauge9", 126, 0, 590, 216, 120, 684, false);
	}
}
