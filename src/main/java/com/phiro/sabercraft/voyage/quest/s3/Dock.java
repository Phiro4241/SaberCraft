package com.phiro.sabercraft.voyage.quest.s3;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Side;

/**
 * Phase 34: the dock: the eye he lends, the crate he moves every day, what he is told of the fifth
 * (kept in {@code s3.told}, {@code s3.kept} or {@code s3.lied}), and a little work with nothing in it.
 */
final class Dock {
	static final Where HIS = Where.map(310.6, 80.0, 215.4, -20.0F);
	private static final Vec3 CRATE = new Vec3(312.2, 80.0, 216.0);
	private static final Vec3 LID = CRATE.add(0.0, 0.72, 0.0);
	/** Where one stands to look into it. */
	static final Where BEFORE = Where.map(312.3, 80.0, 218.0, 180.0F);
	/** Two steps away from it, with his back to it. */
	private static final Where AWAY = Where.map(309.8, 80.0, 214.4, 130.0F);
	/** The place of the sixteenth: he stands before it, what is to be handed on lies beside it. */
	static final Where SIXTEENTH = Where.map(312.0, 80.0, 213.6, 90.0F);
	private static final Where SEVENTEENTH = Where.map(310.35, 80.0, 213.6, -90.0F);
	private static final Vec3 LAID = new Vec3(309.2, 80.0, 212.4);
	private static final int ROUNDS = 4;

	private Dock() {
	}

	static void first(Quest quest) {
		quest.stage("eye")
				.goal("@seventeen")
				.talk("seventeen", "s3.eye")
				.enter(s -> s.after(26, () -> {
					Actor his = s.actor("seventeen");

					if (his != null && !s.talking() && s.near(his.pos(), 7.0)) {
						s.talk("s3.eye", "seventeen");
					}
				}))
				.until(s -> s.has("got.s3.eye"));
	}

	private static Actor his(VoyageSession s) {
		return Side.fetch(s, "seventeen", HIS, 16.0, "");
	}

	private static boolean mine(VoyageSession s) {
		Actor his = s.actor("seventeen");
		return his != null && his.quest.equals("s3");
	}

	static void crate(Quest quest) {
		quest.stage("ask")
				.goal(s -> mine(s) ? s.actor("seventeen").pos().add(0.0, 2.3, 0.0) : HIS.at().add(0.0, 2.3, 0.0))
				.talk("seventeen", s -> mine(s) ? "s3.ask" : null)
				.enter(s -> {
					s.unset("tmp.s3.asked");

					if (s.item("core.4")) {
						Cores.back(s);
					}

					box(s, false);
				})
				.tick(s -> {
					if (!mine(s) && s.actor("seventeen") != null && s.near(HIS.at(), 40.0) && Side.quiet(s) && !s.near(s.actor("seventeen").pos(), 9.0)) {
						s.cast("seventeen", HIS);
					}

					his(s);

					if (!mine(s) && s.near(HIS.at(), 14.0) && Side.quiet(s)) {
						// (He is close by: he comes over.)
						Actor seventeen = s.cast("seventeen", s.actor("seventeen") != null ? s.actor("seventeen").where() : HIS);
						s.walk(seventeen, HIS, 1.2, null);
					}
				})
				.until(s -> s.has("tmp.s3.asked"));

		quest.stage("crate")
				.goal(s -> LID.add(0.0, 1.0, 0.0))
				.enter(s -> {
					box(s, false);
					Actor his = s.cast("seventeen", AWAY);
					his.talk = "";
					his.attentive = false;
					his.hold("");
					his.act("");
					Side.spot(s, "s3.lid", LID).text("s3.lid").radius(0.8F).reach(3.4F).hold(18).then(Dock::opens);
				});
	}

	private static void box(VoyageSession s, boolean open) {
		if (open) {
			s.dismiss("s3.crate");
		}

		Actor crate = s.cast(open ? "s3.crate.open" : "s3.crate", open ? "prop:crate_open:0" : "prop:crate_wood:1", new Where(Where.PLANET, CRATE, 6.0F));
		crate.attentive = false;
		crate.name = "";
	}

	private static void opens(VoyageSession s) {
		if (!Side.free(s)) {
			return;
		}

		s.unspot("s3.lid");
		s.sound("voyage.door_wood", CRATE, 0.8F, 0.75F);
		box(s, true);
		Vec3 at = CRATE.add(0.0, 0.62, 0.0);
		Cores.core(s, at, 30.0F);
		s.after(Math.max(30, Side.think(s, "s3.find.5", "s3.find.5b") - 30), () -> Cores.eye(s, 5, at));
	}

	// --- What he is told ---------------------------------------------------------------------------------------------------------------

	private static boolean answered(VoyageSession s) {
		return s.has("s3.told") || s.has("s3.kept") || s.has("s3.lied");
	}

	static void tell(Quest quest) {
		quest.stage("tell").at(s -> BEFORE)
				.goal("@seventeen")
				.talk("seventeen", s -> answered(s) ? "s3.four" : "s3.tell")
				.enter(s -> {
					s.unset("tmp.s3.in");
					s.unset("tmp.s3.four");

					if (s.item("core.5")) {
						Cores.back(s);
					}

					box(s, true);
					Actor his = s.cast("seventeen", AWAY);
					his.pose(Actor.Pose.STAND).hold("").act("");
					// (He does not turn round before he is spoken to.)
					his.attentive = false;
				})
				.tick(s -> {
					Actor his = s.actor("seventeen");

					if (his != null && s.talking()) {
						Memory.turns(his, Where.look(his.pos(), s.pos()), 6.0F);
					}

					if (answered(s) && !s.talking() && !s.has("tmp.s3.four")) {
						s.set("tmp.s3.four");
						s.after(44, () -> {
							if (!s.talking()) {
								s.talk("s3.four", "seventeen");
							}
						});
					}
				})
				.until(s -> s.has("tmp.s3.in"));
	}

	/** Four clicks: they are his again. */
	static void puts(VoyageSession s) {
		Actor his = s.actor("seventeen");
		Vec3 at = his == null ? s.pos() : his.eye();

		for (int i = 0; i < 4; i++) {
			int n = i;
			s.after(1 + i * 9, () -> {
				s.sound("voyage.ui_tick", at, 1.0F, 0.6F + n * 0.12F);
				Shift.tone(s, n, 0.35F);
			});
		}
	}

	// --- Nothing, handed on ---------------------------------------------------------------------------------------------------------------

	private static final class Round {
		int done;
		boolean mine;
		int beat;
		int note;
		/** He has it in his arms and turns to put it down. */
		int his;
	}

	static void beat(Quest quest) {
		quest.stage("beat").at(s -> SIXTEENTH).held()
				.goal(s -> null)
				.enter(s -> {
					s.fresh(Round.class, Round::new);
					box(s, true);
					s.dismiss("s3.core");
					Actor his = s.cast("seventeen", s.actor("seventeen") == null || s.restored() ? SEVENTEENTH : s.actor("seventeen").where());
					his.attentive = false;
					his.talk = "";
					his.act("");
					s.walk(his, SEVENTEENTH, 1.1, null);
					s.after(60, () -> s.bark("seventeen", "s3.beat.1"));
					s.after(130, () -> {
						s.bark("seventeen", "s3.beat.2");
						nothing(s);
					});
				})
				.tick(Dock::works);
	}

	private static Vec3 floor() {
		return SIXTEENTH.at().add(0.5, 0.5, 1.25);
	}

	private static void nothing(VoyageSession s) {
		Side.spot(s, "s3.nothing", floor()).text("s3.nothing").radius(0.9F).reach(4.2F).then(x -> {
			Round round = x.data(Round.class, Round::new);
			x.unspot("s3.nothing");
			round.mine = true;
			tone(x, round);
			Side.spot(x, "s3.give", SEVENTEENTH.at().add(0.0, 1.15, 0.0)).text("s3.give").radius(1.0F).reach(4.2F).then(Dock::gives);
		});
	}

	private static void tone(VoyageSession s, Round round) {
		Shift.tone(s, round.note++, 0.8F);
		s.sound("droid.step", s.pos(), 0.5F, 1.0F);
	}

	private static void gives(VoyageSession s) {
		Round round = s.data(Round.class, Round::new);
		s.unspot("s3.give");
		round.mine = false;
		round.his = 44;
		round.done++;
		tone(s, round);
		Actor his = s.actor("seventeen");

		if (his != null) {
			his.act("carry");
		}

		s.after(4, () -> s.bark("seventeen", round.done == 1 ? "s3.beat.3" : round.done == 2 ? "s3.beat.4" : "s3.beat.5"));
		s.after(26, () -> tone(s, round));
		s.after(44, () -> {
			if (his != null) {
				his.act("");
			}

			if (round.done >= ROUNDS) {
				s.film("s3.last", VoyageSession::next);
			} else {
				nothing(s);
			}
		});
	}

	private static void works(VoyageSession s) {
		Round round = s.data(Round.class, Round::new);
		Actor his = s.actor("seventeen");

		if (his == null) {
			return;
		}

		// His foot has never stopped.
		if (s.age() > 60 && s.age() % 15 == 0) {
			round.beat++;
			s.sound("droid.step", his.pos(), round.beat % 4 == 1 ? 0.9F : 0.5F, round.beat % 4 == 1 ? 0.6F : 0.72F);
		}

		if (his.walking()) {
			return;
		}

		if (round.his > 0) {
			round.his--;
			Memory.turns(his, Where.look(his.pos(), LAID), 10.0F);
		} else {
			Memory.turns(his, Where.look(his.pos(), s.pos()), 10.0F);
		}
	}

	// --- Afterwards ------------------------------------------------------------------------------------------------------------------------

	/** What he hands out once a day since then. */
	static void load(VoyageSession s) {
		s.set("tmp.s3.load");
		// (It is said again tomorrow: see Droid.watch.)
		s.unset("said.r.seventeen.load");
		int day = s.progress().day + 1;

		if (s.count("s3.load.day") != day) {
			s.count("s3.load.day", day);
			s.give(6);
		}
	}
}
