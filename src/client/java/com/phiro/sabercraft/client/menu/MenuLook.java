package com.phiro.sabercraft.client.menu;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Util;

import com.phiro.sabercraft.client.Hints;
import com.phiro.sabercraft.client.SaberCraftClient;
import com.phiro.sabercraft.client.voyage.VoyageSounds;
import com.phiro.sabercraft.client.voyage.ui.GameInk;
import com.phiro.sabercraft.client.voyage.ui.Glass;
import com.phiro.sabercraft.client.voyage.ui.Ink;
import com.phiro.sabercraft.client.voyage.ui.Rail;
import com.phiro.sabercraft.client.voyage.ui.Words;
import com.phiro.sabercraft.mixin.client.CycleButtonAccessor;

/**
 * Phase 34: paints SaberCraft's menu in the look of the chapters' screen ({@link Glass}): the same
 * glass, lamp, letters and slips. The pages keep Minecraft's widgets (their keys, narration and
 * hints); while such a page is drawn they paint themselves with this (see the mixins of
 * {@code AbstractButton}, {@code AbstractWidget} and {@code AbstractSliderButton}).
 */
public final class MenuLook extends Glass {
	/** Who paints the widgets just now; null: Minecraft itself. */
	private static @Nullable MenuLook now;
	/** When a page of the menu was drawn last: whoever goes from one to the next sees the glass stay. */
	private static long seen;
	private final Set<AbstractWidget> warm = new HashSet<>();
	private final Set<AbstractWidget> chosen = new HashSet<>();
	private long last = Util.getMillis();
	private Rail.@Nullable Frame frame;
	private String title = "";
	private @Nullable AbstractWidget pointed;
	private float share = 1.0F;

	public MenuLook() {
		if (Util.getMillis() - seen < 400L) {
			this.time = 1.0F;
		}
	}

	public static @Nullable MenuLook now() {
		return now;
	}

	/** The menu was on the screen a moment ago (also as the chapters' screen). */
	public static void stays() {
		seen = Util.getMillis();
	}

	public static boolean stayed() {
		return Util.getMillis() - seen < 400L;
	}

	/** How much smaller than usual the page is drawn. */
	public float share() {
		return this.share;
	}

	/** Forgets which widgets are which (they are built anew). */
	void clear() {
		this.warm.clear();
		this.chosen.clear();
	}

	/** The thing one most likely wants on a page. */
	public <T extends AbstractWidget> T warm(T widget) {
		this.warm.add(widget);
		return widget;
	}

	public void choose(AbstractWidget widget, boolean on) {
		if (on) {
			this.chosen.add(widget);
		} else {
			this.chosen.remove(widget);
		}
	}

	/** Begins a picture: the world behind it darker, the glass, the page's name. */
	void begin(GuiGraphicsExtractor graphics, float share, Rail.Frame frame, String title, float mouseX, float mouseY) {
		long at = Util.getMillis();
		float passed = (at - this.last) / 1000.0F;
		this.last = at;
		seen = at;
		this.frame = frame;
		this.title = title;
		this.share = share;
		this.shortened.clear();
		this.render(new GameInk(graphics, share), mouseX, mouseY, passed);
	}

	@Override
	protected void draw() {
		Rail.Frame f = this.frame;
		this.dim(1.0F);
		this.panel(f);
		float x0 = f.rail();
		float x1 = f.x1() - (f.tight() ? 9.0F : 16.0F);
		float y = f.y0() + (f.tight() ? 8.0F : 15.0F);
		this.ink.engraved(this.title, x0 + (f.tight() ? 6.0F : 10.0F), y, Ink.tone(LAMP, 0.95F), SMALL, 1.0F);
		this.ink.thread(x0 + 4.0F, x1, y + (f.tight() ? 9.0F : 12.0F), Ink.tone(SALT, 0.3F));
		this.keys(x1, y, Hints.keyName(SaberCraftClient.CUSTOMIZE_KEY).getString(), Words.of("menu.title"), "ESC", Words.of("ui.key.close"));
	}

	/** The widgets are drawn with this until {@link #done}. */
	void paints() {
		now = this;
	}

	void done() {
		now = null;
	}

	void layer() {
		this.ink.layer();
	}

	// --- Minecraft's widgets ----------------------------------------------------------------------------------------

	private static String id(AbstractWidget widget) {
		return "w" + System.identityHashCode(widget);
	}

	private boolean at(AbstractWidget widget) {
		boolean at = widget.active && widget.isHoveredOrFocused();

		if (widget.active && widget.isHovered() && this.pointed != widget) {
			this.pointed = widget;
			VoyageSounds.ui("voyage.ui_tick", 0.16F, 1.25F);
		} else if (this.pointed == widget && !widget.isHovered()) {
			this.pointed = null;
		}

		return at;
	}

	/** The slip under a button's words. */
	public void slip(AbstractWidget widget) {
		float x0 = widget.getX();
		float y0 = widget.getY();
		boolean on = this.chosen.contains(widget);
		// (What is chosen cannot be pressed again, but it is not dull for that.)
		this.slip(id(widget), x0, y0, x0 + widget.getWidth(), y0 + widget.getHeight(), on || this.warm.contains(widget), widget.active || on, this.at(widget), 0.0F);
		this.ink.layer();
	}

	private int tone(AbstractWidget widget, Component words) {
		TextColor own = words.getStyle().getColor();

		if (!widget.active && !this.chosen.contains(widget)) {
			return Ink.tone(DIM, 0.55F);
		}

		if (own != null) {
			return Ink.tone(own.getValue(), 1.0F);
		}

		return widget.isHoveredOrFocused() && widget.active ? Ink.tone(0xFFF3DC, 1.0F) : this.warm.contains(widget) || this.chosen.contains(widget) ? Ink.tone(0xFFE3B4, 1.0F) : Ink.tone(WORDS, 0.95F);
	}

	/** A button's words. What steps through values shows its name at the left and the value at the right. */
	public void label(AbstractWidget widget, Component message) {
		float x0 = widget.getX();
		float x1 = x0 + widget.getWidth();
		float mid = widget.getY() + widget.getHeight() / 2.0F;
		String words = message.getString();

		if (widget instanceof CycleButton<?> cycle) {
			String name = ((CycleButtonAccessor) cycle).sabercraft$name().getString();

			if (!name.isEmpty() && words.startsWith(name) && words.length() > name.length()) {
				this.value(widget, name, words.substring(name.length()).replaceFirst("^[:\\s]+", ""), cycle.getValue() instanceof Boolean on ? on ? 1 : 0 : -1);
				return;
			}
		}

		float room = x1 - x0 - 6.0F;
		float size = this.ink.width(words, BODY) > room ? SMALL : BODY;
		// (A little closer to the edge before anything of it is left out.)
		this.ink.middle(this.fits(words, room + 3.0F, size), (x0 + x1) / 2.0F, mid - 4.0F * this.ink.size(size), this.tone(widget, message), size);
		this.ink.layer();
	}

	/** {@code lamp}: 1 on, 0 off, -1: not a switch. */
	private void value(AbstractWidget widget, String name, String value, int lamp) {
		Ink ink = this.ink;
		float x0 = widget.getX() + 6.0F;
		float x1 = widget.getX() + widget.getWidth() - 6.0F;
		float mid = widget.getY() + widget.getHeight() / 2.0F;
		boolean at = widget.active && widget.isHoveredOrFocused();
		float much = widget.active ? 1.0F : 0.5F;

		if (lamp >= 0) {
			this.lamp(x1 - 2.5F, mid, 2.3F, lamp * much);
			x1 -= 9.0F;
		} else {
			Icons.draw(ink, x1 - 3.0F, mid, at, this.time);
			x1 -= 7.0F;
		}

		float vs = ink.width(value, BODY) > (x1 - x0) * 0.5F ? SMALL : BODY;
		String shown = this.fits(value, (x1 - x0) * 0.62F, vs);
		float vw = ink.width(shown, vs);
		ink.text(shown, x1 - vw, mid - 4.0F * ink.size(vs), Ink.tone(lamp == 0 ? DIM : 0xFFE3B4, much), vs);
		float room = x1 - vw - x0 - 4.0F;
		float ns = ink.width(name, BODY) > room ? SMALL : BODY;
		ink.text(this.fits(name, room, ns), x0, mid - 4.0F * ink.size(ns), Ink.tone(at ? 0xFFF3DC : WORDS, 0.95F * much), ns);
		ink.layer();
	}

	/** A slider: name and value, under them how far it is. */
	public void slider(AbstractSliderButton slider, double value) {
		Ink ink = this.ink;
		this.slip(slider);
		float x0 = slider.getX() + 6.0F;
		float x1 = slider.getX() + slider.getWidth() - 6.0F;
		float y = slider.getY() + slider.getHeight() - 5.0F;
		boolean at = slider.active && slider.isHoveredOrFocused();
		float to = x0 + (x1 - x0) * (float) value;
		ink.fill(x0, y, x1, y + 1.4F, Ink.tone(SALT, 0.16F));
		ink.sweep(x0, y, to, y + 1.4F, Ink.tone(EMBER, 0.75F), Ink.tone(LAMP, 1.0F));
		ink.glow(to, y + 0.7F, 7.0F, Ink.tone(LAMP, at ? 0.55F : 0.28F));
		ink.spot(to, y + 0.7F, at ? 2.6F : 2.1F, Ink.tone(0xFFE3B4, 1.0F));
		String words = slider.getMessage().getString();
		int cut = words.lastIndexOf(": ");
		String name = cut < 0 ? words : words.substring(0, cut);
		String shown = cut < 0 ? "" : words.substring(cut + 2);
		float vw = ink.width(shown, BODY);
		float ty = slider.getY() + slider.getHeight() / 2.0F - 6.5F;
		ink.text(shown, x1 - vw, ty, Ink.tone(0xFFE3B4, 1.0F), BODY);
		float ns = ink.width(name, BODY) > x1 - x0 - vw - 4.0F ? SMALL : BODY;
		ink.text(this.fits(name, x1 - x0 - vw - 4.0F, ns), x0, ty + (ns == SMALL ? 1.0F : 0.0F), Ink.tone(at ? 0xFFF3DC : WORDS, 0.95F), ns);
		ink.layer();
	}

	// --- What the pages draw with --------------------------------------------------------------------------------------

	/** One of the areas at the left. */
	void place(Rail.Place place, AbstractWidget widget, boolean on) {
		this.at(widget);
		this.area(place, on, widget.isHoveredOrFocused());
		this.ink.layer();
	}

	void between(List<Rail.Place> places) {
		this.parted(places);
		this.ink.layer();
	}

	void tongue(boolean german, AbstractWidget widget, boolean on) {
		this.at(widget);
		this.tongue(german, new float[] {widget.getX(), widget.getY(), widget.getX() + widget.getWidth(), widget.getY() + widget.getHeight()}, on, widget.isHoveredOrFocused());
		this.ink.layer();
	}

	/** Darker glass something is shown in. */
	public void well(float x0, float y0, float x1, float y1) {
		this.ink.glass(x0, y0, x1, y1, 5.0F, Ink.tone(0x0B2C32, 0.8F), Ink.tone(0x041418, 0.88F));
		this.ink.edge(x0, y0, x1, y1, 5.0F, Ink.tone(SALT, 0.28F));
		this.ink.layer();
	}

	/** A heading with its line. */
	public void over(Component words, float x0, float x1, float y) {
		this.heading(words.getString(), x0, x1, y);
		this.ink.layer();
	}

	/** A warm edge round what is chosen. */
	public void round(AbstractWidget widget) {
		float x0 = widget.getX();
		float y0 = widget.getY();
		float x1 = x0 + widget.getWidth();
		float y1 = y0 + widget.getHeight();
		float cut = Math.min(4.0F, (y1 - y0) * 0.3F);
		this.ink.glass(x0, y0, x1, y1, cut, Ink.tone(LAMP, 0.07F), Ink.tone(EMBER, 0.07F));
		this.ink.edge(x0 - 0.5F, y0 - 0.5F, x1 + 0.5F, y1 + 0.5F, cut, Ink.tone(LAMP, 0.95F));
		this.ink.layer();
	}

	/** A key as a small cap, its right edge there. Returns how wide it is. */
	public float key(String name, float x1, float y) {
		float w = Math.max(9.0F * this.ink.size(SMALL) + 2.0F, this.ink.width(name, SMALL) + 6.0F);
		this.cap(name, x1 - w, y + 1.0F, SMALL);
		this.ink.layer();
		return w;
	}

	/** One line of words in so much room: smaller where they would be too long. */
	public void words(Component words, float x, float y, float wide, int argb) {
		String text = words.getString();
		float size = this.ink.width(text, BODY) > wide ? SMALL : BODY;
		String shown = this.fits(text, wide, size);

		if (!shown.equals(text)) {
			this.shortened.add(new Shortened(words, x, y, x + wide, y + 9.0F));
		}

		this.ink.text(shown, x, y + (size == SMALL ? 1.0F : 0.0F), argb, size, true);
		this.ink.layer();
	}

	/**
	 * Words on several lines that stay in so much room: in smaller letters where they would need more, and if that is
	 * still too much, they end with dots. Returns where the next thing may begin.
	 */
	public float block(Component words, float x, float y, float wide, float high, int argb) {
		String text = words.getString();
		float size = BODY;
		List<String> rows = this.ink.split(text, wide, size);

		if (rows.size() * 9.0F > high + 1.0F && this.ink.size(SMALL) < 1.0F) {
			size = SMALL;
			rows = this.ink.split(text, wide, size);
		}

		float row = size == BODY ? 9.0F : 10.0F * this.ink.size(size);
		int most = Math.max(1, (int) ((high + 1.0F) / row));

		if (rows.size() > most) {
			rows = this.ink.split(text, wide, size, most);
			this.shortened.add(new Shortened(words, x, y, x + wide, y + most * row));
		}

		for (String one : rows) {
			this.ink.text(one, x, y, argb, size, true);
			y += row;
		}

		this.ink.layer();
		return y;
	}

	/**
	 * One line. Where it is too long, what only explains it goes first ("Dodge / lunge": "Dodge", "Call (look at it)":
	 * "Call"), and only then it ends with dots.
	 */
	private String fits(String text, float room, float size) {
		String shown = text;

		for (String part : List.of(" (", " / ")) {
			int cut = shown.lastIndexOf(part);

			if (cut > 0 && this.ink.width(shown, size) > room) {
				shown = shown.substring(0, cut);
			}
		}

		return this.ink.fit(shown, room, size);
	}

	/** Words of this picture that are not there as a whole, and where they stand. */
	private record Shortened(Component words, float x0, float y0, float x1, float y1) {
	}

	private final List<Shortened> shortened = new ArrayList<>();

	/** The whole of what is shortened under the mouse, or null. */
	@Nullable Component whole(float x, float y) {
		for (Shortened one : this.shortened) {
			if (x >= one.x0 && x < one.x1 && y >= one.y0 && y < one.y1) {
				return one.words;
			}
		}

		return null;
	}

	/** A small lamp that burns or not. */
	public void light(float x, float y, boolean on) {
		this.lamp(x, y, 1.8F, on ? 1.0F : 0.0F);
		this.ink.layer();
	}

	/** The glass over a page that has just been turned to; it clears. */
	void veil(float x0, float y0, float x1, float y1, float much) {
		if (much > 0.004F) {
			this.ink.fall(x0, y0, x1, y1, Ink.tone(GLASS_TOP, 0.96F * much), Ink.tone(GLASS_LOW, 0.96F * much));
			this.ink.layer();
		}
	}

	private static final class Icons {
		/** Two small marks: there is more than one. */
		static void draw(Ink ink, float x, float y, boolean at, float time) {
			int tone = Ink.tone(at ? LAMP : DIM, at ? 1.0F : 0.8F);
			float n = at ? (float) Math.sin(time * 5.0F) * 0.4F : 0.0F;
			ink.line(x - 2.0F, y - 1.6F - n, x, y - 3.8F - n, 0.8F, tone);
			ink.line(x + 2.0F, y - 1.6F - n, x, y - 3.8F - n, 0.8F, tone);
			ink.line(x - 2.0F, y + 1.6F + n, x, y + 3.8F + n, 0.8F, tone);
			ink.line(x + 2.0F, y + 1.6F + n, x, y + 3.8F + n, 0.8F, tone);
		}
	}
}
