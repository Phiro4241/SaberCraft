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

		turns(client, film);

		if (film == null) {
			if (client.player.tickCount % 40 == 0) {
				ActorScene.actors().forEach(actor -> settled(client, actor));
				ActorScene.actors().forEach(FilmWatch::inside);
			}

			return;
		}

		int age = FilmPlayer.ageForTest();
		swings(film);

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

	private static float headed = Float.NaN;
	private static double circle;
	private static int turning;
	private static int still;

	/** The eye itself, film or not: every turn of more than a third of a circle in one go is told ({@code TURN}), with what was going on. */
	private static void turns(Minecraft client, Film film) {
		float yaw = client.gameRenderer.mainCamera().yRot();
		float step = Float.isNaN(headed) ? 0.0F : net.minecraft.util.Mth.wrapDegrees(yaw - headed);
		headed = yaw;

		if (Math.abs(step) > 0.4F && Math.abs(step) < 60.0F && (circle == 0.0 || Math.signum(step) == Math.signum(circle))) {
			circle += step;
			turning++;
			still = 0;
			return;
		}

		if (circle != 0.0 && (Math.abs(step) >= 0.4F || ++still > 3)) {
			if (Math.abs(circle) > 100.0) {
				SaberCraft.LOGGER.info("TURN {} degrees in {} ticks; film {}, screen {}, at {}", Math.round(circle), turning, film == null ? "none" : film.id + " shot " + FilmPlayer.shotForTest(),
						client.gui.screen() == null ? "none" : client.gui.screen().getClass().getSimpleName(), client.player.position().subtract(Vec3.atLowerCornerOf(ActorScene.origin())));
			}

			circle = 0.0;
			turning = 0;
			still = 0;
		}
	}

	private static String swung = "";
	private static Vec3 way = Vec3.ZERO;
	private static double turned;
	private static double most;
	private static double round;
	private static double least;
	private static double widest;

	/**
	 * How the camera turns within one picture, from tick to tick: one that goes round by more than a third of a circle, or whips round
	 * (over an actor that passes right above or beside it), makes people dizzy and is told ({@code SWING}).
	 */
	private static void swings(Film film) {
		var camera = FilmPlayer.camera(0.0F);
		String now = film.id + " shot " + FilmPlayer.shotForTest();

		if (!now.equals(swung) || camera == null) {
			if (!swung.isEmpty() && (most > 5.0 || widest - least > 100.0 || turned > 130.0)) {
				SaberCraft.LOGGER.info("SWING {}: turns {} degrees in all, {} a tick at most, its heading goes over {}", swung, Math.round(turned), Math.round(most * 10.0) / 10.0, Math.round(widest - least));
			}

			swung = camera == null ? "" : now;
			way = Vec3.ZERO;
			turned = 0.0;
			most = 0.0;
			round = 0.0;
			least = 0.0;
			widest = 0.0;
		}

		if (camera == null) {
			return;
		}

		Vec3 to = Vec3.directionFromRotation(camera.pitch(), camera.yaw());

		if (way != Vec3.ZERO) {
			double angle = Math.toDegrees(Math.acos(Math.clamp(way.dot(to), -1.0, 1.0)));
			turned += angle;
			most = Math.max(most, angle);
			round += Math.toDegrees(Math.atan2(way.z * to.x - way.x * to.z, way.x * to.x + way.z * to.z));
			least = Math.min(least, round);
			widest = Math.max(widest, round);

			if (System.getenv("VOYAGE_CAM") != null) {
				SaberCraft.LOGGER.info("CAM {} {} yaw {} pitch {} turned {} at {}", now, FilmPlayer.ageForTest(), camera.yaw(), camera.pitch(), angle, camera.position().subtract(Vec3.atLowerCornerOf(ActorScene.origin())));
			}
		}

		way = to;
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
