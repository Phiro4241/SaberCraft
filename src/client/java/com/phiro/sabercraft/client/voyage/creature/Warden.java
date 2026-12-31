package com.phiro.sabercraft.client.voyage.creature;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.CreaturesTiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.figure.Figures;
import com.phiro.sabercraft.client.voyage.figure.Sparks;

/**
 * Phase 34: the machine that keeps a hall: a bell of white enamel that hangs from a carriage on
 * rails, six arms of three joints each folded round it like the legs of a spider, one large eye in
 * its mouth behind the ribs of a small cage. Its place is the point straight under its eye's rim;
 * on the rails the state says how far over that the rail runs, on the floor it walks on its arms.
 *
 * <p>State bits: 1 fallen to the floor; 2 and 4 its mood (0 calm, 1 watchful, 2 angry, 3 failing);
 * 8 the eye lies open (its shutters are gone); 16 and 32 how badly it is damaged (0..3); 64 the
 * cage is shut round the eye; 128 its field pulls; 1 &lt;&lt; (8 + n) arm n (0..5) is torn off. What
 * it holds on to: {@code rail:<y>}, the height of its rail in the place it is in; nothing: no rail.
 *
 * 1 &lt;&lt; 14 its beams turn to the left (else to the right).
 *
 * <p>Acts: scan, sleep, wake, windup/strike of low, high (beams from two arms, amber at the height of
 * the ankle, blue at that of the breast; thin ones run ahead of them the way they will turn), gaze (one
 * out of its eye, along yaw and head pitch), pull, throw, slam, stab, spin, fall, shake; stagger, open, dead.
 */
final class Warden extends Beast {
	static final int FLOOR = 1;
	static final int MOOD = 2;
	static final int BARE = 8;
	static final int DAMAGE = 16;
	static final int CAGED = 64;
	static final int PULLS = 128;
	static final int ARM = 8;
	static final int LEFT = 1 << 14;

	private static final int HUB = 0;
	private static final int RING = 1;
	private static final int EYE = 2;
	private static final int LID = 3;
	/** Its carriage and the pieces of the mast it hangs on. */
	private static final int CARRIAGE = 5;
	private static final int MAST = 6;
	private static final int RIB = 9;
	private static final int RIBS = 8;
	private static final int LIMB = RIB + RIBS;
	private static final int ARMS = 6;
	private static final int PARTS = 4;
	private static final int BEAM = LIMB + ARMS * PARTS;
	private static final int FLAP = BEAM + 2;
	private static final int SWIRL = FLAP + 3;
	/** The beam out of its eye; and what runs ahead of the two others: so many for each. */
	private static final int GAZE = SWIRL + 1;
	private static final int GHOST = GAZE + 1;
	private static final int GHOSTS = 3;
	private static final int COUNT = GHOST + 2 * GHOSTS;

	private static final float UPPER = 1.55F;
	private static final float LOWER = 1.75F;
	private static final float HAND = 0.6F;
	/** How long its beams are drawn. */
	private static final float REACH = 15.0F;
	private static final float FAR = 24.0F;
	private static final int AMBER = 0xFF9A2C;
	private static final int BLUE = 0x4FB4FF;
	private static final int CRIMSON = 0xFF2E3C;

	private static final int CALM = 0;
	private static final int ALERT = 1;
	private static final int ANGRY = 2;
	private static final int SLITS = 3;
	private static final int TIPS = 4;
	private static final int BEAMS = 5;
	private static final int FIELD = 6;
	private static final int WOUNDS = 7;
	private static final int RAGE = 8;
	private static final int HIGHS = 9;
	private static final int GAZES = 10;
	private static final int AHEAD = 11;
	private static final int AHEAD_HIGH = 12;
	private static final int TIPS_HIGH = 13;

	private static final int HUNG = 1;
	private static final int SHUTTERS = 2;
	private static final int WHOLE = 3;
	private static final int CORE = 6;
	private static final int ARMED = 9;
	private static final int STUMP = 15;

	private static Hide hide;

	private final Feet feet;
	private final float[] tip = new float[ARMS * 3];
	private float falls;
	private float calm;
	private float alert;
	private float angry;
	private float failing;
	private float opens;
	private float cage;
	private float pull;
	private float beam;
	private float lines;
	private float gaze;
	private float line;
	private boolean high;
	/** How far its beams go before they meet something: left, right, out of its eye. */
	private final float[] far = {REACH, REACH, FAR};
	private final float[] ends = new float[9];
	private float spin;
	private float sag;
	private float rail;
	private float ground = -9.0F;
	private String held = "";
	private double railY = Double.NaN;
	private float lookX;
	private float lookY;
	private float swingX;
	private float swingZ;
	private float speedX;
	private float speedZ;
	private float flaps;

	Warden(ActorView a) {
		super(a, COUNT);
		this.size = 1.2F;
		float[] x = new float[ARMS];
		float[] z = new float[ARMS];
		float[] turn = new float[ARMS];

		for (int i = 0; i < ARMS; i++) {
			x[i] = Mth.sin(angle(i)) * 2.35F;
			z[i] = Mth.cos(angle(i)) * 2.35F;
			turn[i] = (i % 2) * 0.5F + (i / 2) * 0.05F;
		}

		this.feet = new Feet(x, z, turn);

		if (hide == null) {
			hide = make();
		}
	}

	/** Round the bell: two before (left, right), two beside, two behind. */
	private static float angle(int arm) {
		float side = arm % 2 == 0 ? 1.0F : -1.0F;
		return side * (30.0F + arm / 2 * 60.0F) * Mth.DEG_TO_RAD;
	}

	@Override
	Hide hide() {
		return hide;
	}

	@Override
	float lightAt() {
		return 1.0F;
	}

	// --- How it is built ------------------------------------------------------------------------------------------------

	private static Hide make() {
		return Sculptor.make(s -> {
			int n = s.fine(20, 12, 8);
			// The bell: three rings of enamel over a dark core. (Its tubes stand upright: z of these bones is up.)
			s.tile(CreaturesTiles.WARD_DARK).tint(0xC8CCD4).solid();
			s.tube(n, 0.8F).ring(RING, -0.42F, 0.62F, 0.7F).ring(RING, -0.3F, 0.84F).ring(RING, 0.3F, 0.86F).ring(RING, 0.62F, 0.6F).ring(RING, 0.92F, 0.34F).ring(RING, 1.05F, 0.3F, 0.7F).done().caps(true, true);
			shell(s, n);
			crown(s);

			for (int side = 0; side < 2; side++) {
				int lid = LID + side;
				float d = side == 0 ? 1.0F : -1.0F;
				// Shutters over the eye, like lids.
				s.when(SHUTTERS).tile(CreaturesTiles.WARD_SHELL).tint(0xDCE0E6, 0x9CA2AC).both(true);
				s.surface(s.fine(10, 7, 4), s.fine(4, 3, 2), 2.0F, 1.0F, (u, v, out) -> {
					float az = (u - 0.5F) * 2.7F;
					float po = v * 1.5F;
					out[0] = Mth.sin(az) * Mth.cos(po - 0.06F) * 0.47F;
					out[1] = d * Mth.sin(po - 0.06F) * 0.47F;
					out[2] = Mth.cos(az) * Mth.cos(po - 0.06F) * 0.47F;
					out[3] = lid;
				});
				s.when(0).solid();
			}

			eye(s);

			for (int i = 0; i < RIBS; i++) {
				// The ribs: a cage that shuts under the eye.
				int bone = RIB + i;
				s.tile(CreaturesTiles.WARD_ROD).tint(0xD4D8E0, 0x8C929C).solid();
				s.tube(s.fine(6, 5, 3), 0.5F).ring(bone, 0.0F, 0.0F, 0.0F, 0.05F, 0.05F, 0.05F).ring(bone, 0.0F, 0.1F, 0.28F, 0.044F, 0.044F, 0.044F).ring(bone, 0.0F, 0.1F, 0.6F, 0.038F, 0.038F, 0.038F).ring(bone, 0.0F, 0.0F, 0.86F, 0.03F, 0.03F, 0.03F)
						.tip(bone, 0.0F, -0.13F, 1.04F).done();

				if (s.mid()) {
					s.tile(PeopleTiles.GLOW_SOFT).glow(SLITS, 0x9CD8FF, 0.8F).both(true).picture(bone, 0.0F, -0.13F, 1.04F, 0.0F, 0.3F, 1.0F, 0.07F, 0.07F);
				}
			}

			mast(s);

			for (int i = 0; i < ARMS; i++) {
				arm(s, i);
			}

			for (int i = 0; i < 2; i++) {
				// A beam: a hot core, a wide shine; long, thin, along z. One colour for each height.
				for (int plane = 0; plane < 2; plane++) {
					int p = plane;
					int bone = BEAM + i;

					for (int kind = 0; kind < 2; kind++) {
						int channel = kind == 0 ? BEAMS : HIGHS;
						s.tile(CreaturesTiles.GLOW_LINE).glow(channel, kind == 0 ? AMBER : BLUE, 0.6F).both(true).wave(0.9F, 0.0F);
						s.surface(10, 1, 6.0F, 1.0F, (u, v, out) -> beam(p, v, u, 0.46F, REACH, bone, out));
						s.glow(channel, kind == 0 ? 0xFF6A22 : 0x3C8CFF, 1.0F).both(true);
						s.surface(10, 1, 6.0F, 1.0F, (u, v, out) -> beam(p, v, u, 0.24F, REACH, bone, out));
						s.glow(channel, kind == 0 ? 0xFFF2D8 : 0xEAF6FF, 1.0F).both(true);
						s.surface(10, 1, 6.0F, 1.0F, (u, v, out) -> beam(p, v, u, 0.1F, REACH, bone, out));
					}

					for (int k = 0; k < GHOSTS; k++) {
						// The thin ones that run ahead, one after the other.
						int ghost = GHOST + i * GHOSTS + k;

						for (int kind = 0; kind < 2; kind++) {
							s.tile(CreaturesTiles.GLOW_LINE).glow(kind == 0 ? AHEAD : AHEAD_HIGH, kind == 0 ? AMBER : BLUE, 0.85F - k * 0.15F).both(true).wave((k + 1) * 0.24F, 0.0F);
							s.surface(6, 1, 4.0F, 1.0F, (u, v, out) -> beam(p, v, u, 0.085F, REACH, ghost, out));
						}
					}
				}
			}

			for (int plane = 0; plane < 2; plane++) {
				int p = plane;
				s.tile(CreaturesTiles.GLOW_LINE).glow(GAZES, CRIMSON, 0.7F).both(true).wave(0.0F, 0.0F);
				s.surface(12, 1, 8.0F, 1.0F, (u, v, out) -> beam(p, v, u, 0.85F, FAR, GAZE, out));
				s.glow(GAZES, 0xFF5A4A, 1.0F).both(true);
				s.surface(12, 1, 8.0F, 1.0F, (u, v, out) -> beam(p, v, u, 0.46F, FAR, GAZE, out));
				s.glow(GAZES, 0xFFF0EA, 1.0F).both(true);
				s.surface(12, 1, 8.0F, 1.0F, (u, v, out) -> beam(p, v, u, 0.22F, FAR, GAZE, out));
			}

			// The field it draws with: a wall of light under it.
			s.tile(CreaturesTiles.WARD_FIELD).glow(FIELD, 0x8CC4FF, 0.5F).both(true).wave(0.0F, 0.6F);
			s.surface(s.fine(24, 16, 10), 6, 8.0F, 3.0F, (u, v, out) -> {
				// A funnel that runs out along the floor.
				float a = u * Mth.TWO_PI + v * 1.6F;
				float r = 0.5F + v * v * 5.6F;
				out[0] = Mth.sin(a) * r;
				out[1] = -Mth.sin(Math.min(1.0F, v * 1.5F) * Mth.HALF_PI);
				out[2] = Mth.cos(a) * r;
				out[3] = SWIRL;
			});
			s.solid();
		});
	}

	/** What makes it a thing to be afraid of: horns round the mast, plates like a frown over the eye, teeth along the lip. */
	private static void crown(Sculptor s) {
		for (int i = 0; i < 6; i++) {
			// Two short ones before, bent forward; two long ones beside and behind them, bent up.
			float side = i % 2 == 0 ? 1.0F : -1.0F;
			int row = i / 2;
			float a = side * (row == 0 ? 20.0F : row == 1 ? 62.0F : 122.0F) * Mth.DEG_TO_RAD;
			float x = Mth.sin(a);
			float z = Mth.cos(a);
			float k = row == 0 ? 0.72F : row == 1 ? 1.12F : 0.95F;
			s.tile(CreaturesTiles.WARD_DARK).tint(0xB0B4BE, 0x6A6E78).solid();
			s.tube(s.fine(7, 5, 4), 0.6F).square(0.3F).ring(HUB, x * 0.7F, 0.42F, z * 0.7F, 0.13F, 0.15F, 0.13F).ring(HUB, x * 1.12F, 0.62F, z * 1.12F, 0.115F, 0.14F, 0.11F)
					.ring(HUB, x * (1.12F + 0.34F * k), 0.62F + 0.36F * k, z * (1.12F + 0.34F * k), 0.08F, 0.1F, 0.08F)
					.ring(HUB, x * (1.12F + 0.42F * k), 0.62F + 0.86F * k, z * (1.12F + 0.42F * k), 0.045F, 0.055F, 0.045F).tip(HUB, x * (1.12F + 0.24F * k), 0.62F + 1.36F * k, z * (1.12F + 0.24F * k)).done();

			if (s.mid()) {
				s.tile(CreaturesTiles.WARD_GLOW).glow(RAGE, 0xFF4A34).both(true).wave(row * 0.2F, 0.0F);
				s.picture(HUB, x * 1.27F, 0.78F, z * 1.27F, x, 0.0F, z, 0.05F, 0.16F);
				s.solid();
			}
		}

		for (int i = 0; i < 2; i++) {
			// The frown: two plates that meet deep over the eye and rise to the outside.
			float d = i == 0 ? 1.0F : -1.0F;
			s.tile(CreaturesTiles.WARD_SHELL).tint(0xF2F4F8, 0x8A909C).solid().both(true);
			s.surface(s.fine(6, 4, 3), 2, 1.0F, 1.0F, (u, v, out) -> {
				float az = d * (0.04F + u * 1.05F);
				float r = 0.6F + 0.05F * v;
				float up = 0.17F + u * 0.2F + v * (0.17F + 0.13F * u);
				out[0] = Mth.sin(az) * r;
				out[1] = up;
				out[2] = Mth.cos(az) * r * (1.0F - v * 0.22F);
				out[3] = EYE;
			});
			s.solid().spike(EYE, d * 0.5F, 0.44F, 0.27F, d * 0.78F, 0.72F, 0.12F, 0.06F, 4);
		}

		int teeth = s.fine(12, 12, 6);

		for (int i = 0; i < teeth; i++) {
			float a = (i + 0.5F) * Mth.TWO_PI / teeth;
			float x = Mth.sin(a);
			float z = Mth.cos(a);
			float l = i % 2 == 0 ? 0.42F : 0.26F;
			s.tile(CreaturesTiles.WARD_ROD).tint(0xC8CCD6, 0x7C828E).solid().spike(HUB, x * 1.0F, -0.36F, z * 1.0F, x * (1.0F + l * 0.35F), -0.36F - l, z * (1.0F + l * 0.35F), 0.06F, 4);
		}
	}

	private static void beam(int plane, float u, float v, float w, float reach, int bone, float[] out) {
		float x = (u - 0.5F) * 2.0F * w;
		out[0] = plane == 0 ? x : 0.0F;
		out[1] = plane == 0 ? 0.0F : x;
		out[2] = v * reach;
		out[3] = bone;
	}

	/** Enamel in pieces: one of three loosens with every stage of its damage, and what lies under it burns. */
	private static void shell(Sculptor s, int n) {
		int per = s.fine(8, 5, 3);

		for (int piece = 0; piece < 6; piece++) {
			int third = piece % 3;
			float from = piece * Mth.TWO_PI / 6.0F + 0.03F;
			float wide = Mth.TWO_PI / 6.0F - 0.06F;
			int bone = third == 2 ? FLAP + 2 : third == 1 ? FLAP + 1 : RING;
			s.when(WHOLE + third).tile(CreaturesTiles.WARD_SHELL).tint(0xFFFFFF, 0xD2D8DE).solid().both(true);
			s.surface(per, s.fine(7, 4, 3), 1.0F, 1.0F, (u, v, out) -> {
				float a = from + wide * u;
				// From the crown down over the shoulder to a lip that flares.
				float r = v < 0.45F ? Mth.lerp(v / 0.45F, 0.42F, 0.96F) + 0.1F * Mth.sin(v / 0.45F * Mth.PI) : v < 0.85F ? 0.98F - 0.03F * Mth.sin((v - 0.45F) / 0.4F * Mth.PI) : Mth.lerp((v - 0.85F) / 0.15F, 0.98F, 1.1F);
				float z = v < 0.45F ? Mth.lerp(v / 0.45F, 0.98F, 0.42F) : Mth.lerp((v - 0.45F) / 0.55F, 0.42F, -0.42F);
				out[0] = Mth.sin(a + Mth.PI) * r;
				out[1] = Mth.cos(a) * r;
				out[2] = z;
				out[3] = bone;
			});

			if (s.mid()) {
				float a = from + wide * 0.5F;
				float ax = Mth.sin(a + Mth.PI);
				float ay = Mth.cos(a);
				s.tile(CreaturesTiles.WARD_GLOW).glow(SLITS, 0x9CD8FF).both(true).wave(piece / 6.0F, 0.0F);
				s.picture(bone, ax * 1.0F, ay * 1.0F, 0.12F, ax, ay, 0.0F, 0.0F, 0.0F, 1.0F, 0.2F, 0.12F);
				s.glow(RAGE, 0xFF3A28).both(true).picture(bone, ax * 1.0F, ay * 1.0F, 0.12F, ax, ay, 0.0F, 0.0F, 0.0F, 1.0F, 0.22F, 0.13F);
				s.solid();
			}

			s.when(CORE + third).tile(CreaturesTiles.GLOW_CRACK).glow(WOUNDS, 0xFFA04A, 0.9F).both(true).wave(piece * 0.3F, 0.4F);
			s.surface(3, 3, 1.0F, 1.0F, (u, v, out) -> {
				float a = from + wide * u;
				float r = v < 0.4F ? Mth.lerp(v / 0.4F, 0.56F, 0.87F) : 0.89F;
				out[0] = Mth.sin(a + Mth.PI) * r;
				out[1] = Mth.cos(a) * r;
				out[2] = Mth.lerp(v, 0.72F, -0.3F);
				out[3] = RING;
			});
			s.when(0).solid();
		}

		if (s.mid()) {
			// A collar of small lamps and bolts round the crown.
			s.tile(CreaturesTiles.WARD_ROD).tint(0x9AA0AA).solid();
			s.tube(n, 0.5F).ring(RING, 0.96F, 0.4F).ring(RING, 1.0F, 0.46F).ring(RING, 1.08F, 0.46F).ring(RING, 1.12F, 0.38F).done().caps(false, true);
		}
	}

	private static void eye(Sculptor s) {
		int n = s.fine(14, 9, 6);
		s.tile(CreaturesTiles.WARD_DARK).tint(0xA8ACB8).solid().ball(EYE, 0.0F, 0.0F, 0.0F, 0.42F, 0.42F, 0.42F, n, s.fine(9, 6, 4));
		s.tile(CreaturesTiles.WARD_LENS).tint(0xFFFFFF).picture(EYE, 0.0F, 0.0F, 0.425F, 0.0F, 0.0F, 1.0F, 0.26F, 0.26F);

		for (int mood = 0; mood < 3; mood++) {
			int colour = mood == 0 ? 0xBFEAFF : mood == 1 ? 0xFFC24A : 0xFF4A34;
			s.tile(PeopleTiles.GLOW_SOFT).glow(mood, colour, 1.0F).wave(0.0F, 0.0F).picture(EYE, 0.0F, 0.0F, 0.44F, 0.0F, 0.0F, 1.0F, 0.2F - mood * 0.025F, 0.2F - mood * 0.025F);
			s.glow(mood, colour, 0.5F).picture(EYE, 0.0F, 0.0F, 0.46F, 0.0F, 0.0F, 1.0F, 0.52F, 0.52F);
		}

		if (s.mid()) {
			s.tile(CreaturesTiles.WARD_ROD).tint(0xC4CAD2).solid();
			s.tube(n, 0.4F).ring(EYE, 0.0F, 0.0F, 0.36F, 0.3F, 0.3F, 0.3F).ring(EYE, 0.0F, 0.0F, 0.46F, 0.31F, 0.31F, 0.31F).ring(EYE, 0.0F, 0.0F, 0.46F, 0.255F, 0.255F, 0.255F).ring(EYE, 0.0F, 0.0F, 0.4F, 0.25F, 0.25F, 0.25F, 0.6F).done();
		}

		s.solid();
	}

	/** The carriage on its rail, and a mast of three pieces that slide into each other. */
	private static void mast(Sculptor s) {
		int n = s.fine(10, 7, 5);
		s.when(HUNG);
		s.tile(CreaturesTiles.WARD_ROD).tint(0xC0C6D0, 0x8A909C).solid();

		for (int i = 0; i < 3; i++) {
			float r = 0.2F - i * 0.045F;
			s.tube(n, 0.7F).ring(MAST + i, 0.0F, r).ring(MAST + i, 1.0F, r).done();
			s.tile(CreaturesTiles.WARD_DARK).tint(0xA0A6B0);
			s.tube(n, 0.4F).ring(MAST + i, 0.955F, r * 1.02F).ring(MAST + i, 0.965F, r * 1.28F).ring(MAST + i, 0.99F, r * 1.28F).ring(MAST + i, 1.0F, r * 1.02F).done();
			s.tile(CreaturesTiles.WARD_ROD).tint(0xC0C6D0, 0x8A909C);
		}

		s.tile(CreaturesTiles.WARD_SHELL).tint(0xE6EAEE, 0xA4AAB4).box(CARRIAGE, -0.5F, -0.34F, -0.62F, 0.5F, -0.02F, 0.62F);
		s.tile(CreaturesTiles.WARD_DARK).tint(0xB4B8C0).box(CARRIAGE, -0.34F, -0.5F, -0.4F, 0.34F, -0.34F, 0.4F);

		for (int i = 0; i < 4; i++) {
			float x = i % 2 == 0 ? 0.42F : -0.42F;
			float z = i < 2 ? 0.42F : -0.42F;
			s.tile(CreaturesTiles.WARD_JOINT).tint(0xD0D4DC).ball(CARRIAGE, x, 0.04F, z, 0.09F, 0.17F, 0.17F, s.fine(9, 6, 4), s.fine(6, 4, 3));
		}

		s.tile(CreaturesTiles.WARD_GLOW).glow(SLITS, 0x9CD8FF).picture(CARRIAGE, 0.0F, -0.18F, 0.63F, 0.0F, 0.0F, 1.0F, 0.3F, 0.1F).picture(CARRIAGE, 0.0F, -0.18F, -0.63F, 0.0F, 0.0F, -1.0F, 0.3F, 0.1F);
		s.when(0).solid();
	}

	private static void arm(Sculptor s, int arm) {
		int bone = LIMB + arm * PARTS;
		int n = s.fine(9, 6, 4);
		// Shoulder.
		s.tile(CreaturesTiles.WARD_JOINT).tint(0xD8DCE4).solid();
		s.ball(bone, 0.0F, 0.0F, 0.0F, 0.2F, 0.2F, 0.2F, n, s.fine(6, 5, 3));
		s.when(ARMED + arm);
		// The upper arm: enamel round a rod, a piston beside it.
		s.tile(CreaturesTiles.WARD_ROD).tint(0xB4BAC4);
		s.tube(n, 0.5F).ring(bone, 0.1F, 0.085F).ring(bone, UPPER, 0.075F).done();
		s.tile(CreaturesTiles.WARD_SHELL).tint(0xFFFFFF, 0xC4CAD2);
		s.tube(n, 0.8F).square(0.35F).ring(bone, 0.0F, 0.0F, 0.2F, 0.1F, 0.12F, 0.1F, 0.9F).ring(bone, 0.0F, 0.01F, 0.32F, 0.155F, 0.18F, 0.15F).ring(bone, 0.0F, 0.01F, 0.95F, 0.13F, 0.15F, 0.13F).ring(bone, 0.0F, 0.0F, 1.22F, 0.095F, 0.1F, 0.095F, 0.9F).done().caps(true, true);
		s.tile(CreaturesTiles.WARD_JOINT).tint(0xC8CED8);
		s.ball(bone + 1, 0.0F, 0.0F, 0.0F, 0.15F, 0.16F, 0.16F, n, s.fine(6, 5, 3));
		s.tile(CreaturesTiles.WARD_ROD).tint(0xB4BAC4);
		s.tube(n, 0.5F).ring(bone + 1, 0.08F, 0.07F).ring(bone + 1, LOWER, 0.05F).done();
		s.tile(CreaturesTiles.WARD_SHELL).tint(0xF4F6F8, 0xB8BEC8);
		s.tube(n, 0.8F).square(0.35F).ring(bone + 1, 0.0F, 0.0F, 0.2F, 0.08F, 0.09F, 0.08F, 0.9F).ring(bone + 1, 0.0F, 0.02F, 0.36F, 0.12F, 0.145F, 0.1F).ring(bone + 1, 0.0F, 0.01F, 1.1F, 0.085F, 0.1F, 0.08F).ring(bone + 1, 0.0F, 0.0F, 1.42F, 0.06F, 0.065F, 0.06F, 0.9F).done().caps(true, true);

		// A blade along the outside of its forearm.
		s.tile(CreaturesTiles.WARD_ROD).tint(0xE4E8EE, 0x8C929E);
		s.tube(4, 0.5F).ring(bone + 1, 0.0F, 0.1F, 0.22F, 0.02F, 0.03F, 0.02F).ring(bone + 1, 0.0F, 0.27F, 0.5F, 0.022F, 0.11F, 0.1F).ring(bone + 1, 0.0F, 0.26F, 0.95F, 0.018F, 0.1F, 0.1F).tip(bone + 1, 0.0F, 0.34F, 1.55F).done();

		if (s.mid()) {
			s.tile(CreaturesTiles.WARD_ROD).tint(0x8A9098);
			s.tube(5, 0.4F).ring(bone, 0.0F, -0.19F, 0.3F, 0.03F, 0.03F, 0.03F).ring(bone, 0.0F, -0.16F, 1.35F, 0.024F, 0.024F, 0.024F).done();
			s.tube(5, 0.4F).ring(bone + 1, 0.0F, 0.15F, -0.02F, 0.03F, 0.03F, 0.03F).ring(bone + 1, 0.0F, 0.13F, 0.9F, 0.022F, 0.022F, 0.022F).done();
			s.tile(CreaturesTiles.WARD_GLOW).glow(SLITS, 0x9CD8FF).wave(arm / 6.0F, 0.0F);
			s.picture(bone, 0.0F, 0.192F, 0.62F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.045F, 0.2F);
			s.glow(RAGE, 0xFF3A28).wave(arm / 6.0F, 0.0F).picture(bone, 0.0F, 0.192F, 0.62F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.05F, 0.22F).solid();
		}

		// The wrist, and three fingers that shut to a point.
		s.tile(CreaturesTiles.WARD_JOINT).tint(0xC8CED8).solid();
		s.ball(bone + 2, 0.0F, 0.0F, 0.0F, 0.095F, 0.095F, 0.1F, n, s.fine(5, 4, 3));
		s.tile(CreaturesTiles.WARD_DARK).tint(0xC0C4CC);
		s.tube(n, 0.4F).ring(bone + 2, 0.04F, 0.06F).ring(bone + 2, 0.12F, 0.095F).ring(bone + 2, 0.22F, 0.09F).done().caps(false, true);

		for (int kind = 0; kind < 2; kind++) {
			s.tile(PeopleTiles.GLOW_SOFT).glow(kind == 0 ? TIPS : TIPS_HIGH, kind == 0 ? AMBER : BLUE).both(true).picture(bone + 2, 0.0F, 0.0F, 0.28F, 0.0F, 0.0F, 1.0F, 0.2F, 0.2F).picture(bone + 2, 0.0F, 0.0F, 0.28F, 1.0F, 0.0F, 0.0F, 0.2F, 0.2F).picture(bone + 2, 0.0F, 0.0F, 0.28F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.2F, 0.2F);
		}

		s.tile(CreaturesTiles.WARD_ROD).tint(0xE0E4EA, 0x7C828E).solid();

		for (int k = 0; k < 3; k++) {
			float a = k * Mth.TWO_PI / 3.0F;
			float c = Mth.cos(a);
			float d = Mth.sin(a);
			s.tube(s.fine(5, 4, 3), 0.3F).ring(bone + 3, d * 0.075F, c * 0.075F, 0.0F, 0.032F, 0.032F, 0.032F).ring(bone + 3, d * 0.13F, c * 0.13F, 0.14F, 0.03F, 0.03F, 0.03F).ring(bone + 3, d * 0.08F, c * 0.08F, 0.3F, 0.022F, 0.022F, 0.022F)
					.tip(bone + 3, d * 0.015F, c * 0.015F, HAND - 0.18F).done();
		}

		// Where it was torn off.
		s.when(STUMP + arm).tile(CreaturesTiles.WARD_DARK).tint(0x9A9EA8);
		s.tube(n, 0.4F).ring(bone, 0.1F, 0.1F).ring(bone, 0.34F, 0.075F, 0.7F).done().caps(false, true);
		s.spike(bone, 0.04F, 0.03F, 0.3F, 0.12F, -0.06F, 0.62F, 0.016F, 3).spike(bone, -0.04F, 0.0F, 0.3F, -0.09F, -0.12F, 0.55F, 0.014F, 3).spike(bone, 0.0F, -0.04F, 0.3F, 0.02F, -0.2F, 0.5F, 0.014F, 3);
		s.tile(PeopleTiles.GLOW_SOFT).glow(WOUNDS, 0xFFA04A).both(true).picture(bone, 0.0F, 0.0F, 0.36F, 0.0F, 0.0F, 1.0F, 0.16F, 0.16F);
		s.when(0).solid();
	}

	// --- Its life -----------------------------------------------------------------------------------------------------

	@Override
	void pose(ActorView a) {
		float t = this.t;
		float dt = this.dt;
		int state = a.state();
		int mood = (state >> 1) & 3;
		boolean lives = !this.dead;
		boolean winds = this.act.startsWith("windup");
		boolean strikes = this.act.startsWith("strike");
		boolean sleeps = this.does("sleep");
		boolean beams = this.act.endsWith(".low") || this.act.endsWith(".high");
		this.falls = this.to(this.falls, (state & FLOOR) != 0, 3.0F, 1.5F);
		this.calm = this.to(this.calm, lives && !sleeps && mood == 0, 5.0F, 7.0F);
		this.alert = this.to(this.alert, lives && !sleeps && mood == 1, 7.0F, 7.0F);
		this.angry = this.to(this.angry, lives && !sleeps && mood >= 2, 7.0F, 7.0F);
		this.failing = this.to(this.failing, mood == 3 || !lives, 3.0F, 3.0F);
		boolean bare = (state & BARE) != 0;
		this.opens = this.to(this.opens, lives && (bare || !sleeps), 5.0F, 3.0F);
		this.cage = this.to(this.cage, (state & CAGED) != 0, 3.0F, 2.5F);
		this.pull = this.to(this.pull, lives && ((state & PULLS) != 0 || this.does("strike.pull")), 3.0F, 3.0F);
		this.beam = this.to(this.beam, lives && strikes && beams, 18.0F, 12.0F);
		this.lines = this.to(this.lines, lives && winds && beams, 4.0F, 14.0F);
		this.gaze = this.to(this.gaze, lives && this.does("strike.gaze") && a.actAge < 15.0F, 22.0F, 9.0F);
		this.line = this.to(this.line, lives && this.does("windup.gaze"), 5.0F, 14.0F);

		if (beams) {
			this.high = this.act.endsWith(".high");
		}
		this.sag = this.to(this.sag, lives && (this.does("stagger") || this.does("open") || this.does("stunned")), 6.0F, 2.5F);
		float w = smooth(this.wind(a, 24.0F));

		// It hangs on a mast: what pushes it lets it swing.
		this.speedX += (-this.swingX * 26.0F - this.speedX * 2.2F - this.aside * 0.9F + this.hitX * this.hit * 26.0F) * dt;
		this.speedZ += (-this.swingZ * 26.0F - this.speedZ * 2.2F - this.ahead * 0.9F + this.hitZ * this.hit * 26.0F) * dt;
		this.swingX = Mth.clamp(this.swingX + this.speedX * dt, -0.4F, 0.4F);
		this.swingZ = Mth.clamp(this.swingZ + this.speedZ * dt, -0.4F, 0.4F);
		float up = this.over(a);
		this.rail = up;

		Feet feet = this.feet;
		feet.stride = 1.9F;
		feet.duty = 0.6F;
		feet.lift = 0.5F;
		feet.slack = 0.3F;
		feet.quick = 3.4F;
		feet.together = 2;

		if (this.falls > 0.3F && lives) {
			feet.step(this, 1.0F, 1.0F);
		} else {
			feet.free();
		}

		float floor = this.falls;
		float hang = 1.0F - floor;
		float walk = Math.min(1.0F, this.speed) * floor;
		float jerk = this.failing * this.life() * (Sculptor.hash(this.seed, Mth.floor(t * 13.0F)) - 0.5F);
		Bones b = this.bones;
		float high = Mth.lerp(floor, 0.95F, 1.75F - this.sag * 0.5F - this.down * 1.15F + sin(t * 1.3F) * 0.04F + Math.abs(sin(feet.phase() * Mth.TWO_PI)) * 0.08F * walk);
		float crouch = this.does("windup.slam") || this.does("windup.stab") ? w * 0.3F : 0.0F;
		b.one(HUB, this.swingX * hang * 0.8F + jerk * 0.1F, high - crouch * floor, this.swingZ * hang * 0.8F);
		b.roll(HUB, -this.swingX * 28.0F * hang + jerk * 7.0F + this.sag * sin(t * 3.0F) * 6.0F + this.down * 24.0F);
		b.pitch(HUB, this.swingZ * 28.0F * hang + this.sag * 14.0F * floor + sin(t * 0.8F) * 1.5F + this.hitZ * this.hit * 8.0F * floor + this.down * 14.0F);
		// The enamel stands upright and turns slowly round it.
		b.child(HUB, RING, 0.0F, 0.0F, 0.0F);
		this.spin += dt * (6.0F + this.alert * 20.0F + this.angry * 46.0F + (this.act.contains("spin") ? 360.0F : 0.0F)) * (1.0F - this.down) * (sleeps ? 0.0F : 1.0F);
		b.yaw(RING, this.spin % 360.0F);
		b.pitch(RING, -90.0F);
		this.flaps = ease(this.flaps, this.failing * this.life() + (this.hit > 0.0F ? 0.7F : 0.0F), dt * 6.0F);

		for (int i = 0; i < 3; i++) {
			b.child(RING, FLAP + i, 0.0F, 0.0F, i == 0 ? 0.0F : 0.02F * sin(t * 17.0F + i * 2.0F) * this.flaps);
			b.pitch(FLAP + i, i == 0 ? 0.0F : sin(t * 11.0F + i) * 2.5F * this.flaps);
		}

		if (hang > 0.5F && !Float.isNaN(this.rail)) {
			double under = this.floor(this.x, this.z, 1.0, 5.0);
			this.ground = Double.isNaN(under) ? -9.0F : (float) (under - this.y) / this.scale;
		}

		this.eye(a, mood, w);
		this.hangs(hang);
		this.ribs(t);
		b.one(SWIRL, 0.0F, high - 0.45F, 0.0F);
		b.yaw(SWIRL, t * 70.0F % 360.0F);
		float under = Math.max(0.3F, high - 0.55F - Math.max(this.ground, -4.0F));
		b.scale(SWIRL, 1.0F, floor > 0.5F ? high - 0.55F : under, 1.0F);
		this.arms(a, w, winds, strikes, hang);
		this.gazes(a, w);

		// Its light.
		int harm = state >> 4 & 3;
		int groups = 1;
		groups |= up > 0.0F ? 1 << HUNG : 0;
		groups |= bare ? 0 : 1 << SHUTTERS;

		for (int i = 0; i < 3; i++) {
			boolean gone = harm > 2 - i;
			groups |= gone ? 1 << CORE + i : 1 << WHOLE + i;
		}

		for (int i = 0; i < ARMS; i++) {
			groups |= (state >> ARM + i & 1) == 0 ? 1 << ARMED + i : 1 << STUMP + i;
		}

		Hide.Look look = this.look;
		look.groups = groups;
		float flicker = this.failing > 0.1F ? Sculptor.hash(this.seed + 3, Mth.floor(t * 17.0F)) * this.failing : 0.0F;
		float on = (1.0F - this.down) * (1.0F - flicker * 0.8F);
		look.bright[CALM] = this.calm * on * this.opens;
		look.bright[ALERT] = this.alert * on * this.opens;
		look.bright[ANGRY] = this.angry * on * this.opens;
		look.deep[CALM] = 0.2F;
		look.rate[CALM] = 0.3F;
		look.deep[ANGRY] = 0.3F;
		look.rate[ANGRY] = 1.6F + this.failing * 2.0F;
		look.bright[SLITS] = (sleeps ? 0.12F : 0.8F) * on * (1.0F - this.angry);
		look.deep[SLITS] = 0.65F;
		look.rate[SLITS] = 0.3F + this.alert * 0.5F;
		look.bright[RAGE] = 0.95F * on * this.angry;
		look.deep[RAGE] = 0.55F;
		look.rate[RAGE] = 1.4F + this.failing * 1.5F;
		float tips = Math.max(Math.max(this.lines, this.beam), winds && !this.does("windup.gaze") ? w * 0.8F : 0.0F) * on;
		// (What it lets loose with its hands otherwise has the warm colour.)
		boolean cold = this.high && (this.beam > 0.02F || this.lines > 0.02F);
		look.bright[TIPS] = cold ? 0.0F : tips;
		look.bright[TIPS_HIGH] = cold ? tips : 0.0F;
		look.deep[TIPS] = look.deep[TIPS_HIGH] = 0.35F;
		look.rate[TIPS] = look.rate[TIPS_HIGH] = 3.0F;
		float beam = Math.max(this.beam, this.lines * (0.2F + 0.35F * w)) * on;
		look.bright[BEAMS] = this.high ? 0.0F : beam;
		look.bright[HIGHS] = this.high ? beam : 0.0F;
		look.deep[BEAMS] = look.deep[HIGHS] = 0.22F;
		look.rate[BEAMS] = look.rate[HIGHS] = 5.0F;
		float ahead = this.lines * (0.45F + 0.55F * w) * on;
		look.bright[AHEAD] = this.high ? 0.0F : ahead;
		look.bright[AHEAD_HIGH] = this.high ? ahead : 0.0F;
		look.deep[AHEAD] = look.deep[AHEAD_HIGH] = 0.95F;
		look.rate[AHEAD] = look.rate[AHEAD_HIGH] = 2.4F;
		// (The thin line stands still and turns white for the last moment.)
		look.bright[GAZES] = Math.max(this.gaze, this.line * (w > 0.8F ? 1.0F : 0.55F + 0.35F * w)) * on;
		look.deep[GAZES] = this.gaze > 0.1F ? 0.2F : w > 0.8F ? 0.5F : 0.25F;
		look.rate[GAZES] = this.gaze > 0.1F ? 6.0F : w > 0.8F ? 7.0F : 2.0F;
		look.bright[FIELD] = this.pull * on;
		look.deep[FIELD] = 0.6F;
		look.rate[FIELD] = -1.8F;
		look.bright[WOUNDS] = (0.55F + 0.45F * this.failing) * (1.0F - this.down * 0.8F);
		look.deep[WOUNDS] = 0.6F * this.life();
		look.rate[WOUNDS] = 0.9F;
	}

	/** How far over it its rail runs (0: there is none). */
	private float over(ActorView a) {
		if (!a.held().equals(this.held)) {
			this.held = a.held();

			try {
				this.railY = this.held.startsWith("rail:") ? Double.parseDouble(this.held.substring(5)) : Double.NaN;
			} catch (NumberFormatException e) {
				this.railY = Double.NaN;
			}
		}

		return Double.isNaN(this.railY) ? 0.0F : (float) Math.max(0.5, (this.railY - a.y) / this.scale);
	}

	private void eye(ActorView a, int mood, float w) {
		Bones b = this.bones;
		float t = this.t;
		float free = (1.0F - this.down) * (1.0F - this.sag * 0.6F);
		// In quick jerks from one thing to the next; watchful it fixes one.
		float wander = this.calm * 50.0F + 8.0F;
		float x = Mth.clamp(Mth.wrapDegrees(a.head - a.yaw), -80.0F, 80.0F) + (Sculptor.hash(this.seed, Mth.floor(t * 0.9F)) - 0.5F) * wander;
		float y = Mth.lerp(1.0F - this.falls, 0.0F, 26.0F) + Mth.clamp(a.headPitch, -40.0F, 60.0F) + (Sculptor.hash(this.seed + 1, Mth.floor(t * 0.9F)) - 0.5F) * wander * 0.5F;

		if (this.act.endsWith(".gaze")) {
			// Along its line and nowhere else.
			x = 0.0F;
			y = a.headPitch;
		}

		if (this.does("scan")) {
			x = sin(t * 1.1F) * 60.0F;
			y = 34.0F + sin(t * 2.3F) * 12.0F;
		}

		this.lookX = ease(this.lookX, x * free + this.sag * sin(t * 7.0F) * 20.0F, this.dt * 13.0F);
		this.lookY = ease(this.lookY, y * free + this.sag * 30.0F + this.down * 60.0F, this.dt * 13.0F);
		b.child(HUB, EYE, 0.0F, -0.56F, 0.0F);
		b.scale(EYE, 1.3F, 1.3F, 1.3F);
		b.yaw(EYE, -this.lookX);
		b.pitch(EYE, this.lookY);
		float open = this.opens * (1.0F - this.now(5, 5.3F, 0.16F) * 0.95F) * (0.62F + 0.38F * Math.max(this.angry, this.sag) + this.alert * 0.1F) * (1.0F - this.down);

		for (int i = 0; i < 2; i++) {
			b.child(EYE, LID + i, 0.0F, 0.0F, 0.0F);
			b.pitch(LID + i, (i == 0 ? -1.0F : 1.0F) * open * 58.0F);
		}
	}

	/** The carriage under the rail, the mast between it and the bell. */
	private void hangs(float hang) {
		Bones b = this.bones;
		b.one(CARRIAGE, 0.0F, Math.max(2.4F, this.rail), 0.0F);
		float[] p = new float[3];
		b.point(HUB, 0.0F, 1.08F, 0.0F, p);
		float far = b.aim(MAST, p[0], p[1], p[2], 0.0F, Math.max(2.4F, this.rail) - 0.45F, 0.0F, 0.0F, 0.0F, 1.0F);

		for (int i = 0; i < 3; i++) {
			if (i > 0) {
				b.child(MAST + i - 1, MAST + i, 0.0F, 0.0F, far / 3.0F);
			}
		}

		for (int i = 0; i < 3; i++) {
			b.scale(MAST + i, 1.0F, 1.0F, far / 3.0F);
		}
	}

	private void ribs(float t) {
		Bones b = this.bones;

		for (int i = 0; i < RIBS; i++) {
			float a = i * 360.0F / RIBS + 22.5F;
			b.child(HUB, RIB + i, 0.0F, -0.36F, 0.0F);
			b.yaw(RIB + i, a);
			b.child(RIB + i, RIB + i, 0.0F, 0.0F, 0.6F);
			// Folded out along the lip, or down and in round the eye.
			float open = 1.0F - this.cage;
			b.pitch(RIB + i, 96.0F - open * (62.0F + sin(t * 1.4F + i * 0.8F) * 4.0F - this.angry * 14.0F) - this.sag * 12.0F);
		}
	}

	private void arms(ActorView a, float w, boolean winds, boolean strikes, float hang) {
		Bones b = this.bones;
		Feet f = this.feet;
		float t = this.t;
		float[] p = new float[3];
		float[] q = new float[3];
		boolean beams = this.act.endsWith(".low") || this.act.endsWith(".high");
		float rate = strikes ? 22.0F : 6.0F;

		for (int i = 0; i < ARMS; i++) {
			float ang = angle(i);
			float sx = Mth.sin(ang);
			float cz = Mth.cos(ang);
			int row = i / 2;
			float side = i % 2 == 0 ? 1.0F : -1.0F;
			int bone = LIMB + i * PARTS;
			b.point(HUB, sx * 0.86F, 0.08F, cz * 0.86F, p);
			// At rest under the rail: folded up beside it, the hands moving as if it thought.
			float idle = sin(t * (0.7F + this.angry * 0.8F) + i * 1.3F);
			float gx = sx * (2.0F + 0.2F * idle);
			float gy = -0.5F + 0.35F * idle + (row == 0 ? 0.35F : 0.0F);
			float gz = cz * (2.0F + 0.2F * idle);
			float bend = 1.0F;

			if (this.falls > 0.0F) {
				gx = Mth.lerp(this.falls, gx, f.ox[i]);
				gy = Mth.lerp(this.falls, gy, f.oy[i] + 0.12F);
				gz = Mth.lerp(this.falls, gz, f.oz[i]);
			}

			if (beams && row == 1) {
				// Two arms straight out to both sides, at the height the beam will have.
				float h = this.act.endsWith(".low") ? 0.45F : 1.45F;
				float out = winds ? 1.4F + 1.4F * w : 2.8F;
				gx = side * out;
				gy = h;
				gz = 0.0F;
			} else {
				switch (this.act) {
					case "windup.pull", "strike.pull" -> {
						float k = winds ? w : 1.0F;
						gx = Mth.lerp(k, gx, sx * 2.7F);
						gy = Mth.lerp(k, gy, -0.9F + 0.15F * sin(t * 9.0F + i));
						gz = Mth.lerp(k, gz, cz * 2.7F);
					}
					case "windup.throw" -> {
						if (i == 1) {
							gx = Mth.lerp(w, gx, -1.7F);
							gy = Mth.lerp(w, gy, 2.4F);
							gz = Mth.lerp(w, gz, -1.4F);
						}
					}
					case "strike.throw" -> {
						if (i == 1) {
							gx = -0.6F;
							gy = 0.7F;
							gz = 3.3F;
						}
					}
					case "windup.slam" -> {
						if (row == 0) {
							gx = Mth.lerp(w, gx, side * 0.85F);
							gy = Mth.lerp(w, gy, 4.5F);
							gz = Mth.lerp(w, gz, 1.0F);
						}
					}
					case "strike.slam" -> {
						if (row == 0) {
							gx = side * 0.7F;
							gy = 0.05F;
							gz = 2.7F;
						}
					}
					case "windup.stab" -> {
						if (i == (this.seed & 1)) {
							gx = Mth.lerp(w, gx, side * 1.6F);
							gy = Mth.lerp(w, gy, 2.6F);
							gz = Mth.lerp(w, gz, -0.7F);
						}
					}
					case "strike.stab" -> {
						if (i == (this.seed & 1)) {
							gx = 0.0F;
							gy = 0.8F;
							gz = 3.1F;
						}
					}
					case "windup.spin", "strike.spin" -> {
						float k = winds ? w : 1.0F;

						if (this.falls < 0.5F || row != 1) {
							float r = angle(i) + (strikes ? this.age * 9.0F : -w * 0.8F);
							gx = Mth.lerp(k, gx, Mth.sin(r) * 3.0F);
							gy = Mth.lerp(k, gy, 1.1F);
							gz = Mth.lerp(k, gz, Mth.cos(r) * 3.0F);
						}
					}
					case "stagger", "open", "stunned" -> {
						if (hang > 0.5F) {
							gx = sx * 1.3F;
							gy = -2.0F + 0.2F * sin(t * 5.0F + i);
							gz = cz * 1.3F;
						}
					}
					default -> {
					}
				}
			}

			if (this.down > 0.0F) {
				gx = Mth.lerp(this.down, gx, sx * (2.5F + this.own(i) * 0.6F));
				gy = Mth.lerp(this.down, gy, 0.08F);
				gz = Mth.lerp(this.down, gz, cz * (2.5F + this.own(i + 9) * 0.6F));
				bend = 1.0F - this.down * 0.5F;
			}

			if (hang > 0.5F && gy < this.ground + 0.14F) {
				// (Hanging low: the arms splay on the floor instead of going through it.)
				float deep = Math.min(1.6F, this.ground + 0.14F - gy);
				gy = this.ground + 0.14F;
				gx *= 1.0F + deep * 0.55F;
				gz *= 1.0F + deep * 0.55F;
			}

			int k = i * 3;
			boolean stands = this.falls > 0.9F && !this.act.startsWith("windup") && !strikes;
			float r = !this.begun ? 1.0F : Math.min(1.0F, this.dt * (stands ? 60.0F : rate));
			this.tip[k] = Mth.lerp(r, this.tip[k], gx);
			this.tip[k + 1] = Mth.lerp(r, this.tip[k + 1], gy);
			this.tip[k + 2] = Mth.lerp(r, this.tip[k + 2], gz);
			gx = this.tip[k];
			gy = this.tip[k + 1];
			gz = this.tip[k + 2];
			// The hand hangs steep over a foot, points along the arm elsewhere.
			float steep = this.falls * (1.0F - this.down) * (gy < 0.6F ? 1.0F : 0.0F);
			float dx = gx - p[0];
			float dz = gz - p[2];
			float l = Math.max(0.2F, Mth.sqrt(dx * dx + dz * dz));
			float wx = gx - dx / l * HAND * Mth.lerp(steep, 0.9F, 0.3F);
			float wy = gy + HAND * Mth.lerp(steep, 0.15F, 0.92F);
			float wz = gz - dz / l * HAND * Mth.lerp(steep, 0.9F, 0.3F);

			if (beams && row == 1) {
				wy = gy;
			}

			b.limb(bone, p[0], p[1], p[2], wx, wy, wz, sx * 0.7F, bend * 1.3F, cz * 0.7F, UPPER, LOWER);
			b.point(bone + 1, 0.0F, 0.0F, LOWER, q);
			b.aim(bone + 2, q[0], q[1], q[2], gx, gy, gz, sx, 0.6F, cz);
			b.child(bone + 2, bone + 3, 0.0F, 0.0F, 0.18F);
			float grab = (this.act.equals("windup.throw") && i == 1 ? 0.6F : 0.0F) + 0.25F + 0.2F * sin(t * 2.0F + i * 2.1F) * hang + this.pull * 0.8F + (winds && row == 1 && beams || this.beam > 0.1F && row == 1 ? 1.0F : 0.0F);
			b.scale(bone + 3, 0.6F + grab, 0.6F + grab, 1.0F);

			if (row == 1) {
				b.one(BEAM + i % 2, gx, gy, gz);
				b.yaw(BEAM + i % 2, side * 90.0F);
				float thin = 0.3F + this.beam * 0.7F + 0.1F * sin(t * 41.0F);

				if (this.beam > 0.02F || this.lines > 0.02F) {
					this.far[i % 2] = this.reach(a, gx, gy, gz, side, 0.0F, 0.0F, REACH, i % 2);
				}

				b.scale(BEAM + i % 2, thin, thin, this.far[i % 2] / REACH);
				float turns = (a.state() & LEFT) != 0 ? 1.0F : -1.0F;

				for (int g = 0; g < GHOSTS; g++) {
					// The way it will turn: from the hand round the middle.
					float deg = turns * (g + 1) * 11.0F;
					float v = deg * Mth.DEG_TO_RAD;
					int ghost = GHOST + i % 2 * GHOSTS + g;
					b.one(ghost, side * Mth.cos(v) * Math.abs(gx), gy, side * Mth.sin(v) * Math.abs(gx));
					b.yaw(ghost, side * 90.0F - deg);
					b.scale(ghost, 1.0F, 1.0F, 0.72F);
				}
			}
		}
	}

	/** The beam out of its eye. */
	private void gazes(ActorView a, float w) {
		Bones b = this.bones;
		float[] p = new float[3];
		b.point(EYE, 0.0F, 0.0F, 0.0F, p);
		b.one(GAZE, p[0], p[1], p[2]);
		b.pitch(GAZE, a.headPitch);

		if (this.gaze > 0.02F || this.line > 0.02F) {
			float down = a.headPitch * Mth.DEG_TO_RAD;
			this.far[2] = this.reach(a, p[0], p[1], p[2], 0.0F, -Mth.sin(down), Mth.cos(down), FAR, 2);
		}

		float thin = this.gaze > 0.02F ? this.gaze * (0.9F + 0.14F * sin(this.t * 47.0F)) : 0.07F + (w > 0.8F ? 0.08F : 0.0F);
		b.scale(GAZE, thin, thin, this.far[2] / FAR);
	}

	/** How far a beam goes from a point of its own space; where it ends is kept. */
	private float reach(ActorView a, float x, float y, float z, float dx, float dy, float dz, float far, int which) {
		Vec3 from = new Vec3(a.x + this.worldX(x, z), a.y + y * this.scale, a.z + this.worldZ(x, z));
		Vec3 way = new Vec3(this.worldX(dx, dz), dy * this.scale, this.worldZ(dx, dz)).normalize();
		float l = (float) (Figures.reach(from, way, far) / this.scale);
		// (In the space it is drawn in: a little larger than it is built.)
		this.ends[which * 3] = (x + dx * l) * this.size;
		this.ends[which * 3 + 1] = (y + dy * l) * this.size;
		this.ends[which * 3 + 2] = (z + dz * l) * this.size;
		return l;
	}

	/** What its beams do to what is round them: light on the floor and the walls, a white-hot spot where they end, and before that light that gathers. */
	@Override
	void more(MeshBuilder b, ActorView a, int detail) {
		float[] m = this.bones.m;
		float t = this.t;
		float w = this.wind(a, 24.0F);
		int colour = this.high ? BLUE : AMBER;

		if (this.beam > 0.05F || this.lines > 0.05F) {
			for (int i = 0; i < 2; i++) {
				int o = (BEAM + i) * Bones.N + 9;
				int e = i * 3;
				float ex = this.ends[e];
				float ey = this.ends[e + 1];
				float ez = this.ends[e + 2];
				float k = 0.85F + 0.15F * sin(t * 37.0F + i);

				if (this.beam > 0.05F) {
					ActorScene.shine(b, m[o], m[o + 1], m[o + 2], colour, 7.0, 1.0 * this.beam * k);
					ActorScene.shine(b, Mth.lerp(0.5F, m[o], ex), Mth.lerp(0.5F, m[o + 1], ey), Mth.lerp(0.5F, m[o + 2], ez), colour, 6.5, 0.9 * this.beam * k);
					ActorScene.shine(b, Mth.lerp(0.95F, m[o], ex), ey, Mth.lerp(0.95F, m[o + 2], ez), colour, 6.0, 1.1 * this.beam * k);
					this.spot(b, ex, ey, ez, colour, this.beam, 0.55F, i);
				} else {
					ActorScene.shine(b, m[o], m[o + 1], m[o + 2], colour, 3.0 + 3.0 * w, 0.8 * this.lines * w);
				}

				float ball = this.lines * (0.12F + 0.3F * w) + this.beam * 0.5F * k;
				Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, m[o], m[o + 1], m[o + 2], ball, 0.0F, 0xE0000000 | colour);
				Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, m[o], m[o + 1], m[o + 2], ball * 0.45F, 0.0F, 0xFFFFFFFF);
			}
		}

		if (this.gaze > 0.05F || this.line > 0.05F) {
			int o = GAZE * Bones.N + 9;
			float x = m[o];
			float y = m[o + 1];
			float z = m[o + 2];
			float ex = this.ends[6];
			float ey = this.ends[7];
			float ez = this.ends[8];

			if (this.gaze > 0.05F) {
				float k = this.gaze * (0.85F + 0.15F * sin(t * 43.0F));
				ActorScene.shine(b, x, y - 0.3F, z, CRIMSON, 9.0, 1.3 * k);
				ActorScene.shine(b, Mth.lerp(0.5F, x, ex), Mth.lerp(0.5F, y, ey), Mth.lerp(0.5F, z, ez), 0xFF5A48, 7.0, 1.0 * k);
				ActorScene.shine(b, Mth.lerp(0.94F, x, ex), Mth.lerp(0.94F, y, ey) + 0.25F, Mth.lerp(0.94F, z, ez), 0xFF8A60, 10.0, 1.6 * k);
				this.spot(b, ex, ey, ez, CRIMSON, this.gaze, 1.1F, 5);
			} else {
				ActorScene.shine(b, x, y - 0.3F, z, CRIMSON, 3.0 + 5.0 * w, 1.1 * w * this.line);
				// Light that is drawn in from all sides.
				for (int i = 0; i < 9; i++) {
					float p = Mth.frac(t * 1.7F + i / 9.0F);
					int turn = Mth.floor(t * 1.7F + i / 9.0F) * 9 + i;
					float r = (1.0F - p) * (1.0F - p) * 1.7F;
					float u = Sculptor.hash(this.seed, turn) * Mth.TWO_PI;
					float v = (Sculptor.hash(this.seed + 5, turn) - 0.35F) * 1.6F;
					Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, x + Mth.sin(u) * r, y + v * r, z + 0.55F + Mth.cos(u) * r * 0.6F, 0.05F + 0.05F * p, 0.0F, (int) (230.0F * p * this.line) << 24 | 0xFF7A60);
				}
			}

			float glow = this.line * (0.2F + 0.6F * w * w) + this.gaze * 1.1F;
			float cx = x + (ex - x) / FAR * 0.8F;
			float cy = y + (ey - y) / FAR * 0.8F;
			float cz = z + (ez - z) / FAR * 0.8F;
			Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, cx, cy, cz, glow, 0.0F, 0xE0000000 | CRIMSON);
			Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, cx, cy, cz, glow * 0.45F, 0.0F, 0xFFFFF4F0);
		}
	}

	/** Where a beam burns into something: a white heart, a shine of its colour, splinters of light that fly off. */
	private void spot(MeshBuilder b, float x, float y, float z, int colour, float on, float size, int which) {
		float k = 0.8F + 0.2F * sin(this.t * 53.0F + which);
		Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, x, y, z, size * k, 0.0F, (int) (230.0F * on) << 24 | colour);
		Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, x, y, z, size * 0.42F * k, 0.0F, (int) (255.0F * on) << 24 | 0xFFFFFF);

		for (int i = 0; i < 7; i++) {
			float p = Mth.frac(this.t * 2.6F + i / 7.0F);
			int turn = Mth.floor(this.t * 2.6F + i / 7.0F) * 7 + i + which * 31;
			float u = Sculptor.hash(this.seed + 1, turn) * Mth.TWO_PI;
			float r = p * size * 2.2F;
			Sparks.puff(b, MeshBuilder.Layer.GLOW, PeopleTiles.GLOW_SOFT, x + Mth.sin(u) * r, y + (Sculptor.hash(this.seed + 2, turn) * 1.6F - 0.3F) * r - p * p * 0.5F, z + Mth.cos(u) * r, 0.07F * (1.0F - p) + 0.02F, 0.0F, (int) (255.0F * (1.0F - p) * on) << 24 | 0xFFC890);
		}
	}
}
