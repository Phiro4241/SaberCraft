package com.phiro.sabercraft.client.voyage;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.droid.DroidClient;
import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshPainter;
import com.phiro.sabercraft.client.render.ShaderCompat;
import com.phiro.sabercraft.client.story.StoryClient;
import com.phiro.sabercraft.client.voyage.figure.Figures;
import com.phiro.sabercraft.client.voyage.figure.Moves;
import com.phiro.sabercraft.interior.Crew;
import com.phiro.sabercraft.network.StoryFiguresPayload;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.voyage.Actor;

/**
 * Phase 34: the people aboard the walkable ships, those of the first chapter and the crews one meets
 * outside a story, with the bodies, clothes and manners of the second chapter's: they shift their
 * weight, look up, work with both hands, speak with them, aim with the shoulder, reel from a hit
 * and fall away from it. Where they are, which way they look and what they are about is told by
 * others (the story's server, a crew's round); here it becomes an {@link ActorView} for each, kept
 * from frame to frame.
 */
public final class ShipFolk {
	/** Nobody is darker than in that block light (as the rooms themselves, {@code InteriorScene}). */
	private static final int LEAST = 7;
	/** So long after a shot the rifle still kicks (ticks). */
	private static final float KICK = 7.0F;
	/** Whoever was not drawn for so long is forgotten (ticks). */
	private static final double FORGOTTEN = 100.0;

	/** One of them, from frame to frame. */
	private static final class One {
		final ActorView view;
		String act = "";
		double actAt;
		int react;
		double reactAt;
		float reactYaw;
		double seen = Double.NaN;
		/** How far the last shot was wound up, when it fell. */
		float wound;
		double shot = -1000.0;

		One(ActorView view) {
			this.view = view;
		}
	}

	private static final Map<Long, One> ALL = new HashMap<>();
	private static double cleaned;

	private ShipFolk() {
	}

	/** What somebody is about, in the words of the second chapter's figures. */
	private record Doing(Actor.Pose pose, String act, String held, int flags, float progress, int react) {
	}

	// --- The first chapter's ------------------------------------------------------------------------------

	/** Somebody of the story: where the server says they are, doing what it says. {@code trooper}: in a trooper's armour, whoever it is. */
	public static void person(MeshBuilder b, Level level, BlockPos origin, StoryClient.Pose pose, String kind, double clock) {
		StoryFiguresPayload.Fig fig = pose.fig();
		One one = one(fig.id(), origin, look(fig, kind));
		boolean down = "down".equals(fig.pose());
		float windup = (fig.windup() & 31) / 31.0F;

		if (one.wound > 0.6F && fig.windup() == 0 && !down && fig.reactKind() == 0) {
			one.shot = clock;
		}

		one.wound = fig.windup() == 0 ? 0.0F : windup;
		Doing doing = doing(fig, kind, down, clock - one.shot < KICK);
		float pitch = 0.0F;

		if ((fig.flags() & StoryFiguresPayload.TALKS) != 0 || (fig.flags() & StoryFiguresPayload.HOSTILE) != 0) {
			pitch = toEyes(origin, pose);
		}

		show(b, level, origin, one, doing, pose.x(), pose.y(), pose.z(), pose.yaw(), pose.head(), pitch, 0.0F, fig.speed() / 20.0F, fig.health() / 255.0F, LEAST, clock);
	}

	/** One of the story's two droids where it waits until it is freed ({@code look}: who it is; {@code roll}: lying askew, degrees). */
	public static void waiting(MeshBuilder b, Level level, BlockPos origin, StoryClient.Pose pose, String look, float roll, double clock) {
		StoryFiguresPayload.Fig fig = pose.fig();
		One one = one(fig.id(), origin, look);
		int talks = StoryClient.talking(fig.speaker());
		Doing doing = new Doing(Actor.Pose.STAND, talks == 2 ? "talk" : talks == 1 ? "listen" : "", "", talks > 0 ? VoyageActorsPayload.ADDRESSED : 0, 0.0F, 0);
		show(b, level, origin, one, doing, pose.x(), pose.y(), pose.z(), pose.yaw(), pose.head(), toEyes(origin, pose), roll, 0.0F, 1.0F, LEAST, clock);
	}

	/** A droid that goes with the player: its picture, and how far its zero is from the droid's own place. */
	public record Drive(MeshPainter painter, Vec3 off, float seconds) {
		public void submit(PoseStack pose, SubmitNodeCollector collector) {
			pose.pushPose();
			pose.translate(this.off.x, this.off.y, this.off.z);
			this.painter.submit(collector, pose, this.seconds, ShaderCompat.renderingShadowPass());
			pose.popPose();
		}
	}

	/**
	 * A droid that goes with a player.
	 *
	 * @param look  who it is, as the second chapter's figures are called
	 * @param event what it does just now, as {@link DroidClient} names it (0: nothing)
	 * @param head  where its head is turned (degrees, as its body)
	 */
	public static @Nullable Drive drive(Entity droid, String look, Vec3 at, float yaw, float head, float headPitch, byte event, float partial) {
		if (!(droid.level() instanceof ClientLevel level)) {
			return null;
		}

		// (What is drawn has its zero near the droid, and keeps it while the droid drives about: it watches its own way.)
		BlockPos origin = new BlockPos(Mth.floor(at.x / 64.0) * 64, Mth.floor(at.y / 64.0) * 64, Mth.floor(at.z / 64.0) * 64);
		double clock = level.getGameTime() + partial;
		float speed = (float) Math.sqrt(Mth.square(droid.getX() - droid.xo) + Mth.square(droid.getZ() - droid.zo));
		// (Aboard a ship nobody is darker than its rooms.)
		int light = com.phiro.sabercraft.interior.ShipInteriors.isInterior(level) ? LEAST : 0;
		MeshPainter painter = new MeshPainter();
		show(painter.pen(), level, origin, one(droid.getId() + 100_000, BlockPos.ZERO, look), doing(look, event), at.x - origin.getX(), at.y - origin.getY(), at.z - origin.getZ(), yaw, head, headPitch, 0.0F,
				speed, 1.0F, light, clock);
		painter.light(level, origin, light);
		return new Drive(painter, Vec3.atLowerCornerOf(origin).subtract(at), (float) (clock % 72000.0) / 20.0F);
	}

	/** What a droid does with its body when it talks, does what it can do, or works on something. */
	private static Doing doing(String look, byte event) {
		boolean legs = look.equals("c3po") || look.equals("k2so") || look.equals("b1");
		String act = switch (event) {
			case DroidClient.TALK -> legs ? "wave" : "talk";
			case DroidClient.ABILITY -> switch (look) {
				case "b1", "k2so" -> "aim";
				case "c3po" -> "handsup";
				case "probe" -> "lookout";
				case "r2d2", "r2v7" -> "open";
				default -> "sing";
			};
			case DroidClient.WORK -> look.equals("m31") || look.equals("mouse") ? "type" : "weld";
			default -> "";
		};
		return new Doing(Actor.Pose.STAND, act, look.equals("b1") ? "rifle" : look.equals("k2so") && event == DroidClient.ABILITY ? "pistol" : "", 0, 0.0F, 0);
	}

	/** A droid in a menu's picture: the pen's zero is where it stands. {@code walks}: blocks a second. */
	public static void picture(MeshBuilder b, String look, byte event, float walks, float head, double clock) {
		One one = one(-7, BlockPos.ZERO, look);
		show(b, null, BlockPos.ZERO, one, doing(look, event), 0.0, 0.0, 0.0, 0.0F, head, 0.0F, 0.0F, walks / 20.0F, 1.0F, 0, clock);
	}

	/**
	 * The one who fights with a saber: her hands and how she leans and crouches are worked out by what
	 * she holds ({@code led}, see {@link Moves#LED}).
	 */
	public static void led(MeshBuilder b, Level level, BlockPos origin, StoryClient.Pose pose, String kind, float yaw, float head, float roll, float[] led, double clock) {
		StoryFiguresPayload.Fig fig = pose.fig();
		One one = one(fig.id(), origin, look(fig, kind));
		// (Into and out of it smoothly, not in one frame.)
		float passed = Double.isNaN(one.seen) ? 20.0F : (float) Mth.clamp(clock - one.seen, 0.0, 4.0);
		float[] memory = one.view.memory;
		boolean fresh = memory[Moves.LED] == 0.0F;
		memory[Moves.LED] = 1.0F;
		System.arraycopy(led, Moves.LED_LOW, memory, Moves.LED_LOW, 3);

		for (int i = 0; i < 2; i++) {
			int o = Moves.LED_HAND + i * 4;

			if (led[o] > 0.0F) {
				// (From nothing it is there at once if it was not led at all: the blend of a new act covers it.)
				memory[o] = fresh ? 1.0F : Math.min(1.0F, memory[o] + passed / 5.0F);
				System.arraycopy(led, o + 1, memory, o + 1, 3);
			} else {
				memory[o] = Math.max(0.0F, memory[o] - passed / 5.0F);
			}
		}

		int talks = StoryClient.talking(fig.speaker());
		Doing doing = new Doing(Actor.Pose.STAND, talks == 2 ? "speaks" : "", "", VoyageActorsPayload.LED | VoyageActorsPayload.ENEMY, 0.0F, 0);
		show(b, level, origin, one, doing, pose.x(), pose.y(), pose.z(), yaw, head, toEyes(origin, pose), roll, fig.speed() / 20.0F, 1.0F, LEAST, clock);
	}

	/** Where the lamp under somebody's rifle is (the plot's own coordinates), or null when they are not drawn. */
	public static @Nullable Vec3 lamp(BlockPos origin, int id) {
		One one = ALL.get(key(id, origin));
		return one == null ? null : Figures.held(one.view, 0.0F, -0.023F, 0.34F);
	}

	private static Doing doing(StoryFiguresPayload.Fig fig, String kind, boolean down, boolean kicks) {
		boolean trooper = Crew.TROOPER.equals(kind);
		boolean hostile = (fig.flags() & StoryFiguresPayload.HOSTILE) != 0;
		boolean armed = (fig.flags() & StoryFiguresPayload.ARMED) != 0;
		boolean lamp = (fig.flags() & StoryFiguresPayload.LAMP) != 0;
		int flags = hostile ? VoyageActorsPayload.ENEMY : 0;
		String held = trooper ? lamp ? "lamprifle" : "rifle" : armed ? "pistol" : Crew.GUARD.equals(kind) ? "pike" : "";
		int react = switch (fig.reactKind()) {
			case 1 -> 1;
			case 2 -> 2;
			case 3, 4 -> 3;
			default -> 0;
		};

		if (down) {
			return new Doing(Actor.Pose.DOWN, "", held, flags, 0.0F, react);
		}

		if (fig.reactKind() == 5) {
			return new Doing(Actor.Pose.STAND, "comlink", held, flags, 0.0F, 0);
		}

		if (hostile && (trooper || armed)) {
			String act = fig.windup() > 0 ? "aim" : kicks ? "fire" : fig.speed() > 0.05F ? "" : "ready";
			return new Doing(Actor.Pose.STAND, act, held, flags, 0.0F, react);
		}

		int talks = StoryClient.talking(fig.speaker());

		if ((fig.flags() & StoryFiguresPayload.TALKS) != 0 && talks > 0) {
			flags |= VoyageActorsPayload.ADDRESSED;
		}

		boolean sits = Crew.SIT.equals(fig.pose());
		String act = talks == 2 ? "talk" : talks == 1 ? "listen" : work(fig.pose(), kind, fig.speaker(), fig.id(), fig.x(), fig.z());

		if (fig.stage() >= 2 && trooper) {
			// (Somebody who has seen something has the rifle up.)
			act = "guard";
		}

		return new Doing(sits ? Actor.Pose.SIT : Actor.Pose.STAND, fig.speed() > 0.05F ? "" : act, held, flags, 0.0F, react);
	}

	/** What their hands do at what they have been set to do. */
	private static String work(String pose, String kind, String role, int seed, double x, double z) {
		return switch (pose) {
			case Crew.WORK -> switch (kind) {
				case Crew.WOOKIEE -> "repair";
				case Crew.REBEL -> "tinker";
				default -> role.equals("quartermaster") ? "write" : role.equals("maintenance") ? "weld" : "type";
			};
			case Crew.SIT -> switch (role) {
				case "pit", "flight_control", "dax" -> "type";
				default -> "";
			};
			case Crew.TALK -> "listen";
			default -> "";
		};
	}

	/** What somebody of the first chapter looks like in the second one's clothes. */
	private static String look(StoryFiguresPayload.Fig fig, String kind) {
		if (Crew.TROOPER.equals(kind)) {
			// (Only real guards have a sergeant's shoulder or a pack: a friend in a borrowed armour does not.)
			return "storm:" + (fig.speaker().equals("kestrel") ? 2 : trooper(fig.id()));
		}

		return switch (fig.speaker()) {
			case "kestrel", "mira", "dax", "rorrak", "hale" -> fig.speaker();
			case "prisoner" -> "tamsin:cell";
			default -> "shadow".equals(fig.kind()) ? "shadow" : look(kind, fig.id() * 7 + 3);
		};
	}

	private static int trooper(int seed) {
		return Math.floorMod(seed * 7 + 2, 40);
	}

	/** Somebody of a ship's crew. */
	private static String look(String kind, int seed) {
		int n = Math.floorMod(seed, 24);

		return switch (kind) {
			case Crew.TROOPER -> "storm:" + trooper(seed);
			case Crew.TECH -> "tech:" + n;
			case Crew.PILOT -> "ace:" + n;
			case Crew.GUARD -> "honour";
			case Crew.ADMIRAL -> "admiral";
			case Crew.SMUGGLER -> "dax";
			case Crew.WOOKIEE -> "rorrak";
			case Crew.REBEL -> "kestrel";
			// (The number's halves, by four, are the colour of an officer's cloth.)
			case Crew.OFFICER_OLIVE -> "officer:" + (2 + n % 2 + n / 2 % 6 * 8);
			case Crew.OFFICER_BLACK -> "officer:" + (4 + n % 2 + n / 2 % 6 * 8);
			default -> "officer:" + (n % 2 + n / 2 % 6 * 8 + (n % 3 == 0 ? 6 : 0));
		};
	}

	// --- A ship's crew outside a story ------------------------------------------------------------------------

	/** The crew of a ship one walks about in, each on its round. */
	public static void crew(MeshBuilder b, Level level, BlockPos origin, List<Crew> crew, double clock) {
		int index = 0;

		for (Crew one : crew) {
			index++;
			double[] at = one.where(clock);
			int seed = index * 7 + Mth.floor(one.x() * 3.0 + one.z() * 5.0);
			boolean walks = !one.path().isEmpty();
			String look = one.role().equals("rebel") ? "mira" : look(one.kind(), seed);
			String held = Crew.TROOPER.equals(one.kind()) ? "rifle" : Crew.GUARD.equals(one.kind()) ? "pike" : "";
			boolean sits = Crew.SIT.equals(one.pose());
			String act = walks ? "" : one.role().equals("conference") || one.role().equals("army") || Crew.TALK.equals(one.pose()) ? turns(one, seed, clock)
					: work(one.pose(), one.kind(), one.role(), seed, one.x(), one.z());
			Doing doing = new Doing(sits ? Actor.Pose.SIT : Actor.Pose.STAND, act, held, 0, 0.0F, 0);
			float yaw = (float) at[3];
			float head = yaw;
			float pitch = 0.0F;
			Vec3 eyes = eyes(origin);

			if (eyes != null && !walks) {
				// (Whom one walks past looks up.)
				double dx = eyes.x - at[0];
				double dz = eyes.z - at[2];
				double far = Math.sqrt(dx * dx + dz * dz);
				float turn = Mth.wrapDegrees((float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG) - yaw);

				if (far < 4.0 && Math.abs(turn) < 70.0F && Math.abs(eyes.y - at[1] - 1.5) < 1.5) {
					head = yaw + turn;
					pitch = (float) (-Mth.atan2(eyes.y - at[1] - (sits ? 1.2 : 1.55), Math.max(0.6, far)) * Mth.RAD_TO_DEG);
				}
			}

			show(b, level, origin, one(-index, origin, look), doing, at[0], at[1], at[2], yaw, head, pitch, 0.0F, walks ? (float) one.speed() / 20.0F : 0.0F, 1.0F, LEAST, clock);
		}
	}

	/** Two who talk: now this one, now the other (they face each other). */
	private static String turns(Crew one, int seed, double clock) {
		boolean east = Mth.wrapDegrees(one.yaw()) < 0.0F;
		return (Mth.floor(clock / 130.0) % 2 == 0) == east ? "talk" : Mth.floor(clock / 130.0) % 3 == 0 ? "nod" : "listen";
	}

	// --- All of them --------------------------------------------------------------------------------------------

	private static long key(int id, BlockPos origin) {
		return origin.asLong() * 31L + id;
	}

	private static One one(int id, BlockPos origin, String look) {
		One one = ALL.get(key(id, origin));

		if (one == null || !one.view.def.look().equals(look)) {
			VoyageActorsPayload.Def def = new VoyageActorsPayload.Def(-1000 - Math.abs(id) * 2 - (id < 0 ? 1 : 0), "folk" + id, look, "", 1.0F, 0.3F, 1.8F);
			one = new One(new ActorView(def, snap(def.id(), 0.0, 0.0, 0.0, new Doing(Actor.Pose.STAND, "", "", 0, 0.0F, 0), 0, 0, 0.0F, 1.0F), 0L));
			ALL.put(key(id, origin), one);
		}

		return one;
	}

	private static VoyageActorsPayload.Snap snap(int id, double x, double y, double z, Doing doing, int actAge, int reactAge, float reactYaw, float health) {
		return new VoyageActorsPayload.Snap(id, (float) x, (float) y, (float) z, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (byte) doing.pose().ordinal(), doing.act(), actAge, doing.held(), (byte) 0, doing.flags(), 0,
				doing.progress(), (byte) doing.react(), reactAge, reactYaw, health);
	}

	private static void show(MeshBuilder b, @Nullable BlockAndLightGetter level, BlockPos origin, One one, Doing doing, double x, double y, double z, float yaw, float head, float headPitch, float roll, float speed, float health,
			int light, double clock) {
		ActorView view = one.view;
		float passed = Double.isNaN(one.seen) ? 0.0F : (float) Mth.clamp(clock - one.seen, 0.0, 4.0);
		boolean first = Double.isNaN(one.seen) || clock - one.seen > 40.0 || clock < one.seen;
		one.seen = clock;

		if (!doing.act().equals(one.act) || first) {
			one.act = doing.act();
			one.actAt = first ? clock - 200.0 : clock;
		}

		if (doing.react() != one.react || doing.pose() == Actor.Pose.DOWN && view.pose != Actor.Pose.DOWN) {
			one.react = doing.react();
			one.reactAt = clock;
			Vec3 from = eyes(origin);
			// (Struck from where the player is.)
			one.reactYaw = from == null ? yaw : (float) (Mth.atan2(-(from.x - x), from.z - z) * Mth.RAD_TO_DEG);
		}

		if (clock < one.actAt || clock < one.reactAt) {
			one.actAt = clock;
			one.reactAt = clock - 200.0;
		}

		view.x = x;
		view.y = y;
		view.z = z;
		view.yaw = yaw;
		view.head = head;
		view.headPitch = headPitch;
		view.roll = roll;
		// (Falling while the reaction lasts counts as being struck down, not as lying there by itself.)
		int react = doing.pose() == Actor.Pose.DOWN && clock - one.reactAt < 30.0 && !first ? 2 : doing.react();
		VoyageActorsPayload.Snap snap = snap(view.id, x, y, z, react == doing.react() ? doing : new Doing(doing.pose(), doing.act(), doing.held(), doing.flags(), doing.progress(), react), 0, 0, one.reactYaw,
				health);

		if (first) {
			view.pose = doing.pose();
			view.poseBefore = view.pose;
			view.kept = null;
		}

		view.receive(snap, (long) clock);
		view.share = 1.0F;
		float legs = view.legs(speed, passed, false);
		view.speed = first ? legs : view.speed + (legs - view.speed) * Math.min(1.0F, passed * 0.35F);
		view.walked += view.speed * passed;
		view.time = (float) (clock % 72000.0) / 20.0F;
		view.actAge = (float) (clock - one.actAt);
		view.reactAge = (float) (clock - one.reactAt);
		view.poseIn = Math.min(1.0F, view.poseIn + passed / 9.0F);
		Vec3 eye = level == null ? new Vec3(0.0, 1.0, 3.0) : Minecraft.getInstance().gameRenderer.mainCamera().position().subtract(origin.getX(), origin.getY(), origin.getZ());
		// (In a menu's picture it is always near.)
		view.distance = level == null ? 3.0 : eye.distanceTo(new Vec3(x, y + 1.0, z));

		// (Whoever is out of the picture need not be drawn; but a lamp in their hand may shine into it from there.)
		if (level == null || doing.held().equals("lamprifle") || InteriorScene.before(origin, x, y, z, 1.8, 3.4)) {
			Vec3 before = ActorScene.eye();
			ActorScene.eye(eye);
			Figures.level(level, origin, light);
			Figures.dimmed(false);
			ActorScene.draw(b, view, view.distance < 22.0 ? 2 : view.distance < 52.0 ? 1 : 0);
			ActorScene.eye(before);
			b.layer(MeshBuilder.Layer.SOLID).worldLight().white().anim(0).twoSided(false);
		}

		if (clock - cleaned > FORGOTTEN || clock < cleaned) {
			cleaned = clock;

			for (Iterator<One> all = ALL.values().iterator(); all.hasNext();) {
				One other = all.next();

				if (Math.abs(clock - other.seen) > FORGOTTEN) {
					all.remove();
				}
			}
		}
	}

	/** Where the player's eyes are, in that plot's own coordinates. */
	private static @Nullable Vec3 eyes(BlockPos origin) {
		Minecraft client = Minecraft.getInstance();
		return client.player == null ? null : client.player.getEyePosition(client.getDeltaTracker().getGameTimeDeltaPartialTick(false)).subtract(origin.getX(), origin.getY(), origin.getZ());
	}

	/** How far somebody who looks at the player lifts or lowers the head for it (degrees, + down); 0 when they look elsewhere. */
	private static float toEyes(BlockPos origin, StoryClient.Pose pose) {
		Vec3 eyes = eyes(origin);

		if (eyes == null) {
			return 0.0F;
		}

		double dx = eyes.x - pose.x();
		double dz = eyes.z - pose.z();
		float way = (float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG);

		if (Math.abs(Mth.wrapDegrees(way - pose.head())) > 25.0F) {
			return 0.0F;
		}

		double high = pose.y() + (Crew.SIT.equals(pose.fig().pose()) ? 1.2 : 1.58);
		return Mth.clamp((float) (-Mth.atan2(eyes.y - high, Math.max(0.5, Math.sqrt(dx * dx + dz * dz))) * Mth.RAD_TO_DEG), -40.0F, 40.0F);
	}

	/** Only for tests: what somebody of the story is drawn as and does just now: look, act, held, pose. */
	public static String @Nullable [] forTest(BlockPos origin, int id) {
		One one = ALL.get(key(id, origin));
		return one == null ? null : new String[] {one.view.def.look(), one.view.act(), one.view.held(), one.view.pose.name()};
	}
}
