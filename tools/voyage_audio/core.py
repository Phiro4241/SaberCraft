"""Phase 34: the tools under the instruments: resonating bodies, wave tables, filters, rooms, loudness.

Everything here works on numpy arrays at 44.1 kHz. A loop is treated as a circle from the first
note on (events, filters, rooms and the limiter all wrap), so it has no seam by construction.
"""

import os
import subprocess
import tempfile
import wave
import zlib

os.environ.setdefault("OPENBLAS_NUM_THREADS", "1")

import numpy as np

RATE = 44100


def hz(midi):
    return 440.0 * 2.0 ** ((np.asarray(midi, dtype=float) - 69) / 12)


def seed_of(*parts):
    """A fixed seed from names and numbers (the same on every machine)."""
    return zlib.crc32("|".join(str(p) for p in parts).encode())


def rng_of(*parts):
    return np.random.default_rng(seed_of(*parts))


def db(x):
    return 10.0 ** (x / 20.0)


def good_size(n):
    """The next length the FFT is fast with (factors 2, 3, 5 only)."""
    best = None
    p5 = 1

    while p5 < n * 2:
        p3 = p5

        while p3 < n * 2:
            q = p3

            while q < n:
                q *= 2

            if best is None or q < best:
                best = q

            p3 *= 3

        p5 *= 5

    return best


def edges(n, attack, release):
    """1 with a soft start and a soft end (also for sounds shorter than both)."""
    e = np.ones(n)
    a = max(1, min(int(attack * RATE), n // 2))
    r = max(1, min(int(release * RATE), n - a))
    e[:a] = np.sin(np.linspace(0, np.pi / 2, a)) ** 2
    e[n - r:] *= np.cos(np.linspace(0, np.pi / 2, r)) ** 2
    return e


# --- Resonating bodies --------------------------------------------------------------------------

def modal(freqs, amps, falls, seconds, phases=0.0, attack=0.0008):
    """A struck or plucked body: each mode a decaying sine (``falls``: seconds to 1/e).

    All modes at once as one matrix product, so hundreds of them cost next to nothing."""
    freqs = np.asarray(freqs, dtype=float)
    keep = freqs < RATE * 0.46
    freqs = freqs[keep]
    amps = np.broadcast_to(np.asarray(amps, dtype=float), keep.shape)[keep]
    falls = np.broadcast_to(np.asarray(falls, dtype=float), keep.shape)[keep]
    phases = np.broadcast_to(np.asarray(phases, dtype=float), keep.shape)[keep]
    n = int(seconds * RATE)
    block = 1024
    count = n // block + 1
    z = (-1.0 / falls + 2j * np.pi * freqs) / RATE
    fine = np.exp(np.outer(z, np.arange(block))).astype(np.complex64)
    coarse = (np.exp(np.outer(z, np.arange(count) * block)) * (amps * np.exp(1j * phases))[:, None]).astype(np.complex64)
    out = (coarse.T @ fine).imag.reshape(-1)[:n].astype(np.float64)
    return out * edges(n, attack, min(0.05, seconds * 0.2))


# --- Wave tables ----------------------------------------------------------------------------------

TABLE = 4096


def table(amps, seed=0, scatter=1.0):
    """One period from the levels of its harmonics (level 1 RMS); random phases, so it does not spike."""
    amps = np.asarray(amps, dtype=float)
    bins = np.zeros(TABLE // 2 + 1, dtype=complex)
    count = min(len(amps), TABLE // 2 - 1)
    phases = np.random.default_rng(seed).uniform(0, 2 * np.pi, count) * scatter
    bins[1:count + 1] = amps[:count] * np.exp(1j * phases)
    wave_ = np.fft.irfft(bins, TABLE)
    wave_ /= np.sqrt(np.mean(wave_ ** 2)) + 1e-12
    return np.append(wave_, wave_[0]).astype(np.float32)


def read(tab, phase):
    """The table at a phase counted in periods."""
    p = (phase % 1.0) * TABLE
    i = p.astype(np.int32)
    f = (p - i).astype(np.float32)
    low = tab[i]
    return low + (tab[i + 1] - low) * f


def slow_noise(n, rate_hz, rng):
    """A slow random drift, about -2..2, that changes ``rate_hz`` times a second (smooth)."""
    knots = int(n / RATE * rate_hz) + 5
    values = rng.normal(0, 1, knots)
    x = np.arange(n) * (rate_hz / RATE) + 1
    i = x.astype(np.int64)
    f = x - i
    f = f * f * (3 - 2 * f)
    return values[i] * (1 - f) + values[i + 1] * f


# --- Filters (in the spectrum: no phase shift; on a loop they wrap) -------------------------------

def shape(x, curve):
    """Any gain over frequency: ``curve(f)`` gives the factor."""
    n = x.shape[-1]
    x = _light(x)
    f = np.fft.rfftfreq(n, 1 / RATE)
    return np.fft.irfft(np.fft.rfft(x) * curve(f).astype(x.dtype), n)


def _light(x):
    """Long sounds in single precision: twice as fast, still far finer than a file."""
    return x.astype(np.float32) if x.shape[-1] > 300000 else x


def low(cut, order=2):
    return lambda f: 1.0 / np.sqrt(1.0 + (f / cut) ** (2 * order))


def high(cut, order=2):
    return lambda f: 1.0 / np.sqrt(1.0 + (cut / np.maximum(f, 1e-3)) ** (2 * order))


def bell(centre, gain_db, octaves=1.0):
    return lambda f: db(gain_db * np.exp(-0.5 * (np.log2(np.maximum(f, 1.0) / centre) / (octaves * 0.5)) ** 2))


def shelf(cut, gain_db):
    """Everything above ``cut`` louder or quieter."""
    return lambda f: db(gain_db / (1.0 + (cut / np.maximum(f, 1.0)) ** 2))


def chain(*curves):
    def all_of(f):
        g = np.ones_like(f)

        for curve in curves:
            g = g * curve(f)

        return g

    return all_of


def moving(x, curve_at, size=2048):
    """A filter that moves: ``curve_at(t, f)`` gives the gains, t (frames, 1) in seconds, f (1, bins); wraps round."""
    hop = size // 4
    one = x.ndim == 1
    x = np.atleast_2d(x)
    n = x.shape[1]
    # A little of the end before the beginning and of the beginning after the end.
    padded = np.concatenate([x[:, -size:], x, x[:, :size]], axis=1)
    frames = (padded.shape[1] - size) // hop + 1
    window = np.sin(np.pi * (np.arange(size) + 0.5) / size)
    f = np.fft.rfftfreq(size, 1 / RATE)[None, :]
    out = np.zeros(padded.shape)

    for start in range(0, frames, 512):
        k = np.arange(start, min(frames, start + 512))
        gains = curve_at((k[:, None] * hop - size / 2) / RATE, f)

        for c in range(x.shape[0]):
            cut = np.lib.stride_tricks.sliding_window_view(padded[c], size)[k * hop] * window
            back = np.fft.irfft(np.fft.rfft(cut, axis=1) * gains, size, axis=1) * window

            for part in range(4):
                flat = back[part::4].reshape(-1)
                first = (k[0] + part) * hop
                out[c, first:first + len(flat)] += flat

    out = out[:, size:size + n] * 0.5
    return out[0] if one else out


def noise(n, low_hz, high_hz, rng, slope=0.0):
    """Band noise that wraps without a seam (RMS 1); ``slope`` in dB an octave."""
    f = np.fft.rfftfreq(n, 1 / RATE)
    bins = rng.standard_normal(len(f)) + 1j * rng.standard_normal(len(f))
    bins *= high(low_hz, 3)(f) * low(high_hz, 3)(f)

    if slope:
        bins *= db(slope * np.log2(np.maximum(f, 20.0) / 1000.0))

    out = np.fft.irfft(bins, n)
    return out / (np.sqrt(np.mean(out ** 2)) + 1e-12)


def saturate(x, drive):
    """Gentle saturation: the peaks round off, a little warmth (drive 0: none, 1: clear)."""
    if drive <= 0:
        return x

    bias = 0.12 * drive
    return (np.tanh(x * (1 + drive) + bias) - np.tanh(bias)) / (1 + drive) * (1 + 0.25 * drive)


# --- Rooms ------------------------------------------------------------------------------------------

#: name: seconds to -60 dB (low, middle, high), pre-delay, early reflections (count, spread seconds, level), darkness
ROOMS = {
    "room": ((0.7, 0.6, 0.35), 0.004, (9, 0.030, 0.9), 6000),
    "tavern": ((0.9, 0.85, 0.5), 0.006, (10, 0.040, 0.9), 5500),
    "hold": ((1.3, 1.1, 0.5), 0.008, (10, 0.045, 0.8), 4200),
    "plaza": ((1.6, 1.5, 0.8), 0.018, (8, 0.080, 0.8), 6500),
    "hall": ((2.8, 2.5, 1.3), 0.022, (10, 0.075, 0.6), 7000),
    "wide": ((4.6, 4.0, 1.9), 0.035, (7, 0.120, 0.4), 6000),
    "cathedral": ((6.5, 6.0, 2.6), 0.040, (8, 0.130, 0.35), 6500),
    "deep": ((9.0, 7.0, 2.2), 0.050, (6, 0.160, 0.3), 3800),
    "metal": ((2.2, 2.6, 1.9), 0.010, (12, 0.050, 0.7), 9000),
}
_ROOMS = {}


def room(name):
    """The answer of a room, (2, n): early reflections, then a tail whose highs die first."""
    if name in _ROOMS:
        return _ROOMS[name]

    (t_low, t_mid, t_high), pre, (count, spread, early), dark = ROOMS[name]
    n = int((max(t_low, t_mid) * 1.05 + pre) * RATE)
    size = good_size(n)
    t = np.arange(n) / RATE
    rng = rng_of("room", name)
    out = np.zeros((2, n))
    # (Levels by the width of the band, so that no pitch is favoured.)
    bands = tuple((a, b, fall, level * np.sqrt(b - a) / 30) for a, b, fall, level in (
            (40, 280, t_low, 0.7), (280, 1100, t_mid, 1.0), (1100, 3200, (t_mid + t_high) / 2, 0.9), (3200, 12000, t_high, 0.8)))
    common = [noise(size, a, b, rng)[:n] for a, b, _, _ in bands]

    for side in range(2):
        for (a, b, fall, level), shared in zip(bands, common):
            # (The lows are nearly the same on both sides, the highs are wide.)
            together = 0.75 if b < 300 else 0.35 if b < 1200 else 0.1
            own = noise(size, a, b, rng)[:n] * np.sqrt(1 - together ** 2) + shared * together
            out[side] += own * level * np.exp(-6.9 * t / fall)

    grow = np.clip((t - pre) / (0.012 + spread * 0.5), 0, 1) ** 1.5 * (t >= pre)
    out *= grow
    out /= np.sqrt(np.sum(out ** 2) / 2)
    first = np.zeros((2, n))

    for k in range(count):
        delay = pre * 0.5 + 0.004 + spread * ((k + rng.uniform(0.2, 1.0)) / count) ** 1.3
        i = int(delay * RATE)
        gain = (0.75 ** k) * rng.choice([-1.0, 1.0])
        side = rng.uniform(0.15, 0.85)
        first[0, i] += gain * np.cos(side * np.pi / 2)
        first[1, i] += gain * np.sin(side * np.pi / 2)

    first /= np.sqrt(np.sum(first ** 2) / 2) + 1e-9
    out = out * np.sqrt(max(0.05, 1 - early * 0.5)) + first * early * 0.6
    out = shape(out, chain(low(dark, 1), high(70, 1)))
    out[:, -int(0.05 * RATE):] *= np.linspace(1, 0, int(0.05 * RATE))
    # As loud as what goes in, for the pitches tunes are made of.
    f = np.fft.rfftfreq(n, 1 / RATE)
    out /= np.sqrt(np.mean(np.abs(np.fft.rfft(out)[:, (f > 200) & (f < 2500)]) ** 2))
    _ROOMS[name] = out.astype(np.float32)
    return _ROOMS[name]


def convolve(x, answer, wrap):
    """A stereo signal in a room; ``wrap``: the end runs on into the beginning."""
    n = x.shape[1]
    size = n if wrap else good_size(n + answer.shape[1])

    if wrap and answer.shape[1] > n:
        folded = np.zeros((2, n))

        for start in range(0, answer.shape[1], n):
            piece = answer[:, start:start + n]
            folded[:, :piece.shape[1]] += piece

        answer = folded

    x = x.astype(np.float32)
    middle = x.mean(axis=0)
    out = np.empty((2, n))

    for side in range(2):
        source = 0.65 * x[side] + 0.35 * middle
        out[side] = np.fft.irfft(np.fft.rfft(source, size) * np.fft.rfft(answer[side].astype(np.float32), size), size)[:n]

    return out


# --- Loudness ------------------------------------------------------------------------------------------

def _biquad(f, b, a):
    z = np.exp(-2j * np.pi * f / 48000)
    return np.abs((b[0] + b[1] * z + b[2] * z * z) / (a[0] + a[1] * z + a[2] * z * z))


def _weight(f):
    """The ear's weighting of ITU-R BS.1770."""
    return (_biquad(f, (1.53512485958697, -2.69169618940638, 1.19839281085285), (1, -1.69065929318241, 0.73248077421585))
            * _biquad(f, (1.0, -2.0, 1.0), (1, -1.99004745483398, 0.99007225036621)))


_WEIGHTS = {}


def lufs(x):
    """Integrated loudness (gated) of a stereo or mono signal."""
    x = np.atleast_2d(x)
    n = x.shape[1]

    if n not in _WEIGHTS:
        _WEIGHTS.clear()
        _WEIGHTS[n] = _weight(np.fft.rfftfreq(n, 1 / RATE)).astype(np.float32)

    heard = np.fft.irfft(np.fft.rfft(_light(x)) * _WEIGHTS[n], n)
    hop = int(0.1 * RATE)
    power = np.concatenate([[0.0], np.cumsum(np.sum(heard ** 2, axis=0), dtype=float)])
    ends = np.arange(4 * hop, len(power), hop)

    if len(ends) == 0:
        ends = np.array([len(power) - 1])

    starts = np.maximum(0, ends - 4 * hop)
    blocks = (power[ends] - power[starts]) / (ends - starts)
    loud = -0.691 + 10 * np.log10(blocks + 1e-12)
    blocks = blocks[loud > -70]

    if len(blocks) == 0:
        return -70.0

    gate = -0.691 + 10 * np.log10(blocks.mean()) - 10
    blocks = blocks[-0.691 + 10 * np.log10(blocks) > gate]
    return float(-0.691 + 10 * np.log10(blocks.mean()))


def _widest(x, half):
    """The largest value within ``half`` samples on both sides (wraps round)."""
    span = 2 * half + 1
    n = len(x)
    padded = np.concatenate([x[-half:], x, x[:half + span]])
    blocks = int(np.ceil(len(padded) / span))
    padded = np.pad(padded, (0, blocks * span - len(padded)))
    grid = padded.reshape(blocks, span)
    ahead = np.maximum.accumulate(grid, axis=1).reshape(-1)
    behind = np.maximum.accumulate(grid[:, ::-1], axis=1)[:, ::-1].reshape(-1)
    return np.maximum(behind[:n], ahead[span - 1:span - 1 + n])


def true_peaks(x):
    """The highest level round each sample, both sides together, also between the samples (four times oversampled)."""
    x = np.atleast_2d(x).astype(np.float32)
    n = x.shape[1]
    peak = np.zeros(n)

    for side in x:
        bins = np.fft.rfft(side)

        if n % 2 == 0:
            bins[-1] *= 0.5

        up = np.fft.irfft(np.concatenate([bins, np.zeros(n * 2 + 1 - len(bins), dtype=bins.dtype)]), n * 4) * 4
        peak = np.maximum(peak, np.abs(up).reshape(n, 4).max(axis=1))

    return peak


def limit(x, ceiling, reach=0.004, release=0.09):
    """A look-ahead limiter on the true peaks (four times oversampled); wraps round, so loops stay seamless."""
    n = x.shape[1]
    peak = true_peaks(x)

    if peak.max() <= ceiling:
        return x

    need = np.maximum(1.0, peak / ceiling)
    half = int(reach * RATE)
    held = np.log(_widest(need, half))
    # Smoothed by a window as wide as the look-ahead: never less than needed at the peak itself.
    kernel = np.hanning(2 * half + 1)
    kernel /= kernel.sum()
    fast = np.fft.irfft(np.fft.rfft(held) * np.fft.rfft(np.roll(np.pad(kernel, (0, n - len(kernel))), -half)), n)
    tail = np.exp(-np.arange(int(release * 5 * RATE)) / (release * RATE))
    tail /= tail.sum()
    slow = np.fft.irfft(np.fft.rfft(held) * np.fft.rfft(np.pad(tail, (0, n - len(tail)))), n)
    return x * np.exp(-np.maximum(fast, slow))


def glue(x, amount, seconds=0.12):
    """Gentle compression: the loud moments come down, the quiet ones up (0..1); wraps round."""
    if amount <= 0:
        return x

    n = x.shape[1]
    power = np.mean(shape(x, high(120, 1)) ** 2, axis=0)
    f = np.fft.rfftfreq(n, 1 / RATE)
    smooth = np.maximum(np.fft.irfft(np.fft.rfft(power) * np.exp(-0.5 * (2 * np.pi * f * seconds) ** 2), n), 1e-9)
    mean = np.mean(power)
    gain = (np.clip(smooth / mean, 0.05, 50.0)) ** (-0.5 * amount)
    return x * gain


# --- Files -------------------------------------------------------------------------------------------------

def at_rate(x, rate):
    """The same circle of sound with fewer points on it (its length must come out even)."""
    n = x.shape[1]
    m = n * rate // RATE

    if m * RATE != n * rate:
        raise ValueError(f"{n} samples do not fit a rate of {rate}")

    return np.fft.irfft(np.fft.rfft(x)[:, :m // 2 + 1], m) * m / n


def write_wav(path, x, rate=RATE):
    x = np.atleast_2d(x)
    data = (np.clip(x, -1, 1) * 32767).astype("<i2").T.reshape(-1).tobytes()

    with wave.open(path, "wb") as f:
        f.setnchannels(x.shape[0])
        f.setsampwidth(2)
        f.setframerate(rate)
        f.writeframes(data)


def write_ogg(path, x, quality, rate=RATE):
    """An Ogg Vorbis file; the same sound always makes the same bytes."""
    os.makedirs(os.path.dirname(path), exist_ok=True)

    with tempfile.TemporaryDirectory() as folder:
        raw = os.path.join(folder, "x.wav")
        write_wav(raw, x, rate)
        subprocess.run(["ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-i", raw, "-map_metadata", "-1", "-c:a", "libvorbis", "-q:a", str(quality),
                        "-fflags", "+bitexact", "-flags:a", "+bitexact", path], check=True)


def write_loop(path, x, quality, rate=RATE):
    """As :func:`write_ogg`, for what plays round and round. The encoder does not know that the end leads into the beginning and leaves a small step there: it is
    measured in the finished file and led out of the way in the last and first milliseconds. ``rate``: what the file has (22050 for what has no highs)."""
    x = np.atleast_2d(x)

    if rate != RATE:
        x = at_rate(x, rate)

    y = x.copy()
    width = 300
    ramp = np.sin(np.linspace(0, np.pi / 2, width)) ** 2
    best = None

    for _ in range(4):
        write_ogg(path, y, quality, rate)
        back = read_ogg(path, rate)
        step = (back[:, 0] - back[:, -1]) - (x[:, 0] - x[:, -1])
        size = np.abs(step).max()

        if best is None or size < best[0]:
            best = (size, y.copy())

        if size < 0.0012:
            return

        y[:, -width:] += step[:, None] / 2 * ramp
        y[:, :width] -= step[:, None] / 2 * ramp[::-1]

    write_ogg(path, best[1], quality, rate)


def read_ogg(path, rate=RATE):
    """A sound file as (channels, n)."""
    channels = int(subprocess.run(["ffprobe", "-v", "error", "-show_entries", "stream=channels", "-of", "csv=p=0", path], capture_output=True, text=True,
                                  check=True).stdout.strip())
    raw = subprocess.run(["ffmpeg", "-loglevel", "error", "-i", path, "-f", "f32le", "-ar", str(rate), "-"], capture_output=True, check=True).stdout
    return np.frombuffer(raw, dtype="<f4").reshape(-1, channels).T.astype(float)
