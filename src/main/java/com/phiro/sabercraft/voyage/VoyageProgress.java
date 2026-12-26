package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import com.phiro.sabercraft.story.StoryDifficulty;

/**
 * Phase 34: what one player has done in the second chapter, saved in
 * {@code <world>/sabercraft/story/<uuid>.ch2.json}. The first chapter keeps its own file, which this
 * one never touches; what was decided there is taken over as {@code ch1.*} when this one begins.
 *
 * <p>A quest is always at the beginning of a stage: what happens within a stage and must not
 * outlast it is kept in flags that begin with {@code tmp.} (never saved, forgotten when the stage
 * begins again).
 */
public final class VoyageProgress {
	public static final int FORMAT = 1;
	/** The stage of a quest that is over. */
	public static final String DONE = "done";

	public int format = FORMAT;
	/** Whether the player is in the chapter now (their own things are in the stash). */
	public boolean active;
	/** Whether the chapter was begun at all, and whether it was ever finished. */
	public boolean started;
	public boolean finished;
	public String difficulty = StoryDifficulty.NORMAL.id;
	/** What is known, decided, found and done. Flags {@code w.*} are changes to the world that show ({@code w.fort.gate.open}). */
	public Set<String> flags = new TreeSet<>();
	/** Everything counted: {@code credits}, {@code resonance}, the levels of upgrades ({@code up.lamp})... */
	public Map<String, Integer> counts = new TreeMap<>();
	/** The quests begun: their stage, or {@link #DONE}. */
	public Map<String, String> quests = new LinkedHashMap<>();
	/** The quest shown on the screen. */
	public String tracked = "";
	/** The quest whose stage began last (after a failure one is put back at its place). */
	public String latest = "";
	/** Answers given that are offered only once ({@code conversation.line.answer}). */
	public Set<String> said = new TreeSet<>();
	/** Entries of the journal, places found, people met, in the order it happened. */
	public List<String> journal = new ArrayList<>();
	public Set<String> places = new LinkedHashSet<>();
	public Set<String> people = new LinkedHashSet<>();
	/** The ground one has walked, as the chart keeps it (see {@link Places}). */
	public String walked = "";
	/** The last safe place (where one is put back outside a quest's own places, and after a login). */
	public String safePlace = "";
	public double safeX;
	public double safeY;
	public double safeZ;
	public float safeYaw;
	/** Where one left while one was free to go anywhere, and stood there in peace: whoever comes back stands there again (empty: at the safe place). */
	public String leftPlace = "";
	public double leftX;
	public double leftY;
	public double leftZ;
	public float leftYaw;
	/** The clock: the day since the chapter began, the hour (0 to 24). */
	public int day = 1;
	public double hour = 17.5;
	/** The whole file as it was when each main quest began (for playing it again). */
	public Map<String, String> snapshots = new LinkedHashMap<>();
	/**
	 * The finished main quest that is played once more in this file, empty: the story itself. The
	 * story's own file lies untouched meanwhile; {@link #story} is what stands in it.
	 */
	public String replay = "";
	public transient VoyageProgress story;
	/** How often one was put back, how long one played (ticks). */
	public int failures;
	public long ticks;

	// The way back out of the chapter.
	public String returnDimension = "";
	public double returnX;
	public double returnY;
	public double returnZ;
	public float returnYaw;
	public float returnPitch;
	public String returnMode = "survival";
	public List<String> ownDroids = new ArrayList<>();
	public boolean stashed;

	/** After reading a file (written by an older version, or by hand): nothing is missing. */
	VoyageProgress complete() {
		VoyageProgress fresh = new VoyageProgress();
		this.flags = new TreeSet<>(this.flags == null ? fresh.flags : this.flags);
		this.counts = new TreeMap<>(this.counts == null ? fresh.counts : this.counts);
		this.quests = new LinkedHashMap<>(this.quests == null ? fresh.quests : this.quests);
		this.said = new TreeSet<>(this.said == null ? fresh.said : this.said);
		this.journal = new ArrayList<>(this.journal == null ? fresh.journal : this.journal);
		this.places = new LinkedHashSet<>(this.places == null ? fresh.places : this.places);
		this.people = new LinkedHashSet<>(this.people == null ? fresh.people : this.people);
		this.snapshots = new LinkedHashMap<>(this.snapshots == null ? fresh.snapshots : this.snapshots);
		this.ownDroids = new ArrayList<>(this.ownDroids == null ? fresh.ownDroids : this.ownDroids);
		this.walked = this.walked == null ? "" : this.walked;
		this.replay = this.replay == null ? "" : this.replay;
		this.tracked = this.tracked == null ? "" : this.tracked;
		this.latest = this.latest == null ? "" : this.latest;
		this.safePlace = this.safePlace == null ? "" : this.safePlace;
		this.leftPlace = this.leftPlace == null ? "" : this.leftPlace;
		this.difficulty = this.difficulty == null ? fresh.difficulty : this.difficulty;
		return this;
	}
}
