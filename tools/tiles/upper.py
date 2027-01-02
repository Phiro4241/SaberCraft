"""Phase 34: tiles of the upper town, the House of Names, the farms on the highland and the ship cemetery."""
from gen_interior_textures import *
from paintkit import *

# --- The great hull ----------------------------------------------------------------------------


@tile("hull_tar", "a great hull below its old waterline: tarred strakes along u, barnacles, lichen")
def _():
    img = planks((78, 74, 66), 8001, 3, 0.2, 0.34, 0.12)
    blend(img, (116, 108, 90), np.clip((soft(8002, 4) - 0.52) * 2.2, 0, 1) * 0.55)
    ink = Ink()
    r = rng(8003)
    f = soft(8004, 5)
    for _ in range(170):
        x, y = int(r.integers(0, N - 3)), int(r.integers(0, N - 3))
        if f[y, x] > 0.58:
            c = int(r.integers(150, 206))
            ink.oval(x, y, x + 2, y + 2, (c, c - 6, c - 22, 255)).rect(x + 1, y + 1, x + 1, y + 1, (66, 60, 52, 255))
    paste(img, ink.array(), 0, 0)
    blend(img, (142, 140, 82), np.clip((soft(8005, 6, 4) - 0.7) * 4, 0, 1) * 0.6)
    return img


@tile("hull_paint", "strakes above the old waterline, painted, nearly white (tint it), the grain along u")
def _():
    img = planks((226, 220, 206), 8006, 3, 0.08, 0.42, 0.05)
    img = chipped(img, 8007, 0.34, planks((132, 118, 98), 8008, 3, 0.2, 0.42, 0.1), base=6)
    return runs(img, 8009, 10, (112, 82, 58), 0.4, 34)


@tile("hull_in", "the inside of a great hull: honey-brown planks, the seams dark, the grain along u")
def _():
    img = planks((150, 112, 76), 8010, 4, 0.17, 0.3, 0.12)
    return blend(img, (92, 66, 46), np.clip((soft(8011, 4) - 0.6) * 2.0, 0, 1) * 0.5)


@tile("rib", "a hewn rib or keel: dark heavy timber, adze marks, the grain along u")
def _():
    img = board((108, 80, 56), 8012, 0.2, 2)
    f = 1.0 + 0.16 * np.sin((XX + 6 * soft(8013, 4)) * 0.62) * (soft(8014, 6) > 0.4)
    mul(img, f)
    for y in (0, N - 1):
        line_h(img, y, 0.55)
    return img


@tile("gilt", "carved scrolls, once gilded: gold in the depths, grey wood on the heights; along u")
def _():
    img = rough((172, 146, 104), 8015, 0.12, 0.08)
    h = np.zeros((N, N))
    for k in range(4):
        cx, cy = 8 + k * 16, 32 + (10 if k % 2 else -10)
        d = np.hypot(XX - cx, YY - cy)
        a = np.arctan2(YY - cy, XX - cx) * (1 if k % 2 else -1)
        h = np.maximum(h, np.where(d < 15, 0.5 + 0.5 * np.cos(d * 1.25 - a), 0) * (1 - d / 22))
    h = np.maximum(h, np.exp(-((YY - 32 - 12 * np.sin((XX + 8) * np.pi / 16)) / 2.6) ** 2))
    img = relief(img, h, 0.9)
    blend(img, (214, 168, 74), np.clip((soft(8016, 6) - 0.34) * 2.4, 0, 1) * np.clip(h * 1.4, 0, 1) * 0.85)
    blend(img, (74, 62, 50), np.clip(0.42 - h, 0, 1) * 1.3)
    for y in (0, 1, N - 2, N - 1):
        line_h(img, y, 1.12 if y in (1, N - 2) else 0.6)
    return img


# --- Names --------------------------------------------------------------------------------------


def tablet(seed, w, h, wood, colour, sign):
    """A small board with a name cut into it."""
    img = board(wood, seed, 0.16, 1)[:h, :w].copy()
    ink = Ink(w, h)
    dark = tuple(int(c * 0.34) for c in wood) + (255,)
    r = rng(seed)
    y = 4
    if sign:
        cx = w // 2
        k = seed % 6
        if k == 0:
            ink.poly([(cx - 5, y + 5), (cx + 5, y + 5), (cx + 3, y + 8), (cx - 3, y + 8)], colour).line([(cx, y), (cx, y + 5)], colour)
        elif k == 1:
            ink.oval(cx - 4, y, cx + 4, y + 8, None, colour)
        elif k == 2:
            ink.line([(cx - 6, y + 6), (cx - 2, y + 2), (cx + 2, y + 6), (cx + 6, y + 2)], colour, 2)
        elif k == 3:
            ink.poly([(cx - 5, y + 4), (cx, y), (cx + 5, y + 4), (cx, y + 8)], colour)
        elif k == 4:
            ink.line([(cx, y), (cx, y + 8)], colour, 1).arc(cx - 4, y + 1, cx + 4, y + 9, 20, 160, colour)
        else:
            ink.rect(cx - 2, y + 2, cx + 2, y + 8, colour).line([(cx - 2, y), (cx + 2, y)], colour)
        y += 11
    line = 0
    while y < h - 6:
        size = 7 if line == 0 else 5
        n = int(r.integers(4, 6)) if line == 0 else int(r.integers(4, 8))
        layer = Ink(w * 2, h)
        end = script(layer, 0, 0, size, n, seed * 13 + line, (255, 255, 255, 255))
        a = np.asarray(layer.im)[:size, :min(w - 6, end), 3] > 0
        x0 = max(2, (w - a.shape[1]) // 2)
        for j, i in zip(*np.nonzero(a)):
            ink.d.point((x0 + i, y + j), fill=dark if line else colour)
            if y + j + 1 < h and x0 + i + 1 < w and not (j + 1 < a.shape[0] and i + 1 < a.shape[1] and a[j + 1, i + 1]):
                ink.d.point((x0 + i + 1, y + j + 1), fill=(255, 244, 214, 90))
        y += size + 3
        line += 1
    paste(img, ink.array(), 0, 0)
    bevel(img, 0, 0, w, h) if False else None
    img[0, :, :3] *= 1.25
    img[:, 0, :3] *= 1.15
    img[h - 1, :, :3] *= 0.5
    img[:, w - 1, :3] *= 0.6
    return np.clip(img, 0, 1)


def tablets(seed, woods, colours):
    img = clear()
    for k in range(4):
        x, y = (k & 1) * 32, (k >> 1) * 32
        img[y:y + 32, x:x + 32] = tablet(seed + k, 32, 32, woods[k % len(woods)], colours[k % len(colours)] + (255,), k % 3 != 2)
    return img


@tile("names_a", "carved name boards, 2 x 2: silver wood, white and blue paint in the cuts")
def _():
    return tablets(8020, [(168, 156, 134), (146, 134, 116), (178, 162, 134), (138, 122, 100)], [(236, 230, 214), (84, 118, 140), (178, 84, 60), (236, 230, 214)])


@tile("names_b", "carved name boards, 2 x 2: brown wood, gold and sea green")
def _():
    return tablets(8030, [(132, 98, 68), (112, 84, 62), (146, 110, 74), (124, 104, 80)], [(222, 180, 92), (150, 186, 164), (222, 180, 92), (232, 222, 198)])


@tile("names_c", "carved name boards, 2 x 2: newer ones, bright wood, black and red")
def _():
    return tablets(8040, [(196, 164, 116), (186, 172, 144), (202, 176, 130), (172, 142, 104)], [(52, 44, 40), (164, 60, 46), (52, 44, 40), (62, 92, 112)])


@tile("names_long", "four long boards of names, line under line, old")
def _():
    img = planks((142, 124, 100), 8050, 4, 0.16, 0.4, 0.14)
    ink = Ink()
    for k in range(4):
        c = [(226, 216, 190, 255), (62, 50, 40, 255), (206, 168, 92, 255), (62, 50, 40, 255)][k]
        script(ink, 3, k * 16 + 4, 8, 9, 8051 + k, c)
    return paste(img, ink.array(), 0, 0, 0.92)


@tile("plaques", "plaques of the free place, 2 x 2: empty with two chalk lines; a lamp and a name; a bell and a name; a lamp alone")
def _():
    img = clear()
    for k in range(4):
        x, y = (k & 1) * 32, (k >> 1) * 32
        b = board((206, 172, 120), 8060 + k, 0.12, 1)[:32, :32].copy()
        ink = Ink(32, 32)
        cut, gold = (70, 46, 32, 255), (236, 190, 96, 255)
        if k == 0:
            for yy in (13, 23):
                ink.line([(5, yy), (26, yy)], (250, 246, 236, 150))
        if k in (1, 3):
            t = 3 if k == 1 else 9
            ink.rect(13, t + 2, 18, t + 9, gold).line([(12, t + 1), (19, t + 1)], cut).line([(12, t + 10), (19, t + 10)], cut).line([(15, t - 1), (16, t - 1)], cut)
            ink.line([(8, t + 5), (10, t + 5)], gold).line([(21, t + 5), (23, t + 5)], gold)
        if k == 2:
            ink.poly([(12, 11), (13, 5), (18, 5), (19, 11)], gold).line([(11, 12), (20, 12)], cut).rect(15, 13, 16, 14, gold)
        if k in (1, 2):
            script(ink, 4, 18, 9, 4, 8070 + k, cut, 2)
        paste(b, ink.array(), 0, 0)
        b[0, :, :3] *= 1.2
        b[:, 0, :3] *= 1.12
        b[31, :, :3] *= 0.5
        b[:, 31, :3] *= 0.6
        img[y:y + 32, x:x + 32] = np.clip(b, 0, 1)
    return img


@tile("bow_names", "painted on the bows of the cemetery (alpha, tint), 2 x 2: names, each with a sign")
def _():
    ink = Ink()
    w = (255, 255, 255, 255)
    for k in range(4):
        x, y = (k & 1) * 32, (k >> 1) * 32
        script(ink, x + 3, y + 5, 9, 3 if k == 2 else 4, 8080 + k, w, 1)
        if k == 0:
            ink.line([(x + 4, y + 24), (x + 10, y + 20), (x + 16, y + 24), (x + 22, y + 20), (x + 28, y + 24)], w, 2)
        elif k == 1:
            ink.oval(x + 11, y + 18, x + 21, y + 28, None, w).rect(x + 15, y + 22, x + 17, y + 24, w)
        elif k == 2:
            ink.poly([(x + 8, y + 24), (x + 24, y + 24), (x + 20, y + 28), (x + 12, y + 28)], w).line([(x + 16, y + 17), (x + 16, y + 24)], w)
        else:
            script(ink, x + 5, y + 20, 6, 6, 8088, w)
    a = ink.array()
    a[(a[..., 3] > 0) & (px(8089) < 0.16), 3] = 0
    return a


# --- Light and glass ----------------------------------------------------------------------------


@tile("float_lamp", "a glass float with a flame in it, in its net (draw it full bright)")
def _():
    img = solid((236, 186, 104))
    d = np.hypot(XX - 32, (YY - 38) * 0.9) / 34
    blend(img, (255, 244, 206), np.clip(1.15 - d * 1.7, 0, 1))
    blend(img, (150, 104, 58), np.clip(d - 0.55, 0, 1) * 1.1)
    m = ((XX + YY) % 16 < 2) | ((XX - YY) % 16 < 2)
    img[m, :3] = np.array((112, 82, 50)) / 255.0
    return img


@tile("glass_green", "old bottle-green glass with bubbles (see-through things)")
def _():
    img = rough((150, 196, 180), 8100, 0.12, 0.05)
    r = rng(8101)
    for _ in range(22):
        x, y = int(r.integers(1, N - 2)), int(r.integers(1, N - 2))
        img[y, x, :3] = np.clip(img[y, x, :3] * 1.35, 0, 1)
        img[y + 1, x, :3] *= 0.8
    return img


@tile("sea_glass", "sea glass set in mortar: worn bits of green, blue, amber, milk")
def _():
    best, second, who = cells(8102, 46)
    cs = [(96, 160, 140), (124, 176, 172), (84, 128, 156), (206, 212, 200), (204, 152, 84), (142, 174, 118), (170, 92, 82), (150, 188, 184), (74, 118, 110)]
    img = np.ones((N, N, 4))
    for k in range(46):
        img[who == k, :3] = np.array(cs[k % len(cs)]) / 255.0
    f = 0.86 + 0.3 * np.clip((second - best) / 8.0, 0, 1) + (px(8103, 2) - 0.5) * 0.1
    mul(img, f)
    edge = second - best < 2.2
    img[edge, :3] = np.array((176, 160, 132)) / 255.0 * (0.8 + 0.3 * px(8104)[edge][:, None])
    return img


@tile("window_lamp", "a round window of coloured glass: a lamp over the sea, rays, waves (alpha outside)")
def _():
    img = np.ones((N, N, 4))
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.arctan2(YY - 26, XX - 31.5)
    ray = np.floor((a + np.pi) / (np.pi / 8)).astype(int)
    sky = np.array([(92, 142, 158), (120, 168, 172), (150, 188, 178), (108, 152, 170)]) / 255.0
    warm = np.array([(222, 178, 96), (236, 204, 130)]) / 255.0
    r = np.hypot(XX - 31.5, YY - 26)
    img[..., :3] = sky[(ray * 3 + (r / 9).astype(int)) % 4]
    m = r < 14
    img[m, :3] = warm[(ray % 2)][m]
    m = r < 6
    img[m, :3] = np.array((255, 238, 190)) / 255.0
    wave = YY - 44 - 3 * np.sin(XX * 0.34)
    sea = np.array([(48, 96, 110), (66, 122, 126), (40, 80, 98)]) / 255.0
    m = wave > 0
    img[m, :3] = sea[(np.clip(wave, 0, 99) / 6).astype(int) % 3][m]
    lead = np.zeros((N, N), bool)
    fr = (a + np.pi) / (np.pi / 8)
    lead |= (np.abs(fr - np.round(fr)) * r * 0.39 < 0.8) & (r > 6) & (wave < 0)
    for q in (6, 14, 23):
        lead |= (np.abs(r - q) < 0.8) & (wave < 0)
    lead |= np.abs(wave % 6) < 1
    lead &= d < 30
    img[lead & (wave > -1) | lead, :3] = np.array((44, 40, 40)) / 255.0
    mul(img, 0.92 + 0.16 * soft(8105, 8))
    ring = (d >= 28.5) & (d < 32)
    img[ring, :3] = np.array((104, 82, 58)) / 255.0
    img[d >= 32, 3] = 0
    return img


@tile("beam", "a shaft of light: brighter in its middle, soft streaks along v (see-through things)")
def _():
    img = np.ones((N, N, 4))
    img[..., :3] = np.array((255, 246, 222)) / 255.0
    s = np.repeat(value_noise(8106, 8)[:1, :], N, 0)
    img[..., 3] = np.clip(np.sin(np.pi * (XX + 0.5) / N) ** 1.4 * (0.5 + 0.6 * s), 0.0, 1)
    return img


# --- What grows ---------------------------------------------------------------------------------


def stalks(seed, count, colours, y0, y1, lean=4, head=None):
    ink = Ink()
    r = rng(seed)
    for _ in range(count):
        x = int(r.integers(0, N))
        y = int(r.integers(y0, y1))
        l = int(r.integers(-lean, lean + 1))
        c = colours[int(r.integers(0, len(colours)))]
        ink.line([(x, N), (x + l // 3, (N + y) // 2), (x + l, y)], c + (255,), 1)
        if head:
            head(ink, r, x + l, y, l)
    return ink.array()


@tile("grass_gold", "ripe salt grass, dense, with seeds (alpha), a field's row")
def _():
    def head(ink, r, x, y, l):
        c = [(222, 194, 128), (206, 172, 104), (190, 154, 92)][int(r.integers(0, 3))] + (255,)
        ink.line([(x, y), (x + l // 2, y + 6)], c, 2)
    return stalks(8110, 86, [(196, 172, 108), (176, 152, 94), (210, 188, 126), (156, 138, 90)], 3, 26, 5, head)


@tile("grass_new", "young salt grass, blue-green (alpha), a field's row")
def _():
    return stalks(8111, 90, [(130, 150, 108), (112, 136, 104), (150, 164, 118), (98, 120, 96)], 14, 40, 4)


@tile("stubble", "cut stalks (alpha), a field's row")
def _():
    return stalks(8112, 46, [(202, 180, 124), (178, 156, 104), (156, 136, 92)], 42, 54, 2)


@tile("lavender", "sea lavender in flower (alpha), a field's row")
def _():
    def head(ink, r, x, y, l):
        c = [(158, 124, 178), (184, 152, 198), (134, 102, 160), (204, 178, 208)]
        for k in range(5):
            ink.rect(x - 1 + int(r.integers(-1, 2)), y + k * 2, x + int(r.integers(0, 2)), y + k * 2 + 1, c[int(r.integers(0, 4))] + (255,))
    return stalks(8113, 60, [(118, 134, 100), (136, 150, 112), (100, 118, 92)], 8, 34, 5, head)


@tile("kale", "one thick leaf of sea kale (alpha, tint it a little): its foot at the lower edge")
def _():
    ink = Ink()
    pts, back = [], []
    for i in range(33):
        t = i / 32.0
        w = 25 * math.sin(math.pi * min(1, t * 0.94 + 0.06)) ** 0.7 * (0.5 + 0.5 * t) + 3.0 * math.sin(t * 40)
        y = 62 - t * 60
        pts.append((32 - max(2, w), y))
        back.append((32 + max(2, w), y))
    ink.poly(pts + back[::-1], (134, 158, 138, 255))
    ink.line([(32, 63), (32, 8)], (206, 212, 178, 255), 3)
    for k in range(6):
        y = 52 - k * 8
        ink.line([(32, y), (16 - k % 2 * 3, y - 11)], (180, 196, 162, 255)).line([(32, y), (48 + k % 2 * 3, y - 11)], (180, 196, 162, 255))
    a = shaded(ink.array(), 8114, 0.1)
    m = a[..., 3] > 0
    a[..., :3][m] *= (0.84 + 0.32 * soft(8115, 5))[m][:, None]
    return np.clip(a, 0, 1)


@tile("samphire", "samphire: thick jointed stems, green to red (alpha)")
def _():
    ink = Ink()
    r = rng(8116)
    for k in range(17):
        x, y = 6 + int(r.integers(0, 52)), 63
        dx = (x - 32) * 0.05
        top = int(r.integers(12, 34))
        while y > top:
            t = (63 - y) / 50.0
            c = (int(116 + 90 * t), int(138 - 62 * t), int(86 - 10 * t), 255)
            ink.oval(x - 2, y - 6, x + 2, y, c).line([(x - 1, y), (x + 1, y)], (70, 74, 54, 255))
            if r.random() < 0.3:
                ink.oval(x + 2, y - 8, x + 5, y - 4, c)
            y -= 6
            x += dx + r.random() * 1.6 - 0.8
    return shaded(ink.array(), 8117, 0.12)


@tile("tamarisk", "a feathery branch of tamarisk with rose-coloured flowers (alpha), its foot at the lower edge")
def _():
    ink = Ink()
    r = rng(8118)
    for k in range(9):
        x, y = 32.0, 63.0
        a = -math.pi / 2 + (k - 4) * 0.21 + r.random() * 0.1
        for i in range(int(r.integers(34, 56))):
            x += math.cos(a)
            y += math.sin(a)
            a += (r.random() - 0.5) * 0.12 + (0.012 if k > 4 else -0.012)
            ink.d.point((x, y), fill=(112, 86, 66, 255))
            if i > 8:
                s = 1 if i % 2 else -1
                l = int(r.integers(2, 6))
                c = [(142, 158, 126), (122, 142, 114), (160, 170, 138)][int(r.integers(0, 3))] if r.random() < 0.62 or i < 18 else [(206, 148, 156), (222, 176, 176), (188, 124, 140)][int(r.integers(0, 3))]
                ink.line([(x, y), (x + s * l * 0.8, y - l * 0.8)], c + (255,))
    return ink.array()


@tile("leaves", "a wind-bent tree's foliage: a flat cloud of small silver-green leaves (alpha)")
def _():
    ink = Ink()
    r = rng(8119)
    for k in range(8):
        x0, x1 = 32, int(r.integers(2, 62))
        y1 = int(r.integers(12, 52))
        ink.line([(x0, 34), ((x0 + x1) // 2, (34 + y1) // 2 + int(r.integers(-4, 5))), (x1, y1)], (92, 78, 62, 255))
    cs = [(134, 146, 112), (112, 128, 100), (156, 162, 124), (92, 108, 88), (174, 174, 134)]
    for k in range(330):
        a, q = r.random() * 2 * math.pi, r.random() ** 0.55
        x, y = 32 + math.cos(a) * q * 31, 32 + math.sin(a) * q * 22
        c = cs[int(r.integers(0, 5))]
        ink.poly([(x - 2, y), (x, y - 1), (x + 2, y), (x, y + 1)], c + (255,))
        ink.d.point((x - 1, y + 1), fill=tuple(int(v * 0.6) for v in c) + (255,))
    return ink.array()


@tile("bark", "grey twisted bark, the grain along u")
def _():
    img = solid((138, 126, 108))
    w = YY + 2.4 * np.sin(XX * 0.098) + 5 * soft(8120, 4, 2)
    f = np.array([0.6, 0.86, 1.02, 1.14, 1.06, 0.98, 0.84, 0.7])[(w * 0.8).astype(int) % 8]
    mul(img, f * (0.9 + 0.2 * px(8121, 2)))
    return blend(img, (156, 158, 108), np.clip((soft(8122, 6) - 0.66) * 3, 0, 1) * 0.6)


@tile("kelp_dry", "kelp hung up to dry (alpha): long leathery straps, brown to olive, hanging down v")
def _():
    ink = Ink()
    r = rng(8123)
    cs = [(96, 78, 46), (118, 98, 54), (78, 72, 44), (136, 112, 62), (92, 92, 56)]
    for k in range(7):
        x = 4 + k * 9
        l = int(r.integers(44, 63))
        c = cs[int(r.integers(0, 5))]
        left, right = [], []
        for y in range(0, l + 1, 3):
            t = y / l
            w = 1.2 + 3.4 * math.sin(math.pi * min(1, t * 0.9 + 0.1)) ** 0.6 + 0.9 * math.sin(y * 0.9 + k)
            s = 2.0 * math.sin(y * 0.11 + k * 2.1)
            left.append((x + s - w, y))
            right.append((x + s + w, y))
        ink.poly(left + right[::-1], c + (255,))
        ink.line([(x + 2.0 * math.sin(y * 0.11 + k * 2.1), y) for y in range(0, l, 4)], tuple(int(v * 0.62) for v in c) + (255,))
        ink.line([(x - 1.6 + 2.0 * math.sin(y * 0.11 + k * 2.1), y) for y in range(2, l - 6, 4)], tuple(min(255, int(v * 1.35)) for v in c) + (255,))
    return shaded(ink.array(), 8124, 0.12)


@tile("straw", "hay of salt grass, pressed: stalks along u")
def _():
    img = solid((190, 166, 106))
    r = rng(8125)
    mul(img, 0.82 + 0.36 * np.repeat(r.random((N, 1)), N, 1))
    for _ in range(150):
        x, y, l = int(r.integers(0, N)), int(r.integers(0, N)), int(r.integers(6, 24))
        f = 0.62 if r.random() < 0.5 else 1.26
        for i in range(l):
            img[(y + i // 9) % N, (x + i) % N, :3] *= f
    return np.clip(img, 0, 1)


@tile("turf_fringe", "grass hanging over an edge (alpha): the edge of a turf roof, growing down v")
def _():
    ink = Ink()
    r = rng(8126)
    cs = [(168, 158, 104), (146, 142, 92), (188, 176, 122), (124, 126, 84), (118, 92, 62)]
    for _ in range(150):
        x = int(r.integers(0, N))
        y = int(r.integers(0, 12))
        l = int(r.integers(12, 46))
        d = int(r.integers(-7, 8))
        ink.line([(x, y - 6), (x + d // 2, y + l // 2), (x + d, y + l)], cs[int(r.integers(0, 5))] + (255,))
    ink.rect(0, 0, N, 5, (142, 134, 88, 255))
    return ink.array()


@tile("flowers", "a bunch of fresh flowers from the front (alpha): white, blue, yellow, long stems at the lower edge")
def _():
    ink = Ink()
    r = rng(8127)
    heads = []
    for k in range(17):
        x, y = int(r.integers(8, 56)), int(r.integers(5, 32))
        heads.append((x, y))
        ink.line([(x, y), (32 + (x - 32) * 0.25, 44), (32 + (x - 32) * 0.4, 63)], [(96, 126, 82, 255), (118, 142, 92, 255)][k % 2])
    for k, (x, y) in enumerate(heads):
        c = [(244, 240, 228), (112, 146, 196), (240, 208, 108), (244, 240, 228), (206, 138, 158)][k % 5]
        for a in range(5):
            q = a * 2 * math.pi / 5 + k
            ink.oval(x + 3 * math.cos(q) - 2, y + 3 * math.sin(q) - 2, x + 3 * math.cos(q) + 2, y + 3 * math.sin(q) + 2, c + (255,))
        ink.rect(x - 1, y - 1, x + 1, y + 1, (214, 160, 70, 255))
    return shaded(ink.array(), 8128, 0.08)


# --- Things of people ---------------------------------------------------------------------------


@tile("ribbon", "four ribbons of cloth, frayed at the lower end (alpha, tint), hanging down v")
def _():
    img = clear()
    r = rng(8130)
    for k in range(4):
        x0 = 2 + k * 16
        l = [62, 50, 58, 44][k]
        for y in range(l):
            s = int(round(1.4 * math.sin(y * 0.16 + k)))
            for x in range(11):
                if y > l - 7 and r.random() < (y - l + 7) / 7.0:
                    continue
                f = 0.78 + 0.34 * abs(math.sin(y * 0.1 + k * 1.3 + x * 0.12)) + (r.random() - 0.5) * 0.08
                img[y, min(N - 1, x0 + x + s)] = (0.92 * f, 0.9 * f, 0.86 * f, 1)
    return np.clip(img, 0, 1)


@tile("slate", "a school's slate: chalk script, a fish, a small sum, a sun; wiped corners")
def _():
    img = rough((52, 66, 62), 8131, 0.14, 0.06)
    blend(img, (128, 140, 134), np.clip((soft(8132, 4) - 0.6) * 2, 0, 1) * 0.35)
    ink = Ink()
    w, y, b = (232, 232, 222, 255), (230, 206, 128, 255), (150, 190, 206, 255)
    script(ink, 4, 4, 9, 7, 8133, w)
    script(ink, 4, 17, 6, 6, 8134, w)
    ink.oval(8, 34, 26, 44, None, b).poly([(26, 39), (32, 34), (32, 44)], None).line([(26, 39), (32, 34), (32, 44), (26, 39)], b).rect(12, 37, 13, 38, b)
    ink.oval(48, 26, 56, 34, None, y)
    for k in range(8):
        a = k * math.pi / 4
        ink.line([(52 + 6 * math.cos(a), 30 + 6 * math.sin(a)), (52 + 9 * math.cos(a), 30 + 9 * math.sin(a))], y)
    script(ink, 38, 44, 7, 3, 8135, w)
    ink.line([(36, 53), (58, 53)], w)
    script(ink, 44, 55, 7, 2, 8136, w)
    a = ink.array()
    a[(a[..., 3] > 0) & (px(8137) < 0.2), 3] *= 0.4
    return paste(img, a, 0, 0)


@tile("chalk", "a child's chalk drawing on the ground (alpha): a ship with a lamp, waves, two people hand in hand")
def _():
    ink = Ink()
    w, b, y, r = (240, 238, 228, 230), (140, 180, 200, 230), (236, 204, 110, 230), (206, 110, 96, 230)
    ink.line([(8, 34), (14, 44), (40, 44), (48, 34), (8, 34)], w, 2).line([(28, 34), (28, 8)], w, 2).line([(28, 10), (42, 28), (28, 28)], r, 2)
    ink.oval(24, 2, 32, 9, None, y, 2)
    for k in range(3):
        ink.line([(2 + x * 6, 52 + k * 5 + (2 if x % 2 else 0)) for x in range(11)], b, 2)
    for x, h in ((52, 26), (59, 33)):
        ink.oval(x - 2, h - 5, x + 2, h - 1, None, w).line([(x, h - 1), (x, h + 8)], w).line([(x, h + 8), (x - 2, 46)], w).line([(x, h + 8), (x + 2, 46)], w)
    ink.line([(52, 30), (56, 38), (59, 36)], w)
    a = ink.array()
    a[(a[..., 3] > 0) & (px(8138) < 0.24), 3] = 0
    return a


@tile("tide_clock", "the town hall's tide clock (alpha outside): two rings of signs, the moon and the wave, three hands")
def _():
    img = np.ones((N, N, 4))
    d = np.hypot(XX - 31.5, YY - 31.5)
    img[..., :3] = np.array((58, 96, 102)) / 255.0
    img[(d < 30) & (d > 21), :3] = np.array((226, 216, 190)) / 255.0
    img[d < 12, :3] = np.array((200, 168, 98)) / 255.0
    mul(img, 0.88 + 0.22 * soft(8139, 6))
    ink = Ink()
    for k in range(12):
        a = k * math.pi / 6
        x, y = 31.5 + 25.5 * math.sin(a), 31.5 - 25.5 * math.cos(a)
        if k % 3 == 0:
            ink.poly([(x - 3, y), (x, y - 3), (x + 3, y), (x, y + 3)], (170, 70, 52, 255))
        else:
            glyph(ink.d, int(x) - 2, int(y) - 2, 6, 8140 + k, (52, 46, 44, 255))
        ink.oval(31.5 + 16.5 * math.sin(a) - 1, 31.5 - 16.5 * math.cos(a) - 1, 31.5 + 16.5 * math.sin(a) + 1, 31.5 - 16.5 * math.cos(a) + 1, (232, 206, 132, 255))
    ink.line([(31, 31), (18, 12)], (30, 28, 30, 255), 3).line([(31, 31), (47, 26)], (30, 28, 30, 255), 3).line([(31, 31), (40, 50)], (186, 62, 44, 255), 2)
    ink.oval(28, 28, 35, 35, (62, 50, 40, 255))
    paste(img, ink.array(), 0, 0)
    ring = (d >= 29.5) & (d < 32)
    img[ring, :3] = np.array((110, 82, 52)) / 255.0
    img[d >= 32, 3] = 0
    return img


@tile("old_sea", "the sea as it was: a chart of blue water, islands, lines of ships (for a globe and charts)")
def _():
    img = rough((112, 154, 166), 8141, 0.12, 0.05)
    f = fbm(8142, 4, 4)
    land = f > np.quantile(f, 0.76)
    img[land, :3] = (np.array((206, 184, 134)) / 255.0) * (0.85 + 0.3 * px(8143, 2)[land][:, None])
    edge = land & ~(np.roll(land, 1, 0) & np.roll(land, -1, 0) & np.roll(land, 1, 1) & np.roll(land, -1, 1))
    img[edge, :3] = np.array((92, 72, 54)) / 255.0
    ink = Ink()
    for y in (16, 32, 48):
        ink.line([(0, y), (63, y)], (226, 228, 214, 90))
        ink.line([(y, 0), (y, 63)], (226, 228, 214, 90))
    ink.line([(3, 58), (20, 40), (36, 44), (60, 12)], (176, 62, 48, 255))
    return paste(img, ink.array(), 0, 0)


@tile("rose_quarter", "a quarter of the tide rose inlaid in a floor: its middle at the lower right corner")
def _():
    img = rough((198, 184, 152), 8144, 0.1, 0.06)
    dx, dy = 63.5 - XX, 63.5 - YY
    d = np.hypot(dx, dy)
    a = np.arctan2(dy, dx)
    teal, dark, gold, red = (72, 116, 116), (66, 62, 60), (196, 156, 84), (150, 74, 56)

    def put(m, c):
        img[m, :3] = np.array(c) / 255.0 * (0.86 + 0.24 * soft(8145, 7))[m][:, None]

    put((d > 54) & (d < 62), teal)
    put((d > 56) & (d < 60) & ((a * 8 / (math.pi / 2)).astype(int) % 2 == 0), (214, 204, 176))
    for ang, l, w, c0, c1 in ((math.pi / 4, 50, 8, gold, dark), (0.0, 60, 11, red, dark), (math.pi / 2, 60, 11, dark, red), (math.pi / 8, 36, 5, teal, dark), (3 * math.pi / 8, 36, 5, dark, teal)):
        along = dx * math.cos(ang) + dy * math.sin(ang)
        across = -dx * math.sin(ang) + dy * math.cos(ang)
        t = along / l
        half = np.where(t < 0.25, w * t / 0.25, w * (1 - t) / 0.75)
        put((along > 0) & (t < 1) & (across >= 0) & (across < half), c0)
        put((along > 0) & (t < 1) & (across < 0) & (-across < half), c1)
    put(d < 9, gold)
    put(d < 6, (228, 214, 176))
    for q in (9, 54, 62):
        put(np.abs(d - q) < 0.8, (84, 72, 58))
    best, second, _w = cells(8146, 26)
    mul(img, np.where(second - best < 1.2, 0.8, 1.0))
    return img


@tile("star_seven", "an old sign cut in stone (alpha): a ring in seven parts, one of them filled")
def _():
    ink = Ink()
    c = (46, 42, 44, 255)
    for k in range(7):
        a0 = k * 360 / 7 - 90 + 6
        ink.arc(6, 6, 57, 57, a0, a0 + 360 / 7 - 12, c, 4)
        a = math.radians(k * 360 / 7 - 90)
        ink.line([(31.5 + 9 * math.cos(a), 31.5 + 9 * math.sin(a)), (31.5 + 20 * math.cos(a), 31.5 + 20 * math.sin(a))], c, 3)
    ink.oval(26, 26, 37, 37, c)
    a = math.radians(2 * 360 / 7 - 90 + 25)
    ink.oval(31.5 + 14 * math.cos(a) - 4, 31.5 + 14 * math.sin(a) - 4, 31.5 + 14 * math.cos(a) + 4, 31.5 + 14 * math.sin(a) + 4, (206, 170, 98, 255))
    arr = ink.array()
    arr[(arr[..., 3] > 0) & (px(8147) < 0.08), 3] = 0
    return arr


@tile("bird", "a small bird scratched into something with a knife (alpha, tint)")
def _():
    ink = Ink()
    w = (255, 255, 255, 255)
    ink.line([(4, 22), (18, 18), (32, 32), (44, 14), (60, 12)], w, 3).line([(32, 32), (26, 44), (16, 54)], w, 3).line([(26, 44), (28, 56)], w, 2).line([(32, 32), (40, 28), (46, 30)], w, 3)
    return ink.array()


@tile("crest", "the town's banner: a lamp over an upturned keel, on sea green, faded, a worked border")
def _():
    img = cloth((92, 128, 116), 8148)
    ink = Ink()
    g, w = (222, 190, 112, 255), (234, 226, 204, 255)
    ink.rect(2, 2, 61, 4, g).rect(2, 59, 61, 61, g).rect(2, 2, 4, 61, g).rect(59, 2, 61, 61, g)
    ink.poly([(10, 50), (14, 38), (24, 32), (40, 32), (50, 38), (54, 50)], w).line([(32, 32), (32, 50)], (92, 128, 116, 255), 2).line([(20, 35), (20, 50)], (92, 128, 116, 255)).line([(44, 35), (44, 50)], (92, 128, 116, 255))
    ink.rect(28, 14, 36, 26, g).line([(26, 13), (38, 13)], w, 2).line([(26, 27), (38, 27)], w, 2).line([(32, 9), (32, 12)], w)
    for x0, y0, x1, y1 in ((20, 20, 24, 20), (40, 20, 44, 20), (22, 11, 25, 14), (42, 11, 39, 14)):
        ink.line([(x0, y0), (x1, y1)], g)
    return paste(img, shaded(ink.array(), 8149, 0.08, False), 0, 0, 0.9)
