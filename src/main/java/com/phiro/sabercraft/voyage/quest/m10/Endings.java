package com.phiro.sabercraft.voyage.quest.m10;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the edge, what is said there, and the three ways it can end: each has two films, one
 * down there and one in the first light ({@code c2.jorin.home}, {@code .quay}, {@code .deep}).
 */
public final class Endings {
	private static final String ID = Quay.ID;
	static final Where EDGE = Where.map(684.6, 16.0, 387.4, 20.0F);
	/** How his lines are signed from here on. */
	static final String NAMED = "jorin.named";
	/** One pace aside: here the player stands when he has come up to the ring. */
	private static final Where ASIDE = Where.map(686.5, 16.0, 387.5, 80.0F);
	private static final Vec3 PLATE = new Vec3(683.4, 13.0, 391.4);
	/** The gap in the ring. */
	private static final Vec3 GAP = new Vec3(687.9, 17.0, 382.3);
	/** The step before it, where somebody stands who fills it. */
	private static final Vec3 STEP = new Vec3(687.9, 16.5, 382.35);
	/** The boat on its way home, and where the dark lamp stands. */
	private static final Vec3 BOAT = new Vec3(376.0, 0.0, 284.0);

	private Endings() {
	}

	/** Whether he can take a hand by now: the lamp, or enough small things nobody made a fuss about. */
	static boolean open(VoyageSession s) {
		int small = 0;

		for (String flag : List.of("c2.jorin.nine", "c2.jorin.sat", "c2.jorin.hummed", "c2.glove.back", "c2.jorin.gloves", "c2.jorin.corin", "c2.jorin.counted", "c2.jorin.told")) {
			small += s.has(flag) ? 1 : 0;
		}

		return s.has("c2.lamp.lit") || s.has("c2.jorin.spoke") || small >= 3;
	}

	/** How it ended ({@code home}, {@code quay} or {@code deep}). */
	static String ended(VoyageSession s) {
		return s.has("c2.jorin.home") ? "home" : s.has("c2.jorin.deep") ? "deep" : "quay";
	}

	public static void stages(Quest quest) {
		quest.stage("edge")
				.at(s -> EDGE)
				.held()
				.empty()
				.hour(5.9, true)
				.tide(Quay.TIDE)
				.music("music.voyage_truth")
				.enter(s -> {
					for (String how : List.of("home", "quay", "deep")) {
						s.unset("c2.jorin." + how);
					}

					scene(s);
					Kit.hands(s, false);
					s.after(30, () -> s.talk("m10.edge", () -> s.go(ID, "end"), "jorin"));
				})
				.tick(s -> {
					s.set("tmp.m10.open", open(s));

					if (s.every("m10.sinks", 90)) {
						s.shake(0.35, 24);
						s.sound("voyage.pillar_sink", PLATE, 0.5F, 0.6F);
						s.effect("dust", PLATE.add(0.0, 0.2, 0.0), 2.0);
					}

					if (s.age() > 60 && !s.talking() && !s.filming()) {
						// (Whoever was torn out of the talk begins it again; nobody leaves here without an end.)
						s.talk("m10.edge", () -> s.go(ID, "end"), "jorin");
					}
				});

		quest.stage("end")
				.at(s -> EDGE)
				.silent()
				.held()
				.empty()
				.hour(6.4, true)
				.tide(Quay.TIDE)
				.enter(s -> {
					scene(s);
					Kit.hands(s, false);
					s.film("m10." + ended(s) + (Quay.elinTaken(s) ? ".elin" : ".wenna"), x -> x.go(ID, "dawn"));
				});

		quest.stage("dawn")
				.at(s -> new Where(Where.PLANET, BOAT.add(0.0, Crossing.fog() + 0.34, 0.0), 58.0F))
				.silent()
				.held()
				.empty()
				.hour(6.5, true)
				.tide(Quay.TIDE)
				.weather(0.0F)
				.enter(s -> {
					s.fade(0, 20, 0, "");
					Kit.hands(s, false);
					s.film(dawn(s), VoyageSession::next);
				});
	}

	/** He stands on the plate that gives way, the one who was taken waits by the gap, the great one is still there. */
	private static void scene(VoyageSession s) {
		s.show("choir.light", false);
		s.show("choir.sunk.2", true);
		s.showNow("choir.lamps", true);
		s.showNow("choir.awake", true);
		RingFilms.rests(s);
		Ring.sleeps(s);
		Actor jorin = s.cast("jorin", "jorin:bare", new Where(Where.PLANET, PLATE, 200.0F));
		jorin.look = "jorin:bare";
		jorin.named("who.jorin.named").pose(Actor.Pose.STAND).hold("").act("");
		Actor who = Ring.taken(s);
		who.pose(Actor.Pose.STAND).act("listen");
		who.at(Where.map(691.6, 16.0, 379.4, 40.0F));
	}

	private static String dawn(VoyageSession s) {
		String elin = Quay.elinTaken(s) ? ".elin" : ".wenna";
		return switch (ended(s)) {
			case "home" -> "m10.dawn.home" + elin + (s.has("c2.lamp.lit") ? ".lit" : "");
			case "deep" -> "m10.dawn.deep" + elin;
			default -> "m10.dawn.quay" + elin;
		};
	}

	public static List<Film> all() {
		List<Film> all = new ArrayList<>();

		for (boolean elin : new boolean[] {true, false}) {
			all.add(home(elin));
			all.add(stays(elin));
			all.add(deep(elin));
			all.add(dawnHome(elin, true));
			all.add(dawnHome(elin, false));
			all.add(dawnStays(elin));
			all.add(dawnDeep(elin));
		}

		return all;
	}

	private static Film below(String how, boolean elin) {
		return Film.of("m10." + how + (elin ? ".elin" : ".wenna"))
				.stand(s -> EDGE)
				.end(s -> EDGE)
				.great();
	}

	/** Water comes in, the crack in the vault is bright, and the great one goes back down. */
	private static void light(VoyageSession s) {
		s.show("choir.light", true);
		s.showNow("choir.awake", true);
	}

	private static void dives(VoyageSession s) {
		Actor singer = RingFilms.rests(s);
		singer.act("dive");
		Vec3 at = RingFilms.REST;
		singer.ride(Track.from(at.x, at.y, at.z).to(70, at.x, at.y - 9.0, at.z + 2.0).to(60, at.x, at.y - 40.0, at.z + 4.0).tilt(-8.0, -4.0), () -> s.dismiss("singer"));
	}

	// --- Home ------------------------------------------------------------------------------------------------------

	/** He jumps; and the gap is filled by a whole town that cannot sing. */
	private static Film home(boolean elin) {
		String who = elin ? "elin" : "wenna";
		return below("home", elin)
				.stand(s -> ASIDE)
				.music("music.voyage_truth")
				// (From behind him: the plate, the gap, and beyond it the light and somebody who has not gone.)
				.shot(74, Point.at(681.2, 18.8, 396.0), Point.at(684.3, 16.5, 390.1), Point.at(681.7, 18.7, 395.2), Point.at(684.7, 17.2, 388.8))
				.lit(10)
				.fov(0.86).free()
				.at(0, s -> s.actor("jorin").act("ready"))
				.at(14, s -> {
					Actor jorin = s.actor("jorin");
					jorin.act("leap");
					jorin.ride(Track.from(PLATE.x, PLATE.y, PLATE.z).to(9, 684.1, 17.3, 389.4).to(8, 684.7, 16.0, 387.4).level(), () -> {
						jorin.act("handhold");
						jorin.yaw = -70.0F;
					});
				})
				.show(14, s -> s.sound("voyage.force_leap", PLATE, 1.0F, 0.8F))
				.show(20, s -> s.sound("voyage.pillar_sink", PLATE, 1.6F, 0.6F))
				.show(21, s -> s.shake(1.0, 20))
				.at(22, s -> s.effect("dust", PLATE, 4.0))
				.shot(112, Point.at(686.4, 17.7, 391.2), Point.at(685.5, 17.35, 387.4), Point.at(686.0, 17.7, 390.8), Point.at(685.4, 17.35, 387.4))
				.lit(10)
				.fov(0.8).free()
				.at(0, s -> {
					Actor jorin = s.actor("jorin");
					jorin.endRide();
					jorin.at(Where.map(684.7, 16.0, 387.4, -90.0F));
					jorin.act("handhold");
				})
				.at(38, s -> s.actor("jorin").act("listen"))
				.show(34, s -> s.sound("voyage.stone_wrong", GAP, 1.0F, 0.8F))
				.say(48, NAMED, "m10.home.1")
				.shot(76, Point.at(683.4, 18.6, 379.4), Point.at(688.2, 18.0, 383.8), Point.at(684.2, 18.4, 379.0), Point.at(688.2, 18.0, 383.8))
				.lit(9)
				.at(6, s -> s.showNow("choir.awake", false))
				.at(18, s -> s.showNow("choir.awake", true))
				.at(44, s -> s.showNow("choir.awake", false))
				.at(52, s -> s.showNow("choir.awake", true))
				.show(4, s -> s.sound("voyage.quake", null, 0.8F, 1.0F))
				.show(4, s -> s.shake(0.9, 60))
				.at(20, s -> s.effect("debris", GAP.add(0.0, 5.0, 0.6), 2.0))
				.shot(150, Point.at(686.2, 17.6, 379.1), Point.at(687.8, 17.4, 382.5), Point.at(686.5, 17.5, 379.7), Point.at(687.8, 17.35, 382.5))
				.lit(10)
				.free().without().fov(0.82)
				.at(0, s -> {
					Actor one = s.actor(who);
					one.at(Where.map(687.7, 16.5, 382.4, 168.0F));
					one.pose(Actor.Pose.KNEEL).hold("shell").act("listen");
				})
				.show(2, s -> RingFilms.sing(s, 1))
				.say(16, who, "m10.home." + who)
				.show(90, s -> RingFilms.sing(s, 2))
				.shot(170, Point.at(Ring.X, 19.6, 350.0), Point.at(Ring.X, 18.0, 380.0), Point.at(Ring.X, 33.0, 339.0), Point.at(Ring.X, 16.5, 364.0))
				.free()
				.at(4, Endings::light)
				.at(40, Endings::dives)
				.show(4, s -> s.sound("voyage.choir_awake", new Vec3(Ring.X, 18.0, Ring.Z), 2.0F, 1.0F))
				.show(6, s -> s.sound("voyage.sea_memory", null, 1.2F, 0.9F))
				.show(40, s -> s.sound("voyage.singer_call", new Vec3(690.0, 24.0, 392.0), 2.4F, 0.9F))
				.fadeOut(34);
	}


	/** Lanterns along a quay, counted by somebody who once stopped at nine. */
	private static Film dawnHome(boolean elin, boolean lit) {
		Film film = Film.of("m10.dawn.home" + (elin ? ".elin" : ".wenna") + (lit ? ".lit" : ""))
				.stand(s -> aboard(-1.35, 0.0))
				.end("town.slip.foot")
				.music("music.voyage_dawn")
				.shot(170, seat(-3.5, 5.2, -13.0), Point.at(352.0, 77.0, 268.0), seat(-1.6, 2.7, -6.6), Point.at(350.0, 76.0, 267.0))
				.fadeIn(40).free()
				.at(0, s -> {
					boat(s, elin, true);
					quay(s, elin);
				})
				.show(30, s -> s.sound("voyage.gull", new Vec3(360.0, 90.0, 280.0), 1.0F, 1.0F))
				.shot(134, seat(1.9, 2.0, 2.5), seat(0.0, 1.72, 1.1), seat(1.7, 2.0, 2.3), seat(0.0, 1.75, 1.1))
				.free().fov(0.8)
				.at(0, s -> s.actor("jorin").act(""))
				.say(24, NAMED, "m10.home.2")
				.say(76, NAMED, "m10.home.3");

		if (lit) {
			film.shot(120, seat(0.9, 2.0, 0.2), Point.at(344.5, 94.0, 264.5), seat(0.8, 2.0, 0.5), Point.at(344.5, 94.0, 264.5))
					.fov(0.62, 0.5)
					.at(20, s -> s.effect("glow", new Vec3(344.5, 96.0, 264.5), 4.0))
					.shot(96, seat(0.86, 1.98, 2.9), seat(0.06, 1.72, 1.0), seat(0.74, 1.96, 2.7), seat(0.06, 1.74, 1.0))
					.free().fov(0.72)
					.say(16, NAMED, "m10.home.4");
		} else {
			film.shot(98, seat(0.9, 2.0, 0.2), Point.at(344.5, 94.0, 264.5), seat(0.8, 2.0, 0.5), Point.at(344.5, 94.0, 264.5))
					.fov(0.62, 0.55)
					.say(20, NAMED, "m10.home.5")
					.shot(138, Point.at(340.0, 90.6, 268.4), Point.at(343.6, 90.2, 264.6), Point.at(339.6, 91.2, 268.8), Point.at(344.0, 92.4, 264.6))
					.at(0, s -> s.actor("dax").act("repair"))
					.radio(10, "dax", "m10.home.6")
					.show(58, s -> s.sound("voyage.lamp_on", new Vec3(344.5, 94.0, 264.5), 1.6F, 0.9F))
					.at(60, s -> {
						s.show("town.quay.lamp.lit", true);
						s.actor("dax").act("lookout");
						s.effect("glow", new Vec3(344.5, 96.0, 264.5), 4.0);
					})
					.radio(84, "dax", "m10.home.7")
					.shot(110, seat(0.86, 1.98, 2.9), seat(0.06, 1.72, 1.0), seat(0.74, 1.96, 2.7), seat(0.06, 1.74, 1.0))
					.free().fov(0.72)
					.say(24, NAMED, "m10.home.4");
		}

		// Two on a bench, a hand's breadth apart, and nobody knows how to begin.
		return film.shot(210, Point.at(338.6, 87.5, 262.7), Point.at(341.7, 87.2, 265.5), Point.at(336.0, 88.7, 260.0), Point.at(342.0, 88.2, 265.6))
				.fadeIn(16).without().free().fov(0.8, 0.86)
				.at(0, s -> {
					s.dismiss("elin");
					s.dismiss("dax");
					Actor mother = s.cast("wenna", Where.map(342.18, 86.0, 265.95, 90.0F));
					mother.at(Where.map(342.18, 86.0, 265.95, 90.0F));
					mother.pose(Actor.Pose.SIT).act("listen");
					Actor jorin = s.actor("jorin");
					jorin.at(Where.map(342.18, 86.0, 264.8, 90.0F));
					jorin.pose(Actor.Pose.SIT).act("");
				})
				.at(80, s -> s.actor("wenna").act("handhold"))
				.show(20, s -> s.sound("voyage.bell", new Vec3(320.0, 100.0, 250.0), 1.0F, 1.0F))
				.fadeOut(40);
	}

	// --- He stays ----------------------------------------------------------------------------------------------------

	/** He goes to where the stone is missing, and he knows the song to its end. */
	private static Film stays(boolean elin) {
		String who = elin ? "elin" : "wenna";
		return below("quay", elin)
				.stand(s -> ASIDE)
				.music("none")
				.shot(98, Point.at(686.6, 17.8, 391.0), Point.at(685.5, 17.35, 387.4), Point.at(686.1, 17.75, 390.7), Point.at(685.4, 17.35, 387.4))
				.lit(10)
				.fov(0.82).free()
				.at(0, s -> {
					Actor jorin = s.actor("jorin");
					jorin.at(Where.map(684.6, 16.0, 387.4, -90.0F));
					jorin.act("");
				})
				.show(0, s -> s.sound("voyage.force_leap", PLATE, 0.8F, 0.8F))
				.say(22, NAMED, "m10.quay.1")
				.at(76, s -> s.walk(s.actor("jorin"), new Where(Where.PLANET, STEP, 0.0F), 3.2, null))
				.shot(110, Point.at(685.0, 18.3, 379.8), Point.at(687.9, 18.0, 382.6), Point.at(685.6, 18.1, 379.7), Point.at(687.9, 18.05, 382.6))
				.lit(10)
				.fov(0.84)
				.at(0, s -> {
					Actor jorin = s.actor("jorin");
					jorin.stop();
					jorin.at(new Where(Where.PLANET, STEP, 180.0F));
					jorin.pose(Actor.Pose.STAND).act("push");
				})
				.at(10, s -> s.showNow("choir.awake", false))
				.at(18, s -> s.showNow("choir.awake", true))
				.show(16, s -> s.sound("voyage.choir_awake", GAP, 1.2F, 0.8F))
				.show(16, s -> s.shake(0.8, 30))
				.say(40, NAMED, "m10.quay.2")
				.shot(124, Point.at(690.6, 17.9, 339.2), Point.at(690.0, 17.5, 345.4), Point.at(690.6, 17.9, 337.2), Point.at(690.4, 17.7, 341.0))
				.free().without()
				.at(0, s -> {
					s.music("music.voyage_lullaby");
					Actor one = s.actor(who);
					one.at(Where.map(690.0, 16.0, 347.0, 180.0F));
					one.pose(Actor.Pose.STAND).act("");
					s.walk(one, Where.map(690.2, 17.0, 340.8, 180.0F), 2.2, () -> {
						one.yaw = 0.0F;
						one.act("listen");
					});
				})
				.show(30, s -> s.sound("voyage.lullaby_hum", GAP, 1.6F, 0.76F))
				.say(64, who, "m10.quay." + who)
				.shot(110, Point.at(689.4, 17.5, 378.6), Point.at(687.9, 18.1, 382.4), Point.at(689.0, 17.8, 379.4), Point.at(687.9, 18.15, 382.4))
				.lit(10)
				.fov(0.74)
				.at(0, s -> s.actor("jorin").act("sing"))
				.at(0, s -> {
					// They come and sit down with him, the small ones in front.
					for (int i = 0; i < 9; i++) {
						Actor kid = Ring.echo(s, "sits." + i, "echo:child:" + (i * 5 + 2), new Where(Where.PLANET, Ring.at(-9.6 + (i - 4) * 6.4, 18.6 - i % 2 * 1.3, 0.0), 0.0F), 0.8F);
						kid.pose(Actor.Pose.GROUND);
						kid.lookAt(GAP.add(0.0, 1.5, 0.0), 180.0F, true);
					}
				})
				.shot(196, Point.at(686.4, 20.6, 368.6), Point.at(687.9, 18.2, 382.0), Point.at(700.0, 34.0, 344.0), Point.at(Ring.X, 18.0, 372.0))
				.free().ease(Film.Ease.IN)
				.at(20, Endings::light)
				.at(60, Endings::dives)
				.show(20, s -> s.sound("voyage.choir_awake", new Vec3(Ring.X, 18.0, Ring.Z), 1.8F, 1.0F))
				.show(64, s -> s.sound("voyage.singer_call", new Vec3(690.0, 24.0, 392.0), 2.2F, 0.85F))
				.show(110, s -> s.sound("voyage.lullaby_hum", GAP, 1.8F, 0.76F))
				.white().fadeOut(50);
	}

	/** Something lies there in the morning, exactly where somebody once stood. */
	private static Film dawnStays(boolean elin) {
		return Film.of("m10.dawn.quay" + (elin ? ".elin" : ".wenna"))
				.stand(s -> aboard(-1.35, 0.0))
				.end("town.slip.foot")
				.music("music.voyage_dawn")
				.shot(170, seat(-3.5, 5.2, -13.0), Point.at(352.0, 77.0, 268.0), seat(-1.6, 2.7, -6.6), Point.at(350.0, 76.0, 267.0))
				.fadeIn(40).free()
				.at(0, s -> {
					boat(s, elin, false);
					quay(s, elin);
					helmet(s, Where.map(347.5, 86.0, 263.2, -60.0F));
					s.actor("sefa").at(Where.map(346.5, 86.0, 267.6, -110.0F));
				})
				.show(30, s -> s.sound("voyage.gull", new Vec3(360.0, 90.0, 280.0), 1.0F, 1.0F))
				.shot(120, Point.at(349.9, 86.9, 264.8), Point.at(347.5, 86.4, 263.2), Point.at(349.0, 86.55, 264.1), Point.at(347.5, 86.28, 263.2))
				.fov(0.8, 0.72).without().free()
				.show(10, s -> s.sound("voyage.sea_memory", new Vec3(350.0, 84.0, 264.0), 0.9F, 1.0F))
				.radio(46, "dax", "m10.quay.3")
				.shot(150, Point.at(349.4, 86.8, 265.6), Point.at(346.9, 86.9, 263.4), Point.at(349.9, 86.9, 266.1), Point.at(346.9, 87.0, 263.4))
				.fov(0.82).without().free()
				.at(0, s -> {
					Actor wenna = s.cast("wenna", Where.map(347.3, 86.0, 262.2, -20.0F));
					wenna.at(Where.map(347.3, 86.0, 262.2, -20.0F));
					wenna.pose(Actor.Pose.KNEEL).act("listen");
				})
				.say(40, "wenna", "m10.quay.4")
				.shot(170, Point.at(334.0, 90.0, 258.0), Point.at(348.0, 87.0, 264.0), Point.at(331.0, 94.0, 254.0), Point.at(350.0, 88.0, 266.0))
				.free().without()
				.show(20, s -> s.sound("voyage.bell_extra", new Vec3(320.0, 100.0, 250.0), 1.0F, 1.0F))
				.fadeOut(44);
	}

	// --- Into the deep ----------------------------------------------------------------------------------------------------

	/** One step back. It takes him so gently that no wave runs. */
	private static Film deep(boolean elin) {
		String who = elin ? "elin" : "wenna";
		return below("deep", elin)
				.music("none")
				.shot(84, Point.at(686.6, 18.5, 386.2), Point.at(683.9, 15.0, 391.4), Point.at(686.3, 18.4, 386.5), Point.at(683.9, 14.6, 391.8))
				.lit(10)
				.fov(0.86).free()
				.at(0, s -> s.actor("jorin").act("nod"))
				.at(40, s -> s.walk(s.actor("jorin"), Where.map(683.6, 13.0, 393.8, 200.0F), 1.0, null))
				.show(30, s -> s.sound("voyage.breath", PLATE, 1.0F, 0.8F))
				// Its head lies there like a step of the stairs. He walks up between the horns and turns round once more.
				.shot(136, Point.at(677.0, 18.6, 387.0), Point.at(684.4, 14.6, 397.0), Point.at(677.6, 18.2, 388.0), Point.at(685.0, 16.0, 400.0))
				.lit(9)
				.free()
				.at(0, s -> {
					RingFilms.rests(s);
					Actor jorin = s.actor("jorin");
					Vec3 brow = RingFilms.BROW;
					jorin.stop();
					// (On its head: that carries him.)
					jorin.pose(Actor.Pose.STAND).act("").close("singer");
					jorin.ride(Track.from(683.6, 13.0, 393.8).to(26, 684.2, 13.0, 396.4).to(24, 684.7, 13.9, 398.8).to(26, brow.x, brow.y, brow.z), () -> {
						jorin.yaw = 180.0F;
						jorin.headYaw = 180.0F;
						jorin.pitch = 0.0F;
						jorin.act("nod");
					});
				})
				.show(84, s -> s.sound("voyage.breath", RingFilms.BROW, 1.4F, 0.8F))
				// It takes him so gently that no wave runs.
				.shot(176, Point.at(685.0, 17.3, 388.6), Point.at(685.0, 16.6, 401.0), Point.at(685.0, 18.0, 387.0), Point.at(685.0, 8.0, 402.0))
				.lit(9)
				.free().without().fov(0.8)
				.at(12, s -> {
					Vec3 brow = RingFilms.BROW;
					Vec3 at = RingFilms.REST;
					s.actor("singer").ride(Track.from(at.x, at.y, at.z).to(130, at.x, at.y - 13.0, at.z + 1.0).to(34, at.x, at.y - 26.0, at.z + 2.0).tilt(-8.0, -8.0), () -> s.dismiss("singer"));
					Actor jorin = s.actor("jorin");
					jorin.ride(Track.from(brow.x, brow.y, brow.z).to(130, brow.x, brow.y - 13.0, brow.z + 1.0).to(34, brow.x, brow.y - 26.0, brow.z + 2.0).tilt(0.0, 0.0), () -> s.dismiss("jorin"));
				})
				.show(16, s -> s.sound("voyage.sea_memory", new Vec3(685.0, 6.0, 399.0), 1.6F, 0.7F))
				.show(150, s -> s.sound("voyage.singer_deep", new Vec3(690.0, 0.0, 400.0), 2.4F, 0.7F))
				// Three seconds of nothing.
				.shot(70, Point.at(690.0, 26.0, 398.0), Point.at(690.0, 5.0, 398.2), Point.at(690.0, 24.0, 398.0), Point.at(690.0, 5.0, 398.2))
				.free().grey(0.3)
				.shot(150, Point.at(685.6, 18.1, 379.2), Point.at(688.1, 17.4, 382.6), Point.at(685.9, 18.0, 379.6), Point.at(688.1, 17.5, 382.6))
				.lit(9)
				.fov(0.8).free()
				.at(16, s -> {
					// Where the stone is missing stands one more of them; eleven, with one lamp's glass at his belt.
					Actor kid = Ring.echo(s, "m10.last", "echo:child:28", new Where(Where.PLANET, STEP.add(0.2, 0.0, 0.25), 180.0F), 1.0F);
					kid.hold("lantern");
				})
				.show(16, s -> s.sound("voyage.force_echo", GAP, 1.2F, 0.9F))
				.at(40, s -> s.showNow("choir.awake", false))
				.at(48, s -> s.showNow("choir.awake", true))
				.show(48, s -> s.sound("voyage.choir_awake", GAP, 1.6F, 1.0F))
				.show(70, s -> s.sound("voyage.lullaby_hum", GAP, 1.0F, 1.2F))
				.at(100, s -> s.actor("m10.last").act("sing"))
				.shot(120, Point.by(who, 0.7, 1.4, 2.4), Point.by(who, 0.0, 1.25, 0.0), Point.by(who, 0.4, 1.4, 2.2), Point.by(who, 0.0, 1.28, 0.0))
				.lit(10)
				.fov(0.84)
				.say(16, who, "m10.deep." + who)
				.shot(180, Point.at(Ring.X, 22.0, 350.0), Point.at(Ring.X, 18.0, 378.0), Point.at(Ring.X, 38.0, 336.0), Point.at(Ring.X, 15.0, 376.0))
				.free()
				.at(6, s -> {
					s.music("music.voyage_lullaby");
					light(s);
				})
				.white().fadeOut(50);
	}

	/** Far out it breaks the water against the sun, and there is an ending to it. */
	private static Film dawnDeep(boolean elin) {
		return Film.of("m10.dawn.deep" + (elin ? ".elin" : ".wenna"))
				.stand(s -> aboard(-1.35, 0.0))
				.end("town.slip.foot")
				.music("none")
				.shot(150, Point.at(367.6, 72.4, 298.6), Point.at(376.0, 67.4, 284.0), Point.at(369.4, 69.6, 294.6), Point.at(375.6, 67.2, 283.8))
				.fadeIn(40).free()
				.at(0, s -> {
					boat(s, elin, false);
					quay(s, elin);
				})
				.show(90, s -> s.sound("voyage.singer_call", new Vec3(440.0, 70.0, 300.0), 2.0F, 0.9F))
				.shot(116, seat(-1.9, 1.95, 2.9), seat(-0.1, 1.6, 0.8), seat(-1.7, 1.95, 2.7), seat(-0.1, 1.62, 0.8))
				.fov(0.84).free()
				.at(0, s -> s.actor("kestrel").act("listen"))
				.say(12, "kestrel", "m10.deep.1")
				// Between two rocks, against the sun, and it takes its time.
				.shot(214, Point.at(462.0, 71.0, 290.0), Point.at(532.0, 71.0, 294.0), Point.at(464.0, 70.4, 291.0), Point.at(532.0, 73.0, 293.0))
				.free().without().fov(0.78, 0.7)
				.at(0, s -> {
					s.music("music.voyage_dawn");
					double fog = Crossing.fog();
					Actor singer = s.cast("m10.far", "singer", Where.map(534.0, fog - 36.0, 344.0, 180.0F));
					singer.attentive = false;
					singer.safe = true;
					singer.act("sing");
					singer.ride(Track.from(534.0, fog - 36.0, 344.0).to(52, 531.0, fog - 6.0, 317.0).to(58, 528.0, fog + 7.0, 296.0).to(58, 526.0, fog - 6.0, 274.0).to(50, 524.0, fog - 36.0, 250.0), () -> s.dismiss("m10.far"));
				})
				.at(40, s -> s.effect("spray", new Vec3(530.0, Crossing.fog(), 306.0), 12.0))
				.at(56, s -> s.effect("splash", new Vec3(530.0, Crossing.fog(), 310.0), 12.0))
				.at(142, s -> s.effect("spray", new Vec3(526.0, Crossing.fog(), 260.0), 12.0))
				.at(156, s -> s.effect("splash", new Vec3(526.0, Crossing.fog(), 264.0), 14.0))
				.show(40, s -> s.sound("voyage.geyser", new Vec3(480.0, 68.0, 294.0), 2.0F, 0.6F))
				.show(74, s -> s.sound("voyage.singer_call", new Vec3(476.0, 74.0, 292.0), 2.4F, 0.78F))
				.show(150, s -> s.sound("voyage.quake", new Vec3(476.0, 68.0, 290.0), 1.6F, 0.6F))
				.say(120, elin ? "elin" : "wenna", "m10.deep.2")
				.shot(150, seat(-1.6, 2.7, -6.6), Point.at(350.0, 76.0, 267.0), seat(-4.0, 6.4, -14.0), Point.at(352.0, 77.0, 268.0))
				.free()
				.say(16, "kestrel", "m10.deep.3")
				.fadeOut(44);
	}

	// --- The boat and the quay in the first light ------------------------------------------------------------------------------------

	/** The boat heads for the great lamp. */
	private static final float HEADS = 122.0F;

	private static Where aboard(double ahead, double left) {
		return new Where(Where.PLANET, step(left, 0.34, ahead), HEADS);
	}

	private static Vec3 step(double left, double up, double ahead) {
		double rad = Math.toRadians(HEADS);
		double fx = -Math.sin(rad);
		double fz = Math.cos(rad);
		return new Vec3(BOAT.x + fx * ahead + fz * left, Crossing.fog() + up, BOAT.z + fz * ahead - fx * left);
	}

	/** A point that goes with the boat. */
	private static Point seat(double left, double up, double ahead) {
		return Point.at(step(left, up, ahead));
	}

	private static void boat(VoyageSession s, boolean elin, boolean jorin) {
		Quay.boat(s, "m10.home", new Vec3(BOAT.x, Crossing.fog(), BOAT.z), HEADS);

		if (jorin) {
			Actor him = s.cast("jorin", "jorin:bare", aboard(1.2, 0.0));
			him.look = "jorin:bare";
			him.named("who.jorin.named").pose(Actor.Pose.STAND).hold("").act("lookout");
			him.attentive = false;
			him.close("m10.home");
		} else {
			Actor kestrel = s.cast("kestrel", aboard(1.2, 0.05));
			kestrel.pose(Actor.Pose.STAND).hold("").act("lookout");
			kestrel.attentive = false;
			kestrel.close("m10.home");
		}

		Actor who = s.cast(elin ? "elin" : "wenna", aboard(0.3, 0.0));
		who.at(new Where(Where.PLANET, step(0.0, 0.42, 0.25), HEADS));
		who.pose(Actor.Pose.SIT).act("listen");
		who.attentive = false;
		who.close("m10.home");
	}

	/** Who has stood there all night. */
	private static void quay(VoyageSession s, boolean elin) {
		if (s.has("c2.lamp.lit")) {
			s.show("town.quay.lamp.lit", true);
		}

		s.cast("dax", Where.map(343.65, 88.0, 264.5, -90.0F)).act("lookout");
		s.cast("sefa", Where.map(347.5, 86.0, 261.7, -90.0F)).hold("book");

		if (elin) {
			s.cast("wenna", Where.map(347.8, 86.0, 266.0, -90.0F)).act("listen");
		} else {
			s.cast("elin", Where.map(347.8, 86.0, 266.0, -90.0F)).act("wave");
		}
	}

	/** His helmet, and nobody in it. */
	static Actor helmet(VoyageSession s, Where where) {
		Actor helmet = s.cast("m10.helmet", "jorin:helmet", new Where(where.place(), where.at().subtract(0.0, 1.36, 0.0), where.yaw()));
		helmet.name = "";
		helmet.attentive = false;
		helmet.safe = true;
		return helmet;
	}
}
