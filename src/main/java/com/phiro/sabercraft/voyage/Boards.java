package com.phiro.sabercraft.voyage;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Phase 34: the tables on which what was found is put together: cards, and questions two of them
 * answer. {@code Games.open(s, "board", "<board>", then)} shows the cards whose flag is set; a
 * question none of them can answer is left out. Texts: {@code board.<board>.card.<card>},
 * {@code .fact} (what it says, in a few words) and {@code .about}, {@code .q.<question>}, {@code .help} and
 * {@code .both} (if both things fit the question and still do not answer it), {@code .a.<question>} (what
 * follows from it), {@code .end}.
 */
public final class Boards {
	/** @param flag what has to be known for it to lie on the table (empty: it always does) */
	public record Card(String id, String icon, String flag) {
	}

	/** @param answers the pairs that answer it */
	public record Question(String id, List<Set<String>> answers) {
	}

	public record Board(String id, List<Card> cards, List<Question> questions) {
	}

	private static final Map<String, Board> ALL = new LinkedHashMap<>();

	private Boards() {
	}

	public static void add(String id, List<Card> cards, List<Question> questions) {
		ALL.put(id, new Board(id, List.copyOf(cards), List.copyOf(questions)));
	}

	public static Board of(String id) {
		Board board = ALL.get(id);

		if (board == null) {
			throw new IllegalArgumentException("No such board: " + id);
		}

		return board;
	}

	public static Map<String, Board> all() {
		return ALL;
	}

	/** {@code "a+b"} is a pair of cards. */
	public static Question question(String id, String... pairs) {
		return new Question(id, java.util.Arrays.stream(pairs).map(pair -> Set.of(pair.split("\\+"))).toList());
	}

	static {
		add("wreck", List.of(
				new Card("belts", "grip", "wreck.belts"),
				new Card("cups", "drink", "wreck.cups"),
				new Card("log", "core", "wreck.log"),
				new Card("scorch", "skill.push", "wreck.scorch"),
				new Card("boat", "mistwharf", "wreck.boat"),
				new Card("ramp", "wreck", "wreck.ramp"),
				new Card("crust", "saltflats", "wreck.crust")),
				List.of(
						question("fall", "ramp+log", "belts+ramp", "cups+log", "belts+log", "cups+ramp", "belts+cups", "ramp+crust", "belts+crust", "cups+crust", "log+crust"),
						question("shot", "scorch+ramp", "scorch+log", "scorch+crust", "scorch+cups", "scorch+belts"),
						question("who", "belts+cups", "belts+boat", "cups+boat", "log+boat")));
	}
}
