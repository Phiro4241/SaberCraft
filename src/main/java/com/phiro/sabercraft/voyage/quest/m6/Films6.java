package com.phiro.sabercraft.voyage.quest.m6;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.area.oldquay.HeightMarks;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Sit;

/** Phase 34: the films of the sixth mission. */
public final class Films6 {
	/** Who sits on the bench in the hall, one afternoon. */
	/** Somebody of six in a coat and a cap: never seen but from behind. */
	private static final String SMALL = "child:9";
	private static final Where BOY = Where.map(292.72, 85.0, 361.4, 180.0F);
	private static final Where CHILD = Where.map(291.72, 85.0, 361.4, 180.0F);
	/** The children in the hall, that evening: two rows, a way between them. */
	private static final double[][] ROWS = {{290.9, 355.3}, {291.8, 355.5}, {292.7, 355.2}, {294.9, 355.3}, {295.8, 355.5}, {290.5, 357.25}, {291.6, 356.9}, {292.5, 356.6}, {295.0, 356.8}, {295.9, 356.6}, {291.55, 357.95}, {292.35, 358.2}, {295.3, 358.1}};

	private Films6() {
	}

	public static List<Film> all() {
		return List.of(whistle(), night(), frame(), lit(), dark());
	}

	private static void with(VoyageSession s, String key, java.util.function.Consumer<Actor> then) {
		Actor actor = s.actor(key);

		if (actor != null) {
			then.accept(actor);
		}
	}

	private static Actor figure(VoyageSession s, String key, String look, Where where) {
		Actor actor = s.cast(key, look, where);
		actor.attentive = false;
		actor.name = "";
		return actor;
	}

	private static Point on(double x, double y, double out) {
		Vec3 at = HeightMarks.at(x, y, out);
		return Point.at(at.x, at.y, at.z);
	}

	/** One afternoon, two on a bench whose feet do not reach the floor. The small one is only ever seen from behind. */
	private static Film whistle() {
		return Film.of("m6.whistle").stand(s -> Where.map(292.9, 85.0, 359.9, 160.0F)).music("music.voyage_house")
				.at(0, s -> {
					s.showNow("house.night22", true);
					figure(s, "m6.boy", "child:2", BOY).pose(Actor.Pose.SIT);
					Actor small = figure(s, "m6.small", SMALL, CHILD);
					small.pose(Actor.Pose.SIT);
					small.scale = 0.72F;
					small.yaw = -128.0F;
					small.headYaw = -92.0F;
				})
				.shot(100, Point.at(291.6, 86.5, 355.2), Point.at(292.2, 85.9, 361.0), Point.at(291.9, 86.4, 356.2), Point.at(292.2, 85.9, 361.0)).fov(0.86).fadeIn(18).white().without()
				.show(2, s -> s.sound("voyage.children_far", new Vec3(294.0, 87.0, 374.0), 0.8F, 1.0F))
				.show(20, s -> s.sound("voyage.whistle_try", CHILD.at(), 1.0F, 1.25F))
				.say(42, "m6.boy", "m6.whistle.1")
				.shot(128, Point.at(290.59, 86.32, 361.02), Point.at(292.59, 86.02, 361.2), Point.at(290.69, 86.3, 360.92), Point.at(292.61, 86.04, 361.2)).fov(0.62).free().without()
				.at(0, s -> with(s, "m6.boy", a -> {
					a.yaw = 158.0F;
					a.headYaw = 118.0F;
				}))
				.show(22, s -> s.sound("voyage.whistle_try", CHILD.at(), 0.8F, 1.5F))
				.say(24, "me", "m6.whistle.2")
				.say(64, "m6.boy", "m6.whistle.3")
				// (Four feet, and none of them reaches the floor.)
				.shot(112, Point.at(292.52, 85.36, 359.3), Point.at(292.22, 85.24, 361.3), Point.at(292.27, 85.36, 359.4), Point.at(292.19, 85.24, 361.3)).fov(0.36).free().without()
				.say(6, "me", "m6.whistle.4")
				.say(58, "m6.boy", "m6.whistle.5")
				.shot(126, Point.at(292.07, 86.12, 359.85), Point.at(292.79, 86.08, 361.25), Point.at(292.15, 86.12, 360.0), Point.at(292.79, 86.08, 361.25)).fov(0.5).without().free()
				.show(4, s -> s.sound("voyage.whistle_song", CHILD.at(), 0.8F, 1.12F))
				.at(20, s -> with(s, "m6.boy", a -> a.act("laugh")))
				.at(56, s -> with(s, "m6.boy", a -> a.act("")))
				.say(40, "m6.boy", "m6.whistle.7");
	}

	/** The same hall, one evening later: shoes, coats, a number that does not come out. */
	private static Film night() {
		return Film.of("m6.night").stand(s -> Where.map(289.6, 90.0, 354.6, -90.0F)).end(s -> Where.map(293.6, 85.0, 357.6, 180.0F)).music("none")
				.at(0, s -> {
					s.showNow("house.night22", true);
					Actor ilyra = figure(s, "m6.ilyra", "ilyra", Where.map(290.7, 85.0, 354.4, -20.0F));
					ilyra.named("who.m6.ilyra");

					for (int i = 0; i < ROWS.length; i++) {
						int look = new int[] {0, 1, 3, 4, 5, 6, 8, 9, 10, 11, 3, 1, 5}[i];
						Actor child = figure(s, "m6.kid." + i, "child:" + look, Where.map(ROWS[i][0], 85.0, ROWS[i][1], 180.0F + (i * 53 % 40 - 20)));
						child.scale = 0.8F + i * 37 % 23 * 0.01F;
						child.act(i % 5 == 1 ? "hug" : i % 5 == 3 ? "warm" : "");
					}

					Actor boy = figure(s, "m6.boy", "child:2", Where.map(287.95, 86.0, 359.89, -28.0F));
					boy.pose(Actor.Pose.SIT);
					boy.named("who.m6.boy");
					Actor small = figure(s, "m6.small", SMALL, Where.map(288.55, 86.14, 359.78, 34.0F)).close("m6.boy");
					small.headYaw = 88.0F;
					small.pose(Actor.Pose.SIT);
					small.scale = 0.72F;
				})
				// They stand in line, in their coats.
				.shot(118, Point.at(289.8, 88.2, 360.4), Point.at(293.6, 85.8, 355.4), Point.at(290.2, 87.7, 359.6), Point.at(293.4, 85.9, 355.0)).fov(0.92).fadeIn(24).without()
				.show(2, s -> s.sound("voyage.wind_high", null, 0.5F, 0.8F))
				.at(6, s -> with(s, "m6.ilyra", a -> s.walk(a, Where.map(292.9, 85.0, 354.3, 0.0F), 0.62, () -> a.act("point"))))
				.say(26, "m6.ilyra", "m6.night.1")
				// A hand on every head.
				.shot(116, Point.at(293.35, 86.45, 354.0), Point.at(295.1, 86.1, 354.95), Point.at(293.5, 86.4, 354.05), Point.at(295.5, 86.1, 354.95)).fov(0.78).without()
				.at(0, s -> with(s, "m6.ilyra", a -> {
					a.at(Where.map(294.75, 85.0, 354.4, -10.0F));
					a.act("touch");
					s.after(44, () -> {
						a.act("");
						s.walk(a, Where.map(295.7, 85.0, 354.5, 0.0F), 0.8, () -> a.act("touch"));
					});
				}))
				.say(6, "m6.ilyra", "m6.night.2")
				// The comlink on the wall.
				.shot(234, Point.at(293.3, 86.7, 359.4), Point.at(291.9, 86.5, 361.0), Point.at(292.65, 86.65, 359.85), Point.at(291.85, 86.55, 361.0)).fov(0.66).without().free()
				.at(0, s -> with(s, "m6.ilyra", a -> {
					a.stop();
					a.at(Where.map(291.7, 85.0, 360.8, -66.0F));
					a.act("listen");
				}))
				.show(0, s -> s.sound("voyage.comm_in", null, 0.8F, 0.9F))
				.radio(8, "m6.berth", "m6.night.3")
				.say(112, "m6.ilyra", "m6.night.4")
				.radio(152, "m6.berth", "m6.night.5")
				// The two on the stairs have heard it.
				.shot(120, Point.at(290.2, 86.55, 361.3), Point.at(288.15, 86.75, 360.1), Point.at(289.95, 86.6, 361.2), Point.at(288.1, 86.8, 360.1)).fov(0.7).without()
				.say(4, "m6.ilyra", "m6.night.6")
				.at(0, s -> with(s, "m6.ilyra", a -> {
					a.act("");
					a.at(Where.map(292.9, 85.0, 354.3, 0.0F));
				}))
				.at(46, s -> with(s, "m6.boy", a -> a.headYaw = -78.0F))
				.say(52, "m6.ilyra", "m6.night.7")
				.at(100, s -> with(s, "m6.boy", a -> a.headYaw = -20.0F))
				// He has done the sum.
				.shot(98, Point.at(295.1, 86.15, 359.0), Point.at(296.9, 86.0, 360.2), Point.at(295.3, 86.15, 359.2), Point.at(296.9, 86.0, 360.2)).fov(0.7).without()
				.at(0, s -> {
					with(s, "m6.boy", a -> {
						a.at(Where.map(296.7, 85.0, 360.3, -90.0F));
						a.pose(Actor.Pose.STAND).act("open");
					});
					with(s, "m6.small", a -> {
						a.at(Where.map(295.6, 85.0, 361.2, -130.0F));
						a.pose(Actor.Pose.STAND);
					});
				})
				.at(34, s -> with(s, "m6.boy", a -> {
					a.act("").hold("lantern");
					a.yaw = 60.0F;
					a.headYaw = 100.0F;
				}))
				.show(34, s -> s.sound("voyage.lamp_on", Where.map(296.7, 86.0, 360.3, 0.0F).at(), 0.7F, 1.3F))
				.say(40, "m6.boy", "m6.night.8")
				.shot(112, Point.at(294.35, 86.2, 360.9), Point.at(296.3, 85.72, 360.85), Point.at(294.55, 86.14, 360.95), Point.at(296.3, 85.74, 360.85)).fov(0.64).without()
				.at(0, s -> {
					with(s, "m6.boy", a -> {
						a.at(Where.map(296.5, 85.0, 360.6, 60.0F));
						a.pose(Actor.Pose.KNEEL);
					});
					with(s, "m6.small", a -> {
						a.at(Where.map(295.65, 85.0, 361.1, -120.0F));
						a.hold("box");
					});
				})
				.say(8, "m6.boy", "m6.night.9")
				// The others are gone already. Out into the fog.
				.shot(170, Point.at(292.6, 85.7, 359.2), Point.at(293.9, 85.9, 354.0), Point.at(293.1, 85.7, 357.8), Point.at(294.2, 85.8, 353.8)).fov(0.8).fadeOut(30).without()
				.at(0, s -> {
					for (int i = 0; i < ROWS.length; i++) {
						s.dismiss("m6.kid." + i);
					}

					s.dismiss("m6.ilyra");
					with(s, "m6.boy", a -> {
						a.at(Where.map(294.4, 85.0, 354.7, 180.0F));
						a.pose(Actor.Pose.STAND);
						s.walk(a, Where.map(294.4, 84.0, 343.6, 180.0F), 1.05, null);
					});
					with(s, "m6.small", a -> {
						a.at(Where.map(294.5, 85.0, 355.9, 180.0F));
						s.walk(a, Where.map(294.5, 84.0, 344.7, 180.0F), 1.05, null);
					});
				})
				.show(4, s -> s.sound("voyage.door_wood", Where.of("house.door").at(), 0.8F, 0.8F))
				.say(26, "me", "m6.night.10")
				.say(82, "m6.boy", "m6.night.11")
				.show(96, s -> s.sound("voyage.lullaby_hum", null, 0.35F, 0.9F))
				.at(169, Films6::morning);
	}

	/** Nobody of them is there any more. */
	private static void morning(VoyageSession s) {
		for (int i = 0; i < ROWS.length; i++) {
			s.dismiss("m6.kid." + i);
		}

		s.dismiss("m6.ilyra");
		s.dismiss("m6.boy");
		s.dismiss("m6.small");
		s.showNow("house.night22", false);
	}

	/** From the highest name to the lowest one. */
	private static Film frame() {
		return Film.of("m6.frame").stand(s -> Where.map(295.9, 90.0, 358.0, -100.0F)).end(s -> Where.map(295.7, 90.0, 358.1, -100.0F)).music("none")
				.shot(120, on(-0.2, 1.72, 1.25), on(-0.45, 1.62, 0.0), on(-0.55, 1.5, 0.95), on(-0.78, 1.42, 0.0)).fov(0.72).fadeIn(14).without().free()
				.show(8, s -> s.sound("voyage.house_creak", null, 0.5F, 0.9F))
				.say(10, "", "m6.frame.1")
				.shot(104, on(0.62, 1.62, 0.62), on(0.84, 1.56, 0.0), on(0.66, 1.46, 0.5), on(0.86, 1.47, 0.0)).fov(0.6).without().free()
				.say(12, "", "m6.frame.2")
				.shot(150, on(-0.52, 1.12, 0.72), on(-0.84, 0.98, 0.0), on(-0.74, 0.93, 0.4), on(-0.84, 0.872, 0.0)).fov(0.56).without().free()
				.say(74, "", "m6.frame.3")
				.show(60, s -> s.sound("voyage.lullaby_hum", null, 0.25F, 0.9F));
	}

	/** It takes a moment, as old lamps do. */
	private static Film lit() {
		return Film.of("m6.lit").stand(s -> Lamp.HAND).end(s -> Where.map(355.4, 84.0, 361.0, -92.0F)).music("none")
				.at(0, s -> {
					Kit.hands(s, false);
					Lamp.wenna(s);
				})
				.shot(76, Point.at(357.9, 88.1, 361.3), Point.at(355.95, 86.1, 359.6), Point.at(357.75, 88.0, 361.1), Point.at(355.95, 86.15, 359.6)).fov(0.8)
				.at(6, s -> Sit.gesture(s, 2))
				.show(14, s -> s.sound("voyage.steam", Lamp.LAMP.at(), 0.3F, 1.6F))
				.show(48, s -> s.sound("voyage.lamp_low", Lamp.LAMP.at(), 0.7F, 1.2F))
				// The old lamp, the old woman, a small suitcase.
				.shot(104, Point.at(353.2, 85.3, 363.6), Point.at(356.3, 85.6, 360.4), Point.at(352.8, 85.4, 363.8), Point.at(356.3, 85.6, 360.4)).fov(0.84)
				.at(16, s -> Sit.gesture(s, 0))
				.at(4, Lamp::burns)
				.show(5, s -> s.sound("voyage.fire_loop", Lamp.LAMP.at(), 0.5F, 1.2F))
				.shot(92, Point.by("wenna", 0.9, 1.5, 1.35), Point.by("wenna", 0.0, 1.4, 0.0), Point.by("wenna", 0.8, 1.48, 1.22), Point.by("wenna", 0.0, 1.41, 0.0)).fov(0.6).free()
				.at(10, s -> with(s, "wenna", a -> a.act("warm")))
				.at(88, s -> with(s, "wenna", a -> a.act("")));
	}

	/** Nobody does anything. It is the longest thing that happens that night. */
	private static Film dark() {
		return Film.of("m6.dark").stand(s -> Where.map(355.5, 84.0, 361.0, -90.0F)).end(s -> Where.map(355.4, 84.0, 361.0, -92.0F)).music("none")
				.at(0, Lamp::wenna)
				.shot(110, Point.at(351.8, 86.0, 361.4), Point.at(358.6, 85.4, 361.0), Point.at(352.6, 85.9, 361.3), Point.at(358.8, 85.4, 361.0)).fov(0.86)
				.show(10, s -> s.sound("voyage.fog_wind", null, 0.7F, 0.9F))
				.shot(120, Point.at(359.2, 85.5, 358.9), Point.at(356.1, 85.2, 361.5), Point.at(359.6, 85.6, 358.6), Point.at(356.1, 85.25, 361.5)).fov(0.8)
				.at(20, Lamp::red);
	}
}
