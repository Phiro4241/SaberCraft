package com.phiro.sabercraft.client.planet;

import java.util.Arrays;
import java.util.Comparator;

import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;

/**
 * Which of many lamps are painted, and how much of each ({@link Shine}): the most worthy as far as the room goes. A lamp that loses its room, or finds some, fades
 * instead of going out or on from one picture to the next. One that has just come into the picture is there at once.
 */
public final class ShineShares {
	private Long2FloatOpenHashMap held = new Long2FloatOpenHashMap();

	/** For every lamp how much of it is painted now, 0..1; step: how much that may change since the last picture. */
	public float[] next(long[] keys, float[] worth, float[] costs, int most, float room, float step) {
		Integer[] order = new Integer[keys.length];
		float[] parts = new float[keys.length];

		for (int i = 0; i < order.length; i++) {
			order[i] = i;
			// (Two that are alike do not take turns.)
			parts[i] = worth[i] * (1.0F + 0.15F * this.held.getOrDefault(keys[i], 0.0F));
		}

		float[] rank = parts.clone();
		Arrays.sort(order, Comparator.comparingDouble(i -> -rank[i]));
		Long2FloatOpenHashMap next = new Long2FloatOpenHashMap();
		float all = 0.0F;
		int given = 0;

		for (int place = 0; place < order.length; place++) {
			int i = order[place];
			all += costs[i];
			float want = place >= most ? 0.0F : Math.clamp(room - all, 0.0F, 1.0F);
			float had = this.held.containsKey(keys[i]) ? this.held.get(keys[i]) : want;
			float part = had + Math.clamp(want - had, -step, step);
			next.put(keys[i], part);
			// (The list of the painter is only so long.)
			parts[i] = part > 0.004F && given < most ? part : 0.0F;
			given += parts[i] > 0.0F ? 1 : 0;
		}

		this.held = next;
		return parts;
	}
}
