package com.phiro.sabercraft.client.voyage.fight;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.combat.ThirdPersonPose;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.voyage.quest.Sit;

/** Phase 34: what the player's body does in a film with bare hands ({@link Sit#gesture} from {@link Sit#FISTS} on): fists up, a blow, thrown back. */
public final class FilmPose {
	private static int told;
	private static int before;
	private static int age;

	private FilmPose() {
	}

	static void tick(Minecraft client) {
		int now = client.player != null && VoyageClient.active() && VoyageClient.count(Sit.COUNT) == 0 ? VoyageClient.count(Sit.GESTURE) : 0;
		now = now >= Sit.FISTS ? now : 0;

		if (now != told) {
			before = told;
			told = now;
			age = 0;
		} else {
			age++;
		}
	}

	/** The pose of this frame, or {@code null}: as ever. */
	public static @Nullable ThirdPersonPose now(float partial) {
		if (told == 0) {
			return null;
		}

		float t = age + partial;
		ThirdPersonPose from = before == 0 ? ThirdPersonPose.rest() : fists(t + 40.0F);
		return switch (told) {
			case Sit.PUNCH -> punch(t);
			case Sit.THROWN -> from.lerpTo(thrown(t), ease(t / 4.0F));
			default -> from.lerpTo(fists(t), ease(t / 7.0F));
		};
	}

	private static float ease(float t) {
		t = Mth.clamp(t, 0.0F, 1.0F);
		return t * t * (3.0F - 2.0F * t);
	}

	/** Both fists before the chin, one foot ahead, never quite still. */
	private static ThirdPersonPose fists(float t) {
		ThirdPersonPose pose = ThirdPersonPose.rest();
		float sway = Mth.sin(t * 0.22F);
		HeldBlades.set(pose.mainArm, -92.0F + sway * 3.0F, -26.0F, 0.0F);
		HeldBlades.set(pose.offArm, -106.0F - sway * 3.0F, 28.0F, 0.0F);
		pose.offArmWeight = 1.0F;
		pose.body[0] = 3.0F;
		pose.body[1] = 14.0F;
		HeldBlades.set(pose.mainLeg, 20.0F, 0.0F, 6.0F);
		HeldBlades.set(pose.offLeg, -20.0F, 0.0F, -5.0F);
		pose.legWeight = 1.0F;
		pose.lean = 5.0F + sway;
		pose.crouch = 0.04F + 0.012F * sway;
		return pose;
	}

	/** Drawn back, straight out from the shoulder with the whole body behind it, and the fists up again. */
	private static ThirdPersonPose punch(float t) {
		ThirdPersonPose back = fists(t + 40.0F);
		HeldBlades.set(back.mainArm, -58.0F, 24.0F, 0.0F);
		back.body[1] = 34.0F;
		back.lean = 1.0F;
		ThirdPersonPose out = fists(t + 40.0F);
		HeldBlades.set(out.mainArm, -112.0F, 10.0F, 0.0F);
		HeldBlades.set(out.offArm, -70.0F, 40.0F, 0.0F);
		out.body[1] = -34.0F;
		out.lean = 15.0F;
		HeldBlades.set(out.mainLeg, 30.0F, 0.0F, 6.0F);
		HeldBlades.set(out.offLeg, -30.0F, 0.0F, -5.0F);

		if (t < Sit.PUNCH_LANDS) {
			float draw = Sit.PUNCH_LANDS - 3.0F;
			return t < draw ? fists(t + 40.0F).lerpTo(back, ease(t / draw)) : back.lerpTo(out, (t - draw) / 3.0F);
		}

		return out.lerpTo(fists(t + 40.0F), ease((t - Sit.PUNCH_LANDS - 9.0F) / 10.0F));
	}

	/** The arms fly out, the feet lose the floor. */
	private static ThirdPersonPose thrown(float t) {
		ThirdPersonPose pose = ThirdPersonPose.rest();
		HeldBlades.set(pose.mainArm, -70.0F, 30.0F, 40.0F);
		HeldBlades.set(pose.offArm, -64.0F, -30.0F, -44.0F);
		pose.offArmWeight = 1.0F;
		HeldBlades.set(pose.mainLeg, -44.0F, 0.0F, 8.0F);
		HeldBlades.set(pose.offLeg, -26.0F, 0.0F, -8.0F);
		pose.legWeight = 1.0F;
		pose.lean = -24.0F;
		return pose;
	}
}
