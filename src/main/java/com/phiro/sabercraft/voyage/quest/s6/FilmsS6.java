package com.phiro.sabercraft.voyage.quest.s6;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the hollow behind the ribs, before somebody goes down into it. */
public final class FilmsS6 {
	/** So far it comes out of its den. */
	public static final Where OUT = new Where(Where.PLANET, new Vec3(600.9, 44.0, 690.5), 180.0F);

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
				.show(40, s -> s.sound("voyage.jaw_growl", Where.of("ribs.den.hole").at(), 1.6F, 0.6F))
				// It comes out, limping: what it drags along is seen before anybody has to fight it.
				.shot(104, Point.at(607.0, 45.4, 689.4), Point.by("oldtooth", 0.0, 1.5, 0.4), Point.at(606.2, 45.5, 687.2), Point.by("oldtooth", 0.0, 1.5, 0.4)).fov(0.72).lit(11)
				.show(0, s -> {
					Actor beast = s.cast("oldtooth", "oldtooth", Where.of("ribs.den.hole").step(0.0, 0.0, 1.5));
					beast.attentive = false;
					s.walk(beast, OUT, 2.0, () -> beast.act("tug"));
				})
				.show(30, s -> s.sound("voyage.rope_creak", OUT.at(), 1.0F, 0.7F))
				.show(70, s -> s.sound("voyage.rope_creak", OUT.at(), 1.0F, 0.8F))
				// Its neck, its shoulder, the caught leg; it snatches at the meshes.
				.shot(84, Point.at(604.6, 45.5, 687.6), Point.by("oldtooth", 0.3, 1.5, 0.7), Point.at(604.0, 45.3, 686.6), Point.by("oldtooth", 0.3, 1.3, 0.7)).fov(0.66).lit(11)
				.say(6, "", "s6.b.snare")
				.show(16, s -> s.sound("voyage.jaw_yelp", OUT.at(), 0.9F, 0.5F))
				.show(66, s -> {
					if (s.actor("oldtooth") instanceof Actor beast) {
						beast.act("howl");
						s.sound("voyage.jaw_growl", beast.eye(), 1.8F, 0.5F);
					}
				});
	}
}
