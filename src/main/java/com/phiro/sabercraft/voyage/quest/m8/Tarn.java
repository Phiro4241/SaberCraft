package com.phiro.sabercraft.voyage.quest.m8;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the gate of the upper town and the man who has its key: at his desk, on his balcony, and
 * down at the gate, where somebody has put a chair.
 */
final class Tarn {
	private static final String ID = "gate";
	private static final Where BALCONY = Where.map(233.6, 109.0, 213.6, -60.0F);
	private static final Where GATE = Where.map(228.4, 100.0, 239.2, -90.0F);
	/** Out of the way of those who come in. */
	private static final Where ASIDE = Where.map(226.8, 100.0, 241.2, -130.0F);
	/** Before the gate, on her own chair (one sees her through the bars). */
	private static final Where CHAIR = Where.map(232.3, 100.0, 239.2, 90.0F);

	private Tarn() {
	}

	static void stages(Quest quest) {
		Afternoon.at(quest, ID, Afternoon.task(ID))
				.goal(Tarn::way)
				.enter(Tarn::begin)
				.talk("tarn", s -> s.has("m8.g.seen") ? "m8.gate.key" : "m8.gate.balcony")
				.talk("m8.mother", s -> s.has("m8.g.key") ? null : "m8.gate.mother")
				.part("view", "m8.g.seen")
				.part("key", s -> s.has("m8.g.key"), s -> s.has("m8.g.seen"))
				.tick(Tarn::tick);
	}

	private static void begin(VoyageSession s) {
		boolean seen = s.has("m8.g.seen");
		s.showNow("upper.gate.shut", !s.has("m8.g.key"));
		Actor chair = Town.thing(s, "m8.chair", "prop:chair_wood", CHAIR);
		chair.solid = false;
		Actor mother = s.cast("m8.mother", "old:7", CHAIR).named("who.m8.mother");
		mother.pose(Actor.Pose.SIT);
		mother.hold("basket");

		if (seen) {
			s.cast("tarn", GATE).act("think");
		} else if (s.restored()) {
			s.cast("tarn", BALCONY).act("lookout");
		} else {
			// Up from his desk, and out of the door in front of it.
			Actor known = s.actor("tarn");
			Actor tarn = known == null ? s.cast("tarn", "upper.tarn.desk") : known.pose(Actor.Pose.STAND);
			s.walk(tarn, Where.of("upper.tarn.desk"), 1.4, () -> s.walk(tarn, BALCONY, 1.8, () -> tarn.act("lookout")));
		}
	}

	private static void tick(VoyageSession s) {
		Actor tarn = s.actor("tarn");

		if (tarn == null || s.talking()) {
			return;
		}

		if (s.has("m8.g.seen") && !s.has("tmp.m8.down")) {
			s.set("tmp.m8.down");

			if (tarn.distance(GATE.at()) > 3.0) {
				s.walk(tarn, GATE, 3.6, () -> tarn.act("think"));
			}
		}

		if (s.has("m8.g.key") && !s.has("tmp.m8.end")) {
			s.set("tmp.m8.end");
			tarn.act("open");
			s.sound("voyage.door_heavy", GATE.at(), 1.4F, 0.8F);
			s.showNow("upper.gate.shut", false);
			s.after(12, () -> s.walk(tarn, ASIDE, 1.6, () -> tarn.act("think")));
			s.after(30, () -> {
				Actor mother = s.actor("m8.mother");

				if (mother != null) {
					mother.pose(Actor.Pose.STAND);
					s.walk(mother, Where.map(219.0, 100.0, 239.0, 90.0F), 1.1, null);
					s.bark("m8.mother", "m8.gate.draught");
				}
			});
			s.after(150, () -> Afternoon.done(s, ID));
		}
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		Actor tarn = s.actor("tarn");
		return tarn == null || s.has("m8.g.key") ? null : tarn.pos().add(0.0, 2.3, 0.0);
	}
}
