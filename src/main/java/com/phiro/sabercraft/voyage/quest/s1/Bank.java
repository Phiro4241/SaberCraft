package com.phiro.sabercraft.voyage.quest.s1;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Side;
import com.phiro.sabercraft.voyage.Wildlife;

/**
 * Phase 34: a bank that shows for an hour, and what lies on it. A harpoon stands in the salt, the
 * knots are ones the player has learnt; nobody asks for a choice, one simply does the one or the
 * other, or waits until the fog has done it.
 */
final class Bank {
	static final Where CALF = Where.map(560.6, 70.0, 500.6, 62.0F);
	static final Where BO = Where.map(563.2, 70.0, 503.4, -60.0F);
	static final Where BOAT = new Where(Where.PLANET, new Vec3(571.2, 70.5, 502.0), 184.0F);
	static final Where HERE = Where.map(565.5, 70.0, 504.7, 118.0F);
	private static final Vec3 HARPOON = new Vec3(565.4, 70.0, 499.2);
	/** Where the fog stands on the mean as they step ashore (its waves come up to the knees), and when it is all over. */
	static final double HIGH = 70.0;
	private static final double LOW = 68.3;
	private static final int HOUR = 20 * 60 * 5;
	/** Four knots along it (to its left, up, forward); the last sits under the fin. */
	private static final double[][] KNOTS = {{-1.35, 0.85, -2.3}, {1.3, 0.95, -1.5}, {-1.35, 1.0, 0.1}, {1.15, 0.95, 1.9}};
	private static final double[] FIN = {1.55, 0.5, 0.5};
	private static final double[] BROW = {0.0, 1.05, 3.3};

	private static final class Beast {
		/** Ticks since they stepped ashore. */
		int age;
		/** The next time it hits about, and how long it does. */
		int next = 170;
		int wild;
		int calm;
		int knots;
		boolean thrown;
		boolean fin;
		boolean sung;
		boolean ended;
	}

	private Bank() {
	}

	static void stages(Quest quest) {
		Night.night(quest.stage("strand").at(s -> HERE)).empty().silent().film("s1.strand");
		quest.stage("bank")
				.at(s -> HERE)
				.held()
				.hour(4.4, true)
				.tide(0.9F)
				.weather(0.0F)
				.music("none")
				.enter(Bank::enter)
				.tick(Bank::tick)
				.leave(s -> s.fogAt(Double.NaN));
	}

	/** Whoever and whatever is there, for the film before it and for the stage. */
	static void set(VoyageSession s) {
		Sea.ashore(s);
		Wildlife.quiet(s, true);
		s.dismiss("s1.line");
		s.dismiss("s1.buoy");
		s.dismiss("s1.buoy.2");
		Actor boat = s.cast("s1.boat", "fogboat", BOAT);
		boat.attentive = false;
		boat.name = "";
		Actor calf = s.cast("s1.calf", "calf", CALF);
		calf.attentive = false;
		calf.name = "";
		calf.state = 1;
		Actor bo = s.cast("bo", BO);
		bo.attentive = true;
		bo.talks = false;
		bo.act("");
	}

	private static Vec3 on(double[] at) {
		return CALF.step(at[0], at[1], at[2]).at();
	}

	private static void enter(VoyageSession s) {
		s.fresh(Beast.class, Beast::new);
		set(s);
		s.fogAt(HIGH);
		Kit.hands(s, false);
		s.tp(HERE);
		harpoon(s);
		Actor calf = s.actor("s1.calf");
		calf.act("sleep");
		s.after(16, () -> s.talk("s1.bank", () -> begins(s), "bo"));
	}

	private static void harpoon(VoyageSession s) {
		Actor harpoon = s.cast("s1.harpoon", "harpoon", new Where(Where.PLANET, HARPOON, 20.0F));
		harpoon.attentive = false;
		harpoon.name = "";
	}

	private static void begins(VoyageSession s) {
		Actor bo = s.actor("bo");

		if (bo != null) {
			bo.act("crossed");
		}

		s.set("tmp.s1.choice");
		wards(s);
		take(s);
	}

	/** The knots that are still shut, and the head. */
	private static void wards(VoyageSession s) {
		Beast beast = s.data(Beast.class, Beast::new);

		for (int i = 0; i < KNOTS.length; i++) {
			if ((beast.knots >> i & 1) == 0) {
				int n = i;
				Side.spot(s, "s1.knot." + i, on(KNOTS[i])).text("s1.untie").hold(34).radius(0.55F).reach(2.6F).then(x -> undone(x, n));
			}
		}

		if (!beast.sung && !beast.fin) {
			Side.spot(s, "s1.calm", on(BROW)).text("s1.calm").hold(26).radius(0.8F).reach(2.6F).then(Bank::calms);
		}
	}

	private static void take(VoyageSession s) {
		Side.spot(s, "s1.harpoon", HARPOON.add(0.0, 1.1, 0.0)).text("s1.harpoon").radius(0.7F).reach(3.0F).then(x -> {
			x.unspot("s1.harpoon");
			x.dismiss("s1.harpoon");
			x.set("tmp.s1.armed");
			x.sound("voyage.salt_crunch", HARPOON, 0.9F, 0.7F);

			for (int i = 0; i < KNOTS.length; i++) {
				x.unspot("s1.knot." + i);
			}

			x.unspot("s1.calm");
			x.unspot("s1.fin");
			x.unspot("s1.sing");
			x.unspot("s1.last");
			Actor bo = x.actor("bo");

			if (bo != null) {
				// He does not look.
				bo.attentive = false;
				bo.yaw = -40.0F;
				bo.headYaw = -40.0F;
				bo.act("lookout");
			}

			x.after(20, () -> x.bark("bo", "s1.bank.harpoon"));
			Side.spot(x, "s1.back", HARPOON.add(0.0, 0.5, 0.0)).text("s1.back").radius(0.8F).reach(3.0F).then(Bank::puts);
			Side.spot(x, "s1.strike", on(new double[] {0.7, 1.0, 2.7})).text("s1.strike").hold(86).radius(0.6F).reach(2.7F).then(Bank::strikes);
		});
	}

	private static void puts(VoyageSession s) {
		s.unset("tmp.s1.armed");
		s.unspot("s1.back");
		s.unspot("s1.strike");
		s.sound("voyage.salt_crunch", HARPOON, 0.9F, 0.9F);
		harpoon(s);
		Actor bo = s.actor("bo");

		if (bo != null) {
			bo.attentive = true;
			bo.act("crossed");
		}

		s.bark("bo", "s1.bank.back");
		wards(s);
		take(s);

		if (s.data(Beast.class, Beast::new).knots == 15) {
			last(s);
		}
	}

	private static void strikes(VoyageSession s) {
		Beast beast = s.data(Beast.class, Beast::new);
		beast.ended = true;
		s.unspot("s1.strike");
		s.unspot("s1.back");
		s.set("s1.landed");
		s.film("s1.black", x -> x.next());
	}

	private static void calms(VoyageSession s) {
		s.unspot("s1.calm");
		Beast beast = s.data(Beast.class, Beast::new);
		beast.calm = 300;
		beast.wild = 0;
		beast.next = Math.max(beast.next, beast.age + 330);
		Actor calf = s.actor("s1.calf");
		calf.act("look");
		s.sound("voyage.singer_call", calf.eye(), 0.6F, 1.85F);

		if (!s.has("tmp.s1.calmed")) {
			s.set("tmp.s1.calmed");
			s.after(20, () -> s.bark("bo", "s1.bank.calm"));
		}

		// (It wants the hand again only when it has forgotten it.)
		s.after(300, () -> {
			if (!s.has("tmp.s1.armed") && !beast.sung && !beast.ended) {
				wards(s);
			}
		});
	}

	private static void undone(VoyageSession s, int which) {
		s.unspot("s1.knot." + which);
		Beast beast = s.data(Beast.class, Beast::new);
		beast.knots |= 1 << which;
		int n = Integer.bitCount(beast.knots);
		s.sound("voyage.cloth_flap", on(KNOTS[which]), 0.9F, 0.8F);
		s.sound("voyage.rope_creak", on(KNOTS[which]), 0.6F, 1.6F);
		s.effect("glow", on(KNOTS[which]), 0.9);
		Actor calf = s.actor("s1.calf");

		if (n >= 3) {
			calf.state = 3;
		}

		if (n <= 3) {
			s.after(16, () -> s.bark("bo", "s1.bank.knot." + n));
		}

		if (n == 2) {
			s.after(110, () -> {
				s.sound("voyage.singer_call", new Vec3(588.0, 70.0, 478.0), 3.0F, 0.72F);
				s.after(50, () -> s.bark("bo", "s1.bank.mother"));
			});
		}

		if (n == 4) {
			s.after(30, () -> s.bark("bo", "s1.bank.fin"));
			last(s);
		}
	}

	/** The fifth: it would have to help. */
	private static void last(VoyageSession s) {
		Beast beast = s.data(Beast.class, Beast::new);
		s.unspot("s1.calm");

		if (beast.sung) {
			Side.spot(s, "s1.last", on(FIN)).text("s1.untie").hold(44).radius(0.7F).reach(2.8F).then(Bank::frees);
			return;
		}

		if (beast.fin) {
			sing(s);
			return;
		}

		Side.spot(s, "s1.fin", on(FIN)).text("s1.fin").hold(20).radius(0.7F).reach(2.8F).then(x -> {
			x.unspot("s1.fin");
			beast.fin = true;
			x.actor("s1.calf").act("sleep");
			x.bark("me", "s1.bank.fin.2");
			x.after(100, () -> x.bark("bo", "s1.bank.fin.3"));
			x.after(180, () -> {
				x.sound("voyage.singer_call", new Vec3(588.0, 70.0, 478.0), 3.4F, 0.72F);
				x.after(56, () -> {
					if (!x.has("tmp.s1.armed")) {
						sing(x);
					}
				});
			});
		});
	}

	/** What one is not to do. */
	private static void sing(VoyageSession s) {
		Side.spot(s, "s1.sing", on(BROW)).text("s1.sing").hold(60).radius(1.0F).reach(3.0F).then(x -> {
			x.unspot("s1.sing");
			Beast beast = x.data(Beast.class, Beast::new);
			beast.sung = true;
			beast.calm = 100000;
			Actor calf = x.actor("s1.calf");
			x.sound("voyage.lullaby_hum", null, 0.9F, 1.0F);
			x.after(26, () -> x.bark("bo", "s1.bank.sing"));
			x.after(84, () -> {
				calf.act("sing");
				x.sound("voyage.singer_call", calf.eye(), 1.3F, 1.55F);
			});
			x.after(150, () -> {
				calf.act("nuzzle");
				x.bark("me", "s1.bank.lifts");

				// (Whoever has taken the harpoon meanwhile has to put it back first.)
				if (!x.has("tmp.s1.armed")) {
					last(x);
				}
			});
		});
	}

	private static void frees(VoyageSession s) {
		s.data(Beast.class, Beast::new).ended = true;
		s.unspot("s1.harpoon");
		s.unspot("s1.last");
		s.actor("s1.calf").state = 0;
		s.sound("voyage.cloth_flap", on(FIN), 1.1F, 0.7F);
		s.effect("glow", on(FIN), 2.0);
		s.set("s1.free");
		s.after(24, () -> s.film("s1.free", x -> x.next()));
	}

	private static void tick(VoyageSession s) {
		Beast beast = s.data(Beast.class, Beast::new);
		Actor calf = s.actor("s1.calf");
		mother(s);

		if (!s.has("tmp.s1.choice") || calf == null || beast.ended) {
			return;
		}

		beast.age++;
		double gone = Math.min(1.0, beast.age / (double) HOUR);
		s.fogAt(Mth.lerp(gone, HIGH, LOW));

		if (beast.age == HOUR * 2 / 5) {
			s.bark("bo", "s1.bank.wait.1");
		} else if (beast.age == HOUR * 7 / 10) {
			s.bark("bo", "s1.bank.wait.2");
		} else if (beast.age == HOUR * 9 / 10) {
			s.bark("bo", "s1.bank.wait.3");
		} else if (beast.age >= HOUR && !beast.sung) {
			// Nobody has done anything.
			beast.ended = true;
			s.set("s1.landed");
			s.set("s1.waited");
			s.film("s1.black", x -> x.next());
			return;
		}

		beast.calm = Math.max(0, beast.calm - 1);

		if (s.has("tmp.s1.armed")) {
			// It looks at whoever stands before it.
			if (!calf.act.equals("look")) {
				calf.act("look");
			}

			if (s.every("s1.heart", 26) && s.near(CALF.at(), 5.0)) {
				s.sound("voyage.heartbeat", null, 0.7F, 0.9F);
			}

			return;
		}

		if (beast.wild > 0) {
			beast.wild--;
			hits(s, beast, calf);

			if (beast.wild == 0) {
				calf.act(gone > 0.7 ? "sleep" : "look");
				beast.next = beast.age + 200 + (int) (gone * 260.0);
				wards(s);
			}
		} else if (beast.calm == 0 && !beast.fin && beast.age >= beast.next - 24 && beast.age < beast.next) {
			if (beast.age == beast.next - 24) {
				// (One hears it draw its breath.)
				s.sound("voyage.breath", calf.eye(), 1.2F, 0.6F);
				s.sound("voyage.rope_creak", calf.eye(), 0.8F, 0.8F);

				if (s.near(CALF.at(), 4.6)) {
					s.bark("bo", s.has("tmp.s1.warned") ? "s1.bank.thrash.2" : "s1.bank.thrash");
					s.set("tmp.s1.warned");
				}
			}
		} else if (beast.calm == 0 && !beast.fin && beast.age >= beast.next && gone < 0.9) {
			beast.wild = 46;
			beast.thrown = false;
			calf.act("thrash");
			s.sound("voyage.singer_call", calf.eye(), 1.0F, 1.7F);
		}

		if (beast.age % 170 == 60 && beast.wild == 0) {
			s.sound("voyage.singer_call", calf.eye(), (float) (0.8 - gone * 0.5), 1.6F);
		}
	}

	/** Whoever stands beside it now is thrown back. */
	private static void hits(VoyageSession s, Beast beast, Actor calf) {
		if (beast.wild % 14 == 6) {
			s.sound("voyage.crab_slam", calf.pos(), 0.6F, 1.5F);
			s.effect("dust", calf.pos().add((s.random.nextDouble() - 0.5) * 4.0, 0.2, (s.random.nextDouble() - 0.5) * 4.0), 1.2);
		}

		if (beast.thrown || beast.wild > 40) {
			return;
		}

		Vec3 me = s.pos();
		Vec3 ahead = CALF.step(0.0, 0.0, 1.0).at().subtract(CALF.at());
		double along = Mth.clamp(me.subtract(CALF.at()).dot(ahead), -3.4, 3.4);
		Vec3 off = me.subtract(CALF.at().add(ahead.scale(along)));

		if (Math.hypot(off.x, off.z) < 2.7 && me.y < 72.5) {
			beast.thrown = true;
			Vec3 way = new Vec3(off.x, 0.0, off.z).normalize();
			s.player().setDeltaMovement(way.x * 0.85, 0.36, way.z * 0.85);
			s.player().hurtMarked = true;
			s.shake(1.6, 16);
			s.sound("voyage.crab_slam", me, 0.9F, 1.1F);
		}
	}

	/** Up and down, all round, where it is deep enough. */
	static void mother(VoyageSession s) {
		Actor singer = s.actor("s1.singer");

		if (singer == null) {
			singer = s.cast("s1.singer", "singer", new Where(Where.PLANET, new Vec3(600.0, 60.0, 480.0), 0.0F));
			singer.attentive = false;
			singer.name = "";
			singer.safe = true;
		}

		double t = s.time() * 0.0052;
		double r = 47.0;
		Vec3 at = new Vec3(561.0 + Math.cos(t) * r, 0.0, 500.0 + Math.sin(t) * r);
		Vec3 next = new Vec3(561.0 + Math.cos(t + 0.02) * r, 0.0, 500.0 + Math.sin(t + 0.02) * r);
		singer.x = at.x;
		singer.z = at.z;
		singer.y = s.fogHeight() - 6.4 + Math.sin(s.time() * 0.021) * 3.4;
		singer.yaw = Where.look(at, next);
		singer.headYaw = singer.yaw;
		singer.driven = 0.25F;

		if (singer.y > s.fogHeight() - 4.6 && s.every("s1.back", 6)) {
			s.effect("fogpuff", new Vec3(at.x, s.fogHeight(), at.z), 3.0);
		}

		if (s.every("s1.calls", 330)) {
			s.sound("voyage.singer_call", singer.pos().add(0.0, 5.0, 0.0), 2.6F, 0.72F);
		}
	}
}
