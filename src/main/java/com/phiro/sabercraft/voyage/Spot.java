package com.phiro.sabercraft.voyage;

import java.util.function.Consumer;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Phase 34: a thing one can use (the use key, looking at it): where it is, its words
 * ({@code use.<text>}), how long the key is held for it, and what happens.
 */
public final class Spot {
	public final String id;
	public final String place;
	public final Vec3 at;
	/** How far round it one can look and still means it. */
	public float radius = 0.6F;
	/** From how far one can use it. */
	public float reach = 3.6F;
	/** The key of its words, {@code use.<text>}. */
	public String text;
	/** How long the key is held (ticks; 0: a click). */
	public int hold;
	/** Drawn as a small light so that it is found (secrets are not). */
	public boolean shown = true;
	/** The quest it belongs to (empty: the world). */
	public String quest = "";
	public @Nullable Consumer<VoyageSession> then;

	public Spot(String id, String place, Vec3 at) {
		this.id = id;
		this.place = place;
		this.at = at;
		this.text = id;
	}

	public Spot text(String text) {
		this.text = text;
		return this;
	}

	public Spot radius(float radius) {
		this.radius = radius;
		return this;
	}

	public Spot reach(float reach) {
		this.reach = reach;
		return this;
	}

	public Spot hold(int ticks) {
		this.hold = ticks;
		return this;
	}

	public Spot secret() {
		this.shown = false;
		return this;
	}

	public Spot then(Consumer<VoyageSession> then) {
		this.then = then;
		return this;
	}
}
