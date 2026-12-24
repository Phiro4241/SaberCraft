package com.phiro.sabercraft.planet;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.phys.AABB;

/**
 * Phase 34: a kind of prop: a model bigger or finer than a block (a crane, a table, a net). Here is
 * only what both sides need, its name and what it collides with; the client has its shape
 * ({@code PropModels}, by the same name). A model may reach at most 8 blocks beyond its foot's cell to
 * each side: larger things are several props.
 */
public final class PropType {
	private static final Map<String, PropType> ALL = new LinkedHashMap<>();
	public final String id;
	/** Solid parts, relative to the foot's middle, front to the south (+z). */
	private final AABB[] boxes;

	private PropType(String id, AABB[] boxes) {
		this.id = id;
		this.boxes = boxes;
	}

	/** Declares a prop; {@code boxes}: six numbers per solid part (x0, y0, z0, x1, y1, z1, blocks from the foot's middle). */
	public static synchronized PropType declare(String id, double... boxes) {
		AABB[] list = new AABB[boxes.length / 6];

		for (int i = 0; i < list.length; i++) {
			list[i] = new AABB(boxes[i * 6], boxes[i * 6 + 1], boxes[i * 6 + 2], boxes[i * 6 + 3], boxes[i * 6 + 4], boxes[i * 6 + 5]);
		}

		PropType type = new PropType(id, list);

		if (ALL.put(id, type) != null) {
			throw new IllegalStateException("Prop declared twice: " + id);
		}

		return type;
	}

	public static PropType of(String id) {
		PropType type = ALL.get(id);

		if (type == null) {
			throw new IllegalArgumentException("No such prop: " + id);
		}

		return type;
	}

	public static Collection<PropType> all() {
		return Collections.unmodifiableCollection(ALL.values());
	}

	/** Its solid parts at a place, turned (by quarters exactly; other angles take the box round the turned one). */
	List<AABB> solid(OsmaraMap.Prop prop) {
		List<AABB> out = new ArrayList<>(this.boxes.length);
		double angle = Math.toRadians(prop.yaw());
		double cos = Math.cos(angle);
		double sin = Math.sin(angle);

		for (AABB b : this.boxes) {
			double x0 = Double.MAX_VALUE;
			double z0 = Double.MAX_VALUE;
			double x1 = -Double.MAX_VALUE;
			double z1 = -Double.MAX_VALUE;

			for (int i = 0; i < 4; i++) {
				double x = (i & 1) == 0 ? b.minX : b.maxX;
				double z = (i & 2) == 0 ? b.minZ : b.maxZ;
				double rx = x * cos - z * sin;
				double rz = x * sin + z * cos;
				x0 = Math.min(x0, rx);
				x1 = Math.max(x1, rx);
				z0 = Math.min(z0, rz);
				z1 = Math.max(z1, rz);
			}

			out.add(new AABB(prop.x() + x0, prop.y() + b.minY, prop.z() + z0, prop.x() + x1, prop.y() + b.maxY, prop.z() + z1));
		}

		return out;
	}
}
