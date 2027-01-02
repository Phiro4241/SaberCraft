package com.phiro.sabercraft.gametest;

import java.util.Locale;
import java.util.function.BooleanSupplier;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: goes on foot as somebody with keyboard and mouse does: walks, runs and jumps off an edge, climbs what can be climbed.
 * Nothing is moved by hand: only keys are held and the head is turned. Every jump is written down (how wide, how high, where one came down).
 */
final class VoyageSteps {
	private final ClientGameTestContext context;
	/** Whether a gust is about to come or blows now: whoever has ears waits until it is over. */
	private final BooleanSupplier wind;

	VoyageSteps(ClientGameTestContext context, BooleanSupplier wind) {
		this.context = context;
		this.wind = wind;
	}

	private record At(Vec3 pos, boolean ground, boolean ahead, boolean wall, Vec3 speed, boolean busy) {
	}

	/** Looks at where it goes, and says how things stand; {@code reach}: how far before the feet the ground is felt for. */
	private At at(Vec3 goal, double reach) {
		return this.context.computeOnClient(client -> {
			LocalPlayer player = client.player;
			Vec3 way = goal.subtract(player.position());

			if (way.horizontalDistance() > 0.12) {
				player.setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
				player.setXRot((float) Math.clamp(-Math.toDegrees(Math.atan2(way.y - 1.2, Math.max(1.0, way.horizontalDistance()))), -50.0, 60.0));
			}

			Vec3 on = way.horizontal().lengthSqr() < 1.0E-4 ? Vec3.ZERO : way.horizontal().normalize().scale(reach);
			// (Only as much of the feet as still carries.)
			AABB feet = new AABB(player.getX() + on.x - 0.28, player.getY() - 0.7, player.getZ() + on.z - 0.28, player.getX() + on.x + 0.28, player.getY() - 0.01, player.getZ() + on.z + 0.28);
			return new At(player.position(), player.onGround(), client.level.getBlockCollisions(player, feet).iterator().hasNext(), player.horizontalCollision, player.getDeltaMovement(), client.gui.screen() != null);
		});
	}

	private void key(int key, boolean down) {
		if (down) {
			this.context.getInput().holdKey(key);
		} else {
			this.context.getInput().releaseKey(key);
		}
	}

	private void none() {
		this.key(GLFW.GLFW_KEY_S, false);
		this.key(GLFW.GLFW_KEY_W, false);
		this.key(GLFW.GLFW_KEY_SPACE, false);
		this.key(GLFW.GLFW_KEY_LEFT_CONTROL, false);
		this.key(GLFW.GLFW_KEY_LEFT_SHIFT, false);
	}

	private static String tell(Vec3 at, Vec3 origin) {
		return String.format(Locale.ROOT, "%.2f %.2f %.2f", at.x - origin.x, at.y, at.z - origin.z);
	}

	/** Walks straight there; hops up a step where one stands in the way. */
	void walk(Vec3 goal, Vec3 origin, double seconds, boolean careful) {
		int stuck = 0;
		boolean space = false;

		try {
			if (careful) {
				this.key(GLFW.GLFW_KEY_LEFT_SHIFT, true);
			}

			for (int i = 0; i < seconds * 20.0; i++) {
				At now = this.at(goal, 0.3);
				double left = goal.subtract(now.pos).horizontalDistance();

				if (left < 0.3 && now.ground) {
					this.none();
					this.context.waitTicks(3);

					if (Math.abs(now.pos.y - goal.y) > 1.3) {
						throw new AssertionError("wanted " + tell(goal, origin) + ", is at " + tell(now.pos, origin));
					}

					return;
				}

				this.key(GLFW.GLFW_KEY_W, left > 0.22);
				stuck = now.wall && now.ground ? stuck + 1 : 0;
				boolean hop = stuck > 1;

				if (hop != space) {
					this.key(GLFW.GLFW_KEY_SPACE, hop);
					space = hop;
				}

				this.context.waitTick();
			}
		} finally {
			this.none();
		}

		throw new AssertionError("did not get to " + tell(goal, origin) + ", is at " + tell(this.at(goal, 0.0).pos, origin));
	}

	/** Runs off and jumps at the edge ({@code early}: so much before it), and lets go of the key over the goal. */
	void jump(Vec3 goal, Vec3 origin, double early, boolean run) {
		Vec3 from = null;
		boolean before = false;

		try {
			this.key(GLFW.GLFW_KEY_W, true);

			if (run) {
				this.key(GLFW.GLFW_KEY_LEFT_CONTROL, true);
			}

			for (int i = 0; i < 160; i++) {
				At now = this.at(goal, 0.0);
				double quick = now.speed.horizontalDistance();

				if (from == null) {
					boolean over = !this.at(goal, 0.3 + quick + early).ahead;

					if (over && now.ground) {
						from = now.pos;
						this.key(GLFW.GLFW_KEY_SPACE, true);
					}
				} else {
					double left = goal.subtract(now.pos).horizontalDistance();
					boolean past = goal.subtract(from).horizontal().normalize().dot(goal.subtract(now.pos).horizontal()) < quick * 1.4;
					this.key(GLFW.GLFW_KEY_W, !past && left > 0.2);

					if (now.ground && before) {
						this.none();
						Vec3 way = now.pos.subtract(from);
						SaberCraft.LOGGER.info("PLAY jump: {} -> {} ({} wide, {} up), wanted {}", tell(from, origin), tell(now.pos, origin), String.format(Locale.ROOT, "%.2f", way.horizontalDistance()),
								String.format(Locale.ROOT, "%.2f", way.y), tell(goal, origin));
						this.context.waitTicks(3);

						if (Math.abs(now.pos.y - goal.y) > 0.8 || left > 1.8) {
							throw new AssertionError("jumped to " + tell(now.pos, origin) + " instead of " + tell(goal, origin));
						}

						return;
					}

					before = !now.ground;
				}

				this.context.waitTick();
			}
		} finally {
			this.none();
		}

		throw new AssertionError("never came down at " + tell(goal, origin));
	}

	/** Runs so many ticks, jumps, and once more in the air at the top of it: from one thing that floats to the next. */
	void leap(Vec3 goal, Vec3 origin, int run) {
		Vec3 from = this.at(goal, 0.0).pos;
		int aired = 0;
		boolean again = false;
		StringBuilder arc = new StringBuilder();

		try {
			this.key(GLFW.GLFW_KEY_W, true);
			this.key(GLFW.GLFW_KEY_LEFT_CONTROL, true);

			for (int i = 0; i < 160; i++) {
				At now = this.at(goal, 0.0);
				double left = goal.subtract(now.pos).horizontalDistance();
				boolean past = goal.subtract(from).horizontal().normalize().dot(goal.subtract(now.pos).horizontal()) < now.speed.horizontalDistance() * 2.0;

				if (aired == 0) {
					arc.append(String.format(java.util.Locale.ROOT, " %.1f/%.1f%s%.2f", goal.subtract(now.pos).horizontalDistance(), now.pos.y - goal.y, now.ground ? "on" : "off", now.speed.y));
					this.key(GLFW.GLFW_KEY_SPACE, i >= run);
					// (Only a step down is not a jump.)
					aired = !now.ground && now.speed.y > 0.1 ? 1 : 0;
				} else {
					aired++;
					arc.append(String.format(java.util.Locale.ROOT, " %.1f/%.1f", goal.subtract(now.pos).horizontalDistance(), now.pos.y - goal.y));
					again |= now.speed.y < 0.12;
					// Where it carries one by itself: then one lets go, and a little too far means pulling back.
					double carried = carried(now.pos.y - goal.y, now.speed);
					boolean far = past || carried > left;
					// (Let go of it in between, and only pressed again where it would not reach.)
					this.key(GLFW.GLFW_KEY_SPACE, again && !far && left - carried > 1.2);
					this.key(GLFW.GLFW_KEY_W, !far && left > 0.2);
					this.key(GLFW.GLFW_KEY_S, past || carried > left + 0.4);

					if (now.ground) {
						SaberCraft.LOGGER.info("PLAY leap: {} -> {}, wanted {}", tell(from, origin), tell(now.pos, origin), tell(goal, origin));
						this.none();
						this.context.waitTicks(3);

						if (Math.abs(now.pos.y - goal.y) > 1.2 || left > 2.2) {
							throw new AssertionError("leapt to " + tell(now.pos, origin) + " instead of " + tell(goal, origin) + ", left/above:" + arc);
						}

						return;
					}
				}

				this.context.waitTick();
			}
		} finally {
			this.none();
		}

		throw new AssertionError("never came down at " + tell(goal, origin) + ", is at " + tell(this.at(goal, 0.0).pos, origin));
	}

	/** How far somebody in the air still comes without a key, until they are as low as that. */
	private static double carried(double above, Vec3 speed) {
		double y = above;
		double fall = speed.y;
		double way = 0.0;
		double pace = speed.horizontalDistance();

		for (int i = 0; i < 80 && (y > 0.0 || fall > 0.0); i++) {
			y += fall;
			way += pace;
			fall = (fall - 0.08) * 0.98;
			pace *= 0.91;
		}

		return way;
	}

	/** Up a net, a ladder, rungs: towards the wall and up, until the feet are where they should be. */
	void climb(Vec3 goal, Vec3 origin, double seconds) {
		try {
			this.key(GLFW.GLFW_KEY_W, true);

			for (int i = 0; i < seconds * 20.0; i++) {
				At now = this.at(goal, 0.0);

				// (Those who press only forwards get up as well where a wall is behind it; without one one jumps.)
				if (i == 14 && now.speed.y < 0.05) {
					this.key(GLFW.GLFW_KEY_SPACE, true);
				}

				if (now.pos.y > goal.y - 0.15 && now.ground && goal.subtract(now.pos).horizontalDistance() < 0.6) {
					SaberCraft.LOGGER.info("PLAY climb: up at {} after {} ticks", tell(now.pos, origin), i);
					return;
				}

				this.context.waitTick();
			}
		} finally {
			this.none();
		}

		throw new AssertionError("did not get up to " + tell(goal, origin) + ", is at " + tell(this.at(goal, 0.0).pos, origin));
	}

	/** Waits for the lull after the next gust, holding on as long as it blows. */
	void calm(double seconds) {
		boolean down = false;

		try {
			for (int i = 0; i < seconds * 20.0; i++) {
				boolean blows = this.wind.getAsBoolean();

				if (!blows) {
					return;
				}

				if (!down) {
					this.key(GLFW.GLFW_KEY_LEFT_SHIFT, true);
					down = true;
				}

				this.context.waitTick();
			}
		} finally {
			this.none();
			this.context.waitTicks(3);
		}

		throw new AssertionError("the wind never drops");
	}

	/** Waits until it blows here (the sign of the next gust, and half a gust more). */
	void gust(double seconds) {
		for (int i = 0; i < seconds * 20.0; i++) {
			if (this.wind.getAsBoolean()) {
				this.context.waitTicks(48);
				return;
			}

			this.context.waitTick();
		}

		throw new AssertionError("no gust comes here");
	}
}
