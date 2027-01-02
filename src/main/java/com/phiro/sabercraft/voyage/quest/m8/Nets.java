package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;
import java.util.Locale;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the nets. Four holes to be found and tied under the eyes of somebody who does not talk;
 * then up with it across the head of the slipway: he hauls on the rope to the left, the player on the one to
 * the right, pull after pull, and the net comes off the ground between them.
 */
final class Nets {
	private static final String ID = "nets";
	/** The nets hung out to be mended, and where in them the holes are. */
	private static final List<Where> POLES = List.of(
			Where.map(287.6, 86.0, 298.0, 0.0F), Where.map(294.8, 86.0, 297.8, 0.0F), Where.map(299.6, 86.0, 295.6, 90.0F));
	private static final List<Vec3> HOLES = List.of(
			new Vec3(286.7, 87.3, 298.0), new Vec3(295.7, 87.0, 297.8), new Vec3(299.6, 87.6, 294.8), new Vec3(293.9, 87.2, 297.8));
	/** The net at the head of the slipway: its middle, and the blocks its two ropes go over. */
	private static final Vec3 MIDDLE = new Vec3(310.2, 86.0, 279.2);
	private static final Vec3 LEFT = MIDDLE.add(0.0, 5.3, -3.62);
	private static final Vec3 RIGHT = MIDDLE.add(0.0, 5.3, 3.62);
	/** The player's rope: where it is made fast, and where the Force takes hold of it. */
	private static final Vec3 CLEAT = MIDDLE.add(0.0, 1.15, 3.68);
	private static final Vec3 GRIP = MIDDLE.add(-0.1, 1.9, 3.62);
	/** Where Bo stands with his. */
	private static final Where BO = Where.map(309.7, 86.0, 275.7, -90.0F);
	/** So many pulls until it is up, and how long one takes. */
	private static final int PULLS = 4;
	private static final int PULL = 38;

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
					s.walk(bo, BO.plus(-0.9, 0.0, 0.0), 2.6, () -> {
						bo.hold("");
						hoist(s);
					});
				} else {
					hoist(s);
				}
			});
		}
	}

	/** How many pulls are done (whoever had one side up before this was made so, has half of them). */
	private static int pulls(VoyageSession s) {
		return Math.max(s.count("m8.n.pulls"), (s.has("m8.n.left") ? PULLS / 2 : 0) + (s.has("m8.n.right") ? PULLS / 2 : 0));
	}

	/** The net lies across the way; both take their ropes. */
	private static void hoist(VoyageSession s) {
		Actor bo = s.cast("bo", BO);
		bo.attentive = false;
		s.set("tmp.m8.hoist");
		s.count("m8.n.pulls", pulls(s));
		hang(s, pulls(s) / (float) PULLS);
		ropes(s, false);
		grip(s);
		s.hint("hint.m8.hoist");
	}

	/** The player's rope can be pulled (again). */
	private static void grip(VoyageSession s) {
		if (pulls(s) >= PULLS) {
			return;
		}

		Force.lever(s, "m8.n.rope", new Where(Where.PLANET, GRIP, 0.0F), x -> {
			int pull = x.count("m8.n.pulls") + 1;
			x.count("m8.n.pulls", pull);
			x.count("tmp.m8.rises", 1);
			x.sound("voyage.winch", MIDDLE.add(0.0, 4.0, 0.0), 1.1F, 1.0F + 0.04F * pull);
			x.sound("voyage.rope_creak", RIGHT, 1.0F, 0.95F);

			if (pull < PULLS) {
				x.bark("bo", "m8.nets.pull." + pull);
			}
		});
	}

	/** While it rises: the rope runs through both their hands, and the net is where the ropes have it. */
	private static void rises(VoyageSession s) {
		int tick = s.count("tmp.m8.rises");

		if (tick <= 0) {
			return;
		}

		Actor net = s.actor("m8.net");
		int done = pulls(s);

		if (net == null) {
			s.count("tmp.m8.rises", 0);
			return;
		}

		double t = Math.min(1.0, tick / (double) PULL);
		// (Off with a jerk, then slower against the weight; at the end it gives a little.)
		double way = 1.0 - (1.0 - t) * (1.0 - t) * (1.0 - 0.4 * t) - 0.05 * Math.sin(Math.PI * Math.min(1.0, Math.max(0.0, t - 0.7) / 0.3));
		net.progress = (float) ((done - 1 + way) / PULLS);
		ropes(s, tick < PULL);

		if (tick >= PULL) {
			net.progress = done / (float) PULLS;
			s.count("tmp.m8.rises", 0);

			if (done >= PULLS) {
				s.set("m8.n.left");
				s.set("m8.n.right");
			} else {
				grip(s);
			}

			return;
		}

		s.count("tmp.m8.rises", tick + 1);
	}

	/** Both ropes: from the blocks down to who holds them, what is over lies on the ground. */
	private static void ropes(VoyageSession s, boolean hauls) {
		Actor bo = s.actor("bo");
		boolean fast = pulls(s) >= PULLS && !hauls;

		if (bo != null && !fast) {
			bo.act(hauls ? "hoist" : "belay");
			bo.hold("none");
		} else if (bo != null && bo.act.equals("belay") || bo != null && bo.act.equals("hoist")) {
			bo.act("lookout").hold("");
		}

		line(s, "m8.rope.left", LEFT, fast || bo == null ? cleat(-1) : "bo^b>" + at(BO.at().add(-0.25, 0.04, -0.35)));
		boolean hands = hauls && s.pos().distanceTo(GRIP) < 7.0;
		line(s, "m8.rope.right", RIGHT, hands ? "hands>" + at(MIDDLE.add(-0.5, 0.04, 3.5)) : cleat(1));
	}

	private static String cleat(int side) {
		return at(new Vec3(CLEAT.x, CLEAT.y, MIDDLE.z + side * (CLEAT.z - MIDDLE.z)));
	}

	private static String at(Vec3 at) {
		return String.format(Locale.ROOT, "#%.2f/%.2f/%.2f", at.x, at.y, at.z);
	}

	private static void line(VoyageSession s, String key, Vec3 block, String end) {
		String look = "line:" + at(block) + ">" + end;
		Actor line = s.actor(key);

		if (line == null) {
			line = Town.thing(s, key, look, new Where(Where.PLANET, block, 0.0F));
		}

		line.look = look;
		line.progress = 0.8F;
	}

	/** The net between its two masts ({@code up}: how far it is up); all of the way up its ropes are made fast. */
	static void hang(VoyageSession s, float up) {
		Town.thing(s, "m8.net", "slipnet", new Where(Where.PLANET, MIDDLE, 0.0F)).progress = up;

		if (up >= 1.0F) {
			line(s, "m8.rope.left", LEFT, cleat(-1));
			line(s, "m8.rope.right", RIGHT, cleat(1));
		}
	}

	/** They let go of both ropes: it comes down on what is beneath, and only the masts stand there. */
	static void drop(VoyageSession s, Actor on) {
		Actor net = s.actor("m8.net");

		if (net == null) {
			return;
		}

		net.look = "slipnet:bare";
		s.dismiss("m8.rope.left");
		s.dismiss("m8.rope.right");
		Actor over = Town.thing(s, "m8.net.over", "slipnet:over", new Where(Where.PLANET, MIDDLE, on.yaw));
		over.progress = 0.0F;
		over.ride(Track.from(MIDDLE.x, MIDDLE.y, MIDDLE.z).to(9, on.x, on.y, on.z).level(), null);
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		if (s.count("m8.holes") >= HOLES.size()) {
			return GRIP.add(0.0, 0.9, 0.0);
		}

		// Only near by: the holes are to be found.
		return s.near("town.shed", 13.0) ? null : Where.of("town.shed").at().add(0.0, 2.2, 0.0);
	}

	private static void tick(VoyageSession s) {
		rises(s);

		if (s.has("m8.n.left") && s.has("m8.n.right") && !s.has("tmp.m8.end")) {
			s.set("tmp.m8.end");
			s.after(34, () -> s.bark("bo", "m8.nets.up"));
			s.after(120, () -> Afternoon.done(s, ID));
		}
	}
}
