package com.phiro.sabercraft.voyage.quest.m7;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: aboard before sunrise: who sleeps where, and where they stand once nobody does any more. */
public final class Morning {
	private static final double DECK = 7.0;
	/** The way from the bunks, the ramp, the middle of it all. */
	private static final Where CORRIDOR = Where.falcon(15.6, DECK, 33.2, -110.0F);
	private static final Where HATCH = Where.falcon(24.9, DECK, 28.4, 80.0F);
	private static final Where MIRA = Where.falcon(18.95, DECK, 24.9, -20.0F);

	private Morning() {
	}

	/** What the texts ask for by name. */
	public static void hooks() {
		Hooks.on("m7.sits", Morning::sits);
		Hooks.on("m7.elin", s -> s.asQuest("m7", () -> elin(s)));
		Hooks.on("m7.hale", s -> s.asQuest("m7", () -> hale(s, false)));
		Hooks.on("m7.takes", s -> hale(s, true));
		Hooks.on("m7.chair", s -> s.asQuest("m7", () -> chair(s)));
		Hooks.on("m7.goes", Morning::goes);
		Hooks.on("m7.tilde.goes", Harbour7::goes);
		Hooks.on("m7.out", Cove7::out);
	}

	public static boolean tamsin(VoyageSession s) {
		return s.has("ch1.opt.prisoner") || s.has("c2.tamsin");
	}

	public static boolean hale(VoyageSession s) {
		return s.has("c2.hale.saved");
	}

	private static Actor thing(VoyageSession s, String key, String look, Where where) {
		Actor thing = s.cast(key, look, where);
		thing.attentive = false;
		return thing;
	}

	/** Before the first light: everyone but one is asleep. */
	public static void asleep(VoyageSession s) {
		s.cast("mira", MIRA).pose(Actor.Pose.STAND).act("think").hold("");
		s.cast("kestrel", "falcon:station.seat").pose(Actor.Pose.SIT).act("sleep").hold("");
		s.cast("dax", "falcon:couch.1").pose(Actor.Pose.SIT).act("sleep").hold("");
		s.cast("rorrak", Where.falcon(20.6, DECK, 41.6, 180.0F)).pose(Actor.Pose.GROUND).act("sleep").hold("");
		s.cast("elin", "falcon:bunk.north").pose(Actor.Pose.LIE).act("sleep").hold("");
		s.cast("m31", Where.falcon(23.6, DECK, 25.6, 60.0F));

		if (tamsin(s)) {
			s.cast("tamsin", "falcon:bunk.south").pose(Actor.Pose.LIE).act("sleep").hold("");
		}

		thing(s, "m7.cups", "prop:cups:1", Where.falcon(17.0, 7.77, 26.7, 30.0F));
	}

	public static void looks(VoyageSession s) {
		look(s, "dax", Where.of("falcon:couch.1").at().add(0.0, 0.9, 0.0));
		look(s, "kestrel", Where.of("falcon:station.seat").at().add(0.0, 0.9, 0.0));
		look(s, "elin", Where.of("falcon:bunk.north").at().add(0.6, 0.8, 0.6));
		look(s, "rorrak", new Vec3(20.6, DECK + 1.0, 41.6));
		look(s, "cups", new Vec3(17.0, 7.95, 26.7));

		if (tamsin(s)) {
			look(s, "tamsin", Where.of("falcon:bunk.south").at().add(0.6, 0.8, 0.0));
		}
	}

	private static void look(VoyageSession s, String what, Vec3 at) {
		String id = "m7.see." + what;

		if (!s.has(id)) {
			s.spot(id, Where.falcon(at.x, at.y, at.z, 0.0F)).text("m7.look").radius(0.7F).then(x -> {
				x.set(id);
				x.unspot(id);
				x.bark("me", id);
			});
		}
	}

	/** The voice from the wall has woken them, and they stand where they stood when they heard it. */
	public static void awake(VoyageSession s) {
		s.cast("mira", MIRA).pose(Actor.Pose.STAND).act("").hold("");
		s.cast("kestrel", "falcon:hold.station").pose(Actor.Pose.STAND).act("").hold("").yaw = 130.0F;
		s.cast("dax", Where.falcon(18.2, DECK, 30.6, 175.0F)).pose(Actor.Pose.STAND).act("").hold("");
		s.cast("rorrak", Where.falcon(18.9, DECK, 33.7, -165.0F)).pose(Actor.Pose.STAND).act("").hold("");
		s.cast("m31", Where.falcon(23.6, DECK, 25.6, 60.0F));
		s.dismiss("elin");

		if (tamsin(s)) {
			s.cast("tamsin", Where.falcon(15.5, DECK, 31.6, -130.0F)).pose(Actor.Pose.STAND).act("crossed").hold("");
		}

		thing(s, "m7.cups", "prop:cups:1", Where.falcon(17.0, 7.77, 26.7, 30.0F));
	}

	/** Where the player stands among them. */
	public static Where among() {
		return Where.falcon(21.6, DECK, 28.6, 128.0F);
	}

	static void sits(VoyageSession s) {
		Actor dax = s.actor("dax");

		if (dax != null) {
			dax.at(Where.of("falcon:couch.0"));
			dax.pose(Actor.Pose.SIT).act("tinker");
		}
	}

	static void elin(VoyageSession s) {
		Actor dax = s.actor("dax");

		if (dax != null) {
			dax.act("");
		}

		Actor elin = s.cast("elin", tamsin(s) ? CORRIDOR.plus(1.4, 0.0, -0.2) : CORRIDOR);
		elin.pose(Actor.Pose.STAND).act("warm").hold("");
	}

	static void hale(VoyageSession s, boolean goes) {
		if (goes) {
			Actor elin = s.actor("elin");

			if (elin != null) {
				elin.act("");
				s.walk(elin, HATCH.plus(-0.75, 0.0, 0.7).facing(75.0F), 1.5, () -> elin.act("handhold"));
			}

			return;
		}

		Actor hale = s.cast("hale", HATCH);
		hale.pose(Actor.Pose.STAND).act("").hold("");
	}

	static void chair(VoyageSession s) {
		Actor mira = s.actor("mira");

		if (mira != null) {
			thing(s, "m7.stool", "prop:stool:1", Where.falcon(18.95, DECK, 24.95, 10.0F));
			mira.at(Where.falcon(18.95, DECK, 25.05, 10.0F));
			mira.pose(Actor.Pose.SIT).act("think").hold("");
			s.sound("voyage.chair_scrape", mira.pos(), 0.7F, 1.0F);
		}
	}

	static void goes(VoyageSession s) {
		Actor dax = s.actor("dax");

		if (dax != null) {
			dax.at(Where.falcon(18.2, DECK, 30.4, 175.0F));
			dax.pose(Actor.Pose.STAND).act("");
			s.walk(dax, Where.falcon(19.6, DECK, 26.2, 170.0F), 2.0, () -> {
				dax.hold("mug");
				s.dismiss("m7.cups");
				s.after(14, () -> s.walk(dax, Where.of("falcon:hold.east"), 2.2, () -> s.dismiss("dax")));
			});
		}
	}
}
