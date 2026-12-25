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

	static void declare() {
		PropType.declare("singer");
		PropType.declare("singer_lit");
		PropType.declare("singer_broken", -0.7, 0, -0.7, 0.7, 2.6, 0.7);
		PropType.declare("singer_fallen");
		PropType.declare("choir_inlay");
		PropType.declare("choir_inlay_lit");
		PropType.declare("mist");
		PropType.declare("light_shaft");
		PropType.declare("light_shaft_gold");
		PropType.declare("motes");
		PropType.declare("motes_gold");
		PropType.declare("relief", -1.7, 0, -0.5, 1.7, 3.4, -0.3);
		PropType.declare("statue", -0.8, 0, -0.7, 0.8, 4.2, 0.7);
		PropType.declare("statue_fallen", -0.8, 0, -2.0, 0.8, 0.9, 2.0);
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
		PropType.declare("crystal_big", -0.6, 0, -0.6, 0.6, 2.0, 0.6);
		PropType.declare("stalactite");
		PropType.declare("stalagmite", -0.35, 0, -0.35, 0.35, 1.2, 0.35);
		PropType.declare("crab_moult", -1.2, 0, -1.0, 1.2, 1.0, 1.0);
		PropType.declare("eggs", -0.8, 0, -0.8, 0.8, 0.7, 0.8);
		// The halls.
		PropType.declare("sing_stone", -0.85, 0, -0.55, 0.85, 3.0, 0.55);
		PropType.declare("sing_stone_lit");
		PropType.declare("mirror_disc", -0.7, 0, -0.5, 0.7, 2.6, 0.5);
		PropType.declare("mirror_disc_lit", -0.7, 0, -0.5, 0.7, 2.6, 0.5);
		PropType.declare("light_ray");
		PropType.declare("light_bridge", -1.5, -0.2, -2.0, 1.5, 0.0, 2.0);
		// The salt miners, the railway, a diver.
		PropType.declare("lift_rail");
		PropType.declare("lift_wheel", -0.5, 0, -1.4, 0.5, 3.0, 1.4);
		PropType.declare("lift_winch", -1.5, 0, -0.9, 1.5, 1.8, 0.9);
		PropType.declare("truss_8", -4.0, 0, -0.15, 4.0, 3.0, 0.15);
		PropType.declare("track_4", -2.0, 0, -1.25, 2.0, 0.12, 1.25);
		PropType.declare("trestle_8");
		PropType.declare("salt_wagon_hung", -1.2, -0.6, -1.0, 1.6, 1.4, 1.0);
		PropType.declare("truss_fallen");
		PropType.declare("salt_wagon", -1.8, 0, -1.1, 1.8, 2.1, 1.1);
		PropType.declare("dive_bell", -1.2, 0, -1.2, 1.2, 2.9, 1.2);
		PropType.declare("dive_helmet");
		PropType.declare("dive_suit", -0.8, 0, -0.3, 0.8, 2.0, 0.3);
		PropType.declare("air_pump", -0.8, 0, -0.5, 0.8, 1.6, 0.5);
	}
}
