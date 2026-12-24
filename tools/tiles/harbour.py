"""Phase 34: tiles of the harbour's props (boats, cranes, bells, nets, fuel, containers, fish)."""
from gen_interior_textures import *
from paintkit import *

# --- Ships -------------------------------------------------------------------------------------


@tile("hull_plate", "ship's plating, nearly white (tint it): welded plates, rivets, rust running down")
def _():
    img = rough((224, 222, 214), 7001, 0.08, 0.05)
    for y in (0, 22, 44):
        seam(img, 0, y, N, y, 0.6)
        for x in range(3, N, 6):
            rivet(img, x, y + 3, 1.1, 0.62)
    seam(img, 18, 0, 18, 22, 0.62)
    seam(img, 48, 22, 48, 44, 0.62)
    seam(img, 8, 44, 8, N, 0.62)
    rect(img, 19, 1, 48, 22, factor=0.95)
    rect(img, 9, 45, 40, N, factor=1.04)
    img = chipped(img, 7002, 0.2, (112, 68, 46), base=8)
    return runs(img, 7003, 15, (132, 72, 40), 0.6, 40)


@tile("hull_low", "a hull below its old waterline: red lead gone dull, barnacles, salt")
def _():
    img = rough((126, 66, 52), 7004, 0.24, 0.12, 5)
    for y in (0, 22, 44):
        seam(img, 0, y, N, y, 0.6)
    seam(img, 26, 0, 26, 22, 0.62)
    seam(img, 52, 22, 52, 44, 0.62)
    img = chipped(img, 7005, 0.3, (74, 48, 40), base=7)
    ink = Ink()
    r = rng(7006)
    f = soft(7007, 4)
    for _ in range(150):
        x, y = int(r.integers(0, N - 3)), int(r.integers(0, N - 3))
        if f[y, x] > 0.56:
            c = int(r.integers(176, 224))
            ink.oval(x, y, x + 3, y + 3, (c, c - 6, c - 22, 255)).rect(x + 1, y + 1, x + 2, y + 2, (74, 66, 58, 255))
    paste(img, ink.array(), 0, 0)
    return blend(img, (218, 212, 198), np.clip((soft(7008, 5, 4) - 0.66) * 3.4, 0, 1) * 0.6)


@tile("hull_torn", "plating torn off along its right edge (alpha, tint it)")
def _():
    img = rough((224, 222, 214), 7009, 0.08, 0.05)
    for y in (0, 22, 44):
        seam(img, 0, y, N, y, 0.6)
        for x in range(3, N, 6):
            rivet(img, x, y + 3, 1.1, 0.62)
    e = np.repeat(rng(7010).random(16), 4) * 14
    w = N - 6 - e - 12 * np.abs(np.sin(YY[:, 0] * 0.13))
    d = w[:, None] - XX
    blend(img, (112, 64, 40), np.clip(1.0 - d / 18.0, 0, 1) * (0.5 + 0.5 * soft(7011, 8)))
    img[(d < 3) & (d >= 0), :3] *= 0.6
    img[d < 0, 3] = 0
    return runs(img, 7012, 12, (112, 58, 32), 0.6, 40)


@tile("clinker", "a boat's side: planks laid over each other, painted, nearly white (tint it)")
def _():
    img = board((226, 224, 214), 7013, 0.05, 0)
    for y0 in range(0, N, 16):
        f = np.ones((N, N))
        for i, q in enumerate((1.14, 1.06, 1.02, 1.0, 1.0, 1.0, 1.0, 0.99, 0.98, 0.97, 0.95, 0.93, 0.9, 0.84, 0.56, 0.4)):
            f[y0 + i] = q
        mul(img, f)
        for x in range(5 + y0 // 4, N, 16):
            rivet(img, x, y0 + 11, 1.1, 0.5)
    img = chipped(img, 7014, 0.3, board((126, 110, 90), 7015, 0.2, 1), base=8)
    return stain(img, 7016, 0.2)


@tile("clinker_tar", "the same below the waterline: tarred, barnacles at places")
def _():
    img = board((74, 74, 70), 7017, 0.24, 1)
    for y0 in range(0, N, 16):
        f = np.ones((N, N))
        for i, q in enumerate((1.3, 1.12, 1.04, 1.0, 1.0, 1.0, 1.0, 0.99, 0.98, 0.97, 0.95, 0.93, 0.9, 0.84, 0.6, 0.42)):
            f[y0 + i] = q
        mul(img, f)
    ink = Ink()
    r = rng(7018)
    f = soft(7019, 4)
    for _ in range(110):
        x, y = int(r.integers(0, N - 3)), int(r.integers(0, N - 3))
        if f[y, x] > 0.6:
            c = int(r.integers(160, 212))
            ink.oval(x, y, x + 3, y + 3, (c, c - 4, c - 18, 255)).rect(x + 1, y + 1, x + 2, y + 2, (60, 56, 50, 255))
    paste(img, ink.array(), 0, 0)
    return blend(img, (206, 200, 186), np.clip((soft(7020, 5, 4) - 0.66) * 3.4, 0, 1) * 0.5)


@tile("barnacles", "barnacles and mussels in a crust (alpha)")
def _():
    ink = Ink()
    r = rng(7021)
    for k in range(260):
        a, q = r.random() * 6.283, r.random() ** 0.7 * 29
        x, y = 31 + math.cos(a) * q, 31 + math.sin(a) * q
        if r.random() < q / 34:
            continue
        s = 1 + int(r.integers(1, 3))
        if r.random() < 0.18:
            ink.oval(x - 1, y - 2, x + 2, y + 3, (52, 58, 78, 255), (30, 32, 44, 255))
        else:
            c = int(r.integers(168, 226))
            ink.oval(x - s, y - s, x + s, y + s, (c, c - 6, c - 24, 255), (c - 60, c - 66, c - 80, 255)).rect(x, y, x + max(0, s - 2), y + max(0, s - 2), (62, 54, 48, 255))
    a = ink.array()
    a[a[..., 3] == 0, :3] = (0.6, 0.57, 0.5)
    return a


@tile("deck", "a ship's deck: narrow pale planks, tarred seams, the grain along u")
def _():
    return planks((178, 160, 130), 7022, 8, 0.14, 0.34, 0.1, False)


@tile("hull_inside", "the inside of a wooden hull: planks and the shadow between its ribs, grain along u")
def _():
    img = planks((122, 98, 72), 7023, 4, 0.2, 0.4)
    return stain(img, 7024, 0.45)


@tile("planks_broken", "planks broken off along the right end (alpha), the grain along u")
def _():
    img = planks((150, 134, 112), 7025, 4, 0.2, 0.42)
    r = rng(7026)
    for y in range(N):
        k = y // 16
        e = 40 + [12, -8, 20, 2][k] - int(abs((y % 16) - [4, 9, 12, 6][k]) * 1.6 * r.random()) - int(r.integers(0, 5))
        img[y, max(0, e):, 3] = 0
        img[y, max(0, e - 2):e, :3] = np.clip(img[y, max(0, e - 2):e, :3] * 1.35, 0, 1)
    return img


@tile("bow_marks", "painted on bows (alpha, tint), 2 x 2: an eye, a wave, a star of ropes, a name")
def _():
    ink = Ink()
    w = (255, 255, 255, 255)
    ink.poly([(2, 16), (9, 8), (18, 6), (26, 10), (30, 17), (22, 23), (12, 24)], w).oval(11, 9, 22, 20, (40, 60, 70, 255)).oval(14, 11, 19, 16, (12, 14, 18, 255)).rect(18, 11, 19, 12, w)
    ink.line([(3, 4), (12, 2), (22, 2), (30, 7)], w, 2)
    for k in range(3):
        ink.arc(33 + k * 9, 8, 45 + k * 9, 20, 180, 330, w, 3).line([(34, 24 + k), (60, 24 + k)], w if k != 1 else (0, 0, 0, 0))
    for k in range(8):
        a = k * math.pi / 4
        ink.line([(16, 48), (16 + 13 * math.cos(a), 48 + 13 * math.sin(a))], w, 2 if k % 2 else 3)
    ink.oval(11, 43, 21, 53, w).oval(14, 46, 18, 50, (0, 0, 0, 0))
    script(ink, 34, 40, 9, 4, 7027, w)
    script(ink, 35, 54, 5, 5, 7028, w)
    a = ink.array()
    m = (soft(7029, 9, 4) > 0.72) & (a[..., 3] > 0)
    a[m, 3] = 0
    a[a[..., 3] == 0, :3] = 1.0
    return a


# --- Iron things -------------------------------------------------------------------------------


@tile("bronze", "bell bronze: brown gold, green where the salt sits")
def _():
    img = rough((158, 118, 66), 7030, 0.16, 0.07, 3)
    blend(img, (92, 140, 122), np.clip((soft(7031, 5, 4) - 0.55) * 3.6, 0, 1) * 0.75)
    blend(img, (92, 64, 40), np.clip((soft(7032, 7, 3) - 0.68) * 4, 0, 1) * 0.6)
    return scratches(img, 7033, 10, 1.25, 10)


@tile("bronze_band", "a cast band round a bell: waves, script, rope edges (u runs round it)")
def _():
    img = rough((156, 116, 66), 7034, 0.12, 0.06, 3)
    h = np.zeros((N, N))
    ink = Ink()
    w = (255, 255, 255, 255)
    for y in (3, 34, 60):
        for x in range(0, N, 4):
            ink.line([(x, y + 3), (x + 3, y)], w, 2)
    for x in range(0, N, 16):
        ink.arc(x, 40, x + 14, 54, 180, 340, w, 2).arc(x + 4, 45, x + 12, 53, 170, 330, w, 1)
    script(ink, 2, 14, 13, 9, 7035, w, 3)
    h = ink.array()[..., 3]
    img = relief(img, h, 0.6)
    mul(img, 1.0 + 0.16 * h)
    blend(img, (88, 138, 120), np.clip((soft(7036, 6, 4) - 0.5) * 3, 0, 1) * (1 - 0.7 * h) * 0.8)
    return img


@tile("crane", "crane paint, light (tint it): plates, bolts, a warning edge below, rust")
def _():
    img = rough((230, 226, 214), 7037, 0.07, 0.05)
    bevel(img, 0, 0, N, 48, 1.12, 0.66, 2)
    for x in range(5, N, 9):
        rivet(img, x, 4, 1.15, 0.5)
        rivet(img, x, 43, 1.15, 0.5)
    rect(img, 0, 50, N, N, rgb=(228, 220, 200))
    m = ((XX + YY) // 8) % 2 == 0
    img[(YY >= 51) & m, :3] = rough((46, 44, 44), 7038, 0.2, 0.1)[(YY >= 51) & m, :3]
    img = chipped(img, 7039, 0.24, (120, 72, 48), base=8)
    return runs(img, 7040, 12, (116, 64, 38), 0.55, 36)


@tile("lattice", "one bay of a lattice girder: posts at the edges, a cross between them (alpha, tint it)")
def _():
    img = clear()
    base = chipped(rough((216, 212, 202), 7041, 0.1, 0.08), 7042, 0.26, (118, 70, 46), base=8)
    m = np.zeros((N, N), bool)
    m |= (YY < 7) | (YY >= N - 7)
    m |= np.abs(XX - YY) < 4
    m |= np.abs(XX + YY - N + 1) < 4
    m |= (XX < 3) | (XX >= N - 3)
    m |= np.hypot(XX - 31.5, YY - 31.5) < 8
    img[..., :3] = base[..., :3]
    img[m, 3] = 1
    up = m & ~np.roll(m, 1, 0)
    lo = m & ~np.roll(m, -1, 0)
    img[up, :3] = np.clip(img[up, :3] * 1.2, 0, 1)
    img[lo, :3] *= 0.6
    for x, y in ((31, 31), (4, 3), (59, 3), (4, 60), (59, 60), (28, 28), (35, 35)):
        rivet(img, x, y, 1.2, 0.5)
    return img


@tile("chequer", "chequered walkway plate, worn blank in the middle, rust at the seams")
def _():
    img = rough((112, 112, 110), 7043, 0.12, 0.08)
    k = ((XX // 8 + YY // 8) % 2 == 0)
    a = np.where(k, np.abs((XX % 8) - (YY % 8)), np.abs((XX % 8) + (YY % 8) - 7))
    bump = (a < 1) & ((XX % 8) > 1) & ((XX % 8) < 6)
    wear = soft(7044, 3)
    mul(img, np.where(bump, 1.32, 1.0))
    mul(img, np.where(np.roll(bump, 1, 0) & ~bump, 0.68, 1.0))
    blend(img, (150, 150, 148), np.clip((wear - 0.55) * 2, 0, 1) * 0.55)
    img = blend(img, (134, 78, 46), np.clip((soft(7045, 6, 4) - 0.6) * 4, 0, 1) * 0.75)
    line_h(img, 0, 0.5)
    line_v(img, 0, 0.5)
    return img


@tile("wire_drum", "steel rope wound on a drum (the rope runs along u)")
def _():
    img = rough((104, 104, 104), 7046, 0.12, 0.12)
    f = np.array([0.45, 0.85, 1.2, 1.25, 1.0, 0.7])[YY % 6] * (1.0 + 0.16 * (((XX + YY * 2) % 5) < 2))
    img = mul(img, f)
    return blend(img, (120, 74, 46), np.clip((soft(7047, 5) - 0.6) * 3, 0, 1) * 0.6)


@tile("engine_fan", "a ship's engine from the front: blades round a spinner (alpha outside)")
def _():
    img = rough((58, 60, 64), 7048, 0.1, 0.08)
    d = np.hypot(XX - 31.5, YY - 31.5)
    a = np.arctan2(YY - 31.5, XX - 31.5) + d * 0.022
    k = (a / (2 * np.pi) * 18) % 1.0
    mul(img, np.where(d < 28, 0.55 + 1.5 * k, 1.9))
    ring = (d >= 27) & (d < 29)
    img[ring, :3] *= 0.4
    m = d < 9
    img[m, :3] = rough((150, 148, 142), 7049, 0.1, 0.06)[m, :3]
    mul(img, np.where(m, 1.25 - d / 14 + (31 - YY) * 0.02, 1.0))
    sp = m & (np.abs(d - 1 - ((a % (2 * np.pi)) / (2 * np.pi)) * 8) < 1.2)
    img[sp, :3] = (0.72, 0.28, 0.18)
    img = stain(img, 7050, 0.35)
    img[d > 31.5, 3] = 0
    return img


@tile("heat_metal", "nozzle metal, blued and browned by heat, bands across (the flame's side at the bottom)")
def _():
    img = rough((150, 142, 134), 7051, 0.08, 0.07)
    t = YY / N + (soft(7052, 5) - 0.5) * 0.12
    for c, m, w in (((176, 138, 84), 0.4, 0.14), ((128, 84, 104), 0.56, 0.1), ((74, 92, 134), 0.7, 0.12), ((62, 58, 58), 1.0, 0.16)):
        blend(img, c, np.exp(-((t - m) / w) ** 2) * 0.8)
    for y in range(0, N, 16):
        line_h(img, y, 0.55)
        line_h(img, y + 1, 1.2)
    return scratches(img, 7053, 18, 1.2, 8)


@tile("nacelle", "engine casing, light grey (tint it): panels, hatches, vents, a yellow label, soot")
def _():
    img = rough((206, 206, 200), 7054, 0.06, 0.05)
    for x0, y0, x1, y1 in ((0, 0, 40, 30), (40, 0, N, 18), (40, 18, N, 46), (0, 30, 22, N), (22, 30, 40, 50), (22, 50, N, N)):
        rect(img, x0, y0, x1, y1, factor=0.93 + 0.12 * rng(x0 * 3 + y0 + 5).random())
        bevel(img, x0, y0, x1, y1, 1.12, 0.62)
    for y in range(35, 60, 4):
        rect(img, 4, y, 18, y + 2, factor=0.42)
    inset(img, 46, 24, 58, 40)
    rect(img, 6, 6, 18, 12, rgb=(206, 164, 70))
    rect(img, 8, 8, 16, 10, rgb=(60, 52, 44))
    rect(img, 44, 5, 60, 8, rgb=(168, 70, 50))
    for x, y in ((3, 3), (36, 3), (3, 26), (36, 26), (43, 21), (60, 43), (25, 53), (60, 60), (25, 33), (36, 46)):
        rivet(img, x, y, 1.1, 0.5)
    img = chipped(img, 7055, 0.16, (110, 96, 84), base=10)
    return stain(runs(img, 7056, 8, (60, 48, 40), 0.5), 7057, 0.3)


@tile("glass_port", "thick greenish glass, salt round the edge, a shine across it")
def _():
    img = rough((74, 104, 100), 7058, 0.14, 0.05, 3)
    d = np.hypot(XX - 31.5, YY - 31.5)
    blend(img, (206, 206, 192), np.clip((d - 20) / 12, 0, 1) * (0.35 + 0.5 * soft(7059, 6)))
    s = np.abs((XX + YY) - 48)
    blend(img, (196, 220, 214), np.where(s < 5, 0.4, np.where(np.abs((XX + YY) - 62) < 2, 0.25, 0)))
    return img


@tile("tar", "tar and old oil: black, thick, with a dull shine")
def _():
    img = rough((40, 38, 38), 7060, 0.3, 0.1, 5)
    return blend(img, (92, 92, 98), np.clip((soft(7061, 6, 3) - 0.7) * 5, 0, 1) * 0.6)


# --- Loading and landing ------------------------------------------------------------------------


@tile("container", "a container's side: deep folds in a frame (tint it)")
def _():
    img = rough((216, 214, 206), 7062, 0.06, 0.05)
    p = XX % 12
    mul(img, np.array([0.62, 0.8, 1.02, 1.06, 1.06, 1.06, 1.04, 1.2, 1.0, 0.8, 0.74, 0.66])[p])
    rect(img, 0, 0, N, 5, rgb=(212, 210, 202))
    rect(img, 0, 59, N, N, rgb=(196, 194, 186))
    line_h(img, 5, 0.45)
    line_h(img, 58, 1.25)
    line_h(img, 0, 1.15)
    img = chipped(img, 7063, 0.2, (122, 70, 44), base=8)
    return runs(img, 7064, 16, (124, 66, 38), 0.55, 44)


@tile("container_door", "a container's two doors: locking bars, hinges, a plate (tint it)")
def _():
    img = rough((218, 216, 208), 7065, 0.06, 0.05)
    for x0 in (0, 32):
        bevel(img, x0 + 1, 1, x0 + 31, 63, 1.14, 0.6)
        for y in (18, 36, 52):
            rect(img, x0 + 4, y, x0 + 28, y + 1, factor=0.6)
        for x in (x0 + 10, x0 + 21):
            rect(img, x, 2, x + 3, 62, rgb=(150, 146, 138))
            line_v(img, x, 1.25, 2, 62)
            line_v(img, x + 3, 0.5, 2, 62)
            for y in (6, 54):
                rect(img, x - 1, y, x + 4, y + 3, rgb=(92, 88, 84))
            rect(img, x - 1, 32, x + 8 if x0 else x + 4, 34, rgb=(74, 72, 70))
    line_v(img, 31, 0.3)
    line_v(img, 32, 0.3)
    for y in (8, 28, 50):
        rect(img, 0, y, 3, y + 5, rgb=(86, 82, 78))
        rect(img, 61, y, 64, y + 5, rgb=(86, 82, 78))
    rect(img, 37, 8, 41, 14, rgb=(214, 172, 70))
    img = chipped(img, 7066, 0.18, (122, 70, 44), base=9)
    return runs(img, 7067, 12, (124, 66, 38), 0.55, 40)


@tile("freight_marks", "stencils for containers and tanks (alpha, tint), 2 x 2: lines, a flame, a lifting eye, big numbers")
def _():
    ink = Ink()
    w = (255, 255, 255, 255)
    script(ink, 2, 3, 9, 4, 7068, w)
    script(ink, 2, 15, 5, 6, 7069, w)
    script(ink, 2, 23, 5, 5, 7070, w)
    ink.poly([(48, 2), (62, 16), (48, 30), (34, 16)], w).poly([(48, 5), (59, 16), (48, 27), (37, 16)], (0, 0, 0, 0))
    ink.poly([(48, 7), (54, 16), (52, 22), (44, 22), (42, 16), (46, 14)], w).poly([(48, 14), (50, 18), (48, 21), (46, 18)], (0, 0, 0, 0))
    ink.oval(8, 36, 24, 52, w).oval(12, 40, 20, 48, (0, 0, 0, 0)).rect(14, 50, 18, 58, w).poly([(6, 56), (26, 56), (20, 61), (12, 61)], w)
    script(ink, 34, 38, 20, 2, 7071, w, 4)
    a = ink.array()
    a[(soft(7072, 9, 4) > 0.74), 3] = 0
    a[a[..., 3] == 0, :3] = 1.0
    return a


@tile("pad_marks", "painted on landing pads (alpha, tint), 2 x 2: an arrow, a quarter of a ring, a corner, a number")
def _():
    ink = Ink()
    w = (255, 255, 255, 255)
    ink.poly([(16, 1), (30, 15), (21, 15), (21, 31), (11, 31), (11, 15), (2, 15)], w)
    ink.oval(34, 2, 94, 62, w).oval(41, 9, 87, 55, (0, 0, 0, 0))
    ink.rect(32, 32, 63, 63, (0, 0, 0, 0)).rect(0, 32, 31, 63, (0, 0, 0, 0))
    ink.rect(1, 33, 7, 63, w).rect(1, 33, 31, 39, w)
    ink.d.line((36, 36, 60, 36), fill=w, width=5)
    ink.d.line((58, 36, 58, 60), fill=w, width=5)
    ink.d.line((38, 48, 58, 48), fill=w, width=5)
    a = ink.array()
    a[(soft(7073, 9, 4) > 0.8), 3] = 0
    a[(px(7074) > 0.965), 3] = 0
    a[a[..., 3] == 0, :3] = 1.0
    return a


@tile("pad_signs", "big signs of the script for pads and gates (alpha, tint), 2 x 2")
def _():
    ink = Ink()
    w = (255, 255, 255, 255)
    ink.d.line((6, 5, 6, 26), fill=w, width=5)
    ink.d.line((6, 15, 25, 15), fill=w, width=5)
    ink.d.line((25, 13, 25, 28), fill=w, width=5)
    ink.d.arc((36, 3, 59, 28), 100, 370, fill=w, width=5)
    ink.d.rectangle((45, 13, 50, 18), fill=w)
    ink.d.line((4, 58, 27, 58), fill=w, width=5)
    ink.d.line((10, 44, 10, 58), fill=w, width=5)
    ink.d.line((10, 44, 20, 44), fill=w, width=5)
    ink.d.rectangle((19, 35, 24, 40), fill=w)
    ink.d.line((37, 58, 46, 37), fill=w, width=5)
    ink.d.line((49, 60, 58, 39), fill=w, width=5)
    ink.d.rectangle((36, 36, 40, 40), fill=w)
    a = ink.array()
    a[(soft(7180, 9, 4) > 0.8), 3] = 0
    a[(px(7181) > 0.965), 3] = 0
    a[a[..., 3] == 0, :3] = 1.0
    return a


@tile("pad_line", "a painted line with worn places (alpha, tint), along u; the upper half plain, the lower one striped")
def _():
    a = np.ones((N, N, 4))
    a[..., :3] = rough((240, 240, 240), 7075, 0.06, 0.06)[..., :3]
    a[(YY < 6) | (YY > 25) & (YY < 38) | (YY > 57), 3] = 0
    a[(YY > 31) & (((XX + YY) // 9) % 2 == 0), 3] = 0
    a[(soft(7076, 7, 4) > 0.66), 3] = 0
    a[(px(7077) > 0.94), 3] = 0
    return a


@tile("hose", "ribbed rubber hose with a wire in it (runs along u)")
def _():
    img = rough((52, 52, 54), 7078, 0.12, 0.1)
    mul(img, np.array([0.7, 1.0, 1.35, 1.1])[XX % 4])
    rect(img, 0, 28, N, 32, rgb=(176, 128, 52))
    mul(img, np.array([0.8, 1.0, 1.15, 1.0])[XX % 4])
    return blend(img, (150, 138, 118), np.clip((soft(7079, 5) - 0.6) * 3, 0, 1) * 0.4)


@tile("pump_face", "a fuel pump's face: glass counters, a dial, a hatch, script")
def _():
    img = rough((178, 74, 54), 7080, 0.08, 0.06)
    bevel(img, 1, 1, 63, 63, 1.15, 0.6)
    rect(img, 6, 5, 58, 24, rgb=(40, 42, 44))
    ink = Ink()
    for k in range(2):
        ink.rect(8, 7 + k * 8, 40, 13 + k * 8, (226, 218, 196, 255))
        script(ink, 10, 8 + k * 8, 5, 6, 7081 + k, (44, 40, 38, 255), 1)
        ink.line([(14 + 6 * 1, 7 + k * 8), (20, 13 + k * 8)], (150, 140, 120, 255)).line([(30, 7 + k * 8), (30, 13 + k * 8)], (150, 140, 120, 255))
    ink.oval(43, 7, 56, 20, (226, 218, 196, 255), (150, 124, 72, 255), 2).line([(49, 14), (53, 10)], (150, 40, 30, 255), 2)
    ink.rect(8, 30, 56, 38, (226, 214, 186, 255))
    script(ink, 11, 31, 6, 9, 7084, (150, 50, 36, 255))
    ink.rect(20, 43, 44, 59, (120, 46, 34, 255)).rect(22, 45, 42, 57, (156, 62, 46, 255)).oval(37, 49, 40, 52, (210, 190, 150, 255))
    paste(img, ink.array(), 0, 0)
    img = chipped(img, 7085, 0.13, (110, 74, 56), base=10)
    return runs(img, 7086, 8, (70, 44, 34), 0.5)


@tile("lens_light", "a ribbed lamp lens (draw it full bright, tint it)")
def _():
    img = solid((236, 240, 244))
    d = np.hypot(XX - 31.5, YY - 31.5)
    mul(img, steps(1.06 - 0.3 * np.clip(d / 32, 0, 1) - 0.12 * ((d % 6) < 1.5)))
    return img


# --- Nets, fish, papers -------------------------------------------------------------------------


@tile("net_heap", "nets thrown on a heap: layers of crumpled mesh, light (tint it)")
def _():
    img = rough((112, 102, 78), 7087, 0.3, 0.12, 5)
    for k in range(4):
        wx, wy = (soft(7088 + k, 3) - 0.5) * 34, (soft(7098 + k, 3) - 0.5) * 34
        x, y = XX + wx + k * 3, YY + wy + k * 5
        a, b = (x + y) % 9.0, (x - y) % 9.0
        on = (a < 1.5) | (b < 1.5)
        knot = (np.minimum(a, 9 - a) < 1.8) & (np.minimum(b, 9 - b) < 1.8)
        there = soft(7108 + k, 3) > 0.3 + 0.08 * k
        q = 0.7 + 0.1 * k
        shadow = np.roll(on & there, 1, 0) & ~on
        img[shadow, :3] *= 0.75
        c = np.array((214, 202, 166)) / 255 * q
        img[on & there, :3] = c
        img[knot & there, :3] = np.clip(c * 1.25, 0, 1)
    fold = np.sin((XX + (soft(7120, 3) - 0.5) * 40) * 0.2 + YY * 0.12)
    return mul(img, steps(1.0 + 0.22 * fold))


@tile("net_rope", "a cargo net of thick rope, four meshes (alpha)")
def _():
    img = clear()
    base = solid((172, 142, 98))
    m = (XX % 32 < 6) | (YY % 32 < 6)
    f = np.where(YY % 32 < 6, np.array([0.55, 0.95, 1.2, 1.15, 0.9, 0.55])[np.clip(YY % 32, 0, 5)], np.array([0.6, 1.0, 1.25, 1.1, 0.85, 0.5])[np.clip(XX % 32, 0, 5)])
    f = f * (0.86 + 0.28 * (((XX + YY) % 5) < 3))
    knot = np.hypot(XX % 32 - 2.5, YY % 32 - 2.5) < 5
    f = np.where(knot, 1.15 - 0.09 * np.hypot(XX % 32 - 1.5, YY % 32 - 1.5), f)
    mul(base, f)
    img[..., :3] = base[..., :3]
    img[m | knot, 3] = 1
    return stain(img, 7089, 0.2)


def fish_pic(ink, x, y, l, c, seed):
    """A fish from the side, its head to the left."""
    r = rng(seed)
    d = tuple(int(v * 0.6) for v in c)
    li = tuple(min(255, int(v * 1.3)) for v in c)
    h = l * 0.3
    ink.poly([(x, y), (x + l * 0.14, y - h * 0.42), (x + l * 0.38, y - h * 0.52), (x + l * 0.66, y - h * 0.3), (x + l * 0.8, y - h * 0.1), (x + l, y - h * 0.5), (x + l * 0.95, y),
              (x + l, y + h * 0.5), (x + l * 0.8, y + h * 0.1), (x + l * 0.62, y + h * 0.36), (x + l * 0.36, y + h * 0.5), (x + l * 0.12, y + h * 0.34)], c + (255,))
    ink.poly([(x + l * 0.06, y - h * 0.24), (x + l * 0.38, y - h * 0.52), (x + l * 0.8, y - h * 0.12), (x + l * 0.4, y - h * 0.16)], d + (255,))
    ink.line([(x + l * 0.2, y + h * 0.18), (x + l * 0.6, y + h * 0.16)], li + (255,))
    ink.poly([(x + l * 0.36, y - h * 0.5), (x + l * 0.5, y - h * 0.78), (x + l * 0.58, y - h * 0.36)], d + (255,))
    ink.arc(x + l * 0.08, y - h * 0.36, x + l * 0.24, y + h * 0.36, 280, 80, d + (255,))
    ink.rect(x + l * 0.08, y - h * 0.12, x + l * 0.08 + 1, y - h * 0.12 + 1, (240, 236, 210, 255)).rect(x + l * 0.08 + 1, y - h * 0.12, x + l * 0.08 + 1, y - h * 0.12, (16, 16, 18, 255))
    for k in range(int(l * 0.7)):
        px_, py_ = x + l * (0.26 + 0.44 * r.random()), y + h * (r.random() - 0.5) * 0.5
        ink.d.point((px_, py_), fill=(li if r.random() < 0.5 else d) + (255,))


FISH = [(150, 170, 176), (176, 186, 180), (120, 146, 150), (196, 160, 130), (170, 176, 140)]


@tile("fish_heap", "fresh fish lying on ice")
def _():
    img = rough((206, 220, 224), 7090, 0.1, 0.14, 8)
    ink = Ink()
    for k, (x, y, l) in enumerate(((2, 8, 34), (30, 13, 32), (6, 21, 36), (26, 27, 34), (0, 34, 34), (30, 40, 32), (6, 47, 36), (28, 54, 34), (-6, 58, 34))):
        fish_pic(ink, x, y + 1, l, (60, 72, 78), 7100 + k)
        fish_pic(ink, x, y, l, FISH[k % 5], 7100 + k)
    return paste(img, ink.array(), 0, 0)


@tile("fish_row", "three fish side by side (alpha), heads to the left")
def _():
    ink = Ink()
    for k in range(3):
        fish_pic(ink, 1, 10 + k * 21, 62, FISH[(k * 2) % 5], 7120 + k)
    a = ink.array()
    a[a[..., 3] == 0, :3] = (0.5, 0.56, 0.58)
    return a


@tile("fish_smoked", "smoked fish hanging by their tails (alpha), three")
def _():
    ink = Ink(back=(0, 0, 0, 0))
    for k in range(3):
        fish_pic(ink, 1, 10 + k * 21, 60, [(178, 122, 58), (150, 96, 46), (192, 140, 74)][k], 7130 + k)
    a = np.rot90(ink.array(), 1).copy()
    ink2 = Ink()
    for k in range(3):
        ink2.line([(10 + k * 21, 0), (10 + k * 21, 8)], (186, 160, 116, 255))
    paste(a, ink2.array(), 0, 0)
    a[a[..., 3] == 0, :3] = (0.55, 0.38, 0.2)
    return a


@tile("ice", "crushed ice and wet salt")
def _():
    b, s, who = cells(7140, 60)
    img = solid((196, 214, 222))
    mul(img, (0.86 + 0.26 * rng(7141).random(60))[who])
    mul(img, np.where(s - b < 1.4, 0.78, 1.0))
    return mul(img, 1.0 + (px(7142) - 0.5) * 0.08)


@tile("crab_back", "a harbour crab from above (alpha)")
def _():
    ink = Ink()
    c, d, l = (176, 96, 62, 255), (110, 54, 38, 255), (214, 142, 96, 255)
    for s in (-1, 1):
        for k in range(4):
            y = 26 + k * 7
            ink.line([(32 + s * 14, y), (32 + s * 25, y - 5 + k * 3), (32 + s * 30, y + 2 + k * 3)], d, 3).line([(32 + s * 14, y - 1), (32 + s * 25, y - 6 + k * 3)], c, 1)
        ink.line([(32 + s * 12, 22), (32 + s * 22, 12)], d, 4).oval(32 + s * 22 - 6, 2, 32 + s * 22 + 6, 15, c, d).poly([(32 + s * 22 - 1, 1), (32 + s * 22 + 1, 1), (32 + s * 22, 8)], (0, 0, 0, 0))
    ink.poly([(18, 22), (46, 22), (52, 32), (44, 46), (32, 50), (20, 46), (12, 32)], c).poly([(20, 24), (44, 24), (46, 28), (32, 32), (18, 28)], l)
    ink.oval(24, 34, 28, 38, d).oval(36, 34, 40, 38, d).oval(26, 19, 28, 22, (20, 18, 18, 255)).oval(36, 19, 38, 22, (20, 18, 18, 255))
    a = shaded(ink.array(), 7143, 0.1)
    a[a[..., 3] == 0, :3] = (0.55, 0.32, 0.22)
    return a


@tile("gauge_scale", "a tide gauge: white board, marks and numbers in the script, red at the top, stained below")
def _():
    img = rough((226, 222, 208), 7144, 0.06, 0.06)
    ink = Ink()
    k_ = (44, 42, 42, 255)
    for y in range(0, N, 4):
        w = 26 if y % 16 == 0 else 14 if y % 8 == 0 else 8
        ink.rect(4, y, 4 + w, y + 1, (178, 52, 38, 255) if y < 16 else k_)
    for y in range(0, N, 16):
        script(ink, 36, y + 3, 10, 3, 7145 + y, (178, 52, 38, 255) if y < 16 else k_, 2)
    paste(img, ink.array(), 0, 0)
    img = chipped(img, 7149, 0.2, (120, 104, 84), base=9)
    return blend(img, (112, 124, 92), np.clip((YY / N - 0.55) * 1.4 + (soft(7150, 6) - 0.5) * 0.6, 0, 1) * 0.6)


@tile("dial", "a round scale's face (alpha outside): marks, a hand, a maker's sign")
def _():
    ink = Ink()
    ink.oval(0, 0, 63, 63, (146, 116, 62, 255)).oval(3, 3, 60, 60, (92, 72, 40, 255)).oval(4, 4, 59, 59, (230, 222, 200, 255))
    for t in range(40):
        a = t * math.pi * 2 / 40
        r0 = 19 if t % 5 == 0 else 23
        ink.line([(31.5 + r0 * math.cos(a), 31.5 + r0 * math.sin(a)), (31.5 + 26 * math.cos(a), 31.5 + 26 * math.sin(a))], (54, 48, 44, 255), 2 if t % 5 == 0 else 1)
    script(ink, 20, 40, 6, 5, 7151, (150, 56, 40, 255))
    ink.line([(28, 38), (43, 14)], (30, 28, 28, 255), 3).oval(28, 28, 35, 35, (146, 116, 62, 255), (60, 48, 30, 255))
    return stain(ink.array(), 7152, 0.18)


@tile("ledger", "an open book: lines of script, columns, a ribbon")
def _():
    img = rough((226, 214, 184), 7153, 0.06, 0.05)
    ink = Ink()
    for x0 in (3, 35):
        for k in range(9):
            y = 5 + k * 6
            ink.line([(x0, y + 5), (x0 + 26, y + 5)], (172, 156, 128, 255))
            script(ink, x0, y, 4, int(rng(7154 + k + x0).integers(3, 7)), 7155 + k + x0, (62, 54, 60, 255), 1)
        ink.line([(x0 + 20, 3), (x0 + 20, 60)], (186, 110, 90, 255))
    paste(img, ink.array(), 0, 0)
    f = 1.0 - 0.42 * np.exp(-((XX - 31.5) / 3.5) ** 2)
    mul(img, f)
    rect(img, 27, 0, 30, N, rgb=(160, 52, 44))
    bevel(img, 0, 0, N, N, 1.05, 0.7)
    return stain(img, 7156, 0.15)


@tile("chart", "a sea chart: a coast, depths, courses, a ring from a mug")
def _():
    img = rough((214, 200, 164), 7157, 0.06, 0.05)
    f = soft(7158, 3, 4)
    land = f > 0.6
    img[land, :3] = rough((186, 158, 110), 7159, 0.08, 0.06)[land, :3]
    edge = land ^ np.roll(land, 1, 0) | land ^ np.roll(land, 1, 1)
    img[edge, :3] = (0.36, 0.28, 0.2)
    for lv in (0.52, 0.42, 0.3):
        m = f > lv
        e = (m ^ np.roll(m, 1, 0)) | (m ^ np.roll(m, 1, 1))
        img[e, :3] = img[e, :3] * 0.5 + np.array((0.36, 0.5, 0.52)) * 0.5
    ink = Ink()
    ink.line([(4, 58), (20, 40), (34, 44), (58, 12)], (168, 52, 40, 255), 1).oval(56, 9, 61, 14, None, (168, 52, 40, 255))
    ink.oval(40, 40, 58, 58, None, (150, 112, 70, 120), 2)
    for k in range(8):
        a = k * math.pi / 4
        ink.line([(12, 12), (12 + (8 if k % 2 == 0 else 5) * math.cos(a), 12 + (8 if k % 2 == 0 else 5) * math.sin(a))], (70, 58, 48, 255))
    script(ink, 24, 4, 5, 7, 7160, (70, 58, 48, 255))
    paste(img, ink.array(), 0, 0)
    for x in (21, 42):
        line_v(img, x, 0.84)
    line_h(img, 32, 0.84)
    bevel(img, 0, 0, N, N, 1.05, 0.65)
    return stain(img, 7161, 0.25)


@tile("sooty", "boards black and shiny from smoke, the grain along u")
def _():
    img = planks((62, 50, 40), 7162, 4, 0.24, 0.4)
    return blend(img, (120, 84, 48), np.clip((soft(7163, 5, 3) - 0.66) * 4, 0, 1) * 0.45)


@tile("carved", "carved wood, painted long ago, light (tint it): flowing cuts along u")
def _():
    img = rough((224, 216, 200), 7164, 0.08, 0.06)
    w = YY + 5 * np.sin(XX * 0.12) + 3 * np.sin(XX * 0.27 + 1.0)
    f = np.array([0.55, 0.85, 1.05, 1.15, 1.1, 1.0, 0.86])[(w.astype(int)) % 7]
    mul(img, f)
    img = chipped(img, 7165, 0.24, board((132, 108, 80), 7166, 0.2, 0), base=8)
    return stain(img, 7167, 0.25)


@tile("buoy_paint", "a buoy's painted iron, light (tint it): a white band, script, bird droppings, rust below")
def _():
    img = rough((222, 218, 208), 7168, 0.07, 0.05)
    ink = Ink()
    script(ink, 4, 24, 14, 5, 7169, (70, 62, 58, 255), 4)
    paste(img, ink.array(), 0, 0, 0.9)
    line_h(img, 14, 0.7)
    line_h(img, 46, 0.7)
    img = chipped(img, 7170, 0.2, (116, 68, 44), base=8)
    img = runs(img, 7171, 7, (236, 234, 226), 0.8, 24, 3)
    return blend(img, (122, 70, 44), np.clip((YY / N - 0.7) * 2.2 + (soft(7172, 6) - 0.5) * 0.7, 0, 1) * 0.8)
