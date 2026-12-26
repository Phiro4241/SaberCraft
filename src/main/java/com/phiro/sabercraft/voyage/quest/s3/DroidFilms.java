package com.phiro.sabercraft.voyage.quest.s3;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: what a core shows last (the place of the next), how the fifth ends, and a line that begins again. */
public final class DroidFilms {
	private DroidFilms() {
	}

	public static List<Film> all() {
		return List.of(swing(), anchor(), clock(), none(), out(), last());
	}

	private static Film see(String id, int back, double hour, Where stand) {
		return Film.of(id).stand(s -> stand).end(s -> Cores.PLACES.get(back - 1).before()).music("none");
	}

	private static void then(VoyageSession s, double hour, int next) {
		s.fogAt(Double.NaN);
		s.hour(hour);
		s.tideNow();
		Cores.Place place = Cores.PLACES.get(next - 1);
		Actor core = Cores.core(s, place.at(), place.yaw());
		core.scale = 1.0F;
	}

	private static Film swing() {
		return see("s3.see.swing", 1, 16.4, Where.map(528.4, 59.0, 150.2, -40.0F))
				.shot(120, Point.at(521.5, 63.0, 146.4), Point.at(529.6, 65.4, 152.2), Point.at(525.4, 63.2, 148.9), Point.at(529.8, 64.4, 152.6)).grey(0.35).fadeIn(14).fadeOut(16).without()
				.at(0, s -> then(s, 16.4, 2))
				.show(8, s -> s.sound("voyage.rope_creak", new Vec3(530.0, 66.0, 152.0), 1.0F, 1.0F))
				.show(30, s -> s.sound("voyage.children_far", new Vec3(530.0, 64.0, 152.0), 0.8F, 1.0F))
				.show(70, s -> s.sound("voyage.rope_creak", new Vec3(530.0, 66.0, 152.0), 1.0F, 0.92F))
				.say(16, "seventeen", "s3.next.2");
	}

	private static Film anchor() {
		return see("s3.see.anchor", 2, 18.5, Where.map(399.8, 67.0, 359.6, 180.0F))
				.shot(120, Point.at(412.0, 66.0, 374.0), Point.at(401.0, 69.0, 357.0), Point.at(410.0, 66.6, 372.0), Point.at(400.4, 68.8, 357.6)).grey(0.35).fadeIn(14).fadeOut(16).without()
				.at(0, s -> then(s, 18.5, 3))
				.show(6, s -> s.sound("voyage.wind_high", new Vec3(402.0, 68.0, 362.0), 1.0F, 0.8F))
				.say(16, "seventeen", "s3.next.3");
	}

	private static Film clock() {
		return see("s3.see.clock", 3, 6.8, Where.map(403.8, 62.0, 175.5, 100.0F))
				.shot(120, Point.at(411.0, 66.5, 184.0), Point.at(401.6, 62.6, 174.6), Point.at(409.4, 67.6, 184.6), Point.at(401.4, 62.6, 174.2)).grey(0.35).fadeIn(14).fadeOut(16).without()
				.at(0, s -> then(s, 7.0, 4))
				.show(6, s -> s.sound("voyage.wind_plain", new Vec3(402.0, 63.0, 176.0), 0.8F, 1.0F))
				.say(16, "seventeen", "s3.next.4");
	}

	/** The fourth shows nothing of the fifth. */
	private static Film none() {
		return see("s3.see.none", 4, 12.0, Cores.PLACES.get(3).before())
				.black(96)
				.at(0, s -> s.fogAt(Double.NaN))
				.show(10, s -> s.sound("voyage.stone_wrong", null, 0.4F, 0.6F))
				.say(14, "seventeen", "s3.next.5");
	}

	/** Home, at a walk that does not squeak. And what he did there. */
	private static Film out() {
		Film film = Film.of("s3.out").stand(s -> Where.map(338.0, 84.0, 362.0, 90.0F)).end(s -> Dock.BEFORE).music("none")
				.shot(150, Point.at(332.0, 85.4, 361.6), Point.at(343.0, 85.5, 361.9), Point.at(331.2, 85.6, 361.8), Point.at(343.0, 85.7, 361.8)).fov(0.85).grey(0.35).fadeIn(12).fadeOut(30).without()
				.at(0, s -> {
					Actor his = s.cast("s3.self", "seventeen", Where.map(347.0, 84.0, 361.8, 90.0F));
					his.attentive = false;
					his.name = "";
					s.walk(his, Where.map(336.0, 84.0, 362.9, 90.0F), 1.25, null);
				});

		for (int i = 0; i < 5; i++) {
			film.show(14 + i * 26, s -> {
				Actor his = s.actor("s3.self");

				if (his != null) {
					s.sound("droid.step", his.pos(), 1.0F, 0.6F);
					s.sound("voyage.rope_creak", his.pos(), 0.35F, 1.9F);
				}
			});
		}

		film.black(258);

		for (int i = 0; i < 5; i++) {
			// Five screws, five clicks.
			film.show(16 + i * 19, s -> s.sound("voyage.ui_tick", null, 0.9F, 0.7F)).show(24 + i * 19, s -> s.sound("droid.step", null, 0.35F, 1.7F));
		}

		return film.say(12, "", "s3.line.511").say(124, "", "s3.line.512").say(192, "", "s3.line.513").at(200, s -> s.fogAt(Double.NaN));
	}

	/** Evening. Whoever comes by gets in line. */
	private static Film last() {
		return Film.of("s3.last").stand(s -> Dock.SIXTEENTH).end(s -> Dock.SIXTEENTH).music("music.voyage_farewell")
				.shot(170, Point.at(309.0, 81.7, 209.4), Point.at(311.2, 81.1, 213.6), Point.at(308.6, 81.9, 209.0), Point.at(311.5, 81.0, 213.6)).fov(0.92).fadeIn(10)
				.at(0, s -> s.hourTo(20.4, 440))
				.say(30, "seventeen", "s3.beat.6")
				.shot(290, Point.at(307.8, 82.6, 208.8), Point.at(312.6, 80.9, 213.8), Point.at(307.0, 84.2, 207.8), Point.at(314.0, 80.6, 214.2)).fov(0.95).fadeOut(40)
				.at(0, s -> {
					int[] units = {16, 9, 4};

					for (int i = 0; i < 3; i++) {
						Actor unit = s.cast("s3.dock." + i, "dockdroid:" + (20 + units[i]), Where.map(320.5 + i * 1.8, 80.0, 212.2 + i * 0.6, 90.0F));
						unit.attentive = false;
						unit.name = "";
						int n = i;
						s.walk(unit, Where.map(313.4 + i * 1.35, 80.0, 213.6 + i * 0.05, 90.0F), 1.35 + i * 0.05, () -> {
							unit.act("carry");
							s.sound("droid.step", unit.pos(), 0.9F, 0.6F + n * 0.05F);
						});
					}
				})
				.at(288, s -> {
					for (int i = 0; i < 3; i++) {
						s.dismiss("s3.dock." + i);
					}
				});
	}
}
