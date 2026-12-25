package com.phiro.sabercraft.voyage.quest.m4;

import java.util.List;

import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Sight;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the fort through the field glass: what there is to see, and what somebody who knows it says to it. */
public final class Watch {
	/** Where one lies with the glass. */
	public static final Where PLACE = Where.map(372.6, 135.0, 85.5, -42.0F);
	private static final List<String> WAYS = List.of("crane", "gate", "cliff");
	private static final double FAR = 130.0;
	/** Over the hall where they eat. */
	private static final net.minecraft.world.phys.Vec3 CHIMNEY = new net.minecraft.world.phys.Vec3(413.5, 125.4, 92.5);
	private static final Sight SIGHT = new Sight("m4.saw.")
			.add("crane", s -> new net.minecraft.world.phys.Vec3(391.0, 122.6, 91.0), FAR, 3.6, 16, s -> says(s, "crane"))
			.add("gate", "fort.gate", -2.0, 4.0, 0.0, FAR, 3.0, 16, s -> says(s, "gate"))
			.add("cliff", "fort.cliff", 4.0, 0.0, 0.0, FAR, 4.0, 16, s -> says(s, "cliff"))
			.add("wall", Watch::wall, FAR, 1.8, 14, s -> says(s, "wall"))
			.add("power", "fort.distract.generator", 0.0, 2.0, 0.0, FAR, 2.4, 16, s -> says(s, "power"))
			.add("shed", "fort.distract.kennel", 0.0, 1.4, 0.0, FAR, 2.2, 16, s -> says(s, "shed"))
			.add("pad", "fort.pad", -7.0, 1.5, 0.0, FAR, 4.0, 16, s -> says(s, "pad"))
			.add("mess", s -> CHIMNEY.add(0.0, 1.0, 0.0), FAR, 2.6, 16, s -> says(s, "mess"))
			.add("captain", s -> s.actor("stroud") == null ? null : s.actor("stroud").eye(), FAR, 1.9, 14, s -> says(s, "captain"));

	private Watch() {
	}

	private static net.minecraft.world.phys.Vec3 wall(VoyageSession s) {
		return s.actor("g.wall.1") == null ? null : s.actor("g.wall.1").eye();
	}

	private static void says(VoyageSession s, String what) {
		s.bark("hale", "m4.saw." + what);
		s.sound("voyage.ui_tick");
		s.timer("m4.says", 78);
		s.timer("m4.nudge", 420);
	}

	/** It lies there to be taken. */
	public static void lies(VoyageSession s) {
		s.spot("m4.glass", PLACE.at().add(0.0, 0.9, 0.3)).radius(0.9F);
	}

	/** Takes the glass, there where one sees most. */
	public static void take(VoyageSession s) {
		s.tp(PLACE.facing(s.player().getYRot()));
		s.set("tmp.glass");
		s.unspot("m4.glass");
		s.spot("m4.glass.down", s.eye()).radius(3.0F).secret().then(Watch::down);
		s.timer("m4.nudge", 420);

		if (s.every("m4.glass.hint", 100000)) {
			s.hint("hint.m4.glass");
		}
	}

	public static void down(VoyageSession s) {
		s.unset("tmp.glass");
		s.unspot("m4.glass.down");
		lies(s);
	}

	public static void tick(VoyageSession s) {
		Fights.truce(s, 60);

		if (s.age() % 14 == 3) {
			s.effect("steam", CHIMNEY, 1.6);
		}

		if (!s.has("tmp.glass")) {
			return;
		}

		if (!s.timer("m4.says")) {
			SIGHT.tick(s);
		}

		if (!s.timer("m4.nudge") && !s.timer("m4.says")) {
			s.timer("m4.nudge", 420);
			s.bark("hale", "m4.look." + missing(s));
		}
	}

	private static String missing(VoyageSession s) {
		for (String way : WAYS) {
			if (!s.has("m4.saw." + way)) {
				return way;
			}
		}

		return "weak";
	}

	public static boolean ways(VoyageSession s) {
		return s.has("m4.saw.crane") && s.has("m4.saw.gate") && s.has("m4.saw.cliff");
	}

	public static boolean weak(VoyageSession s) {
		return SIGHT.count(s) - (int) WAYS.stream().filter(way -> s.has("m4.saw." + way)).count() >= 2;
	}

	/** Enough was seen, and he has said what there is to say to the last of it. */
	public static boolean enough(VoyageSession s) {
		return ways(s) && weak(s) && !s.timer("m4.says");
	}
}
