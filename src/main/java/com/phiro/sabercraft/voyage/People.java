package com.phiro.sabercraft.voyage;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Phase 34: everyone with a name of their own in the second chapter: their model, their size and
 * whether they live here (then they have a day of their own, see the residents).
 */
public final class People {
	/** A person: the model, whether they are a resident, and what is set on their actor. */
	public record Person(String key, String look, boolean resident, Consumer<Actor> fit) {
	}

	private static final Map<String, Person> ALL = new LinkedHashMap<>();
	/** How actors of a model are made (their body, what they hold), by the first part of its name. */
	private static final Map<String, Consumer<Actor>> KINDS = new LinkedHashMap<>();

	private People() {
	}

	/** Someone who comes and goes with the story. */
	public static void person(String key, String look, Consumer<Actor> fit) {
		ALL.put(key, new Person(key, look, false, fit));
	}

	public static void person(String key) {
		person(key, key, actor -> {
		});
	}

	/** Someone who lives here. */
	public static void resident(String key, String look, Consumer<Actor> fit) {
		ALL.put(key, new Person(key, look, true, fit));
	}

	/** Every actor whose model begins with that name is made so. */
	public static void kind(String look, Consumer<Actor> fit) {
		KINDS.put(look, fit);
	}

	public static boolean resident(String key) {
		Person person = ALL.get(key);
		return person != null && person.resident;
	}

	public static Map<String, Person> all() {
		return ALL;
	}

	/** The actor of a person as they are by default. */
	public static Actor make(String key, Where where) {
		Person person = ALL.get(key);
		Actor actor = new Actor(key, person == null ? key : person.look, where);
		fit(actor);

		if (person != null) {
			person.fit.accept(actor);
		}

		return actor;
	}

	/** Whether that is the look of somebody: a person, a droid, a beast; not a craft, a rope, a light. */
	public static boolean known(String look) {
		int end = 0;

		while (end < look.length() && look.charAt(end) != ':' && look.charAt(end) != '+') {
			end++;
		}

		return KINDS.containsKey(look.substring(0, end));
	}

	/** Sets what the kind of its model says. */
	static void fit(Actor actor) {
		int colon = actor.look.indexOf(':');
		Consumer<Actor> kind = KINDS.get(colon < 0 ? actor.look : actor.look.substring(0, colon));

		if (kind != null) {
			kind.accept(actor);
		}
	}
}
