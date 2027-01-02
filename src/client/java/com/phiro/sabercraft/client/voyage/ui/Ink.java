package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Phase 34: the pen all screens of the second chapter are drawn with: fine lines, rings, soft light,
 * glass and words, in the units of the interface but as fine as the picture's own points. Knows
 * nothing of the running game, so the same screens are painted by the preview tool.
 *
 * <p>Within a layer everything drawn lies under all words; {@link #layer} begins the next one.
 */
public abstract class Ink {
	/** The size of ordinary words. */
	public static final float TEXT = 1.0F;
	/** The size of the picture (units of the interface). */
	public final float width;
	public final float height;
	/** Points of the picture in a unit. */
	public final int grain;
	/** The size of a point of the picture. */
	public final float dot;
	private float a = 1.0F;
	private float b;
	private float c;
	private float d = 1.0F;
	private float tx;
	private float ty;
	private float alpha = 1.0F;
	private final Deque<float[]> kept = new ArrayDeque<>();
	/** The corners (x, y) and their colours of what waits to be drawn. */
	protected float[] corners = new float[8192];
	protected int[] colours = new int[4096];
	protected int waiting;

	protected Ink(float width, float height, int grain) {
		this.width = width;
		this.height = height;
		this.grain = Math.max(1, grain);
		this.dot = 1.0F / this.grain;
	}

	// --- What the picture is made on -----------------------------------------------------------------------

	/** Draws what waits, then its words. */
	public abstract void layer();

	protected abstract void words(String text, float x, float y, float size, int argb, boolean shadow);

	/** How wide words are at size 1. */
	public abstract float wide(String text);

	/** Only within this box from now on ({@link #unclip} ends it). In the picture's own units. */
	protected abstract void bound(float x0, float y0, float x1, float y1);

	public abstract void unclip();

	/** A picture made by code, its part (u0, v0, u1, v1: 0..1) into a box. */
	protected abstract void paint(Picture picture, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int argb);

	// --- Where and how ---------------------------------------------------------------------------------------------

	public Ink push() {
		this.kept.push(new float[] {this.a, this.b, this.c, this.d, this.tx, this.ty, this.alpha});
		return this;
	}

	public Ink pop() {
		float[] k = this.kept.pop();
		this.a = k[0];
		this.b = k[1];
		this.c = k[2];
		this.d = k[3];
		this.tx = k[4];
		this.ty = k[5];
		this.alpha = k[6];
		return this;
	}

	public Ink move(float x, float y) {
		this.tx += this.a * x + this.c * y;
		this.ty += this.b * x + this.d * y;
		return this;
	}

	public Ink scale(float s) {
		return this.scale(s, s);
	}

	public Ink scale(float x, float y) {
		this.a *= x;
		this.b *= x;
		this.c *= y;
		this.d *= y;
		return this;
	}

	public Ink turn(float degrees) {
		float sin = (float) Math.sin(Math.toRadians(degrees));
		float cos = (float) Math.cos(Math.toRadians(degrees));
		float na = this.a * cos + this.c * sin;
		float nb = this.b * cos + this.d * sin;
		this.c = this.c * cos - this.a * sin;
		this.d = this.d * cos - this.b * sin;
		this.a = na;
		this.b = nb;
		return this;
	}

	/** Everything after it is that much paler. */
	public Ink pale(float alpha) {
		this.alpha *= Math.clamp(alpha, 0.0F, 1.0F);
		return this;
	}

	public float alpha() {
		return this.alpha;
	}

	public float outX(float x, float y) {
		return this.a * x + this.c * y + this.tx;
	}

	public float outY(float x, float y) {
		return this.b * x + this.d * y + this.ty;
	}

	private float scale() {
		return (float) Math.sqrt(Math.abs(this.a * this.d - this.b * this.c));
	}

	public Ink clip(float x0, float y0, float x1, float y1) {
		this.layer();
		this.bound(this.outX(x0, y0), this.outY(x0, y0), this.outX(x1, y1), this.outY(x1, y1));
		return this;
	}

	/** On the picture's own points, so that upright and level lines are sharp. */
	public float snap(float v) {
		return Math.round(v * this.grain) / (float) this.grain;
	}

	// --- Colours -----------------------------------------------------------------------------------------------------

	/** A colour (rgb) with so much cover. */
	public static int tone(int rgb, float alpha) {
		return Math.round(Math.clamp(alpha, 0.0F, 1.0F) * 255.0F) << 24 | rgb & 0xFFFFFF;
	}

	public static int mix(int from, int to, float share) {
		float s = Math.clamp(share, 0.0F, 1.0F);
		int out = 0;

		for (int shift = 0; shift < 32; shift += 8) {
			int p = from >>> shift & 255;
			int q = to >>> shift & 255;
			out |= Math.round(p + (q - p) * s) << shift;
		}

		return out;
	}

	private int pale(int argb) {
		return this.alpha >= 0.999F ? argb : Math.round((argb >>> 24) * this.alpha) << 24 | argb & 0xFFFFFF;
	}

	// --- Shapes ---------------------------------------------------------------------------------------------------------

	/** Any four corners in turn, each with its colour. */
	public void quad(float x0, float y0, int c0, float x1, float y1, int c1, float x2, float y2, int c2, float x3, float y3, int c3) {
		int c00 = this.pale(c0);
		int c10 = this.pale(c1);
		int c20 = this.pale(c2);
		int c30 = this.pale(c3);

		if (((c00 | c10 | c20 | c30) & 0xFF000000) == 0) {
			return;
		}

		float ax = this.outX(x0, y0);
		float ay = this.outY(x0, y0);
		float bx = this.outX(x1, y1);
		float by = this.outY(x1, y1);
		float cx = this.outX(x2, y2);
		float cy = this.outY(x2, y2);
		float dx = this.outX(x3, y3);
		float dy = this.outY(x3, y3);

		if (this.waiting + 4 > this.colours.length) {
			this.corners = java.util.Arrays.copyOf(this.corners, this.corners.length * 2);
			this.colours = java.util.Arrays.copyOf(this.colours, this.colours.length * 2);
		}

		// (All face the same way, else half of them are not drawn.)
		boolean turned = (cx - ax) * (dy - by) - (dx - bx) * (cy - ay) > 0.0F;
		this.corner(ax, ay, c00);

		if (turned) {
			this.corner(dx, dy, c30);
			this.corner(cx, cy, c20);
			this.corner(bx, by, c10);
		} else {
			this.corner(bx, by, c10);
			this.corner(cx, cy, c20);
			this.corner(dx, dy, c30);
		}
	}

	private void corner(float x, float y, int argb) {
		this.corners[this.waiting * 2] = x;
		this.corners[this.waiting * 2 + 1] = y;
		this.colours[this.waiting++] = argb;
	}

	public void fill(float x0, float y0, float x1, float y1, int argb) {
		this.quad(x0, y0, argb, x1, y0, argb, x1, y1, argb, x0, y1, argb);
	}

	/** From one colour above to another below. */
	public void fall(float x0, float y0, float x1, float y1, int top, int bottom) {
		this.quad(x0, y0, top, x1, y0, top, x1, y1, bottom, x0, y1, bottom);
	}

	/** From one colour at the left to another at the right. */
	public void sweep(float x0, float y0, float x1, float y1, int left, int right) {
		this.quad(x0, y0, left, x1, y0, right, x1, y1, right, x0, y1, left);
	}

	/** A level or upright hairline, one point of the picture thick. */
	public void across(float x0, float x1, float y, int argb) {
		float s = this.snap(y);
		this.fill(x0, s, x1, s + this.dot, argb);
	}

	public void down(float x, float y0, float y1, int argb) {
		float s = this.snap(x);
		this.fill(s, y0, s + this.dot, y1, argb);
	}

	/** A hairline that fades at both ends. */
	public void thread(float x0, float x1, float y, int argb) {
		float s = this.snap(y);
		float m = (x0 + x1) / 2.0F;
		int none = argb & 0xFFFFFF;
		this.quad(x0, s, none, m, s, argb, m, s + this.dot, argb, x0, s + this.dot, none);
		this.quad(m, s, argb, x1, s, none, x1, s + this.dot, none, m, s + this.dot, argb);
	}

	public void frame(float x0, float y0, float x1, float y1, int argb) {
		this.across(x0, x1, y0, argb);
		this.across(x0, x1, y1 - this.dot, argb);
		this.down(x0, y0 + this.dot, y1 - this.dot, argb);
		this.down(x1 - this.dot, y0 + this.dot, y1 - this.dot, argb);
	}

	/** A line with soft edges. */
	public void line(float x0, float y0, float x1, float y1, float thick, int argb) {
		this.line(x0, y0, argb, x1, y1, argb, thick);
	}

	public void line(float x0, float y0, int c0, float x1, float y1, int c1, float thick) {
		float dx = x1 - x0;
		float dy = y1 - y0;
		float length = (float) Math.sqrt(dx * dx + dy * dy);

		if (length < 1.0E-4F) {
			return;
		}

		float soft = 0.55F * this.dot / Math.max(0.01F, this.scale());
		float half = Math.max(0.0F, thick / 2.0F - soft * 0.5F);
		float nx = -dy / length;
		float ny = dx / length;
		int n0 = c0 & 0xFFFFFF;
		int n1 = c1 & 0xFFFFFF;

		if (half > 0.05F * this.dot) {
			this.quad(x0 + nx * half, y0 + ny * half, c0, x1 + nx * half, y1 + ny * half, c1, x1 - nx * half, y1 - ny * half, c1, x0 - nx * half, y0 - ny * half, c0);
		}

		float out = half + soft * 2.0F;
		this.quad(x0 + nx * half, y0 + ny * half, c0, x1 + nx * half, y1 + ny * half, c1, x1 + nx * out, y1 + ny * out, n1, x0 + nx * out, y0 + ny * out, n0);
		this.quad(x0 - nx * half, y0 - ny * half, c0, x1 - nx * half, y1 - ny * half, c1, x1 - nx * out, y1 - ny * out, n1, x0 - nx * out, y0 - ny * out, n0);
	}

	/** Through all these points (x, y in turn). */
	public void path(float[] points, boolean closed, float thick, int argb) {
		int n = points.length / 2;

		for (int i = 0; i + 1 < n; i++) {
			this.line(points[i * 2], points[i * 2 + 1], points[i * 2 + 2], points[i * 2 + 3], thick, argb);
		}

		if (closed && n > 2) {
			this.line(points[n * 2 - 2], points[n * 2 - 1], points[0], points[1], thick, argb);
		}
	}

	/** An area without dents. */
	public void area(float[] points, int argb) {
		int n = points.length / 2;

		for (int i = 1; i + 1 < n; i += 2) {
			int j = Math.min(i + 2, n - 1);
			this.quad(points[0], points[1], argb, points[i * 2], points[i * 2 + 1], argb, points[i * 2 + 2], points[i * 2 + 3], argb, points[j * 2], points[j * 2 + 1], argb);
		}
	}

	private int steps(float r) {
		return Math.clamp(Math.round(6.0F + r * this.scale() * this.grain * 0.7F), 8, 72);
	}

	/** A round light: one colour in the middle, another at the edge. */
	public void disc(float x, float y, float r, int middle, int edge) {
		int n = this.steps(r) / 2 * 2;

		for (int i = 0; i < n; i += 2) {
			double p = i * Math.PI * 2.0 / n;
			double q = (i + 1) * Math.PI * 2.0 / n;
			double s = (i + 2) * Math.PI * 2.0 / n;
			this.quad(x, y, middle, x + r * (float) Math.cos(p), y + r * (float) Math.sin(p), edge, x + r * (float) Math.cos(q), y + r * (float) Math.sin(q), edge,
					x + r * (float) Math.cos(s), y + r * (float) Math.sin(s), edge);
		}
	}

	/** A filled round spot with a soft edge. */
	public void spot(float x, float y, float r, int argb) {
		this.disc(x, y, r, argb, argb);
		this.band(x, y, r, r + this.dot, 0.0F, 360.0F, argb, argb & 0xFFFFFF);
	}

	/** Light round a point, strongest in the middle. */
	public void glow(float x, float y, float r, int argb) {
		int none = argb & 0xFFFFFF;
		int mid = Math.round((argb >>> 24) * 0.34F) << 24 | none;
		int low = Math.round((argb >>> 24) * 0.09F) << 24 | none;
		this.disc(x, y, r * 0.32F, argb, mid);
		this.band(x, y, r * 0.32F, r * 0.64F, 0.0F, 360.0F, mid, low);
		this.band(x, y, r * 0.64F, r, 0.0F, 360.0F, low, none);
	}

	/** A part of a ring (degrees, 0 to the right, clockwise), from one colour inside to another outside. */
	public void band(float x, float y, float inner, float outer, float from, float to, int in, int out) {
		int n = Math.max(1, Math.round(this.steps(outer) * Math.abs(to - from) / 360.0F));

		for (int i = 0; i < n; i++) {
			double p = Math.toRadians(from + (to - from) * i / n);
			double q = Math.toRadians(from + (to - from) * (i + 1) / n);
			float cp = (float) Math.cos(p);
			float sp = (float) Math.sin(p);
			float cq = (float) Math.cos(q);
			float sq = (float) Math.sin(q);
			this.quad(x + inner * cp, y + inner * sp, in, x + outer * cp, y + outer * sp, out, x + outer * cq, y + outer * sq, out, x + inner * cq, y + inner * sq, in);
		}
	}

	public void arc(float x, float y, float r, float from, float to, float thick, int argb) {
		float soft = 0.55F * this.dot / Math.max(0.01F, this.scale());
		float half = Math.max(0.0F, thick / 2.0F - soft * 0.5F);
		int none = argb & 0xFFFFFF;

		if (half > 0.05F * this.dot) {
			this.band(x, y, r - half, r + half, from, to, argb, argb);
		}

		this.band(x, y, r + half, r + half + soft * 2.0F, from, to, argb, none);
		this.band(x, y, Math.max(0.0F, r - half - soft * 2.0F), Math.max(0.0F, r - half), from, to, none, argb);
	}

	public void ring(float x, float y, float r, float thick, int argb) {
		this.arc(x, y, r, 0.0F, 360.0F, thick, argb);
	}

	public void diamond(float x, float y, float r, int argb) {
		this.quad(x, y - r, argb, x + r, y, argb, x, y + r, argb, x - r, y, argb);
	}

	/** Glass with its corners cut off. */
	public void glass(float x0, float y0, float x1, float y1, float cut, int top, int bottom) {
		float high = Math.max(0.01F, y1 - y0);
		int upper = mix(top, bottom, cut / high);
		int lower = mix(top, bottom, 1.0F - cut / high);
		this.quad(x0 + cut, y0, top, x1 - cut, y0, top, x1, y0 + cut, upper, x0, y0 + cut, upper);
		this.quad(x0, y0 + cut, upper, x1, y0 + cut, upper, x1, y1 - cut, lower, x0, y1 - cut, lower);
		this.quad(x0, y1 - cut, lower, x1, y1 - cut, lower, x1 - cut, y1, bottom, x0 + cut, y1, bottom);
	}

	/** Its edge. */
	public void edge(float x0, float y0, float x1, float y1, float cut, int argb) {
		this.across(x0 + cut, x1 - cut, y0, argb);
		this.across(x0 + cut, x1 - cut, y1 - this.dot, argb);
		this.down(x0, y0 + cut, y1 - cut, argb);
		this.down(x1 - this.dot, y0 + cut, y1 - cut, argb);

		if (cut > 0.0F) {
			float h = this.dot / 2.0F;
			this.line(x0 + h, y0 + cut, x0 + cut, y0 + h, this.dot, argb);
			this.line(x1 - cut, y0 + h, x1 - h, y0 + cut, this.dot, argb);
			this.line(x1 - h, y1 - cut, x1 - cut, y1 - h, this.dot, argb);
			this.line(x0 + cut, y1 - h, x0 + h, y1 - cut, this.dot, argb);
		}
	}

	public void image(Picture picture, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int argb) {
		this.layer();
		this.paint(picture, this.outX(x0, y0), this.outY(x0, y0), this.outX(x1, y1), this.outY(x1, y1), u0, v0, u1, v1, this.pale(argb));
	}

	// --- Words ----------------------------------------------------------------------------------------------------------------

	/** The size words are really drawn at: whole points of the picture for each point of a letter, never too small to read. */
	public float size(float size) {
		int least = this.grain <= 2 ? this.grain : this.grain == 3 ? 2 : Math.round(this.grain * 0.7F);
		return Math.max(least, Math.round(size * this.grain)) / (float) this.grain;
	}

	public float width(String text, float size) {
		return this.wide(text) * this.size(size);
	}

	public void text(String text, float x, float y, int argb, float size) {
		this.text(text, x, y, argb, size, false);
	}

	public void text(String text, float x, float y, int argb, float size, boolean shadow) {
		int c = this.pale(argb);

		if (text.isEmpty() || c >>> 24 < 6) {
			return;
		}

		float s = this.size(size);
		this.words(text, this.snap(this.outX(x, y)), this.snap(this.outY(x, y)), s, c, shadow);
	}

	public void middle(String text, float x, float y, int argb, float size) {
		this.text(text, x - this.width(text, size) / 2.0F, y, argb, size);
	}

	public void right(String text, float x, float y, int argb, float size) {
		this.text(text, x - this.width(text, size), y, argb, size);
	}

	/** Engraved words: capitals with air between them. Returns their width. */
	public float engraved(String text, float x, float y, int argb, float size, float air) {
		float at = x;
		String big = text.toUpperCase(java.util.Locale.ROOT);

		for (int i = 0; i < big.length(); i++) {
			String one = big.substring(i, i + 1);
			this.text(one, at, y, argb, size);
			at += this.width(one, size) + air;
		}

		return at - x - air;
	}

	public float engravedWidth(String text, float size, float air) {
		float at = 0.0F;
		String big = text.toUpperCase(java.util.Locale.ROOT);

		for (int i = 0; i < big.length(); i++) {
			at += this.width(big.substring(i, i + 1), size) + air;
		}

		return at - air;
	}

	/** Words on several lines, none wider than that. */
	public List<String> split(String text, float wide, float size) {
		List<String> rows = new ArrayList<>();
		float room = wide / this.size(size);

		for (String part : text.split("\n", -1)) {
			StringBuilder row = new StringBuilder();

			for (String word : part.split(" ")) {
				String longer = row.isEmpty() ? word : row + " " + word;

				if (this.wide(longer) <= room) {
					row.setLength(0);
					row.append(longer);
					continue;
				}

				if (!row.isEmpty()) {
					rows.add(row.toString());
					row.setLength(0);
				}

				String rest = word;

				while (this.wide(rest) > room && rest.length() > 2) {
					int cut = rest.length() - 1;

					while (cut > 1 && this.wide(rest.substring(0, cut) + "-") > room) {
						cut--;
					}

					int dash = rest.lastIndexOf('-', cut);

					if (dash > 1) {
						rows.add(rest.substring(0, dash + 1));
						rest = rest.substring(dash + 1);
					} else {
						rows.add(rest.substring(0, cut) + "-");
						rest = rest.substring(cut);
					}
				}

				row.append(rest);
			}

			rows.add(row.toString());
		}

		return rows;
	}

	/** Words shortened with dots to fit. */
	public String fit(String text, float wide, float size) {
		if (this.width(text, size) <= wide) {
			return text;
		}

		cut(text + " (" + Math.round(wide) + ")");
		int end = text.length();

		while (end > 1 && this.width(text.substring(0, end).stripTrailing() + "…", size) > wide) {
			end--;
		}

		return text.substring(0, end).stripTrailing() + "…";
	}

	/** The same for something to press. Its words should always have room, so the tests are told. */
	public String fitButton(String text, float wide, float size) {
		String fits = this.fit(text, wide, size);

		if (!fits.equals(text)) {
			cut(BUTTON + text + " (" + Math.round(wide) + ")");
		}

		return fits;
	}

	/** For the tests: how what was cut off on a button begins, see {@link #cutForTest}. */
	public static final String BUTTON = "on a button: ";

	/** Words in so many lines at most: what does not fit ends with dots. */
	public List<String> split(String text, float wide, float size, int most) {
		List<String> rows = this.split(text, wide, size);

		if (rows.size() <= most) {
			return rows;
		}

		cut(text + " (" + Math.round(wide) + " x " + most + ")");
		List<String> out = new ArrayList<>(rows.subList(0, Math.max(1, most)));
		String last = out.removeLast();

		while (last.contains(" ") && this.width(last + " …", size) > wide) {
			last = last.substring(0, last.lastIndexOf(' '));
		}

		out.add(last + " …");
		return out;
	}

	private static final java.util.Set<String> CUT = new java.util.LinkedHashSet<>();

	private static void cut(String words) {
		if (CUT.size() < 400) {
			CUT.add(words);
		}
	}

	/** For the tests: the words that ended with dots since it was last asked, and the room they had (wide, or wide x lines). */
	public static List<String> cutForTest() {
		List<String> cut = List.copyOf(CUT);
		CUT.clear();
		return cut;
	}

	/** The height of a line of words. */
	public float row(float size) {
		return 10.0F * this.size(size);
	}

	/** Writes words on several lines; returns where the next thing begins. */
	public float block(String text, float x, float y, float wide, int argb, float size) {
		for (String row : this.split(text, wide, size)) {
			this.text(row, x, y, argb, size);
			y += this.row(size);
		}

		return y;
	}

	/** A picture made by code: its points (argb) in rows. {@link #changed} after painting on it. */
	public static final class Picture {
		public final String name;
		public final int width;
		public final int height;
		public final int[] points;
		public volatile int version;

		public Picture(String name, int width, int height) {
			this.name = name;
			this.width = width;
			this.height = height;
			this.points = new int[width * height];
		}

		public void changed() {
			this.version++;
		}
	}
}
