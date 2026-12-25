package com.phiro.sabercraft.voyage.fight;

import com.phiro.sabercraft.blaster.BlasterType;

/**
 * Phase 34: what someone shoots with: its bolts, their damage, how long one aims before a shot
 * (seen: the rifle comes up), the pause to the next (and its random part), how likely a second shot
 * follows at once, how far it is used and how it sounds.
 */
public record Gun(BlasterType type, float damage, int aim, int pause, int random, float again, double range, String sound) {
	public static final Gun RIFLE = new Gun(BlasterType.E11, 3.0F, 10, 18, 14, 0.4F, 30.0, "blaster.e11");
	public static final Gun PISTOL = new Gun(BlasterType.SE14C, 2.4F, 9, 22, 14, 0.2F, 22.0, "blaster.se14c");
	/** The rapid gun: a burst of light bolts after a long, loud wind-up. */
	public static final Gun RAPID = new Gun(BlasterType.REPEATER, 1.6F, 26, 60, 20, 0.0F, 30.0, "blaster.repeater");
	/** The long rifle: one hard bolt along a line one can see. */
	public static final Gun LONG = new Gun(BlasterType.A280, 7.0F, 34, 55, 25, 0.0F, 64.0, "blaster.a280");
	/** What people of the harbour have under the counter. */
	public static final Gun OLD = new Gun(BlasterType.DL44, 3.0F, 13, 34, 20, 0.0F, 22.0, "blaster.dl44");
	public static final Gun REBEL = new Gun(BlasterType.REBEL, 3.0F, 11, 26, 16, 0.25F, 28.0, "blaster.rebel");
	/** A steady hand from a distance, on the player's side: seldom and well. */
	public static final Gun MARKSMAN = new Gun(BlasterType.A280, 6.0F, 22, 60, 30, 0.0F, 48.0, "blaster.a280");
	public static final Gun PROBE = new Gun(BlasterType.STUN, 1.5F, 12, 26, 12, 0.5F, 20.0, "blaster.ezra");
}
