package com.phiro.sabercraft.client.voyage;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;

/**
 * Phase 34: the great silence ({@code cue "silence"}): for as long as it lasts nothing is heard at
 * all, not even one's own steps; the screen shows no bar and no word, the blade in the hand goes
 * out. Then everything goes on where it stopped, in the middle of its note.
 */
public final class VoyageSilence {
	private static int left;
	private static boolean toggled;

	private VoyageSilence() {
	}

	static void init() {
		VoyageClient.on("silence", tag -> begin(tag.getIntOr("ticks", 60)));
	}

	/** Whether it is quiet now. */
	public static boolean on() {
		return left > 0;
	}

	/** Whether the blade in that hand is out because of it. */
	public static boolean quenches(LivingEntity entity, InteractionHand hand) {
		return (left > 0 || com.phiro.sabercraft.client.voyage.fight.HeldBlades.dead()) && entity == Minecraft.getInstance().player;
	}

	private static void begin(int ticks) {
		Minecraft client = Minecraft.getInstance();

		if (left <= 0 && !FilmPlayer.running() && !client.gui.hud.isHidden()) {
			client.gui.hud.toggle();
			toggled = true;
		}

		left = Math.max(1, ticks);
		client.getSoundManager().pauseAllExcept();
	}

	static void tick(Minecraft client) {
		if (left <= 0 || client.isPaused()) {
			return;
		}

		if (--left <= 0) {
			end(client);
		} else {
			// (Whatever began since: steps, a door somewhere.)
			client.getSoundManager().pauseAllExcept();
		}
	}

	static void clear() {
		if (left > 0) {
			left = 0;
			end(Minecraft.getInstance());
		}
	}

	private static void end(Minecraft client) {
		if (toggled && client.gui.hud.isHidden()) {
			client.gui.hud.toggle();
		}

		toggled = false;
		client.getSoundManager().resume();
	}
}
