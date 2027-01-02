package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Lamps;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Residents;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Battle;
import com.phiro.sabercraft.voyage.fight.Foe;

/**
 * Phase 34: the first front. The fog comes over the edge of the quay, very quietly; then what lives
 * in it. Two lamps to stand between, one of which does not last; somebody out on the south side who
 * calls; and at the slipway those from below, with something behind them that is no dog.
 */
final class QuayFront {
	private static final Where START = Where.map(322.6, 86.0, 264.8, -90.0F);
	private static final List<Where> OUT = List.of(
			Where.map(338.4, 86.0, 263.4, 90.0F), Where.map(340.2, 86.0, 266.2, 90.0F), Where.map(336.8, 86.0, 265.2, 90.0F), Where.map(326.6, 86.0, 274.6, 150.0F));
	/** Behind the gap beside what bars the market's end. */
	private static final Where BEHIND = Where.map(298.6, 86.0, 262.3, 100.0F);
	private static final Plea.Case FISHER = new Plea.Case("fisher", "fisher:6", "rod", Where.map(329.0, 86.0, 287.0, 60.0F), BEHIND, 2, Where.map(330.4, 86.0, 292.6, 170.0F));
	/** At the head of the slipway, where the gap is that the barricade leaves. */
	private static final Where SLIP = Where.map(308.5, 86.0, 277.2, -90.0F);
	/** Where those from below come up, and where they run to. */
	private static final List<Where> UP = List.of(Where.of("town.slip.middle"), Where.map(312.5, 85.0, 277.2, 90.0F), SLIP, Where.map(306.4, 86.0, 274.6, 180.0F), Where.map(305.6, 86.0, 268.6, 180.0F), BEHIND, Night.SHELTER, Night.WITHIN);

	private QuayFront() {
	}

	static void stages(Quest quest) {
		Night.at(quest, "quay", 20.6, Night.EDGE)
				.at(s -> START)
				.music("none")
				.goal(QuayFront::way)
				.enter(QuayFront::post)
				.part("lamp", s -> Lamps.lit(s, Town.lamp(8)), s -> s.has("tmp.m8.dim"))
				.part("fisher", s -> s.has("m8.saved.fisher"), s -> s.has("tmp.m8.plea.fisher"))
				.tick(QuayFront::holds)
				.until(s -> s.has("tmp.m8.held") && !s.talking());

		Night.at(quest, "slip", 21.0, Night.EDGE + 0.02F)
				.at(s -> Where.map(316.7, 86.0, 274.3, -38.0F))
				.armed()
				.music("music.voyage_tide")
				.goal(QuayFront::slipway)
				.enter(QuayFront::slip)
				.tick(QuayFront::climbs)
				.until(s -> s.has("tmp.m8.up") && !s.talking());
	}

	private static void post(VoyageSession s) {
		Town.clear(s);
		// (More than an hour has gone by since they all stood here together: everyone has gone to their place meanwhile.)
		Residents.settle(s);
		Night.lamps(s, true);
		Lamps.put(s, Town.lamp(7), true);
		Lamps.put(s, Town.lamp(8), true);
		s.unset("tmp.m8.dim");
		Night.posted(s, "mira", Where.map(321.0, 86.0, 266.8, -90.0F));
		s.actor("mira").hold("pistol");
		Night.defender(s, "m8.d1", "docker:4", "thug", "harpoon", Where.map(326.6, 86.0, 262.6, -90.0F));
		Night.defender(s, "m8.d2", "woman:5", "thug", "broom", Where.map(326.2, 86.0, 267.6, -90.0F));
		boolean high = s.has("c2.barricades");
		Actor shot = Night.defender(s, "m8.d3", "fisher:4", "gunman", "rifle", Where.map(323.6, high ? 88.5 : 86.0, high ? 261.6 : 262.0, -90.0F));

		if (high) {
			// On top of the container there is no room to step aside.
			Fights.guard(shot);
		}

		Actor sefa = s.cast("sefa", Where.map(318.6, 86.0, 263.2, -70.0F));
		sefa.hold("book");
		sefa.act("write");

		// The first of them is only looking.
		Actor first = Fights.creature(s, "m8.first", "fogjaw", Where.map(338.6, 86.0, 264.9, 90.0F));
		Fights.calm(first);
		first.safe = true;
		first.attentive = false;
		s.after(20, () -> s.walk(first, Where.map(333.4, 86.0, 264.9, 90.0F), 0.9, null));
		s.after(60, () -> s.bark("m8.d1", "m8.quay.1"));
		s.after(112, () -> s.bark("mira", "m8.quay.2"));
		s.after(176, () -> s.bark("m8.d2", "m8.quay.3"));
		s.after(196, () -> s.sound("voyage.jaw_growl", first.eye(), 0.7F, 0.6F));
		s.after(236, () -> {
			Night.bell(s, 1);
			first.safe = false;
			Fights.group(first, "m8.q1");
			Fights.attack(first);
			Fights.wave(s, "m8.q1", "fogjaw", Night.wave(s, 3), OUT);
			s.set("tmp.m8.on");
			s.music("music.voyage_tide");
			s.hint("hint.m8.light");
		});
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		if (s.has("tmp.m8.dim") && !Lamps.lit(s, Town.lamp(8))) {
			return Where.of(Town.lamp(8)).at().add(0.0, 2.6, 0.0);
		}

		return s.has("tmp.m8.plea.fisher") && !s.has("m8.saved.fisher") && !s.has("m8.lost.fisher") ? FISHER.at().at().add(0.0, 2.4, 0.0) : null;
	}

	private static void holds(VoyageSession s) {
		if (!s.has("tmp.m8.on")) {
			return;
		}

		if (!s.has("tmp.m8.dim") && (Fights.alive(s, "m8.q1") <= 2 && s.age() > 330 || s.age() > 700)) {
			s.set("tmp.m8.dim");

			if (s.has("c2.lamps")) {
				// (Full to the brim: it only gutters.)
				Lamps.out(s, Town.lamp(8));
				s.after(50, () -> Lamps.light(s, Town.lamp(8), false));
				s.bark("m8.d2", "m8.quay.oil");
			} else {
				Lamps.out(s, Town.lamp(8));
				s.sound("voyage.lamp_out", Where.of(Town.lamp(8)).at(), 1.4F, 1.0F);
				s.bark("m8.d2", "m8.quay.lamp");
			}

			s.after(90, () -> Plea.begin(s, FISHER));
		}

		Plea.tick(s, FISHER);

		if (s.has("tmp.m8.dim") && Fights.alive(s, "m8.q1") == 0 && (s.has("m8.saved.fisher") || s.has("m8.lost.fisher")) && !s.has("tmp.m8.still")) {
			s.set("tmp.m8.still");
			// A breath: nobody trusts it.
			s.music("none");
			s.after(50, () -> s.bark("m8.d1", "m8.quay.4"));
			s.after(110, () -> s.bark("sefa", s.has("m8.saved.fisher") ? "m8.quay.5" : "m8.quay.5b"));
			s.after(190, () -> {
				s.sound("voyage.whistle", SLIP.at(), 2.0F, 0.9F);
				s.overhear("sefa", "m8.quay.6");
				s.set("tmp.m8.held");
			});
		}
	}

	// --- The slipway ---------------------------------------------------------------------------------------------------

	private static @Nullable Vec3 slipway(VoyageSession s) {
		if (!s.has("tmp.m8.crab")) {
			return SLIP.at().add(0.0, 1.6, 0.0);
		}

		Actor crab = s.actor("m8.crab");
		return crab == null || crab.down() || s.near(crab.pos(), 8.0) ? null : crab.pos().add(0.0, 2.8, 0.0);
	}

	private static void slip(VoyageSession s) {
		Night.lamps(s, true);
		Lamps.put(s, Town.lamp(9), true);
		off(s);
		Night.posted(s, "mira", Where.map(317.4, 86.0, 272.6, 60.0F));

		// Bo's boat lies below in the fog, between them and what is out there.
		Actor boat = Town.thing(s, "m8.bo.boat", "fogboat", Where.map(336.4, VoyageSession.tideHeight(Night.EDGE) - 2.0, 281.4, 80.0F));
		boat.solid = true;
		Actor bo = s.cast("bo", Where.map(336.0, VoyageSession.tideHeight(Night.EDGE) - 1.4, 281.4, 90.0F));
		bo.hold("lantern");

		boolean boats = s.has("c2.boats");
		List<String> looks = boats
				? List.of("woman:2", "child:3", "man:6", "old:3", "child:8", "farmer:3", "woman:8", "docker:8", "child:5", "old:6")
				: List.of("woman:2", "child:3", "man:6", "old:3", "child:8");
		s.after(20, () -> Night.run(s, "m8.fam", looks, UP, boats ? 16 : 26));
		s.after(26, () -> s.overhear("bo", boats ? "m8.slip.1" : "m8.slip.1b"));
		s.after(110, () -> s.bark("m8.fam.3", "m8.slip.2"));

		if (s.done("s3")) {
			Actor seventeen = s.cast("seventeen", Where.of("town.slip.middle").plus(0.0, 0.0, 1.5));
			seventeen.hold("crate");
			s.after(70, () -> s.walk(seventeen, Where.map(306.4, 86.0, 278.6, -60.0F), 2.6, () -> s.bark("seventeen", "m8.slip.17")));
		}

		s.after(boats ? 210 : 170, () -> crab(s));
	}

	/** The first of the beasts, if it still sits there: back into the fog. */
	private static void off(VoyageSession s) {
		Actor first = s.actor("m8.first");

		if (first == null || s.restored() || !Battle.watched(s, first.pos())) {
			s.dismiss("m8.first");
		} else if (!first.down()) {
			s.walk(first, Town.away(s, first.pos(), s.pos(), 12.0), 6.0, () -> s.gone("m8.first"));
		}
	}

	private static void crab(VoyageSession s) {
		s.set("tmp.m8.crab");
		Vec3 below = Where.of("town.slip.middle").at();
		s.sound("voyage.crab_wake", below, 2.0F, 0.8F);
		s.shake(0.35, 24);
		Actor crab = Fights.foe(s, "m8.crab", "limecrab", Where.of("town.slip.middle").facing(90.0F));
		Fights.group(crab, "m8.slip");
		Fights.tough(crab, Night.help(s) ? 0.7F : s.has("c2.nets") ? 1.3F : 1.0F, 1.0F);
		Fights.attack(crab);

		if (s.has("c2.nets")) {
			s.bark("bo", "m8.slip.net");
		} else {
			s.bark("mira", "m8.slip.crab");
		}
	}

	private static void climbs(VoyageSession s) {
		Exodus.tick(s);

		if (!s.has("tmp.m8.crab") || s.has("tmp.m8.calm")) {
			return;
		}

		Actor crab = s.actor("m8.crab");

		if (crab != null && !crab.down()) {
			// The net comes down on it as soon as it is beneath.
			if (s.has("c2.nets") && !s.has("tmp.m8.netted") && crab.distance(SLIP.at()) < 4.6) {
				s.set("tmp.m8.netted");
				Nets.drop(s, crab);

				s.sound("voyage.cloth_flap", crab.pos(), 1.6F, 0.7F);
				s.sound("voyage.rope_creak", crab.pos(), 1.6F, 0.8F);

				if (crab.brain instanceof Foe foe) {
					foe.stun(s, 110);
				}

				s.hint("hint.m8.net");
			}

			Actor net = s.actor("m8.net.over");

			if (net != null && net.track() != null) {
				net.progress = Math.min(1.0F, net.progress + 1.0F / 9.0F);
			}

			// (Not while it still comes down: it would be here and there at once.)
			if (s.has("tmp.m8.netted") && net != null && net.track() == null) {
				net.progress = 1.0F;
				net.x = crab.x;
				net.y = crab.y;
				net.z = crab.z;
				net.yaw = crab.yaw;
			}

			return;
		}

		s.set("tmp.m8.calm");
		s.music("none");
		s.shake(0.4, 16);
		s.after(56, () -> s.bark("bo", "m8.slip.3"));
		s.after(116, () -> s.bark("sefa", s.has("c2.boats") ? "m8.slip.4" : "m8.slip.4b"));
		s.after(200, () -> {
			Night.bell(s, 2);
			s.after(66, () -> s.bark("mira", s.has("c2.bell") ? "m8.slip.5" : "m8.slip.5b"));
			s.after(120, () -> s.set("tmp.m8.up"));
		});
	}

}
