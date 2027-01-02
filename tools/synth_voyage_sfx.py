#!/usr/bin/env python3
"""Phase 34: the sounds of the second chapter (all synthesised, no samples), and their entries in sounds.json.

    python3 tools/synth_voyage_sfx.py [name...] [--look folder] [--out folder] [--json] [--list]

Names are exact (``bell``) or with ``*`` (``jaw_*``); none: all sounds. ``--json`` only writes the entries of the
music and the sounds into sounds.json. Each sound has its own random stream (from its name), so adding one
never changes another. All are mono (heard from a place); loops run round their end without a seam.
"""

import fnmatch
import json
import os
import sys

os.environ.setdefault("OPENBLAS_NUM_THREADS", "1")
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import numpy as np  # noqa: E402

from voyage_audio import look  # noqa: E402
from voyage_audio.core import (RATE, bell, chain, convolve, db, edges, good_size, high, hz, low, lufs, modal, moving, noise, rng_of, room, saturate, shape,  # noqa: E402
                               slow_noise, write_loop, write_ogg)
from voyage_audio.instruments import STRUCK, VOICES, inhale, line, take  # noqa: E402
from voyage_audio.score import tune  # noqa: E402
from voyage_audio.themes import LULLABY, LULLABY_1, WRONG  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SOUNDS = os.path.join(ROOT, "src/client/resources/assets/sabercraft/sounds")
OUT = os.path.join(SOUNDS, "voyage")
ALL = {}


def sound(name, peak=0.6, takes=1, loop=0.0, loud=None, range_=16, subtitle=False, quality=None, wide=False, rate=RATE):
    """Registers a sound. ``loop``: its length in seconds; ``loud``: a loop's (or a long sound's) loudness in LUFS instead of a peak;
    ``wide``: all around (two rolls of the dice, left and right; the game cannot put such a one at a place);
    ``rate``: what the file is written with (long beds without highs need only half of it)."""

    def keep(make):
        ALL[name] = dict(make=make, peak=peak, takes=takes, loop=loop, loud=loud, range=range_, subtitle=subtitle, quality=quality if quality is not None else 1 if wide else 2 if loop else 4,
                         wide=wide, rate=rate)
        return make

    return keep


# --- Small tools ------------------------------------------------------------------------------------------

def axis(seconds):
    return np.arange(int(round(seconds * RATE))) / RATE


def hiss(seconds, a, b, rng, slope=0.0, loop=False):
    """Band noise, RMS 1."""
    n = int(round(seconds * RATE))
    return noise(n if loop else good_size(max(n, 4096)), a, b, rng, slope)[:n]


def fall(t, seconds, start=0.0):
    return np.where(t >= start, np.exp(-np.maximum(0, t - start) / seconds), 0.0)


def rise(t, seconds):
    x = np.clip(t / seconds, 0, 1)
    return x * x * (3 - 2 * x)


def arch(t, seconds, peak=0.35, sharp=1.0):
    """Up to the peak and down again over the length."""
    x = np.clip(t / seconds, 0, 1)
    return np.where(x < peak, np.sin(np.pi / 2 * x / peak), np.cos(np.pi / 2 * (x - peak) / (1 - peak))) ** (2 * sharp)


def turn(freq, n=None):
    """The phase (in periods) of a frequency over time."""
    return np.cumsum(np.broadcast_to(freq, (n,)) if n else freq) / RATE


def sine(freq, n=None):
    return np.sin(2 * np.pi * turn(freq, n))


def curve(t, points):
    """A smooth line through (second, value) points."""
    x = np.interp(t, [a for a, _ in points], [b for _, b in points])
    width = max(3, int(0.02 * RATE))
    kernel = np.hanning(width)
    padded = np.concatenate([np.full(width, x[0]), x, np.full(width, x[-1])])
    size = good_size(len(padded) + width)
    out = np.fft.irfft(np.fft.rfft(padded, size) * np.fft.rfft(kernel / kernel.sum(), size), size)
    return out[width + width // 2:][:len(x)]


def around(loop, start, event):
    """Adds an event to a loop; what runs over the end comes in at the beginning."""
    i = int(start * RATE) % len(loop)

    while len(event):
        m = min(len(loop) - i, len(event))
        loop[i:i + m] += event[:m]
        event = event[m:]
        i = 0


def put(out, start, event, gain=1.0):
    i = int(start * RATE)
    m = min(len(out) - i, len(event))

    if m > 0:
        out[i:i + m] += event[:m] * gain


def swing(seconds, times, phase=0.0):
    """A slow wave that fits a loop, 0..1."""
    return 0.5 + 0.5 * np.sin(2 * np.pi * (times * axis(seconds) / seconds + phase))


def drift(seconds, count, rng):
    """A slow random line round 0 (about -1..1) that ends where it begins."""
    n = int(round(seconds * RATE))
    bins = np.zeros(n // 2 + 1, dtype=complex)
    k = np.arange(1, count + 1)
    bins[1:count + 1] = (rng.normal(size=count) + 1j * rng.normal(size=count)) / k ** 0.5
    x = np.fft.irfft(bins, n)
    return x / (np.abs(x).max() + 1e-12)


def throat(pitch, forms, rng, rasp=0.0, air=0.1, tilt=1.0, seed=0):
    """A voice of any size: a source at a pitch (Hz over time) through resonances ``[(Hz over time or fixed, width, level)]``."""
    n = len(pitch)
    wobble = 1 + rasp * 0.02 * slow_noise(n, 45, rng) + rasp * 0.012 * slow_noise(n, 90, rng)
    phase = turn(pitch * wobble)
    top = max(3, int(9000 / max(30.0, float(np.median(pitch)))))
    k = np.arange(1, min(top, 90) + 1)
    x = np.zeros(n)

    for i in k:
        x += np.sin(2 * np.pi * i * phase + rng.uniform(0, 6.28) * 0.6) * i ** -tilt * (i * pitch < RATE * .45)

    if rasp:
        x *= 1 + rasp * 0.5 * np.clip(slow_noise(n, 55, rng), -1.5, 1.5)
        # A second fold that swings at half the pitch.
        x *= 1 + rasp * 0.35 * np.sin(np.pi * phase)

    breath = noise(good_size(max(n, 4096)), 200, 9000, rng, -3)[:n]
    x = x / (np.sqrt(np.mean(x ** 2)) + 1e-9) + air * breath
    step = 512
    grid = [np.interp(np.arange(0, n + step * 6, step), np.arange(n), np.broadcast_to(f, (n,))) for f, _, _ in forms]

    def gains(at, f):
        row = np.clip(at[:, 0] * RATE / step, 0, len(grid[0]) - 1).astype(int)
        g = np.full((len(at), f.shape[1]), 0.02)

        for (_, width, level), centres in zip(forms, grid):
            c = centres[row][:, None]
            g = g + level / np.sqrt(1 + ((f - c) / (width / 2)) ** 2 * (1 + 0.25 * ((f - c) / width) ** 2))

        return g

    return moving(np.concatenate([x, np.zeros(max(0, 4096 - n))]), gains, 1024)[:n]


def hall(x, name="hall", wet=0.3, tail=1.0):
    """A little of a room (the game has none), mono."""
    n = len(x) + int(tail * RATE)
    y = np.zeros(good_size(n))
    # (What is still sounding at its end runs out instead of stopping.)
    y[:len(x)] = x * edges(len(x), .0003, min(.5, len(x) / RATE * .15))
    wet_ = convolve(np.stack([y, y]), room(name), False).mean(axis=0)[:n]
    y = y[:n] + wet * wet_
    return y * np.concatenate([np.ones(n - int(.3 * tail * RATE)), np.linspace(1, 0, int(.3 * tail * RATE)) ** 1.5])


def hall_loop(x, name="hall", wet=0.3):
    return x + wet * convolve(np.stack([x, x]), room(name), True).mean(axis=0)


def sing(instrument, text, unit, seed, vel=0.6, oct=0, breathe=False, tail=0.5):
    """A tune by one instrument, mono, dry."""
    notes, length = tune(text)
    out = np.zeros(int((length * unit + tail + 0.6) * RATE))
    rng = rng_of("sing", seed)

    if instrument in STRUCK:
        for i, (start, _, pitches, _) in enumerate(notes):
            for p in pitches:
                put(out, 0.5 + start * unit, take(instrument, p + 12 * oct, vel, None, i))

        return out

    events = []

    for start, long, pitches, marks in notes:
        end = (start + long) * unit - (min(.25, long * unit * .3) if "'" in marks else 0)
        events.append((0.5 + start * unit + rng.normal(0, .012), end - start * unit, pitches[0] + 12 * oct, vel + rng.normal(0, .04) + .012 * (pitches[0] - 67), marks))

    from voyage_audio.instruments import phrases

    for i, phrase in enumerate(phrases(events)):
        begin, x = line(phrase, VOICES[instrument] if isinstance(instrument, str) else instrument, seed * 100 + i)

        if breathe:
            put(out, max(0, begin - .4), inhale(.42, rng), .5)

        put(out, max(0, begin), x.mean(axis=0) * 1.4)

    return out


def thump(seconds, pitch, rng, drop=0.6, length=0.12, dirt=0.3, band=(100, 1500)):
    """A dull blow."""
    t = axis(seconds)
    x = sine(pitch * (1 + drop * np.exp(-t / 0.03))) * np.exp(-t / length)
    return x + hiss(seconds, *band, rng, -3) * np.exp(-t / (length * 0.35)) * dirt


def metal(seconds, base, rng, count=30, spread=12.0, ring=0.5, dull=0.12, crooked=1.0):
    """Struck sheet or iron."""
    r = np.sort(np.concatenate([[1.0], 1 + spread * rng.beta(1.1, 2.2, count - 1) * crooked]))
    return _one(modal(base * r, r ** -.4 * rng.uniform(.4, 1, count), ring / (1 + dull * r) * rng.uniform(.5, 1.3, count), seconds, rng.uniform(0, 6.28, count), .0004))


def _one(x):
    return x / (np.abs(x).max() + 1e-12)


def grains(seconds, count, rng, a, b, length=0.004, shape_=None, loop=False):
    """Many tiny clicks (sand, salt, splinters, sparks)."""
    n = int(round(seconds * RATE))
    out = np.zeros(n)

    for _ in range(int(count)):
        at = rng.random() if shape_ is None else shape_(rng)
        f = rng.uniform(a, b)
        size = length * rng.uniform(.4, 1.8)
        m = max(32, int(size * 5 * RATE))
        t = np.arange(m) / RATE
        event = np.sin(2 * np.pi * f * t + rng.uniform(0, 6.28)) * np.exp(-t / size) * rng.uniform(.15, 1) ** 2

        if loop:
            around(out, at * seconds, event)
        else:
            put(out, at * seconds, event)

    return out


# --- Bells and the song --------------------------------------------------------------------------------------

def tide_bell(midi, seconds, vel, rng, room_="wide", wet=.35, crack=0.0):
    x = take("tide_bell", midi, vel, seconds, int(rng.integers(0, 4)))
    n = len(x)

    if crack:
        x = x + crack * _one(modal(hz(midi) * np.array([1.037, 2.11, 3.37, 4.9]), [1, .7, .5, .3], [.8, .5, .3, .2], n / RATE + .001, 0)[:n])

    return hall(x * edges(n, .0005, seconds * .45), room_, wet, 1.5)


@sound("bell", .7, 2, range_=128, subtitle=True)
def bell_(rng, i):
    return tide_bell(57 + 5 * i, 7.0, .85, rng)


@sound("bell_low", .75, range_=160, subtitle=True)
def bell_low(rng, i):
    return tide_bell(43, 9.0, .9, rng)


@sound("bell_extra", .6, range_=128, subtitle=True)
def bell_extra(rng, i):
    # The stroke that is one too many: softer, an old crack in it, and very long.
    return tide_bell(50, 9.0, .5, rng, "cathedral", .5, .10)


@sound("tone_near", .3, range_=12)
def tone_near(rng, i):
    """A tracker's tone that turns out to be a tune."""
    x = np.zeros(int(6.2 * RATE))

    for start, long, pitches, _ in tune(LULLABY_1.replace("|", "") + " F4:1 G4 A4:2")[0]:
        t = axis(long * .62 + .25)
        f = float(hz(pitches[0] + 12))
        note = (np.sin(2 * np.pi * f * t + .8 * np.sin(2 * np.pi * f * 2 * t) * np.exp(-t / .3)) + .2 * np.sin(2 * np.pi * f * 3 * t) * np.exp(-t / .15)) * rise(t, .012)
        put(x, start * .62, note * edges(len(t), .008, .2) * (1 + .1 * np.sin(2 * np.pi * 6 * t)))

    return hall(x + .012 * hiss(6.2, 1500, 7000, rng), "metal", .22, .8)


@sound("tone_far", .32, range_=12)
def tone_far(rng, i):
    """The same tune from somebody else: lower, wrong in one place, half lost in the noise."""
    x = np.zeros(int(6.6 * RATE))

    for start, long, pitches, _ in tune("A4:1 D5 C5:.5 Ab4 G4:1 F4:1 Gb4 Ab4:2")[0]:
        t = axis(long * .66 + .3)
        f = float(hz(pitches[0])) * (1 + .004 * np.sin(2 * np.pi * 3.1 * t))
        put(x, start * .66, (sine(f) + .35 * sine(f * 2.006) + .15 * sine(f * 3.01)) * edges(len(t), .05, .25))

    lost = np.clip(.75 + .5 * slow_noise(len(x), 5, rng), .1, 1.2)
    static = hiss(6.6, 700, 5200, rng) * np.clip(.5 - .45 * slow_noise(len(x), 4, rng), 0, 1.5) * .07
    return hall(saturate(shape(x, chain(high(300), low(2600))) * lost + static, .4), "metal", .35, 1.0)


@sound("dream_fog", loud=-27, range_=16)
def dream_fog(rng, i):
    """The dream's air: fog, water that is not there, a lamp that creaks."""
    s = 18.0
    t = axis(s)
    x = hiss(s, 90, 800, rng, -4) * (.5 + .3 * slow_noise(len(t), .35, rng)) * .5
    surf = np.clip(np.sin(2 * np.pi * t / 6.5 - .8), 0, 1) ** 2
    x += hiss(s, 400, 3500, rng, -4) * surf * .22
    x += sine(73.4 * (1 + .002 * slow_noise(len(t), .5, rng))) * .3 + sine(110.0 * (1 + .002 * slow_noise(len(t), .5, rng))) * .2 * swing(s, 2)
    put(x, 4.0, take("tide_bell", 45, .4, 8.0, 1), .5)

    for at in (7.6, 13.2):
        put(x, at, creak(rng, 1.1, 380), .12)

    return hall(x * edges(len(t), 2.5, 4.0), "wide", .5, 1.5)


@sound("lullaby_hum", .32, range_=16)
def lullaby_hum(rng, i):
    return hall(sing("child", LULLABY, 60 / 67, 7, .58, breathe=True), "hall", .3, 1.4)


@sound("whistle", .3, 3, range_=48)
def whistle(rng, i):
    """A child that whistles through a gap in its teeth, to be brave: a little tune that goes nowhere."""
    text = ("E5:.5 G5 A5:1 G5:.5 E5 G5:1.5", "A5:.5 G5 E5:1 D5:.5 E5:1.5", "E5:.5 E5 G5:1 E5:.5 A5:2")[i]
    notes, length = tune(text)
    unit = (.34, .37, .33)[i]
    t = axis(length * unit + .35)
    points = [(0, 0)]
    level = np.zeros(len(t))

    for start, long, pitches, _ in notes:
        f = float(hz(pitches[0] + 12)) * (1 + rng.normal(0, .012))
        points += [(start * unit + .04, f * .97), (start * unit + .09, f), ((start + long) * unit - .02, f * 1.004)]
        put(level, start * unit + .02, edges(int((long * unit - .03) * RATE), .03, .05))

    points[0] = (0, points[1][1])
    f = curve(t, points) * (1 + .012 * slow_noise(len(t), 9, rng))
    level *= 1 + .3 * slow_noise(len(t), 12, rng)
    air_ = hiss(len(t) / RATE, 1800, 7000, rng, -2)
    x = level * (sine(f) + .06 * sine(2 * f)) + (level > .02) * .05 * air_ + level * .07 * air_
    return hall(x, "deep", .5, 1.6)


@sound("string_snap", .6, range_=24)
def string_snap(rng, i):
    """A lute's string goes: the crack, the coil that whips, the others that hum on."""
    x = np.zeros(int(3.2 * RATE))
    t = axis(.5)
    put(x, .01, hiss(.03, 1500, 12000, rng) * np.exp(-axis(.03) / .004), .9)
    put(x, .012, sine(curve(t, [(0, 620), (.05, 330), (.18, 190), (.5, 120)])) * np.exp(-t / .07) * (1 + .6 * np.sign(np.sin(2 * np.pi * 47 * t))), .5)
    put(x, .03, take("tick", 58, .9, None, i), .5)

    for k, midi in enumerate((45, 50, 57, 62)):
        put(x, .02 + .006 * k, take("oud", midi, .45, None, k), .34 - .05 * k)

    # The loose end taps the wood.
    for k, at in enumerate((.16, .25, .31, .35)):
        put(x, at, take("tick", 66 + k, .4, None, k), .16 - .03 * k)

    return hall(x, "room", .3, .8)


@sound("chair_scrape", .5, 2, range_=24)
def chair_scrape(rng, i):
    """A wooden chair pushed back over planks, in a room that has gone quiet."""
    s = (.8, .62)[i]
    x = np.zeros(int((s + .5) * RATE))
    t = axis(s)
    grain = np.clip(1 + .8 * slow_noise(len(t), 38, rng), 0, 2.4) * arch(t, s, .4, .5)
    put(x, 0, creak(rng, s, (210, 260)[i], 3200) * arch(t, s, .4, .4), .7)
    put(x, 0, hiss(s, 180, 2600, rng, -4) * grain, .32)
    put(x, s + .03, thump(.3, 120, rng, .2, .05, .5, (150, 1800)), .55)
    put(x, s + .11, take("block", 45, .35, None, i), .22)
    return hall(x, "room", .35, .5)


@sound("hum_wrong", .32, range_=32)
def hum_wrong(rng, i):
    """The same song from a grown man, low, slow and wrong in one place."""
    return hall(sing("man", WRONG, 60 / 54, 11, .42, oct=-2, breathe=True), "deep", .5, 2.6)


@sound("tea_pour", .4, range_=12)
def tea_pour(rng, i):
    """Something hot is poured into a cup until it is full."""
    s = 2.6
    t = axis(s)
    fill = curve(t, [(0, 520), (.4, 620), (s * .8, 1250), (s, 1300)])
    level = edges(len(t), .12, .35)
    stream = hiss(s, 900, 7000, rng, -3) * .12 * level
    x = stream.copy()

    for at in np.sort(rng.uniform(.1, s - .4, 90)):
        # Every bubble rings at the height the cup has by then.
        f = float(np.interp(at, t, fill)) * rng.uniform(.7, 1.6)
        d = axis(.06)
        put(x, at, sine(f * (1 + .25 * d / .06)) * np.exp(-d / .012), rng.uniform(.08, .3))

    return hall(x, "room", .2, .3)


@sound("cup_down", .4, 3, range_=12)
def cup_down(rng, i):
    """A cup set down on a wooden table."""
    x = np.zeros(int(.7 * RATE))
    put(x, .005, take("cup", (74, 72, 77)[i], .5, None, i), .5)
    put(x, .0, thump(.2, 170, rng, .15, .03, .4, (200, 2500)), .5)
    put(x, (.06, .05, .08)[i], take("cup", (75, 73, 78)[i], .3, None, i), .2)
    return hall(x, "room", .2, .2)


@sound("musicbox", .5, range_=20, subtitle=True)
def musicbox(rng, i):
    return hall(sing("musicbox", LULLABY, 60 / 74, 3, .7, oct=1, tail=2.5) + .01 * hiss(60 / 74 * 16 + 3.1, 2000, 8000, rng), "room", .35, .5)


def whistled(rng, notes, air=.16, wobble=.004):
    """Lips, not an instrument: a sine with breath round it. ``notes``: ``[(from second, to second, Hz, how much of it comes out)]``."""
    s = notes[-1][1] + .25
    t = axis(s)
    x = np.zeros(len(t))
    points = []

    for a, b, hz_, _ in notes:
        points += [(a, hz_ * .97), (a + .05, hz_), (b, hz_ * .995)]

    pitch = curve(t, points) * (1 + wobble * slow_noise(len(t), 6, rng))
    level = np.zeros(len(t))

    for a, b, _, much in notes:
        level += much * np.clip((t - a) / .035, 0, 1) * np.clip((b - t) / .07, 0, 1) * (t >= a) * (t <= b)

    x += sine(pitch) * level + .06 * sine(pitch * 2) * level
    breath = np.zeros(len(t))

    for a, b, _, _ in notes:
        breath += np.clip((t - a + .04) / .04, 0, 1) * np.clip((b + .05 - t) / .1, 0, 1) * (t >= a - .04) * (t <= b + .05)

    return x + hiss(s, 1500, 7000, rng, -2) * breath * air


@sound("whistle_song", .3, range_=24, subtitle=True)
def whistle_song(rng, i):
    """Two notes; somebody is called."""
    return hall(whistled(rng, [(.03, .30, 1760, .85), (.33, .86, 2349, 1)]), "room", .3, .7)


@sound("whistle_try", .26, range_=16)
def whistle_try(rng, i):
    """Mostly air, and at the end nearly a note."""
    return hall(whistled(rng, [(.03, .32, 1650, .05), (.42, .80, 2050, .22)], .42, .03), "room", .2, .4)


@sound("musicbox_stuck", .45, range_=20, subtitle=True)
def musicbox_stuck(rng, i):
    """Three notes, and a tooth that is not there."""
    x = sing("musicbox", "A4:1 D5 C5:.5 |", 60 / 74, 3, .7, oct=1, tail=1.6)
    put(x, 60 / 74 * 2.62, hiss(.02, 1200, 5000, rng) * np.linspace(1, 0, int(round(.02 * RATE))), .5)
    return hall(x + .008 * hiss(len(x) / RATE, 2000, 8000, rng)[:len(x)], "room", .3, .5)


# --- Light -------------------------------------------------------------------------------------------------------

@sound("lamp_on", .55, range_=20, subtitle=True)
def lamp_on(rng, i):
    t = axis(1.9)
    x = np.zeros(len(t))
    put(x, 0, take("clank", 74, .5, None, 1), .35)
    whoosh = hiss(1.9, 120, 2600, rng, -4) * (rise(t - .16, .07) * np.exp(-np.maximum(0, t - .25) / .22)) * 1.1
    flame = hiss(1.9, 90, 900, rng, -4) * rise(t - .25, .3) * .3 * (1 + .4 * slow_noise(len(t), 14, rng))
    x += whoosh + flame
    put(x, .2, take("cup", 86, .5, 1.4, 2), .16)
    return hall(x * edges(len(t), .001, .7), "room", .2, .4)


@sound("lamp_out", .45, 2, range_=16)
def lamp_out(rng, i):
    t = axis(1.1)
    x = hiss(1.1, 250, 4200, rng, -4) * (rise(t, .02) * np.exp(-t / .11))
    x += hiss(1.1, 80, 600, rng, -3) * np.exp(-t / .2) * .5
    x += hiss(1.1, 2500, 8000, rng) * fall(t, .25, .12) * .08
    return x * edges(len(t), .002, .3)


@sound("lamp_low", .35, 2, range_=12)
def lamp_low(rng, i):
    """A flame that gutters."""
    t = axis(1.7)
    beat = np.clip(slow_noise(len(t), 11, rng), 0, 2) ** 1.5
    return (hiss(1.7, 100, 1500, rng, -4) * beat + hiss(1.7, 1800, 7000, rng) * beat ** 2 * .1) * edges(len(t), .1, .5)


# --- Fog, wind, water, animals of the air ---------------------------------------------------------------------------

@sound("fog_rise", loud=-22, range_=64, subtitle=True)
def fog_rise(rng, i):
    s = 9.0
    t = axis(s)
    up = arch(t, s, .6)
    x = moving(hiss(s, 60, 2500, rng, -4), lambda a, f: 1 / (1 + (f / (200 + 900 * np.clip(a / s, 0, 1) ** 1.5)) ** 4)) * up
    deep = throat(curve(t, [(0, 48), (4, 62), (9, 55)]), [(180, 90, 1), (420, 120, .5), (900, 250, .15)], rng, .1, .3) * up ** 1.5
    return hall(x + .5 * deep, "deep", .5, 2.0)


@sound("fog_wind", loop=14.0, loud=-27, range_=32, wide=True)
def fog_wind(rng, i):
    s = 14.0
    x = hiss(s, 70, 700, rng, -4, True) * (.7 + .3 * drift(s, 5, rng))
    hum_ = hiss(s, 190, 235, rng, 0, True) * np.clip(drift(s, 6, rng), 0, 1) * .5 + hiss(s, 280, 340, rng, 0, True) * np.clip(drift(s, 6, rng), 0, 1) * .3
    return hall_loop(x + hum_, "deep", .4)


def _wind(rng, s, a, b, whistle, gust, count):
    x = hiss(s, a, b * .4, rng, -4, True) * (.65 + gust * drift(s, count, rng))
    bright = np.clip(.4 + gust * 1.3 * drift(s, count, rng), 0, 2)
    x = x + hiss(s, b * .3, b, rng, -3, True) * bright ** 2 * .35

    for f, level in whistle:
        x = x + hiss(s, f * .96, f * 1.05, rng, 0, True) * np.clip(drift(s, count + 3, rng), 0, 1) ** 1.5 * level

    return x


@sound("wind_high", loop=18.0, loud=-25, range_=32, wide=True)
def wind_high(rng, i):
    return _wind(rng, 18.0, 140, 5200, ((620, .22), (870, .16), (1240, .08)), .5, 9)


@sound("wind_plain", loop=18.0, loud=-26, range_=32, wide=True)
def wind_plain(rng, i):
    x = _wind(rng, 18.0, 110, 3600, ((410, .12),), .4, 6)
    # Dry salt that runs over the ground.
    return x + hiss(18.0, 3500, 9000, rng, 0, True) * np.clip(drift(18.0, 11, rng), 0, 1) ** 2 * .10


@sound("wind_canyon", loop=18.0, loud=-26, range_=32, wide=True)
def wind_canyon(rng, i):
    return hall_loop(_wind(rng, 18.0, 70, 1500, ((165, .5), (247, .35), (330, .2)), .45, 5), "deep", .5)


@sound("sea_memory", loop=20.0, loud=-25, range_=32, wide=True)
def sea_memory(rng, i):
    """Surf, as somebody remembers it: soft at the edges, no gulls."""
    s = 20.0
    x = hiss(s, 60, 500, rng, -3, True) * .35
    t = axis(s)

    for k, (at, size) in enumerate(((0.5, 1.0), (7.1, .8), (13.4, .95))):
        n = int(8.5 * RATE)
        u = np.arange(n) / RATE
        up = np.where(u < 3.2, (u / 3.2) ** 2.2, np.exp(-(u - 3.2) / 1.5))
        wave_ = noise(good_size(n), 150, 7000, rng, -4)[:n]
        wave_ = moving(wave_, lambda a, f: 1 / (1 + (f / (400 + 4200 * np.where(a < 3.2, (np.clip(a, 0, 9) / 3.2) ** 3, np.exp(-(a - 3.2) / .9)))) ** 3))
        around(x, at, wave_ * up * size * 1.6 * edges(n, .5, 1.0))

    return hall_loop(x, "wide", .35)


@sound("gull", .34, 4, range_=40, subtitle=True)
def gull(rng, i):
    """Dockgulls: two short barks and a cry that breaks."""
    calls = ((.16, .2, .55), (.5, .3), (.14, .14, .14, .3), (.65,))[i]
    x = np.zeros(int(2.4 * RATE))
    at = 0.02

    for k, long in enumerate(calls):
        t = axis(long)
        base = 1250 * rng.uniform(.92, 1.1) * (1.0 if long > .25 else 1.12)
        pitch = curve(t, [(0, base * .75), (long * .2, base * 1.18), (long * .55, base), (long, base * .7)])
        call = throat(pitch, [(1900, 500, 1), (3100, 600, .7), (4800, 900, .3)], rng, .5, .12, .7) * arch(t, long, .25, .5)
        put(x, at, call)
        at += long + rng.uniform(.05, .11)

    return hall(x, "plaza", .3, .6)


@sound("gull_far", .15, 3, range_=96, subtitle=True)
def gull_far(rng, i):
    """The same birds a long way off: thin, a few of them, the air has taken the edges."""
    x = np.zeros(int(3.4 * RATE))

    for start, long, high_, loud in (((.05, .5, 1.0, 1), (.8, .34, .93, .6), (1.7, .42, 1.08, .45)), ((.05, .3, 1.05, .7), (.5, .62, .95, 1)), ((.05, .4, .9, .8), (1.3, .55, 1.0, 1), (2.2, .26, 1.1, .4)))[i]:
        t = axis(long)
        base = 1180 * high_ * rng.uniform(.95, 1.05)
        pitch = curve(t, [(0, base * .8), (long * .25, base * 1.12), (long * .6, base), (long, base * .75)])
        put(x, start, throat(pitch, [(1700, 600, 1), (2700, 700, .4)], rng, .3, .05, 1.1) * arch(t, long, .35, .7), loud)

    return hall(shape(x, chain(high(600), low(2600))), "wide", .9, 1.8)


@sound("bird_chirr", .15, 4, range_=32, subtitle=True)
def bird_chirr(rng, i):
    """Something small under a roof: a dry little run, down or up."""
    count, step, start, end = ((7, .062, 4300, 3300), (5, .085, 3500, 4200), (11, .045, 3900, 3500), (3, .13, 4500, 3700))[i]
    x = np.zeros(int((count * step + .5) * RATE))

    for k in range(count):
        long = step * .62
        t = axis(long)
        f = start + (end - start) * k / max(1, count - 1) + rng.normal(0, 45)
        note = sine(f * (1.12 - .22 * t / long)) + .12 * sine(2 * f * (1.12 - .22 * t / long))
        put(x, .02 + k * step * rng.uniform(.97, 1.03), note * arch(t, long, .3, .8), (.55 + .45 * np.sin(np.pi * (k + .8) / (count + .6))) * rng.uniform(.85, 1.05))

    return hall(x, "plaza", .22, .5)


@sound("bird_whistle", .16, 4, range_=64, subtitle=True)
def bird_whistle(rng, i):
    """Out over the open land: two or three clear notes, then nothing for a long time."""
    notes = (((0, .42, 1960, 2080), (.62, .7, 1570, 1480)), ((0, .24, 1750, 1900), (.34, .24, 1900, 2050), (.72, .85, 2350, 1990)), ((0, 1.1, 1660, 2210),), ((0, .3, 2210, 2170), (.5, .3, 2210, 2150), (1.05, .6, 1840, 1750)))[i]
    x = np.zeros(int((notes[-1][0] + notes[-1][1] + .3) * RATE))

    for start, long, a, b in notes:
        t = axis(long)
        pitch = curve(t, [(0, a * .97), (long * .2, a), (long * .75, b), (long, b * .985)]) * (1 + .004 * np.sin(2 * np.pi * 6.5 * t))
        put(x, .02 + start, (sine(pitch) + .06 * sine(2 * pitch) + .03 * hiss(long, 1500, 5000, rng, -3)) * arch(t, long, .3, .6))

    return hall(x, "wide", .5, 1.8)


@sound("bird_wings", .2, 3, range_=20, subtitle=True)
def bird_wings(rng, i):
    """Off a ledge and away: soft beats that get quicker and fainter. No cry."""
    count = (9, 13, 6)[i]
    x = np.zeros(int(2.0 * RATE))
    at = .02

    for k in range(count):
        long = .085
        t = axis(long)
        put(x, at, (hiss(long, 180, 1500, rng, -4) + .35 * hiss(long, 1500, 5200, rng, -4)) * arch(t, long, .4, .9), (1 - .75 * k / count) * rng.uniform(.75, 1))
        at += .115 - .035 * min(1, k / 5) + rng.uniform(-.006, .006)

    return hall(x, "plaza", .15, .4)


@sound("bird_dusk", .17, 3, range_=64, subtitle=True)
def bird_dusk(rng, i):
    """When the lamps are lit: low, hollow, a question."""
    notes = (((0, .34, 392), (.55, .75, 349)), ((0, .9, 330),), ((0, .22, 415), (.34, .22, 415), (.8, .7, 370)))[i]
    x = np.zeros(int((notes[-1][0] + notes[-1][1] + .3) * RATE))

    for start, long, f in notes:
        t = axis(long)
        pitch = curve(t, [(0, f * .93), (long * .25, f), (long * .7, f * 1.01), (long, f * .92)])
        put(x, .02 + start, (sine(pitch) + .16 * sine(2 * pitch) + .05 * sine(3 * pitch) + .08 * hiss(long, 250, 1200, rng, -4)) * arch(t, long, .35, .7))

    return hall(x, "wide", .45, 1.6)


@sound("cat_purr", loop=3.0, loud=-32, range_=6)
def cat_purr(rng, i):
    s = 3.0
    t = axis(s)
    # Breathing in and out, 26 beats a second, nearly even.
    beat = np.clip(np.sin(2 * np.pi * (26 * t + .15 * np.sin(2 * np.pi * t / s))), 0, 1) ** 3
    breath = .65 + .35 * np.sin(2 * np.pi * t / s * 1)
    return (hiss(s, 60, 700, rng, -5, True) * beat + hiss(s, 700, 3500, rng, -3, True) * beat * .10) * breath


@sound("cat_meow", .3, 3, range_=12, subtitle=True)
def cat_meow(rng, i):
    long = (.55, .8, .38)[i]
    t = axis(long)
    base = (620, 560, 700)[i]
    pitch = curve(t, [(0, base * .85), (long * .3, base * 1.25), (long * .65, base * 1.1), (long, base * .72)])
    first = curve(t, [(0, 450), (long * .35, 1150), (long, 500)])
    second = curve(t, [(0, 2300), (long * .4, 1700), (long, 1100)])
    return throat(pitch, [(first, 160, 1), (second, 260, .6), (3600, 500, .15)], rng, .06, .06, .9) * arch(t, long, .3, .6)


# --- Creatures ----------------------------------------------------------------------------------------------------------

@sound("strider_call", .42, 3, range_=64, subtitle=True)
def strider_call(rng, i):
    """Tall and gentle: a hollow double note, like blowing over a bottle as big as a house."""
    long = (2.2, 1.6, 2.8)[i]
    t = axis(long)
    f = (196, 220, 175)[i]
    pitch = curve(t, [(0, f * .8), (.25, f), (long * .55, f * 1.02), (long * .62, f * 1.5), (long, f * 1.42)]) * (1 + .008 * np.sin(2 * np.pi * 5.2 * t))
    x = sine(pitch) + .3 * sine(pitch * 2) + .22 * sine(pitch * 3) + .07 * sine(pitch * 5)
    x = x * arch(t, long, .3, .7) + hiss(long, 300, 1800, rng, -4) * arch(t, long, .3, .7) * .22
    return hall(x, "wide", .45, 1.6)


@sound("strider_step", .4, 3, range_=24)
def strider_step(rng, i):
    x = thump(.5, rng.uniform(52, 64), rng, .4, .07, .4, (80, 900))
    return x + grains(.5, 45, rng, 2200, 8000, .003, lambda r: r.beta(1.5, 7)) * .5


@sound("ray_song", .4, 4, range_=48, subtitle=True)
def ray_song(rng, i):
    """Veilrays: glass that glides."""
    long = (3.2, 2.6, 3.8, 2.2)[i]
    t = axis(long)
    notes = ((698, 880, 784), (587, 698, 523), (523, 784, 880), (880, 698, 587))[i]
    pitch = curve(t, [(0, notes[0]), (long * .3, notes[0]), (long * .5, notes[1]), (long * .7, notes[1] * 1.01), (long, notes[2])]) * (1 + .004 * np.sin(2 * np.pi * 6.1 * t))
    x = sine(pitch) + .35 * sine(pitch * 1.004) + .16 * sine(pitch * 2.01) + .08 * sine(pitch * 2.76)
    return hall(x * arch(t, long, .4, .8) + hiss(long, 2000, 7000, rng) * arch(t, long, .5) * .02, "cathedral", .7, 2.2)


def growl(rng, long, base, bend, forms, rasp, sharp=.6, peak=.3):
    t = axis(long)
    pitch = curve(t, [(0, base), (long * .35, base * bend), (long, base * .8)])
    return throat(pitch, forms, rng, rasp, .35, .75) * arch(t, long, peak, sharp)


@sound("jaw_growl", .5, 3, range_=24, subtitle=True)
def jaw_growl(rng, i):
    long = (1.5, 1.9, 1.2)[i]
    open_ = curve(axis(long), [(0, 330), (long * .5, 520), (long, 350)])
    return growl(rng, long, (68, 60, 76)[i], 1.15, [(open_, 180, 1), (1050, 260, .6), (2400, 500, .25)], 1.3)


@sound("jaw_bark", .5, 3, range_=40, subtitle=True)
def jaw_bark(rng, i):
    """Seal and wolf."""
    long = (.32, .27, .38)[i]
    t = axis(long)
    open_ = curve(t, [(0, 420), (long * .3, 900), (long, 480)])
    x = growl(rng, long, (175, 200, 155)[i], 1.35, [(open_, 220, 1), (1500, 350, .7), (2900, 600, .35)], .8, .4, .2)
    return hall(np.concatenate([x, np.zeros(int(.1 * RATE))]), "plaza", .25, .4)


@sound("jaw_bite", .6, 2, range_=16)
def jaw_bite(rng, i):
    x = np.zeros(int(.5 * RATE))
    put(x, 0, growl(rng, .22, 120, 1.3, [(700, 250, 1), (1600, 400, .7)], 1.0, .4, .5), .6)
    put(x, .13 + .02 * i, take("bone", 62, .9, None, i))
    put(x, .137 + .02 * i, take("bone", 74, .8, None, i + 1), .7)
    return x


def grunt(rng, i):
    """Somebody who has been struck: air knocked out of them, hardly a voice."""
    long = (.24, .19, .28, .21)[i]
    t = axis(long)
    base = (128, 142, 118, 135)[i]
    pitch = curve(t, [(0, base * 1.05), (long * .2, base * 1.3), (long, base * .78)])
    mouth = curve(t, [(0, 480), (long * .3, (680, 610, 640, 560)[i]), (long, 420)])
    x = throat(pitch, [(mouth, 130, 1), (mouth * 1.75, 190, .55), (2450, 380, .22), (3500, 600, .1)], rng, .9, .42, .85) * arch(t, long, .16, .55)
    return x + .16 * hiss(long, 500, 4200, rng, -2) * arch(t, long, .3, .8)


@sound("grunt", .4, 4, range_=20, subtitle=True)
def grunt_(rng, i):
    return grunt(rng, i)


@sound("grunt_helmet", .4, 4, range_=22, subtitle=True)
def grunt_helmet(rng, i):
    """The same out of a helmet's little loudspeaker, with the click of its switch behind."""
    x = shape(grunt(rng, i), chain(high(420), low(3100)))
    x = saturate(x / max(1e-6, np.abs(x).max()), 1.0)
    y = np.concatenate([x, np.zeros(int(.07 * RATE))])
    put(y, len(x) / RATE + .012, hiss(.012, 1400, 5200, rng) * np.linspace(1, 0, int(.012 * RATE)), .12)
    return y


@sound("jaw_yelp", .35, 2, range_=24, subtitle=True)
def jaw_yelp(rng, i):
    t = axis(.42)
    pitch = curve(t, [(0, 420), (.06, 760), (.18, 640), (.42, 300)]) * (1.0, 1.12)[i]
    return throat(pitch, [(900, 260, 1), (1900, 400, .6), (3200, 600, .3)], rng, .3, .15, .8) * arch(t, .42, .15, .5)


@sound("crab_click", .4, 4, range_=20)
def crab_click(rng, i):
    x = np.zeros(int(.7 * RATE))
    at = 0.0

    for k in range((3, 5, 2, 6)[i]):
        put(x, at, take("bone", rng.uniform(70, 82), rng.uniform(.5, .9), None, k), rng.uniform(.6, 1))
        at += rng.uniform(.035, .1)

    return x


@sound("crab_wake", .6, 2, range_=32, subtitle=True)
def crab_wake(rng, i):
    """A rock that gets up."""
    s = 1.7
    t = axis(s)
    x = hiss(s, 90, 1300, rng, -3) * np.clip(slow_noise(len(t), 16, rng), 0, 2) * arch(t, s, .4) * .7
    x += grains(s, 160, rng, 900, 5000, .004, lambda r: r.beta(2, 3)) * .6

    for at in (.35, .62, .8, 1.02):
        put(x, at + rng.uniform(-.04, .04), take("bone", rng.uniform(52, 62), .8, None, i), .7)

    return x


@sound("crab_slam", .8, 2, range_=40)
def crab_slam(rng, i):
    x = thump(1.3, 48, rng, .9, .16, .8, (80, 2500))
    put(x, 0, take("bone", 48, 1, None, i), .7)
    return hall(x + grains(1.3, 200, rng, 1200, 6000, .004, lambda r: .02 + .98 * r.beta(1.2, 6)) * .5, "plaza", .3, .5)


@sound("mother_roar", .75, 2, range_=96, subtitle=True)
def mother_roar(rng, i):
    """The Cliffmother: stone that screams, and under it somebody who is afraid for her young."""
    s = (3.0, 3.6)[i]
    t = axis(s)
    open_ = curve(t, [(0, 260), (s * .3, 620), (s * .7, 540), (s, 280)])
    low_ = throat(curve(t, [(0, 38), (s * .3, 52), (s, 34)]), [(open_, 200, 1), (1300, 380, .6), (2700, 700, .3)], rng, 1.6, .5, .6)
    high_ = throat(curve(t, [(0, 180), (s * .25, 330), (s * .6, 300), (s, 150)]), [(open_ * 2, 400, 1), (3300, 700, .5)], rng, 1.2, .3, .7)
    x = (low_ + .45 * high_) * arch(t, s, .3, .6)
    return hall(saturate(_one(x) * 1.5, .6), "deep", .35, 1.8)


@sound("mother_step", .7, 3, range_=48)
def mother_step(rng, i):
    x = thump(1.0, rng.uniform(38, 46), rng, .5, .15, .5, (60, 1200))
    put(x, .03, take("bone", rng.uniform(44, 50), .8, None, i), .35)
    return hall(x + grains(1.0, 80, rng, 900, 4500, .004, lambda r: r.beta(1.3, 5)) * .35, "cathedral", .3, .8)


@sound("singer_call", .55, 3, range_=256, subtitle=True, quality=3)
def singer_call(rng, i):
    """A deepsinger, sixty metres long: it slides from one note of the song to the next."""
    long = (8.0, 6.5, 9.5)[i]
    t = axis(long)
    a = ((110, 146.8, 130.8), (87.3, 98, 110), (146.8, 164.8, 110))[i]
    pitch = curve(t, [(0, a[0] * .84), (long * .12, a[0]), (long * .35, a[0]), (long * .47, a[1]), (long * .68, a[1] * 1.01), (long * .85, a[2]), (long, a[2] * .9)])
    pitch = pitch * (1 + .006 * np.sin(2 * np.pi * 3.3 * t) * rise(t, long * .5))
    form = curve(t, [(0, 240), (long * .4, 520), (long * .7, 380), (long, 220)])
    x = throat(pitch, [(form, 110, 1), (760, 160, .45), (1350, 260, .16)], rng, .12, .12, 1.0) + .5 * sine(pitch / 2)
    return hall(x * arch(t, long, .35, .7), "deep", .8, 4.0)


@sound("singer_deep", .6, 2, range_=256, subtitle=True, quality=3)
def singer_deep(rng, i):
    """So low that one feels it first."""
    long = (10.0, 12.0)[i]
    t = axis(long)
    f = (43.7, 36.7)[i]
    pitch = curve(t, [(0, f * .8), (long * .3, f), (long * .6, f * 1.335), (long, f * 1.12)])
    x = throat(pitch, [(130, 70, 1), (290, 90, .5), (620, 200, .12)], rng, .25, .15, .9) + .6 * sine(pitch)
    return hall(x * arch(t, long, .4, .8), "deep", .7, 4.0)


# --- Vehicles and harbour machines -------------------------------------------------------------------------------------------

def engine(s, base, rng, count=14, slope=.9, rough=.25, beat=0.0, air_=(300, 3000, .2)):
    """A motor that hums: harmonics that fit the loop, a slight unevenness, its air."""
    t = axis(s)
    base = round(base * s) / s
    x = np.zeros(len(t))
    wander = .35 * np.sin(2 * np.pi * 2 * t / s) + .2 * np.sin(2 * np.pi * 5 * t / s + 1)

    for k in range(1, count + 1):
        for off, level in ((0, 1.0), (1 / s, .5), (-2 / s, .35)):
            x += np.sin(2 * np.pi * (k * base + off) * t + k * wander * rough * 3 + rng.uniform(0, 6.28)) * level * k ** -slope * rng.uniform(.6, 1.2)

    x /= np.sqrt(np.mean(x ** 2))

    if beat:
        beat = round(beat * s) / s
        x *= 1 + .5 * np.sin(2 * np.pi * beat * t) ** 3

    return x + hiss(s, air_[0], air_[1], rng, -3, True) * air_[2] * (1 + .2 * drift(s, 12, rng))


@sound("speeder_idle", loop=4.0, loud=-26, range_=24)
def speeder_idle(rng, i):
    return shape(engine(4.0, 58, rng, 16, .8, .3, 7.0, (500, 4500, .22)), chain(bell(240, 5), low(3800, 1)))


@sound("speeder_loop", loop=4.0, loud=-21, range_=48)
def speeder_loop(rng, i):
    x = engine(4.0, 96, rng, 24, .6, .25, 0, (600, 7000, .5))
    whine = engine(4.0, 780, rng, 3, 1.3, .15, 0, (800, 900, 0)) * .16
    return saturate(shape(x, chain(bell(400, 6), bell(1500, 4))) * .3, .5) + whine * .3


@sound("speeder_boost", .42, range_=48)
def speeder_boost(rng, i):
    s = 2.0
    t = axis(s)
    up = curve(t, [(0, 90), (.35, 240), (1.0, 210), (s, 150)])
    x = sum(np.sin(2 * np.pi * k * turn(up) + k) * k ** -.7 for k in range(1, 20)) * .25
    jet = moving(hiss(s, 200, 9000, rng, -2), lambda a, f: 1 / (1 + (f / (700 + 6000 * np.exp(-np.clip(a - .1, 0, 9) / .5) * np.clip(a / .1, 0, 1))) ** 3))
    return saturate((x + jet) * arch(t, s, .16, .8), .4)


@sound("speeder_mount", .35, range_=16)
def speeder_mount(rng, i):
    x = np.zeros(int(1.4 * RATE))
    put(x, 0, thump(.3, 90, rng, .2, .05, .3), .6)
    put(x, .16, take("clank", 60, .6, None, 1), .4)
    put(x, .38, take("tick", 58, .7, None, 1), .5)
    t = axis(1.0)
    put(x, .4, sum(np.sin(2 * np.pi * k * turn(curve(t, [(0, 28), (.5, 62), (1.0, 58)]))) / k for k in range(1, 14)) * rise(t, .2) * edges(len(t), .01, .35), .45)
    return x


@sound("speeder_crash", .78, range_=64)
def speeder_crash(rng, i):
    s = 2.6
    t = axis(s)
    x = thump(s, 58, rng, 1.0, .2, 1.0, (100, 4000)) + metal(s, 180, rng, 40, 16, .5) * .7

    for at in (.12, .3, .47, .72, 1.05):
        put(x, at + rng.uniform(0, .05), take("clank", rng.uniform(52, 72), .8, None, int(at * 10)), .6)

    x += hiss(s, 800, 6000, rng, -2) * fall(t, .6, .15) * np.clip(slow_noise(len(t), 22, rng), 0, 2) * .3
    return hall(x, "plaza", .3, .6)


@sound("boat_loop", loop=6.0, loud=-24, range_=40)
def boat_loop(rng, i):
    """The fog boat: a slow old motor under wood, cloth that breathes."""
    x = engine(6.0, 41, rng, 14, .9, .4, 5.0, (150, 1800, .3))
    around(x, 1.2, creak(rng, .7, 260) * .5)
    around(x, 4.1, creak(rng, .9, 210) * .5)
    return shape(x, chain(bell(160, 5), low(2600, 1)))


@sound("lift_loop", loop=4.0, loud=-24, range_=32)
def lift_loop(rng, i):
    x = engine(4.0, 72, rng, 12, 1.0, .3, 0, (300, 2500, .15))

    for k in range(8):
        around(x, k * .5 + .02, take("clank", 50 + (k % 2) * 4, .5, None, k) * .8)

    return shape(x, low(3500, 1))


@sound("lift_stop", .6, range_=32)
def lift_stop(rng, i):
    x = np.zeros(int(1.5 * RATE))
    put(x, 0, thump(1.0, 62, rng, .4, .12, .4))
    put(x, .01, take("clank", 45, .9, None, 1), .8)
    put(x, .22, take("clank", 52, .5, None, 2), .4)
    return hall(x, "plaza", .25, .4)


@sound("crane_loop", loop=5.0, loud=-24, range_=48)
def crane_loop(rng, i):
    x = engine(5.0, 64, rng, 12, .9, .35, 0, (400, 3200, .2))
    chainy = grains(5.0, 90, rng, 1500, 5200, .006, None, True) * .8
    around(x, 2.0, creak(rng, 1.4, 520) * .8)
    return x + chainy


@sound("winch", loop=3.0, loud=-24, range_=24)
def winch(rng, i):
    x = np.zeros(int(3.0 * RATE))

    for k in range(24):
        around(x, k * .125 + rng.normal(0, .003) + .01, take("tick", 40 + (k % 3), rng.uniform(.6, .9), None, k) * 1.0)
        around(x, k * .125 + .02, take("clank", 64, .3, None, k) * .3)

    return x + shape(engine(3.0, 50, rng, 8, 1.1, .3, 0, (300, 1500, .1)), low(900, 1)) * .1


def passing(s, base, rng, near, count=16, slope=.8, jet=.6, sink=.8, whine=0.0, rough=0.0):
    """Something flies past: louder, brighter, then lower in pitch and gone."""
    t = axis(s)
    x_ = (t - near) / (s * .13)
    distance = np.sqrt(1 + x_ ** 2)
    shift = 1 - .10 * np.tanh(x_ * .8)
    x = np.zeros(len(t))
    phase = turn(base * shift)

    for k in range(1, count + 1):
        x += np.sin(2 * np.pi * k * phase + rng.uniform(0, 6.28)) * k ** -slope * (1 + rough * slow_noise(len(t), 30, rng) * .4)

    if whine:
        x += whine * (sine(base * 17.3 * shift) + .6 * sine(base * 17.45 * shift))

    x /= np.sqrt(np.mean(x ** 2))
    air_ = moving(hiss(s, 80, 9000, rng, -3), lambda a, f: 1 / (1 + (f / (500 + 6500 / np.sqrt(1 + ((a - near) / (s * .10)) ** 2) ** 1.5)) ** 2.5))
    out = (x * (1 - jet) + air_ * jet) / distance ** (1.4 * sink)
    return hall(out * edges(len(t), s * .18, s * .25), "plaza", .2, .8)


@sound("engine_pass", .65, 2, range_=128)
def engine_pass(rng, i):
    return passing(5.0, (74, 92)[i], rng, 2.2)


@sound("freighter_pass", .75, 2, range_=192, subtitle=True)
def freighter_pass(rng, i):
    return passing(10.0, (38, 46)[i], rng, 4.6, 22, .7, .5, .6, 0, 1.0)


@sound("tie_pass", .5, 2, range_=192, subtitle=True)
def tie_pass(rng, i):
    """Imperial fighters of our own make: two torn harmonies beating against each other."""
    s = 3.4
    t = axis(s)
    near = 1.5
    u = (t - near) / .45
    shift = 1 - .14 * np.tanh(u * .7)
    a = throat(310 * shift * (1.0, 1.1)[i], [(900, 300, 1), (2100, 500, .8), (3600, 800, .5)], rng, .9, .5, .4)
    b = throat(365 * shift * (1.0, 1.1)[i], [(1200, 350, 1), (2800, 600, .7)], rng, .9, .3, .4)
    return hall(saturate((a + b) / np.sqrt(1 + u ** 2) ** 1.5 * edges(len(t), .5, .9), .6), "plaza", .25, .7)


@sound("falcon_land", .65, range_=96)
def falcon_land(rng, i):
    s = 7.5
    t = axis(s)
    down = curve(t, [(0, 92), (3.5, 74), (5.6, 46), (7.5, 26)])
    x = sum(np.sin(2 * np.pi * k * turn(down) + k * k) * k ** -.8 for k in range(1, 26)) * .3
    level = curve(t, [(0, .1), (1.5, .9), (4.0, 1), (5.4, .5), (7.5, 0)])
    jets = moving(hiss(s, 100, 8000, rng, -3), lambda a, f: 1 / (1 + (f / np.interp(a, [0, 2, 4.2, 5.5, 7.5], [800, 2600, 4200, 1200, 300])) ** 2.5))
    out = (x + jets * .9) * level

    for at, gain in ((4.6, .9), (4.72, .7), (4.95, .8)):
        put(out, at, thump(1.0, 46, rng, .4, .14, .5), gain)
        put(out, at, take("clank", 43, .8, None, 1), gain * .5)

    put(out, 5.9, hiss(1.4, 1500, 8000, rng) * np.exp(-axis(1.4) / .35), .22)
    return hall(out, "plaza", .3, .5)


@sound("falcon_start", .7, range_=128)
def falcon_start(rng, i):
    s = 7.0
    t = axis(s)
    up = curve(t, [(0, 24), (1.4, 52), (2.8, 78), (4.5, 110), (7.0, 96)])
    x = sum(np.sin(2 * np.pi * k * turn(up) + k * k) * k ** -.75 for k in range(1, 26)) * .3
    cough = 1 - .8 * np.exp(-((t - .95) / .07) ** 2) - .6 * np.exp(-((t - 1.25) / .05) ** 2)
    level = curve(t, [(0, 0), (.6, .35), (2.5, .75), (4.2, 1), (5.4, .75), (7.0, 0)])
    jets = moving(hiss(s, 100, 9000, rng, -3), lambda a, f: 1 / (1 + (f / np.interp(a, [0, 2, 3.8, 5.2, 7.0], [300, 1200, 6000, 3000, 700])) ** 2.5))
    return hall((x + jets * (.3 + .7 * rise(t, 3))) * level * cough, "plaza", .3, .5)


def creak(rng, s, base, dark=2500):
    """Wood or rope under load: a stick-slip that changes its mind."""
    t = axis(s)
    rate = np.clip(curve(t, [(0, 18), (s * .3, 38), (s * .6, 24), (s, 52)]) * (1 + .25 * slow_noise(len(t), 7, rng)), 6, 90)
    phase = turn(rate)
    ticks = np.zeros(len(t))
    ticks[np.nonzero(np.diff(np.floor(phase)) > 0)[0]] = 1.0
    ticks *= np.clip(1 + .5 * slow_noise(len(t), 30, rng), .2, 2)
    r = np.array([1, 1.52, 1.93, 2.7, 3.12, 4.3, 5.25, 7.1, 9.6])
    freqs = base * r * rng.uniform(.97, 1.03, len(r))
    body = modal(freqs, r ** -.5 * np.minimum(1, (dark / freqs) ** 1.5), .035 / r ** .6, .12, 0, .0003)
    size = good_size(len(t) + len(body))
    x = np.fft.irfft(np.fft.rfft(ticks, size) * np.fft.rfft(body, size), size)[:len(t)]
    # Fibres.
    x = _one(x) + hiss(s, 900, 7000, rng, -3) * np.clip(slow_noise(len(t), 30, rng), 0, 2) * .02
    return _one(x) * arch(t, s, .4, .5)


@sound("door_heavy", .7, range_=32)
def door_heavy(rng, i):
    s = 2.6
    x = np.zeros(int(s * RATE))
    put(x, 0, take("clank", 48, .8, None, 1), .5)
    put(x, .15, creak(rng, 1.6, 190), .5)
    put(x, .1, hiss(1.7, 60, 500, rng, -3) * arch(axis(1.7), 1.7, .5) * .25)
    put(x, 1.75, thump(.8, 55, rng, .3, .16, .6))
    put(x, 1.76, take("clank", 41, .9, None, 2), .4)
    return hall(x, "hall", .25, .6)


@sound("door_wood", .5, 2, range_=16)
def door_wood(rng, i):
    x = np.zeros(int(1.2 * RATE))
    put(x, 0, take("tick", 46, .8, None, i), .6)
    put(x, .07, creak(rng, (.55, .75)[i], (420, 350)[i]), .35)
    put(x, (.66, .86)[i], thump(.3, 105, rng, .2, .045, .5, (200, 2200)), .7)
    return hall(x, "room", .25, .3)


@sound("door_imp", .55, 2, range_=24)
def door_imp(rng, i):
    """Clean, quick, shut: air and a rail."""
    s = .95
    t = axis(s)
    x = hiss(s, 500, 7000, rng, -2) * (np.exp(-((t - .06) / .035) ** 2) + .6 * np.exp(-((t - .34) / .11) ** 2))
    x += sine(curve(t, [(0, 260), (.4, 520 if i == 0 else 180), (s, 400)])) * np.exp(-((t - .3) / .13) ** 2) * .7
    put(x, .47, thump(.35, 85, rng, .3, .05, .6, (200, 3000)), 1.4)
    return x


@sound("grate", .6, range_=24)
def grate(rng, i):
    s = 1.8
    t = axis(s)
    x = metal(s, 210, rng, 36, 14, .35) * .5
    scrape = shape(hiss(s, 700, 6500, rng, -1), chain(bell(1300, 12, .2), bell(2900, 10, .2))) * np.clip(.4 + .8 * slow_noise(len(t), 24, rng), 0, 2) * arch(t, s * .8, .4) * .35
    x += scrape
    put(x, 1.35, take("clank", 48, .9, None, 1), .8)
    return hall(x, "hall", .3, .5)


@sound("slide_runs", .5, 2, range_=32)
def slide_runs(rng, i):
    """A leaf on its rail: the lock lets go, a motor pulls, and is let down again."""
    s = (1.5, 1.7)[i]
    t = axis(s)
    x = np.zeros(len(t))
    put(x, 0, take("clank", 50 - i, .6, None, 3 + i), .45)
    pull = np.where(t < .16, 0, rise(t - .16, .22)) * np.where(t > s - .42, rise(s - t - .1, .32), 1)
    f = curve(t, [(0, 92), (.45, 138 - 8 * i), (s - .4, 142 - 8 * i), (s, 84)])
    x += shape(sine(f) + .6 * sine(f * 2.01) + .35 * sine(f * 3.02) + .2 * sine(f * 5.98), low(1500, 1)) * pull * .22
    x += hiss(s, 120, 1100, rng, -3) * np.clip(.75 + .35 * slow_noise(len(t), 18, rng), 0, 2) * pull * .16
    x += hiss(s, 2200, 7000, rng, -2) * np.clip(slow_noise(len(t), 26, rng), 0, 2) * pull * .02
    return hall(x, "hall", .22, .5)


@sound("slide_ends", .6, 2, range_=32)
def slide_ends(rng, i):
    """It runs into its frame, and locks."""
    x = np.zeros(int(1.1 * RATE))
    put(x, 0, thump(.7, (66, 60)[i], rng, .3, .1, .6))
    put(x, .004, take("clank", 43 + i, .8, None, 5 + i), .45)
    put(x, .17, take("clank", 56, .5, None, 7 + i), .3)
    put(x, .05, hiss(.5, 900, 6000, rng, -2) * np.exp(-axis(.5) / .12) * .06)
    return hall(x, "hall", .26, .6)


@sound("stone_ends", .6, 2, range_=40)
def stone_ends(rng, i):
    """Stone comes to rest in stone; some of it trickles after."""
    s = 1.8
    t = axis(s)
    x = np.zeros(len(t))
    put(x, 0, thump(.9, (50, 46)[i], rng, .5, .14, .7, (60, 1400)))
    x += hiss(s, 200, 2600, rng, -3) * np.exp(-t / .16) * .3
    x += grains(s, 46, rng, 900, 4200, .008, lambda r: r.random() ** 2) * np.where(t > .08, np.exp(-(t - .08) / .5), 0) * .25
    return hall(x, "hall", .3, .9)


# --- The town ---------------------------------------------------------------------------------------------------------------------

def babble(rng, base, syllables, loud=1.0, quick=1.0):
    """A few words of nobody: vowels between vowels, a melody of speech."""
    parts = []
    forms = ((700, 1200), (480, 1900), (330, 2200), (460, 850), (560, 1500), (640, 1050))
    at = 0.0
    lengths = rng.uniform(.09, .2, syllables) / quick
    s = lengths.sum() + .1
    t = axis(s)
    pitch_points, one, two, level = [(0, base)], [], [], np.zeros(len(t))

    for k, long in enumerate(lengths):
        a, b = forms[int(rng.integers(0, len(forms)))]
        pitch_points.append((at + long * .4, base * (1.16 - .28 * k / syllables) * rng.uniform(.9, 1.14)))
        one.append((at + long * .4, a * rng.uniform(.92, 1.1)))
        two.append((at + long * .4, b * rng.uniform(.92, 1.1)))
        u = (t - at) / long
        level += np.where((u >= 0) & (u < 1), np.sin(np.pi * np.clip(u, 0, 1)) ** .7, 0) * rng.uniform(.6, 1)
        at += long

    pitch = curve(t, pitch_points)
    x = throat(pitch, [(curve(t, one), 110, 1), (curve(t, two), 170, .45), (2700, 350, .16)], rng, .18, .08, 1.0)
    # Consonants: a little noise where the voice dips.
    hush = np.clip(1 - level, 0, 1) * (np.convolve(level, np.ones(1), "same") * 0 + 1)
    x = x * level + hiss(s, 1800, 7500, rng) * hush * np.clip(slow_noise(len(t), 12, rng), 0, 2) * .06
    return x * edges(len(t), .02, .06) * loud


def murmur(rng, s, voices, room_, wet, far=2600):
    x = np.zeros(int(s * RATE))

    for k in range(voices):
        base = rng.choice([rng.uniform(95, 140), rng.uniform(165, 235)])
        distance = rng.uniform(.12, 1) ** 1.5
        x_ = babble(rng, base, int(rng.integers(4, 13)), 1.0, rng.uniform(.85, 1.2))
        x_ = shape(np.pad(x_, (0, good_size(len(x_)) - len(x_))), low(900 + far * distance, 1))[:len(x_)]
        around(x, rng.uniform(0, s), x_ * distance)

    return hall_loop(x, room_, wet)


@sound("market_murmur", loop=20.0, loud=-24, range_=32)
def market_murmur(rng, i):
    s = 20.0
    x = murmur(rng, s, 105, "plaza", .45)

    for k in range(9):
        around(x, rng.uniform(0, s), take(rng.choice(["block", "clank", "tick", "stomp"]), rng.uniform(55, 72), .5, None, k) * .5)

    around(x, 6.0, grains(.9, 25, rng, 3500, 9000, .012) * .35)
    return x + hiss(s, 150, 1500, rng, -3, True) * .05


def laugh(rng, base):
    x = np.zeros(int(1.4 * RATE))
    at = 0.0

    for k in range(int(rng.integers(4, 7))):
        t = axis(.13)
        put(x, at, throat(np.full(len(t), base * (1.25 - .07 * k)) * (1 + .1 * np.sin(np.pi * t / .13)), [(720, 130, 1), (1250, 180, .5), (2600, 350, .15)], rng, .2, .3) * arch(t, .13, .3) * .9 ** k)
        at += rng.uniform(.15, .19)

    return x


@sound("hammer", .55, 3, range_=24)
def hammer(rng, i):
    x = np.zeros(int(1.2 * RATE))
    put(x, 0, take("anvil", (60, 62, 59)[i], .85, 1.1, i))
    put(x, 0, thump(.2, 180, rng, .2, .02, .5, (300, 4000)), .4)
    return hall(x, "room", .2, .3)


@sound("weld_loop", loop=5.0, loud=-27, range_=20)
def weld_loop(rng, i):
    s = 5.0
    crackle = np.clip(noise(int(s * RATE), 20, 90, rng), 0, 3) ** 2
    x = hiss(s, 1200, 9500, rng, -1, True) * (.15 + .5 * crackle) * (.6 + .4 * np.sign(drift(s, 7, rng) + .4))
    return x + engine(s, 100, rng, 8, .7, .02, 0, (1000, 2000, 0)) * .12


@sound("cart", loop=5.0, loud=-26, range_=20)
def cart(rng, i):
    s = 5.0
    x = hiss(s, 70, 700, rng, -3, True) * (.7 + .3 * drift(s, 20, rng)) * .3

    for k in range(16):
        around(x, k * s / 16 + rng.normal(0, .02) + .05, take("block", rng.uniform(40, 48), rng.uniform(.4, .8), None, k) * .8)

    around(x, .9, creak(rng, .5, 700, 4000) * .35)
    around(x, 3.4, creak(rng, .5, 740, 4000) * .35)
    return x


@sound("steps_crowd", loop=8.0, loud=-27, range_=20)
def steps_crowd(rng, i):
    x = np.zeros(int(8.0 * RATE))

    for walker in range(9):
        gap = rng.uniform(.46, .62)
        count = int(round(8.0 / gap))
        gain = rng.uniform(.25, 1)
        first = rng.uniform(0, gap)
        tone = rng.uniform(80, 130)

        for k in range(count):
            step = thump(.16, tone * (1.08 if k % 2 else 1), rng, .2, .022, .8, (250, 3200)) * edges(int(round(.16 * RATE)), .002, .05)
            around(x, first + k * 8.0 / count + rng.normal(0, .012), step * gain * rng.uniform(.7, 1))

    return hall_loop(x, "plaza", .35)


@sound("children_far", loop=16.0, loud=-31, range_=40)
def children_far(rng, i):
    s = 16.0
    x = np.zeros(int(s * RATE))

    for k in range(22):
        call = babble(rng, rng.uniform(300, 420), int(rng.integers(1, 5)), 1, 1.2)
        around(x, rng.uniform(0, s), call * rng.uniform(.3, 1))

    around(x, 5.0, laugh(rng, 390) * .9)
    around(x, 11.5, laugh(rng, 350) * .7)
    return hall_loop(shape(x, chain(low(2400, 1), high(300))), "wide", 1.2)


@sound("cloth_flap", .4, 3, range_=16)
def cloth_flap(rng, i):
    s = .9
    t = axis(s)
    x = np.zeros(len(t))

    for at in np.cumsum(rng.uniform(.09, .24, (3, 4, 2)[i])):
        put(x, at, hiss(.18, 120, 2600, rng, -4) * arch(axis(.18), .18, .15), rng.uniform(.5, 1))

    return x


@sound("board_roll", .4, 2, range_=18)
def board_roll(rng, i):
    # Six small wheels over plates: a rumble that runs out, a click at every seam, the board's own rattle.
    s = 1.5
    t = axis(s)
    speed = curve(t, [(0, .1), (.18, 1), (.9, .8), (1.35, .1), (s, 0)])
    x = hiss(s, 70, 420, rng, -5) * speed * .5 + hiss(s, 900, 3200, rng, -3) * speed ** 2 * .10
    seams = np.cumsum(rng.uniform(.10, .15, 9))

    for k, at in enumerate(seams[seams < 1.25]):
        for late, loud in ((0, 1), (.028, .6)):
            put(x, at + late, hiss(.05, 500, 3800, rng, -3) * fall(axis(.05), .010), loud * rng.uniform(.5, .9) * float(np.interp(at, t, speed)))

    return x * np.clip((s - t) / .12, 0, 1)


@sound("rope_creak", .35, 4, range_=16)
def rope_creak(rng, i):
    return creak(rng, (1.1, .8, 1.5, 1.9)[i], (300, 420, 240, 190)[i])


@sound("house_creak", .35, 3, range_=16)
def house_creak(rng, i):
    x = creak(rng, (1.3, .7, 1.8)[i], (150, 230, 120)[i], 1500)
    x = np.pad(x, (0, int(.4 * RATE)))
    put(x, len(x) / RATE - .45, take("block", 44, .5, None, i), .3)
    return hall(x, "hall", .3, .5)


@sound("water_drip", .35, 4, range_=16)
def water_drip(rng, i):
    t = axis(.35)
    f = (820, 1040, 690, 1260)[i]
    x = sine(f * (1 + .9 * (1 - np.exp(-t / .022)))) * np.exp(-t / .028) * rise(t, .001)
    x += .25 * sine(f * 1.7 * (1 + .5 * (1 - np.exp(-np.maximum(0, t - .06) / .015)))) * fall(t, .018, .06)
    return hall(x, "cathedral", .5, 1.4)


@sound("steam", .45, 2, range_=20)
def steam(rng, i):
    s = (1.3, 2.2)[i]
    t = axis(s)
    return hiss(s, 1400, 11000, rng, -1) * rise(t, .04) * np.exp(-t / (s * .3)) * (1 + .15 * slow_noise(len(t), 25, rng)) * edges(len(t), .005, .3)


@sound("geyser", .8, 2, range_=64, subtitle=True)
def geyser(rng, i):
    s = 5.0
    t = axis(s)
    rumble = hiss(s, 35, 260, rng, -2) * rise(t, .9) * np.exp(-np.maximum(0, t - 1.2) / 1.3) * .8
    jet = moving(hiss(s, 200, 9500, rng, -2), lambda a, f: 1 / (1 + (f / (300 + 6500 * np.clip((a - .8) / .25, 0, 1) * np.exp(-np.clip(a - 1.1, 0, 9) / 1.6))) ** 3))
    x = rumble + jet * np.where(t < .8, 0, 1) * rise(t - .8, .15) * np.exp(-np.maximum(0, t - 1.3) / 1.0)
    return hall(x + grains(s, 260, rng, 2500, 8000, .003, lambda r: .3 + .7 * r.beta(1.5, 2.2)) * .3, "wide", .25, .8)


@sound("deep_swell", .6, range_=72)
def deep_swell(rng, i):
    """Something very great comes up: the water over it rises, a groan of pressure, and begins to boil."""
    s = 3.6
    t = axis(s)
    up = np.clip(t / 2.9, 0, 1) ** 1.8 * edges(len(t), .2, .5)
    x = hiss(s, 28, 170, rng, -3) * up * .9
    x += sine(curve(t, [(0, 31), (2.9, 47), (s, 44)])) * up * .35
    x += moving(hiss(s, 120, 3200, rng, -3), lambda a, f: 1 / (1 + (f / (160 + 1500 * np.clip(a / 3.0, 0, 1) ** 2.2)) ** 3)) * up * .55
    boil = grains(s, 190, rng, 180, 950, .022, lambda r: r.beta(3.2, 1.3)) * np.clip((t - .9) / 1.6, 0, 1)
    return hall(x + boil * .32, "deep", .35, 1.0)


@sound("deep_breaks", .85, 2, range_=96, subtitle=True)
def deep_breaks(rng, i):
    """It comes through: a blow that is more felt than heard, the surface tears, and tons of water fall back."""
    s = (4.6, 5.0)[i]
    t = axis(s)
    x = np.zeros(len(t))
    put(x, 0, thump(1.3, (38, 34)[i], rng, .5, .30, .5, (40, 700)), 1.0)
    # The tear: bright at once, then darker and darker.
    tear = moving(hiss(s, 90, 10000, rng, -3), lambda a, f: 1 / (1 + (f / (420 + 6800 * np.exp(-np.clip(a - .10, 0, 9) / .55))) ** 2.4))
    x += tear * rise(t, .11) * (np.exp(-t / .75) + .28 * np.exp(-t / 2.0)) * 1.1
    # What was thrown up comes down again, in three or four falls.
    for at, size, dark in ((.62, .8, 2600), (1.05, 1.0, 1900), (1.62, .7, 2300), (2.35, .45, 1700)):
        n = int(1.5 * RATE)
        u = np.arange(n) / RATE
        put(x, at + rng.uniform(-.06, .06), shape(hiss(1.5, 110, 6500, rng, -3)[:n], low(dark, 1)) * rise(u, .09) * np.exp(-u / .36) * edges(n, .002, .2), size * .75)
    drops = grains(s, 700, rng, 900, 5200, .006, lambda r: r.beta(1.7, 2.6)) * np.clip((t - .5) / .3, 0, 1)
    return hall(x + drops * .22, "wide", .22, 1.0)


@sound("deep_runs", .5, range_=64)
def deep_runs(rng, i):
    """Water runs off a broad back: many small falls, thinner and thinner, in the end only dripping."""
    s = 7.5
    t = axis(s)
    ebb = np.exp(-np.clip(t - .8, 0, 99) / 2.0) * rise(t, .6)
    x = hiss(s, 380, 5200, rng, -3) * ebb * (.75 + .35 * slow_noise(len(t), 9, rng)) * .8
    x += hiss(s, 130, 620, rng, -3) * ebb * np.clip(.6 + .5 * slow_noise(len(t), 5, rng), 0, 2) * .45
    x += grains(s, 620, rng, 700, 3600, .010, lambda r: r.beta(1.5, 2.4)) * .35 * np.exp(-t / 3.4)
    # Slow waves lap at whatever lies near.
    for at, size in ((1.9, .8), (3.5, .6), (5.2, .4)):
        n = int(1.5 * RATE)
        u = np.arange(n) / RATE
        put(x, at, shape(hiss(1.5, 120, 1500, rng, -3)[:n], low(900, 1)) * np.exp(-((u - .5) / .24) ** 2), size * .9)
    return x * edges(len(t), .02, .9)


@sound("deep_closes", .7, range_=72)
def deep_closes(rng, i):
    """It goes under: the water shuts over it, sucks, and comes together with a dull clap."""
    s = 4.0
    t = axis(s)
    suck = moving(hiss(s, 90, 3000, rng, -3), lambda a, f: 1 / (1 + (f / (1600 * np.exp(-np.clip(a, 0, 9) / .9) + 150)) ** 3)) * arch(t, 1.5, .6)
    x = suck * .7
    put(x, .95, thump(1.0, 44, rng, .5, .22, .6, (50, 900)), .8)
    clap = shape(hiss(s, 110, 4200, rng, -3), low(1700, 1)) * np.where(t > .95, np.exp(-(t - .95) / .6), 0) * rise(t - .95, .05)
    x += clap * .8 + grains(s, 150, rng, 200, 900, .020, lambda r: .28 + .6 * r.beta(1.4, 2.2)) * .3
    return hall(x, "wide", .25, .8)


@sound("salt_crunch", .35, 5, range_=12)
def salt_crunch(rng, i):
    s = .34
    t = axis(s)
    x = grains(s, 70, rng, 1800, 8500, .0022, lambda r: r.beta(1.5, 4)) * .7
    x += hiss(s, 700, 5200, rng, -2) * (np.exp(-((t - .035) / .022) ** 2) + .6 * np.exp(-((t - .13) / .03) ** 2)) * .4
    return x + thump(s, 85, rng, .2, .03, .2) * .5


@sound("mill_turn", loop=6.0, loud=-27, range_=32)
def mill_turn(rng, i):
    """A wind wheel: three sails a turn, dry bearings."""
    s = 6.0
    x = np.zeros(int(s * RATE))

    for k in range(6):
        around(x, k + rng.normal(0, .02) + .1, hiss(.9, 120, 1900, rng, -4) * arch(axis(.9), .9, .4) * rng.uniform(.8, 1) * .7)

    around(x, .4, creak(rng, .9, 560, 3500) * .35)
    around(x, 3.4, creak(rng, .9, 530, 3500) * .35)

    for k in range(12):
        around(x, k * .5 + .2, take("tick", 36, .4, None, k) * .2)

    return x


@sound("salt_rain", loop=12.0, loud=-26, range_=32, wide=True)
def salt_rain(rng, i):
    """Weather of this place: salt and ash, blown against everything."""
    s = 12.0
    x = hiss(s, 1500, 10000, rng, -2, True) * (.55 + .35 * drift(s, 9, rng)) * .5
    x += grains(s, 1500, rng, 2500, 9000, .0018, None, True) * .55
    return x + hiss(s, 90, 700, rng, -4, True) * (.6 + .4 * drift(s, 6, rng)) * .5


@sound("kelp_hum", loop=16.0, loud=-29, range_=32, wide=True)
def kelp_hum(rng, i):
    """The petrified kelp glows, and very quietly it rings."""
    s = 16.0
    t = axis(s)
    x = np.zeros(len(t))

    for k, f in enumerate((146.8, 220, 293.7, 349.2, 440, 587.3, 698.5)):
        f = round(f * s) / s
        x += np.sin(2 * np.pi * f * t + 2 * np.sin(2 * np.pi * (1 + k % 3) * t / s)) * np.clip(drift(s, 5, rng), 0, 1) ** 1.3 / (1 + k * .35)

    return hall_loop(x + hiss(s, 80, 500, rng, -4, True) * .15, "deep", .6)


@sound("imp_air", loop=10.0, loud=-29, range_=24, wide=True)
def imp_air(rng, i):
    """Filtered air and a transformer: rooms of the garrison and the station."""
    s = 10.0
    return hiss(s, 120, 1800, rng, -4, True) * .5 + shape(engine(s, 100, rng, 6, 1.0, .02, 0, (1000, 2000, 0)), low(900, 1)) * .25


@sound("wind_inside", loop=16.0, loud=-32, range_=32, wide=True, quality=0)
def wind_inside(rng, i):
    """The weather through a wall: only its weight, and now and then the crack of a window."""
    s = 16.0
    x = hiss(s, 45, 260, rng, -4, True) * (.6 + .4 * drift(s, 6, rng))
    return x + hiss(s, 505, 560, rng, 0, True) * np.clip(drift(s, 8, rng), 0, 1) ** 2 * .10 + hiss(s, 1010, 1100, rng, 0, True) * np.clip(drift(s, 8, rng), 0, 1) ** 3 * .03


# --- People, for a long time: beds nobody can count round, and what stands out of them ------------------------------------------------------------------------------
#
# A bed is long and even: many voices, none of them one would know again, no glass and no laugh in it. Two beds of
# different lengths lie over each other, so that together they do not come round for half an hour. Whatever stands
# out (a glass, a laugh, a call, a crate) is a sound of its own that the game plays now and then, from where people are.

def far_off(x, dark):
    """Further away: without its highs."""
    return shape(np.pad(x, (0, good_size(len(x) + 200) - len(x))), low(dark, 1))[:len(x) + 200]


def even(x):
    """All phrases equally loud before the distance is told."""
    return x / (np.sqrt(np.mean(x ** 2)) + 1e-9)


def people(rng):
    """The height of anybody's voice."""
    return rng.choice([rng.uniform(92, 142), rng.uniform(165, 240)], p=[.58, .42])


def chatter(rng, s, each, near, dark):
    """A whole loop of many people talking at once: ``each`` phrases a second, evenly spread, their loudness between ``near``."""
    x = np.zeros(int(s * RATE))
    count = int(s * each)

    for k in range(count):
        gain = rng.uniform(*near)
        words = far_off(even(babble(rng, people(rng), int(rng.integers(5, 14)), 1.0, rng.uniform(.85, 1.2))), dark * (.6 + gain) * rng.uniform(.8, 1.2))
        around(x, (k + rng.uniform(-1.5, 1.5)) * s / count % s, words * gain)

    return x


def tables(rng, s, count, near, dark):
    """Some tables not far away: at each one somebody talks, then somebody else, then nobody for a while."""
    x = np.zeros(int(s * RATE))

    for table in range(count):
        gain = rng.uniform(*near)
        voices = [people(rng) for _ in range(int(rng.integers(2, 4)))]
        at, who = rng.uniform(0, 2), 0

        while at < s - 1.0:
            who = (who + int(rng.integers(1, len(voices)))) % len(voices)
            words = far_off(even(babble(rng, voices[who] * rng.uniform(.95, 1.06), int(rng.integers(3, 12)), 1.0, rng.uniform(.9, 1.25))), dark * rng.uniform(.8, 1.2))
            around(x, at, words * gain * rng.uniform(.75, 1))
            at += len(words) / RATE + (rng.uniform(.1, .9) if rng.random() < .8 else rng.uniform(1.5, 4.5))

    return x


def passers(rng, s, count, room_="plaza", wet=.35):
    """People who come by and go again, each with steps of their own."""
    x = np.zeros(int(s * RATE))

    for walker in range(count):
        gap = rng.uniform(.44, .64)
        long = rng.uniform(5.0, 11.0)
        first = (walker + rng.uniform(0, .8)) * s / count
        gain = rng.uniform(.35, 1)
        tone = rng.uniform(75, 135)
        hard = rng.uniform(1800, 3800)

        for k in range(int(long / gap)):
            here = float(np.sin(np.pi * (k + .5) * gap / long)) ** 1.5
            step = thump(.16, tone * (1.08 if k % 2 else 1), rng, .2, .022, .8, (250, hard)) * edges(int(round(.16 * RATE)), .002, .05)
            around(x, (first + k * gap + rng.normal(0, .014)) % s, step * gain * here * rng.uniform(.65, 1))

    return hall_loop(x, room_, wet)


@sound("cantina_murmur", loop=53.0, loud=-25, range_=24, rate=22050)
def cantina_murmur(rng, i):
    """A full bar from its other end."""
    return hall_loop(chatter(rng, 53.0, 5.0, (.25, .5), 1500), "tavern", .8)


@sound("cantina_talk", loop=37.0, loud=-27, range_=24, rate=22050)
def cantina_talk(rng, i):
    """The tables next to it: one hears that they talk, not what."""
    return hall_loop(tables(rng, 37.0, 6, (.35, .8), 1900), "tavern", .5)


@sound("market_crowd", loop=47.0, loud=-25, range_=32, rate=22050)
def market_crowd(rng, i):
    s = 47.0
    return hall_loop(chatter(rng, s, 5.5, (.2, .5), 1900), "plaza", .5) + hiss(s, 150, 1500, rng, -3, True) * .1


@sound("market_talk", loop=31.0, loud=-27, range_=32, rate=22050)
def market_talk(rng, i):
    return hall_loop(tables(rng, 31.0, 7, (.3, .8), 2600), "plaza", .35)


@sound("steps_town", loop=41.0, loud=-28, range_=20, rate=22050)
def steps_town(rng, i):
    return passers(rng, 41.0, 17)


@sound("dock_work", loop=43.0, loud=-27, range_=40, rate=22050)
def dock_work(rng, i):
    """The machines of the dock and people a long way off; blows and calls are sounds of their own."""
    s = 43.0
    x = shape(engine(s, 55, rng, 8, 1.1, .2, 0, (200, 1400, .4)), low(700, 1)) * (.8 + .2 * drift(s, 9, rng)) * .3
    x += hiss(s, 120, 900, rng, -4, True) * (.7 + .3 * drift(s, 14, rng)) * .5
    return hall_loop(x + chatter(rng, s, 1.2, (.1, .3), 1100) * .8, "plaza", .5)


@sound("town_inside", loop=41.0, loud=-32, range_=32, wide=True, quality=0, rate=22050)
def town_inside(rng, i):
    """The town through a wall: people and steps, no words."""
    s = 41.0
    x = hall_loop(chatter(rng, s, 1.6, (.2, .6), 600), "plaza", .5) * .5
    x += passers(rng, s, 9) * .6
    return shape(x + hiss(s, 60, 300, rng, -4, True) * .12, chain(low(480, 2)))


def phrase(rng, base, syllables, quick=1.0, end=1.0, dark=2200):
    """A few words from one person nearby; ``end``: how high it goes at the end (a question above 1)."""
    x = babble(rng, base, syllables, 1.0, quick)

    if end != 1.0:
        # The last third is played faster and faster: it rises.
        n = len(x)
        speed = np.interp(np.arange(n), [0, n * .6, n], [1, 1, end])
        at = np.cumsum(speed)
        x = np.interp(np.arange(0, int(at[-1])) if end < 1 else at[at < n - 1], np.arange(n), x)

    return far_off(even(x), dark) * edges(len(x) + 200, .01, .05)


@sound("cantina_voice", .3, 10, range_=20)
def cantina_voice(rng, i):
    """One of them a little louder than the rest: a question, a mutter, a call to the bar, two at once."""
    man, woman = rng.uniform(100, 135), rng.uniform(180, 230)
    x = np.zeros(int(3.4 * RATE))

    if i == 0:
        put(x, 0, phrase(rng, man, 6, 1.1, 1.3))
    elif i == 1:
        put(x, 0, phrase(rng, man * .85, 9, 1.0, .9, 1300), .7)
    elif i == 2:
        put(x, 0, phrase(rng, woman * 1.15, 2, .8, 1.15, 3000))
    elif i == 3:
        put(x, 0, phrase(rng, woman, 7, 1.15))
        put(x, .7, phrase(rng, man, 4, 1.0, .92), .8)
    elif i == 4:
        put(x, 0, phrase(rng, woman * .95, 11, 1.2))
    elif i == 5:
        put(x, 0, laugh(rng, man * 1.2)[:int(.55 * RATE)] * edges(int(.55 * RATE), .01, .12), 5)
        put(x, .75, phrase(rng, man * 1.1, 6, 1.1))
    elif i == 6:
        # Somebody very large.
        put(x, 0, phrase(rng, 68, 6, .7, .9, 1500))
    elif i == 7:
        # A table drinks to something: all of them, not quite together.
        for k in range(5):
            t = axis(rng.uniform(.4, .65))
            base = people(rng) * 1.15
            put(x, rng.uniform(0, .16), far_off(even(throat(curve(t, [(0, base * .9), (t[-1] * .3, base * 1.12), (t[-1], base * .85)]), [(560, 130, 1), (1000, 180, .6), (2600, 350, .2)], rng, .2, .15)
                                                    * arch(t, t[-1], .25, .5)), 2200), rng.uniform(.4, .8))
    elif i == 8:
        put(x, 0, phrase(rng, man * 1.2, 3, 1.0, 1.1, 2800))
        put(x, 1.35, phrase(rng, woman, 3, 1.1, .9, 1800), .6)
    else:
        put(x, 0, phrase(rng, woman * .9, 4, .8, 1.25, 1700), .8)
        put(x, 1.1, phrase(rng, woman * .9, 6, 1.1, .92, 1700), .7)

    end = int(np.nonzero(np.abs(x) > 1e-4)[0][-1]) + 1
    return hall(x[:end], "tavern", .8, .8)


@sound("cantina_laugh", .3, 8, range_=22)
def cantina_laugh(rng, i):
    """From a chuckle to a whole table."""
    many = (1, 1, 1, 2, 2, 3, 4, 1)[i]
    x = np.zeros(int((1.6 + .35 * many) * RATE))

    for k in range(many):
        base = people(rng) * rng.uniform(1.1, 1.35)
        one = laugh(rng, base)
        put(x, 0 if k == 0 else rng.uniform(.1, .5) + .15 * k, far_off(one, (2600, 1500, 2000, 2200, 1800, 2200, 2200, 1100)[i])[:len(one)], 1 if k == 0 else rng.uniform(.4, .9))

    if i in (2, 5):
        put(x, 1.35, phrase(rng, people(rng), 4, 1.15, .95), .13)

    return hall(x, "tavern", .8, .8)


@sound("cantina_glass", .3, 12, range_=18)
def cantina_glass(rng, i):
    """What hands do in a bar: a glass, two that touch, a stack of plates, a spoon, a mug, dice."""
    x = np.zeros(int(2.2 * RATE))
    high_ = rng.uniform(82, 95)

    def wood(at, gain, pitch=165):
        put(x, at, thump(.2, pitch, rng, .15, .03, .4, (200, 2500)), gain)

    if i in (0, 1):
        put(x, .0, take("cup", high_, .4, .5, i), .5)
        wood(0, .35)
    elif i in (2, 3):
        put(x, 0, take("cup", high_, .7, .9, i))
        put(x, .004, take("cup", high_ + 1.7, .6, .9, i + 1), .8)

        if i == 3:
            put(x, .31, take("cup", high_ - 2.3, .5, .8, 2), .7)
    elif i == 4:
        # Plates, one on the other.
        for k, at in enumerate((0, .17, .29, .52)):
            put(x, at, take("cup", 71 + k * .6, .45, .22, k), rng.uniform(.4, .8))
            put(x, at, hiss(.05, 1500, 6000, rng) * np.exp(-axis(.05) / .008), .12)
    elif i == 5:
        # A spoon goes round in a cup.
        for k in range(9):
            put(x, k * .15 + rng.normal(0, .012), take("cup", 88 + (k % 2) * .8, .3, .12, k), rng.uniform(.25, .6))
    elif i in (6, 7):
        wood(0, 1, (140, 120)[i - 6])
        put(x, .012, take("block", (52, 48)[i - 6], .4, None, i), .3)
    elif i == 8:
        # Dice.
        for at in np.cumsum(rng.uniform(.02, .09, 9)):
            put(x, at, take("tick", rng.uniform(70, 82), .5, None, int(at * 99)), rng.uniform(.3, 1) * (1 - at * .9))
    elif i == 9:
        # A bottle to a glass, and what comes out of it.
        put(x, 0, take("cup", 79, .4, .4, 1), .5)
        t = axis(1.5)

        for at in np.sort(rng.uniform(.12, 1.4, 55)):
            f = (480 + 520 * at / 1.4) * rng.uniform(.75, 1.5)
            d = axis(.06)
            put(x, at, sine(f * (1 + .25 * d / .06)) * np.exp(-d / .012), rng.uniform(.06, .22))

        put(x, .1, hiss(1.5, 900, 6000, rng, -3) * edges(len(t), .1, .3), .05)
    elif i == 10:
        put(x, 0, take("cup", 76, .4, .25, 1), .6)
        put(x, .23, take("cup", 84, .3, .3, 2), .4)
        wood(.02, .5)
        wood(.45, .4, 190)
    else:
        # Knife and plate.
        for at in (0, .22, .41, .9):
            put(x, at, take("cup", 91, .3, .1, 1), rng.uniform(.3, .5))
            put(x, at, hiss(.09, 2500, 7500, rng) * arch(axis(.09), .09), .1)

    end = int(np.nonzero(np.abs(x) > 1e-4)[0][-1]) + 1
    return hall(x[:end], "tavern", .6, .6)


@sound("cantina_chair", .3, 5, range_=20)
def cantina_chair(rng, i):
    """Somebody moves up, sits down, gets up, puts a boot somewhere."""
    x = np.zeros(int(1.5 * RATE))

    if i < 3:
        s = (.35, .5, .24)[i]
        t = axis(s)
        put(x, 0, creak(rng, s, (230, 190, 280)[i], 2600) * arch(t, s, .4, .4), .6)
        put(x, 0, hiss(s, 180, 2200, rng, -4) * np.clip(1 + .8 * slow_noise(len(t), 38, rng), 0, 2.4) * arch(t, s, .4, .5), .28)
        put(x, s + .04, thump(.3, 115, rng, .2, .05, .5, (150, 1500)), .5)
    elif i == 3:
        put(x, 0, creak(rng, .6, 170, 1800), .5)
    else:
        for at in (0, .42, .86):
            put(x, at, thump(.25, 90, rng, .2, .045, .6, (150, 1500)), rng.uniform(.6, 1))

    end = int(np.nonzero(np.abs(x) > 1e-4)[0][-1]) + 1
    return hall(x[:end], "tavern", .5, .5)


@sound("market_voice", .32, 10, range_=32)
def market_voice(rng, i):
    """Somebody praises what they sell, somebody answers, somebody is called."""
    x = np.zeros(int(3.6 * RATE))
    base = (150, 235, 120, 260, 170, 210, 140, 100, 245, 185)[i] * rng.uniform(.95, 1.05)

    if i % 5 == 0:
        # A long call: two notes, held.
        for at, long, up in ((0, .3, 1.15), (.34, .8, 1.4), (1.2, .25, 1.2), (1.5, .55, 1.05))[:4 if i else 2]:
            t = axis(long)
            put(x, at, far_off(even(throat(curve(t, [(0, base * up * .92), (long * .3, base * up), (long, base * up * .9)]), [(rng.uniform(560, 760), 130, 1), (rng.uniform(1000, 1700), 180, .6), (2700, 350, .25)],
                                          rng, .25, .12, .9) * arch(t, long, .2, .4)), 3200))
    elif i % 5 in (1, 2):
        put(x, 0, phrase(rng, base * 1.15, (4, 7)[i % 5 - 1], 1.0, (1.2, .92)[i % 5 - 1], 3000))
        put(x, 1.5, phrase(rng, base * .8, 4, 1.1, .95, 2000), .5)
    elif i % 5 == 3:
        put(x, 0, phrase(rng, base * 1.2, 2, .75, 1.12, 3400))
    else:
        put(x, 0, phrase(rng, base, 9, 1.25, .95, 2600), .8)

    end = int(np.nonzero(np.abs(x) > 1e-4)[0][-1]) + 1
    return hall(x[:end], "plaza", .5, 1.0)


@sound("market_ware", .32, 10, range_=26)
def market_ware(rng, i):
    """Crates, coins, a knife on a board, a lid, a chain, a sack."""
    x = np.zeros(int(1.8 * RATE))

    if i in (0, 1):
        put(x, 0, thump(.35, (95, 80)[i], rng, .25, .06, .7, (150, 2200)))
        put(x, .02, take("block", (50, 46)[i], .5, None, i), .4)

        if i:
            put(x, .28, thump(.25, 110, rng, .2, .04, .5, (150, 1800)), .5)
    elif i in (2, 3):
        # Coins from one hand into the other.
        for at in np.cumsum(rng.uniform(.03, .13, (5, 9)[i - 2])):
            put(x, at, metal(.25, rng.uniform(2600, 4200), rng, 9, 3, .12, .1) * rng.uniform(.3, .9))
    elif i == 4:
        for k in range(8):
            put(x, k * .135 + rng.normal(0, .01), take("block", 62 + (k % 3) * .6, .5, None, k), rng.uniform(.5, .9))
    elif i == 5:
        put(x, 0, metal(.6, 620, rng, 18, 7, .25, .2) * .5)
        put(x, .11, metal(.4, 640, rng, 18, 7, .15, .2) * .3)
    elif i == 6:
        for at in np.sort(rng.uniform(0, 1.1, 26)):
            put(x, at, metal(.12, rng.uniform(1300, 2300), rng, 8, 4, .05, .1), rng.uniform(.2, .8))
    elif i == 7:
        put(x, 0, grains(.9, 160, rng, 2200, 8500, .003), 1)
        put(x, .5, thump(.3, 80, rng, .2, .06, .4, (100, 900)), .5)
    elif i == 8:
        t = axis(.5)
        put(x, 0, hiss(.5, 200, 3000, rng, -4) * arch(t, .5, .25), .8)
        put(x, .33, hiss(.4, 200, 2600, rng, -4) * arch(axis(.4), .4, .2), .6)
    else:
        put(x, 0, creak(rng, .5, 420, 3500), .6)
        put(x, .55, thump(.25, 130, rng, .2, .04, .5, (200, 2500)), .6)

    end = int(np.nonzero(np.abs(x) > 1e-4)[0][-1]) + 1
    return hall(x[:end], "plaza", .4, .8)


@sound("dock_sound", .42, 12, range_=44)
def dock_sound(rng, i):
    """The work at the dock, one thing at a time."""
    x = np.zeros(int(4.6 * RATE))

    if i < 4:
        # A hammer; nobody strikes twice alike.
        gap, at = (.46, .55, .4, .62)[i], 0.0

        for k in range((5, 3, 6, 2)[i]):
            put(x, at, take("anvil", (57, 55, 59, 53)[i], rng.uniform(.45, .85), 1.2, k), rng.uniform(.6, 1))
            at += gap * rng.uniform(.88, 1.15)
    elif i == 4:
        put(x, 0, creak(rng, 1.9, 480), .8)
    elif i == 5:
        put(x, 0, creak(rng, 1.2, 310), .8)
        put(x, 1.3, thump(.5, 65, rng, .3, .1, .5))
    elif i in (6, 7):
        for at in np.sort(rng.uniform(0, (1.6, .9)[i - 6], (46, 26)[i - 6])):
            put(x, at, metal(.16, rng.uniform(900, 1900), rng, 10, 5, .07, .1), rng.uniform(.2, .9))

        put(x, (1.65, .95)[i - 6], take("clank", (45, 50)[i - 6], .7), .8)
    elif i == 8:
        put(x, 0, thump(.7, 58, rng, .35, .13, .6))
        put(x, .03, take("clank", 41, .7), .5)
    elif i == 9:
        put(x, 0, phrase(rng, 135, 3, .8, 1.1, 1900))
        put(x, 1.5, phrase(rng, 180, 2, .8, .95, 1300), .5)
    elif i == 10:
        put(x, 0, phrase(rng, 215, 2, .7, .92, 2100))
    else:
        for k in range(3):
            put(x, k * .48, thump(.4, 85, rng, .25, .07, .5, (120, 1500)), rng.uniform(.6, 1))

    end = int(np.nonzero(np.abs(x) > 1e-4)[0][-1]) + 1
    return hall(x[:end], "plaza", .6, 1.2)


@sound("child_call", .22, 10, range_=48)
def child_call(rng, i):
    """Children somewhere: a name, a rule of the game, a protest."""
    x = np.zeros(int(3.2 * RATE))
    base = rng.uniform(300, 400)

    if i < 5:
        put(x, 0, phrase(rng, base, (2, 3, 4, 6, 1)[i], (.8, 1.1, 1.25, 1.35, .6)[i], (1.12, .9, 1.2, 1, 1.15)[i], 3000))
    elif i < 8:
        put(x, 0, phrase(rng, base, (3, 2, 5)[i - 5], 1.1, 1.1, 3000))
        put(x, (.8, .55, 1.0)[i - 5], phrase(rng, base * 1.13, (2, 4, 3)[i - 5], 1.2, .95, 2800), .8)
    else:
        put(x, 0, laugh(rng, base * .95), 4)

        if i == 9:
            put(x, .4, laugh(rng, base * 1.1), 3)

    end = int(np.nonzero(np.abs(x) > 1e-4)[0][-1]) + 1
    return hall(shape(np.pad(x[:end], (0, good_size(end + 2000) - end)), chain(low(2600, 1), high(280))), "wide", .7, 1.6)


# --- The harbour's technology --------------------------------------------------------------------------------------------------------------

def relay(rng, high_=1.0):
    """A relay falls: two dry clicks and the little coil under them."""
    x = np.zeros(int(.14 * RATE))
    put(x, .002, metal(.05, 1900 * high_, rng, 12, 5, .010, .3), .8)
    put(x, .014 + rng.uniform(0, .008), metal(.06, 1350 * high_, rng, 14, 6, .016, .3), 1.0)
    put(x, .012, thump(.1, 190, rng, .2, .012, .5, (300, 3000)), .35)
    return x


def servo(rng, s, low_, high_, there=.5):
    """A small motor turns something and stops: its whine follows its speed, its teeth are heard."""
    t = axis(s)
    speed = np.clip(curve(t, [(0, 0), (s * .16, .9), (s * there, 1), (s * .86, .82), (s, 0)]) * (1 + .015 * slow_noise(len(t), 9, rng)), 0, 2)
    f = low_ + (high_ - low_) * speed
    phase = turn(f)
    x = sum(np.sin(2 * np.pi * k * phase + k) * a for k, a in ((1, 1), (2, .5), (3, .32), (5, .15), (8, .10)))
    x += .5 * np.sin(2 * np.pi * phase * .125) * np.sin(2 * np.pi * phase)
    x += hiss(s, 900, 5200, rng, -2) * .22
    return shape(np.pad(x * np.sqrt(np.clip(speed, 0, 1)) * edges(len(t), .02, .05), (0, 4096)), chain(high(180), low(3600, 1)))[:len(t)]


def coded(rng, notes, unit, base, bright=.25):
    """What a machine says to another one: a few short tones of its own scale; no tune."""
    x = np.zeros(int((notes * unit * 1.7 + .3) * RATE))
    steps = np.array([1, 9 / 8, 5 / 4, 3 / 2, 5 / 3, 2, 9 / 4])
    at = .01

    for k in range(notes):
        long = unit * rng.choice([.5, .5, 1, 1.5])
        t = axis(long + .03)
        f = base * rng.choice(steps)
        glide = 1 + (rng.choice([0, 0, .06, -.05]) * t / long)
        tone = sine(f * glide) + bright * sine(2.003 * f * glide) + bright * .5 * np.sign(sine(f * glide)) * .4
        put(x, at, tone * edges(len(t), .004, .018) * rng.uniform(.6, 1))
        at += long + unit * rng.choice([.12, .12, .5])

    return x[:int((at + .15) * RATE)]


def static(rng, s, cut=.5):
    """An open channel: noise that comes and goes, crackling."""
    x = hiss(s, 500, 4200, rng, -1) * np.clip(.45 + .35 * slow_noise(int(round(s * RATE)), 3, rng), .08, 1.3)
    return x * cut + grains(s, 16 * s, rng, 1200, 4200, .0015) * .5


@sound("tech_hum", loop=26.0, loud=-34, range_=14)
def tech_hum(rng, i):
    """A transformer that nobody has serviced for years: its load wanders, sometimes something in it lets go."""
    s = 26.0
    a = shape(engine(s, 50, rng, 9, .75, .02, 0, (400, 1600, .03)), low(700, 1))
    b = shape(engine(s, 100.4, rng, 7, .9, .03, 0, (900, 2400, .05)), chain(high(90), low(1100, 1)))
    x = a * (.55 + .2 * drift(s, 5, rng)) + b * (.4 + .3 * drift(s, 7, rng))

    for at, h in ((4.3, 1.0), (4.9, 1.1), (15.7, .9), (22.1, 1.0)):
        around(x, at, relay(rng, h) * .5)

    around(x, 10.6, hiss(1.7, 700, 3800, rng, -2) * arch(axis(1.7), 1.7, .15, .8) * .22)
    return x


@sound("tech_light", loop=22.0, loud=-38, range_=10)
def tech_light(rng, i):
    """A picture of light: very thin, a breath with a few high tones in it that never stand still."""
    s = 22.0
    t = axis(s)
    x = hiss(s, 1800, 5200, rng, -2, True) * (.10 + .05 * drift(s, 9, rng))

    for f, level, k in ((311.1, .5, 4), (466.6, .35, 6), (623.4, .25, 9), (933.1, .16, 11), (1246.5, .07, 14)):
        f = round(f * s) / s
        x += np.sin(2 * np.pi * f * t + .8 * drift(s, 5, rng)) * level * (.45 + .45 * drift(s, k, rng)) * .45

    for at in (6.2, 6.29, 17.4):
        around(x, at, grains(.12, 9, rng, 2500, 6000, .002) * .25)

    return x


@sound("tech_mast", loop=24.0, loud=-33, range_=24)
def tech_mast(rng, i):
    """Wind in stays, rods and dishes: thin tones that come and go with the gusts, a loose thing that taps."""
    s = 24.0
    gust = np.clip(.45 + .5 * drift(s, 7, rng), .05, 1.2)
    x = hiss(s, 260, 1500, rng, -4, True) * gust * .35

    for f, width in ((388, 9), (521, 11), (702, 14), (1046, 22)):
        x += hiss(s, f - width, f + width, rng, 0, True) * np.clip(gust - .35 + .4 * drift(s, 8, rng), 0, 1) ** 1.6 * .28

    for at in (3.1, 3.42, 3.7, 12.9, 13.3, 19.6):
        around(x, at, metal(.4, 820 * rng.uniform(.97, 1.03), rng, 14, 6, .09, .3) * rng.uniform(.05, .13))

    return x


@sound("tech_drives", loop=30.0, loud=-32, range_=64)
def tech_drives(rng, i):
    """Ships' drives somewhere over the docks and behind the roofs: one idles, one runs up and is throttled again."""
    s = 30.0
    t = axis(s)
    x = shape(engine(s, 41, rng, 12, .8, .3, 0, (120, 900, .5)), low(420, 1)) * (.5 + .2 * drift(s, 4, rng))
    up = np.clip(np.sin(np.pi * np.clip((t - 9) / 14, 0, 1)), 0, 1) ** 1.5
    f = 118 * (1 + .22 * up)
    second = sum(np.sin(2 * np.pi * k * turn(f) + k) * k ** -1.0 for k in range(1, 9))
    x += shape(second * up, low(620, 1)) * .22 + hiss(s, 200, 1300, rng, -3, True) * up * .16
    return hall_loop(x, "plaza", .5)


@sound("tech_relay", .34, 3, range_=12)
def tech_relay(rng, i):
    x = np.zeros(int(.9 * RATE))

    for at in ((.01,), (.01, .22), (.01, .13, .52))[i]:
        put(x, at, relay(rng, (1.0, .9, 1.12)[i]), rng.uniform(.7, 1))

    return hall(x, "metal", .12, .3)


@sound("tech_servo", .3, 3, range_=20)
def tech_servo(rng, i):
    s = (1.3, .8, 1.9)[i]
    x = np.zeros(int((s + .9) * RATE))
    put(x, .02, relay(rng), .3)
    put(x, .06, servo(rng, s, (120, 160, 95)[i], (430, 560, 340)[i]))

    if i == 1:
        put(x, s + .14, servo(rng, .45, 150, 500), .8)

    put(x, s + .1, thump(.2, 150, rng, .2, .03, .5, (200, 2500)), .5)
    return hall(x, "plaza", .16, .4)


@sound("tech_code", .26, 5, range_=12)
def tech_code(rng, i):
    return hall(shape(coded(rng, (3, 5, 2, 7, 4)[i], (.09, .06, .14, .05, .075)[i], (620, 830, 520, 740, 990)[i]), chain(high(300), low(3400, 1))), "metal", .14, .35)


@sound("tech_vent", .3, 2, range_=20)
def tech_vent(rng, i):
    """A valve lets off what is too much."""
    s = (1.8, 1.2)[i]
    t = axis(s)
    x = hiss(s, 600, 6500, rng, -2) * arch(t, s, .06, .9) + hiss(s, 120, 500, rng, -2) * arch(t, s, .1, 1.2) * .4
    put(x, 0, relay(rng, .8), .6)
    return hall(x, "plaza", .2, .5)


@sound("tech_holo", .34, range_=12)
def tech_holo(rng, i):
    """The picture falls into itself and another one stands up."""
    s = 1.0
    t = axis(s)
    down = curve(t, [(0, 1250), (.3, 330), (.34, 300), (.75, 940), (1, 960)])
    level = curve(t, [(0, .0), (.04, 1), (.28, .5), (.33, .1), (.5, .7), (.8, .4), (1, 0)])
    x = (sine(down) + .5 * sine(down * 1.503) + .2 * sine(down * 2.01)) * level * .4 + hiss(s, 1500, 6500, rng, -2) * level * .25
    put(x, .01, relay(rng, 1.2), .5)
    return hall(x, "metal", .2, .5)


@sound("tech_ring", .4, range_=16)
def tech_ring(rng, i):
    """A bell beside a door: a buzz in two notes, as such bells are when the salt has got into them."""
    x = np.zeros(int(1.5 * RATE))

    for at, f, long in ((.02, 466, .32), (.42, 370, .48)):
        t = axis(long)
        tone = np.sign(sine(f, len(t))) * .3 + sine(f, len(t)) + .4 * sine(f * 2.01, len(t))
        put(x, at, tone * (.75 + .25 * np.sign(np.sin(2 * np.pi * 47 * t))) * edges(len(t), .004, .05))

    return hall(shape(x, chain(high(250), low(2800, 1))), "room", .22, .5)


@sound("tech_answer", .36, 3, range_=12)
def tech_answer(rng, i):
    """Somebody behind the door says something into a bad speaker."""
    base = (128, 205, 165)[i]
    words = babble(rng, base, (6, 8, 5)[i], 1.0, 1.05)
    s = len(words) / RATE + .5
    x = static(rng, s, .10)
    put(x, 0, relay(rng), .7)
    put(x, .16, saturate(words * .5, .5), 1.0)
    put(x, s - .16, relay(rng, .9), .7)
    return hall(shape(np.pad(x, (0, 4096)), chain(high(420), low(2700, 2))), "metal", .15, .3)


@sound("tech_radio", .4, 3, range_=16)
def tech_radio(rng, i):
    """The harbour's own channel: somebody looks for it, somebody speaks, tones that say it is over."""
    s = 5.4
    t = axis(s)
    x = static(rng, s, .22) * curve(t, [(0, .2), (.15, 1.5), (.8, 1.1), (1.0, .4), (4.5, .4), (4.7, 1.1), (5.4, 0)])
    whistle_ = curve(t, [(0, 900), (.35, 2100), (.7, 640), (.95, 1000), (s, 1000)])
    x += sine(whistle_) * curve(t, [(0, 0), (.1, .22), (.85, .16), (1.0, 0), (s, 0)])
    at = 1.05

    for syllables in ((7, 5), (5, 9), (8, 4))[i]:
        words = saturate(babble(rng, (118, 190, 142)[i], syllables, 1.0, 1.15) * .5, .6)
        put(x, at, words, .85)
        at += len(words) / RATE + .22

    put(x, min(at + .05, 4.2), coded(rng, 3, .08, 780), .35)
    put(x, 0, relay(rng), .7)
    return hall(shape(np.pad(x, (0, 4096)), chain(high(380), low(3000, 2)))[:len(t)] * edges(len(t), .003, .2), "metal", .10, .3)


@sound("tech_vend", .5, range_=16)
def tech_vend(rng, i):
    """A coin, a motor that thinks about it, something falls into the tray."""
    x = np.zeros(int(3.0 * RATE))
    put(x, .02, metal(.5, 2600, rng, 10, 4, .12, .2), .35)
    put(x, .16, metal(.3, 2100, rng, 10, 4, .08, .2), .25)
    put(x, .4, relay(rng), .5)
    put(x, .48, servo(rng, 1.15, 110, 330), .55)
    put(x, 1.72, thump(.4, 120, rng, .3, .05, .7, (200, 3000)), .9)
    put(x, 1.73, metal(.5, 640, rng, 26, 9, .10, .2), .5)
    put(x, 1.93, metal(.4, 720, rng, 22, 9, .07, .2), .25)
    return hall(x, "room", .16, .4)


@sound("tech_tap", .4, range_=12)
def tech_tap(rng, i):
    """Water runs from a tank into a cup."""
    s = 2.0
    t = axis(s)
    x = hiss(s, 700, 5200, rng, -2) * curve(t, [(0, 0), (.12, .8), (1.3, .7), (1.5, .12), (1.7, 0), (s, 0)]) * .35

    for k in range(46):
        # Bubbles, higher as the cup fills.
        at = .12 + 1.25 * rng.random()
        f = rng.uniform(420, 700) * (1 + .9 * (at / 1.4))
        u = axis(.05)
        put(x, at, np.sin(2 * np.pi * (f * u + 1800 * u ** 2)) * np.exp(-u / .011) * edges(len(u), .001, .01), rng.uniform(.15, .55))

    for at, f in ((1.62, 900), (1.84, 1050)):
        u = axis(.09)
        put(x, at, np.sin(2 * np.pi * (f * u + 2600 * u ** 2)) * np.exp(-u / .018), .5)

    put(x, .01, relay(rng, .7), .4)
    return hall(x, "room", .16, .4)


# --- The Force, stones, silence --------------------------------------------------------------------------------------------------------

@sound("force_echo", .5, range_=20)
def force_echo(rng, i):
    """A place remembers: a breath backwards, and three notes of the song arrive before they are played."""
    s = 2.6
    t = axis(s)
    back = sum(np.pad(take("cup", p, .6, 1.8, k), (0, int(.1 * RATE)))[:int(1.7 * RATE)] for k, p in enumerate((69, 74, 81)))[::-1]
    x = np.zeros(len(t))
    put(x, 0, back * np.linspace(0, 1, len(back)) ** 1.5, .5)
    x += moving(hiss(s, 200, 6000, rng, -3), lambda a, f: 1 / (1 + (np.log2(np.maximum(f, 20) / (400 + 2400 * np.clip(a / 1.7, 0, 1) ** 2)) * 2.2) ** 4)) * np.where(t < 1.7, (t / 1.7) ** 2, np.exp(-(t - 1.7) / .15)) * .35
    put(x, 1.7, take("handpan", 62, .6), .4)
    return hall(x, "cathedral", .5, 1.6)


@sound("echo_loop", loop=8.0, loud=-29, range_=14)
def echo_loop(rng, i):
    s = 8.0
    t = axis(s)
    x = hiss(s, 500, 3000, rng, -3, True) * np.clip(drift(s, 9, rng), 0, 1) * .25

    for k, p in enumerate((62, 69, 74, 77)):
        f = round(float(hz(p)) * s) / s
        x += np.sin(2 * np.pi * f * t) * np.clip(np.sin(2 * np.pi * (t / s * (1 + k % 2) + k * .27)), 0, 1) ** 2 * .3

    return hall_loop(x, "cathedral", .7)


def force_wave(rng, s, up, points, body, drop, tail="hall"):
    t = axis(s)
    x = moving(hiss(s, 60, 7000, rng, -3), lambda a, f: 1 / (1 + (np.log2(np.maximum(f, 20) / np.interp(a, [p[0] for p in points], [p[1] for p in points])) / 1.1) ** 4))
    level = np.where(t < up, (t / up) ** 2, np.exp(-(t - up) / (s * .2)))
    low_ = sine(curve(t, [(0, body[0]), (up, body[1]), (s, body[2])])) * level
    return hall((x + low_ * .9) * level, tail, .3, .6) + 0 * drop


@sound("force_push", .6, 2, range_=32)
def force_push(rng, i):
    x = force_wave(rng, 1.2, .07, [(0, 300), (.07, 1500), (.5, 380), (1.2, 150)], (70, 105, 38), 0)
    put(x, .06, thump(.6, 52, rng, .8, .14, .5), .9)
    return x


@sound("force_pull", .55, 2, range_=32)
def force_pull(rng, i):
    return force_wave(rng, 1.2, .62, [(0, 180), (.6, 1700), (.75, 500), (1.2, 200)], (45, 120, 70), 0)


@sound("force_leap", .55, 2, range_=24)
def force_leap(rng, i):
    x = force_wave(rng, 1.3, .16, [(0, 250), (.16, 700), (.8, 2600), (1.3, 1800)], (60, 90, 190), 0)
    put(x, .1, take("handpan", 69, .5), .18)
    return x


@sound("force_lamplight", .6, range_=32, subtitle=True)
def force_lamplight(rng, i):
    """The blade held up: warm, and everything out there takes a step back."""
    s = 2.8
    t = axis(s)
    x = sum(sine(float(hz(p)) * (1 + .002 * slow_noise(len(t), 3, rng))) * g for p, g in ((50, .5), (57, .5), (62, .6), (66, .45), (69, .5), (74, .3), (78, .2)))
    x = x * np.where(t < .5, rise(t, .5), np.exp(-(t - .5) / .8))
    x += moving(hiss(s, 200, 9000, rng, -2), lambda a, f: 1 / (1 + (f / (500 + 7000 * np.clip(a / .45, 0, 1) ** 2 * np.exp(-np.clip(a - .5, 0, 9) / .5))) ** 3)) * np.where(t < .5, (t / .5) ** 2, np.exp(-(t - .5) / .5)) * .7
    return hall(x, "cathedral", .4, 1.2)


@sound("force_catch", .95, range_=40)
def force_catch(rng, i):
    """A hand goes out, and tons of stone that were falling stop: the air is drawn in, everything lands at once on nothing, and hums."""
    s = 3.4
    t = axis(s)
    at = .30
    # The air goes there first ...
    x = moving(hiss(s, 60, 8000, rng, -3), lambda a, f: 1 / (1 + (np.log2(np.maximum(f, 20) / np.interp(a, [0, at, at + .12, 1.4, s], [160, 2400, 420, 190, 120])) / 1.0) ** 4)) \
        * np.where(t < at, (t / at) ** 2.4, np.exp(-(t - at) / .42)) * 1.1
    # ... then the weight comes down on it, soft, but with everything it has, and the hand gives a little.
    put(x, at, np.sin(2 * np.pi * turn(curve(axis(2.6), [(0, 74), (.12, 41), (.8, 33), (2.6, 36)]))) * np.exp(-axis(2.6) / .7), 1.3)
    put(x, at, thump(1.2, 44, rng, .7, .3, .35), .7)
    # Tones under strain, a little apart from each other, so that they beat.
    strain = np.clip((t - at) / .25, 0, 1) * np.exp(-np.clip(t - at - 1.4, 0, 9) / .7) * (1 + .22 * slow_noise(len(t), 9, rng))
    x += sum(sine(np.full(len(t), f)) * g for f, g in ((73.4, .5), (74.6, .4), (110.0, .28), (147.6, .16), (220.6, .07))) * strain * .5

    # Grit runs off the stone.
    for k in range(26):
        put(x, at + .08 + 1.9 * rng.uniform(0, 1) ** 1.6, hiss(.05, 900 + 2600 * rng.uniform(), 7000, rng, -2) * np.exp(-axis(.05) / .010), .10 + .16 * rng.uniform())

    return hall(saturate(x, .7), "cathedral", .22, 1.0)


@sound("force_hold", loop=6.0, loud=-24, range_=20)
def force_hold(rng, i):
    """What the hand holds up without touching it: a low, trembling hum, and air that streams round it."""
    s = 6.0
    t = axis(s)
    x = np.zeros(len(t))

    for f, g in ((55.0, .34), (82.5, .30), (110.0, .42), (110.0 + 1 / 1.5, .36), (165.0, .30), (220.0, .20), (220.0 + 5 / 6, .18), (330.0, .09), (440.5, .04)):
        f = round(f * s) / s
        x += np.sin(2 * np.pi * f * t) * g

    x *= 1 + .16 * np.sin(2 * np.pi * t * 7) + .10 * np.sin(2 * np.pi * t * 11 + 1.0)
    x += hiss(s, 220, 1700, rng, -3, True) * np.clip(drift(s, 7, rng), 0, 1) * .55
    return hall_loop(x * .8, "hall", .3)


@sound("force_fail", .4, range_=12)
def force_fail(rng, i):
    return force_wave(rng, .6, .12, [(0, 300), (.12, 700), (.6, 120)], (80, 95, 45), 0, "room")


STONES = (50, 53, 55, 57, 60)


def stone(rng, midi, s=5.0, wrong=False):
    """A pillar answers: struck stone, then a voice of the same pitch grows out of it."""
    t = axis(s)
    f = float(hz(midi))
    pitch = np.full(len(t), f) * (1 + .003 * np.sin(2 * np.pi * 3.2 * t))
    voice = throat(pitch, [(330, 90, 1), (620, 110, .7), (1150, 200, .3), (2300, 400, .1)], rng, .05, .1, .9)
    x = voice / np.abs(voice).max() * np.where(t < .5, rise(t, .5), np.exp(-(t - .5) / 1.3)) * .6

    if wrong:
        x += .5 * throat(pitch * 1.066, [(350, 90, 1), (700, 130, .7), (1300, 250, .3)], rng, .5, .1, .8) / 3 * np.exp(-t / .8)

    put(x, 0, take("stone_bar", midi + 12, .8), .5)
    put(x, 0, take("cup", midi + 24, .5), .15)
    return hall(x, "deep", .5, 2.5)


for number_, pitch_ in enumerate(STONES):
    ALL[f"stone_{number_ + 1}"] = dict(make=(lambda p: lambda rng, i: stone(rng, p))(pitch_), peak=.6, takes=1, loop=0, loud=None, range=64, subtitle=True, quality=4, wide=False)


@sound("stone_wrong", .6, range_=48, subtitle=True)
def stone_wrong(rng, i):
    return stone(rng, 51, 3.0, True)


@sound("door_stone", .75, range_=48, subtitle=True)
def door_stone(rng, i):
    s = 4.2
    t = axis(s)
    grind = hiss(s, 45, 900, rng, -3) * np.clip(.7 + .5 * slow_noise(len(t), 18, rng), 0, 2) * curve(t, [(0, 0), (.3, 1), (3.2, .9), (3.6, 0), (s, 0)])
    x = grind + grains(s, 420, rng, 700, 4500, .004, lambda r: r.uniform(.05, .85)) * .35
    put(x, 3.45, thump(.75, 40, rng, .5, .2, .6))
    return hall(x, "cathedral", .4, 1.4)


def pillar(rng, up):
    s = 3.4
    t = axis(s)
    x = hiss(s, 40, 700, rng, -3) * np.clip(.7 + .4 * slow_noise(len(t), 14, rng), 0, 2) * arch(t, s, .45) * .8
    f = curve(t, [(0, 73.4 if up else 110), (s, 110 if up else 65.4)])
    x += throat(f, [(300, 90, 1), (600, 120, .6), (1200, 240, .2)], rng, .1, .1) / 3 * arch(t, s, .5)
    put(x, 2.9 if up else .05, thump(.5, 44, rng, .5, .16, .5), .8)
    return hall(x, "deep", .4, 1.6)


@sound("pillar_rise", .7, range_=48)
def pillar_rise(rng, i):
    return pillar(rng, True)


@sound("pillar_sink", .7, range_=48)
def pillar_sink(rng, i):
    return pillar(rng, False)


@sound("choir_awake", .75, range_=192, subtitle=True, quality=3)
def choir_awake(rng, i):
    """All of them, one after the other, and then together."""
    s = 11.0
    t = axis(s)
    x = np.zeros(len(t))

    for k, midi in enumerate((38, 45, 50, 53, 55, 57, 60, 62, 69)):
        f = float(hz(midi)) * (1 + .003 * slow_noise(len(t), 1.5, rng))
        level = rise(t - .55 * k, 2.2) * np.where(t < 8, 1, np.exp(-(t - 8) / 1.1))
        x += throat(f, [(curve(t, [(0, 300), (6, 620), (11, 400)]), 110, 1), (1100, 220, .5), (2500, 450, .15)], rng, .04, .12, .9) * level * (.35 if midi > 50 else .5)

    return hall(x, "deep", .6, 3.0)


@sound("silence_on", .7, range_=64, subtitle=True)
def silence_on(rng, i):
    """All sound is pulled into one point. What follows it is nothing."""
    s = 2.4
    t = axis(s)
    up = np.clip(t / 2.0, 0, 1)
    x = moving(hiss(s, 80, 9000, rng, -2), lambda a, f: 1 / (1 + (np.log2(np.maximum(f, 20) / (120 * 2 ** (6 * np.clip(a / 2.0, 0, 1) ** 1.5))) / .8) ** 4)) * up ** 3
    x += sine(curve(t, [(0, 60), (2.0, 990)])) * up ** 3 * .5
    return x * np.where(t < 2.0, 1, np.exp(-(t - 2.0) / .004))


@sound("silence_off", .7, range_=64, subtitle=True)
def silence_off(rng, i):
    s = 3.0
    t = axis(s)
    x = thump(s, 36, rng, .9, .5, .5, (50, 900))
    x += moving(hiss(s, 60, 9000, rng, -3), lambda a, f: 1 / (1 + (f / (250 + 6000 * np.exp(-a / .35))) ** 3)) * np.exp(-t / .6) * .9
    return hall(x, "deep", .4, 1.5)


@sound("quake", loud=-18, range_=96, subtitle=True, quality=3)
def quake(rng, i):
    s = 6.5
    t = axis(s)
    x = hiss(s, 22, 180, rng, -1) * np.clip(.8 + .5 * slow_noise(len(t), 7, rng), 0, 2) + hiss(s, 150, 900, rng, -4) * np.clip(slow_noise(len(t), 9, rng), 0, 2) * .4
    x = x * arch(t, s, .35) + grains(s, 300, rng, 500, 3500, .005, lambda r: r.beta(2, 2.5)) * .3
    return hall(x, "deep", .3, 1.0)


# --- The hand of the game --------------------------------------------------------------------------------------------------------------------

def notes_(spec, seconds, room_="room", wet=.2):
    x = np.zeros(int(seconds * RATE))

    for kind, at, midi, gain in spec:
        put(x, at, take(kind, midi, .75, None, int(at * 100) % 4), gain)

    return hall(x * edges(len(x), .0005, seconds * .4), room_, wet, .3)


@sound("fail", .5)
def fail(rng, i):
    t = axis(2.6)
    x = notes_((("piano", 0, 50, .7), ("piano", .02, 57, .5), ("piano", .42, 56, .6), ("piano", .44, 44, .6)), 2.6, "hall", .4)
    return x


@sound("ui_note", .32)
def ui_note(rng, i):
    """Paper, and a tap of the pencil."""
    s = .45
    t = axis(s)
    x = hiss(s, 1500, 9000, rng, -2) * (np.exp(-((t - .06) / .03) ** 2) + .7 * np.exp(-((t - .17) / .04) ** 2)) * np.clip(1 + .6 * slow_noise(len(t), 60, rng), 0, 2) * .3
    put(x, .27, take("block", 74, .5, None, 1), .5)
    return x


@sound("ui_item", .34)
def ui_item(rng, i):
    return notes_((("handpan", 0, 69, .8), ("handpan", .085, 74, .8), ("cup", .085, 86, .15)), 1.0)


@sound("ui_coin", .34, 2)
def ui_coin(rng, i):
    return notes_((("glock", 0, 88 + i, .5), ("glock", .06, 93 + i, .6), ("jingle", .0, 60, .15)), .7)


@sound("ui_skill", .42)
def ui_skill(rng, i):
    return notes_((("handpan", 0, 62, .8), ("handpan", .13, 69, .8), ("handpan", .26, 74, .9), ("cup", .39, 81, .4), ("clear_bell", .39, 62, .4)), 2.6, "cathedral", .5)


@sound("ui_open", .26)
def ui_open(rng, i):
    t = axis(.3)
    return hiss(.3, 400, 4000, rng, -3) * arch(t, .3, .3) * .25 + np.pad(take("block", 67, .5, None, 1), (0, len(t)))[:len(t)] * .6


@sound("ui_close", .26)
def ui_close(rng, i):
    t = axis(.25)
    return hiss(.25, 300, 2500, rng, -3) * arch(t, .25, .2) * .25 + np.pad(take("block", 60, .5, None, 1), (0, len(t)))[:len(t)] * .6


@sound("ui_tick", .18)
def ui_tick(rng, i):
    return take("tick", 50, .6, None, 1)


@sound("game_ok", .34, 2)
def game_ok(rng, i):
    return notes_((("celesta", 0, 74 + 2 * i, .8), ("celesta", .07, 81 + 2 * i, .7)), .9)


@sound("game_bad", .32)
def game_bad(rng, i):
    return notes_((("marimba", 0, 51, .9), ("marimba", .09, 50, .9), ("clank", 0, 50, .12)), .6)


@sound("game_done", .42)
def game_done(rng, i):
    return notes_((("celesta", 0, 69, .7), ("celesta", .1, 74, .7), ("celesta", .2, 78, .7), ("celesta", .3, 81, .8), ("handpan", .3, 62, .6), ("handpan", .3, 69, .5)), 2.2, "hall", .4)


@sound("race_count", .4)
def race_count(rng, i):
    return notes_((("handpan", 0, 57, .8), ("block", 0, 62, .5), ("doum", 0, 40, .4)), .9)


@sound("race_go", .5)
def race_go(rng, i):
    return notes_((("handpan", 0, 69, .8), ("handpan", 0, 76, .7), ("glock", 0, 88, .3), ("block", 0, 74, .5), ("crash", 0, 60, .25)), 1.8, "hall", .3)


@sound("race_gate", .34)
def race_gate(rng, i):
    return notes_((("celesta", 0, 76, .8), ("celesta", .055, 83, .8), ("glock", .055, 95, .15)), .9)


@sound("race_won", .5)
def race_won(rng, i):
    return notes_((("dulcimer", 0, 62, .7), ("dulcimer", .13, 66, .7), ("dulcimer", .26, 69, .8), ("dulcimer", .39, 74, 1), ("handpan", .39, 62, .7), ("handpan", .39, 69, .6),
                   ("jingle", .39, 60, .3), ("clap", .39, 60, .3), ("dulcimer", .65, 71, .7), ("dulcimer", .78, 74, 1), ("dulcimer", .78, 78, .8), ("handpan", .78, 62, .8),
                   ("jingle", .78, 60, .3), ("clap", .78, 60, .3)), 3.0, "hall", .35)


@sound("race_done", .42)
def race_done(rng, i):
    return notes_((("dulcimer", 0, 69, .8), ("dulcimer", .16, 66, .7), ("dulcimer", .32, 64, .8), ("handpan", .32, 57, .6)), 2.2, "hall", .35)


@sound("speeder_throw", .5, range_=32)
def speeder_throw(rng, i):
    """Something heavy leaves a hand at full speed."""
    s = .7
    t = axis(s)
    x = moving(hiss(s, 150, 6000, rng, -3), lambda a, f: 1 / (1 + (np.log2(np.maximum(f, 20) / np.interp(a, [0, .12, .5], [350, 1500, 260])) / .9) ** 4)) * arch(t, s, .22)
    put(x, 0, take("clank", 58, .5, None, 1), .25)
    return x


# --- Fights and machines -----------------------------------------------------------------------------------------------------------------------------

@sound("shield_hit", .65, 3, range_=24)
def shield_hit(rng, i):
    x = metal(.9, (260, 300, 235)[i], rng, 26, 9, .14, .1) + thump(.9, 95, rng, .4, .05, .5, (300, 5000)) * .8
    return hall(x, "room", .25, .3)


@sound("arc_hammer", .7, 2, range_=48)
def arc_hammer(rng, i):
    s = 1.6
    t = axis(s)
    x = thump(s, 44, rng, 1.0, .2, .8, (100, 3000)) + metal(s, 120, rng, 30, 14, .4) * .4
    return hall(x + spark(rng, s) * np.exp(-t / .3) * .7, "plaza", .3, .5)


def spark(rng, s, loop=False):
    """A live arc: mains hum torn into strips."""
    n = int(round(s * RATE))
    t = axis(s)
    f = 100.0 if not loop else round(100 * s) / s
    buzz = np.sign(np.sin(2 * np.pi * f * t)) * .4 + np.sign(np.sin(2 * np.pi * f * 2 * t)) * .3
    torn = np.clip(noise(n if loop else good_size(n), 15, 140, rng)[:n], -1, 3) + 1
    return shape(buzz * torn + hiss(s, 1500, 9000, rng, 0, loop) * torn ** 2 * .3, chain(high(180, 1), low(8000, 1))) if loop else (
        buzz * torn + hiss(s, 1500, 9000, rng) * torn ** 2 * .3)


@sound("arc_charge", .6, range_=40, subtitle=True)
def arc_charge(rng, i):
    s = 1.5
    t = axis(s)
    up = np.clip(t / 1.4, 0, 1)
    x = sum(np.sin(2 * np.pi * k * turn(curve(t, [(0, 90), (1.4, 420), (s, 430)]))) / k for k in range(1, 12)) * up ** 1.5 * .5
    return (x + spark(rng, s) * up ** 2 * .5) * edges(len(t), .02, .06)


@sound("magnet_loop", loop=4.0, loud=-23, range_=40)
def magnet_loop(rng, i):
    return engine(4.0, 50, rng, 18, .55, .06, 6.0, (800, 3000, .06)) + spark(rng, 4.0, True) * .06


@sound("coupling_burst", .7, range_=64, subtitle=True)
def coupling_burst(rng, i):
    s = 2.2
    t = axis(s)
    x = thump(s, 50, rng, 1.0, .18, 1.0, (100, 6000)) + spark(rng, s) * np.exp(-t / .5) * .8 + hiss(s, 1500, 10000, rng) * fall(t, .5, .1) * .25
    return hall(x + grains(s, 160, rng, 2500, 9000, .008, lambda r: r.beta(1.3, 4)) * .4, "plaza", .3, .6)


@sound("probe_hum", loop=4.0, loud=-28, range_=20)
def probe_hum(rng, i):
    s = 4.0
    t = axis(s)
    return engine(s, 132, rng, 7, 1.1, .12, 3.0, (900, 3500, .08)) + np.sin(2 * np.pi * 1320 * t + 3 * np.sin(2 * np.pi * 2 * t / s)) * .05


# --- Droids at their work: all of it small and close, nothing one hears across the street ------------------------------------

@sound("machine_roll", loop=4.0, loud=-31, range_=12)
def machine_roll(rng, i):
    """Rubber on stone, a small motor over it."""
    s = 4.0
    t = axis(s)
    road = hiss(s, 60, 420, rng, -3, True) * (.75 + .25 * drift(s, 9, rng)) + hiss(s, 900, 2600, rng, -4, True) * .1
    tread = np.clip(np.sin(2 * np.pi * 11 * t), 0, 1) ** 3 * hiss(s, 200, 900, rng, -2, True) * .3
    return road * .7 + tread + engine(s, 176, rng, 6, 1.4, .08, 2.0, (900, 2600, .05)) * .32


@sound("machine_fan", loop=4.0, loud=-32, range_=12)
def machine_fan(rng, i):
    """Four little fans that hold something up."""
    s = 4.0
    t = axis(s)
    air_ = hiss(s, 260, 1900, rng, -3, True) * (.8 + .2 * np.sin(2 * np.pi * 23 * t))
    return air_ * .8 + engine(s, 208, rng, 5, 1.5, .1, 3.0, (800, 2400, .06)) * .4 + engine(s, 211, rng, 4, 1.5, .1, 1.0, (800, 2400, .03)) * .3


@sound("machine_brush", loop=3.0, loud=-31, range_=12)
def machine_brush(rng, i):
    """Bristles round and round on wet stone."""
    s = 3.0
    t = axis(s)
    x = np.zeros(len(t))

    for speed, phase, level in ((3, 0, 1), (4, .4, .8)):
        x += hiss(s, 1100, 6500, rng, -3, True) * (.25 + .75 * np.clip(np.sin(2 * np.pi * (speed * t + phase)), 0, 1) ** 1.5) * level

    return x * .7 + hiss(s, 300, 900, rng, -2, True) * .2 * (.6 + .4 * drift(s, 7, rng))


@sound("machine_servo", .22, 4, range_=10)
def machine_servo(rng, i):
    """A joint that turns a little and stops."""
    s = (.34, .5, .26, .62)[i]
    t = axis(s + .08)
    top = (540, 460, 640, 400)[i]
    way = arch(t, s, .4, .5)
    f = top * (.62 + .38 * way)
    x = (np.sin(2 * np.pi * turn(f)) + .45 * np.sin(4 * np.pi * turn(f) + 1) + .25 * np.sin(6 * np.pi * turn(f))) * way
    x += hiss(s + .08, 1500, 5200, rng, -2) * way * .16
    put(x, s - .02, take("tick", 80 + 3 * i, .5, None, i), .4)
    return shape(x, low(5200)) * edges(len(t), .008, .05)


@sound("machine_chirp", .2, 6, range_=14)
def machine_chirp(rng, i):
    """What a droid says to itself: two to five small tones, each droid at its own height."""
    words = [[(620, .07), (930, .1)], [(880, .05), (880, .05), (700, .12)], [(520, .16)], [(740, .05), (980, .05), (1240, .05), (980, .12)],
             [(1040, .09), (690, .14)], [(580, .05), (0, .05), (580, .05), (0, .05), (870, .11)]][i]
    x = np.zeros(int((sum(b for _, b in words) + .2) * RATE))
    at = .01

    for f, long in words:
        if f:
            t = axis(long + .02)
            bend = f * (1 + .06 * np.sin(np.pi * t / long) * rng.choice([-1, 1]))
            tone = np.sin(2 * np.pi * turn(bend) + .9 * np.sin(4 * np.pi * turn(bend))) * edges(len(t), .006, .03)
            put(x, at, tone, rng.uniform(.8, 1))

        at += long + .012

    return hall(shape(x, low(4200)), "room", .12, .25)


@sound("machine_lift", .26, 2, range_=14)
def machine_lift(rng, i):
    """Oil that pushes a mast up; the chain runs with it."""
    s = (1.9, 1.5)[i]
    t = axis(s)
    way = rise(t, .2) * (1 - rise(t - s + .25, .2))
    f = curve(t, [(0, 92), (.3, 118), (s - .3, 126 - 34 * i), (s, 84)])
    x = np.zeros(len(t))

    for k in range(1, 7):
        x += np.sin(2 * np.pi * k * turn(f) + rng.uniform(0, 6)) * k ** -1.1

    x = x * way * .4 + hiss(s, 700, 3600, rng, -3) * way * .3

    for at in np.arange(.25, s - .25, .085):
        put(x, at + rng.uniform(0, .01), take("tick", 70, .4, None, int(at * 40)), .16)

    put(x, s - .2, take("clank", 58, .4, None, i), .35)
    return hall(x * edges(len(t), .02, .08), "room", .1, .25)


@sound("machine_winch", .26, 2, range_=14)
def machine_winch(rng, i):
    """A thin wire runs off a drum, a magnet bites."""
    s = (1.7, 1.4)[i]
    t = axis(s)
    way = rise(t, .1) * (1 - rise(t - s + .45, .12))
    x = np.zeros(len(t))

    for at in np.arange(.06, s - .45, .052 - .008 * i):
        put(x, at, take("tick", 64 + 2 * (int(at * 50) % 2), .5, None, int(at * 31)), .4)

    x += (np.sin(2 * np.pi * turn(curve(t, [(0, 210), (.4, 330), (s, 250)]))) * .25 + hiss(s, 900, 3000, rng, -3) * .16) * way
    put(x, s - .4, take("clank", 66, .6, None, 3 + i), .6)
    return hall(x * edges(len(t), .01, .15), "room", .12, .3)


@sound("machine_tap", .16, 4, range_=10)
def machine_tap(rng, i):
    """A foot with a rubber cup, a little joint after it."""
    x = np.zeros(int(.3 * RATE))
    put(x, 0, take("block", 48 + 2 * i, .5, None, i), .5)
    put(x, .012, take("tick", 62 + i, .4, None, i + 2), .35)
    t = axis(.3)
    return shape(x + hiss(.3, 200, 900, rng, -2) * np.exp(-t / .03) * .25, low(3600))


@sound("rifle_ready", .5, 2, range_=22)
def rifle_ready(rng, i):
    """A rifle goes up: cloth and plates, the bolt back and forth, then the coil that begins to sing."""
    s = 1.05
    t = axis(s)
    x = hiss(s, 300, 3200, rng, -3) * np.exp(-((t - .08) / .06) ** 2) * .35
    put(x, .2, metal(.16, 640 + 60 * i, rng, 16, 34, .3), .8)
    put(x, .21, thump(.1, 170, rng, .3, .03, .5, (300, 4200)), .8)
    put(x, .33 + .02 * i, metal(.2, 470 + 40 * i, rng, 16, 26, .3), 1.0)
    put(x, .335 + .02 * i, thump(.12, 120, rng, .3, .03, .5, (200, 3600)), 1.0)
    rise = np.clip((t - .42) / .3, 0, 1)
    x += sine(curve(t, [(0, 700), (.42, 700), (s, 2300 + 200 * i)])) * rise * np.exp(-np.clip(t - .7, 0, None) * 7) * .13
    return hall(x, "hall", .16, .3)


@sound("machine_stamp", .24, 2, range_=12)
def machine_stamp(rng, i):
    """Ink, paper, done: a stamp comes down on a form."""
    x = np.zeros(int(.8 * RATE))
    put(x, .02, take("block", 60, .4, None, i), .25)
    put(x, .3, take("stomp", 50, .5, None, i), .5)
    put(x, .302, take("block", 45, .6, None, i + 1), .6)
    t = axis(.35)
    put(x, .44, hiss(.35, 1500, 5000, rng, -3) * arch(t, .35, .3) * .16)
    return shape(x, low(5000))


@sound("machine_tink", .16, 3, range_=12)
def machine_tink(rng, i):
    """A little glass pane in a lantern of tin, a hinge."""
    x = np.zeros(int(.9 * RATE))
    put(x, 0, take("cup", 88 + 3 * i, .5, .7, i), .5)
    put(x, .09 + .03 * i, take("tick", 76, .5, None, i), .35)
    t = axis(.28)
    f = curve(t, [(0, 820 + 90 * i), (.14, 1010 + 60 * i), (.28, 760)])
    put(x, .22, np.sin(2 * np.pi * turn(f) + .6 * np.sin(2 * np.pi * 57 * t)) * arch(t, .28, .5) * .12)
    return x * edges(len(x), .001, .3)


@sound("machine_bell", .3, 2, range_=18)
def machine_bell(rng, i):
    """A bell on a handlebar, twice with the thumb."""
    x = np.zeros(int(1.6 * RATE))

    for at, level in ((0, 1.0), (.075, .5), (.24 + .05 * i, .85), (.31 + .05 * i, .4)):
        put(x, at, take("glock", 91, .5, 1.1, i), level * .5)
        put(x, at, take("glock", 96.4, .4, .8, i), level * .22)

    return x * edges(len(x), .001, .4)


@sound("probe_alert", .3, range_=48, subtitle=True)
def probe_alert(rng, i):
    x = np.zeros(int(1.1 * RATE))

    for k in range(4):
        t = axis(.12)
        f = (1480, 1100)[k % 2]
        put(x, k * .16, np.sin(2 * np.pi * f * t + 2.2 * np.sin(2 * np.pi * f * .5 * t)) * edges(len(t), .004, .02))

    return hall(x, "metal", .2, .3)


@sound("reactor_calm", loop=6.0, loud=-22, range_=48, subtitle=True)
def reactor_calm(rng, i):
    """It runs well: a deep, even hum, a slow swell, a clean overtone."""
    s = 6.0
    t = axis(s)
    x = engine(s, 55, rng, 10, 1.0, .05, 1.0, (200, 1100, .05))
    x += np.sin(2 * np.pi * 220 * t) * .10 * swing(s, 2) + np.sin(2 * np.pi * 330 * t) * .05 * swing(s, 3)
    return x * (.8 + .2 * np.sin(2 * np.pi * 2 * t / s))


@sound("reactor_strain", loop=4.0, loud=-20, range_=48, subtitle=True)
def reactor_strain(rng, i):
    """It carries too much: two tones that grind against each other, a tremble, metal that complains."""
    s = 4.0
    t = axis(s)
    x = engine(s, 82.5, rng, 26, .7, .16, 3.0, (500, 3600, .25))
    x += np.sin(2 * np.pi * 587.5 * t + 3 * np.sin(2 * np.pi * 6 * t)) * .09 + np.sin(2 * np.pi * 622.5 * t) * .08
    x *= .72 + .28 * np.sin(2 * np.pi * 7 * t) * swing(s, 2)

    for k in range(3):
        around(x, k * 1.3 + .4, take("clank", 44 + 3 * k, .5, None, k) * .5)

    return saturate(x, .5) + spark(rng, s, True) * .08


@sound("reactor_fail", .85, range_=96, subtitle=True)
def reactor_fail(rng, i):
    """It goes out: a crack, the tone falls away under it, one blow after the other as the rings let go, then only iron that cools."""
    s = 6.0
    t = axis(s)
    f = curve(t, [(0, 165), (.4, 150), (2.3, 34), (s, 22)])
    die = np.where(t < 2.2, 1.0 - .25 * t / 2.2, .75 * np.exp(-(t - 2.2) / .35))
    x = sum(np.sin(2 * np.pi * k * turn(f)) / k ** .9 for k in range(1, 20)) * .4 * die
    x *= 1 - .5 * np.clip(t / 2.2, 0, 1) * (np.sin(2 * np.pi * turn(curve(t, [(0, 17), (2.3, 5), (s, 5)]))) > .2)
    x += thump(s, 44, rng, 1.0, .3, 1.0, (60, 6000)) * 1.1 + spark(rng, s) * fall(t, .02, .6) * .5

    for k, at in enumerate((.75, 1.25, 1.7, 2.2)):
        put(x, at, thump(1.6, 52 - 4 * k, rng, .8, .2, .8, (70, 3000)) * (.45 + .15 * k))
        put(x, at + .02, take("clank", 50 - 3 * k, .9, None, k) * .6)

    for at in (3.1, 3.6, 4.3, 5.2):
        put(x, at, take("clank", rng.uniform(66, 82), .4, None, int(at * 10)) * .22)

    return hall(saturate(x * .7, .5), "plaza", .4, .9)


@sound("warden_step", .75, 3, range_=48)
def warden_step(rng, i):
    x = thump(1.0, (50, 46, 54)[i], rng, .4, .13, .5) + metal(1.0, (150, 135, 165)[i], rng, 24, 9, .22) * .6
    t = axis(1.0)
    x += sine(curve(t, [(0, 380), (.14, 220), (1.0, 200)])) * np.exp(-((t - .1) / .06) ** 2) * .25
    return hall(x, "metal", .35, .5)


@sound("warden_beam", loop=3.0, loud=-20, range_=48, subtitle=True)
def warden_beam(rng, i):
    x = engine(3.0, 110, rng, 30, .45, .08, 0, (2000, 9000, .3))
    return saturate(shape(x, chain(bell(900, 6), bell(2600, 6))) * .3, .6) * (1 + .15 * np.sin(2 * np.pi * 24 * axis(3.0)))


@sound("warden_charge", .6, range_=48, subtitle=True)
def warden_charge(rng, i):
    """Light gathers in its eye: a tone that climbs for as long as one has to get out of the way."""
    s = 1.95
    t = axis(s)
    up = np.clip(t / 1.85, 0, 1)
    f = curve(t, [(0, 120), (1.0, 330), (1.85, 760), (s, 780)])
    x = sum(np.sin(2 * np.pi * k * turn(f) + .6 * np.sin(2 * np.pi * k * .5 * turn(f))) / k ** 1.2 for k in range(1, 9)) * up ** 1.6 * .45
    x *= 1 + .35 * up * np.sin(2 * np.pi * turn(curve(t, [(0, 6), (1.85, 34), (s, 34)])))
    x += hiss(s, 1200, 9000, rng) * up ** 3 * .35 + spark(rng, s) * up ** 2 * .25
    return hall(x * edges(len(t), .05, .03), "metal", .2, .4)


@sound("warden_lock", .5, range_=48)
def warden_lock(rng, i):
    """It has made up its mind: two hard clicks and a tone that no longer climbs."""
    s = .7
    t = axis(s)
    x = (np.sin(2 * np.pi * 1510 * t) + .5 * np.sin(2 * np.pi * 3020 * t)) * edges(len(t), .003, .25) * .35 * (1 + .4 * np.sign(np.sin(2 * np.pi * 26 * t)))

    for k in range(2):
        put(x, k * .07, take("clank", 76 - 4 * k, .8, None, k) * .7)

    return hall(x, "metal", .2, .3)


@sound("warden_gaze", .8, range_=64, subtitle=True)
def warden_gaze(rng, i):
    """The beam itself: a crack, then it tears along its line and dies away."""
    s = 1.6
    t = axis(s)
    burn = np.where(t < .75, 1.0, np.exp(-(t - .75) / .13)) * np.clip(t / .008, 0, 1)
    f = curve(t, [(0, 190), (.12, 118), (.75, 104), (s, 40)])
    x = sum(np.sin(2 * np.pi * k * turn(f) + k * .4) / k ** .8 for k in range(1, 22)) * .3 * burn
    x += hiss(s, 1400, 11000, rng) * burn * .5 * (1 + .5 * np.sin(2 * np.pi * 31 * t))
    x = saturate(x, 1.0) + thump(s, 46, rng, 1.0, .16, 1.0, (70, 7000)) * 1.0 + spark(rng, s) * burn * .4
    return hall(x * edges(len(t), .001, .2), "metal", .3, .7)


@sound("warden_rail", loop=3.0, loud=-23, range_=48)
def warden_rail(rng, i):
    s = 3.0
    x = shape(hiss(s, 250, 6000, rng, -2, True), chain(bell(740, 14, .15), bell(1650, 12, .15), bell(3100, 8, .2))) * (.7 + .3 * drift(s, 14, rng)) * .3

    for k in range(6):
        around(x, k * .5 + .05, take("clank", 57, .5, None, k) * .6)

    return x + engine(s, 84, rng, 8, 1.0, .1, 0, (300, 900, 0)) * .15


@sound("warden_field", loop=4.0, loud=-24, range_=40)
def warden_field(rng, i):
    s = 4.0
    t = axis(s)
    x = engine(s, 65.5, rng, 12, .8, .3, 1.5, (400, 2500, .15))
    return x + np.sin(2 * np.pi * 524 * t + 6 * np.sin(2 * np.pi * 3 * t / s)) * .15 * swing(s, 6)


@sound("warden_break", .7, range_=96, subtitle=True)
def warden_break(rng, i):
    s = 4.5
    t = axis(s)
    x = thump(s, 40, rng, 1.0, .35, 1.0, (60, 5000)) + metal(s, 95, rng, 60, 20, .9) * .8

    for at in np.sort(rng.beta(1.2, 2.5, 16)) * 3.4:
        put(x, at, take("clank", rng.uniform(42, 74), rng.uniform(.5, 1), None, int(at * 7)), rng.uniform(.3, .8))

    down = sum(np.sin(2 * np.pi * k * turn(curve(t, [(0, 240), (2.5, 40), (s, 20)]))) / k for k in range(1, 16)) * np.exp(-t / 1.4) * .5
    return hall(saturate((x + down + spark(rng, s) * fall(t, .5, .4) * .4) * .7, .4), "metal", .35, 1.0)


@sound("alarm_loop", loop=4.0, loud=-19, range_=96, subtitle=True)
def alarm_loop(rng, i):
    """The fort's horn: two tones, a breath of iron between."""
    s = 4.0
    x = np.zeros(int(s * RATE))

    for k in range(2):
        t = axis(1.25)
        f = curve(t, [(0, 200), (.12, 311), (1.05, 311), (1.25, 240)])
        around(x, k * 2.0 + .02, throat(f, [(620, 200, 1), (1400, 300, .8), (2600, 500, .5)], rng, .35, .1, .5) * edges(len(t), .05, .16))

    return hall_loop(x, "plaza", .4)


@sound("comm_in", .24)
def comm_in(rng, i):
    t = axis(.34)
    x = hiss(.34, 900, 5000, rng) * np.exp(-t / .05) * .25
    put(x, .06, sine(np.full(int(.05 * RATE), 1175.)) * edges(int(.05 * RATE), .003, .01), .5)
    put(x, .14, sine(np.full(int(.09 * RATE), 1568.)) * edges(int(.09 * RATE), .003, .03), .5)
    return x


@sound("comm_out", .2)
def comm_out(rng, i):
    t = axis(.3)
    x = np.zeros(len(t))
    put(x, .0, sine(np.full(int(.05 * RATE), 1568.)) * edges(int(.05 * RATE), .003, .01), .5)
    put(x, .08, sine(np.full(int(.07 * RATE), 1047.)) * edges(int(.07 * RATE), .003, .03), .5)
    return x + hiss(.3, 900, 5000, rng) * fall(t, .04, .15) * .25


def pebbles(seconds, count, rng, a=1.1, b=2.6, low_=260, high_=2600):
    """Stones that strike stones: many short, dull, hollow knocks, thick at first and then fewer."""
    x = np.zeros(int(round(seconds * RATE)))

    for at in rng.beta(a, b, count) * (seconds - .35):
        f = low_ * (high_ / low_) ** rng.beta(1.2, 2.4)
        big = (low_ / f) ** .55
        put(x, at, modal([f, f * 1.73, f * 2.61], [1, .55, .3], [.02 + .05 * big, .012 + .02 * big, .01], .25, 0) + hiss(.25, f * .7, min(9000, f * 6), rng) * fall(axis(.25), .006 + .012 * big) * .5,
            rng.uniform(.15, 1) * big)

    return x


@sound("wall_crack", .75, 3, range_=64, subtitle=True)
def wall_crack(rng, i):
    """A wall gives: a dry report through the whole of it, and what comes loose trickles down."""
    s = 2.4
    x = thump(s, 58, rng, .5, .09, 1.2, (120, 5200))

    for k, at in enumerate(np.cumsum(rng.uniform(.025, .11, 5))):
        put(x, at, thump(.4, rng.uniform(90, 240), rng, .4, .02, 1.4, (400, 7500)), .7 / (1 + k * .5))

    x += pebbles(s, 60, rng, 1.6, 3.0) * .4 + grains(s, 260, rng, 1400, 6500, .003, lambda r: r.beta(1.8, 3)) * .14
    return hall(x, "plaza", .3, 1.0)


@sound("tower_groan", loud=-17, range_=128, subtitle=True, quality=3)
def tower_groan(rng, i):
    """Something very large and very heavy begins to lean: beams that bend, stone that grinds on stone, lower and lower."""
    s = 4.6
    t = axis(s)
    up = curve(t, [(0, .15), (1.2, .5), (3.4, 1), (4.2, .9), (s, 0)])
    x = hiss(s, 30, 260, rng, -2) * np.clip(.7 + .5 * slow_noise(len(t), 9, rng), 0, 2) * up
    x += throat(curve(t, [(0, 86), (2.0, 74), (3.6, 52), (s, 46)]), [(210, 60, 1), (430, 90, .7), (980, 200, .3)], rng, .5, .1) / 3 * up * np.clip(.6 + .7 * slow_noise(len(t), 5, rng), 0, 2)

    for at in np.sort(rng.beta(1.8, 1.2, 9)) * 3.6:
        put(x, at, creak(rng, rng.uniform(.4, .9), rng.uniform(120, 260), 1900), rng.uniform(.25, .6))

    x += grains(s, 420, rng, 500, 4200, .005, lambda r: r.beta(2.2, 1.4)) * .3
    return hall(x, "plaza", .35, 1.4)


@sound("rubble_fall", .7, 2, range_=64, subtitle=True)
def rubble_fall(rng, i):
    s = 2.8
    t = axis(s)
    x = pebbles(s, 170, rng, 1.2, 2.8, 170, 2200) * .55 + hiss(s, 60, 700, rng, -3) * arch(t, s, .16, 1.2) * .5

    for at in rng.beta(1.2, 2.4, 6) * 1.6:
        put(x, at, thump(.5, rng.uniform(48, 95), rng, .5, .07, .8, (90, 2200)), rng.uniform(.3, .8))

    return hall(x + grains(s, 380, rng, 900, 6000, .003, lambda r: r.beta(1.3, 2.4)) * .12, "plaza", .3, 1.0)


@sound("tower_crash", .92, range_=192, subtitle=True, quality=4)
def tower_crash(rng, i):
    """The point of the tower strikes: the ground takes it, timber splinters, all the stones come after, dust rolls away over it."""
    s = 6.2
    t = axis(s)
    x = thump(s, 34, rng, .9, .42, .7, (40, 1400)) * 1.25
    put(x, .05, thump(1.2, 62, rng, .6, .12, 1.0, (150, 5200)), .9)

    for at in np.concatenate([rng.uniform(.0, .35, 6), rng.uniform(.3, 1.1, 5)]):
        put(x, at, creak(rng, .35, 240, 3600), .35)
        put(x, at, thump(.4, rng.uniform(110, 260), rng, .4, .03, 1.2, (300, 6000)), rng.uniform(.25, .6))

    late = pebbles(s, 330, rng, 1.15, 4.2, 150, 2600) * .5
    x += late + hiss(s, 45, 900, rng, -4) * curve(t, [(0, 0), (.08, 1), (.9, .55), (3.0, .16), (s, 0)]) * .8
    x += grains(s, 900, rng, 800, 6500, .003, lambda r: r.beta(1.2, 4)) * .16
    return hall(saturate(x, .25), "plaza", .4, 1.8)


@sound("bell_fallen", .8, range_=128, subtitle=True)
def bell_fallen(rng, i):
    """The bell strikes the paving: a cracked, choked clang, once more as it rolls over, and a grinding until it lies."""
    s = 5.2
    t = axis(s)
    x = np.zeros(len(t))

    for at, gain, dull in ((.0, 1.0, .5), (.55, .55, .34), (.86, .3, .22)):
        ring = tide_bell(47, 3.4, .95, rng, "plaza", .15, .14)
        n = len(ring)
        put(x, at, ring * np.exp(-axis(n / RATE)[:n] / dull), gain)
        put(x, at, thump(.6, 74, rng, .5, .06, 1.1, (160, 4200)), gain * .8)

    x += hiss(s, 180, 2600, rng, -3) * curve(t, [(0, 0), (.9, 0), (1.1, .16), (1.9, .06), (2.3, 0), (s, 0)])
    return hall(x, "plaza", .3, 1.2)


@sound("glass_break", .7, 2, range_=32)
def glass_break(rng, i):
    s = 1.5
    t = axis(s)
    x = hiss(s, 1500, 11000, rng) * np.exp(-t / .02) * .5 + thump(s, 160, rng, .3, .02, .3) * .4

    for at in rng.beta(1.1, 3.6, 42) * 1.2:
        f = rng.uniform(2200, 9500)
        put(x, at, modal([f, f * 1.51, f * 2.27], [1, .6, .3], [.05, .03, .02], .3, 0), rng.uniform(.1, .5))

    return x


@sound("wood_break", .75, 2, range_=32)
def wood_break(rng, i):
    s = 1.3
    x = thump(s, 82, rng, .3, .07, .9, (200, 4500))

    for at in rng.beta(1.2, 3.2, 26) * .9:
        put(x, at, take("block", rng.uniform(46, 76), rng.uniform(.4, 1), None, int(at * 40)), rng.uniform(.2, .8))

    put(x, .1, creak(rng, .6, 300, 3500), .4)
    return x + grains(s, 90, rng, 1500, 6500, .003, lambda r: r.beta(1.3, 3)) * .4


@sound("boat_knock", .8, 3, range_=32)
def boat_knock(rng, i):
    """A boat's hull runs against something that floats: the hollow body, the planks, a creak after it."""
    s = 1.25
    f = (88, 101, 79)[i]
    x = thump(s, f, rng, .28, .06, .5, (90, 900)) * .8
    # (The hull's own notes: few and short, like a drum of boards.)
    x += modal([f * 1.9, f * 2.75, f * 4.1, f * 6.3], [1, .7, .45, .2], [.16, .11, .07, .035], s, 0) * .55
    put(x, .012 + .01 * i, take("block", (41, 45, 38)[i], .8, None, i), .55)
    put(x, .13 + .05 * i, take("block", (48, 43, 46)[i], .45, None, i + 3), .28)
    put(x, .2, creak(rng, .7, 220, 1900), .22)
    return x


@sound("fire_loop", loop=10.0, loud=-24, range_=24)
def fire_loop(rng, i):
    s = 10.0
    x = hiss(s, 50, 500, rng, -3, True) * (.6 + .4 * drift(s, 30, rng)) * .5 + hiss(s, 500, 4000, rng, -4, True) * np.clip(.3 + drift(s, 40, rng), 0, 2) * .2

    for k in range(70):
        around(x, rng.uniform(0, s), thump(.07, rng.uniform(300, 1300), rng, .5, .006, 1.2, (800, 8000)) * rng.uniform(.1, 1) ** 2)

    return x


@sound("crowd_panic", loop=10.0, loud=-22, range_=48)
def crowd_panic(rng, i):
    s = 10.0
    x = np.zeros(int(s * RATE))

    for k in range(46):
        long = rng.uniform(.3, .9)
        t = axis(long)
        base = rng.choice([rng.uniform(180, 260), rng.uniform(320, 480)])
        call = throat(curve(t, [(0, base * .9), (long * .3, base * 1.3), (long, base * .85)]), [(800, 160, 1), (1350, 220, .7), (2800, 400, .3)], rng, .35, .25, .8) * arch(t, long, .2, .5)
        around(x, rng.uniform(0, s), call * rng.uniform(.15, 1) ** 1.5)

    for k in range(26):
        around(x, rng.uniform(0, s), babble(rng, rng.uniform(150, 300), 4, .6, 1.4))

    return hall_loop(x, "plaza", .5)


@sound("crowd_cheer", loud=-18, range_=64, subtitle=True, quality=3)
def crowd_cheer(rng, i):
    s = 5.5
    x = np.zeros(int(s * RATE))

    for k in range(75):
        long = rng.uniform(.7, 2.2)
        t = axis(long)
        base = rng.choice([rng.uniform(140, 210), rng.uniform(260, 400)])
        vowel = rng.choice([1, 0])
        f1, f2 = ((760, 1200), (420, 850))[vowel]
        call = throat(curve(t, [(0, base * .85), (long * .25, base * 1.25), (long * .7, base * 1.15), (long, base * .8)]), [(f1, 150, 1), (f2, 200, .7), (2700, 400, .3)], rng, .3, .2, .8)
        put(x, rng.beta(1.2, 2.5) * (s - long), call * arch(t, long, .25, .5), rng.uniform(.2, 1))

    for k in range(260):
        put(x, rng.beta(1.6, 1.8) * (s - .3), take("clap", 60, rng.uniform(.4, .9), None, k), rng.uniform(.1, .45))

    return hall(x * edges(len(x), .15, 1.6), "plaza", .4, .8)


def _voice(rng, base, tract, i):
    """A talk blip: one syllable without a word."""
    s = (.085, .1, .075, .11)[i]
    t = axis(s)
    f1, f2 = ((620, 1150), (450, 1750), (500, 900), (700, 1350))[i]
    pitch = curve(t, [(0, base * (1.0, 1.08, .94, 1.02)[i]), (s, base * (.94, 1.0, 1.0, .9)[i])])
    return throat(pitch, [(f1 * tract, 130 * tract, 1), (f2 * tract, 200 * tract, .5), (2700 * tract, 380, .18)], rng, .12, .06, 1.0) * arch(t, s, .3, .5)


for kind_, base_, tract_ in (("low", 105, .95), ("mid", 165, 1.05), ("high", 245, 1.2)):
    for number_ in range(4):
        ALL[f"voice_{kind_}_{number_ + 1}"] = dict(make=(lambda b, tr, k: lambda rng, i: _voice(rng, b, tr, k))(base_, tract_, number_), peak=.22, takes=1, loop=0, loud=None, range=12,
                                                   subtitle=False, quality=2, wide=False, rate=RATE)


# --- Fights between ships ---------------------------------------------------------------------------------

def bolt(s, top, bottom, rng, bend=.05, harm=9, tilt=.8, grit=.5, air_=.35, band=(900, 9000)):
    """A shot of our own make: a torn tone that drops, with a crack of air in front."""
    t = axis(s)
    f = bottom + (top - bottom) * np.exp(-t / bend)
    phase = turn(f * (1 + .03 * slow_noise(len(t), 60, rng)))
    x = sum(np.sin(2 * np.pi * k * phase + k * k * .7) * k ** -tilt * (k * f < RATE * .4) for k in range(1, harm + 1))
    x *= np.exp(-t / (s * .24)) * np.minimum(1, t / .0015)
    x += hiss(s, *band, rng, -2) * np.exp(-t / .018) * air_ * 3
    return saturate(x * .5, grit)


@sound("flight_turret", .62, 3, range_=48)
def flight_turret(rng, i):
    """Four heavy barrels in a frame that takes the kick: two and two."""
    x = np.zeros(int(.75 * RATE))
    put(x, .0, bolt(.5, 1500, (150, 142, 160)[i], rng, .055, 12, .75, .7), .8)
    put(x, .045, bolt(.5, 1250, (120, 128, 114)[i], rng, .06, 12, .75, .7), .7)
    put(x, .0, thump(.6, 62, rng, .8, .09, .5, (80, 1200)), .9)
    put(x, .11, take("clank", (47, 49, 46)[i], .5, None, i), .16)
    return hall(x, "room", .18, .4)


@sound("flight_xwing_gun", .5, 3, range_=48)
def flight_xwing_gun(rng, i):
    x = np.zeros(int(.6 * RATE))
    put(x, 0, bolt(.42, (2300, 2150, 2450)[i], 260, rng, .045, 9, .9, .45), .8)
    put(x, .03, bolt(.36, 1800, 210, rng, .05, 7, .9, .45, .2), .45)
    put(x, 0, thump(.3, 95, rng, .6, .04, .3), .45)
    return x


@sound("flight_tie_gun", .5, 3, range_=128)
def flight_tie_gun(rng, i):
    """Theirs: hollow, a little out of tune with itself."""
    x = np.zeros(int(.7 * RATE))
    put(x, 0, bolt(.5, (1350, 1240, 1420)[i], 330, rng, .09, 6, .55, .6, .25, (1500, 6000)), .7)
    put(x, .006, bolt(.5, (1430, 1330, 1500)[i], 352, rng, .085, 5, .6, .6, .1), .55)
    return hall(x, "plaza", .22, .5)


@sound("flight_hit", .3, 2, range_=16)
def flight_hit(rng, i):
    """It struck: a dry spark, more felt than heard."""
    x = np.zeros(int(.35 * RATE))
    put(x, 0, hiss(.06, 1800, 9000, rng) * np.exp(-axis(.06) / .008), .7)
    put(x, .002, take("tick", (62, 65)[i], .7, None, i), .5)
    put(x, .0, thump(.2, 150, rng, .3, .025, .3), .4)
    return x


@sound("flight_kill", .4, range_=16)
def flight_kill(rng, i):
    x = np.zeros(int(.9 * RATE))
    put(x, 0, thump(.4, 85, rng, .6, .06, .5), .7)
    put(x, .0, hiss(.12, 1200, 8000, rng) * np.exp(-axis(.12) / .02), .5)

    for k, midi in enumerate((57, 64)):
        put(x, .05 + .085 * k, take("mallet", midi, .6, None, k) if "mallet" in STRUCK else take("tick", midi, .7, None, k), .5)

    return hall(x, "room", .2, .4)


@sound("flight_hot", .5, range_=16)
def flight_hot(rng, i):
    """The barrels have had enough: steam, and a tone that sinks."""
    s = 1.7
    t = axis(s)
    steam_ = hiss(s, 1200, 9000, rng, -2) * np.exp(-t / .5) * np.minimum(1, t / .03) * np.clip(1 + .3 * slow_noise(len(t), 25, rng), 0, 2)
    f = curve(t, [(0, 660), (.25, 620), (.9, 330), (s, 280)])
    tone = (sine(f) + .4 * sine(2.01 * f)) * edges(len(t), .01, .8) * (1 + .5 * np.sign(np.sin(2 * np.pi * 11 * t))) * .35
    return steam_ * .5 + tone + thump(s, 70, rng, .4, .08, .6) * .5


@sound("flight_blast", .8, 3, range_=256)
def flight_blast(rng, i):
    """A ship that was one a moment ago."""
    s = 3.4
    t = axis(s)
    x = thump(s, (44, 50, 40)[i], rng, 1.4, .3, 1.0, (60, 2600)) * 1.1
    x += hiss(s, 60, 5000, rng, -4) * (np.exp(-t / .35) + .35 * np.exp(-((t - .28) / .16) ** 2)) * np.minimum(1, t / .004) * .8
    x += hiss(s, 1000, 9000, rng, -2) * np.exp(-t / .05) * .6

    for at in rng.beta(1.2, 3, 16) * 2.4 + .12:
        put(x, at, take("clank", rng.uniform(46, 74), .6, None, int(at * 20)), .28 * np.exp(-at / 1.2))

    x += hiss(s, 300, 3500, rng, -3) * fall(t, .9, .2) * np.clip(slow_noise(len(t), 28, rng) - .4, 0, 3) * .25
    return hall(saturate(x, .7), "plaza", .35, .9)


@sound("flight_hull", .75, 3, range_=32)
def flight_hull(rng, i):
    """The ship is struck, and one sits in it."""
    s = 1.8
    t = axis(s)
    x = thump(s, (52, 47, 58)[i], rng, 1.1, .16, .8, (60, 1800))
    x += metal(s, (118, 104, 131)[i], rng, 34, 14, .42) * .55
    x += hiss(s, 700, 7000, rng, -2) * np.exp(-t / .03) * .5
    put(x, .16, creak(rng, .8, (150, 135, 165)[i]), .22)

    for at in rng.uniform(.15, 1.1, 5):
        put(x, at, take("tick", rng.uniform(50, 66), .5, None, int(at * 9)), .14)

    return hall(saturate(x, .6), "room", .25, .5)


@sound("flight_shield", .55, 2, range_=32)
def flight_shield(rng, i):
    s = 1.1
    t = axis(s)
    ring = sum(np.sin(2 * np.pi * f * t * (1 - .03 * t) + k) * np.exp(-t / (.32 / (1 + k * .4))) for k, f in enumerate((196, 293, 441, 662, 881)))
    crackle = hiss(s, 2200, 10000, rng) * np.clip(slow_noise(len(t), 60, rng) - .5, 0, 3) * np.exp(-t / .22)
    return hall(ring * .22 * (1, 1.05)[i] + crackle * .35 + thump(s, 88, rng, .5, .07, .4) * .8, "room", .2, .4)


@sound("flight_alarm", .42, range_=24)
def flight_alarm(rng, i):
    """An old ship's own alarm: a horn that has been meaning to be replaced."""
    s = 1.25
    t = axis(s)
    f = np.where(t % .5 < .25, 466.0, 370.0) * (1 + .004 * np.sin(2 * np.pi * 31 * t))
    x = np.tanh(2.2 * sine(f)) + .4 * sine(2 * f) + .2 * sine(3.01 * f)
    gate = np.where((t % .25) < .21, 1.0, .15) * edges(len(t), .01, .12)
    return hall(shape(x * np.convolve(gate, np.ones(200) / 200, "same"), chain(bell(900, 7), high(260), low(3800, 1))), "room", .22, .4)


@sound("flight_boost", .34, range_=32)
def flight_boost(rng, i):
    s = 1.8
    t = axis(s)
    up = curve(t, [(0, 70), (.3, 190), (.9, 170), (s, 120)])
    x = sum(np.sin(2 * np.pi * k * turn(up) + k * k) * k ** -.7 for k in range(1, 22)) * .25
    jet = moving(hiss(s, 150, 9000, rng, -3), lambda a, f: 1 / (1 + (f / (500 + 7000 * np.exp(-np.clip(a - .12, 0, 9) / .6) * np.clip(a / .12, 0, 1))) ** 3))
    return saturate((x + jet * 1.1) * arch(t, s, .14, .8), .5)


@sound("flight_roll", .42, 2, range_=24)
def flight_roll(rng, i):
    """The world goes round once: air, and what is not tied down."""
    s = 1.1
    t = axis(s)
    sweep = moving(hiss(s, 120, 7000, rng, -3), lambda a, f: 1 / (1 + ((f - (400 + 2600 * np.sin(np.pi * np.clip(a / s, 0, 1)) ** 2)) / 700) ** 2))
    x = sweep * arch(t, s, .45, .7) * 1.4

    for at in (.3, .52, .74):
        put(x, at + rng.uniform(-.03, .03), take("clank", rng.uniform(58, 70), .35, None, int(at * 10) + i), .1)

    return x


@sound("flight_crash", .8, range_=64)
def flight_crash(rng, i):
    s = 3.0
    t = axis(s)
    x = thump(s, 42, rng, 1.6, .3, 1.0, (60, 3000)) + metal(s, 96, rng, 46, 18, .7) * .7
    x += hiss(s, 500, 8000, rng, -2) * (np.exp(-t / .06) + .4 * fall(t, .7, .1) * np.clip(slow_noise(len(t), 24, rng), 0, 2)) * .5

    for at in (.1, .22, .4, .61, .95, 1.4):
        put(x, at + rng.uniform(0, .05), take("clank", rng.uniform(44, 70), .8, None, int(at * 10)), .5)

    return hall(saturate(x, .7), "plaza", .3, .7)


@sound("ship_ram", .95, range_=96)
def ship_ram(rng, i):
    """A fighter goes into the hull of a freighter: one hard blow, the plates give, what is left of it rattles off along her."""
    s = 3.2
    t = axis(s)
    # The blow: at once, low, and a second one when the hull swings back.
    x = np.sin(2 * np.pi * turn(curve(t, [(0, 92), (.09, 44), (.5, 30), (s, 26)]))) * np.exp(-t / .34) * 1.5
    x += thump(s, 48, rng, 1.5, .25, 1.0, (60, 4500))
    put(x, .19, thump(1.4, 36, rng, .8, .2, .5), .5)
    # Plates that tear, a short while, and glass.
    x += metal(s, 118, rng, 52, 20, .8) * np.exp(-t / .5) * .8
    x += hiss(s, 700, 9000, rng, -2) * (np.exp(-t / .045) + .55 * np.exp(-t / .32) * np.clip(1 + slow_noise(len(t), 38, rng), 0, 2.4)) * .6
    put(x, .03, creak(rng, .9, 190, 4200), .55)

    for at in (.16, .27, .44, .58, .83, 1.12, 1.5):
        put(x, at + rng.uniform(0, .04), take("clank", rng.uniform(42, 68), .8, None, int(at * 10)), .5 * (1.15 - at * .5))

    # The hull groans after it.
    x += np.sin(2 * np.pi * turn(curve(t, [(0, 58), (1.0, 47), (s, 52)]))) * arch(t, s, .3, 1.8) * .16
    return hall(saturate(x, .85), "room", .16, .6)


@sound("flight_scrape", .5, 2, range_=24)
def flight_scrape(rng, i):
    s = .8
    t = axis(s)
    x = creak(rng, s, (320, 260)[i], 5000) * .8 + metal(s, (210, 180)[i], rng, 26, 14, .3) * .35
    return saturate((x + hiss(s, 1200, 9000, rng, -2) * np.clip(1 + slow_noise(len(t), 45, rng), 0, 2.5) * .22) * arch(t, s, .25, .6), .5)


@sound("flight_lock", .3, range_=16)
def flight_lock(rng, i):
    x = np.zeros(int(.5 * RATE))

    for k, at in enumerate((0, .09, .18)):
        t = axis(.07 if k < 2 else .2)
        put(x, at, (sine(np.full(len(t), 1174.0)) + .3 * sine(np.full(len(t), 2349.0))) * edges(len(t), .003, .03 if k < 2 else .12), .5)

    return x


@sound("flight_torpedo", .46, range_=64)
def flight_torpedo(rng, i):
    s = 2.2
    t = axis(s)
    f = curve(t, [(0, 120), (.12, 520), (.6, 380), (s, 150)])
    x = sum(np.sin(2 * np.pi * k * turn(f * (1 + .01 * slow_noise(len(t), 40, rng)))) * k ** -.9 for k in range(1, 12)) * .3 * np.exp(-t / .8)
    x += hiss(s, 200, 7000, rng, -3) * arch(t, s, .1, .9) * .8 + thump(s, 60, rng, .9, .1, .6)
    return hall(saturate(x, .5), "room", .2, .5)


@sound("flight_jump", .7, range_=256)
def flight_jump(rng, i):
    """Something large arrives or leaves faster than light: a breath in, a blow, a long nothing."""
    s = 4.6
    t = axis(s)
    blow = 1.5
    inhale_ = hiss(s, 80, 6000, rng, -3) * np.where(t < blow, np.exp((t - blow) / .32), 0) * .9
    f = np.where(t < blow, 60 + 420 * np.exp((t - blow) / .3), 60)
    draw = sum(np.sin(2 * np.pi * k * turn(f)) / k for k in range(1, 8)) * np.where(t < blow, np.exp((t - blow) / .4), 0) * .4
    x = inhale_ + draw
    put(x, blow, thump(2.6, 34, rng, 1.8, .5, .7, (40, 1200)), 1.2)
    put(x, blow, hiss(2.4, 100, 9000, rng, -4) * np.exp(-axis(2.4) / .3), .7)
    return hall(saturate(x, .5), "plaza", .5, 1.4)


@sound("flight_falcon_loop", loop=4.0, loud=-23, range_=32)
def flight_falcon_loop(rng, i):
    """From inside the turret: the old freighter works for its living."""
    x = engine(4.0, 52, rng, 22, .75, .4, 3.0, (120, 2400, .45))
    rattle = grains(4.0, 60, rng, 900, 3600, .006, loop=True) * .05
    return shape(x + rattle, chain(bell(110, 5), low(2800, 1)))


@sound("flight_xwing_loop", loop=4.0, loud=-22, range_=32)
def flight_xwing_loop(rng, i):
    x = engine(4.0, 118, rng, 20, .7, .2, 0, (500, 6000, .4))
    return saturate(shape(x, chain(bell(330, 5), bell(1300, 3))) * .3, .4) + engine(4.0, 590, rng, 3, 1.2, .1, 0, (700, 900, 0)) * .05


@sound("ship_start", .65, range_=96)
def ship_start(rng, i):
    """A small ship gets up."""
    s = 4.6
    t = axis(s)
    up = curve(t, [(0, 38), (1.2, 88), (2.6, 150), (s, 128)])
    x = sum(np.sin(2 * np.pi * k * turn(up) + k * k) * k ** -.8 for k in range(1, 20)) * .28
    jets = moving(hiss(s, 150, 9000, rng, -3), lambda a, f: 1 / (1 + (f / np.interp(a, [0, 1.6, 2.6, s], [400, 2400, 6000, 900])) ** 2.5))
    return hall((x + jets * (.3 + .6 * rise(t, 2))) * curve(t, [(0, 0), (.5, .4), (2.3, 1), (3.4, .7), (s, 0)]), "plaza", .3, .5)


@sound("ship_land", .6, range_=96)
def ship_land(rng, i):
    s = 5.0
    t = axis(s)
    down = curve(t, [(0, 135), (2.4, 104), (3.8, 60), (s, 38)])
    x = sum(np.sin(2 * np.pi * k * turn(down) + k * k) * k ** -.85 for k in range(1, 20)) * .28
    jets = moving(hiss(s, 150, 8000, rng, -3), lambda a, f: 1 / (1 + (f / np.interp(a, [0, 1.6, 3.0, 3.9, s], [900, 3200, 4200, 1200, 300])) ** 2.5))
    out = (x + jets * .8) * curve(t, [(0, .1), (1.2, .9), (3.0, 1), (3.8, .45), (s, 0)])

    for at in (3.3, 3.42):
        put(out, at, thump(.8, 58, rng, .4, .1, .5), .8)
        put(out, at, take("clank", 50, .7, None, 1), .35)

    put(out, 4.1, hiss(.9, 1500, 8000, rng) * np.exp(-axis(.9) / .25), .2)
    return hall(out, "plaza", .3, .5)


@sound("ship_loop", loop=4.0, loud=-22, range_=96)
def ship_loop(rng, i):
    """A ship that hangs in the air or goes by slowly."""
    return shape(engine(4.0, 74, rng, 18, .8, .25, 1.5, (250, 4000, .4)), chain(bell(180, 4), low(3600, 1)))


@sound("breath", .4, 3, range_=10)
def breath(rng, i):
    s = (1.9, 2.2, 1.7)[i]
    x = np.zeros(int(s * RATE))
    put(x, 0, inhale(.75, rng, 1.05))
    put(x, .85, inhale(s - .95, rng, .8)[::-1], .8)
    return x


@sound("heartbeat", .7, range_=10)
def heartbeat(rng, i):
    return take("heart", 60, .9)


# --- Without blades -------------------------------------------------------------------------------------------------------

@sound("fist_swing", .34, 3, range_=16)
def fist_swing(rng, i):
    """An arm in a sleeve goes through the air: short, dark, no hum in it."""
    s = .34
    t = axis(s)
    up = arch(t, .26 + i * .02, .1)
    x = hiss(s, 140, 1100 + i * 160, rng, -3) * up
    return x + hiss(s, 900, 3000, rng, -5) * arch(t, .16, .05) * .22


@sound("fist_hit", .62, 3, range_=20)
def fist_hit(rng, i):
    """Knuckles on cloth and what is under it."""
    s = .42
    t = axis(s)
    x = thump(s, 92 + i * 9, rng, .7, .06, .8, (160, 1900))
    return x + hiss(s, 700, 3200, rng, -4) * np.exp(-t / .014) * .5


@sound("fist_heavy", .78, 2, range_=28)
def fist_heavy(rng, i):
    """The same with all one's weight behind it."""
    s = .7
    t = axis(s)
    x = thump(s, 62 + i * 6, rng, .9, .11, 1.0, (110, 1700))
    put(x, .012, thump(.4, 150, rng, .5, .035, .9, (300, 3000)), .5)
    return x + hiss(s, 600, 2800, rng, -4) * np.exp(-t / .02) * .45


@sound("fist_block", .5, 3, range_=18)
def fist_block(rng, i):
    """Caught with the forearm: dull, and a sleeve."""
    s = .36
    t = axis(s)
    x = thump(s, 128 + i * 14, rng, .35, .035, .6, (220, 1500))
    return x + hiss(s, 400, 2100, rng, -4) * arch(t, .1, .03) * .3


@sound("helm_crack", .8, range_=40, subtitle=True)
def helm_crack(rng, i):
    """A mask gives: the blow, a dry report through the shell of it, and a large piece that falls and rocks to rest on stone."""
    s = 2.3
    x = thump(s, 74, rng, .8, .09, 1.0, (130, 2400))
    put(x, .015, metal(.9, 410, rng, 24, 9, .16, .1), .55)

    for at in (.02, .05, .085, .13):
        put(x, at, thump(.2, rng.uniform(300, 620), rng, .3, .012, 1.6, (1200, 7800)), .55)

    for k, at in enumerate((.62, .86, 1.03, 1.15, 1.235, 1.3)):
        put(x, at, metal(.5, rng.uniform(780, 900), rng, 14, 7, .09, .12), .5 * .72 ** k)
        put(x, at, thump(.2, 240, rng, .3, .015, .6, (500, 3500)), .32 * .72 ** k)

    x += grains(s, 70, rng, 1900, 7200, .003, lambda r: .08 + r.beta(1.2, 3.4) * .7) * .22
    return hall(x, "plaza", .22, .9)


@sound("helm_split", .7, 2, range_=30, subtitle=True)
def helm_split(rng, i):
    """The first crack in it: the blow and a short dry report, nothing falls yet."""
    s = .9
    x = thump(s, 88, rng, .7, .06, .8, (160, 2400)) * .8

    for at in (.012, .05 + i * .012, .11):
        put(x, at, thump(.2, rng.uniform(420, 760), rng, .3, .01, 1.7, (1500, 8200)), .6)

    return x + grains(s, 26, rng, 2100, 7200, .003, lambda r: .05 + r.beta(1.2, 3.4) * .6) * .2


@sound("hilt_dead", .42, 2, range_=16, subtitle=True)
def hilt_dead(rng, i):
    """The switch of a hilt, and nothing comes: a click, a spark that does not catch, a click."""
    s = .7
    x = np.zeros(int(s * RATE))

    for at, much in ((.0, 1.0), (.045, .5), (.42, .8), (.46, .4)):
        put(x, at, modal([1900, 3150, 5400], [1, .6, .35], [.012, .008, .005], .12, 0), much)

    t = axis(.26)
    put(x, .07, hiss(.26, 900, 5200, rng, -2) * np.exp(-t / .05) * np.clip(slow_noise(len(t), 70, rng), 0, 2), .28)
    return x


@sound("ring_drop", .66, range_=30, subtitle=True)
def ring_drop(rng, i):
    """A heavy ring of metal let fall on stone: it strikes, turns on its edge faster and faster, and lies."""
    s = 2.6
    x = metal(s, 330, rng, 26, 10, .42, .1) * .9 + thump(s, 120, rng, .4, .04, .7, (300, 3200)) * .7
    at, gap = .34, .24

    while gap > .022:
        put(x, at, metal(.5, 345 + rng.uniform(-9, 9), rng, 18, 9, .13, .11), .18 + gap * 1.5)
        at += gap
        gap *= .86

    return hall(x, "plaza", .2, .9)


@sound("crystal_wakes", .6, range_=36, subtitle=True)
def crystal_wakes(rng, i):
    """A crystal in a hilt hears a stone sing, and answers: the stone's own note, very small and high, rising out of a flicker."""
    s = 2.4
    t = axis(s)
    up = curve(t, [(0, 0), (.25, .12), (1.3, .75), (1.8, 1), (s, 0)])
    x = np.zeros(len(t))

    for k, (f, much) in enumerate(((880, 1), (1320, .5), (1760, .42), (2640, .2), (3520, .1))):
        x += sine(f * (1 + .0016 * np.sin(2 * np.pi * (4.6 + k * .3) * t))) * much

    flicker = np.clip(.45 + 1.1 * slow_noise(len(t), 22, rng), 0, 1.4)
    steady = np.clip((t - .9) / .7, 0, 1)
    return hall(x * up * (flicker * (1 - steady) + steady), "plaza", .3, 1.0)


# --- Writing ---------------------------------------------------------------------------------------------------------------------------------------------

def make(name, take_=0):
    """A finished sound: levelled, clean at both ends."""
    it = ALL[name]

    if it["wide"]:
        left, right = finished(name, take_), finished(name, take_, 1)
        x = np.stack([left * .8 + right * .2, right * .8 + left * .2])
        return x * db(it["loud"] - lufs(x))

    return finished(name, take_)


def finished(name, take_, side=0):
    it = ALL[name]
    rng = rng_of("sfx", name, take_, *([side] if side else []))
    x = np.asarray(it["make"](rng, take_), dtype=float)

    if it["loop"]:
        n = int(round(it["loop"] * RATE))

        if len(x) != n:
            raise ValueError(f"{name}: a loop of {n} samples has {len(x)}")

        x = shape(x, high(30, 2))
    else:
        x = shape(np.pad(x, (0, good_size(len(x) + 2000) - len(x))), high(25, 2))[:len(x)] * edges(len(x), .0008, min(.08, len(x) / RATE * .2))

    if it["loud"] is not None:
        x = x * db(it["loud"] - lufs(np.stack([x, x]) / 2 ** .5))
        top = np.abs(x).max()

        if top > .75:
            # Round the peaks off rather than turn it down.
            x = .75 * np.tanh(x / .75)
    else:
        x = x / np.abs(x).max()
        width = int(.06 * RATE)
        power = np.add.reduceat(x ** 2, np.arange(0, len(x), width)) / width
        thin = -10 * np.log10(power.max() + 1e-12) - 11.0

        if thin > 0:
            # One needle must not decide how loud the whole is: it is rounded.
            x = np.tanh(x * db(min(thin, 9.0)))
            x /= np.abs(x).max()

        x = x * it["peak"]

    return x


def files(name):
    it = ALL[name]
    return [name + (str(k + 1) if it["takes"] > 1 else "") for k in range(it["takes"])]


def entries():
    """What sounds.json must say of the chapter's music and sounds."""
    import synth_voyage

    out = {}

    for name in synth_voyage.PIECES:
        out["music.voyage_" + name] = {"sounds": [{"name": "sabercraft:music/voyage/" + name, "stream": True}]}

    for name, it in ALL.items():
        entry = {"subtitle": "subtitles.sabercraft.voyage." + ("stone" if name[-1].isdigit() else name)} if it["subtitle"] else {}
        entry["sounds"] = []

        for file in files(name):
            one = {"name": "sabercraft:voyage/" + file}

            if it["range"] != 16:
                one["attenuation_distance"] = it["range"]

            entry["sounds"].append(one)

        out["voyage." + name] = entry

    for kind in ("low", "mid", "high"):
        # Any syllable of a voice.
        out["voyage.voice_" + kind] = {"sounds": [{"name": f"sabercraft:voyage/voice_{kind}_{k}", "attenuation_distance": 12} for k in range(1, 5)]}

    return out


def write_entries():
    path = os.path.join(os.path.dirname(SOUNDS), "sounds.json")

    with open(path, encoding="utf-8") as f:
        text = f.read()

    known = json.loads(text)
    before = {k: v for k, v in known.items() if not k.startswith(("voyage.", "music.voyage_"))}
    before.update(entries())

    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(before, indent=2, ensure_ascii=False) + ("\n" if text.endswith("\n") else ""))

    print(f"sounds.json: {len(before)} events")


def main():
    args = sys.argv[1:]
    options = {"--look": "", "--out": OUT}

    for option in list(options):
        if option in args:
            i = args.index(option)
            options[option] = args[i + 1]
            del args[i:i + 2]

    if "--list" in args:
        for name, it in ALL.items():
            print(f"{name:18s} takes {it['takes']}  {'loop ' + str(it['loop']) + ' s' if it['loop'] else ''}  heard {it['range']} blocks")

        return

    if "--json" in args:
        write_entries()
        return

    for name in [n for n in ALL if not args or any(fnmatch.fnmatch(n, a) for a in args)]:
        for k, file in enumerate(files(name)):
            x = make(name, k)
            path = os.path.join(options["--out"], file + ".ogg")
            (write_loop if ALL[name]["loop"] else write_ogg)(path, x, ALL[name]["quality"], ALL[name]["rate"])
            print(look.report(file, x, bool(ALL[name]["loop"])) + f"  {os.path.getsize(path) / 1024:.0f} KiB", flush=True)

            if options["--look"]:
                os.makedirs(options["--look"], exist_ok=True)
                look.spectrogram(x, os.path.join(options["--look"], file + ".png"), 600, 260)


if __name__ == "__main__":
    main()
