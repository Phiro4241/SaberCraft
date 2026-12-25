"""Phase 34: fights, hunts and duels. The three duel pieces share D and one pulse (126; the second at half of it), so each can follow the other."""

from .instruments import VOICES, air, bowed_metal
from .mix import Piece
from .themes import piece

#: The lullaby at half its pace (eight bars).
SLOW = "A4:2 D5 | C5:1 A4 G4:2 | F4:2 G4 | A4:4' | A4:2 D5 | E5:1 F5 E5:2 | D5:1 C5 A4:2 | D5:4' |"
#: The song in arms.
ARMS = ("A3:1.5 D4:.5 C4 A3 G3:1 | F3:1 G3 A3:2' | Bb3:1.5 D4:.5 F4:1 D4 | E4:3 C4:1' | A3:1.5 D4:.5 E4 F4 E4:1 | F4:1.5 C4:.5 A3:2' | Bb3:1 D4 C#4 E4 | D4:4' |")
ARMS_CHORDS = "Dm | F | Bb | C | Dm | F | Gm:2 A:2 | Dm"


@piece("fight_1", "D minor", "a fight (soldiers, town, fort)")
def fight_1():
    """Low strings that never stand still, big skins, the song in arms on the brass; in the middle the violins remember how it really goes."""
    p = Piece("fight_1", 132, 4, 40, loudness=-15, human=.005, glue=.5, drive=.35, ceiling=-2.4)
    b_part = "Bb | F/A:2 C:2 | F:2 C/E:2 | Dm | Bb | C:2 Am:2 | Bb:2 F/A:2 | A7sus4:2 A7:2"
    whole = p.set(" | ".join(("Dm | Dm | Dm/F | C/D", ARMS_CHORDS, ARMS_CHORDS, b_part, "Dm | Dm | Bb/D | C/D", ARMS_CHORDS)), 4, 53, 74)
    low_ = p.bus("spicc", -2, "hall", .2, hp=80)
    low_.arp("spicc", whole, ["b> b 1 b 2 b 1 b", "b> b 2 b 3 b 2 1"], .5, vel=.72, restart=False, hold=.7, oct=0)
    low_.arp("spicc", whole, ["b> . b b . b b .", "b> . b b . b 1 ."], .5, vel=.6, restart=False, hold=.6)
    brass = p.bus("brass", 0, "wide", .28, pan=-.08)
    brass.play("trombones", ARMS, 4, .74)
    brass.play("horns", ARMS, 12, .8, oct=1)
    brass.play("trombones", ARMS, 12, .78)
    brass.play("horns", ARMS, 32, .86, oct=1)
    brass.play("trombones", ARMS, 32, .86)
    bows = p.bus("violins", -1, "wide", .35, hp=180)
    bows.play("violins", SLOW, 20, .74)
    bows.play("violins", "D5:1 A5 F5 E5 | F5:2 C5 | D5:1 F5 Bb5 A5 | G5:3 E5:1 | D5:1 A5 F5 E5 | A5:2 F5 | G5:1 F5 E5 C#5 | D5:4' |", 32, .7)
    middle = p.bus("violas", -5, "wide", .3, hp=120)
    middle.pad("violas", whole, vel=.62, dyn=[(0, .4), (12, .8), (20, 1.1), (28, .4), (32, 1.1), (40, .5)])
    stabs = p.bus("stabs", -5, "hall", .3)
    stabs.play("trombones", "D3+A3+D4:.5>s r:3.5 | r:1.5 D3+A3+D4:.5>s r:2 | D3+A3+D4:.5>s r:3.5 | r:2.5 C3+G3+C4:.5>s C3+G3+C4:.5>s r:.5 |", 0, .8)
    stabs.play("trombones", "D3+A3+D4:.5>s r:3.5 | r:1.5 D3+A3+D4:.5>s r:2 | D3+Bb3+D4:.5>s r:3.5 | r:2.5 C3+G3+C4:.5>s C3+G3+C4:.5>s r:.5 |", 28, .8)
    sub = p.bus("bass", -5, "hall", .08, lp=700)
    sub.bass("basses", whole, "R>:1 R:1", vel=.74, low=26)
    drums = p.bus("drums", 0, "hall", .25, crest=12)
    drums.beat("taiko@35", ["X..x..x.X..x.x..", "X..x..x.X.xx..x."], step=.25, vel=.86, spread=.25, dyn=[(0, .8), (4, .9), (12, 1), (20, .7), (28, 1), (32, 1.1), (40, .8)])
    drums.beat("taiko@43", ["....x.....x..x..", "..x...x...x.x.xx"], step=.25, vel=.66, spread=.6)
    drums.beat("taiko@31", ["X.......X.......", "X.......X.....x."], step=.25, vel=.9)
    drums.beat("tek@48", ["o.xoo.xoo.xoo.xo", "o.xoo.xoo.xoxxxx"], 28, 4, step=.25, vel=.62, pan=.3)
    drums.beat("slap@43", ["....X.......X...", "....X.......X.x."], 4, 36, step=.25, vel=.62, pan=-.2)
    iron = p.bus("iron", -9, "metal", .35, crest=13)
    iron.beat("clank@64", ["..o...o...o...o.", "..o...o...o..oo."], 12, 16, step=.25, vel=.5, pan=.45)
    iron.beat("clank@64", ["..o...o...o...o.", "..o...o...o..oo."], 32, 8, step=.25, vel=.55, pan=.45)

    for bar in (4, 20, 32):
        iron.hit("crash", bar, 0, 60, .8, -.25)

    iron.hit("swell", 32, 0, 60, .9, .2, 1.8).hit("swell", 20, 0, 60, .6, .2, 1.8).hit("swell", 4, 0, 60, .6, .2, 1.8)
    return p


SEVEN = ("A4:2 C5:1 E5:2 D5:1 C5 | B4:2 C5:1 D5:2 B4 | G4:2 A4:1 B4:2 C5:1 B4 | A4:3 E4:4' | A4:2 C5:1 E5:2 F5:1 E5 | G5:2 E5:1 D5:2 C5 | B4:1 C5 D5 E5 D5 C5 B4 | A4:5' r:2 |")
SEVEN_CHORDS = "Am | G | Em | Am | Am | C:3 G:4 | Dm:3 E:4 | Am"


@piece("fight_2", "A minor", "a fight (the basin, smugglers, ruins)")
def fight_2():
    """Seven quick steps: a hurdy-gurdy with its teeth showing, oud, hands and sticks on skins, brass on the wrong foot."""
    p = Piece("fight_2", 280, 7, 52, loudness=-15, human=.005, glue=.5, drive=.35, ceiling=-2.4)
    b_part = "E | F | E | Am | Dm | Am | F | E7"
    whole = p.set(" | ".join(("Am | Am | G/A | Am", SEVEN_CHORDS, SEVEN_CHORDS, b_part, b_part, "Am | Am | Bb/A | Am | Am | Am | Bb/A | E7", SEVEN_CHORDS)), 4, 52, 73)
    drone = p.bus("hurdy", -1, "hall", .22, pan=-.12, hp=150)
    drone.play("hurdy", SEVEN, 4, .72)
    drone.play("hurdy", SEVEN, 12, .76)
    drone.play("hurdy", SEVEN, 44, .84)
    drone.play("hurdy", "A3+E4:3> A3+E4:2 A3+E4 | A3+E4:3> A3+E4:2 A3+E4:1> A3+E4:1> |", 36, .62, times=4)
    oud = p.bus("oud", -3, "hall", .15, pan=.3, hp=90)
    oud.play("oud", "A2:1> A3 E3 A2:1 C4 B2 E3 | A2:1> A3 E3 A2 D4 C4 B3 |", 0, .78, times=2)
    oud.arp("oud", whole, ["b> 2 1 b 3 b 2", "b> 2 1 b 3 2 1"], 1, vel=.62, restart=False)
    oud.play("oud", SEVEN, 12, .74, oct=-1)
    oud.play("oud", SEVEN, 44, .8, oct=-1)
    bows = p.bus("violins", -2, "wide", .35, hp=180)
    lyric = "E5:3 F5:2 E5 | C5:3 A4:4 | B4:3 D5:2 C5 | A4:7' | F5:3 A5:2 F5 | E5:3 C5:4 | A4:1 C5 F5 E5:2 D5 | B4:3 G#4:4' |"
    bows.play("violins", lyric, 20, .7)
    bows.play("violins", lyric, 28, .8, oct=0)
    bows.play("violins", "A5:3 E5:4 | D5:3 G5:4 | E5:3 B5:4 | A5:7' | C6:3 A5:4 | G5:3 B5:4 | A5:3 G#5:4 | A5:7' |", 44, .66)
    song = p.bus("cello", -1, "wide", .3, pan=.1)
    song.play("cello", "B3:3 G#3:4 | A3:3 C4:4 | D4:3 B3:4 | C4:7' | A3:3 D4:4 | C4:3 E4:4 | F4:3 C4:4 | B3:7' |", 28, .74)
    brass = p.bus("brass", -2, "wide", .28)
    brass.play("trombones", "A2+E3:1>s r:2 A2+E3:1>s r:3 | r:3 G2+D3:1>s r:1 G2+D3:2> |", 12, .76, times=4)
    brass.play("trombones", "A2+E3:1>s r:2 A2+E3:1>s r:3 | r:3 G2+D3:1>s r:1 G2+D3:2> |", 44, .84, times=4)
    brass.play("horns", "E3:7 | F3:7 | E3:7 | A3:7' | D3:7 | E3:7 | F3:7 | E3:7' |", 20, .6, times=2)
    brass.play("horns", "A3:3 E4:4 | F4:3 E4:4 | Bb3:3 D4:4 | C4:3 A3:4' | A3:3 E4:4 | G4:3 E4:4 | F4:3 D4:4 | E4:7' |", 36, .74)
    low_ = p.bus("spicc", -4, "hall", .2, hp=80)
    low_.arp("spicc", whole, ["b> b b b> b b> b"], 1, vel=.66, restart=False, hold=.7)
    p.bus("bass", -5, "hall", .08, lp=700).bass("basses", whole, "R>:3 R:2 R:2", vel=.72, low=28)
    drums = p.bus("drums", 0, "hall", .22, crest=12)
    drums.beat("taiko@36", ["X..x.x.", "X..x.xx"], step=1, vel=.84, spread=.25, dyn=[(0, .8), (4, .9), (20, .75), (28, 1), (36, .8), (44, 1.1), (52, .8)])
    drums.beat("doum@41", ["X.xX.x.", "XoxXoxo"], step=1, vel=.7, pan=.2)
    drums.beat("tek@50", ["oxooxox", "oxxoxxx"], step=1, vel=.6, pan=-.3, dyn=[(0, .8), (20, .6), (28, 1), (52, 1)])
    drums.beat("taiko@31", ["X......", "X..x..."], step=1, vel=.86)
    drums.beat("snare", ["...X.x.", "...X.xr"], 36, 16, step=1, vel=.55)
    metal = p.bus("metal", -10, "hall", .3, crest=13)
    metal.beat("jingle", ["x.ox.x.", "xoox.xo"], 4, step=1, vel=.55, pan=.35)

    for bar in (4, 28, 44):
        metal.hit("crash", bar, 0, 60, .75, .25)

    metal.hit("swell", 44, 0, 60, .8, -.2, 1.6).hit("swell", 28, 0, 60, .6, -.2, 1.6)
    return p


@piece("creatures", "G minor", "beasts in the fog")
def creatures():
    """They go round you. Bones and skins circle from ear to ear, something growls under the basses, bows cry out and slide away. 6/8."""
    p = Piece("creatures", 330, 6, 64, loudness=-15.5, human=.006, glue=.45, drive=.35, ceiling=-2.4)
    vamp = "Gm | Gm | Ab/G | Gm"
    part = "Gm | Gm | Ab/G | Gm | Eb | Eb | Cm | D7b9"
    whole = p.set(" | ".join((vamp, vamp, part, part, "Cm | Cm | Db/C | Cm | Ab | Ab | F#dim | D7b9", vamp, vamp, part, part)), 4, 50, 72)
    round_ = p.bus("circle", -2, "plaza", .3, crest=13)

    for i, (what, own) in enumerate((("bone@74", "X..x.."), ("bone@67", "..x..x"), ("tek@46", ".o..o."), ("bone@81", "o..x.."), ("slap@43", "...X.."), ("bone@70", "x....x"))):
        for turn in range(16):
            # A pack that circles: each voice walks once round in eight bars.
            for quarter in range(4):
                bar = turn * 4 + quarter
                side = [-.9, -.3, .6, .9, .5, -.2, -.6, -1][(bar + i * 2) % 8]

                if (bar + i) % (3 if i > 2 else 8) != 1:
                    round_.beat(what, own, bar, 1, step=1, vel=.62 if i < 3 else .5, pan=side)

    growl = p.bus("growl", -2, "hall", .25)
    beast = VOICES["trombones"].but(glide=.16, growl=9, wander=14, scoop=90)
    growl.play(beast, "G2:3 Ab2:2~ G2:1 | Db3:3~ C3:3 | G2:3 Ab2:2~ G2:1 | D3:3~ G2:3' | Eb2:3 E2:2~ Eb2:1 | Bb2:3~ G2:3 | C3:3 Eb3:2~ C3:1 | F#2:3~ D2:3' |", 8, .78, times=2)
    growl.play(beast, "C3:3 Db3:2~ C3:1 | G2:6~ | Db3:3 F3~ | C3:6' | Ab2:3 C3:3~ | Eb3:3 D3:3~ | C3:3 A2:3~ | D3:6' |", 24, .8)
    growl.play(beast, "G2:3 Ab2:2~ G2:1 | Db3:3~ C3:3 | G2:3 Ab2:2~ G2:1 | D3:3~ G2:3' | Eb2:3 E2:2~ Eb2:1 | Bb2:3~ G2:3 | C3:3 Eb3:2~ C3:1 | F#2:3~ D2:3' |", 40, .84, times=2)
    low_ = p.bus("spicc", -3, "hall", .2, hp=80)
    low_.arp("spicc", whole, ["b> b 1 b> b 2", "b> b b b> 1 b"], 1, vel=.68, restart=False, hold=.7, dyn=[(0, .7), (8, 1), (32, .7), (40, 1), (64, .8)])
    cries = p.bus("cries", -3, "wide", .45, hp=250)
    cry = VOICES["violins"].but(glide=.22, attack=.05, scoop=120)
    cries.play(cry, "r:6 | D5:1 Eb5:5~ | r:6 | Bb5:2 G5:4~ | r:6 | G5:1 Bb5:2 G5:3~ | r:6 | F#5:3 Eb5:3~ |", 8, .7, times=2)
    cries.play(cry, "r:6 | D5:1 Ab5:5~ | r:6 | Bb5:2 G5:4~ | G5:3 Bb5~ | C6:6' | A5:3 C6~ | Eb6:3 D6' |", 40, .76, times=2)
    bows = p.bus("violas", -4, "wide", .35, hp=140)
    bows.play("violas", "G4:6 | Ab4:3 G4 | F4:6 | Eb4:3 G4' | Ab4:6 | C5:3 Bb4 | A4:6 | F#4:6' |", 24, .72)
    bows.play("violins", "Eb5:6 | F5:3 Eb5 | Db5:6 | C5:3 Eb5' | F5:6 | Ab5:3 G5 | F#5:3 A5 | C6:3 A5:3' |", 24, .6)
    bows.pad("violas", p.set(" | ".join((part, part)), 3, 55, 74, wrap=False), 40, .6)
    reed_ = p.bus("duduk", -3, "wide", .45, pan=.2)
    reed_.play("duduk", "r:6 | G4:3 Ab4:2 G4:1 | Db5:6~ | C5:3 G4:3' | r:6 | r:3 G4:3 | Ab4:3 F4~ | G4:6' |", 32, .66)
    p.bus("bass", -5, "hall", .08, lp=700).bass("basses", whole, "R>:3 R:3", vel=.72, low=26)
    drums = p.bus("drums", 0, "hall", .25, crest=12)
    drums.beat("taiko@34", ["X..x..", "X..x.x", "X.x..x", "X..xxx"], step=1, vel=.84, spread=.3, dyn=[(0, .6), (8, 1), (24, .85), (32, .55), (39, .8), (40, 1.1), (64, .7)])
    drums.beat("taiko@30", ["X.....", "......"], step=1, vel=.9)
    drums.beat("doum@42", ["..x.x.", "..xx.x"], 8, 24, step=1, vel=.6, pan=.35)
    drums.beat("doum@42", ["..x.x.", "..xx.x"], 40, 24, step=1, vel=.66, pan=.35)
    p.bus("iron", -12, "metal", .5).texture(lambda s, r: bowed_metal(s, 66, r, .04, 8, .9))
    fx = p.bus("fx", -10, "hall", .3)
    fx.hit("swell", 8, 0, 60, .7, 0, 2.2).hit("swell", 40, 0, 60, .9, 0, 2.4).hit("crash", 40, 0, 60, .8).hit("crash", 8, 0, 60, .7).hit("gong", 24, 0, 40, .7)
    return p


RIDE = "E4:.5 G4 B4 E5 D5:1 B4 | C5:.5 B4 A4 G4 A4:2 | B4:.5 D5 G5 F#5 E5:1 D5 | B4:.5 A4 F#4 A4 B4:2' | E4:.5 G4 B4 E5 G5:1 F#5 | E5:.5 D5 C5 B4 C5:2 | A4:.5 C5 E5 A5 G5:1 E5 | F#5:2 D#5:2' |"
RIDE_CHORDS = "Em | Am7 | G | Bm:2 B7:2 | Em | C | Am | B7"


@piece("chase", "E minor", "speeders over the salt")
def chase():
    """A hundred and sixty. Strings like fence posts going past, a hurdy-gurdy and a trumpet neck and neck; once the ground opens and it is all sky."""
    p = Piece("chase", 160, 4, 48, loudness=-15, human=.004, glue=.5, drive=.35, ceiling=-2.4)
    wide = "Em | Em7/D | Cmaj7 | Am7 | Em/G | D/F# | Am7:2 C:2 | B7sus4:2 B7:2"
    vamp = "Em | Em | C/E | D/E"
    whole = p.set(" | ".join((vamp, RIDE_CHORDS, RIDE_CHORDS, wide, vamp, "Am | Am | B7sus4 | B7", RIDE_CHORDS, vamp)), 4, 52, 74)
    posts = p.bus("spicc", -2, "hall", .18, hp=90)
    posts.arp("spicc", whole, ["b> b 1 b 2 b 1 b b> b 1 b 2 b 3 b", "b> b 2 b 1 b 2 b b> b 3 b 2 b 1 b"], .25, vel=.66, restart=False, hold=.8)
    picks = p.bus("guitar", -5, "room", .15, pan=.4, hp=120)
    picks.arp("guitar", whole, ["1+2+3> . 1 2 . 3 1 2", "1+2+3> . 1 2+3> . 1 3 2"], .5, vel=.66, restart=False, ring=.5)
    hurdy = p.bus("hurdy", -1, "hall", .22, pan=-.2, hp=170)
    hurdy.play("hurdy", RIDE, 4, .74)
    hurdy.play("hurdy", RIDE, 36, .82)
    horn = p.bus("trumpet", -1, "wide", .28, pan=.15)
    horn.play("trumpet", RIDE, 12, .76)
    horn.play("trumpet", "r:2 B4:.5 E5 G5 B5 | A5:1.5 G5:.5 E5:2 | D5:1 G5 B5:1.5 A5:.5 | F#5:2 D#5:2' | r:2 B4:.5 E5 G5 B5 | C6:1.5 B5:.5 G5:2 | A5:1 E5 C5 E5 | D#5:2 F#5:2' |", 36, .66)
    sky = p.bus("sky", 0, "wide", .4)
    # The dry sea's tune, seen from very fast.
    sky.play("violins", "E5:2 B5:1.5 C6:.5 | B5:3 G5:1 | E5:2 G5:1.5 B5:.5 | A5:4' | E5:2 B5:1.5 C6:.5 | D6:2 A5 | C6:1.5 B5:.5 A5:1 G5 | F#5:4' |", 20, .74)
    sky.play("horns", "E4:2 B4:1.5 C5:.5 | B4:3 G4:1 | E4:2 G4:1.5 B4:.5 | A4:4' | E4:2 B4:1.5 C5:.5 | D5:2 A4 | C5:1.5 B4:.5 A4:1 G4 | F#4:4' |", 20, .7)
    p.bus("violas", -6, "wide", .3, hp=130).pad("violas", whole, vel=.6, dyn=[(0, .4), (12, .8), (20, 1.2), (28, .5), (36, 1), (48, .4)])
    brass = p.bus("brass", -3, "hall", .25)
    brass.play("trombones", "E3+B3:.5>s r r E3+B3:.5s r r E3+B3:.5>s r | A2+E3:.5>s r r A2+E3:.5s r:2 | G2+D3:.5>s r r G2+D3:.5s r r G2+D3:.5>s r | B2+F#3:1 r B2+F#3:.5s B2+F#3:.5s B2+F#3:.5>s r |", 12, .76, times=2)
    brass.play("trombones", "E3+B3:.5>s r r E3+B3:.5s r r E3+B3:.5>s r | A2+E3:.5>s r r A2+E3:.5s r:2 | G2+D3:.5>s r r G2+D3:.5s r r G2+D3:.5>s r | B2+F#3:1 r B2+F#3:.5s B2+F#3:.5s B2+F#3:.5>s r |", 36, .84,
               times=2)
    brass.play("trombones", "A2+E3:4 | A2+E3:4 | B2+F#3:4 | B2+D#3:4 |", 32, .74, dyn=[(0, .5), (4, 1.2)])
    pulse = p.bus("pulse", -6, "room", .08, drive=.4)
    pulse.bass("pulse", whole, "R>:.5 R:.5", vel=.66, low=28)
    pulse.sweep((0, 600), (4, 1500), (12, 2200), (19, 3200), (20, 500), (28, 700), (35, 3500), (36, 2200), (48, 600))
    drums = p.bus("drums", 0, "hall", .18, crest=12)
    drums.beat("taiko@38", ["X...x.x.X...x...", "X...x.x.X..xx.x."], step=.25, vel=.82, dyn=[(0, .8), (4, 1), (20, .5), (28, .8), (36, 1.1), (48, .8)])
    drums.beat("snare", ["....X.......X..o", "....X..o....X.oo"], 4, 16, step=.25, vel=.66)
    drums.beat("snare", ["....X.......X..o", "....X..o....X.oo"], 28, 6, step=.25, vel=.6)
    drums.beat("snare", ["o.o.o.o.x.x.x.x.", "xxxxxxxxXXXXXXXX"], 34, 2, step=.25, vel=.62)
    drums.beat("snare", ["....X.......X..o", "....X..o....X.oo"], 36, 12, step=.25, vel=.72)
    drums.beat("boom@29", ["X.........x.....", "X...............", "X.........x.....", "X.....x.....x..."], step=.25, vel=.85)
    drums.beat("tek@52", "x.oox.oox.oox.oo", step=.25, vel=.5, pan=.3)
    shaken = p.bus("salt", -10, "hall", .2, crest=13)
    shaken.beat("salt", "x.x.x.x.x.x.x.x.", 4, step=.25, vel=.6, pan=-.35)

    for bar in (4, 12, 20, 36):
        shaken.hit("crash", bar, 0, 60, .8, .2)

    shaken.hit("swell", 20, 0, 60, .8, 0, 1.5).hit("swell", 36, 0, 60, .9, 0, 2.6)
    return p


JIG = ("D5:2 E5:1 F#5:2 G5:1 A5:3 F#5:2 D5:1 | E5:2 F#5:1 G5:2 E5:1 C5:3 E5 | D5:2 E5:1 F#5:2 A5:1 B5:2 A5:1 F#5:2 D5:1 | E5:3 C#5 D5 r |"
       " B5:2 A5:1 G5:2 B5:1 A5:2 G5:1 F#5:2 A5:1 | G5:2 F#5:1 E5:2 G5:1 F#5:3 D5 | C5:2 D5:1 E5:2 F#5:1 G5:2 F#5:1 E5:2 C5:1 | D5:3 A4 D5 r |")
JIG_CHORDS = "D | C | D:6 G:3 D:3 | A:6 D:6 | G:6 D:6 | Em:6 D:6 | C | G:3 A:3 D:6"


@piece("race", "D mixolydian", "speeder races")
def race():
    """Bets are taken. Accordion, fiddle, mandolin, boots on planks; nobody here has ever been serious about anything but this. 12/8."""
    p = Piece("race", 432, 12, 44, loudness=-15.5, human=.006, glue=.4, drive=.3, ceiling=-2.4)
    minor = "Bm | G | Bm | F#m:6 A:6 | G | D/F# | Em:6 G:6 | A"
    whole = p.set(" | ".join(("D | D | C/D | D", JIG_CHORDS, JIG_CHORDS, minor, "D | D | C/D | D:6 A:6", JIG_CHORDS, "D | C/D | G/D | A")), 4, 53, 74)
    box = p.bus("accordion", -1, "plaza", .2, pan=-.15, hp=170)
    box.play("accordion", JIG, 4, .74)
    box.play("accordion", JIG, 32, .82)
    box.arp("accordion", whole, ". . 1+2+3 . . 1+2+3> . . 1+2+3 . . 1+2+3>", 1, vel=.46, hold=.45)
    bow = p.bus("fiddle", -1, "plaza", .25, pan=.2, hp=200)
    bow.play("fiddle", JIG, 12, .78)
    bow.play("fiddle", "F#5:6 B5:3 A5 | G5:6 D5 | F#5:3 D5 B4 D5 | C#5:6 E5' | D5:6 G5:3 B5 | A5:6 F#5 | G5:3 E5 B4 G4 | A4:6 E5:6' |", 20, .7)
    bow.play("fiddle", "F#5:6 A5 | G5:6 E5 | F#5:6 G5:3 A5 | E5:6 F#5 | D5:6 F#5 | B4:6 A4 | E5:6 G5 | G5:3 E5 F#5:6' |", 32, .66)
    picks = p.bus("mandolin", -3, "plaza", .18, pan=.42, hp=180)
    picks.arp("mandolin", whole, "1 2 3 2 3 1^ 3 2 3 2 1 2", 1, vel=.56, restart=False, dyn=[(0, 1), (4, .7), (20, 1), (28, .9), (44, 1)])
    picks.play("mandolin", "B4:2 D5:1 F#5:2 D5:1 B5:2 F#5:1 D5:2 F#5:1 | G5:2 D5:1 B4:2 D5:1 G5:3 r:3 | F#5:2 E5:1 D5:2 C#5:1 B4:2 D5:1 F#5:3 | E5:2 C#5:1 A4:2 C#5:1 E5:3 r:3 |", 20, .74, times=2)
    whistle = p.bus("flute", -3, "plaza", .3, pan=.05)
    whistle.play("flute", JIG, 32, .7, oct=0)
    whistle.play("flute", "r:12 | r:6 A5:1 B5 A5 G5:3 | r:12 | r:6 A5:1 G5 F#5 E5:3 |", 28, .64)
    strum = p.bus("guitar", -5, "plaza", .12, pan=-.45, hp=130)
    strum.arp("guitar", whole, "b> . 1+2+3 b . 1+2+3> b> . 1+2+3 b . 1+2+3>", 1, vel=.6, ring=.35)
    low_ = p.bus("bass", -3, "plaza", .05, lp=1700)
    low_.bass("upright", whole, "R:3 5:3", vel=.78, low=31)
    horns = p.bus("horns", -5, "wide", .3)
    horns.play("horns", "D4:6 A4:3 F#4 | G4:6 E4 | F#4:6 D4 | A3:6 D4' | G4:6 D4 | E4:6 D4 | C4:6 E4 | G4:3 E4 D4:6' |", 32, .7)
    kit = p.bus("kit", -1, "plaza", .18, crest=12)
    kit.beat("stomp", "X.....X.....", step=1, vel=.85, spread=.2)
    kit.beat("taiko@40", ["X..x..X..x.x", "X..x.xX..xxx"], 4, 16, step=1, vel=.62)
    kit.beat("taiko@40", ["X..x..X..x.x", "X..x.xX..xxx"], 32, 12, step=1, vel=.7)
    kit.beat("clap", "...X.....X..", step=1, vel=.62, spread=.8, late=.006, human=.01)
    kit.beat("tek@50", ["o.xo.xo.xo.x", "o.xo.xo.xoxx"], step=1, vel=.55, pan=.25)
    kit.beat("snare", ["...X..o..X.o", "...X..o..Xrr"], 20, 12, step=1, vel=.42)
    ring = p.bus("jingle", -10, "plaza", .15, crest=13)
    ring.beat("jingle", "x.ox.ox.ox.o", step=1, vel=.55, pan=-.3)
    ring.hit("crash", 4, 0, 60, .6).hit("crash", 32, 0, 60, .8).hit("swell", 32, 0, 60, .7, 0, 1.7)
    return p


@piece("tide", "D minor", "the great tide: the town holds")
def tide():
    """It begins with a heart and a bell and grows in steps of eight bars: bows, skins, brass, everybody; at the crest the whole harbour sings. Then it draws breath."""
    p = Piece("tide", 102, 4, 44, loudness=-15.5, human=.007, glue=.35, drive=.35, ceiling=-2.4,
              contour=[(0, -5), (8, -3.5), (16, -1.5), (24, 0), (32, 1.5), (39.5, 1.5), (40.5, -3), (44, -5)])
    song = "Dm:2 Bb:2 | F:2 C:2 | Bb:2 C:2 | F:2 A/E:2 | Dm:2 Bb:2 | C:2 Am:2 | Gm:2 F/A:2 | Bb:2 A7sus4:2"
    whole = p.set(" | ".join(("Dm | Dm | Dm | Dm | Bb/D | Bb/D | Gm/D | A7sus4/D", "Dm | Dm | Bb | C | Dm | F/C | Gm/Bb | A7sus4:2 A7:2", "Dm | C/E | F | Gm | Bb | C | A7sus4 | A7", song, song,
                              "Dm | Dm | Bb/D | A7sus4/D")), 4, 52, 74)
    heart_ = p.bus("heart", -5, "deep", .15)
    heart_.beat("heart", "X...X...", 0, 8, step=.5, vel=.8, human=.002)
    heart_.beat("heart", "X...X...", 40, 4, step=.5, vel=.8, human=.002)
    bell_ = p.bus("bell", -4, "cathedral", .6, pan=.2, dry=.6)

    for bar in range(0, 44, 2):
        bell_.hit("tide_bell", bar, 0, 50 if bar < 24 else (50, 57)[bar // 2 % 2], .7 if bar < 24 else .85)

    hum = p.bus("hum", -2, "cathedral", .6)
    hum.play("crowd", "A3:1 D4 C4:.5 A3 G3:1~ | G3:4' | F3:1 G3 A3:2~ | A3:4' |", 4, .5)
    hum.play("crowd", "A3:1 D4 C4:.5 A3 G3:1~ | G3:4' |", 41, .4)
    hum.play("women", SLOW, 24, .7)
    hum.play("women", SLOW, 32, .85)
    hum.play("men", SLOW, 32, .85, oct=-1)
    strings = p.bus("strings", -4, "wide", .4, hp=100)
    strings.pad("sordino", whole, vel=.5, dyn=[(0, .6), (8, .8), (16, .3), (44, .5)])
    strings.pad("violas", whole, vel=.62, dyn=[(0, .02), (14, .1), (16, .8), (24, 1), (38, 1.2), (40, .05), (44, .02)])
    low_ = p.bus("spicc", -3, "hall", .2, hp=80)
    low_.arp("spicc", whole, ["b> b 1 b 2 b 1 b", "b> b 2 b 1 b 3 2"], .5, vel=.7, restart=False, hold=.7, dyn=[(0, .02), (8, .3), (12, .7), (24, 1), (39.9, 1.1), (40, .05), (44, .02)])
    high_ = p.bus("spicc_high", -6, "hall", .25, hp=250)
    high_.arp("spicc_high", whole, ["1 2 3 2 1 2 3 1^ 3 2 3 2 1 2 3 2"], .25, vel=.6, oct=1, restart=False, hold=.8, dyn=[(0, .01), (15.9, .01), (16, .5), (24, .9), (39.9, 1.1), (40, .01), (44, .01)])
    brass = p.bus("brass", -1, "wide", .3)
    brass.play("horns", "D4:3 E4:1 | G4:2 E4 | F4:3 A4:1 | G4:4' | D4:3 F4:1 | E4:2 G4 | E4:4 | C#4:4' |", 16, .68)
    brass.play("horns", SLOW, 24, .78)
    brass.play("horns", SLOW, 32, .92)
    brass.play("trombones", "D3+A3:2 Bb2+F3 | F2+C3:2 C3+G3 | Bb2+F3:2 C3+G3 | F2+C3:2 E3+A3 | D3+A3:2 Bb2+F3 | C3+G3:2 A2+E3 | G2+D3:2 A2+F3 | Bb2+F3:2 A2+E3 |", 32, .84)
    # Out of the town, over all of it: its own tune, bent to fit.
    box = p.bus("accordion", -3, "plaza", .3, pan=-.25, hp=180)
    box.play("accordion", "A5:1 G5:.5 A5 F5:1 D5 | C5:1 A4 G4:2 | D5:1 C5:.5 D5 E5:1 G5 | A5:3' r:1 | A5:1 G5:.5 A5 F5:1 D5 | E5:1 F5 E5:1 C5 | D5:.5 E5 F5 G5 A5:2 | D5:2 E5:2' |", 32, .76)
    p.bus("violins", -2, "wide", .35, hp=200).play("violins", "F5:2 F5 | E5:1 C5 E5:2 | D5:2 E5 | C5:2 C#5' | F5:2 F5 | G5:1 A5 C6:2 | Bb5:1 G5 F5:2 | F5:2 E5:2' |", 32, .8)
    p.bus("bass", -5, "hall", .1, lp=700).bass("basses", whole, "R>:1 R:1", vel=.72, low=26, dyn=[(0, .4), (8, .6), (24, 1), (40, 1), (40.5, .4), (44, .4)])
    drums = p.bus("drums", -1, "hall", .3, crest=12)
    drums.beat("taiko@31", ["X.......X.......", "X.......X.....x."], 8, 32, step=.25, vel=.9, dyn=[(0, .5), (8, .8), (24, 1.05), (32, 1.1)])
    drums.beat("taiko@38", ["x.....x.x...x...", "x.....x.x..xx.x."], 12, 28, step=.25, vel=.76, spread=.4, dyn=[(0, .5), (12, 1), (28, 1.1)])
    drums.beat("taiko@45", ["..x...x...x.x...", "..x...x...x.xxxx"], 24, 16, step=.25, vel=.62, spread=.7)
    drums.beat("snare", ["o.o.x.o.o.o.x.oo", "o.o.x.o.o.oxx.rr"], 24, 16, step=.25, vel=.55)
    metal = p.bus("metal", -9, "hall", .3, crest=13)
    metal.hit("swell", 16, 0, 60, .6, .2, 2.4).hit("swell", 24, 0, 60, .8, .2, 2.4).hit("swell", 32, 0, 60, 1, .2, 2.8).hit("crash", 24, 0, 60, .8).hit("crash", 32, 0, 60, 1).hit("gong", 40, 0, 38, .8)
    p.bus("sea", -12, "wide", .2).texture(lambda s, r: air(s, r, 100, 1600, .15, 1.0))
    return p


HAMMER = "C3:1.5 C3:.5 Eb3:1 G3 | Ab3:1.5 G3:.5 F3:2' | D3:1.5 D3:.5 F3:1 Ab3 | G3:4' | C3:1.5 C3:.5 Eb3:1 G3 | C4:1.5 Bb3:.5 Ab3:2' | F3:1 Ab3 D3 B2 | C3:4' |"
HAMMER_CHORDS = "Cm | Ab:2 Fm:2 | Dm7b5 | G7 | Cm | Ab | Fm:2 G7:2 | Cm"


@piece("boss_stroud", "C minor", "the captain of the fort")
def boss_stroud():
    """A big man with a hammer who has done this for too long: the iron falls on one, the low brass carries it, and in the middle he is allowed a salute."""
    p = Piece("boss_stroud", 108, 4, 40, loudness=-15, human=.006, glue=.45, drive=.35, ceiling=-2.4)
    noble = "Eb | Bb/D | Cm | G/B | Ab | Eb/G | Fm7:2 Bb:2 | G7sus4:2 G7:2"
    vamp = "Cm | Cm | Db/C | Cm:2 G7:2"
    whole = p.set(" | ".join((vamp, HAMMER_CHORDS, HAMMER_CHORDS, noble, vamp, HAMMER_CHORDS)), 4, 52, 73)
    brass = p.bus("brass", 0, "hall", .28)
    brass.play("trombones", HAMMER, 4, .8)
    brass.play("tubas", HAMMER, 4, .74, oct=-1)
    brass.play("trombones", HAMMER, 12, .84)
    brass.play("horns", HAMMER, 12, .8, oct=1)
    brass.play("trombones", HAMMER, 32, .92)
    brass.play("horns", HAMMER, 32, .9, oct=1)
    brass.play("tubas", HAMMER, 32, .84, oct=-1)
    # What the fort's horn calls every evening; here it is given time.
    brass.play("horns", "Eb4:2 Bb3:1 G4 | F4:3 Bb3:1 | Eb4:1.5 F4:.5 G4:1 C5 | B4:3 G4:1' | C5:2 Ab4:1 Eb5 | D5:1.5 C5:.5 Bb4:2 | Ab4:1 G4 F4 Bb4 | C5:2 B4' |", 20, .78)
    brass.play("trumpet", "C5:1.5 C5:.5 Db5:1 G4 | C5:4' | C5:1.5 C5:.5 Eb5:1 G4 | Db5:2 B4' |", 28, .6)
    low_ = p.bus("spicc", -3, "hall", .2, hp=80)
    low_.arp("spicc", whole, ["b> . b b b> . b 1", "b> . b b b> 1 b 2"], .5, vel=.74, restart=False, hold=.6)
    low_.arp("spicc", whole, ["b> . b b b> . b 1", "b> . b b b> 1 b 2"], .5, vel=.6, restart=False, hold=.6, oct=1)
    bows = p.bus("violins", -2, "wide", .35, hp=180)
    bows.play("violins", "G5:1 F5:.5 Eb5 D5:1 C5 | C5:1 Ab4 F4:2 | F5:1 Eb5:.5 D5 C5:1 Ab4 | B4:1 D5 G5:2' | G5:1 F5:.5 Eb5 D5:1 C5 | Eb5:1 C5 Ab4:2 | Ab4:1 C5 F5 D5 | C5:4' |", 12, .66)
    bows.play("violins", "G4:4 | Bb4:4 | C5:2 Eb5 | D5:4' | Eb5:4 | G5:3 Bb5:1 | Ab5:2 F5 | D5:4' |", 20, .72)
    bows.play("violins", "G5:1 F5:.5 Eb5 D5:1 C5 | C5:1 Ab4 F4:2 | F5:1 Eb5:.5 D5 C5:1 Ab5 | G5:1 F5 D5:2' | G5:1 F5:.5 Eb5 D5:1 C5 | Eb5:1 C5 Ab5:2 | Ab5:1 G5 F5 D5 | C5:4' |", 32, .78)
    p.bus("violas", -6, "wide", .3, hp=130).pad("violas", whole, vel=.6, dyn=[(0, .4), (12, .8), (20, 1.1), (28, .4), (32, 1), (40, .5)])
    p.bus("bass", -5, "hall", .08, lp=700).bass("basses", whole, "R>:1.5 R:.5 R:1 5:1", vel=.74, low=26)
    iron = p.bus("hammer", -2, "metal", .4, crest=13)
    iron.beat("anvil@52", ["X...............", "X.......x......."], 0, 20, step=.25, vel=.85, pan=.1)
    iron.beat("anvil@52", ["X...............", "X.......x......."], 28, 12, step=.25, vel=.95, pan=.1)
    iron.beat("clank@45", ["X.......x.......", "X.......x.....x."], step=.25, vel=.8, pan=-.2)
    iron.beat("anvil@64", ["........o...o...", "......o.....o..."], 12, 8, step=.25, vel=.5, pan=.5)
    drums = p.bus("drums", 0, "hall", .25, crest=12)
    drums.beat("taiko@31", ["X.....x.X.......", "X.....x.X...x.x."], step=.25, vel=.92, dyn=[(0, .8), (4, 1), (20, .6), (28, .9), (32, 1.1), (40, .9)])
    drums.beat("taiko@38", ["....x.....x.x...", "....x..x..x.x.xx"], 4, 16, step=.25, vel=.72, spread=.4)
    drums.beat("taiko@38", ["....x.....x.x...", "....x..x..x.x.xx"], 28, 12, step=.25, vel=.8, spread=.4)
    drums.beat("snare", ["x..xx.x.x..xx.rr", "x..xx.x.x.x.xxrr"], 4, 16, step=.25, vel=.5)
    drums.beat("snare", ["x...x...x..xx.r."], 20, 8, step=.25, vel=.34)
    drums.beat("snare", ["x..xx.x.x..xx.rr", "x..xx.x.x.x.xxrr"], 32, 8, step=.25, vel=.62)
    fx = p.bus("fx", -9, "hall", .3)

    for bar in (4, 20, 32):
        fx.hit("crash", bar, 0, 60, .8, -.2)

    fx.hit("swell", 20, 0, 60, .7, .2, 2.0).hit("swell", 32, 0, 60, .9, .2, 2.2)
    return p


@piece("boss_crab", "F# phrygian", "the mother of the cliff")
def boss_crab():
    """Five beats, uneven, like something with too many legs. Stone on stone, bones, low brass that slides. For eight bars she is only somebody's mother."""
    p = Piece("boss_crab", 156, 5, 44, loudness=-15, human=.006, glue=.45, drive=.35, ceiling=-2.4)
    vamp = "F#m | F#m | G/F# | F#m"
    part = "F#m | F#m | G/F# | F#m | Bm | D | C#dim | C#7b9"
    tender = "Bm9 | F#m7 | Gmaj7 | D/F# | Em9 | Bm/D | Gmaj7 | C#7sus4"
    whole = p.set(" | ".join((vamp, part, part, tender, vamp, part, vamp)), 4, 50, 72)
    stones = p.bus("stones", -3, "plaza", .3, crest=13)
    stones.beat("bone@69", ["X..x..x.x.", "X..x.x..xx"], step=.5, vel=.72, pan=-.45)
    stones.beat("bone@61", ["..x..x.x..", "..x.x..x.x"], step=.5, vel=.66, pan=.45)
    stones.beat("clank@50", ["X.....x...", "X...x.x..."], step=.5, vel=.6, pan=.1, dyn=[(0, 1), (19.9, 1), (20, .1), (27.9, .1), (28, 1), (44, 1)])
    stones.play("stone_bar", "F#3:1.5 F#3 G3:1 F#3 | F#3:1.5 C#4 A3:1 G3 |", 4, .7, times=8)
    stones.play("stone_bar", "F#3:1.5 F#3 G3:1 F#3 | F#3:1.5 C#4 A3:1 G3 |", 28, .74, times=8)
    beast = VOICES["trombones"].but(glide=.14, scoop=70, growl=4)
    brass = p.bus("brass", 0, "hall", .28)
    low_line = "F#2:3 G2:2~ | C#3:2 C3:3~ | F#2:3 A2:2~ | G2:2 F#2:3' | B2:3 D3:2~ | F#3:2 D3:3~ | G3:3 E3:2~ | C#3:2 E#2:3' |"
    brass.play(beast, low_line, 4, .8)
    brass.play(beast, low_line, 12, .84)
    brass.play(beast, low_line, 32, .92)
    brass.play("horns", "r:5 | F#4:2 G4:3 | r:5 | E4:2 F#4:3' | B3:3 D4:2 | F#4:2 A4:3 | G4:3 E4:2 | F4:5' |", 12, .78)
    brass.play("horns", "r:5 | F#4:2 G4:3 | r:5 | E4:2 F#4:3' | B3:3 D4:2 | F#4:2 A4:3 | G4:3 E4:2 | F4:5' |", 32, .88)
    bows = p.bus("violins", -2, "wide", .38, hp=180)
    cry = VOICES["violins"].but(glide=.18, attack=.05, scoop=90)
    bows.play(cry, "C#5:3 D5:2~ | F#5:5~ | C#5:3 D5:2~ | G5:2 F#5:3' | D5:3 F#5:2 | A5:2 F#5:3 | G5:3 Bb5:2~ | B5:5' |", 12, .72)
    bows.play(cry, "C#5:3 D5:2~ | F#5:5~ | C#5:3 D5:2~ | G5:2 F#5:3' | D5:3 F#5:2 | A5:2 F#5:3 | G5:3 Bb5:2~ | B5:5' |", 32, .82)
    soft = p.bus("cello", 1, "wide", .42)
    # The third phrase of the song, as something that has eggs to guard would have it.
    soft.play("cello", "F#3:2 B3:3 | C#4:1.5 D4:.5 C#4:3 | B3:1 A3 F#3:3 | A3:5' | B3:2 E4:3 | F#4:1.5 G4:.5 F#4:3 | E4:1 D4 B3:3 | C#4:5' |", 20, .72)
    p.bus("sordino", -3, "wide", .45, hp=110).pad("sordino", p.set(tender, 4, 52, 74, wrap=False), 20, .56, dyn=[(0, .6), (5, 1.1), (8, .7)])
    p.bus("violas", -5, "wide", .3, hp=130).pad("violas", whole, vel=.6, dyn=[(0, .4), (12, 1), (19.5, 1), (20, .02), (28, .02), (29, .5), (32, 1.1), (40, .4), (44, .4)])
    legs = p.bus("spicc", -3, "hall", .2, hp=80)
    legs.arp("spicc", whole, ["b> b b b> b b b> b b> b", "b> b b b> b b> b b b> 1"], .5, vel=.7, restart=False, hold=.6, dyn=[(0, .8), (19.9, 1), (20, .25), (27, .3), (28, .9), (44, .8)])
    p.bus("bass", -5, "hall", .08, lp=700).bass("basses", whole, "R>:1.5 R:1.5 R:2", vel=.74, low=28)
    drums = p.bus("drums", 0, "cathedral", .22, crest=12)
    drums.beat("taiko@30", ["X..X..x.x.", "X..X.x..X."], step=.5, vel=.92, dyn=[(0, .8), (4, 1), (19.9, 1), (20, .35), (27, .4), (28, 1), (32, 1.1), (44, .8)])
    drums.beat("taiko@39", [".x..x.x.xx", "..x.x..xxx"], 4, 16, step=.5, vel=.72, spread=.6)
    drums.beat("taiko@39", [".x..x.x.xx", "..x.x..xxx"], 28, 16, step=.5, vel=.8, spread=.6)
    fx = p.bus("fx", -8, "cathedral", .35)

    for bar in (4, 12, 32):
        fx.hit("gong", bar, 0, 36, .8)

    fx.hit("swell", 12, 0, 60, .7, 0, 2).hit("swell", 32, 0, 60, .9, 0, 2.4).hit("crash", 32, 0, 60, .8)
    p.bus("iron", -12, "deep", .5).texture(lambda s, r: bowed_metal(s, 54, r, .05, 8, .6))
    return p


@piece("boss_warden", "B locrian", "the Warden")
def boss_warden():
    """A machine for keeping people. Its wheels turn in sixteenths, its shears fall five, five and six; the waltz of the woman who built it is somewhere inside, in iron."""
    p = Piece("boss_warden", 128, 4, 44, loudness=-15, human=.003, glue=.5, drive=.4, ceiling=-2.4)
    vamp = "Bm | Bm | C/B | Bm"
    part = "Bm | Bm | C/B | F/B | Gm | Gm | Em7b5 | F#7b9"
    waltz = "Em | B/D# | Am/C | B7 | Em | C | F#m7b5 | F#7b9"
    whole = p.set(" | ".join((vamp, part, part, waltz, vamp, part, vamp)), 4, 50, 73)
    wheels = p.bus("wheels", -2, "metal", .22, drive=.35, hp=70)
    wheels.arp("pulse", whole, ["b b^ b 1 b b^ 2 b b b^ b 1 b 3 2 1"], .25, vel=.66, restart=False, hold=.7, spread=.5)
    wheels.sweep((0, 700), (4, 1600), (11.5, 3600), (12, 1100), (19.5, 4200), (20, 600), (28, 900), (31.5, 5000), (32, 1800), (40, 3200), (44, 700))
    shears = p.bus("shears", -2, "metal", .4, crest=13)
    shears.beat("clank@52", ["X....X....X.....", "X....X....X..x.."], step=.25, vel=.85, pan=-.2, dyn=[(0, .8), (4, 1), (20, .4), (28, 1), (44, .8)])
    shears.beat("anvil@66", ["..o....o....o...", "..o....o....o.oo"], 12, 8, step=.25, vel=.55, pan=.55)
    shears.beat("anvil@66", ["..o....o....o...", "..o....o....o.oo"], 32, 8, step=.25, vel=.6, pan=.55)
    shears.beat("anvil@47", ["X...............", "................"], step=.25, vel=.9, pan=.1)
    brass = p.bus("brass", 0, "hall", .3)
    line_ = "B2:1.25>s B2:1.25>s C3:1.5> | B2:1.25>s D3:1.25>s F3:1.5> | C3:1.25>s C3:1.25>s E3:1.5> | F3:2 E3:1 C3' | G2:1.25>s G2:1.25>s Bb2:1.5> | D3:1.25>s D3:1.25>s G3:1.5> | E3:2 G3:1 Bb3 | A#3:2 F#3' |"
    brass.play("trombones", line_, 4, .8)
    brass.play("trombones", line_, 12, .84)
    brass.play("trombones", line_, 32, .92)
    brass.play("horns", "F#4:4 | F4:4 | G4:3 E4:1 | F4:4' | Bb4:4 | G4:3 D4:1 | E4:2 G4 | F#4:4' |", 12, .76)
    brass.play("horns", "F#4:4 | F4:4 | G4:3 E4:1 | F4:4' | Bb4:4 | G4:3 D4:1 | E4:2 G4 | F#4:4' |", 32, .86)
    # Her waltz, three over four, in the wrong place.
    waltzing = p.bus("waltz", 0, "metal", .4)
    waltzing.play("violins", "B4:2 E5:1 D#5 | D#5:1- B4 C5:2 | A4:1 r:3 | A4:2 D5:1 C5 | C5:1- A4 B4:2 | G4:1 r:3 | E5:2 G5:1 F#5 | F#5:1- D#5 A#4:2' |", 20, .72)
    waltzing.play("celesta", "B5:2 E6:1 D#6 | r:1 B5 C6:2 | A5:1 r:3 | A5:2 D6:1 C6 | r:1 A5 B5:2 | G5:1 r:3 | E6:2 G6:1 F#6 | r:1 D#6 A#5:2 |", 20, .5)
    bows = p.bus("violins", -3, "wide", .35, hp=200)
    bows.play("spicc_high", "B5:.25 C6 B5 A#5 B5 C6 B5 A#5 B5 C6 B5 A#5 B5 F5 A#5 B5 | F5 F#5 F5 E5 F5 F#5 F5 E5 F5 F#5 F5 E5 F5 B4 E5 F5 |", 12, .6, times=4)
    bows.play("spicc_high", "B5:.25 C6 B5 A#5 B5 C6 B5 A#5 B5 C6 B5 A#5 B5 F5 A#5 B5 | F5 F#5 F5 E5 F5 F#5 F5 E5 F5 F#5 F5 E5 F5 B4 E5 F5 |", 32, .68, times=4)
    p.bus("cold", -6, "metal", .4, hp=110).pad("cold", whole, vel=.6, dyn=[(0, .5), (12, .9), (20, 1.1), (28, .5), (32, 1.1), (44, .5)]).sweep((0, 800), (12, 2600), (20, 1500), (27, 5000), (32, 3000), (44, 800))
    p.bus("bass", -4, "hall", .06, lp=800, drive=.3).bass("sub", whole, "R>:1.25 R:1.25 R:1.5", vel=.8, low=28)
    drums = p.bus("drums", 0, "hall", .22, crest=12)
    drums.beat("taiko@31", ["X....X....X.....", "X....X....X..x.x"], step=.25, vel=.92, dyn=[(0, .8), (4, 1), (20, .5), (28, .9), (32, 1.1), (44, .8)])
    drums.beat("boom@28", ["X...............", "X.......x......."], step=.25, vel=.8)
    drums.beat("snare", ["....X.......X...", "....X.......X.rr"], 4, 16, step=.25, vel=.6)
    drums.beat("snare", ["....X.......X...", "....X.......X.rr"], 28, 16, step=.25, vel=.66)
    drums.beat("tick@60", "xoooxoooxoooxooo", step=.25, vel=.6, pan=.3, human=.001)
    fx = p.bus("fx", -8, "metal", .35)

    for bar in (4, 12, 32):
        fx.hit("crash", bar, 0, 60, .75, .2)

    fx.hit("swell", 20, 0, 60, .7, 0, 1.8).hit("swell", 32, 0, 60, .9, 0, 2.6)
    return p


@piece("jorin_1", "D minor (126)", "the duel, first part: the hunter")
def jorin_1():
    """He knows every step you make. Quick hands on a frame drum, a reed that bends, low bows; and he hums while he fights, and hums it wrong."""
    p = Piece("jorin_1", 126, 4, 40, loudness=-15, human=.005, glue=.45, drive=.35, ceiling=-2.4)
    vamp = "Dm | Dm | Eb/D | Dm"
    part = "Dm | Dm:2 C:2 | F | Dm7b5 | Dm | Eb | Gm:2 Ab:2 | Dm"
    wrong = "Dm | Dm7b5 | Dm7b5 | Ab/D | Dm | Eb | Abmaj7 | Dm"
    whole = p.set(" | ".join((vamp, part, part, wrong, vamp, part)), 4, 52, 73)
    low_ = p.bus("spicc", -2, "hall", .2, hp=80)
    low_.arp("spicc", whole, ["b> b 2 b> b 1 b> b b> b 2 b> 1 b 2 1", "b> b 2 b> b 1 b> b b> 3 2 b> 1 2 b 1"], .25, vel=.66, restart=False, hold=.8, dyn=[(0, .8), (4, 1), (20, .35), (27, .5), (28, 1), (40, .9)])
    reed_ = p.bus("duduk", 0, "wide", .35, pan=.05)
    cutting = "D4:.5 Eb4 D4 A3 D4:1.5~ F4:.5 | E4:.5 D4 C4 A3 C4:2 | F4:1 A4:.5 G4 F4:1 E4 | F4:.5 D4 Ab3:1 D4:2' | A4:1.5~ Bb4:.5 A4 F4 D4:1 | Eb4:.5 F4 G4 Bb4 G4:2 | Bb4:.5 A4 G4 F4 Eb4:1 C4 | D4:4' |"
    reed_.play("duduk", cutting, 4, .76)
    reed_.play("duduk", cutting, 32, .84)
    brass = p.bus("brass", -1, "wide", .3)
    second = " D3+A3:1.5>s D3+A3:.5s r:2 | Eb3+Bb3:1s r Eb3+G3:2 | G2+D3:1.5>s G2+D3:.5s Ab2+Eb3:2 | D3+A3:3 r:1 |"
    brass.play("horns", "A3:1.5 D4:.5 C4 A3 G3:1 | F3:1 A3 G3:2' | A3:1.5 C4:.5 F4:1 C4 | Ab3:3 F3:1' | A3:1.5 D4:.5 E4 F4 E4:1 | G4:1.5 F4:.5 Eb4:1 Bb3 | Bb3:1 D4 C4 Eb4 | D4:4' |", 12, .8)
    brass.play("trombones", "D3+A3:1.5>s D3+A3:.5s r:2 | D3+A3:1s r C3+G3:2 | F2+C3:1.5>s F2+C3:.5s r:2 | D3+Ab3:3 r:1 |" + second, 12, .76)
    brass.play("trombones", "D3+A3:1.5>s D3+A3:.5s r:2 | D3+A3:1s r C3+G3:2 | F2+C3:1.5>s F2+C3:.5s r:2 | D3+Ab3:3 r:1 |" + second, 32, .86)
    # He sings it. Nobody has told him.
    his = p.bus("man", 1, "cathedral", .5, pan=-.1)
    his.play("man", "A3:2 D4 | C4:1 Ab3 G3:2~ | F3:2 Gb3 | Ab3:4' | A3:2 D4 | Eb4:1 F4 Eb4:2 | D4:1 C4 Ab3:2~ | D3:4' |", 20, .7)
    men_ = p.bus("men", -4, "cathedral", .5)
    men_.pad("men", p.set(wrong, 3, 48, 66, wrap=False), 20, .55, dyn=[(0, .4), (6, 1.1), (8, .8)])
    men_.pad("men", p.set(part, 3, 48, 66, wrap=False), 32, .62)
    bows = p.bus("violins", -2, "wide", .36, hp=180)
    bows.play("violins", "A5:1 F5 D5 F5 | E5:2 C5:1 E5 | F5:1 A5 C6:2 | Ab5:3 F5:1' | D6:1.5 C6:.5 A5:1 F5 | G5:2 Eb5 | D5:1 G5 Eb5 C6 | A5:4' |", 32, .72)
    bows.play("violins", "D5:4~ | D5:4 | F5:4 | Ab5:4' | A5:4 | G5:4 | Eb5:4 | D5:4' |", 20, .45)
    bows.pad("violas", whole, vel=.56, dyn=[(0, .4), (12, .9), (20, .5), (28, .4), (32, 1.1), (40, .5)])
    p.bus("bass", -5, "hall", .08, lp=700).bass("basses", whole, "R>:1.5 R:.5 R:2", vel=.74, low=26)
    drums = p.bus("drums", 0, "hall", .22, crest=12)
    drums.beat("doum@38", ["X..x..X.x..x..x.", "X..x..X.x.xx..xx"], step=.25, vel=.78, pan=.15, dyn=[(0, .9), (4, 1), (20, .3), (28, 1), (40, 1)])
    drums.beat("tek@49", ["..o.xo.o..o.xoxo", "..o.xo.oo.o.xoxx"], step=.25, vel=.62, pan=-.25, dyn=[(0, .8), (4, 1), (20, .3), (28, 1), (40, 1)])
    drums.beat("taiko@31", ["X.......X.......", "X.........x....."], step=.25, vel=.9, dyn=[(0, .9), (20, .5), (28, 1), (40, 1)])
    drums.beat("taiko@40", ["......x.....x.x.", "......x..x..x.xx"], 12, 8, step=.25, vel=.74, spread=.5)
    drums.beat("taiko@40", ["......x.....x.x.", "......x..x..x.xx"], 32, 8, step=.25, vel=.8, spread=.5)
    ring = p.bus("ring", -9, "metal", .5)
    # The ring of his blade: round once a bar.
    ring.texture(lambda s, r: bowed_metal(s, 62, r, .003, 6, 1.0))
    fx = p.bus("fx", -9, "hall", .3)

    for bar in (4, 12, 32):
        fx.hit("crash", bar, 0, 60, .75, .2)

    fx.hit("swell", 12, 0, 60, .6, 0, 1.9).hit("swell", 32, 0, 60, .9, 0, 2.8).hit("gong", 20, 0, 38, .7)
    return p


@piece("jorin_2", "D (63: half of 126)", "the duel, second part: silence")
def jorin_2():
    """No Force, no blades, no music. Two people breathing; a heart; once a child, far away, who does not know the end of the song."""
    p = Piece("jorin_2", 63, 4, 20, loudness=-29, human=.03, ceiling=-6, quality=0.0, contour=[(0, -2), (8, 0), (12, 1), (20, -2)])
    beat = p.bus("heart", 0, "room", .15)
    beat.beat("heart", ["X...X...", "X...X...", "X...X...", "X...x..."], step=.5, vel=.75, human=.012)
    from .instruments import inhale
    air_ = p.bus("breath", 0, "room", .2)

    for bar in range(0, 20):
        # In, and out again longer; two people, never together.
        side, first = (-.35, .2) if bar % 2 == 0 else (.4, 1.1)
        rng = air_.rng
        air_.add(p.at(bar * 4 + first), inhale(.8 + .15 * rng.random(), rng, .95 if bar % 2 else 1.1), .9, side)
        air_.add(p.at(bar * 4 + first + 1.15), inhale(1.3 + .2 * rng.random(), rng, .7 if bar % 2 else .85)[::-1], .75, side)

    p.bus("sub", -5, "deep", .4).play("sub", "D2:4~ | D2:4 | D2:4 | D2:4 |", 0, .4, times=5)
    child = p.bus("child", -3, "deep", 1.0, pan=.15, dry=.35)
    child.play("child", "A4:1 D5 C5:.5 A4 G4:1~ | G4:3' r:1 |", 6, .4)
    child.play("child", "F4:1 G4 A4:2~ | A4:3' r:1 |", 12, .4)
    child.play("child", "A4:1 D5 E5:.5 F5 E5:1~ | E5:3' r:1 |", 16, .4)
    p.bus("glass", -8, "deep", .9).play("glass", "r:4 | r:4 | D5:4~ | D5:4' | r:4 | r:4 | r:4 | r:4 | A4:4~ | A4:4' | r:4 | r:4 | r:4 | r:4 | Eb5:4~ | D5:4' | r:4 | r:4 | r:4 | r:4 |", 0, .35)
    p.bus("fog", -7, "wide", .2).texture(lambda s, r: air(s, r, 90, 700, .1, 1.0))
    return p


@piece("jorin_3", "D minor to D major (126)", "the duel, third part: the tide")
def jorin_3():
    """The pillars ring, the ground rises and sinks. All of it together now: five stones, the bows, the brass, the voices; and the song goes on after the note it always broke off at."""
    p = Piece("jorin_3", 126, 4, 52, loudness=-14.5, human=.006, glue=.45, drive=.4, ceiling=-2.4,
              contour=[(0, -1), (4, -.5), (20, 0), (21, -4), (27, -2.5), (28.5, 0), (36, .8), (44, 1), (51, 0), (52, -1)])
    vamp = "Dm | Dm | Bb/D | C/D"
    slow = "Dm:2 Bb:2 | F:2 C:2 | Bb:2 C:2 | F:2 A/E:2 | Dm:2 Bb:2 | C:2 Am:2 | Gm:2 F/A:2 | Bb:2 A7sus4:2"
    answer = "Dm | C/E | F | Dm7b5 | Bb | Gm | A7sus4 | A7"
    quiet = "Dm9 | F/C | Bbmaj7 | F/A | Gm9 | Am7 | Bbmaj7 | A7sus4:2 A7:2"
    bright = "D:2 G:2 | D/F#:2 A:2 | Bm:2 A/C#:2 | D:2 A/C#:2 | Bm:2 G:2 | A:2 F#m:2 | Em7:2 D/F#:2 | G:2 A7sus4:2"
    whole = p.set(" | ".join((vamp, slow, answer, quiet, slow, bright, "Dm | Dm | Bb/D | C/D", "Dm | C/D | Bb/D | A7sus4/D")), 4, 52, 75)
    pillars = p.bus("pillars", -4, "deep", .35, echo=(.75, .4, .25))
    five = ["D4", "A4", "F4", "C5", "G4", "A4", "D5", "F4", "C4", "G4", "A4", "D4"]
    pillars.play("stone_bar", " ".join(f"{five[i % 12]}:.75{'(' if i % 3 else '>'}" for i in range(16)), 0, .66, times=9 + 3, even=True)
    pillars.play("stone_bar", " ".join(f"{five[i % 12]}:.75{'(' if i % 3 else '>'}" for i in range(16)), 44, .62, times=2, even=True)
    low_ = p.bus("spicc", -3, "hall", .18, hp=80)
    low_.arp("spicc", whole, ["b> b 1 b 2 b 1 b b> b 1 b 3 b 2 b"], .25, vel=.66, restart=False, hold=.8, dyn=[(0, .7), (4, 1), (19.9, 1), (20, .02), (26, .1), (28, 1), (52, .8)])
    brass = p.bus("brass", 0, "wide", .3)
    brass.play("horns", SLOW, 4, .8)
    brass.play("trombones", "D3:2 D3 | E3:1 E3 C3:2 | F3:2 A3:1 F3 | D3:2 Ab3 | Bb2:2 D3:1 F3 | G3:2 Bb3 | A3:2 G3 | A3:2 C#3' |", 12, .82)
    # What he answers: his version, thrown at yours.
    brass.play("horns", "A3:1.5 D4:.5 C4 Ab3 G3:1 | C4:1.5 E4:.5 G4:2 | F4:1 Gb4 Ab4:2~ | Ab4:4' | D4:1.5 F4:.5 Bb4 A4 F4:1 | G4:1.5 Bb4:.5 D5:2 | E4:2 G4 | E4:2 C#4' |", 12, .84)
    brass.play("horns", SLOW, 28, .92)
    brass.play("trombones", "D3+A3:2 Bb2+F3 | F2+C3:2 C3+G3 | Bb2+F3:2 C3+G3 | F2+C3:2 E3+A3 | D3+A3:2 Bb2+F3 | C3+G3:2 A2+E3 | G2+D3:2 A2+F3 | Bb2+F3:2 A2+E3 |", 28, .86)
    brass.play("trombones", "D3+A3:2 G2+D3 | F#2+D3:2 A2+E3 | B2+F#3:2 C#3+A3 | D3+A3:2 C#3+A3 | B2+F#3:2 G2+D3 | A2+E3:2 F#2+C#3 | E2+B2:2 F#2+D3 | G2+D3:2 A2+E3 |", 36, .86)
    brass.play("trumpet", "A4:2 D5 | C#5:1 A4 G4:2 | F#4:2 G4 | A4:4' | A4:2 D5 | E5:1 F#5 E5:2 | D5:1 C#5 A4:2 | D5:4' |", 36, .8)
    bows = p.bus("violins", -1, "wide", .35, hp=180)
    bows.play("violins", "D5:1 F5 A5 F5 | G5:2 E5:1 C5 | A5:1.5 G5:.5 F5:1 C5 | F5:3 Ab5:1 | F5:1 D5 Bb4 D5 | G5:1 Bb5 D6:2 | C#6:2 A5 | E5:1 G5 C#6:2' |", 12, .74)
    bows.play("violins", SLOW, 28, .84, oct=1)
    bows.play("violins", "A5:2 D6 | C#6:1 A5 G5:2 | F#5:2 G5 | A5:4' | A5:2 D6 | E6:1 F#6 E6:2 | D6:1 C#6 A5:2 | D6:4' |", 36, .88)
    bows.play("violas", "F4:2 D4 | C4:1 F4 E4:2 | D4:1 F4 E4 G4 | C5:2 C#5 | A4:2 F4 | G4:2 C5 | Bb4:2 A4 | D4:2 E4' |", 28, .7)
    bows.play("violas", "F#4:2 G4 | A4:1 F#4 E4:2 | D4:1 F#4 E4 C#4 | F#4:2 E4 | F#4:2 G4 | A4:2 C#5 | B4:2 A4 | G4:2 E4' |", 36, .7)
    voices = p.bus("voices", -1, "cathedral", .5)
    voices.play("women", SLOW, 28, .84)
    voices.play("men", SLOW, 28, .8, oct=-1)
    voices.play("women", "A4:2 D5 | C#5:1 A4 G4:2 | F#4:2 G4 | A4:4' | A4:2 D5 | E5:1 F#5 E5:2 | D5:1 C#5 A4:2 | D5:4~ | D5:4' |", 36, .9)
    voices.pad("men", p.set(bright, 3, 45, 64, wrap=False), 36, .7)
    still = p.bus("child", 1, "cathedral", .5, pan=.05)
    still.play("child", SLOW, 20, .55, breathe=True)
    harp = p.bus("harp", -3, "wide", .4, pan=-.3)
    harp.arp("harp", p.set(quiet, 4, 52, 74, wrap=False), "b 1 2 3 1^ 3 2 1", .5, 20, .52)
    p.bus("sordino", -4, "wide", .45, hp=100).pad("sordino", p.set(quiet, 4, 52, 74, wrap=False), 20, .5, dyn=[(0, .4), (6, 1), (8, 1.3)])
    p.bus("bass", -5, "hall", .08, lp=700).bass("basses", whole, "R>:1 R:1", vel=.76, low=26, dyn=[(0, .8), (19.9, 1), (20, .25), (26, .4), (28, 1), (52, .9)])
    drums = p.bus("drums", 0, "hall", .24, crest=12)
    hold = [(0, .8), (4, 1), (19.9, 1), (20, .02), (25.9, .05), (26, .4), (28, 1.05), (44, 1), (52, .8)]
    drums.beat("taiko@31", ["X..x..x.X.......", "X..x..x.X..x..x."], step=.25, vel=.92, dyn=hold)
    drums.beat("taiko@38", ["....x.....x.x.x.", "..x.x...x.x.x.xx"], step=.25, vel=.74, spread=.5, dyn=hold)
    drums.beat("doum@41", ["X.xX..x.X.xX.x.x", "X.xX..x.X.xX.xxx"], step=.25, vel=.6, pan=.25, dyn=hold)
    drums.beat("snare", ["....X..o....X.oo", "....X..o....X.rr"], 28, 16, step=.25, vel=.62)
    fx = p.bus("fx", -7, "cathedral", .3)

    for bar in (4, 28, 36):
        fx.hit("crash", bar, 0, 60, .9, .2)

    fx.hit("gong", 20, 0, 38, .8).hit("gong", 28, 0, 38, .8).hit("swell", 28, 0, 60, 1, 0, 3.4).hit("swell", 36, 0, 60, .9, 0, 1.9).hit("swell", 12, 0, 60, .6, 0, 1.6)
    bells = p.bus("bell", -4, "cathedral", .5)

    for bar in range(28, 45, 2):
        bells.hit("tide_bell" if bar < 36 else "clear_bell", bar, 0, 62 if bar % 4 == 0 else 57, .8, .2)

    p.bus("singer", -7, "deep", .6).play(VOICES["stone"].but(glide=.5, players=3), "D2:4~ | A2:4~ | G2:4 | F2:4' | Bb2:4~ | A2:4 | G2:4 | A2:4' |", 20, .7)
    return p
