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
				Mission1::films,
				Mission2::films,
				Mission3::films,
				Mission4::films,
				Mission5::films,
				Mission6::films,
				Mission7::films,
				Mission8::films,
				Mission9::films,
				Mission10::films,
				SideCatch::films,
				SideGrave::films,
				SideDroids::films,
				SideRush::films,
				SideGauge::films,
				SideBounties::films);
	}
}
