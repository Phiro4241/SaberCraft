package com.phiro.sabercraft.voyage;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: the places of the coast as the chart shows them: where they lie, their sign and how much
 * of the land round them is known once one has been there. Their names are the texts
 * {@code place.<id>} and {@code place.<id>.about}; one is there in the zone {@code area.<id>}, and
 * arrives at the mark {@code travel.<id>}.
 */
public final class Places {
	/** How the chart is divided to keep where one has walked. */
	public static final int CELL = 16;
	public static final int CELLS = 48;

	/** @param reach how far round it the chart is clear once it is found */
	public record Place(String id, double x, double z, double reach) {
		/** Whether a way leads there by the chart. */
		public boolean way() {
			return this.arrival() != null;
		}

		/** The mark one arrives at: {@code travel.<id>}, else another one of the kind within the place (its short name). */
		public @Nullable String arrival() {
			String own = "travel." + this.id;

			if (OsmaraMap.get().hasMark(own)) {
				return own;
			}

			return OsmaraMap.get().marks("travel.").stream().filter(mark -> this.id.contains(mark.name().substring(7)) && Math.hypot(mark.x() - this.x, mark.z() - this.z) < this.reach)
					.map(OsmaraMap.Mark::name).findFirst().orElse(null);
		}
	}

	/** Whether the sea has come back: some of the lines about the places are others then ({@code place.<id>.about.sea}). */
	public static boolean sea(VoyageSession session) {
		return session.has("w.town.water");
	}

	/** The text with the line about a place. */
	public static String about(String id, boolean sea) {
		String about = "place." + id + ".about";
		return sea && Script.has(about + ".sea") ? about + ".sea" : about;
	}

	private static final List<Place> ALL = List.of(
			new Place("keelhaven", 288, 260, 78),
			new Place("uppertown", 186, 246, 46),
			new Place("names", 196, 292, 34),
			new Place("farms", 112, 126, 66),
			new Place("cemetery", 206, 158, 40),
			new Place("oldquay", 312, 354, 60),
			new Place("lighthouse", 470, 230, 52),
			new Place("mistwharf", 540, 400, 62),
			new Place("saltflats", 356, 520, 78),
			new Place("wreck", 402, 584, 52),
			new Place("ribvalley", 604, 650, 84),
			new Place("trench", 654, 322, 62),
			new Place("choir", 692, 368, 44),
			new Place("fort", 412, 112, 58),
			new Place("dusk", 676, 66, 76),
			new Place("gauge9", 170, 636, 48),
			new Place("cove", 106, 472, 52));

	private Places() {
	}

	public static List<Place> all() {
		return ALL;
	}

	public static @Nullable Place of(String id) {
		for (Place place : ALL) {
			if (place.id.equals(id)) {
				return place;
			}
		}

		return null;
	}

	/** How long the way takes (hours of the day there). */
	public static double hours(Vec3 from, double x, double z) {
		return 0.25 + Math.hypot(from.x - x, from.z - z) / 420.0;
	}

	/** Whether the evening's fog stands over a place (the ground there lies in the basin). */
	public static boolean low(double y) {
		return y < 74.0;
	}

	// --- Where one has walked: one bit for each cell, written as letters ------------------------------------

	static boolean[] walked(String text) {
		boolean[] cells = new boolean[CELLS * CELLS];

		for (int i = 0; i < cells.length && i / 4 < text.length(); i++) {
			cells[i] = (Character.digit(text.charAt(i / 4), 16) >> i % 4 & 1) != 0;
		}

		return cells;
	}

	static String text(boolean[] cells) {
		StringBuilder text = new StringBuilder();

		for (int i = 0; i < cells.length; i += 4) {
			int digit = 0;

			for (int j = 0; j < 4; j++) {
				digit |= cells[i + j] ? 1 << j : 0;
			}

			text.append(Character.forDigit(digit, 16));
		}

		return text.toString();
	}

	/** The same for the client. */
	public static boolean[] cells(String text) {
		return walked(text);
	}
}
