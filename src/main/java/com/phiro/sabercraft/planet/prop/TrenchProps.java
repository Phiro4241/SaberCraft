package com.phiro.sabercraft.planet.prop;

import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.PropType;

/**
 * Phase 34: The props of one place only ({@link com.phiro.sabercraft.planet.area.Trench}). Names and collision; the client draws them
 * ({@code client.planet.prop.TrenchModels}).
 *
 * <p>The great things of the deep are made of several props on top of each other or side by side; the numbers below tell
 * both sides how they fit together: {@link #singerHeight}, {@link #SINGER_PART}, {@link #PATCH}.
 */
public final class TrenchProps {
	/** Singing pillars: 0 to 27 the slender ones of the ring, 28 to 32 the five great ones. */
	public static final int SINGERS = 28;
	/** How high one piece of a singing pillar is; variant = number of the pillar + 64 * piece. */
	public static final int SINGER_PART = 7;
	/** So much lower than they begin the upper pieces of a pillar are set up. */
	public static final double SINGER_SINK = 0.5;
	/** The inlay of the Choir's floor lies in squares of this size, 7 x 7 of them; variant = column + 7 * row. */
	public static final int PATCH = 7;

	private TrenchProps() {
	}

	/** How high a singing pillar stands over its foot. */
	public static double singerHeight(int number) {
		if (number >= SINGERS) {
			return 21.0 - (number - SINGERS) * 1.4;
		}

		double a = (number + 0.5) / SINGERS * Math.PI * 2.0;
		return Noise.clamp(19.6 - 4.2 * Math.cos(a - 0.5) + 1.8 * Math.sin(a * 3.0) + (Noise.hash(number, 3, 5, 811) - 0.5) * 3.4, 14.0, 26.0);
	}

	/** Its radius over the foot. */
	public static double singerRadius(int number) {
		return number >= SINGERS ? 1.35 : 0.52 + 0.14 * Noise.hash(number, 1, 2, 811);
	}

	/** How high the sing-stone of a number (0 to 4) stands. */
	public static double stoneHeight(int number) {
		return 2.7 + number * 1.15;
	}

	/** Where the four pieces of the ring round a plate hang, from its middle; number: the quarter, from the east on southwards. */
	public static double socketX(int quarter) {
		return quarter == 0 || quarter == 3 ? 3.4 : -3.4;
	}

	public static double socketZ(int quarter) {
		return quarter < 2 ? 3.4 : -3.4;
	}

	static void declare() {
		PropType.declare("singer");
		PropType.declare("singer_lit");
		PropType.declare("singer_broken", -0.7, 0, -0.7, 0.7, 2.6, 0.7);
		PropType.declare("singer_fallen", -4.6, 0, -0.5, -2.1, 0.85, 0.5, 2.45, 0, -0.75, 4.5, 0.7, 0.25, -1.9, 0, -0.05, 2.15, 0.25, 0.9, -1.2, 0.3, -0.2, 1.6, 0.8, 0.9);
		PropType.declare("choir_inlay");
		PropType.declare("choir_inlay_lit");
		PropType.declare("choir_socket");
		PropType.declare("mist");
		PropType.declare("light_shaft");
		PropType.declare("light_shaft_gold");
		PropType.declare("motes");
		PropType.declare("motes_gold");
		PropType.declare("relief", -1.7, 0, -0.5, 1.7, 3.4, -0.3);
		PropType.declare("statue", -0.8, 0, -0.7, 0.8, 0.85, 0.7, -0.55, 0.9, -0.45, 0.55, 3.15, 0.45, -0.55, 2.15, 0.45, 0.55, 2.75, 0.7, -0.35, 3.15, -0.3, 0.45, 4.05, 0.3)
				.form(3, 1, -0.8, 0, -0.7, 0.8, 0.5, 0.7, -0.65, 0.5, -0.45, 0.5, 3.2, 0.5, -0.55, 2.25, 0.5, 0.25, 2.6, 0.8, 0.3, 0, 0.7, 1, 0.5, 1.3);
		PropType.declare("statue_fallen", -0.8, 0, -1.9, 0.55, 1.1, -1, -0.75, 0, -1, 0.3, 1, 0, -1, 0, 0, 0.2, 0.95, 1.15);
		PropType.declare("bowl_flame", -0.45, 0, -0.45, 0.45, 1.3, 0.45);
		PropType.declare("bowl_dead", -0.45, 0, -0.45, 0.45, 1.3, 0.45);
		// What grew and grows there.
		PropType.declare("kelp_frond");
		PropType.declare("kelp_hang");
		PropType.declare("kelp_branch");
		PropType.declare("kelp_crown");
		PropType.declare("polyps");
		PropType.declare("polyps_wall");
		PropType.declare("crystal", -0.3, 0, -0.3, 0.3, 0.9, 0.3);
		PropType.declare("crystal_big", -0.6, 0, -0.6, 0.6, 1.2, 0.6, -0.15, 1.25, -0.35, 0.5, 2, 0.45);
		PropType.declare("stalactite");
		PropType.declare("stalagmite", -0.35, 0, -0.35, 0.35, 1.2, 0.35);
		PropType.declare("crab_moult", -1.2, 0, -0.95, 1.25, 0.85, 0.9, -0.8, 0.85, -0.7, 0.85, 1.15, 0.65);
		PropType.declare("eggs", -0.8, 0, -0.8, 0.8, 0.7, 0.8);
		// The halls.
		PropType.declare("sing_stone", -0.85, 0, -0.55, 0.85, 0.9, 0.55, -0.65, 0.9, -0.3, 0.75, 3, 0.3);
		PropType.declare("sing_stone_lit");
		PropType.declare("mirror_disc", -0.7, 0, -0.5, 0.7, 0.65, 0.5, -0.95, 0.65, -0.12, 0.95, 2.6, 0.12);
		PropType.declare("mirror_disc_lit", -0.7, 0, -0.5, 0.7, 0.65, 0.5, -0.95, 0.65, -0.12, 0.95, 2.6, 0.12);
		PropType.declare("light_ray");
		PropType.declare("light_bridge", -1.5, -0.2, -2.0, 1.5, 0.0, 2.0);
		// The salt miners, the railway, a diver.
		PropType.declare("lift_rail");
		PropType.declare("lift_wheel", -0.5, 0, -0.9, 0.5, 1.8, 0.9, -0.15, 0.5, -1.4, 0.15, 3, 1.4);
		PropType.declare("lift_winch", -1.4, 0, -0.8, 1.45, 1.35, 0.9, -1, 1.4, -0.7, 0.5, 1.8, 0.7);
		PropType.declare("truss_8", -4.1, 0, -0.15, 4, 3, 0.15)
				.form(4, 1, -4.1, 0, -0.15, 1.6, 3, 0.15, 1.85, 0, -0.3, 2.3, 2.9, 0.15, 2.75, 0, 0.2, 3, 2.35, 0.5);
		PropType.declare("track_4", -2.0, 0, -1.25, 2.0, 0.12, 1.25);
		PropType.declare("trestle_8", -1.65, 0, -1.65, -1.35, 8, -1.35, 1.35, 0, -1.65, 1.65, 8, -1.35, -1.65, 0, 1.35, -1.35, 8, 1.65, 1.35, 0, 1.35, 1.65, 8, 1.65);
		PropType.declare("salt_wagon_hung", -0.4, 0.05, -0.95, 0.95, 0.9, 1, 0.7, -0.6, -0.85, 1.6, 0.05, 0.85);
		PropType.declare("truss_fallen", 1.85, 0.2, -0.3, 3.55, 1.95, -0.05, -0.7, 2, -0.2, 4.5, 3.4, 0.25, -3.2, 3.6, 0.1, 1.8, 5.35, 0.55)
				.form(2, 1, -4.35, 0, -1.6, -3.9, 0.7, 1.6, -4.4, 0, -1.55, 2.5, 0.6, -1.2, -4.4, 0, 1.2, 2.5, 0.7, 1.65, 1.95, 0, -0.5, 2.2, 0.8, 1.15, 2.95, 0.1, -1.75, 4.15, 0.5, -1.2);
		PropType.declare("salt_wagon", -1.6, 0, -0.9, 1.6, 1.35, 0.9, -1.85, 1.35, -1.1, 1.85, 2.1, 1.1)
				.form(3, 2, -1.7, 0, -0.9, 1.45, 1.25, 0.9, -2, 1.25, -1.1, 1.75, 2.2, 1.1);
		PropType.declare("dive_bell", -1.2, 0, -1.2, 1.2, 2.9, 1.2);
		PropType.declare("dive_helmet");
		PropType.declare("dive_suit", -0.8, 0, -0.1, 0.8, 2, 0.2, -0.5, 0.4, -0.25, 0.5, 2, -0.1);
		PropType.declare("air_pump", -0.55, 0, -0.35, 0.55, 0.45, 0.5, -0.75, 0.45, -0.5, 0.8, 1.3, 0.5);
	}
}
