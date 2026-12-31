package com.phiro.sabercraft.voyage.quest.m8;

import java.util.Locale;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.Wildlife;

/**
 * Phase 34: five boats adrift on the fog beside the slipway. One leaps from one to the next with a rope and
 * makes it fast at every bow; then the winch on the slipway hauls the rope in and the boats with it, each into
 * a berth of its own ({@link Raft}), the player on the last.
 */
final class Moorings {
	private static final String ID = "boats";
	private static final float TIDE = 0.86F;
	/** How much higher they lie than the fog. */
	private static final double OVER = 0.25;
	private static final double TOP = VoyageSession.tideHeight(TIDE) + OVER;
	/** How fast the fog comes up to where they can be reached. */
	private static final float RISE = 0.0012F;
	/** Where the rope comes off the winch's drum. */
	private static final Vec3 DRUM = new Vec3(Raft.WINCH[0] + 0.2, 71.36, Raft.WINCH[1]);
	private static final Where AT_WINCH = Where.map(339.9, 71.25, 281.6, -92.0F);
	private static final String ROPE = "m8.line";
	private static final float DECK = 0.5F;

	private Moorings() {
	}

	private static int first(VoyageSession s) {
		return Afternoon.tamsin(s) ? 2 : 0;
	}

	static void stages(Quest quest) {
		Afternoon.at(quest, ID, Afternoon.task(ID))
				.goal(Moorings::way)
				.enter(Moorings::begin)
				// (Crabs would sit on the first boat.)
				.enter(s -> Wildlife.quiet(s, true))
				.leave(s -> Wildlife.quiet(s, false))
				.leave(s -> decks(s, false))
				.talk("juna", "m8.boats.juna")
				.talk("tamsin", "m8.boats.tamsin")
				.part("tied", s -> s.count("m8.tied") >= Raft.BOATS)
				.tick(Moorings::tick);
	}

	private static String key(int boat) {
		return "m8.boat." + boat;
	}

	private static Vec3 at(int boat) {
		Raft.Pose lies = Raft.adrift(boat);
		return new Vec3(lies.x(), TOP, lies.z());
	}

	/** Where it lies now, on the fog. */
	private static Vec3 now(VoyageSession s, int boat) {
		Raft.Pose lies = Raft.adrift(boat);
		return new Vec3(lies.x(), VoyageSession.tideHeight(s.tide()) + OVER, lies.z());
	}

	/** Before the ring at its bow, where the rope is made fast. */
	private static Vec3 ring(int boat) {
		double[] at = Raft.adrift(boat).at(0.0, 2.2);
		return new Vec3(at[0], TOP + 1.2, at[1]);
	}

	private static Actor boat(VoyageSession s, int boat, Raft.Pose lies, double y) {
		Actor actor = Town.thing(s, key(boat), "fogboat", new Where(Where.PLANET, new Vec3(lies.x(), y, lies.z()), lies.yaw()));
		actor.solid = true;
		actor.body(1.15F, 0.42F);
		return actor;
	}

	/** The one rope: from the winch through the rings of the first {@code tied} boats, its end where {@code last} says (empty: there it ends). */
	private static void rope(VoyageSession s, int tied, String last, float tight) {
		StringBuilder look = new StringBuilder(String.format(Locale.ROOT, "line:#%.2f/%.2f/%.2f", DRUM.x, DRUM.y, DRUM.z));

		for (int i = 0; i < tied; i++) {
			look.append(String.format(Locale.ROOT, ">%s@%.2f/%.2f/%.2f", key(i), Raft.RING[0], Raft.RING[1], Raft.RING[2]));
		}

		if (!last.isEmpty()) {
			look.append('>').append(last);
		}

		Actor rope = s.actor(ROPE);

		if (rope == null) {
			rope = Town.thing(s, ROPE, look.toString(), new Where(Where.PLANET, at(1), 0.0F));
		}

		rope.look = look.toString();
		rope.progress = tight;
	}

	private static void begin(VoyageSession s) {
		s.cast("juna", AT_WINCH);

		if (s.count("m8.tied") < first(s)) {
			s.count("m8.tied", first(s));
		}

		for (int i = 0; i < Raft.BOATS; i++) {
			boat(s, i, Raft.adrift(i), at(i).y);
		}

		if (first(s) > 0) {
			Actor tamsin = s.cast("tamsin", new Where(Where.PLANET, at(1).add(0.0, DECK, 0.0), -60.0F));
			tamsin.act("mend");
			tamsin.hold("rope");
		}

		knots(s);

		if (s.restored()) {
			s.tideHold(TIDE);
			s.tideNow();
		} else {
			s.hint("hint.m8.boats");
		}

		floats(s);
	}

	/** The fog comes up the slipway now, and the boats with it. */
	private static void rises(VoyageSession s) {
		if (s.tide() < TIDE - 1.0E-4F) {
			s.tideHold(Math.min(TIDE, s.tide() + RISE));
			floats(s);
			knots(s);
		}
	}

	private static void floats(VoyageSession s) {
		double at = VoyageSession.tideHeight(s.tide()) + OVER;

		for (int i = 0; i < Raft.BOATS; i++) {
			Actor boat = s.actor(key(i));

			if (boat != null) {
				boat.y = at;
			}
		}

		Actor tamsin = first(s) > 0 ? s.actor("tamsin") : null;

		if (tamsin != null) {
			tamsin.y = at + DECK;
		}
	}

	/** The next one to be tied, as soon as they lie as high as they will. */
	private static void knots(VoyageSession s) {
		int tied = s.count("m8.tied");

		if (tied < Raft.BOATS && TOP - now(s, tied).y < 0.6 && s.spot("m8.tie." + tied) == null) {
			decks(s, true);
			s.spot("m8.tie." + tied, ring(tied)).text("m8.tie").hold(16).radius(1.3F).reach(3.2F).then(x -> {
				x.unspot("m8.tie." + tied);
				x.count("m8.tied", tied + 1);
				x.sound("voyage.rope_creak", ring(tied), 1.0F, 1.1F);
				x.overhear("juna", "m8.tied." + (tied + 1));
				knots(x);
			});
		}
	}

	/** The leap finds their decks (it carries further than from one to the next, and past them). */
	private static void decks(VoyageSession s, boolean there) {
		if (there == s.has("tmp.m8.decks")) {
			return;
		}

		s.set("tmp.m8.decks", there);

		for (int i = 0; i < Raft.BOATS; i++) {
			// (As high as the rail: the leap has to clear it.)
			Vec3 deck = at(i).add(0.0, 1.2, 0.0);

			if (there) {
				Force.ledge(s, deck);
			} else {
				Force.noLedge(s, deck);
			}
		}
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		int tied = s.count("m8.tied");
		return tied >= Raft.BOATS ? null : s.pos().y > TOP + 5.0 ? Where.of("town.slip.middle").at().add(0.0, 1.4, 0.0) : ring(tied).add(0.0, 1.0, 0.0);
	}

	private static void tick(VoyageSession s) {
		rises(s);

		if (s.count("m8.tied") < Raft.BOATS) {
			// Beside it: back up to the last one that is tied.
			if (s.pos().y < now(s, 0).y - 3.2 && s.pos().x > 338.0 && !s.has("tmp.m8.fell")) {
				s.set("tmp.m8.fell");
				s.fade(6, 8, 12, "m8.fell.boat");
				s.after(9, () -> {
					int back = Math.max(0, s.count("m8.tied") - 1);
					s.tp(new Where(Where.PLANET, now(s, back).add(0.0, 0.6, 0.0), Where.look(at(back), at(Math.min(Raft.BOATS - 1, back + 1)))));
					s.unset("tmp.m8.fell");
				});
				s.after(26, () -> s.overhear("juna", s.add("tmp.m8.falls", 1) % 2 == 1 ? "m8.fell.1" : "m8.fell.2"));
			}

			int tied = s.count("m8.tied");
			// (Its end is in the player's hands; while they are away Juna has it.)
			Vec3 from = tied == 0 ? DRUM : at(tied - 1);
			rope(s, tied, s.pos().distanceTo(from) < 15.0 ? "hands" : "juna^r", 0.35F);
			return;
		}

		if (!s.has("tmp.m8.pull")) {
			s.set("tmp.m8.pull");
			s.count("tmp.m8.hauled", 0);
			decks(s, false);
			rope(s, Raft.BOATS, "", Raft.tight(-1.0));
			s.sound("voyage.engine_pass", DRUM, 0.8F, 1.3F);
			Actor winds = s.actor("juna");

			if (winds != null) {
				winds.act("tinker");
			}

			s.after(24, () -> s.set("tmp.m8.hauls"));
			s.after(84, () -> s.overhear("juna", "m8.ducks"));
			s.after(24 + Raft.LONG, () -> {
				Actor juna = s.actor("juna");

				if (juna != null) {
					juna.act("");
				}

				Afternoon.done(s, ID);
			});
		}

		if (s.has("tmp.m8.hauls")) {
			haul(s);
		}
	}

	/** One tick of the winch. */
	private static void haul(VoyageSession s) {
		int tick = s.add("tmp.m8.hauled", 1);

		if (tick > Raft.LONG) {
			return;
		}

		if (tick % 40 == 1 && tick < Raft.LONG - 80) {
			s.sound("voyage.lift_loop", DRUM, 0.9F, 1.2F);
		}

		if (tick % 55 == 20 && tick < Raft.LONG - 60) {
			s.sound("voyage.rope_creak", DRUM, 0.8F, 0.9F);
		}

		for (int i = 0; i < Raft.BOATS; i++) {
			Actor boat = s.actor(key(i));

			if (boat != null) {
				put(boat, Raft.pose(i, tick));
			}
		}

		Actor tamsin = first(s) > 0 ? s.actor("tamsin") : null;
		Actor hers = s.actor(key(1));

		if (tamsin != null && hers != null) {
			tamsin.x = hers.x;
			tamsin.z = hers.z;
			tamsin.yaw += Mth.wrapDegrees(Raft.pose(1, tick).yaw() - Raft.pose(1, tick - 1.0).yaw());
			tamsin.headYaw = tamsin.yaw;
		}

		rope(s, Raft.BOATS, "", Raft.tight(tick));
	}

	private static void put(Actor boat, Raft.Pose pose) {
		boat.x = pose.x();
		boat.z = pose.z();
		boat.yaw = pose.yaw();
		boat.pitch = pose.pitch();
		boat.roll = pose.roll();
	}

	/** Side by side in their berths, as they lie there afterwards. */
	static void lie(VoyageSession s) {
		double fog = VoyageSession.tideHeight(s.tide()) + 0.2;

		for (int i = 0; i < Raft.BOATS; i++) {
			double[] on = Raft.rest(i, fog);
			boat(s, i, Raft.berth(i), on[0]).pitch = (float) on[1];
		}

		rope(s, Raft.BOATS, "", 0.55F);
	}

	/** They lie on the fog, wherever it stands; when it sinks below the ground there, on the ground. */
	static void swim(VoyageSession s) {
		if (!s.has("c2.boats")) {
			return;
		}

		double fog = VoyageSession.tideHeight(s.tide()) + 0.2;

		for (int i = 0; i < Raft.BOATS; i++) {
			Actor boat = s.actor(key(i));

			if (boat != null && s.every("m8.swims." + i, 4)) {
				double[] on = Raft.rest(i, fog);
				boat.memory.put("y", on[0]);
				boat.memory.put("pitch", on[1]);
			}

			if (boat != null && boat.memory.containsKey("y")) {
				boat.y += Math.clamp(boat.memory.get("y") - boat.y, -0.06, 0.06);
				boat.pitch += (float) Math.clamp(boat.memory.get("pitch") - boat.pitch, -0.6, 0.6);
				boat.roll = Mth.approach(boat.roll, 0.0F, 0.3F);
			}
		}
	}
}
