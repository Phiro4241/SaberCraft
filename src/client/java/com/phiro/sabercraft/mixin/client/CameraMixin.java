package com.phiro.sabercraft.mixin.client;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.ship.CockpitView;
import com.phiro.sabercraft.client.ship.ShipClient;

/**
 * Phase 13: the camera behind a starship may be further away than the game's camera distance
 * attribute allows (at most 32 blocks). The Star Destroyer is about 80 blocks long, so the camera
 * of its pilot is moved back to see the whole ship. Blocks still pull the camera in as usual.
 *
 * <p>Phase 14: in the first-person view a pilot's camera sits in the cockpit of the ship, pitched
 * and banked with it (see {@link CockpitView}). Only the camera of this client changes.
 *
 * <p>Phase 20: during a story film the camera follows the film's shots instead.
 *
 * <p>Phase 23: in a story fight the view closes in a little for a clash and while the blades are
 * locked (scaled by the game's FOV effects setting).
 */
@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	private @org.jspecify.annotations.Nullable Entity entity;
	@Shadow
	private boolean detached;
	@Shadow
	private float xRot;
	@Shadow
	private float yRot;
	@Shadow
	@Final
	private Quaternionf rotation;
	@Shadow
	@Final
	private Vector3f forwards;
	@Shadow
	@Final
	private Vector3f up;
	@Shadow
	@Final
	private Vector3f left;

	@Shadow
	protected abstract void setRotation(float yRot, float xRot);

	@Shadow
	protected abstract void setPosition(Vec3 position);

	/** Phase 34: in space one sees ships that are thousands of blocks long, or off. */
	@com.llamalad7.mixinextras.injector.ModifyExpressionValue(method = "update", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F"))
	private float sabercraft$farInSpace(float far) {
		return com.phiro.sabercraft.client.planet.OsmaraClient.space() ? Math.max(far, 7000.0F) : far;
	}

	@Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
	private void sabercraft$storyZoom(float partialTicks, CallbackInfoReturnable<Float> cir) {
		// Phase 34: a film of the second chapter closes in or opens as it was written, whatever the setting.
		float film = com.phiro.sabercraft.client.voyage.FilmPlayer.fov(partialTicks);

		if (film != 1.0F) {
			cir.setReturnValue(cir.getReturnValueF() * film);
			return;
		}

		float scale = com.phiro.sabercraft.client.story.StoryClient.fovScale(partialTicks) * com.phiro.sabercraft.client.voyage.TalkScreen.fov(partialTicks)
				* com.phiro.sabercraft.client.voyage.vehicle.Seat.fov(partialTicks);

		if (scale != 1.0F) {
			float effect = net.minecraft.client.Minecraft.getInstance().options.fovEffectScale().get().floatValue();
			cir.setReturnValue(cir.getReturnValueF() * (1.0F + (scale - 1.0F) * effect));
		}
	}

	@ModifyArg(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"))
	private float sabercraft$shipCamera(float distance) {
		return ShipClient.cameraDistance(this.entity, distance);
	}

	@Inject(method = "alignWithEntity", at = @At("TAIL"))
	private void sabercraft$cockpit(float partialTicks, CallbackInfo ci) {
		// Phase 20: a story film moves the camera along its shots.
		com.phiro.sabercraft.client.interior.ArrivalFilm.Shot film = com.phiro.sabercraft.client.story.StoryCinema.camera(partialTicks);

		if (film != null) {
			this.setRotation(film.yaw(), film.pitch());
			this.setPosition(film.position());

			// Phase 21: a film where the story is shows the player from outside (Phase 25: not
			// while the camera is right at their eyes, gliding out of them or back in: one would
			// see the inside of their head).
			if (com.phiro.sabercraft.client.story.StoryCinema.inWorld()
					&& !com.phiro.sabercraft.client.story.StoryCinema.atEyes(film.position(), this.entity, partialTicks)) {
				this.detached = true;
			}

			return;
		}

		// Phase 34: a film of the second chapter.
		com.phiro.sabercraft.client.interior.ArrivalFilm.Shot shot = com.phiro.sabercraft.client.voyage.FilmPlayer.camera(partialTicks);

		if (shot != null) {
			this.setRotation(shot.yaw(), shot.pitch());
			this.setPosition(shot.position());
			this.detached = com.phiro.sabercraft.client.voyage.FilmPlayer.outside(partialTicks) && !com.phiro.sabercraft.client.voyage.FilmPlayer.withoutPlayer();
			return;
		}

		// Phase 34: whoever sits in something (a speeder, a fighter) sees as that has it.
		com.phiro.sabercraft.client.voyage.vehicle.Seat.View seat = com.phiro.sabercraft.client.voyage.vehicle.Seat.view(partialTicks);

		if (seat != null) {
			float[] thrown = com.phiro.sabercraft.client.voyage.VoyageEffects.shaking(partialTicks);
			this.setRotation(seat.yaw() + thrown[0], Math.clamp(seat.pitch() + thrown[1], -90.0F, 90.0F));
			this.sabercraft$lean(seat.roll() + thrown[2]);
			this.setPosition(seat.at());
			this.detached = seat.outside();
			return;
		}

		float[] shaking = com.phiro.sabercraft.client.voyage.VoyageEffects.shaking(partialTicks);

		if (shaking[0] != 0.0F || shaking[1] != 0.0F) {
			this.setRotation(this.yRot + shaking[0], this.xRot + shaking[1]);
		}

		if (this.detached) {
			return;
		}

		// Phase 34: who sits on an edge has their eyes lower.
		if (com.phiro.sabercraft.client.voyage.vehicle.Seat.sits() && this.entity == net.minecraft.client.Minecraft.getInstance().player) {
			this.setPosition(this.entity.getEyePosition(partialTicks).subtract(0.0, com.phiro.sabercraft.client.voyage.vehicle.RiderPose.LOW, 0.0));
			return;
		}

		CockpitView.Pose pose = CockpitView.pose(this.entity, partialTicks);

		if (pose == null) {
			// Phase 34: whoever climbs hangs at arm's length before the rungs, and moves with every pull.
			com.phiro.sabercraft.client.voyage.climb.ClimbPose climb = com.phiro.sabercraft.client.voyage.climb.Climbing.pose(this.entity, partialTicks);

			if (climb != null) {
				boolean moves = net.minecraft.client.Minecraft.getInstance().options.bobView().get();
				Vec3 at = ((net.minecraft.client.Camera) (Object) this).position();

				if (moves) {
					this.sabercraft$lean(climb.viewLean);
				}

				this.setPosition(at.add(moves ? new Vec3(climb.view.x, climb.viewUp, climb.view.z) : climb.calm));
				return;
			}

			// Phase 34: from somebody who stands right before one's eyes the view draws back a little while they talk, and sinks a little before who threatens.
			float back = com.phiro.sabercraft.client.voyage.TalkScreen.back(partialTicks);
			double under = com.phiro.sabercraft.client.voyage.TalkScreen.under(partialTicks);

			if ((back > 0.01F || under > 0.005) && this.entity == net.minecraft.client.Minecraft.getInstance().player) {
				this.setPosition(((net.minecraft.client.Camera) (Object) this).position().subtract(new Vec3(this.forwards).scale(back)).subtract(0.0, under, 0.0));
			}

			return;
		}

		this.setRotation(pose.yaw(), pose.pitch());

		this.sabercraft$lean(pose.roll());
		this.setPosition(pose.position());
	}

	/** Leans the view to its right by so many degrees. */
	@org.spongepowered.asm.mixin.Unique
	private void sabercraft$lean(float roll) {
		if (roll != 0.0F) {
			this.rotation.rotateZ((float) Math.toRadians(-roll));
			this.forwards.set(0.0F, 0.0F, -1.0F).rotate(this.rotation);
			this.up.set(0.0F, 1.0F, 0.0F).rotate(this.rotation);
			this.left.set(-1.0F, 0.0F, 0.0F).rotate(this.rotation);
		}
	}
}
