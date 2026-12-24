"""Phase 34: the surfaces of the craft of the harbour world: weathered planks and iron, brass, canvas,
rope, instruments, hulls. White ones are tinted in the game with the craft's paint."""
from gen_interior_textures import *


def _planks(seed, base, count=5, wear=0.5):
    img = grain(solid(base), seed, 0.10, 16)
    long = value_noise(seed + 3, 16)
    fibre = np.repeat(rng(seed + 5).random((TILE, 1)), TILE, axis=1) * 0.5 + np.repeat(rng(seed + 6).random((TILE // 2, 1)), 2, axis=0).repeat(TILE, axis=1) * 0.5
    shade(img, 0.90 + 0.20 * fibre)
    h = TILE / count
    r = rng(seed + 9)
    for i in range(count):
        y0 = int(round(i * h))
        y1 = int(round((i + 1) * h))
        rect(img, 0, y0, TILE, y1, factor=0.88 + 0.22 * r.random())
        line_h(img, y0, 0.48)
        line_h(img, min(TILE - 1, y0 + 1), 1.14)
        cut = int(r.random() * TILE)
        rect(img, cut, y0, cut + 1, y1, factor=0.55)
        for x in ((cut + 3) % TILE, (cut - 3) % TILE):
            rivet(img, x, y0 + 3, 1.2, 0.5)
    shade(img, 1.0 - wear * 0.35 * np.clip(long - 0.45, 0, 1))
    return img


@tile("plank", "old boat planks, grey and brown")
def _():
    img = _planks(4001, (122, 104, 84))
    stain(img, 4007, 0.30, 4, (0.72, 0.76, 0.74))
    return img


def _paint(img, seed, under, amount):
    """Paint that has come off: where the noise says so the ground beneath shows."""
    n = fbm(seed, 4, 5) * 0.75 + fbm(seed + 7, 2, 16) * 0.25
    off = np.clip((amount - n) * 14, 0, 1)
    rim = np.clip((amount + 0.03 - n) * 14, 0, 1) - off
    for c in range(3):
        img[..., c] = img[..., c] * (1 - off) + under[..., c] * off
        img[..., c] *= 1 - 0.25 * rim
    return img


@tile("plank_paint", "painted boat planks, the paint worn (white, to be tinted)")
def _():
    return _paint(_planks(4021, (232, 230, 224), 5, 0.3), 4029, _planks(4021, (120, 104, 88)), 0.40)


def _iron(seed, base):
    img = grain(solid(base), seed, 0.12, 12)
    line_h(img, 0, 0.55)
    line_v(img, 0, 0.55)
    line_h(img, 1, 1.15)
    line_v(img, 1, 1.15)
    for i in range(5, TILE, 9):
        rivet(img, i, 4)
        rivet(img, i, TILE - 5)
    for y in range(13, TILE - 8, 9):
        rivet(img, 4, y)
        rivet(img, TILE - 5, y)
    return img


def _rusty(img, seed, amount=0.5):
    n = fbm(seed, 4, 5)
    streak = np.repeat(rng(seed + 1).random((1, TILE)), TILE, axis=0) * np.linspace(1, 0, TILE)[:, None]
    m = np.clip((n - (1 - amount)) * 5 + streak * 0.35 * amount, 0, 0.85)
    for c, v in enumerate((0.44, 0.26, 0.15)):
        img[..., c] = img[..., c] * (1 - m) + v * (0.65 + 0.7 * n) * m
    return img


@tile("plate", "riveted harbour iron with rust")
def _():
    return _rusty(_iron(4041, (112, 116, 116)), 4043, 0.48)


@tile("plate_paint", "riveted iron, painted, chipped (white, to be tinted)")
def _():
    return _paint(_iron(4061, (232, 232, 228)), 4066, _rusty(_iron(4061, (104, 104, 102)), 4063, 0.6), 0.37)


@tile("rust", "rust all over")
def _():
    return _rusty(grain(solid((104, 74, 54)), 4081, 0.25, 12), 4083, 0.7)


@tile("brass", "an engine drum: brass with bands and bolts")
def _():
    img = grain(solid((172, 134, 72)), 4101, 0.10, 12)
    shade(img, 0.86 + 0.28 * fbm(4103, 3, 4))
    for x in (4, 24, 44):
        rect(img, x, 0, x + 6, TILE, factor=1.16)
        rect(img, x + 6, 0, x + 7, TILE, factor=0.55)
        rect(img, x - 1, 0, x, TILE, factor=0.62)
        for y in range(4, TILE, 10):
            rivet(img, x + 3, y, 1.35, 0.55)
    stain(img, 4105, 0.35, 5, (0.62, 0.72, 0.62))
    return img


@tile("copper", "a copper pipe, green at its joints")
def _():
    img = grain(solid((168, 98, 66)), 4121, 0.10, 12)
    g = np.linspace(-1, 1, TILE)[:, None]
    shade(img, np.repeat(1.12 - 0.5 * g * g, TILE, axis=1))
    for x in (0, 32):
        rect(img, x, 0, x + 5, TILE, rgb=(86, 128, 108))
        rect(img, x + 5, 0, x + 6, TILE, factor=0.6)
    return img


@tile("intake", "an engine's mouth: blades round a hub")
def _():
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    x = (xx + 0.5) / TILE * 2 - 1
    y = (yy + 0.5) / TILE * 2 - 1
    r = np.sqrt(x * x + y * y)
    a = np.arctan2(y, x)
    blade = 0.5 + 0.5 * np.sin(a * 12 + r * 4)
    v = np.where(r < 0.25, 0.42 + 0.3 * (0.25 - r), 0.10 + 0.22 * blade * np.clip(1.1 - r, 0, 1))
    v = np.where(r > 0.90, 0.46, v)
    img = solid((255, 255, 255))
    img[..., 0] = v * 1.02
    img[..., 1] = v
    img[..., 2] = v * 0.94
    return grain(img, 4141, 0.10)


@tile("jet_glow", "glow: an engine's fire (white, to be tinted), brightest in the middle")
def _():
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    x = (xx + 0.5) / TILE * 2 - 1
    y = (yy + 0.5) / TILE * 2 - 1
    r = np.sqrt(x * x + y * y)
    img = np.ones((TILE, TILE, 4))
    img[..., 3] = np.clip(1.25 - r * 1.05, 0, 1) ** 1.3 * (0.86 + 0.14 * np.cos(r * 22))
    return img


@tile("leather", "a saddle: worn leather with a seam")
def _():
    img = grain(solid((92, 62, 44)), 4161, 0.22, 16)
    shade(img, 0.85 + 0.4 * fbm(4163, 3, 3))
    for i in range(0, TILE, 4):
        rect(img, i, 7, i + 2, 8, factor=1.6)
        rect(img, i, TILE - 8, i + 2, TILE - 7, factor=1.6)
    line_h(img, 6, 0.6)
    line_h(img, TILE - 7, 0.6)
    return img


@tile("canvas", "sail cloth, patched")
def _():
    img = grain(solid((196, 184, 158)), 4181, 0.12, 16)
    weave = 0.96 + 0.05 * ((np.indices((TILE, TILE)).sum(axis=0) % 2))
    shade(img, weave)
    line_v(img, 21, 0.80)
    line_v(img, 43, 0.80)
    rect(img, 30, 34, 52, 54, factor=0.84)
    for i in range(30, 52, 4):
        rect(img, i, 33, i + 2, 34, factor=0.55)
        rect(img, i, 54, i + 2, 55, factor=0.55)
    stain(img, 4183, 0.35, 3, (0.78, 0.72, 0.60))
    return img


@tile("net", "a rope net (holes)")
def _():
    img = np.zeros((TILE, TILE, 4))
    n = fbm(4201, 3, 8)
    for y in range(TILE):
        for x in range(TILE):
            u = (x + y) % 16
            v = (x - y) % 16
            if u < 2 or v < 2:
                k = 0.60 + 0.5 * n[y, x]
                img[y, x] = (0.56 * k, 0.47 * k, 0.34 * k, 1)
    return img


@tile("rope", "a thick rope, laid")
def _():
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    v = 0.62 + 0.38 * np.sin((xx + yy * 0.6) * np.pi * 2 / 10.667)
    img = solid((172, 146, 106))
    shade(img, 0.55 + 0.5 * v)
    return grain(img, 4221, 0.12)


@tile("gauges", "instruments of a craft (base)")
def _():
    img = grain(solid((66, 60, 54)), 4241, 0.10)
    bevel(img, 0, 0, TILE, TILE)
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    for cx, cy, r in ((17, 20, 12), (45, 17, 9), (45, 42, 12), (16, 47, 8)):
        d = np.sqrt((xx - cx) ** 2 + (yy - cy) ** 2)
        for c, v in enumerate((0.70, 0.56, 0.32)):
            img[..., c] = np.where((d < r) & (d > r - 2.2), v, img[..., c])
        for c, v in enumerate((0.13, 0.15, 0.15)):
            img[..., c] = np.where(d <= r - 2.2, v, img[..., c])
    return img


@tile("gauges_glow", "glow: hands and marks of the instruments")
def _():
    img = np.zeros((TILE, TILE, 4))
    d = ImageDraw.Draw(im := Image.new("RGBA", (TILE, TILE), (0, 0, 0, 0)))
    for cx, cy, r, a in ((17, 20, 9, -0.6), (45, 17, 6, 0.9), (45, 42, 9, 2.4), (16, 47, 5, -1.9)):
        for k in range(9):
            t = 2.4 + k * 0.6
            d.point((cx + math.cos(t) * r, cy + math.sin(t) * r), fill=(255, 214, 140, 220))
        d.line((cx, cy, cx + math.cos(a) * (r - 1), cy + math.sin(a) * (r - 1)), fill=(255, 150, 70, 255))
    img[:] = np.asarray(im) / 255.0
    return img


@tile("lamp", "glow: a harbour lamp's glass")
def _():
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    x = (xx + 0.5) / TILE * 2 - 1
    y = (yy + 0.5) / TILE * 2 - 1
    r = np.sqrt(x * x + y * y)
    img = np.ones((TILE, TILE, 4))
    img[..., 1] = 0.80 + 0.2 * np.clip(1 - r * 1.4, 0, 1)
    img[..., 2] = 0.48 + 0.5 * np.clip(1 - r * 1.6, 0, 1)
    bars = np.where((np.abs(np.abs(x) - 0.5) < 0.05), 0.55, 1.0)
    img[..., 3] = np.clip(1.15 - 0.55 * r, 0, 1) * bars
    return img


@tile("windows", "a deckhouse wall with round windows (white, to be tinted)")
def _():
    img = _paint(_iron(4281, (232, 232, 228)), 4283, _rusty(_iron(4281, (104, 104, 102)), 4285, 0.6), 0.30)
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    d = np.sqrt((xx - 31.5) ** 2 + (yy - 30) ** 2)
    for c, v in enumerate((0.66, 0.52, 0.30)):
        img[..., c] = np.where((d < 17) & (d > 13), v * (0.8 + 0.012 * (44 - yy)), img[..., c])
    for c, v in enumerate((0.10, 0.14, 0.16)):
        img[..., c] = np.where(d <= 13, v, img[..., c])
    return img


@tile("windows_glow", "glow: light behind the round window")
def _():
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    d = np.sqrt((xx - 31.5) ** 2 + (yy - 30) ** 2)
    img = np.ones((TILE, TILE, 4))
    img[..., 1] = 0.76
    img[..., 2] = 0.42
    img[..., 3] = np.clip((13 - d) * 0.8, 0, 1) * (0.62 + 0.38 * np.clip(1 - d / 13, 0, 1)) * np.where(np.abs(xx - 31.5) < 1.1, 0.25, 1)
    return img


@tile("stripes", "warning stripes, worn")
def _():
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    m = ((xx + yy) % 32) < 16
    img = solid((206, 160, 58))
    img[m] = (0.16, 0.15, 0.14, 1)
    return _paint(grain(img, 4301, 0.10), 4303, _rusty(_iron(4061, (104, 104, 102)), 4305, 0.6), 0.36)


@tile("crate", "the side of a cargo crate: boards, iron corners, a stencil")
def _():
    img = _planks(4321, (146, 116, 80), 4, 0.4)
    rect(img, 0, 0, TILE, 5, rgb=(84, 82, 78))
    rect(img, 0, TILE - 5, TILE, TILE, rgb=(84, 82, 78))
    rect(img, 0, 0, 5, TILE, rgb=(84, 82, 78))
    rect(img, TILE - 5, 0, TILE, TILE, rgb=(84, 82, 78))
    for p in (3, 17, 32, 46, 60):
        rivet(img, p, 2)
        rivet(img, p, TILE - 3)
        rivet(img, 2, p)
        rivet(img, TILE - 3, p)
    # A lamp over two waves: the harbour's mark.
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    lamp = (np.abs(xx - 32) + np.abs(yy - 24) < 8) & ~(np.abs(xx - 32) + np.abs(yy - 24) < 4)
    wave = (np.abs(yy - (40 + 2.2 * np.sin(xx * 0.62))) < 1.2) & (xx > 18) & (xx < 46)
    wave2 = (np.abs(yy - (46 + 2.2 * np.sin(xx * 0.62 + 1.2))) < 1.2) & (xx > 18) & (xx < 46)
    m = (lamp | wave | wave2) & (fbm(4327, 3, 8) > 0.38)
    img[m, :3] = (0.86, 0.82, 0.72)
    return img


@tile("grating", "an iron grating to stand on")
def _():
    img = grain(solid((58, 58, 58)), 4341, 0.12)
    for i in range(0, TILE, 8):
        rect(img, i, 0, i + 3, TILE, factor=1.75)
        rect(img, i + 3, 0, i + 4, TILE, factor=0.5)
    for i in range(0, TILE, 16):
        rect(img, 0, i, TILE, i + 3, factor=1.35)
    return _rusty(img, 4343, 0.40)


@tile("cargo", "a cargo box: ribbed sheet (white, to be tinted)")
def _():
    img = grain(solid((224, 224, 220)), 4361, 0.08)
    for i in range(0, TILE, 8):
        rect(img, i, 0, i + 4, TILE, factor=0.80)
        rect(img, i + 4, 0, i + 5, TILE, factor=1.14)
    rect(img, 0, 0, TILE, 3, factor=0.7)
    rect(img, 0, TILE - 3, TILE, TILE, factor=0.7)
    return _paint(img, 4363, _rusty(_iron(4061, (104, 104, 102)), 4365, 0.7), 0.34)


@tile("fighter", "a fighter's hull: off-white panels, soot")
def _():
    img = grain(solid((206, 202, 192)), 4381, 0.08)
    for (x0, y0, x1, y1, f) in ((0, 0, 40, 26, 1.02), (40, 0, 64, 18, 0.95), (40, 18, 64, 42, 1.04), (0, 26, 22, 64, 0.97), (22, 26, 40, 64, 1.03), (40, 42, 64, 64, 0.94)):
        rect(img, x0, y0, x1, y1, factor=f)
        line_h(img, y0, 0.66, x0, x1)
        line_v(img, x0, 0.66, y0, y1)
    rect(img, 46, 23, 58, 27, factor=0.62)
    rect(img, 27, 44, 35, 58, factor=0.72)
    rivet(img, 5, 5)
    rivet(img, 34, 5)
    rivet(img, 5, 58)
    stain(img, 4383, 0.45, 4, (0.62, 0.58, 0.54))
    scratches(img, 4385, 14, 0.78, 12)
    return img


@tile("fighter_dark", "a fighter's inner parts: pipes and boxes")
def _():
    img = grain(solid((82, 82, 84)), 4401, 0.12)
    r = rng(4403)
    for _i in range(16):
        x0 = int(r.random() * 54)
        y0 = int(r.random() * 54)
        w = int(5 + r.random() * 18)
        h = int(3 + r.random() * 9)
        rect(img, x0, y0, min(TILE, x0 + w), min(TILE, y0 + h), factor=0.7 + 0.8 * r.random())
        bevel(img, x0, y0, min(TILE, x0 + w), min(TILE, y0 + h))
    stain(img, 4405, 0.4, 5, (0.6, 0.52, 0.44))
    return img


@tile("canopy", "dark glass of a cockpit in its frame")
def _():
    img = solid((26, 34, 40))
    g = np.linspace(1.8, 0.6, TILE)[:, None]
    shade(img, np.repeat(g, TILE, axis=1))
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    glint = np.abs((xx + yy * 0.7) - 40) < 5
    img[glint, :3] += 0.10
    for a in (0, TILE - 4):
        rect(img, a, 0, a + 4, TILE, rgb=(92, 90, 84))
        rect(img, 0, a, TILE, a + 4, rgb=(92, 90, 84))
    return img


@tile("wing", "a shuttle's wing: pale smooth panels")
def _():
    img = grain(solid((198, 202, 206)), 4421, 0.05)
    for y in (0, 21, 43):
        line_h(img, y, 0.70)
        line_h(img, y + 1, 1.10)
    line_v(img, 0, 0.72)
    line_v(img, 32, 0.86)
    rect(img, 10, 27, 22, 36, factor=0.86)
    rect(img, 40, 6, 54, 13, factor=0.90)
    stain(img, 4423, 0.18, 4, (0.7, 0.72, 0.74))
    return img


@tile("pontoon", "an iron float, tarred below, painted above (white, to be tinted)")
def _():
    img = _paint(_iron(4441, (228, 228, 222)), 4443, _rusty(_iron(4441, (104, 104, 102)), 4445, 0.7), 0.42)
    rect(img, 0, 40, TILE, TILE, rgb=(38, 34, 32))
    rect(img, 0, 38, TILE, 40, factor=0.6)
    grain(img, 4447, 0.10)
    return img


@tile("sail", "a wind wheel's vane: slats with cloth between")
def _():
    img = grain(solid((188, 172, 142)), 4461, 0.12)
    for y in range(0, TILE, 13):
        rect(img, 0, y, TILE, y + 4, rgb=(112, 92, 70))
        rect(img, 0, y + 4, TILE, y + 5, factor=0.6)
    rect(img, 0, 0, 5, TILE, rgb=(104, 84, 64))
    stain(img, 4463, 0.35, 4, (0.74, 0.68, 0.58))
    return img
