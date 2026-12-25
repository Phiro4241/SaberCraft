"""Phase 34: the tunes everything is made of, and the list of the pieces.

The lullaby (D dorian, quarters) is in nearly every piece: whole, as its first five notes (a fourth
up, a step, a third, a step down), upside down, in the bass, or sung wrong. The harbour, the dry sea,
the crew and each opponent have a tune of their own that can be played against it.
"""

#: The lullaby, four phrases of a bar... two bars of 4/4 each pair.
LULLABY_1 = "A4:1 D5 C5:.5 A4 G4:1 |"
LULLABY_2 = "F4:1 G4 A4:2' |"
LULLABY_3 = "A4:1 D5 E5:.5 F5 E5:1 |"
LULLABY_4 = "D5:.5 C5 A4:1 D4:2' |"
LULLABY = " ".join((LULLABY_1, LULLABY_2, LULLABY_3, LULLABY_4))
#: The same in D major, for the morning after.
LULLABY_MAJOR = "A4:1 D5 C#5:.5 A4 G4:1 | F#4:1 G4 A4:2' | A4:1 D5 E5:.5 F#5 E5:1 | D5:.5 C#5 A4:1 D4:2' |"
#: Upside down (as the deep hears it).
LULLABY_DOWN = "D5:1 A4 B4:.5 D5 E5:1 | F5:1 E5 D5:2' | D5:1 A4 G4:.5 F4 G4:1 | A4:.5 B4 D5:1 A5:2' |"
#: The way he sings it: the fourth note falls short, and so nothing after it is right.
WRONG = "A4:1 D5 C5:.5 Ab4 G4:1 | F4:1 Gb4 Ab4:2' | A4:1 D5 Eb5:.5 F5 Eb5:1 | D5:.5 C5 Ab4:1 D4:2' |"
#: In 6/8 (eighths), as the harbour has half forgotten it, in A.
LULLABY_SWAY = "E4:3 A4 | G4:2 E4:1 D4:3 | C4:3 D4 | E4:6' | E4:3 A4 | B4:2 C5:1 B4:3 | A4:2 G4:1 E4:3 | A3:6' |"

#: Keelhaven (6/8, eighths, A dorian).
HARBOUR_A = ("E5:2 D5:1 E5:2 C5:1 | B4:2 A4:1 G4:2 B4:1 | A4:3 E4:2 G4:1 | A4:2 B4:1 C5:2 D5:1 |"
             " E5:2 D5:1 E5:2 G5:1 | F#5:2 E5:1 D5:2 B4:1 | C5:2 B4:1 A4:2 G4:1 | A4:5 r:1 |")
HARBOUR_A_CHORDS = "Am | G | Fmaj7 | Dm7:3 G/B:3 | C | D/F#:3 G:3 | F:3 Em7:3 | Am"
HARBOUR_B = ("C5:1 D5 E5 G5:3 | E5:2 D5:1 C5:3 | A4:1 B4 C5 E5:3 | D5:2 C5:1 G4:3 |"
             " A4:1 B4 C5 F5:3 | E5:2 C5:1 G4:3 | F4:1 G4 A4 C5:2 B4:1 | A4:2 G4:1 E4:3 |")
HARBOUR_B_CHORDS = "C | Am7 | Fmaj7 | C/E:3 G:3 | Dm7:3 F:3 | C/G | Dm7:3 G:3 | Em7"
HARBOUR_B_END = ("C5:1 D5 E5 G5:3 | E5:2 D5:1 C5:3 | A4:1 B4 C5 E5:3 | D5:2 C5:1 G4:3 |"
                 " A4:1 B4 C5 F5:3 | G5:2 E5:1 C5:3 | D5:1 E5 F5 E5:2 B4:1 | C5:5 r:1 |")
HARBOUR_B_END_CHORDS = "C | Am7 | Fmaj7 | C/E:3 G:3 | Dm7:3 F:3 | C/G | Dm7:3 E7:3 | F:3 G:3"

#: The dry sea (4/4, G mixolydian): a wide step up, a wave, back down.
SEA = "G4:2 D5:1.5 E5:.5 | D5:3 B4:1 | C5:2 A4:1.5 G4:.5 | A4:4' | G4:2 D5:1.5 E5:.5 | F5:2 E5:1 C5 | D5:2 A4:1.5 B4:.5 | G4:4' |"
SEA_CHORDS = "G | Em7 | Fmaj9 | Dm7 | G/B | F | C/E:2 Dsus4:2 | Gsus4:2 G:2"

#: The crew of the ship (4/4, F).
CREW = "C4:.5 F4 G4 A4:1.5 G4:.5 F4 | G4:1.5 A4:.5 C5:2 | D5:.5 C5 A4 G4:1.5 F4:.5 A4 | G4:4' |"
CREW_CHORDS = "F | C/E | Dm7:2 Bbadd9:2 | Csus4:2 C:2"

#: The lamp keeper (5/4, B minor): the lullaby's third phrase, that only ever climbs.
KEEPER = "F#4:2 B4:3 | C#5:1.5 D5:.5 C#5:3 | B4:1 A4 F#4:3 | E4:1 F#4 G4 F#4:2' | F#4:2 B4:3 | C#5:1.5 D5:.5 E5:2 F#5:1 | E5:1 D5 B4:3 | C#5:2 B4:3' |"
KEEPER_CHORDS = "Bm | F#m7/A | Gmaj7 | Em7:3 F#m7:2 | Bm | A/C# | Gmaj7 | Em9:2 F#sus4:3"

#: The director (3/4, E minor): a very polite waltz that leaves out a note, always the same one.
WALTZ = "B4:2 E5:1 | D#5:2 B4:1 | C5:2 A4:1 | r:3 | A4:2 D5:1 | C5:2 A4:1 | B4:2 G4:1 | r:3 |"
WALTZ_CHORDS = "Em | B/D# | Am/C | Am6 | D7/F# | D7 | Gmaj7 | F#m7b5:2 B7:1"

#: The father and what he counts on (4/4, F# minor), and the child who counts (steps of a scale).
FATHER = "C#5:1.5 B4:.5 A4:1 G#4 | A4:1.5 F#4:.5 C#4:2' | D4:1 E4 F#4 A4 | G#4:4' |"
FATHER_CHORDS = "F#m | F#m/E | Dmaj7 | C#sus4:2 C#7:2"
COUNTING = "C5:.5 D5 E5 F5 G5 A5 G5:1 | E5:.5 F5 E5 D5 C5:2 |"

PIECES = {}


def piece(name, key, use):
    """Registers a piece: its function gives a finished ``Piece`` (not mixed yet)."""

    def keep(make):
        PIECES[name] = (make, key, use)
        return make

    return keep
