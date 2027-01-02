package com.phiro.sabercraft.client.voyage.craft;

import com.phiro.sabercraft.client.planet.OsmaraClient;

/** Phase 34: whether lamps burn at this hour. */
public final class Lamps {
	private Lamps() {
	}

	public static boolean on() {
		double hour = OsmaraClient.hour(1.0F);
		return OsmaraClient.space() || hour < 6.8 || hour > 17.8 || OsmaraClient.weather(1.0F) > 0.35F;
	}
}
