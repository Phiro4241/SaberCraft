package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.voyage.Cond;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: a small round of life of people without a name, from
 * {@code assets/sabercraft/life/loops.txt} (the rules stand at its head).
 *
 * @param looks who goes round (one of these kinds), the others with them after it
 * @param most  so many of it at a time
 * @param weight how often it is chosen
 * @param once  it goes its stops once and then away
 */
record Loop(String id, List<String> looks, List<String> with, double[] hours, int most, double weight, boolean once, Cond when, List<Stop> stops) {
	private static volatile @Nullable List<Loop> all;

	static synchronized List<Loop> all() {
		List<Loop> loops = all;

		if (loops == null) {
			loops = all = read();
		}

		return loops;
	}

	static void forget() {
		all = null;
	}

	static @Nullable Loop of(String id) {
		for (Loop loop : all()) {
			if (loop.id.equals(id)) {
				return loop;
			}
		}

		return null;
	}

	boolean fits(VoyageSession s) {
		double hour = s.hour();

		for (int i = 0; i < this.hours.length; i += 2) {
			double from = this.hours[i];
			double to = this.hours[i + 1];

			if (from <= to ? hour >= from && hour < to : hour >= from || hour < to) {
				return this.when.test(s);
			}
		}

		return false;
	}

	/** Whether these are soldiers on their round. */
	boolean troops() {
		return this.looks.getFirst().startsWith("storm") || this.looks.getFirst().startsWith("officer") || this.looks.getFirst().startsWith("scout");
	}

	private static List<Loop> read() {
		List<Loop> loops = new ArrayList<>();
		String[] head = null;
		String line = "";
		Cond when = Cond.ALWAYS;

		for (String raw : Day.lines("loops.txt")) {
			line = raw;

			try {
				if (line.startsWith("=")) {
					String text = line.substring(1).strip();
					when = Cond.ALWAYS;
					int open = text.indexOf('[');

					if (open >= 0) {
						int shut = text.indexOf(']');
						when = Cond.of(text.substring(open + 1, shut));
						text = text.substring(0, open) + text.substring(shut + 1);
					}

					head = text.strip().split("\\s+");
					continue;
				}

				if (head == null) {
					throw new IllegalArgumentException("stops without a head");
				}

				String[] who = head[1].split("\\+");
				List<Double> hours = new ArrayList<>();
				int most = 1;
				double weight = 1.0;
				boolean once = false;

				for (int i = 2; i < head.length; i++) {
					String word = head[i];

					if (word.startsWith("x")) {
						most = Integer.parseInt(word.substring(1));
					} else if (word.startsWith("w")) {
						weight = Double.parseDouble(word.substring(1));
					} else if (word.equals("once")) {
						once = true;
					} else {
						for (String span : word.split(",")) {
							int dash = span.indexOf('-');
							hours.add(Double.parseDouble(span.substring(0, dash)));
							hours.add(Double.parseDouble(span.substring(dash + 1)));
						}
					}
				}

				List<Stop> stops = Stop.list(line);

				if (!stops.isEmpty()) {
					loops.add(new Loop(head[0], List.of(who[0].split(",")), List.of(who).subList(1, who.length), hours.stream().mapToDouble(Double::doubleValue).toArray(), most, weight,
							once, when, stops));
				}

				head = null;
			} catch (RuntimeException error) {
				SaberCraft.LOGGER.warn("Voyage life, loops.txt: {} ({})", line, error.toString());
			}
		}

		return loops;
	}
}
