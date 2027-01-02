package com.phiro.sabercraft.client.interior;

import static com.phiro.sabercraft.interior.FalconInterior.*;

import org.joml.Vector3f;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;

/**
 * Phase 34: what makes the Falcon a ship people live on: the fields of the game table, a lamp over
 * it, lamps along the walls, cups, cards, books, blankets, pots over the galley's counter, pictures
 * beside the bunks, tools at the engines. Everything lies on furniture that is there or hangs flat on
 * a wall: nobody bumps into it.
 */
final class FalconFittings {
	private static final float Y0 = FLOOR + 1;
	private static final float CXF = (float) CX;
	private static final float CZF = (float) CZ;
	private static final int WARM = 0xFFFFDCA4;

	private FalconFittings() {
	}

	static void build(MeshBuilder b) {
		b.layer(Layer.SOLID).worldLight().white().anim(0).twoSided(false);
		lounge(b);
		quarters(b);
		galley(b);
		engines(b);
		b.layer(Layer.SOLID).worldLight().white().anim(0).twoSided(false);
	}

	/** The fields of the game table: two rings of light and dark ones round a middle. */
	static void board(MeshBuilder b, float x, float y, float z) {
		int fields = 16;
		float[] rings = {0.34F, 0.84F, 1.36F};

		for (int ring = 0; ring < 2; ring++) {
			for (int i = 0; i < fields; i++) {
				float a0 = (i + 0.03F) * Mth.TWO_PI / fields;
				float a1 = (i + 0.97F) * Mth.TWO_PI / fields;
				float r0 = rings[ring] + 0.012F;
				float r1 = rings[ring + 1] - 0.012F;
				boolean light = (i + ring & 1) == 0;
				b.tile(InteriorAtlas.FAL_METAL, 1.0F).colour(light ? 0xFFFFF0D0 : 0xFF3E5650);
				b.polyFacing(java.util.List.of(new Vector3f(x + Mth.cos(a0) * r0, y, z + Mth.sin(a0) * r0), new Vector3f(x + Mth.cos(a1) * r0, y, z + Mth.sin(a1) * r0),
						new Vector3f(x + Mth.cos(a1) * r1, y, z + Mth.sin(a1) * r1), new Vector3f(x + Mth.cos(a0) * r1, y, z + Mth.sin(a0) * r1)), new Vector3f(0, 1, 0));
			}
		}

		b.white();
	}

	/** A point of the hold's round wall (degrees, 0 = east, 90 = south). */
	private static void atWall(MeshBuilder b, float angle, float y, float in) {
		float a = angle * Mth.DEG_TO_RAD;
		b.push().translate(CXF + Mth.cos(a) * ((float) HOLD_WALL - in), y, CZF + Mth.sin(a) * ((float) HOLD_WALL - in)).rotateY(-90.0F - angle);
	}

	private static void lounge(MeshBuilder b) {
		float tx = (float) TABLE_X;
		float tz = (float) TABLE_Z;
		// A lamp on its cable over the table.
		b.tile(InteriorAtlas.FAL_METAL_DARK, 1.0F);
		b.cylinder(new Vector3f(tx, Y0 + 3.2F, tz), new Vector3f(0, 0.8F, 0), 0.02F, 0.02F, 5, 1.0F, false, false);
		b.tile(InteriorAtlas.FAL_PIPE, 1.0F);
		b.cylinder(new Vector3f(tx, Y0 + 2.95F, tz), new Vector3f(0, 0.25F, 0), 0.42F, 0.1F, 14, 2.0F, false, false);
		b.twoSided(true);
		b.cylinder(new Vector3f(tx, Y0 + 2.9F, tz), new Vector3f(0, 0.05F, 0), 0.44F, 0.42F, 14, 2.0F, false, false);
		b.twoSided(false).layer(Layer.GLOW).fullBright().colour(WARM).fit(InteriorAtlas.WHITE);
		b.ring(tx, Y0 + 2.93F, tz, 0.0F, 0.36F, 14, false);
		b.layer(Layer.SOLID).worldLight().white();

		// Lamps on the wall between the doorways, each with a shade that throws its light up and down.
		for (float angle : new float[] {16.0F, 72.0F, 108.0F, 146.0F, 214.0F, 252.0F, 288.0F, 322.0F}) {
			atWall(b, angle, Y0 + 2.28F, 0.0F);
			b.tile(InteriorAtlas.FAL_METAL_DARK, 1.0F);
			b.box(-0.17F, 0.06F, 0.01F, 0.17F, 0.3F, 0.06F, MeshBuilder.ALL & ~MeshBuilder.NORTH);
			b.tile(InteriorAtlas.FAL_METAL, 1.0F);
			b.box(-0.13F, 0.1F, 0.1F, 0.13F, 0.26F, 0.13F);
			b.layer(Layer.GLOW).fullBright().colour(WARM).fit(InteriorAtlas.WHITE);
			b.box(-0.11F, 0.08F, 0.061F, 0.11F, 0.28F, 0.095F, MeshBuilder.UP | MeshBuilder.DOWN | MeshBuilder.EAST | MeshBuilder.WEST);
			b.layer(Layer.SOLID).worldLight().white();
			b.pop();
		}

		// On the table: what is left of the last evening. On the couch: a folded blanket, cushions.
		float top = Y0 + 0.78F;
		DestroyerFittings.thing(b, "cups", 2, tx + 1.05F, top, tz + 1.15F, 35.0F, 0.62F);
		DestroyerFittings.thing(b, "look_cards", 0, tx - 0.55F, top + 0.03F, tz - 1.42F, 200.0F, 0.5F);
		DestroyerFittings.thing(b, "meal", 1, tx - 1.45F, top, tz + 0.55F, 110.0F, 0.75F);
		DestroyerFittings.thing(b, "found_blanket", 0, tx - 2.6F * Mth.cos(0.9F), Y0 + 0.455F, tz - 2.6F * Mth.sin(0.9F), 128.0F, 0.9F);
		// Pictures over the couch.
		atWall(b, 188.0F, Y0 + 1.28F, 0.0F);
		DestroyerFittings.thing(b, "photos", 3, 0.0F, 0.0F, 0.46F, 0.0F, 0.8F);
		b.pop();
	}

	private static void quarters(MeshBuilder b) {
		// Beside the bunks: pictures, a reading lamp at every pillow.
		for (int z : new int[] {22, 25, 28}) {
			for (float y : new float[] {Y0 + 1.1F, Y0 + 2.55F}) {
				b.tile(InteriorAtlas.FAL_METAL_DARK, 1.0F);
				b.box(4.01F, y, z + 0.4F, 4.05F, y + 0.14F, z + 0.6F, MeshBuilder.ALL & ~MeshBuilder.WEST);
				b.layer(Layer.GLOW).fullBright().colour(WARM).fit(InteriorAtlas.WHITE);
				b.box(4.051F, y + 0.03F, z + 0.43F, 4.08F, y + 0.11F, z + 0.57F, MeshBuilder.ALL & ~MeshBuilder.WEST);
				b.layer(Layer.SOLID).worldLight().white();
			}
		}

		DestroyerFittings.thing(b, "books_stack", 1, 8.35F, Y0 + 0.805F, 27.3F, 70.0F, 0.6F);
		DestroyerFittings.thing(b, "lamp_table", 0, 8.72F, Y0 + 0.805F, 27.72F, 0.0F, 0.8F);
		DestroyerFittings.thing(b, "jacket_folded", 0, 6.45F, Y0 + 0.625F, 25.5F, 90.0F, 0.9F);
		DestroyerFittings.thing(b, "found_blanket", 0, 6.45F, Y0 + 0.625F, 22.5F, 90.0F, 1.0F);
		DestroyerFittings.hung(b, "drawings", 1, Direction.EAST, 9.0F, 26.65F, Y0 + 1.25F, 0.85F);
	}

	private static void galley(MeshBuilder b) {
		float top = Y0 + 0.925F;
		DestroyerFittings.thing(b, "kettle", 0, 5.45F, top, 33.35F, 120.0F, 0.85F);
		DestroyerFittings.thing(b, "plates", 0, 5.4F, top, 35.5F, 15.0F, 0.9F);
		DestroyerFittings.thing(b, "cups", 0, 5.55F, top, 34.62F, 80.0F, 0.75F);
		DestroyerFittings.thing(b, "radio", 0, 5.4F, top, 33.98F, 75.0F, 0.75F);
		DestroyerFittings.hung(b, "shelf_crockery", 1, Direction.WEST, 5.0F, 34.9F, Y0 + 1.55F, 0.95F);
		DestroyerFittings.hung(b, "pots_hung", 0, Direction.NORTH, 33.0F, 6.9F, Y0 + 1.45F, 0.85F);
	}

	private static void engines(MeshBuilder b) {
		// The tools on their board, on the round wall across from the machines (its outside: one looks along the radius at it).
		float angle = 73.0F * Mth.DEG_TO_RAD;
		float r = (float) ENGINE_WALL + 0.012F;
		b.push().translate(CXF + Mth.cos(angle) * r, Y0 + 1.15F, CZF + Mth.sin(angle) * r).rotateY(90.0F - 73.0F);
		DestroyerFittings.thing(b, "tool_rack", 0, 0.0F, 0.0F, 0.5F * 0.7F, 0.0F, 0.7F);
		b.pop();
	}
}
