package com.phiro.sabercraft.client.voyage;

import java.util.LinkedHashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;

/**
 * Phase 34: the models of everyone and everything that moves in the second chapter, by the first
 * part of an actor's look ({@code docker:12} is drawn by {@code docker}).
 */
public final class ActorModels {
	/** Draws an actor: the pen stands at its feet, turned the way it faces (the front is +z) and scaled to its size. */
	@FunctionalInterface
	public interface Model {
		/** {@code detail}: 2 near by, 1 at some distance, 0 far off (a few boxes). */
		void draw(MeshBuilder b, ActorView actor, int detail);
	}

	private static final Map<String, Model> ALL = new LinkedHashMap<>();
	/** How far off a model is drawn (blocks), where it is not the usual distance. */
	private static final Map<String, Float> RANGE = new LinkedHashMap<>();
	/** How far from its place something of a large model is drawn (blocks): so it is not left out while part of it is seen. */
	private static final Map<String, Float> SIZE = new LinkedHashMap<>();
	private static boolean ready;

	private ActorModels() {
	}

	public static void add(String look, Model model) {
		if (ALL.put(look, model) != null) {
			throw new IllegalStateException("Model twice: " + look);
		}
	}

	/** A model seen from further away than people (ships, large creatures). */
	public static void add(String look, float range, Model model) {
		add(look, model);
		RANGE.put(look, range);
	}

	/** A large model (ships): seen from that far, and that large round its place. */
	public static void add(String look, float range, float size, Model model) {
		add(look, range, model);
		SIZE.put(look, size);
	}

	/** Its size if it is a large one, 0: as large as its actor's body says. */
	public static float size(String look) {
		return SIZE.getOrDefault(look, 0.0F);
	}

	public static @Nullable Model of(String look) {
		init();
		Model model = ALL.get(look);
		return model == null && look.equals("prop") ? PROP : model;
	}

	/** {@code prop:<id>} or {@code prop:<id>:<variant>}: any prop of the land as a thing that can be moved or taken away. */
	private static final Model PROP = (b, a, detail) -> {
		String[] name = a.variant.split(":");
		com.phiro.sabercraft.client.planet.PropModels.Model model = com.phiro.sabercraft.client.planet.PropModels.of(name[0]);

		if (model != null) {
			model.draw(b, name.length > 1 ? Integer.parseInt(name[1]) : 0);
		}
	};

	public static float range(String look) {
		return RANGE.getOrDefault(look, 96.0F);
	}

	public static Map<String, Model> all() {
		init();
		return ALL;
	}

	/** Every group of models, once. */
	private static synchronized void init() {
		if (ready) {
			return;
		}

		ready = true;
		com.phiro.sabercraft.client.voyage.figure.Figures.init();
		com.phiro.sabercraft.client.voyage.craft.CraftActors.init();
		com.phiro.sabercraft.client.voyage.creature.Beasts.init();
		com.phiro.sabercraft.client.voyage.ui.FindModels.init();
		com.phiro.sabercraft.client.voyage.quest.QuestModels.init();
	}

	/** Someone whose model is missing: a grey figure, so that it is noticed. */
	static void unknown(MeshBuilder b, ActorView actor) {
		b.layer(MeshBuilder.Layer.SOLID).worldLight().colour(0xFF9A8A9A).fit(InteriorAtlas.WHITE);
		b.box(-0.22F, 0.0F, -0.13F, 0.22F, 1.4F, 0.13F);
		b.box(-0.2F, 1.42F, -0.2F, 0.2F, 1.82F, 0.2F);
		b.white();
	}
}
