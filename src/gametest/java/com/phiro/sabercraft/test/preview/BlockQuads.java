package com.phiro.sabercraft.test.preview;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import javax.imageio.ImageIO;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Development tool (Phase 34, not part of the mod): the quads and textures of block states, read
 * from Minecraft's own model files and the mod's planet textures, for {@link PlanetPreview}.
 */
final class BlockQuads {
	/** A picture, as numbers. */
	record Texture(String name, int w, int h, int[] argb, boolean translucent) {
	}

	/** A quad of a block (or prop): corners in blocks, UVs in shares of its texture. */
	static final class Quad {
		final float[] xyz = new float[12];
		final float[] uv = new float[8];
		Texture texture;
		@Nullable Direction cull;
		Direction face = Direction.UP;
		int tint = -1;
		boolean bright;
		boolean shade = true;
	}

	private final List<Path> packs;
	private final ZipFile vanilla;
	private final Map<String, Texture> textures = new ConcurrentHashMap<>();
	private final Map<String, JsonObject> models = new HashMap<>();
	private final Map<BlockState, List<List<Quad>>> states = new ConcurrentHashMap<>();

	BlockQuads(Path clientJar, List<Path> packs) throws IOException {
		this.vanilla = new ZipFile(clientJar.toFile());
		this.packs = packs;
	}

	private @Nullable InputStream open(String path) throws IOException {
		for (Path pack : this.packs) {
			Path file = pack.resolve(path);

			if (Files.exists(file)) {
				return Files.newInputStream(file);
			}
		}

		ZipEntry entry = this.vanilla.getEntry(path);
		return entry == null ? null : this.vanilla.getInputStream(entry);
	}

	private @Nullable JsonObject json(String path) {
		try (InputStream in = this.open(path)) {
			return in == null ? null : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
		} catch (IOException e) {
			throw new IllegalStateException(path, e);
		}
	}

	private static String[] id(String id) {
		int colon = id.indexOf(':');
		return colon < 0 ? new String[] {"minecraft", id} : new String[] {id.substring(0, colon), id.substring(colon + 1)};
	}

	Texture texture(String id) {
		return this.textures.computeIfAbsent(id, key -> {
			String[] parts = id(key);

			try (InputStream in = this.open("assets/" + parts[0] + "/textures/" + parts[1] + ".png")) {
				if (in == null) {
					System.err.println("No texture " + key);
					return new Texture(key, 1, 1, new int[] {0xFFFF00FF}, false);
				}

				return texture(key, ImageIO.read(in), !parts[1].startsWith("interior"));
			} catch (IOException e) {
				throw new IllegalStateException(key, e);
			}
		});
	}

	static Texture texture(String name, BufferedImage image, boolean firstFrame) {
		int w = image.getWidth();
		int h = firstFrame ? Math.min(image.getHeight(), w) : image.getHeight();
		int[] argb = new int[w * h];
		image.getRGB(0, 0, w, h, argb, 0, w);
		boolean translucent = false;

		for (int c : argb) {
			int a = c >>> 24;

			if (a > 20 && a < 235) {
				translucent = true;
				break;
			}
		}

		return new Texture(name, w, h, argb, translucent);
	}

	// --- Models ------------------------------------------------------------------------------------

	private JsonObject model(String id) {
		JsonObject known = this.models.get(id);

		if (known != null) {
			return known;
		}

		String[] parts = id(id);
		JsonObject own = this.json("assets/" + parts[0] + "/models/" + parts[1] + ".json");

		if (own == null) {
			own = new JsonObject();
		}

		JsonObject out = new JsonObject();

		if (own.has("parent") && !own.get("parent").getAsString().startsWith("builtin")) {
			JsonObject parent = this.model(own.get("parent").getAsString());
			out = parent.deepCopy();
		}

		for (Map.Entry<String, JsonElement> entry : own.entrySet()) {
			if (entry.getKey().equals("textures")) {
				JsonObject merged = out.has("textures") ? out.getAsJsonObject("textures") : new JsonObject();

				for (Map.Entry<String, JsonElement> texture : entry.getValue().getAsJsonObject().entrySet()) {
					merged.add(texture.getKey(), texture.getValue());
				}

				out.add("textures", merged);
			} else {
				out.add(entry.getKey(), entry.getValue());
			}
		}

		this.models.put(id, out);
		return out;
	}

	private static String textureId(JsonObject textures, String name) {
		String at = name;

		for (int i = 0; i < 20 && at.startsWith("#"); i++) {
			JsonElement next = textures.get(at.substring(1));

			if (next == null) {
				return "minecraft:missing";
			}

			at = next.isJsonObject() ? next.getAsJsonObject().get("sprite").getAsString() : next.getAsString();
		}

		if (!at.startsWith("#") && textures.has(at)) {
			return textureId(textures, "#" + at);
		}

		return at;
	}

	private static float[] vec(JsonArray a) {
		return new float[] {a.get(0).getAsFloat() / 16.0F, a.get(1).getAsFloat() / 16.0F, a.get(2).getAsFloat() / 16.0F};
	}

	/** Corners of a face as Minecraft orders them (first: top left as seen from outside). */
	private static float[] corners(Direction d, float[] a, float[] b) {
		return switch (d) {
			case DOWN -> new float[] {a[0], a[1], b[2], a[0], a[1], a[2], b[0], a[1], a[2], b[0], a[1], b[2]};
			case UP -> new float[] {a[0], b[1], a[2], a[0], b[1], b[2], b[0], b[1], b[2], b[0], b[1], a[2]};
			case NORTH -> new float[] {b[0], b[1], a[2], b[0], a[1], a[2], a[0], a[1], a[2], a[0], b[1], a[2]};
			case SOUTH -> new float[] {a[0], b[1], b[2], a[0], a[1], b[2], b[0], a[1], b[2], b[0], b[1], b[2]};
			case WEST -> new float[] {a[0], b[1], a[2], a[0], a[1], a[2], a[0], a[1], b[2], a[0], b[1], b[2]};
			case EAST -> new float[] {b[0], b[1], b[2], b[0], a[1], b[2], b[0], a[1], a[2], b[0], b[1], a[2]};
		};
	}

	private static float[] defaultUv(Direction d, float[] a, float[] b) {
		return switch (d) {
			case DOWN -> new float[] {a[0], 1 - b[2], b[0], 1 - a[2]};
			case UP -> new float[] {a[0], a[2], b[0], b[2]};
			case NORTH -> new float[] {1 - b[0], 1 - b[1], 1 - a[0], 1 - a[1]};
			case SOUTH -> new float[] {a[0], 1 - b[1], b[0], 1 - a[1]};
			case WEST -> new float[] {a[2], 1 - b[1], b[2], 1 - a[1]};
			case EAST -> new float[] {1 - b[2], 1 - b[1], 1 - a[2], 1 - a[1]};
		};
	}

	private static void rotate(float[] p, int o, int axis, double degrees, float cx, float cy, float cz, boolean rescale) {
		double a = Math.toRadians(degrees);
		double c = Math.cos(a);
		double s = Math.sin(a);
		double x = p[o] - cx;
		double y = p[o + 1] - cy;
		double z = p[o + 2] - cz;
		double k = rescale ? 1.0 / Math.max(Math.abs(c), 1.0E-3) : 1.0;

		switch (axis) {
			case 0 -> {
				double ny = (y * c - z * s) * k;
				z = (y * s + z * c) * k;
				y = ny;
			}
			case 1 -> {
				double nx = (x * c + z * s) * k;
				z = (-x * s + z * c) * k;
				x = nx;
			}
			default -> {
				double nx = (x * c - y * s) * k;
				y = (x * s + y * c) * k;
				x = nx;
			}
		}

		p[o] = (float) (x + cx);
		p[o + 1] = (float) (y + cy);
		p[o + 2] = (float) (z + cz);
	}

	private static Direction turn(Direction d, int rx, int ry) {
		float[] v = {d.getStepX(), d.getStepY(), d.getStepZ()};
		rotate(v, 0, 0, -rx, 0, 0, 0, false);
		rotate(v, 0, 1, -ry, 0, 0, 0, false);
		return Direction.getApproximateNearest(v[0], v[1], v[2]);
	}

	private void bake(String modelId, int rx, int ry, boolean uvlock, Map<String, String> swap, List<Quad> out) {
		JsonObject model = this.model(modelId);

		if (!model.has("elements")) {
			return;
		}

		JsonObject textures = model.has("textures") ? model.getAsJsonObject("textures") : new JsonObject();

		for (JsonElement e : model.getAsJsonArray("elements")) {
			JsonObject element = e.getAsJsonObject();
			float[] a = vec(element.getAsJsonArray("from"));
			float[] b = vec(element.getAsJsonArray("to"));
			boolean shade = !element.has("shade") || element.get("shade").getAsBoolean();
			boolean bright = element.has("light_emission") && element.get("light_emission").getAsInt() > 7;

			for (Map.Entry<String, JsonElement> f : element.getAsJsonObject("faces").entrySet()) {
				Direction d = Direction.byName(f.getKey());
				JsonObject face = f.getValue().getAsJsonObject();
				Quad quad = new Quad();
				System.arraycopy(corners(d, a, b), 0, quad.xyz, 0, 12);
				float[] uv;

				if (face.has("uv")) {
					JsonArray u = face.getAsJsonArray("uv");
					uv = new float[] {u.get(0).getAsFloat() / 16, u.get(1).getAsFloat() / 16, u.get(2).getAsFloat() / 16, u.get(3).getAsFloat() / 16};
				} else {
					uv = defaultUv(d, a, b);
				}

				int turns = face.has("rotation") ? face.get("rotation").getAsInt() / 90 : 0;
				float[] full = {uv[0], uv[1], uv[0], uv[3], uv[2], uv[3], uv[2], uv[1]};

				for (int i = 0; i < 4; i++) {
					int from = (i + turns) % 4;
					quad.uv[i * 2] = full[from * 2];
					quad.uv[i * 2 + 1] = full[from * 2 + 1];
				}

				if (element.has("rotation")) {
					JsonObject r = element.getAsJsonObject("rotation");
					float[] o = r.has("origin") ? vec(r.getAsJsonArray("origin")) : new float[] {0.5F, 0.5F, 0.5F};
					boolean rescale = r.has("rescale") && r.get("rescale").getAsBoolean();

					for (int i = 0; i < 4; i++) {
						if (r.has("axis")) {
							rotate(quad.xyz, i * 3, "xyz".indexOf(r.get("axis").getAsString()), r.get("angle").getAsDouble(), o[0], o[1], o[2], rescale);
						} else {
							for (int axis = 0; axis < 3; axis++) {
								String key = "xyz".substring(axis, axis + 1);

								if (r.has(key)) {
									rotate(quad.xyz, i * 3, axis, r.get(key).getAsDouble(), o[0], o[1], o[2], rescale);
								}
							}
						}
					}
				}

				for (int i = 0; i < 4; i++) {
					rotate(quad.xyz, i * 3, 0, -rx, 0.5F, 0.5F, 0.5F, false);
					rotate(quad.xyz, i * 3, 1, -ry, 0.5F, 0.5F, 0.5F, false);
				}

				quad.face = turn(d, rx, ry);

				if (uvlock && (rx != 0 || ry != 0)) {
					for (int i = 0; i < 4; i++) {
						float x = quad.xyz[i * 3];
						float y = quad.xyz[i * 3 + 1];
						float z = quad.xyz[i * 3 + 2];
						quad.uv[i * 2] = switch (quad.face) {
							case UP, DOWN, SOUTH -> x;
							case NORTH -> 1 - x;
							case WEST -> z;
							case EAST -> 1 - z;
						};
						quad.uv[i * 2 + 1] = switch (quad.face) {
							case UP -> z;
							case DOWN -> 1 - z;
							default -> 1 - y;
						};
					}
				}

				String texture = textureId(textures, face.get("texture").getAsString());
				String plain = id(texture)[1];

				if (plain.startsWith("block/") && swap.containsKey(plain.substring(6))) {
					texture = "sabercraft:block/osmara/" + swap.get(plain.substring(6));
				}

				quad.texture = this.texture(texture);
				quad.cull = face.has("cullface") ? turn(Direction.byName(face.get("cullface").getAsString()), rx, ry) : null;
				quad.tint = face.has("tintindex") ? face.get("tintindex").getAsInt() : -1;
				quad.shade = shade;
				quad.bright = bright;
				out.add(quad);
			}
		}
	}

	private static boolean matches(BlockState state, String key, String value) {
		for (Property<?> property : state.getProperties()) {
			if (property.getName().equals(key)) {
				String now = name(state, property);

				for (String one : value.split("\\|")) {
					if (one.equals(now)) {
						return true;
					}
				}

				return false;
			}
		}

		return false;
	}

	private static <T extends Comparable<T>> String name(BlockState state, Property<T> property) {
		return property.getName(state.getValue(property));
	}

	private static boolean when(BlockState state, JsonObject when) {
		if (when.has("OR")) {
			for (JsonElement e : when.getAsJsonArray("OR")) {
				if (when(state, e.getAsJsonObject())) {
					return true;
				}
			}

			return false;
		}

		if (when.has("AND")) {
			for (JsonElement e : when.getAsJsonArray("AND")) {
				if (!when(state, e.getAsJsonObject())) {
					return false;
				}
			}

			return true;
		}

		for (Map.Entry<String, JsonElement> entry : when.entrySet()) {
			if (!matches(state, entry.getKey(), entry.getValue().getAsString())) {
				return false;
			}
		}

		return true;
	}

	private void add(JsonElement choice, Map<String, String> swap, List<List<Quad>> out) {
		JsonArray list = new JsonArray();

		if (choice.isJsonArray()) {
			list = choice.getAsJsonArray();
		} else {
			list.add(choice);
		}

		int n = Math.max(out.size(), list.size());
		List<List<Quad>> next = new ArrayList<>();

		for (int i = 0; i < n; i++) {
			JsonObject one = list.get(i % list.size()).getAsJsonObject();
			List<Quad> quads = new ArrayList<>(out.isEmpty() ? List.of() : out.get(i % out.size()));
			this.bake(one.get("model").getAsString(), one.has("x") ? one.get("x").getAsInt() : 0, one.has("y") ? one.get("y").getAsInt() : 0,
					one.has("uvlock") && one.get("uvlock").getAsBoolean(), swap, quads);
			next.add(quads);
		}

		out.clear();
		out.addAll(next);
	}

	/** The quads of a state: one list per random variant. */
	List<List<Quad>> of(BlockState state) {
		return this.states.computeIfAbsent(state, key -> {
			synchronized (this) {
				return this.bake(key);
			}
		});
	}

	/** Which of the lists of {@link #of} a cell shows. */
	static int pick(BlockState state, int count, int x, int y, int z) {
		OsmaraBlocks.Cube cube = OsmaraBlocks.cubeOf(state);

		if (cube != null) {
			return OsmaraBlocks.picture(cube.name(), count, x, y, z);
		}

		String several = several(OsmaraBlocks.familyOf(state.getBlock()));
		return several != null ? Math.min(count - 1, OsmaraBlocks.picture(several, OsmaraBlocks.pictures(several), state, x, y, z)) : (int) (com.phiro.sabercraft.planet.Noise.hash(x, y, z, 5) * count);
	}

	/** The texture of a family there are several pictures of, or null. */
	private static @Nullable String several(OsmaraBlocks.@Nullable Family family) {
		return family == null ? null : family.textures.values().stream().filter(own -> OsmaraBlocks.pictures(own) > 1).findFirst().orElse(null);
	}

	private List<List<Quad>> bake(BlockState state) {
		OsmaraBlocks.Cube cube = OsmaraBlocks.cubeOf(state);
		List<List<Quad>> out = new ArrayList<>();

		if (cube != null) {
			for (int v = 0; v < cube.variants(); v++) {
				String name = "sabercraft:block/osmara/" + cube.name() + (cube.variants() > 1 ? "_" + (v + 1) : "");
				out.add(this.cube(this.texture(name), cube.top() ? this.texture("sabercraft:block/osmara/" + cube.name() + "_top") : this.texture(name),
						cube.glow() ? this.texture(name + "_glow") : null));
			}

			return out;
		}

		if (OsmaraBlocks.anchor(state) || state.isAir()) {
			out.add(List.of());
			return out;
		}

		OsmaraBlocks.Family family = OsmaraBlocks.familyOf(state.getBlock());
		String several = several(family);

		if (several != null) {
			for (int v = 1; v <= OsmaraBlocks.pictures(several); v++) {
				Map<String, String> one = new HashMap<>(family.textures);
				String now = several + "_" + v;
				one.replaceAll((vanilla, own) -> own.equals(several) ? now : own);
				out.add(this.bake(state, one).getFirst());
			}

			return out;
		}

		return this.bake(state, family == null ? Map.of() : family.textures);
	}

	private List<List<Quad>> bake(BlockState state, Map<String, String> swap) {
		List<List<Quad>> out = new ArrayList<>();
		String[] block = id(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
		JsonObject json = this.json("assets/" + block[0] + "/blockstates/" + block[1] + ".json");

		if (json == null) {
			out.add(List.of());
			return out;
		}

		if (json.has("variants")) {
			for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("variants").entrySet()) {
				boolean ok = true;

				for (String part : entry.getKey().split(",")) {
					int eq = part.indexOf('=');

					if (eq > 0 && !matches(state, part.substring(0, eq), part.substring(eq + 1))) {
						ok = false;
						break;
					}
				}

				if (ok) {
					this.add(entry.getValue(), swap, out);
					break;
				}
			}
		} else if (json.has("multipart")) {
			for (JsonElement e : json.getAsJsonArray("multipart")) {
				JsonObject part = e.getAsJsonObject();

				if (!part.has("when") || when(state, part.getAsJsonObject("when"))) {
					this.add(part.get("apply"), swap, out);
				}
			}
		}

		if (out.isEmpty()) {
			out.add(List.of());
		}

		return out;
	}

	/** A thin layer over a cube, in the cube's own texture (see {@code OsmaraBlocks.layer}). */
	List<Quad> layer(OsmaraBlocks.Cube cube, float height) {
		String name = "sabercraft:block/osmara/" + cube.name();
		Texture t = this.texture(cube.top() ? name + "_top" : cube.variants() > 1 ? name + "_1" : name);
		List<Quad> out = new ArrayList<>();

		for (Direction d : Direction.values()) {
			if (d == Direction.DOWN) {
				continue;
			}

			Quad quad = face(d, t, false);

			for (int i = 0; i < 4; i++) {
				quad.xyz[i * 3 + 1] *= height;
			}

			if (d == Direction.UP) {
				quad.cull = null;
			} else {
				for (int i = 0; i < 4; i++) {
					quad.uv[i * 2 + 1] *= height;
				}

				quad.shade = false;
			}

			out.add(quad);
		}

		return out;
	}

	private List<Quad> cube(Texture side, Texture top, @Nullable Texture glow) {
		List<Quad> out = new ArrayList<>();

		for (Direction d : Direction.values()) {
			Texture t = d.getAxis() == Direction.Axis.Y ? top : side;
			out.add(face(d, t, false));

			if (glow != null && (top == side || d.getAxis() != Direction.Axis.Y)) {
				out.add(face(d, glow, true));
			}
		}

		return out;
	}

	private static Quad face(Direction d, Texture texture, boolean bright) {
		// (What glows lies a hair before the picture below it, or it would never be seen.)
		float out = bright ? 0.004F : 0.0F;
		float[] a = {-out, -out, -out};
		float[] b = {1 + out, 1 + out, 1 + out};
		Quad quad = new Quad();
		System.arraycopy(corners(d, a, b), 0, quad.xyz, 0, 12);
		float[] uv = defaultUv(d, new float[] {0, 0, 0}, new float[] {1, 1, 1});
		System.arraycopy(new float[] {uv[0], uv[1], uv[0], uv[3], uv[2], uv[3], uv[2], uv[1]}, 0, quad.uv, 0, 8);
		quad.texture = texture;
		quad.cull = d;
		quad.face = d;
		quad.bright = bright;
		return quad;
	}
}
