package com.phiro.sabercraft.client.voyage;

import net.minecraft.util.Util;

/** Phase 34: who says the line on the screen, and for how long: whoever has said it stops moving hands and lips and waits. */
final class Speech {
	private static int who;
	private static long until;

	private Speech() {
	}

	/** A line of the conversation begins: so many letters, said by that actor (0: by nobody who is here), and how long one hears them say it (ticks; 0: not at all). */
	static void begins(int actor, int letters, int spoken) {
		who = actor;
		until = Util.getMillis() + (spoken > 0 ? spoken * 50L + 100L : Math.max(1300L, 500L + letters * 55L));
	}

	static void ends() {
		who = 0;
	}

	/** Whether that one has said what there was to say. */
	static boolean said(int actor) {
		return who != 0 && who == actor && Util.getMillis() > until;
	}
}
