package com.phiro.sabercraft.voyage.quest.m10;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Fx;
import com.phiro.sabercraft.voyage.quest.m9.Dusk;

/** Phase 34: the films from the lift down to the last stroke; how it ends is in {@link Endings}. */
public final class RingFilms {
	/** Where its body stands in the deep once it has risen, its head over the edge. */
	static final Vec3 UP = new Vec3(690.0, 7.0, 407.0);
	private static final double X = Ring.X;
	private static final double Z = Ring.Z;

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
				.fov(0.86)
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
				.end(s -> Where.map(664.5, 19.0, 312.5, 25.0F))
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
						trooper.lookAt(new Vec3(678.0, 34.0, 304.6), 60.0F, true);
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
				.shot(70, Point.at(659.8, 23.5, 308.0), Point.at(661.4, 22.4, 320.5), Point.at(660.0, 23.3, 309.4), Point.at(660.8, 22.4, 320.5))
				.free()
				.at(0, s -> {
					Actor mother = s.actor("mother");
					mother.act("charge");
					mother.ride(Track.from(674.0, 20.0, 306.0).to(12, 668.0, 19.6, 309.6).to(14, 661.4, 20.0, 316.4).level(), () -> mother.act("strike.slam"));
				})
				.show(2, s -> s.sound("voyage.mother_roar", new Vec3(672.0, 22.0, 306.0), 1.6F, 0.9F))
				.at(27, s -> {
					s.show("choir.wall.broken", true);
					Vec3 at = new Vec3(658.6, 23.0, 321.0);
					s.effect("blast", at, 3.4);
					s.effect("debris", at, 4.0);
					s.effect("dust", at.subtract(0.0, 1.6, 0.0), 5.0);
				})
				.show(27, s -> s.sound("voyage.crab_slam", new Vec3(659.0, 22.0, 320.0), 2.0F, 0.55F))
				.show(28, s -> s.sound("voyage.quake", null, 0.8F, 1.0F))
				.show(27, s -> s.shake(2.4, 34))
				.shot(86, Point.at(660.2, 23.1, 311.4), Point.at(660.2, 22.4, 321.0), Point.at(660.6, 22.6, 316.2), Point.at(660.0, 22.3, 323.0))
				.free().without()
				.at(0, s -> {
					Actor mother = s.actor("mother");
					mother.endRide();
					mother.act("");
					mother.at(Where.map(669.0, 19.6, 308.6, -90.0F));
					s.walk(mother, Where.map(678.0, 20.0, 304.6, 30.0F), 2.4, null);
				})
				.at(2, s -> s.effect("dust", new Vec3(659.6, 21.0, 319.4), 4.0))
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
				.shot(130, Point.at(727.0, 30.4, 350.0), Point.at(X, 17.0, Z), Point.at(722.0, 28.4, 346.0), Point.at(X, 17.4, Z))
				.fadeIn(24).free().fov(0.95, 0.88)
				.at(0, s -> {
					for (int i = 1; i <= 5; i++) {
						s.showNow("choir.tone." + i, true);
					}

					Actor thorne = s.cast("thorne", Where.map(692.1, 16.0, Z, 90.0F));
					thorne.pose(Actor.Pose.STAND).hold("orb");
					Actor jorin = s.cast("jorin", "jorin:bare", Where.map(689.6, 16.0, Z, -90.0F));
					jorin.look = "jorin:bare";
					jorin.hold("").act("listen");
				})
				.show(6, s -> s.sound("voyage.tone_far", new Vec3(X, 20.0, Z), 1.4F, 0.8F))
				.shot(150, Point.at(687.6, 17.35, 357.4), Point.at(691.3, 17.35, 360.6), Point.at(688.2, 17.4, 357.2), Point.at(691.3, 17.4, 360.6))
				.fov(0.86)
				.at(4, s -> s.actor("thorne").act("talk"))
				.say(6, "thorne", "m10.awake.1")
				.at(120, s -> s.actor("thorne").act(""))
				.shot(150, Point.at(692.6, 17.6, 362.3), Point.at(689.7, 17.55, 360.4), Point.at(692.2, 17.6, 362.2), Point.at(689.7, 17.6, 360.4))
				.fov(0.74)
				.at(2, s -> s.actor("jorin").act("talk"))
				.say(4, "jorin", "m10.awake.2")
				.at(126, s -> s.actor("jorin").act("listen"))
				.shot(116, Point.at(689.2, 17.55, 358.6), Point.at(692.1, 17.5, 360.6), Point.at(689.5, 17.55, 358.5), Point.at(692.1, 17.5, 360.6))
				.fov(0.72)
				.say(10, "thorne", "m10.awake.3")
				.say(78, "jorin", "m10.awake.4")
				.shot(196, Point.at(690.8, 16.5, 353.4), Point.at(690.8, 17.7, 361.4), Point.at(690.8, 16.6, 355.2), Point.at(690.8, 17.7, 361.4))
				.fov(0.9)
				.at(8, s -> s.actor("jorin").act("talk"))
				.say(8, "jorin", "m10.awake.5")
				.at(60, s -> s.walk(s.actor("jorin"), Where.map(690.1, 16.0, Z, -90.0F), 0.8, null))
				.at(150, s -> s.actor("jorin").act("beckon"))
				.shot(130, Point.at(689.1, 17.55, 358.7), Point.at(692.1, 17.5, 360.6), Point.at(689.4, 17.55, 358.6), Point.at(692.1, 17.5, 360.6))
				.fov(0.7)
				.say(6, "thorne", "m10.awake.6")
				.say(70, "jorin", "m10.awake.7")
				.shot(132, Point.at(691.0, 17.5, 358.5), Point.at(691.1, 17.05, 360.5), Point.at(691.1, 17.4, 358.8), Point.at(691.0, 17.05, 360.5))
				.fov(0.62)
				.at(30, s -> {
					s.actor("thorne").hold("").act("beckon");
					s.actor("jorin").hold("orb");
				})
				.show(30, s -> s.sound("voyage.arc_charge", new Vec3(691.0, 17.0, 360.5), 0.7F, 1.4F))
				.say(8, "thorne", "m10.awake.8")
				.say(84, "jorin", "m10.awake.9")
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
					jorin.pose(Actor.Pose.STAND);
					jorin.at(Where.map(X, 16.0, Z, 180.0F));
				});
	}

	// --- The light goes ---------------------------------------------------------------------------------------------------

	private static Film hush() {
		Film film = Film.of("m10.hush")
				.stand(s -> Where.map(X, 16.0, 359.6, 0.0F))
				.end(s -> Where.map(X, 16.0, 357.4, 0.0F))
				.music("none")
				.unskippable()
				.shot(76, Point.at(687.7, 17.3, 361.0), Point.at(690.5, 17.4, 360.6), Point.at(688.1, 17.35, 360.8), Point.at(690.5, 17.45, 360.6))
				.fov(0.8)
				.at(0, s -> {
					Actor jorin = s.actor("jorin");
					jorin.brain = null;
					jorin.at(Where.map(X, 16.0, 361.6, 180.0F));
					jorin.pose(Actor.Pose.STAND).hold("ringsaber").act("block");
				})
				.show(0, s -> s.sound("story.blade_lock", new Vec3(X, 17.4, 360.6), 1.2F, 1.0F))
				.show(2, s -> s.effect("sparks", new Vec3(X, 17.4, 360.6), 0.8))
				.show(22, s -> s.effect("sparks", new Vec3(X, 17.4, 360.6), 0.8))
				.show(44, s -> s.effect("sparks", new Vec3(X, 17.4, 360.6), 0.8))
				.shot(120, Point.at(691.3, 17.75, 359.0), Point.at(690.5, 17.65, 361.6), Point.at(691.2, 17.75, 359.2), Point.at(690.5, 17.65, 361.6))
				.fov(0.72, 0.66)
				.say(6, "jorin", "m10.hush.1")
				.show(10, s -> s.effect("sparks", new Vec3(X, 17.3, 360.6), 0.6))
				.shot(104, Point.at(705.0, 29.5, 382.0), Point.at(X, 17.0, 360.5), Point.at(702.0, 27.0, 379.0), Point.at(X, 17.0, 360.5))
				.free().ease(Film.Ease.EVEN)
				.at(12, s -> s.actor("jorin").act("cast"))
				.at(30, s -> {
					s.showNow("choir.awake", false);
					s.actor("jorin").hold("ringstaff").act("");
				})
				.show(26, s -> s.sound("voyage.silence_on", null, 1.4F, 1.0F))
				.show(30, s -> s.shake(1.0, 20))
				.show(31, s -> Fx.draw(s, "ring", new Vec3(X, 16.1, 361.0), new Vec3(X, 16.1, 361.0), 24.0, 26, 0x20242C))
				.show(70, s -> s.sound("voyage.heartbeat", null, 1.0F, 0.8F))
				.shot(116, Point.by("thorne", 0.9, 1.15, 2.7), Point.by("thorne", -0.35, 0.86, 0.0), Point.by("thorne", 0.7, 1.12, 2.4), Point.by("thorne", -0.4, 0.86, 0.0))
				.fov(0.82).grey(0.35)
				.at(0, s -> Ring.sits(s).act("listen"))
				.say(10, "thorne", "m10.hush.2")
				.at(70, s -> isa(s, 0.45F))
				.shot(196, Point.by("thorne", 0.5, 1.05, 2.2), Point.by("thorne", -0.45, 0.8, 0.0), Point.by("thorne", 0.2, 1.0, 1.9), Point.by("thorne", -0.5, 0.78, 0.0))
				.fov(0.76, 0.68).grey(0.35)
				.at(0, s -> isa(s, 0.85F))
				.at(0, s -> s.actor("thorne").lookAt(s.actor("m10.isa").eye(), 90.0F, false))
				.say(8, "thorne", "m10.hush.3")
				.say(62, "m10.isa", "m10.hush.4")
				.say(134, "thorne", "m10.hush.5")
				.at(140, s -> s.actor("thorne").act("handhold"))
				.shot(130, Point.at(690.5, 23.4, 335.0), Point.at(X, 16.6, 362.0), Point.at(690.5, 21.6, 338.0), Point.at(X, 16.8, 362.0))
				.free().grey(0.25);

		for (int i = 0; i < 9; i++) {
			int part = i;
			film.at(8 + i * 11, s -> {
				for (int k = 1; k <= Ring.KIDS; k++) {
					if (k % 9 == part) {
						Ring.kid(s, k, 0.42F);
					}
				}
			});
			film.show(8 + i * 11, s -> s.sound("voyage.force_echo", Where.of("choir.echo." + (1 + part * 3)).at(), 0.7F, 0.8F + part * 0.05F));
		}

		return film.shot(110, Point.at(687.4, 17.2, 358.4), Point.at(690.5, 17.2, 362.2), Point.at(688.0, 17.3, 357.8), Point.at(690.5, 17.2, 362.4))
				.fov(0.86).grey(0.12)
				.at(0, s -> {
					Actor jorin = s.actor("jorin");
					jorin.at(Where.map(X, 16.0, 363.6, 180.0F));
					jorin.act("ready");
				})
				.show(4, s -> s.sound("voyage.breath", new Vec3(X, 17.5, 363.6), 1.4F, 0.9F))
				.show(60, s -> s.sound("voyage.breath", null, 1.2F, 1.1F));
	}

	/** Whom she waits for, on the step beside her. */
	static void isa(VoyageSession s, float strong) {
		Where seat = Where.of("choir.thorne.seat");
		Actor isa = Ring.echo(s, "m10.isa", "echo:child:9", seat.step(-0.95, 0.0, 0.0), strong);
		isa.pose(Actor.Pose.SIT);
		isa.yaw = seat.yaw() + 24.0F;
	}

	/** On the ground; a shell rolls; one of them picks it up, and a whole town sings out of tune. */
	private static Film shell() {
		return Film.of("m10.shell")
				.stand(s -> Where.map(X, 16.0, 359.0, 0.0F))
				.end(s -> Where.map(X, 16.0, 355.6, 0.0F))
				.music("none")
				.unskippable()
				.shot(128, Point.at(690.9, 16.5, 356.6), Point.at(690.5, 17.7, 361.6), Point.at(690.8, 16.6, 356.9), Point.at(690.5, 17.6, 361.6))
				.fov(0.86).grey(0.3)
				.at(0, s -> {
					Actor jorin = s.actor("jorin");
					jorin.brain = null;
					jorin.at(Where.map(X, 16.0, 361.8, 180.0F));
					jorin.look = "jorin:broken";
					jorin.pose(Actor.Pose.STAND).hold("ringstaff").act("");
				})
				.say(10, "jorin", "m10.shell.1")
				.show(4, s -> s.sound("voyage.breath", null, 1.2F, 0.8F))
				.shot(124, Point.at(694.8, 16.45, 354.6), Point.at(693.4, 16.6, 357.4), Point.at(695.0, 16.7, 354.2), Point.at(693.4, 16.9, 357.4))
				.fov(0.8).grey(0.25).without()
				.at(0, s -> {
					// It has rolled out of the bag; the smallest of them kneels down to it.
					Actor kid = Ring.echo(s, "m10.kid", "echo:child:5", Where.map(693.4, 16.0, 357.6, 160.0F), 1.0F);
					kid.pose(Actor.Pose.KNEEL).hold("shell");
				})
				.show(2, s -> s.sound("voyage.salt_crunch", new Vec3(693.4, 16.0, 357.4), 0.8F, 1.5F))
				.at(40, s -> s.actor("m10.kid").pose(Actor.Pose.STAND).act("listen"))
				.show(44, s -> s.sound("voyage.sea_memory", new Vec3(693.4, 17.0, 357.4), 1.0F, 1.0F))
				.say(56, "pip", "m10.shell.2")
				.show(88, s -> sing(s, 0))
				.say(98, "sefa", "m10.shell.3")
				.shot(132, Point.at(709.0, 25.0, 344.0), Point.at(X, 17.0, 360.0), Point.at(706.0, 23.0, 341.0), Point.at(X, 17.4, 360.0))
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
				.shot(128, Point.at(689.2, 17.7, 359.6), Point.at(690.5, 17.65, 361.8), Point.at(689.5, 17.7, 359.8), Point.at(690.5, 17.65, 361.8))
				.fov(0.7, 0.62)
				.at(6, s -> s.actor("jorin").act("listen"))
				.show(0, s -> sing(s, 0))
				.say(18, "jorin", "m10.shell.6")
				.say(96, "jorin", "m10.shell.7")
				.shot(92, Point.at(686.6, 16.9, 356.8), Point.at(690.5, 17.4, 361.4), Point.at(686.9, 17.0, 355.8), Point.at(690.5, 17.5, 361.4))
				.fov(0.95)
				.show(0, s -> s.sound("saber.ignite", null, 1.0F, 1.0F))
				.at(10, s -> s.actor("jorin").hold("ringsaber").act("cast"))
				.show(10, s -> s.sound("saber.dark.ignite", new Vec3(X, 17.4, 361.8), 1.4F, 0.9F))
				.show(12, s -> s.shake(1.2, 24))
				.say(14, "jorin", "m10.shell.8")
				.at(91, s -> {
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

	/** It stands in the deep, its head over the edge, and sings. */
	static Actor risen(VoyageSession s) {
		Actor singer = s.cast("singer", "singer", new Where(Where.PLANET, UP, 180.0F));
		singer.attentive = false;
		singer.safe = true;
		singer.pitch = -58.0F;
		singer.act("sing");
		return singer;
	}

	private static Film rise() {
		return Film.of("m10.rise")
				.stand(s -> Where.map(X, 16.0, 367.0, 0.0F))
				.end(s -> Where.map(X, 16.0, 356.0, 0.0F))
				.music("none")
				.unskippable()
				.shot(96, Point.at(690.5, 21.5, 352.0), Point.at(690.5, 15.0, 386.0), Point.at(690.5, 21.0, 356.0), Point.at(690.5, 13.0, 390.0))
				.at(0, s -> {
					Actor jorin = s.actor("jorin");
					jorin.brain = null;
					jorin.at(Where.map(693.6, 16.0, 370.0, -5.0F));
					jorin.look = "jorin:broken";
					jorin.pose(Actor.Pose.KNEEL).hold("").act("");

					for (int i = 1; i <= 5; i++) {
						s.showNow("choir.rise." + i, false);
						s.showNow("choir.tone." + i, true);
					}

					for (int k = 1; k <= Ring.KIDS; k++) {
						Ring.kid(s, k, 0.8F).lookAt(new Vec3(690.0, 16.0, 397.0), 180.0F, true);
					}
				})
				.show(8, s -> s.sound("voyage.singer_deep", new Vec3(690.0, 4.0, 397.0), 2.4F, 0.6F))
				.show(20, s -> s.shake(0.7, 80))
				.show(50, s -> s.sound("voyage.quake", null, 0.7F, 0.8F))
				.shot(96, Point.at(676.0, 21.0, 376.0), Point.at(690.0, 5.0, 398.0), Point.at(677.0, 22.4, 375.0), Point.at(690.0, 9.0, 399.0))
				.free()
				.at(0, s -> {
					Actor singer = s.cast("singer", "singer", new Where(Where.PLANET, new Vec3(690.0, -34.0, 414.0), 180.0F));
					singer.attentive = false;
					singer.safe = true;
					singer.pitch = -70.0F;
					singer.ride(Track.from(690.0, -34.0, 414.0).to(70, 690.0, -10.0, 411.0).to(60, 690.0, 8.0, 408.0).to(40, UP.x, UP.y, UP.z), null);
				})
				.at(40, s -> s.effect("splash", new Vec3(690.0, 5.4, 397.0), 6.0))
				.at(56, s -> s.effect("spray", new Vec3(690.0, 6.0, 396.0), 8.0))
				.show(38, s -> s.sound("voyage.geyser", new Vec3(690.0, 5.0, 397.0), 2.0F, 0.6F))
				.shot(150, Point.at(690.5, 17.2, 362.4), Point.at(690.5, 20.0, 392.0), Point.at(690.5, 17.4, 361.0), Point.at(690.2, 32.0, 394.0))
				.fov(1.0, 1.08)
				.at(20, s -> s.effect("spray", new Vec3(690.0, 16.0, 392.0), 9.0))
				.at(74, s -> risen(s).act("look"))
				.show(20, s -> s.shake(1.6, 50))
				.show(60, s -> s.sound("voyage.sea_memory", null, 1.2F, 0.8F))
				.shot(134, Point.at(695.5, 17.0, 373.0), Point.at(693.5, 17.1, 369.8), Point.at(695.2, 17.0, 373.0), Point.at(693.5, 17.15, 369.8))
				.fov(0.74)
				.say(14, "jorin", "m10.rise.1")
				.say(78, "jorin", "m10.rise.2")
				.shot(168, Point.at(714.0, 28.0, 372.0), Point.at(690.0, 26.0, 393.0), Point.at(710.0, 22.0, 366.0), Point.at(690.0, 28.0, 392.0))
				.free()
				.at(10, s -> s.actor("singer").act("sing"))
				.at(16, s -> s.showNow("choir.awake", true))
				.show(12, s -> s.sound("voyage.singer_call", new Vec3(690.0, 30.0, 392.0), 3.0F, 0.8F))
				.show(16, s -> s.sound("voyage.choir_awake", new Vec3(X, 18.0, Z), 1.6F, 0.9F))
				.show(18, s -> s.shake(0.8, 90))
				.shot(210, Point.by("thorne", 0.9, 1.1, 2.9), Point.by("thorne", -0.4, 0.82, 0.0), Point.by("thorne", 1.5, 1.7, 4.6), Point.by("thorne", -0.4, 0.8, 0.0))
				.fov(0.8)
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
				.shot(120, Point.at(691.6, 17.6, 367.2), Point.at(693.4, 17.2, 370.0), Point.at(691.2, 17.7, 367.6), Point.at(693.4, 17.7, 370.0))
				.fov(0.8)
				.at(0, s -> s.actor("jorin").yaw = 120.0F)
				.say(12, "jorin", "m10.rise.3")
				.at(70, s -> {
					Actor jorin = s.actor("jorin");
					jorin.look = "jorin:bare";
					jorin.pose(Actor.Pose.STAND);
					jorin.hold("ringsaber");
				})
				.show(70, s -> s.sound("saber.dark.ignite", new Vec3(693.6, 17.4, 370.0), 1.2F, 0.8F));
	}

	// --- The last stroke ------------------------------------------------------------------------------------------------------------

	/** He is thrown over the gap onto the plate behind it; it gives way under him. */
	private static Film fall() {
		return Film.of("m10.fall")
				.stand(s -> Where.map(686.0, 16.0, 384.2, 20.0F))
				.end(s -> Where.map(684.6, 16.0, 387.4, 25.0F))
				.music("none")
				.unskippable()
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
				.show(28, s -> s.shake(1.4, 40))
				.shot(96, Point.at(685.2, 17.9, 385.8), Point.at(683.6, 13.8, 391.2), Point.at(685.0, 17.8, 386.0), Point.at(683.6, 14.2, 391.2))
				.fov(0.86)
				.at(20, s -> s.actor("jorin").pose(Actor.Pose.STAND))
				.show(10, s -> s.sound("voyage.rope_creak", new Vec3(683.0, 13.0, 392.0), 1.0F, 0.5F))
				.say(40, "jorin", "m10.fall.1");
	}
}
