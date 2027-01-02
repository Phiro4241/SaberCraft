package com.phiro.sabercraft.voyage.quest.m7;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.Sit;
import com.phiro.sabercraft.voyage.quest.Sleepers;

/** Phase 34: aboard before sunrise: who sleeps where, and where they stand once nobody does any more. */
public final class Morning {
	private static final double DECK = 7.0;
	/**
	 * The way from the bunks, the ramp, at the table; and the one with the stool in his paws. From where the player stands ({@link #among}) each of
	 * them is in sight: nobody behind the gun well's post.
	 */
	private static final Where CORRIDOR = Where.falcon(20.85, DECK, 22.8, 0.0F);
	private static final Where HATCH = Where.falcon(24.9, DECK, 28.4, 80.0F);
	private static final Where MIRA = Where.falcon(18.15, DECK, 25.15, -35.0F);
	private static final Where RORRAK = Where.falcon(19.45, DECK, 24.35, -20.0F);

	private Morning() {
	}

	/** What the texts ask for by name. */
	public static void hooks() {
		Hooks.on("m7.sits", Morning::sits);
		Hooks.on("m7.beside", s -> s.asQuest("m7", () -> beside(s)));
		Hooks.on("m7.elin", s -> s.asQuest("m7", () -> elin(s)));
		Hooks.on("m7.hale", s -> s.asQuest("m7", () -> hale(s, false)));
		Hooks.on("m7.takes", s -> hale(s, true));
		Hooks.on("m7.chair", s -> s.asQuest("m7", () -> chair(s)));
		Hooks.on("m7.goes", Morning::goes);
		Hooks.on("m7.tilde.goes", Harbour7::goes);
		Hooks.on("m7.out", Cove7::out);
		Hooks.off("m7.goggles", "kesh", "goggles", 16, "kesh:off");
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
		s.cast("mira", "falcon:couch.0").pose(Actor.Pose.SIT).act("think").hold("");
		s.cast("kestrel", "falcon:station.seat").pose(Actor.Pose.SIT).act("sleep").hold("");
		Actor dax = s.cast("dax", "falcon:couch.2");
		dax.look = "dax:sock";
		dax.pose(Actor.Pose.SIT).act("sleep").hold("boot");
		s.cast("rorrak", Where.falcon(20.6, DECK, 41.6, 180.0F)).pose(Actor.Pose.GROUND).act("sleep").hold("");
		Sleepers.sleeps(s, "elin", "falcon:bunk.north");
		s.cast("m31", Where.falcon(23.6, DECK, 25.6, 60.0F));

		if (tamsin(s)) {
			Sleepers.sleeps(s, "tamsin", "falcon:bunk.south");
		}

		thing(s, "m7.cups", "prop:cups:1", Where.falcon(17.0, 7.77, 26.7, 30.0F));
	}

	/** One sits down on the couch between her and Dax, who does not notice. */
	private static void beside(VoyageSession s) {
		if (!Sit.sits(s)) {
			Sit.down(s, Where.falcon(15.8, DECK + 0.45, 30.13, -115.0F));
			s.sound("voyage.house_creak", null, 0.3F, 1.3F);
		}
	}

	public static void looks(VoyageSession s) {
		look(s, "dax", Where.of("falcon:couch.2").at().add(0.0, 0.9, 0.0));
		look(s, "kestrel", Where.of("falcon:station.seat").at().add(0.0, 0.9, 0.0));
		// (Two strokes of chalk on the wall behind her bunk.)
		Vec3 wall = new Vec3(6.05, 8.22, 22.02);
		s.cast("m7.strokes", "prop:found_strokes:2", new Where(Where.FALCON, wall, 0.0F));
		look(s, "elin", wall.add(0.03, 0.0, 0.06));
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
		Actor dax = s.cast("dax", Where.falcon(18.2, DECK, 30.6, 175.0F));
		dax.look = "dax:sock";
		dax.pose(Actor.Pose.STAND).act("").hold("boot");
		s.cast("rorrak", RORRAK).pose(Actor.Pose.STAND).act("").hold("");
		s.cast("m31", Where.falcon(23.6, DECK, 25.6, 60.0F));
		s.dismiss("elin");
		Sleepers.up(s, "elin");
		Sleepers.up(s, "tamsin");
		Sit.up(s);

		if (tamsin(s)) {
			s.cast("tamsin", Where.falcon(17.5, DECK, 32.4, -140.0F)).pose(Actor.Pose.STAND).act("crossed").hold("");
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
			dax.pose(Actor.Pose.SIT).act("tinker").hold("none");
			s.after(50, () -> {
				dax.look = "dax";
				dax.hold("");
			});
		}
	}

	static void elin(VoyageSession s) {
		Actor dax = s.actor("dax");

		if (dax != null) {
			dax.act("");
		}

		Actor elin = s.cast("elin", CORRIDOR);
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
			thing(s, "m7.stool", "prop:stool:1", MIRA.plus(0.0, 0.0, -0.03));
			mira.at(MIRA);
			mira.pose(Actor.Pose.SIT).act("think").hold("");
			Actor rorrak = s.actor("rorrak");

			if (rorrak != null) {
				rorrak.act("give");
			}

			s.sound("voyage.chair_scrape", mira.pos(), 0.7F, 1.0F);
		}
	}

	static void goes(VoyageSession s) {
		Actor dax = s.actor("dax");

		if (dax != null) {
			dax.at(Where.falcon(18.2, DECK, 30.4, 175.0F));
			dax.pose(Actor.Pose.STAND).act("");
			// (Round the table to the cups, and with one of them to the hatch.)
			s.walk(dax, Where.falcon(18.75, DECK, 27.2, 85.0F), 2.2, () -> {
				dax.hold("mug");
				s.dismiss("m7.cups");
				s.after(10, () -> s.walk(dax, Where.of("falcon:hold.east").plus(0.2, 0.0, 1.6), 2.4, null));
			});
		}
	}
}
