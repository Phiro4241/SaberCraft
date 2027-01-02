package com.phiro.sabercraft.client.planet;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView;
import net.fabricmc.fabric.api.util.TriState;

import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: a piece of the planet as it is seen from a few places only: every block and prop of the map round a
 * middle, drawn with the same models as in the world itself, without what none of those places can see. It is worked
 * out from the map by itself (no chunk of the planet has to be there), away from the thread of the picture, and holds
 * the light of the sky and of lamps apart, so that it can be lit anew for every hour.
 */
final class OutsideMesh {
	/** Blocks round the middle, and the heights between which there is something to see. */
	private static final int REACH = 176;
	private static final int LOW = 40;
	private static final int HIGH = 200;
	private static final int WIDE = REACH * 2;
	private static final int TALL = HIGH - LOW;
	/** Bytes of a corner: place, picture, colour. */
	static final int CORNER = 24;

	/** Which thread works one out right now: for it the planet's blocks look as they do on the planet. */
	private static volatile @Nullable Thread worker;

	/** The quads of one kind: five numbers a corner (place from the middle, place on the sheet), colour, light. */
	static final class Quads {
		float[] places = new float[20 * 4096];
		int[] colours = new int[4 * 4096];
		int[] lights = new int[4 * 4096];
		int count;

		private void grow() {
			if (this.count * 20 == this.places.length) {
				this.places = Arrays.copyOf(this.places, this.places.length * 2);
				this.colours = Arrays.copyOf(this.colours, this.colours.length * 2);
				this.lights = Arrays.copyOf(this.lights, this.lights.length * 2);
			}
		}

		private void trim() {
			this.places = Arrays.copyOf(this.places, this.count * 20);
			this.colours = Arrays.copyOf(this.colours, this.count * 4);
			this.lights = Arrays.copyOf(this.lights, this.count * 4);
		}
	}

	final Quads solid = new Quads();
	final Quads clear = new Quads();
	/** The overlays that were shown when it was worked out. */
	final Set<String> overlays;
	/** The models it was drawn with. */
	final BlockStateModelSet models;
	private final int x0;
	private final int z0;
	private final Vec3 middle;
	private final List<Vec3> eyes;
	private final List<BlockState> palette = new ArrayList<>();
	private final Map<BlockState, Short> ids = new IdentityHashMap<>();
	private short[] cells = new short[WIDE * WIDE * TALL];
	private byte[] sky = new byte[WIDE * WIDE * TALL];
	private byte[] lamps = new byte[WIDE * WIDE * TALL];
	private boolean[] dense = new boolean[256];
	private byte[] damp = new byte[256];

	private OutsideMesh(BlockStateModelSet models, Vec3 middle, List<Vec3> eyes, Set<String> overlays) {
		this.models = models;
		this.middle = middle;
		this.eyes = eyes;
		this.overlays = overlays;
		this.x0 = (int) Math.floor(middle.x) - REACH;
		this.z0 = (int) Math.floor(middle.z) - REACH;
		this.id(Blocks.AIR.defaultBlockState());
	}

	/** Whether this thread draws blocks as they look on the planet, wherever the player is. */
	static boolean working() {
		return worker == Thread.currentThread();
	}

	/** {@code middle}: what the places of the corners are measured from; {@code eyes}: from where one looks (the planet's map). */
	static OutsideMesh make(BlockStateModelSet models, BlockColors colours, Vec3 middle, List<Vec3> eyes, Set<String> overlays) {
		OutsideMesh mesh = new OutsideMesh(models, middle, eyes, Set.copyOf(overlays));
		worker = Thread.currentThread();

		try {
			mesh.fill();
			mesh.daylight();
			mesh.lamplight();
			mesh.draw(models, colours);
		} finally {
			worker = null;
			mesh.cells = null;
			mesh.sky = null;
			mesh.lamps = null;
		}

		mesh.solid.trim();
		mesh.clear.trim();
		return mesh;
	}

	// --- The blocks ----------------------------------------------------------------------------------------------------

	private short id(BlockState state) {
		Short id = this.ids.get(state);

		if (id == null) {
			id = (short) this.palette.size();
			this.palette.add(state);
			this.ids.put(state, id);

			if (id >= this.dense.length) {
				this.dense = Arrays.copyOf(this.dense, id * 2);
				this.damp = Arrays.copyOf(this.damp, id * 2);
			}

			this.dense[id] = state.isSolidRender();
			this.damp[id] = (byte) state.getLightDampening();
		}

		return id;
	}

	private static int cell(int x, int y, int z) {
		return (x * WIDE + z) * TALL + y;
	}

	private static boolean inside(int x, int y, int z) {
		return x >= 0 && y >= 0 && z >= 0 && x < WIDE && z < WIDE && y < TALL;
	}

	private void fill() {
		OsmaraMap map = OsmaraMap.get();
		OsmaraMap.Sink sink = (x, y, z, state) -> {
			int lx = x - this.x0;
			int lz = z - this.z0;

			if (inside(lx, y - LOW, lz)) {
				this.cells[cell(lx, y - LOW, lz)] = this.id(state);
			}
		};

		for (int cx = this.x0 >> 4; cx <= this.x0 + WIDE - 1 >> 4; cx++) {
			for (int cz = this.z0 >> 4; cz <= this.z0 + WIDE - 1 >> 4; cz++) {
				map.chunk(cx, cz, this.overlays, sink);
			}
		}
	}

	// --- Light ---------------------------------------------------------------------------------------------------------

	private void daylight() {
		Spread spread = new Spread(this.sky);

		for (int x = 0; x < WIDE; x++) {
			for (int z = 0; z < WIDE; z++) {
				int light = 15;

				for (int y = TALL - 1; y >= 0 && light > 0; y--) {
					int at = cell(x, y, z);
					int less = this.damp[this.cells[at]];
					light = Math.max(0, light - less);
					this.sky[at] = (byte) light;

					if (light > 1) {
						spread.add(at);
					}
				}
			}
		}

		spread.run();
	}

	private void lamplight() {
		Spread spread = new Spread(this.lamps);

		for (int at = 0; at < this.cells.length; at++) {
			int light = this.cells[at] == 0 ? 0 : this.palette.get(this.cells[at]).getLightEmission();

			if (light > 0) {
				this.lamps[at] = (byte) light;
				spread.add(at);
			}
		}

		spread.run();
	}

	/** Light that goes on from cell to cell, a step weaker each time. */
	private final class Spread {
		private final byte[] light;
		private int[] now = new int[1 << 16];
		private int[] next = new int[1 << 16];
		private int count;
		private int after;

		Spread(byte[] light) {
			this.light = light;
		}

		void add(int at) {
			if (this.after == this.next.length) {
				this.next = Arrays.copyOf(this.next, this.after * 2);
			}

			this.next[this.after++] = at;
		}

		void run() {
			while (this.after > 0) {
				int[] list = this.now;
				this.now = this.next;
				this.next = list;
				this.count = this.after;
				this.after = 0;

				for (int i = 0; i < this.count; i++) {
					int at = this.now[i];
					int y = at % TALL;
					int z = at / TALL % WIDE;
					int x = at / TALL / WIDE;
					int light = this.light[at];

					if (x > 0) {
						this.go(at - WIDE * TALL, light);
					}

					if (x < WIDE - 1) {
						this.go(at + WIDE * TALL, light);
					}

					if (z > 0) {
						this.go(at - TALL, light);
					}

					if (z < WIDE - 1) {
						this.go(at + TALL, light);
					}

					if (y > 0) {
						this.go(at - 1, light);
					}

					if (y < TALL - 1) {
						this.go(at + 1, light);
					}
				}
			}
		}

		private void go(int to, int light) {
			int there = light - Math.max(1, OutsideMesh.this.damp[OutsideMesh.this.cells[to]]);

			if (there > this.light[to]) {
				this.light[to] = (byte) there;

				if (there > 1) {
					this.add(to);
				}
			}
		}
	}

	// --- What the models ask --------------------------------------------------------------------------------------------

	private final class View implements BlockAndTintGetter {
		@Override
		public BlockState getBlockState(BlockPos pos) {
			int y = pos.getY() - LOW;
			int x = pos.getX() - OutsideMesh.this.x0;
			int z = pos.getZ() - OutsideMesh.this.z0;
			return inside(x, y, z) ? OutsideMesh.this.palette.get(OutsideMesh.this.cells[cell(x, y, z)]) : Blocks.AIR.defaultBlockState();
		}

		@Override
		public FluidState getFluidState(BlockPos pos) {
			return this.getBlockState(pos).getFluidState();
		}

		@Override
		public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
			return null;
		}

		@Override
		public int getHeight() {
			return Osmara.HEIGHT;
		}

		@Override
		public int getMinY() {
			return 0;
		}

		@Override
		public CardinalLighting cardinalLighting() {
			return CardinalLighting.DEFAULT;
		}

		@Override
		public int getBlockTint(BlockPos pos, ColorResolver colour) {
			return -1;
		}

		@Override
		public LevelLightEngine getLightEngine() {
			return LevelLightEngine.EMPTY;
		}

		@Override
		public int getBrightness(LightLayer layer, BlockPos pos) {
			int y = pos.getY() - LOW;
			int x = pos.getX() - OutsideMesh.this.x0;
			int z = pos.getZ() - OutsideMesh.this.z0;

			if (!inside(x, y, z)) {
				return layer == LightLayer.SKY ? 15 : 0;
			}

			return (layer == LightLayer.SKY ? OutsideMesh.this.sky : OutsideMesh.this.lamps)[cell(x, y, z)];
		}
	}

	// --- Drawing -------------------------------------------------------------------------------------------------------

	private void draw(BlockStateModelSet models, BlockColors colours) {
		View view = new View();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockPos.MutableBlockPos beside = new BlockPos.MutableBlockPos();
		RandomSource random = RandomSource.create();
		QuadEmitter emitter = Renderer.get().quadEmitter(quad -> this.take(quad, pos, view.getBlockState(pos), colours));

		for (int x = 0; x < WIDE; x++) {
			for (int z = 0; z < WIDE; z++) {
				if (Math.hypot(x - REACH, z - REACH) > REACH) {
					continue;
				}

				for (int y = 0; y < TALL; y++) {
					int at = cell(x, y, z);

					if (this.cells[at] == 0 || this.buried(x, y, z)) {
						continue;
					}

					BlockState state = this.palette.get(this.cells[at]);
					pos.set(this.x0 + x, LOW + y, this.z0 + z);
					random.setSeed(state.getSeed(pos));
					models.get(state).emitQuads(emitter, view, pos, state, random, side -> side != null && !Block.shouldRenderFace(state, view.getBlockState(beside.setWithOffset(pos, side)), side));
				}
			}
		}
	}

	/** Whether nothing of a cell can be seen from anywhere. */
	private boolean buried(int x, int y, int z) {
		return this.dense(x - 1, y, z) && this.dense(x + 1, y, z) && this.dense(x, y - 1, z) && this.dense(x, y + 1, z) && this.dense(x, y, z - 1) && this.dense(x, y, z + 1);
	}

	/** (Below the lowest cell all is solid, beside and over the piece all is air.) */
	private boolean dense(int x, int y, int z) {
		return y < 0 || inside(x, y, z) && this.dense[this.cells[cell(x, y, z)]];
	}

	private void take(QuadView quad, BlockPos pos, BlockState state, BlockColors colours) {
		double ox = pos.getX();
		double oy = pos.getY();
		double oz = pos.getZ();
		double cx = ox;
		double cy = oy;
		double cz = oz;

		for (int i = 0; i < 4; i++) {
			cx += quad.x(i) * 0.25;
			cy += quad.y(i) * 0.25;
			cz += quad.z(i) * 0.25;
		}

		float nx = quad.faceNormal().x();
		float ny = quad.faceNormal().y();
		float nz = quad.faceNormal().z();

		if (!this.seen(quad, ox, oy, oz, cx, cy, cz, nx, ny, nz)) {
			return;
		}

		ChunkSectionLayer layer = quad.chunkLayer();
		Quads to = layer != null && layer.translucent() ? this.clear : this.solid;
		to.grow();
		int n = to.count++;
		float shade = quad.diffuseShade() ? nx * nx * 0.6F + ny * ny * (ny > 0.0F ? 1.0F : 0.5F) + nz * nz * 0.8F : 1.0F;
		boolean smooth = quad.ambientOcclusion() != TriState.FALSE && !quad.emissive() && state.getLightEmission() == 0;
		int tint = -1;

		if (quad.tintIndex() >= 0) {
			BlockTintSource source = colours.getTintSource(state, quad.tintIndex());
			tint = source == null ? -1 : source.color(state);
		}

		for (int i = 0; i < 4; i++) {
			float x = quad.x(i);
			float y = quad.y(i);
			float z = quad.z(i);
			int p = n * 20 + i * 5;
			to.places[p] = (float) (ox + x - this.middle.x);
			to.places[p + 1] = (float) (oy + y - this.middle.y);
			to.places[p + 2] = (float) (oz + z - this.middle.z);
			to.places[p + 3] = quad.u(i);
			to.places[p + 4] = quad.v(i);
			float bright = shade;
			int light;

			if (quad.emissive()) {
				light = 240 | 240 << 16;
			} else if (smooth) {
				long corner = this.corner(ox + x, oy + y, oz + z, cx, cy, cz, nx, ny, nz);
				bright *= (corner >>> 32) / 1000.0F;
				light = (int) corner;
			} else {
				light = LightCoordsUtil.max(quad.lightmap(i), this.light(cx + nx * 0.4, cy + ny * 0.4, cz + nz * 0.4));
			}

			to.lights[n * 4 + i] = light;
			to.colours[n * 4 + i] = shaded(quad.color(i), tint, bright);
		}
	}

	private static int shaded(int c, int tint, float bright) {
		int r = (int) ((c >> 16 & 255) * (tint >> 16 & 255) / 255 * bright);
		int g = (int) ((c >> 8 & 255) * (tint >> 8 & 255) / 255 * bright);
		int b = (int) ((c & 255) * (tint & 255) / 255 * bright);
		return c & 0xFF000000 | Math.min(255, r) << 16 | Math.min(255, g) << 8 | Math.min(255, b);
	}

	/** The light in a cell, as the game packs it. */
	private int light(double px, double py, double pz) {
		int x = (int) Math.floor(px) - this.x0;
		int y = (int) Math.floor(py) - LOW;
		int z = (int) Math.floor(pz) - this.z0;

		if (!inside(x, y, z)) {
			return 240 << 16;
		}

		int at = cell(x, y, z);
		return this.lamps[at] << 4 | this.sky[at] << 20;
	}

	/** The light and the soft shadow at the corner of a face: of the four cells before it that meet there. (The shadow in thousandths in the upper half.) */
	private long corner(double px, double py, double pz, double cx, double cy, double cz, float nx, float ny, float nz) {
		int ax = Math.abs(nx) > 0.7F ? 1 : 0;
		int ay = Math.abs(ny) > 0.7F ? 1 : 0;
		int az = Math.abs(nz) > 0.7F ? 1 : 0;
		int x = (int) Math.floor(cx + nx * 0.5 * (1 - 0.001)) - this.x0;
		int y = (int) Math.floor(cy + ny * 0.5 * (1 - 0.001)) - LOW;
		int z = (int) Math.floor(cz + nz * 0.5 * (1 - 0.001)) - this.z0;
		int sx = ax == 1 ? 0 : px > cx ? 1 : -1;
		int sy = ay == 1 ? 0 : py > cy ? 1 : -1;
		int sz = az == 1 ? 0 : pz > cz ? 1 : -1;
		int ux = ax == 1 ? 0 : sx;
		int uy = ax == 1 ? sy : 0;
		int uz = 0;
		int vx = 0;
		int vy = ax == 1 ? 0 : sy;
		int vz = sz;

		if (az == 1) {
			vy = sy;
			vz = 0;
		} else if (ay == 1) {
			vy = 0;
		}

		int lamp = 0;
		int day = 0;
		int free = 0;
		int blocked = 0;
		boolean one = this.dense(x + ux, y + uy, z + uz);
		boolean two = this.dense(x + vx, y + vy, z + vz);

		for (int i = 0; i < 4; i++) {
			int qx = x + ((i & 1) != 0 ? ux : 0) + ((i & 2) != 0 ? vx : 0);
			int qy = y + ((i & 1) != 0 ? uy : 0) + ((i & 2) != 0 ? vy : 0);
			int qz = z + ((i & 1) != 0 ? uz : 0) + ((i & 2) != 0 ? vz : 0);

			if (this.dense(qx, qy, qz) || i == 3 && one && two) {
				blocked += this.dense(qx, qy, qz) || i == 3 ? 1 : 0;
				continue;
			}

			free++;
			boolean in = inside(qx, qy, qz);
			lamp += in ? this.lamps[cell(qx, qy, qz)] : 0;
			day += in ? this.sky[cell(qx, qy, qz)] : 15;
		}

		int light = free == 0 ? 0 : lamp * 16 / free | day * 16 / free << 16;
		return (long) (1000 - 200 * blocked) << 32 | light;
	}

	// --- What can be seen ------------------------------------------------------------------------------------------------

	/** Whether a quad is turned to one of the eyes, big enough to be seen from there, and nothing solid is between them. */
	private boolean seen(QuadView quad, double ox, double oy, double oz, double cx, double cy, double cz, float nx, float ny, float nz) {
		double ax = quad.x(2) - quad.x(0);
		double ay = quad.y(2) - quad.y(0);
		double az = quad.z(2) - quad.z(0);
		double bx = quad.x(3) - quad.x(1);
		double by = quad.y(3) - quad.y(1);
		double bz = quad.z(3) - quad.z(1);
		double area = 0.5 * Math.sqrt((ay * bz - az * by) * (ay * bz - az * by) + (az * bx - ax * bz) * (az * bx - ax * bz) + (ax * by - ay * bx) * (ax * by - ay * bx));

		for (int e = 0; e < this.eyes.size(); e++) {
			Vec3 eye = this.eyes.get(e);
			double dx = eye.x - cx;
			double dy = eye.y - cy;
			double dz = eye.z - cz;
			// (An eye moves about a little: whatever is turned away only just stays.)
			double far = Math.sqrt(dx * dx + dy * dy + dz * dz);

			if (dx * nx + dy * ny + dz * nz < -1.2 || area < far * far * 0.0000012) {
				continue;
			}

			if (this.free(eye, cx + nx * 0.06, cy + ny * 0.06, cz + nz * 0.06)) {
				return true;
			}

			if (area > 0.3) {
				for (int i = 0; i < 4; i++) {
					double px = cx + (ox + quad.x(i) - cx) * 0.94 + nx * 0.06;
					double py = cy + (oy + quad.y(i) - cy) * 0.94 + ny * 0.06;
					double pz = cz + (oz + quad.z(i) - cz) * 0.94 + nz * 0.06;

					if (this.free(eye, px, py, pz)) {
						return true;
					}
				}
			}
		}

		return false;
	}

	/** Whether no solid block stands between a place and an eye. */
	private boolean free(Vec3 eye, double px, double py, double pz) {
		double dx = eye.x - px;
		double dy = eye.y - py;
		double dz = eye.z - pz;
		int x = (int) Math.floor(px) - this.x0;
		int y = (int) Math.floor(py) - LOW;
		int z = (int) Math.floor(pz) - this.z0;
		int tx = (int) Math.floor(eye.x) - this.x0;
		int ty = (int) Math.floor(eye.y) - LOW;
		int tz = (int) Math.floor(eye.z) - this.z0;
		int sx = dx > 0.0 ? 1 : -1;
		int sy = dy > 0.0 ? 1 : -1;
		int sz = dz > 0.0 ? 1 : -1;
		double ix = dx == 0.0 ? 1.0E9 : Math.abs(1.0 / dx);
		double iy = dy == 0.0 ? 1.0E9 : Math.abs(1.0 / dy);
		double iz = dz == 0.0 ? 1.0E9 : Math.abs(1.0 / dz);
		double nx = ix * (dx > 0.0 ? Math.floor(px) + 1.0 - px : px - Math.floor(px));
		double ny = iy * (dy > 0.0 ? Math.floor(py) + 1.0 - py : py - Math.floor(py));
		double nz = iz * (dz > 0.0 ? Math.floor(pz) + 1.0 - pz : pz - Math.floor(pz));
		int steps = Math.abs(tx - x) + Math.abs(ty - y) + Math.abs(tz - z);

		for (int i = 0; i <= steps; i++) {
			if (this.dense(x, y, z)) {
				return false;
			}

			if (nx < ny && nx < nz) {
				x += sx;
				nx += ix;
			} else if (ny < nz) {
				y += sy;
				ny += iy;
			} else {
				z += sz;
				nz += iz;
			}
		}

		return true;
	}

	// --- For the graphics card -------------------------------------------------------------------------------------------

	/** The corners of one kind as they go to the graphics card, lit by the light of an hour. */
	static ByteBuffer lit(Quads quads, int[] light) {
		ByteBuffer out = ByteBuffer.allocateDirect(Math.max(1, quads.count * 4) * CORNER).order(ByteOrder.nativeOrder());

		for (int i = 0; i < quads.count * 4; i++) {
			int p = i * 5;
			out.putFloat(quads.places[p]).putFloat(quads.places[p + 1]).putFloat(quads.places[p + 2]).putFloat(quads.places[p + 3]).putFloat(quads.places[p + 4]);
			int c = quads.colours[i];
			int l = quads.lights[i];
			int by = light[Math.min(240, l & 0xFF) / 8 * 31 + Math.min(240, l >> 16 & 0xFF) / 8];
			int r = (c >> 16 & 255) * (by >> 16 & 255) / 255;
			int g = (c >> 8 & 255) * (by >> 8 & 255) / 255;
			int b = (c & 255) * (by & 255) / 255;
			out.put((byte) r).put((byte) g).put((byte) b).put((byte) (c >>> 24));
		}

		out.flip();
		return out;
	}

	/** What the game's own light would be at an hour: 31 steps of lamps times 31 steps of the sky, the colour each gives. */
	static int[] light(float strength, int skyColour, int ambient, float gamma) {
		int[] out = new int[31 * 31];

		for (int lamp = 0; lamp < 31; lamp++) {
			for (int sky = 0; sky < 31; sky++) {
				float a = lamp / 30.0F;
				float b = sky / 30.0F;
				float block = a / (4.0F - 3.0F * a) * 1.45F;
				float day = b / (4.0F - 3.0F * b) * strength;
				float white = 0.9F * (2.0F * a - 1.0F) * (2.0F * a - 1.0F);
				float[] c = new float[3];
				float most = 0.0F;

				for (int i = 0; i < 3; i++) {
					int shift = 16 - i * 8;
					float warm = (0xFFD88C >> shift & 255) / 255.0F;
					c[i] = Math.clamp((ambient >> shift & 255) / 255.0F + (skyColour >> shift & 255) / 255.0F * day + (warm + (1.0F - warm) * white) * block, 0.0F, 1.0F);
					most = Math.max(most, c[i]);
				}

				float less = 1.0F - most;
				float more = most <= 0.0F ? 1.0F : (1.0F - less * less * less * less) / most;
				int rgb = 0;

				for (int i = 0; i < 3; i++) {
					rgb = rgb << 8 | (int) (Math.clamp(c[i] + (c[i] * more - c[i]) * gamma, 0.0F, 1.0F) * 255.0F);
				}

				out[lamp * 31 + sky] = rgb;
			}
		}

		return out;
	}
}
