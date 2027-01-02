package com.phiro.sabercraft.voyage.folk;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.voyage.Cond;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: the day of someone with a name as {@code assets/sabercraft/life/days.txt} tells it (the
 * rules stand at its head). Of several days of one person the first whose condition holds counts;
 * if none does, they are nowhere (dead, taken, not yet here). A head with {@code lies:<roll>} is no
 * person but a thing that is at its home while the condition holds, turned on its side so far; one with
 * {@code on:<who>:<what>@right,up,ahead,turn} sits on what somebody else carries, as long as that one does.
 */
record Day(String who, Cond when, String homeName, double speed, String look, @Nullable Float lies, @Nullable On on, List<Entry> entries) {
	/** Somebody who sits on what another one carries: on whom, on what, how far to the right, up and ahead, and which way (from the other's look). */
	record On(String who, String held, double right, double up, double ahead, float turn) {
		static On of(String text) {
			String[] parts = text.split("[:@,]");
			return new On(parts[0], parts[1], Double.parseDouble(parts[2]), Double.parseDouble(parts[3]), Double.parseDouble(parts[4]), Float.parseFloat(parts[5]));
		}
	}

	/** From that hour on it goes round these stops (if the condition holds). */
	record Entry(double hour, Cond when, List<Stop> stops) {
	}

	private static volatile @Nullable Map<String, List<Day>> all;

	static synchronized Map<String, List<Day>> all() {
		Map<String, List<Day>> days = all;

		if (days == null) {
			days = all = read();
		}

		return days;
	}

	/** Read again (tests put marks of their own on the map). */
	static void forget() {
		all = null;
		Place.forget();
	}

	@Nullable Place home() {
		return this.lies != null ? Place.exact(this.homeName) : Place.of(this.homeName);
	}

	/** The day that holds for someone now, or null: they are not here. */
	static @Nullable Day of(VoyageSession s, String who) {
		for (Day day : all().getOrDefault(who, List.of())) {
			if (day.when.test(s)) {
				return day;
			}
		}

		return null;
	}

	/** Whether that key belongs to a thing that lies about, or to somebody who is carried along: nobody with a day of their own. */
	static boolean still(String who) {
		List<Day> days = all().getOrDefault(who, List.of());
		return !days.isEmpty() && (days.getFirst().lies != null || days.getFirst().on != null);
	}

	/** What one does at this hour. */
	@Nullable Entry entry(VoyageSession s) {
		Entry now = null;
		Entry late = null;

		for (Entry entry : this.entries) {
			if (!entry.stops.isEmpty() && entry.when.test(s)) {
				late = entry;

				if (entry.hour <= s.hour()) {
					now = entry;
				}
			}
		}

		// (Before the first of the day it is still the last of the one before.)
		return now == null ? late : now;
	}

	/** The lines of a file of the life, without comments; lines that begin with {@code |} belong to the one before. */
	static List<String> lines(String file) {
		List<String> lines = new ArrayList<>();

		try (InputStream in = Day.class.getResourceAsStream("/assets/" + SaberCraft.MOD_ID + "/life/" + file)) {
			if (in == null) {
				SaberCraft.LOGGER.error("Voyage life: no file {}", file);
				return lines;
			}

			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));

			for (String raw = reader.readLine(); raw != null; raw = reader.readLine()) {
				String line = raw.strip();

				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}

				if (line.startsWith("|") && !lines.isEmpty()) {
					lines.set(lines.size() - 1, lines.getLast() + " " + line);
				} else {
					lines.add(line);
				}
			}
		} catch (IOException error) {
			SaberCraft.LOGGER.error("Voyage life: could not read {}", file, error);
		}

		return lines;
	}

	private static Map<String, List<Day>> read() {
		Map<String, List<Day>> days = new LinkedHashMap<>();
		Day day = null;

		for (String line : lines("days.txt")) {
			try {
				if (line.startsWith("=")) {
					String head = line.substring(1).strip();
					Cond when = Cond.ALWAYS;
					int open = head.indexOf('[');

					if (open >= 0) {
						int shut = head.indexOf(']');
						when = Cond.of(head.substring(open + 1, shut));
						head = head.substring(0, open) + head.substring(shut + 1);
					}

					String[] words = head.strip().split("\\s+");
					String home = "";
					double speed = 1.35;
					String look = "";
					Float lies = null;
					On on = null;

					for (int i = 1; i < words.length; i++) {
						if (words[i].startsWith("home:")) {
							home = words[i].substring(5);
						} else if (words[i].startsWith("speed:")) {
							speed = Double.parseDouble(words[i].substring(6));
						} else if (words[i].startsWith("look:")) {
							look = words[i].substring(5);
						} else if (words[i].startsWith("lies:")) {
							lies = Float.valueOf(words[i].substring(5));
						} else if (words[i].startsWith("on:")) {
							on = On.of(words[i].substring(3));
						}
					}

					day = new Day(words[0], when, home, speed, look, lies, on, new ArrayList<>());
					days.computeIfAbsent(words[0], unused -> new ArrayList<>()).add(day);
					continue;
				}

				if (day == null) {
					throw new IllegalArgumentException("before the first day");
				}

				int space = line.indexOf(' ');
				double hour = Double.parseDouble(line.substring(0, space));
				String rest = line.substring(space).strip();
				Cond when = Cond.ALWAYS;

				if (rest.startsWith("[")) {
					int shut = rest.indexOf(']');
					when = Cond.of(rest.substring(1, shut));
					rest = rest.substring(shut + 1);
				}

				day.entries.add(new Entry(hour, when, Stop.list(rest)));
			} catch (RuntimeException error) {
				SaberCraft.LOGGER.warn("Voyage life, days.txt: {} ({})", line, error.toString());
			}
		}

		return days;
	}
}
