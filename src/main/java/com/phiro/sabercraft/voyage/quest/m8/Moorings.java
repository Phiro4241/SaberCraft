package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.Wildlife;

/**
 * Phase 34: five boats adrift on the fog beside the slipway. One leaps from one to the next with a
 * rope and ties each to the one before; then a single engine pulls them all in, the player on the last.
 */
final class Moorings {
	private static final String ID = "boats";
	private static final float TIDE = 0.86F;
	/** How much higher they lie than the fog. */
	private static final double OVER = 0.25;
	private static final double TOP = VoyageSession.tideHeight(TIDE) + OVER;
	/** How fast the fog comes up to where they can be reached. */
	private static final float RISE = 0.0012F;
	/** Where they lie: x, z, yaw. The first one can be stepped on from the slipway. */
	private static final double[][] LIE = {{341.6, 284.4, 70.0}, {346.4, 280.4, 20.0}, {351.8, 282.6, 100.0}, {356.6, 287.2, 60.0}, {353.0, 292.4, -20.0}};
	/** Where they end up, one behind the other along the slipway. */
	private static final double[][] ROW = {{340.4, 283.6}, {344.6, 283.2}, {348.8, 283.6}, {353.0, 284.6}, {357.0, 286.2}};
	private static final int PULL = 200;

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
				.part("tied", s -> s.count("m8.tied") >= LIE.length)
				.tick(Moorings::tick);
	}

	private static Vec3 at(int boat) {
		return new Vec3(LIE[boat][0], TOP, LIE[boat][1]);
	}

	/** Where it lies now, on the fog. */
	private static Vec3 now(VoyageSession s, int boat) {
		return new Vec3(LIE[boat][0], VoyageSession.tideHeight(s.tide()) + OVER, LIE[boat][1]);
	}

	private static void begin(VoyageSession s) {
		s.cast("juna", Where.map(338.6, 72.0, 282.3, -60.0F)).hold("rope");

		if (s.count("m8.tied") < first(s)) {
			s.count("m8.tied", first(s));
		}

		for (int i = 0; i < LIE.length; i++) {
			Actor boat = Town.thing(s, "m8.boat." + i, "fogboat", new Where(Where.PLANET, at(i), (float) LIE[i][2]));
			boat.solid = true;
			boat.body(1.15F, 0.42F);
		}

		if (first(s) > 0) {
			Actor tamsin = s.cast("tamsin", new Where(Where.PLANET, at(1).add(0.0, 0.5, 0.0), -60.0F));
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

		for (int i = 0; i < LIE.length; i++) {
			Actor boat = s.actor("m8.boat." + i);

			if (boat != null) {
				boat.y = at;
			}
		}

		Actor tamsin = first(s) > 0 ? s.actor("tamsin") : null;

		if (tamsin != null) {
			tamsin.y = at + 0.5;
		}
	}

	/** The next one to be tied, as soon as they lie as high as they will. */
	private static void knots(VoyageSession s) {
		int tied = s.count("m8.tied");

		if (tied < LIE.length && TOP - now(s, tied).y < 0.6 && s.spot("m8.tie." + tied) == null) {
			decks(s, true);
			s.spot("m8.tie." + tied, at(tied).add(0.0, 0.9, 0.0)).text("m8.tie").hold(16).radius(1.3F).reach(3.2F).then(x -> {
				x.unspot("m8.tie." + tied);
				x.count("m8.tied", tied + 1);
				x.sound("voyage.rope_creak", at(tied), 1.0F, 1.1F);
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

		for (int i = 0; i < LIE.length; i++) {
			Vec3 deck = at(i).add(0.0, 0.5, 0.0);

			if (there) {
				Force.ledge(s, deck);
			} else {
				Force.noLedge(s, deck);
			}
		}
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		int tied = s.count("m8.tied");
		return tied >= LIE.length ? null : s.pos().y > TOP + 5.0 ? Where.of("town.slip.middle").at().add(0.0, 1.4, 0.0) : at(tied).add(0.0, 2.0, 0.0);
	}

	private static void tick(VoyageSession s) {
		rises(s);

		if (s.count("m8.tied") < LIE.length) {
			// Beside it: back up to the last one that is tied.
			if (s.pos().y < now(s, 0).y - 3.2 && s.pos().x > 338.0 && !s.has("tmp.m8.fell")) {
				s.set("tmp.m8.fell");
				s.fade(6, 8, 12, "m8.fell.boat");
				s.after(9, () -> {
					int back = Math.max(0, s.count("m8.tied") - 1);
					s.tp(new Where(Where.PLANET, now(s, back).add(0.0, 0.6, 0.0), Where.look(at(back), at(Math.min(LIE.length - 1, back + 1)))));
					s.unset("tmp.m8.fell");
				});
				s.after(26, () -> s.overhear("juna", s.add("tmp.m8.falls", 1) % 2 == 1 ? "m8.fell.1" : "m8.fell.2"));
			}

			return;
		}

		if (!s.has("tmp.m8.pull")) {
			s.set("tmp.m8.pull");
			decks(s, false);
			s.sound("voyage.engine_pass", Where.of("town.slip.foot").at(), 0.8F, 1.3F);
			s.after(24, () -> {
				s.sound("voyage.boat_loop", at(0), 1.4F, 0.9F);

				for (int i = 0; i < LIE.length; i++) {
					Actor boat = s.actor("m8.boat." + i);

					if (boat != null) {
						boat.ride(Track.from(LIE[i][0], TOP, LIE[i][1]).to(PULL, ROW[i][0], TOP, ROW[i][1]).level(), null);
					}
				}
			});
			s.after(60, () -> s.overhear("juna", "m8.ducks"));
			s.after(PULL + 60, () -> Afternoon.done(s, ID));
		}
	}

	/** All in a row, as they lie there afterwards. */
	static void lie(VoyageSession s) {
		for (int i = 0; i < ROW.length; i++) {
			Actor boat = Town.thing(s, "m8.boat." + i, "fogboat", Where.map(ROW[i][0], VoyageSession.tideHeight(s.tide()) + 0.2, ROW[i][1], 80.0F));
			boat.solid = true;
			boat.body(1.15F, 0.42F);
		}
	}

	/** They lie on the fog, wherever it stands. */
	static void swim(VoyageSession s) {
		if (!s.has("c2.boats")) {
			return;
		}

		double at = VoyageSession.tideHeight(s.tide()) + 0.2;

		for (int i = 0; i < ROW.length; i++) {
			Actor boat = s.actor("m8.boat." + i);

			if (boat != null && Math.abs(boat.y - at) > 0.02) {
				boat.y += Math.clamp(at - boat.y, -0.12, 0.12);
			}
		}
	}
}
