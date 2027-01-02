package com.phiro.sabercraft.voyage.quest.m5;

import java.util.List;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Sit;

/** Phase 34: the films of the fifth mission. */
public final class Films5 {
	private Films5() {
	}

	public static List<Film> all() {
		return List.of(page(), forest(), trapped(), mother(), spared(), killed(), ring(), disarm(), face(), tremor(), hand());
	}

	private static void with(VoyageSession s, String key, java.util.function.Consumer<Actor> then) {
		Actor actor = s.actor(key);

		if (actor != null) {
			then.accept(actor);
		}
	}

	/** The morning: a hand, a green pen, twenty-eight strokes. */
	private static Film page() {
		return Film.of("m5.page").stand("falcon:bunk").music("music.voyage_elin")
				.black(24)
				.show(4, s -> s.sound("voyage.cloth_flap", null, 0.25F, 1.7F))
				.shot(70, Point.by("elin", 0.60, 1.14, 0.36), Point.by("elin", 0.03, 0.74, 0.22), Point.by("elin", 0.50, 1.12, 0.36), Point.by("elin", 0.03, 0.74, 0.22)).fov(0.54).free().fadeIn(16)
				.shot(64, Point.by("elin", 0.04, 1.44, 0.86), Point.by("elin", 0.02, 0.84, 0.16), Point.by("elin", 0.04, 1.38, 0.84), Point.by("elin", 0.02, 0.88, 0.14)).fov(0.6).free()
				.shot(74, Point.by("elin", -1.05, 0.72, 2.05), Point.by("elin", 0.0, 0.86, 0.0), Point.by("elin", -0.95, 0.74, 1.95), Point.by("elin", 0.0, 0.88, 0.0)).fov(0.66).free()
				.shot(80, Point.at(13.6, 8.7, 27.2), Point.at(21.0, 8.0, 33.0), Point.at(14.0, 8.6, 27.4), Point.at(23.0, 8.0, 32.6)).fov(0.92);
	}

	/** Down below: it grows, it shines, and something very large goes over it. */
	private static Film forest() {
		return Film.of("m5.forest").stand(s -> Where.map(657.0, 21.0, 303.0, -70.0F)).end(s -> Where.map(657.4, 21.0, 303.0, -100.0F)).music("music.voyage_trench")
				.shot(100, Point.at(654.6, 22.9, 302.2), Point.at(668.0, 23.6, 295.0), Point.at(659.2, 23.4, 301.2), Point.at(676.0, 26.4, 288.0)).fov(1.0, 0.94).fadeIn(12)
				.show(6, s -> s.sound("voyage.kelp_hum", null, 1.0F, 1.0F))
				.shot(96, Point.at(664.4, 21.7, 286.0), Point.at(657.0, 24.6, 276.0), Point.at(662.2, 22.4, 283.4), Point.at(655.0, 27.4, 272.0)).fov(0.86)
				.shot(110, Point.at(661.4, 22.4, 300.4), Point.near("m5.ray", 0.0, 0.0, 0.0), Point.at(661.0, 22.2, 300.0), Point.near("m5.ray", 0.0, 0.0, 0.0)).fov(0.98)
				.at(0, s -> {
					Actor ray = s.cast("m5.ray", "ray", Where.map(642.0, 37.0, 268.0, -50.0F));
					ray.attentive = false;
					ray.ride(Track.from(642.0, 39.0, 266.0).to(70, 662.0, 34.0, 284.0).to(70, 688.0, 38.0, 300.0).to(70, 716.0, 50.0, 312.0).bank(14.0), () -> s.dismiss("m5.ray"));
				})
				.show(16, s -> s.sound("voyage.ray_song", null, 1.2F, 0.9F))
				.title(20, 80, "place.m5.deep", "place.m5.deep.under");
	}

	/** Somebody lies where one wanted to go through. Then the stone comes down, and does not arrive. */
	private static Film trapped() {
		return Film.of("m5.trapped").stand(s -> Where.map(734.3, 24.0, 254.4, 2.0F)).end(s -> Where.map(734.4, 24.0, 255.4, 0.0F)).music("none")
				.shot(112, Point.at(729.8, 28.4, 248.8), Point.at(734.3, 25.2, 260.2), Point.at(730.6, 27.4, 250.4), Point.at(734.0, 25.0, 260.4)).fov(0.92)
				.say(12, "rusk", "m5.trap.1")
				.shot(88, Point.at(735.5, 24.95, 257.7), Point.near("rusk", 0.0, 0.95, 0.0), Point.at(735.3, 24.9, 257.9), Point.near("rusk", 0.0, 0.95, 0.0)).fov(0.62)
				.say(6, "rusk", "m5.trap.2")
				.shot(46, Point.at(735.6, 25.2, 256.4), Point.at(734.2, 29.2, 260.6), Point.at(735.4, 25.3, 256.6), Point.at(734.2, 29.0, 260.6)).fov(0.7)
				.say(4, "rusk", "m5.trap.3")
				.show(10, s -> s.sound("voyage.grate", Lintel.high().at(), 0.8F, 0.6F))
				.show(18, s -> s.effect("dust", Lintel.high().at().add(-1.4, 0.0, -1.4), 0.7))
				.show(34, s -> s.effect("dust", Lintel.high().at().add(1.6, 0.0, -1.0), 1.0))
				// It breaks loose, right over him.
				.shot(20, Point.at(735.5, 24.7, 257.5), Point.at(734.0, 26.7, 260.8)).fov(0.96).shake(0.5)
				.at(1, s -> {
					s.show("ruin.lintel.gone", true);
					Actor slab = s.cast("m5.slab", "stone:lintel", Lintel.high());
					slab.attentive = false;
					slab.ride(Track.from(734.5, 29.0, 261.0).to(4, 734.5, 28.7, 261.0).to(9, 734.5, 27.6, 261.0).to(8, 734.5, 26.6, 261.0), null);
					with(s, "rusk", a -> a.act("wardoff"));
				})
				.show(2, s -> s.sound("voyage.door_stone", Lintel.high().at(), 1.6F, 0.7F))
				.show(3, s -> s.effect("dust", Lintel.high().at().add(0.0, -0.4, -1.2), 1.8))
				.say(4, "rusk", "m5.trap.4")
				// The hand goes out, before one has thought about it.
				.shot(15, Point.by("", -1.35, 1.22, 2.0), Point.by("", 0.18, 1.36, 0.4), Point.by("", -1.25, 1.24, 1.85), Point.by("", 0.18, 1.36, 0.4)).fov(0.86)
				.at(2, s -> s.count(Force.HAND, 2))
				.show(9, s -> s.sound("voyage.force_catch", null, 1.5F, 1.0F))
				// Over that hand: what falls there runs into something that nobody sees, and stops.
				.shot(50, Point.by("", 0.92, 1.72, -0.95), Point.at(734.1, 25.5, 260.6), Point.by("", 0.86, 1.70, -0.80), Point.at(734.1, 25.7, 260.6)).fov(0.74)
				.at(0, s -> with(s, "m5.slab", a -> a.ride(Track.from(734.5, 26.6, 261.0).to(3, 734.5, 25.55, 261.0).to(4, 734.5, 25.10, 261.0).to(6, 734.5, 25.25, 261.0).to(37, 734.5, 25.22, 261.0), null)))
				.show(3, s -> s.shake(1.0, 12))
				.show(3, s -> s.effect("dust", Lintel.low().at().add(0.0, 0.0, -1.3), 2.4))
				.show(4, s -> s.effect("debris", Lintel.low().at().add(0.0, 0.2, -1.4), 1.4))
				.show(5, Lintel::floats)
				.show(17, Lintel::floats)
				.show(29, Lintel::floats)
				.show(41, Lintel::floats)
				// From behind him, below the stone, both at once: the hand out there rises, and the edge overhead rises with it.
				.shot(64, Point.at(734.6, 24.86, 262.2), Point.at(734.2, 25.36, 255.4), Point.at(734.5, 24.86, 262.0), Point.at(734.3, 25.42, 255.4)).fov(0.7)
				.at(12, s -> {
					s.count(Force.HAND, 3);
					with(s, "m5.slab", a -> a.ride(Track.from(734.5, 25.22, 261.0).to(16, 734.5, 25.72, 261.0).to(26, 734.5, 25.80, 261.0), null));
				})
				.show(12, s -> s.sound("voyage.grate", Lintel.low().at(), 0.9F, 0.7F))
				.show(4, Lintel::floats)
				.show(16, Lintel::floats)
				.show(28, Lintel::floats)
				.show(40, Lintel::floats)
				.show(52, Lintel::floats)
				.show(6, s -> s.sound("voyage.heartbeat", null, 1.0F, 0.9F))
				.show(34, s -> s.sound("voyage.heartbeat", null, 1.0F, 0.9F))
				.at(56, s -> s.count(Force.HAND, 2))
				// He looks at the stone, and then at the one who is holding it.
				.shot(70, Point.at(735.7, 24.7, 257.4), Point.near("rusk", 0.0, 1.0, 0.0), Point.at(735.5, 24.6, 257.7), Point.near("rusk", 0.0, 1.05, 0.0)).fov(0.6)
				.at(0, s -> with(s, "m5.slab", a -> a.at(Where.map(734.5, 25.6, 261.0, 0.0F))))
				.at(14, s -> with(s, "rusk", a -> a.act("kneelhurt")))
				.say(10, "rusk", "m5.trap.5")
				.show(8, Lintel::floats)
				.show(30, Lintel::floats)
				.show(52, Lintel::floats)
				// It is heavy.
				.shot(44, Point.by("", -1.05, 1.44, 1.7), Point.by("", 0.12, 1.42, 0.3), Point.by("", -0.95, 1.46, 1.55), Point.by("", 0.12, 1.42, 0.3)).fov(0.66).shake(0.1)
				.show(4, s -> s.sound("voyage.heartbeat", null, 1.3F, 1.0F))
				.show(26, s -> s.sound("voyage.heartbeat", null, 1.3F, 1.0F))
				.show(20, s -> s.sound("voyage.grate", Lintel.low().at(), 0.6F, 0.6F))
				.shot(84, Point.by("", -1.35, 2.0, -2.3), Point.at(734.2, 25.4, 260.6), Point.by("", -1.2, 1.95, -2.0), Point.at(734.2, 25.4, 260.6)).fov(0.84)
				.at(2, s -> with(s, "m5.slab", a -> a.ride(Track.from(734.5, 25.6, 261.0).to(60, 734.5, 26.375, 261.0), null)))
				.say(4, "rusk", "m5.trap.6")
				.show(4, Lintel::floats)
				.show(24, Lintel::floats)
				.show(44, Lintel::floats)
				.show(64, Lintel::floats)
				.at(82, s -> s.dismiss("m5.slab"));
	}

	/** Lights that breathe. Then the rock in the middle turns out to have been looking for some time. */
	private static Film mother() {
		return Film.of("m5.mother").stand(s -> Where.map(752.5, 20.0, 366.4, 0.0F)).end(s -> Where.map(752.5, 20.0, 367.4, 0.0F)).music("none")
				.shot(92, Point.at(760.2, 21.5, 370.8), Point.at(764.8, 20.5, 367.2), Point.at(761.4, 21.0, 369.8), Point.at(764.9, 20.5, 367.0)).fov(0.78)
				.show(10, s -> s.sound("voyage.breath", Where.of("ruin.eggs").at(), 0.8F, 1.5F))
				.show(52, s -> s.sound("voyage.crab_click", Where.of("ruin.arena").at(), 1.0F, 0.6F))
				.shot(64, Point.by("", 0.9, 2.0, -2.5), Point.near("mother", 0.0, 1.8, 0.0), Point.by("", 0.8, 1.9, -2.2), Point.near("mother", 0.0, 2.4, 0.0)).fov(0.84)
				.at(26, s -> with(s, "mother", a -> a.act("")))
				.show(26, s -> s.sound("voyage.crab_wake", Where.of("ruin.arena").at(), 1.6F, 0.5F))
				.show(28, s -> s.effect("dust", Where.of("ruin.arena").at(), 3.0))
				.show(30, s -> s.shake(0.8, 24))
				.shot(62, Point.at(748.0, 20.7, 371.2), Point.near("mother", 0.0, 2.3, 0.0), Point.at(748.6, 20.8, 371.8), Point.near("mother", 0.0, 2.6, 0.0)).fov(0.82).shake(0.12)
				.at(4, s -> with(s, "mother", a -> a.act("wave")))
				.show(8, s -> s.sound("voyage.mother_roar", Where.of("ruin.arena").at(), 1.8F, 1.0F))
				.show(10, s -> s.shake(1.0, 30))
				.at(60, s -> with(s, "mother", a -> a.act("")));
	}

	private static Film spared() {
		return Film.of("m5.spared").stand(s -> Where.map(752.9, 20.0, 376.4, -128.0F)).music("none")
				.shot(78, Point.by("mother", 8.0, 1.8, 3.0), Point.by("mother", 0.4, 1.3, 2.9), Point.by("mother", 7.0, 1.5, 3.2), Point.by("mother", 0.4, 1.3, 3.1)).fov(0.86).free()
				.at(0, Mother::before)
				.at(2, s -> Kit.hands(s, true))
				.at(24, s -> Kit.hands(s, false))
				.show(24, s -> s.sound("voyage.cloth_flap", null, 0.6F, 1.0F))
				.shot(128, Point.by("mother", 0.5, 3.0, 6.2), Point.by("mother", 0.0, 2.3, 1.6), Point.by("mother", 0.2, 3.1, 5.4), Point.by("mother", 0.0, 2.4, 1.6)).fov(0.7)
				.at(10, s -> with(s, "mother", a -> a.act("")))
				.show(26, s -> s.sound("voyage.breath", Mother.LAST.at(), 1.6F, 0.4F))
				.say(16, "", "m5.mother.spared");
	}

	private static Film killed() {
		return Film.of("m5.killed").stand(s -> Where.map(753.8, 20.0, 375.8, -128.0F)).music("none")
				.shot(16, Point.by("", 1.3, 1.9, -2.2), Point.near("mother", 0.0, 1.8, 0.0)).fov(0.86)
				.at(0, Mother::before)
				.at(1, s -> Kit.hands(s, true))
				.at(2, s -> s.player().swing(InteractionHand.MAIN_HAND, true))
				.show(7, s -> s.sound("story.clash_big", null, 1.0F, 0.7F))
				.shot(12, Point.by("mother", 3.0, 4.6, -1.6), Point.near("", 0.0, 1.2, 0.0)).free().white()
				.at(1, Mother::dead)
				.shot(150, Point.at(755.2, 27.4, 377.4), Point.at(760.6, 20.6, 370.0), Point.at(754.4, 30.2, 379.0), Point.at(761.0, 20.4, 369.6)).fov(0.84).grey(0.5)
				.show(4, s -> s.sound("voyage.mother_roar", Mother.LAST.at(), 0.9F, 0.5F))
				.show(18, s -> s.sound("voyage.crab_slam", Mother.LAST.at(), 1.2F, 0.5F))
				.show(20, s -> s.effect("dust", Mother.LAST.at(), 2.6))
				.say(48, "", "m5.mother.killed")
				.at(120, s -> Kit.hands(s, false))
				.fadeOut(16);
	}

	/** Twenty-eight stones, one broken; and in the middle of it all somebody very small. */
	private static Film ring() {
		return Film.of("m5.ring").stand("choir.balcony").end("choir.balcony").music("none")
				.show(4, s -> s.sound("voyage.lullaby_hum", Ring.SEAT.at(), 3.0F, 0.72F))
				.shot(150, Point.at(728.0, 32.0, 353.6), Point.at(700.0, 22.0, 360.0), Point.at(722.6, 32.6, 354.4), Point.at(690.5, 18.0, 368.0)).fov(1.02, 0.96).fadeIn(20)
				.shot(110, Point.at(706.4, 17.6, 352.6), Point.at(694.0, 20.0, 366.0), Point.at(703.0, 17.8, 355.4), Point.at(690.5, 18.6, 377.0)).fov(0.82)
				.shot(80, Point.from("choir.missing", 2.2, 2.6, -1.2), Point.from("choir.missing", -0.4, 1.0, 5.0), Point.from("choir.missing", 1.6, 2.5, -0.8), Point.from("choir.missing", -0.4, 1.2, 5.0)).fov(0.86)
				.shot(130, Point.at(690.9, 18.5, 370.4), Point.near("jorin", 0.0, 0.7, 0.0), Point.at(690.7, 18.2, 372.6), Point.near("jorin", 0.0, 0.8, 0.4)).fov(0.8)
				.show(8, s -> s.sound("voyage.lullaby_hum", Ring.SEAT.at(), 1.4F, 0.72F))
				.at(1, s -> with(s, "jorin", a -> a.act("hum")))
				.at(110, s -> with(s, "jorin", a -> a.act("")));
	}

	/** Two seconds. */
	private static Film disarm() {
		return Film.of("m5.disarm").stand(s -> Where.map(690.0, 16.0, 374.3, -10.0F)).end(s -> Ring.BEFORE).music("none").great()
				.shot(13, Point.at(687.0, 18.2, 373.0), Point.at(690.4, 17.5, 376.2)).fov(0.86)
				.at(0, s -> {
					Kit.hands(s, true);
					s.player().swing(InteractionHand.MAIN_HAND, true);
				})
				.show(2, s -> s.sound("voyage.cloth_flap", null, 1.2F, 1.5F))
				.at(5, s -> with(s, "jorin", a -> {
					a.at(Where.map(690.6, 16.5, 375.8, 172.0F));
					a.pose(Actor.Pose.STAND).act("grab");
					a.look = "jorin" + (s.count("m5.ring") >= 4 ? ":bare" : "");
					a.hold("");
				}))
				.show(9, s -> s.sound("voyage.force_pull", null, 1.4F, 1.3F))
				.shot(15, Point.at(693.4, 17.7, 373.2), Point.at(690.2, 17.6, 375.0)).fov(0.74).shake(0.25)
				.at(0, s -> {
					s.set("tmp.unarmed");
					Kit.fit(s);
					Ring.flies(s);
				})
				.show(0, s -> s.effect("sparks", s.pos().add(0.3, 1.4, 0.6), 1.0))
				.show(1, s -> s.sound("story.clash_big", null, 0.9F, 1.3F))
				.shot(26, Point.at(688.2, 17.5, 377.9), Point.at(689.75, 16.55, 376.5), Point.at(688.3, 17.4, 377.8), Point.at(689.75, 16.55, 376.5)).fov(0.6)
				// (He has sat down again by then, beside the picture.)
				.at(0, s -> Ring.jorin(s, s.count("m5.ring") >= 4))
				.at(1, Ring::blade)
				.show(1, s -> s.sound("voyage.lift_stop", Ring.SEAT.at(), 0.6F, 2.0F));
	}

	/** He takes it off. Nobody says anything while he does. */
	private static Film face() {
		return Film.of("m5.face").stand(s -> Sit.sits(s) ? Ring.BESIDE : Ring.BEFORE).end(s -> Sit.sits(s) ? Ring.BESIDE : Ring.FACING).music("music.voyage_choir")
				.shot(44, Point.at(692.5, 17.8, 380.3), Point.near("jorin", 0.0, 1.2, 0.0), Point.at(692.4, 17.7, 380.1), Point.near("jorin", 0.0, 1.25, 0.0)).fov(0.72)
				.at(6, s -> with(s, "jorin", a -> a.act("handsup")))
				.show(26, s -> s.sound("voyage.grate", Ring.SEAT.at(), 0.3F, 1.9F))
				.show(34, s -> s.sound("voyage.breath", Ring.SEAT.at(), 0.9F, 0.8F))
				.black(16)
				// (The hood is back. He lifts the helmet off his head, and it stays in his hands.)
				.at(1, s -> with(s, "jorin", a -> {
					a.look = "jorin:bare";
					a.hold("helm").act("takeoff");
				}))
				.shot(150, Point.by("jorin", -0.95, 1.36, 1.9), Point.by("jorin", 0.0, 1.28, 0.0), Point.by("jorin", -0.75, 1.34, 1.72), Point.by("jorin", 0.0, 1.3, 0.0)).fov(0.58).fadeIn(8)
				.at(48, s -> with(s, "jorin", a -> a.act("")))
				.show(40, s -> s.sound("voyage.lullaby_hum", Ring.SEAT.at(), 0.5F, 0.8F));
	}

	/** Three of the stones begin by themselves. */
	private static Film tremor() {
		return Film.of("m5.tremor").stand(s -> Where.map(689.0, 16.0, 374.0, -20.0F)).end(s -> Where.map(690.3, 16.0, 366.0, 178.0F)).music("none")
				.at(0, s -> {
					Sit.up(s);
					Actor jorin = Ring.jorin(s, true);
					jorin.at(Where.map(691.0, 16.5, 376.2, 150.0F));
					jorin.pose(Actor.Pose.STAND).hold("helm");
				})
				// The whole ring from above, and two very small people in it. Then it runs through all of it.
				.shot(84, Point.at(706.0, 28.4, 354.6), Point.at(690.6, 16.6, 375.4), Point.at(704.8, 27.6, 356.0), Point.at(690.6, 16.6, 375.4)).fov(0.8)
				.show(14, s -> s.sound("voyage.singer_deep", null, 1.4F, 0.6F))
				.show(22, s -> s.shake(0.5, 60))
				.show(26, s -> s.effect("dust", new Vec3(697.0, 27.0, 364.0), 1.6))
				.show(38, s -> s.effect("dust", new Vec3(688.0, 26.0, 370.0), 1.8))
				.show(52, s -> s.effect("dust", new Vec3(694.0, 25.0, 378.0), 1.4))
				.shot(70, Point.at(692.6, 17.4, 366.4), Point.from("choir.pillar.3", 0.0, 3.0, 3.0), Point.at(692.4, 17.6, 365.8), Point.from("choir.pillar.3", 0.0, 4.0, 3.0)).fov(0.84).shake(0.2)
				.show(4, s -> {
					s.showNow("choir.tone.2", true);
					s.showNow("choir.tone.3", true);
					s.showNow("choir.tone.4", true);
					s.sound("voyage.stone_2", null, 1.4F, 0.9F);
				})
				.show(14, s -> s.sound("voyage.stone_3", null, 1.4F, 0.9F))
				.show(24, s -> s.sound("voyage.stone_wrong", null, 1.4F, 0.7F))
				.show(26, s -> s.sound("voyage.quake", null, 1.2F, 1.0F))
				.shot(100, Point.by("jorin", -0.9, 1.72, 1.7), Point.by("jorin", 0.0, 1.62, 0.0), Point.by("jorin", -0.8, 1.7, 1.55), Point.by("jorin", 0.0, 1.62, 0.0)).fov(0.6).shake(0.08)
				.say(4, "jorin", "m5.quake.1")
				.say(50, "jorin", "m5.quake.2")
				.shot(76, Point.at(687.2, 17.8, 377.2), Point.at(690.2, 17.2, 375.0), Point.at(687.4, 17.7, 376.8), Point.at(690.2, 17.2, 375.0)).fov(0.8).shake(0.15)
				.at(6, s -> with(s, "jorin", a -> a.act("serve")))
				.at(26, Ring::back)
				.say(8, "jorin", "m5.quake.3")
				.shot(36, Point.by("", -0.8, 1.7, 1.9), Point.by("", 0.0, 1.55, 0.0)).fov(0.66)
				.say(2, "me", "m5.quake.4")
				.shot(110, Point.at(689.4, 17.7, 372.4), Point.near("jorin", 0.0, 1.5, 0.0), Point.at(689.4, 17.8, 371.4), Point.near("jorin", 0.0, 1.5, 0.0)).fov(0.74).shake(0.15)
				.at(4, s -> with(s, "jorin", a -> a.act("handsup")))
				.at(20, s -> with(s, "jorin", a -> {
					a.look = "jorin";
					a.hold("").act("");
				}))
				.say(26, "jorin", "m5.quake.5")
				.at(109, s -> {
					s.showNow("choir.tone.2", false);
					s.showNow("choir.tone.3", false);
					s.showNow("choir.tone.4", false);
				});
	}

	/** The last bit nobody could have jumped. */
	private static Film hand() {
		return Film.of("m5.hand").stand(s -> Where.map(652.6, 45.9, 312.9, 178.0F)).end(s -> Where.map(645.2, 47.0, 310.6, -60.0F)).music("none")
				.at(0, s -> {
					Mission5Crew.top(s);
					Sit.gesture(s, 2);
				})
				.shot(40, Point.at(650.2, 49.2, 309.4), Point.near("", 0.0, 1.0, 0.0), Point.at(650.4, 49.0, 309.6), Point.near("", 0.0, 0.8, 0.0)).fov(0.84).shake(0.3)
				.at(4, Cages::drops)
				.show(4, s -> s.sound("voyage.wood_break", null, 1.4F, 0.7F))
				.show(6, s -> s.sound("voyage.rope_creak", null, 1.4F, 0.5F))
				.show(30, s -> s.sound("voyage.crab_slam", Where.map(652.0, 21.0, 314.0, 0.0F).at(), 2.0F, 0.5F))
				.black(34)
				.show(4, s -> s.sound("voyage.breath", null, 1.4F, 1.0F))
				.at(20, s -> {
					Sit.gesture(s, 0);
					Cages.calm(s);
				});
	}
}
