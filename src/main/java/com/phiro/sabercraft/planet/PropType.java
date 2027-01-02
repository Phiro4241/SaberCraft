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
	/** The solid parts of forms that look quite different. */
	private final List<Form> forms = new ArrayList<>(0);

	private PropType(String id, AABB[] boxes) {
		this.id = id;
		this.boxes = boxes;
	}

	/** Declares a prop; {@code boxes}: six numbers per solid part (x0, y0, z0, x1, y1, z1, blocks from the foot's middle). */
	public static synchronized PropType declare(String id, double... boxes) {
		PropType type = new PropType(id, boxes(boxes));

		if (ALL.put(id, type) != null) {
			throw new IllegalStateException("Prop declared twice: " + id);
		}

		return type;
	}

	/**
	 * Other solid parts for one of its forms: for the props whose number leaves {@code which} when divided by {@code forms} (that is how the models choose
	 * their form).
	 */
	public PropType form(int forms, int which, double... boxes) {
		this.forms.add(new Form(forms, which, boxes(boxes)));
		return this;
	}

	private static AABB[] boxes(double[] boxes) {
		AABB[] list = new AABB[boxes.length / 6];

		for (int i = 0; i < list.length; i++) {
			list[i] = new AABB(boxes[i * 6], boxes[i * 6 + 1], boxes[i * 6 + 2], boxes[i * 6 + 3], boxes[i * 6 + 4], boxes[i * 6 + 5]);
		}

		return list;
	}

	private AABB[] boxes(int variant) {
		for (Form form : this.forms) {
			if (Math.floorMod(variant, form.forms) == form.which) {
				return form.boxes;
			}
		}

		return this.boxes;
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

	/** Its solid parts at a place, turned: by quarters as they are, at other angles in slices, so that nobody bumps into the air beside a crate that stands askew. */
	public List<AABB> solid(OsmaraMap.Prop prop) {
		AABB[] boxes = this.boxes(prop.variant());
		List<AABB> out = new ArrayList<>(boxes.length);
		double angle = Math.toRadians(prop.yaw());
		double cos = Math.cos(angle);
		double sin = Math.sin(angle);
		boolean askew = Math.abs(sin) > 0.035 && Math.abs(cos) > 0.035;

		for (AABB b : boxes) {
			if (askew && b.maxX - b.minX + b.maxZ - b.minZ > 0.5) {
				slices(out, prop, b, cos, sin);
				continue;
			}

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

	/** A part that stands askew, cut across into slices an eighth to a quarter of a block thick. */
	private static void slices(List<AABB> out, OsmaraMap.Prop prop, AABB b, double cos, double sin) {
		double[] x = new double[4];
		double[] z = new double[4];
		double x0 = Double.MAX_VALUE;
		double x1 = -Double.MAX_VALUE;

		for (int i = 0; i < 4; i++) {
			// (Round the edge, one corner after the other.)
			double bx = i == 0 || i == 3 ? b.minX : b.maxX;
			double bz = i < 2 ? b.minZ : b.maxZ;
			x[i] = prop.x() + bx * cos - bz * sin;
			z[i] = prop.z() + bx * sin + bz * cos;
			x0 = Math.min(x0, x[i]);
			x1 = Math.max(x1, x[i]);
		}

		int count = Math.max(2, (int) Math.ceil((x1 - x0) / (x1 - x0 > 3.0 ? 0.25 : 0.125)));
		double step = (x1 - x0) / count;

		for (int k = 0; k < count; k++) {
			double at = x0 + (k + 0.5) * step;
			double from = Double.MAX_VALUE;
			double to = -Double.MAX_VALUE;

			for (int i = 0; i < 4; i++) {
				int j = (i + 1) % 4;

				if ((x[i] < at) != (x[j] < at)) {
					double there = z[i] + (z[j] - z[i]) * (at - x[i]) / (x[j] - x[i]);
					from = Math.min(from, there);
					to = Math.max(to, there);
				}
			}

			if (to - from > 0.02) {
				out.add(new AABB(at - step * 0.5, prop.y() + b.minY, from, at + step * 0.5, prop.y() + b.maxY, to));
			}
		}
	}

	private record Form(int forms, int which, AABB[] boxes) {
	}
}
