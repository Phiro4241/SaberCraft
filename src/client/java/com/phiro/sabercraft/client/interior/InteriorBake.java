package com.phiro.sabercraft.client.interior;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.stream.IntStream;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.interior.InteriorPlan;

/**
 * Phase 34: the light of a ship's rooms, worked out once when its model is built and kept in the
 * colours of its corners: every lamp shines from where it hangs (weaker with the distance, on what
 * faces it, not through walls), whatever glows (strips, screens, consoles, the reactor) lights what
 * is next to it in its own colour, and edges, corners and the floor under furniture are darker
 * ({@link #shade}). Before that the rooms only had the game's light levels: every wall the same
 * flat grey, black where no lamp was near.
 */
public final class InteriorBake {
	/** A lamp: where it is, the way it shines ((0, 0, 0): all round), its colour (times its strength), how far it reaches. */
	public record Lamp(float x, float y, float z, float dx, float dy, float dz, float r, float g, float b, float reach) {
	}

	/** One quad of the rooms, as the builder gave it. */
	record Quad(float[] xyzuv, float nx, float ny, float nz, int[] colours, int anim) {
	}

	/** Where finished quads go. */
	interface Out {
		void quad(float[] xyzuv, float nx, float ny, float nz, int[] colours, int anim);
	}

	/** The colour (0xRRGGBB) of the atlas at a place. */
	public interface Paint {
		int at(float u, float v);
	}

	/** Light that comes from everywhere, by room: no room is black where its lamps do not reach. */
	public interface Ambience {
		float[] of(InteriorPlan.@Nullable Room room);
	}

	private static final int FINE = 4;
	private static final int HASH = 4;
	/** The ways the surroundings of a corner are looked at (right, up, along its normal), and how much each counts. */
	private static final float[][] WAYS = new float[9][];

	static {
		WAYS[0] = new float[] {0.0F, 0.0F, 1.0F};

		for (int i = 0; i < 8; i++) {
			double a = Math.PI / 4.0 * i + 0.2;
			double up = (i & 1) == 0 ? 0.42 : 0.78;
			double out = Math.sqrt(1.0 - up * up);
			WAYS[i + 1] = new float[] {(float) (Math.cos(a) * out), (float) (Math.sin(a) * out), (float) up};
		}
	}

	private final InteriorPlan plan;
	private final int x0;
	private final int y0;
	private final int z0;
	private final int w;
	private final int h;
	private final int d;
	private final BitSet solid;
	private final BitSet fine;
	private final Long2ObjectMap<List<Lamp>> lamps = new Long2ObjectOpenHashMap<>();
	private final Ambience ambience;
	private final Long2ObjectMap<float[]> probes = new Long2ObjectOpenHashMap<>();
	private int lampCount;

	InteriorBake(InteriorPlan plan, VirtualPlot plot, List<Quad> quads, List<Quad> glows, List<Lamp> more, Ambience ambience, Paint paint) {
		this.plan = plan;
		this.ambience = ambience;
		float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

		for (Quad quad : quads) {
			for (int i = 0; i < 4; i++) {
				for (int k = 0; k < 3; k++) {
					box[k] = Math.min(box[k], quad.xyzuv[i * 5 + k]);
					box[k + 3] = Math.max(box[k + 3], quad.xyzuv[i * 5 + k]);
				}
			}
		}

		this.x0 = Mth.floor(box[0]) - 2;
		this.y0 = Mth.floor(box[1]) - 2;
		this.z0 = Mth.floor(box[2]) - 2;
		this.w = quads.isEmpty() ? 1 : Mth.floor(box[3]) + 3 - this.x0;
		this.h = quads.isEmpty() ? 1 : Mth.floor(box[4]) + 3 - this.y0;
		this.d = quads.isEmpty() ? 1 : Mth.floor(box[5]) + 3 - this.z0;
		this.solid = new BitSet(this.w * this.h * this.d);
		this.fine = new BitSet(this.w * this.h * this.d * FINE * FINE * FINE);

		for (Long2ObjectMap.Entry<BlockState> entry : plot.blocks.long2ObjectEntrySet()) {
			int x = BlockPos.getX(entry.getLongKey());
			int y = BlockPos.getY(entry.getLongKey());
			int z = BlockPos.getZ(entry.getLongKey());

			if (entry.getValue().canOcclude() && !plot.wall(x, y, z)) {
				int i = this.index(x, y, z);

				if (i >= 0) {
					this.solid.set(i);
				}
			} else if (entry.getValue().is(Blocks.LIGHT)) {
				this.lamp(plot, x, y, z, entry.getValue().getValue(LightBlock.LEVEL));
			}
		}

		for (Quad quad : quads) {
			this.fill(quad);
		}

		for (Lamp lamp : more) {
			this.add(lamp);
		}

		this.glows(glows, paint);
	}

	int lamps() {
		return this.lampCount;
	}

	private int index(int x, int y, int z) {
		int i = x - this.x0;
		int j = y - this.y0;
		int k = z - this.z0;
		return i < 0 || j < 0 || k < 0 || i >= this.w || j >= this.h || k >= this.d ? -1 : (i * this.h + j) * this.d + k;
	}

	private boolean solid(float x, float y, float z) {
		int i = this.index(Mth.floor(x), Mth.floor(y), Mth.floor(z));
		return i >= 0 && this.solid.get(i);
	}

	private boolean full(float x, float y, float z) {
		int i = this.index(Mth.floor(x), Mth.floor(y), Mth.floor(z));

		if (i < 0) {
			return false;
		}

		return this.solid.get(i) || this.fine.get(this.fine(i, x, y, z));
	}

	private int fine(int i, float x, float y, float z) {
		int fx = Mth.floor((x - Mth.floor(x)) * FINE);
		int fy = Mth.floor((y - Mth.floor(y)) * FINE);
		int fz = Mth.floor((z - Mth.floor(z)) * FINE);
		return i * FINE * FINE * FINE + (fx * FINE + fy) * FINE + fz;
	}

	/** Furniture, in quarters of a block. (What lies on a block's face is in the blocks already.) */
	private void fill(Quad quad) {
		float[] p = quad.xyzuv;
		float cx = (p[0] + p[10]) * 0.5F;
		float cy = (p[1] + p[11]) * 0.5F;
		float cz = (p[2] + p[12]) * 0.5F;

		if (this.solid(cx - quad.nx * 0.1F, cy - quad.ny * 0.1F, cz - quad.nz * 0.1F)) {
			return;
		}

		int us = steps(p, 0, 5, 15, 10);
		int vs = steps(p, 5, 10, 0, 15);

		for (int i = 0; i <= us; i++) {
			for (int j = 0; j <= vs; j++) {
				float x = mix(p, 0, (float) i / us, (float) j / vs) - quad.nx * 0.05F;
				float y = mix(p, 1, (float) i / us, (float) j / vs) - quad.ny * 0.05F;
				float z = mix(p, 2, (float) i / us, (float) j / vs) - quad.nz * 0.05F;
				int at = this.index(Mth.floor(x), Mth.floor(y), Mth.floor(z));

				if (at >= 0) {
					this.fine.set(this.fine(at, x, y, z));
				}
			}
		}
	}

	private static int steps(float[] p, int a, int b, int c, int d) {
		return Math.max(1, Mth.ceil(Math.max(dist(p, a, b), dist(p, c, d)) * 5.0F));
	}

	private static float dist(float[] p, int a, int b) {
		return (float) Math.sqrt(Mth.square(p[a] - p[b]) + Mth.square(p[a + 1] - p[b + 1]) + Mth.square(p[a + 2] - p[b + 2]));
	}

	/** A value of the four corners (0, 1, 2, 3 round the quad) at (u, v): u from 0 to 1, v from 0 to 3. */
	private static float mix(float[] p, int k, float u, float v) {
		return (p[k] * (1 - u) + p[5 + k] * u) * (1 - v) + (p[15 + k] * (1 - u) + p[10 + k] * u) * v;
	}

	// --- Lamps -----------------------------------------------------------------------------------

	/** A hidden light block: the lamp in the ceiling over it shines down, one without a ceiling near shines all round. */
	private void lamp(VirtualPlot plot, int x, int y, int z, int level) {
		int up = 0;

		while (up < 4 && !plot.solid(x, y + up, z)) {
			up++;
		}

		float power = (float) Math.pow(level / 12.0, 2.0);
		float reach = 4.0F + level * 0.75F;

		if (up < 4) {
			int low = 0;

			while (low < 30 && !plot.solid(x, y - low - 1, z)) {
				low++;
			}

			// In a high room a lamp is stronger (it still has to light the floor).
			float high = low + up;
			float more = Math.max(1.0F, high / 5.0F);
			this.add(new Lamp(x + 0.5F, y + up - 0.12F, z + 0.5F, 0.0F, -1.0F, 0.0F, 0.95F * power * more, 1.0F * power * more, 1.1F * power * more, Math.max(reach, high * 1.5F)));
		} else {
			this.add(new Lamp(x + 0.5F, y + 0.5F, z + 0.5F, 0.0F, 0.0F, 0.0F, 0.55F * power, 0.6F * power, 0.68F * power, reach));
		}
	}

	private void add(Lamp lamp) {
		this.lampCount++;
		int ax = Mth.floor((lamp.x - lamp.reach) / HASH);
		int ay = Mth.floor((lamp.y - lamp.reach) / HASH);
		int az = Mth.floor((lamp.z - lamp.reach) / HASH);
		int bx = Mth.floor((lamp.x + lamp.reach) / HASH);
		int by = Mth.floor((lamp.y + lamp.reach) / HASH);
		int bz = Mth.floor((lamp.z + lamp.reach) / HASH);

		for (int x = ax; x <= bx; x++) {
			for (int y = ay; y <= by; y++) {
				for (int z = az; z <= bz; z++) {
					this.lamps.computeIfAbsent(BlockPos.asLong(x, y, z), key -> new ArrayList<>()).add(lamp);
				}
			}
		}
	}

	/** What glows becomes lamps: the quads in a block together one, in front of them, of their mean colour. */
	private void glows(List<Quad> glows, Paint paint) {
		Long2ObjectMap<float[]> sums = new Long2ObjectOpenHashMap<>();

		for (Quad quad : glows) {
			float[] p = quad.xyzuv;
			float area = 0.5F * (area(p, 0, 5, 10) + area(p, 0, 10, 15));

			if (area < 0.002F) {
				continue;
			}

			float r = 0.0F;
			float g = 0.0F;
			float b = 0.0F;

			for (int i = 0; i < 16; i++) {
				int c = paint.at(mix(p, 3, (i % 4 + 0.5F) / 4, (i / 4 + 0.5F) / 4), mix(p, 4, (i % 4 + 0.5F) / 4, (i / 4 + 0.5F) / 4));
				float a = (c >>> 24) / 255.0F;
				r += (c >> 16 & 255) / 255.0F * a;
				g += (c >> 8 & 255) / 255.0F * a;
				b += (c & 255) / 255.0F * a;
			}

			int tint = quad.colours[0];
			r *= (tint >> 16 & 255) / 255.0F * area / 16.0F;
			g *= (tint >> 8 & 255) / 255.0F * area / 16.0F;
			b *= (tint & 255) / 255.0F * area / 16.0F;
			float all = r + g + b;

			if (all < 0.003F) {
				continue;
			}

			float x = (p[0] + p[5] + p[10] + p[15]) * 0.25F + quad.nx * 0.12F;
			float y = (p[1] + p[6] + p[11] + p[16]) * 0.25F + quad.ny * 0.12F;
			float z = (p[2] + p[7] + p[12] + p[17]) * 0.25F + quad.nz * 0.12F;
			float[] sum = sums.computeIfAbsent(BlockPos.asLong(Mth.floor(x), Mth.floor(y), Mth.floor(z)), key -> new float[10]);
			sum[0] += x * all;
			sum[1] += y * all;
			sum[2] += z * all;
			sum[3] += quad.nx * all;
			sum[4] += quad.ny * all;
			sum[5] += quad.nz * all;
			sum[6] += r;
			sum[7] += g;
			sum[8] += b;
			sum[9] += all;
		}

		for (float[] s : sums.values()) {
			float all = s[9];

			if (all < 0.02F) {
				continue;
			}

			// A lamp in a ceiling is there to light the room under it.
			boolean above = s[4] < -0.9F * all && all > 0.5F;
			// (Much light in one block does not count for all of it: a wall of screens is no flood lamp.)
			float power = (above ? 4.2F : 2.6F) / (1.0F + all * 0.7F);
			float n = (float) Math.sqrt(s[3] * s[3] + s[4] * s[4] + s[5] * s[5]) / all;
			float k = n > 0.5F ? 1.0F / (n * all) : 0.0F;
			this.add(new Lamp(s[0] / all, s[1] / all, s[2] / all, s[3] * k, s[4] * k, s[5] * k, s[6] * power, s[7] * power, s[8] * power, (above ? 5.5F : 2.6F) + 2.2F * (float) Math.sqrt(Math.min(2.0F, all))));
		}
	}

	private static float area(float[] p, int a, int b, int c) {
		float ux = p[b] - p[a];
		float uy = p[b + 1] - p[a + 1];
		float uz = p[b + 2] - p[a + 2];
		float vx = p[c] - p[a];
		float vy = p[c + 1] - p[a + 1];
		float vz = p[c + 2] - p[a + 2];
		float x = uy * vz - uz * vy;
		float y = uz * vx - ux * vz;
		float z = ux * vy - uy * vx;
		return (float) Math.sqrt(x * x + y * y + z * z);
	}

	// --- The light at a point ----------------------------------------------------------------------

	/** The light (red, green, blue, 0..1) on a surface there that faces that way. */
	float[] shade(float x, float y, float z, float nx, float ny, float nz) {
		float[] sum = this.ambient(x + nx * 0.3F, y + ny * 0.3F, z + nz * 0.3F);
		float open = this.open(x, y, z, nx, ny, nz);

		for (int i = 0; i < 3; i++) {
			sum[i] *= open;
		}

		this.gather(x, y, z, nx, ny, nz, sum, 0.35F + 0.65F * open);

		for (int i = 0; i < 3; i++) {
			sum[i] = tone(sum[i]);
		}

		return sum;
	}

	/** How bright the whole is; much light does not burn out. */
	private static final float EXPOSURE = 2.1F;

	private static float tone(float light) {
		return 1.0F - (float) Math.exp(-light * EXPOSURE);
	}

	private float[] ambient(float x, float y, float z) {
		return this.ambience.of(this.plan.room(new Vec3(x, y, z))).clone();
	}

	private void gather(float x, float y, float z, float nx, float ny, float nz, float[] sum, float open) {
		List<Lamp> near = this.lamps.get(BlockPos.asLong(Mth.floor((x + nx * 0.05F) / HASH), Mth.floor((y + ny * 0.05F) / HASH), Mth.floor((z + nz * 0.05F) / HASH)));

		if (near == null) {
			return;
		}

		boolean any = nx == 0.0F && ny == 0.0F && nz == 0.0F;

		for (Lamp lamp : near) {
			float lx = lamp.x - x;
			float ly = lamp.y - y;
			float lz = lamp.z - z;
			float square = lx * lx + ly * ly + lz * lz;

			if (square >= lamp.reach * lamp.reach) {
				continue;
			}

			float far = (float) Math.sqrt(square) + 1.0E-3F;
			float facing = any ? 0.6F : (lx * nx + ly * ny + lz * nz) / far;
			// Light comes back from the walls as well: what stands across it is not black.
			float lit = Math.max(0.0F, facing) + 0.16F * (1.0F + facing) * 0.5F;
			boolean round = lamp.dx == 0.0F && lamp.dy == 0.0F && lamp.dz == 0.0F;
			float ahead = round ? 1.0F : -(lx * lamp.dx + ly * lamp.dy + lz * lamp.dz) / far;
			lit *= round ? 1.0F : 0.14F + 0.86F * Math.max(0.0F, ahead);
			float edge = 1.0F - square / (lamp.reach * lamp.reach);
			lit *= edge * edge / (1.0F + square * 0.11F) * open;

			if (lit * Math.max(lamp.r, Math.max(lamp.g, lamp.b)) < 0.012F || !this.sees(x + nx * 0.12F, y + ny * 0.12F, z + nz * 0.12F, lamp, far)) {
				continue;
			}

			sum[0] += lamp.r * lit;
			sum[1] += lamp.g * lit;
			sum[2] += lamp.b * lit;
		}
	}

	private boolean sees(float x, float y, float z, Lamp lamp, float far) {
		int steps = Mth.ceil(far * 2.0F);

		for (int i = 1; i < steps; i++) {
			float t = (float) i / steps;

			if (this.solid(x + (lamp.x - x) * t, y + (lamp.y - y) * t, z + (lamp.z - z) * t)) {
				return false;
			}
		}

		return true;
	}

	/** How open the room is round a corner, 0..1. */
	private float open(float x, float y, float z, float nx, float ny, float nz) {
		// Two ways across the normal.
		float ax = Math.abs(ny) > 0.7F ? 1.0F : 0.0F;
		float ay = Math.abs(ny) > 0.7F ? 0.0F : 1.0F;
		float ux = ay * nz;
		float uy = -ax * nz;
		float uz = ax * ny - ay * nx;
		float len = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
		ux /= len;
		uy /= len;
		uz /= len;
		float vx = ny * uz - nz * uy;
		float vy = nz * ux - nx * uz;
		float vz = nx * uy - ny * ux;
		float shut = 0.0F;
		float all = 0.0F;

		for (float[] way : WAYS) {
			float dx = ux * way[0] + vx * way[1] + nx * way[2];
			float dy = uy * way[0] + vy * way[1] + ny * way[2];
			float dz = uz * way[0] + vz * way[1] + nz * way[2];
			all += way[2];

			for (int i = 1; i <= 6; i++) {
				float t = i * 0.26F;

				if (this.full(x + nx * 0.16F + dx * t, y + ny * 0.16F + dy * t, z + nz * 0.16F + dz * t)) {
					shut += way[2] * (1.0F - (i - 1) / 6.5F);
					break;
				}
			}
		}

		return 1.0F - 0.82F * shut / all;
	}

	/** The light in the middle of a cell, on whatever moves through it (0..1 each). Kept once looked up. */
	float[] probe(int x, int y, int z) {
		synchronized (this.probes) {
			float[] known = this.probes.get(BlockPos.asLong(x, y, z));

			if (known != null) {
				return known;
			}
		}

		float[] sum = this.ambient(x + 0.5F, y + 0.5F, z + 0.5F);
		this.gather(x + 0.5F, y + 0.5F, z + 0.5F, 0.0F, 0.0F, 0.0F, sum, 1.0F);

		for (int i = 0; i < 3; i++) {
			sum[i] = tone(sum[i]);
		}

		synchronized (this.probes) {
			this.probes.put(BlockPos.asLong(x, y, z), sum);
		}

		return sum;
	}

	/** As {@link #probe}, at a point: softly from cell to cell, without those in a wall. */
	public float[] soft(float x, float y, float z) {
		int bx = Mth.floor(x - 0.5F);
		int by = Mth.floor(y - 0.5F);
		int bz = Mth.floor(z - 0.5F);
		float[] sum = new float[3];
		float all = 0.0F;

		for (int i = 0; i < 8; i++) {
			int cx = bx + (i & 1);
			int cy = by + (i >> 1 & 1);
			int cz = bz + (i >> 2);

			if (this.solid(cx + 0.5F, cy + 0.5F, cz + 0.5F)) {
				continue;
			}

			float share = (1.0F - Math.abs(x - 0.5F - cx)) * (1.0F - Math.abs(y - 0.5F - cy)) * (1.0F - Math.abs(z - 0.5F - cz));
			float[] probe = this.probe(cx, cy, cz);
			all += share;

			for (int k = 0; k < 3; k++) {
				sum[k] += probe[k] * share;
			}
		}

		if (all < 1.0E-3F) {
			return this.probe(Mth.floor(x), Mth.floor(y), Mth.floor(z));
		}

		for (int k = 0; k < 3; k++) {
			sum[k] /= all;
		}

		return sum;
	}

	private final Long2ObjectMap<float[]> near = new Long2ObjectOpenHashMap<>();

	/** As {@link #soft}, to a quarter of a block, and kept: for parts that move, every frame. (Only for the thread that draws.) */
	float[] near(float x, float y, float z) {
		long key = BlockPos.asLong(Mth.floor(x * 4.0F), Mth.floor(y * 4.0F), Mth.floor(z * 4.0F));
		float[] known = this.near.get(key);

		if (known == null) {
			if (this.near.size() > 60_000) {
				this.near.clear();
			}

			known = this.soft((Mth.floor(x * 4.0F) + 0.5F) * 0.25F, (Mth.floor(y * 4.0F) + 0.5F) * 0.25F, (Mth.floor(z * 4.0F) + 0.5F) * 0.25F);
			this.near.put(key, known);
		}

		return known;
	}

	// --- The quads -----------------------------------------------------------------------------------

	/** Lights the quads (several threads) and hands them on in their order, large ones in pieces. */
	void light(List<Quad> quads, Out out) {
		int parts = Math.max(1, (quads.size() + 511) / 512);
		List<List<Quad>> done = new ArrayList<>(java.util.Collections.nCopies(parts, null));
		IntStream.range(0, parts).parallel().forEach(part -> {
			List<Quad> list = new ArrayList<>();

			for (Quad quad : quads.subList(part * 512, Math.min(quads.size(), (part + 1) * 512))) {
				this.pieces(quad, list);
			}

			done.set(part, list);
		});

		for (List<Quad> list : done) {
			for (Quad quad : list) {
				out.quad(quad.xyzuv, quad.nx, quad.ny, quad.nz, quad.colours, quad.anim);
			}
		}
	}

	private static final float MOST = 2.05F;

	private void pieces(Quad quad, List<Quad> out) {
		float[] p = quad.xyzuv;
		int us = Math.max(1, Mth.ceil(Math.max(dist(p, 0, 5), dist(p, 15, 10)) / MOST));
		int vs = Math.max(1, Mth.ceil(Math.max(dist(p, 5, 10), dist(p, 0, 15)) / MOST));

		for (int i = 0; i < us; i++) {
			for (int j = 0; j < vs; j++) {
				Quad piece = us == 1 && vs == 1 ? quad : part(quad, (float) i / us, (float) j / vs, (float) (i + 1) / us, (float) (j + 1) / vs);
				this.lit(piece, out);
			}
		}
	}

	private void lit(Quad quad, List<Quad> out) {
		float[] p = quad.xyzuv;
		float[][] at = new float[4][];
		float[] mean = new float[3];

		for (int i = 0; i < 4; i++) {
			at[i] = this.corner(quad, i == 1 || i == 2 ? 1.0F : 0.0F, i >= 2 ? 1.0F : 0.0F);

			for (int k = 0; k < 3; k++) {
				mean[k] += at[i][k] * 0.25F;
			}
		}

		float wide = Math.max(dist(p, 0, 5), dist(p, 15, 10));
		float high = Math.max(dist(p, 5, 10), dist(p, 0, 15));

		if (Math.max(wide, high) > 0.7F) {
			float[] middle = this.corner(quad, 0.5F, 0.5F);
			float off = Math.max(Math.abs(middle[0] - mean[0]), Math.max(Math.abs(middle[1] - mean[1]), Math.abs(middle[2] - mean[2])));

			if (off > 0.055F) {
				// The light changes within it: in halves or quarters.
				int us = wide > 0.7F ? 2 : 1;
				int vs = high > 0.7F ? 2 : 1;

				for (int i = 0; i < us; i++) {
					for (int j = 0; j < vs; j++) {
						Quad piece = part(quad, (float) i / us, (float) j / vs, (float) (i + 1) / us, (float) (j + 1) / vs);
						float[][] corners = new float[4][];

						for (int c = 0; c < 4; c++) {
							corners[c] = this.corner(piece, c == 1 || c == 2 ? 1.0F : 0.0F, c >= 2 ? 1.0F : 0.0F);
						}

						out.add(coloured(piece, corners));
					}
				}

				return;
			}
		}

		out.add(coloured(quad, at));
	}

	private float[] corner(Quad quad, float u, float v) {
		float[] p = quad.xyzuv;
		// (A little inside the quad: its very edge lies in the wall next to it.)
		float iu = 0.5F + (u - 0.5F) * 0.9F;
		float iv = 0.5F + (v - 0.5F) * 0.9F;
		return this.shade(mix(p, 0, iu, iv), mix(p, 1, iu, iv), mix(p, 2, iu, iv), quad.nx, quad.ny, quad.nz);
	}

	private static Quad coloured(Quad quad, float[][] at) {
		int[] colours = new int[4];

		for (int i = 0; i < 4; i++) {
			colours[i] = Mesh.tint(quad.colours[i], at[i][0], at[i][1], at[i][2]);
		}

		// Cut along the other diagonal where that follows the light better.
		float a = Math.abs(at[0][1] - at[2][1]);
		float b = Math.abs(at[1][1] - at[3][1]);

		if (a > b + 0.02F) {
			float[] p = quad.xyzuv;
			float[] turned = new float[20];
			System.arraycopy(p, 5, turned, 0, 15);
			System.arraycopy(p, 0, turned, 15, 5);
			return new Quad(turned, quad.nx, quad.ny, quad.nz, new int[] {colours[1], colours[2], colours[3], colours[0]}, quad.anim);
		}

		return new Quad(quad.xyzuv, quad.nx, quad.ny, quad.nz, colours, quad.anim);
	}

	/** The part of a quad from (u0, v0) to (u1, v1). */
	private static Quad part(Quad quad, float u0, float v0, float u1, float v1) {
		float[] p = quad.xyzuv;
		float[] q = new float[20];

		for (int k = 0; k < 5; k++) {
			q[k] = mix(p, k, u0, v0);
			q[5 + k] = mix(p, k, u1, v0);
			q[10 + k] = mix(p, k, u1, v1);
			q[15 + k] = mix(p, k, u0, v1);
		}

		int[] colours = quad.colours;

		if (colours[0] != colours[1] || colours[1] != colours[2] || colours[2] != colours[3]) {
			colours = new int[] {blend(quad.colours, u0, v0), blend(quad.colours, u1, v0), blend(quad.colours, u1, v1), blend(quad.colours, u0, v1)};
		}

		return new Quad(q, quad.nx, quad.ny, quad.nz, colours, quad.anim);
	}

	private static int blend(int[] c, float u, float v) {
		int out = 0;

		for (int shift = 0; shift < 32; shift += 8) {
			float top = (c[0] >>> shift & 255) * (1 - u) + (c[1] >>> shift & 255) * u;
			float low = (c[3] >>> shift & 255) * (1 - u) + (c[2] >>> shift & 255) * u;
			out |= Math.round(top * (1 - v) + low * v) << shift;
		}

		return out;
	}

	/** Everything a ship's model draws, its rooms lit as in the game (for the preview tool): what {@code build} gives goes to the sink. */
	public static InteriorBake preview(InteriorVisuals visuals, Paint paint, MeshBuilder.Sink sink) {
		List<Quad> room = new ArrayList<>();
		List<Quad> glows = new ArrayList<>();
		visuals.build(new MeshBuilder((layer, xyzuv, nx, ny, nz, colours, lightMode, fixedLight, anim, samples) -> {
			boolean inside = (anim & Mesh.INSIDE) != 0;

			if (inside && layer == MeshBuilder.Layer.GLOW) {
				glows.add(new Quad(xyzuv.clone(), nx, ny, nz, colours.clone(), anim));
			}

			if (inside && layer == MeshBuilder.Layer.SOLID && lightMode == Mesh.LIGHT_WORLD) {
				room.add(new Quad(xyzuv.clone(), nx, ny, nz, colours.clone(), anim));
			} else {
				sink.quad(layer, xyzuv, nx, ny, nz, colours, lightMode, fixedLight, anim, samples);
			}
		}));
		InteriorPlan plan = InteriorPlan.of(visuals.plan());
		InteriorBake bake = new InteriorBake(plan, VirtualPlot.of(plan), room, glows, visuals.lamps(), visuals.ambience(), paint);
		bake.light(room, (xyzuv, nx, ny, nz, colours, anim) -> sink.quad(MeshBuilder.Layer.SOLID, xyzuv, nx, ny, nz, colours, Mesh.LIGHT_FIXED, 0, anim | Mesh.BAKED, null));
		return bake;
	}

	/** The same light in every room. */
	static Ambience even(float r, float g, float b) {
		float[] light = {r, g, b};
		return room -> light;
	}

	/** A paint that reads a picture as it lies in memory (0xAARRGGBB). */
	public static Paint paint(int[] argb, int wide, int high) {
		return (u, v) -> argb[Mth.clamp((int) (u * wide), 0, wide - 1) + Mth.clamp((int) (v * high), 0, high - 1) * wide];
	}

	@Override
	public String toString() {
		return this.plan.id() + " " + Arrays.toString(new int[] {this.w, this.h, this.d}) + " " + this.lampCount + " lamps";
	}
}
