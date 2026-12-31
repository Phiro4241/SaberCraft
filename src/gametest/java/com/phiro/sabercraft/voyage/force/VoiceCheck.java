package com.phiro.sabercraft.voyage.force;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Films;
import com.phiro.sabercraft.voyage.Voices;

/**
 * Phase 34: the recorded lines, without the world: every one of the list has its words, its sound and its file; nobody in a film
 * or a memory speaks into another's recording, and no picture ends before its line is over.
 */
public final class VoiceCheck {
	/** So few ticks into the next line are the room's echo. */
	private static final int TAIL = 3;

	private VoiceCheck() {
	}

	/** How many mistakes there are; each is told. */
	public static int all(Consumer<String> tell) {
		List<String> faults = new ArrayList<>();
		Set<String> keys = Voices.keys();
		JsonObject sounds = sounds();
		int listed = 0;

		try {
			for (String line : Files.readAllLines(file("voices.txt"), StandardCharsets.UTF_8)) {
				if (line.isBlank() || line.startsWith("#")) {
					continue;
				}

				listed++;
				String key = line.split(" ")[0];

				if (!keys.contains(key)) {
					faults.add(key + ": its words have been changed since it was recorded");
				}
			}
		} catch (IOException error) {
			throw new IllegalStateException(error);
		}

		if (listed == 0) {
			faults.add("no line has a recording");
		}

		for (String key : keys) {
			for (boolean german : new boolean[] {true, false}) {
				String id = "voice." + (german ? "de" : "en") + "." + key;
				boolean there = sounds.has(id) && file("sounds/voice/" + (german ? "de/" : "en/") + key + ".ogg") != null;

				if (Voices.ticks(key, german) > 0 != there) {
					faults.add(id + ": in the list, but no sound (or the other way round)");
				}

				if (Voices.ticks(key, german) > 0 && peak(key, german) < 0.9F) {
					faults.add(id + ": says nothing of how loud it is");
				}
			}
		}

		Set<String> used = new HashSet<>();

		for (Film film : Films.all()) {
			List<Film.Line> lines = film.lines().stream().sorted(java.util.Comparator.comparingInt(Film.Line::from)).toList();

			for (int i = 0; i < lines.size(); i++) {
				Film.Line line = lines.get(i);
				String key = line.key().startsWith("sabercraft.v.") ? line.key().substring(13) : line.key();
				int ticks = Voices.ticks(key);

				if (ticks == 0) {
					continue;
				}

				used.add(key);
				int end = line.from() + ticks;

				if (end > film.length() + TAIL) {
					faults.add(film.id + ": over " + (end - film.length()) + " ticks before " + key + " is");
				}

				if (i + 1 < lines.size() && end > lines.get(i + 1).from() + TAIL) {
					faults.add(film.id + ": " + lines.get(i + 1).key() + " begins " + (end - lines.get(i + 1).from()) + " ticks before the end of " + key);
				}
			}
		}

		if (used.size() < 30) {
			faults.add("only " + used.size() + " recorded lines are in a film");
		}

		// (A memory whose lines were written far too close: they part, and the end waits for the last.)
		List<String> longest = keys.stream().sorted(java.util.Comparator.comparingInt((String key) -> -Voices.ticks(key)).thenComparing(key -> key)).limit(3).toList();
		EchoScene scene = new EchoScene(null).lasts(60);

		for (int i = 0; i < longest.size(); i++) {
			scene.say(10 + 10 * i, "one", longest.get(i));
		}

		scene.settle();
		List<Map.Entry<String, Integer>> after = scene.linesForTest();

		for (int i = 0; i + 1 < after.size(); i++) {
			if (after.get(i).getValue() + Voices.ticks(after.get(i).getKey()) > after.get(i + 1).getValue()) {
				faults.add("a memory: " + after.get(i) + " is not over when " + after.get(i + 1) + " begins");
			}
		}

		faults.forEach(tell);
		return faults.size();
	}

	private static float peak(String key, boolean german) {
		float most = 0.0F;

		for (int i = 0; i <= Voices.ticks(key, german); i++) {
			most = Math.max(most, Voices.beat(key, german, i));
		}

		return most;
	}

	private static Path file(String name) {
		return FabricLoader.getInstance().getAllMods().stream().filter(mod -> mod.getMetadata().getId().startsWith("sabercraft")).map(mod -> mod.findPath("assets/sabercraft/" + name))
				.flatMap(java.util.Optional::stream).findFirst().orElse(null);
	}

	private static JsonObject sounds() {
		try {
			return JsonParser.parseString(Files.readString(file("sounds.json"), StandardCharsets.UTF_8)).getAsJsonObject();
		} catch (IOException error) {
			throw new IllegalStateException(error);
		}
	}
}
