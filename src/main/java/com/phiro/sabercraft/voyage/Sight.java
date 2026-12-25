package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: things that are found by looking at them: no marker, no key. A stage writes down what there
 * is to see ({@link #add}) and asks every tick ({@link #tick}): what the player's eyes rested on for long
 * enough, with nothing in between, is seen once and for all (flag {@code <prefix><id>}).
 */
public final class Sight {
	private record Thing(String id, Function<VoyageSession, @Nullable Vec3> at, double far, double wide, int ticks, Consumer<VoyageSession> then) {
	}

	private static final class Resting {
		final Map<String, Integer> on = new HashMap<>();
	}

	private final String prefix;
	private final List<Thing> things = new ArrayList<>();

	/** prefix: of the flags it sets. */
	public Sight(String prefix) {
		this.prefix = prefix;
	}

	/**
	 * Something at a point of the planet's map: seen from no further than {@code far} blocks, when the view
	 * goes past it by no more than {@code wide} blocks, for so many ticks.
	 */
	public Sight add(String id, Function<VoyageSession, @Nullable Vec3> at, double far, double wide, int ticks, Consumer<VoyageSession> then) {
		this.things.add(new Thing(id, at, far, wide, ticks, then));
		return this;
	}

	/** Something at a mark (dx up dz blocks off). */
	public Sight add(String id, String mark, double dx, double up, double dz, double far, double wide, int ticks, Consumer<VoyageSession> then) {
		return this.add(id, s -> Where.of(mark).at().add(dx, up, dz), far, wide, ticks, then);
	}

	public boolean seen(VoyageSession s, String id) {
		return s.has(this.prefix + id);
	}

	/** How many of them were seen. */
	public int count(VoyageSession s) {
		int n = 0;

		for (Thing thing : this.things) {
			if (s.has(this.prefix + thing.id)) {
				n++;
			}
		}

		return n;
	}

	/** One tick of looking. Returns what was seen just now, or null. */
	public @Nullable String tick(VoyageSession s) {
		if (s.filming() || s.talking() || s.failing()) {
			return null;
		}

		Vec3 eye = s.local(s.player().getEyePosition());
		Vec3 view = s.player().getViewVector(1.0F);
		Resting resting = s.data(Resting.class, Resting::new);

		for (Thing thing : this.things) {
			String key = this.prefix + thing.id;

			if (s.has(key)) {
				continue;
			}

			Vec3 at = thing.at.apply(s);
			boolean on = at != null && this.on(s, thing, eye, view, at);
			int now = Math.max(0, resting.on.getOrDefault(key, 0) + (on ? 1 : -2));

			if (now < thing.ticks) {
				resting.on.put(key, now);
				continue;
			}

			resting.on.remove(key);
			s.set(key);
			thing.then.accept(s);
			return thing.id;
		}

		return null;
	}

	private boolean on(VoyageSession s, Thing thing, Vec3 eye, Vec3 view, Vec3 at) {
		Vec3 off = at.subtract(eye);
		double along = off.dot(view);

		if (along <= 0.0 || off.length() > thing.far || off.subtract(view.scale(along)).length() > thing.wide) {
			return false;
		}

		HitResult hit = s.level().clip(new ClipContext(s.world(eye), s.world(at), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, s.player()));
		return hit.getType() == HitResult.Type.MISS || s.local(hit.getLocation()).distanceTo(at) <= Math.max(0.8, thing.wide);
	}
}
