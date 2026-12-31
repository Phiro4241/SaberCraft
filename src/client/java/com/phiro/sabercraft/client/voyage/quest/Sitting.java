package com.phiro.sabercraft.client.voyage.quest;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.vehicle.Seat;
import com.phiro.sabercraft.voyage.quest.Sit;

/**
 * Phase 34: the player sits on something (see {@link Sit}): the eye is lower, one can look round but
 * not walk, and from outside one sees them sitting.
 */
public final class Sitting implements Seat.Holder {
	private static final Sitting HELD = new Sitting();
	/** The eye over what one sits on. */
	private static final double EYE = 0.98;
	private static final float SETTLE = 7.0F;

	private float yaw;
	private int gesture;
	private float down;
	private float downBefore;

	private Sitting() {
	}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(HELD::tick);
	}

	private void tick(Minecraft client) {
		boolean here = client.player != null && VoyageClient.active();
		int told = here ? VoyageClient.count(Sit.COUNT) : 0;
		this.gesture = here && told == 0 ? VoyageClient.count(Sit.GESTURE) : 0;

		if (this.gesture >= Sit.FISTS) {
			// (Those are the business of FilmPose.)
			this.gesture = 0;
		}

		if (this.gesture != 0) {
			this.yaw = client.player.getYRot();

			if (Seat.holder() == null) {
				Seat.take(this);
			}

			return;
		}

		if (told == 0) {
			Seat.leave(this);
			this.down = 0.0F;
			this.downBefore = 0.0F;
			return;
		}

		if (Seat.holder() == null) {
			Seat.take(this);
		}

		this.yaw = told - 1000.0F;
		this.downBefore = this.down;
		this.down = Math.min(1.0F, this.down + 1.0F / SETTLE);
	}

	@Override
	public void move(LocalPlayer player) {
		player.setDeltaMovement(Vec3.ZERO);
	}

	@Override
	public Seat.@Nullable View view(float partial) {
		LocalPlayer player = Minecraft.getInstance().player;

		if (player == null || this.gesture != 0) {
			return null;
		}

		float t = this.downBefore + (this.down - this.downBefore) * partial;
		t = t * t * (3.0F - 2.0F * t);
		double eye = player.getEyeHeight() + (EYE * player.getScale() - player.getEyeHeight()) * t;
		return new Seat.View(player.getPosition(partial).add(0.0, eye, 0.0), player.getViewYRot(partial), player.getViewXRot(partial), 0.0F, false);
	}

	@Override
	public boolean bare() {
		return false;
	}

	@Override
	public float @Nullable [] posture(float partial) {
		return new float[] {0.0F, 0.0F, this.yaw, this.gesture == 0 ? 5.0F : 2.0F + this.gesture, 0.0F};
	}
}
