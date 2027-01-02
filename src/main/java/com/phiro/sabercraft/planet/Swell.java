package com.phiro.sabercraft.planet;

/**
 * Phase 34: the slow swell of the fog sea: how much its surface stands over or under the mean height
 * at a place. The same sum of three waves is in the shader that paints it (osmara_air.fsh), so what
 * floats on the fog moves with what is seen. The seconds are those of the level's time.
 */
public final class Swell {
	/** After this many seconds the waves come round to their beginning. */
	public static final double ROUND = 1024.0;
	private static final double TURN = Math.PI * 2.0 / ROUND;

	private Swell() {
	}

	/** The seconds of a level's time (ticks, with the part of the running one). */
	public static double seconds(long gameTime, float partial) {
		return Math.floorMod(gameTime, (long) (ROUND * 20.0)) / 20.0 + partial / 20.0;
	}

	/** Height over the mean surface, about -0.9 to 0.9 blocks (x and z in the planet's map). */
	public static double height(double x, double z, double seconds) {
		double t = seconds * TURN;
		return 0.9 * (0.46 * Math.sin(x * 0.105 + z * 0.052 + t * 109.0) + 0.32 * Math.sin(-x * 0.061 + z * 0.148 + t * 151.0)
				+ 0.22 * Math.sin(x * 0.031 - z * 0.057 + t * 67.0));
	}
}
