package com.phiro.sabercraft.test.preview;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.imageio.ImageIO;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.voyage.flight.FlightPreview;

/** Phase 34: pictures of the fights in space without the game: played by a simple pilot, drawn like the game does. */
final class SpacePreview {
	private SpacePreview() {
	}

	static void fight(String what, int w, int h, BlockQuads.Texture atlas, String out) throws Exception {
		String[] parts = what.split(",");
		FlightPreview play = new FlightPreview(parts[0]);
		List<int[]> pictures = new ArrayList<>();

		for (int i = 1; i < parts.length; i++) {
			long start = System.nanoTime();
			// (300:REED_40_90: after so many ticks from 40 beside a reed, turned by 90 degrees.)
			String[] words = parts[i].split(":");
			parts[i] = words[0];

			if (parts[i].endsWith("s")) {
				// (What is to be done is done by itself first.)
				play.skip();
				parts[i] = parts[i].substring(0, parts[i].length() - 1);
			}

			play.on(Integer.parseInt(parts[i].replace("i", "").replace("b", "")), parts[i].endsWith("i"), parts[i].endsWith("b"));
			FlightPreview.Picture p = play.picture(words.length > 1 ? words[1] : null);
			Vec3 eye = p.at();
			int[] sky = AirPreview.space(w, h, eye, p.yaw(), p.pitch(), p.roll(), 70.0 * p.fov(), 40.0 + play.time() / 20.0);
			Raster raster = new Raster(w, h, eye, p.yaw(), p.pitch(), 70.0 * p.fov(), new Sky(13.0, -1.0, false));
			raster.roll(p.roll());
			raster.behind(sky);
			float[] one = {1.0F, 1.0F, 1.0F, 1.0F};

			for (FlightPreview.Quad q : p.quads()) {
				if (q.layer() == MeshBuilder.Layer.SOLID || q.layer() == MeshBuilder.Layer.GLASS) {
					raster.quad(q.xyz(), q.uv(), atlas, q.colour(), one, true);
				}
			}

			for (FlightPreview.Quad q : p.quads()) {
				if (q.layer() == MeshBuilder.Layer.GLOW) {
					raster.glow(q.xyz(), q.uv(), atlas, q.colour());
				}
			}

			p.quads().stream().filter(q -> q.layer() == MeshBuilder.Layer.HOLO).sorted(Comparator.comparingDouble(q -> -eye.distanceToSqr(q.xyz()[0], q.xyz()[1], q.xyz()[2])))
					.forEach(q -> raster.light(q.xyz(), q.uv(), atlas, q.colour(), false, (q.colour() >>> 24) / 255.0F));

			for (FlightPreview.Quad q : p.quads()) {
				if (q.layer() == MeshBuilder.Layer.LIGHT) {
					raster.light(q.xyz(), q.uv(), atlas, q.colour(), true, 1.0F);
				}
			}

			pictures.add(raster.finish());
			System.out.printf("%s at %d: %d quads, %s (%.1f s)%n", parts[0], play.time(), p.quads().size(), play.describe(), (System.nanoTime() - start) / 1.0E9);
		}

		int across = pictures.size() == 1 ? 1 : 2;
		int down = (pictures.size() + across - 1) / across;
		BufferedImage image = new BufferedImage(w * across, h * down, BufferedImage.TYPE_INT_RGB);

		for (int i = 0; i < pictures.size(); i++) {
			image.setRGB(i % across * w, i / across * h, w, h, pictures.get(i), 0, w);
		}

		ImageIO.write(image, "png", new File(out));
	}
}
