package com.phiro.sabercraft.gametest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageHud;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Voyage;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.fight.Boss;

/**
 * Looks on while a script plays: whether somebody who fights a duel is suddenly somewhere else. Every tick of the server each of
 * them may go no further than their fastest move takes them ({@link Boss#fastest}); more than that is only allowed while nobody
 * sees it: the picture is black, or a film cuts to another camera in that moment. And whoever a film leaves somewhere has to
 * stand there when the picture comes back, the player too. The same is looked at once more on the client, where they are drawn.
 * What was found is told in the log ({@code JUMP ...}); the play command {@code jumps} fails if there was anything.
 *
 * <p>Of everybody else it is only told ({@code SEEN ...}, for whoever looks after that place) when they are suddenly there, gone
 * or elsewhere before the player's eyes, or ({@code TURNED ...}) where the player only happens to look the other way.
 */
final class VoyageJumps {
	/** How far a fighter may be moved behind the black after a film (blocks): a step to one side. */
	private static final double STEP = 1.6;
	private static final double SCENE = 20.0;
	/** So long (ticks) the client may take to show what the server did. */
	private static final int LATE = 4;
	private static final double WALK = 1.3;
	/** On the client a tick may show what the server did in a few. */
	private static final double DRAWN = 4.5;
	/** So near (blocks) others are looked at. */
	private static final double NEAR = 24.0;

	private record Jump(int tick, String who, Vec3 from, Vec3 to, double most, String where) {
		private String told() {
			return String.format(Locale.ROOT, "%s %.1f %.1f %.1f to %.1f %.1f %.1f: %.1f blocks in a tick (fastest %.1f), %s", this.who, this.from.x, this.from.y, this.from.z, this.to.x, this.to.y, this.to.z,
					this.from.distanceTo(this.to), this.most, this.where);
		}
	}

	/** Who fights or has fought in this script. */
	private static final Set<String> FIGHTERS = new HashSet<>();
	private static final Map<String, Vec3> LAST = new HashMap<>();
	/** Where each of them stood in the last picture of a film, and before one began. */
	private static final Map<String, Vec3> SHOWN = new HashMap<>();
	private static final List<Jump> OPEN = new ArrayList<>();
	private static final List<String> FOUND = new ArrayList<>();
	private static String place = "";
	private static String stage = "";
	private static boolean filmed;
	private static volatile boolean fresh;
	private static volatile boolean skips;
	private static int moved;
	/** Everybody else: where they were a tick ago, and whether the player saw them there. */
	private static final Map<String, Vec3> OTHERS = new HashMap<>();
	private static final Map<String, Vec3> SIGHT = new HashMap<>();
	private static final List<Jump> SEEN = new ArrayList<>();
	private static @Nullable Vec3 shownMe;
	/** Where each of them was drawn a tick ago. */
	private static final Map<String, Vec3> DRAW = new java.util.concurrent.ConcurrentHashMap<>();
	private static final Set<String> WATCHED = java.util.concurrent.ConcurrentHashMap.newKeySet();
	private static final java.util.Queue<Jump> DRAWNS = new java.util.concurrent.ConcurrentLinkedQueue<>();
	/** What the client shows: how black the picture is, when it was black or cut last (ticks of the server), whether a film runs. */
	private static volatile float black;
	private static volatile int hidden = -1000;
	private static volatile boolean film;
	private static volatile int now;
	private static int shot = -1;

	private VoyageJumps() {
	}

	static void init() {
		ServerTickEvents.END_SERVER_TICK.register(VoyageJumps::server);
		ClientTickEvents.END_CLIENT_TICK.register(VoyageJumps::client);
	}

	static void begin() {
		FIGHTERS.clear();
		LAST.clear();
		SHOWN.clear();
		OPEN.clear();
		FOUND.clear();
		OTHERS.clear();
		SIGHT.clear();
		SEEN.clear();
		DRAW.clear();
		WATCHED.clear();
		DRAWNS.clear();
		shownMe = null;
		filmed = false;
		moved = 0;
	}

	/** The script itself puts everybody somewhere else (another stage, a new session). */
	static void fresh() {
		fresh = true;
	}

	/** The film that runs is skipped: what was seen of it last is not its last picture (black comes between). */
	static void skipped() {
		skips = true;
	}

	static List<String> found() {
		return List.copyOf(FOUND);
	}

	static String told() {
		return FOUND.size() + " jumps of " + (FIGHTERS.isEmpty() ? "nobody" : String.join(" ", FIGHTERS)) + ", " + moved + " ticks looked at";
	}

	private static Vec3 stood = Vec3.ZERO;
	private static Vec3 began = Vec3.ZERO;
	private static int drifts;

	/** The player goes nowhere without a key: told ({@code DRIFT ...}) when they are moved over the ground all the same. */
	private static void drift(Minecraft client) {
		var player = client.player;

		if (player == null) {
			return;
		}

		Vec3 at = player.position();
		double step = at.subtract(stood).horizontalDistance();
		boolean keys = client.options.keyUp.isDown() || client.options.keyDown.isDown() || client.options.keyLeft.isDown() || client.options.keyRight.isDown();

		if (step > 0.012 && step < 1.0 && !keys && !film && player.onGround() && !player.isPassenger()) {
			if (drifts++ == 0) {
				began = stood;
			}
		} else {
			if (drifts > 14 && stood.distanceTo(began) > 0.8) {
				Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
				StringBuilder near = new StringBuilder();

				for (ActorView a : ActorScene.actors()) {
					double off = Math.hypot(a.x + corner.x - stood.x, a.z + corner.z - stood.z);

					if (off < 1.2) {
						near.append(String.format(Locale.ROOT, " %s %.2f", a.key(), off));
					}
				}

				SaberCraft.LOGGER.info(String.format(Locale.ROOT, "DRIFT of the player by %.1f within %d ticks, to %.1f %.1f %.1f, beside%s", stood.distanceTo(began), drifts, stood.x - corner.x, stood.y - corner.y, stood.z - corner.z, near));
			}

			drifts = 0;
		}

		stood = at;
	}

	private static void client(Minecraft client) {
		drift(client);
		int at = FilmPlayer.shotForTest();
		black = Math.max(FilmPlayer.blackForTest(), VoyageHud.blackForTest());
		film = FilmPlayer.running();

		if (black > 0.94F || at != shot && at >= 0 && shot >= 0) {
			hidden = now;
		}

		shot = at;

		for (String key : WATCHED) {
			ActorView actor = ActorScene.actor(key);

			if (actor == null || !actor.shows()) {
				DRAW.remove(key);
				continue;
			}

			Vec3 to = new Vec3(actor.x, actor.y, actor.z);
			Vec3 from = DRAW.put(key, to);

			if (from != null && from.distanceTo(to) > DRAWN) {
				DRAWNS.add(new Jump(now, key, from, to, DRAWN, "as it is drawn"));
			}
		}
	}

	private static void server(MinecraftServer server) {
		now++;

		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			VoyageSession s = Voyage.session(player);

			if (s != null) {
				look(s);
				talk(s);
				parts(s);
			}
		}
	}

	private static java.util.Set<String> done = java.util.Set.of();

	/** What has got its tick keeps it: told ({@code UNDONE ...}) when a part of the goal is open again within the same stage. */
	private static void parts(VoyageSession s) {
		java.util.Set<String> parts = com.phiro.sabercraft.voyage.Stands.parts(s);

		for (String part : done) {
			String stage = part.substring(0, part.indexOf('/'));

			if (!parts.contains(part) && stage.substring(stage.indexOf('.') + 1).equals(s.progress().quests.get(stage.substring(0, stage.indexOf('.'))))) {
				SaberCraft.LOGGER.info("UNDONE {}", part);
			}
		}

		done = parts;
	}

	private static int talked;

	/** Whoever is spoken with has to be in sight: told ({@code HIDDEN ...}) when something stands before them, or they are far off. */
	private static void talk(VoyageSession s) {
		talked = s.talking() && !s.filming() ? talked + 1 : 0;

		if (talked != 24) {
			return;
		}

		StringBuilder out = new StringBuilder();

		for (Actor actor : s.actors()) {
			if (!s.talking(actor.key) || actor.hidden || !actor.place.equals(s.place())) {
				continue;
			}

			Vec3 eye = actor.eye();
			double off = eye.distanceTo(s.eye());

			if (off > 24.0) {
				continue;
			}

			if (off < 9.0 && com.phiro.sabercraft.voyage.fight.Senses.clear(s, s.eye(), eye)) {
				return;
			}

			out.append(String.format(Locale.ROOT, " %s at %.1f %.1f %.1f (%.1f off, %s)", actor.key, actor.pos().x, actor.pos().y, actor.pos().z, off, com.phiro.sabercraft.voyage.fight.Senses.clear(s, s.eye(), eye) ? "in sight" : "behind something"));
		}

		if (!out.isEmpty()) {
			SaberCraft.LOGGER.info("HIDDEN in {}:{}, the player at {} {} {}", stage, out, s.pos().x, s.pos().y, s.pos().z);
		}
	}

	private static void look(VoyageSession s) {
		String at = s.place();
		String on = new java.util.TreeMap<>(s.progress().quests).entrySet().stream().filter(quest -> !quest.getValue().equals("done")).map(quest -> quest.getKey() + "." + quest.getValue())
				.collect(java.util.stream.Collectors.joining(" "));

		// (Gone to another place: black by itself.)
		if (!at.equals(place) || fresh) {
			fresh = false;
			LAST.clear();
			SHOWN.clear();
			OTHERS.clear();
			SIGHT.clear();
			DRAW.clear();
			OPEN.clear();
			SEEN.clear();
			shownMe = null;
		}

		place = at;
		stage = on;

		for (Actor actor : s.actors()) {
			if (actor.brain instanceof Boss) {
				FIGHTERS.add(actor.key);
				WATCHED.add(actor.key);
			}
		}

		for (Jump drawn = DRAWNS.poll(); drawn != null; drawn = DRAWNS.poll()) {
			// (What the server did itself is told already.)
			Jump one = drawn;

			if (OPEN.stream().noneMatch(jump -> jump.who.equals(one.who))) {
				OPEN.add(one);
			}
		}

		others(s, on);

		LAST.keySet().removeIf(key -> s.actor(key) == null || s.actor(key).hidden || !s.on(s.actor(key).place));

		// (Of all of them it is kept where they were: whoever begins to fight now may have been put there for it.)
		for (Actor actor : s.actors()) {
			if (actor.hidden || !s.on(actor.place)) {
				continue;
			}

			String key = actor.key;
			Vec3 to = actor.pos();
			Vec3 from = LAST.put(key, to);

			if (!FIGHTERS.contains(key)) {
				continue;
			}

			moved++;
			double most = actor.brain instanceof Boss boss ? boss.fastest() : WALK;

			if (from != null && from.distanceTo(to) > most) {
				OPEN.add(new Jump(now, key, from, to, most, s.filming() ? "film " + FilmPlayer.name() : "no film, stage " + on));
			}
		}

		films(s);

		over(OPEN, true);
		over(SEEN, false);
	}

	private static void over(List<Jump> open, boolean counts) {
		for (Iterator<Jump> all = open.iterator(); all.hasNext();) {
			Jump jump = all.next();

			// (Drawn a little later than it was done: a cut just before counts as well.)
			if (hidden >= jump.tick - 2 && hidden <= jump.tick + LATE) {
				all.remove();
			} else if (now > jump.tick + LATE) {
				if (counts) {
					tell(jump.told());
				} else {
					// (TURNED: somebody who looks the other way in that moment would have seen it.)
					SaberCraft.LOGGER.info("{} {} {}", jump.most > 0.0 ? "TURNED" : "SEEN", jump.who, jump.where);
				}

				all.remove();
			}
		}
	}

	/** In which stage, how long it has gone on (ticks), and how far off the player is. */
	private static String when(VoyageSession s, String stage, Vec3 at) {
		int[] age = new int[1];
		s.asQuest(stage.contains(".") ? stage.substring(0, stage.indexOf('.')) : stage, () -> age[0] = s.age());
		return String.format(Locale.ROOT, "%s; age %d, %.0f off", stage, age[0], at.distanceTo(s.pos()));
	}

	/** Everybody who does not fight a duel: suddenly there, gone, or elsewhere while the player looks that way. */
	private static void others(VoyageSession s, String stage) {
		Map<String, Vec3> here = new HashMap<>();
		Map<String, Vec3> seen = new HashMap<>();

		for (Actor actor : s.actors()) {
			if (!actor.hidden && s.on(actor.place) && !FIGHTERS.contains(actor.key) && !actor.key.contains("echo")) {
				here.put(actor.key, actor.pos());

				if (!s.filming() && actor.distance(s.pos()) < NEAR && sees(s, actor.eye())) {
					seen.put(actor.key, actor.pos());
				}
			}
		}

		for (Map.Entry<String, Vec3> one : seen.entrySet()) {
			Vec3 before = OTHERS.get(one.getKey());

			if (before == null && !OTHERS.isEmpty()) {
				SEEN.add(new Jump(now, one.getKey(), one.getValue(), one.getValue(), faces(s, one.getValue()) ? 0.0 : 1.0, String.format(Locale.ROOT, "is suddenly there at %.1f %.1f %.1f (%s)", one.getValue().x, one.getValue().y, one.getValue().z, when(s, stage, one.getValue()))));
			} else if (before != null && before.distanceTo(one.getValue()) > 0.9) {
				SEEN.add(new Jump(now, one.getKey(), before, one.getValue(), SIGHT.containsKey(one.getKey()) && faces(s, before) || faces(s, one.getValue()) ? 0.0 : 1.0, String.format(Locale.ROOT, "is suddenly at %.1f %.1f %.1f instead of %.1f %.1f %.1f (%s)", one.getValue().x, one.getValue().y,
						one.getValue().z, before.x, before.y, before.z, when(s, stage, one.getValue()))));
			}
		}

		for (Map.Entry<String, Vec3> one : SIGHT.entrySet()) {
			if (!here.containsKey(one.getKey()) && !FIGHTERS.contains(one.getKey()) && one.getValue().distanceTo(s.pos()) < NEAR - 2.0) {
				SEEN.add(new Jump(now, one.getKey(), one.getValue(), one.getValue(), faces(s, one.getValue()) ? 0.0 : 1.0, String.format(Locale.ROOT, "is suddenly gone from %.1f %.1f %.1f (%s)", one.getValue().x, one.getValue().y, one.getValue().z, when(s, stage, one.getValue()))));
			}
		}

		OTHERS.clear();
		OTHERS.putAll(here);
		SIGHT.clear();
		SIGHT.putAll(seen);
	}

	private static boolean faces(VoyageSession s, Vec3 eye) {
		Vec3 to = eye.subtract(s.eye());
		return to.length() <= 0.5 || to.normalize().dot(s.player().getViewVector(1.0F)) >= 0.62;
	}

	/** Nothing is between them, whichever way the player looks. */
	private static boolean sees(VoyageSession s, Vec3 eye) {
		// (Under the fog nobody is seen from above it, and not far within it either.)
		if (s.on(com.phiro.sabercraft.voyage.Where.PLANET) && eye.y < s.fogHeight() - 0.2 && (s.eye().y > s.fogHeight() + 0.2 || eye.distanceTo(s.eye()) > 14.0)) {
			return false;
		}

		return s.level().clip(new net.minecraft.world.level.ClipContext(s.world(s.eye()), s.world(eye), net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, s.player()))
				.getType() == net.minecraft.world.phys.HitResult.Type.MISS;
	}

	/** Where a film leaves them, there they stand when it is over. */
	private static void films(VoyageSession s) {
		if (skips) {
			skips = film;
			filmed = false;
			SHOWN.clear();
			return;
		}

		if (film && black < 0.5F) {
			filmed = true;
			shownMe = s.pos();

			for (String key : FIGHTERS) {
				Actor actor = s.actor(key);

				if (actor != null && !actor.hidden && s.on(actor.place)) {
					SHOWN.put(key, actor.pos());
				} else {
					SHOWN.remove(key);
				}
			}
		} else if (!film && filmed && black < 0.9F) {
			filmed = false;

			for (Map.Entry<String, Vec3> shown : SHOWN.entrySet()) {
				Actor actor = s.actor(shown.getKey());

				if (actor != null && !actor.hidden && actor.pos().distanceTo(shown.getValue()) > STEP) {
					Vec3 to = actor.pos();
					Vec3 from = shown.getValue();
					tell(String.format(Locale.ROOT, "%s stood at %.1f %.1f %.1f in the film's last picture and stands at %.1f %.1f %.1f after it (%s)", shown.getKey(), from.x, from.y, from.z, to.x, to.y, to.z, stage));
				}
			}

			Vec3 me = shownMe;

			// (Much further off it is another scene: a new place, another hour.)
			if (me != null && !SHOWN.isEmpty() && s.pos().distanceTo(me) > STEP && s.pos().distanceTo(me) < SCENE) {
				tell(String.format(Locale.ROOT, "the player stood at %.1f %.1f %.1f in the film's last picture and stands at %.1f %.1f %.1f after it (%s)", me.x, me.y, me.z, s.pos().x, s.pos().y, s.pos().z, stage));
			}

			SHOWN.clear();
		}
	}

	private static void tell(String what) {
		FOUND.add(what);
		SaberCraft.LOGGER.info("JUMP {}", what);
	}
}
