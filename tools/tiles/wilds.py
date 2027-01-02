"""Phase 34: tiles of the open land: grasses, dry sea growth, wreckage, way signs, the race courses' flags."""
from gen_interior_textures import *
from paintkit import *
from common import blades, patch


def _back(a, rgb):
    """The colour behind the holes, so that no light edge shows."""
    a[a[..., 3] == 0, :3] = np.array(rgb) / 255.0
    return a


# --- Growing on the shelf ------------------------------------------------------------------------


def _meadow(seed, count, colours, low, high, bend, wind=0.0, seeds=None):
    """A strip of grass as wide as the tile, blades from the lower edge, leaning with the wind."""
    ink = Ink()
    r = rng(seed)
    for k in range(count):
        x = r.random() * N
        h = low + r.random() * (high - low)
        b = (r.random() - 0.5) * 2 * bend + wind * h / high
        c = colours[int(r.integers(0, len(colours)))]
        f = 0.62 + 0.42 * k / count
        for i in range(int(h)):
            t = i / h
            q = f * (0.62 + 0.52 * t)
            ink.d.point((int(x + b * t * t) % N, N - 1 - i), fill=tuple(int(min(255, v * q)) for v in c) + (255,))
            if t < 0.45:
                ink.d.point((int(x + 1 + b * t * t) % N, N - 1 - i), fill=tuple(int(min(255, v * q * 0.9)) for v in c) + (255,))
        if seeds and r.random() < seeds[1]:
            for i in range(5):
                ink.d.point((int(x + b + i * 0.6 * (1 if b > 0 else -1)) % N, max(0, N - 1 - int(h) - i // 2)), fill=seeds[0] + (255,))
                ink.d.point((int(x + b + i * 0.6 * (1 if b > 0 else -1)) % N, max(0, N - int(h) - i // 2)), fill=tuple(int(v * 0.8) for v in seeds[0]) + (255,))
    return ink.array()


@tile("meadow", "a strip of short salt grass, grey-gold and green (alpha), tiles along u")
def _():
    a = _meadow(8801, 120, [(176, 168, 112), (150, 152, 100), (196, 184, 130), (134, 140, 98)], 14, 44, 8, 5)
    return _back(a, (116, 112, 76))


@tile("meadow_long", "a strip of long grass with seeds, laid over by the wind (alpha), tiles along u")
def _():
    a = _meadow(8802, 105, [(204, 188, 132), (184, 172, 118), (164, 158, 108), (216, 202, 154)], 26, 58, 7, 18, ((226, 208, 158), 0.5))
    return _back(a, (140, 128, 88))


@tile("heather", "a strip of low heath: dark twigs, dusky violet and rust bells (alpha), tiles along u")
def _():
    ink = Ink()
    r = rng(8803)
    for k in range(64):
        x, h = r.random() * N, 14 + r.random() * 26
        b = (r.random() - 0.5) * 18
        for i in range(int(h)):
            t = i / h
            q = 0.6 + 0.5 * t
            ink.d.point((int(x + b * t) % N, N - 1 - i), fill=(int(96 * q), int(78 * q), int(64 * q), 255))
        for i in range(12):
            t = 0.4 + 0.6 * r.random()
            c = [(142, 98, 124), (164, 116, 134), (122, 82, 104), (150, 108, 88), (108, 112, 78)][int(r.integers(0, 5))]
            q = 0.7 + 0.4 * t
            xx, yy = int(x + b * t + r.integers(-3, 4)) % N, int(N - 1 - h * t + r.integers(-2, 3))
            ink.rect(xx, yy, min(N - 1, xx + 1), yy + 1, tuple(int(min(255, v * q)) for v in c) + (255,))
    return _back(ink.array(), (92, 70, 74))


@tile("bloom", "a strip of small meadow flowers among grass: white, yellow, pale blue (alpha), tiles along u")
def _():
    a = _meadow(8804, 80, [(138, 148, 100), (156, 160, 110), (120, 134, 94)], 12, 34, 7, 3)
    ink = Ink()
    r = rng(8805)
    for k in range(26):
        x, y = int(r.integers(1, N - 3)), int(r.integers(20, 50))
        ink.line([(x + 1, y + 2), (x + 1 + int(r.integers(-2, 3)), N - 1)], (112, 124, 84, 255))
        c, m = [((242, 238, 222), (222, 176, 74)), ((236, 204, 96), (178, 126, 50)), ((176, 192, 220), (240, 234, 212)), ((240, 226, 216), (198, 120, 110))][int(r.integers(0, 4))]
        ink.rect(x, y, x + 2, y + 2, c + (255,)).rect(x + 1, y + 1, x + 1, y + 1, m + (255,))
        if r.random() < 0.5:
            ink.rect(x + 1, y - 1, x + 1, y - 1, c + (255,)).rect(x - 1, y + 1, x - 1, y + 1, c + (255,))
    paste(a, ink.array(), 0, 0)
    return _back(a, (116, 122, 84))


@tile("violet", "a strip of dense flowers that grow only on bones: deep violet, paler to the tips (alpha), tiles along u")
def _():
    a = _meadow(8806, 70, [(84, 98, 92), (102, 114, 98), (72, 86, 84)], 12, 32, 6)
    ink = Ink()
    r = rng(8807)
    for k in range(46):
        x, y, h = int(r.integers(1, N - 3)), int(r.integers(6, 38)), int(r.integers(8, 17))
        ink.line([(x + 1, y + h), (x + 1, N - 1)], (88, 100, 90, 255))
        for i in range(h):
            t = i / h
            c = tuple(int(p * (1 - t) + q * t) for p, q in zip((214, 188, 236), (112, 66, 158)))
            w = 0 if i < 2 else 1 if i % 3 else 2
            ink.rect(x + 1 - w, y + i, x + 1 + w, y + i, tuple(int(v * (0.82 + 0.18 * (i % 3))) for v in c) + (255,))
    paste(a, ink.array(), 0, 0)
    return _back(a, (90, 68, 116))


@tile("reeds", "dead reeds with split heads (alpha), pale straw")
def _():
    ink = Ink()
    r = rng(8808)
    for k in range(26):
        x, h, b = 4 + r.random() * 56, 34 + r.random() * 26, (r.random() - 0.35) * 12
        f = 0.68 + 0.36 * k / 26
        for i in range(int(h)):
            t = i / h
            c = tuple(int(v * f * (0.7 + 0.4 * t)) for v in (206, 188, 144))
            ink.rect(int(x + b * t * t), N - 1 - i, int(x + b * t * t) + (1 if t < 0.55 else 0), N - 1 - i, c + (255,))
        if k % 2:
            xx, yy = int(x + b), N - int(h)
            ink.rect(xx - 1, yy - 3, xx + 1, yy + 5, (int(150 * f), int(112 * f), int(78 * f), 255))
        else:
            ink.line([(x + b * 0.3, N - 1 - h * 0.5), (x + b * 0.3 + 8, N - 1 - h * 0.72)], (int(190 * f), int(172 * f), int(124 * f), 255))
    return _back(ink.array(), (146, 130, 98))


@tile("thorn", "a grey thorn bush without leaves, a few red berries (alpha)")
def _():
    ink = Ink()
    r = rng(8809)

    def twig(x, y, a, l, d):
        x1, y1 = x + math.cos(a) * l, y - math.sin(a) * l
        q = 0.66 + 0.1 * d
        ink.line([(x, y), (x1, y1)], (int(150 * q), int(146 * q), int(138 * q), 255), 2 if d < 2 else 1)
        for s in (0.4, 0.75):
            tx, ty = x + (x1 - x) * s, y + (y1 - y) * s
            ink.line([(tx, ty), (tx + 2 * math.cos(a + 1.4), ty - 2 * math.sin(a + 1.4))], (int(176 * q), int(170 * q), int(158 * q), 255))
        if d < 4:
            for _ in range(3 if d == 1 else 2):
                twig(x1, y1, a + (r.random() - 0.5) * 2.1, l * (0.6 + r.random() * 0.25), d + 1)
        elif r.random() < 0.16:
            ink.rect(x1, y1, x1 + 1, y1 + 1, (174, 66, 50, 255))
    for a in (0.7, 1.2, 1.6, 2.1, 2.6):
        twig(32, 62, a, 17, 0)
    return _back(ink.array(), (104, 100, 94))


# --- Wood, salt, rock ------------------------------------------------------------------------------


@tile("bleached", "wood that lay in the sun for ninety years: silver-white, twisted grain along u, deep cracks")
def _():
    img = board((196, 190, 176), 8811, 0.17, 1)
    w = np.sin((YY + 5 * np.sin(XX * 0.12) + 9 * soft(8812, 3)) * 0.55)
    mul(img, 1.0 + 0.1 * w)
    r = rng(8813)
    for _ in range(9):
        x, y, l = int(r.integers(0, N)), r.random() * N, int(r.integers(12, 34))
        for i in range(l):
            yy = int(y + 2.4 * math.sin((x + i) * 0.12)) % N
            img[yy, (x + i) % N, :3] *= 0.45
            img[(yy + 1) % N, (x + i) % N, :3] *= 1.12
    return img


@tile("salted", "a branch grown over with salt: white grains and points, wood showing below (the grain along u)")
def _():
    img = board((126, 112, 94), 8814, 0.2, 1)
    f = soft(8815, 5, 4)
    m = f + (px(8816, 2) - 0.5) * 0.3 > 0.36
    salt = rough((232, 230, 224), 8817, 0.12, 0.16)
    img[m] = salt[m]
    low = np.roll(m, 1, 0) & ~m
    img[low, :3] *= 0.6
    img[(px(8818) > 0.965) & m, :3] = 1.0
    return img


@tile("drift", "what the last sea left, seen from above (alpha): sticks, weed, shells, a cork, a shard of blue glass; along u")
def _():
    ink = Ink()
    r = rng(8819)
    for k in range(190):
        x, y = r.random() * N, 32 + (r.random() - 0.5) * 42 * (0.3 + r.random() * 0.7)
        ink.d.point((x, y), fill=[(92, 78, 58, 255), (70, 60, 44, 255), (122, 104, 78, 255)][k % 3])
    for k in range(34):
        x, y, a, l = r.random() * N, 32 + (r.random() - 0.5) * 24, (r.random() - 0.5) * 0.9, 5 + r.random() * 13
        c = [(104, 84, 58), (76, 66, 48), (92, 92, 56), (66, 58, 46)][int(r.integers(0, 4))]
        ink.line([(x - math.cos(a) * l / 2, y - math.sin(a) * l / 2), (x, y + r.random() * 3), (x + math.cos(a) * l / 2, y + math.sin(a) * l / 2)], c + (255,), int(r.integers(1, 3)))
    for k in range(9):
        x, y, a, l = r.random() * N, 32 + (r.random() - 0.5) * 20, (r.random() - 0.5) * 0.7, 9 + r.random() * 14
        p = [(x - math.cos(a) * l / 2, y - math.sin(a) * l / 2), (x + math.cos(a) * l / 2, y + math.sin(a) * l / 2)]
        ink.line([(p[0][0], p[0][1] + 1), (p[1][0], p[1][1] + 1)], (96, 86, 72, 255), 2).line(p, (198, 188, 166, 255), 2)
    for k in range(12):
        x, y = int(r.integers(2, N - 4)), int(r.integers(18, 46))
        c = [(236, 224, 206), (214, 172, 150), (226, 214, 180), (92, 148, 176)][int(r.integers(0, 4))]
        ink.rect(x, y, x + 2, y + 1, c + (255,)).rect(x, y + 2, x + 2, y + 2, tuple(int(v * 0.6) for v in c) + (255,))
    return _back(ink.array(), (98, 84, 64))


@tile("shells_lying", "shells, a sea star and small stones lying on the ground (alpha)")
def _():
    ink = Ink()
    r = rng(8820)
    for k in range(34):
        x, y, q = int(r.integers(2, 56)), int(r.integers(2, 56)), int(r.integers(2, 5))
        if math.hypot(x - 30, y - 30) > 29:
            continue
        c = [(238, 226, 208), (222, 184, 164), (206, 196, 172), (190, 168, 176), (150, 144, 130)][int(r.integers(0, 5))]
        ink.oval(x, y + 1, x + 2 * q, y + 1 + int(1.6 * q), tuple(int(v * 0.5) for v in c) + (255,))
        ink.oval(x, y, x + 2 * q, y + int(1.6 * q), c + (255,))
        for i in range(-1, 2):
            ink.line([(x + q, y + int(1.6 * q)), (x + q + i * q * 0.7, y + 1)], tuple(int(v * 0.72) for v in c) + (255,))
    cx, cy = 38, 24
    for i in range(5):
        a = i * 2 * math.pi / 5 + 0.3
        ink.line([(cx, cy + 1), (cx + 9 * math.cos(a), cy + 1 + 9 * math.sin(a))], (120, 58, 40, 255), 4)
        ink.line([(cx, cy), (cx + 9 * math.cos(a), cy + 9 * math.sin(a))], (206, 112, 76, 255), 3)
        ink.line([(cx, cy), (cx + 7 * math.cos(a), cy + 7 * math.sin(a))], (232, 158, 116, 255), 1)
    return _back(ink.array(), (150, 136, 116))


@tile("pebbles", "small stones lying about (alpha), tint them like the rock")
def _():
    ink = Ink()
    r = rng(8821)
    for k in range(40):
        x, y, q = r.random() * 58, r.random() * 58, 1 + r.random() * 4
        if math.hypot(x - 29, y - 29) > 30:
            continue
        v = int(r.integers(150, 214))
        ink.oval(x, y + 1, x + 2 * q, y + 1 + 1.6 * q, (int(v * 0.45), int(v * 0.44), int(v * 0.42), 255))
        ink.oval(x, y, x + 2 * q, y + 1.6 * q, (v, int(v * 0.97), int(v * 0.92), 255))
        if q > 2:
            ink.line([(x + q * 0.5, y + 1), (x + q * 1.2, y + 1)], (min(255, v + 30), min(255, v + 28), v + 16, 255))
    return _back(ink.array(), (120, 116, 108))


@tile("jelly", "a stranded jellyfish, dried to a thin violet skin with rays (alpha), from above")
def _():
    img = clear()
    d = np.hypot(XX - 31.5, YY - 31.5) + 2.2 * np.sin(np.arctan2(YY - 31.5, XX - 31.5) * 9) + 2 * soft(8822, 5)
    a = np.arctan2(YY - 31.5, XX - 31.5)
    img[..., :3] = np.array((172, 142, 178)) / 255
    blend(img, (232, 214, 226), np.clip(1 - np.abs(d - 11) / 4, 0, 1) * 0.8)
    blend(img, (112, 78, 128), np.clip(np.cos(a * 8) * 1.6 - 0.8, 0, 1) * (d > 6) * 0.8)
    blend(img, (214, 170, 188), np.clip(1 - np.hypot(np.abs(XX - 31.5) - 5, np.abs(YY - 31.5) - 5) / 3, 0, 1) * 0.9)
    mul(img, 0.88 + 0.24 * px(8823, 2))
    img[..., 3] = (d < 29) & ~((d > 24) & (px(8824, 2) < 0.35))
    blend(img, (84, 62, 92), ((d > 25.5) & (d < 29)) * 0.6)
    return img


@tile("rosette", "salt that grew in roses on the ground (alpha)")
def _():
    img = clear()
    r = rng(8825)
    for k in range(15):
        cx, cy, q = 8 + r.random() * 48, 8 + r.random() * 48, 4 + r.random() * 7
        if math.hypot(cx - 32, cy - 32) > 27:
            continue
        d = np.hypot(XX - cx, YY - cy)
        a = np.arctan2(YY - cy, XX - cx) + d * 0.18
        rim = q * (0.78 + 0.22 * np.cos(a * 7))
        m = d < rim
        v = 0.74 + 0.26 * np.clip(np.cos(a * 7), 0, 1) * (d / q) + 0.1 * (d < 1.6)
        for i, t in enumerate((236, 234, 228)):
            img[..., i] = np.where(m, np.clip(t / 255 * v * 1.08, 0, 1), img[..., i])
        img[..., 3] = np.where(m, 1, img[..., 3])
        s = (np.hypot(XX - cx, YY - cy - 1.4) < rim) & ~m & (img[..., 3] == 0)
        img[s] = (0.62, 0.58, 0.54, 1)
    return _back(img, (206, 200, 190))


@tile("prints", "tracks of animals and one barefoot child in the crust (alpha)")
def _():
    ink = Ink()
    c, l = (58, 48, 40, 255), (178, 164, 142, 255)
    for i, (x, y) in enumerate([(14, 58), (22, 47), (15, 36), (24, 25), (17, 13), (26, 3)]):
        ink.oval(x, y, x + 3, y + 5, c).line([(x, y + 6), (x + 3, y + 6)], l)
        for t in range(4):
            ink.rect(x - 1 + t + (1 if t > 1 else 0), y - 2, x - 1 + t + (1 if t > 1 else 0), y - 2, c)
    for i in range(6):
        x, y = 40 + (i % 2) * 9, 58 - i * 10
        ink.oval(x, y, x + 5, y + 4, c).line([(x, y + 5), (x + 5, y + 5)], l)
        for t in (-1, 2, 5):
            ink.line([(x + 2 + (t - 2) * 0.5, y), (x + t, y - 4)], c)
    a = ink.array()
    a[(a[..., 3] > 0) & (px(8826) < 0.16), 3] = 0
    return _back(a, (90, 78, 66))


# --- Dead sea growth ---------------------------------------------------------------------------------


@tile("fan", "a sea fan's skeleton: ribs that fork and fork again, joined here and there (alpha, tint it)")
def _():
    ink = Ink()
    r = rng(8827)

    def grow(x, y, a, l, d):
        x1, y1 = x + math.sin(a) * l, y - math.cos(a) * l
        if not (0 <= x1 < 64 and 0 <= y1 < 64):
            return
        v = 176 + d * 9 + int(r.integers(0, 14))
        ink.line([(x, y), (x1, y1)], (v, int(v * 0.98), int(v * 0.94), 255), 2 if d < 2 else 1)
        if d > 1 and r.random() < 0.5:
            s = 1 if r.random() < 0.5 else -1
            ink.line([(x1, y1), (x1 + s * 4, y1 - 1)], (int(v * 0.86), int(v * 0.84), int(v * 0.8), 255))
        if d < 11 and y1 > 1 + 9 * abs((x1 - 32) / 32) ** 2:
            out = (x1 - 32) / 40
            for s in (-1, 1) if d < 3 or r.random() < 0.3 else (0,):
                grow(x1, y1, a * 0.8 + s * (0.32 - 0.02 * d) + (out - a) * 0.16 + (r.random() - 0.5) * 0.16, l * (0.9 + r.random() * 0.08), d + 1)
    for a in (-1.0, -0.45, 0.05, 0.5, 1.05):
        grow(32, 63, a, 6.9, 0)
    return _back(ink.array(), (200, 194, 184))


@tile("maze", "brain coral: walls that wind like a maze, dark valleys (tint it)")
def _():
    f = fbm(8829, 2, 4)
    w = np.sin(f * 42)
    img = rough((232, 224, 208), 8830, 0.06, 0.08)
    mul(img, steps(0.86 + 0.17 * w, 12))
    return relief(img, w, 0.1)


@tile("pores", "coral stone full of small stars (tint it)")
def _():
    img = rough((230, 220, 204), 8831, 0.1, 0.08)
    d, _, who = cells(8832, 96)
    f = np.where(d < 1.2, 0.62, np.where(d < 2.2, 0.8 + 0.14 * ((XX + YY) % 2), np.where(d < 3.0, 1.1, 0.96)))
    return mul(img, f)


@tile("knobs", "a coral branch's skin: rows of little cups, worn tips (tint it), the branch along v")
def _():
    img = rough((234, 226, 210), 8833, 0.1, 0.08)
    x = (XX + 4 * ((YY // 6) % 2)) % 8
    y = YY % 6
    d = np.hypot(x - 3.5, (y - 2.5) * 1.2)
    f = np.where(d < 1.1, 0.5, np.where(d < 2.6, 1.1, 0.8))
    blend(img, (150, 138, 116), np.clip((soft(8834, 5) - 0.6) * 2.5, 0, 1) * 0.7)
    return mul(img, f)


@tile("lily", "a sea lily's arm like a feather (alpha, tint it), its foot at the lower edge")
def _():
    ink = Ink()
    for y in range(64):
        t = y / 63
        x = 32 + 7 * math.sin(t * 2.2)
        w = 12 * math.sin(min(1.0, t * 0.92 + 0.08) * math.pi) ** 0.7 + 1
        v = int(255 * (0.7 + 0.3 * t))
        if y % 3 == 0:
            ink.line([(x, 63 - y), (x - w, 63 - y - 5)], (v, int(v * 0.95), int(v * 0.86), 255))
            ink.line([(x, 63 - y), (x + w, 63 - y - 5)], (int(v * 0.86), int(v * 0.82), int(v * 0.74), 255))
        ink.rect(int(x), 63 - y, int(x) + 1, 63 - y, (int(v * 0.8), int(v * 0.74), int(v * 0.62), 255))
    return _back(ink.array(), (190, 178, 156))


@tile("crust", "corals and sponges flat on the rock (alpha): rose, ochre, pale teal, white")
def _():
    img = clear()
    r = rng(8835)
    for k in range(17):
        cx, cy, q = 8 + r.random() * 48, 8 + r.random() * 48, 4 + r.random() * 8
        if math.hypot(cx - 32, cy - 32) + q > 33:
            continue
        c = np.array([(196, 128, 122), (204, 164, 100), (128, 164, 154), (222, 212, 194), (158, 116, 142)][int(r.integers(0, 5))]) / 255
        d = np.hypot(XX - cx, YY - cy) + 1.6 * np.sin(np.arctan2(YY - cy, XX - cx) * 5 + k)
        m = d < q
        v = 0.8 + 0.24 * (px(8836 + k, 2) > 0.5) - 0.3 * (np.abs(d % 3.4) < 0.9) * (k % 2)
        for i in range(3):
            img[..., i] = np.where(m, np.clip(c[i] * v, 0, 1), img[..., i])
        img[..., 3] = np.where(m, 1, img[..., 3])
        low = m & (d > q - 1.2) & (YY > cy)
        img[low, :3] *= 0.6
    return _back(img, (150, 130, 112))


# --- What fell from the sky ---------------------------------------------------------------------------


@tile("vane", "a fighter's dark wing panel: a light frame, black ribbed cells, dust")
def _():
    img = rough((34, 36, 44), 8840, 0.2, 0.1)
    for x in range(0, N, 8):
        line_v(img, x, 0.55)
        line_v(img, x + 1, 1.7)
    for y in range(0, N, 16):
        line_h(img, y, 0.5)
    e = np.minimum(np.minimum(XX, 63 - XX), np.minimum(YY, 63 - YY))
    img[e < 4] = rough((134, 138, 142), 8841, 0.12, 0.08)[e < 4]
    img[e == 4, :3] *= 0.5
    return blend(img, (168, 154, 132), np.clip((soft(8842, 4) - 0.55) * 2.4, 0, 1) * 0.55)


@tile("vane_torn", "the same, torn and burnt through (alpha)")
def _():
    img = rough((40, 40, 46), 8843, 0.3, 0.14)
    for x in range(0, N, 8):
        line_v(img, x, 0.5)
        line_v(img, x + 1, 1.6)
    f = soft(8844, 4, 4) + np.clip((YY - 24) / 70, -0.2, 0.5)
    img[..., 3] = f < 0.62
    rim = (f >= 0.52) & (f < 0.62)
    img[rim, :3] = np.array((112, 96, 84)) / 255 * (0.7 + 0.5 * px(8845, 2))[rim][:, None]
    return img


@tile("wheel_window", "a fighter's round window: eight spokes, cracked dark glass (alpha outside)")
def _():
    img = rough((24, 28, 34), 8846, 0.3, 0.08)
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.arctan2(YY - 31.5, XX - 31.5)
    blend(img, (92, 110, 118), np.clip(1 - np.hypot(XX - 20, YY - 18) / 16, 0, 1) * 0.5)
    ink = Ink()
    r = rng(8847)
    for k in range(9):
        a0 = r.random() * 6.3
        ink.line([(40, 36), (40 + 34 * math.cos(a0), 36 + 34 * math.sin(a0))], (168, 178, 182, 255))
    paste(img, ink.array(), 0, 0, 0.7, True)
    spoke = (np.abs(((a / (2 * math.pi) * 8 + 0.5) % 1.0) - 0.5) * d * 2 * math.pi / 8 < 1.7) & (d > 9)
    ring = (np.abs(d - 9) < 1.8) | (d > 27)
    m = spoke | ring
    img[m] = rough((128, 132, 136), 8848, 0.1, 0.1)[m]
    img[(np.roll(m, 1, 0) & ~m), :3] *= 0.5
    img[..., 3] = d < 31.8
    return img


@tile("molten", "sand that melted to glass: black-green, bubbles, bright runs")
def _():
    img = rough((34, 52, 46), 8849, 0.35, 0.06)
    f = np.sin(fbm(8850, 4, 4) * 40 + YY * 0.1)
    blend(img, (112, 156, 130), np.clip(f - 0.72, 0, 1) * 2.4)
    blend(img, (14, 20, 22), np.clip(-f - 0.5, 0, 1) * 1.2)
    d, _, _ = cells(8851, 22)
    blend(img, (170, 200, 176), (np.abs(d - 2.2) < 0.6) * 0.5)
    img[(px(8852) > 0.985), :3] = (0.86, 0.96, 0.88)
    return img


@tile("glassy", "a crust of molten sand on the ground (alpha), broken at its rim")
def _():
    a = patch(8853, [(44, 66, 56), (30, 44, 42), (74, 104, 86), (20, 28, 30)], 0.78, 1, 4)
    a[(a[..., 3] > 0) & (px(8854) > 0.965), :3] = (0.78, 0.92, 0.82)
    return a


@tile("saltfall", "salt that runs down like water: soft bright streaks along v (alpha = thickness, see-through), tiles along v")
def _():
    img = solid((250, 248, 242))
    col = value_noise(8855, 16)[:1, :]
    s = np.repeat(col, N, 0)
    flow = soft(8856, 8, 3)
    long = np.zeros((N, N))
    for k in range(12):
        long += np.roll(flow, k * 2, 0) / 12
    a = np.clip(0.25 + 0.9 * (s - 0.28) + 0.9 * (long - 0.5), 0, 1)
    a = np.where(px(8857) > 0.94, np.minimum(1, a + 0.35), a)
    mul(img, 0.88 + 0.12 * long)
    img[..., 3] = a
    return img


# --- Signs and things by the way ------------------------------------------------------------------------

LIGHT, INK = (240, 228, 200, 255), (44, 38, 34, 255)


def _way(name):
    """A small picture on a way sign, 30 x 30, a broad brush."""
    k = Ink(30, 30)
    c = LIGHT
    if name == "lighthouse":
        k.poly([(12, 9), (18, 9), (21, 28), (9, 28)], c).rect(11, 4, 19, 8, c).poly([(10, 4), (20, 4), (15, 0)], c).poly([(8, 6), (0, 2), (0, 11)], c).poly([(22, 6), (29, 2), (29, 11)], c).rect(10, 16, 20, 18, INK)
    elif name == "town":
        k.poly([(1, 28), (1, 18), (6, 12), (11, 18), (11, 28)], c).poly([(9, 28), (9, 10), (15, 3), (21, 10), (21, 28)], c).poly([(19, 28), (19, 17), (24, 12), (29, 17), (29, 28)], c)
        k.rect(13, 12, 17, 17, INK).rect(4, 20, 6, 23, INK).rect(23, 20, 25, 23, INK)
    elif name == "wharf":
        k.rect(1, 13, 29, 16, c).rect(4, 17, 6, 28, c).rect(13, 17, 15, 28, c).rect(23, 17, 25, 28, c).poly([(5, 12), (5, 6), (10, 2), (15, 6), (15, 12)], c).rect(19, 7, 26, 12, c)
    elif name == "salt":
        k.poly([(2, 26), (10, 9), (18, 26)], c).poly([(13, 26), (21, 13), (29, 26)], c).line([(10, 9), (10, 26)], INK).line([(5, 3), (25, 3)], c, 2).oval(12, 1, 17, 6, c)
    elif name == "ribs":
        for i in range(5):
            k.arc(3 + i * 4, 3 + i, 21 + i * 4, 40, 180, 285, c, 2)
        k.rect(1, 26, 28, 28, c)
    elif name == "lift":
        k.rect(4, 2, 26, 4, c).line([(4, 4), (4, 28)], c, 2).line([(26, 4), (26, 28)], c, 2).line([(15, 4), (15, 15)], c, 1).rect(9, 15, 21, 25, c).rect(12, 18, 18, 22, INK)
    elif name == "gauge":
        k.rect(11, 1, 18, 28, c)
        for y in range(4, 27, 4):
            k.line([(11, y), (15, y)], INK)
        k.arc(-2, 18, 10, 26, 180, 360, c, 2).arc(18, 18, 30, 26, 180, 360, c, 2)
    elif name == "jetty":
        k.rect(0, 12, 22, 15, c).rect(3, 15, 5, 24, c).rect(11, 15, 13, 24, c).rect(19, 15, 21, 24, c)
        for y in (19, 24):
            k.arc(16, y, 23, y + 6, 180, 360, c, 2).arc(23, y, 30, y + 6, 180, 360, c, 2)
        k.oval(18, 2, 24, 8, c)
    elif name == "skull":
        k.oval(3, 8, 21, 22, c).poly([(20, 15), (28, 8), (28, 22)], c).oval(7, 12, 11, 16, INK).line([(4, 18), (12, 18)], INK)
        for x in (14, 17):
            k.line([(x, 10), (x, 20)], INK)
    elif name == "nowave":
        for y in (8, 17):
            k.arc(1, y, 10, y + 9, 180, 360, c, 2).arc(10, y, 19, y + 9, 180, 360, c, 2).arc(19, y, 28, y + 9, 180, 360, c, 2)
        k.line([(3, 27), (27, 3)], c, 3)
    elif name == "stop":
        k.rect(8, 13, 22, 26, c).rect(8, 5, 10, 14, c).rect(12, 2, 14, 14, c).rect(16, 3, 18, 14, c).rect(20, 6, 22, 14, c).poly([(8, 17), (3, 12), (3, 16), (8, 24)], c)
    elif name == "drop":
        k.poly([(1, 8), (13, 8), (13, 28), (10, 28), (10, 12), (1, 12)], c).oval(19, 5, 23, 9, c).line([(21, 10), (20, 18)], c, 2).line([(21, 12), (27, 9)], c).line([(20, 18), (25, 23)], c, 2).line([(20, 18), (17, 24)], c, 2)
    a = k.array()
    a[..., 3] = a[..., 3] > 0.5
    r = np.random.default_rng(sum(map(ord, name)))
    a[(a[..., 3] > 0) & (r.random((30, 30)) < 0.08), 3] = 0.0
    a[..., :3] = np.clip(a[..., :3] * (0.9 + 0.2 * r.random((30, 30)))[..., None], 0, 1)
    a[a[..., 3] == 0, :3] = (0.6, 0.55, 0.48)
    return a


def _four(names):
    img = clear()
    for i, n in enumerate(names):
        img[1 + 32 * (i // 2):31 + 32 * (i // 2), 1 + 32 * (i % 2):31 + 32 * (i % 2)] = _way(n)
    return img


@tile("ways_a", "pictures for way signs, 2 x 2 (alpha, tint): lighthouse, town, wharf on stilts, salt heaps")
def _():
    return _four(["lighthouse", "town", "wharf", "salt"])


@tile("ways_b", "2 x 2: great ribs, the lift, the tide gauge, a jetty")
def _():
    return _four(["ribs", "lift", "gauge", "jetty"])


@tile("warnings", "2 x 2: a dead fish, a wave crossed out, a hand, somebody falling off an edge")
def _():
    return _four(["skull", "nowave", "stop", "drop"])


@tile("race_flags", "the courses' flags, 2 x 2: a wave on blue, a bone on red, a moon on black, white and orange squares")
def _():
    img = clear()

    def put(i, back, draw):
        k = Ink(32, 32, back + (255,))
        draw(k)
        a = k.array()
        f = 1.0 + ((np.arange(32)[None, :] + np.arange(32)[:, None]) % 2 - 0.5) * 0.08 + 0.12 * np.sin(np.arange(32) * 0.45)[None, :]
        a[..., :3] = np.clip(a[..., :3] * f[..., None], 0, 1)
        img[32 * (i // 2):32 + 32 * (i // 2), 32 * (i % 2):32 + 32 * (i % 2)] = a

    def wave(k):
        k.arc(3, 9, 17, 25, 180, 360, LIGHT, 3).arc(15, 7, 29, 23, 0, 180, LIGHT, 3)

    def bone(k):
        k.line([(9, 23), (23, 9)], LIGHT, 4).oval(4, 20, 10, 26, LIGHT).oval(7, 23, 13, 29, LIGHT).oval(19, 3, 25, 9, LIGHT).oval(22, 6, 28, 12, LIGHT)

    def moon(k):
        k.oval(7, 5, 25, 23, (236, 214, 128, 255)).oval(12, 3, 29, 20, (38, 40, 54, 255)).rect(9, 26, 10, 27, LIGHT).rect(16, 25, 17, 26, LIGHT).rect(23, 26, 24, 27, LIGHT)

    def squares(k):
        for x in range(4):
            for y in range(4):
                if (x + y) % 2:
                    k.rect(x * 8, y * 8, x * 8 + 7, y * 8 + 7, (222, 128, 62, 255))
    put(0, (62, 104, 138), wave)
    put(1, (164, 66, 52), bone)
    put(2, (38, 40, 54), moon)
    put(3, (232, 222, 200), squares)
    return img


@tile("milestone", "faces of milestones, 2 x 2: a lamp and three strokes, five, seven, ten; rock with a border cut in")
def _():
    img = rough((168, 158, 138), 8860, 0.2, 0.16)
    for i, n in enumerate((3, 5, 7, 10)):
        k = Ink(32, 32)
        c, l = (72, 66, 56, 255), (206, 196, 172, 255)
        k.arc(3, 2, 28, 26, 180, 360, c, 1).line([(3, 14), (3, 31)], c).line([(28, 14), (28, 31)], c)
        k.oval(13, 6, 18, 12, c).line([(15, 3), (15, 5)], c).line([(9, 9), (11, 9)], c).line([(20, 9), (22, 9)], c)
        for s in range(n):
            x, y = 7 + (s % 5) * 4, 17 + (s // 5) * 7
            k.line([(x, y), (x, y + 4)], c).line([(x + 1, y), (x + 1, y + 4)], l)
        paste(img, k.array(), 32 * (i % 2), 32 * (i // 2))
    return blend(img, (150, 150, 92), np.clip((soft(8861, 5) - 0.66) * 4, 0, 1) * 0.6)


@tile("hours", "ten signs of the tide's hours cut in stone, five over five (alpha, tint)")
def _():
    ink = Ink()
    w = (255, 255, 255, 255)
    for i in range(10):
        x, y = 1 + (i % 5) * 13, 4 + (i // 5) * 27
        n = i % 5
        up = i < 5
        ink.arc(x, y + 14, x + 9, y + 22, 180, 360, w, 1) if up else ink.arc(x, y + 14, x + 9, y + 22, 0, 180, w, 1)
        for s in range(n + 1):
            ink.rect(x + s * 2, y + (6 if up else 26) - s % 2, x + s * 2, y + (12 if up else 30) - s % 2, w)
    a = ink.array()
    a[(a[..., 3] > 0) & (px(8862) < 0.1), 3] = 0
    a[..., :3] = 1.0
    return a


@tile("ferry", "the ferry's timetable: a boat, three columns of times, one line crossed out again and again, a note stuck over the last")
def _():
    img = rough((222, 208, 172), 8863, 0.12, 0.05)
    e = np.minimum(np.minimum(XX, 63 - XX), np.minimum(YY, 63 - YY))
    img[e < 2] = (0.32, 0.4, 0.42, 1)
    ink = Ink()
    d, b = (56, 48, 44, 255), (62, 96, 116, 255)
    ink.poly([(20, 12), (44, 12), (40, 17), (24, 17)], b).rect(28, 6, 36, 11, b).rect(31, 3, 32, 6, b).line([(14, 19), (50, 19)], b)
    for y in range(24, 57, 6):
        for x in (6, 25, 44):
            script(ink, x, y, 4, 3 if x < 44 else 2, y * 7 + x, d, 1)
    for y in (36, 38):
        ink.line([(5, y), (57, y - 1)], (150, 52, 40, 255))
    ink.poly([(30, 47), (60, 44), (62, 58), (32, 61)], (244, 238, 222, 255))
    script(ink, 35, 49, 4, 5, 77, (120, 50, 42, 255), 1)
    script(ink, 36, 54, 4, 4, 78, (120, 50, 42, 255), 1)
    paste(img, ink.array(), 0, 0)
    return img


@tile("note", "a handwritten note held by a magnet: a few lines, a small heart, a ring from a mug")
def _():
    img = rough((240, 234, 214), 8864, 0.06, 0.04)
    ink = Ink()
    d = (52, 58, 84, 255)
    for i, n in enumerate((8, 9, 6, 9, 4)):
        script(ink, 6 + (i == 0) * 2, 14 + i * 8, 5, n, 900 + i, d, 1)
    ink.poly([(46, 52), (50, 48), (54, 52), (50, 58)], (178, 58, 52, 255)).oval(44, 48, 50, 53, (178, 58, 52, 255)).oval(50, 48, 56, 53, (178, 58, 52, 255))
    ink.oval(28, 2, 36, 10, (166, 62, 52, 255)).oval(30, 4, 32, 6, (232, 180, 170, 255))
    paste(img, ink.array(), 0, 0)
    ring = np.abs(np.hypot(XX - 14, YY - 56) - 11)
    return blend(img, (176, 140, 92), np.clip(1.4 - ring, 0, 1) * 0.6)


@tile("tiny_town", "fronts of very small houses in a row, painted by hand: doors, lit windows, a shop with a fish (tiles along u)")
def _():
    img = solid((180, 160, 130))
    ink = Ink()
    walls = [(214, 192, 152), (122, 160, 156), (202, 140, 120), (226, 214, 188)]
    for i, w in enumerate(walls):
        x = i * 16
        ink.rect(x, 0, x + 15, 63, w + (255,)).line([(x, 0), (x, 63)], tuple(int(v * 0.6) for v in w) + (255,))
        ink.rect(x + 5, 44, x + 10, 63, [(84, 62, 48), (150, 66, 52), (62, 92, 112), (92, 108, 70)][i] + (255,)).rect(x + 9, 54, x + 9, 54, (230, 200, 120, 255))
        for y in (8, 26):
            for q in (3, 10):
                lit = (i * 3 + y + q) % 5 < 3
                ink.rect(x + q - 1, y - 1, x + q + 3, y + 7, (236, 226, 204, 255)).rect(x + q, y, x + q + 2, y + 6, (248, 206, 112, 255) if lit else (70, 84, 96, 255))
                ink.line([(x + q, y + 3), (x + q + 2, y + 3)], (236, 226, 204, 255))
    ink.rect(33, 36, 46, 41, (240, 232, 210, 255)).oval(36, 37, 42, 40, (72, 104, 124, 255)).poly([(42, 38), (45, 36), (45, 41)], (72, 104, 124, 255))
    paste(img, ink.array(), 0, 0)
    return mul(img, 0.92 + 0.16 * px(8865, 2))


@tile("kite", "a child's kite: a ray with big eyes, patched cloth (alpha outside)")
def _():
    ink = Ink()
    ink.poly([(32, 2), (62, 28), (32, 62), (2, 28)], (206, 92, 66, 255)).poly([(32, 2), (62, 28), (32, 28)], (226, 178, 92, 255)).poly([(32, 62), (2, 28), (32, 28)], (78, 126, 132, 255))
    ink.oval(18, 20, 27, 30, LIGHT).oval(37, 20, 46, 30, LIGHT).oval(21, 23, 25, 28, INK).oval(39, 23, 43, 28, INK).arc(22, 28, 42, 44, 20, 160, INK, 2)
    ink.line([(32, 2), (32, 62)], (92, 70, 52, 255)).line([(2, 28), (62, 28)], (92, 70, 52, 255))
    for y in range(8, 58, 5):
        ink.d.point((33, y), fill=LIGHT)
    return _back(shaded(ink.array(), 8866, 0.06), (150, 90, 70))


@tile("wing_marks", "painted on a pod and a freighter's nose, 2 x 2 (alpha, tint): an arrow round a hatch, a bird, numbers, three fish and one crossed out")
def _():
    ink = Ink()
    w = (255, 255, 255, 255)
    ink.arc(4, 4, 27, 27, 20, 300, w, 3).poly([(22, 20), (31, 20), (27, 28)], w)
    ink.line([(35, 14), (44, 10), (48, 17), (54, 8), (62, 7)], w, 2).line([(48, 17), (46, 25), (41, 29)], w, 2)
    script(ink, 2, 40, 14, 3, 31, w, 2)
    for i in range(4):
        x, y = 35 + (i % 2) * 14, 36 + (i // 2) * 13
        ink.oval(x, y, x + 8, y + 6, w).poly([(x + 8, y + 3), (x + 11, y), (x + 11, y + 6)], w)
    ink.line([(48, 58), (62, 47)], (0, 0, 0, 0), 2)
    a = ink.array()
    a[(a[..., 3] > 0) & (px(8867, 2) < 0.12), 3] = 0
    a[..., :3] = 1.0
    return a


@tile("dish", "a listening mirror's concrete seen close: rings from its casting, stains, a painted cross in the middle")
def _():
    img = rough((176, 170, 158), 8868, 0.16, 0.12)
    d = np.hypot(XX - 31.5, YY - 31.5)
    mul(img, 1.0 - 0.16 * (np.abs(d % 9 - 4) < 0.7))
    img = runs(img, 8869, 9, (96, 84, 70), 0.45, 40)
    m = ((np.abs(XX - 31.5) < 1.6) | (np.abs(YY - 31.5) < 1.6)) & (d < 13) & (d > 3) & (px(8870, 2) > 0.2)
    img[m, :3] = np.array((168, 70, 52)) / 255
    return img
