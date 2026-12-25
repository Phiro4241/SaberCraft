package com.phiro.sabercraft.test.preview;

import com.phiro.sabercraft.planet.Canvas;

/** Development tool for the harbour town: heights of the land, and which named places one reaches on foot. */
public final class TownWalk {
	private TownWalk() {
	}

	/** Prints the bare land's heights (feet) every fourth block. */
	public static void land(Canvas c) {
		StringBuilder out = new StringBuilder("      ");

		for (int x = 228; x <= 352; x += 4) {
			out.append(String.format("%4d", x));
		}

		for (int z = 188; z <= 330; z += 4) {
			out.append(String.format("%n%4d: ", z));

			for (int x = 228; x <= 352; x += 4) {
				out.append(String.format("%4d", c.land(x, z) + 1));
			}
		}

		System.out.println(out);
	}
}
