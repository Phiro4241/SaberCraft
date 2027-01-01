package com.phiro.sabercraft.test.preview;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.DestroyerVisuals;
import com.phiro.sabercraft.client.interior.FalconVisuals;
import com.phiro.sabercraft.client.interior.InteriorBake;
import com.phiro.sabercraft.client.interior.InteriorVisuals;
import com.phiro.sabercraft.client.interior.MeshBuilder;

/**
 * Development tool: pictures of the rooms inside the ships without the game, with their light as it is baked in the game.
 * {@code --ship star_destroyer|falcon views.txt out.png}: a view a line, "name x y z yaw pitch [fov]" in the ship's own space (feet, as the player would stand),
 * all of them in one sheet.
 */
final class ShipPreview {
	private record Part(MeshBuilder.Layer layer, float[] xyz, float[] uv, int tint, float[] light, float[] middle) {
	}

	private ShipPreview() {
	}

	static int run(String ship, String views, String out, int w, int h, BlockQuads.Texture atlas) throws IOException {
		InteriorVisuals visuals = ship.equals("falcon") ? new FalconVisuals() : new DestroyerVisuals();
		List<Part> parts = new ArrayList<>();
		long start = System.nanoTime();
		InteriorBake bake = InteriorBake.preview(visuals, InteriorBake.paint(atlas.argb(), atlas.w(), atlas.h()), (layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
			float[] xyz = new float[12];
			float[] uv = new float[8];
			float[] light = new float[4];
			float[] mean = new float[4];
			float[] middle = new float[3];

			for (int i = 0; i < 4; i++) {
				for (int k = 0; k < 3; k++) {
					xyz[i * 3 + k] = p[i * 5 + k];
					middle[k] += p[i * 5 + k] * 0.25F;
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

			// One hue for the quad, each corner its own brightness.
			float most = Math.max(1.0F, Math.max(mean[0], Math.max(mean[1], mean[2])));
			float all = Math.max(1.0F, mean[0] * 0.3F + mean[1] * 0.5F + mean[2] * 0.2F);

			for (int i = 0; i < 4; i++) {
				light[i] *= most / all / 255.0F;
			}

			int tint = Math.round(mean[3]) << 24 | Math.round(mean[0] / most * 255.0F) << 16 | Math.round(mean[1] / most * 255.0F) << 8 | Math.round(mean[2] / most * 255.0F);
			parts.add(new Part(layer, xyz, uv, tint, light, middle));
		});
		System.out.println(bake + ", " + parts.size() + " quads, " + (System.nanoTime() - start) / 1_000_000L + " ms");
		List<String> lines = java.nio.file.Files.readAllLines(java.nio.file.Path.of(views)).stream().filter(line -> !line.isBlank() && !line.startsWith("#")).toList();
		int cols = lines.size() == 1 ? 1 : lines.size() <= 4 ? 2 : 3;
		int rows = (lines.size() + cols - 1) / cols;
		java.awt.image.BufferedImage sheet = new java.awt.image.BufferedImage(cols * w, rows * h, java.awt.image.BufferedImage.TYPE_INT_RGB);

		for (int n = 0; n < lines.size(); n++) {
			String[] view = lines.get(n).trim().split("\\s+");
			double[] v = new double[6];
			v[5] = 70.0;

			for (int i = 1; i < view.length; i++) {
				v[i - 1] = Double.parseDouble(view[i]);
			}

			Vec3 eye = new Vec3(v[0], v[1] + 1.62, v[2]);
			Raster raster = new Raster(w, h, eye, v[3], v[4], v[5], new Sky(0.0, -1.0, false));
			raster.behind(new int[w * h]);
			parts.parallelStream().filter(part -> part.layer == MeshBuilder.Layer.SOLID).forEach(part -> raster.quad(part.xyz, part.uv, atlas, part.tint, part.light, false));

			for (Part part : parts) {
				if (part.layer != MeshBuilder.Layer.SOLID && Math.hypot(part.middle[0] - eye.x, part.middle[2] - eye.z) < 90.0) {
					boolean add = part.layer == MeshBuilder.Layer.LIGHT || part.layer == MeshBuilder.Layer.GLOW;
					raster.see(part.xyz, part.uv, atlas, part.tint, part.light, (part.tint >>> 24) / 255.0F, add);
				}
			}

			int[] pixels = raster.finish();
			sheet.setRGB(n % cols * w, n / cols * h, w, h, pixels, 0, w);
			java.awt.Graphics2D g = sheet.createGraphics();
			g.setColor(java.awt.Color.YELLOW);
			g.drawString(view[0], n % cols * w + 4, n / cols * h + 14);
			g.dispose();
		}

		javax.imageio.ImageIO.write(sheet, out.endsWith(".jpg") ? "jpg" : "png", new File(out));
		return 0;
	}
}
