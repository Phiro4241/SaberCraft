package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.lwjgl.glfw.GLFW;

/**
 * Phase 34: every key of the chapter at one look, by what one does with it, always as it is set now.
 * What one cannot do yet does not stand here.
 */
final class ControlsSheet extends Book {
	/** Names of keys (see {@code KeyWords}; {@code =word}: a word of the script instead) and what they do ({@code keys.<words>}). */
	private record Row(List<String> keys, String words) {
	}

	private record Group(String name, List<Row> rows) {
	}

	@Override
	protected String id() {
		return "keys";
	}

	@Override
	protected String first() {
		return "change";
	}

	private static Row row(String words, String... keys) {
		return new Row(List.of(keys), words);
	}

	private List<Group> groups() {
		Set<String> flags = this.set("flags");
		List<Group> all = new ArrayList<>();
		all.add(new Group("walk", List.of(row("go", "go", "left", "back", "right"), row("jump", "jump"), row("sprint", "sprint"), row("sneak", "sneak"), row("use", "use"), row("handlamp", "handlamp"))));
		all.add(new Group("menu", List.of(row("chart", "chart"), row("page", "=tab"), row("close", "=esc"))));
		List<Row> ride = new ArrayList<>();

		if (flags.contains("has.speeder")) {
			ride.add(row("call", "speeder"));
			ride.add(row("mount", "use"));
		}

		if (flags.contains("has.speeder") || flags.contains("seen.ride.speeder") || flags.contains("seen.ride.boat")) {
			ride.addAll(List.of(row("gas", "go"), row("brake", "back"), row("steer", "left", "right"), row("boost", "sprint"), row("hop", "jump"), row("off", "sneak"), row("race", "sneak"), row("view", "view")));
			all.add(new Group("ride", ride));
		}

		List<Row> fight = new ArrayList<>(List.of(row("attack", "attack"), row("guard", "guard"), row("dash", "dash"), row("focus", "focus"), row("heal", "heal"), row("behind", "use")));

		if (flags.contains("up.throw")) {
			fight.add(row("throw", "throw"));
		}

		if (flags.contains("up.call")) {
			fight.add(row("ship", "sneak", "handlamp"));
		}

		all.add(new Group("fight", fight));
		List<Row> force = new ArrayList<>();

		if (flags.contains("skill.push")) {
			force.add(row("push", "push"));
		}

		if (flags.contains("skill.pull")) {
			force.add(row("pull", "pull"));
		}

		if (flags.contains("skill.leap")) {
			force.add(row("leap", "jump", "jump"));
		}

		if (flags.contains("skill.lamplight")) {
			force.add(row("lamplight", "lamp"));
		}

		if (!force.isEmpty()) {
			all.add(new Group("force", force));
		}

		all.add(new Group("fly", List.of(row("flysteer", "=mouse"), row("speed", "go", "back"), row("slide", "left", "right"), row("fire", "attack"), row("rocket", "use"), row("roll", "jump"), row("boost", "sprint"),
				row("view", "view"))));
		return all;
	}

	@Override
	protected void body() {
		Ink ink = this.ink;
		boolean tight = this.tight();
		float foot = this.by1 - (tight ? 15.0F : 18.0F);
		float wide = this.bx1 - this.bx0 - 6.0F;
		int columns = Math.clamp((int) (wide / 180.0F), 1, 3);
		float gap = 14.0F;
		float w = (wide - gap * (columns - 1)) / columns;
		float up = this.area("keys", this.bx0, this.by0, this.bx1, foot - 3.0F);
		float[] ends = new float[columns];
		java.util.Arrays.fill(ends, this.by0 + 3.0F - up);

		for (Group group : this.groups()) {
			// (Each where there is most room, from the left.)
			int at = 0;

			for (int i = 1; i < columns; i++) {
				at = ends[i] < ends[at] - 1.0F ? i : at;
			}

			float x = this.bx0 + 1.0F + at * (w + gap);
			float y = this.heading(Words.of("keys.group." + group.name), x, x + w, ends[at]) + 2.0F;
			float caps = 0.0F;

			for (Row row : group.rows) {
				caps = Math.max(caps, this.caps(row, x, 0.0F, w, false));
			}

			caps = Math.min(caps, w * 0.56F);

			for (Row row : group.rows) {
				this.caps(row, x, y, w, true);
				float own = this.caps(row, x, y, w, false);
				float from = x + Math.max(caps, own) + 5.0F;
				float end = ink.block(Words.of("keys." + row.words), from, y, x + w - from, Ink.tone(WORDS, 0.95F), tight ? SMALL : BODY);
				y = Math.max(end + (tight ? 4.0F : 3.0F), y + 12.0F);
			}

			ends[at] = y + 7.0F;
		}

		float end = 0.0F;

		for (float one : ends) {
			end = Math.max(end, one);
		}

		this.endArea("keys", end);
		String change = Words.of("keys.change");
		float b = Math.min(ink.width(change, BODY) + 20.0F, this.bx1 - this.bx0);
		this.button("change", change, this.bx0, foot, this.bx0 + b, foot + 14.0F, false, () -> this.host.keybinds());
	}

	/** The caps of a row, side by side, together no wider than half the column. Returns how wide. */
	private float caps(Row row, float x, float y, float w, boolean draw) {
		float from = x;
		float most = w * 0.56F / row.keys.size() - 2.0F;

		for (String key : row.keys) {
			boolean word = key.startsWith("=");
			String name = this.ink.fit(word ? Words.of("keys.name." + key.substring(1)) : this.host.bound(key) ? this.host.key(key) : Words.of("keys.none"), most - 6.0F, SMALL);

			if (!draw) {
				x += Math.max(9.0F * this.ink.size(SMALL) + 2.0F, this.ink.width(name, SMALL) + 6.0F) + 2.0F;
			} else if (word || this.host.bound(key)) {
				x += this.cap(name, x, y + 1.0F, SMALL) + 2.0F;
			} else {
				float wide = this.ink.width(name, SMALL) + 6.0F;
				this.ink.edge(x, y - 0.5F, x + wide, y + 8.3F, 2.0F, Ink.tone(RUST, 0.8F));
				this.ink.middle(name, x + wide / 2.0F, y + 1.0F, Ink.tone(RUST, 1.0F), SMALL);
				x += wide + 2.0F;
			}
		}

		return x - from;
	}

	@Override
	protected boolean key(int key) {
		if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN) {
			return this.mouseWheel((this.bx0 + this.bx1) / 2.0F, this.by0 + 20.0F, key == GLFW.GLFW_KEY_UP ? 1.0F : -1.0F);
		}

		return super.key(key);
	}
}
