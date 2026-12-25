package com.phiro.sabercraft.voyage.quest.s5;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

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
				// The youngest of the eleven.
				.shot(130, Point.at(161.4, 33.0, 635.3), Point.at(156.0, 32.85, 634.3), Point.at(160.5, 33.0, 634.8), Point.at(158.4, 32.9, 634.4)).fov(0.44, 0.36).without().free()
				// From in there: the room, very small, and somebody on a bench.
				.shot(130, Point.at(157.0, 32.8, 633.2), Point.at(161.6, 32.9, 635.0), Point.at(155.6, 33.0, 632.4), Point.at(161.6, 32.9, 634.9)).fov(0.62).fadeOut(16).free();
	}

	/** It goes round behind the glass, all the time. */
	public static void small(VoyageSession s) {
		if (s.actor("s5.small") == null) {
			Actor small = s.cast("s5.small", "prop:gauge_life:40", new Where(Where.PLANET, new Vec3(158.9, 32.9, 634.4), 0.0F));
			small.attentive = false;
			small.name = "";
			rounds(s);
		}
	}

	private static void rounds(VoyageSession s) {
		if (s.actor("s5.small") instanceof Actor small) {
			String quest = small.quest;
			small.ride(Track.from(158.9, 32.9, 634.4).to(70, 158.6, 33.2, 634.9).to(80, 159.0, 32.9, 635.6).to(80, 158.7, 32.5, 635.0).to(90, 159.0, 32.7, 634.0).to(70, 158.7, 33.1, 633.7).to(80, 158.9, 32.9, 634.4).level(),
					() -> s.asQuest(quest, () -> rounds(s)));
		}
	}
}
