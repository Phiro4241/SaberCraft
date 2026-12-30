package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/**
 * Phase 34: what only the dock and the quay of Keelhaven have: the great lamp, girders of any length, the slip's rails, the frames of a
 * ship being taken apart, what stands on an old bridge, a checkpoint, a training deck, a droid yard. Names and collision; the
 * client draws them ({@code client.planet.prop.DockModels}).
 */
public final class DockProps {
	private DockProps() {
	}

	/**
	 * The variant of {@code lattice}, a piece of girder placed by its middle, running along +z.
	 *
	 * @param length 1 to 8 blocks; {@code pitch} degrees upwards, 0 to 90
	 * @param width  0 slim (0.4), 1 (0.8), 2 (1.3), 3 broad (1.9)
	 * @param taper  0 none, 1 to a point at its end, 2 at its start
	 * @param paint  0 ochre, 1 teal, 2 red, 3 white, 4 rust, 5 grey
	 */
	public static int lattice(int length, int pitch, int width, int taper, int paint) {
		return Math.clamp(length, 1, 8) - 1 | Math.clamp(pitch, 0, 90) << 3 | (width & 3) << 10 | (taper & 3) << 12 | (paint & 7) << 14;
	}

	static void declare() {
		// The lamp: post and head are two props, the head 7.3 above the post's foot.
		PropType.declare("quay_lamp_post", -0.42, 0, -0.42, 0.42, 1.2, 0.42, -0.2, 1.2, -0.2, 0.2, 7.3, 0.2);
		PropType.declare("quay_lamp_head");
		PropType.declare("quay_lamp_head_lit");
		// Lines and girders between two points (DockKit).
		PropType.declare("lattice");
		PropType.declare("span_wire");
		PropType.declare("span_hawser");
		// The slip.
		PropType.declare("slip_rail_4");
		PropType.declare("slip_cradle", -1.5, 0, -2.2, -1.1, 0.5, 2.2, 1.1, 0, -2.2, 1.5, 0.5, 2.2, -1.5, 0.2, -1.7, 1.5, 0.5, -1.3, -1.5, 0.2, 1.3, 1.5, 0.5, 1.7);
		PropType.declare("davit", -0.12, 0, -0.12, 0.12, 2.4, 0.12);
		// The ship in the hall.
		PropType.declare("ship_frame", -3.7, 1.6, -0.12, -3.3, 6.4, 0.12, 3.3, 1.6, -0.12, 3.7, 6.4, 0.12);
		// A bridge, a lookout.
		PropType.declare("dock_wheel", -0.35, 0, -0.25, 0.35, 1.3, 0.25);
		PropType.declare("engine_telegraph", -0.18, 0, -0.18, 0.18, 1.15, 0.18);
		PropType.declare("dock_telescope", -0.2, 0, -0.2, 0.2, 1.2, 0.2);
		PropType.declare("harbour_book", -0.35, 0, -0.25, 0.35, 1.05, 0.25);
		PropType.declare("bench_note");
		PropType.declare("coil_big");
		PropType.declare("coil_shiny");
		PropType.declare("plan_table", -0.6, 0, -0.42, 0.6, 0.77, 0.42);
		PropType.declare("dock_letters");
		PropType.declare("gate_gear");
		// The checkpoint.
		PropType.declare("checkpoint_barrier", -2.75, 0, -0.25, -2.25, 1.1, 0.25, -2.3, 0.85, -0.06, 2.4, 1.05, 0.06);
		PropType.declare("checkpoint_barrier_up", -2.75, 0, -0.25, -2.25, 1.1, 0.25);
		PropType.declare("checkpoint_scanner", -1.5, 0, -0.3, -1.2, 2.6, 0.3, 1.2, 0, -0.3, 1.5, 2.6, 0.3);
		PropType.declare("checkpoint_sign");
		// The training deck and the droid yard.
		PropType.declare("training_dummy", -0.2, 0, -0.2, 0.2, 1.8, 0.2);
		PropType.declare("practice_rack", -0.8, 0, -0.25, 0.8, 1.3, 0.25);
		PropType.declare("droid_husk", -0.3, 0, -0.3, 0.3, 1.5, 0.3);
		PropType.declare("droid_parts", -0.55, 0, -0.35, 0.55, 0.5, 0.35);
		PropType.declare("jack_stand", -0.6, 0, -0.35, 0.6, 0.1, 0.35, -0.65, 0.1, -0.2, 0.65, 0.45, 0.2);
		PropType.declare("kite");
	}
}
