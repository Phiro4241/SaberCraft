package com.phiro.sabercraft.client.voyage.figure;

import java.util.Map;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.tiles.Folk2Tiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;

/**
 * Phase 34: everyone with a name of their own. Each is dressed by hand: a body, a face, clothes and
 * one thing one remembers. (What stands after a colon in a look is {@code v}: {@code jorin:bare}.)
 */
final class Looks {
	private Looks() {
	}

	static void all(Map<String, Figures.Maker> to) {
		to.put("sefa", v -> sefa());
		to.put("oswin", v -> oswin());
		to.put("juna", v -> juna());
		to.put("marl", v -> marl());
		to.put("bo", Looks::bo);
		to.put("oda", v -> oda());
		to.put("pip", v -> pip());
		to.put("ansa", v -> ansa());
		to.put("nilo", v -> nilo());
		to.put("bexa", v -> bexa());
		to.put("tarn", v -> tarn());
		to.put("denn", Troops::denn);
		to.put("hesk", v -> hesk());
		to.put("merrit", v -> merrit());
		to.put("caro", v -> caro());
		to.put("wenna", v -> wenna());
		to.put("ilyra", v -> ilyra());
		to.put("elin", v -> elin());
		to.put("thorne", v -> thorne());
		to.put("stroud", Troops::stroud);
		to.put("vane", v -> vane());
		to.put("jorin", Looks::jorin);
		to.put("corin", v -> corin());
		to.put("rusk", Looks::rusk);
		to.put("kesh", Looks::kesh);
		to.put("twin", Looks::twin);
		Crew.all(to);
		Troops.all(to);
		Imperials.all(to);
		Crowds.all(to);
		Droids.all(to);
	}

	// --- The harbour ----------------------------------------------------------------------------------------------------

	/** She keeps the harbour: a long teal coat, a captain's cap, the left arm of metal, her book at the hip. */
	private static FigureModel sefa() {
		Build b = new Build().size(0.97F).broad(1.07F).old(0.25F);
		b.rest = 4;
		b.swagger = 0.3F;
		Wardrobe w = new Wardrobe(b).colours(0xC08C68, 0xBDBAB2, 0x5E8486);
		w.shirt(PeopleTiles.JERSEY, PeopleTiles.WOOL, 0xB4573A);
		w.legs(PeopleTiles.TROUSERS, 0x4C4A46, 0.0F, 1.0F).boots(PeopleTiles.BOOT, 0x4A3424, 0.014F, 0.75F);
		w.belt(0x5A3A26, 0.012F, false);
		w.coat(PeopleTiles.COAT, PeopleTiles.COAT_BACK, 0x2C5A60, 0x9A4E36, 0.028F, 0.07F, 1.3F);
		w.sleeve(-1, PeopleTiles.SLEEVE, 0x2C5A60, 0.022F, 1.0F).hand(-1, 0).cuff(-1, 0x9A4E36, 0.028F, 0.72F, 1.0F);
		// The other sleeve ends above the metal.
		w.metalArm(1, 0xFFFFFF).sleeve(1, PeopleTiles.SLEEVE, 0x2C5A60, 0.03F, 0.18F);
		w.collar(PeopleTiles.FELT, 0x2C5A60, 0.07F, 0.03F).scarf(PeopleTiles.WOOL, 0xD9C9A4, 0.0F, true);
		w.head(PeopleTiles.FACE_OLD, 0, 1, 2, 1.0F).under().hair(Wardrobe.BUN).cap(0x24464C, 0x17191B);
		w.bit(Rig.HEAD, 0xD8B25A, -0.026F, b.headH * 0.86F, b.headD + 0.02F, 0.026F, b.headH * 0.98F, b.headD + 0.03F);
		w.bit(Rig.HEAD, 0x24464C, -0.008F, b.headH * 0.88F, b.headD + 0.03F, 0.008F, b.headH * 0.96F, b.headD + 0.033F);
		// The harbour book on its chain.
		w.t.mid().on(Rig.DANGLE).white().part(PeopleTiles.BOOK, 0.06F, 0.0F, 0.5F, 1.0F).box(-b.hipW - 0.09F, -0.2F, -0.09F, -b.hipW - 0.035F, 0.03F, 0.09F).all();
		w.bit(Rig.DANGLE, 0xE8DEC2, -b.hipW - 0.082F, -0.196F, -0.094F, -b.hipW - 0.043F, 0.026F, 0.094F);
		w.atBelt("keys", 0.1F, 0.03F, false);
		return w.done();
	}

	/** He rings the bells: tall and bent, a white beard to the belt, a brass horn at one ear. */
	private static FigureModel oswin() {
		Build b = new Build().size(1.04F).broad(0.88F).old(0.95F);
		b.rest = 2;
		Wardrobe w = new Wardrobe(b).colours(0xE0B496, 0xE4E0D6, 0x6C8494);
		w.shirt(PeopleTiles.SHIRT, PeopleTiles.BACK, 0xC9BD9E);
		w.legs(PeopleTiles.TROUSERS_PATCH, 0x5E5648, 0.0F, 1.0F).boots(PeopleTiles.BOOT, 0x4E3C2C, 0.012F, 0.5F);
		w.sleeves(PeopleTiles.SLEEVE, 0x55694E, 0.022F, 1.0F);
		w.hands(0);
		// Gloves without fingers, for the ropes.
		w.cuffs(0x8A5A3A, 0.012F, 0.82F, 1.12F);
		w.over(PeopleTiles.QUILT, PeopleTiles.QUILT, 0x55694E, 0.026F, 0.02F);
		w.tails(PeopleTiles.QUILT, PeopleTiles.QUILT, 0x55694E, 0x8A7A58, 0.026F, 0.01F, 1.1F);
		w.belt(0x6A4A2E, 0.034F, false).atBelt("bell", 0.13F, 0.03F, false).atBelt("rope", -0.13F, 0.04F, true);
		w.scarf(PeopleTiles.WOOL, 0xC98A3C, 0.42F, false);
		w.head(PeopleTiles.FACE_OLD, 3, 2, 3, 1.35F).hair(Wardrobe.CROWN).beard(Wardrobe.LONG_BEARD);
		// The horn: from the left ear out, wide at its mouth, on a strap round the head.
		Tailor t = w.t.mid().on(Rig.HEAD).tint(0xD8AC5C).tile(PeopleTiles.METAL);
		float x = b.headW;
		float y = b.headH * 0.5F;
		t.bar(x - 0.01F, y, -0.01F, x + 0.06F, y + 0.02F, 0.0F, 0.016F, 0.02F).bar(x + 0.055F, y + 0.01F, -0.01F, x + 0.12F, y + 0.13F, 0.05F, 0.02F, 0.052F);
		t.tint(0x3A2C1C).plain().bar(x + 0.118F, y + 0.127F, 0.049F, x + 0.123F, y + 0.136F, 0.053F, 0.042F);
		t.near().tint(0x5A3E2A).cloth(PeopleTiles.LEATHER).box(-x - 0.016F, b.headH * 0.7F, -0.03F, x + 0.016F, b.headH + 0.012F, 0.005F, Tailor.LEFT | Tailor.RIGHT | Tailor.TOP | Tailor.FRONT);
		t.all();
		return w.done();
	}

	/** She repairs whatever flies: orange dungarees, goggles, copper hair with a teal streak, one glove, oil on the cheek. */
	private static FigureModel juna() {
		Build b = new Build().size(0.94F).broad(0.92F);
		b.life = 1.35F;
		b.tempo = 1.12F;
		b.swagger = 0.6F;
		b.rest = 3;
		b.mood = 0.35F;
		Wardrobe w = new Wardrobe(b).colours(0xE4B48E, 0xA8522A, 0x3E8A6A);
		w.trunk(PeopleTiles.STRIPES, PeopleTiles.STRIPES, 0x5EA8A0, 0.0F, 1.0F, -0.07F);
		w.sleeves(PeopleTiles.STRIPES, 0x5EA8A0, 0.012F, 0.26F).bareArm(-1, 0.1F).bareArm(1, 0.1F).hand(-1, 0).hand(1, 0x6A4A34);
		w.straps(PeopleTiles.BIB, 0xD8782E, 0.014F, true);
		w.trunk(PeopleTiles.TROUSERS, PeopleTiles.TROUSERS, 0xD8782E, 0.013F, 0.34F, -0.08F);
		w.legs(PeopleTiles.TROUSERS_PATCH, 0xD8782E, 0.008F, 0.9F).boots(PeopleTiles.BOOT, 0x3E3630, 0.016F, 0.42F);
		w.belt(0x4A3626, 0.026F, false).pouches(0x7A5638, 0.026F, 1 | 2).atBelt("wrench", 0.12F, 0.03F, true);
		w.kneePads(PeopleTiles.LEATHER, 0x6A5644);
		w.head(PeopleTiles.FACE_CHILD, 6, 0, 1, 0.8F).hair(Wardrobe.TAIL).goggles(0x3A2C24, true);
		Tailor t = w.t;
		// The teal lock, loose strands before the ears, a smear of oil.
		t.mid().on(Rig.HEAD).tint(0x3FB4A6).tile(PeopleTiles.HAIR_FRINGE).sheet(b.headW * 0.2F, b.headH * 0.5F, b.headW * 1.04F, b.headH * 0.92F, b.headD + 0.02F, true, false);
		t.tint(0x3FB4A6).cloth(PeopleTiles.HAIR).box(b.headW - 0.002F, b.headH * 0.22F, b.headD * 0.45F, b.headW + 0.018F, b.headH * 0.84F, b.headD + 0.018F);
		t.tint(0xA8522A).box(-b.headW - 0.018F, b.headH * 0.3F, b.headD * 0.5F, -b.headW + 0.002F, b.headH * 0.84F, b.headD + 0.016F);
		t.near().tintAlpha(0xFF4A3A34).plain().sheet(-b.headW * 0.86F, b.headH * 0.27F, -b.headW * 0.5F, b.headH * 0.33F, b.headD + 0.002F, true, false);
		t.sheet(-b.headW * 0.72F, b.headH * 0.33F, -b.headW * 0.44F, b.headH * 0.36F, b.headD + 0.002F, true, false).all();
		w.scarf(PeopleTiles.PLAID, 0xB84A32, 0.0F, true);
		return w.done();
	}

	/** The landlord: a big man with a belly, a bald head, a full beard, an anchor on his arm, a towel on his shoulder. */
	private static FigureModel marl() {
		Build b = new Build().size(1.03F).broad(1.3F);
		b.bellyD = 0.205F;
		b.waistW *= 1.1F;
		b.chestD *= 1.05F;
		b.hipD *= 1.1F;
		b.rest = 5;
		b.swagger = 0.5F;
		b.mood = 0.25F;
		Wardrobe w = new Wardrobe(b).colours(0xC78E68, 0x4A3A34, 0x4A5A4A);
		w.trunk(PeopleTiles.SHIRT, PeopleTiles.BACK, 0x7C3C4C, 0.0F, 1.0F, -0.07F);
		w.sleeves(PeopleTiles.SLEEVE, 0x7C3C4C, 0.012F, 0.58F).cuffs(0x8C4C5A, 0.03F, 0.0F, 0.2F);
		w.arm(-1, Folk2Tiles.TATTOO, 0xC78E68, 0.5F).bareArm(1, 0.5F).hands(0);
		w.legs(PeopleTiles.TROUSERS, 0x4A443E, 0.0F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x3A2A20, 0.01F, 0.5F);
		w.belt(0x4A3222, 0.01F, false);
		w.apron(0xD9CDB2, 0.022F, 0.34F, 1.15F);
		w.towel(1, PeopleTiles.PLAID, 0xE4DCC6);
		w.head(PeopleTiles.FACE_ROUGH, 0, 1, 0, 1.4F).beard(Wardrobe.FULL).earrings(0xE0B654, false);
		// A little grey in the beard; the shine on his head.
		w.t.near().on(Rig.HEAD).tint(0x9A9088).cloth(PeopleTiles.HAIR);
		w.t.box(-0.05F, -b.headH * 0.15F, b.headD * 0.9F, 0.05F, b.headH * 0.06F, b.headD + 0.028F).all();
		return w.done();
	}

	/** The last one who fishes the deep fog: yellow oilskins, a sou'wester, a lamp on the chest, a hook. */
	/** {@code bound}: both hands in bandages. */
	private static FigureModel bo(String v) {
		boolean bound = v.equals("bound");
		Build b = new Build().size(1.06F).broad(1.16F).old(0.2F);
		b.swagger = 0.8F;
		b.rest = 0;
		Wardrobe w = new Wardrobe(b).colours(0xB97F5C, 0xD6D0C2, 0x5C7C8C);
		w.shirt(PeopleTiles.JERSEY, PeopleTiles.WOOL, 0x3C5A68);
		w.legs(PeopleTiles.OILSKIN, 0x5A6A5A, 0.004F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x3E4A42, 0.02F, 1.0F);
		w.over(PeopleTiles.JACKET, PeopleTiles.OILSKIN, 0xE0AC34, 0.026F, 0.0F);
		w.tails(PeopleTiles.OILSKIN, PeopleTiles.OILSKIN, 0xD9A430, 0x6A5A3A, 0.028F, 0.006F, 1.45F);
		w.sleeves(PeopleTiles.OILSKIN, 0xE0AC34, 0.022F, 1.0F).hands(bound ? 0xE6DECC : 0x5A4634);
		w.belt(0x4A3A2A, 0.036F, false).atBelt("hook", -0.12F, 0.04F, false).atBelt("rope", 0.13F, 0.04F, false).atBelt("flask", 0.12F, 0.04F, true);
		w.mantle(Folk2Tiles.TIDE_CAPE, 0xE0AC34, 0.032F, 0.6F, false);
		w.head(PeopleTiles.FACE_OLD, 1, 2, 0, 1.4F).under().hair(Wardrobe.CROP).beard(Wardrobe.FULL).souwester(0xE0AC34);
		// The lamp at his chest that brings him home.
		Tailor t = w.t.near().on(Rig.CHEST).tint(0x8A6A3A).tile(PeopleTiles.METAL);
		float y = b.torso * 0.56F;
		float z = b.chestD + 0.055F;
		t.box(-0.045F, y + 0.05F, z, 0.045F, y + 0.068F, z + 0.07F).box(-0.045F, y - 0.06F, z, 0.045F, y - 0.044F, z + 0.07F).box(-0.012F, y + 0.068F, z + 0.02F, 0.012F, y + 0.1F, z + 0.04F);
		t.glow(1).tint(0xFFC468).plain().box(-0.032F, y - 0.044F, z + 0.01F, 0.032F, y + 0.05F, z + 0.06F).solid().all().white();
		return w.done();
	}

	/** She keeps the names of the lost: a slate robe, a white cloth over the hair, a stole of small plates, hammer and chisel. */
	private static FigureModel oda() {
		Build b = new Build().size(0.99F).broad(1.04F);
		b.rest = 2;
		b.life = 0.75F;
		b.tempo = 0.85F;
		b.stride = 0.8F;
		Wardrobe w = new Wardrobe(b).colours(0x6E4832, 0x3A3230, 0x3A2A20);
		w.legs(PeopleTiles.LINEN, 0x4A5058, 0.0F, 1.0F).boots(PeopleTiles.SHOE, 0x3A3430, 0.004F, 0.0F);
		w.trunk(PeopleTiles.ROBE, PeopleTiles.BACK, 0x66757F, 0.012F, 1.02F, 0.05F);
		w.skirt(PeopleTiles.LINEN, 0x66757F, 0.016F, 0.93F, 0.05F);
		w.sleeves(PeopleTiles.SLEEVE, 0x66757F, 0.03F, 0.96F).hands(0);
		w.belt(0xCFC4A6, 0.022F, true).atBelt("mallet", -0.15F, 0.03F, false).atBelt("chisel", 0.16F, 0.03F, false);
		w.stole(Folk2Tiles.NAMES, 0xFFFFFF, 0.055F, 0.02F, -0.24F);
		w.head(PeopleTiles.FACE_SOFT, 3, 3, 1, 1.0F);
		// The cloth: over brow and cheeks, down on the shoulders.
		Tailor t = w.t.all().on(Rig.HEAD).tint(0xEDE8DA).cloth(PeopleTiles.LINEN, 0.5F);
		float hw = b.headW + 0.02F;
		float d = b.headD + 0.02F;
		float h = b.headH;
		t.block(-hw, h * 0.78F, -d, hw, h + 0.026F, d, 0.014F, 0.014F, 0.0F, 0.0F, Tailor.SIDES | Tailor.TOP);
		t.box(-hw, -0.03F, -d, hw, h * 0.79F, d * 0.3F, Tailor.LEFT | Tailor.RIGHT | Tailor.BACK);
		t.mid().box(-hw, -0.045F, -d * 0.4F, hw, h * 0.07F, d + 0.004F, Tailor.ALL);
		t.near().tint(0x66757F).box(-hw - 0.004F, h * 0.86F, -d - 0.004F, hw + 0.004F, h * 0.94F, d + 0.004F, Tailor.SIDES);
		t.all().tint(0xEDE8DA).cloth(PeopleTiles.LINEN, 0.5F).on(Rig.HAIR1).block(-hw * 0.96F, -h * 0.5F, -d - 0.03F, hw * 0.96F, h * 0.5F, -d + 0.02F, 0.0F, 0.0F, 0.02F, 0.0F,
				Tailor.ALL);
		w.mantle(PeopleTiles.LINEN, 0xEDE8DA, 0.022F, 0.84F, false);
		return w.done();
	}

	/** Eight, always running: a jersey much too big, short trousers, shells on a string, a plaster on the nose. */
	private static FigureModel pip() {
		Build b = Build.child(1.24F);
		b.mood = 0.5F;
		b.rest = 0;
		Wardrobe w = new Wardrobe(b).colours(0xDCA47C, 0xC89A58, 0x4E7A9A);
		w.legs(PeopleTiles.TROUSERS_PATCH, 0x7A6A50, 0.012F, 0.5F).bareLegs(0.5F, false).boots(PeopleTiles.BOOT, 0x6A4A34, 0.01F, 0.24F);
		// One sock up, one down.
		w.t.near().on(Rig.SHIN_R).tint(0xD8CDB2).cloth(PeopleTiles.WOOL).box(-b.shinW * 0.94F, -b.leg * 0.44F, -b.shinW * 0.94F, b.shinW * 0.94F, -b.leg * 0.18F, b.shinW * 0.94F).all();
		w.trunk(PeopleTiles.STRIPES, PeopleTiles.STRIPES, 0x4E9A94, 0.022F, 1.02F, -0.2F);
		w.sleeves(PeopleTiles.STRIPES, 0x4E9A94, 0.02F, 0.8F).bareArm(-1, 0.55F).bareArm(1, 0.55F).hands(0);
		w.cuffs(0x3E7E7A, 0.026F, 0.46F, 0.66F);
		w.beads(0xF0E6D2, 0xD8937A, 7, 0.02F, 0.085F, 0.03F);
		w.satchel(0x9A7448, 0.03F);
		w.head(PeopleTiles.FACE_CHILD, 2, 0, 0, 0.6F).hair(Wardrobe.MESSY);
		w.bit(Rig.HEAD, 0xE8D8B8, -0.034F, b.headH * 0.42F, b.headD + 0.004F, 0.034F, b.headH * 0.47F, b.headD + 0.018F);
		return w.done();
	}

	/** The doctor: a white coat over sea green, a cloud of dark hair, round glasses, the medics' band on her arm. */
	private static FigureModel ansa() {
		Build b = new Build().size(0.98F).broad(0.94F);
		b.rest = 1;
		b.tempo = 1.05F;
		Wardrobe w = new Wardrobe(b).colours(0x8A5A3E, 0x2A2220, 0x3A281C);
		w.shirt(PeopleTiles.TUNIC, PeopleTiles.BACK, 0x4E9A88);
		w.legs(PeopleTiles.TROUSERS, 0x56626A, 0.0F, 1.0F).boots(PeopleTiles.SHOE, 0x4A4038, 0.006F, 0.25F);
		w.belt(0x5A4434, 0.01F, false);
		w.coat(PeopleTiles.LABCOAT, PeopleTiles.COAT_BACK, 0xF2EEE2, 0xC8C2B2, 0.024F, 0.085F, 1.0F);
		w.sleeves(PeopleTiles.SLEEVE, 0xF2EEE2, 0.018F, 0.72F).cuffs(0xE2DCCC, 0.032F, 0.36F, 0.56F).bareArm(-1, 0.6F).bareArm(1, 0.6F).hands(0);
		w.armband(1, Folk2Tiles.MEDIC, 0xFFFFFF, 0.024F, 0.25F, 0.72F);
		w.satchel(0x9A5A3A, 0.03F);
		w.t.near().on(Rig.DANGLE).white().tile(Folk2Tiles.MEDIC).box(b.hipW + 0.1F, -0.185F, -0.065F, b.hipW + 0.108F, -0.045F, 0.065F).all();
		w.head(PeopleTiles.FACE_SOFT, 6, 0, 1, 1.05F).hair(Wardrobe.CURLS).glasses(0xC8A050).earrings(0xE8DCC0, true);
		// The scanner round her neck: two tubes and a small lit disc.
		Tailor t = w.t.near().on(Rig.CHEST).tint(0x3A4448).plain();
		float h = b.torso;
		float z = b.chestD + 0.034F;
		t.bar(-0.1F, h, z - 0.05F, -0.05F, h * 0.72F, z, 0.009F).bar(0.1F, h, z - 0.05F, 0.02F, h * 0.72F, z, 0.009F).bar(-0.05F, h * 0.72F, z, -0.015F, h * 0.6F, z + 0.006F, 0.009F);
		t.bar(0.02F, h * 0.72F, z, -0.015F, h * 0.6F, z + 0.006F, 0.009F).tint(0xB8BCB8).box(-0.042F, h * 0.54F, z - 0.002F, 0.012F, h * 0.62F, z + 0.016F);
		t.glow(2).tint(0x8CF0D8).box(-0.028F, h * 0.56F, z + 0.016F, -0.002F, h * 0.6F, z + 0.018F).solid().all().white();
		return w.done();
	}

	/** He deals in parts: long and thin, a waxed moustache, a brass loupe at one eye, pockets everywhere. */
	private static FigureModel nilo() {
		Build b = new Build().size(1.06F).broad(0.84F);
		b.poke = 0.02F;
		b.stoop = 6.0F;
		b.rest = 2;
		b.life = 1.2F;
		Wardrobe w = new Wardrobe(b).colours(0xD8A680, 0x3A302C, 0x6A5A3A);
		w.shirt(PeopleTiles.SHIRT, PeopleTiles.BACK, 0xD6C8A8);
		w.sleeves(PeopleTiles.STRIPES, 0xD6C8A8, 0.012F, 0.92F).hands(0);
		w.legs(PeopleTiles.TROUSERS, 0x5A4A5A, 0.0F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x4A3424, 0.01F, 0.6F);
		w.over(PeopleTiles.VEST, PeopleTiles.BACK, 0x8A6A2E, 0.018F, -0.06F);
		w.belt(0x4A3424, 0.03F, false).pouches(0x8A6242, 0.03F, 1 | 2 | 4 | 8 | 16);
		w.straps(PeopleTiles.BANDOLIER, 0x7A5434, 0.028F, true);
		// Garters on the sleeves.
		w.armband(-1, PeopleTiles.LEATHER, 0x8A3A32, 0.018F, 0.72F, 0.9F).armband(1, PeopleTiles.LEATHER, 0x8A3A32, 0.018F, 0.72F, 0.9F);
		w.head(PeopleTiles.FACE_GAUNT, 1, 1, 0, 1.9F).hair(Wardrobe.SWEPT);
		Tailor t = w.t.near().on(Rig.HEAD).tint(0x3A302C).cloth(PeopleTiles.HAIR);
		float z = b.headD + 0.012F;
		float y = b.headH * 0.3F;

		for (int side = -1; side <= 1; side += 2) {
			t.bar(0.0F, y, z, side * 0.075F, y - 0.012F, z, 0.014F, 0.012F).bar(side * 0.075F, y - 0.012F, z, side * 0.125F, y + 0.03F, z - 0.004F, 0.011F, 0.004F);
		}

		// The loupe before the right eye, on its strap.
		float x = -b.headW * 0.42F;
		float e = b.headH * 0.53F;
		t.tint(0xC8984A).tile(PeopleTiles.METAL).bar(x, e, b.headD, x, e, b.headD + 0.05F, 0.048F, 0.044F).bar(x, e, b.headD + 0.05F, x, e, b.headD + 0.085F, 0.034F, 0.038F);
		t.white().tile(PeopleTiles.LENS).sheet(x - 0.036F, e - 0.036F, x + 0.036F, e + 0.036F, b.headD + 0.087F, true, false);
		t.tint(0x4A3424).cloth(PeopleTiles.LEATHER).box(-b.headW - 0.018F, e - 0.012F, -b.headD - 0.02F, b.headW + 0.018F, e + 0.014F, b.headD * 0.2F, Tailor.LEFT | Tailor.RIGHT | Tailor.BACK);
		t.box(-b.headW - 0.018F, e - 0.012F, b.headD * 0.2F, -b.headW, e + 0.014F, b.headD + 0.006F).box(-b.headW, e - 0.012F, b.headD, x - 0.04F, e + 0.014F, b.headD + 0.006F);
		t.bar(x + 0.04F, e + 0.02F, b.headD + 0.004F, b.headW + 0.01F, b.headH * 0.8F, b.headD + 0.004F, 0.008F);
		// Small parts for sale on his chest: they catch the light.
		w.lamp(Rig.CHEST, 0.09F, b.torso * 0.62F, b.chestD + 0.04F, 0.011F, 0x7CC8FF, 1).lamp(Rig.CHEST, 0.055F, b.torso * 0.62F, b.chestD + 0.04F, 0.011F, 0xFFB45A, 2);
		return w.done();
	}

	/** She deals in salt and spices: small and round, a red embroidered skirt, a big shawl, gold at the ears. */
	private static FigureModel bexa() {
		Build b = new Build().size(0.91F).broad(1.22F);
		b.bellyD *= 1.2F;
		b.rest = 4;
		b.life = 1.2F;
		b.mood = 0.3F;
		Wardrobe w = new Wardrobe(b).colours(0xAA7350, 0x2E2220, 0x4A3020);
		w.shirt(PeopleTiles.DRESS, PeopleTiles.BACK, 0xEBDDBE);
		w.sleeves(PeopleTiles.SLEEVE, 0xEBDDBE, 0.026F, 0.74F).cuffs(0xC8783A, 0.034F, 0.42F, 0.56F).bareArm(-1, 0.55F).bareArm(1, 0.55F).hands(0);
		w.bracelets(-1, 0xE0B654, 3).bracelets(1, 0xE0B654, 2);
		w.legs(PeopleTiles.LINEN, 0x6A3A3A, 0.0F, 1.0F).boots(PeopleTiles.SHOE, 0x6A3A2A, 0.004F, 0.0F);
		w.skirt(Folk2Tiles.FOLK_SKIRT, 0xFFFFFF, 0.014F, 0.9F, 0.11F);
		w.belt(0x3E7C7A, 0.026F, true).pouches(0xB08A5A, 0.03F, 1 | 8);
		w.mantle(PeopleTiles.PLAID, 0xE09040, 0.026F, 0.62F, true);
		w.beads(0xE0B654, 0x4FA8A0, 9, 0.016F, 0.11F, 0.05F);
		w.head(PeopleTiles.FACE_SOFT, 6, 1, 1, 1.1F).under().hair(Wardrobe.WAVES).headscarf(PeopleTiles.TRIM, 0x3FA09A);
		Tailor t = w.t.near().on(Rig.HEAD).tint(0xE8BE5C).plain();

		for (int side = -1; side <= 1; side += 2) {
			float x = side * (b.headW + 0.02F);
			t.box(x - 0.006F, b.headH * 0.05F, -0.045F, x + 0.006F, b.headH * 0.07F, 0.04F).box(x - 0.006F, b.headH * 0.05F, -0.045F, x + 0.006F, b.headH * 0.27F, -0.035F)
					.box(x - 0.006F, b.headH * 0.05F, 0.03F, x + 0.006F, b.headH * 0.27F, 0.04F).box(x - 0.006F, b.headH * 0.25F, -0.045F, x + 0.006F, b.headH * 0.27F, 0.04F);
		}

		t.all().white();
		return w.done();
	}

	/** He speaks for the town: upright, silver hair, a dark buttoned coat, white gloves, the chain of his office. */
	private static FigureModel tarn() {
		Build b = new Build().size(1.02F).broad(0.95F);
		b.rest = 1;
		b.life = 0.7F;
		b.tempo = 0.9F;
		b.mood = -0.2F;
		Wardrobe w = new Wardrobe(b).colours(0xD9AE92, 0xC6C6C2, 0x5A6A72);
		w.shirt(PeopleTiles.SHIRT, PeopleTiles.BACK, 0xE6E0D0);
		w.legs(PeopleTiles.TROUSERS, 0x3C4242, 0.0F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x22201E, 0.01F, 0.8F);
		w.over(PeopleTiles.COAT, PeopleTiles.COAT_BACK, 0x47584F, 0.024F, 0.02F);
		w.tails(PeopleTiles.COAT, PeopleTiles.COAT_BACK, 0x47584F, 0x8E6A4A, 0.024F, 0.008F, 1.2F);
		w.sleeves(PeopleTiles.SLEEVE, 0x47584F, 0.02F, 0.98F).cuffs(0x8E6A4A, 0.026F, 0.66F, 0.94F).hands(0xE6E2D6);
		w.collar(PeopleTiles.FELT, 0x47584F, 0.1F, 0.026F);
		w.straps(Folk2Tiles.CHAIN, 0xFFFFFF, 0.036F, false);
		w.belt(0x8E6A4A, 0.034F, true);
		w.head(PeopleTiles.FACE_OLD, 3, 1, 2, 1.15F).hair(Wardrobe.SWEPT);
		// The white cloth at his throat.
		w.t.near().on(Rig.CHEST).tint(0xF2EEE2).cloth(PeopleTiles.LINEN).block(-0.055F, b.torso * 0.82F, b.chestD, 0.055F, b.torso * 1.03F, b.chestD + 0.045F, 0.012F, 0.01F, 0.0F, 0.0F, Tailor.ALL).all();
		return w.done();
	}

	/** The one with the list: thin, bent, four dark eyes that never blink together, a high plum collar over the mouth. */
	private static FigureModel hesk() {
		Build b = new Build().size(1.09F).broad(0.82F);
		b.headH *= 1.2F;
		b.headW *= 0.92F;
		b.stoop = 13.0F;
		b.poke = 0.05F;
		b.life = 0.6F;
		b.tempo = 0.75F;
		b.rest = 2;
		Wardrobe w = new Wardrobe(b).colours(0xA59AB4, 0x4A4258, 0x201820);
		w.earTile = PeopleTiles.SKIN;
		w.shirt(PeopleTiles.TUNIC, PeopleTiles.BACK, 0x4A4452);
		w.legs(PeopleTiles.WRAPS, 0x4A4452, 0.0F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x2A2428, 0.008F, 0.5F);
		w.over(PeopleTiles.ROBE, PeopleTiles.COAT_BACK, 0x6A3E5C, 0.022F, 0.02F);
		w.tails(PeopleTiles.UNIFORM, PeopleTiles.COAT_BACK, 0x6A3E5C, 0xB08A4A, 0.022F, 0.012F, 1.75F);
		w.sleeves(PeopleTiles.SLEEVE, 0x6A3E5C, 0.024F, 0.94F).cuffs(0xB08A4A, 0.03F, 0.82F, 0.9F).hands(0);
		w.belt(0xB08A4A, 0.032F, false).pouches(0x3A2C34, 0.032F, 1 | 16);
		// Rings on long fingers.
		w.bracelets(-1, 0xD8B45A, 1).bracelets(1, 0xD8B45A, 2);
		w.head(PeopleTiles.FACE_SMOOTH, -1, -1, -1, 0.0F).eyesAt(4, 0.46F, 0.5F, 0.27F).eyesAt(4, 0.27F, 0.735F, 0.15F);
		Tailor t = w.t.on(Rig.HEAD).tint(0x8E82A2).tile(PeopleTiles.SKIN);
		// The skull goes back; two folds of skin at its sides.
		t.all().block(-b.headW * 0.8F, b.headH * 0.4F, -b.headD - 0.1F, b.headW * 0.8F, b.headH * 0.98F, -b.headD + 0.01F, 0.03F, 0.03F, 0.02F, 0.03F, Tailor.ALL);

		for (int side = -1; side <= 1; side += 2) {
			t.mid().on(Rig.HEAD).block(side * b.headW - 0.012F, b.headH * -0.06F, -b.headD * 0.8F, side * (b.headW + 0.03F) + 0.004F, b.headH * 0.8F, b.headD * 0.3F, 0.0F, 0.05F, 0.01F, 0.05F, Tailor.ALL);
		}

		// The collar stands up before the mouth, higher behind the head; a coin on a chain.
		t.all().tint(0x5A3450).cloth(PeopleTiles.FELT, 0.4F).on(Rig.CHEST);
		float h = b.torso;
		float x = b.headW + 0.03F;
		float d = b.headD + 0.03F;
		float up = h + b.neck + b.headH * 0.2F;
		float high = h + b.neck + b.headH * 0.44F;
		int c = Rig.CHEST;
		// (Its front is cut in the middle: two lapels.)
		t.quad(c, -x - 0.02F, high, -d - 0.05F, c, -x + 0.01F, h - 0.05F, -d - 0.02F, c, -x + 0.01F, h - 0.05F, d, c, -x - 0.015F, up, d + 0.05F, 1.0F, 0.7F);
		t.quad(c, x + 0.015F, up, d + 0.05F, c, x - 0.01F, h - 0.05F, d, c, x - 0.01F, h - 0.05F, -d - 0.02F, c, x + 0.02F, high, -d - 0.05F, 1.0F, 0.7F);
		t.quad(c, x + 0.02F, high, -d - 0.05F, c, x - 0.01F, h - 0.05F, -d - 0.02F, c, -x + 0.01F, h - 0.05F, -d - 0.02F, c, -x - 0.02F, high, -d - 0.05F, 1.0F, 0.7F);
		t.quad(c, -x - 0.015F, up, d + 0.05F, c, -x + 0.01F, h - 0.05F, d, c, -0.02F, h - 0.06F, d + 0.02F, c, -0.05F, up - 0.03F, d + 0.075F, 1.0F, 0.7F);
		t.quad(c, 0.05F, up - 0.03F, d + 0.075F, c, 0.02F, h - 0.06F, d + 0.02F, c, x - 0.01F, h - 0.05F, d, c, x + 0.015F, up, d + 0.05F, 1.0F, 0.7F);
		t.tint(0x3A2234);
		t.quad(c, -x - 0.015F, up, d + 0.047F, c, -x + 0.013F, h - 0.05F, d, c, -x + 0.013F, h - 0.05F, -d - 0.02F, c, -x - 0.017F, high, -d - 0.047F, 1.0F, 0.6F);
		t.quad(c, x + 0.017F, high, -d - 0.047F, c, x - 0.013F, h - 0.05F, -d - 0.02F, c, x - 0.013F, h - 0.05F, d, c, x + 0.012F, up, d + 0.047F, 1.0F, 0.6F);
		t.quad(c, -x - 0.017F, high, -d - 0.047F, c, -x + 0.013F, h - 0.05F, -d - 0.017F, c, x - 0.013F, h - 0.05F, -d - 0.017F, c, x + 0.017F, high, -d - 0.047F, 1.0F, 0.6F);
		t.quad(c, 0.05F, up - 0.03F, d + 0.072F, c, -0.02F, h - 0.06F, d + 0.017F, c, -x + 0.01F, h - 0.05F, d - 0.003F, c, -x - 0.012F, up, d + 0.047F, 0.8F, 0.6F);
		t.quad(c, x + 0.012F, up, d + 0.047F, c, x - 0.01F, h - 0.05F, d - 0.003F, c, 0.02F, h - 0.06F, d + 0.017F, c, 0.05F, up - 0.03F, d + 0.072F, 0.8F, 0.6F);
		// Its gold hem.
		t.near().tint(0xC79C50).plain();
		t.bar(-x - 0.02F, high, -d - 0.05F, x + 0.02F, high, -d - 0.05F, 0.008F);

		for (int side = -1; side <= 1; side += 2) {
			t.bar(side * (x + 0.02F), high, -d - 0.05F, side * (x + 0.015F), up, d + 0.05F, 0.008F).bar(side * (x + 0.015F), up, d + 0.05F, side * 0.05F, up - 0.03F, d + 0.075F, 0.008F);
			t.bar(side * 0.07F, h * 0.9F, b.chestD + 0.04F, 0.0F, h * 0.66F, b.chestD + 0.045F, 0.006F);
		}

		t.tint(0xE2BC5E).tile(Folk2Tiles.EYE_GLOW).box(-0.036F, h * 0.59F, b.chestD + 0.036F, 0.036F, h * 0.67F, b.chestD + 0.05F);
		t.mid().tint(0xC79C50).plain().on(Rig.HEAD).bar(-b.headW - 0.004F, b.headH * 0.93F, 0.0F, b.headW + 0.004F, b.headH * 0.93F, 0.0F, 0.01F);
		// Folds over the brow.
		t.near().tint(0x8E82A2).tile(PeopleTiles.SKIN);

		for (int i = 0; i < 3; i++) {
			float half = b.headW * (0.72F - i * 0.13F);
			t.block(-half, b.headH * (0.87F + i * 0.045F), b.headD - 0.002F, half, b.headH * (0.895F + i * 0.045F), b.headD + 0.011F, 0.01F, 0.0F, 0.01F, 0.0F, Tailor.ALL);
		}

		t.all().white();
		return w.done();
	}

	/** The oldest one, who tells the stories: tiny, a cloak of a hundred patches, a beard with beads, a great hat. */
	private static FigureModel merrit() {
		Build b = new Build().size(0.88F).broad(0.96F).old(1.25F);
		b.rest = 2;
		b.mood = 0.4F;
		b.life = 1.0F;
		Wardrobe w = new Wardrobe(b).colours(0xC99874, 0xEAE6DC, 0x4E7E8E);
		w.shirt(PeopleTiles.TUNIC, PeopleTiles.BACK, 0x7A6A54);
		w.legs(PeopleTiles.WRAPS, 0x8A7A60, 0.0F, 1.0F).boots(PeopleTiles.BOOT, 0x5A4230, 0.008F, 0.3F);
		w.trunk(PeopleTiles.ROBE, PeopleTiles.BACK, 0x9A6A48, 0.014F, 1.0F, 0.02F).skirt(PeopleTiles.LINEN, 0x9A6A48, 0.016F, 0.72F, 0.05F);
		w.sleeves(PeopleTiles.SLEEVE, 0x9A6A48, 0.026F, 0.95F).hands(0);
		w.belt(0xCDB88A, 0.026F, true).atBelt("flask", -0.12F, 0.03F, false);
		w.cape(Folk2Tiles.PATCHWORK, 0xFFFFFF, 0x7A6A5A, b.shoulderX() + 0.05F, 0.72F).mantle(Folk2Tiles.PATCHWORK, 0xFFFFFF, 0.03F, 0.5F, false);
		w.head(PeopleTiles.FACE_OLD, 1, 2, 3, 1.5F).under().hair(Wardrobe.LONG).beard(Wardrobe.LONG_BEARD).hat(PeopleTiles.FELT, 0x5A6A62, 0xC87838, 0.13F, 0.13F);
		Tailor t = w.t.near().on(Rig.HEAD);

		// Beads in the beard, a gull's feather at the hat.
		for (int i = 0; i < 3; i++) {
			t.tint(i == 1 ? 0x3FA09A : 0xE0A84A).plain().box(-0.075F + i * 0.06F, -b.headH * (0.42F + i % 2 * 0.1F), b.headD + 0.046F, -0.05F + i * 0.06F, -b.headH * (0.36F + i % 2 * 0.1F), b.headD + 0.066F);
		}

		int from = t.quads();
		t.tint(0xF2F0E8).tile(PeopleTiles.HAIR).box(b.headW + 0.01F, b.headH * 0.9F, -0.03F, b.headW + 0.018F, b.headH * 1.5F, 0.03F);
		t.turn(from, 0, -32.0F, b.headW, b.headH * 0.9F, 0.0F).turn(from, 2, -12.0F, b.headW, b.headH * 0.9F, 0.0F).all().white();
		return w.done();
	}

	/** She plays: dark waves with one white lock, a wine-red dress, a teal cloth low on the arms, a shell in the hair. */
	private static FigureModel caro() {
		Build b = new Build().size(0.99F).broad(0.9F);
		b.rest = 4;
		b.swagger = 0.4F;
		b.mood = 0.2F;
		Wardrobe w = new Wardrobe(b).colours(0xB07A54, 0x241C1E, 0x5A7A4A);
		w.trunk(PeopleTiles.DRESS, PeopleTiles.BACK, 0x8C2E3E, 0.004F, 0.9F, -0.02F);
		// Bare shoulders above it.
		w.trunk(PeopleTiles.SKIN, PeopleTiles.SKIN, 0xB07A54, 0.0F, 1.0F, 0.8F);
		w.bareArm(-1, 0.0F).bareArm(1, 0.0F).hands(0);
		w.legs(PeopleTiles.LINEN, 0x3A2226, 0.0F, 1.0F).boots(PeopleTiles.BOOT, 0x3E2A24, 0.008F, 0.6F);
		w.skirt(PeopleTiles.LINEN, 0x8C2E3E, 0.012F, 0.86F, 0.085F);
		w.t.near().tint(0xD8A24A).part(PeopleTiles.TRIM, 0.0F, 0.0F, 1.0F, 0.32F);
		w.belt(0xD8A24A, 0.02F, true);
		// The cloth over both arms, below the shoulders.
		w.mantle(PeopleTiles.TRIM, 0x3E9A96, 0.03F, 0.52F, false);
		w.bracelets(-1, 0xD8D4C8, 4).bracelets(1, 0xD8D4C8, 1);
		w.beads(0xE8E0D0, 0x3E9A96, 5, 0.013F, 0.05F, 0.028F);
		w.head(PeopleTiles.FACE_SOFT, 6, 0, 1, 0.95F).hair(Wardrobe.WAVES).earrings(0xE8E0D0, true);
		Tailor t = w.t.mid().on(Rig.HEAD).tint(0xF0ECE4).tile(PeopleTiles.HAIR_WAVY);
		t.box(-b.headW - 0.024F, b.headH * 0.02F, b.headD * 0.62F, -b.headW + 0.004F, b.headH + 0.02F, b.headD + 0.02F).box(-b.headW * 0.98F, b.headH * 0.8F, b.headD * 0.4F, -b.headW * 0.62F, b.headH + 0.027F, b.headD + 0.024F);
		// The shell.
		t.near().tint(0xF6E6D6).tile(PeopleTiles.HOSE).block(b.headW + 0.012F, b.headH * 0.62F, -0.02F, b.headW + 0.045F, b.headH * 0.86F, 0.085F, 0.0F, 0.045F, 0.0F, 0.01F, Tailor.ALL).all().white();
		return w.done();
	}

	// --- Those of the story ----------------------------------------------------------------------------------------------

	/** The old woman at the light: a great shawl the colour of the sea that was, a grey braid, eyes that were burnt. */
	private static FigureModel wenna() {
		Build b = new Build().size(0.95F).broad(0.94F).old(0.55F);
		b.rest = 2;
		b.life = 0.85F;
		Wardrobe w = new Wardrobe(b).colours(0xDCBCA4, 0xB9B6AE, 0x9AA2A2);
		w.legs(PeopleTiles.LINEN, 0x4A4640, 0.0F, 1.0F).boots(PeopleTiles.BOOT, 0x4A3A2E, 0.01F, 0.5F);
		w.trunk(PeopleTiles.DRESS, PeopleTiles.BACK, 0x857C6E, 0.01F, 1.02F, 0.02F).skirt(PeopleTiles.LINEN, 0x857C6E, 0.014F, 0.88F, 0.07F);
		w.apron(0xBDB094, 0.026F, 0.24F, 1.1F);
		w.sleeves(PeopleTiles.SLEEVE, 0x857C6E, 0.02F, 0.96F).cuffs(0x5E8E86, 0.02F, 0.7F, 1.05F).hands(0);
		w.mantle(Folk2Tiles.CROCHET, 0x5FA398, 0.032F, 0.42F, true);
		w.scarf(PeopleTiles.WOOL, 0x4E8A80, 0.0F, true);
		w.head(Folk2Tiles.FACE_BURN, 5, 3, 3, 1.0F).hair(Wardrobe.BRAID);
		// A key on a ribbon: the lamp's.
		w.bit(Rig.CHEST, 0xC8A050, -0.008F, b.torso * 0.44F, b.chestD + 0.062F, 0.008F, b.torso * 0.6F, b.chestD + 0.072F);
		w.bit(Rig.CHEST, 0xC8A050, -0.026F, b.torso * 0.6F, b.chestD + 0.062F, 0.026F, b.torso * 0.68F, b.chestD + 0.072F);
		w.bit(Rig.CHEST, 0xC8A050, 0.008F, b.torso * 0.45F, b.chestD + 0.062F, 0.03F, b.torso * 0.49F, b.chestD + 0.072F);
		return w.done();
	}

	/** The woman of 22 years ago: a light robe under a brown one, a long brown braid just turning grey, a hilt at the belt. */
	private static FigureModel ilyra() {
		Build b = new Build().size(0.99F).broad(0.94F);
		b.rest = 2;
		b.life = 0.85F;
		b.mood = 0.1F;
		Wardrobe w = new Wardrobe(b).colours(0xE2BCA0, 0x6E5442, 0x6E8A8E);
		w.legs(PeopleTiles.LINEN, 0xC8B896, 0.0F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x5A4030, 0.01F, 0.85F);
		w.trunk(Folk2Tiles.JEDI_FRONT, PeopleTiles.BACK, 0xFFFFFF, 0.006F, 1.0F, 0.0F);
		w.skirt(PeopleTiles.LINEN, 0xD8C8A6, 0.012F, 0.62F, 0.045F);
		w.tabard(PeopleTiles.LINEN, 0xE8DAB8, 0.075F, 0.03F, 0.16F, -0.42F, false);
		w.coat(PeopleTiles.ROBE, PeopleTiles.BACK, 0x7A5E48, 0x5E4838, 0.03F, 0.115F, 1.8F);
		w.sleeves(PeopleTiles.SLEEVE, 0x7A5E48, 0.036F, 0.95F).cuffs(0xD8C8A6, 0.016F, 0.86F, 1.04F).hands(0);
		w.belt(0x5A4030, 0.034F, false).atBelt("hilt", 0.15F, 0.02F, false).pouches(0x7A5A40, 0.034F, 1);
		// The hood lies on her back.
		w.mantle(PeopleTiles.LINEN, 0x7A5E48, 0.034F, 0.8F, false);
		w.t.mid().on(Rig.CHEST).tint(0x6E5442).cloth(PeopleTiles.LINEN).block(-0.17F, b.torso * 0.68F, -b.chestD - 0.12F, 0.17F, b.torso * 1.06F, -b.chestD - 0.03F, 0.03F, 0.0F, 0.06F, 0.03F, Tailor.ALL).all();
		w.head(PeopleTiles.FACE_SOFT, 0, 0, 1, 1.0F).hair(Wardrobe.BRAID);
		// Two grey strands at the temples.
		Tailor t = w.t.near().on(Rig.HEAD).tint(0xBDB4A8).cloth(PeopleTiles.HAIR);

		for (int side = -1; side <= 1; side += 2) {
			t.box(side * (b.headW * 0.84F), b.headH * 0.86F, b.headD + 0.004F, side * (b.headW + 0.015F), b.headH + 0.02F, b.headD + 0.016F)
					.box(side * (b.headW - 0.002F), b.headH * 0.42F, b.headD * 0.35F, side * (b.headW + 0.016F), b.headH + 0.01F, b.headD * 0.6F);
		}

		t.all().white();
		return w.done();
	}

	/** Six, and she counts: fair braids, a grey jacket much too big with tally marks in chalk, red mittens on a string. */
	private static FigureModel elin() {
		Build b = Build.child(1.09F);
		b.life = 0.8F;
		b.tempo = 1.0F;
		b.mood = -0.25F;
		b.rest = 0;
		Wardrobe w = new Wardrobe(b).colours(0xF0CCB6, 0xD9C894, 0x5E7C9A);
		w.legs(PeopleTiles.WOOL, 0x9AA0A2, -0.006F, 1.0F).boots(PeopleTiles.SHOE, 0x4A3A34, 0.004F, 0.2F);
		w.skirt(PeopleTiles.LINEN, 0xC6B48E, 0.006F, 0.5F, 0.03F);
		w.trunk(Folk2Tiles.CHILD_COAT, PeopleTiles.COAT_BACK, 0xFFFFFF, 0.026F, 1.03F, -0.22F);
		// (Its back has no colour of its own.)
		w.t.all().tint(0x868E8C).tile(PeopleTiles.COAT_BACK).tube(Tailor.BACK, Tailor.ring(Rig.CHEST, b.torso * 1.03F, b.chestW + 0.02F, -b.chestD - 0.029F, 0.0F),
				Tailor.ring(Rig.BELLY, b.torso * 0.45F, b.waistW + 0.03F, -b.bellyD - 0.029F, 0.0F), Tailor.ring(Rig.PELVIS, b.torso * -0.22F, b.hipW + 0.03F, -b.hipD - 0.034F, 0.0F));
		w.sleeves(PeopleTiles.SLEEVE, 0x868E8C, 0.028F, 0.88F).cuffs(0xC9C2AE, 0.04F, 0.56F, 0.8F).bareArm(-1, 0.6F).bareArm(1, 0.6F).hands(0);
		w.collar(PeopleTiles.FELT, 0x767E7C, 0.05F, 0.02F);
		w.head(PeopleTiles.FACE_SOFT, 2, 3, 0, 0.45F).hair(Wardrobe.TWO_BRAIDS);
		w.t.near().tint(0xD9C894).tile(PeopleTiles.HAIR_FRINGE).sheet(-b.headW * 1.02F, b.headH * 0.6F, b.headW * 1.02F, b.headH * 0.92F, b.headD + 0.017F, true, false);

		// The mittens hang from the sleeves.
		for (int side = -1; side <= 1; side += 2) {
			w.t.tint(0xC04A3A).cloth(PeopleTiles.WOOL).on(side < 0 ? Rig.FORE_R : Rig.FORE_L).block(side * (b.foreW + 0.042F) - 0.016F, -b.fore - 0.01F, -0.032F, side * (b.foreW + 0.042F) + 0.016F, -b.fore + 0.085F,
					0.032F, 0.0F, 0.0F, 0.0F, 0.008F, Tailor.ALL);
		}

		w.t.all().white();
		return w.done();
	}

	/** The director: a white coat without a crease, silver hair, thin glasses, one black glove, a child's yellow ribbon. */
	private static FigureModel thorne() {
		Build b = new Build().size(1.01F).broad(0.88F);
		b.rest = 2;
		b.life = 0.6F;
		b.tempo = 0.85F;
		b.mood = 0.25F;
		Wardrobe w = new Wardrobe(b).colours(0xE8C6B0, 0xC9C8C8, 0x5C7A8E);
		w.legs(PeopleTiles.TROUSERS, 0x3A3E46, 0.0F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x25262A, 0.006F, 0.7F);
		w.trunk(PeopleTiles.UNIFORM, PeopleTiles.BACK, 0xF6F3EA, 0.014F, 1.02F, 0.02F);
		w.tails(PeopleTiles.UNIFORM, PeopleTiles.COAT_BACK, 0xF6F3EA, 0xA8B4BC, 0.016F, 0.006F, 1.85F);
		w.sleeves(PeopleTiles.SLEEVE, 0xF6F3EA, 0.012F, 1.0F).hand(-1, 0).hand(1, 0x2A2A30);
		w.collar(PeopleTiles.LINEN, 0xF6F3EA, 0.095F, 0.012F).belt(0x8E98A0, 0.024F, false);
		// A dark seam from the collar over the chest to the hem.
		w.t.near().tint(0x7E8A94).plain().on(Rig.CHEST).box(0.078F, b.torso * 0.44F, b.chestD + 0.013F, 0.088F, b.torso * 1.0F, b.chestD + 0.019F).all();
		w.head(PeopleTiles.FACE_GAUNT, 0, 3, 2, 1.0F).hair(Wardrobe.BUN).glasses(0xB8BCC4);
		w.t.near().tint(0xF0C84A).plain().on(Rig.CHEST);
		float x = -0.115F;
		float y = b.torso * 0.76F;
		float z = b.chestD + 0.016F;
		w.t.block(x - 0.034F, y - 0.016F, z, x - 0.004F, y + 0.022F, z + 0.012F, 0.0F, 0.0F, 0.0F, 0.0F, Tailor.ALL).block(x + 0.004F, y - 0.016F, z, x + 0.034F, y + 0.022F, z + 0.012F, 0.0F, 0.0F, 0.0F, 0.0F, Tailor.ALL)
				.box(x - 0.007F, y - 0.01F, z, x + 0.007F, y + 0.014F, z + 0.017F).box(x - 0.018F, y - 0.075F, z, x - 0.004F, y - 0.012F, z + 0.006F).box(x + 0.004F, y - 0.06F, z, x + 0.018F, y - 0.012F, z + 0.006F);
		w.t.all().white();
		return w.done();
	}

	/** A commander of the fleet: slate blue and cream, short grey hair, a black band on the arm that has been there for years. */
	private static FigureModel vane() {
		Build b = new Build().size(1.03F).broad(1.06F);
		b.rest = 1;
		b.life = 0.7F;
		b.tempo = 0.9F;
		b.mood = -0.15F;
		Wardrobe w = new Wardrobe(b).colours(0x8E6044, 0xA6A29C, 0x4A3A2C);
		w.legs(PeopleTiles.TROUSERS, 0xC9C0A8, 0.0F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x4A3626, 0.012F, 0.95F);
		w.trunk(Folk2Tiles.FLEET_FRONT, PeopleTiles.BACK, 0xFFFFFF, 0.01F, 1.0F, -0.07F);
		w.behind(PeopleTiles.COAT_BACK, 0x55697F, 0.014F);
		w.sleeves(PeopleTiles.SLEEVE, 0x55697F, 0.014F, 1.0F).cuffs(0xDCD2B6, 0.02F, 0.8F, 1.0F).hands(0x3E3630);
		w.armband(1, PeopleTiles.LINEN, 0x1A1A1E, 0.02F, 0.42F, 0.66F);
		w.collar(PeopleTiles.FELT, 0x55697F, 0.06F, 0.014F);

		// Epaulettes with their fringe.
		for (int side = -1; side <= 1; side += 2) {
			w.pad(side, PeopleTiles.WOOL, 0xD8B25A, 0.012F, -0.03F);
		}

		w.head(PeopleTiles.FACE_OLD, 3, 1, 0, 1.25F).hair(Wardrobe.CROP).beard(Wardrobe.SHORT);
		return w.done();
	}

	/** His helmet on his head; {@code slit}: how red it still glows. */
	private static void helmet(Tailor t, Build b, int slit) {
		t.on(Rig.HEAD);
		mask(t, b, slit);
	}

	/** Where his left half of it will come off: a split from the brow down past the eye to the jaw, and two that run out from it. */
	private static void cracks(Tailor t, Build b) {
		float h = b.headH + 0.014F;
		float d = b.headD + 0.014F;
		float[][] steps = {{0.03F, 0.98F, 0.045F, 0.86F}, {0.015F, 0.87F, 0.045F, 0.85F}, {0.015F, 0.86F, 0.03F, 0.74F}, {0.03F, 0.745F, 0.075F, 0.725F}, {0.062F, 0.73F, 0.077F, 0.6F}, {0.03F, 0.6F, 0.077F, 0.58F},
				{0.03F, 0.59F, 0.045F, 0.42F}, {0.045F, 0.43F, 0.09F, 0.41F}, {0.077F, 0.42F, 0.092F, 0.26F}, {0.05F, 0.27F, 0.092F, 0.25F}, {0.05F, 0.26F, 0.065F, 0.0F},
				{0.077F, 0.66F, 0.13F, 0.64F}, {0.118F, 0.65F, 0.133F, 0.54F}, {0.09F, 0.34F, 0.14F, 0.32F}};
		t.near().on(Rig.HEAD).tint(0x08070A).plain();

		for (float[] s : steps) {
			// (Over the brow and the jaw too, which stand out a little.)
			t.box(s[0], s[3] * h, d - 0.002F, s[2], s[1] * h, d + 0.0245F, Tailor.FRONT);
		}

		t.tint(0xC8BFC8);

		for (float[] s : steps) {
			if (s[1] - s[3] > 0.05F) {
				t.box(s[0] - 0.006F, s[3] * h, d - 0.002F, s[0], s[1] * h, d + 0.024F, Tailor.FRONT);
			}
		}

		t.solid();
	}

	/** The body the one in black has: his helmet is made to its measure, wherever it is. */
	static Build shadow() {
		return new Build().size(1.05F).broad(1.05F);
	}

	/**
	 * The helmet itself, on the bone the tailor is at, its lower rim at 0: the very same on his head, in his hands ({@code helm} in {@link Things})
	 * and where he has left it.
	 */
	static void mask(Tailor t, Build b, int slit) {
		float g = 0.014F;
		float hw = b.headW + g;
		float d = b.headD + g;
		float h = b.headH + g;
		t.all().white().tile(Folk2Tiles.SHADOW_MASK).box(-hw, -0.014F, -d, hw, h, d, Tailor.FRONT);
		t.tile(Folk2Tiles.SHADOW_PLATE).box(-hw, -0.014F, -d, hw, h, d, Tailor.ALL & ~Tailor.FRONT);
		// The jaw comes forward; the brow lies over the slit.
		t.near().part(Folk2Tiles.SHADOW_MASK, 0.4F, 0.56F, 0.6F, 0.95F).block(-0.05F, -0.03F, d - 0.004F, 0.05F, h * 0.4F, d + 0.035F, 0.012F, 0.016F, 0.0F, 0.006F, Tailor.ALL & ~Tailor.BACK);
		t.part(Folk2Tiles.SHADOW_MASK, 0.1F, 0.12F, 0.9F, 0.32F).block(-hw * 0.88F, h * 0.655F, d - 0.004F, hw * 0.88F, h * 0.86F, d + 0.022F, 0.02F, 0.014F, 0.02F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		t.glow(1).tint(slit).plain().sheet(-hw * 0.6F, h * 0.545F, hw * 0.6F, h * 0.6F, d + 0.003F, true, false).solid();
	}

	/**
	 * The one in black, as before and more so: crossed layers, plates on one shoulder, a torn cape, the
	 * mask with its red slit. {@code bare}: without mask and hood. {@code cracked}: the mask split by blows
	 * from the left eye down; {@code broken}: that half of it gone.
	 * {@code helmet}: nothing but the mask, for where he has left it.
	 */
	private static FigureModel jorin(String v) {
		boolean bare = v.equals("bare");
		boolean broken = v.equals("broken");
		Build b = shadow();

		if (v.equals("helmet")) {
			b.life = 0.0F;
			Wardrobe alone = new Wardrobe(b);
			helmet(alone.t, b, 0x2A1414);
			alone.t.all().white();
			return alone.done();
		}

		b.rest = 0;
		b.life = 0.55F;
		b.tempo = 0.85F;
		b.stride = 1.05F;
		b.mood = bare ? -0.3F : -0.1F;
		int black = 0x4A4550;
		int dark = 0x3A3640;
		Wardrobe w = new Wardrobe(b).colours(0xDDBFA8, 0x2A2324, 0x8E7440);
		w.legs(InteriorAtlas.STORY_SHADOW_LIMB, 0xFFFFFF, 0.0F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x35323A, 0.014F, 0.9F);
		w.trunk(Folk2Tiles.SHADOW_FRONT, Folk2Tiles.SHADOW_CLOTH, 0xFFFFFF, 0.01F, 1.0F, 0.0F);
		w.t.all().tint(dark).tile(Folk2Tiles.SHADOW_CLOTH).tube(Tailor.BACK, Tailor.ring(Rig.CHEST, b.torso, b.chestW + 0.011F, -b.chestD - 0.014F, 0.0F),
				Tailor.ring(Rig.BELLY, b.torso * 0.45F, b.waistW + 0.012F, -b.bellyD - 0.014F, 0.0F), Tailor.ring(Rig.PELVIS, b.torso * -0.02F, b.hipW + 0.012F, -b.hipD - 0.014F, 0.0F));
		w.skirt(Folk2Tiles.SHADOW_TORN, black, 0.018F, 0.86F, 0.07F);
		w.tabard(Folk2Tiles.SHADOW_TORN, 0x5A5462, 0.085F, 0.034F, 0.12F, -0.56F, true);
		w.sleeves(PeopleTiles.WRAPS, 0x3E3A44, 0.01F, 1.0F).hands(0x3A363E);
		Tailor t = w.t;

		// Gauntlets and greaves of black plate.
		for (int k = 0; k < 2; k++) {
			float f = b.foreW + 0.02F;
			t.mid().white().tile(Folk2Tiles.SHADOW_PLATE).on(k == 0 ? Rig.FORE_R : Rig.FORE_L).block(-f, -b.fore + 0.06F, -f, f, -0.1F, f, 0.006F, 0.006F, 0.012F, 0.012F, Tailor.ALL);
			float s = b.shinW + 0.024F;
			t.near().on(k == 0 ? Rig.SHIN_R : Rig.SHIN_L).block(-s, -b.leg * 0.4F, b.shinW * 0.2F, s, -0.06F, s, 0.012F, 0.0F, 0.006F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		}

		// The right shoulder in three plates, the left in one; a collar of plate.
		w.pauldron(-1, Folk2Tiles.SHADOW_PLATE, 0xFFFFFF, 3, 1.24F).pauldron(1, Folk2Tiles.SHADOW_PLATE, 0xE0E0E0, 1, 1.12F);
		w.cape(Folk2Tiles.SHADOW_TORN, 0x443F4A, 0x5A2A2C, b.shoulderX() + 0.02F, 0.93F);
		w.lamp(Rig.PELVIS, 0.0F, b.torso * 0.13F, b.hipD + 0.038F, 0.016F, 0xE83A30, 2);
		// Something small and golden at the belt that is not part of any armour: a lamp's glass.
		w.bit(Rig.DANGLE, 0xB08A4A, b.hipW * 0.62F, -0.1F, b.hipD + 0.05F, b.hipW * 0.62F + 0.04F, -0.03F, b.hipD + 0.085F);
		w.lamp(Rig.DANGLE, b.hipW * 0.62F + 0.02F, -0.065F, b.hipD + 0.07F, 0.0185F, 0x6A4A20, 1);

		if (bare || broken) {
			w.head(PeopleTiles.FACE_SCAR, 3, 1, 2, 1.1F).hair(broken ? Wardrobe.CROP : Wardrobe.MESSY);
			// The hood lies on his shoulders.
			w.mantle(Folk2Tiles.SHADOW_CLOTH, black, 0.03F, 0.74F, false);
			t.mid().on(Rig.CHEST).tint(dark).cloth(Folk2Tiles.SHADOW_CLOTH).block(-0.2F, b.torso * 0.7F, -b.chestD - 0.15F, 0.2F, b.torso * 1.1F, -b.chestD - 0.03F, 0.04F, 0.0F, 0.07F, 0.04F, Tailor.ALL);
			t.block(-0.19F, b.torso * 0.96F, -b.chestD - 0.05F, 0.19F, b.torso * 1.09F, b.chestD + 0.03F, 0.02F, 0.03F, 0.0F, 0.0F, Tailor.LEFT | Tailor.RIGHT | Tailor.BACK);
		}

		if (broken) {
			float g = 0.016F;
			float hw = b.headW + g;
			float d = b.headD + g;
			float h = b.headH + g;
			t.all().on(Rig.HEAD).white().tile(Folk2Tiles.MASK_BROKEN).sheet(-hw, -0.012F, hw, h, d, true, false);
			t.near().tint(0x504850).sheet(-hw, -0.012F, hw, h, d - 0.006F, false, false);
			t.all().white().tile(Folk2Tiles.SHADOW_PLATE).box(-hw, -0.012F, -d, -hw + 0.012F, h, d, Tailor.RIGHT);
			t.box(-hw, h - 0.01F, -d, -hw * 0.1F, h + 0.012F, d, Tailor.TOP | Tailor.FRONT | Tailor.BACK);
			t.box(-hw, -0.012F, -d, hw * 0.3F, h, -d + 0.01F, Tailor.BACK);
			// What is left of the slit flickers.
			t.near().glow(3).tint(0xC03028).plain().sheet(-hw * 0.6F, h * 0.545F, -hw * 0.05F, h * 0.6F, d + 0.003F, true, false).solid();
		} else if (!bare) {
			w.head(PeopleTiles.FACE_SCAR, -1, -1, -1, 0.0F);
			helmet(t, b, 0xB02820);

			if (v.equals("cracked")) {
				cracks(t, b);
			}

			w.hood(Folk2Tiles.SHADOW_CLOTH, black, 0x16141A, 0.045F);
		}

		t.all().white();
		return w.done();
	}

	/** One who was cured: a thin gown, a shorn head, two contacts at the temples, eyes that see nothing here. */
	private static FigureModel corin() {
		Build b = new Build().size(1.0F).broad(0.84F);
		b.life = 0.3F;
		b.tempo = 0.7F;
		b.stride = 0.7F;
		b.rest = 0;
		b.stoop = 5.0F;
		b.mood = -0.2F;
		Wardrobe w = new Wardrobe(b).colours(0xDCC0AC, 0x9A8674, 0x9AB0B8);
		w.legs(PeopleTiles.LINEN, 0xD6DCD8, 0.0F, 0.86F).bareLegs(0.6F, true);
		w.trunk(PeopleTiles.GOWN, PeopleTiles.BACK, 0xE6F0EC, 0.016F, 1.02F, 0.02F).skirt(PeopleTiles.LINEN, 0xE6F0EC, 0.02F, 0.5F, 0.04F);
		w.sleeves(PeopleTiles.SLEEVE, 0xE6F0EC, 0.022F, 0.4F).bareArm(-1, 0.2F).bareArm(1, 0.2F).hands(0);
		w.t.near().on(Rig.FORE_L).white().tile(Folk2Tiles.NUMBERS).box(-b.foreW * 0.96F, -b.fore + 0.07F, -b.foreW * 0.96F, b.foreW * 0.96F, -b.fore + 0.12F, b.foreW * 0.96F).all();
		w.head(PeopleTiles.FACE_GAUNT, 3, 3, 2, 1.0F).hair(Wardrobe.CROP);

		for (int side = -1; side <= 1; side += 2) {
			float x = side * (b.headW + 0.014F);
			w.bit(Rig.HEAD, 0xA8ACB0, x - 0.012F, b.headH * 0.58F, b.headD * 0.3F, x + 0.012F, b.headH * 0.72F, b.headD * 0.72F);
			w.lamp(Rig.HEAD, x + side * 0.01F, b.headH * 0.65F, b.headD * 0.5F, 0.012F, 0x6AB4E8, 2);
		}

		return w.done();
	}

	/** A diver of the deep places: canvas and brass, lead on the boots, a red moustache. {@code helmet}: with it on. */
	private static FigureModel rusk(String v) {
		boolean on = v.equals("helmet");
		Build b = new Build().size(1.05F).broad(1.24F);
		b.swagger = 0.9F;
		b.tempo = 0.85F;
		b.rest = 0;
		Wardrobe w = new Wardrobe(b).colours(0xDDA484, 0xA0502C, 0x4E6E7E);
		w.legs(Folk2Tiles.DIVER_LIMB, 0xFFFFFF, 0.01F, 1.0F).boots(PeopleTiles.BOOT, 0x5C5A58, 0.03F, 0.34F);
		w.trunk(Folk2Tiles.DIVER_FRONT, Folk2Tiles.DIVER_LIMB, 0xFFFFFF, 0.02F, 1.02F, -0.08F);
		w.sleeves(Folk2Tiles.DIVER_LIMB, 0xFFFFFF, 0.022F, 1.0F).hands(0x4A4038);
		w.belt(0x3E3028, 0.036F, false).atBelt("rope", 0.15F, 0.04F, false).atBelt("hook", -0.15F, 0.04F, false).atBelt("flask", 0.13F, 0.05F, true);
		Tailor t = w.t.mid().on(Rig.CHEST).white().tile(Folk2Tiles.BRASS);
		float h = b.torso;
		// The ring the helmet is screwed to.
		t.round(0.0F, h - 0.005F, 0.0F, 0.25F, h + 0.05F, 0.23F, 10, true, false);
		w.head(PeopleTiles.FACE_ROUGH, 0, 1, 0, 1.3F).hair(Wardrobe.TOPKNOT).beard(Wardrobe.MOUSTACHE);

		for (int side = -1; side <= 1; side += 2) {
			// (The moustache hangs down at both sides.)
			t.near().on(Rig.HEAD).tint(0xA0502C).cloth(PeopleTiles.HAIR).block(side * 0.085F - 0.02F, b.headH * 0.06F, b.headD - 0.002F, side * 0.085F + 0.02F, b.headH * 0.32F, b.headD + 0.024F, 0.0F, 0.0F, 0.006F, 0.0F,
					Tailor.ALL);
		}

		if (on) {
			float g = 0.07F;
			float hw = b.headW + g;
			float d = b.headD + g;
			t.all().on(Rig.HEAD).white().tile(Folk2Tiles.DIVER_HELMET).block(-hw, -0.02F, -d, hw, b.headH + 0.09F, d, 0.03F, 0.03F, 0.012F, 0.012F, Tailor.FRONT);
			t.tile(Folk2Tiles.BRASS).block(-hw, -0.02F, -d, hw, b.headH + 0.09F, d, 0.03F, 0.03F, 0.012F, 0.012F, Tailor.ALL & ~Tailor.FRONT);
			t.mid().tile(Folk2Tiles.BRASS).round(0.0F, b.headH + 0.085F, 0.0F, 0.06F, b.headH + 0.12F, 0.045F, 8, true, false);

			for (int side = -1; side <= 1; side += 2) {
				t.white().tile(PeopleTiles.LENS).box(side * hw, b.headH * 0.35F, -0.075F, side * (hw + 0.02F), b.headH * 0.72F, 0.075F);
			}
		} else {
			// Its helmet on the back.
			t.mid().on(Rig.CHEST).white().tile(Folk2Tiles.DIVER_HELMET).block(-0.17F, h * 0.26F, -b.chestD - 0.36F, 0.17F, h * 0.86F, -b.chestD - 0.05F, 0.03F, 0.03F, 0.02F, 0.02F, Tailor.BACK);
			t.tile(Folk2Tiles.BRASS).block(-0.17F, h * 0.26F, -b.chestD - 0.36F, 0.17F, h * 0.86F, -b.chestD - 0.05F, 0.03F, 0.03F, 0.02F, 0.02F, Tailor.ALL & ~Tailor.BACK);
			t.near().tint(0x3E3028).cloth(PeopleTiles.LEATHER).box(-0.11F, h * 0.2F, -b.chestD - 0.37F, -0.08F, h * 0.95F, -b.chestD - 0.04F).box(0.08F, h * 0.2F, -b.chestD - 0.37F, 0.11F, h * 0.95F,
					-b.chestD - 0.04F);
		}

		// The air hose from the collar round to the belt.
		t.near().tint(0x5A6A66).tile(PeopleTiles.HOSE).on(Rig.CHEST).bar(-0.16F, h * 0.98F, b.chestD + 0.02F, -0.22F, h * 0.6F, b.chestD + 0.07F, 0.018F);
		t.on(Rig.BELLY).bar(-0.22F, h * 0.61F, b.chestD + 0.07F, -b.hipW - 0.05F, h * 0.2F, 0.03F, 0.018F);
		t.all().white();
		return w.done();
	}

	/** The fastest on the flats: one of the tide folk in red, a high blue fin, a white scarf that never hangs still. */
	/** {@code sling}: his scarf round the arm that was hit. */
	private static FigureModel kesh(String v) {
		Build b = Kin.body(new Build().size(1.0F).broad(0.9F), Kin.TIDE);
		b.life = 1.2F;
		b.tempo = 1.1F;
		b.swagger = 0.9F;
		b.rest = 5;
		b.mood = 0.3F;
		Wardrobe w = Kin.skin(new Wardrobe(b).colours(0x7FB8B4, 0x2A5A8A, 0x101820), Kin.TIDE);
		w.trunk(Folk2Tiles.RACER_FRONT, Folk2Tiles.RACER_BACK, 0xD04A32, 0.008F, 1.0F, -0.07F);
		w.sleeves(Folk2Tiles.RACER_LIMB, 0xD04A32, 0.008F, 1.0F).hands(0x2E2A2C);
		w.legs(Folk2Tiles.RACER_LIMB, 0xD04A32, 0.004F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x2E2A2C, 0.016F, 0.7F).kneePads(PeopleTiles.PLATE, 0xE8E2D4);
		w.pad(-1, PeopleTiles.PLATE, 0xE8E2D4, 0.016F, 0.06F).pad(1, PeopleTiles.PLATE, 0xE8E2D4, 0.016F, 0.06F);

		if (v.equals("sling")) {
			w.armband(1, PeopleTiles.LINEN, 0xF0EADC, 0.03F, 0.35F, 0.95F);
			w.t.solid().mid().tint(0xF0EADC).cloth(PeopleTiles.LINEN).on(Rig.UPPER_L).block(b.armW + 0.02F, -b.upper * 1.45F, -0.05F, b.armW + 0.045F, -b.upper * 0.6F, 0.05F, 0.0F, 0.0F, 0.02F, 0.0F, Tailor.ALL).all().white();
		} else {
			w.scarf(PeopleTiles.LINEN, 0xF0EADC, 0.75F, false);
		}

		Kin.head(w, Kin.TIDE, 0x3A78C0, 0);

		// (off: they are in his hands.)
		if (!v.equals("off")) {
			w.goggles(0x2A2422, true);
		}

		return w.done();
	}

	/** Two of a kind, one yellow, one violet ({@code 2}), everything about them mirrored. */
	private static FigureModel twin(String v) {
		boolean second = v.equals("2") || v.equals("b");
		int suit = second ? 0x7A5AA8 : 0xE0B03A;
		int other = second ? 0xE0B03A : 0x7A5AA8;
		int side = second ? 1 : -1;
		Build b = new Build().size(0.97F).broad(0.94F);
		b.life = 1.2F;
		b.rest = second ? 4 : 5;
		b.mood = 0.35F;
		b.swagger = 0.6F;
		Wardrobe w = new Wardrobe(b).colours(0x8A5A40, 0xE8DCC4, 0x4AA08A);
		w.trunk(Folk2Tiles.RACER_FRONT, PeopleTiles.BACK, suit, 0.006F, 1.0F, -0.07F);
		w.sleeve(-1, Folk2Tiles.RACER_LIMB, side < 0 ? other : suit, 0.006F, 1.0F).sleeve(1, Folk2Tiles.RACER_LIMB, side > 0 ? other : suit, 0.006F, 1.0F).hands(0x38322E);
		w.leg(-1, Folk2Tiles.RACER_LIMB, side > 0 ? other : suit, 0.004F, 1.0F).leg(1, Folk2Tiles.RACER_LIMB, side < 0 ? other : suit, 0.004F, 1.0F);
		w.boots(PeopleTiles.BOOT, 0x3E3630, 0.014F, 0.6F).kneePads(PeopleTiles.PLATE, 0xD8D2C4);
		w.pad(side, PeopleTiles.PLATE, 0xD8D2C4, 0.02F, 0.1F);
		w.scarf(PeopleTiles.STRIPES, other, 0.36F, false);
		w.head(PeopleTiles.FACE_PLAIN, 6, 1, 1, 1.0F).hair(Wardrobe.CREST);
		// A stripe of paint under one eye.
		w.t.near().on(Rig.HEAD).tint(other).plain().sheet(side * b.headW * 0.42F - 0.045F, b.headH * 0.32F, side * b.headW * 0.42F + 0.045F, b.headH * 0.36F, b.headD + 0.003F, true, false).all().white();
		w.earrings(0xD8D2C4, side > 0);
		return w.done();
	}
}
