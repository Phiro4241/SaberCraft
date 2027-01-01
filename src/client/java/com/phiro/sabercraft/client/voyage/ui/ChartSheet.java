package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Places;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: the chart of the coast: the land as light in dark glass, fog over all one has not seen,
 * and on it the places, the way of the story, the ship and people one knows. A place chosen says
 * what it is and how long the way would take.
 */
final class ChartSheet extends Book {
	/** Something on the chart that can be chosen. */
	private record Thing(String id, String kind, String icon, float x, float z, String name, CompoundTag tag) {
	}

	private static float zoomKept;
	private final ChartFog fog = new ChartFog();
	private float camX = 384.0F;
	private float camZ = 330.0F;
	private float wantX = this.camX;
	private float wantZ = this.camZ;
	private float zoom;
	private float wantZoom;
	private float mx0;
	private float my0;
	private float mx1;
	private float my1;
	private String chosen = "";
	private long known = -1;
	private boolean placed;
	private boolean dragging;
	private float dragged;
	private int panX;
	private int panZ;
	private List<Thing> things = List.of();
	private final List<float[]> labels = new ArrayList<>();

	@Override
	protected String id() {
		return "chart";
	}

	@Override
	protected List<String> hints() {
		return List.of("WASD", Words.of("ui.key.move"), "+ −", Words.of("ui.key.zoom"));
	}

	// --- Where things are --------------------------------------------------------------------------------------------

	private float sx(double x) {
		return (this.mx0 + this.mx1) / 2.0F + ((float) x - this.camX) * this.zoom;
	}

	private float sy(double z) {
		return (this.my0 + this.my1) / 2.0F + ((float) z - this.camZ) * this.zoom;
	}

	private float farthest() {
		return (this.my1 - this.my0) / 800.0F;
	}

	private float most() {
		return Math.max(2.4F, this.farthest() * 6.0F);
	}

	private void collect() {
		List<Thing> out = new ArrayList<>();
		CompoundTag state = this.host.state();
		Set<String> found = this.set("places");

		for (Places.Place place : Places.all()) {
			if (found.contains(place.id())) {
				out.add(new Thing("place." + place.id(), "place", place.id(), (float) place.x(), (float) place.z(), Words.of("place." + place.id()), new CompoundTag()));
			}
		}

		ListTag marks = chart.getListOrEmpty("marks");

		for (int i = 0; i < marks.size(); i++) {
			CompoundTag mark = marks.getCompoundOrEmpty(i);
			String kind = mark.getStringOr("kind", "");
			String id = mark.getStringOr("id", "");
			float x = (float) mark.getDoubleOr("x", 0.0);
			float z = (float) mark.getDoubleOr("z", 0.0);
			String name = switch (kind) {
				case "main", "side", "offer" -> Words.of("quest." + id);
				case "race" -> Words.of("map.race." + id);
				// (Told by the whole key of the name they go by now: some have two.)
				case "person" -> Words.of(id.startsWith("who.") ? id : "who." + id);
				default -> Words.of("ui.mark." + kind);
			};
			out.add(new Thing(kind + "." + id + (kind.equals("hint") ? i : ""), kind, kind.equals("hint") ? "unknown" : kind, x, z, name, mark));
		}

		this.things = out;
		this.fog.know(found, chart.getStringOr("walked", ""));

		if (!this.placed) {
			float[] me = this.me();
			this.camX = this.wantX = me[0];
			this.camZ = this.wantZ = me[1];
			this.placed = !chart.isEmpty() || !state.isEmpty();
		}
	}

	/** Where one is: aboard, where the ship stands. */
	private float[] me() {
		float[] self = this.host.self();

		if (self != null) {
			return self;
		}

		return new float[] {(float) chart.getDoubleOr("x", 318.0), (float) chart.getDoubleOr("z", 224.0), Float.NaN};
	}

	private @Nullable Thing thing(String id) {
		for (Thing thing : this.things) {
			if (thing.id.equals(id)) {
				return thing;
			}
		}

		return null;
	}

	// --- The page ----------------------------------------------------------------------------------------------------------

	@Override
	protected void body() {
		boolean tight = this.tight();
		float side = tight ? Math.min(136.0F, (this.bx1 - this.bx0) * 0.36F) : Math.clamp((this.bx1 - this.bx0) * 0.27F, 156.0F, 200.0F);
		this.mx0 = this.bx0;
		this.my0 = this.by0;
		this.mx1 = this.bx1 - side - (tight ? 6.0F : 12.0F);
		this.my1 = this.by1;

		if (this.known != news() || this.time < 0.2F) {
			this.known = news();
			this.collect();
		}

		this.moveOn();
		this.map();
		this.about(this.mx1 + (tight ? 6.0F : 12.0F), this.by0, this.bx1, this.by1);
	}

	private void moveOn() {
		if (this.zoom == 0.0F) {
			this.wantZoom = Math.clamp(zoomKept > 0.0F ? zoomKept : this.farthest() * 1.9F, this.farthest(), this.most());
			this.zoom = this.wantZoom * 0.86F;
		}

		this.wantZoom = Math.clamp(this.wantZoom, this.farthest(), this.most());
		zoomKept = this.wantZoom;
		float share = 1.0F - (float) Math.exp(-this.passed * 9.0F);
		this.zoom += (this.wantZoom - this.zoom) * share;
		float speed = 240.0F / this.zoom * this.passed;
		this.wantX += this.panX * speed;
		this.wantZ += this.panZ * speed;
		float halfX = (this.mx1 - this.mx0) / 2.0F / this.wantZoom;
		float halfZ = (this.my1 - this.my0) / 2.0F / this.wantZoom;
		this.wantX = clamp(this.wantX, halfX);
		this.wantZ = clamp(this.wantZ, halfZ);
		this.camX += (this.wantX - this.camX) * (this.dragging ? 1.0F : share);
		this.camZ += (this.wantZ - this.camZ) * (this.dragging ? 1.0F : share);
	}

	private static float clamp(float v, float half) {
		float from = -30.0F + half;
		float to = 798.0F - half;
		return from >= to ? 384.0F : Math.clamp(v, from, to);
	}

	private void map() {
		Ink ink = this.ink;
		float in = this.opening(0.05F, 0.5F);
		ink.fill(this.mx0, this.my0, this.mx1, this.my1, Ink.tone(0x010A0D, 0.62F));
		// (All of it can be taken hold of; what is on it lies above.)
		this.area("map", this.mx0, this.my0, this.mx1, this.my1);
		ChartLand land = ChartLand.get();
		float x0 = this.sx(-ChartLand.BEYOND);
		float y0 = this.sy(-ChartLand.BEYOND);
		float x1 = this.sx(ChartLand.WIDE - ChartLand.BEYOND);
		float y1 = this.sy(ChartLand.WIDE - ChartLand.BEYOND);

		if (land != null) {
			float ready = this.lit("land", true);
			this.fog.paint(land, chart.getFloatOr("tide", 0.0F), this.time, this.passed);
			this.part(land.picture, x0, y0, x1, y1, in * ready);
			this.part(this.fog.picture, x0, y0, x1, y1, ready);
		} else {
			ink.middle(Words.of("map.drawing"), (this.mx0 + this.mx1) / 2.0F, (this.my0 + this.my1) / 2.0F, Ink.tone(DIM, 0.6F + 0.4F * (float) Math.sin(this.time * 3.0F)), BODY);
		}

		ink.layer();
		this.grid();
		this.sea();
		this.marks();
		this.rose();
		this.endArea("map", this.my1);
		// The glass lies a little deeper than its frame.
		ink.fall(this.mx0, this.my0, this.mx1, this.my0 + 10.0F, Ink.tone(0x01080A, 0.55F), 0);
		ink.fall(this.mx0, this.my1 - 10.0F, this.mx1, this.my1, 0, Ink.tone(0x01080A, 0.55F));
		ink.sweep(this.mx0, this.my0, this.mx0 + 10.0F, this.my1, Ink.tone(0x01080A, 0.55F), 0);
		ink.sweep(this.mx1 - 10.0F, this.my0, this.mx1, this.my1, 0, Ink.tone(0x01080A, 0.55F));
		ink.frame(this.mx0, this.my0, this.mx1, this.my1, Ink.tone(SALT, 0.38F));
	}

	/** The part of a picture that can be seen. */
	private void part(Ink.Picture picture, float x0, float y0, float x1, float y1, float cover) {
		float l = Math.max(this.mx0, x0);
		float t = Math.max(this.my0, y0);
		float r = Math.min(this.mx1, x1);
		float b = Math.min(this.my1, y1);

		if (l < r && t < b) {
			this.ink.image(picture, l, t, r, b, (l - x0) / (x1 - x0), (t - y0) / (y1 - y0), (r - x0) / (x1 - x0), (b - y0) / (y1 - y0), Ink.tone(0xFFFFFF, cover));
		}
	}

	private void grid() {
		Ink ink = this.ink;
		int step = this.zoom > 1.1F ? 64 : 128;

		for (int v = 0; v <= 768; v += step) {
			float x = this.sx(v);
			float y = this.sy(v);

			if (x > this.mx0 && x < this.mx1) {
				ink.down(x, Math.max(this.my0, this.sy(0)), Math.min(this.my1, this.sy(768)), Ink.tone(SALT, 0.055F));

				if (v % 128 == 0 && v > 0 && x < this.mx1 - (this.tight() ? 30.0F : 40.0F)) {
					ink.middle(String.valueOf((char) ('A' + v / 128 - 1)), x, this.my0 + 4.0F, Ink.tone(SALT, 0.42F), SMALL);
				}
			}

			if (y > this.my0 && y < this.my1) {
				ink.across(Math.max(this.mx0, this.sx(0)), Math.min(this.mx1, this.sx(768)), y, Ink.tone(SALT, 0.055F));

				if (v % 128 == 0 && v > 0) {
					ink.text(String.valueOf(v / 128), this.mx0 + 4.0F, y - 3.0F, Ink.tone(SALT, 0.42F), SMALL);
				}
			}
		}
	}

	/** The name of the sea, wide across where it was. */
	private void sea() {
		String words = Words.of("map.sea").toUpperCase(java.util.Locale.ROOT);
		float size = Math.clamp(this.zoom * 1.6F, 0.75F, 2.0F);

		for (int i = 0; i < words.length(); i++) {
			float t = i / (float) (words.length() - 1);
			float x = this.sx(404.0 + t * 232.0);
			float y = this.sy(486.0 - Math.sin(t * Math.PI) * 26.0 - t * 14.0);

			// (Not under the scale and the compass.)
			if (x < this.mx1 - 100.0F * this.zoom - 16.0F || y < this.my1 - 20.0F - size * 9.0F) {
				this.ink.middle(words.substring(i, i + 1), x, y, Ink.tone(TEAL, 0.27F), size);
			}
		}
	}

	private void marks() {
		Ink ink = this.ink;
		this.labels.clear();
		// (Nothing is written over the scale and the compass.)
		float rose = this.tight() ? 28.0F : 38.0F;
		this.labels.add(new float[] {this.mx1 - rose, this.my0, this.mx1, this.my0 + rose});
		this.labels.add(new float[] {this.mx1 - 100.0F * this.zoom - 10.0F, this.my1 - 18.0F, this.mx1, this.my1});
		List<float[]> taken = new ArrayList<>();
		String tracked = this.host.state().getStringOr("tracked", "");

		// Hints first (they lie under everything), then people, places, the ship, the ways of the story.
		for (String kind : List.of("hint", "person", "place", "speeder", "ship", "race", "offer", "side", "main")) {
			for (Thing thing : this.things) {
				if (!thing.kind.equals(kind)) {
					continue;
				}

				float x = this.sx(thing.x);
				float y = this.sy(thing.z);
				boolean chosen = thing.id.equals(this.chosen);
				boolean quest = kind.equals("main") || kind.equals("side");

				if (quest) {
					// (What the story wants is never out of the picture.)
					float ex = Math.clamp(x, this.mx0 + 9.0F, this.mx1 - 9.0F);
					float ey = Math.clamp(y, this.my0 + 9.0F, this.my1 - 9.0F);
					this.quest(thing, ex, ey, Math.abs(ex - x) + Math.abs(ey - y) > 0.5F, tracked.equals(thing.tag.getStringOr("id", "")), chosen);
					continue;
				}

				if (x < this.mx0 - 8.0F || x > this.mx1 + 8.0F || y < this.my0 - 8.0F || y > this.my1 + 8.0F) {
					// (Beyond the edge the keys still find it.)
					if (!kind.equals("person") && !kind.equals("hint")) {
						this.box(thing.id, x - 5.0F, y - 5.0F, x + 5.0F, y + 5.0F, () -> this.choose(thing.id));

						if (this.pointedByKeys(thing.id)) {
							this.wantX = thing.x;
							this.wantZ = thing.z;
						}
					}

					continue;
				}

				if (kind.equals("person") && this.zoom < this.farthest() * 2.4F && !chosen) {
					continue;
				}

				boolean hidden = false;

				if (kind.equals("place")) {
					for (float[] other : taken) {
						hidden |= Math.hypot(other[0] - x, other[1] - y) < 9.0;
					}

					if (hidden && !chosen) {
						continue;
					}

					taken.add(new float[] {x, y});
				}

				this.mark(thing, x, y, chosen);
			}
		}

		// Oneself: a small bow, turned where one looks.
		float[] me = this.me();
		float x = this.sx(me[0]);
		float y = this.sy(me[1]);
		float beat = this.time * 0.45F % 1.0F;
		ink.ring(x, y, 4.0F + beat * 13.0F, 0.9F, Ink.tone(LAMP, 0.55F * (1.0F - beat)));
		ink.glow(x, y, 12.0F, Ink.tone(LAMP, 0.40F));

		if (Float.isNaN(me[2])) {
			ink.spot(x, y, 2.2F, Ink.tone(0xFFE9C4, 1.0F));
		} else {
			ink.push().move(x, y).turn(me[2] + 180.0F);
			ink.area(new float[] {0.0F, -6.0F, 4.0F, 4.4F, 0.0F, 2.2F, -4.0F, 4.4F}, Ink.tone(0x120A02, 0.85F));
			ink.area(new float[] {0.0F, -4.6F, 0.0F, 1.6F, -3.0F, 3.2F}, Ink.tone(0xFFE9C4, 1.0F));
			ink.area(new float[] {0.0F, -4.6F, 3.0F, 3.2F, 0.0F, 1.6F}, Ink.tone(LAMP, 1.0F));
			ink.pop();
		}
	}

	private void mark(Thing thing, float x, float y, boolean chosen) {
		Ink ink = this.ink;
		boolean place = thing.kind.equals("place");
		boolean small = thing.kind.equals("person") || thing.kind.equals("hint");
		float r = small ? 4.0F : place ? 7.6F : 6.6F;
		boolean at = this.box(thing.id, x - r, y - r, x + r, y + r, () -> this.choose(thing.id));
		float on = Math.max(this.lit("mark." + thing.id, at || chosen), 0.0F);
		int tone = thing.kind.equals("ship") || thing.kind.equals("speeder") || thing.kind.equals("race") ? 0xF3D9A6 : thing.kind.equals("offer") ? TEAL : thing.kind.equals("person") ? 0xBFE9DF : thing.kind.equals("hint") ? TEAL : SALT;

		if (on > 0.01F) {
			ink.glow(x, y, r * 2.4F, Ink.tone(LAMP, 0.38F * on));
		}

		if (thing.kind.equals("person")) {
			ink.spot(x, y, 1.7F + on, Ink.tone(Ink.mix(tone, LAMP, on), 0.95F));
			ink.ring(x, y, 3.2F + on, 0.7F, Ink.tone(tone, 0.5F));
		} else if (thing.kind.equals("hint")) {
			float beat = 0.5F + 0.5F * (float) Math.sin(this.time * 2.2F + x);
			ink.diamond(x, y, 2.0F + on, Ink.tone(TEAL, 0.45F + 0.4F * beat));
		} else {
			ink.spot(x, y, r, Ink.tone(0x062027, 0.93F));
			ink.ring(x, y, r, 0.8F + on * 0.5F, Ink.tone(Ink.mix(tone, LAMP, on), 0.75F + 0.25F * on));
			float s = r * 1.42F;
			Icons.draw(ink, thing.icon, x - s / 2.0F, y - s / 2.0F, s, Ink.tone(Ink.mix(tone, 0xFFF0D2, on), 1.0F), this.time);
		}

		if (place || at || chosen) {
			this.label(thing.name, x, y, r, at || chosen, at || chosen);
		}
	}

	private void quest(Thing thing, float x, float y, boolean beyond, boolean tracked, boolean chosen) {
		Ink ink = this.ink;
		boolean main = thing.kind.equals("main");
		int tone = main ? LAMP : TEAL;
		float r = main ? 5.2F : 4.2F;
		// (It hangs over the place it means.)
		float up = beyond ? 0.0F : 10.5F + (float) Math.sin(this.time * 2.0F + x * 0.1F) * 0.7F;
		boolean at = this.box(thing.id, x - r - 1.0F, y - up - r - 1.0F, x + r + 1.0F, y - up + r + 1.0F, () -> this.choose(thing.id));
		float on = this.lit("mark." + thing.id, at || chosen);

		if (!beyond) {
			ink.line(x, y - up + r, Ink.tone(tone, 0.7F), x, y, Ink.tone(tone, 0.15F), 0.7F);
		}

		ink.glow(x, y - up, r * (tracked ? 3.4F : 2.2F) + on * 4.0F, Ink.tone(tone, (tracked ? 0.42F : 0.22F) + 0.2F * on));
		ink.diamond(x, y - up, r + 1.2F, Ink.tone(0x05181C, 0.95F));
		ink.diamond(x, y - up, r, Ink.tone(tone, tracked || at ? 0.95F : 0.55F));
		ink.diamond(x, y - up, r * 0.45F, Ink.tone(0x05181C, 0.9F));

		if (at || chosen) {
			this.label(thing.name, x, y - up, r, true, true);
		}
	}

	/** The name of something, below it or beside it, where there is room. */
	private void label(String words, float x, float y, float r, boolean bright, boolean always) {
		Ink ink = this.ink;
		float w = ink.width(words, SMALL);
		float h = ink.row(SMALL);
		float[][] tries = {{x - w / 2.0F, y + r + 1.5F}, {x + r + 3.0F, y - h / 2.0F}, {x - r - 3.0F - w, y - h / 2.0F}, {x - w / 2.0F, y - r - 1.5F - h}};

		for (int i = 0; i < tries.length; i++) {
			float lx = Math.clamp(tries[i][0], this.mx0 + 2.0F, Math.max(this.mx0 + 2.0F, this.mx1 - 2.0F - w));
			float ly = tries[i][1];
			boolean free = ly > this.my0 && ly + h < this.my1 && Math.abs(lx - tries[i][0]) < 7.0F;

			for (float[] other : this.labels) {
				free &= lx > other[2] || lx + w < other[0] || ly > other[3] || ly + h < other[1];
			}

			if (free || always && i == tries.length - 1) {
				this.labels.add(new float[] {lx - 1.0F, ly, lx + w + 1.0F, ly + h});
				ink.glass(lx - 3.0F, ly - 1.0F, lx + w + 3.0F, ly + h, 2.0F, Ink.tone(0x041418, bright ? 0.92F : 0.60F), Ink.tone(0x041418, bright ? 0.92F : 0.60F));
				ink.text(words, lx, ly + 0.5F, Ink.tone(bright ? 0xFFE7BF : WORDS, bright ? 1.0F : 0.92F), SMALL);
				return;
			}
		}
	}

	/** North, and how long a way is. */
	private void rose() {
		Ink ink = this.ink;
		float r = this.tight() ? 9.0F : 13.0F;
		float x = this.mx1 - r - 8.0F;
		float y = this.my0 + r + 9.0F;
		float swing = (float) Math.sin(this.time * 0.9F) * 3.0F * (float) Math.exp(-this.leaf * 0.35F) + (float) Math.sin(this.time * 0.31F) * 0.8F;
		ink.disc(x, y, r + 2.0F, Ink.tone(0x041418, 0.75F), Ink.tone(0x041418, 0.55F));
		ink.ring(x, y, r, 0.7F, Ink.tone(SALT, 0.5F));
		ink.push().move(x, y).turn(swing);

		for (int i = 0; i < 8; i++) {
			ink.push().turn(i * 45.0F);
			float l = i % 2 == 0 ? r * 0.92F : r * 0.5F;
			float s = r * 0.17F;
			ink.area(new float[] {0.0F, 0.0F, -s, -s, 0.0F, -l}, Ink.tone(i == 0 ? LAMP : SALT, i % 2 == 0 ? 0.95F : 0.5F));
			ink.area(new float[] {0.0F, 0.0F, 0.0F, -l, s, -s}, Ink.tone(i == 0 ? EMBER : 0x6E8A88, i % 2 == 0 ? 0.95F : 0.5F));
			ink.pop();
		}

		ink.pop();
		// The scale: a hundred steps.
		float w = 100.0F * this.zoom;
		float sx = this.mx1 - 8.0F - w;
		float sy = this.my1 - 8.0F;

		if (w < (this.mx1 - this.mx0) * 0.5F) {
			ink.fill(sx, sy, sx + w / 2.0F, sy + 1.6F, Ink.tone(SALT, 0.75F));
			ink.frame(sx, sy, sx + w, sy + 1.6F, Ink.tone(SALT, 0.75F));
			ink.right(Words.of("map.scale"), this.mx1 - 8.0F, sy - ink.row(SMALL), Ink.tone(SALT, 0.6F), SMALL);
		}
	}

	// --- What is chosen ---------------------------------------------------------------------------------------------------------

	private void choose(String id) {
		this.click();
		this.chosen = id;
		Thing thing = this.thing(id);

		if (thing != null) {
			this.wantX = thing.x;
			this.wantZ = thing.z;
			this.glideFrom("about", 0.0F);
			this.top("about");
		}
	}

	private void about(float x0, float y0, float x1, float y1) {
		Thing thing = this.thing(this.chosen);
		Ink ink = this.ink;
		float in = this.glide("about", 1.0F, 0.16F);
		float foot = y1 - 17.0F;
		boolean ship = this.thing("ship.") != null;

		if (ship) {
			String why = this.why("ship");
			this.button("ship.go", Words.of("map.ship.back"), x0, foot, x1, y1, false, why == null ? () -> this.travel("ship") : null);
			foot -= 5.0F;
		}

		ink.push().pale(in).move(0.0F, (1.0F - in) * 4.0F);

		if (thing == null) {
			this.overview(x0, y0, x1, foot);
		} else {
			switch (thing.kind) {
				case "place" -> this.place(thing, x0, y0, x1, foot);
				case "main", "side" -> this.task(thing, x0, y0, x1, foot);
				default -> this.other(thing, x0, y0, x1, foot);
			}
		}

		ink.pop();
	}

	private float title(String icon, String name, float x0, float x1, float y, int tone) {
		Ink ink = this.ink;
		float r = this.tight() ? 8.0F : 11.0F;
		ink.ring(x0 + r, y + r, r, 0.8F, Ink.tone(tone, 0.8F));
		ink.disc(x0 + r, y + r, r, Ink.tone(tone, 0.16F), Ink.tone(tone, 0.03F));
		Icons.draw(ink, icon, x0 + r * 0.3F, y + r * 0.3F, r * 1.4F, Ink.tone(tone, 1.0F), this.time);
		List<String> rows = ink.split(name, x1 - x0 - r * 2.0F - 6.0F, BODY);
		float ty = y + r - rows.size() * 5.0F + 1.0F;

		for (String row : rows) {
			ink.text(row, x0 + r * 2.0F + 6.0F, ty, Ink.tone(0xFFF0D6, 1.0F), BODY);
			ty += 10.0F;
		}

		return Math.max(y + r * 2.0F, ty) + 5.0F;
	}

	/** Nothing chosen: what matters now. */
	private void overview(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		ListTag quests = this.host.state().getListOrEmpty("quests");
		String tracked = this.host.state().getStringOr("tracked", "");
		float off = this.area("about", x0, y0, x1, y1);
		float y = y0 - off;
		y = this.heading(Words.of("ui.now"), x0, x1 - 4.0F, y + 1.0F) + 1.0F;
		float under = y;

		for (int pass = 0; pass < 2; pass++) {
			for (int i = 0; i < quests.size(); i++) {
				CompoundTag quest = quests.getCompoundOrEmpty(i);
				String id = quest.getStringOr("id", "");
				boolean main = quest.getIntOr("number", 0) > 0;

				if (main != (pass == 0) || quest.getStringOr("stage", "").equals("done") || !quest.contains("goal")) {
					continue;
				}

				String mark = (main ? "main." : "side.") + id;
				List<String> goal = ink.split(Words.of(quest.getStringOr("goal", "")), x1 - x0 - 17.0F, SMALL);
				float high = 11.0F + goal.size() * ink.row(SMALL);
				Thing thing = this.thing(mark);
				boolean at = this.box("row." + mark, x0, y - 2.0F, x1 - 4.0F, y + high, () -> {
					if (thing != null) {
						this.choose(mark);
					} else {
						this.refuse();
					}
				});
				float on = this.lit("row." + mark, at);

				if (on > 0.01F) {
					ink.sweep(x0 - 2.0F, y - 2.0F, x1 - 4.0F, y + high, Ink.tone(LAMP, 0.13F * on), Ink.tone(LAMP, 0.0F));
				}

				int tone = main ? LAMP : TEAL;
				ink.diamond(x0 + 5.0F, y + 4.0F, 4.0F, Ink.tone(tone, id.equals(tracked) ? 1.0F : 0.5F));
				ink.diamond(x0 + 5.0F, y + 4.0F, 1.7F, Ink.tone(0x05181C, 0.95F));
				ink.text(ink.fit(Words.of("quest." + id), x1 - x0 - 18.0F, BODY), x0 + 13.0F, y, Ink.tone(WORDS, 1.0F), BODY);
				float gy = y + 10.5F;

				for (String row : goal) {
					ink.text(row, x0 + 13.0F, gy, Ink.tone(DIM, 1.0F), SMALL);
					gy += ink.row(SMALL);
				}

				y += high + 5.0F;
			}
		}

		if (y == under) {
			// Nothing to be done: one is free.
			y = ink.block(Words.of("map.free"), x0, y, x1 - x0 - 5.0F, Ink.tone(DIM, 1.0F), SMALL) + 4.0F;
		}

		int found = this.set("places").size();
		y = this.heading(Words.of("ui.coast"), x0, x1 - 4.0F, y + 3.0F) + 1.0F;
		ink.text(Words.of("map.found", found, Places.all().size()), x0, y, Ink.tone(WORDS, 0.95F), SMALL);
		y += ink.row(SMALL) + 1.0F;
		this.bar(x0, y, x1 - 5.0F, y + 1.6F, found / (float) Places.all().size(), TEAL);
		y += 7.0F;
		y = ink.block(Words.of("map.choose"), x0, y, x1 - x0 - 5.0F, Ink.tone(DIM, 1.0F), SMALL) + 2.0F;
		this.endArea("about", y);
	}

	private void place(Thing thing, float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		String id = thing.icon;
		String why = this.why(id);
		Places.Place place = Places.of(id);
		float foot = y1 - 17.0F;
		boolean here = "map.travel.here".equals(why);
		this.button("travel", Words.of(here ? "map.here" : "map.travel"), x0, foot, x1, y1, true, why == null ? () -> this.travel(id) : null);

		if (why != null && !here) {
			List<String> rows = ink.split(Words.of(why), x1 - x0, SMALL);
			foot -= rows.size() * ink.row(SMALL) + 3.0F;
			float wy = foot + 1.0F;

			for (String row : rows) {
				ink.text(row, x0, wy, Ink.tone(RUST, 1.0F), SMALL);
				wy += ink.row(SMALL);
			}
		}

		float off = this.area("about", x0, y0, x1, foot - 3.0F);
		float y = y0 - off;
		y = this.title(thing.icon, thing.name, x0, x1 - 4.0F, y, SALT);
		y = ink.block(Words.of(Places.about(id, chart.getBooleanOr("sea", false))), x0, y, x1 - x0 - 5.0F, Ink.tone(WORDS, 0.95F), SMALL) + 5.0F;

		if (place != null && !here) {
			float[] me = this.me();
			double hours = Places.hours(new Vec3(me[0], 0.0, me[1]), place.x(), place.z());
			float hour = (float) chart.getDoubleOr("hour", 12.0);
			float then = (float) ((hour + (chart.getBooleanOr("still", false) ? 0.0 : hours)) % 24.0);
			y = this.fact("clock", Words.of("map.way", length(hours)), x0, x1, y, DIM);
			y = this.fact("next", Words.of("map.arrive", clock(then)), x0, x1, y, DIM);

			if (this.low(id) && VoyageSession.tideAt(then) > 0.3F && !chart.getBooleanOr("still", false)) {
				y = this.fact("fog", Words.of("map.fog"), x0, x1, y, TEAL);
			}
		}

		StringBuilder there = new StringBuilder();

		for (Thing other : this.things) {
			if (other.kind.equals("person") && place != null && nearest(other.x, other.z).equals(id)) {
				there.append(there.isEmpty() ? "" : ", ").append(other.name);
			}
		}

		if (!there.isEmpty()) {
			y = this.fact("person", there.toString(), x0, x1, y + 1.0F, 0xBFE9DF);
		}

		int[] finds = this.host.state().getCompoundOrEmpty("finds").getIntArray(id).orElse(new int[0]);

		if (finds.length == 2 && finds[1] > 0) {
			y = this.fact("finds", Words.of(finds[0] >= finds[1] ? "map.finds.all" : "map.finds", finds[0], finds[1]), x0, x1, y + 1.0F, finds[0] >= finds[1] ? GOOD : DIM);
		}

		this.endArea("about", y);
	}

	private void task(Thing thing, float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		boolean main = thing.kind.equals("main");
		String id = thing.tag.getStringOr("id", "");
		boolean tracked = this.host.state().getStringOr("tracked", "").equals(id);
		this.button("track", Words.of(tracked ? "ui.tracked" : "ui.track"), x0, y1 - 17.0F, x1, y1, true, tracked ? null : () -> {
			this.click();
			this.host.send("track", id, new CompoundTag());
		});
		float off = this.area("about", x0, y0, x1, y1 - 21.0F);
		float y = this.title(main ? "main" : "side", thing.name, x0, x1 - 4.0F, y0 - off, main ? LAMP : TEAL);
		ListTag quests = this.host.state().getListOrEmpty("quests");

		for (int i = 0; i < quests.size(); i++) {
			CompoundTag quest = quests.getCompoundOrEmpty(i);

			if (quest.getStringOr("id", "").equals(id) && quest.contains("goal")) {
				y = ink.block(Words.of(quest.getStringOr("goal", "")), x0, y, x1 - x0 - 5.0F, Ink.tone(WORDS, 1.0F), SMALL) + 4.0F;
			}
		}

		if (thing.tag.getBooleanOr("aboard", false)) {
			y = this.fact("ship", Words.of("map.aboard"), x0, x1, y, DIM);
		} else {
			String near = nearest(thing.x, thing.z);
			boolean known = this.set("places").contains(near);
			y = this.fact(known ? near : "unknown", known ? Words.of("map.near", Words.of("place." + near)) : Words.of("map.nowhere"), x0, x1, y, DIM);
		}

		this.endArea("about", y);
	}

	private void other(Thing thing, float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		float off = this.area("about", x0, y0, x1, y1);
		float y = this.title(thing.kind.equals("hint") ? "unknown" : thing.kind, thing.name, x0, x1 - 4.0F, y0 - off, thing.kind.equals("hint") ? TEAL : 0xF3D9A6);
		String about = thing.kind.equals("offer") ? "quest." + thing.tag.getStringOr("id", "") + ".about" : thing.kind.equals("person") ? "about." + person(thing.tag.getStringOr("id", "")) : "ui.mark." + thing.kind + ".about";

		if (Words.has(about)) {
			y = ink.block(this.withKeys(Words.of(about)), x0, y, x1 - x0 - 5.0F, Ink.tone(WORDS, 0.95F), SMALL) + 4.0F;
		}

		if (thing.kind.equals("offer")) {
			// (Not begun yet: whom to ask, or how else one hears of it.)
			y = this.fact("side", asks(thing.tag), x0, x1, y, TEAL);
		} else if (thing.kind.equals("race")) {
			int best = thing.tag.getIntOr("best", 0);
			y = this.fact("clock", best > 0 ? Words.of("map.race.best", com.phiro.sabercraft.client.voyage.vehicle.RideHud.time(best)) : Words.of("map.race.none"), x0, x1, y, DIM);
		}

		String near = nearest(thing.x, thing.z);

		if (this.set("places").contains(near)) {
			y = this.fact(near, Words.of("place." + near), x0, x1, y, DIM);
		}

		this.endArea("about", y);
	}

	/** Whom to ask for a side quest, or how else one hears of it. */
	static String asks(CompoundTag offer) {
		String who = offer.getStringOr("who", "");
		return who.isEmpty() ? Words.of("map.offer." + offer.getStringOr("quest", offer.getStringOr("id", ""))) : Words.of("map.offer", Words.of("who." + who));
	}

	/** Whom a name is of (a mark tells the name by its key; some have a second one). */
	static String person(String name) {
		String key = name.startsWith("who.") ? name.substring(4) : name;
		return key.contains(".") ? key.substring(0, key.indexOf('.')) : key;
	}

	private float fact(String icon, String words, float x0, float x1, float y, int tone) {
		Icons.draw(this.ink, icon, x0, y - 1.0F, 8.5F, Ink.tone(tone, 1.0F), this.time);
		return Math.max(y + 8.5F, this.ink.block(words, x0 + 12.0F, y, x1 - x0 - 17.0F, Ink.tone(tone == DIM ? WORDS : tone, 0.9F), SMALL)) + 3.0F;
	}

	static String length(double hours) {
		int minutes = (int) Math.round(hours * 12.0) * 5;
		return minutes < 60 ? Words.of("map.minutes", minutes) : minutes % 60 == 0 ? Words.of("map.hours", minutes / 60) : Words.of("map.hours.minutes", minutes / 60, minutes % 60);
	}

	static String nearest(float x, float z) {
		String best = "";
		double least = Double.MAX_VALUE;

		for (Places.Place place : Places.all()) {
			double d = Math.hypot(place.x() - x, place.z() - z) / place.reach();

			if (d < least) {
				least = d;
				best = place.id();
			}
		}

		return best;
	}

	private boolean low(String id) {
		ListTag ways = chart.getListOrEmpty("ways");

		for (int i = 0; i < ways.size(); i++) {
			if (ways.getCompoundOrEmpty(i).getStringOr("id", "").equals(id)) {
				return ways.getCompoundOrEmpty(i).getBooleanOr("low", false);
			}
		}

		return false;
	}

	/** Why one cannot go there now, or null. */
	private @Nullable String why(String id) {
		if (chart.contains("refused")) {
			return chart.getStringOr("refused", "");
		}

		if (id.equals("ship")) {
			return null;
		}

		if (chart.getStringOr("place", "").equals("planet")) {
			Places.Place place = Places.of(id);
			float[] me = this.me();

			if (place != null && Math.hypot(place.x() - me[0], place.z() - me[1]) < 14.0) {
				return "map.travel.here";
			}
		}

		ListTag ways = chart.getListOrEmpty("ways");

		for (int i = 0; i < ways.size(); i++) {
			if (ways.getCompoundOrEmpty(i).getStringOr("id", "").equals(id)) {
				return null;
			}
		}

		return "map.travel.unknown";
	}

	private void travel(String id) {
		this.host.sound("voyage.ui_open", 0.6F, 1.0F);
		this.host.send("travel", id, new CompoundTag());
		this.close();
	}

	// --- Moving it --------------------------------------------------------------------------------------------------------------------

	@Override
	protected String first() {
		return this.chosen.isEmpty() ? this.things.isEmpty() ? "" : this.things.getFirst().id : this.chosen;
	}

	@Override
	protected void back() {
		if (this.chosen.isEmpty()) {
			super.back();
		} else {
			this.chosen = "";
			this.glideFrom("about", 0.0F);
			this.top("about");
			this.tock();
		}
	}

	private void zoom(float turns, float x, float y) {
		float was = this.wantZoom;
		this.wantZoom = Math.clamp(this.wantZoom * (float) Math.pow(1.28, turns), this.farthest(), this.most());
		// (What is under the mouse stays there.)
		float ox = x - (this.mx0 + this.mx1) / 2.0F;
		float oz = y - (this.my0 + this.my1) / 2.0F;
		this.wantX += ox / was - ox / this.wantZoom;
		this.wantZ += oz / was - oz / this.wantZoom;
	}

	@Override
	protected boolean key(int key) {
		switch (key) {
			case GLFW.GLFW_KEY_W -> this.panZ = -1;
			case GLFW.GLFW_KEY_S -> this.panZ = 1;
			case GLFW.GLFW_KEY_A -> this.panX = -1;
			case GLFW.GLFW_KEY_D -> this.panX = 1;
			case GLFW.GLFW_KEY_KP_ADD, GLFW.GLFW_KEY_EQUAL, GLFW.GLFW_KEY_RIGHT_BRACKET, GLFW.GLFW_KEY_E -> this.zoom(1.5F, (this.mx0 + this.mx1) / 2.0F, (this.my0 + this.my1) / 2.0F);
			case GLFW.GLFW_KEY_KP_SUBTRACT, GLFW.GLFW_KEY_MINUS, GLFW.GLFW_KEY_SLASH, GLFW.GLFW_KEY_Q -> this.zoom(-1.5F, (this.mx0 + this.mx1) / 2.0F, (this.my0 + this.my1) / 2.0F);
			default -> {
				return super.key(key);
			}
		}

		return true;
	}

	@Override
	protected void keyUp(int key) {
		switch (key) {
			case GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_S -> this.panZ = 0;
			case GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_D -> this.panX = 0;
			default -> {
			}
		}
	}

	private boolean over(float x, float y) {
		return x >= this.mx0 && x < this.mx1 && y >= this.my0 && y < this.my1;
	}

	@Override
	protected boolean wheel(float x, float y, float turns) {
		if (!this.over(x, y)) {
			return false;
		}

		this.zoom(turns, x, y);
		return true;
	}

	@Override
	protected boolean grab(float x, float y, int button) {
		this.dragging = this.over(x, y);
		this.dragged = 0.0F;
		return this.dragging;
	}

	@Override
	protected void drag(float x, float y, float dx, float dy) {
		if (this.dragging) {
			this.dragged += Math.abs(dx) + Math.abs(dy);
			this.wantX -= dx / this.zoom;
			this.wantZ -= dy / this.zoom;
		}
	}

	@Override
	protected void letGo(float x, float y) {
		if (this.dragging && this.dragged < 2.0F && !this.chosen.isEmpty()) {
			this.back();
		}

		this.dragging = false;
	}
}
