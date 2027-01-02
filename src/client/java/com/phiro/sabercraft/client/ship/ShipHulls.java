package com.phiro.sabercraft.client.ship;

import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshPainter;
import com.phiro.sabercraft.client.voyage.craft.Destroyer;
import com.phiro.sabercraft.client.voyage.craft.Falcon;
import com.phiro.sabercraft.client.voyage.craft.Fighters;
import com.phiro.sabercraft.client.voyage.craft.Ties;
import com.phiro.sabercraft.ship.ShipType;

/**
 * Phase 34: the starships one can fly look like those of the story: the second chapter's hulls, drawn at the size of the
 * ships one flies. Ship space is that of {@link ShipType}: x to the right, y up from the ground under the middle, z to the
 * nose; the meshes' own right is the other way round, so they are mirrored by nothing but turned with the ship.
 */
public final class ShipHulls {
	/** How large a hull is drawn and where its own zero lies over the ground (blocks). */
	private record Fit(float scale, float up, float pivot) {
	}

	private static final Map<String, Fit> FITS = Map.of(
			ShipType.XWING.id(), new Fit(0.47F, 0.0F, Fighters.XWING_HIGH * 0.47F),
			ShipType.TIE_FIGHTER.id(), new Fit(0.455F, 1.375F, 1.375F),
			ShipType.TIE_INTERCEPTOR.id(), new Fit(0.41F, 1.375F, 1.375F),
			ShipType.FALCON.id(), new Fit(0.45F, 0.0F, 1.85F),
			ShipType.STAR_DESTROYER.id(), new Fit(0.22F, 6.0F, 6.0F));
	private static final int STRIPES = 0xB8402E;
	/** The great one stays as it is: filled once. */
	private static @Nullable MeshPainter destroyer;
	private static int destroyerLight = -1;

	/**
	 * How the moving parts of a ship stand (Phase 13).
	 *
	 * @param foils how far the X-Wing's S-foils are open, 0 closed to 1 open
	 * @param dish  the Falcon's radar dish, degrees around its post
	 * @param legs  the Falcon's landing legs, 0 drawn in to 1 out
	 */
	public record Pose(float foils, float dish, float legs) {
	}

	private ShipHulls() {
	}

	public static boolean has(ShipType ship) {
		return FITS.containsKey(ship.id());
	}

	/** About which height (blocks over the ground) the ship pitches and banks. */
	public static float pivot(ShipType ship) {
		Fit fit = FITS.get(ship.id());
		return fit != null ? fit.pivot() : 1.0F;
	}

	/**
	 * One ship, nose to +z, standing on y 0.
	 *
	 * @param power how hard its engines burn, 0..1
	 * @param inside seen by the one who sits in it
	 */
	public static void draw(MeshBuilder b, ShipType ship, Pose pose, float power, boolean inside, float seconds) {
		Fit fit = FITS.get(ship.id());
		b.push().translate(0.0, fit.up(), 0.0).scale(fit.scale(), fit.scale(), fit.scale());

		if (ship == ShipType.XWING) {
			Fighters.xwing(b, STRIPES, pose.foils(), pose.legs(), power, inside ? 3 : 2, seconds, !inside);
		} else if (ship == ShipType.TIE_FIGHTER) {
			Ties.fighter(b, 0, power, 2, seconds);
		} else if (ship == ShipType.TIE_INTERCEPTOR) {
			Ties.interceptor(b, power, 2, seconds);
		} else if (ship == ShipType.FALCON) {
			Falcon.draw(b, 0.0F, 1.0F - pose.legs(), power, true, 2, seconds);
		} else {
			// (Over the land it is lit as everything there.)
			Destroyer.whole(b, -1.0F);
		}

		b.pop();
	}

	/** In the world: the pose is at the ship's place, not turned yet. */
	public static void submit(PoseStack poseStack, SubmitNodeCollector collector, ShipType ship, Pose pose, float yaw, float pitch, float roll, float power, boolean inside, int light) {
		float seconds = seconds();
		float pivot = pivot(ship);

		if (ship == ShipType.STAR_DESTROYER) {
			if (destroyer == null) {
				destroyer = new MeshPainter();
				draw(destroyer.pen(), ship, pose, 1.0F, false, 0.0F);
				destroyerLight = -1;
			}

			if (destroyerLight != light) {
				destroyerLight = light;
				destroyer.light(light);
			}

			poseStack.pushPose();
			poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
			poseStack.translate(0.0F, pivot, 0.0F);
			poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
			poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
			poseStack.translate(0.0F, -pivot, 0.0F);
			destroyer.submitSeen(collector, poseStack, seconds, MeshPainter.Look.of(Minecraft.getInstance()));
			poseStack.popPose();
			return;
		}

		// (Drawn turned already, so that its sides are lit as they stand in the world.)
		MeshPainter painter = new MeshPainter();
		MeshBuilder b = painter.pen();
		b.push().rotateY(-yaw).translate(0.0, pivot, 0.0).rotateX(pitch).rotateZ(roll).translate(0.0, -pivot, 0.0);
		draw(b, ship, pose, power, inside, seconds);
		b.pop();
		painter.light(light);
		painter.submit(collector, poseStack, seconds, false);
	}

	/** In a menu: the pose is at the middle of the picture, its y up; the light comes from above the one who looks. */
	static void picture(PoseStack poseStack, SubmitNodeCollector collector, ShipType ship, Pose pose, float yaw, float pitch) {
		MeshPainter painter = new MeshPainter();
		MeshBuilder b = painter.pen();
		Vector3f sun = new Matrix4f().rotateX(pitch * Mth.DEG_TO_RAD).rotateY((yaw + 180.0F) * Mth.DEG_TO_RAD).invert().transformDirection(new Vector3f(0.45F, 0.75F, 0.6F));
		b.space(sun, 0.42F);
		draw(b, ship, pose, 0.35F + 0.35F * pose.foils(), false, seconds());
		b.space(null, 0.0F);
		poseStack.pushPose();
		poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
		poseStack.mulPose(Axis.YP.rotationDegrees(yaw + 180.0F));
		poseStack.translate(0.0F, -pivot(ship), 0.0F);
		painter.submit(collector, poseStack, seconds(), false);
		poseStack.popPose();
	}

	private static float seconds() {
		return net.minecraft.util.Util.getMillis() % 3_600_000L / 1000.0F;
	}
}
