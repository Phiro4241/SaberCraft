package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.voyage.figure.Bodies;
import com.phiro.sabercraft.voyage.quest.Sit;

/**
 * Development tool, Phase 34: whether everybody near the player is somewhere where a body can be, as things stand now: nobody
 * in somebody else (their bodies as they are drawn), nobody in the air, sunk, in a wall, on a seat that is none. Used by
 * whoever looks on ({@code VoyageAudit}) and by the run through all stages ({@link StageRun}).
 */
public final class Stands {
	/** So deep two bodies may be in each other before one sees it. */
	private static final float DEEP = 0.045F;
	private static final double SEAT = 0.5;

	private Stands() {
	}

	/** What is wrong now with those within {@code radius}, one line each, by a name that stays the same as long as it lasts. {@code moving}: also with those who walk. */
	public static Map<String, String> look(VoyageSession s, double radius, boolean moving) {
		Map<String, String> now = new TreeMap<>();
		List<Actor> people = new ArrayList<>();

		for (Actor actor : s.actors()) {
			if (someone(actor) && s.on(actor.place) && (moving || rests(actor)) && s.seenFrom(actor) < radius) {
				people.add(actor);
			}
		}

		for (int i = 0; i < people.size(); i++) {
			Actor a = people.get(i);

			for (int j = i + 1; j < people.size(); j++) {
				Actor b = people.get(j);

				if (!close(a, b) || Math.abs(a.y - b.y) < 0.3) {
					Bodies.Clash clash = Bodies.clash(a, b);

					// (Whoever is close on purpose holds a hand, or an arm round somebody.)
					double far = Math.hypot(a.x - b.x, a.z - b.z);

					// (Two of the town who go past each other may brush sleeves.)
					if (far > 0.5 && a.quest.isEmpty() && b.quest.isEmpty() && !(rests(a) && rests(b))) {
						continue;
					}

					boolean stand = !close(a, b) && s.film == null && a.brain == null && b.brain == null && a.pose == Actor.Pose.STAND && b.pose == Actor.Pose.STAND && rests(a) && rests(b);

					// (Nor is a sleeve between somebody of the town and somebody of the story of whom one goes past: no more than the game itself lets be.)
					boolean passing = passes(a, b) || passes(b, a);

					if (passing && far > 0.5 && clash.deep() <= Room.LEAST) {
						continue;
					}

					if (clash.deep() > (close(a, b) ? 0.22F : DEEP) || stand && far < Math.min(0.7, Room.apart(a, b)) - 0.02 && Math.abs(a.y - b.y) < 1.2) {
						now.put((passing ? "two passing " : "two ") + a.key + " " + b.key, String.format(Locale.ROOT, "TWO IN ONE PLACE (%s %.2f, %.2f apart): ", clash.what(), clash.deep(), Math.hypot(a.x - b.x, a.z - b.z)) + tell(a) + " | " + tell(b));
					}
				}
			}

			if (rests(a) && !small(a)) {
				String wrong = Room.carried(s, a) ? null : stands(s, a);

				if (wrong != null) {
					now.put(wrong.substring(0, 4) + a.key + " " + Mth.floor(a.x) + " " + Mth.floor(a.z), wrong + ": " + tell(a));
				}
			}
		}

		return now;
	}

	/** The parts of what is to be done now that count as done, as {@code quest.stage/part}. */
	public static java.util.Set<String> parts(VoyageSession s) {
		java.util.Set<String> all = new java.util.TreeSet<>();

		s.progress().quests.forEach((id, at) -> {
			Quest quest = Quests.get(id);
			Quest.Stage stage = quest == null ? null : quest.get(at);

			if (stage != null) {
				stage.parts.forEach((part, done) -> {
					if (done.test(s)) {
						all.add(id + "." + at + "/" + part);
					}
				});
			}
		});
		return all;
	}

	/** Whether the player is in somebody (their own body where it is drawn, as in a film). */
	public static @Nullable String player(VoyageSession s) {
		if (Vehicles.riding(s) || !s.player().isAlive()) {
			return null;
		}

		boolean sits = s.has("tmp.sits") || Sit.sits(s);
		Vec3 at = s.pos();
		Actor me = new Actor("(player)", "man:7", new Where(s.place(), at.subtract(0.0, sits ? SEAT : 0.0, 0.0), s.player().getYRot()));
		me.pose = sits ? Actor.Pose.SIT : Actor.Pose.STAND;

		for (Actor b : s.actors()) {
			if (someone(b) && s.on(b.place) && !b.close.contains("") && b.distance(at) < 2.5) {
				Bodies.Clash clash = Bodies.clash(me, b);

				if (clash.deep() > DEEP) {
					return String.format(Locale.ROOT, "THE PLAYER IN SOMEBODY (%s %.2f, %.2f apart): ", clash.what(), clash.deep(), Math.hypot(me.x - b.x, me.z - b.z)) + tell(me) + " | " + tell(b);
				}
			}
		}

		return null;
	}

	/** Whether the player stands in something firm; a step of the ground a hand high beside the feet is nothing to be stuck in. */
	public static boolean stuck(VoyageSession s) {
		AABB body = s.player().getBoundingBox().deflate(0.05);
		return s.player().isAlive() && !s.player().isPassenger() && !s.has("tmp.sits") && !Sit.sits(s) && !s.level().noCollision(s.player(), body.setMinY(body.minY + 0.25));
	}

	/** The named places of the planet whose name begins so where a player set down would stand in something firm, as the world is now. */
	public static List<String> shut(VoyageSession s, String prefix) {
		List<String> shut = new ArrayList<>();

		for (com.phiro.sabercraft.planet.OsmaraMap.Mark mark : com.phiro.sabercraft.planet.OsmaraMap.get().marks(prefix)) {
			Where at = Where.of(mark.name());
			Vec3 feet = s.world(at.at());
			AABB body = new AABB(feet.x - 0.25, feet.y + 0.3, feet.z - 0.25, feet.x + 0.25, feet.y + 1.75, feet.z + 0.25);

			if (!s.level().noCollision(s.player(), body)) {
				shut.add(String.format(Locale.ROOT, "%s (%.2f %.2f %.2f)", mark.name(), mark.x(), mark.y(), mark.z()));
			}
		}

		return shut;
	}

	/** Whether that one is just on their way, and one of the two lives in the town. */
	private static boolean passes(Actor a, Actor b) {
		return a.walking() && (a.quest.isEmpty() || b.quest.isEmpty());
	}

	private static boolean rests(Actor a) {
		return !a.walking() && a.moved < 0.01F && a.driven < 0.01F && !(a.quest.isEmpty() && a.between);
	}

	private static boolean close(Actor a, Actor b) {
		return a.close.contains(b.key) || b.close.contains(a.key);
	}

	static boolean small(Actor a) {
		return a.height * a.scale < 0.9F;
	}

	/** (Beasts, ships, gulls in the air, the stone that is held up have their own rules.) */
	public static boolean someone(Actor a) {
		return Room.body(a) && a.pose != Actor.Pose.RIDE;
	}

	static String tell(Actor a) {
		return String.format(Locale.ROOT, "%s (%s) at %s %.2f %.2f %.2f yaw %.0f, %s%s%s", a.key, a.look, a.place, a.x, a.y, a.z, a.yaw, a.pose, a.act.isEmpty() ? "" : " " + a.act, (a.walking() ? " walks" : a.moved + a.driven > 0.01F ? " goes" : "") + (a.quest.isEmpty() ? "" : ", of " + a.quest));
	}

	/** Where a body on its knees or on the ground touches it, besides the middle: beside and before the origin, and what it is. */
	private record Limb(double side, double front, String name) {
	}

	private static final List<Limb> KNEELS = List.of(new Limb(0.12, 0.0, "KNEE"), new Limb(-0.12, 0.0, "KNEE"), new Limb(0.12, 0.33, "FOOT"), new Limb(-0.12, 0.33, "FOOT"),
			new Limb(0.12, -0.36, "TOES"), new Limb(-0.12, -0.36, "TOES"));
	private static final List<Limb> SITS_LOW = List.of(new Limb(0.12, 0.3, "LEG"), new Limb(-0.12, 0.3, "LEG"), new Limb(0.12, 0.55, "FOOT"), new Limb(-0.12, 0.55, "FOOT"));

	/** Whether a knee, a foot or the toes of whoever kneels or sits on the ground hang in the air or are in it, or null. */
	private static @Nullable String limbs(VoyageSession s, Actor a, Vec3 at, boolean ship) {
		List<Limb> limbs = a.pose == Actor.Pose.KNEEL ? KNEELS : a.pose == Actor.Pose.GROUND ? SITS_LOW : List.of();
		double rad = Math.toRadians(a.yaw);

		for (Limb limb : limbs) {
			double x = at.x + (-Math.sin(rad) * limb.front - Math.cos(rad) * limb.side) * a.scale;
			double z = at.z + (Math.cos(rad) * limb.front - Math.sin(rad) * limb.side) * a.scale;
			double top = Room.top(s, a.place, new AABB(x - 0.04, at.y - 1.5, z - 0.04, x + 0.04, at.y + 0.6, z + 0.04), ship ? at.y + 0.05 : Double.MAX_VALUE);

			if (Double.isNaN(top) || top < at.y - 0.15) {
				return limb.name + " IN THE AIR";
			}

			if (top > at.y + 0.2) {
				return String.format(Locale.ROOT, "%s %.2f IN SOMETHING", limb.name, top - at.y);
			}
		}

		return null;
	}

	/** What is wrong with the place somebody at rest is in, or null. */
	public static @Nullable String stands(VoyageSession s, Actor a) {
		ServerLevel level = s.level(a.place);
		Vec3 at = s.world(a.pos());

		// (Not {@code isLoaded}: that is true already while the land there is still being made.)
		if (level.getChunkSource().getChunkNow(Mth.floor(at.x) >> 4, Mth.floor(at.z) >> 4) == null) {
			return null;
		}

		if (a.pose == Actor.Pose.STAND || a.pose == Actor.Pose.CROUCH || a.pose == Actor.Pose.KNEEL || a.pose == Actor.Pose.GROUND || a.pose == Actor.Pose.LEAN) {
			// (Aboard, the table and the couch's back are an unseen row higher than they are drawn, so that nobody climbs them.)
			boolean ship = !a.place.equals(Where.PLANET);
			double wide = 0.2;
			double top = Room.top(s, a.place, new AABB(at.x - wide, at.y - 1.5, at.z - wide, at.x + wide, at.y + 0.6, at.z + wide), ship ? at.y + 0.05 : Double.MAX_VALUE);

			// (Whoever is led by the hand goes up a step, and is between two for a tick.)
			boolean strides = a.moved + a.driven > 0.02F;

			// (What moves carries them: a lift, a crate.)
			if (Double.isNaN(top) || top < at.y - 0.13) {
				for (Actor other : s.actors()) {
					if (other.solid && other.place.equals(a.place) && other.box().inflate(0.1).intersects(a.box())) {
						return null;
					}
				}

				return Double.isNaN(top) ? "OVER NOTHING" : strides && top > at.y - 0.55 ? null : String.format(Locale.ROOT, "HANGS %.2f IN THE AIR", at.y - top);
			}

			// (Beside a step: a heel may be over it, and whoever fights there has half a foot on it.)
			double heel = a.brain == null ? 0.08 : 0.005;
			double under = top > at.y + 0.13 && top < at.y + 0.55 ? Room.top(s, a.place, new AABB(at.x - heel, at.y - 1.5, at.z - heel, at.x + heel, at.y + 0.6, at.z + heel), ship ? at.y + 0.05 : Double.MAX_VALUE) : top;

			if (under > at.y + 0.13 && !(strides && under < at.y + 0.55)) {
				return String.format(Locale.ROOT, "SUNK %.2f INTO THE GROUND", top - at.y);
			}

			if (!(ship && a.look.startsWith("prop:")) && Room.walled(s, at, a)) {
				return "IN A WALL";
			}

			String limb = strides || a.brain != null ? null : limbs(s, a, at, ship);

			if (limb != null) {
				return limb;
			}
		} else if (a.pose == Actor.Pose.SIT) {
			// (Aboard, unseen lids over the seats keep the player off them: they are no part of the seat.)
			double top = Room.top(s, a.place, new AABB(at.x - 0.2, at.y - 0.6, at.z - 0.2, at.x + 0.2, at.y + 1.1, at.z + 0.2), a.place.equals(Where.PLANET) ? Double.MAX_VALUE : at.y + SEAT + 0.05);

			if (Double.isNaN(top) || top < at.y + SEAT - 0.2) {
				// (On a crate, on a stool that somebody put there: a thing, not a block.)
				for (Actor other : s.actors()) {
					if (other.look.startsWith("prop:") && !other.hidden && other.place.equals(a.place) && Math.hypot(other.x - a.x, other.z - a.z) < 0.35 && Math.abs(other.y - a.y) < 0.2) {
						return null;
					}
				}

				return Double.isNaN(top) ? "SITS ON NOTHING" : String.format(Locale.ROOT, "SITS ON NOTHING (%.2f over it)", at.y + SEAT - top);
			}

			if (top > at.y + SEAT + 0.2) {
				// (The back of a bench that stands askew reaches a little under the sides of who sits on it.)
				double middle = Room.top(s, a.place, new AABB(at.x - 0.05, at.y - 0.6, at.z - 0.05, at.x + 0.05, at.y + 1.1, at.z + 0.05), Double.MAX_VALUE);

				if (Double.isNaN(middle) || middle > at.y + SEAT + 0.2) {
					return String.format(Locale.ROOT, "SITS %.2f IN THE SEAT", top - at.y - SEAT);
				}
			}
		} else if (a.pose == Actor.Pose.LIE) {
			double top = Room.top(s, a.place, new AABB(at.x - 0.15, at.y - 1.0, at.z - 0.15, at.x + 0.15, at.y + 0.5, at.z + 0.15), Double.MAX_VALUE);

			// (Aboard, a bunk is a whole block, so that nobody climbs into it: higher than its mattress.)
			if (!a.place.equals(Where.PLANET) && top > at.y) {
				return null;
			}

			if (Double.isNaN(top) || Math.abs(top - at.y) > 0.17) {
				return Double.isNaN(top) ? "LIES ON NOTHING" : String.format(Locale.ROOT, "LIES %.2f %s", Math.abs(top - at.y), top < at.y ? "OVER IT" : "IN IT");
			}
		}

		return null;
	}
}
