package com.phiro.sabercraft.client.voyage.ui;

import java.util.List;

import org.jspecify.annotations.Nullable;

/**
 * Phase 34: the look all screens of the second chapter share: an old harbour instrument that shows
 * its picture as light in dark sea glass. A scale runs along its edge as along a sea chart, salt has
 * dulled its corners, and one warm lamp says what is meant.
 */
public abstract class Glass extends Sheet {
	/** The panel (what {@link #panel} laid out last). */
	protected float px0;
	protected float py0;
	protected float px1;
	protected float py1;

	/** Whether there is little room (a small picture or large letters). */
	protected boolean tight() {
		return tight(this.ink.width, this.ink.height);
	}

	public static boolean tight(float width, float height) {
		return width < 470.0F || height < 260.0F;
	}

	/** The world behind it, darkened towards the edges. */
	protected void dim(float much) {
		float in = this.opening(0.0F, 0.25F) * much;
		Ink ink = this.ink;
		int top = Ink.tone(0x031013, 0.62F * in);
		int low = Ink.tone(0x01070A, 0.86F * in);
		ink.fall(0.0F, 0.0F, ink.width, ink.height, top, low);
	}

	/** A panel in the middle, no larger than that, with a little air round it. */
	protected void panel(float wide, float high) {
		Ink ink = this.ink;
		float air = this.tight() ? 5.0F : 12.0F;
		float w = Math.min(wide, ink.width - air * 2.0F);
		float h = Math.min(high, ink.height - air * 2.0F);
		this.px0 = ink.snap((ink.width - w) / 2.0F);
		this.py0 = ink.snap((ink.height - h) / 2.0F);
		this.px1 = ink.snap(this.px0 + w);
		this.py1 = ink.snap(this.py0 + h);
		this.plate(this.px0, this.py0, this.px1, this.py1, 9.0F, true);
	}

	/** The glass all pages of the menu lie on, and what parts its left side from the page. */
	protected void panel(Rail.Frame f) {
		this.px0 = f.x0();
		this.py0 = f.y0();
		this.px1 = f.x1();
		this.py1 = f.y1();
		this.plate(f.x0(), f.y0(), f.x1(), f.y1(), 9.0F, true);
		Ink ink = this.ink;
		float x0 = f.railX0() + 2.0F;
		float y = f.y0() + (f.tight() ? 8.0F : 15.0F);
		ink.engraved("SABERCRAFT", x0, y, Ink.tone(0xFFF0D6, 1.0F), SMALL, f.tight() ? 0.4F : 1.2F);
		float line = ink.snap(y + (f.tight() ? 9.0F : 11.0F));
		ink.sweep(x0, line, f.railX1(), line + ink.dot, Ink.tone(LAMP, 0.55F), Ink.tone(LAMP, 0.05F));
		float s = ink.snap(f.railX1() + 1.0F);
		ink.fall(s, f.y0() + 8.0F, s + ink.dot, (f.y0() + f.y1()) / 2.0F, Ink.tone(SALT, 0.04F), Ink.tone(SALT, 0.26F));
		ink.fall(s, (f.y0() + f.y1()) / 2.0F, s + ink.dot, f.y1() - 8.0F, Ink.tone(SALT, 0.26F), Ink.tone(SALT, 0.04F));
	}

	/** One of the menu's areas at the left. {@code on}: the one that is open. */
	protected void area(Rail.Place place, boolean on, boolean at) {
		Ink ink = this.ink;
		Rail.Entry one = place.entry();
		float y0 = place.y0();
		float y1 = place.y1() - 1.0F;
		float lit = this.lit("area.on." + one.id(), on);
		float near = this.lit("area.at." + one.id(), at && !on);
		ink.sweep(place.x0(), y0, place.x1(), y1, Ink.tone(LAMP, 0.20F * lit + 0.09F * near), Ink.tone(LAMP, 0.03F * lit));
		ink.fill(place.x0(), y0, place.x0() + 1.2F, y1, Ink.tone(LAMP, lit));
		int tone = Ink.mix(Ink.mix(DIM, SALT, near), LAMP, lit);
		float much = one.open() ? 1.0F : 0.45F;
		float sign = Math.min(10.0F, y1 - y0 - 2.0F);
		float mid = (y0 + y1) / 2.0F;
		Icons.draw(ink, one.icon(), place.x0() + 4.0F, mid - sign / 2.0F, sign, Ink.tone(tone, much), this.time);
		String words = Words.of("menu." + one.id());
		float x = place.x0() + 7.0F + sign;
		float size = ink.width(words, BODY) > place.x1() - x - 1.0F ? SMALL : BODY;
		ink.text(ink.fit(words, place.x1() - x, size), x, mid - 4.0F * ink.size(size), Ink.tone(Ink.mix(Ink.mix(WORDS, 0xFFF3DC, near), 0xFFE7BF, lit), much), size);

		if (!one.open()) {
			Icons.draw(ink, "lock", place.x1() - 9.0F, mid - 3.5F, 7.0F, Ink.tone(DIM, 0.6F), this.time);
		}
	}

	/** A line between the game's areas and the settings. */
	protected void parted(java.util.List<Rail.Place> places) {
		for (int i = 1; i < places.size(); i++) {
			if (places.get(i).entry().settings() && !places.get(i - 1).entry().settings()) {
				float y = (places.get(i - 1).y1() + places.get(i).y0()) / 2.0F - 0.5F;
				this.ink.sweep(places.get(i).x0() + 2.0F, this.ink.snap(y), places.get(i).x1(), this.ink.snap(y) + this.ink.dot, Ink.tone(SALT, 0.34F), Ink.tone(SALT, 0.03F));
			}
		}
	}

	/** One of the two languages at the foot of the menu. */
	protected void tongue(boolean german, float[] box, boolean on, boolean at) {
		String id = german ? "tongue.de" : "tongue.en";
		this.slip(id, box[0], box[1], box[2], box[3], on, true, at, 0.0F);
		String words = german ? "Deutsch" : "English";
		// (Both in the same letters, and both whole or both short.)
		float size = Math.max(this.ink.width("Deutsch", BODY), this.ink.width("English", BODY)) > box[2] - box[0] - 6.0F ? SMALL : BODY;

		if (Math.max(this.ink.width("Deutsch", size), this.ink.width("English", size)) > box[2] - box[0] - 3.0F) {
			words = german ? "DE" : "EN";
		}

		this.ink.middle(words, (box[0] + box[2]) / 2.0F, (box[1] + box[3]) / 2.0F - 4.0F * this.ink.size(size), Ink.tone(on ? 0xFFE3B4 : at ? 0xFFF3DC : DIM, 1.0F), size);
	}

	/** The glass itself with its worn edge. */
	protected void plate(float x0, float y0, float x1, float y1, float cut, boolean scale) {
		Ink ink = this.ink;
		// A soft shadow, the glass, light that falls in from above.
		ink.fall(x0 + cut, y1, x1 - cut, y1 + 7.0F, Ink.tone(0, 0.30F), 0);
		ink.glass(x0, y0, x1, y1, cut, Ink.tone(GLASS_TOP, 0.93F), Ink.tone(GLASS_LOW, 0.955F));
		ink.fall(x0 + cut, y0 + 1.0F, x1 - cut, y0 + Math.min(46.0F, (y1 - y0) * 0.4F), Ink.tone(TEAL, 0.055F), Ink.tone(TEAL, 0.0F));

		// A pale band wanders across it now and then.
		float round = this.time * 0.11F % 1.0F;
		float at = x0 - 90.0F + (x1 - x0 + 180.0F) * round * 1.6F;

		if (at < x1 + 90.0F) {
			float l = Math.clamp(at - 60.0F, x0 + cut, x1 - cut);
			float m = Math.clamp(at, x0 + cut, x1 - cut);
			float r = Math.clamp(at + 60.0F, x0 + cut, x1 - cut);
			ink.sweep(l, y0 + 1.0F, m, y1 - 1.0F, Ink.tone(TEAL, 0.0F), Ink.tone(TEAL, 0.030F));
			ink.sweep(m, y0 + 1.0F, r, y1 - 1.0F, Ink.tone(TEAL, 0.030F), Ink.tone(TEAL, 0.0F));
		}

		this.wear(x0, y0, x1, y1);
		ink.edge(x0, y0, x1, y1, cut, Ink.tone(SALT, 0.42F));

		if (scale) {
			this.scale(x0 + cut + 3.0F, x1 - cut - 3.0F, y0 + 2.5F);
			this.scale(x0 + cut + 3.0F, x1 - cut - 3.0F, y1 - 4.5F);
			this.rivet(x0 + 5.5F, y0 + 5.5F + cut * 0.3F);
			this.rivet(x1 - 5.5F, y0 + 5.5F + cut * 0.3F);
			this.rivet(x0 + 5.5F, y1 - 5.5F - cut * 0.3F);
			this.rivet(x1 - 5.5F, y1 - 5.5F - cut * 0.3F);
		}
	}

	/** The scale along a chart's edge: full and empty turns. */
	private void scale(float x0, float x1, float y) {
		Ink ink = this.ink;
		int n = Math.max(4, Math.round((x1 - x0) / 13.0F));
		n += n % 2 == 0 ? 1 : 0;
		float step = (x1 - x0) / n;
		float s = ink.snap(y);
		int salt = Ink.tone(SALT, 0.20F);

		for (int i = 0; i < n; i++) {
			// (Some of the paint is gone.)
			int worn = i * 7919 % 13;
			float much = worn == 3 ? 0.08F : worn == 8 ? 0.14F : 0.26F;

			if (i % 2 == 0) {
				ink.fill(x0 + i * step, s, x0 + (i + 1) * step, s + 2.0F, Ink.tone(SALT, much));
			}
		}

		ink.across(x0, x1, s - ink.dot, salt);
		ink.across(x0, x1, s + 2.0F, salt);
	}

	private void rivet(float x, float y) {
		Ink ink = this.ink;
		ink.disc(x, y, 1.9F, Ink.tone(0x20494C, 0.9F), Ink.tone(0x071A1D, 0.9F));
		ink.disc(x - 0.5F, y - 0.6F, 0.7F, Ink.tone(SALT, 0.55F), Ink.tone(SALT, 0.0F));
	}

	/** Scratches and salt. */
	private void wear(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;

		for (int i = 0; i < 9; i++) {
			float a = part(i * 5 + 1);
			float b = part(i * 5 + 2);
			float x = x0 + 14.0F + a * (x1 - x0 - 60.0F);
			float y = y0 + 12.0F + b * (y1 - y0 - 40.0F);
			float l = 8.0F + part(i * 5 + 3) * 30.0F;
			float up = (part(i * 5 + 4) - 0.5F) * 14.0F;
			ink.line(x, y, Ink.tone(SALT, 0.0F), x + l * 0.5F, y + up * 0.5F, Ink.tone(SALT, 0.055F), 0.5F);
			ink.line(x + l * 0.5F, y + up * 0.5F, Ink.tone(SALT, 0.055F), x + l, y + up, Ink.tone(SALT, 0.0F), 0.5F);
		}

		for (int i = 0; i < 46; i++) {
			boolean left = i % 2 == 0;
			boolean low = i % 3 != 0;
			float out = part(i * 3 + 101);
			float along = part(i * 3 + 102);
			float x = 4.0F + out * out * 34.0F;
			float y = 4.0F + along * along * 26.0F;
			float r = 0.35F + part(i * 3 + 103) * 0.6F;
			ink.diamond(left ? x0 + x : x1 - x, low ? y1 - y : y0 + y, r, Ink.tone(SALT, 0.10F + 0.10F * out));
		}
	}

	/** Always the same number (0..1) for the same place in a row. */
	public static float part(int n) {
		int h = n * 0x9E3779B9;
		h ^= h >>> 15;
		h *= 0x85EBCA6B;
		h ^= h >>> 13;
		h *= 0xC2B2AE35;
		h ^= h >>> 16;
		return (h >>> 8) / 16777216.0F;
	}

	// --- Small things --------------------------------------------------------------------------------------------------

	/** A small lamp: dark, or burning and trembling a little. */
	protected void lamp(float x, float y, float r, float on) {
		Ink ink = this.ink;

		if (on > 0.02F) {
			float flame = on * (0.86F + 0.14F * (float) Math.sin(this.time * 7.3F + x) * (float) Math.sin(this.time * 3.1F + y));
			ink.glow(x, y, r * 4.2F, Ink.tone(LAMP, 0.42F * flame));
			ink.spot(x, y, r, Ink.mix(Ink.tone(0x3A3324, 1.0F), Ink.tone(0xFFDFA6, 1.0F), flame));
		} else {
			ink.spot(x, y, r, Ink.tone(0x18383B, 1.0F));
		}

		ink.ring(x, y, r + 0.9F, 0.6F, Ink.tone(SALT, 0.38F));
	}

	/** A heading with a line running out from it. */
	protected float heading(String words, float x0, float x1, float y) {
		Ink ink = this.ink;
		float w = ink.engraved(words, x0, y, Ink.tone(LAMP, 0.95F), SMALL, 1.0F);
		float s = ink.snap(y + ink.row(SMALL) * 0.42F);
		ink.sweep(x0 + w + 5.0F, s, x1, s + ink.dot, Ink.tone(SALT, 0.34F), Ink.tone(SALT, 0.03F));
		return y + ink.row(SMALL) + 3.0F;
	}

	/** Something to press: a slip of glass that lights up. {@code warm}: the thing one most likely wants. */
	protected void button(String id, String words, float x0, float y0, float x1, float y1, boolean warm, @Nullable Runnable then) {
		boolean at = then != null && this.box(id, x0, y0, x1, y1, then);
		this.slip(id, x0, y0, x1, y1, warm, then != null, at, 0.0F);
		this.label(words, x0, y0, x1, y1, then == null ? Ink.tone(DIM, 0.55F) : at ? Ink.tone(0xFFF3DC, 1.0F) : warm ? Ink.tone(0xFFE3B4, 1.0F) : Ink.tone(WORDS, 0.95F));
	}

	/** The same, to be held; it fills with light meanwhile. */
	protected void holdButton(String id, String words, float x0, float y0, float x1, float y1, int ticks, @Nullable Runnable then) {
		boolean at = then != null && this.hold(id, x0, y0, x1, y1, ticks, then);
		this.slip(id, x0, y0, x1, y1, true, then != null, at, this.held(id));
		this.label(words, x0, y0, x1, y1, then == null ? Ink.tone(DIM, 0.55F) : at ? Ink.tone(0xFFF3DC, 1.0F) : Ink.tone(0xFFE3B4, 1.0F));
	}

	private void label(String words, float x0, float y0, float x1, float y1, int argb) {
		float size = this.ink.width(words, BODY) > x1 - x0 - 8.0F ? SMALL : BODY;
		String fits = this.ink.fitButton(words, x1 - x0 - 6.0F, size);
		this.ink.middle(fits, (x0 + x1) / 2.0F, (y0 + y1) / 2.0F - 4.0F * this.ink.size(size), argb, size);
	}

	/** The glass of something to press. */
	protected void slip(String id, float x0, float y0, float x1, float y1, boolean warm, boolean can, boolean at, float full) {
		Ink ink = this.ink;
		float on = this.lit("slip." + id, at);
		float flash = this.flash(id);
		float cut = Math.min(4.0F, (y1 - y0) * 0.3F);
		int tone = warm ? LAMP : SALT;
		float base = !can ? 0.03F : warm ? 0.13F : 0.06F;
		ink.glass(x0, y0, x1, y1, cut, Ink.tone(tone, base + on * 0.16F + flash * 0.3F), Ink.tone(warm ? EMBER : TEAL, base * 0.8F + on * 0.10F + flash * 0.2F));

		if (full > 0.0F) {
			float to = x0 + cut + (x1 - x0 - cut * 2.0F) * full;
			ink.sweep(x0 + cut, y0 + 1.0F, to, y1 - 1.0F, Ink.tone(EMBER, 0.45F), Ink.tone(LAMP, 0.75F));
			ink.glow(to, (y0 + y1) / 2.0F, (y1 - y0) * 0.9F, Ink.tone(LAMP, 0.35F));
		}

		ink.edge(x0, y0, x1, y1, cut, Ink.tone(at || warm ? LAMP : SALT, can ? 0.34F + on * 0.6F : 0.16F));
	}

	/** A key as a small cap with its letter. Returns its width. */
	protected float cap(String key, float x, float y, float size) {
		Ink ink = this.ink;
		float h = 9.0F * ink.size(size) + 2.0F;
		float w = Math.max(h, ink.width(key, size) + 6.0F);
		ink.glass(x, y - 1.5F, x + w, y - 1.5F + h, 2.0F, Ink.tone(SALT, 0.16F), Ink.tone(SALT, 0.06F));
		ink.edge(x, y - 1.5F, x + w, y - 1.5F + h, 2.0F, Ink.tone(SALT, 0.45F));
		ink.middle(key, x + w / 2.0F + 0.3F, y, Ink.tone(SALT, 0.95F), size);
		return w;
	}

	/** What the keys do, along the foot: name and words in turn, from the right. */
	protected void keys(float x1, float y, String... pairs) {
		Ink ink = this.ink;
		float x = x1;

		for (int i = pairs.length - 2; i >= 0; i -= 2) {
			float w = ink.width(pairs[i + 1], SMALL);
			x -= w;
			ink.text(pairs[i + 1], x, y, Ink.tone(DIM, 1.0F), SMALL);
			float h = 9.0F * ink.size(SMALL) + 2.0F;
			float c = Math.max(h, ink.width(pairs[i], SMALL) + 6.0F);
			x -= c + 3.0F;
			this.cap(pairs[i], x, y, SMALL);
			x -= 9.0F;
		}
	}

	/** Pages to choose from: each with its small lamp. */
	protected void tabs(float x0, float x1, float y, List<String> ids, List<String> icons, String chosen, java.util.function.Consumer<String> to) {
		Ink ink = this.ink;
		float all = 0.0F;

		for (String id : ids) {
			all += ink.width(Words.of("ui.tab." + id), BODY) + 18.0F;
		}

		float gap = Math.min(12.0F, (x1 - x0 - all) / Math.max(1, ids.size() - 1));
		boolean room = gap >= 3.0F;
		float x = x0;

		for (int i = 0; i < ids.size(); i++) {
			String id = ids.get(i);
			boolean on = id.equals(chosen);
			String words = Words.of("ui.tab." + id);
			float w = room || on ? ink.width(words, BODY) + 18.0F : 18.0F;
			boolean at = this.box("tab." + id, x - 2.0F, y - 4.0F, x + w, y + 12.0F, () -> to.accept(id));
			float lit = this.lit("tabon." + id, on);
			float near = this.lit("tabat." + id, at && !on);

			if (lit > 0.01F) {
				ink.fall(x - 3.0F, y - 5.0F, x + w + 1.0F, y + 13.0F, Ink.tone(LAMP, 0.02F * lit), Ink.tone(LAMP, 0.15F * lit));
				ink.fill(x - 3.0F + (w + 4.0F) * 0.5F * (1.0F - lit), y + 13.0F, x + w + 1.0F - (w + 4.0F) * 0.5F * (1.0F - lit), y + 14.0F, Ink.tone(LAMP, 0.95F * lit));
			}

			int tone = Ink.mix(Ink.mix(DIM, SALT, near), LAMP, lit);
			Icons.draw(ink, icons.get(i), x + 1.0F, y - 1.0F, 11.0F, Ink.tone(tone, 1.0F), this.time);

			if (room || on) {
				ink.text(words, x + 15.0F, y + 1.0F, Ink.tone(Ink.mix(tone, WORDS, lit * 0.5F), 1.0F), BODY);
			}

			x += w + (room ? gap : Math.max(4.0F, Math.min(12.0F, gap + 12.0F)));
		}
	}

	/**
	 * The clock of the coast: the day round a dial, the hours of fog marked on it, the fog itself
	 * standing in the glass.
	 */
	protected void dial(float x, float y, float r, float hour, float tide) {
		Ink ink = this.ink;
		ink.disc(x, y, r, Ink.tone(0x0C2E35, 0.95F), Ink.tone(0x051418, 0.95F));
		// The sky's half: the sun above by day, night below. Midday stands at the top.
		float sun = (hour - 12.0F) * 15.0F - 90.0F;

		// The fog in the glass.
		float level = Math.clamp(tide / 1.4F, 0.0F, 1.0F);

		if (level > 0.01F) {
			float top = y + r * 0.82F - level * r * 1.5F;

			for (int i = 0; i < 16; i++) {
				float x0 = -0.92F + 1.84F * i / 16.0F;
				float x2 = -0.92F + 1.84F * (i + 1) / 16.0F;
				float w0 = top + (float) Math.sin(this.time * 1.3F + i * 0.8F) * r * 0.05F;
				float w1 = top + (float) Math.sin(this.time * 1.3F + (i + 1) * 0.8F) * r * 0.05F;
				float b0 = y + r * 0.92F * (float) Math.sqrt(Math.max(0.0F, 1.0F - x0 * x0));
				float b1 = y + r * 0.92F * (float) Math.sqrt(Math.max(0.0F, 1.0F - x2 * x2));
				float t0 = Math.max(w0, y - (b0 - y));
				float t1 = Math.max(w1, y - (b1 - y));

				if (t0 < b0 || t1 < b1) {
					t0 = Math.min(t0, b0);
					t1 = Math.min(t1, b1);
					ink.quad(x + x0 * r, t0, Ink.tone(TEAL, 0.40F), x + x2 * r, t1, Ink.tone(TEAL, 0.40F), x + x2 * r, b1, Ink.tone(TEAL, 0.12F), x + x0 * r, b0,
							Ink.tone(TEAL, 0.12F));
				}
			}
		}

		// The hours of fog on the rim: from evening to morning.
		ink.arc(x, y, r + 1.4F, (18.0F - 12.0F) * 15.0F - 90.0F, (30.5F - 12.0F) * 15.0F - 90.0F, 1.5F, Ink.tone(TEAL, 0.62F));
		ink.ring(x, y, r, 0.6F, Ink.tone(SALT, 0.55F));

		for (int i = 0; i < 24; i += r > 14.0F ? 1 : 3) {
			double a = Math.toRadians(i * 15.0 - 90.0);
			float long0 = i % 6 == 0 ? 0.76F : i % 3 == 0 ? 0.84F : 0.90F;
			ink.line(x + (float) Math.cos(a) * r * long0, y + (float) Math.sin(a) * r * long0, x + (float) Math.cos(a) * r * 0.97F, y + (float) Math.sin(a) * r * 0.97F, 0.5F,
					Ink.tone(SALT, i % 6 == 0 ? 0.8F : 0.4F));
		}

		double a = Math.toRadians(sun);
		float hx = x + (float) Math.cos(a) * r * 0.72F;
		float hy = y + (float) Math.sin(a) * r * 0.72F;
		ink.line(x, y, Ink.tone(LAMP, 0.15F), hx, hy, Ink.tone(LAMP, 1.0F), Math.max(0.8F, r * 0.07F));
		ink.glow(hx, hy, r * 0.34F, Ink.tone(LAMP, 0.7F));
		ink.spot(x, y, Math.max(0.8F, r * 0.07F), Ink.tone(SALT, 0.9F));
	}

	/** A bar that fills. */
	protected void bar(float x0, float y0, float x1, float y1, float share, int rgb) {
		Ink ink = this.ink;
		ink.fill(x0, y0, x1, y1, Ink.tone(SALT, 0.10F));
		ink.sweep(x0, y0, x0 + (x1 - x0) * Math.clamp(share, 0.0F, 1.0F), y1, Ink.tone(rgb, 0.55F), Ink.tone(rgb, 1.0F));
	}

	/** A question over everything, with two answers. */
	protected void ask(String words, String yes, String no, Runnable then, Runnable not) {
		Ink ink = this.ink;
		ink.layer();
		this.box("veil", 0.0F, 0.0F, ink.width, ink.height, null);
		ink.fill(0.0F, 0.0F, ink.width, ink.height, Ink.tone(0x01080A, 0.72F));
		float w = Math.min(300.0F, ink.width - 40.0F);
		List<String> rows = ink.split(words, w - 32.0F, BODY);
		float h = rows.size() * 10.0F + 56.0F;
		float x = (ink.width - w) / 2.0F;
		float y = (ink.height - h) / 2.0F;
		this.plate(x, y, x + w, y + h, 7.0F, false);
		float ty = y + 15.0F;

		for (String row : rows) {
			ink.middle(row, x + w / 2.0F, ty, Ink.tone(WORDS, 1.0F), BODY);
			ty += 10.0F;
		}

		float by = y + h - 28.0F;
		// (Both the same, unless the words of one of them need more.)
		float both = w - 36.0F;
		float right = Math.clamp(both / 2.0F, Math.min(ink.width(yes, BODY) + 12.0F, both * 0.7F), Math.max(both * 0.7F, both - ink.width(no, BODY) - 12.0F));
		this.button("ask.no", no, x + 12.0F, by, x + 12.0F + both - right, by + 17.0F, false, not);
		this.button("ask.yes", yes, x + w - 12.0F - right, by, x + w - 12.0F, by + 17.0F, true, then);
	}
}
