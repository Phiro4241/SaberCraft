package com.phiro.sabercraft.voyage;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/** Phase 34: all quests of the second chapter by their name, the main missions in their order. */
public final class Quests {
	private static final Map<String, Quest> ALL = new LinkedHashMap<>();

	private Quests() {
	}

	static {
		com.phiro.sabercraft.voyage.quest.QuestList.all().forEach(Quests::add);

		if (!main().stream().map(quest -> quest.id).toList().equals(Missions.MAIN)) {
			throw new IllegalStateException("The main missions are not those of Missions");
		}
	}

	private static void add(Quest quest) {
		if (ALL.put(quest.id, quest) != null) {
			throw new IllegalArgumentException("Quest twice: " + quest.id);
		}
	}

	/** For the tests: a quest more. */
	public static void addForTest(Quest quest) {
		ALL.put(quest.id, quest);
	}

	public static @Nullable Quest get(String id) {
		return ALL.get(id);
	}

	public static Collection<Quest> all() {
		return ALL.values();
	}

	/** The main missions in their order. */
	public static List<Quest> main() {
		return ALL.values().stream().filter(Quest::main).sorted(java.util.Comparator.comparingInt(quest -> quest.number)).toList();
	}
}
