"""Phase 34: tiles of the stilt village (nets, sails, lanterns, bottled nights, charts of fog) and of the smugglers' cove
(glowing algae, wet stone, a net of rags, star charts, painted birds)."""
from gen_interior_textures import *
from paintkit import *


def _white(a, rgb=(255, 255, 255)):
    img = np.ones((N, N, 4))
    img[..., :3] = np.array(rgb) / 255.0
    img[..., 3] = np.clip(a, 0, 1)
    return img


# --- The stilt village -------------------------------------------------------------------------------


def _mesh(cell, thick, seed, sag=1.6):
    """How much a thread covers each pixel of a net hung by its corners (a diamond mesh, a little uneven)."""
    x = XX + 0.5 + (soft(seed, 4, 2) - 0.5) * 2 * sag
    y = YY + 0.5 + (soft(seed + 1, 4, 2) - 0.5) * 2 * sag
    a = np.abs((x + y) / cell - np.round((x + y) / cell)) * cell
    b = np.abs((x - y) / cell - np.round((x - y) / cell)) * cell
    return np.minimum(a, b) < thick


@tile("fog_comb", "a fine net that combs the fog: thin threads, drops of water in it (alpha)")
def _():
    m = _mesh(16, 1.15, 9300, 2.2)
    img = _white(np.where(m, 0.95, 0.0), (162, 176, 166))
    mul(img, 0.86 + 0.28 * soft(9302, 5))
    r = rng(9303)
    for _ in range(46):
        x, y = int(r.integers(0, 16)) * 4, int(r.integers(0, 16)) * 4
        if (x + y) % 16 == 0:
            img[y % N, x % N] = (0.97, 1.0, 1.0, 1.0)
            img[(y + 1) % N, x % N] = (0.62, 0.84, 0.86, 1.0)
    return img


@tile("fog_comb_low", "the same lower down: dark with wet, crusts of salt on the threads (alpha)")
def _():
    m = _mesh(16, 1.25, 9304, 2.6)
    img = _white(np.where(m, 0.95, 0.0), (88, 104, 100))
    crust = (soft(9306, 5) > 0.66) & (px(9307) < 0.75)
    img[crust & (_mesh(16, 2.0, 9304, 2.6))] = (0.92, 0.91, 0.86, 1.0)
    img[(soft(9308, 4) > 0.8) & (px(9309, 2) < 0.6), 3] = 0
    return img


@tile("net_big", "a coarse net of thick old rope, brown, big meshes (alpha)")
def _():
    m = _mesh(16, 1.9, 9310, 2.0)
    img = _white(np.where(m, 1.0, 0.0), (150, 122, 84))
    mul(img, 0.72 + 0.5 * px(9311) * ((XX + YY) % 3 > 0))
    k = _mesh(16, 3.4, 9310, 2.0) & ((XX % 16 < 4) | (XX % 16 > 12)) & ((YY % 16 < 4) | (YY % 16 > 12))
    img[k & (px(9312) < 0.6)] = (0.5, 0.4, 0.27, 1.0)
    return img


@tile("sail_old", "an old sail, nearly white (tint it): wide lengths sewn together, patches of other cloth, reef points, a rust stain")
def _():
    img = cloth((226, 216, 194), 9313, 0.08, 0.2, 0.14)
    for x in (0, 21, 42):
        line_v(img, x, 0.72)
        line_v(img, (x + 1) % N, 1.12)
    for x, y, w, h, c in ((8, 12, 14, 11, (206, 176, 132)), (36, 34, 17, 13, (172, 186, 176)), (22, 50, 10, 9, (196, 142, 112))):
        rect(img, x, y, x + w, y + h, rgb=c)
        mul_part = 0.9 + 0.2 * px(9314)[y:y + h, x:x + w]
        img[y:y + h, x:x + w, :3] = np.clip(img[y:y + h, x:x + w, :3] * mul_part[..., None], 0, 1)
        for i in range(x, x + w, 2):
            img[y, i, :3] *= 0.6
            img[y + h - 1, i, :3] *= 0.6
        for j in range(y, y + h, 2):
            img[j, x, :3] *= 0.6
            img[j, x + w - 1, :3] *= 0.6
    for x in range(4, N, 10):
        rect(img, x, 29, x + 1, 33, factor=0.55)
    return blend(img, (150, 96, 60), np.clip((soft(9315, 3) - 0.76) * 4, 0, 1) * 0.4)


@tile("lamp_skin", "a lantern's oiled paper with ribs, a flame behind it, nearly white (draw it full bright, tint it)")
def _():
    img = solid((250, 240, 222))
    d = np.hypot((XX - 31.5) / 34, (YY - 38) / 36)
    blend(img, (255, 255, 250), np.clip(1.0 - d * 1.4, 0, 1))
    mul(img, 1.0 - np.clip(d - 0.4, 0, 1) * 0.3)
    for y in range(3, N, 10):
        line_h(img, y, 0.76)
        line_h(img, (y + 1) % N, 0.93)
    for x in (0, 16, 32, 48):
        line_v(img, x, 0.88)
    return mul(img, 0.95 + 0.1 * soft(9316, 6))


@tile("night_mist", "a night's fog in a bottle: slow swirls of light, nearly white (draw it full bright, tint it)")
def _():
    f = soft(9317, 3, 4)
    s = 0.5 + 0.5 * np.sin((XX / 64 + f * 1.7) * math.tau + np.sin(YY / 64 * math.tau) * 1.2)
    img = solid((255, 255, 255))
    mul(img, 0.34 + 0.66 * steps(np.clip(s * 0.7 + f * 0.45, 0, 1), 12))
    r = rng(9318)
    for _ in range(12):
        img[int(r.integers(0, N)), int(r.integers(0, N)), :3] = 1.0
    return img


@tile("night_label", "2 x 2 small paper labels: a date and a line in the script, a moon, a wave, a drop")
def _():
    img = rough((224, 210, 178), 9319, 0.08, 0.08)
    for q in range(4):
        ox, oy = (q % 2) * 32, (q // 2) * 32
        ink = Ink()
        c = (74, 56, 48, 255)
        ink.rect(ox + 1, oy + 1, ox + 30, oy + 2, (150, 70, 52, 255)).rect(ox + 1, oy + 29, ox + 30, oy + 30, (150, 70, 52, 255))
        script(ink, ox + 3, oy + 5, 7, 5, 9320 + q, c)
        script(ink, ox + 3, oy + 21, 5, 7, 9330 + q, c)
        if q == 0:
            ink.oval(ox + 20, oy + 12, ox + 28, oy + 20, c).oval(ox + 22, oy + 11, ox + 30, oy + 19, (224, 210, 178, 255))
        elif q == 1:
            ink.arc(ox + 14, oy + 13, ox + 21, oy + 21, 180, 360, c, 1).arc(ox + 21, oy + 13, ox + 28, oy + 21, 180, 360, c, 1)
        elif q == 2:
            ink.poly([(ox + 24, oy + 12), (ox + 28, oy + 19), (ox + 20, oy + 19)], c)
        else:
            ink.line([(ox + 16, oy + 16), (ox + 28, oy + 16)], c, 2)
        paste(img, ink.array(), 0, 0)
    img[31:33, :, :3] *= 0.5
    img[:, 31:33, :3] *= 0.5
    return img


@tile("fog_chart", "the elder's chart: the basin in ink and washes, rings of the fog's heights, courses in red thread, notes at the edge")
def _():
    img = rough((218, 204, 170), 9340, 0.12, 0.05)
    f = soft(9341, 2, 4)
    for i, h in enumerate((0.34, 0.44, 0.54, 0.64, 0.74)):
        blend(img, (92, 146, 142), np.where(f < h, 0.13, 0.0))
        edge = np.abs(f - h) < 0.011
        img[edge, :3] = img[edge, :3] * 0.45 + np.array((36, 70, 76)) / 255 * 0.55
    ink = Ink()
    red = (176, 58, 44, 255)
    ink.line([(10, 48), (22, 40), (30, 24), (44, 20), (56, 9)], red).line([(30, 24), (40, 40), (54, 46)], red)
    for x, y in ((10, 48), (30, 24), (56, 9), (54, 46), (40, 40)):
        ink.oval(x - 2, y - 2, x + 2, y + 2, (52, 40, 40, 255))
    script(ink, 4, 3, 5, 9, 9342, (66, 50, 46, 255))
    script(ink, 34, 55, 5, 9, 9343, (66, 50, 46, 255))
    paste(img, ink.array(), 0, 0, 0.92)
    rect(img, 0, 0, N, 1, factor=0.6)
    rect(img, 0, N - 1, N, N, factor=0.6)
    return img


@tile("log_books", "forty years of log books, two rows: the same grey-green backs, a number on each, here and there a ribbon")
def _():
    img = solid((52, 40, 34))
    r = rng(9344)
    for row in range(2):
        x = 1
        while x < N - 4:
            w = int(r.integers(4, 6))
            top = row * 32 + int(r.integers(3, 6))
            c = np.array((92, 110, 100)) * r.uniform(0.78, 1.2)
            rect(img, x, top, x + w, row * 32 + 29, rgb=tuple(np.clip(c, 0, 255)))
            rect(img, x, top, x + 1, row * 32 + 29, factor=1.25)
            rect(img, x + w - 1, top, x + w, row * 32 + 29, factor=0.62)
            rect(img, x + 1, top + 5, x + w - 1, top + 9, rgb=(220, 206, 166))
            rect(img, x + 2, top + 6, x + 3, top + 8, rgb=(60, 44, 40))
            if r.random() < 0.14:
                rect(img, x + 1, row * 32 + 26, x + 3, row * 32 + 32, rgb=(178, 62, 48))
            x += w
        rect(img, 0, row * 32 + 29, N, row * 32 + 32, rgb=(120, 92, 64))
        line_h(img, row * 32 + 29, 1.3)
    return mul(img, 0.9 + 0.16 * px(9345, 2))


@tile("kid_boards", "boards children have painted: hands, a sun, a fish, spots of every colour, the grain along u")
def _():
    img = planks((158, 142, 118), 9346, 4, 0.2)
    ink = Ink()
    for x, y, c in ((8, 6, (206, 84, 62, 230)), (40, 38, (72, 138, 150, 230))):
        ink.oval(x, y + 5, x + 9, y + 12, c)
        for i in range(4):
            ink.line([(x + 1 + i * 2, y + 6), (x + i * 3, y)], c, 2)
        ink.line([(x + 8, y + 8), (x + 13, y + 5)], c, 2)
    ink.oval(44, 6, 54, 16, (230, 182, 72, 240))
    for k in range(8):
        a = k * math.tau / 8
        ink.line([(49 + 7 * math.cos(a), 11 + 7 * math.sin(a)), (49 + 10 * math.cos(a), 11 + 10 * math.sin(a))], (230, 182, 72, 240))
    ink.oval(8, 42, 22, 50, (106, 154, 96, 235)).poly([(22, 46), (28, 41), (28, 51)], (106, 154, 96, 235)).rect(11, 44, 12, 45, (30, 30, 34, 255))
    ink.line([(4, 28), (10, 24), (16, 29), (22, 24), (28, 29), (34, 24)], (82, 116, 170, 235), 2)
    a = ink.array()
    a[(px(9347) < 0.14), 3] = 0
    return paste(img, a, 0, 0)


# --- The smugglers' cove -----------------------------------------------------------------------------


@tile("algae_glow", "algae that shine, in spots and threads (alpha = brightness, draw it full bright, tint it)")
def _():
    f = soft(9350, 4, 4)
    d = np.hypot((XX - 31.5) / 31.5, (YY - 31.5) / 31.5)
    best, second, _who = cells(9351, 70)
    spots = np.clip(1.0 - best / 3.6, 0, 1) * (soft(9352, 4) > 0.36)
    a = np.clip(1.08 - d, 0, 1) ** 0.6 * np.clip(spots * 1.25 + np.clip((f - 0.52) * 2.6, 0, 1) * 0.75, 0, 1)
    img = np.ones((N, N, 4))
    img[..., :3] = (0.35 + 0.65 * np.clip(a * 1.3, 0, 1))[..., None]
    img[..., 3] = np.where(a > 0.05, 0.3 + 0.7 * a, 0)
    return img


@tile("algae_film", "a wet green film on stone, dripping at its lower edge (alpha)")
def _():
    f = soft(9353, 4, 4)
    top = np.clip((YY / N) * 2.6, 0, 1)
    drip = value_noise(9354, 12)[:1, :]
    low = np.clip((np.repeat(drip, N, 0) * 0.7 + 0.32 - YY / N) * 5, 0, 1)
    a = np.clip((f - 0.26) * 3, 0, 1) * low * top
    img = rough((72, 104, 74), 9355, 0.3, 0.2)
    img[..., 3] = np.clip(a, 0, 1) * 0.92
    return img


@tile("flowstone", "stone the water made: pale folds running down, wet, rust and green in the grooves (tint it)")
def _():
    n = value_noise(9356, 10)[:1, :]
    fold = np.repeat(n, N, 0) + 0.18 * soft(9357, 3)
    img = rough((178, 170, 152), 9358, 0.14, 0.08)
    mul(img, 0.62 + 0.62 * fold)
    blend(img, (150, 104, 66), np.clip(0.42 - fold, 0, 1) * 1.6)
    blend(img, (98, 124, 96), np.clip((soft(9359, 4, 3) - 0.68) * 3, 0, 1) * 0.6)
    for y in range(0, N, 1):
        if px(9360)[y, 0] < 0.05:
            line_h(img, y, 0.84)
    return img


@tile("rag_net", "strips of cloth, kelp and sacking knotted into a net, all the colours of the cliff (alpha)")
def _():
    m = _mesh(16, 1.1, 9361, 1.5)
    img = _white(np.where(m, 1.0, 0.0), (96, 86, 70))
    r = rng(9362)
    cs = [(150, 142, 122), (118, 112, 100), (98, 104, 84), (176, 164, 134), (128, 110, 88), (84, 88, 80), (140, 132, 96)]
    for _ in range(105):
        x, y, w, h = int(r.integers(0, N)), int(r.integers(0, N)), int(r.integers(2, 6)), int(r.integers(6, 17))
        c = np.array(cs[int(r.integers(0, len(cs)))]) / 255 * r.uniform(0.7, 1.15)
        lean = r.uniform(-0.4, 0.4)
        for i in range(h):
            for j in range(w):
                if i > h - 3 and r.random() < 0.5:
                    continue
                img[(y + i) % N, int(x + j + i * lean) % N] = (*np.clip(c * (0.82 if j == 0 else 1.0) * (1 - 0.02 * i), 0, 1), 1.0)
    return img


@tile("chart_seven", "an old star chart on hide: a spiral of small stars, seven of them ringed in red and joined by a thin line, one crossed")
def _():
    img = rough((58, 58, 78), 9363, 0.22, 0.1)
    r = rng(9364)
    blend(img, (104, 98, 128), np.clip((soft(9365, 3) - 0.5) * 1.6, 0, 1) * 0.6)
    for k in range(170):
        t = k / 170
        a = t * 11 + (k % 2) * math.pi
        rr = 3 + t * 27
        x, y = int(31.5 + rr * math.cos(a) + r.normal(0, 1.6)), int(31.5 + rr * 0.86 * math.sin(a) + r.normal(0, 1.6))
        if 0 <= x < N and 0 <= y < N:
            img[y, x, :3] = np.array((236, 226, 196)) / 255 * r.uniform(0.5, 1.0)
    pts = [(12, 14), (27, 7), (47, 13), (54, 32), (42, 50), (22, 53), (9, 36)]
    ink = Ink()
    ink.line(pts + [pts[0]], (214, 176, 104, 150))
    for i, (x, y) in enumerate(pts):
        ink.arc(x - 4, y - 4, x + 4, y + 4, 0, 360, (222, 82, 60, 255), 1).rect(x, y, x + 1, y + 1, (255, 248, 220, 255))
        if i == 4:
            ink.line([(x - 5, y + 5), (x + 6, y - 5)], (222, 82, 60, 255))
    script(ink, 25, 29, 5, 5, 9366, (214, 176, 104, 220))
    paste(img, ink.array(), 0, 0)
    for x, y in ((0, 0), (0, N - 3), (N - 3, 0), (N - 3, N - 3)):
        rect(img, x, y, x + 3, y + 3, rgb=(150, 116, 72))
    return img


@tile("sector_map", "a map of the sector in lines of light: lanes, worlds, a wheel over one of them (draw it full bright)")
def _():
    img = rough((16, 34, 44), 9367, 0.2, 0.1)
    ink = Ink()
    dim, lit, warm, red = (44, 96, 112, 255), (124, 214, 220, 255), (244, 198, 108, 255), (232, 92, 70, 255)
    for k in range(8, N, 12):
        ink.line([(k, 0), (k, N)], (24, 54, 66, 255)).line([(0, k), (N, k)], (24, 54, 66, 255))
    ink.line([(0, 44), (14, 40), (30, 26), (50, 22), (63, 8)], lit).line([(30, 26), (36, 46), (54, 56)], dim).line([(14, 40), (18, 58)], dim).line([(50, 22), (54, 40), (36, 46)], dim)
    for x, y, c in ((14, 40, lit), (30, 26, warm), (50, 22, lit), (36, 46, lit), (54, 56, dim), (18, 58, dim), (54, 40, lit)):
        ink.oval(x - 2, y - 2, x + 2, y + 2, c)
    ink.arc(43, 15, 57, 29, 0, 360, red).line([(50, 13), (50, 17)], red).line([(50, 27), (50, 31)], red).line([(41, 22), (45, 22)], red).line([(55, 22), (59, 22)], red)
    script(ink, 3, 4, 5, 6, 9368, lit)
    script(ink, 3, 11, 4, 8, 9369, dim)
    script(ink, 38, 33, 4, 5, 9370, warm)
    paste(img, ink.array(), 0, 0)
    return img


@tile("birds", "painted birds in flight (alpha), 2 x 2: red, sea green, ochre, white; the same quick hand each time")
def _():
    ink = Ink()
    cs = [(196, 74, 54, 255), (86, 158, 146, 255), (218, 166, 78, 255), (236, 232, 220, 255)]
    shapes = [[(3, 10), (10, 7), (16, 15), (22, 5), (30, 4)], [(2, 18), (9, 9), (15, 15), (23, 12), (30, 18)], [(4, 4), (12, 9), (16, 16), (24, 12), (29, 6)],
              [(2, 12), (10, 12), (16, 17), (22, 9), (31, 11)]]
    for q in range(4):
        ox, oy = (q % 2) * 32, (q // 2) * 32
        p = [(ox + x, oy + y) for x, y in shapes[q]]
        ink.line(p, cs[q], 3)
        mx, my = p[2]
        ink.line([(mx, my), (mx - 3, my + 6), (mx - 7, my + 11)], cs[q], 3).line([(mx - 3, my + 6), (mx, my + 12)], cs[q], 2).line([(mx, my), (mx + 5, my - 1), (mx + 8, my + 1)], cs[q], 2)
    a = ink.array()
    a[px(9371) < 0.07, 3] = 0
    return a


@tile("sticker", "a round sticker: a small grinning cable-chewer with goggles, a wire between its teeth, worn (alpha outside)")
def _():
    ink = Ink()
    dark = (44, 40, 48, 255)
    ink.oval(2, 2, 61, 61, (226, 176, 78, 255)).arc(4, 4, 59, 59, 0, 360, dark, 2)
    fur, belly = (150, 112, 86, 255), (222, 190, 150, 255)
    ink.poly([(12, 14), (22, 18), (18, 30)], fur).poly([(52, 14), (42, 18), (46, 30)], fur)
    ink.oval(15, 16, 49, 50, fur).oval(21, 32, 43, 50, belly)
    for x in (18, 34):
        ink.oval(x, 21, x + 12, 33, dark).oval(x + 2, 23, x + 10, 31, (124, 204, 206, 255)).rect(x + 3, 24, x + 5, 26, (255, 255, 255, 255))
    ink.line([(8, 27), (18, 27)], dark, 2).line([(46, 27), (56, 27)], dark, 2).rect(30, 25, 34, 28, dark)
    ink.oval(29, 33, 35, 37, dark)
    ink.poly([(22, 38), (42, 38), (38, 46), (26, 46)], (255, 250, 240, 255)).line([(22, 38), (42, 38)], dark)
    for x in (27, 32, 37):
        ink.line([(x, 38), (x, 45)], dark)
    ink.line([(10, 47), (20, 42), (44, 43), (55, 50)], (196, 60, 48, 255), 2)
    a = ink.array()
    a[(px(9372) < 0.05) | ((soft(9373, 4) > 0.86) & (px(9374, 2) < 0.7)), 3] = 0
    return a


@tile("rime_wall", "chalk marks of many hands on a wall: rows of strokes, small ships, a price crossed out (alpha, tint)")
def _():
    ink = Ink()
    w = (255, 255, 255, 255)
    for row, y in enumerate((5, 14)):
        x = 4
        for g in range(5 - row):
            for i in range(4):
                ink.line([(x + i * 2, y), (x + i * 2, y + 6)], w)
            ink.line([(x - 1, y + 5), (x + 8, y + 1)], w)
            x += 11
    script(ink, 5, 25, 6, 9, 9375, w)
    ink.poly([(8, 44), (28, 44), (24, 50), (12, 50)], (255, 255, 255, 140)).line([(8, 44), (28, 44), (24, 50), (12, 50), (8, 44)], w).line([(18, 44), (18, 34), (26, 42), (18, 42)], w)
    script(ink, 36, 38, 7, 5, 9376, w)
    ink.line([(34, 45), (60, 38)], w, 2)
    script(ink, 36, 50, 7, 6, 9377, w)
    a = ink.array()
    a[..., 3] *= 0.55 + 0.45 * px(9378)
    a[px(9379) < 0.12, 3] = 0
    return a
