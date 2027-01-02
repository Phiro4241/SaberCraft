package com.phiro.sabercraft.voyage.quest.m6;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the round table aboard with everyone round it: seats, plates, and one plate too many. */
public final class Supper {
	private static final double X = 16.5;
	private static final double Z = 27.5;
	private static final double DECK = 7.0;
	private static final double TOP = 7.77;
	/** So far from the middle one sits on the couch, the legs before it. */
	private static final double COUCH = 2.47;
	/** Over the middle of the table; nothing of the ship is there. */
	private static final BlockPos LAMP = new BlockPos(16, 9, 27);
	/**
	 * Where each of them sits, as an angle round the table (0: towards +x, 90: towards +z). The hold's wall is near on the far side:
	 * between 160 and 280 nobody has room. The couch goes from 70 to 140, stools stand everywhere else. The player sits between
	 * Mira, who has Dax at her elbow, and Kestrel, who has the plate beside her that nobody sits at; next to that one sits Elin.
	 */
	private static final double DAX = 152.0;
	private static final double MIRA = 128.0;
	private static final double PLAYER = 104.0;
	private static final double KESTREL = 80.0;
	private static final double EMPTY = 53.0;
	private static final double ELIN = 26.0;
	private static final double TAMSIN = 358.0;
	private static final double RORRAK = 326.0;

	private Supper() {
	}

	/** A place round the table, looking at its middle. */
	private static Where round(double angle, double out, double y) {
		double a = Math.toRadians(angle);
		double x = X + Math.cos(a) * out;
		double z = Z + Math.sin(a) * out;
		return Where.falcon(x, y, z, (float) Math.toDegrees(Math.atan2(x - X, Z - z)));
	}

	/** Where the player sits. */
	public static Where seat() {
		return round(PLAYER, 2.72, DECK + 0.45);
	}

	/** Where the player stands when they have got up. */
	public static Where up() {
		return Where.falcon(18.7, DECK, 31.0, -70.0F);
	}

	private static Actor thing(VoyageSession s, String key, String look, Where where) {
		Actor thing = s.cast(key, "prop:" + look, where);
		thing.attentive = false;
		return thing;
	}

	/** Somebody was left behind: there is a plate for him all the same. */
	static boolean one(VoyageSession s) {
		return !s.has("c2.hale.saved");
	}

	private static boolean tamsin(VoyageSession s) {
		return s.has("ch1.opt.prisoner") || s.has("c2.tamsin");
	}

	public static void table(VoyageSession s) {
		double[] all = {MIRA, PLAYER, KESTREL, DAX, ELIN, tamsin(s) ? TAMSIN : -1.0, one(s) ? EMPTY : -1.0};

		for (int i = 0; i < all.length; i++) {
			if (all[i] < 0.0) {
				continue;
			}

			thing(s, "m6.plate." + i, "meal:" + (i == 6 ? 5 : i), round(all[i], 1.32, TOP));

			if (i > 2) {
				thing(s, "m6.stool." + i, "stool:" + i % 3, round(all[i], 2.35, DECK));
			}
		}

		thing(s, "m6.pot", "soup_pot:1", Where.falcon(X + 0.1, TOP, Z - 0.1, 30.0F));
		thing(s, "m6.bread", "bread:0", Where.falcon(X - 0.55, TOP, Z + 0.35, 60.0F));
		thing(s, "m6.cups", "cups:1", Where.falcon(X + 0.35, TOP, Z + 0.62, 0.0F));
		thing(s, "m6.candles", "candles:0", Where.falcon(X + 0.62, TOP, Z - 0.05, 20.0F));
		glow(s, true);
	}

	/** Candle light round the table: people's faces are to be seen while they eat. */
	public static void glow(VoyageSession s, boolean on) {
		ServerLevel level = s.level(Where.FALCON);
		BlockPos pos = s.origin(Where.FALCON).offset(LAMP);
		BlockState state = level.getBlockState(pos);

		if (on ? state.isAir() : state.is(Blocks.LIGHT)) {
			level.setBlock(pos, on ? Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15) : Blocks.AIR.defaultBlockState(), 2);
		}
	}

	/** Before the food is on the table for all of them, and while they eat. */
	public static void people(VoyageSession s) {
		s.cast("mira", round(MIRA, COUCH, DECK)).pose(Actor.Pose.SIT).act("eat").hold("spoon");
		s.cast("kestrel", round(KESTREL, COUCH, DECK)).pose(Actor.Pose.SIT).act("eat").hold("spoon");
		s.cast("dax", round(DAX, 2.35, DECK)).pose(Actor.Pose.SIT).act("eat").hold("spoon");
		s.cast("elin", round(ELIN, 2.35, DECK + 0.08)).pose(Actor.Pose.SIT).act("eat").hold("spoon");
		s.cast("rorrak", round(RORRAK, 2.5, DECK)).act("serve").hold("ladle");
		s.cast("m31", Where.falcon(23.6, DECK, 25.6, 60.0F));

		if (tamsin(s)) {
			s.cast("tamsin", round(TAMSIN, 2.35, DECK)).pose(Actor.Pose.SIT).act("eat").hold("spoon");
		}
	}

	/** Those who stay when one gets up. */
	public static void after(VoyageSession s) {
		s.cast("mira", round(ELIN + 13.5, 2.15, DECK)).pose(Actor.Pose.STAND).act("serve").hold("");
		s.cast("kestrel", round(KESTREL, COUCH, DECK)).pose(Actor.Pose.SIT).act("think").hold("");
		s.cast("dax", round(DAX, 2.35, DECK)).pose(Actor.Pose.SIT).act("").hold("mug");
		s.cast("elin", Where.falcon(22.4, DECK, 29.4, 100.0F)).pose(Actor.Pose.STAND).act("").hold("");
		s.cast("rorrak", "falcon:galley").act("polish").hold("plate");

		if (tamsin(s)) {
			s.cast("tamsin", round(TAMSIN, 2.35, DECK)).pose(Actor.Pose.SIT).act("drink").hold("mug");
		}
	}

	/** Late: the table is cleared, but for one plate with another one over it. */
	public static void late(VoyageSession s) {
		for (int i = 0; i < 7; i++) {
			s.dismiss("m6.plate." + i);
		}

		s.dismiss("m6.candles");
		glow(s, false);
		thing(s, "m6.plate.late", "plates:1", round(PLAYER, 1.32, TOP));
		thing(s, "m6.cups", "cups:1", Where.falcon(X + 0.35, TOP, Z + 0.62, 0.0F));
		s.dismiss("mira");
		s.dismiss("rorrak");
		s.dismiss("tamsin");
		s.cast("kestrel", "falcon:station.seat").pose(Actor.Pose.SIT).act("sleep").hold("");
	}

	/** Kestrel pushes the plate away that nobody sits at. */
	public static void pushed(VoyageSession s) {
		Actor plate = s.actor("m6.plate.6");

		if (plate != null) {
			Where to = round(EMPTY - 11.0, 1.06, TOP);
			plate.ride(Track.from(plate.x, plate.y, plate.z).to(9, to.at().x, to.at().y, to.at().z), null);
			s.sound("voyage.grate", plate.pos(), 0.25F, 2.0F);
		}
	}

	/** Elin has got up, her plate in both hands, and nobody has noticed. */
	public static void stands(VoyageSession s) {
		Actor elin = s.actor("elin");

		if (elin != null) {
			elin.at(round(ELIN + 13.5, 2.15, DECK));
			elin.pose(Actor.Pose.STAND).act("").hold("tray");
			s.dismiss("m6.plate.4");
		}

		for (String key : new String[] {"mira", "kestrel", "dax", "tamsin"}) {
			Actor one = s.actor(key);

			if (one != null) {
				one.act("");
			}
		}
	}
}
