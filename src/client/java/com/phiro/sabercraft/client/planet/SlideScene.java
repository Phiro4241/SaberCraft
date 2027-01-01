package com.phiro.sabercraft.client.planet;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.Slides;

/**
 * Phase 34: doors, gates, grates and floors on their way ({@link Slides}): their own blocks, moved, and cut off where they go into the
 * wall or the ground. As long as one moves it is as solid as it looks, and a floor takes along whoever stands on it.
 */
public final class SlideScene {
	/** Five numbers a corner: place on the map, place on the sheet. */
	private static final int CORNER = 5;
	/** So much smaller than its blocks it is drawn: where both are there for a moment one sees the blocks. */
	private static final float THIN = 0.0015F;
	/** So long it is drawn on, once its blocks are said to be there (they are drawn a moment later). */
	private static final int STAYS = 8;

	/** What one leaf is drawn of. */
	private static final class Faces {
		float[] corners = new float[4 * CORNER * 64];
		float[] ways = new float[3 * 64];
		int[] colours = new int[4 * 64];
		boolean[] bright = new boolean[64];
		/** The cell each face looks into: it is as light as that one. */
		long[] before = new long[64];
		int[] light = new int[64];
		int count;

		private int next() {
			if (this.count == this.bright.length) {
				int more = this.count * 2;
				this.corners = Arrays.copyOf(this.corners, 4 * CORNER * more);
				this.ways = Arrays.copyOf(this.ways, 3 * more);
				this.colours = Arrays.copyOf(this.colours, 4 * more);
				this.bright = Arrays.copyOf(this.bright, more);
				this.before = Arrays.copyOf(this.before, more);
				this.light = Arrays.copyOf(this.light, more);
			}

			return this.count++;
		}
	}

	private static final class Moving {
		final String name;
		final Slides.Kind kind;
		final boolean opens;
		final List<Slides.Leaf> leaves;
		final Set<String> shut;
		Faces @Nullable [] faces;
		double age;
		/** How far open it was a tick ago, and is. */
		double was;
		double is;
		int over;

		Moving(String name, Slides.Kind kind, boolean opens, double age, @Nullable String others, @Nullable Moving before) {
			this.name = name;
			this.kind = kind;
			this.opens = opens;
			this.age = age;

			if (others == null && before != null) {
				this.leaves = before.leaves;
				this.shut = before.shut;
				this.faces = before.faces;
			} else {
				Set<String> shown = new TreeSet<>(OsmaraClient.overlays());

				if (others != null) {
					shown.removeIf(other -> Slides.kind(other) != null);
					shown.addAll(List.of(others.split(" ")));
					shown.remove("");
				}

				this.leaves = Slides.leaves(name, shown);

				if (kind.shuts()) {
					shown.add(name);
				} else {
					shown.remove(name);
				}

				this.shut = shown;
			}

			this.is = Slides.open(kind, opens, age);
			this.was = this.is;
		}

		/** Whether its blocks are there again, or for good away. */
		boolean arrived() {
			return OsmaraClient.overlays().contains(this.name) != (this.opens == this.kind.shuts());
		}
	}

	private static final Map<String, Moving> MOVING = new HashMap<>();

	private SlideScene() {
	}

	public static void init() {
		VoyageClient.on("slide", SlideScene::begin);
		ClientTickEvents.END_CLIENT_TICK.register(SlideScene::tick);
		LevelRenderEvents.COLLECT_SUBMITS.register(SlideScene::submit);
	}

	private static void begin(CompoundTag tag) {
		String name = tag.getStringOr("what", "");
		Slides.Kind kind = Slides.kind(name);

		if (kind != null) {
			Moving moving = new Moving(name, kind, tag.getBooleanOr("opens", true), tag.getDoubleOr("age", 0.0), tag.getString("others").orElse(null), MOVING.get(name));

			if (!moving.leaves.isEmpty()) {
				MOVING.put(name, moving);
			}
		}
	}

	/** Whether something of this overlay is on its way. */
	public static boolean moves(String overlay) {
		return MOVING.containsKey(overlay);
	}

	// --- Every tick ---------------------------------------------------------------------------------------------------

	private static void tick(Minecraft client) {
		if (MOVING.isEmpty() || client.isPaused()) {
			return;
		}

		LocalPlayer player = client.player;

		if (player == null || client.level == null || !VoyageClient.active() || !Osmara.is(client.level)) {
			MOVING.clear();
			return;
		}

		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		AABB me = player.getBoundingBox().move(corner.scale(-1.0));
		boolean free = !FilmPlayer.running() && !player.isSpectator() && player.getVehicle() == null;

		for (Moving moving : List.copyOf(MOVING.values())) {
			moving.was = moving.is;

			if (!moving.opens && !moving.kind.floor() && waits(moving, me)) {
				if (free) {
					out(player, moving, me);
				}

				continue;
			}

			moving.age++;
			moving.is = Slides.open(moving.kind, moving.opens, moving.age);

			if (moving.kind.floor() && free && carry(player, moving, me, corner)) {
				me = player.getBoundingBox().move(corner.scale(-1.0));
			}

			if (moving.age >= moving.kind.ticks(moving.opens) && (moving.opens || moving.arrived() && moving.over++ > STAYS || moving.age > moving.kind.ticks(false) + 400)) {
				MOVING.remove(moving.name);
			}
		}
	}

	/** Half shut, because one stands in the way. */
	private static boolean waits(Moving moving, AABB me) {
		double next = Slides.open(moving.kind, false, moving.age + 1.0);

		for (Slides.Leaf leaf : moving.leaves) {
			if (next < leaf.gap && leaf.opening.deflate(0.02).intersects(me)) {
				return true;
			}
		}

		return false;
	}

	/** Gently out of the way, at the nearer side. */
	private static void out(LocalPlayer player, Moving moving, AABB me) {
		for (Slides.Leaf leaf : moving.leaves) {
			if (leaf.opening.deflate(0.02).intersects(me)) {
				boolean along = leaf.opening.getXsize() >= leaf.opening.getZsize();
				Vec3 middle = leaf.opening.getCenter();
				double side = along ? me.getCenter().z - middle.z : me.getCenter().x - middle.x;
				double push = side < 0.0 ? -0.07 : 0.07;
				player.push(along ? 0.0 : push, 0.0, along ? push : 0.0);
				return;
			}
		}
	}

	/** A floor that moves takes along whoever stands on it, and lifts whoever stands where it comes up. */
	private static boolean carry(LocalPlayer player, Moving moving, AABB me, Vec3 corner) {
		if (player.getAbilities().flying || player.getDeltaMovement().y > 0.05) {
			return false;
		}

		for (Slides.Leaf leaf : moving.leaves) {
			double stood = top(leaf, leaf.solid(moving.was), me);
			double to = top(leaf, leaf.solid(moving.is), me);

			if (Double.isNaN(stood) && Double.isNaN(to)) {
				continue;
			}

			stood = Double.isNaN(stood) ? leaf.box.minY : stood;
			to = Double.isNaN(to) ? leaf.box.minY : to;

			// (Down it goes no faster than one falls; and what has just come up to the feet carries from here on.)
			if (me.minY > stood - 0.35 && me.minY < stood + 0.12 && Math.abs(to - me.minY) < 0.6) {
				Vec3 there = new Vec3(player.getX(), corner.y + to, player.getZ());
				AABB box = player.getBoundingBox().move(there.subtract(player.position())).deflate(0.01);

				if (!player.level().getBlockCollisions(player, box).iterator().hasNext()) {
					player.setPos(there.x, there.y, there.z);
					player.setDeltaMovement(player.getDeltaMovement().multiply(1.0, 0.0, 1.0));
					player.setOnGround(true);
					player.resetFallDistance();
					return true;
				}
			}
		}

		return false;
	}

	/** How high the highest part is that somebody there would stand on. */
	private static double top(Slides.Leaf leaf, List<AABB> parts, AABB me) {
		double top = Double.NaN;

		for (AABB part : parts) {
			if (me.maxX > part.minX + 1.0E-3 && me.minX < part.maxX - 1.0E-3 && me.maxZ > part.minZ + 1.0E-3 && me.minZ < part.maxZ - 1.0E-3 && !(top > part.maxY)) {
				top = part.maxY;
			}
		}

		return top;
	}

	/** What the player bumps into of it. */
	public static List<VoxelShape> solids(AABB area, List<VoxelShape> known) {
		if (MOVING.isEmpty() || FilmPlayer.running()) {
			return known;
		}

		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		AABB near = area.move(corner.scale(-1.0)).inflate(0.1);
		List<VoxelShape> all = null;

		for (Moving moving : MOVING.values()) {
			for (Slides.Leaf leaf : moving.leaves) {
				if (!leaf.box.intersects(near)) {
					continue;
				}

				for (AABB part : leaf.solid(moving.is)) {
					if (part.intersects(near)) {
						all = all == null ? new ArrayList<>(known) : all;
						all.add(Shapes.create(part.move(corner)));
					}
				}
			}
		}

		return all == null ? known : all;
	}

	// --- Every picture ------------------------------------------------------------------------------------------------

	private static void submit(LevelRenderContext context) {
		Minecraft client = Minecraft.getInstance();

		if (MOVING.isEmpty() || client.level == null) {
			return;
		}

		BlockStateModelSet models = client.getModelManager().getBlockStateModelSet();
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		Vec3 camera = context.levelState().cameraRenderState.pos;
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		PoseStack pose = context.poseStack();
		pose.pushPose();
		pose.translate(corner.x - camera.x, corner.y - camera.y, corner.z - camera.z);

		for (Moving moving : MOVING.values()) {
			if (moving.faces == null) {
				moving.faces = make(models, moving);
			}

			double open = moving.was + (moving.is - moving.was) * partial;

			for (int i = 0; i < moving.faces.length; i++) {
				Faces faces = moving.faces[i];
				Slides.Leaf leaf = moving.leaves.get(i);
				lights(client.level, faces, corner);
				context.submitNodeCollector().submitCustomGeometry(pose, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (at, buffer) -> emit(at, buffer, faces, leaf, open));
			}
		}

		pose.popPose();
	}

	private static void lights(ClientLevel level, Faces faces, Vec3 corner) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int block = 0;
		int sky = 0;
		int many = 0;

		for (int q = 0; q < faces.count; q++) {
			pos.set(faces.before[q]).move((int) corner.x, (int) corner.y, (int) corner.z);
			boolean dark = level.getBlockState(pos).isSolidRender();
			int b = dark ? 0 : level.getBrightness(LightLayer.BLOCK, pos);
			int s = dark ? 0 : level.getBrightness(LightLayer.SKY, pos);
			faces.light[q] = dark ? -1 : LightCoordsUtil.pack(b, s);

			if (!dark) {
				block += b;
				sky += s;
				many++;
			}
		}

		// (What looks into a wall or the ground is as light as the rest of it.)
		int rest = many == 0 ? 0 : LightCoordsUtil.pack(block / many, sky / many);

		for (int q = 0; q < faces.count; q++) {
			if (faces.light[q] == -1) {
				faces.light[q] = rest;
			}
		}
	}

	private static void emit(PoseStack.Pose at, VertexConsumer buffer, Faces faces, Slides.Leaf leaf, double open) {
		float mx = (float) (leaf.goes.x * open);
		float my = (float) (leaf.goes.y * open);
		float mz = (float) (leaf.goes.z * open);
		int axis = leaf.goes.x != 0.0 ? 0 : leaf.goes.y != 0.0 ? 1 : 2;
		double to = axis == 0 ? leaf.goes.x : axis == 1 ? leaf.goes.y : leaf.goes.z;
		Direction.Axis along = axis == 0 ? Direction.Axis.X : axis == 1 ? Direction.Axis.Y : Direction.Axis.Z;
		float end = (float) (to > 0.0 ? leaf.box.max(along) : leaf.box.min(along));
		float sign = to > 0.0 ? 1.0F : -1.0F;
		// A face cut at the end has up to five corners: place, place on the sheet, colour.
		float[][] cut = new float[6][9];
		float[][] whole = new float[4][9];

		for (int q = 0; q < faces.count; q++) {
			float nx = faces.ways[q * 3];
			float ny = faces.ways[q * 3 + 1];
			float nz = faces.ways[q * 3 + 2];
			int inside = 0;

			for (int i = 0; i < 4; i++) {
				int c = (q * 4 + i) * CORNER;
				float[] v = whole[i];
				v[0] = faces.corners[c] + mx - nx * THIN;
				v[1] = faces.corners[c + 1] + my - ny * THIN;
				v[2] = faces.corners[c + 2] + mz - nz * THIN;
				v[3] = faces.corners[c + 3];
				v[4] = faces.corners[c + 4];
				int colour = faces.colours[q * 4 + i];
				v[5] = colour >>> 24;
				v[6] = colour >> 16 & 255;
				v[7] = colour >> 8 & 255;
				v[8] = colour & 255;

				if ((end - v[axis]) * sign >= 0.0F) {
					inside++;
				}
			}

			if (inside == 0) {
				continue;
			}

			float[][] shape = whole;
			int corners = 4;

			if (inside < 4) {
				corners = 0;

				for (int i = 0; i < 4; i++) {
					float[] a = whole[i];
					float[] b = whole[(i + 1) % 4];
					float da = (end - a[axis]) * sign;
					float db = (end - b[axis]) * sign;

					if (da >= 0.0F) {
						System.arraycopy(a, 0, cut[corners++], 0, 9);
					}

					if (da >= 0.0F != db >= 0.0F) {
						float share = da / (da - db);
						float[] v = cut[corners++];

						for (int k = 0; k < 9; k++) {
							v[k] = a[k] + (b[k] - a[k]) * share;
						}
					}
				}

				shape = cut;
			}

			int light = faces.bright[q] ? LightCoordsUtil.FULL_BRIGHT : faces.light[q];

			// (Four corners each time; what is left over repeats its last one.)
			for (int first = 1; first + 1 < corners; first += 2) {
				corner(at, buffer, shape[0], light, nx, ny, nz);
				corner(at, buffer, shape[first], light, nx, ny, nz);
				corner(at, buffer, shape[first + 1], light, nx, ny, nz);
				corner(at, buffer, shape[Math.min(first + 2, corners - 1)], light, nx, ny, nz);
			}
		}
	}

	private static void corner(PoseStack.Pose at, VertexConsumer buffer, float[] v, int light, float nx, float ny, float nz) {
		int colour = Math.round(v[5]) << 24 | Math.round(v[6]) << 16 | Math.round(v[7]) << 8 | Math.round(v[8]);
		buffer.addVertex(at, v[0], v[1], v[2]).setColor(colour).setUv(v[3], v[4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(at, nx, ny, nz);
	}

	// --- Made of its blocks -------------------------------------------------------------------------------------------

	private static Faces[] make(BlockStateModelSet models, Moving moving) {
		Faces[] all = new Faces[moving.leaves.size()];
		OsmaraMap map = OsmaraMap.get();
		View view = new View(map, moving.shut);
		RandomSource random = RandomSource.create();
		BlockPos.MutableBlockPos beside = new BlockPos.MutableBlockPos();

		for (int i = 0; i < all.length; i++) {
			Faces faces = new Faces();
			all[i] = faces;
			Set<BlockPos> own = new HashSet<>(moving.leaves.get(i).cells);
			BlockPos[] cell = {BlockPos.ZERO};
			QuadEmitter emitter = Renderer.get().quadEmitter(quad -> take(faces, quad, cell[0]));

			for (BlockPos pos : own) {
				BlockState state = view.getBlockState(pos);
				cell[0] = pos;
				random.setSeed(state.getSeed(pos));
				models.get(state).emitQuads(emitter, view, pos, state, random, side -> {
					if (side == null) {
						return false;
					}

					// (Towards the wall it is whole too: that side comes into sight once it has moved.)
					beside.setWithOffset(pos, side);
					return own.contains(beside) && !Block.shouldRenderFace(state, view.getBlockState(beside), side);
				});
			}
		}

		return all;
	}

	private static void take(Faces to, QuadView quad, BlockPos pos) {
		int n = to.next();
		float nx = quad.faceNormal().x();
		float ny = quad.faceNormal().y();
		float nz = quad.faceNormal().z();
		to.ways[n * 3] = nx;
		to.ways[n * 3 + 1] = ny;
		to.ways[n * 3 + 2] = nz;
		to.bright[n] = quad.emissive();
		float x = 0.0F;
		float y = 0.0F;
		float z = 0.0F;

		for (int i = 0; i < 4; i++) {
			int c = (n * 4 + i) * CORNER;
			to.corners[c] = Osmara.mapX(pos.getX()) + quad.x(i);
			to.corners[c + 1] = pos.getY() + quad.y(i);
			to.corners[c + 2] = Osmara.mapZ(pos.getZ()) + quad.z(i);
			to.corners[c + 3] = quad.u(i);
			to.corners[c + 4] = quad.v(i);
			to.colours[n * 4 + i] = quad.color(i) | 0xFF000000;
			x += to.corners[c] * 0.25F;
			y += to.corners[c + 1] * 0.25F;
			z += to.corners[c + 2] * 0.25F;
		}

		to.before[n] = BlockPos.containing(x + nx * 0.3, y + ny * 0.3, z + nz * 0.3).asLong();
	}

	/** What the models ask for: the map, with everything shut. */
	private record View(OsmaraMap map, Set<String> shut) implements BlockAndTintGetter {
		@Override
		public BlockState getBlockState(BlockPos pos) {
			return Slides.state(this.map, this.shut, Osmara.mapX(pos.getX()), pos.getY(), Osmara.mapZ(pos.getZ()));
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
			return layer == LightLayer.SKY ? 15 : 0;
		}
	}
}
