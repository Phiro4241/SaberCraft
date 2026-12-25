package com.phiro.sabercraft.client.voyage.figure;

import java.util.Map;

import com.phiro.sabercraft.client.interior.tiles.Folk2Tiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;

/**
 * Phase 34: the many without a name: {@code docker:3}, {@code woman:12}. The number decides everything:
 * body, skin, face, hair, clothes, what hangs at the belt. Neighbours in number never look alike
 * (see {@link #pick}); about every fifth in the harbour is not human (see {@link Kin}).
 */
final class Crowds {
	private static final int[] SKINS = {0xF0CCB0, 0xE4B48E, 0xD8A27A, 0xC98E66, 0xB57A54, 0x9C6646, 0x7E5038, 0x64402E, 0xE8C0A2, 0xCF9A74};
	private static final int[] HAIRS = {0x2A2220, 0x4A3324, 0x6E4A2E, 0x94603A, 0xB88A52, 0xD8C08C, 0x8A3E24, 0x3A3436, 0xA0522C, 0x5A4636};
	private static final int[] GREYS = {0xBDB9B0, 0xE2DED4, 0x8E8A84, 0xD2CCBE};
	private static final int[] EYES = {0x5A4630, 0x4E7A8A, 0x5E7A4E, 0x3A281C, 0x6A7A86, 0x7A5A34};
	private static final int[] PLAIN = {0xD8CDB4, 0xB8AC92, 0x9A8E76, 0xC9BFA8, 0xE4DCC8, 0xA7A596};
	private static final int[] STRONG = {0x3E7A78, 0xB4573A, 0x46627A, 0xC08A3C, 0x5E7450, 0x7C3C4C, 0x5A8E88, 0x9A4A30, 0x6A6E8A, 0xC8783A};
	private static final int[] DULL = {0x5A5248, 0x4A4A4E, 0x6A5C48, 0x4E5A58, 0x5E4A3C, 0x3E4A56, 0x706A56};
	private static final int[] LEATHERS = {0x5A3A26, 0x3E3028, 0x7A5638, 0x4A4038, 0x8A6242};
	private static final int[] PRIMES = {1, 7, 11, 13, 17, 19, 23, 29};

	private final int n;
	private Build b;
	private Wardrobe w;
	private boolean woman;
	private boolean old;
	private int kin;
	private int skin;
	private int hair;
	/** A strong colour, a second one, a pale one, a dull one, a leather. */
	private int main;
	private int second;
	private int pale;
	private int dull;
	private int leather;

	private Crowds(int n) {
		this.n = n;
		this.main = STRONG[this.pick(1, STRONG.length)];
		this.second = STRONG[(this.pick(1, STRONG.length) + 3 + this.pick(2, 4)) % STRONG.length];
		this.pale = PLAIN[this.pick(3, PLAIN.length)];
		this.dull = DULL[this.pick(4, DULL.length)];
		this.leather = LEATHERS[this.pick(5, LEATHERS.length)];
		this.skin = SKINS[this.pick(6, SKINS.length)];
		this.hair = HAIRS[this.pick(7, HAIRS.length)];
	}

	static void all(Map<String, Figures.Maker> to) {
		to.put("docker", v -> new Crowds(Troops.number(v)).docker());
		to.put("fisher", v -> new Crowds(Troops.number(v)).fisher());
		to.put("farmer", v -> new Crowds(Troops.number(v)).farmer());
		to.put("woman", v -> new Crowds(Troops.number(v)).townswoman());
		to.put("man", v -> new Crowds(Troops.number(v)).townsman());
		to.put("child", v -> new Crowds(Troops.number(v)).child());
		to.put("old", v -> new Crowds(Troops.number(v)).elder());
		to.put("rebel", v -> new Crowds(Troops.number(v)).rebel());
		to.put("scientist", v -> new Crowds(Troops.number(v)).scientist());
		to.put("patient", v -> new Crowds(Troops.number(v)).patient());
		to.put("prisoner", v -> new Crowds(Troops.number(v)).prisoner());
	}

	/** One of {@code of}: those next to each other in number get different ones, each round in another order. */
	private int pick(int k, int of) {
		return Math.floorMod(this.n * PRIMES[k % PRIMES.length] + (int) (Motion.hash(this.n / of + k * 517, k + 9) * of), of);
	}

	private float part(int k) {
		return Motion.hash(this.n * 31 + 5, k);
	}

	private int one(int k, int... of) {
		return of[this.pick(k, of.length)];
	}

	// --- Bodies and heads ----------------------------------------------------------------------------------------------

	/** A body: {@code strong}: broader than others. {@code strange}: every so many-th is not human (0: none). */
	private void body(boolean woman, float strong, int strange) {
		this.woman = woman;
		this.kin = strange > 0 && Math.floorMod(this.n + this.n / strange, strange) == strange - 2 ? 1 + this.pick(8, 4) : Kin.HUMAN;
		this.b = new Build().size((woman ? 0.95F : 1.01F) + (this.part(11) - 0.5F) * 0.11F).broad((woman ? 0.93F : 1.02F) * (strong + (this.part(12) - 0.4F) * 0.24F));

		// Some have a belly.
		if (this.part(13) < 0.28F) {
			this.b.bellyD *= 1.28F;
			this.b.waistW *= 1.08F;
		}

		if (woman) {
			this.b.waistW *= 0.93F;
		}

		Kin.body(this.b, this.kin);
		this.b.life = 0.85F + this.part(14) * 0.4F;
		this.b.tempo *= 0.92F + this.part(15) * 0.16F;
		this.b.swagger = this.part(16) * (woman ? 0.5F : 0.9F);
		this.b.mood = -0.15F + this.part(17) * 0.5F;

		if (this.old) {
			this.b.old(0.5F + this.part(18) * 0.6F);
			this.hair = GREYS[this.pick(7, GREYS.length)];
		}

		if (this.kin != Kin.HUMAN) {
			this.skin = switch (this.kin) {
				case Kin.TIDE -> this.one(19, 0x86B8AE, 0x9AB0C4, 0xA8BE90, 0xC0A8B4);
				case Kin.RIDGE -> this.one(19, 0xB08A5E, 0x9A6A54, 0x8A8A78, 0xC09A6A);
				case Kin.TALL -> this.one(19, 0xB4A8C0, 0xA8B8B8, 0xD0B8A8);
				default -> this.one(19, 0xA88A68, 0x8A8078, 0x6E5844, 0xC0B098);
			};
		}

		this.w = Kin.skin(new Wardrobe(this.b).colours(this.skin, this.hair, EYES[this.pick(9, EYES.length)]), this.kin);
	}

	private static final int[] HERS = {Wardrobe.BOB, Wardrobe.BRAID, Wardrobe.CURLS, Wardrobe.LONG, Wardrobe.BUN, Wardrobe.TAIL, Wardrobe.LOCKS, Wardrobe.WAVES, Wardrobe.TWO_BRAIDS, Wardrobe.CROP};
	private static final int[] HIS = {Wardrobe.MESSY, Wardrobe.CROP, Wardrobe.PART, Wardrobe.BALD, Wardrobe.SWEPT, Wardrobe.LOCKS, Wardrobe.TOPKNOT, Wardrobe.CURLS, Wardrobe.TAIL, Wardrobe.CREST, Wardrobe.CROWN};
	/** Cuts that fit under a hat. */
	private static final int[] FLAT = {Wardrobe.CROP, Wardrobe.PART, Wardrobe.TAIL, Wardrobe.BRAID, Wardrobe.BOB};
	private static final int[] BEARDS = {0, Wardrobe.SHORT, 0, Wardrobe.MOUSTACHE, Wardrobe.FULL, 0, Wardrobe.GOATEE, Wardrobe.CHINSTRAP};

	/** A head; {@code hat}: something will be worn over the hair. */
	private void head(boolean hat) {
		if (this.kin != Kin.HUMAN) {
			int mark = switch (this.kin) {
				case Kin.TIDE -> this.one(20, 0x4E8AA8, 0xC8764A, 0x5A6A9A, 0xB0A040);
				case Kin.RIDGE -> Tailor.shade(0xFF000000 | this.skin, 0.8F) & 0xFFFFFF;
				case Kin.TALL -> this.one(20, 0x7A6A9A, 0x4E8A8A, 0xA86A5A);
				default -> 0xD8CCB4;
			};
			Kin.head(this.w, this.kin, mark, hat ? 2 : this.pick(21, 6));
			return;
		}

		int face = this.old ? PeopleTiles.FACE_OLD : this.woman ? this.one(22, PeopleTiles.FACE_SOFT, PeopleTiles.FACE_PLAIN, PeopleTiles.FACE_SOFT, PeopleTiles.FACE_CHILD, PeopleTiles.FACE_GAUNT)
				: this.one(22, PeopleTiles.FACE_PLAIN, PeopleTiles.FACE_ROUGH, PeopleTiles.FACE_GAUNT, PeopleTiles.FACE_SCAR, PeopleTiles.FACE_PLAIN, PeopleTiles.FACE_ROUGH);
		int eye = this.old ? this.one(23, 3, 1, 0) : this.woman ? this.one(23, 6, 0, 6, 1) : this.one(23, 0, 1, 0, 3, 0);
		int brow = this.old ? this.one(24, 2, 1, 0) : this.woman ? this.one(24, 0, 3, 0, 1) : this.one(24, 1, 0, 2, 1);
		int mouth = this.old ? 3 : this.woman ? this.one(25, 1, 0, 1, 2) : this.one(25, 0, 2, 0, 1);
		this.w.head(face, eye, brow, mouth, 0.75F + this.part(26) * 0.75F);
		this.w.covered = hat;
		int cut = hat ? FLAT[this.pick(27, this.woman ? 5 : 2)] : this.old && !this.woman ? this.one(27, Wardrobe.CROWN, Wardrobe.LONG, Wardrobe.BALD, Wardrobe.SWEPT, Wardrobe.CROP)
				: this.old ? this.one(27, Wardrobe.BUN, Wardrobe.BRAID, Wardrobe.BOB, Wardrobe.CURLS) : (this.woman ? HERS : HIS)[this.pick(27, this.woman ? HERS.length : HIS.length)];
		this.w.hair(cut);

		if (!this.woman) {
			int beard = this.old ? this.one(28, Wardrobe.FULL, Wardrobe.LONG_BEARD, Wardrobe.SHORT, Wardrobe.MOUSTACHE, 0) : BEARDS[this.pick(28, BEARDS.length)];

			if (beard != 0) {
				this.w.beard(beard);
			}
		}

		if (this.woman && this.part(29) < 0.45F || this.part(29) < 0.12F) {
			this.w.earrings(this.one(30, 0xE0B654, 0xD8D8D4, 0x4FA8A0), this.part(31) < 0.7F);
		}
	}

	/** Sleeves of one stuff, long, rolled up or short, with what is seen of the arms. */
	private void arms(int tile, int colour, float g, int how, int glove) {
		switch (how) {
			case 0 -> this.w.sleeves(tile, colour, g, 1.0F);
			case 1 -> this.w.sleeves(tile, colour, g, 0.62F).cuffs(Tailor.shade(0xFF000000 | colour, 1.08F) & 0xFFFFFF, g + 0.014F, 0.06F, 0.28F).bareArm(-1, 0.5F).bareArm(1, 0.5F);
			case 2 -> this.w.sleeves(tile, colour, g, 0.27F).bareArm(-1, 0.1F).bareArm(1, 0.1F);
			default -> this.w.bareArm(-1, 0.0F).bareArm(1, 0.0F);
		}

		this.w.hands(glove);
	}

	private void trousers(int colour, float boots) {
		int tile = this.part(33) < 0.4F ? PeopleTiles.TROUSERS_PATCH : PeopleTiles.TROUSERS;
		this.w.legs(tile, colour, 0.0F, 1.0F);
		this.w.boots(this.part(34) < 0.5F ? PeopleTiles.BOOT : PeopleTiles.BOOT_SMOOTH, this.leather, 0.012F, boots);
	}

	private void shirt(int colour) {
		int tile = this.one(35, PeopleTiles.SHIRT, PeopleTiles.TUNIC, PeopleTiles.STRIPES, PeopleTiles.PLAID);
		boolean cloth = tile == PeopleTiles.STRIPES || tile == PeopleTiles.PLAID;
		this.w.shirt(tile, cloth ? tile : PeopleTiles.BACK, colour);
	}

	// --- The harbour -----------------------------------------------------------------------------------------------------

	private FigureModel docker() {
		this.body(this.pick(10, 4) == 1, 1.12F, 5);
		this.b.rest = this.one(36, 0, 3, 4, 5, 2);
		int dress = this.n % 6;
		int cover = this.pick(37, 6);
		boolean hat = cover < 3 && this.kin == Kin.HUMAN;
		float roll = 0.6F;

		switch (dress) {
			case 0 -> {
				// A waistcoat over a rolled-up shirt.
				this.shirt(this.pale);
				this.arms(PeopleTiles.SLEEVE, this.pale, 0.0F, 1, this.part(38) < 0.4F ? this.leather : 0);
				this.trousers(this.dull, roll);
				this.w.over(PeopleTiles.VEST, PeopleTiles.BACK, this.main, 0.016F, -0.085F);
			}
			case 1 -> {
				// Dungarees over stripes.
				this.w.trunk(PeopleTiles.STRIPES, PeopleTiles.STRIPES, this.second, 0.0F, 1.0F, -0.07F);
				this.arms(PeopleTiles.STRIPES, this.second, 0.0F, 1 + this.pick(39, 2), 0);
				this.w.legs(PeopleTiles.TROUSERS_PATCH, this.main, 0.006F, 1.0F).boots(PeopleTiles.BOOT, this.leather, 0.014F, 0.4F);
				this.w.straps(PeopleTiles.BIB, this.main, 0.014F, true).trunk(PeopleTiles.TROUSERS, PeopleTiles.TROUSERS, this.main, 0.013F, 0.34F, -0.08F);
			}
			case 2 -> {
				this.w.trunk(PeopleTiles.JERSEY, PeopleTiles.WOOL, this.main, 0.01F, 1.02F, -0.09F);
				this.arms(PeopleTiles.WOOL, this.main, 0.01F, 0, this.part(38) < 0.5F ? this.leather : 0);
				this.trousers(this.dull, roll);
			}
			case 3 -> {
				// A quilted jacket.
				this.shirt(this.pale);
				this.trousers(this.dull, roll);
				this.w.over(PeopleTiles.JACKET, PeopleTiles.QUILT, this.main, 0.022F, -0.06F);
				this.arms(PeopleTiles.QUILT, this.main, 0.016F, 0, this.leather);
				this.w.collar(PeopleTiles.WOOL, this.second, 0.06F, 0.02F);
			}
			case 4 -> {
				// Bare arms and a carrying harness.
				this.w.shirt(PeopleTiles.TUNIC, PeopleTiles.BACK, this.pale);
				this.arms(PeopleTiles.LINEN, this.pale, 0.01F, 3, this.leather);
				this.trousers(this.dull, roll);
				this.w.straps(PeopleTiles.HARNESS, this.leather, 0.014F, true).pad(-1, PeopleTiles.LEATHER, this.leather, 0.014F, 0.05F).pad(1, PeopleTiles.LEATHER, this.leather, 0.014F, 0.05F);
			}
			default -> {
				this.shirt(this.second);
				this.arms(PeopleTiles.SLEEVE, this.second, 0.0F, 1, this.leather);
				this.trousers(this.dull, roll);
				this.w.apron(this.leather, 0.022F, 0.74F, 1.2F);
			}
		}

		this.w.belt(this.leather, 0.03F, this.pick(40, 3) == 1);
		this.belt(41);

		if (this.pick(42, 5) == 2) {
			this.w.scarf(PeopleTiles.PLAID, this.second, 0.0F, true);
		}

		this.head(hat || cover == 3);
		this.cover(cover, hat);
		return this.w.done();
	}

	/** Something at the belt. */
	private void belt(int k) {
		float hip = this.b.hipW * 0.6F;

		switch (this.pick(k, 7)) {
			case 0 -> this.w.pouches(this.leather, 0.03F, 1 | 4);
			case 1 -> this.w.atBelt("rope", hip, 0.035F, false);
			case 2 -> this.w.atBelt("hook", -hip, 0.035F, false).pouches(this.leather, 0.03F, 8);
			case 3 -> this.w.atBelt("wrench", hip, 0.035F, true).pouches(this.leather, 0.03F, 1);
			case 4 -> this.w.atBelt("flask", hip, 0.035F, true);
			case 5 -> this.w.satchel(this.leather, 0.03F);
			default -> {
			}
		}
	}

	/** Something on the head (0 cap, 1 beanie, 2 hat, 3 cloth, 4 goggles, 5 nothing). */
	private void cover(int cover, boolean hat) {
		if (hat && cover == 0) {
			this.w.cap(this.dull, this.leather);
		} else if (hat && cover == 1) {
			this.w.beanie(this.second, this.part(43) < 0.3F);
		} else if (hat) {
			this.w.hat(PeopleTiles.FELT, this.dull, this.main, 0.09F, 0.1F);
		} else if (cover == 3 && this.kin == Kin.HUMAN) {
			this.w.headscarf(this.one(44, PeopleTiles.LINEN, PeopleTiles.TRIM, PeopleTiles.STRIPES), this.second);
		} else if (cover == 4 && (this.kin == Kin.HUMAN || this.kin == Kin.TIDE)) {
			this.w.goggles(this.leather, true);
		}
	}

	private FigureModel fisher() {
		this.body(this.pick(10, 3) == 1, 1.03F, 4);
		this.b.rest = this.one(36, 0, 2, 5, 3);
		int oil = this.one(45, 0xD8A83A, 0x5E8E88, 0xB86A3A, 0x7A8A6A, 0xC9C0A4);
		int dress = this.n % 5;
		boolean human = this.kin == Kin.HUMAN;
		boolean hat = false;

		switch (dress) {
			case 0 -> {
				// Oilskins down to the knees and the hat that goes with them.
				this.w.shirt(PeopleTiles.JERSEY, PeopleTiles.WOOL, this.second);
				this.w.over(PeopleTiles.JACKET, PeopleTiles.OILSKIN, oil, 0.024F, 0.0F).tails(PeopleTiles.OILSKIN, PeopleTiles.OILSKIN, oil, this.dull, 0.026F, 0.006F, 1.1F + this.part(46) * 0.4F);
				this.arms(PeopleTiles.OILSKIN, oil, 0.02F, 0, this.leather);
				this.w.legs(PeopleTiles.OILSKIN, this.dull, 0.0F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x3E4642, 0.018F, 0.9F);
				hat = human;
			}
			case 1 -> {
				// High waders with straps.
				this.w.trunk(PeopleTiles.JERSEY, PeopleTiles.WOOL, this.main, 0.0F, 1.0F, -0.07F);
				this.arms(PeopleTiles.WOOL, this.main, 0.0F, this.pick(39, 2), 0);
				this.w.straps(PeopleTiles.BIB, oil, 0.016F, true).trunk(PeopleTiles.OILSKIN, PeopleTiles.OILSKIN, oil, 0.016F, 0.46F, -0.08F);
				this.w.legs(PeopleTiles.OILSKIN, oil, 0.01F, 1.0F).boots(PeopleTiles.BOOT_SMOOTH, 0x3E4642, 0.02F, 0.7F);
			}
			case 2 -> {
				// A cape of overlapping rows.
				this.w.shirt(PeopleTiles.TUNIC, PeopleTiles.BACK, this.pale);
				this.arms(PeopleTiles.SLEEVE, this.pale, 0.0F, 0, 0);
				this.trousers(this.dull, 0.9F);
				this.w.mantle(Folk2Tiles.TIDE_CAPE, oil, 0.03F, 0.34F, false).cape(Folk2Tiles.TIDE_CAPE, oil, this.dull, this.b.shoulderX() * 0.95F, 0.2F);
			}
			case 3 -> {
				this.shirt(this.pale);
				this.w.over(PeopleTiles.JACKET, PeopleTiles.CANVAS, this.main, 0.02F, -0.08F);
				this.arms(PeopleTiles.CANVAS, this.main, 0.014F, 0, 0);
				this.trousers(this.dull, 0.9F);
				hat = human;
			}
			default -> {
				// Rolled-up trousers, bare feet, a net over the shoulder.
				this.shirt(this.second);
				this.arms(PeopleTiles.SLEEVE, this.second, 0.0F, 1, 0);
				this.w.legs(PeopleTiles.TROUSERS_PATCH, this.dull, 0.0F, 0.74F).bareLegs(0.6F, true);
				Tailor t = this.w.t.mid().tint(0xB8AA84).tile(PeopleTiles.NET).on(Rig.CHEST);
				float h = this.b.torso;
				float x = -this.b.chestW * 0.6F;
				float z = this.b.chestD + 0.03F;
				t.sheet(x - 0.12F, h * 0.2F, x + 0.12F, h * 1.03F, z, true, true).sheet(x - 0.13F, h * -0.02F, x + 0.13F, h * 1.03F, -z, false, true);
				t.box(x - 0.11F, h + 0.02F, -z, x + 0.11F, h + 0.05F, z, Tailor.TOP | Tailor.LEFT | Tailor.RIGHT).all();
			}
		}

		this.w.belt(this.leather, 0.034F, dress == 4);

		switch (this.pick(47, 4)) {
			case 0 -> this.w.atBelt("hook", this.b.hipW * 0.6F, 0.04F, false);
			case 1 -> this.w.atBelt("rope", -this.b.hipW * 0.6F, 0.04F, false);
			case 2 -> this.w.beads(0xF0E6D2, 0x8AB0A8, 5, 0.016F, 0.08F, 0.035F);
			default -> this.w.pouches(this.leather, 0.034F, 1 | 2);
		}

		this.head(hat || dress == 2 && human);

		if (dress == 0 && human) {
			this.w.souwester(oil);
		} else if (dress == 3 && human) {
			this.w.beanie(this.second, false);
		} else if (dress == 2 && human) {
			this.w.headscarf(PeopleTiles.LINEN, this.main);
		}

		return this.w.done();
	}

	private FigureModel farmer() {
		this.body(this.pick(10, 2) == 1, 1.05F, 9);
		this.b.rest = this.one(36, 4, 0, 5, 3);
		int dress = this.n % 5;
		boolean human = this.kin == Kin.HUMAN;
		int straw = this.one(48, 0xD8C080, 0xC9AE6C, 0xE0CC94);
		boolean skirt = this.woman && dress % 2 == 0;

		switch (dress) {
			case 0 -> {
				// A smock with an embroidered yoke.
				this.w.trunk(PeopleTiles.TUNIC, PeopleTiles.BACK, this.pale, 0.012F, 1.02F, -0.14F);
				this.w.t.near().tint(this.main).part(PeopleTiles.TRIM, 0.0F, 0.32F, 1.0F, 0.64F).on(Rig.CHEST).box(-this.b.chestW - 0.015F, this.b.torso * 0.72F, -this.b.chestD - 0.016F, this.b.chestW + 0.015F,
						this.b.torso * 0.84F, this.b.chestD + 0.016F, Tailor.SIDES).all();
				this.arms(PeopleTiles.SLEEVE, this.pale, 0.014F, 1, 0);
			}
			case 1 -> {
				this.w.trunk(PeopleTiles.PLAID, PeopleTiles.PLAID, this.main, 0.0F, 1.0F, -0.07F);
				this.arms(PeopleTiles.PLAID, this.main, 0.0F, 1, 0);
				this.w.straps(PeopleTiles.BIB, this.dull, 0.014F, true).trunk(PeopleTiles.TROUSERS, PeopleTiles.TROUSERS, this.dull, 0.013F, 0.34F, -0.08F);
			}
			case 2 -> {
				this.w.shirt(PeopleTiles.DRESS, PeopleTiles.BACK, this.second);
				this.arms(PeopleTiles.SLEEVE, this.second, 0.01F, 1, 0);
				this.w.apron(this.pale, 0.026F, 0.3F, 1.2F);
			}
			case 3 -> {
				this.shirt(this.pale);
				this.arms(PeopleTiles.SLEEVE, this.pale, 0.0F, 1, 0);
				this.w.over(PeopleTiles.VEST, PeopleTiles.BACK, this.main, 0.016F, -0.085F);
			}
			default -> {
				this.shirt(this.pale);
				this.w.coat(PeopleTiles.PATCHES, PeopleTiles.PATCHES, this.main, this.dull, 0.024F, 0.08F, 0.8F);
				this.arms(PeopleTiles.PATCHES, this.main, 0.018F, 0, 0);
			}
		}

		if (skirt) {
			this.w.legs(PeopleTiles.LINEN, this.dull, 0.0F, 1.0F).boots(PeopleTiles.BOOT, this.leather, 0.01F, 0.4F);
			this.w.skirt(PeopleTiles.LINEN, dress == 0 ? this.main : this.second, 0.014F, 0.8F, 0.08F);
		} else {
			this.trousers(dress == 1 ? this.dull : this.dull, 0.55F);
		}

		this.w.belt(this.leather, 0.032F, this.part(49) < 0.4F).pouches(this.leather, 0.032F, this.one(50, 1, 8, 1 | 2, 0));

		if (this.part(51) < 0.4F) {
			this.w.scarf(PeopleTiles.LINEN, this.second, 0.0F, true);
		}

		boolean hat = human && this.pick(52, 5) != 4;
		this.head(hat);

		if (hat && this.woman && this.pick(53, 2) == 0) {
			this.w.headscarf(PeopleTiles.TRIM, this.main);
		} else if (hat) {
			this.w.hat(PeopleTiles.WEAVE, straw, this.main, 0.12F + this.part(54) * 0.05F, 0.1F);
		}

		return this.w.done();
	}

	private FigureModel townswoman() {
		this.body(true, 1.0F, 6);
		this.b.rest = this.one(36, 2, 4, 5, 1, 0);
		int dress = this.n % 7;
		boolean cloth = false;

		switch (dress) {
			case 0 -> {
				// A dress and a shawl.
				this.w.trunk(PeopleTiles.DRESS, PeopleTiles.BACK, this.main, 0.006F, 1.0F, 0.0F).skirt(PeopleTiles.LINEN, this.main, 0.012F, 0.88F, 0.08F);
				this.arms(PeopleTiles.SLEEVE, this.main, 0.014F, 0, 0);
				this.w.belt(this.leather, 0.02F, false).mantle(PeopleTiles.WOOL, this.pale, 0.026F, 0.52F, true);
				this.shoes(this.dull);
			}
			case 1 -> {
				// Blouse, laced bodice, an embroidered skirt.
				this.w.shirt(PeopleTiles.TUNIC, PeopleTiles.BACK, this.pale);
				this.arms(PeopleTiles.SLEEVE, this.pale, 0.018F, 1, 0);
				this.w.trunk(PeopleTiles.TUNIC, PeopleTiles.BACK, this.second, 0.012F, 0.72F, 0.08F).skirt(PeopleTiles.TRIM, this.main, 0.014F, 0.82F, 0.1F).belt(this.second, 0.022F, true);
				this.shoes(this.dull);
			}
			case 2 -> {
				// A long coat, a scarf.
				this.shirt(this.pale);
				this.trousers(this.dull, 0.8F);
				this.w.coat(PeopleTiles.COAT, PeopleTiles.COAT_BACK, this.main, this.second, 0.024F, 0.07F, 1.2F).belt(this.leather, 0.012F, false);
				this.arms(PeopleTiles.SLEEVE, this.main, 0.018F, 0, 0);
				this.w.scarf(PeopleTiles.WOOL, this.second, 0.3F, true);
			}
			case 3 -> {
				this.shirt(this.pale);
				this.arms(PeopleTiles.SLEEVE, this.pale, 0.006F, 1, 0);
				this.trousers(this.dull, 0.75F);
				this.w.over(PeopleTiles.VEST, PeopleTiles.BACK, this.main, 0.016F, -0.085F).belt(this.leather, 0.028F, true);
			}
			case 4 -> {
				// A robe crossed in front, a cloth over the hair.
				this.w.trunk(PeopleTiles.ROBE, PeopleTiles.BACK, this.main, 0.012F, 1.02F, 0.04F).skirt(PeopleTiles.LINEN, this.main, 0.016F, 0.9F, 0.05F);
				this.arms(PeopleTiles.SLEEVE, this.main, 0.026F, 0, 0);
				this.w.belt(this.second, 0.024F, true);
				this.shoes(this.leather);
				cloth = this.kin == Kin.HUMAN;
			}
			case 5 -> {
				this.w.trunk(PeopleTiles.JERSEY, PeopleTiles.WOOL, this.main, 0.012F, 1.02F, -0.1F).skirt(PeopleTiles.PATCHES, this.dull, 0.004F, 0.72F, 0.07F);
				this.arms(PeopleTiles.WOOL, this.main, 0.012F, 0, 0);
				this.w.satchel(this.leather, 0.03F);
				this.shoes(this.dull);
			}
			default -> {
				// A short jacket over a dress.
				this.w.trunk(PeopleTiles.DRESS, PeopleTiles.BACK, this.pale, 0.0F, 1.0F, 0.0F).skirt(PeopleTiles.STRIPES, this.second, 0.01F, 0.78F, 0.09F);
				this.w.coat(PeopleTiles.JACKET, PeopleTiles.BACK, this.main, this.dull, 0.018F, 0.07F, 0.0F);
				this.arms(PeopleTiles.SLEEVE, this.main, 0.014F, 0, 0);
				this.shoes(this.dull);
			}
		}

		if (this.pick(55, 3) == 1) {
			this.w.beads(this.one(56, 0xE0B654, 0xF0E6D2, 0x4FA8A0), this.second, 7, 0.013F, 0.08F, 0.03F);
		}

		if (this.pick(57, 4) == 2) {
			this.w.bracelets(-1, 0xD8B45A, 2);
		}

		this.head(cloth);

		if (cloth) {
			this.w.headscarf(this.one(44, PeopleTiles.TRIM, PeopleTiles.LINEN, PeopleTiles.STRIPES), this.second);
		} else if (this.kin == Kin.HUMAN && this.pick(58, 7) == 3) {
			this.w.glasses(0x8A7A5A);
		}

		return this.w.done();
	}

	private void shoes(int stocking) {
		this.w.legs(PeopleTiles.LINEN, stocking, -0.004F, 1.0F).boots(PeopleTiles.BOOT, this.leather, 0.008F, this.part(59) < 0.5F ? 0.0F : 0.4F);
	}

	private FigureModel townsman() {
		this.body(false, 1.0F, 6);
		this.b.rest = this.one(36, 0, 1, 3, 5, 4, 2);
		int dress = this.n % 7;
		int cover = this.pick(37, 8);
		boolean human = this.kin == Kin.HUMAN;
		boolean hat = cover < 3 && human;

		switch (dress) {
			case 0 -> {
				this.shirt(this.pale);
				this.arms(PeopleTiles.SLEEVE, this.pale, 0.0F, 1, 0);
				this.trousers(this.dull, 0.6F);
				this.w.over(PeopleTiles.VEST, PeopleTiles.BACK, this.main, 0.016F, -0.085F).belt(this.leather, 0.028F, false);
			}
			case 1 -> {
				// A long coat, buttoned up.
				this.trousers(this.dull, 0.8F);
				this.w.shirt(PeopleTiles.SHIRT, PeopleTiles.BACK, this.pale).over(PeopleTiles.COAT, PeopleTiles.COAT_BACK, this.main, 0.022F, 0.02F)
						.tails(PeopleTiles.COAT, PeopleTiles.COAT_BACK, this.main, this.second, 0.022F, 0.01F, 1.15F);
				this.arms(PeopleTiles.SLEEVE, this.main, 0.018F, 0, 0);
				this.w.collar(PeopleTiles.FELT, this.main, 0.07F, 0.02F);
			}
			case 2 -> {
				this.shirt(this.pale);
				this.trousers(this.dull, 0.6F);
				this.w.coat(PeopleTiles.JACKET, PeopleTiles.BACK, this.main, this.dull, 0.02F, 0.075F, 0.0F).belt(this.leather, 0.012F, false);
				this.arms(PeopleTiles.SLEEVE, this.main, 0.014F, 0, 0);
			}
			case 3 -> {
				this.w.trunk(PeopleTiles.JERSEY, PeopleTiles.WOOL, this.main, 0.01F, 1.02F, -0.09F);
				this.arms(PeopleTiles.WOOL, this.main, 0.01F, 0, 0);
				this.trousers(this.dull, 0.5F);
			}
			case 4 -> {
				// A tunic to the thighs, a wound sash.
				this.w.trunk(PeopleTiles.TUNIC, PeopleTiles.BACK, this.pale, 0.012F, 1.02F, 0.05F).skirt(PeopleTiles.LINEN, this.pale, 0.014F, 0.36F, 0.04F);
				this.arms(PeopleTiles.SLEEVE, this.pale, 0.02F, 0, 0);
				this.w.legs(PeopleTiles.WRAPS, this.dull, 0.0F, 1.0F).boots(PeopleTiles.SHOE, this.leather, 0.006F, 0.0F).belt(this.main, 0.026F, true);
			}
			case 5 -> {
				// A traveller's cape.
				this.shirt(this.second);
				this.arms(PeopleTiles.SLEEVE, this.second, 0.0F, 0, 0);
				this.trousers(this.dull, 0.85F);
				this.w.belt(this.leather, 0.02F, false).mantle(PeopleTiles.FELT, this.main, 0.026F, 0.56F, false).cape(PeopleTiles.FELT, this.main, this.dull, this.b.shoulderX() * 0.96F, 0.5F);
			}
			default -> {
				this.shirt(this.pale);
				this.arms(PeopleTiles.SLEEVE, this.pale, 0.0F, 1, 0);
				this.trousers(this.dull, 0.5F);
				this.w.straps(PeopleTiles.BIB, this.dull, 0.012F, true);
			}
		}

		if (dress != 1) {
			this.belt(41);
		}

		if (this.pick(42, 4) == 1) {
			this.w.scarf(PeopleTiles.WOOL, this.second, this.part(60) < 0.5F ? 0.3F : 0.0F, true);
		}

		this.head(hat || cover == 3 && human);
		this.cover(cover, hat);
		return this.w.done();
	}

	private FigureModel elder() {
		this.old = true;
		this.body(this.pick(10, 2) == 0, 0.98F, 7);
		this.b.rest = this.one(36, 2, 1, 0);
		int dress = this.n % 5;
		boolean human = this.kin == Kin.HUMAN;
		boolean hat = false;

		switch (dress) {
			case 0 -> {
				// A cardigan and a shawl.
				this.shirt(this.pale);
				this.w.coat(PeopleTiles.WOOL, PeopleTiles.WOOL, this.main, this.dull, 0.018F, 0.06F, 0.4F);
				this.arms(PeopleTiles.WOOL, this.main, 0.014F, 0, 0);
				this.w.mantle(Folk2Tiles.CROCHET, this.second, 0.032F, 0.48F, true);
				this.lower();
			}
			case 1 -> {
				this.w.shirt(PeopleTiles.SHIRT, PeopleTiles.BACK, this.pale).over(PeopleTiles.COAT, PeopleTiles.COAT_BACK, this.dull, 0.022F, 0.02F)
						.tails(PeopleTiles.COAT, PeopleTiles.COAT_BACK, this.dull, this.main, 0.022F, 0.01F, 1.1F);
				this.arms(PeopleTiles.SLEEVE, this.dull, 0.018F, 0, 0);
				this.trousers(this.dull, 0.4F);
				hat = human;
			}
			case 2 -> {
				this.w.trunk(PeopleTiles.JERSEY, PeopleTiles.WOOL, this.main, 0.01F, 1.02F, -0.1F);
				this.arms(PeopleTiles.WOOL, this.main, 0.012F, 0, 0);
				this.w.scarf(PeopleTiles.WOOL, this.second, 0.34F, true);
				this.lower();
			}
			case 3 -> {
				this.w.trunk(PeopleTiles.ROBE, PeopleTiles.BACK, this.dull, 0.012F, 1.02F, 0.04F).skirt(PeopleTiles.LINEN, this.dull, 0.016F, 0.9F, 0.05F);
				this.arms(PeopleTiles.SLEEVE, this.dull, 0.026F, 0, 0);
				this.w.belt(this.main, 0.026F, true).mantle(PeopleTiles.FELT, this.main, 0.03F, 0.58F, false);
				this.w.legs(PeopleTiles.LINEN, this.dull, 0.0F, 1.0F).boots(PeopleTiles.SHOE, this.leather, 0.004F, 0.0F);
			}
			default -> {
				this.shirt(this.pale);
				this.arms(PeopleTiles.SLEEVE, this.pale, 0.0F, 0, 0);
				this.w.over(PeopleTiles.VEST, PeopleTiles.BACK, this.main, 0.016F, -0.085F);
				this.lower();
				hat = human;
			}
		}

		boolean cloth = !hat && human && this.woman && this.pick(52, 3) == 1;
		this.head(hat || cloth);

		if (cloth) {
			this.w.headscarf(PeopleTiles.TRIM, this.second);
		} else if (hat && this.woman) {
			this.w.headscarf(PeopleTiles.LINEN, this.pale);
		} else if (hat && this.pick(53, 2) == 0) {
			this.w.cap(this.dull, this.leather);
		} else if (hat) {
			this.w.hat(PeopleTiles.FELT, this.leather, this.main, 0.1F, 0.11F);
		}

		if (human && this.pick(58, 3) == 1) {
			this.w.glasses(0x8A7A5A);
		}

		return this.w.done();
	}

	/** Trousers or a long skirt. */
	private void lower() {
		if (this.woman) {
			this.w.legs(PeopleTiles.LINEN, this.dull, 0.0F, 1.0F).boots(PeopleTiles.BOOT, this.leather, 0.008F, 0.3F);
			this.w.skirt(this.part(61) < 0.5F ? PeopleTiles.LINEN : PeopleTiles.TRIM, this.dull, 0.004F, 0.86F, 0.07F);
		} else {
			this.trousers(this.dull, 0.45F);
		}
	}

	private FigureModel child() {
		this.woman = this.pick(10, 2) == 1;
		this.kin = this.n % 7 == 5 ? this.one(8, Kin.TIDE, Kin.WHISKER) : Kin.HUMAN;
		this.b = Build.child(0.98F + this.pick(11, 6) * 0.075F);
		this.b.rest = 0;
		this.b.mood = 0.2F + this.part(17) * 0.4F;

		if (this.kin != Kin.HUMAN) {
			this.skin = this.kin == Kin.TIDE ? this.one(19, 0x9AC4BA, 0xA8BCCE) : this.one(19, 0xB89A78, 0x9A9088);
		}

		this.w = Kin.skin(new Wardrobe(this.b).colours(this.skin, this.hair, EYES[this.pick(9, EYES.length)]), this.kin);
		int dress = this.n % 6;

		switch (dress) {
			case 0 -> {
				this.w.trunk(PeopleTiles.STRIPES, PeopleTiles.STRIPES, this.main, 0.014F, 1.02F, -0.12F);
				this.arms(PeopleTiles.STRIPES, this.main, 0.014F, 0, 0);
				this.w.legs(PeopleTiles.TROUSERS_PATCH, this.dull, 0.006F, 0.5F).bareLegs(0.5F, false).boots(PeopleTiles.BOOT, this.leather, 0.008F, 0.25F);
			}
			case 1 -> {
				this.w.trunk(PeopleTiles.DRESS, PeopleTiles.BACK, this.main, 0.008F, 1.0F, 0.0F).skirt(PeopleTiles.TRIM, this.main, 0.012F, 0.6F, 0.07F);
				this.arms(PeopleTiles.SLEEVE, this.main, 0.012F, 1, 0);
				this.w.legs(PeopleTiles.WOOL, this.pale, -0.004F, 1.0F).boots(PeopleTiles.SHOE, this.leather, 0.004F, 0.0F);
			}
			case 2 -> {
				this.shirt(this.pale);
				this.arms(PeopleTiles.SLEEVE, this.pale, 0.006F, 1, 0);
				this.w.legs(PeopleTiles.TROUSERS, this.main, 0.008F, 0.8F).bareLegs(0.7F, true);
				this.w.straps(PeopleTiles.BIB, this.main, 0.012F, true).trunk(PeopleTiles.TROUSERS, PeopleTiles.TROUSERS, this.main, 0.011F, 0.34F, -0.08F);
			}
			case 3 -> {
				// Somebody's old coat.
				this.shirt(this.pale);
				this.w.legs(PeopleTiles.TROUSERS, this.dull, 0.0F, 1.0F).boots(PeopleTiles.BOOT, this.leather, 0.012F, 0.5F);
				this.w.coat(PeopleTiles.PATCHES, PeopleTiles.PATCHES, this.main, this.dull, 0.026F, 0.05F, 1.0F);
				this.arms(PeopleTiles.PATCHES, this.main, 0.022F, 0, 0);
				this.w.scarf(PeopleTiles.WOOL, this.second, 0.3F, false);
			}
			case 4 -> {
				this.w.trunk(PeopleTiles.TUNIC, PeopleTiles.BACK, this.main, 0.012F, 1.02F, 0.02F).skirt(PeopleTiles.LINEN, this.main, 0.014F, 0.42F, 0.04F).belt(this.leather, 0.024F, false);
				this.arms(PeopleTiles.SLEEVE, this.main, 0.014F, 1, 0);
				this.w.legs(PeopleTiles.WRAPS, this.pale, 0.0F, 1.0F).boots(PeopleTiles.SHOE, this.leather, 0.004F, 0.0F);
			}
			default -> {
				this.w.trunk(PeopleTiles.JERSEY, PeopleTiles.WOOL, this.second, 0.018F, 1.03F, -0.14F);
				this.arms(PeopleTiles.WOOL, this.second, 0.018F, 0, 0);
				this.w.legs(PeopleTiles.TROUSERS_PATCH, this.dull, 0.0F, 1.0F).boots(PeopleTiles.BOOT, this.leather, 0.01F, 0.4F);
			}
		}

		if (this.pick(62, 4) == 1) {
			this.w.beads(0xF0E6D2, this.second, 5, 0.014F, 0.05F, 0.03F);
		}

		if (this.kin != Kin.HUMAN) {
			Kin.head(this.w, this.kin, this.kin == Kin.TIDE ? 0x5A9AB8 : 0xE0D6C0, 1);
			return this.w.done();
		}

		boolean hat = this.pick(37, 4) == 2;
		this.w.head(this.pick(22, 3) == 1 ? PeopleTiles.FACE_SOFT : PeopleTiles.FACE_CHILD, this.one(23, 2, 0, 2), this.one(24, 0, 3), this.one(25, 0, 1, 2), 0.5F);
		this.w.covered = hat;
		this.w.hair(hat ? this.woman ? Wardrobe.TWO_BRAIDS : Wardrobe.CROP
				: this.woman ? this.one(27, Wardrobe.TWO_BRAIDS, Wardrobe.TAIL, Wardrobe.CURLS, Wardrobe.BOB, Wardrobe.BRAID) : this.one(27, Wardrobe.MESSY, Wardrobe.CROP, Wardrobe.CURLS, Wardrobe.PART));

		if (hat) {
			this.w.beanie(this.second, true);
		}

		return this.w.done();
	}

	// --- Others -----------------------------------------------------------------------------------------------------------

	private FigureModel rebel() {
		this.body(this.pick(10, 5) < 2, 1.03F, 6);
		this.b.rest = this.one(36, 0, 5, 1, 3);
		int cloth = this.one(63, 0x8A8464, 0x6E7354, 0x9A8260, 0x5E6A62, 0xA89672);
		int dress = this.n % 4;
		boolean human = this.kin == Kin.HUMAN;
		this.trousers(this.one(64, 0x6A604C, 0x565A4C, 0x7A6A50), 0.75F);

		switch (dress) {
			case 0 -> {
				this.w.trunk(PeopleTiles.UNIFORM, PeopleTiles.BACK, cloth, 0.0F, 1.0F, -0.07F);
				this.arms(PeopleTiles.SLEEVE, cloth, 0.0F, 0, this.leather);
				this.w.over(PeopleTiles.QUILT, PeopleTiles.QUILT, 0x3E3A34, 0.018F, 0.2F);
			}
			case 1 -> {
				this.shirt(0xD8CDB4);
				this.arms(PeopleTiles.SLEEVE, 0xD8CDB4, 0.0F, 1, 0);
				this.w.straps(PeopleTiles.HARNESS, this.leather, 0.014F, true);
			}
			case 2 -> {
				this.shirt(0xC9BFA8);
				this.w.over(PeopleTiles.JACKET, PeopleTiles.BACK, cloth, 0.02F, -0.085F);
				this.arms(PeopleTiles.SLEEVE, cloth, 0.014F, 0, this.leather);
				this.w.pack(PeopleTiles.CANVAS, 0x7A6E54, 0.026F);
			}
			default -> {
				this.shirt(0x9A8E76);
				this.arms(PeopleTiles.SLEEVE, 0x9A8E76, 0.0F, 0, 0);
				this.w.belt(this.leather, 0.02F, false).mantle(PeopleTiles.CANVAS, cloth, 0.026F, 0.5F, false).cape(PeopleTiles.CANVAS, cloth, 0x5A503E, this.b.shoulderX() * 0.95F, 0.36F);
			}
		}

		this.w.belt(this.leather, 0.026F, false).pouches(this.leather, 0.026F, this.one(50, 1 | 8, 2 | 4, 1 | 2 | 16)).atBelt("holster", -this.b.hipW - 0.04F, -this.b.hipD - 0.03F, false);

		if (this.pick(65, 3) == 0 && dress < 3) {
			this.w.straps(PeopleTiles.BANDOLIER, this.leather, 0.03F, true);
		}

		if (this.pick(42, 3) == 1) {
			this.w.scarf(PeopleTiles.LINEN, this.one(66, 0xB4573A, 0x3E7A78, 0xC9BFA8), 0.0F, true);
		}

		int cover = this.pick(37, 5);
		this.head(cover < 3 && human);

		if (human && cover == 0) {
			// An open helmet with a wide neck guard.
			Tailor t = this.w.t.all().on(Rig.HEAD).tint(this.one(67, 0xB8B09A, 0x8A8464, 0xD0C8B0)).cloth(PeopleTiles.PLATE, 0.6F);
			float hw = this.b.headW + 0.034F;
			float d = this.b.headD + 0.034F;
			float h = this.b.headH;
			t.block(-hw, h * 0.76F, -d, hw, h + 0.1F, d, 0.05F, 0.05F, 0.0F, 0.0F, Tailor.SIDES | Tailor.TOP);
			t.block(-hw - 0.02F, h * 0.4F, -d - 0.05F, hw + 0.02F, h * 0.78F, -d * 0.1F, 0.02F, 0.03F, 0.0F, 0.0F, Tailor.LEFT | Tailor.RIGHT | Tailor.BACK);
			t.near().tint(0x4A4038).cloth(PeopleTiles.LEATHER).box(-hw - 0.004F, h * 0.76F, -d - 0.004F, hw + 0.004F, h * 0.82F, d + 0.02F).all().white();
		} else if (human && cover == 1) {
			this.w.cap(cloth, this.leather);
		} else if (human && cover == 2) {
			this.w.beanie(0x5A5442, false);
		} else if (cover == 3) {
			this.w.goggles(this.leather, true);
		}

		return this.w.done();
	}

	private FigureModel scientist() {
		this.body(this.pick(10, 2) == 1, 0.93F, 11);
		this.b.rest = this.one(36, 1, 2, 5);
		this.b.life = 0.7F;
		this.b.swagger = 0.1F;
		int under = this.one(63, 0x4A5660, 0x6A7278, 0x5A4E5E, 0x3E5A5E);
		this.w.shirt(PeopleTiles.UNIFORM, PeopleTiles.BACK, under);
		this.w.legs(PeopleTiles.TROUSERS, this.one(64, 0x3E434A, 0x565C62), 0.0F, 1.0F).boots(PeopleTiles.SHOE, 0x2E2E32, 0.006F, 0.3F);
		int white = this.one(68, 0xF4F1E8, 0xE2E6E8, 0xEFE8DA);

		if (this.n % 3 == 2) {
			// Buttoned up to the neck, with a cap.
			this.w.trunk(PeopleTiles.UNIFORM, PeopleTiles.COAT_BACK, white, 0.016F, 1.02F, 0.02F).tails(PeopleTiles.UNIFORM, PeopleTiles.COAT_BACK, white, 0xB8BEC2, 0.018F, 0.006F, 1.1F);
			this.w.collar(PeopleTiles.LINEN, white, 0.05F, 0.008F);
		} else {
			this.w.coat(PeopleTiles.LABCOAT, PeopleTiles.COAT_BACK, white, 0xB8BEC2, 0.02F, 0.06F, 1.1F);
		}

		this.arms(PeopleTiles.SLEEVE, white, 0.014F, 0, this.one(69, 0, 0x6A9A9A, 0));
		// The pass on the chest: a coloured stripe says how far one may go.
		this.w.bit(Rig.CHEST, 0xE8E4DA, -0.125F, this.b.torso * 0.62F, this.b.chestD + 0.02F, -0.06F, this.b.torso * 0.76F, this.b.chestD + 0.028F);
		this.w.bit(Rig.CHEST, this.one(70, 0x3E8AA8, 0xC8783A, 0x8A3A3A), -0.125F, this.b.torso * 0.72F, this.b.chestD + 0.028F, -0.06F, this.b.torso * 0.76F, this.b.chestD + 0.031F);
		boolean cap = this.n % 3 == 2 && this.kin == Kin.HUMAN;
		this.head(cap);

		if (cap) {
			this.w.t.all().on(Rig.HEAD).tint(white).cloth(PeopleTiles.LINEN, 0.5F).block(-this.b.headW - 0.022F, this.b.headH * 0.8F, -this.b.headD - 0.022F, this.b.headW + 0.022F, this.b.headH + 0.045F,
					this.b.headD + 0.022F, 0.02F, 0.02F, 0.0F, 0.0F, Tailor.SIDES | Tailor.TOP);
		}

		if (this.kin == Kin.HUMAN && this.pick(58, 2) == 0) {
			this.w.glasses(this.one(71, 0x3A3A3E, 0xB8BCC4, 0xC8A050));
		}

		return this.w.done();
	}

	private FigureModel patient() {
		this.body(this.pick(10, 2) == 0, 0.9F, 7);
		this.b.rest = this.one(36, 0, 2);
		this.b.life = 0.45F;
		this.b.tempo *= 0.8F;
		this.b.stride *= 0.8F;
		this.b.stoop += 4.0F;
		this.b.mood = -0.3F;
		int gown = this.one(63, 0xE2ECE8, 0xDCE4EC, 0xE8E6DA);
		this.w.legs(PeopleTiles.LINEN, gown, 0.0F, 0.86F).bareLegs(0.6F, true);
		this.w.trunk(PeopleTiles.GOWN, PeopleTiles.BACK, gown, 0.014F, 1.02F, 0.02F).skirt(PeopleTiles.LINEN, gown, 0.018F, 0.46F, 0.035F);
		this.arms(PeopleTiles.SLEEVE, gown, 0.018F, 2, 0);
		this.w.t.near().on(Rig.FORE_L).white().tile(Folk2Tiles.NUMBERS).box(-this.b.foreW * 0.96F, -this.b.fore + 0.07F, -this.b.foreW * 0.96F, this.b.foreW * 0.96F, -this.b.fore + 0.12F, this.b.foreW * 0.96F).all();

		if (this.pick(72, 3) == 1) {
			// A blanket round the shoulders.
			this.w.mantle(PeopleTiles.WOOL, this.one(73, 0x8A9A9E, 0xA8906A, 0x7A8A78), 0.034F, 0.3F, false);
		}

		this.head(false);

		if (this.kin == Kin.HUMAN) {
			int what = this.pick(74, 3);

			if (what == 0) {
				// Contacts at the temples.
				for (int side = -1; side <= 1; side += 2) {
					float x = side * (this.b.headW + 0.014F);
					this.w.bit(Rig.HEAD, 0xA8ACB0, x - 0.012F, this.b.headH * 0.58F, this.b.headD * 0.3F, x + 0.012F, this.b.headH * 0.7F, this.b.headD * 0.7F);
				}
			} else if (what == 1) {
				// A bandage round the head.
				Tailor t = this.w.t.mid().on(Rig.HEAD).tint(0xEDE8DC).tile(PeopleTiles.WRAPS);
				t.box(-this.b.headW - 0.026F, this.b.headH * 0.7F, -this.b.headD - 0.026F, this.b.headW + 0.026F, this.b.headH * 0.9F, this.b.headD + 0.026F, Tailor.SIDES).all().white();
			}
		}

		return this.w.done();
	}

	private FigureModel prisoner() {
		this.body(this.pick(10, 3) == 1, 0.95F, 5);
		this.b.rest = this.one(36, 0, 2, 5);
		this.b.life = 0.7F;
		this.b.stoop += 5.0F;
		this.b.mood = -0.35F;
		int cloth = this.one(63, 0xB4884E, 0xA87848, 0x9A8458);
		this.w.trunk(PeopleTiles.OVERALL, PeopleTiles.BACK, cloth, 0.004F, 1.0F, -0.07F);
		this.arms(PeopleTiles.SLEEVE, cloth, 0.004F, this.one(39, 0, 1, 2), 0);
		this.w.legs(PeopleTiles.TROUSERS, cloth, 0.0F, this.pick(75, 2) == 0 ? 1.0F : 0.8F);

		if (this.pick(75, 2) == 0) {
			this.w.boots(PeopleTiles.SHOE, 0x4A4038, 0.004F, 0.0F);
		} else {
			this.w.bareLegs(0.7F, true);
		}

		switch (this.pick(76, 4)) {
			case 0 -> this.w.mantle(PeopleTiles.RAGGED, 0x7A746A, 0.03F, 0.3F, false);
			case 1 -> this.w.scarf(PeopleTiles.RAGGED, this.second, 0.0F, true);
			case 2 -> this.w.belt(0xB8A884, 0.014F, true);
			default -> {
				// Iron at one wrist, still.
				this.w.t.mid().on(Rig.FORE_R).tint(0x6A6E72).tile(PeopleTiles.METAL).box(-this.b.foreW * 1.12F, -this.b.fore + 0.06F, -this.b.foreW * 1.12F, this.b.foreW * 1.12F, -this.b.fore + 0.11F, this.b.foreW * 1.12F)
						.all().white();
			}
		}

		this.head(false);
		return this.w.done();
	}
}
