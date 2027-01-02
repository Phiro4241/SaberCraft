package com.phiro.sabercraft.voyage.quest.m7;

import java.util.List;

import com.phiro.sabercraft.voyage.Flight;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the flight: out through the rock; the boats, the fence, the three dead ships, the station that listens. */
public final class Sortie {
	/** Kept while one flies. */
	private static final class Up {
		Radio radio;
	}

	private Sortie() {
	}

	private static Up up(VoyageSession s) {
		return s.data(Up.class, Up::new);
	}

	public static void tick(VoyageSession s) {
		Up up = up(s);

		if (up.radio != null && Flight.flying(s)) {
			up.radio.next();
		}
	}

	/** Out through the tunnel. One flies it oneself. */
	public static void cave(VoyageSession s) {
		Flight.Fight fight = Flight.begin(s, "sortie", "m7.cave", List.of("cave"), s::next).back(Where.of("cove.pad.out")).music("music.voyage_space");
		Radio radio = up(s).radio = new Radio(s, fight);
		radio.must("stage.1", "juna", "m7.cave.1", "juna", "m7.cave.2");
		radio.must("daylight", "kesh", "m7.cave.3");
		radio.must("again", "juna", "m7.cave.again");
	}

	/** Everything above the clouds. */
	public static void sky(VoyageSession s) {
		boolean codes = s.has("c2.codes");
		String more = codes ? " codes" : "";
		Flight.Fight fight = Flight.begin(s, "sortie", "m7.sky", List.of("convoy 3" + more, "gate 3" + more, "wreck", "relay"), s::next).back(Where.space(0.0, 120.0, 0.0, 0.0F)).music("music.voyage_space");
		Radio radio = up(s).radio = new Radio(s, fight);

		// The boats.
		radio.must("stage.1", "dax", "m7.s1.go", "kesh", "m7.s1.go2");
		radio.must("sprats", "kesh", "m7.s1.sprats");
		radio.may("kill.first", "juna", "m7.s1.first", "kestrel", "m7.s1.first2");
		radio.must("nets", "dax", "m7.s1.nets");
		radio.must("net.caught", "dax", "m7.s1.caught");
		radio.must("net.cut", "dax", "m7.s1.cut");
		radio.may("net.me.0", "kesh", "m7.s1.me");
		radio.may("net.me.1", "kesh", "m7.s1.me");
		radio.may("bait", "kesh", "m7.s1.bait", "mira", "m7.s1.bait2");
		radio.must("bait.awake", "kesh", "m7.s1.awake");
		radio.may("mines", "dax", "m7.s1.mines");
		radio.must("angler", "kesh", "m7.s1.angler");
		radio.may("second", "dax", "m7.s1.second");
		radio.may("boat.hit", "m7.ilse", s.has("m7.tilde.aboard") ? "m7.s1.hit" : "m7.s1.hit2");
		radio.must("boat.lost", "dax", "m7.s1.lost");
		radio.may("near.gate", "kesh", "m7.s1.gate", "dax", "m7.s1.gate2");
		radio.may("fence", "kesh", "m7.s1.fence");
		radio.may("near", "kesh", "m7.s1.brush");

		// The fence.
		radio.must("gate.codes", "mira", "m7.s2.codes", "m7.gate", "m7.s2.codes2", "dax", "m7.s2.codes3");

		if (!codes) {
			radio.must("stage.2", "dax", "m7.s2.locks");
		}

		radio.may("lock.1", "dax", "m7.s2.lock");
		radio.must("gate.open", "dax", "m7.s2.open");
		radio.must("harpoon", "dax", "m7.s2.harpoon", "kesh", "m7.s2.harpoon2");
		radio.must("harpoon.cut", "dax", "m7.s2.cut");
		radio.must("boat.taken", "dax", "m7.s2.taken");
		fight.on("boat.taken", () -> s.set("tmp.taken"));
		fight.on("again", () -> {
			s.unset("tmp.taken");
			s.unset("tmp.out");
		});
		fight.on("boat.through", () -> radio.say("sefa", "m7.s2.out" + Math.min(3, s.add("tmp.out", 1))));

		for (int i = 0; i <= 3; i++) {
			int n = i;
			fight.on("boats." + i, () -> {
				s.count("m7.boats", n);

				if (s.has("tmp.taken")) {
					s.set("m7.taken");
				}
			});
		}

		// Three ships that waited.
		radio.must("wreck.go", "kestrel", "m7.s3.go", "kesh", "m7.s3.go2");
		radio.must("wreck.in", "mira", "m7.s3.in");
		radio.must("gap", "kesh", "m7.s3.gap");
		radio.may("trench", "kesh", "m7.s3.trench");
		radio.may("flak", "mira", "m7.s3.flak");
		radio.must("turbines", "kesh", "m7.s3.turbines");
		radio.must("collapse", "kesh", "m7.s3.collapse");
		radio.may("hunter", "kesh", "m7.s3.hunter");
		radio.may("hunter.above", "kesh", "m7.s3.above");
		radio.may("hunter.crash", "kesh", "m7.s3.crash");
		radio.must("mate.hit", "kesh", "m7.s3.hit");
		radio.must("wreck.out", "kesh", "m7.s3.out");
		radio.must("mate.near", "kesh", "m7.s3.near");
		radio.must("mate.line", "dax", "m7.s3.line", "kesh", "m7.s3.line2", "dax", "m7.s3.line3");
		radio.may("mate.sprats", "dax", "m7.s3.sprats");
		radio.must("mate.safe", "dax", "m7.s3.safe", "kesh", "m7.s3.safe2");

		// The one that listens.
		radio.must("relay.go", "kestrel", "m7.s4.go");
		radio.must("quiet", "kestrel", "m7.s4.quiet");
		radio.must("relay.in", "me", "m7.s4.in");
		radio.may("shutters", "me", "m7.s4.shut");
		radio.may("cleaners", "me", "m7.s4.cling");
		radio.may("cleaners.off", "me", "m7.s4.off");
		radio.must("hall", "me", "m7.s4.hall");
		fight.on("silence", () -> {
			radio.quiet();
			s.music("none");
			s.after(30, () -> s.bark("me", "m7.s4.silence"));
		});
		fight.on("song", () -> {
			s.sound("voyage.lullaby_hum", null, 0.9F, 0.75F);
			s.after(36, () -> s.sound("voyage.stone_1", null, 0.5F, 0.5F));
			s.after(90, () -> s.bark("me", "m7.s4.song"));
			s.after(190, () -> s.bark("me", "m7.s4.song2"));
		});
		fight.on("trapped", () -> s.music("music.voyage_space"));
		radio.must("trapped", "kestrel", "m7.s4.trapped");
		fight.on("blade", () -> s.music("music.voyage_jorin_1"));
		radio.must("blade", "jorin", "m7.s4.blade");
		radio.must("blade.done", "jorin", "m7.s4.blade2");
		fight.on("way.out", () -> s.music("music.voyage_space"));
		radio.must("way.out", "kestrel", "m7.s4.way");
		radio.must("out", "kestrel", "m7.s4.out");

		// Whenever.
		radio.may("hull.low", "juna", "m7.s.low");
		radio.may("shield.gone", "kesh", "m7.s.shield");

		for (int i = 1; i <= 4; i++) {
			radio.may("stray." + i, i == 4 ? "kestrel" : "kesh", "m7.s.stray");
		}

		radio.may("fetched", "dax", "m7.s.fetched");
		radio.may("wreck.behind", "kesh", "m7.s.behind");
		fight.on("again", () -> {
			radio.quiet();
			radio.say(fight.tries() == 2 ? "juna" : "kesh", fight.tries() < 2 ? "m7.s.again" : fight.tries() == 2 ? "m7.s.again2" : "m7.s.again3");
		});
	}
}
