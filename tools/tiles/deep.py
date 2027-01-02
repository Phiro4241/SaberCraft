"""Phase 34: tiles of the Trench's props: the old people's stone and gold, kelp turned to stone, mist and
falling light, reliefs that tell their history, the divers' and salt miners' things."""
from gen_interior_textures import *
from paintkit import *


def _grid():
    x = (XX + 0.5) / N * 2 - 1
    y = (YY + 0.5) / N * 2 - 1
    return x, y, np.hypot(x, y)


def _white(a, shade_=None):
    """White, as thick as a says (for the see-through layers)."""
    img = np.ones((N, N, 4))
    if shade_ is not None:
        img[..., :3] = np.clip(shade_, 0, 1)[..., None]
    img[..., 3] = np.clip(a, 0, 1)
    return img


def _shine(i, low=0.17, least=0.26):
    """Light with a soft end. The game throws away what is thinner than a tenth, which would give every halo a hard rim: so it
    does not get thin at its end but dark (i: how bright; gone where it is 0). Tint it with an alpha of 100 at least."""
    i = np.clip(i, 0, 1)
    v = low + (1 - low) * i ** 0.7
    img = np.ones((N, N, 4))
    img[..., :3] = v[..., None]
    img[..., 3] = np.where(i > 0.004, least + (1 - least) * i, 0)
    return img


STONE = (124, 120, 146)

# --- The old people --------------------------------------------------------------------------------


@tile("choir", "the Choir's stone, smooth, pale violet grey")
def _():
    img = rough(STONE, 9001, 0.12, 0.05)
    f = soft(9002, 3, 4)
    line = np.abs(f - 0.5)
    img = blend(img, (92, 88, 114), np.clip(1 - line * 40, 0, 1) * 0.35)
    return blend(img, (150, 146, 168), np.clip((soft(9003, 6) - 0.7) * 3, 0, 1) * 0.5)


@tile("choir_worn", "the same, weathered: pits, runs of salt")
def _():
    img = rough((112, 108, 132), 9004, 0.2, 0.10)
    pits = np.clip((px(9005, 2) - 0.86) * 8, 0, 1) * (soft(9006, 5) > 0.45)
    mul(img, 1 - pits * 0.4)
    img = blend(img, (196, 192, 200), np.clip((soft(9007, 4, 4) - 0.68) * 3, 0, 1) * 0.6)
    return img


@tile("gold", "gold laid into stone, rubbed bright")
def _():
    img = rough((214, 176, 96), 9008, 0.16, 0.12)
    return blend(img, (120, 92, 52), np.clip((soft(9009, 7) - 0.66) * 4, 0, 1) * 0.8)


@tile("gold_light", "the same as pure light (tint it)")
def _():
    v = 0.86 + 0.14 * soft(9010, 6)
    img = np.ones((N, N, 4))
    img[..., :3] = v[..., None]
    return img


@tile("halo_line", "a shine to both sides of a line: thick in the middle across v, even along u (alpha)")
def _():
    x, y, r = _grid()
    return _shine(np.clip(1 - np.abs(y), 0, 1) ** 2.0)


@tile("halo_spot", "a round shine (alpha)")
def _():
    x, y, r = _grid()
    return _shine(np.clip(1 - r, 0, 1) ** 1.8)


@tile("mist", "a patch of thin mist (alpha), gone at its rim")
def _():
    # (It ends dark and ragged, not thin: see _shine.)
    x, y, r = _grid()
    f = soft(9012, 2, 4) * 0.6 + soft(9013, 5, 3) * 0.4
    i = np.clip(1.12 - r * 1.12, 0, 1) ** 0.8 * np.clip((f - 0.24) * 1.8, 0, 1)
    img = np.ones((N, N, 4))
    img[..., :3] = (0.20 + 0.70 * np.clip(i * 1.3, 0, 1))[..., None]
    img[..., 3] = np.where(i > 0.10, 0.36 + 0.64 * np.clip(i * 1.2, 0, 1), 0)
    return img


@tile("shaft", "falling light: dark to both sides across u, streaks along v, tiles along v")
def _():
    # (Drawn very thin, tint alpha 30 to 60: so it is as thick everywhere, its sides are dark instead.)
    x, y, r = _grid()
    s = np.repeat(soft(9015, 7, 3)[:1, :], N, 0)
    i = np.clip(1 - np.abs(x), 0, 1) ** 1.2 * (0.45 + 0.75 * s)
    img = np.ones((N, N, 4))
    img[..., :3] = (0.10 + 0.90 * np.clip(i, 0, 1) ** 0.85)[..., None]
    return img


@tile("shaft_end", "the same going dark downwards")
def _():
    x, y, r = _grid()
    s = np.repeat(soft(9015, 7, 3)[:1, :], N, 0)
    i = np.clip(1 - np.abs(x), 0, 1) ** 1.2 * (0.45 + 0.75 * s) * np.clip((1 - y) / 2, 0, 1) ** 0.8
    img = np.ones((N, N, 4))
    img[..., :3] = (0.10 + 0.90 * np.clip(i, 0, 1) ** 0.85)[..., None]
    return img


# --- What the walls tell, without a word --------------------------------------------------------------


def _carved(draw, seed):
    """A relief: draws in white on black (three heights: 1, 2, 3) and lets light fall on it."""
    big = 4
    im = Image.new("L", (N * big, N * big), 0)
    d = ImageDraw.Draw(im)
    draw(d, big)
    h = np.asarray(im.resize((N, N), Image.LANCZOS)).astype(float) / 255.0
    soft_h = h * 0.8 + np.roll(h, 1, 0) * 0.1 + np.roll(h, 1, 1) * 0.1
    img = rough((118, 114, 138), seed, 0.12, 0.07)
    dx = soft_h - np.roll(np.roll(soft_h, 1, 0), 1, 1)
    mul(img, np.clip(1.0 + dx * 2.6, 0.42, 1.9))
    mul(img, 0.80 + 0.34 * soft_h)
    # The rim of the panel, and what time took.
    e = np.minimum(np.minimum(XX, N - 1 - XX), np.minimum(YY, N - 1 - YY))
    mul(img, np.where(e < 2, 1.18, np.where(e < 3, 0.62, 1.0)))
    img = blend(img, (110, 106, 130), np.clip((soft(seed + 1, 4, 4) - 0.70) * 5, 0, 1) * 0.75)
    return blend(img, (186, 190, 196), np.clip((soft(seed + 2, 5, 4) - 0.74) * 4, 0, 1) * 0.6)


def _man(d, b, x, y, h, v=230, arms=0, bow=False):
    """Somebody: a robe, a head; arms 1: raised, 2: held out."""
    w = h * 0.34
    d.polygon([(x * b, (y - h * 0.8) * b), ((x - w / 2) * b, y * b), ((x + w / 2) * b, y * b)], fill=v)
    k = h * 0.13
    hx = x + (h * 0.16 if bow else 0)
    hy = y - h * (0.80 if bow else 0.90)
    d.ellipse(((hx - k) * b, (hy - k) * b, (hx + k) * b, (hy + k) * b), fill=v)
    if arms == 1:
        d.line([(x * b, (y - h * 0.62) * b), ((x - w * 0.8) * b, (y - h * 1.0) * b)], fill=v, width=int(b * 1.2))
        d.line([(x * b, (y - h * 0.62) * b), ((x + w * 0.8) * b, (y - h * 1.0) * b)], fill=v, width=int(b * 1.2))
    if arms == 2:
        d.line([((x - w) * b, (y - h * 0.6) * b), ((x + w) * b, (y - h * 0.6) * b)], fill=v, width=int(b * 1.2))


def _waves(d, b, y, v=170, n=5, amp=2.0, x0=3, x1=61, width=1.2):
    pts = [((x0 + (x1 - x0) * i / 80) * b, (y + amp * math.sin(i / 80 * math.pi * 2 * n)) * b) for i in range(81)]
    d.line(pts, fill=v, width=int(b * width))


def _ring(d, b, x, y, r, n, h, v=235, flat=0.36, missing=()):
    """Standing stones in a circle, seen a little from above."""
    for i in sorted(range(n), key=lambda i: math.sin(math.pi * 2 * i / n)):
        a = math.pi * 2 * i / n
        px_, py = x + math.cos(a) * r, y + math.sin(a) * r * flat
        t = h * (0.75 + 0.25 * (1 + math.sin(a)) / 2)
        if i in missing:
            d.rectangle(((px_ - 1) * b, (py - 2) * b, (px_ + 1) * b, py * b), fill=v)
        else:
            d.rectangle(((px_ - 0.9) * b, (py - t) * b, (px_ + 0.9) * b, py * b), fill=v)


@tile("relief_1", "relief: stars over a sea without a shore, a stone falls into it")
def _():
    def draw(d, b):
        for i, (x, y) in enumerate(((10, 9), (20, 15), (31, 8), (43, 14), (54, 9), (15, 23), (50, 22))):
            r = 2.2 if i != 2 else 3.6
            d.ellipse(((x - r) * b, (y - r) * b, (x + r) * b, (y + r) * b), fill=235 if i == 2 else 180)
        d.line([(31 * b, 14 * b), (31 * b, 38 * b)], fill=150, width=b)
        for k in range(4):
            r = 4 + k * 5
            d.arc(((31 - r) * b, (42 - r * 0.4) * b, (31 + r) * b, (42 + r * 0.4) * b), 0, 360, fill=230 - k * 34, width=int(b * 1.3))
        _waves(d, b, 52, 160, 5)
        _waves(d, b, 57, 130, 6)
    return _carved(draw, 9101)


@tile("relief_2", "relief: people come in boats and find the ring standing in the water")
def _():
    def draw(d, b):
        _ring(d, b, 34, 28, 17, 14, 13)
        for x, s in ((14, 1.0), (47, 0.8), (31, 1.25)):
            y = 48 if s > 1 else 43
            d.chord(((x - 8 * s) * b, (y - 4 * s) * b, (x + 8 * s) * b, (y + 5 * s) * b), 0, 180, fill=225)
            _man(d, b, x - 3 * s, y + 0.5, 9 * s, 240)
            _man(d, b, x + 3 * s, y + 0.5, 9 * s, 240, 1 if s > 1 else 0)
        _waves(d, b, 55, 150, 5)
        _waves(d, b, 59, 120, 6)
    return _carved(draw, 9104)


@tile("relief_3", "relief: they stand between the stones with open mouths, the sea rises round them like a wall")
def _():
    def draw(d, b):
        for k in range(5):
            r = 29 - k * 2.6
            d.arc(((32 - r) * b, (38 - r) * b, (32 + r) * b, (38 + r) * b), 180, 360, fill=120 + k * 16, width=int(b * 1.3))
        for i in range(7):
            x = 11 + i * 7
            d.rectangle(((x - 1.2) * b, (22 + abs(i - 3) * 2) * b, (x + 1.2) * b, 50 * b), fill=190)
        for i in range(6):
            _man(d, b, 14.5 + i * 7, 54, 13, 245, 1 if i in (2, 3) else 0)
        d.rectangle((4 * b, 54 * b, 60 * b, 57 * b), fill=170)
    return _carved(draw, 9107)


@tile("relief_4", "relief: a great singer of the deep under the town of boats, a line of song between them")
def _():
    def draw(d, b):
        for x in (12, 26, 42, 53):
            d.chord(((x - 5) * b, 9 * b, (x + 5) * b, 17 * b), 0, 180, fill=215)
            d.polygon([(x * b, 4 * b), (x * b, 12 * b), ((x + 4) * b, 11 * b)], fill=190)
        _waves(d, b, 17, 170, 6)
        d.ellipse((9 * b, 34 * b, 50 * b, 51 * b), fill=230)
        d.polygon([(46 * b, 42 * b), (61 * b, 33 * b), (57 * b, 43 * b), (61 * b, 53 * b)], fill=230)
        d.polygon([(26 * b, 48 * b), (36 * b, 60 * b), (34 * b, 47 * b)], fill=200)
        d.ellipse((15 * b, 39 * b, 18 * b, 42 * b), fill=60)
        for k in range(4):
            d.line([((10 + k * 3.2) * b, 47 * b), ((20 + k * 3.2) * b, 49 * b)], fill=140, width=b)
        for k in range(3):
            pts = [((14 + k * 10 + 2.5 * math.sin(i / 6)) * b, (20 + i * 0.6) * b) for i in range(22)]
            d.line(pts, fill=150, width=b)
    return _carved(draw, 9110)


@tile("relief_5", "relief: a child between the stones, the old ones bow to it")
def _():
    def draw(d, b):
        for r in (26, 21, 16):
            d.arc(((32 - r) * b, (30 - r) * b, (32 + r) * b, (30 + r) * b), 0, 360, fill=110 + (26 - r) * 6, width=int(b * 1.1))
        _man(d, b, 32, 46, 15, 255, 2)
        d.polygon([(24 * b, 46 * b), (40 * b, 46 * b), (43 * b, 51 * b), (21 * b, 51 * b)], fill=200)
        for x, s in ((8, 1), (16, 1)):
            _man(d, b, x, 57, 18, 225, 0, True)
        for x in (48, 56):
            _man(d, b, x + 2, 57, 18, 225)
    return _carved(draw, 9113)


@tile("relief_6", "relief: seven rings, lines run from one to the other")
def _():
    def draw(d, b):
        pts = [(32, 32)] + [(32 + 21 * math.cos(a * math.pi / 3 + 0.4), 32 + 21 * math.sin(a * math.pi / 3 + 0.4)) for a in range(6)]
        for i in range(1, 7):
            d.line([tuple(q * b for q in pts[0]), tuple(q * b for q in pts[i])], fill=130, width=b)
            d.line([tuple(q * b for q in pts[i]), tuple(q * b for q in pts[i % 6 + 1])], fill=110, width=b)
        for i, (x, y) in enumerate(pts):
            r = 7.5 if i == 0 else 5.2
            d.ellipse(((x - r) * b, (y - r) * b, (x + r) * b, (y + r) * b), fill=90)
            for k in range(12):
                a = math.pi * 2 * k / 12
                q = 0.9 if i else 1.2
                d.ellipse(((x + math.cos(a) * r - q) * b, (y + math.sin(a) * r - q) * b, (x + math.cos(a) * r + q) * b, (y + math.sin(a) * r + q) * b), fill=240)
    return _carved(draw, 9116)


@tile("relief_7", "relief: the ring stands empty, one stone is broken, a hand lies over a mouth")
def _():
    def draw(d, b):
        _ring(d, b, 32, 22, 22, 14, 13, missing=(4,))
        d.ellipse((19 * b, 32 * b, 45 * b, 62 * b), fill=205)
        d.ellipse((24 * b, 41 * b, 28 * b, 43 * b), fill=70)
        d.ellipse((36 * b, 41 * b, 40 * b, 43 * b), fill=70)
        for k in range(4):
            d.rounded_rectangle((17 * b, (48 + k * 3.1) * b, (44 - k) * b, (50.4 + k * 3.1) * b), radius=b, fill=250)
        d.polygon([(4 * b, 50 * b), (18 * b, 47 * b), (18 * b, 61 * b), (4 * b, 63 * b)], fill=240)
    return _carved(draw, 9119)


@tile("statue_face", "a face of stone, eyes shut, singing; to be laid round a head")
def _():
    img = rough((126, 122, 146), 9122, 0.1, 0.06)
    ink = Ink()
    dark = (48, 46, 62, 255)
    ink.line([(18, 28), (22, 30), (27, 29)], dark, 2).line([(37, 29), (42, 30), (46, 28)], dark, 2)
    ink.line([(32, 28), (31, 38), (34, 39)], (84, 80, 104, 255), 1)
    ink.oval(27, 43, 37, 56, (30, 28, 42, 255), (164, 160, 182, 255), 1)
    paste(img, ink.array(), 0, 0)
    return img


# --- What grew here ------------------------------------------------------------------------------------


@tile("kelp_blade", "a leaf of kelp turned to stone, along v from its root down to its tip (alpha)")
def _():
    x, y, r = _grid()
    t = (y + 1) / 2
    half = (0.30 + 0.62 * np.sin(np.clip(t * 1.15 + 0.12, 0, 1) * math.pi) ** 0.8) * np.clip((1.02 - t) * 6, 0, 1) ** 0.6
    wave = 0.10 * np.sin(t * 23) + 0.06 * np.sin(t * 41 + 1)
    d = half + wave * half - np.abs(x)
    img = rough((86, 132, 122), 9201, 0.2, 0.1)
    veins = np.abs(np.sin((np.abs(x) * 9 - t * 20)))
    mul(img, 0.82 + 0.3 * veins)
    img = blend(img, (150, 190, 160), np.clip(1 - np.abs(x) * 14, 0, 1) * 0.7)
    img = blend(img, (190, 180, 120), np.clip((t - 0.62) * 2.2, 0, 1) * 0.5)
    img[..., 3] = (d > 0).astype(float)
    img[(d > 0) & (d < 0.09), :3] *= 1.25
    return np.clip(img, 0, 1)


@tile("kelp_shine", "the light that is still in such a leaf: its midrib and its edges (alpha)")
def _():
    x, y, r = _grid()
    t = (y + 1) / 2
    half = (0.30 + 0.62 * np.sin(np.clip(t * 1.15 + 0.12, 0, 1) * math.pi) ** 0.8) * np.clip((1.02 - t) * 6, 0, 1) ** 0.6
    d = half * (1 + 0.10 * np.sin(t * 23) + 0.06 * np.sin(t * 41 + 1)) - np.abs(x)
    a = np.exp(-(np.abs(x) * 9) ** 2) * 0.9 + np.exp(-(d * 11) ** 2) * 0.55 * (d > -0.02) + 0.14 * (d > 0)
    beads = np.clip(np.sin(t * 44 + np.abs(x) * 10), 0, 1) ** 6 * np.exp(-((np.abs(x) - half * 0.5) * 12) ** 2) * 0.8 * (d > 0)
    a = (a + beads) * (0.35 + 0.65 * t) * np.clip((1.0 - np.abs(y)) * 10, 0, 1)
    # (Where it gets faint it gets dark, see _shine.)
    img = np.ones((N, N, 4))
    img[..., 3] = np.where(a > 0.10, 0.62 + 0.38 * np.clip(a, 0, 1), 0)
    gold = np.clip((t - 0.55) * 2.4, 0, 1)[..., None]
    img[..., :3] = np.array((0.45, 1.0, 0.86)) * (1 - gold) + np.array((1.0, 0.88, 0.50)) * gold
    img[..., :3] *= (0.40 + 0.60 * np.clip(a * 1.3, 0, 1))[..., None]
    return img


@tile("kelp_bark", "a stem of kelp turned to stone")
def _():
    img = rough((82, 112, 106), 9204, 0.16, 0.08)
    f = np.repeat(soft(9205, 9, 3)[:1, :], N, 0)
    mul(img, 0.72 + 0.56 * f)
    return blend(img, (128, 158, 142), np.clip((soft(9206, 4, 4) - 0.66) * 3, 0, 1) * 0.6)


@tile("polyp", "small living cups that shine (alpha), seen from above")
def _():
    ink = Ink()
    r = rng(9207)
    for k in range(34):
        a, q = r.random() * 6.283, r.random() ** 0.6 * 26
        x, y, s = 32 + math.cos(a) * q, 32 + math.sin(a) * q, 2 + r.random() * 3
        g = int(r.integers(150, 235))
        ink.oval(x - s, y - s, x + s, y + s, (60, g, int(g * 0.9), 255), (30, 96, 96, 255)).oval(x - s * 0.4, y - s * 0.4, x + s * 0.4, y + s * 0.4, (230, 255, 220, 255))
    a = ink.array()
    a[a[..., 3] == 0, :3] = (0.2, 0.6, 0.56)
    return a


@tile("deep_rock", "the rock of the deep, blue-black")
def _():
    img = rough((60, 72, 96), 9210, 0.26, 0.12, 5)
    f = soft(9211, 3, 4)
    return blend(img, (92, 112, 138), np.clip(1 - np.abs(f - 0.5) * 26, 0, 1) * 0.4)


@tile("crystal", "salt crystal, nearly white, cloudy")
def _():
    img = rough((222, 232, 236), 9212, 0.12, 0.05)
    x = np.abs(np.sin(XX * 0.21 + soft(9213, 3) * 3))
    return mul(img, 0.84 + 0.22 * x)


@tile("crab_shell", "the armour of a great crab: lime, knobs, dead barnacles")
def _():
    img = rough((150, 142, 124), 9214, 0.2, 0.1)
    h = np.zeros((N, N))
    r = rng(9215)
    for _ in range(26):
        x, y, s = r.random() * N, r.random() * N, 3 + r.random() * 5
        d = np.hypot(np.minimum(np.abs(XX - x), N - np.abs(XX - x)), np.minimum(np.abs(YY - y), N - np.abs(YY - y)))
        h = np.maximum(h, np.clip(1 - d / s, 0, 1) ** 0.6)
    relief(img, h, 1.4)
    return stain(img, 9216, 0.35)


@tile("egg", "the skin of an egg with something in it, dim gold")
def _():
    x, y, r = _grid()
    img = rough((206, 176, 122), 9217, 0.14, 0.05)
    mul(img, 0.7 + 0.5 * np.clip(1 - r, 0, 1))
    return blend(img, (112, 74, 58), np.clip(0.5 - np.hypot(x + 0.1, y * 1.3), 0, 1) * 1.2 * soft(9218, 4))


# --- Divers, salt miners, the railway -------------------------------------------------------------------


@tile("brass", "brass gone green at the edges")
def _():
    img = rough((176, 140, 74), 9301, 0.18, 0.1)
    return blend(img, (84, 132, 116), np.clip((soft(9302, 5, 4) - 0.62) * 4, 0, 1) * 0.8)


@tile("truss", "iron, riveted, rust over old red lead, the grain along u")
def _():
    img = rough((112, 62, 46), 9303, 0.24, 0.14, 5)
    for y in (6, 57):
        for x in range(4, N, 8):
            rivet(img, x, y, 1.6, 0.6)
    line_h(img, 12, 0.7)
    line_h(img, 51, 0.7)
    img = blend(img, (72, 40, 34), np.clip((soft(9304, 6, 4) - 0.6) * 4, 0, 1) * 0.7)
    return blend(img, (196, 120, 70), np.clip((soft(9305, 7, 4) - 0.72) * 4, 0, 1) * 0.6)


@tile("rail", "a rail's head, worn bright, brown sides")
def _():
    img = rough((104, 82, 70), 9306, 0.2, 0.1)
    img[20:44, :, :3] = np.clip(img[20:44, :, :3] * 0.4 + np.array((0.42, 0.43, 0.45)), 0, 1)
    return img


@tile("mirror_face", "polished black stone in which a pale light stands")
def _():
    x, y, r = _grid()
    img = rough((30, 40, 58), 9307, 0.14, 0.03)
    s = np.clip(1 - np.abs(x + y * 0.4) * 2.4, 0, 1)
    return blend(img, (180, 220, 226), s * 0.55 + np.clip(1 - np.abs(x - 0.55 + y * 0.4) * 9, 0, 1) * 0.35)


@tile("light_floor", "a floor made of light: ripples of water (alpha)")
def _():
    f = soft(9308, 3, 3)
    g = soft(9309, 4, 3)
    a = np.clip(1 - np.abs(f - g) * 7, 0, 1) ** 1.6
    x, y, r = _grid()
    edge = np.clip((np.abs(x) - 0.86) * 9, 0, 1)
    return _white(0.34 + 0.5 * a + 0.5 * edge)


@tile("cold_flame", "a cold flame: white at the root, teal at the tips (alpha)")
def _():
    a = np.zeros((N, N))
    hot = np.zeros((N, N))
    for cx, w, h in ((32, 20, 58), (17, 11, 34), (47, 12, 42), (25, 8, 48), (40, 8, 32)):
        t = np.clip((N - 1 - YY) / h, 0, 1.2)
        half = w * 0.5 * np.clip(1 - t, 0, 1) ** 0.7 * (0.8 + 0.3 * np.sin(t * 5 + cx)) + 0.01
        mid = cx + np.sin(t * 5 + cx) * 4 * t
        q = np.clip(1 - np.abs(XX - mid) / half, 0, 1) * (t < 1)
        a = np.maximum(a, np.clip(q * 2.2, 0, 1) * (1 - t * 0.35))
        hot = np.maximum(hot, np.clip(q * 1.3 - t * 0.7, 0, 1))
    img = np.ones((N, N, 4))
    img[..., 0] = 0.36 + 0.64 * hot
    img[..., 1] = 0.86 + 0.14 * hot
    img[..., 2] = 0.84 + 0.14 * hot
    img[..., 3] = np.clip(a, 0, 1)
    return img
