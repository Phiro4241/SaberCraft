package com.phiro.sabercraft.voyage.quest.m7;

import java.util.ArrayDeque;
import java.util.Deque;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Flight;
import com.phiro.sabercraft.voyage.VoyageSession;

/** Phase 34: what is said over the comlink up there: one after the other, and small talk only while nobody else speaks. */
final class Radio {
	private record Line(String who, String key, int gap) {
	}

	private final VoyageSession s;
	private final Flight.Fight fight;
	private final Deque<Line> lines = new ArrayDeque<>();
	private int until;

	Radio(VoyageSession s, Flight.Fight fight) {
		this.s = s;
		this.fight = fight;
	}

	/** Has to be heard: after what is said now, before all small talk. */
	Radio must(String event, String... whoAndKey) {
		this.fight.on(event, () -> {
			this.lines.clear();

			for (int i = 0; i + 1 < whoAndKey.length; i += 2) {
				this.lines.add(new Line(whoAndKey[i], whoAndKey[i + 1], i == 0 ? 0 : 6));
			}

			// (A little cut in is what a radio is for.)
			this.until = Math.min(this.until, this.s.time() + 16);
			this.next();
		});
		return this;
	}

	/** Only if nobody speaks, and only once in the whole flight. */
	Radio may(String event, String... whoAndKey) {
		this.fight.on(event, () -> {
			String told = "tmp.told." + whoAndKey[1];

			if (this.lines.isEmpty() && this.s.time() >= this.until && !this.s.has(told)) {
				this.s.set(told);

				for (int i = 0; i + 1 < whoAndKey.length; i += 2) {
					this.lines.add(new Line(whoAndKey[i], whoAndKey[i + 1], i == 0 ? 0 : 6));
				}

				this.next();
			}
		});
		return this;
	}

	void say(String who, String key) {
		this.lines.add(new Line(who, key, 6));
		this.next();
	}

	void quiet() {
		this.lines.clear();
	}

	/** Once a tick. */
	void next() {
		if (this.lines.isEmpty() || this.s.time() < this.until + this.lines.peek().gap) {
			return;
		}

		Line line = this.lines.poll();
		this.until = this.s.time() + Math.min(120, Film.reading(line.key));

		if (line.who.equals("me")) {
			this.s.bark("me", line.key);
		} else {
			this.s.radio(line.who, line.key);
		}
	}
}
