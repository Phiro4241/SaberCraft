package com.phiro.sabercraft.planet.area.mist;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the walks of a stilt village: platforms and ways are drawn into one plan of heights (half blocks), then laid as
 * boards at once, with joists, a forest of poles down to the ground, and rails wherever one would fall. The rails stand just
 * outside the boards, so that whoever walks there finds every cell free.
 */
final class Decks {
	private static final Direction[] SIDES = {Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
	private final Map<Long, Integer> cells = new LinkedHashMap<>();
	private final Set<Long> free = new HashSet<>();
	private final Set<Long> bare = new HashSet<>();
	private final int seed;

	Decks(int seed) {
		this.seed = seed;
	}

	private static long key(int x, int z) {
		return (long) x << 32 | z & 0xFFFFFFFFL;
	}

	private static int x(long key) {
		return (int) (key >> 32);
	}

	private static int z(long key) {
		return (int) key;
	}

	/** A platform, both corners included; {@code feet}: where one stands on it. */
	Decks rect(int x0, int z0, int x1, int z1, double feet) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				this.cells.put(key(x, z), (int) Math.round(feet * 2.0));
			}
		}

		return this;
	}

	/** A platform with cut corners, which looks less like a drawing board. */
	Decks worn(int x0, int z0, int x1, int z1, double feet) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				int corner = Math.min(x - x0, x1 - x) + Math.min(z - z0, z1 - z);

				if (corner > 0 && (corner > 1 || Noise.hash(x, 5, z, this.seed) < 0.7F)) {
					this.cells.put(key(x, z), (int) Math.round(feet * 2.0));
				}
			}
		}

		return this;
	}

	Decks round(double cx, double cz, double r, double feet) {
		for (int x = (int) Math.floor(cx - r); x <= cx + r; x++) {
			for (int z = (int) Math.floor(cz - r); z <= cz + r; z++) {
				if (Math.hypot(x + 0.5 - cx, z + 0.5 - cz) <= r) {
					this.cells.put(key(x, z), (int) Math.round(feet * 2.0));
				}
			}
		}

		return this;
	}

	/** A way through points {x, z, feet}, {@code half} cells to each side; it rises in half steps. Cells that are laid already stay. */
	Decks way(double half, double[]... path) {
		for (int i = 0; i + 1 < path.length; i++) {
			double[] a = path[i];
			double[] b = path[i + 1];
			double dx = b[0] - a[0];
			double dz = b[1] - a[1];
			double l2 = Math.max(1.0E-6, dx * dx + dz * dz);

			for (int x = (int) Math.floor(Math.min(a[0], b[0]) - half); x <= Math.max(a[0], b[0]) + half; x++) {
				for (int z = (int) Math.floor(Math.min(a[1], b[1]) - half); z <= Math.max(a[1], b[1]) + half; z++) {
					double t = Math.clamp(((x + 0.5 - a[0]) * dx + (z + 0.5 - a[1]) * dz) / l2, 0.0, 1.0);

					if (Math.hypot(x + 0.5 - a[0] - dx * t, z + 0.5 - a[1] - dz * t) <= half) {
						this.cells.putIfAbsent(key(x, z), (int) Math.round((a[2] + (b[2] - a[2]) * t) * 2.0));
					}
				}
			}
		}

		return this;
	}

	/** No boards here (a hatch, a shaft). */
	Decks hole(int x0, int z0, int x1, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				this.cells.remove(key(x, z));
			}
		}

		return this;
	}

	/** No rail stands in these cells: a bridge, a gangway or a ladder begins there. */
	Decks free(int x0, int z0, int x1, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				this.free.add(key(x, z));
			}
		}

		return this;
	}

	/** No poles stand in these cells (something hangs or lies below). */
	Decks bare(int x0, int z0, int x1, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				this.bare.add(key(x, z));
			}
		}

		return this;
	}

	boolean has(int x, int z) {
		return this.cells.containsKey(key(x, z));
	}

	double feet(int x, int z) {
		return this.cells.getOrDefault(key(x, z), 0) / 2.0;
	}

	private boolean edge(int x, int z) {
		return !this.has(x - 1, z) || !this.has(x + 1, z) || !this.has(x, z - 1) || !this.has(x, z + 1);
	}

	/** Lays the boards: whole blocks, thin at the edges. Cells that are taken already stay as they are. */
	void lay(Canvas c, float tarred) {
		for (Map.Entry<Long, Integer> e : this.cells.entrySet()) {
			int x = x(e.getKey());
			int z = z(e.getKey());
			int h = e.getValue();
			boolean half = (h & 1) == 1;
			int y = half ? Math.floorDiv(h, 2) : h / 2 - 1;

			if (!c.open(x, y, z)) {
				continue;
			}

			int row = Math.floorDiv(z + (int) (Noise.hash(x, 0, 3, this.seed) * 9), 4);
			OsmaraBlocks.Family wood = Noise.hash(x, row, h, this.seed + 1) < tarred ? OsmaraBlocks.BOATWOOD : OsmaraBlocks.DRIFTWOOD;
			boolean spar = !half && !this.edge(x, z) && Noise.hash(x, row, h, this.seed + 2) < 0.045F;
			c.set(x, y, z, spar ? Building.axis(MistKit.BEAM, Direction.Axis.Z) : half ? wood.slab() : this.edge(x, z) ? wood.topSlab() : wood.full());
		}
	}

	/** Joists under the boards and poles down to the ground, wet and dark where the fog stands at night. */
	void legs(Canvas c, int everyX, int everyZ) {
		Map<Long, Integer> posts = new java.util.TreeMap<>();

		for (Map.Entry<Long, Integer> e : this.cells.entrySet()) {
			int x = x(e.getKey());
			int z = z(e.getKey());
			int h = e.getValue();
			int y = ((h & 1) == 1 ? Math.floorDiv(h, 2) : h / 2 - 1) - 1;

			if (Math.floorMod(x, everyX) != 1 || !c.open(x, y, z)) {
				continue;
			}

			boolean post = Math.floorMod(z + Math.floorDiv(x, everyX) * 2, everyZ) == 0 && !this.bare.contains(key(x, z));

			if (post) {
				pole(c, x, y, z, this.seed);
				posts.put(key(x, z), y);
			} else if (this.has(x, z - 1) && this.has(x, z + 1)) {
				c.set(x, y, z, Building.axis(MistKit.BEAM, Direction.Axis.Z));
			}
		}

		// Crossed poles between some neighbours, tied in the middle.
		for (Map.Entry<Long, Integer> e : posts.entrySet()) {
			int x = x(e.getKey());
			int z = z(e.getKey());
			int y = e.getValue();

			if (posts.containsKey(key(x, z + everyZ)) && Noise.hash(x, y, z, this.seed + 31) < 0.42F && c.open(x, y - 3, z + 2)) {
				c.prop("mist_brace", x + 0.5, y - 1.0, z + 0.5 + everyZ / 2.0, 90, (everyZ - 4) + 4 * (int) (Noise.hash(x, y, z, 32) * 64));
			}
		}
	}

	/** A pole from a cell down to the ground; a few lean. */
	static void pole(Canvas c, int x, int y, int z, int seed) {
		float lean = Noise.hash(x, 1, z, seed + 4);
		int ground = c.top(x, z, y);

		if (lean < 0.3F && y - ground > 12) {
			double dx = (Noise.hash(x, 2, z, seed) - 0.5) * 5.0;
			double dz = (Noise.hash(x, 3, z, seed) - 0.5) * 5.0;
			int bx = (int) Math.round(x + dx);
			int bz = (int) Math.round(z + dz);
			int low = c.top(bx, bz, y) - 1;
			int lx = x;
			int lz = z;

			for (int h = y; h >= low; h--) {
				double t = (y - h) / (double) Math.max(1, y - low);
				int px = (int) Math.round(x + dx * t);
				int pz = (int) Math.round(z + dz * t);

				if (px != lx && pz != lz && c.open(px, h + 1, lz)) {
					// (Never only over the corner.)
					c.set(px, h + 1, lz, timber(px, h + 1, lz, seed));
				}

				lx = px;
				lz = pz;

				if (c.open(px, h, pz)) {
					c.set(px, h, pz, timber(px, h, pz, seed));
				}
			}

			return;
		}

		c.down(x, y, z, (px, py, pz) -> timber(px, py, pz, seed));
	}

	/** The wood of a pole at a height. */
	static BlockState timber(int x, int y, int z, int seed) {
		// (One pole, one wood: leaning ones change their cell now and then, so the choice is made for a few cells together.)
		float own = Noise.hash(Math.floorDiv(x + 1, 3), 5, Math.floorDiv(z + 1, 3), seed + 9);
		int tide = 73 + (int) (own * 2.99F);

		if (y > tide) {
			return own * 7 % 1 < 0.6F ? MistKit.BEAM : MistKit.LOG;
		}

		// A crust where the fog's surface stands night after night, and shells at the foot from older water.
		if (y == tide && own * 13 % 1 < 0.45F || y < 54 + (int) (own * 31 % 1 * 5)) {
			return OsmaraBlocks.BARNACLE_STONE.state();
		}

		return MistKit.WET;
	}

	/** One edge cell: the free cell outside, its side, the height of the feet in half blocks. */
	private record Edge(int x, int z, int h) {
	}

	/** Rails round everything; now and then a pole that comes up from the ground and stands higher. Returns those poles: the free cell on top (y -1: only a piece of rail to hang something over), the way out, the height of the feet. */
	List<int[]> rails(Canvas c, float lost) {
		List<int[]> poles = new ArrayList<>();

		for (Direction out : SIDES) {
			boolean along = out.getAxis() == Direction.Axis.Z;
			Map<Long, Edge> edges = new java.util.TreeMap<>();

			for (Map.Entry<Long, Integer> e : this.cells.entrySet()) {
				int x = x(e.getKey()) + out.getStepX();
				int z = z(e.getKey()) + out.getStepZ();
				int h = e.getValue();
				int y = Math.floorDiv(h, 2);

				if (this.has(x, z) || this.free.contains(key(x, z)) || !c.open(x, y, z) || !c.open(x, y - 1, z) || !c.open(x, y - 2, z)
						|| !c.open(x - out.getStepX(), y + ((h & 1) == 1 ? 1 : 0), z - out.getStepZ())) {
					continue;
				}

				edges.put(along ? key(z, x) : key(x, z), new Edge(x, z, h));
			}

			List<Edge> run = new ArrayList<>();

			for (Edge e : edges.values()) {
				if (!run.isEmpty()) {
					Edge last = run.getLast();
					boolean next = e.h == last.h && (along ? e.z == last.z && e.x == last.x + 1 : e.x == last.x && e.z == last.z + 1);

					if (!next) {
						this.rail(c, run, out, along, lost, poles);
						run.clear();
					}
				}

				run.add(e);
			}

			this.rail(c, run, out, along, lost, poles);
		}

		return poles;
	}

	private void rail(Canvas c, List<Edge> run, Direction out, boolean along, float lost, List<int[]> poles) {
		int i = 0;
		int n = run.size();

		while (i < n) {
			Edge e = run.get(i);
			float h = Noise.hash(e.x, e.h, e.z, this.seed + 20);

			// A pole instead of a piece of rail, every so often.
			if (n >= 3 && i > 0 && h < 0.3F && !this.bare.contains(key(e.x, e.z))) {
				int top = Math.floorDiv(e.h, 2) + (Noise.hash(e.x, 7, e.z, this.seed) < 0.55F ? 2 : 0);

				for (int y = Math.floorDiv(e.h, 2) - 1; y <= top; y++) {
					c.set(e.x, y, e.z, timber(e.x, y, e.z, this.seed));
				}

				pole(c, e.x, Math.floorDiv(e.h, 2) - 2, e.z, this.seed);
				poles.add(new int[] {e.x, top + 1, e.z, out.getStepX(), out.getStepZ(), Math.floorDiv(e.h, 2)});
				i++;
				continue;
			}

			int left = n - i;
			int length = left >= 4 ? 4 : left >= 2 ? 2 : 1;

			if (h > 1.0F - lost && length < 4) {
				i += length;
				continue;
			}

			// (No pole: a lantern may hang over the rail all the same.)
			if (length == 4 && Noise.hash(e.x, 9, e.z, this.seed + 22) < 0.3F) {
				poles.add(new int[] {e.x + (along ? 1 : 0), -1, e.z + (along ? 0 : 1), out.getStepX(), out.getStepZ(), Math.floorDiv(e.h, 2)});
			}

			double mid = (length - 1) / 2.0;
			c.prop("mist_rail_" + length, e.x + 0.5 + (along ? mid : 0.0), e.h / 2.0, e.z + 0.5 + (along ? 0.0 : mid), Building.yaw(out),
					(int) (Noise.hash(e.x, e.h, e.z, this.seed + 21) * 1024));
			i += length;
		}
	}
}
