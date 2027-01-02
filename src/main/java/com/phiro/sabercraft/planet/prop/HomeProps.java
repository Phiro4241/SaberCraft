package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/**
 * Phase 34: Props of rooms people live in and of places where they trade: furniture, kitchens, cloths, lamps, toys, music,
 * the medic's things, bars, market stalls. Names and collision; the client draws them ({@code client.planet.prop.HomeModels}).
 *
 * <p>Placed like all props: foot's middle at the origin, front to +z (whoever sits at a desk or stands at a bar is at +z),
 * things on walls and things that stand against one with their back at z = -0.5. Beds lie along z with the head at -z; only the
 * box bed lies along x, open to +z, its head at +x.
 *
 * <p>Heights for whoever sits, lies or puts something down: chairs, stools, settles 0.46, bar stools 0.78; beds 0.55
 * (iron and wood), 0.65 (box), 0.42 (child), 0.42 and 1.4 (bunk), hammock 0.75, the medic's bed 0.72; tables and the
 * net table 0.76, desk 0.78, low table 0.42, side table 0.6, worktops, stalls and the droid bench 0.9, bars 1.08. The
 * small things (cups, plates, meal, bread, fish_plate, fruit_bowl, soup_pot, kettle, lamp_table, candles, radio, books_stack,
 * toys, bar_taps, accordion) are made to be placed at such a height.
 *
 * <p>Lamps and stoves have a dead twin with {@code _off}; the light itself comes from blocks one puts there.
 */
public final class HomeProps {
	private HomeProps() {
	}

	static void declare() {
		// Tables and seats.
		PropType.declare("table_plank", -0.8, 0.66, -0.45, 0.8, 0.76, 0.45, -0.76, 0, -0.41, -0.66, 0.66, 0.41, 0.66, 0, -0.41, 0.76, 0.66, 0.41);
		PropType.declare("table_round", -0.5, 0.68, -0.5, 0.5, 0.76, 0.5, -0.15, 0, -0.15, 0.15, 0.68, 0.15);
		PropType.declare("table_long", -1.3, 0.66, -0.47, 1.3, 0.76, 0.47, -1.05, 0, -0.36, -0.95, 0.66, 0.36, 0.95, 0, -0.36, 1.05, 0.66, 0.36);
		PropType.declare("table_low", -0.5, 0, -0.34, 0.5, 0.42, 0.34);
		PropType.declare("table_side", -0.25, 0, -0.22, 0.25, 0.6, 0.22);
		PropType.declare("chair_wood", -0.21, 0, -0.21, 0.21, 0.46, 0.21);
		PropType.declare("chair_little", -0.13, 0, -0.13, 0.13, 0.28, 0.13);
		PropType.declare("chair_arm", -0.42, 0, -0.38, 0.42, 0.45, 0.36, -0.4, 0.45, -0.45, 0.4, 1.0, -0.2);
		PropType.declare("stool", -0.19, 0, -0.19, 0.19, 0.46, 0.19);
		PropType.declare("stool_bar", -0.19, 0, -0.19, 0.19, 0.78, 0.19);
		PropType.declare("settle", -0.9, 0, -0.32, 0.9, 0.48, 0.25, -0.9, 0.48, -0.32, 0.9, 1.25, -0.22);

		// Beds.
		PropType.declare("bed_wood", -0.52, 0, -1.03, 0.52, 0.52, 1.03, -0.52, 0.52, -1.03, 0.52, 1.05, -0.95);
		PropType.declare("bed_iron", -0.48, 0, -1.0, 0.48, 0.5, 1.0, -0.48, 0.5, -1.0, 0.48, 1.0, -0.94);
		PropType.declare("bed_box",
				-1.08, 0, -0.66, 1.08, 0.64, 0.62, -1.08, 0.64, -0.7, 1.08, 2.2, -0.62, -1.08, 0.64, -0.66, -1.0, 2.2, 0.66, 1.0, 0.64, -0.66, 1.08, 2.2, 0.66,
				-1.1, 2.14, -0.7, 1.1, 2.24, 0.7);
		PropType.declare("bed_child", -0.38, 0, -0.75, 0.38, 0.42, 0.75);
		PropType.declare("bed_bunk", -0.49, 0, -1.03, 0.49, 0.45, 1.03, -0.49, 1.15, -1.03, 0.49, 1.42, 1.03, -0.49, 0.45, -1.03, 0.49, 1.85, -0.95, -0.49, 0.45, 0.95, 0.49, 1.75, 1.05);
		PropType.declare("hammock");
		PropType.declare("cradle", -0.3, 0, -0.42, 0.3, 0.55, 0.42);

		// Cupboards and shelves.
		PropType.declare("wardrobe", -0.56, 0, -0.28, 0.56, 2.1, 0.25);
		PropType.declare("chest_drawers", -0.5, 0, -0.24, 0.5, 0.95, 0.25);
		PropType.declare("cupboard", -0.64, 0, -0.25, 0.64, 0.9, 0.25, -0.64, 0.9, -0.25, 0.64, 2.05, 0.03);
		PropType.declare("bookcase", -0.56, 0, -0.18, 0.56, 2.06, 0.17);

		for (String things : new String[] {"books", "jars", "shells", "tools", "crockery"}) {
			PropType.declare("shelf_" + things);
		}

		// The kitchen.
		for (String dead : new String[] {"", "_off"}) {
			PropType.declare("stove_iron" + dead, -0.65, 0, -0.38, 0.65, 0.86, 0.38);
			PropType.declare("stove_small" + dead, -0.27, 0, -0.27, 0.27, 0.86, 0.29);
			PropType.declare("stove_tiled" + dead, -0.75, 0, -0.5, 0.75, 0.44, 0.45, -0.5, 0.44, -0.5, 0.5, 2.2, 0.3);
		}

		PropType.declare("counter_1", -0.5, 0, -0.5, 0.5, 0.9, 0.08);
		PropType.declare("counter_2", -1.0, 0, -0.5, 1.0, 0.9, 0.08);
		PropType.declare("sink", -0.5, 0, -0.5, 0.5, 0.86, 0.12);
		PropType.declare("kettle");
		PropType.declare("pots_hung");
		PropType.declare("cups");
		PropType.declare("cup_row");
		PropType.declare("plates");
		PropType.declare("meal");
		PropType.declare("bread");
		PropType.declare("fish_plate");
		PropType.declare("fruit_bowl");
		PropType.declare("soup_pot");
		PropType.declare("basket", -0.3, 0, -0.24, 0.3, 0.36, 0.24);
		PropType.declare("wash_tub", -0.5, 0, -0.38, 0.5, 0.36, 0.38);

		// On floors and walls.
		PropType.declare("rug_long");
		PropType.declare("rug_big");
		PropType.declare("rug_round");
		PropType.declare("cushions");
		PropType.declare("screen", -0.85, 0, -0.12, 0.9, 1.72, 0.12);
		PropType.declare("chest", -0.49, 0, -0.28, 0.49, 0.55, 0.28);
		PropType.declare("books_stack");
		PropType.declare("curtain");
		PropType.declare("mirror");
		PropType.declare("clock_wall");
		PropType.declare("clock_stand", -0.28, 0, -0.2, 0.28, 2.0, 0.2);
		PropType.declare("picture");
		PropType.declare("drawings");
		PropType.declare("photos");
		PropType.declare("coat_rack");
		PropType.declare("map_wall");

		// Lamps and candles.
		for (String dead : new String[] {"", "_off"}) {
			PropType.declare("lamp_table" + dead);
			PropType.declare("lamp_floor" + dead, -0.12, 0, -0.12, 0.12, 1.6, 0.12);
			PropType.declare("lamp_oil_hung" + dead);
			PropType.declare("candles" + dead);
			PropType.declare("holo_table" + dead, -0.42, 0, -0.42, 0.42, 0.82, 0.42);
		}

		PropType.declare("altar", -0.5, 0, -0.46, 0.5, 0.68, 0.22);

		// Toys, music, work.
		PropType.declare("toy_boat");
		PropType.declare("doll");
		PropType.declare("toy_blocks");
		PropType.declare("lute", -0.16, 0, -0.25, 0.16, 1.0, 0.18);
		PropType.declare("accordion");
		PropType.declare("music_drum", -0.27, 0, -0.27, 0.27, 0.6, 0.27);
		PropType.declare("harmonium", -0.62, 0, -0.32, 0.62, 1.05, 0.33);
		PropType.declare("net_table", -0.75, 0, -0.35, 0.75, 0.76, 0.35);
		PropType.declare("desk_papers", -0.7, 0, -0.35, 0.7, 0.78, 0.33);
		PropType.declare("desk_things");
		PropType.declare("radio");

		// The medic, bars, the stage, the droid bench.
		PropType.declare("medicine_cabinet");
		PropType.declare("med_bed", -0.43, 0, -1.03, 0.43, 0.7, 1.05);
		PropType.declare("drip_stand", -0.08, 0, -0.08, 0.08, 1.8, 0.08);
		PropType.declare("bar_counter_1", -0.5, 0, -0.32, 0.5, 1.08, 0.36);
		PropType.declare("bar_counter_2", -1.0, 0, -0.32, 1.0, 1.08, 0.36);
		PropType.declare("bar_corner", -0.5, 0, -0.32, 0.3, 1.08, 0.36);
		PropType.declare("bar_taps");
		PropType.declare("bottle_shelf", -1.0, 0, -0.5, 1.0, 0.89, -0.08, -1.0, 0.89, -0.5, 1.0, 2.05, -0.28);
		PropType.declare("stage_set", -1.6, 0, -1.0, 1.6, 0.28, 1.0, -1.25, 0.28, -0.7, -0.65, 0.9, -0.05);
		PropType.declare("droid_bench", -1.0, 0, -0.45, 1.0, 0.9, 0.27, -1.0, 0.9, -0.45, 1.0, 1.5, -0.4);

		// Market stalls.
		PropType.declare("stall_empty", -1.2, 0, -0.05, 1.2, 0.9, 0.68);
		PropType.declare("stall_fish", -1.2, 0, -0.1, 1.2, 0.9, 0.7);
		PropType.declare("stall_spices", -1.15, 0, -0.17, 1.15, 0.74, 0.5);
		PropType.declare("stall_scrap", -1.2, 0, -0.2, 1.2, 0.9, 0.62);
		PropType.declare("stall_cloth", -1.5, 0.1, -0.45, 1.5, 2.1, -0.35, -1.4, 0, 0, 1.4, 0.9, 0.62);
		PropType.declare("mirror_tall", -0.44, 0, -0.25, 0.44, 1.95, 0.12);
		PropType.declare("clothes_stand", -0.28, 0, -0.2, 0.28, 1.8, 0.2);
		PropType.declare("stall_fruit", -1.2, 0, -0.15, 1.2, 0.8, 0.7);
		PropType.declare("stall_curios", -1.0, 0, -0.45, 1.0, 0.9, 0.5);
	}
}
