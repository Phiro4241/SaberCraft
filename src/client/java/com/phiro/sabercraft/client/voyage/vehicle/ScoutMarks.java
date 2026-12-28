package com.phiro.sabercraft.client.voyage.vehicle;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageHud;
import com.phiro.sabercraft.client.voyage.ui.Ink;
import com.phiro.sabercraft.client.voyage.ui.Sheet;
import com.phiro.sabercraft.voyage.quest.m4.Scout;

/**
 * Phase 34: what was found out about the fort through the glass, marked where it is of use now ({@link Scout#MARKS}): the same small
 * green mark as in the glass, with its name for whoever looks that way.
 */
public final class ScoutMarks {
	private static final double FAR = 90.0;
	private static final double CLOSE = 2.4;
	/** The floor between the yard and the vaults. */
	private static final double UNDER = 104.5;

	private ScoutMarks() {
	}

	/** At which stage of that mission one is, or empty. */
	private static String stage() {
		ListTag quests = VoyageClient.state().getListOrEmpty("quests");

		for (int i = 0; i < quests.size(); i++) {
			CompoundTag quest = quests.getCompoundOrEmpty(i);

			if (quest.getStringOr("id", "").equals("m4")) {
				return quest.getStringOr("stage", "");
			}
		}

		return "";
	}

	public static void draw(Ink ink, Minecraft client, int width, int height, float partial) {
		String stage = stage();

		if (stage.isEmpty() || !VoyageClient.state().getStringOr("place", "").equals("osmara")) {
			return;
		}

		Vec3 eye = client.player.getEyePosition(partial);
		Scout.Mark named = null;
		float[] place = null;
		float least = 1.0F;
		double far = 0.0;

		for (Scout.Mark mark : Scout.MARKS) {
			Vec3 there = mark.stages().contains(stage) ? where(mark) : null;

			// (Under the yard nothing of what is above helps anybody.)
			if (there != null && mark.stages().contains("cells") && eye.y < UNDER && there.y > UNDER) {
				continue;
			}

			double distance = there == null ? 0.0 : there.distanceTo(eye);
			float[] on = there == null || distance > FAR || distance < CLOSE ? null : VoyageHud.project(client, there, width, height);

			if (on == null || on[0] < 8.0F || on[0] > width - 8.0F || on[1] < 8.0F || on[1] > height - 46.0F) {
				continue;
			}

			// Strong where one looks, faint at the rim of the view.
			float off = (float) Math.hypot((on[0] - width / 2.0F) / (width * 0.30F), (on[1] - height / 2.0F) / (height * 0.36F));
			float strong = near(distance) * (0.45F + 0.5F * Mth.clamp(1.6F - off, 0.0F, 1.0F));
			ink.glow(on[0], on[1], 7.0F, Ink.tone(Sheet.GOOD, 0.22F * strong));
			ink.diamond(on[0], on[1], 4.0F, Ink.tone(0x04141A, 0.7F * strong));
			ink.diamond(on[0], on[1], 2.8F, Ink.tone(Sheet.GOOD, strong));

			if (off < least) {
				named = mark;
				place = on;
				least = off;
				far = distance;
			}
		}

		// Only the one nearest to where one looks says what it is: several names would lie over each other.
		if (named != null) {
			float strong = near(far) * Mth.clamp((1.0F - least) * 3.0F, 0.0F, 1.0F);
			String words = VoyageClient.text("mark.m4." + named.name()).getString() + "  " + Math.round(far) + " m";
			float w = ink.width(words, Sheet.SMALL) / 2.0F + 3.0F;
			ink.glass(place[0] - w, place[1] + 6.0F, place[0] + w, place[1] + 16.0F, 2.0F, Ink.tone(0x04141A, 0.55F * strong), Ink.tone(0x04141A, 0.55F * strong));
			ink.middle(words, place[0], place[1] + 7.5F, Ink.tone(Sheet.GOOD, strong), Sheet.SMALL);
		}
	}

	private static float near(double distance) {
		return Mth.clamp((float) (distance - CLOSE) / 2.0F, 0.0F, 1.0F);
	}

	/** Where a mark is in the world, or null: not known, or of no use any more, or nobody there. */
	private static @Nullable Vec3 where(Scout.Mark mark) {
		if (!mark.needs().isEmpty() && !VoyageClient.has(mark.needs()) || !mark.done().isEmpty() && VoyageClient.has(mark.done())) {
			return null;
		}

		Vec3 at = mark.at();

		if (mark.who() != null) {
			ActorView actor = ActorScene.actor(mark.who());

			if (actor == null || !actor.shows()) {
				return null;
			}

			at = new Vec3(actor.x, actor.y + 2.3, actor.z);
		}

		return at.add(Vec3.atLowerCornerOf(ActorScene.origin()));
	}
}
