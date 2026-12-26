package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/** Phase 34: The props of one place only ({@link com.phiro.sabercraft.planet.area.Lighthouse}). Names and collision; the client draws them ({@code client.planet.prop.LighthouseModels}). */
public final class LighthouseProps {
	private LighthouseProps() {
	}

	static void declare() {
		// The lamp room: the great lens on its foot (and its light, laid over it), the mirror wall behind it, the three small mirrors.
		PropType.declare("light_lens", -0.95, 0, -0.95, 0.95, 3.3, 0.95);
		PropType.declare("light_lens_glow");
		PropType.declare("light_reflector", -1.9, 0, -0.35, 1.9, 3.1, 0.1);
		PropType.declare("light_mirror", -0.3, 0, -0.3, 0.3, 1.9, 0.3);
		// Rays: level along +z (variant & 7: length - 1), falling (the same), a wide one in the open (variant: which piece of eight blocks), a spot on the floor.
		PropType.declare("light_beam");
		PropType.declare("light_fall");
		PropType.declare("light_beam_wide");
		PropType.declare("light_pool");
		PropType.declare("light_compass");
		PropType.declare("light_clockwork", -1.0, 0, -0.45, 1.0, 1.9, 0.45);

		// What leads a hand: a rope with knots along a wall (the origin's height is the hand's), a tea board where all has its place.
		PropType.declare("guide_rope_2");
		PropType.declare("tea_board");
		PropType.declare("shell_chime");
		PropType.declare("boat_shelf");
		PropType.declare("boat_bench", -1.45, 0, -0.35, 1.45, 0.46, 0.35, -1.6, 0.46, -0.5, 1.6, 1.0, -0.3);
		PropType.declare("light_trough", -0.65, 0, -0.22, 0.65, 0.45, 0.22);
		PropType.declare("veg_row", -1.0, 0, -0.35, 1.0, 0.22, 0.35);

		// The climb: nets, ladders (looks only: something to climb has to be there in blocks), nests, a boat hung on ropes, the hoist's basket.
		PropType.declare("cargo_net_4");
		PropType.declare("rope_ladder_2");
		PropType.declare("ladder_wood_2");
		// (Two cells wide; the variant is its height in blocks. The pole that carries a red pennant of the way: PennantModel flies them.)
		PropType.declare("ladder_broad");
		PropType.declare("pennant_pole");
		// The sheaves and the rope over a lift ({@code LighthouseModels.hoistRig}); hangs from a beam.
		PropType.declare("hoist_rig");
		PropType.declare("nest", -0.35, 0, -0.35, 0.35, 0.2, 0.35);
		PropType.declare("nest_big", -0.8, 0, -0.8, 0.8, 0.35, 0.8);
		PropType.declare("feathers");
		PropType.declare("boat_on_ropes", -0.62, 0, -1.6, 0.62, 0.36, 1.35);
		PropType.declare("hoist_basket", -0.6, 0, -0.6, 0.6, 0.12, 0.6);
	}
}
