package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import com.phiro.sabercraft.voyage.Quest;

/** Phase 34: the quests of the second chapter, one class each. */
public final class QuestList {
	private QuestList() {
	}

	public static List<Quest> all() {
		return List.of(
				Mission1.quest());
	}
}
