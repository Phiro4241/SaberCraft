package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.CompoundTag;

import com.phiro.sabercraft.client.voyage.vehicle.RideGame;

/** Phase 34: the menu of a race: go on, back onto the course, begin anew, give up. The race waits meanwhile (alone in a world). */
public final class RaceSheet extends Glass {
	private record Choice(String id, String words, Runnable then) {
	}

	private final List<Choice> choices = new ArrayList<>();

	public RaceSheet() {
		this.choices.add(new Choice("on", "race.menu.on", this::close));

		if (RideGame.started()) {
			this.choices.add(new Choice("back", "race.menu.back", () -> this.tell("ride.back")));
			this.choices.add(new Choice("again", "race.menu.again", () -> this.tell("ride.again")));
		}

		this.choices.add(new Choice("quit", "race.menu.quit", () -> this.tell("ride.giveup")));
	}

	private void tell(String action) {
		this.host.send(action, "", new CompoundTag());
		this.close();
	}

	@Override
	protected String first() {
		return "on";
	}

	@Override
	public boolean careful() {
		return false;
	}

	@Override
	public boolean pauses() {
		return true;
	}

	@Override
	protected void draw() {
		Ink ink = this.ink;
		this.dim(0.7F);
		boolean tight = this.tight();
		float row = tight ? 21.0F : 24.0F;
		this.panel(230.0F, 46.0F + this.choices.size() * row + (tight ? -8.0F : 20.0F));
		String title = "race.title." + RideGame.name();
		float y = this.py0 + (tight ? 12.0F : 14.0F);
		ink.middle(Words.of(Words.has(title) ? title : "race.title"), (this.px0 + this.px1) / 2.0F, y, Ink.tone(LAMP, 1.0F), BODY);
		y += tight ? 17.0F : 20.0F;

		for (Choice choice : this.choices) {
			this.button(choice.id, Words.of(choice.words), this.px0 + 16.0F, y, this.px1 - 16.0F, y + 18.0F, choice.id.equals("on"), choice.then);
			y += row;
		}

		if (!tight) {
			this.keys(this.px1 - 14.0F, this.py1 - 16.0F, "ESC", Words.of("race.menu.on"));
		}
	}
}
