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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.OsmaraWorld;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.FlightRun;
import com.phiro.sabercraft.voyage.Stands;
import com.phiro.sabercraft.voyage.Voyage;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Looks on while a script plays, whatever it plays: whether two people share one place, whether somebody at rest hangs in the
 * air, sits on nothing or stands in a wall (see {@link Stands}). What lasts for three seconds is told in the log ({@code AUDIT ...}), and at once
 * what flies badly ({@link FlightRun}).
 */
final class VoyageAudit {
	private static final double NEAR = 48.0;
	private static final int EVERY = 20;
	/** (So many looks in a row.) */
	private static final int LASTS = 3;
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
		com.phiro.sabercraft.voyage.TalkWatch.listen(line -> SaberCraft.LOGGER.info("NOBODY says {}", line));
		com.phiro.sabercraft.voyage.TalkWatch.blind(line -> SaberCraft.LOGGER.info("BLIND {}", line));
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

	/** Where people go on foot ({@code TREAD who place x y z overlays}), for {@code PlanetPreview --treads}: whether they go through or over what stands there. */
	private static void treads(VoyageSession s) {
		for (Actor a : s.actors()) {
			if (!a.hidden && a.moved > 0.004F && Where.PLANET.equals(a.place) && !a.key.startsWith("sky.") && !a.solid && person(a) && a.distance(s.pos()) < 32.0) {
				String name = a.key.startsWith("folk.") || a.quest.isEmpty() ? a.key : a.quest + ":" + a.key;

				if (TREADS.add(name + " " + Math.round(a.x * 5) + " " + Math.round(a.y * 5) + " " + Math.round(a.z * 5))) {
					SaberCraft.LOGGER.info("TREAD {} {} {}", name, String.format(Locale.ROOT, "%.2f %.2f %.2f", a.x, a.y, a.z), String.join(",", s.overlays()));
				}
			}
		}
	}

	private static final Set<String> TREADS = new java.util.HashSet<>();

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
						SaberCraft.LOGGER.info("PLAY through: {}, goes {} {} by {} to {} | {}, goes {} {} by {} to {}", tell(a), a.walking(), a.moved, a.ahead(1.5), a.goal(), tell(b), b.walking(), b.moved, b.ahead(1.5), b.goal());
					}
				}
			}
		}
	}

	/** Where whoever goes somewhere was two seconds ago. */
	private static final Map<String, Vec3> WENT = new HashMap<>();
	/** Everybody's last two seconds (every fourth tick), told of whoever did not get on, and of who stood beside them. */
	private static final Map<String, java.util.ArrayDeque<String>> STEPS = new HashMap<>();
	/** Where whoever is on their way was held up, and (as the height) since when. */
	private static final Map<String, Vec3> HELD = new HashMap<>();
	/** Who was letting somebody cross or going round them when it was last looked. */
	private static final java.util.Set<String> LET = new java.util.HashSet<>();

	/** The last second of everybody's steps: how far the legs went, and from where. */
	private static final Map<String, double[]> LEGS = new HashMap<>();
	private static final Map<String, double[]> TURNS = new HashMap<>();

	/** Whoever moves their legs comes further by as much: nobody walks on the spot (told once each: {@code MARCH ...}). */
	private static long heard = -1L;

	private static void marches(VoyageSession s) {
		if (s.time() == heard) {
			// (Nothing goes on while a card is read.)
			return;
		}

		heard = s.time();

		for (Actor a : s.actors()) {
			if (a.hidden || a.down() || a.key.startsWith("sky.") || !s.on(a.place) || !person(a) || a.distance(s.pos()) > NEAR * 2.0) {
				LEGS.remove(a.key);
				continue;
			}

			double[] legs = LEGS.computeIfAbsent(a.key, k -> new double[] {0.0, a.x, a.y, a.z, s.time(), 0.0});
			legs[0] += a.moved;
			// (Tick by tick: whoever steps to and fro in a fight comes back to where they were, but not on the spot.)
			legs[5] += Math.sqrt(Mth.square(a.x - legs[1]) + Mth.square(a.y - legs[2]) + Mth.square(a.z - legs[3]));
			legs[1] = a.x;
			legs[2] = a.y;
			legs[3] = a.z;

			if (s.time() - legs[4] >= 16) {
				double way = legs[5];

				if (legs[0] > 0.5 && way < legs[0] * 0.3) {
					String what = a.key + " (" + a.look + ") walks on the spot";
					TOLD.put("march " + a.key, what);
					SaberCraft.LOGGER.warn("AUDIT MARCH {} at {} {} {}: legs {}, way {}, act {}, wants to go to {}, film {}, brain {}, beside {}", what, String.format(Locale.ROOT, "%.2f", a.x), String.format(Locale.ROOT, "%.2f", a.y), String.format(Locale.ROOT, "%.2f", a.z),
							String.format(Locale.ROOT, "%.2f", legs[0]), String.format(Locale.ROOT, "%.2f", way), a.act, a.goal(), s.filming(), a.brain != null,
							s.actors().stream().filter(x -> x != a && x.place.equals(a.place) && x.distance(a.pos()) < 1.6)
									.map(x -> String.format(Locale.ROOT, "%s %.2f off at %.2f %.2f %.2f%s", x.key, x.distance(a.pos()), x.x, x.y, x.z, x.down() ? " down" : "")).toList());
				}

				LEGS.put(a.key, new double[] {0.0, a.x, a.y, a.z, s.time(), 0.0});
			}
		}
	}

	/** Somebody's every half second is written down (play command: trace name). */
	static String traced = "";

	private static void trace(VoyageSession s) {
		Actor a = traced.isEmpty() || s.time() % 10 != 0 ? null : s.actor(traced);

		if (a != null) {
			SaberCraft.LOGGER.info("TRACE {} {} {} yaw {} moved {} act '{}' pose {} quest '{}' goal {} film {} hidden {} stages {}", a.key, a.place, String.format(Locale.ROOT, "%.2f %.2f %.2f", a.x, a.y, a.z), Math.round(a.yaw), String.format(Locale.ROOT, "%.3f", a.moved), a.act, a.pose, a.quest,
					a.goal(), s.filming(), a.hidden, s.stages().stream().map(Object::toString).toList());
		}
	}

	/** Which way they looked, tick by tick (for the log). */
	private static final Map<String, StringBuilder> YAWS = new HashMap<>();

	/** Nobody who stands turns to and fro all the time: their feet step after the body, and that looks like walking on the spot. */
	private static void turns(VoyageSession s) {
		for (Actor a : s.actors()) {
			if (a.hidden || a.down() || a.walking() || a.moved > 0.001F || a.brain != null || !s.on(a.place) || !person(a) || a.distance(s.pos()) > NEAR * 2.0) {
				TURNS.remove(a.key);
				YAWS.remove(a.key);
				continue;
			}

			// (The body's yaw now; how far it has turned in all; within how many ticks; which way last; how often it has turned round; where it is;
			// how far it has turned without turning round, now and at the most.)
			double[] t = TURNS.computeIfAbsent(a.key, k -> new double[] {a.yaw, 0.0, 0.0, 0.0, 0.0, a.x, a.z, 0.0, 0.0});

			if (a.look.startsWith("prop:") && Math.hypot(a.x - t[5], a.z - t[6]) > 0.005) {
				// (Carried by others, as a bed is: it turns as they go round a corner.)
				TURNS.remove(a.key);
				YAWS.remove(a.key);
				continue;
			}

			double d = Mth.wrapDegrees(a.yaw - t[0]);

			if (Math.abs(d) > 45.0) {
				// (Put there anew, as when the next stage begins behind the black.)
				TURNS.remove(a.key);
				YAWS.remove(a.key);
				continue;
			}

			t[0] = a.yaw;
			t[1] += Math.abs(d);
			YAWS.computeIfAbsent(a.key, k -> new StringBuilder()).append(' ').append(Math.round(a.yaw));

			if (Math.abs(d) > 0.4) {
				if (d * t[3] < 0.0) {
					t[4]++;
					t[7] = 0.0;
				}

				t[3] = d;
			}

			t[7] += Math.abs(d);
			t[8] = Math.max(t[8], t[7]);

			// (Counted here: the time of a stage stands still while a film runs.)
			if (++t[2] >= 60.0) {
				// (Without the longest turn: whoever turns to somebody and then follows them with their eyes as they run past is no fault.)
				if (t[1] > 100.0 && t[1] - t[8] > 60.0 && t[4] >= 3 || t[1] > 45.0 && t[4] >= 5) {
					String what = a.key + " (" + a.look + ") turns to and fro";
					TOLD.put("turns " + a.key, what);
					SaberCraft.LOGGER.warn("AUDIT MARCH {} at {} {} {}: {} degrees in {} ticks, {} times round, act {}, film {} (stages {}):{}", what, String.format(Locale.ROOT, "%.2f", a.x), String.format(Locale.ROOT, "%.2f", a.y), String.format(Locale.ROOT, "%.2f", a.z),
							Math.round(t[1]), Math.round(t[2]), Math.round(t[4]), a.act, s.filming(), s.stages().stream().map(Object::toString).toList(), YAWS.get(a.key));
				}

				TURNS.remove(a.key);
				YAWS.remove(a.key);
			}
		}
	}

	private static void steps(VoyageSession s) {
		for (Actor a : s.actors()) {
			if (!a.hidden && s.on(a.place) && person(a) && a.distance(s.pos()) < NEAR) {
				java.util.ArrayDeque<String> last = STEPS.computeIfAbsent(a.key, k -> new java.util.ArrayDeque<>());
				last.add(String.format(Locale.ROOT, "%.2f,%.2f%s%s", a.x, a.z, a.walking() ? "w" : "", a.passes().equals("0/0/0/0") ? "" : ":" + a.passes()));

				if (last.size() > 11) {
					last.removeFirst();
				}

				// (Held up for more than a second: told in the log, but no fault yet, see {@link #stuck}.)
				if (a.walking() && !a.down() && !a.key.startsWith("sky.") && !a.look.startsWith("prop:") && last.size() > 7) {
					Vec3 then = HELD.get(a.key);

					if (then == null || Math.hypot(then.x - a.x, then.z - a.z) > 0.35) {
						HELD.put(a.key, new Vec3(a.x, s.time(), a.z));
					} else if (s.time() - then.y >= 24 && s.time() - then.y < 28) {
						SaberCraft.LOGGER.info("HOLD {} at {} {} to {}: {}", a.key, String.format(Locale.ROOT, "%.2f", a.x), String.format(Locale.ROOT, "%.2f", a.z), a.goal(), last);

						for (Actor o : s.actors()) {
							if (o != a && !o.hidden && o.place.equals(a.place) && o.distance(a.pos()) < 1.5) {
								SaberCraft.LOGGER.info("HOLD   by {} ({}, act {}): {} to {}", o.key, o.look, o.act, STEPS.get(o.key), o.goal());
							}
						}
					}
				} else {
					HELD.remove(a.key);
				}
			}
		}
	}

	/** Whoever is on their way comes further: within two seconds at least a step, and within four who stops to let somebody cross. */
	private static void stuck(VoyageSession s) {
		Map<String, Vec3> now = new HashMap<>();

		for (Actor a : s.actors()) {
			if (!a.hidden && !a.down() && a.walking() && !a.key.startsWith("sky.") && !a.look.startsWith("prop:") && s.on(a.place) && person(a) && a.distance(s.pos()) < NEAR) {
				Vec3 before = WENT.get(a.key);
				now.put(a.key, a.pos());

				if (before == null || before.distanceTo(a.pos()) >= 0.4) {
					LET.remove(a.key);
				} else if (!a.lets() && a.moved < 0.02F || !LET.add(a.key)) {
					// (Who lets somebody cross or is just going round them has until the next look.)
					String what = a.key + " (" + a.look + ") comes no further";

					if (TOLD.put("stuck " + a.key, what) == null || s.time() % 80 == 0) {
						SaberCraft.LOGGER.warn("AUDIT {} at {} {} {}, act {}, wants to go to {}, lets somebody cross {}, beside {} (stages {})", what, String.format(Locale.ROOT, "%.2f", a.x), String.format(Locale.ROOT, "%.2f", a.y), String.format(Locale.ROOT, "%.2f", a.z), a.act, a.goal(), a.lets(),
								s.actors().stream().filter(o -> o != a && !o.hidden && o.place.equals(a.place) && o.distance(a.pos()) < 2.5).map(o -> o.key + String.format(Locale.ROOT, " %.1f", o.distance(a.pos())) + (o.walking() ? " walks" : "")).toList(),
								s.stages().stream().map(Object::toString).toList());

						for (Actor o : s.actors()) {
							if (o == a || !o.hidden && o.place.equals(a.place) && o.distance(a.pos()) < 1.8) {
								SaberCraft.LOGGER.info("AUDIT steps of {}: {} to {}", o.key, STEPS.get(o.key), o.goal());
							}
						}
					}
				}
			}
		}

		WENT.clear();
		WENT.putAll(now);
	}

	/** Up in space, in films as well: no ship flies through one of the large ones. */
	private static void hulls(VoyageSession s) {
		for (Actor hulk : s.actors()) {
			if (hulk.hidden || !hulk.look.startsWith("hulk:")) {
				continue;
			}

			for (Actor a : s.actors()) {
				String kind = a.look.split(":")[0];

				if (a == hulk || a.hidden || !Set.of("falcon", "freighter", "shuttle", "xwing", "tie", "petrel", "needle").contains(kind)) {
					continue;
				}

				double wide = switch (kind) {
					case "freighter" -> 12.0;
					case "falcon" -> 14.0;
					default -> 7.0;
				};

				if (com.phiro.sabercraft.client.voyage.flight.LaneCheck.inside(new Vec3(a.x, a.y, a.z), wide * a.scale, new Vec3(hulk.x, hulk.y, hulk.z), hulk.yaw, hulk.scale, hulk.look.charAt(5) - '0') && TOLD.put("hull " + a.key + hulk.key, a.key + " flies through " + hulk.key) == null) {
					SaberCraft.LOGGER.warn("AUDIT {} flies through {} at {} {} {}", a.key, hulk.key, Math.round(a.x), Math.round(a.y), Math.round(a.z));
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

			if (server.getTickCount() % 3 == 0) {
				treads(s);
			}

			hulls(s);
			marches(s);
			turns(s);
			trace(s);

			if (!s.filming()) {
				through(s);

				if (server.getTickCount() % 4 == 0) {
					steps(s);
				}

				if (server.getTickCount() % 40 == 0) {
					stuck(s);
				}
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

		for (Actor actor : s.actors()) {
			if (!actor.hidden && !actor.walking() && actor.moved < 0.001F && Where.PLANET.equals(actor.place) && CRAFTS.contains(actor.look.split(":")[0]) && actor.pitch == 0.0F && actor.roll == 0.0F) {
				String stop = String.format(Locale.ROOT, "%s %s %.3f %.3f %.3f %.1f %d", actor.key, actor.look, actor.x, actor.y, actor.z, actor.yaw, actor.state);

				if (now.put("stop " + stop, "") == null && SEEN.getOrDefault("stop " + stop, 0) == LASTS && STOPS.add(stop)) {
					SaberCraft.LOGGER.info("STOP {}", stop);
				}
			}
		}

		now.putAll(Stands.look(s, NEAR, false));
		String me = Stands.player(s);

		if (me != null) {
			now.put("player " + Mth.floor(s.pos().x) + " " + Mth.floor(s.pos().z), me);
		}

		SEEN.keySet().retainAll(now.keySet());

		for (Map.Entry<String, String> entry : now.entrySet()) {
			if (SEEN.merge(entry.getKey(), 1, Integer::sum) == LASTS && !entry.getKey().startsWith("stop ") && TOLD.put(entry.getKey(), entry.getValue()) == null) {
				SaberCraft.LOGGER.warn("AUDIT {} (stages {}, hour {})", entry.getValue(), s.stages().stream().map(Object::toString).toList(), String.format(Locale.ROOT, "%.1f", s.hour()));
			}
		}
	}

	/** (Beasts, ships, gulls in the air, the stone that is held up, small animals and droids that hover have their own rules.) */
	private static boolean person(Actor a) {
		return !CRAFTS.contains(a.look.split(":")[0]) && !a.look.startsWith("echo:") && !a.look.endsWith(":helmet") && !a.look.startsWith("gulls") && !a.look.equals("stone:lintel") && a.height > 1.2F && a.height < 2.6F && a.radius < 0.6F && a.pose != Actor.Pose.SWIM && a.pose != Actor.Pose.RIDE;
	}

	private static String tell(Actor a) {
		return String.format(Locale.ROOT, "%s (%s) at %s %.2f %.2f %.2f yaw %.0f, %s%s%s", a.key, a.look, a.place, a.x, a.y, a.z, a.yaw, a.pose, a.act.isEmpty() ? "" : " " + a.act, a.quest.isEmpty() ? "" : ", of " + a.quest);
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
