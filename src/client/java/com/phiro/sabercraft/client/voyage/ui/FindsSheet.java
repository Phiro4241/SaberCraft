package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Places;

/**
 * Phase 34: what was found: shells to hear again, datapads to read again, parts, crystals, memory
 * cores, the old lamps, the views; an empty place for each that is still out there. How many each
 * part of the coast still has is said, never where.
 */
final class FindsSheet extends Book {
	private static final List<String> KINDS = List.of("shell", "pad", "part", "crystal", "core", "lamp", "view");
	private static final List<String> CRYSTALS = List.of("blue", "purple", "yellow", "red", "white", "mute");
	private static final int[] GLOW = {0x6FA8FF, 0xC58BFF, 0xFFE07A, 0xFF6A5A, 0xF4F8FF, 0x8A9896};
	private static String kept = "";
	private String chosen = kept;
	/** Since when a shell speaks (below 0: silent). */
	private float speaks = -1.0F;
	/** Which of its lines was begun last. */
	private int said;

	@Override
	protected String id() {
		return "finds";
	}

	static List<String> all(String kind) {
		List<String> out = new ArrayList<>();
		int many = Finds.ALL.getOrDefault(kind, 0);

		for (int i = 1; i <= many; i++) {
			out.add(kind + "." + switch (kind) {
				case "part" -> com.phiro.sabercraft.voyage.Wardrobe.HILTS.get(i);
				case "crystal" -> CRYSTALS.get(i - 1);
				default -> String.valueOf(i);
			});
		}

		return out;
	}

	static String title(String id) {
		return Words.or(switch (id.substring(0, id.indexOf('.'))) {
			case "shell", "pad", "core" -> id + ".title";
			default -> id;
		}, Words.of("ui.find." + id.substring(0, id.indexOf('.'))) + " " + id.substring(id.indexOf('.') + 1));
	}

	private static String icon(String kind) {
		return kind.equals("pad") ? "datapad" : kind;
	}

	private static int glow(String id, int other) {
		return id.startsWith("crystal.") ? GLOW[Math.max(0, CRYSTALS.indexOf(id.substring(8)))] : other;
	}

	@Override
	protected void body() {
		Ink ink = this.ink;
		boolean tight = this.tight();
		Set<String> flags = this.set("flags");
		float mid = this.bx0 + (this.bx1 - this.bx0) * (tight ? 0.56F : 0.58F);
		float off = this.area("slots", this.bx0, this.by0, mid, this.by1);
		float y = this.by0 - off + 1.0F;
		float room = mid - this.bx0 - 8.0F;
		float slot = Math.clamp((room - 11 * 3.0F) / 12.0F, 13.0F, 21.0F);

		for (String kind : KINDS) {
			List<String> all = all(kind);
			long found = all.stream().filter(id -> flags.contains("got." + id)).count();
			ink.engraved(Words.of("ui.finds." + kind), this.bx0, y, Ink.tone(found > 0 ? LAMP : DIM, 0.95F), SMALL, 0.8F);
			ink.right(found + "/" + all.size(), mid - 8.0F, y, Ink.tone(found == all.size() ? GOOD : DIM, 1.0F), SMALL);
			y += ink.row(SMALL) + 1.5F;
			float x = this.bx0;

			for (String id : all) {
				if (x + slot > this.bx0 + room + 1.0F) {
					x = this.bx0;
					y += slot + 3.0F;
				}

				this.slot(id, kind, x, y, slot, flags.contains("got." + id));
				x += slot + 3.0F;
			}

			y += slot + (tight ? 4.0F : 6.0F);
		}

		this.endArea("slots", y);
		ink.down(mid + 1.0F, this.by0 + 2.0F, this.by1 - 2.0F, Ink.tone(SALT, 0.16F));
		float in = this.glide("page", 1.0F, 0.18F);
		ink.push().pale(in).move((1.0F - in) * 5.0F, 0.0F);
		float x0 = mid + (tight ? 9.0F : 16.0F);

		if (this.chosen.isEmpty() || !flags.contains("got." + this.chosen)) {
			this.regions(x0);
		} else {
			this.told(x0);
		}

		ink.pop();
	}

	private void slot(String id, String kind, float x, float y, float s, boolean found) {
		Ink ink = this.ink;
		boolean on = id.equals(this.chosen) && found;

		if (!found) {
			ink.edge(x, y, x + s, y + s, 3.0F, Ink.tone(SALT, 0.13F));
			ink.spot(x + s / 2.0F, y + s / 2.0F, 0.9F, Ink.tone(SALT, 0.20F));
			return;
		}

		boolean at = this.box(id, x, y, x + s, y + s, () -> {
			this.click();
			this.chosen = on ? "" : id;
			kept = this.chosen;
			this.quiet();
			this.glideFrom("page", 0.0F);
			this.top("text");
		});
		float lit = Math.max(this.lit("slot." + id, at || on), 0.0F);
		int tone = glow(id, SALT);
		ink.glass(x, y, x + s, y + s, 3.0F, Ink.tone(tone, 0.10F + 0.10F * lit), Ink.tone(on ? LAMP : TEAL, 0.07F + 0.18F * lit));
		ink.edge(x, y, x + s, y + s, 3.0F, Ink.tone(on || at ? LAMP : SALT, 0.42F + 0.5F * lit));
		float i = s * 0.68F;
		Icons.draw(ink, icon(kind), x + (s - i) / 2.0F, y + (s - i) / 2.0F, i, Ink.tone(Ink.mix(tone, 0xFFEFD0, id.startsWith("crystal.") ? 0.0F : lit), 1.0F), this.time);
	}

	/** How many things each part of the coast still has. */
	private void regions(float x0) {
		Ink ink = this.ink;
		float off = this.area("text", x0, this.by0, this.bx1, this.by1);
		float y = this.heading(Words.of("ui.finds.where"), x0, this.bx1 - 4.0F, this.by0 - off + 1.0F) + 2.0F;
		Set<String> places = this.set("places");
		var finds = this.host.state().getCompoundOrEmpty("finds");
		boolean any = false;

		for (Places.Place place : Places.all()) {
			int[] n = finds.getIntArray(place.id()).orElse(new int[0]);

			if (n.length == 2 && places.contains(place.id())) {
				y = this.region(place.id(), Words.of("place." + place.id()), n, x0, y);
				any = true;
			}
		}

		int[] wilds = finds.getIntArray("wilds").orElse(new int[0]);

		if (wilds.length == 2) {
			y = this.region("unknown", Words.of("ui.finds.wilds"), wilds, x0, y);
			any = true;
		}

		y = ink.block(Words.of(any ? "ui.finds.choose" : "ui.finds.none"), x0, y + 4.0F, this.bx1 - x0 - 6.0F, Ink.tone(DIM, 1.0F), SMALL);
		this.endArea("text", y);
	}

	private float region(String icon, String name, int[] n, float x0, float y) {
		Ink ink = this.ink;
		boolean all = n[0] >= n[1];
		Icons.draw(ink, icon, x0, y - 1.0F, 9.0F, Ink.tone(all ? GOOD : SALT, 0.9F), this.time);
		ink.text(ink.fit(name, this.bx1 - x0 - 46.0F, SMALL), x0 + 13.0F, y, Ink.tone(WORDS, 1.0F), SMALL);
		ink.right(n[0] + "/" + n[1], this.bx1 - 5.0F, y, Ink.tone(all ? GOOD : DIM, 1.0F), SMALL);
		this.bar(x0 + 13.0F, y + ink.row(SMALL), this.bx1 - 5.0F, y + ink.row(SMALL) + 1.0F, n[1] == 0 ? 1.0F : n[0] / (float) n[1], all ? GOOD : TEAL);
		return y + ink.row(SMALL) + 5.0F;
	}

	/** The chosen thing itself. */
	private void told(float x0) {
		Ink ink = this.ink;
		String kind = this.chosen.substring(0, this.chosen.indexOf('.'));
		boolean shell = kind.equals("shell");
		float bottom = this.by1;

		if (shell) {
			bottom -= 21.0F;
			this.button("play", Words.of(this.speaks >= 0.0F ? "ui.shell.stop" : "ui.shell.play"), x0, this.by1 - 17.0F, this.bx1, this.by1, true, () -> {
				this.click();

				if (this.speaks >= 0.0F) {
					this.quiet();
				} else {
					this.speaks = 0.0F;
					this.said = 0;
					this.host.sound("voyage.sea_memory", 0.6F, 1.0F);
					this.top("text");
				}
			});
		}

		float off = this.area("text", x0, this.by0, this.bx1, bottom);
		float y = this.by0 - off + 1.0F;
		int tone = glow(this.chosen, LAMP);
		float r = this.tight() ? 9.0F : 14.0F;
		ink.glow(x0 + r, y + r, r * 2.2F, Ink.tone(tone, 0.22F));
		Icons.draw(ink, icon(kind), x0 + r * 0.2F, y + r * 0.2F, r * 1.6F, Ink.tone(tone, 1.0F), this.time);
		float ty = y + r - 9.0F;
		ink.engraved(Words.of("ui.find." + kind), x0 + r * 2.0F + 6.0F, ty, Ink.tone(DIM, 1.0F), SMALL, 0.6F);
		ty = ink.block(title(this.chosen), x0 + r * 2.0F + 6.0F, ty + ink.row(SMALL), this.bx1 - x0 - r * 2.0F - 12.0F, Ink.tone(0xFFF0D6, 1.0F), BODY);
		y = Math.max(y + r * 2.0F, ty) + 6.0F;

		if (shell) {
			y = this.shell(x0, y);
		} else if (kind.equals("pad")) {
			y = ink.block(Words.of(this.chosen + ".text"), x0, y, this.bx1 - x0 - 6.0F, Ink.tone(WORDS, 1.0F), BODY) + 5.0F;

			if (Words.has(this.chosen + ".hand")) {
				y = ink.block(Words.of(this.chosen + ".hand"), x0 + 5.0F, y, this.bx1 - x0 - 11.0F, Ink.tone(0xFFDDA6, 0.9F), SMALL);
			}
		} else {
			String about = kind.equals("lamp") ? "lamp.lit." + this.chosen.substring(5) : this.chosen + ".about";

			if (Words.has(about)) {
				y = ink.block(Words.of(about), x0, y, this.bx1 - x0 - 6.0F, Ink.tone(WORDS, 1.0F), BODY) + 5.0F;
			}

			if (kind.equals("part") || kind.equals("crystal") && !this.chosen.endsWith("mute")) {
				y = ink.block(Words.of("ui.finds.looks"), x0, y, this.bx1 - x0 - 6.0F, Ink.tone(DIM, 1.0F), SMALL);
			}
		}

		this.endArea("text", y);
	}

	private float shell(float x0, float y) {
		Ink ink = this.ink;
		String n = this.chosen.substring(6);
		int lines = 0;

		while (Words.has("shell." + n + "." + (lines + 1))) {
			lines++;
		}

		if (this.speaks >= 0.0F) {
			this.speaks += this.passed;
		}

		// The voice as a trembling line.
		float wide = this.bx1 - x0 - 8.0F;
		float loud = this.speaks >= 0.0F ? 1.0F : 0.12F;
		float[] wave = new float[2 * 61];

		for (int i = 0; i <= 60; i++) {
			float t = i / 60.0F;
			float swell = (float) (Math.sin(t * Math.PI) * (0.6 + 0.4 * Math.sin(this.time * 2.7 + t * 5.0)));
			wave[i * 2] = x0 + t * wide;
			wave[i * 2 + 1] = y + 5.0F + (float) (Math.sin(t * 38.0 + this.time * 9.0) * 0.6 + Math.sin(t * 91.0 - this.time * 13.0) * 0.4) * 4.5F * swell * loud;
		}

		ink.path(wave, false, 0.8F, Ink.tone(TEAL, 0.35F + 0.5F * loud));
		y += 15.0F;
		ink.text(Words.of("who.shell." + n), x0, y, Ink.tone(0xBFE9DF, 1.0F), SMALL);
		y += ink.row(SMALL) + 2.0F;
		float from = 0.4F;

		for (int i = 1; i <= lines; i++) {
			String key = "shell." + n + "." + i;
			String words = Words.of(key);

			// (Whoever has a recording is heard once more, too.)
			if (this.said < i && this.speaks >= from) {
				this.said = i;
				this.host.voice(key);
			}

			float in = this.speaks < 0.0F ? 0.85F : Math.clamp((this.speaks - from) / 0.7F, 0.0F, 1.0F);
			y = ink.block(words, x0, y, this.bx1 - x0 - 6.0F, Ink.tone(WORDS, in), BODY) + 3.0F;
			from += Math.max(1.6F + words.length() * 0.055F, this.host.spoken(key) + 0.6F);
		}

		if (this.speaks > from + 1.0F) {
			this.quiet();
		}

		return y;
	}

	/** The shell is put down. */
	private void quiet() {
		if (this.speaks >= 0.0F) {
			this.speaks = -1.0F;
			this.host.voice("");
		}
	}

	@Override
	protected void gone() {
		this.quiet();
	}
}
