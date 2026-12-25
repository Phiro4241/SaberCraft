package com.phiro.sabercraft.voyage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.story.StoryDifficulty;

/**
 * Phase 34: the small games: {@code Games.open(s, "router", "m2.engine", s -> s.next())}. They run at
 * the client; the server knows which one is open and what comes of it. Which one it was is kept as
 * the flag {@code game.<id>}. Leaving is always possible; the thing that opened it opens it again.
 * After two failures it becomes easier. The words above it are {@code game.<id>.title} and
 * {@code .goal}, or those of the kind.
 */
public final class Games implements Feature {
	public static final Set<String> KINDS = Set.of("router", "gears", "tuner", "lens", "board", "slice", "hook");

	/** What is open now, and how often what went wrong. */
	private static final class Open {
		String game = "";
		String id = "";
		String quest = "";
		@Nullable Consumer<VoyageSession> then;
		@Nullable Consumer<VoyageSession> left;
		final Map<String, Integer> failures = new HashMap<>();
	}

	/** Opens a game of middling difficulty. */
	public static void open(VoyageSession s, String game, String id, @Nullable Consumer<VoyageSession> then) {
		open(s, game, id, 2, then);
	}

	/** {@code step}: 1 easy, 2, 3 hard; the difficulty chosen for the chapter and failures shift it. */
	public static void open(VoyageSession s, String game, String id, int step, @Nullable Consumer<VoyageSession> then) {
		open(s, game, id, step, then, null);
	}

	/** {@code left}: what happens when one leaves without having solved it. */
	public static void open(VoyageSession s, String game, String id, int step, @Nullable Consumer<VoyageSession> then, @Nullable Consumer<VoyageSession> left) {
		if (!KINDS.contains(game)) {
			throw new IllegalArgumentException("No such game: " + game);
		}

		Open open = s.data(Open.class, Open::new);
		open.game = game;
		open.id = id;
		open.quest = s.current();
		open.then = then;
		open.left = left;
		int failed = open.failures.getOrDefault(id, 0);
		StoryDifficulty difficulty = StoryDifficulty.of(s.progress().difficulty);
		int level = step + Integer.compare(difficulty.ordinal(), StoryDifficulty.NORMAL.ordinal()) - failed / 2;
		CompoundTag tag = new CompoundTag();
		tag.putString("game", game);
		tag.putString("id", id);
		tag.putInt("level", Math.clamp(level, 0, 3));

		if (game.equals("board")) {
			ListTag known = new ListTag();

			for (Boards.Card card : Boards.of(id).cards()) {
				if (card.flag().isEmpty() || s.has(card.flag())) {
					known.add(StringTag.valueOf(card.id()));
				}
			}

			tag.put("known", known);
		}

		s.open("game", tag);
	}

	/** Whether that one was solved. */
	public static boolean done(VoyageSession s, String id) {
		return s.has("game." + id);
	}

	/** Which is open now (its id), or empty. */
	public static String playing(VoyageSession s) {
		return s.data(Open.class, Open::new).id;
	}

	@Override
	public void begin(VoyageSession s) {
		s.data(Open.class, Open::new).id = "";
	}

	@Override
	public boolean action(VoyageSession s, String action, String text, CompoundTag data) {
		if (!List.of("game.done", "game.failed", "game.quit").contains(action)) {
			return false;
		}

		Open open = s.data(Open.class, Open::new);

		if (text.isEmpty() || !text.equals(open.id)) {
			SaberCraft.LOGGER.warn("Voyage: no game {} is open ({})", text, action);
			return true;
		}

		if (action.equals("game.failed")) {
			open.failures.merge(open.id, 1, Integer::sum);
			return true;
		}

		boolean done = action.equals("game.done");
		Consumer<VoyageSession> then = done ? open.then : open.left;
		String quest = open.quest;
		open.id = "";
		open.then = null;
		open.left = null;

		if (done) {
			s.set("game." + text);
			open.failures.remove(text);
		}

		if (then != null) {
			if (quest.isEmpty() || s.active(quest)) {
				s.asQuest(quest, () -> then.accept(s));
			}
		}

		return true;
	}
}
