package com.phiro.sabercraft.voyage.quest.m3;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the end of the old railway bridge, and who sits there. */
public final class Bridge {
	/** Where the player's speeder stands, and where they get off. */
	static final Where PARK = Where.map(671.6, 51.0, 477.9, -90.0F);
	public static final Where COMES = Where.map(679.4, 51.0, 477.9, -90.0F);
	/**
	 * The end of the planks on the south side: where he sits, and a place beside him, both on the last hand's breadth, the legs
	 * over it. (Whoever sits there sits half a block over the floor of a chair; the player's feet are on the planks.)
	 */
	static final Where HIS = Where.map(688.8, 50.5, 477.4, -90.0F);
	/** Where he came to a stop, a step before it. */
	static final Where KNEELS = Where.map(687.3, 51.0, 477.45, -90.0F);
	static final Where BESIDE = Where.map(688.72, 51.0, 478.42, -90.0F);

	private Bridge() {
	}

	public static void init() {
		Hooks.on("m3.music", s -> s.music("music.voyage_hale"));
		Hooks.on("m3.draw", s -> s.shake(0.2, 6));
		Hooks.on("m3.turns", Bridge::turns);
	}

	/** He sits there, with his back to whoever comes. */
	public static Actor sits(VoyageSession s) {
		Actor hale = s.cast("hale", HIS);
		hale.pose = Actor.Pose.SIT;
		hale.act("").hold("");
		hale.attentive = false;
		return hale;
	}

	/** Now he has something to ask: over his shoulder, as far round as one gets on an edge like this. */
	static void turns(VoyageSession s) {
		Actor hale = s.actor("hale");

		if (hale != null) {
			float round = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(hale.pos().x - s.pos().x, s.pos().z - hale.pos().z)) - hale.yaw);
			hale.remember("talk.yaw", hale.yaw);
			hale.remember("talk.seat", hale.yaw + Math.clamp(round, -38.0F, 38.0F));
			hale.attentive = true;
		}
	}

	/** The speeder that did not stop. */
	static void falls(VoyageSession s) {
		Actor craft = s.cast("m3.speeder", "speeder:7", Where.map(646.0, 51.6, 477.9, -90.0F));
		craft.attentive = false;
		craft.ride(Track.from(646.0, 51.6, 477.9).to(32, 676.0, 51.6, 477.9).to(14, 688.4, 51.7, 478.2).to(9, 693.0, 49.6, 478.6).to(11, 696.6, 41.0, 479.0).to(12, 698.8, 27.0, 479.2).to(4, 699.4, 21.4, 479.2), null);
		Actor hale = s.cast("hale", Where.map(646.0, 51.6, 477.9, -90.0F));
		hale.pose = Actor.Pose.RIDE;
		hale.ride(Track.from(646.0, 51.6, 477.9).to(32, 676.0, 51.6, 477.9).to(7, 681.4, 51.5, 477.8).to(12, 686.6, 51.0, 477.6).level(), null);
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
		if (!s.restored()) {
			s.fade(0, 16, 26, "");
		}

		Vehicles.off(s);
		Vehicles.park(s, PARK);
		s.tp(BESIDE);
		s.set("tmp.sits");

		if (s.has("c2.hale.heard")) {
			sits(s);
		} else {
			s.dismiss("hale");
		}
	}

	/** Tamsin has come after them, in her own time. */
	public static void tamsin(VoyageSession s) {
		Where stop = Where.map(681.8, 51.45, 477.9, -90.0F);
		Actor speeder = s.cast("m3.speeder.tamsin", "speeder:4", stop);
		speeder.attentive = false;
		Actor tamsin = s.cast("tamsin", stop);
		tamsin.pose = Actor.Pose.RIDE;
		tamsin.hold("");

		if (!s.restored()) {
			speeder.ride(Track.flight(640.0, 52.0, 477.9).to(34, 667.0, 51.6, 477.9).to(26, 681.8, 51.45, 477.9).stops(), null);
			tamsin.ride(Track.flight(640.0, 52.0, 477.9).to(34, 667.0, 51.6, 477.9).to(26, 681.8, 51.45, 477.9).stops(), null);
			s.sound("voyage.speeder_loop", stop.at(), 1.2F, 0.9F);
		}
	}
}
