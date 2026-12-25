package com.phiro.sabercraft.voyage.quest;

import java.util.ArrayList;
import java.util.List;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.quest.m10.Below;
import com.phiro.sabercraft.voyage.quest.m10.Crossing;
import com.phiro.sabercraft.voyage.quest.m10.Endings;
import com.phiro.sabercraft.voyage.quest.m10.Morning;
import com.phiro.sabercraft.voyage.quest.m10.Quay;
import com.phiro.sabercraft.voyage.quest.m10.Ring;
import com.phiro.sabercraft.voyage.quest.m10.RingFilms;

/** Phase 34: the tenth mission: a quay, a crossing, a ring of stones, three ways it can end, and a morning. */
public final class Mission10 {
	public static final String ID = "m10";

	private Mission10() {
	}

	public static Quest quest() {
		Quest quest = Quest.main(10, ID).reward(s -> {
			s.give(150);
			s.resonance(4);
		});
		Quay.stages(quest);
		Crossing.stages(quest);
		Below.stages(quest);
		Ring.stages(quest);
		Endings.stages(quest);
		Morning.stages(quest);
		return quest;
	}

	public static List<Film> films() {
		List<Film> all = new ArrayList<>(RingFilms.all());
		all.addAll(Endings.all());
		all.addAll(Morning.all());
		return all;
	}
}
