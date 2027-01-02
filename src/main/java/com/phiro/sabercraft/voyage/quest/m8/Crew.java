package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: what the others do that afternoon, and what they say about it. */
final class Crew {
	private static final List<String> SAYS = List.of("dax", "rorrak", "mira", "kestrel", "elin", "wenna", "hale", "tamsin", "merrit", "m31");
	/** Those Mira teaches: their look and what they hold. */
	private static final String[][] DRILL = {{"docker:4", "harpoon"}, {"woman:5", "broom"}, {"man:3", "hammer"}, {"fisher:4", "rod"}, {"child:6", "broom"}, {"farmer:5", "shield"}, {"woman:1", "broom"}};

	/** In the front room of the infirmary. */
	static final Where WENNA = Where.map(285.8, 87.0, 226.2, 30.0F);
	static final Where HALE = Where.map(281.2, 87.0, 225.2, -110.0F);

	/** Those who listen to the old story. */
	private static final int[] TALES = {1, 4, 6, 10, 13};

	private Crew() {
	}

	static void talks(Quest.Stage hub) {
		for (String who : SAYS) {
			hub.talk(who, "m8." + who);
		}
	}

	static void about(VoyageSession s) {
		s.cast("dax", "falcon.outside").act("push");
		Town.thing(s, "m8.dax.crate", "prop:crate_wood:1", Where.of("falcon.outside").step(0.0, 0.0, 1.15));
		s.cast("rorrak", s.has("c2.barricades") ? Where.map(296.6, 86.0, 239.6, -90.0F) : Where.map(304.7, 86.0, 259.6, 60.0F)).hold("counter");
		s.cast("kestrel", Where.map(314.6, 86.0, 261.6, 180.0F)).act("tinker");
		Town.thing(s, "m8.speaker", "prop:dusk_speaker", Where.map(314.6, 86.0, 260.6, 0.0F));
		s.cast("m31", Where.map(306.2, 86.0, 260.2, 90.0F));
		s.cast("wenna", WENNA).act("mend");
		elin(s);

		if (s.has("c2.hale.saved")) {
			s.cast("hale", HALE).act("mend");
		}

		if (Afternoon.tamsin(s)) {
			s.cast("tamsin", Where.map(290.6, 86.0, 274.2, 0.0F)).act("think");
		}

		drill(s);
		tales(s);
	}

	static void elin(VoyageSession s) {
		Actor elin = s.cast("elin", Where.map(342.05, 86.0, 266.5, 90.0F));
		elin.pose(Actor.Pose.SIT).act("count");
	}

	private static void drill(VoyageSession s) {
		s.cast("mira", Where.map(316.4, 86.0, 267.6, 0.0F)).act("point");

		for (int i = 0; i < DRILL.length; i++) {
			Actor one = Town.thing(s, "m8.drill." + i, DRILL[i][0], Where.map(313.7 + i * 1.25, 86.0, 270.5 + (i % 2) * 0.6, 180.0F));
			one.hold(DRILL[i][1]);
			one.act(i % 3 == 1 ? "salute" : "");
		}
	}

	private static void tales(VoyageSession s) {
		Actor merrit = s.cast("merrit", Where.map(287.4, 86.0, 271.4, 180.0F));
		merrit.pose(Actor.Pose.SIT).act("think");
		Town.thing(s, "m8.stool", "prop:stool", Where.map(287.4, 86.0, 271.4, 20.0F)).solid = false;

		for (int i = 0; i < 5; i++) {
			double angle = Math.toRadians(-60 + i * 30);
			double x = merrit.x + Math.sin(angle) * 2.3;
			double z = merrit.z - Math.cos(angle) * 2.3;
			Actor child = Town.thing(s, "m8.child." + i, "child:" + TALES[i], Where.map(x, 86.0, z, Where.look(new net.minecraft.world.phys.Vec3(x, 86.0, z), merrit.pos())));
			child.pose(Actor.Pose.GROUND);
			child.act(i == 2 ? "laugh" : "listen");
		}
	}
}
