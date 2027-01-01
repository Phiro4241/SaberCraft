package com.phiro.sabercraft.client.character;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.voyage.climb.Bent;
import com.phiro.sabercraft.client.voyage.climb.ClimbPose;
import com.phiro.sabercraft.client.voyage.climb.Climbing;

/**
 * Phase 34: clothes around the game's own figure. The limbs move exactly as the figure's (it is the same model, with other boxes),
 * and what hangs is moved by the legs: a leg that swings forward pushes the front of a coat ahead of it, one that swings back the
 * tails; on a seat both lie along the thighs; half a cape and the tails stream behind whoever runs.
 */
final class ClothesModel extends PlayerModel {
	private static final float HIP = 12.0F;
	private static final float HIP_X = 1.9F;
	/** From the hip down to the knee. */
	private static final float KNEE = 6.0F;

	private record Hung(Clothes.Flap flap, ModelPart part, int number) {
	}

	private final List<Hung> hung = new ArrayList<>();
	private final Quaternionf turn = new Quaternionf();
	private final Quaternionf more = new Quaternionf();
	private final Vector3f at = new Vector3f();

	private ClothesModel(ModelPart root, boolean slim, Clothes.Cut cut) {
		super(root, slim);
		cut.flaps().forEach((name, flap) -> this.hung.add(new Hung(flap, root.getChild("flap_" + name), this.hung.size())));
	}

	static ClothesModel of(Clothes.Cut cut, boolean slim) {
		Map<String, CubeListBuilder> cubes = new HashMap<>();

		for (Clothes.Box box : cut.boxes()) {
			if (box.arms() == null || box.arms().equals(slim ? "slim" : "wide")) {
				cubes.computeIfAbsent(box.bone(), bone -> CubeListBuilder.create()).texOffs(box.u(), box.v()).mirror(box.mirror()).addBox(box.at()[0], box.at()[1], box.at()[2], box.size()[0],
						box.size()[1], box.size()[2], new CubeDeformation(box.grow()[0], box.grow()[1], box.grow()[2]));
			}
		}

		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		bone(root, cubes, "head", "hat", 0.0F, 0.0F);
		bone(root, cubes, "body", "jacket", 0.0F, 0.0F);
		bone(root, cubes, "right_arm", "right_sleeve", -5.0F, 2.0F);
		bone(root, cubes, "left_arm", "left_sleeve", 5.0F, 2.0F);
		bone(root, cubes, "right_leg", "right_pants", -HIP_X, HIP);
		bone(root, cubes, "left_leg", "left_pants", HIP_X, HIP);
		cut.flaps().forEach((name, flap) -> root.addOrReplaceChild("flap_" + name, cubes.getOrDefault(name, CubeListBuilder.create()), PartPose.offset(flap.x(), flap.y(), flap.z())));
		return new ClothesModel(LayerDefinition.create(mesh, 128, 128).bakeRoot(), slim, cut);
	}

	private static void bone(PartDefinition root, Map<String, CubeListBuilder> cubes, String name, String second, float x, float y) {
		root.addOrReplaceChild(name, cubes.getOrDefault(name, CubeListBuilder.create()), PartPose.offset(x, y, 0.0F)).addOrReplaceChild(second, CubeListBuilder.create(), PartPose.ZERO);
	}

	@Override
	public void setupAnim(AvatarRenderState state) {
		super.setupAnim(state);
		ClimbPose climb = ((FabricRenderState) state).getData(Climbing.POSE);
		float lean = state.isPassenger ? 0.0F : Mth.clamp(state.capeLean, 0.0F, 110.0F) * Mth.DEG_TO_RAD;
		float speed = Mth.clamp(state.walkAnimationSpeed, 0.0F, 1.0F);

		for (Hung one : this.hung) {
			// Cloth is never quite still, and livelier while one runs.
			float stir = Mth.sin(state.ageInTicks * 0.09F + one.number * 1.7F) * (0.012F + 0.03F * speed);
			this.hang(one, state, lean, stir, climb);
			one.part.visible = this.body.visible;
		}
	}

	private void hang(Hung one, AvatarRenderState state, float lean, float stir, ClimbPose climb) {
		Clothes.Flap flap = one.flap;
		String kind = flap.kind();

		if (kind.equals("hang") || kind.equals("cape")) {
			this.turn.rotationZYX(this.body.zRot, this.body.yRot, this.body.xRot);
			this.at.set(flap.x(), flap.y(), flap.z()).rotate(this.turn);
			float tilt;

			if (kind.equals("hang")) {
				// A loose end hangs straight down, as far as the chest lets it.
				tilt = -this.body.xRot + stir * 1.5F + Math.min(0.0F, Math.min(this.leftLeg.xRot, this.rightLeg.xRot) * 0.25F);
			} else {
				tilt = (6.0F + Math.min(state.capeLean, 110.0F) / 2.0F + state.capeFlap) * Mth.DEG_TO_RAD + stir - this.body.xRot * 0.4F;
			}

			this.more.rotationZYX(kind.equals("cape") ? state.capeLean2 * 0.5F * Mth.DEG_TO_RAD : 0.0F, 0.0F, Math.max(tilt, kind.equals("cape") ? 0.04F : -3.0F));
			this.put(one.part, this.body.x, this.body.y, this.body.z, this.turn.mul(this.more));
			return;
		}

		boolean tabard = kind.startsWith("tabard");
		boolean front = kind.equals("front") || kind.equals("tabard_front");
		boolean left = !tabard ? flap.left() : front == this.leftLeg.xRot < this.rightLeg.xRot;
		ModelPart leg = left ? this.leftLeg : this.rightLeg;
		float swing = leg.xRot;
		float angle;

		if (state.isPassenger) {
			angle = swing;
		} else if (front) {
			angle = Math.min(swing, 0.0F) - 0.03F - Math.abs(stir);
		} else if (kind.equals("side")) {
			angle = swing * 0.6F;
		} else {
			angle = Math.max(swing, 0.0F) + 0.03F + Math.abs(stir) + lean * 0.35F;
		}

		// (On a ladder the knees go apart: what hangs behind them stays straight.)
		boolean loose = climb != null && !front && !kind.equals("side");

		if (loose) {
			angle = Math.max(angle, 0.0F) + 0.16F;
		}

		float follow = tabard ? 0.0F : loose ? 0.2F : 1.0F;
		this.turn.rotationZYX(leg.zRot * follow, leg.yRot * follow, angle);
		this.at.set(tabard ? 0.0F : flap.x() - (left ? HIP_X : -HIP_X), flap.y() - HIP, flap.z()).rotate(this.turn);
		this.put(one.part, tabard ? (this.leftLeg.x + this.rightLeg.x) / 2.0F : leg.x, leg.y, leg.z, this.turn);

		if (climb != null && front) {
			// Bent knees push it up from below.
			Bent.bend(one.part, KNEE + HIP - flap.y(), climb.knee(left));
		}
	}

	private void put(ModelPart part, float x, float y, float z, Quaternionf turn) {
		part.setPos(x + this.at.x, y + this.at.y, z + this.at.z);
		turn.getEulerAnglesZYX(this.at);
		part.setRotation(this.at.x, this.at.y, this.at.z);
	}
}
