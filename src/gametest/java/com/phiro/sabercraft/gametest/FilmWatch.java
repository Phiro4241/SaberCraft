package com.phiro.sabercraft.gametest;

import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Script;

/**
 * Phase 34: looks along while the films of chapter 2 run in the play scripts, and notes into the log
 * ({@code FILM}) what somebody should look at: enemies in the picture, two people in one place,
 * somebody in the air or in a wall, a camera inside of something, who speaks without being seen.
 */
final class FilmWatch {
	private static final double FAR = 32.0;
	private static final Set<String> TOLD = new TreeSet<>();
	private static boolean on;

	private FilmWatch() {
	}

	static void init() {
		if (!on) {
			on = true;
			ClientTickEvents.END_CLIENT_TICK.register(FilmWatch::tick);
		}
	}

	private static void tick(Minecraft client) {
		Film film = FilmPlayer.filmForTest();

		if (client.level == null || client.player == null) {
			return;
		}

		if (film == null) {
			if (client.player.tickCount % 40 == 0) {
				ActorScene.actors().forEach(actor -> settled(client, actor));
				ActorScene.actors().forEach(FilmWatch::inside);
			}

			return;
		}

		int age = FilmPlayer.ageForTest();

		for (int i = 0; i < film.shots().size(); i++) {
			Film.Shot shot = film.shots().get(i);

			if (age >= shot.from && age < shot.to && !shot.black && !shot.eyes && (age - shot.from == 14 || age == (shot.from + shot.to) / 2 || shot.to - age == 10)) {
				look(client, film, i, age);
			}
		}

		for (Film.Line line : film.lines()) {
			if (line.voice() == Script.Voice.HERE && age == (line.from() + line.to()) / 2 && !line.speaker().isEmpty()) {
				ActorView who = ActorScene.actor(line.speaker());

				if (who == null || !seen(client, who, who.face())) {
					tell(film, "says " + line.key(), line.speaker() + (who == null ? " is not there" : " is not in the picture"));
				}
			}
		}
	}

	private static void look(Minecraft client, Film film, int number, int age) {
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		String shot = "shot " + number;
		Vec3 camera = client.gameRenderer.mainCamera().position();
		BlockPos in = BlockPos.containing(camera);

		if (client.level.getBlockState(in).isViewBlocking(client.level, in)) {
			tell(film, shot, "the camera is inside of " + client.level.getBlockState(in));
		}

		for (ActorView actor : ActorScene.actors()) {
			if (actor.model.equals("prop") || !seen(client, actor, actor.def.height() * 0.6)) {
				continue;
			}

			Vec3 at = corner.add(actor.x, actor.y, actor.z);
			String place = String.format(Locale.ROOT, " (%.1f %.1f %.1f, %s %s, %.1f m)", actor.x, actor.y, actor.z, actor.pose, actor.act(), actor.distance);

			if (actor.flag(VoyageActorsPayload.ENEMY) && actor.pose != Actor.Pose.DOWN) {
				tell(film, shot, "an enemy: " + actor.key() + place);
			}

			if (actor.pose == Actor.Pose.STAND && actor.def.height() < 2.6F) {
				BlockPos chest = BlockPos.containing(at.add(0.0, actor.def.height() * 0.6, 0.0));

				if (client.level.getBlockState(chest).isSuffocating(client.level, chest)) {
					tell(film, shot, "in a wall: " + actor.key() + place);
				}

				HitResult under = client.level.clip(new ClipContext(at.add(0.0, 0.5, 0.0), at.add(0.0, -0.7, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, client.player));

				if (under.getType() == HitResult.Type.MISS) {
					tell(film, shot, "nothing under the feet: " + actor.key() + place);
				} else if (Math.abs(under.getLocation().y - at.y) > 0.3) {
					tell(film, shot, String.format(Locale.ROOT, "%.2f off the ground: ", at.y - under.getLocation().y) + actor.key() + place);
				}

				for (ActorView other : ActorScene.actors()) {
					if (other != actor && other.id > actor.id && !other.model.equals("prop") && other.pose == Actor.Pose.STAND && other.def.height() < 2.6F && Math.hypot(other.x - actor.x, other.z - actor.z) < 0.42
							&& Math.abs(other.y - actor.y) < 1.0) {
						tell(film, shot, "in one place: " + actor.key() + " and " + other.key() + place);
					}
				}
			}
		}
	}

	/** Outside the films: whoever is near and stands or sits still has the ground or a seat under them. */
	private static void settled(Minecraft client, ActorView actor) {
		boolean sits = actor.pose == Actor.Pose.SIT;

		if (!sits && actor.pose != Actor.Pose.STAND && actor.pose != Actor.Pose.GROUND || actor.model.equals("prop") || actor.distance > 24.0 || actor.def.height() > 2.6F || actor.speed > 0.02F) {
			return;
		}

		Vec3 at = Vec3.atLowerCornerOf(ActorScene.origin()).add(actor.x, actor.y + (sits ? 0.5 : 0.0), actor.z);
		HitResult under = client.level.clip(new ClipContext(at.add(0.0, 0.45, 0.0), at.add(0.0, -1.2, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, client.player));
		double off = under.getType() == HitResult.Type.MISS ? 9.0 : at.y - under.getLocation().y;

		// (A bench with a back is one box to the game: whoever sits on it is "in" it.)
		if (Math.abs(off) > 0.22 && !(sits && off < -0.44) && actor.x != 0.0 && TOLD.add("settled " + actor.key() + Math.round(actor.x) + "/" + Math.round(actor.z))) {
			SaberCraft.LOGGER.info("STANDS {} {} {}", actor.key(), off == 9.0 ? "over nothing" : String.format(Locale.ROOT, "%.2f off", off),
					String.format(Locale.ROOT, "(%.2f %.2f %.2f, %s %s, %s, %.1f m)", actor.x, actor.y, actor.z, actor.pose, actor.act(), actor.model, actor.distance));
		}
	}

	private static final java.util.Map<String, net.minecraft.world.phys.AABB> BOXES = new java.util.HashMap<>();

	/** How much room a thing takes, its front looking south; nothing, if there is no such thing. */
	private static net.minecraft.world.phys.AABB box(String variant) {
		return BOXES.computeIfAbsent(variant, name -> {
			String[] parts = name.split(":");
			var type = com.phiro.sabercraft.planet.PropType.of(parts[0]);
			double[] box = {99, 99, 99, -99, -99, -99};

			if (type != null) {
				for (float[] q : com.phiro.sabercraft.test.preview.PlanetFloats.local(new com.phiro.sabercraft.planet.OsmaraMap.Prop(type, 0, 0, 0, 0.0F, parts.length > 1 ? Integer.parseInt(parts[1]) : 0, 0L, null))) {
					for (int i = 0; i < q.length; i++) {
						box[i % 3] = Math.min(box[i % 3], q[i]);
						box[3 + i % 3] = Math.max(box[3 + i % 3], q[i]);
					}
				}
			}

			return box[0] > box[3] ? new net.minecraft.world.phys.AABB(0, 0, 0, 0, 0, 0) : new net.minecraft.world.phys.AABB(box[0], box[1], box[2], box[3], box[4], box[5]);
		});
	}

	/** Outside the films: nobody who is near stands or sits in the middle of a thing the story has put there. */
	private static void inside(ActorView who) {
		boolean sits = who.pose == Actor.Pose.SIT;

		if (!sits && who.pose != Actor.Pose.STAND || who.model.equals("prop") || who.distance > 24.0 || who.def.height() > 2.6F || who.def.height() < 0.9F || who.speed > 0.02F) {
			return;
		}

		for (ActorView thing : ActorScene.actors()) {
			if (!thing.model.equals("prop") || Math.hypot(thing.x - who.x, thing.z - who.z) > 2.5) {
				continue;
			}

			net.minecraft.world.phys.AABB box;

			try {
				box = box(thing.variant);
			} catch (RuntimeException none) {
				continue;
			}

			double yaw = Math.toRadians(thing.yaw);
			double dx = who.x - thing.x;
			double dz = who.z - thing.z;
			double x = dx * Math.cos(yaw) + dz * Math.sin(yaw);
			double z = -dx * Math.sin(yaw) + dz * Math.cos(yaw);
			double low = Math.max(who.y + (sits ? 0.62 : 0.25), thing.y + box.minY);
			double high = Math.min(who.y + who.def.height() * 0.8, thing.y + box.maxY);

			if (x > box.minX + 0.08 && x < box.maxX - 0.08 && z > box.minZ + 0.08 && z < box.maxZ - 0.08 && high - low > 0.2 && TOLD.add("inside " + who.key() + thing.key())) {
				SaberCraft.LOGGER.info("INSIDE {} is in {} ({}) {}", who.key(), thing.key(), thing.variant, String.format(Locale.ROOT, "(%.2f %.2f %.2f, %s %s, %.1f m)", who.x, who.y, who.z, who.pose, who.act(), who.distance));
			}
		}
	}

	/** Whether that height of an actor is in the picture with nothing before it. */
	private static boolean seen(Minecraft client, ActorView actor, double up) {
		var camera = client.gameRenderer.mainCamera();
		Vec3 point = Vec3.atLowerCornerOf(ActorScene.origin()).add(actor.x, actor.y + up, actor.z);
		Vec3 way = point.subtract(camera.position());
		double far = way.length();

		if (far > FAR || far < 0.05) {
			return false;
		}

		Vec3 ahead = new Vec3(camera.forwardVector());
		Vec3 left = new Vec3(camera.leftVector());
		Vec3 above = new Vec3(camera.upVector());
		double deep = way.dot(ahead);

		if (deep < 0.05) {
			return false;
		}

		double tall = Math.tan(Math.toRadians(camera.getFov() * 0.5));
		double wide = tall * client.getWindow().getWidth() / client.getWindow().getHeight();

		// (The bars take a little of the height.)
		if (Math.abs(way.dot(left)) / deep > wide || Math.abs(way.dot(above)) / deep > tall * 0.8) {
			return false;
		}

		return client.level.clip(new ClipContext(camera.position(), point.subtract(way.scale(Math.min(0.4, far * 0.5) / far)), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, client.player)).getType() == HitResult.Type.MISS;
	}

	private static void tell(Film film, String where, String what) {
		String key = film.id + where + what.replaceAll("\\(.*", "");

		if (TOLD.add(key)) {
			SaberCraft.LOGGER.info("FILM {} {}: {}", film.id, where, what);
		}
	}
}
