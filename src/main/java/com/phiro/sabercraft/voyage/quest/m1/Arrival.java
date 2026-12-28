package com.phiro.sabercraft.voyage.quest.m1;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Flight;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the first mission, first part: aboard, over the planet, at the guns, down to the harbour. */
public final class Arrival {
	/** The ship as it is seen from outside in the films in space. */
	private static final String SHIP = "m1.ship";
	/** The turret's groups. */
	private static final List<String> WAVES = List.of("tie:3 left", "tie:2 right wait:6 / tie:2 above", "tie:3 front wait:7 ram:1", "tie:2 behind wait:5 ram:2");

	/** Where it lands, and from which to which tick of that film it sinks onto the pad. */
	private static final Vec3 PAD = new Vec3(324.5, 80.0, 224.5);
	private static final int DOWN_FROM = 160;
	private static final int DOWN_TO = 346;
	/** Feet above this are in the upper dome, below the other in the lower one (aboard). */
	private static final double UP = 11.7;
	private static final double DOWN = 4.5;

	private Arrival() {
	}

	// --- Aboard ------------------------------------------------------------------------------------------------

	/** Everyone aboard, where they are while the ship flies. */
	public static void crew(VoyageSession s) {
		s.cast("kestrel", "falcon:station.seat").pose(Actor.Pose.SIT).act("tinker");
		s.cast("mira", "falcon:hold.table").act("read").hold("datapad");
		s.cast("dax", "falcon:pilot").pose(Actor.Pose.SIT).act("steer");
		s.cast("rorrak", "falcon:engine.drive").act("repair").hold("wrench");
		s.cast("r2v7", "falcon:hold.east");

		if (s.has("ch1.opt.prisoner")) {
			s.cast("tamsin", "falcon:couch.1").pose(Actor.Pose.SIT).act("drink").hold("mug");
		}
	}

	/** Small things one may find aboard. */
	private static void corners(VoyageSession s) {
		if (s.has("ch1.opt.prisoner")) {
			if (s.has("m1.tamsin") && !s.has("m1.coffee")) {
				s.spot("m1.coffee", "falcon:medbay").text("m1.coffee").hold(16).then(x -> {
					x.set("m1.coffee");
					x.unspot("m1.coffee");
					x.sound("voyage.ui_item");
					Finds.say(x, "m1.thought.coffee");
					x.after(110, () -> x.radio("tamsin", "m1.coffee.told"));
				});
			}
		} else if (!s.has("m1.seat")) {
			s.spot("m1.seat", "falcon:couch.1").text("m1.seat").hold(10).then(x -> {
				x.set("m1.seat");
				x.unspot("m1.seat");
				Finds.say(x, "m1.thought.seat");
			});
		}

		if (!s.has("m1.scratch")) {
			s.spot("m1.scratch", Where.of("falcon:bunk").step(0.0, 1.5, -1.2).at()).text("m1.scratch").hold(10).then(x -> {
				x.set("m1.scratch");
				x.unspot("m1.scratch");
				Finds.say(x, "m1.thought.scratch");
			});
		}
	}

	public static void stages(Quest quest) {
		quest.stage("wake")
				.at("falcon:bunk")
				.silent()
				.held()
				.hour(17.0, true)
				.enter(s -> {
					crew(s);
					s.film("m1.dream", after -> after.next());
				});

		quest.stage("crew")
				.at("falcon:bunk")
				.held()
				.hour(17.0, true)
				.music("music.voyage_aboard")
				.enter(s -> {
					crew(s);
					corners(s);
				})
				.tick(s -> {
					if (s.every("tmp.corners", 20)) {
						corners(s);
					}
				})
				.talk("kestrel", "m1.kestrel")
				.talk("mira", "m1.mira")
				.talk("dax", "m1.dax")
				.talk("tamsin", "m1.tamsin")
				.talk("rorrak", "m1.rorrak")
				.talk("r2v7", "m1.r2v7")
				.part("kestrel", "m1.kestrel")
				.part("mira", "m1.mira")
				.part("dax", "m1.dax")
				.until(s -> s.has("m1.kestrel") && s.has("m1.mira") && s.has("m1.dax"));

		quest.stage("front")
				.at("falcon:hold")
				.goal("falcon:cockpit")
				.held()
				.hour(17.0, true)
				.music("music.voyage_aboard")
				.enter(s -> {
					crew(s);
					corners(s);
					s.after(30, () -> s.radio("dax", s.near("falcon:cockpit", 9.0) ? "m1.front.near" : "m1.front.1"));
				})
				.talk("kestrel", "m1.kestrel")
				.talk("mira", "m1.mira")
				.talk("tamsin", "m1.tamsin")
				.talk("rorrak", "m1.rorrak")
				.talk("r2v7", "m1.r2v7")
				.talk("dax", "m1.front.dax")
				.tick(s -> {
					if (s.near("falcon:cockpit", 2.6) && !s.talking() && !s.has("tmp.arrive")) {
						s.set("tmp.arrive");
						s.film("m1.arrive", after -> after.talk("m1.hail", after::next, "dax"));
					}
				});

		quest.stage("guns")
				.at("falcon:cockpit.door")
				.goal("falcon:ladder.foot")
				.goal(s -> s.pos().y < UP ? Where.of("falcon:ladder.foot").at().add(0.0, 1.6, 1.4) : Where.of("falcon:gunner.seat").at().add(0.0, 1.0, 0.0))
				.held()
				.hour(17.0, true)
				.music("music.voyage_space")
				.enter(Arrival::alarm)
				.tick(s -> {
					shaken(s);
					climbed(s);
				});

		quest.stage("turret")
				.at("falcon:gunner.top")
				.held()
				.hour(17.0, true)
				.music("music.voyage_space")
				.enter(Arrival::turret);

		quest.stage("dive")
				.at("falcon.outside")
				.silent()
				.held()
				.empty()
				.hour(Harbour.DUSK, true)
				.tide(Harbour.LOW)
				.music("none")
				.enter(s -> {
					s.set("falcon.landed");
					s.film("m1.hit", a -> a.film("m1.dive", b -> b.film("m1.dock", c -> c.next())));
				});
	}

	// --- To the guns --------------------------------------------------------------------------------------------

	private static void alarm(VoyageSession s) {
		s.unset("tmp.manned");
		s.cast("dax", "falcon:pilot").pose(Actor.Pose.SIT).act("steer");
		s.cast("kestrel", "falcon:station.seat").pose(Actor.Pose.SIT).act("type");
		s.cast("rorrak", "falcon:engine.drive").act("repair").hold("wrench");
		s.cast("r2v7", "falcon:hold.north");
		Actor mira = s.cast("mira", "falcon:tube");
		s.walk(mira, Where.of("falcon:copilot"), 4.4, () -> mira.pose(Actor.Pose.SIT).act("type"));

		if (s.has("ch1.opt.prisoner")) {
			s.cast("tamsin", "falcon:hold.south").act("beckon");
		}

		s.after(6, () -> hit(s, 1.0));
		s.after(20, () -> s.bark("dax", "m1.guns.1"));
		s.after(110, () -> s.radio("kestrel", "m1.guns.2"));
		// (Up the rungs on foot, by a hand on them, or by the seat above: each way leads to the guns.)
		s.spot("m1.ladder", Where.of("falcon:ladder.foot").at().add(0.0, 1.5, 1.6)).text("m1.guns").radius(0.9F).hold(8).then(Arrival::man);
		s.spot("m1.gunseat", Where.of("falcon:gunner.seat").at().add(0.0, 0.7, 0.0)).text("m1.gunseat").radius(0.9F).then(Arrival::man);

		if (!s.has("m1.pipe")) {
			s.spot("m1.pipe", Where.of("falcon:hold.west").at().add(0.0, 1.5, 0.0)).text("m1.pipe").hold(34).then(x -> {
				x.set("m1.pipe");
				x.unspot("m1.pipe");
				x.sound("voyage.steam", x.pos(), 0.7F, 0.6F);
				x.radio("rorrak", "m1.guns.pipe");
				x.after(50, () -> x.radio("dax", "m1.guns.pipe.dax"));
			});
		}
	}

	/** The ship takes a hit: everything shakes, something bursts near the player. */
	private static void hit(VoyageSession s, double strength) {
		s.shake(0.9 * strength, 12);
		s.sound("voyage.shield_hit", s.pos().add(0.0, 3.0, 0.0), 1.2F, 0.7F + s.random.nextFloat() * 0.2F);
		Vec3 at = s.pos().add(s.random.nextDouble() * 5.0 - 2.5, 2.1, s.random.nextDouble() * 5.0 - 2.5);
		s.after(3, () -> {
			s.effect("sparks", at, 0.7);
			s.sound("voyage.steam", at, 0.35F, 1.3F);
		});

		for (String key : List.of("mira", "tamsin", "kestrel", "rorrak")) {
			Actor actor = s.actor(key);

			if (actor != null && actor.pose == Actor.Pose.STAND) {
				actor.react(2, actor.yaw + 90.0F, s.time());
			}
		}
	}

	/** Whoever has come up the ladder is at the guns: the fight begins by itself. Who goes down is called back. */
	private static void climbed(VoyageSession s) {
		if (!s.on(Where.FALCON)) {
			return;
		}

		if (s.pos().y > UP) {
			if (s.every("tmp.up", 14)) {
				s.after(12, () -> {
					if (s.pos().y > UP) {
						man(s);
					}
				});
			}
		} else if (s.pos().y < DOWN && s.every("tmp.down", 260)) {
			s.radio("dax", "m1.guns.down");
		}
	}

	/** At the guns, whichever way one came; only the first of them counts. */
	private static void man(VoyageSession s) {
		if (!s.has("tmp.manned")) {
			s.set("tmp.manned");
			s.next();
		}
	}

	private static void shaken(VoyageSession s) {
		if (s.every("tmp.hit", 84)) {
			hit(s, 0.5 + s.random.nextDouble() * 0.5);
		}

		if (!s.has("m1.pipe") && s.every("tmp.pipe", 5)) {
			s.effect("steam", Where.of("falcon:hold.west").at().add(0.0, 1.7, 0.0), 0.9);
		}

		if (s.age() == 700 || s.age() == 1500) {
			s.radio("dax", s.age() == 700 ? "m1.guns.hurry" : "m1.guns.hurry2");
		}
	}

	private static void turret(VoyageSession s) {
		s.cast("dax", "falcon:pilot").pose(Actor.Pose.SIT).act("steer");
		s.cast("mira", "falcon:copilot").pose(Actor.Pose.SIT).act("type");
		s.cast("kestrel", "falcon:station.seat").pose(Actor.Pose.SIT).act("type");
		s.cast("rorrak", "falcon:engine.drive").act("repair").hold("wrench");
		s.cast("r2v7", "falcon:hold.north");
		Flight.Fight fight = Flight.turret(s, WAVES, s::next).back(Where.of("falcon:gunner.top"));
		fight.on("wave.1", () -> s.radio("dax", "m1.turret.wave1"));
		fight.on("kill.first", () -> s.radio("mira", "m1.turret.first"));
		fight.on("wave.2", () -> s.radio("mira", "m1.turret.wave2"));
		fight.on("wave.3", () -> s.radio("kestrel", "m1.turret.wave3"));
		fight.on("wave.4", () -> s.radio("dax", "m1.turret.wave4"));
		fight.on("ram", () -> {
			if (!s.has("m1.ram")) {
				s.set("m1.ram");
				s.radio("dax", "m1.turret.ram");
			} else if (s.every("tmp.ram", 240)) {
				s.radio("kestrel", "m1.turret.ram2");
			}
		});
		fight.on("rammed", () -> s.radio("rorrak", "m1.turret.rammed"));
		fight.on("hull.low", () -> s.radio("kestrel", "m1.turret.low"));
		fight.on("again", () -> s.radio("mira", fight.tries() > 1 ? "m1.turret.again2" : "m1.turret.again"));
	}

	// --- Films ---------------------------------------------------------------------------------------------------

	/** The ship in a film in space. */
	private static Actor ship(VoyageSession s, Track track) {
		Vec3 at = track.at(0.0F);
		Actor ship = s.cast(SHIP, "falcon", Where.space(at.x, at.y, at.z, 0.0F));
		ship.attentive = false;
		ship.state = 2;
		ship.progress = 0.7F;
		ship.ride(track, null);
		return ship;
	}

	private static void fighter(VoyageSession s, String key, Track track, Runnable then) {
		Vec3 at = track.at(0.0F);
		Actor tie = s.cast(key, "tie", Where.space(at.x, at.y, at.z, 0.0F));
		tie.attentive = false;
		tie.ride(track, then);
	}

	/** Smoke and sparks behind the ship while it falls. */
	private static void trail(VoyageSession s, String key, double size) {
		Actor ship = s.actor(key);

		if (ship != null) {
			double yaw = Math.toRadians(ship.yaw);
			Vec3 back = ship.pos().add(Math.sin(yaw) * 7.0 + Math.cos(yaw) * 5.0, 1.6, -Math.cos(yaw) * 7.0 + Math.sin(yaw) * 5.0);
			s.effect("steam", back, size);

			if (s.random.nextInt(3) == 0) {
				s.effect("embers", back, size * 0.6);
			}
		}
	}

	private static Film trailing(Film film, String key, int from, int to, int step, double size) {
		for (int t = from; t < to; t += step) {
			film.show(t, s -> trail(s, key, size));
		}

		return film;
	}

	public static List<Film> films() {
		Film arrive = Film.of("m1.arrive")
				.stand(s -> Where.space(0.0, 120.0, 0.0, 0.0F))
				.end("falcon:cockpit")
				.music("none")
				// Out of the jump, over the edge of the planet.
				.shot(140, Point.at(13.0, 127.0, -34.0), Point.at(-26.0, 96.0, 300.0), Point.at(10.0, 125.0, -30.0), Point.at(-26.0, 98.0, 300.0))
				.free().without().fadeIn(18).white()
				// (One flight through all shots: out of the jump, slower and slower, and on over the planet.)
				.at(0, s -> ship(s, Track.flight(5.0, 121.0, -262.0).to(8, 4.6, 120.2, -74.0).to(8, 4.0, 119.6, -2.0).to(8, 3.2, 119.1, 30.0).to(16, 1.8, 118.4, 56.0).to(100, -8.0, 116.0, 128.0).to(210, -26.0, 110.5, 250.0).to(210, -48.0, 104.0, 372.0)))
				.show(10, s -> s.sound("voyage.engine_pass", null, 1.0F, 0.8F))
				.title(40, 86, "m1.arrive.title", "m1.arrive.under")
				.shot(118, Point.by(SHIP, 13.0, 5.5, -25.0), Point.by(SHIP, -9.0, -9.0, 50.0), Point.by(SHIP, 10.0, 4.5, -22.0), Point.by(SHIP, -12.0, -12.0, 50.0))
				.free().without()
				.say(10, "dax", "m1.arrive.1")
				.say(72, "kestrel", "m1.arrive.2")
				// The cockpit from outside, the light of the planet on it.
				.shot(110, Point.by(SHIP, -15.0, 3.6, 15.0), Point.by(SHIP, -5.4, 1.2, 4.0), Point.by(SHIP, -12.5, 2.6, 13.5), Point.by(SHIP, -5.4, 1.2, 4.6))
				.free().without()
				.say(20, "dax", "m1.arrive.3")
				// Somebody has seen them.
				.shot(138, Point.by("m1.tie1", 3.2, 2.2, -11.0), Point.by("m1.tie1", -1.0, -1.0, 40.0), Point.by("m1.tie1", 5.0, 3.0, -13.0), Point.near(SHIP, 0.0, 0.0, 0.0))
				.free().without()
				.at(0, s -> {
					for (int i = 0; i < 3; i++) {
						double x = -34.0 + (i - 1) * 9.0;
						double y = 118.0 + (i == 1 ? 0.0 : 2.4);
						double z = 560.0 + (i == 1 ? 0.0 : 9.0);
						fighter(s, "m1.tie" + i, Track.flight(x, y, z).to(138, x - 2.0, y - 5.0, z - 189.0), null);
					}
				})
				.show(4, s -> s.sound("voyage.tie_pass"))
				.radio(14, "control", "m1.arrive.4")
				.fadeOut(10)
				.at(136, s -> {
					for (int i = 0; i < 3; i++) {
						s.dismiss("m1.tie" + i);
					}

					s.dismiss(SHIP);
				});

		Film hit = Film.of("m1.hit")
				.stand(s -> Where.space(0.0, 120.0, 0.0, 0.0F))
				.end("falcon.outside")
				.music("none")
				.shot(78, Point.at(13.0, 121.0, 46.0), Point.near(SHIP, 0.0, 1.0, 0.0), Point.at(12.0, 120.5, 44.0), Point.near(SHIP, 0.0, 1.0, 0.0))
				.free().without().fadeIn(6)
				.at(0, s -> {
					// (The same flight in the next shot: struck, it falls off to one side and gathers speed.)
					ship(s, Track.flight(0.0, 121.0, -34.0).to(52, 0.4, 120.2, 0.0).to(30, -1.2, 118.6, 20.0).to(36, -8.0, 108.0, 52.0).to(40, -20.0, 86.0, 98.0).to(40, -36.0, 58.0, 156.0));
					fighter(s, "m1.tie0", Track.flight(34.0, 146.0, -190.0).to(52, 4.0, 123.0, -5.0), null);
				})
				.radio(0, "dax", "m1.hit.1")
				.at(52, s -> {
					s.effect("blast", new Vec3(4.5, 122.0, -3.0), 3.0);
					s.effect("sparks", new Vec3(3.0, 121.0, 0.0), 2.5);
					s.effect("debris", new Vec3(4.0, 122.0, -2.0), 2.0);
					s.dismiss("m1.tie0");
				})
				.show(52, s -> {
					s.sound("voyage.speeder_crash");
					s.shake(1.4, 18);
				})
				// Down, whether one wants to or not.
				.shot(110, Point.by(SHIP, -12.0, 9.0, -24.0), Point.by(SHIP, 2.0, -6.0, 20.0), Point.by(SHIP, -8.0, 11.0, -20.0), Point.by(SHIP, 2.0, -22.0, 40.0))
				.free().without().shake(0.35).fadeOut(12).white()
				.radio(10, "dax", "m1.hit.2")
				.at(108, s -> s.dismiss(SHIP));
		trailing(hit, SHIP, -24, 106, 3, 1.6);

		Film dive = Film.of("m1.dive")
				.stand(s -> Where.map(342.4, 86.0, 268.4, -90.0F))
				.end("falcon.outside")
				.music("music.voyage_basin_night")
				// Out of the clouds, straight down past the blind tower.
				.shot(96, Point.at(424.0, 70.0, 250.0), Point.near("falcon", 0.0, 0.0, 0.0), Point.at(421.0, 71.0, 246.0), Point.near("falcon", 0.0, -2.0, 0.0))
				.free().without().fadeIn(12).white()
				// (One flight through all shots: down past the tower, low along the walls, up over the edge behind the town.)
				.at(0, s -> Skippers.fly(s, Track.flight(640.0, 250.0, 60.0).to(58, 540.0, 172.0, 128.0).to(60, 440.0, 108.0, 202.0).to(24, 410.0, 98.0, 250.0).to(28, 390.0, 94.0, 304.0).to(30, 370.0, 95.0, 350.0)
						.to(30, 344.0, 104.0, 391.0).to(33, 304.0, 119.0, 418.0).to(33, 262.0, 130.0, 406.0).to(34, 235.0, 134.0, 364.0).to(38, 224.0, 134.0, 310.0).to(36, 222.0, 133.0, 262.0)))
				.show(4, s -> s.sound("voyage.engine_pass", null, 1.0F, 0.7F))
				.shot(104, Point.by("falcon", 5.0, 6.0, -26.0), Point.by("falcon", 0.0, -5.0, 30.0), Point.by("falcon", -5.0, 5.0, -24.0), Point.by("falcon", 0.0, -2.0, 30.0))
				.free().without().shake(0.2)
				.radio(10, "dax", "m1.dive.1")
				.show(84, s -> s.sound("voyage.bell_low", null, 0.7F, 1.0F))
				// Low over the fog, under the walls.
				.shot(136, Point.at(326.0, 78.0, 404.0), Point.near("falcon", 0.0, 0.0, 0.0), Point.at(320.0, 80.0, 406.0), Point.near("falcon", 0.0, 2.0, 0.0))
				.free().without()
				.show(22, s -> s.sound("voyage.bell_low", null, 1.0F, 1.0F))
				.show(40, s -> s.sound("voyage.engine_pass", null, 1.0F, 0.85F))
				.radio(34, "kestrel", "m1.dive.2")
				.fadeOut(10);
		trailing(dive, "falcon", -200, 126, 4, 2.2);

		Film dock = Film.of("m1.dock")
				.stand("falcon.outside")
				.music("music.voyage_keelhaven")
				.shot(118, Point.at(374.0, 96.0, 246.0), Point.at(318.0, 94.0, 236.0), Point.at(362.0, 95.0, 238.0), Point.at(312.0, 99.0, 230.0))
				.free().without().fadeIn(12)
				.title(16, 84, "m1.dock.title", "m1.dock.under")
				// (Round over the roofs, over the gate, slower and slower, and down between the walls: its nose to the open side.)
				.at(0, s -> Skippers.fly(s, Track.flight(224.0, 134.0, 312.0).to(34, 222.0, 132.0, 268.0).to(25, 230.0, 129.0, 240.0).to(22, 250.0, 126.0, 227.0).to(26, 276.0, 122.5, 224.5).to(30, 300.0, 119.5, 224.5).to(62, PAD.x, 116.0, PAD.z).arrives(-90.0).stops()
						.lift(DOWN_FROM, DOWN_TO, PAD.y - 116.0)))
				.shot(96, Point.at(300.0, 97.0, 236.0), Point.near("falcon", 0.0, -2.0, 0.0), Point.at(304.0, 94.0, 235.0), Point.near("falcon", 0.0, 0.0, 0.0))
				.free().without()
				.at(20, s -> legs(s, true))
				// Down between the walls.
				.shot(110, Point.at(311.4, 81.2, 214.6), Point.near("falcon", 0.0, 0.0, 0.0), Point.at(309.6, 81.2, 217.6), Point.near("falcon", 0.0, 1.0, 0.0))
				.free().without()
				.show(20, s -> s.sound("voyage.falcon_land", PAD.add(0.0, 3.0, 0.0), 4.0F, 1.0F))
				.shot(76, Point.at(309.6, 80.9, 237.4), Point.at(322.0, 84.0, 226.0), Point.at(309.0, 81.1, 236.6), Point.at(322.0, 82.4, 226.0))
				.free().without()
				.at(DOWN_TO - 324, s -> {
					Actor ship = s.actor("falcon");

					if (ship != null) {
						ship.endRide();
						ship.state = 0;
						ship.progress = 0.0F;
					}
				})
				.show(DOWN_TO - 323, s -> {
					s.effect("steam", PAD.add(5.0, 0.6, -3.0), 1.4);
					s.effect("steam", PAD.add(-5.0, 0.6, 2.0), 1.4);
					s.shake(0.18, 12);
				})
				// First steps.
				.shot(96, Point.at(307.4, 81.9, 232.0), Point.at(316.0, 81.6, 229.4), Point.at(308.2, 81.8, 231.4), Point.at(315.0, 81.4, 229.6))
				.at(0, Harbour::landed)
				.show(10, s -> s.sound("voyage.steam", null, 0.5F, 0.8F))
				.fadeOut(8);
		trailing(dock, "falcon", -400, -240, 4, 2.0);

		// What its jets blow up from the ground.
		for (int t = DOWN_TO - 74; t < DOWN_TO; t += 5) {
			double near = 1.0 - (DOWN_TO - t) / 74.0;
			dock.show(t - 400, s -> {
				double a = s.random.nextDouble() * Math.PI * 2.0;
				s.effect("dust", PAD.add(Math.cos(a) * 9.0, 0.2, Math.sin(a) * 9.0), 0.8 + 2.4 * near);
			});
		}

		return List.of(arrive, hit, dive, dock);
	}

	/** Its legs, out or in. */
	private static void legs(VoyageSession s, boolean out) {
		Actor ship = s.actor("falcon");

		if (ship != null) {
			ship.state = ship.state & ~4 | (out ? 4 : 0);
			ship.progress = out ? 0.55F : 1.0F;
		}
	}

	/** The docked ship's own actor, flown by hand in the films. */
	private static final class Skippers {
		static void fly(VoyageSession s, Track track) {
			Vec3 at = track.at(0.0F);
			Actor ship = s.cast("falcon", "falcon", Where.map(at.x, at.y, at.z, 90.0F));
			ship.attentive = false;
			ship.state = 2;
			ship.progress = 1.0F;
			ship.ride(track, null);
		}
	}
}
