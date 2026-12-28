package com.phiro.sabercraft.gametest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.OsmaraWorld;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.FlightRun;
import com.phiro.sabercraft.voyage.Voyage;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Looks on while a script plays, whatever it plays: whether two people share one place, whether somebody at rest hangs in the
 * air, sits on nothing or stands in a wall. What lasts for three seconds is told in the log ({@code AUDIT ...}), and at once
 * what flies badly ({@link FlightRun}).
 */
final class VoyageAudit {
	private static final double NEAR = 48.0;
	private static final int EVERY = 20;
	/** (So many looks in a row.) */
	private static final int LASTS = 3;
	private static final double SEAT = 0.5;
	private static final Map<String, Integer> SEEN = new HashMap<>();
	private static final Map<String, String> TOLD = new TreeMap<>();
	/** What stands about and is no person: where it rests is told once ({@code STOP ...}), for {@code PlanetPreview --planes}. */
	private static final Set<String> CRAFTS = Set.of("lift", "falcon", "freighter", "shuttle", "xwing", "tie", "petrel", "skiff", "fogboat", "speeder", "crate");
	private static final Set<String> STOPS = new java.util.TreeSet<>();
	/** For how many ticks two people went or stood in each other, by who they were. */
	private static final Map<String, Integer> THROUGH = new TreeMap<>();
	private static boolean on;

	private VoyageAudit() {
	}

	static void init() {
		ServerTickEvents.END_SERVER_TICK.register(VoyageAudit::tick);
	}

	static void begin() {
		SEEN.clear();
		TOLD.clear();
		THROUGH.clear();
		FlightRun.begin();
		on = true;
	}

	/** What was found, one line each. */
	static List<String> found() {
		return new ArrayList<>(TOLD.values());
	}

	/** Who went through whom, and for how long (told, not judged: in a narrow door it happens). */
	static String through() {
		StringBuilder text = new StringBuilder();
		THROUGH.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).limit(6).forEach(e -> text.append(", ").append(e.getKey()).append(' ').append(e.getValue()));
		return THROUGH.values().stream().mapToInt(i -> i).sum() + " ticks in which somebody walked through somebody" + text;
	}

	private static void through(VoyageSession s) {
		List<Actor> people = new ArrayList<>();

		for (Actor actor : s.actors()) {
			if (!actor.hidden && !actor.down() && !actor.solid && !actor.key.startsWith("sky.") && s.on(actor.place) && person(actor) && actor.distance(s.pos()) < NEAR) {
				people.add(actor);
			}
		}

		for (int i = 0; i < people.size(); i++) {
			for (int j = i + 1; j < people.size(); j++) {
				Actor a = people.get(i);
				Actor b = people.get(j);

				if (a.moved + b.moved > 0.02F && Math.abs(a.y - b.y) < 1.2 && Math.hypot(a.x - b.x, a.z - b.z) < 0.45) {
					int ticks = THROUGH.merge(a.key + " (" + a.look + ") / " + b.key + " (" + b.look + ")", 1, Integer::sum);

					if (ticks == 1 || ticks % 40 == 12) {
						SaberCraft.LOGGER.info("PLAY through: {}, goes {} {} | {}, goes {} {}", tell(a), a.walking(), a.moved, tell(b), b.walking(), b.moved);
					}
				}
			}
		}
	}

	private static void tick(MinecraftServer server) {
		if (!on || server.getPlayerList().getPlayers().isEmpty()) {
			return;
		}

		VoyageSession s = Voyage.session(server.getPlayerList().getPlayers().getFirst());

		if (s != null) {
			for (String fault : FlightRun.tick(s)) {
				TOLD.put("flight " + fault, fault);
				SaberCraft.LOGGER.warn("AUDIT {}", fault);
			}

			if (!s.filming()) {
				through(s);
			}
		}

		if (server.getTickCount() % EVERY != 0) {
			return;
		}

		if (s == null || s.filming()) {
			SEEN.clear();
			return;
		}

		Map<String, String> now = new HashMap<>();
		List<Actor> people = new ArrayList<>();

		for (Actor actor : s.actors()) {
			if (!actor.hidden && !actor.walking() && actor.moved < 0.001F && Where.PLANET.equals(actor.place) && CRAFTS.contains(actor.look.split(":")[0]) && actor.pitch == 0.0F && actor.roll == 0.0F) {
				String stop = String.format(Locale.ROOT, "%s %s %.3f %.3f %.3f %.1f %d", actor.key, actor.look, actor.x, actor.y, actor.z, actor.yaw, actor.state);

				if (now.put("stop " + stop, "") == null && SEEN.getOrDefault("stop " + stop, 0) == LASTS && STOPS.add(stop)) {
					SaberCraft.LOGGER.info("STOP {}", stop);
				}
			}

			if (!actor.hidden && !actor.down() && !actor.solid && !actor.key.startsWith("sky.") && !actor.look.startsWith("lift") && !actor.walking() && actor.moved < 0.01F && actor.driven < 0.01F && s.on(actor.place) && person(actor) && actor.distance(s.pos()) < NEAR) {
				people.add(actor);
			}
		}

		for (int i = 0; i < people.size(); i++) {
			Actor a = people.get(i);

			for (int j = i + 1; j < people.size(); j++) {
				Actor b = people.get(j);

				if (Math.abs(a.y - b.y) < 1.2 && Math.hypot(a.x - b.x, a.z - b.z) < least(a, b) && !carries(a, b) && !carries(b, a)) {
					now.put("two " + a.key + " " + b.key, "TWO IN ONE PLACE: " + tell(a) + " | " + tell(b));
				}
			}

			String wrong = people.stream().anyMatch(b -> carries(b, a)) ? null : stands(s, a);

			if (wrong != null) {
				now.put(wrong.substring(0, 4) + a.key + " " + Mth.floor(a.x) + " " + Mth.floor(a.z), wrong + ": " + tell(a));
			}
		}

		SEEN.keySet().retainAll(now.keySet());

		for (Map.Entry<String, String> entry : now.entrySet()) {
			if (SEEN.merge(entry.getKey(), 1, Integer::sum) == LASTS && !entry.getKey().startsWith("stop ") && TOLD.put(entry.getKey(), entry.getValue()) == null) {
				SaberCraft.LOGGER.warn("AUDIT {} (stages {}, hour {})", entry.getValue(), s.stages().stream().map(Object::toString).toList(), String.format(Locale.ROOT, "%.1f", s.hour()));
			}
		}
	}

	/** Whether somebody small sits on the other one's back. */
	private static boolean carries(Actor under, Actor rider) {
		return rider.pose == Actor.Pose.SIT && under.pose == Actor.Pose.STAND && rider.y - under.y > 0.3 && Math.hypot(rider.x - under.x, rider.z - under.z) < 0.4;
	}

	/** So near two may be to each other at the least: things lie side by side on a table, and somebody sits on a stool. */
	private static double least(Actor a, Actor b) {
		boolean thing = a.look.startsWith("prop:") || b.look.startsWith("prop:");
		boolean stand = a.pose == Actor.Pose.STAND && b.pose == Actor.Pose.STAND;
		// (A child that is held by the hand walks close by.)
		boolean child = a.look.startsWith("child") || b.look.startsWith("child");
		return !thing ? stand && !child ? 0.7 : 0.5 : a.look.startsWith("prop:") && b.look.startsWith("prop:") || !stand ? 0.0 : 0.5;
	}

	/** (Beasts, ships, gulls in the air, the stone that is held up, small animals and droids that hover have their own rules.) */
	private static boolean person(Actor a) {
		return !CRAFTS.contains(a.look.split(":")[0]) && !a.look.startsWith("echo:") && !a.look.endsWith(":helmet") && !a.look.startsWith("gulls") && !a.look.equals("stone:lintel") && a.height > 1.2F && a.height < 2.6F && a.radius < 0.6F && a.pose != Actor.Pose.SWIM && a.pose != Actor.Pose.RIDE;
	}

	private static String tell(Actor a) {
		return String.format(Locale.ROOT, "%s (%s) at %s %.2f %.2f %.2f yaw %.0f, %s%s%s", a.key, a.look, a.place, a.x, a.y, a.z, a.yaw, a.pose, a.act.isEmpty() ? "" : " " + a.act, a.quest.isEmpty() ? "" : ", of " + a.quest);
	}

	private static @org.jspecify.annotations.Nullable String stands(VoyageSession s, Actor a) {
		ServerLevel level = s.level(a.place);
		Vec3 at = s.world(a.pos());

		if (!level.isLoaded(BlockPos.containing(at))) {
			return null;
		}

		if (a.pose == Actor.Pose.STAND || a.pose == Actor.Pose.CROUCH || a.pose == Actor.Pose.KNEEL) {
			// (Aboard, the table and the couch's back are an unseen row higher than they are drawn, so that nobody climbs them.)
			boolean ship = !a.place.equals(Where.PLANET);
			double top = top(level, new AABB(at.x - 0.22, at.y - 1.5, at.z - 0.22, at.x + 0.22, at.y + 0.6, at.z + 0.22), ship ? at.y + 0.05 : Double.MAX_VALUE);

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

			if (!(ship && a.look.startsWith("prop:")) && !Double.isNaN(top(level, new AABB(at.x - 0.12, at.y + 0.75, at.z - 0.12, at.x + 0.12, at.y + (a.pose == Actor.Pose.STAND ? 1.65 : 1.0), at.z + 0.12)))) {
				return "IN A WALL";
			}
		} else if (a.pose == Actor.Pose.SIT) {
			// (Aboard, unseen lids over the seats keep the player off them: they are no part of the seat.)
			double top = top(level, new AABB(at.x - 0.2, at.y - 0.6, at.z - 0.2, at.x + 0.2, at.y + 1.1, at.z + 0.2), a.place.equals(Where.PLANET) ? Double.MAX_VALUE : at.y + SEAT + 0.05);

			if (Double.isNaN(top) || top < at.y + SEAT - 0.2) {
				// (On a crate, on a stool that somebody put there: a thing, not a block.)
				for (Actor other : s.actors()) {
					if (other.look.startsWith("prop:") && !other.hidden && other.place.equals(a.place) && Math.hypot(other.x - a.x, other.z - a.z) < 0.35 && Math.abs(other.y - a.y) < 0.2) {
						return null;
					}
				}

				return "SITS ON NOTHING";
			}

			if (top > at.y + SEAT + 0.2) {
				// (The back of a bench that stands askew reaches a little under the sides of who sits on it.)
				double middle = top(level, new AABB(at.x - 0.05, at.y - 0.6, at.z - 0.05, at.x + 0.05, at.y + 1.1, at.z + 0.05));

				if (Double.isNaN(middle) || middle > at.y + SEAT + 0.2) {
					return String.format(Locale.ROOT, "SITS %.2f IN THE SEAT", top - at.y - SEAT);
				}
			}
		}

		return null;
	}

	/** The highest solid thing in a box of the world (cut off at its lid), or NaN. */
	private static double top(ServerLevel level, AABB box) {
		return top(level, box, Double.MAX_VALUE);
	}

	/** The same without what only begins above that height. */
	private static double top(ServerLevel level, AABB box, double below) {
		double top = Double.NaN;

		for (VoxelShape shape : level.getBlockCollisions(null, box)) {
			for (AABB part : shape.toAabbs()) {
				if (part.intersects(box) && part.minY < below) {
					double y = Math.min(part.maxY, box.maxY);
					top = Double.isNaN(top) ? y : Math.max(top, y);
				}
			}
		}

		return top;
	}

	/** Every kind of block of the planet, used and struck by a player as a real one would: nothing may turn into something else. */
	static String blocks(VoyageSession s) {
		ServerPlayer player = s.player();
		ServerLevel level = player.level();
		BlockPos at = player.blockPosition().above(4);
		Set<BlockState> kinds = OsmaraMap.get().kinds();
		BlockState before = level.getBlockState(at);
		List<String> changed = new ArrayList<>();
		int opened = 0;
		ItemStack held = player.getMainHandItem();

		for (BlockState kind : kinds) {
			if (kind.isAir()) {
				continue;
			}

			for (int way = 0; way < 4; way++) {
				level.setBlock(at, kind, Block.UPDATE_NONE | Block.UPDATE_KNOWN_SHAPE);
				player.setItemInHand(InteractionHand.MAIN_HAND, way == 1 ? new ItemStack(Items.STICK) : ItemStack.EMPTY);
				BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(at), way == 2 ? Direction.UP : Direction.NORTH, at, false);

				if (way == 3) {
					level.getBlockState(at).attack(level, at, player);
				} else {
					player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
				}

				if (level.getBlockState(at) != kind) {
					if (OsmaraWorld.opens(kind, at)) {
						opened++;
					} else {
						changed.add(kind + " -> " + level.getBlockState(at));
						break;
					}
				}
			}
		}

		player.setItemInHand(InteractionHand.MAIN_HAND, held);
		level.setBlock(at, before, Block.UPDATE_NONE | Block.UPDATE_KNOWN_SHAPE);
		player.closeContainer();

		if (!changed.isEmpty()) {
			throw new AssertionError(changed.size() + " of " + kinds.size() + " kinds of block changed: " + changed.subList(0, Math.min(12, changed.size())));
		}

		return kinds.size() + " kinds of block used and struck, doors opened " + opened + " times, nothing else changed";
	}

	/** Goes to everybody near who can be spoken to (the hint says so), and speaks to them: somebody has to answer. */
	static List<String> speakers(VoyageSession s, double radius) {
		List<String> keys = new ArrayList<>();

		for (Actor actor : s.actors()) {
			if (!actor.hidden && s.on(actor.place) && Where.PLANET.equals(actor.place) == Where.PLANET.equals(s.place()) && actor.distance(s.pos()) < radius) {
				keys.add(actor.key);
			}
		}

		return keys;
	}
}
