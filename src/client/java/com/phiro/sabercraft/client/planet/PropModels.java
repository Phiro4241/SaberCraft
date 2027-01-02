package com.phiro.sabercraft.client.planet;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.interior.Apart;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: the shapes of the planet's props ({@code PropType}, by the same name), drawn with the
 * {@link MeshBuilder}: the origin is the middle of the foot, the front looks south (+z). They are
 * baked once into the land's chunks (see {@code OsmaraModels}), so they may be rich, but do not move;
 * what moves is drawn by {@code OsmaraScene}.
 */
public final class PropModels {
	/** Draws a prop; {@code variant}: any number, the same for the same place (colours, wear, what lies on it). */
	@FunctionalInterface
	public interface Model {
		void draw(MeshBuilder b, int variant);
	}

	private static final Map<String, Model> MODELS = new LinkedHashMap<>();

	private PropModels() {
	}

	public static synchronized void add(String id, Model model) {
		if (MODELS.put(id, model) != null) {
			throw new IllegalStateException("Prop drawn twice: " + id);
		}
	}

	public static @Nullable Model of(String id) {
		init();
		return MODELS.get(id);
	}

	public static Map<String, Model> all() {
		init();
		return MODELS;
	}

	/** The prop being drawn in its place, for {@link #ground}. */
	private static final ThreadLocal<OsmaraMap.Prop> PLACE = new ThreadLocal<>();
	private static final ThreadLocal<Boolean> ASKED = ThreadLocal.withInitial(() -> false);

	/** Draws a prop where it stands (whether it could be drawn): its shape may ask how the ground lies there. */
	public static boolean draw(MeshBuilder b, OsmaraMap.Prop prop) {
		Model model = of(prop.type().id);

		if (model == null) {
			return false;
		}

		PLACE.set(prop);

		try {
			String key = prop.type().id + " " + prop.variant();
			boolean asked = ASKED.get();
			ASKED.set(false);
			float[] known = APART.get(key);
			float[] found = Apart.draw(b, known, () -> model.draw(b, prop.variant()));

			// (What lies as the ground does is another one everywhere.)
			if (known == null && !ASKED.get()) {
				APART.put(key, found);
			}

			ASKED.set(asked || ASKED.get());
		} finally {
			PLACE.remove();
		}

		return true;
	}

	/** What of a prop lies on something else of it, by its kind and variant (see {@link Apart}). */
	private static final Map<String, float[]> APART = new java.util.concurrent.ConcurrentHashMap<>();

	/** Whether a shape asked for the ground since this was called last (then it looks different in every place). */
	public static boolean asked() {
		boolean asked = ASKED.get();
		ASKED.set(false);
		return asked;
	}

	/**
	 * How far the ground lies over the foot of the prop being drawn at a point beside it (its own space; under it: less than 0),
	 * not further than {@code most}; NaN: there is none so near, or a wall stands there. 0 for what is not drawn in a place on the planet.
	 */
	public static double ground(double x, double z, double most) {
		ASKED.set(true);
		OsmaraMap.Prop prop = PLACE.get();

		if (prop == null) {
			return 0.0;
		}

		double cos = Math.cos(Math.toRadians(prop.yaw()));
		double sin = Math.sin(Math.toRadians(prop.yaw()));
		double mx = prop.x() + x * cos - z * sin;
		double mz = prop.z() + x * sin + z * cos;
		int bx = (int) Math.floor(mx);
		int bz = (int) Math.floor(mz);

		for (int by = (int) Math.floor(prop.y() + most); by >= prop.y() - most - 1.0 && by >= 0 && by < Osmara.HEIGHT; by--) {
			double top = top(prop.overlay(), bx, by, bz, mx - bx, mz - bz);

			if (top > 0.0) {
				double up = by + top - prop.y();
				return Math.abs(up) <= most ? up : Double.NaN;
			}
		}

		return Double.NaN;
	}

	/**
	 * How far it is from a point of the prop being drawn (its own space) to the first block one sees in a direction (of length 1), not further than
	 * {@code most}; NaN: there is nothing. 0 for what is not drawn in a place on the planet.
	 */
	public static double reach(double x, double y, double z, double dx, double dy, double dz, double most) {
		ASKED.set(true);
		OsmaraMap.Prop prop = PLACE.get();

		if (prop == null) {
			return 0.0;
		}

		double cos = Math.cos(Math.toRadians(prop.yaw()));
		double sin = Math.sin(Math.toRadians(prop.yaw()));
		double[] from = {prop.x() + x * cos - z * sin, prop.y() + y, prop.z() + x * sin + z * cos};
		double[] way = {dx * cos - dz * sin, dy, dx * sin + dz * cos};
		int[] last = {Integer.MIN_VALUE, 0, 0};

		for (double t = 0.0; t <= most + 0.02; t += 0.02) {
			int bx = (int) Math.floor(from[0] + way[0] * t);
			int by = (int) Math.floor(from[1] + way[1] * t);
			int bz = (int) Math.floor(from[2] + way[2] * t);

			if (bx == last[0] && by == last[1] && bz == last[2]) {
				continue;
			}

			last[0] = bx;
			last[1] = by;
			last[2] = bz;
			BlockState state = by < 0 || by >= Osmara.HEIGHT ? null : seen(prop.overlay(), bx, by, bz);

			if (state == null) {
				continue;
			}

			double best = 99.0;

			for (AABB box : OsmaraBlocks.cubeOf(state) != null ? CUBE : state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) {
				double in = 0.0;
				double out = 99.0;
				double[] low = {bx + box.minX, by + box.minY, bz + box.minZ};
				double[] high = {bx + box.maxX, by + box.maxY, bz + box.maxZ};

				for (int k = 0; k < 3; k++) {
					if (Math.abs(way[k]) < 1e-6) {
						out = from[k] < low[k] || from[k] > high[k] ? -1.0 : out;
					} else {
						double one = (low[k] - from[k]) / way[k];
						double two = (high[k] - from[k]) / way[k];
						in = Math.max(in, Math.min(one, two));
						out = Math.min(out, Math.max(one, two));
					}
				}

				best = in <= out ? Math.min(best, in) : best;
			}

			if (best <= most) {
				return best;
			}
		}

		return Double.NaN;
	}

	private static final java.util.List<AABB> CUBE = java.util.List.of(new AABB(0, 0, 0, 1, 1, 1));

	/** What one sees of a block at a place at the time the prop is there. */
	private static @Nullable BlockState seen(@Nullable String overlay, int x, int y, int z) {
		BlockState state = overlay == null ? null : OsmaraMap.get().overlaid(overlay, x, y, z);
		state = state == null ? OsmaraMap.get().at(x, y, z) : state;
		return state.isAir() || state.is(Blocks.BARRIER) || state.is(Blocks.LIGHT) || OsmaraBlocks.anchor(state) || !state.getFluidState().isEmpty() ? null : state;
	}

	/** How high what one sees of a block reaches at a point of it (0: there is nothing). */
	private static double top(@Nullable String overlay, int x, int y, int z, double u, double w) {
		BlockState state = seen(overlay, x, y, z);

		if (state == null) {
			return 0.0;
		}

		if (OsmaraBlocks.cubeOf(state) != null) {
			return 1.0;
		}

		return Math.max(0.0, state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).max(Direction.Axis.Y, w, u));
	}

	private static boolean ready;

	/** Every group of props, once. */
	private static synchronized void init() {
		if (ready) {
			return;
		}

		ready = true;
		com.phiro.sabercraft.client.planet.prop.PropGroups.init();
	}
}
