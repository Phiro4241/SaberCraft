"""Phase 34: pictures and numbers of a sound, for work without ears: spectrogram, loudness, balance, seam, onsets."""

import sys

import numpy as np

from .core import RATE, lufs, read_ogg


def spectrogram(x, path, width=1500, height=420, low_hz=40.0, high_hz=16000.0, floor=-85.0, size=4096):
    """A picture: time to the right, pitch upwards (logarithmic, a line at each A), loudness as light; below it the level."""
    from PIL import Image, ImageDraw

    x = np.atleast_2d(x).mean(axis=0)
    n = len(x)
    x = np.pad(x, (size // 2, size))
    starts = np.linspace(0, n - 1, width).astype(int)
    window = np.hanning(size)
    frames = np.stack([x[s:s + size] * window for s in starts])
    power = np.abs(np.fft.rfft(frames, axis=1)) / (size / 4)
    rows = np.geomspace(high_hz, low_hz, height)
    bins = rows * size / RATE
    i = np.floor(bins).astype(int)
    f = bins - i
    image = power[:, i] * (1 - f) + power[:, i + 1] * f
    wide = np.maximum(1, (rows * .012 * size / RATE).astype(int))

    for r in np.nonzero(wide > 1)[0]:
        image[:, r] = power[:, max(0, i[r] - wide[r] // 2):i[r] + wide[r] // 2 + 1].max(axis=1)

    level = 20 * np.log10(image + 1e-9)
    v = np.clip((level - floor) / (-10 - floor), 0, 1).T
    rgb = np.stack([np.clip(v * 2.2 - .5, 0, 1), np.clip(v * 1.6 - .55, 0, 1) ** 1.2, np.clip(np.where(v < .5, v * 1.5, 1.5 - v * 1.2), 0, 1)], axis=2)
    picture = Image.fromarray((rgb * 255).astype(np.uint8))
    full = Image.new("RGB", (width + 44, height + 90), (12, 12, 16))
    full.paste(picture, (44, 0))
    draw = ImageDraw.Draw(full)

    for a in (55, 110, 220, 440, 880, 1760, 3520, 7040, 14080):
        y = int(np.interp(-np.log(a), -np.log(rows), np.arange(height)))
        draw.line((40, y, 44, y), fill=(200, 200, 200))
        draw.text((2, y - 6), str(a), fill=(200, 200, 200))

    for second in range(0, int(n / RATE) + 1, 5 if n / RATE > 20 else 1):
        px = 44 + int(second * RATE / n * width)
        draw.line((px, height, px, height + (8 if second % 10 == 0 else 4)), fill=(200, 200, 200))

        if second % 10 == 0 or n / RATE <= 20:
            draw.text((px + 2, height + 2), str(second), fill=(160, 160, 160))

    hop = max(1, n // width)
    loud = np.sqrt([np.mean(x[size // 2 + s:size // 2 + s + max(hop, 2048)] ** 2) for s in starts])
    top = np.array([np.abs(x[size // 2 + s:size // 2 + s + hop + 1]).max() for s in starts])

    for px in range(width):
        draw.line((44 + px, height + 86, 44 + px, height + 86 - int(top[px] * 66)), fill=(60, 70, 90))
        draw.line((44 + px, height + 86, 44 + px, height + 86 - int(loud[px] * 66 * 2)), fill=(120, 190, 160))

    full.save(path)


def octaves(x):
    """The level (dB) of each octave from 31 Hz to 16 kHz."""
    x = np.atleast_2d(x)
    p = np.mean(np.abs(np.fft.rfft(x)) ** 2, axis=0)
    f = np.fft.rfftfreq(x.shape[1], 1 / RATE)
    total = p.sum()
    return [round(float(10 * np.log10(p[(f >= c / 2 ** .5) & (f < c * 2 ** .5)].sum() / total + 1e-12)), 1) for c in (31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000)]


def report(name, x, loop=False):
    x = np.atleast_2d(x)
    peak = np.abs(x).max()
    crest = 20 * np.log10(peak / np.sqrt(np.mean(x ** 2)))
    text = f"{name:26s} {x.shape[1] / RATE:7.2f}s {lufs(x):6.1f} LUFS  peak {20 * np.log10(peak):5.1f}  crest {crest:4.1f}  oct {octaves(x)}"

    if x.shape[0] == 2:
        middle, side = (x[0] + x[1]) / 2, (x[0] - x[1]) / 2
        text += f"  side {10 * np.log10(np.mean(side ** 2) / np.mean(middle ** 2) + 1e-9):5.1f}"

    if loop:
        jump = np.abs(x[:, 0] - x[:, -1]).max()
        usual = np.abs(np.diff(x)).max()
        text += f"  seam {jump:.4f} (steps up to {usual:.4f})"

    return text


if __name__ == "__main__":
    for path in sys.argv[2:]:
        sound = read_ogg(path)
        name = path.split("/")[-1][:-4]
        print(report(name, sound, True))

        if sys.argv[1] != "-":
            spectrogram(sound, f"{sys.argv[1]}/{name}.png")
