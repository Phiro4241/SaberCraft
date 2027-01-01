package com.phiro.sabercraft.client.droid;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.world.phys.AABB;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.state.PigRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.ship.ShipClient;
import com.phiro.sabercraft.client.ship.ShipHulls;
import com.phiro.sabercraft.client.story.StoryCinema;
import com.phiro.sabercraft.client.voyage.ShipFolk;
import com.phiro.sabercraft.droid.DroidMarker;
import com.phiro.sabercraft.droid.DroidType;
import com.phiro.sabercraft.ship.ShipMarker;
import com.phiro.sabercraft.ship.ShipType;

/**
 * Draws the droids (Phase 11). On the network a droid is a pig marked as a droid (see
 * {@link DroidMarker}); this renderer replaces the pig renderer and draws those as their droid
 * figure ({@link ShipFolk}). Real pigs are drawn as before. Name tags (the droid's
 * name when looked at) work as for every named mob.
 *
 * <p>Starships (Phase 11, see {@link ShipMarker}) are drawn here too: turned, pitched and banked
 * like the ship flies, the S-foils opening off the ground (see {@link ShipClient}).
 */
public class DroidRenderer extends PigRenderer {
	public static final class State extends PigRenderState {
		@Nullable DroidType droid;
		/** Phase 22: a droid of the story with a look of its own ({@code r2v7}, {@code m31}), or null. */
		@Nullable String look;
		/** Phase 34: what a droid looks like now, drawn as the second chapter's. */
		ShipFolk.@Nullable Drive drive;
		// Phase 11: a starship.
		@Nullable ShipType ship;
		float shipYaw;
		float shipPitch;
		float shipRoll;
		float foils;
		boolean piloted;
		/** Phase 34: seen out of its own cockpit; how hard the engines burn (0..1). */
		boolean inside;
		float power;
		// Phase 13: the Falcon's turning dish and landing legs.
		float dish;
		float legs;
	}

	public DroidRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public PigRenderState createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(Pig entity, PigRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		State droid = (State) state;
		droid.droid = DroidMarker.of(entity);
		// Phase 22: the story's R2-V7 has a look of its own.
		droid.look = DroidMarker.story(entity);
		droid.ship = ShipMarker.of(entity);
		droid.drive = null;

		if (droid.ship != null) {
			extractShip(entity, droid, partialTicks);
			return;
		}

		if (droid.droid == null) {
			return;
		}

		// A pig that just became a droid on this client: take the droid's size for clicking.
		if (Math.abs(entity.getBbWidth() - droid.droid.width()) > 0.01F || Math.abs(entity.getBbHeight() - droid.droid.height()) > 0.01F) {
			entity.refreshDimensions();
		}

		DroidClient.Event event = DroidClient.event(entity.getId());

		droid.drive = ShipFolk.drive(entity, droid.look != null ? droid.look : droid.droid.id(), new Vec3(state.x, state.y, state.z), state.bodyRot, state.bodyRot + state.yRot, state.xRot,
				event != null && event.progress() < 1.0F ? event.event() : 0, partialTicks);
		droid.shadowRadius = droid.droid.width() * 0.45F;
	}

	private static void extractShip(Pig entity, State state, float partialTicks) {
		ShipType ship = state.ship;

		if (Math.abs(entity.getBbWidth() - ship.width()) > 0.01F || Math.abs(entity.getBbHeight() - ship.height()) > 0.01F) {
			entity.refreshDimensions();
		}

		ShipClient.Visual visual = ShipClient.visual(entity);
		state.shipYaw = entity.getYRot(partialTicks);
		state.shipPitch = entity.getXRot(partialTicks);
		state.shipRoll = visual.roll(partialTicks);
		state.foils = visual.foils(partialTicks);
		state.dish = visual.dish(partialTicks);
		state.legs = visual.legs(partialTicks);
		state.piloted = entity.hasPassenger(Minecraft.getInstance().getCameraEntity());
		state.inside = state.piloted && Minecraft.getInstance().options.getCameraType().isFirstPerson();
		// The engines: idling on the ground with somebody in it, burning as fast as it flies.
		state.power = Mth.clamp(visual.speed() / (float) Math.max(0.1, ship.maxSpeed()) * 0.75F + 0.3F * state.foils, entity.isVehicle() ? 0.22F : 0.0F, 1.0F);
		state.shadowRadius = ship.width() * 0.6F;
	}

	/**
	 * Phase 13: a ship's model reaches far beyond its collision box (the Star Destroyer by far), so
	 * it stays drawn while any of it is on screen.
	 */
	@Override
	protected AABB getBoundingBoxForCulling(Pig entity) {
		ShipType ship = ShipMarker.of(entity);
		AABB box = super.getBoundingBoxForCulling(entity);

		if (ship == null) {
			return box;
		}

		double grow = Math.max(0.0, ship.handling().modelRadius() - ship.width() * 0.5);
		return box.inflate(grow, grow * 0.5, grow);
	}

	@Override
	public void submit(PigRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		State droid = (State) state;

		// (In a film no droid that has come along stands right before the camera.)
		if (droid.droid != null && state.distanceToCameraSq < 9.0 && StoryCinema.active()) {
			return;
		}

		if (droid.ship != null && ShipHulls.has(droid.ship)) {
			if (!state.isInvisible) {
				ShipHulls.submit(poseStack, collector, droid.ship, new ShipHulls.Pose(droid.foils, droid.dish, droid.legs), droid.shipYaw, droid.shipPitch, droid.shipRoll, droid.power,
						droid.inside, state.lightCoords);
			}

			// The pilot does not need their own ship's name over the cockpit.
			if (!droid.piloted) {
				this.submitNameDisplay(state, poseStack, collector, camera);
			}

			return;
		}

		if (droid.drive == null) {
			super.submit(state, poseStack, collector, camera);
			return;
		}

		if (!state.isInvisible) {
			droid.drive.submit(poseStack, collector);
		}

		this.submitNameDisplay(state, poseStack, collector, camera);
	}
}
