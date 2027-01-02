package com.phiro.sabercraft.client.planet;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.Swell;

/**
 * Phase 34: the sea of fog of the planet, as far as the client has to know it: how high it stands at
 * a place, which lamps shine into it and who swims in it. {@link OsmaraAir} paints it.
 */
public final class FogSea {
	/** So many lanterns shine in the fog at most. */
	private static final int STEADY = 14;
	private static final int REACH = 3;
	private static final Map<Long, List<AirFrame.Lamp>> FOUND = new HashMap<>();
	private static final List<AirFrame.Lamp> NOW = new ArrayList<>();
	/** The flames seen in this picture: the light of the map beside one shines from it. */
	private static final List<Vec3> FLAMES = new ArrayList<>();
	private static final List<AirFrame.Beast> VISITORS = new ArrayList<>();
	private static int turn;

	private FogSea() {
	}

	/** World height of the surface at a place in the world, or -infinity: no fog there now. */
	public static double top(double x, double z, float partial) {
		float tide = OsmaraClient.tide(partial);
		BlockPos origin = OsmaraClient.origin();
		ClientLevel level = Minecraft.getInstance().level;

		if (tide <= 0.0F || origin == null || level == null || OsmaraClient.space()) {
			return Double.NEGATIVE_INFINITY;
		}

		return tide + Swell.height(x - origin.getX(), z - origin.getZ(), Swell.seconds(level.getGameTime(), partial)) + Surges.height(x - origin.getX(), z - origin.getZ(), partial);
	}

	/** How deep a place in the world lies under the fog, negative: over it. */
	public static double depth(Vec3 at, float partial) {
		return top(at.x, at.z, partial) - at.y;
	}

	/** A light that shines in this frame (world). To be said again in every frame. */
	public static void lamp(Vec3 at, int colour, double strength) {
		beam(at, Vec3.ZERO, colour, strength, 0.0F);
	}

	/** A flame of a lamp is seen there (the planet's map); the cell with its light may lie over the lantern. */
	public static void flame(Vec3 at) {
		if (FLAMES.size() < 64) {
			FLAMES.add(at);
		}
	}

	/** A beam of light for this frame (world); opening: half its angle in degrees. */
	public static void beam(Vec3 at, Vec3 way, int colour, double strength, float opening) {
		BlockPos origin = OsmaraClient.origin();

		if (origin != null && NOW.size() < 24) {
			Vec3 d = way.normalize();
			NOW.add(new AirFrame.Lamp(at.x - origin.getX(), at.y, at.z - origin.getZ(), (float) strength, colour, opening, (float) d.x, (float) d.y, (float) d.z));
		}
	}

	/** A great swimmer for this frame (planet's map); size is half its length. */
	public static void beast(double x, double y, double z, float size, float yaw, float swing, float strength) {
		VISITORS.add(new AirFrame.Beast(x, y, z, size, yaw, swing, strength));
	}

	static void clear() {
		FOUND.clear();
		NOW.clear();
		FLAMES.clear();
		VISITORS.clear();
	}

	/** Looks for lamps in the world round the player, one chunk at a time. */
	static void tick(Minecraft client) {
		ClientLevel level = client.level;

		if (level == null || client.player == null) {
			return;
		}

		int side = REACH * 2 + 1;
		turn = (turn + 1) % (side * side);
		ChunkPos middle = client.player.chunkPosition();
		int cx = middle.x() + turn % side - REACH;
		int cz = middle.z() + turn / side - REACH;
		LevelChunk chunk = level.getChunkSource().getChunk(cx, cz, false);
		BlockPos origin = OsmaraClient.origin();

		if (chunk == null || origin == null) {
			return;
		}

		List<AirFrame.Lamp> list = new ArrayList<>();
		chunk.findBlockLightSources((pos, state) -> {
			int light = state.getLightEmission();

			if (light < 9 || list.size() >= 24) {
				return;
			}

			double x = pos.getX() + 0.5 - origin.getX();
			double y = pos.getY() + 0.5;
			double z = pos.getZ() + 0.5 - origin.getZ();

			// (One of a group speaks for all.)
			for (AirFrame.Lamp l : list) {
				if (Math.abs(l.x() - x) + Math.abs(l.y() - y) + Math.abs(l.z() - z) < 3.2) {
					return;
				}
			}

			for (AirFrame.Room room : OsmaraAir.rooms()) {
				if (x > room.x0() && x < room.x1() && y > room.y0() && y < room.y1() && z > room.z0() && z < room.z1()) {
					return;
				}
			}

			boolean cold = state.is(Blocks.SOUL_LANTERN) || state.is(Blocks.SEA_LANTERN) || state.is(Blocks.SOUL_FIRE) || state.is(Blocks.END_ROD) || state.is(Blocks.SEA_PICKLE);
			list.add(new AirFrame.Lamp(x, y, z, light / 15.0F * 0.55F, cold ? 0x9FE8E0 : 0xFFC47A, 0.0F, 0.0F, 0.0F, 0.0F));
		});
		long key = ChunkPos.pack(cx, cz);

		if (list.isEmpty()) {
			FOUND.remove(key);
		} else {
			FOUND.put(key, list);
		}

		if (turn == 0) {
			FOUND.keySet().removeIf(k -> Math.abs(ChunkPos.getX(k) - middle.x()) > REACH + 1 || Math.abs(ChunkPos.getZ(k) - middle.z()) > REACH + 1);
		}
	}

	/** Puts the lamps and swimmers of this picture into it. */
	static void fill(AirFrame frame, @Nullable BlockPos origin, float partial) {
		frame.lamps.clear();
		frame.beasts.clear();
		// (The beams have places of their own, or a torch would put out a lantern.)
		NOW.stream().sorted(Comparator.comparingDouble(l -> away(l, frame))).limit(6).forEach(frame.lamps::add);
		List<AirFrame.Lamp> near = new ArrayList<>();

		for (List<AirFrame.Lamp> list : FOUND.values()) {
			for (AirFrame.Lamp l : list) {
				if (away(l, frame) < 64.0 * 64.0) {
					near.add(l);
				}
			}
		}

		near.sort(Comparator.comparingDouble(l -> away(l, frame)));
		// (They come and go softly at the edge of what is counted: as far as the first for which there is no place.)
		double edge = near.size() > STEADY ? Math.min(62.0, Math.sqrt(away(near.get(STEADY), frame))) : 62.0;

		for (AirFrame.Lamp l : near.subList(0, Math.min(STEADY, near.size()))) {
			float fade = (float) Mth.clamp((edge - Math.sqrt(away(l, frame))) / Math.min(14.0, 2.0 + edge * 0.2), 0.0, 1.0);
			Vec3 at = new Vec3(l.x(), l.y(), l.z());

			for (Vec3 there : FLAMES) {
				if (Math.hypot(there.x - at.x, there.z - at.z) < 1.0 && Math.abs(there.y - at.y) < 2.6) {
					at = there;
					break;
				}
			}

			frame.lamps.add(new AirFrame.Lamp(at.x, at.y, at.z, l.strength() * fade, l.colour(), 0.0F, 0.0F, 0.0F, 0.0F));
		}

		frame.beasts.addAll(VISITORS);
		ambient(frame);
		frame.surges.clear();
		frame.surges.addAll(Surges.sea(partial));
		NOW.clear();
		FLAMES.clear();
		VISITORS.clear();
	}

	private static double away(AirFrame.Lamp l, AirFrame frame) {
		return Mth.square(l.x() - frame.x) + Mth.square(l.y() - frame.y) + Mth.square(l.z() - frame.z);
	}

	/** Two great shadows pass by in the fog on some nights, where there is room for them. */
	private static void ambient(AirFrame frame) {
		if (frame.tide < 66.0F || frame.hour > 5.5 && frame.hour < 20.6 || frame.weather > 0.5F) {
			return;
		}

		float night = (float) Math.min(1.0, frame.hour > 12.0 ? (frame.hour - 20.6) / 0.7 : (5.5 - frame.hour) / 0.7);

		for (int i = 0; i < 2; i++) {
			// Each wanders along a wide, slowly wavering ring round a place of the basin.
			double period = i == 0 ? 256.0 : 341.0;
			double a = frame.seconds / period * Math.PI * 2.0 + i * 2.4;
			double mx = i == 0 ? 470.0 : 560.0;
			double mz = i == 0 ? 330.0 : 520.0;
			double rx = i == 0 ? 120.0 : 105.0;
			double x = mx + Math.cos(a) * rx + Math.sin(a * 3.0) * 14.0;
			double z = mz + Math.sin(a) * (rx - 25.0) + Math.cos(a * 2.0) * 16.0;
			double dx = -Math.sin(a) * rx + Math.cos(a * 3.0) * 42.0;
			double dz = Math.cos(a) * (rx - 25.0) - Math.sin(a * 2.0) * 32.0;
			double y = frame.tide - 10.0 + 3.0 * Math.sin(a * 5.0);
			double floor = OsmaraAir.ground(x, z);
			float room = (float) Mth.clamp((y - floor - 2.0) / 6.0, 0.0, 1.0);

			if (room > 0.0F && frame.beasts.size() < 4) {
				frame.beasts.add(new AirFrame.Beast(x, y, z, 27.0F + i * 5.0F, (float) Math.toDegrees(Math.atan2(-dx, dz)), (float) Math.sin(frame.seconds * 0.9 + i), night * room * 0.9F));
			}
		}
	}

	/** A number from 0 to 1 that belongs to a place, for things that shall not all be alike. */
	static float hash(int x, int z, int seed) {
		return (float) Noise.hash(x, 0, z, seed);
	}
}
