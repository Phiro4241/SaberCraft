package com.phiro.sabercraft.client.character;

import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;

/** Phase 34: draws the clothes of the second chapter over the player's own skin, see {@link Clothes}. */
public final class ClothesLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private ClothesLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
		super(renderer);
	}

	public static void init() {
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof AvatarRenderer<?> avatar) {
				helper.register(new ClothesLayer(avatar));
			}
		});
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
		Identifier worn = ((FabricRenderState) state).getData(Clothes.WORN);

		if (worn == null || state.isInvisible) {
			return;
		}

		ClothesModel model = Clothes.model(worn, state.skin.model() == PlayerModelType.SLIM, "figure");

		if (model != null) {
			collector.submitModel(model, state, pose, RenderTypes.entityCutout(Clothes.texture(worn)), light, LivingEntityRenderer.getOverlayCoords(state, 0.0F), state.outlineColor, null);
		}
	}
}
