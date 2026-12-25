package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;

import com.phiro.sabercraft.voyage.Skills;

/**
 * Phase 34: what one can do, as a small chart of stars: what the way has taught, and round it what
 * can be learnt with resonance. The chosen one shows itself moving. Below, what one carries.
 */
final class AbilitiesSheet extends Book {
	private static String kept = "skill.focus";
	private static @Nullable CompoundTag answer;
	private String chosen = kept;
	private String said = "";

	@Override
	protected String id() {
		return "abilities";
	}

	/** What the server says of the learning. */
	static void learnt(CompoundTag tag) {
		answer = tag;
	}

	private boolean known(Set<String> flags, String id) {
		return "skill.focus".equals(id) || flags.contains(id);
	}

	@Override
	protected void body() {
		Ink ink = this.ink;
		boolean tight = this.tight();
		Set<String> flags = this.set("flags");
		float mid = this.bx0 + (this.bx1 - this.bx0) * (tight ? 0.56F : 0.60F);
		float gear = tight ? 24.0F : 34.0F;

		if (answer != null) {
			this.said = answer.getStringOr("refused", "");
			answer = null;

			if (this.said.isEmpty()) {
				this.glideFrom("burst", 0.0F);
			} else {
				this.refuse();
			}
		}

		this.sky(flags, this.bx0, this.by0, mid - 6.0F, this.by1 - gear);
		this.gear(flags, this.bx0, this.by1 - gear + 5.0F, mid - 6.0F);
		ink.down(mid + 1.0F, this.by0 + 2.0F, this.by1 - 2.0F, Ink.tone(SALT, 0.16F));
		this.told(flags, mid + (tight ? 9.0F : 16.0F));
	}

	private void sky(Set<String> flags, float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		float in = 13.0F;

		// Faint stars, and rings as on the back of an old instrument.
		for (int i = 0; i < 70; i++) {
			float x = x0 + part(i * 2 + 500) * (x1 - x0);
			float y = y0 + part(i * 2 + 501) * (y1 - y0);
			float beat = 0.6F + 0.4F * (float) Math.sin(this.time * (0.6F + part(i) * 1.4F) + i);
			ink.diamond(x, y, 0.4F + part(i + 900) * 0.6F, Ink.tone(SALT, 0.28F * beat));
		}

		float cx = (x0 + x1) / 2.0F;
		float cy = y0 + (y1 - y0) * 0.52F;
		ink.clip(x0, y0, x1, y1);

		for (int i = 1; i <= 3; i++) {
			float r = (y1 - y0) * 0.21F * i + 6.0F;
			ink.ring(cx, cy, r, 0.5F, Ink.tone(TEAL, 0.16F));
			double a = this.time * (0.10 - i * 0.022) + i * 2.1;
			ink.spot(cx + r * (float) Math.cos(a), cy + r * (float) Math.sin(a), 0.9F, Ink.tone(TEAL, 0.5F));
		}

		ink.unclip();

		for (Skills.Skill skill : Skills.all()) {
			Skills.Skill from = Skills.of(skill.from());

			if (from != null) {
				boolean had = this.known(flags, skill.id());
				boolean can = this.known(flags, from.id());
				float ax = x0 + in + from.x() * (x1 - x0 - in * 2.0F);
				float ay = y0 + in + from.y() * (y1 - y0 - in * 2.0F);
				float bx = x0 + in + skill.x() * (x1 - x0 - in * 2.0F);
				float by = y0 + in + skill.y() * (y1 - y0 - in * 2.0F);
				ink.line(ax, ay, bx, by, had ? 1.1F : 0.7F, Ink.tone(had ? LAMP : TEAL, had ? 0.75F : can ? 0.40F : 0.15F));

				if (can && !had) {
					float t = this.time * 0.4F % 1.0F;
					ink.spot(ax + (bx - ax) * t, ay + (by - ay) * t, 0.9F, Ink.tone(TEAL, (float) Math.sin(t * Math.PI)));
				}
			}
		}

		for (Skills.Skill skill : Skills.all()) {
			float x = x0 + in + skill.x() * (x1 - x0 - in * 2.0F);
			float y = y0 + in + skill.y() * (y1 - y0 - in * 2.0F);
			this.star(skill, flags, x, y, this.tight() ? 9.0F : 12.0F);
		}
	}

	private void star(Skills.Skill skill, Set<String> flags, float x, float y, float r) {
		Ink ink = this.ink;
		boolean story = skill.cost() == 0;
		boolean had = this.known(flags, skill.id());
		boolean can = had || !story && this.known(flags, skill.from());
		boolean rich = this.count("resonance") >= skill.cost();
		float s = story ? r : r * 0.86F;
		boolean at = this.box(skill.id(), x - s, y - s, x + s, y + s, () -> {
			this.click();
			this.chosen = skill.id();
			kept = skill.id();
			this.said = "";
			this.glideFrom("page", 0.0F);
		});
		boolean on = this.chosen.equals(skill.id());
		float lit = this.lit("star." + skill.id(), at || on);
		int tone = had ? LAMP : can ? TEAL : 0x5D7674;

		if (had) {
			ink.glow(x, y, s * 2.3F, Ink.tone(LAMP, 0.26F + 0.2F * lit));
		} else if (can && rich) {
			ink.glow(x, y, s * 2.0F, Ink.tone(TEAL, 0.18F + 0.10F * (float) Math.sin(this.time * 2.4F)));
		}

		if (story) {
			ink.spot(x, y, s, Ink.tone(0x07232A, 0.97F));
			ink.disc(x, y, s, Ink.tone(tone, had ? 0.22F : 0.05F), Ink.tone(tone, 0.02F));
			ink.ring(x, y, s, 0.9F + 0.5F * lit, Ink.tone(tone, had ? 0.95F : 0.55F));
		} else {
			ink.diamond(x, y, s * 1.28F, Ink.tone(0x07232A, 0.97F));
			ink.diamond(x, y, s * 1.28F, Ink.tone(tone, had ? 0.18F : 0.04F));
			float d = s * 1.28F;
			ink.path(new float[] {x, y - d, x + d, y, x, y + d, x - d, y}, true, 0.9F + 0.5F * lit, Ink.tone(tone, had || can ? 0.95F : 0.5F));
		}

		if (on) {
			ink.arc(x, y, s * 1.42F, this.time * 40.0F, this.time * 40.0F + 80.0F, 0.8F, Ink.tone(0xFFF0D6, 0.9F));
			ink.arc(x, y, s * 1.42F, this.time * 40.0F + 180.0F, this.time * 40.0F + 260.0F, 0.8F, Ink.tone(0xFFF0D6, 0.9F));
		}

		if (had || !story) {
			float i = s * 1.3F;
			Icons.draw(ink, skill.id(), x - i / 2.0F, y - i / 2.0F, i, Ink.tone(had ? 0xFFEBC8 : can ? 0xBFE9DF : 0x7D9694, had || can ? 1.0F : 0.8F), this.time);
		} else {
			// (Nothing is said yet of what the way still brings.)
			ink.spot(x, y, 1.2F, Ink.tone(tone, 0.9F));
		}
	}

	private void gear(Set<String> flags, float x0, float y, float x1) {
		Ink ink = this.ink;
		boolean tight = this.tight();
		record Piece(String icon, String id, int level, int most) {
		}

		List<Piece> all = new ArrayList<>();
		all.add(new Piece("lamp", "lamp", !flags.contains("has.lamp") ? 0 : flags.contains("up.lamp2") ? 3 : flags.contains("up.lamp") ? 2 : 1, 3));
		all.add(new Piece("bacta", "bacta", Math.max(1, this.count("bacta.max")), 3));
		all.add(new Piece("engine", "engine", flags.contains("up.speeder.engine") ? 1 : 0, 1));
		all.add(new Piece("grip", "grip", flags.contains("up.speeder.grip") ? 1 : 0, 1));
		all.add(new Piece("shield", "shield", flags.contains("up.speeder.shield") ? 1 : 0, 1));
		ink.thread(x0, x1, y - 3.0F, Ink.tone(SALT, 0.25F));
		float w = (x1 - x0) / all.size();

		for (int i = 0; i < all.size(); i++) {
			Piece piece = all.get(i);
			float x = x0 + i * w + 2.0F;
			boolean had = piece.level > 0;
			Icons.draw(ink, piece.icon, x, y, 12.0F, Ink.tone(had ? 0xF3D9A6 : 0x5D7674, had ? 1.0F : 0.7F), this.time);

			for (int k = 0; k < piece.most; k++) {
				ink.fill(x + 15.0F + k * 5.0F, y + 3.0F, x + 18.5F + k * 5.0F, y + 5.0F + (tight ? 1.0F : 0.0F), Ink.tone(k < piece.level ? LAMP : SALT, k < piece.level ? 0.95F : 0.18F));
			}

			if (!tight) {
				ink.text(ink.fit(Words.of("ui.gear." + piece.id), w - 4.0F, SMALL), x, y + 15.0F, Ink.tone(had ? WORDS : DIM, had ? 0.95F : 0.7F), SMALL);
			}
		}
	}

	private void told(Set<String> flags, float x0) {
		Skills.Skill skill = Skills.of(this.chosen);

		if (skill == null) {
			return;
		}

		Ink ink = this.ink;
		boolean had = this.known(flags, skill.id());
		boolean story = skill.cost() == 0;
		float in = this.glide("page", 1.0F, 0.18F);
		float bottom = this.by1;

		if (!story && !had) {
			boolean can = this.known(flags, skill.from());
			boolean rich = this.count("resonance") >= skill.cost();
			bottom -= 21.0F;
			this.holdButton("learn", Words.of("ui.learn"), x0, this.by1 - 17.0F, this.bx1, this.by1, 16, can && rich ? () -> this.host.send("learn", skill.id(), new CompoundTag()) : null);
			String why = !can ? Words.of("ui.skill.first", Words.of(skill.from())) : !rich ? Words.of("ui.skill.poor") : this.said.isEmpty() ? "" : Words.of(this.said);

			if (!why.isEmpty()) {
				List<String> rows = ink.split(why, this.bx1 - x0, SMALL);
				bottom -= rows.size() * ink.row(SMALL) + 2.0F;
				float y = bottom + 1.0F;

				for (String row : rows) {
					ink.text(row, x0, y, Ink.tone(RUST, 1.0F), SMALL);
					y += ink.row(SMALL);
				}
			}
		}

		ink.push().pale(in);
		float high = Math.clamp((this.by1 - this.by0) * 0.34F, 52.0F, 110.0F);
		boolean shown = had || !story;
		ink.glass(x0, this.by0, this.bx1, this.by0 + high, 5.0F, Ink.tone(0x0B2C32, 0.85F), Ink.tone(0x041418, 0.9F));
		ink.edge(x0, this.by0, this.bx1, this.by0 + high, 5.0F, Ink.tone(SALT, 0.28F));

		if (shown) {
			ink.clip(x0 + 1.0F, this.by0 + 1.0F, this.bx1 - 1.0F, this.by0 + high - 1.0F);
			Scenes.draw(ink, skill.id(), x0 + 4.0F, this.by0 + 3.0F, this.bx1 - 4.0F, this.by0 + high - 2.0F, this.time);
			ink.unclip();
		} else {
			ink.middle("...", (x0 + this.bx1) / 2.0F, this.by0 + high / 2.0F - 4.0F, Ink.tone(DIM, 0.8F), 1.0F);
		}

		float burst = this.glide("burst", 1.0F, 0.5F);

		if (burst < 0.99F) {
			ink.glow((x0 + this.bx1) / 2.0F, this.by0 + high / 2.0F, high * (0.5F + burst), Ink.tone(LAMP, 0.7F * (1.0F - burst)));
		}

		float off = this.area("text", x0, this.by0 + high + 5.0F, this.bx1, bottom);
		float y = this.by0 + high + 7.0F - off;
		ink.engraved(Words.of(story ? "ui.skill.force" : "ui.skill.saber"), x0, y, Ink.tone(had ? LAMP : TEAL, 0.95F), SMALL, 0.8F);

		if (!story && !had) {
			String cost = String.valueOf(skill.cost());
			ink.right(cost, this.bx1 - 6.0F, y, Ink.tone(WORDS, 1.0F), SMALL);
			Icons.draw(ink, "resonance", this.bx1 - 17.0F - ink.width(cost, SMALL), y - 1.5F, 9.0F, Ink.tone(TEAL, 1.0F), this.time);
		}

		y += ink.row(SMALL) + 2.0F;
		y = ink.block(shown ? Words.of(skill.id()) : Words.of("ui.skill.hidden"), x0, y, this.bx1 - x0 - 6.0F, Ink.tone(0xFFF0D6, 1.0F), BODY) + 3.0F;
		y = ink.block(shown ? keys(Words.of(skill.id() + ".about")) : Words.of("ui.skill.hidden.about"), x0, y, this.bx1 - x0 - 6.0F, Ink.tone(WORDS, 0.95F), this.tight() ? SMALL : BODY);
		this.endArea("text", y);
		ink.pop();
	}

	/** The player's own keys in the words ({@code {push}}...). */
	private String keys(String text) {
		StringBuilder out = new StringBuilder();
		int at = 0;

		while (true) {
			int open = text.indexOf('{', at);
			int close = open < 0 ? -1 : text.indexOf('}', open);

			if (close < 0) {
				return out.append(text.substring(at)).toString();
			}

			out.append(text, at, open).append('[').append(this.host.key(text.substring(open + 1, close))).append(']');
			at = close + 1;
		}
	}
}
