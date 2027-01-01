package com.phiro.sabercraft.client.voyage.climb;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.character.OutfitClient;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.vehicle.Seat;
import com.phiro.sabercraft.mixin.client.ModelPartAccessor;
import com.phiro.sabercraft.planet.Osmara;

/**
 * Phase 34: players on the planet climb with hands and feet: ladders, rope ladders, nets, roots. Only what one sees
 * is touched; how fast one climbs, and with which keys, stays the game's.
 */
public final class Climbing {
	public static final RenderStateDataKey<ClimbPose> POSE = RenderStateDataKey.create(() -> "sabercraft:climbing");
	private static final Map<Integer, Climber> CLIMBERS = new HashMap<>();

	/** How thick one's own arms are to one's own eyes. */
	private static final float THIN = 0.74F;

	private Climbing() {
	}

	public static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(Climbing::tick);
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> hands(context.poseStack(), context.submitNodeCollector()));
	}

	private static void tick(Minecraft client) {
		if (client.level == null || !Osmara.is(client.level)) {
			CLIMBERS.clear();
			return;
		}

		if (client.isPaused()) {
			return;
		}

		for (AbstractClientPlayer player : client.level.players()) {
			boolean on = hangs(client, player);
			Climber climber = CLIMBERS.get(player.getId());

			if (climber == null && on) {
				climber = new Climber();
				CLIMBERS.put(player.getId(), climber);
			}

			if (climber != null) {
				climber.tick(player, on, size(player));
			}
		}

		for (Iterator<Map.Entry<Integer, Climber>> all = CLIMBERS.entrySet().iterator(); all.hasNext();) {
			Map.Entry<Integer, Climber> entry = all.next();

			if (entry.getValue().hold == null || client.level.getEntity(entry.getKey()) == null) {
				all.remove();
			}
		}
	}

	private static boolean hangs(Minecraft client, AbstractClientPlayer player) {
		return player.onClimbable() && !player.onGround() && !player.getAbilities().flying && !player.isSpectator() && !player.isPassenger() && !player.isInWater() && !player.isDeadOrDying()
				&& !(player == client.player && (FilmPlayer.running() || Seat.holder() != null || Seat.sits()));
	}

	private static float size(AbstractClientPlayer player) {
		OutfitClient.Look look = OutfitClient.look(player.getUUID());
		return player.getScale() * (look == null ? 1.0F : look.scale());
	}

	/** How this player is drawn now, or null: as always. */
	public static @Nullable ClimbPose pose(@Nullable Entity entity, float partial) {
		Climber climber = entity instanceof AbstractClientPlayer ? CLIMBERS.get(entity.getId()) : null;

		if (climber == null || climber.hold == null || climber.shown <= 0.0F && climber.shownBefore <= 0.0F) {
			return null;
		}

		AbstractClientPlayer player = (AbstractClientPlayer) entity;
		return new ClimbPose(climber, partial, player.getPosition(partial), Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot), size(player));
	}

	/** While the figure is worked out for a frame: the body faces what it climbs, and is drawn at arm's length before it. */
	public static void extract(AvatarRenderState state, ClimbPose pose) {
		float look = Mth.wrapDegrees(state.bodyRot + state.yRot - pose.yaw);
		state.bodyRot = pose.yaw;
		state.yRot = Mth.lerp(pose.shown, look, Mth.clamp(look, -75.0F, 75.0F));
		state.x += pose.offset.x;
		state.y += pose.offset.y;
		state.z += pose.offset.z;
		state.walkAnimationSpeed *= 1.0F - pose.shown;

		if (pose.shown > 0.35F) {
			// Both hands are needed.
			state.isCrouching = false;
			state.attackTime = 0.0F;
			state.rightHandItemState.clear();
			state.leftHandItemState.clear();
		}
	}

	/** How far the hands with what they hold are out of the player's own view (0 to 1). */
	public static float away(float partial) {
		ClimbPose pose = pose(Minecraft.getInstance().player, partial);
		return pose == null ? 0.0F : pose.shown;
	}

	/** Through one's own eyes: both arms where they really are, on the rungs. */
	private static void hands(PoseStack stack, SubmitNodeCollector collector) {
		Minecraft client = Minecraft.getInstance();
		AbstractClientPlayer player = client.player;

		if (player == null || CLIMBERS.isEmpty() || !client.options.getCameraType().isFirstPerson() || client.gameRenderer.mainCamera().isDetached() || client.getCameraEntity() != player || player.isInvisible()) {
			return;
		}

		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		ClimbPose pose = pose(player, partial);

		if (pose == null) {
			return;
		}

		Vec3 camera = client.gameRenderer.mainCamera().position();
		Vec3 at = player.getPosition(partial).add(pose.offset);
		PlayerModel model = client.getEntityRenderDispatcher().getPlayerRenderer(player).getModel();
		Bent.straighten();
		float size = 0.9375F * size(player);
		int light = client.getEntityRenderDispatcher().getPackedLightCoords(player, partial);
		var skin = RenderTypes.entityTranslucent(player.getSkin().body().texturePath());
		stack.pushPose();
		stack.translate(at.x - camera.x, at.y - camera.y, at.z - camera.z);
		stack.mulPose(Axis.YP.rotationDegrees(180.0F - pose.yaw));
		stack.scale(-size, -size, size);
		stack.translate(0.0F, -1.501F, 0.0F);

		for (int arm = 0; arm < 2; arm++) {
			ModelPart skinned = arm == 0 ? model.rightArm : model.leftArm;
			ModelPart sleeve = arm == 0 ? model.rightSleeve : model.leftSleeve;
			boolean sleeved = player.isModelPartShown(arm == 0 ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE);
			ModelPart over = new ModelPart(sleeved ? pose.arm(arm, ((ModelPartAccessor) (Object) sleeve).sabercraft$cubes()) : List.of(), Map.of());
			ModelPart part = new ModelPart(pose.arm(arm, ((ModelPartAccessor) (Object) skinned).sabercraft$cubes()), Map.of("sleeve", over));
			pose.hang(part, arm);
			// (So near to the eyes an arm as thick as it is would fill half the view.)
			part.xScale = THIN;
			part.zScale = THIN;
			collector.submitModelPart(part, stack, skin, light, OverlayTexture.NO_OVERLAY, null);
			ModelPart worn = com.phiro.sabercraft.client.character.Clothes.sleeve(player, arm == 0);

			if (worn != null) {
				ModelPart cloth = new ModelPart(pose.arm(arm, ((ModelPartAccessor) (Object) worn).sabercraft$cubes()), Map.of());
				pose.hang(cloth, arm);
				cloth.xScale = THIN;
				cloth.zScale = THIN;
				collector.submitModelPart(cloth, stack, RenderTypes.entityCutout(OutfitClient.look(player.getUUID()).texture()), light, OverlayTexture.NO_OVERLAY, null);
			}
		}

		stack.popPose();
	}
}
