"""Phase 34: what lies over things when they are serious: before a fight, before a great danger, and when there is nothing to be said."""

from .instruments import air, bowed_metal
from .mix import Piece
from .themes import piece


@piece("omen", "C minor", "a threat, eye to eye, before the first stroke")
def omen():
    """Nothing has happened yet. A heart, a low note that will not settle, and the iron tune of the fort, so slow that one hears it only afterwards."""
    p = Piece("omen", 66, 4, 24, loudness=-18.5, human=.01, glue=.2, contour=[(0, -2), (8, 0), (15, 1.5), (16, -1), (21, 1.5), (24, -2)])
    vamp = "Cm | Cm | Db/C | Cm"
    dark = "Cm | Ab/C | Fm/C | Db/C"
    close = "Cm | Cdim | Db/C | G7b9/B"
    whole = p.set(" | ".join((vamp, dark, vamp, close, dark, close)), 4, 48, 69)
    p.bus("sub", -5, "wide", .1).play("sub", "C2:4~ | C2:4 | Db2:4~ | C2:4 |", 0, .6, times=6)
    low_ = p.bus("low", -3, "wide", .3, hp=30)
    low_.play("basses", "C2:4 | C2:4 | Db2:4 | C2:4 |", 0, .5, times=6, dyn=[(0, .8), (8, 1), (15, 1.25), (16, .8), (23, 1.2)])
    beat_ = p.bus("heart", -3, "deep", .15)
    beat_.beat("heart", ["X...X...", "X...X..."], 0, 24, step=.5, vel=.72, human=.002, dyn=[(0, .6), (8, .85), (15, 1.1), (16, .7), (23, 1.1)])
    drums = p.bus("drums", -6, "deep", .6, crest=14)
    drums.beat("boom@29", ["X.......", "........", "......x.", "........"], 0, 24, step=.5, vel=.72)
    drums.beat("taiko@31", ["........", "......xX", "........", "....x.xX"], 8, 16, step=.5, vel=.6, spread=.4)
    cold = p.bus("cold", -7, "metal", .5, hp=70)
    cold.pad("cold", whole, vel=.5, dyn=[(0, .5), (8, .8), (15, 1.2), (16, .5), (23, 1.2)])
    cold.sweep((0, 420), (8, 800), (15, 2200), (16, 500), (22, 2400), (24, 420))
    # The bows shiver, close to each other, and come nearer.
    bows = p.bus("bows", -5, "wide", .45, hp=110)
    bows.pad("sordino", whole, vel=.5, which=(0, 1, 2), dyn=[(0, .1), (4, .7), (12, 1), (15, 1.3), (16, .5), (23, 1.3)])
    high_ = p.bus("high", -8, "cathedral", .6, hp=400)
    high_.play("harmonics", "G5:4~ | G5:4 | Ab5:4 | G5:4 | r:4 | r:4 | G5:4~ | Gb5:4 |", 8, .45)
    high_.play("harmonics", "G5:4 | Ab5:4 | G5:4 | F#5:4 |", 20, .5, dyn=[(0, .6), (4, 1.2)])
    # The iron tune at half its pace, first in the wood, then in the brass.
    iron = p.bus("tune", -2, "wide", .4, pan=-.1)
    iron.play("celli", "C3:3 C3:1 | Eb3:2 G3 | Ab3:3 G3:1 | F3:4' |", 4, .5)
    iron.play("tubas", "C3:3 C3:1 | Eb3:2 G3 | Ab3:3 G3:1 | F3:4' |", 12, .46, dyn=[(0, .7), (4, 1.2)])
    iron.play("trombones", "C3:3 C3:1 | Eb3:2 G3 | C4:3 Bb3:1 | Ab3:4' |", 16, .4, dyn=[(0, .6), (4, 1.1)])
    iron.play("trombones", "D3+F3:4 | D3+Ab3:4 | Db3+Ab3:4 | B2+F3:4' |", 20, .42, dyn=[(0, .7), (4, 1.3)])
    bars_ = p.bus("bars", -7, "deep", .8)
    bars_.texture(lambda s, r: bowed_metal(s, 48, r, .03, 9, .18), 0, 8)
    bars_.texture(lambda s, r: bowed_metal(s, 55, r, .04, 9, .22), 10, 7)
    bars_.texture(lambda s, r: bowed_metal(s, 49, r, .035, 9, .2), 18, 6)
    clang = p.bus("clang", -12, "metal", .8, pan=.3, crest=14)
    clang.hit("anvil", 3, 2, 48, .4, .3).hit("clank", 9, 3, 50, .4, -.4).hit("anvil", 13, 2, 46, .45, .4).hit("clank", 19, 3, 50, .4, -.3)
    clang.hit("swell", 16, 0, 55, .45, .2, 3.0).hit("swell", 23, 3.8, 55, .5, -.2, 3.0)
    p.bus("air", -15, "metal", .3).texture(lambda s, r: air(s, r, 90, 700, .1, .9))
    return p


#: A third of the lullaby's way up, and no further: what everybody hums who has work to do.
RESOLVE = "D4:2 G4:1 F4 | D4:3 C4:1 | Bb3:2 C4:1 D4 | A3:4' | D4:2 G4:1 A4 | Bb4:2 A4:1 F4 | G4:1.5 F4:.5 E4:1 C#4 | D4:4' |"
RESOLVE_CHORDS = "Dm | Bb/D | Gm7 | A7sus4:2 A7:2 | Dm/F | Gm | Em7b5:2 A7:2 | Dm"
WAIT = "F4:3 E4:1 | D4:2 A3 | Bb3:3 A3:1 | G3:4' | Bb4:2 A4:1 G4 | F4:2 D4 | E4:3 F4:1 | E4:4' |"
WAIT_CHORDS = "Bbmaj7 | Dm/A | Gm9 | C7sus4 | Gm/Bb | Dm/A | Asus4 | A7"


@piece("vigil", "D minor", "a serious day: everybody makes ready")
def vigil():
    """Low strings that keep walking, a drum under a cloth, a horn with a tune that never gets all the way up. No sorrow in it and no holiday either."""
    p = Piece("vigil", 80, 4, 36, loudness=-19, human=.012, contour=[(0, -2), (4, 0), (12, .5), (20, 1.5), (28, -.5), (36, -2)])
    vamp = "Dm | Dm | Bb/D | A7sus4/D"
    whole = p.set(" | ".join((vamp, RESOLVE_CHORDS, WAIT_CHORDS, RESOLVE_CHORDS, WAIT_CHORDS)), 4, 50, 72)
    walk = p.bus("walk", -3, "hall", .25, hp=60)
    walk.arp("spicc", whole, ["b . 1 . b . 2 .", "b . 1 . b 2 1 ."], .5, vel=.42, restart=False, hold=.9, dyn=[(0, .7), (4, .9), (20, 1.2), (28, .8), (36, .6)])
    low_ = p.bus("low", -5, "wide", .2)
    low_.bass("celli", whole, "R:2 5:2", vel=.5, low=36, dyn=[(0, .6), (12, 1), (20, 1.15), (32, .8), (36, .6)])
    p.bus("sub", -10, "wide", .1).bass("sub", whole, "R", vel=.45, low=26)
    strings = p.bus("strings", -5, "wide", .5, hp=110)
    strings.pad("sordino", whole, vel=.5, dyn=[(0, .4), (4, .7), (12, 1), (20, 1.15), (28, .8), (36, .4)])
    horn = p.bus("horn", -2, "wide", .45, pan=-.15)
    horn.play("horn", RESOLVE, 4, .5, arc=.16)
    horn.play("horns", RESOLVE, 20, .52, arc=.16)
    bow = p.bus("cello", -1, "wide", .4, pan=.15)
    bow.play("cello", WAIT, 12, .56)
    bow.play("cello", "D3:4 | D3:2 C3 | Bb2:2 D3 | A2:4' | A3:2 D4 | D4:2 Bb3 | Bb3:2 A3 | A3:4' |", 20, .46)
    wood = p.bus("clarinet", -4, "hall", .4, pan=.2)
    wood.play("clarinet", WAIT, 28, .46)
    wood.play("clarinet", "r:4 | F4:2 G4 | D4:4' | r:2 E4:1 C#4 | r:4 | D5:2 C5 | Bb4:2 G4 | F4:4' |", 4, .36)
    keys = p.bus("piano", -5, "hall", .4, pan=-.1)
    keys.play("piano", "D3+A3:4 | r:4 | D3+Bb3:4 | D3+A3:4 |", 0, .42)
    keys.play("piano", "r:3 A4:1 | r:3 D5:1 | r:3 Bb4:1 | r:4 | r:3 D5:1 | r:3 A4:1 | r:3 E4:1 | r:4 |", 12, .36)
    keys.play("piano", "r:3 A4:1 | r:3 D5:1 | r:3 Bb4:1 | r:4 | r:3 D5:1 | r:3 A4:1 | r:3 E4:1 | r:4 |", 28, .34)
    drums = p.bus("drums", -6, "hall", .4, crest=14)
    drums.beat("taiko@34", ["X.....x.", "X......."], 0, 36, step=.5, vel=.5, dyn=[(0, .7), (4, .8), (20, 1.15), (28, .8), (36, .6)])
    drums.beat("brush", ["..o...o.", "..o..oo."], 4, 32, step=.5, vel=.4, pan=.2, dyn=[(0, .7), (16, 1), (32, .5)])
    p.bus("bell", -11, "cathedral", .7, pan=.35, dry=.5).hit("tide_bell", 0, 0, 50, .5).hit("tide_bell", 12, 0, 50, .4).hit("tide_bell", 28, 0, 50, .4)
    p.bus("sea", -16, "wide", .2).texture(lambda s, r: air(s, r, 100, 1300, .12, 1.0))
    return p


@piece("grave", "G minor", "what is hard to say, and hard to hear")
def grave():
    """A few notes on a piano, far apart; the strings wait below until they are finished. It asks nothing of anybody."""
    p = Piece("grave", 54, 4, 20, loudness=-20.5, human=.018, contour=[(0, -1.5), (6, 0), (12, 1.2), (16, 0), (20, -1.5)])
    one = "Gm9 | Ebmaj7/G | Cm9 | D7sus4:2 D7:2"
    two = "Gm | Eb | Cm7 | F7sus4:2 F:2 | Bb/D | Ebmaj7 | Am7b5 | D7sus4:2 D7:2"
    whole = p.set(" | ".join((one, two, one, "Ebmaj7 | Cm9 | Gm/D | D7sus4")), 4, 50, 72)
    keys = p.bus("piano", 0, "hall", .4, pan=-.05)
    keys.play("piano", "G3+D4:2 r:1 A4 | Bb4:3 r:1 | C4:1 G4 Eb5:2 | D5:4 | G3+D4:2 r:1 A4 | Bb4:2 G4:1 r | C4:2 G4:1 Bb4 | A4:4 | r:1 F4 Bb4 D5 | D5:2 G4 | r:2 C5:1 Eb5 | D5:4 |", 0, .42, arc=.18)
    keys.play("piano", "G3+D4:4 | r:2 Bb4:1 A4 | C4:2 G4:2 | F#4:4 | Eb3+Bb3:4 | r:2 G4:1 Eb4 | D3+Bb3:4 | r:4 |", 12, .38, arc=.18)
    strings = p.bus("strings", -3, "wide", .55, hp=90)
    strings.pad("sordino", whole, vel=.5, dyn=[(0, .4), (4, .8), (9, 1.2), (12, .9), (17, .8), (20, .4)])
    p.bus("warm", -9, "wide", .5, hp=70).pad("warm", whole, vel=.4)
    bow = p.bus("cello", -1, "wide", .45, pan=.12)
    bow.play("cello", "r:4 | r:4 | r:4 | r:2 D3:1 F#3 | G3:3 A3:1 | Bb3:2 G3 | Eb4:2 D4:1 C4 | C4:4' | D4:3 C4:1 | Bb3:2 G3 | C4:2 Eb4 | D4:4' | D4:2 Bb3 | G3:4' |", 0, .5, arc=.18)
    bow.play("cello", "Bb3:3 A3:1 | G3:2 Eb3 | D3:4~ | D3:4' |", 16, .44)
    p.bus("low", -8, "wide", .2).bass("celli", whole, "R", vel=.42, low=31, dyn=[(0, .4), (8, 1), (20, .4)])
    p.bus("high", -11, "cathedral", .6, hp=350).play("harmonics", "r:4 | r:4 | r:4 | r:4 | r:4 | r:4 | r:4 | r:4 | D6:4~ | D6:4 | C6:4 | D6:4 |", 0, .35)
    p.bus("room", -16, "hall", .1).texture(lambda s, r: air(s, r, 150, 1100, .1, .8))
    return p
