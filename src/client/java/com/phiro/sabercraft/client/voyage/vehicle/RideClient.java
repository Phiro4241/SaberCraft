package com.phiro.sabercraft.client.voyage.vehicle;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.planet.FogSea;
import com.phiro.sabercraft.client.planet.OsmaraClient;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageEffects;
import com.phiro.sabercraft.client.voyage.VoyageInput;
import com.phiro.sabercraft.client.voyage.VoyageSounds;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.voyage.vehicle.Floats;
import com.phiro.sabercraft.voyage.vehicle.RideBody;

/**
 * Phase 34: the player's own speeder or boat. It is reckoned here, in the player's tick, from the
 * keys: so it answers at once and the server never pulls it back (it only hears where the player is).
 */
public final class RideClient implements Seat.Holder {
	private static final RideClient SELF = new RideClient();
	/** Where the rider's feet would be, over the underside: legs astride (speeder), on the deck (boat). */
	private static final Vec3 SADDLE = new Vec3(0.0, 0.07, -0.08);
	private static final Vec3 DECK = new Vec3(0.0, 0.34, -1.45);

	static @Nullable RideBody body;
	static boolean lock;
	static boolean hold;
	static boolean fog;
	/** How much of its power the speeder has (with somebody on the back who does not want to race). */
	private static float calm = 1.0F;
	/** Whether its lamp burns in the dark. */
	static boolean lamp = true;
	static int paint;
	/** 0..1: how hard the engine works (for its sound and fire). */
	static float power;
	static float power0;
	static int ticks;
	static int since;
	/** Just left: drawn on until the server shows it standing there. */
	private static @Nullable RideBody left;
	private static int leftFor;
	private static boolean leftBoat;
	private static CameraType before = CameraType.FIRST_PERSON;
	private static Vec3 placed = Vec3.ZERO;
	private static boolean shift;
	/** Whether the throttle and the keys that say one is ready were down a tick ago. */
	private static boolean gas;
	private static boolean said;
	private static boolean leaving;
	private static int hurt;
	/** When the server was last told what the boat has struck. */
	private static int knocked;
	private static boolean boosting;
	private static Input keys = Input.EMPTY;

	private RideClient() {
	}

	public static void init() {
		VoyageClient.on("ride", RideClient::word);
		RideGame.init();
		RideScene.init();
		RideHud.init();
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(RideClient::tick);
	}

	/** Whether the player rides now. */
	public static boolean riding() {
		return body != null;
	}

	public static boolean boating() {
		return body != null && body.boat;
	}

	/** The bow of the boat the player rides (or has just left), in the world; null: none. */
	public static @Nullable Vec3 bow(float partial) {
		RideBody b = drawn();
		return b == null || !b.boat ? null : b.pos(partial).add(turned(new Vec3(0.0, 1.3, 2.75), b.yaw(partial), b.pitch(partial), b.roll(partial)));
	}

	/** For the tests: where it is, how fast, which way. */
	public static @Nullable RideBody body() {
		return body;
	}

	/** For the tests: keys held without a keyboard (forward, backward, left, right, jump, off, boost), or null. */
	public static @Nullable Input drive;

	private static void word(CompoundTag tag) {
		switch (tag.getStringOr("what", "")) {
			case "on" -> on(tag);
			case "off" -> off(tag.getBooleanOr("quiet", false));
			case "keys" -> RideHud.keys(boating());
			case "lock" -> lock = tag.getBooleanOr("lock", false);
			case "hold" -> hold = tag.getBooleanOr("hold", false);
			case "lamp" -> lamp = tag.getBooleanOr("lamp", true);
			case "fog" -> fog = tag.getBooleanOr("fog", false);
			case "calm" -> calm = tag.getFloatOr("share", 1.0F);
			case "push" -> {
				Vec3 way = VoyageClient.at(tag);

				if (body != null && way != null) {
					double keep = 1.0 - tag.getDoubleOr("slow", 0.0);
					body.vx = body.vx * keep + way.x;
					body.vy = body.vy + way.y;
					body.vz = body.vz * keep + way.z;

					if (!tag.getBooleanOr("soft", false)) {
						VoyageEffects.shake(0.8F, 10);
					}
				}
			}
			default -> {
			}
		}
	}

	private static void on(CompoundTag tag) {
		Minecraft client = Minecraft.getInstance();
		boolean boat = tag.getBooleanOr("boat", false);
		Vec3 at = VoyageClient.at(tag);
		boolean fresh = body == null;

		if (body == null || body.boat != boat) {
			body = new RideBody(boat);
		}

		if (!boat) {
			body.tune(RideBody.faster(RideBody.SPEEDER, tag.getFloatOr("engine", 0.0F), tag.getFloatOr("grip", 0.0F)));
		}

		if (at != null) {
			body.put(at.x, at.y, at.z, tag.getFloatOr("yaw", 0.0F));
		}

		BlockPos origin = OsmaraClient.origin();
		// (The outermost gates lie at 30 from the edge: nothing may push there.)
		double edge = 14.0;
		body.bounds = origin == null || OsmaraClient.space() ? null
				: new AABB(origin.getX() + edge, -64.0, origin.getZ() + edge, origin.getX() + Osmara.SIZE - edge, 400.0, origin.getZ() + Osmara.SIZE - edge);
		lock = tag.getBooleanOr("lock", false);
		fog = tag.getBooleanOr("fog", false);
		paint = tag.getIntOr("paint", 0);
		hold = false;
		calm = 1.0F;
		placed = Vec3.ZERO;
		shift = true;
		gas = true;
		said = true;
		since = 0;
		knocked = -10;
		left = null;
		RideCamera.snap();
		Seat.take(SELF);

		if (fresh) {
			power = power0 = 0.0F;
			before = client.options.getCameraType();
			client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			RideSound.start(client);
			VoyageSounds.play("voyage.speeder_mount", 0.8F, boat ? 0.75F : 1.0F, at);
		}

		if (client.player != null) {
			place(client.player);
			client.player.setOldPosAndRot();
		}
	}

	/** Off it; quiet: everything is over anyway. */
	private static void off(boolean gone) {
		if (body == null) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		client.options.setCameraType(before);
		Seat.leave(SELF);
		left = gone ? null : body;
		leftBoat = body.boat;
		leftFor = 50;
		body = null;
		hold = false;
		lock = false;

		if (client.player != null && !gone) {
			client.player.setDeltaMovement(Vec3.ZERO);
			client.player.setXRot(Mth.clamp(client.player.getXRot(), -20.0F, 20.0F));
		}
	}

	private static void tick(Minecraft client) {
		RideGame.tick(client);

		if (!VoyageClient.active() || client.player == null) {
			off(true);
			left = null;
			RideGame.clear();
			RideSound.clear();
			return;
		}

		if (client.isPaused()) {
			return;
		}

		if (left != null && (--leftFor <= 0 || !leftBoat && ActorScene.actor("own.speeder") != null)) {
			left = null;
		} else if (left != null) {
			// It settles onto its floats.
			left.x0 = left.x;
			left.y0 = left.y;
			left.z0 = left.z;
			left.yaw0 = left.yaw;
			left.pitch0 = left.pitch;
			left.roll0 = left.roll;
			left.y += (rest(left) - left.y) * 0.3;
			left.pitch *= 0.7F;
			left.roll *= 0.7F;
		}

		RideScene.tick(client);
		RideHud.tick();
	}

	/** How high it stands with its engine off. */
	private static double rest(RideBody b) {
		return b.boat || b.ground == Double.NEGATIVE_INFINITY || b.y - b.ground > 2.5 ? b.y : b.ground;
	}

	/** Whoever rides along behind the player: there where the speeder is drawn. */
	public static void pillion(float partial) {
		RideScene.pillion(partial);
	}

	static @Nullable RideBody drawn() {
		return body != null ? body : left;
	}

	// --- Moving --------------------------------------------------------------------------------------

	@Override
	public void move(LocalPlayer player) {
		RideBody b = body;
		Minecraft client = Minecraft.getInstance();

		if (b == null || !(player.level() instanceof ClientLevel level)) {
			return;
		}

		// Put somewhere else by the server: it goes along.
		if (placed != Vec3.ZERO && player.position().distanceToSqr(placed) > 9.0) {
			b.put(player.getX(), player.getY() - 0.07, player.getZ(), player.getYRot());
			RideCamera.snap();
		}

		// (After a long way the land under it comes a moment later: it waits, or it would fall through.)
		if (!level.hasChunksAt(Mth.floor(b.x) - 6, Mth.floor(b.z) - 6, Mth.floor(b.x) + 6, Mth.floor(b.z) + 6)) {
			b.keep();
			place(player);
			return;
		}

		ticks++;
		since++;
		keys = drive != null ? drive : player.input.keyPresses;
		boolean free = VoyageInput.free(client) && !hold && !player.isDeadOrDying();
		// (An engine that has given up: one can still lean on the tiller.)
		boolean dead = b.boat && VoyageClient.has("tmp.boat.dead");
		double throttle = free && !dead ? (keys.forward() ? calm : 0.0) - (keys.backward() ? 1.0 : 0.0) : 0.0;
		double steer = free ? (keys.right() ? 1.0 : 0.0) - (keys.left() ? 1.0 : 0.0) : 0.0;
		boolean boost = free && keys.sprint() && calm >= 1.0F;

		if (hold) {
			b.vx *= 0.5;
			b.vz *= 0.5;
		}

		// (A boat lies a little above the fog's top, or its deck would be in it.)
		// (Without its lamp one sees nothing but the fog's own light: there it lies higher still.)
		double high = b.boat ? VoyageClient.has("tmp.boat.dark") ? 0.75 : 0.3 : 0.0;
		RideBody.Surface surface = b.boat || fog ? (x, z) -> FogSea.top(x, z, 1.0F) + high : RideBody.Surface.NONE;
		b.floats = b.boat ? floats(b) : java.util.List.of();
		b.tick(level, surface, throttle, steer, boost, free && keys.jump());
		power0 = power;
		boolean revs = hold && keys.forward() && VoyageInput.free(client);
		float want = revs ? 0.75F + 0.2F * (float) Math.sin(ticks * 0.9) : throttle > 0.0 ? b.boosting ? 1.0F : 0.62F : 0.06F + (float) Math.min(0.25, b.speed() * 0.25);
		power += (want - power) * 0.2F;
		place(player);
		felt(client, level, b);
		RideScene.trail(level, b);
		RideGame.ridden(b);

		if (hurt > 0) {
			hurt--;
		}

		// Off it: a press of the key (not one that was held as they got on).
		boolean down = VoyageInput.free(client) && keys.shift();

		if (!down) {
			leaving = false;
		}

		if (down && (!shift || leaving) && !lock) {
			leaving = true;
			leave(player, level, b);
		}

		// (Nobody gets off in a race: there the same key opens its menu.)
		if (down && !shift && lock && RideGame.menu()) {
			com.phiro.sabercraft.client.voyage.ui.SheetScreen.open(new com.phiro.sabercraft.client.voyage.ui.RaceSheet());
		}

		shift = down;
		start(client);
	}

	/** Buoys and other boats near this one. */
	private static java.util.List<Floats.Floater> floats(RideBody b) {
		java.util.List<Floats.Floater> near = new java.util.ArrayList<>(2);
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());

		for (ActorView a : ActorScene.actors()) {
			if (Floats.is(a.def.look()) && Math.abs(corner.x + a.x - b.x) < 9.0 && Math.abs(corner.z + a.z - b.z) < 9.0 && Math.abs(corner.y + a.y - b.y) < 3.0) {
				near.add(Floats.of(a.def.id(), a.def.look(), corner.x + a.x, corner.z + a.z, a.yaw, a.speed));
			}
		}

		return near;
	}

	/** Wood on iron, wood on wood: what one hears and feels of it, and what it has struck is told. */
	private static void knocks(RideBody b) {
		Floats.Bump bump = b.bump;

		if (bump != null && bump.speed() > 0.03 && since - knocked > 5) {
			knocked = since;
			CompoundTag tag = new CompoundTag();
			tag.putInt("id", bump.id());
			tag.putDouble("x", bump.x());
			tag.putDouble("z", bump.z());
			tag.putDouble("speed", bump.speed());
			VoyageClient.send("ride.bump", "", tag);
		}

		if (b.hit > 0.045 && hurt <= 0) {
			float hard = (float) Math.min(1.0, b.hit / 0.4);
			Vec3 at = bump == null ? b.pos().add(b.ahead().scale(2.4)) : b.pos().add(bump.x() * 1.6, 0.0, bump.z() * 1.6);
			VoyageSounds.play("voyage.boat_knock", 0.35F + 0.65F * hard, 1.12F - 0.22F * hard, at);
			VoyageEffects.shake(0.25F + 0.9F * hard, 8);
			VoyageEffects.show("fogpuff", at.add(0.0, 0.3, 0.0), 0.7 + hard);
			hurt = 9;
		}
	}

	/** Before a race: the word that one is ready, and the throttle opened too soon. */
	private static void start(Minecraft client) {
		boolean free = VoyageInput.free(client);
		boolean yes = free && (keys.jump() || client.options.keyUse.isDown());

		if (yes && !said && RideGame.introAge > 14) {
			RideGame.ready();
		}

		said = yes;
		boolean opens = free && keys.forward();

		if (opens && !gas) {
			RideGame.early();
		}

		gas = opens;
	}

	private static void place(LocalPlayer player) {
		RideBody b = body;
		placed = seat(b, 1.0F);
		player.setPos(placed);
		player.setDeltaMovement(Vec3.ZERO);
		player.setOnGround(true);
		player.setSprinting(false);
		player.walkAnimation.stop();
		player.fallDistance = 0.0;
		player.yBodyRot = b.yaw;
	}

	/** Where the rider is. */
	static Vec3 seat(RideBody b, float partial) {
		Vec3 off = b.boat ? DECK : SADDLE;
		return b.pos(partial).add(turned(off, b.yaw(partial), b.pitch(partial), b.roll(partial)));
	}

	/** A point of the vehicle, turned as it is (as the pen does it: yaw, then nose, then lean). */
	static Vec3 turned(Vec3 p, float yaw, float pitch, float roll) {
		double r = Math.toRadians(roll);
		double x = p.x * Math.cos(r) - p.y * Math.sin(r);
		double y = p.x * Math.sin(r) + p.y * Math.cos(r);
		double a = Math.toRadians(pitch);
		double y2 = y * Math.cos(a) - p.z * Math.sin(a);
		double z = y * Math.sin(a) + p.z * Math.cos(a);
		double w = Math.toRadians(-yaw);
		return new Vec3(x * Math.cos(w) + z * Math.sin(w), y2, -x * Math.sin(w) + z * Math.cos(w));
	}

	/** Hits, landings, boosts: what one feels of them. */
	private static void felt(Minecraft client, ClientLevel level, RideBody b) {
		if (b.boat) {
			knocks(b);
		} else if (b.hit > 0.22) {
			float hard = (float) Math.min(1.6, b.hit);
			VoyageEffects.shake(0.5F + hard * 1.2F, 9);

			if (hurt <= 0) {
				Vec3 front = b.pos().add(b.ahead().scale(1.3)).add(0.0, 0.6, 0.0);
				VoyageSounds.play("voyage.speeder_crash", 0.35F + 0.5F * Math.min(1.0F, hard), 1.05F - 0.2F * hard, b.pos());
				VoyageEffects.show("sparks", front, 0.5 + hard * 0.7);
				VoyageEffects.show("dust", front, 0.4 + hard * 0.5);
				hurt = 9;

				if (b.hit > 0.7) {
					CompoundTag tag = new CompoundTag();
					tag.putFloat("speed", (float) b.hit);
					VoyageClient.send("ride.hit", "", tag);
				}
			}
		}

		if (b.landed > 0.32) {
			VoyageEffects.shake((float) Math.min(1.0, b.landed), 7);
			RideScene.landed(level, b);
		}

		boolean boosts = b.boosting && b.speed() > 0.3;

		if (boosts && !boosting && !b.boat) {
			VoyageSounds.play("voyage.speeder_boost", 0.7F, 1.0F, b.pos());
			RideCamera.kick();
		}

		boosting = boosts;
	}

	private static void leave(LocalPlayer player, ClientLevel level, RideBody b) {
		if (b.speed() > 0.55 && !b.boat) {
			// Not at full speed: it brakes first.
			b.vx *= 0.9;
			b.vz *= 0.9;
			return;
		}

		Vec3 down = null;
		double[][] tries = {{1.15, 0.0}, {-1.15, 0.0}, {1.1, -1.0}, {-1.1, -1.0}, {0.0, -2.4}, {0.0, 2.2}, {2.0, 0.0}, {-2.0, 0.0}};
		var size = player.getDimensions(net.minecraft.world.entity.Pose.STANDING);

		for (double[] t : tries) {
			for (double up = 0.0; up < 2.2 && down == null; up += 0.5) {
				Vec3 at = b.pos().add(turned(new Vec3(t[0], 0.0, t[1]), b.yaw, 0.0F, 0.0F)).add(0.0, up, 0.0);

				if (level.noCollision(size.makeBoundingBox(at).deflate(1.0E-3))) {
					down = at;
				}
			}
		}

		if (down == null) {
			down = b.pos().add(0.0, 1.3, 0.0);
		}

		float yaw = b.yaw;
		CompoundTag tag = new CompoundTag();
		com.phiro.sabercraft.voyage.VoyageSession.put(tag, new Vec3(b.x, rest(b), b.z));
		tag.putFloat("yaw", yaw);
		VoyageSounds.play("voyage.speeder_mount", 0.6F, 0.85F, b.pos());
		float look = player.getYRot();
		off(false);
		player.setPos(down);
		player.setYRot(look);
		VoyageClient.send("ride.off", "", tag);
	}

	// --- For the camera and the figure ---------------------------------------------------------------

	@Override
	public Seat.@Nullable View view(float partial) {
		return body == null ? null : RideCamera.view(body, partial);
	}

	@Override
	public float fov(float partial) {
		return RideCamera.fov();
	}

	@Override
	public float @Nullable [] posture(float partial) {
		RideBody b = body;
		return b == null ? null : new float[] {b.pitch(partial), b.roll(partial), b.yaw(partial), b.boat ? 0.0F : 1.0F, steering(partial)};
	}

	/** How far the handlebar is turned, degrees. */
	static float steering(float partial) {
		RideBody b = body;
		return b == null ? 0.0F : Mth.clamp(b.turning * 4.5F, -24.0F, 24.0F);
	}}
