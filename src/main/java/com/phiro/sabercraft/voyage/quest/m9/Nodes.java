package com.phiro.sabercraft.voyage.quest.m9;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Blow;
import com.phiro.sabercraft.voyage.fight.Fx;

/**
 * Phase 34: the ring under the station. Five nodes stand round it; one after the other lies open and
 * can be shut down with a steady hand. Meanwhile a discharge runs round the ring from arc to arc, seen
 * and heard before it strikes, and faster with every node; and somebody always comes down the stairs.
 * What burns in the column says how the plant does: quiet and blue while all five feed it, amber and red
 * the fewer have to carry all of it, then it goes out.
 */
public final class Nodes {
	private static final int[] ORDER = {3, 1, 4, 2, 5};
	/** How long an arc glows before it strikes, how wide it is, what it costs. */
	private static final int WARNS = 24;
	private static final double WIDE = 2.9;
	private static final float HURTS = 4.0F;
	private static final int[] STEP = {26, 23, 20, 18, 16};
	/** So many ticks the light in it takes to go out. */
	private static final int DIES = 46;

	private static final class Ring {
		int off;
		int next = 90;
		int arc;
		int over = -1;
		int clock;
		boolean first;
	}

	private static final String HEART = "reactor.heart";
	/** The foot of the column. */
	private static final Vec3 FOOT = new Vec3(668.0, 120.0, 66.0);
	private static final Vec3 MIDDLE = new Vec3(668.0, 131.6, 66.0);

	private Nodes() {
	}

	/** What burns in it, as it does now. */
	private static Actor heart(VoyageSession s) {
		Actor heart = s.actor(HEART);

		if (heart == null) {
			heart = s.cast(HEART, "dusk_heart", new Where(Where.PLANET, FOOT, 0.0F));
			heart.radius = 0.0F;
			heart.attentive = false;
			heart.safe = true;
			s.showNow("dusk.core.bare", true);
		}

		Ring ring = s.data(Ring.class, Ring::new);
		int state = ring.over < 0 ? Math.min(4, ring.off) : ring.over < DIES ? 5 : 6;

		for (int i = 0; i < ring.off; i++) {
			state |= 4 << ORDER[i];
		}

		heart.state = ring.off < 5 ? state | ORDER[ring.off] << 8 : state;
		return heart;
	}

	/** All five are off and nothing cools it any more: what was dark begins to burn by itself. */
	static void burning(VoyageSession s) {
		s.show("dusk.core.dead", false);
		s.showNow("dusk.core.bare", true);
		Actor heart = s.cast(HEART, "dusk_heart", new Where(Where.PLANET, FOOT, 0.0F));
		heart.radius = 0.0F;
		heart.attentive = false;
		heart.safe = true;
		heart.state = 4 | 31 << 3;
	}

	/** How it sounds (called every tick by whoever is near): it hums while it runs well, it howls and shudders while it carries too much. */
	static void hums(VoyageSession s, int clock, int off) {
		if (clock % 20 == 0) {
			float strain = Math.min(4, off) / 4.0F;
			s.hum("voyage.reactor_calm", MIDDLE, 1.5F * (1.0F - 0.6F * strain), 1.0F + 0.3F * strain, 40);

			if (off > 0) {
				s.hum("voyage.reactor_strain", MIDDLE, 0.5F + 1.2F * strain, 0.8F + 0.35F * strain, 40);
			}
		}
	}

	/** It runs as it always has: for whoever is on the way to it. */
	static void calm(VoyageSession s) {
		heart(s).state = 0;
	}

	/** What the strain does to the hall: it trembles, dust comes down, sparks fly from the frame, steam from the pipes. */
	private static void shudders(VoyageSession s, Ring ring) {
		int off = Math.min(4, ring.off);

		if (off < 2 || ring.clock % (off == 4 ? 34 : off == 3 ? 52 : 80) != 0) {
			return;
		}

		s.shake(0.12 + 0.07 * off, 14);
		double angle = s.random.nextDouble() * Math.PI * 2.0;
		Vec3 wall = MIDDLE.add(Math.cos(angle) * 15.0, 4.0, Math.sin(angle) * 15.0);
		s.effect("dust", wall, 0.9);
		s.effect("sparks", MIDDLE.add(Math.cos(angle + 2.0) * 3.4, 0.4, Math.sin(angle + 2.0) * 3.4), 1.2 + 0.4 * off);
		s.effect("steam", MIDDLE.add(Math.cos(angle + 4.0) * 16.2, -0.6, Math.sin(angle + 4.0) * 16.2), 1.0);
		s.sound("voyage.wall_crack", wall, 0.35F + 0.1F * off, 0.8F + 0.3F * s.random.nextFloat());
	}

	/** Where one takes hold of a node: at its side, between it and the place to stand. */
	private static Vec3 node(int n) {
		Vec3 stand = Where.of("dusk.reactor.node" + n).at();
		Vec3 out = stand.subtract(new Vec3(668.0, stand.y, 66.0)).normalize();
		return stand.add(out.scale(0.7)).add(0.0, 1.2, 0.0);
	}

	public static void stages(Quest quest) {
		quest.stage("reactor")
				.at("dusk.reactor.door")
				.goal(s -> {
					Ring ring = s.data(Ring.class, Ring::new);
					return ring.off < 5 ? node(ORDER[ring.off]).add(0.0, 0.7, 0.0) : null;
				})
				.held()
				.armed()
				.hour(4.1, true)
				.music("music.voyage_fight_2")
				.enter(s -> {
					Ring ring = s.data(Ring.class, Ring::new);

					if (s.restored()) {
						// (What is off stays off, whoever has to come back.)
						s.add("help.m9.reactor", 1);
						ring.off = Math.clamp(s.count("m9.nodes"), 0, 4);
					} else {
						s.count("m9.nodes", 0);
					}

					for (int i = 0; i < 5; i++) {
						s.show("dusk.node." + ORDER[i] + ".off", i < ring.off);
					}

					heart(s);
					Dusk.opened(s, 5);
					Dusk.alarm(s);
					Dusk.follow(s, true);
					Companions.stay(s, Dusk.mate(s), Where.of("dusk.reactor.safe3"));
					s.after(20, () -> Dusk.voice(s, "reactor"));
					s.after(120, () -> Dusk.say(s, "reactor"));
					s.after(60, () -> s.hint("hint.m9.node"));
					node(s);
				})
				.tick(Nodes::tick)
				.until(s -> s.has("tmp.m9.dark"));
	}

	/** The one that lies open now. */
	private static void node(VoyageSession s) {
		Ring ring = s.data(Ring.class, Ring::new);
		int n = ORDER[ring.off];
		int hold = s.count("help.m9.reactor") > 0 ? 18 : 32;
		s.spot("m9.node", node(n)).text("m9.node").hold(hold).radius(0.9F).then(x -> shut(x, n));
	}

	private static void shut(VoyageSession s, int n) {
		Ring ring = s.data(Ring.class, Ring::new);
		ring.off++;
		s.count("m9.nodes", ring.off);
		s.unspot("m9.node");
		s.show("dusk.node." + n + ".off", true);
		s.sound("voyage.coupling_burst", node(n), 1.0F, 0.9F);
		s.effect("electric", node(n), 1.4);
		s.shake(0.5, 12);

		if (ring.off == 2) {
			// (Fewer for whoever had to come back here before.)
			Fights.wave(s, "stairs", "storm", s.count("help.m9.reactor") > 0 ? 2 : 3, "dusk.reactor.out", "dusk.low.1");
		} else if (ring.off == 4) {
			Fights.wave(s, "stairs2", "storm", 1, "dusk.reactor.door");

			if (s.count("help.m9.reactor") < 2) {
				Fights.wave(s, "stairs2", "shock", 1, "dusk.reactor.out");
			}
		}

		if (ring.off < 5) {
			heart(s);
			node(s);

			if (ring.off == 2 || ring.off == 4) {
				s.after(50, () -> Dusk.say(s, ring.off < 4 ? "strain" : "last"));
			}

			return;
		}

		ring.over = 0;
		heart(s);
		s.music("none");
		s.unhum("voyage.reactor_calm");
		s.unhum("voyage.reactor_strain");
		s.sound("voyage.reactor_fail", MIDDLE, 2.2F, 1.0F);
		s.effect("electric", MIDDLE.add(0.0, 2.0, 0.0), 3.0);
		s.shake(1.4, 50);
	}

	private static void tick(VoyageSession s) {
		Ring ring = s.data(Ring.class, Ring::new);
		ring.clock++;

		if (ring.over < 0) {
			hums(s, ring.clock, ring.off);
			shudders(s, ring);
		}

		if (ring.over >= 0) {
			ring.over++;

			if (ring.over < DIES && ring.over % 9 == 4) {
				s.effect("sparks", MIDDLE.add(s.random.nextGaussian() * 1.5, 3.0 - ring.over * 0.12, s.random.nextGaussian() * 1.5), 2.0);
			}

			if (ring.over == DIES) {
				// (With it goes every lamp of the house.)
				heart(s);
				s.show("dusk.core.dead", true);
				s.showNow("dusk.alarm", false);
				s.showNow("dusk.dark", true);
				Fights.truce(s, 200);

				// Whoever still stands there runs from the dark.
				for (var actor : java.util.List.copyOf(s.actors())) {
					if (actor.side == com.phiro.sabercraft.voyage.Actor.Side.ENEMY && !actor.down()) {
						Fights.calm(actor);
						s.walk(actor, Where.of("dusk.low.1"), 4.4, () -> s.remove(actor));
					}
				}
			} else if (ring.over == DIES + 72) {
				s.set("tmp.m9.dark");
			}

			return;
		}

		if (--ring.next > 0) {
			return;
		}

		// The discharge goes on to the next arc; every other round it turns and comes back.
		int off = Math.min(4, ring.off);
		ring.arc++;
		int round = ring.arc / 5;
		int k = ring.arc % 5;
		int arc = round % 2 == 0 ? k + 1 : 5 - k;
		// (While somebody has to be fought as well, it takes its time.)
		ring.next = STEP[off] + (k == 4 ? 46 : 0) + (s.threatened() ? 10 : 0);
		Vec3 at = Where.of("dusk.reactor.arc" + arc).at();
		Fx.draw(s, "zone", at, at, WIDE, WARNS, 0x7FC8FF);
		s.sound("voyage.arc_charge", at.add(0.0, 1.0, 0.0), 0.7F, 1.0F + 0.04F * off);
		s.after(WARNS, () -> strikes(s, at));
	}

	private static void strikes(VoyageSession s, Vec3 at) {
		s.effect("electric", at.add(0.0, 1.0, 0.0), 2.2);
		s.effect("electric", at.add(0.0, 2.2, 0.0), 1.4);
		s.sound("story.reactor_arc", at.add(0.0, 1.0, 0.0), 0.8F, 1.0F + 0.1F * s.random.nextFloat());
		Vec3 me = s.pos();

		if (Math.hypot(me.x - at.x, me.z - at.z) < WIDE && Math.abs(me.y - at.y) < 3.0 && !Blow.evading(s)) {
			Blow.hurt(s, at, HURTS * s.difficulty().bossDamage, 0.5);
			// (One stroke is enough to learn from: the next comes later.)
			s.data(Ring.class, Ring::new).next += 26;
			s.shake(0.8, 10);
		}

		// Whoever fights there gets it as well.
		for (var actor : s.around(at, WIDE)) {
			if (actor.side == com.phiro.sabercraft.voyage.Actor.Side.ENEMY && !actor.down()) {
				Fights.hit(s, actor, new com.phiro.sabercraft.voyage.Brain.Hit(com.phiro.sabercraft.voyage.Brain.Kind.BLAST, 9.0F, at, true));
			}
		}
	}
}
