package com.phiro.sabercraft.test.preview;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import javax.imageio.ImageIO;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.voyage.figure.Figures;
import com.phiro.sabercraft.client.voyage.OfflineActor;
import com.phiro.sabercraft.voyage.Actor;

/**
 * Development tool, Phase 34: actors drawn without the game, one or many, as a still or as a strip
 * of frames. One line describes one actor:
 *
 * <pre>
 * look,act,held,pose,age,speed[,yaw] [key=value ...]
 * docker:3,talk,mug,STAND,2.0,0       two seconds into talking
 * kestrel,,,STAND,0-1.2/8,1.6,60      eight frames of a walk of 1.6 blocks a second, seen from the side
 * </pre>
 *
 * Keys: {@code from=SIT} (the pose before), {@code before=act}, {@code react=3:90} (a hit from the
 * right as the act begins), {@code spin=120} (degrees a second), {@code head=40}, {@code look=-20},
 * {@code detail=1}, {@code view=30:10:1:0.9} (camera round it, down, how near,
 * at which share of its height), {@code progress=},
 * {@code state=}, {@code enemy=1}, {@code label=...}, {@code wind=14} (a wind-up of so many ticks:
 * its progress runs), {@code table=0.77} (so high something stands before them and all after them), {@code hour=23} (the sky behind it), {@code dim=0.3} (how much of the light is left).
 */
final class ActorSheet {
	/** One picture. */
	private static final class Cell {
		final List<float[]> xyz = new ArrayList<>();
		final List<float[]> uv = new ArrayList<>();
		final List<int[]> look = new ArrayList<>();
		String label = "";
		float ground;
		float yaw;
		float down;
		float near;
		float middle;
		float size;
		double hour = 13.0;
		float dim = 1.0F;
	}

	private ActorSheet() {
	}

	/** Reads a file of lines (# are remarks). */
	static List<String> lines(String file) throws Exception {
		List<String> out = new ArrayList<>();

		for (String line : Files.readAllLines(Path.of(file))) {
			if (!line.isBlank() && !line.startsWith("#")) {
				out.add(line.strip());
			}
		}

		return out;
	}

	static void draw(List<String> specs, String out, int cellW, int cellH, int columns, BlockQuads quads, BlockQuads.Texture atlas) throws Exception {
		List<Cell> cells = new ArrayList<>();

		for (String spec : specs) {
			cells.addAll(cells(spec, atlas));
		}

		int across = columns > 0 ? columns : cells.size() <= 8 ? cells.size() : (int) Math.ceil(Math.sqrt(cells.size() * 1.9));
		int rows = (cells.size() + across - 1) / across;
		BufferedImage image = new BufferedImage(across * cellW, rows * cellH, BufferedImage.TYPE_INT_RGB);
		BlockQuads.Texture floor = quads.texture("minecraft:block/light_gray_concrete");
		int[][] pixels = new int[cells.size()][];
		IntStream.range(0, cells.size()).parallel().forEach(i -> pixels[i] = render(cells.get(i), cellW, cellH, floor, atlas));
		Graphics2D g = image.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, Math.max(10, cellH / 26)));

		for (int i = 0; i < cells.size(); i++) {
			int x = i % across * cellW;
			int y = i / across * cellH;
			image.setRGB(x, y, cellW, cellH, pixels[i], 0, cellW);
			g.setColor(new Color(20, 26, 32, 190));
			g.fillRect(x, y + cellH - g.getFontMetrics().getHeight(), cellW, g.getFontMetrics().getHeight());
			g.setColor(Color.WHITE);
			g.drawString(cells.get(i).label, x + 3, y + cellH - 4);
			g.setColor(new Color(20, 26, 32));
			g.drawRect(x, y, cellW, cellH);
		}

		g.dispose();
		new File(out).getAbsoluteFile().getParentFile().mkdirs();
		ImageIO.write(image, "png", new File(out));
	}

	private static List<Cell> cells(String spec, BlockQuads.Texture atlas) {
		String[] words = spec.split("\\s+");
		String[] f = words[0].split(",", -1);
		String look = f[0];
		String act = f.length > 1 ? f[1] : "";
		String held = f.length > 2 ? f[2] : "";
		String pose = f.length > 3 && !f[3].isEmpty() ? f[3] : "";
		String age = f.length > 4 && !f[4].isEmpty() ? f[4] : "2.0";
		float speed = f.length > 5 && !f[5].isEmpty() ? Float.parseFloat(f[5]) : 0.0F;
		float yaw = f.length > 6 && !f[6].isEmpty() ? Float.parseFloat(f[6]) : 28.0F;
		float down = 8.0F;
		float near = 1.0F;
		float aim = 0.5F;
		String from = "";
		String before = "";
		String label = null;
		int detail = 2;
		OfflineActor actor = new OfflineActor(look, 7, 100.0F);
		String usual = actor.held;
		int react = 0;
		float reactYaw = 0.0F;
		float spin = 0.0F;
		float wind = 0.0F;
		double hour = 13.0;
		float dim = 1.0F;

		for (int i = 1; i < words.length; i++) {
			int eq = words[i].indexOf('=');
			String value = words[i].substring(eq + 1);

			switch (words[i].substring(0, eq)) {
				case "from" -> from = value;
				case "before" -> before = value;
				case "react" -> {
					String[] r = value.split(":");
					react = Integer.parseInt(r[0]);
					reactYaw = r.length > 1 ? Float.parseFloat(r[1]) : 0.0F;
				}
				case "spin" -> spin = Float.parseFloat(value);
				case "head" -> actor.head = Float.parseFloat(value);
				case "look" -> actor.headPitch = Float.parseFloat(value);
				case "detail" -> detail = Integer.parseInt(value);
				case "view" -> {
					String[] v = value.split(":");
					yaw = Float.parseFloat(v[0]);
					down = v.length > 1 ? Float.parseFloat(v[1]) : down;
					near = v.length > 2 ? Float.parseFloat(v[2]) : near;
					aim = v.length > 3 ? Float.parseFloat(v[3]) : aim;
				}
				case "progress" -> actor.progress = Float.parseFloat(value);
				case "state" -> actor.state = Integer.parseInt(value);
				case "enemy" -> actor.flags = 2;
				case "wind" -> wind = Float.parseFloat(value);
				case "hour" -> hour = Double.parseDouble(value);
				case "dim" -> dim = Float.parseFloat(value);
				case "table" -> com.phiro.sabercraft.client.voyage.figure.Figures.testTable = Float.parseFloat(value);
				case "label" -> label = value.replace('_', ' ');
				default -> throw new IllegalArgumentException(words[i]);
			}
		}

		Actor.Pose goal = pose.isEmpty() ? actor.pose : Actor.Pose.valueOf(pose);
		float[] ages = ages(age);
		// First as it was before, for a while, so that nothing starts out of nowhere.
		actor.pose = from.isEmpty() ? goal : Actor.Pose.valueOf(from);
		actor.act = before;
		actor.held = held.isEmpty() ? usual : held;
		actor.speed = speed;

		for (int i = 0; i < 60; i++) {
			actor.frame(1.0F / 40.0F);
			actor.draw(new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
			}), 0, Vec3.ZERO);
		}

		actor.pose = goal;
		actor.act = act;
		actor.actAge = 0.0F;
		actor.spin = spin;

		if (react != 0) {
			actor.react = react;
			actor.reactYaw = reactYaw;
			actor.reactAge = 0.0F;
		}

		List<Cell> cells = new ArrayList<>();
		float at = 0.0F;
		float start = actor.ground();

		for (float goalAge : ages) {
			while (at < goalAge - 1.0E-4F) {
				float step = Math.min(1.0F / 40.0F, goalAge - at);

				if (wind > 0.0F) {
					actor.progress = Math.min(1.0F, (at + step) * 20.0F / wind);
				}

				actor.frame(step);
				at += step;
				actor.draw(new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
				}), 0, Vec3.ZERO);
			}

			Cell cell = new Cell();
			cell.yaw = yaw;
			cell.hour = hour;
			cell.dim = dim;
			cell.down = down;
			cell.near = near;
			cell.size = Math.max(1.0F, actor.height());
			cell.middle = cell.size * aim;
			cell.ground = actor.ground() - start;
			cell.label = label != null && ages.length == 1 ? label : label != null ? label + String.format(Locale.ROOT, " %.2f", goalAge) : ages.length > 1
					? String.format(Locale.ROOT, "%s %s %.2f", look, act.isEmpty() ? goal.name().toLowerCase(Locale.ROOT) : act, goalAge)
					: (look + " " + act + (held.isEmpty() ? "" : " " + held) + (goal == Actor.Pose.STAND ? "" : " " + goal)).strip();
			double[] eye = eye(cell);
			actor.draw(new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
				float[] xyz = new float[12];
				float[] uv = new float[8];
				int[] sum = new int[4];

				for (int i = 0; i < 4; i++) {
					xyz[i * 3] = p[i * 5];
					xyz[i * 3 + 1] = p[i * 5 + 1];
					xyz[i * 3 + 2] = p[i * 5 + 2];
					uv[i * 2] = p[i * 5 + 3];
					uv[i * 2 + 1] = p[i * 5 + 4];

					for (int k = 0; k < 4; k++) {
						sum[k] += colours[i] >>> k * 8 & 255;
					}
				}

				int tint = sum[3] / 4 << 24 | sum[2] / 4 << 16 | sum[1] / 4 << 8 | sum[0] / 4;
				cell.xyz.add(xyz);
				cell.uv.add(uv);
				cell.look.add(new int[] {layer.ordinal(), tint, mode, Float.floatToRawIntBits(nx * nx * 0.6F + ny * ny * (ny > 0 ? 1.0F : 0.5F) + nz * nz * 0.8F)});
			}), detail, new Vec3(eye[0], eye[1], eye[2]));
			cells.add(cell);
		}

		return cells;
	}

	/** An actor where it stands in a view of the planet, in the light that is there. */
	static void stand(String spec, Raster raster, BlockQuads.Texture atlas, Vec3 eye, java.util.function.ToDoubleFunction<Vec3> light) {
		// (The size is the 14th value, or a last word like *0.72 behind the numbers; the 15th is the state, the 16th how far it lies on its side.)
		String[] f = (spec.contains("*") ? spec.substring(0, spec.indexOf('*')) : spec).split(",", -1);
		float size = spec.contains("*") ? Float.parseFloat(spec.substring(spec.indexOf('*') + 1)) : f.length > 13 ? Float.parseFloat(f[13]) : 1.0F;
		float[] n = new float[8];

		for (int i = 5; i < Math.min(13, f.length); i++) {
			n[i - 5] = Float.parseFloat(f[i]);
		}

		OfflineActor actor = new OfflineActor(f[0], 7, 100.0F);
		actor.state = f.length > 13 ? Integer.parseInt(f[13]) : actor.state;
		actor.held = f[2].equals("-") ? "" : f[2].isEmpty() ? actor.held : f[2];
		actor.pose = f[3].isEmpty() ? actor.pose : Actor.Pose.valueOf(f[3]);
		actor.progress = f.length > 12 ? n[7] : 0.0F;
		actor.state = f.length > 14 ? Integer.parseInt(f[14]) : actor.state;
		actor.yaw = n[3];
		actor.head = n[3] + n[5];
		actor.headPitch = n[6];
		MeshBuilder none = new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
		});

		for (int i = 0; i < 60; i++) {
			actor.frame(1.0F / 40.0F);
			actor.draw(none, 0, Vec3.ZERO);
		}

		actor.act = f[1];
		actor.actAge = 0.0F;
		com.phiro.sabercraft.client.voyage.figure.Figures.testEdge = actor.pose == Actor.Pose.SIT && SeatCheck.edge(com.phiro.sabercraft.planet.OsmaraMap.get(), new Vec3(n[0], n[1], n[2]), n[3], size);

		for (float at = 0.0F; at < Float.parseFloat(f[4].isEmpty() ? "2" : f[4]); at += 1.0F / 40.0F) {
			actor.frame(1.0F / 40.0F);
			actor.draw(none, 0, Vec3.ZERO);
		}

		actor.view.x = n[0];
		actor.view.y = n[1];
		actor.view.z = n[2];
		actor.view.pitch = n[4];
		actor.view.roll = f.length > 15 ? Float.parseFloat(f[15]) : 0.0F;
		actor.draw(new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
			float[] xyz = new float[12];
			float[] uv = new float[8];

			for (int i = 0; i < 4; i++) {
				// (Smaller or larger from the feet: a last word like *0.72 behind the numbers.)
				xyz[i * 3] = n[0] + (p[i * 5] - n[0]) * size;
				xyz[i * 3 + 1] = n[1] + (p[i * 5 + 1] - n[1]) * size;
				xyz[i * 3 + 2] = n[2] + (p[i * 5 + 2] - n[2]) * size;
				uv[i * 2] = p[i * 5 + 3];
				uv[i * 2 + 1] = p[i * 5 + 4];
			}

			boolean solid = layer == MeshBuilder.Layer.SOLID;
			float dim = (float) Math.min(1.0, light.applyAsDouble(new Vec3(p[0] + nx * 0.5, p[1] + ny * 0.5, p[2] + nz * 0.5)) + 0.02);
			float lit = mode == 1 || !solid && layer != MeshBuilder.Layer.GLASS ? 1.0F : solid ? (nx * nx * 0.6F + ny * ny * (ny > 0 ? 1.0F : 0.5F) + nz * nz * 0.8F) * dim : dim;
			float[] lights = {lit, lit, lit, lit};

			if (solid) {
				raster.quad(xyz, uv, atlas, colours[0], lights, lit == 1.0F);
			} else {
				raster.see(xyz, uv, atlas, colours[0], lights, (colours[0] >>> 24) / 255.0F, layer == MeshBuilder.Layer.LIGHT);
			}
		}), 2, eye);
	}

	/** A pen that draws straight into a picture of the planet, each face in the mean of its corners' colours. */
	static MeshBuilder flat(Raster raster, BlockQuads.Texture atlas) {
		return new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
			float[] xyz = new float[12];
			float[] uv = new float[8];
			int[] sum = new int[4];

			for (int i = 0; i < 4; i++) {
				System.arraycopy(p, i * 5, xyz, i * 3, 3);
				uv[i * 2] = p[i * 5 + 3];
				uv[i * 2 + 1] = p[i * 5 + 4];

				for (int k = 0; k < 4; k++) {
					sum[k] += colours[i] >>> k * 8 & 255;
				}
			}

			int colour = sum[2] / 4 << 16 | sum[1] / 4 << 8 | sum[0] / 4;
			raster.see(xyz, uv, atlas, colour, new float[] {1.0F, 1.0F, 1.0F, 1.0F}, sum[3] / 4 / 255.0F, layer == MeshBuilder.Layer.LIGHT);
		});
	}

	/** How somebody sits: how far before them their shins come down (what a seat must not reach), and how far their back is behind them. */
	static void sits(String look) {
		OfflineActor actor = new OfflineActor(look, 7, 100.0F);
		actor.pose = Actor.Pose.SIT;
		actor.act = "";
		actor.held = "";
		MeshBuilder none = new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
		});

		for (int i = 0; i < 80; i++) {
			actor.frame(1.0F / 40.0F);
			actor.draw(none, 0, Vec3.ZERO);
		}

		float[] legs = {9.0F, -9.0F, 9.0F};
		float[] back = {9.0F, 0.0F};
		actor.view.x = actor.view.y = actor.view.z = 0.0;
		actor.view.yaw = 0.0F;
		actor.draw(new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
			for (int i = 0; i < 4; i++) {
				for (int k = 0; k <= 8; k++) {
					int n = (i + 1) % 4 * 5;
					float y = Mth.lerp(k / 8.0F, p[i * 5 + 1], p[n + 1]);
					float z = Mth.lerp(k / 8.0F, p[i * 5 + 2], p[n + 2]);

					if (y < 0.40F) {
						legs[0] = Math.min(legs[0], z);
						legs[1] = Math.max(legs[1], z);
						legs[2] = Math.min(legs[2], y);
					} else if (y < 1.0F) {
						back[0] = Math.min(back[0], z);
					}

					back[1] = Math.max(back[1], y);
				}
			}
		}), 2, new Vec3(0, 1, 3));
		System.out.printf(Locale.ROOT, "SITS %-12s legs %.2f..%.2f lowest %.2f back %.2f top %.2f scale %.2f%n", look, legs[0], legs[1], legs[2], back[0], back[1], actor.view.def.scale());
	}

	private static float[] ages(String age) {
		int dash = age.indexOf('-');

		if (dash <= 0) {
			return new float[] {Float.parseFloat(age)};
		}

		int slash = age.indexOf('/');
		float a = Float.parseFloat(age.substring(0, dash));
		float b = Float.parseFloat(age.substring(dash + 1, slash));
		int n = Integer.parseInt(age.substring(slash + 1));
		float[] out = new float[n];

		for (int i = 0; i < n; i++) {
			out[i] = a + (b - a) * i / Math.max(1, n - 1);
		}

		return out;
	}

	private static final double FOV = 32.0;

	/** The camera: {@code yaw} degrees to the figure's right of straight before it. */
	private static double[] eye(Cell cell) {
		double back = (cell.size * 0.72 / Math.tan(Math.toRadians(FOV / 2.0)) + 0.3) / cell.near;
		double a = Math.toRadians(cell.yaw);
		double p = Math.toRadians(cell.down);
		return new double[] {-Math.sin(a) * Math.cos(p) * back, cell.middle + Math.sin(p) * back, Math.cos(a) * Math.cos(p) * back};
	}

	private static int[] render(Cell cell, int w, int h, BlockQuads.Texture floor, BlockQuads.Texture atlas) {
		double[] e = eye(cell);
		// (The figure looks to +z; the camera looks back at it.)
		Raster raster = new Raster(w, h, new Vec3(e[0], e[1], e[2]), 180.0 + cell.yaw, cell.down, FOV, new Sky(cell.hour, -1.0, false));
		// (Tiles of half a block, for what is large of blocks, for the largest of four.)
		float s = cell.size < 4.0F ? 0.5F : cell.size < 12.0F ? 1.0F : 4.0F;
		float shift = cell.ground - Mth.floor(cell.ground / (4.0F * s)) * 4.0F * s;

		for (int x = -5; x < 5; x++) {
			for (int z = -6; z < 6; z++) {
				float fx = x * s;
				float fz = z * s - shift + 2.0F * s;
				float shade = ((x + z & 1) == 0 ? 0.46F : 0.56F) * cell.dim;
				raster.quad(new float[] {fx, 0, fz, fx, 0, fz + s, fx + s, 0, fz + s, fx + s, 0, fz}, new float[] {0, 0, 0, 1, 1, 1, 1, 0}, floor, 0xFFFFFF,
						new float[] {shade, shade, shade, shade}, false);
			}
		}

		for (int i = 0; i < cell.xyz.size(); i++) {
			int[] look = cell.look.get(i);
			MeshBuilder.Layer layer = MeshBuilder.Layer.values()[look[0]];
			float light = look[2] == 1 || layer != MeshBuilder.Layer.SOLID ? 1.0F : Float.intBitsToFloat(look[3]) * cell.dim;

			if (layer == MeshBuilder.Layer.GLASS) {
				light = cell.dim;
			}

			float[] lights = {light, light, light, light};

			if (layer == MeshBuilder.Layer.SOLID) {
				raster.quad(cell.xyz.get(i), cell.uv.get(i), atlas, look[1], lights, light == 1.0F);
			} else {
				raster.see(cell.xyz.get(i), cell.uv.get(i), atlas, look[1], lights, (look[1] >>> 24) / 255.0F, layer == MeshBuilder.Layer.LIGHT);
			}
		}

		return raster.finish();
	}

	/** How long figures take, near and far, moving all the time. */
	static void bench(String[] looks, int frames) {
		OfflineActor[] actors = new OfflineActor[looks.length];
		String[] acts = {"talk", "hammer", "", "sweep", "dance", ""};
		int[] count = new int[1];
		float[] store = new float[23 * 60000];
		int[] ints = new int[25 * 60000];
		// (Copies as the game's meshes do.)
		MeshBuilder.Sink sink = (layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
			int q = count[0]++ % 60000;
			System.arraycopy(p, 0, store, q * 23, 20);
			store[q * 23 + 20] = nx;
			store[q * 23 + 21] = ny;
			store[q * 23 + 22] = nz;
			System.arraycopy(colours, 0, ints, q * 25, 4);
			System.arraycopy(samples, 0, ints, q * 25 + 10, 15);
		};

		for (int i = 0; i < looks.length; i++) {
			actors[i] = new OfflineActor(looks[i], i, 50.0F + i);
			actors[i].act = acts[i % acts.length];
			actors[i].speed = i % 3 == 2 ? 1.6F : 0.0F;
		}

		for (int detail = 2; detail >= 0; detail--) {
			for (int round = 0; round < 3; round++) {
				count[0] = 0;
				long start = System.nanoTime();

				for (int n = 0; n < frames; n++) {
					MeshBuilder b = new MeshBuilder(sink);

					for (OfflineActor actor : actors) {
						actor.frame(1.0F / 60.0F);
						actor.draw(b, detail, new Vec3(2.0, 1.6, 4.0));
					}
				}

				double ms = (System.nanoTime() - start) / 1.0E6;

				if (round == 2) {
					System.out.printf(Locale.ROOT, "detail %d: %.4f ms a figure, %d quads a figure%n", detail, ms / frames / actors.length, count[0] / frames / actors.length);
				}
			}
		}

		for (String look : looks) {
			if (!Figures.has(look)) {
				measure(look);
				continue;
			}

			float[] size = Figures.size(look);
			System.out.printf(Locale.ROOT, "%s %.2f high, %.2f broad, quads %d %d %d%n", look, size[0], size[1], Figures.quads(look, 2), Figures.quads(look, 1), Figures.quads(look, 0));
		}
	}

	/** One without a person's bones: its quads at each detail, and the box it fills while it stands there for ten seconds. */
	private static void measure(String look) {
		float[] box = {9.0F, 9.0F, 9.0F, -9.0F, -9.0F, -9.0F};
		int[] count = new int[3];

		for (int detail = 0; detail < 3; detail++) {
			OfflineActor actor = new OfflineActor(look, 3, 50.0F);
			int at = detail;
			MeshBuilder b = new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
				count[at]++;

				if (layer != MeshBuilder.Layer.GLOW) {
					for (int i = 0; i < 12; i++) {
						int axis = i % 3;
						float v = p[i / 3 * 5 + axis];
						box[axis] = Math.min(box[axis], v);
						box[axis + 3] = Math.max(box[axis + 3], v);
					}
				}
			});

			for (int i = 0; i < 400; i++) {
				actor.frame(0.025F);
				actor.draw(b, detail, new Vec3(2.0, 1.6, 4.0));
			}
		}

		System.out.printf(Locale.ROOT, "%s from %.2f %.2f %.2f to %.2f %.2f %.2f, quads %d %d %d%n", look, box[0], box[1], box[2], box[3], box[4], box[5], count[2] / 400, count[1] / 400, count[0] / 400);
	}
}
