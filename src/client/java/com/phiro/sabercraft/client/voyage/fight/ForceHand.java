package com.phiro.sabercraft.client.voyage.fight;

import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.climb.Bent;
import com.phiro.sabercraft.mixin.client.ModelPartAccessor;
import com.phiro.sabercraft.voyage.Force;

/**
 * Phase 34: the hand that uses the Force. As long as it holds or pulls something, the free arm is stretched out
 * towards it, palm first, before one's own eyes as from outside; a push throws the palm forward once. What is heavy
 * makes the arm tremble and the body brace itself, and the air hums.
 */
public final class ForceHand {
	/** What the figure of a player does with it now (out, strain, time, told by the server, lifted), told to its model. */
	public static final RenderStateDataKey<float[]> POSE = RenderStateDataKey.create(() -> "sabercraft force hand");
	/** Where an arm of the game's figure bends (pixels from the shoulder). */
	private static final float WRIST = 7.4F;
	private static final float ELBOW = 3.6F;
	private static final float KNEE = 6.0F;

	private static float out;
	private static float outBefore;
	private static float strain;
	private static float strainBefore;
	/** How far a film lets it rise with what it lifts (0..1). */
	private static float lift;
	private static float liftBefore;
	/** How far a push has thrown it (0..1), and whether it is still on its way out. */
	private static float thrust;
	private static float thrustBefore;
	private static boolean throwing;
	/** How long the palm still stays out there after a push. */
	private static int stays;
	private static int age;
	private static @Nullable Hum hum;

	private ForceHand() {
	}

	/** One push. */
	static void push() {
		throwing = true;
	}

	static void clear() {
		out = 0.0F;
		outBefore = 0.0F;
		strain = 0.0F;
		strainBefore = 0.0F;
		lift = 0.0F;
		liftBefore = 0.0F;
		thrust = 0.0F;
		thrustBefore = 0.0F;
		throwing = false;
		stays = 0;
	}

	/** {@code pulls}: the player holds the key; {@code weight}: how heavy what they hold is (0: nothing, 1: a great stone). */
	static void tick(Minecraft client, boolean pulls, float weight) {
		age++;
		int told = VoyageClient.count(Force.HAND);
		boolean up = told > 0 || pulls && !FilmPlayer.running();
		outBefore = out;
		// (Out at once, back without haste.)
		out = up ? Math.min(1.0F, out + (1.0F - out) * 0.42F + 0.04F) : Math.max(0.0F, out - 0.13F);
		strainBefore = strain;
		strain = Mth.approach(strain, !up ? 0.0F : Math.max(told > 1 ? 1.0F : 0.0F, FilmPlayer.running() ? 0.0F : weight), 0.12F);
		liftBefore = lift;
		lift = Mth.approach(lift, told > 2 ? 1.0F : 0.0F, 0.055F);
		thrustBefore = thrust;

		if (throwing) {
			thrust = Math.min(1.0F, thrust + 0.45F);
			throwing = thrust < 1.0F;
			stays = 6;
		} else if (stays > 0) {
			stays--;
		} else {
			thrust = Math.max(0.0F, thrust - 0.14F);
		}

		boolean hums = up && (told > 0 || weight > 0.0F);

		if (hums && (hum == null || hum.isStopped())) {
			hum = new Hum();
			client.getSoundManager().play(hum);
		}
	}

	private static float out(float partial) {
		float t = Mth.lerp(partial, outBefore, out);
		return t * t * (3.0F - 2.0F * t);
	}

	private static float strain(float partial) {
		return Mth.lerp(partial, strainBefore, strain);
	}

	private static float thrust(float partial) {
		float t = Mth.lerp(partial, thrustBefore, thrust);
		return t * t * (3.0F - 2.0F * t);
	}

	/** It never quite holds still, and less so the heavier it gets. */
	private static float shiver(float time, float own, float much) {
		return (Mth.sin(time * 1.9F + own) * 0.5F + Mth.sin(time * 3.1F + own * 2.3F) * 0.35F + Mth.sin(time * 0.31F + own) * 0.8F) * (0.25F + 0.75F * much);
	}

	// --- Before one's own eyes ------------------------------------------------------------------------------------------

	/** Drawn with the hands of the view: the free arm comes up from below, bent back at the wrist. */
	public static void submit(PoseStack stack, SubmitNodeCollector collector, LocalPlayer player, int light, float partial) {
		float held = out(partial);
		float thrown = thrust(partial);
		float much = Math.max(held, thrown);

		if (much <= 0.01F || player.isInvisible() || !VoyageClient.active()) {
			return;
		}

		boolean left = player.getMainArm() == HumanoidArm.RIGHT;
		float side = left ? -1.0F : 1.0F;
		float time = age + partial;
		float shake = strain(partial);
		PlayerModel model = Minecraft.getInstance().getEntityRenderDispatcher().getPlayerRenderer(player).getModel();
		Bent.straighten();
		ModelPart skinned = left ? model.leftArm : model.rightArm;
		ModelPart sleeve = left ? model.leftSleeve : model.rightSleeve;
		boolean sleeved = player.isModelPartShown(left ? PlayerModelPart.LEFT_SLEEVE : PlayerModelPart.RIGHT_SLEEVE);
		float wrist = Mth.lerp(much, 0.1F, 1.12F) + shiver(time, 2.0F, shake) * 0.03F;
		ModelPart over = new ModelPart(sleeved ? bent(sleeve, wrist) : List.of(), Map.of());
		ModelPart arm = new ModelPart(bent(skinned, wrist), Map.of("sleeve", over));
		stack.pushPose();
		// Where the wrist is: from below the picture to before the eyes, a push further out.
		float x = side * (Mth.lerp(much, 0.62F, 0.34F) - 0.07F * thrown) + shiver(time, 0.0F, shake) * 0.006F;
		float y = Mth.lerp(much, -1.15F, -0.36F) + 0.05F * thrown + shiver(time, 1.3F, shake) * 0.008F - 0.03F * shake;
		float z = Mth.lerp(much, -0.45F, -0.86F) - 0.34F * thrown;
		stack.translate(x, y, z);
		// The arm runs from the lower corner towards the middle of the picture (its y axis), the palm looks ahead (z up).
		stack.mulPose(new Quaternionf().rotationTo(0.0F, 1.0F, 0.0F, side * -0.30F, 0.34F, -0.89F));
		stack.mulPose(new Quaternionf().rotationY(side * 0.12F + 3.1415927F * 0.0F));
		stack.scale(0.94F, 0.94F, 0.94F);
		stack.translate(left ? -1.0F / 16.0F : 1.0F / 16.0F, -WRIST / 16.0F, 0.0F);
		arm.setPos(0.0F, 0.0F, 0.0F);
		arm.setRotation(0.0F, 0.0F, 0.0F);
		collector.submitModelPart(arm, stack, RenderTypes.entityTranslucent(player.getSkin().body().texturePath()), light, OverlayTexture.NO_OVERLAY, null);
		stack.popPose();
	}

	private static List<ModelPart.Cube> bent(ModelPart part, float wrist) {
		return Bent.cubes(((ModelPartAccessor) (Object) part).sabercraft$cubes(), WRIST, wrist);
	}

	// --- From outside ---------------------------------------------------------------------------------------------------

	/** What the figure of that player does (only one's own is known), or null. */
	public static float @Nullable [] pose(Object entity, float partial) {
		float much = Math.max(out(partial), thrust(partial));

		if (entity != Minecraft.getInstance().player || much <= 0.01F || !VoyageClient.active()) {
			return null;
		}

		return new float[] {much, strain(partial), age + partial, VoyageClient.count(Force.HAND) > 0 ? 1.0F : 0.0F, Mth.lerp(partial, liftBefore, lift)};
	}

	/** While the figure is worked out for a frame: the body turns to what the hand points at, and stands lower when it braces itself. */
	public static void extract(AvatarRenderState state, float[] p) {
		float turn = Mth.wrapDegrees(state.yRot) * p[0];
		state.bodyRot += turn;
		state.yRot -= turn;
		state.y -= 0.085 * p[0] * p[1];

		if (state.mainArm == HumanoidArm.RIGHT) {
			state.leftHandItemState.clear();
		} else {
			state.rightHandItemState.clear();
		}

		if (p[3] > 0.0F) {
			state.isCrouching = false;
			state.walkAnimationSpeed *= 1.0F - p[0];
			state.attackTime = 0.0F;
		}
	}

	public static void apply(HumanoidModel<?> model, HumanoidArm main, float[] p) {
		float much = p[0];
		float shake = p[1] * much;
		float time = p[2];
		boolean left = main == HumanoidArm.RIGHT;
		float side = left ? 1.0F : -1.0F;
		ModelPart arm = left ? model.leftArm : model.rightArm;
		ModelPart other = left ? model.rightArm : model.leftArm;
		float tremble = shiver(time, 0.0F, p[1]) * 0.016F;
		// (The arm hangs down along its y axis: a quarter turn forward, and as far up or down as one looks.)
		arm.xRot = Mth.lerp(much, arm.xRot, -1.62F - 0.42F * p[4] * (2.0F - p[4]) + model.head.xRot * 0.85F + tremble);
		arm.yRot = Mth.lerp(much, arm.yRot, side * -0.10F + shiver(time, 1.7F, p[1]) * 0.012F);
		arm.zRot = Mth.lerp(much, arm.zRot, 0.0F);
		ModelPart sleeve = model instanceof PlayerModel player ? left ? player.leftSleeve : player.rightSleeve : null;
		bend(arm, sleeve, WRIST, -1.15F * much);

		if (shake <= 0.01F) {
			return;
		}

		// Braced: one foot before the other, the front knee bent, the other arm held off for balance.
		ModelPart front = left ? model.leftLeg : model.rightLeg;
		ModelPart back = left ? model.rightLeg : model.leftLeg;
		front.xRot = Mth.lerp(shake, front.xRot, -0.72F);
		back.xRot = Mth.lerp(shake, back.xRot, 0.52F);
		front.zRot = Mth.lerp(shake, front.zRot, side * -0.05F);
		back.zRot = Mth.lerp(shake, back.zRot, side * 0.07F);
		boolean clothes = model instanceof PlayerModel;
		bend(front, clothes ? left ? ((PlayerModel) model).leftPants : ((PlayerModel) model).rightPants : null, KNEE, 0.70F * shake);

		if (p[3] > 0.0F) {
			other.xRot = Mth.lerp(shake, other.xRot, 0.42F - tremble);
			other.yRot = Mth.lerp(shake, other.yRot, 0.0F);
			other.zRot = Mth.lerp(shake, other.zRot, side * 0.34F);
			bend(other, model instanceof PlayerModel player ? left ? player.rightSleeve : player.leftSleeve : null, ELBOW, -0.5F * shake);
		}
	}

	private static void bend(ModelPart part, @Nullable ModelPart over, float joint, float turn) {
		Bent.bend(part, joint, turn);

		if (over != null) {
			Bent.bend(over, joint, turn);
		}
	}

	// --- To be heard ----------------------------------------------------------------------------------------------------

	/** The air round what is held. */
	private static final class Hum extends AbstractTickableSoundInstance {
		Hum() {
			super(SoundEvent.createVariableRangeEvent(SaberCraft.id("voyage.force_hold")), SoundSource.PLAYERS, RandomSource.create());
			this.looping = true;
			this.relative = true;
			this.volume = 0.02F;
			this.attenuation = SoundInstance.Attenuation.NONE;
		}

		@Override
		public void tick() {
			if (!VoyageClient.active() || out <= 0.0F && this.volume <= 0.03F) {
				this.stop();
				return;
			}

			this.volume = Mth.approach(this.volume, out > 0.5F ? 0.45F + 0.55F * strain : 0.0F, 0.07F);
			this.pitch = 0.94F + 0.10F * strain;
		}

		@Override
		public boolean canStartSilent() {
			return true;
		}
	}
}
