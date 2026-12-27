package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/** Phase 34: The props of one place only ({@link com.phiro.sabercraft.planet.area.Cove}). Names and collision; the client draws them ({@code client.planet.prop.CoveModels}). */
public final class CoveProps {
	private CoveProps() {
	}

	static void declare() {
		// The curtains of rags before the mouth, 8 wide: long (12), short (5); the origin is their upper edge's middle.
		PropType.declare("cove_rags");
		PropType.declare("cove_rags_short");
		// What water and time did: glowing algae on a wall or a floor, wet films, stone that hangs, stands, or runs down a wall.
		PropType.declare("cove_algae");
		PropType.declare("cove_algae_floor");
		PropType.declare("cove_film");
		PropType.declare("cove_hang");
		PropType.declare("cove_stand", -0.35, 0, -0.35, 0.35, 0.85, 0.35, -0.2, 0.85, -0.2, 0.2, 1.2, 0.2);
		PropType.declare("cove_flow");
		PropType.declare("cove_puddle");
		// What people painted and pinned on the rock.
		PropType.declare("cove_birds");
		PropType.declare("cove_tally");
		PropType.declare("cove_chart_seven");
		// The corner they live in.
		PropType.declare("cove_radio", -1.35, 0, -0.45, 1.35, 0.85, 0.35, -1.35, 0.85, -0.45, 1.35, 1.9, -0.15);
		PropType.declare("cove_map", -0.95, 0, -0.7, 0.95, 0.85, 0.7);
		PropType.declare("cove_bunk", -0.55, 0, -1.1, 0.55, 0.4, 1.1, -0.55, 1.35, -1.1, 0.55, 1.6, 1.1);
		PropType.declare("cove_coffee", -0.8, 0, -0.5, 0.8, 0.95, 0.2);
		PropType.declare("cove_rack", -0.95, 0, -0.5, 0.95, 2.0, 0.05);
		PropType.declare("cove_basket", -0.7, 0, -0.7, 0.7, 0.15, 0.7);
		PropType.declare("cove_false_wall", -1.9, 0, -0.2, 1.9, 3.2, 0.45);
	}
}
