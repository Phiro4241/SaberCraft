package com.phiro.sabercraft.voyage.quest.m8;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.StepUp;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: dusk under the lamp: somebody ought to say something, and nobody can. */
final class Speech {
	/** Where she stands in the end: on a crate beneath the lamp. */
	static final Where CRATE = Where.map(338.6, 86.0, 264.7, 90.0F);
	/** From where she steps up on it. */
	private static final Where BEFORE = Where.map(338.6, 86.0, 264.7 - StepUp.CRATE, 0.0F);
	static final Where PLAYER = Where.map(333.6, 86.0, 264.9, -90.0F);
	/** The crowd in rows across the mole: look, x, z, what they hold. */
	private static final Object[][] CROWD = {
			{"docker:4", 331.4, 262.9, "harpoon"}, {"woman:6", 331.8, 266.6, ""}, {"fisher:4", 330.3, 265.4, "rod"}, {"old:7", 330.0, 263.7, "basket"},
			{"man:3", 329.0, 262.6, ""}, {"woman:5", 328.9, 266.8, "broom"}, {"farmer:5", 327.8, 264.6, ""}, {"child:4", 332.8, 266.9, "doll"},
			{"docker:7", 326.9, 263.0, ""}, {"old:9", 326.6, 266.2, ""}, {"woman:9", 326.3, 264.5, "lantern"}};

	private Speech() {
	}

	static void stages(Quest quest) {
		quest.stage("dusk")
				.at(s -> PLAYER)
				.silent().held().empty()
				.hour(19.2, true).tide(1.0F).weather(0.03F)
				.music("none")
				.enter(s -> {
					s.forget(Night.PASSING);
					s.tideFree();

					if (s.restored()) {
						gathered(s);
						s.after(30, () -> talk(s));
						return;
					}

					// (Behind black: they come, one after the other, and stand there.)
					s.fade(16, 26, 26, "m8.evening");
					s.after(17, () -> {
						s.tideNow();
						s.tp(PLAYER);
						gathered(s);
					});
					s.after(78, () -> talk(s));
				});
	}

	private static void talk(VoyageSession s) {
		s.talk("m8.dusk", () -> s.film("m8.speech", x -> x.go(Afternoon.ID, "quay")), "sefa", "tarn", "dax", "marl", "mira", "juna", "ansa", "elin");
	}

	/** Everyone who is anybody, in a half circle round a crate on which nobody stands: from where the player is nobody who speaks is behind another. */
	static void gathered(VoyageSession s) {
		Town.clear(s);
		Town.built(s);
		Vec3 crate = CRATE.at();
		Town.thing(s, "m8.crate", "crate:3", Where.map(crate.x, 86.0, crate.z, 0.0F));
		stands(s, "sefa", 336.8, 262.2, "book", "");
		stands(s, "marl", 335.6, 262.3, "", "crossed");
		stands(s, "dax", 334.3, 266.4, "", "hips");
		stands(s, "rorrak", 332.6, 267.4, "", "");
		stands(s, "mira", 336.2, 267.4, "", "");
		stands(s, "juna", 333.2, 262.0, "wrench", "");
		stands(s, "ansa", 334.1, 262.6, "", "crossed");
		stands(s, "kestrel", 331.2, 262.0, "", "crossed");
		stands(s, "bo", 337.75, 262.0, "", "");
		stands(s, "wenna", 338.0, 267.8, "", "listen");
		Crew.elin(s);

		if (s.has("c2.hale.saved")) {
			stands(s, "hale", 341.95, 268.9, "", "");
		}

		if (Afternoon.tamsin(s)) {
			stands(s, "tamsin", 330.4, 267.5, "rope", "");
		}

		if (s.has("c2.gate")) {
			stands(s, "tarn", 335.2, 265.8, "letter", "");
		}

		for (int i = 0; i < CROWD.length; i++) {
			Object[] one = CROWD[i];
			double x = (Double) one[1];
			double z = (Double) one[2];
			Actor actor = Town.thing(s, "m8.crowd." + i, (String) one[0], Where.map(x, 86.0, z, Where.look(new Vec3(x, 86.0, z), crate)));
			actor.hold((String) one[3]);
			actor.act(i % 4 == 1 ? "crossed" : "");
		}
	}

	private static void stands(VoyageSession s, String key, double x, double z, String held, String act) {
		Actor actor = s.cast(key, Where.map(x, 86.0, z, Where.look(new Vec3(x, 86.0, z), CRATE.at())));
		actor.hold(held);
		actor.act(act);
	}

	// --- The film --------------------------------------------------------------------------------------------------------

	/** The shortest speech this town has ever heard. */
	static Film film() {
		Film film = Film.of("m8.speech").stand(s -> PLAYER).end(s -> PLAYER).music("music.voyage_farewell");
		film.shot(40, Point.at(326.4, 88.9, 262.0), Point.at(338.4, 87.4, 264.8), Point.at(327.0, 88.8, 262.1), Point.at(338.4, 87.5, 264.8)).without()
				.at(6, s -> {
					Actor sefa = s.actor("sefa");

					if (sefa != null) {
						s.walk(sefa, BEFORE, 1.3, () -> StepUp.begin(s, sefa, () -> sefa.yaw = CRATE.yaw()));
					}
				});
		// Up on it: one foot, a push, the other foot.
		film.shot(80, Point.at(336.9, 87.4, 266.7), Point.at(338.6, 86.9, 264.2), Point.at(336.8, 87.6, 266.6), Point.at(338.6, 87.5, 264.5)).fov(0.9).without()
				.show(12, s -> s.sound("voyage.chair_scrape", CRATE.at(), 0.7F, 1.0F))
				.show(34, s -> s.sound("voyage.chair_scrape", CRATE.at(), 0.6F, 0.85F));
		film.shot(120, Point.at(336.2, 87.6, 265.9), Point.at(338.6, 88.35, 264.7), Point.at(336.4, 87.7, 265.7), Point.at(338.6, 88.4, 264.7)).fov(0.72).without()
				.at(0, Speech::up)
				.say(22, "sefa", "m8.speech.1");
		film.shot(96, Point.at(341.4, 89.4, 263.4), Point.at(332.0, 87.0, 265.2), Point.at(341.5, 89.5, 263.8), Point.at(332.0, 87.0, 265.0)).fov(0.86)
				.say(8, "sefa", "m8.speech.2");
		film.shot(116, Point.at(336.6, 87.9, 263.5), Point.at(338.6, 88.45, 264.7), Point.at(336.8, 87.95, 263.6), Point.at(338.6, 88.45, 264.7)).fov(0.62).without()
				.say(6, "sefa", "m8.speech.3");
		film.shot(64, Point.at(333.2, 87.6, 263.9), Point.at(334.4, 87.5, 266.9), Point.at(333.0, 87.6, 264.1), Point.at(334.4, 87.5, 266.9)).fov(0.7).without()
				.show(18, s -> {
					Actor dax = s.actor("dax");

					if (dax != null) {
						dax.act("nod");
					}
				})
				.say(8, "sefa", "m8.speech.4");
		// Behind them, over the edge, without a sound.
		film.shot(150, Point.at(345.6, 87.3, 268.9), Point.at(351.4, 85.9, 262.6), Point.at(345.0, 87.7, 269.2), Point.at(351.0, 86.2, 262.4)).without()
				.at(0, s -> {
					s.tideHold(Night.EDGE);
					s.hourTo(20.3, 140);
				})
				.show(30, s -> s.sound("voyage.fog_rise", new Vec3(350.0, 85.0, 263.0), 1.4F, 0.8F))
				.at(96, s -> Night.bell(s, 1))
				.fadeOut(24);
		return film;
	}

	private static void up(VoyageSession s) {
		Actor sefa = s.actor("sefa");

		if (sefa != null) {
			sefa.arriveNow();
			sefa.at(CRATE.plus(0.0, StepUp.HIGH, 0.0));
			sefa.act("");
		}
	}
}
