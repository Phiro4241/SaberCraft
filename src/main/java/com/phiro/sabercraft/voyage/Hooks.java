package com.phiro.sabercraft.voyage;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import com.phiro.sabercraft.SaberCraft;

/** Phase 34: what the script can have done by name ({@code <<do m1.open>>}). */
public final class Hooks {
	private static final Map<String, Consumer<VoyageSession>> ALL = new HashMap<>();

	private Hooks() {
	}

	public static void on(String name, Consumer<VoyageSession> then) {
		if (ALL.put(name, then) != null) {
			throw new IllegalArgumentException("Hook twice: " + name);
		}
	}

	/** Somebody takes off what they wear and hold already ({@code <<hold ...>>}): so many ticks later it is no longer on them, but in their hands. */
	public static void off(String name, String key, String thing, int after, String look) {
		on(name, session -> session.after(after, () -> {
			Actor actor = session.actor(key);

			if (actor != null && actor.held.equals(thing)) {
				actor.look = look;
			}
		}));
	}

	static void run(String name, VoyageSession session) {
		Consumer<VoyageSession> then = ALL.get(name);

		if (then == null) {
			SaberCraft.LOGGER.warn("Voyage: nothing to do by the name {}", name);
		} else {
			then.accept(session);
		}
	}

	/** Whether there is one (for the tests). */
	public static boolean has(String name) {
		return ALL.containsKey(name);
	}
}
