package com.phiro.sabercraft.client.voyage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.voyage.fight.FightClient;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.saber.SaberVariant;

/**
 * Phase 34: what the player points at in the second chapter (a person, a thing to use) and what the
 * use and attack keys do there. What the screen shows and what the key does is the same answer
 * ({@link #target}).
 */
public final class VoyageInput {
	/** How far one speaks to someone. */
	private static final double SPEAK = 4.6;

	/** What is pointed at: an actor or a thing, how far off, its words. */
	public record Target(@Nullable ActorView actor, @Nullable Thing thing, double distance) {
	}

	/** A thing to use, as the server told of it. */
	public record Thing(String id, String text, float radius, float reach, int hold, boolean shown, Vec3 at) {
	}

	private static List<Thing> things = List.of();
	private static int held;
	private static String holding = "";
	private static boolean released = true;
	private static @Nullable Target cached;
	private static double cachedAt = -1.0;

	private VoyageInput() {
	}

	static void init() {
		VoyageClient.on("spots", tag -> {
			ListTag list = tag.getListOrEmpty("spots");
			List<Thing> now = new ArrayList<>();

			for (int i = 0; i < list.size(); i++) {
				CompoundTag spot = list.getCompoundOrEmpty(i);
				Vec3 at = VoyageClient.at(spot);
				now.add(new Thing(spot.getStringOr("id", ""), spot.getStringOr("text", ""), spot.getFloatOr("radius", 0.6F), spot.getFloatOr("reach", 3.6F),
						spot.getIntOr("hold", 0), spot.getBooleanOr("shown", true), at == null ? Vec3.ZERO : at));
			}

			things = now;
		});
	}

	static void clear() {
		things = List.of();
		held = 0;
		holding = "";
	}

	/** The things to use near the player. */
	public static List<Thing> things() {
		return things;
	}

	/** Whether the player acts for themselves now (no screen, no film). */
	public static boolean free(Minecraft client) {
		return VoyageClient.active() && client.player != null && client.level != null && client.gui.screen() == null && !FilmPlayer.running();
	}

	/** What the player points at now, or null. */
	public static @Nullable Target target(Minecraft client, float partial) {
		if (!free(client)) {
			return null;
		}

		double now = client.level.getGameTime() + partial;

		if (now == cachedAt) {
			return cached;
		}

		cachedAt = now;
		cached = find(client, partial);
		return cached;
	}

	private static @Nullable Target find(Minecraft client, float partial) {
		ActorScene.place(partial);
		return find(client, client.player.getEyePosition(partial), client.player.getViewVector(partial));
	}

	/** What somebody with their eyes there would talk to or use, looking that way. */
	public static @Nullable Target find(Minecraft client, Vec3 eye, Vec3 view) {
		Vec3 to = eye.add(view.scale(8.0));
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		Target best = null;
		double bestScore = Double.MAX_VALUE;

		for (ActorView actor : ActorScene.actors()) {
			if (!actor.flag(VoyageActorsPayload.TALKS)) {
				continue;
			}

			AABB box = box(actor).move(corner);
			Optional<Vec3> at = box.contains(eye) ? Optional.of(eye) : box.inflate(0.12).clip(eye, to);

			if (at.isPresent()) {
				double distance = at.get().distanceTo(eye);

				if (distance <= SPEAK && distance < bestScore && !hidden(client, eye, at.get(), 1.1)) {
					bestScore = distance;
					best = new Target(actor, null, distance);
				}
			}
		}

		for (Thing thing : things) {
			Vec3 off = thing.at.subtract(eye);
			double along = off.dot(view);
			double distance = off.length();

			if (along < -0.2 || distance > thing.reach + thing.radius) {
				continue;
			}

			double beside = distance < thing.radius ? 0.0 : off.subtract(view.scale(along)).length();

			if (beside > thing.radius) {
				continue;
			}

			// What is looked at more exactly counts before what is merely nearer.
			double score = Math.max(0.0, distance - thing.radius) * 0.6 + beside;

			if (score < bestScore && !hidden(client, eye, thing.at, thing.radius + 0.7)) {
				bestScore = score;
				best = new Target(null, thing, distance);
			}
		}

		return best;
	}

	/** The box one points at. */
	static AABB box(ActorView actor) {
		float scale = actor.def.scale();
		double r = Math.max(0.3, actor.def.radius() * scale);
		double h = actor.def.height() * scale * switch (actor.pose) {
			case SIT, KNEEL, CROUCH -> 0.78;
			case GROUND -> 0.6;
			case LIE, DOWN -> 0.35;
			default -> 1.0;
		};

		if (actor.pose == Actor.Pose.LIE) {
			r = Math.max(r, 0.8);
		}

		return new AABB(actor.x - r, actor.y, actor.z - r, actor.x + r, actor.y + h, actor.z + r);
	}

	/** Whether something solid stands before it (nearer than it by more than {@code slack}). */
	private static boolean hidden(Minecraft client, Vec3 eye, Vec3 at, double slack) {
		var hit = client.level.clip(new net.minecraft.world.level.ClipContext(eye, at, net.minecraft.world.level.ClipContext.Block.COLLIDER,
				net.minecraft.world.level.ClipContext.Fluid.NONE, client.player));
		return hit.getType() != HitResult.Type.MISS && hit.getLocation().distanceTo(at) > slack;
	}

	/** The use key. Returns whether the chapter took it. */
	public static boolean use(Minecraft client) {
		if (!free(client)) {
			return false;
		}

		Target target = target(client, client.getDeltaTracker().getGameTimeDeltaPartialTick(false));

		if (target == null) {
			return false;
		}

		if (!released) {
			return true;
		}

		if (target.actor != null) {
			released = false;
			VoyageClient.send("talk", target.actor.key());
			client.player.swing(InteractionHand.MAIN_HAND);
		} else if (target.thing != null) {
			if (target.thing.hold <= 0) {
				released = false;
				VoyageClient.send("use", target.thing.id);
				client.player.swing(InteractionHand.MAIN_HAND);
			} else if (!holding.equals(target.thing.id)) {
				holding = target.thing.id;
				held = 0;
			}
		}

		return true;
	}

	/** The attack key: a stroke of the saber is told to the server, which finds whom it reaches. The swing goes on as always. */
	public static void attack(Minecraft client) {
		if (!free(client)) {
			return;
		}

		if (!SaberVariant.canHold(client.player.getMainHandItem()) && !VoyageClient.has("tmp.fists")) {
			FightClient.draw(client);
			return;
		}

		if (FightClient.fists()) {
			FightClient.swings();
		}

		VoyageClient.send("strike", "");
	}

	static void tick(Minecraft client) {
		cachedAt = -1.0;
		boolean down = client.options.keyUse.isDown();

		if (!down) {
			released = true;
		}

		if (holding.isEmpty()) {
			return;
		}

		Target target = free(client) && down ? target(client, 1.0F) : null;

		if (target == null || target.thing == null || !target.thing.id.equals(holding)) {
			holding = "";
			held = 0;
			return;
		}

		if (++held >= target.thing.hold) {
			VoyageClient.send("use", holding);
			holding = "";
			held = 0;
			released = false;
		}
	}

	/** How far the key has been held on the thing pointed at (0..1). */
	public static float held(Target target, float partial) {
		return target.thing == null || !target.thing.id.equals(holding) || target.thing.hold <= 0 ? 0.0F : Math.min(1.0F, (held + partial) / target.thing.hold);
	}
}
