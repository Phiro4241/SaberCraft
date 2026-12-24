"""Phase 34: more tiles for the second chapter's people: armour, uniforms, the droids' plates, and the
clothes of a few single persons.

What is tinted by the wardrobe is light and nearly grey, everything else has its own colours.
"""
from gen_interior_textures import *
from people import clear, cloth, disc, face, folds, leather, light, metal, mul, pocket, put, ragged, soft_line, stitches, torso, wear, weave

INK = (30, 30, 34)

DIGITS = {
    "0": ("###", "#.#", "#.#", "#.#", "###"), "1": (".#.", "##.", ".#.", ".#.", "###"), "2": ("###", "..#", "###", "#..", "###"),
    "3": ("###", "..#", ".##", "..#", "###"), "4": ("#.#", "#.#", "###", "..#", "..#"), "5": ("###", "#..", "###", "..#", "###"),
    "6": ("###", "#..", "###", "#.#", "###"), "7": ("###", "..#", ".#.", ".#.", ".#."), "8": ("###", "#.#", "###", "#.#", "###"),
    "9": ("###", "#.#", "###", "..#", "###"), "-": ("...", "...", "###", "...", "..."),
}


def digits(img, text, x, y, size, rgb, seed=0, worn=0.0):
    """Stencilled figures; {worn}: how much of the paint has gone."""
    r = rng(seed + 1)
    for n, ch in enumerate(text):
        for j, row in enumerate(DIGITS[ch]):
            for i, c in enumerate(row):
                if c != "#":
                    continue
                for a in range(size):
                    for b in range(size):
                        if r.random() >= worn:
                            px, py = x + (n * 4 + i) * size + a, y + j * size + b
                            if 0 <= px < TILE and 0 <= py < TILE:
                                img[py, px, :3] = [v / 255.0 for v in rgb]


def plate(img, x0, y0, x1, y1, rgb, light_=1.22, dark_=0.62, rivets=True, round_=0.86):
    """A piece of armour laid on: its own colour, a rim, bolts in the corners."""
    x0, y0, x1, y1 = max(0, x0), max(0, y0), min(TILE, x1), min(TILE, y1)
    rect(img, x0, y0, x1, y1, rgb)
    hgrad_round(img, round_, x0, x1, y0, y1)
    vgrad(img, 1.07, 0.9, x0, x1, y0, y1)
    bevel(img, x0, y0, x1, y1, light_, dark_, 1)
    if rivets and x1 - x0 > 9 and y1 - y0 > 6:
        for x in (x0 + 2, x1 - 4):
            for y in (y0 + 2, y1 - 4):
                rivet(img, x, y)


def chipped(img, seed, amount=0.5, under=(120, 118, 114)):
    """Paint gone in flakes, mostly along {noise}: the metal below shows."""
    n = fbm(seed, 4, 6)
    m = n > 0.79 - 0.13 * amount
    for c in range(3):
        img[..., c] = np.where(m, under[c] / 255.0 * (0.85 + 0.3 * n), img[..., c])
    edge = np.roll(m, 1, 0) & ~m
    img[..., :3][edge] *= 0.7


def undersuit(seed, rgb=(30, 31, 35)):
    img = solid(rgb)
    grain(img, seed, 0.08)
    for y in range(0, 64, 3):
        line_h(img, y, 0.78)
    return img


# --- Faces and skins ------------------------------------------------------------------------------------


@tile("face_burn", "people: an old face, a burn scar across both eyes (tinted)")
def _():
    img = face(3700, age=0.9, jaw=0.3)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    band = np.exp(-((ys - 30 - 1.5 * np.sin(xs / 5.0)) / 4.6) ** 2)
    n = fbm(3701, 4, 8)
    m = np.clip(band * (0.65 + n * 0.8), 0, 1)
    img[..., 0] = np.clip(img[..., 0] * (1 + 0.02 * m), 0, 1)
    img[..., 1] *= 1 - 0.30 * m
    img[..., 2] *= 1 - 0.30 * m
    # Taut, shining threads in the scar.
    for i in range(9):
        r = rng(3702 + i)
        y = r.uniform(24, 36)
        x = r.uniform(0, 44)
        soft_line(img, x, y, x + r.uniform(8, 20), y + r.uniform(-3, 3), 1.0, r.choice((-0.2, 0.14)))
    return img


@tile("scales", "people: skin of the tide folk: small scales, darker spots (tinted)")
def _():
    img = light(0.9)
    grain(img, 3705, 0.05)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    row = (ys // 5).astype(int)
    u = ((xs + (row % 2) * 4) % 8) - 4
    v = (ys % 5)
    d = np.hypot(u / 4.0, (v - 1) / 4.5)
    mul(img, (d > 0.86).astype(float), -0.16)
    mul(img, np.clip(0.5 - d, 0, 1), 0.10)
    r = rng(3706)
    for _i in range(12):
        disc(img, r.uniform(0, 64), r.uniform(0, 64), r.uniform(2, 4.5), factor=0.84)
    return img


@tile("fin", "people: a fin: rays and thin skin between them, a ragged edge (tinted, cut out)")
def _():
    img = light(0.78)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    ray = np.abs(((xs + ys * 0.25) % 11) - 5.5)
    mul(img, np.clip(1 - ray / 1.6, 0, 1), 0.3)
    mul(img, np.clip(1 - np.abs(ray - 2.6) / 1.2, 0, 1), -0.2)
    mul(img, 1 - ys / 64, -0.18)
    for x in range(TILE):
        a = abs(((x + 2) % 11) - 5.5)
        img[:int(4 + a * 2.2 + 5 * abs(x - 32) / 32), x, 3] = 0
    return img


@tile("face_tall", "people: a long smooth face: three broad bands of colour over the brow, one down past each eye, slits for a nose (tinted)")
def _():
    img = face(3790, nose=0.0, chin=False)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    for k in range(3):
        y = 3 + k * 8 + np.floor(np.abs(xs - 31.5) / 4.0) * 1.0
        mul(img, ((ys > y) & (ys < y + 4 - k * 0.5)).astype(float) * (np.abs(xs - 31.5) > 5 + k * 5), -0.3)
    for s in (-1, 1):
        x = 31.5 + s * 24
        mul(img, ((np.abs(xs - x) < 2.5) & (ys > 25) & (ys < 52)).astype(float), -0.3)
        rect(img, 31 + s * 3, 37, 32 + s * 3, 42, factor=0.45)
    return img


@tile("skin_tall", "people: skin of the tall ones: broad bands of colour running back over the head (tinted)")
def _():
    img = light(0.93)
    grain(img, 3791, 0.04)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    for k in range(3):
        y = 5 + k * 11 + np.floor(3.0 * np.sin(xs / 64.0 * 2 * np.pi + k))
        mul(img, ((ys > y) & (ys < y + 5 - k)).astype(float), -0.3)
    return img


@tile("tattoo", "people: a bare forearm with an old blue tattoo: an anchor, waves (tinted)")
def _():
    img = light(0.94)
    grain(img, 3708, 0.035)
    ink = (0.42, 0.52, 0.62)
    m = np.zeros((TILE, TILE), bool)
    m[36:56, 31:34] = True
    m[40:42, 25:40] = True
    for a in range(0, 181, 4):
        x = 32 + 10 * math.cos(math.radians(a))
        y = 48 + 9 * math.sin(math.radians(a))
        m[int(y):int(y) + 2, int(x):int(x) + 2] = True
    for a in range(0, 360, 12):
        m[int(33 + 3 * math.sin(math.radians(a))), int(32 + 3 * math.cos(math.radians(a)))] = True
    for x in range(8, 58):
        m[int(61 + 1.5 * math.sin(x / 2.6)), x] = True
    for c in range(3):
        img[..., c] = np.where(m, img[..., c] * ink[c], img[..., c])
    return img


# --- The one in black --------------------------------------------------------------------------------------


@tile("shadow_front", "people: the black robe, developed further: crossed layers, plates, a belt with a red buckle")
def _():
    img = solid((30, 28, 33))
    weave(img, 0.10, 2)
    grain(img, 3710, 0.12)
    # Three layers crossed over the chest, each edge catching light.
    for k, off in enumerate((0, 7, 14)):
        soft_line(img, 6 + off, 0, 34 + off * 0.5, 40, 1.6, -0.5)
        soft_line(img, 5 + off, 0, 33 + off * 0.5, 40, 1.0, 0.75)
    for k, off in enumerate((0, 8)):
        soft_line(img, 58 - off, 0, 35 - off * 0.3, 26, 1.4, -0.45)
        soft_line(img, 59 - off, 0, 36 - off * 0.3, 26, 1.0, 0.7)
    # A strap with small plates, slanting.
    for i in range(5):
        x, y = 10 + i * 9, 34 - i * 6
        plate(img, x, max(0, y), x + 8, max(3, y + 5), (62, 59, 66), 1.35, 0.55, False)
    # The belt, wide; its buckle lit.
    rect(img, 0, 42, 64, 52, (46, 42, 46))
    bevel(img, 0, 42, 64, 52, 1.45, 0.5, 1)
    stitches(img, 0, 44, 64, 44, 1.5)
    rect(img, 26, 40, 38, 54, (84, 80, 86))
    bevel(img, 26, 40, 38, 54, 1.4, 0.5, 1)
    rect(img, 29, 44, 35, 50, (120, 18, 20))
    rect(img, 30, 45, 34, 49, (246, 66, 54))
    rect(img, 31, 46, 33, 48, (255, 170, 150))
    for x in (6, 14, 46, 54):
        rect(img, x, 44, x + 5, 50, (32, 29, 32))
        bevel(img, x, 44, x + 5, 50, 1.5, 0.5, 1)
    folds(img, 3711, ((8, 54, 6, 64, 3), (22, 54, 20, 64, 3), (44, 54, 46, 64, 3), (56, 54, 58, 64, 3)), 0.5)
    return img


@tile("shadow_cloth", "people: heavy black cloth in folds, falling (tinted)")
def _():
    img = light(0.62)
    weave(img, 0.10, 2)
    grain(img, 3713, 0.1)
    xs = np.mgrid[0:TILE, 0:TILE][1].astype(float)
    ys = np.mgrid[0:TILE, 0:TILE][0].astype(float)
    f = np.sin(xs / 4.6 + 0.8 * np.sin(ys / 19.0)) + 0.5 * np.sin(xs / 2.3 + 1.2 + ys / 40)
    mul(img, f, 0.22)
    return img


@tile("shadow_torn", "people: the same black cloth with a torn, burnt hem (tinted, cut out)")
def _():
    img = light(0.62)
    weave(img, 0.10, 2)
    grain(img, 3714, 0.1)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    f = np.sin(xs / 4.6 + 0.8 * np.sin(ys / 19.0)) + 0.5 * np.sin(xs / 2.3 + 1.2 + ys / 40)
    mul(img, f, 0.22)
    r = rng(3715)
    n = value_noise(3716, 9)[0]
    for x in range(TILE):
        e = int(62 - 15 * n[x] ** 1.5 - r.integers(0, 3))
        img[e:, x, 3] = 0
        img[max(0, e - 3):e, x, :3] *= 0.6
    for _i in range(5):
        x, y = int(r.uniform(6, 56)), int(r.uniform(30, 48))
        rect(img, x, y, x + 2, y + int(r.uniform(3, 8)))
        img[y:y + int(r.uniform(4, 9)), x:x + 2, 3] = 0
    return img


@tile("shadow_plate", "people: a black shoulder plate: ridges, scored edges")
def _():
    img = solid((44, 42, 48))
    grain(img, 3717, 0.12)
    for y in (0, 15, 30, 45):
        rect(img, 0, y, 64, y + 15, factor=1.0 + 0.10 * (y // 15 % 2))
        line_h(img, y, 1.55)
        line_h(img, y + 1, 1.25)
        line_h(img, y + 14, 0.5)
    rect(img, 29, 0, 35, 64, factor=1.18)
    line_v(img, 29, 1.3)
    line_v(img, 35, 0.6)
    scratches(img, 3718, 16, 1.7, 9)
    return img


@tile("shadow_mask", "people: the dark mask, worked finer: brow plate, red slit, cheek vents, a scored grille")
def dark_mask():
    img = solid((34, 32, 37))
    grain(img, 3719, 0.09)
    hgrad_round(img, 0.62)
    # The hood's shade round it.
    rect(img, 0, 0, 64, 5, (13, 12, 15))
    rect(img, 0, 0, 4, 64, (13, 12, 15))
    rect(img, 60, 0, 64, 64, (13, 12, 15))
    # The brow plate, coming down to a point over the slit.
    for x in range(5, 59):
        e = 21 - abs(x - 31.5) * 0.18
        rect(img, x, 7, x + 1, int(e), factor=1.25)
        rect(img, x, int(e), x + 1, int(e) + 1, factor=0.45)
    line_v(img, 31, 1.45, 6, 21)
    line_v(img, 32, 1.45, 6, 21)
    # The slit.
    rect(img, 10, 23, 54, 31, (12, 8, 10))
    rect(img, 12, 25, 52, 29, (92, 12, 12))
    rect(img, 13, 26, 51, 28, (238, 42, 34))
    rect(img, 28, 26, 36, 28, (255, 156, 130))
    # Cheek plates with vents.
    for s in (-1, 1):
        for k in range(4):
            y = 35 + k * 5
            x = 32 + s * (12 + k)
            a, b = (x - 8, x + 2) if s < 0 else (x - 2, x + 8)
            rect(img, a, y, b, y + 2, (8, 8, 10))
            line_h(img, y + 2, 1.5, int(a), int(b))
        soft_line(img, 32 + s * 24, 33, 32 + s * 10, 62, 1.4, -0.5)
    rect(img, 27, 36, 37, 60, (54, 51, 58))
    bevel(img, 27, 36, 37, 60, 1.4, 0.5, 1)
    for y in range(39, 58, 3):
        line_h(img, y, 0.4, 28, 36)
    scratches(img, 3720, 10, 1.5, 8)
    return img


def broken(img):
    """Where the mask is gone: all right of a jagged line, as one looks at it."""
    cut = np.zeros((TILE, TILE), bool)
    steps = [30, 31, 33, 31, 34, 37, 36, 33, 32, 34, 38, 41, 39, 37, 40, 45]
    for y in range(TILE):
        cut[y, steps[y // 4] + (y % 4) // 2:] = True
    return cut


@tile("mask_broken", "people: the dark mask with one side broken away, its edge still glowing (cut out)")
def _():
    img = dark_mask()
    cut = broken(img)
    for k, c in ((3, (70, 30, 26)), (2, (150, 48, 30)), (1, (236, 120, 60))):
        edge = np.zeros_like(cut)
        for d in range(1, k + 1):
            edge |= np.roll(cut, -d, 1)
        edge &= ~cut
        edge[:, 58:] = False
        n = value_noise(3722 + k, 16) > (0.25 if k > 1 else 0.5)
        for i in range(3):
            img[..., i] = np.where(edge & n, c[i] / 255.0, img[..., i])
    # Cracks running into what is left.
    for x0, y0, x1, y1 in ((30, 14, 16, 8), (31, 44, 14, 52), (26, 50, 18, 60)):
        soft_line(img, x0, y0, x1, y1, 1.0, -0.8)
        soft_line(img, x0, y0 + 1, x1, y1 + 1, 0.9, 0.5)
    # The slit flickers only in part.
    rect(img, 12, 25, 20, 29, (60, 10, 12))
    img[..., 3] = np.where(cut, 0.0, img[..., 3])
    return img


# --- Armour ---------------------------------------------------------------------------------------------------


@tile("shock_helmet", "people: marks of a shock trooper's helmet over the white one: a red brow, stripes (cut out)")
def _():
    img = clear()
    red = (164, 34, 30)
    rect(img, 9, 5, 55, 17, red)
    rect(img, 29, 5, 35, 17, (226, 226, 230))
    for x in range(14, 50):
        y = 42 + abs(x - 32) // 6
        rect(img, x, y + 2, x + 1, y + 4, red)
    rect(img, 6, 34, 9, 52, red)
    rect(img, 55, 34, 58, 52, red)
    m = img[..., 3] > 0
    n = fbm(3725, 4, 8)
    img[..., 3] = np.where(m & (n > 0.27), 1.0, 0.0)
    mul(img, n - 0.5, 0.4)
    return img


@tile("shock_marks", "people: marks of a shock trooper's armour over the white plates: red bars (cut out)")
def _():
    img = clear()
    red = (164, 34, 30)
    rect(img, 6, 3, 20, 23, red)
    rect(img, 44, 3, 58, 7, red)
    rect(img, 14, 33, 50, 37, red)
    n = fbm(3726, 4, 8)
    img[..., 3] = np.where((img[..., 3] > 0) & (n > 0.27), 1.0, 0.0)
    mul(img, n - 0.5, 0.4)
    return img


@tile("scout_helmet", "people: a scout's helmet, front: white, a broad dark visor, a long chin")
def _():
    img = armour_white(3727)
    vgrad(img, 1.05, 0.88)
    hgrad_round(img, 0.8)
    # The peak over the visor, the visor itself: wide, low at the sides.
    rect(img, 4, 17, 60, 21, factor=0.8)
    line_h(img, 16, 1.1, 4, 60)
    for x in range(7, 57):
        low = 33 + int(abs(x - 31.5) * 0.2)
        rect(img, x, 21, x + 1, low, (20, 23, 28))
        if (x + 4) % 23 < 5:
            rect(img, x, 23, x + 1, 26, (74, 90, 108))
    line_h(img, 21, 0.6, 7, 57)
    # The long muzzle with its slots.
    rect(img, 20, 38, 44, 60, factor=1.03)
    bevel(img, 20, 38, 44, 60, 1.08, 0.72, 1)
    for y in range(43, 57, 4):
        rect(img, 25, y, 39, y + 2, (62, 66, 74))
    for s in (-1, 1):
        disc(img, 32 + s * 21, 46, 5, (92, 97, 106))
        disc(img, 32 + s * 21, 46, 2.6, (46, 49, 55))
    stain(img, 3728, 0.35, 6, (0.8, 0.7, 0.55))
    return img


@tile("scout_torso", "people: a scout's front: a black suit, a light breastplate, pouches, a dusty scarf's edge")
def _():
    img = undersuit(3729, (36, 38, 42))
    plate(img, 12, 5, 52, 25, (222, 224, 226), 1.06, 0.74, False)
    seam(img, 32, 6, 32, 24, 0.72)
    rect(img, 15, 15, 27, 21, (72, 76, 84))
    for i, c in enumerate(((190, 120, 50), (206, 206, 206), (90, 130, 160))):
        rect(img, 17 + i * 3, 17, 19 + i * 3, 19, c)
    for s in (0, 1):
        x = 4 + s * 48
        rect(img, x, 0, x + 8, 34, (88, 80, 66))
        stitches(img, x + 1, 0, x + 1, 34, 1.4)
        stitches(img, x + 6, 0, x + 6, 34, 1.4)
    rect(img, 0, 42, 64, 50, (92, 84, 70))
    bevel(img, 0, 42, 64, 50, 1.2, 0.6, 1)
    for x in (3, 14, 41, 52):
        plate(img, x, 40, x + 9, 53, (120, 111, 92), 1.2, 0.62, False)
        line_h(img, 45, 0.6, x, x + 9)
    rect(img, 27, 41, 37, 51, (150, 150, 148))
    bevel(img, 27, 41, 37, 51, 1.2, 0.6, 1)
    stain(img, 3730, 0.3, 6, (0.9, 0.8, 0.62))
    return img


HEAVY = (92, 98, 104)
HEAVY_LIGHT = (190, 192, 190)


@tile("heavy_helmet", "people: a heavy trooper's helmet, front: thick grey plate, two small lenses, a wide breather")
def _():
    img = solid(HEAVY)
    grain(img, 3732, 0.08)
    hgrad_round(img, 0.72)
    plate(img, 6, 3, 58, 22, (116, 122, 128), 1.2, 0.6)
    rect(img, 28, 3, 36, 22, (190, 150, 52))
    line_v(img, 28, 0.6, 3, 22)
    line_v(img, 36, 0.6, 3, 22)
    rect(img, 6, 24, 58, 36, (22, 23, 26))
    for x in (12, 40):
        rect(img, x, 26, x + 12, 34, (96, 20, 12))
        rect(img, x + 1, 27, x + 11, 33, (224, 92, 34))
        rect(img, x + 2, 28, x + 6, 30, (255, 196, 120))
    # The breather: a drum with a grille, hoses going back from it.
    plate(img, 14, 40, 50, 62, (70, 74, 80), 1.3, 0.55, False)
    for x in range(18, 47, 4):
        rect(img, x, 44, x + 2, 58, (16, 17, 19))
    for x in (2, 54):
        for y in range(42, 60, 3):
            rect(img, x, y, x + 8, y + 2, (54, 56, 60))
            line_h(img, y, 1.4, x, x + 8)
    chipped(img, 3733, 0.2, (150, 150, 146))
    return img


@tile("heavy_side", "people: a heavy trooper's helmet, sides and back: plates, a bolt, a vent")
def _():
    img = solid(HEAVY)
    grain(img, 3734, 0.08)
    plate(img, 4, 3, 60, 26, (116, 122, 128), 1.2, 0.6)
    plate(img, 4, 28, 60, 52, (100, 106, 112), 1.2, 0.6)
    disc(img, 32, 40, 8, (70, 74, 80))
    disc(img, 32, 40, 5, (140, 142, 142))
    disc(img, 32, 40, 2.4, (44, 46, 50))
    for y in range(55, 62, 3):
        rect(img, 8, y, 56, y + 1, factor=0.5)
    chipped(img, 3735, 0.2, (150, 150, 146))
    return img


@tile("heavy_torso", "people: a heavy trooper's chest: overlapping plates, a yellow stripe, warning marks, valves")
def _():
    img = undersuit(3736)
    plate(img, 2, 0, 62, 28, (116, 122, 128), 1.22, 0.58)
    rect(img, 6, 3, 14, 25, (190, 150, 52))
    digits(img, "08", 42, 6, 2, (226, 224, 214), 3737, 0.15)
    plate(img, 20, 8, 38, 22, (70, 74, 80), 1.3, 0.55, False)
    for i, c in enumerate(((210, 80, 40), (220, 180, 70), (120, 150, 160))):
        disc(img, 25 + i * 4.5, 13, 1.6, c)
    rect(img, 23, 17, 35, 19, (20, 20, 22))
    plate(img, 7, 30, 57, 40, (102, 108, 114), 1.22, 0.58, False)
    plate(img, 11, 41, 53, 48, (96, 102, 108), 1.22, 0.58, False)
    rect(img, 0, 49, 64, 58, (58, 58, 58))
    for x in range(0, 64, 9):
        plate(img, x, 48, x + 8, 60, (84, 86, 86), 1.3, 0.55, False)
    plate(img, 25, 47, 39, 61, (150, 148, 140), 1.2, 0.6, False)
    chipped(img, 3738, 0.25, (156, 154, 148))
    stain(img, 3739, 0.4, 5, (0.75, 0.6, 0.45))
    return img


@tile("heavy_limb", "people: a heavy trooper's arm or leg: thick plates over a black joint")
def _():
    img = undersuit(3740)
    plate(img, 2, 0, 62, 25, (116, 122, 128), 1.22, 0.58)
    rect(img, 2, 18, 62, 22, (190, 150, 52))
    plate(img, 16, 26, 48, 35, (84, 88, 94), 1.3, 0.55, False)
    plate(img, 2, 36, 62, 60, (104, 110, 116), 1.22, 0.58)
    for y in range(41, 56, 5):
        line_h(img, y, 0.66, 12, 52)
        line_h(img, y + 1, 1.16, 12, 52)
    chipped(img, 3741, 0.25, (156, 154, 148))
    stain(img, 3742, 0.35, 5, (0.75, 0.6, 0.45))
    return img


ELITE = (38, 44, 56)


@tile("elite_helmet", "people: an elite trooper's helmet, front: dark blue steel, one pale cross-shaped visor")
def _():
    img = solid(ELITE)
    grain(img, 3744, 0.06)
    hgrad_round(img, 0.66)
    for x in range(3, 61):
        e = 21 + int(abs(x - 31.5) * 0.25)
        rect(img, x, 2, x + 1, e, factor=1.35)
        rect(img, x, e, x + 1, e + 1, factor=0.45)
    rect(img, 30, 0, 34, 22, (176, 184, 196))
    line_v(img, 30, 0.6, 0, 22)
    rect(img, 8, 27, 56, 33, (10, 12, 16))
    rect(img, 29, 27, 35, 52, (10, 12, 16))
    rect(img, 10, 29, 54, 31, (110, 206, 232))
    rect(img, 31, 29, 33, 50, (86, 176, 208))
    rect(img, 28, 29, 36, 31, (226, 250, 255))
    for s in (-1, 1):
        soft_line(img, 32 + s * 24, 38, 32 + s * 9, 60, 1.6, -0.5)
        soft_line(img, 32 + s * 23, 38, 32 + s * 8, 60, 1.0, 0.6)
        for k in range(3):
            y = 40 + k * 5
            rect(img, min(32 + s * 12, 32 + s * 20), y, max(32 + s * 12, 32 + s * 20), y + 2, (12, 14, 18))
    scratches(img, 3745, 8, 1.5, 7)
    return img


@tile("elite_side", "people: an elite trooper's helmet, sides and back")
def _():
    img = solid(ELITE)
    grain(img, 3746, 0.06)
    rect(img, 0, 0, 64, 24, factor=1.32)
    seam(img, 0, 24, 64, 24, 0.5)
    for x in range(10, 56, 8):
        soft_line(img, x, 28, x + 5, 50, 1.6, -0.4)
    disc(img, 34, 34, 7, (66, 76, 94))
    disc(img, 34, 34, 4, (150, 160, 174))
    disc(img, 34, 34, 2, (24, 28, 36))
    rect(img, 0, 54, 64, 64, (22, 25, 32))
    line_h(img, 54, 1.7)
    return img


@tile("elite_torso", "people: an elite trooper's chest: dark blue plates edged in silver, a pale light at the heart")
def _():
    img = undersuit(3747, (24, 27, 34))
    # A breastplate like a ship's bow.
    for x in range(3, 61):
        e = 34 - int(abs(x - 31.5) * 0.42)
        rect(img, x, 1, x + 1, e, (52, 60, 78))
        rect(img, x, e, x + 1, e + 2, (168, 176, 190))
        rect(img, x, e + 2, x + 1, e + 3, (12, 13, 17))
    hgrad_round(img, 0.72, 3, 61, 1, 34)
    line_v(img, 31, 1.6, 2, 34)
    line_v(img, 32, 1.6, 2, 34)
    disc(img, 32, 15, 5, (22, 26, 34))
    disc(img, 32, 15, 3.6, (112, 206, 232))
    disc(img, 32, 15, 1.8, (232, 252, 255))
    for s in (-1, 1):
        for k in range(3):
            soft_line(img, 32 + s * (10 + k * 5), 5, 32 + s * (13 + k * 4), 18, 1.0, 0.35)
    for k in range(3):
        y = 38 + k * 4
        rect(img, 12 + k * 2, y, 52 - k * 2, y + 3, (46, 53, 68))
        line_h(img, y, 1.5, 12 + k * 2, 52 - k * 2)
    rect(img, 0, 51, 64, 58, (30, 32, 40))
    line_h(img, 51, 2.0)
    line_h(img, 57, 0.5)
    rect(img, 26, 49, 38, 60, (168, 176, 190))
    bevel(img, 26, 49, 38, 60, 1.2, 0.55, 1)
    rect(img, 30, 53, 34, 56, (30, 32, 40))
    return img


@tile("elite_limb", "people: an elite trooper's arm or leg: dark blue plates edged in silver")
def _():
    img = undersuit(3748, (24, 27, 34))
    for y0, y1 in ((0, 25), (36, 61)):
        rect(img, 4, y0, 60, y1, (52, 60, 78))
        hgrad_round(img, 0.7, 4, 60, y0, y1)
        rect(img, 4, y1 - 2, 60, y1, (168, 176, 190))
        line_v(img, 31, 1.5, y0, y1 - 2)
        line_v(img, 32, 0.6, y0, y1 - 2)
    plate(img, 18, 26, 46, 35, (66, 74, 92), 1.4, 0.5, False)
    scratches(img, 3749, 7, 1.4, 7)
    return img


@tile("fort_torso", "people: a fort commander's cuirass: thick rusted steel, salt in the seams, rank squares, worn olive below")
def _():
    img = cloth(3750, 0.4)
    img[..., :3] *= (0.82, 0.86, 0.62)
    plate(img, 1, 0, 63, 30, (112, 110, 108), 1.28, 0.52)
    line_v(img, 31, 0.5, 1, 30)
    line_v(img, 32, 1.3, 1, 30)
    # Rank squares, a dent, old welding.
    for i in range(6):
        c = ((176, 40, 36), (58, 96, 150))[i // 3]
        rect(img, 40 + (i % 3) * 5, 7 + i // 3 * 5, 44 + (i % 3) * 5, 11 + i // 3 * 5, c)
    ellipse(img, 16, 16, 7, 5, factor=0.8)
    ellipse(img, 17, 18, 5, 3, factor=1.2)
    for i in range(6):
        rivet(img, 8 + i * 9, 26)
    plate(img, 6, 32, 58, 41, (100, 98, 95), 1.28, 0.52, False)
    plate(img, 9, 42, 55, 49, (94, 92, 89), 1.28, 0.52, False)
    rect(img, 0, 50, 64, 60, (52, 40, 30))
    bevel(img, 0, 50, 64, 60, 1.35, 0.55, 1)
    rect(img, 23, 48, 41, 62, (166, 140, 82))
    bevel(img, 23, 48, 41, 62, 1.25, 0.55, 1)
    rect(img, 28, 52, 36, 58, (60, 48, 34))
    n = fbm(3751, 4, 5)
    for c, k in ((0, 0.55), (1, 0.30), (2, 0.18)):
        img[..., c] = np.where(n > 0.67, img[..., c] * 0.45 + k * 0.5, img[..., c])
    salt = (fbm(3752, 4, 7) > 0.71)
    img[..., :3] = np.where(salt[..., None], img[..., :3] * 0.4 + 0.5, img[..., :3])
    return img


@tile("fort_plate", "people: a thick steel plate with rust and salt")
def _():
    img = metal(3753, 0.46)
    bevel(img, 0, 0, 64, 64, 1.35, 0.5, 3)
    for x in (6, 56):
        for y in (6, 31, 56):
            disc(img, x, y, 2.4, (150, 146, 140))
            rivet(img, x - 1, y - 1)
    n = fbm(3754, 4, 5)
    for c, k in ((0, 0.52), (1, 0.29), (2, 0.18)):
        img[..., c] = np.where(n > 0.60, img[..., c] * 0.45 + k * 0.5, img[..., c])
    salt = (fbm(3755, 4, 7) > 0.65)
    img[..., :3] = np.where(salt[..., None], img[..., :3] * 0.45 + 0.45, img[..., :3])
    return img


# --- Uniforms and work clothes ------------------------------------------------------------------------------------


@tile("fleet_front", "people: a fleet commander's jacket: slate blue, a cream breast piece, buttons, two rows of pins")
def _():
    img = torso(3757, 0.86)
    img[..., :3] *= (0.36, 0.44, 0.54)
    for y in range(0, 48):
        w = 15 - y * 0.12
        rect(img, 32 - w, y, 32 + w, y + 1, (222, 214, 194))
    weave(img, 0.05)
    for s in (-1, 1):
        for y in range(5, 47, 10):
            disc(img, 32 + s * (12 - y * 0.1), y, 1.7, (196, 160, 84))
    line_v(img, 31, 0.82, 0, 48)
    rect(img, 48, 8, 60, 16, (30, 32, 36))
    for i in range(6):
        c = ((196, 70, 50), (220, 190, 90), (120, 160, 190), (200, 200, 196), (90, 130, 90), (196, 120, 50))[i]
        rect(img, 49 + (i % 3) * 4, 9 + i // 3 * 4, 51 + (i % 3) * 4, 11 + i // 3 * 4, c)
    rect(img, 20, 0, 44, 5, factor=0.86)
    rect(img, 0, 48, 64, 55, (64, 48, 36))
    bevel(img, 0, 48, 64, 55, 1.3, 0.6, 1)
    rect(img, 27, 47, 37, 56, (190, 160, 90))
    bevel(img, 27, 47, 37, 56, 1.2, 0.6, 1)
    return img


@tile("names", "people: a stole hung with small name plates in rows (its own colours)")
def _():
    img = cloth(3759, 0.5)
    img[..., :3] *= (0.62, 0.70, 0.78)
    r = rng(3760)
    for row in range(8):
        for col in range(3):
            x, y = 4 + col * 20 + (row % 2) * 2, 2 + row * 8
            c = [(176, 172, 160), (150, 128, 92), (196, 190, 172), (128, 140, 142)][r.integers(0, 4)]
            rect(img, x, y, x + 15, y + 6, c)
            bevel(img, x, y, x + 15, y + 6, 1.3, 0.55, 1)
            n = int(r.integers(5, 11))
            for k in range(n):
                if r.random() < 0.8:
                    rect(img, x + 2 + k, y + 2, x + 3 + k, y + 4, factor=0.5)
            rect(img, x + 7, y - 1, x + 8, y, (60, 56, 50))
    return img


@tile("patchwork", "people: a cloak of many patches, sewn over many years (its own colours)")
def _():
    img = cloth(3762, 0.8)
    r = rng(3763)
    colours = [(150, 84, 58), (82, 116, 112), (196, 164, 104), (104, 78, 88), (168, 160, 140), (76, 88, 108), (190, 116, 62), (110, 122, 82)]
    xs = [0, 13, 27, 40, 53, 64]
    ys = [0, 11, 24, 38, 51, 64]
    last = -1
    for i in range(5):
        for j in range(5):
            k = int(r.integers(0, len(colours)))
            while k == last:
                k = int(r.integers(0, len(colours)))
            last = k
            c = np.array(colours[k]) / 255.0
            x0, x1 = xs[i] + int(r.integers(-1, 2)) * (i > 0), xs[i + 1]
            y0, y1 = ys[j] + int(r.integers(-1, 2)) * (j > 0), ys[j + 1]
            img[y0:y1, x0:x1, :3] = img[y0:y1, x0:x1, :3] * c * 1.15
            kind = r.integers(0, 4)
            if kind == 0:
                img[y0:y1:4, x0:x1, :3] *= 0.7
            elif kind == 1:
                img[y0:y1, x0:x1:4, :3] *= 1.25
            elif kind == 2:
                img[y0 + 2:y1:5, x0 + 2:x1:5, :3] *= 1.5
            stitches(img, x0, y0, x1, y0, 1.5, 3)
            stitches(img, x0, y0, x0, y1, 1.5, 3)
    np.clip(img, 0, 1, out=img)
    return img


@tile("folk_skirt", "people: a wide skirt with three embroidered bands (its own colours)")
def _():
    img = cloth(3765, 0.86)
    img[..., :3] *= (0.62, 0.22, 0.24)
    xs = np.mgrid[0:TILE, 0:TILE][1].astype(float)
    mul(img, np.sin(xs / 2.6), 0.10)
    for y, c, d in ((18, (226, 176, 74), (54, 110, 112)), (36, (232, 214, 178), (190, 92, 44)), (52, (226, 176, 74), (38, 74, 92))):
        rect(img, 0, y, 64, y + 9, d)
        line_h(img, y, 1.5)
        line_h(img, y + 8, 0.6)
        for x in range(0, 64, 8):
            for k in range(4):
                rect(img, x + 4 - k, y + 1 + k, x + 5 + k, y + 2 + k, c)
                rect(img, x + 4 - k, y + 7 - k, x + 5 + k, y + 8 - k, c)
            rect(img, x + 4, y + 4, x + 5, y + 5, d)
    return img


@tile("crochet", "people: a big knitted shawl: rows of holes, a border (tinted, cut out)")
def _():
    img = light(0.84)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(int)
    mul(img, ((ys % 4) - 1.5) / 3, 0.22)
    mul(img, (((xs + ys // 4 * 2) % 4) - 1.5) / 3, 0.16)
    grain(img, 3767, 0.08)
    hole = ((xs % 8) < 2) & ((ys % 8) < 3) & (ys > 6) & (ys < 58)
    img[..., 3] = np.where(hole, 0.0, 1.0)
    for y in (22, 23, 42, 43):
        img[y, :, :3] *= 1.22
        img[y, :, 3] = 1
    return img


@tile("jedi_front", "people: a light robe crossed over the chest under a brown one, a broad sash with pouches (its own colours)")
def _():
    img = torso(3769, 0.88)
    img[..., :3] *= (0.90, 0.83, 0.69)
    # The crossed inner robe.
    soft_line(img, 18, 0, 36, 34, 1.8, -0.35)
    soft_line(img, 16, 0, 34, 34, 1.0, 0.2)
    soft_line(img, 46, 0, 33, 26, 1.8, -0.35)
    soft_line(img, 48, 0, 35, 26, 1.0, 0.2)
    for y in range(0, 12):
        w = max(0, 7 - y * 0.62)
        rect(img, 32 - w, y, 32 + w, y + 1, (196, 178, 148))
    # The outer one's edges.
    for x in range(0, 13):
        img[:, x, :3] = img[:, x, :3] * (0.48, 0.40, 0.34)
        img[:, 63 - x, :3] = img[:, 63 - x, :3] * (0.48, 0.40, 0.34)
    line_v(img, 12, 1.4)
    line_v(img, 51, 1.4)
    line_v(img, 13, 0.7)
    line_v(img, 50, 0.7)
    # The sash and the belt over it.
    rect(img, 12, 38, 52, 54, (148, 112, 74))
    for y in range(39, 54, 3):
        line_h(img, y, 0.84, 12, 52)
    rect(img, 0, 43, 64, 49, (74, 50, 34))
    bevel(img, 0, 43, 64, 49, 1.3, 0.6, 1)
    rect(img, 29, 41, 35, 51, (196, 188, 168))
    bevel(img, 29, 41, 35, 51, 1.15, 0.6, 1)
    return img


@tile("child_coat", "people: a grey uniform jacket much too big, one badge cut off, tally marks in chalk")
def _():
    img = torso(3771, 0.84)
    img[..., :3] *= (0.50, 0.53, 0.52)
    seam(img, 40, 6, 40, 64, 0.6)
    for y in range(12, 64, 13):
        disc(img, 43, y, 1.7, (178, 176, 166))
    rect(img, 17, 0, 47, 6, factor=0.82)
    line_h(img, 6, 0.6, 17, 47)
    # Where a badge was: darker cloth, threads.
    rect(img, 10, 13, 24, 20, factor=0.72)
    stitches(img, 10, 13, 24, 13, 1.7, 2)
    stitches(img, 10, 20, 24, 20, 1.7, 2)
    # Fives, counted.
    for g, (x, y) in enumerate(((7, 30), (20, 31), (8, 45), (21, 46), (50, 40))):
        n = 5 if g < 4 else 3
        for k in range(min(4, n)):
            rect(img, x + k * 2, y, x + k * 2 + 1, y + 8, (226, 224, 214))
        if n == 5:
            soft_line(img, x - 1, y + 7, x + 8, y + 1, 1.0, 1.6)
    return img


@tile("diver_front", "people: a diver's canvas suit: brass collar bolts, straps, lead weights, a gauge (its own colours)")
def _():
    img = torso(3773, 0.84, 0.10)
    img[..., :3] *= (0.70, 0.60, 0.42)
    rect(img, 0, 0, 64, 9, (172, 126, 66))
    bevel(img, 0, 0, 64, 9, 1.3, 0.55, 1)
    for x in range(4, 64, 11):
        disc(img, x, 4.5, 2.2, (214, 176, 106))
        disc(img, x, 4.5, 1.0, (92, 66, 36))
    for s in (0, 1):
        x = 10 + s * 38
        rect(img, x, 9, x + 6, 64, (74, 54, 40))
        stitches(img, x + 1, 9, x + 1, 64, 1.6)
    for x in (18, 34):
        plate(img, x, 34, x + 12, 46, (112, 114, 116), 1.3, 0.55, False)
        rect(img, x + 4, 32, x + 8, 34, (60, 58, 56))
    disc(img, 32, 21, 7, (172, 126, 66))
    disc(img, 32, 21, 5.4, (232, 226, 204))
    soft_line(img, 32, 21, 35, 17, 0.9, -0.8)
    rect(img, 31, 20, 33, 22, (150, 40, 30))
    stitches(img, 0, 50, 64, 50, 0.6)
    stain(img, 3774, 0.4, 5, (0.7, 0.8, 0.75))
    return img


@tile("diver_limb", "people: a diver's canvas sleeve or trouser: a patch, brass rings (its own colours)")
def _():
    img = cloth(3775, 0.84, 0.10)
    img[..., :3] *= (0.70, 0.60, 0.42)
    folds(img, 3776, ((6, 20, 40, 26, 3), (58, 26, 24, 34, 3), (4, 40, 40, 44, 3)), 0.3)
    rect(img, 18, 22, 46, 40, factor=0.8)
    stitches(img, 18, 22, 46, 22, 1.6)
    stitches(img, 18, 40, 46, 40, 1.6)
    rect(img, 0, 54, 64, 60, (172, 126, 66))
    bevel(img, 0, 54, 64, 60, 1.3, 0.55, 1)
    return img


@tile("diver_helmet", "people: a diver's helmet, front: hammered brass round a thick window with bars")
def _():
    img = solid((176, 130, 70))
    grain(img, 3777, 0.10)
    hgrad_round(img, 0.7)
    vgrad(img, 1.12, 0.82)
    disc(img, 32, 34, 21, (120, 84, 42))
    disc(img, 32, 34, 19, (206, 164, 92))
    disc(img, 32, 34, 15, (24, 40, 44))
    ellipse(img, 26, 28, 6, 4, (96, 142, 146))
    for x in (26, 32, 38):
        rect(img, x - 1, 20, x + 1, 49, (150, 108, 56))
    for a in range(0, 360, 45):
        x, y = 32 + 17.5 * math.cos(math.radians(a)), 34 + 17.5 * math.sin(math.radians(a))
        disc(img, x, y, 1.6, (92, 64, 32))
    stain(img, 3778, 0.4, 6, (0.5, 0.9, 0.75))
    return img


@tile("brass", "people: hammered brass with green in the seams")
def _():
    img = solid((176, 130, 70))
    grain(img, 3779, 0.12)
    n = value_noise(3780, 14)
    mul(img, n - 0.5, 0.35)
    for x in range(5, 64, 13):
        disc(img, x, 58, 2, (214, 176, 106))
    seam(img, 0, 52, 64, 52, 0.55)
    stain(img, 3781, 0.5, 6, (0.5, 0.95, 0.8))
    return img


@tile("racer_front", "people: a racer's suit: slanting bands, a padded chest, a zip (tinted; the pale parts stay pale)")
def _():
    img = torso(3783, 0.9)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    band = ((xs * 0.7 + ys) % 64)
    for a, b, f in ((26, 34, 0.24), (36, 39, 0.24)):
        img[..., :3] = np.where(((band >= a) & (band < b))[..., None], img[..., :3] * f, img[..., :3])
    for y in range(4, 24, 5):
        line_h(img, y, 0.74, 8, 28)
        line_h(img, y + 1, 1.1, 8, 28)
        line_h(img, y, 0.74, 36, 56)
        line_h(img, y + 1, 1.1, 36, 56)
    rect(img, 31, 0, 33, 64, (40, 40, 44))
    stitches(img, 31, 0, 31, 64, 2.6, 2)
    rect(img, 0, 49, 64, 55, (44, 40, 40))
    bevel(img, 0, 49, 64, 55, 1.4, 0.6, 1)
    return img


@tile("racer_back", "people: the back of a racer's suit: a big number in a pale disc (tinted)")
def _():
    img = torso(3785, 0.9)
    disc(img, 32, 24, 17, (238, 234, 222))
    digits(img, "9", 27, 14, 4, INK, 3786, 0.04)
    rect(img, 0, 49, 64, 55, (44, 40, 40))
    bevel(img, 0, 49, 64, 55, 1.4, 0.6, 1)
    return img


@tile("racer_limb", "people: a racer's sleeve or trouser: a stripe down the side, ribs at the joint (tinted)")
def _():
    img = cloth(3787, 0.9)
    rect(img, 26, 0, 38, 64, factor=0.24)
    rect(img, 41, 0, 43, 64, factor=0.24)
    for y in range(22, 38, 4):
        line_h(img, y, 0.6)
        line_h(img, y + 1, 1.15)
    return img


@tile("medic", "people: a medic's armband: a pale wave under a drop on sea green (its own colours)")
def _():
    img = cloth(3789, 0.86)
    img[..., :3] *= (0.30, 0.58, 0.54)
    line_h(img, 3, 1.5)
    line_h(img, 60, 1.5)
    pale = (238, 234, 220)
    for y in range(14, 36):
        w = (y - 14) * 0.42 if y < 30 else (36 - y) * 1.2
        rect(img, 32 - w, y, 32 + w, y + 1, pale)
    for x in range(10, 54):
        y = 45 + 3.0 * math.sin(x / 3.4)
        rect(img, x, y, x + 1, y + 4, pale)
    return img


# --- Droids -----------------------------------------------------------------------------------------------------------


def droid(seed, rgb, wear_=0.4, under=(128, 126, 120)):
    img = solid(rgb)
    grain(img, seed, 0.07)
    chipped(img, seed + 1, wear_, under)
    stain(img, seed + 2, 0.4, 5, (0.72, 0.58, 0.42))
    return img


@tile("dock_body", "people: a dock droid's hull: an access door, a vent, warning stripes, worn paint (tinted)")
def _():
    img = light(0.84)
    grain(img, 3800, 0.07)
    bevel(img, 0, 0, 64, 64, 1.12, 0.6, 2)
    inset(img, 8, 8, 40, 36, 1.12, 0.6)
    rivet(img, 11, 11)
    rivet(img, 36, 11)
    rivet(img, 11, 31)
    rivet(img, 36, 31)
    rect(img, 35, 19, 38, 26, (60, 60, 62))
    for y in range(9, 36, 4):
        rect(img, 45, y, 58, y + 2, (34, 35, 38))
    for x in range(-8, 72, 12):
        for k in range(8):
            rect(img, max(0, x + k), 44 + k, max(0, min(64, x + k + 6)), 45 + k, (38, 36, 34))
    line_h(img, 43, 0.6)
    line_h(img, 52, 0.6)
    chipped(img, 3801, 0.55, (134, 130, 124))
    stain(img, 3802, 0.45, 5, (0.72, 0.55, 0.4))
    return img


@tile("dock_plain", "people: a dock droid's plate, plain (tinted)")
def _():
    img = light(0.84)
    grain(img, 3803, 0.07)
    bevel(img, 0, 0, 64, 64, 1.14, 0.6, 2)
    seam(img, 3, 32, 61, 32, 0.66)
    for x in (6, 56):
        for y in (6, 56):
            rivet(img, x, y)
    chipped(img, 3804, 0.55, (134, 130, 124))
    stain(img, 3805, 0.45, 5, (0.72, 0.55, 0.4))
    return img


@tile("seven_body", "people: an old loader's hull: teal paint nearly gone, a stencilled 17, a dent, a child's sticker")
def _():
    img = solid((70, 122, 118))
    grain(img, 3807, 0.08)
    bevel(img, 0, 0, 64, 64, 1.2, 0.55, 2)
    rect(img, 6, 44, 58, 60, (52, 52, 54))
    inset(img, 6, 44, 58, 60, 1.3, 0.5)
    for x in range(10, 56, 5):
        rect(img, x, 47, x + 2, 57, (24, 25, 27))
    chipped(img, 3809, 0.95, (140, 112, 84))
    digits(img, "17", 12, 9, 6, (232, 222, 196), 3808, 0.10)
    ellipse(img, 52, 34, 6, 4, factor=0.75)
    ellipse(img, 53, 35, 4, 2, factor=1.3)
    # A small paper lamp, stuck on and faded.
    rect(img, 5, 39, 13, 43, (226, 206, 150))
    disc(img, 9, 39, 2.4, (238, 176, 72))
    stain(img, 3810, 0.4, 5, (0.72, 0.55, 0.4))
    return img


@tile("droid_face", "people: a droid's face plate: a dark band for the eyes, a slotted mouth (tinted)")
def _():
    img = light(0.84)
    grain(img, 3812, 0.06)
    bevel(img, 0, 0, 64, 64, 1.14, 0.6, 2)
    rect(img, 4, 16, 60, 38, (20, 22, 25))
    inset(img, 4, 16, 60, 38, 1.6, 0.6)
    for x in range(16, 49, 5):
        rect(img, x, 47, x + 2, 57, (32, 33, 36))
    chipped(img, 3813, 0.45, (134, 130, 124))
    return img


@tile("eye_glow", "people: a droid's round eye: a lit ring round a bright middle (alpha = brightness; tinted)")
def _():
    img = light(1.0)
    ys, xs = np.mgrid[0:TILE, 0:TILE]
    d = np.sqrt((xs + 0.5 - 32) ** 2 + (ys + 0.5 - 32) ** 2)
    a = np.where(d < 13, 1.0, np.where(d < 18, 0.35, np.where(d < 27, 0.85, 0.0)))
    img[..., 3] = a
    return img


@tile("joint", "people: a droid's joint: rings, a bolt, oil (its own colours)")
def _():
    img = metal(3815, 0.42)
    for y in range(0, 64, 8):
        rect(img, 0, y, 64, y + 4, factor=0.7)
        line_h(img, y, 1.5)
    disc(img, 32, 32, 13, (92, 90, 86))
    disc(img, 32, 32, 9, (150, 146, 138))
    disc(img, 32, 32, 4, (40, 38, 36))
    stain(img, 3816, 0.6, 6, (0.4, 0.34, 0.28))
    return img


@tile("tread", "people: a rubber tread (its own colours)")
def _():
    img = solid((44, 44, 46))
    grain(img, 3818, 0.1)
    for y in range(0, 64, 8):
        rect(img, 0, y, 64, y + 5, factor=1.45)
        line_h(img, y, 1.4)
        line_h(img, y + 5, 0.5)
    rect(img, 29, 0, 35, 64, (30, 30, 32))
    return img


@tile("probe_shell", "people: a probe droid's shell: black plates, small ports, seams (its own colours)")
def _():
    img = solid((44, 47, 52))
    grain(img, 3820, 0.1)
    for x, y, w, h in ((2, 2, 28, 18), (33, 2, 28, 18), (2, 23, 18, 20), (23, 23, 38, 20), (2, 46, 34, 16), (39, 46, 22, 16)):
        plate(img, x, y, x + w, y + h, (62, 66, 72), 1.35, 0.5, False)
    r = rng(3821)
    for _i in range(9):
        x, y = int(r.uniform(6, 56)), int(r.uniform(6, 56))
        disc(img, x, y, 2.2, (18, 19, 22))
        disc(img, x, y, 1.1, (130, 134, 140))
    scratches(img, 3822, 12, 1.5, 8)
    return img


@tile("inter_shell", "people: an interrogation droid's shell: smooth black, a red band of ports")
def _():
    img = solid((26, 27, 31))
    grain(img, 3824, 0.06)
    vgrad(img, 1.6, 0.7)
    rect(img, 0, 27, 64, 37, (52, 54, 60))
    line_h(img, 27, 1.5)
    line_h(img, 36, 0.5)
    for x in range(3, 64, 10):
        disc(img, x + 2, 32, 3.2, (12, 12, 14))
        disc(img, x + 2, 32, 1.8, (196, 40, 34))
    for x in (0, 21, 42):
        line_v(img, x, 0.5, 0, 27)
        line_v(img, x + 1, 1.6, 0, 27)
    return img


@tile("chain", "people: a chain of office: flat silver links with a small bow of a ship (cut out)")
def _():
    img = clear()
    for a in range(-90, 271, 1):
        t = math.radians(a)
        x = 32 + 24 * math.cos(t) * (1 if math.sin(t) < 0 else 1 - 0.35 * math.sin(t))
        y = 6 + 34 * max(0, math.sin(t))
        if math.sin(t) >= -0.02:
            k = int((a + 90) // 11) % 2
            disc(img, x, y, 2.6, (206, 206, 200) if k else (150, 152, 152))
    for a in range(0, 181, 11):
        t = math.radians(a)
        x = 32 + 24 * math.cos(t) * (1 - 0.35 * math.sin(t))
        y = 6 + 34 * math.sin(t)
        rect(img, x, y, x + 1, y + 1, (96, 96, 96))
    for k in range(13):
        w = 7 - abs(k - 3) * 0.55 if k > 3 else 4 + k
        rect(img, 32 - w, 40 + k, 32 + w, 41 + k, (214, 210, 198))
    rect(img, 31, 40, 33, 53, (130, 130, 126))
    rect(img, 26, 44, 38, 45, (130, 130, 126))
    return img


@tile("tide_cape", "people: a fisher's oilskin cape: overlapping rows of stiff cloth, a wet shine (tinted)")
def _():
    img = light(0.82)
    grain(img, 3828, 0.06)
    for k in range(4):
        y = k * 16
        rect(img, 0, y, 64, y + 16, factor=1.06 - 0.02 * k)
        line_h(img, y + 15, 0.55)
        line_h(img, y + 14, 0.8)
        line_h(img, y, 1.18)
        stitches(img, 0, y + 11, 64, y + 11, 0.72)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    mul(img, np.sin(xs / 3.7 + ys / 23.0), 0.09)
    mul(img, np.clip(value_noise(3829, 8) - 0.66, 0, 1), 0.7)
    return img


@tile("numbers", "people: a pale cloth tag with a printed number (its own colours)")
def _():
    img = solid((226, 222, 206))
    grain(img, 3831, 0.05)
    bevel(img, 0, 0, 64, 64, 1.05, 0.7, 2)
    digits(img, "19", 10, 16, 6, INK, 3832, 0.06)
    return img
