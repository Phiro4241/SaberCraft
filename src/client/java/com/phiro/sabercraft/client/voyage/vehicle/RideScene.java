package com.phiro.sabercraft.client.voyage.vehicle;

import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.planet.FogSea;
import com.phiro.sabercraft.client.planet.OsmaraClient;
import com.phiro.sabercraft.client.planet.Puffs;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.VoyageEffects;
import com.phiro.sabercraft.client.voyage.craft.Boats;
import com.phiro.sabercraft.client.voyage.craft.Speeder;
import com.phiro.sabercraft.voyage.vehicle.RideBody;

/** Phase 34: what is drawn of riding: the player's vehicle, its light on the ground, dust and wake, the gates of a race and the ghost of the best time. */
final class RideScene {
	private static final int LAMP = 0xFFC987;

	private RideScene() {
	}

	static void init() {
		ActorScene.layer(RideScene::draw);
	}

	/** Whether lamps burn: dusk, night, fog, storm. */
	static boolean dark(Vec3 at) {
		double hour = OsmaraClient.hour(1.0F);
		return hour < 6.6 || hour > 18.2 || OsmaraClient.weather(1.0F) > 0.35F || FogSea.depth(at, 1.0F) > -0.6;
	}

	/** Whoever rides along behind the player ({@code Vehicles.with}): there where the player's client has the speeder. */
	public static void pillion(float partial) {
		RideBody ride = RideClient.drawn();

		if (ride == null) {
			return;
		}

		if (ride.boat) {
			bow(ride, partial);
			return;
		}

		for (com.phiro.sabercraft.client.voyage.ActorView a : ActorScene.actors()) {
			if (com.phiro.sabercraft.client.voyage.VoyageClient.has("tmp.pillion." + a.key())) {
				Vec3 at = ride.pos(partial).subtract(Vec3.atLowerCornerOf(ActorScene.origin()));
				double yaw = Math.toRadians(ride.yaw(partial));
				double low = 1.0 - a.def.scale();
				a.x = at.x + Math.sin(yaw) * 0.58;
				a.y = at.y + low * 0.72 - Math.sin(Math.toRadians(ride.pitch(partial))) * -0.58;
				a.z = at.z - Math.cos(yaw) * 0.58;
				a.yaw = ride.yaw(partial);
				a.head = a.yaw;
				a.pitch = ride.pitch(partial);
				a.roll = ride.roll(partial);
				a.speed = 0.0F;
			}
		}
	}

	/** In a boat they stand in the bow and turn wherever the server has them look. */
	private static void bow(RideBody ride, float partial) {
		for (com.phiro.sabercraft.client.voyage.ActorView a : ActorScene.actors()) {
			if (com.phiro.sabercraft.client.voyage.VoyageClient.has("tmp.pillion." + a.key())) {
				Vec3 at = ride.pos(partial).add(RideClient.turned(new Vec3(0.0, 0.34, 1.25), ride.yaw(partial), ride.pitch(partial), ride.roll(partial)))
						.subtract(Vec3.atLowerCornerOf(ActorScene.origin()));
				a.x = at.x;
				a.y = at.y;
				a.z = at.z;
				a.roll = ride.roll(partial) * 0.5F;
				a.speed = 0.0F;
			}
		}
	}

	/** Whether the lamp in the bow is covered. */
	private static boolean dimmed() {
		return com.phiro.sabercraft.client.voyage.VoyageClient.has("tmp.boat.dark");
	}

	private static void draw(MeshBuilder b, float partial, Vec3 eye, Frustum frustum) {
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		RideBody ride = RideClient.drawn();
		Minecraft client = Minecraft.getInstance();
		float seconds = (client.level.getGameTime() % 72000L + partial) / 20.0F;

		if (ride != null) {
			Vec3 at = ride.pos(partial).subtract(corner);
			boolean mine = RideClient.body == ride;
			float bob = ride.boat || !mine ? 0.0F : 0.018F * (float) Math.sin(seconds * 3.1) * (1.0F - Math.min(1.0F, (float) ride.speed()));
			boolean lamp = mine && RideClient.lamp && dark(ride.pos());
			float power = mine ? Mth.lerp(partial, RideClient.power0, RideClient.power) : 0.0F;
			b.push().translate(at.x, at.y + bob, at.z).rotateY(-ride.yaw(partial)).rotateX(ride.pitch(partial)).rotateZ(ride.roll(partial));

			if (ride.boat) {
				Boats.fogboat(b, power, !dimmed(), 2, seconds, RideClient.steering(partial));
			} else {
				Speeder.steer = RideClient.steering(partial);
				Speeder.draw(b, RideClient.paint, power, lamp, 2, seconds);
				Speeder.steer = 0.0F;
			}

			b.pop();

			if (lamp || ride.boat && !dimmed()) {
				light(b, client.level, corner, ride, partial);
			}
		}

		gates(b, eye, seconds, partial);
		double[] ghost = RideGame.ghost(partial);

		if (ghost != null && new Vec3(ghost[0], ghost[1], ghost[2]).distanceTo(eye) > 3.5) {
			b.push().translate(ghost[0], ghost[1] - 0.07, ghost[2]).rotateY(-(float) ghost[3]);
			Speeder.ghost(b, seconds);
			b.pop();
		}
	}

	// --- The lamp ------------------------------------------------------------------------------------

	/** The beam in the air, and what it lights of the ground before it. */
	private static void light(MeshBuilder b, ClientLevel level, Vec3 corner, RideBody ride, float partial) {
		float yaw = ride.yaw(partial);
		float pitch = ride.pitch(partial);
		Vec3 lamp = ride.pos(partial).add(RideClient.turned(ride.boat ? Boats.LAMP : new Vec3(0.0, 0.96, 1.42), yaw, pitch, ride.roll(partial)));
		Vec3 way = Vec3.directionFromRotation(Mth.clamp(pitch + 7.0F, -30.0F, 40.0F), yaw);
		FogSea.beam(lamp, way, LAMP, ride.boat ? 2.2 : 1.6, 17.0F);

		if (!ride.boat) {
			pool(b, level, corner, lamp, yaw);
		}
	}

	/** Light on the tops and the faces of what stands in the beam. */
	private static void pool(MeshBuilder b, ClientLevel level, Vec3 corner, Vec3 lamp, float yaw) {
		double a = Math.toRadians(yaw);
		double fx = -Math.sin(a);
		double fz = Math.cos(a);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		b.layer(Layer.LIGHT).fullBright().fit(com.phiro.sabercraft.client.interior.InteriorAtlas.WHITE);
		int reach = 17;
		int x0 = Mth.floor(lamp.x + fx * reach * 0.5) - 10;
		int z0 = Mth.floor(lamp.z + fz * reach * 0.5) - 10;

		for (int x = x0; x <= x0 + 20; x++) {
			for (int z = z0; z <= z0 + 20; z++) {
				double along = (x + 0.5 - lamp.x) * fx + (z + 0.5 - lamp.z) * fz;

				if (along < 0.5 || along > reach + 1 || Math.abs(-(x + 0.5 - lamp.x) * fz + (z + 0.5 - lamp.z) * fx) > along * 0.42 + 1.6) {
					continue;
				}

				int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);

				if (top > lamp.y + 3 || top < lamp.y - 6) {
					continue;
				}

				pos.set(x, top - 1, z);
				BlockState state = level.getBlockState(pos);
				double high = state.getCollisionShape(level, pos).max(net.minecraft.core.Direction.Axis.Y);
				double y = (high > 0.0 ? top - 1 + high : top) + 0.012;
				int ground = state.getMapColor(level, pos).col;
				face(b, corner, lamp, fx, fz, ground, new Vec3(x, y, z), new Vec3(x + 1, y, z), new Vec3(x + 1, y, z + 1), new Vec3(x, y, z + 1), new Vector3f(0.0F, 1.0F, 0.0F));
			}
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	private static void face(MeshBuilder b, Vec3 corner, Vec3 lamp, double fx, double fz, int ground, Vec3 p, Vec3 q, Vec3 r, Vec3 s, Vector3f out) {
		float mean = (lit(lamp, fx, fz, p) + lit(lamp, fx, fz, q) + lit(lamp, fx, fz, r) + lit(lamp, fx, fz, s)) * 0.25F;

		if (mean < 0.012F) {
			return;
		}

		// (In smaller pieces, so that the edge of the light is round.)
		int n = 2;

		for (int i = 0; i < n; i++) {
			for (int k = 0; k < n; k++) {
				Vec3 c00 = corner(p, q, r, s, i / (double) n, k / (double) n);
				Vec3 c10 = corner(p, q, r, s, (i + 1) / (double) n, k / (double) n);
				Vec3 c11 = corner(p, q, r, s, (i + 1) / (double) n, (k + 1) / (double) n);
				Vec3 c01 = corner(p, q, r, s, i / (double) n, (k + 1) / (double) n);
				float l = lit(lamp, fx, fz, c00.add(c11).scale(0.5));

				if (l < 0.01F) {
					continue;
				}

				int red = Math.min(255, Math.round((LAMP >> 16 & 255) * l * (0.35F + 0.65F * (ground >> 16 & 255) / 255.0F)));
				int green = Math.min(255, Math.round((LAMP >> 8 & 255) * l * (0.35F + 0.65F * (ground >> 8 & 255) / 255.0F)));
				int blue = Math.min(255, Math.round((LAMP & 255) * l * (0.35F + 0.65F * (ground & 255) / 255.0F)));
				b.colour(red << 16 | green << 8 | blue);
				b.quad(f(c00, corner), f(c10, corner), f(c11, corner), f(c01, corner), 0, 0, 1, 1, out);
			}
		}
	}

	private static Vec3 corner(Vec3 p, Vec3 q, Vec3 r, Vec3 s, double u, double v) {
		return p.lerp(q, u).lerp(s.lerp(r, u), v);
	}

	private static Vector3f f(Vec3 v, Vec3 corner) {
		return new Vector3f((float) (v.x - corner.x), (float) (v.y - corner.y), (float) (v.z - corner.z));
	}

	/** How much of the lamp falls on a point, 0..1. */
	private static float lit(Vec3 lamp, double fx, double fz, Vec3 p) {
		double dx = p.x - lamp.x;
		double dz = p.z - lamp.z;
		double along = dx * fx + dz * fz;

		if (along < 0.3) {
			return 0.0F;
		}

		double beside = (-dx * fz + dz * fx) / (along * 0.36 + 0.5);
		double edge = Math.max(0.0, 1.0 - beside * beside);
		double near = Mth.clamp((along - 0.6) / 2.4, 0.0, 1.0);
		double far = Mth.clamp(1.0 - along / 17.0, 0.0, 1.0);
		return (float) (0.50 * edge * edge * near * far * far + 0.10 * edge * near * far);
	}

	// --- Gates ---------------------------------------------------------------------------------------

	private static void gates(MeshBuilder b, Vec3 eye, float seconds, float partial) {
		if (!RideGame.racing) {
			return;
		}

		for (int i = Math.max(0, RideGame.gate - 1); i < RideGame.GATES.size(); i++) {
			RideGame.Gate gate = RideGame.GATES.get(i);
			double distance = gate.at().distanceTo(eye);

			if (distance > 240.0) {
				continue;
			}

			boolean next = i == RideGame.gate;
			boolean passed = i < RideGame.gate;
			boolean last = i == RideGame.GATES.size() - 1;

			if (i > RideGame.gate + 2) {
				continue;
			}

			float strength = next ? 1.0F : passed ? Math.max(0.0F, 1.0F - (RideGame.gateAge + partial) / 14.0F) : 0.32F;

			if (i == 0 && RideGame.gate == 1 && RideGame.time < 60) {
				strength = 0.0F;
			}

			b.push().translate(gate.at().x, gate.at().y, gate.at().z).rotateY(-gate.yaw());
			gate(b, passed ? 0x8CF0A8 : last ? 0xF4F0E0 : 0xFFB458, strength, next, last, seconds, distance < 60.0 ? 2 : 1);
			b.pop();
		}
	}

	/** Two harbour buoys with a line of light between their masts; the last with flags. */
	private static void gate(MeshBuilder b, int colour, float strength, boolean next, boolean last, float seconds, int detail) {
		float half = 6.0F;
		float pulse = next ? 0.8F + 0.2F * (float) Math.sin(seconds * 5.0) : 0.8F;

		for (int side = -1; side <= 1; side += 2) {
			b.push().translate(side * half, 0.0, 0.0).rotateZ(side * -4.0F);
			b.layer(Layer.SOLID).worldLight().white();

			if (detail > 1) {
				b.fit(ShipsTiles.PONTOON).colour(0xC8553A).can(new Vector3f(0.0F, -0.4F, 0.0F), new Vector3f(0.0F, 0.8F, 0.0F), 0.62F, 0.46F, 10, 2.0F, false, true);
				b.fit(ShipsTiles.STRIPES).white().can(new Vector3f(0.0F, 0.4F, 0.0F), new Vector3f(0.0F, 0.26F, 0.0F), 0.47F, 0.40F, 10, 3.0F, false, true);
				b.fit(ShipsTiles.PLATE).box(-0.05, 0.6, -0.05, 0.05, 4.2, 0.05).box(-0.2, 4.1, -0.2, 0.2, 4.16, 0.2);
				b.pipe(0.025F, 4, -0.32F, 0.62F, 0.0F, -0.04F, 2.4F, 0.0F).pipe(0.025F, 4, 0.32F, 0.62F, 0.0F, 0.04F, 2.4F, 0.0F);
			}

			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(Puffs.shade(colour, 0.35F + 0.65F * strength * pulse)).box(-0.13, 4.18, -0.13, 0.13, 4.5, 0.13);
			b.pop();
			float lx = side * half + side * 0.3F;
			glow(b, lx, 4.35F, 0.0F, 1.1F + 0.5F * strength, Puffs.shade(colour, 0.75F * strength * pulse));
		}

		if (strength <= 0.02F) {
			b.layer(Layer.SOLID).worldLight().white();
			return;
		}

		// The line of light: an arc from mast to mast, and a faint curtain under it.
		b.layer(Layer.LIGHT).fullBright().twoSided(true);
		int parts = 14;
		int line = Puffs.shade(colour, 0.85F * strength * pulse);
		int veil = Puffs.shade(colour, 0.10F * strength);

		for (int i = 0; i < parts; i++) {
			float t0 = i / (float) parts * 2.0F - 1.0F;
			float t1 = (i + 1) / (float) parts * 2.0F - 1.0F;
			float x0 = t0 * (half + 0.3F);
			float x1 = t1 * (half + 0.3F);
			float y0 = 4.35F + 1.3F * (1.0F - t0 * t0);
			float y1 = 4.35F + 1.3F * (1.0F - t1 * t1);
			b.fit(EffectsTiles.DOT).colour(line);
			b.quad(new Vector3f(x0, y0 + 0.17F, 0.0F), new Vector3f(x1, y1 + 0.17F, 0.0F), new Vector3f(x1, y1 - 0.17F, 0.0F), new Vector3f(x0, y0 - 0.17F, 0.0F), 0.35F, 0.0F, 0.65F, 1.0F,
					new Vector3f(0.0F, 0.0F, -1.0F));

			if (next) {
				b.fit(com.phiro.sabercraft.client.interior.InteriorAtlas.WHITE).colour(veil);
				b.quad(new Vector3f(x0, y0, 0.0F), new Vector3f(x1, y1, 0.0F), new Vector3f(x1, y1 - 1.1F, 0.0F), new Vector3f(x0, y0 - 1.1F, 0.0F), 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, -1.0F));
			}
		}

		// Arrows of light on the way through.
		if (next) {
			float run = seconds * 1.4F % 1.0F;

			for (int i = 0; i < 3; i++) {
				float z = -7.0F + (i + run) * 2.6F;
				float fade = 1.0F - Math.abs((i + run) / 1.5F - 1.0F);
				b.fit(com.phiro.sabercraft.client.interior.InteriorAtlas.WHITE).colour(Puffs.shade(colour, 0.30F * Math.max(0.0F, fade) * strength));

				for (int side = -1; side <= 1; side += 2) {
					b.quad(new Vector3f(0.0F, 0.35F, z + 0.9F), new Vector3f(side * 1.5F, 0.35F, z), new Vector3f(side * 1.5F, 0.35F, z - 0.45F), new Vector3f(0.0F, 0.35F, z + 0.45F), 0, 0, 1, 1,
							new Vector3f(0.0F, 1.0F, 0.0F));
				}
			}
		}

		if (last) {
			b.fit(EffectsTiles.STAR).colour(Puffs.shade(0xFFFFFF, 0.6F * strength * pulse));
			b.quad(new Vector3f(-0.9F, 6.5F, 0.0F), new Vector3f(0.9F, 6.5F, 0.0F), new Vector3f(0.9F, 4.7F, 0.0F), new Vector3f(-0.9F, 4.7F, 0.0F), 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, -1.0F));
		}

		b.twoSided(false).layer(Layer.SOLID).worldLight().white();
	}

	private static void glow(MeshBuilder b, float x, float y, float z, float r, int colour) {
		b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.DOT).colour(colour);
		b.quad(new Vector3f(x - r, y + r, z), new Vector3f(x + r, y + r, z), new Vector3f(x + r, y - r, z), new Vector3f(x - r, y - r, z), 0, 0, 1, 1, new Vector3f(0.0F, 0.0F, -1.0F));
		b.twoSided(false).layer(Layer.SOLID).worldLight().white();
	}

	// --- Dust and wake -------------------------------------------------------------------------------

	static void tick(Minecraft client) {
		RideSound.others(client);
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());

		for (ActorView a : ActorScene.actors()) {
			if (a.model.equals("speeder") && !a.variant.equals("light") && a.distance < 70.0 && a.speed > 0.15F) {
				double yaw = Math.toRadians(a.yaw);
				Vec3 way = new Vec3(-Math.sin(yaw) * a.speed, 0.0, Math.cos(yaw) * a.speed);
				dust(client.level, corner.add(a.x, a.y, a.z), way, a.yaw, 0.0, a.speed > 1.15F, a.distance < 30.0 ? 1.0 : 0.5);
			}
		}
	}

	/** The dust of the player's own. */
	static void trail(ClientLevel level, RideBody b) {
		if (b.boat) {
			wake(level, b);
			return;
		}

		dust(level, b.pos(), new Vec3(b.vx, b.vy, b.vz), b.yaw, b.sliding(), b.boosting, 1.0);

		if (b.speed() > 1.15) {
			streaks(level, b);
		}
	}

	private static void dust(ClientLevel level, Vec3 at, Vec3 way, float yaw, double sliding, boolean boosting, double share) {
		double speed = way.horizontalDistance();
		RandomSource random = level.getRandom();
		double fog = FogSea.top(at.x, at.z, 1.0F);
		double a = Math.toRadians(yaw);
		double fx = -Math.sin(a);
		double fz = Math.cos(a);

		// Its fire: sparks when it boosts.
		if (boosting) {
			for (int i = Puffs.count(1.6 * share); i > 0; i--) {
				Puffs.add(at.x - fx * 1.9 + (random.nextDouble() - 0.5) * 0.3, at.y + 0.7 + (random.nextDouble() - 0.5) * 0.3, at.z - fz * 1.9 + (random.nextDouble() - 0.5) * 0.3, EffectsTiles.DOT)
						.speed(way.scale(0.55).add((random.nextDouble() - 0.5) * 0.08, random.nextDouble() * 0.05, (random.nextDouble() - 0.5) * 0.08)).size(0.07, 0.01).life(7 + random.nextInt(8))
						.colour(0xFFB060).light().stretch(1.4).drag(0.90);
			}
		}

		if (fog > at.y - 1.4) {
			// Over the fog it draws a furrow.
			for (int i = Puffs.count((0.6 + speed * 1.8) * share); i > 0; i--) {
				double side = random.nextBoolean() ? 1.0 : -1.0;
				Puffs.add(at.x - fx * 1.2 + fz * side * 0.5, Math.min(at.y + 0.2, fog + 0.05), at.z - fz * 1.2 - fx * side * 0.5, EffectsTiles.MIST)
						.speed(fz * side * 0.10 - fx * 0.02, 0.05 + random.nextDouble() * 0.05, -fx * side * 0.10 - fz * 0.02).size(0.5, 1.9).life(26 + random.nextInt(18)).colour(0x7FE0D2).alpha(0.30).in(3)
						.turn(random.nextInt(360), random.nextDouble() * 3.0 - 1.5).drag(0.93).gravity(0.0015);
			}

			return;
		}

		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		double bx = at.x - fx * 0.9;
		double bz = at.z - fz * 0.9;
		int by = Mth.floor(at.y + 0.2);
		BlockState state = null;

		for (int i = 0; i < 4; i++) {
			pos.set(bx, by - i, bz);
			BlockState s = level.getBlockState(pos);

			if (!s.getCollisionShape(level, pos).isEmpty()) {
				state = s;
				break;
			}
		}

		if (state == null) {
			return;
		}

		double ground = pos.getY() + Math.max(0.0, state.getCollisionShape(level, pos).max(net.minecraft.core.Direction.Axis.Y));
		double lift = at.y - ground;
		int colour = state.getMapColor(level, pos).col;
		// (Paler: it is dust of it.)
		colour = mix(colour, 0xD8C8A8, 0.45F);
		double slide = Math.min(1.0, Math.abs(sliding) * 3.0);
		double near = Mth.clamp(1.6 - lift, 0.0, 1.0);
		double much = near * (0.10 + speed * 1.9 + slide * 2.6 + (boosting ? 1.4 : 0.0)) * share;

		for (int i = Puffs.count(much); i > 0; i--) {
			double side = random.nextDouble() * 1.4 - 0.7;
			Puffs.add(bx - fx * random.nextDouble() * speed + fz * side, ground + 0.12, bz - fz * random.nextDouble() * speed - fx * side, EffectsTiles.PUFF_A + random.nextInt(3))
					.speed(way.x * 0.24 + fz * side * 0.10 + (random.nextDouble() - 0.5) * 0.05, 0.03 + random.nextDouble() * (0.05 + speed * 0.05), way.z * 0.24 - fx * side * 0.10 + (random.nextDouble() - 0.5) * 0.05)
					.size(0.28 + 0.2 * random.nextDouble(), 1.0 + speed * 1.2 + slide * 0.6).life(26 + random.nextInt(34)).colour(colour).lit(level).alpha(0.55 + 0.14 * slide).in(1)
					.turn(random.nextInt(360), random.nextDouble() * 4.0 - 2.0).drag(0.90).gravity(-0.0006);
		}

		// Grains thrown aside.
		for (int i = Puffs.count(near * (speed * 0.8 + slide * 2.5) * share); i > 0; i--) {
			double side = (random.nextBoolean() ? 1.0 : -1.0) * (0.5 + 0.3 * random.nextDouble());
			Puffs.add(at.x + fx * (random.nextDouble() * 1.6 - 0.8) + fz * side, ground + 0.06, at.z + fz * (random.nextDouble() * 1.6 - 0.8) - fx * side, EffectsTiles.SHARD)
					.speed(way.x * 0.35 + fz * side * 0.22, 0.08 + random.nextDouble() * 0.14, way.z * 0.35 - fx * side * 0.22).size(0.025 + random.nextDouble() * 0.03, 0.02).life(14 + random.nextInt(10))
					.colour(mix(colour, 0xFFFFFF, 0.35F)).lit(level).solid().gravity(0.03).drag(0.96).turn(random.nextInt(360), random.nextInt(40) - 20).bounce();
		}
	}

	private static int mix(int a, int b, float f) {
		return Math.round(Mth.lerp(f, a >> 16 & 255, b >> 16 & 255)) << 16 | Math.round(Mth.lerp(f, a >> 8 & 255, b >> 8 & 255)) << 8 | Math.round(Mth.lerp(f, a & 255, b & 255));
	}

	/** A boat parts the fog. */
	private static void wake(ClientLevel level, RideBody b) {
		double speed = b.speed();
		RandomSource random = level.getRandom();
		Vec3 f = b.ahead();

		for (int i = Puffs.count(0.25 + speed * 5.0); i > 0; i--) {
			double side = random.nextBoolean() ? 1.0 : -1.0;
			double along = 1.8 - random.nextDouble() * 3.8;
			Puffs.add(b.x + f.x * along - f.z * side * 0.85, b.y + 0.05, b.z + f.z * along + f.x * side * 0.85, EffectsTiles.MIST)
					.speed(b.vx * 0.3 - f.z * side * (0.03 + speed * 0.12), 0.012 + speed * 0.05, b.vz * 0.3 + f.x * side * (0.03 + speed * 0.12)).size(0.45, 1.8 + speed).life(40 + random.nextInt(30))
					.colour(0x8FE6D8).alpha(0.22 + speed * 0.2).in(6).turn(random.nextInt(360), random.nextDouble() * 2.0 - 1.0).drag(0.95);
		}
	}

	/** Air that rushes past at high speed. */
	private static void streaks(ClientLevel level, RideBody b) {
		RandomSource random = level.getRandom();
		Vec3 f = b.ahead();

		for (int i = Puffs.count((b.speed() - 1.0) * 5.0); i > 0; i--) {
			double angle = random.nextDouble() * Math.PI;
			double r = 2.2 + random.nextDouble() * 3.5;
			double side = Math.cos(angle) * r;
			Puffs.add(b.x + f.x * 14.0 - f.z * side, b.y + 0.8 + Math.sin(angle) * r, b.z + f.z * 14.0 + f.x * side, EffectsTiles.DOT).speed(-b.vx * 0.25, 0.0, -b.vz * 0.25).size(0.022, 0.022).life(14)
					.colour(0x6A665C).light().stretch(4.5).drag(1.0).in(3);
		}
	}

	static void landed(ClientLevel level, RideBody b) {
		VoyageEffects.show("dust", b.pos().add(0.0, -0.3, 0.0), 0.7 + b.landed * 0.7);
	}
}
