package com.phiro.sabercraft.voyage.quest.s4;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: at the board of the night course, early in the morning. */
public final class Board {
	static final Where JUNA = Where.map(424.1, 53.0, 456.72, 184.0F);
	static final Where STAND = Where.map(425.6, 53.0, 460.0, 145.0F);
	private static final Where KESH = Where.map(428.2, 53.0, 462.2, 130.0F);

	private Board() {
	}

	private static Where on(Where where) {
		return Where.map(where.at().x, Grid.ground(where.at().x, where.at().z), where.at().z, where.yaw());
	}

	public static Where stand() {
		return on(STAND);
	}

	public static void people(VoyageSession s) {
		Actor juna = s.cast("juna", on(JUNA));
		juna.pose(Actor.Pose.STAND);
		juna.act("").hold("knife");
		Actor kesh = s.cast("kesh", on(KESH));
		kesh.act("").hold("");
		Actor craft = s.cast("s4.craft.kesh", "speeder:1", on(Where.map(431.5, 53.0, 464.0, 60.0F)));
		craft.attentive = false;
		Actor hers = s.cast("s4.craft.juna", "speeder:5", on(Where.map(419.4, 53.0, 460.6, -110.0F)));
		hers.attentive = false;
	}
}
