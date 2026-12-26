package com.phiro.sabercraft.voyage.quest.s1;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the films of the night on the fog. */
public final class CatchFilms {
	private CatchFilms() {
	}

	public static List<Film> all() {
		return List.of(strand(), free(), black());
	}

	private static void with(VoyageSession s, String key, Consumer<Actor> then) {
		Actor actor = s.actor(key);

		if (actor != null) {
			then.accept(actor);
		}
	}

	/** The fog goes up or down within so many ticks. */
	private static void fog(VoyageSession s, double from, double to, int ticks) {
		for (int i = 0; i <= ticks; i += 2) {
			double y = from + (to - from) * (0.5 - 0.5 * Math.cos(Math.PI * i / ticks));
			s.after(i, () -> s.fogAt(y));
		}
	}

	/** The bank comes up out of the fog, and with it what hung on the line. */
	private static Film strand() {
		return Film.of("s1.strand").stand(s -> Bank.HERE).end(s -> Bank.HERE).music("none")
				.at(0, s -> {
					Bank.set(s);
					s.dismiss("s1.below");
					s.fogAt(72.9);
					with(s, "s1.calf", calf -> {
						calf.act("thrash");
						calf.ride(Track.from(576.0, 71.4, 507.0).to(34, 567.0, 71.2, 504.0).to(24, Bank.CALF.at().x, Bank.CALF.at().y, Bank.CALF.at().z), null);
					});
					with(s, "bo", bo -> bo.at(Where.map(568.2, 70.0, 501.0, 90.0F)).act("hawser"));
				})
				.shot(92, Point.at(553.2, 76.0, 494.8), Point.at(565.0, 71.0, 503.2), Point.at(553.8, 75.0, 495.6), Point.at(561.2, 70.4, 501.0)).fov(0.86).without()
				.at(4, s -> fog(s, 72.9, 70.9, 110))
				.show(20, s -> s.effect("fogpuff", new Vec3(570.0, 72.8, 505.0), 3.0))
				.show(34, s -> {
					s.sound("voyage.crab_slam", new Vec3(565.0, 70.0, 503.0), 1.2F, 0.8F);
					s.effect("fogpuff", new Vec3(565.0, 72.2, 503.0), 3.4);
					s.effect("dust", new Vec3(564.0, 71.2, 502.6), 2.0);
				})
				.show(56, s -> s.sound("voyage.singer_call", new Vec3(560.0, 71.0, 500.0), 1.2F, 1.6F))
				.at(58, s -> with(s, "s1.calf", calf -> calf.at(Bank.CALF).act("sleep")))
				// From above: an island that was not there.
				.shot(116, Point.at(583.0, 87.0, 520.0), Point.at(562.0, 70.0, 501.0), Point.at(585.0, 84.0, 512.0), Point.at(562.0, 70.0, 501.0)).fov(0.9).without()
				.at(0, s -> with(s, "s1.calf", calf -> calf.at(Bank.CALF).act("sleep")))
				.show(10, s -> s.sound("voyage.sea_memory", null, 0.7F, 0.8F))
				.at(70, s -> fog(s, 70.9, Bank.HIGH, 90))
				.say(24, "bo", "s1.strand.1")
				.shot(104, Point.at(556.0, 71.5, 505.4), Point.at(558.4, 70.9, 501.4), Point.at(555.4, 71.4, 504.6), Point.at(558.0, 70.9, 501.4)).fov(0.8).without()
				.at(0, s -> {
					with(s, "bo", bo -> {
						bo.at(Where.map(565.6, 70.0, 504.4, 80.0F)).act("");
						s.walk(bo, Where.map(561.6, 70.0, 503.9, 120.0F), 1.1, () -> bo.act("listen"));
					});
					with(s, "s1.calf", calf -> calf.act("look"));
				})
				.show(16, s -> s.sound("voyage.singer_call", new Vec3(558.0, 71.0, 501.0), 0.8F, 1.8F))
				.say(40, "bo", "s1.strand.2")
				.at(103, s -> with(s, "bo", bo -> bo.at(Bank.BO).act("")));
	}

	/** She cannot come up to it; so she brings the sea along. */
	private static Film free() {
		return Film.of("s1.free").stand(s -> Where.map(562.7, 70.0, 505.4, 130.0F)).music("none")
				.at(0, s -> {
					s.fogAt(69.3);
					with(s, "bo", bo -> bo.at(Where.map(563.9, 70.0, 506.0, 115.0F)).act(""));
					with(s, "s1.calf", calf -> {
						calf.at(Bank.CALF).act("thrash");
						calf.state = 0;
					});
					s.dismiss("s1.singer");
					Actor net = s.cast("s1.net", "prop:net_heap", Bank.CALF.step(1.9, 0.0, -0.6));
					net.attentive = false;
					net.name = "";
				})
				.shot(98, Point.at(554.4, 71.7, 505.6), Point.at(560.6, 71.0, 501.6), Point.at(554.8, 71.5, 506.2), Point.at(561.2, 71.0, 501.8)).fov(0.86)
				.show(6, s -> s.sound("voyage.crab_slam", Bank.CALF.at(), 0.7F, 1.4F))
				.at(44, s -> with(s, "s1.calf", calf -> calf.act("sleep")))
				.say(38, "bo", "s1.free.1")
				// Past the two of them, out: something gets up out there.
				.shot(150, Point.at(567.8, 72.6, 507.4), Point.at(566.0, 74.4, 486.0), Point.at(567.2, 72.3, 506.6), Point.at(566.0, 77.0, 480.0)).fov(1.0)
				.at(0, s -> {
					Actor singer = s.cast("s1.singer", "singer", new Where(Where.PLANET, new Vec3(570.0, 34.0, 420.0), 0.0F));
					singer.attentive = false;
					singer.name = "";
					singer.ride(Track.from(570.0, 40.0, 414.0).to(66, 567.5, 55.0, 432.0).to(56, 566.0, 68.5, 448.0).to(60, 565.6, 66.0, 450.0), null);
				})
				.show(4, s -> s.sound("voyage.fog_rise", new Vec3(566.0, 70.0, 480.0), 1.6F, 0.6F))
				.show(20, s -> s.sound("voyage.singer_deep", null, 1.4F, 0.6F))
				.show(74, s -> {
					s.shake(1.2, 70);
					s.sound("voyage.singer_call", new Vec3(566.0, 74.0, 476.0), 3.4F, 0.7F);

					for (int i = 0; i < 9; i++) {
						s.effect("fogpuff", new Vec3(554.0 + i * 3.0, 71.0, 480.0 + i % 3 * 2.0), 4.0);
					}
				})
				.at(84, s -> with(s, "bo", bo -> bo.act("cower")))
				.say(92, "bo", "s1.free.2")
				// And all that lay before her comes over the bank.
				.shot(136, Point.at(549.6, 76.4, 510.4), Point.at(561.0, 70.8, 499.0), Point.at(550.4, 75.4, 511.4), Point.at(563.4, 71.2, 494.0)).fov(0.96)
				.at(0, s -> fog(s, 69.3, 72.7, 34))
				.show(6, s -> {
					s.sound("voyage.sea_memory", null, 1.4F, 0.7F);
					s.sound("voyage.fog_rise", new Vec3(562.0, 70.0, 492.0), 1.8F, 1.0F);

					for (int i = 0; i < 8; i++) {
						int n = i;
						s.after(i * 4, () -> s.effect("fogpuff", new Vec3(555.0 + n * 1.8, 71.6, 491.0 + n % 4 * 3.0), 3.4));
					}
				})
				.at(26, s -> with(s, "s1.calf", calf -> {
					calf.act("dive");
					Vec3 at = Bank.CALF.at();
					calf.ride(Track.from(at.x, at.y, at.z).to(22, at.x - 0.6, 71.7, at.z - 0.2).to(40, 563.6, 71.9, 493.0).to(46, 568.0, 70.2, 474.0).to(30, 570.0, 62.0, 462.0), null);
				}))
				.show(40, s -> s.sound("voyage.singer_call", new Vec3(562.0, 72.0, 496.0), 1.4F, 1.75F))
				.at(70, s -> with(s, "s1.singer", singer -> singer.ride(Track.from(singer.x, singer.y, singer.z).to(80, 572.0, 50.0, 430.0).to(60, 580.0, 34.0, 418.0), () -> s.dismiss("s1.singer"))))
				.at(84, s -> fog(s, 72.7, 69.4, 90))
				// What is left: a net.
				.shot(140, Point.at(557.6, 71.3, 505.0), Point.at(561.4, 71.05, 502.2), Point.at(558.0, 71.25, 504.8), Point.at(561.4, 71.05, 502.2)).fov(0.74)
				.at(0, s -> {
					s.dismiss("s1.calf");
					with(s, "s1.net", net -> net.at(Where.map(560.9, 70.0, 502.6, 20.0F)));
					with(s, "bo", bo -> {
						bo.at(Where.map(561.9, 70.0, 502.2, 80.0F)).act("mend");
						bo.pose(Actor.Pose.KNEEL).hold("net");
					});
				})
				.show(4, s -> s.sound("voyage.wind_plain", null, 0.5F, 0.8F))
				.say(52, "bo", "s1.free.3")
				.at(139, s -> {
					s.dismiss("s1.net");
					s.dismiss("s1.singer");
				})
				.fadeOut(24);
	}

	/** Nothing of it is shown. */
	private static Film black() {
		return Film.of("s1.black").stand(s -> Where.map(566.4, 70.0, 503.4, -70.0F)).music("none")
				.black(96)
				.show(0, s -> s.sound("voyage.heartbeat", null, 1.0F, 0.8F))
				.show(24, s -> s.sound("voyage.heartbeat", null, 0.8F, 0.75F))
				.show(52, s -> s.sound("voyage.heartbeat", null, 0.5F, 0.7F))
				.at(0, s -> {
					s.fogAt(69.4);
					s.dismiss("s1.singer");
					with(s, "s1.calf", calf -> calf.at(Bank.CALF).act("dead"));
					with(s, "bo", bo -> bo.at(Where.map(568.0, 70.0, 502.8, -90.0F)).act(""));
				})
				// From far off, small: a lamp, a bank, two people.
				.shot(150, Point.at(548.0, 73.4, 519.0), Point.at(566.0, 71.0, 501.0), Point.at(547.0, 74.6, 521.0), Point.at(566.0, 71.6, 501.0)).fov(0.72).fadeIn(26)
				.show(8, s -> s.sound("voyage.wind_plain", null, 0.6F, 0.7F))
				.show(44, s -> s.sound("voyage.singer_call", new Vec3(600.0, 70.0, 470.0), 3.4F, 0.66F))
				.say(96, "bo", "s1.black.1")
				.fadeOut(20);
	}
}
