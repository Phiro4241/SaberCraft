package com.phiro.sabercraft.client.voyage.figure;

import java.util.Map;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.tiles.Folk2Tiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;

/**
 * Phase 34: soldiers: the white troopers and the officers as in the first chapter (their tiles, with
 * real plates over them now), scouts, and two kinds of their own: heavy troopers and the elite in dark
 * blue. The number after the colon makes small differences (who wears what, how worn it is).
 */
final class Troops {
	private static final int WHITE = 0xFFFFFF;

	private Troops() {
	}

	static void all(Map<String, Figures.Maker> to) {
		to.put("storm", v -> v.startsWith("bare") ? bare(number(v)) : trooper(number(v), false));
		to.put("shock", v -> trooper(number(v), true));
		to.put("scout", v -> scout(number(v)));
		to.put("heavy", v -> heavy(number(v)));
		to.put("elite", v -> elite(number(v)));
		to.put("officer", v -> officer(number(v)));
	}

	static int number(String v) {
		try {
			return v.isEmpty() ? 0 : Math.abs(Integer.parseInt(v));
		} catch (NumberFormatException e) {
			return Math.abs(v.hashCode() % 1000);
		}
	}

	private static Build soldier() {
		Build b = new Build().size(1.01F).broad(1.04F);
		b.rest = 0;
		b.life = 0.65F;
		b.feet = 0.13F;
		return b;
	}

	/** One of them without a helmet ({@code storm:bare}): there is somebody under it. */
	private static FigureModel bare(int v) {
		Wardrobe w = armour(new Wardrobe(soldier()).colours(0xC99878, 0x5A4030, 0x4E5E6A), 0xEDEBE6);
		w.collar(PeopleTiles.CANVAS, 0x2A2C30, 0.04F, -0.01F).head(v % 2 == 0 ? PeopleTiles.FACE_PLAIN : PeopleTiles.FACE_ROUGH, 0, 1, 0, 1.0F).hair(Wardrobe.CROP);
		return w.done();
	}

	/** The white armour without its helmet. */
	private static Wardrobe armour(Wardrobe w, int colour) {
		w.trunk(InteriorAtlas.CREW_TROOPER_TORSO, InteriorAtlas.CREW_TROOPER_TORSO, colour, 0.0F, 1.0F, -0.07F);
		w.sleeves(InteriorAtlas.CREW_TROOPER_LIMB, colour, -0.006F, 1.0F).legs(InteriorAtlas.CREW_TROOPER_LIMB, colour, -0.006F, 1.0F);
		w.plates(InteriorAtlas.CREW_TROOPER_TORSO, InteriorAtlas.CREW_TROOPER_LIMB, colour, 0.02F);
		w.hands(0x26282C).boots(PeopleTiles.PLATE, Tailor.shade(0xFF000000 | colour, 0.93F) & 0xFFFFFF, 0.012F, 0.0F);
		// Backs of the hands, the belt with its boxes, the thermal tube behind.
		Tailor t = w.t.near().tint(colour).tile(PeopleTiles.PLATE);

		for (int side = -1; side <= 1; side += 2) {
			float x = side * w.b.handW * 0.8F;
			t.on(side < 0 ? Rig.PALM_R : Rig.PALM_L).box(x - 0.008F, -w.b.handW * 0.8F, -w.b.handW * 0.7F, x + 0.008F, w.b.handW * 0.8F, w.b.handW * 0.4F);
		}

		t.mid().tile(PeopleTiles.PLATE).on(Rig.PELVIS);
		float y = w.b.torso * 0.12F;
		float hw = w.b.hipW + 0.006F;
		float d = w.b.hipD + 0.006F;

		for (int i = -1; i <= 1; i += 2) {
			t.box(i * hw * 0.92F, y - 0.055F, d, i * hw * 0.62F, y + 0.05F, d + 0.03F).box(i * hw * 0.55F, y - 0.055F, d, i * hw * 0.28F, y + 0.05F, d + 0.03F);
			t.near().box(i * hw, y - 0.05F, -0.06F, i * (hw + 0.03F), y + 0.045F, 0.05F).mid();
		}

		t.near().tint(0xB8BCC0).tile(PeopleTiles.METAL).box(-0.11F, y - 0.03F, -d - 0.055F, 0.11F, y + 0.03F, -d);
		t.tint(0x3A3C40).box(-0.125F, y - 0.035F, -d - 0.06F, -0.105F, y + 0.035F, -d + 0.004F).box(0.105F, y - 0.035F, -d - 0.06F, 0.125F, y + 0.035F, -d + 0.004F);
		t.all().white();
		return w;
	}

	/** The white helmet with a brow, cheek tubes and a chin. */
	private static void helmet(Wardrobe w, int colour) {
		float g = 0.014F;
		w.helmet(InteriorAtlas.CREW_TROOPER_HELMET, InteriorAtlas.CREW_TROOPER_HELMET_SIDE, InteriorAtlas.CREW_TROOPER_HELMET_TOP, colour, g, 0.02F);
		float hw = w.b.headW + g;
		float d = w.b.headD + g;
		float h = w.b.headH + g;
		Tailor t = w.t.near().on(Rig.HEAD).tint(colour);
		// The dome comes forward over the eyes; two filters stand out beside the chin; caps at the ears.
		t.part(InteriorAtlas.CREW_TROOPER_HELMET, 0.12F, 0.06F, 0.88F, 0.29F).block(-hw * 0.78F, h * 0.71F, d - 0.004F, hw * 0.78F, h * 0.94F, d + 0.018F, 0.016F, 0.01F, 0.006F, 0.0F,
				Tailor.ALL & ~Tailor.BACK);
		t.part(InteriorAtlas.CREW_TROOPER_HELMET, 0.36F, 0.68F, 0.64F, 0.9F).block(-0.06F, h * 0.06F, d - 0.004F, 0.06F, h * 0.27F, d + 0.026F, 0.01F, 0.008F, 0.004F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		t.tint(0x6A6E74).tile(PeopleTiles.GRILLE);

		for (int side = -1; side <= 1; side += 2) {
			t.box(side * hw * 0.72F - 0.024F, h * 0.09F, d - 0.004F, side * hw * 0.72F + 0.024F, h * 0.2F, d + 0.022F);
			t.tint(colour).part(InteriorAtlas.CREW_TROOPER_HELMET_SIDE, 0.3F, 0.36F, 0.64F, 0.7F).box(side * hw, h * 0.36F, -0.065F, side * (hw + 0.016F), h * 0.68F, 0.065F).tint(0x6A6E74).tile(PeopleTiles.GRILLE);
		}

		t.all().white();
	}

	private static FigureModel trooper(int n, boolean shock) {
		Build b = soldier();
		Wardrobe w = armour(new Wardrobe(b).colours(0xD8A888, 0x3A2C22, 0x4A3A2A), WHITE);
		helmet(w, WHITE);
		Tailor t = w.t;

		if (shock) {
			// Red over the white: brow and stripes of the helmet, chest, one shoulder.
			float d = b.headD + 0.014F;
			float hw = b.headW + 0.014F;
			float h = b.headH + 0.014F;
			t.mid().on(Rig.HEAD).white().tile(Folk2Tiles.SHOCK_HELMET).sheet(-hw, -0.02F, hw, h, d + 0.0195F, true, false);
			t.tint(0xA42620).tile(PeopleTiles.PLATE).block(-0.03F, h - 0.004F, -d * 0.96F, 0.03F, h + 0.022F, d * 0.9F, 0.008F, 0.02F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BOTTOM);
			t.white().tile(Folk2Tiles.SHOCK_MARKS).on(Rig.CHEST).sheet(-b.chestW, b.torso * 0.3F, b.chestW, b.torso * 0.99F, b.chestD + 0.022F, true, false);
			t.all().white();
			w.pauldron(-1, PeopleTiles.PLATE, 0xA42620, 2, 1.24F);
			w.armband(1, PeopleTiles.PLATE, 0xA42620, 0.022F, 0.3F, 0.46F);
		} else if (n % 5 == 1) {
			// A sergeant's orange pauldron.
			w.pauldron(-1, PeopleTiles.LEATHER, 0xD07A2C, 1, 1.34F);
		} else if (n % 5 == 3) {
			// A pack with an antenna.
			w.pack(PeopleTiles.PLATE, 0xC8CACC, 0.024F);
			t.near().on(Rig.CHEST).tint(0x4A4C50).plain().bar(0.12F, b.torso * 0.9F, -b.chestD - 0.1F, 0.13F, b.torso * 0.9F + 0.62F, -b.chestD - 0.14F, 0.007F, 0.004F).all().white();
		}

		return w.done();
	}

	private static FigureModel scout(int n) {
		Build b = soldier().broad(0.93F);
		b.tempo = 1.08F;
		b.stoop = 3.0F;
		Wardrobe w = new Wardrobe(b).colours(0xD8A888, 0x3A2C22, 0x4A3A2A);
		w.trunk(Folk2Tiles.SCOUT_TORSO, InteriorAtlas.CREW_TECH_LIMB, WHITE, 0.004F, 1.0F, -0.07F);
		w.sleeves(InteriorAtlas.CREW_TECH_LIMB, 0xD8DADE, 0.0F, 1.0F).legs(InteriorAtlas.CREW_TECH_LIMB, 0xD8DADE, 0.0F, 1.0F);
		w.hands(0x2A2C30).boots(PeopleTiles.BOOT, 0xC9C6BC, 0.014F, 0.8F).kneePads(PeopleTiles.PLATE, 0xE6E6E2);
		w.pad(-1, PeopleTiles.PLATE, 0xE6E6E2, 0.012F, 0.06F).pad(1, PeopleTiles.PLATE, 0xE6E6E2, 0.012F, 0.06F);
		w.pouches(0x7A7060, 0.012F, 1 | 2 | 4 | 8);
		int cloth = new int[] {0x9A8A68, 0x7E8272, 0xA07A54}[n % 3];
		w.mantle(PeopleTiles.CANVAS, cloth, 0.022F, 0.66F, false).cape(PeopleTiles.RAGGED, cloth, 0x5E5444, b.shoulderX() * 0.86F, 0.14F);
		float g = 0.012F;
		w.helmet(Folk2Tiles.SCOUT_HELMET, InteriorAtlas.CREW_TROOPER_HELMET_SIDE, InteriorAtlas.CREW_TROOPER_HELMET_TOP, 0xF2F0EA, g, 0.0F);
		float hw = b.headW + g;
		float d = b.headD + g;
		float h = b.headH + g;
		Tailor t = w.t.mid().on(Rig.HEAD).tint(0xEDEBE4);
		// The peak over the visor, the long muzzle.
		t.tile(PeopleTiles.PLATE).block(-hw * 1.02F, h * 0.67F, d - 0.01F, hw * 1.02F, h * 0.76F, d + 0.05F, 0.01F, 0.014F, 0.01F, 0.0F, Tailor.ALL);
		t.part(Folk2Tiles.SCOUT_HELMET, 0.31F, 0.58F, 0.69F, 0.96F).block(-0.075F, -0.01F, d - 0.004F, 0.075F, h * 0.4F, d + 0.055F, 0.016F, 0.014F, 0.006F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		// The far-seeing glass, up at the brow or down over an eye.
		boolean down = n % 2 == 1;
		float y = down ? h * 0.57F : h * 0.9F;
		t.near().tint(0x3A3E44).tile(PeopleTiles.METAL).box(-hw * 0.9F, y - 0.03F, d + (down ? 0.012F : 0.0F), -hw * 0.2F, y + 0.03F, d + 0.07F).box(-hw - 0.014F, y - 0.018F, -0.03F, -hw, y + 0.018F, d + 0.05F);
		t.glow(1).tint(0x64C8E0).plain().box(-hw * 0.8F, y - 0.018F, d + 0.07F, -hw * 0.3F, y + 0.018F, d + 0.072F, Tailor.FRONT).solid().all().white();
		return w.done();
	}

	private static FigureModel heavy(int n) {
		Build b = new Build().size(1.12F).broad(1.3F);
		b.headH *= 0.94F;
		b.headW *= 0.94F;
		b.rest = 0;
		b.life = 0.5F;
		b.tempo = 0.78F;
		b.stride = 0.9F;
		b.swagger = 1.0F;
		b.feet = 0.17F;
		Wardrobe w = new Wardrobe(b).colours(0xD8A888, 0x3A2C22, 0x4A3A2A);
		w.trunk(Folk2Tiles.HEAVY_TORSO, Folk2Tiles.HEAVY_SIDE, WHITE, 0.0F, 1.0F, -0.07F);
		w.sleeves(Folk2Tiles.HEAVY_LIMB, WHITE, 0.0F, 1.0F).legs(Folk2Tiles.HEAVY_LIMB, WHITE, 0.0F, 1.0F);
		w.plates(Folk2Tiles.HEAVY_TORSO, Folk2Tiles.HEAVY_LIMB, WHITE, 0.034F).hands(0x2E3034).boots(PeopleTiles.PLATE, 0x5A6066, 0.03F, 0.3F);
		w.pauldron(-1, Folk2Tiles.HEAVY_SIDE, WHITE, 2, 1.3F).pauldron(1, Folk2Tiles.HEAVY_SIDE, WHITE, 2, 1.3F);
		w.helmet(Folk2Tiles.HEAVY_HELMET, Folk2Tiles.HEAVY_SIDE, Folk2Tiles.HEAVY_SIDE, WHITE, 0.02F, 0.03F);
		Tailor t = w.t;
		float h = b.headH;
		float d = b.headD + 0.02F;
		float back = -b.chestD - 0.034F;
		float th = b.torso;
		// The gorget, high round the helmet; the breather drum; the lenses shine.
		t.mid().white().tile(Folk2Tiles.HEAVY_SIDE).on(Rig.CHEST).block(-b.headW - 0.08F, th - 0.03F, -d - 0.07F, b.headW + 0.08F, th + 0.12F, d + 0.05F, -0.02F, -0.02F, 0.02F, 0.02F,
				Tailor.LEFT | Tailor.RIGHT | Tailor.BACK);
		t.part(Folk2Tiles.HEAVY_HELMET, 0.2F, 0.6F, 0.8F, 0.98F).on(Rig.HEAD).block(-0.115F, -0.05F, d - 0.004F, 0.115F, h * 0.36F, d + 0.06F, 0.02F, 0.016F, 0.02F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		t.near().glow(1).tint(0xE86A28).plain();

		for (int side = -1; side <= 1; side += 2) {
			t.box(side * b.headW * 0.42F - 0.034F, h * 0.485F, d, side * b.headW * 0.42F + 0.034F, h * 0.56F, d + 0.004F, Tailor.FRONT);
		}

		t.solid();
		// The pack: two pressure tanks and a hose to the breather.
		t.mid().tint(0x6A7076).tile(PeopleTiles.PLATE).on(Rig.CHEST).box(-0.2F, th * 0.18F, back - 0.1F, 0.2F, th * 0.92F, back);
		t.tint(n % 2 == 0 ? 0xC0983A : 0x8A3A2E).tile(PeopleTiles.METAL).round(-0.105F, th * 0.22F, back - 0.13F, 0.08F, th * 1.02F, 0.08F, 8, true, true).round(0.105F, th * 0.22F, back - 0.13F, 0.08F, th * 1.02F, 0.08F, 8, true, true);
		t.near().tint(0x3A3C40).tile(PeopleTiles.HOSE).bar(0.16F, th * 0.86F, back - 0.06F, b.headW + 0.1F, th + 0.1F, 0.02F, 0.026F).bar(b.headW + 0.1F, th + 0.1F, 0.02F, 0.1F, th + 0.09F, d + 0.05F, 0.026F);
		t.all().white();
		return w.done();
	}

	private static FigureModel elite(int n) {
		Build b = new Build().size(1.06F).broad(1.0F);
		b.rest = 1;
		b.life = 0.45F;
		b.tempo = 0.95F;
		b.feet = 0.12F;
		Wardrobe w = new Wardrobe(b).colours(0xD8A888, 0x3A2C22, 0x4A3A2A);
		w.trunk(Folk2Tiles.ELITE_TORSO, Folk2Tiles.ELITE_SIDE, WHITE, 0.0F, 1.0F, -0.07F);
		w.sleeves(Folk2Tiles.ELITE_LIMB, WHITE, 0.0F, 1.0F).legs(Folk2Tiles.ELITE_LIMB, WHITE, 0.0F, 1.0F);
		w.plates(Folk2Tiles.ELITE_TORSO, Folk2Tiles.ELITE_LIMB, WHITE, 0.022F).hands(0x20242C).boots(PeopleTiles.BOOT_SMOOTH, 0x2A303C, 0.016F, 0.5F);
		w.pauldron(-1, Folk2Tiles.ELITE_LIMB, WHITE, 2, 1.18F).pauldron(1, Folk2Tiles.ELITE_LIMB, WHITE, 2, 1.18F);
		// A silver-edged cloth over one shoulder; a skirt of plates.
		Tailor t = w.t;
		w.cape(PeopleTiles.FELT, 0x2A3040, 0x8E98A8, b.shoulderX() * 0.95F, 0.55F);
		t.mid().tint(0x3A4254).tile(PeopleTiles.PLATE);

		for (int side = -1; side <= 1; side += 2) {
			int flap = side < 0 ? Rig.FLAP_R : Rig.FLAP_L;
			t.on(flap).block(side * (b.hipW + 0.026F) - 0.012F, -0.2F, -0.1F, side * (b.hipW + 0.026F) + 0.012F, b.torso * 0.1F, 0.1F, 0.0F, 0.0F, 0.0F, 0.014F, Tailor.ALL);
			t.block(side * 0.05F, -0.17F, b.hipD + 0.016F, side * (b.hipW * 0.96F), b.torso * 0.09F, b.hipD + 0.036F, 0.0F, 0.0F, 0.014F, 0.0F, Tailor.ALL);
		}

		w.helmet(Folk2Tiles.ELITE_HELMET, Folk2Tiles.ELITE_SIDE, Folk2Tiles.ELITE_SIDE, WHITE, 0.014F, 0.02F);
		float hw = b.headW + 0.014F;
		float d = b.headD + 0.014F;
		float h = b.headH + 0.014F;
		// The crest from the brow back, silver; the face plate comes to an edge.
		t.mid().on(Rig.HEAD).tint(0xC4CCD8).tile(PeopleTiles.METAL).block(-0.012F, h * 0.62F, d - 0.002F, 0.012F, h + 0.02F, d + 0.028F, 0.0F, 0.01F, 0.004F, 0.0F, Tailor.ALL);
		t.block(-0.014F, h - 0.002F, -d - 0.02F, 0.014F, h + (n % 4 == 0 ? 0.12F : 0.055F), d + 0.02F, 0.004F, 0.05F, 0.0F, 0.0F, Tailor.ALL);

		if (n % 4 == 0) {
			// Their first has a plume.
			t.tint(0xD8DEE8).tile(PeopleTiles.HAIR_FRINGE).on(Rig.HAIR1).box(-0.01F, -h * 0.5F, -d - 0.11F, 0.01F, h * 0.98F, -d - 0.02F, Tailor.LEFT | Tailor.RIGHT);
		}

		t.near().glow(1).tint(0x58B8DA).plain().on(Rig.HEAD).sheet(-hw * 0.68F, h * 0.515F, hw * 0.68F, h * 0.55F, d + 0.004F, true, false).solid();
		t.all().white();
		return w.done();
	}

	/** Officers' faces: skin, hair, eyes. */
	private static final int[][] OFFICERS = {{0xE6B898, 0x4A3222, 0x5A7288}, {0xCF9E72, 0x2A231F, 0x4A382A}, {0x9A6A4A, 0x26201C, 0x3A2A20}, {0xF0CAB0, 0x9A968C, 0x5E8094}, {0x6E4A34, 0x201A18, 0x2E2018},
			{0xDDB08C, 0xA88250, 0x5A7A5A}};

	private static FigureModel officer(int n) {
		int[] of = OFFICERS[n % OFFICERS.length];
		boolean woman = n % 3 == 1;
		Build b = new Build().size(woman ? 0.97F : 1.02F).broad(woman ? 0.92F : 0.99F);
		b.rest = 1;
		b.life = 0.7F;
		b.mood = -0.2F;
		b.pistol = true;
		int tint = new int[] {0x8C9188, 0x6E7354, 0x34343A, 0x8C9188}[n / 2 % 4];
		Wardrobe w = new Wardrobe(b).colours(of[0], of[1], of[2]);
		w.trunk(InteriorAtlas.CREW_UNIFORM_TUNIC, PeopleTiles.BACK, tint, 0.0F, 1.0F, -0.07F);
		w.sleeves(InteriorAtlas.CREW_UNIFORM_LIMB, tint, 0.0F, 1.0F).legs(InteriorAtlas.CREW_UNIFORM_LIMB, tint, 0.0F, 1.0F);
		w.boots(PeopleTiles.BOOT_SMOOTH, 0x202024, 0.012F, 0.9F).hands(0x222226).collar(PeopleTiles.FELT, tint, 0.045F, -0.004F).belt(0x202024, 0.01F, false);
		w.t.near().on(Rig.CHEST).white().part(InteriorAtlas.CREW_UNIFORM_TUNIC, 0.15F, 0.14F, 0.46F, 0.30F).sheet(-b.chestW * 0.7F, b.torso * 0.69F, -b.chestW * 0.08F, b.torso * 0.86F, b.chestD + 0.003F, true, false).all();
		w.atBelt("holster", -b.hipW - 0.04F, -b.hipD - 0.03F, false);
		int[] faces = {PeopleTiles.FACE_PLAIN, PeopleTiles.FACE_SOFT, PeopleTiles.FACE_SCAR, PeopleTiles.FACE_OLD, PeopleTiles.FACE_GAUNT, PeopleTiles.FACE_PLAIN};
		w.head(faces[n % 6], n % 4 == 2 ? 1 : 0, woman ? 0 : 1, woman ? 1 : n % 2 * 2, woman ? 0.9F : 1.1F);
		w.covered = n % 5 != 4;
		w.hair(woman ? Wardrobe.BUN : Wardrobe.CROP);

		if (n % 6 == 3) {
			w.beard(Wardrobe.MOUSTACHE);
		}

		if (n % 5 != 4) {
			Crew.cap(w, tint);
		}

		return w.done();
	}

	/**
	 * A local boy in their uniform: the white armour a size too big, an open helmet, and a teal ribbon
	 * of the harbour round one arm that no rule allows. {@code bare}: without the helmet; {@code plain}: without all of it.
	 */
	static FigureModel denn(String v) {
		Build b = new Build().size(0.98F).broad(0.92F);
		b.rest = 0;
		b.life = 1.15F;
		b.mood = 0.0F;
		b.poke = 0.01F;

		if (v.equals("plain")) {
			// His own things again: a shirt with the sleeves up, braces, and the ribbon where it always was.
			Wardrobe w = new Wardrobe(b).colours(0xDDA982, 0x7A5232, 0x4E7A6A);
			w.shirt(PeopleTiles.SHIRT, PeopleTiles.BACK, 0xD8CFBA).belt(0x4A3626, 0.012F, false);
			w.legs(PeopleTiles.TROUSERS, 0x4C5A5E, 0.0F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x4A3A2E, 0.012F, 0.45F);
			w.sleeves(PeopleTiles.SLEEVE, 0xD8CFBA, 0.014F, 0.55F).bareArm(-1, 0.55F).bareArm(1, 0.55F).hands(0);
			w.armband(1, PeopleTiles.TRIM, 0x3FA79A, 0.026F, 0.5F, 0.78F);

			for (int side = -1; side <= 1; side += 2) {
				w.t.near().tint(0x6A4A34).cloth(PeopleTiles.LEATHER).on(Rig.CHEST).box(side * b.chestW * 0.5F - 0.022F, 0.0F, -b.chestD - 0.012F, side * b.chestW * 0.5F + 0.022F, b.torso + 0.012F, b.chestD + 0.012F);
			}

			w.t.all().white();
			w.head(PeopleTiles.FACE_CHILD, 0, 1, 0, 1.0F).hair(Wardrobe.MESSY);
			return w.done();
		}

		Wardrobe w = armour(new Wardrobe(b).colours(0xDDA982, 0x7A5232, 0x4E7A6A), 0xF2F0EA);
		w.armband(1, PeopleTiles.TRIM, 0x3FA79A, 0.026F, 0.5F, 0.78F);
		w.t.near().on(Rig.UPPER_L).tint(0x3FA79A).cloth(PeopleTiles.LINEN).box(b.armW + 0.026F, -b.upper * 1.05F, -0.02F, b.armW + 0.034F, -b.upper * 0.6F, 0.012F).all();
		w.collar(PeopleTiles.CANVAS, 0x2A2C30, 0.04F, -0.01F);
		// (off: the helmet is in his hands, bare: at his belt.)
		boolean off = v.equals("off");
		w.covered = !v.equals("bare") && !off;
		w.head(PeopleTiles.FACE_CHILD, 0, 1, 0, 1.0F).hair(Wardrobe.MESSY);

		if (off) {
			return w.done();
		}

		if (v.equals("bare")) {
			w.atBelt("helmet", -b.hipW - 0.1F, 0.0F, true);
			return w.done();
		}

		// The open helmet: one bowl over brow and neck, cheek pieces, his face free.
		float hw = b.headW + 0.04F;
		float d = b.headD + 0.04F;
		float h = b.headH;
		Tailor t = w.t.all().on(Rig.HEAD).tint(0xF2F0EA);
		t.part(InteriorAtlas.CREW_TROOPER_HELMET_TOP, 0.0F, 0.1F, 1.0F, 0.6F).box(-hw, h * 0.74F, -d, hw, h + 0.03F, d, Tailor.SIDES);
		t.tile(InteriorAtlas.CREW_TROOPER_HELMET_TOP).block(-hw, h + 0.03F, -d, hw, h + 0.105F, d, 0.045F, 0.045F, 0.0F, 0.0F, Tailor.SIDES | Tailor.TOP);
		t.part(InteriorAtlas.CREW_TROOPER_HELMET_SIDE, 0.0F, 0.3F, 1.0F, 1.0F).block(-hw, h * 0.02F, -d - 0.02F, hw, h * 0.75F, d * 0.24F, 0.0F, 0.0F, 0.0F, 0.02F, Tailor.LEFT | Tailor.RIGHT | Tailor.BACK | Tailor.FRONT);
		// The rim, a badge of the checkpoint in front.
		t.mid().tint(0x4A4E54).tile(PeopleTiles.METAL).box(-hw - 0.007F, h * 0.72F, -d - 0.007F, hw + 0.007F, h * 0.775F, d + 0.007F, Tailor.ALL);
		t.near().tint(0xD07A2C).plain().box(-0.035F, h * 0.82F, d, 0.035F, h * 0.99F, d + 0.01F).tint(0xF2F0EA).box(-0.012F, h * 0.85F, d + 0.01F, 0.012F, h * 0.96F, d + 0.013F);
		t.near().tint(0x3A332C).cloth(PeopleTiles.LEATHER);

		for (int side = -1; side <= 1; side += 2) {
			t.box(side * (b.headW + 0.004F), -0.012F, d * 0.18F, side * (b.headW + 0.014F), h * 0.3F, d * 0.36F);
		}

		t.box(-b.headW - 0.006F, -0.02F, d * 0.18F, b.headW + 0.006F, -0.006F, d * 0.36F).all().white();
		return w.done();
	}

	/** The captain of the fort: a head taller than the rest, old steel with rust and salt, a torn olive cloak, tired eyes. */
	static FigureModel stroud(String v) {
		Build b = new Build().size(1.16F).broad(1.34F);
		b.headH *= 0.94F;
		b.headW *= 0.92F;
		b.headD *= 0.94F;
		b.rest = 0;
		b.life = 0.55F;
		b.tempo = 0.82F;
		b.stride = 0.95F;
		b.swagger = 0.9F;
		b.feet = 0.18F;
		b.mood = -0.3F;
		Wardrobe w = new Wardrobe(b).colours(0xC68F6C, 0x8E8880, 0x5A6E78);
		w.trunk(Folk2Tiles.FORT_TORSO, Folk2Tiles.FORT_PLATE, WHITE, 0.012F, 1.0F, -0.07F);
		w.sleeves(PeopleTiles.QUILT, 0x6E7354, 0.004F, 1.0F).legs(PeopleTiles.TROUSERS, 0x5E624A, 0.004F, 1.0F);
		w.plates(Folk2Tiles.FORT_PLATE, Folk2Tiles.FORT_PLATE, 0xE4E2DE, 0.03F);
		w.hands(0x3A332C).boots(PeopleTiles.BOOT_SMOOTH, 0x3A332C, 0.03F, 0.55F);
		w.pauldron(-1, Folk2Tiles.FORT_PLATE, WHITE, 3, 1.36F).pauldron(1, Folk2Tiles.FORT_PLATE, WHITE, 3, 1.36F);
		w.belt(0x4A3828, 0.034F, false).pouches(0x5A4632, 0.034F, 1 | 8).atBelt("keys", 0.12F, 0.04F, false);
		w.cape(PeopleTiles.RAGGED, 0x6A6E50, 0x4A4C3A, b.shoulderX() * 0.98F, 0.55F);
		Tailor t = w.t;
		float th = b.torso;
		// The gorget; plates before the thighs; rank squares stay on the chest.
		t.mid().white().tile(Folk2Tiles.FORT_PLATE).on(Rig.CHEST).block(-b.headW - 0.07F, th - 0.03F, -b.headD - 0.06F, b.headW + 0.07F, th + 0.095F, b.headD + 0.05F, -0.015F, -0.015F, 0.02F, 0.02F,
				Tailor.SIDES);

		for (int side = -1; side <= 1; side += 2) {
			t.on(side < 0 ? Rig.FLAP_R : Rig.FLAP_L).block(side * 0.045F, -0.26F, b.hipD + 0.024F, side * (b.hipW + 0.02F), th * 0.08F, b.hipD + 0.052F, 0.0F, 0.0F, 0.02F, 0.0F, Tailor.ALL);
		}

		t.near().white().part(Folk2Tiles.FORT_TORSO, 0.61F, 0.09F, 0.87F, 0.28F).on(Rig.CHEST).sheet(b.chestW * 0.2F, th * 0.72F, b.chestW * 0.72F, th * 0.87F, b.chestD + 0.032F, true, false).all().white();
		w.head(PeopleTiles.FACE_SCAR, 3, 1, 0, 1.3F).beard(Wardrobe.SHORT);

		if (!v.equals("helmet")) {
			w.hair(Wardrobe.CROP);
			return w.done();
		}

		float hw = b.headW + 0.026F;
		float d = b.headD + 0.026F;
		float h = b.headH;
		t.all().on(Rig.HEAD).tile(Folk2Tiles.FORT_PLATE).block(-hw, h * 0.7F, -d, hw, h + 0.06F, d, 0.03F, 0.03F, 0.0F, 0.0F, Tailor.SIDES | Tailor.TOP);
		t.box(-hw, h * 0.1F, -d, hw, h * 0.71F, d * 0.2F, Tailor.LEFT | Tailor.RIGHT | Tailor.BACK).mid().box(-0.03F, h * 0.36F, d - 0.004F, 0.03F, h * 0.74F, d + 0.02F);
		t.all().white();
		return w.done();
	}
}
