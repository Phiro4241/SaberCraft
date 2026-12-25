package com.phiro.sabercraft.client.voyage.ui;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;

import javax.imageio.ImageIO;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** Development tool, Phase 34: {@link Ink} on a picture file, with the letters of the game, without the game. */
public class PaperInk extends Ink {
	private record Glyph(BufferedImage sheet, int x, int y, int w, int h, float scale, float ascent, float advance) {
	}

	private record Word(String text, float x, float y, float size, int argb, boolean shadow) {
	}

	private static final Map<Integer, Glyph> GLYPHS = new HashMap<>();
	public final int[] points;
	public final int wide;
	public final int high;
	private final List<Word> texts = new ArrayList<>();
	private int[] bound;
	/** How many shapes the last picture took. */
	public int shapes;
	public int layers;

	public PaperInk(int wide, int high, int grain, int[] behind) {
		super(wide / (float) grain, high / (float) grain, grain);
		this.wide = wide;
		this.high = high;
		this.points = behind.clone();
	}

	/** Reads the letters out of the game's own file. */
	public static void letters(Path jar) throws IOException {
		try (ZipFile zip = new ZipFile(jar.toFile())) {
			JsonObject json = JsonParser.parseReader(new InputStreamReader(zip.getInputStream(zip.getEntry("assets/minecraft/font/include/default.json")), StandardCharsets.UTF_8))
					.getAsJsonObject();

			for (JsonElement one : json.getAsJsonArray("providers")) {
				JsonObject p = one.getAsJsonObject();

				if (!p.get("type").getAsString().equals("bitmap")) {
					continue;
				}

				BufferedImage sheet = ImageIO.read(zip.getInputStream(zip.getEntry("assets/minecraft/textures/" + p.get("file").getAsString().replace("minecraft:", ""))));
				var rows = p.getAsJsonArray("chars");
				int height = p.has("height") ? p.get("height").getAsInt() : 8;
				int[] first = rows.get(0).getAsString().codePoints().toArray();
				int cw = sheet.getWidth() / first.length;
				int ch = sheet.getHeight() / rows.size();
				float scale = height / (float) ch;

				for (int r = 0; r < rows.size(); r++) {
					int[] chars = rows.get(r).getAsString().codePoints().toArray();

					for (int c = 0; c < chars.length; c++) {
						if (chars[c] == 0 || chars[c] == ' ' || GLYPHS.containsKey(chars[c])) {
							continue;
						}

						int w = cw;

						while (w > 0 && empty(sheet, c * cw + w - 1, r * ch, ch)) {
							w--;
						}

						GLYPHS.put(chars[c], new Glyph(sheet, c * cw, r * ch, w, ch, scale, p.get("ascent").getAsFloat(), (int) (0.5 + w * scale) + 1));
					}
				}
			}
		}
	}

	private static boolean empty(BufferedImage sheet, int x, int y, int h) {
		for (int i = 0; i < h; i++) {
			if (sheet.getRGB(x, y + i) >>> 24 != 0) {
				return false;
			}
		}

		return true;
	}

	@Override
	public float wide(String text) {
		float w = 0.0F;

		for (int c : text.codePoints().toArray()) {
			Glyph glyph = GLYPHS.get(c);
			w += c == ' ' ? 4.0F : glyph == null ? 6.0F : glyph.advance;
		}

		return w;
	}

	@Override
	protected void words(String text, float x, float y, float size, int argb, boolean shadow) {
		this.texts.add(new Word(text, x, y, size, argb, shadow));
	}

	@Override
	protected void bound(float x0, float y0, float x1, float y1) {
		this.bound = new int[] {Math.round(x0) * this.grain, Math.round(y0) * this.grain, Math.round(x1) * this.grain, Math.round(y1) * this.grain};
	}

	@Override
	public void unclip() {
		this.layer();
		this.bound = null;
	}

	@Override
	public void layer() {
		this.layers++;
		this.shapes += this.waiting / 4;

		for (int i = 0; i < this.waiting; i += 4) {
			this.triangle(i, i + 1, i + 2);
			this.triangle(i, i + 2, i + 3);
		}

		this.waiting = 0;

		for (Word word : this.texts) {
			if (word.shadow) {
				this.write(word, word.size, word.argb & 0xFF000000 | (word.argb & 0xFCFCFC) >> 2);
			}

			this.write(word, 0.0F, word.argb);
		}

		this.texts.clear();
	}

	private void write(Word word, float off, int argb) {
		float x = word.x + off;

		for (int c : word.text.codePoints().toArray()) {
			Glyph glyph = GLYPHS.get(c);

			if (c == ' ') {
				x += 4.0F * word.size;
				continue;
			}

			if (glyph == null) {
				System.out.println("no letter " + Integer.toHexString(c) + " in " + word.text);
				x += 6.0F * word.size;
				continue;
			}

			float s = glyph.scale * word.size * this.grain;
			int px = Math.round(x * this.grain);
			int py = Math.round((word.y + off + (7.0F - glyph.ascent) * word.size) * this.grain);
			int w = Math.round(glyph.w * s);
			int h = Math.round(glyph.h * s);

			for (int i = 0; i < w; i++) {
				for (int j = 0; j < h; j++) {
					int texel = glyph.sheet.getRGB(glyph.x + Math.min(glyph.w - 1, (int) ((i + 0.5F) / s)), glyph.y + Math.min(glyph.h - 1, (int) ((j + 0.5F) / s)));

					if (texel >>> 24 > 25) {
						this.dot(px + i, py + j, argb >>> 24, argb >> 16 & 255, argb >> 8 & 255, argb & 255);
					}
				}
			}

			x += glyph.advance * word.size;
		}
	}

	private void dot(int x, int y, float a, float r, float g, float b) {
		if (x < 0 || y < 0 || x >= this.wide || y >= this.high
				|| this.bound != null && (x < this.bound[0] || y < this.bound[1] || x >= this.bound[2] || y >= this.bound[3])) {
			return;
		}

		int at = x + y * this.wide;
		int old = this.points[at];
		float s = a / 255.0F;
		int nr = Math.round((old >> 16 & 255) * (1.0F - s) + r * s);
		int ng = Math.round((old >> 8 & 255) * (1.0F - s) + g * s);
		int nb = Math.round((old & 255) * (1.0F - s) + b * s);
		this.points[at] = 0xFF000000 | nr << 16 | ng << 8 | nb;
	}

	private void triangle(int i, int j, int k) {
		float x0 = this.corners[i * 2] * this.grain;
		float y0 = this.corners[i * 2 + 1] * this.grain;
		float x1 = this.corners[j * 2] * this.grain;
		float y1 = this.corners[j * 2 + 1] * this.grain;
		float x2 = this.corners[k * 2] * this.grain;
		float y2 = this.corners[k * 2 + 1] * this.grain;
		float all = (x1 - x0) * (y2 - y0) - (x2 - x0) * (y1 - y0);

		if (all >= 0.0F) {
			// (Seen from behind, or nothing at all.)
			return;
		}

		int c0 = this.colours[i];
		int c1 = this.colours[j];
		int c2 = this.colours[k];
		int left = Math.max(0, (int) Math.floor(Math.min(x0, Math.min(x1, x2)) - 0.5F));
		int right = Math.min(this.wide - 1, (int) Math.ceil(Math.max(x0, Math.max(x1, x2))));
		int top = Math.max(0, (int) Math.floor(Math.min(y0, Math.min(y1, y2)) - 0.5F));
		int bottom = Math.min(this.high - 1, (int) Math.ceil(Math.max(y0, Math.max(y1, y2))));

		for (int y = top; y <= bottom; y++) {
			for (int x = left; x <= right; x++) {
				float px = x + 0.5F;
				float py = y + 0.5F;
				float w0 = (x1 - px) * (y2 - py) - (x2 - px) * (y1 - py);
				float w1 = (x2 - px) * (y0 - py) - (x0 - px) * (y2 - py);
				float w2 = (x0 - px) * (y1 - py) - (x1 - px) * (y0 - py);

				if (!in(w0, x1, y1, x2, y2) || !in(w1, x2, y2, x0, y0) || !in(w2, x0, y0, x1, y1)) {
					continue;
				}

				w0 /= all;
				w1 /= all;
				w2 /= all;
				float a = (c0 >>> 24) * w0 + (c1 >>> 24) * w1 + (c2 >>> 24) * w2;
				this.dot(x, y, a, (c0 >> 16 & 255) * w0 + (c1 >> 16 & 255) * w1 + (c2 >> 16 & 255) * w2, (c0 >> 8 & 255) * w0 + (c1 >> 8 & 255) * w1 + (c2 >> 8 & 255) * w2,
						(c0 & 255) * w0 + (c1 & 255) * w1 + (c2 & 255) * w2);
			}
		}
	}

	/** On the inner side of an edge; on the edge itself only for one of the two that share it. */
	private static boolean in(float w, float x0, float y0, float x1, float y1) {
		return w < 0.0F || w == 0.0F && (y1 > y0 || y1 == y0 && x1 < x0);
	}

	@Override
	protected void paint(Picture picture, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int argb) {
		int left = Math.round(x0 * this.grain);
		int right = Math.round(x1 * this.grain);
		int top = Math.round(y0 * this.grain);
		int bottom = Math.round(y1 * this.grain);

		for (int y = Math.max(0, top); y < Math.min(this.high, bottom); y++) {
			for (int x = Math.max(0, left); x < Math.min(this.wide, right); x++) {
				float u = (u0 + (u1 - u0) * (x + 0.5F - x0 * this.grain) / ((x1 - x0) * this.grain)) * picture.width - 0.5F;
				float v = (v0 + (v1 - v0) * (y + 0.5F - y0 * this.grain) / ((y1 - y0) * this.grain)) * picture.height - 0.5F;
				float fu = u - (float) Math.floor(u);
				float fv = v - (float) Math.floor(v);
				int a = at(picture, (int) Math.floor(u), (int) Math.floor(v));
				int b = at(picture, (int) Math.floor(u) + 1, (int) Math.floor(v));
				int c = at(picture, (int) Math.floor(u), (int) Math.floor(v) + 1);
				int d = at(picture, (int) Math.floor(u) + 1, (int) Math.floor(v) + 1);
				float[] sum = new float[4];

				for (int i = 0; i < 4; i++) {
					int s = 24 - i * 8;
					float up = (a >>> s & 255) * (1.0F - fu) + (b >>> s & 255) * fu;
					float low = (c >>> s & 255) * (1.0F - fu) + (d >>> s & 255) * fu;
					sum[i] = (up * (1.0F - fv) + low * fv) * (argb >>> s & 255) / 255.0F;
				}

				this.dot(x, y, sum[0], sum[1], sum[2], sum[3]);
			}
		}
	}

	private static int at(Picture picture, int x, int y) {
		return picture.points[Math.clamp(x, 0, picture.width - 1) + Math.clamp(y, 0, picture.height - 1) * picture.width];
	}

	/** Draws nothing of what waits. */
	protected void skip() {
		this.texts.clear();
	}

	public void save(String out) throws IOException {
		BufferedImage image = new BufferedImage(this.wide, this.high, BufferedImage.TYPE_INT_RGB);
		image.setRGB(0, 0, this.wide, this.high, this.points, 0, this.wide);
		ImageIO.write(image, "png", new java.io.File(out));
	}
}
