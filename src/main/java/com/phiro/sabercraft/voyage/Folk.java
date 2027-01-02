package com.phiro.sabercraft.voyage;

import java.util.Set;
import java.util.function.Consumer;

/**
 * Phase 34: everyone of the second chapter: how tall and broad their bodies are (for hits, talks and
 * the crosshair) and what they usually have in their hands. The figures themselves are drawn by the
 * client ({@code client.voyage.figure}); a new look needs a line here only if its body is not a grown
 * person's.
 */
public final class Folk {
	private static final Set<String> DROIDS = Set.of("repair", "dockdroid", "seventeen", "r2v7", "m31", "lifter", "brush", "courier", "clerk", "lamper", "fogeye", "salvor");
	private static boolean done;

	private Folk() {
	}

	public static synchronized void init() {
		if (done) {
			return;
		}

		done = true;
		// Who lives in the town.
		resident("sefa", 0.37F, 1.85F, "");
		resident("oswin", 0.35F, 1.86F, "");
		resident("juna", 0.34F, 1.75F, "");
		resident("marl", 0.44F, 1.88F, "");
		resident("bo", 0.42F, 1.97F, "");
		resident("oda", 0.36F, 1.82F, "");
		resident("pip", 0.28F, 1.28F, "");
		resident("ansa", 0.35F, 1.83F, "");
		resident("nilo", 0.35F, 1.95F, "");
		resident("bexa", 0.37F, 1.7F, "");
		resident("tarn", 0.36F, 1.87F, "");
		resident("denn", 0.36F, 1.85F, "");
		resident("hesk", 0.36F, 2.08F, "");
		resident("merrit", 0.33F, 1.66F, "cane");
		resident("caro", 0.35F, 1.81F, "");
		resident("seventeen", 0.46F, 1.8F, "");
		People.resident("clause", "clerk:0", body(0.34F, 1.85F, ""));
		People.kind("clerk", body(0.34F, 1.85F, ""));
		// Who lives farther out, comes and goes, or is met on the way.
		person("wenna", 0.34F, 1.72F, "cane");
		person("ilyra", 0.35F, 1.82F, "");
		person("elin", 0.26F, 1.13F, "");
		person("thorne", 0.35F, 1.86F, "");
		person("stroud", 0.52F, 2.12F, "archammer+shield");
		person("vane", 0.38F, 1.89F, "");
		person("jorin", 0.4F, 1.94F, "");
		person("corin", 0.33F, 1.83F, "");
		person("rusk", 0.42F, 1.93F, "");
		person("kesh", 0.35F, 1.86F, "");
		person("twin", 0.35F, 1.87F, "");
		person("twin2", "twin:2", 0.35F, 1.87F, "");
		// The crew.
		person("kestrel", 0.35F, 1.84F, "");
		person("mira", 0.35F, 1.84F, "");
		person("dax", 0.36F, 1.85F, "");
		person("rorrak", 0.46F, 2.3F, "");
		person("tamsin", 0.35F, 1.84F, "");
		person("hale", 0.35F, 1.86F, "");
		person("r2v7", 0.34F, 1.15F, "");
		person("m31", 0.24F, 0.4F, "");
		// People without a name.
		kind("docker", 0.42F, 1.9F, "");
		kind("fisher", 0.38F, 1.88F, "");
		kind("farmer", 0.38F, 1.86F, "");
		kind("woman", 0.35F, 1.8F, "");
		kind("man", 0.36F, 1.86F, "");
		kind("child", 0.27F, 1.25F, "");
		kind("old", 0.36F, 1.76F, "");
		kind("rebel", 0.36F, 1.86F, "");
		kind("scientist", 0.36F, 1.84F, "");
		kind("patient", 0.35F, 1.82F, "");
		kind("prisoner", 0.35F, 1.82F, "");
		// Soldiers.
		kind("storm", 0.38F, 1.86F, "rifle");
		kind("shock", 0.38F, 1.86F, "rifle");
		kind("scout", 0.36F, 1.86F, "rifle");
		kind("heavy", 0.5F, 2.03F, "cannon");
		kind("elite", 0.4F, 1.98F, "electrostaff");
		kind("officer", 0.36F, 1.88F, "");
		// Droids.
		kind("dockdroid", 0.46F, 1.85F, "");
		kind("repair", 0.26F, 0.95F, "");
		kind("probe", 0.45F, 2.1F, "");
		kind("lifter", 0.46F, 1.5F, "");
		kind("brush", 0.26F, 0.45F, "");
		kind("courier", 0.3F, 1.15F, "");
		kind("fogeye", 0.4F, 2.1F, "");
		kind("salvor", 0.5F, 1.0F, "");
		kind("lamper", 0.33F, 1.9F, "");
		// The beasts.
		kind("strider", 0.7F, 3.2F, "");
		kind("fogjaw", 0.42F, 0.95F, "");
		kind("gull", 0.2F, 0.42F, "");
		kind("cat", 0.2F, 0.42F, "");
		kind("crab", 0.75F, 1.15F, "");
		kind("crabmother", 2.6F, 3.8F, "");
		kind("ray", 1.5F, 0.6F, "");
		kind("singer", 7.0F, 6.0F, "");
		kind("calf", 0.9F, 1.6F, "");
		kind("warden", 1.2F, 2.6F, "");
		kind("anchor", 0.7F, 1.3F, "");
		kind("oldtooth", 1.0F, 2.3F, "");
		kind("interrogator", 0.32F, 1.75F, "");

		// What lies in one's hands or goes along with one is nothing to bump into.
		for (String look : new String[] {"droidarms", "carried", "line", "slipnet", "carve", "fogglow", "thing"}) {
			kind(look, 0.0F, 0.1F, "");
		}
	}

	/** Whether somebody who looks so is a machine (that goes about by itself, however small it is). */
	public static boolean droid(String look) {
		int colon = look.indexOf(':');
		int plus = look.indexOf('+');
		int end = colon < 0 ? plus : plus < 0 ? colon : Math.min(colon, plus);
		return DROIDS.contains(end < 0 ? look : look.substring(0, end));
	}

	private static Consumer<Actor> body(float radius, float height, String held) {
		return actor -> {
			actor.radius = radius;
			actor.height = height;
			actor.held = held;
		};
	}

	/** (Their kind too, so that somebody else who looks so has the same body.) */
	private static void resident(String key, float radius, float height, String held) {
		Consumer<Actor> body = body(radius, height, held);
		People.resident(key, key, body);
		People.kind(key, body);
	}

	private static void person(String key, float radius, float height, String held) {
		person(key, key, radius, height, held);
		People.kind(key, body(radius, height, held));
	}

	private static void person(String key, String look, float radius, float height, String held) {
		People.person(key, look, body(radius, height, held));
	}

	private static void kind(String look, float radius, float height, String held) {
		People.kind(look, body(radius, height, held));
	}
}
