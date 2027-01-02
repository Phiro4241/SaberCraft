"""Phase 34: a piece of music: its time, its buses (a group of instruments with a place in the room), and the mix.

The mix goes by loudness, not by feeling: each bus is brought to a level below the piece's own loudness (``level``
in LU), measured while it plays, so a piece can be balanced without ears and checked with numbers.
"""

import re

import numpy as np

from . import core, instruments, score
from .core import RATE, bell, chain, convolve, db, high, low, lufs, moving, rng_of, saturate, seed_of, shape, shelf
from .instruments import STRUCK, VOICES, Voice, line, phrases, take

HIT = re.compile(r"^([a-z_]+)(?:@(-?\d+))?$")


class Setting:
    """Chords set for voices: what pads, arpeggios and basses play from."""

    def __init__(self, chords, voices):
        self.chords = chords
        self.voices = voices

    def __iter__(self):
        return iter((start, length, voices, bass) for (start, length, _, _, bass), voices in zip(self.chords, self.voices))


class Piece:
    """``upm``: units (the 1 of the notes) a minute; ``tempo``: [(bar, factor)] slower (<1) or faster (>1) on the way."""

    def __init__(self, name, upm, per_bar, bars, loop=True, loudness=-18.0, tail=5.0, tempo=None, swing=0.0, human=0.008, glue=0.0, drive=0.0, eq=(), ceiling=-2.2,
                 lead_in=0.0, fade=2.0, contour=None, quality=0.4):
        self.name = name
        self.per_bar = per_bar
        self.bars = bars
        self.loop = loop
        self.loudness = loudness
        self.swing = swing
        self.human = human
        self.glue = glue
        self.drive = drive
        self.eq = eq
        self.ceiling = ceiling
        self.fade = fade
        self.contour = contour
        self.quality = quality
        self.buses = {}
        units = per_bar * bars
        grid = np.arange(0, units * 8 + 1) / 8
        factor = np.ones(len(grid))

        if tempo:
            factor = np.interp(grid / per_bar, [b for b, _ in tempo], [f for _, f in tempo])

        seconds = np.concatenate([[0.0], np.cumsum(1 / 8 * 60.0 / upm / ((factor[1:] + factor[:-1]) / 2))])
        length = seconds[-1]
        self.n = core.good_size(int(round(length * RATE))) if loop else core.good_size(int((length + tail + lead_in) * RATE))

        if loop:
            # (Under a thousandth faster or slower, so that the loop has a length that is quick to work with.)
            near = [core.good_size(int(length * RATE * f)) for f in (0.985, 0.99, 0.995, 1.0)]
            self.n = min(near, key=lambda m: abs(m - length * RATE))
            seconds *= self.n / RATE / length
        else:
            seconds += lead_in

        self.grid = grid
        self.seconds = seconds
        self.unit = 60.0 / upm

    def at(self, unit):
        """Seconds of a unit counted from the beginning (runs on past the end of a loop)."""
        whole = self.per_bar * self.bars
        turns = np.floor(unit / whole) if self.loop else 0
        unit = unit - turns * whole

        if self.swing:
            beat = np.floor(unit)
            x = unit - beat
            unit = beat + (x * (1 + 2 * self.swing) if x <= 0.5 else (0.5 + self.swing) + (x - 0.5) * (1 - 2 * self.swing))

        if unit > whole:
            return self.seconds[-1] + (unit - whole) * self.unit

        return float(np.interp(unit, self.grid, self.seconds)) + turns * self.n / RATE

    def bus(self, name, level=-6.0, room="hall", wet=0.3, pan=0.0, width=1.0, hp=None, lp=None, eq=(), drive=0.0, echo=None, dry=1.0, crest=15.0):
        bus = Bus(self, name, level, room, wet, pan, width, hp, lp, eq, drive, echo, dry)
        bus.crest = crest
        self.buses[name] = bus
        return bus

    def set(self, progression, voices=4, low=50, high=74, open_=False, wrap=None):
        """Sets a progression (text) for voices, each led the shortest way."""
        found = score.chords(progression, self.per_bar)
        return Setting(found, score.lead(found, voices, low, high, open_, self.loop if wrap is None else wrap))

    def finish(self, log=None):
        n = self.n
        out = np.zeros((2, n))
        sends = {}

        for bus in self.buses.values():
            x = bus.made()

            if x is None:
                continue

            out += x * bus.dry

            if bus.wet:
                sends.setdefault(bus.room, np.zeros((2, n)))
                sends[bus.room] += x * bus.wet

            if log is not None:
                log.append(f"  {bus.name:12s} {lufs(x):6.1f} LUFS  peak {20 * np.log10(np.abs(x).max()):6.1f}")

        for name, x in sends.items():
            wet = convolve(x, core.room(name), self.loop)

            if log is not None:
                log.append(f"  room {name:8s} {lufs(wet):6.1f} LUFS")

            out += wet

        # The hall and the soft players are dark: the whole gets its air back; what fights also gets less rumble.
        air = (shelf(2600, 6.0), bell(1900, 1.5, 1.2), bell(62, -3.0, 1.2)) if self.loudness > -15.9 else (shelf(3000, 3.0),)
        out = shape(out, chain(high(28, 2), low(15500, 3), *air, *self.eq))
        out *= db(-20.0 - lufs(out))
        out = core.glue(out, self.glue)
        out = saturate(out, self.drive)

        if not self.loop:
            end = int(self.fade * RATE)
            out[:, -end:] *= np.cos(np.linspace(0, np.pi / 2, end)) ** 2

        if self.contour:
            out *= db(np.interp(np.arange(n) / RATE, [self.at(min(b, self.bars - .001) * self.per_bar) for b, _ in self.contour], [v for _, v in self.contour]))

        # (What the limiter takes away is given back once.)
        first = core.limit(out * db(self.loudness - lufs(out)), db(self.ceiling))
        out = core.limit(first * db(self.loudness - lufs(first)), db(self.ceiling))

        return out


class Bus:
    def __init__(self, piece, name, level, room, wet, pan, width, hp, lp, eq, drive, echo, dry):
        self.piece = piece
        self.name = name
        self.level = level
        self.room = room
        self.wet = wet
        self.pan = pan
        self.width = width
        self.hp = hp
        self.lp = lp
        self.eq = eq
        self.drive = drive
        self.echo = echo
        self.dry = dry
        self.buffer = np.zeros((2, piece.n), dtype=np.float32)
        self.rng = rng_of(piece.name, name)
        self.rides = None
        self.sweeps = None
        self.count = 0
        self.used = False

    # --- Putting sounds in ---------------------------------------------------------------------------

    def add(self, seconds, x, gain=1.0, pan=0.0):
        """A sound (mono or stereo) from a moment on; on a loop it runs round the end."""
        n = self.piece.n
        x = np.asarray(x)

        if x.ndim == 1:
            angle = (np.clip(pan + self.pan, -1, 1) + 1) * np.pi / 4
            x = np.stack([x * (np.cos(angle) * 1.4142), x * (np.sin(angle) * 1.4142)])
        elif pan or self.pan:
            p = np.clip(pan + self.pan, -1, 1)
            x = np.stack([x[0] * min(1, 1 - p) + 0 * x[1], x[1] * min(1, 1 + p)])

        i = int(round(seconds * RATE))
        self.used = True

        if self.piece.loop:
            i %= n

            while x.shape[1]:
                m = min(n - i, x.shape[1])
                self.buffer[:, i:i + m] += x[:, :m] * gain
                x = x[:, m:]
                i = 0
        else:
            if i < 0:
                x = x[:, -i:]
                i = 0

            m = min(n - i, x.shape[1])

            if m > 0:
                self.buffer[:, i:i + m] += x[:, :m] * gain

        return self

    def play(self, instrument, text, bar=0, vel=0.7, oct=0, pan=0.0, arc=0.12, times=1, unit=1.0, late=0.0, strum=0.012, dyn=None, shift=0, ring=None, breathe=False,
             even=False):
        """A tune. ``vel`` 0..1; ``arc`` how much phrases swell; ``dyn`` [(bar from here, factor)]; ``unit`` stretches the lengths; ``shift`` in halftones."""
        piece = self.piece
        found, length = score.tune(text, piece.per_bar / unit if unit in (1.0, .5, .25, 2.0) else None, f"{piece.name}/{self.name}")
        voice = VOICES.get(instrument) if isinstance(instrument, str) else instrument
        events = []

        for turn in range(times):
            first = bar * piece.per_bar + turn * length * unit

            for start, long, pitches, marks in found:
                events.append((first + start * unit, long * unit, [p + 12 * oct + shift for p in pitches], marks))

        self._fits(bar, times * length * unit, "a tune")
        middle = np.mean([p for e in events for p in e[2]])
        notes = []

        for i, (start, long, pitches, marks) in enumerate(events):
            v = vel

            if not even:
                place = start % piece.per_bar
                v += 0.05 if place < 0.01 else 0.02 if abs(place - round(place)) < 0.01 else -0.03
                v += arc * (np.mean(pitches) - middle) / 9.0
                v += self.rng.normal(0, 0.025)

            if ">" in marks:
                v += 0.18

            if "(" in marks:
                v -= 0.22

            if dyn:
                v *= np.interp((start - bar * piece.per_bar) / piece.per_bar, [d[0] for d in dyn], [d[1] for d in dyn])

            v = float(np.clip(v, 0.05, 1.1))
            marks = marks.replace("s", ".").replace(">", "!")

            if voice is None:
                at = piece.at(start) + late + self.rng.normal(0, piece.human)

                for k, p in enumerate(sorted(pitches)):
                    self.count += 1
                    x = take(instrument, p, float(np.clip(v * (0.92 if k else 1.0), .05, 1)), ring, self.count)

                    if "." in marks:
                        n = min(len(x), int((piece.at(start + long * .5) - piece.at(start) + .05) * RATE))
                        x = x[:n] * core.edges(n, .0001, .05)

                    self.add(at + k * strum * self.rng.uniform(.6, 1.3), x, 1.0, pan)
            else:
                begin = piece.at(start) + late
                end = piece.at(start + long) + late

                if "'" in marks:
                    end -= min(0.25, (end - begin) * 0.3)

                notes.append((begin, end - begin, pitches, v, marks))

        if voice is not None:
            # Chords of a line instrument: one player for each note, from the top.
            most = max(len(n[2]) for n in notes)

            for part in range(most):
                own = [(a, b, sorted(p, reverse=True)[part], v * (1 if part == 0 else .85), m) for a, b, p, v, m in notes if len(p) > part]

                for phrase in self._cut(own):
                    self.count += 1
                    begin, x = line(phrase, voice, seed_of(piece.name, self.name, self.count))

                    if breathe:
                        air = instruments.inhale(.42, self.rng)
                        self.add(begin - .40, air, .55, pan)

                    self.add(begin, x, 1.0, pan)

        return self

    def _fits(self, bar, units, what):
        if bar + units / self.piece.per_bar > self.piece.bars + 0.01:
            raise ValueError(f"{self.piece.name}/{self.name}: {what} from bar {bar} for {units / self.piece.per_bar} bars, but the piece has {self.piece.bars}")

    @staticmethod
    def _cut(notes, longest=22.0):
        """Phrases, and very long ones in parts (nobody has an endless bow)."""
        out = []

        for phrase in phrases(notes):
            part = [phrase[0]]

            for note in phrase[1:]:
                if note[0] + note[1] - part[0][0] > longest:
                    out.append(part)
                    part = []

                part.append(note)

            out.append(part)

        return out

    def pad(self, instrument, setting, bar=0, vel=0.6, which=None, dyn=None, oct=0, tie=True, times=1, swells=0.0, pan=0.0):
        """The voices of a setting as long lines: a note both chords have is held."""
        piece = self.piece
        voice = VOICES[instrument] if isinstance(instrument, str) else instrument
        items = list(setting)
        length = max(i[0] + i[1] for i in items)
        count = len(items[0][2])
        self._fits(bar, times * length, "a pad")

        for v in (range(count) if which is None else which):
            notes = []

            for turn in range(times):
                for start, long, pitches, _ in items:
                    at = bar * piece.per_bar + turn * length + start
                    p = pitches[v] + 12 * oct
                    level = vel * (np.interp((at / piece.per_bar) - bar, [d[0] for d in dyn], [d[1] for d in dyn]) if dyn else 1.0)

                    if swells:
                        level *= 1 + swells * np.sin(np.pi * ((at / piece.per_bar) % 4) / 4)

                    if tie and notes and notes[-1][2] == p and abs(notes[-1][3] - level) < 0.08:
                        notes[-1] = (notes[-1][0], notes[-1][1] + long, p, notes[-1][3], "")
                    else:
                        notes.append((at, long, p, level, ""))

            notes = [(piece.at(a), piece.at(a + b) - piece.at(a), p, float(np.clip(l, .03, 1)), m) for a, b, p, l, m in notes]

            for phrase in self._cut(notes):
                self.count += 1
                begin, x = line(phrase, voice, seed_of(piece.name, self.name, self.count))
                self.add(begin, x, 1.0, pan)

        return self

    def arp(self, instrument, setting, pattern, step=1.0, bar=0, vel=0.6, times=1, oct=0, pan=0.0, spread=0.0, dyn=None, hold=1.0, ring=None, restart=True, late=0.0):
        """Broken chords: ``pattern`` of voice numbers (from below), ``.`` a rest, ``b`` the bass, ``^`` an octave up, ``+`` together, ``>`` ``(`` accents.

        Patterns may be a list: one for each bar in turn."""
        piece = self.piece
        items = list(setting)
        length = max(i[0] + i[1] for i in items)
        self._fits(bar, times * length, "broken chords")
        patterns = [p.split() for p in ([pattern] if isinstance(pattern, str) else pattern)]
        lines = []

        for turn in range(times):
            for start, long, pitches, bass in items:
                steps = int(round(long / step))
                first = int(round((start % piece.per_bar) / step)) if not restart else 0

                for k in range(steps):
                    at = start + turn * length + k * step
                    own = patterns[int(at // piece.per_bar) % len(patterns)]
                    where = int(round((at % piece.per_bar) / step)) if not restart else k
                    token = own[(where if not restart else k + first) % len(own)]

                    if token in (".", "_"):
                        continue

                    chord = sorted(pitches)
                    level = vel + (.16 if ">" in token else 0) - (.2 if "(" in token else 0) + self.rng.normal(0, .035)

                    if dyn:
                        level *= np.interp(at / piece.per_bar, [d[0] for d in dyn], [d[1] for d in dyn])

                    held = 1

                    while k + held < steps and own[(where + held if not restart else k + held) % len(own)] == "_":
                        held += 1

                    for one in token.replace(">", "").replace("(", "").split("+"):
                        up = 12 * one.count("^") - 12 * one.count(",")
                        one = one.replace("^", "").replace(",", "")

                        if one == "b":
                            p = 36 + (bass - 36) % 12
                        else:
                            i = int(one)
                            p = chord[i % len(chord)] + 12 * (i // len(chord))

                        lines.append((bar * piece.per_bar + at, held * step * hold, p + up + 12 * oct, float(np.clip(level, .05, 1)), i if one != "b" else 0))

        if isinstance(instrument, str) and instrument in STRUCK:
            for at, _, p, level, i in lines:
                self.count += 1
                x = take(instrument, p, level, ring, self.count)
                side = pan + spread * ((i % 4) / 1.5 - 1)
                self.add(piece.at(at) + late + self.rng.normal(0, piece.human), x, 1.0, side)
        else:
            voice = VOICES[instrument] if isinstance(instrument, str) else instrument

            for at, long, p, level, i in lines:
                self.count += 1
                begin, x = line([(piece.at(at) + late, piece.at(at + long) - piece.at(at), p, level, "")], voice, seed_of(piece.name, self.name, self.count % 97))
                self.add(begin, x, 1.0, pan + spread * ((i % 4) / 1.5 - 1))

        return self

    def bass(self, instrument, setting, rhythm="R", bar=0, vel=0.7, low=36, times=1, dyn=None, late=0.0):
        """A bass from the chords: ``R:3 5:1`` - root, fifth, octave (8), third, seventh (7), ``a``: a step towards the next root; lengths fill each chord."""
        piece = self.piece
        items = list(zip(setting.chords, setting.voices))
        length = max(c[0] + c[1] for c, _ in items)
        self._fits(bar, times * length, "a bass")
        tokens = [t.split(":") for t in rhythm.split()]
        text_notes = []

        for turn in range(times):
            for i, ((start, long, root, kind, bass), _) in enumerate(items):
                ground = low + (bass - low) % 12
                following = items[(i + 1) % len(items)][0][4]
                goal = low + (following - low) % 12
                tones = score.KINDS[kind]
                at = 0.0
                k = 0

                while at < long - 0.01:
                    what, size = tokens[k % len(tokens)][0], float(tokens[k % len(tokens)][1]) if len(tokens[k % len(tokens)]) > 1 else long
                    size = min(size, long - at)
                    marks = "".join(m for m in what if m in ">s(~-")
                    what = "".join(m for m in what if m not in ">s(~-")

                    if what != "r":
                        fifth = next((t for t in tones if t in (6, 7, 8)), 7)
                        third = next((t for t in tones if t in (3, 4)), 7)
                        p = {"R": ground, "5": ground + fifth if ground + fifth < low + 14 else ground + fifth - 12, "8": ground + 12, "3": ground + third,
                             "7": ground + (10 if 11 not in tones else 11), "2": ground + 2}.get(what)

                        if what == "a":
                            p = goal - 2 if goal > ground else goal + 2 if goal < ground else ground - 1

                        text_notes.append((bar * piece.per_bar + turn * length + start + at, size, p, marks))

                    at += size
                    k += 1

        voice = VOICES.get(instrument) if isinstance(instrument, str) else instrument
        notes = []

        for at, long, p, marks in text_notes:
            v = vel + (.15 if ">" in marks else 0) - (.2 if "(" in marks else 0) + self.rng.normal(0, .03)

            if dyn:
                v *= np.interp(at / piece.per_bar - bar, [d[0] for d in dyn], [d[1] for d in dyn])

            v = float(np.clip(v, .05, 1))

            if voice is None:
                self.count += 1
                x = take(instrument, p, v, None, self.count)
                n = min(len(x), int((piece.at(at + long) - piece.at(at)) * (0.5 if "s" in marks else 1.0) * RATE) + int(.12 * RATE))
                self.add(piece.at(at) + late + self.rng.normal(0, piece.human), x[:n] * core.edges(n, .0001, .11))
            else:
                notes.append((piece.at(at) + late, piece.at(at + long) - piece.at(at), p, v, marks.replace("s", ".").replace(">", "!")))

        for phrase in self._cut(notes) if notes else ():
            self.count += 1
            begin, x = line(phrase, voice, seed_of(piece.name, self.name, self.count))
            self.add(begin, x)

        return self

    def beat(self, what, pattern, bar=0, bars=None, step=0.5, vel=0.8, pan=0.0, spread=0.0, dyn=None, late=0.0, human=None, ring=None):
        """A rhythm: ``X`` strong, ``x`` normal, ``o`` soft, ``.`` nothing, ``f`` a flam, ``r`` a small roll; ``what`` as ``taiko@38``. A list: a pattern for each bar in turn."""
        piece = self.piece
        kind, midi = HIT.match(what).groups()
        midi = int(midi) if midi else 60
        patterns = [p.replace(" ", "") for p in ([pattern] if isinstance(pattern, str) else pattern)]
        steps = int(round(piece.per_bar / step))
        bars = bars if bars is not None else piece.bars - bar
        human = piece.human if human is None else human

        for b in range(bars):
            own = patterns[b % len(patterns)]

            for k in range(steps):
                sign = own[k % len(own)] if len(own) <= steps else own[(b * steps + k) % len(own)]

                if sign == ".":
                    continue

                level = {"X": 1.0, "x": .74, "o": .46, "f": .85, "r": .62}[sign] * vel * self.rng.uniform(.92, 1.06)

                if dyn:
                    level *= np.interp(b + k / steps, [d[0] for d in dyn], [d[1] for d in dyn])

                if level < 0.03:
                    continue

                at = piece.at((bar + b) * piece.per_bar + k * step) + late + self.rng.normal(0, human)
                hits = [(0.0, 1.0)]

                if sign == "f":
                    hits = [(-.032, .4), (0.0, 1.0)]
                elif sign == "r":
                    gap = step * piece.unit / 4
                    hits = [(i * gap, .55 + .15 * i) for i in range(4)]

                for off, share in hits:
                    self.count += 1
                    x = take(kind, midi, float(np.clip(level * share, .05, 1)), ring, int(self.rng.integers(0, 4)))
                    self.add(at + off, x, 1.0, pan + spread * self.rng.uniform(-1, 1))

        return self

    def hit(self, kind, bar, unit=0.0, midi=60, vel=0.8, pan=0.0, seconds=None):
        """One sound at a moment. A ``swell`` ends there."""
        self.count += 1
        at = self.piece.at(bar * self.piece.per_bar + unit)

        if kind == "swell":
            at -= seconds or 2.5

        return self.add(at, take(kind, midi, vel, seconds, self.count), 1.0, pan)

    def texture(self, make, bar=0, bars=None, gain=1.0):
        """A long texture: ``make(seconds, rng)`` over some bars."""
        bars = bars if bars is not None else self.piece.bars - bar
        begin = self.piece.at(bar * self.piece.per_bar)
        return self.add(begin, make(self.piece.at((bar + bars) * self.piece.per_bar) - begin, self.rng), gain)

    # --- Moving the faders --------------------------------------------------------------------------------

    def ride(self, *points):
        """The level over the piece: (bar, dB)... On a loop the last leads back to the first."""
        self.rides = points
        return self

    def sweep(self, *points):
        """A low-pass filter that moves: (bar, Hz)..."""
        self.sweeps = points
        return self

    def _curve(self, points, seconds):
        x = [self.piece.at(min(b, self.piece.bars) * self.piece.per_bar) if b < self.piece.bars else self.piece.seconds[-1] for b, _ in points]
        y = [v for _, v in points]
        return np.interp(seconds, x, y, period=self.piece.n / RATE) if self.piece.loop else np.interp(seconds, x, y)

    def made(self):
        """The bus as it goes to the mix."""
        if not self.used:
            return None

        x = self.buffer.astype(np.float64)
        curves = list(self.eq)

        if self.hp:
            curves.append(high(self.hp, 2))

        if self.lp:
            curves.append(low(self.lp, 2))

        if curves:
            x = shape(x, chain(*curves))

        if self.sweeps:
            points = [(b, np.log(v)) for b, v in self.sweeps]
            x = moving(x, lambda t, f: 1 / np.sqrt(1 + (f / np.exp(self._curve(points, t))) ** 4))

        if self.drive:
            x *= db(-14 - lufs(x))
            x = saturate(x, self.drive)

        if self.rides:
            x *= db(self._curve(self.rides, np.arange(self.piece.n) / RATE))

        x *= db(-20.0 + self.level - lufs(x))
        # Picks and sticks stand out by at most so much; what is over it is rounded off.
        top = db(-20.0 + self.level + self.crest)
        over = np.abs(x) > top * 0.6
        x[over] = np.sign(x[over]) * top * (0.6 + 0.4 * np.tanh((np.abs(x[over]) / top - 0.6) / 0.4))

        if self.echo:
            x = self._echoes(x, *self.echo)

        if self.width != 1.0:
            middle, side = (x[0] + x[1]) / 2, (x[0] - x[1]) / 2 * self.width
            x = np.stack([middle + side, middle - side])

        return x

    def _echoes(self, x, units, again, amount):
        """Echoes from side to side, darker each time, in the time of the piece."""
        n = x.shape[1]
        f = np.fft.rfftfreq(n, 1 / RATE)
        bins = np.fft.rfft(x)
        delay = units * self.piece.unit
        out = bins.copy()
        damp = low(3200, 1)(f) * high(180, 1)(f)

        for k in range(1, 9):
            turn = np.exp(-2j * np.pi * f * delay * k) * damp ** k * amount * again ** (k - 1)
            out += (bins[::-1] if k % 2 else bins) * turn

        return np.fft.irfft(out, n)
