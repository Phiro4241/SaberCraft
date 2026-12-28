"""Paints what the technology of the planet looks like (Phase 34): textures/interior/tech.png and live.png.

The look of Osmara's own machines, worked out once and kept everywhere:
  - casings of enamelled sheet, sand-white or in the harbour's colours, cut corners, a groove between the fields, graphite frames, bare steel where hands go;
  - lamps say the same everywhere: teal = ready or open, amber = waiting or shut, red = danger or locked, blue-white = a picture of light;
  - one script. Every sign can be read: 26 letters, ten numbers, a few marks (see LETTERS). A letter is a line (mast, keel, roof, bow) with one mark at it; a
    number is a bar with strokes over and under it, from five on it has a post at its left.

tech.png: 8 x 8 tiles of 64 pixels that stand still. live.png: 5 x 4 tiles in FRAMES pictures: a sprite of the block atlas that the game itself animates,
so that screens, lamps and holograms move although they are baked into the land. Tiles are numbered from TECH and LIVE on in TechTiles.java
(MeshBuilder knows by the number which sheet is meant).

    python3 tools/gen_osmara_tech.py             -> tech.png, live.png, live.png.mcmeta, TechTiles.java
    python3 tools/gen_osmara_tech.py --sheet F   -> also a labelled overview at F
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

T = 64
COLS = 8
LCOLS, LROWS = 5, 4
FRAMES = 32
FRAME_TIME = 4
TECH = 4096
LIVE = 8192
FOLDER = os.path.join("src", "client", "resources", "assets", "sabercraft", "textures", "interior")
JAVA = os.path.join("src", "client", "java", "com", "phiro", "sabercraft", "client", "interior", "tiles", "TechTiles.java")

STILL = []
MOVING = []
YY, XX = np.mgrid[0:T, 0:T]


def tile(name, comment):
    def wrap(fn):
        STILL.append((name, comment, fn))
        return fn
    return wrap


def live(name, comment):
    def wrap(fn):
        MOVING.append((name, comment, fn))
        return fn
    return wrap


# --- Helpers ---------------------------------------------------------------------------------------

def rng(seed):
    return np.random.default_rng(seed)


def noise(seed, cells, size=T):
    grid = rng(seed).random((cells, cells))
    t = np.arange(size) * cells / size
    i = np.floor(t).astype(int)
    f = t - i
    f = f * f * (3 - 2 * f)
    a, b = i % cells, (i + 1) % cells
    fx, fy = f[None, :], f[:, None]
    return (grid[np.ix_(a, a)] * (1 - fx) + grid[np.ix_(a, b)] * fx) * (1 - fy) + (grid[np.ix_(b, a)] * (1 - fx) + grid[np.ix_(b, b)] * fx) * fy


def clouds(seed, base=4, octaves=3):
    out, amp, total = np.zeros((T, T)), 1.0, 0.0
    for o in range(octaves):
        out += noise(seed * 31 + o * 7, min(T, base * 2 ** o)) * amp
        total += amp
        amp *= 0.55
    return out / total


def px(seed):
    return rng(seed * 977 + 5).random((T, T))


def flat(rgb, a=1.0):
    img = np.zeros((T, T, 4))
    img[..., :3] = np.array(rgb) / 255.0
    img[..., 3] = a
    return img


def mul(img, f):
    img[..., :3] = np.clip(img[..., :3] * (f[..., None] if np.ndim(f) == 2 else f), 0, 1)
    return img


def blend(img, rgb, a):
    a = np.clip(a, 0, 1)
    a = a[..., None] if np.ndim(a) == 2 else a
    img[..., :3] = img[..., :3] * (1 - a) + np.array(rgb) / 255.0 * a
    return img


def sheet(rgb, seed, worn=0.26, dirt=0.3):
    """Enamelled sheet: nearly even, chipped to bare metal at places, dirt that ran down."""
    img = flat(rgb)
    mul(img, 1.0 + (clouds(seed, 3) - 0.5) * 0.12 + (px(seed + 1) - 0.5) * 0.045)
    streak = np.repeat(noise(seed + 2, 16)[:1, :], T, 0) * np.linspace(0.2, 1.0, T)[:, None]
    mul(img, 1.0 - np.clip(streak - 0.5, 0, 1) * dirt)
    m = clouds(seed + 3, 6) + (px(seed + 4) - 0.5) * 0.10
    chip = m > 1.0 - worn
    blend(img, (118, 112, 106), chip * 0.9)
    mul(img, np.where(chip & ~np.roll(chip, 1, 0), 0.72, 1.0))
    mul(img, np.where(~chip & np.roll(chip, 1, 0), 1.10, 1.0))
    return img


def groove(f, x0, y0, x1, y1, deep=0.55, light=1.16):
    """A line round a field."""
    f[y0, x0:x1] *= deep
    f[y1 - 1, x0:x1] *= deep
    f[y0:y1, x0] *= deep
    f[y0:y1, x1 - 1] *= deep
    f[y0 + 1, x0 + 1:x1 - 1] *= light
    f[y0 + 1:y1 - 1, x0 + 1] *= light
    return f


def raised(f, x0, y0, x1, y1):
    f[y0, x0:x1] *= 1.24
    f[y0:y1, x0] *= 1.14
    f[y1 - 1, x0:x1] *= 0.62
    f[y0:y1, x1 - 1] *= 0.74
    return f


def screws(f, points):
    for x, y in points:
        f[y:y + 2, x:x + 2] *= 1.22
        f[y + 1, x + 1] *= 0.5
    return f


class Ink:
    """Drawing with hard pixels on nothing."""

    def __init__(self, w=T, h=T):
        self.im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        self.d = ImageDraw.Draw(self.im)

    def array(self):
        return np.asarray(self.im).astype(float) / 255.0


def over(img, top):
    a = top[..., 3:4]
    img[..., :3] = img[..., :3] * (1 - a) + top[..., :3] * a
    img[..., 3:4] = np.maximum(img[..., 3:4], a)
    return img


# --- The script --------------------------------------------------------------------------------------
#
# A letter stands on 10 x 14 pixels, strokes 2 wide. LINES gives the line a letter hangs on, MARKS what is at it.

def line(d, x0, y0, x1, y1, c, w=2):
    d.rectangle((min(x0, x1), min(y0, y1), max(x0, x1) + w - 1, max(y0, y1) + w - 1), fill=c)


def slant(d, x0, y0, x1, y1, c):
    n = max(abs(x1 - x0), abs(y1 - y0))
    for i in range(n + 1):
        x, y = round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n)
        d.rectangle((x, y, x + 1, y + 1), fill=c)


def mast(d, x, y, c):
    line(d, x, y, x, y + 12, c)


def farmast(d, x, y, c):
    line(d, x + 8, y, x + 8, y + 12, c)


def keel(d, x, y, c):
    line(d, x, y + 12, x + 8, y + 12, c)


def top(d, x, y, c):
    line(d, x, y, x + 8, y, c)


def bow(d, x, y, c):
    line(d, x + 2, y, x + 6, y, c)
    line(d, x, y + 2, x, y + 7, c)
    line(d, x + 8, y + 2, x + 8, y + 7, c)


LINES = (mast, keel, bow, top, farmast)


def mark(d, x, y, base, kind, c):
    b = LINES.index(base)
    if base in (mast, farmast):
        # Beside the mast; mirrored at the far one.
        def at(px_):
            return x + px_ if base is mast else x + 8 - px_
        if kind == 0:
            line(d, at(2), y + 3, at(8), y + 3, c)
        elif kind == 1:
            line(d, at(6), y + 5, at(6), y + 7, c); line(d, at(8), y + 5, at(8), y + 7, c)
        elif kind == 2:
            line(d, at(2), y + 9, at(8), y + 9, c); line(d, at(8), y + 5, at(8), y + 9, c)
        elif kind == 3:
            slant(d, at(3), y + 2, at(8), y + 7, c); line(d, at(8), y + 7, at(8), y + 12, c)
        elif kind == 4:
            line(d, at(4), y, at(8), y, c); line(d, at(4), y + 12, at(8), y + 12, c)
        else:
            line(d, at(2), y + 6, at(5), y + 6, c); line(d, at(8), y + 1, at(8), y + 12, c)
    elif base in (keel, top):
        def at(py):
            return y + 12 - py if base is keel else y + py
        if kind == 0:
            line(d, x + 2, at(2), x + 2, at(8), c)
        elif kind == 1:
            line(d, x + 1, at(7), x + 2, at(7), c); line(d, x + 6, at(7), x + 7, at(7), c)
        elif kind == 2:
            line(d, x + 6, at(2), x + 6, at(10), c); line(d, x + 1, at(10), x + 6, at(10), c)
        elif kind == 3:
            slant(d, x, at(4), x + 8, at(11), c)
        elif kind == 4:
            line(d, x, at(2), x, at(5), c); line(d, x + 8, at(2), x + 8, at(5), c); line(d, x + 4, at(9), x + 4, at(10), c)
        else:
            line(d, x + 2, at(6), x + 6, at(6), c); line(d, x + 2, at(12), x + 6, at(12), c); line(d, x + 2, at(6), x + 2, at(12), c); line(d, x + 6, at(6), x + 6, at(12), c)
    else:
        if kind == 0:
            line(d, x + 4, y + 6, x + 4, y + 12, c)
        elif kind == 1:
            line(d, x, y + 12, x + 1, y + 12, c); line(d, x + 7, y + 12, x + 8, y + 12, c)
        elif kind == 2:
            line(d, x + 2, y + 7, x + 6, y + 7, c); line(d, x + 4, y + 11, x + 4, y + 12, c)
        elif kind == 3:
            slant(d, x + 8, y + 7, x + 3, y + 12, c)
        elif kind == 4:
            line(d, x + 3, y + 4, x + 5, y + 4, c); line(d, x, y + 12, x + 8, y + 12, c)
        else:
            line(d, x + 4, y + 4, x + 4, y + 5, c); line(d, x + 4, y + 9, x + 4, y + 12, c)


LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
# Which line and which mark: the letters met most have the plainest ones.
SHAPES = dict(zip("EANIRTOSLDUHGCMBFKPWZVJYXQ", [(k, m) for m in range(6) for k in range(5)][:26]))


def digit(d, x, y, n, c):
    line(d, x, y + 6, x + 8, y + 6, c)
    k = n
    if n >= 5:
        line(d, x, y, x, y + 12, c)
        k = n - 5
        if n == 5:
            return
    if n == 0:
        line(d, x + 2, y, x + 6, y, c); line(d, x + 2, y + 12, x + 6, y + 12, c)
        return
    if k >= 1:
        line(d, x + (4 if n >= 5 else 2), y, x + (4 if n >= 5 else 2), y + 4, c)
    if k >= 2:
        line(d, x + 8 if n >= 5 else x + 6, y, x + 8 if n >= 5 else x + 6, y + 4, c)
    if k >= 3:
        line(d, x + (4 if n >= 5 else 2), y + 8, x + (4 if n >= 5 else 2), y + 12, c)
    if k >= 4:
        line(d, x + 8 if n >= 5 else x + 6, y + 8, x + 8 if n >= 5 else x + 6, y + 12, c)


def letter(d, x, y, ch, c):
    if ch in SHAPES:
        k, m = SHAPES[ch]
        LINES[k](d, x, y, c)
        mark(d, x, y, LINES[k], m, c)
    elif ch.isdigit():
        digit(d, x, y, int(ch), c)


def picto(d, x, y, kind, c):
    if kind in ("left", "right", "up", "down"):
        for i in range(5):
            if kind == "left":
                d.rectangle((x + i, y + 6 - i, x + i + 1, y + 7 + i), fill=c)
            elif kind == "right":
                d.rectangle((x + 8 - i, y + 6 - i, x + 9 - i, y + 7 + i), fill=c)
            elif kind == "up":
                d.rectangle((x + 4 - i, y + i, x + 5 + i, y + i + 1), fill=c)
            else:
                d.rectangle((x + 4 - i, y + 12 - i, x + 5 + i, y + 13 - i), fill=c)
        if kind in ("left", "right"):
            d.rectangle((x + (5 if kind == "left" else 0), y + 5, x + (9 if kind == "left" else 4), y + 8), fill=c)
        else:
            d.rectangle((x + 3, y + (5 if kind == "up" else 0), x + 6, y + (13 if kind == "up" else 8)), fill=c)
    elif kind == "drop":
        d.ellipse((x, y + 4, x + 9, y + 13), fill=c); d.polygon((x + 1, y + 7, x + 4, y, x + 5, y, x + 8, y + 7), fill=c)
    elif kind == "bolt":
        d.polygon((x + 6, y, x + 1, y + 7, x + 4, y + 7, x + 3, y + 13, x + 9, y + 5, x + 5, y + 5), fill=c)
    elif kind == "lamp":
        d.rectangle((x + 3, y, x + 6, y + 1), fill=c); d.rectangle((x + 1, y + 3, x + 8, y + 10), outline=c, width=2); d.rectangle((x + 4, y + 6, x + 5, y + 8), fill=c)
        d.rectangle((x, y + 12, x + 9, y + 13), fill=c)
    elif kind == "boat":
        d.polygon((x, y + 9, x + 9, y + 9, x + 7, y + 13, x + 2, y + 13), fill=c); d.polygon((x + 4, y, x + 4, y + 7, x + 9, y + 7), fill=c)
    elif kind == "fish":
        d.ellipse((x, y + 4, x + 7, y + 10), fill=c); d.polygon((x + 6, y + 7, x + 9, y + 3, x + 9, y + 11), fill=c)
    elif kind == "warn":
        d.polygon((x + 4, y, x + 5, y, x + 9, y + 13, x, y + 13), outline=c); d.rectangle((x + 4, y + 5, x + 5, y + 8), fill=c); d.rectangle((x + 4, y + 10, x + 5, y + 11), fill=c)
    elif kind == "wave":
        for k in (2, 7, 12):
            for i in range(10):
                yy = y + k + (0 if (i // 2) % 2 else -1)
                d.rectangle((x + i, yy, x + i, yy + 1), fill=c)
    elif kind == "dot":
        d.rectangle((x + 4, y + 6, x + 5, y + 7), fill=c)


SIGNS = [*LETTERS, *"0123456789", "left", "up", "right", "down", "drop", "bolt", "lamp", "boat", "fish", "warn", "wave", "dot"]


def write(d, x, y, text, c, half=False):
    """A line in the script; half: small print, drawn at half its size (5 x 7)."""
    if half:
        w = max(1, len(text) * 12)
        im = Image.new("RGBA", (w, 14), (0, 0, 0, 0))
        write(ImageDraw.Draw(im), 0, 0, text, c)
        small = im.resize((w // 2, 7), Image.NEAREST)
        d._image.paste(small, (int(x), int(y)), small)
        return x + w // 2
    for ch in text:
        if ch != " ":
            letter(d, x, y, ch, c)
        x += 12
    return x


def glyph_tile(first):
    ink = Ink()
    for i, s in enumerate(SIGNS[first:first + 16]):
        x, y = i % 4 * 16 + 3, i // 4 * 16 + 1
        if len(s) == 1:
            letter(ink.d, x, y, s, (255, 255, 255, 255))
        else:
            picto(ink.d, x, y, s, (255, 255, 255, 255))
    return ink.array()


@tile("signs_a", "the script (alpha, tint), 4 x 4 signs of 16 pixels: A to P")
def _():
    return glyph_tile(0)


@tile("signs_b", "Q to Z, 0 to 5")
def _():
    return glyph_tile(16)


@tile("signs_c", "6 to 9; left, up, right, down; drop, bolt, lamp, boat; fish, warning, wave, dot")
def _():
    return glyph_tile(32)


def stencil(chars, seed):
    """Big signs sprayed through a mask: the same shapes twice as large, worn off here and there."""
    out = np.zeros((T, T, 4))
    for i, s in enumerate(chars):
        ink = Ink(16, 16)
        if len(s) == 1:
            letter(ink.d, 3, 1, s, (255, 255, 255, 255))
        else:
            picto(ink.d, 3, 1, s, (255, 255, 255, 255))
        big = np.asarray(ink.im.resize((32, 32), Image.NEAREST)).astype(float) / 255.0
        out[i // 2 * 32:i // 2 * 32 + 32, i % 2 * 32:i % 2 * 32 + 32] = big
    gone = clouds(seed, 8) + (px(seed + 1) - 0.5) * 0.35
    out[..., 3] *= gone < 0.74
    out[..., :3] = np.where(out[..., 3:4] > 0, 1.0, 0.0) * (0.9 + 0.1 * px(seed + 2))[..., None]
    return out


@tile("spray_a", "numbers sprayed on ground and walls (alpha, tint), 2 x 2: 0 1 2 3")
def _():
    return stencil("0123", 41)


@tile("spray_b", "4 5 6 7")
def _():
    return stencil("4567", 44)


@tile("spray_c", "8, 9, an arrow up, a warning")
def _():
    return stencil(["8", "9", "up", "warn"], 47)


# --- Casings -----------------------------------------------------------------------------------------

@tile("enamel", "enamelled sheet, nearly white (tint it): even, chipped")
def _():
    return sheet((226, 220, 206), 100, 0.24)


@tile("casing", "the same as a machine's side: fields with grooves, a lid, screws (tint it)")
def _():
    img = sheet((226, 220, 206), 104, 0.25)
    f = np.ones((T, T))
    groove(f, 0, 0, 64, 40)
    groove(f, 0, 40, 38, 64)
    groove(f, 38, 40, 64, 64)
    raised(f, 43, 45, 59, 59)
    screws(f, [(3, 3), (59, 3), (3, 35), (59, 35), (3, 43), (33, 43), (45, 47), (55, 47), (45, 55), (55, 55)])
    return mul(img, f)


@tile("ribbed", "ribbed cladding, the ribs running along u (tint it)")
def _():
    img = sheet((222, 216, 202), 108, 0.23)
    f = np.ones((T, T))
    for y in range(0, T, 8):
        f[y] *= 1.20
        f[y + 1:y + 4] *= 1.04
        f[y + 4] *= 0.92
        f[y + 5] *= 0.78
        f[y + 6] *= 0.58
        f[y + 7] *= 0.84
    f[:, 0] *= 0.6
    f[:, 1] *= 1.14
    screws(f, [(4, 2), (4, 34), (58, 18), (58, 50)])
    return mul(img, f)


@tile("graphite", "satin dark metal of frames and feet")
def _():
    img = flat((62, 66, 72))
    mul(img, 1.0 + (clouds(112, 4) - 0.5) * 0.22 + (px(113) - 0.5) * 0.09)
    r = rng(114)
    f = np.ones((T, T))
    for _k in range(26):
        x, y, n = int(r.integers(0, T)), int(r.integers(0, T)), int(r.integers(4, 18))
        f[y, x:x + n] *= 1.22
    return mul(img, f)


@tile("fins", "cooling fins: deep dark gaps between thin bright edges, running along u (tint it)")
def _():
    img = flat((196, 194, 188))
    mul(img, 1.0 + (px(116) - 0.5) * 0.08 + (clouds(117, 4) - 0.5) * 0.14)
    f = np.ones((T, T))
    for y in range(0, T, 4):
        f[y] *= 1.12
        f[y + 1] *= 0.86
        f[y + 2] *= 0.36
        f[y + 3] *= 0.26
    f[:, :2] = 1.05
    f[:, -2:] = 0.7
    return mul(img, f)


@tile("grille", "a round fan behind bars in a square frame (tint it)")
def _():
    img = sheet((220, 214, 202), 120, 0.2)
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.arctan2(YY - 31.5, XX - 31.5)
    f = np.ones((T, T))
    raised(f, 1, 1, 63, 63)
    screws(f, [(5, 5), (57, 5), (5, 57), (57, 57)])
    mul(img, f)
    blend(img, (34, 36, 40), (d < 26) * 1.0)
    blade = (np.sin(a * 5 + d * 0.09) > 0.1) & (d < 24) & (d > 6)
    blend(img, (88, 92, 96), blade * 0.9)
    ring = (np.abs(d - 26.5) < 1.6) | (np.abs(d - 17) < 0.9) | (d < 5.5)
    blend(img, (150, 150, 146), ring * 1.0)
    bars = (d < 26) & ((np.abs(XX - 31.5) < 1.0) | (np.abs(YY - 31.5) < 1.0))
    blend(img, (150, 150, 146), bars * 1.0)
    return img


@tile("hatch", "a lid to open for repairs: rounded, two locks, a line of script (tint it)")
def _():
    img = sheet((220, 214, 200), 124, 0.24)
    f = np.ones((T, T))
    raised(f, 6, 6, 58, 58)
    groove(f, 11, 11, 53, 53, 0.6)
    for x in (16, 42):
        f[44:50, x:x + 6] *= 0.5
        f[45:49, x + 1:x + 5] *= 1.9
    screws(f, [(8, 8), (54, 8), (8, 54), (54, 54)])
    mul(img, f)
    ink = Ink()
    write(ink.d, 17, 20, "LOCK", (60, 58, 56, 255), True)
    write(ink.d, 17, 30, "FIRST", (150, 52, 40, 255), True)
    return over(img, ink.array())


@tile("keys", "a control panel's keys: numbers, a slot for cards, a red key")
def _():
    img = flat((58, 62, 68))
    mul(img, 1.0 + (px(128) - 0.5) * 0.10)
    f = raised(np.ones((T, T)), 0, 0, 64, 64)
    mul(img, f)
    ink = Ink()
    for i in range(12):
        x, y = 6 + i % 3 * 14, 6 + i // 3 * 14
        c = (206, 200, 184, 255) if i < 9 else (96, 176, 166, 255) if i == 9 else (206, 200, 184, 255) if i == 10 else (190, 70, 52, 255)
        ink.d.rectangle((x, y, x + 10, y + 10), fill=c)
        ink.d.line((x, y + 10, x + 10, y + 10), fill=(26, 28, 30, 255))
        ink.d.line((x + 10, y, x + 10, y + 10), fill=(26, 28, 30, 255))
    for i in range(10):
        im = Image.new("RGBA", (12, 14), (0, 0, 0, 0))
        digit(ImageDraw.Draw(im), 0, 0, (i + 1) % 10, (40, 42, 46, 255))
        small = im.resize((6, 7), Image.NEAREST)
        k = i if i < 9 else 10
        ink.im.paste(small, (8 + k % 3 * 14, 8 + k // 3 * 14), small)
    ink.d.rectangle((50, 8, 57, 34), fill=(22, 24, 26, 255))
    ink.d.rectangle((52, 10, 53, 32), fill=(8, 8, 10, 255))
    ink.d.rectangle((50, 42, 57, 45), fill=(214, 164, 74, 255))
    ink.d.rectangle((50, 50, 57, 53), fill=(96, 176, 166, 255))
    return over(img, ink.array())


@tile("breakers", "a box of switches behind glass: three rows, two lie the other way, labels")
def _():
    img = sheet((188, 184, 172), 132, 0.2)
    f = np.ones((T, T))
    raised(f, 1, 1, 63, 63)
    mul(img, f)
    ink = Ink()
    ink.d.rectangle((6, 6, 57, 57), fill=(40, 43, 48, 255))
    for r in range(3):
        for k in range(6):
            x, y = 9 + k * 8, 10 + r * 16
            up = (r * 6 + k) not in (8, 15)
            ink.d.rectangle((x, y, x + 5, y + 9), fill=(22, 24, 27, 255))
            ink.d.rectangle((x + 1, y + (1 if up else 5), x + 4, y + (4 if up else 8)), fill=(206, 200, 186, 255) if up else (196, 74, 54, 255))
        write(ink.d, 10, 21 + r * 16, ("LIGHT", "PUMP", "GATE")[r], (150, 154, 150, 255), True) if r < 2 else None
    return over(img, ink.array())


@tile("coil", "copper wound round a core, running along u")
def _():
    img = flat((176, 104, 62))
    f = np.ones((T, T))
    for x in range(0, T, 4):
        f[:, x] *= 1.3
        f[:, x + 1] *= 1.1
        f[:, x + 2] *= 0.82
        f[:, x + 3] *= 0.46
    return mul(mul(img, f), 1.0 + (clouds(136, 4) - 0.5) * 0.3)


@tile("ceramic", "glazed insulators: rings, white with brown edges, running along u")
def _():
    img = flat((222, 216, 204))
    f = np.ones((T, T))
    for y in range(0, T, 16):
        f[y:y + 2] *= 1.08
        f[y + 9:y + 12] *= 0.86
        f[y + 12:y + 16] *= 0.52
    return mul(mul(img, f), 1.0 + (clouds(140, 4) - 0.5) * 0.12)


@tile("mesh", "the fine cloth that combs water out of the fog (alpha, tint): threads with drops")
def _():
    out = np.zeros((T, T, 4))
    out[..., :3] = 0.92
    thread = (XX % 4 == 0) | (YY % 8 == 0)
    out[..., 3] = np.where(thread, 0.95, 0.0)
    out[..., :3] *= (0.86 + 0.2 * px(143))[..., None]
    drop = (px(144) > 0.985) & ~thread
    out[drop] = (0.86, 0.97, 1.0, 0.95)
    return out


@tile("lens", "a projector's eye from above: rings of glass round a bright middle (unlit)")
def _():
    d = np.hypot(XX - 31.5, YY - 31.5)
    img = flat((44, 50, 58))
    blend(img, (26, 32, 40), (d < 30) * 1.0)
    for r, w, c, a in ((28, 1.2, (120, 150, 160), 1.0), (22, 1.6, (70, 150, 168), 0.9), (15, 1.4, (110, 200, 214), 0.95), (9, 1.2, (170, 232, 240), 1.0)):
        blend(img, c, (np.abs(d - r) < w) * a)
    blend(img, (214, 248, 252), np.clip(1.4 - d / 5.0, 0, 1))
    a = np.arctan2(YY - 31.5, XX - 31.5)
    blend(img, (90, 170, 186), ((np.abs(np.sin(a * 6)) > 0.985) & (d > 16) & (d < 28)) * 0.8)
    return img


@tile("glassy", "dark glass with a breath of light across it")
def _():
    img = flat((26, 34, 40))
    mul(img, 1.0 + (px(148) - 0.5) * 0.08)
    s = (XX + YY) % 64
    blend(img, (96, 128, 134), ((s > 14) & (s < 24)) * 0.22 + ((s > 28) & (s < 31)) * 0.2)
    return img


@tile("plate_dark", "a sign's dark enamel (tint it), a light rim")
def _():
    img = sheet((78, 92, 96), 152, 0.2, 0.2)
    f = groove(np.ones((T, T)), 0, 0, 64, 64, 1.5, 0.8)
    return mul(img, f)


@tile("plate_lit", "a sign's milk glass, lit from behind (draw it full bright, tint it)")
def _():
    img = flat((255, 246, 224))
    d = np.maximum(np.abs(XX - 31.5), np.abs(YY - 31.5)) / 32.0
    mul(img, 1.0 - np.clip(d - 0.5, 0, 1) * 0.5)
    return mul(img, 1.0 + (clouds(156, 4) - 0.5) * 0.08)


@tile("patch", "a plate screwed over a hole (alpha), a run of rust under it")
def _():
    img = sheet((166, 164, 156), 160, 0.22)
    f = np.ones((T, T))
    raised(f, 4, 6, 60, 50)
    screws(f, [(8, 10), (30, 10), (53, 10), (8, 43), (30, 43), (53, 43)])
    mul(img, f)
    a = np.zeros((T, T))
    a[6:50, 4:60] = 1
    run = np.repeat(noise(163, 16)[:1, :], T, 0)
    stain = (YY >= 50) & (YY < 50 + 14 * run) & (XX > 6) & (XX < 58) & (run > 0.5)
    img[stain, :3] = np.array((128, 78, 48)) / 255.0
    a[stain] = 1
    img[..., 3] = a
    return img


@tile("stripes", "warning stripes sprayed on the ground (alpha), trodden off")
def _():
    out = np.zeros((T, T, 4))
    band = (XX + YY) // 16 % 2 == 0
    out[..., :3] = np.where(band[..., None], np.array((214, 168, 66)) / 255.0, np.array((52, 50, 48)) / 255.0)
    gone = clouds(166, 6) + (px(167) - 0.5) * 0.4
    out[..., 3] = gone < 0.62
    return out


@tile("stroke", "a line of paint (alpha, tint), trodden off, running along u")
def _():
    out = np.ones((T, T, 4))
    gone = clouds(170, 8) + (px(171) - 0.5) * 0.4
    out[..., :3] *= (0.92 + 0.08 * px(172))[..., None]
    out[..., 3] = (gone < 0.66) & (YY >= 24) & (YY < 40)
    return out


@tile("stickers", "small labels on machines (alpha), 2 x 2: danger, a list, water, an arrow")
def _():
    ink = Ink()
    d = ink.d
    d.rectangle((3, 5, 28, 26), fill=(214, 170, 70, 255)); d.rectangle((3, 5, 28, 26), outline=(44, 42, 40, 255))
    picto(d, 6, 9, "bolt", (44, 42, 40, 255)); write(d, 17, 9, "HV", (44, 42, 40, 255), True); write(d, 17, 17, "44", (44, 42, 40, 255), True)
    d.rectangle((36, 3, 60, 28), fill=(222, 216, 200, 255))
    for k, w in enumerate(("OIL", "PUMP", "SALT")):
        write(d, 37, 5 + k * 8, w[:4], (60, 58, 60, 255), True)
    d.rectangle((4, 36, 27, 59), fill=(78, 132, 142, 255)); picto(d, 11, 41, "drop", (228, 238, 236, 255))
    d.rectangle((35, 40, 61, 55), fill=(190, 76, 54, 255)); picto(d, 38, 41, "right", (238, 230, 214, 255)); write(d, 50, 44, "GO", (238, 230, 214, 255), True)
    return ink.array()


@tile("dial", "the face of a tide clock: dark enamel, twelve signs, the band of the tide")
def _():
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = (np.degrees(np.arctan2(XX - 31.5, 31.5 - YY)) + 360) % 360
    img = flat((34, 42, 50))
    mul(img, 1.0 + (px(176) - 0.5) * 0.08)
    blend(img, (198, 164, 98), (np.abs(d - 30.5) < 1.3) * 1.0)
    blend(img, (70, 134, 136), ((d > 24.5) & (d < 27.5) & (a > 200) & (a < 330)) * 0.9)
    blend(img, (214, 176, 96), ((d > 24.5) & (d < 27.5) & (a > 20) & (a < 110)) * 0.7)
    for k in range(12):
        t = math.radians(k * 30)
        x, y = 31.5 + math.sin(t) * 20, 31.5 - math.cos(t) * 20
        long = k % 3 == 0
        dx, dy = XX - x, YY - y
        along = dx * math.sin(t) - dy * math.cos(t)
        across = dx * math.cos(t) + dy * math.sin(t)
        blend(img, (232, 224, 200), ((np.abs(along) < (3.2 if long else 1.6)) & (np.abs(across) < (1.3 if long else 0.8))) * 1.0)
    return img


@tile("weave", "a hard moulded seat: small holes in rows (tint it)")
def _():
    img = sheet((206, 200, 186), 180, 0.2)
    hole = (XX % 8 >= 3) & (XX % 8 < 5) & (YY % 8 >= 3) & (YY % 8 < 5)
    lip = (XX % 8 >= 3) & (XX % 8 < 5) & (YY % 8 == 5)
    mul(img, np.where(hole, 0.4, np.where(lip, 1.14, 1.0)))
    return img


@tile("cargo", "the side of a cargo box: pressed fields, a stripe, its number, a mark (tint it)")
def _():
    img = sheet((214, 208, 192), 184, 0.28)
    f = np.ones((T, T))
    raised(f, 5, 5, 31, 41)
    raised(f, 33, 5, 59, 41)
    groove(f, 0, 0, 64, 64, 0.6)
    mul(img, f)
    blend(img, (70, 72, 74), ((YY >= 47) & (YY < 57) & (px(186) > 0.1)) * 0.75)
    ink = Ink()
    write(ink.d, 7, 49, "K 47 2", (232, 226, 208, 255), True)
    write(ink.d, 9, 12, "SALT", (62, 60, 58, 255), True)
    picto(ink.d, 41, 14, "wave", (62, 60, 58, 255))
    return over(img, ink.array())


@tile("floor_duct", "a covered cable duct in the ground, running along u")
def _():
    img = flat((108, 110, 112))
    mul(img, 1.0 + (clouds(190, 4) - 0.5) * 0.25 + (px(191) - 0.5) * 0.1)
    f = np.ones((T, T))
    f[:3] = 0.5
    f[-3:] = 0.5
    f[3] = f[60] = 1.24
    for x in range(0, T, 32):
        f[3:61, x] *= 0.5
        f[3:61, x + 1] *= 1.18
        screws(f, [(x + 4, 7), (x + 26, 7), (x + 4, 54), (x + 26, 54)])
        for y in range(16, 48, 6):
            f[y:y + 2, x + 9:x + 24] *= 0.55
            f[y + 2, x + 9:x + 24] *= 1.12
    mul(img, f)
    return blend(img, (132, 86, 56), np.clip((clouds(192, 5) - 0.62) * 6, 0, 0.7))


# --- What moves ----------------------------------------------------------------------------------------
#
# Each paints its picture for one of FRAMES moments; t runs from 0 to 1 and ends where it began.

TEAL = (96, 214, 196, 255)
DIM = (44, 104, 102, 255)
AMBER = (232, 176, 88, 255)
PALE = (206, 240, 240, 255)
RED = (226, 92, 70, 255)
BLUE = (130, 206, 236, 255)


def dark(rgb=(12, 22, 26)):
    img = flat(rgb)
    mul(img, np.where(YY % 2 == 0, 1.0, 0.84))
    return img


def rim(img):
    img[0, :, :3] = img[-1, :, :3] = 0.06
    img[:, 0, :3] = img[:, -1, :3] = 0.06
    return img


LOG = ("BUOY 7 OK", "WIND 14", "GATE SHUT", "PUMP 3 ON", "FOG AT 6", "LAMP 12", "TIDE LOW", "SALT 82", "LIFT 2 UP", "BAY 1 FULL", "NET OUT", "LINE 4 OK", "OIL 61", "BELL AT 7", "ROAD FREE", "SHIP IN 3")


@live("text", "a screen: lines of a harbour's log going up")
def _(i, t):
    img = dark()
    ink = Ink()
    step = i // 2
    for k in range(7):
        s = LOG[(step + k) % 16]
        write(ink.d, 4, 4 + k * 8, s[:9] if k < 6 else s[:max(1, (i % 2 + 1) * 4)], (TEAL if (step + k) % 5 else AMBER) if k < 6 else PALE, True)
    if i % 4 < 2:
        ink.d.rectangle((56, 53, 59, 58), fill=TEAL)
    return rim(over(img, ink.array()))


@live("radar", "a screen: the beam goes round, three echoes")
def _(i, t):
    img = dark((8, 20, 22))
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.arctan2(YY - 31.5, XX - 31.5) / (2 * np.pi) % 1.0
    behind = (t - a) % 1.0
    beam = np.clip(1.0 - behind * 3.2, 0, 1) * (d < 28)
    blend(img, (70, 190, 170), beam * 0.62)
    blend(img, (60, 132, 126), ((np.abs(d - 28) < 0.8) | (np.abs(d - 19) < 0.5) | (np.abs(d - 10) < 0.5)) * 0.8)
    for x, y, c in ((44, 20, AMBER), (18, 38, TEAL), (38, 50, TEAL)):
        at = math.atan2(y - 31.5, x - 31.5) / (2 * math.pi) % 1.0
        glow = max(0.0, 1.0 - ((t - at) % 1.0) * 1.5)
        blend(img, c[:3], (np.hypot(XX - x, YY - y) < 2.3) * glow)
    return rim(img)


@live("wave", "a screen: two curves, bars that rise and fall")
def _(i, t):
    img = dark()
    ink = Ink()
    for x in range(8, 64, 8):
        ink.d.line((x, 3, x, 38), fill=(26, 54, 56, 255))
    for y in range(6, 40, 8):
        ink.d.line((3, y, 60, y), fill=(26, 54, 56, 255))
    last = None
    for x in range(3, 61):
        y = 20 + 9 * math.sin((x / 58.0 * 2 - t) * 2 * math.pi) * (0.7 + 0.3 * math.sin(x * 0.4))
        if last is not None:
            ink.d.line((x - 1, last, x, y), fill=TEAL)
        last = y
        z = 24 + 5 * math.sin((x / 58.0 * 3 + t * 2) * 2 * math.pi)
        ink.d.point((x, z), fill=AMBER)
    for k in range(9):
        h = 6 + 7 * (0.5 + 0.5 * math.sin(2 * math.pi * (t * (1 + k % 3) + k * 0.23)))
        ink.d.rectangle((5 + k * 6, 58 - h, 8 + k * 6, 58), fill=AMBER if h > 11 else DIM)
    return rim(over(img, ink.array()))


@live("tide", "a screen: the fog's height over the day, a line that marks now, numbers")
def _(i, t):
    img = dark((10, 20, 28))
    ink = Ink()
    now = int(4 + t * 56)
    for x in range(4, 60):
        h = 12 + 10 * math.sin(x / 56.0 * 2 * math.pi - 1.0) + 2 * math.sin(x * 0.55)
        ink.d.line((x, 44 - h, x, 44), fill=(38, 84, 104, 255) if x > now else (64, 138, 152, 255))
        ink.d.point((x, 44 - h), fill=BLUE)
    ink.d.line((now, 8, now, 46), fill=AMBER)
    write(ink.d, 5, 50, "%02d" % int(t * 24), AMBER, True)
    write(ink.d, 24, 50, "FOG %d" % (6 + int(3 * math.sin(t * 2 * math.pi) + 3)), PALE, True)
    return rim(over(img, ink.array()))


def rows(i, left):
    """Departures: number, where to, when, a lamp. Every eight pictures a row is turned over."""
    data = (("1", "KESSAR", "0614", 0), ("4", "TOLL", "0702", 1), ("2", "VANT", "0745", 0), ("7", "ORRIN", "0830", 2), ("3", "SULL", "0911", 0), ("5", "MARR", "1020", 1), ("6", "HADE", "1145", 0), ("8", "LORN", "1230", 0))
    ink = Ink(128, 64)
    d = ink.d
    first = i // 8
    write(d, 4, 2, "BAY", PALE, True)
    write(d, 28, 2, "TO", PALE, True)
    write(d, 88, 2, "HOUR", PALE, True)
    d.line((3, 11, 124, 11), fill=(120, 190, 200, 255))
    for k in range(6):
        n, to, at, s = data[(first + k) % 8]
        y = 15 + k * 8
        turning = i % 8 < 2 and k == 5
        c = AMBER if s == 0 else TEAL if s == 1 else RED
        if turning:
            n, to, at = "0", "OOOOOO"[: 3 + i % 8 * 2], "8888"
        write(d, 8, y, n, PALE, True)
        write(d, 28, y, to, c, True)
        write(d, 88, y, at, PALE, True)
        if s != 1 or i % 4 < 2:
            d.rectangle((118, y + 1, 122, y + 5), fill=c)
    a = ink.array()
    return a[:, :64] if left else a[:, 64:]


@live("board_left", "departures (alpha, unlit), the left half: bay, where to")
def _(i, t):
    return rows(i, True)


@live("board_right", "the right half: when, a lamp")
def _(i, t):
    return rows(i, False)


def scan(img, i, strong=0.25):
    """What a picture of light has: lines, one brighter band that wanders down."""
    k = np.where(YY % 2 == 0, 1.0, 0.72)
    band = np.exp(-(((YY - i * T / FRAMES) + 32) % 64 - 32) ** 2 / 18.0)
    img[..., 3] = np.clip(img[..., 3] * k * (1.0 + band * strong), 0, 1)
    img[..., :3] = np.clip(img[..., :3] * (1.0 + band[..., None] * 0.3), 0, 1)
    return img


@live("globe", "the planet as a picture of light (alpha): it turns, a ring round it")
def _(i, t):
    out = np.zeros((T, T, 4))
    x, y = (XX - 31.5) / 24.0, (YY - 31.5) / 24.0
    r2 = x * x + y * y
    inside = r2 < 1.0
    z = np.sqrt(np.clip(1.0 - r2, 0, 1))
    tilt = 0.35
    yy = y * math.cos(tilt) - z * math.sin(tilt)
    zz = y * math.sin(tilt) + z * math.cos(tilt)
    lon = (np.arctan2(x, zz) / (2 * np.pi) + t) % 1.0
    lat = np.arcsin(np.clip(yy, -1, 1)) / np.pi + 0.5
    land = np.zeros((T, T))
    for u, v, su, sv, h in ((0.12, 0.38, 0.10, 0.12, 1.0), (0.24, 0.55, 0.07, 0.10, 0.9), (0.50, 0.34, 0.13, 0.09, 1.0), (0.58, 0.66, 0.09, 0.13, 0.9), (0.80, 0.48, 0.09, 0.17, 1.0), (0.93, 0.70, 0.06, 0.07, 0.8)):
        du = (lon - u + 0.5) % 1.0 - 0.5
        land += h * np.exp(-(du / su) ** 2 - ((lat - v) / sv) ** 2)
    land += (np.sin(lon * 2 * np.pi * 7) * np.sin(lat * 37)) * 0.12
    out[..., :3] = np.array((92, 190, 214)) / 255.0
    out[..., 3] = np.where(inside, 0.20 + 0.20 * (1 - z), 0)
    out[inside & (land > 0.55)] = (0.80, 0.95, 0.94, 0.78)
    out[inside & (np.abs(land - 0.55) < 0.07)] = (0.95, 1.0, 1.0, 0.95)
    grid = inside & ((np.abs((lon * 12) % 1.0 - 0.5) > 0.47) | (np.abs((lat * 6) % 1.0 - 0.5) > 0.47))
    out[grid] = np.maximum(out[grid], (0.55, 0.85, 0.92, 0.5))
    ring = np.abs(np.hypot(x / 1.26, (y + 0.02) / 0.32) - 1.0) < 0.05
    ring &= ~(inside & (y < 0))
    out[ring] = (0.95, 0.76, 0.42, 0.9)
    s = (np.arctan2((y + 0.02) / 0.32, x / 1.26) / (2 * np.pi)) % 1.0
    out[ring & (np.abs((s - t * 2) % 1.0 - 0.5) < 0.03)] = (1.0, 0.96, 0.84, 1.0)
    return scan(out, i)


@live("news", "a speaker's head and shoulders as a picture of light (alpha), it nods, words run under it")
def _(i, t):
    ink = Ink()
    d = ink.d
    nod = round(math.sin(t * 2 * math.pi * 2) * 1.0)
    sway = round(math.sin(t * 2 * math.pi) * 1.0)
    b, l, k = (96, 184, 210, 210), (190, 238, 244, 240), (38, 92, 112, 230)
    x, y = 32 + sway, 8 + nod
    d.polygon((12, 52, 17, 40, 28, 36, 36, 36, 47, 40, 52, 52), fill=b)
    d.polygon((26, 37, 32, 46, 38, 37), fill=l)
    d.rectangle((28, 30, 36, 38), fill=b)
    # A long skull with two crests: nobody from here.
    d.ellipse((x - 10, y, x + 10, y + 27), fill=b)
    d.polygon((x - 10, y + 10, x - 15, y - 2, x - 6, y + 3), fill=b)
    d.polygon((x + 10, y + 10, x + 15, y - 2, x + 6, y + 3), fill=b)
    d.ellipse((x - 7, y + 2, x + 7, y + 12), fill=l)
    blink = i in (9, 10, 25)
    for s in (-1, 1):
        if blink:
            d.line((x + s * 5 - 2, y + 14, x + s * 5 + 2, y + 14), fill=k)
        else:
            d.ellipse((x + s * 5 - 2, y + 12, x + s * 5 + 2, y + 16), fill=k)
    d.line((x, y + 15, x, y + 19), fill=l)
    m = (0, 1, 2, 1, 0, 2, 1, 0, 1, 2, 2, 1, 0, 0, 0, 1)[i % 16]
    d.rectangle((x - 3, y + 22, x + 3, y + 22 + m), fill=k)
    d.rectangle((2, 54, 61, 63), fill=(30, 84, 104, 210))
    s = "HARBOUR NEWS FOG AT 6 "
    off = int(t * len(s) * 6)
    write(d, 3 - off, 55, s + s, (240, 214, 150, 255), True)
    out = ink.array()
    out[:, :2] = 0
    out[:, -2:] = 0
    return scan(out, i)


@live("fish", "an advertisement of light (alpha): a fish jumps over a bowl that steams")
def _(i, t):
    ink = Ink()
    d = ink.d
    o, b, w = (240, 176, 92, 235), (96, 200, 208, 225), (226, 246, 240, 240)
    a = t * 2 * math.pi
    fx, fy = 32 + 17 * math.sin(a), 22 - 9 * math.cos(a * 2)
    s = 1 if math.cos(a) > 0 else -1
    d.ellipse((fx - 9, fy - 5, fx + 9, fy + 5), fill=o)
    d.polygon((fx - s * 8, fy, fx - s * 15, fy - 6, fx - s * 15, fy + 6), fill=o)
    d.rectangle((fx + s * 5 - 1, fy - 2, fx + s * 5, fy - 1), fill=(60, 40, 30, 255))
    d.line((fx - 3, fy - 4, fx - 3, fy + 4), fill=w)
    d.pieslice((14, 28, 50, 58), 0, 180, fill=b)
    d.rectangle((12, 42, 52, 44), fill=w)
    for k in range(3):
        x = 24 + k * 8
        for j in range(6):
            yy = 39 - j * 2 - (i // 2 + k) % 3
            if yy > 20:
                d.point((x + round(math.sin(j * 1.1 + a * 2 + k)), yy), fill=w)
    d.rectangle((24, 58, 40, 59), fill=w)
    return scan(ink.array(), i)


@live("chart", "the coast as a picture of light (alpha): lines of depth, seven lamps, the beam of one goes round")
def _(i, t):
    h = noise(501, 5) * 0.6 + noise(502, 9) * 0.3 + noise(503, 16) * 0.1
    h = h + (XX / 64.0 - 0.5) * 0.35
    out = np.zeros((T, T, 4))
    out[..., :3] = np.array((90, 186, 208)) / 255.0
    out[..., 3] = np.where(h < 0.5, 0.34, 0.10)
    for level, a in ((0.34, 0.5), (0.42, 0.6), (0.5, 1.0), (0.58, 0.55), (0.66, 0.5)):
        edge = (h < level) != (np.roll(h, 1, 0) < level)
        edge |= (h < level) != (np.roll(h, 1, 1) < level)
        out[edge] = (0.75, 0.94, 0.96, a)
    a = np.arctan2(YY - 30, XX - 42) / (2 * np.pi) % 1.0
    d = np.hypot(XX - 42, YY - 30)
    beam = np.clip(1.0 - ((t - a) % 1.0) * 9.0, 0, 1) * (d < 26)
    out[..., :3] = out[..., :3] * (1 - beam[..., None]) + np.array((1.0, 0.86, 0.55)) * beam[..., None]
    out[..., 3] = np.maximum(out[..., 3], beam * 0.75)
    for k, (x, y) in enumerate(((42, 30), (12, 12), (22, 26), (16, 46), (32, 52), (52, 50), (54, 12))):
        on = k == 0 or (i // 4 + k) % 4 != 0
        out[(np.abs(XX - x) + np.abs(YY - y)) < 2.6] = (1.0, 0.84, 0.5, 1.0) if on else (0.5, 0.4, 0.26, 0.9)
    out[0, :] = out[-1, :] = (0.8, 0.95, 0.96, 0.9)
    out[:, 0] = out[:, -1] = (0.8, 0.95, 0.96, 0.9)
    return scan(out, i, 0.2)


@live("warning", "a warning of light (alpha): a triangle that comes and goes, words: stop, papers")
def _(i, t):
    ink = Ink()
    d = ink.d
    a = int(150 + 100 * (0.5 + 0.5 * math.cos(t * 2 * math.pi * 4)))
    r = (240, 110, 80, a)
    for k in range(3):
        d.polygon((32, 3 + k * 2, 53 - k * 2, 37 - k, 11 + k * 2, 37 - k), outline=r)
    d.rectangle((30, 14, 33, 25), fill=r)
    d.rectangle((30, 28, 33, 31), fill=r)
    write(d, 9, 42, "STOP", (250, 214, 150, 255))
    write(d, 14, 57, "PAPERS", (240, 150, 110, 255), True)
    return scan(ink.array(), i)


@live("prices", "a list of prices of light (alpha): pictures, numbers, some change")
def _(i, t):
    ink = Ink()
    d = ink.d
    d.rectangle((1, 1, 62, 62), outline=(120, 206, 206, 230))
    write(d, 7, 4, "TODAY", PALE, True)
    d.line((4, 13, 59, 13), fill=(120, 206, 206, 230))
    for k, (p, n) in enumerate((("fish", 14), ("drop", 6), ("lamp", 32))):
        y = 16 + k * 15
        picto(d, 6, y, p, AMBER)
        v = n + ((i // 8 + k) % 3 - 1)
        s = "%02d" % v
        up = (i // 8 + k) % 3
        write(d, 26, y, s, PALE)
        if up != 1:
            im = Image.new("RGBA", (12, 14), (0, 0, 0, 0))
            picto(ImageDraw.Draw(im), 0, 0, "up" if up == 2 else "down", TEAL if up == 0 else RED)
            small = im.resize((6, 7), Image.NEAREST)
            ink.im.paste(small, (53, y + 4), small)
    return scan(ink.array(), i, 0.15)


LAMPS = ((232, 176, 88), (232, 78, 58), (104, 226, 190), (176, 226, 250))


@live("lamps", "small lamps of 8 pixels, 8 x 8: rows amber, red, teal, white (twice), columns burns, blinks slowly, twice and rests, swells, runs 1 to 3, flickers")
def _(i, t):
    out = np.zeros((T, T, 4))
    out[..., 3] = 1.0
    flicker = (rng(611).random((2, FRAMES)) > 0.2)
    for row in range(8):
        c = np.array(LAMPS[row % 4]) / 255.0
        for col in range(8):
            u = t + (0.5 if row >= 4 else 0.0)
            on = (1.0, 1.0 if (u * 4) % 1.0 < 0.5 else 0.0, 1.0 if (u * 4) % 1.0 < 0.14 or 0.26 < (u * 4) % 1.0 < 0.4 else 0.0, 0.5 + 0.5 * math.sin(u * 2 * math.pi * 2),
                  1.0 if int(u * 12) % 3 == 0 else 0.0, 1.0 if int(u * 12) % 3 == 1 else 0.0, 1.0 if int(u * 12) % 3 == 2 else 0.0, 1.0 if flicker[row // 4, i] else 0.25)[col]
            cell = np.ones((8, 8, 3)) * c * (0.24 + 0.76 * on)
            cell[2:6, 2:6] = np.clip(cell[2:6, 2:6] * (1.0 + 0.35 * on) + 0.22 * on, 0, 1)
            out[row * 8:row * 8 + 8, col * 8:col * 8 + 8, :3] = cell
    return out


@live("plasma", "what flows in a power cell (unlit): blue-green, upwards")
def _(i, t):
    n = noise(520, 8)
    m = noise(521, 16)
    up = np.roll(n, -int(t * T), 0) * 0.65 + np.roll(m, -int(t * T) * 2, 0) * 0.35
    img = flat((28, 96, 110))
    blend(img, (92, 214, 206), np.clip((up - 0.42) * 3.4, 0, 1))
    blend(img, (232, 252, 244), np.clip((up - 0.62) * 5.0, 0, 1))
    edge = np.minimum(XX, 63 - XX) / 14.0
    return mul(img, 0.55 + 0.45 * np.clip(edge, 0, 1))


@live("ticker", "words of light that run by (unlit), four bands: market, dock, tide, warning; each goes on where it began")
def _(i, t):
    img = dark((14, 16, 20))
    ink = Ink()
    for k, (s, c) in enumerate((("FRESH ", AMBER), ("DOCK 1", TEAL), ("FOG 6 ", BLUE), ("SLOW  ", RED))):
        # (Six signs of half size are 36 pixels; laid twice with a gap they fill the 64.)
        off = int(t * 64)
        for rep in range(-1, 3):
            write(ink.d, rep * 64 - off + 2, k * 16 + 4, s, c, True)
            ink.d.rectangle((rep * 64 - off + 46, k * 16 + 7, rep * 64 - off + 48, k * 16 + 9), fill=c)
    over(img, ink.array())
    for k in range(4):
        img[k * 16, :, :3] = 0.10
        img[k * 16 + 15, :, :3] = 0.05
    return img


@live("door", "a door panel's little screen: a ring that fills, a bar, then a sign that it is ready")
def _(i, t):
    img = dark((12, 24, 26))
    d = np.hypot(XX - 31.5, YY - 26)
    a = (np.arctan2(XX - 31.5, 26 - YY) / (2 * np.pi)) % 1.0
    ready = i >= 24
    blend(img, (44, 92, 90), ((d > 13) & (d < 18)) * 1.0)
    blend(img, (232, 176, 88) if not ready else (104, 226, 190), ((d > 13) & (d < 18) & (a <= (i / 24.0 if not ready else 1.0))) * 1.0)
    ink = Ink()
    picto(ink.d, 27, 19, "lamp" if not ready else "up", AMBER if not ready else TEAL)
    write(ink.d, 14, 50, "RING" if i % 8 < 5 or ready else "", PALE)
    return rim(over(img, ink.array()))


@live("ship", "a freighter as a drawing of light (alpha) that turns")
def _(i, t):
    out = np.zeros((T, T, 4))
    ink = Ink()
    pts = []
    # A blunt hull, two pods, a tower: lines in space, turned about the upright axis.
    def box(x0, y0, z0, x1, y1, z1, taper=1.0):
        c = [(x0, y0, z0), (x1, y0, z0 * taper), (x1, y0, z1 * taper), (x0, y0, z1), (x0, y1, z0), (x1, y1 * taper, z0 * taper), (x1, y1 * taper, z1 * taper), (x0, y1, z1)]
        for a, b in ((0, 1), (1, 2), (2, 3), (3, 0), (4, 5), (5, 6), (6, 7), (7, 4), (0, 4), (1, 5), (2, 6), (3, 7)):
            pts.append((c[a], c[b]))
    box(-1.0, -0.16, -0.32, 0.95, 0.22, 0.32, 0.5)
    box(-1.05, -0.24, -0.62, -0.15, 0.06, -0.40)
    box(-1.05, -0.24, 0.40, -0.15, 0.06, 0.62)
    box(-0.35, 0.22, -0.12, 0.05, 0.46, 0.12)
    a = t * 2 * math.pi

    def show(p):
        x, y, z = p
        u = x * math.cos(a) - z * math.sin(a)
        w = x * math.sin(a) + z * math.cos(a)
        return 31.5 + u * 25, 32 - (y * 0.94 - w * 0.34) * 25, w
    for p, q in sorted(pts, key=lambda s: -(show(s[0])[2] + show(s[1])[2])):
        x0, y0, w0 = show(p)
        x1, y1, w1 = show(q)
        k = 0.5 - 0.35 * (w0 + w1) / 2
        ink.d.line((x0, y0, x1, y1), fill=(int(110 + 110 * k), int(196 + 50 * k), int(214 + 36 * k), int(140 + 110 * k)))
    out = ink.array()
    ring = np.abs(np.hypot((XX - 31.5) / 28.0, (YY - 52) / 7.0) - 1.0) < 0.07
    out[ring] = (0.55, 0.86, 0.92, 0.7)
    return scan(out, i)


@live("sweep", "a ring on the ground before a projector (alpha): light that goes round")
def _(i, t):
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.arctan2(YY - 31.5, XX - 31.5) / (2 * np.pi) % 1.0
    out = np.zeros((T, T, 4))
    out[..., :3] = np.array((130, 220, 232)) / 255.0
    ring = np.exp(-((d - 27) / 1.6) ** 2) * (0.35 + 0.65 * np.clip(1.0 - ((t * 2 - a) % 0.5) * 3.0, 0, 1))
    inner = np.exp(-((d - 17) / 1.2) ** 2) * (0.3 + 0.6 * np.clip(1.0 - ((a + t) % 0.333) * 4.0, 0, 1))
    out[..., 3] = np.clip(ring + inner + 0.12 * (d < 27), 0, 1)
    return out


# --- Writing --------------------------------------------------------------------------------------------

def main():
    os.makedirs(FOLDER, exist_ok=True)
    if len(STILL) > COLS * COLS or len(MOVING) > LCOLS * LROWS:
        raise SystemExit("too many tiles")
    out = np.zeros((COLS * T, COLS * T, 4))
    for k, (_name, _comment, fn) in enumerate(STILL):
        out[k // COLS * T:(k // COLS + 1) * T, k % COLS * T:(k % COLS + 1) * T] = np.clip(fn(), 0, 1)
    Image.fromarray((out * 255 + 0.5).astype(np.uint8), "RGBA").save(os.path.join(FOLDER, "tech.png"))
    w, h = LCOLS * T, LROWS * T
    strip = np.zeros((h * FRAMES // 4, w * 4, 4))
    for i in range(FRAMES):
        for k, (_name, _comment, fn) in enumerate(MOVING):
            x, y = i % 4 * w + k % LCOLS * T, i // 4 * h + k // LCOLS * T
            strip[y:y + T, x:x + T] = np.clip(fn(i, i / FRAMES), 0, 1)
    Image.fromarray((strip * 255 + 0.5).astype(np.uint8), "RGBA").save(os.path.join(FOLDER, "live.png"))
    with open(os.path.join(FOLDER, "live.png.mcmeta"), "w") as f:
        json.dump({"animation": {"width": w, "height": h, "frametime": FRAME_TIME}}, f)
        f.write("\n")
    lines = ["package com.phiro.sabercraft.client.interior.tiles;", "",
             "/**", " * Phase 34: the tiles of {@code tools/gen_osmara_tech.py}, written by it: do not edit by hand. Those from {@link #TECH} on lie in", " * {@code interior/tech.png}, those from {@link #LIVE} on in {@code interior/live.png}, whose pictures the game changes by itself. Only for", " * what is baked into the planet's land (props).", " */", "public final class TechTiles {",
             "\t/** The first tile that stands still, and how many are in a row. */", "\tpublic static final int TECH = %d;" % TECH, "\tpublic static final int TECH_ROW = %d;" % COLS,
             "\t/** The first tile that moves, how many are in a row, how many rows. */", "\tpublic static final int LIVE = %d;" % LIVE, "\tpublic static final int LIVE_ROW = %d;" % LCOLS, "\tpublic static final int LIVE_ROWS = %d;" % LROWS,
             "\t/** The signs of the script in the order of their tiles (letters, numbers), and the names of the marks after them. */",
             "\tpublic static final String SIGNS = \"%s0123456789\";" % LETTERS, "\tpublic static final java.util.List<String> MARKS = java.util.List.of(%s);" % ", ".join('"%s"' % s for s in SIGNS[36:]), ""]
    for first, tiles in ((TECH, STILL), (LIVE, MOVING)):
        for k, (name, comment, _fn) in enumerate(tiles):
            lines += ["\t/** %s */" % comment, "\tpublic static final int %s = %d;" % (name.upper(), first + k)]
        lines.append("")
    lines += ["\tprivate TechTiles() {", "\t}", "}", ""]
    with open(JAVA, "w") as f:
        f.write("\n".join(lines))
    print(len(STILL), "still,", len(MOVING), "moving;", os.path.getsize(os.path.join(FOLDER, "tech.png")), "+", os.path.getsize(os.path.join(FOLDER, "live.png")), "bytes")
    if "--sheet" in sys.argv:
        s = 150
        n = len(STILL) + len(MOVING) * 2
        im = Image.new("RGB", (10 * s, (n + 9) // 10 * (s + 12)), (70, 66, 84))
        d = ImageDraw.Draw(im)
        pics = [(name, out[k // COLS * T:(k // COLS + 1) * T, k % COLS * T:(k % COLS + 1) * T]) for k, (name, _c, _f) in enumerate(STILL)]
        for i in (5, 21):
            pics += [("%s %d" % (name, i), strip[i // 4 * h + k // LCOLS * T:][:T, i % 4 * w + k % LCOLS * T:][:, :T]) for k, (name, _c, _f) in enumerate(MOVING)]
        for k, (name, a) in enumerate(pics):
            p = Image.fromarray((a * 255).astype(np.uint8), "RGBA").resize((s - 6, s - 6), Image.NEAREST)
            im.paste(p, (k % 10 * s, k // 10 * (s + 12)), p)
            d.text((k % 10 * s + 2, k // 10 * (s + 12) + s - 5), name, fill=(255, 255, 255))
        im.save(sys.argv[sys.argv.index("--sheet") + 1])


if __name__ == "__main__":
    main()
