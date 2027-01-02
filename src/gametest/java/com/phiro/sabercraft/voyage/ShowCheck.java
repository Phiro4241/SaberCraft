package com.phiro.sabercraft.voyage;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import com.phiro.sabercraft.client.voyage.figure.PoseCheck;
import com.phiro.sabercraft.planet.OsmaraMap;

/** Development tool, Phase 34: whether what the scripts tell people to do can be done: every gesture, thing and place in it is known. */
public final class ShowCheck {
	private static final Set<String> WAYS = Set.of("you", "down", "hands", "belt", "up", "front", "left", "right", "aside", "past", "behind", "away", "north", "east", "south", "west", "other");

	private ShowCheck() {
	}

	public static int run() throws java.io.IOException {
		OfflineScript.read(Path.of(System.getProperty("preview.root", ".")));
		OsmaraMap.get().buildAll();
		Set<String> people = new TreeSet<>(People.all().keySet());

		for (Script.Talk talk : Script.talks().values()) {
			for (Script.Step step : talk.steps()) {
				if (step instanceof Script.Say say) {
					people.add(say.speaker());
				}
			}
		}

		List<String> bad = new ArrayList<>();
		int all = 0;
		int told = 0;
		int scenes = 0;

		for (Script.Talk talk : Script.talks().values()) {
			for (Script.Step step : talk.steps()) {
				List<Script.Command> commands = step instanceof Script.Say say ? say.commands() : step instanceof Script.Do now ? now.commands() : List.of();
				boolean scene = step instanceof Script.Say say && say.voice() == Script.Voice.SCENE;
				scenes += scene ? 1 : 0;
				boolean does = false;

				for (Script.Command command : commands) {
					does |= command.word().equals("act") || command.word().equals("walk");

					if (!command.word().equals("does")) {
						continue;
					}

					all++;
					does = true;
					String who = command.arg(0);
					String what = command.rest().substring(who.length()).trim();
					String faults = Show.faults(what);

					if (!faults.isEmpty()) {
						bad.add(talk.id() + ": nobody can " + faults);
						continue;
					}

					// (name.*: all of a group a quest has cast.)
					if (!people.contains(who) && !who.endsWith(".*")) {
						bad.add(talk.id() + ": who is " + who);
					}

					for (String thing : Show.things(what)) {
						if (!PoseCheck.knows(thing)) {
							bad.add(talk.id() + ": no thing " + thing);
						}
					}

					for (String to : Show.targets(what)) {
						if (!WAYS.contains(to) && !people.contains(to) && !to.matches("-?[\\d.]+/-?[\\d.]+/-?[\\d.]+") && !Where.known(to)) {
							bad.add(talk.id() + ": no place " + to);
						}
					}
				}

				told += scene && does ? 1 : 0;
			}
		}

		bad.forEach(System.out::println);
		System.out.println(all + " times somebody does something, in " + told + " of " + scenes + " lines that tell of it; " + bad.size() + " faults");
		return bad.isEmpty() ? 0 : 1;
	}
}
