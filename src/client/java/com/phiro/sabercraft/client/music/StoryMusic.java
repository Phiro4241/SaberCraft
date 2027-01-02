package com.phiro.sabercraft.client.music;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.client.story.StoryClient;
import com.phiro.sabercraft.network.StoryStatePayload;

/**
 * Phase 19: the story's music. While the player is in the story, the story chooses the piece (the
 * server sends it with each step: sneaking, the hideout, the alarm, the duel) and it loops; the
 * SaberCraft and Star Wars music step aside meanwhile. Changes crossfade; an empty choice fades to
 * silence. With the SaberCraft music switched off the story is silent too.
 *
 * <p>Phase 24: over a calm piece the music follows the danger, in moods: someone grows suspicious
 * nearby (tension), they are after the player (the alarm), they lost them and search (still tense,
 * but calmer; also after fleeing into another room), and for half a minute after it is over a
 * piece that calms down slowly, before the sneaking music comes back. Rising danger cuts in fast,
 * calming down fades slowly; each mood holds a moment so that it does not flicker. The sneaking
 * music takes turns between two pieces.
 */
public final class StoryMusic {
	/** The calm pieces the danger's moods lay themselves over. */
	private static final List<String> CALM = List.of("music.story_stealth", "music.story_hideout", "music.exploration_wander", "music.night_stars",
			"music.story_corridors", "music.story_infiltration", "music.story_reactor");
	private static final String STEALTH = "music.story_stealth";
	private static final String CORRIDORS = "music.story_corridors";
	/** Phase 33: down at the reactor (under its hum it sits low, like the sneaking music). */
	private static final String REACTOR = "music.story_reactor";
	private static final String HIDEOUT = "music.story_hideout";
	private static final String ALARM = "music.story_alarm";
	/** Phase 24: the moods: suspicion nearby, the search, after the danger. */
	private static final String TENSION = "music.story_tension";
	private static final String SEARCH = "music.story_search";
	private static final String AFTERMATH = "music.story_aftermath";
	/** The sneaking music sits a little lower, under the footsteps and voices. */
	private static final float STEALTH_GAIN = 0.8F;
	/** Phase 24: how long the calming piece plays after the danger (ticks), and how long suspicion holds the tension. */
	static final int AFTER = 600;
	static final int TENSION_HOLD = 160;
	/** Phase 24: after this long in one sneaking piece the other takes over (ticks). */
	static final int TURN = 3600;
	/** Phase 24: how far (blocks) someone's suspicion makes the music tense. */
	static final double TENSION_RANGE = 18.0;

	/** Phase 24: client ticks counted here; when the danger was last there; suspicion last seen; the sneaking piece's turn. */
	private static long ticks;
	private static long dangerAt = Long.MIN_VALUE / 2;
	private static long suspectAt = Long.MIN_VALUE / 2;
	private static int calmTurn;
	private static long calmSince;
	private static boolean wasCalm;
	/** Phase 24: the mood now (for the tests): film, story, chase, search, after, tension, calm. */
	private static String mood = "";

	private static @Nullable MusicPiece current;
	private static @Nullable String playing;
	private static final List<MusicPiece> FADING = new ArrayList<>();
	private static boolean owns;

	private StoryMusic() {
	}

	/** Whether the music is a chapter's own at the moment. */
	public static boolean has() {
		return owns;
	}

	/** Whether the story's music plays now (the other music holds back then). Called every tick by {@link SaberMusic}. */
	static boolean tick(Minecraft client, float crossfade) {
		boolean wanted = ImmersionConfig.get().music && client.level != null && client.player != null
				&& (StoryClient.active() || com.phiro.sabercraft.client.voyage.VoyageClient.active());

		if (!wanted) {
			if (owns) {
				owns = false;
				fadeOut(Math.max(10.0F, crossfade * 0.5F));
				playing = null;
				due = null;
				// Phase 33: the danger of before stays behind (back in the story later, no calming piece of it).
				dangerAt = Long.MIN_VALUE / 2;
				suspectAt = Long.MIN_VALUE / 2;
				wasCalm = false;
				mood = "";
			}

			tidy(client);
			return false;
		}

		owns = true;
		ticks++;
		String was = mood;
		String piece = wantedPiece();

		if (com.phiro.sabercraft.client.voyage.VoyageClient.active()) {
			// Phase 34: the second chapter has its own way from one piece to the next.
			inTurn(client, piece, was);
		} else if (!java.util.Objects.equals(piece, playing)) {
			// Phase 24: rising danger cuts in quickly, calming down fades out slowly.
			// Phase 26: never a cut: rising danger comes in within a second while the old piece
			// takes half as long again to go; the story's own pieces (the duel, the escape, the
			// last sections) crossfade over at least a second and a half; the old piece waits for
			// the new one to play before it fades (no gap), both on the equal-power curve.
			boolean up = rising(was, mood);
			float fade = up ? Math.max(RISE_MIN, crossfade * 0.4F) : calming(was, mood) ? Math.max(40.0F, crossfade * 2.0F) : Math.max(STORY_MIN, crossfade);
			MusicPiece next = piece != null ? new MusicPiece(SaberCraft.id(piece), !once(piece), Math.max(10.0F, fade)) : null;
			fadeOut(up ? fade * 1.5F : fade, next);
			playing = piece;
			changes++;
			lastFade = fade;

			if (next != null) {
				current = next;
				client.getSoundManager().play(next);
			}
		} else if (current != null && !current.isPlaying(client) && !current.fadingOut() && current.age() > 40 && piece != null && !once(piece)) {
			// A looping piece the sound engine dropped (a reload): start it again.
			MusicPiece again = new MusicPiece(SaberCraft.id(piece), true, 20.0F);
			current = again;
			client.getSoundManager().play(again);
		}

		float volume = ImmersionConfig.get().musicVolume * client.getMusicVolume() * com.phiro.sabercraft.client.voyage.VoyageVoices.music();

		if (current != null) {
			// Phase 26: the tense bed under her words before the duel sits low too.
			boolean low = STEALTH.equals(playing) || CORRIDORS.equals(playing) || REACTOR.equals(playing) || "story".equals(mood) && TENSION.equals(playing);
			current.setMaster(volume * (low ? STEALTH_GAIN : 1.0F));
		}

		for (MusicPiece piece2 : FADING) {
			piece2.setMaster(volume);
		}

		tidy(client);
		return true;
	}

	/** Phase 34: the piece that comes in when the one before is gone, and in how many ticks. */
	private static @Nullable String due;
	private static int dueIn;
	private static float dueFade;

	/**
	 * Phase 34: the pieces of the second chapter never sound at the same time: the old one goes, and the next comes in
	 * when it is all but gone; at once when there is danger, slowly from one place to the next. A piece that is wanted
	 * again before it has gone just comes back.
	 */
	private static void inTurn(Minecraft client, @Nullable String piece, String was) {
		if (!java.util.Objects.equals(piece, playing)) {
			boolean danger = "chase".equals(mood);
			boolean story = "film".equals(mood) || "story".equals(mood) || "film".equals(was);
			float out = danger ? 14.0F : story ? 32.0F : 64.0F;
			playing = piece;
			changes++;
			lastFade = out;
			due = null;

			// (Two changes in a row: what was going already makes way at once.)
			for (MusicPiece old : FADING) {
				if (!old.getIdentifier().equals(piece == null ? null : SaberCraft.id(piece))) {
					old.fadeOut(Math.min(8.0F, out));
				}
			}

			boolean heard = current != null && current.level() > 0.05F || FADING.stream().anyMatch(old -> old.level() > 0.05F);
			fadeOut(out);

			if (piece != null) {
				MusicPiece before = FADING.stream().filter(old -> old.getIdentifier().equals(SaberCraft.id(piece)) && !old.isStopped() && old.isPlaying(client)).findFirst().orElse(null);

				if (before != null) {
					FADING.remove(before);
					before.comeBack(out * 0.6F);
					current = before;
				} else {
					due = piece;
					dueIn = heard ? Math.round(out * 0.86F) : 0;
					dueFade = danger ? 6.0F : story ? 24.0F : 50.0F;
				}
			}
		} else if (current != null && !current.isPlaying(client) && !current.fadingOut() && current.age() > 40 && piece != null && !once(piece)) {
			// (The sound engine dropped it: a reload.)
			current = null;
			due = piece;
			dueIn = 0;
			dueFade = 20.0F;
		}

		if (due != null && --dueIn <= 0) {
			current = new MusicPiece(SaberCraft.id(due), !once(due), dueFade);
			client.getSoundManager().play(current);
			due = null;
		}
	}

	/** Phase 34: for the tests: how loud each of the pieces is that sound now. */
	public static List<String> levelsForTest() {
		Minecraft client = Minecraft.getInstance();
		List<String> levels = new ArrayList<>();

		if (current != null && current.isPlaying(client) && current.age() > 0) {
			levels.add(current.getIdentifier().getPath() + " " + Math.round(current.level() * 100.0F));
		}

		for (MusicPiece piece : FADING) {
			if (piece.isPlaying(client) && !piece.isStopped()) {
				levels.add(piece.getIdentifier().getPath() + " " + Math.round(piece.level() * 100.0F));
			}
		}

		return levels;
	}

	/**
	 * The piece the story wants now: a film's own; the server's choice when it is a moment of its
	 * own (the duel, the escape); over a calm one the mood of the danger.
	 */
	private static @Nullable String wantedPiece() {
		// Phase 34: the second chapter chooses for itself.
		if (com.phiro.sabercraft.client.voyage.VoyageClient.active()) {
			mood = com.phiro.sabercraft.client.voyage.VoyageSounds.mood();
			return com.phiro.sabercraft.client.voyage.VoyageSounds.wanted();
		}

		// Phase 20: a film has its own music.
		// (Phase 24: a short scene without music of its own keeps the piece playing.)
		String film = com.phiro.sabercraft.client.story.StoryCinema.active() ? com.phiro.sabercraft.client.story.StoryCinema.music() : null;

		if (film != null) {
			mood = "film";
			return film;
		}

		String chosen = StoryClient.music();
		StoryStatePayload state = StoryClient.state();
		int alarm = state != null ? state.alarm() : 0;

		if (alarm >= 2) {
			dangerAt = ticks;
		}

		if (chosen != null && !chosen.isEmpty() && !CALM.contains(chosen)) {
			wasCalm = false;
			mood = "story";
			return chosen;
		}

		if (alarm >= 3) {
			wasCalm = false;
			mood = "chase";
			return ALARM;
		}

		if (alarm == 2) {
			// Out of their sight, they search: tense still, a little calmer (in the hideout: the calming piece).
			wasCalm = false;
			mood = "search";
			return HIDEOUT.equals(chosen) ? AFTERMATH : SEARCH;
		}

		if (ticks - dangerAt < AFTER) {
			wasCalm = false;
			mood = "after";
			return AFTERMATH;
		}

		if (HIDEOUT.equals(chosen)) {
			// Safe in the hideout: the suspicion left outside does not follow in.
			suspectAt = Long.MIN_VALUE / 2;
		} else if (StoryClient.wariness(TENSION_RANGE) >= 1) {
			suspectAt = ticks;
		}

		if (ticks - suspectAt < TENSION_HOLD) {
			wasCalm = false;
			mood = "tension";
			return TENSION;
		}

		mood = "calm";

		if (chosen == null || chosen.isEmpty()) {
			return null;
		}

		if (!STEALTH.equals(chosen)) {
			return chosen;
		}

		// The sneaking music takes turns: the other piece each time one is back from danger, and after a few minutes.
		if (!wasCalm) {
			if (calmSince != 0L) {
				calmTurn++;
			}

			wasCalm = true;
			calmSince = ticks;
		} else if (ticks - calmSince > TURN) {
			calmTurn++;
			calmSince = ticks;
		}

		return calmTurn % 2 == 0 ? STEALTH : CORRIDORS;
	}

	/** Phase 34: whether a piece of the second chapter has an end (it is played once, and stays silent then). */
	private static boolean once(String piece) {
		return com.phiro.sabercraft.client.voyage.VoyageMusic.once(piece);
	}

	private static final List<String> LADDER = List.of("calm", "tension", "after", "search", "chase");

	/** Phase 24: whether the danger rose from one mood to the other (the music cuts in fast then). */
	private static boolean rising(String from, String to) {
		int a = LADDER.indexOf(from);
		int b = LADDER.indexOf(to);
		return a >= 0 && b >= 0 && b > a && !"after".equals(to);
	}

	/** Phase 24: whether it calms down (the music fades out slowly then). */
	private static boolean calming(String from, String to) {
		int a = LADDER.indexOf(from);
		int b = LADDER.indexOf(to);
		return a >= 0 && b >= 0 && b < a || "after".equals(to);
	}

	/** Phase 24: the mood of the music now (for tests). */
	public static String mood() {
		return mood;
	}

	private static void fadeOut(float ticks) {
		fadeOut(ticks, null);
	}

	/** Phase 26: the piece playing gives way: it fades once {@code next} plays (see MusicPiece.fadeOutAfter). */
	private static void fadeOut(float ticks, @Nullable MusicPiece next) {
		if (current != null) {
			current.fadeOutAfter(next, ticks);
			FADING.add(current);
			current = null;
		}
	}

	/** Phase 26: the shortest fades (ticks): rising danger, a change of the story's own piece. */
	static final float RISE_MIN = 16.0F;
	static final float STORY_MIN = 30.0F;
	private static int changes;
	private static float lastFade;

	/** Phase 26: for the tests: how often the piece changed, and how long the last fade was (ticks). */
	public static float[] changesForTest() {
		return new float[] {changes, lastFade};
	}

	/** Phase 26: for the tests: the shortest fade of a piece fading now (ticks still to go are not known: its level 0..1), or -1. */
	public static int fadingForTest() {
		return FADING.size();
	}

	private static void tidy(Minecraft client) {
		// Phase 33: also a piece that never came to play (given way before the sound engine started
		// it): it is not heard, and it is not kept on the list.
		FADING.removeIf(piece -> piece.isStopped() || !piece.isPlaying(client) && (piece.age() > 40 || ++piece.idle > 40));
	}

	/** Phase 33: for the tests: how many of the story's pieces the sound engine plays now (the current one and those fading). */
	public static int audibleForTest() {
		Minecraft client = Minecraft.getInstance();
		int audible = current != null && current.isPlaying(client) ? 1 : 0;

		for (MusicPiece piece : FADING) {
			if (piece.isPlaying(client)) {
				audible++;
			}
		}

		return audible;
	}

	/** Phase 33: for the tests: the pieces fading now (name, whether the sound engine plays it, its age in ticks). */
	public static List<String> fadingNamesForTest() {
		Minecraft client = Minecraft.getInstance();
		return FADING.stream().map(piece -> piece.getIdentifier() + (piece.isPlaying(client) ? " playing" : " silent") + " age " + piece.age()).toList();
	}

	/** The piece playing now (for tests). */
	public static @Nullable String playing() {
		return owns ? playing : null;
	}

	static void reset() {
		Minecraft client = Minecraft.getInstance();

		if (current != null) {
			client.getSoundManager().stop(current);
		}

		FADING.forEach(client.getSoundManager()::stop);
		FADING.clear();
		current = null;
		playing = null;
		due = null;
		owns = false;
		dangerAt = Long.MIN_VALUE / 2;
		suspectAt = Long.MIN_VALUE / 2;
		wasCalm = false;
		mood = "";
	}
}
