"""Phase 34: the surfaces inside the star destroyer of the first chapter: plated walls in modules two blocks wide, polished floors, ribbed ceilings, service panels, pipes, signs."""
from gen_interior_textures import *
from paintkit import *

WALL = (134, 140, 151)
LOW = (96, 102, 113)
FRAME = (80, 86, 97)
FLOOR = (62, 66, 75)
CEIL = (88, 94, 104)


def plate(rgb, seed):
    """A painted steel plate: nearly even, a breath of cloud, fine grain, a few hairline scratches."""
    img = rough(rgb, seed, 0.035, 0.035)
    scratches(img, seed + 3, 5, 1.1, 8)
    return img


def joint_v(img, x, y0=0, y1=N, deep=0.42, lit=1.3):
    line_v(img, x, deep, y0, y1)
    if x + 1 < N:
        line_v(img, x + 1, lit, y0, y1)


def joint_h(img, y, x0=0, x1=N, deep=0.42, lit=1.3):
    line_h(img, y, deep, x0, x1)
    if y + 1 < N:
        line_h(img, y + 1, lit, x0, x1)


def cut_corner(img, left, top, size, rgb):
    """The bevelled corner of a wide plate: what lies behind it shows."""
    for i in range(size):
        y = i if top else N - 1 - i
        w = size - i
        rect(img, 0 if left else N - w, y, w if left else N, y + 1, rgb)
        x = w if left else N - w - 1
        rect(img, x, y, x + 1, y + 1, factor=1.35 if top else 0.6)
    return img


def half(img, left):
    """The joint to the next module at its outer side."""
    if left:
        rect(img, 0, 0, 2, N, (30, 33, 39))
        line_v(img, 2, 1.35)
    else:
        rect(img, N - 2, 0, N, N, (30, 33, 39))
        line_v(img, N - 3, 0.66)
    return img


def low(left, seed):
    img = plate(LOW, seed)
    # The kick plate at the foot, a groove over it, a long recess.
    rect(img, 0, 50, 64, 64, (58, 62, 70))
    joint_h(img, 49)
    for y in (54, 58):
        line_h(img, y, 0.72)
        line_h(img, y + 1, 1.18)
    x0, x1 = (9, 64) if left else (0, 55)
    rect(img, x0, 10, x1, 38, factor=0.82)
    line_h(img, 10, 0.5, x0, x1)
    line_h(img, 37, 1.35, x0, x1)
    if left:
        line_v(img, 9, 0.5, 10, 38)
        for x, y in ((5, 6), (5, 43)):
            rivet(img, x, y, 1.4, 0.5)
    else:
        line_v(img, 54, 1.35, 10, 38)
        for x, y in ((58, 6), (58, 43)):
            rivet(img, x, y, 1.4, 0.5)
    joint_h(img, 0, deep=0.5)
    img = chipped(img, seed + 9, 0.05, (54, 56, 62), 0.35, base=10)
    return half(img, left)


@tile("low_a", "a wall's lowest block, left half of a module: dark wainscot with a kick plate")
def _():
    return low(True, 8801)


@tile("low_b", "the same, right half")
def _():
    return low(False, 8811)


def mid(left, seed):
    img = plate(WALL, seed)
    img = mul(img, np.linspace(1.05, 0.95, N)[:, None] * np.ones((1, N)))
    cut_corner(img, left, True, 9, (44, 48, 56))
    cut_corner(img, left, False, 9, (44, 48, 56))
    joint_h(img, 0, deep=0.45)
    joint_h(img, 62, deep=0.5)
    # A narrow raised band across the plate.
    line_h(img, 20, 1.16)
    line_h(img, 21, 0.78)
    line_h(img, 43, 1.16)
    line_h(img, 44, 0.78)
    for y in (26, 38):
        rivet(img, 7 if left else 56, y, 1.3, 0.55)
    return half(img, left)


@tile("mid_a", "a wall's plate at breast height, left half of a module, its corners cut")
def _():
    return mid(True, 8821)


@tile("mid_b", "the same, right half")
def _():
    return mid(False, 8831)


@tile("strip", "the band with the light strip (its glow: imp_wall_strip_glow)")
def _():
    img = plate(FRAME, 8841)
    rect(img, 0, 0, 64, 14, WALL)
    rect(img, 0, 50, 64, 64, WALL)
    img = grain(img, 8842, 0.03)
    line_h(img, 13, 0.6)
    line_h(img, 50, 1.25)
    rect(img, 0, 22, 64, 42, (36, 39, 46))
    line_h(img, 22, 0.5)
    line_h(img, 41, 1.5)
    rect(img, 0, 28, 64, 36, (70, 76, 88))
    line_h(img, 27, 0.5)
    line_h(img, 36, 1.6)
    for x in (0, 32):
        joint_v(img, x, 14, 50, 0.55)
    joint_h(img, 0, deep=0.5)
    return img


def high(upper, seed):
    # (Broad ribs with soft sides: narrow lines run into waves where one sees a hall's wall from far away.)
    img = plate((146, 152, 163), seed)
    for x in range(0, 64, 32):
        for i, k in enumerate((0.84, 0.70, 0.60, 0.58, 0.60, 0.70, 0.86, 1.08, 1.16, 1.12, 1.06)):
            line_v(img, x + i, k)
        line_v(img, x + 30, 0.95)
        line_v(img, x + 31, 0.90)
    if upper:
        joint_h(img, 0, deep=0.4)
        rect(img, 0, 4, 64, 7, factor=0.8)
    else:
        rect(img, 0, 57, 64, 60, factor=0.8)
        joint_h(img, 62, deep=0.45)
    return img


@tile("high_top", "the upper wall: tall ribs, the upper block")
def _():
    return high(True, 8851)


@tile("high_low", "the same, the lower block")
def _():
    return high(False, 8852)


@tile("access", "a wall's service panel: a hatch with quarter-turn screws, a label, a row of lamps (base)")
def _():
    img = mid(True, 8861)
    img = half(mid(False, 8862), False)
    rect(img, 10, 8, 52, 56, (100, 106, 117))
    img = grain(img, 8863, 0.02)
    inset(img, 9, 7, 53, 57, 1.35, 0.45)
    bevel(img, 11, 9, 51, 55, 1.15, 0.75)
    for x, y in ((14, 12), (46, 12), (14, 50), (46, 50)):
        rect(img, x, y, x + 3, y + 3, (62, 66, 74))
        rect(img, x, y + 1, x + 3, y + 2, factor=0.5)
    rect(img, 20, 14, 44, 20, (206, 204, 196))
    d = Ink()
    script(d, 21, 15, 4, 7, 8864, (40, 42, 48, 255))
    img = over(img, d.array())
    for i, c in enumerate(((60, 120, 70), (60, 120, 70), (130, 100, 40), (120, 40, 36))):
        rect(img, 20 + i * 6, 26, 23 + i * 6, 29, c)
    for y in range(36, 47, 3):
        line_h(img, y, 0.45, 18, 46)
        line_h(img, y + 1, 1.25, 18, 46)
    return img


@tile("access_glow", "glow: its lamps")
def _():
    img = dark()
    for i, c in enumerate(((90, 255, 130), (90, 255, 130), (255, 186, 70), (40, 8, 8))):
        rect(img, 20 + i * 6, 26, 23 + i * 6, 29, c)
    return img


def over(img, top):
    a = top[..., 3:4]
    img[..., :3] = img[..., :3] * (1 - a) + top[..., :3] * a
    return img


@tile("louvre", "a wall's air outlet: slanted blades in a deep frame")
def _():
    img = low(True, 8871)
    img = plate(LOW, 8872)
    rect(img, 0, 50, 64, 64, (58, 62, 70))
    joint_h(img, 49)
    joint_h(img, 0, deep=0.5)
    rect(img, 6, 7, 58, 44, (26, 28, 33))
    for y in range(9, 42, 5):
        rect(img, 8, y, 56, y + 3, (112, 118, 130))
        line_h(img, y, 1.25, 8, 56)
        line_h(img, y + 2, 0.6, 8, 56)
    inset(img, 5, 6, 59, 45, 1.4, 0.45)
    for x, y in ((3, 4), (60, 4), (3, 46), (60, 46)):
        rivet(img, x, y, 1.35, 0.5)
    return img


@tile("slots", "the corridor's tall lights: two upright channels with round ends (base; drawn over two blocks)")
def _():
    img = plate(WALL, 8881)
    yy, xx = np.mgrid[0:N, 0:N]
    for cx in (18, 46):
        for r, c in ((9.5, (52, 56, 64)), (7.5, (30, 32, 38)), (5.0, (70, 76, 88))):
            m = (np.abs(xx + 0.5 - cx) < r) & (yy > 9) & (yy < 55) | (((xx + 0.5 - cx) ** 2 + ((yy + 0.5 - 9.5) * 2) ** 2 < r * r) & (yy <= 9)) | (((xx + 0.5 - cx) ** 2 + ((yy + 0.5 - 54.5) * 2) ** 2 < r * r) & (yy >= 54))
            img[m, :3] = np.array(c) / 255.0
    line_h(img, 0, 0.5)
    line_h(img, 1, 1.25)
    line_h(img, 63, 0.5)
    return img


@tile("slots_glow", "glow: the tall lights")
def _():
    img = dark()
    yy, xx = np.mgrid[0:N, 0:N]
    for cx in (18, 46):
        for r, c in ((6.5, (60, 68, 84)), (5.0, (226, 236, 255))):
            m = (np.abs(xx + 0.5 - cx) < r) & (yy > 9) & (yy < 55) | (((xx + 0.5 - cx) ** 2 + ((yy + 0.5 - 9.5) * 2) ** 2 < r * r) & (yy <= 9)) | (((xx + 0.5 - cx) ** 2 + ((yy + 0.5 - 54.5) * 2) ** 2 < r * r) & (yy >= 54))
            img[m, :3] = np.array(c) / 255.0
    return img


@tile("recess", "a dark recess behind pipes and cables")
def _():
    img = plate((48, 52, 60), 8891)
    for y in range(0, 64, 8):
        line_h(img, y, 0.6)
        line_h(img, y + 1, 1.25)
    for x in (4, 58):
        rect(img, x, 0, x + 2, 64, factor=0.6)
    return img


@tile("floor", "polished floor: dark plates a block wide, a bright hairline along the joints, soft clouds of wear")
def _():
    img = rough(FLOOR, 8901, 0.08, 0.03)
    img = mul(img, 1.0 + (soft(8902, 2, 2) - 0.5) * 0.16)
    for v in (0,):
        line_h(img, v, 0.42)
        line_v(img, v, 0.42)
        line_h(img, v + 1, 1.45)
        line_v(img, v + 1, 1.45)
        line_h(img, 63, 1.12)
        line_v(img, 63, 1.12)
    scratches(img, 8903, 9, 1.16, 9)
    return img


@tile("deck", "a working deck's floor: steel with raised studs, scuffed along the middle")
def _():
    img = rough((88, 93, 102), 8911, 0.07, 0.05)
    for y in range(4, 64, 8):
        for x in range(4 + (y // 8 % 2) * 4, 64, 8):
            rect(img, x, y, x + 2, y + 1, factor=1.25)
            rect(img, x, y + 1, x + 2, y + 2, factor=0.68)
    joint_h(img, 0, deep=0.45)
    joint_v(img, 0, deep=0.45)
    img = mul(img, 1.0 - np.clip((soft(8912, 3) - 0.6) * 2.2, 0, 1) * 0.22)
    return stain(img, 8913, 0.3, 5, (0.72, 0.7, 0.66))


@tile("guide", "a floor's guide lines (base): two bright lines let into the polished floor")
def _():
    img = rough((72, 76, 86), 8921, 0.05, 0.03)
    for x in (5, 56):
        rect(img, x, 0, x + 3, 64, (168, 176, 190))
        line_v(img, x - 1, 0.5)
        line_v(img, x + 3, 0.6)
    joint_h(img, 0, deep=0.45)
    joint_h(img, 32, 9, 55, 0.6, 1.2)
    return img


@tile("line_yellow", "a painted line (alpha): yellow, worn")
def _():
    img = clear()
    rect(img, 0, 24, 64, 40, (206, 164, 52))
    wear = soft(8931, 9, 4)
    img[..., 3] = np.where(wear > 0.72, 0, img[..., 3])
    return grain(img, 8932, 0.06)


@tile("ceiling", "a ceiling's plate: a deep frame, ribs across")
def _():
    img = plate(CEIL, 8941)
    inset(img, 0, 0, 64, 64, 1.3, 0.5)
    rect(img, 6, 6, 58, 58, (62, 66, 75))
    img = grain(img, 8942, 0.02)
    inset(img, 6, 6, 58, 58, 1.35, 0.45)
    for x in range(11, 54, 16):
        rect(img, x, 8, x + 9, 56, (88, 94, 104))
        for i, k in enumerate((0.82, 1.06, 1.14, 1.10, 1.05, 1.0, 0.96, 0.90, 0.78)):
            line_v(img, x + i, k, 8, 56)
    return img


@tile("ceiling_plain", "a ceiling's smooth plate")
def _():
    img = plate(CEIL, 8951)
    inset(img, 0, 0, 64, 64, 1.28, 0.5)
    bevel(img, 5, 5, 59, 59, 1.12, 0.75)
    for x, y in ((9, 9), (54, 9), (9, 54), (54, 54)):
        rivet(img, x, y, 1.35, 0.5)
    return img


@tile("ceiling_lamp", "a ceiling's lamp (base; its glow: imp_ceiling_light_glow)")
def _():
    img = plate((112, 118, 130), 8961)
    inset(img, 0, 0, 64, 64, 1.3, 0.5)
    bevel(img, 4, 4, 60, 60, 1.25, 0.6)
    rect(img, 9, 9, 55, 55, (40, 43, 50))
    rect(img, 10, 10, 54, 54, (78, 84, 96))
    for x in range(10, 54, 6):
        line_v(img, x, 0.8, 10, 54)
    return img


@tile("frame", "the ship's steel for frames, ribs, rails: mid grey, drawn in lengths")
def _():
    img = rough(FRAME, 8971, 0.05, 0.05)
    for y in (0, 32):
        line_h(img, y, 0.58)
        line_h(img, y + 1, 1.28)
    return img


@tile("frame_light", "light painted steel for door frames and pillars: a groove down the middle")
def _():
    img = plate((150, 156, 167), 8981)
    for x in (20, 42):
        rect(img, x, 0, x + 2, 64, factor=0.6)
        line_v(img, x + 2, 1.25)
    joint_h(img, 0, deep=0.55)
    return img


@tile("clinic", "the laboratory's wall: pale enamel plates, a thin cool joint")
def _():
    img = plate((176, 184, 190), 8991)
    inset(img, 0, 0, 64, 64, 1.1, 0.62)
    line_h(img, 32, 0.7)
    line_h(img, 33, 1.12)
    for x, y in ((6, 6), (56, 6), (6, 56), (56, 56)):
        rivet(img, x, y, 1.15, 0.6)
    return img


@tile("clinic_low", "its foot: a darker band, washable, a steel edge")
def _():
    img = plate((138, 150, 158), 9001)
    rect(img, 0, 0, 64, 5, (190, 198, 206))
    line_h(img, 5, 0.5)
    rect(img, 0, 50, 64, 64, (70, 76, 84))
    line_h(img, 49, 0.55)
    line_v(img, 0, 0.6)
    line_v(img, 1, 1.15)
    return stain(img, 9002, 0.2, 5)


@tile("cell", "the cell block's wall: heavy dark plates, welded, rubbed bright at shoulder height")
def _():
    img = plate((92, 94, 102), 9011)
    inset(img, 0, 0, 64, 64, 1.25, 0.45)
    bevel(img, 4, 4, 60, 60, 1.2, 0.6)
    for x in (10, 52):
        for y in (10, 31, 52):
            rect(img, x - 1, y - 1, x + 3, y + 3, (74, 77, 85))
            rivet(img, x, y, 1.5, 0.5)
    img = mul(img, 1.0 + 0.12 * np.exp(-((np.arange(N) - 30) / 9.0) ** 2)[:, None] * np.ones((1, N)))
    img = chipped(img, 9012, 0.1, (64, 60, 60), 0.4, base=8)
    return runs(img, 9013, 6, (86, 70, 60), 0.35, 26)


@tile("works", "the maintenance rooms' wall: bare ribbed steel, oil and rust at the foot")
def _():
    img = rough((104, 102, 100), 9021, 0.08, 0.06)
    for x in range(0, 64, 8):
        rect(img, x, 0, x + 3, 64, factor=0.74)
        line_v(img, x + 3, 1.2)
    line_h(img, 0, 0.5)
    line_h(img, 1, 1.2)
    img = chipped(img, 9022, 0.12, (112, 74, 48), 0.3, base=7)
    return runs(img, 9023, 9, (104, 66, 40), 0.45, 30)


@tile("glyphs", "stencilled signs of the fleet (alpha, tint it): four rows of the script")
def _():
    d = Ink()
    for i, (h, n) in enumerate(((12, 6), (9, 8), (9, 7), (6, 11))):
        script(d, 2, 2 + i * 15, h, n, 9031 + i, (255, 255, 255, 255))
    return d.array()


@tile("number", "large stencilled numbers of decks and bays (alpha, tint it), 2 x 2: two strokes and a bar, a ring, a hook, a gate")
def _():
    d = Ink()
    w = (255, 255, 255, 255)
    d.rect(5, 5, 9, 27, w).rect(14, 5, 18, 27, w).rect(5, 14, 27, 17, w)
    d.oval(37, 5, 59, 27, None, w, 4).rect(46, 13, 50, 19, w)
    d.rect(5, 37, 27, 41, w).rect(22, 37, 27, 59, w).rect(10, 54, 27, 59, w)
    d.rect(37, 37, 42, 59, w).rect(54, 37, 59, 59, w).rect(37, 37, 59, 41, w).rect(46, 47, 50, 59, w)
    return d.array()


@tile("beam", "glow: a lamp's beam in the air, bright above, gone below (v), soft at its sides (u)")
def _():
    yy, xx = np.mgrid[0:N, 0:N]
    a = np.clip(1.0 - np.abs((xx + 0.5) / 32.0 - 1.0), 0, 1) ** 1.5 * np.clip(1.0 - yy / 60.0, 0, 1) ** 1.6
    img = solid((0, 0, 0))
    img[..., :3] = a[..., None]
    return img


@tile("pool", "glow: a soft round pool of light")
def _():
    img = dark()
    yy, xx = np.mgrid[0:N, 0:N]
    r = np.sqrt((xx + 0.5 - 32) ** 2 + (yy + 0.5 - 32) ** 2) / 32.0
    img[..., :3] = (np.clip(1.0 - r, 0, 1) ** 1.6)[..., None]
    return img


@tile("sheen", "glow: a light strip mirrored in a polished floor (v 0 at the wall), broken by the plates' joints")
def _():
    img = dark()
    v = np.arange(N) / 63.0
    a = np.exp(-((v - 0.42) / 0.13) ** 2) * 0.8 + np.exp(-((v - 0.42) / 0.3) ** 2) * 0.25
    a = a[:, None] * (0.86 + 0.14 * soft(9041, 6))
    a[:, 0] *= 0.3
    a[:, 1] *= 1.2
    a[0] = 0
    a[-4:] *= np.array([0.6, 0.4, 0.2, 0.0])[:, None]
    img[..., :3] = np.clip(a, 0, 1)[..., None]
    return img


@tile("breaker", "a wall cabinet: two doors, a lever, warning flash (base)")
def _():
    img = plate((120, 124, 130), 9051)
    inset(img, 0, 0, 64, 64, 1.2, 0.5)
    joint_v(img, 31, 2, 62, 0.35, 1.2)
    for x in (4, 35):
        bevel(img, x, 4, x + 25, 60, 1.18, 0.66)
        for y in range(44, 56, 3):
            line_h(img, y, 0.45, x + 5, x + 20)
    d = Ink()
    d.poly([(11, 24), (22, 24), (16, 12)], (214, 170, 48, 255)).line([(16, 15), (16, 20)], (30, 30, 34, 255), 1)
    d.rect(38, 12, 56, 20, (210, 208, 200, 255))
    script(d, 39, 14, 4, 5, 9052, (40, 42, 48, 255))
    d.rect(27, 30, 30, 38, (40, 42, 48, 255)).rect(34, 30, 37, 38, (40, 42, 48, 255))
    return over(img, d.array())


@tile("gauge_panel", "dials and valves' plates in two rows (base)")
def _():
    img = plate((92, 97, 106), 9061)
    inset(img, 1, 1, 63, 63, 1.3, 0.5)
    d = Ink()
    for i, (x, y) in enumerate(((16, 17), (47, 17), (16, 46), (47, 46))):
        d.oval(x - 12, y - 12, x + 12, y + 12, (54, 58, 66, 255)).oval(x - 10, y - 10, x + 10, y + 10, (222, 222, 212, 255))
        for k in range(7):
            a = math.pi * (0.8 + k * 0.233)
            d.line([(x + math.cos(a) * 9, y + math.sin(a) * 9), (x + math.cos(a) * 7, y + math.sin(a) * 7)], (50, 50, 54, 255))
        a = math.pi * (0.9 + 0.3 * ((i * 7) % 4))
        d.line([(x, y), (x + math.cos(a) * 8, y + math.sin(a) * 8)], (176, 44, 34, 255), 1)
    return over(img, d.array())


@tile("wall_screen", "glow: a duty screen: bars, a plan of a deck, lines of script")
def _():
    d = Ink(back=(0, 0, 0, 255))
    c = (110, 190, 255, 255)
    script(d, 4, 4, 5, 10, 9071, (190, 225, 255, 255))
    d.rect(4, 13, 60, 13, (40, 80, 120, 255))
    for i, h in enumerate((8, 13, 6, 16, 11, 9)):
        d.rect(5 + i * 5, 34 - h, 7 + i * 5, 34, c)
    d.poly([(40, 34), (50, 16), (60, 34)], (14, 34, 54, 255)).line([(40, 34), (50, 16), (60, 34), (40, 34)], c)
    d.rect(49, 26, 51, 28, (255, 120, 80, 255))
    for i in range(4):
        script(d, 4, 40 + i * 6, 4, 9 - i, 9072 + i, (90, 160, 215, 255))
    return d.array()


@tile("strip_red", "glow: a low red strip for the cell block")
def _():
    img = dark()
    rect(img, 0, 29, 64, 35, (255, 84, 60))
    rect(img, 0, 27, 64, 29, (90, 22, 16))
    rect(img, 0, 35, 64, 37, (90, 22, 16))
    return img
