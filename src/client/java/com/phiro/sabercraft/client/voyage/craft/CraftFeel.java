package com.phiro.sabercraft.client.voyage.craft;

import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageTraffic;
import com.phiro.sabercraft.client.voyage.vehicle.RideSound;
import com.phiro.sabercraft.client.voyage.vehicle.Seat;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.voyage.vehicle.Craft;

/** Phase 34: what the player feels of ships and lifts: they are solid, a lift takes one along, engines and winches are heard. */
public final class CraftFeel {
	/** The lift the player stands on (its number, 0: none) and how high it was a tick ago. */
	private static int lift;
	private static double high;
	/** Half as wide as the floor of a lift. */
	private static final double FLOOR = 2.0;
	/** So far from its middle one still has a foot on it. */
	private static final double EDGE = 2.28;
	/** Where every ship and lift was a tick ago. */
	private static final Map<Integer, Vec3> BEFORE = new HashMap<>();
	private static final Map<Integer, RideSound> VOICES = new HashMap<>();
	private static final Map<Integer, Double> SPEED = new HashMap<>();
	/** Where every boat with a deck to stand on was a tick ago: x, y, z, yaw. */
	private static final Map<Integer, double[]> DECKS = new HashMap<>();
	/** How high over each lift the player's feet were a tick ago. */
	private static final Map<Integer, Double> OVER = new HashMap<>();

	private CraftFeel() {
	}

	public static void init() {
		Craft.client = to -> {
			if (!VoyageClient.active()) {
				return;
			}

			Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());

			for (ActorView a : ActorScene.actors()) {
				to.accept(new Craft.Standing(a.def.look(), a.state(), corner.x + a.x, corner.y + a.y, corner.z + a.z, a.yaw, a.pitch, a.def.scale(),
						a.speed > 0.05F && !deck(a)));
			}
		};
		ClientTickEvents.END_CLIENT_TICK.register(CraftFeel::tick);
	}

	private static void tick(Minecraft client) {
		LocalPlayer player = client.player;

		if (player == null || client.isPaused() || !VoyageClient.active()) {
			lift = 0;

			if (!VoyageClient.active()) {
				BEFORE.clear();
				DECKS.clear();
				VOICES.clear();
				SPEED.clear();
				OVER.clear();
			}

			return;
		}

		BEFORE.keySet().removeIf(id -> ActorScene.actor(id) == null);
		DECKS.keySet().removeIf(id -> ActorScene.actor(id) == null);
		VOICES.keySet().removeIf(id -> ActorScene.actor(id) == null);
		SPEED.keySet().removeIf(id -> ActorScene.actor(id) == null);
		OVER.keySet().removeIf(id -> ActorScene.actor(id) == null);
		boolean carried = false;

		for (ActorView a : ActorScene.actors()) {
			if (deck(a)) {
				double[] was = DECKS.put(a.def.id(), new double[] {a.x, a.y, a.z, a.yaw});

				if (was != null && !Seat.taken() && player.getVehicle() == null) {
					aboard(player, a, was);
				}

				continue;
			}

			boolean ship = a.model.equals("falcon") || a.model.equals("freighter") || a.model.equals("shuttle") || a.model.equals("skiff") || a.model.equals("xwing");

			if (!ship && !a.model.equals("lift")) {
				continue;
			}

			int id = a.def.id();
			Vec3 now = new Vec3(a.x, a.y, a.z);
			Vec3 before = BEFORE.put(id, now);
			double moved = before == null ? 0.0 : now.distanceTo(before);
			SPEED.merge(id, moved, (old, m) -> old + (m - old) * 0.3);

			if (ship) {
				voice(client, a, "voyage.ship_loop", 1.0);
				continue;
			}

			voice(client, a, "voyage.lift_loop", 0.0);

			if (before != null && !Seat.taken() && moved < 2.0 && carry(player, a, now, before)) {
				carried = true;
			}

			OVER.put(id, player.getY() - Vec3.atLowerCornerOf(ActorScene.origin()).y - now.y);
		}

		if (!carried) {
			lift = 0;
		}
	}

	/** Whether it is a boat one stands on, wherever it goes. */
	public static boolean deck(ActorView a) {
		return a.flag(VoyageActorsPayload.SOLID) && Craft.carries(a.def.look());
	}

	/** A boat takes along whoever stands on its deck, also round with it when it turns. */
	private static void aboard(LocalPlayer player, ActorView a, double[] was) {
		if (Math.abs(a.x - was[0]) + Math.abs(a.y - was[1]) + Math.abs(a.z - was[2]) < 1.0E-5 && Math.abs(a.yaw - was[3]) < 1.0E-3 || player.getDeltaMovement().y > 0.05 || player.getAbilities().flying) {
			return;
		}

		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		double dx = player.getX() - corner.x - was[0];
		double dz = player.getZ() - corner.z - was[2];

		if (Math.hypot(dx, dz) > 4.5 || new Vec3(a.x - was[0], a.y - was[1], a.z - was[2]).lengthSqr() > 4.0) {
			return;
		}

		double old = Math.toRadians(was[3]);
		double left = dx * Math.cos(old) + dz * Math.sin(old);
		double ahead = -dx * Math.sin(old) + dz * Math.cos(old);
		double steep = -Math.sin(Math.toRadians(a.pitch));
		double feet = player.getY() - corner.y - was[1] - ahead * steep;
		double top = Double.NaN;

		for (double[] box : boxes(a)) {
			if (above(box, left, ahead) && Math.abs(feet - box[4]) < 0.26 && !(top > box[4])) {
				top = box[4];
			}
		}

		if (Double.isNaN(top)) {
			return;
		}

		double now = Math.toRadians(a.yaw);
		Vec3 to = new Vec3(corner.x + a.x + left * Math.cos(now) - ahead * Math.sin(now), corner.y + a.y + top + ahead * steep, corner.z + a.z + left * Math.sin(now) + ahead * Math.cos(now));

		if (fits(player, to)) {
			player.setPos(to.x, to.y, to.z);
			player.setDeltaMovement(player.getDeltaMovement().multiply(1.0, 0.0, 1.0));
			player.setOnGround(true);
			player.resetFallDistance();
		}
	}

	/** A lift takes along whoever stands on its floor or on its rails (a tick ahead, as what is drawn goes from tick to tick). */
	private static boolean carry(LocalPlayer player, ActorView a, Vec3 now, Vec3 before) {
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		double angle = Math.toRadians(-a.yaw);
		double dx = player.getX() - corner.x - now.x;
		double dz = player.getZ() - corner.z - now.z;
		double x = dx * Math.cos(angle) - dz * Math.sin(angle);
		double z = dx * Math.sin(angle) + dz * Math.cos(angle);
		double feet = player.getY() - corner.y - now.y;
		Vec3 step = now.subtract(before);

		if (Math.abs(x) > EDGE || Math.abs(z) > EDGE) {
			return false;
		}

		boolean known = lift == a.def.id();
		// (A floor that comes up while one falls has passed the feet between two ticks, however fast it all goes: that is a landing too.)
		Double over = OVER.get(a.def.id());
		double top = over == null || player.onGround() || player.getAbilities().flying ? Double.NaN : crossed(a, x, z, over, feet);
		boolean met = !Double.isNaN(top);

		if (!met) {
			top = under(a, x, z, feet);

			if (Double.isNaN(top)) {
				return false;
			}
		}

		feet -= top;

		if ((Math.abs(x) > FLOOR || Math.abs(z) > FLOOR) && ledge(player, step.y > 0.0 ? 0.06 : 1.05)) {
			// (Stepped off already, onto or down to a ledge beside it: it goes on alone.)
			return false;
		}

		if (!met && (!player.onGround() && !(known && player.getDeltaMovement().y < 0.05 && feet < 0.5) || feet > 0.6 && !known)) {
			return known;
		}

		lift = a.def.id();

		if (step.lengthSqr() < 1.0E-8 && Math.abs(feet) < 0.02) {
			return true;
		}

		Vec3 to = new Vec3(player.getX() + step.x, corner.y + now.y + top + step.y, player.getZ() + step.z);

		if (!fits(player, to)) {
			// (A floor's edge or a beam in the way: a small step inwards, or one would be pulled into it.)
			double in = FLOOR - 0.32;
			double px = Math.clamp(x, -in, in);
			double pz = Math.clamp(z, -in, in);
			Vec3 inner = new Vec3(corner.x + now.x + step.x + px * Math.cos(angle) + pz * Math.sin(angle), to.y,
					corner.z + now.z + step.z - px * Math.sin(angle) + pz * Math.cos(angle));
			to = fits(player, inner) ? inner : to;
		}

		player.setPos(to.x, to.y, to.z);
		player.setDeltaMovement(player.getDeltaMovement().multiply(1.0, 0.0, 1.0));
		player.setOnGround(true);
		player.resetFallDistance();
		return true;
	}

	/** The highest part of a lift that went past the feet of somebody falling since the tick before (heights over its zero; NaN: none). */
	private static double crossed(ActorView a, double x, double z, double over, double feet) {
		double best = Double.NaN;

		for (double[] box : boxes(a)) {
			// (No deeper in it than its boards are thick: nobody gets there but from above.)
			if (above(box, x, z) && over >= box[4] - 0.3 && feet < box[4] && !(best > box[4])) {
				best = box[4];
			}
		}

		return best;
	}

	/** The part of a lift that somebody stands on, or hangs a little over (NaN: none). */
	private static double under(ActorView a, double x, double z, double feet) {
		double best = Double.NaN;

		for (double[] box : boxes(a)) {
			// (Up to a step deep in it: it came up a little faster than one was told.)
			if (above(box, x, z) && feet > box[4] - (box[4] < 0.5 ? 1.2 : 0.35) && feet < box[4] + 1.0 && !(best > box[4])) {
				best = box[4];
			}
		}

		return best;
	}

	private static double[][] boxes(ActorView a) {
		return Craft.list(a.model, Craft.number(a.def.look()), a.state());
	}

	private static boolean above(double[] box, double x, double z) {
		return x + 0.29 > box[0] && x - 0.29 < box[3] && z + 0.29 > box[2] && z - 0.29 < box[5];
	}

	/** Whether no block is in the player's way at this place. */
	private static boolean fits(LocalPlayer player, Vec3 to) {
		AABB box = player.getBoundingBox().move(to.subtract(player.position())).deflate(0.01);
		return !player.level().getBlockCollisions(player, box).iterator().hasNext();
	}

	/** Whether there is firm ground (no craft's floor) under the player's feet, at most so deep. */
	private static boolean ledge(LocalPlayer player, double deep) {
		AABB box = player.getBoundingBox();
		AABB under = new AABB(box.minX, box.minY - deep, box.minZ, box.maxX, box.minY - 0.001, box.maxZ);
		return player.level().getBlockCollisions(player, under).iterator().hasNext();
	}

	/** An engine's or a winch's voice while it works; idle: how much of it is heard of a ship that only hangs there. */
	private static void voice(Minecraft client, ActorView a, String sound, double idle) {
		int id = a.def.id();
		boolean ship = idle > 0.0;

		if (VOICES.containsKey(id) || VOICES.size() >= 6 || a.distance > (ship ? 120.0 : 40.0) || !works(a, ship)) {
			return;
		}

		RideSound voice = new RideSound(sound, false, () -> {
			ActorView now = ActorScene.actor(id);
			return now != null && VoyageClient.active();
		}, s -> {
			ActorView now = ActorScene.actor(id);

			if (now == null) {
				return;
			}

			double speed = SPEED.getOrDefault(id, 0.0);
			// (Large ships are heard further than a sound usually is: it comes from nearer by.)
			Vec3 eye = client.gameRenderer.mainCamera().position();
			Vec3 at = Vec3.atLowerCornerOf(ActorScene.origin()).add(now.x, now.y + (ship ? 3.0 : 1.0), now.z);
			s.at(ship ? eye.add(at.subtract(eye).scale(0.14)) : at);
			s.set(!works(now, ship) ? 0.0 : ship ? (0.35 + 0.55 * now.memory[1]) * (now.key().startsWith("sky.") ? VoyageTraffic.share() : 1.0F) : Math.min(1.0, speed * 14.0), ship ? 0.80 + 0.25 * Math.min(1.0, speed) + 0.02 * Math.floorMod(id, 7) : 0.9 + speed);
		});
		VOICES.put(id, voice);
		client.getSoundManager().play(voice);
	}

	private static boolean works(@Nullable ActorView a, boolean ship) {
		return a != null && (ship ? (a.state() & 2) != 0 || a.speed > 0.05F || a.progress() > 0.05F : SPEED.getOrDefault(a.def.id(), 0.0) > 0.004);
	}
}
