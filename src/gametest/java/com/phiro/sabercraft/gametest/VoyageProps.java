package com.phiro.sabercraft.gametest;

import java.util.Locale;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Mate;
import com.phiro.sabercraft.voyage.force.Movable;

/**
 * Phase 34: things set up round the player for the tests ({@code VoyagePlay}: {@code prop ...}). Places
 * are to the left of the player, up, and ahead, on the ground there (a height counts from it).
 *
 * <pre>
 * prop crate a 0 0 6 [weight]          a crate the Force moves
 * prop slot a -3 0 6                   its place (flag tmp.slot.a)
 * prop slab b 2 0 7                    a slab on a rail three blocks up that sinks (flag tmp.slab.b)
 * prop lever c 0 1.5 9                 flag tmp.lever.c
 * prop ledge 0 3 7                     a leap ledge (put blocks there with cmd)
 * prop echo d 0 0 5                    a place that remembers
 * prop thing e 0 0 4                   something to strike to pieces (flag tmp.broken.e)
 * prop mate kestrel / stay kestrel 2 0 5 / task kestrel 2 0 5 / down kestrel
 * prop friend f 3 0 2                  a townsman who fights beside the player
 * prop foe a storm 0 0 8 [180]         an enemy of its own group, turned away from the player (180: towards)
 * prop patrol a -4 0 9 4 0 9           it goes from one to the other
 * prop hazard 0 0 6                    the opponent of a duel is stunned there while the flag tmp.power is set
 * prop tear                            its shield is torn away (flag tmp.torn)
 * prop rest r 0 0 2                    a place to rest (use rest.r)
 * prop wave w storm 2 0 0 12           so many come in there (flag tmp.cleared.w once they are down)
 * </pre>
 */
final class VoyageProps {
	private VoyageProps() {
	}

	private static double number(String[] words, int index, double other) {
		return index < words.length ? Double.parseDouble(words[index]) : other;
	}

	private static Where at(VoyageSession s, String[] words, int from) {
		Where me = new Where(s.place(), s.pos(), s.player().getYRot());
		Where there = me.step(number(words, from, 0), 0.0, number(words, from + 2, 4));
		double floor = s.ways(s.place()).floor(there.at().x, there.at().y, there.at().z, 6.0);
		return new Where(there.place(), new Vec3(there.at().x, (Double.isNaN(floor) ? there.at().y : floor) + number(words, from + 1, 0), there.at().z), me.yaw() + 180.0F);
	}

	static void put(VoyageSession s, String[] words) {
		String what = words[1];
		String id = words.length > 2 ? words[2] : "";

		switch (what) {
			case "crate" -> Force.movable(s, "prop." + id, "crate", at(s, words, 3), number(words, 6, 1.0));
			case "slot" -> Force.movable(s, "prop." + id).to(at(s, words, 3), x -> x.set("tmp.slot." + id));
			case "slab" -> {
				Where where = at(s, words, 3);
				Movable slab = Force.movable(s, "prop." + id, "slab", where, 1.6).size(0.9, 1.0);
				slab.rail(where.at().add(0.0, 3.0, 0.0), x -> x.set("tmp.slab." + id)).sinks(1.2);
			}
			case "lever" -> Force.lever(s, id, at(s, words, 3), x -> x.set("tmp.lever." + id));
			case "ledge" -> Force.ledge(s, at(s, words, 2).at());
			case "echo" -> {
				Where where = at(s, words, 3);
				Force.echo(s, id, where, e -> e
						.figure("one", "wenna", where.step(1.5, 0.0, -1.0))
						.enter(20, "two", "child:3", where.step(-1.5, 0.0, 0.0))
						.act(0, "one", "lookout").say(30, "one", "~mate.kestrel.idle.1").walk(70, "two", where.step(1.0, 0.0, -2.0), 1.2)
						.face(100, "one", "two").say(110, "two", "~mate.kestrel.idle.2").then(x -> x.set("tmp.heard." + id)));
			}
			case "thing" -> Fights.thing(s, "prop." + id, "crate", at(s, words, 3), 20.0F, x -> x.set("tmp.broken." + id));
			case "mate" -> Companions.follow(s, id);
			case "stay" -> Companions.stay(s, id, at(s, words, 3));
			case "task" -> Companions.task(s, id, at(s, words, 3), "type", 60, () -> s.set("tmp.task." + id));
			case "down" -> {
				Mate mate = Companions.mate(s, id);
				Fights.hit(s, mate.actor, new com.phiro.sabercraft.voyage.Brain.Hit(com.phiro.sabercraft.voyage.Brain.Kind.BLAST, 500.0F, s.pos(), true));
			}
			case "friend" -> Fights.ally(s, "friend." + id, "gunman", at(s, words, 3));
			case "foe" -> {
				Where there = at(s, words, 4);
				Fights.foe(s, id, words[3], there.facing(there.yaw() + 180.0F + (float) number(words, 7, 0.0)));
			}
			case "patrol" -> Fights.patrol(s.actor(id), java.util.List.of(at(s, words, 3), at(s, words, 6)));
			case "wave" -> {
				Fights.wave(s, id, words[3], (int) number(words, 4, 2), java.util.List.of(at(s, words, 5)));
				s.set("tmp.wave." + id);
			}
			case "hazard" -> {
				if (s.actor("boss").brain instanceof com.phiro.sabercraft.voyage.fight.Boss boss) {
					boss.hazard(at(s, words, 2).at(), 4.0, 80, x -> x.has("tmp.power"));
				}
			}
			case "tear" -> {
				if (s.actor("boss").brain instanceof com.phiro.sabercraft.voyage.fight.HammerCaptain captain && captain.tearShield(s)) {
					s.set("tmp.torn");
				}
			}
			case "rest" -> com.phiro.sabercraft.voyage.fight.Healing.place(s, id, at(s, words, 3));
			default -> throw new IllegalArgumentException("no such thing to set up: " + what);
		}
	}

	/** Where someone is and what they do. */
	static String tell(VoyageSession s, String key) {
		Actor a = s.actor(key);
		return a == null ? "nobody" : String.format(Locale.ROOT, "%s %.2f %.2f %.2f (%.1f off) act '%s' pose %s health %.0f progress %.2f state %x", key, a.x, a.y, a.z, a.distance(s.pos()), a.act,
				a.pose, a.health, a.progress, a.state) + thinks(a);
	}

	/** Where one who fights wants to go, and whether it knows the way. */
	private static String thinks(Actor a) {
		StringBuilder out = new StringBuilder();

		for (Class<?> type = a.brain == null ? null : a.brain.getClass(); type != null; type = type.getSuperclass()) {
			for (java.lang.reflect.Field field : type.getDeclaredFields()) {
				if (java.util.Set.of("spot", "clear", "stands", "direct", "way", "wayTo", "stuck").contains(field.getName())) {
					try {
						field.setAccessible(true);
						out.append(' ').append(field.getName()).append(' ').append(field.get(a.brain));
					} catch (IllegalAccessException error) {
						out.append(" ?");
					}
				}
			}
		}

		return out.toString();
	}
}
