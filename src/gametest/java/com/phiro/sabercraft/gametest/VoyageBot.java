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
	private String acted = "";
	private int actedFor;

	/** So many looks in a row it has done that by now. */
	private int since(String act) {
		this.actedFor = act.equals(this.acted) ? this.actedFor + 1 : 0;
		this.acted = act;
		return this.actedFor;
	}

	/** What it takes a picture of once, the next time it sees it ({@code snap strike.slam ...}). */
	static final Set<String> SNAPS = new HashSet<>();

	private final ClientGameTestContext context;
	private final BooleanSupplier goes;
	private final Random random = new Random(7);
	private final Set<Integer> held = new HashSet<>();

	private final java.util.function.Supplier<String> fell;

	VoyageBot(ClientGameTestContext context, BooleanSupplier goes, java.util.function.Supplier<String> fell) {
		this.context = context;
		this.goes = goes;
		this.fell = fell;
	}

	/** What it sees of the nearest enemy in one tick. */
	private record Sight(double distance, @Nullable String act, float progress, boolean breaks, boolean dash, double height, boolean shot, String model, int state, Vec3 at, Vec3 me, double beam, boolean push,
			@Nullable Vec3 anchor) {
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

				if (sight.act != null && !SNAPS.isEmpty() && (sight.act.startsWith("windup") ? sight.progress > 0.6F : this.since(sight.act) >= 5) && SNAPS.remove(sight.act)) {
					// (Also where the world is painted in some frames only.)
					Sparse.full(true);
					this.context.takeScreenshot("bot_" + sight.act.replace('.', '_'));
					Sparse.full(false);
				}

				// How long until it falls, judged from how fast it goes up.
				double rate = sight.progress > before && before > 0.0F ? sight.progress - before : 0.07;
				double left = (1.0 - sight.progress) / Math.max(0.03, rate);
				before = sight.progress;
				boolean coming = sight.act != null && sight.act.startsWith("windup.") && sight.distance < (sight.act.endsWith("pounce") ? 18.0 : 6.5);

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

				if (this.beast(sight, tick)) {
					this.context.waitTick();
					continue;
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

		if (this.context.computeOnClient(client -> client.player.getHealth() <= 1.01F)) {
			// (Beaten: by what, before it is all forgotten.)
			SaberCraft.LOGGER.info("PLAY bot fell: {}", (Object) this.fell.get());
		}
	}

	private double beamBefore = Double.NaN;
	private int jump = -100;
	private int pushed = -200;
	private int struck;
	private int hits;
	private int strays;
	private Vec3 stray = Vec3.ZERO;
	private boolean blind;

	/** Those that are not fought face to face: it waits for their openings, and knows what each of them does. */
	private boolean beast(Sight sight, int tick) {
		String act = sight.act == null ? "" : sight.act;
		boolean crab = sight.model.equals("crabmother");

		if (sight.model.equals("oldtooth") && act.endsWith(".pounce")) {
			// Aslant out of the leap: it is aimed when it ducks, so the step comes after that.
			if (sight.progress < 0.2F) {
				this.blind = this.random.nextDouble() < errs;
			}

			boolean flies = act.startsWith("strike");

			if (this.blind) {
				this.only();
			} else {
				this.only(tick / 200 % 2 == 0 ? GLFW.GLFW_KEY_A : GLFW.GLFW_KEY_D);

				if (flies && !this.sprang && sight.dash) {
					this.context.getInput().pressKey(GLFW.GLFW_KEY_LEFT_ALT);
				}
			}

			this.sprang = flies;
			return true;
		}

		this.sprang = false;

		if (!crab && !sight.model.equals("warden")) {
			return false;
		}

		// (The jump key has to be down for a tick to be seen.)
		if (this.jump == tick - 2) {
			this.context.getInput().releaseKey(GLFW.GLFW_KEY_SPACE);
		}

		boolean open = act.equals("stagger") || act.equals("turned");
		boolean on = crab || (sight.state & 1) != 0;
		Vec3 to = sight.at.subtract(sight.me);
		Vec3 away = new Vec3(-to.x, 0.0, -to.z).normalize();

		if (act.startsWith("windup") && sight.progress < 0.2F) {
			this.blind = this.random.nextDouble() < errs;
		}

		// A wave: over it.
		if (act.equals("strike.slam") && !this.slamming) {
			double comes = 3.0 + Math.max(0.0, to.horizontalDistance() - (crab ? 3.6 : 0.0)) / 0.46;
			this.jumpAt = tick + (int) Math.round(comes) - 6 + (this.random.nextDouble() < errs ? 6 : 0);
		}

		this.slamming = act.equals("strike.slam");

		if (this.jumpAt == tick) {
			this.leap(tick);
		}

		if (open) {
			// Its moment: there, and every stroke that finds a place.
			if (crab && act.equals("stagger") && sight.distance < 5.0 && tick - this.pushed > 110 && sight.push && this.random.nextDouble() < 0.3) {
				this.pushed = tick;
				this.context.getInput().pressKey(GLFW.GLFW_KEY_B);
			}

			this.strikes(sight, tick);
			return true;
		}

		if (crab && act.equals("windup.slam") && !this.blind && sight.progress > 0.35F && sight.distance < 6.0 && tick - this.pushed > 110 && sight.push) {
			this.pushed = tick;
			this.context.getInput().pressKey(GLFW.GLFW_KEY_B);
			return true;
		}

		if (act.equals("strike.low") || act.equals("strike.high")) {
			// The beams: how far beside the next one is, and how quickly it comes.
			double pace = Double.isNaN(this.beamBefore) ? 0.0 : this.beamBefore - sight.beam;
			this.beamBefore = sight.beam;
			double comes = pace > 0.3 ? sight.beam / pace : 99.0;

			if (act.endsWith("low")) {
				this.only();

				if (comes < 5.5 && tick - this.jump > 14 && !this.blind) {
					this.leap(tick);
				}
			} else if (comes < 12.0 && !this.blind) {
				this.only(GLFW.GLFW_KEY_LEFT_SHIFT);
			} else {
				this.only();
			}

			return true;
		}

		this.beamBefore = Double.NaN;

		if (act.equals("strike.spin") && sight.distance < 5.5 && !this.blind) {
			// Round and round: away, the guard up.
			this.only(GLFW.GLFW_KEY_S, GLFW.GLFW_KEY_R);
			return true;
		}

		Vec3 go = null;
		boolean run = false;

		if (act.startsWith("windup.") && sight.breaks || act.equals("strike.charge") || act.equals("strike.pull") || act.equals("strike.gaze")) {
			// Out of its way.
			boolean across = act.endsWith("charge") || act.endsWith("pounce") || act.endsWith("gaze");
			double left = sight.progress > 0.0F ? (1.0 - sight.progress) * (act.endsWith("gaze") ? 48.0 : 26.0) : 0.0;
			go = across ? new Vec3(-away.z, 0.0, away.x).scale(tick / 90 % 2 == 0 ? 1.0 : -1.0) : away;

			if (across && !act.startsWith("strike") && left > (act.endsWith("gaze") ? 13.0 : 9.0)) {
				go = this.lure(sight);
			}

			if (act.equals("windup.low")) {
				go = null;
			} else if (sight.dash && !this.blind && (across && left < 8.0 || act.equals("windup.burst") && sight.progress > 0.8F || act.equals("strike.pull") && sight.distance < 5.0)) {
				this.press(go);
				this.context.getInput().pressKey(GLFW.GLFW_KEY_LEFT_ALT);
				return true;
			}

			run = true;

			if (this.blind) {
				go = null;
			}
		} else if (act.startsWith("windup.") && sight.distance < 7.0 && !act.endsWith("throw") && !act.endsWith("high") && !act.endsWith("spit")) {
			if (!this.blind && sight.progress > 0.62F) {
				this.only(GLFW.GLFW_KEY_R);
				return true;
			}

			go = away;
		} else if (crab) {
			go = this.lure(sight);
		} else if (sight.anchor != null) {
			// Nobody watches the anchors.
			Vec3 way = sight.anchor.subtract(sight.me);

			if (way.horizontalDistance() < 2.4) {
				this.face(sight.anchor.add(0.0, 0.9, 0.0));
				this.only();

				if (tick - this.struck > 9) {
					this.struck = tick;
					this.context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
				}

				return true;
			}

			go = way;
			run = true;
		} else if (on) {
			go = sight.distance < 4.0 ? away : sight.distance > 6.5 ? to : new Vec3(-away.z, 0.0, away.x);
		} else {
			go = to.horizontalDistance() > 9.0 ? to : to.horizontalDistance() < 6.0 ? away : new Vec3(-away.z, 0.0, away.x);
		}

		if (go == null) {
			this.only();
		} else {
			this.press(go, run);
		}

		return true;
	}

	private int jumpAt = -1;
	private boolean sprang;
	private boolean slamming;

	private void leap(int tick) {
		this.jump = tick;
		this.context.getInput().holdKey(GLFW.GLFW_KEY_SPACE);
	}

	private void strikes(Sight sight, int tick) {
		if (sight.distance > 2.5) {
			this.only(GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_LEFT_CONTROL);
			return;
		}

		this.only();

		if (tick - this.struck > (this.hits % 4 == 3 ? 17 : 8)) {
			this.struck = tick;
			this.hits++;
			this.context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
		}
	}

	/** Phase 34: only walks up and clicks every so many ticks, no guard, no step aside: what mere clicking is worth. How long until nobody is left. */
	int clicks(int gap, int most) {
		int tick = 0;
		int strokes = 0;

		try {
			for (; tick < most; tick++, this.clicked++) {
				Sight sight = this.context.computeOnClient(VoyageBot::look);

				if (sight == null) {
					break;
				}

				if (sight.distance > 2.7) {
					this.only(GLFW.GLFW_KEY_W);
				} else {
					this.only();

					if (this.clicked >= gap) {
						this.clicked = 0;
						strokes++;
						this.context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
					}
				}

				this.context.waitTick();
			}
		} finally {
			this.release();
		}

		this.strokes = strokes;
		return tick;
	}

	int strokes;
	private int clicked = 100;

	/** To a place before the nearest pillar, so that it stands behind one. */
	private Vec3 lure(Sight sight) {
		Vec3 best = null;
		double nearest = 99.0;

		for (Vec3 pillar : java.util.List.copyOf(TestArenas.PILLARS)) {
			Vec3 way = pillar.subtract(sight.at);
			double far = way.horizontalDistance();

			if (far < 8.0) {
				continue;
			}

			Vec3 stand = pillar.subtract(new Vec3(way.x / far, 0.0, way.z / far).scale(2.4));
			double off = stand.subtract(sight.me).horizontalDistance();

			if (off < nearest) {
				nearest = off;
				best = stand;
			}
		}

		if (best == null) {
			Vec3 to = sight.at.subtract(sight.me);
			return sight.distance < 5.0 ? to.scale(-1.0) : sight.distance > 9.0 ? to : new Vec3(to.z, 0.0, -to.x);
		}

		return nearest < 0.7 ? null : best.subtract(sight.me);
	}

	private void press(Vec3 way) {
		this.press(way, false);
	}

	/** The keys that go that way while it looks at the opponent. */
	private void press(@Nullable Vec3 way, boolean run) {
		if (way == null || way.horizontalDistanceSqr() < 0.01) {
			this.only();
			return;
		}

		float yaw = this.context.computeOnClient(client -> client.player.getYRot());
		double off = net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(Math.atan2(-way.x, way.z)) - yaw);
		java.util.List<Integer> keys = new java.util.ArrayList<>();

		if (Math.abs(off) < 67.0) {
			keys.add(GLFW.GLFW_KEY_W);
		} else if (Math.abs(off) > 113.0) {
			keys.add(GLFW.GLFW_KEY_S);
		}

		if (off > 23.0 && off < 157.0) {
			keys.add(GLFW.GLFW_KEY_D);
		} else if (off < -23.0 && off > -157.0) {
			keys.add(GLFW.GLFW_KEY_A);
		}

		if (run && Math.abs(off) < 67.0) {
			keys.add(GLFW.GLFW_KEY_LEFT_CONTROL);
		}

		this.only(keys.stream().mapToInt(Integer::intValue).toArray());
	}

	private void face(Vec3 at) {
		this.context.runOnClient(client -> {
			Vec3 to = at.subtract(client.player.getEyePosition().subtract(Vec3.atLowerCornerOf(ActorScene.origin())));
			client.player.setYRot((float) Math.toDegrees(Math.atan2(-to.x, to.z)));
			client.player.setXRot((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
		});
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

			if (actor.model.equals("probe")) {
				// (One that is thrown is only looked at when it is nearly there.)
				off += off > 5.0 ? 30.0 : -6.0;
			}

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
		double beam = 180.0;
		Vec3 anchor = null;

		if (best.model.equals("warden")) {
			float bearing = (float) Math.toDegrees(Math.atan2(to.x, -to.z));

			for (int i = 0; i < 2; i++) {
				beam = Math.min(beam, Math.abs(net.minecraft.util.Mth.wrapDegrees(bearing - best.yaw - (i == 0 ? 90.0F : -90.0F))));
			}

			for (ActorView actor : ActorScene.actors()) {
				if (actor.model.equals("anchor") && (actor.state() & 1) != 0 && actor.pose != Actor.Pose.DOWN && (anchor == null || me.distanceToSqr(actor.x, actor.y, actor.z) < me.distanceToSqr(anchor))) {
					anchor = new Vec3(actor.x, actor.y, actor.z);
				}
			}
		}

		var push = SaberAbilityClient.cooldown(com.phiro.sabercraft.ability.SaberAbility.PUSH);
		var dash = SaberAbilityClient.cooldown(com.phiro.sabercraft.ability.SaberAbility.DASH);
		double size = Math.max(0.0, best.def.radius() * best.def.scale() - 0.42);
		return new Sight(Math.max(0.0, to.horizontalDistance() - size), best.act(), best.progress(), (best.state() & Foe.BREAKS) != 0, dash == null || dash.left() <= 0, best.y - me.y, shot, best.model, best.state(),
				new Vec3(best.x, best.y, best.z), me, beam, push == null || push.left() <= 0, anchor);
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
