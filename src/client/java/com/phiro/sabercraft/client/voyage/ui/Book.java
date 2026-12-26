package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: the instrument one carries along the coast: six pages in one frame (chart, journal,
 * finds, abilities, appearance, keys), the hour and the tide always beside them.
 */
public abstract class Book extends Glass {
	protected static final List<String> PAGES = List.of("chart", "journal", "finds", "abilities", "looks", "keys");
	/** What was open last. */
	private static String last = "chart";
	/** What the chart was told last (hour, tide, where everything is); the other pages use its clock. */
	protected static CompoundTag chart = new CompoundTag();
	private static long asked;

	protected float bx0;
	protected float by0;
	protected float bx1;
	protected float by1;
	/** Seconds since this page was turned to. */
	protected float leaf;
	private int ticks;

	/** The page with that name (empty: where one was last). */
	public static Book page(String id) {
		String which = id.isEmpty() ? last : id;
		last = which;
		return switch (which) {
			case "journal" -> new JournalSheet();
			case "finds" -> new FindsSheet();
			case "abilities" -> new AbilitiesSheet();
			case "looks" -> new LooksSheet();
			case "keys" -> new ControlsSheet();
			default -> new ChartSheet();
		};
	}

	/** What the server says of the chart. */
	public static void told(CompoundTag tag) {
		chart = tag;
		asked++;
	}

	protected static long news() {
		return asked;
	}

	protected abstract String id();

	/** Draws the page between bx0, by0, bx1, by1. */
	protected abstract void body();

	/** What the keys do here (pairs: key, words). */
	protected List<String> hints() {
		return List.of();
	}

	protected void turn(String to) {
		if (!to.equals(this.id())) {
			this.host.sound("voyage.ui_open", 0.22F, 1.3F);
			Book next = page(to);
			next.time = Math.max(this.time, 1.0F);
			this.host.show(next);
		}
	}

	@Override
	protected void page(int way) {
		int i = PAGES.indexOf(this.id());
		this.turn(PAGES.get(Math.floorMod(i + way, PAGES.size())));
	}

	@Override
	protected void tick() {
		// (Everyone moves: it is asked for again now and then.)
		if (this.ticks++ % 30 == 0) {
			this.host.send("chart", "", new CompoundTag());
		}
	}

	@Override
	protected boolean key(int key) {
		// (The key that opened it, whichever that is.)
		if (this.host.opens(key) || key == org.lwjgl.glfw.GLFW.GLFW_KEY_I) {
			if (this.id().equals("chart") || key == org.lwjgl.glfw.GLFW.GLFW_KEY_I) {
				this.close();
			} else {
				this.turn("chart");
			}

			return true;
		}

		return false;
	}

	@Override
	protected void draw() {
		this.leaf += this.passed;
		this.dim(1.0F);
		this.panel(880.0F, 540.0F);
		boolean tight = this.tight();
		float in = tight ? 9.0F : 16.0F;
		float head = this.py0 + (tight ? 12.0F : 15.0F);
		float side = this.head(this.px1 - in, head);
		this.tabs(this.px0 + in + 2.0F, side - 10.0F, head, PAGES, PAGES, this.id(), this::turn);
		float line = head + (tight ? 16.0F : 18.0F);
		this.ink.thread(this.px0 + in, this.px1 - in, line, Ink.tone(SALT, 0.34F));
		this.bx0 = this.px0 + in;
		this.bx1 = this.px1 - in;
		this.by0 = line + (tight ? 4.0F : 7.0F);
		this.by1 = this.py1 - (tight ? 9.0F : 22.0F);

		if (!tight) {
			List<String> pairs = new ArrayList<>(this.hints());
			pairs.addAll(List.of("TAB", Words.of("ui.key.page"), "ESC", Words.of("ui.key.close")));
			this.keys(this.px1 - in, this.py1 - 15.0F, pairs.toArray(String[]::new));
		}

		this.body();
	}

	/** Hour, tide, credits and resonance at the right of the head. Returns where it begins. */
	private float head(float x1, float y) {
		Ink ink = this.ink;
		float hour = (float) chart.getDoubleOr("hour", this.host.state().getDoubleOr("hour", 12.0));
		float tide = chart.getFloatOr("tide", 0.0F);
		float x = x1 - 8.0F;
		this.dial(x, y + 3.5F, 8.0F, hour, tide);
		x -= 14.0F;

		if (!this.tight()) {
			String clock = clock(hour);
			float w = Math.max(ink.width(clock, BODY), ink.width(tideWords(hour, tide), SMALL));
			ink.right(clock, x, y - 3.0F, Ink.tone(WORDS, 1.0F), BODY);
			ink.right(tideWords(hour, tide), x, y + 6.0F, Ink.tone(tide > 0.15F ? TEAL : DIM, 1.0F), SMALL);
			x -= w + 12.0F;
		}

		x = this.purse("credits", this.count("credits"), LAMP, x, y);
		x = this.purse("resonance", this.count("resonance"), TEAL, x, y);
		return x;
	}

	private float purse(String icon, int much, int tone, float x, float y) {
		String words = String.valueOf(much);
		float w = this.ink.width(words, BODY);
		this.ink.text(words, x - w, y + 0.5F, Ink.tone(WORDS, 1.0F), BODY);
		Icons.draw(this.ink, icon, x - w - 12.5F, y - 1.0F, 10.0F, Ink.tone(tone, 0.95F), this.time);
		return x - w - 21.0F;
	}

	protected static String clock(float hour) {
		int all = Math.round(hour * 60.0F) % 1440;
		return String.format(java.util.Locale.ROOT, "%d:%02d", all / 60, all % 60);
	}

	/** When the fog comes, or goes. */
	private static String tideWords(float hour, float tide) {
		if (tide > 0.15F) {
			for (float h = 0.0F; h < 24.0F; h += 0.25F) {
				if (VoyageSession.tideAt((hour + h) % 24.0F) <= 0.15F) {
					return h < 0.6F ? Words.of("ui.tide.going") : Words.of("ui.tide.until", clock((hour + h) % 24.0F));
				}
			}

			return Words.of("ui.tide.stands");
		}

		for (float h = 0.0F; h < 24.0F; h += 0.25F) {
			if (VoyageSession.tideAt((hour + h) % 24.0F) > 0.15F) {
				return h < 0.6F ? Words.of("ui.tide.soon") : Words.of("ui.tide.from", clock((hour + h) % 24.0F));
			}
		}

		return Words.of("ui.tide.none");
	}

	// --- What the state says -----------------------------------------------------------------------------------------

	protected int count(String name) {
		return this.host.state().getCompoundOrEmpty("counts").getIntOr(name, 0);
	}

	protected Set<String> set(String list) {
		return new HashSet<>(strings(this.host.state().getListOrEmpty(list)));
	}

	protected static List<String> strings(ListTag list) {
		List<String> out = new ArrayList<>();

		for (int i = 0; i < list.size(); i++) {
			out.add(list.getStringOr(i, ""));
		}

		return out;
	}

	/** Words over an empty page. */
	protected void nothing(String key) {
		this.ink.middle(Words.of(key), (this.bx0 + this.bx1) / 2.0F, (this.by0 + this.by1) / 2.0F - 4.0F, Ink.tone(DIM, 1.0F), BODY);
	}
}
