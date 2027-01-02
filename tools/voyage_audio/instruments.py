"""Phase 34: the instruments of the second chapter.

Two families. *Lines* (bows, winds, reeds, voices) are rendered a phrase at a time by :func:`line`:
one player has one continuous pitch that glides from note to note, a vibrato that grows on long
notes, a bow or a breath that swells, a tone that opens with the loudness. *Struck* things
(strings, bars, bells, skins) are modal: every mode of the body with its own fall. Struck sounds
are kept, with a few variants each, like the takes of a sampler.
"""

import numpy as np

from .core import RATE, bell, chain, db, edges, high, hz, low, modal, noise, read, rng_of, saturate, seed_of, shape, shelf, slow_noise, table

# --- The tone of the line instruments: how loud each harmonic is, by pitch and dynamics (0..1) ------


def _peaks(*list_):
    def curve(f):
        out = np.zeros_like(f)

        for centre, gain, octaves in list_:
            out += gain * np.exp(-0.5 * (np.log2(np.maximum(f, 1.0) / centre) / octaves) ** 2)

        return db(out)

    return curve


VIOLIN = _peaks((280, 4, .25), (460, 5, .22), (700, 3, .3), (1150, -3, .25), (2600, 5, .55), (7000, -14, .7))
VIOLA = _peaks((220, 4, .25), (380, 5, .25), (600, 3, .3), (1000, -2, .3), (2000, 3, .5), (6000, -14, .7))
CELLO = _peaks((105, 4, .25), (190, 5, .25), (300, 3, .25), (650, -2, .3), (1500, 4, .5), (4500, -12, .8))
BASS = _peaks((62, 4, .3), (110, 5, .3), (240, 3, .4), (800, 1, .5), (3000, -12, .8))
HORN = _peaks((420, 5, .5), (900, 1, .5), (3000, -10, .8))
TROMBONE = _peaks((550, 4, .5), (1300, 3, .5), (5000, -8, .8))
BOX = _peaks((420, 3, .4), (950, 4, .4), (2100, 3, .5), (6000, -12, .8))
NASAL = _peaks((300, 2, .4), (850, 6, .35), (1750, 6, .35), (2900, 5, .4), (7000, -14, .7))
REEDY = _peaks((480, 6, .4), (1050, 7, .4), (2300, -3, .5), (4500, -14, .8))


def _harmonics(f0, top=11000.0):
    return np.arange(1, max(2, min(120, int(top / f0))) + 1)


def bowed(body, soft, loud, beta=0.13):
    def spec(f0, dyn):
        k = _harmonics(f0)
        f = k * f0
        cut = soft * (loud / soft) ** dyn
        return (0.35 + 0.65 * np.abs(np.sin(np.pi * k * beta))) / k * body(f) / (1 + (f / cut) ** 2) ** 0.8

    return spec


def brassy(body, soft, loud, steep=1.6):
    def spec(f0, dyn):
        k = _harmonics(f0, 9000)
        f = k * f0
        cut = soft * (loud / soft) ** dyn + f0 * 0.6
        return k ** -0.35 * body(f) / (1 + (f / cut) ** 2) ** steep

    return spec


def reed(body, soft, loud, slope=0.75, odd=0.85):
    def spec(f0, dyn):
        k = _harmonics(f0, 10000)
        f = k * f0
        cut = soft * (loud / soft) ** dyn
        return k ** -slope * np.where(k % 2 == 1, 1.0, odd) * body(f) / (1 + (f / cut) ** 2) ** 1.1

    return spec


def clarinet_spec(f0, dyn):
    k = _harmonics(f0, 9000)
    f = k * f0
    even = 0.03 + 0.55 * np.clip(f / 3500, 0, 1)
    cut = 1100 * (3200 / 1100) ** dyn
    return k ** -0.8 * np.where(k % 2 == 1, 1.0, even) / (1 + (f / cut) ** 2) ** 1.1


def flute_spec(f0, dyn):
    k = _harmonics(f0, 8000)[:12]
    soft = np.exp(-(k - 1) * 1.9)
    loud = np.exp(-(k - 1) * 0.95) * np.where(k == 2, 1.25, 1.0)
    return (soft * (1 - dyn) + loud * dyn) / (1 + (k * f0 / 4200) ** 4) ** 0.5


def glass_spec(f0, dyn):
    k = np.arange(1, 7)
    return np.array([1.0, 0.10, 0.045, 0.012, 0.006, 0.003]) * (1 + dyn * np.array([0, .8, .8, .6, .5, .5]))


#: vowels: formants (Hz), bandwidths, a level for everything above the first formant
VOWELS = {
    "a": ((760, 1150, 2650, 3500), (90, 110, 160, 220), 1.0),
    "o": ((480, 820, 2500, 3400), (75, 95, 150, 220), 0.8),
    "u": ((340, 720, 2350, 3300), (65, 90, 160, 240), 0.5),
    "e": ((480, 1850, 2550, 3500), (70, 110, 150, 220), 0.9),
    "m": ((290, 1050, 2150, 3100), (80, 230, 280, 350), 0.32),
}


def throat(vowel, tract=1.0, tilt=1.15):
    """The formants of a throat (``tract``: 1 a grown man, 1.15 a woman, 1.35 a child)."""
    formants, widths, above = VOWELS[vowel]

    def spec(f0, dyn):
        k = _harmonics(f0, 9000)
        f = k * f0
        a = k ** -(tilt + 0.35 * (1 - dyn))

        for i, (centre, width) in enumerate(zip(formants, widths)):
            c = max(centre * tract, f0 * 0.98 if i == 0 else 0)
            w = width * tract * 1.2
            peak = c * c / np.sqrt((c * c - f * f) ** 2 + (w * f) ** 2)
            a = a * (peak if i == 0 else 1 + (peak - 1) * 1.0)

        return a * np.where(f > formants[0] * tract * 1.6, above, 1.0)

    return spec


# --- Lines ----------------------------------------------------------------------------------------------

class Voice:
    """How a line instrument is played (seconds, cents); see :func:`line`."""

    def __init__(self, spec, other=None, players=1, width=0.0, glide=0.035, attack=0.06, release=0.12, scoop=0.0, vibrato=(5.3, 9.0, 0.25), wander=4.0,
                 jitter=1.5, dip=0.35, swell=0.18, breath=0.0, breath_band=(1500, 6000), chiff=0.0, tremble=0.0, detune=0.0, reeds=None, late=0.012, span=0.75,
                 bow=0.0, growl=0.0):
        self.spec = spec
        self.other = other
        self.players = players
        self.width = width
        self.glide = glide
        self.attack = attack
        self.release = release
        self.scoop = scoop
        self.vibrato = vibrato
        self.wander = wander
        self.jitter = jitter
        self.dip = dip
        self.swell = swell
        self.breath = breath
        self.breath_band = breath_band
        self.chiff = chiff
        self.tremble = tremble
        self.detune = detune
        self.reeds = reeds
        self.late = late
        self.span = span
        self.bow = bow
        self.growl = growl
        self.tables = {}

    def but(self, **changes):
        """The same instrument played otherwise."""
        other = Voice(self.spec)
        other.__dict__.update({k: v for k, v in self.__dict__.items() if k != "tables"})
        other.__dict__.update(changes)
        other.tables = {}
        return other

    def tone(self, midi, dyn, vowel=0):
        """The wave table of a pitch at a dynamic (loudness taken out, a little more level when bright)."""
        key = (round(float(midi) * 2) / 2, dyn, vowel)

        if key not in self.tables:
            f0 = float(hz(key[0]))
            spec = self.other if vowel and self.other is not None else self.spec
            self.tables[key] = table(spec(f0, dyn), seed_of("tone", key[0]) if self.players > 1 else 5, 1.0 if self.players > 1 else 0.8)

        return self.tables[key]


def _step(x):
    x = np.clip(x, 0.0, 1.0)
    return x * x * (3 - 2 * x)


def phrases(notes, gap=0.07):
    """Notes (start, length, midi, velocity, flags) cut where the player breathes."""
    out = []

    for note in notes:
        if out and note[0] - (out[-1][-1][0] + out[-1][-1][1]) < gap and "'" not in out[-1][-1][4]:
            out[-1].append(note)
        else:
            out.append([note])

    return out


def line(notes, voice, seed):
    """One phrase of a line instrument: (start in seconds, stereo signal). ``notes``: (start, length, midi, velocity 0..1, flags).

    Flags: ``~`` slides into the note, ``!`` accent, ``.`` short, ``-`` struck again softly, ``v`` no vibrato."""
    first = notes[0][0]
    last = notes[-1]
    lead = 0.03
    begin = first - lead
    seconds = last[0] + last[1] - begin + voice.release * 1.3 + 0.05
    n = int(seconds * RATE)
    step = 32
    m = n // step + 2
    t = np.arange(m) * step / RATE + begin
    grid = np.arange(n) / step
    index = grid.astype(np.int64)
    part = grid - index

    def up(curve):
        return curve[index] * (1 - part) + curve[index + 1] * part

    out = np.zeros((2, n))
    reeds = voice.reeds or ((0.0, 1.0, 0.0),)

    for player in range(voice.players):
        rng = np.random.default_rng(seed * 131 + player * 7919)
        spread = 0.0 if voice.players == 1 else 2 * player / (voice.players - 1) - 1
        offset = rng.uniform(-0.3, 1.0) * voice.late if voice.players > 1 else rng.normal(0, 0.3) * voice.late
        midi = np.full(m, float(notes[0][2]))
        loud = np.full(m, float(notes[0][3]))
        dips = np.ones(m)
        depth = np.zeros(m)
        hump = np.zeros(m)

        for i, (start, length, pitch, velocity, flags) in enumerate(notes):
            at = start + offset + rng.normal(0, 0.004)
            end = notes[i + 1][0] if i + 1 < len(notes) else start + length

            if i:
                before = notes[i - 1]
                glide = voice.glide * (1 + 0.05 * abs(pitch - before[2])) * (3.2 if "~" in flags else 1.0)
                midi += (pitch - before[2]) * _step((t - at) / glide + 0.4)
                loud += (velocity - before[3]) * _step((t - at) / 0.06 + 0.5)

                if pitch == before[2] or "-" in flags or "!" in flags:
                    dips *= 1 - min(0.95, voice.dip * (1.7 if pitch == before[2] else 1.0)) * np.exp(-((t - at) / 0.028) ** 2)
                else:
                    dips *= 1 - voice.dip * 0.45 * np.exp(-((t - at) / 0.022) ** 2)

            if "!" in flags:
                hump += 0.35 * np.exp(-np.maximum(0, t - at) / 0.12) * (t >= at - 0.01)

            held = end - start

            if held > 0.3 and "v" not in flags:
                wait = voice.vibrato[2]
                depth += _step((t - at - wait) / 0.5) * (1 - _step((t - end) / 0.05 + 1)) * min(1.0, held / 0.9)

            if held > 0.5:
                x = np.clip((t - at) / held, 0, 1)
                hump += voice.swell * np.sin(np.pi * x) ** 1.3 * (0.6 + 0.4 * min(held, 2.5) / 2.5) - voice.swell * 0.3 * (x > 0) * (x < 1)

            # A bow (or a breath) lasts only so long.
            if voice.bow and held > voice.bow * 1.5:
                changes = int(held / voice.bow)

                for change in range(1, changes):
                    when = at + held * (change + rng.uniform(-0.25, 0.25)) / changes
                    dips *= 1 - 0.3 * np.exp(-((t - when) / 0.05) ** 2)

            if "." in flags:
                stop = at + min(length, 0.16 + 0.25 * length)
                dips *= 1 - (t > stop) * (1 - np.exp(-np.maximum(0, t - stop) / 0.045)) * (t < end)

        rate = voice.vibrato[0] * (1 + 0.05 * rng.normal() + 0.05 * slow_noise(m, 1.2 * step, rng))
        wave = np.sin(2 * np.pi * (np.cumsum(rate) * step / RATE + rng.uniform()))
        cents = voice.vibrato[1] * depth * wave * (1 + 0.15 * slow_noise(m, 1.5 * step, rng))
        cents = cents + voice.wander * slow_noise(m, 0.9 * step, rng) + voice.jitter * slow_noise(m, 9.0 * step, rng) + voice.detune * rng.normal()

        if voice.scoop:
            cents = cents - voice.scoop * np.exp(-np.maximum(0, t - first) / 0.07)

        if voice.growl:
            cents = cents + voice.growl * slow_noise(m, 38.0 * step, rng)

        level = loud * (1 + hump) * dips * (1 + 0.05 * slow_noise(m, 2.0 * step, rng)) * (1 + voice.tremble * depth * wave)
        stop = last[0] + last[1] + offset
        level = level * _step((t - first - offset) / voice.attack + (0.15 if voice.attack < 0.03 else 0.0)) * (1 - _step((t - stop) / voice.release))
        level = np.maximum(level, 0.0)
        dyn = np.clip(level, 0, 1.15) ** 1.15
        pitch_hz = 440.0 * 2.0 ** ((midi + cents / 100 - 69) / 12)
        phase = np.cumsum(up(pitch_hz)) / RATE
        level_n = up(level)
        dyn_n = np.clip(up(dyn), 0, 1).astype(np.float32)
        vowel = up(np.clip(0.5 + 0.5 * hump / max(voice.swell, 1e-3), 0, 1)).astype(np.float32) if voice.other is not None else None

        for cents_off, reed_gain, side in reeds:
            turn = phase * 2 ** (cents_off / 1200) + rng.uniform()
            own = np.zeros(n, dtype=np.float32)

            for i, note in enumerate(notes):
                a = 0 if i == 0 else int((note[0] + offset - begin - 0.02) * RATE)
                b = n if i == len(notes) - 1 else int((notes[i + 1][0] + offset - begin + 0.02) * RATE)
                a = max(0, a)
                b = min(n, b)

                if b - a < 4:
                    continue

                window = np.ones(b - a, dtype=np.float32)
                fade = min(int(0.04 * RATE), b - a)

                if i:
                    window[:fade] = np.linspace(0, 1, fade)

                if i < len(notes) - 1:
                    window[-fade:] *= np.linspace(1, 0, fade)

                octave = round(cents_off / 1200)
                d = dyn_n[a:b]
                cut = turn[a:b]
                x = read(voice.tone(note[2] + 12 * octave, 0.0), cut) * (1 - d) + read(voice.tone(note[2] + 12 * octave, 1.0), cut) * d

                if vowel is not None:
                    v = vowel[a:b]
                    y = read(voice.tone(note[2], 0.0, 1), cut) * (1 - d) + read(voice.tone(note[2], 1.0, 1), cut) * d
                    x = x * (1 - v) + y * v

                own[a:b] += x * window

            place = np.clip(spread * voice.width + side, -1, 1)
            angle = (place + 1) * np.pi / 4
            signal = own * level_n * reed_gain
            out[0] += signal * np.cos(angle)
            out[1] += signal * np.sin(angle)

        if (voice.breath or voice.chiff) and player < 2:
            size = good(n)
            air = noise(size, voice.breath_band[0], voice.breath_band[1], rng, -5.0)[:n]
            f0 = float(np.median(pitch_hz))
            ring = shape(noise(size, f0 * 0.7, f0 * 5.0, rng), _peaks((f0, 14, .06), (2 * f0, 11, .05), (3 * f0, 8, .05)))[:n] * 0.5
            strength = voice.breath * up(level ** 0.7)

            if voice.chiff:
                burst = np.zeros(m)

                for i, note in enumerate(notes):
                    if i == 0 or "-" in note[4] or "!" in note[4] or note[2] == notes[i - 1][2]:
                        burst += note[3] * np.exp(-np.abs(t - note[0] - offset - 0.012) / 0.022)

                strength = strength + voice.chiff * up(burst)

            angle = (np.clip(spread * voice.width, -1, 1) + 1) * np.pi / 4
            signal = (air * 0.6 + ring) * strength * (voice.players / 2 if voice.players > 1 else 1.0)
            out[0] += signal * np.cos(angle)
            out[1] += signal * np.sin(angle)

    return begin, out * (0.3 / voice.players ** 0.6 / len(reeds) ** 0.5)


def _section(spec, players, **how):
    return Voice(spec, players=players, width=how.pop("width", 0.55), late=how.pop("late", 0.022), detune=how.pop("detune", 4.0), bow=how.pop("bow", 3.2), **how)


VOICES = {
    # Bows. Sections breathe and drift; solo players speak.
    "violins": _section(bowed(VIOLIN, 1500, 5200), 6, attack=0.22, release=0.45, vibrato=(5.4, 11, .3), breath=.012, breath_band=(2500, 9000)),
    "violas": _section(bowed(VIOLA, 1200, 4300), 5, attack=0.22, release=0.45, vibrato=(5.2, 10, .3), breath=.012, breath_band=(2000, 8000)),
    "celli": _section(bowed(CELLO, 900, 3600), 5, attack=0.2, release=0.45, vibrato=(5.0, 10, .3), breath=.012, breath_band=(1500, 7000)),
    "basses": _section(bowed(BASS, 500, 2200), 3, attack=0.2, release=0.4, vibrato=(4.6, 6, .4), width=.3),
    "sordino": _section(bowed(VIOLA, 750, 1700), 6, attack=0.5, release=0.9, vibrato=(5.0, 8, .4), breath=.02, breath_band=(1500, 6000)),
    "harmonics": _section(glass_spec, 5, attack=0.8, release=1.2, vibrato=(5.0, 5, .5), breath=.05, breath_band=(3000, 9000), width=.8),
    "spicc": _section(bowed(CELLO, 1300, 5200), 5, attack=0.012, release=0.07, vibrato=(5, 0, 9), late=0.010, breath=.03, breath_band=(1800, 8000), width=.45),
    "spicc_high": _section(bowed(VIOLIN, 1800, 6500), 5, attack=0.010, release=0.06, vibrato=(5, 0, 9), late=0.010, breath=.03, breath_band=(2500, 9000), width=.5),
    "cello": Voice(bowed(CELLO, 1000, 4200), glide=.06, attack=.09, release=.25, scoop=18, vibrato=(5.1, 17, .22), breath=.02, breath_band=(1500, 7000), swell=.28),
    "fiddle": Voice(bowed(VIOLIN, 1900, 6800), glide=.035, attack=.035, release=.1, scoop=25, vibrato=(5.6, 13, .2), breath=.03, breath_band=(2500, 9000), swell=.22),
    # Winds.
    "flute": Voice(flute_spec, glide=.03, attack=.05, release=.12, scoop=30, vibrato=(4.9, 11, .3), tremble=.13, breath=.05, breath_band=(1500, 5500), chiff=.13, swell=.25),
    "ney": Voice(flute_spec, glide=.07, attack=.11, release=.25, scoop=60, vibrato=(4.6, 16, .35), tremble=.2, breath=.10, breath_band=(1000, 5000), chiff=.18, swell=.35),
    "clarinet": Voice(clarinet_spec, glide=.03, attack=.05, release=.1, scoop=10, vibrato=(5.0, 4, .5), breath=.015, swell=.3),
    "duduk": Voice(reed(REEDY, 1100, 2600, .9), glide=.075, attack=.12, release=.22, scoop=45, vibrato=(4.8, 19, .3), tremble=.08, breath=.035, swell=.3),
    # Reeds and drones of the harbour.
    "accordion": Voice(reed(BOX, 2300, 5200), glide=.006, attack=.03, release=.06, vibrato=(5, 0, 9), wander=1, jitter=.4, dip=.5, swell=.25, breath=.01,
                       reeds=((-7, .8, -.2), (8, .8, .2), (0, .7, 0))),
    "concertina": Voice(reed(BOX, 1500, 3200), glide=.006, attack=.05, release=.09, vibrato=(5, 0, 9), wander=1, jitter=.4, dip=.45, swell=.3, breath=.02,
                        reeds=((-4, 1, -.12), (5, .8, .12))),
    "harmonium": Voice(reed(BOX, 900, 2200, .9), glide=.006, attack=.16, release=.3, vibrato=(5, 0, 9), wander=1.5, jitter=.5, dip=.35, swell=.2, breath=.03,
                       reeds=((-3, 1, -.3), (4, 1, .3), (-1200, .5, 0))),
    "hurdy": Voice(reed(NASAL, 3200, 6500, .8), glide=.02, attack=.03, release=.06, vibrato=(5.5, 5, .3), wander=3, jitter=2.5, dip=.45, swell=.1, breath=.05,
                   breath_band=(2000, 8000), growl=1.5),
    # Brass.
    "horns": _section(brassy(HORN, 380, 1500), 4, attack=.09, release=.2, vibrato=(5, 3, .6), scoop=20, glide=.03, bow=0, late=.018, width=.4, swell=.22),
    "trombones": _section(brassy(TROMBONE, 420, 2400, 1.3), 3, attack=.05, release=.14, vibrato=(5, 2, .6), scoop=15, glide=.03, bow=0, late=.014, width=.4),
    "tubas": _section(brassy(HORN, 220, 900), 2, attack=.08, release=.2, vibrato=(5, 0, 9), glide=.03, bow=0, width=.2),
    "horn": Voice(brassy(HORN, 420, 1700), glide=.03, attack=.08, release=.2, scoop=22, vibrato=(5, 5, .5), swell=.28),
    "trumpet": Voice(brassy(TROMBONE, 900, 4200, 1.3), glide=.025, attack=.035, release=.1, scoop=18, vibrato=(5.4, 7, .35), swell=.2),
    # Voices.
    "child": Voice(throat("m", 1.32, .85), throat("u", 1.32, .95), glide=.075, attack=.11, release=.18, scoop=55, vibrato=(5.2, 7, .5), wander=9, jitter=4.5, dip=.22, swell=.3,
                   breath=.035, breath_band=(1500, 7000)),
    "alto": Voice(throat("m", 1.14), throat("o", 1.14), glide=.085, attack=.12, release=.22, scoop=45, vibrato=(5.1, 15, .4), wander=7, jitter=3, dip=.2, swell=.3,
                  breath=.03, breath_band=(1500, 7000)),
    "man": Voice(throat("m", 1.0), throat("o", 1.0), glide=.09, attack=.12, release=.22, scoop=50, vibrato=(4.8, 12, .5), wander=9, jitter=5, dip=.22, swell=.3,
                 breath=.05, breath_band=(1200, 6000), growl=2.5),
    "women": _section(throat("u", 1.14), 6, other=throat("a", 1.14), attack=.3, release=.6, vibrato=(5.3, 15, .3), glide=.09, scoop=30, wander=8, jitter=3,
                      breath=.03, width=.75, late=.035, bow=0),
    "men": _section(throat("u", .98), 6, other=throat("o", .98), attack=.3, release=.6, vibrato=(4.9, 13, .3), glide=.09, scoop=30, wander=8, jitter=3,
                    breath=.03, width=.75, late=.035, bow=0),
    "crowd": _section(throat("m", 1.05), 9, other=throat("o", 1.08), attack=.12, release=.25, vibrato=(5.1, 12, .3), glide=.08, scoop=45, wander=13, jitter=5,
                      breath=.05, width=.9, late=.05, detune=9, bow=0),
    "stone": _section(throat("u", .72, 1.0), 5, other=throat("a", .72, 1.0), attack=.9, release=1.8, vibrato=(3.1, 5, .8), glide=.25, wander=5, jitter=1.0,
                      breath=.06, breath_band=(300, 2500), width=.9, late=.09, detune=5, swell=.5, bow=0),
    # Glass and electricity.
    "glass": Voice(glass_spec, players=3, width=.7, glide=.03, attack=.5, release=1.1, vibrato=(4.4, 3, .5), wander=2.5, jitter=.8, breath=.03, breath_band=(2500, 9000),
                   swell=.4, detune=3),
    "warm": _section(bowed(lambda f: np.ones_like(f), 380, 1500), 4, attack=.7, release=1.3, vibrato=(4.0, 3, .5), width=.85, detune=7, bow=0, late=.03),
    "cold": _section(reed(lambda f: np.ones_like(f), 700, 1900, 1.0, .25), 3, attack=.5, release=1.0, vibrato=(4.0, 1, .5), width=.9, detune=5, bow=0, wander=2),
    "sub": Voice(lambda f0, dyn: np.array([1.0, .12 + .25 * dyn, .04 + .1 * dyn, .02 * dyn]), glide=.08, attack=.05, release=.18, vibrato=(5, 0, 9), wander=1, jitter=0,
                 dip=.3),
    "pulse": Voice(reed(lambda f: np.ones_like(f), 260, 1900, .9, .8), glide=.01, attack=.006, release=.05, vibrato=(5, 0, 9), wander=1, jitter=0, dip=.7,
                   reeds=((-6, 1, -.3), (6, 1, .3))),
}

# --- Struck things ------------------------------------------------------------------------------------------

TAKES = {}
VARIANTS = 4


def take(kind, midi=60, velocity=0.8, seconds=None, variant=0):
    """A struck sound, kept: ``kind`` from STRUCK, by pitch, by strength (in six steps), one of a few takes."""
    strength = max(1, min(6, int(np.ceil(velocity * 6))))
    key = (kind, round(float(midi), 2), strength, seconds and round(seconds, 1), variant % VARIANTS)

    if key not in TAKES:
        rng = rng_of(*key)
        maker = STRUCK[kind]
        x = maker(float(midi), strength / 6, rng, seconds)
        TAKES[key] = (x / (np.abs(x).max() + 1e-9)).astype(np.float32)

    return TAKES[key] * velocity ** 1.2


def string(midi, strength, rng, seconds, pick, stiff, ring, damp, courses=(0.0,), dark=5500.0, body=(), nail=0.1, nail_band=(1800, 7000), attack=0.0008, wood=0.25):
    """A plucked or hammered string: two directions of swing (a beating), courses, the place and hardness of the pick, the body's thump."""
    f0 = float(hz(midi))
    ring = ring * (220.0 / f0) ** 0.45
    seconds = seconds or min(7.0, ring * 2.6 + 0.3)
    k = np.arange(1, max(2, min(70, int(15000 / f0))) + 1)
    freqs, amps, falls = [], [], []
    bright = dark * (0.35 + 0.65 * strength)
    place = pick * rng.uniform(0.94, 1.06)
    base = np.sin(np.pi * k * place) / k / (1 + (k * f0 / bright) ** 2) ** 0.9

    for cents in courses:
        for swing, level, longer in ((0.0, 0.72, 0.45), (0.00035, 0.28, 1.15)):
            tune = f0 * 2 ** ((cents + rng.normal(0, 0.8)) / 1200) * (1 + swing)
            f = k * tune * np.sqrt(1 + stiff * k * k)
            freqs.append(f)
            amps.append(base * level * rng.uniform(0.85, 1.15, len(k)))
            falls.append(ring * longer / (1 + damp * (f / 1000.0) ** 1.3))

    phases = rng.uniform(-0.5, 0.5, sum(len(f) for f in freqs))
    out = modal(np.concatenate(freqs), np.concatenate(amps), np.concatenate(falls), seconds, phases, attack)
    out /= np.abs(out).max() + 1e-9
    n = len(out)

    if body:
        out += modal([f * rng.uniform(.98, 1.02) for f, _, _ in body], [a for _, a, _ in body], [s for _, _, s in body], seconds, 0.0) * wood * (0.5 + 0.5 * strength)

    if nail:
        short = int(0.05 * RATE)
        out[:short] += noise(4096, *nail_band, rng)[:short] * np.exp(-np.arange(short) / RATE / 0.006) * nail * (0.3 + strength) * edges(short, 0.0005, 0.01)

    return out


OUD_BODY = ((98, 1.0, .06), (185, .8, .05), (310, .5, .035), (520, .3, .02))
HARP_BODY = ((120, .6, .05), (240, .5, .04))


def oud(midi, s, rng, seconds):
    return string(midi, s, rng, seconds, .16, .00012, .62, 2.6, (-3.5, 3.5), 5200, OUD_BODY, .1, (1500, 5000))


def harp(midi, s, rng, seconds):
    return string(midi, s, rng, seconds, .36, .00006, 1.35, 1.7, (0.0,), 4300, HARP_BODY, .05, (1200, 4000), .0015, .2)


def mandolin(midi, s, rng, seconds):
    return string(midi, s, rng, seconds, .11, .0002, .5, 1.6, (-6, 6), 8500, ((210, .8, .04), (420, .5, .03)), .07, (2500, 8000))


def qanun(midi, s, rng, seconds):
    return string(midi, s, rng, seconds, .09, .00025, 1.0, 1.3, (-5, 0, 6), 9500, ((160, .6, .05),), .07, (2500, 8000))


def dulcimer(midi, s, rng, seconds):
    return string(midi, s, rng, seconds, .13, .0002, 1.25, 1.25, (-4, 1, 5), 7000, ((140, .7, .05), (260, .5, .04)), .07, (900, 4000), .0012)


def pizz(midi, s, rng, seconds):
    return string(midi, s, rng, seconds, .2, .0001, .2, 3.0, (-6, 0, 7), 4200, ((190, .9, .05), (300, .7, .04), (470, .5, .03)), .08, (1200, 4500), .0015, .4)


def upright(midi, s, rng, seconds):
    return string(midi, s, rng, seconds, .24, .0001, .5, 4.5, (0.0,), 2600, ((62, .8, .08), (105, 1.0, .07), (210, .5, .04)), .12, (700, 2500), .003, .3)


def guitar(midi, s, rng, seconds):
    return string(midi, s, rng, seconds, .19, .0001, 1.0, 2.2, (0.0,), 4200, ((102, 1.0, .07), (205, .8, .05), (390, .4, .03)), .1, (1500, 5000), .001, .3)


def piano(midi, s, rng, seconds):
    """A piano with felt over the strings: soft hammers, three strings, wood and felt to hear."""
    f0 = float(hz(midi))
    stiff = 0.00011 * 2 ** ((midi - 48) / 9)
    ring = 2.9 * (220 / f0) ** 0.55
    seconds = seconds or min(8.0, ring * 2.2)
    k = np.arange(1, max(2, min(50, int(9000 / f0))) + 1)
    cut = 620 * (0.5 + 1.6 * s) + f0 * 0.8
    base = np.abs(np.sin(np.pi * k * 0.125)) ** 0.7 / k ** 0.75 / (1 + (k * f0 / cut) ** 2) ** 1.25
    freqs, amps, falls = [], [], []

    for cents in ((-0.9, 0.2, 1.1) if midi > 45 else (-0.5, 0.6)):
        f = k * f0 * 2 ** ((cents + rng.normal(0, .25)) / 1200) * np.sqrt(1 + stiff * k * k)

        for level, longer in ((0.75, 0.32), (0.25, 1.3)):
            freqs.append(f)
            amps.append(base * level * rng.uniform(.85, 1.15, len(k)))
            falls.append(ring * longer / (1 + 1.1 * (f / 1000) ** 1.1))

    out = modal(np.concatenate(freqs), np.concatenate(amps), np.concatenate(falls), seconds, rng.uniform(-.4, .4, sum(map(len, freqs))), .0035)
    out /= np.abs(out).max()
    out += modal([72, 118, 176, 263, 410], [.9, 1, .7, .4, .2], [.05, .045, .035, .03, .02], seconds, 0.0, .002) * 0.10
    short = int(.09 * RATE)
    out[:short] += noise(8192, 250, 2600, rng, -4)[:short] * np.exp(-np.arange(short) / RATE / .016) * .035 * edges(short, .002, .02)
    return out


def bar(ratios, levels, falls, noise_level=0.1, band=(1500, 7000), pair=0.0, attack=0.001, bend=0.0):
    """A maker for bars, bells, cups: modes as ratios of the pitch, optionally in slightly mistuned pairs (they beat)."""
    ratios = np.asarray(ratios, dtype=float)
    levels = np.asarray(levels, dtype=float)
    falls = np.asarray(falls, dtype=float)

    def make(midi, s, rng, seconds):
        f0 = float(hz(midi))
        scale = (523.0 / f0) ** 0.35
        lengths = falls * scale
        length = seconds or min(9.0, lengths.max() * 4.0 + 0.1)
        hard = levels * (0.35 + 0.65 * s) ** (0.45 * np.log2(ratios + 1))
        r = ratios * (1 + bend * rng.normal(0, 1, len(ratios)))

        if pair:
            f = np.concatenate([f0 * r * (1 - pair * rng.uniform(.3, 1, len(r))), f0 * r * (1 + pair * rng.uniform(.3, 1, len(r)))])
            out = modal(f, np.concatenate([hard * .6, hard * .4]), np.concatenate([lengths, lengths * .9]), length, rng.uniform(0, 6.28, len(f)), attack)
        else:
            out = modal(f0 * r, hard, lengths, length, rng.uniform(-.5, .5, len(r)), attack)

        out /= np.abs(out).max() + 1e-9

        if noise_level:
            short = min(len(out), int(.03 * RATE))
            out[:short] += noise(4096, *band, rng)[:short] * np.exp(-np.arange(short) / RATE / .004) * noise_level * s

        return out

    return make


tide_bell = bar((.5, 1, 1.189, 1.5, 2, 2.52, 2.66, 3.01, 4.17, 5.43, 6.8, 8.2), (.55, 1, .7, .28, .8, .3, .22, .35, .25, .16, .08, .05),
                (4.2, 2.8, 2.1, 1.4, 1.5, .8, .7, .65, .4, .28, .18, .12), .12, (1500, 6000), .0009, .0015)
#: A bell whose third is major (for the bright pieces).
clear_bell = bar((.5, 1, 1.26, 1.5, 2, 3, 4.02, 5.1, 6.4), (.45, 1, .32, .25, .6, .3, .18, .1, .05), (3.6, 2.6, 1.7, 1.3, 1.4, .8, .45, .3, .18), .08, (1500, 6000), .0008, .001)
handpan = bar((1, 2, 3.0, 4.02, 5.05, 6.3), (1, .62, .34, .06, .05, .02), (1.0, .75, .5, .16, .1, .06), .08, (300, 2200), .0012, .003, .0028)
marimba = bar((1, 3.98, 9.4, 16.2), (1, .28, .09, .03), (.38, .09, .035, .02), .1, (600, 3500), 0, .0015, .0)
bone = bar((1, 2.72, 5.31, 8.7, 12.6), (1, .7, .4, .22, .12), (.085, .05, .03, .018, .012), .3, (1200, 6500), 0, .0006, .015)
celesta = bar((1, 2.0, 4.0, 6.8), (1, .12, .24, .06), (1.1, .5, .2, .06), .05, (2000, 7000), .0004, .0015, .001)
glock = bar((1, 2.756, 5.404, 8.93), (1, .4, .2, .08), (1.6, .6, .25, .1), .07, (3000, 9000), .0004, .0008, .001)
cup = bar((1, 2.32, 4.25, 6.63, 9.4), (1, .35, .16, .08, .03), (2.2, 1.1, .6, .3, .15), .03, (2500, 8000), .0011, .004, .002)
stone_bar = bar((1, 2.41, 3.9, 5.2, 7.7), (1, .35, .22, .1, .06), (1.3, .5, .28, .15, .08), .16, (800, 4000), .0015, .0015, .008)


def musicbox(midi, s, rng, seconds):
    """A steel tine: clear, short of breath, with the pin's scratch before it."""
    f0 = float(hz(midi))
    scale = (700.0 / f0) ** .3
    length = seconds or 3.2
    f = np.array([1, 1.0011, 2.0, 3.01, 6.27, 6.31, 9.1]) * f0
    out = modal(f, np.array([1, .5, .1, .06, .22, .14, .04]) * np.array([1, 1, 1, 1, s + .3, s + .3, s]), np.array([.85, 1.1, .5, .3, .12, .1, .05]) * scale, length,
                rng.uniform(-.3, .3, 7), .0006)
    out /= np.abs(out).max()
    short = int(.03 * RATE)
    out[:short] += noise(4096, 2500, 9000, rng)[:short] * np.exp(-np.arange(short) / RATE / .003) * .07
    return out


MEMBRANE = np.array([1, 1.594, 2.136, 2.296, 2.653, 2.918, 3.156, 3.501, 3.6, 3.652, 4.06, 4.154])


def skin(midi, s, rng, seconds, drop, drop_time, fall, tone, hit, hit_band, hit_time, low_only=1.0):
    """A drum skin: the round membrane's modes, a pitch that sinks as the blow dies away, the stick or the hand."""
    f0 = float(hz(midi)) * rng.uniform(.985, 1.015)
    length = seconds or fall * 5 + .1
    n = int(length * RATE)
    t = np.arange(n) / RATE
    phase = 2 * np.pi * np.cumsum(f0 * (1 + drop * s * np.exp(-t / drop_time))) / RATE
    out = np.zeros(n)

    for i, ratio in enumerate(MEMBRANE):
        level = tone ** i * rng.uniform(.7, 1.3) * (1.0 if i == 0 else low_only * (.5 + .5 * s))
        out += level * np.sin(ratio * phase + rng.uniform(0, 6.28)) * np.exp(-t / (fall / (1 + .55 * i)))

    out /= np.abs(out).max()
    strike = noise(good(max(n, 8192)), *hit_band, rng, -2.0)[:n] * np.exp(-t / hit_time)
    out += strike * hit * (.25 + .75 * s) * .4
    return out * edges(n, .0008, min(.1, length * .3))


def taiko(midi, s, rng, seconds):
    return skin(midi, s, rng, seconds, .45, .035, .34, .62, .55, (300, 3800), .02)


def boom(midi, s, rng, seconds):
    return skin(midi, s, rng, seconds, .7, .06, .62, .35, .18, (80, 900), .03, .6)


def timpani(midi, s, rng, seconds):
    f0 = float(hz(midi))
    length = seconds or 2.6
    out = modal(f0 * np.array([1, 1.504, 1.742, 2.0, 2.245, 2.494, 2.8, 2.98]), np.array([1, .75, .16, .5, .12, .3, .1, .16]) * np.array([1] + [.4 + .6 * s] * 7),
                np.array([.9, .7, .2, .5, .2, .35, .15, .2]), length, rng.uniform(0, 1.5, 8), .002)
    out /= np.abs(out).max()
    short = int(.06 * RATE)
    out[:short] += noise(8192, 150, 1800, rng)[:short] * np.exp(-np.arange(short) / RATE / .012) * .25 * s
    return out


def doum(midi, s, rng, seconds):
    return skin(midi, s, rng, seconds, .22, .03, .19, .45, .16, (200, 1500), .012)


def tek(midi, s, rng, seconds):
    return skin(midi + 19, s, rng, seconds, .05, .02, .05, .92, .8, (900, 6500), .013)


def slap(midi, s, rng, seconds):
    return skin(midi + 12, s, rng, seconds, .12, .02, .07, .85, 1.0, (600, 5000), .018)


def _burst(rng, n, band, slope=0.0):
    return noise(good(max(n, 8192)), *band, rng, slope)[:n]


def shaker(midi, s, rng, seconds):
    n = int(.12 * RATE)
    t = np.arange(n) / RATE
    return _burst(rng, n, (3800, 11000)) * np.minimum(t / .025, 1) ** 1.5 * np.exp(-np.maximum(0, t - .025) / (.016 + .01 * s))


def salt(midi, s, rng, seconds):
    """A shaker of coarse salt: single grains."""
    n = int(.22 * RATE)
    out = np.zeros(n)

    for at in np.sort(rng.beta(2, 4, int(18 + 22 * s))) * (n - 900):
        i = int(at)
        out[i:i + 700] += modal([rng.uniform(2600, 9000), rng.uniform(3500, 10000)], [1, .6], [.002, .0015], 700 / RATE, 0, .0002)[:700] * rng.uniform(.3, 1)

    return out


def jingle(midi, s, rng, seconds):
    f = rng.uniform(3800, 11500, 26)
    return modal(f, rng.uniform(.3, 1, 26), rng.uniform(.03, .16, 26), .7, rng.uniform(0, 6.28, 26), .0006)


def clap(midi, s, rng, seconds):
    n = int(.22 * RATE)
    out = np.zeros(n)

    for hand in range(5):
        i = int(rng.uniform(0, .022) * RATE)
        m = n - i
        t = np.arange(m) / RATE
        out[i:] += shape(_burst(rng, m, (700, 5000)), bell(rng.uniform(950, 1500), 8, .6))[:m] * np.exp(-t / rng.uniform(.006, .012)) * rng.uniform(.5, 1)

    return out


def stomp(midi, s, rng, seconds):
    n = int(.4 * RATE)
    t = np.arange(n) / RATE
    return (modal([58, 92, 141, 233, 390], [1, .8, .5, .3, .15], [.07, .06, .04, .025, .015], .4, rng.uniform(0, 1, 5), .002)
            + _burst(rng, n, (150, 1400), -4) * np.exp(-t / .014) * .25)


def brush(midi, s, rng, seconds):
    """Brushes on a snare."""
    n = int(.2 * RATE)
    t = np.arange(n) / RATE
    return _burst(rng, n, (1400, 9500), -2) * np.minimum(t / .008, 1) * (np.exp(-t / .03) + .25 * np.exp(-t / .07))


def snare(midi, s, rng, seconds):
    n = int(.35 * RATE)
    t = np.arange(n) / RATE
    head = skin(52, s, rng, .35, .1, .02, .06, .8, .3, (400, 3000), .008)
    return head * .8 + _burst(rng, n, (1300, 9000), -1.5) * np.exp(-t / (.045 + .03 * s)) * .33


def tick(midi, s, rng, seconds):
    return modal(np.array([1, 1.47, 2.63, 3.9]) * float(hz(midi + 24)), [1, .6, .4, .2], [.012, .009, .006, .004], .1, rng.uniform(0, 1, 4), .0003)


def block(midi, s, rng, seconds):
    return modal(np.array([1, 1.62, 2.9]) * float(hz(midi)), [1, .5, .25], [.035, .02, .01], .25, rng.uniform(0, 1, 3), .0005)


def anvil(midi, s, rng, seconds):
    """Struck iron: many crooked modes; the thin ones ring on."""
    f0 = float(hz(midi))
    r = np.sort(np.concatenate([[1.0, 1.51, 2.08, 2.77], rng.uniform(1.2, 14, 26)]))
    out = modal(f0 * r, 1 / r ** .35 * rng.uniform(.4, 1, len(r)), (.55 / (1 + .12 * r)) * rng.uniform(.4, 1.3, len(r)), seconds or 2.2, rng.uniform(0, 6.28, len(r)), .0003)
    out /= np.abs(out).max()
    short = int(.02 * RATE)
    out[:short] += noise(4096, 2000, 9000, rng)[:short] * np.exp(-np.arange(short) / RATE / .003) * .5
    return out


def clank(midi, s, rng, seconds):
    """A thick plate or a pipe, damped."""
    f0 = float(hz(midi))
    r = np.array([1, 1.73, 2.4, 3.36, 4.1, 5.2, 6.7, 8.3, 9.9]) * rng.uniform(.97, 1.03, 9)
    return modal(f0 * r, [1, .8, .7, .5, .45, .35, .25, .15, .1], np.array([.2, .16, .13, .1, .09, .07, .05, .04, .03]), seconds or .9, rng.uniform(0, 6.28, 9), .0005)


def gong(midi, s, rng, seconds):
    """A tam-tam: the low tone first, the high shimmer blooms after it."""
    length = seconds or 7.0
    n = int(length * RATE)
    t = np.arange(n) / RATE
    f0 = float(hz(midi))
    r = 1 + 40 * rng.beta(1.1, 3.0, 220)
    deep = modal(f0 * r[:60] ** .8, rng.uniform(.3, 1, 60) / r[:60] ** .6, rng.uniform(1.2, 2.6, 60), length, rng.uniform(0, 6.28, 60), .01)
    bloom = modal(f0 * 6 * r[60:] ** .75, rng.uniform(.3, 1, 160) / r[60:] ** .3, rng.uniform(.8, 1.9, 160), length, rng.uniform(0, 6.28, 160), .01)
    return (deep / np.abs(deep).max() + .55 * s * bloom / np.abs(bloom).max() * (1 - np.exp(-t / .35))) * edges(n, .004, length * .4)


def swell(midi, s, rng, seconds):
    """A cymbal rolled from nothing to loud: the peak is at its end (``seconds``), then it falls."""
    rise = seconds or 2.5
    n = int((rise + 2.2) * RATE)
    t = np.arange(n) / RATE
    metal = modal(rng.uniform(900, 11000, 160), rng.uniform(.2, 1, 160), 60.0, n / RATE, rng.uniform(0, 6.28, 160), .001)[:n]
    metal = metal / np.sqrt(np.mean(metal ** 2))
    x = .55 * metal + .8 * _burst(rng, n, (900, 11000), -1)
    dark = shape(x, low(1900, 1))
    rising = np.clip(t / rise, 0, 1)
    level = np.where(t < rise, rising ** 2.6, np.exp(-(t - rise) / .55))
    return (dark * (1 - rising ** 2) + x * rising ** 2) * level * edges(n, .01, .4)


def crash(midi, s, rng, seconds):
    n = int(3.5 * RATE)
    t = np.arange(n) / RATE
    metal = modal(rng.uniform(500, 12000, 200), rng.uniform(.2, 1, 200), rng.uniform(.3, 1.1, 200), 3.5, rng.uniform(0, 6.28, 200), .001)
    return metal / np.abs(metal).max() + _burst(rng, n, (1500, 11000)) * np.exp(-t / .25) * .12


def heart(midi, s, rng, seconds):
    """A heartbeat: two beats, felt more than heard."""
    n = int(.75 * RATE)
    out = np.zeros(n)

    for at, level, pitch in ((0.0, 1.0, 52), (.24, .7, 60)):
        i = int(at * RATE)
        out[i:] += modal([pitch, pitch * 1.6, pitch * 2.3], [1, .45, .16], [.055, .04, .025], .5, 0, .008)[:n - i] * level if n - i <= int(.5 * RATE) else np.pad(
            modal([pitch, pitch * 1.6, pitch * 2.3], [1, .45, .16], [.055, .04, .025], .5, 0, .008), (0, n - i - int(.5 * RATE))) * level

    return out


STRUCK = {
    "oud": oud, "harp": harp, "mandolin": mandolin, "qanun": qanun, "dulcimer": dulcimer, "pizz": pizz, "upright": upright, "guitar": guitar, "piano": piano,
    "tide_bell": tide_bell, "clear_bell": clear_bell, "handpan": handpan, "marimba": marimba, "bone": bone, "celesta": celesta, "glock": glock, "cup": cup,
    "stone_bar": stone_bar, "musicbox": musicbox, "taiko": taiko, "boom": boom, "timpani": timpani, "doum": doum, "tek": tek, "slap": slap, "shaker": shaker,
    "salt": salt, "jingle": jingle, "clap": clap, "stomp": stomp, "brush": brush, "snare": snare, "tick": tick, "block": block, "anvil": anvil, "clank": clank,
    "gong": gong, "swell": swell, "crash": crash, "heart": heart,
}

# --- Long textures ----------------------------------------------------------------------------------------------


def bowed_metal(seconds, midi, rng, crooked=0.03, count=9, speed=0.35):
    """Bowed iron (a rail, a hull): a few crooked modes that come and go; stereo."""
    n = int(seconds * RATE)
    t = np.arange(n) / RATE
    f0 = float(hz(midi))
    out = np.zeros((2, n))

    for i in range(count):
        ratio = (i + 1) ** 1.12 * (1 + rng.normal(0, crooked))
        level = np.clip(slow_noise(n, speed * rng.uniform(.6, 1.6), rng) * .6 + .1, 0, None) / (i + 1) ** .7
        wobble = 1 + .0015 * slow_noise(n, 2.0, rng)
        x = np.sin(2 * np.pi * np.cumsum(f0 * ratio * wobble) / RATE + rng.uniform(0, 6.28)) * level
        side = rng.uniform(.1, .9) * np.pi / 2
        out[0] += x * np.cos(side)
        out[1] += x * np.sin(side)

    scrape = noise(good(n), 900, 5000, rng, -3)[:n] * np.clip(slow_noise(n, speed * 2, rng) * .5, 0, None) * .05
    out += scrape
    return out * edges(n, min(1.5, seconds / 4), min(2.0, seconds / 3)) * .3


def good(n):
    from .core import good_size
    return good_size(max(n, 4096))


def air(seconds, rng, low_hz=200, high_hz=2500, speed=0.25, depth=0.8):
    """Wind or breath: band noise whose colour and strength wander; stereo."""
    n = good(int(seconds * RATE))
    out = np.empty((2, n))
    a = noise(n, low_hz, high_hz * .45, rng, -3)
    b = noise(n, high_hz * .4, high_hz, rng, -2)

    for side in range(2):
        mix = np.clip(.5 + depth * .5 * slow_noise(n, speed, rng), 0, 1.4)
        out[side] = (a * .75 + noise(n, low_hz, high_hz * .45, rng, -3) * .5) * mix + (b * .5 + noise(n, high_hz * .4, high_hz, rng, -2) * .4) * mix ** 2.5 * .7

    m = int(seconds * RATE)
    return out[:, :m] * edges(m, min(1.0, seconds / 3), min(1.0, seconds / 3)) * .3


def inhale(seconds, rng, tract=1.2):
    """Somebody breathes in before they sing."""
    n = int(seconds * RATE)
    t = np.linspace(0, 1, n)
    x = shape(noise(good(max(n, 8192)), 700, 8500, rng, -2)[:n], _peaks((1400 * tract, 8, .3), (2700 * tract, 7, .3), (4200 * tract, 3, .3)))
    return x * np.sin(np.pi * t ** 1.4) ** 1.6 * .1
