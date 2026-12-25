"""Phase 34: notes and chords as text, and how chords are led from one to the next.

Tunes: ``"A4:1 D5 C5:.5 A4 G4:1 | F4 G4 A4:2"`` - pitch, length in the piece's units (kept until a new
one is said), ``r`` a rest, ``+`` joins notes struck together, ``|`` a bar line (checked). Marks after a note: ``~`` slide into it,
``>`` accent, ``s`` short, ``-`` struck again, ``v`` no vibrato, ``(`` soft, ``'`` breathe after it.
Chords: ``"Dm9 | G/B:2 C:2 | Bbmaj7"`` - a bar each, or with lengths.
"""

import itertools
import re

import numpy as np

STEPS = {"C": 0, "D": 2, "E": 4, "F": 5, "G": 7, "A": 9, "B": 11}
NOTE = re.compile(r"^([A-G])([#b]*)(-?\d)$")
TOKEN = re.compile(r"^(r|[A-G][#b]*-?\d(?:\+[A-G][#b]*-?\d)*)(?::([\d./]+))?([~>sv\-(']*)$")
CHORD = re.compile(r"^([A-G][#b]?)([^/:]*)(?:/([A-G][#b]?))?(?::([\d.]+))?$")

#: the tones of each kind of chord, the ones that must be heard first
KINDS = {
    "": (0, 4, 7), "m": (0, 3, 7), "5": (0, 7), "sus2": (2, 0, 7), "sus4": (5, 0, 7), "sus24": (2, 5, 0, 7), "dim": (0, 3, 6), "aug": (0, 4, 8), "b5": (0, 4, 6),
    "6": (4, 9, 0, 7), "m6": (3, 9, 0, 7), "7": (4, 10, 0, 7), "m7": (3, 10, 0, 7), "maj7": (4, 11, 7, 0), "mmaj7": (3, 11, 0, 7), "7sus4": (5, 10, 0, 7),
    "9": (4, 10, 2, 7), "m9": (3, 10, 2, 7), "maj9": (4, 11, 2, 7), "9sus4": (5, 10, 2, 7), "add9": (4, 2, 0, 7), "madd9": (3, 2, 0, 7), "69": (4, 9, 2, 7),
    "m69": (3, 9, 2, 7), "m11": (3, 5, 10, 2), "11": (5, 10, 2, 0), "maj7#11": (4, 6, 11, 7), "lyd": (4, 6, 0, 7), "m7b5": (3, 6, 10, 0), "dim7": (0, 3, 6, 9),
    "7b9": (4, 10, 1, 7), "7#9": (4, 10, 3, 7), "phr": (1, 0, 7, 5), "mb6": (3, 8, 0, 7), "7b5": (4, 10, 6, 0), "maj7sus2": (2, 11, 7, 0),
}


def pitch(name):
    letter, signs, octave = NOTE.match(name).groups()
    return 12 * (int(octave) + 1) + STEPS[letter] + signs.count("#") - signs.count("b")


def degree(name):
    return (STEPS[name[0]] + name.count("#") - name[1:].count("b")) % 12


def number(text):
    if "/" in text:
        a, b = text.split("/")
        return float(a) / float(b)

    return float(text)


def tune(text, per_bar=None, where=""):
    """The notes of a tune: (start, length, [pitches], marks) in units from its beginning, and its length."""
    out = []
    at = 0.0
    length = 1.0
    bar = 0.0

    for token in text.split():
        if token == "|":
            if per_bar and abs(at - bar - per_bar) > 0.02:
                raise ValueError(f"{where}: the bar at unit {bar} is {at - bar:.2f} long, not {per_bar}: {text}")

            bar = at
            continue

        match = TOKEN.match(token)

        if not match:
            raise ValueError(f"{where}: not a note: {token}")

        if match.group(2):
            length = number(match.group(2))

        if match.group(1) != "r":
            out.append((at, length, [pitch(p) for p in match.group(1).split("+")], match.group(3)))

        at += length

    if per_bar and abs((at + 1e-6) % per_bar) > 0.02:
        raise ValueError(f"{where}: the last bar is not full ({at} units): {text}")

    return out, at


def chords(text, per_bar):
    """The chords of a progression: (start, length, root, kind, bass)."""
    out = []
    at = 0.0

    for bar in text.split("|"):
        tokens = bar.split()

        if not tokens:
            continue

        plain = [t for t in tokens if ":" not in t]
        said = sum(float(t.split(":")[1]) for t in tokens if ":" in t)
        share = (per_bar - said) / len(plain) if plain else 0
        begin = at

        for token in tokens:
            if token.startswith("%"):
                last = out[-1]
                out[-1] = (last[0], last[1] + share) + last[2:]
                at += share
                continue

            root, kind, bass, length = CHORD.match(token).groups()

            if kind not in KINDS:
                raise ValueError("No such chord: " + token)

            long = float(length) if length else share
            out.append((at, long, degree(root), kind, degree(bass or root)))
            at += long

        if abs(at - begin - per_bar) > 0.02:
            raise ValueError(f"The bar '{bar}' is {at - begin} long, not {per_bar}")

    return out


def _candidates(root, kind, count, low, high, open_, strict=True):
    tones = KINDS[kind]
    degrees = [(root + t) % 12 for t in tones]
    must = set(degrees[:min(count, 3 if len(tones) > 3 else len(tones))])
    pool = [p for p in range(low, high + 1) if p % 12 in degrees]
    found = []

    for combo in itertools.combinations(pool, count):
        gaps = np.diff(combo)

        if len(gaps) and (gaps.max() > (14 if open_ else 9) or gaps.min() < ((2 if not open_ else 3) if strict else 1)):
            continue

        heard = {p % 12 for p in combo}

        if not must <= heard:
            continue

        # Doubled thirds and sevenths stick out; narrow steps in the depth are mud.
        cost = 1.5 * (count - len(heard)) + 0.12 * abs(np.mean(combo) - (low + high) / 2)
        cost += sum(2.0 for p, g in zip(combo, gaps) if p < 52 and g < 5) + (1.0 if len(tones) > 3 and len(heard) < min(count, 4) else 0.0)
        found.append((combo, cost))

    if not found and strict:
        return _candidates(root, kind, count, low, high, open_, False)

    if not found:
        raise ValueError(f"No way to set {root} {kind} for {count} voices in {low}..{high}")

    found.sort(key=lambda x: x[1])
    return np.array([f[0] for f in found[:500]]), np.array([f[1] for f in found[:500]])


def _moves(a, b):
    """What it costs to go from each setting to each other: little steps, no parallel fifths and octaves."""
    d = b[None, :, :] - a[:, None, :]
    size = np.abs(d)
    cost = size.sum(axis=2) + 0.6 * np.maximum(0, size - 4).sum(axis=2)
    count = a.shape[1]

    for i in range(count):
        for j in range(i + 1, count):
            apart = (a[:, j] - a[:, i])[:, None] % 12
            same = (d[:, :, i] == d[:, :, j]) & (d[:, :, i] != 0)
            cost = cost + 4.0 * (same & ((apart == 7) | (apart == 0)))

    # All in one direction by a leap: no choir sings so.
    return cost + 2.0 * (np.abs(np.sign(d).sum(axis=2)) == count)


def lead(progression, count=4, low=50, high=74, open_=False, wrap=True):
    """Sets the chords for ``count`` voices so that each voice moves as little as it can (the whole way at once, also round the loop)."""
    sets = [_candidates(root, kind, count, low, high, open_) for _, _, root, kind, _ in progression]

    def way(first):
        total = sets[0][1].copy() if first is None else np.where(np.arange(len(sets[0][1])) == first, 0.0, 1e6)
        back = []

        for (a, _), (b, own) in zip(sets, sets[1:]):
            table = total[:, None] + _moves(a, b)
            back.append(table.argmin(axis=0))
            total = table.min(axis=0) + own

        return total, back

    total, back = way(None)

    def walk(end, steps):
        path = [end]

        for choice in reversed(steps):
            path.append(choice[path[-1]])

        return path[::-1]

    path = walk(int(total.argmin()), back)

    if wrap and len(sets) > 2:
        # Once round again from where the first round began, counting the way back to it.
        total, back = way(path[0])
        path = walk(int((total + _moves(sets[-1][0], sets[0][0][path[0]][None, :])[:, 0]).argmin()), back)

    return [[int(p) for p in sets[i][0][k]] for i, k in enumerate(path)]
