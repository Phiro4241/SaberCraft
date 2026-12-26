package com.phiro.sabercraft.voyage.quest.m8;

import java.util.ArrayList;
import java.util.List;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Quest;

/** Phase 34: the night in its order, from the lamp on the quay at dusk to the same lamp after midnight. */
public final class Tide {
	private Tide() {
	}

	public static void stages(Quest quest) {
		Speech.stages(quest);
		QuayFront.stages(quest);
		GateFront.stages(quest);
		Darkness.stages(quest);
		TowerFront.stages(quest);
		OnTheRope.stages(quest);
		Seat.stages(quest);
		LastBell.stages(quest);
		Taken.stages(quest);
		Heads.stages(quest);
	}

	public static List<Film> films() {
		List<Film> all = new ArrayList<>(Seat.films());
		all.add(Speech.film());
		all.add(Darkness.film());
		all.add(LastBell.both());
		all.add(LastBell.alone());
		all.add(Taken.comes());
		all.add(Taken.goesChild());
		all.add(Taken.goesWoman());
		return all;
	}
}
