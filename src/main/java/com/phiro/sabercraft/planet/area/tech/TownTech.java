package com.phiro.sabercraft.planet.area.tech;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.prop.TechProps;

/** Phase 34: the technology of the harbour town: the dock, the gate, the square, the market, the quay ({@link TechKit}). Called when both halves of the town stand. */
public final class TownTech {
	private TownTech() {
	}

	public static void build(Canvas c) {
		TechKit kit = new TechKit(c, 3401);
		dock(kit);
		square(kit);
		market(kit);
		kitchen(kit);
		quay(kit);
		Facades houses = new Facades(kit, 236, 196, 352, 322);
		houses.doors(80, 92, 0.35);
		houses.walls(83, 104, 0.3, 2.4);
		// (The way over the market, see TownRoofs, stays as free as it was.)
		houses.spare(282, 92, 247, 289, 101, 262).spare(271, 92, 256, 283, 105, 284).spare(262, 92, 268, 272, 100, 280).spare(288, 90, 279, 296, 108, 287).spare(264, 97, 226, 272, 104, 232);
		houses.roofs(92, 0.06, 7.0);
		kit.dark("town.lamps.out");
	}

	/** The dry dock: what one sees first when one comes down the ship's ramp. */
	private static void dock(TechKit kit) {
		// The table of routes, seen from the ramp; other pictures can be asked for, see voyage.Devices. (Nothing of all this may stand where the story has somebody or a
		// camera: the preview's --views says so.)
		kit.projector(308.2, 80, 224.9, -90.0F, TechProps.ROUTES, TechProps.CHART, TechProps.SHIP);
		// Power on the west side.
		kit.against("cell_rack", 306, 80, 211, EAST, 1);
		// Under the first arch somebody has a sled open.
		kit.stand("sled_open", 311.0, 80, 208.4, 0.0F, 1);
		kit.stand("tool_trolley", 308.8, 80, 207.4, 70.0F, 1);
		// The fuel place in the south.
		kit.against("terminal", 329, 80, 239, NORTH, 3 + 12);
		// (Not before the foot of the stairs behind it.)
		kit.against("transformer", 317, 80, 239, NORTH, 1);
		kit.stand("crate_lit", 340.9, 80, 234.4, 96.0F, 3);
		kit.stand("loading_arm", 324.6, 80, 235.4, 0.0F, 1);
		kit.stand("crate_lit", 320.2, 80, 236.4, 8.0F, 7);
		kit.stand("tool_trolley", 317.4, 80, 236.6, 160.0F, 0);
		// The stairs up to the gate.
		kit.stand("ground_stripes", 308.3, 80, 237.5, 90.0F, 2);
		kit.stand("post_light", 308.4, 80, 234.6, 0.0F, 2);
		kit.stand("post_light", 308.4, 80, 239.6, 0.0F, 2);
		// Light along the walls: by night one finds the way to the stairs, and what stands along them.
		kit.lights(313, 239, 333, 239, 82.3, NORTH, 6, 0);
		kit.lights(306, 214, 306, 230, 82.0, EAST, 7, 0);
		new Facades(kit, 303, 204, 344, 242).also(OsmaraBlocks.BARNACLE_STONE, OsmaraBlocks.ALGAE_CRUST).walls(80, 86, 0.4, 2.6);
	}

	/** Behind the gate and on the square before the bell tower. */
	private static void square(TechKit kit) {
		kit.stand("guide_post", 286.4, 87, 234.6, 0.0F, 0);
		kit.projector(287.1, 87, 232.2, 0.0F, TechProps.NEWS, TechProps.GLOBE);
		kit.against("condenser", 262, 87, 242, EAST, 1);
	}

	/** The market and the bar at its end. */
	private static void market(TechKit kit) {
		kit.stand("holo_stand", 290.9, 86, 263.4, 90.0F, TechProps.PRICES + 16);
		kit.wallThing("holo_sign", 295, 88.2, 273, NORTH, TechProps.FISH | 8);
		kit.wallThing("wall_strip", 289, 89.6, 273, NORTH, 0);
		kit.wallThing("wall_strip", 294, 88.8, 273, NORTH, 8);
		kit.against("vending", 296, 86, 273, NORTH, 0);
	}

	/** The bar's kitchen, seen through the hatch: what cooks, the orders on the wall, light over the board. */
	private static void kitchen(TechKit kit) {
		kit.stand("cooker", 296.5, 84, 288.46, -90.0F, 2);
		kit.wallThing("wall_screen", 301, 85, 287, SOUTH, 0);
		kit.lights(297, 290, 299, 290, 86.4, NORTH, 9, 0);
	}

	/** The quay from the market to the mole. */
	private static void quay(TechKit kit) {
		kit.stand("guide_post", 311.6, 86, 264.4, 0.0F, 1);
		kit.against("vending", 308, 86, 260, SOUTH, 1);
		kit.stand("charger", 320.4, 86, 284.6, 0.0F, 1);
		kit.stand("tool_trolley", 325.4, 86, 298.4, 200.0F, 2);

		kit.stand("post_light", 330.0, 86, 262.4, 0.0F, 0);
		// (Before the lamp's square people stand and films look: no third one there.)
		kit.stand("post_light", 335.0, 86, 262.6, 0.0F, 0);
	}
}
