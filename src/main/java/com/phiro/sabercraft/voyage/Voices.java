package com.phiro.sabercraft.voyage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.fabricmc.loader.api.FabricLoader;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: which lines of the second chapter are spoken, and how long each recording is. The list
 * ({@code assets/sabercraft/voices.txt}, one line each: key, ticks in German, ticks in English, the mark of the words it was
 * spoken from, and for each language how loud it is, one digit for every two ticks) is written by {@code tools/voice_lines.py} together with the recordings. A recording whose words
 * have been changed since is not played: better a line to be read than one that says something else.
 */
public final class Voices {
	/** How long a recording is: a language that has none: 0. ({@code beat}: how loud from two ticks to two ticks, 0 to 9.) */
	public record Take(int german, int english, String mark, String germanBeat, String englishBeat) {
		int longest() {
			return Math.max(this.german, this.english);
		}
	}

	private static final Map<String, Take> TAKES = new HashMap<>();
	private static boolean read;

	private Voices() {
	}

	/** How long the longer of the two recordings of a line is (ticks); 0: nobody speaks it. */
	public static int ticks(String key) {
		Take take = take(key);
		return take == null ? 0 : take.longest();
	}

	/** How long it is in that language; 0: it is only written. */
	public static int ticks(String key, boolean german) {
		Take take = take(key);
		return take == null ? 0 : german ? take.german : take.english;
	}

	/** How loud whoever speaks it is at that tick of it (0 to 1). */
	public static float beat(String key, boolean german, float tick) {
		Take take = take(key);
		String beat = take == null ? "" : german ? take.germanBeat : take.englishBeat;
		float at = tick / 2.0F - 0.5F;
		int one = (int) Math.floor(at);
		return level(beat, one) + (level(beat, one + 1) - level(beat, one)) * (at - one);
	}

	private static float level(String beat, int at) {
		return at < 0 || at >= beat.length() || !Character.isDigit(beat.charAt(at)) ? 0.0F : (beat.charAt(at) - '0') / 9.0F;
	}

	/** All keys with a recording. */
	public static synchronized Set<String> keys() {
		load();
		return Set.copyOf(TAKES.keySet());
	}

	private static synchronized Take take(String key) {
		load();
		return TAKES.get(key);
	}

	/** The mark of a line's words, as {@code tools/voice_lines.py} makes it. */
	public static String mark(String key) {
		String words = Script.texts(true).getOrDefault(Script.PREFIX + key, "") + "|" + Script.texts(false).getOrDefault(Script.PREFIX + key, "");
		int sum = 0x811C9DC5;

		for (byte one : words.getBytes(StandardCharsets.UTF_8)) {
			sum = (sum ^ (one & 0xFF)) * 0x01000193;
		}

		return String.format("%08x", sum);
	}

	private static void load() {
		if (read) {
			return;
		}

		read = true;
		Path file = FabricLoader.getInstance().getModContainer(SaberCraft.MOD_ID).flatMap(mod -> mod.findPath("assets/" + SaberCraft.MOD_ID + "/voices.txt")).orElse(null);

		if (file == null) {
			return;
		}

		try {
			TAKES.putAll(read(Files.readAllLines(file, StandardCharsets.UTF_8)));
		} catch (IOException error) {
			SaberCraft.LOGGER.warn("Voyage: the list of the voices could not be read", error);
		}

		TAKES.entrySet().removeIf(entry -> {
			boolean old = !entry.getValue().mark.equals(mark(entry.getKey()));

			if (old) {
				SaberCraft.LOGGER.warn("Voyage: the words of {} are not those that were spoken", entry.getKey());
			}

			return old;
		});
	}

	static Map<String, Take> read(List<String> lines) {
		Map<String, Take> takes = new HashMap<>();

		for (String line : lines) {
			String[] parts = line.strip().split("\\s+");

			if (parts.length == 6 && !parts[0].startsWith("#")) {
				takes.put(parts[0], new Take(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), parts[3], parts[4], parts[5]));
			}
		}

		return takes;
	}
}
