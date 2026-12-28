"""Paints the block textures of the planet (Phase 34): textures/block/osmara/*.png, 32 x 32 pixels.

Everything is painted here in code (noise, courses of stone, plates and rivets, cracks); nothing is
taken from films or games. Which vanilla block carries which texture is in OsmaraBlocks.java; the
names must match. A name with several variants is written as name_1.png, name_2.png, ...; "_top" is
the texture of top and bottom, "_glow" the part that shines (alpha = brightness).

    python3 tools/gen_osmara_blocks.py            -> all textures + the atlas entry
    python3 tools/gen_osmara_blocks.py --sheet F  -> also a labelled overview at F
"""
import json
import os
import sys

import math
import numpy as np
from PIL import Image, ImageDraw

N = 32
OUT = os.path.join("src", "client", "resources", "assets", "sabercraft", "textures", "block", "osmara")
ATLAS = os.path.join("src", "client", "resources", "assets", "minecraft", "atlases", "blocks.json")
PAINT = []


def tex(name, variants=1):
    def wrap(fn):
        PAINT.append((name, variants, fn))
        return fn
    return wrap


# --- Helpers -------------------------------------------------------------------------------------

def rng(seed):
    return np.random.default_rng(seed)


def noise(seed, cells, size=N):
    """Tileable value noise, 0..1."""
    grid = rng(seed).random((cells, cells))
    t = np.arange(size) * cells / size
    i = np.floor(t).astype(int)
    f = t - i
    f = f * f * (3 - 2 * f)
    a, b = i % cells, (i + 1) % cells
    fx, fy = f[None, :], f[:, None]
    return (grid[np.ix_(a, a)] * (1 - fx) + grid[np.ix_(a, b)] * fx) * (1 - fy) + (grid[np.ix_(b, a)] * (1 - fx) + grid[np.ix_(b, b)] * fx) * fy


def fbm(seed, base=4, octaves=3):
    out, amp, total = np.zeros((N, N)), 1.0, 0.0
    for o in range(octaves):
        out += noise(seed * 31 + o * 7, min(N, base * 2 ** o)) * amp
        total += amp
        amp *= 0.55
    return out / total


def px(seed):
    return rng(seed * 977 + 5).random((N, N))


def flat(rgb):
    img = np.ones((N, N, 4))
    img[..., :3] = np.array(rgb) / 255.0
    return img


def mul(img, f):
    img[..., :3] = np.clip(img[..., :3] * (f[..., None] if np.ndim(f) == 2 else f), 0, 1)
    return img


def blend(img, rgb, a):
    a = np.clip(a, 0, 1)
    a = a[..., None] if np.ndim(a) == 2 else a
    img[..., :3] = img[..., :3] * (1 - a) + np.array(rgb) / 255.0 * a
    return img


def stone(rgb, seed, rough=0.22, fine=0.10, base=4):
    """A stone face: soft patches and grain, quantised a little so that it reads as pixels."""
    img = flat(rgb)
    v = 1.0 + (fbm(seed, base, 3) - 0.5) * 2 * rough + (px(seed) - 0.5) * 2 * fine
    v = np.round(v * 22) / 22
    return mul(img, v)


def relief(img, h, k=0.9):
    """Light from the upper left on a height field (tileable)."""
    d = (h - np.roll(np.roll(h, 1, 0), 1, 1)) * k
    return mul(img, np.clip(1.0 + d, 0.45, 1.55))


def worley(seed, points):
    """Distance to the nearest and second nearest of some points (tileable), and which."""
    r = rng(seed)
    p = r.random((points, 2)) * N
    yy, xx = np.mgrid[0:N, 0:N] + 0.5
    best, second, who = np.full((N, N), 1e9), np.full((N, N), 1e9), np.zeros((N, N), int)
    for k, (py, qx) in enumerate(p):
        dy = np.abs(yy - py)
        dx = np.abs(xx - qx)
        d = np.hypot(np.minimum(dy, N - dy), np.minimum(dx, N - dx))
        nearer = d < best
        second = np.where(nearer, best, np.minimum(second, d))
        who = np.where(nearer, k, who)
        best = np.where(nearer, d, best)
    return best, second, who


def cracks(img, seed, points, rgb, strength=0.6, width=1.0):
    a, b, _ = worley(seed, points)
    return blend(img, rgb, np.clip(1.0 - (b - a) / width, 0, 1) * strength)


def bricks(rgb, seed, bw, bh, mortar, gap=1, vary=0.16, offset=True, rough=0.14, fine=0.08):
    img = stone(rgb, seed, rough, fine)
    r = rng(seed + 400)
    f = np.ones((N, N))
    edge = np.zeros((N, N), bool)
    for row in range(N // bh):
        shift = (bw // 2 if row % 2 else 0) if offset else 0
        tones = 1.0 + (r.random(N // bw + 1) - 0.5) * 2 * vary
        for col in range(N // bw):
            x0 = (col * bw + shift) % N
            y0 = row * bh
            for i in range(bw):
                x = (x0 + i) % N
                f[y0:y0 + bh, x] *= tones[col]
                if i >= bw - gap:
                    edge[y0:y0 + bh, x] = True
                if i == 0:
                    f[y0:y0 + bh - gap, x] *= 1.10
            for i in range(bw - gap):
                f[y0, (x0 + i) % N] *= 1.13
                f[y0 + bh - gap - 1, (x0 + i) % N] *= 0.86
        edge[(row + 1) * bh - gap:(row + 1) * bh, :] = True
    mul(img, f)
    return blend(img, mortar, edge * 0.92)


def planks(rgb, seed, count=4, vertical=False, gap=0.5, grain=0.16):
    img = flat(rgb)
    r = rng(seed)
    w = N // count
    f = np.ones((N, N))
    for k in range(count):
        tone = 1.0 + (r.random() - 0.5) * 0.26
        streak = noise(seed * 13 + k, 8)[:, :1] * 0.5 + r.random((N, 1)) * 0.5
        lines = np.repeat(r.random((w, 1)), N, 1) * 0.6 + noise(seed + k * 9, 16)[:w, :] * 0.4
        f[k * w:(k + 1) * w, :] = tone * (1.0 + (lines - 0.5) * 2 * grain)
        f[k * w, :] *= 1.10
        f[(k + 1) * w - 1, :] *= gap
        joint = r.integers(0, N)
        f[k * w:(k + 1) * w - 1, joint] *= 0.62
        for dx in (2, N - 2):
            if r.random() < 0.8:
                f[k * w + w // 2, (joint + dx) % N] *= 0.55
    if vertical:
        f = f.T
    return mul(img, f)


def plates(rgb, seed, size=16, rust=0.0, rust_rgb=(138, 82, 50), chips=0.0, chip_rgb=(120, 122, 124), rivets=True, layout=None):
    """Riveted ship plates with paint worn off, streaks of rust running down."""
    img = stone(rgb, seed, 0.08, 0.035, 2)
    r = rng(seed + 71)
    f = np.ones((N, N))
    boxes = layout or [(x, y, x + size, y + size) for y in range(0, N, size) for x in range(0, N, size)]
    for x0, y0, x1, y1 in boxes:
        f[y0:y1, x0:x1] *= 1.0 + (r.random() - 0.5) * 0.12
        f[y0, x0:x1] *= 1.14
        f[y0:y1, x0] *= 1.08
        f[y1 - 1, x0:x1] *= 0.66
        f[y0:y1, x1 - 1] *= 0.74
        if rivets:
            for y in (y0 + 2, y1 - 4):
                for x in range(x0 + 2, x1 - 2, 4):
                    f[y, x] *= 1.25
                    f[y + 1, x] *= 0.72
    mul(img, f)
    if chips:
        m = fbm(seed + 5, 5, 3) + (px(seed + 6) - 0.5) * 0.16
        blend(img, chip_rgb, (m > 1.0 - chips) * 0.9)
    if rust:
        m = fbm(seed + 9, 4, 3) + (px(seed + 10) - 0.5) * 0.18
        blend(img, rust_rgb, np.clip((m - (1.0 - rust)) * 7, 0, 0.92))
        for _ in range(int(rust * 14)):
            x = r.integers(0, N)
            y = r.integers(0, N)
            n = r.integers(5, 16)
            for i in range(n):
                blend(img[(y + i) % N:(y + i) % N + 1, x:x + 1], rust_rgb, 0.55 * (1 - i / n))
    return img


def glow(mask, rgb):
    img = np.zeros((N, N, 4))
    img[..., :3] = np.array(rgb) / 255.0
    img[..., 3] = np.clip(mask, 0, 1)
    return img


def disc(cx, cy, r, soft=1.0):
    yy, xx = np.mgrid[0:N, 0:N] + 0.5
    return np.clip((r - np.hypot(xx - cx, yy - cy)) / soft + 0.5, 0, 1)


# --- The land ------------------------------------------------------------------------------------

def strata(rgb, seed, bands):
    img = stone(rgb, seed, 0.17, 0.07)
    h = fbm(seed + 3, 4, 3)
    r = rng(seed)
    f = np.ones((N, N))
    y = 0
    wob = (noise(seed + 8, 4)[:1, :] * 3).astype(int)
    while y < N:
        t = int(r.integers(2, 7))
        tone = 1.0 + (r.random() - 0.5) * bands
        for x in range(N):
            for k in range(t):
                f[(y + k + wob[0, x]) % N, x] = tone * (1.08 if k == 0 else 0.90 if k == t - 1 else 1.0)
        y += t
    mul(img, f)
    return relief(img, h, 1.6)


@tex("shelfstone", 3)
def _(v):
    img = strata((190, 168, 134), 100 + v, 0.14)
    return cracks(img, 120 + v, 5, (112, 94, 74), 0.45, 0.9)


@tex("shelfstone_band", 2)
def _(v):
    return strata((216, 200, 170), 140 + v, 0.10)


@tex("shelfstone_dark", 2)
def _(v):
    return cracks(strata((139, 116, 97), 160 + v, 0.18), 165 + v, 5, (80, 64, 54), 0.5, 1.0)


@tex("barnacle_stone", 2)
def _(v):
    img = strata((150, 141, 124), 180 + v, 0.16)
    r = rng(190 + v)
    for _i in range(26):
        x, y, s = r.random() * N, r.random() * N, 1.2 + r.random() * 1.5
        for ox in (-N, 0, N):
            for oy in (-N, 0, N):
                blend(img, (214, 208, 192), disc(x + ox, y + oy, s) * 0.95)
                blend(img, (84, 78, 70), disc(x + ox, y + oy, s * 0.42, 0.7))
    return img


@tex("salt_turf_top")
def _(v):
    return turf(200)


def turf(seed):
    img = flat((168, 158, 118))
    h = fbm(seed, 6, 3)
    mul(img, 1.0 + (h - 0.5) * 0.45 + (px(seed) - 0.5) * 0.34)
    blend(img, (201, 188, 134), (px(seed + 1) > 0.86) * 0.7)
    blend(img, (126, 128, 98), (px(seed + 2) > 0.88) * 0.65)
    blend(img, (222, 214, 196), (px(seed + 3) > 0.975) * 0.9)
    return img


@tex("salt_turf", 3)
def _(v):
    img = stone((139, 111, 84), 210 + v, 0.22, 0.10)
    blend(img, (170, 150, 118), (px(214 + v) > 0.93) * 0.8)
    edge = (3 + noise(217 + v, 8)[0] * 4 + (rng(220 + v).random(N) - 0.4) * 3).astype(int)
    top = turf(223 + v)
    for x in range(N):
        e = max(2, edge[x])
        img[:e, x] = top[:e, x]
        img[e, x, :3] *= 0.72
    return img


def heather(seed):
    img = turf(seed)
    h = fbm(seed + 4, 7, 3)
    blend(img, (122, 92, 88), np.clip((h - 0.42) * 6, 0, 1) * 0.75)
    blend(img, (178, 112, 124), ((px(seed + 5) > 0.84) & (h > 0.46)) * 0.75)
    blend(img, (98, 98, 72), (px(seed + 6) > 0.86) * 0.6)
    return img


@tex("heath_top")
def _(v):
    return heather(1200)


@tex("heath", 2)
def _(v):
    img = stone((130, 104, 80), 1210 + v, 0.22, 0.10)
    edge = (4 + noise(1217 + v, 8)[0] * 4 + (rng(1220 + v).random(N) - 0.4) * 3).astype(int)
    top = heather(1223 + v)
    for x in range(N):
        e = max(2, edge[x])
        img[:e, x] = top[:e, x]
        img[e, x, :3] *= 0.72
    return img


def mossy(seed):
    img = flat((126, 132, 92))
    h = fbm(seed, 6, 3)
    mul(img, 1.0 + (h - 0.5) * 0.4 + (px(seed) - 0.5) * 0.26)
    blend(img, (158, 158, 104), (px(seed + 1) > 0.86) * 0.6)
    blend(img, (92, 104, 82), (px(seed + 2) > 0.86) * 0.6)
    return img


@tex("shelf_moss_top")
def _(v):
    return mossy(1240)


@tex("shelf_moss", 2)
def _(v):
    img = stone((128, 104, 80), 1250 + v, 0.22, 0.10)
    edge = (4 + noise(1257 + v, 8)[0] * 5 + (rng(1260 + v).random(N) - 0.4) * 3).astype(int)
    top = mossy(1263 + v)
    for x in range(N):
        e = max(2, edge[x])
        img[:e, x] = top[:e, x]
        img[e, x, :3] *= 0.72
    return img


@tex("road", 2)
def _(v):
    img = stone((158, 136, 108), 230 + v, 0.15, 0.10)
    a, b, who = worley(234 + v, 26)
    tone = rng(237 + v).random(26)
    stones = (b - a > 1.2) & (tone[who] > 0.45)
    blend(img, (186, 172, 148), stones * 0.75)
    mul(img, np.where(stones, 0.9 + tone[who] * 0.25, 1.0))
    return img


@tex("salt", 3)
def _(v):
    img = flat((233, 230, 222))
    h = fbm(240 + v, 4, 4)
    mul(img, 1.0 + (h - 0.5) * 0.10 + (px(243 + v) - 0.5) * 0.045)
    blend(img, (208, 214, 214), np.clip((fbm(246 + v, 3, 2) - 0.55) * 3, 0, 0.5))
    return relief(img, fbm(249 + v, 8, 2), 0.35)


@tex("salt_cracked", 2)
def _(v):
    img = flat((240, 238, 231))
    mul(img, 1.0 + (fbm(255 + v, 6, 3) - 0.5) * 0.12 + (px(256 + v) - 0.5) * 0.06)
    return cracks(img, 258 + v, 7, (176, 174, 166), 0.7, 1.1)


@tex("salt_dirty", 2)
def _(v):
    img = flat((205, 194, 172))
    mul(img, 1.0 + (fbm(262 + v, 4, 4) - 0.5) * 0.3 + (px(263 + v) - 0.5) * 0.09)
    blend(img, (236, 232, 222), np.clip((fbm(265 + v, 5, 3) - 0.55) * 6, 0, 0.8))
    return img


@tex("seafloor", 3)
def _(v):
    img = flat((158, 148, 131))
    yy, xx = np.mgrid[0:N, 0:N]
    wave = np.sin((yy + 2.2 * np.sin(xx * 2 * np.pi / N + v)) * 2 * np.pi / 8)
    mul(img, 1.0 + wave * 0.055 + (fbm(270 + v, 4, 3) - 0.5) * 0.22 + (px(273 + v) - 0.5) * 0.10)
    blend(img, (214, 206, 188), (px(276 + v) > 0.982) * 0.8)
    return img


@tex("ripple_sand", 3)
def _(v):
    img = flat((207, 190, 156))
    yy, xx = np.mgrid[0:N, 0:N]
    wave = np.sin((yy + 1.8 * np.sin(xx * 2 * np.pi / N + v * 2.1) + 0.8 * np.sin(xx * 4 * np.pi / N + v)) * 2 * np.pi / 5.333)
    mul(img, 1.0 + wave * 0.05 + (fbm(1270 + v, 4, 3) - 0.5) * 0.12 + (px(1273 + v) - 0.5) * 0.08)
    return blend(img, (236, 226, 204), (px(1276 + v) > 0.975) * 0.7)


@tex("dried_mud", 2)
def _(v):
    img = stone((150, 114, 88), 1280 + v, 0.16, 0.08)
    a, b, who = worley(1283 + v, 9)
    mul(img, 0.92 + rng(1284 + v).random(9)[who] * 0.18)
    lip = np.clip(1.0 - np.abs(b - a - 2.2) / 1.0, 0, 1)
    blend(img, (184, 148, 118), lip * 0.55)
    return blend(img, (92, 66, 52), np.clip(1.4 - (b - a), 0, 1) * 0.8)


@tex("algae_crust", 2)
def _(v):
    img = stone((134, 128, 100), 1290 + v, 0.18, 0.12)
    h = fbm(1293 + v, 5, 3)
    blend(img, (112, 78, 84), np.clip((h - 0.55) * 7, 0, 1) * 0.55)
    blend(img, (96, 110, 84), np.clip((0.42 - h) * 7, 0, 1) * 0.55)
    blend(img, (176, 164, 130), (px(1296 + v) > 0.93) * 0.6)
    return img


@tex("shell_grit", 2)
def _(v):
    img = flat((172, 158, 138))
    mul(img, 1.0 + (fbm(280 + v, 5, 3) - 0.5) * 0.2 + (px(283 + v) - 0.5) * 0.2)
    r = rng(286 + v)
    for _i in range(30):
        x, y = r.integers(0, N, 2)
        c = [(224, 214, 198), (206, 170, 150), (188, 190, 184), (150, 128, 112)][r.integers(0, 4)]
        img[y, x, :3] = np.array(c) / 255
        img[y, (x + 1) % N, :3] = np.array(c) / 255 * 0.9
        img[(y + 1) % N, x, :3] = np.array(c) / 255 * 0.72
    return img


@tex("abyss_stone", 3)
def _(v):
    img = strata((52, 60, 74), 290 + v, 0.22)
    return cracks(img, 295 + v, 6, (26, 30, 42), 0.6, 1.0)


@tex("abyss_band", 2)
def _(v):
    return strata((84, 98, 112), 1300 + v, 0.18)


@tex("deep_silt", 2)
def _(v):
    img = flat((88, 98, 106))
    mul(img, 1.0 + (fbm(1310 + v, 4, 3) - 0.5) * 0.26 + (px(1313 + v) - 0.5) * 0.12)
    blend(img, (132, 140, 142), (px(1316 + v) > 0.96) * 0.7)
    return blend(img, (56, 64, 76), (px(1319 + v) > 0.93) * 0.6)


def vein(v):
    a, b, _w = worley(305 + v, 4)
    return np.clip(1.0 - (b - a) / 1.3, 0, 1) * np.clip(fbm(308 + v, 4, 2) * 2.2 - 0.6, 0, 1)


@tex("abyss_vein", 2)
def _(v):
    img = strata((50, 58, 73), 300 + v, 0.2)
    return blend(img, (60, 150, 160), vein(v) * 0.8)


@tex("abyss_vein_glow", 2)
def _(v):
    return glow(vein(v) * 0.75, (96, 226, 220))


@tex("leviathan_bone", 2)
def _(v):
    img = flat((221, 209, 183))
    h = noise(310 + v, 4) * 0.4 + np.repeat(noise(312 + v, 16)[:, :1], N, 1) * 0.6
    mul(img, 1.0 + (h - 0.5) * 0.26 + (px(314 + v) - 0.5) * 0.07)
    a, _b, _w = worley(316 + v, 22)
    blend(img, (142, 126, 104), np.clip(1.5 - a, 0, 1) * 0.75)
    return img


def kelp(rgb, seed):
    img = flat(rgb)
    cols = np.repeat(noise(seed, 16)[:1, :], N, 0) * 0.7 + noise(seed + 1, 8) * 0.3
    mul(img, 0.72 + cols * 0.6 + (px(seed + 2) - 0.5) * 0.08)
    return img


@tex("kelpstone", 2)
def _(v):
    return kelp((92, 108, 100), 320 + v)


@tex("kelpstone_top")
def _(v):
    img = flat((104, 116, 106))
    yy, xx = np.mgrid[0:N, 0:N] + 0.5
    d = np.hypot(xx - 16, yy - 16) + noise(325, 6) * 3
    return mul(img, 0.85 + 0.2 * np.sin(d * 1.3))


@tex("kelpstone_lit", 2)
def _(v):
    img = kelp((86, 112, 104), 330 + v)
    return blend(img, (120, 230, 190), kelpvein(v) * 0.8)


def kelpvein(v):
    yy, xx = np.mgrid[0:N, 0:N]
    out = np.zeros((N, N))
    r = rng(335 + v)
    for _i in range(3):
        c = r.random() * N
        a = 1.5 + r.random() * 2
        line = np.abs((xx - c - a * np.sin(yy * 2 * np.pi / N * r.integers(1, 3)) + N / 2) % N - N / 2)
        out = np.maximum(out, np.clip(1.5 - line, 0, 1))
    return out * np.clip(noise(338 + v, 4) * 1.6 - 0.1, 0, 1)


@tex("kelpstone_lit_glow", 2)
def _(v):
    return glow(kelpvein(v) * 0.85, (130, 250, 205))


@tex("kelpstone_lit_top")
def _(v):
    img = flat((104, 128, 116))
    blend(img, (150, 245, 205), disc(16, 16, 5, 4) * 0.7)
    return mul(img, 1.0 + (noise(340, 8) - 0.5) * 0.3)


def coral(rgb, seed):
    img = flat(rgb)
    a, b, _w = worley(seed, 30)
    mul(img, 0.72 + np.clip(a / 4.0, 0, 1) * 0.42 + (px(seed) - 0.5) * 0.1)
    return blend(img, tuple(int(c * 0.45) for c in rgb), np.clip(0.9 - a, 0, 1))


@tex("coral_rose")
def _(v):
    return coral((205, 160, 150), 350)


@tex("coral_ochre")
def _(v):
    return coral((206, 176, 122), 352)


@tex("coral_teal")
def _(v):
    return coral((136, 168, 160), 354)


# --- The harbour ---------------------------------------------------------------------------------

@tex("quay_block", 2)
def _(v):
    img = bricks((128, 124, 118), 400 + v, 32, 16, (70, 68, 66), 1, 0.12, False, 0.2, 0.09)
    blend(img, (212, 208, 196), np.clip((fbm(404 + v, 4, 3) - 0.62) * 5, 0, 0.55))
    return img


@tex("cobbles", 3)
def _(v):
    a, b, who = worley(410 + v, 30)
    tone = rng(414 + v).random(30)
    img = flat((139, 132, 122))
    mul(img, 0.76 + tone[who] * 0.42 + np.clip(b - a, 0, 3) * 0.05 + (px(417 + v) - 0.5) * 0.07)
    return blend(img, (203, 196, 180), np.clip(1.0 - (b - a) / 0.9, 0, 1) * 0.8)


@tex("cobbles_wet", 2)
def _(v):
    a, b, who = worley(420 + v, 30)
    tone = rng(424 + v).random(30)
    img = flat((92, 92, 92))
    mul(img, 0.72 + tone[who] * 0.4 + np.clip(b - a, 0, 3) * 0.07)
    blend(img, (168, 184, 190), ((b - a > 2.6) & (tone[who] > 0.6)) * 0.35)
    return blend(img, (58, 60, 62), np.clip(1.0 - (b - a) / 0.9, 0, 1) * 0.9)


@tex("hull_white", 3)
def _(v):
    return plates((205, 198, 182), 430 + v, 16, [0.22, 0.34, 0.28][v], chips=0.2, chip_rgb=(150, 146, 138), layout=LAYOUTS[v])


LAYOUTS = [
    [(0, 0, 32, 16), (0, 16, 16, 32), (16, 16, 32, 32)],
    [(0, 0, 16, 32), (16, 0, 32, 16), (16, 16, 32, 32)],
    [(0, 0, 20, 12), (20, 0, 32, 12), (0, 12, 32, 32)],
]


@tex("hull_rust", 3)
def _(v):
    img = plates((139, 86, 56), 440 + v, 16, 0.0, layout=LAYOUTS[v])
    mul(img, 0.82 + fbm(444 + v, 5, 3) * 0.4)
    blend(img, (184, 116, 66), np.clip((fbm(447 + v, 6, 3) - 0.55) * 5, 0, 0.7))
    return blend(img, (84, 54, 42), np.clip((fbm(450 + v, 4, 3) - 0.6) * 5, 0, 0.7))


@tex("hull_teal", 3)
def _(v):
    return plates((78, 126, 124), 455 + v, 16, [0.25, 0.36, 0.2][v], chips=0.24, chip_rgb=(142, 148, 142), layout=LAYOUTS[v])


@tex("hull_red", 2)
def _(v):
    return plates((156, 74, 58), 460 + v, 16, 0.22, chips=0.24, chip_rgb=(170, 158, 144), layout=LAYOUTS[v])


@tex("hull_grey", 3)
def _(v):
    return plates((124, 126, 127), 465 + v, 16, [0.2, 0.3, 0.12][v], layout=LAYOUTS[v])


@tex("hull_yellow", 2)
def _(v):
    return plates((200, 156, 72), 470 + v, 16, 0.26, chips=0.26, chip_rgb=(150, 142, 128), layout=LAYOUTS[v + 1])


def portholes():
    m = np.zeros((N, N))
    for x in (8, 24):
        m = np.maximum(m, disc(x, 14, 4.3, 0.8))
    return m


@tex("portholes")
def _(v):
    img = plates((150, 146, 138), 475, 32, 0.2)
    for x in (8, 24):
        blend(img, (92, 78, 58), disc(x, 14, 6.0, 0.7))
        blend(img, (182, 160, 118), (disc(x - 0.5, 13.5, 6.0, 0.7) - disc(x, 14, 5.0, 0.7)).clip(0, 1) * 0.7)
        blend(img, (255, 214, 140), disc(x, 14, 4.3, 0.8))
    return img


@tex("portholes_glow")
def _(v):
    return glow(portholes(), (255, 206, 128))


@tex("grating")
def _(v):
    img = flat((98, 100, 102))
    f = np.ones((N, N)) * 0.42
    for i in range(N):
        for j in range(N):
            if (i + j) % 8 < 2 or (i - j) % 8 < 2:
                f[i, j] = 1.0 + 0.2 * ((i + j) % 8 == 0)
    mul(img, f)
    f2 = np.ones((N, N))
    f2[0, :] = f2[:, 0] = 1.3
    f2[-1, :] = f2[:, -1] = 0.7
    mul(img, f2)
    return blend(img, (134, 84, 56), np.clip((fbm(480, 4, 3) - 0.6) * 5, 0, 0.6))


@tex("deck_plate", 2)
def _(v):
    img = stone((112, 114, 115), 485 + v, 0.1, 0.05)
    f = np.ones((N, N))
    for y in range(0, N, 8):
        for x in range(0, N, 8):
            o = 4 if (y // 8) % 2 else 0
            for i in range(4):
                a, b = (y + 2 + i) % N, (x + o + (2 + i if (x // 8) % 2 else 5 - i)) % N
                f[a, b] = 1.32
                f[(a + 1) % N, b] = 0.8
    mul(img, f)
    return blend(img, (138, 90, 62), np.clip((fbm(488 + v, 4, 3) - 0.62) * 5, 0, 0.6))


def composite(seed):
    """What the walls are cast from: grey-brown shelf cement with shell in it, a net of thin steel showing here and there."""
    img = stone((148, 134, 116), seed, 0.16, 0.12, 6)
    f = np.ones((N, N))
    f[3::7, :] *= 0.80
    f[:, 2::7] *= 0.84
    mul(img, f)
    return blend(img, (214, 204, 182), (px(seed + 9) > 0.965) * 0.7)


def plaster(rgb, seed, kind):
    """Smooth coating sprayed on in fields, with a groove between two of them: whole (0), chipped (1), chipped and mended with a plate (2)."""
    img = flat(rgb)
    mul(img, 1.0 + (fbm(seed, 3, 4) - 0.5) * 0.15 + (px(seed + 1) - 0.5) * 0.045)
    f = np.ones((N, N))
    # The groove goes on from cell to cell; what the wind carries has run down from it.
    f[30, :] *= 0.70
    f[31, :] *= 0.86
    f[0, :] *= 1.09
    streak = np.repeat(noise(seed + 7, 16)[:1, :], N, 0) * np.linspace(1.0, 0.0, N)[:, None]
    f *= 1.0 - np.clip(streak - 0.45, 0, 1) * 0.34
    mul(img, f)
    if kind:
        hole = fbm(seed + 2, 4, 3) + (px(seed + 3) - 0.5) * 0.05
        under = composite(seed + 4)
        m = hole > (0.68 if kind == 1 else 0.72)
        img[m] = under[m]
        mul(img, np.where(m & ~np.roll(m, 1, 0), 0.62, 1.0))
        mul(img, np.where(~m & np.roll(m, 1, 0), 1.12, 1.0))
    if kind == 2:
        x0, y0, x1, y1 = 5, 9, 22, 22
        plate = plates((168, 166, 158), seed + 31, 32, 0.16, rivets=False)
        img[y0:y1, x0:x1] = plate[y0:y1, x0:x1]
        g = np.ones((N, N))
        g[y0, x0:x1] = 1.22
        g[y0:y1, x0] = 1.12
        g[y1 - 1, x0:x1] = 0.62
        g[y0:y1, x1 - 1] = 0.72
        g[y1, x0 + 1:x1 + 1] = 0.72
        for y in (y0 + 2, y1 - 4):
            for x in (x0 + 2, x0 + 8, x1 - 4):
                g[y, x] = 1.3
                g[y + 1, x] = 0.6
        mul(img, g)
    return img


@tex("plaster_sand", 3)
def _(v):
    return plaster((216, 197, 163), 500 + v * 10, v)


@tex("plaster_blue", 3)
def _(v):
    return plaster((133, 160, 164), 530 + v * 10, v)


@tex("plaster_rose", 2)
def _(v):
    return plaster((201, 150, 130), 560 + v * 10, v)


@tex("tiles_sea", 2)
def _(v):
    img = bricks((74, 132, 132), 580 + v, 8, 8, (196, 190, 174), 1, 0.3, False, 0.06, 0.05)
    r = rng(584 + v)
    for _i in range(5):
        x, y = r.integers(0, 4, 2) * 8
        blend(img[y:y + 7, x:x + 7], (222, 214, 190), 0.6)
    return img


@tex("tiles_floor", 2)
def _(v):
    img = flat((176, 160, 136))
    f = np.ones((N, N))
    yy, xx = np.mgrid[0:N, 0:N]
    check = ((yy // 16 + xx // 16) % 2) == 0
    blend(img, (108, 116, 114), check * 0.85)
    mul(img, 1.0 + (fbm(590 + v, 4, 3) - 0.5) * 0.24 + (px(592 + v) - 0.5) * 0.06)
    f[yy % 16 == 15] = 0.68
    f[xx % 16 == 15] = 0.68
    f[yy % 16 == 0] = 1.1
    mul(img, f)
    return cracks(img, 594 + v, 3, (80, 74, 66), 0.4, 0.8)


def machine(seed, lit):
    img = plates((96, 100, 102), seed, 16, 0.18, layout=LAYOUTS[seed % 3])
    r = rng(seed)
    m = np.zeros((N, N))
    for x0, y0, x1, y1 in ((3, 3, 13, 13), (19, 3, 29, 13), (3, 19, 13, 29), (19, 19, 29, 29)):
        k = r.integers(0, 4)
        blend(img[y0:y1, x0:x1], (46, 48, 50), 0.85)
        if k == 0:
            for y in range(y0 + 1, y1 - 1, 2):
                blend(img[y:y + 1, x0 + 1:x1 - 1], (128, 132, 132), 0.8)
        elif k == 1:
            blend(img, (150, 146, 134), disc((x0 + x1) / 2, (y0 + y1) / 2, 4))
            blend(img, (58, 58, 58), disc((x0 + x1) / 2, (y0 + y1) / 2, 2.6))
        elif k == 2:
            for y in range(y0 + 2, y1 - 1, 3):
                for x in range(x0 + 2, x1 - 1, 3):
                    c = [(214, 90, 60), (230, 180, 80), (110, 200, 170), (150, 150, 146)][r.integers(0, 4)]
                    img[y, x, :3] = np.array(c) / 255
                    m[y, x] = 1.0 if c[0] != 150 else 0.0
        else:
            for x in range(x0 + 1, x1 - 1, 3):
                blend(img[y0:y1, x:x + 2], (150, 96, 62), 0.85)
                blend(img[y0:y1, x + 1:x + 2], (92, 58, 40), 0.7)
    return (img, m)


@tex("machine", 3)
def _(v):
    return machine(602 + v, False)[0]


@tex("machine_lit", 2)
def _(v):
    img, _m = machine(612 + v * 3, True)
    blend(img[4:12, 4:28], (18, 30, 32), 0.95)
    return blend(img, (110, 226, 200), screen(v) * 0.9)


def screen(v):
    m = np.zeros((N, N))
    r = rng(620 + v)
    for y in range(5, 12, 2):
        m[y, 5:5 + int(r.integers(6, 21))] = 0.9
    return m


@tex("machine_lit_glow", 2)
def _(v):
    return glow(screen(v), (120, 236, 208))


@tex("lamp_warm")
def _(v):
    img = plates((122, 100, 74), 630, 32, 0.1)
    return blend(img, (255, 222, 158), lamp())


def lamp():
    yy, xx = np.mgrid[0:N, 0:N]
    m = ((xx > 4) & (xx < 27) & (yy > 4) & (yy < 27)).astype(float)
    m[:, 15:17] *= 0.0
    m[15:17, :] *= 0.0
    return m


@tex("lamp_warm_glow")
def _(v):
    return glow(lamp(), (255, 214, 142))


@tex("name_wall", 3)
def _(v):
    img = planks((116, 98, 80), 640 + v, 4)
    r = rng(646 + v)
    for y in range(3, N, 4):
        x = int(r.integers(1, 4))
        while x < N - 3:
            n = int(r.integers(2, 6))
            for i in range(n):
                if x + i < N - 1 and r.random() < 0.85:
                    img[y - int(r.random() < 0.3), x + i, :3] = np.array((214, 194, 158)) / 255
            x += n + 2
    return img


# --- The Empire ----------------------------------------------------------------------------------

@tex("imp_panel", 3)
def _(v):
    img = plates((130, 134, 140), 700 + v, 16, 0.0, rivets=False, layout=LAYOUTS[v])
    f = np.ones((N, N))
    if v == 1:
        for y in range(6, 14, 2):
            f[y, 20:28] = 0.6
    if v == 2:
        f[18:26, 6:26] = 0.86
        f[18, 6:26] = 0.66
        f[25, 6:26] = 1.12
    return mul(img, f)


@tex("imp_panel_dark", 2)
def _(v):
    return plates((62, 65, 71), 710 + v, 16, 0.0, rivets=False, layout=LAYOUTS[v])


@tex("imp_strip")
def _(v):
    img = plates((84, 87, 93), 715, 32, 0.0, rivets=False)
    img[13:19, :, :3] = np.array((34, 36, 40)) / 255
    img[14:18, :, :3] = np.array((226, 240, 255)) / 255
    return img


@tex("imp_strip_glow")
def _(v):
    m = np.zeros((N, N))
    m[14:18, :] = 1.0
    return glow(m, (222, 238, 255))


@tex("imp_floor", 2)
def _(v):
    img = plates((52, 54, 59), 720 + v, 16, 0.0, rivets=False)
    return blend(img, (120, 128, 140), np.clip(fbm(724 + v, 3, 2) - 0.62, 0, 1) * 1.2)


@tex("imp_light")
def _(v):
    img = plates((96, 100, 106), 726, 32, 0.0, rivets=False)
    img[6:26, 6:26, :3] = np.array((236, 244, 255)) / 255
    return img


@tex("imp_light_glow")
def _(v):
    m = np.zeros((N, N))
    m[6:26, 6:26] = 1.0
    return glow(m, (230, 241, 255))


@tex("imp_hazard")
def _(v):
    yy, xx = np.mgrid[0:N, 0:N]
    img = flat((46, 46, 46))
    blend(img, (206, 164, 52), (((xx + yy) // 8) % 2 == 0) * 0.95)
    return mul(img, 0.85 + fbm(730, 5, 3) * 0.3)


@tex("fort_concrete", 3)
def _(v):
    img = flat((146, 142, 134))
    mul(img, 1.0 + (fbm(740 + v, 4, 4) - 0.5) * 0.2 + (px(743 + v) - 0.5) * 0.07)
    f = np.ones((N, N))
    f[0, :] = 1.12
    f[-1, :] = 0.7
    if v != 1:
        f[:, 0] = 1.06
        f[:, -1] = 0.76
    for y, x in ((5, 5), (5, 26), (26, 5), (26, 26)):
        f[y:y + 2, x:x + 2] = 0.66
    return mul(img, f)


@tex("fort_concrete_stained", 2)
def _(v):
    img = flat((134, 129, 120))
    mul(img, 1.0 + (fbm(750 + v, 4, 4) - 0.5) * 0.26 + (px(753 + v) - 0.5) * 0.08)
    streaks = np.repeat(noise(755 + v, 16)[:1, :], N, 0) * noise(757 + v, 3)
    blend(img, (88, 72, 58), np.clip((streaks - 0.38) * 3, 0, 0.6))
    f = np.ones((N, N))
    f[-1, :] = 0.72
    return mul(img, f)


@tex("ward_tile", 2)
def _(v):
    return bricks((203, 209, 206), 760 + v, 8, 8, (150, 158, 156), 1, 0.05, False, 0.05, 0.02)


@tex("ward_tile_stripe")
def _(v):
    img = bricks((203, 209, 206), 765, 8, 8, (150, 158, 156), 1, 0.05, False, 0.05, 0.02)
    img[8:15, :, :3] = img[8:15, :, :3] * np.array((0.42, 0.66, 0.66))
    return img


@tex("core_glass")
def _(v):
    img = flat((40, 70, 84))
    return blend(img, (150, 220, 236), np.clip(fbm(770, 3, 3) * 1.6 - 0.4, 0, 1))


@tex("core_glass_glow")
def _(v):
    return glow(np.clip(fbm(770, 3, 3) * 1.8 - 0.4, 0, 1) * 0.9, (150, 226, 244))


# --- The Choir -----------------------------------------------------------------------------------

def choir(seed):
    img = stone((104, 106, 122), seed, 0.14, 0.05)
    return blend(img, (150, 150, 168), np.clip((fbm(seed + 3, 4, 3) - 0.6) * 4, 0, 0.4))


def edged(img, light=1.12, dark=0.66):
    f = np.ones((N, N))
    f[0, :] = f[:, 0] = light
    f[-1, :] = f[:, -1] = dark
    return mul(img, f)


@tex("choir_stone", 3)
def _(v):
    img = choir(800 + v)
    f = np.ones((N, N))
    if v == 0:
        f[0, :] = f[:, 0] = 1.12
        f[-1, :] = f[:, -1] = 0.68
    elif v == 1:
        f[15, :] = 0.68
        f[16, :] = 1.12
        f[-1, :] = 0.68
        f[:16, 20] = 0.72
    else:
        f[-1, :] = 0.68
        f[:, 11] = 0.75
        f[:, 12] = 1.1
    return mul(img, f)


@tex("choir_relief", 3)
def _(v):
    img = edged(choir(810 + v))
    yy, xx = np.mgrid[0:N, 0:N] + 0.5
    if v == 0:
        d = np.hypot(xx - 16, yy - 16)
        m = np.sin(d * 1.6) * (d < 13)
    elif v == 1:
        m = np.sin(yy * 2 * np.pi / 8 + np.sin(xx * 2 * np.pi / 16) * 1.6) * ((yy > 4) & (yy < 28))
    else:
        d = np.abs(xx - 16) + np.abs(yy - 16)
        m = np.where((d % 6) < 1.6, -1.0, 0.25) * (d < 15)
    return mul(img, 1.0 + m * 0.24)


def script(v):
    m = np.zeros((N, N))
    r = rng(820 + v)
    for col in range(3, N - 2, 7):
        y = 3
        while y < N - 5:
            h = int(r.integers(2, 6))
            m[y:y + h, col] = 1
            if r.random() < 0.7:
                m[y + int(r.integers(0, h)), col:col + int(r.integers(2, 5))] = 1
            y += h + 2
    return m


@tex("choir_script", 2)
def _(v):
    return blend(edged(choir(825 + v)), (120, 210, 226), script(v) * 0.85)


@tex("choir_script_glow", 2)
def _(v):
    return glow(script(v) * 0.85, (132, 226, 240))


@tex("choir_floor", 3)
def _(v):
    img = choir(830 + v)
    mul(img, 0.88)
    a, b, who = worley(834 + v, 9)
    mul(img, 0.88 + rng(836 + v).random(9)[who] * 0.24)
    return blend(img, (54, 56, 70), np.clip(1 - (b - a) / 1.0, 0, 1) * 0.8)


def inlay():
    yy, xx = np.mgrid[0:N, 0:N] + 0.5
    d = np.hypot(xx - 16, yy - 16)
    m = (np.abs(d - 11) < 1.0) | (np.abs(d - 5) < 0.9)
    m |= ((np.abs(xx - 16) < 0.8) | (np.abs(yy - 16) < 0.8)) & (d > 11)
    return m.astype(float)


@tex("choir_inlay")
def _(v):
    return blend(edged(choir(840)), (140, 222, 236), inlay() * 0.9)


@tex("choir_inlay_glow")
def _(v):
    return glow(inlay() * 0.9, (140, 228, 242))


def pillar(seed):
    img = choir(seed)
    xx = np.arange(N)
    f = 1.0 + 0.2 * np.sin(xx * 2 * np.pi / 8 + 0.8)
    return mul(img, np.repeat(f[None, :], N, 0))


@tex("choir_pillar")
def _(v):
    return pillar(845)


@tex("choir_pillar_top")
def _(v):
    img = choir(847)
    yy, xx = np.mgrid[0:N, 0:N] + 0.5
    d = np.hypot(xx - 16, yy - 16)
    return mul(img, 1.0 + 0.18 * np.sin(d * 1.1))


def flutes():
    xx = np.arange(N)
    m = np.clip(np.sin(xx * 2 * np.pi / 8 + 0.8 + np.pi) - 0.55, 0, 1) * 2.0
    return np.repeat(m[None, :], N, 0) * (0.7 + 0.3 * noise(849, 4))


@tex("choir_pillar_lit")
def _(v):
    return blend(pillar(845), (134, 222, 238), flutes() * 0.85)


@tex("choir_pillar_lit_glow")
def _(v):
    return glow(flutes(), (140, 230, 244))


@tex("choir_pillar_lit_top")
def _(v):
    img = choir(848)
    return blend(img, (150, 230, 244), disc(16, 16, 8, 6) * 0.8)


# --- Families --------------------------------------------------------------------------------------

def slabs(rgb, seed, cuts, groove=0.52, open_below=False, open_right=False):
    """Walls cast in forms: great slabs with a groove round each and the holes of the ties. cuts: x0, y0, x1, y1 of each and its holes."""
    img = stone(rgb, seed, 0.12, 0.07, 3)
    r = rng(seed + 40)
    f = np.ones((N, N))
    for x0, y0, x1, y1, ties in cuts:
        f[y0:y1, x0:x1] *= 1.0 + (r.random() - 0.5) * 0.09
        f[y0, x0:x1 - 1] *= 1.16
        f[y0:y1 - 1, x0] *= 1.10
        f[y1 - 2, x0:x1 - 1] *= 0.86
        f[y1 - 1, x0:x1] = groove
        f[y0:y1, x1 - 1] = groove
        for tx, ty in ties:
            f[ty:ty + 2, tx:tx + 2] *= 0.58
            f[ty + 2, tx:tx + 2] *= 1.16
    # (Where no groove is they grow together with the next cell's: no wall is a chessboard.)
    if open_below:
        f[30:32, 1:31] = f[29:30, 1:31]
    if open_right:
        f[1:30, 31] = f[1:30, 30]
    mul(img, f)
    return img


@tex("masonry", 4)
def _(v):
    """Shelfstone ground and cast again. The fourth: a slab with a small shaft in it, its lid screwed on."""
    if v == 0:
        img = slabs((201, 183, 152), 900, [(0, 0, 32, 32, [(5, 6), (25, 6)])])
    elif v == 1:
        img = slabs((198, 180, 148), 901, [(0, 0, 32, 20, [(5, 5)]), (0, 20, 32, 32, [])], open_right=True)
    elif v == 2:
        img = slabs((203, 186, 156), 902, [(0, 0, 32, 32, [(5, 24)])], open_below=True)
    else:
        img = slabs((201, 183, 152), 903, [(0, 0, 32, 32, [])])
        lid = plates((150, 148, 140), 9031, 32, 0.2, rivets=False)
        img[9:23, 8:24] = lid[9:23, 8:24]
        f = np.ones((N, N))
        f[8, 7:25] = f[8:24, 7] = 0.6
        f[23, 7:25] = f[8:24, 24] = 1.2
        for y in range(12, 21, 2):
            f[y, 11:21] = 0.5
            f[y + 1, 11:21] = 1.14
        mul(img, f)
    return blend(img, (226, 218, 200), np.clip((fbm(905 + v, 5, 3) - 0.64) * 5, 0, 0.45))


@tex("masonry_smooth")
def _(v):
    return edged(stone((206, 187, 155), 910, 0.1, 0.05), 1.08, 0.78)


def dark_slabs():
    """The quay's own dark stone in long blocks, a hand high."""
    return slabs((94, 96, 101), 920, [(0, 0, 32, 16, [(6, 6)]), (0, 16, 16, 32, []), (16, 16, 32, 32, [(24, 22)])], 0.46)


@tex("quay_bricks")
def _(v):
    return dark_slabs()


@tex("quay_bricks_cracked")
def _(v):
    return cracks(dark_slabs(), 925, 4, (34, 36, 40), 0.9, 1.2)


@tex("quay_bricks_carved")
def _(v):
    img = edged(stone((98, 100, 104), 928, 0.12, 0.06))
    yy, xx = np.mgrid[0:N, 0:N] + 0.5
    m = np.sin(yy * 2 * np.pi / 10.7 + np.sin(xx * 2 * np.pi / 16) * 1.8)
    return mul(img, 1.0 + np.where((yy > 5) & (yy < 27) & (xx > 3) & (xx < 29), np.sign(m) * 0.13, 0))


def roof(rgb, seed):
    """Shells of enamelled sheet: raised seams running down the slope, the lap of one sheet over the next, screws, bare metal where they are worn."""
    img = flat(rgb)
    mul(img, 1.0 + (fbm(seed, 4, 3) - 0.5) * 0.2 + (px(seed + 1) - 0.5) * 0.06)
    r = rng(seed)
    f = np.ones((N, N))
    for col in range(2):
        x = col * 16
        for row in range(2):
            f[row * 16:(row + 1) * 16, x:x + 16] *= 1.0 + (r.random() - 0.5) * 0.16
        # The seam: lit on one side, its shadow on the other.
        f[:, x] *= 1.26
        f[:, x + 1] *= 1.10
        f[:, x + 2] *= 0.60
        # A shallow bead pressed into the sheet.
        f[:, x + 8] *= 1.09
        f[:, x + 9] *= 0.88
    for y in (15, 31):
        f[y, :] *= 0.56
        f[(y + 1) % N, :] *= 1.18
        for x in (5, 12, 21, 28):
            f[(y - 2) % N, x] *= 1.3
            f[(y - 1) % N, x] *= 0.74
    mul(img, f)
    worn = fbm(seed + 2, 6, 3) + (px(seed + 4) - 0.5) * 0.12
    blend(img, (150, 146, 138), np.clip((worn - 0.70) * 12, 0, 0.85))
    return blend(img, (196, 190, 168), np.clip((fbm(seed + 3, 4, 3) - 0.64) * 4, 0, 0.35))


@tex("roof_sea")
def _(v):
    return roof((84, 128, 118), 940)


@tex("roof_clay")
def _(v):
    return roof((178, 98, 64), 945)


WOOD = {"driftwood": (163, 152, 136), "boatwood": (84, 92, 88)}


def log(rgb, seed):
    img = flat(rgb)
    rows = np.repeat(noise(seed, 16)[:1, :], N, 0) * 0.75 + noise(seed + 1, 8) * 0.25
    return mul(img, 0.66 + rows * 0.66 + (px(seed + 2) - 0.5) * 0.1)


DOORS = {"driftwood": (196, 184, 158), "boatwood": (92, 122, 120)}


def door(rgb, seed, upper):
    """Half a hatch: an enamelled leaf in a steel rim, a pressed field, a slit of glass, a bar to pull."""
    img = plates(rgb, seed, 32, 0.12, rivets=False, chips=0.30, chip_rgb=(126, 124, 118))
    f = np.ones((N, N))
    rim = (112, 116, 120)
    for w in ((slice(None), slice(0, 3)), (slice(None), slice(29, 32)), (slice(0, 3) if upper else slice(29, 32), slice(None))):
        img[w] = stone(rim, seed + 3, 0.1, 0.06)[w]
    f[:, 3] = 0.6
    f[:, 28] = 0.7
    f[:, 0] = 1.2
    if upper:
        f[3, 3:29] = 0.6
        f[0, :] = 1.2
        # Cut corners.
        for k in range(5):
            img[3 + k, 3:8 - k] = stone(rim, seed + 3, 0.1, 0.06)[3 + k, 3:8 - k]
            img[3 + k, 24 + k:29] = stone(rim, seed + 3, 0.1, 0.06)[3 + k, 24 + k:29]
            f[3 + k, 8 - k] = 0.62
            f[3 + k, 23 + k] = 0.62
        # The slit one looks through.
        img[11:17, 8:24] = stone((54, 60, 64), seed + 5, 0.08, 0.05)[11:17, 8:24]
        img[12:16, 9:23, :3] = np.array((170, 206, 198)) / 255.0
        f[12, 9:23] = 0.7
        f[13:16, 9:12] = 1.12
        f[17, 8:24] = 1.2
        f[24, 6:26] = 0.66
        f[25, 6:26] = 1.16
    else:
        f[28, 3:29] = 0.6
        for y in (8, 20):
            f[y, 6:26] = 0.66
            f[y + 1, 6:26] = 1.16
        f[8:21, 6] = 0.7
        f[8:21, 25] = 1.14
        # The bar.
        img[2:14, 24:26] = stone((168, 168, 162), seed + 6, 0.06, 0.05)[2:14, 24:26]
        f[2:14, 26] = 0.55
        # Warning stripes along the foot, nearly trodden off.
        yy, xx = np.mgrid[0:N, 0:N]
        stripe = (yy >= 24) & (yy < 28) & (xx > 3) & (xx < 28) & (px(seed + 7) > 0.22)
        blend(img, (196, 158, 62), (stripe & ((xx + yy) // 4 % 2 == 0)) * 0.8)
        blend(img, (50, 48, 46), (stripe & ((xx + yy) // 4 % 2 == 1)) * 0.7)
    return mul(img, f)


def louvre(rgb, seed):
    """A shutter of pressed sheet: slats in a frame, two hinges."""
    img = plates(rgb, seed, 32, 0.10, rivets=False)
    f = np.ones((N, N))
    for y in range(4, 28, 4):
        f[y, 4:28] = 1.24
        f[y + 1, 4:28] = 1.05
        f[y + 2, 4:28] = 0.84
        f[y + 3, 4:28] = 0.50
    f[:, 3] = f[3, :] = 0.62
    f[:, 28] = f[28, :] = 1.12
    f[0, :] = f[:, 0] = 1.18
    f[31, :] = f[:, 31] = 0.68
    return mul(img, f)


def ribs(rgb, seed):
    """A pillar pressed from sheet: four ribs running up it, a joint, screws."""
    img = stone(rgb, seed, 0.09, 0.05, 3)
    f = np.ones((N, N))
    for x in range(0, N, 8):
        f[:, x] = 0.60
        f[:, x + 1] = 1.16
        f[:, x + 2:x + 5] = 1.05
        f[:, x + 5] = 0.96
        f[:, x + 6] = 0.86
        f[:, x + 7] = 0.72
    f[31, :] *= 0.62
    f[0, :] *= 1.16
    for x in (4, 20):
        f[3, x] *= 1.3
        f[4, x] *= 0.6
    mul(img, f)
    m = fbm(seed + 5, 5, 3) + (px(seed + 6) - 0.5) * 0.16
    return blend(img, (138, 92, 62), np.clip((m - 0.70) * 9, 0, 0.7))


for wood, colour in WOOD.items():
    def make(wood=wood, rgb=colour, s=960 if wood == "driftwood" else 980):
        @tex(wood)
        def _(v):
            img = planks(rgb, s, 4)
            if wood == "boatwood":
                blend(img, (88, 152, 146), np.clip((fbm(s + 3, 5, 3) - 0.5) * 6, 0, 0.75))
            return img

        @tex(wood + "_log")
        def _(v):
            return log(rgb, s + 5)

        @tex(wood + "_beam")
        def _(v):
            return ribs((178, 170, 154) if wood == "driftwood" else (96, 108, 106), s + 8)

        @tex(wood + "_log_top")
        def _(v):
            img = flat(tuple(min(255, int(c * 1.05)) for c in rgb))
            yy, xx = np.mgrid[0:N, 0:N] + 0.5
            d = np.maximum(np.abs(xx - 16), np.abs(yy - 16)) + noise(s + 9, 5) * 2
            mul(img, 0.92 + 0.14 * np.sin(d * 1.7))
            return edged(img, 0.7, 0.6)

        @tex(wood + "_door_top")
        def _(v):
            return door(DOORS[wood], s + 11, True)

        @tex(wood + "_door_bottom")
        def _(v):
            return door(DOORS[wood], s + 12, False)

        @tex(wood + "_trapdoor")
        def _(v):
            if wood == "boatwood":
                return louvre((88, 116, 114), s + 13)
            img = planks(rgb, s + 13, 4)
            f = np.ones((N, N))
            f[:3, :] = f[-3:, :] = f[:, :3] = f[:, -3:] = 0.74
            return mul(img, f)

        @tex(wood + "_shelf")
        def _(v):
            return planks(rgb, s + 14, 4)
    make()


@tex("steel")
def _(v):
    img = plates((134, 137, 140), 1000, 32, 0.12, rivets=False)
    return blend(img, (170, 172, 172), (np.repeat(rng(1002).random((N, 1)), N, 1) > 0.88) * 0.3)


# --- Old quay and lighthouse -----------------------------------------------------------------------


@tex("clear")
def _(v):
    """Nothing at all: for what one climbs (the net or the ladder is a prop before it)."""
    return np.zeros((N, N, 4))


@tex("salt_soft")
def _(v):
    """Salt drifted together, soft: long ripples, no cracks, a little bluish in the hollows."""
    img = flat((233, 230, 220))
    y, x = np.mgrid[0:N, 0:N]
    w = np.sin((y + 2.2 * np.sin(x * 2 * np.pi / N) + 3.0 * noise(7301, 4)) * 2 * np.pi * 4 / N)
    mul(img, 1.0 + 0.035 * w)
    blend(img, (196, 206, 206), np.clip((fbm(7302, 4) - 0.52) * 1.5, 0, 0.4) + np.clip(-w - 0.5, 0, 1) * 0.18)
    mul(img, 0.965 + 0.07 * px(7303))
    return img


# --- Salt flats, the great wreck, the tide gauge ------------------------------------------------------


def crust(rgb, light, seed):
    """Mineral crust round a pool: knobbly, a little wet, pale where it dried."""
    img = flat(rgb)
    h = fbm(seed, 6, 3) * 0.6 + worley(seed + 1, 22)[0] / 9.0 * -0.35 + 0.35
    mul(img, 1.0 + (fbm(seed + 2, 4, 3) - 0.5) * 0.22 + (px(seed + 3) - 0.5) * 0.07)
    blend(img, light, np.clip((fbm(seed + 4, 5, 3) - 0.50) * 5, 0, 0.75))
    return relief(img, h, 1.5)


@tex("salt_rose", 2)
def _(v):
    return crust((222, 164, 152), (240, 222, 212), 7400 + v * 11)


@tex("salt_ochre", 2)
def _(v):
    return crust((216, 166, 92), (240, 218, 170), 7430 + v * 11)


@tex("salt_green", 1)
def _(v):
    return crust((158, 184, 132), (222, 226, 184), 7460)


@tex("salt_crystal", 2)
def _(v):
    """Halite: clear faces grown into each other, a breath of rose and sea in them, their edges bright."""
    img = flat((238, 236, 232))
    r = rng(7480 + v)
    pts = [(r.random() * N, r.random() * N, 0.90 + 0.14 * r.random(), int(r.integers(0, 4)), r.random() * 6.28) for _k in range(11)]
    tones = np.array(((244, 240, 235), (240, 224, 220), (222, 236, 234), (248, 246, 242)), dtype=float)
    for y in range(N):
        for x in range(N):
            ds = []
            for i, (px, py, t, c, a) in enumerate(pts):
                dx = (x - px + N / 2) % N - N / 2
                dy = (y - py + N / 2) % N - N / 2
                ds.append((abs(dx) * 0.8 + abs(dy) + 0.35 * math.hypot(dx, dy), i, dx, dy))
            ds.sort()
            d, i, dx, dy = ds[0]
            px, py, t, c, a = pts[i]
            f = t * (1.0 + 0.010 * (dx * math.cos(a) + dy * math.sin(a)))
            if ds[1][0] - d < 1.1:
                f = 1.08
            img[y, x, :3] = np.clip(tones[c] / 255.0 * f, 0, 1)
    return img


def liner(v, low):
    """A passenger ship's inner wall: cream panels above, sea green ones with a rail below, old water marks."""
    img = stone((92, 138, 134) if low else (214, 205, 182), 7500 + v + low * 20, 0.08, 0.03, 3)
    f = np.ones((N, N))
    f[0, :] = 1.10 if low else 1.04
    f[31, :] = 0.62 if low else 0.80
    if low:
        img[0:4, :, :3] = stone((226, 218, 196), 7509, 0.05, 0.03, 3)[0:4, :, :3]
        f[4, :] = 0.6
        f[27, :] = 0.8
    for x in (0, 16) if v != 1 else (8,):
        f[:, x] *= 0.74
        f[:, (x + 1) % N] *= 1.08
        for y in (7, 24) if low else (3, 28):
            f[y, (x + 3) % N] *= 0.7
    mul(img, f)
    streak = np.repeat(noise(7506 + v + low * 7, 16)[:1, :], N, 0) * np.linspace(0.3, 1.0, N)[:, None]
    blend(img, (132, 100, 66), np.clip((streak - 0.52) * 2.4, 0, 0.5 if v else 0.3))
    if v == 2:
        m = fbm(7511, 4, 3) + (px(7512) - 0.5) * 0.12
        blend(img, (112, 84, 64), np.clip((m - 0.60) * 8, 0, 0.9))
    return img


@tex("liner_wall", 3)
def _(v):
    return liner(v, 0)


@tex("liner_low", 2)
def _(v):
    return liner(v, 1)


@tex("liner_floor", 2)
def _(v):
    """Worn ship's floor cloth, large checks in sea green and cream."""
    yy, xx = np.mgrid[0:N, 0:N]
    img = flat((198, 188, 162))
    blend(img, (88, 128, 122), (((xx // 16) + (yy // 16)) % 2 == 0) * 1.0)
    mul(img, 1.0 + (fbm(7520 + v, 4, 4) - 0.5) * 0.24 + (px(7523 + v) - 0.5) * 0.07)
    f = np.ones((N, N))
    f[::16, :] = 0.8
    f[:, ::16] = 0.8
    mul(img, f)
    return blend(img, (120, 104, 84), np.clip((fbm(7526 + v, 5, 3) - 0.58) * 6, 0, 0.8))


@tex("gauge_low", 2)
def _(v):
    """Oil paint in bottle green, thick, chipped down to the grey undercoat."""
    img = plates((78, 112, 96), 7540 + v, 32, 0.10 if v else 0.0, chips=0.32, chip_rgb=(150, 152, 142), rivets=True)
    return img


@tex("gauge_high", 2)
def _(v):
    """The upper wall: cream paint, yellowed, a rust run at a seam."""
    img = plates((220, 208, 176), 7550 + v, 32, 0.16 if v else 0.0, chips=0.26, chip_rgb=(168, 160, 138), rivets=False)
    return blend(img, (170, 140, 96), np.clip((fbm(7553 + v, 3, 3) - 0.55) * 2, 0, 0.35))


@tex("gauge_floor", 1)
def _(v):
    """Dark red rubber with round studs, trodden pale."""
    img = flat((112, 54, 46))
    yy, xx = np.mgrid[0:N, 0:N]
    d = np.hypot(xx % 8 - 3.5, yy % 8 - 3.5)
    mul(img, np.where(d < 2.2, 1.22, 1.0))
    mul(img, np.where((d >= 2.2) & (d < 3.2) & ((xx % 8 + yy % 8) > 7), 0.72, 1.0))
    mul(img, 1.0 + (fbm(7560, 4, 3) - 0.5) * 0.24 + (px(7561) - 0.5) * 0.05)
    return blend(img, (156, 128, 110), np.clip((fbm(7562, 3, 3) - 0.55) * 3, 0, 0.55))


def main():
    os.makedirs(OUT, exist_ok=True)
    written = []
    for name, variants, fn in PAINT:
        for v in range(variants):
            img = np.clip(fn(v), 0, 1)
            file = name if variants == 1 else ("%s_%d" % (name, v + 1) if not name.endswith("_glow") else "%s_%d_glow" % (name[:-5], v + 1))
            Image.fromarray((img * 255 + 0.5).astype(np.uint8), "RGBA").save(os.path.join(OUT, file + ".png"))
            written.append(file)
    for old in os.listdir(OUT):
        if old.endswith(".png") and old[:-4] not in written:
            os.remove(os.path.join(OUT, old))
    os.makedirs(os.path.dirname(ATLAS), exist_ok=True)
    with open(ATLAS, "w") as f:
        json.dump({"sources": [{"type": "minecraft:directory", "prefix": "block/osmara/", "source": "block/osmara"},
                               {"type": "minecraft:single", "resource": "sabercraft:interior/atlas"},
                               {"type": "minecraft:single", "resource": "sabercraft:interior/tech"},
                               {"type": "minecraft:single", "resource": "sabercraft:interior/live"}]}, f, indent=2)
        f.write("\n")
    size = sum(os.path.getsize(os.path.join(OUT, w + ".png")) for w in written)
    print(len(written), "textures,", size, "bytes")
    if "--sheet" in sys.argv:
        cols, cell = 14, 100
        rows = (len(written) + cols - 1) // cols
        sheet = Image.new("RGB", (cols * cell, rows * (cell + 12)), (40, 40, 44))
        d = ImageDraw.Draw(sheet)
        for i, w in enumerate(written):
            t = Image.open(os.path.join(OUT, w + ".png"))
            two = Image.new("RGBA", (64, 64))
            for k in range(4):
                two.paste(t, (k % 2 * 32, k // 2 * 32))
            two = two.resize((96, 96), Image.NEAREST)
            x, y = i % cols * cell, i // cols * (cell + 12)
            sheet.paste(two, (x + 2, y + 13), two)
            d.text((x + 3, y + 1), w[:18], fill=(230, 230, 230))
        sheet.save(sys.argv[sys.argv.index("--sheet") + 1])


if __name__ == "__main__":
    main()
