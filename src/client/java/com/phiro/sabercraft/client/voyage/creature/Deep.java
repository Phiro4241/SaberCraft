package com.phiro.sabercraft.client.voyage.creature;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.tiles.CreaturesTiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: the great singers of the deep fog, sixty blocks from brow to fluke, and their young.
 * Two horns curve from the brow like the arms of a harp; strings of light hang between them, and
 * when it sings the light runs from them down its flanks. Four pairs of long fins row one after
 * the other. Its place is the middle of its body.
 *
 * <p>Looks {@code singer} and {@code calf}. Acts: sing (or call), dive, look, sleep, thrash (caught),
 * nuzzle, dead. State of a calf: bit 1: a net round it, bit 2: only half of the net.
 */
final class Deep extends Beast {
	static final int NETTED = 1;
	static final int HALF = 2;

	private static final int SPINE = 0;
	private static final int SPINES = 7;
	private static final int NECK = SPINES;
	private static final int HEAD = NECK + 1;
	private static final int JAW = HEAD + 1;
	private static final int HORN = JAW + 1;
	private static final int HORNS = 4;
	private static final int FLUKE = HORN + 2 * HORNS;
	private static final int FIN = FLUKE + 4;
	private static final int PAIRS = 4;
	private static final int FINS = 3;
	private static final int SAIL = FIN + PAIRS * 2 * FINS;
	private static final int SAILS = 7;
	private static final int COUNT = SAIL + SAILS;

	private static final int SONG = 0;
	private static final int LINES = 1;
	private static final int EYES = 2;

	private static final int NET_FORE = 1;
	private static final int NET_AFT = 2;
	private static final int OPEN = 3;
	private static final int SHUT = 4;

	/** Along the body: where a ring of its trunk lies (a bone, z in it), its half breadth, over and under the middle. */
	private static final float[][] GROWN = {{6, -0.75F, 0.1F, 0.1F, 0.1F}, {6, -0.2F, 0.2F, 0.2F, 0.18F}, {5, -0.1F, 0.33F, 0.34F, 0.3F}, {4, -0.1F, 0.52F, 0.5F, 0.46F}, {3, -0.1F, 0.76F, 0.68F, 0.66F}, {2, -0.1F, 0.97F, 0.82F, 0.86F},
			{1, -0.05F, 1.08F, 0.9F, 1.0F}, {0, 0.1F, 1.08F, 0.9F, 1.02F}, {0, 0.75F, 0.98F, 0.84F, 0.94F}, {7, 0.35F, 0.86F, 0.74F, 0.8F}};
	private static final float[][] YOUNG = {{6, -0.75F, 0.1F, 0.1F, 0.1F}, {6, -0.2F, 0.22F, 0.22F, 0.2F}, {5, -0.1F, 0.4F, 0.4F, 0.38F}, {4, -0.1F, 0.66F, 0.62F, 0.62F}, {3, -0.1F, 0.94F, 0.86F, 0.9F}, {2, -0.1F, 1.14F, 1.02F, 1.12F},
			{1, -0.05F, 1.22F, 1.08F, 1.2F}, {0, 0.1F, 1.2F, 1.06F, 1.2F}, {0, 0.75F, 1.12F, 1.0F, 1.1F}, {7, 0.35F, 1.02F, 0.94F, 0.98F}};
	private static final float[] FIN_AT = {0.55F, -0.9F, -2.35F, -3.7F};
	private static final float[] FIN_LONG = {3.1F, 2.5F, 1.8F, 1.15F};

	private static Hide grown;
	private static Hide young;

	private final boolean calf;
	private final float[] lag = new float[SPINES];
	private float wave;
	private float sings;
	private float thrash;
	private float sleeps;
	private float nuzzles;
	private float bank;
	private float head;
	/** Its way up and its turning, as slowly as so much weight takes them on. */
	private float climbs;
	private float turns;
	private float effort;

	Deep(ActorView a) {
		super(a, COUNT);
		this.calf = a.model.equals("calf");
		// (Built ten units long.)
		this.size = this.calf ? 0.72F : 6.0F;

		if (this.calf && young == null) {
			young = make(YOUNG, true);
		} else if (!this.calf && grown == null) {
			grown = make(GROWN, false);
		}
	}

	@Override
	Hide hide() {
		return this.calf ? young : grown;
	}

	@Override
	float lightAt() {
		return 0.4F;
	}

	/** The grown one is so long that its middle can lie in the dark, or in the rock, while its head is in the light: the brighter of the two. */
	@Override
	int light(ActorView a) {
		int middle = super.light(a);

		if (this.calf || middle == -2) {
			return middle;
		}

		double x = a.x;
		double y = a.y;
		double z = a.z;
		double yaw = Math.toRadians(a.yaw);
		double pitch = Math.toRadians(a.pitch);
		double far = 21.0 * a.def.scale();
		a.x = x - Math.sin(yaw) * Math.cos(pitch) * far;
		a.y = y - Math.sin(pitch) * far;
		a.z = z + Math.cos(yaw) * Math.cos(pitch) * far;
		int head = super.light(a);
		a.x = x;
		a.y = y;
		a.z = z;
		return Math.max(middle & 0xFFFF, head & 0xFFFF) | Math.max(middle >> 16, head >> 16) << 16;
	}

	private static Hide make(float[][] trunk, boolean calf) {
		int back = calf ? 0x7FA2B6 : 0x5C7A92;
		int belly = calf ? 0xF2F4EE : 0xD6DEDC;
		int light = calf ? 0x9CF4F0 : 0x74DCEC;
		int song = 0xFFD88A;
		return Sculptor.make(s -> {
			int n = calf ? s.fine(16, 10, 6) : s.fine(24, 14, 8);
			s.tile(CreaturesTiles.DEEP_HIDE).tint(back, belly).solid().wave(0.0F, 0.1F);
			Sculptor.Tube body = s.tube(n, calf ? 1.6F : 0.9F).over(calf ? 2.0F : 3.0F).tip(SPINE + 6, 0.0F, 0.0F, -1.05F);

			for (int i = 0; i < trunk.length; i++) {
				float[] r = trunk[i];

				if (s.near() && i > 1 && trunk[i - 1][0] != r[0]) {
					// (One more between two joints: it bends softly.)
					float[] q = trunk[i - 1];
					body.ring(SPINE + (int) q[0], 0.0F, 0.0F, q[1] + 0.52F, (q[2] * 0.55F + r[2] * 0.45F), q[3] * 0.55F + r[3] * 0.45F, q[4] * 0.55F + r[4] * 0.45F);
				}

				body.ring(SPINE + (int) r[0], 0.0F, 0.0F, r[1], r[2], r[3], r[4], i % 2 == 0 ? 0.97F : 1.0F);
			}

			float k = calf ? 1.18F : 1.0F;
			body.ring(HEAD, 0.0F, 0.0F, -0.32F, 0.77F * k, 0.66F * k, 0.62F * k).ring(HEAD, 0.0F, -0.03F, 0.12F, 0.6F * k, 0.45F * k, 0.5F * k).done();
			head(s, back, belly, light, song, k, calf);

			// Grooves under the throat and the breast.
			s.tile(CreaturesTiles.DEEP_BELLY).tint(belly, Sculptor.shade(belly | 0xFF000000, 0.94F));
			int from = body.rings() / 2 - 1;
			body.stripe(122.0F, 180.0F, 0.006F, 1.1F, from, body.rings() - 1);
			body.stripe(180.0F, 238.0F, 0.006F, 1.1F, from, body.rings() - 1);

			// Three lines of light along each flank, the song in the middle one.
			s.tile(CreaturesTiles.GLOW_DOTS).glow(LINES, light, 0.95F);
			body.stripes(38.0F, 54.0F, 0.03F, 1.1F, 1, body.rings() - 2);
			body.stripes(100.0F, 115.0F, 0.03F, 0.9F, 1, body.rings() - 2);
			s.tile(CreaturesTiles.GLOW_LINE).glow(SONG, song);
			body.stripes(66.0F, 86.0F, 0.035F, 1.5F, 1, body.rings() - 2);
			// Lamps on the song's line: what is left of it in thick fog.
			s.tile(PeopleTiles.GLOW_SOFT).glow(SONG, song, 0.8F).both(true);

			for (int i = 2; i < trunk.length - 1; i++) {
				float[] r = trunk[i];
				float size = (calf ? 0.13F : 0.3F) * (0.4F + r[2] * 0.6F);
				s.wave(i * 0.09F, 0.0F);
				s.picture(SPINE + (int) r[0], r[2] * 1.03F, r[3] * 0.24F, r[1], 1.0F, 0.2F, 0.0F, size, size);
				s.picture(SPINE + (int) r[0], -r[2] * 1.03F, r[3] * 0.24F, r[1], -1.0F, 0.2F, 0.0F, size, size);
			}

			s.solid().wave(0.0F, 0.1F);

			for (int i = 0; i < PAIRS; i++) {
				if (!calf || i < 3) {
					fin(s, i, 1, back, belly, light, calf);
					fin(s, i, -1, back, belly, light, calf);
				}
			}

			sails(s, trunk, back, light);
			fluke(s, back, belly, light);

			if (calf) {
				net(s, trunk);
			} else if (s.mid()) {
				growth(s, trunk);
			}
		});
	}

	private static void head(Sculptor s, int back, int belly, int light, int song, float k, boolean calf) {
		int n = calf ? s.fine(14, 9, 6) : s.fine(20, 12, 7);
		s.tile(CreaturesTiles.DEEP_HIDE).tint(back, Sculptor.mix(back, belly, 0.6F)).solid();
		// A broad flat brow that ends in a blunt edge.
		Sculptor.Tube skull = s.tube(n, 0.9F).over(calf ? 1.0F : 2.0F).ring(HEAD, 0.0F, 0.0F, -0.35F, 0.7F * k, 0.6F * k, 0.4F * k, 0.95F).ring(HEAD, 0.0F, 0.0F, 0.1F, 0.82F * k, 0.66F * k, 0.36F * k).ring(HEAD, 0.0F, -0.02F, 0.6F, 0.8F * k, 0.56F * k, 0.28F * k)
				.ring(HEAD, 0.0F, -0.06F, 1.1F, 0.68F * k, 0.4F * k, 0.2F * k).ring(HEAD, 0.0F, -0.1F, 1.5F, 0.5F * k, 0.24F * k, 0.14F * k).ring(HEAD, 0.0F, -0.13F, 1.68F, 0.3F * k, 0.1F * k, 0.08F * k, 0.92F).done().caps(false, true);
		s.tile(CreaturesTiles.MAW).tint(0xFFFFFF);
		skull.stripe(118.0F, 242.0F, 0.006F, 0.7F, 1, skull.rings() - 1);
		s.tile(CreaturesTiles.DEEP_BELLY).tint(Sculptor.mix(back, belly, 0.7F), belly);
		Sculptor.Tube jaw = s.tube(n, 0.9F).ring(JAW, 0.0F, 0.0F, -0.35F, 0.68F * k, 0.1F, 0.42F * k, 0.95F).ring(JAW, 0.0F, 0.0F, 0.2F, 0.8F * k, 0.1F, 0.4F * k).ring(JAW, 0.0F, 0.0F, 0.75F, 0.72F * k, 0.08F, 0.32F * k).ring(JAW, 0.0F, 0.02F, 1.25F, 0.52F * k, 0.06F, 0.22F * k)
				.ring(JAW, 0.0F, 0.05F, 1.56F, 0.26F * k, 0.05F, 0.1F * k).done().caps(false, true);
		s.tile(CreaturesTiles.MAW).tint(0xFFD8D8);
		jaw.stripe(-70.0F, 70.0F, 0.006F, 0.7F, 0, jaw.rings() - 1);
		s.tile(CreaturesTiles.GLOW_DOTS).glow(LINES, light, 0.8F);
		skull.stripes(98.0F, 110.0F, 0.012F, 0.6F, 1, skull.rings() - 1);

		for (int side = 1; side >= -1; side -= 2) {
			// The eye, low behind the corner of its mouth, folds of skin round it.
			float x = side * 0.8F * k;
			float r = calf ? 0.125F : 0.085F;
			s.tile(CreaturesTiles.DEEP_HIDE).tint(Sculptor.shade(back | 0xFF000000, 0.78F)).solid().ball(HEAD, x * 0.96F, 0.03F, 0.32F, r * 1.05F, r * 1.75F, r * 1.95F, s.fine(12, 8, 5), s.fine(7, 5, 3));
			s.when(OPEN).tile(CreaturesTiles.EYE_DEEP).tint(0xFFFFFF).picture(HEAD, x * 0.96F + side * r * 1.1F, 0.035F, 0.35F, side, 0.05F, 0.22F, r, r);
			s.tile(PeopleTiles.GLOW_SOFT).glow(EYES, 0xFFD896, 0.55F).picture(HEAD, x * 0.96F + side * r * 1.2F, 0.035F, 0.35F, side, 0.05F, 0.22F, r * 1.9F, r * 1.9F);
			s.when(SHUT).plain().tint(0x1C2830).solid().picture(HEAD, x * 0.96F + side * r * 1.1F, 0.02F, 0.35F, side, 0.05F, 0.22F, r, r * 0.1F).when(0);

			// The horn: root to tip, four pieces, curving out, up and to each other again.
			int horn = HORN + (side > 0 ? 0 : HORNS);
			float l = calf ? 0.24F : 0.62F;
			float w = calf ? 0.11F : 0.15F;
			s.tile(CreaturesTiles.LIMESTONE).tint(0xF2EAD6, 0xA8A692).solid();
			Sculptor.Tube t = s.tube(s.fine(9, 6, 4), 0.7F).ring(horn, -0.2F, w * 1.25F);

			for (int i = 0; i < HORNS; i++) {
				t.ring(horn + i, 0.0F, w * (1.0F - i * 0.2F));

				if (s.near()) {
					t.ring(horn + i, l * 0.5F, w * (0.92F - i * 0.2F));
				}
			}

			t.tip(horn + HORNS - 1, 0.0F, 0.0F, l * 1.15F).done();
		}

		// The strings between them, light and nothing else.
		float l = calf ? 0.24F : 0.62F;
		int strings = s.fine(5, 4, 3);
		s.tile(CreaturesTiles.GLOW_LINE).glow(SONG, song).both(true);

		for (int i = 0; i < strings; i++) {
			int bone = 1 + i * (HORNS - 1) / Math.max(1, strings);
			float z = (i * (float) (HORNS - 1) / strings - (bone - 1)) * l;
			float h = calf ? 0.035F : 0.12F;
			s.wave(-0.12F * (strings - i), 0.0F);
			s.fin(1).ray(HORN + bone, 0.0F, h, z, 0.0F, -h, z).ray(HORN + HORNS + bone, 0.0F, h, z, 0.0F, -h, z).done();
			s.fin(1).ray(HORN + bone, 0.0F, 0.0F, z + h, 0.0F, 0.0F, z - h).ray(HORN + HORNS + bone, 0.0F, 0.0F, z + h, 0.0F, 0.0F, z - h).done();
		}

		s.solid().wave(0.0F, 0.1F);
	}

	private static void fin(Sculptor s, int pair, int side, int back, int belly, int light, boolean calf) {
		int bone = FIN + pair * 2 * FINS + (side > 0 ? 0 : FINS);
		float l = FIN_LONG[pair] * (calf ? 0.72F : 1.0F) / FINS;
		float c = 0.62F * (1.0F - pair * 0.16F);
		int edge = Sculptor.mix(back, belly, 0.35F);
		int parts = s.fine(4, 2, 1);
		s.wave(0.2F + pair * 0.13F, 0.05F);

		for (int face = 1; face >= -1; face -= 2) {
			int f = face;
			boolean flip = side * face < 0;
			s.tile(CreaturesTiles.DEEP_HIDE).tint(face > 0 ? back : edge, face > 0 ? edge : belly).solid();
			// A long oar: thick at the fore edge, its after edge drawn out into cloth.
			s.surface(s.fine(4, 3, 2), FINS * parts, 1.0F, 3.0F, (u, v, out) -> {
				float w = flip ? 1.0F - u : u;
				float x = v * FINS;
				int part = Math.min(FINS - 1, (int) (x - 1.0E-4F));
				float chord = c * (0.62F + 0.6F * Mth.sin(Mth.PI * Math.min(1.0F, v * 0.8F + 0.12F))) * (1.0F - 0.72F * v * v);
				out[0] = side * (x - part) * l;
				out[1] = f * 0.1F * (1.0F - v * 0.85F) * Mth.sin(Mth.PI * Mth.clamp(0.06F + w * 0.9F, 0.0F, 1.0F));
				out[2] = chord * (0.42F - w) - 0.42F * v * v;
				out[3] = bone + part;
			});
		}

		if (s.mid()) {
			s.tile(CreaturesTiles.RAY_VEIL).tint(Sculptor.mix(back, light, 0.2F), Sculptor.mix(back, light, 0.7F)).glass(0.6F, 0.35F);
			Sculptor.Fin veil = s.fin(1);

			for (int i = 0; i <= FINS * 2; i++) {
				float v = Math.min(0.985F, i / (FINS * 2.0F));
				int part = Math.min(FINS - 1, (int) (v * FINS));
				float x = (v * FINS - part) * l;
				float chord = c * (0.62F + 0.6F * Mth.sin(Mth.PI * Math.min(1.0F, v * 0.8F + 0.12F))) * (1.0F - 0.72F * v * v);
				float z = chord * -0.58F - 0.42F * v * v;
				veil.ray(bone + part, side * x, 0.0F, z + 0.02F, side * (x + 0.03F), 0.0F, z - 0.32F * (1.0F - 0.4F * v) - (i % 2) * 0.07F);
			}

			veil.done(2.0F);
			s.tile(CreaturesTiles.GLOW_VEIN).glow(LINES, light, 0.65F);
			s.surface(3, FINS, 1.0F, 1.0F, (u, v, out) -> {
				float w = side > 0 ? u : 1.0F - u;
				float x = v * FINS * 0.96F;
				int part = Math.min(FINS - 1, (int) (x - 1.0E-4F));
				float chord = c * (0.62F + 0.6F * Mth.sin(Mth.PI * Math.min(1.0F, v * 0.8F + 0.12F))) * (1.0F - 0.72F * v * v);
				out[0] = side * (x - part) * l;
				out[1] = 0.1F * (1.0F - v * 0.85F) * Mth.sin(Mth.PI * Mth.clamp(0.06F + w * 0.9F, 0.0F, 1.0F)) + 0.012F;
				out[2] = chord * (0.4F - w * 0.94F) - 0.42F * v * v;
				out[3] = bone + part;
			});
		}

		s.solid();
	}

	/** A row of sails down its back, each on a ray of its own. */
	private static void sails(Sculptor s, float[][] trunk, int back, int light) {
		float[] high = {0.4F, 0.72F, 0.86F, 0.78F, 0.62F, 0.42F, 0.26F};
		s.tile(CreaturesTiles.FIN).tint(back, Sculptor.mix(back, light, 0.65F)).glass(0.86F, 0.5F).wave(0.0F, 0.1F);
		Sculptor.Fin f = s.fin(1);

		for (int i = 0; i < SAILS; i++) {
			f.ray(SAIL + i, 0.0F, -0.06F, 0.0F, 0.0F, high[i], 0.0F);
		}

		f.done(3.0F);

		if (s.mid()) {
			s.tile(CreaturesTiles.SHIN).tint(Sculptor.shade(back | 0xFF000000, 0.8F)).solid();

			for (int i = 0; i < SAILS; i++) {
				s.spike(SAIL + i, 0.0F, -0.08F, 0.0F, 0.0F, high[i] + 0.06F, -0.02F, 0.035F, s.fine(5, 4, 3));
			}
		}
	}

	private static void fluke(Sculptor s, int back, int belly, int light) {
		for (int side = 1; side >= -1; side -= 2) {
			int bone = FLUKE + (side > 0 ? 0 : 2);
			s.tile(CreaturesTiles.DEEP_HIDE).tint(back, Sculptor.mix(back, belly, 0.3F)).leaf();
			s.fin(s.fine(2, 1, 1)).ray(bone, 0.0F, 0.02F, 0.25F, 0.0F, 0.0F, -0.35F).ray(bone, side * 0.45F, 0.02F, 0.12F, side * 0.4F, 0.0F, -0.42F).ray(bone + 1, 0.0F, 0.015F, -0.06F, 0.0F, 0.0F, -0.52F)
					.ray(bone + 1, side * 0.5F, 0.01F, -0.34F, side * 0.55F, 0.0F, -0.68F).ray(bone + 1, side * 0.95F, 0.0F, -0.8F, side * 1.0F, 0.0F, -0.9F).done();
			s.tile(CreaturesTiles.RAY_VEIL).tint(Sculptor.mix(back, light, 0.2F), Sculptor.mix(back, light, 0.75F)).glass(0.6F, 0.3F);
			s.fin(1).ray(bone, 0.0F, 0.0F, -0.34F, 0.0F, 0.0F, -0.62F).ray(bone, side * 0.4F, 0.0F, -0.41F, side * 0.38F, 0.0F, -0.8F).ray(bone + 1, 0.0F, 0.0F, -0.51F, side * -0.02F, 0.0F, -0.96F)
					.ray(bone + 1, side * 0.55F, 0.0F, -0.67F, side * 0.55F, 0.0F, -1.12F).ray(bone + 1, side * 1.0F, 0.0F, -0.89F, side * 1.05F, 0.0F, -1.22F).done(2.0F);

			if (s.mid()) {
				s.tile(CreaturesTiles.GLOW_DOTS).glow(LINES, light).both(true).wave(1.0F, 0.0F);
				s.fin(1).ray(bone, 0.0F, 0.04F, 0.2F, 0.0F, 0.04F, 0.12F).ray(bone, side * 0.45F, 0.04F, 0.08F, side * 0.44F, 0.04F, 0.0F).ray(bone + 1, 0.0F, 0.035F, -0.1F, 0.0F, 0.035F, -0.18F)
						.ray(bone + 1, side * 0.5F, 0.03F, -0.38F, side * 0.48F, 0.03F, -0.46F).ray(bone + 1, side * 0.9F, 0.02F, -0.78F, side * 0.88F, 0.02F, -0.84F).done(3.0F);
			}
		}

		s.solid().wave(0.0F, 0.1F);
	}

	/** Old age: a crust of shells along its back and behind the brow. */
	private static void growth(Sculptor s, float[][] trunk) {
		for (int i = 0; i < s.fine(46, 18, 0); i++) {
			float[] r = trunk[3 + i % 6];
			float a = (Sculptor.hash(i, 1) - 0.5F) * 2.2F;
			float z = r[1] + (Sculptor.hash(i, 2) - 0.3F) * 0.6F;
			float x = Mth.sin(a) * r[2] * 0.985F;
			float y = Mth.cos(a) * r[3] * 0.985F;
			float h = 0.03F + Sculptor.hash(i, 3) * 0.05F;
			s.tile(CreaturesTiles.CORAL).tint(i % 5 == 0 ? 0xE0B098 : 0xE4E2D2, 0x9A9A8C).solid();
			s.spike(SPINE + (int) r[0], x, y, z, x * (1.0F + h), y * (1.0F + h * 1.1F), z, h * 0.9F, s.fine(6, 4, 3));
		}
	}

	/** The net it swam into: fore and after half, floats on its rope. */
	private static void net(Sculptor s, float[][] trunk) {
		int n = s.fine(12, 9, 6);

		for (int half = 0; half < 2; half++) {
			s.when(half == 0 ? NET_FORE : NET_AFT).tile(CreaturesTiles.NET).tint(0xFFFFFF, 0xC4BC9C).leaf();
			Sculptor.Tube t = s.tube(n, 0.8F).over(3.0F);
			int from = half == 0 ? 5 : 3;

			for (int i = from; i <= from + (half == 0 ? 3 : 2); i++) {
				float[] r = trunk[i];
				t.ring(SPINE + (int) r[0], 0.0F, -0.02F, r[1], r[2] + 0.05F + 0.03F * (i % 2), r[3] + 0.05F, r[4] + 0.09F);
			}

			t.done();
			s.plain().tint(0xD9774A, 0x9A4A30).solid();

			for (int i = 0; i < 5; i++) {
				float[] r = trunk[from + (half == 0 ? 3 : 0)];
				float a = (i - 2) * 0.6F;
				s.ball(SPINE + (int) r[0], Mth.sin(a) * (r[2] + 0.1F), Mth.cos(a) * (r[3] + 0.1F), r[1], 0.085F, 0.085F, 0.085F, s.fine(8, 6, 4), s.fine(5, 4, 3));
			}

			s.when(0);
		}

		// A rope that hangs from it.
		s.when(NET_FORE).tile(CreaturesTiles.NET).tint(0xE0D8B8).leaf();
		s.fin(1).ray(SPINE + 1, 0.9F, -0.9F, 0.2F, 1.05F, -1.7F, 0.0F).ray(SPINE + 1, 0.5F, -1.2F, -0.1F, 0.45F, -2.1F, -0.4F).ray(SPINE + 2, 0.3F, -1.1F, 0.0F, 0.2F, -1.7F, -0.5F).done();
		s.when(0).solid();
	}

	// --- Its life -----------------------------------------------------------------------------------------------------

	@Override
	void pose(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		boolean lives = !this.dead;
		int state = a.state();
		float slow = this.calf ? 1.0F : 0.36F;
		this.sings = this.to(this.sings, lives && (this.does("sing") || this.does("call")), 0.9F * slow + 0.2F, 0.7F * slow);
		this.thrash = this.to(this.thrash, lives && this.does("thrash"), 2.0F, 1.4F);
		this.sleeps = this.to(this.sleeps, lives && this.does("sleep"), 0.6F, 0.8F);
		this.nuzzles = this.to(this.nuzzles, lives && this.does("nuzzle"), 1.4F, 1.4F);
		float go = Math.min(1.0F, this.speed * (this.calf ? 0.5F : 1.6F));
		this.effort = this.calf ? go : ease(this.effort, go, dt * 0.6F);
		go = this.effort;
		this.wave += dt * (this.calf ? 1.5F + go * 1.8F + this.thrash * 5.0F : 0.55F + go * 0.45F);
		// (Sixty blocks of it: a degree more in the middle is half a block at the brow. So it never takes anything on at once.)
		this.climbs = this.calf ? this.rise : ease(this.climbs, Mth.clamp(this.rise, -0.4F, 0.4F), dt * 0.7F);
		this.turns = this.calf ? this.turn : ease(this.turns, Mth.clamp(this.turn, -12.0F, 12.0F), dt * 0.9F);
		this.bank = ease(this.bank, Mth.clamp(this.turns * (this.calf ? 0.3F : 2.2F), -30.0F, 30.0F), dt * (this.calf ? 2.0F : 0.6F));
		float strong = (0.35F + go * 0.65F + this.thrash * 0.7F) * (1.0F - this.sleeps * 0.6F) * (1.0F - this.down);
		float bend = Mth.clamp(-this.turns * (this.calf ? 0.1F : 0.8F), -9.0F, 9.0F);
		Bones b = this.bones;
		float net = this.calf && (state & NETTED) != 0 ? 1.0F : 0.0F;
		b.one(SPINE, 0.0F, sin(t * 0.5F * slow + this.own(1) * 6.0F) * 0.14F - sin(this.wave) * 0.08F * strong, 0.9F);
		b.pitch(SPINE, sin(this.wave + 0.5F) * 3.2F * strong - (this.calf ? Mth.clamp(this.rise * 14.0F, -28.0F, 28.0F) : Mth.clamp(this.climbs * 30.0F, -12.0F, 12.0F)) + this.thrash * sin(t * 5.3F) * 7.0F);
		b.roll(SPINE, this.bank + sin(t * 0.33F * slow + this.own(2) * 6.0F) * 4.0F + this.thrash * sin(t * 4.1F + 1.0F) * 16.0F + this.down * 60.0F + this.nuzzles * 14.0F);
		b.yaw(SPINE, this.thrash * sin(t * 3.7F) * 10.0F);

		for (int i = 1; i < SPINES; i++) {
			this.lag[i] = ease(this.lag[i], i == 1 ? bend : this.lag[i - 1], dt * (this.calf ? 5.0F : 1.2F));
			b.child(SPINE + i - 1, SPINE + i, 0.0F, 0.0F, i == 1 ? -0.95F : -0.93F);
			b.pitch(SPINE + i, sin(this.wave - i * 0.62F) * (2.0F + i * 1.7F) * strong);
			b.yaw(SPINE + i, -this.lag[i] + this.thrash * sin(t * 5.0F - i * 0.8F) * 9.0F);
		}

		float look = headYaw(a, 40.0F) * (this.calf ? 1.0F : 0.5F);
		this.head = ease(this.head, look, dt * (this.calf ? 3.0F : 0.5F));
		b.child(SPINE, NECK, 0.0F, 0.0F, 0.95F);
		b.yaw(NECK, -this.head * 0.45F + bend * 0.8F);
		b.pitch(NECK, sin(this.wave + 1.1F) * -2.4F * strong - this.sings * 7.0F);
		b.child(NECK, HEAD, 0.0F, 0.0F, 0.95F);
		b.yaw(HEAD, -this.head * 0.55F + bend + this.nuzzles * sin(t * 1.6F) * 14.0F);
		b.pitch(HEAD, sin(this.wave + 1.5F) * -2.0F * strong - this.sings * 10.0F + Mth.clamp(a.headPitch, -25.0F, 25.0F) * 0.7F + this.nuzzles * 9.0F);
		b.child(HEAD, JAW, 0.0F, this.calf ? -0.24F : -0.2F, 0.05F);
		b.pitch(JAW, 1.5F + this.sings * (13.0F + 5.0F * sin(t * 1.7F * (0.4F + slow))) + this.thrash * (8.0F + 8.0F * sin(t * 4.0F)) + sin(t * 0.4F) * 1.0F);

		for (int i = 0; i < 2; i++) {
			float s = i == 0 ? 1.0F : -1.0F;
			int horn = HORN + i * HORNS;
			b.child(HEAD, horn, s * 0.42F, this.calf ? 0.6F : 0.44F, 0.05F);
			b.yaw(horn, s * 46.0F);
			b.pitch(horn, -62.0F);

			for (int j = 1; j < HORNS; j++) {
				b.child(horn + j - 1, horn + j, 0.0F, 0.0F, this.calf ? 0.24F : 0.62F);
				// Up, and in again towards each other: a crescent.
				b.yaw(horn + j, s * -27.0F);
				b.pitch(horn + j, j == 1 ? -8.0F : 4.0F);
			}

			int fluke = FLUKE + i * 2;
			b.child(SPINE + 6, fluke, s * 0.04F, 0.0F, -0.85F);
			b.pitch(fluke, sin(this.wave - 4.6F) * 17.0F * strong);
			b.roll(fluke, s * (4.0F + sin(this.wave - 4.3F) * 7.0F * strong));
			b.child(fluke, fluke + 1, s * 0.82F, 0.0F, 0.0F);
			b.pitch(fluke + 1, sin(this.wave - 5.3F) * 15.0F * strong);
			b.roll(fluke + 1, s * sin(this.wave - 5.0F) * 14.0F * strong);
		}

		this.fins(t, strong, net);
		int[] on = {0, 0, 1, 2, 3, 4, 5};
		float[] z = {0.62F, -0.1F, -0.15F, -0.15F, -0.15F, -0.15F, -0.1F};
		float[][] trunk = this.calf ? YOUNG : GROWN;
		float[] up = {trunk[8][3], trunk[7][3], trunk[6][3], trunk[5][3], trunk[4][3], trunk[3][3], trunk[2][3]};

		for (int i = 0; i < SAILS; i++) {
			b.child(SPINE + on[i], SAIL + i, 0.0F, up[i] * 0.97F, z[i]);
			b.pitch(SAIL + i, -34.0F + this.sings * 16.0F + sin(this.wave * 0.8F - i * 0.6F) * 6.0F);
			b.roll(SAIL + i, sin(t * 0.7F * (0.5F + slow * 0.5F) - i * 0.7F) * 7.0F + this.thrash * sin(t * 6.0F - i) * 12.0F);
			b.scale(SAIL + i, 1.0F, this.calf ? 0.66F : 1.0F, 1.0F);
		}

		boolean shut = this.sleeps > 0.6F || this.down > 0.6F || this.now(4, 7.0F, this.calf ? 0.25F : 0.7F) > 0.35F;
		Hide.Look l = this.look;
		l.groups = 1 | (net > 0.0F ? 1 << NET_FORE | ((state & HALF) == 0 ? 1 << NET_AFT : 0) : 0) | 1 << (shut ? SHUT : OPEN);
		float dim = 1.0F - this.down * 0.9F;
		l.bright[SONG] = (0.62F + this.sings * 0.38F) * dim;
		l.deep[SONG] = 0.6F;
		l.rate[SONG] = 0.16F + this.sings * 0.22F;
		l.bright[LINES] = Math.min(1.0F, 0.82F + this.sings * 0.18F + this.thrash * 0.18F) * (1.0F - this.sleeps * 0.4F) * dim;
		l.deep[LINES] = 0.6F;
		l.rate[LINES] = (this.calf ? 0.4F : 0.13F) + this.thrash * 0.9F;
		l.bright[EYES] = shut ? 0.0F : dim;
	}

	private void fins(float t, float strong, float net) {
		Bones b = this.bones;
		float[][] trunk = this.calf ? YOUNG : GROWN;

		for (int pair = 0; pair < PAIRS; pair++) {
			// Which piece of its back it grows from.
			float at = FIN_AT[pair];
			int piece = at > -0.4F ? 0 : Math.min(SPINES - 1, Math.round((-at) / 0.93F));
			float z = at > -0.4F ? 0.3F : at + 0.93F * piece;
			float[] r = trunk[Math.max(0, 7 - piece)];
			float l = FIN_LONG[pair] * (this.calf ? 0.72F : 1.0F) / FINS;

			for (int i = 0; i < 2; i++) {
				float s = i == 0 ? 1.0F : -1.0F;
				int bone = FIN + pair * 2 * FINS + i * FINS;
				float beat = this.wave * 0.72F - pair * 0.95F;
				float free = 1.0F - net * (pair < 2 ? 0.7F : 0.0F);
				b.child(SPINE + piece, bone, s * r[2] * 0.86F, -r[4] * 0.34F, z);
				b.yaw(bone, s * (17.0F + sin(beat + 1.4F) * 15.0F * strong * free + net * (pair < 2 ? 36.0F : 0.0F)));
				b.roll(bone, s * (-15.0F + sin(beat) * 22.0F * (0.35F + strong * 0.75F) * free + this.bank * -0.2F * s - net * (pair < 2 ? 30.0F : 0.0F) + this.thrash * sin(t * 7.0F + pair + i * 2.0F) * 16.0F));
				b.pitch(bone, sin(beat + 1.7F) * 17.0F * strong * free);

				for (int j = 1; j < FINS; j++) {
					b.child(bone + j - 1, bone + j, s * l, 0.0F, 0.0F);
					b.roll(bone + j, s * (sin(beat - j * 0.7F) * 19.0F * (0.35F + strong * 0.75F) * free + 3.0F));
					b.pitch(bone + j, sin(beat + 1.1F - j * 0.7F) * 9.0F * strong);
				}
			}
		}
	}
}
