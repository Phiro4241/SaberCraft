package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.interior.ShipInteriors;
import com.phiro.sabercraft.network.PlanetStatePayload;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.network.VoyagePayload;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.OsmaraWorld;
import com.phiro.sabercraft.story.StoryDifficulty;
import com.phiro.sabercraft.voyage.fight.Battle;
import com.phiro.sabercraft.voyage.vehicle.Craft;

/**
 * Phase 34: one player in the second chapter: where they are, what is known, who is about, which
 * quests run. This is what quests, films and everything else of the chapter are written with.
 */
public final class VoyageSession {
	/** How far the people near the player are told to the client, and how near things to use. */
	private static final double SEEN = 104.0;
	private static final double SPOTS = 28.0;
	/** How long a day takes: hours a tick (half an hour for a day and a night). */
	static final double PACE = 24.0 / (30.0 * 60.0 * 20.0);
	/** The pause between a failure and being put back (ticks). */
	private static final int FALLING = 26;

	public final UUID player;
	public final MinecraftServer server;
	public final RandomSource random = RandomSource.create();
	VoyageProgress progress;
	/** The number of this player's planet, and the corner of the Falcon's plot. */
	final int index;
	final BlockPos falcon;
	private String place = Where.PLANET;

	private final Map<String, Actor> actors = new LinkedHashMap<>();
	private final Map<String, Spot> spots = new LinkedHashMap<>();
	private final Map<Class<?>, Object> data = new HashMap<>();
	private final Map<String, Integer> timers = new HashMap<>();
	private final Map<String, Integer> stageAge = new HashMap<>();
	/** Notes for one stage only ({@link Quest#tidy()}), by the quest whose code made them. */
	private final Map<String, Set<String>> notes = new HashMap<>();
	private final List<Later> later = new ArrayList<>();
	/** Something that was put off runs now. */
	private boolean late;
	private final Map<String, Ways> ways = new HashMap<>();

	private record Later(int at, String quest, Runnable then) {
	}

	/** The quest whose code runs now (what it casts and lays out belongs to it). */
	private String current = "";
	private boolean restored;
	private int failing;
	private String failure = "";
	private int ticks;
	boolean dirty = true;
	private boolean unsaved;
	/** Which quest made a change of the world that does not last. */
	private final Map<String, String> shownBy = new HashMap<>();
	private boolean worldDirty = true;
	/** What of it is on its way just now. */
	private final Gates gates = new Gates(this);

	@Nullable VoyageTalk talk;
	@Nullable FilmRun film;
	/** That nobody stands in somebody else. */
	final Room room = new Room(this);
	/** Only for checks that let the story go by itself: hears what else the client would be told, and the client nothing. */
	java.util.function.@Nullable BiConsumer<String, CompoundTag> listener;

	private float tide;
	private float weather;
	private double hourTo = Double.NaN;
	private double hourStep;
	private String music = "";
	private @Nullable String musicNow;
	private final Set<Integer> told = new HashSet<>();
	private final Map<Integer, String> toldLook = new HashMap<>();
	private String spotsTold = "";
	private @Nullable Vec3 markerTold;
	private final OwnWay ownWay = new OwnWay();

	VoyageSession(UUID player, MinecraftServer server, VoyageProgress progress, int index, BlockPos falcon) {
		this.player = player;
		this.server = server;
		this.progress = progress;
		this.index = index;
		this.falcon = falcon;
	}

	// --- The player and where they are -----------------------------------------------------------------

	public ServerPlayer player() {
		return this.server.getPlayerList().getPlayer(this.player);
	}

	/** {@link Where#PLANET}, {@link Where#FALCON} or {@link Where#SPACE}. */
	public String place() {
		return this.place;
	}

	public boolean on(String place) {
		return this.place.equals(place);
	}

	public ServerLevel level() {
		return this.level(this.place);
	}

	public ServerLevel level(String place) {
		return java.util.Objects.requireNonNull(this.server.getLevel(Where.FALCON.equals(place) ? ShipInteriors.DIMENSION : Osmara.DIMENSION));
	}

	/** The corner of a place in its level. */
	public BlockPos origin(String place) {
		return switch (place) {
			case Where.FALCON -> this.falcon;
			case Where.SPACE -> Osmara.origin(this.index).offset(Osmara.ORBIT_OFFSET, 0, 0);
			default -> Osmara.origin(this.index);
		};
	}

	public BlockPos origin() {
		return this.origin(this.place);
	}

	/** A point of the player's place in the world, and back. */
	public Vec3 world(Vec3 at) {
		return at.add(Vec3.atLowerCornerOf(this.origin()));
	}

	public Vec3 local(Vec3 world) {
		return world.subtract(Vec3.atLowerCornerOf(this.origin()));
	}

	/** Where the player is, in the space of their place. */
	public Vec3 pos() {
		return this.local(this.player().position());
	}

	/** How far somebody is from where one sees them: from the player, or in a film from its camera, if that is nearer. */
	double seenFrom(Actor a) {
		Vec3 camera = this.film == null ? null : this.film.camera();
		double far = a.distance(this.pos());
		return camera == null ? far : Math.min(far, a.distance(camera));
	}

	public Vec3 eye() {
		return this.local(this.player().getEyePosition());
	}

	/** Puts the player there at once (behind black, or where it is not seen). */
	public void tp(Where where) {
		ServerPlayer player = this.player();

		if (player.getVehicle() != null) {
			player.stopRiding();
		}

		boolean other = !where.place().equals(this.place);
		this.place = where.place();

		if (Where.FALCON.equals(where.place())) {
			ShipInteriors.storyBoard(player, Voyage.owner(this.player), Where.FALCON, where.at(), where.yaw());
		} else {
			Vec3 at = where.at().add(Vec3.atLowerCornerOf(this.origin(where.place())));

			if (other) {
				this.planet(true);
			}

			player.teleportTo(this.level(where.place()), at.x, at.y, at.z, Set.of(), where.yaw(), 0.0F, true);
			player.setDeltaMovement(Vec3.ZERO);
			player.resetFallDistance();
		}

		this.dirty = true;
	}

	/** Puts the player down where one can stand: beside whatever fills that place by now. */
	public void put(Where where) {
		if (Where.PLANET.equals(where.place()) && com.phiro.sabercraft.planet.OsmaraMap.get().ready()) {
			java.util.Set<String> shown = com.phiro.sabercraft.planet.OsmaraWorld.shown(com.phiro.sabercraft.planet.Osmara.index(this.origin(Where.PLANET).getX()));
			this.tp(new Where(where.place(), Ways.over(shown).free(where.at()), where.yaw()));
		} else {
			this.tp(where);
		}
	}

	/** Behind black: out of the picture, there, and back into it. {@code then} is called as the picture comes back. */
	public void travel(Where where, @Nullable Runnable then) {
		this.fade(12, 10, 14, "");
		this.after(13, () -> {
			this.put(where);

			if (then != null) {
				then.run();
			}
		});
	}

	public boolean near(Vec3 at, double radius) {
		return this.pos().distanceToSqr(at) <= radius * radius;
	}

	/** Whether the player is that near to a mark (or a spot aboard). */
	public boolean near(String where, double radius) {
		Where at = Where.of(where);
		return at.place().equals(this.place) && this.near(at.at(), radius);
	}

	/** Whether the player is in a zone of the map (any whose name begins with that). */
	public boolean in(String zone) {
		return this.on(Where.PLANET) && OsmaraMap.get().zone(this.pos(), zone) != null;
	}

	/** The name of the zone with that prefix the player is in, or empty. */
	public String zone(String prefix) {
		OsmaraMap.Zone zone = this.on(Where.PLANET) ? OsmaraMap.get().zone(this.pos(), prefix) : null;
		return zone == null ? "" : zone.name();
	}

	// --- What is known -----------------------------------------------------------------------------------

	public VoyageProgress progress() {
		return this.progress;
	}

	public StoryDifficulty difficulty() {
		return StoryDifficulty.of(this.progress.difficulty);
	}

	public boolean has(String flag) {
		return this.progress.flags.contains(flag);
	}

	public void set(String flag) {
		if (this.progress.flags.add(flag)) {
			this.noted(flag);
			this.changed(flag);
		}
	}

	/** Notes of the running stage go with it, but not what the player wears, holds or sees. */
	private static final Set<String> KEPT = Set.of("tmp.lamp", "tmp.lamp.full", "tmp.unarmed", "tmp.bound", "tmp.silence");
	private static final List<String> KEPT_ALL = List.of("tmp.w.", "tmp.pick.", "tmp.wave.", "tmp.cleared.", "tmp.called.", "tmp.mate.");

	private void noted(String name) {
		if (!name.startsWith("tmp.") || this.current.isEmpty() || KEPT.contains(name) || KEPT_ALL.stream().anyMatch(name::startsWith)) {
			return;
		}

		Quest quest = Quests.get(this.current);

		if (quest != null && quest.tidy) {
			this.notes.computeIfAbsent(this.current, x -> new HashSet<>()).add(name);
		}
	}

	public void unset(String flag) {
		if (this.progress.flags.remove(flag)) {
			this.changed(flag);
		}
	}

	/**
	 * Forgets every flag and count whose name begins so. (What is {@code tmp.} falls by itself only when
	 * a stage begins <em>again</em>, not when the next one begins: a quest whose stages use the same
	 * names clears them here.)
	 */
	public void forget(String names) {
		boolean any = this.progress.flags.removeIf(flag -> flag.startsWith(names));
		any |= this.progress.counts.keySet().removeIf(count -> count.startsWith(names));

		if (any) {
			this.dirty = true;
			this.worldDirty = true;
			this.unsaved |= !names.startsWith("tmp.");
		}
	}

	public void set(String flag, boolean on) {
		if (on) {
			this.set(flag);
		} else {
			this.unset(flag);
		}
	}

	private void changed(String flag) {
		this.dirty = true;

		if (flag.startsWith("w.")) {
			this.worldDirty = true;
		}

		this.unsaved |= !flag.startsWith("tmp.");
	}

	/** Shows or takes back a change to the world (an overlay of the map); {@code tmp}: only while the stage lasts. */
	public void show(String overlay, boolean on) {
		this.atOnce(overlay);
		this.set("w." + overlay, on);
	}

	/** Whether this change to the world is there by now, with nothing of it still on its way. */
	public boolean stands(String overlay) {
		return this.gates.stands(overlay, this.overlays());
	}

	/** Every door and floor that is on its way has arrived. */
	void atOnce() {
		this.gates.allSudden();
		this.worldDirty = true;
	}

	/** (Nobody sees how it comes about while a film is skipped or a stage begins again.) */
	private void atOnce(String overlay) {
		if (this.restored || this.skipping()) {
			this.gates.sudden(overlay);
		}
	}

	/** A change to the world that a stage makes and that is gone when it begins again, and once its quest is over. */
	public void showNow(String overlay, boolean on) {
		this.atOnce(overlay);
		this.set("tmp.w." + overlay, on);
		this.shownBy.put(overlay, this.current);
		this.worldDirty = true;
	}

	public int count(String name) {
		return this.progress.counts.getOrDefault(name, 0);
	}

	public void count(String name, int value) {
		Integer before = this.progress.counts.put(name, value);

		if (before == null || before != value) {
			this.noted(name);
			this.dirty = true;
			this.unsaved |= !name.startsWith("tmp.");
		}
	}

	public int add(String name, int amount) {
		int now = this.count(name) + amount;
		this.count(name, now);
		return now;
	}

	/** Credits earned (or, below 0, spent); shown on the screen. */
	public void give(int credits) {
		this.add("credits", credits);
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "credits");
		tag.putInt("amount", credits);
		this.cue("gain", tag);
	}

	/** Resonance found: what saber techniques are learnt with. */
	public void resonance(int amount) {
		this.add("resonance", amount);
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "resonance");
		tag.putInt("amount", amount);
		this.cue("gain", tag);
	}

	/** Something is found and kept: a flag {@code got.<item>}, shown with its name ({@code item.<item>}). */
	public boolean item(String item) {
		if (this.has("got." + item)) {
			return false;
		}

		this.set("got." + item);
		CompoundTag tag = new CompoundTag();
		tag.putString("what", item);
		tag.putInt("amount", 1);
		this.cue("gain", tag);
		return true;
	}

	/** An entry in the journal ({@code note.<id>.title}, {@code note.<id>}). */
	public void note(String id) {
		if (!this.progress.journal.contains(id)) {
			this.progress.journal.add(id);
			this.dirty = true;
			this.unsaved = true;
			this.toast("note", "note." + id + ".title");
		}
	}

	// --- Quests -----------------------------------------------------------------------------------------

	/** Whether the quest runs (begun and not over). */
	public boolean active(String quest) {
		String stage = this.progress.quests.get(quest);
		return stage != null && !VoyageProgress.DONE.equals(stage);
	}

	public boolean done(String quest) {
		return VoyageProgress.DONE.equals(this.progress.quests.get(quest));
	}

	/** Whether that stage goes on now ({@code quest.stage}). */
	public boolean at(String stage) {
		int dot = stage.indexOf('.');
		return dot > 0 && stage.substring(dot + 1).equals(this.progress.quests.get(stage.substring(0, dot)));
	}

	/** Whether that stage is over ({@code quest.stage}): a later one goes on, or the whole quest is done. */
	public boolean past(String stage) {
		int dot = stage.indexOf('.');
		Quest quest = dot < 0 ? null : Quests.get(stage.substring(0, dot));
		String now = quest == null ? null : this.progress.quests.get(quest.id);

		if (now == null) {
			return false;
		}

		int index = quest.order().indexOf(stage.substring(dot + 1));
		return index >= 0 && (VoyageProgress.DONE.equals(now) || quest.order().indexOf(now) > index);
	}

	public Quest.@Nullable Stage stage(String quest) {
		Quest q = Quests.get(quest);
		String stage = this.progress.quests.get(quest);
		return q == null || stage == null ? null : q.get(stage);
	}

	/** The quest shown on the screen: the chosen one, or one in the middle of something that cannot be left. */
	private String shown() {
		Quest.Stage chosen = this.stage(this.progress.tracked);

		if (chosen == null || chosen.travels()) {
			for (String id : this.progress.quests.keySet()) {
				Quest.Stage stage = this.stage(id);

				if (stage != null && !stage.travels()) {
					return id;
				}
			}
		}

		return this.progress.tracked;
	}

	/** The stages that go on now, the shown quest's first. */
	public List<Quest.Stage> stages() {
		List<Quest.Stage> list = new ArrayList<>();
		String shown = this.shown();

		for (String id : List.copyOf(this.progress.quests.keySet())) {
			Quest.Stage stage = this.stage(id);

			if (stage != null) {
				list.add(id.equals(shown) ? 0 : list.size(), stage);
			}
		}

		return list;
	}

	/** Begins a quest (nothing if it was begun already). */
	public void start(String quest) {
		Quest q = Quests.get(quest);

		if (q == null) {
			SaberCraft.LOGGER.warn("Voyage: no quest {}", quest);
			return;
		}

		if (this.progress.quests.containsKey(quest)) {
			return;
		}

		if (q.main() && !quest.equals(this.read) && !Vehicles.riding(this)) {
			// (First its card, as soon as nobody speaks any more; the mission begins once that has been read.)
			this.announced = quest;
			this.announcedAt = this.ticks;
			return;
		}

		this.progress.quests.put(quest, "");

		if (q.main()) {
			this.progress.quests.remove(quest);
			this.progress.snapshots.put(quest, VoyageStore.snapshot(this.progress));
			this.progress.quests.put(quest, "");
		}

		if (q.main()) {
			// (What the mission before beat and left open is not this one's.)
			this.progress.flags.removeIf(flag -> flag.startsWith("tmp.cleared.") || flag.startsWith("tmp.beaten.") || flag.startsWith("tmp." + quest + "."));
		}

		if (q.main() || this.progress.tracked.isEmpty()) {
			this.progress.tracked = quest;
		}

		if (!q.secret) {
			CompoundTag tag = new CompoundTag();
			tag.putString("quest", quest);
			tag.putInt("number", q.number);
			tag.putBoolean("read", quest.equals(this.read));
			this.cue("quest", tag);
		}

		this.go(quest, q.first().id);
	}

	// --- Words that have the picture for themselves ------------------------------------------------------------------

	/** Nobody has to read faster than this (ticks): a card stays until the player puts it away. */
	private static final int NO_HURRY = 20 * 60 * 60;
	/** The main mission whose card comes next (empty: none), and the one whose card was put away last. */
	private String announced = "";
	private int announcedAt;
	private String read = "";
	/** Until when somebody said something in passing. */
	private int heard;
	/** When a film was running last: a mission that ends with one goes over into its card without a look at the world. */
	private int filmed = -1000;
	/** The mission that was finished last, and when: its successor's card says so. */
	private String over = "";
	private int overAt = -1000;
	/** So long until the words of a fade have the picture for themselves (0: none are on their way). */
	private int wordsIn;
	private String words = "";
	private int wordsStay;
	/** So long the story waits at most for somebody who reads; 0: nobody does. */
	private int reading;

	/** Whether the story stands still because the player reads. */
	public boolean reading() {
		return this.reading > 0;
	}

	/**
	 * Before anything else of a tick: whether all has to wait. Nothing goes on meanwhile, no time passes for what
	 * is to come: however long somebody reads, everything after it happens as it was meant to.
	 */
	private boolean waits() {
		if (this.reading > 0) {
			if (--this.reading == 0) {
				this.goOn();
			}

			return true;
		}

		if (this.wordsIn > 0 && --this.wordsIn == 0) {
			CompoundTag tag = new CompoundTag();
			tag.putString("words", this.words);
			tag.putInt("stay", this.wordsStay);
			this.open("card", tag);
			this.reading = 1200;
			return true;
		}

		if (!this.announced.isEmpty() && this.film == null && this.talk == null && this.wordsIn == 0
				&& (this.ticks >= this.heard || this.ticks - this.announcedAt > 200 || this.announcedAt - this.filmed <= 2)) {
			Quest q = Quests.get(this.announced);
			CompoundTag tag = new CompoundTag();
			tag.putString("quest", this.announced);
			tag.putInt("number", q == null ? 0 : q.number);
			tag.putString("done", this.ticks - this.overAt < 400 ? this.over : "");
			this.open("card", tag);
			this.reading = NO_HURRY;
			return true;
		}

		return false;
	}

	/** A card of its own (the story waits for whoever reads it). */
	public void card(CompoundTag tag) {
		this.open("card", tag);
		this.reading = NO_HURRY;
	}

	/** It has been read (or put away). */
	private void goOn() {
		this.reading = 0;

		if (this.failing > 0) {
			this.failing = 1;
		} else if (!this.announced.isEmpty()) {
			this.read = this.announced;
			this.announced = "";
			this.start(this.read);
		}
	}

	/** Goes to a stage of a quest. */
	public void go(String quest, String stage) {
		Quest q = Quests.get(quest);
		Quest.Stage next = q == null ? null : q.get(stage);

		if (next == null) {
			SaberCraft.LOGGER.warn("Voyage: no stage {}.{}", quest, stage);
			return;
		}

		if (q.main() && !this.announced.isEmpty()) {
			// (Another way into a mission: nothing is left to be announced.)
			this.announced = "";
			this.reading = 0;
		}

		this.leaveStage(quest);
		this.progress.quests.put(quest, stage);
		this.progress.latest = quest;
		this.enterStage(next, false);
		this.dirty = true;
		this.save();
	}

	/** The next stage of a quest, if it is at {@code stage} still (or it is over). */
	public void next(String quest, String stage) {
		Quest q = Quests.get(quest);

		if (q == null || !stage.equals(this.progress.quests.get(quest))) {
			return;
		}

		if (this.late && this.talk != null) {
			// (By the clock, while somebody is still speaking with the player: that is heard to its end first.)
			this.as(quest, () -> this.after(12, () -> this.next(quest, stage)));
			return;
		}

		String after = q.after(stage);

		if (after == null) {
			this.finish(quest);
		} else {
			this.go(quest, after);
		}
	}

	/** The next stage of the quest whose code runs. */
	public void next() {
		String stage = this.progress.quests.get(this.current);

		if (stage != null) {
			this.next(this.current, stage);
		}
	}

	/** A quest is over. */
	public void finish(String quest) {
		Quest q = Quests.get(quest);

		if (q == null || !this.active(quest)) {
			return;
		}

		this.leaveStage(quest);
		this.progress.quests.put(quest, VoyageProgress.DONE);
		this.actors.values().forEach(this::called);

		if (quest.equals(this.progress.tracked)) {
			this.progress.tracked = "";

			for (Quest.Stage stage : this.stages()) {
				this.progress.tracked = stage.quest.id;

				if (stage.quest.main()) {
					break;
				}
			}
		}

		this.release(quest);

		// (The light of its last film does not shine into the next story.)
		if (this.shownBy.entrySet().removeIf(shown -> shown.getValue().equals(quest) && this.progress.flags.remove("tmp.w." + shown.getKey()))) {
			this.worldDirty = true;
		}

		if (q.main()) {
			this.over = quest;
			this.overAt = this.ticks;
		}

		if (!q.secret) {
			CompoundTag tag = new CompoundTag();
			tag.putString("quest", quest);
			tag.putInt("number", q.number);
			tag.putBoolean("done", true);
			this.cue("quest", tag);
		}

		if (q.reward != null) {
			this.as(quest, () -> q.reward.accept(this));
		}

		this.dirty = true;
		this.save();

		if (q.main()) {
			// (After a film straight away: the card of the next one comes before the world is seen again.)
			this.after(this.ticks - this.filmed <= 2 ? 1 : 40, this::nextMain);
		}
	}

	/** Set when a finished main quest that was played once more is over (see {@link Voyage#over}). */
	boolean replayed;

	/** The next main mission begins, if none goes on. */
	void nextMain() {
		if (!this.progress.replay.isEmpty()) {
			// (A finished one, once more: only this one.)
			if (!this.progress.quests.containsKey(this.progress.replay)) {
				this.start(this.progress.replay);
			} else if (VoyageProgress.DONE.equals(this.progress.quests.get(this.progress.replay))) {
				if (this.filming() || this.talking() || this.failing()) {
					this.after(20, this::nextMain);
				} else {
					this.replayed = true;
				}
			}

			return;
		}

		if (this.progress.finished || this.stages().stream().anyMatch(stage -> stage.quest.main())) {
			return;
		}

		for (Quest quest : Quests.main()) {
			if (!this.progress.quests.containsKey(quest.id)) {
				this.start(quest.id);
				return;
			}
		}
	}

	/** Something the client is told with the state has changed. */
	public void dirty() {
		this.dirty = true;
	}

	private void leaveStage(String quest) {
		Quest.Stage stage = this.stage(quest);

		if (stage != null && stage.leave != null) {
			this.as(quest, () -> stage.leave.accept(this));
		}

		this.later.removeIf(later -> later.quest.equals(quest) && !quest.isEmpty());
		this.spots.values().removeIf(spot -> spot.quest.equals(quest) && !quest.isEmpty());
		Set<String> old = this.notes.remove(quest);

		if (old != null) {
			this.progress.flags.removeAll(old);
			this.progress.counts.keySet().removeAll(old);
			this.dirty = true;
		}
	}

	private void enterStage(Quest.Stage stage, boolean restored) {
		this.stageAge.put(stage.quest.id, 0);

		if (!Double.isNaN(stage.hour)) {
			this.hour(stage.hour);
		}

		boolean before = this.restored;
		this.restored = restored;
		this.as(stage.quest.id, () -> {
			if (stage.enter != null) {
				stage.enter.accept(this);
			}
		});
		this.restored = before;
	}

	/** Runs something as part of a quest. */
	private void as(String quest, Runnable run) {
		String before = this.current;
		this.current = quest;

		try {
			run.run();
		} catch (RuntimeException e) {
			if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
				throw e;
			}

			// (One wrong step of a story must not end somebody's world: it goes on without that step.)
			SaberCraft.LOGGER.error("Voyage: a step of {} went wrong", quest, e);
		} finally {
			this.current = before;
		}
	}

	/** Whether the stage begins again (after a failure or a login), not for the first time. */
	public boolean restored() {
		return this.restored;
	}

	/** How long the stage of the quest whose code runs has gone on (ticks). */
	public int age() {
		return this.stageAge.getOrDefault(this.current, 0);
	}

	/** Chooses the quest shown on the screen. */
	public void track(String quest) {
		if (this.active(quest)) {
			this.progress.tracked = quest;
			this.dirty = true;
			this.unsaved = true;
		}
	}

	// --- Time ---------------------------------------------------------------------------------------------

	/** Ticks since the session began. */
	public int time() {
		return this.ticks;
	}

	/** Does something later (forgotten when the quest goes on to another stage or one is put back). */
	public void after(int ticks, Runnable then) {
		this.later.add(new Later(this.ticks + Math.max(1, ticks), this.current, then));
	}

	/** Sets a clock running down. */
	public void timer(String name, int ticks) {
		this.timers.put(name, this.ticks + ticks);
	}

	/** Whether a clock still runs. */
	public boolean timer(String name) {
		return this.timers.getOrDefault(name, 0) > this.ticks;
	}

	/** What is left of it. */
	public int left(String name) {
		return Math.max(0, this.timers.getOrDefault(name, 0) - this.ticks);
	}

	/** Whether something may happen again (and if so, not for so long). */
	public boolean every(String name, int ticks) {
		if (this.timer(name)) {
			return false;
		}

		this.timer(name, ticks);
		return true;
	}

	/** The hour of the day (0 to 24). */
	public double hour() {
		return this.progress.hour;
	}

	/** Sets the clock at once (behind black, or a little). A new day begins when it goes back. */
	public void hour(double hour) {
		double off = hour - this.progress.hour;

		if (off < -0.5) {
			this.progress.day++;
		}

		this.progress.hour = hour;
		this.hourTo = Double.NaN;
		this.tide = this.wantedTide();
		this.planet(Math.abs(off) > 0.3);
		this.dirty = true;
	}

	/** The hour goes on quickly to that one within so many ticks (one sees the light change). */
	public void hourTo(double hour, int ticks) {
		double way = hour - this.progress.hour;

		if (way < 0.0) {
			way += 24.0;
		}

		this.hourTo = hour;
		this.hourStep = way / Math.max(1, ticks);
		this.planet(false);
	}

	public boolean night() {
		return this.progress.hour >= 20.5 || this.progress.hour < 5.5;
	}

	/** How high the fog stands: 0 none, 1 as every night (just below the town), more: over the quay. */
	public float tide() {
		return this.tide;
	}

	/** What the hour brings by itself. */
	public static float tideAt(double hour) {
		if (hour >= 18.0) {
			return (float) Math.min(1.0, (hour - 18.0) / 2.5);
		}

		return hour < 4.5 ? 1.0F : hour < 6.5 ? (float) (1.0 - (hour - 4.5) / 2.0) : 0.0F;
	}

	/** The fog's height in the world. */
	public static float tideHeight(float tide) {
		return tide <= 0.0F ? 0.0F : 40.0F + 34.0F * tide;
	}

	private float wantedTide() {
		Quest.Stage by = this.ruling(stage -> !Float.isNaN(stage.tide));

		if (this.data.get(TideHold.class) instanceof TideHold hold) {
			return hold.tide;
		}

		return by != null ? by.tide : tideAt(this.progress.hour);
	}

	private record TideHold(float tide, boolean film) {
	}

	/** Holds the fog at a height until {@link #tideFree} (besides what the stage says); in a film: until that is over. */
	public void tideHold(float tide) {
		this.data.put(TideHold.class, new TideHold(tide, this.film != null));
	}

	/** A film is over: the fog is as the stage and the hour want it again. */
	void tideAfterFilm() {
		if (this.data.get(TideHold.class) instanceof TideHold hold && hold.film) {
			this.tideFree();
		}
	}

	public void tideFree() {
		this.data.remove(TideHold.class);
	}

	private record FogHold(double height) {
	}

	/** The fog stands exactly that high in the world, whatever the hour says (a flood that comes up out of a depth); NaN: no more. */
	public void fogAt(double height) {
		if (Double.isNaN(height)) {
			this.data.remove(FogHold.class);
		} else {
			this.data.put(FogHold.class, new FogHold(height));
		}
	}

	/** How high the fog stands now in the world. */
	public double fogHeight() {
		return this.data.get(FogHold.class) instanceof FogHold hold ? hold.height : tideHeight(this.tide);
	}

	/** How bad the weather is meant to be now (0..1). */
	public float weather() {
		Quest.Stage by = this.ruling(stage -> !Float.isNaN(stage.weather));
		return by != null ? by.weather : this.weather;
	}

	/** How bad the weather gets (0..1), gradually. */
	public void weather(float weather) {
		this.weather = weather;
		this.planet(false);
	}

	Quest.@Nullable Stage ruling(java.util.function.Predicate<Quest.Stage> says) {
		Quest.Stage found = null;

		for (Quest.Stage stage : this.stages()) {
			if (says.test(stage) && (found == null || stage.quest.main() || stage.quest.id.equals(this.progress.latest))) {
				found = stage;
			}
		}

		return found;
	}

	/** Whether the residents live their day (no quest has the town to itself). */
	public boolean life() {
		return this.ruling(stage -> !stage.life) == null;
	}

	/** Whether the clock stands still (a stage says so). */
	public boolean still() {
		return this.ruling(stage -> stage.still) != null;
	}

	/** Something changed that is saved but not shown. */
	void keep() {
		this.unsaved = true;
	}

	/** Whether one may travel by the map now; else why not (a text key). */
	public @Nullable String travelRefused() {
		if (this.film != null || this.talk != null || this.failing > 0) {
			return "map.travel.not_now";
		}

		if (this.data.get(Threat.class) instanceof Threat threat && threat.until > this.ticks) {
			return "map.travel.enemies";
		}

		return this.ruling(stage -> !stage.travel) != null ? "map.travel.quest" : null;
	}

	private static final class Threat {
		int until;
	}

	/** Someone is after the player: no journeys, no rest, the music of a fight for a while. */
	public void threat(int ticks) {
		Threat threat = this.data(Threat.class, Threat::new);
		threat.until = Math.max(threat.until, this.ticks + ticks);
	}

	/** Nobody is after the player any more, as from now (a bout is over). */
	public void threatOff() {
		if (this.data.get(Threat.class) instanceof Threat threat) {
			threat.until = this.ticks;
		}
	}

	/** What the client knows of it. */
	private boolean threatTold;

	public boolean threatened() {
		return this.data.get(Threat.class) instanceof Threat threat && threat.until > this.ticks;
	}

	// --- People and things ------------------------------------------------------------------------------------

	public @Nullable Actor actor(String key) {
		return this.actors.get(key);
	}

	public Collection<Actor> actors() {
		return this.actors.values();
	}

	/** Everyone in the player's place within that distance (not hidden), nearest first. */
	public List<Actor> around(Vec3 at, double radius) {
		List<Actor> list = new ArrayList<>();

		for (Actor actor : this.actors.values()) {
			if (!actor.hidden && actor.place.equals(this.place) && at.distanceToSqr(actor.pos()) <= radius * radius) {
				list.add(actor);
			}
		}

		list.sort(java.util.Comparator.comparingDouble(actor -> actor.pos().distanceToSqr(at)));
		return list;
	}

	/** Adds an actor of one's own making. */
	public Actor add(Actor actor) {
		this.called(actor);
		actor.quest = actor.quest.isEmpty() ? this.current : actor.quest;
		this.actors.put(actor.key, actor);
		return actor;
	}

	/**
	 * Someone is there for the quest whose code runs: made if they are not about yet, else taken
	 * from their day (a resident) and put there.
	 */
	public Actor cast(String key, Where where) {
		Actor actor = this.actors.get(key);

		if (actor == null) {
			actor = People.make(key, where);
			this.actors.put(key, actor);
		} else {
			actor.at(where);
			actor.hidden = false;
			actor.pose = Actor.Pose.STAND;
			actor.act("");

			if (actor.quest.isEmpty()) {
				// (Called away from their day: what they were carrying just then stays there.)
				actor.hold("");
			}

			// (As somebody newly made is: not as an earlier scene left them.)
			actor.close();
			actor.attentive = true;
			actor.talks = true;
		}

		this.dress(actor);
		this.called(actor);
		actor.quest = this.current;
		return actor;
	}

	/** Somebody who has come back is called by his name, wherever he is met from then on; and what has been done to the astromech one sees on him. */
	private void called(Actor actor) {
		if (actor.key.equals("jorin") && this.has("c2.jorin.home")) {
			actor.name = "who.jorin.named";
		} else if (actor.key.equals("r2v7")) {
			// (A drawing on his dome; soot on his left side. See {@code figure/Astromech}.)
			actor.state = (this.done("m4") && !this.done("m6") ? 1 : 0) | (this.done("m8") && !this.done("m10") ? 2 : 0);
		} else if (actor.key.equals("m31")) {
			// (On his own wheels again, wherever he stood before.)
			actor.state = 0;
		}
	}

	/** What some of them wear by now: what people say of their clothes is to be seen on them. */
	public void dress(Actor actor) {
		switch (actor.key) {
			// (He took his uniform off before he came, and puts it on once more for a single errand. While he is in the sick bay he wears its gown.)
			case "hale" -> actor.look = this.current.equals("m9") ? "hale" : this.done("m4") && !this.done("m7") ? "hale:gown" : "hale:plain";
			case "denn" -> actor.look = this.done("m10") ? "denn:plain" : this.has("c2.denn.free") ? "denn:bare" : "denn";
			case "mira" -> actor.look = this.has("c2.mira.left") ? "mira:plain" : "mira";
			// (His hands are hurt until he has been out with somebody who does the pulling.)
			case "bo" -> actor.look = this.done("s1") || this.done("m8") ? "bo" : "bo:bound";
			default -> {
			}
		}
	}

	/**
	 * The same for somebody who may be about already from the scene before: they go on from where they are (nobody is
	 * put a step further before the player's eyes), and only whoever is not there, or too far off, is put there.
	 */
	public Actor stays(String key, Where where, double near) {
		Actor actor = this.actors.get(key);

		if (this.restored() || actor == null || actor.hidden || actor.down() || actor.pose != Actor.Pose.STAND || !actor.place.equals(where.place()) || actor.distance(where.at()) > near) {
			return this.cast(key, where);
		}

		actor.act("");
		actor.close();
		actor.attentive = true;
		actor.talks = true;
		actor.quest = this.current;
		return actor;
	}

	public Actor cast(String key, String where) {
		return this.cast(key, Where.of(where));
	}

	/** Someone of a kind without a name of their own ({@code storm}, {@code docker}). */
	public Actor cast(String key, String look, Where where) {
		Actor actor = new Actor(key, look, where);
		People.fit(actor);
		this.called(actor);
		actor.quest = this.current;
		this.actors.put(key, actor);
		return actor;
	}

	/** They are not needed any more: a resident goes back to their day, anyone else is gone. */
	public void dismiss(String key) {
		Actor actor = this.actors.get(key);

		if (actor != null) {
			actor.quest = "";

			if (Residents.keeps(this, key) && !(this.film != null && this.stranded(actor))) {
				actor.brain = null;
				actor.stop();
				actor.act("");
				actor.talk = "";
			} else {
				this.actors.remove(key);
			}
		}
	}

	/** Far from where a resident would be now: nobody walks that way back in the middle of a picture. */
	private boolean stranded(Actor actor) {
		Where home = Residents.where(this, actor.key);
		return home == null || !home.place().equals(actor.place) || home.at().distanceTo(actor.pos()) > 64.0;
	}

	/**
	 * They have gone in somewhere (up a ramp, through a door) and are not to be seen out here any more, whoever they are. (A
	 * resident who is only dismissed stays standing where they were until nobody looks; see {@link #dismiss}.)
	 */
	public void away(String key) {
		Actor actor = this.actors.get(key);

		if (actor != null) {
			this.remove(actor);
		}
	}

	/** Somebody has got where they went: they are no longer about as soon as nobody looks at them there. */
	public void gone(String key) {
		Actor actor = this.actors.get(key);

		if (actor != null) {
			this.gone(actor, actor.pos(), 200);
		}
	}

	private void gone(Actor actor, Vec3 at, int more) {
		// (Unless they have been called on for something else meanwhile.)
		if (this.actors.get(actor.key) != actor || actor.walking() || actor.distance(at) > 0.6) {
			return;
		}

		if (more <= 0 || this.film != null || this.blind() || !actor.place.equals(this.place) || !Battle.watched(this, actor.pos())) {
			this.dismiss(actor.key);
		} else {
			this.after(10, () -> this.gone(actor, at, more - 1));
		}
	}

	/** Everyone and everything a quest had is given back. */
	void release(String quest) {
		for (Actor actor : List.copyOf(this.actors.values())) {
			if (actor.quest.equals(quest)) {
				this.dismiss(actor.key);
			}
		}

		this.spots.values().removeIf(spot -> spot.quest.equals(quest));
	}

	public void remove(Actor actor) {
		this.actors.remove(actor.key, actor);
	}

	/** Beaten: lies down, and is gone after a while when nobody looks. */
	public void fall(Actor actor) {
		actor.stop();
		actor.health = 0.0F;
		actor.pose = Actor.Pose.DOWN;
		actor.act("");
		actor.talks = false;
		actor.mark = 0;
		actor.remember("fell", this.ticks);
	}

	/**
	 * Someone goes somewhere on foot ({@code speed} blocks a second: 1.4 strolling, 2.4 in a hurry,
	 * 4.5 running); then {@code then}. Without a way there (or too far off to be seen) they are
	 * there after the time it would take.
	 */
	public void walk(Actor actor, Where to, double speed, @Nullable Runnable then) {
		if (!to.place().equals(actor.place)) {
			actor.at(to);

			if (then != null) {
				then.run();
			}

			return;
		}

		Ways ways = this.ways(actor.place);
		String quest = this.current;
		Runnable arrived = then == null ? null : () -> this.as(quest, then);
		// (Whoever sits gets up first, beside the seat, and not on it or on the table before it.)
		boolean sits = actor.pose == Actor.Pose.SIT || actor.pose == Actor.Pose.LIE || actor.pose == Actor.Pose.GROUND;
		List<Vec3> way = actor.place.equals(this.place) && ways.loaded(actor.x, actor.z) && ways.loaded(to.at().x, to.at().z)
				? sits ? ways.beside(actor.where(), true, to, false, 24000) : ways.find(actor.pos(), to.at(), 24000) : null;

		if (sits) {
			actor.pose = Actor.Pose.STAND;
		}

		if (way == null) {
			// Straight there, as far as nobody sees it; the distance keeps its time.
			way = List.of(to.at());

			if (this.near(actor.pos(), 60.0) && this.on(actor.place)) {
				SaberCraft.LOGGER.debug("Voyage: no way for {} from {} to {}", actor.key, actor.pos(), to.at());
			}
		}

		actor.pose = actor.pose == Actor.Pose.CROUCH ? Actor.Pose.CROUCH : Actor.Pose.STAND;
		actor.act("");
		actor.walk(way, (float) speed, to.yaw(), arrived);
	}

	public void walk(String key, String to, double speed, @Nullable Runnable then) {
		Actor actor = this.actor(key);

		if (actor != null) {
			this.walk(actor, Where.of(to), speed, then);
		} else if (then != null) {
			then.run();
		}
	}

	public void walk(String key, String to, double speed) {
		this.walk(key, to, speed, null);
	}

	/** The ways on foot of a place. */
	public Ways ways(String place) {
		Ways ways = this.ways.computeIfAbsent(place, p -> new Ways(this.level(p), this.origin(p)));
		ways.things(this.time() / 10, () -> Craft.standing(this, place), () -> Craft.boxes(this, place));
		return ways;
	}

	/**
	 * Lays out a thing to use for the quest whose code runs (gone when its stage is over). It lies ashore
	 * or aboard by where that point is, not by where the player is: a stage also begins while they are in
	 * their ship, as after a break they took there.
	 */
	public Spot spot(String id, Vec3 at) {
		String place = this.place;

		if (!place.equals(Where.SPACE)) {
			place = Where.isAboard(at) ? Where.FALCON : Where.PLANET;
		}

		return this.spot(new Spot(id, place, at));
	}

	public Spot spot(String id, String where) {
		Where at = Where.of(where);
		return this.spot(new Spot(id, at.place(), at.at().add(0.0, 1.1, 0.0)));
	}

	/** The same exactly there, in whatever place that is (aboard, while the quest goes on outside). */
	public Spot spot(String id, Where at) {
		return this.spot(new Spot(id, at.place(), at.at()));
	}

	public Spot spot(Spot spot) {
		spot.quest = this.current;
		this.spots.put(spot.id, spot);
		return spot;
	}

	public void unspot(String id) {
		this.spots.remove(id);
	}

	public @Nullable Spot spot(String id) {
		return this.spots.get(id);
	}

	/** Everything there is to use just now. */
	public List<Spot> spots() {
		return List.copyOf(this.spots.values());
	}

	/** What a feature keeps for this session. */
	@SuppressWarnings("unchecked")
	public <T> T data(Class<T> type, Supplier<T> fresh) {
		return (T) this.data.computeIfAbsent(type, t -> fresh.get());
	}

	/** The same begun anew, whatever was kept (a stage that starts over). */
	public <T> T fresh(Class<T> type, Supplier<T> fresh) {
		this.data.remove(type);
		return this.data(type, fresh);
	}

	// --- Words --------------------------------------------------------------------------------------------------

	/** Opens a conversation; {@code then} when it is over. The people named turn to the player. */
	public void talk(String conversation, @Nullable Runnable then, String... people) {
		Script.Talk talk = Script.talk(conversation);

		if (talk == null) {
			SaberCraft.LOGGER.warn("Voyage: no conversation {}", conversation);

			if (then != null) {
				then.run();
			}

			return;
		}

		if (this.talk != null) {
			this.talk.close(false);
		}

		String quest = this.current;
		VoyageTalk run = new VoyageTalk(this, talk, quest, List.of(people), then == null ? null : () -> this.as(quest, then));
		this.talk = run;
		run.begin();
	}

	public void talk(String conversation, String... people) {
		this.talk(conversation, null, people);
	}

	/** Breaks a conversation off; what waited for its end does not happen. (For checks.) */
	public void hush() {
		if (this.talk != null) {
			this.talk.close(false);
		}
	}

	public boolean talking() {
		return this.talk != null;
	}

	/** Whether that one takes part in the conversation going on. */
	public boolean talking(String key) {
		return this.talk != null && this.talk.with(key);
	}

	/** A short line over the hotbar. */
	public void hint(String key) {
		this.words("hint", key);
	}

	/** A card at the side: something new ({@code kind}: note, place, person, item, skill, tip). */
	public void toast(String kind, String key) {
		CompoundTag tag = new CompoundTag();
		tag.putString("kind", kind);
		tag.putString("key", key);
		this.cue("toast", tag);
	}

	/** Large words across the screen (a place reached, a boss). */
	public void title(String key, String under) {
		CompoundTag tag = new CompoundTag();
		tag.putString("key", key);
		tag.putString("under", under);
		this.cue("title", tag);
	}

	/** Someone says a line while the game goes on: over the comlink, or (an actor about) aloud over their head. */
	public void radio(String speaker, String key) {
		this.line(speaker, key, true, false);
	}

	public void bark(String speaker, String key) {
		if (speaker.equals("me")) {
			// (Nobody stands there to hang it over: what one thinks or sees oneself goes low in the picture.)
			Finds.say(this, key);
			return;
		}

		this.line(speaker, key, false, false);
	}

	/** Something that is meant to be overheard: up to 40 blocks away, and also while the speaker is out of the picture (then it is written low, with the name). */
	public void overhear(String speaker, String key) {
		this.line(speaker, key, false, true);
	}

	private void line(String speaker, String key, boolean radio, boolean far) {
		CompoundTag tag = new CompoundTag();
		tag.putBoolean("far", far);
		tag.putString("who", speaker);
		tag.putString("key", key);
		tag.putBoolean("radio", radio);
		Actor actor = this.actor(speaker);
		tag.putInt("actor", actor != null && !radio ? actor.id : 0);
		tag.putString("name", actor != null ? actor.name : "who." + speaker);
		this.cue("line", tag);
		this.heard = this.ticks + Film.reading(tag.getStringOr("key", "")) + 16;
	}

	/** A line from a pool of calls ({@code == ~pool}) that fits now; false: none does. */
	public boolean call(String speaker, String pool) {
		String key = this.pick(pool);

		if (key != null) {
			this.bark(speaker, key);
		}

		return key != null;
	}

	/** Whether a pool ({@code == ~pool}) has a line that fits now. */
	public boolean fits(String pool) {
		Script.Talk talk = Script.talk("~" + pool);

		if (talk != null) {
			for (Script.Step step : talk.steps()) {
				if (step instanceof Script.Say say && say.when().test(this)) {
					return true;
				}
			}
		}

		return false;
	}

	/** The key of a line of a pool that fits now (not the one picked last, unless it is the only one), or null. */
	public @Nullable String pick(String pool) {
		Script.Talk talk = Script.talk("~" + pool);

		if (talk == null) {
			return null;
		}

		List<Integer> fits = new ArrayList<>();
		int last = this.count("tmp.pick." + pool) - 1;
		int special = 0;
		boolean again = false;

		for (Script.Step step : talk.steps()) {
			if (step instanceof Script.Say say && say.when().test(this)) {
				if (say.number() == last) {
					again = true;
					continue;
				}

				// What fits just now comes before what always fits.
				if (say.when() != Cond.ALWAYS) {
					special++;
				}

				fits.add(say.when() != Cond.ALWAYS ? 0 : fits.size(), say.number());
			}
		}

		if (fits.isEmpty()) {
			return again ? "~" + pool + "." + last : null;
		}

		int number = special > 0 && this.random.nextFloat() < 0.7F ? fits.get(this.random.nextInt(special)) : fits.get(this.random.nextInt(fits.size()));
		this.progress.counts.put("tmp.pick." + pool, number + 1);
		return "~" + pool + "." + number;
	}

	private void words(String kind, String key) {
		CompoundTag tag = new CompoundTag();
		tag.putString("key", key);
		this.cue(kind, tag);
	}

	// --- Picture and sound ------------------------------------------------------------------------------------------

	/** Tells the client something once (see the client's cues). */
	public void cue(String kind, CompoundTag data) {
		if (this.listener != null) {
			this.listener.accept(kind, data);
			return;
		}

		ServerPlayer player = this.player();

		if (player != null && ServerPlayNetworking.canSend(player, VoyagePayload.TYPE)) {
			ServerPlayNetworking.send(player, new VoyagePayload(kind, data));
		}
	}

	/** Runs a film; {@code then} when it is over or was skipped. */
	public void film(String id, @Nullable Consumer<VoyageSession> then) {
		Film film = Films.get(id);

		if (film == null) {
			SaberCraft.LOGGER.warn("Voyage: no film {}", id);

			if (then != null) {
				then.accept(this);
			}

			return;
		}

		if (this.talk != null) {
			this.talk.close(false);
		}

		if (this.film != null) {
			this.film.skip();
		}

		String quest = this.current;
		FilmRun run = new FilmRun(this, film, quest, then == null ? null : () -> this.as(quest, () -> then.accept(this)));
		this.film = run;
		run.begin();
	}

	/**
	 * In a film, together with the beginning of a shot: the player stands there from now on. (So that the last picture already
	 * shows everybody where the game goes on.)
	 */
	public void stand(Where at) {
		if (this.film != null) {
			this.film.stand(at);
		}
	}

	/** In a film: the player walks to there from where they stand in it, in so many ticks. */
	public void pace(Vec3 to, int ticks) {
		if (this.film != null) {
			this.film.pace(to, ticks);
		}
	}

	public boolean filming() {
		return this.film != null;
	}

	/** Whether a skipped film's happenings are caught up on just now. */
	public boolean skipping() {
		return this.film != null && this.film.skipping;
	}

	/** Runs something as part of a quest (what a fighter's or a thing's end sets off belongs to the quest it was made for). */
	public void asQuest(String quest, Runnable run) {
		this.as(quest, run);
	}

	/** The quest whose code runs now (empty: none). */
	public String current() {
		return this.current;
	}

	/**
	 * Into black, a moment there, and out again (ticks), with words in it (a text key or empty). Words stay for as long
	 * as it takes to read them, or until the player puts them away; the story waits for that ({@link #waits}).
	 */
	public void fade(int in, int stay, int out, String words) {
		if (!words.isEmpty() && words.equals(this.read + ".next") && this.stageAge.getOrDefault(this.read, 0) < 5) {
			// (That stood on the card of the mission a moment ago.)
			words = "";
		}

		if (!words.isEmpty() && this.film == null) {
			this.words = words;
			this.wordsIn = in + 2;
			this.wordsStay = stay + in / 2;
		}

		CompoundTag tag = new CompoundTag();
		tag.putInt("in", in);
		tag.putInt("stay", stay);
		tag.putInt("out", out);
		tag.putString("key", words);
		this.room.dark(in, stay);
		this.cue("fade", tag);
	}

	/** Whether the player sees nothing just now: it is black, or they have only just come here. */
	public boolean blind() {
		return this.room.unseen();
	}

	/** What nobody should see happen (people who stand somewhere else from then on): in a moment of black. */
	public void unseen(Runnable what) {
		this.fade(8, 6, 12, "");
		this.after(10, what);
	}

	/** The picture shakes ({@code strength} about 0.2 to 2). */
	public void shake(double strength, int ticks) {
		CompoundTag tag = new CompoundTag();
		tag.putDouble("strength", strength);
		tag.putInt("ticks", ticks);
		this.cue("shake", tag);
	}

	/** A sound of the mod heard everywhere ({@code voyage.bell}). */
	public void sound(String id) {
		this.sound(id, null, 1.0F, 1.0F);
	}

	/** A sound at a point of the player's place. */
	public void sound(String id, @Nullable Vec3 at, float volume, float pitch) {
		this.sounds("sound", id, at, volume, pitch);
	}

	/** Something that goes on for so many ticks (a beam, a motor); asked for again in time it simply goes on. */
	public void hum(String id, @Nullable Vec3 at, float volume, float pitch, int ticks) {
		CompoundTag tag = new CompoundTag();
		tag.putString("id", id);
		tag.putFloat("volume", volume);
		tag.putFloat("pitch", pitch);
		tag.putInt("ticks", ticks);

		if (at != null) {
			put(tag, this.world(at));
		}

		this.cue("sound", tag);
	}

	/** What went on by itself ends now. */
	public void unhum(String id) {
		CompoundTag tag = new CompoundTag();
		tag.putString("id", id);
		this.cue("unsound", tag);
	}

	/** One of the ships that merely go by up there: heard only where and when it does not disturb. */
	public void passes(String id, Vec3 at, float volume, float pitch) {
		this.sounds("sky", id, at, volume, pitch);
	}

	private void sounds(String cue, String id, @Nullable Vec3 at, float volume, float pitch) {
		CompoundTag tag = new CompoundTag();
		tag.putString("id", id);
		tag.putFloat("volume", volume);
		tag.putFloat("pitch", pitch);

		if (at != null) {
			put(tag, this.world(at));
		}

		this.cue(cue, tag);
	}

	/** Something to be seen at a point (a client effect by its name: {@code dust}, {@code sparks}, {@code blast}...). */
	public void effect(String name, Vec3 at, double size) {
		this.effect(name, at, size, Vec3.ZERO);
	}

	/** The same on something that flies: {@code along} is how far it gets in a tick, and what comes of it goes along. */
	public void effect(String name, Vec3 at, double size, Vec3 along) {
		CompoundTag tag = new CompoundTag();
		tag.putString("name", name);
		tag.putDouble("size", size);
		put(tag, this.world(at));

		if (along.lengthSqr() > 0.0) {
			tag.putDouble("vx", along.x);
			tag.putDouble("vy", along.y);
			tag.putDouble("vz", along.z);
		}

		this.cue("effect", tag);
	}

	public static void put(CompoundTag tag, Vec3 at) {
		tag.putDouble("x", at.x);
		tag.putDouble("y", at.y);
		tag.putDouble("z", at.z);
	}

	/** Opens a screen of the client ({@code shop}, a small game...). */
	public void open(String screen, CompoundTag data) {
		data.putString("screen", screen);
		this.cue("open", data);
	}

	private String fightMusic = "";

	/** The piece a fight brings with it, where neither the stage nor anyone else asks for one (empty: none). */
	public void fightMusic(String piece) {
		this.fightMusic = piece;
	}

	private String overMusic = "";

	/** The piece of something that comes before all else while it lasts (a duel, a memory; empty: none). */
	public void overMusic(String piece) {
		this.overMusic = piece;
	}

	/** The piece of music asked for while the stage lasts (empty: as the place has it, {@code none}: silence). */
	public void music(String piece) {
		this.music = piece;
	}

	/** From here on the film that runs has that piece ({@code none}: silence) instead of the one it began with; what follows it has its own again. */
	public void filmMusic(String piece) {
		CompoundTag tag = new CompoundTag();
		tag.putString("piece", piece);
		this.cue("film.music", tag);
	}

	/** Pieces of the story's own that go with a fight as they are (by the last word of their name). */
	private static final java.util.Set<String> FIGHTS = java.util.Set.of("1", "2", "3", "creatures", "tide", "space", "chase", "race", "stroud", "crab", "warden");

	/** For the tests: what the music was told last. */
	public String musicTold() {
		return this.musicNow == null ? "" : this.musicNow;
	}

	private void tellMusic() {
		Quest.Stage by = this.ruling(stage -> stage.music != null);
		String told = !this.music.isEmpty() ? this.music : by != null && by.music != null ? by.music : "";
		// (A fight breaks into whatever plays, but not into a silence that is meant.)
		String want = !this.overMusic.isEmpty() ? this.overMusic : this.fightMusic.isEmpty() || told.endsWith("none") || FIGHTS.contains(told.substring(told.lastIndexOf('_') + 1)) ? told : this.fightMusic;

		if (!want.equals(this.musicNow)) {
			this.musicNow = want;
			CompoundTag tag = new CompoundTag();
			tag.putString("piece", want);
			this.cue("music", tag);
		}
	}

	// --- Failing and being put back ---------------------------------------------------------------------------------------

	/** From now on one is put back here outside a quest's own places. */
	public void safe(Where where) {
		this.progress.safePlace = where.place();
		this.progress.safeX = where.at().x;
		this.progress.safeY = where.at().y;
		this.progress.safeZ = where.at().z;
		this.progress.safeYaw = where.yaw();
		this.unsaved = true;
	}

	Where safe() {
		if (this.progress.safePlace.isEmpty()) {
			return Voyage.start();
		}

		return new Where(this.progress.safePlace, new Vec3(this.progress.safeX, this.progress.safeY, this.progress.safeZ), this.progress.safeYaw);
	}

	/** Keeps where one stands, for whoever leaves now and comes back: only where one may go anywhere, over the fog and on firm ground (or on the speeder over it). */
	private void remember(ServerPlayer player) {
		if (this.travelRefused() != null) {
			this.progress.leftPlace = "";
			return;
		}

		Vec3 at = this.pos();
		boolean planet = this.place.equals(Where.PLANET);
		boolean rides = planet && Vehicles.riding(this) && !Vehicles.boating(this);
		double floor = rides ? this.ways(Where.PLANET).floor(at.x, at.y, at.z, 3.0) : player.onGround() && !Vehicles.riding(this) && player.getVehicle() == null ? at.y : Double.NaN;

		if (!Double.isNaN(floor) && !this.has("tmp.elsewhere") && (this.place.equals(Where.FALCON) || planet && floor > this.fogHeight() - 0.5)) {
			this.progress.leftPlace = this.place;
			this.progress.leftX = at.x;
			this.progress.leftY = floor;
			this.progress.leftZ = at.z;
			this.progress.leftYaw = player.getYRot();
		}
	}

	/** Back where one left, if there is room to stand there still. */
	private boolean putLeft() {
		if (this.progress.leftPlace.isEmpty()) {
			return false;
		}

		this.put(new Where(this.progress.leftPlace, new Vec3(this.progress.leftX, this.progress.leftY, this.progress.leftZ), this.progress.leftYaw));
		return this.player().level().noCollision(this.player(), this.player().getBoundingBox().deflate(0.05).move(0.0, 0.05, 0.0));
	}

	/** It went wrong: into black with a word why, then back to the beginning of the stage. */
	public void fail(String words) {
		if (this.failing > 0 || this.film != null) {
			return;
		}

		this.failing = FALLING;
		this.failure = words;
		this.progress.failures++;
		this.fade(10, FALLING, 16, words);
		this.sound("voyage.fail");
	}

	public boolean failing() {
		return this.failing > 0;
	}

	/** Everything as it is at the beginning of each quest's stage, the player at the place to begin from. */
	void putBack() {
		this.putBack(false);
	}

	/** {@code left}: whoever left where they were free to go anywhere stands there again. */
	void putBack(boolean left) {
		ServerPlayer player = this.player();
		this.failing = 0;

		if (this.talk != null) {
			this.talk.close(false);
		}

		if (this.film != null) {
			this.film.abort();
		}

		this.later.clear();
		this.timers.clear();
		this.spots.clear();
		this.actors.clear();
		this.data.clear();
		this.announced = "";
		this.reading = 0;
		this.wordsIn = 0;
		this.music = "";
		this.fightMusic = "";
		this.overMusic = "";
		this.progress.flags.removeIf(flag -> flag.startsWith("tmp."));
		this.progress.counts.keySet().removeIf(name -> name.startsWith("tmp."));
		this.worldDirty = true;
		player.setHealth(player.getMaxHealth());
		player.removeAllEffects();
		player.clearFire();
		player.getFoodData().setFoodLevel(20);
		player.setAirSupply(player.getMaxAirSupply());

		Quest.Stage latest = this.stage(this.progress.latest);
		Where back = null;

		if (latest != null && latest.back != null) {
			back = latest.back.apply(this);
		} else {
			for (Quest.Stage stage : this.stages()) {
				if (stage.quest.main() && stage.back != null) {
					back = stage.back.apply(this);
				}
			}
		}

		this.gates.allSudden();
		this.showWorld();

		if (!left || !this.putLeft()) {
			this.put(back == null ? this.safe() : back);
		}

		Kit.fit(this);

		for (Feature feature : Features.all()) {
			feature.begin(this);
		}

		// The main mission last: what it says of the hour and the people counts.
		List<Quest.Stage> stages = new ArrayList<>(this.stages());
		stages.sort(java.util.Comparator.comparingInt(stage -> stage.quest.main() ? 1 : 0));

		for (Quest.Stage stage : stages) {
			this.enterStage(stage, true);
		}

		this.told.clear();
		this.musicNow = null;
		this.planet(true);
		this.dirty = true;
	}

	// --- Every tick ----------------------------------------------------------------------------------------------------------

	void tick() {
		ServerPlayer player = this.player();
		this.progress.ticks++;

		if (this.waits()) {
			player.setDeltaMovement(0.0, Math.min(0.0, player.getDeltaMovement().y), 0.0);
			return;
		}

		this.ticks++;

		if (this.failing > 0) {
			if (--this.failing == 0) {
				this.putBack();
			} else {
				player.setDeltaMovement(Vec3.ZERO);

				if (this.failing == FALLING - 1) {
					// (While it grows dark everybody stays where they are: with their legs still.)
					this.actors.values().forEach(actor -> actor.moved = 0.0F);
					this.tellActors(player);
				}
			}

			return;
		}

		if (player.tickCount % 100 == 0) {
			player.getFoodData().setFoodLevel(20);
		}

		this.clock();

		if (this.film != null) {
			this.filmed = this.ticks;
			this.film.tick();
		}

		if (this.talk != null) {
			this.talk.tick();
		}

		for (Later later : List.copyOf(this.later)) {
			if (later.at <= this.ticks && this.later.remove(later)) {
				this.late = true;

				try {
					this.as(later.quest, later.then);
				} finally {
					this.late = false;
				}
			}
		}

		for (Feature feature : Features.all()) {
			feature.tick(this);
		}

		this.moveActors(player);

		for (Quest.Stage stage : this.stages()) {
			// (An earlier one may have changed it.)
			if (this.stage(stage.quest.id) != stage) {
				continue;
			}

			this.stageAge.merge(stage.quest.id, 1, Integer::sum);

			if (stage.tick != null && this.film == null) {
				this.as(stage.quest.id, () -> stage.tick.accept(this));
			}

			if (stage.until != null && this.film == null && this.talk == null && this.stage(stage.quest.id) == stage && stage.until.test(this)) {
				this.next(stage.quest.id, stage.id);
			}
		}

		if (this.ticks % 20 == 7) {
			for (Quest quest : Quests.all()) {
				if (quest.opens != null && !this.progress.quests.containsKey(quest.id) && this.film == null && this.talk == null && quest.opens.test(this)) {
					this.start(quest.id);
				}
			}
		}

		this.tellMusic();
		this.gates.tick();
		this.showWorld();
		this.room.tick();
		this.tell(player);

		if (this.ticks % 10 == 0) {
			this.remember(player);
		}

		if (this.unsaved && this.ticks % 200 == 0) {
			this.save();
		}
	}

	private void clock() {
		if (!Double.isNaN(this.hourTo)) {
			this.advance(this.hourStep);
			double off = this.hourTo - this.progress.hour;

			if (Math.abs(off) <= this.hourStep * 1.01 || Math.abs(off) >= 24.0 - this.hourStep * 1.01) {
				this.progress.hour = this.hourTo;
				this.hourTo = Double.NaN;
			}
		} else if (this.film == null && this.ruling(stage -> stage.still) == null) {
			this.advance(PACE);
		}

		float want = this.wantedTide();
		this.tide += Math.clamp(want - this.tide, -0.0025F, 0.0025F);

		if (this.ticks % 10 == 0) {
			this.planet(false);
		}
	}

	private void advance(double hours) {
		this.progress.hour += hours;

		if (this.progress.hour >= 24.0) {
			this.progress.hour -= 24.0;
			this.progress.day++;
		}
	}

	/** The fog at once as high as it should be. */
	public void tideNow() {
		this.tide = this.wantedTide();
		this.planet(true);
	}

	public Set<String> overlays() {
		Set<String> shown = new java.util.TreeSet<>();

		for (String flag : this.progress.flags) {
			if (flag.startsWith("w.")) {
				shown.add(flag.substring(2));
			} else if (flag.startsWith("tmp.w.")) {
				shown.add(flag.substring(6));
			}
		}

		shown.retainAll(OsmaraMap.get().overlays());
		return shown;
	}

	private void showWorld() {
		if (this.worldDirty || this.gates.busy()) {
			this.worldDirty = false;
			Set<String> shown = this.gates.shows(this.overlays());

			if (shown != null) {
				this.planet(false);
				OsmaraWorld.show(this.level(Where.PLANET), this.index, shown);
				this.ways.clear();
			}
		}
	}

	private void planet(boolean jump) {
		ServerPlayer player = this.player();
		Quest.Stage by = this.ruling(stage -> !Float.isNaN(stage.weather));
		double pace = !Double.isNaN(this.hourTo) ? this.hourStep : this.film != null || this.ruling(stage -> stage.still) != null ? 0.0 : PACE;

		if (this.listener == null && ServerPlayNetworking.canSend(player, PlanetStatePayload.TYPE)) {
			ServerPlayNetworking.send(player, new PlanetStatePayload(this.progress.hour, pace, (float) this.fogHeight(), by != null ? by.weather : this.weather, jump,
					this.gates.shown(this.overlays())));
		}
	}

	private void moveActors(ServerPlayer player) {
		Vec3 feet = this.pos();
		boolean free = this.film == null;

		for (Actor actor : List.copyOf(this.actors.values())) {
			if (actor.actSince < 0L) {
				actor.actSince = this.ticks;
			}

			actor.beganX = actor.x;
			actor.beganZ = actor.z;

			if (actor.down()) {
				// Gone when nobody looks, after two minutes also close by.
				double fell = actor.memory("fell");

				if (fell > 0.0 && !Residents.keeps(this, actor.key) && this.ticks - fell > (actor.distance(feet) > 40.0 ? 300 : 2400)
						&& !Battle.watched(this, actor.pos())) {
					this.actors.remove(actor.key);
				}

				continue;
			}

			boolean here = actor.place.equals(this.place);

			if (actor.brain != null && here && free) {
				actor.brain.tick(this, actor);
			}

			Vec3 from = actor.pos();
			float yaw = actor.yaw;
			// (Where its way ends something may begin: that belongs to the quest it goes that way for.)
			this.as(actor.quest, () -> actor.step(here && free && actor.brain == null ? feet : null));

			// (In a film everybody goes as it is written; those of the town who only come along there go round each other as always.)
			if (here && (free || actor.quest.isEmpty()) && actor.brain == null) {
				Passing.walked(this, actor, from, yaw);
			}

			if (actor.show != null) {
				if (this.talk == null || !here || actor.walking() || actor.down()) {
					actor.show.end(this, actor);
				} else {
					actor.show.tick(this, actor);
				}
			}

			if (actor.brain == null && here && !actor.walking() && free && actor.attentive && this.talk == null) {
				// (Whoever cowers in the middle of a fight does not turn after everybody who runs past.)
				if (actor.distance(feet) < 5.0 && !actor.act.equals("cower")) {
					actor.lookAt(this.eye(), 7.0F, false);
				} else {
					actor.lookAhead(5.0F);
				}
			}
		}
	}

	// --- Telling the client ----------------------------------------------------------------------------------------------------

	private void tell(ServerPlayer player) {
		if (this.ticks % 2 == 0 || this.film != null || this.threatened()) {
			this.tellActors(player);
		}

		Quest.Stage stage = this.stage(this.shown());

		if (stage != null) {
			boolean plain = stage.plain(this);
			Goal goal = plain ? this.goal(stage) : null;

			if (this.ownWay.tick(this, plain ? stage.line(this) : null, goal == null || !goal.place.equals(this.place) ? null : goal.at)) {
				this.dirty = true;
			}
		}

		Vec3 marker = this.marker();

		if (this.ticks % 5 == 0 && (marker == null) != (this.markerTold == null) || marker != null && this.markerTold != null && marker.distanceToSqr(this.markerTold) > 0.25
				&& this.ticks % 5 == 0) {
			this.dirty = true;
		}

		if (this.ticks % 4 == 0) {
			this.tellSpots();
		}

		if (this.threatened() != this.threatTold) {
			this.threatTold = !this.threatTold;
			this.dirty = true;
		}

		if (this.dirty && this.ticks % 3 == 0) {
			this.dirty = false;
			this.tellState();
		}
	}

	/** Where what is to be done is, or null. */
	@Nullable Vec3 marker() {
		Goal goal = this.shownGoal();
		return goal == null ? null : goal.at;
	}

	/** Something to go to: where it is, and in which place. */
	record Goal(Vec3 at, String place) {
	}

	/** Where what is to be done in a stage is, or null: nothing says. */
	@Nullable Goal goal(Quest.Stage stage) {
		if (stage.goalOver) {
			// (Somebody one speaks to: wherever they are, aboard or outside.)
			Actor actor = this.actor(stage.goalWho);
			return actor == null ? null : new Goal(actor.pos().add(0.0, actor.height * actor.scale + 0.4, 0.0), actor.place);
		}

		if (stage.goal == null) {
			return null;
		}

		Vec3[] at = new Vec3[1];
		this.as(stage.quest.id, () -> at[0] = stage.goal.apply(this));
		return at[0] == null ? null : new Goal(at[0], stage.goalPlace);
	}

	/** The same of the quest that is shown, for the marker: over the ramp if it is on its other side. */
	private @Nullable Goal shownGoal() {
		Quest.Stage stage = this.stage(this.shown());
		Goal goal = stage == null ? null : this.goal(stage);

		if (goal == null || !stage.marked && stage.plain(this) && !this.ownWay.told(stage.line(this))) {
			return null;
		}

		if (goal.place.equals(this.place)) {
			return this.on(Where.FALCON) ? new Goal(Gangway.towards(this, goal.at), this.place) : goal;
		}

		Vec3 door = Gangway.door(this, goal.place);
		return door == null ? goal : new Goal(door, this.place);
	}

	/** Where each of the things is that one may choose between now, with its line in the list. */
	private ListTag choices() {
		ListTag choices = new ListTag();
		Quest.Stage stage = this.stage(this.shown());

		if (stage == null || stage.choices == null || !stage.goalPlace.equals(this.place)) {
			return choices;
		}

		this.as(stage.quest.id, () -> stage.choices.apply(this).forEach((part, where) -> {
			CompoundTag one = new CompoundTag();
			put(one, where);
			one.putString("key", stage.text() + "." + part);
			choices.add(one);
		}));
		return choices;
	}

	private void tellActors(ServerPlayer player) {
		if (this.listener != null || !ServerPlayNetworking.canSend(player, VoyageActorsPayload.TYPE)) {
			return;
		}

		List<VoyageActorsPayload.Def> defs = new ArrayList<>();
		List<VoyageActorsPayload.Snap> snaps = new ArrayList<>();
		Vec3 feet = this.pos();
		boolean all = this.film != null || this.on(Where.SPACE);

		for (Actor actor : this.actors.values()) {
			if (actor.hidden || !actor.place.equals(this.place) || !all && actor.distance(feet) > SEEN * Math.max(com.phiro.sabercraft.voyage.vehicle.Craft.far(actor.look), actor.scale)) {
				continue;
			}

			// (Told again as soon as they look different, are called something else, or are nothing to bump into any more.)
			String seen = actor.look + (actor.radius > 0.0F ? '\n' : '\r') + actor.name;

			if (!this.told.contains(actor.id) || !seen.equals(this.toldLook.get(actor.id))) {
				this.told.add(actor.id);
				this.toldLook.put(actor.id, seen);
				defs.add(new VoyageActorsPayload.Def(actor.id, actor.key, actor.look, actor.name, actor.scale, actor.radius, actor.height));
			}

			int flags = (this.speaks(actor) ? VoyageActorsPayload.TALKS : 0) | (actor.side == Actor.Side.ENEMY ? VoyageActorsPayload.ENEMY : 0)
					| (actor.side == Actor.Side.FRIEND ? VoyageActorsPayload.FRIEND : 0) | (actor.side == Actor.Side.WILD ? VoyageActorsPayload.WILD : 0)
					| (!actor.safe && actor.health < actor.maxHealth ? VoyageActorsPayload.HURT : 0) | (actor.brain != null ? VoyageActorsPayload.LED : 0)
					| (actor.solid ? VoyageActorsPayload.SOLID : 0) | (actor.attentive && this.talk != null && this.talk.with(actor.key) ? VoyageActorsPayload.ADDRESSED : 0);
			String shown = actor.show == null ? null : actor.show.act();
			String hands = actor.show == null ? null : actor.show.hands(actor);
			snaps.add(new VoyageActorsPayload.Snap(actor.id, (float) actor.x, (float) actor.y, (float) actor.z, actor.yaw, actor.headYaw, actor.headPitch, actor.pitch,
					actor.roll, actor.moved, (byte) actor.pose.ordinal(), shown == null ? actor.act : shown,
					(int) Math.max(0, this.ticks - (shown == null ? actor.actSince : actor.show.since())), hands == null ? actor.held : hands, (byte) actor.mark, flags,
					actor.state, actor.progress, (byte) actor.react, (int) Math.min(2000, Math.max(0, this.ticks - actor.reactSince)), actor.reactYaw,
					actor.maxHealth <= 0.0F ? 1.0F : actor.health / actor.maxHealth));
		}

		ServerPlayNetworking.send(player, new VoyageActorsPayload(this.origin(), this.ticks, defs, snaps));
	}

	/** How near someone has to be to be spoken to (feet to feet). */
	private static final double SPEAK = 5.5;

	/**
	 * Whether speaking to them would bring an answer now: the hint on the screen and {@link #speak} go by the same questions, so nobody is offered who then
	 * stays silent.
	 */
	public boolean speaks(Actor actor) {
		if (this.film != null || this.talk != null || actor.down() || actor.side == Actor.Side.ENEMY || actor.hidden || actor.distance(this.pos()) > SPEAK) {
			return false;
		}

		if (this.conversation(actor) != null) {
			return true;
		}

		if (!actor.talks) {
			return false;
		}

		// (Asked anew a few times a second: with many people about it is not for every tick.)
		if (actor.answersAt != 0 && this.ticks - actor.answersAt < 5) {
			return actor.answers;
		}

		actor.answersAt = this.ticks;
		actor.answers = this.answers(actor);
		return actor.answers;
	}

	private boolean answers(Actor actor) {
		for (Feature feature : Features.all()) {
			if (feature.speaks(this, actor)) {
				return true;
			}
		}

		String own = actor.talk.isEmpty() ? actor.key : actor.talk;
		return Script.talk(own) != null || this.fits(own);
	}

	/** The conversation a quest has with them now, or null: first of all the one that sends the player to them. */
	Quest.@Nullable Stage conversation(Actor actor) {
		Quest.Stage other = null;

		for (Quest.Stage stage : this.stages()) {
			var talk = stage.talks.get(actor.key);

			if (talk == null || talk.apply(this) == null) {
				continue;
			}

			if (stage.goalWho.equals(actor.key)) {
				return stage;
			}

			other = other == null ? stage : other;
		}

		return other;
	}

	/** Whether using a thing would do something now: only then it is shown ({@link #use} asks the same). */
	private boolean uses(Spot spot) {
		if (spot.then != null) {
			return true;
		}

		for (Quest.Stage stage : this.stages()) {
			if (stage.uses.containsKey(spot.id)) {
				return true;
			}
		}

		for (Feature feature : Features.all()) {
			if (feature.uses(this, spot)) {
				return true;
			}
		}

		return false;
	}

	private void tellSpots() {
		ListTag list = new ListTag();
		StringBuilder known = new StringBuilder(this.place);

		if (this.film == null) {
			Vec3 feet = this.pos();

			for (Spot spot : this.spots.values()) {
				if (spot.place.equals(this.place) && feet.distanceToSqr(spot.at) < SPOTS * SPOTS && this.uses(spot)) {
					CompoundTag tag = new CompoundTag();
					tag.putString("id", spot.id);
					tag.putString("text", spot.text);
					tag.putFloat("radius", spot.radius);
					tag.putFloat("reach", spot.reach);
					tag.putInt("hold", spot.hold);
					tag.putBoolean("shown", spot.shown);
					put(tag, this.world(spot.at));
					list.add(tag);
					known.append('|').append(spot.id).append(spot.text).append(spot.hold).append(spot.shown).append(spot.at.x).append(spot.at.z);
				}
			}
		}

		String now = known.toString();

		if (!now.equals(this.spotsTold)) {
			this.spotsTold = now;
			CompoundTag tag = new CompoundTag();
			tag.put("spots", list);
			this.cue("spots", tag);
		}
	}

	private static ListTag strings(Iterable<String> all) {
		ListTag list = new ListTag();
		all.forEach(text -> list.add(StringTag.valueOf(text)));
		return list;
	}

	/** What the client shows: goals, credits, what was found. */
	void tellState() {
		CompoundTag tag = Voyage.summary(this.progress);
		tag.putBoolean("in", true);
		tag.putString("place", this.place);
		// (For the music.)
		tag.putBoolean("fight", this.threatTold);
		tag.put("flags", strings(this.progress.flags));
		CompoundTag counts = new CompoundTag();
		this.progress.counts.forEach(counts::putInt);
		tag.put("counts", counts);
		ListTag quests = new ListTag();

		for (Map.Entry<String, String> entry : this.progress.quests.entrySet()) {
			Quest quest = Quests.get(entry.getKey());

			if (quest == null) {
				continue;
			}

			CompoundTag q = new CompoundTag();
			q.putString("id", quest.id);
			q.putInt("number", quest.number);
			q.putString("stage", entry.getValue());
			Quest.Stage stage = quest.get(entry.getValue());

			if (stage != null && !stage.silent) {
				String line = stage.line(this);
				q.putString("goal", stage.plain(this) && this.ownWay.told(line) ? line + ".way" : line);
				ListTag parts = new ListTag();
				stage.parts.forEach((id, done) -> {
					if (stage.shown.containsKey(id) && !stage.shown.get(id).test(this)) {
						return;
					}

					CompoundTag part = new CompoundTag();
					part.putString("key", stage.text() + "." + id);
					part.putBoolean("done", done.test(this));
					parts.add(part);
				});
				q.put("parts", parts);
			}

			q.put("recap", Recap.known(this, quest.id));
			quests.add(q);
		}

		tag.put("quests", quests);
		tag.put("story", Recap.known(this, "story"));
		tag.put("open", Recap.known(this, "open"));
		tag.putString("tracked", this.shown());
		tag.put("journal", strings(this.progress.journal));
		tag.put("places", strings(this.progress.places));
		tag.put("people", strings(this.progress.people.stream().map(key -> key.equals("jorin") && (this.has("c2.names") || this.has("c2.jorin.home")) ? "jorin.named" : key).toList()));
		Goal marker = this.shownGoal();
		this.markerTold = marker == null ? null : marker.at;

		if (marker != null) {
			CompoundTag at = new CompoundTag();
			put(at, marker.at);
			at.putString("place", marker.place);
			tag.put("marker", at);
		}

		tag.put("choices", this.choices());

		for (Feature feature : Features.all()) {
			feature.state(this, tag);
		}

		this.cue("state", tag);
	}

	// --- What the player does --------------------------------------------------------------------------------------------------------

	void action(String action, String text, CompoundTag data) {
		if (action.equals("read")) {
			if (this.reading > 0) {
				this.goOn();
			}

			return;
		}

		if (this.failing > 0) {
			return;
		}

		switch (action) {
			case "next" -> {
				if (this.talk != null) {
					this.talk.next(data.getIntOr("line", -1));
				}
			}
			case "answer" -> {
				if (this.talk != null) {
					this.talk.answer(data.getIntOr("line", -1), data.getIntOr("answer", 0));
				}
			}
			case "film.ready" -> {
				if (this.film != null) {
					this.film.ready(text);
				}
			}
			case "film.skip" -> {
				if (this.film != null && this.film.film.id.equals(text)) {
					this.film.skip();
				}
			}
			case "talk" -> this.speak(text);
			case "use" -> this.use(text);
			case "track" -> this.track(text);
			case "state" -> {
				this.told.clear();
				this.spotsTold = "";
				this.musicNow = null;
				this.dirty = true;
			}
			default -> {
				for (Feature feature : Features.all()) {
					if (feature.action(this, action, text, data)) {
						return;
					}
				}
			}
		}
	}

	private void speak(String key) {
		Actor actor = this.actor(key);

		if (this.talk != null) {
			this.talk.remind();
			return;
		}

		if (actor == null || this.film != null || !this.speaks(actor) || actor.pos().distanceTo(this.pos()) > SPEAK) {
			return;
		}

		Quest.Stage stage = this.conversation(actor);

		if (stage != null) {
			this.as(stage.quest.id, () -> {
				String conversation = stage.talks.get(key).apply(this);

				if (conversation != null) {
					this.talk(conversation, key);
				}
			});
			return;
		}

		for (Feature feature : Features.all()) {
			if (feature.talk(this, actor)) {
				return;
			}
		}

		String own = actor.talk.isEmpty() ? key : actor.talk;

		if (Script.talk(own) != null) {
			this.talk(own, key);
		} else {
			this.call(key, own);
		}
	}

	/** What was used last, and when: twice within so many ticks is once. */
	private static final int TWICE = 5;
	private String used = "";
	private int usedAt;

	private void use(String id) {
		Spot spot = this.spots.get(id);

		if (this.talk != null) {
			this.talk.remind();
			return;
		}

		if (spot == null || this.film != null || !spot.place.equals(this.place) || this.eye().distanceTo(spot.at) > spot.reach + spot.radius + 1.5) {
			return;
		}

		if (id.equals(this.used) && this.ticks - this.usedAt < TWICE) {
			// (The second half of a double click: it was used already.)
			return;
		}

		this.used = id;
		this.usedAt = this.ticks;

		for (Quest.Stage stage : this.stages()) {
			Consumer<VoyageSession> use = stage.uses.get(id);

			if (use != null) {
				this.as(stage.quest.id, () -> use.accept(this));
				return;
			}
		}

		if (spot.then != null) {
			this.as(spot.quest, () -> spot.then.accept(this));
			return;
		}

		for (Feature feature : Features.all()) {
			if (feature.use(this, spot)) {
				return;
			}
		}
	}

	// --- The script's commands ------------------------------------------------------------------------------------------------------------

	/** Does what a line of the script says ({@code set x; give 20; do m1.open}). */
	public void run(List<Script.Command> commands) {
		for (Script.Command command : commands) {
			this.run(command);
		}
	}

	private void run(Script.Command command) {
		String first = command.arg(0);
		String second = command.arg(1);

		switch (command.word()) {
			case "set" -> this.set(first);
			case "unset" -> this.unset(first);
			case "add" -> this.add(first, second.isEmpty() ? 1 : Integer.parseInt(second));
			case "give" -> this.give(Integer.parseInt(first));
			case "resonance" -> this.resonance(Integer.parseInt(first));
			case "item" -> this.item(first);
			case "note" -> this.note(first);
			case "start" -> {
				// (Whoever takes something on wants to do it now: it is the one shown.)
				this.start(first);
				this.track(first);
			}
			case "next" -> {
				if (first.isEmpty()) {
					// (In a conversation: of the quest that had it begin.)
					String quest = this.current.isEmpty() && this.talk != null ? this.talk.quest : this.current;
					this.next(quest, this.progress.quests.getOrDefault(quest, ""));
				} else {
					this.next(first, this.progress.quests.getOrDefault(first, ""));
				}
			}
			case "go" -> {
				int dot = first.indexOf('.');
				this.go(first.substring(0, dot), first.substring(dot + 1));
			}
			case "sound" -> this.sound(first);
			case "music" -> this.music(first);
			case "act" -> {
				Actor actor = this.actor(first);

				if (actor != null) {
					actor.act(second);
				}
			}
			case "hold" -> {
				Actor actor = this.actor(first);

				if (actor != null) {
					actor.hold(second);

					if (actor.show != null) {
						actor.show.holds();
					}
				}
			}
			case "mood" -> {
				if (this.talk != null) {
					this.talk.mood(first, second);
				}
			}
			case "does" -> {
				String does = command.rest().substring(first.length()).trim();
				Actor actor = this.talk == null ? this.actor(first) : this.talk.who(first);

				if (actor != null) {
					Show.does(this, actor, does);
				} else if (first.endsWith(".*")) {
					// All of a group (the children round a storyteller).
					for (Actor one : List.copyOf(this.actors())) {
						if (one.key.startsWith(first.substring(0, first.length() - 1))) {
							Show.does(this, one, does);
						}
					}
				}
			}
			case "walk" -> this.walk(first, second, command.arg(2).isEmpty() ? 1.6 : Double.parseDouble(command.arg(2)));
			case "dismiss" -> this.dismiss(first);
			case "hint" -> this.hint(first);
			case "do" -> Hooks.run(first, this);
			case "about", "chat", "see" -> {
				// (Whose conversation it is: read by the residents. Whom a line without a speaker tells about: read by the conversation.)
			}
			default -> SaberCraft.LOGGER.warn("Voyage: no command {}", command.word());
		}
	}

	// --- Saving --------------------------------------------------------------------------------------------------------------------------

	void save() {
		this.unsaved = false;
		Set<String> temporary = new LinkedHashSet<>();
		this.progress.flags.removeIf(flag -> flag.startsWith("tmp.") && temporary.add(flag));
		Map<String, Integer> counts = new HashMap<>();
		this.progress.counts.entrySet().removeIf(entry -> entry.getKey().startsWith("tmp.") && counts.put(entry.getKey(), entry.getValue()) == null);
		VoyageStore.save(this.server, this.player, this.progress);
		this.progress.flags.addAll(temporary);
		this.progress.counts.putAll(counts);
	}

	void end() {
		for (Feature feature : Features.all()) {
			feature.end(this);
		}
	}
}
