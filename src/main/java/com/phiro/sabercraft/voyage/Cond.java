package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.List;

/**
 * Phase 34: a condition as written in the chapter's script: what is known, decided, counted.
 * {@code a, !b} both have to hold; {@code a / b} one is enough; {@code credits>=40} compares a
 * count; {@code done:m4}, {@code at:m4.gate}, {@code past:m4.gate} (that stage is over),
 * {@code active:s2} ask how far a quest is; {@code night}, {@code day}, {@code fog} ask the clock.
 */
public interface Cond {
	Cond ALWAYS = session -> true;

	boolean test(VoyageSession session);

	static Cond of(String text) {
		List<List<Cond>> either = new ArrayList<>();

		for (String part : text.split("/")) {
			List<Cond> all = new ArrayList<>();

			for (String term : part.split(",")) {
				String t = term.strip();

				if (!t.isEmpty()) {
					all.add(term(t));
				}
			}

			if (all.isEmpty()) {
				throw new IllegalArgumentException("an empty condition: [" + text + "]");
			}

			either.add(all);
		}

		return session -> {
			for (List<Cond> all : either) {
				boolean holds = true;

				for (Cond cond : all) {
					if (!cond.test(session)) {
						holds = false;
						break;
					}
				}

				if (holds) {
					return true;
				}
			}

			return false;
		};
	}

	private static Cond term(String term) {
		if (term.startsWith("!")) {
			Cond inner = term(term.substring(1).strip());
			return session -> !inner.test(session);
		}

		for (String sign : new String[] {">=", "<=", ">", "<", "="}) {
			int at = term.indexOf(sign);

			if (at > 0) {
				String name = term.substring(0, at).strip();
				int value = Integer.parseInt(term.substring(at + sign.length()).strip());
				return session -> {
					int count = session.count(name);
					return switch (sign) {
						case ">=" -> count >= value;
						case "<=" -> count <= value;
						case ">" -> count > value;
						case "<" -> count < value;
						default -> count == value;
					};
				};
			}
		}

		if (term.startsWith("done:")) {
			String quest = term.substring(5);
			return session -> session.done(quest);
		}

		if (term.startsWith("active:")) {
			String quest = term.substring(7);
			return session -> session.active(quest);
		}

		if (term.startsWith("at:")) {
			String stage = term.substring(3);
			return session -> session.at(stage);
		}

		if (term.startsWith("past:")) {
			String stage = term.substring(5);
			return session -> session.past(stage);
		}

		if (term.contains(" ")) {
			throw new IllegalArgumentException("not a condition: " + term);
		}

		return switch (term) {
			case "night" -> VoyageSession::night;
			case "day" -> session -> !session.night();
			case "fog" -> session -> session.tide() > 0.35F;
			default -> session -> session.has(term);
		};
	}
}
