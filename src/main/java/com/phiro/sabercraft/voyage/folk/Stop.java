package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Cond;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: one stop of a day or a round: {@code place [~gait] [acts] [from-to] [*speed] [?condition]}.
 *
 * <pre>
 * town.dock.cargo ~carry:crate count:datapad+think 20-40 *1.2 ?!done:m8
 * </pre>
 *
 * There it goes carrying a crate, 1.2 blocks a second, and then counts and thinks in turns for 20 to
 * 40 seconds. An act is {@code act}, {@code act:held} or {@code !pose} (lean, ground, kneel, crouch,
 * sit, lie) for the whole stop; {@code _} means nothing.
 */
public record Stop(Place place, Acted gait, List<Acted> acts, Actor.@Nullable Pose pose, float from, float to, float speed, Cond when) {
	/** What one does, with what in the hands (empty: nothing of its own). */
	public record Acted(String act, String held) {
		static final Acted NONE = new Acted("", "");

		static Acted of(String text) {
			int colon = text.indexOf(':');
			String act = colon < 0 ? text : text.substring(0, colon);
			return new Acted(act.equals("_") ? "" : act, colon < 0 ? "" : text.substring(colon + 1));
		}
	}

	/** The stop a line describes; null when its place is not on the map. */
	static @Nullable Stop of(String text) {
		String[] words = text.strip().split("\\s+");
		Place place = Place.of(words[0]);
		Acted gait = Acted.NONE;
		List<Acted> acts = new ArrayList<>();
		Actor.Pose pose = null;
		float from = 18.0F;
		float to = 40.0F;
		float speed = 0.0F;
		Cond when = Cond.ALWAYS;

		for (int i = 1; i < words.length; i++) {
			String word = words[i];

			if (word.startsWith("~")) {
				gait = Acted.of(word.substring(1));
			} else if (word.startsWith("*")) {
				speed = Float.parseFloat(word.substring(1));
			} else if (word.startsWith("?")) {
				when = Cond.of(word.substring(1));
			} else if (word.matches("[0-9.]+-[0-9.]+")) {
				int dash = word.indexOf('-');
				from = Float.parseFloat(word.substring(0, dash));
				to = Float.parseFloat(word.substring(dash + 1));
			} else {
				for (String one : word.split("\\+")) {
					if (one.startsWith("!")) {
						pose = Actor.Pose.valueOf(one.substring(1).toUpperCase(Locale.ROOT));
					} else {
						acts.add(Acted.of(one));
					}
				}
			}
		}

		return place == null ? null : new Stop(place, gait, List.copyOf(acts), pose, from, to, speed, when);
	}

	/** Several, parted by {@code |}; those whose place is missing are left out. */
	static List<Stop> list(String text) {
		List<Stop> stops = new ArrayList<>();

		for (String one : text.split("\\|")) {
			if (!one.isBlank()) {
				Stop stop = of(one);

				if (stop != null) {
					stops.add(stop);
				}
			}
		}

		return List.copyOf(stops);
	}

	/** How long one stays (ticks). */
	int stay(RandomSource random) {
		return Math.round((this.from + (this.to - this.from) * random.nextFloat()) * 20.0F);
	}

	Acted act(RandomSource random) {
		return this.acts.isEmpty() ? Acted.NONE : this.acts.get(random.nextInt(this.acts.size()));
	}

	boolean fits(VoyageSession s) {
		return this.when.test(s);
	}
}
