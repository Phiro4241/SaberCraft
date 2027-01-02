package com.phiro.sabercraft.voyage.quest.s5;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Feature;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Games;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: nobody asks for anything here. Any wireless along the coast can be tuned; in the evening there is a voice low on the dial. Whoever comes near
 * the station without having heard it gets it on the comlink. Afterwards the same sets say what became of it.
 */
public final class Signal implements Feature {
	/** The sets one can turn, in houses and tents. */
	private static final double[][] SETS = {{348.4, 56.2, 508.4}, {259.6, 72.85, 720.4}, {311.8, 92.0, 254.3}, {342.7, 96.0, 197.5}, {304.2, 83.9, 226.0}, {325.6, 87.0, 251.7}, {279.9, 95.0, 276.7},
			{276.8, 79.0, 277.7}, {328.95, 85.0, 364.2}, {295.0, 88.6, 332.4}, {228.1, 106.0, 215.1}, {141.6, 102.7, 122.7}, {396.2, 125.2, 28.0}};
	private static final Vec3 MAST = new Vec3(165.5, 53.0, 642.5);
	private static final Vec3 HATCH = new Vec3(175.0, 52.0, 635.5);
	private static final Vec3 CHESS = new Vec3(162.5, 44.9, 638.1);
	/** How many moves the game has left. */
	private static final int MOVES = 6;

	private static final class Kept {
		boolean hum;
		boolean near;
		int number;
	}

	@Override
	public void begin(VoyageSession s) {
		s.data(Kept.class, Kept::new);
	}

	private static boolean free(VoyageSession s) {
		if (!s.on(Where.PLANET) || !s.done("m1") || s.filming() || s.talking() || s.failing() || Vehicles.playing(s)) {
			return false;
		}

		for (Quest.Stage stage : s.stages()) {
			if (!stage.travels()) {
				return false;
			}
		}

		return true;
	}

	private static boolean evening(VoyageSession s) {
		return s.hour() >= 17.5 || s.hour() < 5.5;
	}

	@Override
	public void tick(VoyageSession s) {
		if (s.time() % 10 != 6) {
			return;
		}

		boolean free = free(s);
		sets(s, free && !s.active("s5"));

		if (!free) {
			return;
		}

		if (s.done("s5")) {
			after(s);
			return;
		}

		double off = Math.hypot(s.pos().x - MAST.x, s.pos().z - MAST.z);
		Kept kept = s.data(Kept.class, Kept::new);

		if (!s.active("s5")) {
			if (off < 170.0 && off > 80.0 && !kept.hum && evening(s)) {
				kept.hum = true;
				Finds.say(s, "s5.hum");
				s.sound("voyage.kelp_hum", null, 0.35F, 0.6F);
			}

			if (off < 72.0 && !kept.near) {
				kept.near = true;
				Finds.say(s, "s5.near");
				s.sound("voyage.comm_in", null, 0.6F, 0.7F);
			}

			if (s.near(HATCH, 7.0) && s.pos().y < 56.0) {
				s.start("s5");
				return;
			}
		}

		// She counts by herself, slowly, and one hears it the better the nearer one is.
		if (off < 72.0 && !s.in("in.gauge") && (!s.active("s5") || s.at("s5.voice")) && s.every("s5.count", 34)) {
			kept.number = kept.number % Count.ALL + 1;
			Count.word(s, kept.number, MAST.add(0.0, 4.0, 0.0), (float) (0.75 - off / 130.0));
		}
	}

	/** The sets one can turn. */
	private static void sets(VoyageSession s, boolean may) {
		for (int i = 0; i < SETS.length; i++) {
			Vec3 at = new Vec3(SETS[i][0], SETS[i][1], SETS[i][2]);
			String key = "s5.radio." + i;

			if (!may || !s.near(at, 9.0)) {
				s.unspot(key);
			} else if (s.spot(key) == null) {
				s.asQuest("", () -> s.spot(key, at).text("s5.radio").radius(0.55F).reach(3.3F).then(Signal::turn));
			}
		}
	}

	private static void turn(VoyageSession s) {
		s.sound("voyage.comm_in", null, 0.7F, 0.8F);

		if (s.done("s5")) {
			s.after(14, () -> s.radio("nine", line(s)));
			return;
		}

		if (!evening(s)) {
			Finds.say(s, "s5.day");
			return;
		}

		s.asQuest("", () -> Games.open(s, "tuner", "s5.signal", 2, x -> x.after(8, () -> x.asQuest("", () -> x.talk("s5.signal")))));
	}

	// --- Afterwards ------------------------------------------------------------------------------------------------------------------

	private static String line(VoyageSession s) {
		boolean evening = evening(s);

		if (s.has("s5.sleeps")) {
			return "s5.after.sleeps";
		}

		if (s.has("s5.relief")) {
			return !evening ? "s5.after.relief.2" : s.done("m10") ? "s5.after.relief.new" : "s5.after.relief.1";
		}

		return evening ? "s5.after.counts.1" : "s5.after.counts.2";
	}

	private static void after(VoyageSession s) {
		double off = Math.hypot(s.pos().x - MAST.x, s.pos().z - MAST.z);

		if (off > 80.0) {
			s.unspot("s5.chess");
			s.dismiss("s5.small");
			return;
		}

		if (off < 30.0) {
			s.asQuest("", () -> FilmsS5.small(s));
		}

		if (s.has("s5.counts") && s.tide() > 0.3F && s.pos().y < s.fogHeight() + 1.0 && s.every("s5.count", 20)) {
			Count.everybody(s);
		}

		if (s.has("s5.relief") && off < 26.0 && s.hour() >= 17.6 && s.hour() < 20.0 && !s.timer("s5.duty")) {
			s.timer("s5.duty", 9000);
			s.radio("nine", line(s));
		}

		if (!s.has("s5.sleeps") && s.near(CHESS, 6.0) && !s.timer("s5.move") && s.count("s5.moves") < MOVES) {
			if (s.spot("s5.chess") == null) {
				s.asQuest("", () -> s.spot("s5.chess", CHESS).text("s5.move").radius(0.6F).reach(3.2F).hold(16).then(Signal::move));
			}
		} else {
			s.unspot("s5.chess");
		}
	}

	/** One move of a game that has waited for a while. She likes to take her time. */
	private static void move(VoyageSession s) {
		int move = s.count("s5.moves") + 1;
		s.count("s5.moves", move);
		s.timer("s5.move", 6000);
		s.unspot("s5.chess");
		s.sound("voyage.cup_down", CHESS, 0.5F, 1.6F);
		Finds.say(s, "s5.chess." + move);

		if (move == MOVES) {
			s.resonance(1);
		}
	}
}
