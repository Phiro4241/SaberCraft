package com.phiro.sabercraft.planet.area.town;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.OsmaraBlocks;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/**
 * Phase 34: the great crane over the dock's west side: a portal with one leg on the rim and one on the floor, the engine house on it, a jib of 27 blocks that
 * reaches south over the street with a container in its slings. Its rungs begin too high; who gets up all the same finds somebody's home in the engine house.
 */
final class DockCrane {
	private static final Paint YELLOW = Canvas.worn(51, 0.22F, OsmaraBlocks.HULL_YELLOW, OsmaraBlocks.HULL_RUST, OsmaraBlocks.HULL_RUST, OsmaraBlocks.HULL_GREY);

	private DockCrane() {
	}

	static void build(Canvas c) {
		portal(c);
		house(c);
		jib(c);
	}

	private static void portal(Canvas c) {
		for (int z = 213; z <= 220; z += 7) {
			for (int x = 299; x <= 306; x += 7) {
				int foot = x == 299 ? 86 : 80;
				c.fill(x - 1, foot, z, x + 1, foot, z, OsmaraBlocks.HULL_GREY);
				c.set(x - 1, foot + 1, z, OsmaraBlocks.STEEL.stairs(Direction.EAST));
				c.set(x + 1, foot + 1, z, OsmaraBlocks.STEEL.stairs(Direction.WEST));
				c.set(x, foot + 1, z, OsmaraBlocks.IMP_HAZARD);
				DockKit.girder(c, x + 0.5, foot + 2, z + 0.5, x + 0.5, 95, z + 0.5, 1, 0, false, false);
				c.solid(new AABB(x + 0.05, foot + 2, z + 0.05, x + 0.95, 95, z + 0.95));
			}

			// Braces across, knees under the deck.
			DockKit.girder(c, 299.5, 91.0, z + 0.5, 303.0, 94.6, z + 0.5, 0, 0, false, false);
			DockKit.girder(c, 306.5, 91.0, z + 0.5, 303.0, 94.6, z + 0.5, 0, 0, false, false);
		}

		DockKit.girder(c, 299.5, 90.5, 213.5, 299.5, 90.5, 220.5, 0, 0, false, false);
		DockKit.girder(c, 306.5, 88.5, 213.5, 306.5, 88.5, 220.5, 0, 0, false, false);
		// The deck: its edge just out of reach of a nose that turns over the pad.
		c.fill(298, 95, 212, 306, 95, 221, (x, y, z) -> x == 298 || x == 306 || z == 212 || z == 221 ? YELLOW.at(x, y, z)
				: (z + x) % 5 == 0 ? OsmaraBlocks.DECK_PLATE.state() : OsmaraBlocks.GRATING.state());
		DockKit.rail(c, "railing", 298, 221.9, 303, 221.9, 96, 1, 61);
		DockKit.rail(c, "railing", 304, 221.9, 307, 221.9, 96, 1, 66);
		DockKit.rail(c, "railing", 306.9, 212, 306.9, 222, 96, 1, 62);
		DockKit.rail(c, "railing", 298, 212.1, 307, 212.1, 96, 1, 63);
		DockKit.rail(c, "railing", 298.1, 212, 298.1, 222, 96, 1, 64);
		// Rungs from 86 on, over the ledge at 83; the crates below are no accident.
		c.fill(303, 86, 222, 303, 95, 222, Canvas.facing(Blocks.LADDER, Direction.SOUTH));
		c.fill(302, 91, 221, 304, 91, 221, OsmaraBlocks.HULL_YELLOW);
		c.prop("crate_stack", 303.4, 83, 222.4, 4.0F, 1);
		// Rails it once ran on.
		c.fill(299, 85, 209, 299, 85, 229, (x, y, z) -> z % 6 == 0 ? null : OsmaraBlocks.STEEL.full());
		c.fill(306, 79, 209, 306, 79, 229, (x, y, z) -> z % 5 == 0 ? null : OsmaraBlocks.STEEL.full());
	}

	private static void house(Canvas c) {
		// The turning ring.
		c.cylinder(303.0, 96, 216.5, 2.3, 96, (x, y, z) -> OsmaraBlocks.HULL_GREY.state());
		c.cylinder(303.0, 97, 216.5, 1.8, 98, (x, y, z) -> (y == 98 ? OsmaraBlocks.HULL_RUST : OsmaraBlocks.HULL_GREY).state());
		int y = 100;
		// Floor, walls, roof; 6 wide, 9 long.
		c.fill(300, y - 1, 211, 305, y - 1, 219, DockKit.DECK);
		c.walls(300, y, 211, 305, y + 2, 219, YELLOW);
		c.fill(300, y + 3, 211, 305, y + 3, 219, Canvas.worn(53, 0.3F, OsmaraBlocks.HULL_GREY, OsmaraBlocks.HULL_RUST));
		c.fill(301, y, 212, 304, y + 2, 218, DockKit.AIR);
		// The weight behind.
		c.fill(300, y - 1, 209, 305, y + 2, 210, (x, yy, z) -> yy == y - 1 ? OsmaraBlocks.IMP_HAZARD.state() : OsmaraBlocks.QUAY_BLOCK.state());
		// The driver's cab, glass on three sides, a little lower.
		c.fill(300, y - 2, 220, 302, y - 2, 222, YELLOW);
		c.fill(300, y - 1, 220, 302, y + 1, 222, (x, yy, z) -> z == 222 && x == 301 || x != 301 && z != 220 || z == 222 ? yy == y - 1 && z != 222 ? YELLOW.at(x, yy, z)
				: (x != 301 && z == 222) ? YELLOW.at(x, yy, z) : Blocks.GLASS_PANE.defaultBlockState() : DockKit.AIR);
		c.fill(300, y + 2, 219, 302, y + 2, 222, OsmaraBlocks.HULL_GREY);
		c.clear(301, y, 219, 301, y + 1, 219);
		c.set(301, y - 1, 220, OsmaraBlocks.STEEL.stairs(Direction.NORTH));
		c.prop("chair_arm", 301.5, y - 1, 221.2, 0.0F, 1);
		// Windows.
		Building.Style s = Building.Style.hull(OsmaraBlocks.HULL_YELLOW, 55);
		c.set(305, y + 1, 214, Blocks.GLASS_PANE);
		c.set(305, y + 1, 215, Blocks.GLASS_PANE);
		c.set(305, y + 1, 217, Blocks.GLASS_PANE);
		c.set(302, y + 1, 211, Blocks.GLASS_PANE);
		c.set(300, y + 1, 217, Blocks.GLASS_PANE);
		// (The landing first: a door in the air makes itself steps, and these came down across the great stairs behind the dock.)
		c.fill(298, y - 1, 213, 299, y - 1, 214, OsmaraBlocks.GRATING);
		Building.door(c, Building.Door.PLAIN, 300, y, 214, Direction.WEST, s, 1);
		// Steps up to it from the deck.
		DockKit.flight(c, 299, 96, 218, Direction.NORTH, 4, 1, OsmaraBlocks.STEEL, null);
		c.fill(299, 96, 215, 299, 98, 215, (x, yy, z) -> null);
		DockKit.rail(c, "railing", 298.1, 213, 298.1, 215, y, 1, 65);
		c.prop("railing_2", 299.0, y, 213.1, 0.0F, 4);

		// Inside: a hammock, a stove, kites; a glass that looks at the lighthouse.
		c.prop("hammock", 302.6, y, 212.7, 0.0F, 3);
		Building.lamp(c, "stove_small", 304.3, y, 218.3, 90.0F, 1);
		c.prop("kite", 303.2, y + 1.4, 218.5, 180.0F, 1);
		c.prop("kite", 304.5, y + 1.6, 212.8, 90.0F, 3);
		c.prop("dock_telescope", 304.0, y, 215.4, -95.0F, 0);
		c.prop("table_low", 301.8, y, 216.6, 90.0F, 2);
		c.prop("books_stack", 301.7, y + 0.42, 216.9, 20.0F, 1);
		c.prop("shelf_jars", 301.5, y + 1.0, 216.0, -90.0F, 2);
		c.prop("drawings", 301.4, y + 1.1, 212.5, 0.0F, 6);
		c.prop("toy_boat", 304.3, y, 216.9, 70.0F, 2);
		c.prop("rug_round", 302.9, y + 0.01, 215.0, 0.0F, 0);
		c.prop("cushions", 302.8, y, 214.2, 0.0F, 0);
		Building.lamp(c, "lantern_hung", 303.0, y + 2, 215.5, 0.0F, 2);
		c.mark("town.dock.crane", 303.4, y, 216.2, -90);
		c.mark("town.dock.crane.foot", 303.5, 83, 221.2, 0);
		c.mark("find.town.7", 303.6, y, 217.3, -90);
		c.zone("in.dock.crane", 300, y - 1, 211, 306, y + 3, 223, true);
		// On the roof.
		c.prop("vent_roof", 304.4, y + 4, 217.8, 0.0F, 1);
		c.prop("flag_pole", 301.5, y + 4, 211.6, 100.0F, 1);
	}

	private static void jib(Canvas c) {
		double ax = 303.8;
		double ay = 101.6;
		double az = 219.8;
		double bx = 305.6;
		double by = 114.5;
		double bz = 242.6;
		DockKit.girder(c, ax, ay, az, bx, by, bz, 2, 0, true, true);
		// The frame that holds it, the stays, the rope down to the load.
		DockKit.girder(c, 301.3, 104.0, 218.0, 302.9, 112.0, 214.0, 0, 0, false, false);
		DockKit.girder(c, 304.7, 104.0, 218.0, 303.1, 112.0, 214.0, 0, 0, false, false);
		DockKit.girder(c, 303.0, 104.0, 210.0, 303.0, 112.0, 214.0, 0, 0, false, false);

		for (double s : new double[] {-0.35, 0.35}) {
			DockKit.line(c, "span_wire", 303.0 + s, 112.0, 214.0, bx + s, by + 0.3, bz - 0.8);
			DockKit.line(c, "span_wire", 303.0 + s, 112.0, 214.0, (ax + bx) / 2 + s, (ay + by) / 2 + 0.7, (az + bz) / 2);
		}

		double top = 96.0;
		DockKit.line(c, "span_wire", bx - 0.12, by, bz + 0.2, bx - 0.12, top, bz + 0.2);
		DockKit.line(c, "span_wire", bx + 0.12, by, bz + 0.2, bx + 0.12, top, bz + 0.2);
		c.prop("crane_hook", bx, top, bz + 0.2, 90.0F, 0);
		c.prop("container", bx, 91.0, bz + 0.2, 78.0F, 5);

		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				DockKit.line(c, "span_wire", bx, 95.2, bz + 0.2, bx + sx * 2.6, 93.5, bz + 0.2 + sz * 1.3);
			}
		}
	}
}
