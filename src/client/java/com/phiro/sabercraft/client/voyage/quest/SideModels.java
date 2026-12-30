package com.phiro.sabercraft.client.voyage.quest;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.planet.FogSea;
import com.phiro.sabercraft.client.planet.OsmaraClient;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.planet.prop.CarvedNames;
import com.phiro.sabercraft.client.voyage.ActorModels;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.vehicle.RideClient;

/**
 * Phase 34: what the side quests need as actors.
 *
 * <p>{@code line:<from>><to>}: a rope between two actors ({@code ride}: the bow of the player's
 * boat); progress 0 hangs slack, 1 is as taut as it gets. {@code fogglow:<colour>[:<lights>[:<apart>]]}:
 * lights that swim in the fog, in a row from its place backwards; progress: how bright.
 * {@code hatch}: the lit door of a ship in the fog, its ramp down (progress 1) or shut (0).
 * {@code carried:<prop>[:<variant>[:x:y:z:yaw]]}: a prop in the player's own arms, wherever its actor is; on the way there from that place while its progress is less than 1.
 * {@code droidarms:<0|1>}: the arms of a loading droid before the player's eyes (1: the left one from
 * another droid); its state: 0 idle, 1 carrying, 2 on a rope, 3 on a rope with one arm, 4 held out;
 * its progress: how far the rope is pulled in.
 * {@code thing:<what>[:ghost]}: small things without a prop of their own (tin, slip, notebook, prints,
 * shroud, spade). {@code carve:<name>:<strokes>}: cuts on the free board of the names, the last one as far as progress says.
 */
final class SideModels {
	private static final int PIECES = 14;

	private SideModels() {
	}

	static void init() {
		ActorModels.add("line", 128.0F, 40.0F, (b, a, detail) -> line(b, a));
		ActorModels.add("fogglow", 160.0F, 30.0F, (b, a, detail) -> glow(a));
		ActorModels.add("hatch", 96.0F, 8.0F, (b, a, detail) -> hatch(b, a));
		ActorModels.add("carried", 64.0F, 8.0F, (b, a, detail) -> carried(b, a));
		ActorModels.add("droidarms", 64.0F, 8.0F, (b, a, detail) -> arms(b, a));
		ActorModels.add("thing", 64.0F, 2.2F, (b, a, detail) -> thing(b, a));
		ActorModels.add("carve", 48.0F, 1.2F, (b, a, detail) -> carve(b, a));
		ActorModels.add("harpoon", 64.0F, 2.6F, (b, a, detail) -> harpoon(b));
	}

	/** Looking south: the ramp comes down towards the south, 3.6 long. */
	private static void hatch(MeshBuilder b, ActorView a) {
		float down = Mth.clamp(a.progress(), 0.0F, 1.0F);
		b.push().layer(MeshBuilder.Layer.SOLID).worldLight().fit(InteriorAtlas.WHITE);
		// The hull: a dark belly that leans back above, a sill below.
		b.colour(0xFF59615F);
		b.box(-5.6, 0.3, -1.1, -1.35, 3.1, -0.1).box(1.35, 0.3, -1.1, 5.6, 3.1, -0.1).box(-5.6, 2.75, -1.1, 5.6, 4.6, -0.25);
		b.colour(0xFF4A5150).box(-5.2, 4.6, -1.8, 5.2, 5.6, -0.8).box(-7.2, 0.9, -1.6, -5.6, 4.0, -0.6).box(5.6, 0.9, -1.6, 7.2, 4.0, -0.6);
		b.colour(0xFF6E7774).box(-1.62, 0.3, -0.12, -1.35, 2.9, 0.06).box(1.35, 0.3, -0.12, 1.62, 2.9, 0.06).box(-1.62, 2.75, -0.12, 1.62, 3.0, 0.06);
		b.colour(0xFFA9583C).box(-5.6, 1.4, -0.099, -1.7, 1.62, -0.06).box(1.7, 1.4, -0.099, 5.6, 1.62, -0.06);

		// (Two legs.)
		for (double x : new double[] {-4.2, 4.2}) {
			b.colour(0xFF3B4140).box(x - 0.16, 0.0, -0.9, x + 0.16, 0.5, -0.5).box(x - 0.4, 0.0, -1.1, x + 0.4, 0.08, -0.3);
		}

		// Inside: a warm room with two benches, as far as one can see into it.
		if (down > 0.02F) {
			b.fullBright();
			b.colour(0xFFB98B52).box(-1.35, 0.35, -5.0, 1.35, 0.42, -0.1);
			b.colour(0xFFD9A868).box(-1.38, 0.35, -5.0, -1.33, 2.75, -0.1).box(1.33, 0.35, -5.0, 1.38, 2.75, -0.1);
			b.colour(0xFFFFE2AE).box(-1.35, 0.35, -5.05, 1.35, 2.75, -5.0).box(-1.35, 2.7, -5.0, 1.35, 2.75, -0.1);
			b.colour(0xFF7A5030).box(-1.33, 0.42, -4.8, -0.85, 0.84, -0.5).box(0.85, 0.42, -4.8, 1.33, 0.84, -0.5);
			b.worldLight();
		}

		// The ramp: hinged at the sill.
		b.push().translate(0.0F, 0.36F, 0.0F).rotateX(-90.0F + down * 96.0F);
		b.colour(0xFF7C8683).box(-1.3, -0.07, 0.0, 1.3, 0.0, 3.4);
		b.colour(0xFF565E5C);

		for (int i = 0; i < 7; i++) {
			b.box(-1.1, 0.0, 0.28 + i * 0.46, 1.1, 0.035, 0.34 + i * 0.46);
		}

		b.colour(0xFFC79A3C).box(-1.3, 0.0, 0.0, -1.2, 0.02, 3.4).box(1.2, 0.0, 0.0, 1.3, 0.02, 3.4);
		b.pop();
		b.white();
		b.pop();
	}

	private static void carried(MeshBuilder b, ActorView a) {
		var camera = net.minecraft.client.Minecraft.getInstance().gameRenderer.mainCamera();
		Vec3 eye = camera.position().subtract(Vec3.atLowerCornerOf(ActorScene.origin()));
		double yaw = Math.toRadians(camera.yRot());
		// (It sways a little, as whoever carries it does.)
		double sway = Math.sin(a.time * 2.1) * 0.012;
		Vec3 at = eye.add(-Math.sin(yaw) * 0.98, -1.32 + sway + Math.sin(Math.toRadians(-camera.xRot())) * 0.35, Math.cos(yaw) * 0.98);
		String[] parts = a.variant.split(":");
		float turned = camera.yRot();
		float in = Mth.clamp(a.progress(), 0.0F, 1.0F);

		if (in < 1.0F && parts.length > 5) {
			// (On its way from where it stood into the arms, or out of them to where it will stand.)
			float t = in * in * (3.0F - 2.0F * in);
			at = new Vec3(Double.parseDouble(parts[2]), Double.parseDouble(parts[3]), Double.parseDouble(parts[4])).lerp(at, t).add(0.0, Math.sin(Math.PI * t) * 0.2, 0.0);
			turned = Mth.rotLerp(t, Float.parseFloat(parts[5]), turned);
		}

		b.push().rotateY(a.yaw).translate((float) (at.x - a.x), (float) (at.y - a.y), (float) (at.z - a.z)).rotateY(-turned);
		var model = com.phiro.sabercraft.client.planet.PropModels.of(parts[0]);

		if (model != null) {
			model.draw(b, parts.length > 1 ? Integer.parseInt(parts[1]) : 0);
		}

		b.pop();
	}

	/** A point of the player's view (to the left, up, ahead), in the space of the actors. */
	private static Vec3 fromEye(float left, float up, float ahead) {
		var camera = net.minecraft.client.Minecraft.getInstance().gameRenderer.mainCamera();
		double yaw = Math.toRadians(camera.yRot());
		double pitch = Math.toRadians(camera.xRot() * PITCH);
		double y = up * Math.cos(pitch) - ahead * Math.sin(pitch);
		double z = up * Math.sin(pitch) + ahead * Math.cos(pitch);
		return camera.position().subtract(Vec3.atLowerCornerOf(ActorScene.origin())).add(Math.cos(yaw) * left - Math.sin(yaw) * z, y, Math.sin(yaw) * left + Math.cos(yaw) * z);
	}

	/** How far the arms go with the look up and down. */
	private static final float PITCH = 0.7F;
	/** Elbow and hand of the left arm (the right one mirrored) for each state. */
	private static final float[][] REACH = {{0.52F, -0.86F, 0.18F, 0.43F, -0.5F, 0.74F}, {0.6F, -0.8F, 0.25F, 0.5F, -0.62F, 0.92F}, {0.42F, -0.72F, 0.2F, 0.05F, -0.42F, 0.86F}, {0.42F, -0.72F, 0.2F, 0.05F, -0.42F, 0.86F}, {0.5F, -0.7F, 0.3F, 0.32F, -0.36F, 1.02F}};
	private static final float[] ARMS = new float[12];
	private static float armsAt;

	private static void arms(MeshBuilder b, ActorView a) {
		if (!net.minecraft.client.Minecraft.getInstance().options.getCameraType().isFirstPerson() || com.phiro.sabercraft.client.voyage.FilmPlayer.running()) {
			return;
		}

		int state = Mth.clamp(a.state(), 0, REACH.length - 1);
		float ease = 1.0F - (float) Math.exp(-Mth.clamp(a.time - armsAt, 0.0F, 0.3F) * 9.0F);
		armsAt = a.time;
		var camera = net.minecraft.client.Minecraft.getInstance().gameRenderer.mainCamera();
		Vec3 eye = camera.position().subtract(Vec3.atLowerCornerOf(ActorScene.origin()));
		b.push().rotateY(a.yaw).translate((float) (eye.x - a.x), (float) (eye.y - a.y), (float) (eye.z - a.z)).rotateY(-camera.yRot()).rotateX(camera.xRot() * PITCH);
		b.layer(MeshBuilder.Layer.SOLID).worldLight();

		for (int side = 0; side < 2; side++) {
			// (0: the left one.)
			float way = side == 0 ? 1.0F : -1.0F;
			float[] want = REACH[state].clone();

			if (state >= 2 && state <= 3) {
				// Hand over hand.
				float pull = Mth.sin(a.progress() * Mth.PI) * 0.26F;
				want[5] += side == 0 ? 0.12F - pull : pull - 0.1F;
				want[4] -= side == 0 ? 0.05F : 0.0F;

				if (state == 3 && side == 0) {
					want = new float[] {0.62F, -0.95F, 0.12F, 0.56F, -0.98F, 0.5F};
				}
			}

			for (int i = 0; i < 6; i++) {
				int at = side * 6 + i;
				ARMS[at] += (want[i] * (i % 3 == 0 ? way : 1.0F) - ARMS[at]) * ease;
			}

			int at = side * 6;
			arm(b, new Vector3f(ARMS[at], ARMS[at + 1], ARMS[at + 2]), new Vector3f(ARMS[at + 3], ARMS[at + 4], ARMS[at + 5]), side == 0 && a.variant.equals("1") ? 0xFFD9A032 : 0xFF4A8C84);
		}

		b.white();
		b.pop();
	}

	/** A forearm in its sleeve of sheet metal, a wrist, and a claw of three. */
	private static void arm(MeshBuilder b, Vector3f elbow, Vector3f hand, int paint) {
		Vector3f along = new Vector3f(hand).sub(elbow);
		float length = along.length();
		float yaw = (float) Math.toDegrees(Math.atan2(along.x, along.z));
		float pitch = (float) Math.toDegrees(Math.asin(Mth.clamp(-along.y / length, -1.0F, 1.0F)));
		b.push().translate(elbow.x, elbow.y, elbow.z).rotateY(yaw).rotateX(pitch);
		b.fit(InteriorAtlas.WHITE);
		b.colour(0xFF7E8286).box(-0.05, -0.05, 0.0, 0.05, 0.05, length - 0.02);
		b.colour(paint).box(-0.095, -0.09, 0.05, 0.095, 0.085, length - 0.2);
		b.colour(0xFFE9E1C9).box(-0.0965, -0.02, 0.1, 0.0965, 0.012, length - 0.26);
		b.colour(0xFF2C3034).box(-0.1, -0.095, length - 0.21, 0.1, 0.09, length - 0.185).box(-0.018, 0.085, 0.08, 0.018, 0.105, length - 0.24);
		b.colour(0xFF5D6266).box(-0.07, -0.06, length - 0.13, 0.07, 0.06, length - 0.05);
		b.colour(0xFF44494D).box(-0.075, 0.0, length - 0.05, -0.03, 0.035, length + 0.1).box(0.03, 0.0, length - 0.05, 0.075, 0.035, length + 0.1).box(-0.028, -0.06, length - 0.05, 0.028, -0.025, length + 0.08);
		b.colour(0xFF25282B).box(-0.07, -0.005, length + 0.085, -0.034, 0.0, length + 0.1).box(0.034, -0.005, length + 0.085, 0.07, 0.0, length + 0.1);
		b.pop();
	}

	private static void thing(MeshBuilder b, ActorView a) {
		String[] parts = a.variant.split(":");
		boolean ghost = parts.length > 1;
		b.push();

		if (ghost) {
			b.layer(MeshBuilder.Layer.HOLO);
		} else {
			b.layer(MeshBuilder.Layer.SOLID).worldLight();
		}

		b.fit(InteriorAtlas.WHITE);

		switch (parts[0]) {
			case "tin" -> {
				b.colour(0xFF7C8A88).box(-0.1, 0.0, -0.065, 0.1, 0.085, 0.065);
				b.colour(0xFF97A5A0).box(-0.105, 0.085, -0.07, 0.105, 0.1, 0.07);

				for (int i = 0; i < 11; i++) {
					// (Twenty-two notches, in two rows.)
					b.colour(0xFF39403E).box(-0.09 + i * 0.017, 0.1, -0.05, -0.086 + i * 0.017, 0.101, -0.012).box(-0.09 + i * 0.017, 0.1, 0.012, -0.086 + i * 0.017, 0.101, 0.05);
				}
			}
			case "slip" -> {
				b.colour(0xFFEDE3C8).box(-0.1, 0.0, -0.14, 0.1, 0.004, 0.14);

				for (int i = 0; i < 9; i++) {
					b.colour(0xFF5A5048).box(-0.08, 0.004, -0.11 + i * 0.025, 0.08 - (i * 37 % 5) * 0.014, 0.0045, -0.105 + i * 0.025);
				}
			}
			case "notebook" -> {
				b.colour(0xFF6A4632).box(-0.17, 0.0, -0.12, 0.17, 0.008, 0.12);
				b.colour(0xFFEDE3C8).box(-0.16, 0.008, -0.11, -0.004, 0.026, 0.11).box(0.004, 0.008, -0.11, 0.16, 0.022, 0.11);

				for (int i = 0; i < 8; i++) {
					b.colour(0xFF5A5048).box(-0.145, 0.026, -0.09 + i * 0.025, -0.03 - (i * 53 % 4) * 0.012, 0.0265, -0.085 + i * 0.025).box(0.02, 0.022, -0.09 + i * 0.025, 0.14 - (i * 29 % 4) * 0.012, 0.0225, -0.085 + i * 0.025);
				}
			}
			case "prints" -> {
				for (int i = 0; i < 9; i++) {
					double side = i % 2 == 0 ? 0.13 : -0.13;
					double z = i * 0.52 - 2.1;
					b.colour(0xFF4A3830).box(side - 0.05, 0.0, z, side + 0.05, 0.012, z + 0.17).box(side - 0.042, 0.0, z - 0.09, side + 0.042, 0.012, z - 0.02);
				}
			}
			case "shroud" -> {
				b.colour(ghost ? 0x78C4DCEC : 0xFFC8BCA0);
				b.pipe(0.2F, 8, -0.86F, 0.2F, 0.0F, -0.5F, 0.22F, 0.0F, 0.0F, 0.22F, 0.02F, 0.5F, 0.21F, 0.0F, 0.9F, 0.17F, 0.0F);
				b.colour(ghost ? 0xA0A0C0D8 : 0xFF8C8068);

				for (double x : new double[] {-0.55, -0.05, 0.42}) {
					b.box(x - 0.02, 0.0, -0.22, x + 0.02, 0.44, 0.22);
				}

				// The sleeve.
				b.colour(ghost ? 0xD03E8E5A : 0xFF2E7048).pipe(0.055F, 6, -0.3F, 0.26F, 0.16F, -0.26F, 0.16F, 0.3F, -0.2F, 0.03F, 0.36F);
			}
			case "cloth" -> {
				// Once green; a corner hangs over the edge.
				b.colour(0xFF5E7A5C).box(-0.21, 0.0, -0.17, 0.2, 0.012, 0.16);
				b.colour(0xFF6B886A).push().rotateY(24.0F).box(-0.17, 0.012, -0.12, 0.15, 0.03, 0.14).pop();
				b.colour(0xFF526C52).box(-0.23, 0.0, -0.05, -0.15, 0.05, 0.1).box(0.13, 0.0, -0.13, 0.22, 0.045, 0.03).box(-0.06, 0.0, 0.12, 0.09, 0.04, 0.2);
				b.colour(0xFF5E7A5C).box(-0.08, -0.16, 0.185, 0.07, 0.03, 0.2);
			}
			case "spade" -> {
				b.colour(ghost ? 0x90B8D0E0 : 0xFF8A6A48).pipe(0.022F, 6, 0.0F, 0.25F, 0.0F, 0.0F, 1.2F, 0.0F);
				b.pipe(0.02F, 5, -0.09F, 1.2F, 0.0F, 0.09F, 1.2F, 0.0F);
				b.box(-0.1, 0.0, -0.01, 0.1, 0.28, 0.01);
			}
			default -> {
			}
		}

		b.white();
		b.pop();
	}

	private static void carve(MeshBuilder b, ActorView a) {
		int cut = a.variant.indexOf(':');

		if (cut > 0) {
			b.push();
			CarvedNames.draw(b, a.variant.substring(0, cut), Integer.parseInt(a.variant.substring(cut + 1)), Mth.clamp(a.progress(), 0.0F, 1.0F), -0.391);
			b.pop();
		}
	}

	/** A harpoon that stands in the ground where somebody has thrust it. */
	private static void harpoon(MeshBuilder b) {
		b.push().rotateZ(9.0F).layer(MeshBuilder.Layer.SOLID).worldLight();
		b.colour(0xFF9A7A52).fit(CommonTiles.ROPE).pipe(0.026F, 6, 0.0F, 0.12F, 0.0F, 0.0F, 2.05F, 0.0F);
		b.colour(0xFFB8AC90).pipe(0.036F, 6, 0.0F, 1.0F, 0.0F, 0.0F, 1.28F, 0.0F);
		b.colour(0xFF9AA2A6).fit(com.phiro.sabercraft.client.interior.InteriorAtlas.WHITE).pipe(0.03F, 6, 0.0F, -0.2F, 0.0F, 0.0F, 0.32F, 0.0F);
		b.box(-0.09, 0.05, -0.012, 0.09, 0.09, 0.012);
		b.white();
		b.pop();
	}

	/** An end of a rope in the plot, null: not there now. */
	private static @Nullable Vec3 end(String name) {
		if (name.equals("ride")) {
			Vec3 bow = RideClient.bow(partial());
			return bow == null ? null : bow.subtract(Vec3.atLowerCornerOf(ActorScene.origin()));
		}

		if (name.equals("hands")) {
			// (In a droid's fists: see arms.)
			return fromEye(-0.02F, -0.42F, 0.95F);
		}

		ActorView a = ActorScene.actor(name);
		return a == null ? null : new Vec3(a.x, a.y + a.def.height() * 0.5, a.z);
	}

	private static float partial() {
		return net.minecraft.client.Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
	}

	private static void line(MeshBuilder b, ActorView a) {
		int cut = a.variant.indexOf('>');

		if (cut < 0) {
			return;
		}

		Vec3 from = end(a.variant.substring(0, cut));
		Vec3 to = end(a.variant.substring(cut + 1));

		if (from == null || to == null) {
			return;
		}

		from = from.subtract(a.x, a.y, a.z);
		to = to.subtract(a.x, a.y, a.z);
		float tight = Mth.clamp(a.progress(), 0.0F, 1.0F);
		double sag = (1.0 - tight) * (1.0 - tight) * from.distanceTo(to) * 0.28;
		// (Close to breaking it trembles.)
		double shiver = tight > 0.72F ? (tight - 0.72) * 0.16 * Math.sin(a.time * 44.0) : 0.0;
		float[] points = new float[(PIECES + 1) * 3];

		for (int i = 0; i <= PIECES; i++) {
			double t = i / (double) PIECES;
			double hang = 4.0 * t * (1.0 - t);
			points[i * 3] = (float) Mth.lerp(t, from.x, to.x);
			points[i * 3 + 1] = (float) (Mth.lerp(t, from.y, to.y) - hang * sag + hang * shiver * (i % 2 == 0 ? 1.0 : -1.0));
			points[i * 3 + 2] = (float) Mth.lerp(t, from.z, to.z);
		}

		b.push().rotateY(a.yaw);
		int red = (int) Mth.lerp(Math.max(0.0F, tight - 0.55F) / 0.45F, 0xD8, 0xF0);
		int green = (int) Mth.lerp(Math.max(0.0F, tight - 0.55F) / 0.45F, 0xC8, 0x70);
		int blue = (int) Mth.lerp(Math.max(0.0F, tight - 0.55F) / 0.45F, 0xA0, 0x48);
		b.layer(MeshBuilder.Layer.SOLID).worldLight().colour(0xFF000000 | red << 16 | green << 8 | blue).fit(CommonTiles.ROPE);
		b.pipe(0.035F, 5, points);
		b.white();
		b.pop();
	}

	private static void glow(ActorView a) {
		BlockPos origin = OsmaraClient.origin();

		if (origin == null || a.progress() <= 0.01F) {
			return;
		}

		String[] parts = a.variant.split(":");
		int colour = Integer.parseInt(parts[0], 16);
		int lights = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
		double apart = parts.length > 2 ? Double.parseDouble(parts[2]) : 6.0;
		double yaw = Math.toRadians(a.yaw);

		for (int i = 0; i < lights; i++) {
			// (It bends a little as it swims, and every light breathes on its own.)
			double back = i * apart;
			double side = Math.sin(a.time * 1.1 - i * 0.7) * 0.12 * back;
			double x = origin.getX() + a.x + Math.sin(yaw) * back + Math.cos(yaw) * side;
			double z = origin.getZ() + a.z - Math.cos(yaw) * back + Math.sin(yaw) * side;
			double breath = 0.82 + 0.18 * Math.sin(a.time * 2.2 + i * 1.9);
			FogSea.lamp(new Vec3(x, a.y, z), colour, a.progress() * breath);
		}
	}
}
