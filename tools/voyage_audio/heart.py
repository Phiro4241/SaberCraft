"""Phase 34: the songs of people: played once, with an end (films, talks, the morning after), and the short signs of the music."""

from .instruments import VOICES, air
from .mix import Piece
from .themes import CREW, FATHER, FATHER_CHORDS, LULLABY, SEA, piece


@piece("lullaby", "D dorian", "the Quay Song, hummed; then played")
def lullaby():
    """First one voice, breath and all, in a room. Then the same tune in the hands of a harp, a cello, somebody else's voice below it."""
    p = Piece("lullaby", 66, 4, 19, loop=False, loudness=-19, human=.018, tail=5, fade=3,
              tempo=[(0, 1), (3.5, .95), (4, 1), (7.4, .82), (8, .95), (12, 1), (15.4, .84), (16, .92), (19, .75)])
    voice = p.bus("child", 1, "hall", .3)
    voice.play("child", LULLABY, 1, .58, arc=.2, breathe=True)
    voice.play("child", LULLABY, 9, .55, arc=.2, breathe=True)
    below = p.bus("alto", -3, "hall", .4, pan=-.15)
    below.play("alto", "F4:2 E4 | D4:1 E4 F4:2' | F4:2 G4:1 A4 | Bb4:1 E4 F4:2' |", 9, .5, breathe=True)
    chords = "Dm9 | Fmaj7:2 Am7:2 | Bbmaj7:2 C/E:2 | Gm7:1.5 A7sus4:.5 Dm9:2"
    whole = p.set("Dm9 | " + chords + " | " + "Dm:2 C/E:2 | F:2 Am/E:2 | Bbmaj9:2 C6:2 | Gm9:1 Asus4:1 Dm:2 | " + "Bbmaj9 | Dm/A | G:2 Gm:2 | Dadd9 | Dadd9 | Dadd9 | Dadd9 | Dadd9 | Dadd9 | Dadd9", 4, 50, 74)
    p.bus("strings", -5, "wide", .55, hp=100).pad("sordino", p.set("Dm:2 C/E:2 | F:2 Am/E:2 | Bbmaj9:2 C6:2 | Gm9:1 Asus4:1 Dm:2 | Bbmaj9 | Dm/A | G:2 Gm:2 | Dadd9 | Dadd9", 4, 50, 72, wrap=False), 9, .5,
                                                       dyn=[(0, .3), (2, .8), (4, 1), (6, .9), (9, .3)])
    harp = p.bus("harp", -2, "wide", .4, pan=.2)
    harp.play("harp", "D3:.5 A3 F4 A3 E3 C4 G4 C4 | F3 C4 A4 C4 E3 C4 A4 C4 | Bb2 F3 D4 F3 C3 G3 E4 G3 | G2 D3 A2 E3 D3 A3 F4 A3 |"
                      " Bb2 F3 D4 A4 r A4 F4 D4 | A2 F3 D4 A4 r:2 | G2:.5 D3 B3 G4 G2 D3 Bb3 G4 | D3:.5 A3 E4 F#4 A4:2 | r:2 D5:2 |", 9, .48)
    bow = p.bus("cello", -1, "wide", .4, pan=-.1)
    bow.play("cello", "D4:2 F4 | E4:1 D4 A3:2' | B3:1 D4 Bb3:1.5 A3:.5 | A3:4~ | A3:4' |", 13, .5)
    p.bus("musicbox", -5, "hall", .4, pan=.1).play("musicbox", "r:4 | A5:1 D6 C6:.5 A5 G5:1 | r:4 | F5:1 G5 A5:2 | r:4 |", 13, .4, even=True)
    air_ = p.bus("room", -13, "hall", .1)
    air_.texture(lambda s, r: air(s, r, 200, 1500, .1, .8))
    return p


@piece("truth", "D minor", "what happened on the quay that night")
def truth():
    """A piano that looks for the words. The cello finds them. When it is said, the strings do not comfort, they only stay."""
    p = Piece("truth", 58, 4, 24, loop=False, loudness=-18, human=.02, tail=5, fade=3,
              tempo=[(0, .96), (3.5, .92), (4, 1), (7.5, .92), (8, 1.02), (14, 1.05), (15.6, .86), (16, .95), (20, .9), (24, .75)], contour=[(0, -2), (8, 0), (14, 1.5), (16, 0), (20, -1.5), (24, -3)])
    one = "Dm9 | Dm/C | Bbmaj7 | A7sus4:2 A7:2"
    two = "Dm | C/E | F | Gm7:2 A7/C#:2 | Dm:2 C:2 | Bbmaj7:2 F/A:2 | Gm9:2 Em7b5:2 | A7sus4:2 A7:2"
    three = "Bbmaj7 | F/A | Gm9 | Dm/F | Ebmaj7 | Bb/D:2 A7:2 | Dm9 | Dm9"
    keys = p.bus("piano", 0, "hall", .35, pan=-.05)
    keys.play("piano", "r:1 A4:1 F4 E4 | D4:3 r:1 | r:1 D4 F4 A4 | G4:2 E4:2 | r:1 A4 F4 G4 | A4:1.5 D5:.5 C5:1 A4 | Bb4:1.5 A4:.5 F4:1 D4 | E4:3 C#4:1 |", 0, .52, arc=.18)
    keys.play("piano", "D3+A3:4 | C3+A3:4 | Bb2+F3:4 | A2+E3:4 | D3+F3:4 | C3+F3:4 | Bb2+F3:4 | A2+G3:4 |", 0, .4)
    keys.play("piano", "D3:.5 A3 D4 F4 A4 F4 D4 A3 | E3 C4 E4 G4 C5 G4 E4 C4 | F3 C4 F4 A4 C5 A4 F4 C4 | G3 D4 F4 Bb4 C#3 A3 E4 G4 | D3 A3 D4 F4 C3 G3 E4 G4 | Bb2 F3 A3 D4 A2 F3 C4 F4 |"
                      " G2 D3 A3 Bb3 E3 Bb3 D4 G4 | A2 E3 A3 D4 A2 E3 A3 C#4 |", 8, .48)
    keys.play("piano", "r:4 | r:4 | r:4 | r:2 A4:1 F4 | G4:2 Bb4 | F4:1 D4 E4:2 | D4:4 | r:1 A4 D5:2 |", 16, .44)
    keys.play("piano", "Bb2+F3+D4:4 | A2+F3+C4:4 | G2+D3+Bb3:4 | F2+D3+A3:4 | Eb3+Bb3:4 | D3+Bb3:2 A2+E3 | D3+A3:4 | D2+D3:4 |", 16, .42)
    bow = p.bus("cello", 1, "wide", .4, pan=.1)
    bow.play("cello", "A3:1 D4 C4:.5 A3 G3:1 | C4:1.5 D4:.5 E4:1 G4 | F4:1.5 E4:.5 C4:1 A3 | Bb3:1 D4 E4 C#4 | F4:1.5 E4:.5 G4:1 E4 | F4:1 D4 A4:1.5 G4:.5 | F4:1 D4 Bb4:1.5 A4:.5 | G4:2 E4:1 C#4 |", 8, .72)
    bow.play("cello", "D4:3 C4:1 | A3:4' | Bb3:2 A3:1 G3 | A3:4' | G3:2 Eb4 | D4:2 C#4 | D4:4~ | D4:4' |", 16, .56)
    strings = p.bus("strings", -3, "wide", .5, hp=90)
    strings.pad("sordino", p.set(" | ".join((two, three)), 4, 52, 76, wrap=False), 8, .55, dyn=[(0, .3), (4, .9), (7, 1.25), (8, .8), (12, .7), (16, .3)])
    p.bus("violins", -3, "wide", .45, hp=200).play("violins", "A5:2 G5 | F5:4' | Bb5:1.5 A5:.5 G5:1 E5 | D5:2 E5:2' | r:4 | r:4 | r:4 | D6:4~ | D6:2 A5 | A5:4~ | A5:4' |", 12, .5, dyn=[(0, .7), (3, 1.2), (4, .6), (11, .5)])
    p.bus("low", -7, "wide", .2).bass("celli", p.set(" | ".join((two, three)), 3, 52, 70, wrap=False), "R", 8, .5, low=33)
    return p


@piece("farewell", "G major / E minor", "goodbyes")
def farewell():
    """A concertina and a guitar; people who will not say it. Somewhere in it is the harbour's tune, for the road."""
    p = Piece("farewell", 72, 4, 26, loop=False, loudness=-18, human=.016, tail=5, fade=3, tempo=[(0, 1), (7.6, .94), (8, 1), (15.6, .92), (16, 1), (22, .95), (26, .8)],
              contour=[(0, -1.5), (8, 0), (16, 1.5), (20, 0), (26, -2)])
    chords = "Gadd9 | D/F# | Em7 | Cmaj7:2 D:2 | G/B | Cadd9 | Am7:2 D7sus4:2 | G:2 D/F#:2"
    middle = "Em9 | Bm7/D | Cmaj9 | G/B | Am9 | Em/G | F | D7sus4:2 D:2"
    last = "G | D/F# | Em7 | Cmaj7 | G/B:2 Cadd9:2 | Am7:2 D7sus4:2 | Cm6 | Gadd9 | Gadd9 | Gadd9"
    whole = p.set(" | ".join((chords, middle, last)), 4, 50, 74)
    guitar = p.bus("guitar", -2, "hall", .25, pan=-.25, hp=80)
    guitar.arp("guitar", whole, ["b 1 2 3 2 1^ 3 2", "b 2 3 1^ 3 2 1 2"], .5, vel=.5, restart=False, dyn=[(0, .9), (16, 1.1), (22, .8), (24, .5), (25, 0.02), (26, .02)])
    song = "B4:1.5 A4:.5 G4:1 D4 | A4:2 F#4:1 D4 | G4:1.5 A4:.5 B4:1 D5 | E5:2 D5:2' | D5:1.5 C5:.5 B4:1 G4 | E4:1 G4 C5:1.5 B4:.5 | A4:1 G4 A4 D4 | G4:4' |"
    box = p.bus("concertina", 0, "hall", .35, pan=.1, hp=150)
    box.play("concertina", song, 0, .56)
    bow = p.bus("cello", 0, "wide", .4, pan=-.1)
    bow.play("cello", "G4:1.5 F#4:.5 E4:1 B3 | D4:2 F#4:1 A4 | G4:1.5 F#4:.5 E4:1 C4 | D4:4' | C4:1.5 D4:.5 E4:1 G4 | B4:2 A4:1 G4 | A4:1.5 G4:.5 F4:1 C5 | A4:2 F#4:2' |", 8, .66)
    bow.play("cello", "D4:2 B3 | A3:2 D4 | E4:2 G4 | G4:2 E4 | G4:2 E4:1 G4 | C5:2 A4 | A4:2 Eb4 | D4:4~ | D4:4' |", 16, .6)
    high_ = p.bus("fiddle", -1, "wide", .4, pan=.2, hp=190)
    high_.play("fiddle", song.replace("E4:1 G4 C5:1.5 B4:.5 | A4:1 G4 A4 D4 | G4:4'", "C5:1 B4 A4 G4 | Eb5:4~ | D5:4'"), 16, .62, oct=0)
    wood = p.bus("clarinet", -4, "hall", .4, pan=.3)
    wood.play("clarinet", "r:2 B4:1 D5 | F#5:2 D5 | E5:2 G5 | B4:4' | C5:2 E5 | E5:2 D5 | C5:2 A4 | C5:2 D5' |", 8, .45)
    p.bus("strings", -5, "wide", .5, hp=100).pad("sordino", whole, vel=.5, dyn=[(0, .15), (8, .8), (16, 1.2), (22, .8), (26, .2)])
    p.bus("bass", -6, "hall", .1, lp=1500).bass("upright", whole, "R:2.5 (5:.5 R:1", vel=.6, low=31, dyn=[(0, .8), (22, 1), (24, .5), (25, .05), (26, .02)])
    box.play("concertina", "G4+B4:4~ | G4+B4:4' |", 24, .34)
    return p


@piece("dawn", "D major", "the first light")
def dawn():
    """One note, very high; under it the sea's tune wakes, instrument by instrument, until it is day."""
    p = Piece("dawn", 66, 4, 19, loop=False, loudness=-17, human=.014, tail=6, fade=3.5, glue=.1, tempo=[(0, .95), (8, 1), (15, 1), (16, .9), (19, .8)],
              contour=[(0, -5), (4, -3.5), (8, -1.5), (12, .5), (16, 1), (19, -2)])
    chords = "Dadd9 | Dadd9 | G/D | Dadd9 | D | Bm7 | Cmaj9 | Am7 | D/F# | C | G/B:2 Asus4:2 | D:2 A/C#:2 | Bm7:2 G:2 | D/F#:2 G:2 | Em7:2 A7sus4:2 | D | Gadd9 | Dadd9 | Dadd9"
    whole = p.set(chords, 4, 50, 76, wrap=False)
    tune = SEA
    p.bus("one", -8, "cathedral", .7).play("harmonics", "A6:4~ | A6:4~ | A6:4~ | A6:4' | F#6:4 | A6:4 | G6:4 | G6:4' | A6:4 | G6:4 | G6:2 E6 | F#6:2 E6' | F#6:2 G6 | A6:2 B6 | G6:2 E6 | F#6:4~ | F#6:4' |", 0, .45)
    reed_ = p.bus("flute", -1, "cathedral", .5, pan=.15)
    reed_.play("flute", "D5:2 A5:1.5 B5:.5 | A5:3 F#5:1 |", 2, .5)
    reed_.play("flute", "r:2 F#5:1 A5 | D6:4 | r:2 E5:1 G5 | C6:4' | A5:2 F#5:1 D6 | C6:2 G5 | B5:2 D6 | A5:4' |", 4, .5)
    bow = p.bus("cello", 0, "wide", .4, pan=-.1)
    bow.play("cello", tune, 4, .62, oct=-1, shift=7)
    horns = p.bus("horns", 0, "wide", .4)
    horns.play("horns", "D4:2 A4:1.5 B4:.5 | C5:2 B4:1 G4 | A4:2 E4:1.5 F#4:.5 | D4:2 E4:2' | D4:2 G4:1.5 A4:.5 | A4:1 F#4 D5:1.5 C#5:.5 | B4:2 A4:1 E4 | F#4:4~ | F#4:4' |", 8, .74, dyn=[(0, .7), (4, 1.1), (7, 1), (9, .6)])
    p.bus("violins", -1, "wide", .4, hp=190).play("violins", "D5:2 A5:1.5 B5:.5 | A5:1 F#5 D6:1.5 E6:.5 | D6:2 C#6:1 E5 | F#5:2 A5 | B5:4 | A5:4~ | A5:4' |", 12, .74, dyn=[(0, .9), (3, 1.1), (6, .4)])
    p.bus("strings", -3, "wide", .45, hp=90).pad("violas", whole, vel=.55, dyn=[(0, .2), (4, .5), (8, .8), (12, 1.15), (15, 1.1), (19, .25)])
    harp = p.bus("harp", -3, "wide", .4, pan=-.3)
    harp.arp("harp", whole, ["b 1 2 3 1^ 2^ 3^ 2^", "b 2 3 1^ 2^ 3^ 2^ 1^"], .5, vel=.5, restart=False, dyn=[(0, .02), (3.9, .02), (4, .7), (12, 1.1), (16, .8), (17, .4), (18, .02), (19, .02)])
    voices = p.bus("women", -4, "cathedral", .6)
    voices.pad("women", p.set("D/F# | C | G/B:2 Asus4:2 | D:2 A/C#:2 | Bm7:2 G:2 | D/F#:2 G:2 | Em7:2 A7sus4:2 | D | Gadd9 | Dadd9", 3, 62, 79, wrap=False), 8, .5, dyn=[(0, .3), (5, 1.1), (8, 1), (10, .3)])
    p.bus("low", -5, "wide", .2).bass("basses", whole, "R", vel=.55, low=26, dyn=[(0, .2), (8, .8), (12, 1.1), (19, .3)])
    fx = p.bus("fx", -6, "cathedral", .4)
    fx.hit("swell", 12, 0, 60, .8, 0, 3.4).hit("clear_bell", 12, 0, 62, .8).hit("clear_bell", 15, 0, 62, .7).hit("clear_bell", 17, 0, 50, .6).hit("gong", 12, 0, 38, .5)
    p.bus("drum", -5, "cathedral", .4).beat("timpani@38", ["X.......", "x......."], 12, 4, step=.5, vel=.6)
    return p


@piece("hale", "F# minor", "Hale, and what they hold him with")
def hale():
    """Correct to the last button: a clarinet and a piano in step. Only where a name should be the step falters."""
    p = Piece("hale", 63, 4, 18, loop=False, loudness=-18.5, human=.014, tail=5, fade=3, tempo=[(0, 1), (3.7, .94), (4, 1), (11.6, .9), (12, .95), (15, .95), (18, .8)])
    middle = "Dmaj7 | A/C# | Bm7 | F#m/A | Gmaj7 | D/F# | G#m7b5 | C#sus4:2 C#7:2"
    last = "Dmaj7 | A/C# | Bm9 | C#7sus4 | F#m9 | F#m9"
    whole = p.set(" | ".join((FATHER_CHORDS, middle, last)), 4, 49, 73, wrap=False)
    wood = p.bus("clarinet", 0, "hall", .35, pan=.08)
    wood.play("clarinet", FATHER, 0, .56)
    wood.play("clarinet", "F#4:1.5 E4:.5 C#4:1 E4 | D4:1 F#4 A4:2' | C#5:1.5 B4:.5 A4:1 C#5 | r:4 | r:4 | r:4 |", 12, .5)
    keys = p.bus("piano", -1, "hall", .35, pan=-.12)
    keys.play("piano", "F#2+C#3:1 A3 C#4 A3 | E2+C#3:1 A3 C#4 A3 | D3:1 A3 C#4 F#4 | C#3:1 G#3 F4 G#3 | D3:1 A3 C#4 F#4 | C#3:1 A3 E4 A3 | B2:1 F#3 A3 D4 | A2:1 F#3 C#4 F#3 | G2:1 D3 F#3 B3 | F#2:1 D3 A3 D4 |"
                      " G#2:1 D3 F#3 B3 | C#3:1 G#3 F4 G#3 | D3:1 A3 C#4 F#4 | C#3:1 A3 E4 A3 | B2:1 F#3 C#4 D4 | C#3:1 F#3 B3:2 | F#2+C#3:4 | F#2+C#3+A3:4 |", 0, .42)
    # Her: steps of a scale, counted.
    small = p.bus("celesta", -2, "hall", .45, pan=.3)
    small.play("celesta", "A4:.5 B4 C#5 D5 E5 F#5 E5:1 | r:4 | F#4:.5 G#4 A4 B4 C#5:1 r | r:4 | B4:.5 C#5 D5 E5 F#5 G5 F#5:1 | r:4 | r:4 | r:4 | r:4 | r:4 | r:4 | r:4 | A4:.5 B4 C#5 D5 E5 F#5 r:1 | r:4 |", 4, .44)
    bow = p.bus("cello", 0, "wide", .4, pan=-.05)
    bow.play("cello", "F#4:2 A4:1.5 G#4:.5 | E4:3 C#4:1 | D4:1.5 E4:.5 F#4:1 B3 | C#4:4' | B3:1.5 C#4:.5 D4:1 G4 | F#4:3 D4:1 | B3:1 D4 G#4:1.5 F#4:.5 | G#4:2 F4:2' |", 4, .64)
    bow.play("cello", "F#3:4~ | F#3:4' |", 16, .4)
    p.bus("strings", -5, "wide", .5, hp=100).pad("sordino", whole, vel=.48, dyn=[(0, .2), (4, .8), (10, 1.2), (12, .8), (18, .3)])
    return p


@piece("elin", "C major", "Elin, who counts")
def elin():
    """Six steps up, always counted aloud. Pizzicato, a celesta, a clarinet that takes her seriously; her own small way of humming the song."""
    p = Piece("elin", 92, 4, 26, loop=False, loudness=-19, human=.01, tail=4, fade=2.5, tempo=[(0, 1), (15.7, .94), (16, .9), (20, .92), (22, 1), (24.5, .9), (26, .8)])
    chords = "C | Am7 | F | G7sus4:2 G:2 | C/E | F | Dm7:2 G7:2 | C"
    song = "Am:2 F:2 | C/E:2 G:2 | F:2 C/E:2 | Dm7:1 G7sus4:1 Am:2"
    whole = p.set(" | ".join((chords, chords, "Fmaj7 | C/E | Dm7 | G7sus4", song.replace("Am:2 F:2", "Am:2 F:2"), "C | C")), 4, 52, 74, wrap=False)
    small = p.bus("celesta", 0, "hall", .35, pan=.12)
    count = "C5:.5 D5 E5 F5 G5 A5 G5:1 | E5:.5 G5 E5 D5 C5:2 | A4:.5 B4 C5 D5 E5 F5 E5:1 | D5:.5 C5 D5 E5 D5:2 | E5:.5 F5 G5 A5 B5 C6 B5:1 | A5:.5 G5 F5 E5 D5:2 | F5:.5 E5 D5 C5 B4 D5 G4:1 | C5:2 r:2 |"
    small.play("celesta", count, 0, .56)
    small.play("celesta", count, 8, .56)
    hops = p.bus("pizz", -3, "hall", .25, pan=-.2)
    hops.arp("pizz", whole, "b . 2 . 1 . 3 .", .5, vel=.56, restart=False, dyn=[(0, .8), (16, .5), (20, .4), (24, .8), (25, .1), (26, .02)])
    wood = p.bus("clarinet", -1, "hall", .35, pan=.25)
    wood.play("clarinet", "E4:2 G4:1 E4 | C4:2 E4:2' | F4:2 A4:1 C5 | B4:2 G4:2' | G4:2 C5:1 G4 | A4:2 F4 | D4:1 F4 G4 F4 | E4:4' |", 8, .5)
    voice = p.bus("child", 1, "hall", .4)
    voice.play("child", "E4:1 A4 G4:.5 E4 D4:1 | C4:1 D4 E4:2' | E4:1 A4 B4:.5 C5 B4:1 | A4:.5 G4 E4:1 A4:2' |", 20, .5, oct=0, breathe=True)
    p.bus("strings", -5, "wide", .5, hp=110).pad("sordino", whole, vel=.45, dyn=[(0, .1), (8, .6), (16, 1.1), (20, .9), (24, .6), (26, .2)])
    p.bus("cello", -2, "wide", .4, pan=-.1).play("cello", "A3:2 C4:1 F4 | E4:3 C4:1 | D4:1.5 E4:.5 F4:1 A4 | G4:2 D4:2' |", 16, .54)
    small.play("celesta", "C5:.5 D5 E5 F5 G5 A5 r:1 | C6:4 |", 24, .44)
    return p


@piece("epilogue", "D major", "the morning after: free walk through the town")
def epilogue():
    """A hand's breadth of water in the dock. The harbour's tune in the major, the song in the major, and in the end both at once, which they always could. 6/8, a loop."""
    p = Piece("epilogue", 176, 6, 64, loudness=-18, human=.011, glue=.2, drive=.1, tempo=[(0, 1), (31.5, .97), (32, 1), (63, .97), (64, 1)],
              contour=[(0, -1.5), (8, -.5), (24, 0), (40, 1), (56, 0), (64, -1.5)])
    vamp = "D | Gadd9/D | D | A7sus4/D"
    # The harbour's tune a fourth up, turned to the light.
    town = "D | A/C# | G | Em7:3 A/C#:3 | D/F# | G:3 A:3 | Bm:3 A:3 | D"
    song = "D:3 G/B:3 | D/A:3 A:3 | D/F#:3 G:3 | D:3 A/C#:3 | Bm:3 G:3 | A:3 F#m:3 | G:3 D/F#:3 | Em7:3 A7sus4:3"
    whole = p.set(" | ".join((vamp, "D | Gadd9/D | D | A7sus4/D", town, town, song, song, song, "Gadd9 | D/F# | Em7 | A7sus4 | Gadd9 | D/F# | Em7:3 A7sus4:3 | D")), 4, 52, 74)
    light = "A5:2 G5:1 A5:2 F#5:1 | E5:2 D5:1 C#5:2 E5:1 | D5:3 B4:2 C#5:1 | D5:2 E5:1 C#5:2 E5:1 | A5:2 G5:1 A5:2 B5:1 | B5:2 A5:1 G5:2 E5:1 | F#5:2 E5:1 E5:2 C#5:1 | D5:5 r:1 |"
    sung = "A4:3 D5 | C#5:2 A4:1 G4:3 | F#4:3 G4 | A4:6' | A4:3 D5 | E5:2 F#5:1 E5:3 | D5:2 C#5:1 A4:3 | D4:6' |"
    box = p.bus("accordion", -1, "plaza", .28, pan=-.12, hp=180)
    box.play("accordion", light, 8, .58)
    # In counterpoint to the song.
    box.play("accordion", "F#5:2 E5:1 F#5:2 G5:1 | F#5:2 E5:1 C#5:3 | D5:2 E5:1 D5:2 B4:1 | F#5:2 E5:1 C#5:2 E5:1 | F#5:2 E5:1 D5:2 B4:1 | C#5:2 D5:1 C#5:3 | B4:2 C#5:1 D5:2 A4:1 | G4:2 B4:1 A4:3' |", 40, .56)
    bow = p.bus("fiddle", -1, "plaza", .32, pan=.22, hp=190)
    bow.play("fiddle", light, 16, .62)
    bow.play("fiddle", sung, 40, .64, oct=0)
    song_ = p.bus("song", 0, "wide", .4)
    song_.play("cello", sung, 24, .64, oct=-1)
    song_.play("women", sung, 32, .62)
    song_.play("crowd", sung, 32, .55, oct=-1)
    song_.play("crowd", sung, 40, .6, oct=-1)
    song_.play("flute", "r:6 | r:3 A5:2 G5:1 | F#5:3 B5 | A5:6' | r:6 | r:3 C#6:2 A5:1 | B5:3 A5 | G5:6' |", 32, .5)
    song_.play("clarinet", "B4:3 D5 | A4:6' | G4:3 B4 | C#5:3 E5' | D5:3 B4 | A4:3 F#4 | G4:3 E4 | F#4:6' |", 48, .5)
    guitar = p.bus("guitar", -4, "plaza", .18, pan=-.4, hp=90)
    guitar.arp("guitar", whole, ["b 1 2 3 2 1", "b 2 3 1^ 3 2"], 1, vel=.52, restart=False, dyn=[(0, .8), (40, 1), (56, .7), (64, .8)])
    picks = p.bus("mandolin", -6, "plaza", .22, pan=.4, hp=180)
    picks.arp("mandolin", whole, "1 2 3 1^ 3 2", 1, vel=.45, restart=False, oct=0, dyn=[(0, .02), (7.9, .02), (8, .8), (24, .5), (40, 1), (55, .8), (56, .3), (60, .02), (64, .02)])
    harp = p.bus("harp", -5, "wide", .4, pan=.3)
    harp.play("harp", "D4:1 A4 D5 F#5:3 | r:6 | D4:1 G4 B4 D5:3 | r:6 | D4:1 A4 D5 A5:3 | r:3 F#5:1 E5 D5 | D4:1 G4 B4 E5:3 | r:6 |", 0, .5)
    harp.play("harp", "G3:1 D4 A4 B4:3 | F#3:1 D4 A4 D5:3 | E3:1 B3 G4 D5:3 | A3:1 E4 G4 D5:3 | G3:1 D4 A4 B4:3 | F#3:1 D4 A4 F#5:3 | E3:1 B3 G4 A3 E4 G4 | D3:1 A3 F#4 D5:3 |", 56, .5)
    p.bus("strings", -5, "wide", .45, hp=100).pad("sordino", whole, vel=.5, dyn=[(0, .4), (8, .6), (24, .9), (40, 1.15), (56, .7), (64, .4)])
    p.bus("bass", -5, "plaza", .06, lp=1700).bass("upright", whole, "R:2 (5:1", vel=.68, low=33)
    drum = p.bus("drum", -8, "plaza", .22)
    drum.beat("doum@38", ["X..x..", "X..x.o"], 8, 48, step=1, vel=.62, dyn=[(0, .6), (16, .8), (32, 1), (48, .5)])
    drum.beat("tek@48", ["..o.oo", "..ooox"], 16, 32, step=1, vel=.42, pan=.12)
    water = p.bus("water", -9, "wide", .6, echo=(2, .4, .4))
    # Water, a hand high.
    water.play("cup", "r:4 A6:1 F#6 | r:6 | r:2 D6:1 r:3 | r:5 E6:1 | r:6 | r:1 B6 r:4 | r:3 A6:1 r:2 | r:6 |", 0, .32, times=8)
    bells = p.bus("bell", -8, "cathedral", .7, pan=.4, dry=.4)

    for bar, midi in ((0, 50), (24, 57), (32, 50), (40, 57), (48, 50)):
        bells.hit("clear_bell", bar, 0, midi, .55)

    return p


@piece("credits", "A minor to D major", "the end: all of it once more")
def credits():
    """The harbour, the dry sea, the crew, the child; and the lamp. With an end."""
    p = Piece("credits", 96, 4, 62, loop=False, loudness=-16.5, human=.01, tail=6, fade=4, glue=.25, drive=.15,
              tempo=[(0, 1), (15.7, .95), (16, 1.02), (31.7, .95), (32, 1), (39.5, .85), (40, .8), (47.7, .72), (48, .92), (55.7, .85), (56, .8), (62, .66)],
              contour=[(0, 0), (16, .5), (30, 1), (32, 0), (40, -2.5), (47, -1), (48, 1), (56, 0), (62, -3)])
    # The harbour's tune in four, broad.
    town = "Am | G/B:2 G:2 | Fmaj7 | Dm7:2 G:2 | C | D/F#:2 G:2 | F:2 Em7:2 | Am"
    sea = "D | Bm7 | Cmaj9 | Am7 | D/F# | C | G/B:2 Asus4:2 | D"
    crew = "F | C/E | Dm7:2 Bb:2 | C | F/A | Bb | Gm7:2 C7sus4:2 | F:2 A7:2"
    song = "D:2 G:2 | D/F#:2 A:2 | Bm:2 A/C#:2 | D:2 A/C#:2 | Bm:2 G:2 | A:2 F#m:2 | Em7:2 D/F#:2 | G:2 A7sus4:2"
    quiet = "Dm9 | F/C | Bbmaj7 | F/A | Gm9 | Am7 | Bbmaj7 | A7sus4:2 A7:2"
    whole = p.set(" | ".join((town, town, sea, sea, crew, quiet, song, "Gadd9 | D/F# | Gm6/Bb | Dadd9/A | Dadd9 | Dadd9")), 4, 50, 75, wrap=False)
    wide_town = "E5:1.5 D5:.5 E5:1 C5 | B4:1.5 A4:.5 G4:1 B4 | A4:2 E4:1 G4 | A4:1 B4 C5 D5 | E5:1.5 D5:.5 E5:1 G5 | F#5:1.5 E5:.5 D5:1 B4 | C5:1.5 B4:.5 A4:1 G4 | A4:4' |"
    box = p.bus("accordion", -1, "hall", .28, pan=-.15, hp=170)
    box.play("accordion", wide_town, 0, .66)
    box.play("accordion", "F5:1 G5 A5:2 | G5:2 E5 | F5:1 A5 D5:2 | E5:4' | C5:1 F5 A5:2 | Bb5:1 A5 F5:2 | G5:1 F5 E5 G5 | F5:2 E5:2' |", 32, .5)
    bow = p.bus("fiddle", 0, "hall", .32, pan=.2, hp=190)
    bow.play("fiddle", wide_town, 8, .7)
    horns = p.bus("horns", 0, "wide", .35)
    horns.play("horns", SEA, 16, .76, shift=-5)
    horns.play("horns", SEA, 24, .84, shift=-5)
    horns.play("horns", "A4:2 D5 | C#5:1 A4 G4:2 | F#4:2 G4 | A4:4' | A4:2 D5 | E5:1 F#5 E5:2 | D5:1 C#5 A4:2 | D5:4' |", 48, .84, oct=0)
    high_ = p.bus("violins", -1, "wide", .38, hp=190)
    high_.play("violins", SEA, 24, .8, shift=7)
    high_.play("violins", "r:4 | r:2 E5:1 G5 | C6:4 | B5:2 G5 | E5:2 G5 | A5:2 D5 | A5:2 G5 | E5:4' |", 8, .55)
    high_.play("violins", "A5:2 D6 | C#6:1 A5 G5:2 | F#5:2 G5 | A5:4' | A5:2 D6 | E6:1 F#6 E6:2 | D6:1 C#6 A5:2 | D6:4' |", 48, .82)
    crew_ = p.bus("guitar", 0, "hall", .25, pan=.1)
    crew_.play("guitar", CREW + " C4:.5 F4 G4 A4:1.5 C5:.5 D5 | F5:1.5 D5:.5 Bb4:2 | Bb4:.5 A4 G4 F4 G4:2 | F4:2 E4:2 |", 32, .74, oct=0)
    child = p.bus("child", 1, "cathedral", .45)
    child.play("child", "A4:2 D5 | C5:1 A4 G4:2 | F4:2 G4 | A4:4' | A4:2 D5 | E5:1 F5 E5:2 | D5:1 C5 A4:2 | D4:4' |", 40, .56, breathe=True)
    keys = p.bus("piano", -2, "wide", .4, pan=-.1)
    keys.arp("piano", p.set(quiet, 4, 50, 72, wrap=False), "b 1 2 3 1^ 3 2 1", .5, 40, .46)
    keys.play("piano", "D5:2 A4 | F#4:2 D4 | Bb4:2 G4 | A4:4 | r:2 A5:1 D6 | r:4 |", 56, .46)
    guitar = p.bus("strum", -5, "hall", .15, pan=-.4, hp=100)
    guitar.arp("guitar", whole, ["b 1 2 3 2 1 2 3", "b 2 3 1^ 3 2 1 2"], .5, vel=.52, restart=False, dyn=[(0, .9), (24, 1), (39.9, .8), (40, .02), (47.9, .02), (48, 1), (56, .8), (58, .02), (62, .02)])
    p.bus("strings", -4, "wide", .45, hp=90).pad("violas", whole, vel=.55, dyn=[(0, .4), (8, .7), (24, 1.1), (32, .5), (40, .5), (48, 1.15), (56, .8), (62, .2)])
    voices = p.bus("voices", -2, "cathedral", .5)
    voices.play("women", "A4:2 D5 | C#5:1 A4 G4:2 | F#4:2 G4 | A4:4' | A4:2 D5 | E5:1 F#5 E5:2 | D5:1 C#5 A4:2 | D5:4' |", 48, .84)
    voices.pad("men", p.set(song, 3, 45, 64, wrap=False), 48, .7)
    bass = p.bus("bass", -4, "hall", .08, lp=1700)
    bass.bass("upright", whole, "R:1.5 R:.5 5:1 a:1", vel=.7, low=31, dyn=[(0, .9), (32, 1), (39.9, .8), (40, .02), (47.9, .02), (48, 1), (56, .6), (57, .02), (62, .02)])
    bass.bass("basses", whole, "R", vel=.6, low=28, dyn=[(0, .02), (16, .7), (24, 1), (32, .3), (40, .4), (48, 1.1), (62, .5)])
    drums = p.bus("drums", -3, "hall", .25, crest=13)
    drums.beat("doum@38", ["X..x..x.", "X..x..xo"], 0, 40, step=.5, vel=.62, dyn=[(0, .8), (16, 1), (32, .7), (40, .5)])
    drums.beat("tek@49", ["..o.x..o", "..o.x.oo"], 4, 34, step=.5, vel=.45, pan=.15)
    drums.beat("taiko@33", ["X...x...", "X...x.x."], 24, 8, step=.5, vel=.72)
    drums.beat("taiko@33", ["X...x...", "X...x.x."], 48, 8, step=.5, vel=.8)
    fx = p.bus("fx", -7, "cathedral", .4)
    fx.hit("swell", 24, 0, 60, .8, 0, 2.4).hit("swell", 48, 0, 60, 1, 0, 3.5).hit("crash", 24, 0, 60, .7).hit("crash", 48, 0, 60, .8)

    for bar in (48, 52, 56, 60):
        fx.hit("clear_bell", bar, 0, 62 if bar < 60 else 50, .7, .3)

    return p


# --- Signs: a few seconds over whatever plays ----------------------------------------------------------------------


def _sign(name, seconds, loudness, **how):
    return Piece(name, 60, seconds, 1, loop=False, loudness=loudness, tail=0, fade=min(1.5, seconds / 3), human=.004, quality=2, **how)


@piece("sting_danger", "D", "somebody has seen you")
def sting_danger():
    p = _sign("sting_danger", 4, -17)
    p.bus("brass", 0, "wide", .5).play("trombones", "D3+Ab3+Eb4:1.5>~ r:2.5 |", 0, .95)
    p.bus("bows", -2, "wide", .4).play(VOICES["violins"].but(attack=.02, scoop=200), "Eb5+A5:1.8> r:2.2 |", 0, .9)
    p.bus("drum", -1, "cathedral", .5, crest=12).hit("taiko", 0, .02, 31, 1).hit("gong", 0, 0, 36, .7).hit("crash", 0, 0, 60, .6)
    return p


@piece("sting_clear", "D", "it is over")
def sting_clear():
    p = _sign("sting_clear", 6, -20)
    p.bus("strings", -2, "cathedral", .6).play("sordino", "D3+A3+E4+F4:1.6 D3+A3+D4+F#4:3.4 r:1 |", 0, .6)
    p.bus("harp", -2, "cathedral", .5).play("harp", "D3:.4 A3 E4 A4 D5:3.4 r:1 |", 0, .5)
    p.bus("bell", -4, "cathedral", .8, dry=.4).hit("clear_bell", 0, 1.6, 62, .5)
    return p


@piece("sting_find", "D", "something found")
def sting_find():
    p = _sign("sting_find", 4, -20)
    p.bus("handpan", 0, "cathedral", .5).play("handpan", "A4:.22 D5 C5:.16 A4 r:3.24 |", 0, .7)
    p.bus("cups", -5, "cathedral", .8).play("cup", "r:.5 D6:3.5 |", 0, .5)
    p.bus("strings", -7, "cathedral", .6).play("harmonics", "A5+D6:3 r:1 |", 0, .5)
    return p


@piece("sting_place", "G", "a new place")
def sting_place():
    p = _sign("sting_place", 8, -20)
    p.bus("horn", 0, "cathedral", .6).play("horns", "G3:1 D4:.9 E4:.4 D4:3.2' r:2.5 |", 0, .55)
    p.bus("strings", -4, "cathedral", .6).play("violas", "G3+D4+A4:2.3 F3+C4+A4:1.4 G3+D4+B4:2.6 r:1.7 |", 0, .5)
    p.bus("bell", -6, "cathedral", .9, dry=.4).hit("clear_bell", 0, 0, 55, .6)
    return p


@piece("sting_tide", "D", "the tide bells: the fog comes")
def sting_tide():
    p = _sign("sting_tide", 11, -19)
    bell_ = p.bus("bell", 0, "cathedral", .7)
    bell_.hit("tide_bell", 0, 0, 57, .8, -.2).hit("tide_bell", 0, 1.3, 62, .8, .2).hit("tide_bell", 0, 2.6, 60, .7, 0).hit("tide_bell", 0, 4.2, 45, .9, 0)
    p.bus("singer", -3, "deep", .7).play(VOICES["stone"].but(glide=.6, players=3), "r:4 D2:2.4~ A2:3.4~ r:1.2 |", 0, .7)
    p.bus("bows", -7, "cathedral", .6).play("sordino", "r:3 D3+A3:2.8 D3+Bb3:3.7 r:1.5 |", 0, .5)
    p.bus("fog", -10, "wide", .2).texture(lambda s, r: air(s, r, 90, 900, .3, 1.0))
    return p
