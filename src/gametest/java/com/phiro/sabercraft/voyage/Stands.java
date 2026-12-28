package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.voyage.figure.Bodies;
import com.phiro.sabercraft.voyage.vehicle.Craft;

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
			if (someone(actor) && s.on(actor.place) && (moving || rests(actor)) && actor.distance(s.pos()) < radius) {
				people.add(actor);
			}
		}

		for (int i = 0; i < people.size(); i++) {
			Actor a = people.get(i);

			for (int j = i + 1; j < people.size(); j++) {
				Actor b = people.get(j);

				if (!close(a, b) && !carries(a, b) && !carries(b, a)) {
					Bodies.Clash clash = Bodies.clash(a, b);

					if (clash.deep() > DEEP) {
						now.put("two " + a.key + " " + b.key, String.format(Locale.ROOT, "TWO IN ONE PLACE (%s %.2f, %.2f apart): ", clash.what(), clash.deep(), Math.hypot(a.x - b.x, a.z - b.z)) + tell(a) + " | " + tell(b));
					}
				}
			}

			if (rests(a) && !small(a)) {
				String wrong = people.stream().anyMatch(b -> carries(b, a)) ? null : stands(s, a);

				if (wrong != null) {
					now.put(wrong.substring(0, 4) + a.key + " " + Mth.floor(a.x) + " " + Mth.floor(a.z), wrong + ": " + tell(a));
				}
			}
		}

		return now;
	}

	/** Whether the player is in somebody (their own body where it is drawn, as in a film). */
	public static @Nullable String player(VoyageSession s) {
		if (Vehicles.riding(s) || !s.player().isAlive()) {
			return null;
		}

		boolean sits = s.has("tmp.sits");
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

	private static boolean rests(Actor a) {
		return !a.walking() && a.moved < 0.01F && a.driven < 0.01F;
	}

	private static boolean close(Actor a, Actor b) {
		return a.close.contains(b.key) || b.close.contains(a.key);
	}

	/** Whether somebody small sits on the other one's back. */
	private static boolean carries(Actor under, Actor rider) {
		return rider.pose == Actor.Pose.SIT && under.pose == Actor.Pose.STAND && rider.y - under.y > 0.3 && Math.hypot(rider.x - under.x, rider.z - under.z) < 0.4;
	}

	static boolean small(Actor a) {
		return a.height * a.scale < 0.9F;
	}

	/** (Beasts, ships, gulls in the air, the stone that is held up have their own rules.) */
	public static boolean someone(Actor a) {
		return Room.body(a) && a.pose != Actor.Pose.RIDE;
	}

	static String tell(Actor a) {
		return String.format(Locale.ROOT, "%s (%s) at %s %.2f %.2f %.2f yaw %.0f, %s%s%s", a.key, a.look, a.place, a.x, a.y, a.z, a.yaw, a.pose, a.act.isEmpty() ? "" : " " + a.act, a.quest.isEmpty() ? "" : ", of " + a.quest);
	}

	/** What is wrong with the place somebody at rest is in, or null. */
	public static @Nullable String stands(VoyageSession s, Actor a) {
		ServerLevel level = s.level(a.place);
		Vec3 at = s.world(a.pos());

		if (!level.isLoaded(BlockPos.containing(at))) {
			return null;
		}

		if (a.pose == Actor.Pose.STAND || a.pose == Actor.Pose.CROUCH || a.pose == Actor.Pose.KNEEL || a.pose == Actor.Pose.GROUND || a.pose == Actor.Pose.LEAN) {
			// (Aboard, the table and the couch's back are an unseen row higher than they are drawn, so that nobody climbs them.)
			boolean ship = !a.place.equals(Where.PLANET);
			// (In a boat, on a lift the sides are where one stands.)
			double wide = aboard(level, at) ? 0.08 : 0.2;
			double top = top(level, new AABB(at.x - wide, at.y - 1.5, at.z - wide, at.x + wide, at.y + 0.6, at.z + wide), ship ? at.y + 0.05 : Double.MAX_VALUE);

			// (What moves carries them: a lift, a crate.)
			if (Double.isNaN(top) || top < at.y - 0.13) {
				for (Actor other : s.actors()) {
					if (other.solid && other.place.equals(a.place) && other.box().inflate(0.1).intersects(a.box())) {
						return null;
					}
				}

				return Double.isNaN(top) ? "OVER NOTHING" : String.format(Locale.ROOT, "HANGS %.2f IN THE AIR", at.y - top);
			}

			if (top > at.y + 0.13) {
				return String.format(Locale.ROOT, "SUNK %.2f INTO THE GROUND", top - at.y);
			}

			boolean low = a.pose == Actor.Pose.GROUND || a.pose == Actor.Pose.KNEEL || a.pose == Actor.Pose.CROUCH;

			if (!(ship && a.look.startsWith("prop:")) && !Double.isNaN(top(level, new AABB(at.x - 0.12, at.y + (low ? 0.35 : 0.75), at.z - 0.12, at.x + 0.12, at.y + (low ? 1.0 : 1.65) * Math.min(1.0, a.height * a.scale / 1.8), at.z + 0.12)))) {
				return "IN A WALL";
			}
		} else if (a.pose == Actor.Pose.SIT && !aboard(level, at)) {
			// (Aboard, unseen lids over the seats keep the player off them: they are no part of the seat.)
			double top = top(level, new AABB(at.x - 0.2, at.y - 0.6, at.z - 0.2, at.x + 0.2, at.y + 1.1, at.z + 0.2), a.place.equals(Where.PLANET) ? Double.MAX_VALUE : at.y + SEAT + 0.05);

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
				double middle = top(level, new AABB(at.x - 0.05, at.y - 0.6, at.z - 0.05, at.x + 0.05, at.y + 1.1, at.z + 0.05), Double.MAX_VALUE);

				if (Double.isNaN(middle) || middle > at.y + SEAT + 0.2) {
					return String.format(Locale.ROOT, "SITS %.2f IN THE SEAT", top - at.y - SEAT);
				}
			}
		} else if (a.pose == Actor.Pose.LIE) {
			double top = top(level, new AABB(at.x - 0.15, at.y - 1.0, at.z - 0.15, at.x + 0.15, at.y + 0.5, at.z + 0.15), Double.MAX_VALUE);

			if (Double.isNaN(top) || Math.abs(top - at.y) > 0.17) {
				return Double.isNaN(top) ? "LIES ON NOTHING" : String.format(Locale.ROOT, "LIES %.2f %s", Math.abs(top - at.y), top < at.y ? "OVER IT" : "IN IT");
			}
		}

		return null;
	}

	/** Whether a boat, a lift or a ship carries somebody there. */
	private static boolean aboard(ServerLevel level, Vec3 at) {
		for (ServerPlayer player : level.players()) {
			if (!Craft.solids(player, new AABB(at.x - 0.3, at.y - 0.6, at.z - 0.3, at.x + 0.3, at.y + 0.3, at.z + 0.3), List.of()).isEmpty()) {
				return true;
			}
		}

		return false;
	}

	/** The highest solid thing in a box of the world (cut off at its lid) that begins below that height, or NaN. */
	private static double top(ServerLevel level, AABB box, double below) {
		double top = Double.NaN;
		List<VoxelShape> shapes = new ArrayList<>();
		level.getBlockCollisions(null, box).forEach(shapes::add);

		// (And the deck of a boat, a lift, a ship that stands there.)
		for (ServerPlayer player : level.players()) {
			shapes.addAll(Craft.solids(player, box, List.of()));
		}

		for (VoxelShape shape : shapes) {
			for (AABB part : shape.toAabbs()) {
				if (part.intersects(box) && part.minY < below) {
					double y = Math.min(part.maxY, box.maxY);
					top = Double.isNaN(top) ? y : Math.max(top, y);
				}
			}
		}

		return top;
	}

	private static double top(ServerLevel level, AABB box) {
		return top(level, box, Double.MAX_VALUE);
	}
}
