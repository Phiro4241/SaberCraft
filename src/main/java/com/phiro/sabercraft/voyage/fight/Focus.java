package com.phiro.sabercraft.voyage.fight;

import net.minecraft.nbt.CompoundTag;

import com.phiro.sabercraft.voyage.Lessons;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: the Focus of the first chapter: it fills while fighting (faster when parrying); when it
 * is full, everyone else has only half their time for a few seconds. Learnt further
 * ({@code up.focus2}) it holds a second charge.
 */
public final class Focus {
	private static final int TICKS = 80;
	private static final float A_TICK = 0.0022F;

	private Focus() {
	}

	static float most(VoyageSession s) {
		return s.has("up.focus2") ? 2.0F : 1.0F;
	}

	/** The focus key. */
	public static void use(VoyageSession s) {
		FightData d = FightData.of(s);

		if (d.focusTicks > 0 || s.filming() || s.talking()) {
			return;
		}

		if (d.focus < 1.0F || !s.threatened() || s.has("tmp.silence")) {
			s.sound("voyage.force_fail", null, 0.6F, 1.0F);
			return;
		}

		d.focus -= 1.0F;
		d.focusTicks = TICKS;
		Lessons.known(s, "focus");
		s.sound("story.focus_in", null, 1.0F, 1.0F);
		CompoundTag tag = new CompoundTag();
		tag.putInt("ticks", TICKS);
		s.cue("focus", tag);
	}

	static void tick(VoyageSession s) {
		FightData d = FightData.of(s);
		d.fought = s.threatened() ? d.fought + 1 : 0;

		// (Each told once, in the middle of a fight that has gone on for a while.)
		if (d.fought > 180 && d.focus >= 1.0F && !s.has("seen.focus") && !s.has("tmp.silence")) {
			Lessons.teach(s, "focus");
		}

		if (Blow.guardTicks(s) > 12) {
			Lessons.known(s, "guard");
		} else if (d.fought > 50) {
			Lessons.teach(s, "guard");
		}

		if (d.focusTicks > 0) {
			if (--d.focusTicks == 0) {
				s.sound("story.focus_out", null, 1.0F, 1.0F);
			}
		} else if (d.focus < most(s)) {
			d.focus = Math.min(most(s), d.focus + (s.threatened() ? A_TICK : A_TICK * 0.35F));
		}
	}
}
