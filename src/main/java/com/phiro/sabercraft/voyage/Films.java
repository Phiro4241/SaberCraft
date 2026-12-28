package com.phiro.sabercraft.voyage;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

/**
 * Phase 34: the films of the second chapter by their name. Each quest's class gives its own
 * ({@link com.phiro.sabercraft.voyage.quest.FilmList}); both sides read the same.
 */
public final class Films {
	private static @Nullable Map<String, Film> all;
	private static final Map<String, Film> MORE = new LinkedHashMap<>();

	private Films() {
	}

	private static synchronized Map<String, Film> map() {
		if (all == null) {
			Map<String, Film> map = new LinkedHashMap<>();

			for (Supplier<List<Film>> films : com.phiro.sabercraft.voyage.quest.FilmList.all()) {
				for (Film film : films.get()) {
					film.settle();

					if (map.put(film.id, film) != null) {
						throw new IllegalArgumentException("Film twice: " + film.id);
					}
				}
			}

			all = map;
		}

		return all;
	}

	public static @Nullable Film get(String id) {
		Film more = MORE.get(id);
		return more != null ? more : map().get(id);
	}

	public static Collection<Film> all() {
		return map().values();
	}

	/** A film more (for the tests). */
	public static void add(Film film) {
		MORE.put(film.id, film);
	}
}
