package com.phiro.sabercraft.voyage.quest.m2;

import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Games;
import com.phiro.sabercraft.voyage.Ground;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.m1.Harbour;
import com.phiro.sabercraft.voyage.vehicle.Course;
import com.phiro.sabercraft.voyage.vehicle.Race;

/** Phase 34: the second mission, first part: a morning without fog, and a speeder that has never run. */
public final class Morning {
	static final double EARLY = 7.6;
	private static final double WORK = 8.6;
	private static final double RIDE = 9.4;
	/** The speeder in the workshop, before it is anybody's. */
	private static final String OLD = "m2.speeder";
	/** Where one sets off: on the old slip, below the boat that lies there. */
	private static final Where HEAD = Where.map(318.5, 82.0, 279.5, -90.0F);
	/** The flags at the foot of the slip: where the first race course begins, too. One round to get to know the speeder, one for the clock. */
	private static final String START = "race.a.0";
	private static final int LAPS = 2;
	/** So many ticks are Juna's own time for a round. */
	private static final int BEST = 640;

	private Morning() {
	}

	/** Everyone where they are in the morning. */
	static void about(VoyageSession s) {
		Harbour.docked(s);
		s.cast("dax", Where.map(316.6, 80.0, 233.4, 60.0F)).act("think");
		s.cast("rorrak", Where.map(314.6, 80.0, 235.4, 160.0F)).act("hug").hold("crate");
		s.cast("mira", Where.of("town.quay")).act("lookout");
		s.cast("kestrel", Where.map(309.4, 80.0, 227.0, 90.0F)).pose(Actor.Pose.GROUND).act("tinker").hold("tool");
		s.cast("r2v7", Where.map(313.6, 80.0, 226.4, 60.0F));
	}

	public static void stages(Quest quest) {
		quest.stage("morning")
				.at("town.cantina.room")
				.goal("@dax")
				.held()
				.hour(EARLY, true)
				.tide(0.0F)
				.music("music.voyage_keelhaven")
				.enter(s -> {
					about(s);
					s.cast("marl", "town.cantina.marl").act("pour").hold("mug");
					s.cast("pip", Where.map(289.6, 86.0, 272.6, 0.0F)).pose(Actor.Pose.CROUCH).act("beckon");
					corners(s);

					if (!s.has("m2.called")) {
						s.film("m2.morning", null);
					}
				})
				.tick(s -> {
					if (s.age() == 30 && !s.has("m2.called")) {
						s.set("m2.called");
						s.radio("dax", "m2.dax.call");
					}
				})
				.talk("marl", "m2.marl")
				.talk("pip", "m2.pip")
				.talk("kestrel", "m2.kestrel")
				.talk("mira", "m2.mira")
				.talk("rorrak", "m2.rorrak")
				.talk("dax", "m2.dax")
				.until("m2.dax");

		quest.stage("juna")
				.at("falcon.outside")
				.goal("@juna")
				.held()
				.hour(WORK, true)
				.tide(0.0F)
				.music("music.voyage_keelhaven")
				.enter(s -> {
					about(s);
					workshop(s);
					s.cast("juna", Where.map(312.5, 86.0, 255.4, -90.0F)).act("weld").hold("tool");
				})
				.tick(s -> {
					Actor juna = s.actor("juna");

					if (juna != null && juna.distance(s.pos()) < 7.5 && !s.has("tmp.hey")) {
						s.set("tmp.hey");
						s.effect("sparks", juna.pos().add(0.75, 1.0, 0.0), 0.8);
						s.bark("juna", "m2.juna.hey");
						juna.act("");
					}
				})
				.talk("juna", "m2.juna")
				.talk("dax", "m2.dax.again")
				.talk("rorrak", "m2.rorrak")
				.talk("kestrel", "m2.kestrel")
				.talk("mira", "m2.mira")
				.until("met.juna");

		quest.stage("wires")
				.at("town.workshop.door")
				.goal(s -> Where.of("town.workshop.speeder").at())
				.held()
				.hour(WORK, true)
				.tide(0.0F)
				.music("music.voyage_keelhaven")
				.enter(s -> {
					about(s);
					workshop(s);
					s.cast("juna", Where.map(311.3, 86.0, 254.6, 166.0F)).act("hips");
					s.spot("m2.engine", Where.of("town.workshop.speeder").at().add(-0.7, 0.8, 0.0)).text("m2.engine").radius(1.0F).hold(8)
							.then(x -> Games.open(x, "router", "m2.power", 1, done -> done.film("m2.start", VoyageSession::next)));
				})
				.talk("juna", "m2.juna.wires");

		quest.stage("slip")
				.at(s -> HEAD)
				.goal(START)
				.held()
				.hour(RIDE, true)
				.tide(0.0F)
				.music("music.voyage_basin")
				.enter(s -> {
					about(s);
					starter(s);
					Vehicles.speeder(s, HEAD.plus(0.0, 0.5, 0.0), true);
					s.after(26, () -> s.bark("juna", "m2.slip.1"));
					s.after(130, () -> s.radio("juna", "m2.slip.2"));
					s.after(240, () -> s.radio("juna", "m2.slip.3"));
				})
				.tick(s -> {
					if (!Vehicles.riding(s) && s.age() > 40) {
						Vehicles.speeder(s, true);
					}

					// (Down there it gets dark for a moment, then they stand on the line.)
					if (s.near(Where.of(START).at(), 11.0) && !s.has("tmp.m2.there")) {
						s.set("tmp.m2.there");
						s.fade(10, 10, 16, "");
						s.after(11, s::next);
					}
				});

		quest.stage("test")
				.at(START)
				.held()
				.hour(RIDE, true)
				.tide(0.0F)
				.music("music.voyage_race")
				.enter(s -> {
					about(s);
					starter(s);
					Vehicles.race(s, course(), List.of(), new Calls(), result -> ridden(s, result));
				});

		quest.stage("kept")
				.at(s -> Where.of(START).facing(90.0F))
				.silent()
				.held()
				.hour(RIDE, true)
				.tide(0.0F)
				.music("music.voyage_basin")
				.enter(s -> {
					about(s);
					starter(s);
					s.set("has.speeder");
					s.after(8, () -> s.talk("m2.juna.after", s::next));
				});
	}

	// --- In the room and the workshop -------------------------------------------------------------------------------

	private static void corners(VoyageSession s) {
		s.cast("m2.paw", "prop:found_paw", Where.map(291.0, 86.0, 270.6, 150.0F));
		s.spot("m2.salt", Where.map(291.0, 86.15, 270.6, 0.0F).at()).text("m2.salt").hold(12).then(x -> {
			x.unspot("m2.salt");
			x.sound("voyage.salt_crunch", x.pos(), 0.7F, 1.0F);
			Finds.say(x, "m2.thought.salt");
		});
		s.spot("m2.water", Where.of("town.well").at().add(0.0, 1.05, -1.8)).text("m2.water").hold(12).then(x -> {
			x.unspot("m2.water");
			x.sound("voyage.water_drip", x.pos(), 1.0F, 1.0F);
			Finds.say(x, "m2.thought.water");
		});
	}

	private static void workshop(VoyageSession s) {
		Actor old = s.cast(OLD, "speeder:3", Where.of("town.workshop.speeder"));
		old.attentive = false;
		old.solid = true;
	}

	/** Juna beside it, with her clock. */
	private static void starter(VoyageSession s) {
		s.dismiss(OLD);
		s.cast("juna", Where.map(319.6, 81.5, 281.9, 155.0F)).act("count").hold("datapad");
	}

	// --- The ride ------------------------------------------------------------------------------------------------------------

	private static Course course() {
		return Course.of("a").laps(LAPS).named("m2.test");
	}

	/** What Juna calls after one, gate by gate. */
	private static final class Calls implements Race.Show {
		/** When the round for the clock began. */
		private int from;

		@Override
		public Race.Show again() {
			return new Calls();
		}

		@Override
		public void early(VoyageSession s, Race race) {
			s.radio("juna", "m2.test.early");
		}

		@Override
		public void missed(VoyageSession s, Race race) {
			if (!s.has("tmp.m2.missed")) {
				s.set("tmp.m2.missed");
				s.radio("juna", "m2.test.missed");
			}
		}

		@Override
		public void gate(VoyageSession s, Race race, int gate) {
			int each = (race.course().gates.size() - 1) / LAPS;

			if (gate == each) {
				this.from = race.ticks();
				s.radio("juna", "m2.test.lap");
				return;
			}

			switch (gate) {
				case 1 -> s.radio("juna", "m2.test.1");
				case 2 -> s.hint("m2.hint.boost");
				case 3 -> s.radio("juna", "m2.test.2");
				case 6 -> s.radio("juna", "m2.test.4");
				case 15 -> {
					s.radio("juna", "m2.test.3");
					s.hint("m2.hint.hop");
				}
				default -> {
					int left = race.course().gates.size() - 1 - gate;

					if (gate == each + 4) {
						herd(s);
					} else if (gate == each + 5) {
						s.radio("juna", "m2.test.5");
					} else if (gate == each + 8) {
						s.radio("juna", "m2.test.6");
					} else if (left == 1) {
						s.radio("juna", "m2.test.7");
					}
				}
			}
		}

		@Override
		public void end(VoyageSession s, Race race, Race.Result result) {
			s.count("tmp.m2.lap", result.gaveUp() ? 0 : result.ticks() - this.from);
		}
	}

	/** Five great animals come up from the low ground on the right and run along for a while, until the course bends away from them. */
	private static void herd(VoyageSession s) {
		double[][] way = {{484, 331}, {505, 317}, {523, 302}, {537, 284}, {543, 262}, {549, 242}, {558, 222}, {563, 200}, {560, 180}};

		for (int i = 0; i < 5; i++) {
			double side = (i % 2) * 3.4 + (i == 4 ? 1.6 : 0.0);
			Track track = null;

			for (int k = 0; k + 1 < way.length; k++) {
				// (Every few steps the ground is asked again: they run on it, not through it.)
				for (int part = 0; part < 4; part++) {
					double x = Mth.lerp(part / 4.0, way[k][0], way[k + 1][0]) + side;
					double z = Mth.lerp(part / 4.0, way[k][1], way[k + 1][1]) + side * 0.4;
					double y = Ground.at(x, z);
					double far = Math.hypot(way[k + 1][0] - way[k][0], way[k + 1][1] - way[k][1]) / 4.0;
					track = track == null ? Track.from(x, y, z) : track.to(Math.max(2, (int) Math.round(far / 1.12)), x, y, z);
				}
			}

			String key = "m2.herd." + i;
			int n = i;
			Track run = track;
			// (One after the other, a length apart.)
			s.after(1 + i * 4, () -> {
				Actor one = s.cast(key, "strider:" + (n * 7 + 3), new Where(Where.PLANET, run.at(0.0F), -120.0F));
				one.attentive = false;
				one.scale = n == 2 ? 0.62F : 0.95F + 0.05F * n;
				one.ride(run, () -> s.dismiss(key));
			});
		}

		s.sound("voyage.strider_call", new Vec3(492.0, 58.0, 328.0), 2.0F, 1.0F);
	}

	private static void ridden(VoyageSession s, Race.Result result) {
		int lap = s.count("tmp.m2.lap");
		s.set("m2.fast", lap > 0 && lap < BEST);
		Vehicles.lock(s, false);
		s.next();
	}

	// --- Films -------------------------------------------------------------------------------------------------------------

	public static List<Film> films() {
		Film morning = Film.of("m2.morning")
				.stand("town.cantina.room")
				.end("town.cantina.room")
				.music("music.voyage_dawn")
				// The fog runs out of the basin.
				.shot(150, Point.at(352.0, 93.0, 276.0), Point.at(420.0, 66.0, 232.0), Point.at(358.0, 90.0, 270.0), Point.at(424.0, 68.0, 228.0))
				.free().fadeIn(30).without()
				.at(0, s -> {
					s.tideHold(0.62F);
					s.tideNow();
				})
				.at(2, s -> s.tideHold(0.0F))
				.show(20, s -> s.sound("voyage.gull", new Vec3(356.0, 96.0, 262.0), 1.6F, 1.0F))
				.title(34, 90, "m2.title", "")
				// It leaves salt, on everything, and somebody with a broom.
				.shot(120, Point.at(316.8, 87.1, 262.6), Point.at(304.0, 87.2, 265.4), Point.at(314.2, 87.2, 262.8), Point.at(303.4, 87.2, 265.2))
				.without()
				.at(0, s -> {
					s.cast("m2.sweeper", "woman:6", Where.map(305.6, 86.0, 265.8, -110.0F)).act("sweep").hold("broom");
					s.cast("m2.early", "docker:9", Where.map(297.6, 86.0, 263.0, 100.0F)).act("carry").hold("crate");
					s.walk("m2.early", "town.market.mid", 1.3);
				})
				.show(4, s -> s.sound("voyage.salt_crunch", new Vec3(305.6, 86.4, 265.8), 0.7F, 0.9F))
				.show(50, s -> s.sound("voyage.salt_crunch", new Vec3(305.6, 86.4, 265.8), 0.7F, 1.0F))
				// Shutters, roofs, the tower, birds.
				.shot(110, Point.at(294.0, 104.0, 281.6), Point.at(267.0, 105.0, 251.0), Point.at(296.2, 104.8, 277.6), Point.at(266.0, 107.0, 250.0))
				.free().without()
				.at(0, s -> {
					s.dismiss("m2.sweeper");
					s.dismiss("m2.early");
					Actor gulls = s.cast("m2.gulls", "gulls:8", Where.map(276.0, 104.0, 262.0, 0.0F));
					gulls.ride(Track.from(290.0, 98.0, 270.0).to(70, 270.0, 108.0, 256.0).to(70, 250.0, 116.0, 262.0), () -> s.dismiss("m2.gulls"));
				})
				// The room.
				.shot(110, Point.at(296.6, 92.4, 287.4), Point.at(293.6, 91.1, 290.0), Point.at(296.8, 92.3, 288.0), Point.at(294.6, 91.6, 290.0))
				.fadeOut(8);

		Film start = Film.of("m2.start")
				.stand(s -> Where.map(309.6, 86.0, 252.0, -90.0F))
				.end(s -> HEAD)
				.music("none")
				.shot(70, Point.at(313.6, 87.4, 250.2), Point.at(312.3, 86.7, 252.6), Point.at(313.3, 87.2, 250.5), Point.at(312.3, 86.8, 252.6))
				.fov(0.9).fadeIn(4).without()
				.at(0, s -> s.cast("juna", Where.map(313.3, 86.0, 252.8, 90.0F)).act("tinker").hold("tool"))
				.say(6, "juna", "m2.start.1")
				.show(18, s -> s.sound("voyage.steam", new Vec3(312.1, 86.8, 252.6), 0.6F, 1.4F))
				.show(20, s -> s.effect("sparks", new Vec3(312.1, 87.0, 252.0), 0.7))
				.show(44, s -> s.effect("sparks", new Vec3(311.9, 87.0, 253.2), 0.9))
				// It coughs. It breathes.
				.shot(80, Point.at(313.5, 87.1, 246.6), Point.at(312.3, 86.8, 252.6), Point.at(313.3, 87.0, 247.2), Point.at(312.3, 86.9, 252.6))
				.fov(0.8).without()
				.show(4, s -> s.sound("voyage.speeder_mount", new Vec3(312.1, 86.8, 252.6), 1.0F, 0.8F))
				.show(20, s -> s.sound("voyage.speeder_idle", new Vec3(312.1, 86.8, 252.6), 1.0F, 0.9F))
				.at(20, s -> {
					Actor old = s.actor(OLD);

					if (old != null) {
						old.ride(Track.from(old.x, old.y, old.z).to(24, old.x, old.y + 0.42, old.z).to(16, old.x, old.y + 0.3, old.z).to(20, old.x, old.y + 0.36, old.z).level(), null);
					}
				})
				.show(22, s -> s.effect("dust", new Vec3(312.1, 86.1, 252.6), 1.2))
				// She has forgotten that anybody is there.
				.shot(90, Point.at(312.8, 87.75, 250.8), Point.at(313.25, 87.5, 252.8), Point.at(312.7, 87.7, 250.95), Point.at(313.25, 87.5, 252.8))
				.fov(0.72).without()
				.at(0, s -> s.actor("juna").act("warm").hold(""))
				.show(0, s -> s.sound("voyage.speeder_idle", new Vec3(312.1, 86.8, 252.6), 0.9F, 1.0F))
				.say(26, "juna", "m2.start.2")
				.fadeOut(12);
		return List.of(morning, start);
	}
}
