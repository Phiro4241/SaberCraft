"""Phase 34: tiles of the Empire's two places on Osmara: the Customs Fort (armour, traces of prisoners, a tired garrison's things) and Station Dusk (white shells, soft light, plants, children's murals)."""
from gen_interior_textures import *
from paintkit import *


# --- The fort ----------------------------------------------------------------------------------


@tile("armour", "armour plate, light grey (tint it): cut corners, bolts, scratches down to the metal")
def _():
    img = rough((196, 200, 206), 8001, 0.07, 0.05)
    for y in (0, 38):
        seam(img, 0, y, N, y, 0.5)
    seam(img, 26, 38, 26, N, 0.55)
    rect(img, 4, 5, 60, 34, factor=1.05)
    for x, y in ((5, 6), (58, 6), (5, 33), (58, 33), (4, 44), (21, 44), (31, 44), (59, 44), (4, 59), (59, 59)):
        rivet(img, x, y, 1.15, 0.5)
    scratches(img, 8002, 16, 1.22, 9)
    img = chipped(img, 8003, 0.13, (92, 90, 92), 0.5, base=9)
    return runs(img, 8004, 9, (96, 82, 70), 0.4, 30)


@tile("armour_dark", "the same nearly black, polished at the edges")
def _():
    img = rough((52, 56, 64), 8005, 0.1, 0.06)
    for y in (0, 21, 43):
        seam(img, 0, y, N, y, 0.45)
    seam(img, 32, 21, 32, 43, 0.5)
    rect(img, 3, 24, 29, 40, factor=1.12)
    rect(img, 35, 24, 61, 40, factor=0.88)
    scratches(img, 8006, 22, 1.45, 10)
    return blend(img, (120, 116, 108), np.clip((soft(8007, 5) - 0.7) * 2.6, 0, 1) * 0.35)


def wheel(d, cx, cy, r, c, w=2):
    d.oval(cx - r, cy - r, cx + r, cy + r, None, c, w)
    for i in range(8):
        a = math.pi / 4 * i + math.pi / 8
        x0, y0 = cx + math.cos(a) * r * 0.42, cy + math.sin(a) * r * 0.42
        d.line([(x0, y0), (cx + math.cos(a) * r, cy + math.sin(a) * r)], c, w)
    d.oval(cx - r * 0.42, cy - r * 0.42, cx + r * 0.42, cy + r * 0.42, None, c, w)
    d.oval(cx - 2, cy - 2, cx + 2, cy + 2, c)


@tile("wheel", "the Empire's sign, a wheel with eight spokes (alpha, tint it)")
def _():
    k = Ink()
    wheel(k, 32, 32, 28, (255, 255, 255, 255), 5)
    img = k.array()
    worn = px(8010) < 0.06
    img[worn, 3] = 0
    return img


@tile("banner_cloth", "the Empire's banner cloth: graphite, a red stripe along each side, creased (v is its length)")
def _():
    img = cloth((58, 60, 68), 8011, 0.1, 0.3, 0.12)
    for x0, x1 in ((5, 10), (54, 59)):
        img[:, x0:x1, :3] = np.array((150, 44, 40)) / 255 * (0.85 + 0.3 * soft(8012, 4))[:, x0:x1, None]
    return img


@tile("tally", "strokes scratched into stone, counted in fives, row under row (alpha)")
def _():
    k = Ink()
    r = rng(8020)
    y = 3
    while y < 58:
        x = 3 + int(r.integers(0, 4))
        while x < 52:
            for i in range(4):
                j = int(r.integers(0, 2))
                k.line([(x + i * 2 + j, y + int(r.integers(0, 2))), (x + i * 2, y + 7)], (232, 226, 208, 255))
            k.line([(x - 2, y + 6), (x + 8, y + 1 + int(r.integers(0, 2)))], (232, 226, 208, 255))
            x += 12
        y += 11
    img = k.array()
    dark = np.roll(np.roll(img[..., 3], 1, 0), 1, 1) * (img[..., 3] < 0.5)
    img[dark > 0.5] = (0.16, 0.14, 0.12, 0.7)
    return img


def scratched(draw, seed):
    k = Ink(32, 32)
    draw(k, (230, 222, 202, 255))
    s = k.array()
    dark = np.roll(np.roll(s[..., 3], 1, 0), 1, 1) * (s[..., 3] < 0.5)
    s[dark > 0.5] = (0.15, 0.13, 0.11, 0.65)
    s[(np.random.default_rng(seed).random((32, 32)) < 0.08), 3] = 0
    return s


@tile("scratch_a", "scratched into walls, 2 x 2 (alpha): a boat under a sun, a bird, a face, a hand with six fingers' rings")
def _():
    img = clear()

    def boat(k, c):
        k.line([(4, 20), (28, 20), (23, 26), (9, 26), (4, 20)], c).line([(16, 20), (16, 7), (25, 17), (16, 17)], c).arc(2, 2, 10, 10, 0, 360, c).line([(2, 29), (30, 29)], c)

    def bird(k, c):
        k.line([(3, 9), (10, 14), (16, 20), (22, 13), (29, 7)], c, 2).line([(16, 20), (16, 28)], c, 2).line([(12, 28), (20, 28)], c)

    def face(k, c):
        k.oval(6, 4, 26, 28, None, c).line([(11, 13), (14, 13)], c).line([(18, 13), (21, 13)], c).line([(12, 21), (16, 23), (20, 21)], c).line([(6, 10), (2, 24)], c).line([(26, 10), (30, 24)], c)

    def ring(k, c):
        for i in range(7):
            a = math.pi * 2 * i / 7 - math.pi / 2
            k.oval(16 + math.cos(a) * 11 - 2, 16 + math.sin(a) * 11 - 2, 16 + math.cos(a) * 11 + 2, 16 + math.sin(a) * 11 + 2, None, c)
        k.oval(14, 14, 18, 18, c)

    for i, f in enumerate((boat, bird, face, ring)):
        paste(img, scratched(f, 8030 + i), 32 * (i % 2), 32 * (i // 2))
    return img


@tile("scratch_b", "2 x 2 (alpha): a calendar, lines of a poem, a board for a game, two names in a rope")
def _():
    img = clear()

    def cal(k, c):
        for i in range(6):
            k.line([(3 + i * 5, 5), (3 + i * 5, 27)], c)
        for j in range(5):
            k.line([(3, 5 + j * 5.5), (28, 5 + j * 5.5)], c)
        for i, j in ((0, 0), (1, 0), (2, 0), (3, 0), (4, 0), (0, 1), (1, 1), (2, 1), (3, 1)):
            k.line([(4 + i * 5, 6 + j * 5.5), (7 + i * 5, 9 + j * 5.5)], c)

    def poem(k, c):
        for j in range(5):
            script(k, 2, 2 + j * 6, 4, 5 if j != 2 else 3, 8040 + j, c, 1)

    def board(k, c):
        for i in range(4):
            k.line([(5 + i * 7, 5), (5 + i * 7, 26)], c).line([(5, 5 + i * 7), (26, 5 + i * 7)], c)
        k.oval(6, 6, 10, 10, None, c).oval(20, 13, 24, 17, None, c).line([(13, 13), (18, 18)], c).line([(18, 13), (13, 18)], c).line([(6, 20), (11, 25)], c).line([(11, 20), (6, 25)], c)

    def names(k, c):
        k.oval(2, 6, 30, 27, None, c)
        script(k, 7, 10, 5, 4, 8050, c, 1)
        script(k, 8, 18, 5, 4, 8051, c, 1)

    for i, f in enumerate((cal, poem, board, names)):
        paste(img, scratched(f, 8060 + i), 32 * (i % 2), 32 * (i // 2))
    return img


@tile("letters", "a soldier's papers, 2 x 2 (alpha): a letter from home, a photograph, a child's picture, a duty roster with a moustache drawn on it")
def _():
    img = clear()
    k = Ink()
    k.rect(3, 2, 28, 30, (226, 216, 190, 255)).rect(4, 3, 27, 29, (236, 228, 204, 255))
    for j in range(6):
        script(k, 6, 5 + j * 4, 3, 7 if j < 5 else 3, 8070 + j, (74, 70, 88, 255), 0)
    k.rect(36, 4, 61, 27, (240, 236, 226, 255)).rect(38, 6, 59, 22, (118, 132, 128, 255)).rect(38, 16, 59, 22, (152, 138, 104, 255))
    k.oval(43, 10, 47, 14, (208, 170, 140, 255)).rect(42, 14, 48, 22, (96, 70, 60, 255)).oval(50, 12, 53, 15, (208, 170, 140, 255)).rect(49, 15, 54, 22, (190, 150, 70, 255))
    k.rect(2, 35, 30, 61, (232, 228, 214, 255)).oval(5, 38, 11, 44, (230, 180, 60, 255)).rect(6, 52, 27, 53, (90, 140, 170, 255)).poly([(12, 51), (24, 51), (21, 47), (14, 47)], (180, 80, 60, 255))
    k.line([(16, 47), (16, 40)], (60, 60, 60, 255)).line([(26, 45), (26, 52)], (60, 60, 60, 255)).oval(24, 41, 28, 45, (208, 170, 140, 255))
    k.rect(35, 34, 62, 62, (208, 210, 212, 255)).rect(35, 34, 62, 38, (70, 74, 84, 255))
    for j in range(5):
        script(k, 37, 41 + j * 4, 3, 5, 8080 + j, (70, 72, 80, 255), 1)
    k.oval(54, 42, 60, 49, (180, 176, 170, 255)).line([(53, 47), (57, 46), (61, 47)], (20, 20, 20, 255), 1)
    s = shaded(k.array(), 8090, 0.05)
    return paste(img, s, 0, 0)


@tile("cards", "a game of cards left lying, cups' rings, a few coins (alpha, seen from above)")
def _():
    k = Ink()
    r = rng(8100)
    for i in range(9):
        cx, cy, a = 10 + int(r.integers(0, 44)), 10 + int(r.integers(0, 44)), r.random() * math.pi
        pts = [(cx + math.cos(a + t) * 8.5, cy + math.sin(a + t) * 8.5) for t in (0.55, math.pi - 0.55, math.pi + 0.55, -0.55)]
        face = i % 3 != 0
        k.poly(pts, (232, 226, 210, 255) if face else (120, 52, 48, 255)).line(pts + [pts[0]], (110, 100, 88, 255))
        k.oval(cx - 2, cy - 2, cx + 2, cy + 2, ((168, 58, 48, 255), (40, 70, 90, 255))[i % 2] if face else (214, 180, 110, 255))
    for x, y in ((8, 52), (13, 55), (54, 8), (50, 12)):
        k.oval(x - 2, y - 2, x + 2, y + 2, (206, 168, 84, 255), (120, 90, 40, 255))
    return shaded(k.array(), 8101, 0.05)


@tile("magnet_face", "the underside of the great magnet: rings of copper windings between iron (alpha outside)")
def _():
    img = rough((70, 74, 80), 8110, 0.12, 0.08)
    d = np.hypot(XX - 31.5, YY - 31.5)
    for r0, r1 in ((8, 14), (18, 24)):
        m = (d >= r0) & (d < r1)
        turn = (np.floor(d - r0) % 2) * 0.22
        ang = np.floor(np.degrees(np.arctan2(YY - 31.5, XX - 31.5)) / 5) % 2 * 0.08
        for c, v in enumerate((184, 112, 64)):
            img[..., c] = np.where(m, v / 255 * (0.78 + turn + ang), img[..., c])
    img[(np.abs(d - 27) < 0.8), :3] *= 0.5
    img[d > 31.4, 3] = 0
    return runs(img, 8111, 6, (60, 40, 30), 0.3, 20)


@tile("winding", "copper wire wound tightly (runs along u), a band of cloth tape")
def _():
    img = rough((178, 106, 60), 8120, 0.1, 0.06)
    f = 1.0 + np.where(YY % 4 == 0, -0.42, np.where(YY % 4 == 1, 0.16, 0.0))
    mul(img, f)
    rect(img, 0, 26, N, 37, (70, 66, 60))
    return blend(img, (60, 130, 110), np.clip((soft(8121, 6) - 0.72) * 3, 0, 1) * 0.5)


@tile("charge_glow", "glow: a charge that creeps through a coil, white-blue veins (white, to be tinted)")
def _():
    b, s, w = cells(8130, 15)
    v = np.clip(1.0 - (s - b) / 2.6, 0, 1) ** 1.5
    img = np.zeros((N, N, 4))
    img[..., :3] = np.clip(0.5 + v[..., None] * np.array((0.5, 0.5, 0.5)), 0, 1)
    img[..., 3] = np.clip(v * 0.95 + soft(8131, 4) * 0.28, 0, 1)
    return img


@tile("arms", "the customs' old coat of arms carved in stone: a balance over two waves, a rope round it")
def _():
    img = rough((190, 172, 136), 8140, 0.14, 0.1)
    h = np.zeros((N, N))
    k = Ink()
    w = (255, 255, 255, 255)
    k.oval(3, 3, 60, 60, None, w, 4).line([(32, 12), (32, 38)], w, 3).line([(15, 18), (49, 18)], w, 3).line([(15, 18), (10, 30)], w).line([(15, 18), (20, 30)], w).line([(49, 18), (44, 30)], w).line([(49, 18), (54, 30)], w)
    k.arc(8, 22, 22, 36, 0, 180, w, 3).arc(42, 22, 56, 36, 0, 180, w, 3)
    for y in (42, 49):
        for x in range(8, 56, 12):
            k.arc(x, y, x + 12, y + 8, 180, 360, w, 2)
    h = k.array()[..., 3]
    img = relief(img, h, 0.75)
    mul(img, 1.0 + h * 0.12)
    ang = np.floor(np.degrees(np.arctan2(YY - 31.5, XX - 31.5)) / 12) % 2
    d = np.hypot(XX - 31.5, YY - 31.5)
    mul(img, np.where((d > 25) & (d < 30), 0.86 + 0.2 * ang, 1.0))
    return blend(img, (84, 78, 62), np.clip((soft(8141, 4) - 0.55) * 2.2, 0, 1) * 0.5)


@tile("fresnel", "a lighthouse lens: ribs of thick glass, greenish, with bright edges (translucent)")
def _():
    img = np.zeros((N, N, 4))
    k = np.abs((YY % 8) - 3.5) / 3.5
    v = 0.5 + 0.5 * k
    img[..., 0], img[..., 1], img[..., 2] = 0.60 + 0.3 * v, 0.76 + 0.2 * v, 0.74 + 0.2 * v
    img[..., 3] = 0.34 + 0.4 * (k > 0.8) + 0.12 * (XX % 16 < 2)
    return img


@tile("scorch", "soot blown over a floor or a wall, thinning out in grains and rays (alpha)")
def _():
    d = np.hypot(XX - 31.5, YY - 31.5) / 32
    turn = np.arctan2(YY - 31.5, XX - 31.5)
    ray = 0.12 * np.sin(turn * 7 + 1.3) + 0.08 * np.sin(turn * 13 + 0.4)
    dense = np.clip(1.18 - d * 1.5 + ray - (soft(8150, 7) - 0.4) * 0.7, 0, 1)
    img = np.zeros((N, N, 4))
    img[..., :3] = (0.12 + 0.13 * (1 - dense) + 0.05 * px(8151))[..., None] * np.array((1.0, 0.95, 0.9))
    img[..., 3] = (dense > px(8152) * 0.9 + 0.08) & (d < 1.0)
    return img


@tile("blanket", "a soldier's blanket, grey (tint it), two stripes, folded edge")
def _():
    img = cloth((150, 152, 154), 8160, 0.12, 0.2, 0.14)
    for y, c in ((8, (170, 60, 50)), (13, (230, 226, 214))):
        img[y:y + 3, :, :3] = np.array(c) / 255 * (0.9 + 0.15 * px(8161)[y:y + 3, :, None])
    return img


@tile("rifles", "four rifles standing side by side (alpha), butts below")
def _():
    k = Ink()
    for i in range(4):
        x = 4 + i * 16
        c, l, m = (34, 36, 40, 255), (92, 96, 104, 255), (58, 60, 66, 255)
        k.rect(x + 3, 2, x + 4, 24, l).rect(x + 2, 14, x + 6, 40, c).rect(x + 6, 20, x + 8, 32, m).poly([(x + 2, 40), (x + 7, 40), (x + 9, 60), (x + 1, 60)], c).rect(x + 7, 38, x + 9, 44, m).rect(x + 3, 26, x + 4, 30, (190, 60, 50, 255) if i == 2 else (120, 200, 180, 255))
        k.rect(x + 1, 58, x + 9, 60, m)
    return shaded(k.array(), 8170, 0.08)


@tile("roster", "a duty board: columns of small plates, two of them turned round, one with a flower painted on it")
def _():
    img = rough((74, 80, 90), 8180, 0.06, 0.05)
    k = Ink()
    r = rng(8181)
    for i in range(4):
        for j in range(8):
            x, y = 3 + i * 15, 5 + j * 7
            t = r.random()
            k.rect(x, y, x + 12, y + 4, (206, 206, 200, 255) if t < 0.7 else (150, 60, 52, 255) if t < 0.85 else (90, 96, 104, 255))
            if t < 0.7:
                script(k, x + 1, y + 1, 3, 3, 8182 + i * 9 + j, (60, 62, 70, 255), 0)
    k.oval(35, 26, 38, 29, (214, 150, 60, 255)).oval(33, 27, 35, 29, (220, 110, 120, 255)).oval(38, 27, 40, 29, (220, 110, 120, 255)).oval(35, 24, 38, 26, (220, 110, 120, 255))
    return paste(img, k.array(), 0, 0)


# --- The station -------------------------------------------------------------------------------


@tile("shell", "the station's skin: smooth, nearly white (tint it), a soft wide seam, a breath of grey below")
def _():
    img = rough((234, 237, 236), 8200, 0.025, 0.018)
    mul(img, 1.0 - 0.08 * (YY / N) ** 2)
    line_h(img, 0, 0.80)
    line_h(img, 1, 1.03)
    line_v(img, 0, 0.84)
    return blend(img, (188, 196, 192), np.clip((soft(8201, 5) - 0.72) * 2.4, 0, 1) * 0.35)


@tile("felt", "a wall's soft lining, pale (tint it), sewn in wide cushions")
def _():
    img = cloth((222, 224, 218), 8210, 0.06, 0.05, 0.06)
    e = np.minimum(np.minimum(XX % 32, 31 - XX % 32), np.minimum(YY % 32, 31 - YY % 32))
    mul(img, 0.80 + 0.22 * np.clip(e / 5.0, 0, 1))
    for x in (0, 32):
        for y in (0, 32):
            img[(y + 1) % N, (x + 1) % N, :3] *= 0.7
    return img


@tile("seat_cloth", "a seat's cover: fine wool, light (tint it), a welt")
def _():
    img = cloth((226, 226, 222), 8215, 0.13, 0.05, 0.1)
    line_h(img, 52, 0.72)
    line_h(img, 53, 1.1)
    return img


@tile("fern", "a fern's fronds, fresh green (alpha), growing up")
def _():
    k = Ink()
    r = rng(8220)
    for i in range(7):
        a = -math.pi / 2 + (i - 3) * 0.34
        l = 52 + r.random() * 8
        for t in range(int(l)):
            q = t / l
            x = 32 + math.cos(a + (a + math.pi / 2) * q * 0.9) * t * 0.86
            y = 62 + math.sin(a) * t * (1.0 - 0.25 * q * abs(i - 3) / 3)
            g = (58 + int(50 * q) + i * 5, 118 + int(54 * q), 72 + i * 3, 255)
            k.rect(x, y, x, y, (48, 84, 50, 255))
            if t % 3 == 0 and t > 8:
                w = 7 * math.sin(math.pi * min(1, q + 0.08)) + 1
                k.line([(x, y), (x - w, y - w * 0.4)], g).line([(x, y), (x + w, y - w * 0.4)], g)
    return shaded(k.array(), 8221, 0.12, False)


@tile("leaves", "broad leaves on stems (alpha), dark and pale green, one yellow")
def _():
    k = Ink()
    r = rng(8230)
    for i in range(11):
        x0 = 32 + (r.random() - 0.5) * 8
        x1, y1 = 8 + r.random() * 48, 6 + r.random() * 38
        k.line([(x0, 63), ((x0 + x1) / 2 + 2, (63 + y1) / 2 + 6), (x1, y1 + 6)], (66, 96, 60, 255))
        g = ((62, 128, 82, 255), (88, 150, 96, 255), (50, 108, 78, 255), (188, 178, 92, 255))[3 if i == 6 else i % 3]
        w, h = 5 + r.random() * 4, 8 + r.random() * 5
        k.oval(x1 - w, y1 - h, x1 + w, y1 + h * 0.8, g).line([(x1, y1 - h + 2), (x1, y1 + h * 0.8)], (190, 214, 168, 255))
    return shaded(k.array(), 8231, 0.08)


def paper(seed):
    """A wall painted with a wide brush."""
    img = rough((226, 230, 222), seed, 0.03, 0.02)
    return img


def crayon(img, k, seed):
    a = k.array()
    gap = (px(seed) < 0.12) | (soft(seed + 1, 9) > 0.93)
    a[gap, 3] *= 0.25
    return paste(img, a, 0, 0)


@tile("mural_sea", "painted by children on a ward's wall: a sea with a boat, a yellow sun, a fish as big as the boat")
def _():
    img = paper(8300)
    k = Ink()
    for i, y in enumerate((38, 45, 53)):
        pts = [(x, y + 2.5 * math.sin(x * 0.35 + i * 2)) for x in range(0, 65)] + [(64, 64), (0, 64)]
        k.poly(pts, ((120, 178, 196, 255), (92, 152, 180, 255), (70, 126, 160, 255))[i])
    k.oval(44, 4, 58, 18, (240, 196, 72, 255))
    for i in range(9):
        a = math.pi * 2 * i / 9
        k.line([(51 + math.cos(a) * 9, 11 + math.sin(a) * 9), (51 + math.cos(a) * 12, 11 + math.sin(a) * 12)], (240, 196, 72, 255))
    k.poly([(8, 34), (34, 34), (29, 42), (13, 42)], (196, 92, 70, 255)).line([(21, 34), (21, 14)], (110, 80, 60, 255), 2).poly([(22, 14), (22, 31), (35, 31)], (250, 244, 226, 255))
    for x in (14, 28):
        k.oval(x - 2, 27, x + 2, 31, (224, 176, 140, 255)).rect(x - 1, 31, x + 1, 34, (90, 110, 160, 255))
    k.oval(34, 48, 56, 59, (232, 150, 92, 255)).poly([(55, 53), (62, 48), (62, 59)], (232, 150, 92, 255)).oval(38, 51, 40, 53, (40, 40, 40, 255)).arc(40, 52, 47, 58, 20, 160, (160, 80, 50, 255))
    return crayon(img, k, 8301)


@tile("mural_ring", "painted by children: a ring of tall grey stones with faces, small figures hand in hand before it")
def _():
    img = paper(8310)
    k = Ink()
    k.rect(0, 50, 64, 64, (168, 188, 150, 255))
    for i, (x, h) in enumerate(((5, 26), (15, 33), (26, 38), (38, 38), (49, 33), (59, 26))):
        k.poly([(x - 4, 50), (x - 3, 50 - h), (x + 3, 50 - h), (x + 4, 50)], (162, 156, 178, 255)).line([(x - 2, 50 - h + 9), (x - 1, 50 - h + 9)], (70, 66, 90, 255)).line([(x + 1, 50 - h + 9), (x + 2, 50 - h + 9)], (70, 66, 90, 255))
        k.oval(x - 1, 50 - h + 12, x + 1, 50 - h + 15, (70, 66, 90, 255))
        k.arc(x - 6, 50 - h - 8, x + 6, 50 - h + 2, 200, 340, (214, 178, 84, 255))
    for i in range(8):
        x, c = 5 + i * 8, ((206, 92, 78, 255), (86, 128, 172, 255), (228, 178, 74, 255), (112, 158, 104, 255))[i % 4]
        k.oval(x - 2, 47, x + 2, 51, (222, 176, 142, 255)).poly([(x, 51), (x - 3, 59), (x + 3, 59)], c).line([(x + 1, 54), (x + 7, 54)], (90, 70, 60, 255))
    return crayon(img, k, 8311)


@tile("mural_house", "painted by children: a house with a lamp in its window under a big dark sky, a path, somebody without a face at the door")
def _():
    img = paper(8320)
    k = Ink()
    k.rect(0, 0, 64, 44, (74, 88, 128, 255))
    r = rng(8321)
    for _ in range(26):
        x, y = int(r.integers(0, 64)), int(r.integers(0, 34))
        k.rect(x, y, x, y, (244, 236, 196, 255))
    k.rect(0, 44, 64, 64, (132, 160, 112, 255)).poly([(30, 44), (36, 44), (48, 64), (24, 64)], (214, 196, 150, 255))
    k.rect(20, 24, 46, 46, (222, 196, 168, 255)).poly([(16, 25), (33, 10), (50, 25)], (188, 82, 66, 255)).rect(23, 29, 30, 36, (252, 214, 98, 255)).line([(26, 29), (26, 36)], (110, 80, 60, 255)).rect(34, 32, 41, 46, (104, 78, 62, 255))
    k.oval(35, 33, 40, 38, (236, 226, 214, 255)).rect(36, 38, 39, 46, (240, 240, 240, 255))
    return crayon(img, k, 8322)


@tile("mural_beasts", "painted by children: long-legged striders, a cat with fins, a flying ray, each with a name under it")
def _():
    img = paper(8330)
    k = Ink()
    k.rect(0, 46, 64, 64, (232, 222, 188, 255))
    for x, c in ((10, (196, 132, 86, 255)), (26, (168, 110, 120, 255))):
        k.oval(x - 7, 20, x + 7, 29, c).line([(x + 5, 22), (x + 9, 10)], c, 2).oval(x + 7, 7, x + 12, 11, c)
        for d in (-5, -2, 2, 5):
            k.line([(x + d, 28), (x + d * 1.3, 46)], c)
    k.poly([(40, 14), (52, 6), (63, 15), (52, 19)], (120, 168, 190, 255)).line([(52, 18), (54, 30)], (120, 168, 190, 255))
    k.oval(42, 38, 56, 47, (236, 176, 92, 255)).oval(53, 34, 61, 42, (236, 176, 92, 255)).poly([(53, 36), (51, 30), (56, 34)], (206, 120, 70, 255)).poly([(60, 36), (63, 30), (58, 34)], (206, 120, 70, 255)).line([(42, 42), (36, 36)], (236, 176, 92, 255), 2)
    for i, x in enumerate((4, 22, 42)):
        script(k, x, 52, 5, 4, 8331 + i, (100, 84, 90, 255), 1)
    return crayon(img, k, 8335)


@tile("hands", "small hands printed in many colours on a white wall (alpha)")
def _():
    k = Ink()
    r = rng(8340)
    for i in range(9):
        cx, cy = 9 + (i % 3) * 22 + int(r.integers(-3, 4)), 11 + (i // 3) * 20 + int(r.integers(-3, 4))
        c = ((204, 88, 74, 255), (82, 126, 174, 255), (230, 182, 72, 255), (108, 160, 106, 255), (170, 112, 164, 255))[int(r.integers(0, 5))]
        k.oval(cx - 4, cy - 2, cx + 4, cy + 6, c)
        for j in range(4):
            k.line([(cx - 3 + j * 2, cy), (cx - 4.5 + j * 3, cy - 7 + abs(j - 1.5))], c, 2)
        k.line([(cx + 4, cy + 3), (cx + 8, cy - 1)], c, 2)
    img = k.array()
    img[px(8341) < 0.16, 3] = 0
    return img


@tile("wave_glow", "glow: a sleeping mind's waves on a screen: slow lines, a row of small numbers (teal)")
def _():
    img = np.zeros((N, N, 4))
    k = Ink()
    c = (140, 236, 214, 255)
    for j, (y, f, a) in enumerate(((12, 0.35, 5), (27, 0.2, 4), (42, 0.55, 2.5))):
        k.line([(x, y + a * math.sin(x * f + j) * (0.4 + 0.6 * math.sin(x * 0.07 + j))) for x in range(3, 61)], c)
    script(k, 4, 53, 5, 11, 8350, (240, 190, 120, 255), 1)
    a = k.array()
    img[..., :3] = np.array((40, 110, 110)) / 255
    img[..., 3] = 0.16 + 0.05 * (YY % 2)
    m = a[..., 3] > 0
    img[m] = a[m]
    return img


@tile("ceramic", "white insulator porcelain: rounded ribs (they run along u), a brown foot line")
def _():
    img = rough((228, 226, 218), 8360, 0.03, 0.03)
    f = 0.72 + 0.42 * np.sin(math.pi * (YY % 8) / 8.0)
    return blend(mul(img, f), (120, 96, 74), np.clip((soft(8361, 5) - 0.75) * 3, 0, 1) * 0.4)


@tile("node_glow", "glow: a net of six-sided cells round a hot middle (white, to be tinted)")
def _():
    d = np.hypot(XX - 31.5, YY - 31.5) / 32
    q = (XX + (np.floor(YY / 8) % 2) * 4) % 8
    line = ((q < 1) | (YY % 8 < 1)) * 0.5
    img = np.ones((N, N, 4))
    img[..., 3] = np.clip(np.clip(1.15 - d * 1.5, 0, 1) + line * np.clip(1.2 - d, 0, 1), 0, 1)
    return img


@tile("drawers", "an archive's drawers, five by eight, each with a paper label; one stands open and is empty")
def _():
    img = rough((206, 212, 210), 8370, 0.03, 0.03)
    k = Ink()
    for i in range(5):
        for j in range(8):
            x0, y0 = i * 13, j * 8
            rect(img, x0, y0, min(N, x0 + 13), y0 + 1, factor=0.6)
            rect(img, x0, y0, x0 + 1, y0 + 8, factor=0.62)
            if (i, j) == (3, 4):
                rect(img, x0 + 1, y0 + 1, x0 + 13, y0 + 8, (40, 46, 50))
                continue
            k.rect(x0 + 3, y0 + 2, x0 + 10, y0 + 4, (236, 228, 204, 255)).line([(x0 + 4, y0 + 3), (x0 + 8, y0 + 3)], (90, 90, 96, 255)).rect(x0 + 6, y0 + 6, x0 + 7, y0 + 6, (110, 118, 120, 255))
    return paste(img, k.array(), 0, 0)


@tile("carpet", "a thick pale carpet (tint it): wide rings drawn into the pile")
def _():
    img = cloth((214, 214, 204), 8380, 0.16, 0.0, 0.08)
    d = np.hypot(XX - 31.5, YY - 31.5)
    return mul(img, np.where(np.abs((d % 9) - 4.5) < 1.0, 0.86, 1.0))


@tile("pictos", "the station's friendly signs, 2 x 2 (alpha, tint it): an ear, a bed, a leaf, a hand that says wait")
def _():
    k = Ink()
    c = (255, 255, 255, 255)
    k.arc(6, 4, 24, 24, 160, 60, c, 3).arc(10, 9, 20, 20, 170, 60, c, 2).line([(20, 20), (15, 28)], c, 3)
    k.rect(36, 20, 60, 23, c).rect(36, 10, 38, 28, c).rect(58, 16, 60, 28, c).oval(40, 13, 46, 19, c).rect(46, 15, 57, 19, c)
    k.poly([(8, 58), (10, 42), (26, 36), (24, 52), (14, 57)], c).line([(6, 61), (20, 44)], (0, 0, 0, 0), 1)
    k.rect(42, 48, 55, 60, c)
    for i in range(4):
        k.rect(42 + i * 4, 38 + abs(i - 1), 43 + i * 4, 49, c)
    k.line([(41, 56), (36, 49)], c, 3)
    return k.array()


@tile("soft_lamp", "the milk glass of the station's lamps: warm white, even (draw it full bright)")
def _():
    img = solid((255, 244, 222))
    d = np.hypot(XX - 31.5, YY - 31.5) / 45
    return mul(img, 1.0 - 0.10 * d)


@tile("cage_glow", "glow: bars of force, side by side, thin and thick (white, to be tinted; they run along v)")
def _():
    img = np.ones((N, N, 4))
    x = np.abs((XX % 16) - 7.5)
    img[..., 3] = np.clip(1.1 - x / 3.0, 0, 1) * (0.75 + 0.25 * np.sin(YY * math.pi / 8)) + 0.06
    img[..., 3] = np.clip(img[..., 3], 0, 1)
    return img


@tile("rack", "a dark rail with teeth along its upper edge, greased (runs along u)")
def _():
    img = rough((66, 70, 76), 8390, 0.1, 0.07)
    m = (YY < 14) & ((XX % 8) < 4)
    img[m, :3] *= 0.35
    line_h(img, 14, 1.4)
    line_h(img, 46, 0.5)
    line_h(img, 47, 1.25)
    return blend(img, (30, 26, 20), np.clip((soft(8391, 5) - 0.6) * 2.5, 0, 1) * 0.6)


@tile("chart_child", "a child's sheet on a clipboard: rows of faces that get less sad from day to day, ticks, a stamp")
def _():
    img = rough((236, 234, 224), 8400, 0.02, 0.02)
    k = Ink()
    k.rect(0, 0, 64, 7, (118, 158, 156, 255))
    r = rng(8401)
    for j in range(5):
        for i in range(6):
            x, y = 4 + i * 10, 11 + j * 10
            k.oval(x, y, x + 6, y + 6, None, (92, 96, 104, 255))
            b = (j * 6 + i) / 29.0
            k.line([(x + 1.5, y + 4.6 - b), (x + 3, y + 3.6 + b * 1.4), (x + 4.5, y + 4.6 - b)], (92, 96, 104, 255))
    k.oval(44, 48, 60, 62, None, (176, 60, 54, 255), 2)
    return paste(img, k.array(), 0, 0)


@tile("rail_shell", "a strip of the station's trim: white, a teal line, a soft shadow (runs along u)")
def _():
    img = rough((232, 235, 234), 8410, 0.02, 0.02)
    rect(img, 0, 26, N, 34, (112, 164, 160))
    line_h(img, 34, 0.75)
    line_h(img, 25, 1.05)
    line_h(img, 0, 0.7)
    line_h(img, 63, 0.7)
    return img
