package com.phiro.sabercraft.voyage.quest;

import java.util.ArrayList;
import java.util.List;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.quest.m8.Afternoon;
import com.phiro.sabercraft.voyage.quest.m8.Tide;

/** Phase 34: the eighth mission: an afternoon with too little light in it, a dusk, a night, and a count. */
public final class Mission8 {
	public static final String ID = Afternoon.ID;

	private Mission8() {
	}

	public static Quest quest() {
		Quest quest = Quest.main(8, ID).reward(s -> {
			s.give(120);
			s.resonance(3);
		});
		Afternoon.stages(quest);
		Tide.stages(quest);
		return quest;
	}

	public static List<Film> films() {
		return new ArrayList<>(Tide.films());
	}
}
