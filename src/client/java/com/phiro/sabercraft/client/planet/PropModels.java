package com.phiro.sabercraft.client.planet;

import java.util.LinkedHashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.interior.MeshBuilder;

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
