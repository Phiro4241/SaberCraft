package com.phiro.sabercraft.client.interior;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.joml.Matrix4f;


/**
 * Phase 34: something very large that hangs quite still: worked out once for the place it is at, and only handed on
 * after that. (A star destroyer has more plates than one wants to count sixty times a second.)
 */
public final class Still {
	private record Quad(MeshBuilder.Layer layer, float[] corners, float nx, float ny, float nz, int[] colours, int light, int anim) {
	}

	/** No more than a sky full of them. */
	private static final int MOST = 4;
	private static final Map<Object, Still> KEPT = new LinkedHashMap<>(8, 0.75F, true);

	private final Matrix4f at;
	private final List<Quad> quads = new ArrayList<>();

	private Still(Matrix4f at) {
		this.at = at;
	}

	/** Draws it as the pen stands now; key: which of them it is. */
	public static void draw(MeshBuilder b, Object key, Consumer<MeshBuilder> maker) {
		Matrix4f at = b.transform(new Matrix4f());
		Still still = KEPT.get(key);

		if (still == null || !still.at.equals(at, 1.0E-4F)) {
			Still made = new Still(at);
			maker.accept(new MeshBuilder((layer, corners, nx, ny, nz, colours, mode, fixed, anim, samples) -> made.quads
					.add(new Quad(layer, corners.clone(), nx, ny, nz, colours.clone(), mode == Mesh.LIGHT_WORLD ? -2 : mode == Mesh.LIGHT_FULL ? -1 : fixed, anim))).multiply(new Matrix4f(at)));
			still = made;
			KEPT.put(key, still);

			if (KEPT.size() > MOST) {
				KEPT.remove(KEPT.keySet().iterator().next());
			}
		}

		for (Quad q : still.quads) {
			b.raw(q.layer, q.corners, q.nx, q.ny, q.nz, q.colours, q.light, q.anim);
		}
	}
}
