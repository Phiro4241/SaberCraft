package com.phiro.sabercraft.gametest;

import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.function.BooleanSupplier;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.ability.SaberAbilityClient;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.fight.Foe;
import com.phiro.sabercraft.voyage.fight.FightData;

/**
 * Phase 34: plays a fight as someone who has understood it but is not very good: it knows only what
 * the screen shows (where they are, that one winds up, how far), acts some ticks later, and errs.
 * For measuring how long fights last and what they cost, on every difficulty.
 */
final class VoyageBot {
	/** Ticks until it acts on what it sees, and how often it does the wrong thing. */
	static int delay = 6;
	static double errs = 0.2;
	/** What it takes a picture of once, the next time it sees it ({@code snap strike.slam ...}). */
	static final Set<String> SNAPS = new HashSet<>();

	private final ClientGameTestContext context;
	private final BooleanSupplier goes;
	private final Random random = new Random(7);
	private final Set<Integer> held = new HashSet<>();

	VoyageBot(ClientGameTestContext context, BooleanSupplier goes) {
		this.context = context;
		this.goes = goes;
	}

	/** What it sees of the nearest enemy in one tick. */
	private record Sight(double distance, @Nullable String act, float progress, boolean breaks, boolean dash, double height, boolean shot) {
	}

	void fight(double seconds, BooleanSupplier until) {
		int most = (int) (seconds * 20.0);
		int since = -1;
		boolean wrong = false;
		double raises = 0.0;
		int strokes = 0;
		int swing = 0;
		int shots = 0;
		float before = 0.0F;
		int guard = 0;
		int side = GLFW.GLFW_KEY_A;
		int tick = 0;
		int healed = -100;
		int slammed = -1;
		int jumped = -100;
		boolean slams = false;
		boolean leapt = false;

		try {
			for (; tick < most; tick++) {
				if (tick % 5 == 0 && (!this.goes.getAsBoolean() || until.getAsBoolean())) {
					break;
				}

				Sight sight = this.context.computeOnClient(VoyageBot::look);

				if (sight == null) {
					this.release();
					this.context.waitTick();
					continue;
				}

				if (sight.act != null && !SNAPS.isEmpty() && (!sight.act.startsWith("windup") || sight.progress > 0.6F) && SNAPS.remove(sight.act)) {
					this.context.takeScreenshot("bot_" + sight.act.replace('.', '_'));
				}

				// How long until it falls, judged from how fast it goes up.
				double rate = sight.progress > before && before > 0.0F ? sight.progress - before : 0.07;
				double left = (1.0 - sight.progress) / Math.max(0.03, rate);
				before = sight.progress;
				boolean coming = sight.act != null && sight.act.startsWith("windup.") && sight.distance < 6.5;

				if (!coming) {
					since = -1;
				} else if (since < 0) {
					since = 0;
					wrong = this.random.nextDouble() < errs;
					// (The guard goes up so many ticks before it falls: late enough and it parries perfectly.)
					raises = 5.5 + this.random.nextDouble() * (3.0 + 25.0 * errs);
				} else {
					since++;
				}

				// A quick bacta when it hurts and nobody winds up.
				if (!coming && this.context.computeOnClient(client -> client.player.getHealth() < 8.0F && VoyageClient.count("bacta") > 0) && tick - healed > 60) {
					healed = tick;
					this.context.getInput().pressKey(GLFW.GLFW_KEY_F);
				}

				if (tick % 60 == 0) {
					side = this.random.nextBoolean() ? GLFW.GLFW_KEY_A : GLFW.GLFW_KEY_D;
				}

				// A wave runs out from a blow on the ground: over it.
				boolean slam = sight.act != null && sight.act.equals("strike.slam");

				if (slam && !slams) {
					double comes = 3.0 + Math.max(0.0, sight.distance - (leapt ? 0.0 : 2.0)) / 0.47;
					slammed = Math.max(jumped + 13, tick + (int) Math.round(comes) - 6) + (this.random.nextDouble() < errs ? 6 : 0);

					if (jumped > tick - 6 && comes < 7.0) {
						// (Still in the air when it comes.)
						slammed = -1;
					}
				}

				slams = slam;

				if (slammed >= 0 && tick >= slammed) {
					slammed = -1;
					jumped = tick;
				}

				boolean tired = this.context.computeOnClient(client -> SaberAbilityClient.stamina()) < 25.0F;
				boolean whirl = sight.act != null && sight.act.equals("strike.spin") && sight.distance < 5.0;

				if (whirl && !wrong) {
					// Out of a whirl, the guard up.
					this.only(GLFW.GLFW_KEY_S, sight.distance < 3.4 ? GLFW.GLFW_KEY_R : side);
				} else if (coming && since >= delay && !wrong) {
					if (sight.breaks || tired) {
						// Out of its way: to the side.
						this.only(GLFW.GLFW_KEY_S, side);

						if (sight.act.contains("slam")) {
							leapt = sight.height > 0.5;

							if (leapt && left <= 6.0 && tick - jumped > 12) {
								jumped = tick;
							}
						} else if (left <= 6.0 && sight.dash) {
								this.context.getInput().pressKey(GLFW.GLFW_KEY_LEFT_ALT);
						}
					} else if (left <= raises) {
						this.only(GLFW.GLFW_KEY_R);
						guard = 5;
					} else {
						this.only(GLFW.GLFW_KEY_S);
					}
				} else if (guard > 0) {
					guard--;
					this.only(GLFW.GLFW_KEY_R);
				} else if (sight.distance > 2.9) {
					// (Bolts on their way: most of the time the guard is up for them.)
					if (sight.shot && this.random.nextDouble() > 0.02) {
						shots = 14;
					}

					if (--shots > 0 && !wrong) {
						this.only(GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_R);
					} else {
						this.only(GLFW.GLFW_KEY_W);
					}
				} else {
					this.only(sight.distance < 1.2 ? GLFW.GLFW_KEY_S : side);

					if (--swing <= 0) {
						this.context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
						strokes++;
						swing = strokes % 4 == 0 ? 18 : 8;
					}
				}

				// (The jump key has to be down for a tick to be seen.)
				if (jumped == tick) {
					this.context.getInput().holdKey(GLFW.GLFW_KEY_SPACE);
				} else if (jumped == tick - 2) {
					this.context.getInput().releaseKey(GLFW.GLFW_KEY_SPACE);
				}

				this.context.waitTick();
			}
		} finally {
			this.context.getInput().releaseKey(GLFW.GLFW_KEY_SPACE);
			this.release();
		}

		SaberCraft.LOGGER.info("PLAY bot {} s, {} strokes", String.format(Locale.ROOT, "%.1f", tick / 20.0), strokes);
	}

	private void only(int... keys) {
		Set<Integer> want = new HashSet<>();

		for (int key : keys) {
			want.add(key);
		}

		for (int key : Set.copyOf(this.held)) {
			if (!want.contains(key)) {
				this.context.getInput().releaseKey(key);
				this.held.remove(key);
			}
		}

		for (int key : want) {
			if (this.held.add(key)) {
				this.context.getInput().holdKey(key);
			}
		}
	}

	private void release() {
		this.only();
	}

	/** Turns towards the nearest enemy (one who strikes counts nearer) and says what it does. */
	private static @Nullable Sight look(Minecraft client) {
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		Vec3 me = client.player.position().subtract(corner);
		ActorView best = null;
		double nearest = 60.0;

		boolean shot = false;

		for (ActorView actor : ActorScene.actors()) {
			if (actor.pose == Actor.Pose.DOWN || !actor.flag(VoyageActorsPayload.ENEMY) && !actor.flag(VoyageActorsPayload.WILD)) {
				continue;
			}

			shot |= actor.act().equals("aim") && actor.progress() > 0.6F || actor.act().equals("fire");
			double off = Math.sqrt(me.distanceToSqr(actor.x, actor.y, actor.z)) - (actor.act().startsWith("windup.") ? 2.0 : 0.0);

			if (off < nearest) {
				nearest = off;
				best = actor;
			}
		}

		if (best == null) {
			return null;
		}

		Vec3 to = new Vec3(best.x, best.y + best.def.height() * best.def.scale() * 0.65, best.z).subtract(client.player.getEyePosition().subtract(corner));
		client.player.setYRot((float) Math.toDegrees(Math.atan2(-to.x, to.z)));
		client.player.setXRot((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
		var dash = SaberAbilityClient.cooldown(com.phiro.sabercraft.ability.SaberAbility.DASH);
		return new Sight(to.horizontalDistance(), best.act(), best.progress(), (best.state() & Foe.BREAKS) != 0, dash == null || dash.left() <= 0, best.y - me.y, shot);
	}

	static String tally(VoyageSession s) {
		FightData d = FightData.of(s);
		return String.format(Locale.ROOT, "difficulty %s, health %.1f, taken %.1f, %s, cost %.3f ms a tick (most %.1f, %d slow), seen %.2f, flags %s, enemies %s", s.difficulty().id, s.player().getHealth(), d.damage, d.tally,
				d.nanos / 1.0E6 / Math.max(1, s.time() - d.countedFrom), d.worst / 1.0E6, d.slow, com.phiro.sabercraft.voyage.Fights.seen(s), s.progress().flags.stream().filter(f -> f.startsWith("tmp.")).toList(),
				s.actors().stream().filter(a -> a.brain != null).map(a -> a.key + ":" + (a.brain instanceof com.phiro.sabercraft.voyage.fight.Boss b ? b.describe() : a.act) + " " + Math.round(a.health) + String.format(Locale.ROOT, " (%.1f %.1f %.1f)", a.x, a.y, a.z)).toList());
	}

	static void fresh(VoyageSession s) {
		FightData.of(s).countAnew(s.time());
	}
}
