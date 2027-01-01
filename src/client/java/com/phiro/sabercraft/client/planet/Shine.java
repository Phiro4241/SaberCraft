package com.phiro.sabercraft.client.planet;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.event.Event;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.client.render.ShaderCompat;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: lamps that light a place from where they hang. The game itself only knows how bright a cell is: everything in it takes on the same tone, whichever way it
 * faces. Here each lamp near the player is painted over the finished solid picture once more (osmara_shine.fsh): brighter the nearer, dark on the side turned away, with
 * soft shadows of whatever stands before it, a gleam on metal and wet stone. Fires, blades and flashes do the same for as long as they are there ({@link #flash},
 * {@link #here}). Where the lamps are comes from the world itself (the lights in it), their colours from the things that hang there. While a shader pack draws the world
 * it does all of this itself.
 */
public final class Shine {
	/** At most so many lamps in one picture; the shader's lists are as long. */
	private static final int MOST = 48;
	/** Of them for what is there only for a moment: flashes, blades. They never take a lamp's place, or lamps would go out and on with every stroke. */
	private static final int BRIEF = 12;
	/** So many whole pictures may be painted over each other: by the lamps, by what is brief. */
	private static final float SCREENS = 11.0F;
	private static final float BRIEFLY = 3.0F;
	private static final int BYTES = 64 * 2 + 16 * 2 + 16 * 3 * MOST;
	private static final int WARM = 0xFFB46C;
	private static final int COLD = 0xD6E6FF;
	private static final int SEA = 0x6FE3D0;
	/** So far round the player lamps are looked for (sections). */
	private static final int WIDE = 2;
	private static final int TALL = 1;

	private static RenderPipeline pipeline;
	private static @Nullable MappableRingBuffer numbers;
	private static @Nullable GpuTexture copy;
	private static @Nullable GpuTextureView copyView;

	private static final Long2ObjectOpenHashMap<Section> SECTIONS = new Long2ObjectOpenHashMap<>();
	private static @Nullable Long2ObjectOpenHashMap<List<OsmaraMap.Prop>> props;
	private static final List<Flash> FLASHES = new ArrayList<>();
	private static final List<Source> HERE = new ArrayList<>();
	private static final Matrix4f TO = new Matrix4f();
	private static int turn;
	private static int drawn;
	private static final ShineShares SHARES = new ShineShares();
	private static final Vector3f LOOKED = new Vector3f();
	private static Vec3 stood = Vec3.ZERO;
	private static long painted;
	/** How much of the lamps' own light the plain light of the cells still carries (0: none of it is taken away). */
	private static float takes;

	/** A light in the world: where, what colour, how far, how strong. */
	private record Source(double x, double y, double z, int colour, float reach, float strength) {
		long key() {
			return (Math.round(this.x * 8.0) * 73856093L ^ Math.round(this.y * 8.0) * 19349663L ^ Math.round(this.z * 8.0) * 83492791L) * 31L + this.colour;
		}
	}

	private record Section(List<Source> lights, long until) {
	}

	private record Flash(Vec3 at, int colour, float reach, float strength, long from, int life) {
	}

	private Shine() {
	}

	static void init() {
		pipeline = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
				.withLocation(SaberCraft.id("pipeline/osmara_shine"))
				.withVertexShader(SaberCraft.id("core/osmara_shine"))
				.withFragmentShader(SaberCraft.id("core/osmara_shine"))
				.withBindGroupLayout(BindGroupLayout.builder().withSampler("DepthSampler").withSampler("SceneSampler").withUniform("Shine", UniformType.UNIFORM_BUFFER).build())
				.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
				.build());
		// (Before the hand lamp and before the air: fog lies over what they show.)
		LevelRenderEvents.AFTER_SOLID_FEATURES.addPhaseOrdering(SaberCraft.id("shine"), SaberCraft.id("hand_lamp"));
		LevelRenderEvents.AFTER_SOLID_FEATURES.addPhaseOrdering(SaberCraft.id("shine"), Event.DEFAULT_PHASE);
		LevelRenderEvents.AFTER_SOLID_FEATURES.register(SaberCraft.id("shine"), Shine::draw);
	}

	/** Whether lamps are painted now. */
	public static boolean on() {
		return ImmersionConfig.get().lampLight && OsmaraClient.active() && !ShaderCompat.shaderPackInUse();
	}

	/** Something flashes: it lights what is round it and is gone after so many ticks. */
	public static void flash(Vec3 at, int colour, double reach, double strength, int life) {
		ClientLevel level = Minecraft.getInstance().level;

		if (level != null && OsmaraClient.active() && on() && FLASHES.size() < 24) {
			// (Many sparks at one place are one light.)
			for (int i = 0; i < FLASHES.size(); i++) {
				Flash other = FLASHES.get(i);

				if (other.colour == colour && other.at.distanceToSqr(at) < 1.5) {
					if (level.getGameTime() - other.from < 2) {
						return;
					}

					FLASHES.remove(i);
					break;
				}
			}

			FLASHES.add(new Flash(at, colour, (float) reach, (float) strength, level.getGameTime(), life));
		}
	}

	/** Something shines there in this very frame (world space): asked for anew every frame. */
	public static void here(Vec3 at, int colour, double reach, double strength) {
		if (HERE.size() < 24) {
			HERE.add(new Source(at.x, at.y, at.z, colour, (float) reach, (float) strength));
		}
	}

	/** How much weaker the plain light of the cells is while the lamps are painted (1: as ever). */
	public static float plain() {
		return on() ? 1.0F - 0.24F * takes : 1.0F;
	}

	static void tick(Minecraft client) {
		ClientLevel level = client.level;

		if (level == null || !on()) {
			SECTIONS.clear();
			FLASHES.clear();
			HERE.clear();
			takes = 0.0F;
			return;
		}

		takes = Math.min(1.0F, takes + 0.05F);
		long now = level.getGameTime();
		FLASHES.removeIf(flash -> now - flash.from > flash.life || now < flash.from);
		Vec3 eye = client.gameRenderer.mainCamera().position();
		int sx = SectionPos.blockToSectionCoord(eye.x);
		int sy = SectionPos.blockToSectionCoord(eye.y);
		int sz = SectionPos.blockToSectionCoord(eye.z);
		int looked = 0;
		int side = WIDE * 2 + 1;
		int all = side * side * (TALL * 2 + 1);

		// (The nearest first whenever one has come to a new place; then all of them in turn, again and again.)
		for (int i = 0; i < all && looked < 6; i++) {
			int k = (i + turn) % all;
			int x = sx + spread(k % side);
			int z = sz + spread(k / side % side);
			int y = sy + spread(k / side / side);
			long key = SectionPos.asLong(x, y, z);
			Section section = SECTIONS.get(key);

			if (section == null || section.until < now) {
				SECTIONS.put(key, new Section(scan(level, x, y, z), now + 50 + (key & 31)));
				looked++;
			}
		}

		turn = (turn + 7) % all;

		if (now % 100 == 0) {
			SECTIONS.long2ObjectEntrySet().removeIf(e -> Math.abs(SectionPos.x(e.getLongKey()) - sx) > WIDE + 2 || Math.abs(SectionPos.z(e.getLongKey()) - sz) > WIDE + 2);
		}
	}

	/** 0 1 2 3 4 as 0 1 -1 2 -2. */
	private static int spread(int i) {
		return (i & 1) == 0 ? -(i >> 1) : (i >> 1) + 1;
	}

	private static List<Source> scan(ClientLevel level, int x, int y, int z) {
		if (y < level.getMinSectionY() || y > level.getMaxSectionY() || !(level.getChunk(x, z, ChunkStatus.FULL, false) instanceof LevelChunk chunk)) {
			return List.of();
		}

		BlockPos origin = OsmaraClient.origin();
		int ox = origin == null ? 0 : origin.getX();
		int oz = origin == null ? 0 : origin.getZ();
		List<Source> found = new ArrayList<>();
		BlockPos.MutableBlockPos cell = new BlockPos.MutableBlockPos();

		// What shines by itself: from where its flame is, in its colour; as far as the game's own light of it, or else as its size allows.
		for (OsmaraMap.Prop prop : props(SectionPos.asLong(x - (ox >> 4), y, z - (oz >> 4)))) {
			Glow glow = prop.overlay() != null && !OsmaraClient.shown(prop.overlay()) ? null : Glow.of(prop);

			if (glow == null || glow.none()) {
				continue;
			}

			double a = Math.toRadians(prop.yaw());
			double px = prop.x() + ox + glow.x() * Math.cos(a) - glow.z() * Math.sin(a);
			double py = prop.y() + glow.y();
			double pz = prop.z() + oz + glow.x() * Math.sin(a) + glow.z() * Math.cos(a);
			int most = 0;

			for (int i = 0; i < 5 * 5 * 5; i++) {
				BlockState state = level.getBlockState(cell.set(Mth.floor(px) + i % 5 - 2, Mth.floor(py) + i / 25 - 2, Mth.floor(pz) + i / 5 % 5 - 2));
				most = Math.max(most, state.is(Blocks.LIGHT) ? state.getValue(BlockStateProperties.LEVEL) : 0);
			}

			float wide = Mth.sqrt(glow.area());
			if (glow.area() > 60.0F && !prop.type().id.startsWith("kelp")) {
				// (A great light: the heart of a machine, the lamp of the quay.)
				add(found, new Source(px, py, pz, glow.colour(), 17.0F, 2.1F));
				continue;
			}

			add(found, new Source(px, py, pz, glow.colour(), Math.max(Math.min(8.0F, 2.6F + 2.8F * wide), most * 0.68F), Math.max(Math.min(0.9F, 0.3F + 0.4F * wide), most == 0 ? 0.0F : 0.3F + most * 0.055F)));
		}

		LevelChunkSection section = chunk.getSection(level.getSectionIndexFromSectionY(y));

		if (section.hasOnlyAir() || !section.maybeHas(Shine::shines)) {
			return found;
		}

		// Lights of the game with nothing to be seen that shines: a soft one in the colour of the place.
		for (int i = 0; i < 4096; i++) {
			BlockState state = section.getBlockState(i & 15, i >> 8, i >> 4 & 15);

			if (!shines(state)) {
				continue;
			}

			int bx = SectionPos.sectionToBlockCoord(x) + (i & 15);
			int by = SectionPos.sectionToBlockCoord(y) + (i >> 8);
			int bz = SectionPos.sectionToBlockCoord(z) + (i >> 4 & 15);

			if (!lamp(bx - ox, by, bz - oz)) {
				int bright = state.is(Blocks.LIGHT) ? state.getValue(BlockStateProperties.LEVEL) : state.getLightEmission();
				add(found, new Source(bx + 0.5, by + 0.5, bz + 0.5, tone(bx - ox, by, bz - oz), 2.0F + bright * 0.5F, 0.25F + bright * 0.045F));
			}
		}

		return found;
	}

	private static boolean shines(BlockState state) {
		return state.is(Blocks.LIGHT) ? state.getValue(BlockStateProperties.LEVEL) >= 6 : state.getLightEmission() >= 7 && state.getFluidState().isEmpty();
	}

	/** Lights close together are one (a strip along a ceiling, a row of candles). */
	private static void add(List<Source> found, Source one) {
		for (int i = 0; i < found.size(); i++) {
			Source other = found.get(i);
			double dx = one.x - other.x;
			double dy = one.y - other.y;
			double dz = one.z - other.z;

			if (one.colour == other.colour && dx * dx + dy * dy + dz * dz < 4.5) {
				found.set(i, new Source((one.x + other.x) / 2.0, (one.y + other.y) / 2.0, (one.z + other.z) / 2.0, one.colour, Math.max(one.reach, other.reach) + 0.4F, Math.min(1.35F, Math.max(one.strength, other.strength) + 0.1F)));
				return;
			}
		}

		found.add(one);
	}

	/** What stands in a section of the map. */
	private static List<OsmaraMap.Prop> props(long section) {
		OsmaraMap map = OsmaraMap.get();

		if (props == null) {
			if (!map.ready()) {
				return List.of();
			}

			Long2ObjectOpenHashMap<List<OsmaraMap.Prop>> all = new Long2ObjectOpenHashMap<>();

			for (List<OsmaraMap.Prop> cell : map.allProps()) {
				for (OsmaraMap.Prop prop : cell) {
					all.computeIfAbsent(SectionPos.asLong(Mth.floor(prop.x()) >> 4, Mth.floor(prop.y()) >> 4, Mth.floor(prop.z()) >> 4), k -> new ArrayList<>()).add(prop);
				}
			}

			props = all;
		}

		return props.getOrDefault(section, List.of());
	}

	/** Whether something that shines by itself is so near a light that it is the light of it. */
	private static boolean lamp(int x, int y, int z) {
		for (int sx = x - 2 >> 4; sx <= x + 2 >> 4; sx++) {
			for (int sy = y - 3 >> 4; sy <= y + 3 >> 4; sy++) {
				for (int sz = z - 2 >> 4; sz <= z + 2 >> 4; sz++) {
					for (OsmaraMap.Prop prop : props(SectionPos.asLong(sx, sy, sz))) {
						if (Math.abs(prop.x() - x - 0.5) < 3.0 && Math.abs(prop.z() - z - 0.5) < 3.0 && Math.abs(prop.y() - y - 0.5) < 4.5 && (prop.overlay() == null || OsmaraClient.shown(prop.overlay())) && !Glow.of(prop).none()) {
							return true;
						}
					}
				}
			}
		}

		return false;
	}

	/** The colour of a light without anything that shines: that of the place. */
	private static int tone(int x, int y, int z) {
		OsmaraMap map = OsmaraMap.get();
		OsmaraMap.Zone zone = map.ready() ? map.zone(new Vec3(x + 0.5, y + 0.5, z + 0.5), "") : null;
		String name = zone == null ? "" : zone.name();
		return name.contains("dusk") || name.contains("fort") ? COLD : name.contains("choir") || name.contains("trench") || name.contains("gauge") || name.contains("cove") ? SEA : WARM;
	}

	private static void draw(LevelRenderContext context) {
		if (ShaderCompat.renderingShadowPass()) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		ClientLevel level = client.level;
		drawn = 0;

		if (level == null || !on()) {
			HERE.clear();
			return;
		}

		CameraRenderState camera = context.levelState().cameraRenderState;
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		float seconds = (level.getGameTime() % 24000L + partial) / 20.0F;
		TO.set(OsmaraAir.projection()).mul(camera.viewRotationMatrix);
		List<Picked> picked = new ArrayList<>();
		List<Picked> brief = new ArrayList<>();
		// (By day, out in the open, a lamp hardly shows.)
		float sky = Mth.clamp((OsmaraSky.number(OsmaraClient.hour(partial), 0) - 0.34F) / 0.6F, 0.0F, 1.0F);

		for (Section section : SECTIONS.values()) {
			for (Source one : section.lights) {
				double dx = one.x - camera.pos.x;
				double dy = one.y - camera.pos.y;
				double dz = one.z - camera.pos.z;

				if (dx * dx + dy * dy + dz * dz < 44.0 * 44.0) {
					float share = 1.0F;

					if (sky > 0.05F) {
						int day = level.getBrightness(net.minecraft.world.level.LightLayer.SKY, BlockPos.containing(one.x, one.y, one.z));
						share = 1.0F - sky * 0.72F * Mth.clamp((day - 4) / 9.0F, 0.0F, 1.0F);
					}

					// (Fire is never quite still.)
					float lives = (one.colour >> 16 & 255) > 240 && (one.colour >> 8 & 255) < 190 && (one.colour & 255) < 120 ? 0.93F + 0.07F * Mth.sin(seconds * 9.1F + (float) one.x) * Mth.sin(seconds * 5.3F + (float) one.z) : 1.0F;
					pick(picked, one, (float) dx, (float) dy, (float) dz, share * lives);
				}
			}
		}

		for (Flash flash : FLASHES) {
			float age = (level.getGameTime() - flash.from + partial) / flash.life;

			if (age >= 0.0F && age < 1.0F) {
				pick(brief, new Source(flash.at.x, flash.at.y, flash.at.z, flash.colour, flash.reach, flash.strength), (float) (flash.at.x - camera.pos.x), (float) (flash.at.y - camera.pos.y), (float) (flash.at.z - camera.pos.z),
						(1.0F - age) * (1.0F - age));
			}
		}

		blades(level, camera.pos, partial);

		for (Source one : HERE) {
			pick(brief, one, (float) (one.x - camera.pos.x), (float) (one.y - camera.pos.y), (float) (one.z - camera.pos.z), 1.0F);
		}

		HERE.clear();

		// (After a cut or a jump everything is there at once; else a lamp for which there is no more room fades.)
		Vector3f look = camera.viewRotationMatrix.positiveZ(new Vector3f());
		boolean cut = camera.pos.distanceToSqr(stood) > 9.0 || look.dot(LOOKED) < 0.8F;
		long now = Util.getMillis();
		float past = Mth.clamp((now - painted) / 1000.0F, 0.0F, 0.1F);
		stood = camera.pos;
		LOOKED.set(look);
		painted = now;
		share(picked, MOST - BRIEF, SCREENS, SHARES, cut ? 1.0F : past * 2.5F);
		share(brief, BRIEF, BRIEFLY, null, 1.0F);
		picked.addAll(brief);

		if (picked.isEmpty()) {
			return;
		}

		int count = picked.size();
		paint(context.gameRenderer().mainRenderTarget(), picked, count, seconds);
		drawn = count;
	}

	/** Leaves those for which there is room, the last of them weaker. */
	private static void share(List<Picked> picked, int most, float screens, @Nullable ShineShares shares, float step) {
		long[] keys = new long[picked.size()];
		float[] worth = new float[keys.length];
		float[] costs = new float[keys.length];

		for (int i = 0; i < keys.length; i++) {
			Picked p = picked.get(i);
			keys[i] = shares == null ? i : p.of.key();
			worth[i] = p.worth;
			costs[i] = Math.min((p.x1 - p.x0) * (p.y1 - p.y0) * 0.25F, p.of.reach * p.of.reach / Math.max(p.x * p.x + p.y * p.y + p.z * p.z, 0.1F));
		}

		float[] parts = (shares == null ? new ShineShares() : shares).next(keys, worth, costs, most, screens, step);
		List<Picked> kept = new ArrayList<>();

		for (int i = 0; i < parts.length; i++) {
			if (parts[i] > 0.004F) {
				Picked p = picked.get(i);
				kept.add(parts[i] >= 1.0F ? p : new Picked(p.of, p.x, p.y, p.z, p.share * parts[i], p.worth, p.x0, p.y0, p.x1, p.y1));
			}
		}

		picked.clear();
		picked.addAll(kept);
	}

	/** The players' own blades. */
	private static void blades(ClientLevel level, Vec3 camera, float partial) {
		Minecraft client = Minecraft.getInstance();

		for (net.minecraft.client.player.AbstractClientPlayer player : level.players()) {
			for (net.minecraft.world.InteractionHand hand : net.minecraft.world.InteractionHand.values()) {
				com.phiro.sabercraft.client.saber.SaberHandState state = com.phiro.sabercraft.client.saber.SaberTracker.INSTANCE.state(player, hand);

				if (state == null || !state.isLit()) {
					continue;
				}

				int side = (hand == net.minecraft.world.InteractionHand.MAIN_HAND) == (player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT) ? 1 : -1;
				Vec3 at;
				double strength = 0.9;

				if (player == client.getCameraEntity() && client.options.getCameraType().isFirstPerson()) {
					Vec3 look = player.getViewVector(partial);
					Vec3 right = look.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
					at = camera.add(look.scale(0.75)).add(right.scale(0.35 * side)).add(0.0, -0.1, 0.0);
				} else {
					double yaw = Math.toRadians(Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot));
					at = player.getPosition(partial).add(-Math.sin(yaw) * 0.6 - Math.cos(yaw) * 0.4 * side, player.getBbHeight() * 0.75, Math.cos(yaw) * 0.6 - Math.sin(yaw) * 0.4 * side);
					// (Seen from outside, two who cross their blades stand in it: they keep the colours of their clothes.)
					strength = 0.5;
				}

				here(at, com.phiro.sabercraft.client.effect.SaberEffects.style(player.getItemInHand(hand)).glowColor(), 6.5, strength * state.extension(partial) * (1.0 + state.flare(partial)));
			}
		}
	}

	/** One that is seen: where in the picture its light falls. */
	private record Picked(Source of, float x, float y, float z, float share, float worth, float x0, float y0, float x1, float y1) {
	}

	private static void pick(List<Picked> picked, Source one, float x, float y, float z, float share) {
		// (The last of its reach is too dim to be seen.)
		float r = one.reach * 0.88F;
		float far = Mth.sqrt(x * x + y * y + z * z);
		float x0 = -1.0F;
		float y0 = -1.0F;
		float x1 = 1.0F;
		float y1 = 1.0F;

		if (far > r + 0.3F) {
			x0 = 2.0F;
			y0 = 2.0F;
			x1 = -2.0F;
			y1 = -2.0F;
			Vector4f p = new Vector4f();
			boolean behind = false;
			boolean before = false;

			for (int i = 0; i < 8; i++) {
				p.set(x + ((i & 1) == 0 ? -r : r), y + ((i & 2) == 0 ? -r : r), z + ((i & 4) == 0 ? -r : r), 1.0F).mul(TO);

				if (p.w <= 0.05F) {
					behind = true;
					continue;
				}

				before = true;
				x0 = Math.min(x0, p.x / p.w);
				x1 = Math.max(x1, p.x / p.w);
				y0 = Math.min(y0, p.y / p.w);
				y1 = Math.max(y1, p.y / p.w);
			}

			if (!before) {
				return;
			}

			if (behind) {
				x0 = -1.0F;
				y0 = -1.0F;
				x1 = 1.0F;
				y1 = 1.0F;
			}
		}

		x0 = Math.max(-1.0F, x0);
		y0 = Math.max(-1.0F, y0);
		x1 = Math.min(1.0F, x1);
		y1 = Math.min(1.0F, y1);

		if (x0 >= x1 || y0 >= y1) {
			return;
		}

		// (Far away it fades out instead of going out.)
		float fade = Mth.clamp((44.0F - far) / 10.0F, 0.0F, 1.0F) * share;

		if (fade > 0.01F) {
			picked.add(new Picked(one, x, y, z, fade, one.strength * fade * (x1 - x0) * (y1 - y0) / (1.0F + far * 0.12F), x0, y0, x1, y1));
		}
	}

	private static void paint(RenderTarget target, List<Picked> picked, int count, float seconds) {
		GpuTexture colour = target.getColorTexture();
		GpuTextureView view = target.getColorTextureView();
		GpuTextureView depth = target.getDepthTextureView();

		if (colour == null || view == null || depth == null) {
			return;
		}

		if (copy == null || copy.getWidth(0) != target.width || copy.getHeight(0) != target.height || copy.getFormat() != colour.getFormat()) {
			if (copyView != null) {
				copyView.close();
				copy.close();
			}

			copy = RenderSystem.getDevice().createTexture("SaberCraft lamps", GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, colour.getFormat(), target.width, target.height, 1, 1);
			copyView = RenderSystem.getDevice().createTextureView(copy);
		}

		if (numbers == null) {
			numbers = new MappableRingBuffer(() -> "SaberCraft lamps", GpuBuffer.USAGE_MAP_WRITE | GpuBuffer.USAGE_UNIFORM, BYTES);
		}

		boolean zero = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
		Matrix4f back = new Matrix4f(TO).invert();

		try (GpuBufferSlice.MappedView map = numbers.currentBuffer().map(false, true)) {
			ByteBuffer out = map.data();
			TO.get(0, out);
			back.get(64, out);
			out.position(128);
			put(out, zero ? 1.0F : 2.0F, zero ? 0.0F : -1.0F, 1.0F / target.width, 1.0F / target.height);
			// (Always as many steps towards the lamp: with fewer of them all shadows would jump.)
			put(out, 0.2F, seconds, takes, 7.0F);

			for (int i = 0; i < MOST; i++) {
				Picked p = i < count ? picked.get(i) : null;
				put(out, p == null ? 0.0F : p.x0 * 0.5F + 0.5F, p == null ? 0.0F : p.y0 * 0.5F + 0.5F, p == null ? 0.0F : p.x1 * 0.5F + 0.5F, p == null ? 0.0F : p.y1 * 0.5F + 0.5F);
			}

			for (int i = 0; i < MOST; i++) {
				Picked p = i < count ? picked.get(i) : null;
				put(out, p == null ? 0.0F : p.x, p == null ? 0.0F : p.y, p == null ? 0.0F : p.z, p == null ? 0.01F : p.of.reach);
			}

			for (int i = 0; i < MOST; i++) {
				Picked p = i < count ? picked.get(i) : null;
				int c = p == null ? 0 : p.of.colour;
				put(out, (c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F, p == null ? 0.0F : p.of.strength * p.share);
			}
		}

		RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(colour, copy, 0, 0, 0, 0, 0, target.width, target.height);

		try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "SaberCraft lamps", view, Optional.empty())) {
			pass.setPipeline(pipeline);
			RenderSystem.bindDefaultUniforms(pass);
			pass.setUniform("Shine", numbers.currentBuffer());
			pass.bindTexture("DepthSampler", depth, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
			pass.bindTexture("SceneSampler", copyView, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
			pass.draw(6 * count, 1, 0, 0);
		}

		numbers.rotate();
	}

	private static void put(ByteBuffer out, float a, float b, float c, float d) {
		out.putFloat(a).putFloat(b).putFloat(c).putFloat(d);
	}

	/** For the tests: how many lamps the last picture was painted with. */
	public static int drawnForTest() {
		return drawn;
	}
}
