package com.phiro.sabercraft.voyage.force;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.VoyageSession;

/** Phase 34: what of the world answers to the Force in one session, and what of it goes on now. Made anew whenever the player is put back. */
public final class ForceData {
	public final Map<String, Movable> movables = new LinkedHashMap<>();
	public final Map<String, Lever> levers = new LinkedHashMap<>();
	public final Map<String, EchoPoint> echoes = new LinkedHashMap<>();
	/** Marked ledges of the quests (the map's own are always there). */
	public final List<Vec3> ledges = new ArrayList<>();
	/** What the player holds with it now, and how far off. */
	public @Nullable Movable held;
	public double reach;
	/** What a pull would take now ({@link Movable}, {@link Lever} or a fighter's actor id). */
	public int aim;
	public @Nullable Object aimed;
	/** When each is ready again. */
	public int pushAt;
	public int pullAt;
	public int leapAt;
	public int lampAt;
	/** The player is in a leap: no fall hurts until they stand. */
	public boolean leaping;
	public int leaptAt;
	/** The blade is held up since then (-1: not), and it shines since then. */
	public int lampSince = -1;
	public int shining = -1;
	public @Nullable EchoScene scene;
	public String told = "";

	public static ForceData of(VoyageSession s) {
		return s.data(ForceData.class, ForceData::new);
	}
}
