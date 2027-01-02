package com.phiro.sabercraft.client.interior;

import net.minecraft.world.phys.AABB;

/**
 * Phase 15: the models of one interior plan: built once per plot in plot space ({@link #build}),
 * and the parts that move, built every frame ({@link #animate}). Must stay in step with the
 * plan's blocks: {@link #version()} is the plan version these models fit.
 */
public interface InteriorVisuals {
	/** The plan id ({@code falcon}, {@code star_destroyer}). */
	String plan();

	/** The plan version the models are made for. */
	int version();

	/** Everything that stands still. */
	void build(MeshBuilder b);

	/** What stands still, but is not always there: a hatch that is shut in flight (Phase 34; for checks, it is drawn with what moves). */
	default void shut(MeshBuilder b) {
	}

	/** Everything that moves, at that time in seconds. */
	default void animate(MeshBuilder b, float seconds) {
	}

	/** Phase 16: everything that moves in one plot (doors, the guns, a hyperspace jump). */
	default void animate(MeshBuilder b, float seconds, PlotView plot) {
		this.animate(b, seconds);
	}

	/** Phase 16: the plot being drawn: its corner and the level it is in. */
	record PlotView(net.minecraft.core.BlockPos origin, net.minecraft.client.multiplayer.ClientLevel level) {
	}

	/** Roughly where the models are (plot space), to skip plots that are far away. */
	AABB reach();

	/** Phase 34: lamps besides the plan's light blocks (where the models draw one), for {@link InteriorBake}. */
	default java.util.List<InteriorBake.Lamp> lamps() {
		return java.util.List.of();
	}

	/** Phase 34: the light that comes from everywhere in a room. */
	default InteriorBake.Ambience ambience() {
		return InteriorBake.even(0.24F, 0.26F, 0.3F);
	}

	/** Machines and computers heard where they stand (plot space). */
	default java.util.List<SoundSpot> sounds() {
		return java.util.List.of();
	}

	/** A positional loop: the sound's id (without the namespace), where, how loud, heard how far. */
	record SoundSpot(String sound, double x, double y, double z, float volume, float range) {
	}
}
