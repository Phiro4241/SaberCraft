package com.phiro.sabercraft.voyage.quest.m10;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Blades;
import com.phiro.sabercraft.voyage.fight.Fx;
import com.phiro.sabercraft.voyage.quest.Sit;
import com.phiro.sabercraft.voyage.quest.m9.Dusk;

/** Phase 34: the films from the lift down to the last stroke; how it ends is in {@link Endings}. */
public final class RingFilms {
	/** Where its body stands in the deep once it has risen, its head over the edge. */
	static final Vec3 UP = new Vec3(690.0, 22.0, 416.0);
	/** Where its middle is while its head lies beside the plate behind the gap; one can stand between its horns ({@link #BROW}). */
	static final Vec3 REST = new Vec3(685.0, 9.0, 421.0);
	static final Vec3 BROW = new Vec3(685.0, 14.6, 401.0);
	private static final double X = Ring.X;
	private static final double Z = Ring.Z;
	/** Where the player stands when each of these is over: they go there with the cut to its last shot, which does not show them. */
	/** Where the two blades touch. */
	private static final Vec3 MET = new Vec3(X, 17.65, 360.5);
	/** The tick of the blow that breaks the helmet, where, and where the piece of it comes to lie. */
	private static final int BREAKS = 10 + Sit.PUNCH_LANDS;
	private static final Vec3 FACE = new Vec3(690.4, 17.6, 361.0);
	private static final Vec3 PIECE = new Vec3(689.6, 16.0, 360.7);
	private static final Vec3 DROP = Ring.DROPPED;
	private static final Where SEATED = Where.map(X, 16.0, 357.7, 0.0F);
	private static final Where HUSHED = Where.map(X, 16.0, 357.4, 0.0F);
	private static final Where SHELLED = Where.map(X, 16.0, 355.6, 0.0F);
	private static final Where RISEN = Where.map(X, 16.0, 356.0, 0.0F);
	private static final Where FALLEN = Where.map(684.6, 16.0, 387.4, 25.0F);

	private RingFilms() {
	}

	public static List<Film> all() {
		List<Film> all = new ArrayList<>();

		for (int i = 0; i < 4; i++) {
			all.add(down((i & 1) != 0, (i & 2) != 0));
		}

		all.add(mother());
		all.add(awake(true));
		all.add(awake(false));
		all.add(hush());
		all.add(shell());
		all.add(rise());
		all.add(fall());
		return all;
	}

	// --- Down ------------------------------------------------------------------------------------------------

	/** Which of its versions fits: those who did not come say nothing. */
	static String down(VoyageSession s) {
		return "m10.down" + (Dusk.here(s, "tamsin") ? ".t" : "") + (Quay.haleRides(s) ? ".h" : "");
	}

	/** The boats lie at the mast; a cage goes down through the fog; four people take up their places as if nothing were the matter. */
	private static Film down(boolean tamsin, boolean hale) {
		double fog = Crossing.fog();
		Film film = Film.of("m10.down" + (tamsin ? ".t" : "") + (hale ? ".h" : ""))
				.stand(s -> Below.FOOT)
				.end(s -> Below.FOOT)
				.music("music.voyage_trench")
				.shot(104, Point.at(622.0, fog + 5.4, 293.0), Point.at(640.0, fog + 0.6, 306.0), Point.at(625.0, fog + 4.2, 291.0), Point.at(641.0, fog - 0.4, 306.0))
				.fadeIn(16).free().without()
				.at(0, s -> {
					for (int i = 0; i < 4; i++) {
						Quay.boat(s, "moored." + i, new Vec3(637.4 - i % 2 * 4.6, fog, 298.0 + i * 5.2), -70.0F - i * 13.0F);
						Actor one = s.cast("moored." + i + ".a", i % 2 == 0 ? "fisher:" + (4 + i) : "woman:" + (7 + i), Where.map(637.4 - i % 2 * 4.6, fog + 0.34, 298.0 + i * 5.2, -80.0F));
						one.act("lookout");
						one.attentive = false;

						if (i == 1) {
							one.hold("lantern");
						}
					}
				})
				.show(4, s -> s.sound("voyage.fog_wind", null, 0.8F, 0.9F))
				.show(20, s -> s.sound("voyage.bell_low", new Vec3(640.0, fog, 306.0), 0.7F, 0.7F))
				.shot(118, Point.at(662.4, 23.4, 303.0), Point.at(652.4, 34.0, 308.2), Point.at(661.4, 22.8, 303.6), Point.at(652.4, 22.8, 308.0))
				.without().free().ease(Film.Ease.OUT)
				.at(0, s -> cage(s, tamsin, hale))
				.show(0, s -> s.sound("voyage.lift_loop", new Vec3(652.0, 30.0, 308.0), 1.0F, 0.9F))
				.show(108, s -> s.sound("voyage.lift_stop", new Vec3(652.0, 21.0, 308.0), 1.0F, 1.0F))
				.shot(104, Point.by("kestrel", 0.55, 1.5, 1.75), Point.by("kestrel", 0.05, 1.42, 0.0), Point.by("kestrel", 0.35, 1.52, 1.55), Point.by("kestrel", 0.05, 1.46, 0.0))
				.fov(0.9).free()
				.at(0, s -> {
					s.dismiss("m10.lift");
					Below.holders(s, true);
				})
				.at(0, s -> {
					Actor kestrel = s.actor("kestrel");
					kestrel.act("");
					kestrel.lookAt(s.eye(), 60.0F, false);
				})
				.say(8, "kestrel", "m10.lift.kestrel");

		if (tamsin) {
			film.shot(66, Point.by("tamsin", -0.7, 1.35, 1.9), Point.by("tamsin", 0.0, 1.25, 0.0), Point.by("tamsin", -0.5, 1.4, 1.75), Point.by("tamsin", 0.0, 1.3, 0.0))
					.fov(0.84)
					.at(0, s -> s.actor("tamsin").act("repair"))
					.at(28, s -> s.actor("tamsin").act("nod"))
					.say(26, "tamsin", "m10.lift.tamsin");
		}

		if (hale) {
			film.shot(112, Point.by("hale", 0.9, 1.0, 1.9), Point.by("hale", 0.0, 0.82, 0.0), Point.by("hale", 0.5, 1.0, 1.75), Point.by("hale", 0.0, 0.86, 0.0))
					.fov(0.82)
					.at(0, s -> s.actor("hale").act("warm"))
					.say(12, "hale", "m10.lift.hale");
		}

		return film.shot(56, Point.by("rorrak", 0.6, 2.0, 2.3), Point.by("rorrak", 0.0, 1.85, 0.0))
				.fov(0.86)
				.at(4, s -> s.actor("rorrak").act("wave"))
				.say(4, "rorrak", "m10.lift.rorrak")
				.shot(84, Point.at(656.2, 23.4, 307.6), Point.at(661.0, 22.4, 306.0), Point.at(657.0, 23.1, 307.2), Point.at(668.0, 22.8, 305.4))
				.free();
	}

	/** Those who came along, on their way down. */
	private static void cage(VoyageSession s, boolean tamsin, boolean hale) {
		String[] keys = {"kestrel", "rorrak", tamsin ? "tamsin" : "", hale ? "hale" : ""};
		double[][] at = {{0.8, -0.8}, {-0.8, 0.5}, {0.7, 0.9}, {-0.7, -0.9}};
		Actor lift = s.cast("m10.lift", "lift", Where.map(652.0, 44.0, 308.0, 90.0F));
		lift.state = com.phiro.sabercraft.voyage.vehicle.Craft.wheel(com.phiro.sabercraft.planet.area.trench.Descent.WHEEL);
		lift.ride(Track.from(652.0, 44.0, 308.0).to(104, 652.0, 21.0, 308.0).level(), null);

		for (int i = 0; i < 4; i++) {
			if (!keys[i].isEmpty()) {
				Actor one = s.cast(keys[i], Where.map(652.0 + at[i][0], 44.1, 308.0 + at[i][1], -90.0F));
				one.pose(Actor.Pose.STAND).act("");
				one.yaw = -80.0F;
				one.ride(Track.from(one.x, 44.1, one.z).to(104, one.x, 21.1, one.z).level(), null);
			}
		}
	}

	/** She comes, everybody stands still, she looks; then there is a gate where there was a wall. */
	private static Film mother() {
		return Film.of("m10.mother")
				.stand(s -> Where.map(689.6, 21.0, 309.4, 90.0F))
				.end(s -> Where.map(660.6, 21.0, 311.4, 18.0F))
				.music("none")
				.shot(92, Point.at(685.6, 23.0, 305.2), Point.at(690.6, 22.6, 312.8), Point.at(686.4, 22.7, 304.6), Point.at(690.6, 22.4, 311.0))
				.radio(8, "kestrel", "m10.gate.shut")
				.show(64, s -> s.sound("voyage.mother_step", new Vec3(676.0, 28.0, 302.0), 1.4F, 0.7F))
				.show(66, s -> s.shake(0.4, 10))
				.show(84, s -> s.sound("voyage.mother_step", new Vec3(678.0, 30.0, 304.0), 1.6F, 0.7F))
				.show(86, s -> s.shake(0.6, 10))
				.at(66, s -> {
					Actor trooper = s.actor("trooper");

					if (trooper != null) {
						// (Only the head: he sits in a narrow place.)
						trooper.lookAt(new Vec3(678.0, 34.0, 304.6), 60.0F, false);
					}
				})
				.shot(112, Point.at(688.4, 21.9, 306.9), Point.at(678.0, 27.0, 304.6), Point.at(687.6, 21.7, 306.7), Point.at(678.0, 22.4, 304.6))
				.without().free().ease(Film.Ease.OUT)
				.at(0, s -> {
					Actor mother = s.cast("mother", "crabmother", Where.map(678.0, 38.0, 304.6, -80.0F));
					mother.attentive = false;
					mother.safe = true;
					mother.act("charge");
					mother.ride(Track.from(678.0, 38.0, 304.6).rest(10).to(16, 678.0, 20.0, 304.6).level(), () -> mother.act("strike.slam"));
				})
				.show(6, s -> s.effect("debris", new Vec3(678.0, 33.0, 304.6), 2.0))
				.at(27, s -> {
					s.effect("dust", new Vec3(678.0, 20.4, 304.6), 5.0);
					s.effect("shockwave", new Vec3(678.0, 20.3, 304.6), 5.0);
				})
				.show(27, s -> s.sound("voyage.crab_slam", new Vec3(678.0, 21.0, 304.6), 1.8F, 0.6F))
				.show(27, s -> s.shake(1.8, 24))
				.at(60, s -> s.actor("mother").act(""))
				.radio(62, "kestrel", "m10.mother.1")
				.shot(118, Point.at(692.0, 22.7, 311.4), Point.at(680.0, 22.6, 306.6), Point.at(691.5, 22.8, 311.0), Point.at(681.0, 22.6, 306.8))
				.free()
				.at(0, s -> s.walk(s.actor("mother"), Where.map(682.4, 20.0, 306.6, -72.0F), 2.0, null))
				.show(16, s -> s.sound("voyage.mother_step", new Vec3(679.0, 21.0, 304.0), 1.2F, 0.8F))
				.show(40, s -> s.sound("voyage.mother_step", new Vec3(681.0, 21.0, 305.0), 1.3F, 0.8F))
				.show(64, s -> s.sound("voyage.crab_click", new Vec3(681.0, 21.0, 306.0), 1.2F, 0.5F))
				.radio(70, "kestrel", "m10.mother.2")
				.shot(112, Point.at(688.7, 22.3, 301.6), Point.at(685.4, 21.9, 307.8), Point.at(688.3, 22.2, 302.4), Point.at(685.4, 22.0, 307.8))
				.free().fov(0.94)
				.at(6, s -> s.actor("mother").act("sleep"))
				.show(10, s -> s.sound("voyage.breath", null, 0.8F, 0.6F))
				.radio(34, "kestrel", "m10.mother.3")
				.shot(70, Point.at(653.2, 23.9, 311.4), Point.at(658.6, 22.2, 317.5), Point.at(653.6, 23.7, 312.2), Point.at(658.0, 22.4, 319.2))
				.free()
				.at(0, s -> {
					Actor mother = s.actor("mother");
					mother.act("charge");
					mother.ride(Track.from(672.0, 20.0, 307.0).to(12, 665.0, 20.4, 310.0).to(14, 658.6, 21.0, 314.6).level(), () -> mother.act("strike.slam"));
				})
				.show(2, s -> s.sound("voyage.mother_roar", new Vec3(672.0, 22.0, 306.0), 1.6F, 0.9F))
				.at(27, s -> {
					s.show("choir.wall.broken", true);
					Vec3 at = new Vec3(657.6, 23.0, 319.6);
					s.effect("blast", at, 3.4);
					s.effect("debris", at, 4.0);
					s.effect("dust", at.subtract(0.0, 1.6, 0.0), 5.0);
				})
				.show(27, s -> s.sound("voyage.crab_slam", new Vec3(658.0, 22.0, 319.0), 2.0F, 0.55F))
				.show(28, s -> s.sound("voyage.quake", null, 0.8F, 1.0F))
				.show(27, s -> s.shake(2.4, 34))
				.shot(86, Point.at(655.0, 23.3, 312.4), Point.at(657.6, 22.6, 321.0), Point.at(656.8, 22.7, 316.0), Point.at(658.2, 22.4, 323.0))
				.free().without()
				.at(0, s -> {
					Actor mother = s.actor("mother");
					mother.endRide();
					mother.act("");
					mother.at(Where.map(669.0, 19.6, 308.6, -90.0F));
					s.walk(mother, Where.map(678.0, 20.0, 304.6, 30.0F), 2.4, null);
				})
				.at(2, s -> s.effect("dust", new Vec3(657.6, 21.0, 319.4), 4.0))
				.show(10, s -> s.sound("voyage.stone_1", new Vec3(690.0, 20.0, 350.0), 0.6F, 0.5F))
				.at(85, s -> {
					Actor mother = s.actor("mother");
					mother.stop();
					mother.at(Where.map(678.0, 20.0, 304.6, 60.0F));
				});
	}

	// --- The ring awake -------------------------------------------------------------------------------------------

	private static Film awake(boolean elin) {
		String who = elin ? "elin" : "wenna";
		return Film.of("m10.awake." + who)
				.stand("choir.way")
				.end("choir.way")
				.music("music.voyage_choir")
				.shot(130, Point.at(690.5, 25.0, 339.0), Point.at(691.0, 17.6, Z), Point.at(690.6, 18.4, 344.6), Point.at(691.0, 17.8, Z))
				.fadeIn(24).free().fov(0.9, 0.74)
				.at(0, s -> {
					for (int i = 1; i <= 5; i++) {
						s.showNow("choir.tone." + i, true);
					}

					Actor thorne = s.cast("thorne", Where.map(692.1, 16.0, Z, 90.0F));
					thorne.pose(Actor.Pose.STAND).hold("core");
					Actor jorin = s.cast("jorin", "jorin:bare", Where.map(689.6, 16.0, Z, -90.0F));
					jorin.look = "jorin:bare";
					jorin.hold("helm").act("listen");
				})
				.show(6, s -> s.sound("voyage.tone_far", new Vec3(X, 20.0, Z), 1.4F, 0.8F))
				.shot(150, Point.at(687.6, 17.35, 357.4), Point.at(691.3, 17.35, 360.6), Point.at(688.2, 17.4, 357.2), Point.at(691.3, 17.4, 360.6))
				.lit(9)
				.fov(0.86)
				.at(4, s -> s.actor("thorne").act("talk"))
				.say(6, "thorne", "m10.awake.1")
				.at(120, s -> s.actor("thorne").act(""))
				.shot(150, Point.at(692.6, 17.6, 362.3), Point.at(689.7, 17.55, 360.4), Point.at(692.2, 17.6, 362.2), Point.at(689.7, 17.6, 360.4))
				.lit(9)
				.fov(0.74)
				.at(2, s -> s.actor("jorin").act("talk"))
				.say(4, "jorin", "m10.awake.2")
				.at(126, s -> s.actor("jorin").act("listen"))
				.shot(116, Point.at(689.2, 17.55, 358.6), Point.at(692.1, 17.5, 360.6), Point.at(689.5, 17.55, 358.5), Point.at(692.1, 17.5, 360.6))
				.lit(9)
				.fov(0.72)
				.say(10, "thorne", "m10.awake.3")
				.say(78, "jorin", "m10.awake.4")
				// He puts the helmet down before he says it: he will need both hands, and his own face.
				.shot(214, Point.at(690.4, 16.7, 354.2), Point.at(690.7, 17.3, 361.0), Point.at(690.6, 17.0, 355.8), Point.at(690.8, 17.4, 361.0))
				.fov(0.9)
				.at(0, s -> s.actor("jorin").at(Where.map(689.6, 16.0, Z, -160.0F)).act("!layfloor"))
				.at(23, s -> {
					Actor helmet = s.cast(HELMET, "laid:helm", Where.map(689.76, 16.0, 360.02, -160.0F));
					helmet.radius = 0.0F;
					helmet.attentive = false;
					helmet.safe = true;
					s.actor("jorin").hold("");
				})
				.show(23, s -> s.sound("story.latch", new Vec3(689.8, 16.2, 360.0), 0.7F, 0.7F))
				.at(42, s -> s.actor("jorin").act(""))
				.at(46, s -> s.walk(s.actor("jorin"), Where.map(690.78, 16.0, Z, -90.0F), 0.9, () -> s.actor("jorin").act("talk")))
				.say(36, "jorin", "m10.awake.5")
				// One hand, held out once. He waits; she looks at it for a while.
				.shot(104, Point.at(690.5, 17.65, 358.2), Point.at(691.45, 17.25, 360.5), Point.at(690.9, 17.6, 358.4), Point.at(691.5, 17.25, 360.5))
				.lit(9)
				.fov(0.74)
				.at(0, s -> {
					Actor jorin = s.actor("jorin");
					jorin.at(Where.map(690.78, 16.0, Z, -90.0F));
					jorin.act("!askhand");
				})
				.at(20, s -> s.actor("thorne").lookAt(new Vec3(691.3, 16.9, Z), 60.0F, false))
				.at(84, s -> s.actor("thorne").lookAt(new Vec3(690.78, 17.65, Z), 60.0F, false))
				.say(4, "jorin", "m10.awake.5b")
				.shot(130, Point.at(690.35, 17.75, 358.9), Point.at(692.1, 17.4, 360.5), Point.at(690.45, 17.75, 359.0), Point.at(692.1, 17.42, 360.5))
				.lit(9)
				.fov(0.7)
				.say(6, "thorne", "m10.awake.6")
				.say(74, "jorin", "m10.awake.7")
				.shot(150, Point.at(691.4, 17.75, 358.1), Point.at(691.45, 17.2, 360.5), Point.at(691.45, 17.7, 358.4), Point.at(691.45, 17.24, 360.5))
				.lit(9)
				.fov(0.64)
				.say(6, "thorne", "m10.awake.8")
				.at(36, s -> s.actor("thorne").act("!give"))
				// (He takes it the moment she lets go.)
				.at(43, s -> s.actor("jorin").hold("core").act("!take"))
				.show(58, s -> s.sound("voyage.arc_charge", new Vec3(691.4, 17.0, 360.5), 0.7F, 1.4F))
				.at(62, s -> s.actor("thorne").hold(""))
				.at(76, s -> {
					s.actor("thorne").act("");
					s.actor("jorin").act("");
				})
				.say(90, "jorin", "m10.awake.9")
				.shot(150, Point.at(690.5, 33.0, 340.0), Point.at(690.5, 16.0, 361.0), Point.at(690.5, 29.0, 338.0), Point.at(690.5, 17.0, 362.0))
				.free()
				.at(0, s -> {
					s.walk(s.actor("thorne"), Where.of("choir.thorne.seat"), 1.6, null);
					s.actor("thorne").act("");
					s.actor("jorin").pose(Actor.Pose.KNEEL).act("");
				})
				.at(46, s -> {
					s.actor("jorin").hold("");
					s.showNow("choir.awake", true);
					s.effect("glow", new Vec3(X, 16.6, Z), 4.0);
				})
				.show(44, s -> s.sound("voyage.choir_awake", new Vec3(X, 18.0, Z), 1.8F, 1.0F))
				.show(46, s -> s.shake(0.9, 40))
				.show(47, s -> Fx.draw(s, "ring", new Vec3(X, 16.1, Z), new Vec3(X, 16.1, Z), 26.0, 40, 0xFFD88A))
				.at(100, s -> s.actor("jorin").pose(Actor.Pose.STAND))
				.shot(104, Point.by(who, 0.7, 1.0, 2.3), Point.by(who, 0.0, 0.9, 0.0), Point.by(who, 0.35, 1.0, 2.1), Point.by(who, 0.0, 0.92, 0.0))
				.fov(0.84)
				.at(0, s -> {
					Ring.sits(s);
					s.actor(who).act(elin ? "count" : "listen");
				})
				.say(16, who, "m10.awake." + who)
				.shot(84, Point.from("choir.way", 1.1, 2.0, -2.6), Point.at(X, 17.4, Z), Point.from("choir.way", 0.9, 1.9, -2.2), Point.at(X, 17.4, Z))
				.at(0, s -> {
					Actor jorin = s.actor("jorin");
					jorin.stop();
					jorin.pose(Actor.Pose.STAND).hold("helm").act("!takefloor");
					jorin.at(Where.map(X, 16.0, Z, 180.0F));
					Actor helmet = s.actor(HELMET);

					if (helmet != null) {
						helmet.at(Where.map(X, 16.0, Z - 0.46, 180.0F));
					}
				})
				// (The helmet is in his hands again.)
				.at(20, s -> s.away(HELMET))
				.at(44, s -> s.actor("jorin").act("listen"));
	}

	private static final String HELMET = "m10.helmet";

	// --- The light goes ---------------------------------------------------------------------------------------------------

	private static Film hush() {
		Film film = Film.of("m10.hush")
				.stand(s -> Where.map(X, 16.0, 359.6, 0.0F))
				.end(s -> HUSHED)
				.music("none")
				.great()
				// Blade against blade, and they really touch: both go through one point.
				.shot(88, Point.at(688.0, 17.45, 361.0), Point.at(690.5, 17.4, 360.6), Point.at(688.5, 17.5, 360.8), Point.at(690.5, 17.45, 360.6))
				.fov(0.8)
				.at(0, s -> {
					Actor jorin = s.actor("jorin");
					jorin.brain = null;
					jorin.at(Where.map(X, 16.0, 361.35, 180.0F));
					jorin.pose(Actor.Pose.STAND).hold("ringsaber").act("lock");
				})
				.at(4, s -> Blades.meet(s, MET))
				.at(42, s -> Blades.meet(s, MET.add(0.0, 0.0, -0.1)))
				.at(66, s -> Blades.meet(s, MET.add(0.0, 0.0, 0.05)))
				.shot(120, Point.at(691.9, 17.6, 359.7), Point.at(690.5, 17.6, 361.2), Point.at(691.7, 17.65, 359.8), Point.at(690.5, 17.65, 361.2))
				.fov(0.72, 0.66)
				.say(6, "jorin", "m10.hush.1")
				.at(60, s -> Blades.meet(s, MET.add(0.0, 0.0, -0.08)))
				.shot(84, Point.at(690.5, 31.0, 338.6), Point.at(X, 16.4, 361.0), Point.at(690.5, 27.6, 337.8), Point.at(X, 16.8, 361.4))
				.free().ease(Film.Ease.EVEN)
				.at(30, s -> s.showNow("choir.awake", false))
				.show(26, s -> s.sound("voyage.silence_on", null, 1.4F, 1.0F))
				.show(30, s -> s.shake(1.0, 20))
				.show(31, s -> Fx.draw(s, "ring", new Vec3(X, 16.1, 361.0), new Vec3(X, 16.1, 361.0), 24.0, 26, 0x20242C))
				.show(64, s -> s.sound("voyage.heartbeat", null, 1.0F, 0.8F))
				// The crystals in the hilts live by the same Force: both blades flicker, and go out.
				.shot(96, Point.at(688.7, 17.55, 360.3), Point.at(690.5, 17.4, 360.6), Point.at(688.9, 17.5, 360.4), Point.at(690.5, 17.35, 360.6))
				.fov(0.76).free().grey(0.15)
				.at(10, Blades::die)
				.show(10, s -> s.sound("voyage.hilt_dead", MET, 1.3F, 1.0F))
				.show(10 + Blades.DIES, s -> s.sound("voyage.hilt_dead", MET, 0.7F, 0.7F))
				.at(12 + Blades.DIES, s -> {
					Blades.part(s);
					s.actor("jorin").hold("ringstaff").act("!lower");
				})
				.say(46, "jorin", "m10.hush.dead")
				.shot(104, Point.at(686.9, 17.0, 360.0), Point.at(690.5, 16.95, 360.6), Point.at(687.4, 17.05, 360.1), Point.at(690.5, 17.0, 360.6))
				.fov(0.84).free().grey(0.2)
				.at(0, s -> s.actor("jorin").at(Where.map(X, 16.0, 361.7, 180.0F)))
				.at(8, s -> {
					Actor jorin = s.actor("jorin");
					jorin.hold("").act("");
					Actor ring = Ring.dropped(s, "ringstaff");
					ring.ride(Track.from(690.15, 17.0, 361.35).to(6, Ring.DROPPED.x, Ring.DROPPED.y, Ring.DROPPED.z).level(), null);
				})
				.show(14, s -> s.sound("voyage.ring_drop", Ring.DROPPED, 1.2F, 1.0F))
				.at(26, s -> {
					Kit.hands(s, false);
					Blades.wake(s);
				})
				.at(34, s -> s.actor("jorin").act("ready"))
				.at(44, s -> Sit.gesture(s, Sit.FISTS))
				.show(36, s -> s.sound("voyage.breath", new Vec3(X, 17.5, 361.7), 1.2F, 0.9F))
				.say(38, "jorin", "m10.hush.fists")
				.shot(100, Point.by("thorne", 0.9, 1.15, 2.7), Point.by("thorne", -0.35, 0.86, 0.0), Point.by("thorne", 0.7, 1.12, 2.4), Point.by("thorne", -0.4, 0.86, 0.0))
				.fov(0.82).grey(0.35)
				.at(0, s -> Ring.sits(s).act("listen"))
				.say(10, "thorne", "m10.hush.2")
				.at(70, s -> isa(s, 0.45F))
				.shot(196, Point.by("thorne", 0.5, 1.2, 2.5), Point.by("thorne", -0.45, 1.04, 0.0), Point.by("thorne", 0.2, 1.24, 2.3), Point.by("thorne", -0.46, 1.1, 0.0))
				.fov(0.78, 0.74).grey(0.35).free()
				.at(0, s -> isa(s, 0.85F))
				.at(0, s -> s.actor("thorne").lookAt(s.actor("m10.isa").eye(), 90.0F, false))
				.say(8, "thorne", "m10.hush.3")
				.say(62, "m10.isa", "m10.hush.4")
				.say(134, "thorne", "m10.hush.5")
				.at(140, s -> s.actor("thorne").act("handhold"))
				// Who it is that stands there: first a few of them near by, one after the other, then what they look at.
				// (A handful of them stand together for this picture; from the next on each has the place of its stone.)
				.shot(120, Point.at(705.7, 17.0, 350.3), Point.at(708.4, 16.75, 353.7), Point.at(706.3, 17.0, 350.6), Point.at(708.5, 16.75, 353.8))
				.fov(0.8).grey(0.2).free()
				.at(0, s -> {
					s.stand(HUSHED);
					s.actor("jorin").at(Where.map(X, 16.0, 363.6, 180.0F));
				})
				.at(4, s -> near(s, 0))
				.at(14, s -> near(s, 1))
				.at(24, s -> near(s, 2))
				.at(34, s -> near(s, 3))
				.at(44, s -> near(s, 4))
				.say(44, "me", "m10.hush.6");

		for (int i = 0; i < 9; i++) {
			int part = i;
			film.at(6 + i * 9, s -> {
				for (int k = 1; k <= Ring.KIDS; k++) {
					// (Those in the picture first.)
					if ((k + 1) % 9 == part) {
						Ring.kid(s, k, 0.6F);
					}
				}
			});
			film.show(6 + i * 9, s -> s.sound("voyage.force_echo", Where.of("choir.echo." + (8 + part)).at(), 0.7F, 0.8F + part * 0.05F));
		}

		film.shot(110, Point.at(689.6, 18.2, 336.9), Point.at(690.6, 16.9, 352.0), Point.at(690.0, 17.9, 337.6), Point.at(690.5, 16.9, 354.0))
				.free().grey(0.25)
				.at(0, s -> {
					for (int i = 0; i < NEAR.length; i++) {
						s.dismiss("m10.near." + i);
					}
				})
				.say(16, "jorin", "m10.hush.7");

		return film.shot(70, Point.at(687.4, 17.2, 358.4), Point.at(690.5, 17.2, 362.2), Point.at(688.0, 17.3, 357.8), Point.at(690.5, 17.2, 362.4))
				.fov(0.86).grey(0.12)
				.at(0, s -> {
					for (int k = 1; k <= Ring.KIDS; k++) {
						Ring.kid(s, k, 0.42F);
					}
				})
				.show(4, s -> s.sound("voyage.breath", new Vec3(X, 17.5, 363.6), 1.4F, 0.9F))
				.show(40, s -> s.sound("voyage.breath", null, 1.2F, 1.1F))
				.at(69, s -> Sit.gesture(s, 0));
	}

	/** Where the five stand that are seen close: which child, and its place. */
	private static final double[][] NEAR = {{3, 708.3, 353.2, 100}, {5, 709.5, 353.9, 96}, {1, 707.5, 354.5, 118}, {7, 708.9, 355.0, 108}, {6, 709.6, 352.6, 88}};

	private static void near(VoyageSession s, int i) {
		double[] one = NEAR[i];
		Ring.echo(s, "m10.near." + i, "echo:child:" + (int) one[0], Where.map(one[1], 16.0, one[2], (float) one[3]), 0.85F).act("listen");
	}

	static void isa(VoyageSession s, float strong) {
		Where seat = Where.of("choir.thorne.seat");
		Actor isa = Ring.echo(s, "m10.isa", "echo:child:9", seat.step(-0.95, 0.0, 0.0), strong);
		isa.pose(Actor.Pose.SIT);
		isa.yaw = seat.yaw() + 24.0F;
	}

	/** On the ground; a shell rolls; one of them picks it up, and a whole town sings out of tune. */
	private static Film shell() {
		return Film.of("m10.shell")
				.stand(s -> Where.map(X, 16.0, 359.95, 0.0F))
				.end(s -> SHELLED)
				.music("none")
				.great()
				// The blow, and what it does, in one picture.
				.shot(62, Point.at(688.0, 17.45, 360.2), Point.at(690.5, 17.4, 360.8), Point.at(688.3, 17.5, 360.4), Point.at(690.5, 17.45, 360.9))
				.fov(0.8).grey(0.2).free()
				.at(0, s -> {
					Actor jorin = s.actor("jorin");
					jorin.brain = null;
					jorin.at(Where.map(X, 16.0, 361.35, 180.0F));
					jorin.look = "jorin:cracked";
					jorin.pose(Actor.Pose.STAND).hold("").act("ready");
					Ring.dropped(s, "ringstaff");
					Sit.gesture(s, Sit.FISTS);
				})
				.at(10, s -> Sit.gesture(s, Sit.PUNCH))
				.show(14, s -> s.sound("voyage.fist_swing", new Vec3(X, 17.5, 360.4), 1.0F, 1.0F))
				.at(BREAKS, s -> {
					Actor jorin = s.actor("jorin");
					jorin.look = "jorin:broken";
					jorin.act("stagger");
					jorin.react(3, 180.0F, s.time());
					Actor piece = s.cast("m10.piece", "laid:helmpiece", Where.map(PIECE.x, PIECE.y, PIECE.z, 70.0F));
					piece.radius = 0.0F;
					piece.ride(Track.from(690.35, 17.62, 361.0).to(4, 690.0, 17.85, 360.95).to(8, PIECE.x, PIECE.y, PIECE.z).level(), null);
				})
				.show(BREAKS, s -> {
					s.sound("voyage.fist_heavy", FACE, 1.2F, 0.9F);
					s.sound("voyage.helm_crack", FACE, 1.4F, 1.0F);
					s.effect("debris", FACE, 0.45);
					s.shake(0.7, 9);
				})
				.show(BREAKS + 12, s -> s.sound("voyage.helm_split", PIECE, 0.6F, 1.5F))
				// His hand goes to where the mask was.
				.shot(100, Point.at(689.35, 17.6, 359.75), Point.at(690.5, 17.55, 361.35), Point.at(689.45, 17.62, 359.9), Point.at(690.5, 17.6, 361.35))
				.fov(0.72, 0.66).grey(0.2).lit(7)
				.at(0, s -> s.actor("jorin").act("!feelface"))
				.show(6, s -> s.sound("voyage.breath", new Vec3(X, 17.5, 361.3), 1.2F, 0.8F))
				.say(24, "jorin", "m10.shell.0")
				.shot(124, Point.at(693.5, 16.75, 357.6), Point.at(690.6, 17.0, 359.2), Point.at(693.7, 16.7, 357.2), Point.at(690.6, 16.95, 359.0))
				.fov(0.86).grey(0.25).free()
				.at(0, s -> {
					s.actor("jorin").act("ready");
					Sit.gesture(s, Sit.FISTS);
				})
				.at(8, s -> s.actor("jorin").act("strike.punch"))
				.at(12, s -> {
					Sit.gesture(s, Sit.THROWN);
					s.pace(new Vec3(X, 16.0, 357.7), 9);
				})
				.show(12, s -> {
					s.sound("voyage.fist_heavy", new Vec3(X, 17.0, 360.0), 1.2F, 0.8F);
					s.shake(0.8, 10);
				})
				.at(22, s -> {
					Sit.gesture(s, 0);
					Sit.down(s, SEATED);
					s.actor("jorin").act("");
				})
				.show(22, s -> {
					s.sound("voyage.fist_block", new Vec3(X, 16.2, 357.7), 1.0F, 0.7F);
					s.effect("dust", new Vec3(X, 16.1, 357.7), 0.8);
				})
				// (Out of the bag at the player's side.)
				.at(26, s -> {
					Actor shell = s.cast("m10.shell", "laid:shell", Where.map(693.4, 16.0, 357.4, 60.0F));
					shell.radius = 0.0F;
					shell.ride(Track.from(690.95, 16.1, 357.6).to(26, 693.4, 16.0, 357.4).level(), null);
				})
				.show(27, s -> s.sound("voyage.salt_crunch", new Vec3(692.0, 16.0, 357.4), 0.8F, 1.5F))
				.say(40, "jorin", "m10.shell.1")
				// (He stands beside it in the picture, not behind it.)
				.shot(134, Point.at(692.9, 16.55, 355.2), Point.at(692.7, 16.45, 357.6), Point.at(693.05, 16.75, 354.95), Point.at(692.75, 16.65, 357.6))
				.fov(0.8).grey(0.2).without().free().lit(8)
				.at(0, s -> {
					// The smallest of them kneels down to it and picks it up.
					Actor kid = Ring.echo(s, "m10.kid", "echo:child:5", Where.map(693.4, 16.0, 357.75, 172.0F), 1.0F);
					kid.pose(Actor.Pose.KNEEL).act("");
				})
				.at(18, s -> {
					s.dismiss("m10.shell");
					s.actor("m10.kid").hold("shell");
				})
				.at(40, s -> s.actor("m10.kid").pose(Actor.Pose.STAND).act("listen"))
				.show(44, s -> s.sound("voyage.sea_memory", new Vec3(693.4, 17.0, 357.4), 1.0F, 1.0F))
				.say(56, "pip", "m10.shell.2")
				.show(88, s -> sing(s, 0))
				.say(98, "sefa", "m10.shell.3")
				.shot(132, Point.at(690.5, 25.0, 339.6), Point.at(X, 17.0, 360.0), Point.at(691.6, 20.0, 343.0), Point.at(X, 18.0, 360.0))
				.free().grey(0.12)
				.show(0, s -> sing(s, 1))
				.say(6, "bo", "m10.shell.4")
				.say(54, "sefa", "m10.shell.5")
				.show(60, s -> sing(s, 2))
				.at(76, s -> {
					s.showNow("choir.tone.4", true);
					s.effect("glow", Ring.at(Ring.angle(4), 16.8, 2.0), 3.0);
				})
				.show(74, s -> s.sound("voyage.stone_4", Ring.at(Ring.angle(4), 16.8, 2.0), 2.0F, 1.0F))
				.show(77, s -> Fx.draw(s, "ring", Ring.at(Ring.angle(4), 14.8, 0.1), Ring.at(Ring.angle(4), 14.8, 0.1), 14.0, 30, 0xFFD88A))
				// First the Force: what lies on the floor lifts off it, and the player gets up.
				.shot(112, Point.at(688.5, 16.7, 360.2), Point.at(690.5, 16.75, 357.7), Point.at(688.3, 16.95, 360.4), Point.at(690.5, 17.05, 357.7))
				.fov(0.8).free().lit(7)
				.show(0, s -> sing(s, 0))
				.show(4, s -> {
					s.effect("lifted", new Vec3(X, 16.1, 358.2), 2.2);
					s.sound("voyage.force_echo", new Vec3(X, 17.0, 357.7), 1.2F, 1.0F);
				})
				.show(6, s -> Fx.draw(s, "ring", new Vec3(X, 16.1, 357.7), new Vec3(X, 16.1, 357.7), 4.0, 24, 0xFFD88A))
				.show(30, s -> s.effect("lifted", new Vec3(689.8, 16.1, 358.6), 1.8))
				.say(14, "me", "m10.shell.force")
				.at(66, s -> Sit.up(s, Where.map(X, 16.0, 357.7, 0.0F)))
				// What he makes of it.
				.shot(128, Point.at(689.2, 17.6, 359.6), Point.at(690.5, 17.6, 361.35), Point.at(689.4, 17.62, 359.7), Point.at(690.5, 17.62, 361.35))
				.fov(0.7, 0.62)
				.at(6, s -> s.actor("jorin").act("listen"))
				.show(0, s -> sing(s, 0))
				.say(18, "jorin", "m10.shell.6")
				.say(96, "jorin", "m10.shell.7")
				// Then the crystals: they hear the stone too. The ring on the floor glows, and flies into his hand.
				.shot(104, Point.at(DROP.x + 1.5, 16.5, DROP.z - 1.3), Point.at(DROP.x, 16.35, DROP.z), Point.at(DROP.x + 1.3, 16.65, DROP.z - 1.2), Point.at(DROP.x - 0.1, 16.5, DROP.z))
				.fov(0.84).free()
				.at(0, s -> {
					s.stand(SHELLED);
					s.actor("jorin").act("");
				})
				.at(12, s -> Ring.dropped(s, "ringsaber").progress = 0.12F)
				.show(12, s -> {
					s.sound("voyage.crystal_wakes", DROP, 1.4F, 1.0F);
					s.effect("electric", DROP.add(0.0, 0.2, 0.0), 0.5);
				})
				.at(34, s -> Ring.dropped(s, "ringsaber").progress = 0.3F)
				.say(18, "me", "m10.shell.blade")
				.at(88, s -> {
					s.actor("jorin").act("pull");
					Ring.dropped(s, "ringsaber").ride(Track.from(DROP.x, DROP.y, DROP.z).to(10, 690.2, 17.1, 361.2).level(), null);
				})
				.show(88, s -> s.sound("voyage.force_pull", DROP, 1.0F, 1.0F))
				.shot(100, Point.at(685.6, 17.3, 357.4), Point.at(690.5, 17.2, 358.7), Point.at(685.9, 17.25, 357.0), Point.at(690.5, 17.2, 358.7))
				.fov(0.95).free()
				.at(0, s -> {
					s.dismiss(Ring.RING);
					s.dismiss("m10.piece");
					s.actor("jorin").hold("ringsaber").act("cast");
				})
				.show(0, s -> s.sound("saber.dark.ignite", new Vec3(X, 17.4, 361.4), 1.4F, 0.9F))
				.at(12, s -> {
					s.unset("tmp.fists");
					Kit.fit(s);
					Kit.hands(s, true);
				})
				.show(4, s -> s.shake(1.0, 20))
				.say(16, "jorin", "m10.shell.8")
				.at(99, s -> {
					Actor kid = s.actor("m10.kid");

					if (kid != null) {
						kid.hold("shell");
					}
				});
	}

	/** Many voices who all believe that they have the tune. */
	static void sing(VoyageSession s, int part) {
		Vec3 at = new Vec3(693.4, 17.0, 357.4);
		float[][] voices = {{0.0F, 0.98F}, {3.0F, 1.22F}, {7.0F, 0.78F}, {5.0F, 1.04F}, {11.0F, 0.9F}, {9.0F, 1.4F}};

		for (int i = 0; i < 2 + part * 2; i++) {
			float[] voice = voices[i % voices.length];
			s.after((int) voice[0] + 1, () -> s.sound("voyage.lullaby_hum", at, 0.7F, voice[1]));
		}
	}

	// --- What was down there ------------------------------------------------------------------------------------------------

	/** It has come up behind the broken edge, high over the stones, and looks down at them and sings. */
	static Actor risen(VoyageSession s) {
		s.showNow("choir.singer", true);
		Actor singer = s.cast("singer", "singer", new Where(Where.PLANET, UP, 180.0F));
		singer.attentive = false;
		singer.safe = true;
		singer.pitch = -14.0F;
		singer.headPitch = 24.0F;
		singer.act("sing");
		return singer;
	}

	/** It has laid its head beside the last plate, and listens. */
	static Actor rests(VoyageSession s) {
		Actor singer = risen(s);
		singer.at(new Where(Where.PLANET, REST, 180.0F));
		singer.pitch = -8.0F;
		singer.headPitch = 6.0F;
		singer.act("look");
		return singer;
	}

	private static Film rise() {
		return Film.of("m10.rise")
				.stand(s -> Where.map(687.9, 16.0, 366.5, 0.0F))
				.end(s -> RISEN)
				.music("none")
				.great()
				.shot(96, Point.at(690.5, 21.5, 352.0), Point.at(690.5, 15.0, 386.0), Point.at(690.5, 21.0, 356.0), Point.at(690.5, 13.0, 390.0))
				.free()
				.at(0, s -> {
					s.showNow("choir.singer", true);
					// (The one at the last stone stood on a plate that goes down now.)
					s.dismiss("m10.kid");
					Actor jorin = s.actor("jorin");
					jorin.brain = null;
					jorin.at(Where.map(693.4, 16.0, 369.5, -5.0F));
					jorin.look = "jorin:broken";
					jorin.pose(Actor.Pose.KNEEL).hold("").act("");

					for (int i = 1; i <= 5; i++) {
						s.showNow("choir.rise." + i, false);
						s.showNow("choir.half." + i, false);
						s.showNow("choir.tone." + i, true);
					}

					for (int k = 1; k <= Ring.KIDS; k++) {
						Ring.kid(s, k, 0.8F).lookAt(new Vec3(690.0, 16.0, 397.0), 180.0F, true);
					}
				})
				.show(8, s -> s.sound("voyage.singer_deep", new Vec3(690.0, 4.0, 397.0), 2.4F, 0.6F))
				.show(50, s -> s.sound("voyage.quake", null, 0.7F, 0.8F))
				// Down into the black water: first a few strings of light, then what they are strung on.
				.shot(150, Point.at(690.4, 20.4, 385.0), Point.at(690.0, 3.0, 399.0), Point.at(690.4, 19.2, 385.8), Point.at(690.0, 9.0, 402.0))
				.free().without().ease(Film.Ease.EVEN)
				.at(0, s -> {
					Actor singer = s.cast("singer", "singer", new Where(Where.PLANET, new Vec3(690.0, -40.0, 412.0), 180.0F));
					singer.attentive = false;
					singer.safe = true;
					singer.pitch = -72.0F;
					singer.headPitch = 0.0F;
					singer.act("look");
					singer.ride(Track.from(690.0, -36.0, 412.0).to(44, 690.0, -27.0, 411.5).to(66, 690.0, -17.0, 411.0).to(40, 690.0, -7.0, 411.0).tilt(-74.0, -70.0), null);
				})
				.show(30, s -> s.sound("voyage.singer_deep", new Vec3(690.0, 2.0, 398.0), 2.4F, 0.5F))
				.at(72, s -> s.effect("splash", new Vec3(690.0, 5.4, 400.0), 7.0))
				.at(84, s -> s.effect("spray", new Vec3(690.0, 7.0, 399.0), 8.0))
				.at(110, s -> s.effect("spray", new Vec3(690.0, 10.0, 399.0), 9.0))
				.show(70, s -> s.sound("voyage.geyser", new Vec3(690.0, 5.0, 397.0), 2.0F, 0.6F))
				// (One short blow as it breaks the water; the rest of its weight is in how slowly it comes.)
				.show(72, s -> s.shake(0.9, 16))
				// Two small ones on a stone floor, and between them it does not stop coming up.
				.shot(196, Point.at(690.5, 16.8, 361.0), Point.at(690.3, 19.0, 392.0), Point.at(690.5, 16.7, 363.2), Point.at(690.1, 27.0, 393.0))
				.free().fov(0.68, 0.76)
				.at(0, s -> {
					Actor singer = s.actor("singer");
					singer.ride(Track.from(690.0, -7.0, 411.0).to(70, 690.0, 11.0, 412.0).to(60, 690.0, 21.0, 414.6).to(50, UP.x, UP.y, UP.z).tilt(-70.0, -14.0), null);
				})
				.at(6, s -> s.effect("spray", new Vec3(690.0, 14.0, 393.0), 9.0))
				.at(34, s -> s.effect("spray", new Vec3(690.0, 18.0, 393.0), 9.0))
				.at(96, s -> s.actor("singer").lookAt(new Vec3(690.5, 12.0, 372.0), 60.0F, false))
				.show(40, s -> s.sound("voyage.sea_memory", null, 1.2F, 0.8F))
				.show(120, s -> s.sound("voyage.breath", new Vec3(690.0, 24.0, 392.0), 2.0F, 0.4F))
				.shot(134, Point.at(695.5, 17.0, 373.0), Point.at(693.4, 17.1, 369.4), Point.at(695.2, 17.0, 372.8), Point.at(693.4, 17.15, 369.4))
				.lit(9)
				.fov(0.74).free()
				.at(0, s -> risen(s).act("look"))
				.say(14, "jorin", "m10.rise.1")
				.say(78, "jorin", "m10.rise.2")
				// It opens its mouth; everything that can sing sings.
				.shot(190, Point.at(690.5, 20.6, 353.0), Point.at(690.0, 25.4, 392.0), Point.at(690.5, 26.0, 345.0), Point.at(690.0, 23.4, 390.0))
				.free().fov(0.6, 0.76)
				.at(10, s -> s.actor("singer").act("sing"))
				.at(24, s -> s.showNow("choir.awake", true))
				.show(12, s -> s.sound("voyage.singer_call", new Vec3(690.0, 30.0, 392.0), 3.0F, 0.8F))
				.show(24, s -> s.sound("voyage.choir_awake", new Vec3(X, 18.0, Z), 1.6F, 0.9F))
				.show(24, s -> Fx.draw(s, "ring", new Vec3(690.0, 16.2, 386.0), new Vec3(690.0, 16.2, 386.0), 40.0, 44, 0xFFD88A))
				.shot(210, Point.by("thorne", 0.6, 1.2, 2.3), Point.by("thorne", -0.4, 0.94, 0.0), Point.by("thorne", 0.9, 1.35, 3.1), Point.by("thorne", -0.4, 0.92, 0.0))
				.fov(0.8).free()
				.at(0, s -> {
					Ring.sits(s).act("listen");
					isa(s, 0.9F);
				})
				.at(56, s -> s.actor("thorne").act("sleep"))
				.at(92, s -> isa(s, 0.6F))
				.at(108, s -> isa(s, 0.35F))
				.at(124, s -> isa(s, 0.15F))
				.at(140, s -> s.dismiss("m10.isa"))
				.show(140, s -> s.sound("voyage.lamp_out", Where.of("choir.thorne.seat").at(), 0.5F, 1.2F))
				.shot(130, Point.at(691.7, 17.0, 367.5), Point.at(693.3, 17.1, 369.5), Point.at(691.3, 17.3, 367.0), Point.at(693.3, 17.4, 369.5))
				.lit(10)
				.fov(0.8).free()
				.at(0, s -> {
					s.stand(RISEN);
					Actor jorin = s.actor("jorin");
					jorin.yaw = 138.0F;
					jorin.lookAt(new Vec3(691.6, 17.8, 367.4), 60.0F, false);
				})
				.at(0, s -> s.effect("glow", new Vec3(692.0, 17.4, 367.4), 0.6))
				.say(12, "jorin", "m10.rise.3")
				.at(74, s -> {
					Actor jorin = s.actor("jorin");
					jorin.look = "jorin:bare";
					jorin.pose(Actor.Pose.STAND);
					jorin.hold("ringsaber");
				})
				.show(74, s -> s.sound("saber.dark.ignite", new Vec3(693.4, 17.4, 369.5), 1.2F, 0.8F));
	}

	// --- The last stroke ------------------------------------------------------------------------------------------------------------

	/** He is thrown over the gap onto the plate behind it; it gives way under him. */
	private static Film fall() {
		return Film.of("m10.fall")
				.stand(s -> Where.map(686.0, 16.0, 384.2, 20.0F))
				.end(s -> FALLEN)
				// (One piece from the last fight to the last talk.)
				.music("music.voyage_truth")
				.great()
				.shot(58, Point.at(692.4, 18.2, 386.4), Point.at(684.4, 16.6, 390.0), Point.at(692.0, 18.0, 387.0), Point.at(683.6, 16.6, 391.2))
				.free()
				.at(0, s -> {
					risen(s);
					Actor jorin = s.actor("jorin");
					jorin.brain = null;
					jorin.look = "jorin:bare";
					jorin.pose(Actor.Pose.STAND).hold("ringsaber").act("stagger");
					jorin.at(Where.map(685.6, 16.0, 385.6, 200.0F));
					jorin.ride(Track.from(685.6, 16.0, 385.6).to(8, 684.8, 17.9, 388.2).to(8, 683.4, 16.0, 391.4).level(), () -> {
						jorin.pose(Actor.Pose.KNEEL).act("");
						jorin.hold("");
						jorin.yaw = 200.0F;
					});
				})
				.show(0, s -> s.sound("saber.push", new Vec3(685.0, 17.0, 385.0), 1.4F, 0.7F))
				.show(16, s -> s.sound("story.saber_drop", new Vec3(683.4, 16.0, 392.0), 1.2F, 0.9F))
				.at(17, s -> s.effect("dust", new Vec3(683.4, 16.1, 391.4), 1.6))
				.shot(82, Point.at(676.8, 14.6, 386.4), Point.at(683.4, 16.0, 392.0), Point.at(677.2, 12.4, 386.6), Point.at(683.4, 13.4, 392.0))
				.free()
				.at(30, s -> {
					s.show("choir.sunk.2", true);
					s.actor("jorin").ride(Track.from(683.4, 16.0, 391.4).to(12, 683.4, 13.0, 391.4).level(), null);
					s.effect("dust", new Vec3(683.0, 15.0, 392.6), 5.0);
				})
				.show(26, s -> s.sound("voyage.pillar_sink", new Vec3(683.0, 14.0, 392.0), 2.0F, 0.7F))
				.show(28, s -> s.shake(1.1, 22))
				.shot(150, Point.at(684.9, 18.0, 386.2), Point.at(683.9, 14.2, 392.4), Point.at(684.8, 17.7, 387.0), Point.at(684.0, 14.8, 393.0))
				.lit(9)
				.fov(0.94).free().without()
				.at(0, s -> {
					s.stand(FALLEN);
					Actor singer = risen(s);
					singer.act("look");
					singer.at(Where.map(687.0, 19.0, 419.0, 180.0F));
					singer.pitch = -14.0F;
					singer.headPitch = 14.0F;
					singer.ride(Track.from(687.0, 19.0, 419.0).to(70, REST.x, REST.y + 1.0, REST.z).to(24, REST.x, REST.y, REST.z).tilt(-14.0, -8.0), () -> rests(s));
				})
				.at(24, s -> s.actor("singer").headPitch = 6.0F)
				.at(20, s -> s.actor("jorin").pose(Actor.Pose.STAND))
				.show(10, s -> s.sound("voyage.rope_creak", new Vec3(683.0, 13.0, 392.0), 1.0F, 0.5F))
				.say(40, "jorin", "m10.fall.1");
	}
}
