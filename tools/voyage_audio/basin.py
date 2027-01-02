"""Phase 34: music of the dry sea and of what lies under it."""

from .instruments import VOICES, air, bowed_metal
from .mix import Piece
from .themes import SEA, SEA_CHORDS, piece


@piece("basin", "G mixolydian", "the dry sea by day")
def basin():
    """The sea's own tune, very wide: a reed pipe alone, then horns and strings over a handpan that walks along. 4/4."""
    p = Piece("basin", 80, 4, 42, loudness=-18.5, human=.012, glue=.12, tempo=[(0, 1), (8, 1), (25, .98), (26, 1), (41, .97), (42, 1)],
              contour=[(0, -1.5), (6, -.5), (10, 0), (18, 1), (26, -1), (34, 1.5), (39, 0), (42, -1.5)])
    still = "Gsus2 | Gsus2 | F/G | C/G"
    middle = "Em7 | C/E | Am9 | D7sus4 | Em7 | Bm7 | Cmaj9 | D7sus4:2 D:2"
    whole = p.set(" | ".join((still, still, SEA_CHORDS, SEA_CHORDS, middle, SEA_CHORDS, "F/G | Gsus2")), 4, 50, 74)
    strings = p.bus("strings", -3, "cathedral", .45, hp=100)
    strings.pad("violas", whole, vel=.5, dyn=[(0, .35), (8, .5), (16, .9), (24, .8), (32, 1.15), (38, .7), (42, .35)])
    strings.pad("violins", p.set(SEA_CHORDS, 2, 71, 86, wrap=False), 32, .5, dyn=[(0, .7), (5, 1.1), (8, .6)])
    walk = p.bus("handpan", -4, "wide", .35, pan=0, echo=(1.5, .4, .3))
    walk.arp("handpan", whole, ["0 . 2 . 1 3 . 2", "0 . 3 . 2 . 1^ .", "0 . 2 . 3 1 . 2", "0 . 1^ 3 . 2 . ."], .5, vel=.5, restart=False, spread=.5,
             dyn=[(0, .8), (16, 1), (26, .75), (34, 1.05), (42, .8)])
    reed_ = p.bus("ney", -1, "cathedral", .6, pan=.15)
    reed_.play("ney", "r:4 | D5:1.5 E5:.5 D5:2~ | r:1 G4:1 A4:1.5 C5:.5 | D5:4' | r:4 | G5:1.5 F5:.5 D5:2 | E5:1 D5 C5:.5 D5 A4:1 | G4:4' |", 0, .58)
    reed_.play("ney", "G5:4 | r:2 F5:1 D5 | E5:4 | D5:4' |", 38, .45)
    horn = p.bus("horn", 0, "wide", .45, pan=-.2)
    horn.play("horn", SEA, 8, .55, oct=-1)
    horn.play("horns", SEA, 32, .66, oct=-1)
    bow = p.bus("cello", -1, "wide", .4, pan=.1)
    bow.play("cello", SEA, 16, .64, oct=-1)
    bow.play("cello", "B3:1.5 C4:.5 D4:1 G4 | E4:3 C4:1 | A3:1 C4 E4:1.5 G4:.5 | F4:2 D4:2' | B3:1.5 C4:.5 D4:1 G4 | F#4:3 D4:1 | E4:1.5 D4:.5 B3:1 G3 | A3:4' |", 24, .6)
    wood = p.bus("clarinet", -4, "wide", .45, pan=.35)
    wood.play("clarinet", "r:2 B4:1 G4 | G4:3 E4:1 | A4:4 | F4:4' | D5:2 B4 | A4:2 C5 | B4:2 A4 | C5:2 B4:2' |", 16, .45)
    pipe = p.bus("flute", -5, "wide", .5, pan=.3)
    pipe.play("flute", "r:2 B5:1 A5 | G5:4 | r:2 E5:1 G5 | A5:4' | r:2 B5:1 D6 | C6:3 A5:1 | G5:2 F#5 | G5:4' |", 32, .5)
    pipe.play("flute", "r:2 G5:.5 A5 B5:1 | A5:1.5 G5:.5 E5:2 | r:4 | r:4 | r:2 G5:.5 A5 B5:1 | A5:1.5 F#5:.5 D5:2 | G5:4~ | G5:2 F#5:2' |", 24, .42)
    low_ = p.bus("low", -6, "wide", .15)
    low_.bass("celli", whole, "R", vel=.5, low=31, dyn=[(0, .5), (16, .9), (34, 1.1), (42, .5)])
    low_.bass("basses", whole, "R", vel=.5, low=31, dyn=[(0, .4), (16, .8), (34, 1.2), (42, .4)])
    drum = p.bus("drum", -8, "cathedral", .4)
    drum.beat("boom@31", "X.......", 8, 32, step=.5, vel=.6, dyn=[(0, .5), (8, .9), (16, .5), (24, 1.1), (32, .5)])
    drum.beat("doum@38", ["....x..o", "....x.o."], 16, 22, step=.5, vel=.45)
    drum.beat("salt", ["o.xoo.x.", "o.x.oox."], 8, 32, step=.5, vel=.4, pan=.35)
    p.bus("swell", -12, "wide", .3).hit("swell", 32, 0, 60, .6, 0, 3.2).hit("swell", 16, 0, 60, .4, 0, 2.5)
    p.bus("wind", -15, "wide", .1).texture(lambda s, r: air(s, r, 200, 3000, .1, .9))
    return p


@piece("basin_night", "G minor", "the basin under the fog")
def basin_night():
    """The fog is in and what lived in the sea swims in it. Glass, slow bows, something very low that answers."""
    p = Piece("basin_night", 62, 4, 28, loudness=-20, human=.018, contour=[(0, -1), (8, 0), (16, 1), (22, 0), (28, -1)])
    whole = p.set("Gm9 | Gm9 | Ebmaj7 | Ebmaj7#11 | Cm9 | Cm9/Bb | Am7b5 | D7sus4 | Gm9 | F/G | Eb/G | Cm/G | Bbmaj9 | F/A | Gm11 | Dm7 | "
                  "Ebmaj7 | Bb/D | Cm9 | Gm/Bb | Am7b5 | Abmaj7 | Gm9 | D7sus4 | Gm9 | Ebmaj7#11 | Cm9 | D7sus4", 4, 50, 74)
    p.bus("warm", -6, "cathedral", .5, hp=70).pad("warm", whole, vel=.45, dyn=[(0, .7), (16, 1.1), (28, .7)]).sweep((0, 500), (6, 1100), (12, 600), (18, 1900), (24, 700), (28, 500))
    p.bus("strings", -6, "cathedral", .6, hp=150).pad("sordino", whole, vel=.42, which=(1, 2, 3), dyn=[(0, .3), (8, .8), (16, 1.1), (24, .7), (28, .3)])
    glass = p.bus("glass", -2, "cathedral", .7, pan=.15)
    glass.play("glass", "D5:1 A4 B4:.5 D5 E5:1~ | F5:3' r:1 | r:4 | r:4 | r:4 | r:4 | D5:1 A4 G4:.5 F4 G4:1~ | A4:4' |", 4, .5)
    glass.play("glass", "Bb5:2 A5:1 F5 | G5:4' | r:4 | r:4 | Eb5:2 D5:1 C5 | D5:4' | r:4 | r:4 |", 16, .45)
    pan_ = p.bus("handpan", -6, "wide", .6, echo=(1.5, .55, .5))
    pan_.arp("handpan", whole, ["0 . . 2 . . 1^ .", ". . 3 . . 1 . .", "0 . . . 2 . . 3", ". . . . . . . ."], .5, vel=.42, restart=False, spread=.6)
    bow = p.bus("cello", 0, "cathedral", .5, pan=-.15)
    # The sea's tune, sunk into minor.
    bow.play("cello", "G3:2 D4:1.5 Eb4:.5 | D4:3 Bb3:1 | C4:2 A3:1.5 G3:.5 | A3:4' | G3:2 D4:1.5 Eb4:.5 | F4:2 Eb4:1 C4 | D4:2 A3:1.5 Bb3:.5 | G3:4' |", 8, .55)
    bow.play("cello", "C4:2 A3 | G3:3 Eb3:1 | D3:2 G3:1.5 F3:.5 | D3:4' |", 20, .45)
    deep = p.bus("singer", -3, "deep", .8, pan=0)
    singer = VOICES["stone"].but(glide=.55, players=2, width=.25, vibrato=(2.2, 25, .9))
    deep.play(singer, "r:4 | r:4 | G2:3 D3:1~ | C3:4' | r:4 | r:4 | r:4 | r:4 | r:4 | r:4 | G2:2 Bb2~ | A2:4' | r:4 | r:4 | D3:3 G2:1~ | G2:4' | r:4 | r:4 | r:4 | r:4 | r:2 Eb3:2 | D3:4~ | G2:4' | r:4 | r:4 | r:4 | r:4 | r:4 |",
              0, .55)
    p.bus("low", -7, "wide", .15).bass("basses", whole, "R", vel=.45, low=31)
    p.bus("iron", -13, "deep", .6).texture(lambda s, r: bowed_metal(s, 67, r, .02, 7, .2), 14, 8)
    far = p.bus("bell", -10, "deep", 1.0, pan=.55, dry=.2)
    far.hit("tide_bell", 3, 0, 43, .5)
    far.hit("tide_bell", 15, 2, 43, .45)
    p.bus("fog", -14, "wide", .2).texture(lambda s, r: air(s, r, 120, 900, .08, 1.0))
    return p


MIRROR = "E5:2 C#5:1 D#5 | B4:3 G#4:1 | A4:1 C#5 F#5:2 | E5:4 |"
MIRRORED = "E5:4 | F#5:2 C#5:1 A4 | G#4:1 B4:3 | D#5:1 C#5 E5:2 |"


@piece("flats", "A lydian", "the salt flats")
def flats():
    """White ground, and the sky in it: each phrase is answered by itself backwards. Harmonics, piano, glass, heat."""
    p = Piece("flats", 58, 4, 26, loudness=-19.5, human=.02, tempo=[(0, 1), (9, .96), (10, 1), (17, .96), (18, 1), (26, 1)])
    one = "Amaj9 | E/G# | F#m9 | A69"
    back = "A69 | F#m9 | E/G# | Amaj9"
    middle = "C#m7 | B/D# | Emaj7 | F#m9:2 B:2 | C#m7 | Amaj7#11 | G#m7 | Bsus4:2 B:2"
    whole = p.set(" | ".join(("Asus2 | B/A", one, back, middle, one, back)), 4, 52, 76)
    keys = p.bus("piano", 0, "cathedral", .5, pan=-.05, echo=(1.5, .3, .18))
    keys.play("piano", MIRROR + " " + MIRRORED, 2, .56, arc=.16)
    keys.play("piano", "A2+E3+B3:4 | G#2+E3+B3:4 | F#2+C#3+A3:4 | A2+E3+B3:4 | A2+E3+B3:4 | F#2+C#3+A3:4 | G#2+E3+B3:4 | A2+E3+C#4:4 |", 2, .38)
    keys.play("piano", MIRROR + " " + MIRRORED, 18, .6, arc=.16, oct=1)
    keys.play("piano", "A2+E3+B3:4 | G#2+E3+B3:4 | F#2+C#3+A3:4 | A2+E3+B3:4 | A2+E3+B3:4 | F#2+C#3+A3:4 | G#2+E3+B3:4 | A2+E3+C#4:4 |", 18, .42)
    high_ = p.bus("harmonics", -5, "cathedral", .6, hp=300)
    high_.pad("harmonics", whole, vel=.42, which=(1, 2, 3), oct=1, dyn=[(0, .8), (10, .7), (14, 1.1), (18, .8), (26, .8)])
    p.bus("strings", -7, "cathedral", .5, hp=100).pad("sordino", whole, vel=.42, dyn=[(0, .4), (8, .7), (14, 1.2), (18, .8), (26, .4)])
    bow = p.bus("cello", -1, "wide", .45, pan=.12)
    bow.play("cello", "E4:2 G#4:1.5 F#4:.5 | F#4:3 D#4:1 | B3:1 D#4 G#4:1.5 F#4:.5 | E4:2 D#4:2' | E4:2 G#4:1.5 B4:.5 | A4:3 G#4:1 | F#4:1 D#4 B3:2 | C#4:2 B3:2' |", 10, .56)
    cups = p.bus("glass", -8, "cathedral", .7, pan=.25)
    cups.play("cup", "r:4 | r:2 B5:1 F#5 | r:4 | r:2 E6:1 B5 | r:4 | r:2 G#5:1 B5 | r:4 | r:2 A5:1 C#6 | r:4 | r:2 E6:1 C#6 |", 0, .42)
    cups.play("cup", "E6:2 C#6:1 D#6 | B5:3 G#5:1 | A5:1 C#6 F#6:2 | E6:4 | E6:4 | F#6:2 C#6:1 A5 | G#5:1 B5:3 | D#6:1 C#6 E6:2 |", 18, .36, late=.06)
    voice = p.bus("women", -8, "cathedral", .8)
    voice.pad("women", p.set(middle, 3, 60, 78, wrap=False), 10, .4, dyn=[(0, .4), (5, 1), (8, .3)])
    p.bus("low", -8, "wide", .2).bass("celli", whole, "R", vel=.42, low=33)
    p.bus("salt", -15, "wide", .4, pan=.3).beat("salt", ["o.......", ".....o..", "........", "..o....."], step=.5, vel=.35, spread=.6)
    p.bus("heat", -14, "cathedral", .4, hp=900).texture(lambda s, r: air(s, r, 1500, 7000, .3, 1.0))
    return p


@piece("ribs", "C phrygian", "the valley of the leviathan's bones")
def ribs():
    """Bones as an instrument. Six slow beats, skins, a pipe over the wind, men's voices underneath."""
    p = Piece("ribs", 100, 6, 30, loudness=-18.5, human=.009, glue=.15, contour=[(0, -1), (6, 0), (14, 1), (18, -1), (24, 1), (30, -1)])
    one = "C5 | Db/C | C5 | Bbm/C:3 Db/C:3"
    two = "Ab | Bbm7 | Cm7 | Db | Ab/C | Ebm7 | Dbmaj7 | C5"
    whole = p.set(" | ".join((one, one, one, two, one, "Fm9 | Db/F | Bbm7/F | C5 | C5 | Db/C")), 3, 48, 68)
    rattle = p.bus("bones", -3, "plaza", .45, pan=-.2, echo=(1.5, .35, .25))
    rattle.beat("bone@72", ["X..x..x.x...", "X..x..x..x.o"], step=.5, vel=.62, pan=-.3)
    rattle.beat("bone@79", ["..o..o...x.o", "..o.xo..o..."], step=.5, vel=.5, pan=.35, dyn=[(0, .4), (4, 1), (20, .6), (30, .6)])
    rattle.beat("bone@67", ["......X.....", "......X...x."], 4, step=.5, vel=.6, pan=.1)
    keys = p.bus("marimba", -2, "plaza", .4, pan=.2)
    keys.play("marimba", "C4:.5 r G3 C4 r Db4:.5 C4 r G3:.5 r Bb3 r | C4:.5 r G3 C4 r Db4 F4 r Db4 C4 Bb3 r |", 4, .62, times=4)
    keys.play("marimba", "Ab3:.5 r Eb4 C4 r Eb4 Ab4 r Eb4 r C4 r | Bb3 r F4 Db4 r F4 Ab4 r F4 r Db4 r | C4 r G4 Eb4 r G4 Bb4 r G4 r Eb4 r | Db4 r Ab4 F4 r Ab4 Db5 r Ab4 r F4 r |", 12, .62, times=2)
    keys.play("marimba", "C4:.5 r G3 C4 r Db4:.5 C4 r G3:.5 r Bb3 r | C4:.5 r G3 C4 r Db4 F4 r Db4 C4 Bb3 r |", 20, .56, times=5)
    pipe = p.bus("ney", 0, "cathedral", .6, pan=.05)
    pipe.play("ney", "r:6 | G4:2 C5:3 Db5:1~ | C5:4 Bb4:1 G4 | Ab4:1 G4:5' | r:6 | G4:2 C5:1 Db5 F5:2~ | Eb5:1 Db5 C5:3 Bb4:1 | C5:6' |", 4, .6)
    pipe.play("ney", "F5:3 Eb5:1 Db5 C5 | Db5:4 F5:2 | F5:1 Eb5 Db5 C5 Bb4:2 | C5:6' | r:6 | r:6 |", 24, .55)
    bow = p.bus("cello", -1, "wide", .45, pan=-.1)
    bow.play("cello", "Eb4:3 C4 | Db4:3 F4 | Eb4:2 G4 Bb4 | Ab4:4 F4:2' | Eb4:3 C4 | Gb4:3 Eb4 | F4:2 Eb4 Db4 | C4:6' |", 12, .65)
    voices = p.bus("men", -4, "cathedral", .6)
    voices.pad("men", whole, vel=.5, dyn=[(0, .5), (12, 1), (20, .5), (24, 1.1), (30, .5)])
    stones = p.bus("stone", -7, "cathedral", .5)
    stones.play("stone_bar", "C3:6 | r:6 | G3:6 | r:3 Db4 |", 0, .6, times=7)
    p.bus("low", -6, "wide", .15).bass("basses", whole, "R", vel=.5, low=31)
    drum = p.bus("drum", -4, "cathedral", .35)
    drum.beat("taiko@31", ["X.....x.....", "X.....x...x."], 4, 22, step=.5, vel=.62, dyn=[(0, .6), (8, 1.05), (16, .6), (22, .8)])
    drum.beat("doum@40", ["..x..x...x..", "..x..x..x.x."], 8, 16, step=.5, vel=.5, pan=-.2)
    drum.beat("tek@46", ["....o...o.oo", "....o.o.o..o"], 12, 8, step=.5, vel=.42, pan=.3)
    p.bus("wind", -14, "wide", .1).texture(lambda s, r: air(s, r, 180, 2200, .15, 1.0))
    return p


@piece("trench", "G minor / Bb lydian", "the Trench")
def trench():
    """Down where it never was day. A long low tone, light that wakes and goes out (glass, handpan, echoes), the song upside down."""
    p = Piece("trench", 52, 4, 26, loudness=-20, human=.02, contour=[(0, -1), (8, 0), (16, 1.5), (22, 0), (26, -1)])
    whole = p.set("Gm9 | Gm9 | Bbmaj7/G | Ebmaj7#11/G | Gm9 | F/G | Ebmaj7#11 | Ebmaj7#11 | Bbmaj9 | C/Bb | Bbmaj9 | C/Bb | Gm11 | Ebmaj7 | F6 | D7sus4 | "
                  "Bbmaj9 | C/Bb | Am7 | Dm9 | Ebmaj7#11 | F/Eb | Cm9 | D7sus4 | Gm9 | Gm9", 5, 48, 79, open_=True)
    deep = p.bus("sub", -8, "wide", .1)
    deep.bass("sub", whole, "R", vel=.5, low=29)
    glow = p.bus("warm", -5, "cathedral", .5, hp=70)
    glow.pad("warm", whole, vel=.5, dyn=[(0, .7), (10, 1), (18, 1.2), (26, .7)])
    glow.sweep((0, 350), (4, 900), (7, 450), (12, 1500), (15, 600), (19, 2800), (23, 700), (26, 350))
    lights = p.bus("lights", -3, "cathedral", .6, echo=(.75, .62, .6))
    lights.arp("handpan", whole, [". . 3 . . . . 1^ . . . . . 2 . .", ". . . . . 4 . . . . 2^ . . . . .", ". 3 . . 1^ . . . . . . 4 . . . .", ". . . . . . . . . 2 . . . . 3^ ."], .25, vel=.45,
               restart=False, spread=.8)
    lights.arp("cup", whole, [". . . . . . . . . 4 . . . . . .", ". . 3^ . . . . . . . . . . . 4 .", ". . . . . . . 2^ . . . . . . . .", ". . . . 4 . . . . . . 3^ . . . ."], .25, vel=.36, restart=False,
               spread=.9, oct=0)
    voice = p.bus("women", -4, "cathedral", .8, hp=180)
    voice.play("women", "r:4 | r:4 | r:4 | r:4 | D5:2 A4 | C5:4' | Bb4:2 A4:1 G4 | A4:4' | D5:3 A4:1 | Bb4:1 D5 E5:2~ | F5:3 E5:1 | D5:4' | r:4 | r:4 | r:4 | r:4 | F5:2 D5 | E5:4 | C5:2 E5 | D5:4' | r:4 | r:4 | r:4 | r:4 | r:4 | r:4 |",
               0, .5)
    reed_ = p.bus("duduk", 0, "cathedral", .55, pan=-.12)
    reed_.play("duduk", "G3:1 D4 Bb3:1.5 A3:.5 | G3:2 Bb3:1.5 C4:.5 | A3:3 F3:1 | G3:4' | D4:1.5 C4:.5 Bb3:1 F4 | E4:3 C4:1 | C4:1 B3:.5 A3 E4:2~ | D4:4' | G3:1 Bb3 A3:1.5 F3:.5 | G3:4' |", 12, .55)
    stone = p.bus("stone", -6, "deep", .8)
    stone.pad("stone", p.set("Gm | Gm | Eb/G | Eb | Bb | Bb | Gm | Eb", 2, 38, 55, wrap=False), 0, .5, dyn=[(0, .4), (3, 1), (8, .5)])
    stone.pad("stone", p.set("Bb | Bb | Dm | Dm | Eb | Eb | Cm | D5 | Gm | Gm", 2, 38, 55, wrap=False), 16, .5, dyn=[(0, .5), (4, 1), (10, .4)])
    drop = p.bus("drops", -9, "cathedral", .8, echo=(1.0, .5, .5))
    drop.play("stone_bar", "r:3 D5:1 | r:4 | r:1.5 G5:2.5 | r:4 | r:2.5 F5:1.5 | r:4 | r:4 | r:1 A5:3 |", 0, .4, times=3)
    p.bus("iron", -13, "deep", .7).texture(lambda s, r: bowed_metal(s, 43, r, .02, 10, .12), 5, 8)
    p.bus("iron2", -13, "deep", .7).texture(lambda s, r: bowed_metal(s, 50, r, .02, 9, .12), 18, 7)
    beat = p.bus("heart", -11, "deep", .4)
    beat.beat("boom@29", ["X.......", "........"], step=.5, vel=.5)
    p.bus("fog", -14, "deep", .3).texture(lambda s, r: air(s, r, 80, 700, .07, 1.0))
    return p


@piece("ruins", "D minor pentatonic", "the ruins under the Trench")
def ruins():
    """Five tones, the ones the stones can sing. They turn against each other (three steps against four) and never quite meet."""
    p = Piece("ruins", 68, 4, 30, loudness=-19.5, human=.012, contour=[(0, -1), (8, 0), (16, 1), (20, -1), (30, -1)])
    whole = p.set("Dm | Dm | Dm/F | Dm/F | Dm7 | F/C | Gm7/D | Dm | Bbmaj7 | F/A | Gm9 | Am7 | Bbmaj7 | C6 | Dm11 | Am7 | Bbmaj9 | C/Bb | Am7 | Dm9 | Gm9 | F/A | Bb6 | A7sus4 | "
                  "Dm | Dm | Dm/F | Am7 | Dm7 | Dm7", 4, 50, 74)
    turn = p.bus("stones", -1, "cathedral", .5, echo=(.75, .5, .4))
    # Threes over fours: eight bars until it meets itself again.
    five = ["D4", "A4", "F4", "C5", "G4", "A4", "D5", "F4", "C4", "G4", "A4", "D4"]
    line_ = " ".join(f"{five[i % len(five)]}:.75{'(' if i % 3 else ''}" for i in range(16)) + " |"
    turn.play("stone_bar", line_.replace(" |", ""), 0, .5, times=10, even=True)
    low_stone = p.bus("low_stones", -5, "cathedral", .5, pan=-.25)
    low_stone.play("stone_bar", "D3:3 A3:1 | r:2 G3 | F3:3 C4:1 | r:2 A3 |", 4, .6, times=6)
    voices = p.bus("men", -4, "cathedral", .7)
    voices.pad("stone", whole, vel=.45, which=(0, 1, 2), dyn=[(0, .3), (8, .8), (18, 1.2), (24, .5), (30, .3)])
    wood = p.bus("clarinet", 0, "cathedral", .5, pan=.12)
    wood.play("clarinet", "A3:1 D4 C4:.5 A3 G3:1~ | G3:3' r:1 | F3:1 G3 A3:2~ | A3:3' r:1 |", 8, .55)
    wood.play("clarinet", "D4:1 F4 G4:.5 A4 G4:1 | E4:3' r:1 | F4:.5 D4 A3:1 C4:2~ | E4:2 D4:2' |", 12, .55)
    bow = p.bus("cello", -1, "cathedral", .45, pan=-.12)
    bow.play("cello", "F4:1.5 E4:.5 D4:1 A3 | G4:3 E4:1 | E4:1.5 D4:.5 C4:1 G3 | A3:4' | D4:1.5 C4:.5 Bb3:1 F4 | A4:2 F4:1 C4 | D4:1 F4 G4:1.5 F4:.5 | E4:2 D4:2' |", 16, .6)
    plucks = p.bus("harp", -5, "cathedral", .5, pan=.3, echo=(1.5, .4, .3))
    plucks.arp("harp", whole, ["b . . 2 . . 3 .", ". . 1^ . . 2 . .", "b . . 3 . . 1^ .", ". . . . . . . ."], .5, vel=.45, restart=False)
    p.bus("low", -8, "wide", .2).bass("basses", whole, "R", vel=.45, low=29)
    drum = p.bus("drum", -8, "cathedral", .5)
    drum.beat("boom@33", ["X.......", "......o."], 4, step=.5, vel=.5)
    drum.beat("block@62", ["..o..o..", "...o...."], 8, 16, step=.5, vel=.35, pan=.5)
    p.bus("air", -14, "deep", .3).texture(lambda s, r: air(s, r, 100, 900, .08, 1.0))
    return p


@piece("choir", "D dorian", "the Choir")
def choir():
    """Voices of stone: fifths as old as singing, the song at half its pace in the depth, and the same song above it, later, in canon."""
    p = Piece("choir", 48, 4, 24, loudness=-20, human=.03, tail=6, contour=[(0, -1), (8, .5), (16, 1.5), (21, 0), (24, -1)])
    ground = p.set("D5 | D5 | F5/D:2 G5/D:2 | D5 | D5 | C5/D | Bb5/D:2 F/D:2 | D5 | Dm9 | F/C | Bbmaj7 | Am7 | Gm9 | Dm/F | C/E | Dm | Bbmaj9 | F/A | Gm9 | Am7 | Bb6 | C/D | D5 | D5", 3, 45, 66)
    p.bus("sub", -11, "deep", .2).bass("sub", ground, "R", vel=.5, low=26)
    stones = p.bus("stones", -1, "deep", .7)
    stones.pad("stone", ground, vel=.55, dyn=[(0, .5), (8, .9), (16, 1.15), (22, .7), (24, .5)])
    slow = "A2:2 D3 | C3:1 A2 G2:2 | F2:2 G2 | A2:4' | A2:2 D3 | E3:1 F3 E3:2 | D3:1 C3 A2:2 | D3:4' |"
    depth = p.bus("depth", 0, "deep", .6, pan=-.1)
    depth.play("stone", slow, 4, .62)
    depth.play("stone", slow, 14, .66)
    above = p.bus("above", -3, "cathedral", .8, pan=.15)
    above.play("women", "E5:2 A5 | G5:1 E5 D5:2 | C5:2 D5 | E5:4' |", 6, .42, oct=-1)
    above.play("women", "A4:2 D5 | C5:1 A4 G4:2 | F4:2 G4 | A4:4' | A4:2 D5 | E5:1 F5 E5:2 | D5:1 C5 A4:2 | D4:4' |", 15, .55)
    cups = p.bus("cups", -7, "deep", .9)
    cups.play("cup", "D5:4 | r:2 A5 | r:4 | F5:4 | r:4 | C6:2 A5 | r:4 | G5:4 |", 0, .4, times=3)
    glow = p.bus("glass", -7, "deep", .8, pan=.2)
    glow.play("glass", "r:4 | r:4 | A5:4 | G5:2 F5 | E5:4 | D5:4' | r:4 | r:4 | F5:4 | E5:2 G5 | F5:2 D5 | C5:2 E5 | D5:4' | r:4 | r:4 | r:4 |", 8, .42)
    p.bus("iron", -13, "deep", .8).texture(lambda s, r: bowed_metal(s, 50, r, .012, 10, .1))
    bells = p.bus("bell", -8, "deep", 1.0, dry=.3)

    for bar, midi in ((0, 38), (8, 38), (12, 43), (16, 46), (22, 38)):
        bells.hit("tide_bell", bar, 0, midi, .5)

    p.bus("air", -14, "deep", .4).texture(lambda s, r: air(s, r, 90, 800, .06, 1.0))
    return p
