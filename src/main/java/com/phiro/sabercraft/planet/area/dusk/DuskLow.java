package com.phiro.sabercraft.planet.area.dusk;

import static com.phiro.sabercraft.planet.area.dusk.Plans.GROUND;
import static com.phiro.sabercraft.planet.area.dusk.Plans.LOW;
import static com.phiro.sabercraft.planet.area.dusk.Plans.X;
import static com.phiro.sabercraft.planet.area.dusk.Plans.Z;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.dusk.Soft.Plan;
import com.phiro.sabercraft.planet.area.fort.Works;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Phase 34: under the ground: the corridor behind the reactor, cells, laundry, pumps, stores, and the ways that come in from the rock. */
final class DuskLow {
	private static final Paint CONCRETE = Works.concrete(44);

	private DuskLow() {
	}

	/** Concrete round everything below (before the rooms are cut out). */
	static void shells(Canvas c) {
		Soft.ring(c, X, Z, 17.0, Plans.LOW_OUT + 1.6, 34.0, 242.0, LOW - 2, LOW + 5, CONCRETE);

		for (Plan plan : new Plan[] {Plans.PUMPS, Plans.CELLS, Plans.LAUNDRY, Plans.SERVICE}) {
			Soft.fill(c, plan.grow(1.8), LOW - 2, 138, CONCRETE);
		}

		c.fill(627, LOW - 2, 51, 649, LOW + 4, 56, CONCRETE);
		c.fill(695, LOW - 2, 88, 701, LOW + 4, 94, CONCRETE);
	}

	static void build(Canvas c) {
		int y = LOW;
		// The corridor: concrete, a line of light, gratings over the cables.
		Soft.ring(c, X, Z, Plans.LOW_IN, Plans.LOW_OUT, 40.0, 235.0, y, y + 3, Soft.AIR);
		Soft.ring(c, X, Z, Plans.LOW_IN, Plans.LOW_OUT, 40.0, 235.0, y - 1, y - 1, (px, py, pz) -> {
			double r = Math.hypot(px + 0.5 - X, pz + 0.5 - Z);
			return (r > 23.0 ? OsmaraBlocks.GRATING : OsmaraBlocks.FORT_CONCRETE).state();
		});
		Soft.ring(c, X, Z, Plans.LOW_IN - 1.0, Plans.LOW_IN, 40.0, 235.0, y, y + 3, (px, py, pz) -> (py == y + 2 ? OsmaraBlocks.IMP_STRIP : py == y ? OsmaraBlocks.IMP_PANEL_DARK
				: OsmaraBlocks.IMP_PANEL).state());
		// Into the reactor, from both stairs.
		Soft.way(c, X, Z, 60.0, 16.0, 22.0, 1.6, y, y + 2, Soft.AIR);
		Soft.way(c, X, Z, 215.0, 16.0, 22.0, 1.6, y, y + 2, Soft.AIR);

		pumps(c);
		cells(c);
		laundry(c);
		service(c);
		drain(c);
	}

	private static void pumps(Canvas c) {
		int y = LOW;
		Soft.room(c, Plans.PUMPS, y, 136, (px, py, pz) -> ((px + pz) % 3 == 0 ? OsmaraBlocks.GRATING : OsmaraBlocks.FORT_CONCRETE).state());
		Soft.way(c, X, Z, 133.0, 23.0, 27.0, 1.6, y, y + 2, Soft.AIR);
		// The air comes from above: a shaft with rungs, a duct, a head of its own on the ground outside.
		Plan head = Plan.circle(646.0, 100.0, 3.0);
		Soft.fill(c, head.grow(0.4), 136, 143, Soft.white(GROUND, 9));
		Soft.fill(c, head.grow(0.4), 144, 144, (px, py, pz) -> Soft.slab());
		c.fill(644, LOW - 1, 93, 647, 139, 102, CONCRETE);
		c.clear(645, y, 99, 646, 143, 100);
		c.clear(645, y, 92, 646, y + 1, 98);
		c.fill(645, y - 1, 94, 646, y - 1, 100, OsmaraBlocks.GRATING);
		c.clear(645, 144, 99, 646, 144, 100);
		c.fill(645, 143, 99, 646, 143, 100, Blocks.IRON_BARS);
		Building.ladder(c, 646, y, 100, Direction.NORTH, 142);
		// Its slats, one of them out.
		c.clear(645, GROUND + 1, 101, 646, GROUND + 2, 103);
		c.fill(645, GROUND + 1, 102, 646, GROUND + 2, 102, Blocks.IRON_BARS);
	}

	private static void cells(Canvas c) {
		int y = LOW;
		Soft.room(c, Plans.CELLS, y, y + 4, (px, py, pz) -> (px < 636 ? OsmaraBlocks.WARD_TILE : OsmaraBlocks.FORT_CONCRETE).state());
		Soft.lining(c, Plans.CELLS, y, y + 4, (px, py, pz) -> (px < 636 ? OsmaraBlocks.WARD_TILE : py == y + 3 ? OsmaraBlocks.IMP_STRIP : OsmaraBlocks.IMP_PANEL).state());
		c.fill(636, y, 59, 636, y + 4, 74, (px, py, pz) -> (py == y + 4 || py == y ? OsmaraBlocks.IMP_PANEL.state() : Blocks.GLASS.defaultBlockState()));
		c.fill(629, y, 64, 636, y + 4, 64, OsmaraBlocks.WARD_TILE);
		c.fill(629, y, 69, 636, y + 4, 69, OsmaraBlocks.WARD_TILE);

		// Three doors in the glass, light over them.
		for (int i = 0; i < 3; i++) {
			int z = 61 + i * 5;
			c.fill(636, y + 3, z, 636, y + 3, z + 1, OsmaraBlocks.IMP_STRIP);
			c.clear(636, y, z, 636, y + 2, z + 1);
		}
		Soft.way(c, X, Z, 180.0, 23.5, 27.5, 1.6, y, y + 2, Soft.AIR);
	}

	private static void laundry(Canvas c) {
		int y = LOW;
		Soft.room(c, Plans.LAUNDRY, y, y + 4, Canvas.mix(12, OsmaraBlocks.TILES_SEA, OsmaraBlocks.WARD_TILE));
		Soft.lining(c, Plans.LAUNDRY, y, y + 4, Plans.tiled(y));
		c.clear(627, y, 53, 648, y + 2, 54);
		c.fill(627, y - 1, 53, 648, y - 1, 54, OsmaraBlocks.IMP_FLOOR);
		// Outside of its west wall: a cut in the rock, open to the sky.
		for (int x = 598; x <= 609; x++) {
			for (int z = 47; z <= 53; z++) {
				double wide = 2.4 + Works.noise(x * 0.3, 2.0, z * 0.3);

				if (Math.abs(z + 0.5 - 50.5) < wide) {
					c.clear(x, y, z, x, 142, z);
					c.set(x, y - 1, z, OsmaraBlocks.SHELFSTONE_DARK);
				}
			}
		}

		// The wall at its end is rotten: water has eaten the concrete, old brick shows.
		c.fill(609, y - 1, 47, 609, y + 5, 53, Works.concrete(91));

		for (int z = 47; z <= 53; z++) {
			for (int py = y; py <= y + 3; py++) {
				double off = Math.hypot((z - 50) / 2.6, (py - y - 1.0) / 2.4) + c.random(z, py, 3, 5) * 0.5;

				if (off < 0.75) {
					c.air(609, py, z);
				}

				if (off < 1.3) {
					c.set(610, py, z, c.random(z, py, 4, 5) < 0.4F ? OsmaraBlocks.SHELFSTONE_DARK : OsmaraBlocks.FORT_CONCRETE_STAINED);
				}
			}
		}

		// Steps down into it, from the north.
		for (int i = 0; i < 4; i++) {
			c.clear(601, y + i, 47 - i, 603, y + i + 5, 47 - i);
			c.fill(601, y + i - 1, 47 - i, 603, y + i - 1, 47 - i, OsmaraBlocks.SHELFSTONE_DARK);

			if (i > 0) {
				c.fill(601, y + i - 1, 47 - i, 603, y + i - 1, 47 - i, OsmaraBlocks.FORT.stairs(Direction.NORTH));
			}
		}
	}

	private static void service(Canvas c) {
		int y = LOW;
		Soft.room(c, Plans.SERVICE, y, y + 5, Canvas.mix(13, OsmaraBlocks.FORT_CONCRETE, OsmaraBlocks.FORT_CONCRETE, OsmaraBlocks.FORT_CONCRETE_STAINED));
		c.clear(694, y, 90, 701, y + 2, 91);
		c.fill(694, y - 1, 90, 701, y - 1, 91, OsmaraBlocks.IMP_FLOOR);
		// A back door into the slope.
		c.fill(714, y - 1, 92, 729, y + 3, 96, (px, py, pz) -> c.isAir(px, py, pz) ? null : CONCRETE.at(px, py, pz));
		c.clear(714, y, 93, 730, y + 2, 95);
		// Outside: a step cut into the rock, up to the plateau.
		c.fill(727, y - 1, 93, 730, y - 1, 95, CONCRETE);
		c.clear(727, y, 93, 731, y + 9, 96);

		for (int i = 1; i <= 12 && c.ground(728.5, 93.5 - i) > y + i - 0.5; i++) {
			c.clear(727, y + i, 93 - i, 729, y + i + 8, 93 - i);
			c.fill(727, y + i - 1, 93 - i, 729, y + i - 1, 93 - i, OsmaraBlocks.FORT.stairs(Direction.NORTH));
			c.fill(727, y + i - 2, 93 - i, 730, y + i - 2, 93 - i, CONCRETE);
			c.fill(730, y + i - 1, 93 - i, 730, y + i, 93 - i, OsmaraBlocks.SHELFSTONE_DARK);
		}

		Building.railing(c, Blocks.IRON_BARS.defaultBlockState(), 0.0, new int[] {730, y, 93}, new int[] {730, y, 95});
	}

	/** A tunnel to the south: through the cliff's face. */
	private static void drain(Canvas c) {
		int y = LOW;
		c.fill(665, y - 2, 90, 670, y + 3, 113, CONCRETE);
		c.clear(666, y, 89, 669, y + 2, 118);
		c.fill(666, y - 1, 91, 669, y - 1, 113, (px, py, pz) -> (px == 667 || px == 668 ? OsmaraBlocks.GRATING : OsmaraBlocks.FORT_CONCRETE).state());
	}
}
