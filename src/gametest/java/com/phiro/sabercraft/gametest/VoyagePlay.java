package com.phiro.sabercraft.gametest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.interior.ArrivalFilm;
import com.phiro.sabercraft.client.lang.SaberLanguage;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.TalkScreen;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageEffects;
import com.phiro.sabercraft.client.voyage.quest.GaleClient;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Cond;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Quests;
import com.phiro.sabercraft.voyage.Script;
import com.phiro.sabercraft.voyage.Spot;
import com.phiro.sabercraft.voyage.Voyage;
import com.phiro.sabercraft.voyage.VoyageProgress;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: plays the second chapter from a list of simple commands (one a line, or parted by
 * {@code ;}), as the tests and whoever builds it need it. {@code #} begins a comment.
 *
 * <pre>
 * enter m1.crew [flag,flag,count=3]   into the chapter at that stage (all main quests before it done), with these flags
 * enter m8.ready done:s1,done:s3       ... with these side quests done
 * reach m1.crew [flags]                as enter, but only if the story has not come there by itself
 * enter - [flags]                      into the chapter without a quest (free play), at the last place
 * tp town.quay [dx dy dz]              the player to a mark or a spot aboard
 * at 300 86 250 [yaw pitch]            the player to a point of the map; ~ as height: on the ground
 * look 90 [10]                         where the player looks;  look @sefa [dx dy dz], look town.quay [dx dy dz]: at someone, at a mark
 * look at 382.9 57.1 570.6             at a point of the map
 * heard [seconds] [hale]               waits until somebody speaks to the player (going along with that one)
 * walk 450.5 62 231.5 [12] [sneak]    on foot, with the keys, straight there (up steps as well);  see {@link VoyageSteps}
 * jump 455 70 245 [0.3] [walk]         runs off and jumps at the edge (so much before it), comes down there or it is a mistake
 * leap 346.4 70 280.4 [4]              runs so many ticks, jumps, and jumps again in the air: from one boat to the next
 * climb 454 78 226 [14]                up a net, a ladder, rungs, until the feet are up there;  calm [20]: waits for the lull after a gust, holding on
 * gust [20]                            waits until a gust blows where the player stands (to walk or jump right into it);  vel: where, and how fast
 * go town.quay [seconds]               walks there (keys held, straight on), at most so long;  go x z [seconds]: to that point (or x,y,z)
 * route town.quay | x y z [seconds]     the same along the way people would take: round corners, up and down stairs
 * stone 680.3 18 367.9 676.7 19.3 370.5 m10.notes>=1    from there the Force pushes at that point, again and again until the condition holds
 * meet sefa | m2.engine [seconds]      goes there the same way, looks at them (or at that thing) and presses the use key, as a player does
 * hop cageB  652 308 27.7 28.4         waits until that figure's height is between the two, then walks to x z
 * things name [prefix]                 a picture of each thing the story has laid out to be used here, from close by
 * cam x y z yaw pitch / cam @who left up forward / cam mark left up forward    the camera there; cam off
 * shot name                            a picture (screenshots/name.png)
 * wait 40 / until cond [seconds]       ticks; until a condition of the script holds (fails otherwise)
 * expect cond                          fails if it does not hold;  until up:foe1:85  waits until that figure stands so high
 * talk sefa / use spot / answer 2 / next / through [n n n]   speaks, uses, answers; through: to the end, with these answers in turn
 * speaks [seconds]                     waits until somebody begins to speak by themselves
 * shots name [2]                       watches the film that runs (or begins) and takes so many pictures of every shot
 * talking [seconds]                    waits until a conversation begins;  line m2.sefa.1: that line stands there now (its end; -: none)
 * film id / watch / skip               a film from the beginning; waits for its end; the skip key
 * reel name [40]                       a picture of the running film every so many ticks, until it ends;  lang de|en
 * aims look.town.well                  fails unless the player points at that thing now (or the end of its name: aims .well)
 * tells r.nilo.menu nilo              that conversation with these people begins;  pick 2 [3]: the real mouse clicks the second answer (so often in a row)
 * goal nine.board 164 39 638.6        fails unless the goal shown has these words (the end of its key) and its marker is there (point of the map)
 * sees fort.gate fort.crane/0/12/0      whether they can be seen from here (dx dy dz)
 * run set x; give 20                   commands of the script
 * hour 19.5 / tide 0.8 / weather 1     the hour, the fog, the weather at once
 * monkey 8 [seed]                      somebody plays who listens to nobody: walks, jumps, strikes, answers anything, skips, for so many seconds
 * leaps 20 [seed] [plain|still]        runs about (still: on the spot) and leaps again and again: jump, jump once more in the air, land, at once again (plain: only jumps)
 * dark? on | off | none                looks at the light of every picture;  none: fails if one was suddenly dark ({@link BlackWatch})
 * key space 5 / attack / click         a key held for some ticks; the attack key; the use key;  twice right|left [2]: a double click, with so many ticks between
 * smash s6.probe 12 cond               strikes at that thing, wherever it goes, at most so often, until the condition holds
 * cast key look x y z [yaw act held pose]     somebody at a point of the map (- for nothing);  walkto key x y z [blocks a second]
 * sound / threat 100                   what music and ambience play now (into the log); somebody is after the player
 * hold w ctrl / release w / release    keys (or mouse1, mouse2) held until they are let go; release alone: all of them
 * mouse 200 -30 [ticks]                the mouse moved so far (pixels), spread over some ticks
 * view first|back|front                the camera behind the player or not
 * effect blast 2 [forward up]          an effect in front of the camera
 * craft key look x y|~ z yaw [state]   a ship, a lift, a crate there; craft land|leave key; craft track key ticks x y z ...
 * mark name x y|~ z yaw                a mark the map does not have (yet), for this game;  mark? ...: only if it has none
 * ui book|shop|game|press|solve|is ...  the chapter's screens, see {@link com.phiro.sabercraft.client.voyage.ui.SheetPlay}
 * ride speeder|boat|off|race|chase|along|hold|follow ...   see there
 * times 10 | a ; b                     those commands, so many times;  until spot:<id>  waits for something to use
 * loose on|off                         what fails is only noted from here on (a picture, a line in the log)
 * marks travel.                        whoever is set down at a place whose name begins so stands free
 * veil on|off                          wide veils of light and mist under a shader pack (off, as a rule; the land is painted anew)
 * tongue de|en                         everything is in that language now: the setting (also on the disk), the goal, the words of whoever speaks, the voice, and no word is missing
 * lang de|en / again                   the language of the words; back into the chapter after quit, as saved (or straight away: as after a login)
 * skin wide|slim                       one's own figure with a loud skin: red hair, magenta second layer, blue and green limbs (nothing red may be seen on a limb)
 * cards read|hasty / dark key in stay out   the cards of the missions stay until a key puts them away (else they go by themselves at once);  into black with words
 * voice m2.echo.3 [20]                 waits until that recorded line is heard (its end; -: until nobody speaks);  every one is in the log with its length
 * sounds / sounds log on|off           what has a channel in the sound engine now;  every sound as it begins;  sounds fair | held: nothing there twice, nothing begun in the pause (held: and it is the pause; anew: counted from here on)
 * slide dusk.door.4 on|off             this change to the world, as if the story made it;  rides 60 [name every]  how the player fares with what moves (stuck: a mistake)
 * trace dax|off                        where somebody is and what they do, every half second, in the log
 * soft                                 from here on a mistake is only noted and the next enter goes on (all are told at the end)
 * lamps on|off                         the light of the lamps on what is round them (Shine), or without;  lamps: how many are painted
 * strip name 12 1 / drift name x y z yaw pitch [6]   pictures of consecutive ticks;  the same with the world standing still and the camera creeping along
 * hud on|off / stage quest.stage / die / quit (the chapter) / reload (the whole world: saved, closed, read from the disk again) / air on|off (off: as with a shader pack) / cmd say hi / log text / fps / where
 * foe storm 3 [mark|x y z]             enemies of a kind (group "test"), 10 blocks ahead or there;  rouse: they come
 * wear outfit scout                    has it and puts it on (hilt, blade, outfit, paint);  wear outfit: one's own skin again
 * guard on|off / hp [12] / skills       the guard key held; the health told or set; everything learnt
 * hunts foe1 / carry foe1 x y z        it knows where the player is and comes;  it stands there at once
 * bot 30 [cond]                        fights by itself, at most so many seconds, until the condition holds or all are beaten
 * fight 200 cond                       the same, but it goes on through the breaths between two waves and after a defeat
 * duel ring|hammer|crab|warden|oldtooth [phase]   a great opponent there, the fight begins (flag tmp.won when beaten)
 * scout keys|mouse 9 240               searches the fort through the glass without knowing where anything is, until so many are found, at most so many seconds
 * turns stroud 410 106 118 [air]        that opponent there at once, a last stroke from the end of its phase (or in the middle of a leap), and that stroke
 * wild / bring herd.1                  which animals are about and what they cost;  those of a mark come at once
 * folk / by sefa [3.5 1.5]            who lives near and what it costs;  behind somebody, looking at them (by, cam @, look @: also a kind, as lifter: the nearest)
 * event cart / step broke 30 / events  a small event at once;  until it is at that step (a/b: one of them; "none": over);  which goes on
 * dialogs r.                           every conversation whose name begins so, to its end, with all kinds of answers
 * flights [m1.]                       flies all films (whose name begins so) in a moment: no ship of the story may jump, spin or fly backwards
 * stages [m4|m4.home|all] [all|mixed|0..3] [ticks] [once]   goes through these stages by itself, in all courses of the story or one (mixed: each stage in one, in turn), and looks where everybody is (see {@link com.phiro.sabercraft.voyage.StageRun}); once: only as after a login
 * saves /folder [m3]                   goes on with each saved file of that folder (those whose name begins so): the story is where it was, the player on their feet
 * hulls                                what one bumps into at the ships is where they are seen
 * stairs                               every stair of the planet can be walked up and down without jumping
 * clock 12 1200                        the hour goes on to that one within so many ticks;  draw / draw off: the blade
 * done m1 m2                           these missions are over, no others (for what people say and where they are)
 * quick on|off                         a tiny window and hardly any land drawn: for long fights nobody looks at
 * quick window                         only the tiny window: walks and waits go faster, pictures keep their size
 * easy / normal / hard                 the difficulty; said before an enter it holds for that one and all that follow in this script
 * prop crate a 0 0 6 ...               something set up round the player (see VoyageProps);  tell key: where an actor is, what it does
 * mash 60 [!]cond                      only runs at the nearest enemy and clicks, until the condition holds or it is beaten: says which (flag tmp.mashed: it was enough)
 * tally                                what the fight was like so far (damage, blows, cost a tick);  fresh: counted anew
 * tallied perfect 2                    fails unless that was counted so often;  skill 5 0.15: how slow and how wrong the bot is
 * bacta 3                              so many charges
 * blocks                               every kind of block of the planet used and struck: nothing may change (but doors)
 * answers 40 [30 [droids]]             goes to everybody (or every droid) within so many blocks (at most so many of them): whom the hint offers has to answer, nobody else may
 * until boss                           until a great opponent fights
 * jumps                                fails if somebody who fights a duel was suddenly somewhere else so far (see {@link VoyageJumps})
 * audit                                fails if two people were in one place, somebody hung in the air or stood in a wall so far (see {@link VoyageAudit})
 * reach s3.storm 10                    waits for that stage; if it does not come, that is a mistake, and it is gone to at once (with loose on)
 * small on                             a small window (pictures stay as large): more ticks a second
 * back x y z yaw                       where the bot goes on in "win" after a defeat (up a climb it does not find itself)
 * snap strike.slam windup.throw         the bot takes a picture of these the next time it sees them
 * stands [5]                           fails unless all blocks so many chunks round the player are as the map and what the story shows have them
 * </pre>
 */
public final class VoyagePlay {
	private final ClientGameTestContext context;
	private TestServerContext host;
	/** Out to the title and into the same world again. */
	private final java.util.function.Supplier<TestServerContext> reopen;
	private final List<String> problems = new ArrayList<>();
	private final java.util.Set<String> noted = new java.util.HashSet<>();
	/** Goes on after what fails (for a long look at many things in one run). */
	private boolean loose;
	private boolean aside;
	/** Where the bot goes on after a defeat, if the way there is one it does not find itself (a climb). */
	private String back = "";
	/** The difficulty this script asked for, for every beginning from there on. */
	private String difficulty = "normal";
	/** The window is small but for the pictures. */
	private boolean small;
	private static ArrivalFilm.@Nullable Shot camera;

	/** On a server that nobody leaves. */
	public VoyagePlay(ClientGameTestContext context, TestServerContext host) {
		this(context, host, () -> host);
	}

	public VoyagePlay(ClientGameTestContext context, TestServerContext host, java.util.function.Supplier<TestServerContext> reopen) {
		listens = this;
		this.context = context;
		this.host = host;
		this.reopen = reopen;
		// (Nobody reads the cards of the missions here, unless the script says so: cards read.)
		com.phiro.sabercraft.client.voyage.ui.StoryCard.hastyForTest = true;
	}

	/** Where the planet round the player is not as the map with what the story shows on it (but doors, which open and shut): in the world, and as the player sees it. */
	private List<String> stands(int far) {
		if (!this.compute(s -> s.on(Where.PLANET))) {
			return new ArrayList<>();
		}

		List<String> found = this.compute(s -> stands(s.player().chunkPosition(), far, "", s.level(Where.PLANET).getChunkSource()::getChunkNow));
		found.addAll(this.context.computeOnClient(client -> stands(client.player.chunkPosition(), far, "seen: ",
				(x, z) -> client.level.getChunkSource().getChunk(x, z, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false))));
		return found;
	}

	private static List<String> stands(net.minecraft.world.level.ChunkPos me, int far, String where, java.util.function.BiFunction<Integer, Integer, net.minecraft.world.level.chunk.@Nullable LevelChunk> chunks) {
		List<String> found = new ArrayList<>();
		int index = com.phiro.sabercraft.planet.Osmara.index(me.getMinBlockX());
		net.minecraft.core.BlockPos origin = com.phiro.sabercraft.planet.Osmara.origin(index);

		for (int cx = me.x() - far; cx <= me.x() + far; cx++) {
			for (int cz = me.z() - far; cz <= me.z() + far; cz++) {
				net.minecraft.world.level.chunk.LevelChunk chunk = chunks.apply(cx, cz);

				if (chunk == null) {
					continue;
				}

				java.util.Map<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState> wanted = new java.util.HashMap<>();
				OsmaraMap.get().chunk(cx - (origin.getX() >> 4), cz - (origin.getZ() >> 4), com.phiro.sabercraft.planet.OsmaraWorld.shown(index), (x, y, z, state) -> wanted.put(new net.minecraft.core.BlockPos(x, y, z), state));

				for (int y = 0; y < com.phiro.sabercraft.planet.Osmara.HEIGHT; y++) {
					for (int i = 0; i < 256; i++) {
						net.minecraft.core.BlockPos at = new net.minecraft.core.BlockPos((cx << 4) - origin.getX() + (i & 15), y, (cz << 4) - origin.getZ() + (i >> 4));
						net.minecraft.world.level.block.state.BlockState is = chunk.getBlockState(at.offset(origin));
						net.minecraft.world.level.block.state.BlockState should = wanted.getOrDefault(at, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());

						if (is != should && (is.getBlock() != should.getBlock() || is.is(net.minecraft.world.level.block.Blocks.LIGHT))) {
							found.add(where + at.toShortString() + " " + is.getBlock() + " for " + should.getBlock());
						}
					}
				}
			}
		}

		return found;
	}

	/** Plays it all. What fails is thrown at the end of the first failing command. */
	public void play(String name, String script) {
		int number = 0;
		this.difficulty = "normal";
		this.loose = false;
		VoyageAudit.begin();
		VoyageJumps.begin();
		// (The one before may have taken pictures without it.)
		this.context.runOnClient(client -> {
			if (client.gui.hud.isHidden()) {
				client.gui.hud.toggle();
			}
		});
		boolean soft = false;
		boolean lost = false;

		for (String line : script.replace(';' + "\n", "\n").split("\n")) {
			number++;
			String text = line.strip();

			if (text.isEmpty() || text.startsWith("#")) {
				continue;
			}

			String[] parts = text.startsWith("run ") ? new String[] {text} : text.split(";");

			if (text.startsWith("times ")) {
				// (times 10 | until spot:s3.take 8 ; use s3.take: the same so many times.)
				int bar = text.indexOf('|');
				String all = (text.substring(bar + 1) + ";").repeat((int) number(text.substring(0, bar).split("\\s+"), 1, 1.0));
				parts = all.split(";");
			}

			if (text.startsWith("if ") && !lost) {
				// (if ch1.opt.prisoner | meet tamsin; through 1 1: only for a story that went that way.)
				int bar = text.indexOf('|');
				parts = this.test(text.substring(3, bar).strip()) ? text.substring(bar + 1).split(";") : new String[0];
			}

			for (String part : parts) {
				String command = part.strip();

				if (command.isEmpty() || command.startsWith("#")) {
					continue;
				}

				if (command.equals("soft")) {
					soft = true;
					continue;
				}

				// (After a mistake: on with the next beginning.)
				if (lost && !command.startsWith("enter ") && !List.of("easy", "normal", "hard").contains(command)) {
					continue;
				}

				lost = false;
				SaberCraft.LOGGER.info("PLAY {}:{} {}", name, number, command);

				try {
					this.command(command);
				} catch (RuntimeException | AssertionError error) {
					this.picture("failed_" + name + "_" + number);

					if (this.loose) {
						SaberCraft.LOGGER.warn("PLAY {}:{} {}: problem: {} | {}", name, number, command, error.getMessage(), this.describe());
						continue;
					}

					if (soft) {
						SaberCraft.LOGGER.info("PLAY FAILED {}, line {} ({}): {} {}", name, number, command, error.getMessage(), this.describe());
						this.problems.add(name + ", line " + number + " (" + command + "): " + error.getMessage());
						this.context.runOnClient(client -> client.gui.setScreen(null));
						this.command("release");
						lost = true;
						break;
					}

					throw new AssertionError(name + ", line " + number + " (" + command + "): " + error.getMessage() + "\n" + this.describe(), error);
				}
			}
		}

		SaberCraft.LOGGER.info("AUDIT {}: {} things found", name, VoyageAudit.found().size());
		SaberCraft.LOGGER.info("PLAY {}: {}", name, VoyageAudit.through());
		SaberCraft.LOGGER.info("JUMPS {}: {}", name, VoyageJumps.told());

		// (An empty line on the screen where a text is missing.)
		List<String> silent = SaberLanguage.askedInVainForTest().stream().filter(key -> key.startsWith(Script.PREFIX) && TOLD.add(key)).sorted().toList();

		if (!silent.isEmpty()) {
			this.problems.add(name + ": no text for " + String.join(", ", silent));
		}

		if (!this.problems.isEmpty()) {
			String all = String.join("\n", this.problems);
			// (The next script begins without them.)
			this.problems.clear();
			throw new AssertionError(all);
		}
	}

	/** Keys without a text that a script has been told of already. */
	private static final Set<String> TOLD = new HashSet<>();
	/** Pictures while a hand steers: their name, how many ticks apart, how many there are. */
	private String album = "";
	private int every = 60;
	private int taken;
	/** How large pictures are. */
	private int[] frame = {854, 480};

	/** A picture; this frame is drawn in any case, and a small window is large for as long as it takes. */
	private List<String> musicBefore = List.of();
	private String musicWanted = "";
	private volatile String stageNow = "";
	private static @org.jspecify.annotations.Nullable VoyagePlay listens;

	static {
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (listens != null) {
				listens.music(client);
			}
		});
	}

	/** Notes whatever changes in the music, and whether two pieces can be heard over each other. */
	private void music(Minecraft client) {
		List<String> levels = com.phiro.sabercraft.client.music.StoryMusic.levelsForTest();
		List<String> names = levels.stream().map(level -> level.substring(0, level.indexOf(' '))).toList();
		long loud = levels.stream().filter(level -> Integer.parseInt(level.substring(level.indexOf(' ') + 1)) > 30).count();

		if (loud > 1) {
			SaberCraft.LOGGER.warn("PLAY music: two at once: {}", levels);
		}

		this.voices(client);
		String wanted = com.phiro.sabercraft.client.voyage.VoyageMusic.describe();

		if (!names.equals(this.musicBefore) || !wanted.equals(this.musicWanted)) {
			SaberCraft.LOGGER.info("PLAY music: {} {} at tick {}, wanted {}", this.stageNow, levels, client.level == null ? 0 : client.level.getGameTime(), wanted);
			this.musicBefore = names;
			this.musicWanted = wanted;
		}
	}

	private String spoken = "";
	private String spokenLast = "";

	/** Notes every spoken line: when it begins, and how far it came. */
	private void voices(Minecraft client) {
		List<String> says = com.phiro.sabercraft.client.voyage.VoyageVoices.saysForTest();
		String now = says.isEmpty() ? "" : says.getFirst();
		String who = now.isEmpty() ? "" : now.substring(0, now.indexOf(' '));

		if (!who.equals(this.spoken)) {
			if (!this.spoken.isEmpty()) {
				SaberCraft.LOGGER.info("PLAY voice: over {}", this.spokenLast);
			}

			if (!now.isEmpty()) {
				SaberCraft.LOGGER.info("PLAY voice: {} at tick {}, film {}", now, client.level == null ? 0 : client.level.getGameTime(), FilmPlayer.ageForTest());
			}
		}

		this.spoken = who;
		this.spokenLast = now;
	}

	private void picture(String name) {
		this.picture(TestScreenshotOptions.of(name).withSize(this.frame[0], this.frame[1]));
	}

	private void picture(TestScreenshotOptions options) {
		if (this.small) {
			this.window(false);
			this.context.waitTicks(2);
		}

		if (Sparse.used()) {
			// (What was left out has to be built up first.)
			Sparse.full(true);
			this.context.waitTicks(3);

			boolean film = this.context.computeOnClient(client -> FilmPlayer.running());

			for (int i = 0; i < (film ? 12 : 80) && !this.context.computeOnClient(client -> !(client.gui.screen() instanceof net.minecraft.client.gui.screens.LevelLoadingScreen)
					&& client.levelRenderer.hasRenderedAllSections()); i++) {
				this.context.waitTick();
			}
		}

		this.context.takeScreenshot(options);
		Sparse.full(false);

		if (this.small) {
			this.window(true);
		}
	}

	private static double number(String[] words, int index, double other) {
		return index < words.length ? Double.parseDouble(words[index]) : other;
	}

	private void command(String command) {
		String[] words = command.split("\\s+");
		String first = words.length > 1 ? words[1] : "";

		if (java.util.Set.of("enter", "stage", "quit", "again", "reload").contains(words[0])) {
			VoyageJumps.fresh();
		}

		switch (words[0]) {
			case "enter" -> {
				this.back = "";
				this.enter(first, words.length > 2 ? words[2] : "");
				VoyageJumps.fresh();
				this.tough(false);
			}
			case "resume" -> {
				// (Goes on where the script before it ended; alone it begins there.)
				if (this.host.computeOnServer(server -> Voyage.session(server.getPlayerList().getPlayers().getFirst())) == null || !this.test("at:" + first)) {
					SaberCraft.LOGGER.info("PLAY not there by itself, begins at {}", first);
					this.enter(first, words.length > 2 ? words[2] : "");

					// (And where the one before it would have left off: x,y,z.)
					if (words.length > 3) {
						String[] at = words[3].split(",");
						this.server(session -> session.tp(Where.map(Double.parseDouble(at[0]), Double.parseDouble(at[1]), Double.parseDouble(at[2]), 0.0F)));
						this.loaded();
					}
				}
			}
			case "tp" -> {
				this.server(s -> s.put(Where.of(first).plus(number(words, 2, 0), number(words, 3, 0), number(words, 4, 0))));
				this.loaded();
			}
			case "at" -> {
				double x = number(words, 1, 0);
				double z = number(words, 3, 0);
				// (Layers lie up to one and a half blocks over the last whole block: whoever stood on that stood in the ground.)
				double y = words[2].startsWith("~") ? Math.max(OsmaraMap.get().surface((int) Math.floor(x), (int) Math.floor(z)) + 1.05, com.phiro.sabercraft.voyage.Ground.at(x, z) + 0.05) : number(words, 2, 0);
				this.server(s -> {
					double floor = words[2].length() > 1 && words[2].startsWith("~") ? s.ways(Where.PLANET).floor(x, Double.parseDouble(words[2].substring(1)), z, 6.0) : Double.NaN;
					Where there = Where.map(x, Double.isNaN(floor) ? y : floor, z, (float) number(words, 4, 0));
					s.safe(there);
					s.tp(there);
				});
				this.context.runOnClient(client -> client.player.setXRot((float) number(words, 5, 0)));
				this.loaded();
			}
			case "look" -> this.look(words);
			case "stone" -> this.stone(words);
			case "vel" -> SaberCraft.LOGGER.info("PLAY vel {}", this.context.<String, RuntimeException>computeOnClient(client -> client.player.position() + " " + client.player.getDeltaMovement()));
			case "walk", "jump", "leap", "climb", "calm", "gust" -> this.steps(words);
			case "go" -> {
				String[] exact = first.split(",");

				if (exact.length == 3) {
					this.go(Where.map(Double.parseDouble(exact[0]), Double.parseDouble(exact[1]), Double.parseDouble(exact[2]), 0.0F), number(words, 2, 20.0), 0.8);
				} else if (first.matches("-?[0-9.]+")) {
					// (A point of the place the player is in, here on foot: its height does not matter.)
					this.go(new Where(this.compute(VoyageSession::place), new Vec3(number(words, 1, 0), 0.0, number(words, 2, 0)), 0.0F), number(words, 3, 20.0), 0.35);
				} else {
					this.go(Where.of(first), number(words, 2, 20.0), 0.8);
				}
			}
			case "route" -> {
				// (The way people find, but walked with the keys: round corners, up stairs, never put anywhere.)
				boolean point = first.matches("-?[0-9.]+");
				Vec3 to = point ? new Vec3(number(words, 1, 0), height(words[2], number(words, 1, 0), number(words, 3, 0)), number(words, 3, 0)) : Where.of(first).at();
				this.route(to, number(words, point ? 4 : 2, 20.0));
			}
			case "meet" -> this.meet(first, number(words, 2, 20.0));
			case "hop" -> this.step(first, number(words, 2, 0), number(words, 3, 0), number(words, 4, -999.0), number(words, 5, 999.0));
			case "cam" -> this.camera(words);
			case "things" -> this.things(first, words.length > 2 ? words[2] : "");
			// around name x y z yaw [size [smaller]]: the six sides of the world seen from that point of the map, as the main menu wants them.
			case "around" -> {
				Vec3 at = new Vec3(number(words, 2, 0.0), number(words, 3, 0.0), number(words, 4, 0.0));
				new Around(this.context, still -> this.host.runOnServer(server -> server.tickRateManager().setFrozen(still)))
						.take(at, (float) number(words, 5, 0.0), (int) number(words, 6, 512), (int) number(words, 7, 1), first);
			}
			case "shot" -> {
				this.context.waitTicks(1);
				this.feet();

				// (Large ones for the project's page.)
				if (words.length > 3) {
					this.picture(TestScreenshotOptions.of(first).withSize((int) number(words, 2, 854.0), (int) number(words, 3, 480.0)));
				} else {
					this.picture(first);
				}
			}
			// strip name 12 1: so many pictures, one after so many ticks, nothing left out between them.
			case "strip" -> {
				Sparse.full(true);
				this.context.waitTicks(4);

				for (int i = 0; i < (int) number(words, 2, 8); i++) {
					this.context.takeScreenshot(TestScreenshotOptions.of(first + "_" + (char) ('a' + i / 26) + (char) ('a' + i % 26)).withSize(this.frame[0], this.frame[1]));
					this.context.waitTicks((int) number(words, 3, 1));
				}

				Sparse.full(false);
			}
			// drift name x y z yaw pitch [6]: the world stands still, and the camera creeps along: what flickers then does so by itself.
			case "drift" -> {
				Sparse.full(true);
				this.host.runOnServer(server -> server.tickRateManager().setFrozen(true));
				Vec3 at = this.compute(s -> s.world(new Vec3(number(words, 2, 0), number(words, 3, 0), number(words, 4, 0))));
				float yaw = (float) number(words, 5, 0);

				for (int i = 0; i < (int) number(words, 7, 6); i++) {
					double beside = i * 0.006;
					ArrivalFilm.Shot shot = new ArrivalFilm.Shot(at.add(Math.cos(Math.toRadians(yaw)) * beside, beside * 0.4, Math.sin(Math.toRadians(yaw)) * beside), yaw + i * 0.02F, (float) number(words, 6, 0));
					this.context.runOnClient(client -> FilmPlayer.cameraForTest(shot));
					this.context.waitTicks(i == 0 ? 4 : 1);
					this.context.takeScreenshot(TestScreenshotOptions.of(first + "_" + (char) ('a' + i / 26) + (char) ('a' + i % 26)).withSize(this.frame[0], this.frame[1]));
				}

				this.host.runOnServer(server -> server.tickRateManager().setFrozen(false));
				Sparse.full(false);
			}
			// follow 2 1.4 1 [0 1 0]: the camera goes along beside the player.
			case "follow" -> {
				Vec3 from = new Vec3(number(words, 1, 0), number(words, 2, 1), number(words, 3, 0));
				Vec3 to = new Vec3(number(words, 4, 0), number(words, 5, 1), number(words, 6, 0));
				this.context.runOnClient(client -> FilmPlayer.followForTest(from, to));
			}
			// frame 640 480 [2]: how large the window and its pictures are from now on (and how large the letters; alone: as always).
			case "frame" -> {
				this.frame = new int[] {(int) number(words, 1, 854), (int) number(words, 2, 480)};
				this.window(this.small);
				this.context.runOnClient(client -> {
					client.options.guiScale().set((int) number(words, 3, 0));
					client.resizeGui();
				});
				this.context.waitTicks(3);
			}
			// bind speeder j: another key for something (key.sabercraft.speeder, or key.jump...), none: no key, default: its own.
			case "bind" -> this.context.runOnClient(client -> {
				var mapping = java.util.Arrays.stream(client.options.keyMappings).filter(key -> key.getName().equals("key.sabercraft." + first) || key.getName().equals("key." + first)).findFirst().orElseThrow();
				mapping.setKey(words[2].equals("none") ? com.mojang.blaze3d.platform.InputConstants.UNKNOWN : words[2].equals("default") ? mapping.getDefaultKey()
						: com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(key(words[2])));
				net.minecraft.client.KeyMapping.resetMapping();
			});
			// lesson speeder 10 [words]: waits until that hint stands on the screen (with these words in it: the keys as they are set);  lesson none 5: none does for so long;  lesson: tells which.
			case "lesson" -> {
				boolean none = first.equals("none");
				String words2 = words.length > 3 ? command.split("\\s+", 4)[3] : "";

				for (int i = 0; ; i++) {
					String now = this.context.computeOnClient(client -> com.phiro.sabercraft.client.voyage.VoyageHud.lessonForTest());
					boolean stands = none ? now.contains(" stands ") : now.startsWith(first + " stands ") && now.contains(words2);

					if (first.isEmpty() || stands && !none || none && i > number(words, 2, 5) * 20.0) {
						SaberCraft.LOGGER.info("PLAY lesson: {}", now);
						break;
					}

					if (none ? stands : i > number(words, 2, 5) * 20.0) {
						throw new AssertionError("the hint is: " + now);
					}

					this.context.waitTick();
				}
			}
			case "far" -> this.context.runOnClient(client -> client.options.renderDistance().set((int) number(words, 1, 10.0)));
			case "wait" -> this.pause((int) number(words, 1, 20));
			case "until" -> {
				int most = (int) (number(words, words.length - 1, Double.NaN) * 20.0);
				String cond = command.substring(6, command.length() - words[words.length - 1].length()).strip();
				this.until(cond, most);
			}
			case "speaks" -> {
				int most = (int) (number(words, 1, 10.0) * 20.0);

				for (int i = 0; !this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen); i++) {
					if (i > most) {
						throw new AssertionError("nobody speaks");
					}

					this.context.waitTick();
				}
			}
			case "expect" -> {
				String cond = command.substring(7);

				if (!this.test(cond)) {
					throw new AssertionError("does not hold: " + cond);
				}
			}
			case "marks" -> {
				// (Where one is set down: nobody may arrive half in a shell or a rock.)
				List<String> shut = this.compute(session -> com.phiro.sabercraft.voyage.Stands.shut(session, first));

				if (!shut.isEmpty()) {
					throw new AssertionError(shut.size() + " places one would be stuck in: " + String.join("; ", shut));
				}
			}
			case "talk" -> {
				String whom = this.compute(s -> who(s, first) == null ? first : who(s, first).key);
				this.context.runOnClient(client -> VoyageClient.send("talk", whom));
				this.pause(4);

				if (!this.<Boolean>compute(s -> s.talking() || s.filming())) {
					SaberCraft.LOGGER.warn("PLAY: {} does not answer (too far away, or has nothing to say)", first);
				}
			}
			case "use" -> {
				// (An animal of the wild has a new number every time: wild.cat.91.* finds it.)
				String spot = !first.endsWith("*") ? first : this.<String>compute(s -> s.actors().stream().map(x -> x.key)
						.filter(x -> x.startsWith(first.substring(0, first.length() - 1))).findFirst().orElse(first));
				boolean far = this.<Boolean>compute(s -> s.spot(spot) != null && !s.near(s.spot(spot).at, s.spot(spot).reach + s.spot(spot).radius + 1.5));
				this.context.runOnClient(client -> VoyageClient.send("use", spot));
				this.pause(4);

				if (far) {
					throw new AssertionError("too far away");
				}
			}
			case "answer" -> {
				int answer = (int) number(words, 1, 1) - 1;
				this.say(answer);
			}
			case "next" -> {
				// (Where answers are offered one of them has to be taken.)
				if (this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen talk && talk.answersForTest() == 0)) {
					this.say(-1);
				}
			}
			case "sky" -> {
				this.server(com.phiro.sabercraft.voyage.Skies::passForTest);
				float most = 0.0F;
				String last = "";

				for (int i = 0; i < 10; i++) {
					this.context.waitTicks(10);
					last = this.context.computeOnClient(client -> com.phiro.sabercraft.client.voyage.VoyageTraffic.told());

					if (last.endsWith("2") || last.endsWith("1")) {
						most = Math.max(most, Float.parseFloat(last.split(" ")[1]));
					}
				}

				SaberCraft.LOGGER.info("PLAY sky over {}: heard at most {}, now {}", first, most, last);

				if (words.length > 2 && (first.equals("heard") ? most < number(words, 2, 0.5) : most > number(words, 2, 0.05))) {
					throw new IllegalStateException("a fly-by is " + (first.equals("heard") ? "not heard" : "heard") + ": at most " + most);
				}
			}
			case "through" -> this.through(words);
			case "listen" -> this.listen(words);
			case "talking" -> this.talking((int) (number(words, 1, 20.0) * 20.0));
			case "heard" -> this.heard((int) (number(words, 1, 30.0) * 20.0), words.length > 2 ? words[2] : "");
			case "film" -> {
				this.server(s -> s.film(first, null));
				this.context.waitTicks(3);
			}
			case "watch" -> this.watch((int) (number(words, 1, 180.0) * 20.0));
			case "shots" -> this.shots(first, (int) number(words, 2, 2));
			case "skip" -> this.skip();
			case "sees" -> this.sees(words);
			case "aims" -> {
				String at = this.context.computeOnClient(client -> {
					var target = com.phiro.sabercraft.client.voyage.VoyageInput.target(client, 1.0F);
					return target == null ? "nothing" : target.thing() != null ? target.thing().id() : target.actor() == null ? "?" : "somebody";
				});

				if (!at.endsWith(first)) {
					throw new AssertionError("points at " + at);
				}
			}
			case "goal" -> {
				String told = this.context.computeOnClient(client -> {
					CompoundTag state = VoyageClient.state();
					CompoundTag quest = com.phiro.sabercraft.client.voyage.VoyageHud.tracked();
					String key = quest == null ? "" : quest.getStringOr("goal", "");
					Vec3 at = VoyageClient.at(state.getCompoundOrEmpty("marker"));
					return key + (at == null ? " nowhere" : String.format(Locale.ROOT, " %.1f %.1f %.1f", at.x, at.y, at.z));
				});
				SaberCraft.LOGGER.info("PLAY goal is {}", told);
				String[] is = told.split(" ");

				if (!is[0].endsWith(first) || words.length > 4 && (is.length < 4
						|| new Vec3(number(words, 2, 0), number(words, 3, 0), number(words, 4, 0)).distanceTo(new Vec3(number(is, 1, 0), number(is, 2, 0), number(is, 3, 0))) > 1.5)) {
					throw new AssertionError("the goal is " + told);
				}
			}
			case "reel" -> this.reel(first, (int) number(words, 2, 40), (int) number(words, 3, 0));
			// dark m8.fell 10 20 12: into black with these words, there, and out (ticks).
			case "dark" -> this.server(s -> s.fade((int) number(words, 2, 10), (int) number(words, 3, 20), (int) number(words, 4, 12), first));
			// cards read: they stay as for a player; cards hasty: they go by themselves at once (as at the beginning).
			case "cards" -> com.phiro.sabercraft.client.voyage.ui.StoryCard.hastyForTest = first.equals("hasty");
			case "lang" -> this.context.runOnClient(client -> com.phiro.sabercraft.client.lang.SaberLanguage.set(first.equals("de") ? com.phiro.sabercraft.client.lang.SaberLanguage.GERMAN
					: com.phiro.sabercraft.client.lang.SaberLanguage.ENGLISH));
			case "tongue" -> this.tongue(first.equals("de"));
			case "skin" -> SkinLayerGameTest.loud(this.context, first.equals("slim"));
			case "run" -> this.server(s -> s.run(Script.parse(command.substring(4))));
			case "hour" -> this.server(s -> s.hour(Double.parseDouble(first)));
			case "tide" -> this.server(s -> {
				s.tideHold(Float.parseFloat(first));
				s.tideNow();
			});
			case "weather" -> this.server(s -> s.weather(Float.parseFloat(first)));
			case "key" -> {
				int key = key(first);
				this.context.getInput().holdKeyFor(key, (int) number(words, 2, 2));
			}
			case "hold" -> {
				for (int i = 1; i < words.length; i++) {
					this.hold(words[i], true);
				}
			}
			case "release" -> {
				for (String word : words.length > 1 ? List.of(words).subList(1, words.length) : List.copyOf(this.held)) {
					this.hold(word, false);
				}

				if (this.held.isEmpty()) {
					// (A window that changes its size may lose a key's going up.)
					this.context.waitTick();
					this.context.runOnClient(client -> net.minecraft.client.KeyMapping.releaseAll());
				}
			}
			case "mouse" -> {
				int ticks = Math.max(1, (int) number(words, 3, 1));

				for (int i = 0; i < ticks; i++) {
					this.context.getInput().moveCursor(number(words, 1, 0) / ticks, number(words, 2, 0) / ticks);
					this.context.waitTick();
				}
			}
			case "hand" -> this.context.runOnClient(client -> client.options.mainHand().set(first.equals("left") ? net.minecraft.world.entity.HumanoidArm.LEFT : net.minecraft.world.entity.HumanoidArm.RIGHT));
			case "view" -> this.context.runOnClient(client -> client.options.setCameraType(switch (first) {
				case "back" -> CameraType.THIRD_PERSON_BACK;
				case "front" -> CameraType.THIRD_PERSON_FRONT;
				default -> CameraType.FIRST_PERSON;
			}));
			case "effect" -> this.context.runOnClient(client -> {
				Vec3 eye = client.gameRenderer.mainCamera().position();
				Vec3 ahead = new Vec3(client.gameRenderer.mainCamera().forwardVector());
				VoyageEffects.show(first, eye.add(ahead.scale(number(words, 3, 6.0))).add(0.0, number(words, 4, 0.0), 0.0), number(words, 2, 1.0));
			});
			case "tough" -> this.tough(!first.equals("off"));
			case "ui" -> com.phiro.sabercraft.client.voyage.ui.SheetPlay.run(this.context, act -> this.server(act::accept), words);
			case "ride" -> this.ride(words);
			case "fly" -> this.fly(command, words);
			case "craft" -> this.craft(words);
			case "mark", "mark?" -> {
				if (words[0].equals("mark") || !OsmaraMap.get().hasMark(words[1])) {
					this.mark(words);
				}
			}
			case "attack" -> this.context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
			case "smash" -> {
				for (int i = 0; i < Integer.parseInt(words[2]) && !this.test(words[3]); i++) {
					this.command("by " + first + " 1.6");
					this.context.waitTicks(3);
					this.command("look @" + first);
					this.context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
					this.context.waitTicks(14);
				}

				if (!this.test(words[3])) {
					throw new AssertionError("it holds: " + first);
				}
			}
			case "click" -> this.context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
			// line sefa.1: this line of a conversation stands there now; line -: none does.
			case "line" -> {
				String stands = this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen talk ? talk.keyForTest() : "-");
				SaberCraft.LOGGER.info("PLAY line {}", stands);

				if (!stands.endsWith(first)) {
					throw new AssertionError("the line is " + stands);
				}
			}
			// point 2: the mouse on the second answer.
			case "point" -> {
				int[] at = this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen talk ? talk.answerForTest((int) number(words, 1, 1) - 1, client.getWindow().getGuiScale()) : null);

				if (at == null) {
					throw new AssertionError("no such answer");
				}

				this.context.getInput().setCursorPos(at[0], at[1]);
				this.context.waitTicks(1);
			}
			// tells r.nilo.menu nilo: that conversation with these people begins.
			case "tells" -> {
				String[] people = java.util.Arrays.copyOfRange(words, 2, words.length);
				this.server(s -> s.talk(first, people));
				this.context.waitTicks(4);
			}
			// pick 2: as a player does it: waits until the words stand there, the mouse goes to the second answer and clicks it.
			case "pick" -> {
				for (int i = 0; i < 400 && !this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen talk && talk.answersForTest() > 0 && talk.stands() % 2 == 1); i++) {
					this.context.waitTick();
				}

				this.context.waitTicks(16);
				int answer = (int) number(words, 1, 1) - 1;
				double[] at = this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen talk ? talk.answerOnScreen(answer) : null);

				if (at == null) {
					throw new AssertionError("no such answer: " + first);
				}

				SaberCraft.LOGGER.info("PLAY picks {} of {}", first, this.context.<String, RuntimeException>computeOnClient(client -> ((TalkScreen) client.gui.screen()).keyForTest()));
				this.context.getInput().setCursorPos(at[0], at[1]);
				this.context.waitTicks(2);

				for (int i = 0; i < (int) number(words, 2, 1); i++) {
					this.context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
				}

				this.context.waitTicks(8);
			}
			// twice right 2: a double click, so many ticks from the first press to the second.
			case "twice" -> {
				int button = first.equals("left") ? GLFW.GLFW_MOUSE_BUTTON_LEFT : GLFW.GLFW_MOUSE_BUTTON_RIGHT;
				int before = com.phiro.sabercraft.client.story.StoryClicks.keptForTest();
				this.context.getInput().pressMouse(button);
				this.context.waitTicks((int) number(words, 2, 2));
				this.context.getInput().pressMouse(button);
				SaberCraft.LOGGER.info("PLAY double click: {} kept", com.phiro.sabercraft.client.story.StoryClicks.keptForTest() - before);
			}
			case "hud" -> this.context.runOnClient(client -> {
				if (client.gui.hud.isHidden() == first.equals("on")) {
					client.gui.hud.toggle();
				}
			});
			case "stage" -> this.server(s -> {
				int dot = first.indexOf('.');
				s.go(first.substring(0, dot), first.substring(dot + 1));
				VoyageJumps.fresh();
				// (Far from where it happens: there.)
				Where at = Quests.get(first.substring(0, dot)).get(first.substring(dot + 1)).begins(s);

				if (at != null && (!at.place().equals(s.place()) || at.at().distanceTo(s.pos()) > 30.0)) {
					s.tp(at);
				}
			});
			case "reach" -> {
				try {
					this.until("at:" + first, (int) (number(words, 2, 10.0) * 20.0));
				} catch (AssertionError e) {
					// (Noted as a mistake, but what comes after it can still be looked at.)
					this.server(s -> {
						int dot = first.indexOf('.');
						s.go(first.substring(0, dot), first.substring(dot + 1));
					});
					throw e;
				}
			}
			case "air" -> this.context.runOnClient(client -> com.phiro.sabercraft.client.planet.OsmaraAir.plain = first.equals("off"));
			case "lamps" -> {
				if (!first.isEmpty()) {
					this.context.runOnClient(client -> com.phiro.sabercraft.client.ImmersionConfig.get().lampLight = first.equals("on"));
					this.pause(25);
				}

				SaberCraft.LOGGER.info("PLAY lamps {}: {} painted", first, this.context.<Integer, RuntimeException>computeOnClient(client -> com.phiro.sabercraft.client.planet.Shine.drawnForTest()));
			}
			case "veil" -> {
				this.context.runOnClient(client -> {
					com.phiro.sabercraft.client.planet.OsmaraModels.bare = first.equals("off");
					client.levelExtractor.allChanged();
				});
				this.pause(60);
			}
			case "quit" -> this.server(s -> {
				// (A script that only plays something on the side: no main mission is to begin when it comes back.)
				this.aside = !s.progress().finished && s.progress().quests.entrySet().stream().allMatch(quest -> quest.getValue().equals("done") || !quest.getKey().startsWith("m"));
				s.progress().finished |= this.aside;
				Voyage.leave(s.player());
			});
			case "trace" -> VoyageAudit.traced = first.equals("off") ? "" : first;
			case "loose" -> this.loose = first.equals("on");
			case "again" -> {
				this.host.runOnServer(server -> Voyage.enter(server.getPlayerList().getPlayers().getFirst(), "continue"));
				this.context.waitTicks(10);

				if (this.aside) {
					this.aside = false;
					this.server(s -> s.progress().finished = false);
				}

				this.loaded();
			}
			case "reload" -> {
				// (As a player does it who ends the game for today: the world is saved, closed and read from the disk again.)
				this.host = this.reopen.get();
				this.loaded();
				VoyageJumps.fresh();
			}
			case "slide" -> this.server(s -> s.show(first, !words[2].equals("off")));
			// full? x y z yes|no: whether a place of the map is filled, in the world and in what the player sees of it.
			case "full?" -> {
				boolean wanted = !words[4].equals("no");
				net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.containing(number(words, 1, 0) + 8192.0, number(words, 2, 0), number(words, 3, 0) + 8192.0);
				boolean there = this.<Boolean>compute(s -> !s.player().level().getBlockState(at).isAir());
				boolean seen = this.context.computeOnClient(client -> !client.level.getBlockState(at).isAir());

				if (there != wanted || seen != wanted) {
					throw new AssertionError("the place " + at + " of the world should be " + (wanted ? "filled" : "free") + ": server " + (there ? "filled" : "free") + ", client " + (seen ? "filled" : "free"));
				}
			}
			case "rides" -> this.rides((int) number(words, 1, 40), words.length > 2 ? words[2] : "", (int) number(words, 3, 0));
			case "pain" -> this.pain((int) (number(words, 1, 60.0) * 20.0), words.length > 2 ? words[2] : "");
			case "leaps" -> this.leaps((int) (number(words, 1, 20.0) * 20.0), (long) number(words, 2, 1.0), words.length > 3 ? words[3] : "");
			case "dark?" -> {
				if (first.equals("none")) {
					this.context.waitTicks(2);
					SaberCraft.LOGGER.info("PLAY dark? {}", BlackWatch.told());
					List<String> dark = BlackWatch.found();
					BlackWatch.watch(false);

					if (!dark.isEmpty()) {
						throw new AssertionError(dark.size() + " times suddenly dark: " + dark.getFirst());
					}
				} else {
					this.context.runOnClient(client -> BlackWatch.watch(first.equals("on")));
				}
			}
			case "monkey" -> this.monkey((int) (number(words, 1, 8.0) * 20.0), (long) number(words, 2, 1.0));
			case "die" -> {
				this.server(s -> s.fail("fail.down"));
				this.context.waitTicks(60);
			}
			case "foe" -> this.foe(words);
			case "prop" -> {
				this.context.waitTicks(3);
				this.server(s -> VoyageProps.put(s, words));
			}
			case "tell" -> SaberCraft.LOGGER.info("PLAY {}", this.<String>compute(s -> VoyageProps.tell(s, first)));
			case "let" -> this.context.getInput().releaseKey(key(first));
			case "quick" -> {
				this.small = first.equals("window");
				this.context.runOnClient(client -> client.options.renderDistance().set(first.equals("on") ? 2 : 10));
				this.window(!first.equals("off"));
			}
			// (Only the window: as far to see as ever, the pictures as large as ever, and faster.)
			case "small" -> {
				this.small = !first.equals("off");
				this.window(this.small);
			}
			case "duel" -> this.duel(first, (int) number(words, 2, 1));
			case "scout" -> {
				int enough = (int) number(words, 2, 6);
				int found = new VoyageScout(this.context, first.equals("mouse"), () -> this.<Integer>compute(s -> (int) s.progress().flags.stream().filter(flag -> flag.startsWith("m4.saw.")).count())).search((int) number(words, 3, 240.0), enough);

				if (found < enough) {
					throw new AssertionError("only " + found + " things of the fort were found");
				}
			}
			case "turns" -> this.turns(first, number(words, 2, 0.0), number(words, 3, 0.0), number(words, 4, 0.0), words.length > 5 && words[5].equals("air"));
			case "easy", "normal", "hard" -> this.difficulty(words[0]);
			// (Nobody strikes for so long: these machines take many ticks for what a hand does at once.)
			case "truce" -> this.server(s -> com.phiro.sabercraft.voyage.Fights.truce(s, (int) number(words, 1, 100.0)));
			case "draw" -> this.server(s -> com.phiro.sabercraft.voyage.Kit.hands(s, !first.equals("off")));
			case "clock" -> this.server(s -> s.hourTo(Double.parseDouble(first), (int) number(words, 2, 1200.0)));
			case "wild" -> SaberCraft.LOGGER.info("PLAY {}", this.<String>compute(com.phiro.sabercraft.voyage.Wildlife::tell));
			case "folk" -> SaberCraft.LOGGER.info("PLAY {}", this.<String>compute(com.phiro.sabercraft.voyage.Residents::tell));
			case "done" -> this.server(s -> {
				s.progress().quests.clear();

				for (int i = 1; i < words.length; i++) {
					s.progress().quests.put(words[i], "done");
				}
			});
			case "event" -> {
				for (int i = 0; !this.<Boolean>compute(s -> com.phiro.sabercraft.voyage.SmallEvents.start(s, first)); i++) {
					if (i > 30) {
						throw new AssertionError("no room for it");
					}

					this.context.waitTicks(3);
				}
			}
			// (Which of the rounds somebody is on is chance: this one, now.)
			case "round" -> {
				if (!this.<Boolean>compute(s -> com.phiro.sabercraft.voyage.folk.Rounds.put(s, first))) {
					throw new AssertionError("nobody could come on the round " + first);
				}
			}
			case "step" -> {
				List<String> steps = List.of(first.split("/"));
				int most = (int) (number(words, 2, 30.0) * 20.0);

				for (int i = 0; !steps.contains(this.<String>compute(s -> com.phiro.sabercraft.voyage.folk.Happenings.of(s).step())); i += 2) {
					if (i > most) {
						throw new AssertionError("not at that step: " + this.<String>compute(com.phiro.sabercraft.voyage.SmallEvents::tell) + ", threatened " + this.<Boolean>compute(VoyageSession::threatened) + ", "
								+ this.<String>compute(VoyageBot::tally));
					}

					this.context.waitTicks(2);
				}
			}
			case "events" -> SaberCraft.LOGGER.info("PLAY {}", this.<String>compute(com.phiro.sabercraft.voyage.SmallEvents::tell));
			case "dialogs" -> {
				String told = this.<String>compute(s -> com.phiro.sabercraft.voyage.TalkRun.all(s, first));
				SaberCraft.LOGGER.info("PLAY {}", told);
			}
			case "stages" -> this.stages(words);
			case "saves" -> this.saves(java.nio.file.Path.of(first), words.length > 2 ? words[2] : "");
			case "flights" -> {
				String told = this.<String>compute(s -> com.phiro.sabercraft.voyage.FlightRun.films(s, first));
				SaberCraft.LOGGER.info("PLAY {}", told);

				if (!told.contains(" 0 faults")) {
					throw new AssertionError(told);
				}
			}
			case "hulls" -> {
				List<String> bad = com.phiro.sabercraft.client.voyage.craft.Hulls.check();
				bad.addAll(com.phiro.sabercraft.client.voyage.craft.Hulls.walk("", 40.0));

				if (!bad.isEmpty()) {
					throw new AssertionError("one bumps into what is not there (PlanetPreview --hulls <file> writes it anew): " + String.join("; ", bad));
				}
			}
			case "stairs" -> {
				List<String> bad = com.phiro.sabercraft.test.preview.PlanetStairs.check();

				if (!bad.isEmpty()) {
					throw new AssertionError("stairs one cannot walk (PlanetPreview --stairs): " + String.join("; ", bad));
				}
			}
			case "by" -> this.server(s -> {
				com.phiro.sabercraft.voyage.Actor actor = who(s, first);

				if (actor == null && s.spot(first) != null) {
					// (A thing to use: a step from it, where one can stand.)
					Vec3 thing = s.spot(first).at;

					for (int i = 0; i < 32; i++) {
						double a = i * Math.PI / 8.0;
						Vec3 at = thing.add(Math.sin(a) * number(words, 2, 1.7), 0.0, Math.cos(a) * number(words, 2, 1.7));
						double floor = s.ways(s.place()).floor(at.x, at.y, at.z, 2.0);

						Vec3 on = new Vec3(at.x, floor, at.z);

						// (Not in a wall, and not in another room.)
						if (!Double.isNaN(floor) && (i > 15 || free(s, on, thing))) {
							s.tp(new Where(s.place(), on, Where.look(on, thing)));
							return;
						}
					}
				}

				if (actor == null) {
					throw new IllegalStateException("nobody by that name: " + first);
				}

				com.phiro.sabercraft.voyage.Ways ways = s.ways(actor.place);
				Vec3 on = null;

				// (There, or as far off in another direction, where nothing is between.)
				for (int turn : new int[] {0, 45, -45, 90, -90, 135, -135, 180}) {
					Where at = new Where(actor.place, actor.pos(), actor.yaw + turn).step(number(words, 3, 1.5), 0.0, -number(words, 2, 3.5));
					double floor = ways.floor(at.at().x, at.at().y, at.at().z, 1.4);
					Vec3 one = Double.isNaN(floor) ? null : new Vec3(at.at().x, floor, at.at().z);

					if (one != null && ways.straight(one, actor.pos())) {
						on = one;
						break;
					}
				}

				on = on == null ? actor.where().step(0.0, 0.0, 1.5).at() : on;
				s.tp(new Where(actor.place, on, Where.look(on, actor.pos())));
			});
			case "bring" -> this.server(s -> SaberCraft.LOGGER.info("PLAY bring {}: {}", first, com.phiro.sabercraft.voyage.Wildlife.bring(s, first)));
			case "rouse" -> this.server(s -> com.phiro.sabercraft.voyage.Fights.raise(s, first.isEmpty() ? "test" : first));
			case "hunts" -> this.server(s -> com.phiro.sabercraft.voyage.Fights.attack(s.actor(first)));
			case "carry" -> this.server(s -> s.actor(first).at(Where.map(number(words, 2, 0), number(words, 3, 0), number(words, 4, 0), 0.0F)));
			case "guard" -> {
				if (first.equals("on")) {
					this.context.getInput().holdKey(GLFW.GLFW_KEY_R);
				} else {
					this.context.getInput().releaseKey(GLFW.GLFW_KEY_R);
				}

				this.context.waitTicks(2);
			}
			case "hp" -> {
				if (words.length > 1) {
					this.server(s -> s.player().setHealth(Float.parseFloat(first)));
				}

				SaberCraft.LOGGER.info("PLAY health {}", this.<Float>compute(s -> s.player().getHealth()));
			}
			case "wear" -> this.server(s -> {
				String which = words.length > 2 ? words[2] : "";

				if (!which.isEmpty()) {
					s.set("own." + first + "." + which);
				}

				com.phiro.sabercraft.voyage.Wardrobe.wear(s, first, which);
			});
			case "skills" -> this.server(s -> {
				for (String flag : List.of("skill.echo", "skill.push", "skill.pull", "skill.leap", "skill.lamplight", "up.wide", "up.return", "up.riposte", "up.throw", "up.air",
						"up.focus2", "up.push2", "up.leap2")) {
					if (words.length < 2 || flag.startsWith(first)) {
						s.set(flag);
					}
				}
			});
			case "bot" -> new VoyageBot(this.context, this::state, () -> this.<String>compute(VoyageBot::tally)).fight(number(words, 1, 30.0), words.length > 2 ? () -> this.test(command.split("\\s+", 3)[2]) : () -> false);
			case "back" -> this.back = command.substring(4).strip();
			case "win" -> this.win((int) number(words, 1, 90.0), command.split("\\s+", 3)[2]);
			case "fight" -> {
				// Goes on through the breaths between two waves, and after a defeat.
				String until = command.split("\\s+", 3)[2];
				int from = this.<Integer>compute(s -> s.time());

				while (!this.test(until) && this.<Integer>compute(s -> s.time()) - from < number(words, 1, 60.0) * 20.0) {
					new VoyageBot(this.context, this::state, () -> this.<String>compute(VoyageBot::tally)).fight(20.0, () -> this.test(until));
					this.context.waitTicks(10);
				}
			}
			case "mash" -> this.mash(number(words, 1, 60.0), command.split("\\s+", 3)[2]);
			case "blocks" -> SaberCraft.LOGGER.info("PLAY blocks: {}", this.<String>compute(VoyageAudit::blocks));
			case "answers" -> this.answers(number(words, 1, 40.0), (int) number(words, 2, 30.0), words.length > 3 && words[3].equals("droids"));
			case "audit" -> {
				List<String> found = VoyageAudit.found();

				if (!found.isEmpty()) {
					throw new AssertionError(found.size() + " things wrong: " + String.join(" ## ", found));
				}
			}
			case "stands" -> {
				List<String> found = this.stands((int) number(words, 1, 5));

				if (!found.isEmpty()) {
					throw new AssertionError(found.size() + " blocks are otherwise than shown: " + String.join("; ", found.subList(0, Math.min(8, found.size()))));
				}
			}
			// A change to the world there and back, tick by tick: what stands and what is seen of it must still be the last of them.
			case "flip" -> {
				for (int i = 1; i <= (int) number(words, 2, 40); i++) {
					boolean on = i % 2 == 0;
					this.server(s -> s.showNow(first, on));
					this.context.waitTicks(1);
				}
			}
			case "jumps" -> {
				List<String> found = VoyageJumps.found();

				if (!found.isEmpty()) {
					throw new AssertionError(found.size() + " jumps: " + String.join(" ## ", found));
				}
			}
			case "drops" -> this.drops((int) number(words, 1, 24));
			case "round?" -> this.round(first);
			case "bacta" -> this.server(s -> s.count("bacta", (int) number(words, 1, 3)));
			case "snap" -> {
				VoyageBot.SNAPS.clear();
				VoyageBot.SNAPS.addAll(List.of(words).subList(1, words.length));
			}
			case "skill" -> {
				VoyageBot.delay = (int) number(words, 1, 6.0);
				VoyageBot.errs = number(words, 2, 0.2);
			}
			case "tally" -> SaberCraft.LOGGER.info("PLAY tally {}", this.<String>compute(VoyageBot::tally));
			case "compare" -> this.compare(words);
			case "kills" -> this.kills(words);
			case "prowl" -> this.prowl((int) number(words, 1, 100), words.length > 2 ? words[2] : "foe", words.length > 3 && words[3].equals("out"));
			case "tallied" -> {
				int is = this.<Integer>compute(s -> com.phiro.sabercraft.voyage.fight.FightData.of(s).tally.getOrDefault(first, 0));

				if (is < number(words, 2, 1)) {
					throw new AssertionError(first + " counted " + is + " times: " + this.<String>compute(VoyageBot::tally));
				}
			}
			case "fresh" -> this.server(VoyageBot::fresh);
			case "mother" -> this.server(s -> {
				// What becomes of the great crab after the fight.
				if (first.equals("leaves")) {
					TestArenas.mother.leaves(s, s.actor("boss").where().step(0.0, 0.0, 12.0).at(), x -> x.set("tmp.left"));
				} else {
					TestArenas.mother.dies(s);
				}
			});
			case "cmd" -> this.host.runCommand(command.substring(4));
			case "log" -> SaberCraft.LOGGER.info("PLAY {}", command.substring(3).strip());
			case "cast" -> this.server(s -> {
				var actor = s.cast(first, words[2], Where.map(number(words, 3, 0), number(words, 4, 0), number(words, 5, 0), (float) number(words, 6, 0)));

				if (words.length > 7 && !words[7].equals("-")) {
					actor.act(words[7]);
				}

				if (words.length > 8 && !words[8].equals("-")) {
					actor.hold(words[8]);
				}

				if (words.length > 9) {
					actor.pose(com.phiro.sabercraft.voyage.Actor.Pose.valueOf(words[9]));
				}
			});
			case "walkto" -> this.server(s -> s.walk(s.actor(first), Where.map(number(words, 2, 0), number(words, 3, 0), number(words, 4, 0), 0.0F), number(words, 5, 1.6), null));
			// pulse name seconds: how long a picture takes, second by second (run alone, every picture painted)
			case "pulse" -> {
				this.context.runOnClient(client -> {
					client.options.framerateLimit().set(260);
					client.options.enableVsync().set(false);
				});
				StringBuilder each = new StringBuilder();
				Spent spent = words.length > 3 ? new Spent() : null;
				int seconds = (int) number(words, 2, 10);
				int frames = 0;
				long start = System.nanoTime();

				for (int i = 0; i < seconds; i++) {
					this.context.waitTicks(20);
					int fps = this.context.computeOnClient(Minecraft::getFps);
					frames += fps;
					each.append(String.format(Locale.ROOT, " %.0f", 1000.0 / Math.max(1, fps)));
				}

				SaberCraft.LOGGER.info("PLAY pulse {}:{} ms; in the middle {} ms, a tick {} ms", first, each, 1000 * seconds / Math.max(1, frames), (System.nanoTime() - start) / 1_000_000L / (20L * seconds));

				if (spent != null) {
					spent.tell(first);
				}
			}
			case "fps" -> SaberCraft.LOGGER.info("PLAY fps {} actors drawn {}", this.context.computeOnClient(Minecraft::getFps), ActorScene.drawnForTest());
			case "perf" -> {
				// What a tick with its frame costs here (small window: what is counted is the work, not the painting without a graphics card).
				this.window(true);
				this.context.waitTicks(60);
				long start = System.nanoTime();
				long frames = 0L;

				for (int i = 0; i < 100; i++) {
					this.context.waitTick();
					frames += this.context.computeOnClient(Minecraft::getFrameTimeNs);
				}

				double all = (System.nanoTime() - start) / 1.0E8;
				double tick = this.host.computeOnServer(server -> server.getAverageTickTimeNanos() / 1.0E6);
				SaberCraft.LOGGER.info("PLAY perf {}: tick with frame {} ms, server tick {} ms, frame {} ms, actors drawn {}, memory {} MB", first, String.format(Locale.ROOT, "%.1f", all),
						String.format(Locale.ROOT, "%.2f", tick), String.format(Locale.ROOT, "%.1f", frames / 1.0E8), ActorScene.drawnForTest(),
						(Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) >> 20);
				this.window(this.small);
			}
			// sounds log on|off: every sound that begins, into the log;  sounds: what has a channel just now, and whether the game stands still.
			// Waits until that line is heard (its end; -: until nobody speaks).
			case "voice" -> {
				int most = (int) (20 * number(words, 2, 20.0));
				int waited = 0;

				while (first.equals("-") != this.spoken.isEmpty() || !first.equals("-") && !this.spoken.endsWith("." + first)) {
					if (waited++ > most) {
						throw new AssertionError("nobody says it, but: " + (this.spoken.isEmpty() ? "nothing" : this.spoken));
					}

					this.context.waitTick();
				}
			}
			// (sounds fair: nothing has begun in the pause, no loop and no voice is there twice; sounds held: the same, and it is the pause.)
			case "sounds" -> this.context.runOnClient(client -> {
				if (first.equals("log")) {
					SoundWatch.log(client, words[2].equals("on"));
				} else if (first.equals("anew")) {
					SoundWatch.anew();
				} else if (first.equals("fair") || first.equals("held")) {
					List<String> wrong = SoundWatch.wrong(client);

					if (first.equals("held") != client.isPaused()) {
						wrong.add(client.isPaused() ? "the game stands still" : "the game goes on");
					}

					if (!wrong.isEmpty()) {
						throw new AssertionError(String.join("; ", wrong));
					}
				} else {
					SaberCraft.LOGGER.info("PLAY sounds{}: {}", client.isPaused() ? " (paused)" : "", SoundWatch.now(client));
				}
			});
			case "sound" -> this.context.runOnClient(client -> SaberCraft.LOGGER.info("PLAY sound: music {}, engine {} ({} audible), around: {}", com.phiro.sabercraft.client.voyage.VoyageMusic.describe(),
					com.phiro.sabercraft.client.music.StoryMusic.playing(), com.phiro.sabercraft.client.music.StoryMusic.audibleForTest(),
					com.phiro.sabercraft.client.voyage.VoyageAmbience.describe()));
			case "threat" -> this.server(s -> s.threat((int) number(words, 1, 100.0)));
			case "where" -> SaberCraft.LOGGER.info("PLAY {}", this.describe());
			// Which card or sheet has the picture, how black it is, and whether the story waits for it.
			case "picture" -> {
				String shown = this.context.computeOnClient(client -> {
					var sheet = com.phiro.sabercraft.client.voyage.ui.SheetScreen.shown();
					return (sheet == null ? String.valueOf(client.gui.screen()) : sheet.getClass().getSimpleName()) + ", black " + com.phiro.sabercraft.client.voyage.VoyageHud.blackForTest();
				});
				SaberCraft.LOGGER.info("PICTURE {}, {}", shown, this.host.computeOnServer(server -> {
					VoyageSession s = Voyage.session(server.getPlayerList().getPlayers().getFirst());
					return s == null ? "no story" : "reading " + s.reading() + ", film " + s.filming() + ", talk " + s.talking() + ", quests " + s.progress().quests;
				}));
			}
			default -> throw new IllegalArgumentException("no such command");
		}
	}

	/**
	 * fly turret WAVE | WAVE ..., fly sortie STAGE | STAGE ...: begins one; fly from N: at which wave or stage the
	 * next begins; fly auto on|off: flown by itself; fly skip: what is to be done is done; fly lose; fly where.
	 */
	private void fly(String command, String[] words) {
		switch (words[1]) {
			case "turret", "sortie" -> {
				List<String> script = java.util.Arrays.stream(command.substring(command.indexOf(words[1]) + 6).split("\\|")).map(String::strip).toList();
				Runnable then = () -> SaberCraft.LOGGER.info("PLAY flight over");
				this.server(s -> {
					if (words[1].equals("turret")) {
						com.phiro.sabercraft.voyage.Flight.turret(s, script, then);
					} else {
						com.phiro.sabercraft.voyage.Flight.sortie(s, script, then);
					}
				});
			}
			case "from" -> this.server(s -> {
				s.count("flight.turret", (int) number(words, 2, 0));
				s.count("flight.sortie", (int) number(words, 2, 0));
			});
			case "auto" -> this.context.runOnClient(client -> com.phiro.sabercraft.client.voyage.flight.FlightClient.auto(words[2].equals("on")));
			case "skip" -> this.context.runOnClient(client -> com.phiro.sabercraft.client.voyage.flight.FlightClient.skip());
			case "lose" -> this.context.runOnClient(client -> com.phiro.sabercraft.client.voyage.flight.FlightClient.lose());
			case "where" -> {
				String text = this.context.computeOnClient(client -> com.phiro.sabercraft.client.voyage.flight.FlightClient.where());
				SaberCraft.LOGGER.info("PLAY {}", text);
			}
			default -> throw new IllegalArgumentException("fly " + words[1]);
		}
	}

	private final List<String> held = new ArrayList<>();

	private void hold(String name, boolean down) {
		if (down && !this.held.contains(name)) {
			this.held.add(name);
		} else if (!down) {
			this.held.remove(name);
		}

		int button = name.equals("mouse1") ? GLFW.GLFW_MOUSE_BUTTON_LEFT : name.equals("mouse2") ? GLFW.GLFW_MOUSE_BUTTON_RIGHT : -1;

		if (button >= 0 && down) {
			this.context.getInput().holdMouse(button);
		} else if (button >= 0) {
			this.context.getInput().releaseMouse(button);
		} else if (down) {
			this.context.getInput().holdKey(key(name));
		} else {
			this.context.getInput().releaseKey(key(name));
		}
	}

	private static int key(String name) {
		return switch (name) {
			case "space" -> GLFW.GLFW_KEY_SPACE;
			case "esc", "escape" -> GLFW.GLFW_KEY_ESCAPE;
			case "enter" -> GLFW.GLFW_KEY_ENTER;
			case "shift" -> GLFW.GLFW_KEY_LEFT_SHIFT;
			case "ctrl" -> GLFW.GLFW_KEY_LEFT_CONTROL;
			case "tab" -> GLFW.GLFW_KEY_TAB;
			case "up" -> GLFW.GLFW_KEY_UP;
			case "down" -> GLFW.GLFW_KEY_DOWN;
			case "alt" -> GLFW.GLFW_KEY_LEFT_ALT;
			default -> {
				if (name.length() != 1) {
					throw new AssertionError("no such key: " + name);
				}

				yield name.toUpperCase(Locale.ROOT).charAt(0);
			}
		};
	}

	// --- Into the chapter ----------------------------------------------------------------------------------

	private void difficulty(String id) {
		this.difficulty = id;
		this.host.runOnServer(server -> {
			VoyageSession session = Voyage.session(server.getPlayerList().getPlayers().getFirst());

			if (session != null) {
				session.progress().difficulty = id;
			}
		});
		this.context.waitTicks(1);
	}

	/** Files of the chapter as somebody left them (another version, too): each is gone on with; the story has to be where it was, the player on their feet, and the land as it is now. */
	private void saves(java.nio.file.Path folder, String prefix) {
		List<java.nio.file.Path> files;

		try (var all = java.nio.file.Files.list(folder)) {
			files = all.filter(f -> f.toString().endsWith(".json") && f.getFileName().toString().startsWith(prefix)).sorted().toList();
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}

		List<String> wrong = new ArrayList<>();

		for (java.nio.file.Path file : files) {
			String name = file.getFileName().toString();
			com.google.gson.JsonObject was;

			try {
				was = com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(file)).getAsJsonObject();
			} catch (java.io.IOException e) {
				throw new java.io.UncheckedIOException(e);
			}

			this.host.runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				Voyage.leave(player);
			});
			this.context.waitTicks(6);
			this.host.runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				java.nio.file.Path to = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("sabercraft").resolve("story");

				try {
					java.nio.file.Files.createDirectories(to);
					java.nio.file.Files.deleteIfExists(to.resolve(player.getUUID() + ".ch2.replay.json"));
					java.nio.file.Files.copy(file, to.resolve(player.getUUID() + ".ch2.json"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
				} catch (java.io.IOException e) {
					throw new java.io.UncheckedIOException(e);
				}

				Voyage.enter(player, "continue");
			});
			this.context.waitTicks(10);
			this.loaded();
			this.context.waitTicks(30);
			StringBuilder faults = new StringBuilder();

			for (var quest : was.getAsJsonObject("quests").entrySet()) {
				String now = this.compute(s -> s.progress().quests.getOrDefault(quest.getKey(), ""));

				if (!now.equals(quest.getValue().getAsString())) {
					faults.append(' ').append(quest.getKey()).append(": ").append(quest.getValue().getAsString()).append(" -> ").append(now);
				}
			}

			for (var flag : was.getAsJsonArray("flags")) {
				if (!flag.getAsString().startsWith("w.") && !flag.getAsString().startsWith("tmp.") && !this.<Boolean>compute(s -> s.has(flag.getAsString()))) {
					faults.append(" lost ").append(flag.getAsString());
				}
			}

			faults.append(this.<String>compute(s -> {
				ServerPlayer player = s.player();
				boolean stuck = !s.filming() && com.phiro.sabercraft.voyage.Stands.stuck(s);
				double floor = s.ways(s.place()).floor(s.pos().x, s.pos().y + 0.3, s.pos().z, 1.6);
				// (On a lift, in the basket and in the boat one stands on what moves, not on the land.)
				boolean stands = player.onGround() || player.isPassenger() || com.phiro.sabercraft.voyage.Vehicles.riding(s)
						|| com.phiro.sabercraft.voyage.vehicle.Craft.onLift(s);
				return (stuck ? " stuck" : "") + (Double.isNaN(floor) && !stands && !s.filming() && s.on(Where.PLANET) ? " no floor" : "");
			}));
			// (And behind the film, where one is running: does one stand well there?)
			if (this.<Boolean>compute(VoyageSession::filming)) {
				this.skip();
				this.context.waitTicks(30);
				faults.append(this.<String>compute(s -> {
					return !s.filming() && com.phiro.sabercraft.voyage.Stands.stuck(s) ? " stuck after the film" : "";
				}));
			}

			SaberCraft.LOGGER.info("PLAY save {}: {} {}{}", name, this.<String>compute(s -> s.pos() + (s.filming() ? " film" : "")), was.getAsJsonObject("quests"), faults.isEmpty() ? "" : " WRONG" + faults);

			if (!faults.isEmpty()) {
				wrong.add(name + faults);
				this.picture("save_" + name.replace(".json", ""));
			}
		}

		if (!wrong.isEmpty()) {
			throw new AssertionError(files.size() + " saves, wrong: " + String.join("; ", wrong));
		}
	}

	/** Every stage by itself, a few in each tick of the game. */
	private void stages(String[] words) {
		String which = words.length > 1 ? words[1] : "all";
		boolean every = words.length < 3 || words[2].equals("all");
		boolean mixed = words.length > 2 && words[2].equals("mixed");
		int ticks = (int) number(words, 3, 160.0);
		boolean fresh = words.length < 5 || !words[4].equals("once");
		com.phiro.sabercraft.voyage.StageRun.Book book = new com.phiro.sabercraft.voyage.StageRun.Book();
		List<String> all = com.phiro.sabercraft.voyage.StageRun.stages(which);
		book.who = all.size() == 1;

		for (int course = 0; course < com.phiro.sabercraft.voyage.StageRun.variants(); course++) {
			if (!every && !mixed && course != Integer.parseInt(words[2])) {
				continue;
			}

			int now = course;

			for (String stage : all) {
				if (mixed && all.indexOf(stage) % com.phiro.sabercraft.voyage.StageRun.variants() != course) {
					continue;
				}

				this.host.runOnServer(server -> com.phiro.sabercraft.voyage.StageRun.run(server.getPlayerList().getPlayers().getFirst(), stage, now, ticks, fresh, book));
				this.context.waitTick();
			}

			SaberCraft.LOGGER.info("PLAY stages {} course {}: {}", which, now, book.tell());
			write(book);
		}

		// The films that no stage shows by itself.
		List<String> films = com.phiro.sabercraft.voyage.StageRun.films(book, which);

		for (int i = 0; i < films.size() && fresh; i++) {
			String film = films.get(i);
			int course = i % com.phiro.sabercraft.voyage.StageRun.variants();
			this.host.runOnServer(server -> com.phiro.sabercraft.voyage.StageRun.film(server.getPlayerList().getPlayers().getFirst(), film, course, book));
			this.context.waitTick();
		}

		SaberCraft.LOGGER.info("PLAY stages {} and {} films: {}", which, films.size(), book.tell());

		this.host.runOnServer(server -> com.phiro.sabercraft.voyage.StageRun.over(server.getPlayerList().getPlayers().getFirst()));
		this.context.waitTicks(10);
		VoyageAudit.begin();
		write(book);
		book.lines().forEach(line -> SaberCraft.LOGGER.warn("AUDIT {}", line));
		SaberCraft.LOGGER.info("PLAY stages {}: {}", which, book.tell());

		if (!book.lines().isEmpty()) {
			throw new AssertionError(book.tell() + ", the first: " + book.lines().getFirst());
		}
	}

	/** What was found so far, in the folder of the game ({@code stages/}). */
	private static void write(com.phiro.sabercraft.voyage.StageRun.Book book) {
		try {
			book.write(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("stages"));
		} catch (java.io.IOException error) {
			throw new AssertionError(error);
		}
	}

	private void enter(String stage, String extra) {
		if (this.context.computeOnClient(client -> FilmPlayer.running() && FilmPlayer.skipsForTest())) {
			this.skip();
		}

		// (Whatever the last script left open.)
		this.context.runOnClient(client -> {
			if (client.gui.screen() != null) {
				client.gui.setScreen(null);
			}
		});
		this.host.runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			VoyageProgress progress = new VoyageProgress();
			progress.started = true;
			progress.difficulty = this.difficulty;

			for (String flag : extra.split(",")) {
				int is = flag.indexOf('=');

				if (flag.equals("skills")) {
					// (Everything learnt so far, its hints read long ago.)
					for (String skill : List.of("skill.echo", "skill.push", "skill.pull", "skill.leap", "skill.lamplight")) {
						progress.flags.add(skill);
						progress.flags.add("hinted." + skill);
					}
				} else if (flag.startsWith("done:")) {
					// (A side quest that is over.)
					progress.quests.put(flag.substring(5), "done");
				} else if (is > 0) {
					progress.counts.put(flag.substring(0, is), Integer.parseInt(flag.substring(is + 1)));
				} else if (!flag.isBlank()) {
					progress.flags.add(flag);
				}
			}

			int dot = stage.indexOf('.');
			Quest quest = dot < 0 ? null : Quests.get(stage.substring(0, dot));

			if (quest != null && quest.main() && quest.number > 1) {
				progress.flags.add("falcon.landed");
			}

			for (Quest before : Quests.main()) {
				if (quest == null || quest.main() && before.number < quest.number) {
					progress.quests.put(before.id, "done");
				}
			}

			// (Also the ones that are not written yet.)
			for (int i = 1; quest == null && i <= 10; i++) {
				progress.quests.put("m" + i, "done");
			}

			if (quest != null) {
				if (quest.get(stage.substring(dot + 1)) == null) {
					throw new IllegalArgumentException("no stage " + stage);
				}

				progress.quests.put(quest.id, stage.substring(dot + 1));
				progress.tracked = quest.id;
				progress.latest = quest.id;
			}

			player.removeAllEffects();
			Voyage.enterForTest(player, progress);
		});
		this.context.waitTicks(10);
		this.loaded();
	}

	/** Waits until the world round the player is there and drawn. */
	private void loaded() {
		Sparse.full(true);
		this.waitsForWorld();
		Sparse.full(false);
	}

	private void waitsForWorld() {
		this.context.waitTicks(4);

		for (int i = 0; i < 80; i++) {
			this.context.waitTicks(3);
			boolean there = this.context.computeOnClient(client -> {
				int cx = client.player.chunkPosition().x();
				int cz = client.player.chunkPosition().z();
				int d = Math.min(5, client.options.getEffectiveRenderDistance() - 1);

				for (int x = -d; x <= d; x++) {
					for (int z = -d; z <= d; z++) {
						if (client.level.getChunk(cx + x, cz + z, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false) == null) {
							return false;
						}
					}
				}

				return client.levelRenderer.hasRenderedAllSections();
			});

			if (there) {
				return;
			}
		}
	}

	// --- The player ------------------------------------------------------------------------------------------

	/** ride speeder|boat|off|call|fog|where, ride race x z x z ... [with rivals], ride chase x z x z ... */
	/** Drives a boat into something that floats and tells what came of it. */
	private void into(String[] words) {
		double yaw = Math.toRadians(Double.parseDouble(words[3]));
		double far = Double.parseDouble(words[4]);
		int ticks = Integer.parseInt(words[5]);
		double beside = number(words, 6, 0.0);
		boolean fast = words.length > 7 && words[7].equals("fast");
		net.minecraft.world.phys.Vec3 at = this.compute(s -> s.actor(words[2]).pos());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		double x = at.x - fx * far - fz * beside;
		double z = at.z - fz * far + fx * beside;
		this.server(s -> s.tp(new com.phiro.sabercraft.voyage.Where(com.phiro.sabercraft.voyage.Where.PLANET, new net.minecraft.world.phys.Vec3(x, s.pos().y, z), (float) Math.toDegrees(yaw))));
		this.context.waitTicks(8);
		this.hold("w", true);

		if (fast) {
			this.hold("ctrl", true);
		}

		double nearest = 99.0;
		double most = 0.0;
		double pushed = 0.0;
		double hit = 0.0;
		double through = -99.0;
		StringBuilder way = new StringBuilder();

		for (int i = 0; i < ticks; i++) {
			this.context.waitTick();
			net.minecraft.world.phys.Vec3 now = this.compute(s -> s.actor(words[2]).pos());
			double[] b = this.context.computeOnClient(client -> {
				var body = com.phiro.sabercraft.client.voyage.vehicle.RideClient.body();
				var corner = net.minecraft.world.phys.Vec3.atLowerCornerOf(com.phiro.sabercraft.client.voyage.ActorScene.origin());
				return new double[] {body.x - corner.x, body.z - corner.z, body.speed(), body.hit, body.yaw};
			});
			double a = Math.toRadians(b[4]);
			// (From the boat's middle line to the other's middle.)
			double t = Math.clamp((now.x - b[0]) * -Math.sin(a) + (now.z - b[1]) * Math.cos(a), -1.9, 1.9);
			double off = Math.hypot(now.x - b[0] + Math.sin(a) * t, now.z - b[1] - Math.cos(a) * t);

			if (words.length > 8 && words[8].equals("after")) {
				// (It goes on meanwhile: steered towards it, as far as it can still be aimed.)
				double wish = Math.toDegrees(Math.atan2(-(now.x - b[0]), now.z - b[1]));
				double turn = net.minecraft.util.Mth.wrapDegrees(wish - b[4]);
				boolean aims = Math.hypot(now.x - b[0], now.z - b[1]) > 4.5;
				this.hold("d", aims && turn > 4.0);
				this.hold("a", aims && turn < -4.0);
			}

			nearest = Math.min(nearest, off);
			most = Math.max(most, b[2]);
			hit = Math.max(hit, b[3]);
			pushed = Math.max(pushed, now.distanceTo(at));
			through = Math.max(through, (b[0] - now.x) * fx + (b[1] - now.z) * fz);

			if (i % 10 == 0) {
				way.append(String.format(java.util.Locale.ROOT, " %.1f/%.2f", off, b[2]));
			}
		}

		this.hold("w", false);
		this.hold("a", false);
		this.hold("d", false);

		if (fast) {
			this.hold("ctrl", false);
		}

		SaberCraft.LOGGER.info("PLAY into {}: nearest {}, fastest {}, hardest knock {}, pushed {}, got past by {}; off/speed{}", words[2], String.format(java.util.Locale.ROOT, "%.2f", nearest), String.format(java.util.Locale.ROOT, "%.2f", most),
				String.format(java.util.Locale.ROOT, "%.3f", hit), String.format(java.util.Locale.ROOT, "%.2f", pushed), String.format(java.util.Locale.ROOT, "%.1f", through), way);

		if (nearest < 1.35) {
			throw new AssertionError("the boat went through " + words[2] + ": " + nearest);
		}
	}

	private void ride(String[] words) {
		String what = words.length > 1 ? words[1] : "";

		switch (what) {
			case "speeder" -> this.server(s -> com.phiro.sabercraft.voyage.Vehicles.speeder(s, false));
			case "boat" -> this.server(s -> com.phiro.sabercraft.voyage.Vehicles.boat(s));
			case "off" -> this.server(s -> com.phiro.sabercraft.voyage.Vehicles.off(s));
			case "call" -> this.server(s -> SaberCraft.LOGGER.info("PLAY called: {}", com.phiro.sabercraft.voyage.Vehicles.call(s)));
			case "stop" -> this.server(s -> com.phiro.sabercraft.voyage.Vehicles.stopGame(s));
			case "where" -> {
				String text = this.context.computeOnClient(client -> {
				var b = com.phiro.sabercraft.client.voyage.vehicle.RideClient.body();
				return b == null ? "none" : String.format("speed %.2f at %.1f %.1f %.1f over %.2f yaw %.0f pitch %.0f roll %.0f flying %s, player off by %.2f", b.speed(), b.x, b.y, b.z, b.y - b.ground, b.yaw,
						b.pitch, b.roll, b.flying, client.player.position().distanceTo(b.pos()));
				});
				SaberCraft.LOGGER.info("PLAY ride " + text);
			}
			// ride into s1.buoy 90 8 200 3 [w]: from eight blocks off, so that it lies in that direction (yaw), 3 blocks beside the middle, at full throttle for
			// 200 ticks; tells how near it came, how fast it was, how far the other was pushed; ride into ... near<=x and so on: see the log.
			case "into" -> this.into(words);
			case "race", "chase" -> {
				java.util.List<String> rivals = new java.util.ArrayList<>();
				double[] xz = new double[words.length - 2];
				int n = 0;

				for (int i = 2; i < words.length; i++) {
					if (Character.isLetter(words[i].charAt(0))) {
						rivals.add(words[i]);
					} else {
						xz[n++] = Double.parseDouble(words[i]);
					}
				}

				double[] way = java.util.Arrays.copyOf(xz, n);
				this.server(s -> {
					var course = com.phiro.sabercraft.voyage.vehicle.Course.through("test", way);

					if (what.equals("race")) {
						com.phiro.sabercraft.voyage.Vehicles.race(s, course, rivals, result -> SaberCraft.LOGGER.info("PLAY race over: {}", result));
					} else {
						var actor = s.cast("test.runner", rivals.isEmpty() ? "dax" : rivals.getFirst(), new com.phiro.sabercraft.voyage.Where(com.phiro.sabercraft.voyage.Where.PLANET, course.at(4.0), course.yaw(4.0)));
						com.phiro.sabercraft.voyage.Vehicles.speeder(s, new com.phiro.sabercraft.voyage.Where(com.phiro.sabercraft.voyage.Where.PLANET, course.at(0.0).add(0.0, 0.6, 0.0), course.yaw(0.5)), false);
						com.phiro.sabercraft.voyage.Vehicles.chase(s, actor, course, () -> SaberCraft.LOGGER.info("PLAY chase over")).throwing(70);
					}
				});
			}
			// ride lap a 2 kesh twin: one race on a course with so many rounds, driven by itself; tells everybody's times.
			// ride start b 1 kesh twin: the same, but nobody drives.
			case "lap", "start" -> {
				java.util.List<String> rivals = java.util.List.of(words).subList(4, words.length);
				this.server(s -> com.phiro.sabercraft.voyage.Vehicles.race(s, com.phiro.sabercraft.voyage.vehicle.Course.of(words[2]).laps(Integer.parseInt(words[3])), rivals,
						result -> SaberCraft.LOGGER.info("PLAY race over: {}", result)));

				if (words[1].equals("lap")) {
					this.drive(com.phiro.sabercraft.voyage.vehicle.Course.of(words[2]).laps(Integer.parseInt(words[3])), 1.0, 200);
				}
			}
			// ride state: what the client shows of a race;  ride state word...: fails unless all of these words are in it.
			case "state" -> {
				String now = this.context.computeOnClient(client -> com.phiro.sabercraft.client.voyage.vehicle.RideGame.tellForTest());
				SaberCraft.LOGGER.info("PLAY race: {} | {}", now, this.<String>compute(s -> com.phiro.sabercraft.voyage.Vehicles.race(s) == null ? "none" : com.phiro.sabercraft.voyage.Vehicles.race(s).tell()));

				for (int i = 2; i < words.length; i++) {
					if (!List.of(now.split(" ")).contains(words[i])) {
						throw new AssertionError("the race is: " + now);
					}
				}
			}
			// ride until on 20: waits until that word is in it (tour, intro, count, on, over, none...).
			case "until" -> {
				for (int i = 0; !List.of(this.context.<String, RuntimeException>computeOnClient(client -> com.phiro.sabercraft.client.voyage.vehicle.RideGame.tellForTest()).split(" ")).contains(words[2]); i++) {
					if (i > number(words, 3, 10) * 20.0) {
						throw new AssertionError("the race is: " + this.context.computeOnClient(client -> com.phiro.sabercraft.client.voyage.vehicle.RideGame.tellForTest()));
					}

					this.context.waitTick();
				}
			}
			// ride pictures name 3: one every so many seconds while a hand steers (name off: none).
			case "pictures" -> {
				this.album = words[2].equals("off") ? "" : words[2];
				this.every = (int) (number(words, 3, 3.0) * 20.0);
				this.taken = 0;
			}
			// ride hand 60 [boost|calm [until]]: steers with the real keys and only by what a player sees and as late as a player does; tells how it went.
			case "hand" -> this.hand((int) (number(words, 2, 60) * 20.0), words.length > 3 && words[3].equals("boost"), words.length > 4 ? words[4] : "");
			// ride drive a 2 [skill [seconds]]: drives a race that is on (or just along the course) to its end;  ride drive on 1 ...: whichever race is on.
			case "drive" -> this.drive(words[2].equals("on") ? this.compute(s -> com.phiro.sabercraft.voyage.Vehicles.race(s).course()) : com.phiro.sabercraft.voyage.vehicle.Course.of(words[2]).laps((int) number(words, 3, 1)), number(words, 4, 1.0), number(words, 5, 200));
			// ride trail 0.7 60 x z x z ...: along these points at that share of the speed one can go, for so many seconds at most.
			case "trail" -> this.drive(com.phiro.sabercraft.voyage.vehicle.Course.through("trail", java.util.Arrays.stream(words, 4, words.length).mapToDouble(Double::parseDouble).toArray()), number(words, 2, 0.7),
					number(words, 3, 60));
			// ride log 5: where it is and how fast, without a hand on it, for so many seconds.
			case "log" -> {
				for (int i = 0; i < number(words, 2, 5) * 20.0; i++) {
					String here = this.context.computeOnClient(client -> {
						var b = com.phiro.sabercraft.client.voyage.vehicle.RideClient.body();
						Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
						return b == null ? "none" : String.format(java.util.Locale.ROOT, "%.2f %.2f %.2f yaw %.0f speed %.3f hit %.2f land %b", b.x - corner.x, b.y - corner.y, b.z - corner.z, b.yaw, b.speed(), b.hit,
								client.level.hasChunksAt((int) b.x - 6, (int) b.z - 6, (int) b.x + 6, (int) b.z + 6));
					});

					if (i % 4 == 0) {
						SaberCraft.LOGGER.info("PLAY rides: {} at {}", here, this.compute(s -> s.pos().toString()));
					}

					this.context.waitTick();
				}
			}
			// Steers by itself along the points of the last course for so many seconds (as a player would, with the keys).
			case "along" -> this.along(words);
			case "hold" -> this.holds(words);
			// ride follow 150: the same along the third mission's chase, from where the player is.
			case "follow" -> {
				String points = this.<String>compute(s -> {
					var course = com.phiro.sabercraft.voyage.quest.m3.ChaseCourse.get();
					StringBuilder text = new StringBuilder("ride follow " + words[2]);

					for (double at = course.follow(s.pos(), 0.0) + 1.0; at < course.length(); at += 1.0) {
						Vec3 point = course.at(at);
						text.append(String.format(Locale.ROOT, " %.1f %.1f", point.x, point.z));
					}

					Vec3 end = course.at(course.length());
					return text.append(String.format(Locale.ROOT, " %.1f %.1f", end.x, end.z)).toString();
				});
				this.along(points.split(" "));
			}
			default -> throw new IllegalArgumentException("no such ride");
		}
	}

	private static double height(String word, double x, double z) {
		return word.equals("~") ? OsmaraMap.get().surface((int) Math.floor(x), (int) Math.floor(z)) + 1.0 : Double.parseDouble(word);
	}

	private void craft(String[] words) {
		switch (words[1]) {
			case "land" -> this.server(s -> com.phiro.sabercraft.voyage.Skies.land(s, s.actor(words[2]), s.actor(words[2]).where(), () -> SaberCraft.LOGGER.info("PLAY landed")));
			case "leave" -> this.server(s -> com.phiro.sabercraft.voyage.Skies.leave(s, s.actor(words[2]), Float.NaN, () -> SaberCraft.LOGGER.info("PLAY left")));
			case "state" -> this.server(s -> s.actor(words[2]).state = Integer.parseInt(words[3]));
			case "track" -> this.server(s -> {
				var actor = s.actor(words[2]);
				var track = com.phiro.sabercraft.voyage.Track.from(actor.x, actor.y, actor.z).level();

				for (int i = 3; i + 3 < words.length; i += 4) {
					track.to(Integer.parseInt(words[i]), Double.parseDouble(words[i + 1]), Double.parseDouble(words[i + 2]), Double.parseDouble(words[i + 3]));
				}

				actor.ride(track, () -> SaberCraft.LOGGER.info("PLAY track done"));
			});
			case "list" -> this.server(s -> {
				for (var a : s.actors()) {
					SaberCraft.LOGGER.info("PLAY actor {} {} at {} state {}", a.key, a.look, a.pos(), a.state);
				}
			});
			default -> this.server(s -> {
				double x = Double.parseDouble(words[3]);
				double z = Double.parseDouble(words[5]);
				s.cast(words[1], words[2], Where.map(x, height(words[4], x, z), z, Float.parseFloat(words[6]))).state = (int) number(words, 7, 0);
			});
		}
	}

	/** From where round a thing it can be used, and what answers instead from elsewhere: every place somebody fits, looking straight at it. */
	private void round(String key) {
		Vec3 thing = this.compute(s -> s.world(s.spot(key).at));
		List<Vec3> free = this.compute(s -> {
			List<Vec3> found = new ArrayList<>();
			var player = s.player();
			double base = s.world(s.pos()).y;

			for (double x = -4.0; x <= 4.0; x += 0.25) {
				for (double z = -4.0; z <= 4.0; z += 0.25) {
					for (double y : new double[] {0.0, 0.5, 1.0}) {
						Vec3 feet = new Vec3(thing.x + x, base + y, thing.z + z);
						var box = player.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(feet);

						if (s.level().noCollision(player, box.deflate(0.02)) && !s.level().noCollision(player, box.move(0.0, -0.55, 0.0))) {
							found.add(feet);
							break;
						}
					}
				}
			}

			return found;
		});
		Map<String, Integer> answers = new java.util.TreeMap<>();
		StringBuilder map = new StringBuilder();
		this.context.runOnClient(client -> {
			Map<String, Character> signs = new HashMap<>();
			Map<String, String> at = new HashMap<>();

			for (Vec3 feet : free) {
				Vec3 eye = feet.add(0.0, 1.62, 0.0);
				var target = com.phiro.sabercraft.client.voyage.VoyageInput.find(client, eye, thing.subtract(eye).normalize());
				String told = target == null ? "nothing" : target.thing() != null ? target.thing().id() : target.actor().key();
				answers.merge(told, 1, Integer::sum);
				char sign = told.equals(key) ? '#' : target == null ? '.' : signs.computeIfAbsent(told, t -> (char) ('a' + signs.size()));
				at.put(Math.round((feet.x - thing.x) * 4) + " " + Math.round((feet.z - thing.z) * 4), String.valueOf(sign));
			}

			for (int z = -16; z <= 16; z++) {
				map.append('\n');

				for (int x = -16; x <= 16; x++) {
					map.append(x == 0 && z == 0 ? "X" : at.getOrDefault(x + " " + z, " "));
				}
			}

			map.append("\n").append(signs);
		});
		SaberCraft.LOGGER.info("PLAY round {}: {}{}", key, answers, map);
	}

	/**
	 * Three lifts in the open air that go up and down at different speeds, and the player dropped onto them from low and high, onto the middle, an edge and a
	 * corner, at any moment of their way: every time one has to land on it.
	 */
	private void drops(int count) {
		double[][] lifts = {{-7.0, 4.6, 62}, {0.0, 3.6, 24}, {7.0, 11.0, 70}};
		double[] heights = {2.2, 3.0, 4.0, 7.0, 13.0, 24.0};
		double[][] places = {{0.7, 0.4}, {1.6, 0.0}, {-1.7, 1.7}, {0.0, 2.05}, {-2.1, -0.5}, {1.2, -1.5}};
		Vec3 middle = this.compute(s -> s.pos());
		double y = middle.y + 30.0;

		for (int i = 0; i < lifts.length; i++) {
			double[] lift = lifts[i];
			String key = "drop." + i;
			this.server(s -> this.shuttles(s, s.cast(key, "lift", Where.map(middle.x + lift[0], y, middle.z, 0.0F)), y, lift[1], (int) lift[2]));
		}

		this.pause(10);
		List<String> through = new ArrayList<>();
		int landed = 0;

		for (int i = 0; i < count; i++) {
			String key = "drop." + i % 3;
			double high = heights[(i / 3) % 6];
			double[] place = places[(i / 3 + i / 18) % 6];
			this.server(s -> {
				com.phiro.sabercraft.voyage.Actor lift = s.actor(key);
				s.tp(new Where(Where.PLANET, new Vec3(lift.x + place[0], lift.y + high, lift.z + place[1]), 0.0F));
				s.player().resetFallDistance();
				s.player().setHealth(s.player().getMaxHealth());
			});
			this.pause(3 + i % 7);
			String told = "";
			double most = 0.0;
			double stood = 0.0;

			for (int t = 0; t < 70 && told.isEmpty(); t++) {
				this.pause(1);
				double[] now = this.context.computeOnClient(client -> {
					com.phiro.sabercraft.client.voyage.ActorView lift = com.phiro.sabercraft.client.voyage.ActorScene.actor(key);
					double feet = client.player.getY() - com.phiro.sabercraft.client.voyage.ActorScene.origin().getY();
					return new double[] {lift == null ? 0.0 : feet - lift.y, client.player.onGround() ? 1.0 : 0.0, client.player.getDeltaMovement().y};
				});
				most = Math.min(most, now[2]);

				// (On its floor or on a rail.)
				if (now[1] > 0.5 && (Math.abs(now[0]) < 0.3 || Math.abs(now[0] - 1.1) < 0.3 || Math.abs(now[0] - 2.9) < 0.3)) {
					told = "landed";
					stood = now[0];
				} else if (now[0] < -0.9) {
					told = "through";
				}
			}

			if (told.equals("landed")) {
				// (And stays on it.)
				this.pause(12);
				double feet = this.context.computeOnClient(client -> client.player.getY() - com.phiro.sabercraft.client.voyage.ActorScene.origin().getY() - com.phiro.sabercraft.client.voyage.ActorScene.actor(key).y);
				told = Math.abs(feet - stood) < 0.6 ? "landed" : "through later";
			}

			if (told.equals("landed")) {
				landed++;
			} else {
				through.add(String.format(Locale.ROOT, "%s from %.1f at %.1f %.1f, %.2f a tick: %s", key, high, place[0], place[1], -most, told.isEmpty() ? "nowhere" : told));
			}
		}

		SaberCraft.LOGGER.info("PLAY drops: {} of {} landed; {}", landed, count, through);

		for (int i = 0; i < lifts.length; i++) {
			String key = "drop." + i;
			this.server(s -> s.dismiss(key));
		}

		if (!through.isEmpty()) {
			throw new AssertionError(through.size() + " of " + count + " times one fell through a lift: " + String.join("; ", through));
		}
	}

	private void shuttles(com.phiro.sabercraft.voyage.VoyageSession s, com.phiro.sabercraft.voyage.Actor lift, double from, double by, int ticks) {
		lift.attentive = false;
		lift.safe = true;
		lift.ride(com.phiro.sabercraft.voyage.Track.from(lift.x, lift.y, lift.z).rest(6).to(ticks, lift.x, lift.y > from + 0.1 ? from : from + by, lift.z), () -> {
			if (s.actor(lift.key) == lift) {
				this.shuttles(s, lift, from, by, ticks);
			}
		});
	}

	/** Adds a mark to the running game's map (areas that are not built yet). */
	@SuppressWarnings("unchecked")
	private void mark(String[] words) {
		double x = Double.parseDouble(words[2]);
		double z = Double.parseDouble(words[4]);

		try {
			var names = OsmaraMap.class.getDeclaredMethod("names");
			names.setAccessible(true);
			Object known = names.invoke(OsmaraMap.get());
			var marks = known.getClass().getDeclaredField("marks");
			marks.setAccessible(true);
			((java.util.Map<String, OsmaraMap.Mark>) marks.get(known)).put(words[1], new OsmaraMap.Mark(words[1], x, height(words[3], x, z), z, Float.parseFloat(words[5])));
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	/** Drives along a course as somebody would who knows it: looks ahead, boosts where it is straight. skill 1: well, less: brakes more. */
	private void drive(com.phiro.sabercraft.voyage.vehicle.Course course, double skill, double seconds) {
		double[] along = {0.0};
		boolean[] rode = {false};

		for (int i = 0; i < seconds * 20.0; i++) {
			String state = this.compute(s -> !com.phiro.sabercraft.voyage.Vehicles.playing(s) ? "over" : com.phiro.sabercraft.voyage.Vehicles.race(s) == null ? "" : com.phiro.sabercraft.voyage.Vehicles.race(s).tell());

			boolean trail = course.name.equals("trail");

			if (!trail && state.equals("over") && (rode[0] || i > 160) || trail && along[0] > course.length() - 3.0) {
				break;
			}

			rode[0] |= !state.equals("over");

			// (The story took it over: they have got there.)
			if (trail && along[0] > course.length() * 0.8 && this.context.computeOnClient(client -> com.phiro.sabercraft.client.voyage.vehicle.RideClient.body() == null)) {
				break;
			}

			// (Before it is green nobody drives; whoever is shown the course says that they are ready.)
			if (this.context.computeOnClient(client -> com.phiro.sabercraft.client.voyage.vehicle.RideGame.waitsForTest())) {
				this.context.waitTick();
				continue;
			}

			double[] told = {trail ? -1.0 : this.compute(s -> com.phiro.sabercraft.voyage.Vehicles.race(s) == null ? -1.0 : com.phiro.sabercraft.voyage.Vehicles.race(s).along())};
			this.context.runOnClient(client -> {
				var b = com.phiro.sabercraft.client.voyage.vehicle.RideClient.body();

				if (b == null) {
					return;
				}

				Vec3 here = b.pos().subtract(Vec3.atLowerCornerOf(ActorScene.origin()));
				// (The race knows it best: whoever missed a gate has been put back.)
				along[0] = course.follow(here, told[0] < 0.0 ? along[0] : told[0]);
				Vec3 aim = course.at(Math.min(course.length(), along[0] + 2.5 + b.speed() * 5.0));
				float off = net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-(aim.x - here.x), aim.z - here.z)) - b.yaw);
				double bend = course.bend(along[0]);
				double top = net.minecraft.util.Mth.clamp(1.9 - bend / 60.0, 0.55, 2.0) * skill;
				// (Off the road one turns round first, before one drives into what is there.)
				boolean go = b.speed() < top && !(trail && Math.abs(off) > 65.0F);
				boolean boost = bend < 26.0 * skill && Math.abs(off) < 14.0 && b.speed() < top;
				com.phiro.sabercraft.client.voyage.vehicle.RideClient.drive = new net.minecraft.world.entity.player.Input(go, b.speed() > top + 0.3, off < -3.0F, off > 3.0F, false, false, boost);
			});

			if (trail && i % 40 == 0) {
				SaberCraft.LOGGER.info("PLAY drives: {} at {}", this.context.computeOnClient(client -> String.format(java.util.Locale.ROOT, "%.0f of %d, heading %.0f, %.2f fast,", along[0], course.length(), com.phiro.sabercraft.client.voyage.vehicle.RideClient.body() == null ? 0.0F : com.phiro.sabercraft.client.voyage.vehicle.RideClient.body().yaw, com.phiro.sabercraft.client.voyage.vehicle.RideClient.body() == null ? 0.0 : com.phiro.sabercraft.client.voyage.vehicle.RideClient.body().speed())), this.compute(s -> s.pos().toString()));
			} else if (i % 200 == 0) {
				SaberCraft.LOGGER.info("PLAY drives: {}", state);
			}

			this.context.waitTick();
		}

		this.context.runOnClient(client -> com.phiro.sabercraft.client.voyage.vehicle.RideClient.drive = null);
	}

	/** ride hold @key|x/z seconds near fastest [cond]: steers after someone (or to a point, until it is there) and stays that near, never faster than that, until the condition holds. */
	private void hand(int ticks, boolean boosts, String until) {
		var course = this.compute(s -> com.phiro.sabercraft.voyage.Vehicles.race(s) == null ? null : com.phiro.sabercraft.voyage.Vehicles.race(s).course());

		if (course == null) {
			throw new AssertionError("no race");
		}

		// What the eyes saw a moment ago: how far off the nose is, how sharp it gets, how fast it goes.
		java.util.ArrayDeque<double[]> seen = new java.util.ArrayDeque<>();
		boolean[] down = new boolean[5];
		String[] keys = {"w", "s", "a", "d", "ctrl"};
		int off = 0;
		int hits = 0;
		int missed = 0;
		int rode = 0;
		double widest = 0.0;
		double way = 0.0;

		String others = "";

		for (int i = 0; i < ticks; i++) {
			if (i % 10 == 5) {
				String told = this.<String>compute(s -> com.phiro.sabercraft.voyage.Vehicles.race(s) == null ? "" : com.phiro.sabercraft.voyage.Vehicles.race(s).tell());
				others = told.isEmpty() ? others : told;
			}

			if (i % 10 == 9 && (!until.isEmpty() && this.test(until) || !this.<Boolean>compute(com.phiro.sabercraft.voyage.Vehicles::playing))) {
				break;
			}

			double[] now = this.context.computeOnClient(client -> {
				var b = com.phiro.sabercraft.client.voyage.vehicle.RideClient.body();
				double along = com.phiro.sabercraft.client.voyage.vehicle.RideGame.alongForTest();

				// (Behind the line it only rolls out.)
				if (b == null || along < 0.0 || along > course.length() - 0.6) {
					return new double[0];
				}

				Vec3 here = b.pos().subtract(Vec3.atLowerCornerOf(ActorScene.origin()));
				Vec3 aim = course.at(Math.min(course.length(), along + 4.0 + b.speed() * 5.0));
				double turn = net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-(aim.x - here.x), aim.z - here.z)) - b.yaw);
				Vec3 line = course.at(along);
				double sharp = Math.max(Math.abs(course.turn(along + 3.0, along + 11.0)), Math.abs(course.turn(along + 9.0, along + 17.0)));
				return new double[] {turn, sharp, b.speed(), Math.hypot(here.x - line.x, here.z - line.z), b.hit, com.phiro.sabercraft.client.voyage.vehicle.RideGame.missesForTest()};
			});

			if (now.length > 0 && now[2] > 0.05) {
				rode++;
				way += now[2];
				widest = Math.max(widest, now[3]);
				off += now[3] > 5.4 ? 1 : 0;
				hits += now[4] > 0.22 ? 1 : 0;
				missed = (int) now[5];
			}

			if (!this.album.isEmpty() && i % this.every == this.every / 2) {
				this.picture(TestScreenshotOptions.of(String.format(Locale.ROOT, "%s_%02d", this.album, this.taken++)).withSize(this.frame[0], this.frame[1]));
			}

			seen.add(now);
			double[] then = seen.size() > 5 ? seen.poll() : new double[0];
			boolean[] want = new boolean[5];

			if (then.length > 0) {
				double top = then[1] > 40.0 ? 0.85 : then[1] > 28.0 ? 1.05 : 2.0;
				want[0] = then[2] < top;
				want[1] = then[2] > top + 0.25;
				want[2] = then[0] < (down[2] ? -2.0 : -5.0);
				want[3] = then[0] > (down[3] ? 2.0 : 5.0);
				want[4] = boosts && then[1] < 20.0 && Math.abs(then[0]) < 12.0;
			}

			for (int k = 0; k < keys.length; k++) {
				if (want[k] != down[k]) {
					down[k] = want[k];
					this.hold(keys[k], want[k]);
				}
			}

			this.context.waitTick();
		}

		for (int k = 0; k < keys.length; k++) {
			if (down[k]) {
				this.hold(keys[k], false);
			}
		}

		SaberCraft.LOGGER.info(String.format(Locale.ROOT, "PLAY hand: %s: %d ticks, %.0f blocks, %d of them off the road, at most %.1f from its middle, %d knocks, %d gates missed | %s", course.name, rode, way, off, widest, hits, missed, others));
	}

	private void holds(String[] words) {
		int ticks = (int) (Double.parseDouble(words[3]) * 20.0);
		double near = Double.parseDouble(words[4]);
		double fastest = Double.parseDouble(words[5]);

		for (int i = 0; i < ticks; i++) {
			if (words.length > 6 && i % 5 == 0 && this.compute(s -> Cond.of(words[6]).test(s))) {
				break;
			}

			if (i % 5 == 0 && !words[2].startsWith("@") && this.compute(s -> {
				String[] xz = words[2].split("/");
				return Math.hypot(s.pos().x - Double.parseDouble(xz[0]), s.pos().z - Double.parseDouble(xz[1])) < near;
			})) {
				// (There.)
				break;
			}

			Vec3 at = this.compute(s -> {
				if (words[2].startsWith("@")) {
					var actor = who(s, words[2].substring(1));
					return actor == null ? null : actor.pos();
				}

				String[] xz = words[2].split("/");
				return new Vec3(Double.parseDouble(xz[0]), 0.0, Double.parseDouble(xz[1]));
			});
			this.context.runOnClient(client -> {
				var b = com.phiro.sabercraft.client.voyage.vehicle.RideClient.body();

				if (b == null || at == null) {
					return;
				}

				Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
				double dx = at.x - (b.x - corner.x);
				double dz = at.z - (b.z - corner.z);
				double left = Math.hypot(dx, dz) - near;
				double want = left <= 0.0 ? 0.0 : Math.min(fastest, 0.04 + left * 0.035);
				float off = net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - b.yaw);
				boolean ahead = Math.abs(off) < 70.0F;
				com.phiro.sabercraft.client.voyage.vehicle.RideClient.drive = new net.minecraft.world.entity.player.Input(ahead && b.speed() < want, b.forward() > want + (left <= 0.0 ? 0.03 : 0.09), off < -5.0F, off > 5.0F, false, false, false);
			});
			this.context.waitTick();
		}

		this.context.runOnClient(client -> com.phiro.sabercraft.client.voyage.vehicle.RideClient.drive = null);
	}

	/** ride along seconds x z x z ...: steers from point to point with the keys. */
	private void along(String[] words) {
		int ticks = (int) (Double.parseDouble(words[2]) * 20.0);
		int[] at = {3};

		for (int i = 0; i < ticks && at[0] + 1 < words.length; i++) {
			// (A film has begun: that was it.)
			if (i % 10 == 9 && this.<Boolean>compute(VoyageSession::filming)) {
				break;
			}

			this.context.runOnClient(client -> {
				var b = com.phiro.sabercraft.client.voyage.vehicle.RideClient.body();

				if (b == null) {
					return;
				}

				Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
				double dx = Double.parseDouble(words[at[0]]) - (b.x - corner.x);
				double dz = Double.parseDouble(words[at[0] + 1]) - (b.z - corner.z);

				if (dx * dx + dz * dz < 36.0) {
					at[0] += 2;
				} else if (words[1].equals("follow")) {
					// (Thrown off the way: on at whatever point of it is nearest now.)
					for (int k = at[0] + 2; k + 1 < words.length && k < at[0] + 30; k += 2) {
						double x = Double.parseDouble(words[k]) - (b.x - corner.x);
						double z = Double.parseDouble(words[k + 1]) - (b.z - corner.z);

						if (x * x + z * z < dx * dx + dz * dz) {
							at[0] = k;
							dx = x;
							dz = z;
						}
					}
				}

				float off = net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - b.yaw);
				boolean fast = Math.abs(off) < 35.0F || b.speed() < 0.5;
				com.phiro.sabercraft.client.voyage.vehicle.RideClient.drive = new net.minecraft.world.entity.player.Input(fast, false, off < -4.0F, off > 4.0F, false, false, Math.abs(off) < 10.0F);
			});
			this.context.waitTick();
		}

		this.context.runOnClient(client -> com.phiro.sabercraft.client.voyage.vehicle.RideClient.drive = null);
	}

	private void stone(String[] words) {
		// (He does not stand by meanwhile: who only stands there is thrown back now and then.)
		for (int i = 0; i < 12 && !this.test(words[7]); i++) {
			this.command("at " + words[1] + " " + words[2] + " " + words[3]);
			this.command("look " + words[4] + " " + words[5] + " " + words[6]);
			this.pause(8);
			this.command("key b 3");

			for (int j = 0; j < 10 && !this.test(words[7]); j++) {
				this.pause(4);
			}

			if (!this.test(words[7])) {
				SaberCraft.LOGGER.info("PLAY missed the stone from {}", this.<String>compute(s -> s.pos() + ", looking " + s.player().getLookAngle() + ": " + VoyageBot.tally(s)));
			}
		}

		if (!this.test(words[7])) {
			throw new AssertionError("nothing rings: " + words[7]);
		}

		this.pause(70);
	}

	private void look(String[] words) {
		String at = words[1];

		if (at.equals("at") || at.matches("-?[0-9.]+") && words.length > 3) {
			// (Three numbers: a point of the map.)
			int from = at.equals("at") ? 2 : 1;
			Vec3 point = this.compute(s -> s.world(new Vec3(number(words, from, 0), number(words, from + 1, 0), number(words, from + 2, 0))));
			this.context.runOnClient(client -> face(client, point));
		} else if (at.matches("-?[0-9.]+")) {
			float yaw = (float) number(words, 1, 0);
			float pitch = (float) number(words, 2, 0);
			this.context.runOnClient(client -> {
				client.player.setYRot(yaw);
				client.player.setXRot(pitch);
			});
		} else {
			// (own.speeder: wherever it stands or drives just now.)
			Vec3 base = at.equals("own.speeder") ? this.compute(s -> s.world(new Vec3(s.count("speeder.x") / 10.0, s.count("speeder.y") / 10.0 + 0.8, s.count("speeder.z") / 10.0))) : this.point(at);
			Vec3 point = base.add(number(words, 2, 0), number(words, 3, 0), number(words, 4, 0));
			this.context.runOnClient(client -> face(client, point));
		}

		this.context.waitTicks(2);
	}

	/** Somebody by their name, else the nearest who looks so ({@code lifter}). */
	private static @Nullable Actor who(VoyageSession s, String key) {
		if (key.endsWith("*")) {
			// (Whoever or whatever is there of several: the first of them, as with "use".)
			return s.actors().stream().filter(x -> x.key.startsWith(key.substring(0, key.length() - 1))).findFirst().orElse(null);
		}

		com.phiro.sabercraft.voyage.Actor best = s.actor(key);

		if (best == null) {
			for (com.phiro.sabercraft.voyage.Actor actor : s.actors()) {
				if (actor.place.equals(s.place()) && (actor.look + ":").startsWith(key + ":") && (best == null || actor.distance(s.pos()) < best.distance(s.pos()))) {
					best = actor;
				}
			}
		}

		return best;
	}

	/** An actor's chest or a mark, in the world. */
	private Vec3 point(String at) {
		return this.compute(s -> {
			if (at.startsWith("@")) {
				var actor = who(s, at.substring(1));

				if (actor == null && s.spot(at.substring(1)) != null) {
					return s.world(s.spot(at.substring(1)).at);
				}

				if (actor == null) {
					throw new IllegalArgumentException("nobody named " + at);
				}

				// (Whoever sits on the floor or lies is that much lower.)
				double chest = switch (actor.pose) {
					case GROUND -> 0.36;
					case LIE -> 0.14;
					case KNEEL, CROUCH -> 0.52;
					default -> 0.7;
				};
				return s.world(actor.pos().add(0.0, actor.height * actor.scale * chest, 0.0));
			}

			return s.world(Where.of(at).at().add(0.0, 1.2, 0.0));
		});
	}

	private static boolean free(VoyageSession s, Vec3 on, Vec3 thing) {
		var player = s.player();
		Vec3 feet = s.world(on);
		var sight = s.level().clip(new net.minecraft.world.level.ClipContext(feet.add(0.0, 1.62, 0.0), s.world(thing).add(0.0, 0.1, 0.0), net.minecraft.world.level.ClipContext.Block.COLLIDER,
				net.minecraft.world.level.ClipContext.Fluid.NONE, player));
		return s.level().noCollision(player, player.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(feet).deflate(0.02))
				&& sight.getLocation().distanceTo(s.world(thing)) < 0.9;
	}

	private static void face(Minecraft client, Vec3 point) {
		Vec3 way = point.subtract(client.player.getEyePosition());
		client.player.setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
		client.player.setXRot((float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())));
	}

	/** Waits until that figure's height is between the two (a lift, say), then walks straight to x z. */
	private void step(String actor, double x, double z, double low, double high) {
		int tries = 0;
		StringBuilder waited = new StringBuilder();

		for (int i = 0; i < 2400; i++) {
			double y = this.compute(s -> s.actor(actor) == null ? Double.NaN : s.actor(actor).y);

			if (i % 6 == 0) {
				waited.append(this.<String>compute(s -> String.format(Locale.ROOT, " %.1f/%.2f(%.2f)", s.pos().z, s.pos().y, y)));
			}

			if (y >= low && y <= high) {
				try {
					this.go(Where.map(x, y, z, 0.0F), 6.0, 0.8);
					SaberCraft.LOGGER.info("PLAY hop: to {} after{}", this.<String>compute(s -> s.pos().toString()), waited);
					return;
				} catch (AssertionError e) {
					// (The machine stood still just then: the next time it comes by, as anybody would.)
					SaberCraft.LOGGER.info("PLAY hop: {}", e.getMessage());

					if (++tries > 3) {
						throw e;
					}
				}
			}

			this.context.waitTick();
		}

		throw new AssertionError(actor + " never came to " + low + ".." + high);
	}

	/** Walks there with the keys, along the way people find. */
	private void route(Vec3 to, double seconds) {
		List<Vec3> way = this.compute(s -> s.ways(s.place()).find(s.pos(), to, 90000));

		if (way == null) {
			throw new AssertionError("no way to " + to);
		}

		SaberCraft.LOGGER.info("PLAY route from {}: {}", this.compute(VoyageSession::pos), way);

		for (int leg = 0; leg < way.size(); leg++) {
			Vec3 next = way.get(leg);

			if (this.compute(s -> next.y > s.pos().y + 1.2 && next.subtract(s.pos()).horizontalDistance() < 0.8 && s.ways(s.place()).rung(next))) {
				// (Up to the floor one steps off to, where that lies a little higher than the last rung.)
				Vec3 off = leg + 1 < way.size() ? way.get(leg + 1) : next;
				this.ladder(next, off.y > next.y && off.y < next.y + 1.3 ? off.y : next.y);
				continue;
			}

			if (this.compute(s -> next.y < s.pos().y - 1.2 && next.subtract(s.pos()).horizontalDistance() < 0.8 && s.ways(s.place()).rung(next.add(0.0, 0.5, 0.0)))) {
				this.down(next);
				continue;
			}

			// (Who stands in that very place is walked round, as anybody would.)
			boolean taken = this.compute(s -> s.actors().stream().anyMatch(x -> !x.hidden && x.place.equals(s.place()) && x.pos().distanceTo(next) < 0.8));
			this.go(new Where(this.compute(VoyageSession::place), next, 0.0F), Math.min(seconds, 25.0), taken ? next == way.getLast() ? 1.0 : 1.45 : 0.3, true);
			Vec3 at = this.compute(VoyageSession::pos);

			if (at.distanceTo(next) > 2.2) {
				if (this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen)) {
					return;
				}

				throw new AssertionError("does not get on at " + at + " towards " + next + " on the way to " + to);
			}
		}

		Vec3 now = this.compute(VoyageSession::pos);

		// (Somebody on the way has begun to speak.)
		if (now.distanceTo(to) > 1.6 && !this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen)) {
			throw new AssertionError("walked to " + now + " instead of " + to);
		}
	}

	/** Goes to somebody (or to a thing to use) on foot, looks at them and presses the use key: all as a player does it. */
	private void meet(String key, double seconds) {
		// (A thing to use may lie on a prop that goes by the same name.)
		boolean person = this.compute(s -> s.spot(key) == null && who(s, key) != null);
		String saw = "no place to stand";

		// (Whoever walks meanwhile is gone after.)
		for (int go = 0; go < 6; go++) {
			List<Vec3> places = this.places(key);

			if (!places.isEmpty()) {
				saw = this.meet(key, person, places.get(go % places.size()), seconds);

				if (saw.isEmpty()) {
					return;
				}
			}

			this.context.waitTicks(10);
		}

		throw new AssertionError("points at " + saw + " at " + this.compute(VoyageSession::pos));
	}

	/** Where one can stand to speak to somebody (or to use something), the best place first. */
	private List<Vec3> places(String key) {
		return this.compute(s -> {
			com.phiro.sabercraft.voyage.Actor actor = s.spot(key) == null ? who(s, key) : null;

			if (actor == null && s.spot(key) == null) {
				throw new IllegalStateException("nobody and nothing by that name: " + key);
			}

			Vec3 thing = actor != null ? actor.pos().add(0.0, 1.2, 0.0) : s.spot(key).at;
			com.phiro.sabercraft.voyage.Ways ways = s.ways(s.place());
			List<Vec3> found = new ArrayList<>();
			int[] why = new int[4];

			for (double far : actor != null ? new double[] {2.0, 1.6, 2.6} : new double[] {1.6, 1.1, 2.2, 2.8}) {
				for (int turn : new int[] {0, 25, -25, 50, -50, 80, -80, 110, -110, 145, -145, 180}) {
					Vec3 at = new Where(s.place(), thing, (actor != null ? actor.yaw : Where.look(thing, s.pos())) + turn).step(0.0, 0.0, far).at();
					double floor = ways.floor(at.x, actor != null ? actor.y : thing.y, at.z, 2.0);
					Vec3 on = new Vec3(at.x, floor, at.z);

					if (Double.isNaN(floor)) {
						why[0]++;
					} else if (!free(s, on, thing)) {
						why[1]++;
					} else if (ways.find(s.pos(), on, 90000) == null) {
						why[2]++;
					} else if (s.actors().stream().anyMatch(x -> x != actor && !x.hidden && x.place.equals(s.place()) && x.pos().distanceTo(on) < 0.8)) {
						why[3]++;
					} else {
						found.add(on);
					}
				}
			}

			if (found.isEmpty()) {
				SaberCraft.LOGGER.info("PLAY no place before {} from {}: {} without a floor, {} without room or sight, {} without a way, {} taken", key, s.pos(), why[0], why[1], why[2], why[3]);
			}

			return found;
		});
	}

	/** Goes there and tries it; empty: it has worked, else what one points at. */
	private String meet(String key, boolean person, Vec3 place, double seconds) {
		this.route(place, seconds);

		if (this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen)) {
			// (They have begun by themselves.)
			return "";
		}

		if (person) {
			this.look(new String[] {"look", "@" + key});
		} else {
			Vec3 thing = this.compute(s -> s.world(s.spot(key).at));
			this.context.runOnClient(client -> face(client, thing));
		}

		this.context.waitTicks(6);
		String saw = this.context.computeOnClient(client -> {
			var target = com.phiro.sabercraft.client.voyage.VoyageInput.target(client, 1.0F);
			// (And where it is instead, for whoever has to find out why.)
			String known = com.phiro.sabercraft.client.voyage.VoyageInput.things().stream().filter(thing -> thing.id().equals(key)).findFirst()
					.map(thing -> String.format(Locale.ROOT, "%.1f away, reach %.1f", thing.at().distanceTo(client.player.getEyePosition()), thing.reach() + thing.radius())).orElse("not told to the client");
			return target == null ? String.format(Locale.ROOT, "nothing (yaw %.0f, pitch %.0f; it is %s)", client.player.getYRot(), client.player.getXRot(), known) : target.thing() != null ? target.thing().id() : target.actor() == null ? "?" : target.actor().key();
		});

		if (!saw.equals(this.compute(s -> person ? who(s, key).key : key))) {
			return saw;
		}

		int hold = person ? 0 : this.compute(s -> s.spot(key).hold);

		if (hold > 0) {
			this.context.getInput().holdMouse(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
			this.context.waitTicks(hold + 6);
			this.context.getInput().releaseMouse(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
		} else {
			this.context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
		}

		this.pause(5);

		if (person) {
			this.talking(100);
		}

		return "";
	}

	private void go(Where to, double seconds, double near) {
		this.go(to, seconds, near, false);
	}

	/** {@code round}: whoever bumps into something for a second takes a few steps to the side, then to the other. */
	private void go(Where to, double seconds, double near, boolean round) {
		int bumps = 0;
		int sides = 0;
		Vec3 goal = this.compute(s -> s.world(to.at()));
		StringBuilder way = new StringBuilder();
		this.context.getInput().holdKey(GLFW.GLFW_KEY_W);

		try {
			for (int i = 0; i < seconds * 20.0; i++) {
				double left = this.context.computeOnClient(client -> {
					if (client.gui.screen() != null) {
						return -1.0;
					}

					Vec3 ahead = goal.subtract(client.player.position());
					client.player.setYRot((float) Math.toDegrees(Math.atan2(-ahead.x, ahead.z)));
					client.player.setXRot(5.0F);
					return ahead.horizontalDistance();
				});

				if (left < near) {
					if (i > 40) {
						SaberCraft.LOGGER.info("PLAY slow way:{}", way);
					}

					return;
				}

				bumps = round && this.context.computeOnClient(client -> client.player.horizontalCollision) ? bumps + 1 : 0;

				// (Up a whole block one jumps, as anybody would.)
				if (bumps > 2 && bumps % 12 == 3 && this.context.computeOnClient(client -> client.player.onGround() && goal.y > client.player.getY() + 0.55 && goal.y < client.player.getY() + 1.2)) {
					this.context.getInput().holdKeyFor(GLFW.GLFW_KEY_SPACE, 3);
				}

				// (A closed door in the way: look at it and press the use key.)
				if (bumps == 5) {
					this.door();
				}

				if (bumps > 20) {
					int key = sides++ % 2 == 0 ? GLFW.GLFW_KEY_D : GLFW.GLFW_KEY_A;
					this.context.getInput().holdKey(key);
					this.context.waitTicks(4 + sides * 3);
					this.context.getInput().releaseKey(key);
					bumps = 0;
				}

				if (i % 8 == 0) {
					String now = this.context.computeOnClient(client -> String.format(Locale.ROOT, " %.1f/%.2f/%s%s%.2f", left, client.player.getY(), client.player.input.keyPresses.forward() ? "w" : "-",
							client.player.horizontalCollision ? "#" : "", client.player.getDeltaMovement().horizontalDistance()));
					way.append(now);
				}

				this.context.waitTick();
			}
		} finally {
			this.context.getInput().releaseKey(GLFW.GLFW_KEY_W);
		}

		throw new AssertionError("did not get to " + to.at() + ":" + way);
	}

	/** Up a ladder as anybody would: in front of it, eyes on its wall, forwards. */
	private void ladder(Vec3 rung, double height) {
		Vec3 foot = this.compute(s -> s.world(rung));
		var wall = this.context.computeOnClient(client -> {
			var state = client.level.getBlockState(net.minecraft.core.BlockPos.containing(foot.x, client.player.getY() + 0.2, foot.z));
			return state.hasProperty(net.minecraft.world.level.block.LadderBlock.FACING) ? state.getValue(net.minecraft.world.level.block.LadderBlock.FACING).getOpposite() : null;
		});

		if (wall == null) {
			throw new AssertionError("no ladder at " + rung);
		}

		double top = this.<Double>compute(s -> s.world(new Vec3(rung.x, height, rung.z)).y);
		boolean across = wall.getAxis() == net.minecraft.core.Direction.Axis.X;

		try {
			for (int i = 0; i < 300; i++) {
				boolean up = this.context.computeOnClient(client -> {
					client.player.setYRot(wall.toYRot());
					client.player.setXRot(-30.0F);
					return client.player.getY() >= top - 0.05;
				});

				if (up) {
					SaberCraft.LOGGER.info("PLAY ladder: up at {} after {} ticks", this.compute(VoyageSession::pos), i);
					return;
				}

				// (Not quite before its middle: a step to the side.)
				double off = this.context.computeOnClient(client -> across ? (foot.z - client.player.getZ()) * wall.getStepX() : (foot.x - client.player.getX()) * -wall.getStepZ());
				this.held(GLFW.GLFW_KEY_D, off > 0.12);
				this.held(GLFW.GLFW_KEY_A, off < -0.12);
				this.held(GLFW.GLFW_KEY_W, true);
				this.context.waitTick();
			}
		} finally {
			this.held(GLFW.GLFW_KEY_W, false);
			this.held(GLFW.GLFW_KEY_A, false);
			this.held(GLFW.GLFW_KEY_D, false);
		}

		throw new AssertionError("does not get up the ladder at " + rung + ", is at " + this.compute(VoyageSession::pos));
	}

	/** Down a ladder: over the hole, and then one slides down it. */
	private void down(Vec3 foot) {
		Vec3 goal = this.compute(s -> s.world(foot));

		try {
			for (int i = 0; i < 300; i++) {
				double left = this.context.computeOnClient(client -> {
					Vec3 ahead = goal.subtract(client.player.position());

					if (client.player.getY() <= goal.y + 0.3) {
						return -1.0;
					}

					if (ahead.horizontalDistance() > 0.12) {
						client.player.setYRot((float) Math.toDegrees(Math.atan2(-ahead.x, ahead.z)));
					}

					client.player.setXRot(50.0F);
					return ahead.horizontalDistance();
				});

				if (left < 0.0) {
					SaberCraft.LOGGER.info("PLAY ladder: down at {} after {} ticks", this.compute(VoyageSession::pos), i);
					return;
				}

				this.held(GLFW.GLFW_KEY_W, left > 0.12);
				this.context.waitTick();
			}
		} finally {
			this.held(GLFW.GLFW_KEY_W, false);
		}

		throw new AssertionError("does not get down the ladder to " + foot + ", is at " + this.compute(VoyageSession::pos));
	}

	private void held(int key, boolean down) {
		if (down) {
			this.context.getInput().holdKey(key);
		} else {
			this.context.getInput().releaseKey(key);
		}
	}

	private void door() {
		boolean closed = this.context.computeOnClient(client -> {
			Vec3 eye = client.player.getEyePosition();
			Vec3 ahead = client.player.getForward().multiply(1.0, 0.0, 1.0).normalize();

			for (double far = 0.3; far < 1.6; far += 0.2) {
				net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.containing(eye.add(ahead.scale(far)));
				var state = client.level.getBlockState(at);

				if (com.phiro.sabercraft.voyage.Ways.door(state) && !state.getValue(net.minecraft.world.level.block.DoorBlock.OPEN)) {
					face(client, eye.add(ahead.scale(far)));
					return true;
				}
			}

			return false;
		});

		if (closed) {
			SaberCraft.LOGGER.info("PLAY opens a door at {}", this.compute(VoyageSession::pos));
			this.context.waitTicks(2);
			this.context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
			this.context.waitTicks(4);
		}
	}

	/** A picture of each thing the story has laid out to be used, from close by, with that point in the middle: whether there is anything to be seen. */
	private void things(String name, String prefix) {
		List<Spot> spots = this.compute(s -> s.spots().stream().filter(spot -> !spot.quest.isEmpty() && spot.id.startsWith(prefix) && s.on(spot.place) && s.near(spot.at, 60.0)).toList());

		boolean hidden = this.context.computeOnClient(client -> client.gui.hud.isHidden());

		if (!hidden) {
			this.context.runOnClient(client -> client.gui.hud.toggle());
		}

		for (Spot spot : spots) {
			Vec3 at = this.point("@" + spot.id);
			ArrivalFilm.Shot shot = this.context.computeOnClient(client -> {
				Vec3 eye = client.player.getEyePosition();
				double first = Math.atan2(eye.z - at.z, eye.x - at.x);

				for (double far : new double[] {1.5, 0.9}) {
					for (int i = 0; i < 24; i++) {
						double turn = first + (i % 2 == 0 ? i : -i - 1) / 2 * Math.toRadians(30.0);
						double tilt = Math.toRadians(i < 12 ? 32.0 : 60.0);
						Vec3 from = at.add(Math.cos(turn) * Math.cos(tilt) * far, Math.sin(tilt) * far, Math.sin(turn) * Math.cos(tilt) * far);
						Vec3 way = at.subtract(from);

						if (client.level.clip(new net.minecraft.world.level.ClipContext(from, at.subtract(way.normalize().scale(0.35)), net.minecraft.world.level.ClipContext.Block.VISUAL,
								net.minecraft.world.level.ClipContext.Fluid.NONE, client.player)).getType() == net.minecraft.world.phys.HitResult.Type.MISS && client.level.getBlockState(net.minecraft.core.BlockPos.containing(from)).isAir()) {
							return new ArrivalFilm.Shot(from, (float) Math.toDegrees(Math.atan2(-way.x, way.z)), (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())));
						}
					}
				}

				return null;
			});
			SaberCraft.LOGGER.info("PLAY thing {} at {} ({}){} beside {}", spot.id, spot.at, spot.text, shot == null ? " no place to see it from" : "", this.compute(s -> beside(s, spot)));

			if (shot != null) {
				this.context.runOnClient(client -> FilmPlayer.cameraForTest(shot));
				this.context.waitTicks(3);
				this.picture(name + "_" + spot.id.replace('.', '_'));
			}
		}

		this.context.runOnClient(client -> {
			FilmPlayer.cameraForTest(null);

			if (!hidden) {
				client.gui.hud.toggle();
			}
		});
	}

	/** What stands or lies nearest to a thing one is to use: the three closest, with how far they are off. */
	private static String beside(VoyageSession s, Spot spot) {
		record Near(String name, Vec3 off) {
		}

		List<Near> near = new ArrayList<>();

		if (spot.place.equals(Where.PLANET)) {
			for (List<OsmaraMap.Prop> cell : OsmaraMap.get().allProps()) {
				for (OsmaraMap.Prop prop : cell) {
					near.add(new Near(prop.type().id + (prop.overlay() == null ? "" : "[" + prop.overlay() + "]"), new Vec3(prop.x(), prop.y(), prop.z()).subtract(spot.at)));
				}
			}
		}

		for (Actor actor : s.actors()) {
			if (actor.place.equals(spot.place) && !actor.hidden) {
				near.add(new Near("*" + actor.key, actor.pos().subtract(spot.at)));
			}
		}

		near.sort(Comparator.comparingDouble(n -> n.off.lengthSqr()));
		return near.stream().limit(4).map(n -> String.format(Locale.ROOT, "%s %.1f/%.1f/%.1f", n.name, n.off.x, n.off.y, n.off.z)).toList().toString();
	}

	private void camera(String[] words) {
		if (words[1].equals("off")) {
			this.context.runOnClient(client -> FilmPlayer.cameraForTest(null));
			return;
		}

		ArrivalFilm.Shot shot;

		if (words[1].matches("-?[0-9.]+")) {
			Vec3 at = this.compute(s -> s.world(new Vec3(number(words, 1, 0), number(words, 2, 0), number(words, 3, 0))));
			shot = new ArrivalFilm.Shot(at, (float) number(words, 4, 0), (float) number(words, 5, 0));
		} else {
			Vec3 at = this.point(words[1]);
			float yaw = this.compute(s -> words[1].startsWith("@") ? who(s, words[1].substring(1)).yaw : Where.of(words[1]).yaw());
			Vec3 from = new Where("", at, yaw).step(number(words, 2, 0), number(words, 3, 0.4), number(words, 4, 3.0)).at();
			Vec3 way = at.subtract(from);
			shot = new ArrivalFilm.Shot(from, (float) Math.toDegrees(Math.atan2(-way.x, way.z)), (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())));
		}

		this.context.runOnClient(client -> FilmPlayer.cameraForTest(shot));
		this.context.waitTicks(3);
	}

	// --- Conversations and films -------------------------------------------------------------------------------

	/** What is wrong with how one sees who speaks from where one stands: too far, behind something or somebody, turned away. */
	private static String seen(Minecraft client, TalkScreen talk) {
		ActorView who = ActorScene.actor(talk.speakerForTest());

		if (who == null || FilmPlayer.running()) {
			return "";
		}

		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		Vec3 face = corner.add(who.x, who.y + who.face(), who.z);
		Vec3 eye = client.player.getEyePosition();
		Vec3 way = face.subtract(eye);
		StringBuilder wrong = new StringBuilder();

		if (way.length() > 9.0) {
			wrong.append(String.format(Locale.ROOT, " %.1f m away", way.length()));
		}

		if (client.level.clip(new net.minecraft.world.level.ClipContext(eye, face.subtract(way.normalize().scale(0.4)), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE,
				client.player)).getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
			wrong.append(" behind something");
		}

		for (ActorView other : ActorScene.actors()) {
			Vec3 at = corner.add(other.x, other.y + other.face(), other.z);
			double along = at.subtract(eye).dot(way) / way.lengthSqr();

			if (other != who && !other.model.equals("prop") && along > 0.1 && along < 0.95 && at.distanceTo(eye.add(way.scale(along))) < 0.4) {
				wrong.append(" behind ").append(other.key());
			}
		}

		float turned = Math.abs(net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(way.x, -way.z)) - who.head));

		if (turned > 100.0F) {
			wrong.append(" turned away by ").append(Math.round(turned));
		}

		return wrong.isEmpty() ? "" : " | SIGHT " + who.key() + wrong;
	}

	private void say(int answer) {
		int before = TalkScreen.linesForTest();
		this.context.runOnClient(client -> {
			if (!(client.gui.screen() instanceof TalkScreen talk)) {
				throw new AssertionError("nobody speaks");
			}

			SaberCraft.LOGGER.info("PLAY says {}, {} answers{}{}", talk.keyForTest(), talk.answersForTest(), answer < 0 ? "" : ": number " + (answer + 1), seen(client, talk));
			talk.goForTest(answer);
		});

		int begun = this.clock();

		for (int i = 0; i < 400 && this.clock() - begun < 40; i++) {
			this.context.waitTick();

			if (TalkScreen.linesForTest() != before || !this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen)) {
				return;
			}
		}

		throw new AssertionError("the conversation stands still");
	}

	/** Waits until somebody speaks to the player. */
	private void heard(int most, String along) {
		int begun = this.clock();

		for (int i = 0; i < most * 6 && this.clock() - begun < most; i++) {
			if (this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen)) {
				return;
			}

			if (!along.isEmpty() && i % 15 == 0) {
				this.server(s -> {
					com.phiro.sabercraft.voyage.Actor actor = s.actor(along);

					if (actor != null && !s.talking() && actor.distance(s.pos()) > 3.2) {
						s.tp(actor.where().step(0.9, 0.0, -1.2));
					}
				});
			}

			this.context.waitTick();
		}

		throw new AssertionError("nobody says anything");
	}

	/** Whom the hint offers to speak to has to answer, whoever is not offered has nothing to say. */
	private void answers(double radius, int most, boolean droids) {
		int offered = 0;
		int silent = 0;
		List<String> wrong = new ArrayList<>();
		Where home = this.compute(s -> new Where(s.place(), s.pos(), 0.0F));

		for (String key : this.<List<String>>compute(s -> VoyageAudit.speakers(s, radius).stream().filter(x -> !droids || com.phiro.sabercraft.voyage.Folk.droid(s.actor(x).look)).toList())) {
			if (offered + silent >= most) {
				break;
			}

			this.server(s -> {
				com.phiro.sabercraft.voyage.Actor actor = s.actor(key);

				if (actor != null) {
					s.tp(actor.where().step(0.4, 0.0, -1.5));
				}
			});
			this.context.waitTicks(8);
			boolean speaks = this.compute(s -> s.actor(key) != null && s.speaks(s.actor(key)));
			int before = this.context.computeOnClient(client -> com.phiro.sabercraft.client.voyage.VoyageHud.saidForTest());
			boolean answered = false;

			// (Whoever has just greeted one of their own accord says nothing more for a second and a half: asked once more after it.)
			for (int i = 0; i < (speaks ? 52 : 12) && !answered; i++) {
				if (i % 40 == 0) {
					this.context.runOnClient(client -> VoyageClient.send("talk", key));
				}

				this.context.waitTick();
				answered = this.context.computeOnClient(client -> client.gui.screen() != null || FilmPlayer.running() || com.phiro.sabercraft.client.voyage.VoyageHud.saidForTest() > before);
			}

			if (speaks != answered) {
				wrong.add(key + (speaks ? " is offered and does not answer" : " answers and is not offered"));
			}

			if (speaks) {
				offered++;
			} else {
				silent++;
			}

			this.server(s -> s.hush());
			this.context.runOnClient(client -> {
				if (client.gui.screen() != null) {
					client.gui.setScreen(null);
				}
			});
			this.context.waitTicks(3);
		}

		this.server(s -> s.tp(home));
		SaberCraft.LOGGER.info("PLAY answers: {} offered, {} not, wrong: {}", offered, silent, wrong);

		if (!wrong.isEmpty()) {
			throw new AssertionError(String.join("; ", wrong));
		}
	}

	/** Everything of SaberCraft is in this language now, also after the settings have been read from the disk again as at a start of the game. */
	private void tongue(boolean german) {
		String fault = this.context.computeOnClient(client -> {
			com.phiro.sabercraft.client.ImmersionConfig.load();
			com.phiro.sabercraft.client.lang.SaberLanguage.apply();

			if (com.phiro.sabercraft.client.lang.SaberLanguage.effective().startsWith("de") != german) {
				return "the language is " + com.phiro.sabercraft.client.lang.SaberLanguage.effective();
			}

			var texts = com.phiro.sabercraft.voyage.Script.texts(german);
			var other = com.phiro.sabercraft.voyage.Script.texts(!german);

			for (var text : texts.entrySet()) {
				String shown = net.minecraft.network.chat.Component.translatable(text.getKey()).getString();

				if (shown.equals(other.get(text.getKey())) && !shown.equals(text.getValue())) {
					return text.getKey() + " is still: " + shown;
				}
			}

			for (String says : com.phiro.sabercraft.client.voyage.VoyageVoices.saysForTest()) {
				if (!says.startsWith(german ? "voice.de." : "voice.en.")) {
					return "heard is " + says;
				}
			}

			var missing = com.phiro.sabercraft.client.lang.SaberLanguage.askedInVainForTest();
			return missing.isEmpty() ? "" : "no words for " + missing;
		});

		if (!fault.isEmpty()) {
			throw new AssertionError(fault);
		}
	}

	/** Has a conversation (listen id [answers]) and lets everybody finish: a line with a recording has to be heard from its beginning to its end, and nobody goes on speaking afterwards. */
	private void listen(String[] words) {
		if (!words[1].equals("on")) {
			this.server(s -> s.talk(words[1]));
			this.talking(400);
		}

		int turn = 2;
		int heard = 0;

		for (int i = 0; i < 200; i++) {
			String key = this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen talk ? talk.keyForTest() : "");

			if (key.isEmpty()) {
				break;
			}

			int ticks = this.context.computeOnClient(client -> com.phiro.sabercraft.client.voyage.VoyageVoices.heard(key));
			List<String> says = this.context.computeOnClient(client -> com.phiro.sabercraft.client.voyage.VoyageVoices.saysForTest());

			// (Where somebody else has opened it, the first line may be over by now.)
			boolean late = i == 0 && words[1].equals("on");

			if (ticks > 0 ? says.isEmpty() && !late || !says.isEmpty() && !says.getFirst().contains("." + key + " ") : !says.isEmpty()) {
				throw new AssertionError(key + " (" + ticks + " ticks) is shown, but heard is " + says);
			}

			for (int wait = 0; wait < ticks * 4 && !this.context.computeOnClient(client -> com.phiro.sabercraft.client.voyage.VoyageVoices.saysForTest().isEmpty()); wait++) {
				this.context.waitTick();
			}

			if (ticks > 0) {
				heard++;

				if (!this.context.computeOnClient(client -> com.phiro.sabercraft.client.voyage.VoyageVoices.saysForTest().isEmpty())) {
					throw new AssertionError(key + " does not come to its end");
				}
			}

			int answers = this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen talk ? talk.answersForTest() : -1);

			if (answers <= 0) {
				this.say(-1);
			} else {
				this.say(Math.clamp((int) number(words, turn++, 1), 1, answers) - 1);
			}

			this.context.waitTicks(2);
		}

		SaberCraft.LOGGER.info("PLAY listened: {} lines heard", heard);
	}

	private void through(String[] words) {
		int turn = 1;

		for (int i = 0; i < 200; i++) {
			int answers = this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen talk ? talk.answersForTest() : -1);

			if (answers < 0) {
				return;
			}

			if (answers == 0) {
				this.say(-1);
			} else {
				int pick = (int) number(words, turn, 1);
				turn++;

				if (pick == 0) {
					// (Stops at this question.)
					return;
				}

				this.say(Math.clamp(pick, 1, answers) - 1);
			}
		}

		throw new AssertionError("the conversation does not end");
	}

	/** Waits until somebody speaks to the player. */
	private void talking(int most) {
		int begun = this.clock();

		for (int i = 0; i < most * 6 && this.clock() - begun < most; i++) {
			if (this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen)) {
				return;
			}

			this.context.waitTick();
		}

		throw new AssertionError("nobody says anything");
	}

	private void window(boolean small) {
		this.context.runOnClient(client -> client.getWindow().setWindowed(small ? 256 : this.frame[0], small ? 144 : this.frame[1]));
	}

	/** Pictures of every shot of the film that runs: {@code name_shot_picture}. */
	private void shots(String name, int each) {
		for (int i = 0; i < 1200 && this.context.computeOnClient(client -> FilmPlayer.filmForTest()) == null; i++) {
			this.context.waitTick();
		}

		com.phiro.sabercraft.voyage.Film film = this.context.computeOnClient(client -> FilmPlayer.filmForTest());

		if (film == null) {
			throw new AssertionError("no film begins");
		}

		for (int i = 0; i < film.shots().size(); i++) {
			com.phiro.sabercraft.voyage.Film.Shot shot = film.shots().get(i);

			for (int k = 0; k < each; k++) {
				int when = Math.round(shot.from + (shot.to - shot.from) * (k + 0.6F) / (each + 0.2F));

				for (int w = 0; w < 1200 && this.context.computeOnClient(client -> FilmPlayer.filmForTest() == film && FilmPlayer.ageForTest() < when); w++) {
					this.context.waitTick();
				}

				if (this.context.computeOnClient(client -> FilmPlayer.filmForTest()) != film) {
					return;
				}

				this.picture("%s_%02d_%d".formatted(name, i, k));
			}
		}

		// (The next film may begin right behind it.)
		for (int i = 0; i < 400 && this.context.computeOnClient(client -> FilmPlayer.filmForTest()) == film; i++) {
			this.context.waitTick();
		}
	}

	private void watch(int most) {
		// (What was just said or done may begin one a moment later, and on a busy machine the picture comes later still.)
		for (int i = 0; i < 100 && !this.context.computeOnClient(client -> FilmPlayer.running()) && (i < 8 || this.<Boolean>compute(VoyageSession::filming)); i++) {
			this.context.waitTick();
		}

		for (int i = 0; i < most; i++) {
			if (!this.context.computeOnClient(client -> FilmPlayer.running())) {
				return;
			}

			this.context.waitTick();
		}

		throw new AssertionError("the film does not end");
	}

	/** Pictures of the running film, as many as a contact sheet needs; the ticks of the film in their names. */
	private void reel(String name, int every, int from) {
		int next = from;

		for (int i = 0; i < 100 && !this.context.computeOnClient(client -> FilmPlayer.running()); i++) {
			this.context.waitTick();
		}

		for (int i = 0; i < 4000 && this.context.computeOnClient(client -> FilmPlayer.running()); i++) {
			int age = this.context.computeOnClient(client -> FilmPlayer.ageForTest());

			// (Another film right after the first begins anew.)
			if (age >= next || age < next - every && age >= from) {
				next = age - age % every + every;
				this.picture(name + "_" + String.format(java.util.Locale.ROOT, "%04d", age));
			}

			this.context.waitTick();
		}
	}

	/** Whether nothing stands between the player's eyes and marks of the map. */
	private void sees(String[] words) {
		for (int i = 1; i < words.length; i++) {
			String[] part = words[i].split("/");
			SaberCraft.LOGGER.info("PLAY sees {}: {}", words[i], this.<String>compute(s -> {
				Vec3 at = Where.of(part[0]).at().add(part.length > 1 ? Double.parseDouble(part[1]) : 0.0, part.length > 2 ? Double.parseDouble(part[2]) : 1.0, part.length > 3 ? Double.parseDouble(part[3]) : 0.0);
				Vec3 eye = s.eye();
				var hit = s.level().clip(new net.minecraft.world.level.ClipContext(s.world(eye), s.world(at), net.minecraft.world.level.ClipContext.Block.VISUAL,
						net.minecraft.world.level.ClipContext.Fluid.NONE, s.player()));
				return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? "free, " + Math.round(at.distanceTo(eye)) + " away"
						: "hidden, " + Math.round(s.local(hit.getLocation()).distanceTo(at) * 10.0) / 10.0 + " short of it at " + s.local(hit.getLocation());
			}));
		}
	}

	private void skip() {
		// (A few ask once more the first time.)
		int most = this.context.computeOnClient(client -> FilmPlayer.running() && !FilmPlayer.skipsForTest() ? FilmPlayer.filmForTest().length() * 2 : 0) + 400;

		for (int i = 0; i < most && this.context.computeOnClient(client -> FilmPlayer.running()); i++) {
			if (this.context.computeOnClient(client -> FilmPlayer.ageForTest()) > 22) {
				VoyageJumps.skipped();
				this.context.getInput().pressKey(GLFW.GLFW_KEY_SPACE);
			}

			this.context.waitTick();
		}

		if (this.context.computeOnClient(client -> FilmPlayer.running())) {
			throw new AssertionError("the film cannot be skipped");
		}
	}

	/**
	 * Plays like somebody who listens to nobody. What it leaves behind is what a mission has to cope
	 * with; whatever the script says after it has to work all the same.
	 */
	/** The jump key, once more in the air, and again as soon as the feet are on the ground: as one goes who likes to leap. */
	private void leaps(int ticks, long seed, String how) {
		java.util.Random random = new java.util.Random(seed);
		int done = 0;
		int left = ticks;
		float[] yaw = {this.context.computeOnClient(client -> client.player.getYRot())};
		Vec3 was = this.context.computeOnClient(client -> client.player.position());

		if (!how.equals("still")) {
			this.hold("w", true);
			this.hold("ctrl", true);
		}

		while (left > 0) {
			if (!how.equals("still")) {
				// (Where there is most room, as somebody would who looks where they go; now and then anywhere.)
				float[] to = this.context.computeOnClient(client -> {
					float best = yaw[0];
					double most = -1.0;

					for (int i = 0; i < 16; i++) {
						float one = yaw[0] + (i % 2 == 0 ? 1 : -1) * (i / 2) * 24.0F;
						Vec3 eye = client.player.getEyePosition();
						Vec3 end = eye.add(Vec3.directionFromRotation(4.0F, one).scale(14.0));
						double far = client.level.clip(new net.minecraft.world.level.ClipContext(eye, end, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.ANY, client.player)).getLocation().distanceTo(eye) - i * 0.25;

						if (far > most) {
							most = far;
							best = one;
						}
					}

					return new float[] {best};
				});
				yaw[0] = to[0] + (random.nextFloat() - 0.5F) * 30.0F;
				float pitch = random.nextFloat() * 36.0F - 18.0F;
				this.context.runOnClient(client -> {
					client.player.setYRot(yaw[0]);
					client.player.setXRot(pitch);
				});
			}

			this.hold("space", true);
			this.context.waitTicks(2);
			this.hold("space", false);
			this.context.waitTicks(2);
			left -= 4;

			if (!how.equals("plain")) {
				this.hold("space", true);
				this.context.waitTicks(2);
				this.hold("space", false);
				left -= 2;
			}

			done++;

			for (int i = 0; i < 40 && !this.<Boolean>onClient(client -> client.player.onGround() || client.player.isInWater()); i++) {
				if (how.equals("click") && random.nextInt(3) > 0) {
					// (Both buttons, as fast as a hand can, in the air as well.)
					this.context.getInput().pressMouse(random.nextInt(4) == 0 ? GLFW.GLFW_MOUSE_BUTTON_RIGHT : GLFW.GLFW_MOUSE_BUTTON_LEFT);
				}

				this.context.waitTick();
				left--;
			}
		}

		this.command("release");
		Vec3 is = this.context.computeOnClient(client -> client.player.position());
		SaberCraft.LOGGER.info("PLAY leaps: {} of them, {} leaps counted by the server so far, from {} to {}", done, this.<Integer>compute(s -> com.phiro.sabercraft.voyage.fight.FightData.of(s).tally.getOrDefault("leap", 0)), was, is);
	}

	/** Stands there, lets itself be hit for so long and writes down what each blow really takes; well again after every one. {@code guard}: with the blade held up. */
	/**
	 * Watches so many ticks how the player goes along with a floor or past a door that moves: nobody is set somewhere else with a jerk, is
	 * inside of something or falls through. name, every: with pictures.
	 */
	private void rides(int ticks, String name, int every) {
		Vec3[] was = {this.onClient(client -> client.player.position())};
		double low = was[0].y;
		double high = was[0].y;
		double most = 0.0;
		int inside = 0;
		StringBuilder way = new StringBuilder();

		if (every > 0) {
			Sparse.full(true);
		}

		for (int i = 0; i < ticks; i++) {
			if (every > 0 && i % every == 0) {
				this.picture(String.format(Locale.ROOT, "%s_%03d", name, i));
			}

			this.context.waitTick();
			Vec3 now = this.onClient(client -> client.player.position());
			boolean in = this.onClient(client -> client.level.getBlockCollisions(client.player, client.player.getBoundingBox().deflate(0.06)).iterator().hasNext());
			inside += in ? 1 : 0;
			most = Math.max(most, now.distanceTo(was[0]));
			low = Math.min(low, now.y);
			high = Math.max(high, now.y);
			was[0] = now;

			if (i % 4 == 0) {
				way.append(String.format(Locale.ROOT, " %.2f", now.y));
			}
		}

		if (every > 0) {
			Sparse.full(false);
		}

		boolean solid = this.onClient(client -> client.level.getBlockCollisions(client.player, client.player.getBoundingBox().deflate(0.06)).iterator().hasNext());
		SaberCraft.LOGGER.info("PLAY rides {}: {} to {}, at most {} a tick, {} ticks inside of something{}, at {}; heights{}", name, String.format(Locale.ROOT, "%.2f", low), String.format(Locale.ROOT, "%.2f", high),
				String.format(Locale.ROOT, "%.2f", most), inside, solid ? " (STUCK)" : "", was[0].subtract(8192.0, 0.0, 8192.0), way);

		if (solid || inside > 3) {
			throw new AssertionError("somebody is stuck in what moves: " + name);
		}
	}

	private void pain(int ticks, String guard) {
		java.util.Map<String, List<Float>> taken = new java.util.TreeMap<>();
		java.util.Map<String, Integer> counted = new java.util.HashMap<>(this.<java.util.Map<String, Integer>>compute(s -> new java.util.HashMap<>(com.phiro.sabercraft.voyage.fight.FightData.of(s).tally)));
		float[] before = {this.<Float>compute(s -> com.phiro.sabercraft.voyage.fight.FightData.of(s).damage)};

		if (guard.equals("guard")) {
			this.command("hold guard");
		}

		for (int i = 0; i < ticks; i++) {
			this.server(s -> {
				var d = com.phiro.sabercraft.voyage.fight.FightData.of(s);

				if (d.damage > before[0] + 0.01F) {
					String by = d.tally.entrySet().stream().filter(one -> (one.getKey().startsWith("hurt.") || one.getKey().equals("broken")) && one.getValue() > counted.getOrDefault(one.getKey(), 0)).map(java.util.Map.Entry::getKey).sorted().reduce((x, y) -> x + "+" + y).orElse("?");
					taken.computeIfAbsent(by, k -> new ArrayList<>()).add(d.damage - before[0]);
					s.player().setHealth(s.player().getMaxHealth());
					before[0] = d.damage;
				}

				counted.clear();
				counted.putAll(d.tally);
			});
			this.context.waitTick();
		}

		this.server(s -> {
			StringBuilder told = new StringBuilder();
			taken.forEach((by, list) -> told.append(String.format(Locale.ROOT, " | %s %dx %.2f..%.2f", by, list.size(), list.stream().min(Float::compare).orElse(0.0F), list.stream().max(Float::compare).orElse(0.0F))));
			SaberCraft.LOGGER.info("PLAY pain on {} of {} health, armour {}:{}", s.difficulty(), s.player().getMaxHealth(), s.player().getArmorValue(), told);
		});
	}

	private <T> T onClient(java.util.function.Function<Minecraft, T> what) {
		return this.context.computeOnClient(what::apply);
	}

	private void monkey(int ticks, long seed) {
		java.util.Random random = new java.util.Random(seed);
		String[] keys = {"w", "a", "s", "d", "shift", "ctrl"};
		int left = ticks;

		while (left > 0) {
			int before = left;

			if (this.context.computeOnClient(client -> client.gui.screen() instanceof TalkScreen)) {
				this.through(new String[] {"through", "" + (1 + random.nextInt(4)), "" + (1 + random.nextInt(4)), "" + (1 + random.nextInt(4)), "" + (1 + random.nextInt(4))});
				left -= 20;
				continue;
			}

			if (this.context.computeOnClient(client -> client.gui.screen() != null)) {
				this.context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
				this.context.waitTicks(3);
				left -= 3;
				continue;
			}

			switch (random.nextInt(12)) {
				case 0, 1, 2 -> {
					String key = keys[random.nextInt(keys.length)];
					this.hold(key, !this.held.contains(key));
				}
				case 3, 4 -> {
					float yaw = random.nextFloat() * 360.0F - 180.0F;
					float pitch = random.nextFloat() * 70.0F - 30.0F;
					this.context.runOnClient(client -> {
						client.player.setYRot(yaw);
						client.player.setXRot(pitch);
					});
				}
				case 5 -> this.context.getInput().holdKeyFor(GLFW.GLFW_KEY_SPACE, 2);
				case 6, 7 -> this.context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
				case 8 -> this.context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
				case 9 -> this.server(s -> com.phiro.sabercraft.voyage.Kit.hands(s, !com.phiro.sabercraft.voyage.Kit.drawn(s)));
				case 10 -> this.context.getInput().holdKeyFor(new int[] {key("e"), key("b"), key("v"), key("r"), key("f")}[random.nextInt(5)], 3);
				default -> {
				}
			}

			int wait = 2 + random.nextInt(9);
			this.context.waitTicks(wait);
			left = before - wait;
		}

		this.command("release");
		this.context.waitTicks(2);
	}

	// --- Fights --------------------------------------------------------------------------------------------------

	/** Phase 34: a full stroke at each of them, at a mob of the game as well: how far it is thrown back, tick by tick ({@code compare zombie storm fogjaw}). */
	private void compare(String[] words) {
		Vec3 home = this.compute(s -> s.player().position());

		for (int k = 1; k < words.length; k++) {
			String kind = words[k];
			boolean own = !List.of("zombie", "wolf", "skeleton", "husk").contains(kind);
			this.server(s -> {
				ServerPlayer player = s.player();
				player.teleportTo(home.x, home.y, home.z);
				Vec3 at = s.pos().add(Vec3.directionFromRotation(0.0F, player.getYRot()).scale(2.2));

				if (own) {
					com.phiro.sabercraft.voyage.Kit.hands(s, true);
					var actor = com.phiro.sabercraft.voyage.Fights.foe(s, "foe" + s.add("tmp.foes", 1), kind, new Where(s.place(), at, player.getYRot() + 180.0F));
					com.phiro.sabercraft.voyage.Fights.group(actor, "test");
				}
			});

			if (!own) {
				Vec3 to = home.add(this.<Vec3>compute(s -> Vec3.directionFromRotation(0.0F, s.player().getYRot())).scale(2.2));
				this.host.runCommand(String.format(java.util.Locale.ROOT, "execute in sabercraft:osmara run summon %s %.2f %.2f %.2f {PersistenceRequired:1b,Tags:[\"cmp\"]}", kind, to.x, to.y, to.z));
			}

			this.context.waitTicks(6);
			StringBuilder line = new StringBuilder();
			double[] from = this.spot(own);

			for (int t = 0; t < 16; t++) {
				if (t == 0) {
					this.server(s -> {
						if (own) {
							com.phiro.sabercraft.voyage.fight.Strikes.strike(s);
						} else {
							mob(s).ifPresent(mob -> s.player().attack(mob));
						}
					});
				} else {
					this.context.waitTick();
				}

				double[] now = this.spot(own);

				if (now == null || from == null) {
					line.append(" gone");
					break;
				}

				line.append(String.format(java.util.Locale.ROOT, " %.2f/%.2f", Math.hypot(now[0] - from[0], now[2] - from[2]), now[1] - from[1]));

				if (t == 4) {
					Sparse.full(true);
					this.context.takeScreenshot("compare_" + kind);
					Sparse.full(false);
				}
			}

			SaberCraft.LOGGER.info("PLAY compare {}: back/up by tick{}", kind, line);
			this.server(s -> {
				mob(s).ifPresent(net.minecraft.world.entity.Entity::discard);
				s.actors().stream().filter(a -> a.key.startsWith("foe")).toList().forEach(a -> s.remove(a));
			});
			this.context.waitTicks(10);
		}
	}

	private static java.util.Optional<net.minecraft.world.entity.Mob> mob(VoyageSession s) {
		return s.player().level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, s.player().getBoundingBox().inflate(16.0), mob -> mob.entityTags().contains("cmp")).stream().findFirst();
	}

	private double @Nullable [] spot(boolean own) {
		return this.compute(s -> {
			if (!own) {
				return mob(s).map(mob -> new double[] {mob.getX(), mob.getY(), mob.getZ()}).orElse(null);
			}

			return s.actors().stream().filter(a -> a.key.startsWith("foe") && !a.down()).findFirst().map(a -> new double[] {a.x, a.y, a.z}).orElse(null);
		});
	}

	/**
	 * Phase 34: watches everybody whose key begins like that for so many ticks: whether one jumps from place to place, stands in a block,
	 * runs on the spot; {@code out}: nobody may get into a room of people.
	 */
	private void prowl(int ticks, String keys, boolean out) {
		Map<String, double[]> seen = new java.util.TreeMap<>();

		for (int t = 0; t < ticks; t++) {
			this.server(s -> {
				for (Actor a : s.actors()) {
					if (!a.key.startsWith(keys) || a.brain == null || a.down()) {
						continue;
					}

					double[] w = seen.computeIfAbsent(a.key, k -> new double[] {a.x, a.y, a.z, 0, 0, 0, 0, 0, a.x, a.z, 99, 0});
					double step = Math.hypot(a.x - w[0], a.z - w[2]);
					w[3] = Math.max(w[3], step);
					w[11] = Math.max(w[11], Math.abs(a.y - w[1]));
					double r = Math.min(0.28, a.radius * 0.8);
					var box = new net.minecraft.world.phys.AABB(a.x - r, a.y + 0.65, a.z - r, a.x + r, a.y + Math.max(0.8, a.height * a.scale * 0.8), a.z + r).move(Vec3.atLowerCornerOf(s.origin()));

					if (!s.player().level().noCollision(box)) {
						if (w[4]++ == 0) {
							SaberCraft.LOGGER.info("PLAY {} sticks at {} in {}", a.key, a.pos(), net.minecraft.core.BlockPos.betweenClosedStream(box).map(at -> s.player().level().getBlockState(at)).filter(state -> !state.isAir()).distinct().toList());
						}
					}

					if (com.phiro.sabercraft.voyage.fight.Rooms.at(a.x, a.y, a.z) != null) {
						w[5]++;
					}

					if (a.moved > 0.05F && step < 0.012) {
						w[6]++;
					}

					w[7] += step;
					w[10] = Math.min(w[10], a.pos().distanceTo(s.pos()));
					w[0] = a.x;
					w[1] = a.y;
					w[2] = a.z;
				}
			});
		}

		seen.forEach((key, w) -> SaberCraft.LOGGER.info("PLAY watch {}: {} ticks, went {}, longest step {} (up {}), in a block {}, in a room {}, on the spot {}, nearest {}", key, ticks, String.format(java.util.Locale.ROOT, "%.1f", w[7]),
				String.format(java.util.Locale.ROOT, "%.2f", w[3]), String.format(java.util.Locale.ROOT, "%.2f", w[11]), (int) w[4], (int) w[5], (int) w[6], String.format(java.util.Locale.ROOT, "%.1f", w[10])));

		if (out && seen.values().stream().anyMatch(w -> w[5] > 0)) {
			throw new AssertionError("somebody got into a room of people");
		}
	}

	/** Phase 34: what mere clicking is worth ({@code kills storm 6 [count]}: a click every six ticks, no guard): how long it takes and what it costs. */
	private void kills(String[] words) {
		int gap = (int) number(words, 2, 6);
		this.foe(new String[] {"foe", words[1], words.length > 3 ? words[3] : "1"});
		this.server(s -> {
			s.player().setHealth(s.player().getMaxHealth());
			VoyageBot.fresh(s);
		});
		this.context.waitTicks(3);
		VoyageBot bot = new VoyageBot(this.context, this::state, () -> "");
		int ticks = 0;
		int strokes = 0;

		// (Healed over and over, so that what it costs can be counted.)
		while (ticks < 1200 && this.<Boolean>compute(s -> s.actors().stream().anyMatch(a -> a.key.startsWith("foe") && !a.down()))) {
			ticks += Math.max(1, bot.clicks(gap, 10));
			strokes += bot.strokes;
			this.server(s -> s.player().setHealth(s.player().getMaxHealth()));
			ticks++;
		}

		SaberCraft.LOGGER.info("PLAY kills {} x{} with a click every {}: {} ticks, {} strokes, {}", words[1], words.length > 3 ? words[3] : "1", gap, ticks, strokes, this.<String>compute(VoyageBot::tally).split(", cost")[0]);
		this.server(s -> s.actors().stream().filter(a -> a.key.startsWith("foe")).toList().forEach(a -> s.remove(a)));
		this.context.waitTicks(10);
	}

	/** Phase 34: a real encounter by mere clicking: no guard, no step aside, no healing. Whether that is enough, and what it costs. */
	private void mash(double seconds, String until) {
		this.server(VoyageBot::fresh);
		VoyageBot bot = new VoyageBot(this.context, this::state, () -> "");
		int from = this.<Integer>compute(s -> s.time());
		int age = 0;
		int strokes = 0;
		String end = "time is up";
		String cost = "";

		while (this.<Integer>compute(s -> s.time()) - from < seconds * 20.0) {
			if (this.test(until)) {
				end = "won";
				this.server(s -> s.set("tmp.mashed"));
				break;
			}

			int now = this.<Integer>compute(s -> s.age());

			if (now < age || this.<Boolean>compute(s -> s.failing())) {
				end = "beaten";
				break;
			}

			age = now;
			cost = this.<String>compute(VoyageBot::tally).split(", cost")[0];
			bot.clicks(6, 10);
			strokes += bot.strokes;
			this.context.waitTick();
		}

		SaberCraft.LOGGER.info("PLAY mash: {} after {} ticks, {} strokes, {}", end, this.<Integer>compute(s -> s.time()) - from, strokes, cost);
	}

	private void foe(String[] words) {
		this.server(s -> com.phiro.sabercraft.voyage.Kit.hands(s, true));
		String kind = words[1];
		int count = words.length > 2 ? (int) number(words, 2, 1) : 1;
		this.server(s -> {
			Where at;

			if (words.length > 5) {
				at = Where.map(number(words, 3, 0), number(words, 4, 0), number(words, 5, 0), (float) number(words, 6, 0));
			} else if (words.length > 3) {
				at = Where.of(words[3]);
			} else {
				Vec3 look = Vec3.directionFromRotation(0.0F, s.player().getYRot());
				Vec3 to = s.pos().add(look.scale(10.0));
				double floor = s.ways(s.place()).floor(to.x, to.y, to.z, 4.0);
				at = new Where(s.place(), new Vec3(to.x, Double.isNaN(floor) ? to.y : floor, to.z), s.player().getYRot() + 180.0F);
			}

			for (int i = 0; i < count; i++) {
				int number = s.add("tmp.foes", 1);
				var actor = com.phiro.sabercraft.voyage.Fights.foe(s, "foe" + number, kind, at.step((i - (count - 1) / 2.0) * 2.2, 0.0, 0.0));
				com.phiro.sabercraft.voyage.Fights.group(actor, "test");
			}
		});
	}

	private void duel(String kind, int phase) {
		if (List.of("crab", "warden", "oldtooth").contains(kind)) {
			this.server(s -> TestArenas.duel(s, kind, phase));
			return;
		}

		this.server(s -> {
			com.phiro.sabercraft.voyage.Kit.hands(s, true);
			Vec3 look = Vec3.directionFromRotation(0.0F, s.player().getYRot());
			Vec3 middle = s.pos().add(look.scale(6.0));
			double floor = s.ways(s.place()).floor(middle.x, middle.y, middle.z, 4.0);
			Where at = new Where(s.place(), new Vec3(middle.x, Double.isNaN(floor) ? middle.y : floor, middle.z), s.player().getYRot() + 180.0F);
			var actor = s.cast("boss", kind.equals("ring") ? "jorin" : "stroud", at);
			com.phiro.sabercraft.voyage.fight.Boss boss = kind.equals("ring") ? new com.phiro.sabercraft.voyage.fight.RingDuelist(s, actor)
					.turn(2, x -> x.set("tmp.fists")).turn(3, x -> x.unset("tmp.fists"))
					: new com.phiro.sabercraft.voyage.fight.HammerCaptain(s, actor).helpers("storm", 1, List.of(at.step(8.0, 0.0, -4.0)));
			boss.arena(at.at(), 14.0).from(phase).beaten(x -> x.set("tmp.won")).begin(s, "who.kestrel");
		});
	}

	/** Puts a great opponent there and ends the phase of its fight with one stroke from behind; {@code air}: while it leaps to the player. */
	private void turns(String key, double x, double y, double z, boolean air) {
		this.server(s -> {
			var actor = s.actor(key);

			if (actor == null || !(actor.brain instanceof com.phiro.sabercraft.voyage.fight.Boss boss)) {
				throw new AssertionError("nobody fights as " + key);
			}

			actor.at(Where.map(x, y, z, actor.yaw));
			VoyageJumps.fresh();

			if (air) {
				boss.leap(s, s.pos());
			}
		});
		this.context.waitTicks(air ? 7 : 3);

		for (int i = 0; i < 60; i++) {
			boolean over = this.<Boolean>compute(s -> {
				var actor = s.actor(key);

				if (actor == null || !(actor.brain instanceof com.phiro.sabercraft.voyage.fight.Boss boss)) {
					return true;
				}

				if (boss.state() == com.phiro.sabercraft.voyage.fight.Boss.State.TURN || boss.state() == com.phiro.sabercraft.voyage.fight.Boss.State.BEATEN) {
					return true;
				}

				Vec3 back = actor.pos().subtract(com.phiro.sabercraft.voyage.fight.Body.look(actor.yaw).scale(1.5));
				com.phiro.sabercraft.voyage.Fights.hit(s, actor, new com.phiro.sabercraft.voyage.Brain.Hit(com.phiro.sabercraft.voyage.Brain.Kind.SABER, 1000.0F, back, true));
				return false;
			});

			if (over) {
				return;
			}

			this.context.waitTicks(1);
		}

		throw new AssertionError(key + " could not be struck");
	}

	/** Whether blows do nothing: while something else is tried in the middle of a fight. */
	private void tough(boolean on) {
		this.server(s -> {
			if (on) {
				s.player().addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 20 * 1200, 4, true, false));
			} else {
				s.player().removeEffect(net.minecraft.world.effect.MobEffects.RESISTANCE);
			}
		});
	}

	/** Fights until it is won, as somebody would: whoever falls begins again, and after the third time on the easy way. */
	private void win(int seconds, String until) {
		int falls = 0;
		int quiet = this.clock();

		// (Without falling twice more: a film may lie between. And for a while there may be nobody to fight.)
		for (int idle = 0; idle < 3 && falls < 8 && this.clock() - quiet < seconds * 20; idle++) {
			if (this.state()) {
				for (int left = seconds; left > 0 && this.state() && !this.test(until); left -= 45) {
					new VoyageBot(this.context, this::state, () -> this.<String>compute(VoyageBot::tally)).fight(Math.min(left, 45), () -> this.test(until));

					if (this.state() && !this.test(until)) {
						this.seek();
					}
				}

				quiet = this.clock();
			} else {
				idle--;
			}

			if (this.test(until)) {
				// (The last bolt may still be on its way when the last of them falls.)
				this.context.waitTicks(8);

				if (!this.<Boolean>compute(VoyageSession::failing)) {
					SaberCraft.LOGGER.info("PLAY won, fallen {} times", falls);
					return;
				}
			}

			if (this.<Boolean>compute(VoyageSession::failing)) {
				idle = -1;

				SaberCraft.LOGGER.info("PLAY fell at {}: {}", this.<String>compute(s -> s.player().position().toString()), this.<String>compute(VoyageBot::tally));

				if (++falls == 3) {
					this.command("easy");
				}

				for (int i = 0; i < 300 && this.<Boolean>compute(VoyageSession::failing); i++) {
					this.context.waitTick();
				}

				if (!this.back.isEmpty()) {
					this.context.waitTicks(40);
					this.command("at " + this.back);
				}

				quiet = this.clock();
			}

			this.context.waitTicks(this.state() ? 60 : 20);
		}

		// (What the script asks next tells whether that was wrong.)
		SaberCraft.LOGGER.warn("PLAY not won: {} at {}: {}", until, this.<String>compute(s -> s.pos().toString()), this.<String>compute(VoyageBot::tally));
	}

	/** The bot walks straight at whoever it fights: to one behind a corner or on other stairs it goes round first, as anybody would. */
	private void seek() {
		Vec3 to = this.compute(s -> s.actors().stream().filter(a -> a.side == com.phiro.sabercraft.voyage.Actor.Side.ENEMY && !a.down() && !a.safe && a.place.equals(s.place()))
				.map(com.phiro.sabercraft.voyage.Actor::pos).min(java.util.Comparator.comparingDouble(at -> at.distanceTo(s.pos()))).orElse(null));

		if (to == null || this.<Double>compute(s -> s.pos().distanceTo(to)) < 6.0) {
			return;
		}

		try {
			this.route(to, 8.0);
		} catch (AssertionError none) {
			SaberCraft.LOGGER.info("PLAY no way to them: {}", none.getMessage());
		}
	}

	/** What the bot may know besides what it sees: whether it goes on. */
	private boolean state() {
		return this.compute(s -> !s.failing() && s.actors().stream().anyMatch(a -> !a.down() && !a.safe && (a.side == com.phiro.sabercraft.voyage.Actor.Side.ENEMY
				|| a.side == com.phiro.sabercraft.voyage.Actor.Side.WILD)));
	}

	// --- The session ---------------------------------------------------------------------------------------------

	private interface Act {
		void on(VoyageSession session);
	}

	private interface Ask<T> {
		T of(VoyageSession session);
	}

	private void server(Act act) {
		this.host.runOnServer(server -> act.on(session(server)));
		this.context.waitTicks(1);
	}

	private <T> T compute(Ask<T> ask) {
		return this.host.computeOnServer(server -> ask.of(session(server)));
	}

	private static VoyageSession session(net.minecraft.server.MinecraftServer server) {
		VoyageSession session = Voyage.session(server.getPlayerList().getPlayers().getFirst());

		if (session == null) {
			throw new AssertionError("the player is not in the chapter");
		}

		return session;
	}

	private boolean test(String cond) {
		if (cond.startsWith("!spot:")) {
			return !this.test(cond.substring(1));
		}

		if (cond.startsWith("spot:")) {
			return this.compute(s -> s.spot(cond.substring(5)) != null);
		}

		// A film runs (or not).
		if (cond.equals("film") || cond.equals("!film")) {
			return this.context.computeOnClient(client -> FilmPlayer.running()) == cond.equals("film");
		}

		// The player rides (or not).
		if (cond.equals("boss")) {
			return this.<Boolean>compute(s -> s.actors().stream().anyMatch(actor -> actor.brain instanceof com.phiro.sabercraft.voyage.fight.Boss boss && boss.awake()));
		}

		if (cond.equals("riding") || cond.equals("!riding")) {
			return this.<Boolean>compute(com.phiro.sabercraft.voyage.Vehicles::riding) == cond.equals("riding");
		}

		// Somebody is to be seen (or not).
		if (cond.startsWith("there:") || cond.startsWith("!there:")) {
			String whom = cond.substring(cond.indexOf(':') + 1);
			return this.compute(s -> who(s, whom) != null && !who(s, whom).hidden) == cond.startsWith("there:");
		}

		// near:648.5/140/30.4/1.2: the player stands there, so many blocks off at most.
		if (cond.startsWith("near:")) {
			String[] parts = cond.substring(5).split("/");
			return this.compute(s -> s.pos().distanceTo(new Vec3(Double.parseDouble(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]))) <= Double.parseDouble(parts[3]));
		}

		if (cond.startsWith("up:")) {
			String[] parts = cond.split(":");
			return this.compute(s -> s.actor(parts[1]) != null && s.actor(parts[1]).y >= Double.parseDouble(parts[2]));
		}

		return this.compute(s -> Cond.of(cond).test(s));
	}

	private void until(String cond, int most) {
		// (By the server's clock: on a busy machine it runs slower than the picture. Not for ever, though.)
		int begun = this.clock();

		for (int i = 0; i < most * 6 && this.clock() - begun < most; i += 2) {
			if (this.test(cond)) {
				return;
			}

			this.context.waitTicks(2);
		}

		throw new AssertionError("not within " + most + " ticks: " + cond);
	}

	/** On foot, with the keys: walk x y z [seconds] [sneak], jump x y z [so much before the edge] [walk], climb x y z [seconds], calm [seconds], gust [seconds]. */
	private void steps(String[] words) {
		VoyageSteps steps = new VoyageSteps(this.context, () -> this.context.computeOnClient(GaleClient::threatens));
		Vec3 origin = this.compute(s -> s.world(Vec3.ZERO));
		Vec3 goal = words.length > 3 ? origin.add(number(words, 1, 0), number(words, 2, 0), number(words, 3, 0)) : Vec3.ZERO;

		switch (words[0]) {
			case "walk" -> steps.walk(goal, origin, number(words, 4, 12.0), command(words, 5).equals("sneak"));
			case "jump" -> steps.jump(goal, origin, number(words, 4, 0.0), !command(words, 5).equals("walk"));
			case "leap" -> steps.leap(goal, origin, (int) number(words, 4, 4.0));
			case "climb" -> steps.climb(goal, origin, number(words, 4, 14.0));
			case "gust" -> steps.gust(number(words, 1, 20.0));
			default -> steps.calm(number(words, 1, 20.0));
		}
	}

	private static String command(String[] words, int index) {
		return index < words.length ? words[index] : "";
	}

	/** Notes whoever near the player stands in a wall or over nothing (once each; no failure: some of it is meant). */
	private void feet() {
		if (!(boolean) this.host.computeOnServer(server -> Voyage.session(server.getPlayerList().getPlayers().getFirst()) != null)) {
			return;
		}

		this.server(s -> {
			for (com.phiro.sabercraft.voyage.Actor actor : s.actors()) {
				if (!actor.place.equals(s.place()) || actor.pose != com.phiro.sabercraft.voyage.Actor.Pose.STAND || actor.walking() || actor.health <= 0.0F || actor.look.contains("prop:")
						|| actor.look.startsWith("find:") || actor.height < 0.9F || actor.height > 2.45F || actor.radius > 0.55F || actor.distance(s.pos()) > 40.0) {
					continue;
				}

				Vec3 at = s.world(actor.pos());
				boolean inside = s.level().getBlockCollisions(null, new net.minecraft.world.phys.AABB(at.x - 0.15, at.y + 0.6, at.z - 0.15, at.x + 0.15, at.y + 1.0, at.z + 0.15)).iterator().hasNext();
				boolean over = !s.level().getBlockCollisions(null, new net.minecraft.world.phys.AABB(at.x - 0.3, at.y - 0.55, at.z - 0.3, at.x + 0.3, at.y + 0.05, at.z + 0.3)).iterator().hasNext();
				String note = String.format(Locale.ROOT, "%s (%s) at %.1f %.1f %.1f %s, hour %.1f, %s", actor.key, actor.look, actor.x, actor.y, actor.z, inside ? "in a wall" : "over nothing", s.hour(),
						s.progress().quests);

				if ((inside || over) && this.noted.add(actor.key + Math.round(actor.x) + "," + Math.round(actor.z))) {
					SaberCraft.LOGGER.info("PLAY feet: {}", note);
				}
			}
		});
	}

	/** So long by both clocks: on a busy machine the server's is behind, and what one waits for happens there. */
	private void pause(int ticks) {
		int begun = this.clock();
		this.context.waitTicks(ticks);

		for (int i = 0; i < ticks * 2 + 20 && this.clock() - begun < ticks; i++) {
			this.context.waitTick();
		}
	}

	private int clock() {
		return this.host.computeOnServer(server -> server.getTickCount());
	}

	private String describe() {
		return this.host.computeOnServer(server -> {
			VoyageSession s = Voyage.session(server.getPlayerList().getPlayers().getFirst());
			return s == null ? "not in the chapter" : String.format(Locale.ROOT, "%s at %.1f %.1f %.1f, hour %.1f, fog at %.1f, quests %s, flags %s, counts %s, actors %s", s.place(), s.pos().x,
					s.pos().y, s.pos().z, s.hour(), VoyageSession.tideHeight(s.tide()), s.progress().quests, s.progress().flags, s.progress().counts, s.actors().stream().map(a -> a.brain != null
							? String.format(Locale.ROOT, "%s(%.0f %.0f %.0f %s%s)", a.key, a.x, a.y, a.z, a.act, a.down() ? " down" : "") : a.key).toList());
		});
	}

	/** What the picture's thread is busy with, looked at every few milliseconds: for a scene that takes longer than it should ({@code pulse name seconds why}). */
	private static final class Spent extends Thread {
		private final java.util.Map<String, Integer> ours = new java.util.HashMap<>();
		private final java.util.Map<String, Integer> tops = new java.util.HashMap<>();
		private final Thread render = Thread.getAllStackTraces().keySet().stream().filter(thread -> thread.getName().equals("Render thread")).findFirst().orElseThrow();
		private volatile boolean over;
		private int looks;

		Spent() {
			super("spent");
			this.setDaemon(true);
			this.start();
		}

		@Override
		public void run() {
			while (!this.over) {
				StackTraceElement[] stack = this.render.getStackTrace();
				this.looks++;

				if (stack.length > 0) {
					this.tops.merge(name(stack[0]), 1, Integer::sum);
				}

				java.util.Set<String> seen = new java.util.HashSet<>();

				for (StackTraceElement at : stack) {
					if ((at.getClassName().startsWith("com.phiro") || at.getClassName().startsWith("net.minecraft.client")) && seen.add(name(at))) {
						this.ours.merge(name(at), 1, Integer::sum);
					}
				}

				java.util.concurrent.locks.LockSupport.parkNanos(6_000_000L);
			}
		}

		private static String name(StackTraceElement at) {
			return at.getClassName().substring(at.getClassName().lastIndexOf('.') + 1) + "." + at.getMethodName();
		}

		void tell(String what) {
			this.over = true;

			for (var map : List.of(this.tops, this.ours)) {
				SaberCraft.LOGGER.info("PLAY spent {} ({} looks): {}", what, this.looks, map.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(map == this.tops ? 18 : 70)
						.map(e -> e.getKey() + " " + Math.round(100.0 * e.getValue() / this.looks) + "%").toList());
			}
		}
	}
}
