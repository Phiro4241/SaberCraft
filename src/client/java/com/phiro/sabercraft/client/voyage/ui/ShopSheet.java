package com.phiro.sabercraft.client.voyage.ui;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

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
		float from = tight ? 0.0F : ink.width * 0.30F;
		ink.sweep(0.0F, 0.0F, from + (tight ? 1.0F : 60.0F), ink.height, Ink.tone(0x01080A, (tight ? 0.6F : 0.05F) * in), Ink.tone(0x01080A, 0.6F * in));
		ink.fill(from + (tight ? 1.0F : 60.0F), 0.0F, ink.width, ink.height, Ink.tone(0x01080A, 0.6F * in));
		ink.fall(0.0F, ink.height * 0.7F, ink.width, ink.height, 0, Ink.tone(0x01080A, 0.7F * in));
		float air = tight ? 5.0F : 14.0F;
		float says = tight ? 28.0F : 34.0F;
		float x1 = ink.width - air;
		float w = Math.min(560.0F, x1 - (tight ? air : ink.width * 0.31F));
		float x0 = ink.snap(tight ? air : x1 - w + (1.0F - in) * 24.0F);
		x1 = x0 + w;
		float h = Math.min(400.0F, ink.height - air * 2.0F - says);
		float y0 = ink.snap(Math.max(air, (ink.height - says - h) / 2.0F));
		float y1 = y0 + h;
		this.plate(x0, y0, x1, y1, 8.0F, true);
		float pad = tight ? 9.0F : 15.0F;
		float y = y0 + (tight ? 11.0F : 15.0F);

		// Who trades here, and what is in one's pocket.
		ink.text(ink.fit(Words.of("shop." + trader), w - 110.0F, BODY), x0 + pad, y, Ink.tone(0xFFE7BF, 1.0F), BODY);
		int credits = this.shop.getIntOr("credits", 0);
		this.purse = this.purse < 0.0F ? credits : this.purse + (credits - this.purse) * (1.0F - (float) Math.exp(-this.passed * 7.0F));
		String much = String.valueOf(Math.round(this.purse));
		ink.right(much, x1 - pad, y, Ink.tone(WORDS, 1.0F), BODY);
		Icons.draw(ink, "credits", x1 - pad - ink.width(much, BODY) - 13.0F, y - 1.5F, 10.0F, Ink.tone(LAMP, 1.0F), this.time);
		y += tight ? 13.0F : 16.0F;
		ink.thread(x0 + pad, x1 - pad, y, Ink.tone(SALT, 0.34F));
		y += tight ? 4.0F : 7.0F;
		float bottom = y1 - (tight ? 9.0F : 14.0F);
		float mid = x0 + w * (tight ? 0.52F : 0.54F);
		this.wares(x0 + pad, y, mid, bottom);
		ink.down(mid + 2.0F, y + 1.0F, bottom, Ink.tone(SALT, 0.16F));
		this.one(mid + (tight ? 9.0F : 14.0F), y, x1 - pad, bottom);
		this.said(trader, tight, tight ? x0 + 4.0F : ink.width * 0.08F, tight ? x1 - 4.0F : ink.width * 0.92F);

		if (!tight) {
			this.keys(x1 - 2.0F, y1 + 9.0F, "ESC", Words.of("ui.key.close"));
		}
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

		for (int i = 0; i < wares.size(); i++) {
			CompoundTag ware = wares.getCompoundOrEmpty(i);
			String id = ware.getStringOr("id", "");
			boolean had = ware.getBooleanOr("had", false);
			int price = ware.getIntOr("price", 0);
			float high = 17.0F;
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
			int tone = had ? DIM : price > credits ? Ink.mix(DIM, RUST, 0.25F) : WORDS;
			Icons.draw(ink, ware.getStringOr("icon", ""), x0 + 4.0F, y + 2.0F, 12.0F, Ink.tone(had ? DIM : 0xF3D9A6, had ? 0.6F : 1.0F), this.time);
			String right = had ? "" : String.valueOf(price);
			float rw = had ? 12.0F : ink.width(right, BODY) + 4.0F;
			ink.text(ink.fit(Words.of("ware." + id), x1 - x0 - 26.0F - rw, BODY), x0 + 20.0F, y + 4.0F, Ink.tone(tone, had ? 0.7F : 1.0F), BODY);

			if (had) {
				Icons.draw(ink, "done", x1 - 16.0F, y + 3.0F, 9.0F, Ink.tone(GOOD, 0.8F), this.time);
			} else {
				ink.right(right, x1 - 8.0F, y + 4.0F, Ink.tone(price > credits ? RUST : LAMP, 1.0F), BODY);
			}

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
		int missing = price - this.shop.getIntOr("credits", 0);
		String no = ware.getStringOr("no", "");
		float in = this.glide("page", 1.0F, 0.18F);
		float foot = y1 - 18.0F;
		Runnable buy = had || missing > 0 || !no.isEmpty() ? null : () -> this.host.send("buy", id, new CompoundTag());
		this.holdButton("buy", had ? Words.of("shop.had") : Words.of("shop.buy"), x0, foot, x1, y1, 14, buy);
		String why = had ? "" : !no.isEmpty() ? Words.of(no) : missing > 0 ? Words.of("shop.missing", missing) : "";

		if (!why.isEmpty()) {
			List<String> rows = ink.split(why, x1 - x0, SMALL);
			foot -= rows.size() * ink.row(SMALL) + 3.0F;
			float y = foot;

			for (String row : rows) {
				ink.text(row, x0, y, Ink.tone(no.isEmpty() ? RUST : DIM, 1.0F), SMALL);
				y += ink.row(SMALL);
			}
		}

		ink.push().pale(in).move((1.0F - in) * 5.0F, 0.0F);
		float high = Math.clamp((y1 - y0) * 0.36F, 40.0F, 96.0F);
		ink.glass(x0, y0, x1, y0 + high, 5.0F, Ink.tone(0x0B2C32, 0.85F), Ink.tone(0x041418, 0.9F));
		ink.edge(x0, y0, x1, y0 + high, 5.0F, Ink.tone(SALT, 0.28F));
		float cx = (x0 + x1) / 2.0F;
		float cy = y0 + high / 2.0F;
		ink.glow(cx, cy, high * 0.62F, Ink.tone(LAMP, 0.22F));
		float burst = this.glide("burst", 1.0F, 0.5F);

		if (burst < 0.99F) {
			ink.glow(cx, cy, high * (0.5F + burst), Ink.tone(LAMP, 0.8F * (1.0F - burst)));
		}

		boolean drawn = false;

		if (id.startsWith("hilt.")) {
			drawn = this.host.saber(ink, id.substring(5), this.host.state().getCompoundOrEmpty("worn").getStringOr("blade", "green"), this.time * 40.0F, x0 + 3.0F, y0 + 2.0F, x1 - 3.0F, y0 + high - 2.0F);
		} else if (id.startsWith("outfit.")) {
			drawn = this.host.figure(ink, id.substring(7), x0 + 3.0F, y0 + 2.0F, x1 - 3.0F, y0 + high - 2.0F, this.mx, this.my);
		} else if (id.startsWith("paint.")) {
			LooksSheet.paint(ink, Integer.parseInt(id.substring(6)), cx, cy, high * 0.42F, this.time);
			drawn = true;
		}

		if (!drawn) {
			float s = high * 0.5F;
			Icons.draw(ink, ware.getStringOr("icon", ""), cx - s / 2.0F, cy - s / 2.0F + (float) Math.sin(this.time * 1.4F) * 1.2F, s, Ink.tone(0xFFE4B4, 1.0F), this.time);
		}

		ink.layer();
		float off = this.area("about", x0, y0 + high + 4.0F, x1, foot - 3.0F);
		float y = y0 + high + 6.0F - off;
		y = ink.block(Words.of("ware." + id), x0, y, x1 - x0 - 4.0F, Ink.tone(0xFFF0D6, 1.0F), BODY) + 2.0F;
		y = ink.block(this.withKeys(Words.of("ware." + id + ".about")), x0, y, x1 - x0 - 4.0F, Ink.tone(WORDS, 0.95F), tight ? SMALL : BODY);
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
