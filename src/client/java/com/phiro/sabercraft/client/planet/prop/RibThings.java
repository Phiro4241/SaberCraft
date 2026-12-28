package com.phiro.sabercraft.client.planet.prop;

import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.HarbourTiles;
import com.phiro.sabercraft.client.interior.tiles.HomeTiles;
import com.phiro.sabercraft.client.interior.tiles.OutpostsTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.area.ribs.Bones;
import com.phiro.sabercraft.planet.area.ribs.Leviathan;

/** Phase 34: single bones, small skeletons and what the hunters of the valley made of them. */
final class RibThings {
	private static final int PALE = BoneModels.PALE;
	private static final int OLD = BoneModels.OLD;
	private static final int B = OutpostsTiles.BONE_OLD;

	private RibThings() {
	}

	static void init() {
		PropModels.add("ribs_bone", Kit.of(RibThings::bone));
		PropModels.add("ribs_calf", Kit.of(RibThings::calf));
		PropModels.add("ribs_beast", Kit.of(RibThings::beast));
		PropModels.add("ribs_walk", Kit.of(RibThings::walk));
		PropModels.add("ribs_tent", Kit.of(RibThings::tent));
		PropModels.add("ribs_tarp", Kit.of(RibThings::tarp));
		PropModels.add("ribs_rack", Kit.of(RibThings::rack));
		PropModels.add("ribs_totem", Kit.of(RibThings::totem));
		PropModels.add("ribs_trophy", Kit.of(RibThings::trophy));
		PropModels.add("ribs_tripod", Kit.of(RibThings::tripod));
		PropModels.add("ribs_post", Kit.of(k -> post(k, true)));
		PropModels.add("ribs_post_off", Kit.of(k -> post(k, false)));
		PropModels.add("ribs_nest", Kit.of(RibThings::nest));
		PropModels.add("ribs_glow", Kit.of(RibThings::glow));
		PropModels.add("ribs_dots", Kit.of(RibThings::dots));
		PropModels.add("ribs_caustic", Kit.of(RibThings::caustic));
		PropModels.add("ribs_tally", Kit.of(RibThings::tally));
		PropModels.add("ribs_chime", Kit.of(RibThings::chime));
	}

	private static int tone(Kit k, int i) {
		return Kit.mix(PALE, OLD, k.r(i + 700) * 0.9);
	}

	/** A long bone from the origin along +z: thin in the middle, a knuckle at each end. */
	private static void shank(Kit k, double l, double r, int seed) {
		k.b.push();
		k.b.rotateX(90.0F);
		k.mat(B, tone(k, seed)).scale(1.6);
		k.staves(8, 0, 0, r * 1.15, r * 0.2, r * 1.35, r * 0.9, r * 0.8, l * 0.16 + r, r * 0.66, l * 0.5, r * 0.78, l * 0.86 - r, r * 1.3, l - r * 0.9, r * 1.1, l - r * 0.15, 0, l);
		k.b.pop();

		for (int e = 0; e < 2; e++) {
			for (int s = -1; s <= 1; s += 2) {
				k.ball(s * r * 0.85, 0, e == 0 ? r * 0.55 : l - r * 0.55, r * 0.72, r * 0.78, r * 0.72, 7, 4, -90, 90);
			}
		}
	}

	/** Variant: see {@link Bones#code}. */
	private static void bone(Kit k) {
		double l = Bones.LENGTHS[k.v & 7];
		int pitch = k.v >> 3 & 7;
		double r = Bones.THICK[k.v >> 6 & 3];

		if (pitch == 0) {
			k.at(0, r * 0.7, -l / 2);
		} else {
			k.at(0, pitch == 7 ? 0 : -0.15, 0, 0, -Bones.PITCH[pitch], 0);
		}

		shank(k, l, r, 1);
		k.end();
	}

	private static void vertebra(Kit k, double r, double high, int seed) {
		// Along z.
		k.mat(B, tone(k, seed));
		k.bev(-r, -r * 0.9, -r * 0.95, r, r * 0.9, r * 0.95, r * 0.35);
		k.at(0, r * 0.7, 0, 0, 22, 0).box(-r * 0.18, 0, -r * 0.4, r * 0.18, high, r * 0.35).end();

		for (int s = -1; s <= 1; s += 2) {
			k.at(s * r * 0.8, 0.1 * r, 0, 0, 0, s * -12).box(s > 0 ? 0 : -r * 0.9, -r * 0.14, -r * 0.35, s > 0 ? r * 0.9 : 0, r * 0.14, r * 0.35).end();
		}
	}

	/** A rib from the origin (at the back) out to side s and down to the ground. */
	private static void rib(Kit k, double s, double out, double down, double r, int seed) {
		k.mat(B, tone(k, seed)).scale(1.6);
		k.tube(r, 5, false, 0, 0, 0, s * out * 0.55, -down * 0.02, -0.05, s * out * 0.92, -down * 0.28, -0.12, s * out, -down * 0.6, -0.2, s * out * 0.86, -down * 0.92, -0.3);
	}

	/** A young one of the great kind, 13 long, curled up as if asleep (its head at -x, its back to +z). */
	private static void calf(Kit k) {
		int n = 30;

		for (int i = 0; i < n; i++) {
			double u = i / (n - 1.0);
			double[] p = Bones.calf(u);
			double[] q = Bones.calf(u + 0.01);
			double yaw = Math.toDegrees(Math.atan2(q[0] - p[0], q[2] - p[2]));
			double r = 0.30 * (1.0 - 0.72 * Math.max(0.0, u - 0.25) / 0.75);
			// (The tail comes down to the ground; between the bones there is what held them.)
			k.at(p[0], p[1] - 0.14 * Math.pow(u, 4), p[2], yaw);
			vertebra(k, r, 0.55 * Math.sin(Math.PI * Math.min(1.0, 0.12 + u * 0.95)) + 0.05, i);
			k.bar(0, 0, -0.17, 0, 0, 0.17, r * 0.55, r * 0.55, 5);

			if (i >= 3 && i <= 14) {
				double t = (i - 3) / 11.0;
				double out = 0.75 + 0.75 * Math.sin(Math.PI * (0.15 + 0.75 * t));

				for (int s = -1; s <= 1; s += 2) {
					if (i * 2 + s == 17 || i * 2 + s == 24) {
						continue;
					}

					rib(k, s, out, p[1] + 0.12, 0.075, i * 2 + s);
				}
			}

			k.end();
		}

		// The head, laid down, the jaws closed.
		double[] p = Bones.calf(0.0);
		double[] q = Bones.calf(0.02);
		k.at(p[0], 0.0, p[2], Math.toDegrees(Math.atan2(p[0] - q[0], p[2] - q[2])));
		k.mat(B, PALE).scale(1.8);
		k.surface(14, 12, (a, b) -> {
			double t = b;
			double an = (a - 0.5) * Math.PI * 1.16;
			double w = 0.18 + 0.86 * Math.pow(Math.sin(Math.PI * Math.min(1.0, 0.16 + 0.86 * Math.pow(t, 0.72))), 0.9);
			double h = 0.42 + 0.78 * Math.sin(Math.PI * Math.min(1.0, 0.24 + 0.72 * Math.pow(t, 0.8)));
			double eye = Math.exp(-Math.pow((t - 0.36) / 0.09, 2) - Math.pow((Math.abs(an) - 1.0) / 0.32, 2));
			double r = 1.0 - 0.34 * eye;
			return Kit.p(Math.sin(an) * w * r, 0.12 + Math.cos(an) * h * r, t * 2.9 - 0.2);
		});

		for (int s = -1; s <= 1; s += 2) {
			k.mat(CommonTiles.PAINT, 0xFF2E241C).ball(s * 0.66, 0.58, 0.86, 0.1, 0.2, 0.24, 8, 5, -90, 90);
			k.mat(B, OLD).tube(0.11, 6, false, s * 0.84, 0.18, 0.5, s * 0.8, 0.1, 1.3, s * 0.56, 0.08, 2.1, s * 0.12, 0.07, 2.72);

			// Its small fins, folded out.
			for (int f = 0; f < 4; f++) {
				k.at(s * (1.2 + f * 0.13), 0.09, -1.5 - f * 0.16, s * (62 + f * 17));
				shank(k, 0.62, 0.06, f + 40);
				k.at(0, 0, 0.66);
				shank(k, 0.44, 0.045, f + 50);
				k.at(0, 0, 0.48);
				shank(k, 0.3, 0.035, f + 60);
				k.end().end().end();
			}
		}

		k.end();
	}

	/** Small skeletons: 0 a coiled eel, 1 a big fish on its side, 2 a gull with six wings, spread, 3 a runner on four legs, lying. */
	private static void beast(Kit k) {
		switch (k.kind(4)) {
			case 0 -> {
				int n = 46;

				for (int i = 0; i < n; i++) {
					double u = i / (double) n;
					double a = u * Math.PI * 4.6;
					double r = 1.55 - 1.2 * u;
					double rr = 0.075 * (1.0 - 0.6 * u) + 0.02;
					k.at(Math.cos(a) * r, 0.14, Math.sin(a) * r, -Math.toDegrees(a));
					k.mat(B, tone(k, i)).bev(-rr, -rr, -rr * 1.5, rr, rr, rr * 1.5, rr * 0.4);

					if (i > 2) {
						for (int s = -1; s <= 1; s += 2) {
							k.tube(rr * 0.32, 3, false, 0, 0, 0, s * 0.22 * (1.1 - u), 0.04, -0.04, s * 0.30 * (1.1 - u), -0.12, -0.10);
						}
					}

					k.end();
				}

				k.at(1.56, 0, -0.1, 176).size(0.34);
				PropModels.of("skull").draw(k.b, 1);
				k.end();
			}
			case 1 -> {
				k.at(0, 0.12, 0);

				for (int i = 0; i < 20; i++) {
					double z = 1.5 - i * 0.18;
					double r = 0.07 - i * 0.002;
					k.mat(B, tone(k, i)).at(0, 0, z).bev(-r, -r, -0.07, r, r, 0.07, 0.02);
					double l = 0.75 * Math.sin(Math.PI * (0.18 + 0.72 * i / 20.0));
					k.tube(0.018, 3, false, 0, 0, 0, l * 0.6, 0.07, -0.18, l, 0.0, -0.5);
					k.tube(0.018, 3, false, 0, 0, 0, -l * 0.7, 0.05, -0.16, -l * 1.1, 0.0, -0.42).end();
				}

				k.mat(B, PALE).ball(0.03, 0.05, 1.95, 0.42, 0.16, 0.56, 10, 6, -90, 90);
				k.mat(CommonTiles.PAINT, 0xFF2E241C).ball(0.05, 0.17, 2.02, 0.11, 0.07, 0.12, 8, 4, -90, 90);

				for (int i = -4; i <= 4; i++) {
					k.mat(B, tone(k, i + 60)).bar(0, 0, -1.96, i * 0.14, 0.02, -2.75 - Math.abs(i) * 0.06, 0.022, 0.012, 4);
				}

				k.end();
			}
			case 2 -> {
				for (int i = -2; i < 9; i++) {
					double r = 0.05;
					k.mat(B, tone(k, i)).at(0, 0.12, 0.5 - i * 0.12).bev(-r, -r, -0.05, r, r, 0.05, 0.015).end();
				}

				k.mat(B, PALE).ball(0, 0.16, 0.86, 0.11, 0.11, 0.15, 8, 5, -90, 90).bar(0, 0.14, 0.95, 0.02, 0.08, 1.3, 0.05, 0.01, 5);

				for (int p = 0; p < 3; p++) {
					for (int s = -1; s <= 1; s += 2) {
						k.at(s * 0.06, 0.1, 0.36 - p * 0.32, s * (64 + p * 24));
						shank(k, 0.8, 0.032, p + 20);
						k.at(0, 0, 0.8, s * -34);
						shank(k, 0.95, 0.028, p + 30);

						for (int f = 0; f < 5; f++) {
							k.mat(CommonTiles.BOARD_GREY, 0xFFE8E0D0).at(0, 0.0, 0.18 + f * 0.17, s * (54 + f * 9)).box(-0.035, 0, 0, 0.035, 0.012, 0.62 - f * 0.05).end();
						}

						k.end().end();
					}
				}
			}
			default -> {
				k.at(0, 0.34, 0);

				for (int i = 0; i < 15; i++) {
					double z = 0.95 - i * 0.14;
					double y = 0.12 * Math.sin(i * 0.22);
					k.at(0.05 * i * 0.2, y, z);
					vertebra(k, 0.08 - i * 0.002, 0.16, i);

					if (i > 0 && i < 9) {
						rib(k, 1, 0.42, 0.36, 0.028, i);
						rib(k, -1, 0.42, 0.36, 0.028, i + 20);
					}

					k.end();
				}

				k.end();

				for (int s = -1; s <= 1; s += 2) {
					for (int e = 0; e < 2; e++) {
						k.at(s * 0.2, 0.06 + k.low(s * 0.7, e == 0 ? 0.6 : -0.9, 0.3), e == 0 ? 0.78 : -0.9, s * (70 + e * 30));
						shank(k, 0.62, 0.05, e + 30);
						k.at(0, 0, 0.62, s * 65);
						shank(k, 0.66, 0.04, e + 40);
						k.end().end();
					}
				}

				k.at(0.05, 0, 1.55, 14).size(0.42);
				PropModels.of("skull").draw(k.b, 2);
				k.end();
			}
		}
	}

	/** Planks along the great back, a rope on posts: variant = how far along (pieces of {@link Bones#WALK_STEP}). */
	private static void walk(Kit k) {
		Vec3 foot = Bones.walkFoot(k.v);
		double from = Bones.walkFrom(k.v);

		for (int i = 0; i < 6; i++) {
			double a = from + (i + 0.5) * Bones.WALK_STEP / 6;
			Vec3 at = Bones.walk(a, Bones.WALK_SIDE);
			Vec3 way = Bones.walk(a + 0.3, Bones.WALK_SIDE).subtract(Bones.walk(a - 0.3, Bones.WALK_SIDE)).normalize();
			Vec3 right = Leviathan.right(a);
			Vec3 up = right.cross(way).normalize();

			if (k.r(i) < 0.07) {
				continue;
			}

			k.b.push();
			Vector3f o = BoneModels.local(at, foot);
			k.b.translate(o.x, o.y, o.z).basis(right.scale(-1.0).toVector3f(), up.toVector3f(), way.scale(-1.0).toVector3f());
			k.b.rotateY((float) k.r(i + 10, -5, 5));
			double w = Bones.WALK_WIDE / 2 + k.r(i + 20, -0.05, 0.14);
			k.mat(k.r(i + 30) < 0.3 ? CommonTiles.BOARD_BROWN : CommonTiles.BOARD_GREY).box(-w, -0.09, -0.155, w, -0.02, 0.155);
			k.b.pop();
		}

		// A post outside, a rope to the next.
		Vector3f a = BoneModels.local(Bones.walk(from, Bones.WALK_SIDE + Bones.WALK_WIDE / 2 + 0.06), foot);
		Vector3f b = BoneModels.local(Bones.walk(from + Bones.WALK_STEP, Bones.WALK_SIDE + Bones.WALK_WIDE / 2 + 0.06), foot);
		k.mat(B, OLD).bar(a.x, a.y - 0.35, a.z, a.x, a.y + 1.0, a.z, 0.06, 0.045, 6).ball(a.x, a.y + 1.02, a.z, 0.085, 6, 4);
		k.mat(CommonTiles.ROPE).rope(a.x, a.y + 0.92, a.z, b.x, b.y + 0.92, b.z, 0.12, 0.02).rope(a.x, a.y + 0.48, a.z, b.x, b.y + 0.48, b.z, 0.08, 0.016);
		// Bearers under the planks, tied to the vertebrae.
		Vector3f c = BoneModels.local(Bones.walk(from + 0.4, Bones.WALK_SIDE - Bones.WALK_WIDE / 2), foot);
		Vector3f d = BoneModels.local(Bones.walk(from + 0.4, Bones.WALK_SIDE + Bones.WALK_WIDE / 2 + 0.1), foot);
		k.mat(CommonTiles.WOOD_GREY).beam(c.x, c.y - 0.16, c.z, d.x, d.y - 0.16, d.z, 0.1, 0.12);

		// Two stringers over them, from one piece of the way to the next.
		for (int s = -1; s <= 1; s += 2) {
			for (int i = 0; i < 2; i++) {
				Vector3f e = BoneModels.local(Bones.walk(from + i * Bones.WALK_STEP / 2, Bones.WALK_SIDE + s * Bones.WALK_WIDE * 0.32), foot);
				Vector3f f = BoneModels.local(Bones.walk(from + (i + 1) * Bones.WALK_STEP / 2, Bones.WALK_SIDE + s * Bones.WALK_WIDE * 0.32), foot);
				k.beam(e.x, e.y - 0.12, e.z, f.x, f.y - 0.12, f.z, 0.09, 0.07);
			}
		}

		if (k.v % 4 == 1) {
			k.mat(CommonTiles.CANVAS_WORN, k.pick(50, Kit.RED, Kit.OCHRE, Kit.TEAL)).both(true).surface(3, 2, (s, t) -> Kit.p(a.x + 0.06 + 0.4 * s, a.y + 0.98 - 0.3 * t, a.z + 0.08 * Math.sin(s * 6))).both(false);
		}
	}

	/** A long tent over three pairs of ribs, open to +z: 4 wide, 5.4 long, 3 high. */
	private static void tent(Kit k) {
		double[] zs = {2.5, 0.0, -2.5};

		for (int i = 0; i < 3; i++) {
			for (int s = -1; s <= 1; s += 2) {
				k.mat(B, tone(k, i * 2 + s)).scale(1.6);
				k.tube(0.11, 7, false, s * 2.12, -0.3, zs[i], s * 2.16, 0.8, zs[i], s * 1.78, 1.8, zs[i], s * 1.0, 2.62, zs[i], s * -0.3, 3.18 + 0.08 * i, zs[i] + s * 0.07);
			}

			k.mat(CommonTiles.ROPE).hoop(0, 3.0, zs[i], 0.14, 0.035, 8, 4, 0);
		}

		k.mat(CommonTiles.WOOD_GREY).beam(0, 2.96, -2.9, 0, 2.96, 2.9, 0.1, 0.1);
		// The hide: both sides from the ridge down, sagging between the ribs; its edge turned up at the front.
		k.mat(OutpostsTiles.HIDE).scale(2.9).both(true);

		for (int side = -1; side <= 1; side += 2) {
			int s = side;
			k.surface(12, 10, (a, b) -> {
				double z = 2.75 - 5.4 * a;
				double sag = 0.10 * Math.sin(Math.abs(z) / 2.5 * Math.PI);
				double t = b;
				double x = t < 0.36 ? 1.04 * t / 0.36 : t < 0.68 ? 1.04 + 0.78 * (t - 0.36) / 0.32 : 1.82 + 0.40 * Math.sin((t - 0.68) / 0.32 * Math.PI / 2);
				double y = 3.06 - 0.40 * Math.min(1, t / 0.36) - 0.84 * Math.clamp((t - 0.36) / 0.32, 0, 1) - 1.80 * Math.max(0, (t - 0.68) / 0.32);
				return Kit.p(s * (x + 0.1 - sag * 0.8), y - sag * (1 - t) + 0.02, z);
			});
		}

		// The back wall.
		k.surface(8, 6, (a, b) -> {
			double y = 2.95 * (1 - b);
			double w = y > 2.6 ? 1.1 * (2.95 - y) / 0.35 : y > 1.8 ? 1.05 + 0.75 * (2.6 - y) / 0.8 : 1.85 + 0.3 * (1.8 - y) / 1.8;
			return Kit.p((a * 2 - 1) * w, y, -2.62 - 0.12 * Math.sin(a * Math.PI) * Math.sin(b * Math.PI));
		}).both(false);
		// Bones that hold the hem, a skull over the door.
		for (int s = -1; s <= 1; s += 2) {
			k.at(s * 2.36, 0.1, -0.4 + s * 0.5, 4);
			k.at(0, 0, -1.6);
			shank(k, 3.2, 0.1, s + 5);
			k.end().end();
		}

		k.at(0, 2.94, 2.72).size(0.42);
		PropModels.of("skull").draw(k.b, 2);
		k.end();
		k.mat(CommonTiles.ROPE).rope(0, 3.0, 2.9, 0, 0.1, 4.6, 0.1, 0.02);
		k.mat(B, OLD).bar(0, -0.1, 4.7, 0, 0.4, 4.5, 0.05, 0.04, 5);
	}

	/** A hide on four bones, 4.4 x 3.4: a roof to work under, high at +z. */
	private static void tarp(Kit k) {
		double[][] at = {{-2.1, 1.6, 2.75}, {2.1, 1.6, 2.6}, {2.1, -1.6, 2.05}, {-2.1, -1.6, 2.15}};

		for (int i = 0; i < 4; i++) {
			k.mat(B, tone(k, i)).scale(1.6).tube(0.1, 7, false, at[i][0] * 1.08, -0.3, at[i][1] * 1.08, at[i][0] * 1.06, at[i][2] * 0.5, at[i][1] * 1.04, at[i][0], at[i][2] + 0.1, at[i][1]);
			k.mat(CommonTiles.ROPE).rope(at[i][0], at[i][2], at[i][1], at[i][0] * 1.5, 0.05, at[i][1] * 1.5, 0.06, 0.016);
			k.mat(CommonTiles.WOOD_GREY).bar(at[i][0] * 1.53, -0.1, at[i][1] * 1.53, at[i][0] * 1.49, 0.25, at[i][1] * 1.49, 0.03, 0.03, 4);
		}

		k.mat(OutpostsTiles.HIDE).scale(2.6).both(true).surface(10, 8, (a, b) -> {
			double front = 2.75 + (2.6 - 2.75) * a;
			double back = 2.15 + (2.05 - 2.15) * a;
			double y = front + (back - front) * b - 0.42 * 4 * a * (1 - a) * 0.6 - 0.42 * 4 * b * (1 - b) * 0.5;
			return Kit.p(-2.2 + 4.4 * a, y, 1.7 - 3.4 * b);
		}).both(false);

		if (k.kind(2) == 1) {
			// Charms along the front edge.
			for (int i = 0; i < 6; i++) {
				double x = -1.6 + i * 0.64;
				double y = 2.77 - 0.15 * (x + 2.2) / 4.4 - 0.6 * 0.42 * 4 * ((x + 2.2) / 4.4) * (1 - (x + 2.2) / 4.4);
				k.mat(CommonTiles.ROPE).bar(x, y, 1.7, x, y - 0.35 - 0.12 * (i % 3), 1.7, 0.008, 0.008, 3);
				k.mat(i % 2 == 0 ? OutpostsTiles.TOOTH : CommonTiles.SHELL).ball(x, y - 0.42 - 0.12 * (i % 3), 1.7, 0.05, 0.1, 0.05, 6, 4, -90, 90);
			}
		}
	}

	/** A frame of bones with a hide stretched in it to dry (looks to +z). */
	private static void rack(Kit k) {
		k.at(0, 0, 0, 0, -9, 0);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(B, tone(k, s + 2)).bar(s * 1.15, -0.2, 0, s * 1.05, 2.3, 0, 0.085, 0.065, 7);
		}

		k.mat(B, OLD).bar(-1.35, 2.12, 0.05, 1.35, 2.16, 0.05, 0.07, 0.06, 7).bar(-1.3, 0.36, 0.05, 1.3, 0.32, 0.05, 0.06, 0.07, 7);
		boolean painted = k.kind(2) == 0;
		k.mat(painted ? OutpostsTiles.HIDE : CommonTiles.LEATHER, painted ? 0xFFFFFFFF : 0xFFD8B898).scale(painted ? 1.8 : 1.0).both(true).surface(8, 8, (a, b) -> {
			double x = a * 2 - 1;
			double y = b * 2 - 1;
			double w = 0.86 - 0.14 * (1 - y * y) + 0.06 * Math.sin(y * 9);
			return Kit.p(x * w, 1.24 - y * (0.74 - 0.12 * (1 - x * x)), 0.06 * Math.sin(a * Math.PI) * Math.sin(b * Math.PI));
		}).both(false);
		k.mat(CommonTiles.ROPE);

		for (int i = 0; i < 5; i++) {
			double t = i / 4.0;
			k.bar(-0.78 + 1.56 * t, 1.92 - 0.1 * Math.sin(Math.PI * t), 0.02, -0.9 + 1.8 * t, 2.12, 0.05, 0.012, 0.012, 3).bar(-0.78 + 1.56 * t, 0.56 + 0.1 * Math.sin(Math.PI * t), 0.02, -0.9 + 1.8 * t, 0.36, 0.05, 0.012, 0.012, 3);
			k.bar(-0.8, 0.62 + 1.2 * t, 0.02, -1.1, 0.6 + 1.3 * t, 0, 0.012, 0.012, 3).bar(0.8, 0.62 + 1.2 * t, 0.02, 1.1, 0.6 + 1.3 * t, 0, 0.012, 0.012, 3);
		}

		k.end();
	}

	/** Skulls one over the other on a long bone, cloth in the wind: who hunts here says so (5.4 high). */
	private static void totem(Kit k) {
		k.mat(CommonTiles.ROCK).rock(0.5, 0.1, 0.2, 0.42, 0.34, 0.4, 3, true).rock(-0.45, 0.1, 0.3, 0.4, 0.3, 0.36, 5, true).rock(0.0, 0.1, -0.5, 0.46, 0.32, 0.4, 7, true);
		k.mat(B, OLD).scale(1.6).tube(0.15, 8, false, 0, -0.3, 0, 0.05, 1.5, 0, -0.04, 3.2, 0.03, 0.06, 5.3, 0);
		double[][] at = {{1.35, 0.5, 6}, {2.35, 0.42, -12}, {3.2, 0.36, 10}, {3.95, 0.3, -6}};

		for (int i = 0; i < 4; i++) {
			k.at(0, at[i][0], 0.12, at[i][2], -6, 0).size(at[i][1]);
			PropModels.of("skull").draw(k.b, i + 1);
			k.end();
			k.mat(CommonTiles.ROPE).hoop(0, at[i][0] + 0.03, 0, 0.19, 0.028, 9, 4, 1);
		}

		// Two horns at the top, cloths.
		for (int side = -1; side <= 1; side += 2) {
			int s = side;
			k.mat(B, PALE).tube(0.07, 6, false, 0, 4.75, 0, s * 0.5, 4.8, 0, s * 0.86, 5.15, 0.02, s * 0.9, 5.6, 0.05);
			int paint = s > 0 ? Kit.RED : Kit.OCHRE;
			k.mat(CommonTiles.CANVAS_WORN, paint).both(true).surface(3, 6, (a, b) -> Kit.p(s * (0.5 + 0.26 * a + 0.08 * b), 4.78 - 1.5 * b, 0.1 * Math.sin(b * 6 + a) + 0.05)).both(false);
		}

		k.mat(OutpostsTiles.NOTCHES).onSouth(-0.2, 0.4, 0.2, 1.1, 0.18, 0, 0, 1, 1);
	}

	/** On a post: 0 open jaws one could stand in, 1 a claw as long as an arm, 2 a wheel of teeth. */
	private static void trophy(Kit k) {
		int kind = k.kind(3);
		k.mat(CommonTiles.WOOD_GREY).bar(0, -0.2, 0, 0.02, kind == 0 ? 1.3 : 1.9, 0, 0.075, 0.06, 7);

		if (kind == 0) {
			k.at(0, 1.9, 0, 0, -8, 0);

			for (int h = -1; h <= 1; h += 2) {
				k.mat(B, PALE).scale(1.6).tube(0.11, 7, false, -0.75, h * 0.12, -0.2, -0.66, h * 0.55, 0.12, 0, h * 0.86, 0.3, 0.66, h * 0.55, 0.12, 0.75, h * 0.12, -0.2);

				for (int i = 0; i < 9; i++) {
					double a = (i / 8.0 - 0.5) * 2.2;
					double x = Math.sin(a) * 0.68;
					double y = h * (0.22 + 0.58 * Math.cos(a));
					k.mat(OutpostsTiles.TOOTH).bar(x, y, 0.26 * Math.cos(a), x * 0.86, y - h * (0.26 + 0.1 * (i % 2)), 0.34 * Math.cos(a) + 0.04, 0.05, 0.006, 5);
				}
			}

			k.mat(CommonTiles.ROPE).hoop(-0.78, 0, -0.2, 0.13, 0.03, 8, 4, 0).hoop(0.78, 0, -0.2, 0.13, 0.03, 8, 4, 0);
			k.mat(CommonTiles.WOOD_GREY).bar(-0.86, 0, -0.24, 0.86, 0, -0.24, 0.05, 0.05, 6).bar(0, -0.75, -0.18, 0, 0.7, -0.18, 0.045, 0.045, 6);
			k.end();
		} else if (kind == 1) {
			k.mat(OutpostsTiles.TOOTH, 0xFFD8C8A8).tube(0.13, 7, false, 0, 1.75, 0.04, 0.12, 2.1, 0.2, 0.1, 2.35, 0.5, 0.0, 2.3, 0.85).bar(0, 2.3, 0.85, -0.06, 2.12, 1.12, 0.12, 0.01, 7);
			k.mat(CommonTiles.ROPE).hoop(0.02, 1.78, 0.02, 0.15, 0.035, 9, 4, 1).hoop(0.02, 1.68, 0.02, 0.13, 0.03, 9, 4, 1);
			k.mat(CommonTiles.CANVAS_WORN, Kit.RED).both(true).surface(2, 4, (a, b) -> Kit.p(0.06 + 0.16 * a, 1.68 - 0.8 * b, 0.12 + 0.05 * Math.sin(b * 6))).both(false);
		} else {
			k.mat(B, OLD).hoop(0, 2.1, 0.05, 0.55, 0.05, 18, 5, 2);

			for (int i = 0; i < 16; i++) {
				double a = i * Math.PI / 8;
				k.mat(OutpostsTiles.TOOTH).bar(Math.cos(a) * 0.55, 2.1 + Math.sin(a) * 0.55, 0.05, Math.cos(a) * 0.86, 2.1 + Math.sin(a) * 0.86, 0.09, 0.055, 0.006, 5);
			}

			k.mat(CommonTiles.ROPE).bar(-0.5, 2.1, 0.05, 0.5, 2.1, 0.05, 0.015, 0.015, 3).bar(0, 1.6, 0.05, 0, 2.6, 0.05, 0.015, 0.015, 3);
			k.mat(CommonTiles.SHELL, 0xFFE8B0A0).ball(0, 2.1, 0.08, 0.13, 0.13, 0.06, 9, 5, -90, 90);
		}
	}

	/** Three bones over a fire with a pot that hangs in a chain. */
	private static void tripod(Kit k) {
		for (int i = 0; i < 3; i++) {
			double a = i * Math.PI * 2 / 3 + 0.5;
			k.mat(B, tone(k, i)).bar(Math.cos(a) * 1.05, -0.2, Math.sin(a) * 1.05, Math.cos(a) * -0.14, 2.2, Math.sin(a) * -0.14, 0.07, 0.05, 6);
		}

		k.mat(CommonTiles.ROPE).hoop(0, 1.98, 0, 0.13, 0.035, 8, 4, 1);
		k.chain(0, 1.95, 0, 0.9, 0.05);
		k.at(0, 0.62, 0).mat(CommonTiles.IRON).lathe(12, 0, 0, 0.2, 0.02, 0.31, 0.14, 0.33, 0.3, 0.28, 0.42, 0.31, 0.45, 0.27, 0.45, 0.25, 0.38, 0, 0.36);
		k.mat(HomeTiles.SOUP).disc(0, 0.375, 0, 0.25, 12, true).mat(CommonTiles.IRON).bow(-0.29, 0.42, 0, 0.29, 0.42, 0, 0, 0.24, 0, 0.014, 8, 4).end();
	}

	/** A lamp post made of one curved bone, 3 high; the lamp hangs 0.8 before it. */
	private static void post(Kit k, boolean lit) {
		k.mat(B, tone(k, 1)).scale(1.6).tube(0.12, 8, false, 0, -0.3, 0, -0.02, 1.0, -0.12, 0, 2.1, -0.05, 0, 2.85, 0.35, 0, 2.95, 0.85);
		k.mat(CommonTiles.ROCK).rock(0.2, 0.02, 0.15, 0.3, 0.2, 0.26, k.v + 2, true).rock(-0.22, 0.02, -0.1, 0.28, 0.22, 0.3, k.v + 5, true);
		k.mat(CommonTiles.ROPE).hoop(0, 2.93, 0.8, 0.13, 0.025, 8, 4, 0).bar(0, 2.86, 0.8, 0, 2.62, 0.8, 0.014, 0.014, 4);
		k.at(0, 2.14, 0.8);
		CommonLamps.lantern(k, 6, 0.15, 0.4, lit, 0xFFFFFFFF);
		k.end();
		k.mat(CommonTiles.CANVAS_WORN, k.pick(9, Kit.RED, Kit.OCHRE)).both(true).surface(1, 3, (a, b) -> Kit.p(-0.1 + 0.2 * a, 1.9 - 0.6 * b, 0.10 + 0.04 * Math.sin(b * 5))).both(false);
	}

	/** Where the big one sleeps: weed, cloth, bones, a boat's plank, pressed into a ring 5 wide. */
	private static void nest(Kit k) {
		for (int i = 0; i < 40; i++) {
			double a = i * 2.39996;
			double r = 1.75 + k.r(i, -0.35, 0.45);
			int kind = i % 6;
			k.at(Math.cos(a) * r, 0.05 + k.r(i + 50, 0, 0.45), Math.sin(a) * r, 90 - Math.toDegrees(a) + 90 + k.r(i + 100, -28, 28), k.r(i + 150, -12, 12), 0);

			if (kind == 0) {
				k.at(0, 0, -0.8);
				shank(k, k.r(i + 200, 1.2, 1.9), 0.07, i);
				k.end();
			} else if (kind == 1) {
				k.mat(CommonTiles.BOARD_GREY).box(-0.1, 0, -0.9, 0.1, 0.06, 0.9);
			} else {
				k.mat(kind < 4 ? CommonTiles.KELP : CommonTiles.SHRUB, 0xFFC8B088).both(true);
				k.surface(2, 5, (s, t) -> Kit.p(-0.35 + 0.7 * s, 0.24 * Math.sin(s * Math.PI) * Math.sin(t * Math.PI) + 0.05, -0.9 + 1.8 * t)).both(false);
			}

			k.end();
		}

		k.mat(CommonTiles.BURLAP, 0xFFB0A080).heap(0, -0.05, 0, 1.6, 0.25, 1.6, 4, 0.5);
		k.at(0.4, 0.2, 0.3, 40).size(0.4);
		PropModels.of("skull").draw(k.b, 3);
		k.end();
	}

	/** Small living lamps: caps on stalks (0), a coral fan (1), tubes (2): teal, some rose. */
	private static void glow(Kit k) {
		int n = 4 + (int) k.r(1, 0, 4);
		int cold = k.kind(4) == 3 ? 0xFFE89AA8 : 0xFF6FE0CC;

		for (int i = 0; i < n; i++) {
			double a = i * 2.4 + k.r(i + 3);
			double r = i == 0 ? 0 : k.r(i + 10, 0.14, 0.42);
			double x = Math.cos(a) * r;
			double z = Math.sin(a) * r;
			double h = k.r(i + 20, 0.16, i == 0 ? 0.75 : 0.5);

			if (k.kind(3) == 2) {
				k.mat(CommonTiles.LICHEN, Kit.shade(cold, 0.7)).latheAt(x, -0.1, z, 7, 0.06, 0, 0.05, h, 0.075, h + 0.14);
				k.mat(CommonTiles.PAINT, Kit.shade(cold, 0.95)).bright().disc(x, h + 0.02, z, 0.066, 8, true).lit();
			} else {
				k.mat(CommonTiles.PAINT, Kit.mix(cold, 0xFFF0EAD8, 0.6)).post(x, z, -0.1, h, 0.022, 0.016, 5);
				double c = k.r(i + 30, 0.07, 0.17);
				k.mat(CommonTiles.PAINT, Kit.shade(cold, k.r(i + 40, 0.55, 0.85))).bright().latheAt(x, h - 0.03, z, 9, c, 0, c * 0.85, c * 0.35, c * 0.4, c * 0.62, 0, c * 0.7).disc(x, h - 0.03, z, c, 9, false).lit();
			}
		}

		k.holo(CommonTiles.GLOW_SPOT, cold & 0xFFFFFF, 60).both(true).quad(Kit.p(-0.8, 0.03, -0.8), Kit.p(-0.8, 0.03, 0.8), Kit.p(0.8, 0.03, 0.8), Kit.p(0.8, 0.03, -0.8), 0, 0, 1, 1).both(false).lit();
	}

	/** Living specks on a wall, 2.4 wide (back at z -0.5). */
	private static void dots(Kit k) {
		int cold = k.kind(3) == 2 ? 0xFFB8D8 : 0x7FF0DC;
		k.holo(OutpostsTiles.CAVE_DOTS, cold, 215).quad(Kit.p(-1.2, 1.7, -0.44), Kit.p(-1.2, -0.7, -0.44), Kit.p(1.2, -0.7, -0.44), Kit.p(1.2, 1.7, -0.44), 0, 0, 1, 1).lit();
	}

	/** The light of the water on the rock over it: 6 x 6, facing down. */
	private static void caustic(Kit k) {
		k.holo(OutpostsTiles.CAUSTIC, 0x7FE8DC, 120).surface(4, 4, (a, b) -> {
			double x = (a - 0.5) * 6.4;
			double z = (b - 0.5) * 6.4;
			return Kit.p(x, 0.92 - 0.05 * (x * x + z * z), z);
		}, null, 0, 0, 1, 1).lit();
	}

	/** The stump of a rib with marks cut in: who came, what they saw (faces +z), 1.7 high. */
	private static void tally(Kit k) {
		k.at(0, 0, 0, 0, -5, 4);
		k.mat(B, PALE).scale(1.6).staves(10, 0.36, -0.3, 0.34, 0.4, 0.31, 1.1, 0.33, 1.6);
		k.mat(OutpostsTiles.BONE_BREAK).disc(0, 1.6, 0, 0.33, 10, true);
		k.glass(OutpostsTiles.NOTCHES, 0xFFFFFF, 235).surface(4, 2, (a, b) -> {
			double an = (a - 0.5) * 1.9;
			return Kit.p(Math.sin(an) * 0.35, 1.4 - 1.0 * b, Math.cos(an) * 0.35);
		}, null, 0, 0, 1, 1).lit();
		k.end();
	}

	/** Bones on strings that knock together in the wind; the origin is the cell it hangs in (top at y + 1). */
	private static void chime(Kit k) {
		k.mat(CommonTiles.ROPE).bar(0, 1.0, 0, 0, 0.72, 0, 0.012, 0.012, 4);
		k.mat(CommonTiles.WOOD_GREY).hoop(0, 0.72, 0, 0.2, 0.022, 10, 4, 1).bar(-0.2, 0.72, 0, 0.2, 0.72, 0, 0.014, 0.014, 4).bar(0, 0.72, -0.2, 0, 0.72, 0.2, 0.014, 0.014, 4);

		for (int i = 0; i < 6; i++) {
			double a = i * Math.PI / 3;
			double l = k.r(i, 0.35, 0.8);
			k.mat(CommonTiles.ROPE).bar(Math.cos(a) * 0.2, 0.72, Math.sin(a) * 0.2, Math.cos(a) * 0.2, 0.45 - k.r(i + 9) * 0.4, Math.sin(a) * 0.2, 0.007, 0.007, 3);
			k.at(Math.cos(a) * 0.2, 0.45 - k.r(i + 9) * 0.4, Math.sin(a) * 0.2, 0, 90, 0);
			shank(k, l, 0.035, i);
			k.end();
		}

		k.mat(HarbourTiles.BRONZE).ball(0, -0.1, 0, 0.05, 7, 4);
		k.mat(CommonTiles.ROPE).bar(0, 0.72, 0, 0, -0.06, 0, 0.007, 0.007, 3);
	}
}
