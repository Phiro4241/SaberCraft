package com.phiro.sabercraft.planet.area.oldquay;

import static com.phiro.sabercraft.planet.area.oldquay.QuayHouse.ATTIC;
import static com.phiro.sabercraft.planet.area.oldquay.QuayHouse.CELLAR;
import static com.phiro.sabercraft.planet.area.oldquay.QuayHouse.FIRST;
import static com.phiro.sabercraft.planet.area.oldquay.QuayHouse.GROUND;
import static com.phiro.sabercraft.planet.area.oldquay.QuayHouse.SECOND;

import java.util.ArrayList;
import java.util.List;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;

/**
 * Phase 34: what stands, hangs and lies in the Quay House, twice over: as it was left, and as it was on its last evening
 * (inside the overlay {@code house.night22}: lamps lit, everything whole and in its place). One list of the beds serves both.
 */
final class HouseRooms {
	/** The 29 beds: x, z of the middle, yaw (the feet's direction). Their number less one is also the number of the thing that lies there. */
	static final double[][] BEDS = new double[29][];

	static {
		int n = 0;
		double[] west = {353.75, 355.1, 360.1, 361.45, 362.8, 364.15, 365.5};
		// (The last two were pushed together, every evening.)
		double[] east = {353.65, 354.95, 356.25, 357.55, 362.45, 363.75, 365.42, 366.35};

		for (double z : west) {
			BEDS[n++] = new double[] {299.82, z, -90};
		}

		for (int i = 0; i < 7; i++) {
			BEDS[n++] = new double[] {303.2, 355.5 + i * 1.55, 90};
			BEDS[n++] = new double[] {304.78, 355.5 + i * 1.55, -90};
		}

		for (double z : east) {
			BEDS[n++] = new double[] {308.18, z, 90};
		}
	}

	private record Lamp(String id, double x, double y, double z, float yaw, int variant) {
	}

	private final Canvas c;
	/** The last evening (else: now). */
	private final boolean then;
	private final List<Lamp> lamps = new ArrayList<>();

	HouseRooms(Canvas c, boolean then) {
		this.c = c;
		this.then = then;
	}

	// --- Hands -----------------------------------------------------------------------------------------

	private void put(String id, double x, double y, double z, double yaw, int variant) {
		this.c.prop(id, x, y, z, (float) yaw, variant);
	}

	/** Only as it was. */
	private void before(String id, double x, double y, double z, double yaw, int variant) {
		if (this.then) {
			this.put(id, x, y, z, yaw, variant);
		}
	}

	/** Only as it is. */
	private void now(String id, double x, double y, double z, double yaw, int variant) {
		if (!this.then) {
			this.put(id, x, y, z, yaw, variant);
		}
	}

	private void lamp(String id, double x, double y, double z, double yaw, int variant) {
		if (this.then) {
			Building.lamp(this.c, id, x, y, z, (float) yaw, variant);
		} else {
			this.c.prop(id + "_off", x, y, z, (float) yaw, variant);
			this.lamps.add(new Lamp(id, x, y, z, (float) yaw, variant));
		}
	}

	/** Inside {@code house.lit}: a lit twin over every dead lamp of the house, and its light. */
	void lit() {
		for (Lamp l : this.lamps) {
			this.c.prop("lit_" + l.id, l.x, l.y, l.z, l.yaw, l.variant);
			double a = Math.toRadians(l.yaw);
			boolean stove = l.id.startsWith("stove");
			double out = stove ? 0.9 : 0.0;
			int level = switch (l.id) {
				case "lamp_oil_hung", "lamp_floor" -> 14;
				case "lamp_wall" -> 13;
				case "candles" -> 11;
				default -> 12;
			};
			light(this.c, l.x - Math.sin(a) * out, l.y + (l.id.equals("lamp_floor") ? 1.4 : 0.4), l.z + Math.cos(a) * out, level);
		}

		// The range in the kitchen has a fire again.
		Changes.hide(this.c, 308, GROUND, 362, 308, GROUND + 3, 365, 9);
		this.c.prop("oq_stove", 308.5, GROUND, 363.9, 90, 0);
		light(this.c, 306.8, GROUND + 0.5, 363.9, 13);
	}

	/** Inside {@code house.candle}: somebody has been here and has lit the lamps: by the stove, on the landing, beside the music box, on the stairs. */
	void candle() {
		for (Lamp l : this.lamps) {
			boolean stove = l.id.equals("lamp_table") && l.y < FIRST;
			boolean landing = l.id.equals("lamp_oil_hung") && l.x < 298 && l.y > FIRST && l.y < SECOND;
			boolean box = l.id.equals("lantern") && l.x > 298 && l.y > FIRST && l.y < SECOND;

			if (stove || landing || box) {
				this.c.prop("lit_" + l.id, l.x, l.y, l.z, l.yaw, l.variant);
				light(this.c, l.x, l.y + 0.4, l.z, landing ? 13 : 11);
			}
		}

		// And one that somebody has set down on the lowest step of the upper flight.
		Building.lamp(this.c, "lantern", 289.45, FIRST + 1, 360.3, 25);
		light(this.c, 289.5, FIRST + 2, 361.5, 13);
	}

	/** A light in the cell, or in the nearest free one round it. */
	private static void light(Canvas c, double x, double y, double z, int level) {
		int px = (int) Math.floor(x);
		int py = (int) Math.floor(y);
		int pz = (int) Math.floor(z);

		for (int[] o : new int[][] {{0, 0, 0}, {0, -1, 0}, {0, 1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}}) {
			if (c.isAir(px + o[0], py + o[1], pz + o[2])) {
				Building.light(c, px + o[0], py + o[1], pz + o[2], level);
				return;
			}
		}
	}

	// --- Rooms -----------------------------------------------------------------------------------------

	void furnish() {
		this.hall();
		this.kitchen();
		this.dining();
		this.pantry();
		this.landing();
		this.washroom();
		this.dormitory();
		this.study();
		this.school();
		this.hers();
		this.corridor();
		this.attic();
		this.cellar();

		if (!this.then) {
			this.rays();
		}
	}

	private void hall() {
		double y = GROUND;
		int full = this.then ? 8 : 0;
		// 29 hooks: ten, ten and nine.
		this.put("oq_hooks", 290.62, y, 353.5, 0, full);
		this.put("oq_hooks", 297.5, y, 354.46, 90, 2 + full);
		this.put("oq_hooks", 297.5, y, 359.6, 90, 5 + full);
		this.put("oq_boots", 290.62, y, 353.5, 0, 1 + full);
		this.put("oq_boots", 297.5, y, 354.46, 90, 2 + full);
		this.put("oq_boots", 297.5, y, 359.6, 90, 6 + full);
		this.lamp("lamp_oil_hung", 293.5, y + 3, 356.5, 0, 0);
		this.lamp("lamp_wall", 292.4, y + 1.5, 361.5, 180, 0);
		this.put("rug_long", 294.0, y, 356.2, 90, 1);
		this.put("clock_stand", 296.6, y, 353.72, 0, 1);
		this.put("notices", 291.6, y + 1.2, 361.5, 180, 3);
		this.put("settle", 292.2, y, 361.6, 180, 2);
		// The place under the stairs: a blanket for a door.
		this.put("oq_hideout", 287.95, y, 354.3, 90, 0);
		this.put("oq_blanket", 288.98, y, 354.0, 90, 0);
		this.put("toy_blocks", 290.6, y, 356.6, 20, 1);
		this.put("drawings", 287.5, y + 1.0, 353.5, 0, 6);
		this.lamp("candles", 288.2, y, 356.0, 0, 1);
		// The way to the garden.
		this.put("broom", 297.4, y, 363.2, 90, 0);
		this.put("basket", 295.8, y, 361.9, 20, this.then ? 0 : 3);
		this.lamp("lamp_wall", 297.5, y + 1.5, 365.2, 90, 1);
		this.put("bucket", 297.3, y, 366.3, 0, 0);
		this.now("toy_boat", 294.9, y, 354.9, 60, 5);
		this.now("rubble", 292.2, y, 360.2, 0, 3);
		this.now("vines_hung", 296.4, y + 3, 360.6, 0, 1);
		this.before("music_drum", 291.0, y, 358.3, 0, 1);
	}

	private void kitchen() {
		double y = GROUND;

		if (this.then) {
			this.put("oq_stove", 308.5, y, 363.9, 90, 0);
			Building.light(this.c, 306.8, y + 0.5, 363.9, 13);
		} else {
			this.put("oq_stove_off", 308.5, y, 363.9, 90, 0);
		}

		this.put("table_long", 301.7, y, 363.4, 0, 1);
		this.put("table_long", 304.32, y, 363.4, 0, 2);

		for (int i = 0; i < 2; i++) {
			this.put("bench_wood", 301.8 + i * 2.3, y, 362.35, 0, 0);

			if (this.then || i == 0) {
				this.put("bench_wood", 301.8 + i * 2.3, y, 364.45, 180, 0);
			} else {
				// (One was pushed over.)
				this.put("bench_wood", 304.9, y, 365.2, 150, 1);
			}
		}

		double t = y + 0.76;
		this.put("bread", 302.9, t, 363.4, 10, this.then ? 0 : 1);
		this.put("soup_pot", 303.9, t, 363.3, 40, 1);
		this.put("plates", 301.0, t, 363.2, 0, this.then ? 2 : 1);
		this.put("cups", 304.9, t, 363.7, 0, 1);
		this.put("meal", 301.9, t, 363.75, 0, 0);
		this.put("meal", 302.2, t, 363.05, 180, 3);
		this.put("meal", 305.3, t, 363.1, 180, 1);
		this.put("doll", 304.3, y + 0.46, 362.3, 0, 13);

		if (!this.then) {
			this.put("look_words", 304.75, t, 363.08, 180, 0);
		}

		this.lamp("lamp_table", 303.3, t, 363.6, 0, 1);
		this.lamp("lamp_oil_hung", 303.5, y + 3, 361.5, 0, 1);
		this.put("sink", 300.6, y, 366.5, 180, 0);
		this.put("counter_2", 302.1, y, 366.5, 180, 1);
		this.put("counter_2", 304.1, y, 366.5, 180, 2);
		this.put("cupboard", 306.1, y, 366.66, 180, 2);
		this.put("pots_hung", 300.6, y + 1.9, 366.5, 180, 2);
		this.put("shelf_crockery", 300.6, y + 1.5, 360.5, 0, 1);
		this.put("shelf_jars", 307.0, y + 1.5, 360.5, 0, 2);
		this.put("sacks", 300.4, y, 360.5, 0, 1);
		this.put("sack_open", 307.4, y, 360.6, 0, 4);
		this.put("barrel", 308.4, y, 360.6, 0, 1);
		this.put("wash_tub", 299.9, y, 364.6, 90, 0);
		this.put("oq_towels", 299.5, y, 364.4, -90, 8);
		this.put("basket", 306.6, y, 361.7, 0, 1);
		this.put("vines_hung", 305.5, y + 3, 365.5, 0, this.then ? 4 : 2);
		this.now("plates", 305.8, y, 364.6, 0, 1);
		this.now("rubble", 299.8, y, 362.8, 0, 6);
	}

	private void dining() {
		double y = GROUND;
		double t = y + 0.76;

		for (int i = 0; i < 3; i++) {
			double x = 300.95 + i * 2.62;
			boolean askew = !this.then && i == 2;
			this.put("table_long", x, y, 355.9 + (askew ? 0.15 : 0), askew ? 7 : 0, 4 + i);
			this.put("bench_wood", x - 0.1, y, 354.85, askew ? -20 : 0, 2 * (i % 2));
			this.put("bench_wood", x + 0.1, y, 356.95, 180, 2 * ((i + 1) % 2));
			this.put("meal", x - 0.75, t, 355.62, 180, i + 1);
			this.put("meal", x + 0.1, t, 355.62, 180, i + 2);
			this.put("meal", x + 0.8, t, 356.15, 0, i);
			this.put("meal", x - 0.2, t, 356.17, 0, i + 5);
			this.put(i == 1 ? "fruit_bowl" : "cups", x + 0.45, t, 355.9, 0, i);
		}

		this.lamp("candles", 302.3, t, 355.9, 0, 0);
		this.lamp("candles", 304.95, t, 355.9, 0, 2);
		this.lamp("lamp_oil_hung", 302.5, y + 3, 355.5, 0, 0);
		this.put("harmonium", 301.0, y, 358.5, 180, 0);
		this.put("stool", 301.0, y, 357.9, 0, 1);
		this.put("picture", 307.6, y + 1.2, 358.5, 180, 2);
		this.put("cupboard", 306.6, y, 358.66, 180, 4);
		this.put("drawings", 299.5, y + 1.1, 354.5, -90, 2);
		this.put("drawings", 299.5, y + 1.1, 358.2, -90, 8);
		this.put("kelp_pot", 308.3, y, 353.6, 0, 1);
		this.put("curtain", 301.9, y + 0.7, 353.5, 0, this.then ? 0 : 1);
		this.put("shelf_books", 304.3, y + 1.3, 353.5, 0, 3);
		this.now("vines_wall", 308.5, y + 2.6, 357.5, 90, 2);
		this.now("cups", 305.2, y, 357.7, 40, 2);
	}

	private void pantry() {
		double y = GROUND;
		this.put("shelf_jars", 287.6, y + 1.3, 366.5, 180, 1);
		this.put("shelf_jars", 291.4, y + 1.3, 365.3, 90, 3);
		this.put("barrel", 287.6, y, 366.3, 0, 0);
		this.put("barrel", 287.5, y, 365.3, 40, 2);
		this.put("sacks", 290.6, y, 366.4, 180, 2);
		this.put("sack_open", 287.6, y, 363.6, 0, 0);
		this.put("crate_open", 288.8, y, 366.3, 0, 3);
		this.put("wash_tub", 291.0, y, 363.7, 0, 1);
		this.now("crate_wood", 288.9, y, 364.6, 25, 2);
		this.before("bread", 288.9, y + 0.9, 366.3, 0, 1);
		this.lamp("lantern", 291.3, y, 364.8, 90, 0);
	}

	private void landing() {
		double y = FIRST;
		// The door frame with the notches: HeightMarks tells where each lies.
		this.put("oq_frame", QuayHouse.FRAME_X, y, QuayHouse.FRAME_Z, QuayHouse.FRAME_YAW, 0);
		this.put("oq_drawings", 297.5, y + 0.55, 354.5, 90, 1);
		this.put("oq_drawings", 297.5, y + 0.55, 360.45, 90, 2);
		this.put("oq_drawing_long", 295.6, y + 1.0, 353.5, 0, 0);
		this.put("oq_drawings", 292.4, y + 0.6, 353.5, 0, 3);
		this.put("oq_drawings", 296.4, y + 0.6, 361.5, 180, 4);
		this.lamp("lamp_oil_hung", 294.2, y + 2, 357.5, 0, 1);
		this.lamp("lamp_wall", 292.6, y + 1.3, 361.5, 180, 0);
		this.put("rug_long", 294.0, y, 357.6, 0, 2);
		// (Clear of the foot of the stairs: whoever comes down has to get past.)
		this.put("settle", 294.2, y, 361.6, 180, 5);
		this.put("chest", 296.9, y, 353.7, 0, 0);
		this.put("toy_boat", 296.7, y + 0.86, 353.7, 20, 2);
		this.put("picture", 290.3, y + 1.2, 361.5, 180, 4);
		this.put("books_stack", 296.8, y, 361.0, 30, 0);
		this.now("oq_barrier", 291.6, y, 354.3, 70, 9);
		this.now("rubble", 290.6, y, 359.4, 0, 2);
		this.now("oq_papers", 294.3, y, 359.6, 0, 5);
		this.before("kelp_pot", 290.0, y, 354.0, 0, 2);
	}

	private void washroom() {
		double y = FIRST;
		this.put("oq_wash", 289.4, y, 366.5, 180, 0);
		this.put("oq_wash", 292.6, y, 366.5, 180, 1);
		this.put("oq_towels", 288.6, y, 363.5, 0, 0);
		this.put("oq_towels", 291.0, y, 363.5, 0, 8);
		this.put("oq_towels", 296.4, y, 363.5, 0, 2);
		this.put("wash_tub", 296.6, y, 365.6, 90, 1);
		this.put("mirror", 295.4, y + 1.0, 366.5, 180, 1);
		this.put("stool", 295.4, y, 366.0, 0, 0);
		this.put("bucket", 290.98, y, 366.3, 0, this.then ? 0 : 3);
		this.put("basket", 287.6, y, 363.8, 0, 0);
		this.lamp("lamp_wall", 293.0, y + 1.3, 363.5, 0, 1);
		this.now("lichen", 292.8, y, 364.6, 0, 2);
	}

	private void dormitory() {
		double y = FIRST;

		for (int i = 0; i < BEDS.length; i++) {
			// (Every fifth form of the bed has no toy of its own: what lies there is placed by hand.)
			this.put("bed_child", BEDS[i][0], y, BEDS[i][1], BEDS[i][2], 4 + 5 * i);
			this.put("oq_thing", BEDS[i][0], y, BEDS[i][1], BEDS[i][2], i);
		}

		this.put("oq_music_box", 309.42, y + 1, 360.6, 90, 0);
		this.put("chair_wood", 307.4, y, 359.4, -110, 1);
		this.put("cushions", 308.3, y, 361.3, 0, 2);
		this.put("rug_long", 301.45, y, 358.4, 90, 0);
		this.put("rug_long", 306.45, y, 364.0, 90, 2);
		this.put("rug_round", 306.5, y, 360.2, 0, 1);
		this.put("shelf_books", 303.9, y + 1.1, 353.5, 0, 1);
		this.put("chest", 303.4, y, 353.65, 0, this.then ? 0 : 1);
		this.put("toy_blocks", 304.8, y, 353.9, 30, 0);
		this.put("drawings", 299.5, y + 1.2, 361.4, -90, 1);
		this.put("drawings", 299.5, y + 1.2, 364.2, -90, 4);
		this.put("drawings", 308.5, y + 1.2, 364.2, 90, 7);
		this.put("picture", 300.6, y + 1.2, 366.5, 180, 0);
		this.put("curtain", 303.9 - 0.4, y + 0.7, 366.5, 180, this.then ? 0 : 1);
		this.lamp("lamp_oil_hung", 301.5, y + 2, 357.5, 0, 0);
		this.lamp("lamp_oil_hung", 306.5, y + 2, 363.5, 0, 0);
		this.lamp("lantern", 309.42, y + 1, 359.5, 90, 0);
		this.now("oq_barrier", 306.4, y, 355.2, 100, 9);
		this.now("feathers", 301.6, y, 362.6, 0, 1);
		this.now("lichen", 306.6, y, 366.0, 0, 1);
	}

	private void study() {
		double y = SECOND;

		for (int i = 0; i < 4; i++) {
			this.put("bookcase", 300.0 + i * 1.26, y, 359.78, 180, i * 3 + 1);
		}

		this.put("oq_drawer_desk", 306.2, y, 355.4, -90, 0);
		this.put("chair_wood", 305.1, y, 355.4, -90, 2);
		this.lamp("lamp_table", 306.3, y + 0.78, 354.8, -90, 0);
		this.put("rug_big", 303.4, y, 356.4, 0, 0);
		this.put("map_wall", 304.0, y + 0.9, 353.5, 0, 1);
		this.put("photos", 299.5, y + 1.2, 354.4, -90, 2);
		this.put("chair_arm", 300.3, y, 353.9, -30, 1);
		this.put("table_side", 301.5, y, 353.7, 0, 1);
		this.put("cups", 301.5, y + 0.6, 353.7, 0, 0);
		this.put("chest_drawers", 308.72, y, 358.2, 90, 3);
		this.put("clock_wall", 299.5, y + 1.6, 358.6, -90, 0);
		this.put("shelf_shells", 308.5, y + 1.3, 353.8, 90, 2);
		this.put("books_stack", 307.6, y, 356.8, 20, 1);
		this.lamp("lamp_floor", 305.6, y, 358.9, 0, 0);
		this.now("books_stack", 302.4, y, 358.3, 100, 2);
		this.now("oq_papers", 303.6, y, 355.0, 0, 6);
	}

	private void school() {
		double y = SECOND;
		this.put("oq_slate", 299.5, y + 0.75, 365.0, -90, 0);

		for (int i = 0; i < 6; i++) {
			boolean askew = !this.then && (i == 1 || i == 4);
			this.put("oq_school_desk", 302.5 + (i / 2) * 1.9, y, 362.3 + (i % 2) * 2.3, askew ? -70 : -90, i);
		}

		this.put("map_wall", 304.5, y + 0.9, 361.5, 0, 2);
		this.put("shelf_books", 307.6, y + 1.2, 361.5, 0, 5);
		this.put("music_drum", 308.2, y, 362.0, 0, 0);
		this.put("lute", 308.2, y, 366.2, 150, 0);
		this.put("drawings", 304.0, y + 1.1, 366.5, 180, 9);
		this.put("toy_blocks", 300.2, y, 361.9, 0, 0);
		this.lamp("lamp_oil_hung", 303.5, y + 2, 363.5, 0, 1);
		this.now("lichen", 306.4, y, 366.0, 60, 3);
		this.before("chair_wood", 300.2, y, 363.9, -90, 0);
		this.now("chair_wood", 300.6, y, 364.2, 20, 0);
	}

	/** The room of the one who looked after them all. */
	private void hers() {
		double y = SECOND;
		this.put("bed_wood", 287.8, y, 365.4, 0, 1);
		this.put("table_side", 288.8, y, 366.5, 0, 4);
		this.lamp("lamp_table", 288.8, y + 0.6, 366.5, 0, 2);
		this.put("wardrobe", 289.3, y, 362.3, 0, this.then ? 1 : 2);
		this.put("net_table", 292.6, y, 366.3, 180, 0);
		this.put("chair_wood", 292.6, y, 365.5, 0, 1);
		this.put("chest_drawers", 296.0, y, 362.28, 0, 2);
		this.put("mirror", 296.0, y + 1.5, 362.5, 0, 0);
		this.put("photos", 294.0, y + 1.2, 362.5, 0, 1);
		this.put("chair_arm", 296.9, y, 365.6, 130, 0);
		this.put("basket", 295.7, y, 366.3, 0, 2);
		this.put("rug_round", 294.6, y, 364.4, 0, 0);
		this.put("coat_rack", 297.5, y, 364.0, 90, 3);
		this.put("cradle", 290.7, y, 364.0, 80, 1);
		this.lamp("lamp_floor", 297.3, y, 362.7, 0, 1);
	}

	private void corridor() {
		double y = SECOND;
		this.put("rug_long", 296.2, y, 356.6, 90, 1);
		this.put("airer", 291.0, y, 358.4, 80, 4);
		this.put("chest", 296.8, y, 353.8, 0, 2);
		this.put("shelf_tools", 292.6, y + 1.2, 353.5, 0, 1);
		this.put("crate_stack", 291.0, y, 354.1, 0, 0);
		this.put("picture", 297.5, y + 1.2, 358.6, 90, 6);
		this.put("picture", 296.0, y + 1.2, 360.5, 180, 3);
		this.lamp("lamp_wall", 294.0, y + 1.3, 360.5, 180, 1);
		this.now("bucket", 292.0, y, 360.0, 0, 0);
		this.now("rubble", 291.4, y, 360.2, 0, 8);
	}

	private void attic() {
		double y = ATTIC;
		this.put("oq_telescope", 307.0, y, 359.6, -98, 0);
		this.put("stool", 306.0, y, 360.3, 0, 1);
		this.put("cushions", 304.6, y, 361.4, 0, 0);
		this.put("table_low", 304.4, y, 359.4, 90, 2);
		this.put("map_wall", 304.4, y + 0.44, 359.6, 0, 1);
		this.put("chest", 301.4, y, 356.4, 10, 1);
		this.put("chest", 302.9, y, 356.1, -8, 2);
		this.put("crate_wood", 299.6, y, 363.4, 15, 1);
		this.put("crate_open", 301.0, y, 363.6, 0, 4);
		this.put("cradle", 288.4, y, 357.6, 30, 0);
		
		this.put("figurehead", 287.5, y + 0.9, 358.4, -90, 0);
		this.put("bed_child", 289.2, y, 361.4, 70, 2);
		this.put("books_stack", 306.0, y, 357.4, 0, 2);
		this.put("net_heap", 299.0, y, 365.0, 0, 0);
		this.put("rug_long", 304.4, y, 360.2, 0, 1);
		this.put("oars", 299.6, y, 356.2, 0, 1);
		this.put("toy_boat", 304.8, y + 0.42, 359.0, 30, 7);
		this.lamp("lantern", 304.3, y + 0.42, 359.72, 0, 1);
		// A theatre between the chimneys: a stage of crates, five cushions, tickets on the floor.
		this.put("stage_set", 295.8, y, 361.4, 0, 1);
		this.put("cushions", 295.0, y, 363.4, 180, 1);
		this.put("stool", 296.4, y, 363.0, 0, 2);
		this.put("chest", 293.6, y, 361.6, 60, 1);
		this.put("oq_papers", 295.2, y, 362.4, 0, 3);
		this.put("crate_stack", 298.6, y, 355.0, 0, 1);
		this.put("bed_iron", 290.6, y, 355.6, 90, 4);
		this.put("chair_arm", 292.6, y, 361.0, -60, 0);
		this.put("doll", 292.6, y + 0.44, 361.0, -60, 3);
		this.put("clock_stand", 300.6, y, 357.8, -120, 0);
		this.put("wardrobe", 289.0, y, 359.6, -70, 1);
		this.put("screen", 298.0, y, 361.2, 20, 0);
		this.lamp("candles", 305.9, y, 361.8, 0, 2);
		this.now("nest", 288.2, y, 363.6, 0, 1);
		this.now("feathers", 290.0, y, 362.6, 0, 2);
	}

	private void cellar() {
		double y = CELLAR;
		this.put("shelf_jars", 296.5, y + 1.0, 353.5, 0, 1);
		this.put("rope_coil", 290.4, y, 354.6, 0, 1);
		this.put("crate_wood", 287.6, y, 356.4, 10, 0);
		this.put("shelf_jars", 287.5, y + 1.2, 358.6, -90, 3);
		this.put("barrel", 287.6, y, 360.4, 0, 1);
		this.put("crate_small", 287.6, y + 0.9, 356.3, 40, 1);
		this.put("shelf_jars", 302.0, y + 1.0, 353.5, 0, 2);
		this.put("shelf_jars", 305.5, y + 1.0, 353.5, 0, 4);
		this.put("shelf_tools", 308.5, y + 1.0, 358.5, 90, 0);
		this.put("boat_row", 303.2, y - 0.35, 364.4, 80, 3);
		this.put("barrel_lying", 300.2, y - 0.88, 355.6, 30, 0);
		this.put("toy_boat", 297.4, y - 0.12, 355.4, 20, 0);
		this.put("toy_boat", 299.0, y - 0.12, 358.4, 100, 3);
		this.put("toy_boat", 295.4, y - 0.12, 356.0, 190, 6);
		this.put("tide_mark", 293.5, y + 0.6, 353.5, 0, 0);
		this.put("anchor", 287.4, y, 353.7, -90, 1);
		this.put("vines_hung", 300.5, GROUND - 3, 362.5, 0, 5);
		this.lamp("lantern", 294.6, y, 361.4, 0, 2);

		if (!this.then) {
			Building.light(this.c, 289.5, y + 2, 353.5, 9);
			Building.light(this.c, 295.5, y + 1, 354.5, 7);
			Building.light(this.c, 301.5, y + 1, 356.5, 9);
			Building.light(this.c, 305.5, y + 1, 362.5, 8);
			Building.light(this.c, 297.5, y + 2, 364.5, 7);
			Building.light(this.c, 292.5, y + 2, 360.5, 9);
		}
	}

	/** The pale light that comes in through broken shutters, by day and by night; without it nobody would find his way. */
	private void rays() {
		this.ray(301.9, GROUND, 353.5, 0, 0);
		this.ray(306.5, GROUND, 353.5, 0, 2);
		this.ray(304.0 - 0.4, GROUND, 366.5, 180, 0);
		this.ray(287.5, FIRST, 357.5, -90, 0);
		this.ray(289.5, FIRST, 353.5, 0, 2);
		this.ray(301.5, FIRST, 353.5, 0, 2);
		this.ray(306.5, FIRST, 353.5, 0, 2);
		this.ray(308.6, FIRST, 360.5, 90, 0);
		this.ray(303.6, FIRST, 366.5, 180, 0);
		this.ray(287.5, FIRST, 364.5, -90, 2);
		this.ray(308.5, SECOND, 356.5, 90, 2);
		this.ray(301.5, SECOND, 353.5, 0, 2);
		this.ray(302.5, SECOND, 366.5, 180, 2);
		this.ray(306.5, SECOND, 366.5, 180, 2);
		this.ray(290.5, SECOND, 366.5, 180, 2);
		this.ray(308.4, ATTIC + 0.6, 359.5, 90, 0);
		this.ray(287.5, ATTIC + 0.6, 360.5, -90, 0);
		// What the rays leave in the rooms' depth.
		for (double[] l : new double[][] {{295.5, GROUND + 2, 358.5, 8}, {291.5, GROUND + 2, 358.5, 6}, {296.5, GROUND + 2, 363.5, 7}, {301.5, GROUND + 2, 361.5, 7}, {306.5, GROUND + 2, 362.5, 8}, {305.5, GROUND + 2, 357.5, 7},
				{289.5, GROUND + 1, 364.5, 6}, {295.5, FIRST + 1, 357.5, 9}, {292.5, FIRST + 1, 356.0, 7}, {295.5, FIRST + 1, 360.5, 7}, {302.0, FIRST + 1, 360.5, 7}, {306.6, FIRST + 1, 357.0, 7}, {291.5, FIRST + 1, 364.5, 8},
				{304.0, SECOND + 1, 357.5, 7}, {296.0, SECOND + 1, 356.5, 7}, {291.0, SECOND + 1, 357.0, 6}, {304.5, SECOND + 1, 364.5, 7}, {294.0, SECOND + 1, 364.5, 8}, {302.5, ATTIC + 2, 360.0, 6}, {296.5, ATTIC + 2, 360.0, 6}}) {
			light(this.c, l[0], l[1], l[2], (int) l[3]);
		}

		// Down the hole in the roof.
		Building.light(this.c, 290.5, ATTIC + 2, 363.5, 7);
		Building.light(this.c, 293.5, GROUND + 1, 354.5, 6);
		Building.light(this.c, 296.5, GROUND + 1, 366.0, 6);
		Building.light(this.c, 293.5, SECOND + 2, 359.5, 4);
	}

	private void ray(double x, double y, double z, double yaw, int variant) {
		double a = Math.toRadians(yaw);
		light(this.c, x - Math.sin(a) * 1.6, y + 1, z + Math.cos(a) * 1.6, 7);
		this.put("oq_ray", x, y, z, yaw, variant);
	}

	// --- Names -----------------------------------------------------------------------------------------

	static void marks(Canvas c) {
		c.mark("house.gate", 293.6, Ground.F, 344.6, 0);
		c.mark("house.door", 293.8, GROUND, 351.5, 0);
		c.mark("house.hall", 295.4, GROUND, 357.6, 0);
		c.mark("house.hooks", 295.3, GROUND, 354.8, -90);
		c.mark("house.hide", 288.0, GROUND, 355.4, 180);
		c.mark("house.stairs", 288.0, GROUND, 361.3, 180);
		c.mark("house.stairs.top", 288.0, FIRST, 354.6, -90);
		c.mark("house.stairs.half", 290.4, FIRST, 358.6, -60);
		c.mark("house.kitchen", 299.8, GROUND, 361.8, -70);
		c.mark("house.kitchen.table", 303.6, GROUND, 361.4, 0);
		c.mark("house.kitchen.seat", 301.4, GROUND, 362.35, 0);
		c.mark("house.kitchen.stove", 306.4, GROUND, 363.4, -90);
		c.mark("house.dining", 303.4, GROUND, 357.9, 180);
		c.mark("house.landing", 293.4, FIRST, 356.0, -90);
		c.mark("house.frame", 295.6, FIRST, 357.5, -90);
		c.mark("house.drawings", 296.0, FIRST, 360.2, -90);
		c.mark("house.wash", 293.6, FIRST, 364.4, 0);
		c.mark("house.dorm", 299.5, FIRST, 357.5, -90);
		c.mark("house.dorm.window", 307.7, FIRST, 360.3, -90);
		c.mark("house.musicbox", 307.6, FIRST, 361.4, -90);
		c.mark("house.dorm.middle", 301.4, FIRST, 360.8, -90);
		c.mark("house.study", 304.0, SECOND, 356.6, -120);
		c.mark("house.study.drawer", 305.3, SECOND, 356.2, -90);
		c.mark("house.school", 301.3, SECOND, 363.4, -90);
		c.mark("house.hers", 293.8, SECOND, 364.0, 90);
		c.mark("house.attic", 305.6, ATTIC, 359.2, -90);
		c.mark("house.cellar", 293.6, CELLAR, 360.6, 90);

		for (int i = 0; i < BEDS.length; i++) {
			c.mark("house.beds." + (i + 1) + ".bed", BEDS[i][0], FIRST + 0.42, BEDS[i][1], (float) BEDS[i][2]);
		}

		c.zone("in.house", 286, 76, 352, 310, 108, 368, true);
		c.zone("in.house.cellar", 286, 76, 352, 310, 84, 368, true);
		c.zone("in.house.hall", 286, 84, 352, 298, 89, 368, true);
		c.zone("in.house.dining", 299, 84, 352, 310, 89, 359, true);
		c.zone("in.house.kitchen", 299, 84, 360, 310, 89, 368, true);
		c.zone("in.house.landing", 286, 89, 352, 298, 93, 362, true);
		c.zone("in.house.wash", 286, 89, 363, 298, 93, 368, true);
		c.zone("in.house.dorm", 299, 89, 352, 311, 93, 368, true);
		c.zone("in.house.study", 299, 93, 352, 310, 97, 360, true);
		c.zone("in.house.school", 299, 93, 361, 310, 97, 368, true);
		c.zone("in.house.attic", 286, 97, 352, 310, 108, 368, true);
	}
}
