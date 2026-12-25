package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.Ways;

/**
 * Development tool, run with {@code pv.sh --sample town com.phiro.sabercraft.voyage.folk.FolkCheck#method}: which named places the residents reach on foot
 * ({@code marks}), and whether everyone's day and every round can be gone ({@code days}).
 */
public final class FolkCheck {
	private FolkCheck() {
	}

	private static double length(List<Vec3> way) {
		double length = 0.0;

		for (int i = 1; i < way.size(); i++) {
			length += way.get(i).distanceTo(way.get(i - 1));
		}

		return length;
	}

	/** All marks near where people live: reached from the square, or not. */
	public static void marks(Canvas c) {
		String only = System.getenv().getOrDefault("FOLK_MARKS", "town|upper|names|farms|cemetery|oldquay|house|light|mist|falcon");
		Where hub = Where.of(System.getenv().getOrDefault("FOLK_FROM", "town.square"));
		List<String> bad = new ArrayList<>();
		int good = 0;
		long start = System.nanoTime();

		for (OsmaraMap.Mark mark : OsmaraMap.get().marks()) {
			if (!mark.name().matches("(" + only + ")\\..*")) {
				continue;
			}

			Place place = Place.of(mark.name());
			long at = System.nanoTime();
			List<Vec3> way = Streets.find(Set.of(), hub, false, place.where(), place.kind() != Place.Kind.STAND, 0.0);

			if (way == null) {
				Ways ways = Ways.over(Set.of());
				Vec3 p = place.at();
				bad.add(mark.name() + (Double.isNaN(ways.floor(p.x, p.y, p.z, 0.7)) && place.kind() == Place.Kind.STAND ? "(no floor)" : ""));
			} else {
				good++;
			}

			if (System.getenv("FOLK_LOUD") != null) {
				System.out.printf(Locale.ROOT, "%s %s %.0f ms%n", mark.name(), way == null ? "NO" : String.format(Locale.ROOT, "%.0f m", length(way)), (System.nanoTime() - at) / 1.0E6);
			}
		}

		System.out.printf(Locale.ROOT, "%d reached, %d not, %.1f s%n%s%n", good, bad.size(), (System.nanoTime() - start) / 1.0E9, String.join(" ", bad));
	}

	/** The heights of the floors round a mark, and where doors are. */
	public static void round(Canvas c) {
		for (String name : System.getenv("FOLK_ROUND").split(",")) {
			Vec3 at = Place.of(name).at();
			Ways ways = Ways.over(Set.of());
			int x = (int) Math.floor(at.x);
			int z = (int) Math.floor(at.z);
			StringBuilder text = new StringBuilder(name + " " + at);

			for (int dz = -7; dz <= 7; dz++) {
				text.append(String.format(Locale.ROOT, "%n%4d ", z + dz));

				for (int dx = -7; dx <= 7; dx++) {
					double floor = ways.floor(x + dx + 0.5, at.y, z + dz + 0.5, 2.2);
					boolean door = ways.door(x + dx, at.y, z + dz);
					text.append(Double.isNaN(floor) ? "   ... " : String.format(Locale.ROOT, "%s%6.2f", door ? "D" : dx == 0 && dz == 0 ? ">" : " ", floor));
				}
			}

			System.out.println(text);
		}
	}

	/** What stands in some columns ({@code FOLK_COLUMNS=x,y,z;...}: from there four up). */
	public static void columns(Canvas c) {
		for (String one : System.getenv("FOLK_COLUMNS").split(";")) {
			String[] n = one.split(",");
			int x = Integer.parseInt(n[0]);
			int y = Integer.parseInt(n[1]);
			int z = Integer.parseInt(n[2]);
			StringBuilder text = new StringBuilder(one + ":");
			OsmaraMap.get().chunk(x >> 4, z >> 4, Set.of(), (bx, by, bz, state) -> {
				if (bx == x && bz == z && by >= y - 1 && by < y + 5) {
					text.append(' ').append(by).append('=').append(state).append(' ').append(OsmaraMap.get().shape(bx, by, bz));
				}
			});
			System.out.println(text);
		}
	}

	private static int bad;

	private static void place(String who, String text) {
		String word = text.strip().split("\\s+")[0];

		if (word.isEmpty()) {
			return;
		}

		Place place = Place.of(word);

		if (place == null) {
			if (!word.startsWith("mist.") && !word.startsWith("falcon:")) {
				bad++;
				System.out.println("no such place: " + who + ": " + word);
			}

			return;
		}

		if (!Where.PLANET.equals(place.where().place()) || place.kind() != Place.Kind.STAND) {
			return;
		}

		Ways ways = Ways.over(Set.of());
		Vec3 p = place.at();
		double floor = ways.floor(p.x, p.y, p.z, 0.7);

		if (Double.isNaN(floor) || Math.abs(floor - p.y) > 0.3) {
			bad++;
			System.out.printf(Locale.ROOT, "no floor: %s: %s (%.1f %.1f %.1f, floor %.2f)%n", who, word, p.x, p.y, p.z, floor);
		}

		String mark = word.contains("+") ? word.substring(0, word.indexOf('+')) : word;
		Vec3 raw = Where.known(mark) ? Where.of(mark).at() : p;
		double off = word.contains("+") ? Math.hypot(Double.parseDouble(word.substring(word.indexOf('+') + 1).split(",")[0]), Double.parseDouble(word.substring(word.indexOf('+') + 1).split(",")[1])) : 0.0;

		if (Math.abs(raw.distanceTo(p) - off) > 0.9) {
			System.out.printf(Locale.ROOT, "moved: %s: %s to %.1f %.1f %.1f%n", who, word, p.x, p.y, p.z);
		}
	}

	private static void way(String who, Place from, Place to) {
		if (from.equals(to) || !Where.PLANET.equals(from.where().place()) || !Where.PLANET.equals(to.where().place())
				|| Walker.stilts(from.where().at()) != Walker.stilts(to.where().at())) {
			return;
		}

		long at = System.nanoTime();
		List<Vec3> way = Streets.find(Set.of(), from.where(), from.kind() != Place.Kind.STAND, to.where(), to.kind() != Place.Kind.STAND, 0.0);
		double ms = (System.nanoTime() - at) / 1.0E6;

		if (way == null) {
			bad++;
			System.out.printf(Locale.ROOT, "no way: %s: %s -> %s (%.0f ms)%n", who, from.name(), to.name(), ms);
		} else if (length(way) > 260.0) {
			System.out.printf(Locale.ROOT, "far: %s: %s -> %s %.0f blocks%n", who, from.name(), to.name(), length(way));
		}
	}

	/** Everyone's day and all rounds: every place there, with a floor, and a way from each stop to the next. */
	public static void days(Canvas c) {
		String only = System.getenv().getOrDefault("FOLK_ONLY", ".*");

		for (String file : new String[] {"days.txt", "loops.txt"}) {
			String who = "";

			for (String line : Day.lines(file)) {
				if (line.startsWith("=")) {
					who = line.substring(1).strip();
					int home = who.indexOf("home:");

					if (home >= 0) {
						place(who, who.substring(home + 5));
					}
				} else if (who.matches(only + ".*")) {
					String rest = file.equals("days.txt") ? line.substring(line.indexOf(' ')).strip() : line;

					if (rest.startsWith("[")) {
						rest = rest.substring(rest.indexOf(']') + 1);
					}

					for (String one : rest.split("\\|")) {
						place(who, one);
					}
				}
			}
		}

		for (List<Day> days : Day.all().values()) {
			for (Day day : days) {
				if (!day.who().matches(only)) {
					continue;
				}

				Place last = day.home();

				for (Day.Entry entry : day.entries()) {
					for (Stop stop : entry.stops()) {
						if (last != null) {
							way(day.who(), last, stop.place());
						}

						last = stop.place();
					}
				}
			}
		}

		int loops = 0;

		for (Loop loop : Loop.all()) {
			loops++;

			if (!loop.id().matches(only)) {
				continue;
			}

			for (int i = 0; i < loop.stops().size() - (loop.once() ? 1 : 0); i++) {
				way(loop.id(), loop.stops().get(i).place(), loop.stops().get((i + 1) % loop.stops().size()).place());
			}
		}

		System.out.printf(Locale.ROOT, "%d people, %d rounds, %d faults%n", Day.all().size(), loops, bad);
	}

	/** All texts read from the source folder: faults of the script, who says something after which quest, how many exchanges, pools the code asks for. */
	public static void script(Canvas c) throws java.io.IOException {
		com.phiro.sabercraft.voyage.OfflineScript.read(java.nio.file.Path.of(System.getProperty("preview.root", ".")));
		int exchanges = 0;
		int lines = 0;

		for (com.phiro.sabercraft.voyage.Script.Talk talk : com.phiro.sabercraft.voyage.Script.talks().values()) {
			if (talk.id().startsWith("x.")) {
				exchanges++;
			}

			if (talk.id().startsWith("x.") || talk.id().startsWith("r.") || talk.id().startsWith("ev.")) {
				lines += talk.steps().size();
				boolean first = true;

				for (com.phiro.sabercraft.voyage.Script.Step step : talk.steps()) {
					// (Not said, its answers are gone too, and what follows them hangs in the air.)
					if (step instanceof com.phiro.sabercraft.voyage.Script.Say say && !first && !say.answers().isEmpty() && say.when() != com.phiro.sabercraft.voyage.Cond.ALWAYS) {
						System.out.println("answers under a line that may be left out: " + talk.id() + " " + say.number());
					}

					first = false;
				}
			}
		}

		System.out.printf(Locale.ROOT, "%d exchanges, about %d steps in talks and exchanges%n", exchanges, lines);

		for (String who : new java.util.TreeSet<>(Talks.people())) {
			System.out.println(who + " (" + Talks.of(who).size() + "): " + String.join(" ", Talks.of(who)));
		}
	}
}
