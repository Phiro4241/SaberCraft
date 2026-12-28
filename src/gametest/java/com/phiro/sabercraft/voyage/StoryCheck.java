package com.phiro.sabercraft.voyage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * Development tool, Phase 34: the summaries of the journal without the game: a player somewhere in the
 * story ({@code m6.lamp}) with what they decided ({@code c2.lamp.lit}), and what the journal then tells.
 */
public final class StoryCheck {
	private static final Pattern STAGE = Pattern.compile("(?:past|at):([ms][0-9]+)\\.([a-z0-9_]+)");

	private StoryCheck() {
	}

	/** A player at that stage of a mission, all missions before it done ({@code m11}: everything), with these flags. */
	public static VoyageSession at(String stage, String... flags) {
		VoyageProgress progress = new VoyageProgress();
		int dot = stage.indexOf('.');
		String mission = dot < 0 ? stage : stage.substring(0, dot);
		int number = Integer.parseInt(mission.substring(1));

		for (int i = 1; i <= 10; i++) {
			if (i < number) {
				progress.quests.put("m" + i, VoyageProgress.DONE);
			} else if (i == number) {
				progress.quests.put(mission, dot < 0 ? Quests.get(mission).first().id : stage.substring(dot + 1));
			}
		}

		progress.flags.addAll(Arrays.asList(flags));
		return new VoyageSession(new UUID(0L, 34L), null, progress, 0, BlockPos.ZERO);
	}

	/** What the journal is told of it (as in {@link VoyageSession#tellState}). */
	public static void tell(VoyageSession session, CompoundTag state) {
		ListTag quests = new ListTag();

		for (Map.Entry<String, String> entry : session.progress.quests.entrySet()) {
			Quest quest = Quests.get(entry.getKey());
			Quest.Stage stage = quest.get(entry.getValue());
			CompoundTag tag = new CompoundTag();
			tag.putString("id", quest.id);
			tag.putInt("number", quest.number);
			tag.putString("stage", entry.getValue());
			tag.put("recap", Recap.known(session, quest.id));

			if (stage != null) {
				tag.putString("goal", stage.text());
				state.putString("tracked", quest.id);
			}

			quests.add(tag);
		}

		state.put("quests", quests);
		state.put("story", Recap.known(session, "story"));
		state.put("open", Recap.known(session, "open"));
	}

	/** Looks everything through and prints what is told at these points ({@code m3.search;m6.lamp c2.lamp.lit}). */
	public static int run(String points) throws IOException {
		Path root = Path.of(System.getProperty("preview.root", "."));
		OfflineScript.read(root);
		StringBuilder script = new StringBuilder();

		try (Stream<Path> files = Files.list(root.resolve("src/main/resources/assets/sabercraft/voyage"))) {
			for (Path file : files.filter(path -> path.toString().endsWith(".txt")).toList()) {
				script.append(Files.readString(file)).append('\n');
			}
		}

		List<String> problems = problems(script.toString());
		problems.forEach(problem -> System.out.println("STORY " + problem));

		for (String point : points.split(";")) {
			String[] words = point.strip().split(" ");
			System.out.println(told(words[0], Arrays.copyOfRange(words, 1, words.length)));
		}

		System.out.println("STORY: " + problems.size() + " problems");
		return problems.size();
	}

	/** Every stage a condition of the script names has to be there; every mission has to have its summary when it is over. */
	public static List<String> problems(String script) {
		List<String> problems = new ArrayList<>();
		Matcher found = STAGE.matcher(script);

		while (found.find()) {
			Quest quest = Quests.get(found.group(1));

			if (quest == null || quest.get(found.group(2)) == null) {
				problems.add("no stage " + found.group());
			}
		}

		for (int i = 1; i <= 10; i++) {
			if (Recap.known(at("m" + (i + 1 > 10 ? 11 : i + 1)), "m" + i).size() < 2) {
				problems.add("no summary of mission " + i);
			}
		}

		return problems;
	}

	/** What is told at that point, in German. */
	public static String told(String stage, String... flags) {
		VoyageSession session = at(stage, flags);
		StringBuilder out = new StringBuilder("== " + stage + " " + String.join(" ", flags) + "\n");
		List<String> parts = new ArrayList<>(List.of("story", "open"));
		parts.addAll(1, session.progress.quests.keySet());

		for (String part : parts) {
			out.append("-- ").append(part).append('\n');

			for (Tag line : Recap.known(session, part)) {
				out.append("   ").append(Script.texts(true).get(Script.PREFIX + line.asString().orElse(""))).append('\n');
			}
		}

		return out.toString();
	}
}
