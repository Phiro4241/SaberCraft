package com.phiro.sabercraft.planet.prop;

import java.util.List;

import com.phiro.sabercraft.planet.PropType;

/**
 * Phase 34: the technology of the planet's harbours: door frames with their panels, cladding, machines on walls and roofs, projectors, signs in the planet's own
 * script. Names, collision and what their numbers mean; the client draws them ({@code client.planet.prop.TechModels}). What hangs on a wall has its back at
 * z = -0.5, like all props.
 *
 * <p>The look is the same everywhere: enamelled sheet on dark frames, a lamp that says teal: ready or open, amber: waits or shut, red: locked or danger; white-blue is
 * a picture of light.
 */
public final class TechProps {
	/** What the signs can say (their number is the place in this list); letters, numbers and spaces only. */
	public static final List<String> WORDS = List.of("DOCK 1", "DOCK 2", "DOCK 3", "HARBOUR", "MARKET", "BRINE BAR", "KITCHEN", "UPPER TOWN", "LIGHTHOUSE", "SALT ROAD", "OLD QUAY", "WORKSHOP", "HEALER",
			"HARBOUR MASTER", "GATE", "SCHOOL", "ARCHIVE", "MISTWHARF", "STAIRS", "WATER", "POWER", "STORE 4", "STORE 7", "STORE 9", "NO ENTRY", "KEEP CLEAR", "GAUGE 9", "GAUGE 4", "PUMP HOUSE",
			"BOATS", "INN", "BREAD", "LAMPS", "NETS", "SAILS", "KEEPER", "LOADING", "HIGH VOLTAGE", "OPEN", "CLOSED", "KEELHAVEN", "RIB VALLEY");

	/** The pictures of light a projector can show. */
	public static final int GLOBE = 0;
	public static final int SHIP = 1;
	public static final int CHART = 2;
	public static final int NEWS = 3;
	public static final int FISH = 4;
	public static final int PRICES = 5;
	public static final int WARNING = 6;
	public static final int ROUTES = 7;

	/** What a panel's screen shows. */
	public static final int DOOR = 0;
	public static final int LOG = 1;
	public static final int RADAR = 2;
	public static final int WAVE = 3;
	public static final int TIDE = 4;
	public static final int TICKER = 5;

	/** The guide posts: for each its plates from above, each a word and the way its arrow points (degrees clockwise from east on a map, when the post is not turned). */
	public static final List<int[][]> GUIDES = List.<int[][]>of(
			// Keelhaven, before the dock's gate, on the town's side.
			guide("DOCK 1", 0, "HEALER", 215, "UPPER TOWN", 180, "MARKET", 135),
			// The quay before the harbour master's house.
			guide("LIGHTHOUSE", 345, "MARKET", 180, "BRINE BAR", 160, "DOCK 1", 235),
			// The upper town's square, before the gate to the stairs.
			guide("STAIRS", 0, "SCHOOL", 125, "WATER", 200),
			// Mistwharf's square.
			guide("BOATS", 85, "INN", 260, "NETS", 10, "SAILS", 160));

	/** Added to any of these things' numbers: its lamps, screens and pictures are out (where the power is gone). */
	public static final int DARK = 1 << 21;
	private static final java.util.Set<String> IDS = new java.util.HashSet<>();

	private TechProps() {
	}

	/** Whether a kind of prop is one of these. */
	public static boolean ours(String id) {
		return IDS.contains(id);
	}

	private static PropType add(String id, double... boxes) {
		IDS.add(id);
		return PropType.declare(id, boxes);
	}

	private static int[][] guide(Object... plates) {
		int[][] out = new int[plates.length / 2][];

		for (int i = 0; i < out.length; i++) {
			out[i] = new int[] {WORDS.indexOf((String) plates[i * 2]), (Integer) plates[i * 2 + 1]};
		}

		return out;
	}

	/** A sign's number: what it says, its enamel 0..5 (sea, blue, red, green, sand, dark). */
	public static int word(String word, int enamel) {
		int at = WORDS.indexOf(word);

		if (at < 0) {
			throw new IllegalArgumentException("No such word: " + word);
		}

		return at << 3 | enamel;
	}

	/**
	 * A door frame's number. {@code wide}: 1 or 2 cells; {@code tall}: the free height in halves of a block (4: two blocks); {@code lamp}: 0 amber, 1 red, 2 teal, 3 white;
	 * {@code panel}: 0 none, 1 on its right as one stands before it, 2 on its left; {@code enamel} 0..5; {@code head}: whether there is room for the head piece.
	 */
	public static int frame(int wide, int tall, int lamp, int panel, int enamel, boolean head) {
		return wide - 1 | lamp << 1 | panel << 3 | enamel << 5 | (head ? 0 : 1) << 8 | tall << 9;
	}

	static void declare() {
		// On walls.
		PropType frame = add("door_frame", -0.72, 0, -0.5, -0.5, 2.3, -0.36, 0.5, 0, -0.5, 0.72, 2.3, -0.36);
		frame.form(2, 1, -1.22, 0, -0.5, -1.0, 2.3, -0.36, 1.0, 0, -0.5, 1.22, 2.3, -0.36);
		add("wall_panel", -0.2, 0.75, -0.5, 0.2, 1.4, -0.36);
		add("wall_screen", -0.5, 0.7, -0.5, 0.5, 1.5, -0.36);
		add("wall_fins", -0.45, 0, -0.5, 0.45, 0.8, -0.32);
		add("wall_plate");
		add("wall_strip");
		add("wall_box", -0.42, 0, -0.5, 0.42, 0.95, -0.16);
		add("wall_sign");
		add("wall_number");
		add("wall_arms");
		add("holo_sign");
		add("wall_flag");

		// On roofs and masts.
		add("fog_mast", -0.42, 0, -0.42, 0.42, 0.95, 0.42, -0.08, 0.95, -0.08, 0.08, 4.8, 0.08);
		add("roof_pod", -0.8, 0, -0.8, 0.8, 0.55, 0.8, -0.55, 0.55, -0.55, 0.55, 0.85, 0.55);
		add("roof_fins", -0.6, 0, -0.4, 0.6, 0.85, 0.4);
		add("roof_pipes", -0.5, 0, -0.25, 0.5, 1.25, 0.25);
		add("sensor_mast", -0.2, 0, -0.2, 0.2, 0.4, 0.2, -0.06, 0.4, -0.06, 0.06, 3.2, 0.06);

		// Machines.
		add("transformer", -0.7, 0, -0.42, 0.7, 1.25, 0.43);
		add("cell_rack", -0.6, 0, -0.26, 0.6, 1.55, 0.26);
		add("charger", -0.22, 0, -0.2, 0.22, 1.35, 0.2);
		add("terminal", -0.32, 0, -0.24, 0.32, 1.2, 0.24);
		add("condenser", -0.48, 0, -0.42, 0.48, 1.75, 0.45);
		add("vending", -0.5, 0, -0.4, 0.5, 2.0, 0.4);
		add("cooker", -0.41, 0, -0.4, 0.41, 1.3, 0.34);
		add("crate_lit", -0.62, 0, -0.42, 0.62, 0.86, 0.42);
		add("tool_trolley", -0.5, 0, -0.28, 0.5, 0.95, 0.28);
		// What one lies on under a ship, and what lies beside it.
		add("creeper_board");
		add("floor_tools");
		add("loading_arm", -0.5, 0, -0.5, 0.5, 1.0, 0.5, -0.2, 1.0, -0.2, 0.2, 2.1, 0.2);
		add("sled_open", -1.5, 0, -0.55, 1.5, 0.95, 0.55);
		add("scan_gate", -1.65, 0, -0.2, -1.3, 2.6, 0.2, 1.3, 0, -0.2, 1.65, 2.6, 0.2);
		add("post_light", -0.09, 0, -0.09, 0.09, 0.9, 0.09);
		add("guide_post", -0.09, 0, -0.09, 0.09, 2.6, 0.09);

		// Pictures of light.
		add("holo_pad", -0.5, 0, -0.5, 0.5, 0.32, 0.5);
		add("holo_stand", -0.24, 0, -0.24, 0.24, 0.95, 0.24);
		add("holo_picture");

		// On the ground.
		add("ground_number");
		add("ground_stripes");
		add("ground_line");
		add("ground_duct");
	}
}
