package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Games;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.folk.Sight;

/**
 * Phase 34: the infirmary. Camp beds out of a store that is locked, carried through the town by two
 * and two; then a lesson with ribbons in three colours on people who only play at being hurt. One
 * of them does not play.
 */
final class Beds {
	private static final String ID = "infirmary";
	private static final Where STORE = Where.of("town.checkpoint.store");
	/** The locker in there with the padlock on it. */
	private static final Vec3 LOCK = new Vec3(293.95, 87.1, 243.2);
	private static final Where DOOR = Where.of("town.medic");
	/** At the end of the ward, where she gives her lesson: whoever speaks to her stands between the beds and sees all of them. */
	private static final Where WARD = Where.map(287.7, 87.0, 221.3, 85.0F);
	/** The third one, so near to her that she can tie a ribbon on him, and beside him who hears that something is wrong. */
	private static final Where THIRD = Where.map(286.6, 87.0, 220.5, 40.0F);
	private static final Where HEARS = Where.map(285.55, 87.0, 220.45, -80.0F);
	/** Where the new beds are put for the time being. */
	private static final double[] PLACES = {279.6, 281.3, 286.0};

	private static final List<String> CARRIERS = List.of("docker:2", "woman:2", "man:5", "docker:8", "farmer:4", "woman:8");
	/** The store's door, before it, and a few steps on. */
	private static final Where DOORWAY = Where.map(295.5, 86.0, 241.4, 180.0F);
	private static final Where OUT = Where.map(294.6, 86.0, 240.2, 120.0F);
	private static final Where ON = Where.map(293.0, 86.0, 240.4, 90.0F);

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
					x.sound("voyage.door_heavy", LOCK, 1.0F, 1.1F);
					// (They come in while it is black for a moment, and are on their way out with the first bed.)
					x.after(12, () -> x.unseen(() -> carried(x)));
				}))
				.part("beds", "m8.i.open")
				.part("ribbons", s -> s.has("m8.i.taught"), s -> s.has("m8.i.open"))
				.tick(Beds::tick);
	}

	private static void begin(VoyageSession s) {
		s.cast("ansa", "town.medic.desk").act("write");

		if (!s.has("m8.i.open")) {
			s.spot("m8.store", LOCK).text("m8.store").radius(0.8F);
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
		// (He has thrown himself down on the floor for it, where everybody has to see him.)
		s.cast("pip", Where.map(282.1, 87.0, 221.0, 90.0F)).pose(Actor.Pose.LIE);
		s.cast("merrit", Where.map(283.78, 87.18, 219.5, -90.0F)).pose(Actor.Pose.SIT);
		s.cast("wenna", HEARS).act("listen");

		if (s.has("c2.hale.saved")) {
			s.cast("hale", THIRD).act("crossed");
		} else {
			s.cast("m8.docker", "docker:5", THIRD).named("who.m8.docker").act("crossed");
		}
	}

	/** Three beds on their way through the town, each between two people. */
	private static void carried(VoyageSession s) {
		s.bark("me", "m8.beds.go");
		carry(s, 0);
	}

	private static void carry(VoyageSession s, int bed) {
		// Out of the door of the store with it; if somebody stands in the way there, a few steps on.
		boolean near = s.pos().distanceTo(OUT.at()) < 1.4 || s.pos().distanceTo(DOORWAY.at()) < 1.4;
		Actor front = Town.thing(s, "m8.front." + bed, CARRIERS.get(bed * 2), near ? ON : OUT);
		Actor back = Town.thing(s, "m8.back." + bed, CARRIERS.get(bed * 2 + 1), near ? OUT : DOORWAY);
		Town.thing(s, "m8.bed." + bed, "prop:fort_cot", near ? ON : OUT);
		// (The bed hangs between the two: who goes ahead has it behind them.)
		front.act("").hold("none");
		back.act("carry").hold("none");
		Where goal = Where.map(PLACES[bed], 87.0, 225.2, 180.0F);
		s.walk(front, goal, 1.9, null);
		s.walk(back, goal.plus(0.0, 0.0, 1.8), 1.9, null);

		if (bed + 1 < PLACES.length) {
			s.after(90, () -> next(s, bed + 1));
		}
	}

	/** The next ones come when those before them are well on their way and nobody looks at the store's door. */
	private static void next(VoyageSession s, int bed) {
		Actor before = s.actor("m8.back." + (bed - 1));

		if (before != null && before.distance(DOORWAY.at()) < 5.0 || s.pos().distanceTo(OUT.at()) < 14.0 && Sight.clear(s, s.eye(), OUT.at().add(0.0, 1.2, 0.0)) || s.pos().distanceTo(DOORWAY.at()) < 3.0) {
			s.after(10, () -> next(s, bed));
		} else {
			carry(s, bed);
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

				double apart = front.distance(back.pos());

				if (apart > 0.4) {
					bed.yaw = Where.look(back.pos(), front.pos());
				}

				// (They have one bed in their hands: whoever is held up holds up the other.)
				front.waits = back.walking() && apart > 2.1;
				back.waits = front.walking() && apart < 1.35;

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
		return s.has("m8.i.open") ? WARD.at().add(0.0, 2.2, 0.0) : LOCK.add(0.0, 0.9, 0.0);
	}
}
