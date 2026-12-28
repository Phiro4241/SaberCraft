package com.phiro.sabercraft.planet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Where things really stand. An area says where a prop goes in whole and half blocks, but what is under it there may be a step, a slab, a thin layer
 * or a slope, and what it hangs from is not always as high as thought. How far each has to move until it touches is measured from the models
 * themselves by a tool ({@code PlanetPreview --settle}, see {@code PlanetFloats} in the tests) and kept in {@code assets/sabercraft/planet/settle.txt}:
 * {@code type x y z dx dy dz}, the place as the area gives it. What goes from one point to another (a rope, a string of flags) is made fast at both
 * ends: such a line also says how it is turned then and its variant (see {@code CommonProps.span}). A line that fits nothing any more does nothing.
 */
final class Settle {
	/** How a thing moves; for what goes between two points also its new yaw and variant (else null). */
	record Move(Vec3 by, @Nullable Float yaw, int variant) {
	}

	private static final Map<String, Move> MOVES = read();

	private Settle() {
	}

	static @Nullable Move move(String type, double x, double y, double z) {
		return MOVES.isEmpty() ? null : MOVES.get(key(type, x, y, z));
	}

	private static String key(String type, double x, double y, double z) {
		return type + " " + Math.round(x * 100.0) + " " + Math.round(y * 100.0) + " " + Math.round(z * 100.0);
	}

	private static Map<String, Move> read() {
		Map<String, Move> moves = new HashMap<>();

		// (Off while the tool measures anew.)
		if (Boolean.getBoolean("sabercraft.unsettled")) {
			return moves;
		}

		try (InputStream in = Settle.class.getResourceAsStream("/assets/sabercraft/planet/settle.txt")) {
			if (in == null) {
				return moves;
			}

			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));

			for (String line = reader.readLine(); line != null; line = reader.readLine()) {
				String[] words = line.strip().split(" ");

				if (words.length == 7 || words.length == 9) {
					Vec3 by = new Vec3(Double.parseDouble(words[4]), Double.parseDouble(words[5]), Double.parseDouble(words[6]));
					boolean turned = words.length == 9;
					moves.put(key(words[0], Double.parseDouble(words[1]), Double.parseDouble(words[2]), Double.parseDouble(words[3])),
							new Move(by, turned ? Float.valueOf(words[7]) : null, turned ? Integer.parseInt(words[8]) : 0));
				}
			}
		} catch (IOException error) {
			throw new UncheckedIOException(error);
		}

		return moves;
	}
}
