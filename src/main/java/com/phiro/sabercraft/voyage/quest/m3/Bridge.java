package com.phiro.sabercraft.voyage.quest.m3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the end of the old railway bridge, and who sits there. */
public final class Bridge {
	/** Where the player's speeder stands, and where they get off. */
	static final Where PARK = Where.map(672.6, 51.0, 474.6, -84.0F);
	static final Where COMES = Where.map(677.4, 51.0, 474.0, -90.0F);

	private Bridge() {
	}

	/** The very edge; to the side of the middle. */
	static Where edge(double side) {
		return Where.map(EDGE, 51.0, 473.5 + side, -90.0F);
	}

	static final double EDGE = 686.2;

	public static void init() {
		Hooks.on("m3.music", s -> s.music("music.voyage_hale"));
		Hooks.on("m3.draw", s -> s.shake(0.2, 6));
	}

	/** He sits there, with his back to whoever comes. */
	public static Actor sits(VoyageSession s) {
		Actor hale = s.cast("hale", edge(-0.6));
		hale.pose = Actor.Pose.SIT;
		hale.act("").hold("");
		hale.attentive = false;
		return hale;
	}

	/** The speeder that did not stop. */
	static void falls(VoyageSession s) {
		Actor craft = s.cast("m3.speeder", "speeder:7", Where.map(648.0, 51.6, 473.6, -90.0F));
		craft.attentive = false;
		craft.ride(Track.from(648.0, 51.6, 473.6).to(32, 676.0, 51.6, 473.8).to(16, 687.6, 51.7, 474.6).to(12, 693.0, 49.6, 475.4).to(12, 697.0, 42.0, 476.0).to(14, 700.0, 27.0, 476.6).to(6, 701.0, 19.6, 476.8), null);
		Actor hale = s.cast("hale", Where.map(648.0, 51.6, 473.6, -90.0F));
		hale.pose = Actor.Pose.RIDE;
		hale.ride(Track.from(648.0, 51.6, 473.6).to(32, 676.0, 51.6, 473.8).to(8, 681.6, 51.5, 473.9).to(12, 684.9, 51.0, 473.4).level(), null);
	}

	/** Off it, on his side, to where there is no more bridge. */
	static void slides(VoyageSession s) {
		Actor hale = s.actor("hale");

		if (hale != null) {
			hale.pose = Actor.Pose.LIE;
			s.sound("voyage.salt_crunch", hale.pos(), 1.4F, 0.7F);
			s.effect("dust", hale.pos(), 1.2);
		}
	}

	static void hits(VoyageSession s) {
		Actor craft = s.actor("m3.speeder");

		if (craft != null) {
			s.effect("blast", craft.pos(), 2.4);
			s.effect("debris", craft.pos(), 2.0);
			s.sound("voyage.speeder_crash", craft.pos(), 3.0F, 0.8F);
			s.sound("voyage.flight_blast", craft.pos(), 2.0F, 0.9F);
			s.dismiss("m3.speeder");
		}

		s.shake(0.7, 16);
	}

	/** The player beside him, legs over the edge (or alone there). */
	public static void legs(VoyageSession s) {
		Vehicles.off(s);
		Vehicles.park(s, PARK);
		s.tp(edge(0.7));
		s.set("tmp.sits");

		if (s.has("c2.hale.heard")) {
			sits(s);
		}
	}

	/** Tamsin has come after them, in her own time. */
	public static void tamsin(VoyageSession s) {
		Where stop = Where.map(676.0, 51.45, 472.4, -96.0F);
		Actor speeder = s.cast("m3.speeder.tamsin", "speeder:4", stop);
		speeder.attentive = false;
		Actor tamsin = s.cast("tamsin", stop);
		tamsin.pose = Actor.Pose.RIDE;
		tamsin.hold("");

		if (!s.restored()) {
			Track track = Track.from(640.0, 52.0, 474.0).to(34, 664.0, 51.6, 473.2).to(26, 676.0, 51.45, 472.4);
			speeder.ride(track, null);
			tamsin.ride(Track.from(640.0, 52.0, 474.0).to(34, 664.0, 51.6, 473.2).to(26, 676.0, 51.45, 472.4), null);
			s.sound("voyage.speeder_loop", stop.at(), 1.2F, 0.9F);
		}
	}
}
