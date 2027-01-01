package com.phiro.sabercraft.client.voyage.ui;

/**
 * Phase 34: what lies on a trader's table, painted so that one knows it at a glance: an oil can, a
 * radio, a vial, a glass for the lamp, a burner, a drink. Every picture sits in a field from -10 to
 * 10 and is as sharp in a row of the list as it is large beside it.
 */
final class WarePicture {
	private static final int DARK = 0xFF0A1A1E;
	private static final int BRASS = 0xFFD9A24A;
	private static final int BRASS_LOW = 0xFF8A5A24;
	private static final int STEEL = 0xFF8FA2A6;
	private static final int STEEL_LOW = 0xFF44565C;
	private static final int BONE = 0xFFE9DEC4;
	private static final int BACTA = 0xFF5FD8D0;
	private static final int BACTA_LOW = 0xFF1F8A92;
	/** The clothes: cloth, its shade, trim. */
	private static final java.util.Map<String, int[]> CLOTH = java.util.Map.of(
			"wanderer", new int[] {0xFFC9AE7C, 0xFF8E7448, 0xFF6B3F2A},
			"scout", new int[] {0xFF5E8C86, 0xFF2F5552, 0xFFE2B25A},
			"sentinel", new int[] {0xFF40566E, 0xFF223244, 0xFFD8C9A0},
			"twilight", new int[] {0xFF7A4F8E, 0xFF3B2A5C, 0xFFF0A06A},
			"shadow", new int[] {0xFF2B2E36, 0xFF121419, 0xFFB43A32});

	private WarePicture() {
	}

	/** Paints it round x, y; s is half its height. Returns whether there is a picture of it. */
	static boolean draw(Ink ink, String id, float x, float y, float s, float time) {
		ink.push().move(x, y).scale(s / 10.0F);

		try {
			return one(ink, id, time);
		} finally {
			ink.pop();
		}
	}

	private static boolean one(Ink ink, String id, float time) {
		if (id.startsWith("outfit.")) {
			cloth(ink, id.substring(7));
			return true;
		}

		if (id.startsWith("paint.")) {
			LooksSheet.paint(ink, Integer.parseInt(id.substring(6)), 0.0F, 0.5F, 6.0F, time);
			return true;
		}

		if (id.startsWith("map.")) {
			map(ink, id.substring(4));
			return true;
		}

		switch (id) {
			case "oil" -> oil(ink, time);
			case "up.call" -> radio(ink, time);
			case "bacta" -> vial(ink, 0.0F, 0.0F, 1.0F, time);
			case "bacta.2" -> bag(ink, 2, time);
			case "bacta.3" -> bag(ink, 3, time);
			case "up.lamp" -> glass(ink, false, time);
			case "up.lamp2" -> glass(ink, true, time);
			case "up.speeder.engine" -> burner(ink, time);
			case "up.speeder.grip" -> rudder(ink);
			case "up.speeder.shield" -> bumper(ink, time);
			case "hilt.rey" -> hilt(ink, 0xFFB89A6A, 0xFF6E5638, false, true);
			case "hilt.crossguard" -> hilt(ink, 0xFF8A8F96, 0xFF3A3E46, true, false);
			case "hilt.dark_lord" -> hilt(ink, 0xFF4A4E56, 0xFF15171B, false, false);
			case "drink.1" -> tall(ink, time);
			case "drink.2" -> mug(ink, 0xFFE8803A, 0xFFB04C1E, true, time);
			case "drink.3" -> mug(ink, 0xFFF2EEE2, 0xFFC9C4B4, false, time);
			case "rumour" -> rumour(ink, time);
			default -> {
				return false;
			}
		}

		return true;
	}

	private static void box(Ink ink, float x0, float y0, float x1, float y1, int left, int right) {
		ink.quad(x0, y0, left, x1, y0, right, x1, y1, right, x0, y1, left);
	}

	private static void oil(Ink ink, float time) {
		ink.arc(-7.0F, 2.6F, 3.4F, 90.0F, 270.0F, 1.1F, BRASS_LOW);
		// The spout and the drop that falls from it.
		ink.quad(2.6F, -0.6F, BRASS, 8.6F, -7.2F, BRASS, 9.4F, -6.4F, BRASS_LOW, 3.6F, 2.0F, BRASS_LOW);
		float fall = time * 0.55F % 1.0F;
		ink.spot(9.2F, -5.6F + fall * 9.0F, 0.7F * (1.0F - fall * 0.3F), Ink.tone(0xFFD27A, 1.0F - fall));
		ink.quad(-4.4F, -2.4F, BRASS, 2.4F, -2.4F, BRASS_LOW, 4.4F, 9.0F, BRASS_LOW, -7.0F, 9.0F, BRASS);
		box(ink, -2.6F, -5.4F, 0.6F, -2.2F, BRASS, BRASS_LOW);
		box(ink, -3.4F, -6.8F, 1.4F, -5.2F, 0xFFF0C77A, BRASS);
		// A label with a flame.
		ink.quad(-4.4F, 1.0F, BONE, 1.8F, 1.0F, BONE, 2.4F, 6.6F, BONE, -5.0F, 6.6F, BONE);
		ink.area(new float[] {-1.5F, 1.6F, 0.0F, 4.2F, -0.4F, 5.6F, -1.5F, 6.1F, -2.6F, 5.6F, -3.0F, 4.2F}, 0xFFC2521E);
		ink.line(-5.4F, 7.9F, -4.0F, -1.0F, 0.7F, Ink.tone(0xFFFFFF, 0.35F));
	}

	private static void radio(Ink ink, float time) {
		ink.line(3.0F, -4.0F, 5.4F, -9.6F, 0.8F, STEEL);
		ink.spot(5.4F, -9.6F, 0.8F, 0xFFFF7A4A);
		ink.glass(-5.0F, -5.0F, 5.0F, 9.4F, 1.4F, 0xFF55676C, 0xFF232F33);
		ink.edge(-5.0F, -5.0F, 5.0F, 9.4F, 1.4F, Ink.tone(0xBFD2D4, 0.5F));

		for (int i = 0; i < 4; i++) {
			ink.line(-3.4F, 2.6F + i * 1.5F, 3.4F, 2.6F + i * 1.5F, 0.6F, DARK);
		}

		ink.glass(-3.6F, -3.6F, 3.6F, 1.0F, 0.6F, 0xFF103A3A, 0xFF0A2426);
		float beat = 0.5F + 0.5F * (float) Math.sin(time * 5.0F);

		for (int i = 0; i < 5; i++) {
			float h = 0.5F + 1.2F * Math.abs((float) Math.sin(time * 3.0F + i * 1.7F));
			ink.line(-2.4F + i * 1.2F, -1.3F - h, -2.4F + i * 1.2F, -1.3F + h, 0.5F, 0xFF7FF0D8);
		}

		ink.arc(5.4F, -9.6F, 2.4F, -60.0F, 60.0F, 0.5F, Ink.tone(0xFFB07A, 0.3F + 0.5F * beat));
		ink.arc(5.4F, -9.6F, 2.4F, 120.0F, 240.0F, 0.5F, Ink.tone(0xFFB07A, 0.3F + 0.5F * beat));
	}

	private static void vial(Ink ink, float x, float y, float s, float time) {
		ink.push().move(x, y).scale(s);
		box(ink, -3.0F, -9.0F, 3.0F, -6.4F, STEEL, STEEL_LOW);
		box(ink, -3.0F, 6.8F, 3.0F, 9.2F, STEEL, STEEL_LOW);
		box(ink, -2.6F, -6.4F, 2.6F, 6.8F, Ink.tone(0xCFEFF0, 0.35F), Ink.tone(0x8FC4C8, 0.35F));
		float top = -3.6F + 0.3F * (float) Math.sin(time * 1.6F);
		box(ink, -2.6F, top, 2.6F, 6.8F, BACTA, BACTA_LOW);
		ink.glow(0.0F, 2.0F, 7.0F, Ink.tone(0x5FD8D0, 0.35F));

		for (int i = 0; i < 3; i++) {
			float up = (time * 0.35F + i * 0.37F) % 1.0F;
			ink.spot(-1.2F + i * 1.2F, 6.0F - up * 9.0F, 0.35F, Ink.tone(0xE8FFFF, 0.8F * (1.0F - up)));
		}

		box(ink, -0.6F, -0.6F, 0.6F, 3.8F, 0xFFFFFFFF, 0xFFFFFFFF);
		box(ink, -2.1F, 1.0F, 2.1F, 2.2F, 0xFFFFFFFF, 0xFFFFFFFF);
		ink.line(-1.9F, -5.6F, -1.9F, 6.0F, 0.5F, Ink.tone(0xFFFFFF, 0.6F));
		ink.pop();
	}

	private static void bag(Ink ink, int vials, float time) {
		for (int i = 0; i < vials; i++) {
			vial(ink, (i - (vials - 1) / 2.0F) * 5.2F, -3.4F, 0.62F, time + i);
		}

		ink.arc(0.0F, -1.0F, 9.0F, 200.0F, 340.0F, 0.8F, 0xFF7A4A2C);
		ink.glass(-9.0F, -1.0F, 9.0F, 9.4F, 1.6F, 0xFFA8683C, 0xFF5E3620);
		ink.edge(-9.0F, -1.0F, 9.0F, 9.4F, 1.6F, Ink.tone(0xF0C79A, 0.5F));
		ink.line(-8.0F, 2.6F, 8.0F, 2.6F, 0.5F, Ink.tone(0xF0C79A, 0.6F));
		ink.spot(0.0F, 5.8F, 2.5F, BONE);
		box(ink, -0.5F, 4.1F, 0.5F, 7.5F, 0xFFC2402E, 0xFFC2402E);
		box(ink, -1.7F, 5.3F, 1.7F, 6.3F, 0xFFC2402E, 0xFFC2402E);
	}

	private static void glass(Ink ink, boolean tower, float time) {
		float beat = 0.9F + 0.1F * (float) Math.sin(time * 7.0F);
		ink.glow(0.0F, 0.6F, tower ? 13.0F : 9.0F, Ink.tone(0xFFC86A, (tower ? 0.55F : 0.4F) * beat));

		if (tower) {
			for (int i = 0; i < 2; i++) {
				float way = i == 0 ? -1.0F : 1.0F;
				ink.quad(way * 4.0F, -1.4F, Ink.tone(0xFFE6A8, 0.75F), way * 15.0F, -5.0F, Ink.tone(0xFFE6A8, 0.0F), way * 15.0F, 6.0F, Ink.tone(0xFFE6A8, 0.0F), way * 4.0F, 2.6F, Ink.tone(0xFFE6A8, 0.75F));
			}
		}

		ink.arc(0.0F, -6.6F, 2.6F, 180.0F, 360.0F, 0.9F, STEEL);
		ink.quad(-2.4F, -7.2F, STEEL, 2.4F, -7.2F, STEEL_LOW, 4.8F, -4.8F, STEEL_LOW, -4.8F, -4.8F, STEEL);
		box(ink, -4.2F, 6.6F, 4.2F, 9.4F, STEEL, STEEL_LOW);
		ink.quad(-3.8F, -4.8F, Ink.tone(0xFFF2D0, 0.5F), 3.8F, -4.8F, Ink.tone(0xFFD088, 0.5F), 4.8F, 6.6F, Ink.tone(0xFFB85A, 0.5F), -4.8F, 6.6F, Ink.tone(0xFFE2A4, 0.5F));

		if (tower) {
			// Ground in rings, as the glass of a lighthouse is.
			for (int i = 0; i < 7; i++) {
				float w = 3.9F + 0.13F * i;
				ink.line(-w, -3.8F + i * 1.6F, w, -3.8F + i * 1.6F, 0.5F, Ink.tone(0xFFFFFF, 0.75F));
			}

			ink.ring(0.0F, 1.0F, 2.1F, 0.6F, Ink.tone(0xFFFFFF, 0.9F));
		} else {
			ink.line(-2.8F, -3.6F, -3.4F, 5.2F, 0.8F, Ink.tone(0xFFFFFF, 0.65F));
		}

		ink.area(new float[] {0.0F, -2.2F * beat, 1.5F, 1.4F, 1.1F, 3.2F, 0.0F, 3.9F, -1.1F, 3.2F, -1.5F, 1.4F}, 0xFFFFE7A6);
	}

	private static void burner(Ink ink, float time) {
		for (int i = 0; i < 2; i++) {
			float y = i == 0 ? -4.4F : 4.0F;
			float long0 = 5.0F + (float) Math.sin(time * 23.0F + i) * 0.9F;
			ink.glow(-7.0F, y, 6.5F, Ink.tone(0xFF9A3A, 0.6F));
			ink.area(new float[] {-4.4F, y - 1.9F, -4.4F - long0, y, -4.4F, y + 1.9F}, 0xFFFFB45A);
			ink.area(new float[] {-4.4F, y - 1.0F, -4.4F - long0 * 0.55F, y, -4.4F, y + 1.0F}, 0xFFFFF3D0);
			ink.quad(-5.0F, y - 3.0F, STEEL, 0.0F, y - 2.2F, STEEL, 0.0F, y + 2.2F, STEEL_LOW, -5.0F, y + 3.0F, STEEL_LOW);
			ink.quad(0.0F, y - 2.6F, 0xFFC4663A, 7.0F, y - 2.6F, 0xFFC4663A, 7.0F, y + 2.6F, 0xFF6E3018, 0.0F, y + 2.6F, 0xFF6E3018);
			ink.line(2.0F, y - 2.5F, 2.0F, y + 2.5F, 0.6F, DARK);
			ink.line(4.4F, y - 2.5F, 4.4F, y + 2.5F, 0.6F, DARK);
			box(ink, 7.0F, y - 1.2F, 9.4F, y + 1.2F, STEEL, STEEL_LOW);
		}

		box(ink, 1.0F, -2.0F, 6.0F, 1.6F, STEEL_LOW, DARK);
	}

	private static void rudder(Ink ink) {
		box(ink, -9.0F, 3.6F, 9.0F, 6.0F, STEEL, STEEL_LOW);

		for (int i = 0; i < 2; i++) {
			float x = i == 0 ? -7.4F : 1.6F;
			ink.quad(x + 2.6F, -8.6F, 0xFF7FB2AA, x + 5.6F, -8.0F, 0xFF4C7F78, x + 6.0F, 3.6F, 0xFF2F5552, x, 3.6F, 0xFF5E8C86);
			ink.quad(x + 4.2F, -5.0F, 0xFFE2B25A, x + 5.7F, -4.8F, 0xFFE2B25A, x + 5.9F, 1.0F, 0xFFB07A2E, x + 4.0F, 1.0F, 0xFFB07A2E);
			ink.spot(x + 3.0F, 4.8F, 0.8F, DARK);
		}

		ink.arc(0.0F, 4.6F, 9.0F, 20.0F, 70.0F, 0.6F, Ink.tone(0xFFE7BF, 0.7F));
		ink.arc(0.0F, 4.6F, 9.0F, 110.0F, 160.0F, 0.6F, Ink.tone(0xFFE7BF, 0.7F));
	}

	private static void bumper(Ink ink, float time) {
		float beat = 0.5F + 0.5F * (float) Math.sin(time * 2.4F);

		for (int i = 0; i < 3; i++) {
			ink.arc(-5.0F, 0.0F, 9.0F + i * 2.1F, -52.0F, 52.0F, 0.9F, Ink.tone(0x7FE0F0, 0.85F - i * 0.25F - 0.15F * beat));
		}

		ink.quad(-6.0F, -6.4F, STEEL, 0.0F, -4.0F, STEEL, 0.0F, 4.0F, STEEL_LOW, -6.0F, 6.4F, STEEL_LOW);
		box(ink, -9.0F, -4.0F, -6.0F, 4.0F, 0xFFC4663A, 0xFF8A3E20);
		ink.ring(-2.6F, 0.0F, 1.7F, 0.7F, 0xFF7FE0F0);
		ink.spot(-2.6F, 0.0F, 0.9F, 0xFFE8FFFF);
	}

	private static void hilt(Ink ink, int light, int dark, boolean cross, boolean wrapped) {
		ink.push().turn(38.0F);
		box(ink, -1.7F, -8.6F, 1.7F, 9.4F, light, dark);
		box(ink, -2.2F, -9.6F, 2.2F, -7.6F, STEEL, STEEL_LOW);
		box(ink, -2.1F, 8.2F, 2.1F, 10.0F, STEEL, STEEL_LOW);

		if (cross) {
			box(ink, -5.4F, -6.8F, 5.4F, -4.6F, light, dark);
			box(ink, -6.2F, -7.2F, -5.0F, -4.2F, STEEL, STEEL_LOW);
			box(ink, 5.0F, -7.2F, 6.2F, -4.2F, STEEL, STEEL_LOW);
			ink.spot(0.0F, -2.6F, 0.8F, 0xFFE0482E);
		} else if (wrapped) {
			for (int i = 0; i < 6; i++) {
				ink.line(-1.7F, -3.4F + i * 1.8F, 1.7F, -4.6F + i * 1.8F, 0.6F, 0xFF4A3826);
			}
		} else {
			ink.quad(-1.7F, -7.6F, DARK, 2.6F, -6.0F, DARK, 2.6F, -3.8F, DARK, -1.7F, -3.8F, DARK);
			ink.spot(0.6F, -1.8F, 0.7F, 0xFFE0482E);
		}

		for (int i = 0; i < (wrapped ? 0 : 5); i++) {
			ink.line(-1.3F, 0.6F + i * 1.5F, 1.3F, 0.6F + i * 1.5F, 0.6F, DARK);
		}

		ink.pop();
	}

	private static void tall(Ink ink, float time) {
		ink.quad(-4.0F, -8.0F, Ink.tone(0xD8F4FF, 0.35F), 4.0F, -8.0F, Ink.tone(0xA8D0E0, 0.35F), 3.0F, 8.4F, Ink.tone(0xA8D0E0, 0.4F), -3.0F, 8.4F, Ink.tone(0xD8F4FF, 0.4F));
		ink.quad(-3.6F, -4.6F, Ink.tone(0x8FE0F0, 0.9F), 3.6F, -4.6F, Ink.tone(0x4FA8C8, 0.9F), 2.7F, 7.4F, Ink.tone(0x2F7AA0, 0.95F), -2.7F, 7.4F, Ink.tone(0x6FC8E0, 0.95F));
		ink.quad(-2.4F, -4.0F, Ink.tone(0xFFFFFF, 0.6F), 0.4F, -4.8F, Ink.tone(0xFFFFFF, 0.5F), 1.2F, -2.0F, Ink.tone(0xFFFFFF, 0.3F), -1.6F, -1.2F, Ink.tone(0xFFFFFF, 0.4F));
		ink.line(1.4F, -4.0F, 4.6F, -9.6F, 0.7F, 0xFF4E8A4A);

		for (int i = 0; i < 3; i++) {
			float up = (time * 0.5F + i * 0.33F) % 1.0F;
			ink.spot(-1.4F + i * 1.3F, 6.4F - up * 9.6F, 0.35F, Ink.tone(0xFFFFFF, 0.7F * (1.0F - up)));
		}

		ink.line(-3.3F, -6.8F, -2.6F, 7.0F, 0.5F, Ink.tone(0xFFFFFF, 0.7F));
	}

	private static void mug(Ink ink, int light, int dark, boolean hot, float time) {
		ink.arc(5.6F, 2.4F, 3.0F, -90.0F, 90.0F, 1.2F, 0xFFB8794A);
		ink.quad(-6.0F, -2.8F, 0xFFD89A66, 6.0F, -2.8F, 0xFF9A5E38, 5.0F, 9.0F, 0xFF7A4626, -5.0F, 9.0F, 0xFFB8794A);
		ink.push().move(0.0F, -2.8F).scale(1.0F, 0.3F);
		ink.spot(0.0F, 0.0F, 6.0F, 0xFFE8B48A);
		ink.disc(0.0F, 0.0F, 5.0F, light, dark);
		ink.pop();

		if (hot) {
			for (int i = 0; i < 3; i++) {
				float x = -2.6F + i * 2.6F;
				float sway = (float) Math.sin(time * 1.8F + i) * 0.8F;
				ink.line(x, -4.6F, Ink.tone(0xFFFFFF, 0.5F), x + sway, -7.2F, Ink.tone(0xFFFFFF, 0.3F), 0.8F);
				ink.line(x + sway, -7.2F, Ink.tone(0xFFFFFF, 0.3F), x - sway * 0.4F, -9.8F, Ink.tone(0xFFFFFF, 0.0F), 0.8F);
			}
		} else {
			ink.spot(-1.6F, -3.1F, 0.6F, 0xFFFFFFFF);
			ink.spot(1.4F, -2.6F, 0.5F, 0xFFFFFFFF);
		}

		ink.line(-5.2F, 2.0F, 5.2F, 2.0F, 0.7F, Ink.tone(0x3A1E0E, 0.4F));
	}

	private static void rumour(Ink ink, float time) {
		ink.area(new float[] {-3.0F, 4.6F, -6.4F, 9.4F, 1.4F, 4.6F}, BONE);
		ink.glass(-9.4F, -7.6F, 9.4F, 5.0F, 2.4F, BONE, 0xFFCFC2A2);

		for (int i = 0; i < 3; i++) {
			float jump = Math.max(0.0F, (float) Math.sin(time * 3.2F - i * 0.7F)) * 1.0F;
			ink.spot(-4.6F + i * 4.6F, -1.2F - jump, 1.3F, 0xFF4A3A26);
		}
	}

	private static void map(Ink ink, String where) {
		int sea = where.equals("basin") ? 0xFFD8C08A : where.equals("heights") ? 0xFF9AA87E : 0xFFCBB38A;
		// Three folds.
		ink.quad(-9.4F, -7.0F, sea, -3.2F, -8.6F, Ink.mix(sea, 0xFF000000, 0.1F), -3.2F, 6.6F, Ink.mix(sea, 0xFF000000, 0.2F), -9.4F, 8.4F, sea);
		ink.quad(-3.2F, -8.6F, Ink.mix(sea, 0xFFFFFFFF, 0.14F), 3.2F, -7.0F, sea, 3.2F, 8.4F, sea, -3.2F, 6.6F, Ink.mix(sea, 0xFFFFFFFF, 0.1F));
		ink.quad(3.2F, -7.0F, Ink.mix(sea, 0xFF000000, 0.08F), 9.4F, -8.6F, Ink.mix(sea, 0xFF000000, 0.2F), 9.4F, 6.6F, Ink.mix(sea, 0xFF000000, 0.26F), 3.2F, 8.4F, Ink.mix(sea, 0xFF000000, 0.1F));
		int line = 0xFF5A4024;

		switch (where) {
			case "town" -> {
				for (float[] house : new float[][] {{-7.6F, -2.0F}, {-1.6F, -3.2F}, {-1.0F, 2.6F}, {5.0F, -1.6F}}) {
					ink.path(new float[] {house[0] - 1.3F, house[1] + 1.6F, house[0] - 1.3F, house[1] - 0.4F, house[0], house[1] - 1.8F, house[0] + 1.3F, house[1] - 0.4F, house[0] + 1.3F, house[1] + 1.6F}, true, 0.5F, line);
				}
			}
			case "basin" -> {
				for (int i = 0; i < 3; i++) {
					ink.path(new float[] {-8.0F, -4.0F + i * 3.6F, -4.0F, -5.0F + i * 3.6F, 0.0F, -3.6F + i * 3.6F, 4.0F, -5.0F + i * 3.6F, 8.0F, -4.2F + i * 3.6F}, false, 0.5F, line);
				}
			}
			default -> ink.path(new float[] {-8.0F, 3.6F, -5.0F, -3.0F, -3.0F, 1.0F, 0.6F, -5.0F, 3.6F, 1.6F, 5.4F, -1.4F, 8.0F, 3.2F}, false, 0.6F, line);
		}

		ink.line(4.2F, 2.6F, 7.2F, 5.4F, 0.9F, 0xFFC2321E);
		ink.line(7.2F, 2.6F, 4.2F, 5.4F, 0.9F, 0xFFC2321E);
	}

	/** A piece of clothing as it hangs: each has its own cut. */
	private static void cloth(Ink ink, String which) {
		int[] c = CLOTH.getOrDefault(which, CLOTH.get("wanderer"));

		switch (which) {
			case "scout" -> {
				// A short jacket with pockets, trousers, boots.
				ink.quad(-3.4F, 1.4F, c[1], 3.4F, 1.4F, c[1], 4.0F, 7.0F, 0xFF4A4034, -4.0F, 7.0F, 0xFF5E5344);
				ink.fill(-0.35F, 3.0F, 0.35F, 7.4F, DARK);
				box(ink, -4.6F, 6.8F, -0.5F, 9.4F, 0xFF6B4A30, 0xFF4A3020);
				box(ink, 0.5F, 6.8F, 4.6F, 9.4F, 0xFF6B4A30, 0xFF4A3020);
				ink.quad(-4.0F, -7.0F, c[0], -7.8F, -4.6F, c[0], -7.0F, 2.0F, c[1], -4.4F, 1.4F, c[1]);
				ink.quad(4.0F, -7.0F, c[0], 7.8F, -4.6F, c[1], 7.0F, 2.0F, c[1], 4.4F, 1.4F, c[1]);
				ink.quad(-4.4F, -7.4F, c[0], 4.4F, -7.4F, c[0], 4.6F, 2.4F, c[1], -4.6F, 2.4F, c[1]);
				ink.quad(-2.0F, -8.6F, c[2], 2.0F, -8.6F, c[2], 2.8F, -5.8F, c[2], -2.8F, -5.8F, c[2]);
				box(ink, -3.8F, -2.6F, -1.0F, 0.0F, c[1], c[1]);
				box(ink, 1.0F, -2.6F, 3.8F, 0.0F, c[1], c[1]);
				ink.line(-4.4F, -6.4F, 4.4F, 1.4F, 0.8F, 0xFF6B4A30);
			}
			case "sentinel" -> {
				// A long double-breasted coat with a stand-up collar.
				sleeves(ink, c, 3.4F);
				ink.quad(-4.2F, -7.0F, c[0], 4.2F, -7.0F, c[0], 6.0F, 9.0F, c[1], -6.0F, 9.0F, c[1]);
				ink.quad(-3.4F, -9.6F, c[1], 3.4F, -9.6F, c[1], 4.0F, -6.2F, c[0], -4.0F, -6.2F, c[0]);
				ink.line(0.9F, -6.0F, 1.6F, 9.0F, 0.5F, DARK);

				for (int i = 0; i < 3; i++) {
					ink.spot(-1.3F, -4.0F + i * 2.2F, 0.55F, c[2]);
					ink.spot(2.5F, -4.0F + i * 2.2F, 0.55F, c[2]);
				}

				box(ink, -4.8F, 2.2F, 5.0F, 3.4F, 0xFF6B4A30, 0xFF4A3020);
				box(ink, -0.4F, 1.9F, 1.6F, 3.7F, c[2], c[2]);
				ink.quad(-6.2F, -7.2F, c[2], -3.6F, -7.6F, c[2], -3.8F, -6.2F, c[2], -6.6F, -5.6F, c[2]);
				ink.quad(6.2F, -7.2F, c[2], 3.6F, -7.6F, c[2], 3.8F, -6.2F, c[2], 6.6F, -5.6F, c[2]);
			}
			case "twilight" -> {
				// A flowing robe that goes from violet to orange like the evening sky.
				ink.quad(-3.6F, -7.0F, c[0], -9.4F, -0.6F, c[1], -7.4F, 4.8F, c[2], -3.0F, 0.0F, c[1]);
				ink.quad(3.6F, -7.0F, c[0], 9.4F, -0.6F, c[1], 7.4F, 4.8F, c[2], 3.0F, 0.0F, c[1]);
				ink.quad(-3.8F, -7.4F, c[1], 3.8F, -7.4F, c[1], 4.2F, 1.6F, c[0], -4.2F, 1.6F, c[0]);
				ink.quad(-4.0F, 1.6F, c[0], 4.0F, 1.6F, c[0], 6.6F, 9.4F, c[2], -6.6F, 9.4F, c[2]);
				ink.line(-2.8F, -7.4F, 0.6F, -2.0F, 0.8F, c[2]);
				ink.line(2.8F, -7.4F, -2.4F, 0.8F, 0.8F, c[2]);
				box(ink, -4.2F, 0.6F, 4.2F, 2.2F, c[2], c[2]);

				for (float[] star : new float[][] {{-2.6F, 4.4F}, {1.8F, 3.6F}, {0.0F, 6.2F}, {-4.2F, 7.2F}, {3.6F, 6.6F}}) {
					ink.spot(star[0], star[1], 0.35F, 0xFFFFF0D0);
				}
			}
			case "shadow" -> {
				// A hooded cloak that closes over everything.
				ink.quad(-4.4F, -6.0F, c[0], 4.4F, -6.0F, c[0], 7.6F, 9.4F, c[1], -7.6F, 9.4F, c[1]);
				ink.area(new float[] {0.0F, -9.8F, 3.4F, -8.2F, 4.6F, -4.2F, 2.6F, -2.6F, -2.6F, -2.6F, -4.6F, -4.2F, -3.4F, -8.2F}, c[0]);
				ink.area(new float[] {0.0F, -8.2F, 2.2F, -6.8F, 2.6F, -4.2F, 1.4F, -3.2F, -1.4F, -3.2F, -2.6F, -4.2F, -2.2F, -6.8F}, 0xFF050608);
				ink.line(0.0F, -2.6F, 0.6F, 9.4F, 0.6F, DARK);
				ink.spot(0.0F, -2.2F, 1.0F, c[2]);
				ink.line(-7.4F, 8.8F, 7.4F, 8.8F, 0.5F, c[2]);
				ink.line(-3.4F, 0.0F, -5.0F, 8.6F, 0.4F, Ink.tone(0x6A7080, 0.6F));
				ink.line(3.6F, 0.0F, 5.0F, 8.6F, 0.4F, Ink.tone(0x6A7080, 0.6F));
			}
			default -> {
				// A wide robe with a hood on the back, a scarf and a cord.
				sleeves(ink, c, 4.6F);
				ink.quad(-4.2F, -6.6F, c[0], 4.2F, -6.6F, c[0], 6.2F, 9.2F, c[1], -6.2F, 9.2F, c[1]);
				ink.area(new float[] {-4.4F, -6.4F, -2.6F, -9.4F, 2.6F, -9.4F, 4.4F, -6.4F, 2.4F, -4.4F, -2.4F, -4.4F}, c[1]);
				ink.area(new float[] {-3.4F, -6.6F, 3.4F, -6.6F, 2.6F, -4.0F, 0.0F, -3.0F, -2.6F, -4.0F}, c[2]);
				ink.quad(0.4F, -4.0F, c[2], 2.6F, -4.2F, c[2], 2.9F, 0.6F, c[2], 1.0F, 0.8F, c[2]);
				ink.line(-4.9F, 1.8F, 4.9F, 1.8F, 0.9F, 0xFFE9DEC4);
				ink.line(-1.0F, 1.8F, -1.8F, 5.6F, 0.6F, 0xFFE9DEC4);
				ink.line(0.0F, 2.0F, 0.0F, 9.0F, 0.4F, Ink.tone(0x3A2A18, 0.5F));
			}
		}
	}

	private static void sleeves(Ink ink, int[] c, float wide) {
		ink.quad(-4.0F, -6.8F, c[0], -6.0F, -6.0F, c[0], -6.4F - wide * 0.5F, 2.6F, c[1], -6.4F + wide * 0.5F, 3.2F, c[1]);
		ink.quad(4.0F, -6.8F, c[0], 6.0F, -6.0F, c[1], 6.4F + wide * 0.5F, 2.6F, c[1], 6.4F - wide * 0.5F, 3.2F, c[1]);
	}
}
