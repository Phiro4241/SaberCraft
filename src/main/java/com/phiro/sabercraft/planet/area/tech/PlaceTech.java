package com.phiro.sabercraft.planet.area.tech;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.prop.TechProps;

/**
 * Phase 34: the technology of the other places, each called when the place stands ({@link TechKit}). What people live from decides what they have: up in the town
 * instruments and signs, in the village on stilts water out of the fog, at the lighthouse eyes and ears. The fort and the station have their own
 * machines already: only little is added there.
 */
public final class PlaceTech {
	private PlaceTech() {
	}

	/** The upper town: the hall, the school, the well. */
	public static void upper(Canvas c) {
		TechKit kit = new TechKit(c, 3402);
		kit.projector(219.5, 100, 243.4, 90.0F, TechProps.GLOBE, TechProps.CHART, TechProps.NEWS);
		kit.stand("guide_post", 221.4, 100, 240.9, 0.0F, 2);
		kit.stand("condenser", 207.4, 100, 233.0, 0.0F, 2);
		kit.stand("terminal", 221.6, 100, 226.4, 180.0F, 1);
		// (The house of names, whose walls are a ship, and the hall's clock keep their faces.)
		Facades houses = new Facades(kit, 140, 200, 236, 336).spare(207, 103, 206, 211, 110, 208).spare(178, 96, 262, 210, 132, 322).spare(210, 113, 222, 220, 124, 227).spare(209, 102, 223, 211, 107, 226);
		houses.doors(98, 112, 0.3);
		houses.walls(98, 124, 0.4, 2.5);
		houses.roofs(106, 0.05, 8.0);
	}

	/** The lighthouse: on the court and in the rooms of the tower; the way up and where the wind blows stay as they are. */
	public static void lighthouse(Canvas c) {
		TechKit kit = new TechKit(c, 3403);
		kit.stand("fog_mast", 461.4, 112, 233.6, 0.0F, 1);
		kit.stand("terminal", 455.4, 112, 232.4, 180.0F, 2);
		// What the watch sees from up here: the beam's sweep and a chart of the sea floor.
		kit.stand("holo_stand", 472.6, 125, 229.6, 150.0F, TechProps.CHART + 8);
		kit.turns(TechProps.GLOBE, TechProps.SHIP);
		Facades houses = new Facades(kit, 459, 214, 486, 240);
		houses.doors(112, 113, 1.0);
		houses.walls(112, 131, 0.1, 3.4);
	}

	/** Mistwharf: masts that comb the fog, and what the water is sold with. */
	public static void mistwharf(Canvas c) {
		TechKit kit = new TechKit(c, 3404);
		kit.projector(541.6, 78, 404.4, 90.0F, TechProps.FISH, TechProps.PRICES);
		kit.stand("guide_post", 533.4, 78, 398.4, 0.0F, 3);
		kit.stand("condenser", 533.4, 78, 409.4, 0.0F, 0);
		kit.stand("fog_mast", 555.4, 77, 413.4, 0.0F, 2);
		kit.stand("charger", 505.4, 76, 407.4, 180.0F, 0);
		Facades houses = new Facades(kit, 490, 344, 596, 450);
		houses.doors(74, 84, 0.4);
		houses.walls(75, 92, 0.24, 2.6);
		houses.roofs(80, 0.07, 6.0);
		kit.dark("mist.burnt");
	}

	/** The customs fort: a warning before its gate, little else. */
	public static void fort(Canvas c) {
		TechKit kit = new TechKit(c, 3405);
		kit.projector(374.4, 106, 108.6, 90.0F, TechProps.WARNING);
	}

	/** Station Dusk: a chart in its lobby. */
	public static void dusk(Canvas c) {
		TechKit kit = new TechKit(c, 3406);
		kit.projector(664.4, 140, 101.4, 0.0F, TechProps.GLOBE, TechProps.SHIP);
	}

	/** The gauge station: what it measures is seen. */
	public static void gauge(Canvas c) {
		TechKit kit = new TechKit(c, 3407);
		kit.stand("holo_stand", 164.0, 44, 632.6, 180.0F, TechProps.CHART);
		kit.stand("transformer", 174.6, 52, 642.4, 0.0F, 2);
		Facades houses = new Facades(kit, 140, 606, 206, 670).spare(169, 53, 632, 175, 60, 640);
		houses.doors(38, 53, 1.0);
		houses.walls(50, 70, 0.2, 3.0);
	}

	/** The old quay: what was left behind when people moved away; most of it has no power any more. */
	public static void oldQuay(Canvas c) {
		TechKit kit = new TechKit(c, 3408);
		Facades houses = new Facades(kit, 256, 322, 372, 408).dead();
		houses.doors(83, 86, 0.0);
		houses.walls(84, 100, 0.12, 3.6);
	}
}
