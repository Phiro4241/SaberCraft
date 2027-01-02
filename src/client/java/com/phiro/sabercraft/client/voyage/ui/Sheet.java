package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import net.minecraft.nbt.CompoundTag;

/**
 * Phase 34: a screen of the second chapter: what is on it is drawn anew in every frame, and with it
 * said what can be pressed ({@link #box}, {@link #hold}). Mouse and keys do the same everywhere: the
 * arrows go to the next thing in that direction, Enter or Space presses it, Tab turns the pages.
 * Knows nothing of the running game but its {@link Host}, so the preview tool shows the same.
 */
public abstract class Sheet {
	/** What a screen needs of the game around it. */
	public interface Host {
		void sound(String id, float volume, float pitch);

		/** A note of its own: {@code box} (a music box), {@code tone} (a pure tone), {@code pin} (a small tap). */
		default void note(String kind, float pitch, float volume) {
		}

		/** Says a line that has a recording (empty: falls silent). */
		default void voice(String key) {
		}

		/** How long the recording of a line takes (seconds; 0: it is only read). */
		default float spoken(String key) {
			return 0.0F;
		}

		/** Tells the server what the player does. */
		void send(String action, String text, CompoundTag data);

		void close();

		/** Another screen instead of this one. */
		void show(Sheet sheet);

		/** What the state says of the chapter. */
		CompoundTag state();

		/** Where the player stands on the chart (map x, z, and the way they look in degrees), or null: not on the coast. */
		default float @Nullable [] self() {
			return null;
		}

		/** A turning lightsaber (hilt and colour) in a box; false: cannot be drawn here. */
		boolean saber(Ink ink, String hilt, String colour, float yaw, float x0, float y0, float x1, float y1);

		/** The player as they look in an outfit (empty: as now). */
		boolean figure(Ink ink, String outfit, float x0, float y0, float x1, float y1, float mouseX, float mouseY);

		/** The name of a key the player has set ({@code use}, {@code chart}...). */
		String key(String name);

		/** Whether they have set one for it. */
		default boolean bound(String name) {
			return true;
		}

		/** Whether that key opens the chart. */
		default boolean opens(int key) {
			return key == GLFW.GLFW_KEY_M;
		}

		/** Where the game lets one set its keys; the way back leads here. */
		default void keybinds() {
		}
	}

	// The colours of all screens: dark sea glass, salt, one warm lamp.
	public static final int GLASS_TOP = 0x0A252B;
	public static final int GLASS_LOW = 0x041115;
	public static final int SALT = 0xDCE9E4;
	public static final int WORDS = 0xD9E6E2;
	public static final int DIM = 0x86A09F;
	public static final int LAMP = 0xF0B45A;
	public static final int EMBER = 0xB9772C;
	public static final int TEAL = 0x4FD8C4;
	public static final int RUST = 0xD8694E;
	public static final int GOOD = 0x8FD6A0;

	public static final float BODY = 1.0F;
	public static final float SMALL = 0.75F;

	private record Box(String id, float x0, float y0, float x1, float y1, int hold, @Nullable Runnable then, @Nullable String area) {
	}

	/** A part that can be longer than its room. */
	private static final class Area {
		float x0;
		float y0;
		float x1;
		float y1;
		float content;
		float want;
		float at;
		boolean seen;
	}

	protected Host host;
	protected Ink ink;
	/** The mouse; seconds since the screen opened; seconds since the last frame. */
	protected float mx;
	protected float my;
	protected float time;
	protected float passed;
	private List<Box> boxes = new ArrayList<>();
	private List<Box> before = new ArrayList<>();
	private final Map<String, Float> glides = new HashMap<>();
	private final Map<String, Area> areas = new HashMap<>();
	private @Nullable String inArea;
	/** What is pointed at, by the mouse or the keys. */
	protected String at = "";
	private boolean byKeys;
	private String holding = "";
	private boolean holdingByKey;
	private float held;
	/** What is held was done: nothing more until it is let go. */
	private boolean spent;
	private String pressed = "";
	private float pressedAgo = 9.0F;
	private boolean closing;
	/** Something was pressed, and what came of it has not been drawn yet. */
	private boolean answered;

	// --- What a screen says of itself ------------------------------------------------------------------------------

	/** Draws everything and says what can be pressed. */
	protected abstract void draw();

	/** A key of its own. Returns whether it took it. */
	protected boolean key(int key) {
		return false;
	}

	protected void keyUp(int key) {
	}

	/** The mouse is pressed where nothing else is; {@code button} 0 left, 1 right. */
	protected boolean grab(float x, float y, int button) {
		return false;
	}

	protected void drag(float x, float y, float dx, float dy) {
	}

	protected void letGo(float x, float y) {
	}

	protected boolean wheel(float x, float y, float turns) {
		return false;
	}

	/** Twenty times a second. */
	protected void tick() {
	}

	/** Tab: the next page (or the one before). */
	protected void page(int way) {
	}

	/** Escape. */
	protected void back() {
		this.close();
	}

	/** What the keys go to first. */
	protected String first() {
		return this.before.isEmpty() ? "" : this.before.getFirst().id;
	}

	/** How wide the picture has to be for it at least (units of the interface): it is drawn smaller where there is less. 0: it finds its way anywhere. */
	public float least() {
		return 0.0F;
	}

	/** Whether being hurt closes it. */
	public boolean careful() {
		return true;
	}

	/** Whether the world stands still meanwhile (alone in a world). */
	public boolean pauses() {
		return false;
	}

	/** Whether the world behind it is out of focus. */
	public boolean blurs() {
		return true;
	}

	public String name() {
		return this.getClass().getSimpleName();
	}

	/** The screen is gone (closed, or another came). */
	protected void gone() {
	}

	// --- For what is around it ----------------------------------------------------------------------------------------

	public final void begin(Host host) {
		this.host = host;
		this.closing = false;
		this.answered = false;
	}

	public final void render(Ink ink, float mouseX, float mouseY, float passed) {
		this.ink = ink;
		this.passed = Math.min(passed, 0.25F);
		this.time += this.passed;
		this.pressedAgo += this.passed;
		boolean moved = Math.abs(mouseX - this.mx) + Math.abs(mouseY - this.my) > 0.01F;
		this.mx = mouseX;
		this.my = mouseY;

		if (moved) {
			this.byKeys = false;
		}

		if (!this.byKeys) {
			String under = this.under(mouseX, mouseY);

			if (!under.equals(this.at)) {
				this.at = under;

				if (!under.isEmpty()) {
					this.tock();
				}
			}
		}

		if (!this.holding.isEmpty() && !this.spent) {
			Box box = this.find(this.holding);

			if (box == null || !this.at.equals(this.holding)) {
				this.holding = "";
				this.held = 0.0F;
			} else {
				this.held += this.passed * 20.0F;

				if (this.held >= box.hold) {
					this.spent = true;
					this.press(box);
				}
			}
		}

		this.areas.values().forEach(area -> area.seen = false);
		this.boxes = new ArrayList<>();
		this.draw();
		ink.layer();
		this.before = this.boxes;
		this.answered = false;
		this.areas.values().removeIf(area -> !area.seen);
	}

	private String under(float x, float y) {
		for (int i = this.before.size() - 1; i >= 0; i--) {
			Box box = this.before.get(i);

			if (x >= box.x0 && x < box.x1 && y >= box.y0 && y < box.y1 && this.visible(box, x, y)) {
				return box.id;
			}
		}

		return "";
	}

	private boolean visible(Box box, float x, float y) {
		Area area = box.area == null ? null : this.areas.get(box.area);
		return area == null || x >= area.x0 && x < area.x1 && y >= area.y0 && y < area.y1;
	}

	private @Nullable Box find(String id) {
		for (Box box : this.before) {
			if (box.id.equals(id)) {
				return box;
			}
		}

		return null;
	}

	private void press(Box box) {
		this.pressed = box.id;
		this.answered = true;
		this.pressedAgo = 0.0F;

		if (box.then != null) {
			box.then.run();
		}
	}

	/** What can be clicked on just now, as a number: another one when the page has changed. (0: quick clicks belong to it, as in the small games.) */
	public final int stands() {
		if (this.quick()) {
			return System.identityHashCode(this);
		}

		int stands = System.identityHashCode(this);

		for (Box box : this.before) {
			stands = stands * 31 + box.id.hashCode();
		}

		return stands;
	}

	/** Whether one clicks here as quickly as one can, whatever changes meanwhile. */
	protected boolean quick() {
		return false;
	}

	public final void ticked() {
		this.tick();
	}

	public final boolean keyDown(int key, boolean shift) {
		if (this.closing) {
			return true;
		}

		if (key == GLFW.GLFW_KEY_ESCAPE) {
			this.back();
			return true;
		}

		if (this.key(key)) {
			return true;
		}

		switch (key) {
			case GLFW.GLFW_KEY_TAB -> this.page(shift ? -1 : 1);
			case GLFW.GLFW_KEY_LEFT -> this.go(-1, 0);
			case GLFW.GLFW_KEY_RIGHT -> this.go(1, 0);
			case GLFW.GLFW_KEY_UP -> this.go(0, -1);
			case GLFW.GLFW_KEY_DOWN -> this.go(0, 1);
			case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE -> {
				Box box = this.find(this.at);

				if (box == null) {
					this.focus(this.first());
				} else if (box.hold > 0) {
					this.startHold(box, true);
				} else {
					this.press(box);
				}
			}
			default -> {
				return false;
			}
		}

		return true;
	}

	public final void keyReleased(int key) {
		this.keyUp(key);

		if (this.holdingByKey) {
			this.endHold();
		}
	}

	private void startHold(Box box, boolean key) {
		this.holding = box.id;
		this.holdingByKey = key;
		this.held = 0.0F;
		this.spent = false;
	}

	private void endHold() {
		this.holding = "";
		this.held = 0.0F;
		this.spent = false;
	}

	public final boolean mouseDown(float x, float y, int button) {
		if (this.closing) {
			return true;
		}

		if (this.answered && !this.quick()) {
			// (Whoever clicks again now still means what is no longer there.)
			return true;
		}

		this.byKeys = false;
		this.at = this.under(x, y);
		Box box = this.find(this.at);

		if (button == 0 && box != null && (box.then != null || box.hold > 0)) {
			if (box.hold > 0) {
				this.startHold(box, false);
			} else {
				this.press(box);
			}

			return true;
		}

		return this.grab(x, y, button);
	}

	public final void mouseUp(float x, float y) {
		if (!this.holdingByKey) {
			this.endHold();
		}

		this.letGo(x, y);
	}

	public final void mouseDrag(float x, float y, float dx, float dy) {
		this.drag(x, y, dx, dy);
	}

	public final boolean mouseWheel(float x, float y, float turns) {
		if (this.wheel(x, y, turns)) {
			return true;
		}

		for (Area area : this.areas.values()) {
			if (x >= area.x0 && x < area.x1 && y >= area.y0 && y < area.y1) {
				area.want = Math.clamp(area.want - turns * 26.0F, 0.0F, Math.max(0.0F, area.content - (area.y1 - area.y0)));
				return true;
			}
		}

		return false;
	}

	public final void ended() {
		this.gone();
	}

	// --- Moving about with the keys --------------------------------------------------------------------------------------

	/** The keys point at this one now. */
	protected void focus(String id) {
		if (!id.isEmpty()) {
			this.byKeys = true;

			if (!id.equals(this.at)) {
				this.at = id;
				this.tock();
			}

			this.reveal(this.find(id));
		}
	}

	private void reveal(@Nullable Box box) {
		Area area = box == null || box.area == null ? null : this.areas.get(box.area);

		if (area != null) {
			float high = area.y1 - area.y0;
			float top = box.y0 - area.y0 + area.at;
			float bottom = box.y1 - area.y0 + area.at;

			if (top - 8.0F < area.want) {
				area.want = Math.max(0.0F, top - 8.0F);
			} else if (bottom + 8.0F > area.want + high) {
				area.want = Math.min(Math.max(0.0F, area.content - high), bottom + 8.0F - high);
			}
		}
	}

	private void go(int dx, int dy) {
		Box from = this.find(this.at);

		if (from == null) {
			this.focus(this.first());
			return;
		}

		float fx = (from.x0 + from.x1) / 2.0F;
		float fy = (from.y0 + from.y1) / 2.0F;
		Box best = null;
		float least = Float.MAX_VALUE;

		for (Box box : this.before) {
			if (box == from || box.then == null && box.hold == 0) {
				continue;
			}

			// How far on in that direction, and how far beside it (nothing while they stand side by side).
			float on = dx != 0 ? (dx > 0 ? box.x0 - from.x1 : from.x0 - box.x1) : dy > 0 ? box.y0 - from.y1 : from.y0 - box.y1;
			float middle = dx != 0 ? ((box.x0 + box.x1) / 2.0F - fx) * dx : ((box.y0 + box.y1) / 2.0F - fy) * dy;

			if (middle <= 0.5F || on < -4.0F && middle < 4.0F) {
				continue;
			}

			float apart = dx != 0 ? Math.max(0.0F, Math.max(box.y0 - from.y1, from.y0 - box.y1)) : Math.max(0.0F, Math.max(box.x0 - from.x1, from.x0 - box.x1));
			float aside = dx != 0 ? Math.abs((box.y0 + box.y1) / 2.0F - fy) : Math.abs((box.x0 + box.x1) / 2.0F - fx);
			float score = Math.max(0.0F, on) + apart * 4.0F + aside * 0.35F;

			if (score < least) {
				least = score;
				best = box;
			}
		}

		if (best != null) {
			this.focus(best.id);
		}
	}

	// --- What a screen is made with ------------------------------------------------------------------------------------------

	/** Something to press. Returns whether it is pointed at. */
	protected boolean box(String id, float x0, float y0, float x1, float y1, @Nullable Runnable then) {
		this.boxes.add(new Box(id, this.ink.outX(x0, y0), this.ink.outY(x0, y0), this.ink.outX(x1, y1), this.ink.outY(x1, y1), 0, then, this.inArea));
		return this.at.equals(id);
	}

	/** Something to hold for so many ticks. */
	protected boolean hold(String id, float x0, float y0, float x1, float y1, int ticks, Runnable then) {
		this.boxes.add(new Box(id, this.ink.outX(x0, y0), this.ink.outY(x0, y0), this.ink.outX(x1, y1), this.ink.outY(x1, y1), ticks, then, this.inArea));
		return this.at.equals(id);
	}

	/** How far something has been held (0..1). */
	protected float held(String id) {
		Box box = this.holding.equals(id) ? this.find(id) : null;
		return box == null || box.hold <= 0 ? 0.0F : this.spent ? 1.0F : Math.min(1.0F, this.held / box.hold);
	}

	/** Light that fades after something was pressed (1..0). */
	protected float flash(String id) {
		return this.pressed.equals(id) ? Math.max(0.0F, 1.0F - this.pressedAgo / 0.35F) : 0.0F;
	}

	/** A value that goes to its goal softly. */
	protected float glide(String id, float to, float seconds) {
		Float now = this.glides.get(id);

		if (now == null) {
			this.glides.put(id, to);
			return to;
		}

		float share = 1.0F - (float) Math.exp(-this.passed * 3.2F / Math.max(0.01F, seconds));
		float next = Math.abs(to - now) < 0.0005F ? to : now + (to - now) * share;
		this.glides.put(id, next);
		return next;
	}

	/** Where such a value begins. */
	protected void glideFrom(String id, float from) {
		this.glides.put(id, from);
	}

	protected float lit(String id, boolean on) {
		if (!this.glides.containsKey(id)) {
			this.glides.put(id, 0.0F);
		}

		return this.glide(id, on ? 1.0F : 0.0F, 0.12F);
	}

	/** 0..1 as the screen opens, beginning after so many seconds. */
	protected float opening(float after, float seconds) {
		float t = Math.clamp((this.time - after) / seconds, 0.0F, 1.0F);
		return 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
	}

	/** A part that scrolls; what is drawn in it stands that much higher. Ends with {@link #endArea}. */
	protected float area(String id, float x0, float y0, float x1, float y1) {
		Area area = this.areas.computeIfAbsent(id, name -> new Area());
		area.seen = true;
		area.x0 = x0;
		area.y0 = y0;
		area.x1 = x1;
		area.y1 = y1;
		area.want = Math.clamp(area.want, 0.0F, Math.max(0.0F, area.content - (y1 - y0)));
		area.at += (area.want - area.at) * (1.0F - (float) Math.exp(-this.passed * 16.0F));

		if (Math.abs(area.want - area.at) < 0.1F) {
			area.at = area.want;
		}

		this.inArea = id;
		this.ink.clip(x0, y0, x1, y1);
		return area.at;
	}

	/** {@code bottom}: where what was drawn in it ended. */
	protected void endArea(String id, float bottom) {
		Area area = this.areas.get(id);
		this.inArea = null;
		this.ink.unclip();
		float high = area.y1 - area.y0;
		area.content = bottom - area.y0 + area.at;

		if (area.content > high + 1.0F) {
			float share = high / area.content;
			float top = area.y0 + (high - high * share) * area.at / Math.max(1.0F, area.content - high);
			this.ink.down(area.x1 - 1.5F, area.y0, area.y1, Ink.tone(SALT, 0.10F));
			this.ink.fill(area.x1 - 2.0F, top, area.x1 - 1.0F, top + high * share, Ink.tone(SALT, 0.42F));

			// (What goes on below shows that it does.)
			if (area.at < area.content - high - 1.0F) {
				float n = 3.0F + (float) Math.sin(this.time * 2.6F) * 0.6F;
				float cx = (area.x0 + area.x1) / 2.0F;
				this.ink.line(cx - 4.0F, area.y1 - 5.0F + n, cx, area.y1 - 2.0F + n, 1.0F, Ink.tone(LAMP, 0.8F));
				this.ink.line(cx + 4.0F, area.y1 - 5.0F + n, cx, area.y1 - 2.0F + n, 1.0F, Ink.tone(LAMP, 0.8F));
			}
		}
	}

	/** Whether the keys (not the mouse) went to this one. */
	protected boolean pointedByKeys(String id) {
		return this.byKeys && this.at.equals(id);
	}

	/** Back to its top. */
	protected void top(String id) {
		Area area = this.areas.get(id);

		if (area != null) {
			area.want = 0.0F;
			area.at = 0.0F;
		}
	}

	protected void close() {
		if (!this.closing) {
			this.closing = true;
			this.host.sound("voyage.ui_close", 0.5F, 1.0F);
			this.host.close();
		}
	}

	// --- Sounds -------------------------------------------------------------------------------------------------------------------

	protected void tock() {
		this.host.sound("voyage.ui_tick", 0.16F, 1.25F);
	}

	protected void click() {
		this.host.sound("voyage.ui_tick", 0.45F, 0.9F);
	}

	protected void refuse() {
		this.host.sound("voyage.game_bad", 0.3F, 1.1F);
	}

	// --- For the tests ----------------------------------------------------------------------------------------------------------------

	/** Presses something by its name (what is to be held at once). Returns whether it was there. */
	public final boolean pressForTest(String id) {
		Box box = this.find(id);

		if (box == null || box.then == null) {
			return false;
		}

		this.at = id;
		this.byKeys = true;
		this.press(box);
		return true;
	}

	/** Where that thing is (its corners), or null: it is not there, or does nothing. */
	public final float @Nullable [] boxForTest(String id) {
		Box box = this.find(id);
		return box == null || box.then == null && box.hold <= 0 ? null : new float[] {box.x0, box.y0, box.x1, box.y1};
	}

	public final List<String> boxesForTest() {
		return this.before.stream().map(Box::id).toList();
	}

	/** Points at something. */
	public final void pointForTest(String id) {
		this.at = id;
		this.byKeys = true;
	}

	/** Plays by itself towards the end (the small games). */
	public void solveForTest() {
	}

	/** The player's own keys in the words ({@code {push}}...). */
	protected String withKeys(String text) {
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
