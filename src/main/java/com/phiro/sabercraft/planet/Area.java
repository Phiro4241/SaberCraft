package com.phiro.sabercraft.planet;

/**
 * Phase 34: one place of the planet built by hand (by code): a rectangle of the map and what stands
 * in it. It is built once in memory, from the land and the areas before it in {@link OsmaraMap#AREAS},
 * and copied into every player's planet as its chunks are made. The build must depend on nothing but
 * the map (no world, no randomness of its own, no time): server and clients each build it and must agree.
 */
public interface Area {
	String id();

	/** The bounds on the map: x0 and z0 included, x1 and z1 not. */
	int x0();

	int z0();

	int x1();

	int z1();

	void build(Canvas c);
}
