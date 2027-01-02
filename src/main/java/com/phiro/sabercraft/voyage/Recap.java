package com.phiro.sabercraft.voyage;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;

/**
 * Phase 34: what has happened so far, for the journal (the pools {@code ~recap.*} of the script): of
 * each quest, of the whole story, and the questions still open. A line is told as soon as its
 * condition holds, so nobody reads of anything they have not seen.
 */
public final class Recap {
	private Recap() {
	}

	/** The keys of the lines that hold by now, in their order ({@code of}: a quest, {@code story} or {@code open}). */
	public static ListTag known(VoyageSession session, String of) {
		Script.Talk talk = Script.talk("~recap." + of);
		ListTag lines = new ListTag();

		if (talk != null) {
			for (Script.Step step : talk.steps()) {
				if (step instanceof Script.Say say && say.when().test(session)) {
					lines.add(StringTag.valueOf(talk.id() + "." + say.number()));
				}
			}
		}

		return lines;
	}
}
