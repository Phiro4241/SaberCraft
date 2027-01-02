package com.phiro.sabercraft.voyage;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.character.OutfitSync;
import com.phiro.sabercraft.droid.DroidType;
import com.phiro.sabercraft.droid.Droids;
import com.phiro.sabercraft.interior.ShipInteriors;
import com.phiro.sabercraft.network.VoyageActionPayload;
import com.phiro.sabercraft.network.VoyagePayload;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.OsmaraWorld;
import com.phiro.sabercraft.story.Story;
import com.phiro.sabercraft.story.StoryDifficulty;
import com.phiro.sabercraft.story.StoryProgress;
import com.phiro.sabercraft.story.StoryStore;

/**
 * Phase 34: the second chapter from outside: who is in it, how one gets in and out, and what the
 * rest of the mod asks. The first chapter ({@link Story}) runs beside it, untouched; one is only
 * ever in one of them.
 */
public final class Voyage {
	private static final Map<UUID, VoyageSession> SESSIONS = new HashMap<>();
	/** A difficulty chosen before the first start, until then. */
	private static final Map<UUID, String> PENDING = new HashMap<>();
	/** Those who want in while the planet is still being built, and how. */
	private static final Map<UUID, Waiting> WAITING = new HashMap<>();

	/** Ticks one waits for a player's own game to have the planet, too (over the net). */
	private static final int PATIENCE = 1200;

	/** ({@code there}: whether the player's own game has the planet.) */
	private record Waiting(String how, List<String> before, int since, boolean[] there) {
	}

	/** Who has just come into the world (they are on the server's list only a moment later). */
	private static final Set<UUID> JOINED = new HashSet<>();

	private Voyage() {
	}

	public static void init() {
		// (Whoever only clicks away does not catch bolts by it: that takes a stroke of its own, or the guard.)
		com.phiro.sabercraft.ability.SaberAbilities.swingTurns(player -> !(session(player) instanceof VoyageSession s) || !com.phiro.sabercraft.voyage.fight.FightData.of(s).isHasty());
		Aboard.init();
		Folk.init();
		ServerTickEvents.END_SERVER_TICK.register(Voyage::tick);
		ServerPlayNetworking.registerGlobalReceiver(VoyageActionPayload.TYPE, (payload, context) -> action(context.player(), payload));
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> JOINED.add(handler.getPlayer().getUUID()));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			VoyageSession session = SESSIONS.remove(handler.getPlayer().getUUID());
			JOINED.remove(handler.getPlayer().getUUID());

			if (session != null) {
				keep(session);
				OutfitSync.override(handler.getPlayer(), null);
			}
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			for (VoyageSession session : List.copyOf(SESSIONS.values())) {
				keep(session);
			}

			SESSIONS.clear();
			PENDING.clear();
			JOINED.clear();
			WAITING.clear();
		});
		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
			if (entity instanceof ServerPlayer player && SESSIONS.get(player.getUUID()) instanceof VoyageSession session) {
				// Nobody dies in the story: one is put back.
				player.setHealth(1.0F);
				session.fail("fail.down");
				return false;
			}

			return true;
		});
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (entity instanceof ServerPlayer player && SESSIONS.get(player.getUUID()) instanceof VoyageSession session) {
				// Nothing hurts in a film, a conversation or while one is put back.
				return !session.filming() && !session.talking() && !session.failing();
			}

			// Nor while one waits to be let in and cannot see a thing.
			return !WAITING.containsKey(entity.getUUID());
		});
	}

	private static void keep(VoyageSession session) {
		try {
			session.end();
			session.save();
		} catch (RuntimeException error) {
			SaberCraft.LOGGER.warn("Voyage: could not keep the progress of {}", session.player, error);
		}
	}

	// --- Who is in it ----------------------------------------------------------------------------------

	public static @Nullable VoyageSession session(ServerPlayer player) {
		return SESSIONS.get(player.getUUID());
	}

	static java.util.Collection<VoyageSession> sessions() {
		return SESSIONS.values();
	}

	public static boolean playing(@Nullable ServerPlayer player) {
		return player != null && SESSIONS.containsKey(player.getUUID());
	}

	/** The owner of the ships' plots of a player's second chapter (their own ships, and the first chapter's, have others). */
	public static UUID owner(UUID player) {
		return UUID.nameUUIDFromBytes(("sabercraft.voyage." + player).getBytes(java.nio.charset.StandardCharsets.UTF_8));
	}

	/** Where one is put back while no place is kept yet. */
	static Where start() {
		return Where.known("falcon:bunk") ? Where.of("falcon:bunk") : Where.map(300.5, OsmaraMap.get().surface(300, 256) + 1, 256.5, 90.0F);
	}

	public static @Nullable Component enter(ServerPlayer player, String how) {
		return enter(player, how, List.of());
	}

	/**
	 * Puts a player into the chapter: {@code "continue"} (the story), {@code "restart"}, the name of a
	 * main quest (one that is finished is played in a file of its own, the story stays as it is; the
	 * one that goes on begins anew), or {@code "again"} (goes on with the finished one). {@code before}:
	 * what the first chapter would have decided ({@code ch1.*}), where nobody has finished it.
	 */
	public static @Nullable Component enter(ServerPlayer player, String how, List<String> before) {
		MinecraftServer server = player.level().getServer();

		if (server.getLevel(Osmara.DIMENSION) == null || server.getLevel(ShipInteriors.DIMENSION) == null) {
			return Component.translatable("sabercraft.story.no_interiors");
		}

		if (player.isSpectator() || !player.isAlive()) {
			return Component.translatable("sabercraft.story.not_now");
		}

		VoyageSession running = SESSIONS.get(player.getUUID());

		if (running != null) {
			running.save();
		}

		if (Story.playing(player)) {
			Story.leave(player);
		}

		VoyageProgress story = running == null ? VoyageStore.load(server, player.getUUID()) : running.progress.story != null ? running.progress.story : running.progress;

		if (running != null && running.progress.story != null && !"restart".equals(how)) {
			Finds.bring(running.progress, story);
		}

		VoyageProgress progress = story;
		String pending = PENDING.remove(player.getUUID());

		if (pending != null && !progress.started) {
			progress.difficulty = pending;
		}

		if ("restart".equals(how)) {
			VoyageStore.keep(server, player.getUUID());
			VoyageStore.dropReplay(server, player.getUUID());
			progress = anew(progress, new VoyageProgress());
			progress.finished = false;
			pending = progress.difficulty;
			story = progress;
		} else if ("again".equals(how)) {
			progress = VoyageStore.loadReplay(server, player.getUUID(), story);

			if (progress == null) {
				return enter(player, "continue");
			}
		} else if (!"continue".equals(how)) {
			String snapshot = progress.snapshots.get(how);

			if (snapshot == null) {
				return Component.translatable("sabercraft.story.locked", Component.keybind("key.sabercraft.customize"));
			}

			boolean done = VoyageProgress.DONE.equals(progress.quests.get(how));
			progress = replay(progress, VoyageStore.read(snapshot), how);

			if (done) {
				progress.replay = how;
				progress.story = story;
				progress.finished = false;
			} else {
				story = progress;
			}
		}


		if (!story.active) {
			if (!StoryStore.hasStash(server, player.getUUID()) && !StoryStore.stash(player)) {
				return Component.translatable("sabercraft.story.stash_failed");
			}

			story.stashed = true;
			story.returnDimension = player.level().dimension().identifier().toString();
			story.returnX = player.getX();
			story.returnY = player.getY();
			story.returnZ = player.getZ();
			story.returnYaw = player.getYRot();
			story.returnPitch = player.getXRot();
			story.returnMode = player.gameMode.getGameModeForPlayer().getName();
			story.ownDroids = Droids.crew(player).stream().map(DroidType::id).toList();
			story.active = true;
		}

		if (progress != story) {
			// (The way back out is kept with the story.)
			progress.active = true;
			VoyageStore.save(server, player.getUUID(), story);
		} else if (VoyageStore.loadReplay(server, player.getUUID(), story) instanceof VoyageProgress other && other.active) {
			other.active = false;
			VoyageStore.save(server, player.getUUID(), other);
		}

		if (running != null) {
			running.end();
		}

		SESSIONS.remove(player.getUUID());
		OsmaraWorld.prepare();
		BlockPos falcon = ShipInteriors.storyPlot(server, owner(player.getUUID()), Where.FALCON);
		VoyageSession session = new VoyageSession(player.getUUID(), server, progress, free(), falcon);
		SESSIONS.put(player.getUUID(), session);
		player.setGameMode(GameType.ADVENTURE);
		Droids.replaceCrew(player, List.of());
		boolean fresh = !progress.started;

		if (fresh) {
			progress.started = true;
			takeOver(server, player.getUUID(), progress, before);

			if (pending != null) {
				progress.difficulty = pending;
			}
		}

		// (A mission played again from the list begins where it begins.)
		session.putBack(how.equals("continue") || how.equals("again"));
		session.nextMain();
		session.save();
		session.tellState();
		SaberCraft.LOGGER.info("{} entered the second chapter ({}, day {}, quests {})", player.getPlainTextName(), how, progress.day, progress.quests);
		return null;
	}

	/** The lowest number of a planet nobody is on. */
	private static int free() {
		Set<Integer> used = new HashSet<>();
		SESSIONS.values().forEach(session -> used.add(session.index));
		int index = 0;

		while (used.contains(index)) {
			index++;
		}

		return index;
	}

	/** What outlasts a new start: the way back out, the difficulty, the main quests one may choose. */
	private static VoyageProgress anew(VoyageProgress old, VoyageProgress fresh) {
		fresh.active = old.active;
		fresh.stashed = old.stashed;
		fresh.returnDimension = old.returnDimension;
		fresh.returnX = old.returnX;
		fresh.returnY = old.returnY;
		fresh.returnZ = old.returnZ;
		fresh.returnYaw = old.returnYaw;
		fresh.returnPitch = old.returnPitch;
		fresh.returnMode = old.returnMode;
		fresh.ownDroids = old.ownDroids;
		fresh.difficulty = old.difficulty;
		fresh.finished = old.finished;
		return fresh;
	}

	/** A main quest again: everything of the story as it was then; what was found, bought and learnt since stays. */
	private static VoyageProgress replay(VoyageProgress now, VoyageProgress then, String quest) {
		VoyageProgress progress = anew(now, then);
		progress.started = true;
		progress.active = now.active;
		progress.snapshots.putAll(now.snapshots);
		progress.places.addAll(now.places);
		progress.people.addAll(now.people);
		now.flags.stream().filter(flag -> flag.startsWith("got.") || flag.startsWith("up.") || flag.startsWith("skill.") || flag.startsWith("film.")).forEach(progress.flags::add);
		now.counts.forEach((name, value) -> {
			// (How far one got within a mission belongs to that telling of it, not to this one.)
			if (!name.startsWith("c2.") && !name.matches("(help\\.)?m\\d+\\..*")) {
				progress.counts.merge(name, value, Math::max);
			}
		});
		progress.quests.entrySet().removeIf(entry -> !VoyageProgress.DONE.equals(entry.getValue()) && Quests.get(entry.getKey()) instanceof Quest q && q.main());
		now.quests.forEach((id, stage) -> {
			if (Quests.get(id) instanceof Quest q && !q.main() && VoyageProgress.DONE.equals(stage)) {
				progress.quests.put(id, stage);
			}
		});
		progress.quests.remove(quest);
		return progress;
	}

	/** What the first chapter decided, as {@code ch1.*}. */
	private static void takeOver(MinecraftServer server, UUID player, VoyageProgress progress, List<String> told) {
		StoryProgress before = StoryStore.exists(server, player) ? StoryStore.load(server, player) : null;

		if (before != null) {
			progress.difficulty = before.difficulty;
		}

		if (before != null && (before.finished || told.isEmpty())) {
			for (String flag : before.flags) {
				if (!flag.startsWith("tmp.")) {
					progress.flags.add("ch1." + flag);
				}
			}

			if (before.finished) {
				progress.flags.add("ch1.finished");
			}
		} else {
			// (Told in a few answers before the start.)
			told.stream().filter(BEFORE::contains).forEach(progress.flags::add);
		}
	}

	/** What one may say about the first chapter. */
	private static final Set<String> BEFORE = Set.of("ch1.trust.hale", "ch1.choice.refuse_hale", "ch1.opt.prisoner", "ch1.opt.eavesdrop", "ch1.opt.armour2", "ch1.opt.coolant", "ch1.opt.pad");

	/** A finished main quest that was played once more is over: back into the story as it stands. */
	static void over(VoyageSession session) {
		ServerPlayer player = session.player();

		if (player != null) {
			String quest = session.progress.replay;
			enter(player, "continue");
			VoyageStore.dropReplay(session.server, player.getUUID());

			if (SESSIONS.get(player.getUUID()) instanceof VoyageSession story) {
				CompoundTag tag = new CompoundTag();
				tag.putString("quest", quest);
				story.cue("replayed", tag);
				story.tellState();
			}
		}
	}

	/** Takes a player out of the chapter: their things, droids, game mode and place back. */
	public static void leave(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		VoyageSession session = SESSIONS.remove(player.getUUID());
		VoyageProgress progress = session == null ? VoyageStore.load(server, player.getUUID()) : session.progress.story != null ? session.progress.story : session.progress;

		if (session != null) {
			if (session.film != null) {
				session.film.abort();
			}

			session.end();

			if (session.progress != progress) {
				// (What was found stays found; the mission itself waits in its own file.)
				Finds.bring(session.progress, progress);
				session.progress.active = false;
				session.progress.flags.removeIf(flag -> flag.startsWith("tmp."));
				VoyageStore.save(server, player.getUUID(), session.progress);
			}
		}

		if (!progress.active) {
			return;
		}

		player.closeContainer();
		player.setInvulnerable(false);
		StoryStore.unstash(player);
		OutfitSync.override(player, null);
		Droids.replaceCrew(player, progress.ownDroids.stream().flatMap(id -> DroidType.byId(id).stream()).toList());
		player.setGameMode(GameType.byName(progress.returnMode, GameType.SURVIVAL));
		progress.active = false;
		progress.stashed = false;
		progress.flags.removeIf(flag -> flag.startsWith("tmp."));
		VoyageStore.save(server, player.getUUID(), progress);

		if (player.getVehicle() != null) {
			player.stopRiding();
		}

		Identifier id = Identifier.tryParse(progress.returnDimension);
		ServerLevel level = id != null ? server.getLevel(ResourceKey.create(Registries.DIMENSION, id)) : null;

		if (level == null || level.dimension().equals(ShipInteriors.DIMENSION) || Osmara.is(level)) {
			level = server.overworld();
			BlockPos spawn = level.getRespawnData().globalPos().pos();
			player.teleportTo(level, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, Set.of(), progress.returnYaw, 0.0F, true);
		} else {
			player.teleportTo(level, progress.returnX, progress.returnY, progress.returnZ, Set.of(), progress.returnYaw, progress.returnPitch, true);
		}

		tell(player, progress);
		SaberCraft.LOGGER.info("{} left the second chapter", player.getPlainTextName());
	}

	/** Into the chapter as soon as the planet is there. Until then there is a picture to look at, and the server goes on. */
	private static void soon(ServerPlayer player, String how, List<String> before) {
		MinecraftServer server = player.level().getServer();
		OsmaraWorld.prepare();
		WAITING.put(player.getUUID(), new Waiting(how, before, server.getTickCount(), new boolean[] {server.isSingleplayerOwner(player.nameAndId())}));

		if (OsmaraMap.get().ready() && WAITING.get(player.getUUID()).there[0]) {
			now(player);
		} else {
			curtain(player, true);
		}
	}

	private static void now(ServerPlayer player) {
		Waiting waiting = WAITING.remove(player.getUUID());

		if (waiting == null) {
			return;
		}

		Component refused = enter(player, waiting.how, waiting.before);

		if (refused != null) {
			curtain(player, false);
			player.sendSystemMessage(refused, true);

			// (Somebody who has just logged in and belongs into it, but cannot: out of it, with their things.)
			if (!SESSIONS.containsKey(player.getUUID()) && VoyageStore.load(player.level().getServer(), player.getUUID()).active) {
				leave(player);
			}
		}
	}

	private static void curtain(ServerPlayer player, boolean shut) {
		if (ServerPlayNetworking.canSend(player, VoyagePayload.TYPE)) {
			CompoundTag tag = new CompoundTag();
			tag.putBoolean("shut", shut);
			ServerPlayNetworking.send(player, new VoyagePayload("curtain", tag));
		}
	}

	private static void joined(ServerPlayer player) {
		VoyageProgress progress = VoyageStore.load(player.level().getServer(), player.getUUID());

		if (progress.active && !Story.playing(player)) {
			VoyageProgress other = VoyageStore.loadReplay(player.level().getServer(), player.getUUID(), progress);

			soon(player, other != null && other.active ? "again" : "continue", List.of());
		} else {
			tell(player, progress);
		}
	}

	// --- Every tick ----------------------------------------------------------------------------------------

	private static void tick(MinecraftServer server) {
		for (UUID id : List.copyOf(JOINED)) {
			ServerPlayer player = server.getPlayerList().getPlayer(id);

			if (player != null && !player.hasDisconnected()) {
				JOINED.remove(id);
				joined(player);
			}
		}

		if (!WAITING.isEmpty() && (OsmaraMap.get().ready() || !OsmaraWorld.building())) {
			for (UUID id : List.copyOf(WAITING.keySet())) {
				ServerPlayer player = server.getPlayerList().getPlayer(id);

				if (player == null) {
					WAITING.remove(id);
				} else if (OsmaraMap.get().ready()) {
					// (Over the net the player's game builds it for itself and says when it has it: see "land".)
					if (WAITING.get(id).there[0] || server.getTickCount() - WAITING.get(id).since > PATIENCE) {
						now(player);
					}
				} else {
					// (It could not be built: nobody is left standing before a shut curtain.)
					WAITING.remove(id);
					curtain(player, false);
					player.sendSystemMessage(Component.translatable(Script.PREFIX + "chap.failed"), true);
				}
			}
		}

		for (VoyageSession session : List.copyOf(SESSIONS.values())) {
			ServerPlayer player = session.player();

			if (player == null) {
				SESSIONS.remove(session.player);
				continue;
			}

			boolean there = session.on(Where.FALCON) ? ShipInteriors.isInterior(player.level()) : Osmara.is(player.level());

			if (!there && player.isAlive()) {
				// Out of the chapter's places some other way (a command): it ends for now.
				leave(player);
				continue;
			}

			if (session.replayed) {
				over(session);
				continue;
			}

			session.tick();
		}
	}

	// --- Network ----------------------------------------------------------------------------------------------

	private static void action(ServerPlayer player, VoyageActionPayload payload) {
		VoyageSession session = SESSIONS.get(player.getUUID());

		switch (payload.action()) {
			case "enter" -> soon(player, payload.text(), payload.data().getStringOr("before", "").lines().toList());
			// (The player's game has the planet, too.)
			case "land" -> {
				if (WAITING.get(player.getUUID()) instanceof Waiting waiting) {
					waiting.there[0] = true;
				}
			}
			case "leave" -> leave(player);
			case "difficulty" -> difficulty(player, session, payload.text());
			case "state" -> {
				if (session != null) {
					session.action("state", "", payload.data());
				} else {
					// (Somebody looks at the chapters: what the second one needs is made ready meanwhile.)
					OsmaraWorld.prepare();
					tell(player, VoyageStore.load(player.level().getServer(), player.getUUID()));
				}
			}
			default -> {
				if (session != null) {
					session.action(payload.action(), payload.text(), payload.data());
				}
			}
		}
	}

	private static void difficulty(ServerPlayer player, @Nullable VoyageSession session, String id) {
		String chosen = StoryDifficulty.of(id).id;

		if (session != null) {
			session.progress.difficulty = chosen;
			session.save();
			session.tellState();
			return;
		}

		VoyageProgress progress = VoyageStore.load(player.level().getServer(), player.getUUID());

		if (progress.started) {
			progress.difficulty = chosen;
			VoyageStore.save(player.level().getServer(), player.getUUID(), progress);
		} else {
			PENDING.put(player.getUUID(), chosen);
			progress.difficulty = chosen;
		}

		tell(player, progress);
	}

	/** What the menu shows of a saved chapter. */
	static CompoundTag summary(VoyageProgress shown) {
		VoyageProgress progress = shown.story != null ? shown.story : shown;
		CompoundTag tag = new CompoundTag();
		tag.putString("replay", shown.replay);
		tag.putBoolean("started", progress.started);
		tag.putBoolean("finished", progress.finished);
		tag.putString("difficulty", shown.difficulty);
		tag.putInt("day", progress.day);
		tag.putLong("ticks", progress.ticks);
		ListTag main = new ListTag();

		for (String mission : Missions.MAIN) {
			CompoundTag one = new CompoundTag();
			one.putString("id", mission);
			one.putInt("number", main.size() + 1);
			one.putBoolean("open", progress.snapshots.containsKey(mission));
			one.putBoolean("done", VoyageProgress.DONE.equals(progress.quests.get(mission)));
			main.add(one);
		}

		tag.put("main", main);
		return tag;
	}

	private static void tell(ServerPlayer player, VoyageProgress progress) {
		if (ServerPlayNetworking.canSend(player, VoyagePayload.TYPE)) {
			CompoundTag tag = summary(progress);
			VoyageProgress other = VoyageStore.loadReplay(player.level().getServer(), player.getUUID(), progress);
			tag.putString("replay", other == null ? "" : other.replay);
			tag.putBoolean("in", false);
			ServerPlayNetworking.send(player, new VoyagePayload("state", tag));
		}
	}

	// --- What the rest of the mod asks ---------------------------------------------------------------------------

	/** For the tests: into the chapter without any quest, at a place. */
	public static VoyageSession enterForTest(ServerPlayer player, VoyageProgress progress) {
		VoyageStore.save(player.level().getServer(), player.getUUID(), progress);
		VoyageSession before = SESSIONS.remove(player.getUUID());

		if (before != null) {
			// (A film, a talk or a memory of the test before must not go on.)
			before.cue("film.end", new CompoundTag());
			before.cue("talk.end", new CompoundTag());
			before.cue("echo", new CompoundTag());
		}

		enter(player, "continue");
		return SESSIONS.get(player.getUUID());
	}

	/** The words of a list of texts for the client. */
	static ListTag strings(List<String> texts) {
		ListTag list = new ListTag();
		texts.forEach(text -> list.add(StringTag.valueOf(text)));
		return list;
	}
}
