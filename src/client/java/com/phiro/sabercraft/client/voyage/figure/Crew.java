package com.phiro.sabercraft.client.voyage.figure;

import java.util.Map;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;

/**
 * Phase 34: those one knows from the first chapter, in the same clothes, with the same faces (their
 * tiles of old), on the new bones: they blink, speak and do all acts now.
 */
final class Crew {
	private static final int WHITE = 0xFFFFFF;

	private Crew() {
	}

	static void all(Map<String, Figures.Maker> to) {
		to.put("kestrel", v -> kestrel());
		to.put("mira", Crew::mira);
		to.put("dax", Crew::dax);
		to.put("rorrak", v -> rorrak());
		to.put("tamsin", Crew::tamsin);
		to.put("hale", Crew::hale);
	}

	/** A face from the first chapter, with eyes, brows and a mouth that move. */
	private static Wardrobe known(Wardrobe w, int face, int eye, int brow, int mouth, float nose) {
		w.faceColour = WHITE;
		return w.head(face, eye, brow, mouth, nose);
	}

	/** Suit, sleeves and trousers from tiles of old. */
	private static Wardrobe suit(Wardrobe w, int body, int arm, int leg, int tint) {
		return w.trunk(body, body, tint, 0.0F, 1.0F, -0.07F).sleeves(arm, tint, 0.0F, 1.0F).legs(leg, tint, 0.0F, 1.0F);
	}

	private static FigureModel kestrel() {
		Build b = new Build().broad(0.96F);
		b.tempo = 1.08F;
		b.rest = 5;
		b.life = 1.1F;
		Wardrobe w = new Wardrobe(b).colours(0xEEC4A8, 0x95502F, 0x4E8A6A);
		suit(w, InteriorAtlas.STORY_KESTREL_SUIT, InteriorAtlas.STORY_KESTREL_LIMB, InteriorAtlas.STORY_KESTREL_LIMB, WHITE).behind(PeopleTiles.BACK, 0x585D62, 0.003F);
		w.hands(0x2A221E).boots(PeopleTiles.BOOT, 0x2E241E, 0.01F, 0.5F);
		w.collar(PeopleTiles.CANVAS, 0x4A5258, 0.045F, 0.0F).belt(0x33261C, 0.016F, false).pouches(0x4E3626, 0.02F, 1 | 2 | 4 | 8).atBelt("wrench", -0.02F, 0.03F, true);
		w.pad(-1, PeopleTiles.LEATHER, 0x3C444A, 0.012F, 0.04F).pad(1, PeopleTiles.LEATHER, 0x3C444A, 0.012F, 0.04F);
		known(w, InteriorAtlas.STORY_KESTREL_FACE, 0, 0, 0, 0.9F).hair(Wardrobe.PART);
		// The bird on her shoulder.
		w.t.near().on(Rig.PAD_L).tint(0xD8DCE0).tile(InteriorAtlas.STORY_BIRD_SIGN).box(b.armW * 1.18F + 0.012F, -0.02F, -0.045F, b.armW * 1.18F + 0.016F, 0.07F, 0.045F, Tailor.LEFT).all().white();
		return w.done();
	}

	/** {@code plain}: she has torn off the badges of her rank, and her collar is open. */
	private static FigureModel mira(String v) {
		boolean plain = v.equals("plain");
		Build b = new Build().broad(0.95F);
		b.rest = 1;
		b.life = 0.85F;
		b.mood = -0.05F;
		Wardrobe w = new Wardrobe(b).colours(0xA17050, 0x28221E, 0x3A281C);
		suit(w, InteriorAtlas.CREW_REBEL_SUIT, InteriorAtlas.CREW_REBEL_LIMB, InteriorAtlas.CREW_REBEL_LIMB, WHITE).behind(PeopleTiles.BACK, 0xFF8C32, 0.003F);
		w.hands(0x24201E).boots(PeopleTiles.BOOT_SMOOTH, 0x2A2624, 0.01F, 0.55F);
		// The flight vest stands off a little; the hoses of the suit.
		w.t.mid().white().on(Rig.CHEST).part(InteriorAtlas.CREW_REBEL_SUIT, 0.18F, 0.0F, 0.82F, 0.47F).block(-b.chestW * 0.7F, b.torso * 0.52F, b.chestD, b.chestW * 0.7F, b.torso * 1.01F, b.chestD + 0.026F, 0.012F, 0.0F,
				0.01F, 0.0F, Tailor.ALL & ~Tailor.BACK).all();
		w.t.near().tint(0x3A3A3C).tile(PeopleTiles.HOSE).on(Rig.CHEST).bar(-0.06F, b.torso * 0.6F, b.chestD + 0.03F, -b.chestW - 0.01F, b.torso * 0.4F, 0.05F, 0.014F).all();
		w.belt(0x35383C, 0.014F, false);

		if (plain) {
			// The collar lies flat on both sides.
			for (int side = -1; side <= 1; side += 2) {
				w.t.near().tint(0xE07A2E).cloth(PeopleTiles.CANVAS).on(Rig.CHEST).block(side * 0.09F - 0.05F, b.torso * 0.9F, b.chestD + 0.02F, side * 0.09F + 0.05F, b.torso * 1.02F, b.chestD + 0.045F, 0.0F, 0.0F, 0.02F, 0.0F, Tailor.ALL);
			}

			w.t.all().white();
		} else {
			w.collar(PeopleTiles.CANVAS, 0xE07A2E, 0.05F, 0.0F);
			// The badge of her rank: a plate with four studs.
			float x = b.chestW * 0.42F;
			float y = b.torso * 0.76F;
			w.bit(Rig.CHEST, 0xC8CCD0, x - 0.055F, y, b.chestD + 0.024F, x + 0.055F, y + 0.07F, b.chestD + 0.036F);

			for (int i = 0; i < 4; i++) {
				float u = x - 0.024F + i % 2 * 0.048F;
				float h = y + 0.019F + i / 2 * 0.032F;
				w.bit(Rig.CHEST, i < 2 ? 0xC03A2E : 0x2E5AA8, u - 0.014F, h - 0.011F, b.chestD + 0.034F, u + 0.014F, h + 0.011F, b.chestD + 0.044F);
			}
		}

		known(w, InteriorAtlas.STORY_MIRA_FACE, 0, 0, 0, 1.0F).hair(Wardrobe.BUN);
		return w.done();
	}

	/** {@code sock}: with one boot only, the other is wherever he has it. */
	private static FigureModel dax(String v) {
		Build b = new Build();
		b.swagger = 0.8F;
		b.pistol = true;
		b.rest = 3;
		b.life = 1.15F;
		b.mood = 0.25F;
		Wardrobe w = new Wardrobe(b).colours(0xE8BC94, 0x67452E, 0x6E7A4A);
		w.trunk(InteriorAtlas.CREW_SMUGGLER_TORSO, PeopleTiles.BACK, WHITE, 0.0F, 1.0F, -0.07F);
		// (The waistcoat's back is black.)
		w.behind(PeopleTiles.BACK, 0x2E2E32, 0.004F);
		w.sleeves(InteriorAtlas.CREW_SMUGGLER_ARM, WHITE, 0.004F, 0.9F).hands(0);
		w.legs(InteriorAtlas.CREW_SMUGGLER_LEGS, WHITE, 0.0F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x2C221A, 0.012F, 0.86F, v.equals("sock") ? Rig.LEG : 0);
		// The waistcoat hangs open.
		Tailor t = w.t;

		for (int side = -1; side <= 1; side += 2) {
			t.mid().tint(0x2E2E32).cloth(PeopleTiles.CANVAS).on(Rig.CHEST).box(side * 0.085F, b.torso * 0.42F, b.chestD - 0.002F, side * (b.chestW + 0.012F), b.torso * 1.012F, b.chestD + 0.016F);
			t.on(Rig.BELLY).box(side * 0.09F, b.torso * 0.13F, b.bellyD - 0.002F, side * (b.waistW + 0.014F), b.torso * 0.43F, b.bellyD + 0.018F);
			t.near().tint(0x50524E).plain().on(Rig.CHEST).box(side * 0.13F - 0.03F, b.torso * 0.6F, b.chestD + 0.016F, side * 0.13F + 0.03F, b.torso * 0.72F, b.chestD + 0.026F);
		}

		w.belt(0x5A3A20, 0.022F, false).atBelt("holster", -b.hipW - 0.05F, -b.hipD - 0.02F, false);
		known(w, InteriorAtlas.CREW_SMUGGLER_FACE, 1, 1, 0, 1.15F).hair(Wardrobe.MESSY);
		return w.done();
	}

	private static FigureModel rorrak() {
		Build b = new Build().size(1.25F).broad(1.1F);
		b.stride = 1.05F;
		b.tempo = 0.85F;
		b.swagger = 0.7F;
		b.rest = 0;
		b.stoop = 5.0F;
		Wardrobe w = new Wardrobe(b).colours(WHITE, WHITE, 0x4A6A8A);
		w.skinTile = InteriorAtlas.CREW_WOOKIEE_FUR;
		w.earTile = InteriorAtlas.CREW_WOOKIEE_FUR;
		w.handTile = InteriorAtlas.CREW_WOOKIEE_FUR;
		suit(w, InteriorAtlas.CREW_WOOKIEE_TORSO, InteriorAtlas.CREW_WOOKIEE_FUR, InteriorAtlas.CREW_WOOKIEE_FUR, WHITE);
		// (Plain fur at the back; the bandolier goes round.)
		w.hands(0);
		Tailor t = w.t;
		int fur = InteriorAtlas.CREW_WOOKIEE_FUR;

		// Shaggy: fur stands off at the shoulders, forearms, shins and round the neck.
		for (int k = 0; k < 2; k++) {
			float a = b.armW;
			float f = b.foreW;
			t.mid().tint(0xF0E8DC).tile(fur).on(k == 0 ? Rig.PAD_R : Rig.PAD_L).block(-a * 1.2F, -0.15F, -a * 1.2F, a * 1.2F, 0.09F, a * 1.2F, 0.03F, 0.03F, -0.012F, -0.012F, Tailor.ALL);
			t.on(k == 0 ? Rig.FORE_R : Rig.FORE_L).block(-f * 1.1F, -b.fore + 0.02F, -f * 1.1F, f * 1.1F, -0.1F, f * 1.1F, 0.012F, 0.012F, -0.018F, -0.018F, Tailor.ALL);
			t.on(k == 0 ? Rig.SHIN_R : Rig.SHIN_L).block(-b.shinW * 1.12F, -b.leg * 0.43F, -b.shinW * 1.12F, b.shinW * 1.12F, -0.03F, b.shinW * 1.12F, 0.014F, 0.014F, -0.02F, -0.02F, Tailor.ALL);
			t.all().white().on(k == 0 ? Rig.FOOT_R : Rig.FOOT_L).tile(fur).block(-b.footW, -Build.ANKLE * 1.25F, -b.footL * 0.3F, b.footW, 0.02F, b.footL * 0.72F, 0.012F, 0.03F, 0.0F, 0.0F, Tailor.ALL);
		}

		t.mid().tint(0xE8DECE).tile(fur).on(Rig.CHEST).block(-b.chestW * 0.9F, b.torso * 0.86F, -b.chestD - 0.03F, b.chestW * 0.9F, b.torso * 1.06F, b.chestD + 0.03F, 0.05F, 0.03F, -0.02F, 0.0F, Tailor.ALL);
		// The head: the face of old with a brow, a snout with a dark nose, fur falling at both sides.
		w.faceColour = WHITE;
		w.head(InteriorAtlas.CREW_WOOKIEE_FACE, -1, -1, -1, 0.0F);
		float hw = b.headW;
		float d = b.headD;
		float h = b.headH;
		t.mid().on(Rig.HEAD).white().tile(fur).block(-hw * 0.82F, h * 0.58F, d - 0.01F, hw * 0.82F, h * 0.72F, d + 0.045F, 0.02F, 0.01F, 0.0F, 0.02F, Tailor.ALL);
		t.block(-hw * 0.46F, h * 0.12F, d - 0.01F, hw * 0.46F, h * 0.48F, d + 0.085F, 0.02F, 0.02F, 0.0F, 0.01F, Tailor.ALL);
		t.tint(0x2A201C).plain().block(-0.045F, h * 0.36F, d + 0.06F, 0.045F, h * 0.5F, d + 0.105F, 0.01F, 0.0F, 0.0F, 0.0F, Tailor.ALL);
		t.near().tint(0x3A1C18).when(FigureModel.SILENT).box(-hw * 0.32F, h * 0.2F, d + 0.082F, hw * 0.32F, h * 0.225F, d + 0.0875F);
		t.when(FigureModel.SPEAKS).tint(0x4A1C1A).box(-hw * 0.34F, h * 0.12F, d + 0.082F, hw * 0.34F, h * 0.26F, d + 0.089F).tint(0xF0EAD8).box(-hw * 0.3F, h * 0.235F, d + 0.086F, -hw * 0.16F, h * 0.262F, d + 0.092F)
				.box(hw * 0.16F, h * 0.235F, d + 0.086F, hw * 0.3F, h * 0.262F, d + 0.092F).when(FigureModel.ALWAYS);
		w.eyesAt(4, 0.36F, 0.52F, 0.13F);
		t.mid().on(Rig.HEAD).tint(0xE6DAC8).tile(fur).block(-hw * 1.08F, h * 0.7F, -d * 1.1F, hw * 1.08F, h + 0.05F, d * 0.9F, 0.05F, 0.05F, 0.0F, 0.0F, Tailor.ALL);

		for (int side = -1; side <= 1; side += 2) {
			t.block(side * hw * 1.14F - 0.04F, h * -0.18F, -d * 0.8F, side * hw * 1.14F + 0.04F, h * 0.8F, d * 0.55F, 0.01F, 0.03F, 0.012F, 0.04F, Tailor.ALL);
		}

		t.on(Rig.HAIR1).block(-hw * 0.9F, h * -0.2F, -d - 0.09F, hw * 0.9F, h * 0.8F, -d + 0.02F, 0.03F, 0.0F, 0.0F, 0.0F, Tailor.ALL);

		// The bandolier: real pouches over the painted ones.
		for (int i = 0; i < 6; i++) {
			float k = i / 5.0F;
			float x = -b.chestW * 0.78F + b.chestW * 1.5F * k;
			float y = b.torso * (0.93F - 0.72F * k);
			t.near().tint(0xB0B2B0).tile(PeopleTiles.METAL).on(y > b.torso * 0.55F ? Rig.CHEST : y > b.torso * 0.2F ? Rig.BELLY : Rig.PELVIS).box(x - 0.03F, y - 0.034F, b.chestD - 0.01F, x + 0.03F, y + 0.034F, b.chestD + 0.035F);
		}

		t.all().white();
		return w.done();
	}

	/** {@code cell}: as one found her, in the overall they had given her. */
	private static FigureModel tamsin(String v) {
		Build b = new Build().broad(0.93F);
		b.life = 1.05F;
		b.rest = 5;
		Wardrobe w = new Wardrobe(b).colours(0xE2B490, 0x72492E, 0x4E8A5A);
		suit(w, InteriorAtlas.STORY_PRISONER_SUIT, InteriorAtlas.STORY_PRISONER_SUIT, InteriorAtlas.STORY_PRISONER_SUIT, WHITE);

		if (v.equals("cell")) {
			// (The sleeves pushed up, no shoelaces, a number on the chest.)
			w.hands(0).boots(PeopleTiles.SHOE, 0x3A3632, 0.006F, 0.0F).belt(0x6E5A42, 0.01F, true).collar(PeopleTiles.CANVAS, 0x8A6A48, 0.035F, -0.004F);
			known(w, InteriorAtlas.STORY_TAMSIN_FACE, 0, 0, 0, 0.9F).hair(Wardrobe.BOB);
			return w.done();
		}

		w.hands(0).boots(PeopleTiles.BOOT, 0x4A3828, 0.01F, 0.5F);
		// Since then she wears a scout's jacket and scarf over it.
		w.coat(PeopleTiles.JACKET, PeopleTiles.BACK, 0x5F6E58, 0x8A7A5C, 0.02F, 0.075F, 0.0F);
		w.sleeves(PeopleTiles.SLEEVE, 0x5F6E58, 0.014F, 0.72F).cuffs(0x8A7A5C, 0.024F, 0.36F, 0.5F);
		w.scarf(PeopleTiles.LINEN, 0xC9A86A, 0.0F, true).belt(0x4A3626, 0.03F, false).pouches(0x6A5038, 0.03F, 2 | 8);
		known(w, InteriorAtlas.STORY_TAMSIN_FACE, 0, 0, 0, 0.9F).hair(Wardrobe.BOB);
		return w.done();
	}

	private static FigureModel hale(String v) {
		boolean plain = v.equals("plain");
		boolean jacket = v.equals("jacket");
		boolean gown = v.equals("gown") || jacket;
		Build b = new Build().broad(0.95F);
		b.life = gown ? 0.5F : 0.6F;
		b.tempo = gown ? 0.8F : 0.9F;
		b.pistol = !gown;
		b.rest = plain || gown ? 2 : 1;
		Wardrobe w = new Wardrobe(b).colours(0xF6D8C6, 0xD9C99C, 0x6A8AA0);

		if (plain) {
			// Without the uniform: a grey traveller's coat, a plain shirt, the same upright back.
			w.shirt(PeopleTiles.SHIRT, PeopleTiles.BACK, 0xCFC8B8).belt(0x3A302A, 0.01F, false);
			w.legs(PeopleTiles.TROUSERS, 0x3E4146, 0.0F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x26262A, 0.01F, 0.8F);
			w.coat(PeopleTiles.COAT, PeopleTiles.COAT_BACK, 0x626A72, 0x3E4146, 0.024F, 0.08F, 1.4F).sleeves(PeopleTiles.SLEEVE, 0x626A72, 0.018F, 1.0F).hands(0);
			w.collar(PeopleTiles.FELT, 0x626A72, 0.08F, 0.024F).scarf(PeopleTiles.WOOL, 0x7E2E34, 0.3F, true);
		} else if (gown) {
			// Out of the sick bay: its gown, bare shins, his own boots, and later a fisherman's jacket over it.
			w.legs(PeopleTiles.LINEN, 0xDCE4EC, 0.0F, 0.86F).bareLegs(0.6F, false).boots(PeopleTiles.BOOT_SMOOTH, 0x26262A, 0.01F, 0.3F);
			w.trunk(PeopleTiles.GOWN, PeopleTiles.BACK, 0xDCE4EC, 0.014F, 1.02F, 0.02F).skirt(PeopleTiles.LINEN, 0xDCE4EC, 0.018F, 0.46F, 0.035F);

			if (jacket) {
				w.coat(PeopleTiles.COAT, PeopleTiles.COAT_BACK, 0x4E6A62, 0x3E4146, 0.034F, 0.1F, 0.5F).sleeves(PeopleTiles.SLEEVE, 0x4E6A62, 0.022F, 1.0F).hands(0);
				w.collar(PeopleTiles.FELT, 0x4E6A62, 0.07F, 0.026F);
			} else {
				w.sleeves(PeopleTiles.SLEEVE, 0xDCE4EC, 0.018F, 0.45F).bareArm(-1, 0.45F).bareArm(1, 0.45F).hands(0);
			}
		} else {
			w.trunk(InteriorAtlas.CREW_UNIFORM_TUNIC, PeopleTiles.BACK, 0x34343A, 0.0F, 1.0F, -0.07F).sleeves(InteriorAtlas.CREW_UNIFORM_LIMB, 0x34343A, 0.0F, 1.0F).legs(InteriorAtlas.CREW_UNIFORM_LIMB, 0x34343A, 0.0F, 1.0F);
			w.boots(PeopleTiles.BOOT_SMOOTH, 0x1C1C20, 0.012F, 0.9F).hands(0x1E1E22).collar(PeopleTiles.FELT, 0x3A3A40, 0.045F, -0.004F);
			// The rank on his chest keeps its colours.
			w.t.near().on(Rig.CHEST).white().part(InteriorAtlas.CREW_UNIFORM_TUNIC, 0.15F, 0.14F, 0.46F, 0.30F).sheet(-b.chestW * 0.7F, b.torso * 0.69F, -b.chestW * 0.08F, b.torso * 0.86F, b.chestD + 0.003F, true, false).all();
		}

		w.covered = !plain && !gown;
		known(w, InteriorAtlas.STORY_HALE_FACE, 1, 0, 2, 1.05F).hair(Wardrobe.CROP);

		if (!plain && !gown) {
			cap(w, 0x34343A);
		}

		return w.done();
	}

	/** The officers' cap of the first chapter: a flat crown, a short black peak, the disc in front. */
	static void cap(Wardrobe w, int colour) {
		Tailor t = w.t.solid().all().on(Rig.HEAD).tint(colour);
		float g = 0.022F;
		float hw = w.b.headW + g;
		float d = w.b.headD + g;
		float h = w.b.headH;
		t.tile(InteriorAtlas.CREW_CAP).box(-hw, h * 0.79F, -d, hw, h + 0.05F, d, Tailor.FRONT);
		t.part(InteriorAtlas.CREW_CAP, 0.0F, 0.0F, 0.3F, 0.8F).box(-hw, h * 0.79F, -d, hw, h + 0.05F, d, Tailor.LEFT | Tailor.RIGHT | Tailor.BACK);
		t.block(-hw - 0.012F, h + 0.035F, -d - 0.012F, hw + 0.012F, h + 0.066F, d + 0.018F, 0.02F, 0.02F, 0.0F, 0.0F, Tailor.ALL);
		t.mid().tint(0x1C1C20).plain();
		int from = t.quads();
		t.box(-hw + 0.02F, h * 0.79F, d - 0.01F, hw - 0.02F, h * 0.79F + 0.02F, d + 0.07F);
		t.turn(from, 0, 12.0F, 0.0F, h * 0.79F, d);
		t.all().white();
	}
}
