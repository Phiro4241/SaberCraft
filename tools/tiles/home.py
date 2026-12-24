"""Phase 34: tiles of the props in houses, the cantina, the medic's and on the market (furniture, cloth, food, pictures, toys)."""
from gen_interior_textures import *
from paintkit import *

W = (255, 255, 255, 255)
NONE = (0, 0, 0, 0)


def rgb(r, g, b, a=255):
    return (r, g, b, a)


# --- Furniture ---------------------------------------------------------------------------------


@tile("table_top", "a kitchen table seen from above: oiled planks, cuts, rings of mugs (grain along u)")
def _():
    img = planks((150, 112, 76), 8001, 4, 0.14, 0.5, 0.08, False)
    ink = Ink()
    for x, y, r in ((12, 10, 6), (44, 38, 6), (50, 14, 5)):
        ink.oval(x - r, y - r, x + r, y + r, None, (74, 48, 30, 120), 1)
    a = rng(8002)
    for _ in range(26):
        x, y, l = a.integers(20, 48), a.integers(14, 52), a.integers(3, 10)
        ink.line([(x, y), (x + l, y + int(a.integers(-4, 5)))], (212, 178, 134, 170))
    paste(img, ink.array(), 0, 0)
    return stain(img, 8003, 0.22)


@tile("panel", "a cupboard's door: painted frame and filling, nearly white (tint it)")
def _():
    img = board((226, 222, 210), 8004, 0.05, 0)
    rect(img, 11, 11, 53, 53, factor=0.93)
    for k, f in ((9, 0.72), (10, 0.6), (11, 0.82)):
        line_h(img, k, f, k, N - k)
        line_v(img, k, f, k, N - k)
    for k, f in ((52, 1.1), (53, 1.16), (54, 0.86)):
        line_h(img, k, f, N - k, k)
        line_v(img, k, f, N - k, k)
    bevel(img, 18, 16, 46, 48, 1.12, 0.74)
    bevel(img, 0, 0, N, N, 1.08, 0.62)
    img = chipped(img, 8005, 0.13, board((140, 108, 78), 8006, 0.2, 0), 0.35, base=10)
    return stain(img, 8007, 0.16)


@tile("panel_wood", "a carved wooden panel: a wave and a rope round it, brown")
def _():
    img = board((128, 90, 60), 8008, 0.16, 0)
    ink = Ink()
    for x in range(4, 60, 4):
        for y in (4, 57):
            ink.line([(x, y + 2), (x + 2, y)], W, 1)
            ink.line([(y, x + 2), (y + 2, x)], W, 1)
    for k, r in enumerate((17, 11, 5)):
        ink.arc(31 - r, 32 - r, 31 + r, 32 + r, 200 - k * 30, 500 - k * 60, W, 3)
    ink.arc(8, 40, 24, 56, 190, 340, W, 2).arc(40, 40, 56, 56, 200, 350, W, 2).arc(8, 8, 24, 24, 10, 160, W, 2).arc(40, 8, 56, 24, 20, 170, W, 2)
    h = ink.array()[..., 3]
    relief(img, h, 0.55)
    mul(img, 1.0 + 0.12 * h)
    bevel(img, 0, 0, N, N, 1.14, 0.58)
    return stain(img, 8009, 0.2)


@tile("drawer", "a drawer's front with a brass knob (tint it), one drawer in the upper half, two below")
def _():
    img = board((224, 218, 204), 8010, 0.06, 0)
    for x0, y0, x1, y1 in ((1, 1, 63, 31), (1, 33, 31, 63), (33, 33, 63, 63)):
        bevel(img, x0, y0, x1, y1, 1.16, 0.5)
        bevel(img, x0 + 4, y0 + 4, x1 - 4, y1 - 4, 0.8, 1.1)
        cx, cy = (x0 + x1) // 2, (y0 + y1) // 2
        ellipse(img, cx, cy + 1, 4, 4, factor=0.5)
        ellipse(img, cx, cy, 3, 3, rgb=(190, 148, 76))
        rect(img, cx - 1, cy - 2, cx + 1, cy - 1, rgb=(248, 220, 150))
    img = chipped(img, 8011, 0.12, board((140, 108, 78), 8012, 0.2, 0), 0.2, base=10)
    return stain(img, 8013, 0.18)


@tile("wicker", "basket work of withies")
def _():
    img = solid((176, 134, 84))
    k = (XX // 8 + YY // 4) % 2 == 0
    f = np.where(k, np.array([0.7, 1.05, 1.2, 0.95])[YY % 4], np.array([0.6, 0.9, 1.12, 1.2, 1.12, 1.0, 0.85, 0.6])[XX % 8])
    mul(img, steps(f * (0.9 + 0.2 * px(8014, 4))))
    return stain(img, 8015, 0.25)


# --- Cloth ---------------------------------------------------------------------------------------


def dress(img, seed, folds=0.12, dirt=0.1):
    f = 1.0 + ((XX + YY) % 2 - 0.5) * 0.06 + (np.repeat(value_noise(seed, 8)[:1, :], N, 0) - 0.5) * folds + (soft(seed + 4, 4) - 0.5) * 2 * dirt
    return mul(img, steps(f, 26))


@tile("quilt", "a patchwork quilt, sixteen patches, stitches")
def _():
    cs = [(178, 88, 66), (84, 128, 126), (214, 184, 120), (226, 216, 194), (92, 108, 134), (150, 112, 128), (132, 146, 104), (198, 128, 74)]
    img = np.zeros((N, N, 4))
    img[..., 3] = 1
    r = rng(8016)
    order = [(0, 4, 2, 5), (3, 1, 7, 6), (6, 2, 4, 0), (1, 5, 3, 7)]
    for j in range(4):
        for i in range(4):
            c = np.array(cs[order[j][i]]) / 255
            y0, x0 = j * 16, i * 16
            p = img[y0:y0 + 16, x0:x0 + 16]
            p[..., :3] = c
            yy, xx = np.mgrid[0:16, 0:16]
            kind = int(r.integers(0, 4))
            m = [((xx + yy) % 6 < 2), ((xx % 5 == 2) & (yy % 5 == 2)), (yy % 4 == 1), (np.hypot(xx - 7.5, yy - 7.5) % 5 < 1.5)][kind]
            p[m, :3] = p[m, :3] * 0.72 + 0.28 * np.array((0.95, 0.9, 0.8)) * (1 if r.random() < 0.6 else 0.2)
    for k in range(0, N, 16):
        mul(img, np.where((YY == k) | (XX == k), 0.62, 1.0))
        mul(img, np.where(((YY == (k + 2)) & (XX % 3 == 0)) | ((XX == (k + 2)) & (YY % 3 == 0)), 1.35, 1.0))
    puff = np.sin((XX % 16 + 0.5) / 16 * np.pi) * np.sin((YY % 16 + 0.5) / 16 * np.pi)
    mul(img, 0.84 + 0.26 * puff)
    return dress(img, 8017, 0.06)


@tile("knit", "knitted wool, nearly white (tint it), stripes")
def _():
    img = solid((222, 216, 204))
    a = (XX % 6, YY % 4)
    v = np.where(a[0] < 3, (a[1] + a[0]) % 4, (a[1] - a[0] + 6) % 4)
    mul(img, np.array([0.7, 0.95, 1.1, 1.0])[v] * np.where(a[0] % 3 == 0, 0.86, 1.0))
    mul(img, np.where((YY // 8) % 4 == 1, 0.68, 1.0))
    return dress(img, 8018, 0.05)


@tile("linen", "bed linen, white, creased (tint it)")
def _():
    img = solid((228, 224, 214))
    w = soft(8019, 3, 3) * 9
    f = 1.0 + 0.1 * np.sin(w * 3.1 + XX * 0.1) + 0.05 * np.sin(w * 7)
    return dress(mul(img, steps(f)), 8020, 0.06, 0.05)


@tile("ticking", "a mattress: blue stripes on cream, buttons")
def _():
    img = solid((222, 212, 190))
    s = XX % 16
    blend(img, (92, 112, 138), np.where((s < 4) | (s == 6), 0.8, 0))
    for y in (16, 48):
        for x in (16, 48):
            d = np.hypot(XX - x, YY - y)
            mul(img, 1.0 - 0.45 * np.exp(-(d / 5.0) ** 2))
            ellipse(img, x, y, 2, 2, rgb=(186, 172, 140))
    return stain(dress(img, 8021, 0.05), 8022, 0.22)


@tile("fabric_wave", "cloth with printed waves, light (tint it)")
def _():
    img = solid((222, 214, 198))
    ink = Ink()
    for j in range(4):
        for i in range(-1, 5):
            x, y = i * 16 + (j % 2) * 8, j * 16
            ink.arc(x, y + 3, x + 15, y + 17, 185, 345, (255, 255, 255, 255), 2).arc(x + 4, y + 7, x + 11, y + 15, 180, 350, (120, 116, 108, 255), 1)
            ink.line([(x + 2, y + 14), (x + 12, y + 14)], (120, 116, 108, 255))
    paste(img, ink.array(), 0, 0, 0.75)
    return dress(img, 8023, 0.12)


@tile("fabric_check", "checked cloth, light (tint it)")
def _():
    img = solid((230, 224, 210))
    a, b = (XX // 8) % 2 == 0, (YY // 8) % 2 == 0
    mul(img, np.where(a & b, 0.52, np.where(a | b, 0.76, 1.0)))
    mul(img, np.where((XX % 16 == 11) | (YY % 16 == 11), 0.7, 1.0))
    return dress(img, 8024, 0.08)


@tile("fabric_flower", "cloth with small sea flowers, light (tint it)")
def _():
    img = solid((224, 218, 202))
    ink = Ink()
    r = rng(8025)
    for j in range(5):
        for i in range(5):
            x, y = i * 13 + (j % 2) * 6 + 3, j * 13 + 3
            c = [(178, 80, 64, 255), (206, 160, 72, 255), (84, 116, 140, 255)][int(r.integers(0, 3))]
            for dx, dy in ((-2, 0), (2, 0), (0, -2), (0, 2)):
                ink.rect(x + dx, y + dy, x + dx + 1, y + dy + 1, c)
            ink.rect(x, y, x + 1, y + 1, (240, 220, 160, 255)).line([(x + 3, y + 4), (x + 5, y + 6)], (96, 120, 88, 255))
    paste(img, ink.array(), 0, 0)
    return dress(img, 8026, 0.1)


@tile("curtain", "a curtain's folds with an embroidered lower edge (tint it)")
def _():
    img = solid((222, 214, 200))
    f = 0.78 + 0.3 * np.sin(XX * 2 * np.pi / 12.8 + 0.8 * np.sin(XX * 0.2)) + 0.06 * np.sin(XX * 2 * np.pi / 6.4)
    ink = Ink()
    for x in range(0, N, 8):
        ink.poly([(x, 55), (x + 4, 50), (x + 8, 55), (x + 4, 60)], (150, 120, 70, 255)).rect(x + 3, 54, x + 5, 56, (240, 222, 170, 255))
    ink.rect(0, 47, 63, 47, (150, 120, 70, 255)).rect(0, 62, 63, 62, (150, 120, 70, 255))
    paste(img, ink.array(), 0, 0)
    mul(img, steps(f))
    return dress(img, 8027, 0.02, 0.06)


@tile("lace", "crocheted lace: shells and holes (alpha), scalloped lower edge")
def _():
    img = clear()
    img[..., :3] = np.array((232, 226, 210)) / 255
    m = np.zeros((N, N), bool)
    for j in range(5):
        for i in range(5):
            cx, cy = i * 16 + (j % 2) * 8, j * 14 + 12
            d = np.hypot(XX - cx, YY - cy)
            a = np.arctan2(YY - cy, XX - cx)
            up = YY <= cy + 1
            m |= up & (((d > 6.5) & (d < 8.6)) | (d < 2.4) | ((d < 8.6) & (np.abs(np.sin(a * 4)) < 0.42)))
    m |= (YY % 14 == 13) | (YY < 3)
    m[62:] = False
    img[m, 3] = 1
    return mul(img, np.where(np.roll(m, 1, 0) & m, 0.92, 1.06) * (0.96 + 0.08 * px(8028)))


@tile("rug_a", "a woven rug: border, diamonds, ragged red and blue")
def _():
    img = solid((152, 66, 52))
    q = np.abs(XX - 31.5) / 31.5
    p = np.abs(YY - 31.5) / 31.5
    e = np.maximum(q, p)
    for lo, hi, c in ((0.94, 1.1, (196, 168, 116)), (0.84, 0.94, (56, 74, 92)), (0.79, 0.84, (206, 170, 104)), (0.66, 0.79, (152, 66, 52)), (0.62, 0.66, (206, 170, 104))):
        img[(e >= lo) & (e < hi), :3] = np.array(c) / 255
    m = (e >= 0.66) & (e < 0.79) & ((XX // 4 + YY // 4) % 2 == 0)
    img[m, :3] = np.array((208, 178, 118)) / 255
    dd = np.abs((XX - 31.5)) + np.abs((YY - 31.5))
    inner = e < 0.62
    for lo, hi, c in ((0, 5, (214, 186, 124)), (5, 10, (56, 74, 92)), (10, 14, (186, 92, 60)), (14, 17, (214, 186, 124)), (17, 24, (72, 104, 108))):
        img[inner & (dd >= lo) & (dd < hi), :3] = np.array(c) / 255
    mul(img, 0.9 + 0.14 * (YY % 2) + 0.12 * (px(8029, 2) - 0.5))
    worn = np.clip((soft(8030, 3) - 0.6) * 2.4, 0, 0.6)
    return stain(blend(img, (176, 156, 128), worn), 8031, 0.2)


@tile("rug_b", "a runner: bands of waves and fish in teal and salt white")
def _():
    img = solid((86, 124, 122))
    ink = Ink()
    ink.rect(0, 0, 63, 5, (222, 210, 182, 255)).rect(0, 58, 63, 63, (222, 210, 182, 255))
    for x in range(0, N, 8):
        ink.poly([(x, 9), (x + 4, 14), (x + 8, 9)], (222, 210, 182, 255)).poly([(x, 54), (x + 4, 49), (x + 8, 54)], (222, 210, 182, 255))
    ink.rect(0, 18, 63, 20, (196, 116, 70, 255)).rect(0, 43, 63, 45, (196, 116, 70, 255))
    for x in range(2, N, 21):
        ink.poly([(x, 31), (x + 5, 26), (x + 12, 31), (x + 16, 27), (x + 16, 36), (x + 12, 32), (x + 5, 37)], (230, 218, 190, 255)).rect(x + 4, 30, x + 5, 31, (40, 60, 66, 255))
    paste(img, ink.array(), 0, 0)
    mul(img, 0.9 + 0.14 * (YY % 2) + 0.12 * (px(8032, 2) - 0.5))
    return stain(blend(img, (170, 156, 130), np.clip((soft(8033, 3) - 0.62) * 2.2, 0, 0.55)), 8034, 0.2)


@tile("rug_round", "a round rug of braided rags (alpha)")
def _():
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.arctan2(YY - 31.5, XX - 31.5)
    ring = ((d + a / (2 * np.pi) * 4) // 4).astype(int)
    cs = np.array([(188, 96, 70), (222, 206, 170), (92, 126, 124), (200, 160, 92), (106, 98, 122), (222, 206, 170), (150, 76, 62), (120, 140, 108), (92, 126, 124), (188, 96, 70)]) / 255
    img = np.ones((N, N, 4))
    img[..., :3] = cs[ring % 10]
    f = 0.72 + 0.4 * np.abs(np.sin((d + a / (2 * np.pi) * 4) / 4 * np.pi)) + 0.12 * np.sign(np.sin(a * (ring + 2) * 5))
    mul(img, steps(f))
    img[d > 31.5, 3] = 0
    return stain(img, 8035, 0.2)


@tile("cushion", "a cushion's cover: velvet with a seam and a button (tint it)")
def _():
    img = solid((214, 206, 194))
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.arctan2(YY - 31.5, XX - 31.5)
    mul(img, steps(1.04 - 0.3 * np.exp(-(d / 6.0) ** 2) - 0.1 * np.exp(-d / 18.0) * np.abs(np.sin(a * 4)) + 0.05 * (soft(8036) - 0.5)))
    ellipse(img, 31, 31, 2, 2, factor=1.3)
    for k in (2, 3):
        rect(img, k, k, N - k, k + 1, factor=0.75 if k == 2 else 1.15)
        rect(img, k, N - k - 1, N - k, N - k, factor=0.75 if k == 2 else 1.15)
        rect(img, k, k, k + 1, N - k, factor=0.75 if k == 2 else 1.15)
        rect(img, N - k - 1, k, N - k, N - k, factor=0.75 if k == 2 else 1.15)
    return dress(img, 8037, 0.04)


# --- Books, kitchen ------------------------------------------------------------------------------


@tile("books", "backs of books in two rows, all colours, some leaning")
def _():
    img = solid((44, 34, 28))
    r = rng(8038)
    cs = [(140, 58, 46), (62, 90, 96), (178, 140, 74), (92, 74, 58), (78, 96, 70), (196, 182, 150), (70, 72, 98), (122, 80, 92), (54, 50, 50)]
    for row in range(2):
        x, base = 0, row * 32 + 31
        while x < N - 2:
            w, h = int(r.integers(3, 8)), int(r.integers(19, 29))
            c = cs[int(r.integers(0, 9))]
            w = min(w, N - x)
            rect(img, x, base - h, x + w, base, rgb=c)
            line_v(img, x, 1.3, base - h, base)
            line_v(img, x + w - 1, 0.55, base - h, base)
            for y in (base - h + 3, base - 5):
                rect(img, x, y, x + w, y + 1, rgb=(214, 180, 100) if r.random() < 0.6 else (30, 28, 28))
            if w > 4:
                for y in range(base - h + 6, base - 7, 3):
                    if r.random() < 0.7:
                        rect(img, x + 2, y, x + w - 2, y + 1, factor=1.5)
            x += w
        rect(img, 0, base, N, base + 1, factor=0.5)
    return grain(img, 8039, 0.08)


@tile("book_cover", "a book's cover, light (tint it): frame, a sign, worn corners")
def _():
    img = rough((214, 206, 192), 8040, 0.1, 0.08)
    ink = Ink()
    g = (186, 150, 84, 255)
    ink.d.rectangle((6, 5, 57, 58), outline=g, width=1)
    ink.d.rectangle((9, 8, 54, 55), outline=g, width=1)
    ink.arc(20, 20, 44, 44, 180, 360, g, 2).arc(25, 25, 39, 39, 180, 360, g, 2).line([(18, 33), (46, 33)], g, 1)
    script(ink, 17, 40, 7, 6, 8041, g)
    paste(img, ink.array(), 0, 0)
    rect(img, 0, 0, 3, N, factor=0.7)
    return chipped(img, 8042, 0.08, (150, 128, 98), 0.45, base=10)


@tile("enamel", "white enamel, chipped black at the edges (tint it)")
def _():
    img = rough((230, 228, 218), 8043, 0.04, 0.03)
    blend(img, (255, 255, 252), np.where(np.abs(XX - 14) < 4, 0.5, 0))
    img = chipped(img, 8044, 0.09, (42, 40, 44), 0.15, 1.05, 12)
    return stain(img, 8045, 0.12)


@tile("copper", "hammered copper, dark in the dents, a green breath")
def _():
    b, s, who = cells(8046, 90)
    img = solid((186, 108, 66))
    mul(img, steps(0.78 + 0.5 * np.clip(s - b, 0, 5) / 5 + 0.14 * (rng(8047).random(90)[who] - 0.5)))
    blend(img, (110, 146, 124), np.clip((soft(8048, 6, 4) - 0.72) * 4, 0, 1) * 0.6)
    return img


@tile("crockery", "glazed ware: blue waves and dots painted on cream (u runs round it)")
def _():
    img = rough((226, 218, 200), 8049, 0.05, 0.03)
    ink = Ink()
    b = (58, 92, 124, 255)
    ink.rect(0, 6, 63, 7, b).rect(0, 10, 63, 10, b).rect(0, 52, 63, 54, b)
    for x in range(0, N, 16):
        ink.arc(x, 18, x + 15, 32, 185, 350, b, 2).arc(x + 4, 22, x + 11, 30, 180, 350, b, 1).oval(x + 6, 38, x + 9, 41, (182, 92, 62, 255)).line([(x, 45), (x + 7, 47), (x + 15, 45)], b, 1)
    paste(img, ink.array(), 0, 0, 0.9)
    return chipped(img, 8050, 0.05, (164, 128, 96), 0.0, 1.05, 12)


@tile("plate", "a plate from above (alpha outside): blue rim, a fish in the middle")
def _():
    d = np.hypot(XX - 31.5, YY - 31.5)
    img = rough((230, 222, 204), 8051, 0.04, 0.03)
    mul(img, np.where((d > 20) & (d < 22), 0.78, np.where((d >= 22) & (d < 24), 1.08, 1.0)))
    ink = Ink()
    b = (58, 92, 124, 255)
    for k in range(20):
        a = k * math.pi / 10
        ink.oval(31.5 + 27 * math.cos(a) - 1.5, 31.5 + 27 * math.sin(a) - 1.5, 31.5 + 27 * math.cos(a) + 1.5, 31.5 + 27 * math.sin(a) + 1.5, b)
    ink.oval(1, 1, 62, 62, None, b, 1)
    ink.poly([(18, 32), (25, 26), (36, 31), (43, 26), (43, 37), (36, 32), (25, 37)], b).rect(23, 30, 24, 31, (230, 222, 204, 255))
    paste(img, ink.array(), 0, 0, 0.9)
    img[d > 31.5, 3] = 0
    return img


@tile("bread", "a loaf's crust, floury, cut with a knife")
def _():
    img = rough((178, 116, 58), 8052, 0.22, 0.1, 5)
    blend(img, (222, 188, 134), np.clip((soft(8053, 7, 3) - 0.55) * 3, 0, 1) * 0.6)
    for k in range(4):
        x = 8 + k * 16
        m = np.abs(XX + YY * 0.4 - x - 12) < 2.2
        blend(img, (232, 200, 142), np.where(m, 0.8, 0))
        blend(img, (112, 66, 30), np.where(np.abs(XX + YY * 0.4 - x - 15.5) < 1.3, 0.6, 0))
    return img


@tile("crumb", "the inside of bread")
def _():
    img = rough((230, 206, 160), 8054, 0.08, 0.08, 8)
    b, s, who = cells(8055, 70)
    mul(img, np.where(b < rng(8056).random(70)[who] * 2.6, 0.76, 1.0))
    bevel(img, 0, 0, N, N, 0.72, 0.68, 3)
    return img


@tile("soup", "soup from above: broth, rings of fat, pieces of fish and herbs (alpha outside)")
def _():
    d = np.hypot(XX - 31.5, YY - 31.5)
    img = rough((178, 116, 52), 8057, 0.16, 0.05, 4)
    ink = Ink()
    r = rng(8058)
    for _ in range(13):
        a, q = r.random() * 6.28, r.random() ** 0.6 * 22
        x, y = 31 + q * math.cos(a), 31 + q * math.sin(a)
        c = [(228, 204, 170, 255), (206, 120, 62, 255), (224, 176, 90, 255)][int(r.integers(0, 3))]
        ink.poly([(x - 3, y - 1), (x, y - 3), (x + 4, y), (x + 1, y + 3)], c).line([(x - 2, y + 2), (x + 2, y + 3)], (110, 66, 30, 255))
    for _ in range(26):
        x, y = r.integers(6, 58), r.integers(6, 58)
        ink.rect(x, y, x + 1, y, (96, 118, 60, 255))
    for _ in range(10):
        x, y, q = r.integers(10, 52), r.integers(10, 52), r.integers(2, 5)
        ink.d.ellipse((x - q, y - q, x + q, y + q), outline=(222, 168, 84, 255))
    paste(img, ink.array(), 0, 0)
    img[d > 31.5, 3] = 0
    return img


@tile("fruit", "the skin of sea fruit, light (tint it): freckles, a blush")
def _():
    img = rough((222, 214, 200), 8059, 0.08, 0.05, 4)
    blend(img, (196, 96, 70), np.clip((soft(8060, 3) - 0.5) * 2, 0, 1) * 0.45)
    mul(img, np.where(px(8061) > 0.93, 0.72, 1.0))
    return img


@tile("meals", "plates from above (alpha), 2 x 2: baked fish, bread and cheese, sea fruit, a stew")
def _():
    ink = Ink()
    for k in range(4):
        x, y = (k % 2) * 32, (k // 2) * 32
        ink.oval(x + 1, y + 1, x + 30, y + 30, (226, 218, 198, 255), (150, 134, 110, 255)).oval(x + 5, y + 5, x + 26, y + 26, (212, 202, 180, 255))
    ink.poly([(4, 16), (9, 11), (18, 13), (23, 16), (28, 11), (27, 21), (23, 17), (17, 20), (9, 20)], (176, 116, 62, 255)).line([(9, 13), (20, 15)], (228, 178, 104, 255)).rect(7, 14, 8, 15, (30, 26, 24, 255))
    ink.oval(18, 19, 23, 24, (232, 204, 92, 255)).line([(8, 23), (13, 25), (16, 23)], (104, 126, 70, 255), 2)
    ink.poly([(38, 10), (50, 7), (54, 14), (41, 18)], (190, 134, 74, 255)).poly([(40, 11), (49, 9), (51, 13), (42, 16)], (234, 210, 162, 255))
    ink.poly([(44, 20), (56, 17), (56, 24)], (236, 196, 92, 255)).line([(44, 21), (56, 25)], (196, 150, 60, 255), 1)
    r = rng(8062)
    for _ in range(9):
        x, y = 9 + r.integers(0, 12), 41 + r.integers(0, 12)
        c = [(188, 74, 58, 255), (132, 66, 92, 255), (222, 150, 70, 255)][int(r.integers(0, 3))]
        ink.oval(x - 3, y - 3, x + 3, y + 3, c).rect(x - 1, y - 2, x, y - 1, (250, 226, 196, 255))
    ink.oval(37, 37, 58, 58, (148, 88, 42, 255))
    for _ in range(12):
        x, y = 41 + r.integers(0, 14), 41 + r.integers(0, 14)
        ink.rect(x, y, x + 2, y + 1, [(220, 178, 112, 255), (110, 128, 70, 255), (196, 92, 56, 255)][int(r.integers(0, 3))])
    a = shaded(ink.array(), 8063, 0.05, False)
    a[a[..., 3] == 0, :3] = (0.7, 0.66, 0.58)
    return a


@tile("preserves", "what stands in jars, 2 x 2: red fruit, green pods, golden roots, small shells and salt")
def _():
    img = solid((90, 70, 50))
    r = rng(8064)
    ink = Ink()
    sets = [((120, 34, 30), [(196, 62, 48), (166, 42, 40), (222, 96, 70)]), ((74, 86, 44), [(132, 150, 78), (106, 126, 62), (160, 172, 96)]),
            ((146, 96, 34), [(222, 164, 70), (198, 132, 48), (238, 192, 104)]), ((170, 160, 140), [(230, 220, 204), (206, 170, 150), (176, 186, 184)])]
    for k, (b, cs) in enumerate(sets):
        x0, y0 = (k % 2) * 32, (k // 2) * 32
        ink.rect(x0, y0, x0 + 31, y0 + 31, b + (255,))
        for _ in range(34):
            x, y = x0 + int(r.integers(0, 28)), y0 + int(r.integers(0, 28))
            c = cs[int(r.integers(0, 3))]
            if k == 1:
                ink.line([(x, y), (min(x + 7, x0 + 31), min(y + 3, y0 + 31))], c + (255,), 2)
            else:
                ink.oval(x, y, min(x + 5, x0 + 31), min(y + 5, y0 + 31), c + (255,)).rect(x + 1, y + 1, x + 2, y + 1, (250, 236, 210, 255))
    paste(img, ink.array(), 0, 0)
    return grain(img, 8065, 0.06)


@tile("labels", "paper labels (alpha), 2 x 2: script with a frame, a drop, a flower, a skull fish")
def _():
    ink = Ink()
    p, k_, r_ = (226, 212, 176, 255), (66, 52, 44, 255), (164, 62, 46, 255)
    for k in range(4):
        x, y = (k % 2) * 32, (k // 2) * 32
        ink.rect(x + 2, y + 5, x + 29, y + 27, p)
        ink.d.rectangle((x + 4, y + 7, x + 27, y + 25), outline=r_ if k in (0, 3) else k_)
        script(ink, x + 7, y + 19, 4, 5, 8066 + k, k_)
    script(ink, 7, 10, 7, 4, 8070, r_)
    ink.poly([(47, 9), (51, 15), (47, 18), (43, 15)], (70, 110, 126, 255))
    ink.oval(13, 41, 19, 47, (206, 150, 60, 255)).line([(16, 46), (16, 50)], (90, 116, 70, 255))
    ink.oval(43, 41, 52, 48, k_).rect(45, 43, 46, 44, p).rect(49, 43, 50, 44, p).line([(46, 49), (49, 49)], k_)
    a = shaded(ink.array(), 8071, 0.06)
    a[a[..., 3] == 0, :3] = (0.86, 0.8, 0.66)
    return a


@tile("stove_front", "an iron stove's face: door with a wheel, ash drawer, cast waves")
def _():
    img = rough((62, 62, 66), 8072, 0.14, 0.1)
    bevel(img, 0, 0, N, N, 1.3, 0.6)
    ink = Ink()
    for x in range(4, 60, 14):
        ink.arc(x, 3, x + 13, 15, 185, 350, W, 2)
    h = ink.array()[..., 3]
    relief(img, h, 0.7)
    rect(img, 9, 14, 55, 44, factor=0.86)
    bevel(img, 9, 14, 55, 44, 1.45, 0.45, 2)
    rect(img, 15, 20, 49, 38, rgb=(26, 22, 22))
    for x in range(18, 48, 6):
        rect(img, x, 20, x + 2, 38, rgb=(74, 72, 74))
    rect(img, 16, 48, 48, 59, factor=0.8)
    bevel(img, 16, 48, 48, 59, 1.4, 0.5)
    ellipse(img, 32, 53, 3, 2, rgb=(168, 132, 74))
    rect(img, 51, 27, 57, 30, rgb=(168, 132, 74))
    for x, y in ((11, 16), (52, 16), (11, 41), (52, 41)):
        rivet(img, x, y, 1.5, 0.5)
    return blend(img, (124, 76, 48), np.clip((soft(8073, 6, 4) - 0.68) * 4, 0, 1) * 0.5)


@tile("fire_window", "the fire seen through a stove's bars (draw it full bright)")
def _():
    f = soft(8074, 4, 4) * 0.7 + 0.6 * (YY / N)
    img = np.ones((N, N, 4))
    for c, t in (((96, 26, 10), 0.0), ((190, 62, 16), 0.42), ((248, 134, 32), 0.62), ((255, 206, 96), 0.82), ((255, 240, 180), 1.02)):
        img[f >= t, :3] = np.array(c) / 255
    for x in range(4, N, 12):
        rect(img, x, 0, x + 4, N, rgb=(42, 26, 22))
        line_v(img, x + 4, 0.7)
    return img


@tile("tiles_blue", "glazed kitchen tiles, white and blue, each a little picture; cracked ones")
def _():
    img = rough((222, 218, 206), 8075, 0.05, 0.03)
    ink = Ink()
    b = (62, 98, 132, 255)
    for j in range(4):
        for i in range(4):
            x, y, k = i * 16, j * 16, (i * 3 + j * 5) % 6
            if k == 0:
                ink.poly([(x + 3, y + 8), (x + 6, y + 5), (x + 10, y + 8), (x + 13, y + 5), (x + 13, y + 11), (x + 10, y + 8), (x + 6, y + 11)], b)
            elif k == 1:
                ink.arc(x + 3, y + 4, x + 12, y + 12, 180, 360, b, 2).line([(x + 3, y + 11), (x + 12, y + 11)], b)
            elif k == 2:
                ink.poly([(x + 7, y + 3), (x + 11, y + 9), (x + 4, y + 9)], b).line([(x + 3, y + 11), (x + 12, y + 11)], b, 2)
            elif k == 3:
                for q in range(4):
                    a = q * math.pi / 2 + 0.78
                    ink.oval(x + 6 + 3 * math.cos(a), y + 6 + 3 * math.sin(a), x + 9 + 3 * math.cos(a), y + 9 + 3 * math.sin(a), b)
            for cx, cy in ((x + 1, y + 1), (x + 13, y + 1), (x + 1, y + 13), (x + 13, y + 13)):
                ink.rect(cx, cy, cx + 1, cy + 1, (112, 142, 164, 255))
    ink.line([(18, 1), (24, 8), (22, 14)], (110, 96, 84, 255)).line([(50, 47), (57, 40), (62, 42)], (110, 96, 84, 255))
    paste(img, ink.array(), 0, 0, 0.9)
    r = rng(8076).random((4, 4))
    mul(img, (0.92 + 0.14 * r)[YY // 16, XX // 16])
    mul(img, np.where((XX % 16 == 15) | (YY % 16 == 15), 0.6, np.where((XX % 16 == 0) | (YY % 16 == 0), 1.08, 1.0)))
    return stain(img, 8077, 0.14)


# --- On the walls -----------------------------------------------------------------------------------


@tile("mirror", "an old mirror: cool grey light, a pale window in it, blind spots at the edge")
def _():
    img = solid((138, 156, 162))
    mul(img, 1.16 - 0.4 * YY[..., None][..., 0] / N)
    rect(img, 14, 10, 30, 34, factor=1.22)
    line_v(img, 22, 0.86, 10, 34)
    line_h(img, 22, 0.86, 14, 30)
    blend(img, (232, 240, 240), np.where(np.abs(XX + YY - 74) < 4, 0.3, np.where(np.abs(XX + YY - 84) < 1.5, 0.25, 0)))
    e = np.minimum(np.minimum(XX, N - 1 - XX), np.minimum(YY, N - 1 - YY)) / 32.0
    blend(img, (64, 58, 52), np.clip((soft(8078, 8, 4) - 0.35 - e * 1.6) * 4, 0, 1) * 0.8)
    return img


@tile("clock_face", "a clock with ten hours and the tide's ring (alpha outside)")
def _():
    ink = Ink()
    ink.oval(0, 0, 63, 63, (128, 92, 56, 255)).oval(4, 4, 59, 59, (226, 214, 184, 255)).oval(18, 18, 45, 45, (120, 156, 160, 255)).oval(20, 20, 43, 43, (226, 214, 184, 255))
    ink.d.pieslice((18, 18, 45, 45), 20, 170, fill=(84, 126, 134, 255))
    ink.oval(23, 23, 40, 40, (226, 214, 184, 255))
    for k in range(10):
        a = k * math.pi / 5 - math.pi / 2
        x, y = 31.5 + 22.5 * math.cos(a), 31.5 + 22.5 * math.sin(a)
        if k % 5 == 0:
            ink.oval(x - 2.5, y - 2.5, x + 2.5, y + 2.5, (160, 60, 44, 255))
        else:
            ink.line([(31.5 + 20 * math.cos(a), 31.5 + 20 * math.sin(a)), (31.5 + 25.5 * math.cos(a), 31.5 + 25.5 * math.sin(a))], (56, 46, 40, 255), 2)
    ink.line([(31, 32), (22, 19)], (36, 30, 28, 255), 3).line([(31, 32), (47, 12)], (36, 30, 28, 255), 2).oval(28, 28, 35, 35, (150, 112, 60, 255), (60, 44, 30, 255))
    return stain(ink.array(), 8079, 0.15)


def sea_scene(ink, x, y, w, h, sky, sea, r):
    ink.rect(x, y, x + w, y + h, sky)
    for k in range(3):
        cx = x + int(r.integers(0, w - 6))
        ink.rect(cx, y + 3 + k * 2, min(cx + 8, x + w), y + 3 + k * 2, tuple(min(255, v + 22) for v in sky[:3]) + (255,))
    ink.rect(x, y + h // 2 + 2, x + w, y + h, sea)
    for k in range(7):
        cx = x + int(r.integers(0, w - 5))
        cy = y + h // 2 + 4 + int(r.integers(0, h // 2 - 4))
        ink.rect(cx, cy, min(cx + 5, x + w), cy, tuple(min(255, v + 30) for v in sea[:3]) + (255,))


@tile("pictures_a", "paintings, 2 x 2: a ship on the old sea, a harbour at dusk, a woman in a scarf, a whale under a boat")
def _():
    ink = Ink()
    r = rng(8080)
    sea_scene(ink, 0, 0, 31, 31, (196, 188, 160, 255), (70, 110, 116, 255), r)
    ink.poly([(6, 19), (25, 19), (22, 24), (9, 24)], (92, 58, 40, 255)).line([(15, 6), (15, 19)], (60, 42, 32, 255)).poly([(16, 7), (24, 17), (16, 17)], (226, 214, 184, 255)).poly([(14, 8), (14, 17), (8, 17)], (206, 190, 156, 255))
    sea_scene(ink, 32, 0, 31, 31, (206, 126, 78, 255), (88, 74, 90, 255), r)
    ink.rect(32, 13, 63, 18, (62, 48, 54, 255))
    for x, h in ((34, 7), (40, 10), (46, 6), (52, 9), (58, 5)):
        ink.rect(x, 18 - h, x + 4, 18, (62, 48, 54, 255)).rect(x + 1, 15, x + 2, 16, (250, 206, 110, 255)).poly([(x - 1, 18 - h), (x + 2, 15 - h), (x + 5, 18 - h)], (52, 40, 46, 255))
    for x in (35, 47, 59):
        ink.rect(x, 21, x + 1, 27, (232, 172, 96, 255))
    ink.rect(0, 32, 31, 63, (74, 88, 82, 255)).poly([(4, 63), (8, 52), (23, 52), (27, 63)], (130, 58, 48, 255)).oval(9, 37, 22, 54, (206, 160, 124, 255))
    ink.poly([(6, 50), (8, 38), (15, 34), (23, 38), (25, 50), (21, 46), (20, 41), (11, 41), (10, 46)], (176, 132, 70, 255)).rect(12, 44, 13, 44, (40, 30, 28, 255)).rect(18, 44, 19, 44, (40, 30, 28, 255)).rect(14, 50, 17, 50, (150, 70, 60, 255))
    ink.rect(32, 32, 63, 63, (48, 84, 96, 255)).rect(32, 32, 63, 39, (184, 192, 176, 255)).poly([(43, 38), (54, 38), (52, 41), (45, 41)], (94, 54, 40, 255))
    ink.poly([(35, 52), (41, 46), (52, 45), (57, 50), (62, 46), (62, 56), (57, 53), (50, 57), (40, 57)], (28, 48, 60, 255)).rect(40, 50, 41, 50, (222, 226, 206, 255))
    return stain(grain(ink.array(), 8081, 0.1), 8082, 0.2)


@tile("pictures_b", "2 x 2: a bowl of shells, a tree of names, a dog-seal, waves in gold")
def _():
    ink = Ink()
    ink.rect(0, 0, 31, 31, (62, 56, 58, 255)).rect(0, 21, 31, 31, (128, 88, 58, 255)).poly([(5, 16), (27, 16), (22, 26), (10, 26)], (92, 128, 132, 255))
    for x, y, c in ((8, 13, (222, 176, 150, 255)), (14, 11, (230, 220, 196, 255)), (20, 13, (196, 128, 104, 255))):
        ink.oval(x - 3, y - 3, x + 4, y + 4, c).line([(x, y - 3), (x, y + 3)], (120, 84, 70, 255))
    ink.rect(32, 0, 63, 31, (214, 202, 170, 255)).line([(47, 30), (47, 14)], (82, 58, 42, 255), 3)
    for a in (-2.5, -2.0, -1.57, -1.1, -0.6):
        x, y = 47 + 11 * math.cos(a), 15 + 10 * math.sin(a)
        ink.line([(47, 17), (x, y)], (82, 58, 42, 255), 1).rect(x - 3, y - 2, x + 3, y + 1, (150, 80, 56, 255))
    ink.rect(0, 32, 31, 63, (150, 162, 150, 255)).oval(6, 44, 26, 60, (92, 86, 84, 255)).oval(11, 35, 23, 48, (108, 100, 96, 255)).rect(14, 40, 14, 41, (20, 18, 20, 255)).rect(19, 40, 19, 41, (20, 18, 20, 255)).oval(15, 43, 18, 45, (34, 30, 30, 255)).line([(10, 45), (4, 44)], (220, 214, 200, 255)).line([(23, 45), (29, 44)], (220, 214, 200, 255))
    ink.rect(32, 32, 63, 63, (38, 54, 68, 255))
    for k in range(4):
        ink.arc(30 + k * 9, 40 + (k % 2) * 6, 44 + k * 9, 54 + (k % 2) * 6, 180, 350, (206, 164, 84, 255), 2)
    ink.oval(50, 35, 57, 42, (226, 194, 120, 255))
    return stain(grain(ink.array(), 8083, 0.1), 8084, 0.2)


@tile("drawings", "children's drawings on paper, 2 x 2: a boat with people, a house with a lamp, a fish with legs, the family")
def _():
    ink = Ink()
    p = (232, 224, 204, 255)
    c = [(178, 62, 52, 255), (58, 98, 142, 255), (74, 132, 86, 255), (222, 160, 56, 255), (58, 50, 54, 255), (150, 84, 134, 255)]
    for k in range(4):
        x, y = (k % 2) * 32, (k // 2) * 32
        ink.rect(x, y, x + 31, y + 31, tuple(int(v * (0.94 + 0.03 * k)) for v in p[:3]) + (255,)).line([(x, y + 31), (x + 31, y + 31)], (150, 140, 120, 255)).line([(x + 31, y), (x + 31, y + 31)], (170, 160, 140, 255))

    def man(x, y, col, s=1):
        ink.d.ellipse((x - 2 * s, y - 4 * s, x + 2 * s, y), outline=c[4]).line((x, y, x, y + 6 * s), fill=col, width=1)
        return None
    for x, y, col, s in ((9, 12, c[0], 1), (15, 10, c[1], 1), (21, 13, c[2], 1)):
        ink.d.ellipse((x - 2, y - 4, x + 2, y), outline=c[4])
        ink.d.line((x, y, x, y + 7), fill=col)
        ink.d.line((x - 3, y + 3, x + 3, y + 3), fill=col)
    ink.line([(4, 19), (27, 18), (23, 24), (8, 25), (4, 19)], c[0], 2)
    for x in range(1, 30, 6):
        ink.line([(x, 28), (x + 3, 26), (x + 6, 28)], c[1])
    ink.line([(38, 28), (38, 15), (47, 7), (56, 15), (56, 28), (38, 28)], c[0], 1).rect(45, 20, 49, 28, c[1]).oval(41, 16, 44, 19, c[3])
    ink.line([(60, 28), (60, 12)], c[4]).oval(57, 7, 62, 12, c[3])
    for a in range(5):
        ink.line([(59, 9), (59 + 5 * math.cos(a * 1.25 + 2.2), 9 + 5 * math.sin(a * 1.25 + 2.2))], c[3])
    ink.d.ellipse((5, 42, 23, 53), outline=c[2], width=2)
    ink.line([(23, 47), (29, 42), (29, 52), (23, 47)], c[2], 1).rect(9, 46, 10, 47, c[4]).line([(10, 53), (9, 59), (7, 59)], c[5]).line([(17, 53), (18, 59), (20, 59)], c[5]).line([(8, 50), (12, 50)], c[0])
    for x, h, col in ((38, 12, c[1]), (46, 13, c[0]), (53, 7, c[3]), (59, 5, c[5])):
        y = 58 - h
        ink.d.ellipse((x - 2, y - 5, x + 2, y - 1), outline=c[4])
        ink.poly([(x, y - 1), (x + 3, y + h - 4), (x - 3, y + h - 4)], col)
        ink.line([(x - 1, y + h - 4), (x - 1, y + h)], c[4]).line([(x + 1, y + h - 4), (x + 1, y + h)], c[4])
        ink.line([(x - 4, y + 3), (x + 4, y + 3)], col)
    return grain(ink.array(), 8085, 0.05)


@tile("photos", "small framed photographs, brown, 2 x 2: a couple, a crew before a boat, a child, an old man")
def _():
    img = rough((196, 168, 126), 8086, 0.1, 0.05)
    ink = Ink()
    d, m, l = (70, 50, 38, 255), (124, 94, 66, 255), (222, 198, 158, 255)

    def person(x, y, s, coat, hat=False):
        ink.poly([(x - 4 * s, y + 14 * s), (x - 3 * s, y + 5 * s), (x + 3 * s, y + 5 * s), (x + 4 * s, y + 14 * s)], coat).oval(x - 2 * s, y - 1 * s, x + 2 * s, y + 5 * s, l).rect(x - 2 * s, y - 2 * s, x + 2 * s, y, d if not hat else m)
        if hat:
            ink.rect(x - 3 * s, y, x + 3 * s, y + 0.5 * s, d)
    person(11, 12, 1.4, d)
    person(20, 14, 1.3, m)
    ink.poly([(34, 20), (62, 17), (58, 27), (38, 28)], m)
    for x, c in ((38, d), (44, m), (50, d), (57, d)):
        person(x, 12, 0.9, c, x == 44)
    person(16, 44, 1.5, l)
    ink.oval(12, 40, 20, 46, d)
    person(47, 40, 1.7, d, True)
    ink.poly([(44, 48), (50, 48), (47, 54)], l)
    paste(img, ink.array(), 0, 0)
    for k in (0, 32):
        bevel(img, k, 0, k + 32, 32, 0.45, 0.4, 2)
        bevel(img, k, 32, k + 32, 64, 0.45, 0.4, 2)
    return stain(img, 8087, 0.2)


@tile("map_big", "a wall map: the basin, places, courses in thread, notes")
def _():
    img = rough((206, 190, 152), 8088, 0.07, 0.05)
    f = soft(8089, 2, 4)
    for lv, c in ((0.0, (150, 166, 158)), (0.36, (178, 180, 156)), (0.52, (206, 190, 152)), (0.7, (180, 150, 106))):
        img[f >= lv, :3] = (rough(c, 8090, 0.05, 0.05))[f >= lv, :3]
        m = f >= lv
        e = (m ^ np.roll(m, 1, 0)) | (m ^ np.roll(m, 1, 1))
        img[e, :3] *= 0.6
    ink = Ink()
    pins = [(12, 14), (30, 22), (48, 12), (40, 42), (18, 48), (55, 52)]
    for a, b in ((0, 1), (1, 3), (3, 5), (1, 2), (3, 4)):
        ink.line([pins[a], pins[b]], (176, 52, 42, 255))
    for k, (x, y) in enumerate(pins):
        ink.oval(x - 1, y - 1, x + 2, y + 2, (222, 180, 72, 255) if k % 2 else (52, 84, 120, 255))
        script(ink, x + 3, y - 5, 4, 3, 8091 + k, (52, 42, 36, 255), 1)
    ink.rect(44, 24, 58, 34, (232, 224, 196, 255))
    script(ink, 46, 26, 3, 4, 8100, (52, 42, 36, 255), 1)
    script(ink, 46, 30, 3, 3, 8101, (52, 42, 36, 255), 1)
    paste(img, ink.array(), 0, 0)
    for x in (21, 42):
        line_v(img, x, 0.82)
    line_h(img, 31, 0.82)
    return stain(img, 8102, 0.2)


# --- Things ----------------------------------------------------------------------------------------------


@tile("radio", "a radio's front: speaker cloth, a scale, three knobs")
def _():
    img = board((116, 76, 50), 8103, 0.14, 0)
    bevel(img, 0, 0, N, N, 1.25, 0.55, 2)
    rect(img, 6, 6, 40, 42, rgb=(168, 140, 92))
    mul(img, np.where((XX >= 6) & (XX < 40) & (YY >= 6) & (YY < 42), 0.78 + 0.34 * ((XX // 2 + YY // 2) % 2), 1.0))
    for x in (14, 23, 32):
        rect(img, x, 6, x + 2, 42, rgb=(92, 58, 38))
    bevel(img, 5, 5, 41, 43, 0.5, 1.3)
    rect(img, 6, 47, 58, 57, rgb=(240, 208, 130))
    ink = Ink()
    for x in range(8, 57, 4):
        ink.line([(x, 47), (x, 50 if x % 8 else 52)], (70, 50, 36, 255))
    ink.line([(37, 47), (37, 57)], (196, 50, 36, 255))
    script(ink, 9, 53, 3, 9, 8104, (70, 50, 36, 255), 1)
    for y in (12, 25, 37):
        ink.oval(45, y - 5, 56, y + 6, (46, 34, 28, 255)).oval(46, y - 5, 55, y + 4, (206, 180, 132, 255)).line([(50, y - 1), (53, y - 4)], (70, 50, 36, 255), 2)
    paste(img, ink.array(), 0, 0)
    return stain(img, 8105, 0.15)


@tile("holo_top", "the top of a small holo table: rings, contacts, a lens")
def _():
    img = rough((70, 78, 82), 8106, 0.1, 0.06)
    d = np.hypot(XX - 31.5, YY - 31.5)
    for r0, r1, c in ((28, 31, (110, 118, 120)), (22, 23.5, (74, 206, 200)), (13, 14.2, (74, 206, 200)), (0, 7, (180, 244, 238)), (7, 9, (40, 46, 50))):
        img[(d >= r0) & (d < r1), :3] = np.array(c) / 255
    a = np.arctan2(YY - 31.5, XX - 31.5)
    m = (d > 24) & (d < 27) & (np.sin(a * 12) > 0.3)
    img[m, :3] = np.array((196, 150, 74)) / 255
    return stain(img, 8107, 0.2)


@tile("holo_map", "a hologram: hills and courses in lines of light (alpha, unlit)")
def _():
    img = clear()
    f = soft(8108, 3, 4)
    a = np.zeros((N, N))
    for lv in np.arange(0.15, 1.0, 0.11):
        m = f > lv
        e = (m ^ np.roll(m, 1, 0)) | (m ^ np.roll(m, 1, 1))
        a = np.maximum(a, e * (0.35 + 0.65 * lv))
    a = np.maximum(a, ((XX % 16 == 0) | (YY % 16 == 0)) * 0.22)
    d = np.hypot(XX - 31.5, YY - 31.5)
    a *= np.clip((31 - d) / 6, 0, 1)
    img[..., :3] = np.array((130, 240, 232)) / 255
    img[..., 3] = a
    for x, y in ((22, 26), (40, 36), (34, 18)):
        ellipse(img, x, y, 2, 2, rgb=(255, 190, 110))
        img[y - 1:y + 2, x - 1:x + 2, 3] = 1
    return img


@tile("lute_face", "an instrument's front: pale wood, rosette, strings along v")
def _():
    img = board((206, 164, 104), 8109, 0.1, 0)
    img = np.rot90(img, 1).copy()
    d = np.hypot(XX - 31.5, YY - 26)
    for r0, r1, c in ((0, 9, (34, 24, 20)), (9, 10.5, (226, 196, 130)), (10.5, 12, (96, 56, 36)), (12, 13, (226, 196, 130))):
        img[(d >= r0) & (d < r1), :3] = np.array(c) / 255
    a = np.arctan2(YY - 26, XX - 31.5)
    img[(d < 9) & (np.abs(np.sin(a * 3)) < 0.25), :3] = np.array((150, 106, 62)) / 255
    rect(img, 16, 52, 48, 56, rgb=(70, 42, 30))
    for x in (22, 26, 30, 34, 38, 42):
        rect(img, x, 0, x + 1, 54, rgb=(232, 224, 196))
        line_v(img, x + 1, 0.72, 0, 54)
    return stain(img, 8110, 0.12)


@tile("drum_skin", "a drum's skin (alpha outside): stained in the middle, painted ring")
def _():
    d = np.hypot(XX - 31.5, YY - 31.5)
    img = rough((222, 204, 168), 8111, 0.1, 0.05)
    blend(img, (150, 118, 80), np.exp(-(d / 13.0) ** 2) * 0.5)
    a = np.arctan2(YY - 31.5, XX - 31.5)
    img[(d > 23) & (d < 25), :3] = np.array((160, 70, 52)) / 255
    img[(d > 25) & (d < 28) & (np.sin(a * 14) > 0), :3] = np.array((66, 100, 112)) / 255
    img[d > 31.5, 3] = 0
    return img


@tile("keys", "keys of an instrument: white and black, worn (the player's side below)")
def _():
    img = rough((230, 222, 200), 8112, 0.05, 0.03)
    for x in range(0, N, 8):
        line_v(img, x, 0.45)
        line_v(img, x + 1, 1.05)
    for k in range(8):
        if k % 4 != 3:
            rect(img, k * 8 + 6, 0, k * 8 + 11, 36, rgb=(38, 34, 36))
            line_v(img, min(63, k * 8 + 7), 1.9, 1, 33)
    line_h(img, 63, 0.6)
    line_h(img, 62, 0.8)
    return stain(img, 8113, 0.2)


@tile("bellows", "folds of an accordion's bellows (run along v), red with golden corners")
def _():
    img = solid((140, 52, 44))
    mul(img, np.array([0.45, 0.8, 1.15, 1.2, 1.0, 0.7])[XX % 6])
    m = (YY < 5) | (YY > 58)
    blend(img, (196, 156, 84), np.where(m & (XX % 6 > 0), 0.85, 0))
    return grain(img, 8114, 0.08)


@tile("blocks", "toy blocks' faces, 2 x 2 on colours: fish, star, boat, moon")
def _():
    ink = Ink()
    bg = [(188, 76, 58, 255), (72, 118, 138, 255), (214, 166, 72, 255), (94, 130, 88, 255)]
    p = (240, 228, 200, 255)
    for k in range(4):
        x, y = (k % 2) * 32, (k // 2) * 32
        ink.rect(x, y, x + 31, y + 31, (186, 146, 96, 255)).rect(x + 3, y + 3, x + 28, y + 28, bg[k])
    ink.poly([(6, 16), (13, 10), (20, 16), (25, 11), (25, 21), (20, 16), (13, 22)], p)
    pts = []
    for q in range(10):
        a = -math.pi / 2 + q * math.pi / 5
        r_ = 10 if q % 2 == 0 else 4.5
        pts.append((47.5 + r_ * math.cos(a), 16 + r_ * math.sin(a)))
    ink.poly(pts, p)
    ink.poly([(7, 52), (25, 52), (21, 58), (11, 58)], p).line([(15, 38), (15, 52)], p, 2).poly([(17, 39), (24, 50), (17, 50)], p)
    ink.oval(39, 38, 57, 56, p).oval(45, 36, 61, 52, bg[3])
    img = chipped(ink.array(), 8115, 0.12, (196, 158, 108), 0.0, 1.1, 10)
    return grain(img, 8116, 0.07)


@tile("doll_face", "a rag doll's face: button eyes, stitched smile, cheeks")
def _():
    img = cloth((222, 188, 148), 8117, 0.08, 0.04, 0.06)
    ink = Ink()
    for x in (21, 42):
        ink.oval(x - 5, 22, x + 5, 32, (48, 42, 46, 255)).rect(x - 2, 25, x - 1, 26, (222, 214, 196, 255)).rect(x + 1, 28, x + 2, 29, (222, 214, 196, 255))
    ink.arc(20, 26, 43, 50, 25, 155, (150, 54, 44, 255), 2)
    for x in range(24, 42, 5):
        ink.line([(x, 45), (x, 50)], (150, 54, 44, 255))
    ink.oval(11, 34, 19, 41, (214, 128, 100, 255)).oval(44, 34, 52, 41, (214, 128, 100, 255))
    return paste(img, ink.array(), 0, 0, 0.92)


@tile("yarn", "a ball of wool, light (tint it)")
def _():
    img = solid((216, 208, 194))
    b, s, who = cells(8118, 7)
    ang = rng(8119).random(7) * np.pi
    t = XX * np.cos(ang[who]) + YY * np.sin(ang[who])
    return mul(img, steps(0.82 + 0.3 * (np.sin(t * 1.7) > 0) - 0.14 * (s - b < 2)))


@tile("medic", "the medic's furniture: white metal, a teal band, the drop sign")
def _():
    img = rough((224, 226, 222), 8120, 0.05, 0.03)
    bevel(img, 0, 0, N, N, 1.08, 0.68, 2)
    rect(img, 2, 44, 62, 50, rgb=(86, 146, 142))
    ink = Ink()
    ink.poly([(32, 10), (42, 26), (32, 34), (22, 26)], (178, 70, 56, 255)).oval(23, 18, 41, 35, (178, 70, 56, 255)).rect(30, 20, 33, 31, W).rect(26, 24, 37, 27, W)
    paste(img, ink.array(), 0, 0)
    for x, y in ((4, 4), (58, 4), (4, 58), (58, 58)):
        rivet(img, x, y, 1.1, 0.6)
    img = chipped(img, 8121, 0.08, (128, 108, 92), 0.2, 1.05, 11)
    return stain(img, 8122, 0.12)


@tile("vitals", "a small medical screen: heart's line, bars, script (draw it full bright)")
def _():
    img = solid((16, 40, 44))
    ink = Ink()
    g = (110, 240, 196, 255)
    ink.line([(2, 24), (14, 24), (18, 20), (22, 24), (26, 24), (29, 8), (33, 40), (37, 24), (48, 24), (52, 20), (56, 24), (62, 24)], g, 2)
    for k, h in enumerate((8, 12, 7, 14, 10)):
        ink.rect(5 + k * 6, 60 - h, 8 + k * 6, 60, (240, 176, 90, 255))
    script(ink, 38, 46, 5, 4, 8123, g)
    script(ink, 38, 54, 5, 4, 8124, (220, 236, 230, 255))
    paste(img, ink.array(), 0, 0)
    mul(img, np.where(YY % 3 == 2, 0.86, 1.0))
    return img


@tile("phials", "a cabinet's shelves with phials, tins and bandages, two rows")
def _():
    img = solid((60, 74, 76))
    r = rng(8125)
    for row in range(2):
        base = row * 32 + 29
        rect(img, 0, base, N, base + 3, rgb=(206, 210, 206))
        rect(img, 0, base + 2, N, base + 3, factor=0.6)
        x = 2
        while x < N - 6:
            k = int(r.integers(0, 4))
            if k == 0:
                h, w = int(r.integers(12, 20)), 6
                c = [(150, 84, 42), (72, 118, 122), (206, 214, 206)][int(r.integers(0, 3))]
                rect(img, x, base - h, x + w, base, rgb=c)
                rect(img, x + 1, base - h - 4, x + w - 1, base - h, rgb=(216, 206, 186))
                line_v(img, x + 1, 1.4, base - h, base)
                rect(img, x + 1, base - h // 2 - 2, x + w - 1, base - h // 2 + 3, rgb=(232, 224, 198))
            elif k == 1:
                w = 10
                rect(img, x, base - 8, x + w, base, rgb=(178, 70, 56))
                rect(img, x + 4, base - 7, x + 6, base - 1, rgb=(236, 230, 218))
                rect(img, x + 2, base - 5, x + 8, base - 3, rgb=(236, 230, 218))
            elif k == 2:
                w = 8
                for q in range(2):
                    ellipse(img, x + 4, base - 4 - q * 7, 4, 3, rgb=(230, 224, 208))
                    ellipse(img, x + 4, base - 4 - q * 7, 1, 1, rgb=(150, 140, 124))
            else:
                w, h = 4, 14
                rect(img, x, base - h, x + w, base, rgb=(170, 206, 198))
                rect(img, x, base - h // 2, x + w, base, rgb=[(196, 90, 70), (222, 176, 78), (96, 146, 172)][int(r.integers(0, 3))])
                line_v(img, x, 1.4, base - h, base)
            x += w + int(r.integers(1, 4))
    return grain(img, 8126, 0.05)


@tile("droid", "a droid's plates, light (tint it): seams, a socket, bare wires, an old number")
def _():
    img = rough((206, 206, 200), 8127, 0.07, 0.05)
    bevel(img, 2, 2, 38, 30, 1.14, 0.58)
    bevel(img, 40, 2, 62, 44, 1.14, 0.58)
    bevel(img, 2, 32, 38, 62, 1.14, 0.58)
    ellipse(img, 51, 54, 7, 7, rgb=(52, 54, 58))
    ellipse(img, 51, 54, 4, 4, rgb=(132, 136, 136))
    rect(img, 8, 38, 32, 56, rgb=(38, 38, 42))
    for k, c in enumerate(((186, 66, 50), (214, 168, 70), (82, 128, 150), (196, 190, 176))):
        for x in range(8, 32):
            y = 41 + k * 4 + int(1.6 * math.sin(x * 0.5 + k))
            img[y:y + 2, x, :3] = np.array(c) / 255
    rect(img, 6, 6, 18, 12, rgb=(178, 78, 56))
    ink = Ink()
    script(ink, 6, 17, 8, 5, 8128, (70, 74, 78, 255))
    paste(img, ink.array(), 0, 0)
    for y in range(8, 40, 5):
        rect(img, 45, y, 58, y + 2, factor=0.5)
    img = chipped(img, 8129, 0.15, (118, 106, 94), base=9)
    return stain(img, 8130, 0.3)


@tile("wax", "candle wax, run and set (tint it)")
def _():
    img = rough((234, 222, 190), 8131, 0.05, 0.02, 4)
    r = rng(8132)
    for _ in range(12):
        x, y, l = int(r.integers(0, N)), int(r.integers(-10, 30)), int(r.integers(14, 44))
        for i in range(l):
            yy = y + i
            if 0 <= yy < N:
                img[yy, x % N, :3] = np.clip(img[yy, x % N, :3] * 1.1, 0, 1)
                img[yy, (x + 1) % N, :3] = np.clip(img[yy, (x + 1) % N, :3] * 1.04, 0, 1)
                img[yy, (x + 2) % N, :3] *= 0.84
    return img


@tile("inlay", "dark wood inlaid with shell and gold: rays, a lamp, waves")
def _():
    img = board((74, 50, 40), 8133, 0.16, 0)
    ink = Ink()
    g, p = (212, 168, 86, 255), (226, 220, 206, 255)
    for k in range(9):
        a = math.pi + k * math.pi / 8
        ink.line([(31.5 + 13 * math.cos(a), 34 + 13 * math.sin(a)), (31.5 + 27 * math.cos(a), 34 + 27 * math.sin(a))], g if k % 2 else p, 1)
    ink.poly([(26, 34), (28, 22), (35, 22), (37, 34)], p).rect(27, 18, 36, 21, g).rect(25, 35, 38, 37, g).poly([(30, 32), (31.5, 25), (34, 32)], (226, 130, 60, 255))
    for x in range(-4, N, 12):
        ink.arc(x, 44, x + 12, 56, 180, 350, p, 1).arc(x + 6, 50, x + 18, 62, 180, 350, g, 1)
    ink.d.rectangle((1, 1, 62, 62), outline=g)
    paste(img, ink.array(), 0, 0, 0.92)
    return stain(img, 8134, 0.2)


@tile("bottles", "a bar's back row: bottles of all kinds against a warm wall")
def _():
    img = solid((96, 58, 36))
    mul(img, 1.15 - 0.4 * np.abs(YY - 34) / 34)
    r = rng(8135)
    cs = [(64, 104, 74), (150, 84, 36), (108, 40, 36), (176, 196, 186), (62, 88, 112), (196, 152, 70)]
    x = 1
    while x < N - 6:
        w, h, c = int(r.integers(6, 11)), int(r.integers(26, 42)), cs[int(r.integers(0, 6))]
        base = 60
        neck = max(2, w // 3)
        cx = x + w // 2
        rect(img, x, base - h, x + w, base, rgb=c)
        rect(img, cx - neck // 2, base - h - 12, cx - neck // 2 + neck, base - h, rgb=c)
        rect(img, cx - neck // 2, base - h - 15, cx - neck // 2 + neck, base - h - 12, rgb=(206, 170, 110))
        line_v(img, x + 1, 1.7, base - h + 1, base - 1)
        line_v(img, x + w - 1, 0.55, base - h, base)
        y = base - h + h // 3
        rect(img, x, y, x + w, y + h // 3, rgb=(228, 214, 178) if r.random() < 0.7 else (150, 60, 46))
        rect(img, x + 2, y + 3, x + w - 2, y + 4, rgb=(84, 62, 48))
        rect(img, x + 2, y + 6, x + w - 3, y + 7, rgb=(84, 62, 48))
        x += w + int(r.integers(1, 3))
    rect(img, 0, 60, N, N, rgb=(70, 44, 30))
    return grain(img, 8136, 0.05)
