package com.phiro.sabercraft.voyage.quest.s3;

import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Quest;

/** Phase 34: the whole of it: a core, a memory, a core, a memory; the last one lay before everybody's eyes. */
public final class Droids {
	private Droids() {
	}

	public static void stages(Quest quest) {
		Droid.watch();
		Hooks.on("s3.reported", s -> s.asQuest("s3", () -> Count.reported(s)));
		Hooks.on("s3.puts", s -> s.asQuest("s3", () -> Dock.puts(s)));
		Hooks.on("s3.load", s -> s.asQuest("s3", () -> Dock.load(s)));
		Dock.first(quest);
		Cores.stage(quest, 1);
		Shift.stage(quest);
		Cores.stage(quest, 2);
		Tag.stage(quest);
		Cores.stage(quest, 3);
		Storm.stage(quest);
		Cores.stage(quest, 4);
		Count.stage(quest);
		Dock.crate(quest);
		Ramp.stage(quest);
		Dock.tell(quest);
		Dock.beat(quest);
	}
}
