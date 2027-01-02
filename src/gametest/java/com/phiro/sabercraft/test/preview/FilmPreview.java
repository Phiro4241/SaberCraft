package com.phiro.sabercraft.test.preview;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.ArrivalFilm;
import com.phiro.sabercraft.client.interior.EscapeFilm;
import com.phiro.sabercraft.client.interior.FilmStage;
import com.phiro.sabercraft.client.interior.MeshBuilder;

/**
 * Development tool: pictures of the first chapter's films out in space without the game.
 * {@code --escape arrival|escape|tie 0,40,80 out.png}: those moments (ticks), all in one sheet; {@code 0-460/20}: one every 20 ticks.
 */
final class FilmPreview {
	private record Part(MeshBuilder.Layer layer, float[] xyz, float[] uv, int tint, float[] light) {
	}

	private FilmPreview() {
	}

	private static final class Stage implements FilmStage {
		private static final Map<String, List<Part>> KEPT = new HashMap<>();
		private final ArrivalFilm.Shot eye;
		private final List<Part> parts = new ArrayList<>();
		private final List<Part> moving = new ArrayList<>();
		private final List<Part> sky = new ArrayList<>();

		Stage(ArrivalFilm.Shot eye) {
			this.eye = eye;
		}

		@Override
		public ArrivalFilm.Shot eye() {
			return this.eye;
		}

		@Override
		public void sky(String name, Consumer<MeshBuilder> maker) {
			Vec3 at = this.eye.position();
			this.put(name, maker, new Matrix4f().translate((float) at.x, (float) at.y, (float) at.z), this.sky);
		}

		@Override
		public void still(String name, Consumer<MeshBuilder> maker, Matrix4f at) {
			this.put(name, maker, at, this.parts);
		}

		@Override
		public void ready(String name, Consumer<MeshBuilder> maker) {
			kept(name, maker);
		}

		private static List<Part> kept(String name, Consumer<MeshBuilder> maker) {
			return KEPT.computeIfAbsent(name, n -> {
				List<Part> made = new ArrayList<>();
				maker.accept(collect(made));
				System.out.println(name + ": " + made.size() + " quads");
				return made;
			});
		}

		private void put(String name, Consumer<MeshBuilder> maker, Matrix4f at, List<Part> into) {
			for (Part part : kept(name, maker)) {
				float[] xyz = new float[12];

				for (int i = 0; i < 4; i++) {
					Vector3f p = at.transformPosition(new Vector3f(part.xyz[i * 3], part.xyz[i * 3 + 1], part.xyz[i * 3 + 2]));
					xyz[i * 3] = p.x;
					xyz[i * 3 + 1] = p.y;
					xyz[i * 3 + 2] = p.z;
				}

				into.add(new Part(part.layer, xyz, part.uv, part.tint, part.light));
			}
		}

		@Override
		public MeshBuilder pen() {
			return collect(this.moving);
		}
	}

	private static MeshBuilder collect(List<Part> into) {
		return new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
			float[] xyz = new float[12];
			float[] uv = new float[8];
			float[] light = new float[4];
			float[] mean = new float[4];

			for (int i = 0; i < 4; i++) {
				for (int k = 0; k < 3; k++) {
					xyz[i * 3 + k] = p[i * 5 + k];
				}

				uv[i * 2] = p[i * 5 + 3];
				uv[i * 2 + 1] = p[i * 5 + 4];
				int c = colours[i];
				light[i] = (c >> 16 & 255) * 0.3F + (c >> 8 & 255) * 0.5F + (c & 255) * 0.2F;
				mean[0] += (c >> 16 & 255) * 0.25F;
				mean[1] += (c >> 8 & 255) * 0.25F;
				mean[2] += (c & 255) * 0.25F;
				mean[3] += (c >>> 24) * 0.25F;
			}

			float most = Math.max(1.0F, Math.max(mean[0], Math.max(mean[1], mean[2])));
			float all = Math.max(1.0F, mean[0] * 0.3F + mean[1] * 0.5F + mean[2] * 0.2F);

			for (int i = 0; i < 4; i++) {
				light[i] *= most / all / 255.0F;
			}

			int tint = Math.round(mean[3]) << 24 | Math.round(mean[0] / most * 255.0F) << 16 | Math.round(mean[1] / most * 255.0F) << 8 | Math.round(mean[2] / most * 255.0F);
			into.add(new Part(layer, xyz, uv, tint, light));
		});
	}

	static int run(String film, String times, String out, int w, int h, BlockQuads.Texture atlas) throws IOException {
		List<Float> moments = new ArrayList<>();

		for (String part : times.split(",")) {
			String[] range = part.split("[-/]");

			if (range.length == 3) {
				for (float t = Float.parseFloat(range[0]); t <= Float.parseFloat(range[1]); t += Float.parseFloat(range[2])) {
					moments.add(t);
				}
			} else {
				moments.add(Float.parseFloat(part));
			}
		}

		int cols = moments.size() == 1 ? 1 : moments.size() <= 4 ? 2 : moments.size() <= 12 ? 3 : 4;
		int rows = (moments.size() + cols - 1) / cols;
		java.awt.image.BufferedImage sheet = new java.awt.image.BufferedImage(cols * w, rows * h, java.awt.image.BufferedImage.TYPE_INT_RGB);

		for (int n = 0; n < moments.size(); n++) {
			float t = moments.get(n);
			ArrivalFilm.Shot shot = film.equals("arrival") ? ArrivalFilm.camera(t) : film.equals("tie") ? EscapeFilm.tieCamera(t) : EscapeFilm.camera(t);
			Stage stage = new Stage(shot);

			switch (film) {
				case "arrival" -> ArrivalFilm.paint(stage, t);
				case "tie" -> EscapeFilm.paintTie(stage, t);
				default -> EscapeFilm.paint(stage, t);
			}

			// (The stars first, as a picture of their own behind everything.)
			int[] pixels = new int[w * h];
			Sky sky = new Sky(0.0, -1.0, false);
			Raster behind = new Raster(w, h, shot.position(), shot.yaw(), shot.pitch(), 70.0, sky);
			behind.behind(pixels);
			draw(behind, stage.sky, atlas);
			pixels = behind.finish();
			Raster raster = new Raster(w, h, shot.position(), shot.yaw(), shot.pitch(), 70.0, sky);
			raster.behind(pixels);
			draw(raster, stage.parts, atlas);
			draw(raster, stage.moving, atlas);
			sheet.setRGB(n % cols * w, n / cols * h, w, h, raster.finish(), 0, w);
			java.awt.Graphics2D g = sheet.createGraphics();
			g.setColor(java.awt.Color.YELLOW);
			g.drawString(film + " " + t + " (" + stage.moving.size() + ")", n % cols * w + 4, n / cols * h + 14);
			g.dispose();
		}

		javax.imageio.ImageIO.write(sheet, out.endsWith(".jpg") ? "jpg" : "png", new File(out));
		return 0;
	}

	private static void draw(Raster raster, List<Part> parts, BlockQuads.Texture atlas) {
		parts.parallelStream().filter(part -> part.layer == MeshBuilder.Layer.SOLID).forEach(part -> raster.quad(part.xyz, part.uv, atlas, part.tint, part.light, false));

		for (Part part : parts) {
			if (part.layer == MeshBuilder.Layer.GLOW) {
				// (Windows lie in the very plane of their wall.)
				raster.glow(part.xyz, part.uv, atlas, part.tint);
			} else if (part.layer != MeshBuilder.Layer.SOLID) {
				raster.see(part.xyz, part.uv, atlas, part.tint, part.light, (part.tint >>> 24) / 255.0F, part.layer == MeshBuilder.Layer.LIGHT);
			}
		}
	}
}
