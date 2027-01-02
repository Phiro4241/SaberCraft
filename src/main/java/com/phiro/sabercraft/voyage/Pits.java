package com.phiro.sabercraft.voyage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;

/** Phase 34: the places of the planet one can fall into and never climbs out of (worked out beforehand by the development tool {@code PitFinder}). */
public final class Pits {
	private static final String FILE = "/assets/" + SaberCraft.MOD_ID + "/planet/pits.txt";
	/** By place: whether a leap over the tide would help. */
	private static final Map<Long, Boolean> CELLS = read();

	private Pits() {
	}

	/** Whether somebody whose feet are there finds no way out. */
	public static boolean holds(Vec3 at, boolean leaps) {
		Boolean helps = CELLS.get(key(Mth.floor(at.x), Mth.floor(at.y + 0.01), Mth.floor(at.z)));
		return helps != null && !(helps && leaps);
	}

	private static long key(int x, int y, int z) {
		return (long) x << 32 | (long) (z & 0xFFFF) << 16 | y & 0xFFFF;
	}

	private static Map<Long, Boolean> read() {
		Map<Long, Boolean> cells = new HashMap<>();

		try (InputStream in = Pits.class.getResourceAsStream(FILE)) {
			if (in == null) {
				return cells;
			}

			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));

			for (String line = reader.readLine(); line != null; line = reader.readLine()) {
				if (line.isBlank() || line.startsWith("#")) {
					continue;
				}

				String[] parts = line.split(" ");

				for (int z = Integer.parseInt(parts[2]); z <= Integer.parseInt(parts[3]); z++) {
					cells.put(key(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), z), parts.length > 4);
				}
			}
		} catch (IOException | RuntimeException e) {
			SaberCraft.LOGGER.warn("The pits of the planet could not be read", e);
		}

		return cells;
	}
}
