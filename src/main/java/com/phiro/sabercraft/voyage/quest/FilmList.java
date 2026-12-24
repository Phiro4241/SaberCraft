package com.phiro.sabercraft.voyage.quest;

import java.util.List;
import java.util.function.Supplier;

import com.phiro.sabercraft.voyage.Film;

/** Phase 34: the films of the second chapter, by the class that has them. */
public final class FilmList {
	private FilmList() {
	}

	public static List<Supplier<List<Film>>> all() {
		return List.of(
				Mission1::films);
	}
}
