package com.phiro.sabercraft.planet.area.oldquay;

import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: the 29 notches in the door frame of the Quay House (prop {@code oq_frame}), where each lies and
 * where its name goes: the wood beside a notch is smooth and empty, the mission writes on it. Number 0 is the
 * lowest one; it has room for two names, one behind the other.
 */
public final class HeightMarks {
	public static final int COUNT = 29;
	/** The boards' front face, from the prop's middle towards the viewer. */
	public static final double FACE = -0.435;
	/** The boards: inner edge (the door) and outer edge, from the middle. */
	public static final double INNER = 0.52;
	public static final double OUTER = 1.24;
	/** How long a notch is; the name begins after it. */
	public static final double NOTCH = 0.13;
	/** Where the frame's prop stands (map space, the feet's height) and the way its front looks. */
	public static final Vec3 PLACE = new Vec3(QuayHouse.FRAME_X, QuayHouse.FIRST, QuayHouse.FRAME_Z);
	public static final float YAW = QuayHouse.FRAME_YAW;

	/** One notch: its height over the floor, on which board (-1 left, 1 right as one looks at it), the length of the wood beside it. */
	public record Notch(int index, double y, int side, double room) {
		/** Where its name begins (left end, the line's middle), from the prop's middle: x to the right as one looks at it, y up. */
		public double textX() {
			return this.side < 0 ? -OUTER + 0.04 : INNER + NOTCH + 0.05;
		}
	}

	private static final Notch[] ALL = new Notch[COUNT];

	static {
		for (int i = 0; i < COUNT; i++) {
			// Left and right by turns, rising; never closer than a line of small writing.
			int side = i % 2 == 0 ? -1 : 1;
			double y = 0.93 + (i / 2) * 0.0575 + (i % 2 == 0 ? 0.0 : 0.024) + (i == 0 ? -0.06 : ((i * 37) % 5 - 2) * 0.0022);
			ALL[i] = new Notch(i, y, side, OUTER - INNER - NOTCH - 0.09);
		}
	}

	private HeightMarks() {
	}

	public static Notch get(int index) {
		return ALL[index];
	}

	/** A point on the frame's boards in map space: {@code x} to the right as one looks at it, {@code y} over the floor, {@code out} towards the viewer. */
	public static Vec3 at(double x, double y, double out) {
		double a = Math.toRadians(YAW);
		double z = FACE + out;
		return PLACE.add(x * Math.cos(a) - z * Math.sin(a), y, x * Math.sin(a) + z * Math.cos(a));
	}

	/** Where the name of a notch begins, in map space ({@code second}: the second name of the lowest one). */
	public static Vec3 name(int index, boolean second) {
		Notch n = ALL[index];
		return at(n.textX() + (second ? n.room * 0.54 : 0.0), n.y, 0.004);
	}
}
