package com.phiro.sabercraft.client.voyage.figure;

import java.util.Map;

import com.phiro.sabercraft.client.interior.CrewActors;
import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.tiles.Folk2Tiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorModels;

/**
 * Phase 34: the droids of the second chapter that go on legs: the loaders of the docks and small
 * menders. They have the bones of a person, so they can do whatever people do. Those that hover are
 * in {@link Hover}.
 */
final class Droids {
	private static final int DARK = 0x4C5056;
	private static final int STEEL = 0x9AA0A6;
	private static final int[] PAINTS = {0xD9A032, 0x5F86A0, 0xB9603A, 0x6E8C5A, 0xD8CDB0, 0x8A6C98, 0x4E9A94};

	private Droids() {
	}

	static void init() {
		ActorModels.add("r2v7", (b, a, detail) -> CrewActors.astromech(b));
		ActorModels.add("m31", (b, a, detail) -> CrewActors.mouse(b));
		Hover.init();
	}

	static void all(Map<String, Figures.Maker> to) {
		to.put("dockdroid", v -> loader(Troops.number(v), false));
		to.put("seventeen", v -> loader(17, true));
		to.put("repair", v -> mender(Troops.number(v)));
	}

	// --- Parts ----------------------------------------------------------------------------------------------

	/** A lying drum from side to side, turning in the bone's joint. */
	private static void drum(Tailor t, int bone, double y, double z, double r, double half, int n) {
		int from = t.quads();
		t.on(bone).round(0.0, y - half, z, r, y + half, r, n, true, true).turn(from, 2, 90.0F, 0.0, y, z);
	}

	/** A lens looking ahead: a dark barrel and a shining disc on the eyes' bone, a shutter before it now and then. */
	private static void lens(Tailor t, float x, float y, float z, float r, float out, int light, int anim) {
		int from = t.quads();
		t.solid().mid().on(Rig.HEAD).tint(DARK).tile(PeopleTiles.METAL).round(x, y - out, z, r * 1.22F, y, r * 1.3F, 8, false, false).turn(from, 0, 90.0F, x, y, z);
		t.all().tint(0x14171A).tile(Folk2Tiles.EYE_GLOW).sheet(x - r * 1.36F, y - r * 1.36F, x + r * 1.36F, y + r * 1.36F, z + out * 0.55F, true, false);
		t.glow(anim).tintAlpha(0xF0000000 | light).tile(Folk2Tiles.EYE_GLOW).on(Rig.EYES).sheet(x - r * 0.95F, y - r * 0.95F, x + r * 0.95F, y + r * 0.95F, z + out * 0.62F, true, false);
		t.solid().near().when(FigureModel.LIDS).on(Rig.LIDS).tint(DARK).tile(PeopleTiles.GRILLE).sheet(x - r, y - r, x + r, y + r, z + out * 0.7F, true, false);
		t.when(FigureModel.ALWAYS).all();
	}

	/** Two thick fingers and a thumb. */
	private static void gripper(Tailor t, Build b, int side, int colour) {
		float w = b.handW;
		t.all().solid().on(side < 0 ? Rig.PALM_R : Rig.PALM_L);
		t.tint(DARK).tile(Folk2Tiles.JOINT).box(-w * 0.75F, -w * 0.8F, -w * 1.25F, w * 0.75F, w * 0.8F, -w * 0.75F);
		t.when(side < 0 ? FigureModel.FIST_R : FigureModel.FIST_L).tint(colour).tile(Folk2Tiles.DOCK_PLAIN);

		for (int i = -1; i <= 1; i += 2) {
			float y = i * w * 0.48F;
			t.box(-w * 0.8F, y - w * 0.4F, -w * 0.8F, w * 0.8F, y + w * 0.4F, w * 0.35F).near().tint(DARK).box(-w * 0.55F, y - w * 0.34F, w * 0.35F, w * 0.7F, y + w * 0.34F, w * 0.95F).all().tint(colour);
		}

		t.mid().tint(DARK).box(side * -w * 0.2F, w * 0.85F, -w * 0.5F, side * -w * 1.05F, w * 1.35F, w * 0.6F);
		t.all().when(side < 0 ? FigureModel.OPEN_R : FigureModel.OPEN_L).tint(colour);

		for (int i = -1; i <= 1; i += 2) {
			float y = i * w * 0.52F;
			t.box(-w * 0.5F, y - w * 0.4F, -w * 0.8F, w * 0.5F, y + w * 0.4F, w * 0.6F).near().tint(DARK).box(-w * 0.36F, y - w * 0.32F, w * 0.6F, w * 0.36F, y + w * 0.32F, w * 1.5F).all().tint(colour);
		}

		t.mid().tint(DARK).box(-w * 0.4F, w * 0.9F, -w * 0.5F, w * 0.4F, w * 1.7F, w * 0.3F);
		t.all().when(FigureModel.ALWAYS).white();
	}

	// --- The loaders of the docks ------------------------------------------------------------------------------

	/** Broad, low-headed, long in the arms; the number paints and fits it out. The seventeenth has seen most. */
	private static FigureModel loader(int n, boolean seven) {
		Build b = new Build();
		b.leg = 0.68F;
		b.torso = 0.76F;
		b.neck = 0.0F;
		b.headH = n % 3 == 2 && !seven ? 0.24F : 0.29F;
		b.headW = n % 3 == 1 ? 0.21F : 0.18F;
		b.headD = 0.17F;
		b.chestW = 0.31F;
		b.waistW = 0.2F;
		b.hipW = 0.23F;
		b.chestD = 0.2F;
		b.bellyD = 0.15F;
		b.hipD = 0.15F;
		b.armW = 0.075F;
		b.foreW = 0.105F;
		b.handW = 0.082F;
		b.thighW = 0.085F;
		b.shinW = 0.115F;
		b.upper = 0.39F;
		b.fore = 0.4F;
		b.footL = 0.35F;
		b.footW = 0.135F;
		b.feet = 0.165F;
		b.poke = 0.09F;
		b.stoop = seven ? 9.0F : 4.0F;
		b.life = seven ? 0.7F : 0.4F;
		b.tempo = seven ? 0.78F : 0.88F;
		b.swagger = 0.6F;
		b.rest = seven ? 2 : 0;
		b.limp = seven ? 0.25F : 0.0F;
		int paint = seven ? 0x4A8C84 : PAINTS[Math.floorMod(n * 3 + n / 7, PAINTS.length)];
		int light = seven ? 0xFFC46A : new int[] {0xFFB04A, 0x7FE0E8, 0xF4F0D8, 0x9CF08A}[Math.floorMod(n * 5 + 1, 4)];
		float torso = b.torso;
		float cw = b.chestW;
		float cd = b.chestD;
		float g = 0.004F;
		Tailor t = new Tailor(b);
		// The chest: a case with drawn-in edges, the plate with its hatch before it.
		t.on(Rig.CHEST).tint(paint).cloth(Folk2Tiles.DOCK_PLAIN, 0.6F).block(-cw, torso * 0.42F, -cd, cw, torso * 0.9F, cd, 0.0F, 0.0F, 0.05F, 0.03F, Tailor.ALL & ~Tailor.FRONT);
		t.tile(Folk2Tiles.DOCK_PLAIN).block(-cw, torso * 0.9F, -cd, cw, torso + 0.02F, cd, 0.07F, 0.06F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BOTTOM);

		if (seven) {
			t.white().tile(Folk2Tiles.SEVEN_BODY).block(-cw, torso * 0.42F, -cd, cw, torso * 0.9F, cd, 0.0F, 0.0F, 0.05F, 0.03F, Tailor.FRONT);
		} else {
			t.tile(Folk2Tiles.DOCK_BODY).block(-cw, torso * 0.42F, -cd, cw, torso * 0.9F, cd, 0.0F, 0.0F, 0.05F, 0.03F, Tailor.FRONT);
			// Its number on a plate.
			t.near().tint(0xF2EEDC).part(PeopleTiles.PLATE, 0.0F, 0.0F, 1.0F, 1.0F).box(-cw * 0.2F, torso * 0.915F, cd - 0.05F, cw * 0.2F, torso * 1.0F, cd - 0.02F);

			for (int i = 0; i < 1 + n % 5; i++) {
				t.tint(0x23262A).plain().box(-cw * 0.15F + i * 0.021F, torso * 0.93F, cd - 0.02F, -cw * 0.15F + i * 0.021F + 0.011F, torso * 0.985F, cd - 0.018F);
			}
		}

		t.all();
		// The bellows between chest and hips, two rods beside it; the hips.
		t.tint(0x8A8E92).tile(Folk2Tiles.JOINT);
		t.tube(Tailor.SIDES, new Tailor.Ring(Rig.CHEST, Rig.CHEST, -b.waistW, torso * 0.45F, -b.bellyD, b.waistW, b.bellyD, 0.7F),
				new Tailor.Ring(Rig.BELLY, Rig.BELLY, -b.waistW * 0.94F, torso * 0.28F, -b.bellyD * 0.94F, b.waistW * 0.94F, b.bellyD * 0.94F, 1.0F),
				new Tailor.Ring(Rig.PELVIS, Rig.PELVIS, -b.waistW, torso * 0.1F, -b.bellyD, b.waistW, b.bellyD, 0.7F));
		t.near().tint(STEEL).tile(PeopleTiles.METAL);

		for (int side = -1; side <= 1; side += 2) {
			t.on(Rig.BELLY).bar(side * b.waistW * 0.75F, torso * 0.1F, b.bellyD + 0.02F, side * b.waistW * 0.95F, torso * 0.46F, b.bellyD + 0.02F, 0.018F);
		}

		t.all().on(Rig.PELVIS).tint(paint).tile(Folk2Tiles.DOCK_PLAIN).block(-b.hipW, -0.07F, -b.hipD, b.hipW, torso * 0.15F, b.hipD, 0.02F, 0.02F, 0.05F, 0.02F, Tailor.ALL);
		t.mid().white().part(Folk2Tiles.DOCK_BODY, 0.0F, 0.66F, 1.0F, 0.82F).box(-b.hipW * 0.7F, -0.02F, b.hipD, b.hipW * 0.7F, torso * 0.12F, b.hipD + 0.018F);
		// Behind: its battery between two bottles, a lamp on top.
		t.on(Rig.CHEST).tint(DARK).tile(Folk2Tiles.HEAVY_SIDE).box(-cw * 0.5F, torso * 0.5F, -cd - 0.13F, cw * 0.5F, torso * 0.96F, -cd + 0.01F);
		t.tint(seven ? 0xB8A67A : STEEL).cloth(PeopleTiles.METAL, 0.4F);

		for (int side = -1; side <= 1; side += 2) {
			t.round(side * cw * 0.72F, torso * 0.48F, -cd - 0.07F, 0.065F, torso * 0.9F, 0.065F, 6, false, true).round(side * cw * 0.72F, torso * 0.9F, -cd - 0.07F, 0.065F, torso * 0.96F, 0.025F, 6, true, false);
		}

		if (!seven && n % 2 == 0) {
			// Bars about the head: things fall from cranes.
			t.all().tint(0xD9A032).cloth(PeopleTiles.METAL, 0.5F);
			float y = torso + b.headH + 0.09F;
			float x = b.headW + 0.09F;

			for (int side = -1; side <= 1; side += 2) {
				t.bar(side * x, torso - 0.02F, -0.13F, side * x, y, -0.1F, 0.016F).bar(side * x, y, -0.1F, side * x, y - 0.03F, 0.26F, 0.016F).bar(side * x, y - 0.03F, 0.26F, side * (x + 0.03F), torso, cd - 0.03F, 0.016F);
			}

			t.bar(-x, y, -0.1F, x, y, -0.1F, 0.016F).bar(-x, y - 0.03F, 0.26F, x, y - 0.03F, 0.26F, 0.016F);
			t.mid().tint(DARK).plain().round(0.0F, y + 0.01F, -0.1F, 0.045F, y + 0.03F, 0.045F, 6, true, false);
			t.glow(InteriorScene.ANIM_SLOW).tintAlpha(0xE0FF9A3C).plain().round(0.0F, y + 0.03F, -0.1F, 0.034F, y + 0.085F, 0.026F, 6, true, false).solid();
		} else if (!seven) {
			// A folded hoist over one shoulder.
			t.all().tint(STEEL).cloth(PeopleTiles.METAL, 0.5F);
			t.bar(-cw * 0.8F, torso * 0.6F, -cd - 0.05F, -cw * 0.8F, torso + 0.42F, -cd - 0.02F, 0.03F).bar(-cw * 0.8F, torso + 0.42F, -cd - 0.02F, -cw * 0.8F, torso + 0.3F, cd + 0.12F, 0.026F, 0.018F);
			t.mid().tint(DARK).bar(-cw * 0.8F, torso + 0.31F, cd + 0.1F, -cw * 0.8F, torso + 0.17F, cd + 0.1F, 0.006F).bar(-cw * 0.8F, torso + 0.17F, cd + 0.1F, -cw * 0.8F, torso + 0.12F, cd + 0.13F, 0.014F).bar(-cw * 0.8F, torso + 0.12F, cd + 0.13F, -cw * 0.8F, torso + 0.15F, cd + 0.17F, 0.012F);
		}

		head(t, b, seven, n, paint, light);

		for (int side = -1; side <= 1; side += 2) {
			// The odd arm of the old one came from another droid.
			int arm = seven && side > 0 ? 0xD9A032 : paint;
			int pad = side < 0 ? Rig.PAD_R : Rig.PAD_L;
			int upper = pad + 1;
			t.solid().all().tint(arm).tile(Folk2Tiles.DOCK_PLAIN).on(pad).block(side < 0 ? -0.13F : -0.07F, -0.12F, -0.13F, side < 0 ? 0.07F : 0.13F, 0.1F, 0.13F, 0.03F, 0.03F, 0.0F, 0.0F, Tailor.ALL);
			t.mid().white().part(Folk2Tiles.DOCK_BODY, 0.0F, 0.66F, 1.0F, 0.82F).box(side * 0.126F, -0.09F, -0.1F, side * 0.14F, -0.03F, 0.1F);
			t.all().tint(0x8A8E92).tile(PeopleTiles.METAL).on(upper).box(-0.045F, -b.upper, -0.05F, 0.045F, 0.0F, 0.02F);
			t.near().tint(STEEL).bar(0.0F, -0.05F, 0.055F, 0.0F, -b.upper + 0.03F, 0.06F, 0.02F);
			t.all().tint(0x8A8E92).tile(Folk2Tiles.JOINT);
			drum(t, upper + 1, 0.0, 0.0, 0.085, 0.075, 8);
			int fore = upper + 2;
			float f = b.foreW;
			t.tint(arm).tile(Folk2Tiles.DOCK_PLAIN).on(fore).block(-f, -b.fore + 0.1F, -f, f, -0.05F, f, 0.03F, 0.03F, 0.0F, 0.0F, Tailor.ALL);
			t.mid().white().part(Folk2Tiles.DOCK_BODY, 0.0F, 0.66F, 1.0F, 0.82F).box(-f - 0.006F, -b.fore + 0.11F, -f - 0.006F, f + 0.006F, -b.fore + 0.16F, f + 0.006F, Tailor.SIDES);
			gripper(t, b, side, arm);
			// Legs: rods above, heavy shins, feet with soles of rubber.
			int k = side < 0 ? 0 : Rig.LEG;
			float ankle = Build.ANKLE * b.footL / 0.24F;
			float half = (b.leg - ankle) * 0.5F;
			t.all().tint(0x8A8E92).tile(PeopleTiles.METAL).on(Rig.THIGH_R + k).box(-0.06F, -half, -0.06F, 0.06F, 0.02F, 0.06F);
			t.tint(paint).tile(Folk2Tiles.DOCK_PLAIN).block(-0.085F, -half * 0.78F, 0.02F, 0.085F, -half * 0.06F, 0.105F, 0.01F, 0.0F, 0.01F, 0.02F, Tailor.ALL);
			t.tint(0x8A8E92).tile(Folk2Tiles.JOINT);
			drum(t, Rig.KNEE_R + k, 0.0, 0.0, 0.08, 0.08, 8);
			t.tint(paint).tile(Folk2Tiles.DOCK_PLAIN).on(Rig.SHIN_R + k).block(-b.shinW, -half + 0.01F, -b.shinW, b.shinW, -0.03F, b.shinW, 0.035F, 0.035F, 0.0F, 0.0F, Tailor.ALL);
			t.on(Rig.FOOT_R + k).tint(Tailor.shade(0xFF000000 | paint, 0.86F)).block(-b.footW, -ankle + 0.035F, -0.13F, b.footW, 0.03F, b.footL - 0.13F, 0.03F, 0.05F, 0.0F, 0.0F, Tailor.ALL);
			t.tint(0x2C2E32).tile(Folk2Tiles.TREAD).box(-b.footW - 0.01F, -ankle, -0.14F, b.footW + 0.01F, -ankle + 0.04F, b.footL - 0.12F);
			t.mid().white().part(Folk2Tiles.DOCK_BODY, 0.0F, 0.66F, 1.0F, 0.82F).box(-b.footW * 0.8F, -ankle + 0.045F, b.footL - 0.135F, b.footW * 0.8F, -ankle + 0.09F, b.footL - 0.122F);
			t.all();
		}

		if (seven) {
			nest(t, b);
		}

		return t.white().done();
	}

	private static void head(Tailor t, Build b, boolean seven, int n, int paint, int light) {
		float w = b.headW;
		float d = b.headD;
		float h = b.headH;
		t.solid().all().on(Rig.HEAD).tint(0x8A8E92).tile(Folk2Tiles.JOINT).round(0.0F, -0.1F, -0.02F, 0.1F, 0.03F, 0.085F, 8, false, false);
		t.tint(paint).tile(Folk2Tiles.DOCK_PLAIN).block(-w, 0.02F, -d, w, h, d, 0.035F, 0.05F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.FRONT);
		t.tile(Folk2Tiles.DROID_FACE).block(-w, 0.02F, -d, w, h, d, 0.035F, 0.05F, 0.0F, 0.0F, Tailor.FRONT);
		float y = h * 0.6F;

		if (seven) {
			// One great eye and a small one that has got weak.
			lens(t, -w * 0.4F, y, d - 0.03F, 0.066F, 0.07F, light, InteriorScene.ANIM_SHIMMER);
			lens(t, w * 0.5F, y - 0.01F, d - 0.025F, 0.04F, 0.045F, 0xE8A050, InteriorScene.ANIM_FLICKER);
			// A dented brow plate over them, as of somebody who worries a little.
			t.solid().mid().on(Rig.BROW_R).tint(paint).tile(Folk2Tiles.DOCK_PLAIN).box(-w * 0.5F, 0.056F, d - 0.02F, w * 0.52F, 0.078F, d + 0.055F);
			t.on(Rig.BROW_L).box(-w * 0.34F, 0.032F, d - 0.02F, w * 0.44F, 0.052F, d + 0.04F);
		} else if (n % 3 == 0) {
			lens(t, -w * 0.45F, y, d - 0.03F, 0.048F, 0.05F, light, InteriorScene.ANIM_SHIMMER);
			lens(t, w * 0.45F, y, d - 0.03F, 0.048F, 0.05F, light, InteriorScene.ANIM_SHIMMER);
		} else if (n % 3 == 1) {
			lens(t, 0.0F, y, d - 0.03F, 0.075F, 0.08F, light, InteriorScene.ANIM_SHIMMER);
		} else {
			// A slit with three lamps.
			for (int i = -1; i <= 1; i++) {
				t.glow(InteriorScene.ANIM_SHIMMER).all().tintAlpha(0xF0000000 | light).plain().on(Rig.EYES).sheet(i * w * 0.5F - 0.026F, y - 0.016F, i * w * 0.5F + 0.026F, y + 0.016F, d + 0.003F, true, false);
			}

			t.solid().near().when(FigureModel.LIDS).on(Rig.LIDS).tint(DARK).tile(PeopleTiles.GRILLE).sheet(-w * 0.8F, y - 0.025F, w * 0.8F, y + 0.025F, d + 0.006F, true, false).when(FigureModel.ALWAYS);
		}

		// Its voice: the slots shine while it speaks.
		t.glow(InteriorScene.ANIM_FLICKER).mid().when(FigureModel.SPEAKS).on(Rig.HEAD).tintAlpha(0xC0000000 | light).plain();

		for (int i = -2; i <= 2; i++) {
			t.sheet(i * w * 0.13F - 0.006F, h * 0.12F, i * w * 0.13F + 0.006F, h * 0.24F, d + 0.004F, true, false);
		}

		t.solid().when(FigureModel.ALWAYS).near().tint(DARK).tile(PeopleTiles.METAL);

		// An aerial at the ear.
		t.box(w, h * 0.3F, -0.05F, w + 0.02F, h * 0.65F, 0.05F).bar(w + 0.012F, h * 0.5F, -0.02F, w + 0.02F, h + (seven ? 0.06F : 0.16F), -0.06F, 0.006F, 0.004F);

		if (seven) {
			t.bar(w + 0.02F, h + 0.06F, -0.06F, w + 0.07F, h + 0.09F, -0.1F, 0.005F);
		}

		t.all().white();
	}

	/** A gull has built its nest on his shoulder; he goes carefully. */
	private static void nest(Tailor t, Build b) {
		float x = b.chestW * 0.98F;
		float y = b.torso + 0.045F;
		float z = 0.03F;
		t.solid().all().on(Rig.CHEST).tint(0xA08A5C).cloth(PeopleTiles.WOOL, 0.3F).round(x, y - 0.03F, z, 0.1F, y + 0.055F, 0.135F, 8, false, false);
		t.mid().tint(0x6E5C3C).round(x, y + 0.02F, z, 0.125F, y + 0.021F, 0.12F, 8, true, false);
		t.near().tint(0xB59C68).plain();

		for (int i = 0; i < 9; i++) {
			double a = i * 0.72;
			double r = 0.128;
			t.bar(x + Math.sin(a) * r, y + 0.01F + (i % 3) * 0.018F, z + Math.cos(a) * r, x + Math.sin(a + 0.8) * r * 1.06, y + 0.03F + (i * 7 % 4) * 0.012F, z + Math.cos(a + 0.8) * r * 1.06, 0.006F);
		}

		t.tint(0xDDE6DA).block(x - 0.055F, y + 0.02F, z - 0.03F, x + 0.0F, y + 0.082F, z + 0.025F, 0.014F, 0.014F, 0.008F, 0.008F, Tailor.ALL);
		t.tint(0xCFDCD6).block(x + 0.008F, y + 0.02F, z - 0.01F, x + 0.06F, y + 0.076F, z + 0.045F, 0.014F, 0.014F, 0.008F, 0.008F, Tailor.ALL);
		t.tint(0xF4F2EA).block(x - 0.02F, y + 0.045F, z - 0.115F, x + 0.005F, y + 0.14F, z - 0.105F, 0.008F, 0.0F, 0.002F, 0.0F, Tailor.ALL).tint(0x4A4E54).block(x - 0.018F, y + 0.1F, z - 0.117F, x + 0.003F, y + 0.142F, z - 0.103F, 0.008F, 0.0F, 0.001F, 0.0F, Tailor.ALL);
		t.all().white();
	}

	// --- Menders ----------------------------------------------------------------------------------------------------

	/** Knee-high droids with thin arms that mend what others break: on short legs or on tracks. */
	private static FigureModel mender(int n) {
		boolean tracks = n % 2 == 1;
		boolean round = n % 3 == 0;
		Build b = new Build();
		b.leg = tracks ? 0.24F : 0.3F;
		b.torso = 0.38F;
		b.neck = 0.03F;
		b.headH = round ? 0.2F : 0.15F;
		b.headW = round ? 0.12F : 0.15F;
		b.headD = 0.11F;
		b.chestW = 0.17F;
		b.waistW = 0.17F;
		b.hipW = 0.16F;
		b.chestD = 0.15F;
		b.bellyD = 0.15F;
		b.hipD = 0.14F;
		b.armW = 0.03F;
		b.foreW = 0.032F;
		b.handW = 0.04F;
		b.thighW = 0.04F;
		b.shinW = 0.05F;
		b.upper = 0.23F;
		b.fore = 0.24F;
		b.footL = 0.19F;
		b.footW = 0.07F;
		b.feet = 0.1F;
		b.life = 1.2F;
		b.tempo = 1.35F;
		b.stride = 1.3F;
		b.rest = 0;
		int paint = PAINTS[Math.floorMod(n * 5 + 4, PAINTS.length)];
		int light = new int[] {0x7FE0E8, 0xFFB04A, 0x9CF08A}[n % 3];
		float h = b.torso;
		float w = b.chestW;
		float d = b.chestD;
		Tailor t = new Tailor(b);

		if (round) {
			// A barrel with a belt.
			t.on(Rig.CHEST).tint(0xE8E4D8).cloth(Folk2Tiles.DOCK_PLAIN, 0.5F).round(0.0F, 0.02F, 0.0F, w * 0.86F, h * 0.5F, w * 1.06F, 8, false, true).round(0.0F, h * 0.5F, 0.0F, w * 1.06F, h, w * 0.7F, 8, true, false);
			t.mid().tint(paint).tile(PeopleTiles.PLATE).round(0.0F, h * 0.42F, 0.0F, w * 1.09F, h * 0.58F, w * 1.09F, 8, true, true);
			t.near().white().part(Folk2Tiles.DOCK_BODY, 0.12F, 0.1F, 0.92F, 0.6F).sheet(-0.06F, h * 0.2F, 0.06F, h * 0.4F, w * 0.99F, true, false);
		} else {
			t.on(Rig.CHEST).tint(paint).tile(Folk2Tiles.DOCK_PLAIN).block(-w, 0.02F, -d, w, h, d, 0.03F, 0.03F, 0.01F, 0.01F, Tailor.ALL & ~Tailor.FRONT);
			t.tile(Folk2Tiles.DOCK_BODY).block(-w, 0.02F, -d, w, h, d, 0.03F, 0.03F, 0.01F, 0.01F, Tailor.FRONT);
			// Tools stick out of its back.
			t.mid().tint(STEEL).tile(PeopleTiles.METAL).bar(-w * 0.5F, h * 0.5F, -d - 0.02F, -w * 0.7F, h + 0.16F, -d - 0.04F, 0.011F).bar(0.02F, h * 0.5F, -d - 0.02F, 0.04F, h + 0.2F, -d - 0.05F, 0.013F).bar(w * 0.5F, h * 0.5F, -d - 0.02F, w * 0.7F, h + 0.12F, -d - 0.03F, 0.011F);
			t.tint(0xB4573A).box(w * 0.62F, h + 0.05F, -d - 0.05F, w * 0.82F, h + 0.15F, -d - 0.015F).tint(DARK).box(-w * 0.8F, h + 0.13F, -d - 0.06F, -w * 0.62F, h + 0.18F, -d - 0.02F);
			t.tint(DARK).box(-w * 0.8F, h * 0.12F, -d - 0.05F, w * 0.8F, h * 0.62F, -d + 0.01F);
		}

		t.all().on(Rig.HEAD).tint(DARK).tile(Folk2Tiles.JOINT).round(0.0F, -0.05F, 0.0F, 0.04F, 0.03F, 0.04F, 6, false, false);
		float hw = b.headW;
		float hh = b.headH;
		float hd = b.headD;

		if (round) {
			t.tint(0xE8E4D8).cloth(Folk2Tiles.DOCK_PLAIN, 0.4F).round(0.0F, 0.02F, 0.0F, hw * 0.9F, hh * 0.6F, hw * 1.08F, 8, false, true).round(0.0F, hh * 0.6F, 0.0F, hw * 1.08F, hh, hw * 0.6F, 8, true, false);
			lens(t, 0.0F, hh * 0.56F, hd - 0.03F, 0.055F, 0.07F, light, InteriorScene.ANIM_SHIMMER);
		} else {
			// Two eyes on a bar, like glasses.
			t.tint(paint).tile(Folk2Tiles.DOCK_PLAIN).block(-hw, 0.03F, -hd * 0.7F, hw, hh, hd * 0.7F, 0.02F, 0.02F, 0.0F, 0.0F, Tailor.ALL);
			lens(t, -hw * 0.5F, hh * 0.58F, hd * 0.62F, 0.048F, 0.06F, light, InteriorScene.ANIM_SHIMMER);
			lens(t, hw * 0.5F, hh * 0.58F, hd * 0.62F, 0.048F, 0.06F, light, InteriorScene.ANIM_SHIMMER);
		}

		t.glow(InteriorScene.ANIM_FLICKER).mid().when(FigureModel.SPEAKS).on(Rig.CHEST).tintAlpha(0xD0000000 | light).plain().sheet(-0.05F, h * 0.66F, 0.05F, h * 0.72F, (round ? w * 0.9F : d) + 0.006F, true, false);
		t.solid().when(FigureModel.ALWAYS).near().on(Rig.HEAD).tint(DARK).plain().bar(-hw * 0.6F, hh * 0.9F, -0.02F, -hw * 0.75F, hh + 0.14F, -0.04F, 0.005F);
		t.glow(InteriorScene.ANIM_BLINK).tintAlpha(0xFFFF6040).box(-hw * 0.75F - 0.01F, hh + 0.13F, -0.05F, -hw * 0.75F + 0.01F, hh + 0.15F, -0.03F).solid();

		for (int side = -1; side <= 1; side += 2) {
			int pad = side < 0 ? Rig.PAD_R : Rig.PAD_L;
			t.all().tint(paint).tile(PeopleTiles.PLATE).on(pad).block(-0.05F, -0.05F, -0.05F, 0.05F, 0.05F, 0.05F, 0.012F, 0.012F, 0.012F, 0.012F, Tailor.ALL);
			t.tint(STEEL).tile(PeopleTiles.METAL).on(pad + 1).box(-0.024F, -b.upper, -0.024F, 0.024F, 0.0F, 0.024F).tint(DARK).on(pad + 2).box(-0.036F, -0.036F, -0.036F, 0.036F, 0.036F, 0.036F);
			t.tint(paint).tile(Folk2Tiles.DOCK_PLAIN).on(pad + 3).block(-0.034F, -b.fore + 0.05F, -0.034F, 0.034F, -0.03F, 0.034F, 0.01F, 0.01F, 0.0F, 0.0F, Tailor.ALL);
			gripper(t, b, side, 0xB8BCC0);

			if (!tracks) {
				int k = side < 0 ? 0 : Rig.LEG;
				float ankle = Build.ANKLE * b.footL / 0.24F;
				float half = (b.leg - ankle) * 0.5F;
				t.all().tint(0x8A8E92).tile(PeopleTiles.METAL).on(Rig.THIGH_R + k).box(-0.035F, -half, -0.035F, 0.035F, 0.03F, 0.035F).tint(DARK).on(Rig.KNEE_R + k).box(-0.045F, -0.04F, -0.045F, 0.045F, 0.04F, 0.045F);
				t.tint(paint).tile(Folk2Tiles.DOCK_PLAIN).on(Rig.SHIN_R + k).block(-0.055F, -half, -0.055F, 0.055F, -0.02F, 0.055F, 0.014F, 0.014F, 0.0F, 0.0F, Tailor.ALL);
				t.on(Rig.FOOT_R + k).tint(DARK).tile(Folk2Tiles.TREAD).block(-b.footW, -ankle, -0.08F, b.footW, 0.012F, b.footL - 0.08F, 0.018F, 0.03F, 0.0F, 0.0F, Tailor.ALL);
			}
		}

		if (tracks) {
			// Two tracks and what carries it between them.
			t.all().tint(0x8A8E92).tile(Folk2Tiles.JOINT).on(Rig.PELVIS).round(0.0F, -0.13F, 0.0F, 0.07F, 0.04F, 0.1F, 6, false, false);
			t.on(Rig.ROOT).tint(paint).tile(Folk2Tiles.DOCK_PLAIN).block(-0.11F, 0.05F, -0.16F, 0.11F, 0.14F, 0.16F, 0.02F, 0.03F, 0.0F, 0.0F, Tailor.ALL);

			for (int side = -1; side <= 1; side += 2) {
				t.tint(0x5A5E64).tile(Folk2Tiles.TREAD).block(side < 0 ? -0.2F : 0.1F, 0.05F, -0.2F, side < 0 ? -0.1F : 0.2F, 0.14F, 0.2F, 0.0F, 0.06F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BOTTOM);
				t.block(side < 0 ? -0.2F : 0.1F, 0.0F, -0.2F, side < 0 ? -0.1F : 0.2F, 0.05F, 0.2F, 0.0F, 0.0F, 0.0F, 0.045F, Tailor.ALL & ~Tailor.TOP);
				t.near().tint(STEEL).tile(InteriorAtlas.WHITE).box(side * 0.2F, 0.05F, -0.12F, side * 0.206F, 0.09F, -0.06F).box(side * 0.2F, 0.05F, 0.06F, side * 0.206F, 0.09F, 0.12F).box(side * 0.2F, 0.05F, -0.03F, side * 0.206F, 0.09F, 0.03F).all();
			}
		}

		return t.white().done();
	}
}
