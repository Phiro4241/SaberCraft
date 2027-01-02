package com.phiro.sabercraft.client.voyage;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.client.planet.OsmaraClient;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: which piece of the second chapter plays now. {@code StoryMusic} plays it and does the
 * crossfades; here is only the choice, in this order:
 *
 * <ol>
 * <li>a film's or the quest's own piece ({@code none}: silence);</li>
 * <li>a fight: the piece the server names, else one that fits who is there; it comes in within two
 * seconds, holds a moment when the last one is down, and gives way slowly to silence;</li>
 * <li>the place: {@link #PLACES}, by day and by night. A piece plays once or twice through, then for
 * a while there is only the place itself to hear, then it goes on. From one area into the next the
 * old piece ends, some seconds pass, the new one begins; through a door they fade over each other.</li>
 * </ol>
 *
 * <p>A new area: a line in {@link #PLACES} and its length in {@link #SECONDS}.
 */
public final class VoyageMusic {
	private static final String PREFIX = "music.voyage_";

	/** A zone of the map (see {@link VoyagePlaces}), what is played there by day and by night (in turns), whether it is a room. */
	private record Place(String zone, List<String> day, List<String> night, boolean room) {
	}

	private static Place area(String zone, String day, String night) {
		return new Place(zone, pieces(day), pieces(night), false);
	}

	private static Place room(String zone, String piece) {
		return new Place(zone, pieces(piece), pieces(piece), true);
	}

	private static List<String> pieces(String names) {
		return names.isEmpty() ? List.of() : List.of(names.split(" "));
	}

	/** The first one the player is in counts: rooms before quarters before areas. */
	private static final List<Place> PLACES = List.of(
			room("in.cantina", "cantina"),
			room("in.names", "names"),
			room("in.house", "house"),
			room("in.light", "lighthouse"),
			room("in.skullcave", "ruins"),
			room("in.ruin", "ruins"),
			room("in.wreck", "oldquay"),
			room("in.fort", "fort"),
			room("in.dusk", "dusk"),
			room("in.gauge", "gauge"),
			room("in.cove", "aboard"),
			room("quarter.tunnels", ""),
			area("area.choir", "choir", "choir"),
			area("area.names", "names", "names"),
			area("area.cemetery", "names highlands", "names"),
			area("area.lighthouse", "lighthouse", "lighthouse"),
			area("area.mistwharf", "mistwharf", "mistwharf"),
			area("area.oldquay", "oldquay", "oldquay"),
			area("area.fort", "fort", "fort"),
			area("area.dusk", "dusk", "dusk"),
			area("area.gauge9", "gauge", "gauge"),
			area("area.cove", "aboard highlands", "aboard"),
			area("area.trench", "trench", "trench"),
			area("area.ribvalley", "ribs", "ribs basin_night"),
			area("area.wreck", "flats", "flats"),
			area("area.saltflats", "flats", "flats basin_night"),
			area("area.farms", "highlands", "keelhaven_night"),
			area("quarter.market", "market keelhaven", "keelhaven_night"),
			area("quarter.quay", "keelhaven quay", "quay keelhaven_night"),
			area("area.keelhaven", "keelhaven", "keelhaven_night"),
			area("area.uppertown", "highlands keelhaven", "keelhaven_night"));
	/** Between the areas: up on the land, down in the basin. */
	private static final Place LAND = area("", "highlands basin", "basin_night");
	private static final Place BASIN = area("", "basin", "basin_night");
	private static final Place ABOARD = room("", "aboard");
	private static final Place SPACE = area("", "aboard", "aboard");

	/** How long the pieces of the places are (seconds, once through). */
	private static final Map<String, Integer> SECONDS = Map.ofEntries(
			Map.entry("aboard", 106), Map.entry("basin", 128), Map.entry("basin_night", 108), Map.entry("cantina", 108), Map.entry("choir", 120),
			Map.entry("dusk", 104), Map.entry("flats", 109), Map.entry("fort", 101), Map.entry("gauge", 111), Map.entry("highlands", 110),
			Map.entry("house", 95), Map.entry("keelhaven", 120), Map.entry("keelhaven_night", 116), Map.entry("lighthouse", 111), Map.entry("market", 99),
			Map.entry("mistwharf", 100), Map.entry("names", 116), Map.entry("oldquay", 104), Map.entry("quay", 102), Map.entry("ribs", 108),
			Map.entry("ruins", 106), Map.entry("trench", 120), Map.entry("omen", 87), Map.entry("vigil", 108), Map.entry("grave", 89));

	/** Pieces that come and go with a fight, whoever asks for them. */
	private static final Set<String> FIGHTS = Set.of("fight_1", "fight_2", "creatures", "tide", "space", "chase", "race", "boss_stroud", "boss_crab", "boss_warden",
			"jorin_1", "jorin_2", "jorin_3");
	/** Those of them that begin and end with a short signal of their own. */
	private static final Set<String> SIGNALLED = Set.of("fight_1", "fight_2", "creatures", "boss_stroud", "boss_crab", "boss_warden");
	/** Pieces with an end: played once, then silence until something else is asked for. */
	private static final Set<String> ONCE = Set.of("lullaby", "truth", "farewell", "dawn", "hale", "elin", "credits", "sting_danger", "sting_clear", "sting_find", "sting_place",
			"sting_tide");
	/** Pieces for what is serious (they can lie over a place, too). */
	private static final Set<String> SERIOUS = Set.of("omen", "vigil", "grave");
	private static final Set<String> BEASTS = Set.of("strider", "ray", "fogjaw", "crab", "crabmother", "oldtooth", "calf", "singer");

	/** Ticks: how long one must be somewhere before it counts; how long an area holds at least; a fight after the last sign of it; the quiet after it. */
	private static final int ROOM_HOLD = 15;
	private static final int AREA_HOLD = 80;
	private static final int AREA_LEAST = 300;
	private static final int FIGHT_HOLD = 70;
	private static final int AFTER_FIGHT = 420;
	private static final int AFTER_STORY = 160;
	private static final int BREATH = 110;
	/** How long before its end a piece begins to fade. */
	private static final int TAIL = 100;

	private static final RandomSource RANDOM = RandomSource.create();
	private static final Set<String> VISITED = new HashSet<>();
	private static long time;
	private static @Nullable String wanted;
	private static String mood = "calm";
	private static @Nullable Place place;
	private static @Nullable Place candidate;
	private static long candidateSince;
	private static long arrived;
	private static boolean night;
	private static @Nullable String chosen;
	private static String lastChosen = "";
	private static long chosenUntil;
	private static long quietUntil;
	private static boolean fighting;
	private static String fightPiece = "";
	private static long fightSeen;
	private static long breath;
	private static long signalled = -10000;
	private static double tideBefore;
	/** What the story lays over every place for a while ({@code ~name}): one of these instead of the place's own pieces, with the same pauses. */
	private static @Nullable Place cast;

	private VoyageMusic() {
	}

	/** The piece to be played now (an id of sounds.json), or null: silence. */
	static @Nullable String wanted() {
		return wanted == null ? null : PREFIX + wanted;
	}

	/** The mood of it: {@code film}, {@code story}, {@code chase}, {@code after}, {@code calm} (how fast it changes, see {@code StoryMusic}). */
	static String mood() {
		return mood;
	}

	/** Whether that piece is played once, not round and round. */
	public static boolean once(@Nullable String piece) {
		return piece != null && piece.startsWith(PREFIX) && ONCE.contains(piece.substring(PREFIX.length()));
	}

	/** Whether the story itself has just asked for a piece of its own, or for silence: something that matters goes on. */
	static boolean told() {
		String asked = VoyageClient.active() ? name(VoyageSounds.piece()) : "";
		return !asked.isEmpty() && !asked.startsWith("~") && (!SECONDS.containsKey(asked) || SERIOUS.contains(asked));
	}

	/** Whether a serious mood lies over the place. */
	static boolean serious() {
		return cast != null;
	}

	/** Whether there is a fight now, as the music hears it. */
	static boolean fighting() {
		return fighting;
	}

	static void clear() {
		wanted = null;
		mood = "calm";
		place = null;
		candidate = null;
		chosen = null;
		fighting = false;
		quietUntil = 0;
		tideBefore = 0.0;
		cast = null;
	}

	/** The name of a piece without what stands before it (quests may leave that out). */
	private static String name(String piece) {
		// (A script's empty quotes, or a slip of the pen in one, are no piece: as the place has it.)
		String name = piece.replace("\"", "").strip();
		String over = name.startsWith("~") ? "~" : "";
		name = name.substring(over.length());
		name = name.startsWith("music.") ? name.substring(6) : name;
		name = name.startsWith("voyage_") ? name.substring(7) : name;
		return Identifier.isValidPath(name.replace(',', '_')) && !name.isEmpty() ? over + name : "";
	}

	static void tick(Minecraft client) {
		if (!VoyageClient.active() || client.player == null || client.level == null) {
			clear();
			return;
		}

		if (client.isPaused()) {
			return;
		}

		time++;
		String asked = name(VoyageSounds.piece());
		cast(asked);

		if (asked.startsWith("~")) {
			asked = "";
		}

		boolean film = FilmPlayer.running();
		boolean combat = FIGHTS.contains(asked);

		if (!asked.isEmpty() && !combat || film && FilmPlayer.music() != null) {
			// The story knows what it wants.
			if (fighting && !film) {
				// The danger is over: a breath of quiet before it goes on.
				breath = time + BREATH;

				if (SIGNALLED.contains(fightPiece)) {
					sting("sting_clear", 0.8F);
				}
			}

			boolean waits = !film && time < breath;
			wanted = waits || asked.isEmpty() || asked.equals("none") ? null : asked;
			mood = waits ? "after" : film ? "film" : "story";
			fighting = false;
			chosen = null;
			quietUntil = time + AFTER_STORY;
			where(client, true);
			return;
		}

		if (combat || VoyageClient.state().getBooleanOr("fight", false)) {
			fightSeen = time;
			String piece = combat ? asked : fighting && !fightPiece.isEmpty() ? fightPiece : fits();

			if (!fighting) {
				fighting = true;

				if (SIGNALLED.contains(piece) && time - signalled > 1200) {
					signalled = time;
					sting("sting_danger", 0.8F);
				}
			}

			fightPiece = piece;
			wanted = piece;
			mood = "chase";
			chosen = null;
			where(client, true);
			return;
		}

		if (fighting) {
			if (time - fightSeen < FIGHT_HOLD) {
				return;
			}

			fighting = false;
			wanted = null;
			mood = "after";
			quietUntil = time + AFTER_FIGHT;

			if (SIGNALLED.contains(fightPiece)) {
				sting("sting_clear", 0.8F);
			}

			return;
		}

		where(client, false);

		if (time >= quietUntil) {
			mood = film ? "film" : "calm";
		}

		tide(client);

		if (chosen != null && time >= chosenUntil) {
			// It has been heard; now the place itself.
			chosen = null;
			boolean room = place != null && place.room();
			quietUntil = time + (room ? 400 + RANDOM.nextInt(500) : 800 + RANDOM.nextInt(1600));
		}

		if (chosen == null && time >= quietUntil) {
			chosen = next();

			if (chosen != null) {
				lastChosen = chosen;
				int seconds = SECONDS.getOrDefault(chosen, 100);
				int times = place != null && place.room() ? 3 : seconds < 112 ? 2 : 1 + RANDOM.nextInt(2);
				chosenUntil = time + seconds * 20L * times - TAIL;
			}
		}

		wanted = chosen;
	}

	/** The mood the story gives to wherever one is; {@code ~vigil} or, one after the other, {@code ~vigil,grave}. */
	private static void cast(String asked) {
		// (A film has its own; what lies over the places goes on after it.)
		if (FilmPlayer.running()) {
			return;
		}

		String names = asked.startsWith("~") ? asked.substring(1) : "";

		if (!names.equals(cast == null ? "" : cast.zone())) {
			cast = names.isEmpty() ? null : new Place(names, List.of(names.split(",")), List.of(names.split(",")), false);

			if (chosen != null && (cast == null || !cast.day().contains(chosen))) {
				chosen = null;
			}

			quietUntil = Math.min(quietUntil, time + 60);
		}
	}

	private static List<String> list(Place place) {
		if (cast != null) {
			return cast.day();
		}

		return night ? place.night() : place.day();
	}

	/** The next piece of the place: in turns. */
	private static @Nullable String next() {
		List<String> list = place == null ? List.of() : list(place);

		if (list.isEmpty()) {
			return null;
		}

		return list.get((list.indexOf(lastChosen) + 1) % list.size());
	}

	/** Where the player is, and what a change of it does to the music ({@code still}: only take note of it). */
	private static void where(Minecraft client, boolean still) {
		double hour = OsmaraClient.hour(1.0F);
		boolean dark = hour >= 19.0 || hour < 6.0;

		if (time % 5 == 0 || candidate == null) {
			Place here = find(client);

			if (here != candidate) {
				candidate = here;
				candidateSince = time;
			}
		}

		boolean fresh = false;
		Place before = place;

		if (candidate != place) {
			boolean door = place == null || candidate.room() || place.room();
			long held = time - candidateSince;

			if (still || door && held >= ROOM_HOLD || held >= AREA_HOLD && time - arrived >= AREA_LEAST) {
				place = candidate;
				arrived = time;
				fresh = true;
			}
		}

		boolean turned = dark != night;
		night = dark;

		if (still || place == null || !fresh && !turned) {
			return;
		}

		if (chosen != null && list(place).contains(chosen)) {
			// The same piece belongs here too: it plays on.
			return;
		}

		boolean door = before != null && fresh && (before.room() || place.room());
		boolean first = fresh && !place.zone().isEmpty() && VISITED.add(place.zone());

		if (chosen == null && !door && !first) {
			// It was quiet anyway: not longer than a while from now.
			quietUntil = Math.min(quietUntil, time + 300);
			return;
		}

		chosen = null;
		quietUntil = time + (door ? 0 : first ? 260 : 160);

		if (first && !door && before != null) {
			sting("sting_place", 0.7F);
		}
	}

	private static Place find(Minecraft client) {
		String where = VoyageClient.state().getStringOr("place", Where.PLANET);

		if (where.equals(Where.FALCON)) {
			return ABOARD;
		} else if (!where.equals(Where.PLANET) || !OsmaraClient.active()) {
			return SPACE;
		}

		Vec3 at = com.phiro.sabercraft.planet.Osmara.toMap(client.player.position()).add(0.0, 0.5, 0.0);

		for (Place one : PLACES) {
			if (VoyagePlaces.in(at, one.zone())) {
				return one;
			}
		}

		return at.y > 80.0 ? LAND : BASIN;
	}

	/** The evening's fog comes: a deep signal, if nothing else plays. */
	private static void tide(Minecraft client) {
		double tide = OsmaraClient.active() ? OsmaraClient.tide(1.0F) : 0.0;

		if (tideBefore > 0.0 && tideBefore < 58.0 && tide >= 58.0 && tide - tideBefore < 1.0 && place != null && !place.room() && !FilmPlayer.running()) {
			chosen = null;
			quietUntil = Math.max(quietUntil, time + 260);
			sting("sting_tide", 0.8F);
		}

		tideBefore = tide;
	}

	/** A fight nobody named a piece for: by who is there. */
	private static String fits() {
		if (VoyageClient.state().getStringOr("place", "").equals(Where.SPACE)) {
			return "space";
		}

		int men = 0;
		int beasts = 0;

		for (ActorView actor : ActorScene.actors()) {
			if (actor.flag(VoyageActorsPayload.ENEMY) && actor.distance < 48.0 && actor.health() > 0.0F) {
				if (BEASTS.contains(actor.model)) {
					beasts++;
				} else {
					men++;
				}
			}
		}

		return men == 0 && beasts > 0 ? "creatures" : men > 4 ? "fight_2" : "fight_1";
	}

	/** A short signal over (or instead of) the music. */
	static void sting(String name, float volume) {
		Minecraft client = Minecraft.getInstance();
		ImmersionConfig config = ImmersionConfig.get();
		float loud = volume * config.musicVolume * client.getMusicVolume();

		if (config.music && config.musicStingers && loud > 0.0F) {
			client.getSoundManager().play(new SimpleSoundInstance(SaberCraft.id(PREFIX + name), SoundSource.MUSIC, loud, 1.0F, SoundInstance.createUnseededRandom(), false, 0,
					SoundInstance.Attenuation.NONE, 0.0, 0.0, 0.0, true));
		}
	}

	/** For the tests: what plays and why. */
	public static String describe() {
		return (wanted == null ? "silence" : wanted) + " (" + mood + (place == null ? "" : ", " + (place.zone().isEmpty() ? "open" : place.zone())) + (night ? ", night" : ", day") + ")";
	}
}
