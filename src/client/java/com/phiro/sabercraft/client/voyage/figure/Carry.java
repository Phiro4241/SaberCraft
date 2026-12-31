package com.phiro.sabercraft.client.voyage.figure;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.voyage.Actor;

/** Phase 34: how the arms hold what is in the hands while nothing is done with it. */
final class Carry {
	private Carry() {
	}

	static void hold(Stance s, Motion m) {
		if (m.right != null) {
			hold(s, m, m.right, -1);
		}

		if (m.left != null) {
			hold(s, m, m.left, 1);
		}
	}

	/**
	 * The hand turned so that the blade (or pole) in it points to u: the fingers across it, as near
	 * ahead as can be. A ring saber's blades run across its grip: there the grip goes away from the
	 * body, and the blade as the fingers do.
	 */
	static void blade(Stance s, Motion m, int side, float ux, float uy, float uz) {
		float l = Mth.sqrt(ux * ux + uy * uy + uz * uz);
		ux /= l;
		uy /= l;
		uz /= l;
		boolean ring = m.right != null && m.right.hold == Things.Hold.RING && side < 0;
		float fx = ring ? 0.25F : -0.25F;
		float fy = ring ? 0.35F : 0.0F;
		float fz = 1.0F;

		if (Math.abs(ux * fx + uy * fy + uz * fz) > (ring ? 0.95F : 0.85F)) {
			fx = ring ? 1.0F : -0.2F;
			fy = ring ? 0.1F : uz > 0.0F ? -1.0F : 1.0F;
			fz = ring ? 0.0F : 0.2F;
		}

		float d = ux * fx + uy * fy + uz * fz;
		fx -= d * ux;
		fy -= d * uy;
		fz -= d * uz;

		if (ring) {
			s.wrist(side, ux, uy, uz, fx, fy, fz);
		} else {
			s.wrist(side, fx, fy, fz, ux, uy, uz);
		}
	}

	static void hold(Stance s, Motion m, Things.Thing thing, int side) {
		float p = m.phase * Mth.TWO_PI;
		float w = m.walk;
		// A held arm still goes a little with the step.
		float beat = Mth.cos(p) * (side < 0 ? -0.022F : 0.022F) * w * (1.0F + m.run);
		float bob = Mth.sin(2.0F * p) * 0.008F * w * (1.0F + m.run * 2.0F);
		boolean sits = m.pose == Actor.Pose.SIT || m.pose == Actor.Pose.GROUND;
		s.belongs(side, 0.0F, 0.0F);

		switch (thing.hold) {
			case DOWN -> {
				if (thing.is("archammer") && !sits) {
					// Too heavy to swing along: its head hangs ahead.
					s.hand(side, 0.37F, 0.86F + bob, 0.06F + beat).hangs(side, 0.0F).elbow(side, 0.5F, 0.0F, -0.9F);
					blade(s, m, side, 0.1F, -0.66F, 0.72F);
				} else if (thing.is("line") && !sits) {
					// The fist round a rope that runs past the hip.
					s.hand(side, 0.35F, 0.86F + bob, 0.13F + beat * 0.6F).hangs(side, 0.0F).elbow(side, 0.6F, 0.0F, -0.8F).wrist(side, 0.0F, -0.85F, 0.4F, 0.0F, 0.1F, 1.0F);
				} else if (sits) {
					s.hand(side, 0.17F, 0.9F, 0.25F).hangs(side, 0.0F).elbow(side, 0.8F, -0.4F, -0.6F).wrist(side, -0.2F, 0.0F, 1.0F, 0.0F, 1.0F, 0.1F);
				} else if (thing.carry == 1) {
					// Something that hangs is kept clear of the leg.
					s.v[Stance.hand(side)] = side * 0.37F;
					s.v[Stance.hand(side) + 2] = 0.03F + (s.v[Stance.hand(side) + 2] - 0.03F) * 0.45F;
				}

				s.open(side, 0.0F);
			}
			case FORE -> s.hand(side, 0.2F, 1.0F + bob, 0.27F + beat).hangs(side, 0.0F).elbow(side, 0.45F, -0.5F, -0.8F).wrist(side, -0.35F, 0.05F, 1.0F, 0.0F, 1.0F, 0.0F).open(side, 0.0F);
			case UP -> s.hand(side, 0.2F, 1.3F + bob, 0.3F + beat).hangs(side, 0.0F).elbow(side, 0.4F, -0.8F, -0.4F).wrist(side, -0.2F, 0.1F, 1.0F, 0.0F, 1.0F, 0.0F).open(side, 0.0F);
			case POLE -> {
				float y = m.walk > 0.3F ? 1.24F : 1.13F;
				s.hand(side, 0.38F, y + bob, 0.17F + beat).hangs(side, 0.0F).belongs(side, sits ? 0.0F : 1.0F, 0.0F).elbow(side, 0.6F, -0.6F, -0.5F).wrist(side, -0.3F, 0.0F, 1.0F, 0.0F, 1.0F, 0.05F)
						.open(side, 0.0F);
			}
			case CANE -> {
				// Set down with the other foot.
				float q = m.phase + 0.5F;
				q -= Mth.floor(q);
				float ground = m.strideOfStance() * 0.6F;
				float z = q < 0.6F ? ground * (0.5F - q / 0.6F) : ground * (-0.5F + Motion.smooth((q - 0.6F) / 0.4F));
				float up = q < 0.6F ? 0.0F : Mth.sin((q - 0.6F) / 0.4F * Mth.PI) * 0.07F;
				s.hand(side, 0.36F, 0.79F * 1.0F + up * w, 0.2F + z * 0.55F * w).hangs(side, 0.0F).belongs(side, sits ? 0.0F : 1.0F, 0.0F).elbow(side, 0.5F, 0.0F, -0.9F).open(side, 0.0F);
				float tip = -z * 0.35F * w;
				s.wrist(side, 0.0F, tip, 1.0F, 0.0F, 1.0F, -tip);
				s.add(Stance.BACK_ROLL, side < 0 ? 1.5F : -1.5F);
			}
			case READ -> {
				if (thing.carry == 2) {
					s.hand(-1, 0.125F, 1.0F + bob, 0.27F).hangs(-1, 0.0F).elbow(-1, 0.6F, -0.7F, -0.4F).wrist(-1, -0.15F, 0.45F, 0.9F, 0.95F, 0.25F, 0.0F).open(-1, 0.7F);
					s.hand(1, 0.125F, 1.0F + bob, 0.27F).hangs(1, 0.0F).elbow(1, 0.6F, -0.7F, -0.4F).wrist(1, -0.15F, 0.45F, 0.9F, 0.95F, 0.25F, 0.0F).open(1, 0.7F);
				} else {
					s.hand(side, 0.13F, 1.03F + bob, 0.26F).hangs(side, 0.0F).elbow(side, 0.6F, -0.7F, -0.4F).wrist(side, -0.25F, 0.5F, 0.85F, 0.0F, 0.86F, -0.5F).open(side, 0.0F);
				}
			}
			case LOAD -> {
				if (thing.is("hawser")) {
					s.hand(-1, 0.05F, 0.98F, 0.2F).hangs(-1, 0.0F).elbow(-1, 0.8F, -0.4F, -0.6F).wrist(-1, -0.5F, 0.0F, 0.8F, 0.0F, 0.0F, 1.0F).open(-1, 0.0F);
					s.hand(1, 0.05F, 1.0F, 0.4F).hangs(1, 0.0F).elbow(1, 0.8F, -0.4F, -0.6F).wrist(1, -0.5F, 0.0F, 0.8F, 0.0F, 0.0F, 1.0F).open(1, 0.0F);
				} else {
					for (int k = -1; k <= 1; k += 2) {
						s.hand(k, 0.235F, 0.93F + bob, 0.33F).hangs(k, 0.0F).elbow(k, 0.7F, -0.4F, -0.7F).wrist(k, -0.1F, 0.1F, 1.0F, 0.5F, 0.85F, 0.0F).open(k, 0.6F);
					}

					s.add(Stance.BACK_PITCH, -6.0F);
					s.add(Stance.HEAD_PITCH, 4.0F);
				}
			}
			case RIFLE -> {
				if (m.run > 0.5F) {
					// Held close, up across the chest.
					s.hand(side, 0.15F, 1.02F + bob, 0.21F + beat * 2.0F).hangs(side, 0.0F).elbow(side, 0.9F, -0.3F, -0.5F).wrist(side, -0.72F, 0.5F, 0.5F, 0.35F, 0.85F, -0.1F).open(side, 0.0F);
				} else {
					s.hand(side, 0.17F, 1.0F + bob, 0.18F + beat).hangs(side, 0.0F).elbow(side, 0.9F, -0.1F, -0.6F).wrist(side, -0.55F, -0.42F, 0.72F, -0.1F, 0.86F, 0.5F).open(side, 0.0F);
				}

				s.v[Stance.BOTH] = 1.0F;
				s.elbow(1, 0.8F, -0.6F, -0.3F).open(1, 0.0F).wrist(1, -0.45F, 0.2F, 0.85F, 0.4F, 0.4F, 0.4F);
			}
			case SABER -> {
				float run = m.run;
				s.hand(side, 0.36F, 0.8F + bob, 0.1F + beat * 2.0F - run * 0.1F).hangs(side, 0.0F).elbow(side, 0.5F, 0.0F, -0.9F).open(side, 0.0F);
				blade(s, m, side, 0.25F, -0.55F + run * 0.3F, Mth.lerp(run, 0.85F, -0.8F));
			}
			case RING -> {
				s.hand(side, 0.39F, 0.8F + bob, 0.06F + beat).hangs(side, 0.0F).elbow(side, 0.6F, 0.0F, -0.8F).open(side, 0.0F).wrist(side, 0.05F, -0.2F, 1.0F, 1.0F, 0.1F, 0.0F);
			}
			case SHIELD -> s.hand(side, 0.12F, 1.03F + bob, 0.33F + beat).hangs(side, 0.0F).elbow(side, 0.85F, -0.5F, -0.1F).wrist(side, -0.96F, 0.08F, 0.25F, 0.0F, 1.0F, 0.0F).open(side, 0.0F);
			case SHOULDER -> {
				if (thing.is("rod")) {
					s.hand(side, 0.24F, 1.24F + bob, 0.22F).hangs(side, 0.0F).elbow(side, 0.4F, -0.9F, -0.2F).wrist(side, 0.12F, 0.42F, -0.9F, -0.2F, 0.85F, 0.4F).open(side, 0.0F);
				} else {
					s.hand(side, 0.3F, 1.52F + bob, 0.12F).hangs(side, 0.0F).elbow(side, 0.75F, -0.3F, 0.6F).wrist(side, 0.0F, 0.1F, 1.0F, 0.0F, 1.0F, 0.0F).open(side, 0.0F);
					s.add(Stance.BACK_ROLL, side < 0 ? -5.0F : 5.0F);
					s.add(Stance.HEAD_ROLL, side < 0 ? -7.0F : 7.0F);
				}
			}
			case PALM -> s.hand(side, 0.29F, 1.2F + bob, 0.26F).hangs(side, 0.0F).elbow(side, 0.3F, -0.95F, -0.2F).wrist(side, -0.15F, 0.1F, 1.0F, 0.0F, 1.0F, 0.0F).open(side, 1.0F);
			case SLUNG -> {
				s.hand(-1, 0.1F, 0.96F, 0.29F).hangs(-1, 0.0F).elbow(-1, 1.0F, 0.0F, -0.1F).wrist(-1, -0.9F, -0.25F, 0.2F, 0.1F, 0.7F, 0.5F).open(-1, 0.8F);
				s.hand(1, 0.29F, 1.14F, 0.29F).hangs(1, 0.0F).elbow(1, 0.6F, -0.8F, -0.1F).wrist(1, -0.45F, 0.75F, -0.2F, -0.2F, 0.1F, 0.9F).open(1, 0.0F);
			}
			case FACE -> {
				s.hand(side, 0.17F, 0.96F + bob, 0.24F).hangs(side, 0.0F).elbow(side, 0.7F, -0.6F, -0.5F).wrist(side, -0.75F, -0.1F, 0.6F, 0.1F, 1.0F, 0.0F).open(side, 0.0F);

				if (thing.carry == 2) {
					s.hand(-side, 0.1F, 0.96F + bob, 0.26F).hangs(-side, 0.0F).elbow(-side, 0.7F, -0.6F, -0.5F).wrist(-side, -0.75F, -0.1F, 0.6F, 0.1F, 1.0F, 0.0F);
				}
			}
			case HUG -> {
				s.hand(-1, -0.02F, 0.955F, 0.3F).hangs(-1, 0.0F).elbow(-1, 0.9F, -0.5F, 0.1F).wrist(-1, -0.95F, 0.1F, 0.0F, 0.0F, 1.0F, 0.2F).open(-1, 0.6F);
				s.hand(1, 0.05F, 1.06F, 0.3F).hangs(1, 0.0F).elbow(1, 0.9F, -0.5F, 0.1F).wrist(1, -0.95F, 0.1F, 0.0F, 0.0F, 1.0F, 0.2F).open(1, 0.6F);
			}
		}
	}
}
