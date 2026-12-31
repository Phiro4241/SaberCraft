package com.phiro.sabercraft.client.planet;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.render.ShaderCompat;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.voyage.quest.m8.TowerFall;

/**
 * Phase 34: the head of the bell tower while it comes down: its own blocks and whatever hung on them, cut into the pieces
 * {@link TowerFall} knows of, each drawn where that says it is. Nothing of it is there but for those seconds.
 */
public final class TowerPieces {
	private static final int X0 = 246;
	private static final int Y0 = 92;
	private static final int Z0 = 238;
	private static final int WIDE = 32;
	private static final int TALL = 48;
	/** Five numbers a corner (place on the map, place on the sheet), three a quad (which way it looks). */
	private static final int CORNERS = 20;

	/** The faces of one piece. */
	private static final class Faces {
		float[] places = new float[CORNERS * 256];
		float[] ways = new float[3 * 256];
		/** What shines by itself. */
		boolean[] bright = new boolean[256];
		int[] colours = new int[4 * 256];
		int count;

		private int next() {
			if (this.count == this.bright.length) {
				this.places = Arrays.copyOf(this.places, this.places.length * 2);
				this.ways = Arrays.copyOf(this.ways, this.ways.length * 2);
				this.bright = Arrays.copyOf(this.bright, this.bright.length * 2);
				this.colours = Arrays.copyOf(this.colours, this.colours.length * 2);
			}

			return this.count++;
		}
	}

	private static Faces @Nullable [] pieces;
	private static @Nullable BlockStateModelSet models;
	/** How far it is, as the actor says for this picture (below 0: it stands). */
	private static float now = -1.0F;

	private TowerPieces() {
	}

	public static void init() {
		LevelRenderEvents.COLLECT_SUBMITS.register(TowerPieces::submit);
	}

	/** (What the actor's model does: the rest comes by itself, once all actors are done.) */
	public static void draw(ActorView actor) {
		now = actor.progress() * TowerFall.TICKS;
	}

	private static void submit(LevelRenderContext context) {
		float t = now;
		now = -1.0F;
		Minecraft client = Minecraft.getInstance();

		if (t < 0.0F || client.level == null) {
			// (The next time it is another tower: other lamps may be out, other pictures on the sheet.)
			pieces = t < 0.0F && !ShaderCompat.renderingShadowPass() ? null : pieces;
			return;
		}

		BlockStateModelSet set = client.getModelManager().getBlockStateModelSet();

		if (pieces == null || models != set) {
			pieces = make(set);
			models = set;
		}

		Vec3 camera = context.levelState().cameraRenderState.pos;
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		PoseStack pose = context.poseStack();
		pose.pushPose();
		pose.translate(corner.x - camera.x, corner.y - camera.y, corner.z - camera.z);
		Faces[] all = pieces;
		int[] light = new int[all.length];
		Matrix4f[] places = new Matrix4f[all.length];
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		for (int i = 0; i < all.length; i++) {
			places[i] = TowerFall.place(i, t, new Matrix4f());

			if (all[i].count > 0) {
				Vector3f middle = places[i].transformPosition(new Vector3f(all[i].places[0], all[i].places[1], all[i].places[2]));
				pos.set(corner.x + middle.x, corner.y + middle.y + 0.5, corner.z + middle.z);
				// (Among falling stones it is as light as in the open, but for the lamps that are near.)
				light[i] = LightCoordsUtil.pack(client.level.getBrightness(LightLayer.BLOCK, pos), Math.max(13, client.level.getBrightness(LightLayer.SKY, pos)));
			}
		}

		context.submitNodeCollector().submitCustomGeometry(pose, RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS), (at, buffer) -> {
			for (int i = 0; i < all.length; i++) {
				// (Its lamps go out when it is torn off.)
				float glow = 1.0F - Mth.clamp((t - TowerFall.goes(i) + 6.0F) / 6.0F, 0.0F, 1.0F) * 0.85F;
				emit(at, buffer, all[i], places[i], light[i], glow);
			}
		});
		pose.popPose();
	}

	private static void emit(PoseStack.Pose at, VertexConsumer buffer, Faces faces, Matrix4f place, int light, float glow) {
		Matrix4f to = new Matrix4f(at.pose()).mul(place);
		Matrix3f turn = new Matrix3f(at.normal()).mul(place.normal(new Matrix3f()));
		Vector3f p = new Vector3f();
		Vector3f n = new Vector3f();

		for (int q = 0; q < faces.count; q++) {
			turn.transform(faces.ways[q * 3], faces.ways[q * 3 + 1], faces.ways[q * 3 + 2], n).normalize();
			boolean bright = faces.bright[q] && glow > 0.2F;

			for (int i = 0; i < 4; i++) {
				int c = q * CORNERS + i * 5;
				to.transformPosition(faces.places[c], faces.places[c + 1], faces.places[c + 2], p);
				int colour = faces.colours[q * 4 + i];

				if (faces.bright[q]) {
					colour = colour & 0xFF000000 | (int) ((colour >> 16 & 255) * glow) << 16 | (int) ((colour >> 8 & 255) * glow) << 8 | (int) ((colour & 255) * glow);
				}

				buffer.addVertex(p.x, p.y, p.z, colour, faces.places[c + 3], faces.places[c + 4], OverlayTexture.NO_OVERLAY, bright ? LightCoordsUtil.FULL_BRIGHT : light, n.x, n.y, n.z);
			}
		}
	}

	// --- Cutting it up -------------------------------------------------------------------------------------------------

	private static int cell(int x, int y, int z) {
		return ((x - X0) * WIDE + z - Z0) * TALL + y - Y0;
	}

	private static boolean inside(int x, int y, int z) {
		return x >= X0 && x < X0 + WIDE && z >= Z0 && z < Z0 + WIDE && y >= Y0 && y < Y0 + TALL;
	}

	private static BlockState[] cells(Set<String> overlays) {
		BlockState[] cells = new BlockState[WIDE * WIDE * TALL];
		Arrays.fill(cells, Blocks.AIR.defaultBlockState());

		for (int cx = X0 >> 4; cx <= X0 + WIDE - 1 >> 4; cx++) {
			for (int cz = Z0 >> 4; cz <= Z0 + WIDE - 1 >> 4; cz++) {
				OsmaraMap.get().chunk(cx, cz, overlays, (x, y, z, state) -> {
					if (inside(x, y, z)) {
						cells[cell(x, y, z)] = state;
					}
				});
			}
		}

		return cells;
	}

	private static Faces[] make(BlockStateModelSet models) {
		Set<String> shown = new HashSet<>(OsmaraClient.overlays());
		shown.remove(TowerFall.BREAKS);
		shown.remove(TowerFall.FALLEN);
		BlockState[] stands = cells(shown);
		BlockState[] gone = cells(Set.of(TowerFall.BREAKS));
		int[] whose = new int[stands.length];
		Faces[] all = new Faces[TowerFall.COUNT];

		for (int i = 0; i < all.length; i++) {
			all[i] = new Faces();
		}

		for (int x = X0; x < X0 + WIDE; x++) {
			for (int z = Z0; z < Z0 + WIDE; z++) {
				for (int y = Y0; y < Y0 + TALL; y++) {
					int at = cell(x, y, z);
					boolean falls = !stands[at].isAir() && !stands[at].is(Blocks.LIGHT) && stands[at] != gone[at] && OsmaraMap.get().overlaid(TowerFall.BREAKS, x, y, z) != null;
					whose[at] = falls ? TowerFall.piece(x, y, z) : -1;
				}
			}
		}

		View view = new View(stands);
		RandomSource random = RandomSource.create();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockPos.MutableBlockPos beside = new BlockPos.MutableBlockPos();
		int[] piece = {0};
		QuadEmitter emitter = Renderer.get().quadEmitter(quad -> take(all[piece[0]], quad, pos));

		for (int x = X0; x < X0 + WIDE; x++) {
			for (int z = Z0; z < Z0 + WIDE; z++) {
				for (int y = Y0; y < Y0 + TALL; y++) {
					int own = whose[cell(x, y, z)];

					if (own < 0) {
						continue;
					}

					BlockState state = stands[cell(x, y, z)];
					piece[0] = own;
					pos.set(x, y, z);
					random.setSeed(state.getSeed(pos));
					// (Where one piece ends one sees into the wall once it is apart.)
					models.get(state).emitQuads(emitter, view, pos, state, random, side -> {
						if (side == null) {
							return false;
						}

						beside.setWithOffset(pos, side);
						int bx = Osmara.mapX(beside.getX());
						int bz = Osmara.mapZ(beside.getZ());
						return inside(bx, beside.getY(), bz) && whose[cell(bx, beside.getY(), bz)] == own && !Block.shouldRenderFace(state, view.getBlockState(beside), side);
					});
				}
			}
		}

		return all;
	}

	private static void take(Faces to, QuadView quad, BlockPos pos) {
		int n = to.next();
		to.ways[n * 3] = quad.faceNormal().x();
		to.ways[n * 3 + 1] = quad.faceNormal().y();
		to.ways[n * 3 + 2] = quad.faceNormal().z();
		to.bright[n] = quad.emissive();

		for (int i = 0; i < 4; i++) {
			int c = n * CORNERS + i * 5;
			to.places[c] = Osmara.mapX(pos.getX()) + quad.x(i);
			to.places[c + 1] = pos.getY() + quad.y(i);
			to.places[c + 2] = Osmara.mapZ(pos.getZ()) + quad.z(i);
			to.places[c + 3] = quad.u(i);
			to.places[c + 4] = quad.v(i);
			to.colours[n * 4 + i] = quad.color(i) | 0xFF000000;
		}
	}

	/** What the models ask for. */
	private record View(BlockState[] cells) implements BlockAndTintGetter {
		@Override
		public BlockState getBlockState(BlockPos pos) {
			int x = Osmara.mapX(pos.getX());
			int z = Osmara.mapZ(pos.getZ());
			return inside(x, pos.getY(), z) ? this.cells[cell(x, pos.getY(), z)] : Blocks.AIR.defaultBlockState();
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
