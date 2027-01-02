package com.phiro.sabercraft.planet.area.wilds;

import java.util.Arrays;
import java.util.List;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.Terrain;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Phase 34: what the open land is like at a place: how high one stands, what it is made of, what is there already. Reckoned from
 * the land's own numbers where it is plain (that costs next to nothing), read from the finished land where rock was cut. Remembers
 * what the wilds changed and where nothing may grow any more.
 */
final class Ground {
	/** What a spot is made of. */
	enum Kind {
		TURF, HEATH, MOSS, EARTH, ROCK, SAND, MUD, SHELLS, ALGAE, SEAFLOOR, SALT, SALT_DIRTY, REEF, BONE, DEEP, SILT;

		boolean shelf() {
			return this == TURF || this == HEATH || this == MOSS || this == EARTH;
		}
	}

	private static final int N = Osmara.SIZE;
	private static final Kind[] KINDS = Kind.values();
	final Canvas c;
	private final Terrain terrain = new Terrain();
	private final Terrain.Column column = new Terrain.Column();
	private final Noise detail = new Noise(7102);
	private final Noise paint = new Noise(7104);
	/** Height of the feet (NaN: not asked for yet), kind, how much is taken (0: free; 1: nothing big; 2: nothing at all). */
	private final float[] feet = new float[N * N];
	private final byte[] kind = new byte[N * N];
	private final byte[] taken = new byte[N * N];
	/** The cells of the ramps: what is laid beside them leaves them alone. */
	private final java.util.BitSet firm = new java.util.BitSet(N * N);
	/** Where one drives: the middle of every way and course. */
	private final java.util.BitSet lane = new java.util.BitSet(N * N);

	Ground(Canvas c) {
		this.c = c;
		Arrays.fill(this.feet, Float.NaN);
	}

	/**
	 * Has the land made where it has to be asked (at cliffs, stacks, the canyon) and a way comes by, by all cores at once: that is most of the work here.
	 */
	static void prepare(Canvas c, List<double[][]> ways) {
		boolean[] near = new boolean[N / 16 * (N / 16)];

		for (double[][] way : ways) {
			for (int i = 0; i + 1 < way.length; i++) {
				double l = Math.max(1.0, Math.hypot(way[i + 1][0] - way[i][0], way[i + 1][1] - way[i][1]));

				for (double t = 0.0; t <= l; t += 8.0) {
					int cx = (int) Math.floor((way[i][0] + (way[i + 1][0] - way[i][0]) * t / l) / 16.0);
					int cz = (int) Math.floor((way[i][1] + (way[i + 1][1] - way[i][1]) * t / l) / 16.0);

					for (int k = 0; k < 9; k++) {
						int x = cx - 1 + k % 3;
						int z = cz - 1 + k / 3;

						if (x >= 0 && z >= 0 && x < N / 16 && z < N / 16) {
							near[z * (N / 16) + x] = true;
						}
					}
				}
			}
		}

		java.util.stream.IntStream.range(0, near.length).parallel().filter(i -> near[i]).forEach(i -> {
			Terrain terrain = new Terrain();
			Terrain.Column k = new Terrain.Column();
			int x0 = i % (N / 16) * 16;
			int z0 = i / (N / 16) * 16;

			for (int j = 0; j < 25; j++) {
				terrain.column(x0 + j % 5 * 4 - (j % 5) / 4, z0 + j / 5 * 4 - (j / 5) / 4, k);

				if (cut(k)) {
					c.land(x0, z0);
					return;
				}
			}
		});
	}

	/** Whether the land here is more than a height with a layer on it: near cliffs and stacks it leans over, has ledges and holes. */
	private static boolean cut(Terrain.Column k) {
		return Math.abs(k.shelf) < 26.5 || Math.abs(k.ridge) < 26.5 || k.trench < 2.7 || k.stack > -13.5 || k.top > 118.0 && (k.shelf > 0.0 || k.ridge > 0.0);
	}

	static boolean on(int x, int z) {
		return x >= 0 && z >= 0 && x < N && z < N;
	}

	/** The feet's height on a cell. */
	double feet(int x, int z) {
		if (!on(x, z)) {
			this.terrain.column(x, z, this.column);
			return Math.max(this.column.floor, this.column.shelf > 0.0 || this.column.ridge > 0.0 ? this.column.top : 0.0) + 1.0;
		}

		int i = z * N + x;

		if (Float.isNaN(this.feet[i])) {
			this.look(x, z, i);
		}

		return this.feet[i];
	}

	/** Whether it is known here without having the land made (false: at cliffs and stacks nobody has asked about yet). */
	boolean easy(int x, int z) {
		int i = z * N + x;

		if (Float.isNaN(this.feet[i])) {
			this.terrain.column(x, z, this.column);

			if (cut(this.column)) {
				return false;
			}

			this.look(x, z, i);
		}

		return true;
	}

	double feet(double x, double z) {
		return this.feet((int) Math.floor(x), (int) Math.floor(z));
	}

	/** The highest solid cell under the feet. */
	int top(int x, int z) {
		return (int) Math.floor(this.feet(x, z) + 1.0E-4) - 1;
	}

	Kind kind(int x, int z) {
		if (!on(x, z)) {
			return Kind.DEEP;
		}

		this.feet(x, z);
		return KINDS[this.kind[z * N + x]];
	}

	Kind kind(double x, double z) {
		return this.kind((int) Math.floor(x), (int) Math.floor(z));
	}

	/** How steep it is: blocks up or down over two blocks to each side, the greater one. */
	double steep(double x, double z) {
		int xx = (int) Math.floor(x);
		int zz = (int) Math.floor(z);
		return Math.max(Math.abs(this.feet(xx + 2, zz) - this.feet(xx - 2, zz)), Math.abs(this.feet(xx, zz + 2) - this.feet(xx, zz - 2)));
	}

	private void look(int x, int z, int i) {
		Terrain.Column k = this.column;
		this.terrain.column(x, z, k);

		if (cut(k)) {
			int y = this.c.land(x, z);
			BlockState over = this.c.get(x, y + 1, z);
			this.feet[i] = (float) (y + 1 + (over.is(Blocks.SNOW) ? (over.getValue(BlockStateProperties.LAYERS)) / 8.0 : 0.0));
			this.kind[i] = (byte) of(OsmaraBlocks.cubeOf(this.c.get(x, y, z)), k).ordinal();
			return;
		}

		boolean land = k.shelf > 0.0 || k.ridge > 0.0;
		double height = land ? Math.max(k.top, k.floor) : k.floor;
		int s = (int) Math.floor(height);
		Kind what = this.what(x, z, k, land);
		double layer = 0.0;

		if (what != Kind.EARTH && k.salt <= 0.62) {
			int eighths = (int) Math.round((height - s) * 8.0);
			layer = Math.min(eighths, 7) / 8.0;
		}

		this.feet[i] = (float) (s + 1 + layer);
		this.kind[i] = (byte) what.ordinal();
	}

	/** (The same fields as the land is painted with.) */
	private Kind what(int x, int z, Terrain.Column k, boolean land) {
		double patch = this.paint.fbm(x, z, 26.0, 3);
		double fray = this.detail.fbm(x, z, 5.0, 2) * 0.10;
		double field = this.paint.fbm(x + 900.0, z, 120.0, 3) + fray;
		double other = this.paint.fbm(x, z + 900.0, 80.0, 3) - fray;

		if (land) {
			return k.bare + patch * 0.5 >= 0.42 ? Kind.ROCK : patch > 0.46 ? Kind.EARTH : field > 0.16 ? Kind.HEATH : other > 0.18 ? Kind.MOSS : Kind.TURF;
		}

		if (k.deep > 0.45) {
			return Kind.DEEP;
		}

		if (k.salt > 0.55) {
			return Kind.SALT;
		}

		if (k.reef > 0.45 + fray * 2.0) {
			return Kind.REEF;
		}

		if (k.bone > 0.5) {
			return Kind.BONE;
		}

		if (k.salt > 0.12 + patch * 0.4) {
			return patch > 0.1 ? Kind.SALT : Kind.SALT_DIRTY;
		}

		return patch > 0.42 ? Kind.SHELLS : field > 0.13 ? Kind.SAND : field < -0.15 ? Kind.MUD : other > 0.16 ? Kind.ALGAE : other < -0.26 ? Kind.SALT_DIRTY : Kind.SEAFLOOR;
	}

	private static Kind of(OsmaraBlocks.Cube cube, Terrain.Column k) {
		if (cube == null) {
			return Kind.EARTH;
		}

		if (cube == OsmaraBlocks.SALT_TURF) {
			return Kind.TURF;
		}

		if (cube == OsmaraBlocks.HEATH) {
			return Kind.HEATH;
		}

		if (cube == OsmaraBlocks.SHELF_MOSS) {
			return Kind.MOSS;
		}

		if (k.shelf > 0.0 && k.top > 84.0 || k.ridge > 0.0 && k.top > 84.0) {
			return cube == OsmaraBlocks.SEAFLOOR || cube == OsmaraBlocks.SHELL_GRIT ? Kind.EARTH : Kind.ROCK;
		}

		if (cube == OsmaraBlocks.DEEP_SILT) {
			return Kind.SILT;
		}

		if (k.reef > 0.45) {
			return Kind.REEF;
		}

		if (cube == OsmaraBlocks.RIPPLE_SAND) {
			return Kind.SAND;
		}

		if (cube == OsmaraBlocks.DRIED_MUD) {
			return Kind.MUD;
		}

		if (cube == OsmaraBlocks.SHELL_GRIT) {
			return Kind.SHELLS;
		}

		if (cube == OsmaraBlocks.ALGAE_CRUST) {
			return Kind.ALGAE;
		}

		if (cube == OsmaraBlocks.SALT || cube == OsmaraBlocks.SALT_CRACKED) {
			return Kind.SALT;
		}

		return cube == OsmaraBlocks.SALT_DIRTY ? Kind.SALT_DIRTY : cube == OsmaraBlocks.SEAFLOOR ? Kind.SEAFLOOR : Kind.ROCK;
	}

	/** How deep in a field of sand a spot lies: below 0.13 there is none. */
	double sand(int x, int z) {
		return this.paint.fbm(x + 900.0, z, 120.0, 3) + this.detail.fbm(x, z, 5.0, 2) * 0.10;
	}

	/** Free of everything within {@code r} blocks (looked at in eight directions and in the middle). */
	boolean free(double x, double z, double r, int most) {
		if (this.taken(x, z) > most) {
			return false;
		}

		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4;

			if (this.taken(x + Math.cos(a) * r, z + Math.sin(a) * r) > most) {
				return false;
			}
		}

		return true;
	}

	/** Whether the ground is the same height (within {@code most}) over a square of {@code r} blocks to each side. */
	boolean level(double x, double z, int r, double most) {
		double y = this.feet(x, z);

		for (int i = -r; i <= r; i += r) {
			for (int k = -r; k <= r; k += r) {
				if (Math.abs(this.feet(x + i, z + k) - y) > most) {
					return false;
				}
			}
		}

		return true;
	}

	// --- Changing it --------------------------------------------------------------------------------------

	/** What the land there would show on top: its cube. */
	static OsmaraBlocks.Cube cube(Kind kind) {
		return switch (kind) {
			case TURF -> OsmaraBlocks.SALT_TURF;
			case HEATH -> OsmaraBlocks.HEATH;
			case MOSS -> OsmaraBlocks.SHELF_MOSS;
			case EARTH, SEAFLOOR -> OsmaraBlocks.SEAFLOOR;
			case SAND -> OsmaraBlocks.RIPPLE_SAND;
			case MUD -> OsmaraBlocks.DRIED_MUD;
			case SHELLS, BONE -> OsmaraBlocks.SHELL_GRIT;
			case ALGAE -> OsmaraBlocks.ALGAE_CRUST;
			case SALT -> OsmaraBlocks.SALT;
			case SALT_DIRTY -> OsmaraBlocks.SALT_DIRTY;
			case DEEP, SILT -> OsmaraBlocks.DEEP_SILT;
			case REEF, ROCK -> OsmaraBlocks.SHELFSTONE;
		};
	}

	/** Boards: the only top that may lie half a block high. */
	private static boolean boards(BlockState top) {
		return top == OsmaraBlocks.DRIFTWOOD.full();
	}

	/**
	 * Gives a column a new height and a new top: fills up with {@code body} or cuts away what is over it (as far up as the old
	 * ground went and four cells more), a thin layer makes the rest of the height where the top is one of the planet's cubes.
	 */
	void lay(int x, int z, double height, BlockState top, BlockState body) {
		if (!on(x, z)) {
			return;
		}

		int old = this.top(x, z);
		boolean cube = OsmaraBlocks.cubeOf(top) != null;
		int eighths = (int) Math.round(height * 8.0);

		if (boards(top)) {
			eighths = Math.floorDiv(eighths + 2, 4) * 4;
		} else if (!cube) {
			eighths = Math.floorDiv(eighths + 4, 8) * 8;
		}

		int base = Math.floorDiv(eighths, 8);
		int rest = Math.floorMod(eighths, 8);

		for (int y = old + 1; y < base - 1; y++) {
			this.c.set(x, y, z, body);
		}

		this.c.set(x, base - 1, z, top);

		if (base - 1 > old + 1 || base - 1 < old - 1) {
			// (Below a cut the rock shows; below a bank its body.)
			this.c.set(x, base - 2, z, body);
		}

		for (int y = base; y <= old + 1; y++) {
			this.c.air(x, y, z);
		}

		if (rest > 0) {
			this.c.set(x, base, z, boards(top) ? OsmaraBlocks.DRIFTWOOD.slab() : OsmaraBlocks.layer(rest));
		} else {
			this.c.air(x, base, z);
		}

		this.feet[z * N + x] = (float) (base + rest / 8.0);
	}

	/** Something solid stands there now, its highest block at {@code y}. */
	void raise(int x, int z, int y) {
		if (on(x, z)) {
			this.feet[z * N + x] = y + 1.0F;
		}
	}

	/** Half a block more stands on it (a slab). */
	void halve(int x, int z) {
		if (on(x, z)) {
			this.feet[z * N + x] += 0.5F;
		}
	}

	/** Only another surface; the height stays. */
	void cover(int x, int z, BlockState top) {
		if (on(x, z)) {
			this.c.set(x, this.top(x, z), z, top);
		}
	}

	/** After something was built there by other means: looks again. */
	void again(int x0, int z0, int x1, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				if (on(x, z)) {
					int y = this.c.top(x, z);
					BlockState over = this.c.get(x, y + 1, z);
					this.feet[z * N + x] = (float) (y + 1 + (over.is(Blocks.SNOW) ? over.getValue(BlockStateProperties.LAYERS) / 8.0 : 0.0));
				}
			}
		}
	}

	// --- Whose it is --------------------------------------------------------------------------------------

	int taken(double x, double z) {
		int xx = (int) Math.floor(x);
		int zz = (int) Math.floor(z);
		return on(xx, zz) ? this.taken[zz * N + xx] : 2;
	}

	void take(int x, int z, int how) {
		if (on(x, z)) {
			int i = z * N + x;
			this.taken[i] = (byte) Math.max(this.taken[i], how);
		}
	}

	/** Keeps a round place free: {@code how} 1: only small things may grow there, 2: nothing. */
	void take(double x, double z, double radius, int how) {
		for (int xx = (int) Math.floor(x - radius); xx <= x + radius; xx++) {
			for (int zz = (int) Math.floor(z - radius); zz <= z + radius; zz++) {
				if (Math.hypot(xx + 0.5 - x, zz + 0.5 - z) <= radius) {
					this.take(xx, zz, how);
				}
			}
		}
	}

	/** Whether a spot lies in the middle of a way or a course: nothing tall may stand there. */
	boolean lane(double x, double z) {
		int xx = (int) Math.floor(x);
		int zz = (int) Math.floor(z);
		return on(xx, zz) && this.lane.get(zz * N + xx);
	}

	boolean firm(int x, int z) {
		return on(x, z) && this.firm.get(z * N + x);
	}

	void setFirm(int x, int z) {
		if (on(x, z)) {
			this.firm.set(z * N + x);
		}
	}

	void setLane(int x, int z) {
		if (on(x, z)) {
			this.lane.set(z * N + x);
		}
	}

	/** The nearest spot (within four blocks, about as high) that is no lane, or null. */
	double[] aside(double x, double z) {
		for (double r = 0.0; r <= 4.0; r += 0.5) {
			for (int i = 0; i < 16; i++) {
				double a = i * Math.PI / 8.0;
				double px = x + Math.cos(a) * r;
				double pz = z + Math.sin(a) * r;

				if (!this.lane(px, pz) && Math.abs(this.feet(px, pz) - this.feet(x, z)) < 1.3 && (r == 0.0 || this.taken(px, pz) < 2 || r > 1.5)) {
					return new double[] {px, pz};
				}
			}
		}

		return null;
	}

	void takeBox(int x0, int z0, int x1, int z1, int how) {
		for (int x = x0; x < x1; x++) {
			for (int z = z0; z < z1; z++) {
				this.take(x, z, how);
			}
		}
	}

	// --- Putting things on it --------------------------------------------------------------------------------

	/**
	 * Sets a prop on the ground. The cell is made ready first, so that the land does not have to be made for it.
	 */
	void put(String id, double x, double z, double yaw, int variant) {
		this.put(id, x, z, 0.0, yaw, variant);
	}

	void put(String id, double x, double z, double lift, double yaw, int variant) {
		int xx = (int) Math.floor(x);
		int zz = (int) Math.floor(z);

		if (!on(xx, zz)) {
			return;
		}

		double y = this.feet(xx, zz);
		int cell = (int) Math.floor(y + 1.0E-4);
		int layer = (int) Math.round((y - cell) * 8.0);
		this.c.set(xx, cell, zz, layer > 0 ? OsmaraBlocks.layer(layer) : OsmaraBlocks.ANCHOR);
		// (The layer's top is an eighth higher than what one stands on.)
		this.c.prop(id, x, y + lift, z, (float) yaw, variant);
	}

	float random(int x, int z, int salt) {
		return Noise.hash(x, 17, z, salt);
	}
}
