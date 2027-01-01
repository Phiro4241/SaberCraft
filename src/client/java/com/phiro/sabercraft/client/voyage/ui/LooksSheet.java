package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.nbt.CompoundTag;

import com.phiro.sabercraft.voyage.Wardrobe;

/**
 * Phase 34: how one looks: the hilt and the blade of the saber, clothes, the paint of the speeder,
 * from what was found and bought. Everything can be changed back at any time.
 */
final class LooksSheet extends Book {
	private static final int[] BLADES = {0x7CF29A, 0x6FA8FF, 0xC58BFF, 0xFFE07A, 0xFF5A4A, 0xF4F8FF};
	private static final int[][] PAINTS = {{0x5E8C86, 0xE2B25A}, {0xB4553C, 0xE8D8B8}, {0xD8A83E, 0x3E4A52}, {0x5A78A8, 0xE4E0D0}, {0x7E9A58, 0xD8C08A}, {0x8A5A86, 0xE6C070}, {0xD6D2C4, 0xB4553C},
			{0x3C4046, 0xC8502E}, {0x46586A, 0x7CE0D0}};
	/** What the mouse rests on is shown at once. */
	private String shownHilt = "";
	private String shownBlade = "";
	private String shownOutfit = "";

	@Override
	protected String id() {
		return "looks";
	}

	private String worn(String what) {
		return this.host.state().getCompoundOrEmpty("worn").getStringOr(what, switch (what) {
			case "hilt" -> "sentinel";
			case "blade" -> "green";
			case "paint" -> "0";
			default -> "";
		});
	}

	private void wear(String what, String which) {
		this.host.sound("voyage.ui_note", 0.4F, 1.15F);
		this.host.send("wear", what + ":" + which, new CompoundTag());
		// (Shown at once; the server says the same a moment later.)
		CompoundTag worn = this.host.state().getCompoundOrEmpty("worn");
		worn.putString(what, which);
		this.host.state().put("worn", worn);
	}

	@Override
	protected void body() {
		Ink ink = this.ink;
		boolean tight = this.tight();
		Set<String> flags = this.set("flags");
		float mid = this.bx0 + (this.bx1 - this.bx0) * (tight ? 0.60F : 0.58F);
		String hilt = this.worn("hilt");
		String blade = this.worn("blade");
		String outfit = this.worn("outfit");
		this.shownHilt = hilt;
		this.shownBlade = blade;
		this.shownOutfit = outfit;
		float off = this.area("list", this.bx0, this.by0, mid - 6.0F, this.by1);
		float y = this.by0 - off;
		float x1 = mid - 14.0F;

		List<String[]> outfits = new ArrayList<>();
		int more = 0;

		for (String id : Wardrobe.OUTFITS) {
			if (Wardrobe.owns(flags::contains, "outfit", id)) {
				outfits.add(new String[] {id, Words.of(id.isEmpty() ? "ui.looks.own" : "ware.outfit." + id)});
			} else {
				more++;
			}
		}

		y = this.choice("outfit", outfits, more, outfit, x1, y);

		// Blades: small lights in a row.
		y = this.heading(Words.of("ui.looks.blade"), this.bx0, x1, y + 2.0F) + 1.0F;
		float x = this.bx0;

		for (int i = 0; i < Wardrobe.BLADES.size(); i++) {
			String id = Wardrobe.BLADES.get(i);
			boolean own = Wardrobe.owns(flags::contains, "blade", id);
			boolean at = own && this.box("blade." + id, x, y, x + 24.0F, y + 15.0F, () -> this.wear("blade", id));
			this.slip("b." + id, x, y, x + 24.0F, y + 15.0F, id.equals(blade), own, at, 0.0F);

			if (own) {
				int c = BLADES[i];
				ink.line(x + 5.0F, y + 7.5F, x + 19.0F, y + 7.5F, 6.0F, Ink.tone(c, 0.25F));
				ink.line(x + 5.0F, y + 7.5F, x + 19.0F, y + 7.5F, 3.0F, Ink.tone(c, 0.8F));
				ink.line(x + 5.5F, y + 7.5F, x + 18.5F, y + 7.5F, 1.2F, Ink.tone(0xFFFFFF, 0.95F));
			} else {
				Icons.draw(ink, "lock", x + 8.0F, y + 3.0F, 8.0F, Ink.tone(DIM, 0.6F), this.time);
			}

			if (at) {
				this.shownBlade = id;
			}

			x += 28.0F;
		}

		y += 20.0F;
		List<String[]> hilts = new ArrayList<>();
		more = 0;

		for (String id : Wardrobe.HILTS) {
			if (Wardrobe.owns(flags::contains, "hilt", id)) {
				hilts.add(new String[] {id, Words.of("part." + id)});
			} else {
				more++;
			}
		}

		y = this.choice("hilt", hilts, more, hilt, x1, y);

		if (flags.contains("has.speeder")) {
			y = this.heading(Words.of("ui.looks.paint"), this.bx0, x1, y + 2.0F) + 1.0F;
			x = this.bx0;

			for (int i = 0; i < Wardrobe.PAINTS; i++) {
				String id = String.valueOf(i);
				boolean own = Wardrobe.owns(flags::contains, "paint", id);
				boolean on = this.worn("paint").equals(id);

				if (x + 18.0F > x1) {
					x = this.bx0;
					y += 19.0F;
				}

				boolean at = own && this.box("paint." + id, x, y, x + 17.0F, y + 15.0F, () -> this.wear("paint", id));
				this.slip("p." + id, x, y, x + 17.0F, y + 15.0F, on, own, at, 0.0F);

				if (own) {
					ink.glass(x + 3.5F, y + 3.5F, x + 13.5F, y + 11.5F, 2.0F, Ink.tone(PAINTS[i][0], 1.0F), Ink.tone(Ink.mix(PAINTS[i][0], 0, 0.3F), 1.0F));
					ink.fill(x + 3.5F, y + 7.0F, x + 13.5F, y + 9.0F, Ink.tone(PAINTS[i][1], 1.0F));
				} else {
					Icons.draw(ink, "lock", x + 4.5F, y + 3.0F, 8.0F, Ink.tone(DIM, 0.6F), this.time);
				}

				x += 20.0F;
			}

			y += 19.0F;
		}

		this.endArea("list", y);
		this.shown(mid);
	}

	/** The speeder from the side in one of its paints, humming a little above the ground. */
	static void paint(Ink ink, int number, float x, float y, float s, float time) {
		int main = Ink.tone(PAINTS[Math.floorMod(number, PAINTS.length)][0], 1.0F);
		int second = Ink.tone(PAINTS[Math.floorMod(number, PAINTS.length)][1], 1.0F);
		int dark = Ink.mix(main, 0xFF061014, 0.55F);
		ink.push().move(x, y + (float) Math.sin(time * 2.1F) * s * 0.05F).scale(s / 10.0F);
		ink.push().move(0.0F, 7.0F).scale(1.0F, 0.2F);
		ink.disc(0.0F, 0.0F, 14.0F, Ink.tone(0x000000, 0.5F), 0);
		ink.pop();
		ink.glow(-13.0F, 1.6F, 5.0F + (float) Math.sin(time * 21.0F) * 0.6F, Ink.tone(LAMP, 0.7F));
		// Keel, hull, cowl.
		ink.area(new float[] {-12.0F, 0.4F, 14.0F, -0.6F, 9.0F, 3.0F, -9.0F, 3.6F}, dark);
		ink.area(new float[] {-12.6F, -1.6F, -3.0F, -2.6F, 9.0F, -2.2F, 17.0F, -0.6F, 9.0F, 1.2F, -12.0F, 1.4F}, main);
		ink.quad(-12.5F, -0.6F, second, 13.0F, -1.2F, second, 12.4F, -0.3F, second, -12.4F, 0.4F, second);
		ink.area(new float[] {1.0F, -2.4F, 3.0F, -4.8F, 6.0F, -4.4F, 8.6F, -2.2F}, Ink.mix(main, 0xFFFFFFFF, 0.14F));
		ink.line(2.2F, -4.6F, 0.4F, -6.4F, 0.7F, Ink.tone(SALT, 0.9F));
		ink.line(0.4F, -6.4F, -0.8F, -6.0F, 0.7F, Ink.tone(SALT, 0.9F));
		// Seat, the engines at the tail, a lamp in front.
		ink.area(new float[] {-7.0F, -2.2F, -6.4F, -3.8F, -0.6F, -3.4F, 0.4F, -2.4F}, Ink.tone(0x3A2A20, 1.0F));
		ink.fill(-14.6F, 0.2F, -7.0F, 3.0F, Ink.tone(0x4A585A, 1.0F));
		ink.fill(-14.6F, 0.2F, -13.4F, 3.0F, Ink.tone(0x232D2F, 1.0F));
		ink.fill(-10.4F, 0.2F, -9.8F, 3.0F, second);
		ink.spot(14.6F, -0.8F, 0.8F, Ink.tone(0xFFF0C8, 1.0F));
		ink.glow(14.6F, -0.8F, 4.0F, Ink.tone(LAMP, 0.5F));
		ink.pop();
	}

	/** Names to choose from, as many beside each other as there is room for. */
	private float choice(String what, List<String[]> all, int more, String worn, float x1, float y) {
		Ink ink = this.ink;
		y = this.heading(Words.of("ui.looks." + what), this.bx0, x1, y + 2.0F) + 1.0F;
		int across = x1 - this.bx0 > 210.0F ? 2 : 1;
		float w = (x1 - this.bx0 - (across - 1) * 4.0F) / across;

		for (int i = 0; i < all.size(); i++) {
			String id = all.get(i)[0];
			float x = this.bx0 + i % across * (w + 4.0F);
			boolean on = id.equals(worn);
			boolean at = this.box(what + "." + id, x, y, x + w, y + 14.0F, () -> this.wear(what, id));
			this.slip(what + id, x, y, x + w, y + 14.0F, on, true, at, 0.0F);
			ink.text(ink.fit(all.get(i)[1], w - 20.0F, BODY), x + 6.0F, y + 3.0F, Ink.tone(on ? 0xFFE7BF : WORDS, 1.0F), BODY);

			if (on) {
				this.lamp(x + w - 7.0F, y + 7.0F, 1.7F, 1.0F);
			}

			if (at) {
				if (what.equals("hilt")) {
					this.shownHilt = id;
				} else {
					this.shownOutfit = id;
				}
			}

			if (i % across == across - 1 || i == all.size() - 1) {
				y += 17.0F;
			}
		}

		if (more > 0) {
			ink.text(Words.of("ui.looks.more." + what, more), this.bx0 + 2.0F, y + 1.0F, Ink.tone(DIM, 1.0F), SMALL);
			y += ink.row(SMALL) + 3.0F;
		}

		return y;
	}

	/** The saber and the player as they would look. */
	private void shown(float x0) {
		Ink ink = this.ink;
		float x1 = this.bx1;
		float split = this.by0 + (this.by1 - this.by0) * 0.36F;
		ink.glass(x0, this.by0, x1, split - 3.0F, 5.0F, Ink.tone(0x0B2C32, 0.8F), Ink.tone(0x041418, 0.88F));
		ink.edge(x0, this.by0, x1, split - 3.0F, 5.0F, Ink.tone(SALT, 0.28F));
		int glow = BLADES[Math.max(0, Wardrobe.BLADES.indexOf(this.shownBlade))];
		ink.glow((x0 + x1) / 2.0F, (this.by0 + split) / 2.0F, (split - this.by0) * 0.8F, Ink.tone(glow, 0.20F));

		if (!this.host.saber(ink, this.shownHilt, this.shownBlade, this.time * 40.0F, x0 + 3.0F, this.by0 + 2.0F, x1 - 3.0F, split - 11.0F - ink.row(SMALL))) {
			Icons.draw(ink, "part", (x0 + x1) / 2.0F - 10.0F, (this.by0 + split) / 2.0F - 11.0F, 20.0F, Ink.tone(glow, 1.0F), this.time);
		}

		ink.layer();
		ink.middle(ink.fit(Words.of("part." + this.shownHilt), x1 - x0 - 8.0F, SMALL), (x0 + x1) / 2.0F, split - 5.0F - ink.row(SMALL), Ink.tone(WORDS, 0.95F), SMALL);
		ink.glass(x0, split, x1, this.by1, 5.0F, Ink.tone(0x0B2C32, 0.8F), Ink.tone(0x041418, 0.88F));
		ink.edge(x0, split, x1, this.by1, 5.0F, Ink.tone(SALT, 0.28F));
		float cx = (x0 + x1) / 2.0F;
		float foot = this.by1 - 14.0F - ink.row(SMALL);

		// A disc of light to stand on.
		ink.push().move(cx, foot).scale(1.0F, 0.26F);
		ink.disc(0.0F, 0.0F, 34.0F, Ink.tone(TEAL, 0.30F), Ink.tone(TEAL, 0.05F));
		ink.ring(0.0F, 0.0F, 34.0F, 2.0F, Ink.tone(TEAL, 0.5F));
		ink.ring(0.0F, 0.0F, 28.0F, 1.4F, Ink.tone(LAMP, 0.4F));
		ink.pop();

		if (!this.host.figure(ink, this.shownOutfit, x0 + 4.0F, split + 3.0F, x1 - 4.0F, foot + 8.0F, this.mx, this.my)) {
			Icons.draw(ink, "person", cx - 16.0F, foot - 34.0F, 32.0F, Ink.tone(SALT, 0.8F), this.time);
		}

		ink.layer();
		ink.middle(ink.fit(Words.of(this.shownOutfit.isEmpty() ? "ui.looks.own" : "ware.outfit." + this.shownOutfit), x1 - x0 - 8.0F, SMALL), cx, this.by1 - 3.0F - ink.row(SMALL), Ink.tone(WORDS, 0.95F), SMALL);
	}
}
