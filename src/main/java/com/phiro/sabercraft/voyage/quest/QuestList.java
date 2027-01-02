package com.phiro.sabercraft.voyage.quest;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import com.phiro.sabercraft.voyage.Quest;

/** Phase 34: the quests of the second chapter, one class each. */
public final class QuestList {
	private QuestList() {
	}

	public static List<Quest> all() {
		return Stream.of(
				Mission1.quest(),
				Mission2.quest(),
				Mission3.quest(),
				Mission4.quest(),
				Mission5.quest(),
				Mission6.quest(),
				Mission7.quest(),
				Mission8.quest(),
				Mission9.quest(),
				Mission10.quest(),
				SideCatch.quest(),
				SideGrave.quest(),
				SideDroids.quest(),
				SideRush.quest(),
				SideGauge.quest(),
				SideBounties.quest())
				.filter(Objects::nonNull).toList();
	}
}
