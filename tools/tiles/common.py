"""Phase 34: tiles of the props used everywhere (crates, lamps, pipes, signs, plants, bones)."""
from gen_interior_textures import *
from paintkit import *

# --- Wood --------------------------------------------------------------------------------------


@tile("wood_grey", "driftwood planks, silver, the grain along u, four boards")
def _():
    return planks((168, 152, 130), 6001, 4)


@tile("board_grey", "one silver board, the grain along u")
def _():
    return board((172, 156, 134), 6002, 0.2, 2)


@tile("wood_tar", "boat timber: tarred planks, five boards")
def _():
    img = planks((86, 96, 92), 6003, 4, 0.22, 0.36)
    return stain(img, 6004, 0.3)


@tile("board_brown", "one warm brown board, the grain along u")
def _():
    return board((136, 101, 70), 6005, 0.2, 2)


@tile("wood_brown", "warm brown planks, the grain along u, four boards")
def _():
    return planks((132, 98, 68), 6006, 4, 0.18, 0.4, 0.16)


@tile("wood_end", "sawn end of a beam: rings and cracks")
def _():
    img = solid((160, 138, 108))
    d = np.hypot(XX - 27, (YY - 34) * 1.1) + (soft(6007, 4, 2) - 0.5) * 6
    f = 1.0 + 0.13 * np.sin(d * 1.15) + (px(6008) - 0.5) * 0.12
    mul(img, steps(f))
    ink = Ink()
    for a in (0.3, 1.9, 3.3, 5.0):
        ink.line([(27, 34), (27 + 26 * math.cos(a), 34 + 24 * math.sin(a))], (60, 44, 30, 255))
    paste(img, ink.array(), 0, 0, 0.75)
    for k in range(3):
        rect(img, k, k, N - k, k + 1, factor=0.8)
        rect(img, k, N - k - 1, N - k, N - k, factor=0.75)
        rect(img, k, k, k + 1, N - k, factor=0.8)
        rect(img, N - k - 1, k, N - k, N - k, factor=0.75)
    return img


@tile("staves", "barrel staves, the grain along u, six of them, no joints")
def _():
    img = board((166, 144, 114), 6200, 0.2, 2)
    r = rng(6201)
    f = np.ones((N, N))
    for k in range(6):
        y0, y1 = k * N // 6, (k + 1) * N // 6
        f[y0:y1] *= 0.9 + 0.2 * r.random()
        f[y0] *= 1.14
        f[y1 - 1] *= 0.45
    return mul(img, f)


@tile("wood_painted", "planks with old light paint flaking off (tint it)")
def _():
    img = planks((226, 224, 216), 6009, 4, 0.07, 0.5, 0.05)
    return chipped(img, 6010, 0.335, planks((150, 134, 114), 6009, 4, 0.16, 0.5), 0.06, base=15, rim=1.12)


@tile("wood_sign", "smooth painted boards for signs, a little worn (tint it)")
def _():
    img = planks((230, 228, 220), 6202, 4, 0.05, 0.62, 0.04, False)
    return chipped(img, 6203, 0.2, planks((126, 112, 94), 6202, 4, 0.2, 0.5), 0.55, base=10)


# --- Metal -------------------------------------------------------------------------------------


@tile("iron", "dark cast iron, pitted, worn at places")
def _():
    img = rough((66, 68, 72), 6011, 0.16, 0.16)
    img = blend(img, (120, 74, 46), np.clip((soft(6012, 6, 4) - 0.68) * 4, 0, 1) * 0.7)
    return scratches(img, 6013, 14, 1.3, 9)


@tile("rust", "iron eaten by salt: rust in all its colours")
def _():
    img = rough((142, 80, 44), 6014, 0.3, 0.2, 6)
    blend(img, (84, 44, 30), np.clip((soft(6015, 5, 4) - 0.52) * 4, 0, 1) * 0.8)
    blend(img, (204, 126, 66), np.clip((soft(6016, 8, 3) - 0.66) * 5, 0, 1) * 0.6)
    pits = px(6017, 2) > 0.93
    return mul(img, np.where(pits, 0.6, 1.0))


@tile("steel", "bare worn steel, scratched, with a breath of rust")
def _():
    img = rough((148, 152, 156), 6018, 0.1, 0.07)
    img = blend(img, (140, 92, 62), np.clip((soft(6019, 6, 4) - 0.72) * 5, 0, 1) * 0.6)
    img = scratches(img, 6020, 26, 1.2, 14)
    return scratches(img, 6021, 14, 0.8, 9)


@tile("paint", "painted sheet metal, nearly white (tint it): chips, scratches")
def _():
    img = rough((232, 230, 224), 6022, 0.05, 0.05)
    img = chipped(img, 6023, 0.2, (104, 74, 56), base=9)
    return scratches(img, 6024, 9, 0.82, 12)


@tile("paint_panel", "the same with seams, rivets, a hatch and streaks (tint it)")
def _():
    img = rough((228, 226, 220), 6025, 0.05, 0.05)
    for y in (0, 40):
        seam(img, 0, y, N, y, 0.55)
    seam(img, 30, 0, 30, 40, 0.6)
    seam(img, 46, 40, 46, N, 0.6)
    for x in range(4, N, 8):
        for y in (4, 36, 44, 60):
            rivet(img, x, y, 1.12, 0.6)
    bevel(img, 36, 10, 58, 30, 1.1, 0.68)
    rect(img, 53, 18, 55, 23, factor=0.5)
    img = chipped(img, 6026, 0.2, (108, 76, 56), base=10)
    return runs(img, 6027, 8, strength=0.45)


@tile("corrugated", "corrugated sheet, the folds running down (tint it)")
def _():
    img = rough((214, 212, 206), 6028, 0.07, 0.06)
    mul(img, 0.86 + 0.24 * np.sin((XX + 0.5) * 2 * np.pi / 8))
    img = chipped(img, 6029, 0.2, (122, 72, 46), base=9)
    return runs(img, 6030, 12, strength=0.5)


@tile("hazard", "worn warning stripes, black and yellow")
def _():
    img = rough((206, 160, 46), 6031, 0.1, 0.08)
    img[((XX + YY) // 11) % 2 == 0, :3] = rough((44, 42, 42), 6032, 0.2, 0.12)[((XX + YY) // 11) % 2 == 0, :3]
    return chipped(img, 6033, 0.3, (128, 116, 104))


@tile("grate", "steel grating with holes")
def _():
    img = rough((112, 108, 104), 6034, 0.2, 0.14)
    img = blend(img, (136, 80, 48), np.clip((soft(6035, 5, 4) - 0.55) * 4, 0, 1) * 0.7)
    hole = (XX % 8 >= 2) & (YY % 16 >= 3)
    edge = (XX % 8 == 1) | (YY % 16 == 2)
    mul(img, np.where(edge, 0.62, 1.0))
    img[hole, 3] = 0.0
    return img


@tile("louvre", "a vent's slats in a frame (tint it)")
def _():
    img = rough((186, 186, 182), 6036, 0.08, 0.08)
    rect(img, 6, 6, 58, 58, factor=0.45)
    for y in range(8, 56, 8):
        rect(img, 7, y, 57, y + 5, rgb=(168, 168, 164))
        line_h(img, y, 1.2, 7, 57)
        line_h(img, y + 4, 0.66, 7, 57)
    bevel(img, 0, 0, N, N, 1.15, 0.66, 2)
    for x, y in ((2, 2), (60, 2), (2, 60), (60, 60)):
        rivet(img, x, y, 1.25, 0.5)
    img = grain(img, 6037, 0.08)
    img = chipped(img, 6038, 0.2, (116, 76, 52))
    return runs(img, 6039, 7, strength=0.5)


@tile("machine", "a machine's face: housings, pipes, a hatch, dirt")
def _():
    img = rough((116, 118, 116), 6040, 0.14, 0.1)
    for (x0, y0, x1, y1) in ((2, 2, 36, 26), (40, 2, 62, 40), (2, 30, 20, 62), (24, 30, 36, 62), (40, 44, 62, 62)):
        rect(img, x0, y0, x1, y1, factor=0.9 + 0.2 * rng(x0 * y1).random())
        bevel(img, x0, y0, x1, y1, 1.25, 0.6)
    for x in range(6, 32, 4):
        rect(img, x, 7, x + 2, 21, factor=0.5)
    for k in range(4):
        rect(img, 43 + k * 5, 6, 46 + k * 5, 36, rgb=(150, 92, 58) if k % 2 else (92, 94, 96))
        line_v(img, 43 + k * 5, 1.3, 6, 36)
    ellipse(img, 11, 46, 7, 7, factor=0.55)
    ellipse(img, 11, 46, 4, 4, factor=1.7)
    for y in range(34, 60, 5):
        rect(img, 27, y, 33, y + 2, factor=0.55)
    rect(img, 44, 49, 58, 57, factor=0.6)
    rect(img, 45, 50, 57, 52, rgb=(178, 146, 60))
    img = grain(img, 6041, 0.1)
    img = stain(img, 6042, 0.5)
    return runs(img, 6043, 8, (60, 44, 34), 0.55)


@tile("gauges", "four dials: 2 x 2")
def _():
    img = rough((70, 72, 74), 6044, 0.12, 0.1)
    for k, (cx, cy, a) in enumerate(((15.5, 15.5, 2.2), (47.5, 15.5, 4.4), (15.5, 47.5, 5.6), (47.5, 47.5, 3.4))):
        ink = Ink()
        ink.oval(cx - 14, cy - 14, cx + 14, cy + 14, (150, 124, 72, 255)).oval(cx - 12, cy - 12, cx + 12, cy + 12, (222, 214, 190, 255))
        if k in (1, 2):
            ink.arc(cx - 10, cy - 10, cx + 10, cy + 10, 300, 40, (196, 60, 40, 255), 3)
        for t in range(9):
            b = 2.4 + t * 0.58
            ink.line([(cx + 9 * math.cos(b), cy + 9 * math.sin(b)), (cx + 11 * math.cos(b), cy + 11 * math.sin(b))], (50, 46, 42, 255))
        ink.line([(cx, cy), (cx + 9 * math.cos(a), cy + 9 * math.sin(a))], (40, 34, 32, 255), 2)
        ink.oval(cx - 2, cy - 2, cx + 2, cy + 2, (40, 34, 32, 255))
        ink.arc(cx - 11, cy - 11, cx + 11, cy + 11, 190, 260, (255, 255, 250, 255), 1)
        paste(img, ink.array(), 0, 0)
    return stain(img, 6045, 0.22)


@tile("switches", "a panel of switches, lamps and labels")
def _():
    img = rough((92, 98, 98), 6046, 0.1, 0.08)
    bevel(img, 1, 1, 63, 63, 1.2, 0.6)
    r = rng(6047)
    for y in range(6, 34, 9):
        for x in range(6, 58, 9):
            c = [(196, 64, 48), (206, 170, 70), (84, 150, 120), (52, 54, 58)][int(r.integers(0, 4))]
            rect(img, x, y, x + 6, y + 6, rgb=(40, 42, 44))
            rect(img, x + 1, y + (1 if r.random() < 0.5 else 3), x + 5, y + (3 if r.random() < 0.5 else 5), rgb=c)
    rect(img, 6, 38, 34, 58, rgb=(24, 32, 34))
    ink = Ink()
    for k in range(3):
        script(ink, 8, 41 + k * 6, 4, 5, 6048 + k, (96, 206, 190, 255))
    for k in range(3):
        ink.oval(39, 38 + k * 7, 44, 43 + k * 7, (54, 46, 38, 255)).oval(40, 39 + k * 7, 43, 42 + k * 7, (232, 160, 70, 255) if k != 1 else (110, 62, 40, 255))
        script(ink, 47, 39 + k * 7, 4, 3, 6060 + k, (214, 206, 180, 255))
    paste(img, ink.array(), 0, 0)
    return stain(img, 6049, 0.25)


@tile("pipe", "a pipe's skin, bands across it (tint it), the pipe along v")
def _():
    img = rough((198, 194, 186), 6050, 0.12, 0.08)
    for y in (10, 42):
        rect(img, 0, y, N, y + 5, factor=1.12)
        line_h(img, y - 1, 0.6)
        line_h(img, y + 5, 0.55)
        for x in range(3, N, 10):
            rivet(img, x, y + 2, 1.15, 0.55)
    img = chipped(img, 6051, 0.22, (116, 72, 50), base=9)
    return runs(img, 6052, 8, strength=0.45)


# --- Rope, cloth, nets -------------------------------------------------------------------------


@tile("rope", "twisted rope, running along u")
def _():
    img = solid((176, 146, 102))
    k = (XX + YY * 0.8) % 10.6
    f = 0.62 + 0.62 * np.sin(np.clip(k / 10.6, 0, 1) * np.pi) + (px(6053) - 0.5) * 0.18
    f *= 1.0 - 0.25 * np.abs((YY % 16) / 8.0 - 1.0) ** 2
    return stain(mul(img, steps(f)), 6054, 0.25)


@tile("rope_coil", "a coil of rope from above (alpha round it)")
def _():
    img = solid((176, 146, 102))
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.arctan2(YY - 31.5, XX - 31.5)
    ring = (d + a / (2 * np.pi) * 5.0) % 5.0
    f = 0.55 + 0.6 * np.sin(ring / 5.0 * np.pi) + 0.14 * np.sin(a * d * 0.9) + (px(6055) - 0.5) * 0.14
    mul(img, steps(f))
    img[(d > 31) | (d < 8), 3] = 0.0
    return img


@tile("canvas", "sailcloth, nearly white (tint it): weave, creases")
def _():
    img = cloth((226, 220, 206), 6056, 0.07, 0.16, 0.08)
    return stain(img, 6057, 0.2)


@tile("canvas_worn", "sailcloth with patches and seams, torn at the lower edge (tint it)")
def _():
    img = cloth((222, 216, 200), 6058, 0.07, 0.2, 0.1)
    for (x0, y0, x1, y1, f) in ((8, 10, 24, 24, 0.86), (36, 28, 54, 40, 1.1), (18, 40, 30, 50, 0.8)):
        rect(img, x0, y0, x1, y1, factor=f)
        for x in range(x0, x1, 3):
            rect(img, x, y0, x + 1, y0 + 1, factor=0.45)
            rect(img, x, y1 - 1, x + 1, y1, factor=0.45)
        for y in range(y0, y1, 3):
            rect(img, x0, y, x0 + 1, y + 1, factor=0.45)
            rect(img, x1 - 1, y, x1, y + 1, factor=0.45)
    line_v(img, 32, 0.7)
    line_v(img, 33, 1.12)
    img = stain(img, 6059, 0.35)
    h = 58 + (value_noise(6060, 16)[0] - 0.7) * 16 + (px(6061)[0] - 0.5) * 4
    img[YY > h[None, :], 3] = 0.0
    img[(YY < h[None, :]) & (YY > h[None, :] - 2), :3] *= 0.7
    return img


@tile("burlap", "sackcloth, coarse")
def _():
    img = solid((170, 142, 98))
    f = 1.0 + ((XX + YY) % 2 - 0.5) * 0.07 + ((XX // 4 + YY // 4) % 2 - 0.5) * 0.03 + (px(6062, 1) - 0.5) * 0.1 + (soft(6063, 4) - 0.5) * 0.3
    return stain(mul(img, steps(f)), 6064, 0.3)


@tile("grain", "heaped salt, grain, powder: pale, tinted by the prop")
def _():
    img = solid((240, 238, 232))
    f = 1.0 + (soft(6066, 5) - 0.5) * 0.12 + (soft(6067, 11) - 0.5) * 0.1 + (px(6068, 1) - 0.5) * 0.07
    f = f - (px(6069, 1) > 0.94) * 0.12 + (px(6070, 1) > 0.95) * 0.08
    return mul(img, f)


def net_tile(seed, holes, step=16, c=(150, 138, 106)):
    img = clear()
    r = rng(seed)
    gone = r.random((N // step, N // step))
    for y in range(N):
        for x in range(N):
            a, b = (x + y) % step, (x - y) % step
            on = a in (0, 1) or b in (0, 1)
            knot = min(a, step - a) <= 2 and min(b, step - b) <= 2
            cell = gone[(y // step) % (N // step), (x // step) % (N // step)]
            if knot or on and cell >= holes:
                f = 1.15 if knot else 0.85 + 0.3 * ((x + 2 * y) % 5 < 3)
                img[y, x] = [c[0] / 255 * f, c[1] / 255 * f, c[2] / 255 * f, 1]
    img[..., :3] = np.clip(img[..., :3], 0, 1)
    img[img[..., 3] == 0, :3] = np.array(c) / 255 * 0.7
    return img


@tile("net", "fishing net, knots and meshes (alpha)")
def _():
    return net_tile(6065, 0.0)


@tile("net_torn", "the same with holes torn in it (alpha)")
def _():
    return net_tile(6066, 0.32)


@tile("chain", "a chain hanging down v (alpha)")
def _():
    img = clear()
    ink = Ink()
    for y in range(-4, N, 16):
        ink.oval(24, y, 38, y + 17, (0, 0, 0, 0), (112, 106, 102, 255), 4)
        ink.rect(29, y + 14, 33, y + 21, (78, 70, 66, 255))
    a = shaded(ink.array(), 6067, 0.2)
    img[:] = a
    img[a[..., 3] == 0, :3] = (0.35, 0.32, 0.3)
    return img


# --- Light -------------------------------------------------------------------------------------


@tile("lamp_warm", "a lit lamp's pane: warm, brighter in the middle (draw it full bright)")
def _():
    d = np.hypot((XX - 31.5) / 30, (YY - 34) / 34)
    img = solid((255, 214, 134))
    blend(img, (255, 246, 214), np.clip(1.15 - d * 1.3, 0, 1))
    blend(img, (232, 150, 70), np.clip(d - 0.62, 0, 1) * 1.1)
    return mul(img, steps(1.0 + (soft(6068, 6) - 0.5) * 0.08))


@tile("lamp_dead", "sooty glass of a lamp that is out")
def _():
    img = rough((108, 116, 110), 6069, 0.16, 0.06)
    blend(img, (40, 38, 34), np.clip((YY / N - 0.45) * 1.2 + (soft(6070, 5) - 0.5) * 0.7, 0, 1) * 0.8)
    for k in range(14):
        img[10 + k, 14 + k // 2: 17 + k // 2, :3] = (0.7, 0.75, 0.72)
    return img


@tile("glow_spot", "a soft round light on nothing (alpha = brightness, tint it)")
def _():
    img = solid((255, 255, 255))
    d = np.hypot(XX - 31.5, YY - 31.5) / 31.5
    img[..., 3] = np.clip(1 - d, 0, 1) ** 2
    return img


@tile("flame", "flames (alpha; draw them full bright)")
def _():
    img = clear()
    r = rng(6071)
    for (cx, w, h) in ((32, 20, 58), (16, 12, 38), (48, 13, 44), (25, 9, 48), (41, 8, 34)):
        for y in range(h):
            t = y / h
            half = w * 0.5 * (1 - t) ** 0.75 * (0.75 + 0.35 * math.sin(t * 5 + cx))
            mid = cx + math.sin(t * 6 + cx) * 4 * t
            for x in range(int(mid - half), int(mid + half) + 1):
                if 0 <= x < N:
                    q = abs(x - mid) / max(half, 0.5) * 0.6 + t * 0.7
                    c = (255, 240, 176) if q < 0.42 else (255, 190, 80) if q < 0.75 else (238, 116, 40)
                    yy = N - 1 - y
                    if img[yy, x, 3] == 0 or img[yy, x, 1] < c[1] / 255:
                        img[yy, x] = [c[0] / 255, c[1] / 255, c[2] / 255, 1]
    for _ in range(10):
        x, y = int(r.integers(8, 56)), int(r.integers(2, 26))
        img[y, x] = [1.0, 0.7, 0.3, 1]
    img[img[..., 3] == 0, :3] = (0.9, 0.5, 0.2)
    return img


@tile("ember", "glowing coals (draw them full bright)")
def _():
    a, b, who = cells(6072, 26)
    img = solid((58, 46, 44))
    mul(img, 0.8 + 0.5 * px(6073, 2))
    heat = np.clip(1.0 - (b - a) / 5.0, 0, 1)
    blend(img, (232, 92, 36), heat * 0.95)
    blend(img, (255, 206, 110), np.clip(heat * 1.8 - 1.0, 0, 1))
    return img


@tile("screen", "a small screen in the invented script")
def _():
    img = solid((14, 26, 28))
    ink = Ink()
    c, w = (92, 214, 196, 255), (236, 168, 84, 255)
    script(ink, 5, 5, 6, 9, 6074, w)
    for k in range(4):
        script(ink, 5, 16 + k * 7, 5, 6 + k % 3, 6075 + k, c)
    pts = [(4 + i * 4, 54 - int(6 * math.sin(i * 1.1) + 3 * math.sin(i * 2.7))) for i in range(15)]
    ink.line(pts, c)
    ink.rect(46, 18, 58, 34, (40, 96, 92, 255)).rect(48, 26, 50, 34, w).rect(52, 21, 54, 34, w).rect(56, 29, 57, 34, w)
    paste(img, ink.array(), 0, 0)
    mul(img, np.where(YY % 3 == 0, 0.78, 1.0))
    return img


# --- Stone, bone, plants -----------------------------------------------------------------------


@tile("rock", "grey-gold rock of the shelf")
def _():
    img = rough((156, 138, 108), 6076, 0.24, 0.16, 4)
    h = soft(6077, 5, 4)
    relief(img, h, 3.2)
    a, b, _ = cells(6078, 7)
    return blend(img, (70, 60, 48), np.clip(1.0 - (b - a) / 1.3, 0, 1) * 0.6)


@tile("rock_salt", "rock from under the old waterline: barnacles and dried salt")
def _():
    img = rough((120, 116, 104), 6079, 0.24, 0.16, 4)
    relief(img, soft(6080, 5, 4), 3.0)
    blend(img, (232, 230, 222), np.clip((soft(6081, 5, 4) - 0.55) * 4, 0, 1) * 0.8)
    r = rng(6082)
    for _ in range(46):
        x, y, s = int(r.integers(1, 60)), int(r.integers(1, 60)), int(r.integers(2, 5))
        ellipse(img, x, y, s * 0.8, s * 0.8, rgb=(206, 200, 184))
        ellipse(img, x, y, s * 0.35, s * 0.35, rgb=(84, 78, 70))
    return img


@tile("bone", "old bone: porous, cracked along u")
def _():
    img = rough((222, 210, 182), 6083, 0.12, 0.08, 4)
    f = np.ones((N, N))
    r = rng(6084)
    for _ in range(9):
        y, x, l = int(r.integers(0, N)), int(r.integers(0, N)), int(r.integers(10, 34))
        for i in range(l):
            f[(y + i // 9) % N, (x + i) % N] *= 0.62
            f[(y + i // 9 + 1) % N, (x + i) % N] *= 1.08
    for _ in range(26):
        y, x = int(r.integers(0, N - 2)), int(r.integers(0, N - 2))
        f[y:y + 2, x:x + 2] *= 0.6
    return stain(mul(img, f), 6085, 0.35)


@tile("shell", "a shell's ribs, fanning out from the lower edge (tint it)")
def _():
    img = solid((238, 222, 200))
    dx, dy = XX - 31.5, N + 6 - YY
    a = np.arctan2(dx, dy)
    d = np.hypot(dx, dy)
    f = 0.86 + 0.2 * np.sin(a * 26) + 0.08 * np.sin(d * 0.55)
    mul(img, steps(f))
    return blend(img, (196, 120, 100), np.clip(np.sin(d * 0.21 + 1.0), 0, 1) * 0.5)


@tile("rubble", "broken stone and mortar, pebbles")
def _():
    a, b, who = cells(6086, 40)
    tones = rng(6087).random(40)
    img = solid((158, 146, 124))
    mul(img, 0.72 + tones[who] * 0.5)
    blend(img, (132, 84, 60), (tones[who] > 0.86) * 0.7)
    blend(img, (60, 54, 46), np.clip(1.0 - (b - a) / 1.7, 0, 1) * 0.85)
    relief(img, -np.clip(b - a, 0, 4) / 4, 0.45)
    return grain(img, 6088, 0.16)


@tile("scrap", "a tangle of old machine parts")
def _():
    img = rough((88, 80, 74), 6089, 0.3, 0.2)
    r = rng(6090)
    cs = [(142, 82, 48), (120, 122, 122), (84, 120, 114), (170, 144, 84), (66, 62, 62), (150, 146, 138)]
    for _ in range(44):
        w, h = int(r.integers(4, 20)), int(r.integers(3, 9))
        if r.random() < 0.5:
            w, h = h, w
        x, y = int(r.integers(0, N - w)), int(r.integers(0, N - h))
        rect(img, x, y, x + w, y + h, rgb=cs[int(r.integers(0, 6))])
        bevel(img, x, y, x + w, y + h, 1.3, 0.5)
    for _ in range(6):
        cx, cy, q = int(r.integers(6, 58)), int(r.integers(6, 58)), int(r.integers(3, 7))
        ellipse(img, cx, cy, q, q, rgb=(126, 112, 98))
        ellipse(img, cx, cy, q * 0.5, q * 0.5, rgb=(40, 36, 34))
    img = grain(img, 6091, 0.2)
    return stain(img, 6092, 0.5, colour=(0.8, 0.55, 0.4))


def blades(seed, count, tips, bend=14, low=26, high=60, wide=1):
    """Grass: blades from the lower edge, drawn from the back to the front."""
    ink = Ink()
    r = rng(seed)
    for k in range(count):
        x = 32 + (r.random() - 0.5) * 34
        h = low + r.random() * (high - low)
        b = (r.random() - 0.5) * 2 * bend + (x - 32) * 0.5
        c = tips[int(r.integers(0, len(tips)))]
        f = 0.6 + 0.45 * k / count
        for i in range(int(h)):
            t = i / h
            xx = x + b * t * t
            q = f * (0.65 + 0.5 * t)
            col = tuple(int(min(255, v * q)) for v in c) + (255,)
            w = wide if t < 0.6 else 0
            ink.d.line((int(xx), N - 1 - i, int(xx) + w, N - 1 - i), fill=col)
    a = ink.array()
    a[a[..., 3] == 0, :3] = np.array(tips[0]) / 255 * 0.7
    return a


@tile("tuft", "salt grass, grey-gold (alpha)")
def _():
    return blades(6093, 40, [(198, 180, 126), (170, 160, 112), (214, 202, 158), (148, 146, 112)])


@tile("tuft_green", "sea lavender and green salt herbs (alpha)")
def _():
    a = blades(6094, 30, [(122, 140, 98), (146, 158, 112), (104, 124, 96)], 12, 20, 52)
    ink = Ink()
    r = rng(6095)
    for _ in range(26):
        x, y = int(r.integers(8, 56)), int(r.integers(6, 34))
        c = [(170, 142, 178), (196, 172, 200), (142, 116, 154)][int(r.integers(0, 3))]
        ink.rect(x, y, x + 1, y + 2, c + (255,))
        ink.line([(x, y + 3), (int(32 + (x - 32) * 0.6), y + 16)], (118, 130, 96, 255))
    paste(a, ink.array(), 0, 0)
    return a


@tile("shrub", "a dry shrub's twigs (alpha)")
def _():
    ink = Ink()
    r = rng(6096)

    def twig(x, y, a, l, w, depth):
        x1, y1 = x + math.cos(a) * l, y - math.sin(a) * l
        q = 0.7 + 0.12 * depth
        ink.line([(x, y), (x1, y1)], (int(146 * q), int(124 * q), int(98 * q), 255), w)
        if depth < 4:
            for _ in range(3 if depth < 2 else 2):
                twig(x1, y1, a + (r.random() - 0.5) * 1.5, l * (0.55 + r.random() * 0.3), max(1, w - 1), depth + 1)
        elif r.random() < 0.5:
            ink.rect(x1 - 1, y1 - 1, x1, y1, [(176, 164, 112, 255), (150, 150, 104, 255), (196, 176, 130, 255)][int(r.integers(0, 3))])
    for a in (1.0, 1.35, 1.65, 2.0, 2.4):
        twig(32, 63, a, 19, 3, 0)
    a = ink.array()
    a[a[..., 3] == 0, :3] = (0.45, 0.4, 0.32)
    return a


@tile("vine", "hanging creepers with thick leaves (alpha), growing down v")
def _():
    ink = Ink()
    r = rng(6097)
    cs = [(92, 118, 86), (116, 138, 92), (78, 100, 80), (144, 150, 100), (104, 128, 96), (158, 124, 80)]

    def leaf(x, y, s, c):
        dark, light = tuple(int(v * 0.62) for v in c), tuple(min(255, int(v * 1.22)) for v in c)
        ink.poly([(x, y), (x + 3 * s, y - 1), (x + 6 * s, y + 2), (x + 5 * s, y + 5), (x + 2 * s, y + 5)], c + (255,))
        ink.line([(x + 1 * s, y + 5), (x + 5 * s, y + 5)], dark + (255,))
        ink.line([(x + 2 * s, y), (x + 4 * s, y)], light + (255,))
        ink.line([(x + 1 * s, y + 1), (x + 4 * s, y + 3)], dark + (255,))

    ends = [40, 60, 34, 63, 48, 28]
    for k in range(6):
        x = 6 + k * 10
        l = ends[k]
        pts = [(x + 2.6 * math.sin(y * 0.13 + k * 1.7), y) for y in range(l)]
        ink.line(pts, (84, 74, 54, 255), 1)
        y = int(r.integers(0, 3))
        s = 1 if k % 2 else -1
        while y < l - 2:
            xx = int(pts[y][0])
            leaf(xx, y, s, cs[int(r.integers(0, 6 if y > l * 0.5 else 5))])
            s = -s
            y += int(r.integers(2, 4)) + int(3.5 * y / l)
    a = shaded(ink.array(), 6098, 0.05, False)
    a[a[..., 3] == 0, :3] = (0.33, 0.4, 0.29)
    return a


@tile("kelp", "kelp blades, wavy (alpha), growing up")
def _():
    ink = Ink()
    r = rng(6099)
    cs = [(92, 112, 66), (120, 126, 66), (72, 98, 72), (142, 122, 62)]
    for k in range(7):
        x = 7 + k * 8 + int(r.integers(-2, 3))
        h = int(r.integers(36, 63))
        c = cs[int(r.integers(0, 4))]
        for y in range(h):
            t = y / h
            xx = x + 3.4 * math.sin(y * 0.18 + k * 1.7)
            w = 3.4 * math.sin(min(1.0, t * 1.25 + 0.2) * math.pi) + 0.6
            ink.d.line((int(xx - w), 63 - y, int(xx + w), 63 - y), fill=tuple(int(v * (0.72 + 0.4 * t)) for v in c) + (255,))
            ink.d.point((int(xx), 63 - y), fill=tuple(int(v * 0.6) for v in c) + (255,))
    a = shaded(ink.array(), 6100, 0.08, False)
    a[a[..., 3] == 0, :3] = (0.36, 0.4, 0.24)
    return a


def patch(seed, colours, amount, cell=1, base=5):
    """Growth or dirt in spots (alpha), thinner to the edge."""
    f = soft(seed, base, 4) + (px(seed + 1, 2) - 0.5) * 0.2
    d = np.hypot(XX - 31.5, YY - 31.5) / 32
    m = f - d * 0.55 > 1 - amount
    img = clear()
    pick = (px(seed + 2, 2) * len(colours)).astype(int)
    cs = np.array(colours) / 255.0
    img[..., :3] = cs[np.clip(pick, 0, len(colours) - 1)]
    mul(img, 0.85 + 0.3 * soft(seed + 3, 8))
    up = m & ~np.roll(m, -1, 0)
    img[up, :3] *= 0.7
    img[..., 3] = m
    return img


@tile("lichen", "lichen and moss in round spots (alpha)")
def _():
    return patch(6101, [(176, 170, 104), (150, 156, 108), (204, 190, 132), (190, 140, 74)], 0.74)


@tile("salt_crust", "dried salt, spots and edges (alpha)")
def _():
    return patch(6102, [(238, 236, 230), (224, 222, 214), (248, 247, 244)], 0.7)


@tile("dirt", "grime and oil (alpha)")
def _():
    return patch(6103, [(58, 50, 42), (70, 60, 48), (46, 42, 38)], 0.66)


# --- Pictures ----------------------------------------------------------------------------------

DARK, LITE = (44, 38, 34, 255), (240, 228, 200, 255)


def picto(name):
    """A shop's picture, 30 x 30, painted with a broad brush."""
    k = Ink(30, 30)
    d = k.d
    if name == "fish":
        k.oval(4, 9, 22, 21, LITE).poly([(20, 15), (28, 8), (26, 15), (28, 22)], LITE).poly([(10, 9), (17, 4), (18, 10)], LITE)
        k.rect(7, 13, 8, 14, DARK).arc(8, 9, 14, 21, 300, 60, DARK).line([(16, 12), (18, 15), (16, 18)], DARK)
    elif name == "anchor":
        k.oval(12, 1, 18, 7, None, LITE, 2).rect(14, 7, 16, 25, LITE).rect(9, 9, 21, 11, LITE).arc(4, 8, 26, 27, 10, 170, LITE, 3)
        k.poly([(2, 16), (8, 16), (4, 22)], LITE).poly([(28, 16), (22, 16), (26, 22)], LITE)
    elif name == "mug":
        k.rect(6, 9, 20, 26, LITE).arc(18, 11, 27, 22, 270, 90, LITE, 2).oval(4, 4, 12, 11, LITE).oval(10, 3, 18, 11, LITE).oval(15, 5, 22, 11, LITE)
        k.line([(9, 14), (9, 23)], DARK).line([(13, 14), (13, 23)], DARK).line([(17, 14), (17, 23)], DARK)
    elif name == "gear":
        for i in range(8):
            a = i * math.pi / 4
            k.line([(15, 15), (15 + 13 * math.cos(a), 15 + 13 * math.sin(a))], LITE, 5)
        k.oval(5, 5, 25, 25, LITE).oval(11, 11, 19, 19, (0, 0, 0, 0))
        d.ellipse((11, 11, 19, 19), fill=(0, 0, 0, 0))
    elif name == "bread":
        k.oval(3, 9, 27, 24, LITE).rect(5, 17, 25, 24, LITE)
        for x in (9, 14, 19):
            k.line([(x, 17), (x + 4, 11)], DARK, 2)
    elif name == "drop":
        k.poly([(15, 2), (24, 17), (6, 17)], LITE).oval(6, 11, 24, 28, LITE)
        k.rect(13, 14, 17, 25, DARK).rect(10, 18, 20, 21, DARK)
    elif name == "needle":
        k.line([(5, 25), (25, 4)], LITE, 2).oval(22, 2, 27, 7, None, LITE, 1).arc(3, 6, 17, 20, 90, 330, LITE, 1).arc(10, 12, 26, 28, 200, 80, LITE, 1)
    elif name == "coin":
        k.oval(3, 3, 26, 26, LITE).oval(6, 6, 23, 23, None, DARK, 1).poly([(15, 8), (21, 15), (15, 22), (9, 15)], DARK).rect(14, 13, 16, 17, LITE)
    elif name == "bed":
        k.rect(3, 6, 5, 25, LITE).rect(3, 17, 27, 21, LITE).rect(25, 13, 27, 25, LITE).oval(6, 11, 13, 17, LITE).rect(13, 13, 24, 16, LITE)
    elif name == "lantern":
        k.rect(9, 8, 21, 10, LITE).rect(9, 23, 21, 26, LITE).rect(9, 10, 11, 23, LITE).rect(19, 10, 21, 23, LITE).arc(9, 1, 21, 13, 180, 360, LITE, 2)
        k.poly([(15, 11), (18, 18), (15, 22), (12, 18)], LITE)
    elif name == "bell":
        k.poly([(12, 5), (18, 5), (22, 20), (25, 23), (5, 23), (8, 20)], LITE).oval(12, 2, 18, 8, LITE).oval(12, 22, 18, 28, LITE).line([(7, 19), (23, 19)], DARK)
    elif name == "shell":
        k.poly([(15, 27), (2, 12), (7, 5), (15, 2), (23, 5), (28, 12)], LITE)
        for x in (5, 10, 15, 20, 25):
            k.line([(15, 25), (x, 6 if x in (10, 15, 20) else 10)], DARK)
    elif name == "knife":
        k.poly([(3, 5), (19, 12), (21, 16), (3, 14)], LITE).poly([(20, 13), (28, 20), (25, 24), (18, 17)], LITE).rect(5, 20, 14, 22, LITE).rect(4, 25, 18, 27, LITE)
    elif name == "boat":
        k.poly([(2, 18), (28, 18), (23, 26), (7, 26)], LITE).rect(14, 2, 15, 18, LITE).poly([(17, 3), (26, 15), (17, 15)], LITE).poly([(12, 6), (12, 15), (5, 15)], LITE)
    elif name == "hand":
        k.rect(8, 13, 22, 25, LITE).rect(8, 5, 10, 14, LITE).rect(12, 2, 14, 14, LITE).rect(16, 3, 18, 14, LITE).rect(20, 6, 22, 14, LITE).poly([(8, 16), (3, 12), (3, 16), (8, 23)], LITE)
        k.oval(12, 15, 18, 21, DARK)
    elif name == "lute":
        k.oval(3, 13, 17, 27, LITE).poly([(12, 14), (25, 1), (28, 4), (15, 18)], LITE).oval(8, 17, 13, 22, DARK).line([(9, 21), (26, 3)], DARK)
    a = k.array()
    m = a[..., 3] > 0.5
    r = np.random.default_rng(len(name) * 31 + ord(name[0]))
    a[m & (r.random((30, 30)) < 0.07), 3] = 0.0          # worn paint
    a[..., :3] = np.clip(a[..., :3] * (0.9 + 0.2 * r.random((30, 30)))[..., None], 0, 1)
    a[..., 3] = (a[..., 3] > 0.5)
    a[a[..., 3] == 0, :3] = (0.6, 0.55, 0.48)
    return a


def signs(names):
    img = clear()
    for i, n in enumerate(names):
        img[1 + 32 * (i // 2):31 + 32 * (i // 2), 1 + 32 * (i % 2):31 + 32 * (i % 2)] = picto(n)
    return img


@tile("signs_a", "painted pictures for signs, 2 x 2 (alpha, tint): fish, anchor, mug, gear")
def _():
    return signs(["fish", "anchor", "mug", "gear"])


@tile("signs_b", "2 x 2: bread, drop with cross, needle, coin")
def _():
    return signs(["bread", "drop", "needle", "coin"])


@tile("signs_c", "2 x 2: bed, lantern, bell, shell")
def _():
    return signs(["bed", "lantern", "bell", "shell"])


@tile("signs_d", "2 x 2: knife, boat, hand, lute")
def _():
    return signs(["knife", "boat", "hand", "lute"])


@tile("script", "lines of the harbour's script (alpha, tint): four rows, large to small")
def _():
    ink = Ink()
    c = (255, 255, 255, 255)
    script(ink, 2, 2, 14, 5, 6110, c, 3)
    script(ink, 2, 21, 10, 8, 6112, c, 2)
    script(ink, 2, 36, 7, 11, 6117, c)
    script(ink, 2, 47, 6, 12, 6121, c)
    script(ink, 2, 57, 5, 13, 6125, c)
    a = ink.array()
    a[(a[..., 3] > 0) & (px(6126) < 0.06), 3] = 0
    a[a[..., 3] == 0, :3] = 0.7
    return a


@tile("stencil", "stencilled marks, 2 x 2 (alpha, tint): up arrows, wave, eye of the harbour, numbers")
def _():
    k = Ink()
    c = (255, 255, 255, 255)
    for x in (4, 17):
        k.poly([(x + 5, 3), (x + 11, 12), (x, 12)], c).rect(x + 3, 12, x + 7, 25, c)
    k.rect(3, 28, 28, 29, c)
    for y in (5, 13, 21):
        k.line([(34, y + 5), (39, y), (44, y + 5), (49, y), (54, y + 5), (59, y)], c, 2)
    k.oval(3, 36, 28, 60, None, c, 2).oval(11, 43, 20, 53, c).line([(3, 48), (28, 48)], c)
    script(k, 35, 36, 11, 3, 6131, c, 2)
    script(k, 35, 51, 9, 4, 6133, c, 2)
    a = k.array()
    a[(px(6134, 2) < 0.12), 3] = 0
    a[a[..., 3] == 0, :3] = 0.7
    return a


def sheetlet(seed, w, h, paper, kind):
    """A poster or a note, w x h pixels, by its kind."""
    k = Ink(w, h, paper + (255,))
    r = np.random.default_rng(seed)
    ink, red, sea = (52, 46, 44, 255), (176, 62, 44, 255), (52, 110, 112, 255)
    if kind == "wanted":
        script(k, 3, 2, 5, 5, seed, ink)
        k.rect(5, 9, w - 6, 23, (120, 108, 92, 255)).oval(w // 2 - 4, 10, w // 2 + 3, 19, (60, 52, 48, 255)).rect(w // 2 - 7, 19, w // 2 + 6, 23, (60, 52, 48, 255))
        k.rect(w // 2 - 3, 14, w // 2 - 2, 14, red).rect(w // 2 + 1, 14, w // 2 + 2, 14, red)
        script(k, 5, 26, 5, 4, seed + 1, red)
    elif kind == "ship":
        k.rect(0, 0, w, 20, sea).oval(w - 12, 3, w - 5, 10, (236, 206, 130, 255)).poly([(3, 14), (w - 4, 14), (w - 8, 20), (7, 20)], ink).rect(10, 4, 11, 14, ink)
        k.poly([(12, 5), (20, 13), (12, 13)], (230, 222, 200, 255))
        script(k, 3, 23, 5, 5, seed, ink); script(k, 3, 29, 3, 8, seed + 1, ink)
    elif kind == "lamp":
        k.rect(0, 0, w, h, (34, 48, 62, 255)).oval(w // 2 - 9, 4, w // 2 + 8, 21, (214, 156, 72, 255)).oval(w // 2 - 5, 8, w // 2 + 4, 17, (250, 226, 158, 255))
        k.rect(w // 2 - 1, 17, w // 2, 26, (220, 210, 180, 255))
        script(k, 3, 26, 5, 5, seed, (226, 214, 180, 255))
    elif kind == "music":
        k.rect(0, 0, w, h, (150, 60, 48, 255)).oval(5, 13, 13, 20, LITE).oval(16, 10, 24, 17, LITE).line([(12, 16), (12, 4), (23, 2), (23, 13)], LITE, 2)
        script(k, 3, 25, 5, 5, seed, LITE)
    elif kind == "wheel":
        k.rect(0, 0, w, h, (232, 232, 230, 255))
        for i in range(6):
            a = i * math.pi / 3
            k.line([(w // 2, 13), (w // 2 + 10 * math.cos(a), 13 + 10 * math.sin(a))], (30, 32, 36, 255), 2)
        k.oval(w // 2 - 10, 3, w // 2 + 9, 23, None, (30, 32, 36, 255), 2).rect(0, 26, w, 29, (178, 40, 34, 255))
        script(k, 3, h - 6 if h < 34 else 31, 4, 6, seed, (30, 32, 36, 255))
    elif kind == "list":
        script(k, 3, 2, 5, 5, seed, red)
        for y in range(10, h - 4, 4):
            script(k, 3, y, 3, int(r.integers(5, 9)), seed + y, ink)
            if r.random() < 0.3:
                k.line([(2, y + 1), (w - 4, y + 1)], red)
    elif kind == "child":
        k.poly([(4, 20), (w // 2, 8), (w - 5, 20)], (196, 96, 70, 255)).rect(7, 20, w - 8, h - 5, (110, 160, 170, 255)).rect(12, 24, 16, h - 5, ink)
        k.oval(w - 9, 2, w - 3, 8, (238, 198, 90, 255)).line([(3, h - 4), (w - 3, h - 4)], (110, 140, 80, 255), 2)
    elif kind == "map":
        k.poly([(3, 6), (12, 3), (20, 9), (w - 4, 7), (w - 6, h - 9), (14, h - 4), (4, h - 12)], (176, 190, 170, 255)).line([(6, 10), (14, 18), (20, 15), (w - 7, h - 12)], red)
        k.rect(w - 9, h - 14, w - 6, h - 11, red)
    a = k.array()
    f = 0.92 + 0.16 * r.random((h, w))
    a[..., :3] = np.clip(a[..., :3] * f[..., None], 0, 1)
    a[-1, :, :3] *= 0.7
    a[:, -1, :3] *= 0.82
    a[0, :, :3] = np.clip(a[0, :, :3] * 1.1, 0, 1)
    for (y, x) in ((0, 0), (0, w - 1), (h - 1, 0), (h - 1, w - 1)):   # torn corners
        if r.random() < 0.6:
            q = int(r.integers(2, 6))
            for i in range(q):
                for j in range(q - i):
                    a[abs(y - i), abs(x - j), 3] = 0
    return a


@tile("posters_a", "2 x 2 posters: wanted, sea voyage, lamp up, music")
def _():
    img = clear()
    for i, (kind, paper) in enumerate((("wanted", (206, 190, 154)), ("ship", (222, 210, 180)), ("lamp", (40, 50, 60)), ("music", (150, 60, 48)))):
        img[32 * (i // 2):32 * (i // 2) + 32, 32 * (i % 2):32 * (i % 2) + 32] = sheetlet(6140 + i, 32, 32, paper, kind)
    return img


@tile("posters_b", "2 x 2: the wheel of the Empire, a list, a child's picture, a chart")
def _():
    img = clear()
    for i, (kind, paper) in enumerate((("wheel", (232, 232, 230)), ("list", (218, 208, 180)), ("child", (232, 226, 206)), ("map", (202, 182, 140)))):
        img[32 * (i // 2):32 * (i // 2) + 32, 32 * (i % 2):32 * (i % 2) + 32] = sheetlet(6150 + i, 32, 32, paper, kind)
    return img


def holo(seed, kind):
    img = clear()
    k = Ink()
    c, w = (120, 236, 224, 255), (255, 190, 110, 255)
    if kind == 0:
        k.poly([(6, 26), (32, 12), (58, 26), (44, 30), (20, 30)], c).line([(32, 12), (32, 34)], w, 2).oval(26, 18, 38, 28, w)
        script(k, 6, 40, 10, 7, seed, c, 2); script(k, 6, 54, 6, 11, seed + 1, w)
    else:
        k.oval(14, 4, 50, 40, None, c, 3).oval(26, 16, 38, 28, w).line([(32, 4), (32, 40)], c, 2).line([(14, 22), (50, 22)], c, 2)
        script(k, 8, 45, 12, 6, seed, w, 2)
    a = k.array()
    img[..., :3] = np.array((60, 170, 170)) / 255
    img[..., 3] = 0.22 + 0.1 * (YY % 4 < 2)
    m = a[..., 3] > 0
    img[m] = a[m]
    img[..., 3] *= np.where(YY % 4 == 3, 0.55, 1.0)
    img[(YY == 0) | (YY == 63) | (XX == 0) | (XX == 63), 3] = 0.9
    return img


@tile("holo_a", "a hologram sign: a ship and script (alpha, unlit)")
def _():
    return holo(6160, 0)


@tile("holo_b", "a hologram sign: a wheel of the harbour (alpha, unlit)")
def _():
    return holo(6164, 1)


@tile("water_dark", "still dark water with a film of oil")
def _():
    img = rough((48, 66, 68), 6170, 0.2, 0.04, 3)
    blend(img, (132, 164, 160), np.clip((soft(6171, 6, 3) - 0.72) * 5, 0, 1) * 0.6)
    return blend(img, (120, 96, 128), np.clip((soft(6172, 4, 3) - 0.75) * 5, 0, 1) * 0.4)


@tile("leather", "worn leather (tint it)")
def _():
    img = rough((196, 160, 122), 6173, 0.16, 0.14, 5)
    a, b, _ = cells(6174, 60)
    mul(img, np.where(b - a < 0.9, 0.8, 1.0))
    return stain(img, 6175, 0.3)


@tile("cables", "a bundle of cables, running along u")
def _():
    img = solid((56, 56, 60))
    cs = [(62, 62, 66), (140, 62, 44), (74, 74, 78), (188, 150, 66), (54, 92, 94), (90, 86, 84), (60, 58, 60), (120, 116, 108)]
    for k in range(8):
        y0 = k * 8
        rect(img, 0, y0, N, y0 + 8, rgb=cs[k])
        for i, f in enumerate((0.55, 0.95, 1.3, 1.15, 1.0, 0.85, 0.65, 0.42)):
            line_h(img, y0 + i, f)
    for x in (6, 38):
        rect(img, x, 0, x + 4, N, factor=0.55)
        line_v(img, x, 1.6)
    return stain(grain(img, 6176, 0.1), 6177, 0.3)
