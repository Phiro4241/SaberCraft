package com.phiro.sabercraft.client.planet.prop;

import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.phiro.sabercraft.client.character.Clothes;
import com.phiro.sabercraft.client.interior.tiles.ClothesTiles;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: a tailor's figure that wears what is for sale: the very boxes and pictures of the clothes ({@link Clothes}), box by box. */
final class ClothesStands {
	static final List<String> NAMES = List.of("wanderer", "scout", "sentinel", "twilight", "shadow");
	/** Where a limb hangs, as with the game's own figure (pixels, y down from the neck). */
	private static final Map<String, float[]> JOINTS = Map.of("head", new float[] {0, 0}, "body", new float[] {0, 0}, "right_arm", new float[] {-5, 2}, "left_arm", new float[] {5, 2}, "right_leg",
			new float[] {-1.9F, 12}, "left_leg", new float[] {1.9F, 12});
	/** From the neck to the soles. */
	private static final float TALL = 24.0F;
	private static final float PIXEL = 0.9375F / 16.0F;

	private ClothesStands() {
	}

	static void register() {
		PropModels.add("clothes_stand", Kit.of(k -> figure(k, NAMES.get(k.kind(NAMES.size())), 1.0F)));
	}

	/** The figure on its round foot, looking south; {@code size} 1 is as tall as a player. */
	static void figure(Kit k, String name, float size) {
		float s = PIXEL * size;
		float foot = 0.05F;
		k.mat(CommonTiles.BOARD_BROWN).lathe(12, 0.24 * size, 0, 0.24 * size, foot * 0.7, 0.21 * size, foot).disc(0, foot, 0, 0.21 * size, 12, true);
		k.mat(CommonTiles.STEEL).bar(0, foot, -0.01, 0, foot + 0.3 * size, -0.01, 0.02, 0.02, 6);
		float up = foot + 0.02F;
		Matrix4f base = new Matrix4f().translation(0.0F, up + TALL * s, 0.0F).scale(s, -s, -s);
		// Of linen: head, trunk and hands.
		k.mat(HomeTiles.LINEN, 0xFFE6D6BC).scale(0.5F);
		plain(k, joint(base, "body"), -4, 0, -2, 8, 12, 4);
		plain(k, joint(base, "right_arm"), -3, -2, -2, 4, 12, 4);
		plain(k, joint(base, "left_arm"), -1, -2, -2, 4, 12, 4);
		plain(k, joint(base, "right_leg"), -2, 0, -2, 4, 12, 4);
		plain(k, joint(base, "left_leg"), -2, 0, -2, 4, 12, 4);
		plain(k, joint(base, "head"), -3, -6.6F, -3, 6, 6, 6);
		k.mat(CommonTiles.BOARD_BROWN);
		plain(k, joint(base, "head"), -1.5F, -7.6F, -1.5F, 3, 1, 3);
		Clothes.Cut cut = Clothes.cut(name).orElse(null);

		if (cut == null) {
			return;
		}

		for (Clothes.Box box : cut.boxes()) {
			if (box.cell() == null) {
				continue;
			}

			Clothes.Flap flap = cut.flaps().get(box.bone());
			Matrix4f at = flap == null ? joint(base, box.bone()) : new Matrix4f(base).translate(flap.x(), flap.y(), flap.z()).rotateX(flap.kind().equals("cape") ? 0.1F : flap.z() < 0.0F ? -0.04F : 0.04F);
			box(k.mat(ClothesTiles.CLOTHES_0 + (int) box.cell()[0]), at, box);
		}
	}

	private static Matrix4f joint(Matrix4f base, String bone) {
		float[] at = JOINTS.get(bone);
		return new Matrix4f(base).translate(at[0], at[1], 0.0F).rotateZ(bone.equals("right_arm") ? 0.14F : bone.equals("left_arm") ? -0.14F : 0.0F);
	}

	private static void plain(Kit k, Matrix4f at, float x, float y, float z, float w, float h, float d) {
		k.b.twoSided(false);
		faces(at, x, y, z, x + w, y + h, z + d, (a, b, c, e, u, v, tw, th) -> k.quad(a, b, c, e, u / 32, v / 32, (u + tw) / 32, (v + th) / 32), 0, 0, (int) w, (int) h, (int) d);
	}

	private static void box(Kit k, Matrix4f at, Clothes.Box box) {
		float x0 = box.at()[0] - box.grow()[0];
		float x1 = box.at()[0] + box.size()[0] + box.grow()[0];
		float y0 = box.at()[1] - box.grow()[1];
		float y1 = box.at()[1] + box.size()[1] + box.grow()[1];
		float z0 = box.at()[2] - box.grow()[2];
		float z1 = box.at()[2] + box.size()[2] + box.grow()[2];
		// (A little inside of each pixel's edge: what lies beside it on the sheet stays out.)
		float in = 0.1F;
		k.b.twoSided(true);
		faces(at, box.mirror() ? x1 : x0, y0, z0, box.mirror() ? x0 : x1, y1, z1,
				(a, b, c, e, u, v, tw, th) -> k.quad(a, b, c, e, (u + in) / 64, (v + in) / 64, (u + tw - in) / 64, (v + th - in) / 64), (int) box.cell()[1], (int) box.cell()[2], (int) box.size()[0],
				(int) box.size()[1], (int) box.size()[2]);
		k.b.twoSided(false);
	}

	private interface Face {
		void at(Vector3f topLeft, Vector3f bottomLeft, Vector3f bottomRight, Vector3f topRight, float u, float v, float w, float h);
	}

	/** The six sides as the game's own boxes have them on their picture. */
	private static void faces(Matrix4f at, float x0, float y0, float z0, float x1, float y1, float z1, Face to, int u, int v, int w, int h, int d) {
		side(at, to, x0, y0, z0, x1, y0, z0, x0, y1, z0, u + d, v + d, w, h);
		side(at, to, x0, y0, z1, x0, y0, z0, x0, y1, z1, u, v + d, d, h);
		side(at, to, x1, y0, z0, x1, y0, z1, x1, y1, z0, u + d + w, v + d, d, h);
		side(at, to, x1, y0, z1, x0, y0, z1, x1, y1, z1, u + 2 * d + w, v + d, w, h);
		side(at, to, x0, y0, z1, x1, y0, z1, x0, y0, z0, u + d, v, w, d);
		side(at, to, x0, y1, z0, x1, y1, z0, x0, y1, z1, u + d + w, v, w, d);
	}

	/** Top left, top right, bottom left. */
	private static void side(Matrix4f at, Face to, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float u, float v, float w, float h) {
		Vector3f a = at.transformPosition(new Vector3f(ax, ay, az));
		Vector3f b = at.transformPosition(new Vector3f(bx, by, bz));
		Vector3f c = at.transformPosition(new Vector3f(cx, cy, cz));
		to.at(a, c, new Vector3f(b).add(c).sub(a), b, u, v, w, h);
	}
}
