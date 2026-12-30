package com.phiro.sabercraft.client.interior;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import net.minecraft.client.renderer.SubmitNodeCollector;

/**
 * Phase 34: something very large that hangs quite still and is lit by the sun of space: worked out once for the place
 * it is at, and after that handed to every frame as it is, only what can be seen of it. (A star destroyer has more
 * plates than one wants to count sixty times a second.)
 */
public final class Still {
	/** No more than a sky full of them. */
	private static final int MOST = 4;
	private static final Map<Object, Still> KEPT = new LinkedHashMap<>(8, 0.75F, true);
	/** Those that are to be seen in this frame. */
	private static final List<Still> NOW = new ArrayList<>();
	/** Whether a frame is being drawn that asks for them at its end. */
	private static boolean open;

	private final Matrix4f at;
	private final MeshPainter painter = new MeshPainter();

	private Still(Matrix4f at) {
		this.at = at;
	}

	/** A frame begins that calls {@link #submit} when everything is drawn. */
	public static void begin() {
		NOW.clear();
		open = true;
	}

	/** Draws it as the pen stands now; key: which of them it is. */
	public static void draw(MeshBuilder b, Object key, Consumer<MeshBuilder> maker) {
		if (!open) {
			maker.accept(b.push());
			b.pop();
			return;
		}

		Matrix4f at = b.transform(new Matrix4f());
		Still still = KEPT.get(key);

		if (still == null || !still.at.equals(at, 1.0E-4F)) {
			still = new Still(at);
			maker.accept(still.painter.pen().multiply(new Matrix4f(at)));
			KEPT.put(key, still);

			if (KEPT.size() > MOST) {
				KEPT.remove(KEPT.keySet().iterator().next());
			}
		}

		NOW.add(still);
	}

	/** Hands what was drawn since the frame began to the game; the pose is where the pen's zero is. {@code look} null: nothing of it is to be seen (a shadow pass). */
	public static void submit(SubmitNodeCollector collector, PoseStack pose, float seconds, MeshPainter.@Nullable Look look) {
		if (look != null) {
			for (Still still : NOW) {
				still.painter.submitSeen(collector, pose, seconds, look);
			}
		}

		NOW.clear();
		open = false;
	}
}
