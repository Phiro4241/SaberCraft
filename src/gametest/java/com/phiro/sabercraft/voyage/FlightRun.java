package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import com.phiro.sabercraft.voyage.folk.Sight;

import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Development tool, Phase 34: whether what flies in the story flies well. Every tick each craft is compared with
 * the tick before: it may not jump, change its speed at once, spin round, or fly with its nose somewhere else, and
 * from one shot of a film to the next it has to be where one expects it. {@link #films} flies all films by themselves
 * in a moment, {@link #tick} looks on at whatever is played. (The traffic of the sky has its own ways and is left out.)
 */
public final class FlightRun {
	/** What counts as a craft, by its look, and how wide its hull is (half, blocks). */
	private static final Map<String, Double> CRAFT = Map.of("falcon", 9.0, "xwing", 5.0, "tie", 3.0, "petrel", 4.0, "shuttle", 5.0, "freighter", 7.0, "skiff", 4.0, "speeder", 0.0, "fogboat", 0.0);
	/** A change of place no longer looks like flying: blocks a tick each tick, and as a part of how fast it is. */
	private static final double JERK = 0.35;
	private static final double JERKS = 0.24;
	private static final float TURN = 3.8F;
	private static final float LEAN = 5.0F;
	private static final float ASIDE = 32.0F;
	/** From shot to shot: further than it flies in so many ticks, or turned by so much. */
	private static final double CUT = 4.0;
	private static final float CUT_TURN = 35.0F;
	private static final double AWAY = 60.0;

	/** How a craft was a tick ago (its move: null: not known, it has only just come into the picture). */
	private record Was(String place, Vec3 at, @Nullable Vec3 move, float yaw, float pitch, float roll, @Nullable Track track) {
	}

	private static final Map<String, Was> WERE = new HashMap<>();
	private static final Map<String, String> TOLD = new TreeMap<>();
	private static String shot = "";
	private static boolean dark;

	private FlightRun() {
	}

	/** Looks on at what is played, once a tick; new faults, one line each. */
	public static List<String> tick(VoyageSession s) {
		Map<String, String> found = new TreeMap<>();
		FilmRun run = s.film;
		// (The film has already counted on when one looks.)
		int age = run == null ? 0 : run.age() - 1;
		String now = run == null ? "" : run.film.id + " shot " + run.film.shotAt(Math.max(0, age));
		look(s, run == null ? s.stages().stream().map(Object::toString).toList().toString() : now, run == null ? null : run.film, age, found);
		found.keySet().removeAll(TOLD.keySet());
		TOLD.putAll(found);
		return new ArrayList<>(found.values());
	}

	public static void begin() {
		WERE.clear();
		TOLD.clear();
		shot = "";
	}

	/** Whether the player looks that way, with nothing in between. */
	private static boolean watched(VoyageSession s, Vec3 at) {
		Vec3 eye = s.eye();
		Vec3 to = at.add(0.0, 0.8, 0.0).subtract(eye);
		return to.length() < 6.0 || to.normalize().dot(s.player().getLookAngle()) > 0.35 && (Sight.clear(s, eye, at.add(0.0, 0.8, 0.0)) || Sight.clear(s, eye, at.add(0.0, 1.8, 0.0)));
	}

	/** All craft now against a tick ago. */
	private static void look(VoyageSession s, String where, @Nullable Film film, int age, Map<String, String> found) {
		boolean cut = !where.equals(shot);
		// (Also when it has gone wrong: everything stops, it gets dark, and all begins anew.)
		boolean hidden = film == null ? cut || s.failing() : age < 0 || dark(film, age);
		// (Whoever cannot see it does not mind.)
		boolean change = hidden || dark;
		shot = where;
		dark = hidden;
		Set<String> here = new HashSet<>();

		for (Actor actor : s.actors()) {
			Double wide = CRAFT.get(actor.look.contains(":") ? actor.look.substring(0, actor.look.indexOf(':')) : actor.look);

			if (wide == null || actor.hidden || actor.key.startsWith("sky.") || actor.key.startsWith("ev.") || actor.key.startsWith("folk.")) {
				continue;
			}

			here.add(actor.key);
			Was was = WERE.get(actor.key);
			Vec3 at = actor.pos();
			Vec3 move = was == null || !was.place.equals(actor.place) ? Vec3.ZERO : at.subtract(was.at);
			// (Put on another track somewhere else: its speed is measured anew.)
			boolean anew = was == null || !was.place.equals(actor.place) || (cut || change) && was.track != actor.track();
			WERE.put(actor.key, new Was(actor.place, at, anew ? null : move, actor.yaw, actor.pitch, actor.roll, actor.track()));

			if (was == null || !was.place.equals(actor.place) || change || film == null && (was.track == null && actor.track() == null || actor.distance(s.pos()) > 260.0)) {
				continue;
			}

			double speed = move.length();
			String name = actor.key + " in " + where;
			String tell = String.format(Locale.ROOT, " (%s at %.1f %.1f %.1f, tick %d)", name, at.x, at.y, at.z, age);
			float turned = Math.abs(Mth.wrapDegrees(actor.yaw - was.yaw));

			if (cut) {
				// (Somewhere else altogether: time has passed.)
				double before = was.move == null ? 0.0 : was.move.length();

				if (speed > AWAY) {
					continue;
				}

				if (speed > CUT + 3.0 * before) {
					found.put("cut " + name, String.format(Locale.ROOT, "JUMPS %.1f BLOCKS BETWEEN TWO SHOTS", speed) + tell);
				} else if (turned > CUT_TURN) {
					found.put("cut " + name, String.format(Locale.ROOT, "TURNED BY %.0f BETWEEN TWO SHOTS", turned) + tell);
				}

				continue;
			}

			if (was.move == null || was.track != actor.track() && (speed > AWAY || film == null && speed > CUT && !watched(s, was.at) && !watched(s, at))) {
				// (Or taken from far away for something new, or from where nobody sees it to where nobody sees it.)
				WERE.put(actor.key, new Was(actor.place, at, null, actor.yaw, actor.pitch, actor.roll, actor.track()));
				continue;
			}

			double jerk = move.subtract(was.move).length();

			if (jerk > Math.max(JERK, JERKS * Math.max(speed, was.move.length()))) {
				found.put("jerk " + name, String.format(Locale.ROOT, "JERKS FROM %.2f TO %.2f BLOCKS A TICK", was.move.length(), speed) + tell);
			}

			boolean thrown = actor.track() != null && actor.track().thrown();

			if (turned > TURN && !thrown) {
				found.put("turn " + name, String.format(Locale.ROOT, "SPINS BY %.1f IN A TICK", turned) + tell);
			}

			if (!thrown && (Math.abs(Mth.wrapDegrees(actor.roll - was.roll)) > LEAN || Math.abs(Mth.wrapDegrees(actor.pitch - was.pitch)) > LEAN)) {
				found.put("lean " + name, String.format(Locale.ROOT, "TIPS BY %.1f AND %.1f IN A TICK", actor.roll - was.roll, actor.pitch - was.pitch) + tell);
			}

			double flat = move.horizontalDistance();

			if (flat > 0.2 && flat > 0.35 * speed) {
				float aside = Math.abs(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-move.x, move.z)) - actor.yaw));

				if (aside > ASIDE) {
					found.put("nose " + name, String.format(Locale.ROOT, "FLIES %.0f OFF ITS NOSE", aside) + tell);
				}
			}

			if (wide > 0.0 && speed > 0.3 && actor.place.equals(Where.PLANET)) {
				String hit = hits(actor, wide);

				if (hit != null) {
					found.put("hits " + name, "FLIES THROUGH " + hit + tell);
				}
			}
		}

		WERE.keySet().retainAll(here);
	}

	/** Whether nothing is seen of the film just now. */
	private static boolean dark(Film film, int age) {
		Film.Shot now = film.shots().get(film.shotAt(age));
		return now.black || age <= 2 || now.fadeIn > 0 && age - now.from <= 1 || now.fadeOut > 0 && now.to - age <= 1;
	}

	/** What of the map its hull is in (measured well inside of it). */
	private static @Nullable String hits(Actor actor, double wide) {
		double a = Math.toRadians(actor.yaw);
		OsmaraMap map = OsmaraMap.get();

		for (double along : new double[] {0.0, 0.7, -0.7}) {
			for (double across : new double[] {0.0, 0.6, -0.6}) {
				double x = actor.x - Math.sin(a) * along * wide + Math.cos(a) * across * wide;
				double z = actor.z + Math.cos(a) * along * wide + Math.sin(a) * across * wide;
				BlockState state = map.at(Mth.floor(x), Mth.floor(actor.y + 1.5), Mth.floor(z));

				if (state != null && state.blocksMotion()) {
					return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
				}
			}
		}

		return null;
	}

	/** Flies every film whose name begins so, tick by tick, without waiting for it. What went wrong is told. */
	public static String films(VoyageSession s, String prefix) {
		VoyageProgress progress = s.progress();
		Set<String> flags = new java.util.TreeSet<>(progress.flags);
		Map<String, Integer> counts = new TreeMap<>(progress.counts);
		Map<String, String> found = new TreeMap<>();
		List<String> stuck = new ArrayList<>();
		int films = 0;
		int craft = 0;

		for (Film film : Films.all()) {
			if (!film.id.startsWith(prefix)) {
				continue;
			}

			films++;
			Set<String> before = new HashSet<>();

			for (Actor actor : s.actors()) {
				before.add(actor.key);
			}

			begin();
			FilmRun run = new FilmRun(s, film, "check", null);
			run.skipping = true;
			s.film = run;
			int next = 0;
			Set<String> flown = new HashSet<>();

			for (int age = 0; age < film.length(); age++) {
				for (Actor actor : List.copyOf(s.actors())) {
					if (actor.track() != null) {
						actor.step(null);
					}
				}

				while (next < film.events().size() && film.events().get(next).at() <= age) {
					Film.Event event = film.events().get(next++);

					try {
						s.asQuest("check", () -> event.then().accept(s));
					} catch (RuntimeException error) {
						// (Somebody is missing whom only the mission itself brings along.)
						stuck.add(film.id + "@" + event.at() + " " + error.getClass().getSimpleName());
					}

					s.film = run;
				}

				look(s, film.id + " shot " + film.shotAt(age), film, age, found);

				for (Map.Entry<String, Was> was : WERE.entrySet()) {
					if (was.getValue().track != null) {
						flown.add(was.getKey());
					}
				}
			}

			craft += flown.size();
			s.film = null;

			for (Actor actor : List.copyOf(s.actors())) {
				if (!before.contains(actor.key)) {
					s.remove(actor);
				}
			}
		}

		begin();
		progress.flags = flags;
		progress.counts = counts;
		s.putBack(false);
		return films + " films, " + craft + " craft flown, " + found.size() + " faults " + String.join("; ", found.values()) + (stuck.isEmpty() ? "" : " (" + stuck.size() + " things in them need their mission)");
	}
}
