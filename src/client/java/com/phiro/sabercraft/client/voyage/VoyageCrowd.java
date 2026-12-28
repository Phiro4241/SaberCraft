package com.phiro.sabercraft.client.voyage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Phase 34: who is about where the ear is, so that a room sounds as full as it is: the murmur of a
 * bar needs people in it, a laugh or a glass comes from one of them, and all of them keep it down
 * while somebody speaks to the player.
 */
final class VoyageCrowd {
	/** Where people sit together and drink. */
	static final String[] BARS = {"in.cantina", "in.mist.tavern", "in.quay.club", "in.fort.mess"};
	/** So many have to be there before it is more than single voices, and so many make it full. */
	private static final int FEW = 3;
	private static final int FULL = 13;
	/** What is left of the voices while somebody speaks. */
	private static final float UNDER = 0.42F;

	private static final List<ActorView> BAR = new ArrayList<>();
	private static final List<ActorView> OUT = new ArrayList<>();
	private static final List<ActorView> CHILDREN = new ArrayList<>();
	/** 0 to 1: how full the nearest bar is, by its voices. */
	private static float full;
	/** 0: nobody speaks to the player, 1: somebody does. */
	private static float speech;

	private VoyageCrowd() {
	}

	static void clear() {
		BAR.clear();
		OUT.clear();
		CHILDREN.clear();
		full = 0.0F;
		speech = 0.0F;
	}

	/** Once a tick. */
	static void tick(Minecraft client, Vec3 ear, long time) {
		boolean speaks = client.gui.screen() instanceof TalkScreen || VoyageHud.speaking();
		speech = Mth.approach(speech, speaks ? 1.0F : 0.0F, speaks ? 0.07F : 0.03F);

		if (time % 10 != 0) {
			return;
		}

		BAR.clear();
		OUT.clear();
		CHILDREN.clear();

		for (ActorView actor : ActorScene.actors()) {
			// (No droid, no animal.)
			if (actor.def.height() * actor.def.scale() < 0.9F || actor.def.radius() > 0.5F) {
				continue;
			}

			Vec3 at = new Vec3(actor.x, actor.y + 0.5, actor.z);

			if (at.distanceToSqr(ear) > 3600.0) {
				continue;
			}

			boolean bar = false;

			for (String name : BARS) {
				bar |= VoyagePlaces.in(at, name);
			}

			if (bar) {
				BAR.add(actor);
			} else if (actor.model.equals("child") || actor.model.equals("pip")) {
				CHILDREN.add(actor);
			} else if (!VoyagePlaces.indoors(at)) {
				OUT.add(actor);
			}
		}

		// (The story wants it silent: nobody says a word.)
		float now = VoyageSounds.piece().equals("none") ? 0.0F : Mth.clamp((BAR.size() - FEW) / (float) (FULL - FEW), 0.0F, 1.0F);
		full = Mth.approach(full, (float) Math.sqrt(now), 0.12F);
	}

	/** How full the bar is by its voices. */
	static float full() {
		return full;
	}

	/** Whether there is anybody in it who might lift a glass. */
	static float there() {
		return VoyageSounds.piece().equals("none") ? 0.0F : Math.min(1.0F, BAR.size() / 6.0F);
	}

	/** How loud other voices are now: less while somebody speaks to the player. */
	static float voices() {
		return 1.0F - (1.0F - UNDER) * speech;
	}

	/** Whether nobody ought to cut in with a word of their own. */
	static boolean hushed() {
		return speech > 0.25F;
	}

	/** Somebody in the bar, at the height of the hands. */
	static @Nullable Vec3 drinker(RandomSource random) {
		return one(BAR, random, 1.0);
	}

	/** Somebody out in the street. */
	static @Nullable Vec3 passer(RandomSource random) {
		return one(OUT, random, 1.5);
	}

	static @Nullable Vec3 child(RandomSource random) {
		return one(CHILDREN, random, 1.1);
	}

	private static @Nullable Vec3 one(List<ActorView> all, RandomSource random, double up) {
		if (all.isEmpty()) {
			return null;
		}

		ActorView actor = all.get(random.nextInt(all.size()));
		return new Vec3(actor.x, actor.y + up, actor.z);
	}

	/** For the tests. */
	static String describe() {
		return "bar " + BAR.size() + " (" + Math.round(full * 100.0F) + "), out " + OUT.size() + ", children " + CHILDREN.size() + ", under speech " + Math.round(speech * 100.0F);
	}
}
