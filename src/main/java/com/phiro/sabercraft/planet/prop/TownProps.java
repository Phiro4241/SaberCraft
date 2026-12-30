package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.PropType;

/**
 * Phase 34: props of the harbour town's old half ({@link com.phiro.sabercraft.planet.area.town.TownSide}): the whale over the market, the cantina's bar in a
 * boat, the great bell, what clock menders, potters and captains have. The client draws them ({@code client.planet.prop.TownModels}).
 */
public final class TownProps {
	/** The boat that is a bar: its length and half its greatest width; bow to +z. */
	public static final double BAR_LONG = 8.4;
	public static final double BAR_HALF = 1.75;
	/** How far along the boat (0 stern, 1 stem) the worktop goes. */
	public static final double BAR_END = 0.84;

	private TownProps() {
	}

	/** Half the width of the bar's boat at t (0: stern, 1: stem). */
	public static double barHalf(double t) {
		double aft = 0.8 + 0.2 * Math.sin(Math.min(1.0, t / 0.5) * Math.PI / 2);
		double fore = t < 0.5 ? 1.0 : Math.pow(Math.max(0.0, 1 - Math.pow((t - 0.5) / 0.5, 2.6)), 0.8);
		return BAR_HALF * aft * fore;
	}

	static void declare() {
		// The whale over the market: only its foots are solid (see MarketPlace), one stands on planks laid over its back.
		PropType.declare("whale_rib");
		PropType.declare("whale_sail");
		PropType.declare("whale_vertebra", -0.65, -0.6, -1, 0.65, 0.6, 1);
		PropType.declare("whale_jaw");
		// Its walls round the den (front +z: the snout).
		PropType.declare("whale_skull",
				-3.5, 0.6, -3, -3, 2.6, 1.1, 3, 0.6, -3, 3.5, 2.6, 1.1, -2.9, 0.6, 1.4, 2.9, 3, 2, -2, -0.2, 2, 2, 2.5, 3.6,
				-1.5, 0, 3.6, 1.5, 2, 5, -1, 0.1, 5, 1, 1.4, 6.5);

		double[] bar = new double[20 * 6];

		for (int i = 0; i < 18; i++) {
			// Nine pieces along each side, shorter towards the bow, where it narrows: from the planks to a little inside of the worktop.
			int k = i % 9;
			double t0 = 0.02 + (BAR_END - 0.02) * (1.0 - Math.pow(1.0 - k / 9.0, 1.6));
			double t1 = 0.02 + (BAR_END - 0.02) * (1.0 - Math.pow(1.0 - (k + 1) / 9.0, 1.6));
			double w = Math.min(barHalf(t0), barHalf(t1));
			double in = Math.max(0.0, w - 0.45);
			double out = w + 0.02;
			boolean left = i < 9;
			bar[i * 6] = left ? -out : in;
			bar[i * 6 + 1] = 0.0;
			bar[i * 6 + 2] = (t0 - 0.5) * BAR_LONG;
			bar[i * 6 + 3] = left ? -in : out;
			bar[i * 6 + 4] = 1.08;
			bar[i * 6 + 5] = (t1 - 0.5) * BAR_LONG;
		}

		// The bow before the worktop's end, closed right across: the only way in is over the stern.
		for (int i = 0; i < 2; i++) {
			double t0 = BAR_END + (1.0 - BAR_END) * i / 2.0;
			double t1 = BAR_END + (1.0 - BAR_END) * (i + 1) / 2.0;
			double w = (barHalf(t0) + barHalf(t1)) / 2.0;
			int at = (18 + i) * 6;
			bar[at] = -w;
			bar[at + 1] = 0.0;
			bar[at + 2] = (t0 - 0.5) * BAR_LONG;
			bar[at + 3] = w;
			bar[at + 4] = i == 0 ? 1.2 : 1.6;
			bar[at + 5] = (t1 - 0.5) * BAR_LONG;
		}

		PropType.declare("boat_bar", bar);
		PropType.declare("ship_plate");
		PropType.declare("cold_tea");
		PropType.declare("two_glasses");
		PropType.declare("spy_receiver");
		PropType.declare("holo_anchor");
		PropType.declare("bell_great");
		PropType.declare("well_pulley");
		PropType.declare("bell_great_fallen", -1.2, 0, -1.2, 1.2, 1.7, 1.2);
		PropType.declare("clock_great");
		PropType.declare("gears_wall");
		PropType.declare("kiln", -1.2, 0, -0.85, 1.2, 1.55, 1.2, -0.85, 0, -1.25, 0.8, 1.45, -0.85, -0.8, 1.6, -0.8, 0.8, 1.9, 0.8);
		PropType.declare("potter_wheel", -0.45, 0, -0.45, 0.45, 0.8, 0.45);
		PropType.declare("pots", -0.6, 0, -0.3, 0.6, 0.6, 0.3);
		PropType.declare("pot_shelf");
		PropType.declare("telescope", -0.2, 0, -0.2, 0.2, 1.2, 0.2);
		PropType.declare("ship_wheel", -0.3, 0, -0.2, 0.3, 1.1, 0.2);
		PropType.declare("ship_model");
		PropType.declare("wheel_chandelier");
		PropType.declare("door_cords");
		PropType.declare("nest_boxes");
		PropType.declare("barricade", -2.0, 0, -0.5, 2.0, 1.5, 0.5);
		PropType.declare("stall_burnt", -1.3, 0, -0.5, 1.3, 0.8, 0.5);
		PropType.declare("cat_corner");
		PropType.declare("booth_back", -0.95, 0, -0.5, 0.95, 1.5, -0.36);
	}
}
