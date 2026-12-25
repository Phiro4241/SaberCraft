package com.phiro.sabercraft.voyage.quest.s5;

import java.util.List;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;

/** Phase 34: the pictures behind the glass. */
public final class FilmsS5 {
	private FilmsS5() {
	}

	public static List<Film> films() {
		return List.of(sea());
	}

	private static Film sea() {
		return Film.of("s5.sea").music("music.voyage_lullaby")
				// Somebody on a bench, before the only light in the room.
				.shot(110, Point.at(167.0, 34.0, 636.9), Point.at(161.0, 33.0, 634.6), Point.at(166.6, 33.6, 636.5), Point.at(161.0, 33.1, 634.8)).fov(0.86).fadeIn(18)
				// Along the glass.
				.shot(120, Point.at(159.3, 32.6, 638.6), Point.at(156.0, 31.6, 633.6), Point.at(159.2, 32.3, 636.4), Point.at(155.6, 31.4, 632.6)).fov(0.62).without()
				// One of the eleven.
				.shot(110, Point.at(158.6, 31.7, 635.2), Point.at(153.4, 31.2, 634.2), Point.at(156.6, 31.6, 634.8), Point.at(153.2, 31.2, 634.2)).fov(0.42).without()
				// From in there: the room, very small.
				.shot(120, Point.at(155.0, 32.4, 632.4), Point.at(164.7, 33.2, 635.0), Point.at(153.2, 32.6, 631.8), Point.at(164.7, 33.2, 635.0)).fov(0.7).fadeOut(16);
	}
}
