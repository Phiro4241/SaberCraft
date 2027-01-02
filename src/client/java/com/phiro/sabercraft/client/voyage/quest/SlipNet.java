package com.phiro.sabercraft.client.voyage.quest;

import net.minecraft.util.Mth;
import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: {@code slipnet}: the net across the head of the slipway, between two masts with a block at the top of each.
 * Its progress says how far it is hauled up: at 0 it lies in a heap across the way, then its upper rope rises at both
 * corners and sags between them, knot after knot comes off the ground, and at 1 it hangs with its belly over the heads of
 * whoever goes through below, stones along its lower rope. After every pull it swings and gives a little.
 *
 * <p>{@code slipnet:bare}: only the masts, once the net has been let go. {@code slipnet:over}: the net itself, thrown over
 * something that is as large as a crab: progress 0 is up between the masts, 1 is lying over it.
 *
 * <p>Its zero is on the ground in the middle, it lies along z; {@code quest.m8.Nets} leads it.
 */
final class SlipNet {
	private static final float MAST = 3.86F;
	private static final float TOP = 5.4F;
	/** Where the ropes go over the blocks: beside the masts, inwards. */
	private static final float BLOCK = 5.22F;
	private static final float SIDE = 3.62F;
	private static final float HANGS = 4.95F;
	private static final float DEEP = 2.35F;
	private static final int ACROSS = 24;
	private static final int DOWN = 7;
	private static final int TWINE = 0xFFCDB98C;

	private SlipNet() {
	}

	static void draw(MeshBuilder b, ActorView a, int detail) {
		float up = Mth.clamp(a.progress(), 0.0F, 1.0F);

		if (!a.variant.isEmpty()) {
			b.push().layer(MeshBuilder.Layer.SOLID).worldLight().white();

			if (a.variant.equals("over")) {
				mesh(b, new Over(up, a.time), Math.max(1, detail));
			} else {
				mast(b, -1);
				mast(b, 1);
			}

			b.white();
			b.pop();
			return;
		}

		float[] m = a.memory;
		// A spring that is struck by every change of pace: 0 where it was, 1 when, 2 how it swings, 3 how fast.
		float dt = m[1] == 0.0F ? 0.0F : Mth.clamp(a.time - m[1], 0.0F, 0.05F);

		if (dt > 0.0F) {
			float rises = (up - m[0]) / dt;
			m[3] += ((rises * 1.6F - m[2]) * 26.0F - m[3] * 1.5F) * dt;
			m[2] += m[3] * dt;
		}

		m[0] = up;
		m[1] = a.time;
		Hang h = new Hang(up, m[2], a.time);
		b.push().layer(MeshBuilder.Layer.SOLID).worldLight().white();

		for (int side = -1; side <= 1; side += 2) {
			mast(b, side);
			// From the corner of the net up to the block.
			Vector3f corner = h.at(side < 0 ? 0.0F : 1.0F, 0.0F);
			b.colour(TWINE).fit(CommonTiles.ROPE).pipe(0.028F, 5, corner.x, corner.y, corner.z, 0.0F, BLOCK, side * SIDE);
			b.white();
		}

		if (detail == 0) {
			far(b, h);
		} else {
			mesh(b, h, detail);
		}

		b.white();
		b.pop();
	}

	/** Where the net's knots are: across 0..1, down 0..1. */
	private interface Sheet {
		Vector3f at(float across, float down);
	}

	/** It lies over what struggles beneath: a round back, from there down to the ground, the rest in folds round about. */
	private record Over(float down, float time) implements Sheet {
		@Override
		public Vector3f at(float across, float along) {
			float z = (across - 0.5F) * 2.0F * 2.7F;
			float x = (along - 0.5F) * 2.0F * 1.75F;
			float r = Mth.sqrt(x * x + z * z);
			float round = (float) Mth.atan2(z, x);
			float back = r < 1.0F ? 1.24F * Mth.sqrt(1.0F - 0.72F * r * r) : Math.max(0.0F, 0.656F * (1.0F - (r - 1.0F) / 0.65F));
			float live = 0.05F * Mth.sin(this.time * 11.0F + round * 3.0F) * Mth.sin(this.time * 4.3F + r * 2.0F) * Math.min(1.0F, back * 1.5F);
			float fold = 0.045F + 0.05F * (1.0F + Mth.sin(round * 9.0F + r * 7.0F)) * Mth.clamp((r - 1.2F) * 2.0F, 0.0F, 1.0F);
			float low = Math.max(fold, back + live);
			// What has to go down the sides is missing at the rim.
			float in = r < 0.8F ? 1.0F : 1.0F - 0.2F * Mth.clamp(r - 0.8F, 0.0F, 1.0F);
			float t = Mth.clamp(this.down * 1.3F - 0.3F * r / 3.0F, 0.0F, 1.0F);
			return new Vector3f(x * Mth.lerp(t, 0.35F, in), Mth.lerp(t * t, 4.4F - 0.35F * along, low), z * Mth.lerp(t, 1.15F, in));
		}
	}

	private record Hang(float up, float swing, float time) implements Sheet {
		@Override
		public Vector3f at(float across, float down) {
			float belly = 4.0F * across * (1.0F - across);
			float corner = Mth.lerp(this.up, 0.1F, HANGS);
			float y = corner - belly * Mth.lerp(this.up, 0.75F, 0.24F) - down * DEEP - belly * down * (0.18F + Mth.clamp(this.swing, -0.5F, 0.5F) * 0.3F);
			// The weight along the lower rope draws the sides in.
			float z = (across - 0.5F) * 2.0F * SIDE * (1.0F - 0.05F * down * this.up);
			float x = down * belly * (Mth.clamp(this.swing, -0.6F, 0.6F) * 0.55F + 0.05F * Mth.sin(this.time * 0.8F + across * 3.0F)) * Math.min(1.0F, this.up * 3.0F);
			float under = 0.05F - y;

			if (under > 0.0F) {
				// What still lies there, in folds.
				float fold = under * 3.6F + across * 5.0F;
				x += (0.34F * Mth.sin(fold) + 0.1F * Mth.sin(across * 31.0F + under * 2.0F)) * Math.min(1.0F, under * 2.0F);
				z += 0.07F * Mth.sin(under * 5.0F + across * 17.0F);
				y = 0.05F + 0.07F * Math.min(1.0F, under) * (1.0F + Mth.sin(fold * 1.7F + across * 11.0F));
			}

			return new Vector3f(x, y, z);
		}
	}

	private static void mesh(MeshBuilder b, Sheet h, int detail) {
		// Meshes set on their corners: every other row is moved by half a mesh.
		Vector3f[][] knots = new Vector3f[DOWN * 2 + 1][ACROSS + 2];

		for (int r = 0; r < knots.length; r++) {
			boolean half = (r & 1) == 1;
			int n = half ? ACROSS + 1 : ACROSS;

			for (int i = 0; i <= n; i++) {
				float across = half ? Mth.clamp((i - 0.5F) / ACROSS, 0.0F, 1.0F) : i / (float) ACROSS;
				knots[r][i] = h.at(across, r / (float) (knots.length - 1));
			}
		}

		float thick = detail > 1 ? 0.013F : 0.019F;
		b.colour(TWINE).fit(CommonTiles.ROPE);

		for (int r = 0; r + 1 < knots.length; r++) {
			boolean half = (r & 1) == 1;

			for (int i = 0; i <= ACROSS; i++) {
				// (A straight row's knot goes on to the two below it, half a mesh to either side; and those come together again.)
				if (half) {
					strand(b, knots[r][i], knots[r + 1][i], thick);
					strand(b, knots[r][i + 1], knots[r + 1][i], thick);
				} else {
					strand(b, knots[r][i], knots[r + 1][i], thick);
					strand(b, knots[r][i], knots[r + 1][i + 1], thick);
				}
			}
		}

		// The ropes round it: strong above and below, thinner at the sides.
		edge(b, h, 0.0F, 0.034F);
		edge(b, h, 1.0F, 0.03F);

		for (int side = 0; side <= 1; side++) {
			float[] points = new float[(DOWN + 1) * 3];

			for (int r = 0; r <= DOWN; r++) {
				put(points, r, h.at(side, r / (float) DOWN));
			}

			b.pipe(0.024F, 5, points);
		}

		if (detail > 1) {
			for (int r = 1; r + 1 < knots.length; r += 1) {
				int n = (r & 1) == 1 ? ACROSS + 1 : ACROSS;

				for (int i = 0; i <= n; i++) {
					Vector3f k = knots[r][i];
					b.box(k.x - 0.021, k.y - 0.021, k.z - 0.021, k.x + 0.021, k.y + 0.021, k.z + 0.021);
				}
			}
		}

		// Corks along the upper rope, stones on short ends below.
		for (int i = 0; i < 9; i++) {
			Vector3f c = h.at((i + 0.5F) / 9.0F, 0.0F);
			b.fit(CommonTiles.PAINT).colour(i % 2 == 0 ? 0xFFC4553A : 0xFFE6DCC4);
			b.box(c.x - 0.07, c.y - 0.07, c.z - 0.11, c.x + 0.07, c.y + 0.07, c.z + 0.11);
		}

		for (int i = 0; i < 11; i++) {
			Vector3f c = h.at((i + 0.5F) / 11.0F, 1.0F);
			float r = 0.085F + 0.025F * Mth.sin(i * 2.3F);
			float y = Math.max(r, c.y - 0.2F);
			b.colour(TWINE).fit(CommonTiles.ROPE).pipe(0.012F, 3, c.x, c.y, c.z, c.x, y, c.z);
			b.white().fit(CommonTiles.ROCK).sphere(new Vector3f(c.x, y, c.z), r, 7, 5);
		}
	}

	/** From far off: the picture of a net on a sheet. */
	private static void far(MeshBuilder b, Sheet h) {
		b.colour(TWINE).fit(CommonTiles.NET).twoSided(true);

		for (int i = 0; i < 12; i++) {
			for (int r = 0; r < 4; r++) {
				b.quad(h.at(i / 12.0F, r / 4.0F), h.at((i + 1) / 12.0F, r / 4.0F), h.at((i + 1) / 12.0F, (r + 1) / 4.0F), h.at(i / 12.0F, (r + 1) / 4.0F), 0.0F, 0.0F, 1.0F, 1.0F, new Vector3f(1.0F, 0.2F, 0.0F));
			}
		}

		b.twoSided(false).fit(CommonTiles.ROPE);
		edge(b, h, 0.0F, 0.045F);
		edge(b, h, 1.0F, 0.045F);
	}

	private static void edge(MeshBuilder b, Sheet h, float down, float thick) {
		float[] points = new float[(ACROSS + 1) * 3];

		for (int i = 0; i <= ACROSS; i++) {
			put(points, i, h.at(i / (float) ACROSS, down));
		}

		b.pipe(thick, 5, points);
	}

	private static void put(float[] points, int i, Vector3f p) {
		points[i * 3] = p.x;
		points[i * 3 + 1] = p.y;
		points[i * 3 + 2] = p.z;
	}

	/** One strand between two knots: a thin prism of three sides. */
	private static void strand(MeshBuilder b, Vector3f p, Vector3f q, float thick) {
		Vector3f way = new Vector3f(q).sub(p);

		if (way.lengthSquared() < 1.0E-6F) {
			return;
		}

		Vector3f one = new Vector3f(way).cross(Math.abs(way.x) > Math.abs(way.y) ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F)).normalize(thick);
		Vector3f two = new Vector3f(way).cross(one).normalize(thick);

		for (int k = 0; k < 3; k++) {
			float w0 = k * Mth.TWO_PI / 3.0F;
			float w1 = (k + 1) * Mth.TWO_PI / 3.0F;
			Vector3f a = new Vector3f(one).mul(Mth.cos(w0)).add(new Vector3f(two).mul(Mth.sin(w0)));
			Vector3f c = new Vector3f(one).mul(Mth.cos(w1)).add(new Vector3f(two).mul(Mth.sin(w1)));
			b.quad(new Vector3f(p).add(a), new Vector3f(p).add(c), new Vector3f(q).add(c), new Vector3f(q).add(a), 0.0F, 0.0F, 0.3F, 0.6F, new Vector3f(a).add(c));
		}
	}

	private static void mast(MeshBuilder b, int side) {
		float z = side * MAST;
		b.fit(CommonTiles.BOARD_GREY);
		// In lengths, so that the grain does not stretch.
		for (int i = 0; i < 6; i++) {
			b.box(-0.1, i * 0.9 - 0.02, z - 0.1, 0.1, Math.min(TOP, (i + 1) * 0.9), z + 0.1);
		}

		// Two stays outwards into the ground, a foot of stones and wedges.
		b.fit(CommonTiles.ROPE).colour(TWINE).pipe(0.022F, 4, 0.0F, TOP - 0.35F, z, 1.5F, 0.02F, z + side * 0.25F).pipe(0.022F, 4, 0.0F, TOP - 0.35F, z, -1.5F, 0.02F, z + side * 0.25F);
		b.white().fit(CommonTiles.ROCK);

		for (int i = 0; i < 6; i++) {
			double w = i * 1.05 + side;
			float r = 0.15F + 0.03F * (i % 3);
			b.sphere(new Vector3f((float) Math.cos(w) * 0.24F, 0.04F, z + (float) Math.sin(w) * 0.24F), r, 6, 4);
		}

		// The arm at the top and the block on it.
		b.fit(CommonTiles.IRON).box(-0.12, TOP - 0.5, z - 0.12, 0.12, TOP - 0.44, z + 0.12).box(-0.12, TOP - 0.06, z - 0.12, 0.12, TOP + 0.02, z + 0.12);
		b.box(-0.035, TOP - 0.04, Math.min(z, side * (SIDE - 0.06)), 0.035, TOP + 0.03, Math.max(z, side * (SIDE - 0.06)));
		b.box(-0.07, BLOCK - 0.12, side * SIDE - 0.1, -0.045, TOP, side * SIDE + 0.1).box(0.045, BLOCK - 0.12, side * SIDE - 0.1, 0.07, TOP, side * SIDE + 0.1);
		b.fit(CommonTiles.BOARD_BROWN);
		b.pipe(0.085F, 10, -0.04F, BLOCK, side * SIDE, 0.04F, BLOCK, side * SIDE);
		// A cleat at the height of the hands.
		b.fit(CommonTiles.IRON).box(-0.03, 1.12, z - side * 0.1 - 0.05, 0.03, 1.18, z - side * 0.1 + 0.05).box(-0.13, 1.13, z - side * 0.16 - 0.02, 0.13, 1.17, z - side * 0.16 + 0.02);
	}
}
