"""Phase 34: music of the harbour town and the houses round it."""

from .instruments import VOICES, air, bowed_metal
from .mix import Piece
from .themes import (CREW, CREW_CHORDS, HARBOUR_A, HARBOUR_A_CHORDS, HARBOUR_B, HARBOUR_B_CHORDS, HARBOUR_B_END, HARBOUR_B_END_CHORDS, KEEPER, KEEPER_CHORDS, LULLABY,
                     LULLABY_1, LULLABY_2, LULLABY_3, LULLABY_4, LULLABY_SWAY, piece)


@piece("keelhaven", "A dorian", "the harbour town by day")
def keelhaven():
    """Weathered and warm: accordion, mandolin, a fiddle, a frame drum, salt in a shaker. 6/8."""
    p = Piece("keelhaven", 192, 6, 64, loudness=-18, human=.009, glue=.25, drive=.12)
    vamp = "Am | Am/G | Fmaj7 | G:3 Em7:3"
    sway = "Am | Em7:3 G:3 | F:3 G:3 | Am7 | F | Em7 | F:3 Am/E:3 | Dm7:3 Esus4:3"
    sway2 = "Am | Em7:3 G:3 | F:3 G:3 | Am7 | F | Em7 | F:3 Em7:3 | Am:3 Em7:3"
    # vamp 0-4, A 4-20, B 20-36, vamp 36-40, the half forgotten song 40-56, A 56-64
    all_ = p.set(" | ".join((vamp, HARBOUR_A_CHORDS, HARBOUR_A_CHORDS, HARBOUR_B_CHORDS, HARBOUR_B_END_CHORDS, vamp, sway, sway2, HARBOUR_A_CHORDS)), 4, 50, 72)
    tune = p.bus("accordion", -1, "plaza", .22, pan=-.12, hp=180)
    tune.play("accordion", HARBOUR_A, 4, .62)
    tune.play("accordion", HARBOUR_B_END, 28, .7)
    tune.play("accordion", HARBOUR_A, 56, .72)
    bow = p.bus("fiddle", -2, "plaza", .3, pan=.25, hp=200)
    bow.play("fiddle", HARBOUR_A, 12, .6)
    bow.play("fiddle", "r:6 | G4:3 A4:2 B4:1 | r:6 | B4:3 D5 | r:6 | E5:3 C5 | A4:3 B4 | E5:5 r:1 |", 28, .5)
    bow.play("fiddle", "E4:3 A4 | B4:2 A4:1 G4:3 | C5:6 | B4:3 D5 | G5:3 E5 | A5:2 F#5:1 G5:3 | A5:3 G5 | E5:5 r:1 |", 56, .55)
    mando = p.bus("mandolin", -4, "plaza", .2, pan=.38, hp=180)
    mando.play("mandolin", HARBOUR_B, 20, .72)
    mando.play("mandolin", "r:1 E5 C5 r B4 A4 | r:1 D5 B4 r A4 G4 | r:1 C5 A4 r G4 E4 | r:1 A4 C5 r D5 B4 |", 4, .42, times=2)
    mando.play("mandolin", "A4:1 C5 E5 A5:2 G5:1 | E5:1 D5 C5 B4:3 | A4:1 C5 F5 A5:2 G5:1 | D5:1 E5 G5 E5:3 |", 36, .6)
    song = p.bus("song", -1, "plaza", .35, pan=-.05)
    song.play("clarinet", LULLABY_SWAY, 40, .6)
    song.play("cello", LULLABY_SWAY, 48, .62)
    song.play("flute", "r:6 | r:3 B5:2 A5:1 | G5:3 D5 | E5:6' | r:6 | r:3 E5:2 G5:1 | A5:3 G5 | E5:6' |", 48, .45)
    chords = p.bus("chords", -8, "plaza", .25, pan=-.3, hp=170)
    chords.arp("concertina", all_, ". . 1+2+3 . . 1+2+3", 1, vel=.42, hold=.55, dyn=[(0, .8), (4, .7), (20, 1), (36, .8), (40, .5), (56, 1.1), (64, .8)])
    guitar = p.bus("guitar", -5, "plaza", .15, pan=-.45, hp=90)
    guitar.arp("guitar", all_, ["b 1 2 3 2 1", "b 1 2 3 1 2"], 1, vel=.5, restart=False, dyn=[(0, .9), (40, .8), (56, 1.05), (64, .9)])
    bass = p.bus("bass", -5, "plaza", .06, lp=1800)
    bass.bass("upright", all_, "R:2 (5:1", vel=.72, low=33)
    pad = p.bus("pad", -11, "hall", .5, hp=160)
    pad.pad("sordino", p.set(" | ".join((HARBOUR_B_CHORDS, HARBOUR_B_END_CHORDS)), 3, 55, 76, wrap=False), 20, .5, dyn=[(0, .5), (12, 1), (16, .6)])
    pad.pad("sordino", p.set(" | ".join((sway, sway2)), 4, 52, 76, wrap=False), 40, .55, dyn=[(0, .5), (12, 1.1), (16, .6)])
    drum = p.bus("drum", -6, "plaza", .2)
    drum.beat("doum@38", ["X..x..", "X..x.o"], step=1, vel=.72, dyn=[(0, .7), (4, .9), (20, 1), (36, .6), (40, .45), (52, .7), (56, 1.05), (64, .7)])
    drum.beat("tek@48", ["..o.oo", "..ooox"], step=1, vel=.5, pan=.1, dyn=[(0, .5), (4, 1), (36, .7), (40, .25), (52, .6), (56, 1.1), (64, .5)])
    grain = p.bus("salt", -13, "plaza", .15, pan=.3)
    grain.beat("salt", "X.ox.o", step=1, vel=.7)
    grain.beat("jingle", ["......", "......", "......", "...x.o"], 20, 16, step=1, vel=.4)
    grain.beat("jingle", ["...x..", "...x.o"], 56, 8, step=1, vel=.45)
    far = p.bus("bell", -12, "wide", .9, pan=.5, hp=150, dry=.35)

    for bar, midi in ((0, 57), (19.5, 64), (38, 57), (40, 52)):
        far.hit("tide_bell", bar, 0, midi, .5)

    return p


@piece("keelhaven_night", "A minor", "the harbour town by night")
def keelhaven_night():
    """The same town with its shutters closed: harp, a clarinet, muted strings, the town's tune only in pieces."""
    p = Piece("keelhaven_night", 126, 6, 40, loudness=-19, human=.014, tempo=[(0, 1), (14, .97), (16, 1), (30, .96), (32, 1), (39, .95), (40, 1)])
    first = "Am9 | Fmaj7 | Cadd9/E | Em7 | Am9 | Fmaj9 | Dm9 | Esus4:3 E7:3"
    middle = "Fmaj7 | C/E | Dm9 | Am/C | Bbmaj7 | F/A | Dm7:3 Em7:3 | Am9"
    whole = p.set(" | ".join((first, first, middle, "Fmaj7 | Em7 | Am9 | Am9/G", first, "Fmaj7 | G6 | Am9 | Am9")), 4, 50, 74)
    p.bus("strings", -5, "wide", .5, hp=90).pad("sordino", whole, vel=.45, dyn=[(0, .5), (8, .8), (16, .8), (22, 1.15), (28, .7), (36, .8), (40, .5)])
    harp = p.bus("harp", -3, "wide", .35, pan=-.25, echo=(3, .35, .2))
    harp.arp("harp", whole, ["b 1 2 3 2^ 1^", "b 2 3 1^ . .", "b 1 3 2 1^ 2^", "b 2 1^ . 3 ."], 1, vel=.45, restart=False, spread=.25)
    solo = p.bus("clarinet", 0, "wide", .4, pan=.12)
    solo.play("clarinet", "E5:2 D5:1 E5:2 C5:1 | B4:2 A4:1 G4:3 | A4:6' | r:6 |", 4, .55, oct=-1)
    solo.play("clarinet", "E5:2 D5:1 E5:2 G5:1 | F5:2 E5:1 D5:2 B4:1 | C5:2 B4:1 A4:2 G4:1 | B4:6' |", 12, .6, oct=-1)
    solo.play("clarinet", "r:3 E4 | A4:2 B4:1 C5:3 | B4:2 G4:1 A4:3' | r:6 |", 32, .5)
    bow = p.bus("cello", 0, "wide", .4, pan=-.15)
    bow.play("cello", "C5:1 D5 E5 G5:3 | E5:2 D5:1 C5:3 | A4:1 B4 C5 E5:3 | D5:2 C5:1 G4:3' | F4:1 G4 A4 D5:3 | C5:2 A4:1 F4:3 | A4:3 G4 | E4:6' |", 16, .62, oct=-1)
    far = p.bus("glass", -7, "cathedral", .9, pan=.3, dry=.5)
    far.play("cup", "E5:3 A5 | G5:2 E5:1 D5:3 | C5:3 D5 | E5:6 |", 24, .5)
    far.play("cup", "r:3 A5 | r:6 | r:3 E5 | r:6 |", 0, .35)
    p.bus("concertina", -9, "wide", .5, pan=-.4).play("concertina", "r:3 A3+E4 | C4+G4:6' | r:6 | r:6 | r:3 A3+E4 | A3+F4:6' | r:6 | r:6 |", 28, .3)
    low_ = p.bus("bass", -8, "hall", .1)
    low_.bass("celli", whole, "R", vel=.45, low=33)
    low_.bass("upright", whole, "R:6", vel=.5, low=33)
    bells = p.bus("bell", -9, "cathedral", 1.0, pan=.45, dry=.3)

    for bar, midi in ((0, 45), (10, 57), (24, 45), (31, 52)):
        bells.hit("tide_bell", bar, 0, midi, .45)

    return p


MARKET_A = ("A4:1 D5 E5 F5:2 E5 | D5:1 E5 C5 D5:2 A4 | B4:1 C5 D5 E5:2 D5 | C5:1 B4 G4 A4:4 |"
            " A4:1 D5 E5 F5:2 G5 | A5:1 G5 F5 E5:2 C5 | D5:1 E5 F5 E5 D5 C5 B4 | D5:5 r:2 |")
MARKET_A_CHORDS = "Dm | Am7 | G | Am7 | Dm | F:3 C:4 | Dm:3 G:4 | Dm"
MARKET_B = ("F#5:3 G5:1 F#5 Eb5:2 | D5:3 Eb5:1 D5 C5:2 | Bb4:1 C5 D5 Eb5:2 D5 | C5:1 Bb4 A4 D5:4 |"
            " F#5:3 G5:1 A5 G5:2 | Bb5:1 A5 G5 F#5:2 Eb5 | D5:1 Eb5 F#5 Eb5 D5 C5 Bb4 | A4:5 r:2 |")
MARKET_B_CHORDS = "D | D:3 Cm:4 | Gm | D | D:3 Gm:4 | Gm:3 D:4 | Cm | D"


@piece("market", "D dorian / hijaz", "the market under the ribs")
def market():
    """Everybody at once: oud and qanun over seven quick steps (3+2+2), hands on skins, a hurdy-gurdy's drone."""
    p = Piece("market", 236, 7, 56, loudness=-17.5, human=.007, glue=.3, drive=.15)
    # intro 0-4, A 4-20, B 20-36, drums and questions 36-44, A 44-52, out 52-56
    vamp = "Dm | Dm | C/D | Dm"
    whole = p.set(" | ".join((vamp, MARKET_A_CHORDS, MARKET_A_CHORDS, MARKET_B_CHORDS, MARKET_B_CHORDS, "Dm | Dm | G/D | G/D | Dm | Dm | C/D | Am7", MARKET_A_CHORDS, vamp)), 4,
                  50, 74)
    oud = p.bus("oud", -1, "plaza", .2, pan=-.2, hp=90)
    oud.play("oud", MARKET_A, 4, .74, oct=-1, arc=.18)
    oud.play("oud", MARKET_A, 12, .76, oct=-1, arc=.18)
    oud.play("oud", MARKET_B, 28, .8, oct=-1, arc=.18)
    oud.play("oud", "D4:1 F4 G4 A4:2 r | r:7 | D4:1 F4 G4 B4:2 A4 | r:7 | A4:1 C5 A4 G4:2 F4 | r:7 | E4:1 F4 G4 E4 C4 A3 C4 | D4:3 r:4 |", 36, .8)
    oud.play("oud", MARKET_A, 44, .8, oct=-1, arc=.18)
    qanun = p.bus("qanun", -3, "plaza", .25, pan=.3, hp=200)
    qanun.play("qanun", MARKET_A, 12, .6)
    qanun.play("qanun", MARKET_B, 20, .66)
    qanun.play("qanun", "r:7 | r:3 A5:1 G5 F5 D5 | r:7 | r:3 B5:1 A5 G5 D5 | r:7 | r:3 C6:1 A5 G5 F5 | r:7 | r:3 A4:1 B4 C5 E5 |", 36, .62)
    qanun.play("qanun", MARKET_A, 44, .66)
    pipe = p.bus("flute", -3, "plaza", .3, pan=.12)
    pipe.play("flute", "A5:3 G5:4 | F5:3 E5:4 | D5:3 G5:4 | E5:7' | F5:3 A5:4 | C6:3 B5:4 | A5:3 G5:4 | A5:5 r:2 |", 44, .55)
    pipe.play("flute", MARKET_B, 28, .52)
    drone = p.bus("hurdy", -8, "plaza", .2, pan=-.35, hp=120)
    drone.play("hurdy", "D3+A3:7 | D3+A3:7 | D3+A3:7 | D3+A3:3> D3+A3:2> D3+A3:2> |", 0, .5, times=14)
    chords = p.bus("guitar", -6, "plaza", .15, pan=.5, hp=130)
    chords.arp("guitar", whole, "b 1+2 3 b 1+2+3 b 1+2", 1, vel=.5, restart=False)
    pans = p.bus("handpan", -7, "plaza", .3, pan=0)
    pans.arp("handpan", whole, ["0 . 2 3 . 1 .", "0 . 3 1^ . 2 3"], 1, vel=.55, restart=False, spread=.5)
    bass = p.bus("bass", -4, "plaza", .05, lp=1600)
    bass.bass("upright", whole, "R:3 5:2 8:2", vel=.75, low=33)
    drum = p.bus("drum", -3, "plaza", .15)
    drum.beat("doum@40", ["X..x...", "X..x.o."], step=1, vel=.8)
    drum.beat("tek@50", ["..o.xox", "..ooxox", "..o.xox", ".oxoxxx"], step=1, vel=.55, pan=.15)
    drum.beat("slap@46", ["...x...", "...x..x"], 36, 8, step=1, vel=.75, pan=-.1)
    drum.beat("tek@53", ["oxoxoxo", "oxxoxxo"], 36, 8, step=1, vel=.55, pan=-.3)
    drum.beat("clap", ["...X.x.", "...X.xx"], 20, 24, step=1, vel=.42, spread=.6, late=.008)
    drum.beat("clap", "...X.x.", 48, 8, step=1, vel=.45, spread=.6, late=.008)
    ring = p.bus("jingle", -12, "plaza", .15, pan=.35)
    ring.beat("jingle", ["x.ox.xo", "x.oxoxo"], 4, step=1, vel=.5)
    ring.beat("shaker", "oxooxox", step=1, vel=.55, pan=-.5)
    return p


CANTINA_A = ("D5:.5 G5 F#5 G5 Bb5:1 G5s | A5:.5 G5 F5 D5 Eb5:2 | C5:.5 Eb5 D5 C5 Bb4:1 G4s | A4:.5 Bb4 A4 F#4 D4:2 |"
             " D5:.5 G5 F#5 G5 Bb5:1 G5s | A5:.5 Bb5 A5 G5 F5:1 D5s | Eb5:.5 D5 C5 Bb4 A4:1 F#4s | G4:3 r:1 |")
CANTINA_A_CHORDS = "Gm | F7:2 Cm:2 | Cm:2 Gm:2 | D7 | Gm | Bb | Cm6:2 D7:2 | Gm"
CANTINA_B = ("F5:1.5 G5:.5 F5:1 D5 | Bb4:.5 C5 D5 F5 Eb5:2 | G5:1.5 A5:.5 G5:1 Eb5 | C5:.5 D5 Eb5 G5 F5:2 |"
             " D5:1.5 Eb5:.5 D5:1 Bb4 | G4:.5 A4 Bb4 D5 C5:2 | Eb5:1 D5 C5 Bb4 | A4:1.5 Bb4:.5 A4:2 |")
CANTINA_B_CHORDS = "Bb | Bb7:2 Eb:2 | Eb | Cm7:2 F7:2 | Gm | Gm/F:2 C7/E:2 | Cm7:2 Am7b5:2 | D7"


@piece("cantina", "G minor", "the cantina (a band of five)")
def cantina():
    """Five people on a stage the size of a table: clarinet, accordion, fiddle, guitar, bass, and a man with brushes. Swing."""
    p = Piece("cantina", 142, 4, 64, loudness=-17.5, swing=.14, human=.011, glue=.25, drive=.2)
    turn = "Gm | F7:2 Cm:2 | Cm:2 Gm:2 | D7 | Gm | Bb | Cm6:2 D7:2 | Gm:2 D7:2"
    whole = p.set(" | ".join((CANTINA_A_CHORDS, turn, CANTINA_B_CHORDS, CANTINA_A_CHORDS, turn, turn, CANTINA_B_CHORDS, turn)), 4, 53, 72)
    reed_ = p.bus("clarinet", 0, "tavern", .3, pan=-.15, hp=150)
    reed_.play("clarinet", CANTINA_A, 0, .66)
    reed_.play("clarinet", CANTINA_A, 8, .72)
    reed_.play("clarinet", CANTINA_A, 24, .74)
    # Its turn alone: up the chord, a chuckle, and down again.
    reed_.play("clarinet", ("r:.5 D5 G5 Bb5 D6:1 Bb5:.5 G5 | A5:1/3 Bb5 A5 F5:.5 Eb5 C5:1 Eb5s | G5:.5 Eb5 C5 Eb5 D5 Bb4 G4:1 | r:.5 F#4 A4 C5 Eb5 D5 C5 A4 |"
                            " Bb4:.5 D5 G5 Bb5 A5 G5:1.5 | r:.5 F5 D5 Bb4 F5:1 D5:.5 Bb4 | C5:.5 Eb5 A5 G5 F#5 A5 C6 A5 | Bb5:1 G5s G5:.5 A5 Bb5 B5 |"), 32, .7)
    reed_.play("clarinet", CANTINA_A, 56, .78)
    box = p.bus("accordion", -4, "tavern", .25, pan=.3, hp=170)
    box.play("accordion", CANTINA_B, 16, .66)
    box.arp("accordion", whole, ". 1+2+3 . 1+2+3", 1, vel=.4, hold=.35, dyn=[(0, .8), (15.9, .8), (16, 0.01), (23.9, .01), (24, 1), (64, .9)])
    bow = p.bus("fiddle", -2, "tavern", .3, pan=.1, hp=200)
    bow.play("fiddle", ("D5:.5 Eb5 D5 C5 Bb4:1 D5 | C5:.5 D5 Eb5 F5 G5:2~ | G5:.5 F5 Eb5 D5 G5:1 D5 | F#5:1/3 G5 F#5 Eb5:1 D5:1 A4s |"
                        " Bb4:.5 D5 G5 D5 Bb5:2~ | A5:.5 F5 D5 F5 Bb5:1 F5 | G5:.5 A5 G5 Eb5 D5 C5 A4 F#4 | G4:1.5 D5:.5 G5:2 |"), 40, .72)
    # The one tune nobody asked for (she has it from somewhere), over the bridge.
    bow.play("fiddle", "D5:2 G5 | F5:1 D5 C5:2 | Bb4:2 C5 | D5:4' | D5:2 G5 | A5:1 Bb5 A5:2 | G5:1 F5 D5:2 | D5:4' |", 48, .6)
    bow.play("fiddle", "Bb4:2 G4 | A4 G4 | G4:2 Bb4 | C5:4 | Bb4:2 D5 | D5:2 F5 | G5:2 F#5 | G5:3 r:1 |", 24, .42)
    comp = p.bus("guitar", -5, "tavern", .15, pan=-.5, hp=140)
    comp.arp("guitar", whole, "(b 1+2+3> (b 1+2+3>", 1, vel=.55, hold=.4, ring=.35)
    bass = p.bus("bass", -3, "tavern", .06, lp=1900)
    bass.bass("upright", whole, "R:1 3 5 a", vel=.74, low=34)
    kit = p.bus("kit", -7, "tavern", .2)
    kit.beat("brush", "x.o.X.oo", step=.5, vel=.6, pan=.1)
    kit.beat("shaker", "o.xxo.xx", step=.5, vel=.4, pan=.4)
    kit.beat("stomp", "X...x...", step=.5, vel=.55, dyn=[(0, .7), (24, .9), (32, .5), (48, .8), (56, 1.2), (64, .8)])
    kit.beat("block@79", ["........", "........", "........", "......xx"], step=.5, vel=.4, pan=-.35)
    hands = p.bus("hands", -9, "tavern", .3)
    hands.beat("clap", "..x...X.", 24, 8, step=.5, vel=.5, spread=.8, late=.01, human=.014)
    hands.beat("clap", "..x...X.", 56, 8, step=.5, vel=.6, spread=.8, late=.01, human=.014)
    return p


@piece("aboard", "F / D minor", "aboard the ship in flight")
def aboard():
    """The hold: a guitar somebody leans on, a felt piano, warm air from the engines; the crew's tune, and the song nobody says anything about."""
    p = Piece("aboard", 74, 4, 32, loudness=-19, human=.014, tempo=[(0, 1), (7, .985), (8, 1), (15, .97), (16, 1), (31, .97), (32, 1)])
    b_part = "Dm9 | Am7/C | Bbmaj7 | F/A | Gm9 | Dm7/F | Bbmaj7:2 C6:2 | Dm9:2 Dm/C:2 | Dm9 | C/E | F | Bbmaj9 | Gm7 | F/A | Bbadd9 | Csus4:2 C:2"
    whole = p.set(" | ".join((CREW_CHORDS, CREW_CHORDS, CREW_CHORDS, "F | C/E | Dm7:2 Bbadd9:2 | C:2 Fadd9:2", b_part)), 4, 50, 72)
    warm = p.bus("warm", -7, "hall", .4, hp=80)
    warm.pad("warm", whole, vel=.5, dyn=[(0, .7), (8, 1), (16, .9), (24, 1.2), (30, .8), (32, .7)])
    warm.sweep((0, 700), (8, 1400), (16, 900), (26, 2600), (32, 700))
    guitar = p.bus("guitar", -2, "hold", .25, pan=-.25, hp=80)
    guitar.arp("guitar", whole, ["b . 1 2 3 2 1 2", "b . 2 1 3 . 2 1", "b . 1 2 3 1^ 3 2", "b 1 2 3 . 2 1 ."], .5, vel=.5, restart=False, dyn=[(0, .9), (16, .8), (24, 1.05), (32, .9)])
    lead = p.bus("lead", 0, "hold", .3, pan=.1)
    lead.play("guitar", CREW, 4, .72, oct=1)
    lead.play("clarinet", CREW + " C4:.5 F4 G4 A4:1.5 C5:.5 D5 | E5:1.5 D5:.5 C5:1 G4 | A4:.5 C5 A4 G4:1.5 F4:.5 D4 | E4:2 F4:2' |", 8, .5)
    piano = p.bus("piano", -1, "hold", .35, pan=.2)
    piano.play("piano", LULLABY, 16, .52, arc=.16)
    piano.play("piano", "r:2 F3+C4:2 | r:2 E3+C4 | r D3+Bb3 | r E3+C4 | r:2 F3+C4:2 | r:2 G3+C4 | r Bb2+F3 | r C3+G3 |", 0, .34)
    piano.play("piano", "r:3 A5:.5 C6 | r:4 | r:3 G5:.5 A5 | r:4 | r:2 C6:.5 A5 G5 F5 | r:4 | r:4 | r:4 |", 20, .36)
    bow = p.bus("cello", -2, "hall", .4, pan=-.1)
    bow.play("cello", "A3:3 D4:1 | E4:2 C4 | C4:3 F4:1 | D4:4' | Bb3:2 D4 | C4:2 F4 | D4:1.5 E4:.5 F4:1 D4 | F4:2 E4:2' |", 24, .6)
    bow.play("cello", "F3:4 | E3:4' | r:4 | D3:4' |", 16, .4)
    bass = p.bus("bass", -6, "hold", .08, lp=1500)
    bass.bass("upright", whole, "R:2 (5:1 (a:1", vel=.6, low=33)
    touch = p.bus("touch", -13, "hold", .3, pan=.35)
    touch.beat("brush", "o...x...", 8, 8, step=.5, vel=.4)
    touch.beat("brush", "o...x..o", 24, 8, step=.5, vel=.45)
    touch.beat("tick@62", ["...o....", "......o."], 0, 32, step=.5, vel=.3, pan=-.4)
    return p


@piece("quay", "D dorian", "the lonely end of the quay, the lamp")
def quay():
    """Somebody waited here. The song a line at a time, and long nothing between; the last note is never the right one."""
    p = Piece("quay", 57, 4, 24, loudness=-20, human=.02, tempo=[(0, 1), (3, .95), (4, 1.02), (9, .95), (10, 1), (18, 1.04), (22, .93), (24, 1)],
              contour=[(0, -2), (6, -1), (14, 1), (18, 1), (22, -1), (24, -2)])
    whole = p.set("Dm9 | Dm9 | Fmaj7 | Am7 | Bbmaj9 | Bbmaj9 | Fmaj9/A | Gsus2 | Dm9 | Am7/C | Bbmaj7 | F/A | Gm9 | Dm/F | Em7b5 | A7sus4:2 A7:2 | Dm9 | C/D | Bbmaj7/D | Fmaj7/C | "
                  "Gm9/Bb | Asus4:2 A7:2 | Dm9 | Dm9", 4, 50, 74)
    p.bus("strings", -5, "cathedral", .6, hp=100).pad("sordino", whole, vel=.45, dyn=[(0, .35), (4, .7), (10, 1), (16, 1.1), (22, .5), (24, .35)])
    bow = p.bus("cello", 1, "wide", .45, pan=-.08)
    bow.play("cello", "A3:1 D4 C4:.5 A3 G3:1~ | G3:3' r:1 | r:4 | r:4 | F3:1 G3 A3:2~ | A3:3' r:1 |", 2, .6)
    bow.play("cello", "A3:1 D4 E4:.5 F4 E4:1 | C4:3 A3:1 | D4:1 F4 E4:.5 D4 A3:1 | C4:4' | Bb3:1 D4 G4:1.5 F4:.5 | F4:1 E4:.5 D4 A3:2 | G3:1 Bb3 E4:1.5 D4:.5 | D4:2 C#4:2' |", 8, .72)
    bow.play("cello", "D4:.5 C4 A3:1 E3:2~ | E3:4' |", 20, .5)
    reed_ = p.bus("ney", -2, "cathedral", .7, pan=.25)
    reed_.play("ney", "D5:1 A4 B4:.5 D5 E5:1~ | E5:3' r:1 | r:4 | A4:1 C5 A4:2' |", 16, .5)
    harp = p.bus("harp", -3, "cathedral", .5, pan=.3, echo=(1.5, .5, .4))
    harp.play("harp", "D3+A3:2 r | r:4 | r:3 A4:.5 G4 | F3+C4:2 r:2 | r:4 | r:3 F4:.5 G4 | A4:4 | D3+G3:4 | D3+A3:4 | r:4 | r:3 A4:.5 D5 | C5:4 | r:4 | F3+A3+D4:4 | r:4 | A2+E3+A3:4 |", 0,
              .5)
    harp.play("harp", "D3+A3+F4:4 | r:2 E5:1 D5 | D3+Bb3:4 | r:2 A4:1 C5 | Bb2+D4:4 | r:4 | D3+A3:3 A4:1 | D5:4 |", 16, .5)
    low_ = p.bus("low", -9, "wide", .2)
    low_.bass("celli", whole, "R", vel=.4, low=29)
    p.bus("sea", -16, "wide", .2).texture(lambda s, r: air(s, r, 200, 1800, .12, .9))
    far = p.bus("bell", -9, "cathedral", 1.0, pan=.5, dry=.3)

    for bar, midi in ((6, 50), (15, 45), (23, 50)):
        far.hit("tide_bell", bar, 0, midi, .45)

    return p


@piece("mistwharf", "F lydian", "the village on stilts")
def mistwharf():
    """Lanterns over the fog: a hammered dulcimer goes round and round, a concertina, a flute answers from another jetty. 3/4."""
    p = Piece("mistwharf", 88, 3, 48, loudness=-18.5, human=.012, tempo=[(0, 1), (15, .97), (16, 1), (31, .96), (32, 1), (47, .97), (48, 1)])
    one = "Fmaj7 | C/E | Dm7 | Am7 | Fmaj7 | G/F | Am7 | C"
    two = "Fmaj7 | C/E | Am7 | F/A | Dm7 | Bbmaj7 | Gm7:1 C7sus4:2 | F"
    three = "Dm9 | Am7 | Bbmaj7 | F/A | Gm7 | Dm7/F | Em7b5 | A7sus4:2 A7:1 | Dm9 | C/D | Bbmaj7 | F/C | Bbmaj7 | C/Bb | Am7 | Gm7:1 C7sus4:2"
    whole = p.set(" | ".join((one, two, three, one, two)), 4, 53, 74)
    round_ = p.bus("dulcimer", -2, "plaza", .4, pan=-.2, echo=(1.5, .35, .25))
    round_.arp("dulcimer", whole, ["b 1 2 3 2^ 3", "b 2 3 1^ 3 2", "b 1 3 2 1^ 2", "b 2 1^ 3 . 2"], .5, vel=.48, restart=False, spread=.35, dyn=[(0, .85), (16, .75), (32, 1.05), (48, .85)])
    song = p.bus("concertina", 0, "plaza", .35, pan=.15, hp=150)
    song.play("concertina", "C5:2 A4:1 | G4 A4 C5 | D5:2 C5:1 | A4:3' | F4:1 G4 A4 | C5:2 B4:1 | A4 G4 E4 | G4:3' | C5:2 A4:1 | G4 A4 C5 | E5:2 D5:1 | C5:3' | D5:1 C5 A4 | F4 G4 A4 | Bb4 A4 G4 | F4:3' |",
              0, .55)
    song.play("concertina", "C5:2 A4:1 | G4 A4 C5 | D5:2 C5:1 | A4:3' | F4:1 G4 A4 | C5:2 B4:1 | A4 G4 E4 | G4:3' | C5:2 A4:1 | G4 A4 C5 | E5:2 D5:1 | C5:3' | D5:1 C5 A4 | F4 G4 A4 | Bb4 A4 G4 | F4:3' |",
              32, .6)
    pipe = p.bus("flute", -1, "wide", .45, pan=.3)
    pipe.play("flute", "A4:1 D5:2 | C5:1.5 A4:.5 G4:1 | F4:1 G4 A4~ | A4:3' | A4:1 D5:2 | F5:1.5 E5:.5 D5:1 | E5:1 D5 Bb4 | A4:3' |", 16, .6)
    pipe.play("flute", "r:3 | r:1 E5:.5 D5 E5:1 | A5:3 | r:3 | r:3 | r:1 G5:.5 A5 B5:1 | C6:3~ | C6:3' | r:3 | r:1 C5:.5 D5 E5:1 | G5:3 | A5:3' | r:3 | r:3 | r:3 | A5:3' |", 32, .42)
    low_reed = p.bus("clarinet", -3, "plaza", .35, pan=-.3)
    low_reed.play("clarinet", "D4:3 | E4:3 | D4:2 F4:1 | C4:3' | D4:2 F4:1 | E4:2 G4:1 | E4:2 D4:1 | C4:3' |", 24, .5)
    p.bus("strings", -8, "wide", .5, hp=110).pad("sordino", whole, vel=.42, dyn=[(0, .3), (8, .7), (16, 1), (30, 1.1), (34, .7), (48, .3)])
    p.bus("glass", -10, "wide", .6).pad("glass", whole, vel=.4, which=(3,), oct=1, dyn=[(0, .8), (16, .4), (32, 1), (48, .8)])
    bass = p.bus("bass", -6, "plaza", .1, lp=1500)
    bass.bass("upright", whole, "R:2 (5:1", vel=.6, low=33)
    soft = p.bus("touch", -13, "plaza", .3)
    soft.beat("doum@38", ["x.....", "o...o."], step=.5, vel=.5, dyn=[(0, .8), (16, .5), (32, 1), (48, .8)])
    soft.beat("block@74", ["....o.", "......"], step=.5, vel=.35, pan=.5)
    return p


@piece("names", "D minor / F", "the House of Names")
def names():
    """A keel upside down, and the names of those who stayed out there. A chorale on a small harmonium, voices that only hum, one bell."""
    p = Piece("names", 56, 4, 26, loudness=-20, human=.015, tempo=[(0, 1), (7, .94), (8, 1), (15, .94), (16, 1), (25, .92), (26, 1)])
    first = "Dm:2 Am/C:2 | Bbmaj7:2 F/A:2 | Gm7:2 C7sus4:2 | F:2 C/E:2 | Dm:2 Bbmaj7:2 | Gm9:2 Em7b5:2 | Asus4:2 A7:2 | Dm"
    song = "Dm:2 C/E:2 | F:2 Bbmaj7:2 | Dm/F:2 Am7:2 | Gm7:2 Dm:2 | Bb:2 F/A:2 | Gm7:2 F/A:2 | Bbmaj7:2 C:2 | Gm7:1 Asus4:1 Dm:2"
    last = "Bbmaj7 | F/A | Gm9 | Dm/F | Ebmaj7 | Bb/D | Gm7/C | F:2 C/E:2 | Dm:2 Asus4:2 | Dm"
    whole = p.set(" | ".join((first, song, last)), 4, 48, 72)
    organ = p.bus("harmonium", -3, "cathedral", .45, hp=90)
    organ.pad("harmonium", whole, vel=.5, dyn=[(0, .7), (4, .9), (8, .6), (16, .7), (22, 1), (26, .6)])
    tune = p.bus("tune", -1, "cathedral", .45, pan=.05)
    tune.play("harmonium", "F4:2 E4 | D4:1 F4 A4:2 | Bb4:1.5 A4:.5 G4:2 | A4:3' G4:1 | F4:2 D4:1 F4 | A4:1.5 G4:.5 G4:1 F4 | E4:2~ E4:1 C#4 | D4:4' |", 0, .6)
    hum = p.bus("hum", 0, "cathedral", .6)
    hum.play("crowd", LULLABY + " " + LULLABY, 8, .6, oct=-1, arc=.1)
    hum.pad("women", p.set(last, 3, 57, 76, wrap=False), 16, .45, dyn=[(0, .7), (5, 1.1), (10, .5)])
    high_ = p.bus("women", -5, "cathedral", .7, pan=.1)
    high_.play("women", "D5:2 C5 | C5:2 D5 | F5:2 E5 | D5:4' | F5:2 F5 | G5:2 A5 | F5:2 G5 | E5:2 D5:2' |", 8, .4, dyn=[(0, .5), (4, 1), (8, .8)])
    bow = p.bus("cello", -1, "cathedral", .5, pan=-.15)
    bow.play("cello", "D4:2 F4:1.5 D4:.5 | C4:3 A3:1 | Bb3:2 D4:1.5 G4:.5 | F4:3 D4:1 | G4:2 Bb4:1.5 A4:.5 | F4:2 D4 | C4:1 D4 F4 G4 | A4:2 G4 | F4:1 D4 E4:2 | D4:4' |", 16, .62)
    p.bus("low", -8, "cathedral", .25).bass("basses", whole, "R", vel=.5, low=29)
    bell_ = p.bus("bell", -5, "cathedral", .8, pan=.2, dry=.5)

    for bar, midi in ((0, 50), (8, 50), (15.5, 45), (16, 46), (20, 51), (25, 50)):
        bell_.hit("tide_bell", bar, 0, midi, .55)

    return p


@piece("highlands", "E dorian", "the wind farms above the cliffs")
def highlands():
    """Wind wheels: three times three, a fiddle's open strings, a wooden flute with room round it. 9/8."""
    p = Piece("highlands", 198, 9, 40, loudness=-18.5, human=.01, glue=.15, tempo=[(0, 1), (23, .98), (24, 1), (40, 1)])
    one = "Em | D/E | Em7 | Asus4:3 A:6 | Em | D/F# | G:6 A:3 | Em"
    two = "G | D/F# | Em7 | C6/E:3 D:6 | G | D/F# | Cmaj7 | Bm7"
    three = "Cmaj9 | G/B | Am9 | Em/G | Cmaj9 | D | Em9 | Em9:6 D:3"
    whole = p.set(" | ".join((one, one, two, three, one)), 4, 52, 74)
    wheels = p.bus("harp", -3, "wide", .35, pan=-.3, echo=(3, .3, .2))
    wheels.arp("harp", whole, ["b 1 2 3 1^ 3 2 3 1", "b 2 3 1^ 2^ 1^ 3 2 3"], 1, vel=.46, restart=False, spread=.3, dyn=[(0, .85), (16, 1), (24, .75), (32, 1.1), (40, .85)])
    pipe = p.bus("flute", 0, "wide", .4, pan=.12)
    melody = ("B4:2 E5:1 F#5:3 E5 | D5:2 B4:1 A4:3 B4 | G4:2 A4:1 B4:3 D5 | E5:6' r:3 | B4:2 E5:1 F#5:3 G5 | A5:2 F#5:1 D5:3 E5:2 F#5:1 | G5:2 F#5:1 D5:3 C#5 | E5:6' r:3 |")
    pipe.play("flute", melody, 4, .6)
    pipe.play("flute", melody, 32, .66)
    pipe.play("flute", "G5:2 E5:1 D5:3 B4 | C5:2 D5:1 E5:6' | E5:2 D5:1 C5:3 A4 | B4:9' | G5:2 A5:1 B5:3 G5 | A5:2 G5:1 F#5:3 D5 | E5:9~ | E5:6' r:3 |", 24, .5)
    bow = p.bus("fiddle", -2, "wide", .35, pan=.32, hp=170)
    bow.play("fiddle", "B4:3 D5 G5:2 A5:1 | F#5:3 D5:6' | G4:3 B4 E5:2 D5:1 | C5:3 A4:6' | B4:3 D5 G5:2 B5:1 | A5:3 F#5 D5 | E5:3 D5 B4 | F#4:3 A4 D5' |", 16, .62)
    bow.play("fiddle", "E4+B4:9 | D4+A4:9 | E4+B4:9 | E4+A4:9 | E4+B4:9 | D4+A4:9 | D4+B4:6 E4+A4:3 | E4+B4:9 |", 8, .36)
    bow.play("fiddle", "B4:9 | A4:9 | B4:3 D5:6 | E5:9' | G5:9 | F#5:9 | G5:6 A5:3 | B5:9' |", 32, .42)
    p.bus("strings", -7, "wide", .45, hp=100).pad("violas", whole, vel=.42, dyn=[(0, .4), (8, .7), (16, 1), (24, .9), (32, 1.1), (38, .6), (40, .4)])
    bow2 = p.bus("cello", -3, "wide", .35, pan=-.15)
    bow2.play("cello", "E3:6 G3:3 | D3:6 G3:3 | C3:6 E3:3 | B2:6' r:3 | G3:6 E4:3 | F#3:6 A3:3 | G3:9~ | G3:6' F#3:3 |", 24, .55)
    p.bus("bass", -6, "hall", .1, lp=1400).bass("upright", whole, "R:6 5:3", vel=.62, low=33)
    drum = p.bus("drum", -8, "wide", .3)
    drum.beat("doum@36", ["X.....x..", "X..o..x.."], 4, 20, step=1, vel=.62, dyn=[(0, .6), (12, 1), (20, .8)])
    drum.beat("doum@36", ["X..o..x.o", "X..o..x.."], 32, 8, step=1, vel=.7)
    drum.beat("tek@48", ["..o..o..o", "..o.oo..o"], 8, 16, step=1, vel=.36, pan=.2)
    drum.beat("tek@48", ["..o.oo.oo", "..o..o.xo"], 32, 8, step=1, vel=.42, pan=.2)
    p.bus("wind", -16, "wide", .1).texture(lambda s, r: air(s, r, 300, 3500, .2, .9))
    return p


@piece("lighthouse", "B minor", "the blind lighthouse")
def lighthouse():
    """Five beats, as a light goes round: harp and piano turn, a cello tells it, glass where the beam would pass. 5/4."""
    p = Piece("lighthouse", 98, 5, 36, loudness=-19, human=.013, tempo=[(0, 1), (3, .98), (4, 1), (19, .97), (20, 1), (35, .97), (36, 1)])
    middle = "Gmaj7 | D/F# | Em9 | Bm7 | Gmaj7 | A6 | F#m7 | Bm9 | Gmaj7 | D/A | Em7:3 A7sus4:2 | F#sus4:3 F#7:2"
    whole = p.set(" | ".join(("Bm9 | Bm9/A | Gmaj7 | F#m7", KEEPER_CHORDS, KEEPER_CHORDS, middle, "Bm9 | Bm9/A | Gmaj9 | F#sus4:2 F#7:3")), 4, 50, 74)
    turn = p.bus("harp", -3, "wide", .35, pan=-.2, echo=(2.5, .4, .3))
    turn.arp("harp", whole, ["b 1 2 3 1^ 2^ 1^ 3 2 1", "b 2 3 1^ 2^ 3 1^ 2 3 1"], .5, vel=.45, restart=False, spread=.4, dyn=[(0, .8), (12, 1), (20, .8), (30, 1.1), (36, .8)])
    bow = p.bus("cello", 0, "wide", .4, pan=.05)
    bow.play("cello", KEEPER, 4, .62, oct=-1)
    bow.play("cello", "B3:3 D4:2 | A3:3 F#4:2 | G4:3 F#4:1 E4 | D4:5' | B3:1 D4 F#4:3 | E4:1 C#4 A3:3 | C#4:2 E4:1 F#4:1.5 E4:.5 | D4:5' |", 20, .66)
    keys = p.bus("piano", -1, "wide", .4, pan=-.08)
    keys.play("piano", KEEPER, 12, .58, arc=.18)
    keys.play("piano", "r:5 | r:3 F#5:1 E5 | r:5 | r:3 D5:1 C#5 | r:5 | r:3 C#5:1 E5 | r:5 | r:3 F#5:1 D5 | r:5 | r:3 A5:1 F#5 | r:5 | r:5 |", 20, .4)
    wood = p.bus("clarinet", -3, "wide", .4, pan=.28)
    wood.play("clarinet", "r:3 F#4:2 | E4:3' r:2 | r:3 D4:2 | C#4:3' r:2 | r:3 F#4:2 | A4:3 E4:2 | G4:3 F#4:2 | E4:5' |", 12, .45)
    wood.play("clarinet", "B4:3 F#4:2 | A4:3 F#4:2 | G4:2 B4 A4:1 | B4:2 A#4:3' |", 28, .55)
    p.bus("strings", -6, "wide", .5, hp=90).pad("sordino", whole, vel=.45, dyn=[(0, .4), (8, .7), (14, .9), (20, .7), (30, 1.25), (34, .6), (36, .4)])
    p.bus("low", -8, "wide", .2).bass("celli", whole, "R", vel=.45, low=30, dyn=[(0, .5), (12, 1), (36, .6)])
    beam = p.bus("beam", -8, "cathedral", .7, dry=.6)

    for bar in range(0, 36, 2):
        # The light passes: from one side to the other.
        beam.hit("cup", bar, 0, (78, 81, 83, 85)[bar // 2 % 4], .5, -.7)
        beam.hit("cup", bar, 1.0, (83, 85, 88, 90)[bar // 2 % 4], .38, 0)
        beam.hit("cup", bar, 2.0, (85, 90, 90, 93)[bar // 2 % 4], .28, .7)

    return p


@piece("oldquay", "G minor", "the abandoned half of the harbour")
def oldquay():
    """A piano with damp in it, iron that sings by itself, and a song with holes: the missing notes are the ones who left."""
    p = Piece("oldquay", 52, 4, 22, loudness=-20, human=.025, tempo=[(0, 1), (5, .94), (6, 1), (13, .94), (14, 1.02), (21, .94), (22, 1)])
    whole = p.set("Gm9 | Gm9 | Ebmaj7 | Dm7 | Cm9 | Gm/Bb | Am7b5 | D7sus4 | Gm9 | Bb/F | Ebmaj7#11 | Bb/D | Cm9 | Ebmaj7 | Am7b5 | Dsus4:2 D7:2 | Gm9 | F/G | Ebmaj7/G | Cm9 | Dm7 | "
                  "Gm9", 4, 48, 72)
    p.bus("strings", -6, "wide", .6, hp=80).pad("sordino", whole, vel=.4, dyn=[(0, .4), (6, .8), (12, 1.1), (18, .6), (22, .4)])
    keys = p.bus("piano", 0, "wide", .45, pan=-.1, eq=())
    # D G F - C: where the D should be there is a rest.
    keys.play("piano", "D4:1 G4 F4:.5 r C4:1 | r:4 | Bb3:1 C4 r:2 | r:4 | D4:1 G4 A4:.5 r A4:1 | r:4 | G4:.5 r D4:1 r:2 | r:4 |", 0, .56)
    keys.play("piano", "G2+D3:4 | r:4 | Eb2+Bb2:4 | D2+A2:4 | C3+G3:4 | Bb2+F3:4 | A2+Eb3:4 | D3+G3:4 |", 0, .42)
    keys.play("piano", "D5:1.5 C5:.5 Bb4:1 D5 | F4:1 Bb4 D5:2 | G5:1.5 F5:.5 D5:1 A4 | Bb4:4' | Eb5:1.5 D5:.5 C5:1 G4 | Bb4:1 G4 D4:2 | C5:1 Bb4 A4 G4 | A4:2 F#4:2 |", 8, .62)
    keys.play("piano", "G2+D3+Bb3:4 | F2+D3+Bb3:4 | Eb2+Bb2+A3:4 | D3+Bb3:4 | C3+G3+Eb4:4 | Eb3+Bb3:4 | A2+G3+C4:4 | D3+A3:4 |", 8, .46)
    keys.play("piano", "D4:1 r F4:.5 D4 C4:1 | r:4 | Bb3:1 r D4:2 | r:4 | r:4 | r:3 D5:1 |", 16, .45)
    second = p.bus("damp", -9, "wide", .8, pan=.35, lp=1500)
    # The same strings a hair too low, from the next room.
    second.play("piano", "r:2 D4:1 G4 | r:4 | r:2 Bb3:1 C4 | r:4 | r:2 D4:1 G4 | r:4 |", 1, .4, shift=-.32)
    bow = p.bus("cello", -1, "wide", .5, pan=.15)
    bow.play("cello", "Bb3:2 A3:1 G3 | F3:3 D3:1 | G3:2 A3:1 Bb3 | D4:4' | C4:2 Eb4:1 D4 | G3:3 Bb3:1 | A3:2 C4 | D4:4' |", 8, .5)
    bow.play("cello", "Bb3:4~ | A3:4 | G3:4 | Eb3:2 G3 | F3:4 | G3:4' |", 16, .42)
    iron = p.bus("iron", -10, "deep", .7)
    iron.texture(lambda s, r: bowed_metal(s, 55, r, .025, 8, .16), 0, 9)
    iron.texture(lambda s, r: bowed_metal(s, 50, r, .02, 9, .16), 12, 10)
    p.bus("low", -8, "wide", .2).bass("basses", whole, "R", vel=.45, low=29)
    far = p.bus("bell", -9, "deep", 1.0, pan=-.5, dry=.25)
    far.hit("tide_bell", 6, 2, 43, .5)
    far.hit("tide_bell", 17, 2, 43, .4)
    p.bus("air", -15, "wide", .2).texture(lambda s, r: air(s, r, 150, 1500, .1, .9))
    return p


@piece("house", "D dorian", "the Quay House: the music box")
def house():
    """A music box that somebody winds up. It runs a little too fast, then too slow; the room remembers the rest."""
    # The spring: quick at first, tired at the end of each winding.
    p = Piece("house", 66, 4, 26, loudness=-20, human=.004,
              tempo=[(0, 1.06), (4, 1.0), (7, .92), (8, 1.05), (12, 1.0), (15.5, .88), (16, 1.0), (22, 1.04), (25, .9), (26, 1.06)])
    turning = "Dm | F:2 Am7:2 | Dm:2 C/E:2 | Bb:2 Dm:2 | Dm:2 C:2 | Dm7:2 F/A:2 | Dm/F:2 C/E:2 | Gm7:2 Dm:2"
    whole = p.set(" | ".join((turning, "Dm9 | Fmaj7:2 Am7:2 | Bbmaj7:2 C/E:2 | Bbmaj7:2 Dm9:2 | F/A:2 Gm9:2 | Bbmaj7:2 F/A:2 | Gm7:2 Am7:2 | Bbmaj7:2 A7sus4:2",
                              "Bbmaj9 | F/A | Gm9 | Dm/F | Bbmaj7:2 C:2 | F/A:2 Dm7:2 | Gm9:2 Asus4:2 | Dm9 | Dm9 | r".replace(" | r", " | Dm9"))), 4, 50, 72)
    box = p.bus("box", 0, "hall", .3, pan=-.05)
    second = "D5:.5 A4 D5 F5 E5 C5 D5 B4 | A4:.5 C5 D5 C5 A4 C5 E5 C5 | D5:.5 A4 D5 F5 G5 E5 C5 E5 | F5:.5 D5 C5 E5 D5 A4 F4 D4 |"
    box.play("musicbox", LULLABY, 0, .72, oct=1, even=True, arc=.03)
    box.play("musicbox", LULLABY, 4, .72, oct=1, even=True, arc=.03)
    box.play("musicbox", second, 4, .4, even=True)
    # Second winding, two tines gone (the ones for G).
    box.play("musicbox", "A4:1 D5 C5:.5 A4 r:1 | F4:1 r A4:2 | A4:1 D5 E5:.5 F5 E5:1 | D5:.5 C5 A4:1 D4:2 | A4:1 D5 C5:.5 A4 r:1 | F4:1 r A4:2 | A4:1 D5 E5:.5 F5 E5:1 | D5:.5 C5 A4:1 r:2 |", 8, .66, oct=1,
             even=True, arc=.03)
    box.play("musicbox", second, 12, .36, even=True)
    box.play("musicbox", "r:4 | r:4 | r:4 | r:4 | r:4 | r:4 | A4:1 D5 C5:.5 A4 G4:1 | r:4 | F4:1 G4 r:2 | r:4 |", 16, .5, oct=1, even=True)
    # The works: a soft click for each turn of the crank.
    p.bus("works", -17, "room", .3, pan=-.05).beat("tick@50", "o.o.o.o.o.o.o.o.", 0, 16, step=.25, vel=.3, human=.002)
    strings = p.bus("strings", -4, "wide", .55, hp=90)
    strings.pad("sordino", whole, vel=.45, dyn=[(0, .05), (3, .1), (6, .5), (8, .7), (16, 1.1), (22, 1.1), (25, .3), (26, .05)])
    keys = p.bus("piano", 0, "wide", .4, pan=.1)
    keys.play("piano", "D5:1.5 C5:.5 A4:1 F4 | G4:1 A4 C5:2 | Bb4:1.5 A4:.5 G4:1 D5 | A4:3' D4:1 | F5:1.5 E5:.5 D5:1 C5 | A4:1 C5 F4:2 | r:4 | r:4 | r:4 | r:4 |", 16, .55, arc=.18)
    keys.play("piano", "Bb2+F3+D4:4 | A2+F3+C4:4 | G2+D3+Bb3:4 | F2+D3+A3:4 | Bb2+F3:2 C3+G3 | A2+E3:2 D3+A3 | G2+D3:2 A2+E3 | D3+A3:4 | r:4 | r:4 |", 16, .4)
    child = p.bus("child", -4, "cathedral", .7, pan=.2)
    child.play("child", "r:4 | r:4 | r:4 | r:4 | A4:1 D5 E5:.5 F5 E5:1 | D5:.5 C5 A4:1 D4:2' |", 18, .4)
    p.bus("low", -8, "wide", .15).bass("celli", whole, "R", vel=.4, low=33, dyn=[(0, .02), (8, .4), (16, 1), (24, .5), (26, .02)])
    return p
