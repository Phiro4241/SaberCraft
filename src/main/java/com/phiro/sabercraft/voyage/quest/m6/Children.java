package com.phiro.sabercraft.voyage.quest.m6;

import java.util.List;

/**
 * Phase 34: the 29 children of the Quay House, by the height of their notch in the door frame
 * (see {@code planet.area.oldquay.HeightMarks}). Whoever needs one of them by name takes it from here.
 *
 * <p>The lowest notch bears two names; for that the one at the height of its second name has none.
 */
public final class Children {
	/** The flag from which on one can read what is written there. */
	public static final String SEEN = "c2.names";
	public static final int COUNT = 29;
	/** The notch without a name: the topmost. */
	public static final int BARE = 28;
	/** The name that stands at the lowest notch beside the player's. */
	public static final String BESIDE = "Jorin";
	/** Two of them did not live to be found. */
	public static final List<String> DEAD = List.of("Wim", "Orla");

	/** From the second lowest notch upwards. */
	private static final String[] NAMES = {"Mio", "Ilka", "Pell", "Nessa", "Tavi", "Wim", "Lune", "Kaja", "Fenn", "Sanna", "Toma", "Isk", "Edda", "Corin", "Rilla", "Bress", "Orla", "Jost", "Yara", "Devin", "Marit", "Quill", "Hanno", "Sorrel",
			"Bren", "Olin", "Rohn", ""};

	private Children() {
	}

	/** What is written at a notch (0 the lowest). */
	public static List<String> at(int notch, String player) {
		if (notch == 0) {
			return List.of(player, BESIDE);
		}

		String name = NAMES[notch - 1];
		return name.isEmpty() ? List.of() : List.of(name);
	}

	/** Those who live, grown up now and spread over many worlds: all but the player, the one beside, the two dead. */
	public static List<String> grown() {
		return java.util.Arrays.stream(NAMES).filter(name -> !name.isEmpty() && !DEAD.contains(name)).toList();
	}
}
