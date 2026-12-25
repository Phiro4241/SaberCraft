package com.phiro.sabercraft.client.voyage.quest;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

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
		ActorModels.add("thing", 64.0F, 2.2F, (b, a, detail) -> thing(b, a));
		ActorModels.add("carve", 48.0F, 1.2F, (b, a, detail) -> carve(b, a));
		ActorModels.add("harpoon", 64.0F, 2.6F, (b, a, detail) -> harpoon(b));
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
			CarvedNames.draw(b, a.variant.substring(0, cut), Integer.parseInt(a.variant.substring(cut + 1)), Mth.clamp(a.progress(), 0.0F, 1.0F), -0.45);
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
