package com.phiro.sabercraft.voyage.fight;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Script;
import com.phiro.sabercraft.voyage.VoyageSession;

/** Phase 34: the short calls of fighters ({@code == ~foe.<model>.<what>}, else {@code == ~foe.<what>}): not all at once. */
final class Voices {
	private Voices() {
	}

	/** Someone calls something; {@code gap}: nobody else called this for so long (0: only a moment). */
	static void say(VoyageSession s, Actor by, String what, int gap) {
		if (s.filming() || by.distance(s.pos()) > 26.0 || by.side == Actor.Side.WILD) {
			return;
		}

		String model = by.look.indexOf(':') < 0 ? by.look : by.look.substring(0, by.look.indexOf(':'));
		String own = "foe." + model + "." + what;
		String pool = Script.talk("~" + own) != null ? own : "foe." + what;

		if (Script.talk("~" + pool) == null || !s.every("tmp.voice." + what, Math.max(40, gap)) || !s.every("tmp.voices", 24)) {
			return;
		}

		s.call(by.key, pool);
	}
}
