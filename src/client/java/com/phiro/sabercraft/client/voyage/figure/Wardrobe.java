package com.phiro.sabercraft.client.voyage.figure;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.figure.Tailor.Ring;

/**
 * Phase 34: bodies, faces, hair, clothes, hats, shoes and small things to dress a figure in, cut to
 * its {@link Build}. Every layer lies a little over the one below ({@code g}: how far off the body).
 */
final class Wardrobe {
	final Build b;
	final Tailor t;
	int skin = 0xD8A888;
	int hair = 0x4A3424;
	int eyes = 0x5A4630;
	/** What their skin is like (scales, plain). */
	int skinTile = PeopleTiles.SKIN;
	int earTile = PeopleTiles.SKIN_EAR;
	/** How far a skirt stands out before the hips, and how much more for every block down. */
	private float skirtOut;
	private float skirtFlare;
	/** How far down the forearm the sleeves reach, right and left (0 elbow, 1 wrist). */
	private final float[] sleeve = new float[2];
	/** The back of their hands. */
	int handTile = PeopleTiles.HAND;
	/** Something will be worn over the hair: it stays flat under it. */
	boolean covered;
	/** The colour of a face that is painted ready (0: their skin's). */
	int faceColour;
	/** Heights of the trunk, as shares of it (hips 0, neck 1). */
	private static final float[] CUTS = {1.0F, 0.7F, 0.4F, 0.1F, -0.07F};

	Wardrobe(Build b) {
		this.b = b;
		this.t = new Tailor(b);
	}

	Wardrobe colours(int skin, int hair, int eyes) {
		this.skin = skin;
		this.hair = hair;
		this.eyes = eyes;
		return this;
	}

	// --- The trunk -----------------------------------------------------------------------------------------

	private static float at(float f, float hip, float waist, float chest, float top) {
		if (f <= 0.1F) {
			return hip;
		} else if (f <= 0.4F) {
			return hip + (waist - hip) * (f - 0.1F) / 0.3F;
		} else if (f <= 0.7F) {
			return waist + (chest - waist) * (f - 0.4F) / 0.3F;
		}

		return chest + (top - chest) * Math.min(1.0F, (f - 0.7F) / 0.3F);
	}

	float width(float f) {
		return at(f, this.b.hipW, this.b.waistW, this.b.chestW, this.b.chestW * 0.95F);
	}

	float depth(float f) {
		return at(f, this.b.hipD, this.b.bellyD, this.b.chestD, this.b.chestD * 0.8F);
	}

	/** The back is flatter than the front. */
	float behind(float f) {
		return at(f, this.b.hipD, Math.min(this.b.bellyD, this.b.chestD), this.b.chestD, this.b.chestD * 0.86F);
	}

	private static int bone(float f) {
		return f > 0.55F ? Rig.CHEST : f > 0.2F ? Rig.BELLY : Rig.PELVIS;
	}

	private Ring ring(float f, float g, float shade) {
		int bone = bone(f);
		float w = this.width(f) + g;
		return Tailor.ring(bone, bone, -w, f * this.b.torso, -this.behind(f) - g, w, this.depth(f) + g, shade);
	}

	/** The trunk's outline from {@code top} down to {@code low} (shares), {@code g} off the body. */
	private Ring[] rings(float g, float top, float low) {
		java.util.List<Ring> list = new java.util.ArrayList<>();
		list.add(this.ring(top, g, 1.0F));

		for (float f : CUTS) {
			if (f < top - 0.02F && f > low + 0.02F) {
				list.add(this.ring(f, g, 1.0F));
			}
		}

		list.add(this.ring(low, g, 0.92F));
		return list.toArray(new Ring[0]);
	}

	/** A garment round the trunk: its front picture (neck to hips), its back, the sides from the front's edge. */
	Wardrobe trunk(int front, int back, int colour, float g, float top, float low) {
		Tailor t = this.t.solid().tint(colour);
		float v0 = Math.max(0.0F, 1.0F - top) / 1.07F;
		float v1 = Math.min(1.0F, (1.0F - low) / 1.07F);
		Ring[] fine = this.rings(g, top, low);
		Ring[] plain = {fine[0], fine[fine.length - 1]};

		for (int far = 0; far < 2; far++) {
			Ring[] rings = far == 0 ? fine : plain;

			if (far == 0) {
				t.mid();
			} else {
				t.far();
			}

			t.part(front, 0.0F, v0, 1.0F, v1).tube(Tailor.FRONT, rings);
			t.part(back, 0.0F, v0, 1.0F, v1).tube(Tailor.BACK, rings);
			t.part(front, 0.0F, v0, 0.16F, v1).tube(Tailor.LEFT | Tailor.RIGHT, rings);
		}

		if (top > 0.95F) {
			t.all().part(back, 0.1F, 0.02F, 0.9F, 0.2F).tube(Tailor.TOP, fine[0], fine[1]);
		}

		if (low < 0.0F) {
			t.near().part(back, 0.1F, 0.9F, 0.9F, 1.0F).tube(Tailor.BOTTOM, fine[fine.length - 2], fine[fine.length - 1]);
		}

		t.all();
		return this;
	}

	/** Another cloth over the back alone. */
	Wardrobe behind(int tile, int colour, float g) {
		Tailor t = this.t.solid().tint(colour).tile(tile);
		Ring[] fine = this.rings(g, 1.0F, -0.07F);
		t.mid().tube(Tailor.BACK, fine);
		t.far().tube(Tailor.BACK, fine[0], fine[fine.length - 1]);
		t.all();
		return this;
	}

	Wardrobe shirt(int front, int back, int colour) {
		return this.trunk(front, back, colour, 0.0F, 1.0F, -0.07F);
	}

	/** Something over the shirt that closes in front (a waistcoat, a jacket, a jersey), down to {@code low}. */
	Wardrobe over(int front, int back, int colour, float g, float low) {
		return this.trunk(front, back, colour, g, 1.0F + g / this.b.torso, low);
	}

	/** Cut-out things on the front (straps, a bib) and their back. */
	Wardrobe straps(int front, int colour, float g, boolean behind) {
		Tailor t = this.t.solid().tint(colour).mid();
		Ring[] rings = this.rings(g, 1.0F, -0.07F);
		t.tile(front).tube(Tailor.FRONT, rings);

		if (behind) {
			t.mirror(true).tube(Tailor.BACK, rings).mirror(false);
			t.part(front, 0.42F, 0.0F, 0.58F, 0.05F).tube(Tailor.TOP, rings[0], rings[1]);
		}

		t.all();
		return this;
	}

	/** A coat worn open: its back and sides whole, two front halves with a gap between, tails down to {@code length} (a share of the thigh, 0: none). */
	Wardrobe coat(int front, int back, int colour, int lining, float g, float gap, float length) {
		Tailor t = this.t.solid().tint(colour);
		Ring[] rings = this.rings(g, 1.0F + g / this.b.torso, length > 0.0F ? 0.02F : -0.07F);
		t.mid().tile(back).tube(Tailor.BACK, rings);
		t.part(front, 0.0F, 0.0F, 0.16F, 1.0F).tube(Tailor.LEFT | Tailor.RIGHT, rings);
		t.far().tile(back).tube(Tailor.BACK, rings[0], rings[rings.length - 1]);
		t.part(front, 0.0F, 0.0F, 0.16F, 1.0F).tube(Tailor.LEFT | Tailor.RIGHT, rings[0], rings[rings.length - 1]);

		for (int side = -1; side <= 1; side += 2) {
			Ring[] half = new Ring[rings.length];

			for (int i = 0; i < rings.length; i++) {
				Ring r = rings[i];
				// The gap is narrow at the neck, wide at the hem.
				float open = gap * (0.55F + 0.45F * i / (rings.length - 1));
				half[i] = side < 0 ? Tailor.ring(r.front(), r.back(), r.x0(), r.y(), r.z1() - 0.02F, -open, r.z1(), r.shade())
						: Tailor.ring(r.front(), r.back(), open, r.y(), r.z1() - 0.02F, r.x1(), r.z1(), r.shade());
			}

			float u = side < 0 ? 0.0F : 0.62F;
			t.mid().part(front, u, 0.0F, u + 0.38F, 1.0F).tube(Tailor.FRONT | (side < 0 ? Tailor.LEFT : Tailor.RIGHT), half);
			t.far().tube(Tailor.FRONT, half[0], half[half.length - 1]);
		}

		t.all().part(back, 0.1F, 0.02F, 0.9F, 0.2F).tube(Tailor.TOP, rings[0], rings[1]);

		if (length > 0.0F) {
			this.tails(front, back, colour, lining, g, gap, length);
		}

		return this;
	}

	/** A coat's tails: two flaps before the thighs, a back behind them; those that reach below the knees fall down from there. */
	Wardrobe tails(int front, int back, int colour, int lining, float g, float gap, float length) {
		Tailor t = this.t.solid().tint(colour).all();
		float w = this.b.hipW + g;
		float knee = this.b.leg * 0.47F;
		float zf = this.b.hipD + g;
		float zb = -this.b.hipD - g;
		float flare = 0.022F + 0.03F * length + (this.skirtOut > 0.0F ? 0.034F : 0.0F);
		// Down to the knees, and from there on: how far down, how far out, and which part of the cloth's picture.
		boolean lower = length > 1.02F;
		float[] y = lower ? new float[] {this.b.torso * 0.1F, -knee, -knee * length} : new float[] {this.b.torso * 0.1F, -knee * length};
		float[] out = lower ? new float[] {0.0F, flare / length, flare} : new float[] {0.0F, flare};
		float[] slit = lower ? new float[] {gap, gap + 0.012F / length, gap + 0.012F} : new float[] {gap, gap + 0.012F};
		int rows = y.length - 1;

		for (int row = 0; row < rows; row++) {
			float v0 = (y[0] - y[row]) / (y[0] - y[rows]);
			float v1 = (y[0] - y[row + 1]) / (y[0] - y[rows]);
			float light0 = 0.96F - 0.1F * v0;
			float light1 = 0.96F - 0.1F * v1;
			float y0 = y[row];
			float y1 = y[row + 1];
			float f0 = zf + out[row];
			float f1 = zf + out[row + 1];
			float b0 = zb - out[row];
			float b1 = zb - out[row + 1];
			int o = Rig.SKIRT_B;
			int u = row == 0 ? Rig.SKIRT_B : Rig.HEM_B;

			for (int side = -1; side <= 1; side += 2) {
				int flap = side < 0 ? Rig.FLAP_R : Rig.FLAP_L;
				int low = row == 0 ? flap : side < 0 ? Rig.TAIL_R : Rig.TAIL_L;
				float x0 = side * (w + out[row]);
				float x1 = side * (w + out[row + 1]);
				float in0 = side * slit[row];
				float in1 = side * slit[row + 1];
				t.all().part(front, side < 0 ? 0.0F : 0.62F, 0.4F + 0.6F * v0, side < 0 ? 0.38F : 1.0F, 0.4F + 0.6F * v1);

				// (Right to left as seen from the front.)
				if (side < 0) {
					t.quad(flap, x0, y0, f0, low, x1, y1, f1, low, in1, y1, f1, flap, in0, y0, f0, light0, light1);
				} else {
					t.quad(flap, in0, y0, f0, low, in1, y1, f1, low, x1, y1, f1, flap, x0, y0, f0, light0, light1);
				}

				t.part(back, 0.0F, 0.78F + 0.22F * v0, 0.3F, 0.78F + 0.22F * v1);

				if (side < 0) {
					t.quad(o, x0, y0, b0, u, x1, y1, b1, low, x1, y1, f1, flap, x0, y0, f0, light0 - 0.02F, light1 - 0.02F);
				} else {
					t.quad(flap, x0, y0, f0, low, x1, y1, f1, u, x1, y1, b1, o, x0, y0, b0, light0 - 0.02F, light1 - 0.02F);
				}

				// The lining, seen when the coat swings.
				t.near().tint(lining).cloth(PeopleTiles.LINEN);

				if (side < 0) {
					t.quad(flap, in0, y0, f0 - 0.004F, low, in1, y1, f1 - 0.004F, low, x1, y1, f1 - 0.004F, flap, x0, y0, f0 - 0.004F, 0.7F, 0.62F);
				} else {
					t.quad(flap, x0, y0, f0 - 0.004F, low, x1, y1, f1 - 0.004F, low, in1, y1, f1 - 0.004F, flap, in0, y0, f0 - 0.004F, 0.7F, 0.62F);
				}

				t.tint(colour);
			}

			float x0 = w + out[row];
			float x1 = w + out[row + 1];
			t.all().part(back, 0.0F, 0.78F + 0.22F * v0, 1.0F, 0.78F + 0.22F * v1);
			t.quad(o, x0, y0, b0, u, x1, y1, b1, u, -x1, y1, b1, o, -x0, y0, b0, light0, light1);
			t.near().tint(lining).cloth(PeopleTiles.LINEN);
			t.quad(o, -x0, y0, b0 + 0.004F, u, -x1, y1, b1 + 0.004F, u, x1, y1, b1 + 0.004F, o, x0, y0, b0 + 0.004F, 0.7F, 0.6F);
			t.tint(colour);
		}

		t.all();
		return this;
	}

	/** A skirt or a robe's lower part, down to {@code length} (1: the ankles), wider by {@code flare} at the hem. */
	Wardrobe skirt(int tile, int colour, float g, float length, float flare) {
		Tailor t = this.t.solid().tint(colour).all().tile(tile);
		float w = this.b.hipW + g;
		float zf = this.b.hipD + g;
		float zb = -this.b.hipD - g;
		float knee = this.b.leg * 0.47F;
		float low = this.b.leg * length;
		float top = this.b.torso * 0.12F;
		Ring a = Tailor.ring(Rig.PELVIS, Rig.PELVIS, -w, top, zb, w, zf, 1.0F);

		this.skirtOut = zf;
		this.skirtFlare = flare / low;

		if (low <= knee + 0.02F) {
			Ring c = Tailor.ring(Rig.SKIRT_F, Rig.SKIRT_B, -w - flare, -low, zb - flare, w + flare, zf + flare, 0.88F);
			t.tube(Tailor.SIDES, a, c);
			this.lining(a, c, colour);
		} else {
			float k = flare * knee / low;
			Ring m = Tailor.ring(Rig.SKIRT_F, Rig.SKIRT_B, -w - k, -knee, zb - k, w + k, zf + k, 0.95F);
			Ring c = Tailor.ring(Rig.HEM_F, Rig.HEM_B, -w - flare, -low, zb - flare, w + flare, zf + flare, 0.84F);
			t.tube(Tailor.SIDES, a, m, c);
			this.lining(m, c, colour);
		}

		return this;
	}

	/** The inside of a hem (seen from below or when it swings): the same ring from within. */
	private void lining(Ring a, Ring c, int colour) {
		Tailor t = this.t.near().tint(Tailor.shade(0xFF000000 | colour, 0.55F)).cloth(PeopleTiles.LINEN);
		float e = 0.006F;
		// (Seen from inside: the front's inner side faces back.)
		t.quad(a.front(), a.x1() - e, a.y(), a.z1() - e, c.front(), c.x1() - e, c.y(), c.z1() - e, c.front(), c.x0() + e, c.y(), c.z1() - e, a.front(), a.x0() + e,
				a.y(), a.z1() - e, 0.7F, 0.9F);
		t.quad(a.back(), a.x0() + e, a.y(), a.z0() + e, c.back(), c.x0() + e, c.y(), c.z0() + e, c.back(), c.x1() - e, c.y(), c.z0() + e, a.back(), a.x1() - e,
				a.y(), a.z0() + e, 0.7F, 0.9F);
		t.quad(a.back(), a.x1() - e, a.y(), a.z0() + e, c.back(), c.x1() - e, c.y(), c.z0() + e, c.front(), c.x1() - e, c.y(), c.z1() - e, a.front(), a.x1() - e,
				a.y(), a.z1() - e, 0.7F, 0.9F);
		t.quad(a.front(), a.x0() + e, a.y(), a.z1() - e, c.front(), c.x0() + e, c.y(), c.z1() - e, c.back(), c.x0() + e, c.y(), c.z0() + e, a.back(), a.x0() + e,
				a.y(), a.z0() + e, 0.7F, 0.9F);
		t.all();
	}

	private static boolean last(int i, int n) {
		return i == n - 1;
	}

	/** An apron before belly and thighs, close to the body, its edges drawn round the sides. */
	Wardrobe apron(int colour, float g, float top, float length) {
		Tailor t = this.t.solid().tint(colour).all();
		float y = -this.b.leg * 0.47F * length;
		float h = this.b.torso;
		boolean over = this.skirtOut > 0.0F;
		float seat = over ? 0.12F : 0.08F;
		float[] at = top > 0.5F ? new float[] {top, 0.4F, seat} : new float[] {top, seat};
		float v = 0.0F;

		for (int i = 0; i < at.length; i++) {
			// (Narrower on the chest.)
			float f = at[i];
			float w = this.width(f) * (f > 0.5F ? 0.72F : 0.96F);
			float z = last(i, at.length) && over ? Math.max(this.depth(f) + g, this.skirtOut + 0.014F) : this.depth(f) + g;
			float next = i + 1 < at.length ? at[i + 1] : 0.0F;
			boolean last = last(i, at.length);
			float w1 = last ? this.b.hipW * 1.06F : this.width(next) * 0.96F;
			float z1 = last ? Math.max(this.depth(0.08F) + g + 0.035F, this.skirtOut - y * this.skirtFlare + 0.018F)
					: over && last(i + 1, at.length) ? Math.max(this.depth(next) + g, this.skirtOut + 0.014F) : this.depth(next) + g;
			float y1 = last ? y : h * next;
			int p = bone(f);
			int q = last ? Rig.SKIRT_F : bone(next);
			float v1 = last ? 1.0F : v + 0.45F * (f - next) / (top - seat);
			t.part(PeopleTiles.APRON, 0.0F, v, 1.0F, v1);
			t.quad(p, -w, h * f, z, q, -w1, y1, z1, q, w1, y1, z1, p, w, h * f, z, 1.0F, last ? 0.9F : 1.0F);
			// Its sides go back round the hips.
			t.part(PeopleTiles.APRON, 0.0F, v, 0.12F, v1);
			float back = this.b.hipD * (last ? 0.2F : 0.4F);
			t.quad(p, w, h * f, z, q, w1, y1, z1, last ? Rig.SKIRT_F : q, w1 + 0.012F, y1, z1 - back - g, p, w + 0.012F, h * f, z - back - g, 0.94F, 0.84F);
			t.quad(p, -w - 0.012F, h * f, z - back - g, last ? Rig.SKIRT_F : q, -w1 - 0.012F, y1, z1 - back - g, q, -w1, y1, z1, p, -w, h * f, z, 0.94F, 0.84F);

			if (last) {
				t.near().tint(Tailor.shade(0xFF000000 | colour, 0.6F));
				t.quad(p, w, h * f, z - 0.004F, q, w1, y1, z1 - 0.004F, q, -w1, y1, z1 - 0.004F, p, -w, h * f, z - 0.004F, 1.0F, 0.9F);
				t.tint(colour);
			}

			v = v1;
		}

		if (top > 0.5F) {
			// The strap round the neck.
			t.near().cloth(PeopleTiles.LINEN).on(Rig.CHEST);

			for (int side = -1; side <= 1; side += 2) {
				float x = side * this.width(top) * 0.6F;
				t.box(x - 0.016F, h * top - 0.02F, this.depth(top) + g - 0.006F, x + 0.016F, h + g, this.depth(top) + g + 0.004F);
			}
		}

		// Its band and the knot behind.
		t.near().tint(colour).part(PeopleTiles.BELT, 0.45F, 0.54F, 1.0F, 1.0F);
		Ring a = this.ring(0.24F, g + 0.002F, 1.0F);
		Ring c = this.ring(0.17F, g + 0.002F, 1.0F);
		t.tube(Tailor.LEFT | Tailor.RIGHT | Tailor.BACK, a, c);
		t.on(Rig.PELVIS).cloth(PeopleTiles.LINEN).box(-0.05F, h * 0.13F, -this.b.hipD - g - 0.03F, 0.05F, h * 0.24F, -this.b.hipD - g);
		t.all();
		return this;
	}

	/** A belt; {@code sash}: a wound cloth instead. */
	Wardrobe belt(int colour, float g, boolean sash) {
		Tailor t = this.t.solid().tint(colour).mid();
		float up = sash ? 0.26F : 0.2F;
		Ring a = this.ring(up, g, 1.0F);
		Ring c = this.ring(sash ? 0.08F : 0.09F, g, 1.0F);
		float v = sash ? 0.53F : 0.02F;
		t.part(PeopleTiles.BELT, 0.0F, v, 1.0F, v + 0.45F).tube(Tailor.FRONT, a, c);
		t.part(PeopleTiles.BELT, 0.72F, v, 0.99F, v + 0.45F).tube(Tailor.LEFT | Tailor.RIGHT | Tailor.BACK, a, c);
		t.near().tube(Tailor.TOP | Tailor.BOTTOM, a, c);

		if (sash) {
			// Its end hangs down at the side.
			t.on(Rig.DANGLE).cloth(PeopleTiles.LINEN).sheet(this.b.hipW * 0.35F, -this.b.leg * 0.3F, this.b.hipW * 0.35F + 0.09F, this.b.torso * 0.15F, this.b.hipD + g + 0.012F,
					true, true);
		}

		t.all();
		return this;
	}

	/** Pouches at the belt: a bit for each place from the right hip round the back to the left one. */
	Wardrobe pouches(int colour, float g, int places) {
		Tailor t = this.t.solid().tint(colour).near().on(Rig.PELVIS).tile(PeopleTiles.POUCH);
		float y = this.b.torso * 0.13F;
		float w = this.b.hipW + g;
		float d = this.b.hipD + g;

		if ((places & 1) != 0) {
			t.box(-w - 0.05F, y - 0.12F, -0.06F, -w, y, 0.06F);
		}

		if ((places & 2) != 0) {
			t.box(-w * 0.75F, y - 0.1F, -d - 0.05F, -w * 0.2F, y, -d);
		}

		if ((places & 4) != 0) {
			t.box(w * 0.2F, y - 0.11F, -d - 0.045F, w * 0.72F, y, -d);
		}

		if ((places & 8) != 0) {
			t.box(w, y - 0.11F, -0.05F, w + 0.05F, y, 0.07F);
		}

		if ((places & 16) != 0) {
			t.box(-w * 0.85F, y - 0.09F, d, -w * 0.42F, y, d + 0.04F);
		}

		t.all();
		return this;
	}

	/** A bag at the left hip, its strap from the right shoulder. */
	Wardrobe satchel(int colour, float g) {
		Tailor t = this.t.solid().tint(colour).mid().on(Rig.DANGLE).tile(PeopleTiles.POUCH);
		float w = this.b.hipW + g;
		t.block(w - 0.01F, -0.22F, -0.13F, w + 0.075F, 0.02F, 0.12F, 0.008F, 0.012F, 0.0F, 0.0F, Tailor.ALL);
		t.near().tint(Tailor.shade(0xFF000000 | colour, 0.75F)).cloth(PeopleTiles.LEATHER);
		this.sash(g + 0.004F, 0.022F, true);
		t.all();
		return this;
	}

	/** A band across chest and back from one shoulder to the other hip, in the needle's cloth. */
	Wardrobe sash(float g, float half, boolean toLeft) {
		Tailor t = this.t;
		int s = toLeft ? 1 : -1;
		float x0 = -s * this.width(1.0F) * 0.62F;
		float x1 = s * this.width(0.1F) * 0.98F;
		float h = this.b.torso;
		float zc = this.depth(0.7F) + g;
		float zb = Math.max(this.b.hipD, this.b.bellyD) + g;

		for (int side = 0; side < 2; side++) {
			float z0 = side == 0 ? zc : -this.behind(0.7F) - g;
			float z1 = side == 0 ? zb : -this.b.hipD - g;
			float mx = (x0 + x1) * 0.5F;
			float a = half * 1.2F;

			if (side == 0 == s > 0) {
				t.quad(Rig.CHEST, x0 - a, h, z0, Rig.BELLY, mx - a, h * 0.52F, z0, Rig.BELLY, mx + a, h * 0.52F, z0, Rig.CHEST, x0 + a, h, z0, 1.0F, 1.0F);
				t.quad(Rig.BELLY, mx - a, h * 0.52F, z0, Rig.PELVIS, x1 - a, h * 0.06F, z1, Rig.PELVIS, x1 + a, h * 0.06F, z1, Rig.BELLY, mx + a, h * 0.52F, z0, 1.0F, 1.0F);
			} else {
				int f = side == 0 ? 1 : -1;
				t.quad(Rig.CHEST, x0 - f * a, h, z0, Rig.BELLY, mx - f * a, h * 0.52F, z0, Rig.BELLY, mx + f * a, h * 0.52F, z0, Rig.CHEST, x0 + f * a, h, z0, 1.0F, 1.0F);
				t.quad(Rig.BELLY, mx - f * a, h * 0.52F, z0, Rig.PELVIS, x1 - f * a, h * 0.06F, z1, Rig.PELVIS, x1 + f * a, h * 0.06F, z1, Rig.BELLY, mx + f * a, h * 0.52F, z0,
						1.0F, 1.0F);
			}
		}

		return this;
	}

	// --- Arms and legs ---------------------------------------------------------------------------------------

	/** A sleeve down to {@code to} of the arm (1: the wrist, 0.5: rolled up at the elbow, 0.3: short). */
	Wardrobe sleeve(int side, int tile, int colour, float g, float to) {
		Tailor t = this.t.solid().tint(colour).all().mirror(side > 0);
		int k = side < 0 ? 0 : Rig.ARM;
		float a = this.b.armW + g;
		float f = this.b.foreW + g;
		Ring top = Tailor.ring(Rig.UPPER_R + k, 0.064F + g, a, -a, a);
		float wrist = this.b.fore - 0.055F;

		if (to <= 0.45F) {
			t.part(tile, 0.0F, 0.0F, 1.0F, to).tube(Tailor.SIDES | Tailor.TOP | Tailor.BOTTOM, top, Tailor.ring(Rig.UPPER_R + k, -this.b.upper * to * 2.0F, a * 1.02F, -a * 1.02F, a * 1.02F));
		} else {
			Ring elbow = Tailor.ring(Rig.ELBOW_R + k, 0.0F, (a + f) * 0.5F, -(a + f) * 0.5F, (a + f) * 0.5F);
			float end = Math.max(0.03F, (to - 0.5F) * 2.0F * wrist);
			this.sleeve[side < 0 ? 0 : 1] = end / wrist;
			float e = f * (to > 0.9F ? 0.94F : 1.05F);
			t.part(tile, 0.0F, 0.0F, 1.0F, to).tube(Tailor.SIDES | Tailor.TOP, top, elbow, Tailor.ring(Rig.FORE_R + k, -end, e, -e, e));
			t.near().part(tile, 0.0F, 0.85F, 1.0F, 1.0F).on(Rig.FORE_R + k).box(-e, -end, -e, e, -end + 0.01F, e, Tailor.BOTTOM);
		}

		t.all().mirror(false);
		return this;
	}

	Wardrobe sleeves(int tile, int colour, float g, float to) {
		return this.sleeve(-1, tile, colour, g, to).sleeve(1, tile, colour, g, to);
	}

	/** A turned-up cuff at that place of the forearm (0 elbow, 1 wrist). */
	Wardrobe cuffs(int colour, float g, float from, float to) {
		return this.cuff(-1, colour, g, from, to).cuff(1, colour, g, from, to);
	}

	Wardrobe cuff(int side, int colour, float g, float from, float to) {
		Tailor t = this.t.solid().tint(colour).near().cloth(PeopleTiles.LINEN);
		float wrist = this.b.fore - 0.055F;
		float f = this.b.foreW + g;
		// (Never as long as the sleeve beneath: both ends would lie in one plane there and flicker. It is turned up over the end.)
		float low = Math.abs(to - this.sleeve[side < 0 ? 0 : 1]) < 0.06F ? this.sleeve[side < 0 ? 0 : 1] + 0.06F : to;
		t.on(Rig.FORE_R + (side < 0 ? 0 : Rig.ARM)).box(-f, -wrist * low, -f, f, -wrist * from, f);
		t.all();
		return this;
	}

	/** A bare arm from {@code from} down (0 the shoulder, 0.5 the elbow). */
	Wardrobe bareArm(int side, float from) {
		return this.arm(side, this.skinTile, this.skin, from);
	}

	/** An arm of its own cloth, metal or skin as slim as a bare one. */
	Wardrobe arm(int side, int tile, int colour, float from) {
		Tailor t = this.t.solid().tint(colour).all();
		int k = side < 0 ? 0 : Rig.ARM;
		float a = this.b.armW * 0.9F;
		float f = this.b.foreW * 0.88F;
		float wrist = this.b.fore - 0.05F;
		Ring elbow = Tailor.ring(Rig.ELBOW_R + k, 0.0F, (a + f) * 0.5F, -(a + f) * 0.5F, (a + f) * 0.5F);
		Ring low = Tailor.ring(Rig.FORE_R + k, -wrist, f * 0.86F, -f * 0.86F, f * 0.86F);

		if (from < 0.5F) {
			t.tile(tile).tube(Tailor.SIDES | (from <= 0.0F ? Tailor.TOP : 0), Tailor.ring(Rig.UPPER_R + k, from <= 0.0F ? 0.055F : -this.b.upper * from * 2.0F, a, -a, a), elbow, low);
		} else {
			t.tile(tile).tube(Tailor.SIDES, elbow, low);
		}

		return this;
	}

	/** The hands: bare (0) or gloved in that colour. */
	Wardrobe hands(int glove) {
		return this.hand(-1, glove).hand(1, glove);
	}

	Wardrobe hand(int side, int glove) {
		int palm = side < 0 ? Rig.PALM_R : Rig.PALM_L;
		Tailor t = this.t.solid().all().on(palm);
		int tile = glove == 0 ? this.handTile : PeopleTiles.GLOVE;
		t.tint(glove == 0 ? this.skin : glove);
		float w = this.b.handW;
		float x = w * 0.74F;
		// The fist: closed fingers; far off a plain block.
		t.when(side < 0 ? FigureModel.FIST_R : FigureModel.FIST_L);
		int first = t.quads();
		t.tile(tile).box(-x, -w, -w * 0.95F, x, w, w * 0.82F, Tailor.ALL & ~Tailor.BACK);
		t.near().part(tile, 0.0F, 0.0F, 0.25F, 1.0F).box(side * -x * 0.4F, w, -w * 0.6F, side * x * -1.15F, w * 1.3F, w * 0.55F);
		// Stretched out: flat, longer, the thumb aside.
		t.all().when(side < 0 ? FigureModel.OPEN_R : FigureModel.OPEN_L);
		t.tile(tile).box(-x * 0.55F, -w * 0.95F, -w * 0.95F, x * 0.55F, w * 0.95F, w * 1.55F, Tailor.ALL & ~Tailor.BACK);
		t.near().part(tile, 0.0F, 0.0F, 0.25F, 1.0F).box(-x * 0.45F, w * 0.8F, -w * 0.5F, x * 0.45F, w * 1.45F, w * 0.7F);
		t.all().when(FigureModel.ALWAYS);

		if (glove != 0) {
			// The cuff over the sleeve.
			float f = this.b.foreW * 1.12F;
			float y = this.b.fore - 0.06F;
			t.mid().part(tile, 0.0F, 0.0F, 1.0F, 0.14F).on(side < 0 ? Rig.FORE_R : Rig.FORE_L).box(-f, -y, -f, f, -y + 0.05F, f);
			t.all();
		}

		return first < 0 ? this : this;
	}

	/** A trouser leg down to {@code to} (1: the ankle). */
	Wardrobe leg(int side, int tile, int colour, float g, float to) {
		Tailor t = this.t.solid().tint(colour).all().mirror(side > 0);
		int k = side < 0 ? 0 : Rig.LEG;
		float half = (this.b.leg - Build.ANKLE * this.b.footL / 0.24F) * 0.5F;
		float a = this.b.thighW + g;
		float s = this.b.shinW + g;
		Ring top = Tailor.ring(Rig.THIGH_R + k, Rig.THIGH_R + k, -a, 0.03F, -a, a, a, 0.86F);
		Ring knee = Tailor.ring(Rig.KNEE_R + k, 0.0F, (a + s) * 0.5F, -(a + s) * 0.5F, (a + s) * 0.5F);

		if (to <= 0.5F) {
			float w = a * 1.03F;
			t.part(tile, 0.0F, 0.0F, 1.0F, to).tube(Tailor.SIDES | Tailor.BOTTOM, top, Tailor.ring(Rig.THIGH_R + k, -half * to * 2.0F, w, -w, w));
		} else {
			float low = half * (to - 0.5F) * 2.0F;
			t.part(tile, 0.0F, 0.0F, 1.0F, to).tube(Tailor.SIDES | Tailor.BOTTOM, top, knee, Tailor.ring(Rig.SHIN_R + k, -low, s * 0.96F, -s * 0.96F, s * 0.96F));
		}

		t.mirror(false);
		return this;
	}

	Wardrobe legs(int tile, int colour, float g, float to) {
		return this.leg(-1, tile, colour, g, to).leg(1, tile, colour, g, to);
	}

	/** Bare shins (and feet if {@code feet}). */
	Wardrobe bareLegs(float from, boolean feet) {
		Tailor t = this.t.solid().tint(this.skin).all().tile(this.skinTile);
		float half = (this.b.leg - Build.ANKLE * this.b.footL / 0.24F) * 0.5F;
		float s = this.b.shinW * 0.86F;

		for (int k = 0; k <= Rig.LEG; k += Rig.LEG) {
			t.on(Rig.SHIN_R + k);

			if (from <= 0.5F) {
				t.tube(Tailor.SIDES, Tailor.ring(Rig.KNEE_R + k, 0.0F, s * 1.05F, -s * 1.05F, s * 1.05F), Tailor.ring(Rig.SHIN_R + k, -half, s * 0.85F, -s * 0.85F, s * 0.85F));
			} else {
				t.box(-s, -half, -s, s, -half * (from - 0.5F) * 2.0F, s, Tailor.SIDES);
			}

			if (feet) {
				float w = this.b.footW * 0.86F;
				float l = this.b.footL;
				t.on(Rig.FOOT_R + k).tint(this.skin).block(-w, -Build.ANKLE * l / 0.24F, -l * 0.24F, w, 0.0F, l * 0.66F, 0.008F, 0.02F, 0.0F, 0.0F, Tailor.ALL);
			}
		}

		return this;
	}

	/** Boots or shoes: the shaft {@code high} up the shin (0: shoes), the sole darker. */
	Wardrobe boots(int shaft, int colour, float g, float high) {
		return this.boots(shaft, colour, g, high, 0);
	}

	/** {@code from} {@link Rig#LEG}: only the left one; the right foot has nothing but a grey sock. */
	Wardrobe boots(int shaft, int colour, float g, float high, int from) {
		if (from > 0) {
			float foot = this.b.footL * 0.86F;
			this.t.solid().all().mirror(false).on(Rig.FOOT_R).tint(0xB4B0A4).tile(PeopleTiles.WOOL).block(-this.b.footW * 0.9F, -Build.ANKLE * this.b.footL / 0.24F, -this.b.shinW * 0.96F, this.b.footW * 0.9F, 0.03F,
					foot - this.b.shinW, 0.01F, 0.0F, 0.0F, 0.03F, Tailor.ALL);
			this.t.on(Rig.SHIN_R).block(-this.b.shinW * 1.02F, -this.b.leg * 0.44F, -this.b.shinW * 1.02F, this.b.shinW * 1.02F, -this.b.leg * 0.24F, this.b.shinW * 1.02F, 0.0F, 0.0F, 0.0F, 0.0F, Tailor.SIDES);
		}

		Tailor t = this.t.solid().all();
		float l = this.b.footL;
		float ankle = Build.ANKLE * l / 0.24F;
		float half = (this.b.leg - ankle) * 0.5F;
		float s = this.b.shinW + g;
		float w = this.b.footW + g * 0.5F;

		for (int k = from; k <= Rig.LEG; k += Rig.LEG) {
			t.tint(colour).mirror(k != 0);

			if (high > 0.0F) {
				float up = -half * (1.0F - high);
				t.all().tile(shaft).tube(Tailor.SIDES | Tailor.TOP, Tailor.ring(Rig.SHIN_R + k, up, s * 1.04F, -s * 1.04F, s * 1.04F),
						Tailor.ring(Rig.SHIN_R + k, -half - 0.01F, s * 0.94F, -s * 0.94F, s * 0.96F));
			}

			t.on(Rig.FOOT_R + k).all();
			float heel = -s * 1.02F;
			float toe = l + heel;
			t.part(PeopleTiles.SHOE, 0.0F, 0.0F, 1.0F, 0.9F);
			t.block(-w, -ankle + 0.018F, heel, w, 0.022F, toe, 0.012F, 0.0F, 0.0F, 0.0F, Tailor.LEFT | Tailor.RIGHT | Tailor.BACK);
			// The front falls away to the toes.
			t.quad(Rig.FOOT_R + k, -w + 0.012F, 0.022F, s * 0.7F, Rig.FOOT_R + k, -w + 0.012F, -ankle * 0.25F, toe - 0.03F, Rig.FOOT_R + k, w - 0.012F, -ankle * 0.25F, toe - 0.03F,
					Rig.FOOT_R + k, w - 0.012F, 0.022F, s * 0.7F, 1.06F, 1.0F);
			t.quad(Rig.FOOT_R + k, -w + 0.012F, -ankle * 0.25F, toe - 0.03F, Rig.FOOT_R + k, -w, -ankle + 0.018F, toe, Rig.FOOT_R + k, w, -ankle + 0.018F, toe, Rig.FOOT_R + k,
					w - 0.012F, -ankle * 0.25F, toe - 0.03F, 0.96F, 0.8F);
			t.tint(Tailor.shade(0xFF000000 | colour, 0.42F)).mid().plain();
			t.box(-w - 0.004F, -ankle, heel - 0.004F, w + 0.004F, -ankle + 0.02F, toe + 0.005F);
		}

		t.mirror(false).all();
		return this;
	}

	/** Something flat strapped before the knees or the shins (pads). */
	Wardrobe kneePads(int tile, int colour) {
		Tailor t = this.t.solid().tint(colour).near().tile(tile);
		float s = (this.b.thighW + this.b.shinW) * 0.5F;

		for (int k = 0; k <= Rig.LEG; k += Rig.LEG) {
			t.on(Rig.KNEE_R + k).block(-s * 0.9F, -0.075F, s * 0.7F, s * 0.9F, 0.075F, s + 0.045F, 0.012F, 0.0F, 0.012F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		}

		t.all();
		return this;
	}

	/** A pad on a shoulder. */
	Wardrobe pad(int side, int tile, int colour, float g, float drop) {
		Tailor t = this.t.solid().tint(colour).mid().tile(tile).on(side < 0 ? Rig.PAD_R : Rig.PAD_L);
		float a = this.b.armW + g;
		float in = -a * 0.75F;
		float out = a * 1.16F;
		t.block(side < 0 ? -out : in, -drop, -a * 1.08F, side < 0 ? -in : out, 0.07F + g, a * 1.08F, 0.018F, 0.018F, 0.0F, 0.0F, Tailor.ALL);
		t.all();
		return this;
	}

	// --- The head ----------------------------------------------------------------------------------------------

	/** The head, its face, ears, nose, eyes ({@code eye}: the cell of the eyes' sheet), brows and mouth (their cells). */
	Wardrobe head(int face, int eye, int brow, int mouth, float nose) {
		Tailor t = this.t.solid().on(Rig.HEAD).tint(this.skin);
		float w = this.b.headW;
		float d = this.b.headD;
		float h = this.b.headH;
		// Near: the jaw a little narrower than the skull.
		Ring top = Tailor.ring(Rig.HEAD, h, w, -d, d);
		Ring mid = Tailor.ring(Rig.HEAD, h * 0.3F, w, -d, d);
		Ring low = Tailor.ring(Rig.HEAD, 0.0F, w * 0.93F, -d * 0.93F, d * 0.95F);
		t.mid().tint(this.faceColour != 0 ? this.faceColour : this.skin).tile(face).tube(Tailor.FRONT, top, mid, low);
		t.tint(this.skin);
		t.tile(this.earTile).tube(Tailor.LEFT, top, mid, low);
		t.mirror(true).tube(Tailor.RIGHT, top, mid, low).mirror(false);
		t.tile(this.skinTile).tube(Tailor.BACK | Tailor.TOP | Tailor.BOTTOM, top, mid, low);
		t.far().tint(this.faceColour != 0 ? this.faceColour : this.skin).tile(face).box(-w, 0.0F, -d, w, h, d, Tailor.FRONT);
		t.tint(this.skin).tile(PeopleTiles.SKIN).box(-w, 0.0F, -d, w, h, d, Tailor.ALL & ~Tailor.FRONT);

		// The neck.
		t.mid().on(Rig.CHEST).tint(Tailor.shade(0xFF000000 | this.skin, 0.82F)).box(-w * 0.52F, this.b.torso - 0.01F, -d * 0.62F, w * 0.52F, this.b.torso + this.b.neck + 0.03F, d * 0.5F,
				Tailor.SIDES);
		t.on(Rig.HEAD);

		if (nose > 0.0F) {
			t.near().tint(Tailor.shade(0xFF000000 | this.skin, 1.03F)).tile(PeopleTiles.SKIN);
			float n = w * 0.17F * nose;
			t.block(-n, h * 0.35F, d - 0.004F, n, h * 0.55F, d + w * 0.11F * nose, n * 0.3F, 0.0F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		}

		if (eye >= 0) {
			this.eyesAt(eye, 0.42F, 0.5F, 0.25F);
		}

		if (brow >= 0) {
			for (int side = -1; side <= 1; side += 2) {
				float hw = w * 0.25F;
				float hh = h * 0.125F;
				t.mid().tint(Tailor.shade(0xFF000000 | this.hair, 0.8F)).mirror(side < 0).cell(PeopleTiles.MOUTHS, brow, 0).on(side < 0 ? Rig.BROW_R : Rig.BROW_L);
				t.sheet(-hw, -hh, hw, hh, d + 0.009F, true, false);
			}

			t.mirror(false);
		}

		if (mouth >= 0) {
			this.mouthAt(mouth);
		}

		t.all().when(FigureModel.ALWAYS).on(Rig.HEAD);
		return this;
	}

	/** Eyes {@code x} aside (of half the head's width), {@code y} up (of its height), {@code size} of its height. */
	Wardrobe eyesAt(int eye, float x, float y, float size) {
		Tailor t = this.t.solid();
		float w = this.b.headW;
		float d = this.b.headD;
		float h = this.b.headH;
		float hw = w * size;
		float hh = h * size * 0.5F;

		for (int side = -1; side <= 1; side += 2) {
			float cx = side * w * x;
			float cy = h * y + hh * 0.25F;
			t.mid().white().mirror(side < 0).cell(PeopleTiles.EYES, eye % 4, eye / 4).on(Rig.HEAD).sheet(cx - hw, cy - hh, cx + hw, cy + hh, d + 0.003F, true, false);

			if (eye != 4 && eye != 5) {
				// The iris wanders with what they look at.
				float ih = hh * (eye == 2 ? 1.06F : 0.96F);
				t.near().tint(this.eyes).cell(PeopleTiles.EYES, eye == 7 ? 1 : 0, 2).on(Rig.EYES).mirror(false);
				float drop = -hh * 0.06F;
				t.sheet(cx - hw * 0.94F, cy - ih + drop, cx + hw * 0.94F, cy + ih + drop, d + 0.0045F, true, false);
			}

			// The lid, down for a moment now and then.
			t.near().when(FigureModel.LIDS).tint(this.skin).cell(PeopleTiles.EYES, 2, 2).on(Rig.LIDS);
			t.sheet(cx - hw * 0.94F, cy - hh * 0.5F, cx + hw * 0.94F, cy + hh * 0.7F, d + 0.0062F, true, false);
			t.when(FigureModel.ALWAYS);
		}

		t.mirror(false).all().on(Rig.HEAD);
		return this;
	}

	private void mouthAt(int mouth) {
		Tailor t = this.t.solid();
		float w = this.b.headW;
		float d = this.b.headD;
		float h = this.b.headH;
		float hw = w * 0.25F;
		float hh = h * 0.125F;
		float y = h * 0.235F;
		// Shut, the corners moved by a smile; open while they speak.
		t.mid().white().cell(PeopleTiles.MOUTHS, mouth, 1).when(FigureModel.SILENT).on(Rig.MOUTH);
		t.sheet(-hw, y - hh, hw, y + hh, d + 0.003F, true, false);
		t.near().tint(Tailor.shade(0xFF8C4A40, 1.0F)).plain().on(Rig.SMILE);
		float p = w / 32.0F;
		y += hh * 0.17F;
		t.sheet(-hw * 0.86F - p, y - p * 0.4F, -hw * 0.86F + p, y + p * 0.9F, d + 0.0042F, true, false);
		t.sheet(hw * 0.86F - p, y - p * 0.4F, hw * 0.86F + p, y + p * 0.9F, d + 0.0042F, true, false);
		y -= hh * 0.17F;
		t.near().white().cell(PeopleTiles.MOUTHS, 0, 2).when(FigureModel.SPEAKS).on(Rig.MOUTH);
		t.sheet(-hw * 0.86F, y - hh * 1.05F, hw * 0.86F, y + hh * 0.95F, d + 0.0046F, true, false);
		t.when(FigureModel.ALWAYS).all();
	}

	// --- Hair ----------------------------------------------------------------------------------------------------

	/** Something will be worn over the hair: see {@link #covered}. */
	Wardrobe under() {
		this.covered = true;
		return this;
	}

	/** The names of the hair cuts {@link #hair} knows. */
	static final int CROP = 0;
	static final int PART = 1;
	static final int MESSY = 2;
	static final int BOB = 3;
	static final int LONG = 4;
	static final int TAIL = 5;
	static final int BUN = 6;
	static final int BRAID = 7;
	static final int CURLS = 8;
	static final int LOCKS = 9;
	static final int TOPKNOT = 10;
	static final int CROWN = 11;
	static final int CREST = 12;
	static final int SWEPT = 13;
	static final int TWO_BRAIDS = 14;
	static final int WAVES = 15;
	static final int BALD = 16;

	/** Hair over the skull: how thick on top and at the sides, how far down at the sides, behind, in front (shares of the head's height), its tile. */
	private void scalp(int tile, float up, float g, float sides, float back, float front, float cheek) {
		Tailor t = this.t.solid().tint(this.hair).all().on(Rig.HEAD).cloth(tile, 0.42F);
		float w = this.b.headW;
		float d = this.b.headD;
		float h = this.b.headH;

		if (this.covered) {
			// Only what shows below a hat's rim.
			t.box(-w - g, h * Math.max(front, 0.8F), d * 0.55F, w + g, h * 0.86F, d + g, Tailor.ALL & ~Tailor.BACK & ~Tailor.TOP);
			t.box(-w - g, h * back, -d - g, w + g, h * 0.86F, -d * 0.45F, Tailor.ALL & ~Tailor.TOP);

			for (int side = -1; side <= 1; side += 2) {
				t.box(side * (w - 0.004F), h * Math.min(sides, 0.72F), -d * 0.45F, side * (w + g), h * 0.86F, d * cheek, (side < 0 ? Tailor.RIGHT : Tailor.LEFT) | Tailor.FRONT | Tailor.BOTTOM);
			}

			return;
		}

		// The top and what falls over the brow; the back; the sides before the ears as far as the cheek.
		t.block(-w - g, h * front, d * 0.55F - g, w + g, h + up, d + g, g * 0.4F, g * 0.4F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		t.block(-w - g, h * 0.72F, -d - g, w + g, h + up, d * 0.55F, g * 0.4F, 0.0F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.FRONT);
		t.box(-w - g, h * back, -d - g, w + g, h * 0.72F, -d * 0.45F, Tailor.ALL & ~Tailor.TOP);

		if (sides < 0.72F) {
			for (int side = -1; side <= 1; side += 2) {
				float a = side * (w - 0.004F);
				float c = side * (w + g);
				t.box(a, h * sides, -d * 0.45F, c, h * 0.72F, d * cheek, (side < 0 ? Tailor.RIGHT : Tailor.LEFT) | Tailor.FRONT | Tailor.BOTTOM);
			}
		}
	}

	/** A lock of hair: a small slanted block at a place of the head. */
	private void tuft(float x, float y, float z, float half, float high, float pitch, float roll) {
		if (this.covered) {
			return;
		}

		int from = this.t.quads();
		this.t.block(x - half, y, z - half, x + half, y + high, z + half, half * 0.45F, half * 0.45F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BOTTOM);
		this.t.turn(from, 0, pitch, x, y, z).turn(from, 2, roll, x, y, z);
	}

	Wardrobe hair(int cut) {
		Tailor t = this.t;
		float w = this.b.headW;
		float d = this.b.headD;
		float h = this.b.headH;
		int plain = PeopleTiles.HAIR;

		switch (cut) {
			case CROP -> this.scalp(PeopleTiles.HAIR_CROP, 0.018F, 0.01F, 0.52F, 0.28F, 0.86F, 0.25F);
			case PART -> {
				this.scalp(plain, 0.03F, 0.014F, 0.5F, 0.22F, 0.84F, 0.3F);

				if (this.covered) {
					break;
				}

				t.near();
				// Combed over to one side.
				t.block(-w - 0.016F, h * 0.8F, d * 0.2F, w * 0.35F, h + 0.045F, d + 0.024F, 0.01F, 0.01F, 0.0F, 0.0F, Tailor.ALL);
			}
			case MESSY -> {
				this.scalp(plain, 0.026F, 0.016F, 0.46F, 0.16F, 0.82F, 0.35F);
				t.mid();
				this.tuft(-w * 0.6F, h, d * 0.55F, 0.05F, 0.07F, 28.0F, 14.0F);
				this.tuft(w * 0.15F, h, d * 0.7F, 0.055F, 0.075F, 38.0F, -10.0F);
				this.tuft(w * 0.65F, h, d * 0.1F, 0.05F, 0.08F, 6.0F, -26.0F);
				t.near();
				this.tuft(-w * 0.35F, h, -d * 0.2F, 0.055F, 0.085F, -14.0F, 18.0F);
				this.tuft(w * 0.2F, h, -d * 0.65F, 0.055F, 0.08F, -34.0F, -8.0F);
				t.tile(PeopleTiles.HAIR_FRINGE).sheet(-w * 1.02F, h * 0.66F, w * 0.7F, h * (this.covered ? 0.86F : 0.97F), d + 0.02F, true, false);
			}
			case BOB -> {
				this.scalp(plain, 0.024F, 0.022F, 0.14F, 0.06F, 0.74F, 0.72F);
				t.near().tile(PeopleTiles.HAIR_FRINGE).sheet(-w * 1.05F, h * 0.655F, w * 1.05F, h * (this.covered ? 0.86F : 0.95F), d + 0.025F, true, false);
			}
			case LONG, WAVES -> {
				int tile = cut == WAVES ? PeopleTiles.HAIR_WAVY : plain;
				this.scalp(tile, 0.022F, 0.018F, 0.05F, 0.0F, 0.84F, 0.5F);
				this.mane(tile, w * 1.04F, 0.05F, 1.15F);
			}
			case TAIL -> {
				this.scalp(plain, 0.018F, 0.012F, 0.5F, 0.3F, 0.86F, 0.2F);
				t.all().on(Rig.HAIR1).cloth(plain);
				t.box(-0.055F, h * 0.42F, -d - 0.09F, 0.055F, h * 0.66F, -d - 0.005F);
				t.box(-0.045F, h * -0.12F, -d - 0.085F, 0.045F, h * 0.45F, -d - 0.015F, Tailor.SIDES);
				t.on(Rig.HAIR2).block(-0.045F, h * -0.62F, -d - 0.085F, 0.045F, h * -0.1F, -d - 0.015F, 0.0F, 0.0F, 0.022F, 0.02F, Tailor.ALL);
				t.near().tint(0x7A4A34).plain().on(Rig.HAIR1).box(-0.06F, h * 0.44F, -d - 0.095F, 0.06F, h * 0.5F, -d - 0.002F);
			}
			case BUN -> {
				this.scalp(plain, 0.02F, 0.012F, 0.5F, 0.3F, 0.86F, 0.25F);
				t.mid().tint(this.hair).cloth(PeopleTiles.HAIR_BRAID, 0.3F).on(Rig.HEAD).block(-0.085F, h * 0.62F, -d - 0.13F, 0.085F, h * 1.0F, -d + 0.01F, 0.02F, 0.02F, 0.02F, 0.02F,
						Tailor.ALL);
				t.near().tint(0x9A7A4A).plain().bar(-0.13F, h * 0.72F, -d - 0.09F, 0.13F, h * 0.93F, -d - 0.05F, 0.008F);
			}
			case BRAID -> {
				this.scalp(plain, 0.018F, 0.012F, 0.42F, 0.24F, 0.86F, 0.3F);
				t.mid().tile(PeopleTiles.HAIR_BRAID).on(Rig.HAIR1).block(-0.05F, h * -0.14F, -d - 0.075F, 0.05F, h * 0.5F, -d + 0.02F, 0.0F, 0.0F, 0.003F, 0.0F, Tailor.ALL);
				t.on(Rig.HAIR2).block(-0.047F, h * -0.85F, -d - 0.072F, 0.047F, h * -0.12F, -d + 0.0F, 0.0F, 0.0F, 0.015F, 0.015F, Tailor.ALL);
				t.near().tint(0xB08A4A).plain().box(-0.04F, h * -0.82F, -d - 0.066F, 0.04F, h * -0.74F, -d - 0.004F);
			}
			case CURLS -> {
				this.scalp(PeopleTiles.HAIR_CURLS, 0.03F, 0.026F, 0.4F, 0.14F, 0.82F, 0.3F);

				if (this.covered) {
					break;
				}

				// A cloud: a rounder cap over the first, puffs at the sides, behind and over the brow.
				t.mid().tint(this.hair).cloth(PeopleTiles.HAIR_CURLS, 0.42F).on(Rig.HEAD);
				t.block(-w - 0.03F, h * 0.86F, -d - 0.03F, w + 0.03F, h + 0.1F, d + 0.02F, 0.085F, 0.085F, -0.012F, -0.012F, Tailor.SIDES | Tailor.TOP);
				t.block(-w * 0.8F, h * 0.3F, -d - 0.09F, w * 0.8F, h * 1.0F, -d, 0.05F, 0.03F, 0.05F, 0.03F, Tailor.ALL);

				for (int side = -1; side <= 1; side += 2) {
					t.block(side * w * 0.96F - 0.0F, h * 0.42F, -d * 0.86F, side * (w + 0.07F), h * 0.98F, d * 0.42F, 0.0F, 0.06F, 0.0F, 0.05F, Tailor.ALL);
				}

				t.near();
				this.tuft(-w * 0.55F, h * 0.9F, d * 0.86F, 0.07F, 0.085F, 48.0F, 14.0F);
				this.tuft(w * 0.1F, h * 0.92F, d * 0.9F, 0.075F, 0.085F, 52.0F, -4.0F);
				this.tuft(w * 0.68F, h * 0.89F, d * 0.84F, 0.065F, 0.08F, 48.0F, -18.0F);
				this.tuft(-w * 0.3F, h + 0.05F, -d * 0.2F, 0.08F, 0.07F, -12.0F, 10.0F);
				this.tuft(w * 0.4F, h + 0.05F, d * 0.1F, 0.075F, 0.07F, 14.0F, -12.0F);
			}
			case LOCKS -> {
				this.scalp(PeopleTiles.HAIR_LOCKS, 0.03F, 0.02F, 0.3F, 0.1F, 0.84F, 0.2F);
				this.mane(PeopleTiles.HAIR_LOCKS, w * 0.98F, 0.07F, 0.95F);
				t.near().tint(this.hair).tile(PeopleTiles.HAIR_LOCKS).on(Rig.HEAD);

				for (int side = -1; side <= 1; side += 2) {
					t.box(side * (w + 0.002F), h * -0.12F, d * 0.0F, side * (w + 0.05F), h * 0.75F, d * 0.4F);
				}
			}
			case TOPKNOT -> {
				this.scalp(PeopleTiles.HAIR_CROP, 0.008F, 0.005F, 0.55F, 0.3F, 0.9F, 0.2F);
				t.mid().cloth(plain).block(-0.05F, h, -d * 0.55F - 0.05F, 0.05F, h + 0.11F, -d * 0.55F + 0.05F, 0.012F, 0.012F, 0.012F, 0.012F, Tailor.ALL);
				t.near().tint(0x8A3A2A).plain().box(-0.045F, h, -d * 0.55F - 0.045F, 0.045F, h + 0.03F, -d * 0.55F + 0.045F);
			}
			case CROWN -> {
				// Bald on top, a ring of hair round the back.
				t.solid().tint(this.hair).all().on(Rig.HEAD).cloth(PeopleTiles.HAIR_CROP, 0.42F);
				t.box(-w - 0.014F, h * 0.2F, -d - 0.014F, w + 0.014F, h * 0.68F, -d * 0.35F, Tailor.ALL);

				for (int side = -1; side <= 1; side += 2) {
					t.box(side * (w - 0.004F), h * 0.5F, -d * 0.35F, side * (w + 0.014F), h * 0.68F, d * 0.2F);
				}
			}
			case CREST -> {
				if (!this.covered) {
					t.solid().tint(this.hair).all().on(Rig.HEAD).cloth(plain, 0.4F);
					t.block(-0.062F, h * 0.84F, d * 0.5F, 0.062F, h + 0.12F, d + 0.035F, 0.014F, 0.035F, 0.0F, 0.0F, Tailor.ALL);
					t.block(-0.062F, h * 0.96F, -d * 0.75F, 0.062F, h + 0.1F, d * 0.62F, 0.014F, 0.03F, 0.0F, 0.0F, Tailor.ALL);
					t.block(-0.058F, h * 0.24F, -d - 0.06F, 0.058F, h + 0.06F, -d * 0.6F, 0.012F, 0.0F, 0.014F, 0.0F, Tailor.ALL);
				}

				t.near().tint(Tailor.shade(0xFF000000 | this.hair, 0.8F)).cloth(PeopleTiles.HAIR_CROP).on(Rig.HEAD).box(-w - 0.004F, h * 0.42F, -d - 0.004F, w + 0.004F, h * (this.covered ? 0.86F : 1.0F) + 0.004F, d * 0.9F,
						Tailor.ALL & ~Tailor.FRONT & ~Tailor.BOTTOM);
			}
			case SWEPT -> {
				this.scalp(plain, 0.035F, 0.014F, 0.5F, 0.16F, 0.9F, 0.25F);
				t.mid();
				this.tuft(0.0F, h * 0.94F, d * 0.75F, 0.09F, 0.09F, -38.0F, 0.0F);
				this.tuft(-w * 0.55F, h * 0.94F, d * 0.6F, 0.07F, 0.08F, -42.0F, 8.0F);
				this.tuft(w * 0.55F, h * 0.94F, d * 0.6F, 0.07F, 0.08F, -42.0F, -8.0F);
			}
			case TWO_BRAIDS -> {
				this.scalp(plain, 0.018F, 0.013F, 0.36F, 0.2F, 0.8F, 0.5F);
				t.mid().tile(PeopleTiles.HAIR_BRAID).on(Rig.HEAD);

				for (int side = -1; side <= 1; side += 2) {
					t.block(side * (w + 0.045F) - 0.034F, h * -0.42F, -0.035F, side * (w + 0.045F) + 0.034F, h * 0.42F, 0.035F, 0.0F, 0.0F, 0.008F, 0.008F, Tailor.ALL);
				}

				t.near().tint(0xC05A40).plain();

				for (int side = -1; side <= 1; side += 2) {
					t.box(side * (w + 0.045F) - 0.032F, h * -0.38F, -0.033F, side * (w + 0.045F) + 0.032F, h * -0.28F, 0.033F);
				}
			}
			default -> {
			}
		}

		t.all().on(Rig.HEAD);
		return this;
	}

	/** Hair falling down the back over both lengths. */
	private void mane(int tile, float half, float thick, float length) {
		Tailor t = this.t.solid().tint(this.hair).all().tile(tile);
		float d = this.b.headD;
		float h = this.b.headH;
		float z = -d - 0.02F;
		float low = -h * length;
		t.part(tile, 0.0F, 0.0F, 1.0F, 0.5F).tube(Tailor.SIDES, Tailor.ring(Rig.HAIR1, Rig.HAIR1, -half, h * 0.3F, z - thick, half, z + 0.03F, 1.0F),
				Tailor.ring(Rig.HAIR2, Rig.HAIR2, -half * 1.02F, h * -0.12F, z - thick, half * 1.02F, z + 0.01F, 0.95F));
		t.part(tile, 0.0F, 0.5F, 1.0F, 1.0F).tube(Tailor.SIDES | Tailor.BOTTOM, Tailor.ring(Rig.HAIR2, Rig.HAIR2, -half * 1.02F, h * -0.12F, z - thick, half * 1.02F, z + 0.01F, 0.95F),
				Tailor.ring(Rig.HAIR2, Rig.HAIR2, -half * 0.86F, low, z - thick * 0.6F, half * 0.86F, z - 0.01F, 0.78F));
	}

	// --- Beards ----------------------------------------------------------------------------------------------------

	static final int MOUSTACHE = 1;
	static final int GOATEE = 2;
	static final int SHORT = 3;
	static final int FULL = 4;
	static final int LONG_BEARD = 5;
	static final int CHINSTRAP = 6;

	Wardrobe beard(int cut) {
		Tailor t = this.t.solid().tint(Tailor.shade(0xFF000000 | this.hair, 0.95F)).on(Rig.HEAD);
		float w = this.b.headW;
		float d = this.b.headD;
		float h = this.b.headH;

		if (cut == MOUSTACHE || cut == SHORT || cut == FULL || cut == LONG_BEARD) {
			t.mid().cloth(PeopleTiles.HAIR);
			t.block(-w * 0.42F, h * 0.255F, d - 0.002F, w * 0.42F, h * 0.335F, d + 0.024F, w * 0.12F, 0.0F, 0.0F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		}

		if (cut == GOATEE) {
			t.near().cloth(PeopleTiles.HAIR);
			t.block(-w * 0.2F, h * -0.07F, d - 0.01F, w * 0.2F, h * 0.14F, d + 0.02F, 0.0F, 0.0F, w * 0.06F, 0.0F, Tailor.ALL);
		}

		if (cut >= SHORT) {
			// Along the jaw from ear to ear, under the chin.
			float g = cut == SHORT ? 0.01F : 0.02F;
			float low = cut == SHORT ? -0.012F : cut == FULL ? -h * 0.14F : -h * 0.16F;
			t.mid().cloth(cut == SHORT || cut == CHINSTRAP ? PeopleTiles.HAIR_CROP : PeopleTiles.HAIR, 0.42F);

			for (int side = -1; side <= 1; side += 2) {
				t.box(side * (w * 0.93F), low * 0.6F, d * -0.1F, side * (w + g), h * 0.36F, d + g, Tailor.ALL & ~Tailor.TOP);
			}

			if (cut != CHINSTRAP) {
				t.box(-w * 0.94F, low, d * 0.4F, w * 0.94F, h * 0.17F, d + g, Tailor.ALL);

				for (int side = -1; side <= 1; side += 2) {
					t.box(side * w * 0.5F, h * 0.15F, d - 0.004F, side * w * 0.94F, h * 0.3F, d + g, Tailor.FRONT | Tailor.TOP);
				}
			}

			if (cut == LONG_BEARD) {
				t.mid().tile(PeopleTiles.BEARD).sheet(-w * 0.8F, -h * 0.72F, w * 0.8F, h * 0.12F, d + 0.024F, true, true);
				t.near().sheet(-w * 0.55F, -h * 0.6F, w * 0.55F, h * 0.1F, d + 0.045F, true, true);
			}
		}

		t.all();
		return this;
	}

	// --- Hats and what is round the neck -------------------------------------------------------------------------------

	/** A cap with a peak. */
	Wardrobe cap(int colour, int peak) {
		Tailor t = this.t.solid().tint(colour).all().on(Rig.HEAD).cloth(PeopleTiles.FELT);
		float w = this.b.headW + 0.022F;
		float d = this.b.headD + 0.022F;
		float h = this.b.headH;
		t.box(-w, h * 0.78F, -d, w, h + 0.02F, d, Tailor.SIDES);
		t.block(-w - 0.018F, h + 0.015F, -d - 0.018F, w + 0.018F, h + 0.075F, d + 0.012F, 0.03F, 0.03F, 0.0F, 0.0F, Tailor.ALL);
		t.mid().tint(peak).cloth(PeopleTiles.LEATHER);
		int from = t.quads();
		t.box(-w * 0.86F, h * 0.79F, d - 0.01F, w * 0.86F, h * 0.79F + 0.018F, d + 0.085F);
		t.turn(from, 0, 10.0F, 0.0F, h * 0.79F, d);
		t.all();
		return this;
	}

	/** A hat's crown in the needle's cloth: straight as far as the skull goes, narrower above it. */
	void crown(float w, float d, float low, float high, float in) {
		float edge = this.b.headH + 0.012F;
		this.t.box(-w, low, -d, w, edge, d, Tailor.SIDES);
		this.t.block(-w, edge, -d, w, high, d, in, in, 0.0F, 0.0F, Tailor.SIDES | Tailor.TOP);
	}

	/** A knitted cap pulled over the ears. */
	Wardrobe beanie(int colour, boolean bobble) {
		Tailor t = this.t.solid().tint(colour).all().on(Rig.HEAD).cloth(PeopleTiles.WOOL, 0.36F);
		float w = this.b.headW + 0.022F;
		float d = this.b.headD + 0.022F;
		float h = this.b.headH;
		this.crown(w, d, h * 0.8F, h + 0.075F, 0.04F);
		t.mid().tint(Tailor.shade(0xFF000000 | colour, 0.86F)).box(-w - 0.012F, h * 0.7F, -d - 0.012F, w + 0.012F, h * 0.86F, d + 0.012F);

		if (bobble) {
			t.near().tint(0xE8DCC0).block(-0.04F, h + 0.07F, -0.04F, 0.04F, h + 0.145F, 0.04F, 0.012F, 0.012F, 0.012F, 0.012F, Tailor.ALL);
		}

		t.all();
		return this;
	}

	/** A hat with a brim all round ({@code brim} blocks wide, {@code droop} degrees down): straw, felt. */
	Wardrobe hat(int tile, int colour, int band, float brim, float tall) {
		Tailor t = this.t.solid().tint(colour).all().on(Rig.HEAD).cloth(tile, 0.45F);
		float w = this.b.headW + 0.014F;
		float d = this.b.headD + 0.014F;
		float h = this.b.headH;
		float y = h * 0.84F;
		this.crown(w, d, y, y + tall + 0.02F, 0.04F);
		t.block(-w - brim, y - 0.012F, -d - brim, w + brim, y + 0.022F, d + brim, brim * 0.35F, brim * 0.35F, 0.0F, 0.0F, Tailor.ALL);
		t.near().tint(band).cloth(PeopleTiles.LINEN).box(-w - 0.004F, y + 0.02F, -d - 0.004F, w + 0.004F, y + 0.062F, d + 0.004F, Tailor.SIDES);
		t.all();
		return this;
	}

	/** A sailor's hat of oilskin: short brim before, long behind over the neck. */
	Wardrobe souwester(int colour) {
		Tailor t = this.t.solid().tint(colour).all().on(Rig.HEAD).cloth(PeopleTiles.OILSKIN, 0.45F);
		float w = this.b.headW + 0.018F;
		float d = this.b.headD + 0.018F;
		float h = this.b.headH;
		this.crown(w, d, h * 0.78F, h + 0.085F, 0.06F);
		int from = t.quads();
		t.box(-w - 0.03F, h * 0.78F, d - 0.02F, w + 0.03F, h * 0.78F + 0.018F, d + 0.075F);
		t.turn(from, 0, -14.0F, 0.0F, h * 0.78F, d);
		from = t.quads();
		t.box(-w - 0.035F, h * 0.78F, -d - 0.15F, w + 0.035F, h * 0.78F + 0.018F, -d + 0.03F);
		t.turn(from, 0, -32.0F, 0.0F, h * 0.78F, -d);

		for (int side = -1; side <= 1; side += 2) {
			from = t.quads();
			t.box(side * (w - 0.02F), h * 0.78F, -d, side * (w + 0.06F), h * 0.78F + 0.016F, d);
			t.turn(from, 2, side * -26.0F, side * w, h * 0.78F, 0.0F);
		}

		return this;
	}

	/** A cloth tied over the hair, its knot behind. */
	Wardrobe headscarf(int tile, int colour) {
		Tailor t = this.t.solid().tint(colour).all().on(Rig.HEAD).cloth(tile, 0.45F);
		float w = this.b.headW + 0.016F;
		float d = this.b.headD + 0.016F;
		float h = this.b.headH;
		t.block(-w, h * 0.76F, -d, w, h + 0.024F, d, 0.012F, 0.012F, 0.0F, 0.0F, Tailor.SIDES | Tailor.TOP);
		t.box(-w, h * 0.42F, -d, w, h * 0.77F, -d * 0.2F, Tailor.ALL & ~Tailor.TOP);
		t.near().block(-0.05F, h * 0.4F, -d - 0.05F, 0.05F, h * 0.55F, -d, 0.01F, 0.0F, 0.01F, 0.0F, Tailor.ALL);
		t.on(Rig.HAIR1).tile(tile).sheet(-0.075F, h * 0.02F, -0.01F, h * 0.45F, -d - 0.045F, false, true);
		t.sheet(0.01F, h * -0.04F, 0.07F, h * 0.45F, -d - 0.038F, false, true);
		t.all();
		return this;
	}

	/** A hood drawn over the head, its rim before the face, its cloth on the shoulders. */
	Wardrobe hood(int tile, int colour, int inside, float deep) {
		Tailor t = this.t.solid().tint(colour).all().on(Rig.HEAD).cloth(tile, 0.5F);
		float w = this.b.headW + 0.035F;
		float d = this.b.headD + 0.035F;
		float h = this.b.headH;
		t.block(-w, h * 0.55F, -d - 0.02F, w, h + 0.055F, d + deep, 0.03F, 0.0F, 0.0F, 0.0F, Tailor.LEFT | Tailor.RIGHT | Tailor.TOP | Tailor.BACK);
		t.box(-w, -0.02F, -d - 0.02F, w, h * 0.55F, d + deep * 0.55F, Tailor.LEFT | Tailor.RIGHT | Tailor.BACK);
		// The rim, and the dark inside it.
		t.mid();
		t.box(-w - 0.006F, h * 0.94F, d + deep - 0.05F, w + 0.006F, h + 0.062F, d + deep + 0.012F, Tailor.ALL);

		for (int side = -1; side <= 1; side += 2) {
			t.box(side * (w - 0.03F), h * 0.52F, d + deep - 0.045F, side * (w + 0.007F), h * 0.95F, d + deep + 0.01F, Tailor.ALL);
			t.box(side * (w - 0.03F), -0.02F, d + deep * 0.55F - 0.045F, side * (w + 0.007F), h * 0.54F, d + deep * 0.55F + 0.01F, Tailor.ALL);
		}

		t.near().tint(inside).cloth(PeopleTiles.LINEN);

		for (int side = -1; side <= 1; side += 2) {
			t.box(side * (w - 0.031F), 0.0F, this.b.headD * 0.5F, side * (w - 0.03F), h, d + deep - 0.045F, side < 0 ? Tailor.LEFT : Tailor.RIGHT);
		}

		// A point of cloth hanging behind.
		t.mid().tint(colour).cloth(tile, 0.5F).on(Rig.HAIR1).block(-w * 0.6F, h * 0.1F, -d - 0.075F, w * 0.6F, h * 0.95F, -d - 0.01F, w * 0.2F, 0.0F, w * 0.35F, 0.02F, Tailor.ALL);
		t.all();
		this.mantle(tile, colour, 0.03F, 0.72F, false);
		return this;
	}

	/** Cloth over both shoulders down to {@code low} of the trunk; {@code pointed}: with a corner down the back and its ends knotted before the chest (a shawl). */
	Wardrobe mantle(int tile, int colour, float g, float low, boolean pointed) {
		Tailor t = this.t.solid().tint(colour).all().cloth(tile, 0.55F);
		float h = this.b.torso;
		float x = this.b.shoulderX() + this.b.armW + g;
		float zf = Math.max(this.b.chestD, this.depth(low)) + g + 0.016F;
		float zb = -this.b.chestD - g - 0.012F;
		int c = Rig.CHEST;
		int[] pads = {Rig.PAD_R, Rig.PAD_L};
		// (Its lower corners go with the arms.)
		int[] fronts = {Rig.WRAP_FR, Rig.WRAP_FL};
		int[] backs = {Rig.WRAP_BR, Rig.WRAP_BL};
		// (The pads' own space begins at the shoulder joint.)
		float sy = h - 0.06F;
		float sx = this.b.shoulderX();
		float top = h + g + 0.012F;
		float neck = this.b.chestW * 0.5F;
		float down = h * low;

		for (int i = 0; i < 2; i++) {
			int s = i == 0 ? -1 : 1;
			int p = pads[i];
			int e = fronts[i];
			int r = backs[i];
			float ox = s * (x - sx);
			float oy = top - sy - 0.022F;
			float ly = down - sy;
			float lx = s * (x - sx + 0.02F);

			if (s < 0) {
				t.quad(c, s * neck, top + 0.02F, zb * 0.7F, p, ox, oy, zb, p, ox, oy, zf, c, s * neck, top + 0.02F, zf * 0.7F, 1.04F, 1.0F);
				t.quad(p, ox, oy, zf, e, lx, ly, zf + 0.012F, c, 0.0F, down - 0.03F, zf + 0.016F, c, s * neck, top + 0.02F, zf * 0.7F, 1.0F, 0.86F);
				t.quad(c, s * neck, top + 0.02F, zb * 0.7F, c, 0.0F, down - (pointed ? 0.22F : 0.03F), zb - 0.02F, r, lx, ly, zb - 0.012F, p, ox, oy, zb, 1.0F, 0.86F);
				t.quad(p, ox, oy, zb, r, lx, ly, zb - 0.012F, e, lx, ly, zf + 0.012F, p, ox, oy, zf, 0.96F, 0.84F);
			} else {
				t.quad(p, ox, oy, zb, c, s * neck, top + 0.02F, zb * 0.7F, c, s * neck, top + 0.02F, zf * 0.7F, p, ox, oy, zf, 1.04F, 1.04F);
				t.quad(c, s * neck, top + 0.02F, zf * 0.7F, c, 0.0F, down - 0.03F, zf + 0.016F, e, lx, ly, zf + 0.012F, p, ox, oy, zf, 1.0F, 0.86F);
				t.quad(p, ox, oy, zb, r, lx, ly, zb - 0.012F, c, 0.0F, down - (pointed ? 0.22F : 0.03F), zb - 0.02F, c, s * neck, top + 0.02F, zb * 0.7F, 1.0F, 0.86F);
				t.quad(p, ox, oy, zf, e, lx, ly, zf + 0.012F, r, lx, ly, zb - 0.012F, p, ox, oy, zb, 0.96F, 0.84F);
			}
		}

		// The middle, before and behind.
		t.quad(c, -neck, top + 0.02F, zf * 0.7F, c, 0.0F, down - 0.03F, zf + 0.016F, c, 0.0F, down - 0.03F, zf + 0.016F, c, neck, top + 0.02F, zf * 0.7F, 1.0F, 0.9F);
		t.quad(c, neck, top + 0.02F, zb * 0.7F, c, 0.0F, down - (pointed ? 0.22F : 0.03F), zb - 0.02F, c, 0.0F, down - (pointed ? 0.22F : 0.03F), zb - 0.02F, c, -neck, top + 0.02F,
				zb * 0.7F, 1.0F, 0.9F);

		if (pointed) {
			t.mid().on(c).box(-0.045F, h * 0.66F, zf, 0.045F, h * 0.76F, zf + 0.05F);
			t.on(Rig.SCARF1).tile(PeopleTiles.KNOTS).sheet(-0.075F, h * 0.36F, -0.005F, h * 0.68F, zf + 0.035F, true, true);
			t.sheet(0.005F, h * 0.4F, 0.075F, h * 0.68F, zf + 0.03F, true, true);
			t.all();
		}

		return this;
	}

	/** A scarf round the neck; its ends hang before ({@code ahead}) or behind. */
	Wardrobe scarf(int tile, int colour, float length, boolean ahead) {
		Tailor t = this.t.solid().tint(colour).all().on(Rig.CHEST).cloth(tile, 0.4F);
		float h = this.b.torso;
		float w = this.b.headW * 0.86F;
		t.block(-w, h - 0.035F, -this.b.headD * 0.95F, w, h + this.b.neck + 0.045F, this.b.headD * 0.98F, 0.018F, 0.018F, 0.0F, 0.0F, Tailor.ALL);

		if (length > 0.0F) {
			float z = ahead ? this.b.chestD + 0.04F : -this.b.chestD - 0.045F;
			t.mid().tile(tile).drape(-2, new float[][] {{h * 1.0F, 0.055F, z}, {h * 0.65F, 0.06F, z}, {h * (0.65F - length), 0.062F, z}}, Rig.SCARF1, Rig.SCARF2, Rig.SCARF2);
			// (Both sides: drawn once each.)
			t.drape(2, new float[][] {{h * 1.0F, 0.055F, z - 0.004F}, {h * 0.65F, 0.06F, z - 0.004F}, {h * (0.65F - length), 0.062F, z - 0.004F}}, Rig.SCARF1, Rig.SCARF2, Rig.SCARF2);
		}

		t.all();
		return this;
	}

	/** A cape from the shoulders, its length in thirds of the way to the floor. */
	Wardrobe cape(int tile, int colour, int inside, float half, float length) {
		Tailor t = this.t.solid().all();
		float h = this.b.torso;
		float z = -this.b.chestD - 0.014F;
		float low = -this.b.leg * length;
		// (It keeps clear of a skirt.)
		float out = this.skirtOut > 0.0F ? Math.max(0.0F, this.skirtOut - this.b.chestD) + 0.03F : 0.0F;
		float[][] rows = {{h * 0.99F, half * 0.86F, z}, {h * 0.48F, half, z}, {h * -0.02F, half * 1.1F, z - out * 1.6F}, {low, half * 1.24F, z - out + low * this.skirtFlare}};
		int[] bones = {Rig.CAPE1, Rig.CAPE2, Rig.CAPE3, Rig.CAPE3};
		t.tint(colour).tile(tile).drape(-1, rows, bones);
		t.mid().tint(inside).drape(1, rows, bones);
		t.all();
		return this;
	}

	/** A stiff collar round the neck, {@code high} blocks. */
	Wardrobe collar(int tile, int colour, float high, float g) {
		Tailor t = this.t.solid().tint(colour).mid().on(Rig.CHEST).cloth(tile, 0.4F);
		float h = this.b.torso;
		float w = this.b.headW * 0.8F + g;
		float d = this.b.headD * 0.88F + g;
		t.box(-w, h - 0.01F, -d, w, h + high, -d + 0.03F);

		for (int side = -1; side <= 1; side += 2) {
			t.box(side * (w - 0.03F), h - 0.01F, -d, side * w, h + high * 0.94F, d * 0.75F);
		}

		t.all();
		return this;
	}

	// --- Small things ------------------------------------------------------------------------------------------------

	/** Goggles: over the eyes, or pushed up on the brow. */
	Wardrobe goggles(int strap, boolean up) {
		Tailor t = this.t.solid().near().on(Rig.HEAD);
		float w = this.b.headW;
		float d = this.b.headD;
		float y = this.b.headH * (up ? 0.86F : 0.53F);
		float g = up ? 0.032F : 0.004F;
		t.tint(strap).cloth(PeopleTiles.LEATHER).box(-w - 0.018F, y - 0.022F, -d - 0.018F, w + 0.018F, y + 0.022F, d + g);
		t.white().tile(PeopleTiles.LENS);

		for (int side = -1; side <= 1; side += 2) {
			float x = side * w * 0.42F;
			t.tint(0xB08A50).plain().box(x - 0.048F, y - 0.045F, d + g - 0.02F, x + 0.048F, y + 0.045F, d + g + 0.022F, Tailor.ALL & ~Tailor.FRONT);
			t.white().tile(PeopleTiles.LENS).box(x - 0.05F, y - 0.05F, d + g, x + 0.05F, y + 0.05F, d + g + 0.024F, Tailor.FRONT);
		}

		t.all();
		return this;
	}

	/** Spectacles: two thin rims. */
	Wardrobe glasses(int colour) {
		Tailor t = this.t.solid().near().on(Rig.HEAD).tint(colour).plain();
		float w = this.b.headW;
		float z = this.b.headD + 0.026F;
		float y = this.b.headH * 0.53F;
		float r = 0.043F;

		for (int side = -1; side <= 1; side += 2) {
			float x = side * w * 0.42F;
			t.box(x - r, y + r - 0.007F, z, x + r, y + r, z + 0.007F);
			t.box(x - r, y - r, z, x + r, y - r + 0.007F, z + 0.007F);
			t.box(x - r, y - r, z, x - r + 0.007F, y + r, z + 0.007F);
			t.box(x + r - 0.007F, y - r, z, x + r, y + r, z + 0.007F);
			t.box(side * (w + 0.004F), y + 0.01F, -0.02F, side * (w + 0.012F), y + 0.02F, z);
			t.box(side * (w * 0.42F + r), y + 0.01F, z, side * (w + 0.006F), y + 0.02F, z + 0.007F);
		}

		t.box(-w * 0.42F + r, y + 0.006F, z, w * 0.42F - r, y + 0.014F, z + 0.007F);
		t.all();
		return this;
	}

	/** A patch over one eye. */
	Wardrobe eyePatch(int side) {
		Tailor t = this.t.solid().near().on(Rig.HEAD).tint(0x2A2422).cloth(PeopleTiles.LEATHER);
		float w = this.b.headW;
		float d = this.b.headD;
		float h = this.b.headH;
		float x = side * w * 0.42F;
		t.box(x - 0.052F, h * 0.42F, d + 0.007F, x + 0.052F, h * 0.63F, d + 0.02F);
		int from = t.quads();
		t.box(-w - 0.006F, h * 0.66F, -d - 0.006F, w + 0.006F, h * 0.7F, d + 0.012F, Tailor.SIDES);
		t.turn(from, 2, side * -7.0F, 0.0F, h * 0.68F, 0.0F);
		t.all();
		return this;
	}

	Wardrobe earrings(int colour, boolean both) {
		Tailor t = this.t.solid().near().on(Rig.HEAD).tint(colour).plain();

		for (int side = both ? -1 : 1; side <= 1; side += 2) {
			float x = side * (this.b.headW + 0.012F);
			t.box(x - 0.008F, this.b.headH * 0.24F, -0.018F, x + 0.008F, this.b.headH * 0.34F, 0.014F);
		}

		t.all();
		return this;
	}

	/** A pack on the back. */
	Wardrobe pack(int tile, int colour, float g) {
		Tailor t = this.t.solid().mid().on(Rig.CHEST).tint(colour).tile(tile);
		float h = this.b.torso;
		float z = -this.b.chestD - g;
		t.block(-0.16F, h * 0.24F, z - 0.15F, 0.16F, h * 0.94F, z, 0.02F, 0.0F, 0.0F, 0.0F, Tailor.ALL);
		t.near().tint(Tailor.shade(0xFF000000 | colour, 0.8F)).tile(PeopleTiles.POUCH).box(-0.1F, h * 0.28F, z - 0.2F, 0.1F, h * 0.56F, z - 0.15F);
		t.cloth(PeopleTiles.LEATHER);

		for (int side = -1; side <= 1; side += 2) {
			float x = side * this.b.chestW * 0.62F;
			t.box(x - 0.024F, h * 0.42F, this.b.chestD + g, x + 0.024F, h + g, this.b.chestD + g + 0.014F);
			t.box(x - 0.024F, h + g, z, x + 0.024F, h + g + 0.014F, this.b.chestD + g + 0.014F);
		}

		t.all();
		return this;
	}

	/** Plain bright spot (a lamp, a button that shines) on the bone at hand. */
	Wardrobe lamp(int bone, double x, double y, double z, double half, int colour, int anim) {
		this.t.near().on(bone).glow(anim).tint(colour).plain().box(x - half, y - half, z - half, x + half, y + half, z + half);
		this.t.solid().all().white();
		return this;
	}

	// --- What only a few wear -------------------------------------------------------------------------------------------

	/** A mechanical arm from the shoulder down, its hand of metal. */
	Wardrobe metalArm(int side, int tint) {
		int k = side < 0 ? 0 : Rig.ARM;
		float a = this.b.armW;
		float f = this.b.foreW;
		float wrist = this.b.fore - 0.05F;
		Tailor t = this.t;
		this.arm(side, PeopleTiles.ARM_METAL, tint, 0.0F);
		t.solid().mid().white().tile(PeopleTiles.ARM_METAL);
		// The shoulder's cup, the plate over the upper arm, the elbow's axle, pistons beside the forearm.
		t.on(Rig.UPPER_R + k).part(PeopleTiles.ARM_METAL, 0.0F, 0.0F, 1.0F, 0.42F).tint(tint).block(-a * 1.18F, -this.b.upper * 0.62F, -a * 1.18F, a * 1.18F, 0.075F, a * 1.18F, 0.016F, 0.016F,
				0.01F, 0.01F, Tailor.ALL);
		t.near().tint(0xB0ACA2).tile(PeopleTiles.METAL).on(Rig.ELBOW_R + k).box(-a * 1.3F, -0.042F, -0.042F, a * 1.3F, 0.042F, 0.042F);
		t.tint(0xD8D2C4).on(Rig.FORE_R + k);
		t.box(-f * 1.12F, -wrist * 0.86F, f * 0.45F, -f * 0.7F, -0.05F, f * 1.1F).box(f * 0.7F, -wrist * 0.86F, f * 0.45F, f * 1.12F, -0.05F, f * 1.1F);
		t.tint(0x54504C).box(-f * 0.98F, -wrist - 0.01F, -f * 0.98F, f * 0.98F, -wrist + 0.035F, f * 0.98F);
		int palm = side < 0 ? Rig.PALM_R : Rig.PALM_L;
		float w = this.b.handW;
		float x = w * 0.78F;
		t.all().tint(0xA8A296).tile(PeopleTiles.METAL).on(palm).when(side < 0 ? FigureModel.FIST_R : FigureModel.FIST_L).box(-x, -w, -w * 0.95F, x, w, w * 0.86F, Tailor.ALL & ~Tailor.BACK);
		t.when(side < 0 ? FigureModel.OPEN_R : FigureModel.OPEN_L);

		for (int i = 0; i < 3; i++) {
			float y = (i - 1) * w * 0.66F;
			t.box(-x * 0.5F, y - w * 0.24F, w * 0.3F, x * 0.5F, y + w * 0.24F, w * 1.6F);
		}

		t.box(-x * 0.7F, -w, -w * 0.95F, x * 0.7F, w, w * 0.35F);
		t.when(FigureModel.ALWAYS).all();
		return this;
	}

	/** A strip of cloth round the upper arm. */
	Wardrobe armband(int side, int tile, int colour, float g, float from, float to) {
		Tailor t = this.t.solid().mid().tint(colour).tile(tile).on(side < 0 ? Rig.UPPER_R : Rig.UPPER_L);
		float a = this.b.armW + g;
		t.box(-a, -this.b.upper * to, -a, a, -this.b.upper * from, a, Tailor.SIDES);
		t.all();
		return this;
	}

	/** Two bands of cloth hanging from the neck down the front to {@code low} (blocks from the hips), a narrow collar behind. */
	Wardrobe stole(int tile, int colour, float half, float g, float low) {
		Tailor t = this.t.solid().tint(colour).all();
		float h = this.b.torso;
		float z = this.b.chestD + g;
		float zb = Math.max(this.b.hipD, this.b.bellyD) + g;
		float x = this.b.chestW * 0.42F;
		float all = h - low;

		for (int side = -1; side <= 1; side += 2) {
			float c = side * x;
			float v = (h * 0.52F) / all;
			float w = (h * 0.95F) / all;
			t.part(tile, 0.0F, 0.0F, 1.0F, v);
			t.quad(Rig.CHEST, c - half, h + g, z * 0.86F, Rig.BELLY, c - half, h * 0.48F, z, Rig.BELLY, c + half, h * 0.48F, z, Rig.CHEST, c + half, h + g, z * 0.86F, 1.0F, 1.0F);
			t.part(tile, 0.0F, v, 1.0F, w);
			t.quad(Rig.BELLY, c - half, h * 0.48F, z, Rig.PELVIS, c - half, h * 0.05F, zb, Rig.PELVIS, c + half, h * 0.05F, zb, Rig.BELLY, c + half, h * 0.48F, z, 1.0F, 1.0F);
			t.part(tile, 0.0F, w, 1.0F, 1.0F);
			t.quad(Rig.PELVIS, c - half, h * 0.05F, zb, Rig.SKIRT_F, c - half, low, zb + 0.035F, Rig.SKIRT_F, c + half, low, zb + 0.035F, Rig.PELVIS, c + half, h * 0.05F, zb, 1.0F, 0.9F);
			t.part(tile, 0.0F, 0.0F, 1.0F, 0.2F).on(Rig.CHEST).box(c - half, h + g - 0.004F, -this.b.chestD * 0.9F, c + half, h + g + 0.012F, z * 0.86F, Tailor.TOP | Tailor.LEFT | Tailor.RIGHT);
		}

		t.part(tile, 0.0F, 0.0F, 1.0F, 0.25F).on(Rig.CHEST).box(-x - half, h * 0.76F, -this.b.chestD - g, x + half, h + g + 0.012F, -this.b.chestD * 0.9F, Tailor.BACK | Tailor.TOP);
		t.all();
		return this;
	}

	/** One broad strip hanging before and behind, from the belt (or the neck, {@code top} 1) down to {@code low}. */
	Wardrobe tabard(int tile, int colour, float half, float g, float top, float low, boolean behind) {
		Tailor t = this.t.solid().tint(colour).all();
		float h = this.b.torso;
		float z = Math.max(Math.max(this.b.hipD, this.b.bellyD), this.b.chestD) + g;
		float up = h * top;
		float knee = -this.b.leg * 0.47F;

		for (int side = 0; side < (behind ? 2 : 1); side++) {
			int f = side == 0 ? 1 : -1;
			int s = side == 0 ? Rig.SKIRT_F : Rig.SKIRT_B;
			int e = side == 0 ? Rig.HEM_F : Rig.HEM_B;
			int from = top > 0.55F ? Rig.CHEST : top > 0.2F ? Rig.BELLY : Rig.PELVIS;
			float mid = Math.max(low, knee);
			t.part(tile, 0.0F, 0.0F, 1.0F, low < knee ? 0.6F : 1.0F);
			t.quad(from, -f * half, up, f * z, s, -f * half * 1.06F, mid, f * (z + 0.03F), s, f * half * 1.06F, mid, f * (z + 0.03F), from, f * half, up, f * z, 1.0F, 0.92F);

			if (low < knee) {
				t.part(tile, 0.0F, 0.6F, 1.0F, 1.0F);
				t.quad(s, -f * half * 1.06F, mid, f * (z + 0.03F), e, -f * half * 1.1F, low, f * (z + 0.05F), e, f * half * 1.1F, low, f * (z + 0.05F), s, f * half * 1.06F, mid,
						f * (z + 0.03F), 0.92F, 0.8F);
			}

			// (Its other side.)
			t.near().tint(Tailor.shade(0xFF000000 | colour, 0.6F)).part(tile, 0.0F, 0.6F, 1.0F, 1.0F);
			int o = low < knee ? e : s;
			float y0 = low < knee ? mid : up;
			t.quad(low < knee ? s : from, f * half * 1.06F, y0, f * (z + (low < knee ? 0.026F : -0.004F)), o, f * half * 1.1F, low, f * (z + 0.024F), o, -f * half * 1.1F, low, f * (z + 0.024F),
					low < knee ? s : from, -f * half * 1.06F, y0, f * (z + (low < knee ? 0.026F : -0.004F)), 1.0F, 0.9F);
			t.all().tint(colour);
		}

		return this;
	}

	/** Beads, shells or coins on a string before the chest: {@code n} of them, hanging {@code drop} deep. */
	Wardrobe beads(int colour, int second, int n, float size, float drop, float g) {
		Tailor t = this.t.solid().near().on(Rig.CHEST).plain();
		float h = this.b.torso;
		float w = this.b.headW * 0.72F;

		for (int i = 0; i < n; i++) {
			double a = Math.PI * i / (n - 1.0);
			float x = (float) (-Math.cos(a) * w);
			float y = (float) (h + 0.004F - Math.sin(a) * drop);
			float z = this.b.chestD + g - (float) (1.0 - Math.sin(a)) * 0.03F;
			float s = size * (0.7F + 0.3F * (float) Math.sin(a));
			t.tint(i % 2 == 0 ? colour : second).block(x - s, y - s, z, x + s, y + s, z + s * 1.4F, s * 0.4F, 0.0F, s * 0.4F, 0.0F, Tailor.ALL);
		}

		t.all();
		return this;
	}

	/** A small flat thing with a picture, facing ahead. */
	Wardrobe badge(int bone, int tile, int colour, double x, double y, double z, double halfX, double halfY) {
		this.t.solid().near().on(bone).tint(colour).tile(tile).sheet(x - halfX, y - halfY, x + halfX, y + halfY, z, true, false);
		this.t.all().white();
		return this;
	}

	/** Something small and square on a bone, in the needle's plain colour. */
	Wardrobe bit(int bone, int colour, double x0, double y0, double z0, double x1, double y1, double z1) {
		this.t.solid().near().on(bone).tint(colour).plain().box(x0, y0, z0, x1, y1, z1);
		this.t.all().white();
		return this;
	}

	/** A cloth laid over one shoulder, hanging before and behind. */
	Wardrobe towel(int side, int tile, int colour) {
		Tailor t = this.t.solid().tint(colour).mid().tile(tile);
		float h = this.b.torso;
		float x = side * this.b.chestW * 0.68F;
		float z = this.b.chestD + 0.035F;
		t.on(Rig.CHEST).part(tile, 0.0F, 0.0F, 1.0F, 0.3F).box(x - 0.065F, h + 0.018F, -z, x + 0.065F, h + 0.034F, z, Tailor.TOP | Tailor.LEFT | Tailor.RIGHT);
		t.tile(tile).sheet(x - 0.065F, h * 0.52F, x + 0.065F, h + 0.034F, z, true, true);
		t.sheet(x - 0.065F, h * 0.42F, x + 0.065F, h + 0.034F, -z, false, true);
		t.all();
		return this;
	}

	/** Two hoops, rings or wraps round the forearm. */
	Wardrobe bracelets(int side, int colour, int n) {
		Tailor t = this.t.solid().near().on(side < 0 ? Rig.FORE_R : Rig.FORE_L).tint(colour).plain();
		float f = this.b.foreW * 0.94F;

		for (int i = 0; i < n; i++) {
			float y = -this.b.fore + 0.085F + i * 0.028F;
			t.box(-f, y, -f, f, y + 0.014F, f);
		}

		t.all();
		return this;
	}

	/** A closed helmet over the head: front, sides and top, {@code g} thicker than the head; {@code low}: how far below the chin. */
	Wardrobe helmet(int front, int side, int top, int colour, float g, float low) {
		Tailor t = this.t.solid().tint(colour).all().on(Rig.HEAD);
		float w = this.b.headW + g;
		float d = this.b.headD + g;
		float h = this.b.headH + g;
		t.tile(front).box(-w, -low, -d, w, h, d, Tailor.FRONT);
		t.tile(side).box(-w, -low, -d, w, h, d, Tailor.LEFT | Tailor.RIGHT | Tailor.BACK);
		t.tile(top).box(-w, -low, -d, w, h, d, Tailor.TOP);
		t.part(side, 0.0F, 0.9F, 1.0F, 1.0F).tint(Tailor.shade(0xFF000000 | colour, 0.5F)).box(-w, -low, -d, w, h, d, Tailor.BOTTOM);
		t.white();
		return this;
	}

	/** Plates of armour over chest, belly, back, shoulders, forearms and shins, over a painted suit: they stand off a little. */
	Wardrobe plates(int torso, int limb, int colour, float g) {
		Tailor t = this.t.solid().tint(colour).mid();
		float h = this.b.torso;
		float w = this.b.chestW + g * 0.7F;
		float d = this.b.chestD;
		// The breastplate and the back's (the upper part of the picture), a little narrower at the edges.
		t.on(Rig.CHEST).part(torso, 0.06F, 0.02F, 0.94F, 0.40F).block(-w * 0.96F, h * 0.61F, d - 0.004F, w * 0.96F, h * 0.985F, d + g, 0.014F, 0.0F, 0.014F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		t.mirror(true).block(-w * 0.96F, h * 0.56F, -d - g, w * 0.96F, h * 0.985F, -d + 0.004F, 0.014F, 0.0F, 0.014F, 0.0F, Tailor.ALL & ~Tailor.FRONT).mirror(false);

		for (int i = 0; i < 2; i++) {
			int arm = i * Rig.ARM;
			int leg = i * Rig.LEG;
			int s = i == 0 ? -1 : 1;
			float a = this.b.armW + g * 0.8F;
			float f = this.b.foreW + g * 0.7F;
			float th = this.b.thighW + g * 0.6F;
			float sh = this.b.shinW + g * 0.6F;
			float fore = this.b.fore - 0.05F;
			float half = (this.b.leg - Build.ANKLE * this.b.footL / 0.24F) * 0.5F;
			t.mid().on(i == 0 ? Rig.PAD_R : Rig.PAD_L).part(limb, 0.08F, 0.02F, 0.92F, 0.38F).block(s < 0 ? -a * 1.12F : -a * 0.7F, -0.1F, -a, s < 0 ? a * 0.7F : a * 1.12F, 0.085F, a, 0.022F,
					0.022F, 0.0F, 0.0F, Tailor.ALL);
			t.near().on(Rig.FORE_R + arm).part(limb, 0.08F, 0.54F, 0.92F, 0.90F).block(-f, -fore * 0.96F, -f, f, -0.045F, f, 0.004F, 0.004F, 0.008F, 0.008F, Tailor.ALL);
			t.on(Rig.THIGH_R + leg).part(limb, 0.08F, 0.02F, 0.92F, 0.38F).block(-th, -half * 0.86F, -th, th, -half * 0.12F, th, 0.012F, 0.012F, 0.004F, 0.004F, Tailor.ALL);
			t.on(Rig.SHIN_R + leg).part(limb, 0.08F, 0.54F, 0.92F, 0.90F).block(-sh, -half, -sh, sh, -half * 0.16F, sh, 0.004F, 0.004F, 0.006F, 0.006F, Tailor.ALL);
			t.on(Rig.KNEE_R + leg).part(limb, 0.3F, 0.38F, 0.7F, 0.52F).block(-sh * 0.8F, -0.06F, sh * 0.5F, sh * 0.8F, 0.06F, sh * 1.18F, 0.01F, 0.0F, 0.01F, 0.0F, Tailor.ALL & ~Tailor.BACK);
		}

		t.all();
		return this;
	}

	/** Heavy plates stacked on a shoulder, each a little smaller than the one below. */
	Wardrobe pauldron(int side, int tile, int colour, int n, float size) {
		Tailor t = this.t.solid().tint(colour).mid().tile(tile).on(side < 0 ? Rig.PAD_R : Rig.PAD_L);
		float a = this.b.armW * size;

		for (int i = 0; i < n; i++) {
			float g = a * (1.0F - 0.05F * i);
			float y = 0.11F - i * 0.085F;
			float out = g * 1.24F;
			int from = t.quads();
			t.block(side < 0 ? -out : -g * 0.72F, y - 0.1F, -g * 1.14F, side < 0 ? g * 0.72F : out, y, g * 1.14F, 0.018F, 0.016F, 0.0F, 0.0F, Tailor.ALL);
			t.turn(from, 2, side * -7.0F * i, 0.0F, y, 0.0F);
		}

		t.all();
		return this;
	}

	/** Goods and tools at the belt: a wrench, a hammer, a bell, a hook, a small bottle. */
	Wardrobe atBelt(String what, float x, float g, boolean behind) {
		Tailor t = this.t.solid().near().on(Rig.PELVIS);
		float y = this.b.torso * 0.13F;
		float z = (behind ? -1 : 1) * (this.b.hipD + g + 0.02F);

		switch (what) {
			case "wrench" -> t.tint(0x9A9C9C).tile(PeopleTiles.METAL).box(x - 0.014F, y - 0.2F, z - 0.01F, x + 0.014F, y, z + 0.01F).box(x - 0.034F, y - 0.235F, z - 0.012F, x + 0.034F, y - 0.19F,
					z + 0.012F);
			case "mallet" -> t.tint(0x8A6A48).tile(PeopleTiles.WOOD).box(x - 0.013F, y - 0.03F, z - 0.013F, x + 0.013F, y + 0.13F, z + 0.013F).box(x - 0.06F, y - 0.1F, z - 0.034F, x + 0.06F,
					y - 0.03F, z + 0.034F);
			case "chisel" -> t.tint(0xA8AAAA).tile(PeopleTiles.METAL).box(x - 0.011F, y - 0.13F, z - 0.008F, x + 0.011F, y, z + 0.008F).tint(0xA05A3A).plain().box(x - 0.015F, y, z - 0.012F,
					x + 0.015F, y + 0.06F, z + 0.012F);
			case "bell" -> t.tint(0xD0A050).tile(PeopleTiles.METAL).block(x - 0.045F, y - 0.1F, z - 0.045F, x + 0.045F, y - 0.01F, z + 0.045F, 0.018F, 0.018F, 0.0F, 0.0F, Tailor.ALL)
					.tint(0x6A4A2A).plain().box(x - 0.01F, y - 0.12F, z - 0.01F, x + 0.01F, y - 0.1F, z + 0.01F);
			case "hook" -> t.tint(0x8E8A84).plain().box(x - 0.009F, y - 0.16F, z - 0.009F, x + 0.009F, y, z + 0.009F).box(x - 0.009F, y - 0.175F, z - 0.009F, x + 0.055F, y - 0.157F, z + 0.009F)
					.box(x + 0.037F, y - 0.16F, z - 0.009F, x + 0.055F, y - 0.11F, z + 0.009F);
			case "flask" -> t.tint(0x4A7A72).tile(PeopleTiles.METAL).block(x - 0.035F, y - 0.13F, z - 0.02F, x + 0.035F, y - 0.02F, z + 0.02F, 0.01F, 0.0F, 0.0F, 0.0F, Tailor.ALL).tint(0xB08A50)
					.plain().box(x - 0.012F, y - 0.02F, z - 0.012F, x + 0.012F, y + 0.012F, z + 0.012F);
			case "keys" -> {
				t.tint(0xC8A860).plain();

				for (int i = 0; i < 3; i++) {
					t.box(x - 0.03F + i * 0.026F, y - 0.1F - i % 2 * 0.02F, z - 0.004F, x - 0.018F + i * 0.026F, y - 0.01F, z + 0.004F);
				}
			}
			case "rope" -> t.tint(0xC4AC80).cloth(PeopleTiles.ROPE, 0.3F).box(x - 0.055F, y - 0.17F, z - 0.02F, x - 0.025F, y, z + 0.02F).box(x + 0.025F, y - 0.17F, z - 0.02F, x + 0.055F, y, z + 0.02F)
					.box(x - 0.055F, y - 0.19F, z - 0.02F, x + 0.055F, y - 0.16F, z + 0.02F);
			case "hilt" -> t.tint(0xB8BABC).tile(PeopleTiles.METAL).box(x - 0.02F, y - 0.18F, z - 0.02F, x + 0.02F, y + 0.03F, z + 0.02F).tint(0x3A3430).plain().box(x - 0.023F, y - 0.14F, z - 0.023F,
					x + 0.023F, y - 0.07F, z + 0.023F).tint(0xC8A050).box(x - 0.024F, y - 0.03F, z - 0.024F, x + 0.024F, y - 0.01F, z + 0.024F);
			case "holster" -> t.tint(0x2E2622).cloth(PeopleTiles.LEATHER).block(x - 0.035F, y - 0.2F, z - 0.045F, x + 0.035F, y + 0.01F, z + 0.045F, 0.0F, 0.0F, 0.008F, 0.014F, Tailor.ALL)
					.tint(0x1C1A1A).plain().box(x - 0.018F, y + 0.01F, z - 0.02F, x + 0.018F, y + 0.07F, z + 0.028F);
			case "helmet" -> t.white().tile(InteriorAtlas.CREW_TROOPER_HELMET_SIDE).box(x - 0.1F, y - 0.26F, z - 0.13F, x + 0.1F, y - 0.03F, z + 0.12F).tile(InteriorAtlas.CREW_TROOPER_HELMET)
					.box(x - 0.1F, y - 0.26F, z - 0.13F, x + 0.1F, y - 0.03F, z + 0.121F, Tailor.FRONT);
			default -> throw new IllegalArgumentException(what);
		}

		t.all().white();
		return this;
	}

	FigureModel done() {
		return this.t.done();
	}

	static int white() {
		return InteriorAtlas.WHITE;
	}
}
