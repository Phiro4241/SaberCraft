package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Games;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the infirmary. Camp beds out of a store that is locked, carried through the town by two
 * and two; then a lesson with ribbons in three colours on people who only play at being hurt. One
 * of them does not play.
 */
final class Beds {
	private static final String ID = "infirmary";
	private static final Where STORE = Where.of("town.checkpoint.store");
	private static final Where DOOR = Where.of("town.medic");
	/** Between the beds, where she gives her lesson. */
	private static final Where WARD = Where.map(284.6, 87.0, 221.4, 20.0F);
	/** Where the new beds are put for the time being. */
	private static final double[] PLACES = {279.6, 281.3, 286.0};

	private Beds() {
	}

	static void stages(Quest quest) {
		Afternoon.at(quest, ID, Afternoon.task(ID))
				.goal(Beds::way)
				.enter(Beds::begin)
				.talk("ansa", s -> s.has("m8.i.open") ? "m8.infirmary.ribbons" : "m8.infirmary.wait")
				.talk("wenna", s -> s.has("m8.i.open") ? null : "m8.wenna")
				.talk("hale", s -> s.has("m8.i.open") ? null : "m8.hale")
				.use("m8.store", s -> Games.open(s, "slice", "m8.store", 2, x -> {
					x.set("m8.i.open");
					x.unspot("m8.store");
					x.sound("voyage.door_heavy", STORE.at(), 1.0F, 1.1F);
					x.after(12, () -> carried(x));
				}))
				.part("beds", "m8.i.open")
				.part("ribbons", s -> s.has("m8.i.taught"), s -> s.has("m8.i.open"))
				.tick(Beds::tick);
	}

	private static void begin(VoyageSession s) {
		s.cast("ansa", "town.medic.desk").act("write");

		if (!s.has("m8.i.open")) {
			s.spot("m8.store", STORE.at().add(0.0, 1.2, 0.0)).text("m8.store").radius(0.9F);
			s.cast("wenna", Crew.WENNA).act("listen");

			if (s.has("c2.hale.saved")) {
				s.cast("hale", Crew.HALE).act("mend");
			}
		} else {
			if (s.restored()) {
				carried(s);
			}

			patients(s);
		}
	}

	/** Those who offered themselves to be practised on. */
	private static void patients(VoyageSession s) {
		s.cast("ansa", WARD).act("write");
		s.cast("pip", "town.medic.bed1.bed").pose(Actor.Pose.LIE);
		s.cast("merrit", Where.map(283.78, 87.18, 219.5, -90.0F)).pose(Actor.Pose.SIT);
		s.cast("wenna", Where.map(286.4, 87.0, 221.0, 80.0F)).act("listen");

		if (s.has("c2.hale.saved")) {
			s.cast("hale", Where.map(281.6, 87.0, 221.0, -80.0F)).act("crossed");
		} else {
			s.cast("m8.docker", "docker:5", Where.map(281.6, 87.0, 221.0, -80.0F)).named("who.m8.docker").act("crossed");
		}
	}

	/** Four beds on their way through the town, each between two people. */
	private static void carried(VoyageSession s) {
		List<String> looks = List.of("docker:2", "woman:2", "man:5", "docker:8", "farmer:4", "woman:8");
		s.bark("me", "m8.beds.go");

		for (int i = 0; i < 3; i++) {
			int bed = i;
			// (One after the other: the store has one door.)
			s.after(10 + i * 90, () -> {
				Actor front = Town.thing(s, "m8.front." + bed, looks.get(bed * 2), STORE.plus(-1.0, 0.0, 0.6));
				Actor back = Town.thing(s, "m8.back." + bed, looks.get(bed * 2 + 1), STORE.plus(0.4, 0.0, 0.2));
				Town.thing(s, "m8.bed." + bed, "prop:fort_cot", STORE);
				// (The bed hangs between the two: who goes ahead has it behind them.)
				front.act("").hold("none");
				back.act("carry").hold("none");
				Where goal = Where.map(PLACES[bed], 87.0, 225.2, 180.0F);
				s.walk(front, goal, 1.9, null);
				s.after(16, () -> s.walk(back, goal.plus(0.0, 0.0, 1.8), 1.9, null));
			});
		}
	}

	private static void tick(VoyageSession s) {
		for (int i = 0; i < 3; i++) {
			Actor bed = s.actor("m8.bed." + i);
			Actor front = s.actor("m8.front." + i);
			Actor back = s.actor("m8.back." + i);

			if (bed != null && front != null && back != null) {
				Vec3 middle = front.pos().add(back.pos()).scale(0.5);
				bed.x = middle.x;
				bed.y = middle.y + 0.55;
				bed.z = middle.z;

				if (front.distance(back.pos()) > 0.4) {
					bed.yaw = Where.look(back.pos(), front.pos());
				}

				front.act(front.walking() ? "carry" : "");
				back.act(back.walking() ? "carry" : "");
			}
		}

		if (s.has("m8.i.open") && !s.has("tmp.m8.lying") && s.near(DOOR.at(), 16.0)) {
			s.set("tmp.m8.lying");
			patients(s);
		}

		if (s.has("m8.i.taught") && !s.talking() && !s.has("tmp.m8.end")) {
			s.set("tmp.m8.end");
			s.after(20, () -> Afternoon.done(s, ID));
		}
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		return s.has("m8.i.open") ? WARD.at().add(0.0, 2.2, 0.0) : STORE.at().add(0.0, 1.8, 0.0);
	}
}
