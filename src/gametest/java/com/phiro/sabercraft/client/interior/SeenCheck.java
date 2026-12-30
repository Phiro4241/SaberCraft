package com.phiro.sabercraft.client.interior;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Phase 34: whether what {@link MeshPainter#submitSeen} leaves out would have been seen: a picture of plain colours in
 * which only the nearest thing counts, once with everything and once without what is left out. Only for the preview tool.
 */
public final class SeenCheck {
	private static final float NEAR = -0.05F;

	private final int width;
	private final int height;
	private final float focus;
	private final float[] depth;
	private final int[] colours;
	private long quads;

	public SeenCheck(int width, int height, double fov) {
		this.width = width;
		this.height = height;
		this.focus = (float) (height * 0.5 / Math.tan(fov * 0.5));
		this.depth = new float[width * height];
		this.colours = new int[width * height];
	}

	/** Draws a painter's solid and glowing quads; {@code sift}: only those that would be handed to the frame. */
	@SuppressWarnings("unchecked")
	public void draw(MeshPainter painter, Matrix4f pose, Matrix4f view, MeshPainter.Look look, boolean sift) {
		try {
			Field meshes = MeshPainter.class.getDeclaredField("meshes");
			Field faces = Mesh.class.getDeclaredField("faces");
			Method measure = Mesh.class.getDeclaredMethod("measure");
			meshes.setAccessible(true);
			faces.setAccessible(true);
			measure.setAccessible(true);

			for (Map.Entry<MeshBuilder.Layer, Mesh> entry : ((Map<MeshBuilder.Layer, Mesh>) meshes.get(painter)).entrySet()) {
				if (entry.getKey() == MeshBuilder.Layer.SOLID || entry.getKey() == MeshBuilder.Layer.GLOW) {
					measure.invoke(entry.getValue());
					this.draw(entry.getValue(), (float[]) faces.get(entry.getValue()), new Matrix4f(view).mul(pose),
							sift ? Mesh.Sight.of(pose, entry.getKey() != MeshBuilder.Layer.SOLID, look) : null, entry.getKey() == MeshBuilder.Layer.SOLID);
				}
			}
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	private void draw(Mesh mesh, float[] faces, Matrix4f to, Mesh.Sight sight, boolean cull) {
		Vector3f[] p = {new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};

		for (int q = 0; q < mesh.count; q++) {
			if (sight != null && sight.misses(faces, q * Mesh.FACE)) {
				continue;
			}

			this.quads++;

			for (int v = 0; v < 4; v++) {
				int o = q * Mesh.FLOATS + v * 5;
				to.transformPosition(mesh.floats[o], mesh.floats[o + 1], mesh.floats[o + 2], p[v]);
			}

			int colour = mesh.ints[q * Mesh.INTS] | 0xFF000000;
			this.cut(p[0], p[1], p[2], colour, cull);
			this.cut(p[2], p[3], p[0], colour, cull);
		}
	}

	/** Cuts off what lies behind the eye. */
	private void cut(Vector3f a, Vector3f b, Vector3f c, int colour, boolean cull) {
		Vector3f[] in = {a, b, c};
		List<Vector3f> out = new ArrayList<>(4);

		for (int i = 0; i < 3; i++) {
			Vector3f from = in[i];
			Vector3f to = in[(i + 1) % 3];

			if (from.z < NEAR) {
				out.add(from);
			}

			if (from.z < NEAR != to.z < NEAR) {
				out.add(from.lerp(to, (NEAR - from.z) / (to.z - from.z), new Vector3f()));
			}
		}

		for (int i = 2; i < out.size(); i++) {
			this.fill(out.get(0), out.get(i - 1), out.get(i), colour, cull);
		}
	}

	private void fill(Vector3f a, Vector3f b, Vector3f c, int colour, boolean cull) {
		double ax = this.width * 0.5 - a.x / a.z * this.focus;
		double ay = this.height * 0.5 - a.y / a.z * this.focus;
		double bx = this.width * 0.5 - b.x / b.z * this.focus;
		double by = this.height * 0.5 - b.y / b.z * this.focus;
		double cx = this.width * 0.5 - c.x / c.z * this.focus;
		double cy = this.height * 0.5 - c.y / c.z * this.focus;
		double area = (bx - ax) * (cy - ay) - (by - ay) * (cx - ax);

		if (area == 0.0 || cull && area < 0.0) {
			return;
		}

		int x1 = (int) Math.min(this.width - 1, Math.max(ax, Math.max(bx, cx)));
		int y1 = (int) Math.min(this.height - 1, Math.max(ay, Math.max(by, cy)));

		for (int y = (int) Math.max(0.0, Math.min(ay, Math.min(by, cy))); y <= y1; y++) {
			for (int x = (int) Math.max(0.0, Math.min(ax, Math.min(bx, cx))); x <= x1; x++) {
				double u = ((bx - x - 0.5) * (cy - y - 0.5) - (by - y - 0.5) * (cx - x - 0.5)) / area;
				double v = ((cx - x - 0.5) * (ay - y - 0.5) - (cy - y - 0.5) * (ax - x - 0.5)) / area;
				double w = 1.0 - u - v;

				if (u < 0.0 || v < 0.0 || w < 0.0) {
					continue;
				}

				float near = (float) -(u / a.z + v / b.z + w / c.z);
				int o = y * this.width + x;

				if (near >= this.depth[o]) {
					this.depth[o] = near;
					this.colours[o] = colour;
				}
			}
		}
	}

	/** What two pictures of the same moment have not in common: how many pixels, and how many of them lie side by side at most. */
	public record Difference(int pixels, int patch, long quads, long left) {
	}

	public Difference to(SeenCheck other) {
		int pixels = 0;
		int patch = 0;
		int[] open = new int[this.colours.length];
		boolean[] done = new boolean[this.colours.length];

		for (int i = 0; i < done.length; i++) {
			if (done[i] || this.colours[i] == other.colours[i]) {
				continue;
			}

			int waiting = 0;
			int size = 0;
			open[waiting++] = i;
			done[i] = true;

			while (waiting > 0) {
				int at = open[--waiting];
				int x = at % this.width;
				size++;

				for (int next : new int[] {x > 0 ? at - 1 : -1, x < this.width - 1 ? at + 1 : -1, at - this.width, at + this.width}) {
					if (next >= 0 && next < done.length && !done[next] && this.colours[next] != other.colours[next]) {
						done[next] = true;
						open[waiting++] = next;
					}
				}
			}

			pixels += size;
			patch = Math.max(patch, size);
		}

		return new Difference(pixels, patch, this.quads, other.quads);
	}
}
