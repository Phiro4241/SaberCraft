package com.phiro.sabercraft.voyage;

import java.util.function.Consumer;

/**
 * Phase 34: somebody at the other end of the line who notices that it does not go on, and says something useful: first in general,
 * later exactly. As soon as something has come of it, they are quiet again.
 */
public final class Help {
	private String about = "";
	private int idle;
	private int level;

	private Help() {
	}

	/** How many lines were said since the last step forward (0: they are on their own yet). */
	public static int level(VoyageSession s, String step) {
		Help help = s.data(Help.class, Help::new);
		return help.about.equals(step) ? help.level : 0;
	}

	/**
	 * Every tick of a stage.
	 *
	 * @param step     how far the player is: as soon as that changes, the waiting begins again
	 * @param patience ticks until the first line, and again until each further one (the last is repeated, more and more rarely)
	 * @param lines    what is said, from vague to exact; none: there is nothing to say at this step
	 */
	public static void on(VoyageSession s, String step, int patience, String who, String... lines) {
		waits(s, step, patience, key -> s.radio(who, key), lines);
	}

	/** The same where no radio reaches: it comes to their own mind. */
	public static void think(VoyageSession s, String step, int patience, String... lines) {
		waits(s, step, patience, key -> Finds.say(s, key), lines);
	}

	private static void waits(VoyageSession s, String step, int patience, Consumer<String> says, String... lines) {
		Help help = s.data(Help.class, Help::new);

		if (!help.about.equals(step)) {
			help.about = step;
			help.idle = 0;
			help.level = 0;
		}

		if (lines.length == 0 || s.talking() || s.filming() || Fights.seen(s) > 0.6F) {
			return;
		}

		if (++help.idle >= patience * (1 + Math.max(0, help.level - lines.length + 1))) {
			help.idle = 0;
			says.accept(lines[Math.min(help.level, lines.length - 1)]);
			help.level++;
		}
	}
}
