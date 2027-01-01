package com.phiro.sabercraft.client.character;

import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: the clothes of the second chapter. They do not replace the player's skin as a character does, they are worn over it:
 * boxes of their own around the figure ({@link ClothesModel}), so the face, the hair and bare hands stay the player's. Box lists
 * and pictures come from {@code tools/paint_clothes.py}: {@code assets/sabercraft/clothes/<name>.json}, {@code textures/clothes/<name>.png}.
 */
public final class Clothes {
	/** What the player drawn in this frame wears, for the layer that draws it. */
	public static final RenderStateDataKey<Identifier> WORN = RenderStateDataKey.create(() -> "sabercraft:clothes");

	/** One box: on which bone, its corner and size, how much it is puffed up, its place on the picture. */
	public record Box(String bone, float[] at, float[] size, float[] grow, int u, int v, boolean mirror, @Nullable String arms, float @Nullable [] cell) {
	}

	/** Something that hangs: how it moves, with which leg, from where. */
	public record Flap(String kind, boolean left, float x, float y, float z) {
	}

	public record Cut(Map<String, Flap> flaps, List<Box> boxes) {
	}

	private static final Map<String, Optional<Cut>> CUTS = new java.util.concurrent.ConcurrentHashMap<>();
	private static final Map<String, ClothesModel> MODELS = new HashMap<>();

	private Clothes() {
	}

	public static Identifier texture(Identifier clothes) {
		return clothes.withPath(path -> "textures/clothes/" + path + ".png");
	}

	/** The boxes of these clothes, from the mod itself. Any thread. */
	public static Optional<Cut> cut(String name) {
		return CUTS.computeIfAbsent(name, id -> {
			String file = "/assets/" + SaberCraft.MOD_ID + "/clothes/" + id + ".json";

			try (Reader in = new java.io.InputStreamReader(java.util.Objects.requireNonNull(Clothes.class.getResourceAsStream(file)), java.nio.charset.StandardCharsets.UTF_8)) {
				JsonObject all = JsonParser.parseReader(in).getAsJsonObject();
				Map<String, Flap> flaps = new java.util.LinkedHashMap<>();

				for (Map.Entry<String, JsonElement> entry : all.getAsJsonObject("flaps").entrySet()) {
					JsonObject flap = entry.getValue().getAsJsonObject();
					float[] pivot = numbers(flap.getAsJsonArray("pivot"));
					flaps.put(entry.getKey(), new Flap(flap.get("kind").getAsString(), flap.get("side").getAsString().equals("left"), pivot[0], pivot[1], pivot[2]));
				}

				List<Box> boxes = new java.util.ArrayList<>();

				for (JsonElement element : all.getAsJsonArray("boxes")) {
					JsonObject box = element.getAsJsonObject();
					float[] uv = numbers(box.getAsJsonArray("uv"));
					boxes.add(new Box(box.get("bone").getAsString(), numbers(box.getAsJsonArray("at")), numbers(box.getAsJsonArray("size")), numbers(box.getAsJsonArray("grow")), (int) uv[0], (int) uv[1],
							box.has("mirror"), box.has("arms") ? box.get("arms").getAsString() : null, box.has("cell") ? numbers(box.getAsJsonArray("cell")) : null));
				}

				return Optional.of(new Cut(flaps, boxes));
			} catch (Exception error) {
				SaberCraft.LOGGER.warn("Could not read the clothes {}: {}", file, error.toString());
				return Optional.empty();
			}
		});
	}

	private static float[] numbers(JsonArray array) {
		float[] all = new float[array.size()];

		for (int i = 0; i < all.length; i++) {
			all[i] = array.get(i).getAsFloat();
		}

		return all;
	}

	/** The clothes cut for a figure with classic or with slim arms; {@code use} keeps the figure and the player's own hand apart. */
	static @Nullable ClothesModel model(Identifier clothes, boolean slim, String use) {
		Cut cut = cut(clothes.getPath()).orElse(null);
		return cut == null ? null : MODELS.computeIfAbsent(clothes + (slim ? "/slim/" : "/wide/") + use, key -> ClothesModel.of(cut, slim));
	}

	private static boolean slim(AbstractClientPlayer player) {
		return player.getSkin().model() == PlayerModelType.SLIM;
	}

	/** The player's own hand in front of the eyes: the sleeve over it. */
	public static void hand(PoseStack pose, SubmitNodeCollector collector, int light, boolean right) {
		AbstractClientPlayer player = Minecraft.getInstance().player;
		OutfitClient.Look look = player == null ? null : OutfitClient.look(player.getUUID());

		if (look == null || look.clothes() == null) {
			return;
		}

		ClothesModel model = model(look.clothes(), slim(player), "hand");

		if (model != null) {
			ModelPart arm = right ? model.rightArm : model.leftArm;
			arm.resetPose();
			arm.visible = true;
			arm.zRot = right ? 0.1F : -0.1F;
			collector.submitModelPart(arm, pose, RenderTypes.entityCutout(texture(look.clothes())), light, OverlayTexture.NO_OVERLAY, null);
		}
	}

	/** The sleeve of an arm that is drawn by itself (see {@code Climbing}), or null without clothes. */
	public static @Nullable ModelPart sleeve(AbstractClientPlayer player, boolean right) {
		OutfitClient.Look look = OutfitClient.look(player.getUUID());
		ClothesModel model = look == null || look.clothes() == null ? null : model(look.clothes(), slim(player), "hand");
		return model == null ? null : right ? model.rightArm : model.leftArm;
	}
}
