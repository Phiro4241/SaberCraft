package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the nets. Four holes to be found and tied under the eyes of somebody who does not talk;
 * then up with it across the head of the slipway, a rope on either side.
 */
final class Nets {
	private static final String ID = "nets";
	/** The nets hung out to be mended, and where in them the holes are. */
	private static final List<Where> POLES = List.of(
			Where.map(287.6, 86.0, 298.0, 0.0F), Where.map(294.8, 86.0, 297.8, 0.0F), Where.map(299.6, 86.0, 295.6, 90.0F));
	private static final List<Vec3> HOLES = List.of(
			new Vec3(286.7, 87.3, 298.0), new Vec3(295.7, 87.0, 297.8), new Vec3(299.6, 87.6, 294.8), new Vec3(293.9, 87.2, 297.8));
	/** The two ropes at the head of the slipway, and what hangs between them. */
	private static final Where LEFT = Where.map(310.2, 86.0, 275.4, 0.0F);
	private static final Where RIGHT = Where.map(310.2, 86.0, 283.0, 180.0F);

	private Nets() {
	}

	private static int first(VoyageSession s) {
		return s.done("s1") ? 2 : 0;
	}

	static void stages(Quest quest) {
		Afternoon.at(quest, ID, Afternoon.task(ID))
				.goal(Nets::way)
				.enter(Nets::begin)
				.talk("bo", s -> s.count("m8.holes") < HOLES.size() ? "m8.nets.bo" : "m8.nets.hoist")
				.part("holes", s -> s.count("m8.holes") >= HOLES.size())
				.part("hoist", s -> s.has("m8.n.left") && s.has("m8.n.right"), s -> s.count("m8.holes") >= HOLES.size())
				.tick(Nets::tick);
	}

	private static void begin(VoyageSession s) {
		if (s.count("m8.holes") < first(s)) {
			for (int i = 0; i < first(s); i++) {
				s.set("m8.hole." + i);
			}

			s.count("m8.holes", first(s));
		}

		if (s.count("m8.holes") >= HOLES.size()) {
			hoist(s);
			return;
		}

		s.cast("bo", "town.shed").act("mend");
		s.dismiss("m8.heap");

		for (int i = 0; i < POLES.size(); i++) {
			Town.thing(s, "m8.net." + i, "prop:net_poles", POLES.get(i));
		}

		for (int i = 0; i < HOLES.size(); i++) {
			if (!s.has("m8.hole." + i)) {
				int hole = i;
				s.spot("m8.hole." + i, HOLES.get(i)).text("m8.hole").hold(26).radius(0.5F).reach(2.6F).then(x -> tied(x, hole));
			}
		}

		if (!s.restored()) {
			s.hint("hint.m8.holes");
		}
	}

	private static void tied(VoyageSession s, int hole) {
		s.set("m8.hole." + hole);
		s.unspot("m8.hole." + hole);
		s.sound("voyage.rope_creak", HOLES.get(hole), 0.8F, 1.4F);
		int holes = s.add("m8.holes", 1);
		s.bark("bo", "m8.knot." + holes);

		if (holes >= HOLES.size()) {
			s.after(60, () -> {
				// He shoulders all of it at once and goes.
				for (int i = 0; i < POLES.size(); i++) {
					s.dismiss("m8.net." + i);
				}

				Actor bo = s.actor("bo");

				if (bo != null) {
					bo.hold("net");
					s.walk(bo, LEFT.plus(-1.4, 0.0, 0.8), 2.6, () -> bo.act("lookout"));
				}

				hoist(s);
			});
		}
	}

	/** The net lies across the way; a rope on either side takes it up. */
	private static void hoist(VoyageSession s) {
		if (s.restored()) {
			s.cast("bo", LEFT.plus(-1.4, 0.0, 0.8)).act("lookout");
		}

		hang(s, share(s));

		for (boolean left : new boolean[] {true, false}) {
			String flag = left ? "m8.n.left" : "m8.n.right";
			Where at = left ? LEFT : RIGHT;

			if (!s.has(flag)) {
				Force.lever(s, flag, at.plus(0.0, 2.2, 0.0), x -> {
					x.set(flag);
					x.sound("voyage.winch", at.at(), 1.2F, 1.1F);
					hang(x, share(x));
				});
			}
		}

		s.hint("hint.m8.hoist");
	}

	private static float share(VoyageSession s) {
		return (s.has("m8.n.left") ? 0.5F : 0.0F) + (s.has("m8.n.right") ? 0.5F : 0.0F);
	}

	/** The net between its two posts ({@code up}: how far it is up). */
	static void hang(VoyageSession s, float up) {
		Town.thing(s, "m8.post.left", "prop:w_post", LEFT);
		Town.thing(s, "m8.post.right", "prop:w_post", RIGHT);
		Actor net = Town.thing(s, "m8.net", "prop:fog_net", Where.map(310.2, 86.0 + 2.6 * up, 279.2, 90.0F));
		net.progress = up;
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		if (s.count("m8.holes") >= HOLES.size()) {
			return (s.has("m8.n.left") ? RIGHT : LEFT).at().add(0.0, 2.6, 0.0);
		}

		// Only near by: the holes are to be found.
		return s.near("town.shed", 13.0) ? null : Where.of("town.shed").at().add(0.0, 2.2, 0.0);
	}

	private static void tick(VoyageSession s) {
		if (s.has("m8.n.left") && s.has("m8.n.right") && !s.has("tmp.m8.end")) {
			s.set("tmp.m8.end");
			s.after(34, () -> s.bark("bo", "m8.nets.up"));
			s.after(120, () -> Afternoon.done(s, ID));
		}
	}
}
