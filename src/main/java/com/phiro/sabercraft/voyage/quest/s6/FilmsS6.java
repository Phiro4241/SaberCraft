package com.phiro.sabercraft.voyage.quest.s6;

import java.util.List;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the hollow behind the ribs, before somebody goes down into it. */
public final class FilmsS6 {
	private FilmsS6() {
	}

	public static List<Film> films() {
		return List.of(den());
	}

	private static Film den() {
		return Film.of("s6.den").stand("ribs.den.edge").music("none")
				// Six lamps that nobody has lit for a long time.
				.shot(90, Point.at(612.0, 47.6, 670.4), Point.at(600.5, 44.8, 686.0), Point.at(610.4, 46.8, 672.0), Point.at(600.5, 44.8, 687.0)).fov(0.9).fadeIn(14)
				// What he has carried home.
				.show(60, s -> s.sound("voyage.jaw_growl", Where.of("ribs.den.hole").at(), 1.2F, 0.45F))
				.shot(80, Point.at(600.9, 45.0, 694.6), Point.at(601.2, 44.5, 700.2), Point.at(600.9, 44.9, 696.2), Point.at(601.2, 44.5, 700.4)).fov(0.7)
				// Out of the dark, at somebody small.
				.shot(70, Point.at(601.5, 45.7, 698.6), Point.at(600.5, 45.2, 668.5), Point.at(601.3, 45.6, 697.0), Point.at(600.5, 45.2, 668.5)).fov(0.55)
				.show(40, s -> s.sound("voyage.jaw_growl", Where.of("ribs.den.hole").at(), 1.6F, 0.6F));
	}
}
