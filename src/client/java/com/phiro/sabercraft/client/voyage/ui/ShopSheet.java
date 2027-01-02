package com.phiro.sabercraft.client.voyage.ui;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import com.phiro.sabercraft.voyage.Shops;

/**
 * Phase 34: a trader's wares, laid out beside the trader, who stays in sight and has something to
 * say to everything. What is wanted is held until it is bought.
 */
final class ShopSheet extends Glass {
	private CompoundTag shop;
	private String chosen = "";
	private float saidSince;
	private float purse = -1.0F;

	ShopSheet(CompoundTag shop) {
		this.shop = shop;
	}

	/** The trader answers (bought, or not). */
	void told(CompoundTag tag) {
		if (tag.getIntOr("credits", 0) < this.shop.getIntOr("credits", 0)) {
			this.glideFrom("burst", 0.0F);
		} else {
			this.refuse();
		}

		this.shop = tag;
		this.saidSince = 0.0F;
	}

	@Override
	public boolean blurs() {
		return false;
	}

	private @Nullable CompoundTag ware(String id) {
		ListTag wares = this.shop.getListOrEmpty("wares");

		for (int i = 0; i < wares.size(); i++) {
			if (wares.getCompoundOrEmpty(i).getStringOr("id", "").equals(id)) {
				return wares.getCompoundOrEmpty(i);
			}
		}

		return null;
	}

	@Override
	protected void draw() {
		Ink ink = this.ink;
		boolean tight = this.tight();
		String trader = this.shop.getStringOr("trader", "");
		float in = this.opening(0.0F, 0.3F);
		this.saidSince += this.passed;
		// The trader's side stays clear, the wares' side darkens.
		float from = tight ? 0.0F : ink.width * 0.22F;
		ink.sweep(0.0F, 0.0F, from + (tight ? 1.0F : 60.0F), ink.height, Ink.tone(0x01080A, (tight ? 0.6F : 0.05F) * in), Ink.tone(0x01080A, 0.6F * in));
		ink.fill(from + (tight ? 1.0F : 60.0F), 0.0F, ink.width, ink.height, Ink.tone(0x01080A, 0.6F * in));
		ink.fall(0.0F, ink.height * 0.7F, ink.width, ink.height, 0, Ink.tone(0x01080A, 0.7F * in));
		float air = tight ? 5.0F : 14.0F;
		float says = tight ? 28.0F : 34.0F;
		float x1 = ink.width - air;
		float w = Math.min(600.0F, x1 - (tight ? air : ink.width * 0.23F));
		float x0 = ink.snap(tight ? air : x1 - w + (1.0F - in) * 24.0F);
		x1 = x0 + w;
		float h = Math.min(430.0F, ink.height - air - says - (tight ? air : 8.0F));
		float y0 = ink.snap(Math.max(tight ? air : 8.0F, (ink.height - says - h) / 2.0F));
		float y1 = y0 + h;
		this.plate(x0, y0, x1, y1, 8.0F, true);
		float pad = tight ? 9.0F : 15.0F;
		float y = y0 + (tight ? 11.0F : 15.0F);

		// Who trades here, and what one has.
		int credits = this.shop.getIntOr("credits", 0);
		this.purse = this.purse < 0.0F ? credits : this.purse + (credits - this.purse) * (1.0F - (float) Math.exp(-this.passed * 7.0F));
		float have = this.coins(Math.round(this.purse), x1 - pad, y, WORDS);
		String purse = Words.of("shop.purse");
		float room = have - 5.0F - ink.width(purse, SMALL);

		if (!tight) {
			ink.text(purse, room, y + 1.5F, Ink.tone(DIM, 1.0F), SMALL);
		}

		ink.text(ink.fit(Words.of("shop." + trader), (tight ? have : room) - x0 - pad - 8.0F, BODY), x0 + pad, y, Ink.tone(0xFFE7BF, 1.0F), BODY);
		y += tight ? 13.0F : 16.0F;
		ink.thread(x0 + pad, x1 - pad, y, Ink.tone(SALT, 0.34F));
		y += tight ? 4.0F : 7.0F;
		float bottom = y1 - (tight ? 9.0F : 14.0F);
		float mid = x0 + w * (tight ? 0.50F : w > 480.0F ? 0.41F : 0.47F);
		this.wares(x0 + pad, y, mid, bottom);
		ink.down(mid + 2.0F, y + 1.0F, bottom, Ink.tone(SALT, 0.16F));
		this.one(mid + (tight ? 9.0F : 13.0F), y, x1 - pad, bottom);
		this.said(trader, tight, tight ? x0 + 4.0F : ink.width * 0.08F, tight ? x1 - 4.0F : ink.width * 0.92F);

		if (!tight) {
			this.keys(x1 - 2.0F, y1 + 5.0F, "ESC", Words.of("ui.key.close"));
		}
	}

	/** A sum with its coin, written up to x1. Returns where it begins. */
	private float coins(int much, float x1, float y, int tone) {
		String words = String.valueOf(much);
		this.ink.right(words, x1, y, Ink.tone(tone, 1.0F), BODY);
		float x = x1 - this.ink.width(words, BODY) - 13.0F;
		Icons.draw(this.ink, "credits", x, y - 1.5F, 10.0F, Ink.tone(LAMP, 1.0F), this.time);
		return x;
	}

	/** What can be put on: outfit, hilt, paint; null: it works as soon as it is bought. */
	private static String @Nullable [] looks(String id) {
		for (String what : new String[] {"outfit", "hilt", "paint"}) {
			if (id.startsWith(what + ".")) {
				return new String[] {what, id.substring(what.length() + 1)};
			}
		}

		return null;
	}

	/** Whether it is worn (the saber's hilt, the speeder's paint) now. */
	private boolean worn(String id) {
		String[] looks = looks(id);
		return looks != null && this.host.state().getCompoundOrEmpty("worn").getStringOr(looks[0], "").equals(looks[1]);
	}

	private void wear(String what, String which) {
		this.host.sound("voyage.ui_note", 0.4F, 1.15F);
		this.host.send("wear", what + ":" + which, new CompoundTag());
		// (Shown at once; the server says the same a moment later.)
		CompoundTag worn = this.host.state().getCompoundOrEmpty("worn");
		worn.putString(what, which);
		this.host.state().put("worn", worn);
		this.glideFrom("burst", 0.35F);
	}

	private void wares(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		ListTag wares = this.shop.getListOrEmpty("wares");

		if (wares.isEmpty()) {
			ink.block(Words.of("shop.nothing"), x0, y0 + 6.0F, x1 - x0 - 6.0F, Ink.tone(DIM, 1.0F), BODY);
			return;
		}

		if (this.ware(this.chosen) == null) {
			this.chosen = wares.getCompoundOrEmpty(0).getStringOr("id", "");
		}

		float off = this.area("wares", x0, y0, x1, y1);
		float y = y0 - off;
		int credits = this.shop.getIntOr("credits", 0);
		String group = "";

		for (int i = 0; i < wares.size(); i++) {
			CompoundTag ware = wares.getCompoundOrEmpty(i);
			String id = ware.getStringOr("id", "");
			boolean had = ware.getBooleanOr("had", false);
			int price = ware.getIntOr("price", 0);

			// What the following is for.
			if (!Shops.group(id).equals(group)) {
				y += group.isEmpty() ? 1.0F : 3.0F;
				group = Shops.group(id);
				ink.text(ink.fit(Words.of("shop.group." + group), x1 - x0 - 8.0F, SMALL), x0 + 1.0F, y, Ink.tone(EMBER, 1.0F), SMALL);
				y += ink.row(SMALL) + 1.5F;
			}

			float high = wares.size() > 7 && y1 - y0 < 190.0F ? 15.5F : 18.0F;
			boolean at = this.box("ware." + id, x0, y, x1 - 4.0F, y + high, () -> {
				if (!this.chosen.equals(id)) {
					this.click();
					this.chosen = id;
					this.glideFrom("page", 0.0F);
				}
			});
			boolean on = id.equals(this.chosen);
			float lit = this.lit("on." + id, on);
			float near = this.lit("at." + id, at);
			ink.sweep(x0, y, x1 - 4.0F, y + high - 1.0F, Ink.tone(LAMP, 0.17F * lit + 0.08F * near), Ink.tone(LAMP, 0.02F * lit));
			ink.fill(x0, y, x0 + 1.2F, y + high - 1.0F, Ink.tone(LAMP, lit));

			if (!WarePicture.draw(ink, id, x0 + 11.0F, y + high / 2.0F - 0.5F, high * 0.39F, 0.0F)) {
				Icons.draw(ink, ware.getStringOr("icon", ""), x0 + 5.0F, y + high / 2.0F - 6.5F, 12.0F, Ink.tone(0xF3D9A6, 1.0F), this.time);
			}

			float right = x1 - 8.0F;

			if (had) {
				Icons.draw(ink, "done", right - 8.0F, y + high / 2.0F - 5.5F, 9.0F, Ink.tone(GOOD, 0.9F), this.time);
				right -= 12.0F;

				if (this.worn(id)) {
					this.lamp(right - 1.0F, y + high / 2.0F - 1.0F, 1.7F, 1.0F);
					right -= 6.0F;
				}
			} else {
				String much = String.valueOf(price);
				ink.right(much, right, y + high / 2.0F - 4.5F, Ink.tone(price > credits ? RUST : LAMP, 1.0F), BODY);
				right -= ink.width(much, BODY) + 4.0F;
			}

			String name = Words.of("ware." + id);
			float wide = right - x0 - 22.0F;
			float size = ink.width(name, BODY) > wide ? SMALL : BODY;
			ink.text(ink.fit(name, wide, size), x0 + 22.0F, y + high / 2.0F - (size == BODY ? 4.5F : 3.5F), Ink.tone(on || at ? 0xFFF3DC : had ? Ink.mix(WORDS, DIM, 0.4F) : WORDS, 1.0F), size);
			y += high;
		}

		this.endArea("wares", y);
	}

	private void one(float x0, float y0, float x1, float y1) {
		CompoundTag ware = this.ware(this.chosen);

		if (ware == null) {
			return;
		}

		Ink ink = this.ink;
		boolean tight = this.tight();
		String id = this.chosen;
		boolean had = ware.getBooleanOr("had", false);
		int price = ware.getIntOr("price", 0);
		int credits = this.shop.getIntOr("credits", 0);
		int missing = price - credits;
		String no = ware.getStringOr("no", "");
		String[] looks = looks(id);
		float in = this.glide("page", 1.0F, 0.18F);
		float foot = y1 - 18.0F;

		if (had && looks != null) {
			// It is one's own: put it on, or take it off again.
			boolean on = this.worn(id);
			String what = looks[0];
			String which = on ? switch (what) {
				case "hilt" -> "sentinel";
				case "paint" -> "0";
				default -> "";
			} : looks[1];
			this.button("wear", Words.of("shop." + what + (on ? ".off" : ".on")), x0, foot, x1, y1, !on, () -> this.wear(what, which));
			foot -= 13.0F;
			Icons.draw(ink, "done", x0, foot, 8.0F, Ink.tone(GOOD, 0.9F), this.time);
			ink.text(ink.fit(Words.of(on ? "shop." + what + ".worn" : "shop.had"), x1 - x0 - 12.0F, SMALL), x0 + 11.0F, foot + 1.0F, Ink.tone(GOOD, 1.0F), SMALL);
		} else if (had) {
			this.button("buy", Words.of("shop.had"), x0, foot, x1, y1, false, null);
			foot -= 2.0F;
		} else {
			Runnable buy = missing > 0 || !no.isEmpty() ? null : () -> this.host.send("buy", id, new CompoundTag());
			this.holdButton("buy", Words.of("shop.buy"), x0, foot, x1, y1, 14, buy);
			String why = !no.isEmpty() ? Words.of(no) : missing > 0 ? Words.of("shop.missing", missing) : Words.of("shop.left", credits - price);
			List<String> rows = ink.split(why, x1 - x0, SMALL);
			foot -= rows.size() * ink.row(SMALL) + 3.0F;
			float y = foot;

			for (String row : rows) {
				ink.text(row, x0, y, Ink.tone(no.isEmpty() && missing > 0 ? RUST : DIM, 1.0F), SMALL);
				y += ink.row(SMALL);
			}

			foot -= 12.0F;
			ink.text(Words.of("shop.price"), x0, foot + 1.0F, Ink.tone(WORDS, 1.0F), BODY);
			this.coins(price, x1, foot + 1.0F, missing > 0 ? RUST : 0xFFE7BF);
		}

		ink.thread(x0, x1, foot - 3.0F, Ink.tone(SALT, 0.22F));
		foot -= 6.0F;
		ink.push().pale(in).move((1.0F - in) * 5.0F, 0.0F);
		boolean clothes = looks != null && looks[0].equals("outfit");
		// (Clothes want to be seen from head to foot: beside the words where there is room.)
		boolean beside = clothes && x1 - x0 > 136.0F;
		float px1 = beside ? x0 + (x1 - x0) * (x1 - x0 > 210.0F ? 0.46F : 0.43F) : x1;
		float py1 = beside ? foot : y0 + Math.clamp((foot - y0) * (clothes ? 0.60F : 0.38F), 36.0F, clothes ? 190.0F : 110.0F);
		ink.glass(x0, y0, px1, py1, 5.0F, Ink.tone(0x0B2C32, 0.85F), Ink.tone(0x041418, 0.9F));
		ink.edge(x0, y0, px1, py1, 5.0F, Ink.tone(SALT, 0.28F));
		float cx = (x0 + px1) / 2.0F;
		float cy = (y0 + py1) / 2.0F;
		float high = Math.min(py1 - y0, px1 - x0);
		ink.glow(cx, cy, high * 0.62F, Ink.tone(LAMP, 0.16F));
		float burst = this.glide("burst", 1.0F, 0.5F);

		if (burst < 0.99F) {
			ink.glow(cx, cy, high * (0.5F + burst * 0.5F), Ink.tone(LAMP, 0.8F * (1.0F - burst)));
		}

		boolean drawn = false;

		if (looks != null && looks[0].equals("hilt")) {
			drawn = this.host.saber(ink, looks[1], this.host.state().getCompoundOrEmpty("worn").getStringOr("blade", "green"), this.time * 40.0F, x0 + 3.0F, y0 + 2.0F, px1 - 3.0F, py1 - 2.0F);
		} else if (clothes) {
			float floor = py1 - 12.0F;
			ink.push().move(cx, floor).scale(1.0F, 0.26F);
			ink.disc(0.0F, 0.0F, high * 0.34F, Ink.tone(TEAL, 0.30F), Ink.tone(TEAL, 0.05F));
			ink.ring(0.0F, 0.0F, high * 0.34F, 1.6F, Ink.tone(TEAL, 0.5F));
			ink.pop();
			drawn = this.host.figure(ink, looks[1], x0 + 3.0F, y0 + 2.0F, px1 - 3.0F, py1 - 3.0F, this.mx, this.my);
		}

		if (!drawn && !WarePicture.draw(ink, id, cx, cy, high * 0.36F, this.time)) {
			float s = high * 0.5F;
			Icons.draw(ink, ware.getStringOr("icon", ""), cx - s / 2.0F, cy - s / 2.0F, s, Ink.tone(0xFFE4B4, 1.0F), this.time);
		}

		ink.layer();
		float ax = beside ? px1 + (x1 - x0 > 210.0F ? 9.0F : 6.0F) : x0;
		float ay = beside ? y0 : py1 + 5.0F;
		float off = this.area("about", ax, ay, x1, foot - 1.0F);
		float y = ay + 1.0F - off;
		float wide = x1 - ax - 4.0F;
		float size = tight || x1 - x0 < (beside ? 210.0F : 190.0F) ? SMALL : BODY;
		String name = Words.of("ware." + id);
		y = ink.block(name, ax, y, wide, Ink.tone(0xFFF0D6, 1.0F), ink.width(name, BODY) > wide && !name.contains(" ") ? SMALL : BODY) + 2.0F;
		y = ink.block(this.withKeys(Words.of("ware." + id + ".about")), ax, y, wide, Ink.tone(WORDS, 0.95F), size) + 3.0F;
		String how = "shop.how." + Shops.use(id);

		if (Words.has(how)) {
			y = ink.block(this.withKeys(Words.of(how)), ax, y, wide, Ink.tone(Ink.mix(TEAL, 0xFFFFFF, 0.55F), 0.95F), size);
		}

		this.endArea("about", y);
		ink.pop();
	}

	/** What the trader says, below everything, as in a conversation. */
	private void said(String trader, boolean tight, float x0, float x1) {
		Ink ink = this.ink;
		String words = Words.of(this.shop.getStringOr("says", ""));
		float size = BODY;
		List<String> rows = ink.split(words, Math.min(x1 - x0, 460.0F), size);
		float in = Math.min(1.0F, this.saidSince / 0.25F);
		float y = ink.height - (tight ? 4.0F : 10.0F) - rows.size() * 10.0F;
		float cx = (x0 + x1) / 2.0F;

		for (String row : rows) {
			ink.middle(row, cx + 0.5F, y + 0.7F, Ink.tone(0x000000, 0.8F * in), size);
			ink.middle(row, cx, y, Ink.tone(WORDS, in), size);
			y += 10.0F;
		}
	}
}
