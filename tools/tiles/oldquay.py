"""Phase 34: tiles of the abandoned quay, the Quay House and the blind lighthouse: children's things, old signs, glass and light."""
from gen_interior_textures import *
from paintkit import *

INK = (58, 50, 54, 255)
CRAYON = [(178, 62, 52, 255), (58, 98, 142, 255), (74, 132, 86, 255), (222, 160, 56, 255), (150, 84, 134, 255), (206, 116, 60, 255), (92, 150, 156, 255)]


def sheets(ink, seed):
    """Four sheets of paper, 2 x 2, each of another white."""
    r = rng(seed)
    for k in range(4):
        x, y = (k % 2) * 32, (k // 2) * 32
        c = [(232, 224, 204), (222, 212, 188), (236, 230, 216), (214, 206, 186)][int(r.integers(0, 4))]
        ink.rect(x, y, x + 31, y + 31, c + (255,)).line([(x, y + 31), (x + 31, y + 31)], (150, 140, 120, 255)).line([(x + 31, y), (x + 31, y + 31)], (170, 160, 140, 255))
        if r.random() < 0.6:
            ink.line([(x, y + 15), (x + 31, y + 16)], tuple(int(v * 0.93) for v in c) + (255,))


def kid(ink, x, y, c, h=7, arms=True, hair=None):
    """A child as a child draws one: x the middle, y the feet."""
    ink.d.ellipse((x - 2, y - h - 4, x + 2, y - h), outline=INK, fill=(240, 214, 184, 255))
    if hair:
        ink.line([(x - 2, y - h - 4), (x + 2, y - h - 4)], hair)
    ink.poly([(x, y - h), (x + 2, y - 2), (x - 2, y - 2)], c)
    ink.line([(x - 1, y - 2), (x - 1, y)], INK).line([(x + 1, y - 2), (x + 1, y)], INK)
    if arms:
        ink.line([(x - 3, y - h + 3), (x + 3, y - h + 3)], c)


@tile("kids_a", "children's drawings, 2 x 2: two moons over the sea, a tall woman with children by the hand, a ship with many windows, a bell")
def _():
    ink = Ink()
    sheets(ink, 9101)
    for y in range(18, 31, 3):
        ink.line([(1 + (y % 2) * 2 + k * 5, y + (k % 2)) for k in range(6)], CRAYON[1])
    ink.oval(5, 4, 11, 10, CRAYON[3]).oval(19, 7, 23, 11, CRAYON[4]).line([(15, 3), (15, 3)], INK).line([(27, 5), (28, 5)], CRAYON[3]).line([(3, 14), (4, 14)], CRAYON[3])
    ink.d.ellipse((45, 3, 51, 9), outline=INK, fill=(240, 214, 184, 255))
    ink.poly([(48, 9), (54, 27), (42, 27)], CRAYON[1]).line([(45, 5), (43, 12)], (92, 62, 44, 255), 1).line([(51, 5), (53, 12)], (92, 62, 44, 255), 1)
    for x, c in ((36, 0), (41, 2), (55, 3), (60, 4)):
        kid(ink, x, 29, CRAYON[c], 6)
    ink.line([(41, 20), (45, 16)], CRAYON[1]).line([(55, 20), (51, 16)], CRAYON[1])
    ink.poly([(3, 47), (28, 45), (25, 55), (7, 55)], CRAYON[0]).line([(10, 46), (10, 37)], INK).line([(18, 46), (18, 36)], INK)
    for k in range(5):
        ink.rect(6 + k * 4, 49, 7 + k * 4, 50, CRAYON[3])
    for k in range(3):
        ink.line([(10 + k * 6, 36), (13 + k * 6, 34), (12 + k * 6, 39)], (130, 130, 134, 255))
    for k in range(6):
        ink.line([(1 + k * 5, 59), (3 + k * 5, 57), (6 + k * 5, 59)], CRAYON[6])
    ink.poly([(41, 56), (43, 44), (47, 40), (51, 44), (54, 56)], CRAYON[3]).line([(40, 56), (55, 56)], CRAYON[5], 2).oval(46, 57, 49, 60, INK)
    for s in (-1, 1):
        for k in range(3):
            ink.arc(47 - 12 - k * 3, 42 - k * 2, 47 + 12 + k * 3, 58 + k * 2, 150 if s < 0 else -30, 210 if s < 0 else 30, CRAYON[0])
    return grain(ink.array(), 9102, 0.05)


@tile("kids_b", "2 x 2: a gull with six wings, a lighthouse with rays, a fish that eats a boat, two children on a wall")
def _():
    ink = Ink()
    sheets(ink, 9103)
    ink.oval(12, 14, 20, 19, (236, 236, 232, 255), INK).oval(19, 11, 24, 15, (236, 236, 232, 255), INK).poly([(24, 12), (28, 13), (24, 14)], CRAYON[5])
    for k, (dx, dy) in enumerate(((-9, -9), (-2, -11), (4, -8), (-9, 9), (-2, 11), (4, 8))):
        ink.line([(15 + dx // 4, 16), (15 + dx, 16 + dy)], CRAYON[1 if k < 3 else 6], 2)
    ink.poly([(44, 29), (46, 12), (51, 12), (53, 29)], (230, 226, 220, 255)).line([(44, 29), (46, 12)], INK).line([(53, 29), (51, 12)], INK).line([(45, 20), (52, 20)], CRAYON[0], 3).rect(46, 7, 51, 11, CRAYON[3]).poly([(45, 7), (48, 3), (52, 7)], CRAYON[0])
    for a in range(-2, 3):
        ink.line([(44, 9), (34, 9 + a * 4)], CRAYON[3]).line([(53, 9), (62, 9 + a * 4)], CRAYON[3])
    ink.d.ellipse((2, 38, 24, 56), outline=CRAYON[2], fill=(150, 190, 160, 255), width=1)
    ink.poly([(22, 47), (30, 40), (30, 54)], CRAYON[2]).poly([(2, 44), (9, 47), (2, 52)], (232, 224, 204, 255)).oval(8, 41, 11, 44, (250, 250, 240, 255), INK)
    for k in range(3):
        ink.line([(3 + k * 2, 45 + k // 2), (4 + k * 2, 47)], INK)
    ink.poly([(0, 46), (6, 46), (5, 49), (1, 49)], CRAYON[0])
    ink.rect(33, 52, 62, 62, (150, 146, 140, 255)).line([(33, 57), (62, 57)], (110, 106, 102, 255))
    for x in (39, 47, 55):
        ink.line([(x, 52), (x, 57)], (110, 106, 102, 255))
    kid(ink, 44, 52, CRAYON[1], 6, True, (60, 44, 36, 255))
    kid(ink, 51, 52, CRAYON[5], 5, True, (170, 110, 60, 255))
    ink.line([(47, 47), (48, 48)], INK).oval(56, 35, 61, 40, CRAYON[3])
    return grain(ink.array(), 9104, 0.05)


@tile("kids_c", "2 x 2: a hand in blue, a house with many windows, a star-ship and stars, a spiral of colours")
def _():
    ink = Ink()
    sheets(ink, 9105)
    b = CRAYON[1]
    ink.oval(9, 15, 21, 27, b)
    for x, y, w in ((8, 6, 3), (12, 3, 3), (16, 3, 3), (20, 6, 3)):
        ink.line([(x + 1, y), (13 + (x - 13) // 3, 19)], b, w)
    ink.line([(26, 14), (19, 22)], b, 3)
    ink.rect(36, 12, 59, 29, (214, 180, 140, 255)).poly([(33, 13), (47, 3), (62, 13)], CRAYON[2])
    for k in range(8):
        ink.rect(38 + (k % 4) * 6, 14 + (k // 4) * 6, 40 + (k % 4) * 6, 17 + (k // 4) * 6, CRAYON[3])
    ink.rect(45, 24, 50, 29, CRAYON[0]).line([(54, 3), (54, 7)], INK, 2)
    ink.rect(1, 33, 30, 62, (52, 58, 84, 255)).poly([(6, 52), (24, 42), (18, 54)], (220, 220, 224, 255)).poly([(6, 52), (2, 56), (9, 54)], CRAYON[5])
    for x, y in ((4, 37), (12, 40), (26, 36), (28, 54), (20, 59), (9, 60), (17, 35)):
        ink.line([(x - 1, y), (x + 1, y)], CRAYON[3]).line([(x, y - 1), (x, y + 1)], CRAYON[3])
    pts = [(47 + (0.5 + k * 0.33) * math.cos(k * 0.42), 47 + (0.5 + k * 0.33) * math.sin(k * 0.42)) for k in range(42)]
    for k in range(41):
        ink.line([pts[k], pts[k + 1]], CRAYON[(k // 6) % 7], 2)
    return grain(ink.array(), 9106, 0.05)


@tile("kids_long", "a long sheet: a row of children holding hands, one tall woman at its end, the sea, a sun (the tile laid once over 3 x 1.2)")
def _():
    ink = Ink()
    ink.rect(0, 0, 63, 63, (228, 220, 198, 255))
    r = rng(9107)
    for y in range(44, 64, 5):
        ink.line([(k * 4, y + (k % 2) * 2) for k in range(17)], CRAYON[1 if y % 2 else 6], 1)
    ink.oval(4, 4, 13, 17, CRAYON[3])
    for a in range(8):
        ink.line([(8 + 6 * math.cos(a * 0.785), 10 + 9 * math.sin(a * 0.785)), (8 + 8 * math.cos(a * 0.785), 10 + 12 * math.sin(a * 0.785))], CRAYON[3])
    ink.line([(0, 42), (63, 42)], (130, 110, 90, 255), 2)
    for k in range(14):
        x = 5 + k * 4
        h = int(r.integers(9, 14))
        c = CRAYON[int(r.integers(0, 7))]
        ink.d.ellipse((x - 1, 41 - h - 5, x + 1, 41 - h), fill=(240, 214, 184, 255), outline=INK)
        ink.poly([(x, 41 - h), (x + 1, 38), (x - 1, 38)], c).line([(x - 2, 33 - (k % 2)), (x + 2, 33 - ((k + 1) % 2))], INK).line([(x, 38), (x, 41)], INK)
    ink.d.ellipse((58, 10, 62, 19), fill=(240, 214, 184, 255), outline=INK)
    ink.poly([(60, 19), (63, 41), (57, 41)], CRAYON[1]).line([(58, 11), (57, 24)], (92, 62, 44, 255))
    script(ink, 20, 4, 9, 9, 9108, (120, 84, 70, 255), 1)
    return grain(ink.array(), 9109, 0.05)


@tile("hook_signs", "4 x 4 small painted pictures over the coat hooks: every child finds its own")
def _():
    ink = Ink()
    r = rng(9110)
    pal = CRAYON
    for k in range(16):
        x, y = (k % 4) * 16, (k // 4) * 16
        ink.rect(x, y, x + 15, y + 15, (96, 74, 54, 255)).oval(x + 1, y + 1, x + 14, y + 14, [(232, 222, 200, 255), (214, 206, 180, 255), (226, 214, 196, 255)][k % 3])
        c, d = pal[k % 7], pal[(k * 3 + 2) % 7]
        cx, cy = x + 7, y + 7
        if k == 0:
            ink.poly([(cx - 4, cy + 1), (cx + 5, cy + 1), (cx + 3, cy + 4), (cx - 2, cy + 4)], c).line([(cx, cy + 1), (cx, cy - 4)], INK).poly([(cx + 1, cy - 4), (cx + 4, cy), (cx + 1, cy)], d)
        elif k == 1:
            ink.oval(cx - 3, cy - 2, cx + 3, cy + 3, c).poly([(cx + 2, cy), (cx + 6, cy - 3), (cx + 6, cy + 3)], c).rect(cx - 2, cy, cx - 2, cy, INK)
        elif k == 2:
            for a in range(5):
                ink.line([(cx, cy), (cx + 5 * math.cos(a * 1.257 - 1.57), cy + 5 * math.sin(a * 1.257 - 1.57))], c, 2)
        elif k == 3:
            ink.oval(cx - 4, cy - 4, cx + 4, cy + 4, c).oval(cx - 1, cy - 5, cx + 6, cy + 2, (214, 206, 180, 255))
        elif k == 4:
            ink.poly([(cx - 4, cy + 3), (cx - 3, cy - 2), (cx, cy - 4), (cx + 3, cy - 2), (cx + 4, cy + 3)], c).rect(cx, cy + 4, cx + 1, cy + 5, INK)
        elif k == 5:
            ink.arc(cx - 5, cy - 3, cx + 1, cy + 4, 190, 350, INK, 2).arc(cx, cy - 3, cx + 6, cy + 4, 190, 350, INK, 2)
        elif k == 6:
            ink.oval(cx - 4, cy - 3, cx + 4, cy + 4, c).line([(cx, cy - 3), (cx, cy + 4)], INK).line([(cx - 3, cy - 2), (cx - 1, cy + 4)], INK).line([(cx + 3, cy - 2), (cx + 1, cy + 4)], INK)
        elif k == 7:
            ink.line([(cx, cy + 5), (cx, cy - 1)], CRAYON[2], 2).oval(cx - 3, cy - 5, cx + 3, cy, c)
        elif k == 8:
            ink.line([(cx, cy - 5), (cx, cy + 4)], INK, 2).arc(cx - 4, cy - 2, cx + 4, cy + 5, 10, 170, INK, 2).line([(cx - 2, cy - 3), (cx + 2, cy - 3)], INK)
        elif k == 9:
            ink.oval(cx - 3, cy - 3, cx + 3, cy + 3, c)
            for a in range(8):
                ink.line([(cx + 4 * math.cos(a * 0.785), cy + 4 * math.sin(a * 0.785)), (cx + 6 * math.cos(a * 0.785), cy + 6 * math.sin(a * 0.785))], c)
        elif k == 10:
            ink.oval(cx - 4, cy - 1, cx + 4, cy + 4, c)
            for a in (-1, 1):
                ink.line([(cx + a * 4, cy + 1), (cx + a * 6, cy - 3)], c, 2)
        elif k == 11:
            ink.arc(cx - 5, cy - 5, cx + 5, cy + 5, 0, 270, c, 2).arc(cx - 2, cy - 2, cx + 3, cy + 3, 90, 360, c, 1)
        elif k == 12:
            ink.poly([(cx, cy - 5), (cx + 4, cy + 1), (cx, cy + 5), (cx - 4, cy + 1)], c)
        elif k == 13:
            ink.oval(cx - 2, cy - 5, cx + 2, cy + 2, c).line([(cx, cy + 2), (cx, cy + 5)], INK, 2)
        elif k == 14:
            ink.poly([(cx, cy + 4), (cx - 5, cy - 1), (cx - 2, cy - 4), (cx, cy - 2), (cx + 2, cy - 4), (cx + 5, cy - 1)], c)
        else:
            ink.rect(cx - 3, cy - 1, cx + 3, cy + 4, c).poly([(cx - 5, cy - 1), (cx, cy - 5), (cx + 5, cy - 1)], d)
    return shaded(ink.array(), 9111, 0.06, False)


@tile("frame_board", "a broad board of the door frame: pale old paint, smooth, almost clean (small writing has to be read on it)")
def _():
    img = rough((222, 212, 190), 9112, 0.035, 0.03)
    for x in (9, 23, 41, 55):
        w = x + np.round(1.5 * np.sin(YY[:, 0] * 0.09 + x)).astype(int)
        for y in range(N):
            img[y, w[y] % N, :3] *= 0.965
    return stain(img, 9113, 0.05)


@tile("flowers_old", "a string of flowers long dried: brown, ochre, a rest of blue (alpha)")
def _():
    ink = Ink()
    r = rng(9114)
    for k in range(26):
        x = int(r.integers(2, 62))
        y = int(30 + 9 * math.sin(x * 0.11 + 0.4) + r.integers(-5, 6))
        ink.line([(x, y), (x + int(r.integers(-5, 6)), y + int(r.integers(4, 13)))], [(118, 104, 74, 255), (140, 122, 84, 255), (98, 92, 70, 255)][k % 3])
    for k in range(22):
        x = int(r.integers(4, 60))
        y = int(30 + 9 * math.sin(x * 0.11 + 0.4) + r.integers(-6, 7))
        c = [(172, 128, 92), (190, 160, 112), (134, 96, 78), (126, 134, 150), (158, 110, 104)][int(r.integers(0, 5))]
        s = int(r.integers(2, 4))
        for a in range(5):
            px_, py_ = x + s * math.cos(a * 1.257 + k), y + s * math.sin(a * 1.257 + k)
            ink.oval(px_ - 1, py_ - 1, px_ + 1, py_ + 1, c + (255,))
        ink.rect(x, y, x, y, (92, 66, 48, 255))
    return shaded(ink.array(), 9115, 0.12)


@tile("flowers_new", "fresh sea lavender and white sand-stars in a bunch (alpha), growing up")
def _():
    ink = Ink()
    r = rng(9116)
    for k in range(20):
        x = int(r.integers(6, 58))
        ink.line([(32 + (x - 32) // 6, 62), (32 + (x - 32) // 2, 40), (x, 18 + int(r.integers(-10, 12)))], [(98, 120, 82, 255), (120, 138, 96, 255)][k % 2], 1)
    for k in range(34):
        x, y = int(r.integers(4, 60)), int(r.integers(4, 34))
        c = [(172, 142, 188), (206, 184, 214), (238, 234, 222), (150, 122, 170)][k % 4]
        ink.oval(x - 2, y - 2, x + 2, y + 2, c + (255,)).rect(x, y, x, y, (228, 190, 96, 255))
    return shaded(ink.array(), 9117, 0.06)


@tile("lens_glass", "ground glass of the great lens: rings one over the other, green at the edges, a bright line in each")
def _():
    img = solid((150, 186, 184))
    k = (YY % 8) / 8.0
    mul(img, 0.72 + 0.55 * k)
    img[(YY % 8) == 6, :3] = (0.93, 0.98, 0.95)
    img[(YY % 8) == 7, :3] = (0.34, 0.47, 0.45)
    blend(img, (222, 214, 178), (np.sin(XX * 2 * math.pi / N * 2 + YY * 0.05) > 0.86) * 0.35)
    return stain(img, 9118, 0.12)


@tile("compass_stone", "a round stone in the floor: rings, eight notches, one of them deeper (alpha outside)")
def _():
    img = rough((186, 180, 166), 9119, 0.1, 0.06)
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.arctan2(YY - 31.5, XX - 31.5)
    for r0, f in ((30, 0.62), (24, 0.7), (23, 1.14), (12, 0.66), (11, 1.16)):
        mul(img, np.where(np.abs(d - r0) < 0.7, f, 1.0))
    spoke = np.abs(((a * 8 / (2 * math.pi)) + 0.5) % 1.0 - 0.5) * 2 * math.pi / 8 * d
    mul(img, np.where((spoke < 1.2) & (d > 13) & (d < 23), 0.6, 1.0))
    mul(img, np.where((spoke < 0.8) & (d > 24) & (d < 29), 0.7, 1.0))
    blend(img, (92, 128, 128), ((d > 24.5) & (d < 29.5)) * 0.35)
    blend(img, (176, 142, 88), ((spoke < 2.0) & (a > -2 * math.pi / 16) & (a < 2 * math.pi / 16) & (d > 12) & (d < 23)) * 0.7)
    blend(img, (222, 210, 172), (d < 10) * 0.6)
    img[..., 3] = (d < 31.5)
    return img


@tile("clockwork", "a round brass wheel with teeth and five spokes, dull (alpha outside)")
def _():
    img = rough((172, 134, 74), 9120, 0.14, 0.08)
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.arctan2(YY - 31.5, XX - 31.5)
    edge = 28.0 + 3.2 * (np.sin(a * 24) > 0)
    spoke = np.abs(((a * 5 / (2 * math.pi)) + 0.5) % 1.0 - 0.5) * 2 * math.pi / 5 * d
    solid_ = (d < edge) & ((d > 21) | (d < 8) | (spoke < 2.6))
    mul(img, np.where(np.abs(d - 21.5) < 0.9, 0.6, 1.0) * np.where(np.abs(d - 7.5) < 0.8, 0.6, 1.0) * np.where(np.abs(d - 26.8) < 0.7, 0.72, 1.0))
    blend(img, (70, 48, 34), (d < 3) * 0.85)
    blend(img, (112, 142, 126), np.clip((soft(9121, 6) - 0.6) * 3, 0, 0.55))
    img[..., 3] = solid_
    return img


@tile("boarding_list", "the list at the berth: rows of names in the harbour's script, each with a seat's number and a tick; the last two rows have no tick")
def _():
    img = rough((222, 214, 190), 9122, 0.05, 0.04)
    ink = Ink()
    ink.rect(4, 3, 59, 10, (70, 100, 108, 255))
    script(ink, 9, 5, 5, 11, 9123, (232, 226, 204, 255), 1)
    for k in range(9):
        y = 14 + k * 5
        script(ink, 12, y, 4, 5 + k % 3, 9124 + k, (62, 54, 52, 255), 1)
        ink.rect(5, y, 8, y + 3, (150, 140, 118, 255))
        ink.line([(4, y + 4), (59, y + 4)], (196, 186, 160, 255))
        if k < 7:
            ink.line([(52, y + 1), (54, y + 3), (58, y - 1)], (92, 120, 92, 255))
    paste(img, ink.array(), 0, 0)
    img = runs(img, 9133, 5, (150, 120, 84), 0.4, 40, 3)
    return stain(img, 9134, 0.2)


@tile("slate_song", "a schoolroom's slate: a wave line with eight dots over it (a tune), a child's sun, half wiped out")
def _():
    img = rough((58, 66, 66), 9135, 0.12, 0.06)
    ink = Ink()
    c = (224, 226, 216, 230)
    ink.line([(3 + k, 30 + round(5 * math.sin(k * 0.22))) for k in range(58)], c)
    for k in range(8):
        x = 6 + k * 7
        y = 30 + round(5 * math.sin((x - 3) * 0.22)) - (4 if k % 3 else 9)
        ink.oval(x - 1, y - 1, x + 1, y + 1, c)
    script(ink, 5, 6, 6, 10, 9136, c, 1)
    ink.oval(47, 46, 55, 54, None, (226, 190, 110, 230))
    for a in range(8):
        ink.line([(51 + 6 * math.cos(a * 0.785), 50 + 6 * math.sin(a * 0.785)), (51 + 9 * math.cos(a * 0.785), 50 + 9 * math.sin(a * 0.785))], (226, 190, 110, 230))
    for k in range(4):
        ink.line([(7 + k * 5, 46), (7 + k * 5, 54)], c)
    ink.line([(5, 53), (25, 47)], c)
    paste(img, ink.array(), 0, 0, 0.9)
    return blend(img, (150, 156, 152), np.clip((soft(9137, 3) - 0.55) * 1.6, 0, 0.45))


@tile("cabbage", "a head of sea cabbage seen from above, blue green (alpha outside)")
def _():
    img = rough((112, 146, 122), 9138, 0.12, 0.06)
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.arctan2(YY - 31.5, XX - 31.5)
    edge = 26 + 4 * np.sin(a * 7 + 0.6) + 1.5 * np.sin(a * 17)
    f = 0.78 + 0.4 * (0.5 + 0.5 * np.sin(d * 0.55 + 1.6 * np.sin(a * 5)))
    mul(img, f)
    blend(img, (196, 210, 170), (np.abs(np.sin(a * 5 + d * 0.06)) < 0.09) * 0.5 + np.clip(1 - d / 12, 0, 1) * 0.5)
    img[..., 3] = d < edge
    return img


@tile("bean_leaves", "a climbing bean on its string: round leaves, pods, two blossoms (alpha), growing up")
def _():
    ink = Ink()
    r = rng(9139)
    pts = [(32 + 5 * math.sin(y * 0.22), y) for y in range(0, 64, 2)]
    ink.line(pts, (96, 112, 66, 255), 1)
    for k in range(30):
        y = int(r.integers(2, 62))
        x = 32 + int(r.integers(-17, 18))
        s = int(r.integers(3, 6))
        ink.oval(x - s, y - s + 1, x + s, y + s - 1, [(108, 136, 82, 255), (128, 152, 92, 255), (88, 116, 74, 255)][k % 3]).line([(x - s + 1, y), (x + s - 1, y)], (150, 170, 112, 255))
    for x, y in ((24, 20), (40, 34), (28, 48)):
        ink.line([(x, y), (x + 1, y + 8)], (172, 178, 104, 255), 2)
    for x, y in ((38, 12), (22, 36)):
        ink.oval(x - 2, y - 2, x + 2, y + 2, (214, 104, 84, 255))
    return shaded(ink.array(), 9140, 0.08)


@tile("dead_stalks", "what is left of a vegetable bed: grey stalks, salt on them (alpha), growing up")
def _():
    ink = Ink()
    r = rng(9141)
    for k in range(15):
        x = int(r.integers(6, 58))
        h = int(r.integers(14, 50))
        lean = int(r.integers(-9, 10))
        c = [(142, 130, 108, 255), (118, 108, 94, 255), (166, 156, 136, 255)][k % 3]
        ink.line([(x, 63), (x + lean // 2, 63 - h // 2), (x + lean, 63 - h)], c, 2 if k % 3 == 0 else 1)
        for j in range(3):
            y = 63 - int(h * (0.35 + 0.2 * j))
            ink.line([(x + lean * j // 4, y), (x + lean * j // 4 + int(r.integers(-8, 9)), y + int(r.integers(1, 7)))], c)
        ink.rect(x + lean - 1, 63 - h, x + lean + 1, 63 - h + 1, (228, 224, 212, 255))
    return shaded(ink.array(), 9142, 0.1)


@tile("nest", "a nest of kelp stalks, net twine and feathers, seen close")
def _():
    img = rough((104, 88, 66), 9143, 0.2, 0.1)
    ink = Ink()
    r = rng(9144)
    for k in range(150):
        x, y = r.random(2) * N
        a = 0.25 * math.sin(x * 0.1) + (r.random() - 0.5) * 1.3
        l = 5 + r.random() * 12
        c = [(142, 122, 88), (82, 68, 50), (166, 150, 116), (112, 118, 84), (196, 186, 160)][int(r.integers(0, 5))]
        ink.line([(x - l * math.cos(a), y - l * math.sin(a)), (x + l * math.cos(a), y + l * math.sin(a))], c + (255,))
    for k in range(7):
        x, y = int(r.integers(4, 58)), int(r.integers(6, 58))
        ink.line([(x, y), (x + 9, y - 3)], (236, 234, 226, 255), 2).line([(x - 2, y + 1), (x, y)], (150, 146, 138, 255))
    paste(img, ink.array(), 0, 0)
    return img


@tile("feathers", "a few loose feathers and bits of down on nothing (alpha)")
def _():
    ink = Ink()
    r = rng(9145)
    for k in range(9):
        x, y = int(r.integers(8, 56)), int(r.integers(8, 56))
        a = r.random() * 6.28
        l = 6 + r.random() * 6
        c = [(238, 236, 230, 255), (196, 198, 196, 255), (126, 132, 134, 255)][k % 3]
        dx, dy = l * math.cos(a), l * math.sin(a)
        ink.poly([(x - dx, y - dy), (x - dy * 0.22, y + dx * 0.22), (x + dx, y + dy), (x + dy * 0.22, y - dx * 0.22)], c)
        ink.line([(x - dx * 1.3, y - dy * 1.3), (x + dx, y + dy)], (150, 144, 134, 255))
    return shaded(ink.array(), 9146, 0.05, False)


@tile("beam", "light in a ray: bright in the middle of u, gone at its edges, dust in it (alpha = brightness, tint it)")
def _():
    img = solid((255, 255, 255))
    u = np.abs(XX - 31.5) / 31.5
    dust = np.clip((px(9147) - 0.985) * 60, 0, 1) * 0.35
    img[..., 3] = np.clip((1 - u) ** 1.35 * (0.82 + 0.18 * soft(9148, 3)) + dust * (1 - u), 0, 1)
    return img


@tile("suitcase", "a small suitcase's side: brown pressed board, two straps, a corner patch, a child's sticker of a star")
def _():
    img = rough((138, 92, 58), 9149, 0.12, 0.08)
    ink = Ink()
    for x in (13, 46):
        ink.rect(x, 0, x + 5, 63, (84, 54, 38, 255)).line([(x, 0), (x, 63)], (172, 124, 82, 255)).rect(x - 1, 22, x + 6, 30, (178, 150, 96, 255)).rect(x + 1, 24, x + 4, 28, (84, 54, 38, 255))
    for a, b in ((0, 0), (52, 0), (0, 52), (52, 52)):
        ink.rect(a, b, a + 11, b + 11, (98, 66, 46, 255)).rect(a + 2, b + 2, a + 3, b + 3, (196, 168, 110, 255)).rect(a + 8, b + 8, a + 9, b + 9, (196, 168, 110, 255))
    pts = []
    for k in range(10):
        q = 8 if k % 2 == 0 else 3.5
        pts.append((32 + q * math.cos(k * math.pi / 5 - 1.57), 42 + q * math.sin(k * math.pi / 5 - 1.57)))
    ink.poly(pts, (206, 170, 84, 255))
    paste(img, ink.array(), 0, 0)
    bevel(img, 0, 0, N, N, 1.15, 0.6)
    return stain(img, 9150, 0.3)


@tile("barrier_paint", "a barrier's board: slanting stripes of white and rust red, chipped, salt on its upper edge")
def _():
    img = solid((222, 214, 196))
    blend(img, (168, 72, 50), ((XX + YY) // 16 % 2 == 0) * 1.0)
    img = chipped(rough_mul(img), 9151, 0.2, board((150, 142, 128), 9152, 0.2, 0), base=8)
    return stain(img, 9153, 0.25)


def rough_mul(img):
    return mul(img, 1.0 + (soft(9154, 5) - 0.5) * 0.24 + (px(9155) - 0.5) * 0.08)


@tile("paper_boat", "folded grey paper with print on it")
def _():
    img = rough((214, 208, 192), 9156, 0.05, 0.03)
    ink = Ink()
    for k in range(9):
        script(ink, 3, 3 + k * 7, 4, 12, 9157 + k, (150, 144, 132, 255), 1)
    paste(img, ink.array(), 0, 0, 0.7)
    mul(img, np.where(np.abs(XX - YY) < 1, 0.8, 1.0) * np.where(np.abs(XX - 32) < 1, 0.86, 1.0))
    return img


@tile("mist", "a flat shred of fog, soft at all its edges, thicker and thinner (alpha, tint it)")
def _():
    img = solid((255, 255, 255))
    d = np.hypot((XX - 31.5) / 31.5, (YY - 31.5) / 31.5)
    img[..., 3] = np.clip((1.02 - d) * 1.5, 0, 1) ** 1.4 * np.clip(soft(9160, 4) * 0.9 + soft(9161, 9) * 0.9 - 0.35, 0, 1)
    return img
