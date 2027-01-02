package com.phiro.sabercraft.voyage.quest.m1;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.area.town.QuaySlip;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Ground;
import com.phiro.sabercraft.voyage.Lamps;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.Wildlife;
import com.phiro.sabercraft.voyage.fight.Battle;
import com.phiro.sabercraft.voyage.folk.Sight;
import com.phiro.sabercraft.voyage.vehicle.Craft;

/** Phase 34: the first mission, third part: down the old slip into the fog with a lamp, and back up. */
public final class FogWalk {
	private static final double NIGHT = 20.1;
	private static final float HIGH = 0.98F;
	/** Where the boy sits: the deck of the wreck under the mole. */
	private static final String WRECK = "town.basin.ship";
	/** The goods lift: the middle of its floor, below and above. */
	private static final Vec3 LIFT = new Vec3(335.0, 86.0, 288.0);
	/** Its lower stop: the platform's floor lies on the slab at the shaft's foot (67), its beams under it, so its boards are a little higher. */
	private static final double DEEP = 67.36;
	private static final int DOWN = 170;
	private static final int UP = 230;
	/** The shells on the way: map x, height, z. */
	private static final double[][] SHELLS = {{332.6, 0.0, 280.8}, {347.4, 0.0, 290.6}, {352.4, 0.0, 271.0}};

	private FogWalk() {
	}

	/** A point on the ground of the open basin (or of the slip). */
	static Where ground(VoyageSession s, double x, double near, double z, float yaw) {
		Ways ways = s.ways(Where.PLANET);
		double floor = s.on(Where.PLANET) && ways.loaded(x, z) ? ways.floor(x, near, z, 9.0) : Double.NaN;
		return Where.map(x, Double.isNaN(floor) ? Ground.at(x, z) : floor, z, yaw);
	}

	/** Where the pack comes from on the way back: behind the wreck, and so far off that the fog still hides them. */
	private static Where comes(VoyageSession s) {
		Where near = ground(s, 354.6, 62.0, 250.6, 90.0F);
		Vec3 out = near.at().subtract(s.pos());
		double off = Math.max(0.1, out.horizontalDistance());

		for (double far = 0.0; far <= 12.0; far += 2.0) {
			Where there = ground(s, near.at().x + out.x / off * far, 62.0, near.at().z + out.z / off * far, 90.0F);

			if ((off + far > 19.0 || !Battle.watched(s, there.at())) && Math.abs(there.at().y - near.at().y) < 3.0 && s.ways(Where.PLANET).find(there.at(), near.at(), 4000) != null) {
				return there;
			}
		}

		return near;
	}

	public static void stages(Quest quest) {
		quest.stage("marl")
				.at("town.quay")
				.goal("@marl")
				.held()
				.empty()
				.hour(NIGHT, true)
				.tide(HIGH)
				.music("none")
				.enter(s -> {
					quiet(s);
					Actor sefa = s.cast("sefa", Where.map(311.0, 86.0, 274.2, -50.0F)).hold("lantern");
					sefa.act("lookout");
					// (She has her say as well: over to where he is going to stand.)
					s.after(30, () -> s.walk(sefa, Where.map(326.5, 86.0, 267.9, -80.0F), 3.4, () -> sefa.act("")));
					Actor marl = s.cast("marl", "town.cantina.door").hold("lantern");
					s.after(10, () -> s.bark("marl", "m1.marl.call"));
					s.walk(marl, Where.map(326.4, 86.0, 270.2, -70.0F), 4.7, () -> marl.act("lookout"));
				})
				.tick(s -> {
					Actor marl = s.actor("marl");

					if (marl == null || s.talking() || s.has("tmp.asked")) {
						return;
					}

					if (s.age() == 90) {
						s.bark("marl", "m1.marl.call2");
					}

					if (marl.distance(s.pos()) < 5.0) {
						s.set("tmp.asked");
						marl.stop();
						s.talk("m1.marl", () -> {
							s.set("has.lamp");
							s.set("met.marl");
							marl.hold("");
							s.sound("voyage.ui_item");
							s.next();
						}, "marl", "sefa");
					}
				});

		quest.stage("slip")
				.at(s -> Where.map(310.0, 86.0, 277.5, -90.0F))
				.goal(s -> trail(s))
				.held()
				.empty()
				.hour(NIGHT, true)
				.tide(HIGH)
				.music("music.voyage_basin_night")
				.enter(s -> {
					quiet(s);
					s.set("has.lamp");
					Lamps.fill(s, 1.0F);
					above(s);
					s.after(12, () -> s.hint("m1.lamp"));
					shells(s);
					Actor pip = s.cast("pip", Where.of(WRECK)).pose(Actor.Pose.CROUCH).act("cower");
					pip.talks = false;
					// They are out there already.
					Fights.pack(s, "m1.far", "fogjaw", 2, ground(s, 356.0, 62.0, 297.0, 40.0F));
				})
				.tick(FogWalk::follow);

		quest.stage("wreck")
				.at(s -> ground(s, 350.8, 62.0, 258.4, 90.0F))
				.goal("@pip")
				.held()
				.empty()
				.hour(NIGHT, true)
				.tide(HIGH)
				.music("music.voyage_basin_night")
				.enter(s -> {
					quiet(s);
					above(s);
					lamp(s);
					s.cast("pip", Where.of(WRECK).facing(-90.0F)).pose(Actor.Pose.CROUCH).act("cower");

					if (Fights.alive(s, "m1.far") == 0) {
						// (Whoever begins here: they are where they were on the way out.)
						Fights.pack(s, "m1.far", "fogjaw", 2, ground(s, 356.0, 62.0, 297.0, 40.0F));
					}

					s.after(20, () -> s.bark("pip", "m1.wreck.call"));
				})
				.tick(s -> {
					Actor pip = s.actor("pip");

					if (pip != null && !s.talking() && !s.has("tmp.asked") && pip.distance(s.pos()) < 4.4 && Math.abs(pip.y - s.pos().y) < 3.0
							&& Sight.clear(s, s.eye(), pip.eye())) {
						s.set("tmp.asked");
						s.talk("m1.pip.wreck", s::next, "pip");
					} else if (pip != null && s.every("tmp.call", 260) && s.age() > 200) {
						s.bark("pip", "m1.wreck.call2");
					}
				});

		quest.stage("back")
				.at(s -> Where.of(WRECK).step(1.7, 0.0, 0.0))
				.goal("town.quay.lift.foot")
				.held()
				.empty()
				.armed()
				.hour(NIGHT, true)
				.tide(HIGH)
				.music("music.voyage_tide")
				.enter(s -> {
					quiet(s);
					above(s);
					s.set("tmp.lamp");
					Lamps.fill(s, 1.0F);
					s.cast("pip", Where.of(WRECK).facing(-90.0F));
					Companions.follow(s, "pip");
					Companions.fights(s, "pip", false);
					s.after(16, () -> s.bark("pip", "m1.back.1"));
					int most = help(s, "back") >= 2 ? 3 : 4;

					if (Fights.alive(s, "m1.pack") == 0) {
						s.after(60, () -> {
							Fights.pack(s, "m1.pack", "fogjaw", most, comes(s));
							Fights.raise(s, "m1.pack");
							Fights.raise(s, "m1.far");
						});
					}
				})
				.tick(FogWalk::home);

		quest.stage("lift")
				.at("town.quay.lift.foot")
				.goal("town.quay.lift.foot")
				.held()
				.empty()
				.armed()
				.hour(NIGHT, true)
				.tide(HIGH)
				.music("music.voyage_creatures")
				.enter(FogWalk::hold)
				.tick(FogWalk::held);

		quest.stage("up")
				.at(s -> Where.map(LIFT.x, DEEP + 0.2, LIFT.z, -90.0F))
				.silent()
				.held()
				.empty()
				.hour(NIGHT, true)
				.tide(HIGH)
				.music("music.voyage_farewell")
				.enter(FogWalk::rise)
				.tick(s -> {
					if (s.age() == 116) {
						s.bark("pip", "m1.up.1");
					}

					// (Whoever jumped off is put back.)
					Actor lift = s.actor("m1.lift");

					if (lift != null && s.age() > 12 && s.age() < UP && (s.pos().y < lift.y - 2.5 || Math.abs(s.pos().x - lift.x) > 3.4 || Math.abs(s.pos().z - lift.z) > 3.4)) {
						s.tp(new Where(Where.PLANET, lift.pos().add(0.0, 0.3, 0.0), s.player().getYRot()));
					}
				});

		quest.stage("home")
				.at(s -> Where.map(328.6, 86.0, 288.0, 90.0F))
				.silent()
				.held()
				.empty()
				.hour(20.4, true)
				.tide(HIGH)
				.music("none")
				.enter(s -> {
					Harbour.docked(s);
					s.set("pip.saved");
					s.film("m1.home", VoyageSession::next);
				});
	}

	// --- What the stages share -------------------------------------------------------------------------------------

	/** The town stays in, the animals of the wild keep out of it. */
	private static void quiet(VoyageSession s) {
		Harbour.docked(s);
		Wildlife.quiet(s, true);
	}

	private static void lamp(VoyageSession s) {
		if (s.restored()) {
			s.set("tmp.lamp");
			Lamps.fill(s, 1.0F);
		}
	}

	/** Those who wait at the head of the slip. */
	private static void above(VoyageSession s) {
		waits(s, "sefa", Where.map(311.0, 86.0, 274.2, -60.0F), 2.4);
		waits(s, "marl", Where.map(312.4, 86.0, 274.2, -60.0F), 1.8);
	}

	/** (Who has just been talking to the player goes there on foot, Marl with his bad leg a little slower.) */
	private static void waits(VoyageSession s, String key, Where where, double speed) {
		Actor actor = s.actor(key);

		if (actor != null && !s.restored() && actor.distance(where.at()) < 30.0 && (Battle.watched(s, actor.pos()) || Battle.watched(s, where.at()))) {
			actor.hold("lantern");
			s.walk(actor, where, speed, () -> actor.act("lookout"));
		} else {
			s.cast(key, where).act("lookout").hold("lantern");
		}
	}

	/** How often one was put back at a place (after two times it gets easier). */
	private static int help(VoyageSession s, String stage) {
		return s.restored() ? s.add("help.m1." + stage, 1) : s.count("help.m1." + stage);
	}

	// --- Down -----------------------------------------------------------------------------------------------------------

	/** The next place on the way: shell after shell, then the boy. */
	private static Vec3 trail(VoyageSession s) {
		int n = s.count("tmp.trail");

		if (n < SHELLS.length) {
			return ground(s, SHELLS[n][0], n == 0 ? 76.0 : 64.0, SHELLS[n][2], 0.0F).at();
		}

		return Where.of(WRECK).at();
	}

	private static void shells(VoyageSession s) {
		for (int i = 0; i < SHELLS.length; i++) {
			if (s.has("m1.shell." + (i + 1))) {
				continue;
			}

			int n = i + 1;
			Vec3 at = ground(s, SHELLS[i][0], i == 0 ? 76.0 : 64.0, SHELLS[i][2], 0.0F).at();
			s.spot("m1.shell." + n, at.add(0.0, 0.3, 0.0)).text("m1.shell").hold(12).radius(0.7F).then(x -> {
				x.set("m1.shell." + n);
				x.unspot("m1.shell." + n);
				x.sound("voyage.sea_memory", at, 0.9F, 1.0F);
				Finds.say(x, "m1.shell.said" + n);

				if (n < 3) {
					x.after(120, () -> x.radio("pip", "m1.whistle." + n));
				}

				if (x.has("m1.shell.1") && x.has("m1.shell.2") && x.has("m1.shell.3")) {
					x.resonance(1);
				}
			});
		}
	}

	private static void follow(VoyageSession s) {
		for (int i = 0; i < SHELLS.length; i++) {
			if (!s.has("m1.shell." + (i + 1)) && s.every("tmp.glow." + i, 24)) {
				s.effect("glow", ground(s, SHELLS[i][0], i == 0 ? 76.0 : 64.0, SHELLS[i][2], 0.0F).at().add(0.0, 0.4, 0.0), 0.5);
			}
		}

		int n = s.count("tmp.trail");

		if (n < SHELLS.length && s.pos().distanceTo(trail(s)) < 6.0) {
			s.count("tmp.trail", n + 1);

			if (n == 0) {
				s.bark("marl", "m1.slip.marl");
			}
		}

		double deep = VoyageSession.tideHeight(s.tide()) - s.pos().y;

		if (deep > 0.5 && !s.has("tmp.under")) {
			s.set("tmp.under");
			s.sound("voyage.fog_rise", null, 0.8F, 0.9F);

			if (!s.has("tmp.lamp")) {
				s.hint("m1.lamp");
			}
		}

		// Whistling from somewhere ahead.
		if (s.has("tmp.under") && s.every("tmp.whistle", 170)) {
			Vec3 way = Where.of(WRECK).at().subtract(s.pos()).normalize().scale(12.0);
			s.sound("voyage.whistle", s.pos().add(way), 0.8F, 1.0F);
		}

		// The first time one sees them: a shadow across the way, just outside the light.
		if (n >= 2 && !s.has("tmp.shadow")) {
			s.set("tmp.shadow");
			s.sound("voyage.jaw_growl", s.pos().add(6.0, 1.0, -6.0), 1.0F, 0.8F);
			s.after(24, () -> s.radio("marl", "m1.slip.jaws"));
		}

		if (s.pos().distanceTo(ground(s, 350.8, 62.0, 258.4, 0.0F).at()) < 7.0 || s.near(WRECK, 7.0)) {
			s.next();
		}
	}

	// --- Back -----------------------------------------------------------------------------------------------------------

	private static void home(VoyageSession s) {
		Actor pip = s.actor("pip");

		if (pip == null) {
			return;
		}

		if (s.age() > 140 && s.every("tmp.pip.says", 230) && !s.talking()) {
			s.call("pip", "~m1.back.pool");
		}

		// Three great shadows pass over them, slow and lit from within.
		if (!s.has("tmp.rays") && s.near(ground(s, 353.4, 62.0, 266.0, 0.0F).at(), 8.0)) {
			s.set("tmp.rays");
			rays(s);
		}

		// The ember does not last: it is made to go low on the last stretch.
		if (!s.has("tmp.low") && s.age() > 60 && s.near("town.slip.foot", 13.0)) {
			s.set("tmp.low");
			Lamps.fill(s, 0.14F - Lamps.ember(s));
			s.bark("pip", "m1.back.low");
		}

		if (s.near("town.quay.lift.foot", 4.4) && pip.distance(s.pos()) < 12.0) {
			s.next();
		}
	}

	private static void rays(VoyageSession s) {
		for (int i = 0; i < 3; i++) {
			double z = 262.0 + i * 5.5;
			double y = 70.5 + i * 0.9;
			String key = "m1.ray" + i;
			Actor ray = s.cast(key, "ray:" + i, Where.map(388.0 + i * 6.0, y, z - 14.0, 90.0F));
			ray.attentive = false;
			ray.ride(Track.from(388.0 + i * 6.0, y + 1.0, z - 14.0).to(120, 358.0, y - 1.0, z).to(130, 366.0 + i * 4.0, y + 2.0, z + 38.0).to(110, 402.0, y + 6.0, z + 60.0), () -> s.dismiss(key));
		}

		s.sound("voyage.ray_song", s.pos().add(8.0, 6.0, 0.0), 1.2F, 1.0F);
		// Nothing hunts under them.
		Fights.truce(s, 160);
		s.after(50, () -> s.bark("pip", "m1.back.rays"));
	}

	// --- The lift ------------------------------------------------------------------------------------------------------

	private static List<Where> doors(VoyageSession s) {
		return List.of(ground(s, 348.0, 64.0, 297.6, 120.0F), ground(s, 351.0, 64.0, 288.6, 90.0F), ground(s, 346.4, 66.0, 278.4, 60.0F));
	}

	private static void hold(VoyageSession s) {
		quiet(s);
		int tries = help(s, "lift");
		s.cast("sefa", Where.map(330.4, 86.0, 290.6, -90.0F)).act("lookout").hold("lantern");
		s.cast("marl", Where.map(329.4, 86.0, 288.0, -90.0F)).act("hoist");
		s.cast("pip", Where.map(338.4, 67.0, 286.6, -90.0F));
		Companions.stay(s, "pip", ground(s, 338.4, 68.0, 286.2, -90.0F));
		Companions.fights(s, "pip", false);

		if (s.restored()) {
			s.set("tmp.lamp");
			Lamps.fill(s, 0.12F - Lamps.ember(s));
		}

		s.radio("marl", "m1.lift.1");
		s.sound("voyage.winch", LIFT, 1.4F, 0.9F);
		s.after(40, () -> s.hint("m1.blade"));
		s.after(70, () -> {
			if (s.has("tmp.lamp")) {
				Lamps.fill(s, -1.0F);
				s.unset("tmp.lamp");
			}

			s.bark("pip", "m1.lift.dark");
		});
		s.after(96, () -> Fights.wave(s, "m1.wave", "fogjaw", tries >= 2 ? 2 : 3, doors(s)));
		s.after(330, () -> {
			s.radio("marl", "m1.lift.2");
			Fights.wave(s, "m1.wave2", "fogjaw", tries >= 1 ? 1 : 2, doors(s));
		});
		Actor lift = s.cast("m1.lift", "lift", Where.map(LIFT.x, LIFT.y, LIFT.z, 0.0F));
		lift.attentive = false;
		lift.state = Craft.wheel(QuaySlip.LIFT_WHEEL);
	}

	private static void held(VoyageSession s) {
		Actor lift = s.actor("m1.lift");

		if (lift == null) {
			return;
		}

		boolean beaten = Fights.cleared(s, "m1.wave") && (Fights.cleared(s, "m1.wave2") || s.age() > 900);

		if (!s.has("tmp.coming") && (s.age() > 430 || beaten && s.age() > 330)) {
			s.set("tmp.coming");
			s.sound("voyage.lift_loop", LIFT.add(0.0, -8.0, 0.0), 1.4F, 1.0F);
			lift.ride(Track.from(LIFT.x, LIFT.y, LIFT.z).to(DOWN, LIFT.x, DEEP, LIFT.z).level(), () -> {
				s.set("tmp.there");
				s.sound("voyage.lift_stop", LIFT.add(0.0, -18.0, 0.0), 1.5F, 1.0F);
				s.bark("pip", "m1.lift.there");
				// Down here it burns: a lamp on its floor.
				Fights.calmAll(s);
				Fights.truce(s, 400);
			});
		}

		if (s.has("tmp.there")) {
			if (Math.abs(s.pos().x - LIFT.x) < 2.2 && Math.abs(s.pos().z - LIFT.z) < 2.2 && s.pos().y < DEEP + 2.5) {
				s.next();
			} else if (!s.has("tmp.pip.in")) {
				s.set("tmp.pip.in");
				Companions.leave(s, "pip");
				s.walk("pip", "town.quay.lift.foot", 3.4, null);
			}
		}
	}

	private static void rise(VoyageSession s) {
		quiet(s);
		Fights.calmAll(s);
		s.cast("sefa", Where.map(330.4, 86.0, 290.6, -90.0F)).act("lookout").hold("lantern");
		s.cast("marl", Where.map(329.4, 86.0, 288.0, -90.0F)).act("hoist");
		Actor lift = s.cast("m1.lift", "lift", Where.map(LIFT.x, DEEP, LIFT.z, 0.0F));
		lift.attentive = false;
		lift.state = Craft.wheel(QuaySlip.LIFT_WHEEL);
		Companions.leave(s, "pip");
		Vec3 from = s.restored() || s.actor("pip") == null ? null : s.actor("pip").pos();
		Actor pip = s.cast("pip", Where.map(LIFT.x + 1.1, DEEP + 0.1, LIFT.z - 0.9, -70.0F));
		pip.act("lookout").hold("shell");

		if (from != null && from.distanceTo(pip.pos()) < 5.0) {
			// (He hops in after one.)
			pip.ride(Track.from(from.x, from.y, from.z).to(9, pip.x, pip.y, pip.z).level(), null);
		}

		s.sound("voyage.lift_loop", LIFT.add(0.0, -14.0, 0.0), 1.4F, 0.95F);
		s.after(10, () -> {
			lift.ride(Track.from(LIFT.x, DEEP, LIFT.z).to(UP, LIFT.x, LIFT.y, LIFT.z).level(), () -> {
				s.sound("voyage.lift_stop", LIFT, 1.5F, 1.0F);
				s.after(12, s::next);
			});
			pip.ride(Track.from(LIFT.x + 1.1, DEEP + 0.1, LIFT.z - 0.9).to(UP, LIFT.x + 1.1, LIFT.y + 0.1, LIFT.z - 0.9).level(), null);
		});
	}

	public static List<Film> films() {
		Film home = Film.of("m1.home")
				.stand(s -> Where.map(327.2, 86.0, 290.4, -40.0F))
				.end(s -> Where.map(327.2, 86.0, 290.4, 90.0F))
				.music("none")
				// The man and the boy.
				.shot(96, Point.at(326.0, 87.9, 284.4), Point.at(329.6, 87.1, 288.2), Point.at(326.8, 87.6, 285.2), Point.at(329.6, 87.0, 288.0))
				.fadeIn(8)
				.at(0, s -> {
					Actor lift = s.cast("m1.lift", "lift", Where.map(LIFT.x, LIFT.y, LIFT.z, 0.0F));
					lift.attentive = false;
					lift.state = Craft.wheel(QuaySlip.LIFT_WHEEL);
					s.cast("marl", Where.map(328.6, 86.0, 287.4, -90.0F)).hold("lantern");
					s.cast("pip", Where.map(331.2, 86.0, 287.6, 90.0F)).hold("shell");
					s.cast("sefa", Where.map(327.6, 86.0, 292.5, -150.0F)).hold("book").act("count");
				})
				.say(34, "marl", "m1.home.1")
				.shot(110, Point.at(328.0, 87.3, 288.9), Point.at(331.0, 86.9, 287.7), Point.at(328.4, 87.2, 289.1), Point.at(330.9, 86.9, 287.7))
				.fov(0.8)
				.at(20, s -> s.actor("pip").act("read"))
				.say(28, "pip", "m1.home.2")
				.shot(120, Point.at(326.4, 87.5, 289.7), Point.at(329.0, 86.9, 287.4), Point.at(326.9, 87.3, 289.3), Point.at(329.0, 86.9, 287.4))
				.at(6, s -> s.walk(s.actor("pip"), Where.map(329.35, 86.0, 287.45, 90.0F), 3.3, null))
				// (Her lantern goes to the ground beside her.)
				.at(10, s -> {
					s.actor("marl").pose(Actor.Pose.KNEEL).hold("");
					Actor light = s.cast("m1.home.light", "prop:lantern", Where.map(328.7, 86.0, 287.95, 0.0F));
					light.attentive = false;
					light.radius = 0.0F;
				})
				.at(26, s -> {
					s.cast("pip", Where.map(329.35, 86.0, 287.45, 90.0F)).act("hug").close("marl");
					s.actor("marl").act("hug");
				})
				// She counts them back in.
				.shot(110, Point.at(325.6, 87.8, 291.0), Point.at(327.8, 87.4, 293.2), Point.at(325.9, 87.7, 290.7), Point.at(327.8, 87.4, 293.2))
				.fov(0.85)
				.at(0, s -> s.dismiss("m1.home.light"))
				.at(4, s -> s.actor("sefa").act("write"))
				.say(20, "sefa", "m1.home.3")
				.fadeOut(12);
		return List.of(home);
	}
}
