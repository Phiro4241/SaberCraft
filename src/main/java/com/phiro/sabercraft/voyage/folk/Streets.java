package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraWorld;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the ways through the streets and houses, looked for on a thread of their own in the map
 * the world is copied from: people walk where nobody is, too, and nobody waits for them.
 */
final class Streets {
	/** Places looked at before a way is given up. */
	private static final int LIMIT = 60000;
	private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(run -> {
		Thread thread = new Thread(run, "SaberCraft streets");
		thread.setDaemon(true);
		thread.setPriority(Thread.NORM_PRIORITY - 1);
		return thread;
	});
	/** (Only on that thread.) The last few states of the world. */
	private static final Map<Set<String>, Ways> NETS = new LinkedHashMap<>(8, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Set<String>, Ways> eldest) {
			return this.size() > 3;
		}
	};

	private Streets() {
	}

	/** Something else that takes a moment and nobody waits for. */
	static void later(Runnable what) {
		WORKER.execute(() -> {
			try {
				what.run();
			} catch (RuntimeException error) {
				com.phiro.sabercraft.SaberCraft.LOGGER.error("Voyage life: could not be read", error);
			}
		});
	}

	/** What of the world's changes stands on this player's planet now. */
	static Set<String> shown(VoyageSession s) {
		return OsmaraWorld.shown(Osmara.index(s.origin(Where.PLANET).getX()));
	}

	/**
	 * The way from one place to another. Its first point is where one stands up from (a seat, a bed),
	 * its last where one stands before sitting down. {@code right}: how far to the right one keeps
	 * where there is room, so that people pass each other. Null in it: there is none.
	 */
	static CompletableFuture<@Nullable List<Vec3>> way(Set<String> overlays, Where from, boolean leaves, Where to, boolean arrives, double right) {
		return CompletableFuture.supplyAsync(() -> find(overlays, from, leaves, to, arrives, right), WORKER);
	}

	static @Nullable List<Vec3> find(Set<String> overlays, Where from, boolean leaves, Where to, boolean arrives, double right) {
		Ways ways = NETS.computeIfAbsent(overlays, Ways::over);
		List<Vec3> way = ways.beside(from, leaves, to, arrives, LIMIT);
		return way == null || way.size() < 5 || right <= 0.0 ? way : aside(ways, way, right);
	}

	/** The same way, kept to the right of it where the ground allows. */
	private static List<Vec3> aside(Ways ways, List<Vec3> way, double right) {
		int n = way.size();
		double[] off = new double[n];

		for (int i = 2; i < n - 2; i++) {
			Vec3 p = way.get(i);
			Vec3 d = way.get(i + 1).subtract(way.get(i - 1));
			double l = Math.hypot(d.x, d.z);

			if (l < 1.0E-3 || ways.door((int) Math.floor(p.x), p.y, (int) Math.floor(p.z))) {
				continue;
			}

			double rx = -d.z / l;
			double rz = d.x / l;

			for (double k = right; k > 0.1; k -= 0.2) {
				double edge = k + 0.38;

				if (!Double.isNaN(ways.floor(p.x + rx * k, p.y, p.z + rz * k, 0.3)) && !Double.isNaN(ways.floor(p.x + rx * edge, p.y, p.z + rz * edge, 0.3))) {
					off[i] = k;
					break;
				}
			}
		}

		List<Vec3> moved = new ArrayList<>(n);

		for (int i = 0; i < n; i++) {
			Vec3 p = way.get(i);
			// (Never farther than beside its neighbours: no zigzag.)
			double k = i < 2 || i >= n - 2 ? 0.0 : Math.min(off[i], Math.min((off[i - 1] + off[i]) * 0.5 + 0.12, (off[i + 1] + off[i]) * 0.5 + 0.12));

			if (k < 0.08) {
				moved.add(p);
				continue;
			}

			Vec3 d = way.get(i + 1).subtract(way.get(i - 1));
			double l = Math.hypot(d.x, d.z);
			double x = p.x - d.z / l * k;
			double z = p.z + d.x / l * k;
			double floor = ways.floor(x, p.y, z, 0.62);
			moved.add(Double.isNaN(floor) ? p : new Vec3(x, floor, z));
		}

		return moved;
	}
}
