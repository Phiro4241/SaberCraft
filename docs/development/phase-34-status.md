# Phase 34: Chapter 2

Built on `main` after Phase 33 (merge commit `a5953bd`). No release, no tag, nothing published, nothing merged. **This page keeps the story to itself**: no plot, no characters, no twists. Whoever wants to know more finds it in the game.

## 1. What there is

- **Chapter 2 is playable from its first to its last page**: ten main missions, six side stories, an epilogue, and a world that goes on after it. It continues chapter 1 and knows what was decided there. Who never played chapter 1 is asked three questions instead.
- **An open planet** (a dimension of its own, `sabercraft:osmara`) with a harbour town, an upper town, a village, a lighthouse, a cove, ruins, wrecks, caves, farms and open land, with days, nights, tides and weather, residents with days of their own, animals, small events, traders, games, races, finds and places nobody mentions.
- **Ways of playing**: saber and Force (new abilities and techniques, learnt in the story), companions, a speeder, a boat, a fighter, gun turrets, climbing, sneaking, puzzles, searches, talks with several ways, minigames, defence and rescue.
- **Bosses** with phases, openings and arenas of their own.
- **Main menu and chart**: both chapters are chosen from the title screen or the menu (**I**); a holographic chart with journal, travel and finds (**M**).
- Everything in German and English; the player is called by their own Minecraft name.

## 2. How it is built

**No new blocks, items or entity types are registered**, as in every phase before.

| Part | Where | How |
| --- | --- | --- |
| The planet | `planet/` | A code map (`OsmaraMap`: terrain, buildings, props, marks) is computed once in the background and fills the chunks of the dimension (`ChunkStatusTasksMixin`). Nothing is generated on the server thread; the first way in waits behind a film. |
| Its materials | `planet/OsmaraBlocks`, `client/planet` | States of vanilla blocks that never occur otherwise (note blocks and a few families) get other models, only in this dimension. Worlds and resource packs outside stay as they were. |
| Props | `planet/prop`, `client/planet/prop` | Furniture, machines and ships are meshes baked into the chunks; barriers and thin layers below them collide with what they look like (`BlockStateBaseMixin`). |
| People, animals, ships | `voyage/Actor`, `client/voyage/ActorScene` | "Actors": the server decides, tells the client 10 times a second what is near, and the client draws. They are no entities. |
| The story | `voyage/Quest`, `voyage/quest/` | Quests are lists of stages with a beginning, goals and an end; each stage is a checkpoint. |
| Films | `voyage/Film`, `client/voyage/FilmPlayer` | Written as shots, cues and lines. Skipped only with Space and Escape. |
| Words | `assets/sabercraft/voyage/*.txt` | Every line stands there in German and English, side by side. |
| Combat and Force | `voyage/fight`, `voyage/force` | On top of the mod's own saber (its styles, guard and dash). |
| Sound and music | `tools/synth_voyage*.py`, `tools/voyage_audio` | Written and synthesized for this chapter; nothing sampled, no film music. |

**Hooks in what existed before** are small: the places that asked `Story` whether a story is running now ask `Stories` (either chapter). Chapter 1's own code is unchanged apart from a few members that became visible for reuse.

**Saves.** Chapter 1 keeps its file; chapter 2 has its own beside it (`<uuid>.ch2.json`). Chapter 1's file is only read (what was decided), never changed. The player's own items wait in the same way as in chapter 1. Both chapters can be begun again, and every mission of chapter 2 that was finished can be played once more without touching the story's file.

## 3. Tests

Chapter 2 is played by scripts in the real game (`VoyageGameTest`, commands in `VoyagePlay`): they walk, talk, choose, fight, fly, solve, fall, quit in the middle, come back and check what is known afterwards. The scripts stand in `src/gametest/resources/assets/sabercraft-gametest/play/`.

- `VOYAGE_PLAY=all` plays all of them (hours), `VOYAGE_PLAY=name,name` some; without it a short choice runs, as in CI.
- `VoyageServerGameTest`: the chapter on a real dedicated server, over a real connection: in, a part of a mission, the line cut in the middle and back, and out again with one's own things. `FilmWatch` looks at every shot while a film runs in the game and writes down who stands in the air, in one place with somebody else, or outside the picture.
- `PlanetGameTest`: the planet itself. `ChapterMenuGameTest`: the choice of the chapter, with a chapter 1 file from long ago. `FirstEntryGameTest`: the very first way in, with nothing computed yet.
- `PlanetPreview` (not a test) draws places, films and people without starting the game and looks for faults (`--check`: things in the air, marks inside walls, ways that lead nowhere; `--films`: lines too short to read, cameras inside walls).

**Results before the pull request.** Each of the 120 scripts ended without a fault on the merged state (two or three games at a time, over a day and a half); what a later change touched was played again. Among them:

- every main mission and side story, each great decision both ways, every end, and the epilogue;
- the whole chapter in two halves that overlap (missions 1 to 8, missions 8 to 10 up to the last picture of the credits), each half in one save;
- the great opponents with the test's fighter, the last one on all three levels; falling, trying again, quitting and coming back in the middle;
- keys pressed at random during films, talks and fights; ways nobody is meant to go (jumping off, climbing, leaving, too early, too late);
- the residents' day, every talk of theirs to its end with all kinds of answers, the small events, animals, puzzles, secret ways and every single find.

All 57 client test classes were green as well, run in groups; 52 of them are older than this phase and look after what existed before, chapter 1 from its first to its last scene among them. More than 3,000 pictures of these runs were looked at, by an eye that knows what should be on them. The finished JAR itself was started too, not only the compiled classes: the very first way into the chapter, a film, skipping it.

**Performance**, measured in the test environment (no graphics card, everything drawn by the processor, two games at a time, view distance 10; only the comparison counts):

| Where | A frame | A server tick |
| --- | --- | --- |
| An ordinary overworld | 78 ms | 20 ms (still generating) |
| The harbour town: square, market, by night | 116 to 118 ms | 2.7 to 2.9 ms |
| Other places on the planet | 43 to 99 ms | 2.4 to 3.6 ms |
| Aboard | 17 ms | 1.8 ms |

So the town costs about one and a half times an ordinary overworld to draw, everything else about as much or less, and the server far less.

**Sodium** 0.9.4: fourteen places of the planet by day and night, a ship and a film were photographed with and without it. The pictures are the same. **Iris** 1.11.4 with the shader pack Complementary Reimagined r5.10.1: eleven of these places, a film, a flight and the way back to the ground were photographed, without a fault in the picture. (A pack knows only the sky of a world with ground, so it rests while one flies through space and goes on afterwards.)

## 4. Not tested, and known limits

- **Two people on one server for long.** Two real games were on one server once: each player has a planet, a story, people and enemies of their own by design. Both were in the chapter at different hours, one played a part of a mission while the other stood and walked, one left and came back; neither disturbed the other. Longer than those minutes, or over a real network, was not tried.
- **A real graphics card.** Every picture and every measurement comes from a computer that draws with its processor. Frame rates on a player's machine were not measured.
- **Listening.** Music and sounds were measured (loudness, peaks, loops without a click, when each begins and ends), not heard by anybody.
- **How long it takes and how hard it is** for somebody who plays it for the first time. The scripts know the way, and their fighter is not a person; the difficulty levels were tuned by its results.
- **Other shader packs, and other mods** beside Fabric API, Mod Menu, YACL, Sodium and Iris.
