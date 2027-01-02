package com.phiro.sabercraft.client.planet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.util.TriState;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.render.ShaderCompat;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: how the planet's materials look. The vanilla block states that stand for them (see
 * {@link OsmaraBlocks}) are drawn with the planet's textures, and the cells props hang on with
 * those props, but only while the player is in the planet's dimension; everywhere else each block
 * looks as it always did. All of it goes into the chunk meshes, so it costs what blocks cost.
 */
public final class OsmaraModels {
	private OsmaraModels() {
	}

	public static void init() {
		ModelLoadingPlugin.register(plugin -> plugin.modifyBlockModelAfterBake().register(ModelModifier.WRAP_PHASE, (model, context) -> wrap(model, context.state(),
				context.baker())));
	}

	private static BlockStateModel wrap(BlockStateModel model, BlockState state, ModelBaker baker) {
		OsmaraBlocks.Cube cube = OsmaraBlocks.cubeOf(state);

		if (cube != null) {
			return new CubeModel(model, look(cube, baker));
		}

		if (OsmaraBlocks.anchor(state)) {
			return new AnchorModel(model, sheets(baker));
		}

		if (state.is(Blocks.SNOW)) {
			return new LayerModel(model, state.getValue(SnowLayerBlock.LAYERS) / 8.0F, baker, sheets(baker));
		}

		OsmaraBlocks.Family family = OsmaraBlocks.familyOf(state.getBlock());
		return family != null ? new FamilyModel(model, family, baker) : model;
	}

	private static Material.Baked material(ModelBaker baker, String sprite) {
		return baker.materials().get(new Material(net.minecraft.resources.Identifier.parse(sprite)), () -> "SaberCraft planet");
	}

	/** The sheets of the props' tiles: the great one, the one of the machines, the one whose pictures move ({@link com.phiro.sabercraft.client.interior.tiles.TechTiles}). */
	private static Material.Baked[] sheets(ModelBaker baker) {
		return new Material.Baked[] {material(baker, "sabercraft:interior/atlas"), material(baker, "sabercraft:interior/tech"), material(baker, "sabercraft:interior/live")};
	}

	/** The pictures of a cube: sides by variant, top and bottom, and the light on them (or null). */
	private record Look(String name, Material.Baked[] sides, Material.Baked @Nullable [] glow, Material.@Nullable Baked top) {
		int variant(int x, int y, int z) {
			return OsmaraBlocks.picture(this.name, this.sides.length, x, y, z);
		}
	}

	private static Look look(OsmaraBlocks.Cube cube, ModelBaker baker) {
		String base = SaberCraft.MOD_ID + ":block/osmara/" + cube.name();
		Material.Baked[] sides = new Material.Baked[cube.variants()];
		Material.Baked[] glow = cube.glow() ? new Material.Baked[cube.variants()] : null;

		for (int v = 0; v < sides.length; v++) {
			String name = cube.variants() > 1 ? base + "_" + (v + 1) : base;
			sides[v] = material(baker, name);

			if (glow != null) {
				glow[v] = material(baker, name + "_glow");
			}
		}

		return new Look(cube.name(), sides, glow, cube.top() ? material(baker, base + "_top") : null);
	}

	/** Whether the planet is what is being drawn (also when it is drawn for the windows of a ship). */
	private static boolean here() {
		return OsmaraClient.active() || OutsideMesh.working();
	}

	private static final class CubeModel extends WrapperBlockStateModel {
		private final Look look;

		CubeModel(BlockStateModel model, Look look) {
			super(model);
			this.look = look;
		}

		@Override
		public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cull) {
			if (!here()) {
				super.emitQuads(emitter, level, pos, state, random, cull);
				return;
			}

			int v = this.look.variant(Osmara.mapX(pos.getX()), pos.getY(), Osmara.mapZ(pos.getZ()));

			for (Direction side : Direction.values()) {
				if (cull.test(side)) {
					continue;
				}

				boolean flat = side.getAxis() == Direction.Axis.Y && this.look.top != null;
				emitter.square(side, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F).uvUnitSquare().materialBake(flat ? this.look.top : this.look.sides[v], QuadEmitter.BAKE_NORMALIZED);
				emitter.color(-1, -1, -1, -1).cullFace(side).chunkLayer(ChunkSectionLayer.SOLID);
				emitter.emit();

				if (this.look.glow != null && !flat) {
					emitter.square(side, 0.0F, 0.0F, 1.0F, 1.0F, -0.0015F).uvUnitSquare().materialBake(this.look.glow[v], QuadEmitter.BAKE_NORMALIZED);
					emitter.color(-1, -1, -1, -1).cullFace(side).chunkLayer(ChunkSectionLayer.TRANSLUCENT).emissive(true).diffuseShade(false)
							.ambientOcclusion(TriState.FALSE);
					emitter.emit();
				}
			}
		}

		@Override
		public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
			return here() ? null : super.createGeometryKey(level, pos, state, random);
		}

		@Override
		public Material.Baked particleMaterial() {
			return here() ? this.look.sides[0] : super.particleMaterial();
		}

		@Override
		public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
			return here() ? this.look.sides[0] : super.particleMaterial(level, pos, state);
		}

		@Override
		public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
			return super.materialFlags(level, pos, state, random) | (here() && this.look.glow != null ? BakedQuad.FLAG_TRANSLUCENT : 0);
		}
	}

	/** The pictures of one of a family's textures, chosen by the place. */
	private record Pictures(String name, Material.Baked[] all) {
		Material.Baked at(BlockPos pos, BlockState state) {
			return this.all[this.all.length == 1 ? 0 : OsmaraBlocks.picture(this.name, this.all.length, state, Osmara.mapX(pos.getX()), pos.getY(), Osmara.mapZ(pos.getZ()))];
		}
	}

	/** Stairs, slabs, doors, fences: the vanilla shapes with other pictures. */
	private static final class FamilyModel extends WrapperBlockStateModel {
		private final Map<TextureAtlasSprite, Pictures> swap = new IdentityHashMap<>();
		private final OsmaraBlocks.Family family;
		private final Map<String, Pictures> pictures = new HashMap<>();

		FamilyModel(BlockStateModel model, OsmaraBlocks.Family family, ModelBaker baker) {
			super(model);
			this.family = family;
			family.textures.forEach((vanilla, own) -> {
				Material.Baked[] all = new Material.Baked[OsmaraBlocks.pictures(own)];

				for (int v = 0; v < all.length; v++) {
					all[v] = material(baker, SaberCraft.MOD_ID + ":block/osmara/" + own + (all.length > 1 ? "_" + (v + 1) : ""));
				}

				this.pictures.put(vanilla, new Pictures(own, all));
			});
			List<BlockStateModelPart> parts = new ArrayList<>();

			for (int i = 0; i < 8; i++) {
				model.collectParts(RandomSource.create(i * 7919L), parts);
			}

			for (BlockStateModelPart part : parts) {
				this.learn(part.getQuads(null));

				for (Direction side : Direction.values()) {
					this.learn(part.getQuads(side));
				}
			}
		}

		private void learn(List<BakedQuad> quads) {
			for (BakedQuad quad : quads) {
				TextureAtlasSprite sprite = quad.materialInfo().sprite();
				String path = sprite.contents().name().getPath();
				Pictures own = this.pictures.get(path.startsWith("block/") ? path.substring(6) : path);

				if (own != null) {
					this.swap.put(sprite, own);
				}
			}
		}

		@Override
		public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cull) {
			if (!here()) {
				super.emitQuads(emitter, level, pos, state, random, cull);
				return;
			}

			List<BlockStateModelPart> parts = new ArrayList<>(4);
			this.wrapped.collectParts(random, parts);

			for (BlockStateModelPart part : parts) {
				this.emit(emitter, part.getQuads(null), null, pos, state);

				for (Direction side : Direction.values()) {
					if (!cull.test(side)) {
						this.emit(emitter, part.getQuads(side), side, pos, state);
					}
				}
			}
		}

		private void emit(QuadEmitter emitter, List<BakedQuad> quads, @Nullable Direction cull, BlockPos pos, BlockState state) {
			for (BakedQuad quad : quads) {
				emitter.fromBakedQuad(quad).cullFace(cull);
				TextureAtlasSprite from = quad.materialInfo().sprite();
				Pictures own = this.swap.get(from);

				if (own != null) {
					TextureAtlasSprite to = own.at(pos, state).sprite();
					float du = from.getU1() - from.getU0();
					float dv = from.getV1() - from.getV0();

					for (int i = 0; i < 4; i++) {
						float u = (emitter.u(i) - from.getU0()) / du;
						float v = (emitter.v(i) - from.getV0()) / dv;
						emitter.uv(i, to.getU0() + (to.getU1() - to.getU0()) * u, to.getV0() + (to.getV1() - to.getV0()) * v);
					}

					emitter.color(-1, -1, -1, -1).animated(false);
				}

				emitter.emit();
			}
		}

		@Override
		public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
			return here() ? null : super.createGeometryKey(level, pos, state, random);
		}

		@Override
		public Material.Baked particleMaterial() {
			return here() && !this.swap.isEmpty() ? this.swap.values().iterator().next().all[0] : super.particleMaterial();
		}
	}

	/** Snow: a thin layer of whatever cube lies below it. */
	private static final class LayerModel extends WrapperBlockStateModel {
		private final float height;
		private final Look[] looks;
		private final Material.Baked[] sheets;

		LayerModel(BlockStateModel model, float height, ModelBaker baker, Material.Baked[] sheets) {
			super(model);
			this.height = height;
			this.sheets = sheets;
			this.looks = new Look[OsmaraBlocks.cubes().size()];

			for (OsmaraBlocks.Cube cube : OsmaraBlocks.cubes()) {
				this.looks[cube.index()] = look(cube, baker);
			}
		}

		@Override
		public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cull) {
			if (!here()) {
				super.emitQuads(emitter, level, pos, state, random, cull);
				return;
			}

			props(emitter, level, pos, this.sheets);
			BlockPos under = pos.below();
			OsmaraBlocks.Cube cube = OsmaraBlocks.cubeOf(level.getBlockState(under));

			if (cube == null) {
				super.emitQuads(emitter, level, pos, state, random, cull);
				return;
			}

			Look look = this.looks[cube.index()];
			Material.Baked picture = look.top != null ? look.top : look.sides[look.variant(Osmara.mapX(under.getX()), under.getY(), Osmara.mapZ(under.getZ()))];
			emitter.square(Direction.UP, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F - this.height).uvUnitSquare().materialBake(picture, QuadEmitter.BAKE_NORMALIZED);
			emitter.color(-1, -1, -1, -1).chunkLayer(ChunkSectionLayer.SOLID);
			emitter.emit();

			for (Direction side : Direction.Plane.HORIZONTAL) {
				BlockState beside = level.getBlockState(pos.relative(side));

				if (cull.test(side) || beside.is(Blocks.SNOW) && beside.getValue(SnowLayerBlock.LAYERS) / 8.0F >= this.height) {
					continue;
				}

				emitter.square(side, 0.0F, 0.0F, 1.0F, this.height, 0.0F);
				emitter.uv(0, 0.0F, 0.0F).uv(1, 0.0F, this.height).uv(2, 1.0F, this.height).uv(3, 1.0F, 0.0F).materialBake(picture, QuadEmitter.BAKE_NORMALIZED);
				// (Soft: these small steps are meant to be read as a slope, not as edges.)
				int soft = 0xFFE4E4E4;
				emitter.color(soft, soft, soft, soft).cullFace(side).chunkLayer(ChunkSectionLayer.SOLID).diffuseShade(false).ambientOcclusion(TriState.FALSE);
				emitter.emit();
			}
		}

		@Override
		public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
			return here() ? null : super.createGeometryKey(level, pos, state, random);
		}

		@Override
		public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
			return super.materialFlags(level, pos, state, random) | (here() ? BakedQuad.FLAG_TRANSLUCENT : 0);
		}
	}

	private static final class AnchorModel extends WrapperBlockStateModel {
		private final Material.Baked[] sheets;

		AnchorModel(BlockStateModel model, Material.Baked[] sheets) {
			super(model);
			this.sheets = sheets;
		}

		@Override
		public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cull) {
			if (!here()) {
				super.emitQuads(emitter, level, pos, state, random, cull);
				return;
			}

			props(emitter, level, pos, this.sheets);
		}

		@Override
		public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
			return here() ? null : super.createGeometryKey(level, pos, state, random);
		}

		@Override
		public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
			return super.materialFlags(level, pos, state, random) | (here() ? BakedQuad.FLAG_TRANSLUCENT : 0);
		}
	}

	// --- Props -------------------------------------------------------------------------------------

	private static void props(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, Material.Baked[] sheets) {
		int mx = Osmara.mapX(pos.getX());
		int mz = Osmara.mapZ(pos.getZ());

		TextureAtlasSprite[] sprites = {sheets[0].sprite(), sheets[1].sprite(), sheets[2].sprite()};

		for (OsmaraMap.Prop prop : OsmaraMap.get().props(mx, pos.getY(), mz)) {
			if (prop.overlay() == null || OsmaraClient.shown(prop.overlay())) {
				PropModels.draw(new MeshBuilder(new PropSink(emitter, level, pos, sprites, (float) (prop.x() - mx), (float) (prop.y() - pos.getY()),
						(float) (prop.z() - mz), prop.yaw())).sheets(), prop);
			}
		}
	}

	/**
	 * With a shader pack wide veils of light and mist are left out. How thin they are stands in the colour of their corners, and packs do not read that of the
	 * land: a ray of light would be a white wall. (They bring a haze and a glow of their own.) Tests switch it.
	 */
	public static boolean bare = true;

	/** Whether a face is such a veil: shining, clear, and wider than the halo of a small lamp. */
	public static boolean veil(MeshBuilder.Layer layer, float[] p, int[] colours, int lightMode) {
		float size = shining(layer, p, lightMode);
		return size > 40.0F || size > 4.5F && ((colours[0] | colours[1] | colours[2] | colours[3]) >>> 24 & 0x80) == 0;
	}

	/** How large a shining, clear face is, in blocks squared (0 = it is none). */
	public static float shining(MeshBuilder.Layer layer, float[] p, int lightMode) {
		if (layer == MeshBuilder.Layer.SOLID || layer == MeshBuilder.Layer.LIGHT || lightMode != 1 && layer != MeshBuilder.Layer.GLOW && layer != MeshBuilder.Layer.HOLO) {
			return 0.0F;
		}

		float ax = p[5] - p[0];
		float ay = p[6] - p[1];
		float az = p[7] - p[2];
		float bx = p[15] - p[0];
		float by = p[16] - p[1];
		float bz = p[17] - p[2];
		return (float) Math.sqrt((ax * ax + ay * ay + az * az) * (bx * bx + by * by + bz * bz));
	}

	/** Takes a prop's quads, turns them to their place and gives each the light of where it is. */
	private static final class PropSink implements MeshBuilder.Sink {
		private final QuadEmitter emitter;
		private final BlockAndTintGetter level;
		private final BlockPos pos;
		private final TextureAtlasSprite[] sprites;
		private final float x;
		private final float y;
		private final float z;
		private final float cos;
		private final float sin;
		private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
		private final it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap lights = new it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap();

		PropSink(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, TextureAtlasSprite[] sprites, float x, float y, float z, float yaw) {
			this.emitter = emitter;
			this.level = level;
			this.pos = pos;
			this.sprites = sprites;
			this.x = x;
			this.y = y;
			this.z = z;
			this.cos = (float) Math.cos(Math.toRadians(yaw));
			this.sin = (float) Math.sin(Math.toRadians(yaw));
			this.lights.defaultReturnValue(-1);
		}

		private int light(float px, float py, float pz) {
			this.at.set(this.pos.getX() + (int) Math.floor(px), this.pos.getY() + (int) Math.floor(py), this.pos.getZ() + (int) Math.floor(pz));
			long key = this.at.asLong();
			int light = this.lights.get(key);

			if (light == -1) {
				light = this.level.getBlockState(this.at).isSolidRender() ? 0 : LightCoordsUtil.getLightCoords(this.level, this.at);
				this.lights.put(key, light);
			}

			return light;
		}

		@Override
		public void quad(MeshBuilder.Layer layer, float[] p, float nx, float ny, float nz, int[] colours, int lightMode, int fixedLight, int anim, int[] samples) {
			if (layer == MeshBuilder.Layer.LIGHT || bare && veil(layer, p, colours, lightMode) && ShaderCompat.shaderPackInUse()) {
				return;
			}

			boolean bright = lightMode == 1 || layer == MeshBuilder.Layer.GLOW || layer == MeshBuilder.Layer.HOLO;
			boolean clear = layer != MeshBuilder.Layer.SOLID;
			float tx = nx * this.cos - nz * this.sin;
			float tz = nx * this.sin + nz * this.cos;
			// (Which sheet it is stands before the point, see MeshBuilder#atlasU.)
			int sheet = Math.min(2, (int) (p[3] * 0.5F));
			TextureAtlasSprite sprite = this.sprites[sheet];
			float shade = bright ? 1.0F : tx * tx * 0.6F + ny * ny * (ny > 0 ? 1.0F : 0.5F) + tz * tz * 0.8F;

			for (int i = 0; i < 4; i++) {
				float px = p[i * 5];
				float pz = p[i * 5 + 2];
				float wx = this.x + px * this.cos - pz * this.sin;
				float wy = this.y + p[i * 5 + 1];
				float wz = this.z + px * this.sin + pz * this.cos;
				this.emitter.pos(i, wx, wy, wz);
				this.emitter.uv(i, sprite.getU(p[i * 5 + 3] - sheet * 2), sprite.getV(p[i * 5 + 4]));
				int c = colours[i];
				// Darker close to the ground, where little light gets.
				float low = bright ? 1.0F : shade * (0.80F + 0.20F * Math.min(1.0F, Math.max(0.0F, p[i * 5 + 1]) * 2.2F));
				this.emitter.color(i, c & 0xFF000000 | (int) ((c >> 16 & 255) * low) << 16 | (int) ((c >> 8 & 255) * low) << 8 | (int) ((c & 255) * low));
				this.emitter.lightmap(i, bright ? LightCoordsUtil.FULL_BRIGHT : this.light(wx + tx * 0.35F, wy + ny * 0.35F + 0.02F, wz + tz * 0.35F));
			}

			this.emitter.cullFace(null).diffuseShade(false).ambientOcclusion(TriState.FALSE).emissive(bright)
					.chunkLayer(clear ? ChunkSectionLayer.TRANSLUCENT : ChunkSectionLayer.CUTOUT).animated(sheet == 2).tintIndex(-1);
			this.emitter.emit();
		}
	}
}
