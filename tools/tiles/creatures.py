"""Phase 34: the tiles of the beasts of the dry sea and of the machine that keeps them company.

A hide is painted as one sees the animal from its side: the top row is the ridge of the back, the
bottom row the middle of the belly, u runs along the body (it may be mirrored to go on). Light and
nearly grey where the sculptor tints it. Membranes carry their own alpha; glows: alpha = brightness.
"""
from paintkit import *


def light(v=0.86):
    return solid((255 * v, 255 * v, 255 * v))


def dots(img, seed, count, r0, r1, f, y0=0, y1=N, soft_edge=1.0):
    """Round spots, wrapped along u."""
    r = rng(seed)
    a = np.zeros((N, N))
    for _ in range(count):
        cx, cy, rad = r.random() * N, y0 + r.random() * (y1 - y0), r0 + r.random() * (r1 - r0)
        dx = np.abs(XX + 0.5 - cx)
        d = np.hypot(np.minimum(dx, N - dx), YY + 0.5 - cy)
        a = np.maximum(a, np.clip((rad - d) / soft_edge + 0.5, 0, 1))
    return mul(img, 1.0 + (f - 1.0) * a)


def ribs(img, every, f=0.8, wave=0.0, seed=1):
    """Fine folds round the body (lines across u)."""
    off = (soft(seed, 3) - 0.5) * wave
    m = (XX + off * every) % every
    f2 = np.where(m < 1.0, f, np.where(m < 2.0, 1.0 + (1 - f) * 0.6, 1.0))
    return mul(img, f2)


def line_glow(widths):
    img = np.ones((N, N, 4))
    d = np.abs(YY - 31.5) / 31.5
    a = np.zeros((N, N))
    for w, k in widths:
        a += np.clip(1 - d / w, 0, 1) ** 1.6 * k
    img[..., 3] = np.clip(a, 0, 1)
    return img


# --- Hides ------------------------------------------------------------------------------------------------


@tile("strider_hide", "saltstrider: thin skin over bones, dapples along the back (tinted)")
def _():
    img = rough((222, 216, 206), 41, 0.07, 0.06, 5)
    y = YY / (N - 1.0)
    dots(img, 42, 26, 2.0, 5.0, 0.62, 0, 30, 1.4)
    dots(img, 43, 40, 0.8, 2.2, 0.72, 10, 46, 1.0)
    ribs(img, 9, 0.88, 0.7, 44)
    # Salt that has dried on the ridge.
    crust = (soft(45, 9) > 0.62) & (YY < 9 + 9 * soft(46, 5))
    img[crust, :3] = np.clip(img[crust, :3] * 0.3 + 0.72, 0, 1)
    return mul(img, 1.06 - 0.1 * np.abs(y - 0.4))


@tile("strider_plate", "saltstrider: a horny shield of its back, growth lines, salt in the grooves (tinted)")
def _():
    img = rough((200, 194, 184), 51, 0.1, 0.08, 5)
    d = np.hypot(XX - 31.5, (YY - 70) * 0.8)
    w = (d + (soft(52, 4) - 0.5) * 6) % 7
    mul(img, np.where(w < 1.2, 0.66, np.where(w < 2.4, 1.16, 1.0)))
    mul(img, 1.12 - 0.34 * np.clip(YY / 63.0, 0, 1) ** 2)
    m = (soft(53, 10) > 0.74) & (w < 2.4)
    img[m, :3] = np.array([0.95, 0.95, 0.93])
    img[60:, :, :3] *= 0.7
    return img


@tile("shin", "beasts: horny shins and claws, ringed, chipped (tinted)")
def _():
    img = rough((206, 200, 190), 61, 0.1, 0.1, 6)
    r = rng(62)
    x = 0
    while x < N:
        w = int(r.integers(4, 9))
        img[:, x % N, :3] *= 0.6
        img[:, (x + 1) % N, :3] = np.clip(img[:, (x + 1) % N, :3] * 1.14, 0, 1)
        x += w
    scratches(img, 63, 16, 1.2, 8)
    return mul(img, 1.08 - 0.22 * YY / 63.0)


@tile("jaw_hide", "fogjaw: a wet, dense coat, darker along the back, mottled flanks (tinted)")
def _():
    img = rough((206, 210, 214), 71, 0.09, 0.09, 6)
    # Short strokes of hair, all lying backwards.
    r = rng(72)
    f = np.ones((N, N))
    for _ in range(520):
        x, y, l = r.integers(0, N), r.integers(0, N), r.integers(3, 9)
        k = r.uniform(0.82, 1.16)
        for i in range(l):
            f[(y + i // 4) % N, (x + i) % N] *= k
    mul(img, np.clip(f, 0.7, 1.3))
    dots(img, 73, 16, 2.0, 6.0, 0.7, 0, 34, 2.4)
    dots(img, 74, 16, 1.0, 3.0, 1.18, 20, 52, 1.4)
    # The wet shine high on the flank.
    return mul(img, 1.0 + 0.26 * np.exp(-((YY - 15 - 3 * np.sin(XX * 0.2)) / 4.0) ** 2))


@tile("jaw_scar", "old fogjaw: a hide of scars, bald places, healed cuts (tinted)")
def _():
    img = rough((190, 192, 194), 81, 0.14, 0.12, 5)
    r = rng(82)
    f = np.ones((N, N))
    for _ in range(360):
        x, y, l = r.integers(0, N), r.integers(0, N), r.integers(3, 8)
        k = r.uniform(0.76, 1.12)
        for i in range(l):
            f[(y + i // 3) % N, (x + i) % N] *= k
    mul(img, np.clip(f, 0.62, 1.25))
    for k in range(9):
        x, y, a, l = r.integers(0, N), r.integers(0, N), r.uniform(-0.9, 0.9), r.integers(10, 26)
        for i in range(l):
            px_, py_ = int(x + i) % N, int(y + i * a) % N
            img[py_, px_, :3] = img[py_, px_, :3] * 0.3 + np.array([0.86, 0.74, 0.72]) * 0.7
            img[(py_ + 1) % N, px_, :3] *= 0.7
            if i % 5 == 2:
                img[(py_ - 1) % N, px_, :3] = [0.8, 0.7, 0.68]
    bald = soft(83, 5) > 0.8
    img[bald, :3] = img[bald, :3] * 0.4 + np.array([0.66, 0.6, 0.6]) * 0.6
    return img


@tile("ray_back", "veilray: velvet skin, freckles of light and dark (tinted)")
def _():
    img = rough((196, 204, 214), 91, 0.12, 0.05, 4)
    b, s, w = cells(92, 34)
    mul(img, 1.0 + 0.22 * np.clip(1 - (s - b) / 2.2, 0, 1))
    dots(img, 93, 30, 0.8, 1.8, 1.55)
    return dots(img, 94, 12, 2.0, 4.0, 0.7)


@tile("ray_veil", "veilray: a wing one sees through, veins that branch to its edge (see-through, tinted)")
def _():
    img = np.ones((N, N, 4))
    a = 0.42 + 0.14 * (soft(101, 4) - 0.5)
    for k in range(9):
        x = 4 + k * 7
        path = x + 2.4 * np.sin(YY * 0.12 + k) + (soft(102 + k, 3) - 0.5) * 4
        d = np.abs(XX - path)
        a += np.clip(1 - d / 1.3, 0, 1) * (0.34 - 0.2 * YY / 63.0)
        fork = np.abs(XX - path - (YY - 26) * 0.16)
        a += np.clip(1 - fork / 1.1, 0, 1) * 0.2 * (YY > 26)
    a *= np.clip((66 - YY - 7 * soft(110, 7)) / 14.0, 0, 1) * 0.75 + 0.25
    img[..., 3] = np.clip(a, 0, 1)
    img[..., :3] = np.clip(0.8 + 0.5 * (a - 0.42), 0, 1)[..., None]
    return img


@tile("fin", "beasts: a fin: rays and skin between them, frayed at the edge (see-through, tinted)")
def _():
    img = np.ones((N, N, 4))
    k = 8
    m = (XX + 3.0 * np.sin(YY * 0.05)) % k
    ray = m < 1.6
    a = np.where(ray, 0.92, 0.46 + 0.16 * soft(111, 6))
    edge = 63 - 11 * np.repeat(value_noise(112, 16)[:1, :], N, 0) - np.where(ray, 0, 7 * np.sin(np.clip((m - 1.6) / (k - 1.6), 0, 1) * math.pi))
    a = np.where(YY > edge, 0.0, a)
    holes = (soft(113, 9) > 0.93) & ~ray & (YY > 24)
    a = np.where(holes, 0.0, a)
    img[..., 3] = a
    v = np.where(ray, 0.68, 0.94) * (1.0 - 0.18 * YY / 63.0)
    v = np.where((YY > edge - 2.5) & (a > 0), v * 1.2, v)
    img[..., :3] = np.clip(v, 0, 1)[..., None]
    return img


@tile("fin_torn", "old beasts: a fin in rags (see-through, tinted)")
def _():
    img = np.ones((N, N, 4))
    k = 9
    m = (XX + 2.0 * np.sin(YY * 0.09)) % k
    ray = m < 1.8
    a = np.where(ray, 0.95, 0.6)
    edge = 62 - 34 * np.repeat(value_noise(121, 9)[:1, :], N, 0) ** 1.4 - np.where(ray, -6, 9 * np.sin(np.clip((m - 1.8) / (k - 1.8), 0, 1) * math.pi))
    a = np.where(YY > edge, 0.0, a)
    a = np.where((soft(122, 7) > 0.8) & ~ray & (YY > 14), 0.0, a)
    img[..., 3] = a
    img[..., :3] = np.where(ray, 0.6, 0.86)[..., None]
    return img


@tile("limestone", "limecrab: a shell like the rock it lies among: pitted lime, lichen, salt (its own colours, tinted)")
def _():
    img = rough((186, 180, 166), 131, 0.2, 0.14, 5)
    h = soft(132, 6, 4)
    relief(img, h * 5, 0.32)
    b, s, w = cells(133, 9)
    crack = np.clip(1 - (s - b) / 1.3, 0, 1)
    mul(img, 1 - 0.42 * crack)
    dots(img, 134, 34, 0.7, 1.9, 0.6)
    lichen = (soft(135, 7) > 0.78)
    img[lichen, :3] = img[lichen, :3] * 0.5 + np.array([0.60, 0.60, 0.36]) * 0.5
    li2 = (soft(136, 9) > 0.86)
    img[li2, :3] = img[li2, :3] * 0.4 + np.array([0.80, 0.56, 0.34]) * 0.6
    salt = (soft(137, 8) > 0.8)
    img[salt, :3] = np.clip(img[salt, :3] * 0.5 + 0.46, 0, 1)
    return img


@tile("crab_leg", "limecrab: a leg's armour: ridged lime, bristles at the joint (tinted)")
def _():
    img = rough((198, 184, 166), 141, 0.14, 0.12, 6)
    relief(img, soft(142, 9, 3) * 4, 0.3)
    dots(img, 143, 26, 0.8, 2.0, 1.22, 0, 40)
    dots(img, 144, 20, 0.8, 1.8, 0.66, 14, 64)
    img[:, :3, :3] *= 0.6
    img[:, 60:, :3] *= 0.62
    r = rng(145)
    for _ in range(26):
        y, x = r.integers(0, N), r.integers(50, 60)
        img[y, x:x + 4, :3] = [0.36, 0.3, 0.24]
    return mul(img, 1.1 - 0.4 * YY / 63.0)


@tile("crab_soft", "limecrab: the soft of its back and belly, folds, veins (tinted)")
def _():
    img = rough((224, 188, 176), 151, 0.12, 0.06, 4)
    ribs(img, 10, 0.72, 1.2, 152)
    b, s, w = cells(153, 16)
    v = np.clip(1 - (s - b) / 1.2, 0, 1)
    img[..., :3] = img[..., :3] * (1 - 0.3 * v[..., None]) + np.array([0.62, 0.30, 0.34]) * 0.3 * v[..., None]
    return img


@tile("coral", "the mother's back: dead reef, tubes and brains of lime (tinted)")
def _():
    img = rough((206, 196, 180), 161, 0.16, 0.12, 5)
    b, s, w = cells(162, 60)
    mul(img, 0.72 + 0.4 * np.clip(b / 4.2, 0, 1))
    m = b < 1.4
    img[m, :3] *= 0.55
    a = soft(163, 5) > 0.7
    img[a, :3] = img[a, :3] * 0.6 + np.array([0.42, 0.58, 0.54]) * 0.4
    p = soft(164, 6) > 0.8
    img[p, :3] = img[p, :3] * 0.6 + np.array([0.80, 0.46, 0.42]) * 0.4
    return img


@tile("mother_plate", "the mother: a plate of her armour: thick, layered, scored by a hundred storms (tinted)")
def _():
    img = rough((172, 162, 148), 171, 0.18, 0.12, 5)
    relief(img, soft(172, 5, 4) * 6, 0.3)
    d = YY + (soft(173, 3) - 0.5) * 14
    w = d % 10
    mul(img, np.where(w < 1.4, 0.62, np.where(w < 2.8, 1.16, 1.0)))
    r = rng(174)
    for _ in range(7):
        x, y, a, l = r.integers(0, N), r.integers(0, N), r.uniform(-1.2, 1.2), r.integers(8, 24)
        for i in range(l):
            img[int(y + i * a) % N, (x + i) % N, :3] *= 0.6
            img[int(y + i * a + 1) % N, (x + i) % N, :3] = np.clip(img[int(y + i * a + 1) % N, (x + i) % N, :3] * 1.24, 0, 1)
    dots(img, 175, 12, 1.4, 3.0, 1.32)
    dots(img, 176, 12, 0.6, 1.3, 0.44)
    g = soft(177, 6) > 0.8
    img[g, :3] = img[g, :3] * 0.6 + np.array([0.34, 0.46, 0.42]) * 0.4
    return img


@tile("feather", "dockgull: small feathers lying over each other (tinted)")
def _():
    img = rough((238, 236, 230), 181, 0.04, 0.05, 6)
    for row in range(11):
        for col in range(9):
            cx, cy = col * 8 + (row % 2) * 4, row * 6
            dx = np.abs(XX - cx)
            d = np.hypot(np.minimum(dx, N - dx) / 4.2, (YY - cy) / 5.0)
            rim = (d > 0.82) & (d < 1.06) & (YY > cy)
            img[rim, :3] *= 0.86
    return img


@tile("pinion", "dockgull: a wing: quills and their vanes, the tips apart (see-through at the edge, tinted)")
def _():
    img = rough((236, 236, 232), 191, 0.05, 0.06, 6)
    k = 9
    m = XX % k
    mul(img, np.where(m < 1, 0.66, np.where(m < 2, 1.06, 1.0 - 0.012 * m)))
    mul(img, 1.0 - 0.38 * np.clip((YY - 38) / 26.0, 0, 1))
    img[:14, :, :3] = np.clip(img[:14, :, :3] * (1.0 - 0.12 * ((YY[:14] // 5) % 2))[..., None], 0, 1)
    tip = 63 - 4 * ((XX // k * 7) % 3) - 7 * np.abs(m - k / 2) / (k / 2)
    img[YY > tip, 3] = 0
    return img


@tile("fur", "quaycat: a soft short coat (tinted)")
def _():
    img = rough((232, 230, 226), 201, 0.05, 0.07, 8)
    r = rng(202)
    f = np.ones((N, N))
    for _ in range(620):
        x, y, l = r.integers(0, N), r.integers(0, N), r.integers(2, 6)
        k = r.uniform(0.86, 1.12)
        for i in range(l):
            f[(y + i // 3) % N, (x + i) % N] *= k
    return mul(img, np.clip(f, 0.75, 1.2))


@tile("fur_tabby", "quaycat: the stripes of a tabby (tinted)")
def _():
    img = rough((230, 224, 212), 211, 0.05, 0.08, 8)
    wave = 5 * np.sin(YY * 0.13) + (soft(212, 4) - 0.5) * 9
    m = (XX + wave) % 12
    strong = np.clip((54 - YY) / 20.0, 0, 1)
    mul(img, 1 - 0.55 * strong * np.clip(1 - np.abs(m - 4) / 2.6, 0, 1))
    mul(img, 1 - 0.4 * np.clip(1 - YY / 6.0, 0, 1))
    return img


@tile("fur_patch", "quaycat: great patches of three colours (its own colours)")
def _():
    img = rough((236, 230, 220), 221, 0.04, 0.07, 8)
    a, b = soft(222, 3, 3), soft(223, 3, 3)
    m = (a > 0.56) & (YY < 52)
    img[m, :3] = rough((196, 112, 52), 224, 0.12, 0.1)[m, :3]
    m = (b > 0.64) & (YY < 50)
    img[m, :3] = rough((58, 50, 48), 225, 0.12, 0.1)[m, :3]
    return img


@tile("cat_face", "quaycat: a face from the front: nose, whisker spots, a mild mouth (tinted, what is not painted stays clear)")
def _():
    img = clear()
    def dot(x, y, c, w=2, h=2):
        img[y:y + h, x:x + w, :3] = np.array(c) / 255.0
        img[y:y + h, x:x + w, 3] = 1
    dot(28, 30, (196, 116, 112), 8, 3)
    dot(30, 33, (170, 92, 92), 4, 2)
    dot(31, 35, (92, 62, 58), 2, 5)
    for k in range(7):
        dot(31 - k, 40 + min(k, 6 - k) // 2, (92, 62, 58), 1, 1)
        dot(32 + k, 40 + min(k, 6 - k) // 2, (92, 62, 58), 1, 1)
    for x, y in ((20, 34), (17, 37), (21, 38), (42, 34), (45, 37), (41, 38)):
        dot(x, y, (120, 100, 92), 1, 1)
    return img


@tile("deep_hide", "deepsinger: skin like a night sky: smooth, long scars, barnacles in clusters (tinted)")
def _():
    img = rough((150, 160, 176), 231, 0.16, 0.05, 3)
    r = rng(232)
    for _ in range(12):
        x, y, a, l = r.integers(0, N), r.integers(0, N), r.uniform(-0.35, 0.35), r.integers(14, 40)
        for i in range(l):
            p = (int(y + i * a) % N, (x + i) % N)
            img[p[0], p[1], :3] = np.clip(img[p[0], p[1], :3] * 1.3, 0, 1)
    for _ in range(6):
        cx, cy = r.integers(0, N), r.integers(0, 40)
        for _ in range(9):
            x, y = int(cx + r.normal() * 4) % N, int(cy + r.normal() * 3) % N
            img[y, x, :3] = [0.80, 0.80, 0.74]
            img[(y + 1) % N, x, :3] *= 0.6
            img[y, (x + 1) % N, :3] = [0.62, 0.62, 0.58]
    dots(img, 233, 26, 0.7, 1.4, 1.5)
    return img


@tile("deep_belly", "deepsinger: the long grooves of its throat (tinted)")
def _():
    img = rough((206, 210, 206), 241, 0.09, 0.05, 4)
    w = (YY + 1.4 * np.sin(XX * 0.1)) % 8
    mul(img, np.where(w < 1.6, 0.5, np.where(w < 3.0, 0.8, np.where(w < 4.2, 1.1, 1.0))))
    return img


@tile("maw", "beasts: gums, tongue, the wet inside of a mouth (its own colours)")
def _():
    img = rough((112, 46, 58), 251, 0.2, 0.08, 5)
    ribs(img, 9, 0.76, 0.6, 252)
    return mul(img, 1.2 - 0.7 * YY / 63.0)


@tile("tooth", "beasts: ivory, yellow at the root (tinted)")
def _():
    img = rough((240, 234, 214), 261, 0.06, 0.05, 6)
    img[..., :3] *= (np.array([1.0, 1.0, 1.0]) * (1 - 0.4 * np.clip(YY / 63.0, 0, 1))[..., None] + np.array([0.86, 0.66, 0.4]) * (0.4 * np.clip(YY / 63.0, 0, 1))[..., None])
    return img


@tile("weed", "dead kelp and rags of net that hang from old beasts (see-through holes, tinted)")
def _():
    img = rough((150, 142, 112), 271, 0.2, 0.14, 5)
    a = np.zeros((N, N))
    for k in range(6):
        path = 5 + k * 11 + 4 * np.sin(YY * 0.11 + k * 2)
        wide = 3.4 - 2.2 * YY / 63.0 + 1.2 * np.sin(YY * 0.4 + k)
        a = np.maximum(a, (np.abs(XX - path) < wide) & (YY < 44 + (k * 13) % 20))
    img[..., 3] = a
    return img


# --- Eyes ----------------------------------------------------------------------------------------------------


def eye(iris, pupil, rim, slit=0.0, ring=None, blind=False):
    img = np.zeros((N, N, 4))
    d = np.hypot(XX - 31.5, YY - 31.5)
    img[d <= 31.5] = [*(np.array(rim) / 255.0), 1]
    m = d <= 26
    a = np.arctan2(YY - 31.5, XX - 31.5)
    f = 0.8 + 0.3 * np.sin(a * 13 + d * 0.3) * 0.5 + 0.4 * np.clip(1 - d / 26, 0, 1)
    for c in range(3):
        img[..., c] = np.where(m, np.clip(iris[c] / 255.0 * f, 0, 1), img[..., c])
    if ring:
        m2 = (d > 21) & (d <= 26)
        img[m2, :3] = np.array(ring) / 255.0
    if blind:
        c = soft(299, 5)
        img[m, :3] = np.clip(0.62 + 0.3 * c[m][:, None], 0, 1)
        return img
    w = np.abs(XX - 31.5) / 9.0 if slit == 0 else np.abs(XX - 31.5) / (slit * np.clip(1 - (np.abs(YY - 31.5) / 24.0) ** 2, 0, 1) + 1e-6)
    p = d <= 11 if slit == 0 else (w < 1) & (np.abs(YY - 31.5) < 24)
    img[p, :3] = np.array(pupil) / 255.0
    h = np.hypot(XX - 22, YY - 20) <= 4.5
    img[h, :3] = [1, 1, 1]
    return img


@tile("eye_strider", "saltstrider: a great dark eye with a pale ring")
def _():
    return eye((96, 72, 44), (12, 12, 16), (40, 34, 32), 0.0, (196, 178, 130))


@tile("eye_jaw", "fogjaw: an eye that throws the light back")
def _():
    return eye((226, 214, 92), (18, 16, 10), (30, 28, 30), 5.0, (250, 246, 170))


@tile("eye_blind", "old fogjaw: a white eye")
def _():
    return eye((200, 204, 206), (0, 0, 0), (60, 50, 52), blind=True)


@tile("eye_cat", "quaycat: an eye (tinted)")
def _():
    return eye((236, 236, 236), (14, 16, 18), (50, 44, 42), 6.0)


@tile("eye_deep", "deepsinger: an old eye, gold in the dark")
def _():
    return eye((206, 160, 84), (10, 10, 18), (70, 78, 92), 0.0, (120, 96, 60))


@tile("eye_crab", "crabs: a polished bead")
def _():
    img = rough((30, 26, 30), 281, 0.1, 0.02)
    img[np.hypot(XX - 20, YY - 18) < 8, :3] = [0.92, 0.95, 1.0]
    img[np.hypot(XX - 42, YY - 46) < 5, :3] = [0.42, 0.40, 0.46]
    return img


# --- Lights (alpha = brightness, tinted) ------------------------------------------------------------------------------


@tile("glow_line", "beasts: a line of light along u, soft to both sides (alpha = brightness; tinted)")
def _():
    return line_glow(((1.0, 0.36), (0.42, 0.75)))


@tile("glow_dots", "beasts: a row of small lights along u (alpha = brightness; tinted)")
def _():
    img = np.ones((N, N, 4))
    a = np.zeros((N, N))
    for k, (r, s) in enumerate(((13, 1.0), (8, 0.8), (11, 0.95), (6, 0.7))):
        d = np.hypot(XX - 8 - k * 16, YY - 31.5)
        a = np.maximum(a, np.clip(1 - d / r, 0, 1) ** 1.3 * s + (d < r * 0.38) * s)
    img[..., 3] = np.clip(a, 0, 1)
    return img


@tile("glow_vein", "beasts: light in branching veins, brightest at the top (alpha = brightness; tinted)")
def _():
    img = np.ones((N, N, 4))
    a = np.zeros((N, N))
    for k in range(5):
        path = 7 + k * 12.5 + 3 * np.sin(YY * 0.1 + k * 1.7)
        a += np.clip(1 - np.abs(XX - path) / 2.0, 0, 1) * (1 - YY / 70.0)
        for s in (-1, 1):
            fork = path + s * (YY - 20) * 0.2
            a += np.clip(1 - np.abs(XX - fork) / 1.5, 0, 1) * (YY > 20) * (0.8 - YY / 90.0)
    a += soft(291, 5) * 0.08
    img[..., 3] = np.clip(a, 0, 1)
    return img


@tile("glow_crack", "beasts: light out of cracks and joints (alpha = brightness; tinted)")
def _():
    img = np.ones((N, N, 4))
    b, s, w = cells(301, 11)
    a = np.clip(1 - (s - b) / 3.2, 0, 1) ** 1.2 + np.clip(1 - (s - b) / 9.0, 0, 1) * 0.3
    img[..., 3] = np.clip(a * (0.6 + 0.6 * soft(302, 4)), 0, 1)
    return img


@tile("glow_heart", "a small spark in the shape of a heart (alpha = brightness; tinted)")
def _():
    img = np.ones((N, N, 4))
    x, y = (XX - 31.5) / 19.0, (31.5 - YY) / 19.0 + 0.1
    f = (x * x + y * y - 1) ** 3 - x * x * y ** 3
    img[..., 3] = np.clip(0.5 - f * 14.0, 0, 1)
    d = np.hypot(XX - 31.5, YY - 31.5) / 31.5
    img[..., 3] = np.maximum(img[..., 3], np.clip(1 - d, 0, 1) ** 2 * 0.28)
    return img


# --- The machine -------------------------------------------------------------------------------------------------------------


@tile("ward_shell", "the warden: white enamel over steel, seams, small print, worn edges")
def _():
    img = rough((206, 210, 212), 311, 0.05, 0.05, 5)
    for x0, y0, x1, y1 in ((0, 0, 40, 30), (40, 0, 64, 30), (0, 30, 24, 64), (24, 30, 64, 64)):
        inset(img, x0, y0, x1, y1, 1.08, 0.62)
        for px_, py_ in ((x0 + 3, y0 + 3), (x1 - 5, y0 + 3), (x0 + 3, y1 - 5), (x1 - 5, y1 - 5)):
            rivet(img, px_, py_)
    img[8:12, 6:26, :3] = [0.62, 0.18, 0.16]
    img[36:38, 30:52, :3] *= 0.5
    img[40:41, 30:46, :3] *= 0.6
    runs(img, 312, 5, (96, 74, 56), 0.35, 26)
    e = np.minimum(np.minimum(XX % 40, YY % 30), 6) / 6.0
    chip = (soft(313, 9) > 0.86) & (e < 0.5)
    img[chip, :3] = [0.34, 0.36, 0.38]
    return img


@tile("ward_dark", "the warden: machinery under its shell: ribs, hoses, bolts")
def _():
    img = rough((62, 66, 72), 321, 0.16, 0.1, 6)
    for y in range(0, 64, 8):
        line_h(img, y, 0.5)
        line_h(img, y + 1, 1.35)
    for x in (9, 30, 51):
        rect(img, x, 0, x + 5, 64, factor=0.62)
        line_v(img, x + 1, 1.5)
    r = rng(322)
    for _ in range(12):
        rivet(img, int(r.integers(2, 60)), int(r.integers(2, 60)))
    img[20:23, 38:48, :3] = [0.72, 0.52, 0.16]
    return img


@tile("ward_rod", "the warden: a polished rod, oil at the seal")
def _():
    v = 0.52 + 0.4 * np.exp(-((YY - 20) / 9.0) ** 2) + 0.14 * np.exp(-((YY - 50) / 6.0) ** 2)
    img = np.ones((N, N, 4))
    img[..., :3] = v[..., None] * np.array([0.92, 0.96, 1.0])
    img[:, :5, :3] *= 0.4
    img[:, 58:, :3] *= 0.5
    return img


@tile("ward_joint", "the warden: a round joint, bolts in a ring")
def _():
    img = rough((120, 124, 130), 331, 0.08, 0.06)
    d = np.hypot(XX - 31.5, YY - 31.5)
    mul(img, np.where(d > 27, 0.55, np.where(d > 24, 1.3, np.where((d > 10) & (d < 12.5), 0.5, 1.0))))
    for k in range(8):
        a = k * math.pi / 4
        rivet(img, int(31.5 + 18 * math.cos(a)), int(31.5 + 18 * math.sin(a)))
    img[d < 8, :3] = [0.2, 0.21, 0.23]
    return img


@tile("ward_field", "the warden: the wall of a field (alpha = brightness; tinted)")
def _():
    img = np.ones((N, N, 4))
    b, s, w = cells(341, 26)
    a = 0.16 + 0.5 * np.clip(1 - (s - b) / 2.0, 0, 1) + 0.08 * ((YY // 2) % 2)
    img[..., 3] = np.clip(a, 0, 1)
    return img


@tile("ward_lens", "the warden: the glass of its eye: rings in the dark")
def _():
    img = np.zeros((N, N, 4))
    d = np.hypot(XX - 31.5, YY - 31.5)
    v = np.where(d < 31.5, 0.10 + 0.10 * ((d // 4) % 2) + 0.10 * np.clip(1 - d / 31.5, 0, 1), 0)
    img[..., :3] = v[..., None] * np.array([0.9, 1.0, 1.15])
    img[..., 3] = d < 31.5
    img[np.hypot(XX - 21, YY - 19) < 6, :3] = [0.66, 0.74, 0.82]
    return img


@tile("net", "an old fishing net: knotted meshes with holes")
def _():
    img = np.zeros((N, N, 4))
    a, b = (XX + YY) % 16, (XX - YY) % 16
    rope = (a < 2) | (b < 2)
    knot = ((a < 3) | (a > 14)) & ((b < 3) | (b > 14))
    v = 0.62 + 0.3 * soft(361, 12) - 0.18 * ((XX + YY // 2) % 3 == 0)
    img[..., :3] = v[..., None] * np.array([0.86, 0.80, 0.62])
    img[knot, :3] *= 0.74
    img[..., 3] = rope | knot
    return img


@tile("ward_glow", "the warden: slits of light in a row (alpha = brightness; tinted)")
def _():
    img = np.ones((N, N, 4))
    a = np.zeros((N, N))
    for k in range(4):
        d = np.abs(XX - 8 - 16 * k)
        e = np.clip((np.abs(YY - 31.5) - 18) / 6.0, 0, 1)
        a = np.maximum(a, np.clip(1 - (d - 1.5) / 5.0, 0, 1) ** 1.5 * (1 - e))
    img[..., 3] = a
    return img
