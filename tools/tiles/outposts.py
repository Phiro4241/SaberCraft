"""Phase 34: tiles of the outposts in the south: the old liner, the valley of bones, the tide gauge."""
from gen_interior_textures import *
from paintkit import *

INK = (52, 46, 44, 255)
CREAM = (236, 228, 208)
SEA = (84, 146, 138)


def glow(rgb, a):
    """A shining picture: colour and brightness."""
    img = solid(rgb)
    img[..., 3] = np.clip(a, 0, 1)
    return img


# --- The liner -------------------------------------------------------------------------------------


@tile("seat_cloth", "a child's seat: faded blue cloth with small boats and moons")
def _():
    img = cloth((74, 112, 134), 9301, 0.08, 0.12, 0.2)
    ink = Ink()
    for k, (x, y) in enumerate(((6, 8), (28, 4), (50, 10), (14, 26), (38, 28), (58, 30), (4, 44), (26, 48), (48, 50))):
        c = [(232, 208, 142, 255), (222, 226, 214, 255), (206, 128, 98, 255)][k % 3]
        if k % 2:
            ink.oval(x, y, x + 6, y + 6, c).oval(x + 2, y - 1, x + 8, y + 5, (74, 112, 134, 255))
        else:
            ink.poly([(x, y + 6), (x + 9, y + 6), (x + 7, y + 9), (x + 2, y + 9)], c).poly([(x + 4, y), (x + 8, y + 5), (x + 4, y + 5)], c)
    paste(img, shaded(ink.array(), 9302, 0.12, False), 0, 0, 0.75)
    paste(img, shaded(ink.array(), 9302, 0.12, False)[:, :8], 56, 0, 0.0)
    worn = soft(9303, 5) > 0.72
    img[worn, :3] = img[worn, :3] * 0.6 + np.array((190, 184, 166)) / 255.0 * 0.4
    return img


@tile("belt_web", "a strap along u: woven, stitched at its edges (upper half); below it a buckle, half and half: shut, open")
def _():
    img = clear()
    top = solid((186, 86, 58))
    f = 1.0 + (((XX + YY) // 2) % 2 - 0.5) * 0.16 + (px(9304, 2) - 0.5) * 0.14
    mul(top, f)
    top[2:4, :, :3] *= np.where((XX[2:4] // 3) % 2 == 0, 1.35, 0.85)[..., None]
    top[27:29, :, :3] *= np.where((XX[27:29] // 3) % 2 == 0, 1.35, 0.85)[..., None]
    img[:32] = top[:32]
    ink = Ink()
    ink.rect(3, 36, 28, 59, (150, 148, 140, 255)).rect(6, 39, 25, 56, (196, 194, 184, 255)).rect(12, 42, 19, 53, (176, 58, 44, 255)).rect(12, 42, 19, 43, (226, 110, 88, 255))
    ink.rect(35, 36, 60, 59, (150, 148, 140, 255)).rect(39, 40, 56, 55, (0, 0, 0, 0)).rect(39, 46, 56, 49, (206, 204, 194, 255))
    return paste(img, shaded(ink.array(), 9305, 0.08), 0, 0)


@tile("list28", "a list: lines of names, each ticked; under a line one more, by hand")
def _():
    ink = Ink()
    ink.rect(0, 0, 63, 63, (226, 218, 196, 255)).rect(0, 0, 63, 7, (92, 142, 134, 255))
    script(ink, 5, 2, 5, 12, 9306, (238, 232, 214, 255), 1)
    for k in range(14):
        for col in range(2):
            y, x = 10 + k * 3, 3 + col * 31
            ink.line([(x + 6, y + 1), (x + 12 + (k * 7 + col * 5) % 12, y + 1)], (92, 84, 78, 255))
            ink.line([(x, y + 1), (x + 1, y + 2)], (178, 72, 48, 255)).line([(x + 1, y + 2), (x + 3, y - 1)], (178, 72, 48, 255))
    ink.line([(3, 53), (60, 53)], (120, 110, 100, 255))
    script(ink, 9, 56, 5, 9, 9307, (48, 74, 120, 255), 1)
    img = grain(ink.array(), 9308, 0.05)
    return stain(img, 9309, 0.2)


@tile("log_screen", "the ship's log: lines of the script, a course that ends (alpha = brightness)")
def _():
    ink = Ink()
    c = (120, 232, 214, 255)
    for k in range(5):
        script(ink, 4, 4 + k * 7, 5, 11 - (k * 3) % 5, 9310 + k, c if k != 4 else (255, 178, 92, 255), 1)
    pts = [(4, 58), (12, 55), (20, 50), (28, 48), (36, 47), (42, 52)]
    ink.line(pts, c).line([(42, 52), (46, 60)], (255, 178, 92, 255))
    ink.line([(43, 57), (49, 63)], (255, 178, 92, 255)).line([(49, 57), (43, 63)], (255, 178, 92, 255))
    img = ink.array()
    back = glow((22, 60, 62), np.full((N, N), 0.5) * np.where(YY % 2 == 0, 1.0, 0.7))
    m = img[..., 3] > 0.1
    back[m] = img[m]
    return back


@tile("scorch", "soot round a place where something burnt in, drawn out to one side (alpha)")
def _():
    x = (XX - 27) / np.where(XX > 27, 1.35, 0.9)
    y = (YY - 32) * (1.0 + np.clip(XX - 27, 0, 40) * 0.010)
    d = np.hypot(x, y)
    n = soft(9315, 5) * 0.55 + soft(9316, 11) * 0.45
    k = np.clip(1.25 - d / (13 + n * 17), 0, 1)
    streak = np.clip(np.sin(YY * 0.9 + n * 5) * 0.5 + 0.5, 0, 1) * np.clip((XX - 34) / 14, 0, 1)
    img = solid((44, 36, 33))
    blend(img, (112, 86, 70), np.clip((0.42 - k) * 3, 0, 1) * 0.7)
    blend(img, (18, 16, 17), np.clip((k - 0.62) * 3, 0, 1))
    a = np.clip(k * 1.3 - streak * 0.25 - (1 - n) * 0.18, 0, 1)
    a[:2] = a[-2:] = 0
    a[:, :2] = a[:, -2:] = 0
    img[..., 3] = steps(np.where(px(9317, 2) * 0.25 + a > 0.22, a, 0), 7)
    return img


@tile("liner_emblem", "the ship's sign: two moons over a hull, a lamp in it (alpha)")
def _():
    ink = Ink()
    c = (72, 130, 124, 255)
    ink.poly([(6, 38), (57, 38), (48, 50), (16, 50)], c).line([(4, 55), (59, 55)], c, 2).line([(10, 60), (53, 60)], c, 2)
    ink.oval(12, 8, 29, 25, c).oval(17, 6, 34, 23, (0, 0, 0, 0)).oval(37, 5, 47, 15, c)
    ink.rect(30, 24, 33, 38, c).poly([(26, 24), (31, 17), (37, 24)], (206, 142, 72, 255))
    img = ink.array()
    img[(soft(9317, 7) > 0.74) & (px(9318, 2) > 0.2)] = 0
    return img


@tile("galley_door", "a galley locker's door: cream enamel, a sea green edge, a latch")
def _():
    img = rough(CREAM, 9319, 0.06, 0.03)
    rect(img, 0, 0, 64, 64, None, 1.0)
    for w, f in ((0, 0.55), (1, 1.12), (2, 1.05)):
        for box in ((w, w, 64 - w, w + 1), (w, 63 - w, 64 - w, 64 - w), (w, w, w + 1, 64 - w), (63 - w, w, 64 - w, 64 - w)):
            rect(img, *box, None, f)
    for y0, y1 in ((5, 8), (56, 59)):
        rect(img, 5, y0, 59, y1, SEA)
    rect(img, 50, 26, 56, 38, (120, 118, 112))
    bevel(img, 50, 26, 56, 38, 1.4, 0.6, 1)
    rect(img, 52, 30, 60, 33, (178, 176, 168))
    chipped(img, 9320, 0.16, (134, 88, 60), 0.4)
    return stain(img, 9321, 0.2)


@tile("window_salt", "a window grown over with salt from its edges (alpha)")
def _():
    e = np.minimum(np.minimum(XX, 63 - XX), np.minimum(YY, 63 - YY))
    f = soft(9322, 8, 4)
    a = np.clip((11 + f * 20 - 10 - e) / 7.0, 0, 1)
    img = rough((234, 232, 226), 9323, 0.08, 0.10)
    img[..., 3] = steps(np.clip(a * 0.95 + 0.10 + 0.05 * f, 0, 0.96), 8)
    star = clear()
    r = rng(9324)
    for _ in range(9):
        x, y = r.integers(6, 58, 2)
        for k in range(6):
            t = k * math.pi / 3 + r.random() * 0.3
            for i in range(int(r.integers(3, 7))):
                xx, yy = int(x + math.cos(t) * i), int(y + math.sin(t) * i)
                if 0 <= xx < 64 and 0 <= yy < 64:
                    img[yy, xx] = (0.95, 0.95, 0.93, 0.85)
    return img


@tile("kid_scratch", "what children drew on a wall with chalk: a row of small figures, waves, a tally (alpha)")
def _():
    ink = Ink()
    r = rng(9325)
    for k in range(7):
        x, h = 5 + k * 9, int(r.integers(9, 14))
        c = [(214, 106, 84, 255), (238, 232, 218, 255), (228, 190, 96, 255), (108, 164, 190, 255)][k % 4]
        ink.d.ellipse((x - 2, 34 - h - 5, x + 2, 34 - h - 1), outline=c)
        ink.line([(x, 34 - h), (x, 30)], c).line([(x, 30), (x - 2, 35)], c).line([(x, 30), (x + 2, 35)], c).line([(x - 4, 27 - (k % 2)), (x + 4, 27 - ((k + 1) % 2))], c)
    for y in (42, 46):
        ink.line([(k * 4, y + (k % 2) * 3) for k in range(17)], (108, 164, 190, 255))
    for k in range(17):
        x = 4 + k * 3 + (k // 5) * 2
        ink.line([(x, 53), (x + int(r.integers(-1, 2)), 60)], (238, 232, 218, 255))
        if k % 5 == 4:
            ink.line([(x - 13, 60), (x + 1, 53)], (238, 232, 218, 255))
    img = ink.array()
    img[..., 3] *= np.where(px(9326) > 0.24, 0.9, 0.0)
    return img


# --- The valley of bones -----------------------------------------------------------------------------


@tile("bone_old", "old bone, bleached, the grain along u, fine cracks")
def _():
    img = solid((238, 230, 210))
    rows = np.repeat(rng(9330).random((N, 1)), N, 1)
    f = 1.0 + (rows - 0.5) * 0.07 + (soft(9331, 4) - 0.5) * 0.16 + (px(9332, 2) - 0.5) * 0.04
    mul(img, steps(f, 30))
    blend(img, (196, 172, 128), np.clip(soft(9333, 3) - 0.55, 0, 1) * 1.1)
    r = rng(9334)
    for _ in range(9):
        x, y, l = r.integers(0, 64), r.integers(0, 64), int(r.integers(8, 30))
        for i in range(l):
            if r.random() < 0.16:
                y += int(r.integers(-1, 2))
            img[y % 64, (x + i) % 64, :3] *= 0.79
            img[(y + 1) % 64, (x + i) % 64, :3] *= 1.05
    for _ in range(26):
        x, y = r.integers(0, 64, 2)
        img[y, x, :3] *= 0.72
    return np.clip(img, 0, 1)


@tile("bone_break", "the inside of a broken bone: a rim, then sponge")
def _():
    img = solid((226, 210, 178))
    n = soft(9336, 3)
    m = soft(9337, 6)
    mul(img, steps(0.9 + n * 0.2, 24))
    r = rng(9338)
    for _ in range(150):
        x, y, s = int(r.integers(0, 64)), int(r.integers(0, 64)), int(r.integers(1, 4))
        k = 0.62 + r.random() * 0.22
        for a in range(s):
            for c in range(s):
                img[(y + a) % 64, (x + c) % 64, :3] *= k
    blend(img, (170, 136, 92), np.clip(m - 0.55, 0, 1) * 1.2)
    return np.clip(img, 0, 1)


@tile("tooth", "a tooth: ivory at its tip (top), brown at its root")
def _():
    t = YY / 63.0
    img = solid((244, 238, 220))
    blend(img, (170, 126, 78), np.clip((t - 0.55) * 2.0 + (soft(9337, 6) - 0.5) * 0.5, 0, 1))
    rows = np.repeat(rng(9338).random((1, N)), N, 0)
    mul(img, 1.0 + (rows - 0.5) * 0.14 + (px(9339, 2) - 0.5) * 0.04)
    return img


@tile("hide", "a hunter's tarp: patched hide, seams, painted figures of the hunt")
def _():
    img = rough((176, 132, 92), 9340, 0.16, 0.08)
    ink = Ink()
    seam_c = (96, 64, 44, 255)
    for pts in ([(0, 20), (24, 24), (40, 18), (63, 20)], [(24, 24), (20, 63)], [(40, 18), (46, 0)], [(22, 44), (63, 40)]):
        ink.line(pts, seam_c, 1)
        for (ax, ay), (bx, by) in zip(pts, pts[1:]):
            n = max(1, int(math.hypot(bx - ax, by - ay) / 4))
            for k in range(n):
                x, y = ax + (bx - ax) * k / n, ay + (by - ay) * k / n
                ink.line([(x - 1, y - 2), (x + 1, y + 2)], (222, 198, 156, 255))
    red, dark = (148, 52, 38, 255), (54, 40, 36, 255)
    ink.poly([(28, 32), (34, 28), (46, 28), (54, 32), (60, 30), (57, 35), (46, 36), (32, 36)], dark).poly([(28, 32), (33, 34), (27, 36)], red)
    for x in (34, 38, 47, 51):
        ink.line([(x, 35), (x - 1, 39)], dark)
    for k, x in enumerate((4, 9, 14)):
        ink.line([(x, 30), (x, 35)], red).line([(x, 35), (x - 2, 40)], red).line([(x, 35), (x + 2, 40)], red).line([(x, 32), (x + 6, 30)], red).oval(x - 1, 27, x + 1, 29, red)
    ink.oval(30, 48, 42, 60, red).oval(33, 51, 39, 57, (176, 132, 92, 255))
    for k in range(5):
        ink.line([(48 + k * 3, 48), (48 + k * 3, 56)], dark)
    return paste(img, ink.array(), 0, 0, 0.85)


@tile("cave_dots", "small living lights on rock (alpha = brightness)")
def _():
    r = rng(9341)
    a = np.zeros((N, N))
    for _ in range(34):
        x, y, s = r.integers(0, 64), r.integers(0, 64), r.random()
        for dx in range(-3, 4):
            for dy in range(-3, 4):
                d = math.hypot(dx, dy)
                v = max(0.0, 1 - d / (1.1 + s * 2.0)) * (0.5 + 0.5 * s)
                a[(y + dy) % 64, (x + dx) % 64] = max(a[(y + dy) % 64, (x + dx) % 64], v)
    img = glow((150, 255, 226), a)
    warm = soft(9342, 3) > 0.62
    img[warm, :3] = np.array((190, 226, 255)) / 255.0
    return img


@tile("caustic", "light on the bottom of still water (alpha = brightness)")
def _():
    best, second, _w = cells(9343, 22)
    e = np.clip(1.0 - (second - best) / 4.2, 0, 1) ** 1.6
    return glow((196, 255, 238), steps(e * (0.55 + 0.45 * soft(9344, 4)), 10))


@tile("notches", "marks cut into bone: rows of five, small beasts (alpha)")
def _():
    ink = Ink()
    r = rng(9345)
    c = (92, 62, 40, 255)
    for row in range(4):
        x = 3
        while x < 58:
            for k in range(5):
                if x < 61:
                    ink.line([(x, 4 + row * 15), (x + int(r.integers(-1, 2)), 12 + row * 15)], c)
                x += 2 if k < 4 else 5
            if r.random() < 0.3 and x < 50:
                ink.poly([(x, 10 + row * 15), (x + 3, 6 + row * 15), (x + 9, 7 + row * 15), (x + 11, 5 + row * 15), (x + 10, 10 + row * 15)], c)
                x += 15
    return ink.array()


# --- The tide gauge ----------------------------------------------------------------------------------


@tile("strokes", "days counted on a wall: strokes in fives, close together, in pencil and chalk (alpha)")
def _():
    ink = Ink()
    r = rng(9350)
    for row in range(6):
        x, y = 2 + int(r.integers(0, 3)), 2 + row * 10 + int(r.integers(0, 2))
        while x < 56:
            c = [(56, 50, 48, 255), (70, 62, 58, 255), (128, 52, 42, 255)][0 if r.random() < 0.7 else 1 if r.random() < 0.8 else 2]
            for k in range(4):
                ink.line([(x + k * 2, y + int(r.integers(0, 2))), (x + k * 2 + int(r.integers(-1, 2)), y + 7)], c)
            ink.line([(x - 1, y + 6), (x + 7, y + 1)], c)
            x += 11
    img = ink.array()
    img[..., 3] *= np.where(px(9351) > 0.1, 0.92, 0.3)
    return img


@tile("chess", "a board of 8 x 8 with a rim, dark and light wood")
def _():
    img = board((110, 72, 48), 9352, 0.12, 1)
    for i in range(8):
        for j in range(8):
            light = (i + j) % 2 == 0
            rect(img, 4 + i * 7, 4 + j * 7, 11 + i * 7, 11 + j * 7, (222, 198, 154) if light else (92, 60, 44))
    mul(img, 1.0 + (soft(9353, 5) - 0.5) * 0.18 + (px(9354, 2) - 0.5) * 0.05)
    for k in (3, 60):
        rect(img, 3, k, 61, k + 1, None, 0.6)
        rect(img, k, 3, k + 1, 61, None, 0.6)
    return img


@tile("reel", "a reel of tape from the front: hub, three windows, brown tape (alpha round it)")
def _():
    ink = Ink()
    ink.oval(1, 1, 62, 62, (198, 200, 194, 255), (96, 96, 94, 255)).oval(5, 5, 58, 58, (74, 50, 40, 255)).oval(9, 9, 54, 54, (88, 60, 46, 255))
    ink.oval(14, 14, 49, 49, (96, 66, 50, 255))
    img = ink.array()
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.degrees(np.arctan2(YY - 31.5, XX - 31.5)) % 120
    arm = (a < 34) & (d < 28)
    img[arm, :3] = np.array((206, 208, 200)) / 255.0
    img[d < 11, :3] = np.array((224, 224, 214)) / 255.0
    img[(d < 4)] = (0.12, 0.12, 0.13, 1)
    img[(d > 9.6) & (d < 11), :3] *= 0.7
    mul(img, 1.0 + (px(9355, 1) - 0.5) * 0.06 + 0.06 * np.sin(d * 2.1) * (d > 11))
    return img


@tile("tape_deck", "the front of a tape cabinet: vacuum wells, heads, keys, a paper label")
def _():
    img = rough((206, 204, 190), 9356, 0.05, 0.03)
    for w, f in ((0, 0.5), (1, 1.12)):
        for box in ((w, w, 64 - w, w + 1), (w, 63 - w, 64 - w, 64 - w), (w, w, w + 1, 64 - w), (63 - w, w, 64 - w, 64 - w)):
            rect(img, *box, None, f)
    for x in (8, 38):
        rect(img, x, 24, x + 18, 58, (40, 42, 44))
        inset(img, x, 24, x + 18, 58, 1.2, 0.5)
        for y in range(28, 56, 4):
            rect(img, x + 3, y, x + 5, y + 1, (120, 122, 120))
        rect(img, x + 8, 24, x + 12, 46 if x == 8 else 38, (92, 62, 48))
    rect(img, 20, 6, 44, 18, (92, 96, 96))
    bevel(img, 20, 6, 44, 18, 1.3, 0.6, 1)
    rect(img, 26, 9, 38, 15, (44, 46, 48))
    for k in range(4):
        rect(img, 6 + k * 3, 8, 8 + k * 3, 12, [(178, 66, 50), (222, 196, 120), (96, 150, 130), (226, 224, 212)][k])
    rect(img, 48, 7, 59, 13, (232, 224, 198))
    rect(img, 50, 9, 57, 10, (90, 84, 78))
    chipped(img, 9357, 0.05, (120, 116, 108))
    return img


@tile("core_lamps", "rows of small round lamps, some lit (alpha = brightness)")
def _():
    a = np.zeros((N, N))
    img = glow((255, 190, 104), a)
    r = rng(9358)
    for i in range(8):
        for j in range(8):
            on = r.random()
            v = 1.0 if on < 0.42 else 0.42 if on < 0.6 else 0.12
            c = [(255, 190, 104), (255, 214, 150), (140, 236, 206), (255, 120, 84)][0 if r.random() < 0.6 else int(r.integers(1, 4))]
            d = np.hypot(XX - (3.5 + i * 8), YY - (3.5 + j * 8))
            m = d < 3.6
            img[m, :3] = np.array(c) / 255.0
            img[m, 3] = np.maximum(img[m, 3], (np.clip(1.25 - d[m] / 3.4, 0, 1)) * v)
    return img


@tile("core_wave", "the round window of the station's computer: a tide line that breathes (alpha = brightness)")
def _():
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.where(d < 30, 0.20 + 0.12 * (YY % 2), 0.0) * np.clip((31 - d) / 5, 0, 1)
    img = glow((255, 186, 104), a)
    y = 32 + 9 * np.sin(XX / 63.0 * 4 * math.pi) * np.clip(1 - np.abs(XX - 31.5) / 34, 0, 1)
    line = np.clip(1.6 - np.abs(YY - y), 0, 1) * (d < 28)
    img[..., 3] = np.maximum(img[..., 3], line)
    ring = np.clip(1.4 - np.abs(d - 29.0), 0, 1)
    img[..., 3] = np.maximum(img[..., 3], ring * 0.8)
    img[line > 0.3, :3] = np.array((255, 226, 170)) / 255.0
    return img


@tile("tide_paper", "the gauge's paper roll: the tide goes up and down, smaller, smaller, then a flat line")
def _():
    img = rough((232, 224, 200), 9360, 0.05, 0.03)
    for k in range(0, 64, 8):
        rect(img, k, 0, k + 1, 64, None, 0.88)
        rect(img, 0, k, 64, k + 1, None, 0.88)
    pts = []
    for x in range(64):
        size = 22 * max(0.0, 1 - x / 40.0) ** 0.6 if x < 40 else 0
        pts.append((x, 24 + min(30, x * 0.75) - size * math.sin(x * 0.62)))
    ink = Ink()
    ink.line(pts, (62, 92, 140, 255), 1)
    ink.oval(38, 50, 44, 56, None, (178, 60, 44, 255))
    return paste(img, ink.array(), 0, 0)


@tile("nine_dots", "the station's sign: nine dots, three by three, blue enamel, chipped")
def _():
    img = rough((46, 84, 112), 9361, 0.06, 0.04)
    for box in ((2, 2, 62, 4), (2, 60, 62, 62), (2, 2, 4, 62), (60, 2, 62, 62)):
        rect(img, *box, (232, 226, 206))
    for i in range(3):
        for j in range(3):
            disc(img, 15 + i * 16.5, 15 + j * 16.5, 5.4, (232, 226, 206))
    chipped(img, 9362, 0.14, (112, 66, 44), 0.7)
    return runs(img, 9363, 5, strength=0.55)


@tile("mast_bands", "the mast's paint: a band of white, a band of red, marks (v runs down it)")
def _():
    img = rough((230, 224, 206), 9364, 0.07, 0.04)
    red = rough((180, 70, 48), 9365, 0.08, 0.05)
    img[32:] = red[32:]
    for y in range(0, 64, 8):
        rect(img, 0, y, 14 if y % 32 == 0 else 7, y + 2, (44, 42, 46))
    chipped(img, 9366, 0.24, (122, 74, 48))
    return runs(img, 9367, 7, strength=0.5)


@tile("salt_window", "salt grown against a window: long crystals, a small fish and a weed shut in")
def _():
    best, second, who = cells(9368, 46)
    tone = rng(9369).random(46)[who]
    img = solid((220, 224, 218))
    mul(img, 0.80 + 0.26 * tone + (px(9370, 2) - 0.5) * 0.04)
    edge = (second - best) < 1.1
    img[edge, :3] = np.clip(img[edge, :3] * 1.18, 0, 1)
    warm = np.clip(1 - np.hypot(XX - 32, YY - 34) / 40, 0, 1)
    blend(img, (242, 206, 160), warm * 0.35)
    ink = Ink()
    b = (128, 100, 78, 255)
    ink.line([(16, 40), (42, 34)], b, 1).poly([(42, 34), (49, 29), (50, 36), (45, 36)], b).oval(9, 38, 17, 44, b).line([(12, 40), (12, 40)], (232, 226, 210, 255))
    for k in range(6):
        x = 19 + k * 4
        y = 40 - k * 0.95
        ink.line([(x, y - 5 + k * 0.5), (x + 1, y)], b).line([(x + 1, y), (x, y + 5 - k * 0.5)], b)
    g = (92, 112, 78, 255)
    ink.line([(55, 63), (53, 50), (57, 40), (54, 28), (56, 18)], g)
    for y in (54, 47, 40, 33, 25):
        ink.line([(55, y), (60, y - 4)], g).line([(55, y), (50, y - 5)], g)
    return paste(img, ink.array(), 0, 0, 0.75)


@tile("tank_glass", "thick old glass before water: scratches, a green tide line, streaks (alpha)")
def _():
    img = solid((150, 200, 186))
    a = 0.10 + 0.10 * soft(9371, 3)
    a += np.clip(1 - np.abs(YY - 7) / 3.0, 0, 1) * 0.35 + np.clip((YY - 54) / 10.0, 0, 1) * 0.35 * soft(9372, 8)
    streak = np.repeat(rng(9373).random((1, N)), N, 0) > 0.86
    a = np.where(streak, a + 0.08, a)
    img[..., 3] = steps(np.clip(a, 0, 0.7), 14)
    return img


@tile("card_slots", "a wall of small drawers with paper cards, worn labels")
def _():
    img = rough((138, 142, 130), 9374, 0.06, 0.04)
    r = rng(9375)
    for i in range(4):
        for j in range(8):
            x, y = i * 16, j * 8
            rect(img, x + 1, y + 1, x + 15, y + 7, None, 1.06 + 0.1 * r.random())
            bevel(img, x + 1, y + 1, x + 15, y + 7, 1.2, 0.6, 1)
            rect(img, x + 3, y + 3, x + 9, y + 5, (226, 218, 192))
            rect(img, x + 11, y + 3, x + 13, y + 5, (70, 68, 64))
            if r.random() < 0.14:
                rect(img, x + 1, y + 1, x + 15, y + 7, (34, 34, 36))
    return img


@tile("liner_tiles", "the liner's floor: chequered tiles, sea green and cream, trodden, 4 x 4 over two blocks")
def _():
    img = solid(CREAM)
    r = rng(9376)
    for i in range(4):
        for j in range(4):
            c = np.array((88, 146, 136) if (i + j) % 2 else (228, 218, 194)) * (0.93 + 0.12 * r.random())
            rect(img, i * 16, j * 16, i * 16 + 16, j * 16 + 16, tuple(c))
            line_h(img, j * 16, 0.72, i * 16, i * 16 + 16)
            line_v(img, i * 16, 0.72, j * 16, j * 16 + 16)
            line_h(img, j * 16 + 1, 1.08, i * 16 + 1, i * 16 + 16)
    mul(img, 1.0 + (soft(9377, 4) - 0.5) * 0.22 + (px(9378, 2) - 0.5) * 0.06)
    blend(img, (150, 128, 100), np.clip(soft(9379, 5) - 0.62, 0, 1) * 1.5)
    return img


@tile("liner_panel", "the liner's walls: two by two blocks of enamelled steel, seams, rivets, a few stains (tint it)")
def _():
    img = rough((240, 238, 230), 9380, 0.05, 0.025)
    for y in (0, 32):
        rect(img, 0, y, 64, y + 1, None, 0.66)
        rect(img, 0, y + 1, 64, y + 2, None, 1.06)
    for x, y0, y1 in ((0, 0, 32), (32, 32, 64)):
        rect(img, x, y0, x + 1, y1, None, 0.66)
        rect(img, x + 1, y0 + 1, x + 2, y1, None, 1.06)
    for y in (4, 36):
        for x in range(3, 64, 6):
            rivet(img, x, y, 1.08, 0.72)
    runs(img, 9381, 6, (150, 104, 70), 0.34, 26, 2)
    blend(img, (176, 160, 132), np.clip(soft(9382, 3) - 0.60, 0, 1) * 1.1)
    for x, y, w, h in ((12, 40, 4, 3), (15, 42, 2, 4), (47, 12, 3, 2)):
        rect(img, x, y, x + w, y + h, (128, 84, 56))
        rect(img, x, y - 1, x + w, y, None, 0.8)
    return img
