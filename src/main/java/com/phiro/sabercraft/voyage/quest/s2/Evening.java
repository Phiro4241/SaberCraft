package com.phiro.sabercraft.voyage.quest.s2;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Side;

/** Phase 34: the evening of the same day: who has come to read it, or, if nothing is to be read, who stands at the stone. */
public final class Evening {
	private static final Where IN = Where.map(194.0, 104.0, 284.0, 0.0F);
	private static final Where PATH = Where.map(204.4, 104.4, 161.6, 150.0F);
	private static final Where READS = Where.map(200.35, 104.0, 299.9, -90.0F);
	private static final Where BENCHES = Where.map(195.6, 104.0, 294.6, -50.0F);
	private static final Where ODA = Where.map(199.3, 104.0, 302.6, -120.0F);
	private static final Where PLANES = Where.map(196.6, 104.0, 303.2, -100.0F);

	private Evening() {
	}

	/** Which of its ends it is. */
	static String end(VoyageSession s) {
		if (s.has("s2.tam")) {
			return Leads.dead(s) ? "tam.late" : "tam";
		}

		if (s.has("s2.jorin")) {
			return s.done("m10") && s.has("c2.jorin.home") ? "jorin.self" : Leads.wenna(s) ? "jorin.wenna" : "jorin.alone";
		}

		return Leads.wenna(s) ? "none" : "none.alone";
	}

	private static boolean outside(VoyageSession s) {
		return end(s).startsWith("none");
	}

	public static void stages(Quest quest) {
		quest.stage("after")
				.at(s -> outside(s) ? PATH : IN)
				.goal(s -> outside(s) ? Grave.STONE.add(0.0, 1.4, 0.0) : READS.at().add(0.0, 2.2, 0.0))
				.part("lamp", s -> s.has("grave.lit"), s -> s.has("tmp.s2.light"))
				.held()
				.empty()
				.hour(20.1, true)
				.weather(0.0F)
				.enter(Evening::enter)
				.tick(Evening::tick);
	}

	static void people(VoyageSession s) {
		for (String key : new String[] {"oda", "bo", "oswin", "wenna", "jorin"}) {
			Actor actor = s.actor(key);

			if (actor != null) {
				s.dismiss(key);
			}
		}

		switch (end(s)) {
			case "tam" -> {
				s.cast("oswin", READS).act("touch");
				s.cast("bo", Where.map(198.5, 104.0, 301.0, -70.0F)).act("");
				s.cast("oda", PLANES).hold("tool").act("scrub");
			}
			case "tam.late" -> {
				s.cast("bo", BENCHES).act("");
				s.cast("oda", ODA).act("");
			}
			case "jorin.wenna" -> {
				s.cast("wenna", READS).act("touch");
				s.cast("bo", BENCHES).act("");
				s.cast("oda", PLANES).hold("tool").act("scrub");
			}
			case "jorin.alone" -> {
				s.cast("bo", READS).act("read");
				s.actor("bo").hold("flower");
				s.cast("oda", ODA).act("");
			}
			case "jorin.self" -> {
				s.cast("jorin", "jorin:bare", READS).act("think");
				s.cast("oda", PLANES).hold("tool").act("scrub");
			}
			default -> {
				at(s, "bo", 195.9, 146.3).hold("flower");

				if (Leads.wenna(s)) {
					at(s, "wenna", 194.9, 149.2);
				} else {
					at(s, "oda", 194.9, 149.2);
				}
			}
		}
	}

	private static Actor at(VoyageSession s, String key, double x, double z) {
		Where where = Side.ground(s, x, 103.6, z, 0.0F);
		return s.cast(key, where.facing(Where.look(where.at(), Grave.STONE)));
	}

	private static void enter(VoyageSession s) {
		Kit.hands(s, false);
		s.tp(outside(s) ? PATH : IN);
		s.music(outside(s) ? "music.voyage_oldquay" : "music.voyage_names");
		// (The ground out there is only there once one has arrived.)
		s.after(outside(s) ? 12 : 1, () -> {
			people(s);
			s.set("tmp.s2.there");
		});
	}

	private static void tick(VoyageSession s) {
		if (!s.has("tmp.s2.there") || s.has("tmp.s2.said") || s.talking()) {
			return;
		}

		Vec3 where = outside(s) ? Grave.STONE.add(1.4, 0.0, 1.0) : end(s).equals("tam.late") ? ODA.at() : READS.at();

		if (!s.near(where, outside(s) ? 5.5 : 5.0)) {
			return;
		}

		s.set("tmp.s2.said");
		String end = end(s);

		for (String key : new String[] {"oswin", "wenna", "bo", "jorin"}) {
			Actor actor = s.actor(key);

			if (actor != null && actor.act.equals("touch")) {
				s.after(30, () -> actor.act(""));
			}
		}

		Runnable then = switch (end) {
			case "none", "none.alone" -> () -> light(s);
			default -> () -> s.after(20, () -> s.talk("s2.board", () -> s.film("s2.last", x -> x.next()), "oda"));
		};
		s.after(24, () -> s.talk("s2.end." + end, then, end.equals("tam") ? new String[] {"oswin", "bo"} : end.equals("jorin.wenna") ? new String[] {"wenna", "bo"} : end.equals("jorin.self") ? new String[] {"jorin"}
				: end.equals("none") ? new String[] {"wenna", "bo"} : new String[] {"bo", "oda"}));
	}

	/** (From a talk.) He does come to the front after all. */
	public static void comes(VoyageSession s) {
		Actor bo = s.actor("bo");

		if (bo != null) {
			s.walk(bo, Where.map(200.2, 104.0, 299.4, -90.0F), 0.9, () -> bo.act("pray"));
		}
	}

	private static void light(VoyageSession s) {
		s.set("tmp.s2.light");
		Side.spot(s, "s2.light", Grave.LAMP).text("s2.light").hold(26).radius(0.5F).reach(3.6F).then(x -> {
			x.unspot("s2.light");
			x.set("grave.lit");
			x.show("grave.lamp", true);
			x.sound("voyage.lamp_on", Grave.LAMP, 0.8F, 0.9F);
			x.effect("lampflare", Grave.LAMP, 0.8);
			x.after(24, () -> x.film(end(x).equals("none") ? "s2.light" : "s2.light.alone", y -> y.next()));
		});
	}
}
