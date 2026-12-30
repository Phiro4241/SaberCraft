package com.phiro.sabercraft.voyage.quest;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: who sleeps aboard the Falcon: on the mattress, the head on the pillow, a blanket over them. */
public final class Sleepers {
	private Sleepers() {
	}

	/** In a bunk ({@code falcon:bunk.north}), under a blanket. */
	public static Actor sleeps(VoyageSession s, String key, String bunk) {
		Actor actor = s.cast(key, bunk).pose(Actor.Pose.LIE).act("sleep").hold("");
		cover(s, key);
		return actor;
	}

	/** The blanket over somebody who lies there. */
	public static void cover(VoyageSession s, String key) {
		Actor actor = s.actor(key);

		if (actor != null) {
			Actor cover = s.cast(key + ".cover", "prop:sleep_cover:" + (key.equals("elin") ? 1 : 2), new Where(actor.place, actor.pos(), actor.yaw));
			cover.attentive = false;
			cover.talks = false;
		}
	}

	/** They have got up. */
	public static void up(VoyageSession s, String key) {
		s.dismiss(key + ".cover");
	}
}
