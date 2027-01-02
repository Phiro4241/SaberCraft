package com.phiro.sabercraft.voyage.quest.m2;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Games;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Pathfinder;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.force.EchoScene;

/** Phase 34: the second mission, last part: tea, three mirrors, and what a railing remembers. */
public final class Lantern {
	private static final double TEA = 14.8;
	private static final double LIGHT = 15.4;
	private static final double GOLD = 16.4;
	private static final Where STOVE = Where.map(474.1, 113.0, 231.4, 0.0F);
	/** Upstairs: beside the lens, in the beam, in the door to the gallery. */
	private static final Where BESIDE = Where.map(468.5, 132.0, 228.4, -120.0F);
	private static final Where BEAM = Where.map(470.0, 132.0, 226.5, -90.0F);
	private static final Where DOORWAY = Where.map(467.0, 132.0, 224.5, -90.0F);
	private static final Where OUTSIDE = Where.map(465.3, 132.0, 226.4, 100.0F);
	/** Where one lays a hand on the railing, and where she stood. */
	private static final Where HAND = Where.map(466.3, 132.0, 231.5, 100.0F);
	private static final Where STOOD = Where.map(465.2, 132.0, 229.1, 82.0F);
	/** Beside her door, inside, out of the way of whoever comes down the stairs and goes out. */
	private static final Where INSIDE = Where.map(467.2, 113.0, 228.0, 125.0F);
	/** At the rope of the crane, on the deck above the cliff. */
	private static final Where CRANE = Where.map(456.9, 112.0, 230.5, 90.0F);
	/** The ship's light on its way: across the basin and down into the salt. */
	private static final Track SHIP = Track.flight(356.0, 92.0, 296.0).to(60, 372.0, 118.0, 330.0).to(80, 392.0, 132.0, 420.0).to(90, 402.0, 104.0, 540.0).to(40, 402.0, 82.0, 580.0);

	private Lantern() {
	}

	private static Actor wenna(VoyageSession s, Where where) {
		Actor wenna = s.cast("wenna", where);
		wenna.pose(Actor.Pose.STAND).act("").hold("");
		return wenna;
	}

	private static void mirrors(VoyageSession s, int done) {
		for (int i = 1; i <= done; i++) {
			s.show("light.shaft." + i, true);
		}
	}

	public static void stages(Quest quest) {
		quest.stage("door")
				.at("light.top")
				.goal(s -> s.has("met.wenna") ? Where.of("light.room").at() : Climb.SWEEPS.at())
				.held()
				.hour(TEA, true)
				.tide(0.0F)
				.music("music.voyage_lighthouse")
				.enter(Lantern::arrived)
				.talk("wenna", s -> s.has("met.wenna") ? "m2.wenna.wait" : "m2.wenna")
				.until(s -> s.has("met.wenna") && s.near("light.room", 4.0) && s.pos().x > 465.2);

		quest.stage("tea")
				.at("light.room")
				.goal(s -> Where.of("light.table.seat").at())
				.held()
				.hour(TEA, true)
				.tide(0.0F)
				.music("music.voyage_lighthouse")
				.enter(s -> {
					wenna(s, STOVE).act("cook");
					Climb.basket(s, Climb.EDGE);
					corners(s);
					s.spot("m2.sit", Where.of("light.table.seat").at().add(0.0, 0.7, 0.0)).text("m2.sit").radius(0.9F).hold(8).then(Lantern::sit);
				})
				.tick(Lantern::blade)
				.until("m2.tea.done");

		for (int i = 1; i <= 3; i++) {
			mirror(quest, i);
		}

		quest.stage("seen")
				.at("light.lens")
				.silent()
				.held()
				.hour(LIGHT, true)
				.tide(0.0F)
				.music("music.voyage_lighthouse")
				.enter(s -> {
					mirrors(s, 3);
					wenna(s, BEAM).act("warm");
					Climb.basket(s, Climb.EDGE);
					s.set("c2.lens");
					s.film("m2.light", x -> x.talk("m2.lens.done", x::next, "wenna"));
				});

		quest.stage("lesson")
				.at("light.lens")
				.goal("@wenna")
				.held()
				.hour(GOLD, true)
				.tide(0.0F)
				.music("music.voyage_lighthouse")
				.enter(s -> {
					// (After a login the player stands where she stood.)
					Actor wenna = wenna(s, s.restored() ? DOORWAY : BEAM);
					Climb.basket(s, Climb.EDGE);
					s.walk(wenna, OUTSIDE, 1.5, () -> wenna.act("lookout"));
				})
				.tick(s -> {
					Actor wenna = s.actor("wenna");

					if (wenna != null && !wenna.walking() && !s.talking() && !s.has("tmp.asked") && wenna.distance(s.pos()) < 3.4 && s.age() > 30) {
						s.set("tmp.asked");
						s.talk("m2.lesson", s::next, "wenna");
					}
				});

		quest.stage("echo")
				.at(s -> HAND.step(0.0, 0.0, -0.8))
				.goal(s -> HAND.at())
				.held()
				.hour(GOLD, true)
				.tide(0.0F)
				.music("none")
				.enter(s -> {
					s.set("skill.echo");
					Actor wenna = wenna(s, s.restored() ? DOORWAY : OUTSIDE);
					Climb.basket(s, Climb.EDGE);
					s.walk(wenna, DOORWAY, 1.3, () -> wenna.act("crossed"));

					// (Whoever left after the last word goes on from there.)
					if (s.has("echo.m2.gallery")) {
						s.film("m2.course", VoyageSession::next);
					} else {
						Force.echo(s, "m2.gallery", HAND, Lantern::remembered);
					}
				});

		quest.stage("after")
				.at("light.gallery")
				.goal("@wenna")
				.held()
				.hour(GOLD, true)
				.tide(0.0F)
				.music("music.voyage_lighthouse")
				.enter(s -> {
					wenna(s, DOORWAY).act("crossed");
					Climb.basket(s, Climb.EDGE);
				})
				.talk("wenna", "m2.after")
				.until("m2.after");

		quest.stage("leave")
				.at("light.lens")
				.goal(s -> s.has("up.lamp") && s.has("m2.wick") ? Climb.EDGE : INSIDE.at())
				.held()
				.hour(GOLD, true)
				.tide(0.0F)
				.music("music.voyage_lighthouse")
				.enter(s -> {
					Pathfinder.found(s, "wreck");
					s.show("light.door.shut", false);
					wenna(s, INSIDE).act("listen");
					Climb.basket(s, Climb.EDGE);
				})
				.tick(Lantern::goes)
				.talk("wenna", s -> s.has("m2.wick") ? "m2.wenna.wait" : null);

		quest.stage("down")
				.at(s -> new Where(Where.PLANET, Climb.EDGE.add(0.0, 0.1, 0.0), 90.0F))
				.held()
				.hour(GOLD, true)
				.tide(0.0F)
				.music("music.voyage_farewell")
				.enter(Lantern::down)
				.tick(s -> {
					Actor basket = s.actor(Climb.BASKET);

					// (Whoever fell or jumped off is put back in.)
					if (basket != null && s.age() > 12 && !s.has("tmp.low") && (s.pos().y < basket.y - 2.5 || s.pos().distanceTo(basket.pos()) > 5.0)) {
						s.tp(new Where(Where.PLANET, basket.pos().add(0.0, 0.3, 0.0), s.player().getYRot()));
					}
				});
	}

	// --- In her house ------------------------------------------------------------------------------------------------------

	private static void arrived(VoyageSession s) {
		Climb.basket(s, Climb.EDGE);

		if (s.has("met.wenna")) {
			wenna(s, STOVE).act("cook");
			return;
		}

		s.cast("wenna", Climb.SWEEPS).act("").hold("broom");
		s.film("m2.top", x -> x.talk("m2.wenna", () -> {
			Actor wenna = x.actor("wenna");
			wenna.act("").hold("broom");
			// (A door is a wall for whoever looks for a way: she knows hers.)
			x.walk(wenna, Where.map(462.2, 112.0, 226.5, -90.0F), 1.5, () -> x.walk(wenna, Where.map(467.6, 113.0, 226.5, -90.0F), 1.5, () -> {
				wenna.hold("");
				x.walk(wenna, STOVE, 1.4, () -> wenna.act("cook"));
			}));
		}, "wenna"));
	}

	private static void corners(VoyageSession s) {
		s.spot("m2.cups", new Vec3(471.4, 114.4, 231.9)).text("m2.cups").hold(10).then(x -> {
			x.unspot("m2.cups");
			x.set("m2.cups");
			Finds.say(x, "m2.thought.cups");
		});
		s.spot("m2.chair", Where.of("light.table.seat2").at().add(0.0, 0.8, 0.0)).text("m2.chair").hold(10).then(x -> {
			x.unspot("m2.chair");
			x.set("m2.chair");
			Finds.say(x, "m2.thought.chair");
		});
	}

	private static void sit(VoyageSession s) {
		for (String spot : List.of("m2.sit", "m2.cups", "m2.chair")) {
			s.unspot(spot);
		}

		s.fade(8, 6, 14, "");
		s.after(9, () -> {
			s.tp(Where.map(470.65, 113.0, 228.35, 49.0F));
			s.cast("wenna", "light.table.seat2").pose(Actor.Pose.SIT).act("pour").hold("mug");
			s.sound("voyage.cup_down", Where.of("light.table").at(), 0.9F, 1.0F);
		});
		s.after(34, () -> s.talk("m2.tea", "wenna"));
	}

	/** Whoever draws the blade in this room sees her stop. */
	private static void blade(VoyageSession s) {
		if (!Kit.drawn(s) || s.has("m2.hummed.blade") || s.talking() || s.age() < 10) {
			return;
		}

		s.set("m2.hummed.blade");
		Actor wenna = s.actor("wenna");

		if (wenna != null) {
			wenna.act("").hold("mug");
		}

		s.after(34, () -> s.bark("wenna", "m2.saber.1"));
		s.after(110, () -> s.bark("wenna", "m2.saber.2"));
		s.after(190, () -> {
			Finds.say(s, "m2.thought.saber");

			if (wenna != null) {
				wenna.act("cook").hold("");
			}
		});
	}

	// --- The mirrors --------------------------------------------------------------------------------------------------------------

	private static void mirror(Quest quest, int n) {
		quest.stage("lens" + n)
				.at(n == 1 ? "light.room" : "light.mirror." + (n - 1))
				.goal("light.mirror." + n)
				.held()
				.hour(LIGHT, true)
				.tide(0.0F)
				.music("music.voyage_lighthouse")
				.enter(s -> {
					mirrors(s, n - 1);
					Climb.basket(s, Climb.EDGE);
					Actor wenna = n > 1 ? wenna(s, BESIDE) : wenna(s, Where.map(470.6, 113.0, 224.5, 180.0F));

					if (n == 1) {
						s.bark("wenna", "m2.lens.up");
						s.walk(wenna, BESIDE, 2.2, null);
					} else {
						wenna.act("warm");
						s.after(16, () -> s.bark("wenna", n == 2 ? "m2.lens.second" : "m2.lens.third"));
					}

					Where at = Where.of("light.mirror." + n);
					s.spot("m2.mirror", at.step(0.0, 1.3, 1.28).at()).text("m2.mirror").radius(1.1F).hold(8).then(x -> {
						Games.open(x, "lens", "m2.lens." + n, n, done -> {
							done.unspot("m2.mirror");
							done.sound("voyage.game_ok");
							done.show("light.shaft." + n, true);
							done.effect("lampflare", at.at().add(0.0, 1.6, 0.0), 1.4);
							done.after(n == 3 ? 20 : 36, done::next);
						}, left -> left.bark("wenna", "m2.lens.left"));
					});
				})
				.tick(s -> {
					if (n == 1 && s.pos().y > 131.0 && !s.has("tmp.there")) {
						s.set("tmp.there");
						wenna(s, BESIDE);
						s.after(10, () -> s.bark("wenna", "m2.lens.first"));
					}
				});
	}

	// --- The railing ----------------------------------------------------------------------------------------------------------------

	/** A woman with a lamp, on the evening after that night. She counts, she calls over, nobody answers. */
	private static void remembered(EchoScene e) {
		e.music("music.voyage_farewell")
				.figure("one", "ilyra", STOOD)
				.hold(1, "one", "lantern")
				.act(2, "one", "lookout")
				.sound(6, "voyage.wind_high", STOOD)
				.say(40, "one", "m2.echo.1")
				.say(140, "one", "m2.echo.2")
				.act(214, "one", "light")
				.say(226, "one", "m2.echo.3")
				.act(320, "one", "lookout")
				.say(334, "one", "m2.echo.4")
				.at(420, s -> s.sound("voyage.engine_pass", STOOD.at().add(-14.0, 2.0, 8.0), 1.6F, 0.8F))
				.say(446, "one", "m2.echo.5")
				.act(540, "one", "salute")
				.leave(600, "one")
				.lasts(640)
				.gives(2)
				.then(s -> {
					if (s.at("m2.echo")) {
						s.film("m2.course", VoyageSession::next);
					}
				});

		for (int i = 0; i < 100; i++) {
			int step = i;
			e.at(424 + i * 2, s -> light(s, step * 1.1F));
		}
	}

	/** The ship is only three lights by now. */
	private static void light(VoyageSession s, float time) {
		Vec3 at = SHIP.at(time);
		s.effect("glow", at, 5.0);
		s.effect("glow", at.add(3.4, 0.4, 0.0), 2.6);
		s.effect("glow", at.add(-3.4, 0.4, 0.0), 2.6);
	}

	// --- Away --------------------------------------------------------------------------------------------------------------------------

	private static void goes(VoyageSession s) {
		Actor wenna = s.actor("wenna");

		if (wenna == null) {
			return;
		}

		if (!s.has("m2.wick") && !s.has("tmp.asked") && !s.talking() && s.pos().y < 116.0 && wenna.distance(s.pos()) < 3.6) {
			s.set("tmp.asked");
			s.talk("m2.wenna.leave", "wenna");
			return;
		}

		if (!s.has("m2.wick") || s.talking()) {
			return;
		}

		Vec3 door = Where.of("light.door").at();
		boolean out = s.pos().x < door.x - 1.0 && s.pos().y > 111.0;

		if (out && !s.has("tmp.shut")) {
			s.set("tmp.shut");
			s.show("light.door.shut", true);
			s.sound("voyage.door_wood", door, 1.0F, 0.9F);
			s.timer("tmp.listen", 100);
		}

		// Whoever stays at the door for a little hears what is not meant for them.
		if (s.has("tmp.shut") && !s.has("m2.listened")) {
			if (!s.near(door, 2.8)) {
				s.timer("tmp.listen", 80);
			} else if (!s.timer("tmp.listen")) {
				s.set("m2.listened");
				s.bark("wenna", "m2.listen");
				s.after(40, () -> s.resonance(2));
			}
		}

		if (s.pos().distanceTo(Climb.EDGE) < 1.9 && s.pos().y > 111.5) {
			s.next();
		}
	}

	private static void down(VoyageSession s) {
		Climb.basket(s, Climb.EDGE);
		Actor basket = s.actor(Climb.BASKET);
		wenna(s, CRANE).act("hoist");

		if (s.restored()) {
			s.tp(new Where(Where.PLANET, Climb.EDGE.add(0.0, 0.1, 0.0), 90.0F));
		}

		s.hourTo(17.4, 420);
		s.sound("voyage.winch", Climb.EDGE, 1.4F, 0.9F);
		s.sound("voyage.rope_creak", Climb.EDGE, 1.2F, 0.8F);
		s.after(70, () -> s.radio("kestrel", "m2.down.kestrel"));
		s.after(190, () -> s.radio("kestrel", "m2.down.kestrel2"));
		s.after(300, () -> s.radio("dax", "m2.down.dax"));
		s.after(14, () -> basket.ride(Track.from(Climb.EDGE.x, Climb.EDGE.y, Climb.EDGE.z).to(400, Climb.LOW.x, Climb.LOW.y, Climb.LOW.z).level(), () -> {
			s.set("tmp.low");
			s.show("light.door.shut", false);
			s.sound("voyage.lift_stop", Climb.LOW, 1.0F, 1.1F);
			s.after(30, s::next);
		}));
	}

	// --- Films --------------------------------------------------------------------------------------------------------------------------

	public static List<Film> films() {
		Film light = Film.of("m2.light")
				.stand(s -> Where.map(469.4, 132.0, 228.4, -160.0F))
				.end(s -> Where.map(471.3, 132.0, 228.7, 149.0F))
				.music("music.voyage_dawn")
				// It wakes from mirror to mirror.
				.shot(110, Point.at(467.0, 134.0, 224.0), Point.at(472.5, 133.6, 226.5), Point.at(467.4, 133.6, 224.2), Point.at(472.5, 133.2, 226.5))
				.fadeIn(8).without()
				.at(0, s -> wenna(s, BEAM).act(""))
				.show(6, s -> s.sound("voyage.choir_awake", null, 0.35F, 1.4F))
				.show(20, s -> s.effect("lampflare", new Vec3(470.2, 133.6, 228.9), 1.4))
				.show(40, s -> s.effect("lampflare", new Vec3(470.2, 133.6, 224.2), 1.4))
				.show(60, s -> s.effect("lampflare", new Vec3(474.9, 133.6, 224.2), 1.6))
				// It falls through the whole house.
				.shot(120, Point.at(474.9, 126.6, 228.4), Point.at(472.5, 131.0, 226.5), Point.at(474.9, 126.6, 228.4), Point.at(472.5, 122.0, 226.5))
				.without()
				.shot(130, Point.at(467.1, 114.5, 229.7), Point.at(473.0, 113.9, 226.6), Point.at(467.5, 114.4, 229.5), Point.at(473.0, 113.3, 226.6))
				.without()
				// Her hands find it before she does.
				.shot(150, Point.at(471.5, 133.5, 228.2), Point.at(470.1, 133.3, 226.5), Point.at(471.2, 133.55, 227.9), Point.at(470.1, 133.45, 226.5))
				.fov(0.75).without()
				.at(18, s -> s.actor("wenna").act("warm"))
				.say(30, "wenna", "m2.light.1")
				.say(84, "wenna", "m2.light.2")
				.fadeOut(8);

		Film course = Film.of("m2.course")
				.stand(s -> HAND.step(0.0, 0.0, -0.4))
				.end(s -> HAND.step(0.0, 0.0, -0.4).facing(-140.0F))
				.music("music.voyage_farewell")
				// The light goes down where everything is white.
				.shot(170, Point.at(463.0, 134.6, 236.0), Point.at(420.0, 104.0, 440.0), Point.at(461.0, 138.0, 244.0), Point.at(404.0, 74.0, 580.0))
				.free().without().grey(0.4)
				.at(0, s -> {
					for (int i = 0; i < 60; i++) {
						int step = i;
						s.after(1 + i * 2, () -> light(s, 170.0F + step * 1.6F));
					}
				})
				.show(60, s -> s.sound("voyage.sea_memory", null, 0.5F, 0.8F))
				.fadeOut(14);
		return List.of(light, course);
	}
}
