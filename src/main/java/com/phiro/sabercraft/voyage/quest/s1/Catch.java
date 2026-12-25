package com.phiro.sabercraft.voyage.quest.s1;

import com.phiro.sabercraft.voyage.Quest;

/** Phase 34: everything of that night, in its order. */
public final class Catch {
	private Catch() {
	}

	public static void stages(Quest quest) {
		Shore.before(quest);
		Night.stages(quest);
		Tow.stages(quest);
		Bank.stages(quest);
		Shore.after(quest);
	}
}
