package com.phiro.sabercraft.planet.area.flats;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.flats.Ship.Part;

import static com.phiro.sabercraft.planet.area.flats.Ship.BAY0;
import static com.phiro.sabercraft.planet.area.flats.Ship.BAY1;
import static com.phiro.sabercraft.planet.area.flats.Ship.BOW;
import static com.phiro.sabercraft.planet.area.flats.Ship.MAIN;
import static com.phiro.sabercraft.planet.area.flats.Ship.NAVE;
import static com.phiro.sabercraft.planet.area.flats.Ship.STERN;
import static com.phiro.sabercraft.planet.area.flats.Ship.UPPER;

/** Phase 34: what stands and lies in the great wreck, and the places in it. */
final class WreckRooms {
	private WreckRooms() {
	}

	static void build(Canvas c) {
		cabin(c);
		bridge(c);
		upper(c);
		crystals(c);
		nave(c);
		galley(c);
		hold(c);
		engines(c);
		outside(c);
		glows(c);
		marks(c);
	}

	/** One of the wreck's own things ({@code WreckThings}), its front to the nose, turned by quarters: 1 to starboard, 2 to the stern, 3 to port. */
	private static void put(Canvas c, Part p, String id, double u, double s, double v, int quarters, int number) {
		Vec3 at = p.at(u, s, v);

		if (!c.prop(id, at.x, at.y, at.z, 0, number * 4 + p.index + quarters * 4096)) {
			com.phiro.sabercraft.SaberCraft.LOGGER.warn("Wreck: no room for {} at {}", id, at);
		}
	}

	/** Makes a box solid, in the ship's axes: in columns a quarter of a block wide, each as high as the ship's floor lies there. */
	private static void solid(Canvas c, Part p, double u0, double u1, double s0, double s1, double v0, double v1) {
		int nu = (int) Math.ceil((u1 - u0) / 0.5);
		int ns = (int) Math.ceil((s1 - s0) / 0.5);

		for (int i = 0; i < nu; i++) {
			for (int k = 0; k < ns; k++) {
				Vec3 a = p.at(u0 + (u1 - u0) * i / nu, s0 + (s1 - s0) * k / ns, v0);
				Vec3 b = p.at(u0 + (u1 - u0) * (i + 1) / nu, s0 + (s1 - s0) * (k + 1) / ns, v1);
				c.solid(new AABB(Math.min(a.x, b.x), Math.min(a.y, b.y), Math.min(a.z, b.z), Math.max(a.x, b.x), Math.max(a.y, b.y), Math.max(a.z, b.z)));
			}
		}
	}

	private static void thing(Canvas c, Part p, String id, double u, double s, double v, double look, int variant) {
		if (!Leaning.aboard(c, p, id, u, s, v, look, variant)) {
			com.phiro.sabercraft.SaberCraft.LOGGER.warn("Wreck: no room for {} at {} {} {}", id, u, s, v);
		}
	}

	/** What fell out of her middle, at the sides, half under the salt. */
	private static void nave(Canvas c) {
		Object[][] things = {{"crate_stack", 32.4, -4.6, 0.5, 1}, {"sacks", 34.4, -4.9, 0.1, 2}, {"scrap_heap", 37.0, 5.0, 0.2, 5}, {"bedroll", 38.8, -4.4, 0.0, 1}, {"machine_block", 41.2, -5.2, 0.4, 2}, {"drum", 44.6, 4.9, 0.4, 1},
				{"crate_metal", 45.6, 4.2, 0.2, 3}, {"wash_tub", 47.4, -4.8, 0.2, 0}, {"crate_open", 50.2, 4.6, 0.2, 4}, {"poster", 52.0, -4.2, 0.0, 6}, {"machine_tall", 48.8, -5.4, 0.9, 0}, {"rope_coil", 36.0, -4.0, 0.0, 1}};

		for (int i = 0; i < things.length; i++) {
			Vec3 at = NAVE.at((Double) things[i][1], (Double) things[i][2], -4.0);
			Leaning.ground(c, (String) things[i][0], at.x, c.ground(at.x, at.z, 55), at.z, i * 73, (i * 37) % 21 - 10, (i * 53) % 25 - 12, (Double) things[i][3], (Integer) things[i][4]);
		}

		for (double[] at : new double[][] {{35.6, 4.6, 1}, {43.0, -4.7, 2}, {53.0, 4.8, 3}}) {
			Vec3 foot = NAVE.at(at[0], at[1], -4.0);
			c.prop("wreck_seats", foot.x, c.ground(foot.x, foot.z, 55) - 0.25, foot.z, 0, (int) at[2] * 4 + NAVE.index + (int) at[2] * 4096);
		}

		// The hold: what nobody carried away.
		Object[][] cargo = {{"crate_stack", 70.0, 3.6, 0.0, 0}, {"sacks", 63.0, 4.2, 0.0, 0}};

		for (int i = 0; i < cargo.length; i++) {
			Vec3 at = STERN.at((Double) cargo[i][1], (Double) cargo[i][2], -4.0);
			Leaning.ground(c, (String) cargo[i][0], at.x, c.ground(at.x, at.z, 53), at.z, 20 + i * 40, 0, 0, (Double) cargo[i][3], (Integer) cargo[i][4]);
		}
	}

	/** Salt crystals grew where the salt came in; they keep a little light, so that nobody is quite in the dark here. */
	private static void crystals(Canvas c) {
		double[][] bow = {{12.8, -5.1, 1}, {16.2, -5.6, 0}, {20.6, -5.4, 2}, {23.6, -4.6, 1}, {21.6, 5.5, 0}, {17.4, 0.6, 2}, {10.6, -5.2, 1}, {8.9, -4.6, 0}};
		double[][] stern = {{58.0, 5.2, 1}, {59.4, 5.5, 2}, {61.8, 5.2, 0}, {58.4, 1.8, 1}};
		double[][] upper = {{14.8, -3.2, 1}, {19.6, -3.1, 0}, {24.0, -2.9, 2}};
		grow(c, BOW, MAIN, bow);
		grow(c, STERN, MAIN, stern);
		grow(c, BOW, UPPER, upper);
	}

	private static void grow(Canvas c, Part p, double floor, double[][] at) {
		for (int i = 0; i < at.length; i++) {
			Vec3 foot = p.at(at[i][0], at[i][1], floor + Decks.salt(p, floor, at[i][0], at[i][1]) - 0.05);

			if (c.prop("flats_crystals", foot.x, foot.y, foot.z, i * 70, (int) at[i][2] + i * 16 + 1024)) {
				com.phiro.sabercraft.planet.Building.light(c, foot.x, foot.y + 1.0, foot.z, 8);
			}
		}
	}

	/** Vestibule, great cabin, the nurse's cabin. */
	private static void cabin(Canvas c) {
		for (int i = 0; i < 7; i++) {
			for (int side = 0; side < 2; side++) {
				double u = 13.9 + i * 1.5;
				double s = side == 0 ? -2.3 : 2.3;
				put(c, BOW, "wreck_seats", u, s, MAIN, 0, i * 2 + side);
				solid(c, BOW, u - 0.28, u + 0.24, s - 0.62, s + 0.62, MAIN, MAIN + 0.46);
				solid(c, BOW, u + 0.24, u + 0.42, s - 0.62, s + 0.62, MAIN, MAIN + 1.1);
			}
		}

		for (double[] b : new double[][] {{14.6, -4.9}, {17.0, -4.9}, {19.4, -4.9}, {21.8, -4.9}, {14.6, 4.95}, {17.0, 4.95}, {19.4, 4.95}}) {
			put(c, BOW, "wreck_bench", b[0], b[1], MAIN, b[1] < 0 ? 0 : 2, (int) (b[0] * 3 + b[1]));
			solid(c, BOW, b[0] - 1.0, b[0] + 1.0, b[1] - 0.3, b[1] + 0.3, MAIN, MAIN + 0.44);
		}

		put(c, BOW, "wreck_boat", 22.7, 5.2, MAIN + Decks.salt(BOW, MAIN, 22.7, 5.2), 0, 0);
		c.overlay("wreck.boat.gone", () -> {
			Vec3 at = BOW.at(22.7, 5.2, MAIN + Decks.salt(BOW, MAIN, 22.7, 5.2));
			c.air((int) Math.floor(at.x), (int) Math.floor(at.y + 0.001), (int) Math.floor(at.z));
		});
		put(c, BOW, "wreck_sheet", 12.27, -2.1, MAIN + 1.55, 0, 0);
		put(c, BOW, "wreck_sheet", 24.27, 3.3, MAIN + 0.8, 0, 1);
		put(c, BOW, "wreck_sheet", 24.27, 0.6, MAIN + 1.3, 0, 2);
		put(c, BOW, "wreck_lamp", 14.4, 0.0, Decks.CEILING, 0, 0);
		put(c, BOW, "wreck_lamp", 21.4, 0.0, Decks.CEILING, 0, 0);
		put(c, BOW, "wreck_lamp", 10.0, -1.6, Decks.CEILING, 0, 0);
		put(c, BOW, "wreck_ladder", Decks.AFT + 0.24, Decks.LADDER, MAIN, 0, 0);
		thing(c, BOW, "toy_blocks", 16.2, 0.5, MAIN, 30, 1);
		thing(c, BOW, "basket", 12.9, 3.6, MAIN, 100, 2);
		thing(c, BOW, "crate_open", 12.9, -4.2, MAIN + 0.1, 60, 4);
		thing(c, BOW, "lifebuoy", 8.24, -3.0, MAIN + 1.3, 180, 0);
		thing(c, BOW, "bedroll", 23.5, 0.9, MAIN, 70, 2);

		// The cabin of the one who went with them.
		thing(c, BOW, "bed_iron", 9.5, 4.55, MAIN, 180, 4);
		thing(c, BOW, "table_side", 11.2, 4.9, MAIN, -90, 2);
		thing(c, BOW, "lantern_off", 11.2, 4.95, MAIN + 0.6, 0, 1);
		thing(c, BOW, "books_stack", 8.05, 3.0, MAIN, 200, 1);
		thing(c, BOW, "lute", 11.95, 3.4, MAIN, 0, 1);
		thing(c, BOW, "coat_rack", 8.4, 2.33, MAIN, 90, 3);
		thing(c, BOW, "photos", 8.23, 4.3, MAIN + 1.35, 180, 5);
	}

	private static void bridge(Canvas c) {
		put(c, BOW, "wreck_bridge", 4.6, 0.0, MAIN, 0, 0);
		solid(c, BOW, 2.6, 3.4, -1.7, 1.7, MAIN, MAIN + 1.0);
		solid(c, BOW, 4.2, 4.8, -1.15, -0.5, MAIN, MAIN + 0.9);
		solid(c, BOW, 4.2, 4.8, 0.5, 1.15, MAIN, MAIN + 0.9);
		put(c, BOW, "wreck_sheet", 7.47, -2.3, MAIN + 1.4, 0, 2);
		thing(c, BOW, "machine_tall", 7.05, 2.7, MAIN, 0, 1);
		thing(c, BOW, "kettle", 3.0, 1.35, MAIN + 0.68, 40, 1);
		put(c, BOW, "wreck_lamp", 6.2, 0.0, MAIN + 3.4, 0, 0);
	}

	/** Under the roof: a walk, a wall with a loose panel, the room with the hooks behind it. */
	private static void upper(Canvas c) {
		put(c, BOW, "wreck_hooks", 7.74, 0.0, UPPER, 2, 0);
		thing(c, BOW, "chest", 9.2, -1.3, UPPER, 90, 1);
		thing(c, BOW, "crate_small", 10.3, 1.7, UPPER, -70, 2);
		thing(c, BOW, "sacks", 12.4, -1.6, UPPER, 90, 1);
		thing(c, BOW, "bedroll", 11.4, -2.1, UPPER, 5, 1);
		thing(c, BOW, "lantern_off", 9.9, -0.2, UPPER, 0, 2);
		thing(c, BOW, "crate_metal", 14.5, -1.5, UPPER, 20, 1);
		thing(c, BOW, "crate_small", 14.2, 1.65, UPPER, 100, 0);
		thing(c, BOW, "barrel_lying", 22.6, -2.2, UPPER, 30, 1);
		thing(c, BOW, "rope_coil", 20.4, 2.0, UPPER, 0, 1);
		thing(c, BOW, "bucket", 15.8, 1.8, UPPER, 0, 1);

		for (double[] at : new double[][] {{25.4, 2.4, Decks.CEILING}, {25.0, -1.4, Decks.CEILING}, {25.6, 1.2, 8.4}, {24.8, -1.8, 7.2}, {17.0, 0.4, 8.6}}) {
			cables(c, BOW, at);
		}
	}

	private static void cables(Canvas c, Part p, double[] at) {
		Vec3 foot = p.at(at[0], at[1], at[2]).subtract(0.0, 1.0, 0.0);
		c.prop("wreck_cables", foot.x, foot.y, foot.z, 0, (int) (at[0] * 7 + at[1] * 13 + 200));
	}

	private static void galley(Canvas c) {
		put(c, STERN, "wreck_mugs", 62.27, 1.4, MAIN + 1.5, 0, 0);
		put(c, STERN, "wreck_galley", 59.9, 5.55, MAIN, 3, 0);
		solid(c, STERN, 58.2, 61.6, 4.9, 5.6, MAIN, MAIN + 0.92);
		thing(c, STERN, "soup_pot", 59.2, 5.15, MAIN + 0.92, -90, 1);
		thing(c, STERN, "kettle", 60.5, 5.2, MAIN + 0.95, -40, 0);
		thing(c, STERN, "plates", 61.2, 5.1, MAIN + 0.92, 0, 0);
		thing(c, STERN, "crate_open", 58.6, -4.6, MAIN, 90, 0);
		thing(c, STERN, "barrel", 61.7, -2.6, MAIN, 0, 1);
		thing(c, STERN, "barrel", 61.6, -1.7, MAIN, 0, 2);
		thing(c, STERN, "pots_hung", 61.78, 3.9, MAIN + 1.5, 0, 1);
		thing(c, STERN, "stool", 59.4, 2.9, MAIN + 0.1, 10, 1);
		thing(c, STERN, "stool", 60.6, 3.2, MAIN + 0.1, 10, 2);
		thing(c, STERN, "bread", 58.5, 2.6, MAIN + 0.35, 50, 0);
		put(c, STERN, "wreck_sheet", 62.27, -1.6, MAIN + 1.75, 0, 2);
		put(c, STERN, "wreck_lamp", 60.2, 0.4, Decks.CEILING, 0, 0);

		for (double[] at : new double[][] {{57.7, 2.6, Decks.CEILING}, {57.9, -2.4, Decks.CEILING}, {58.0, 1.0, 8.2}}) {
			cables(c, STERN, at);
		}
	}

	/** The open hold: cargo along its walls, the middle is free for whoever drives through. */
	private static void hold(Canvas c) {
		put(c, STERN, "wreck_rail", 68.7, -3.95, MAIN, 0, 1);
		solid(c, STERN, 66.8, 70.2, -4.05, -3.85, MAIN, MAIN + 1.0);
	}

	private static void engines(Canvas c) {
		put(c, STERN, "wreck_core", 72.35, 2.4, MAIN, 3, 0);
		solid(c, STERN, 71.7, 73.0, 1.3, 3.1, MAIN, MAIN + 2.0);
		thing(c, STERN, "machine_tall", 73.3, -1.6, MAIN, 0, 0);
		thing(c, STERN, "machine_tall", 73.3, -2.6, MAIN, 0, 2);
		thing(c, STERN, "machine_tall", 73.3, 0.4, MAIN, 0, 1);
		thing(c, STERN, "machine_block", 72.3, 5.0, MAIN, -90, 1);
		thing(c, STERN, "junction_box", 71.45, 0.6, MAIN + 1.0, 180, 1);
		thing(c, STERN, "poster", 71.45, -2.4, MAIN + 1.2, 180, 7);
		put(c, STERN, "wreck_lamp", 72.3, -2.4, Decks.CEILING, 0, 0);
		put(c, STERN, "wreck_engine", 76.4, 0.0, -3.7, 0, 0);
		solid(c, STERN, 75.2, 77.6, -2.7, 2.7, -3.7, -0.9);
		put(c, STERN, "wreck_rail", 74.8, -1.2, MAIN, 1, 0);
		put(c, STERN, "wreck_rail", 74.8, 2.6, MAIN, 1, 1);
		thing(c, STERN, "gas_bottles", 74.45, 4.6, MAIN, 180, 1);
		thing(c, STERN, "tool_rack", 74.52, -2.4, MAIN + 1.3, 180, 6);
		thing(c, STERN, "drum", 77.2, -4.5, MAIN, 0, 1);
		thing(c, STERN, "lamp_cage_off", 74.52, 1.6, MAIN + 2.2, 180, 1);

		for (double[] at : new double[][] {{75.6, 3.8, 6.6}, {76.6, -1.6, 7.6}, {72.0, 3.6, 8.0}}) {
			cables(c, STERN, at);
		}
	}

	/** The ship's own small lights: they show the way in, through the rooms and up, as they were meant to. */
	private static void glows(Canvas c) {
		// From the door across the vestibule, down the aisle to the ladder.
		strip(c, BOW, 10.5, -3.4, 3, 1);
		strip(c, BOW, 13.6, 1.35, 2, 2);
		strip(c, BOW, 15.8, 1.35, 2, 3);
		strip(c, BOW, 18.0, 1.35, 2, 4);
		strip(c, BOW, 20.2, 1.35, 2, 5);
		strip(c, BOW, 22.4, 1.35, 2, 6);
		strip(c, BOW, 25.4, 1.7, 3, 7);
		put(c, BOW, "wreck_glow", 12.27, 0.0, MAIN, 0, 1 + 4 * 4);
		put(c, BOW, "wreck_glow", Decks.AFT - 0.13, -1.75, MAIN, 0, 1 + 4 * 4);
		put(c, BOW, "wreck_glow", Decks.AFT + 0.13, 1.25, MAIN + 2.1, 2, 3);
		put(c, BOW, "wreck_glow", 13.53, 1.35, UPPER + 1.0, 2, 2);
		put(c, BOW, "wreck_glow", 7.73, 0.0, UPPER + 2.0, 2, 2);
		shine(c, BOW, 10.5, -1.0, MAIN + 2.2, 9);
		shine(c, BOW, 18.6, 1.0, MAIN + 2.4, 7);
		shine(c, BOW, 25.2, 1.4, MAIN + 2.0, 9);
		shine(c, BOW, 21.0, 0.5, UPPER + 1.4, 8);
		shine(c, BOW, 14.2, 0.5, UPPER + 1.2, 9);
		shine(c, BOW, 9.4, 0.0, UPPER + 1.2, 10);
		// The galley, the way to the core.
		strip(c, STERN, 60.6, -4.2, 2, 8);
		put(c, STERN, "wreck_glow", BAY0 - 0.13, -1.0, MAIN + 1.9, 0, 2);
		put(c, STERN, "wreck_glow", BAY0 + 0.13, -2.9, MAIN + 1.9, 2, 2);
		put(c, STERN, "wreck_glow", BAY1 - 0.13, -3.3, MAIN + 1.9, 0, 2);
		put(c, STERN, "wreck_glow", BAY0 + 0.13, 3.4, -2.6, 2, 3);
		put(c, STERN, "wreck_glow", 73.77, -2.9, MAIN + 1.9, 0, 2);
		put(c, STERN, "wreck_glow", 77.77, -3.6, MAIN + 1.9, 0, 2);
		shine(c, STERN, 61.4, -1.0, MAIN + 1.6, 9);
		shine(c, STERN, 63.4, -2.6, MAIN + 1.4, 9);
		shine(c, STERN, 63.4, 3.0, -2.6, 9);
		shine(c, STERN, 69.8, -3.0, MAIN + 1.6, 8);
		shine(c, STERN, 73.2, -2.9, MAIN + 1.8, 9);
		shine(c, STERN, 76.8, -3.8, MAIN + 1.6, 9);
		// (It shines out through the holes.)
		shine(c, STERN, 74.9, 4.6, 1.4, 12);
	}

	/** A strip in the floor, unless salt lies on it; {@code quarters}: where its arrows point (0: to the nose). */
	private static void strip(Canvas c, Part p, double u, double s, int quarters, int number) {
		if (Decks.salt(p, MAIN, u, s) < 0.05) {
			put(c, p, "wreck_glow", u, s, MAIN + 0.004, quarters, number * 4);
		}
	}

	private static void shine(Canvas c, Part p, double u, double s, double v, int level) {
		Vec3 at = p.at(u, s, v);
		com.phiro.sabercraft.planet.Building.light(c, at.x, at.y, at.z, level);
	}

	/** What is on the skin outside. */
	private static void outside(Canvas c) {
		Vec3 end = STERN.at(Ship.TRANSOM[0], Ship.TRANSOM[1], Ship.TRANSOM[2]);
		c.prop("wreck_transom", end.x, end.y, end.z, 0, STERN.index);

		for (int i = 0; i < Ship.MARKS.length; i++) {
			Part p = i == 0 ? BOW : STERN;

			for (int side = i == 0 ? -1 : 1; side <= 1; side += 2) {
				Vec3 foot = Ship.markFoot(p, i, side);
				c.prop("wreck_mark", foot.x, foot.y, foot.z, 0, i * 8 + (side > 0 ? 4 : 0) + p.index);
			}
		}
	}

	/**
	 * A place aboard: along, to the side, on a floor; {@code look}: 0 to the nose, 180 to the stern, 90 to starboard (south), -90 to port.
	 */
	static void mark(Canvas c, String name, Part p, double u, double s, double floor, double look) {
		Vec3 at = p.at(u, s, floor);
		double x = Math.floor(at.x) + 0.5;
		double z = Math.floor(at.z) + 0.5;
		// On a deck: exactly on its crooked floor.
		double y = floor > MAIN - 0.5 ? p.height(x, z, floor) : c.ground(x, z, (int) Math.floor(at.y + 1.2));
		c.mark(name, x, y, z, net.minecraft.util.Mth.wrapDegrees((float) (p.yaw(true) - look)));
	}

	private static void marks(Canvas c) {
		mark(c, "wreck.ramp", BOW, 10.4, -14.2, -2.0, 90);
		mark(c, "wreck.door", BOW, 10.4, -3.6, MAIN, 90);
		mark(c, "wreck.cockpit", BOW, 5.9, 0.0, MAIN, 0);
		mark(c, "wreck.cabin", BOW, 9.9, 3.4, MAIN, 90);
		mark(c, "wreck.seats", BOW, 13.6, -0.2, MAIN, 180);
		mark(c, "wreck.boat", BOW, 22.6, 4.6, MAIN, 90);
		mark(c, "wreck.belt", BOW, 21.6, -0.2, MAIN, -90);
		mark(c, "wreck.torn", BOW, 25.6, -1.7, MAIN, 180);
		mark(c, "wreck.ladder", BOW, Decks.AFT + 0.9, Decks.LADDER, MAIN, 0);
		mark(c, "wreck.upper", BOW, 21.6, 0.5, UPPER, 0);
		mark(c, "wreck.luggage", BOW, 10.6, 0.1, UPPER, 0);
		mark(c, "wreck.list", BOW, 11.0, -2.1, MAIN, 180);
		mark(c, "wreck.nave", NAVE, 42.0, 0.0, -4.0, 180);
		mark(c, "wreck.hold", STERN, 66.4, 0.0, -4.0, 180);
		mark(c, "wreck.walk", STERN, 66.4, -4.8, MAIN, 90);
		mark(c, "wreck.galley", STERN, 61.0, -4.0, MAIN, 60);
		mark(c, "wreck.cups", STERN, 59.6, 1.6, MAIN, 180);
		mark(c, "wreck.core", STERN, 72.0, -1.0, MAIN, 90);
		mark(c, "wreck.engine", STERN, 74.4, -4.4, MAIN, 180);
		mark(c, "wreck.scorch", STERN, 74.6, 11.4, -4.0, -90);
		c.mark("wreck.ridge", 344.5, c.ground(344.5, 601.5, 68), 601.5, -118);
		c.mark("wreck.ridge.back", 332.5, c.ground(332.5, 594.5, 68), 594.5, 30);
		c.mark("travel.wreck", 384.5, c.ground(384.5, 541.5), 541.5, -20);
		c.zone("area.wreck", 352, 48, 544, 458, 74, 594, false);
		c.zone("in.wreck", 362, 53, 559.4, 386.6, 66, 571.0, true);
		c.zone("in.wreck", 426, 53, 568.8, 447.5, 66, 580.4, true);
	}
}
