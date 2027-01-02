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

**Hooks in what existed before** are small: the places that asked `Story` whether a story is running now ask `Stories` (either chapter). Until the fourth rework (section 7) chapter 1's own code was unchanged apart from a few members that became visible for reuse; since then it is drawn by chapter 2's engine, while its rules are still its own.

**Saves.** Chapter 1 keeps its file; chapter 2 has its own beside it (`<uuid>.ch2.json`). Chapter 1's file is only read (what was decided), never changed. The player's own items wait in the same way as in chapter 1. Both chapters can be begun again, and every mission of chapter 2 that was finished can be played once more without touching the story's file.

## 3. Tests

Chapter 2 is played by scripts in the real game (`VoyageGameTest`, commands in `VoyagePlay`): they walk, talk, choose, fight, fly, solve, fall, quit in the middle, come back and check what is known afterwards. The scripts stand in `src/gametest/resources/assets/sabercraft-gametest/play/`.

- `VOYAGE_PLAY=all` plays all of them (hours), `VOYAGE_PLAY=name,name` some; without it a short choice runs, as in CI.
- `VoyageServerGameTest`: the chapter on a real dedicated server, over a real connection: in, a part of a mission, the line cut in the middle and back, and out again with one's own things. `FilmWatch` looks at every shot while a film runs in the game and writes down who stands in the air, in one place with somebody else, or outside the picture.
- `PlanetGameTest`: the planet itself. `ChapterMenuGameTest`: the choice of the chapter, with a chapter 1 file from long ago. `FirstEntryGameTest`: the very first way in, with nothing computed yet.
- `PlanetPreview` (not a test) draws places, films and people without starting the game and looks for faults (`--check`: things in the air, marks inside walls, ways that lead nowhere; `--films`: lines too short to read, cameras inside walls).

**Results before the pull request.** Each of the 120 scripts of that time ended without a fault on the merged state (two or three games at a time, over a day and a half); what a later change touched was played again. After the rework (section 4) the same held for all 145, after the second rework (section 5) for all 154, after the third (section 6) for all 204, and after the fourth (section 7) for all 210. Among them:

- every main mission and side story, each great decision both ways, every end, and the epilogue;
- the whole chapter in two halves that overlap (missions 1 to 8, missions 8 to 10 up to the last picture of the credits), each half in one save;
- the great opponents with the test's fighter, the last one on all three levels; falling, trying again, quitting and coming back in the middle;
- keys pressed at random during films, talks and fights; ways nobody is meant to go (jumping off, climbing, leaving, too early, too late);
- the residents' day, every talk of theirs to its end with all kinds of answers, the small events, animals, puzzles, secret ways and every single find.

All client test classes (60 by now) were green as well, run in groups; 52 of them are older than this phase and look after what existed before, chapter 1 from its first to its last scene among them. More than 3,000 pictures of these runs were looked at, by an eye that knows what should be on them. The finished JAR itself was started too, not only the compiled classes: the very first way into the chapter, a film, skipping it.

**Performance**, measured in the test environment (no graphics card, everything drawn by the processor, two games at a time, view distance 10; only the comparison counts):

| Where | A frame | A server tick |
| --- | --- | --- |
| An ordinary overworld | 78 ms | 20 ms (still generating) |
| The harbour town: square, market, by night | 116 to 118 ms | 2.7 to 2.9 ms |
| Other places on the planet | 43 to 99 ms | 2.4 to 3.6 ms |
| Aboard | 17 ms | 1.8 ms |

So the town costs about one and a half times an ordinary overworld to draw, everything else about as much or less, and the server far less.

Before and after the rework (section 4), the same twelve places, each version twice and one game at a time, small window, a frame in milliseconds:

| Where | Before | After |
| --- | --- | --- |
| An ordinary overworld | 21.8 | 19.5 |
| Harbour town: square, market, quay | 31.3, 33.0, 20.8 | 33.5, 33.8, 21.3 |
| Inside a full house, the square by night | 28.9, 29.2 | 28.0, 29.1 |
| Six other places | 8.2 to 24.5 | 8.3 to 24.6 |

Two runs of the same version often differ by a fifth, so there is no difference to be seen; at most the square costs a little more (7 %). A server tick took between 0.8 and 2.5 ms on the planet, mostly a little over 1 ms with both.

Before and after the second rework (section 5), the same way:

| Where | Before | After |
| --- | --- | --- |
| An ordinary overworld | 17.4 | 16.7 |
| Harbour town: square, market, quay | 28.1, 28.0, 16.4 | 28.5, 29.9, 16.8 |
| Inside a full house, the square by night | 25.2, 26.6 | 26.8, 27.5 |
| Five other places on the planet | 9.9 to 21.1 | 9.7 to 22.2 |
| Flights and guns in space | 15.9, 5.4 | 16.7, 7.1 |
| Aboard, on the ground and in space | 7.3, 7.7 | 11.6, 13.5 |

The town and the planet cost what they did. The new capital ships at first made a flight in space cost nearly three times as much (43.8 ms): each has some 16,000 faces, and all of them were worked out for every picture. `MeshPainter.submitSeen` now leaves out what shows the eye its back, lies outside the picture or covers less than a twenty-fifth of a pixel. Twenty pictures of five flights, computed at 1920 by 1080 with and without it (`PlanetPreview --seen`), differ in at most 34 of two million pixels, never more than two beside each other. Aboard, the rest of the difference is the view out of the windows, which was not there before: it is drawn by the graphics card alone, for which the test environment has only its processor. The heap after a collection is the same (choir 768 and 778 MB, flight 757 and 739 MB).

**Sodium** 0.9.4: fourteen places of the planet by day and night, a ship and a film were photographed with and without it. The pictures are the same. **Iris** 1.11.4 with the shader pack Complementary Reimagined r5.10.1: eleven of these places, a film, a flight and the way back to the ground were photographed, without a fault in the picture; after the third rework again the lamps, blades, a flight and the last fight, where rays of light turned out to be white walls (they are left out now). (A pack knows only the sky of a world with ground, so it rests while one flies through space or is aboard the ship, where it would draw a violet sky behind every window, and goes on afterwards.)

## 4. Rework after the first play tests

The chapter was then played by hand for the first time, up to the end of the fourth mission. What came back was worked on everywhere, not only where it was seen. Without the story, in short:

| What | How |
| --- | --- |
| Words | Every text of the chapter was written anew in both languages. Goals say what to do and why, hints name the key and what it does, help comes in steps. Subtitles stay until they can be read. A page of the journal tells the story so far. |
| Puzzles | Each says at its beginning what can be used and how the solution is recognised. Places that can be used have a hint of their own, and the hint and the click ask the same condition. |
| Things in the air | Props look for the ground, table or wall that is really there; ropes and lamps reach what holds them. Scenery of a single scene is part of the check. |
| Collisions | Hulls, doors, stairs and what one runs into come from the same numbers. A click changes no block of the planet. |
| People | Nobody is put where somebody is, whoever stands in the way steps aside, and people walk round furniture, vehicles, thin rails and each other (`voyage/Room`, `voyage/Passing`, `voyage/Ways`). Fighters climb ladders to the top. Seats fit the chair they belong to. |
| Fights and films | A film begins where both stand and the fight goes on where the last picture left it. Ships fly one track, also across cuts. |
| Race, climb, spyglass, wreck | Built anew. |
| Calling the speeder | It comes from where it stands, if there is a free way, and can be used when it is there. |

Checks that came with it and stay: `VoyageAudit` and `VoyageJumps` watch while a script plays (somebody inside somebody, in the air, moved without a cut), and `PlanetPreview` has `--floats` (things, blocks, and thin layers over nothing), `--clash`, `--seats`, `--stairs`, `--ladders`, `--brows` (places one would have to duck), `--thin` (rails between two cells that a walker would not know of), `--after` (what would hang in the air once a mission has changed the world), `--lost` (named places without their floor then) and `--reach` for the whole map. The script `checks` goes through every stage of every quest (`stages`): nobody in somebody else, in a wall or on nothing, and whoever keeps watch has a way to their post. `PlanetGameTest` clicks every kind of block. The scripts `way1`, `way2` and `way3` use keys and the mouse alone, from the menu to the end of the third mission.

Saves of the version before go on: the planet is computed at every start and is never part of a save. A hundred saves from all over the chapter, written by the version before, were loaded with this one.

## 5. Second rework

Played by hand up to the beginning of the eighth mission, the chapter came back with 32 points. Each was worked on where it was seen and looked for everywhere else. Without the story, in short:

| What | How |
| --- | --- |
| Capital ships, fighters | New models with real proportions, windows, engines and depth; hulls to run into come from the same model (`planet/hulls.txt`, written by `PlanetPreview --hulls`). |
| Space | A flight has a planet with its atmosphere, a sun, a fleet at several distances and other ships at work; a collision throws the ship, sounds and shakes. |
| The freighter from inside | Its windows show the sky the ship is in: the ground, space, hyperspace (`client/voyage/flight/SpaceWindows`). The hull is solid all round; signs and lights lead to the ramp; seats, beds and chairs fit every body. |
| Things in the air | The search now knows layers over nothing and blocks with a gap below, and runs over the whole map, also after each change a mission makes. |
| Speeder | It comes over the ground on a way it finds for itself and waits where a road leads to; it stays where one already stands beside it, and after a journey on the chart it waits by the nearest road. |
| Climbing | Hands and feet on rungs, nets and ledges; ladders can be left at the top and begun from there. |
| Music | It follows what goes on (danger, alarm, fight, grief), with crossfades; ships are heard only where they are. |
| Guidance | One goal at a time, said in general first. Whoever does not get on for about forty seconds is told the way and sees the marker. Where one may choose between several things, a small light shows each of them. |
| Reading time | Cards between missions wait for the reader, the story stands still meanwhile, and lines stay by their length. |
| People | Sit, lie, kneel and lean where there is something to do it on; turn towards whom they speak to; say only what can be seen. Whoever a scene needs somewhere else walks there or the picture goes dark. |
| Coming and going | Whoever enters comes round a corner, through a door or up over an edge, and whoever leaves is out of sight first, or it happens in a moment of black (`VoyageSession.blind`); what lies beaten stays while one looks at it. `VoyageJumps` writes down every exception, with its distance and age. |
| Ways | Whoever plans a way asks for headroom where one has to jump or drop. `stages` tells for every stage whether one can walk to its marker as the world stands then (`stages/ways.txt`); barriers built in a mission leave the gap the words promise. |
| Things spoken of | What a hint, a note or a person speaks of lies or hangs there to be seen (`planet/prop/FoundProps`, `FoundThings`), and the hint sits on it. |
| Clothes, seats, hands | What a line says somebody wears, holds or sits on is what is drawn (`VoyageSession.dress`, `ShowCheck`). |
| The land as it is seen | Where a mission changes a place whose land is still being drawn, the older of two drawings of a section could stay (vanilla hands them over in no order): now the fresher one always wins (`mixin/client/RenderSectionMixin`). |
| Speed in space | Of the large ships and wrecks only what the eye can see is worked out for a picture (`MeshPainter.submitSeen`, section 3). |
| Title menu | A slow panorama of a real place of the planet, taken in the game (`client/menu/TitlePanorama`, `textures/gui/title/town_0..5.png`; the play command `around` takes the six sides). Buttons and the choice of the chapter are as they were. |

New in the scripts: `stages all all` goes through every stage in every course of the story and looks where everybody is (more than two thousand times), `hulls` compares what is seen with what one bumps into, `around` takes a panorama, `leap` jumps from boat to boat; `cards read|hasty` plays with somebody who reads and somebody who does not. `reload` leaves the world and opens it again from the disk; the script `u_reload` does so while a mission's card is open and in the middle of a film, a fight, a flight, a ride and a talk. `stands` compares every block an overlay changes with what stands there, on the server and in the game that is played, and `flip` changes a place there and back in every tick. `things` photographs everything that can be used in a stage and tells what stands beside the point the hint sits on. `stages` also writes `stages/far.txt`: people to talk to and things to use that nobody can walk up to or see from there. Without the game, `PlanetPreview --piled` looks for furniture that stands on furniture, turns its back to whoever uses it, or landed on a roof instead of in the yard below.

## 6. Third rework

Played by hand to the end of the main story, the chapter came back with 33 points. Without the story, in short:

| What | How |
| --- | --- |
| A mission that did not go on | The flight route and the ship that belongs to it are kept on one leash: whoever strays is called back, the goal never lies where the ship cannot get to (`StrayCheck`, `LaneCheck`, `AimCheck`). |
| A fight that did not end | The arena, its cage and its way out hang on one state; a defeat, a pause and a loaded game find the same one again. |
| Menu and double clicks | The chapter menu no longer waits for the planet to be built; two clicks in a row answer one question only (`StoryClicks`). |
| Hits and what one feels of them | Blows are swept against moving targets, enemies flash, stagger and cry out; after a hit there is a breath before the next one can land. |
| Things in walls | 411 props moved out of walls (`planet/out.txt`); the check `--inside` looks for more. None of them may stand in a passage now: `--past` compares all ways round them before and after, `PastCheck` walks the ones that were shut once in every build. |
| Lamps | Lamps, flames and blades light what is near them without a shader pack (`client/planet/Glow`, `client/voyage/Shine`). |
| Shader packs | With a pack in use, wide veils of light and mist are left out (`OsmaraModels.veil`, `--veils` lists them): packs do not read how thin a face of the land is, and a ray of light was a white wall. |
| Where one is set down | Going through all stages, `stages` also tells where the player would stand in something firm (`Stands.stuck`), and `marks travel.` looks at every place one can travel to. |
| Flicker | Faces on one plane, glass, and water are drawn apart; `drift` in the scripts looks for the rest. |
| Voices | 543 lines each in German and English: the films, the memories and the main conversations (`docs/development/voices.md` lists them, who speaks, and what is still only written). Subtitle, lips and the length of the picture follow the recording; radio, loudspeakers, droids, shells and halls each sound their own way. They have a volume of their own. `listen` in a script waits for every line of a conversation and fails if one is not heard to its end. |
| Sound that goes on | What belongs to a movement ends with it (`Beds`), what belongs to a place stops when one leaves it, nothing begins a second time after a pause. `sounds fair` and `sounds held` in a script fail otherwise (`SoundWatch`). |
| Guards | They stand by a plan, sleep, wake one another, search and calm down again; the goal says what the alarm changes. |
| Fights against several | Only so many strike at a time. Clicking blindly still wins against one to three plain soldiers, but costs half to three quarters of the health; against heavier ones and mixed groups it loses more often than not (`mash` in a script measures it). |
| Power of a station | One place decides what is missing; goal, marker and what happens ask the same one. |
| Large bodies | They glide at every frame rate (`ActorClock`, checked by `ClockCheck` from 24 to 240 pictures a second). |
| Two blades | They meet in one point, whichever way the player looks and whichever hand holds the blade (`HeldBlades`). |
| Leaps from boat to boat | A jump begun just as the feet meet something low goes on instead of ending as a step on it (`LocalPlayerMixin`, only in the second chapter). |
| Free play | One message after the end credits, open tasks on the chart, races again and again from the board at their start, with best times. |

`c_rules` plays the rules behind these points in every build: the release of the arena, power off and on at the wrong moment, the choice of a companion, alarm and calm, and sounds over pause, defeat and leaving. Every script fails when a text of the chapter was asked for that does not exist.

Measured side by side with the version before, a picture costs the same on average over 13 places of the chapter (market +2 ms, choir -3 ms, the others within 1 to 2 ms). The light of the lamps costs about 0.6 ms at the square by night. As before, this was a computer without a graphics card; only the comparison counts.

## 7. Fourth rework

After the main story had been finished by hand, the order was 14 sections, for both chapters and the whole mod. Without the story, in short:

| What | How |
| --- | --- |
| A black picture on the second jump | The extra jump has a breath of its own, and no ground is asked for twice in one tick. Nothing else about climbing and running changed. |
| Furniture | It stands with its foot on a floor or hangs on a wall, and nothing stands before a ladder: `PlanetPreview --shelves` looks over the whole map, `PlanetGameTest` in every build. |
| A great opponent | The announced blows are heavier (about a fifth more damage in all in every phase, measured with the test's fighter before and after); pace, phases, health and dodging are as they were. |
| What moves | Doors, hatches, gates and platforms are seen moving, and stand where they belong when a scene is skipped or a game is loaded in the middle of it (`client/voyage`, slides and gates). |
| Water | Breaking up through it, spray, run-off and waves, with the sound when it really meets (`Surges`). |
| Films | The camera turns to the next picture with the server's word that everybody is in place (`film.cut`), not by its own clock a moment before: after some cuts it looked the wrong way for one tick. `FilmWatch` tells such turns (`SWING`). |
| People in narrow places | Whoever does not get on is found out by where they are every half second, not by how long they have been going round somebody: they ask for room, then squeeze through (`Passing`). `VoyageAudit` writes the steps of everybody who was held up for more than a second into the log (`HOLD`). |
| One menu | The key **I** opens the same glass as the title screen's choice of the chapter: story, blade, abilities, looks, settings, and the language at its foot. Looking at anything never touches a saved game and beginning anew asks first (`MenuSavesGameTest`: nine combinations of saved games in four windows; every setting beside each of its values in both languages; nothing without a name). |
| Language | Words, subtitles and voices change together, at any moment, and stay (`r_lang` in the scripts). |
| Clothes | Worn over the player's own skin, each with a cut of its own (`tools/paint_clothes.py` is the only source), tried on on one's own figure, changed or taken off in the menu. |
| Chapter 1 | It has the figures, faces, hands and movements of chapter 2 (`client/voyage/ShipFolk`, `client/interior/StoryModels`), new surfaces, light and fittings in both ships, conversations, goals and hints in the same look, ships and explosions in its films, and its own places for the camera. What happens in it, when and where, is unchanged: its test classes ran on all of it. |
| The rest of the mod | Droids and ships one can call are drawn by the same engine; their item models and generators are gone. The displays of ships, droids, blasters, abilities and lifts share one look and name the keys as they are bound. |
| From one chapter to the next | The end of the first one leads to the second one's page, and what was decided is taken along. |

**Performance of chapter 1's rooms**, milliseconds for a picture (no graphics card, 640x360, one game alone; only the comparison counts; the values before the rework and just after it are the middle of two runs):

| Place | Before the rework | Reworked | Reworked, hidden things left out |
| --- | --- | --- | --- |
| The small ship, main hold | 26 | 28 | 24 |
| The small ship, cockpit | 21 | 22 | 15 |
| Hangar, three views | 42 / 59 / 40 | 51 / 78 / 49 | 43 / 63 / 39 |
| Hangar corridor | 43 | 59 | 44 |
| Detention block | 43 | 52 | 39 |
| Reactor | 60 | 70 | 51 |
| Laboratory | 33 | 34 | 33 |

Of the rooms and of whoever is in them only what the eye can see is worked out for a picture (`InteriorScene`, `Mesh.Sight`); with a shader pack, whose shadows need the rest, all of it.

**Performance of the two scenes with the new water**, measured in the same way, the version before against this one: where something great comes up in a cave, 56 to 111 before and 53 to 100 now; where it comes up in the open fog beside the player, about 100 to 107 before and 130 to 140 now, at a quarter of the pixels 78 and 98. What is added there is painting (spray, froth and waves, `pulse <name> <seconds> why` in the scripts tells what a picture's time goes into), not the game's own work; a graphics card does that, this computer has none. Minecraft's setting for particles makes it less.

`NightGameTest` plays scripts in chapter 1 (`NIGHT_PLAY`, commands in `NightPlay`), as `VoyageGameTest` does in chapter 2. Without the game, `PlanetPreview` draws its ships, its films (`--escape`), droids and menu pictures (`--icons`).

## 8. Not tested, and known limits

- **Two people on one server for long.** Two real games were on one server once: each player has a planet, a story, people and enemies of their own by design. Both were in the chapter at different hours, one played a part of a mission while the other stood and walked, one left and came back; neither disturbed the other. Longer than those minutes, or over a real network, was not tried.
- **A real graphics card.** Every picture and every measurement comes from a computer that draws with its processor. Frame rates on a player's machine were not measured.
- **Listening.** Music and sounds were measured (loudness, peaks, loops without a click, when each begins and ends), and speech recognition compared every recorded line with its text; nobody has heard them.
- **How long it takes and how hard it is** for somebody who plays it for the first time. The scripts know the way, and their fighter is not a person; the difficulty levels were tuned by its results. By hand it was played to the end of the main story, before the fourth rework (section 7).
- **Other shader packs, and other mods** beside Fabric API, Mod Menu, YACL, Sodium and Iris.
