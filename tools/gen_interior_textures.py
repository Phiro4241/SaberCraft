"""Paints the texture atlas of the starship interiors and hulls (Phase 15).

Every surface of the walkable Star Destroyer and Millennium Falcon that the client draws as a model
(wall panels, floors, ceilings, consoles, screens, pipes, the outer hull plating, engine glow) takes
its picture from one atlas: 32 x 32 tiles (16 x 16 until Phase 33) of 64 x 64 pixels. Everything is painted here in code
from noise, panel lines, rivets and light masks; nothing is taken from films or games. The look is
inspired by the two ships (cold grey Imperial panels with light strips, the worn off-white padding
and the cluttered machinery of a freighter), not copied.

A tile is either a surface ("base") or a glow mask ("glow": black where nothing shines). The game
draws glow masks a second time with an additive, unlit pass over their base, so lights and screens
shine in the dark and can blink.

    python3 tools/gen_interior_textures.py            -> atlas.png + InteriorAtlas.java
    python3 tools/gen_interior_textures.py --sheet    -> also /tmp/interior_atlas_sheet.png (labelled)
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

TILE = 64
GRID = 32
OUT_PNG = os.path.join("src", "client", "resources", "assets", "sabercraft", "textures", "interior", "atlas.png")
OUT_JAVA = os.path.join("src", "client", "java", "com", "phiro", "sabercraft", "client", "interior", "InteriorAtlas.java")

TILES = []  # (name, rgba float array 64x64x4, comment)


def tile(name, comment=""):
    def wrap(fn):
        TILES.append((name, fn, comment))
        return fn
    return wrap


# --- Helpers -----------------------------------------------------------------------------------


def rng(seed):
    return np.random.default_rng(seed)


def value_noise(seed, cells, size=TILE):
    """Tileable value noise with `cells` cells across, smoothly interpolated, 0..1."""
    r = rng(seed)
    grid = r.random((cells, cells))
    xs = np.arange(size) * cells / size
    x0 = np.floor(xs).astype(int)
    t = xs - x0
    t = t * t * (3 - 2 * t)
    x1 = (x0 + 1) % cells
    x0 = x0 % cells
    a = grid[np.ix_(x0, x0)]
    b = grid[np.ix_(x0, x1)]
    c = grid[np.ix_(x1, x0)]
    d = grid[np.ix_(x1, x1)]
    ty = t[:, None]
    tx = t[None, :]
    return (a * (1 - tx) + b * tx) * (1 - ty) + (c * (1 - tx) + d * tx) * ty


def fbm(seed, octaves=4, base=4):
    out = np.zeros((TILE, TILE))
    amp = 1.0
    total = 0.0
    for i in range(octaves):
        out += value_noise(seed + i * 17, base * (2 ** i)) * amp
        total += amp
        amp *= 0.5
    return out / total


def solid(rgb):
    img = np.zeros((TILE, TILE, 4))
    img[..., 0] = rgb[0] / 255.0
    img[..., 1] = rgb[1] / 255.0
    img[..., 2] = rgb[2] / 255.0
    img[..., 3] = 1.0
    return img


def shade(img, factor, mask=None):
    f = factor if mask is None else np.where(mask, factor, 1.0)
    if np.ndim(f) == 2:
        f = f[..., None]
    img[..., :3] = np.clip(img[..., :3] * f, 0, 1)
    return img


def grain(img, seed, amount=0.06, cells=16):
    n = fbm(seed, 3, cells // 4 or 1) - 0.5
    fine = rng(seed + 99).random((TILE, TILE)) - 0.5
    return shade(img, 1.0 + n * amount * 2.0 + fine * amount * 0.6)


def rect(img, x0, y0, x1, y1, rgb=None, factor=None):
    """Fills (x1, y1 exclusive) with a colour or darkens/lightens it by a factor."""
    x0, y0, x1, y1 = int(x0), int(y0), int(x1), int(y1)
    if rgb is not None:
        img[y0:y1, x0:x1, 0] = rgb[0] / 255.0
        img[y0:y1, x0:x1, 1] = rgb[1] / 255.0
        img[y0:y1, x0:x1, 2] = rgb[2] / 255.0
        img[y0:y1, x0:x1, 3] = 1.0
    if factor is not None:
        img[y0:y1, x0:x1, :3] = np.clip(img[y0:y1, x0:x1, :3] * factor, 0, 1)


def bevel(img, x0, y0, x1, y1, light=1.18, dark=0.72, width=1):
    """A raised panel: light top/left edge, dark bottom/right edge."""
    for w in range(width):
        rect(img, x0 + w, y0 + w, x1 - w, y0 + w + 1, factor=light)
        rect(img, x0 + w, y0 + w, x0 + w + 1, y1 - w, factor=light)
        rect(img, x0 + w, y1 - w - 1, x1 - w, y1 - w, factor=dark)
        rect(img, x1 - w - 1, y0 + w, x1 - w, y1 - w, factor=dark)


def inset(img, x0, y0, x1, y1, light=1.15, dark=0.7):
    """A recessed panel: dark top/left, light bottom/right."""
    bevel(img, x0, y0, x1, y1, light=dark, dark=light)


def line_h(img, y, factor, x0=0, x1=TILE):
    rect(img, x0, y, x1, y + 1, factor=factor)


def line_v(img, x, factor, y0=0, y1=TILE):
    rect(img, x, y0, x + 1, y1, factor=factor)


def rivet(img, x, y, light=1.3, dark=0.6):
    rect(img, x, y, x + 1, y + 1, factor=light)
    rect(img, x + 1, y + 1, x + 2, y + 2, factor=dark)


def glow_blob(img, cx, cy, r, rgb, strength=1.0):
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    d = np.sqrt((xx + 0.5 - cx) ** 2 + (yy + 0.5 - cy) ** 2)
    a = np.clip(1.0 - d / r, 0, 1) ** 2 * strength
    for c in range(3):
        img[..., c] = np.clip(img[..., c] + a * rgb[c] / 255.0, 0, 1)
    img[..., 3] = 1.0
    return img


def dark():
    return solid((0, 0, 0))


def stain(img, seed, amount=0.25, cells=4, colour=(0.75, 0.7, 0.62)):
    """Grime: patches that darken and tint the surface."""
    n = np.clip((fbm(seed, 4, cells) - 0.52) * 3.0, 0, 1) * amount
    for c in range(3):
        img[..., c] = np.clip(img[..., c] * (1 - n) + img[..., c] * colour[c] * n * 0.85, 0, 1)
    return img


def scratches(img, seed, count=12, factor=1.25, length=10):
    r = rng(seed)
    for _ in range(count):
        x = r.integers(0, TILE)
        y = r.integers(0, TILE)
        dx, dy = r.choice([(1, 0), (0, 1), (1, 1), (1, -1)])
        for i in range(r.integers(3, length)):
            xx, yy = (x + dx * i) % TILE, (y + dy * i) % TILE
            img[yy, xx, :3] = np.clip(img[yy, xx, :3] * factor, 0, 1)
    return img


# --- Imperial: hull plating seen from outside -------------------------------------------------


IMP_HULL = (168, 172, 178)


def imp_hull_base(seed, panels):
    img = solid(IMP_HULL)
    img = grain(img, seed, 0.035)
    # Large plates with slightly different shades.
    r = rng(seed)
    for (x0, y0, x1, y1) in panels:
        rect(img, x0, y0, x1, y1, factor=0.94 + r.random() * 0.12)
        line_h(img, y0, 0.78, x0, x1)
        line_v(img, x0, 0.78, y0, y1)
    return img


@tile("imp_hull_a", "Star Destroyer plating: big plates")
def _():
    panels = [(0, 0, 32, 20), (32, 0, 64, 20), (0, 20, 20, 44), (20, 20, 64, 44), (0, 44, 40, 64), (40, 44, 64, 64)]
    img = imp_hull_base(11, panels)
    rect(img, 44, 26, 58, 38, factor=0.85)
    bevel(img, 44, 26, 58, 38, 1.1, 0.8)
    rect(img, 4, 50, 18, 54, factor=0.8)
    return img


@tile("imp_hull_b", "Star Destroyer plating: narrow strips and hatches")
def _():
    panels = [(0, y, 64, y + 8) for y in range(0, 64, 8)]
    img = imp_hull_base(12, panels)
    r = rng(5)
    for _ in range(7):
        x = r.integers(0, 54)
        y = r.integers(0, 7) * 8 + 2
        rect(img, x, y, x + r.integers(4, 10), y + 4, factor=0.82)
    return img


@tile("imp_hull_c", "Star Destroyer plating: greebles (pipes, boxes, vents)")
def _():
    img = imp_hull_base(13, [(0, 0, 64, 64)])
    r = rng(77)
    for _ in range(26):
        w, h = r.integers(3, 14), r.integers(2, 9)
        x, y = r.integers(0, TILE - w), r.integers(0, TILE - h)
        rect(img, x, y, x + w, y + h, factor=0.8 + r.random() * 0.35)
        bevel(img, x, y, x + w, y + h, 1.2, 0.65)
    for y in (10, 37, 52):
        line_h(img, y, 0.7)
        line_h(img, y + 1, 1.15)
    return img


@tile("imp_hull_trench", "Star Destroyer trench: dense dark machinery")
def _():
    img = solid((96, 100, 108))
    img = grain(img, 14, 0.06)
    r = rng(78)
    for _ in range(60):
        w, h = r.integers(2, 10), r.integers(2, 12)
        x, y = r.integers(0, TILE - w), r.integers(0, TILE - h)
        rect(img, x, y, x + w, y + h, factor=0.6 + r.random() * 0.7)
        bevel(img, x, y, x + w, y + h, 1.25, 0.55)
    return img


@tile("imp_hull_dark", "Star Destroyer: shadowed recesses")
def _():
    img = solid((70, 74, 82))
    img = grain(img, 15, 0.05)
    for y in range(4, 64, 12):
        line_h(img, y, 0.6)
    for x in range(6, 64, 16):
        line_v(img, x, 0.75)
    return img


@tile("imp_hull_windows", "Star Destroyer: hull with rows of small lit windows (base)")
def _():
    img = imp_hull_base(16, [(0, 0, 64, 32), (0, 32, 64, 64)])
    for row in (10, 26, 42, 58):
        for x in range(2, 64, 4):
            rect(img, x, row, x + 2, row + 2, (40, 44, 52))
    return img


@tile("imp_hull_windows_glow", "glow: the lit windows")
def _():
    img = dark()
    r = rng(17)
    for row in (10, 26, 42, 58):
        for x in range(2, 64, 4):
            if r.random() < 0.55:
                rect(img, x, row, x + 2, row + 2, (255, 236, 200) if r.random() < 0.8 else (190, 220, 255))
    return img


@tile("imp_engine_glow", "glow: the engine nozzles (bright core, blue rim)")
def _():
    img = dark()
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    d = np.sqrt((xx + 0.5 - 32) ** 2 + (yy + 0.5 - 32) ** 2) / 32.0
    core = np.clip(1.0 - d, 0, 1)
    img[..., 0] = np.clip(core ** 0.6 * 0.75 + core ** 3 * 0.4, 0, 1)
    img[..., 1] = np.clip(core ** 0.5 * 0.88 + core ** 3 * 0.3, 0, 1)
    img[..., 2] = np.clip(core ** 0.35, 0, 1)
    return img


@tile("imp_engine_bell", "Star Destroyer: inside of an engine nozzle")
def _():
    img = solid((60, 64, 74))
    for y in range(0, 64, 4):
        line_h(img, y, 0.65)
        line_h(img, y + 1, 1.2)
    return grain(img, 18, 0.05)


@tile("imp_dome", "Star Destroyer: shield generator dome")
def _():
    img = solid((182, 186, 192))
    img = grain(img, 19, 0.04)
    for x in range(0, 64, 8):
        line_v(img, x, 0.85)
    for y in range(0, 64, 16):
        line_h(img, y, 0.85)
    return img


# --- Imperial: inside -----------------------------------------------------------------------


IMP_WALL = (58, 62, 70)
IMP_WALL_LIGHT = (82, 87, 96)


@tile("imp_wall", "Imperial wall: framed dark panels, one block a tile")
def _():
    img = solid(IMP_WALL)
    img = grain(img, 21, 0.03)
    inset(img, 3, 3, 61, 61, 1.25, 0.6)
    rect(img, 4, 4, 60, 60, factor=1.08)
    bevel(img, 8, 8, 56, 30, 1.18, 0.7)
    bevel(img, 8, 34, 56, 56, 1.18, 0.7)
    for (x, y) in ((5, 5), (57, 5), (5, 57), (57, 57)):
        rivet(img, x, y)
    return img


@tile("imp_wall_vent", "Imperial wall: a vent grille")
def _():
    img = solid(IMP_WALL)
    img = grain(img, 22, 0.03)
    inset(img, 3, 3, 61, 61, 1.25, 0.6)
    rect(img, 10, 10, 54, 54, (26, 28, 32))
    for y in range(12, 53, 4):
        rect(img, 11, y, 53, y + 2, (70, 74, 82))
        line_h(img, y, 1.25, 11, 53)
    inset(img, 10, 10, 54, 54, 1.3, 0.5)
    return img


@tile("imp_wall_strip", "Imperial wall with a light strip (base)")
def _():
    img = solid(IMP_WALL)
    img = grain(img, 23, 0.03)
    inset(img, 3, 3, 61, 61, 1.25, 0.6)
    rect(img, 0, 26, 64, 38, (34, 36, 42))
    rect(img, 0, 29, 64, 35, (190, 200, 210))
    line_h(img, 26, 1.3)
    line_h(img, 37, 0.6)
    return img


@tile("imp_wall_strip_glow", "glow: the light strip")
def _():
    img = dark()
    rect(img, 0, 29, 64, 35, (225, 235, 255))
    rect(img, 0, 28, 64, 29, (70, 76, 90))
    rect(img, 0, 35, 64, 36, (70, 76, 90))
    return img


@tile("imp_wall_tall", "Imperial wall: tall ribbed panel (upper wall)")
def _():
    img = solid(IMP_WALL_LIGHT)
    img = grain(img, 24, 0.03)
    for x in (0, 32):
        inset(img, x + 2, 2, x + 30, 62, 1.2, 0.65)
        for y in range(8, 60, 6):
            line_h(img, y, 0.82, x + 6, x + 26)
    return img


@tile("imp_floor", "Imperial floor: polished black tiles")
def _():
    img = solid((40, 43, 48))
    n = fbm(25, 4, 4)
    shade(img, 0.92 + n * 0.16)
    for v in (0, 32):
        line_h(img, v, 0.55)
        line_v(img, v, 0.55)
        line_h(img, v + 1, 1.3)
        line_v(img, v + 1, 1.3)
    return img


@tile("imp_floor_grate", "Imperial floor: grating")
def _():
    img = solid((84, 89, 99))
    for y in range(0, 64, 8):
        rect(img, 0, y, 64, y + 4, (30, 32, 38))
        line_h(img, y + 4, 1.3)
        line_h(img, y + 7, 0.72)
    for x in range(0, 64, 16):
        rect(img, x, 0, x + 3, 64, (104, 110, 121))
        line_v(img, x, 1.15)
        line_v(img, x + 3, 0.55)
    return grain(img, 26, 0.05)


@tile("imp_floor_walkway", "Imperial floor: the walkway with guide lines")
def _():
    img = solid((52, 55, 62))
    img = grain(img, 27, 0.03)
    for x in (6, 57):
        rect(img, x, 0, x + 2, 64, (120, 126, 136))
    for y in range(0, 64, 16):
        line_h(img, y, 0.6)
        line_h(img, y + 1, 1.25)
    return img


@tile("imp_ceiling", "Imperial ceiling: coffers")
def _():
    img = solid((48, 51, 58))
    img = grain(img, 28, 0.03)
    inset(img, 2, 2, 62, 62, 1.2, 0.55)
    rect(img, 8, 8, 56, 56, factor=0.8)
    inset(img, 8, 8, 56, 56, 1.15, 0.6)
    return img


@tile("imp_ceiling_light", "Imperial ceiling: a light panel (base)")
def _():
    img = solid((48, 51, 58))
    inset(img, 2, 2, 62, 62, 1.2, 0.55)
    rect(img, 10, 10, 54, 54, (200, 210, 220))
    for x in range(10, 54, 6):
        line_v(img, x, 0.8, 10, 54)
    return img


@tile("imp_ceiling_light_glow", "glow: the ceiling light")
def _():
    img = dark()
    rect(img, 10, 10, 54, 54, (230, 238, 255))
    for x in range(10, 54, 6):
        line_v(img, x, 0.75, 10, 54)
    return img


@tile("imp_metal", "Imperial dark metal for frames, rails and pillars")
def _():
    img = solid((40, 43, 50))
    img = grain(img, 29, 0.04)
    for y in range(0, 64, 16):
        line_h(img, y, 0.7)
        line_h(img, y + 1, 1.2)
    return img


@tile("imp_metal_light", "Imperial light grey metal")
def _():
    img = solid((122, 127, 136))
    img = grain(img, 30, 0.035)
    scratches(img, 31, 10, 1.12)
    return img


@tile("imp_console", "Imperial console face: buttons, switches, small screens (base)")
def _():
    img = solid((34, 36, 42))
    img = grain(img, 32, 0.03)
    inset(img, 1, 1, 63, 63, 1.2, 0.6)
    r = rng(33)
    rect(img, 4, 4, 28, 20, (12, 16, 18))
    rect(img, 36, 4, 60, 20, (12, 16, 18))
    for y in range(26, 60, 6):
        for x in range(4, 60, 5):
            c = r.choice([0, 1, 2, 3])
            col = [(60, 62, 70), (90, 30, 30), (30, 70, 40), (70, 70, 80)][c]
            rect(img, x, y, x + 3, y + 3, col)
            bevel(img, x, y, x + 3, y + 3, 1.3, 0.6)
    return img


@tile("imp_console_glow", "glow: console lights and screens")
def _():
    img = dark()
    r = rng(34)
    # Screen 1: a sweep of green lines; screen 2: bars in blue.
    for y in range(6, 19, 3):
        w = r.integers(6, 22)
        rect(img, 5, y, 5 + w, y + 1, (90, 230, 140))
    for i in range(6):
        hgt = r.integers(3, 13)
        rect(img, 38 + i * 4, 19 - hgt, 41 + i * 4, 19, (100, 170, 255))
    for y in range(26, 60, 6):
        for x in range(4, 60, 5):
            if r.random() < 0.3:
                col = [(255, 70, 60), (90, 255, 120), (110, 170, 255), (255, 200, 80)][r.integers(0, 4)]
                rect(img, x + 1, y + 1, x + 2, y + 2, col)
    return img


@tile("imp_console_top", "Imperial console top: a slanted desk with a keypad")
def _():
    img = solid((44, 47, 54))
    img = grain(img, 35, 0.03)
    inset(img, 2, 2, 62, 62, 1.2, 0.6)
    rect(img, 6, 30, 58, 58, (26, 28, 32))
    for y in range(32, 56, 4):
        for x in range(8, 56, 4):
            rect(img, x, y, x + 3, y + 3, (70, 74, 82))
    rect(img, 6, 6, 58, 24, (10, 14, 16))
    return img


@tile("imp_console_top_glow", "glow: the desk screen")
def _():
    img = dark()
    r = rng(36)
    for y in range(8, 23, 2):
        w = r.integers(10, 48)
        rect(img, 8, y, 8 + w, y + 1, (80, 200, 255) if y % 4 else (110, 230, 160))
    for _ in range(5):
        x, y = r.integers(8, 56), r.integers(32, 56)
        rect(img, x, y, x + 3, y + 3, (255, 90, 70))
    return img


@tile("imp_screen", "Imperial wall screen frame (base)")
def _():
    img = solid((24, 26, 30))
    inset(img, 2, 2, 62, 62, 1.25, 0.55)
    rect(img, 5, 5, 59, 59, (6, 10, 12))
    return img


@tile("imp_screen_radar_glow", "glow: a radar screen")
def _():
    img = dark()
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    d = np.sqrt((xx + 0.5 - 32) ** 2 + (yy + 0.5 - 32) ** 2)
    for rr in (8, 16, 24):
        ring = np.abs(d - rr) < 0.6
        img[ring] = [0.1, 0.55, 0.3, 1]
    cross = (np.abs(xx - 32) < 0.6) | (np.abs(yy - 32) < 0.6)
    img[cross & (d < 26)] = [0.1, 0.45, 0.25, 1]
    ang = np.arctan2(yy - 32, xx - 32)
    sweep = np.clip(1 - ((ang + math.pi) % (2 * math.pi)) / 1.2, 0, 1) * (d < 26)
    img[..., 1] = np.clip(img[..., 1] + sweep * 0.7, 0, 1)
    img[..., 0] = np.clip(img[..., 0] + sweep * 0.12, 0, 1)
    img[..., 2] = np.clip(img[..., 2] + sweep * 0.3, 0, 1)
    r = rng(37)
    for _ in range(7):
        a, rr = r.random() * 6.28, r.random() * 22 + 2
        x, y = int(32 + math.cos(a) * rr), int(32 + math.sin(a) * rr)
        rect(img, x, y, x + 2, y + 2, (255, 120, 90) if r.random() < 0.3 else (160, 255, 190))
    return img


@tile("imp_screen_tactical_glow", "glow: a tactical display (ship outlines, grid)")
def _():
    img = dark()
    for v in range(8, 60, 8):
        line_h(img, v, 1.0, 6, 58)
        rect(img, 6, v, 58, v + 1, (20, 50, 80))
        rect(img, v, 6, v + 1, 58, (20, 50, 80))
    pts = [(14, 40), (50, 34), (14, 28)]
    im = Image.new("RGB", (TILE, TILE))
    dr = ImageDraw.Draw(im)
    dr.polygon(pts, outline=(120, 200, 255))
    dr.line([(20, 46), (44, 20)], fill=(255, 110, 80))
    dr.ellipse([40, 14, 48, 22], outline=(255, 110, 80))
    arr = np.asarray(im).astype(float) / 255.0
    img[..., :3] = np.clip(img[..., :3] + arr, 0, 1)
    return img


@tile("imp_screen_text_glow", "glow: lines of readouts")
def _():
    img = dark()
    r = rng(38)
    for y in range(7, 58, 4):
        x = 6
        while x < 56:
            w = r.integers(2, 7)
            col = (255, 160, 70) if r.random() < 0.15 else (120, 210, 255)
            rect(img, x, y, min(58, x + w), y + 2, col)
            x += w + r.integers(1, 4)
    return img


@tile("imp_holo", "a hologram: blue scan lines (translucent)")
def _():
    img = np.zeros((TILE, TILE, 4))
    for y in range(TILE):
        a = 0.45 + 0.35 * (y % 3 == 0)
        img[y, :, :] = [0.45, 0.75, 1.0, a]
    n = fbm(39, 3, 4)
    img[..., 3] *= 0.75 + n * 0.5
    return img


@tile("imp_glass", "a window pane: faint reflections (translucent)")
def _():
    img = np.zeros((TILE, TILE, 4))
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    streak = np.clip(1 - np.abs(((xx - yy * 0.6) % 48) - 12) / 5.0, 0, 1) * 0.10
    img[..., 0] = 0.55
    img[..., 1] = 0.65
    img[..., 2] = 0.75
    img[..., 3] = 0.06 + streak
    return img


@tile("imp_hazard", "hazard stripes")
def _():
    img = solid((40, 40, 40))
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    stripe = ((xx + yy) // 8) % 2 == 0
    img[stripe] = [0.85, 0.7, 0.12, 1]
    return grain(img, 40, 0.06)


@tile("imp_door", "Imperial door: two halves with a seam")
def _():
    img = solid((70, 74, 82))
    img = grain(img, 41, 0.03)
    rect(img, 31, 0, 33, 64, (24, 26, 30))
    for y in (10, 54):
        rect(img, 4, y, 60, y + 2, (40, 43, 50))
    bevel(img, 2, 2, 31, 62, 1.15, 0.7)
    bevel(img, 33, 2, 62, 62, 1.15, 0.7)
    return img


@tile("imp_pipe", "Imperial pipe: banded metal, along u")
def _():
    img = solid((92, 97, 106))
    for y in range(TILE):
        shade_row = 0.6 + 0.6 * math.sin(math.pi * (y + 0.5) / TILE)
        img[y, :, :3] *= shade_row
    for x in range(0, 64, 16):
        rect(img, x, 0, x + 3, 64, factor=0.7)
    return grain(img, 42, 0.03)


@tile("imp_reactor_glow", "glow: the reactor core, swirling white-blue")
def _():
    img = dark()
    n = fbm(43, 4, 2)
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    bands = 0.5 + 0.5 * np.sin(yy / 64 * math.pi * 6 + n * 6)
    img[..., 0] = 0.45 + 0.4 * bands
    img[..., 1] = 0.65 + 0.3 * bands
    img[..., 2] = 1.0
    return img


@tile("imp_force_field_glow", "glow: a hangar force field")
def _():
    img = dark()
    n = fbm(44, 4, 4)
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    hexes = (np.abs(((xx + (yy // 8 % 2) * 4) % 8) - 4) < 0.8) | (yy % 8 == 0)
    a = 0.22 + 0.2 * n + 0.35 * hexes
    img[..., 0] = a * 0.4
    img[..., 1] = a * 0.7
    img[..., 2] = a * 1.0
    return img


@tile("imp_black", "near black (shadow gaps, backs)")
def _():
    return grain(solid((14, 15, 18)), 45, 0.04)


@tile("imp_chair", "Imperial seat: black padding")
def _():
    img = solid((26, 27, 30))
    for y in range(0, 64, 10):
        line_h(img, y, 0.6)
        line_h(img, y + 1, 1.25)
    return grain(img, 46, 0.05)


@tile("imp_crate", "Imperial crate: grey with markings")
def _():
    img = solid((96, 100, 108))
    img = grain(img, 47, 0.04)
    bevel(img, 1, 1, 63, 63, 1.2, 0.6, 2)
    rect(img, 8, 8, 56, 56, factor=0.92)
    inset(img, 8, 8, 56, 56)
    rect(img, 12, 44, 40, 48, (190, 160, 40))
    rect(img, 12, 14, 30, 18, (220, 220, 220))
    return img


@tile("imp_tie_panel", "TIE fighter wing panel: black with a fine grid")
def _():
    img = solid((28, 30, 36))
    for v in range(0, 64, 8):
        line_h(img, v, 1.7)
        line_v(img, v, 1.7)
    return grain(img, 48, 0.05)


# --- Millennium Falcon: outside -------------------------------------------------------------


FAL_HULL = (204, 200, 190)


def fal_base(seed):
    img = solid(FAL_HULL)
    img = grain(img, seed, 0.05)
    stain(img, seed + 1, 0.35, 3)
    return img


@tile("fal_hull_a", "freighter hull plating: worn off-white plates")
def _():
    img = fal_base(51)
    for (x0, y0, x1, y1) in [(0, 0, 40, 24), (40, 0, 64, 24), (0, 24, 24, 64), (24, 24, 64, 46), (24, 46, 64, 64)]:
        rect(img, x0, y0, x1, y1, factor=0.94 + (x0 * 7 + y0 * 3) % 10 / 80.0)
        line_h(img, y0, 0.72, x0, x1)
        line_v(img, x0, 0.72, y0, y1)
    scratches(img, 52, 16, 0.82, 12)
    return img


@tile("fal_hull_b", "freighter hull: plates with a red-brown repair patch")
def _():
    img = fal_base(53)
    for y in range(0, 64, 16):
        line_h(img, y, 0.72)
    for x in range(0, 64, 21):
        line_v(img, x, 0.72)
    rect(img, 30, 34, 56, 52, (150, 92, 70))
    stain(img, 54, 0.4, 5)
    bevel(img, 30, 34, 56, 52, 1.1, 0.75)
    for x in range(31, 56, 4):
        rivet(img, x, 35)
        rivet(img, x, 50)
    return img


@tile("fal_hull_greeble", "freighter hull: exposed machinery and pipes")
def _():
    img = solid((150, 146, 138))
    img = grain(img, 55, 0.06)
    r = rng(56)
    for _ in range(36):
        w, h = r.integers(3, 14), r.integers(2, 10)
        x, y = r.integers(0, TILE - w), r.integers(0, TILE - h)
        rect(img, x, y, x + w, y + h, factor=0.65 + r.random() * 0.6)
        bevel(img, x, y, x + w, y + h, 1.2, 0.6)
    for y in (6, 30, 50):
        rect(img, 0, y, 64, y + 3, (110, 106, 100))
        line_h(img, y, 1.25)
    stain(img, 57, 0.5, 4)
    return img


@tile("fal_hull_vents", "freighter hull: radial vent slots")
def _():
    img = fal_base(58)
    for x in range(4, 64, 6):
        rect(img, x, 8, x + 3, 56, (60, 58, 56))
        line_v(img, x, 0.6, 8, 56)
        line_v(img, x + 3, 1.2, 8, 56)
    return img


@tile("fal_engine_glow", "glow: the sublight engine band (blue-white)")
def _():
    img = dark()
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    d = np.abs(yy + 0.5 - 32) / 32.0
    core = np.clip(1 - d, 0, 1)
    img[..., 0] = core ** 1.5 * 0.85
    img[..., 1] = core ** 1.1 * 0.95
    img[..., 2] = core ** 0.6
    for x in range(0, 64, 8):
        img[:, x, :3] *= 0.6
    return img


@tile("fal_cockpit_glass", "freighter cockpit glass: dark with a sheen (translucent)")
def _():
    img = np.zeros((TILE, TILE, 4))
    img[..., 0] = 0.18
    img[..., 1] = 0.22
    img[..., 2] = 0.28
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    img[..., 3] = 0.35 + np.clip(1 - np.abs(((xx + yy) % 40) - 10) / 4.0, 0, 1) * 0.25
    return img


@tile("fal_dish", "radar dish: light grey with ribs")
def _():
    img = solid((190, 188, 182))
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    d = np.sqrt((xx - 32) ** 2 + (yy - 32) ** 2)
    for rr in range(6, 32, 6):
        img[np.abs(d - rr) < 0.7] *= [0.7, 0.7, 0.7, 1]
    return grain(img, 59, 0.04)


# --- Millennium Falcon: inside --------------------------------------------------------------


FAL_PAD = (196, 188, 170)


@tile("fal_wall_pad", "freighter wall padding: quilted off-white cushions")
def _():
    img = solid(FAL_PAD)
    img = grain(img, 61, 0.04)
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    for (cx, cy) in [(16, 16), (48, 16), (16, 48), (48, 48)]:
        d = np.maximum(np.abs(xx + 0.5 - cx), np.abs(yy + 0.5 - cy)) / 16.0
        puff = 1.12 - 0.3 * d ** 2
        img[..., :3] *= np.where(d < 1.0, puff, 1.0)[..., None]
    for v in (0, 32):
        line_h(img, v, 0.62)
        line_v(img, v, 0.62)
    for (x, y) in [(31, 31), (63, 31), (31, 63), (63, 63), (0, 0)]:
        rect(img, x - 1, y - 1, x + 1, y + 1, (120, 112, 100))
    stain(img, 62, 0.3, 3)
    return np.clip(img, 0, 1)


@tile("fal_wall_rib", "freighter wall: grey structural rib with bolts")
def _():
    img = solid((122, 120, 116))
    img = grain(img, 63, 0.05)
    bevel(img, 0, 0, 64, 64, 1.2, 0.6, 2)
    for y in range(6, 64, 10):
        rivet(img, 8, y)
        rivet(img, 54, y)
    stain(img, 64, 0.4, 4)
    return img


@tile("fal_wall_tech", "freighter wall: panels, conduits and a junction box")
def _():
    img = solid((140, 136, 128))
    img = grain(img, 65, 0.05)
    inset(img, 2, 2, 62, 30)
    inset(img, 2, 34, 30, 62)
    rect(img, 36, 36, 58, 58, (90, 88, 84))
    bevel(img, 36, 36, 58, 58, 1.25, 0.6)
    for x in (40, 46, 52):
        rect(img, x, 40, x + 3, 44, (180, 60, 40))
    for y in (8, 14, 20):
        rect(img, 6, y, 58, y + 3, (100, 98, 92))
        line_h(img, y, 1.3, 6, 58)
    stain(img, 66, 0.45, 4)
    return img


@tile("fal_floor", "freighter floor: metal grating over dark gaps")
def _():
    img = solid((96, 94, 90))
    for y in range(0, 64, 8):
        rect(img, 0, y + 5, 64, y + 8, (34, 33, 32))
        line_h(img, y, 1.25)
    for x in range(0, 64, 32):
        rect(img, x, 0, x + 2, 64, (70, 68, 66))
    stain(img, 67, 0.4, 4)
    return grain(img, 68, 0.05)


@tile("fal_floor_plate", "freighter floor: worn deck plate")
def _():
    # Worn plates with a fine tread, polished where one walks, dirt in the joints, a screw in each corner.
    img = solid((112, 109, 103))
    img = grain(img, 69, 0.07, 24)
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    a = ((xx % 8 == 2) | (xx % 8 == 3)) & (yy % 8 > 0) & (yy % 8 < 4)
    c = ((yy % 8 == 6) | (yy % 8 == 5)) & (xx % 8 > 4)
    img[a | c] *= [1.13, 1.13, 1.12, 1]
    low = np.roll(a | c, 1, axis=0) & ~(a | c)
    img[low] *= [0.88, 0.88, 0.89, 1]
    for v in (0, 32):
        line_h(img, v, 0.52)
        line_v(img, v, 0.52)
        line_h(img, v + 1, 1.16)
        line_v(img, v + 1, 1.12)
    for x in (4, 27, 36, 59):
        for y in (4, 27, 36, 59):
            rivet(img, x, y, 1.35, 0.55)
    worn = np.clip(fbm(270, 3, 3) * 1.6 - 0.45, 0, 1)
    img[..., :3] *= (0.86 + 0.24 * worn)[..., None]
    stain(img, 70, 0.55, 3)
    scratches(img, 71, 10, 1.14, 9)
    return np.clip(img, 0, 1)


@tile("fal_ceiling", "freighter ceiling: ribs and conduits")
def _():
    img = solid((128, 124, 118))
    img = grain(img, 72, 0.05)
    for x in (0, 32):
        rect(img, x, 0, x + 6, 64, (96, 94, 90))
        line_v(img, x + 6, 0.6)
    for y in (16, 44):
        rect(img, 0, y, 64, y + 4, (80, 78, 74))
        line_h(img, y, 1.25)
    stain(img, 73, 0.45, 4)
    return img


@tile("fal_ceiling_light", "freighter ceiling light panel (base)")
def _():
    img = solid((128, 124, 118))
    inset(img, 4, 4, 60, 60)
    rect(img, 10, 10, 54, 54, (220, 214, 196))
    return img


@tile("fal_ceiling_light_glow", "glow: the warm ceiling light")
def _():
    img = dark()
    rect(img, 10, 10, 54, 54, (255, 238, 205))
    return img


@tile("fal_metal", "freighter metal: grey, scuffed")
def _():
    img = solid((116, 114, 110))
    img = grain(img, 74, 0.06)
    scratches(img, 75, 18, 1.2)
    stain(img, 76, 0.4, 3)
    return img


@tile("fal_metal_dark", "freighter dark metal")
def _():
    img = solid((70, 68, 66))
    img = grain(img, 77, 0.08, 24)
    for y in (0, 32):
        line_h(img, y, 0.55)
        line_h(img, y + 1, 1.3)
    for x in (5, 58):
        for y in (6, 26, 38, 58):
            rivet(img, x, y, 1.5, 0.5)
    stain(img, 177, 0.4, 3)
    scratches(img, 78, 16, 1.25)
    return np.clip(img, 0, 1)


@tile("fal_console", "cockpit panel: rows of switches and gauges (base)")
def _():
    img = solid((70, 68, 66))
    img = grain(img, 79, 0.05)
    r = rng(80)
    for row in range(5):
        y = 4 + row * 12
        rect(img, 2, y - 1, 62, y + 9, (52, 50, 48))
        for x in range(4, 60, 4):
            kind = r.integers(0, 4)
            if kind == 0:
                rect(img, x, y + 2, x + 2, y + 6, (200, 196, 186))
            elif kind == 1:
                rect(img, x, y + 1, x + 3, y + 4, (30, 30, 30))
            elif kind == 2:
                rect(img, x, y + 3, x + 3, y + 6, (150, 40, 30))
            else:
                rect(img, x, y + 2, x + 3, y + 5, (120, 118, 110))
    rect(img, 22, 40, 42, 60, (16, 20, 18))
    return img


@tile("fal_console_glow", "glow: indicator lamps and a green scope")
def _():
    img = dark()
    r = rng(81)
    for row in range(5):
        y = 4 + row * 12
        for x in range(4, 60, 4):
            if r.random() < 0.35:
                col = [(255, 80, 50), (255, 190, 60), (90, 255, 110), (120, 190, 255)][r.integers(0, 4)]
                rect(img, x + 1, y + 7, x + 2, y + 8, col)
    for x in range(23, 41):
        y = int(50 + 6 * math.sin(x / 2.5))
        rect(img, x, y, x + 1, y + 1, (100, 255, 140))
    return img


@tile("fal_screen_glow", "glow: a targeting/readout screen (amber)")
def _():
    img = dark()
    r = rng(82)
    for y in range(8, 56, 5):
        w = r.integers(10, 44)
        rect(img, 8, y, 8 + w, y + 2, (255, 170, 60))
    rect(img, 6, 6, 58, 7, (255, 170, 60))
    rect(img, 6, 57, 58, 58, (255, 170, 60))
    return img


@tile("fal_couch", "lounge couch: worn leather-like cushions")
def _():
    # Channels of stuffed leather, worn light on their backs, dark in the seams; a seam across below the top.
    img = solid((150, 98, 64))
    img = grain(img, 83, 0.09, 24)
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    t = ((xx + 0.5) % 16) / 16.0
    img[..., :3] *= (0.5 + 0.62 * np.sin(t * math.pi) ** 0.7)[..., None]
    img[..., :3] *= (1.06 - 0.2 * (yy / 64.0))[..., None]
    for y in (8, 9):
        line_h(img, y, 0.66 if y == 8 else 1.12)
    for x in range(0, 64, 16):
        for y in range(12, 64, 4):
            rect(img, x + 1, y, x + 2, y + 2, factor=1.25)
    stain(img, 84, 0.45, 4, (0.62, 0.55, 0.5))
    scratches(img, 184, 10, 1.14, 9)
    return np.clip(img, 0, 1)


@tile("fal_table", "the round game table top: dark with a ring pattern")
def _():
    # The rim round the game board: dark enamel, a brass inlay.
    img = solid((44, 47, 48))
    img = grain(img, 85, 0.06)
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    d = np.sqrt((xx + 0.5 - 32) ** 2 + (yy + 0.5 - 32) ** 2)
    img[(np.abs(d - 30.2) < 0.9) | (np.abs(d - 25.4) < 0.6)] = [0.56, 0.45, 0.27, 1]
    img[d < 25] = [0.13, 0.145, 0.15, 1]
    scratches(img, 185, 10, 1.25, 8)
    return img


@tile("fal_holo_glow", "glow: green-blue hologram light")
def _():
    img = dark()
    for y in range(TILE):
        v = 0.55 + 0.45 * (y % 3 == 0)
        img[y, :, :3] = [0.35 * v, 0.95 * v, 0.75 * v]
    return img


@tile("fal_pipe", "freighter pipe: copper-brown banded")
def _():
    img = solid((150, 112, 84))
    for y in range(TILE):
        img[y, :, :3] *= 0.6 + 0.6 * math.sin(math.pi * (y + 0.5) / TILE)
    for x in range(0, 64, 20):
        rect(img, x, 0, x + 4, 64, (110, 108, 104))
    return grain(img, 86, 0.05)


@tile("fal_pipe_grey", "freighter pipe: grey banded")
def _():
    img = solid((150, 148, 142))
    for y in range(TILE):
        img[y, :, :3] *= 0.6 + 0.6 * math.sin(math.pi * (y + 0.5) / TILE)
    for x in range(0, 64, 12):
        rect(img, x, 0, x + 2, 64, factor=0.7)
    return grain(img, 87, 0.05)


@tile("fal_machine", "freighter machinery block: panels, gauges, warning marks")
def _():
    img = solid((104, 102, 98))
    img = grain(img, 88, 0.06)
    inset(img, 2, 2, 62, 62)
    for (x0, y0) in [(6, 6), (34, 6)]:
        rect(img, x0, y0, x0 + 24, y0 + 22, (80, 78, 74))
        bevel(img, x0, y0, x0 + 24, y0 + 22, 1.25, 0.6)
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    d = np.sqrt((xx + 0.5 - 18) ** 2 + (yy + 0.5 - 46) ** 2)
    img[d < 9] = [0.85, 0.83, 0.78, 1]
    img[np.abs(d - 9) < 0.8] = [0.2, 0.2, 0.2, 1]
    stripe = ((xx + yy) // 4 % 2 == 0) & (xx > 34) & (xx < 60) & (yy > 50) & (yy < 58)
    img[stripe] = [0.8, 0.62, 0.12, 1]
    stain(img, 89, 0.5, 4)
    return img


@tile("fal_hyperdrive_glow", "glow: the hyperdrive core, pulsing blue")
def _():
    img = dark()
    n = fbm(90, 4, 3)
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    v = 0.5 + 0.5 * np.sin(xx / 64 * math.pi * 4 + n * 5)
    img[..., 0] = 0.25 + 0.35 * v
    img[..., 1] = 0.55 + 0.35 * v
    img[..., 2] = 1.0
    return img


@tile("fal_crate", "freighter cargo crate: olive, stencilled")
def _():
    img = solid((112, 112, 92))
    img = grain(img, 91, 0.05)
    bevel(img, 1, 1, 63, 63, 1.2, 0.6, 2)
    rect(img, 6, 30, 58, 34, (70, 70, 58))
    rect(img, 10, 10, 26, 14, (220, 214, 196))
    stain(img, 92, 0.45, 3)
    return img


@tile("fal_hatch", "floor hatch: round-cornered plate with handles")
def _():
    img = solid((100, 98, 94))
    img = grain(img, 93, 0.05)
    inset(img, 3, 3, 61, 61, 1.3, 0.55)
    rect(img, 26, 28, 38, 32, (50, 48, 46))
    for (x, y) in [(6, 6), (56, 6), (6, 56), (56, 56)]:
        rivet(img, x, y)
    return img


@tile("fal_bunk", "crew bunk mattress: grey-blue fabric")
def _():
    img = solid((120, 128, 140))
    img = grain(img, 94, 0.06)
    for y in range(0, 64, 16):
        line_h(img, y, 0.7)
    stain(img, 95, 0.3, 3)
    return img


@tile("white", "plain white (tinted by vertex colour)")
def _():
    return solid((255, 255, 255))


# --- Phase 17: the crew of the Star Destroyer (drawn figures) ----------------------------------
# Faces of blocky figures (a tile per face of a box, stretched to it): troopers in white armour,
# officers in grey uniforms, technicians in black. Inspired by the look, not copied.


# --- Phase 22: finer armour and suits for the troopers and the reactor workers ----------------
# Painted here like everything else (gradients, plate seams, small parts); inspired by the films'
# armour, nothing copied from them or from any game.


def vgrad(img, top, bottom, x0=0, x1=TILE, y0=0, y1=TILE):
    """Shades rows from factor `top` to factor `bottom` (light from above)."""
    for y in range(y0, y1):
        t = (y - y0) / max(1, y1 - y0 - 1)
        img[y, x0:x1, :3] *= top + (bottom - top) * t
    np.clip(img, 0, 1, out=img)


def hgrad_round(img, edge=0.8, x0=0, x1=TILE, y0=0, y1=TILE):
    """Darkens towards the left and right edges: a round surface turning away."""
    w = x1 - x0
    for x in range(x0, x1):
        t = abs((x - x0) / max(1, w - 1) * 2 - 1)
        img[y0:y1, x, :3] *= 1.0 - (1.0 - edge) * t ** 2
    np.clip(img, 0, 1, out=img)


def seam(img, x0, y0, x1, y1, factor=0.62):
    """A thin dark seam line between plates, with a light edge under it."""
    if y0 == y1:
        line_h(img, y0, factor, x0, x1)
        if y0 + 1 < TILE:
            line_h(img, y0 + 1, 1.08, x0, x1)
    else:
        line_v(img, x0, factor, y0, y1)
        if x0 + 1 < TILE:
            line_v(img, x0 + 1, 1.08, y0, y1)


def ellipse(img, cx, cy, rx, ry, rgb=None, factor=None):
    for y in range(max(0, int(cy - ry)), min(TILE, int(cy + ry) + 1)):
        for x in range(max(0, int(cx - rx)), min(TILE, int(cx + rx) + 1)):
            if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0:
                if rgb is not None:
                    img[y, x, :3] = np.array(rgb) / 255.0
                if factor is not None:
                    img[y, x, :3] = np.clip(img[y, x, :3] * factor, 0, 1)


def armour_white(seed):
    img = solid((226, 228, 232))
    grain(img, seed, 0.035)
    return img


@tile("crew_trooper_helmet", "crew: trooper helmet, front (eyes, breathing grille)")
def _():
    img = armour_white(1701)
    vgrad(img, 1.06, 0.9)
    hgrad_round(img, 0.82)
    # The brow ridge and the cheek plates.
    seam(img, 6, 18, 58, 18)
    bevel(img, 8, 4, 56, 18, 1.08, 0.9, 1)
    # Eye lenses: big dark drops, slanting down and out, a glint in each.
    for cx, slant in ((21, -1), (43, 1)):
        for y in range(20, 34):
            half = 6 + (y - 20) // 4
            off = slant * (y - 20) // 3
            for x in range(cx - half + off, cx + half + off):
                if 0 <= x < TILE:
                    img[y, x, :3] = (18 / 255.0, 20 / 255.0, 24 / 255.0)
        rect(img, cx - 4 + slant, 22, cx - 1 + slant, 24, (70, 80, 96))
    # The nose ridge between the eyes, the "frown" under it.
    rect(img, 30, 20, 34, 38, factor=0.9)
    for x in range(14, 50):
        y = 42 + abs(x - 32) // 6
        img[y:y + 2, x, :3] *= 0.55
    # The breathing grille: grey with dark slots, two round vents beside it.
    rect(img, 24, 46, 40, 56, (96, 100, 108))
    for x in range(25, 40, 3):
        line_v(img, x, 0.45, 47, 55)
    for cx in (17, 47):
        ellipse(img, cx, 52, 4, 4, (52, 56, 62))
        ellipse(img, cx, 52, 2, 2, (110, 114, 120))
    # Side "tear" stripes (grey-blue), the chin.
    rect(img, 6, 34, 9, 52, (120, 140, 168))
    rect(img, 55, 34, 58, 52, (120, 140, 168))
    rect(img, 0, 59, 64, 64, factor=0.7)
    return img


@tile("crew_trooper_helmet_side", "crew: trooper helmet, sides and back")
def _():
    img = armour_white(1702)
    vgrad(img, 1.05, 0.88)
    hgrad_round(img, 0.86)
    # The ear cap: a raised disc with a dark ring and a little bolt, a ridge over it.
    ellipse(img, 30, 34, 11, 11, factor=0.86)
    ellipse(img, 30, 34, 8, 8, factor=1.08)
    ellipse(img, 30, 34, 3, 3, (90, 94, 100))
    seam(img, 4, 20, 60, 20)
    # Grey-blue stripes along the lower edge, the dark rim of the neck.
    for x in range(8, 58, 6):
        rect(img, x, 48, x + 3, 54, (120, 140, 168))
    rect(img, 0, 56, 64, 64, (54, 58, 64))
    return img


@tile("crew_trooper_torso", "crew: trooper chest and back (plates, black under-suit, belt)")
def _():
    img = solid((26, 28, 32))
    grain(img, 1703, 0.05)
    # The black body suit shows between the plates, with fine ribs.
    for y in range(0, 64, 3):
        line_h(img, y, 0.8)
    # Chest plate: two halves, rounded, a seam down the middle.
    rect(img, 5, 2, 59, 24, (230, 232, 236))
    vgrad(img, 1.06, 0.86, 5, 59, 2, 24)
    seam(img, 32, 4, 32, 22, 0.7)
    bevel(img, 5, 2, 59, 24, 1.06, 0.8, 1)
    # The control box on the chest: buttons in a row.
    rect(img, 22, 9, 42, 16, (64, 68, 76))
    for i, col in enumerate(((190, 60, 50), (210, 210, 210), (60, 120, 200), (210, 210, 210))):
        rect(img, 24 + i * 4, 11, 26 + i * 4, 14, col)
    # The belly: ribbed plates, narrower going down.
    for i, (x0, x1) in enumerate(((12, 52), (14, 50), (16, 48))):
        y0 = 27 + i * 6
        rect(img, x0, y0, x1, y0 + 4, (222, 224, 228))
        bevel(img, x0, y0, x1, y0 + 4, 1.05, 0.8, 1)
    # The belt: white with ammunition boxes, a grey buckle plate.
    rect(img, 0, 46, 64, 50, (210, 212, 216))
    for x in (2, 12, 44, 54):
        rect(img, x, 45, x + 8, 56, (236, 238, 240))
        bevel(img, x, 45, x + 8, 56, 1.06, 0.78, 1)
        rect(img, x + 2, 47, x + 6, 49, factor=0.8)
    rect(img, 24, 45, 40, 54, (150, 154, 160))
    bevel(img, 24, 45, 40, 54, 1.15, 0.7, 1)
    # Under it the thigh's upper edge.
    rect(img, 6, 58, 58, 64, (222, 224, 228))
    return img


@tile("crew_trooper_limb", "crew: trooper arm or leg (white plates, black joints)")
def _():
    img = solid((26, 28, 32))
    grain(img, 1704, 0.05)
    for y in range(0, 64, 3):
        line_h(img, y, 0.8)
    # Upper plate, a pad over the joint (elbow or knee), the lower plate, the cuff or boot.
    rect(img, 6, 1, 58, 24, (230, 232, 236))
    hgrad_round(img, 0.8, 6, 58, 1, 24)
    bevel(img, 6, 1, 58, 24, 1.05, 0.82, 1)
    ellipse(img, 32, 29, 12, 5, (216, 218, 222))
    ellipse(img, 32, 29, 12, 5, factor=1.0)
    rect(img, 6, 34, 58, 57, (230, 232, 236))
    hgrad_round(img, 0.8, 6, 58, 34, 57)
    bevel(img, 6, 34, 58, 57, 1.05, 0.82, 1)
    seam(img, 32, 36, 32, 55, 0.78)
    rect(img, 2, 58, 62, 64, (200, 202, 206))
    line_h(img, 58, 0.6, 2, 62)
    return img


@tile("crew_officer_face", "crew: officer's face under the cap")
def _():
    img = solid((214, 172, 140))
    grain(img, 1705, 0.04)
    # The cap: grey with a black visor.
    rect(img, 0, 0, 64, 16, (96, 102, 92))
    rect(img, 0, 14, 64, 19, (22, 22, 24))
    # Eyes, brows, nose and mouth.
    for x in (18, 40):
        rect(img, x, 28, x + 7, 32, (250, 250, 248))
        rect(img, x + 2, 28, x + 5, 32, (60, 44, 34))
        rect(img, x - 1, 24, x + 8, 26, (90, 66, 50))
    rect(img, 30, 32, 34, 42, factor=0.9)
    rect(img, 24, 47, 40, 50, (150, 90, 80))
    rect(img, 0, 19, 6, 40, (70, 52, 40))
    rect(img, 58, 19, 64, 40, (70, 52, 40))
    return img


@tile("crew_officer_head", "crew: officer's head, sides and back (cap, short hair)")
def _():
    img = solid((70, 52, 40))
    grain(img, 1706, 0.06)
    rect(img, 0, 0, 64, 18, (96, 102, 92))
    rect(img, 0, 16, 64, 19, (60, 64, 58))
    rect(img, 0, 52, 64, 64, (214, 172, 140))
    return img


@tile("crew_officer_tunic", "crew: officer's tunic (grey, belt, rank plaque)")
def _():
    img = solid((104, 110, 100))
    grain(img, 1707, 0.05)
    line_v(img, 32, 0.8, 0, 46)
    rect(img, 0, 46, 64, 52, (24, 24, 26))
    rect(img, 28, 46, 36, 52, (170, 170, 176))
    # The rank plaque: rows of small red and blue squares.
    rect(img, 8, 10, 26, 18, (40, 40, 44))
    for i, col in enumerate(((200, 50, 40), (200, 50, 40), (60, 90, 200), (220, 200, 60))):
        rect(img, 9 + i * 4, 11, 12 + i * 4, 14, col)
        rect(img, 9 + i * 4, 15, 12 + i * 4, 17, (200, 50, 40) if i % 2 else (60, 90, 200))
    rect(img, 0, 52, 64, 64, (92, 98, 88))
    return img


@tile("crew_officer_limb", "crew: officer's sleeve or trouser leg (black boot below)")
def _():
    img = solid((96, 102, 92))
    grain(img, 1708, 0.05)
    line_v(img, 32, 0.85)
    rect(img, 0, 40, 64, 64, (20, 20, 22))
    rect(img, 0, 40, 64, 42, (60, 60, 64))
    return img


@tile("crew_tech_helmet", "crew: technician's black helmet, front (visor)")
def _():
    img = solid((24, 25, 28))
    grain(img, 1709, 0.06)
    vgrad(img, 1.25, 0.85)
    hgrad_round(img, 0.75)
    # A wide visor in a raised frame, the room's lights caught in it.
    rect(img, 6, 20, 58, 36, (8, 9, 12))
    bevel(img, 5, 19, 59, 37, 1.6, 0.6, 1)
    for x in range(10, 30):
        y = 22 + (x - 10) // 5
        img[y, x, :3] = (96 / 255.0, 104 / 255.0, 122 / 255.0)
    rect(img, 46, 23, 52, 25, (70, 76, 92))
    # The mouth piece: a box with a grille and two small hoses down.
    rect(img, 22, 42, 42, 52, (52, 54, 60))
    bevel(img, 22, 42, 42, 52, 1.3, 0.7, 1)
    for x in range(24, 41, 3):
        line_v(img, x, 0.5, 44, 51)
    rect(img, 14, 48, 18, 64, (40, 42, 46))
    rect(img, 46, 48, 50, 64, (40, 42, 46))
    # A small rank patch (grey) on the brow.
    rect(img, 28, 8, 36, 13, (110, 112, 118))
    return img


@tile("crew_tech_body", "crew: technician's black suit (chest box, belt)")
def _():
    img = solid((28, 29, 32))
    grain(img, 1710, 0.06)
    vgrad(img, 1.15, 0.9)
    # Shoulder seams and a padded collar.
    rect(img, 16, 0, 48, 4, (40, 42, 46))
    seam(img, 2, 6, 62, 6, 0.7)
    # The chest box: lights, switches, a little readout.
    rect(img, 12, 10, 36, 26, (52, 54, 60))
    bevel(img, 12, 10, 36, 26, 1.35, 0.65, 1)
    for i, col in enumerate(((210, 60, 50), (70, 190, 100), (70, 120, 230), (220, 190, 60))):
        rect(img, 15 + i * 5, 13, 18 + i * 5, 16, col)
    rect(img, 15, 19, 33, 23, (20, 40, 30))
    rect(img, 16, 20, 26, 22, (60, 160, 100))
    # Ribbed hoses from the box round to the back.
    for x in range(36, 58, 2):
        line_v(img, x, 0.75 if x % 4 else 1.2, 12, 24)
    # A rank plaque, the belt with a grey buckle and a tool pouch.
    rect(img, 42, 9, 54, 13, (120, 122, 128))
    rect(img, 0, 44, 64, 50, (14, 14, 16))
    rect(img, 27, 43, 37, 51, (130, 132, 138))
    bevel(img, 27, 43, 37, 51, 1.2, 0.7, 1)
    rect(img, 6, 50, 16, 60, (40, 42, 46))
    bevel(img, 6, 50, 16, 60, 1.3, 0.7, 1)
    return img


# --- Phase 18: more people (faces, uniforms, pilots, guards, the Falcon's crew) ---------------

SKINS = ((222, 180, 148), (196, 150, 112), (150, 104, 74), (234, 196, 170))
HAIRS = ((70, 50, 36), (40, 34, 30), (150, 146, 140), (170, 120, 70))


def disc(img, cx, cy, r, rgb=None, factor=None):
    for y in range(max(0, int(cy - r)), min(TILE, int(cy + r) + 1)):
        for x in range(max(0, int(cx - r)), min(TILE, int(cx + r) + 1)):
            if (x + 0.5 - cx) ** 2 + (y + 0.5 - cy) ** 2 <= r * r:
                rect(img, x, y, x + 1, y + 1, rgb, factor)


def face_tile(seed, skin, hair, top=10, moustache=False, beard=False, brows=None, eyes=(70, 90, 110), long_hair=False):
    """A face filling the whole front of a head: hair line at {top}, eyes, nose, mouth."""
    img = solid(skin)
    grain(img, seed, 0.035)
    rect(img, 0, 0, 64, top, hair)
    grain_mask = rng(seed + 3).random((TILE, TILE)) - 0.5
    img[:top, :, :3] = np.clip(img[:top, :, :3] * (1.0 + grain_mask[:top, :, None] * 0.12), 0, 1)
    if long_hair:
        rect(img, 0, top, 7, 52, hair)
        rect(img, 57, top, 64, 52, hair)
    brows = brows or tuple(int(c * 0.8) for c in hair)
    for x in (17, 40):
        rect(img, x - 1, 24, x + 8, 26, brows)
        rect(img, x, 28, x + 7, 32, (246, 246, 242))
        rect(img, x + 2, 28, x + 5, 32, eyes)
        rect(img, x + 3, 29, x + 4, 31, (20, 20, 22))
    rect(img, 30, 31, 34, 42, factor=0.9)
    rect(img, 29, 41, 35, 43, factor=0.8)
    if moustache:
        rect(img, 24, 44, 40, 47, hair)
    rect(img, 25, 48, 39, 50, (150, 90, 80))
    if beard:
        rect(img, 8, 46, 56, 64, hair)
        rect(img, 24, 48, 40, 51, (120, 70, 64))
    rect(img, 0, top, 4, 40, factor=0.92)
    rect(img, 60, top, 64, 40, factor=0.92)
    return img


def head_side_tile(seed, skin, hair, low=40):
    """The sides and back of a bare head: hair down to {low}, skin (the neck, an ear) below."""
    img = solid(hair)
    grain(img, seed, 0.1)
    rect(img, 0, low, 64, 64, skin)
    rect(img, 26, low - 14, 36, low + 4, skin)
    rect(img, 28, low - 12, 34, low + 2, factor=0.85)
    return img


for _i, (_skin, _hair, _mo, _beard, _eyes) in enumerate((
        (SKINS[0], HAIRS[0], False, False, (70, 90, 110)),
        (SKINS[1], HAIRS[1], True, False, (60, 44, 34)),
        (SKINS[2], HAIRS[1], False, False, (50, 36, 28)),
        (SKINS[3], HAIRS[2], True, False, (80, 110, 130)))):
    def _make(skin=_skin, hair=_hair, mo=_mo, beard=_beard, eyes=_eyes, seed=1800 + _i):
        return face_tile(seed, skin, hair, 12, mo, beard, eyes=eyes)
    tile("crew_face_%d" % _i, "crew: an officer's face (variant %d), the cap is drawn over it" % _i)(_make)

for _i, (_skin, _hair) in enumerate(((SKINS[0], HAIRS[0]), (SKINS[1], HAIRS[1]), (SKINS[2], HAIRS[1]), (SKINS[3], HAIRS[2]))):
    def _make(skin=_skin, hair=_hair, seed=1810 + _i):
        return head_side_tile(seed, skin, hair)
    tile("crew_head_%d" % _i, "crew: sides and back of an officer's head (variant %d)" % _i)(_make)


@tile("crew_hair_top", "crew: the top of a head, light (tinted to the hair colour)")
def _():
    img = solid((236, 236, 236))
    grain(img, 1820, 0.14)
    for x in range(4, 64, 7):
        line_v(img, x, 0.92)
    return img


@tile("crew_uniform_tunic", "crew: an officer's tunic, light (tinted to the uniform): belt, rank plaque, code cylinders")
def _():
    img = solid((232, 232, 228))
    grain(img, 1821, 0.045)
    line_v(img, 32, 0.82, 0, 46)
    rect(img, 30, 0, 34, 6, factor=0.75)
    rect(img, 0, 46, 64, 52, (26, 26, 28))
    rect(img, 28, 46, 36, 52, (190, 190, 196))
    rect(img, 8, 10, 26, 18, (46, 46, 50))
    for i, col in enumerate(((210, 60, 50), (210, 60, 50), (70, 100, 210), (230, 210, 70))):
        rect(img, 9 + i * 4, 11, 12 + i * 4, 14, col)
        rect(img, 9 + i * 4, 15, 12 + i * 4, 17, (210, 60, 50) if i % 2 else (70, 100, 210))
    for x in (44, 48):
        rect(img, x, 8, x + 2, 18, (200, 200, 206))
    rect(img, 0, 52, 64, 64, factor=0.9)
    return img


@tile("crew_uniform_limb", "crew: an officer's sleeve or trouser leg, light (tinted), black boot below")
def _():
    img = solid((232, 232, 228))
    grain(img, 1822, 0.045)
    line_v(img, 32, 0.86)
    rect(img, 0, 40, 64, 64, (24, 24, 26))
    rect(img, 0, 40, 64, 42, (64, 64, 68))
    return img


@tile("crew_cap", "crew: an officer's cap, light (tinted), with the rank disc")
def _():
    img = solid((232, 232, 228))
    grain(img, 1823, 0.05)
    rect(img, 0, 52, 64, 64, factor=0.8)
    disc(img, 32, 30, 6, (200, 200, 206))
    disc(img, 32, 30, 3, (120, 120, 128))
    return img


@tile("crew_trooper_helmet_top", "crew: the top of a trooper's helmet (white dome, a ridge)")
def _():
    img = armour_white(1824)
    hgrad_round(img, 0.84)
    vgrad(img, 1.04, 0.9)
    # The ridge front to back, plate seams beside it.
    rect(img, 29, 0, 35, 64, factor=1.06)
    seam(img, 28, 0, 28, 64, 0.8)
    seam(img, 35, 0, 35, 64, 0.8)
    return img


@tile("crew_tech_helmet_side", "crew: technician's black helmet, sides, back and top")
def _():
    img = solid((26, 27, 30))
    grain(img, 1825, 0.06)
    vgrad(img, 1.25, 0.85)
    hgrad_round(img, 0.78)
    # A seam round the helmet, the ear piece with a little light, the rim.
    seam(img, 2, 18, 62, 18, 0.6)
    ellipse(img, 32, 34, 9, 9, (40, 42, 46))
    ellipse(img, 32, 34, 9, 9, factor=1.2)
    rect(img, 30, 32, 34, 36, (70, 170, 110))
    rect(img, 0, 50, 64, 54, (62, 64, 70))
    return img


@tile("crew_pilot_helmet", "crew: starfighter pilot's helmet, front (big lenses, breathing tubes)")
def _():
    img = solid((22, 23, 26))
    grain(img, 1826, 0.06)
    bevel(img, 2, 2, 62, 62, 1.3, 0.7, 2)
    for x in (14, 38):
        disc(img, x + 6, 26, 9, (8, 8, 10))
        disc(img, x + 4, 23, 3, (70, 74, 90))
    rect(img, 26, 38, 38, 56, (40, 42, 46))
    for y in range(40, 56, 3):
        line_h(img, y, 0.6, 26, 38)
    for side in (0, 1):
        for i in range(10):
            x = 22 - i * 2 if side == 0 else 42 + i * 2
            rect(img, x, 52 + i // 2, x + 3, 55 + i // 2, (70, 72, 78))
    rect(img, 6, 6, 12, 12, (150, 150, 156))
    rect(img, 52, 6, 58, 12, (150, 150, 156))
    return img


@tile("crew_pilot_helmet_side", "crew: pilot's helmet, sides, back and top (black, a grey emblem)")
def _():
    img = solid((22, 23, 26))
    grain(img, 1827, 0.06)
    bevel(img, 2, 2, 62, 62, 1.25, 0.72, 2)
    disc(img, 32, 30, 8, (120, 122, 128))
    disc(img, 32, 30, 5, (22, 23, 26))
    return img


@tile("crew_pilot_body", "crew: pilot's black flight suit (chest box with switches, hoses, harness)")
def _():
    img = solid((26, 27, 30))
    grain(img, 1828, 0.06)
    rect(img, 16, 6, 48, 26, (44, 46, 52))
    bevel(img, 16, 6, 48, 26, 1.3, 0.7, 1)
    for i, col in enumerate(((210, 60, 50), (220, 200, 60), (60, 120, 220), (200, 200, 206), (60, 180, 90))):
        rect(img, 19 + i * 6, 10, 23 + i * 6, 14, col)
    rect(img, 19, 17, 45, 22, (90, 92, 100))
    for x in (8, 56):
        rect(img, x - 3, 0, x + 3, 46, (60, 62, 68))
    rect(img, 0, 46, 64, 52, (14, 14, 16))
    rect(img, 26, 46, 38, 52, (150, 152, 160))
    return img


@tile("crew_pilot_limb", "crew: pilot's sleeve or leg (black, a harness strap, boots)")
def _():
    img = solid((26, 27, 30))
    grain(img, 1829, 0.06)
    rect(img, 0, 18, 64, 22, (60, 62, 68))
    rect(img, 0, 44, 64, 64, (12, 12, 14))
    return img


@tile("crew_guard_helmet", "crew: honour guard's red helmet, front (a narrow black visor)")
def _():
    img = solid((170, 24, 22))
    grain(img, 1830, 0.08)
    shade(img, 0.9 + 0.2 * (np.linspace(1, 0, TILE)[None, :] * 0 + np.linspace(1.0, 0.7, TILE)[:, None]))
    rect(img, 18, 22, 46, 27, (12, 10, 10))
    rect(img, 30, 27, 34, 46, (12, 10, 10))
    bevel(img, 2, 2, 62, 62, 1.2, 0.7, 2)
    return img


@tile("crew_guard_robe", "crew: honour guard's red robe (folds), also its hood and sleeves")
def _():
    img = solid((160, 22, 20))
    grain(img, 1831, 0.08)
    for x in range(3, 64, 9):
        line_v(img, x, 0.78)
        line_v(img, x + 1, 1.12)
    return img


@tile("crew_smuggler_face", "crew: the Falcon's smuggler: a face with a crooked smile, brown hair")
def _():
    img = face_tile(1832, (220, 176, 140), (92, 64, 40), 12, eyes=(70, 90, 70))
    rect(img, 34, 47, 39, 49, (150, 90, 80))
    rect(img, 38, 46, 40, 48, (150, 90, 80))
    rect(img, 24, 50, 30, 51, factor=0.92)
    return img


@tile("crew_smuggler_head", "crew: the smuggler's head, sides and back (brown hair)")
def _():
    return head_side_tile(1833, (220, 176, 140), (92, 64, 40), 44)


@tile("crew_smuggler_torso", "crew: the smuggler: white shirt, black vest, holster belt")
def _():
    img = solid((228, 224, 214))
    grain(img, 1834, 0.05)
    rect(img, 0, 0, 20, 46, (28, 28, 30))
    rect(img, 44, 0, 64, 46, (28, 28, 30))
    rect(img, 22, 0, 42, 6, factor=0.85)
    for y in (12, 22, 32):
        rect(img, 8, y, 12, y + 4, (60, 60, 64))
    rect(img, 0, 46, 64, 53, (90, 60, 36))
    rect(img, 6, 46, 14, 53, (180, 170, 140))
    rect(img, 50, 46, 60, 60, (70, 46, 28))
    rect(img, 0, 53, 64, 64, (40, 44, 60))
    return img


@tile("crew_smuggler_arm", "crew: the smuggler's sleeve (white shirt, the hand below)")
def _():
    img = solid((228, 224, 214))
    grain(img, 1835, 0.05)
    line_v(img, 32, 0.9)
    rect(img, 0, 52, 64, 64, (220, 176, 140))
    return img


@tile("crew_smuggler_legs", "crew: the smuggler's trousers (dark blue, a red stripe, boots)")
def _():
    img = solid((40, 44, 62))
    grain(img, 1836, 0.06)
    rect(img, 4, 0, 8, 40, (150, 40, 34))
    rect(img, 56, 0, 60, 40, (150, 40, 34))
    rect(img, 0, 40, 64, 64, (36, 26, 20))
    return img


@tile("crew_wookiee_face", "crew: the tall furry mechanic's face (fur, deep-set eyes, a dark nose)")
def _():
    img = solid((118, 84, 52))
    grain(img, 1837, 0.2, 32)
    for x in (14, 38):
        rect(img, x, 22, x + 12, 30, (70, 48, 30))
        rect(img, x + 3, 24, x + 8, 28, (30, 22, 16))
        rect(img, x + 4, 25, x + 6, 27, (120, 160, 190))
    rect(img, 26, 34, 38, 42, (40, 28, 22))
    rect(img, 22, 48, 42, 52, (60, 30, 26))
    return img


@tile("crew_wookiee_fur", "crew: brown fur (shaggy streaks)")
def _():
    img = solid((122, 88, 56))
    grain(img, 1838, 0.22, 32)
    r = rng(1839)
    for _ in range(90):
        x = int(r.integers(0, 64))
        y = int(r.integers(0, 56))
        rect(img, x, y, x + 1, y + int(r.integers(4, 10)), factor=float(r.choice([0.75, 1.2])))
    return img


@tile("crew_wookiee_torso", "crew: brown fur with a bandolier across it")
def _():
    img = solid((122, 88, 56))
    grain(img, 1840, 0.22, 32)
    for i in range(64):
        y = int(i * 0.9)
        rect(img, i, y, i + 1, min(64, y + 9), (78, 66, 52))
        if i % 9 < 5:
            rect(img, i, y + 2, i + 1, min(64, y + 7), (170, 172, 176))
    return img


@tile("crew_rebel_face", "crew: a rebel passenger's face (short dark hair)")
def _():
    return face_tile(1841, (196, 150, 112), (36, 30, 26), 13, eyes=(60, 44, 34))


@tile("crew_rebel_head", "crew: the rebel's head, sides and back")
def _():
    return head_side_tile(1842, (196, 150, 112), (36, 30, 26), 42)


@tile("crew_rebel_suit", "crew: an orange flight suit with a white vest and harness")
def _():
    img = solid((214, 112, 40))
    grain(img, 1843, 0.06)
    rect(img, 12, 0, 52, 30, (226, 224, 216))
    rect(img, 30, 0, 34, 30, factor=0.8)
    for x in (18, 44):
        rect(img, x - 2, 0, x + 2, 46, (50, 50, 54))
    rect(img, 22, 8, 28, 14, (180, 50, 40))
    rect(img, 0, 46, 64, 52, (50, 50, 54))
    return img


@tile("crew_rebel_limb", "crew: the rebel's orange sleeve or leg, a black boot or glove below")
def _():
    img = solid((214, 112, 40))
    grain(img, 1844, 0.06)
    line_v(img, 32, 0.88)
    rect(img, 0, 46, 64, 64, (30, 30, 32))
    return img


# --- Phase 19: the story (its people, portraits and things) -----------------------------------


@tile("story_kestrel_face", "story: Kestrel, the spy: a narrow face, short auburn hair swept to one side, a scar on the cheek")
def _():
    img = face_tile(1900, (226, 186, 158), (128, 66, 40), 11, eyes=(86, 120, 96))
    # The fringe falls over one side of the brow.
    for x in range(0, 30):
        rect(img, x, 11, x + 1, 11 + max(0, 9 - x // 3), (128, 66, 40))
    # A thin scar across the left cheek.
    for i in range(7):
        rect(img, 44 + i, 36 + i // 2, 45 + i, 37 + i // 2, factor=0.78)
    return img


@tile("story_kestrel_head", "story: Kestrel's head, sides and back (short auburn hair)")
def _():
    return head_side_tile(1901, (226, 186, 158), (128, 66, 40), 38)


@tile("story_kestrel_suit", "story: Kestrel's grey work suit (an old Imperial technician's, the badge torn off), tool belt")
def _():
    img = solid((70, 74, 78))
    grain(img, 1902, 0.07)
    line_v(img, 32, 0.78, 0, 44)
    # Where the badge was: lighter cloth, loose threads.
    rect(img, 10, 10, 24, 18, factor=1.25)
    for x in (11, 15, 19, 22):
        rect(img, x, 18, x + 1, 20, factor=0.7)
    rect(img, 40, 8, 54, 22, (58, 62, 66))
    bevel(img, 40, 8, 54, 22, 1.2, 0.75, 1)
    # The tool belt with pouches.
    rect(img, 0, 44, 64, 50, (52, 40, 30))
    for x in (6, 22, 42):
        rect(img, x, 44, x + 10, 56, (66, 52, 38))
        bevel(img, x, 44, x + 10, 56, 1.2, 0.7, 1)
    rect(img, 30, 44, 34, 50, (170, 170, 176))
    rect(img, 0, 56, 64, 64, factor=0.9)
    return img


@tile("story_kestrel_limb", "story: Kestrel's sleeve or trouser leg (grey), a dark glove or boot below")
def _():
    img = solid((70, 74, 78))
    grain(img, 1903, 0.07)
    line_v(img, 32, 0.86)
    rect(img, 0, 22, 64, 26, factor=0.85)
    rect(img, 0, 46, 64, 64, (34, 30, 28))
    return img


@tile("story_mira_face", "story: Lt. Mira Sen: dark hair pulled back tight, dark eyes, a calm look")
def _():
    img = face_tile(1904, (150, 104, 74), (24, 20, 18), 12, eyes=(46, 32, 24))
    rect(img, 28, 12, 36, 16, (24, 20, 18))
    return img


@tile("story_mira_head", "story: Mira's head, sides and back (black hair in a knot at the back)")
def _():
    img = head_side_tile(1905, (150, 104, 74), (24, 20, 18), 40)
    disc(img, 32, 22, 9, (30, 26, 22))
    disc(img, 30, 20, 3, factor=1.3)
    return img


@tile("story_hale_face", "story: Lt. Corvan Hale of the security bureau: pale, sharp, pale blond hair combed back, grey eyes")
def _():
    img = face_tile(1906, (234, 204, 182), (208, 190, 140), 9, eyes=(120, 130, 140), brows=(170, 150, 110))
    # A thin, set mouth.
    rect(img, 25, 48, 39, 50, (180, 120, 110))
    rect(img, 26, 49, 38, 50, factor=0.7)
    # High cheekbones.
    rect(img, 12, 36, 20, 40, factor=0.92)
    rect(img, 44, 36, 52, 40, factor=0.92)
    return img


@tile("story_hale_head", "story: Hale's head, sides and back (pale blond hair, short)")
def _():
    return head_side_tile(1907, (234, 204, 182), (208, 190, 140), 36)


@tile("story_tamsin_face", "story: Tamsin, the prisoner: long brown hair, a bruise, tired eyes")
def _():
    img = face_tile(1908, (212, 168, 132), (96, 60, 36), 12, eyes=(80, 100, 70), long_hair=True)
    disc(img, 47, 33, 4, (150, 110, 120))
    rect(img, 16, 33, 25, 34, factor=0.82)
    rect(img, 39, 33, 48, 34, factor=0.82)
    return img


@tile("story_tamsin_head", "story: Tamsin's head, sides and back (long brown hair)")
def _():
    return head_side_tile(1909, (212, 168, 132), (96, 60, 36), 60)


@tile("story_prisoner_suit", "story: a prisoner's overall (faded grey-orange), a number on the chest")
def _():
    img = solid((150, 112, 80))
    grain(img, 1910, 0.08)
    stain(img, 1911, 0.3)
    line_v(img, 32, 0.8)
    rect(img, 8, 10, 26, 18, (230, 226, 214))
    for i, w in enumerate((3, 2, 3, 3)):
        rect(img, 10 + i * 4, 12, 10 + i * 4 + w, 16, (40, 40, 44))
    rect(img, 0, 46, 64, 50, factor=0.75)
    return img


@tile("story_shadow_mask", "story: the Shadowblade's mask: dark metal, a narrow red visor slit, cheek vents")
def _():
    img = solid((26, 24, 28))
    grain(img, 1912, 0.08)
    bevel(img, 3, 3, 61, 61, 1.3, 0.6, 2)
    # The hood's edge round the mask.
    rect(img, 0, 0, 64, 6, (14, 12, 16))
    rect(img, 0, 0, 5, 64, (14, 12, 16))
    rect(img, 59, 0, 64, 64, (14, 12, 16))
    # The visor: a red slit.
    rect(img, 12, 24, 52, 30, (40, 6, 8))
    rect(img, 14, 26, 50, 28, (230, 40, 34))
    rect(img, 30, 26, 34, 28, (255, 140, 120))
    # Vents on the cheeks, a grille below.
    for y in range(36, 52, 4):
        rect(img, 14, y, 24, y + 2, (10, 10, 12))
        rect(img, 40, y, 50, y + 2, (10, 10, 12))
    rect(img, 28, 40, 36, 56, (44, 42, 48))
    for y in range(41, 56, 3):
        line_h(img, y, 0.5, 28, 36)
    return img


@tile("story_shadow_hood", "story: the Shadowblade's hood, sides, back and top (black cloth, folds)")
def _():
    img = solid((22, 20, 24))
    grain(img, 1913, 0.12)
    for x in range(5, 64, 9):
        line_v(img, x, 1.35)
        line_v(img, x + 1, 0.7)
    return img


@tile("story_shadow_robe", "story: the Shadowblade's robe: black, layered, a belt with a red-lit buckle")
def _():
    img = solid((24, 22, 26))
    grain(img, 1914, 0.1)
    # The front opening, layered folds.
    rect(img, 28, 0, 36, 64, (16, 14, 18))
    for x in (8, 18, 46, 56):
        line_v(img, x, 1.3)
    rect(img, 0, 40, 64, 46, (40, 38, 44))
    rect(img, 28, 39, 36, 47, (110, 20, 22))
    rect(img, 30, 41, 34, 45, (240, 60, 50))
    # Armour plates on the shoulders.
    rect(img, 0, 0, 64, 6, (48, 46, 52))
    bevel(img, 0, 0, 64, 6, 1.3, 0.6, 1)
    return img


@tile("story_shadow_limb", "story: the Shadowblade's sleeve or leg (black cloth, wrapped), armoured glove or boot below")
def _():
    img = solid((24, 22, 26))
    grain(img, 1915, 0.1)
    for y in range(4, 44, 7):
        line_h(img, y, 1.3)
    rect(img, 0, 44, 64, 64, (44, 42, 48))
    bevel(img, 0, 44, 64, 64, 1.3, 0.6, 1)
    return img


@tile("story_ilyra_face", "story: Ilyra Voss (as her hologram shows her): an older face, grey hair in a braid, a calm, sad look")
def _():
    img = face_tile(1916, (220, 190, 168), (176, 172, 168), 10, eyes=(110, 120, 130))
    # Lines of age.
    for y in (20, 22):
        line_h(img, y, 0.9, 20, 44)
    rect(img, 14, 34, 18, 35, factor=0.85)
    rect(img, 46, 34, 50, 35, factor=0.85)
    return img


@tile("story_ilyra_robe", "story: Ilyra's robe in the hologram: light, a wide sash")
def _():
    img = solid((206, 194, 170))
    grain(img, 1917, 0.06)
    for x in (10, 22, 42, 54):
        line_v(img, x, 0.85)
    rect(img, 26, 0, 38, 64, factor=0.9)
    rect(img, 0, 36, 64, 46, (150, 120, 84))
    return img


@tile("story_m31_portrait", "story: portrait of M-31, the mouse droid (seen from the front, a red sensor eye)")
def _():
    img = solid((16, 20, 28))
    rect(img, 6, 22, 58, 52, (34, 34, 38))
    bevel(img, 6, 22, 58, 52, 1.35, 0.6, 2)
    rect(img, 12, 28, 52, 40, (58, 58, 62))
    bevel(img, 12, 28, 52, 40, 1.2, 0.7, 1)
    disc(img, 32, 34, 5, (40, 6, 6))
    disc(img, 32, 34, 3, (240, 50, 40))
    rect(img, 31, 33, 32, 34, (255, 200, 190))
    for x in (14, 44):
        rect(img, x, 44, x + 6, 50, (150, 150, 156))
    rect(img, 8, 52, 18, 58, (24, 24, 26))
    rect(img, 46, 52, 56, 58, (24, 24, 26))
    return img


@tile("story_r2_portrait", "story: portrait of R2-V7, the astromech (its dome, a big eye, copper panels)")
def _():
    img = solid((16, 20, 28))
    disc(img, 32, 40, 24, (210, 212, 216))
    rect(img, 0, 40, 64, 64, (16, 20, 28))
    rect(img, 8, 40, 56, 64, (220, 222, 226))
    rect(img, 8, 40, 56, 42, (120, 122, 128))
    for x in (16, 36):
        rect(img, x, 24, x + 12, 34, (176, 96, 52))
        bevel(img, x, 24, x + 12, 34, 1.25, 0.7, 1)
    disc(img, 32, 20, 5, (20, 20, 24))
    disc(img, 32, 20, 3, (60, 80, 200))
    rect(img, 31, 19, 33, 21, (200, 210, 255))
    rect(img, 18, 46, 46, 56, (176, 96, 52))
    for x in range(20, 46, 4):
        line_v(img, x, 0.7, 47, 55)
    disc(img, 48, 30, 2, (240, 60, 50))
    return img


@tile("story_funke_portrait", "story: Funke's mark (the player's own lines): an orange spark on dark blue")
def _():
    img = solid((18, 24, 36))
    glow_blob(img, 32, 32, 26, (120, 60, 20), 0.6)
    pts = [(32, 8), (36, 26), (56, 32), (36, 38), (32, 56), (28, 38), (8, 32), (28, 26)]
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    inside = np.zeros((TILE, TILE), bool)
    n = len(pts)
    for i in range(n):
        (x0, y0), (x1, y1) = pts[i], pts[(i + 1) % n]
        cond = ((y0 > yy + 0.5) != (y1 > yy + 0.5)) & (xx + 0.5 < (x1 - x0) * (yy + 0.5 - y0) / ((y1 - y0) or 1e-6) + x0)
        inside ^= cond
    for c, v in enumerate((255, 170, 70)):
        img[..., c] = np.where(inside, v / 255.0, img[..., c])
    glow_blob(img, 32, 32, 8, (255, 240, 200), 0.9)
    return img


@tile("story_terminal_portrait", "story: a terminal speaking (a screen with lines of text and a cursor)")
def _():
    img = solid((14, 18, 24))
    rect(img, 6, 8, 58, 52, (10, 24, 30))
    bevel(img, 6, 8, 58, 52, 0.6, 1.3, 2)
    r = rng(1918)
    for i, y in enumerate(range(14, 46, 5)):
        w = int(r.integers(14, 44))
        rect(img, 11, y, 11 + w, y + 2, (90, 200, 210) if i else (230, 200, 90))
    rect(img, 11, 46, 15, 49, (160, 240, 250))
    rect(img, 22, 54, 42, 58, (40, 44, 50))
    return img


@tile("story_bird_sign", "story: Kestrel's sign: a falcon scratched into a dark metal panel")
def _():
    img = solid((50, 52, 56))
    grain(img, 1919, 0.1)
    stain(img, 1920, 0.4)
    # The bird, scratched in light lines: wings spread, head to one side.
    pts = [(32, 12), (35, 16), (34, 22), (44, 18), (58, 10), (52, 22), (40, 30), (37, 40), (41, 50), (32, 46), (23, 50), (27, 40), (24, 30), (12, 22),
           (6, 10), (20, 18), (30, 22), (29, 16), (32, 12)]
    for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
        steps = max(abs(x1 - x0), abs(y1 - y0)) * 2
        for i in range(steps + 1):
            x = x0 + (x1 - x0) * i / steps
            y = y0 + (y1 - y0) * i / steps
            rect(img, x, y, x + 1, y + 1, (200, 204, 210))
            rect(img, x + 1, y + 1, x + 2, y + 2, factor=0.6)
    scratches(img, 1921, 8, 1.2, 6)
    return img


@tile("story_machine", "story: old maintenance machinery: grimy panels, gauges, a warning stripe")
def _():
    img = solid((86, 88, 84))
    grain(img, 1922, 0.1)
    stain(img, 1923, 0.5, 4, (0.7, 0.62, 0.5))
    bevel(img, 2, 2, 62, 40, 1.15, 0.7, 1)
    for x in (12, 32, 52):
        disc(img, x, 18, 7, (30, 30, 32))
        disc(img, x, 18, 6, (220, 214, 190))
        rect(img, x, 13, x + 1, 19, (180, 40, 30))
    for x in range(0, 64, 8):
        for y in range(44, 52):
            rect(img, x + (y - 44), y, x + (y - 44) + 4, y + 1, (200, 160, 40))
    rect(img, 0, 44, 64, 45, factor=0.6)
    rect(img, 0, 52, 64, 64, (60, 62, 60))
    for x in range(4, 64, 6):
        line_v(img, x, 0.6, 54, 62)
    return img


@tile("story_locker", "story: a locker door (grey, vents at the top, a handle, a number plate)")
def _():
    img = solid((120, 124, 130))
    grain(img, 1924, 0.05)
    bevel(img, 1, 1, 63, 63, 1.2, 0.65, 2)
    for y in range(6, 16, 3):
        rect(img, 14, y, 50, y + 1, (40, 42, 46))
    rect(img, 50, 30, 54, 40, (60, 62, 66))
    bevel(img, 50, 30, 54, 40, 1.4, 0.6, 1)
    rect(img, 20, 22, 44, 28, (210, 210, 200))
    rect(img, 23, 24, 29, 26, (40, 40, 44))
    rect(img, 32, 24, 41, 26, (40, 40, 44))
    line_h(img, 32, 0.8, 4, 46)
    return img


@tile("story_keycard", "story: an access card, level 2 (white, a red stripe, a chip)")
def _():
    img = solid((232, 232, 228))
    rect(img, 0, 0, 64, 14, (190, 40, 36))
    rect(img, 8, 26, 22, 38, (200, 170, 70))
    for y in (29, 32, 35):
        line_h(img, y, 0.7, 8, 22)
    for i, y in enumerate((26, 32, 38, 44)):
        rect(img, 30, y, 56 - i * 5, y + 2, (60, 60, 66))
    rect(img, 44, 48, 58, 58, (60, 60, 66))
    rect(img, 47, 51, 55, 55, (232, 232, 228))
    return img


@tile("story_tracker_glow", "story: the tracker's glow (glow layer): rings of light round a bright core, a sweeping line")
def _():
    img = dark()
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    d = np.sqrt((xx + 0.5 - 32) ** 2 + (yy + 0.5 - 32) ** 2)
    rings = np.clip(1.0 - np.abs((d % 9) - 4.5) / 1.6, 0, 1) * np.clip(1.0 - d / 32, 0, 1)
    for c, v in enumerate((210, 60, 170)):
        img[..., c] = np.clip(rings * v / 255.0, 0, 1)
    glow_blob(img, 32, 32, 12, (255, 200, 240), 1.0)
    for i in range(32):
        rect(img, 32 + i, 32 - i // 3, 33 + i, 33 - i // 3, (255, 140, 220))
    return img


@tile("story_beam", "story: a lamp's beam (holo layer): bright at the lamp (top), fading out along it, a little dust")
def _():
    img = np.zeros((TILE, TILE, 4))
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    along = 1.0 - (yy + 0.5) / TILE
    dust = 0.85 + 0.3 * (fbm(1925, 3, 4) - 0.5)
    a = np.clip(along, 0, 1) ** 1.6 * dust
    img[..., 0] = 1.0
    img[..., 1] = 1.0
    img[..., 2] = 1.0
    img[..., 3] = a
    return img


@tile("story_marks", "story: the marks over someone who noticed: '?' on the left half, '!' on the right (white, tinted)")
def _():
    img = np.zeros((TILE, TILE, 4))
    def put(x0, y0, x1, y1):
        img[y0:y1, x0:x1, :3] = 1.0
        img[y0:y1, x0:x1, 3] = 1.0
    def edge(x0, y0, x1, y1):
        img[y0:y1, x0:x1, :3] = 0.15
        img[y0:y1, x0:x1, 3] = 1.0
    # Dark outlines first, then the white glyphs over them.
    for (x0, y0, x1, y1) in ((8, 6, 24, 12), (20, 10, 26, 28), (12, 24, 22, 30), (12, 28, 18, 42), (12, 48, 18, 56)):
        edge(x0 - 2, y0 - 2, x1 + 2, y1 + 2)
    for (x0, y0, x1, y1) in ((42, 6, 50, 42), (42, 48, 50, 56)):
        edge(x0 - 2, y0 - 2, x1 + 2, y1 + 2)
    for (x0, y0, x1, y1) in ((8, 6, 24, 12), (20, 10, 26, 28), (12, 24, 22, 30), (12, 28, 18, 42), (12, 48, 18, 56)):
        put(x0, y0, x1, y1)
    for (x0, y0, x1, y1) in ((42, 6, 50, 42), (42, 48, 50, 56)):
        put(x0, y0, x1, y1)
    return img


# --- Writing ---------------------------------------------------------------------------------


@tile("crew_tech_limb", "crew: technician's sleeve or trouser leg (black, a knee or elbow pad, a grey strap, boots) (Phase 22)")
def _():
    img = solid((28, 29, 32))
    grain(img, 2201, 0.06)
    vgrad(img, 1.12, 0.9)
    hgrad_round(img, 0.78)
    seam(img, 30, 0, 30, 24, 0.75)
    rect(img, 14, 24, 50, 34, (40, 42, 46))
    bevel(img, 14, 24, 50, 34, 1.35, 0.65, 1)
    rect(img, 0, 40, 64, 43, (90, 92, 98))
    rect(img, 0, 56, 64, 64, (14, 14, 16))
    line_h(img, 56, 1.4)
    return img


# --- The planet's tiles (Phase 34) -----------------------------------------------------------------
#
# Everything drawn on the planet of the second chapter (props, people, creatures, ships) has its tiles
# in groups of their own: tools/tiles/<group>.py paints them with the helpers of this file (it begins
# with "from gen_interior_textures import *"), each group has its own stretch of the atlas, and its
# numbers go into client/interior/tiles/<Group>Tiles.java. So work on one group never moves another's.

GROUPS = {  # name: (first tile, how many at most)
    "clothes": (144, 16),
    "common": (160, 64), "harbour": (224, 48), "home": (272, 64), "people": (336, 88), "imperium": (424, 56), "creatures": (480, 48),
    "ships": (528, 48), "imperial": (576, 64), "deep": (640, 48), "wilds": (688, 48), "upper": (736, 48),
    "oldquay": (784, 48), "outposts": (832, 32), "outposts2": (864, 32), "effects": (896, 48), "folk2": (944, 53), "droids": (997, 27),
}


def groups():
    """The tiles of the groups: {group: [(name, fn, comment)]}."""
    import importlib
    global TILES
    found = {}
    # (The groups import this file by its name: the same list has to be filled.)
    sys.modules.setdefault("gen_interior_textures", sys.modules[__name__])
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "tiles"))
    own = list(TILES)
    for group, (first, most) in GROUPS.items():
        if not os.path.exists(os.path.join(os.path.dirname(os.path.abspath(__file__)), "tiles", group + ".py")):
            continue
        del TILES[:]
        importlib.import_module(group)
        if len(TILES) > most:
            raise SystemExit("too many tiles in group " + group)
        found[group] = list(TILES)
    TILES[:] = own
    return found


# What only shines in places: between its lamps one sees what is under it. (Glowing things are blended by
# their alpha; a screen, which is black where it does not shine, stays as it is.)
SHINES = {"imp_hull_windows_glow", "imp_wall_strip_glow", "imp_ceiling_light_glow", "imp_console_glow", "imp_console_top_glow", "fal_engine_glow",
          "fal_ceiling_light_glow", "fal_console_glow", "fal_holo_glow", "imperium.access_glow", "imperium.slots_glow", "imperium.strip_red"}


def shining(img):
    """Its brightness as alpha, its colours at their fullest."""
    img = img.copy()
    a = img[..., :3].max(axis=-1)
    img[..., :3] /= np.maximum(a, 1e-4)[..., None]
    img[..., 3] = a
    img[a < 0.02] = 0
    return img


def main():
    if len(TILES) > min(first for first, _ in GROUPS.values()):
        raise SystemExit("too many tiles")
    atlas = np.zeros((GRID * TILE, GRID * TILE, 4))
    names = []

    def put(i, fn, name):
        img = np.clip(fn(), 0, 1)
        if name in SHINES:
            img = shining(img)
        tx, ty = i % GRID, i // GRID
        atlas[ty * TILE:(ty + 1) * TILE, tx * TILE:(tx + 1) * TILE] = img

    for i, (name, fn, comment) in enumerate(TILES):
        put(i, fn, name)
        names.append((name, i, comment))
    planet = []
    for group, tiles in groups().items():
        lines = [
            "package com.phiro.sabercraft.client.interior.tiles;",
            "",
            "/** Phase 34: the tiles of {@code tools/tiles/%s.py}, written by {@code tools/gen_interior_textures.py}: do not edit by hand. */" % group,
            "public final class %sTiles {" % group.capitalize(),
        ]
        for k, (name, fn, comment) in enumerate(tiles):
            i = GROUPS[group][0] + k
            put(i, fn, group + "." + name)
            planet.append((group + "." + name, i, comment))
            if comment:
                lines.append("\t/** %s */" % comment)
            lines.append("\tpublic static final int %s = %d;" % (name.upper(), i))
        lines += ["", "\tprivate %sTiles() {" % group.capitalize(), "\t}", "}", ""]
        folder = os.path.join(os.path.dirname(OUT_JAVA), "tiles")
        os.makedirs(folder, exist_ok=True)
        with open(os.path.join(folder, group.capitalize() + "Tiles.java"), "w") as f:
            f.write("\n".join(lines))
    out = Image.fromarray((atlas * 255 + 0.5).astype(np.uint8), "RGBA")
    os.makedirs(os.path.dirname(OUT_PNG), exist_ok=True)
    out.save(OUT_PNG)

    lines = [
        "package com.phiro.sabercraft.client.interior;",
        "",
        "/**",
        " * The tiles of the interior atlas ({@code textures/interior/atlas.png}), written by",
        " * {@code tools/gen_interior_textures.py}: do not edit by hand. A tile is {@value #TILE} pixels in a",
        " * grid of {@value #GRID} x {@value #GRID}.",
        " */",
        "public final class InteriorAtlas {",
        "\tpublic static final int TILE = %d;" % TILE,
        "\tpublic static final int GRID = %d;" % GRID,
        "",
    ]
    for name, i, comment in names:
        if comment:
            lines.append("\t/** %s */" % comment)
        lines.append("\tpublic static final int %s = %d;" % (name.upper(), i))
    lines += ["", "\tprivate InteriorAtlas() {", "\t}", "}", ""]
    os.makedirs(os.path.dirname(OUT_JAVA), exist_ok=True)
    with open(OUT_JAVA, "w") as f:
        f.write("\n".join(lines))
    print("tiles:", len(TILES), "->", OUT_PNG, os.path.getsize(OUT_PNG), "bytes")

    if "--sheet" in sys.argv:
        # (--sheet group: only that group's tiles.)
        after = sys.argv[sys.argv.index("--sheet") + 1:]
        if after:
            names = [(n[len(after[0]) + 1:], i, c) for n, i, c in planet if n.startswith(after[0] + ".")]
        scale = 2
        cols = 8
        rows = (len(names) + cols - 1) // cols
        sheet = Image.new("RGB", (cols * (TILE * scale + 8), rows * (TILE * scale + 20)), (30, 30, 30))
        dr = ImageDraw.Draw(sheet)
        for i, (name, idx, _) in enumerate(names):
            tx, ty = idx % GRID, idx // GRID
            crop = out.crop((tx * TILE, ty * TILE, (tx + 1) * TILE, (ty + 1) * TILE)).resize((TILE * scale, TILE * scale), Image.NEAREST)
            bg = Image.new("RGB", crop.size, (90, 90, 120))
            bg.paste(crop, (0, 0), crop)
            x, y = (i % cols) * (TILE * scale + 8), (i // cols) * (TILE * scale + 20)
            sheet.paste(bg, (x + 4, y + 16))
            dr.text((x + 4, y + 2), name[:22], fill=(230, 230, 230))
        sheet.save(os.environ.get("SHEET", "/tmp/interior_atlas_sheet.png"))


if __name__ == "__main__":
    main()
