package com.phiro.sabercraft.voyage.quest.s2;

import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Side;

/**
 * Phase 34: three things that do not fit, each followed to where it comes from: the flowers, the lamp,
 * the two metres. In any order; and at any time of the story, with whoever is there then.
 */
public final class Leads {
	static final Where ODA = Where.map(193.6, 104.0, 303.4, 180.0F);
	private static final Vec3 WHALE = new Vec3(533.0, 54.0, 317.6);
	private static final Vec3 CAN = new Vec3(531.6, 53.0, 318.0);
	private static final Vec3 PRINTS = new Vec3(537.6, 53.0, 320.4);
	private static final Vec3 TIN = new Vec3(471.75, 114.0, 232.35);
	private static final Vec3 LETTER = new Vec3(303.0, 86.0, 366.25);
	private static final Vec3 NOTCH = new Vec3(259.4, 106.75, 245.1);
	private static final Vec3 BOOK = new Vec3(259.95, 105.79, 253.35);
	/** Where his tower's bell lies when the tower has fallen: there he sits by day, there his notebook was put. */
	private static final Where BELL = Where.map(281.9, 87.0, 235.6, 38.0F);
	private static final Vec3 CRATE = new Vec3(282.4, 87.0, 236.4);
	private static final Vec3 LAID = CRATE.add(0.0, 0.46, 0.0);

	private Leads() {
	}

	/** Wenna has left the lamp by now and lives in the kitchen of the house. */
	static boolean late(VoyageSession s) {
		return s.done("m6");
	}

	/** Whether she is there to be talked to at all. */
	static boolean wenna(VoyageSession s) {
		return !s.has("c2.taken.wenna") || s.done("m9");
	}

	static boolean dead(VoyageSession s) {
		return s.has("c2.oswin.dead");
	}

	static Actor thing(VoyageSession s, String key, String look, Vec3 at, float yaw) {
		Actor thing = s.cast(key, look, new Where(Where.PLANET, at, yaw));
		thing.attentive = false;
		thing.name = "";
		return thing;
	}

	private static Vec3 head(VoyageSession s, String key, Vec3 otherwise) {
		Actor actor = s.actor(key);
		return actor == null ? otherwise : actor.pos().add(0.0, actor.height * actor.scale + 0.4, 0.0);
	}

	public static void stages(Quest quest) {
		quest.stage("oda")
				.goal(s -> head(s, "oda", ODA.at().add(0.0, 2.0, 0.0)))
				.enter(s -> s.unset("tmp.s2.sent"))
				.tick(s -> Side.fetch(s, "oda", ODA, 16.0, "scrub"))
				.talk("oda", "s2.oda")
				.until(s -> s.has("tmp.s2.sent"));

		quest.stage("three")
				.goal(Leads::nearest)
				.part("flowers", "s2.flowers")
				.part("lamp", s -> s.has("s2.lamp"), s -> !late(s))
				.part("lamp.late", s -> s.has("s2.lamp"), Leads::late)
				.part("length", s -> s.has("s2.length"), s -> !dead(s))
				.part("length.late", s -> s.has("s2.length"), Leads::dead)
				.enter(Leads::set)
				.tick(Leads::tick)
				.talk("wenna", s -> s.has("s2.lamp") ? null : late(s) ? "s2.wenna.after" : s.has("s2.saw.tin") ? "s2.wenna.before" : null)
				.talk("oswin", s -> s.has("s2.length") ? null : "s2.oswin");
	}

	/** The marker is at the nearest of those that are open. */
	private static @Nullable Vec3 nearest(VoyageSession s) {
		Vec3 best = null;
		Vec3[] open = {s.has("s2.flowers") ? null : head(s, "bo", WHALE.add(0.0, 1.4, 0.0)), s.has("s2.lamp") ? null : lamp(s), s.has("s2.length") ? null : dead(s) ? book(s).add(0.0, 0.5, 0.0) : head(s, "oswin", his(s).at().add(0.0, 1.8, 0.0))};

		if (open[0] != null && (s.actor("bo") == null || !s.actor("bo").quest.equals("s2"))) {
			open[0] = WHALE.add(0.0, 1.4, 0.0);
		}

		for (Vec3 at : open) {
			if (at != null && (best == null || s.pos().distanceToSqr(at) < s.pos().distanceToSqr(best))) {
				best = at;
			}
		}

		return best;
	}

	private static boolean fallen(VoyageSession s) {
		return s.has("w.town.tower.fallen");
	}

	private static Where his(VoyageSession s) {
		return fallen(s) ? BELL : Where.of("town.tower.home");
	}

	private static Vec3 book(VoyageSession s) {
		return fallen(s) ? LAID : BOOK;
	}

	private static Vec3 lamp(VoyageSession s) {
		if (late(s)) {
			return wenna(s) ? head(s, "wenna", Where.of("house.kitchen").at().add(0.0, 1.8, 0.0)) : LETTER.add(0.0, 0.5, 0.0);
		}

		return s.has("s2.saw.tin") ? head(s, "wenna", Where.of("light.table").at().add(0.0, 1.8, 0.0)) : TIN.add(0.0, 0.5, 0.0);
	}

	private static void set(VoyageSession s) {
		if (!s.has("s2.flowers")) {
			thing(s, "s2.can", "prop:bucket", CAN, 20.0F);
			thing(s, "s2.prints", "thing:prints", PRINTS.add(0.0, 0.01, 0.0), 40.0F);
			see(s, "can", CAN.add(0.0, 0.3, 0.0), 0.45F, "s2.whale.can", "s2.whale.can.2");
			see(s, "prints", PRINTS.add(0.0, 0.2, 0.0), 0.9F, "s2.whale.prints");
		}

		if (!late(s)) {
			thing(s, "s2.tin", "thing:tin", TIN, 8.0F);

			if (!s.has("s2.saw.tin")) {
				see(s, "tin", TIN.add(0.0, 0.08, 0.0), 0.35F, "s2.light.wicks");
			}
		} else if (!wenna(s) && !s.has("s2.lamp")) {
			thing(s, "s2.slip", "thing:slip", LETTER, -14.0F);
			Side.spot(s, "s2.letter", LETTER.add(0.0, 0.05, 0.0)).text("s2.letter").radius(0.4F).reach(3.0F).then(x -> {
				x.unspot("s2.letter");
				x.note("s2.letter");
				x.sound("voyage.cloth_flap", LETTER, 0.5F, 1.5F);
				x.after(100, () -> {
					Side.think(x, "s2.light.letter");
					x.set("s2.lamp");
					all(x);
				});
			});
		}

		if (!s.has("s2.length")) {
			if (!fallen(s)) {
				see(s, "notch", NOTCH, 0.4F, "s2.tower.notch");
			}

			if (dead(s)) {
				Vec3 book = book(s);

				if (fallen(s)) {
					thing(s, "s2.crate", "prop:crate_small:1", CRATE, 24.0F);
				}

				thing(s, "s2.book", "thing:notebook", book, 30.0F);
				Side.spot(s, "s2.book", book.add(0.0, 0.05, 0.0)).text("s2.book").radius(0.4F).reach(3.0F).then(x -> {
					x.unspot("s2.book");
					x.note("s2.book");
					x.sound("voyage.cloth_flap", book, 0.5F, 1.4F);
					x.set("s2.length");
					x.after(100, () -> all(x));
				});
			}
		}

		all(s);
	}

	private static void see(VoyageSession s, String what, Vec3 at, float radius, String... thoughts) {
		if (s.has("s2.saw." + what)) {
			return;
		}

		Side.spot(s, "s2." + what, at).text(what.equals("tin") ? "s2.wicks" : "s2." + what).radius(radius).reach(3.4F).hold(8).then(x -> {
			x.unspot("s2." + what);
			x.set("s2.saw." + what);
			x.sound("voyage.cloth_flap", at, 0.4F, 1.3F);
			Side.think(x, thoughts);
		});
	}

	private static void tick(VoyageSession s) {
		Side.release(s, "oda", "bo", "oswin", "wenna");
		flowers(s);

		if (!s.has("s2.lamp") && wenna(s)) {
			if (late(s)) {
				Actor wenna = Side.fetch(s, "wenna", Where.of("house.kitchen.seat"), 26.0, "think");
				sits(wenna);
			} else if (s.has("s2.saw.tin")) {
				sits(Side.fetch(s, "wenna", Where.of("light.table.seat"), 12.0, "drink"));
			}
		}

		if (!s.has("s2.length") && !dead(s)) {
			Side.fetch(s, "oswin", his(s), 7.0, fallen(s) ? "listen" : "drink");
		}

		// (What was said is remembered by the talks themselves, in the two flags.)
		if (!s.talking() && s.every("s2.all", 10)) {
			all(s);
		}
	}

	private static void sits(@Nullable Actor actor) {
		if (actor != null && actor.quest.equals("s2") && actor.pose == Actor.Pose.STAND) {
			actor.pose(Actor.Pose.SIT).hold("cup");
		}
	}

	/** One has only just looked round, and he comes with the next can. */
	private static void flowers(VoyageSession s) {
		if (s.has("s2.flowers") || !s.on(Where.PLANET)) {
			return;
		}

		Actor bo = s.actor("bo");
		boolean ours = bo != null && bo.quest.equals("s2");

		if (!s.near(WHALE, 30.0)) {
			return;
		}

		if (!ours) {
			if (s.has("s2.saw.can") && s.has("s2.saw.prints") && Side.quiet(s) && s.every("s2.looks", 20)) {
				s.add("tmp.s2.wait", 1);

				if (s.count("tmp.s2.wait") < 5) {
					return;
				}

				Where to = Side.ground(s, 534.6, 53.4, 318.2, 150.0F);
				Actor comes = s.cast("bo", Side.unseen(s, Side.ground(s, 551.0, 54.0, 329.0, 130.0F), to.at()));
				comes.hold("bucket");
				comes.talk = "";
				Side.think(s, "s2.whale.comes");
				s.walk(comes, to, 1.5, () -> {
					comes.act("pour");
					s.sound("voyage.water_drip", comes.pos(), 0.7F, 0.8F);
					s.after(70, () -> s.set("tmp.s2.poured"));
				});
			}

			return;
		}

		if (s.has("tmp.s2.poured") && !s.has("tmp.s2.whale") && s.near(bo.pos(), 5.0) && !s.talking()) {
			s.set("tmp.s2.whale");
			bo.act("");
			s.talk("s2.whale", () -> {
				s.set("s2.flowers");
				all(s);
				Actor goes = s.actor("bo");

				if (goes != null) {
					s.after(30, () -> s.walk(goes, Side.ground(s, 551.0, 54.0, 329.0, -40.0F), 1.3, () -> {
					}));
				}
			}, "bo");
		}
	}

	private static void all(VoyageSession s) {
		if (s.has("s2.flowers") && s.has("s2.lamp") && s.has("s2.length") && !s.has("tmp.s2.three")) {
			s.set("tmp.s2.three");
			s.after(50, () -> s.after(Side.think(s, "s2.three.all"), () -> s.next("s2", "three")));
		}
	}
}
