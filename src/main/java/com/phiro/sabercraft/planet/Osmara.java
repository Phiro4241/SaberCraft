package com.phiro.sabercraft.planet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: where the planet of chapter 2 is. One dimension holds a planet for each player, far
 * apart (every story is its own); each is the same land ({@link OsmaraMap}) moved to its corner.
 * "Map space" is relative to that corner: x east, z south, 0 to {@link #SIZE}, y as in the world.
 */
public final class Osmara {
	public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(SaberCraft.MOD_ID, "osmara"));
	/** The story's name for this place (as {@code Story.FALCON}). */
	public static final String ID = "osmara";
	/** The story's name for the space above it: an arena of its own, far from the land in the same plot. */
	public static final String ORBIT = "orbit";
	/** How far apart the players' planets are (blocks), and how large the playable land is. */
	public static final int SPACING = 8192;
	public static final int SIZE = 768;
	/** The land goes on this far beyond the playable edge (for the eye), then there is nothing. */
	public static final int SKIRT = 192;
	public static final int HEIGHT = 256;
	/** The corner of the space arena relative to the planet's corner. */
	public static final int ORBIT_OFFSET = 4096;

	private Osmara() {
	}

	public static boolean is(Level level) {
		return level.dimension() == DIMENSION;
	}

	/** The corner of a planet by its number. */
	public static BlockPos origin(int index) {
		return new BlockPos((index + 1) * SPACING, 0, SPACING);
	}

	/** The number of the planet a place belongs to (also far outside its land). */
	public static int index(double x) {
		return Math.floorDiv((int) Math.floor(x) + SPACING / 4, SPACING) - 1;
	}

	/** World x to map x, world z to map z. */
	public static int mapX(int x) {
		return Math.floorMod(x + SPACING / 4, SPACING) - SPACING / 4;
	}

	public static int mapZ(int z) {
		return Math.floorMod(z + SPACING / 4, SPACING) - SPACING / 4;
	}

	/** Whether a place (map space) is on the land that is made at all. */
	public static boolean land(int x, int z) {
		return x >= -SKIRT && z >= -SKIRT && x < SIZE + SKIRT && z < SIZE + SKIRT;
	}

	/** A place of the world in map space. */
	public static Vec3 toMap(Vec3 world) {
		int x = (int) Math.floor(world.x);
		int z = (int) Math.floor(world.z);
		return new Vec3(world.x - x + mapX(x), world.y, world.z - z + mapZ(z));
	}
}
