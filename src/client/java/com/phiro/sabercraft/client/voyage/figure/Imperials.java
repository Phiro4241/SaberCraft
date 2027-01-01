package com.phiro.sabercraft.client.voyage.figure;

import java.util.Map;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;

/**
 * Phase 34: the others of a great ship, for the first chapter and the ships one walks about in: who
 * sits at the consoles, the fighters' pilots, the guard of honour, the admiral, and the blade in the
 * shadow. Their colours and signs are those of old (the same tiles), with real pieces over them.
 */
final class Imperials {
	private static final int WHITE = 0xFFFFFF;

	private Imperials() {
	}

	static void all(Map<String, Figures.Maker> to) {
		to.put("tech", v -> tech(Troops.number(v)));
		to.put("ace", v -> ace(Troops.number(v)));
		to.put("honour", v -> honour());
		to.put("admiral", v -> admiral());
		to.put("shadow", v -> shadow());
	}

	/** At the consoles: black, a wide flat helmet with a visor and a microphone, a box of controls on the chest. */
	private static FigureModel tech(int n) {
		Build b = new Build().size(n % 3 == 1 ? 0.97F : 1.0F).broad(0.96F);
		b.rest = n % 2 == 0 ? 2 : 1;
		b.life = 0.8F;
		b.tempo = 0.95F + 0.05F * (n % 3);
		Wardrobe w = new Wardrobe(b).colours(0xD8A888, 0x3A2C22, 0x4A3A2A);
		w.trunk(InteriorAtlas.CREW_TECH_BODY, InteriorAtlas.CREW_TECH_LIMB, WHITE, 0.0F, 1.0F, -0.07F);
		w.sleeves(InteriorAtlas.CREW_TECH_LIMB, WHITE, 0.0F, 1.0F).legs(InteriorAtlas.CREW_TECH_LIMB, WHITE, 0.0F, 1.0F);
		w.hands(0x17181B).boots(PeopleTiles.BOOT_SMOOTH, 0x1A1B1F, 0.012F, 0.7F).collar(PeopleTiles.FELT, 0x2A2C31, 0.05F, 0.004F);
		w.belt(0x33363C, 0.012F, false).pouches(0x2C2F35, 0.014F, n % 2 == 0 ? 2 | 8 : 1 | 4);
		Tailor t = w.t;
		float d = b.chestD;
		float th = b.torso;
		// The box on the chest stands off; its lamps burn.
		t.mid().white().on(Rig.CHEST).part(InteriorAtlas.CREW_TECH_BODY, 0.18F, 0.15F, 0.57F, 0.41F).block(-b.chestW * 0.66F, th * 0.62F, d - 0.004F, b.chestW * 0.14F, th * 0.86F, d + 0.034F, 0.006F, 0.004F, 0.0F,
				0.0F, Tailor.ALL & ~Tailor.BACK);
		int[] lamps = {0xFF4A38, 0x58D86A, 0x5AA0FF, 0xFFC84A};

		for (int i = 0; i < 4; i++) {
			float x = -b.chestW * 0.56F + i * b.chestW * 0.155F;
			w.lamp(Rig.CHEST, x, th * 0.79F, d + 0.036F, 0.009F, lamps[(i + n) % 4], i % 2 == 0 ? InteriorScene.ANIM_BLINK : InteriorScene.ANIM_SLOW);
		}

		t.near().tint(0x2A2C30).tile(PeopleTiles.HOSE).bar(b.chestW * 0.14F, th * 0.68F, d + 0.02F, b.chestW + 0.01F, th * 0.52F, 0.03F, 0.012F).tint(0x8A8E96).tile(PeopleTiles.METAL)
				.box(b.chestW * 0.34F, th * 0.8F, d, b.chestW * 0.72F, th * 0.86F, d + 0.01F);

		if (n % 4 == 2) {
			w.pad(-1, PeopleTiles.PLATE, 0x565B64, 0.01F, 0.02F);
		}

		// The helmet: a shallow bowl with a rim all round, deeper behind; the visor shines a little.
		float g = 0.016F;
		w.helmet(InteriorAtlas.CREW_TECH_HELMET, InteriorAtlas.CREW_TECH_HELMET_SIDE, InteriorAtlas.IMP_BLACK, WHITE, g, 0.012F);
		float hw = b.headW + g;
		float hd = b.headD + g;
		float h = b.headH + g;
		t.all().on(Rig.HEAD).tint(0x23252A).tile(PeopleTiles.PLATE).block(-hw * 0.94F, h - 0.002F, -hd * 0.94F, hw * 0.94F, h + 0.055F, hd * 0.9F, 0.05F, 0.05F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BOTTOM);
		t.tint(0x2C2F35).block(-hw - 0.05F, h * 0.68F, -hd - 0.06F, hw + 0.05F, h * 0.775F, hd + 0.055F, -0.006F, -0.006F, 0.012F, 0.012F, Tailor.ALL);
		t.mid().block(-hw - 0.034F, h * 0.1F, -hd - 0.045F, hw + 0.034F, h * 0.7F, -hd * 0.1F, 0.0F, 0.0F, -0.014F, -0.014F, Tailor.LEFT | Tailor.RIGHT | Tailor.BACK | Tailor.BOTTOM | Tailor.FRONT);
		t.near().glow(InteriorScene.ANIM_SLOW).tint(0x3FA8C8).plain().sheet(-hw * 0.62F, h * 0.6F, -hw * 0.2F, h * 0.615F, hd + 0.003F, true, false).sheet(hw * 0.3F, h * 0.55F, hw * 0.56F, h * 0.562F, hd + 0.003F, true, false).solid();
		t.tint(0x4A4E56).tile(PeopleTiles.METAL).bar(-hw - 0.02F, h * 0.3F, 0.04F, -hw * 0.5F, h * 0.17F, hd + 0.05F, 0.008F).tint(0x17181B).box(-hw * 0.56F, h * 0.14F, hd + 0.035F, -hw * 0.3F, h * 0.2F, hd + 0.06F);
		t.all().white();
		return w.done();
	}

	/** Who flies the fighters: a black suit, a helmet with two dark lenses, hoses from its chin to the box on the chest. */
	private static FigureModel ace(int n) {
		Build b = new Build().size(0.99F).broad(0.98F);
		b.rest = n % 2 == 0 ? 5 : 4;
		b.life = 0.9F;
		b.pistol = true;
		Wardrobe w = new Wardrobe(b).colours(0xD8A888, 0x3A2C22, 0x4A3A2A);
		w.trunk(InteriorAtlas.CREW_PILOT_BODY, InteriorAtlas.CREW_PILOT_LIMB, WHITE, 0.0F, 1.0F, -0.07F);
		w.sleeves(InteriorAtlas.CREW_PILOT_LIMB, WHITE, 0.0F, 1.0F).legs(InteriorAtlas.CREW_PILOT_LIMB, WHITE, 0.0F, 1.0F);
		w.hands(0x141518).boots(PeopleTiles.BOOT, 0x1C1D21, 0.014F, 0.7F).belt(0x3C4048, 0.014F, false).kneePads(PeopleTiles.PLATE, 0x2C2F35);
		w.pad(-1, PeopleTiles.PLATE, 0x2C2F35, 0.012F, 0.03F).pad(1, PeopleTiles.PLATE, 0x2C2F35, 0.012F, 0.03F);
		Tailor t = w.t;
		float d = b.chestD;
		float th = b.torso;
		t.mid().white().on(Rig.CHEST).part(InteriorAtlas.CREW_PILOT_BODY, 0.24F, 0.09F, 0.75F, 0.41F).block(-b.chestW * 0.56F, th * 0.58F, d - 0.004F, b.chestW * 0.56F, th * 0.9F, d + 0.05F, 0.008F, 0.006F, 0.0F, 0.0F,
				Tailor.ALL & ~Tailor.BACK);
		int[] lamps = {0xFF4A38, 0xFFC84A, 0x5AA0FF, 0xE8F0FF, 0x58D86A};

		for (int i = 0; i < 5; i++) {
			w.lamp(Rig.CHEST, (i - 2) * b.chestW * 0.2F, th * 0.825F, d + 0.05F, 0.009F, lamps[i], i % 2 == 0 ? InteriorScene.ANIM_SLOW : InteriorScene.ANIM_BLINK);
		}

		// The pack with the air, a hose over each shoulder.
		w.pack(PeopleTiles.PLATE, 0x33363C, 0.02F);
		float g = 0.018F;
		w.helmet(InteriorAtlas.CREW_PILOT_HELMET, InteriorAtlas.CREW_PILOT_HELMET_SIDE, InteriorAtlas.IMP_BLACK, WHITE, g, 0.014F);
		float hw = b.headW + g;
		float hd = b.headD + g;
		float h = b.headH + g;
		t.all().on(Rig.HEAD).tint(0x1B1C20).tile(PeopleTiles.PLATE).block(-hw * 0.95F, h - 0.002F, -hd * 0.95F, hw * 0.95F, h + 0.05F, hd * 0.95F, 0.05F, 0.05F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BOTTOM);
		t.mid().tint(0x26282D).block(-hw - 0.018F, h * 0.66F, -hd - 0.02F, hw + 0.018F, h * 0.76F, hd + 0.04F, 0.0F, 0.01F, 0.0F, 0.014F, Tailor.ALL);
		// The breather stands out under the lenses.
		t.part(InteriorAtlas.CREW_PILOT_HELMET, 0.34F, 0.55F, 0.66F, 0.9F).white().block(-0.07F, h * 0.04F, hd - 0.004F, 0.07F, h * 0.4F, hd + 0.045F, 0.012F, 0.014F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BACK);

		for (int side = -1; side <= 1; side += 2) {
			t.near().on(Rig.HEAD).tint(0x8890A0).tile(PeopleTiles.METAL).round(side * (hw + 0.004F), h * 0.42F, 0.0F, 0.05F, h * 0.62F, 0.05F, 8, true, true);
			t.tint(0x4A4E56).tile(PeopleTiles.HOSE).bar(side * 0.07F, h * 0.12F, hd + 0.02F, side * 0.13F, -0.06F, hd + 0.03F, 0.02F);
			t.on(Rig.CHEST).bar(side * 0.13F, th - 0.01F, d + 0.07F, side * 0.1F, th * 0.88F, d + 0.05F, 0.02F);
		}

		t.all().white();
		return w.done();
	}

	/** Red from head to foot, hardly a human shape: helmet, mantle, robe down to the floor. */
	private static FigureModel honour() {
		Build b = new Build().size(1.05F).broad(1.02F);
		b.rest = 0;
		b.life = 0.25F;
		b.tempo = 0.8F;
		b.feet = 0.1F;
		Wardrobe w = new Wardrobe(b).colours(0xD8A888, 0x3A2C22, 0x4A3A2A);
		int red = InteriorAtlas.CREW_GUARD_ROBE;
		w.trunk(red, red, WHITE, 0.006F, 1.0F, -0.07F).sleeves(red, WHITE, 0.016F, 1.0F).legs(red, 0x9A9A9A, 0.0F, 1.0F);
		w.hands(0x6E1410).boots(PeopleTiles.BOOT_SMOOTH, 0x6E1410, 0.01F, 0.4F).skirt(red, WHITE, 0.022F, 0.98F, 0.1F);
		w.belt(0x7A1512, 0.03F, true);
		w.cape(PeopleTiles.FELT, 0xA81A16, 0x6A100E, b.shoulderX() * 1.02F, 0.97F);
		w.mantle(red, WHITE, 0.034F, 0.5F, false);
		float g = 0.02F;
		w.helmet(InteriorAtlas.CREW_GUARD_HELMET, red, red, WHITE, g, 0.05F);
		float hw = b.headW + g;
		float hd = b.headD + g;
		float h = b.headH + g;
		Tailor t = w.t.all().on(Rig.HEAD).tint(0xC81E18).tile(PeopleTiles.PLATE);
		// A smooth high bowl, an edge over the slit, cheeks that run down to the breast.
		t.block(-hw, h - 0.004F, -hd, hw, h + 0.075F, hd, 0.07F, 0.07F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BOTTOM);
		t.mid().tint(0xB01A15).block(-hw * 0.9F, h * 0.67F, hd - 0.004F, hw * 0.9F, h * 0.76F, hd + 0.026F, 0.03F, 0.01F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BACK);

		for (int side = -1; side <= 1; side += 2) {
			t.block(side * hw * 0.12F, h * -0.02F, hd - 0.004F, side * hw * 0.98F, h * 0.56F, hd + 0.02F, 0.01F, 0.006F, 0.02F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		}

		t.all().white();
		return w.done();
	}

	/** White tunic, grey hair, the back of somebody who has stood on bridges for thirty years. */
	private static FigureModel admiral() {
		Build b = new Build().size(1.02F).broad(0.98F);
		b.rest = 1;
		b.life = 0.5F;
		b.tempo = 0.85F;
		b.mood = -0.35F;
		b.pistol = true;
		int tint = 0xF2F0E8;
		Wardrobe w = new Wardrobe(b).colours(0xE2BC9E, 0xA8A49A, 0x6A8298);
		w.trunk(InteriorAtlas.CREW_UNIFORM_TUNIC, PeopleTiles.BACK, tint, 0.0F, 1.0F, -0.07F);
		w.sleeves(InteriorAtlas.CREW_UNIFORM_LIMB, tint, 0.0F, 1.0F).legs(InteriorAtlas.CREW_UNIFORM_LIMB, 0x34363C, 0.0F, 1.0F).hands(0x1E1E22);
		w.boots(PeopleTiles.BOOT_SMOOTH, 0x202024, 0.012F, 0.95F).collar(PeopleTiles.FELT, tint, 0.05F, -0.004F).belt(0x202024, 0.012F, false);

		for (int side = -1; side <= 1; side += 2) {
			w.pad(side, PeopleTiles.FELT, 0xD8B25A, 0.01F, -0.04F);
		}

		w.t.near().on(Rig.CHEST).white().part(InteriorAtlas.CREW_UNIFORM_TUNIC, 0.15F, 0.14F, 0.46F, 0.30F).sheet(-b.chestW * 0.72F, b.torso * 0.68F, -b.chestW * 0.08F, b.torso * 0.87F, b.chestD + 0.003F, true, false).all();
		w.cape(PeopleTiles.FELT, 0xE6E3DA, 0x8A2A24, b.shoulderX() * 0.92F, 0.35F);
		w.head(PeopleTiles.FACE_OLD, 1, 1, 0, 1.2F).hair(Wardrobe.SWEPT).beard(Wardrobe.MOUSTACHE);
		return w.done();
	}

	/**
	 * The blade in the shadow. Her body is the plain one (the places of her hands are worked out by what
	 * she holds, see {@code StoryModels}), all black: a deep hood over a mask with one red line, a
	 * robe to the knees, old plates at shoulders and forearms.
	 */
	private static FigureModel shadow() {
		Build b = new Build();
		b.rest = 0;
		b.life = 0.45F;
		b.feet = 0.13F;
		b.mood = -0.4F;
		int cloth = InteriorAtlas.STORY_SHADOW_HOOD;
		Wardrobe w = new Wardrobe(b).colours(0xC9A890, 0x1C181A, 0x8A2018);
		w.trunk(InteriorAtlas.STORY_SHADOW_ROBE, cloth, WHITE, 0.006F, 1.0F, -0.07F);
		w.sleeves(InteriorAtlas.STORY_SHADOW_LIMB, WHITE, 0.004F, 1.0F).legs(InteriorAtlas.STORY_SHADOW_LIMB, WHITE, 0.0F, 1.0F);
		w.hands(0x1A181C).boots(PeopleTiles.BOOT_SMOOTH, 0x1E1C21, 0.014F, 0.85F).kneePads(PeopleTiles.PLATE, 0x34323A);
		w.skirt(cloth, WHITE, 0.022F, 0.56F, 0.05F);
		w.tabard(cloth, 0xC8C0C8, 0.085F, 0.036F, 0.2F, 0.66F, true);
		w.belt(0x3A373F, 0.03F, false);
		Tailor t = w.t;
		float d = b.chestD;
		float th = b.torso;
		// The red stone at the belt glows.
		t.near().on(Rig.PELVIS).tint(0x4A1410).tile(PeopleTiles.METAL).box(-0.045F, th * 0.06F, b.hipD + 0.03F, 0.045F, th * 0.2F, b.hipD + 0.05F).glow(InteriorScene.ANIM_SLOW).tint(0xFF3A2A).plain()
				.box(-0.018F, th * 0.1F, b.hipD + 0.05F, 0.018F, th * 0.16F, b.hipD + 0.054F, Tailor.FRONT).solid();
		// A harness of plates over the breast, narrow, coming to a point.
		t.mid().on(Rig.CHEST).tint(0x35323A).tile(PeopleTiles.PLATE).block(-b.chestW * 0.78F, th * 0.72F, d, b.chestW * 0.78F, th * 0.9F, d + 0.026F, 0.03F, 0.008F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		t.block(-b.chestW * 0.5F, th * 0.55F, d, b.chestW * 0.5F, th * 0.715F, d + 0.022F, 0.0F, 0.006F, 0.05F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		t.near().glow(0).tint(0x8A1C14).plain().box(-b.chestW * 0.62F, th * 0.716F, d + 0.02F, b.chestW * 0.62F, th * 0.722F, d + 0.027F, Tailor.FRONT).solid();

		for (int side = -1; side <= 1; side += 2) {
			int fore = side < 0 ? Rig.FORE_R : Rig.FORE_L;
			float f = b.foreW + 0.016F;
			t.mid().on(fore).tint(0x35323A).tile(PeopleTiles.PLATE).block(-f, -b.fore * 0.78F, -f, f, -0.03F, f, 0.006F, 0.006F, 0.012F, 0.012F, Tailor.ALL);
			t.near().tint(0x5A2420).block(-f - 0.004F, -0.055F, -f - 0.004F, f + 0.004F, -0.035F, f + 0.004F, 0.004F, 0.004F, 0.0F, 0.0F, Tailor.ALL);
		}

		w.pauldron(-1, PeopleTiles.PLATE, 0x35323A, 3, 1.3F).pauldron(1, PeopleTiles.PLATE, 0x302D35, 1, 1.14F);
		// The mask, and the line of light in it.
		float g = 0.006F;
		w.helmet(InteriorAtlas.STORY_SHADOW_MASK, cloth, cloth, WHITE, g, 0.0F);
		float hw = b.headW + g;
		float hd = b.headD + g;
		float h = b.headH + g;
		t.mid().on(Rig.HEAD).tint(0x2A272E).tile(PeopleTiles.PLATE).block(-hw * 0.84F, h * 0.63F, hd - 0.002F, hw * 0.84F, h * 0.74F, hd + 0.03F, 0.02F, 0.014F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		t.block(-0.05F, h * 0.02F, hd - 0.002F, 0.05F, h * 0.36F, hd + 0.034F, 0.014F, 0.016F, 0.01F, 0.006F, Tailor.ALL & ~Tailor.BACK);

		for (int side = -1; side <= 1; side += 2) {
			t.block(side * 0.058F, h * 0.04F, hd - 0.002F, side * hw * 0.84F, h * 0.42F, hd + 0.016F, 0.0F, 0.006F, 0.03F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		}

		t.near().glow(0).tint(0xFF3020).plain().box(-hw * 0.58F, h * 0.535F, hd, hw * 0.58F, h * 0.565F, hd + 0.007F, Tailor.FRONT | Tailor.TOP | Tailor.BOTTOM);
		t.tint(0xFFC0A8).box(-hw * 0.07F, h * 0.535F, hd + 0.001F, hw * 0.07F, h * 0.565F, hd + 0.009F, Tailor.FRONT).solid();
		t.all().white();
		w.hood(cloth, WHITE, 0x0C0A0E, 0.05F);
		return w.done();
	}
}
