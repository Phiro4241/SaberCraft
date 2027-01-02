package com.phiro.sabercraft.voyage.fight;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: a moment of a fight told to the client, which shows, plays and shakes it (see the
 * client's {@code FightFx}): {@code hit hit_heavy glance parried clash blocked strained perfect
 * guard_break hurt dodged stagger ...}.
 */
public final class Fx {
	private Fx() {
	}

	public static void send(VoyageSession s, String what, Vec3 at, int value) {
		CompoundTag tag = new CompoundTag();
		tag.putString("what", what);
		tag.putInt("value", value);
		VoyageSession.put(tag, s.world(at));
		s.cue("strike", tag);
	}

	/** Something drawn for a while: a zone on the ground, a wave, a flying blade, a tracer. */
	public static void draw(VoyageSession s, String what, Vec3 from, Vec3 to, double size, int ticks, int colour) {
		CompoundTag tag = new CompoundTag();
		tag.putString("what", what);
		tag.putDouble("size", size);
		tag.putInt("ticks", ticks);
		tag.putInt("colour", colour);
		VoyageSession.put(tag, s.world(from));
		Vec3 end = s.world(to);
		tag.putDouble("tx", end.x);
		tag.putDouble("ty", end.y);
		tag.putDouble("tz", end.z);
		s.cue("draw", tag);
	}
}
