package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.force.Movable;

/**
 * Phase 34: the barricade at the end of the market. A row of people hands on whatever can be
 * carried; four things nobody can carry are moved by the player, one of them only when its owner
 * has let go of it.
 */
final class Barricade {
	private static final String ID = "barricades";

	/** A heavy thing: its look, where it stands, where it belongs, its weight, half its width and its height. */
	private record Load(int number, String look, Where from, Where to, double weight, double half, double high) {
	}

	private static final List<Load> LOADS = List.of(
			new Load(1, "prop:crate_imperial:1", Where.map(296.6, 86.0, 258.2, 100.0F), Where.map(301.4, 86.0, 263.0, 90.0F), 1.0, 0.7, 0.9),
			new Load(2, "prop:wardrobe", Where.map(290.4, 86.0, 266.8, 180.0F), Where.map(301.4, 86.0, 264.55, -90.0F), 1.2, 0.6, 2.2),
			new Load(3, "prop:stove_iron", Where.map(292.8, 86.0, 259.4, 0.0F), Where.map(301.4, 86.0, 265.85, -90.0F), 1.5, 0.55, 1.2),
			new Load(4, "prop:anchor", Where.map(308.4, 86.0, 265.3, 30.0F), Where.map(302.5, 86.0, 267.2, -90.0F), 1.7, 0.7, 1.5));

	/** Where those stand who hand things on. */
	private static final List<Where> ROW = List.of(
			Where.map(290.2, 86.0, 263.5, -90.0F), Where.map(292.6, 86.0, 263.6, -90.0F), Where.map(295.0, 86.0, 263.5, -90.0F), Where.map(297.4, 86.0, 263.4, -90.0F));

	private Barricade() {
	}

	static void stages(Quest quest) {
		Afternoon.at(quest, ID, Afternoon.task(ID))
				.goal(Barricade::way)
				.enter(Barricade::begin)
				.talk("marl", "m8.barricades.marl")
				.talk("m8.owner", s -> s.has("m8.b.coat") ? "m8.barricades.owner.again" : "m8.barricades.owner")
				.talk("rorrak", "m8.barricades.rorrak")
				.part("placed", s -> placed(s) == LOADS.size())
				.tick(Barricade::tick);
	}

	private static void begin(VoyageSession s) {
		s.cast("marl", Afternoon.task(ID).at()).act("think");
		Actor owner = s.cast("m8.owner", "woman:6", Where.map(291.4, 86.0, 268.1, 145.0F)).named("who.m8.owner");
		owner.act(s.has("m8.b.coat") || s.has("m8.b.2") ? "crossed" : "touch");
		Actor rorrak = s.cast("rorrak", Where.map(305.45, 86.0, 262.5, 90.0F));
		rorrak.act("push");
		row(s);

		for (Load load : LOADS) {
			boolean there = s.has("m8.b." + load.number);
			Movable movable = Force.movable(s, "m8.load." + load.number, load.look, there ? load.to : load.from, load.weight)
					.size(load.half, load.high);
			movable.actor.attentive = false;

			if (!there) {
				movable.to(load.to, x -> settled(x, load));
			}
		}

		if (!s.restored()) {
			s.hint("hint.m8.load");
		}
	}

	private static void row(VoyageSession s) {
		boolean freed = s.count("c2.prisoners") > 0;
		List<String> looks = freed ? List.of("docker:3", "prisoner:2", "woman:3", "prisoner:5") : List.of("docker:3", "farmer:2", "woman:3", "docker:9");

		for (int i = 0; i < ROW.size(); i++) {
			Actor one = Town.thing(s, "m8.row." + i, looks.get(i), ROW.get(i));
			one.act("serve");
		}

		Town.carries(s, "m8.walk.1", "child:9", "basket", Where.map(284.6, 86.0, 266.0, -90.0F), Where.map(289.2, 86.0, 263.6, -90.0F), 1.9);
		Town.carries(s, "m8.walk.2", "old:3", "bucket", Where.map(281.8, 86.0, 259.8, -90.0F), Where.map(298.8, 86.0, 261.4, -90.0F), 1.2);
	}

	private static void settled(VoyageSession s, Load load) {
		s.set("m8.b." + load.number);
		Actor owner = s.actor("m8.owner");

		if (load.number == 2 && owner != null) {
			// (What she had her hand on stands at the barricade now.)
			owner.act("crossed");
		}

		s.sound("voyage.wood_break", load.to.at(), 0.6F, 0.7F);
		s.effect("dust", load.to.at(), 1.0);
		s.after(16, () -> s.bark(load.number == 2 ? "m8.owner" : "marl", "m8.load." + load.number));
	}

	private static int placed(VoyageSession s) {
		return (int) LOADS.stream().filter(load -> s.has("m8.b." + load.number)).count();
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		Vec3 best = null;

		for (Load load : LOADS) {
			Movable movable = Force.movable(s, "m8.load." + load.number);

			if (movable != null && !s.has("m8.b." + load.number)) {
				Vec3 at = movable.held() ? load.to.at().add(0.0, 1.0, 0.0) : movable.actor.pos().add(0.0, load.high + 0.7, 0.0);

				if (movable.held()) {
					return at;
				}

				if (best == null || s.pos().distanceToSqr(at) < s.pos().distanceToSqr(best)) {
					best = at;
				}
			}
		}

		return best;
	}

	private static void tick(VoyageSession s) {
		hands(s);
		Movable wardrobe = Force.movable(s, "m8.load.2");

		if (wardrobe != null && !s.has("m8.b.coat")) {
			// It is not to be taken from under her hands.
			if (wardrobe.held()) {
				wardrobe.release();

				if (!s.talking()) {
					s.talk("m8.barricades.owner", "m8.owner");
				}
			}

			if (wardrobe.actor.distance(LOADS.get(1).from.at()) > 0.3) {
				wardrobe.reset();
			}
		}

		if (placed(s) == LOADS.size() && !s.has("tmp.m8.end") && !s.talking()) {
			s.set("tmp.m8.end");
			// The rest is done by all of them.
			s.after(40, () -> s.bark("marl", "m8.load.end"));
			s.after(110, () -> {
				s.fade(12, 34, 18, "");

				for (int i = 0; i < 6; i++) {
					s.after(14 + i * 7, () -> s.sound("voyage.hammer", LOADS.get(0).to.at(), 1.0F, 0.8F + s.random.nextFloat() * 0.4F));
				}
			});
			s.after(130, () -> {
				Town.clear(s, "marl");
				s.show("town.barricades", true);
			});
			s.after(176, () -> Afternoon.done(s, ID));
		}
	}


	/** What goes from hand to hand along the row. */
	private static void hands(VoyageSession s) {
		if (!s.every("m8.hands", 34) || s.has("tmp.m8.end")) {
			return;
		}

		int step = s.add("tmp.m8.hand", 1);

		for (int i = 0; i < ROW.size(); i++) {
			Actor one = s.actor("m8.row." + i);

			if (one != null) {
				boolean has = (step + ROW.size() - i) % 2 == 0;
				one.hold(has ? i % 2 == 0 ? "crate" : "basket" : "");
				one.act(has ? "" : "serve");
			}
		}
	}
}
