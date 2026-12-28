package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Residents;
import com.phiro.sabercraft.voyage.Skies;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.Wildlife;

/** Phase 34: after midnight: a burnt quay, everybody on it, and somebody who counts them three times. */
final class Heads {
	/** Those she cannot see from where she stands: found by going there. */
	private record Missing(String id, Vec3 at) {
	}

	private static final List<Missing> MISSING = List.of(
			new Missing("speeder", new Vec3(317.4, 86.0, 267.4)), new Missing("enemies", new Vec3(326.8, 86.0, 261.0)), new Missing("debt", new Vec3(309.8, 86.0, 275.6)),
			new Missing("asleep", new Vec3(307.2, 86.0, 263.2)), new Missing("boards", new Vec3(331.4, 86.0, 266.4)));

	private static final List<Where> TIRED = List.of(
			Where.map(311.8, 86.0, 264.6, 200.0F), Where.map(314.8, 86.0, 273.4, 150.0F), Where.map(322.6, 86.0, 264.4, 20.0F),
			Where.map(321.6, 86.0, 271.4, 200.0F), Where.map(326.4, 86.0, 270.6, -90.0F), Where.map(317.1, 86.0, 261.4, 10.0F));

	private Heads() {
	}

	static void stages(Quest quest) {
		Night.at(quest, "heads", 0.7, 1.1F)
				.at(s -> Where.map(334.9, 86.0, 264.9, 90.0F))
				.music("music.voyage_farewell")
				.goal(Heads::way)
				.enter(Heads::morning)
				.talk("sefa", s -> all(s) ? "m8.heads.sum" : "m8.heads.go")
				.talk("mira", "m8.heads.mira")
				.talk("dax", "m8.heads.dax")
				.part("found", Heads::all)
				.tick(s -> {
					for (Missing one : MISSING) {
						if (!s.has("m8.found." + one.id) && s.near(one.at, 4.2)) {
							s.set("m8.found." + one.id);
							s.add("m8.found", 1);
							s.sound("voyage.ui_note", null, 0.5F, 1.0F);
							s.bark(speaker(s, one.id), "m8.found." + one.id + (one.id.equals("boards") && s.has("c2.oswin.dead") ? ".long" : ""));
						}
					}

					if (s.has("m8.counted") && !s.talking() && !s.has("tmp.m8.over")) {
						s.set("tmp.m8.over");
						s.fade(40, 60, 30, "m8.three");
						s.after(44, () -> {
							s.tideFree();
							Town.clear(s);
							// The town is everybody's again.
							Skies.quiet(s, false);
							Wildlife.quiet(s, false);
							Residents.quiet(s, false);
							s.tp(Where.of("town.harbour.guest"));
							s.set("tmp.m8.finish");
						});
					}
				})
				.until("tmp.m8.finish");
	}

	private static boolean all(VoyageSession s) {
		return MISSING.stream().allMatch(one -> s.has("m8.found." + one.id));
	}

	private static String speaker(VoyageSession s, String id) {
		return switch (id) {
			case "speeder" -> "juna";
			case "enemies" -> "m8.broom";
			case "debt" -> "hesk";
			case "asleep" -> "m8.sleeper.0";
			default -> "oda";
		};
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		if (all(s)) {
			Actor sefa = s.actor("sefa");
			return sefa == null ? null : sefa.pos().add(0.0, 2.3, 0.0);
		}

		Vec3 best = null;

		for (Missing one : MISSING) {
			if (!s.has("m8.found." + one.id) && (best == null || s.pos().distanceToSqr(one.at) < s.pos().distanceToSqr(best.add(0.0, -2.0, 0.0)))) {
				best = one.at.add(0.0, 2.0, 0.0);
			}
		}

		return best;
	}

	private static void morning(VoyageSession s) {
		Town.clear(s);

		for (com.phiro.sabercraft.voyage.fight.Mate mate : List.copyOf(Companions.all(s))) {
			Companions.leave(s, mate.actor.key);
		}

		Town.clear(s);
		Night.lamps(s, true);
		s.show("town.damaged", true);
		Actor sefa = s.cast("sefa", Where.map(336.4, 86.0, 262.2, 40.0F));
		sefa.hold("book");
		sefa.act("write");

		// Nine people came on this.
		Actor speeder = Town.thing(s, "m8.speeder", "speeder:0", Where.map(318.8, 86.0, 268.8, 8.0F));
		speeder.solid = true;
		Actor juna = s.cast("juna", Where.map(317.6, 86.0, 267.9, 60.0F));
		juna.pose(Actor.Pose.GROUND);
		row(s, "m8.nine", new String[] {"woman:4", "child:12", "old:4", "man:2", "child:9"}, 314.8, 265.6, 1.05, 0.12, -10.0F);

		// A helmet between them, upside down; somebody drinks out of it.
		Actor soldier = Town.thing(s, "m8.bare", "prisoner:14", Where.map(326.2, 86.0, 260.4, 0.0F));
		soldier.pose(Actor.Pose.GROUND);
		Actor broom = Town.thing(s, "m8.broom", "woman:5", Where.map(327.4, 86.0, 260.4, 10.0F));
		broom.pose(Actor.Pose.GROUND);
		broom.hold("mug");

		s.cast("hesk", Where.map(309.0, 86.0, 275.4, -80.0F)).act("weigh");
		Actor owes = Town.thing(s, "m8.owes", "man:7", Where.map(310.6, 86.0, 275.5, 80.0F));
		owes.pose(Actor.Pose.GROUND).act("warm");

		Actor rorrak = s.cast("rorrak", Where.map(306.8, 86.0, 262.6, -90.0F));
		rorrak.pose(Actor.Pose.GROUND).act("sleep");

		for (int i = 0; i < 3; i++) {
			Actor child = Town.thing(s, "m8.sleeper." + i, "child:" + (3 + i * 5), Where.map(307.3 + i % 2 * 0.5, 86.0, 261.9 + i * 0.7, -90.0F));
			child.pose(Actor.Pose.GROUND).act(i == 0 ? "" : "sleep");
		}

		Actor oda = s.cast("oda", Where.map(331.5, 86.0, 266.4, 120.0F));
		oda.pose(Actor.Pose.GROUND);
		oda.act(s.has("c2.oswin.dead") ? "paint" : "");
		Town.thing(s, "m8.boards", "prop:driftwood_big", Where.map(329.9, 86.0, 266.2, 70.0F));

		s.cast("mira", Where.map(334.2, 86.0, 262.0, -20.0F)).hold("datapad");
		s.cast("dax", Where.map(329.2, 86.0, 263.2, -90.0F)).act("");

		if (!Taken.child(s)) {
			Actor elin = s.cast("elin", ELIN);
			elin.pose(Actor.Pose.SIT);
			s.cast("pip", Where.map(339.7, 86.0, 267.3, -60.0F)).act("handhold");
		} else {
			s.cast("wenna", Where.map(343.4, 86.0, 259.3, -90.0F)).act("listen");
			s.cast("pip", Where.map(339.7, 86.0, 267.3, -60.0F)).pose(Actor.Pose.GROUND);
			Town.thing(s, "m8.pebbles", "prop:shells", Where.map(341.45, 86.0, 266.6, 90.0F));
		}

		if (s.has("c2.hale.saved")) {
			s.cast("hale", Where.map(349.0, 86.0, 264.4, -90.0F));
		}

		for (int i = 0; i < 6; i++) {
			Actor one = Town.thing(s, "m8.tired." + i, List.of("docker:4", "farmer:5", "old:7", "woman:9", "fisher:4", "man:3").get(i), TIRED.get(i));
			one.pose(Actor.Pose.GROUND).act(i % 3 == 0 ? "warm" : i % 3 == 1 ? "sleep" : "");
		}

		if (!s.restored()) {
			s.fade(1, 10, 40, "");
			s.after(60, () -> s.bark("sefa", "m8.heads.1"));
			s.after(420, () -> s.radio("ansa", s.has("c2.infirmary") ? "m8.heads.beds" : "m8.heads.doors"));
		}
	}

	private static final Where ELIN = Where.map(342.12, 86.0, 266.5, 90.0F);

	private static void row(VoyageSession s, String group, String[] looks, double x, double z, double dx, double dz, float yaw) {
		for (int i = 0; i < looks.length; i++) {
			Actor one = Town.thing(s, group + "." + i, looks[i], Where.map(x + dx * i, 86.0, z + dz * i, yaw));
			one.pose(Actor.Pose.GROUND);
		}
	}
}
