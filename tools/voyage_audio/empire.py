"""Phase 34: music of the garrison, the station and the lonely gauge; the ship in its fights."""

from .instruments import air, bowed_metal
from .mix import Piece
from .themes import WALTZ, WALTZ_CHORDS, piece


@piece("fort", "C phrygian", "the Customs Fort, unseen")
def fort():
    """Somebody else's boots. Plucked basses that stop to listen, iron ticking in the rain, a low clarinet; far off a child counts."""
    p = Piece("fort", 104, 4, 44, loudness=-19, human=.006, contour=[(0, -1), (12, 0), (24, 1), (28, -2), (36, .5), (44, -1)])
    one = "Cm | Cm | Db/C | Cm | Cm | Cm | Abmaj7/C | G7b5"
    two = "Fm9 | Fm9 | Db | Db | Bbm7 | Bbm7 | G7sus4 | G7b9"
    whole = p.set(" | ".join(("Cm | Cm | Db/C | Cm", one, one, two, "Abmaj7 | Eb/G | Fm9 | Cm", one, "Cm | Cm | Db/C | Cm")), 4, 48, 70)
    feet = p.bus("pizz", -1, "plaza", .3, pan=-.15, echo=(1.5, .25, .12))
    walk = "C3:.5 r C3 Db3 r C3 G2 r | C3 r Eb3 r Db3 r C3 Bb2 |"
    feet.play("pizz", walk, 0, .7, times=6)
    feet.play("pizz", walk, 12, .7, times=4)
    feet.play("pizz", "F3:.5 r F3 G3 r F3 C3 r | Ab3 r G3 r F3 r Eb3 C3 | Db3 r Db3 Eb3 r Db3 Ab2 r | F3 r Eb3 r Db3 r C3 Ab2 | Bb2 r Bb2 C3 r Db3 F3 r | Ab3 r F3 r Db3 r C3 Bb2 |"
                      " G2 r G3 r D3 r F3 r | G2 r G3 Ab3 r F3 D3 B2 |", 20, .74)
    feet.play("pizz", walk, 32, .72, times=6)
    low_ = p.bus("bass", -4, "hall", .1, lp=1600)
    low_.bass("upright", whole, "R:1.5 r:1 (R:.5 r:1", vel=.7, low=33)
    ticks = p.bus("iron", -10, "metal", .35)
    ticks.beat("tick@55", ["x.o.o.x.o.o.x.o.", "x.o.o.x.o.xox.o."], step=.25, vel=.5, pan=.4, dyn=[(0, .5), (12, 1), (28, .4), (32, 1), (44, .5)])
    ticks.beat("clank@67", ["................", "............x...", "................", "......o........."], step=.25, vel=.35, pan=-.55)
    ticks.beat("block@50", ["....x.......x..o", "....x.......x..."], 4, 24, step=.25, vel=.45, pan=.15)
    wood = p.bus("clarinet", 0, "hall", .35, pan=.12)
    wood.play("clarinet", "C4:3 Db4:1 | G3:3' r:1 | Ab3:1.5 G3:.5 F3:1 Db4 | C4:4' | Eb4:3 Db4:1 | C4:1.5 Bb3:.5 G3:2' | Ab3:1 C4 Eb4 G4 | F4:2 Db4:2' |", 12, .58)
    wood.play("clarinet", "F4:3 G4:1 | Ab4:1.5 G4:.5 F4:1 C4 | Db4:3 Eb4:1 | F4:4' | Db4:1.5 C4:.5 Bb3:1 F4 | Ab4:3 F4:1 | G4:2 F4:1 D4 | B3:4' |", 20, .62)
    horn = p.bus("horn", -3, "wide", .5, pan=-.3)
    horn.play("horn", "r:4 | r:4 | C4:1.5 C4:.5 Db4:1 G3 | C4:4' | r:4 | r:4 | r:4 | r:4 |", 4, .4)
    horn.play("horn", "C4:1.5 C4:.5 Db4:1 G3 | C4:4' | r:4 | r:4 | C4:1.5 C4:.5 Eb4:1 G3 | Db4:4' | Ab3:1 C4 Db4 F4 | G4:4' |", 32, .48)
    p.bus("strings", -6, "wide", .45, hp=120).pad("harmonics", whole, vel=.45, dyn=[(0, .4), (12, .9), (26, 1.2), (28, .8), (32, 1), (44, .4)], oct=1, which=(2, 3))
    bows = p.bus("bows", -7, "hall", .25)
    bows.play("spicc", "C3:.5s C3s r C3s C3s r C3s r | C3:.5s C3s r Db3s C3s r Bb2s r |", 12, .42, times=4)
    bows.play("spicc", "F3:.5s F3s r F3s F3s r F3s r | F3:.5s F3s r G3s F3s r Eb3s r | Db3:.5s Db3s r Db3s Db3s r Db3s r | Db3:.5s Db3s r Eb3s Db3s r C3s r |"
                       " Bb2:.5s Bb2s r Bb2s Bb2s r Db3s r | Bb2:.5s Bb2s r Db3s Bb2s r F3s r | G2:.5s G2s r G2s G2s r G2s r | G2:.5s G2s r Ab2s G2s r B2s r |", 20, .5)
    bows.play("spicc", "C3:.5s C3s r C3s C3s r C3s r | C3:.5s C3s r Db3s C3s r Bb2s r |", 32, .46, times=4)
    # Behind a wall: steps of a scale.
    child = p.bus("celesta", -4, "cathedral", .8, pan=.45, dry=.55)
    child.play("celesta", "C5:.5 D5 Eb5 F5 G5:1 r | r:4 | C5:.5 D5 Eb5 F5 G5 Ab5 G5:1 | r:4 |", 28, .42)
    skins = p.bus("drum", -6, "hall", .3)
    skins.beat("timpani@36", ["x.......", "........", "x.....o.", "........"], step=.5, vel=.5, dyn=[(0, .6), (12, 1), (28, .3), (32, 1), (44, .6)])
    skins.beat("boom@31", ["x...............", "................"], 12, 16, step=.25, vel=.55)
    p.bus("rain", -17, "plaza", .1, hp=500).texture(lambda s, r: air(s, r, 900, 6500, .4, .6))
    return p


@piece("dusk", "E minor", "Station Dusk")
def dusk():
    """Clean, bright, and nobody breathes. A cold chord, a machine that counts somebody's pulse, the director's waltz in the wrong metre."""
    p = Piece("dusk", 64, 4, 28, loudness=-20, human=.008, contour=[(0, -1), (8, 0), (16, 1), (22, 0), (28, -1)])
    whole = p.set("Em9 | Em9 | Cmaj7#11 | Cmaj7#11 | Am9 | F#m7b5 | Bsus4 | B7b9 | Em9 | Em9/D | Cmaj7#11 | Gm/Bb | Am9 | Abmaj7#11 | Gmaj7 | F#m7b5 | "
                  "Cmaj9 | Cm/Eb | Em/G | F#m7b5 | Abmaj7#11 | Gmaj7 | Am6 | B7sus4:2 B7:2 | Em9 | Em9 | Cmaj7#11 | B7sus4", 4, 50, 76)
    cold = p.bus("cold", -4, "metal", .4, hp=90)
    cold.pad("cold", whole, vel=.5, dyn=[(0, .6), (8, .9), (18, 1.2), (24, .7), (28, .6)])
    cold.sweep((0, 700), (5, 2200), (8, 900), (14, 3400), (18, 1500), (22, 4000), (26, 800), (28, 700))
    pulse = p.bus("monitor", -8, "metal", .5, pan=.35)
    pulse.play("cup", "B5:1 r r r | B5:1 r r r | B5:1 r r r | B5:1 r r:.5 A#5 r:1 |", 0, .4, times=7, even=True, ring=.5)
    box = p.bus("celesta", 0, "metal", .5, pan=-.15, echo=(1.0, .35, .22))
    # Three quarters over four: the waltz slides through the bars.
    box.play("celesta", "B4:1 r:.5 E5 D#5:1 r:.5 B4 | C5:1 r:.5 A4 r:2 | A4:1 r:.5 D5 C5:1 r:.5 A4 | B4:1 r:.5 G4 r:2 |", 4, .5)
    box.play("celesta", "E5:1.5 G5:.5 F#5:1 D5 | r:4 | E5:1.5 F#5:.5 E5:1 B4 | Bb4:2 r:2 | C5:1.5 E5:.5 D5:1 B4 | C5:1 Eb5 r:2 | B4:1.5 D5:.5 F#5:1 r | E5:1 C5 A4 r |", 8, .52)
    box.play("celesta", "B4:1 r:.5 E5 D#5:1 r:.5 B4 | C5:1 r:.5 A4 r:2 | A4:1 r:.5 D5 C5:1 r:.5 A4 | B4:1 r:.5 G4 r:2 |", 24, .42)
    keys = p.bus("piano", -2, "metal", .4, pan=.1)
    keys.play("piano", "E2+B2:4 | r:4 | C3+G3:4 | r:4 | A2+E3:4 | F#2+C3:4 | B2+F#3:4 | B2+A3:4 | E2+B2:4 | D3+B3:4 | C3+G3:4 | Bb2+D3:4 | A2+E3:4 | Ab2+Eb3:4 | G2+D3:4 | F#2+C3:4 |", 0, .42)
    keys.play("piano", "G4:2 E4:1 B4 | G4:2 Eb4 | B3:1 E4 G4:2 | A4:1 G4 E4:2 | D4:2 Eb4:1 G4 | F#4:2 B3 | C4:1 E4 F#4:2~ | E4:2 D#4 |", 16, .5)
    voice = p.bus("women", -3, "cathedral", .7, hp=300, lp=2600)
    voice.play("women", "G4:2 F#4 | E4:4' | r:4 | r:4 | B4:2 Bb4 | A4:4' | r:4 | r:4 |", 8, .45)
    voice.play("women", "E5:4 | D#5:4 | E5:2 B4 | C5:4' | D5:4 | B4:4 | A4:2 F#4 | E4:2 D#4:2' |", 16, .5)
    bow = p.bus("violins", -7, "cathedral", .5, hp=200)
    bow.play("violins", "B5:4~ | B5:4 | C6:4 | A5:4 | G5:4 | F#5:4 | E5:4 | E5:2 D#5:2' |", 16, .4)
    low_ = p.bus("sub", -8, "wide", .1)
    low_.bass("sub", whole, "R:.5 r:.5 R:.5 r:2.5", vel=.55, low=28)
    hum = p.bus("hum", -13, "metal", .3)
    hum.texture(lambda s, r: bowed_metal(s, 52, r, .004, 6, .08))
    p.bus("ticks", -14, "metal", .4, pan=-.5).beat("tick@66", ["o...o...o...o...", "o...o...o...o.oo"], step=.25, vel=.35, human=.001)
    p.bus("vent", -15, "metal", .2).texture(lambda s, r: air(s, r, 250, 2600, .05, .4))
    return p


@piece("gauge", "C# minor", "Gauge 9")
def gauge():
    """A clock, one a second. Somebody taps numbers: one, two, three... at seven it begins again. In the middle it only sounds lonely."""
    p = Piece("gauge", 60, 4, 28, loudness=-20.5, human=.006, contour=[(0, -1), (10, 0), (14, 1), (20, 0), (28, -1)])
    middle = p.set("Emaj7 | B/D# | C#m7 | G#m7 | Amaj7 | E/G# | F#m7 | G#sus4", 4, 50, 74, wrap=False)
    ends = p.set("C#m | C#m | D/C# | C#m | C#m | A/C# | C#dim | C#m | C#m | D/C#", 3, 49, 66, wrap=False)
    tail = p.set("C#m | C#m | D/C# | C#m | C#m | A/C# | C#dim | C#m | D/C# | C#m", 3, 49, 66, wrap=False)
    p.bus("clock", -9, "metal", .35, pan=.2).beat("tick@48", ["x.o.x.o.", "x.o.x.o."], step=.5, vel=.5, human=.001)
    count = p.bus("count", -4, "metal", .6, pan=-.35, echo=(1.0, .4, .25))
    taps = {n: " ".join(["C#6:.5"] * n + ([f"r:{4 - n * .5}"] if n < 8 else [])) + " |" for n in range(1, 8)}
    count.play("cup", " ".join(taps[n] for n in range(1, 8)) + " r:4 | " + taps[1] + " " + taps[2], 0, .42, even=True, ring=.4)
    count.play("cup", " ".join(taps[n] for n in range(1, 8)) + " r:4 | r:4 | r:4 |", 18, .4, even=True, ring=.4)
    keys = p.bus("piano", -1, "metal", .5, pan=.1)
    keys.play("piano", "C#3+G#3:4 | r:4 | r:2 D4:1 C#4 | r:4 | C#3+G#3:4 | r:2 E4:1 D4 | G3+C#4:4 | r:4 | C#3+G#3:4 | r:4 |", 0, .5)
    keys.play("piano", "C#3+G#3:4 | r:4 | r:2 D4:1 C#4 | r:4 | r:2 G#3:1 A3 | r:4 | G3+C#4:4 | r:4 | r:4 | r:4 |", 18, .46)
    crooked = p.bus("crooked", -7, "metal", .7, pan=-.2, lp=2200)
    crooked.play("piano", "r:2 C#4:2 | r:4 | r:3 D4:1 | r:4 | r:2 C#4:2 | r:4 | r:2 G4:2 | r:4 |", 1, .4, shift=.38)
    crooked.play("piano", "r:2 C#4:2 | r:4 | r:3 D4:1 | r:4 | r:2 C#4:2 | r:4 | r:2 G4:2 | r:4 |", 19, .4, shift=.38)
    # The keeper's evening song: three notes up, two down, on a small harmonium.
    organ = p.bus("harmonium", -1, "hall", .4, pan=.1, hp=100)
    organ.play("harmonium", "G#4:1 B4 E5:2 | D#5:1 B4 F#4:2 | G#4:1 B4 E5:1.5 F#5:.5 | D#5:4' | C#5:1 E5 A5:2 | G#5:1 E5 B4:2 | A4:1 C#5 F#5:1.5 E5:.5 | D#5:4' |", 10, .55)
    organ.pad("harmonium", middle, 10, .42, which=(0, 1, 2))
    bell_ = p.bus("celesta", -4, "cathedral", .6, pan=.3)
    bell_.play("celesta", "r:2 E6:1 B5 | r:4 | r:2 E6:1 G#5 | r:4 | r:2 C#6:1 E6 | r:4 | r:2 A5:1 C#6 | r:4 |", 10, .4)
    p.bus("strings", -7, "wide", .5, hp=100).pad("sordino", middle, 10, .42, dyn=[(0, .4), (4, 1), (8, .4)])
    drone = p.bus("cold", -6, "metal", .5, hp=60)
    drone.pad("cold", ends, 0, .45, dyn=[(0, .6), (7, 1.1), (10, .3)])
    drone.pad("cold", tail, 18, .45, dyn=[(0, .3), (6, 1.2), (10, .6)])
    drone.sweep((0, 400), (6, 1500), (10, 500), (18, 500), (24, 1900), (28, 400))
    iron = p.bus("iron", -8, "deep", .7)
    iron.texture(lambda s, r: bowed_metal(s, 49, r, .035, 9, .2), 2, 8)
    iron.texture(lambda s, r: bowed_metal(s, 56, r, .035, 9, .2), 19, 8)
    p.bus("sub", -10, "wide", .1).play("sub", "C#2:4 | r:4 | C#2:4 | r:4 | C#2:4 | r:4 | C#2:4 | r:4 | r:4 | r:4 |", 0, .5)
    p.bus("sub2", -10, "wide", .1).play("sub", "C#2:4 | r:4 | C#2:4 | r:4 | C#2:4 | r:4 | C#2:4 | r:4 | r:4 | r:4 |", 18, .5)
    p.bus("air", -14, "metal", .3).texture(lambda s, r: air(s, r, 150, 1200, .1, .9))
    return p


@piece("thorne", "E minor", "Director Thorne speaks")
def thorne():
    """A polite waltz on a piano with the lid down. Where the last note of a line should be there is none; soon one waits for it. 3/4."""
    p = Piece("thorne", 100, 3, 56, loudness=-19, human=.012, tempo=[(0, 1), (7, .96), (8, 1), (15, .95), (16, 1), (31, .96), (32, 1), (47, .95), (48, 1), (55, .95), (56, 1)],
              contour=[(0, -1.5), (16, 0), (32, 1), (40, 1.5), (48, -1), (56, -1.5)])
    second = "Cmaj7 | G/B | Am7 | Em/G | F#m7b5 | B7 | Em | Em"
    dark = "Em | Eb | Dm | C#dim | Cmaj7 | F#m7b5 | B7sus4 | B7"
    whole = p.set(" | ".join((WALTZ_CHORDS, WALTZ_CHORDS, second, second, WALTZ_CHORDS, dark, WALTZ_CHORDS)), 4, 50, 74)
    keys = p.bus("piano", 0, "hall", .3, pan=-.05)
    keys.play("piano", WALTZ, 0, .54, arc=.16)
    keys.play("piano", WALTZ, 8, .56, arc=.16)
    keys.play("piano", "E5:2 G5:1 | F#5:2 D5:1 | E5:2 C5:1 | B4:3 | A4:1 C5 E5 | D#5:2 F#5:1 | E5:3 | r:3 | E5:2 G5:1 | B5:2 A5:1 | G5:2 E5:1 | D5:3 | C5:1 E5 A5 | F#5:2 D#5:1 | E5:3 | r:3 |", 16, .6)
    keys.play("piano", WALTZ, 48, .48, arc=.16)
    left = p.bus("left", -4, "hall", .3, pan=-.15)
    left.arp("piano", whole, "b 1+2 (1+2", 1, vel=.4, dyn=[(0, .8), (16, 1), (40, 1.1), (48, .7)])
    strings = p.bus("strings", -4, "wide", .5, hp=110)
    strings.pad("sordino", p.set(" | ".join((WALTZ_CHORDS, second, second, WALTZ_CHORDS, dark, WALTZ_CHORDS)), 4, 52, 76, wrap=False), 8, .5,
                dyn=[(0, .4), (8, .9), (24, 1), (36, 1.3), (40, .5), (48, .3)])
    bow = p.bus("cello", 0, "wide", .4, pan=.12)
    bow.play("cello", WALTZ, 32, .66, oct=-1)
    bow.play("cello", "G4:2 E4:1 | Bb4:2 G4:1 | A4:2 F4:1 | G4:2 E4:1 | E4:1 G4 B4 | A4:2 C5:1 | B4:3~ | B4:3' |", 40, .74)
    high_ = p.bus("violins", -4, "wide", .5, hp=250)
    high_.play("violins", WALTZ, 32, .5, oct=1)
    high_.play("violins", "B5:3 | Bb5:3 | A5:3 | G5:3 | F#5:3 | E5:3 | E5:3 | D#5:3' |", 40, .55)
    glass = p.bus("glass", -8, "cathedral", .7, pan=.3)
    glass.play("cup", "r:3 | r:3 | r:3 | E6:1 r:2 | r:3 | r:3 | r:3 | B5:1 r:2 |", 0, .32, times=2)
    glass.play("cup", "r:3 | r:3 | r:3 | E6:1 r:2 | r:3 | r:3 | r:3 | B5:1 r:2 |", 48, .3)
    p.bus("cold", -9, "metal", .5, hp=70).pad("cold", whole, vel=.45, dyn=[(0, .2), (16, .7), (40, 1.3), (48, .3), (56, .2)]).sweep((0, 500), (24, 1200), (44, 3000), (50, 600), (56, 500))
    low_ = p.bus("low", -7, "wide", .2)
    low_.bass("celli", whole, "R", vel=.45, low=33, dyn=[(0, .1), (16, .6), (40, 1.2), (48, .3), (56, .1)])
    p.bus("brass", -9, "wide", .4).play("tubas", "E2:3 | Eb2:3 | D2:3 | C#2:3 | C2:3 | F#2:3 | B1:3~ | B1:3' |", 40, .5)
    return p


SPACE = ("C4:3 G4:1 | Ab4:1.5 G4:.5 F4:1 Eb4 | F4:3 C5:1 | Bb4:1.5 Ab4:.5 G4:2' | C5:3 G4:1 | Eb5:1.5 D5:.5 C5:1 Bb4 | Ab4:1 C5 Bb4 G4 | C5:4' |")
SPACE_CHORDS = "Cm | Ab | Fm | Eb:2 G:2 | Cm | Ab:2 Bb:2 | Fm7:2 Gm:2 | Cm"
SPACE_B = "Eb5:2 D5:1 Bb4 | C5:3 G4:1 | Ab4:1 C5 Eb5:1.5 F5:.5 | D5:4' | G5:2 F5:1 Eb5 | D5:1.5 Eb5:.5 C5:2 | Ab4:1 Bb4 C5 F5 | D5:2 B4:2' |"
SPACE_B_CHORDS = "Eb | Cm7 | Ab | Bb | Eb/G | Cm | Fm7:2 Db:2 | G7sus4:2 G7:2"


@piece("space", "C minor", "fights in space")
def space():
    """Engines in the strings (they never stop), horns with a tune to hold on to, the crew's own answer in the middle."""
    p = Piece("space", 146, 4, 48, loudness=-15, human=.005, glue=.5, drive=.35, ceiling=-2.4)
    vamp = "Cm | Cm | Ab/C | Bb/C"
    whole = p.set(" | ".join((vamp, SPACE_CHORDS, SPACE_CHORDS, SPACE_B_CHORDS, "Fm | Fm | Db | G7sus4:2 G7:2", vamp, SPACE_CHORDS, vamp)), 4, 53, 74)
    engine = p.bus("spicc", -4, "hall", .2, hp=90)
    engine.arp("spicc", whole, ["b> b 1 b 2 b 1 b b> b 1 b 3 b 2 b", "b> b 1 b 2 b 3 b b> b 2 b 1 b 2 b"], .25, vel=.6, restart=False, hold=.8)
    pulse = p.bus("pulse", -7, "room", .1, drive=.3)
    pulse.bass("pulse", whole, "R>:.5 R:.5 8:.5 R:.5", vel=.62, low=31)
    pulse.sweep((0, 500), (4, 1400), (12, 900), (20, 2600), (28, 700), (32, 1200), (36, 3000), (44, 1500), (48, 500))
    horns = p.bus("horns", 0, "wide", .3, pan=-.12)
    horns.play("horns", SPACE, 4, .74)
    horns.play("horns", SPACE, 12, .8)
    horns.play("horns", SPACE, 36, .88)
    horns.play("horns", SPACE_B, 20, .74, oct=-1)
    brass = p.bus("trombones", -3, "wide", .25, pan=.15)
    second = " C3+G3:1s r C3+G3s r | Ab2+Eb3:1.5> Ab2+Eb3:.5s Bb2+F3:2 | F2+C3:1s r G2+D3s r | C3+G3:1.5> C3+G3:.5s r:2 |"
    brass.play("trombones", "C3+G3:1s r C3+G3s r | Ab2+Eb3:1.5> Ab2+Eb3:.5s r:2 | F2+C3:1s r F2+C3s r | Eb3+Bb3:1.5> G2+D3:.5s G2+D3:2 |" + second, 12, .7)
    brass.play("trombones", "C3+G3:1s r C3+G3s r | Ab2+Eb3:1.5> Ab2+Eb3:.5s r:2 | F2+C3:1s r F2+C3s r | Eb3+Bb3:1.5> G2+D3:.5s G2+D3:2 |" + second, 36, .8)
    brass.play("trombones", "F2+C3:4 | F2+C3:4 | Db3+Ab3:4 | G2+D3:2 G2+B2:2 |", 28, .7, dyn=[(0, .5), (4, 1.2)])
    high_ = p.bus("violins", -3, "wide", .35, hp=200)
    high_.play("violins", SPACE_B, 20, .74)
    high_.play("violins", "C6:4 | C6:2 Bb5 | Ab5:4 | G5:2 B5 | C6:4 | Eb6:2 D6 | C6:2 Bb5 | C6:4' |", 36, .66)
    crew = p.bus("trumpet", -2, "wide", .35, pan=.1)
    # The crew's tune, in a hurry.
    crew.play("trumpet", "r:4 | r:2 C5:.5 F5 G5 Ab5 | Ab5:1.5 G5:.5 F5:2 | G5:2 D5:1 G5 |", 28, .66)
    crew.play("trumpet", "r:4 | r:3 C5:.5 Eb5 | F5:2 Ab5:1 G5 | G5:3' r:1 | r:4 | r:2 G5:.5 F5 D5 Bb4 | C5:1 Eb5 F5 D5 | G5:4' |", 36, .62)
    runs = p.bus("runs", -8, "hall", .25, hp=250)
    runs.play("spicc_high", "C5:.25 D5 Eb5 F5 G5 F5 Eb5 D5 C5 D5 Eb5 G5 C6 G5 Eb5 C5 | Ab5 G5 Eb5 C5 Eb5 G5 Ab5 C6 Bb5 Ab5 G5 F5 Eb5 D5 C5 Bb4 |", 12, .55, times=4)
    runs.play("spicc_high", "C5:.25 D5 Eb5 F5 G5 F5 Eb5 D5 C5 D5 Eb5 G5 C6 G5 Eb5 C5 | Ab5 G5 Eb5 C5 Eb5 G5 Ab5 C6 Bb5 Ab5 G5 F5 Eb5 D5 C5 Bb4 |", 36, .6, times=4)
    drums = p.bus("drums", -1, "hall", .22, crest=12)
    drums.beat("taiko@36", ["X..x..x.X.x...x.", "X..x..x.X.x.x.xx"], step=.25, vel=.8, spread=.3, dyn=[(0, .7), (4, .9), (12, 1), (28, .6), (31, 1), (36, 1.1), (44, .7), (48, .7)])
    drums.beat("snare", ["....X..o....X.oo", "....X..o....X.ro"], 12, 16, step=.25, vel=.6)
    drums.beat("snare", ["....X..o....X.oo", "....X..o....X.ro"], 36, 8, step=.25, vel=.68)
    drums.beat("snare", ["oooooooooooooooo", "oooooooxxxxxxxXX"], 30, 2, step=.25, vel=.55)
    drums.beat("boom@29", ["X.......x.......", "X.........x....."], step=.25, vel=.8)
    metal = p.bus("metal", -11, "hall", .3, crest=13)
    metal.beat("jingle", "x.o.x.o.x.o.x.oo", 4, 24, step=.25, vel=.5, pan=.3)
    metal.beat("jingle", "x.o.x.o.x.o.x.oo", 36, 8, step=.25, vel=.6, pan=.3)

    for bar in (4, 20, 36):
        metal.hit("crash", bar, 0, 60, .8, -.2)

    metal.hit("swell", 36, 0, 60, .8, .2, 2.4).hit("swell", 20, 0, 60, .6, .2, 1.8).hit("swell", 4, 0, 60, .5, .2, 1.6)
    return p
