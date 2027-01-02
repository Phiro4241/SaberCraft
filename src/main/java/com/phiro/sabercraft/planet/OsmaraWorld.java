package com.phiro.sabercraft.planet;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: the planet in the world: its chunks are copied from {@link OsmaraMap} whenever they are
 * needed and never saved (nothing on the planet is built by players, and what a story changes is
 * kept with the story and shown as overlays), so a new version of the mod always shows the new
 * land and old worlds do not grow.
 */
public final class OsmaraWorld {
	/** The overlays shown on each planet, by its number, each in the order of the names. */
	private static final Map<Integer, Set<String>> SHOWN = new ConcurrentHashMap<>();
	/** With which overlays a chunk was filled that is not in the world yet: what is shown may change until it is. */
	private static final Map<Long, Set<String>> FILLED = new ConcurrentHashMap<>();
	/**
	 * With which overlays each chunk in memory stands. One can be there without being in the world for a while (nobody near it),
	 * and come back into it just as it was: it is not filled anew then.
	 */
	private static final Map<Long, Set<String>> STANDS = new ConcurrentHashMap<>();
	/** Those of them that stand otherwise than is shown by now: put right as soon as they are in the world. */
	private static final Set<Long> STALE = ConcurrentHashMap.newKeySet();
	/** Changing cells by hand: no neighbour hears of it, no light source is dropped, clients see it. */
	public static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

	private static @Nullable Thread builder;

	private OsmaraWorld() {
	}

	public static void init() {
		ServerLifecycleEvents.SERVER_STARTED.register(server -> clear());
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> clear());
		ServerChunkEvents.CHUNK_LOAD.register((level, chunk, fresh) -> {
			long key = chunk.getPos().pack();
			Set<String> with = Osmara.is(level) ? FILLED.remove(key) : null;

			if (with != null) {
				STANDS.put(key, with);

				if (!with.equals(shown(Osmara.index(chunk.getPos().getMinBlockX())))) {
					STALE.add(key);
				}
			}
		});
		ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> {
			if (Osmara.is(level)) {
				STANDS.remove(chunk.getPos().pack());
				STALE.remove(chunk.getPos().pack());
			}
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (!STALE.isEmpty() && server.getLevel(Osmara.DIMENSION) instanceof ServerLevel level) {
				STALE.removeIf(key -> refresh(level, ChunkPos.unpack(key)));
			}
		});
	}

	private static void clear() {
		SHOWN.clear();
		FILLED.clear();
		STANDS.clear();
		STALE.clear();
	}

	/** Builds the map in the background (when a story on it may soon begin). Asked for twice, it is still built once. */
	public static synchronized void prepare() {
		if (!OsmaraMap.get().ready() && (builder == null || !builder.isAlive())) {
			Thread thread = new Thread(() -> {
				try {
					OsmaraMap.get().buildAll();
					com.phiro.sabercraft.voyage.folk.Life.prepare();
				} catch (RuntimeException e) {
					SaberCraft.LOGGER.error("The planet could not be built", e);
				}
			}, "SaberCraft planet");
			thread.setDaemon(true);
			thread.setPriority(Thread.NORM_PRIORITY - 1);
			builder = thread;
			thread.start();
		}
	}

	/** Whether it is being built right now. */
	public static synchronized boolean building() {
		return builder != null && builder.isAlive();
	}

	/** Fills a new chunk of the planet's dimension. (On the world's own workers.) */
	public static void fill(ChunkAccess chunk) {
		ChunkPos pos = chunk.getPos();
		int wx = pos.getMinBlockX();
		int wz = pos.getMinBlockZ();
		int mx = Osmara.mapX(wx);
		int mz = Osmara.mapZ(wz);

		if (Osmara.index(wx) < 0 || Math.floorDiv(wz + Osmara.SPACING / 4, Osmara.SPACING) != 1 || !Osmara.land(mx, mz)) {
			return;
		}

		LevelChunkSection[] sections = chunk.getSections();
		Set<String> with = shown(Osmara.index(wx));
		FILLED.put(pos.pack(), with);
		OsmaraMap.get().chunk(mx >> 4, mz >> 4, with, (x, y, z, state) -> sections[y >> 4].setBlockState(x & 15, y & 15, z & 15, state, false));
	}

	/** Names the ground of a new chunk: displays that tell the biome tell the place then (nothing else hangs on it: all of them are the same but for the name). */
	public static void name(ServerLevel level, ChunkAccess chunk) {
		ChunkPos pos = chunk.getPos();
		int mx = Osmara.mapX(pos.getMinBlockX());
		int mz = Osmara.mapZ(pos.getMinBlockZ());

		if (Osmara.index(pos.getMinBlockX()) < 0 || !Osmara.land(mx, mz)) {
			return;
		}

		net.minecraft.core.HolderGetter<Biome> biomes = level.registryAccess().lookupOrThrow(Registries.BIOME);
		Map<String, net.minecraft.core.Holder<Biome>> known = new java.util.HashMap<>();
		LevelChunkSection[] sections = chunk.getSections();

		for (int i = 0; i < sections.length; i++) {
			sections[i].fillBiomesFromNoise((x, y, z, sampler) -> {
				OsmaraMap.Zone zone = OsmaraMap.get().zone(new Vec3(x * 4 + 2.0, y * 4 + 2.0, z * 4 + 2.0), "area.");
				String name = zone == null ? "osmara" : zone.name().substring("area.".length());
				return known.computeIfAbsent(name, id -> biomes.get(ResourceKey.create(Registries.BIOME, SaberCraft.id(id))).orElseThrow());
			}, null, mx >> 2, i * 4, mz >> 2);
		}
	}

	/** The overlays shown on a planet. */
	public static Set<String> shown(int index) {
		return SHOWN.getOrDefault(index, Set.of());
	}

	/** What the client sees shown on its planet (put here by it: this side does not know the client). */
	public static volatile Supplier<Set<String>> seen = Set::of;

	/** What the props in a cell of a planet collide with as it is shown now ({@link OsmaraMap#shape}). */
	public static @Nullable VoxelShape shape(Level level, BlockPos pos) {
		return OsmaraMap.get().shape(Osmara.mapX(pos.getX()), pos.getY(), Osmara.mapZ(pos.getZ()), level.isClientSide() ? seen.get() : shown(Osmara.index(pos.getX())));
	}

	/** Shows exactly these overlays on a planet; what is loaded already changes at once. */
	public static void show(ServerLevel level, int index, Set<String> wanted) {
		Set<String> before = shown(index);

		if (before.equals(wanted)) {
			return;
		}

		// (In the order of their names, always: where two change the same cell, the later name is seen.)
		wanted = Collections.unmodifiableSortedSet(new TreeSet<>(wanted));
		SHOWN.put(index, wanted);
		OsmaraMap map = OsmaraMap.get();
		Set<Long> chunks = new HashSet<>();

		for (String name : before) {
			if (!wanted.contains(name)) {
				chunks.addAll(map.overlayChunks(name));
			}
		}

		for (String name : wanted) {
			if (!before.contains(name)) {
				chunks.addAll(map.overlayChunks(name));
			}
		}

		BlockPos origin = Osmara.origin(index);

		for (long key : chunks) {
			ChunkPos pos = new ChunkPos((origin.getX() >> 4) + (int) (key >> 32), (origin.getZ() >> 4) + (int) key);

			if (!refresh(level, pos)) {
				STALE.add(pos.pack());
			}
		}
	}

	/** Makes a chunk stand as is shown now. False: it is in memory, but not in the world just now. */
	private static boolean refresh(ServerLevel level, ChunkPos pos) {
		Set<String> before = STANDS.get(pos.pack());

		if (before == null) {
			return true;
		}

		if (level.getChunkSource().getChunkNow(pos.x(), pos.z()) == null) {
			return false;
		}

		OsmaraMap map = OsmaraMap.get();
		int index = Osmara.index(pos.getMinBlockX());
		BlockPos origin = Osmara.origin(index);
		Set<String> wanted = shown(index);
		int cx = pos.x() - (origin.getX() >> 4);
		int cz = pos.z() - (origin.getZ() >> 4);
		STANDS.put(pos.pack(), wanted);
		Map<Long, BlockState> cells = new java.util.HashMap<>();

		// Every cell that differed goes back to the land, then what is shown now goes over it.
		for (String name : before) {
			map.overlay(name, cx, cz, (x, y, z, state) -> cells.put(BlockPos.asLong(x, y, z), map.at(x, y, z)));
		}

		for (String name : wanted) {
			map.overlay(name, cx, cz, (x, y, z, state) -> cells.put(BlockPos.asLong(x, y, z), state));
		}

		BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

		for (Map.Entry<Long, BlockState> cell : cells.entrySet()) {
			at.set(cell.getKey()).move(origin);

			if (level.getBlockState(at) != cell.getValue()) {
				level.setBlock(at, cell.getValue(), QUIET);
			}
		}

		return true;
	}

	/** Whether a click opens or shuts it: doors, gates and the hatches one goes down through ({@link Canvas#hatch}); shutters and shelves are only drawn with such blocks. */
	public static boolean opens(BlockState state, BlockPos pos) {
		return state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock || state.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock
				|| state.getBlock() instanceof net.minecraft.world.level.block.TrapDoorBlock && OsmaraMap.get().hatch(Osmara.mapX(pos.getX()), pos.getY(), Osmara.mapZ(pos.getZ()));
	}

	/** Whether a block may change by itself or be worked on there: only doors move. */
	public static boolean fixed(BlockState state) {
		return !(state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock) && !state.is(Blocks.AIR);
	}
}
