package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.quest.s2.Carving;
import com.phiro.sabercraft.voyage.quest.s2.Evening;
import com.phiro.sabercraft.voyage.quest.s2.Grave;
import com.phiro.sabercraft.voyage.quest.s2.GraveFilms;
import com.phiro.sabercraft.voyage.quest.s2.Leads;

/**
 * Phase 34: a side quest: the nameless grave. What stands on the board in the end is kept in
 * {@code s2.tam}, {@code s2.jorin} or {@code s2.none} (and shown by the overlays {@code names.carved.*}).
 */
public final class SideGrave {
	public static final String ID = "s2";

	private SideGrave() {
	}

	public static @Nullable Quest quest() {
		Hooks.on("s2.comes", Evening::comes);
		Quest quest = Quest.side(ID).reward(s -> {
			s.item("s2.board");
			s.resonance(2);
		});
		Grave.looks(quest);
		Leads.stages(quest);
		Grave.after(quest);
		Carving.stages(quest);
		Evening.stages(quest);
		return quest;
	}

	public static List<Film> films() {
		return GraveFilms.all();
	}
}
