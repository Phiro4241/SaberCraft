"""Phase 34: the droids of the coast: the crew's own astromech with everything that was ever done to him, the
small one that writes everything down, and those that work in the towns.

What is tinted by the models is light and nearly grey, everything else has its own colours. No sign here is a
real letter but the astromech's own mark.
"""
from gen_interior_textures import *
from paintkit import Ink, XX, YY, blend, chipped, clear, mul, paste, px, rough, runs, script, shaded, soft

CREAM = (226, 222, 208)
COPPER = (168, 98, 60)
TEAL = (74, 124, 126)
PRIMER = (96, 88, 80)
STEEL = (138, 142, 146)
SOOT = (34, 31, 30)


def disc(img, cx, cy, r, rgb, k=1.0):
    return blend(img, rgb, np.clip(r + 0.5 - np.hypot(XX + 0.5 - cx, YY + 0.5 - cy), 0, 1) * k)


def ring(img, cx, cy, r, w, rgb, k=1.0):
    return blend(img, rgb, np.clip(w * 0.5 + 0.5 - np.abs(np.hypot(XX + 0.5 - cx, YY + 0.5 - cy) - r), 0, 1) * k)


def screw(img, x, y, rgb=(150, 148, 142)):
    """A screw head of four pixels with its slot and its shadow."""
    rect(img, x - 1, y - 1, x + 3, y + 3, factor=0.72)
    rect(img, x - 1, y - 1, x + 2, y + 2, rgb)
    rect(img, x - 1, y - 1, x + 1, y, factor=1.3)
    rect(img, x, y, x + 1, y + 1, (52, 48, 44))
    return img


def enamel(rgb, seed, worn=0.3, under=PRIMER, dirt=0.4, edge=0.55):
    """Thick old paint on a plate: clouds, chips at the edges, dirt that ran down, a few long scratches."""
    img = rough(rgb, seed, 0.07, 0.05, 4)
    vgrad(img, 1.05, 0.92)
    chipped(img, seed + 1, worn, under, edge, 1.12)
    r = rng(seed + 2)
    for _ in range(5):
        x, y, n, d = int(r.integers(4, 58)), int(r.integers(4, 54)), int(r.integers(5, 16)), int(r.integers(0, 3)) - 1
        for i in range(n):
            xx, yy = (x + i) % 64, (y + (i * d) // 3) % 64
            img[yy, xx, :3] = np.clip(img[yy, xx, :3] * 0.72, 0, 1)
            img[(yy + 1) % 64, xx, :3] = np.clip(img[(yy + 1) % 64, xx, :3] * 1.1, 0, 1)
    runs(img, seed + 3, 5, (92, 70, 52), dirt, 26, 2)
    # (What gathers at the lower edge.)
    blend(img, (88, 74, 58), np.clip((YY - 48) / 16.0, 0, 1) * soft(seed + 4, 6) * dirt)
    return img


def rim(img, w=2, light_=1.18, dark_=0.62):
    bevel(img, 0, 0, 64, 64, light_, dark_, w)
    return img


# --- The crew's astromech ---------------------------------------------------------------------------------------------


@tile("v7_plate", "droids: a cream plate of the crew's astromech: old enamel, chips to the primer, a seam (its own colours)")
def _():
    img = enamel(CREAM, 4100, 0.12, edge=0.34)
    rim(img)
    line_h(img, 40, 0.66)
    line_h(img, 41, 1.12)
    for x, y in ((6, 6), (55, 6), (6, 55), (55, 55)):
        screw(img, x, y)
    return img


@tile("v7_port", "droids: a cream plate with two small covers and a warning triangle (its own colours)")
def _():
    img = enamel(CREAM, 4110, 0.13, edge=0.34)
    rim(img)
    inset(img, 8, 8, 40, 30, 1.16, 0.55)
    rect(img, 9, 9, 39, 29, factor=0.94)
    rect(img, 32, 16, 36, 23, (70, 66, 62))
    screw(img, 11, 11)
    screw(img, 11, 25)
    inset(img, 8, 36, 30, 56, 1.16, 0.55)
    for y in range(39, 54, 4):
        rect(img, 11, y, 27, y + 2, (44, 42, 42))
        line_h(img, y + 2, 1.15, 11, 27)
    small = Ink(20, 18)
    small.poly([(10, 0), (19, 16), (0, 16)], (214, 160, 44, 255)).line([(10, 5), (10, 10)], (40, 34, 28, 255), 2).rect(9, 13, 10, 14, (40, 34, 28, 255))
    paste(img, shaded(small.array(), 4112, 0.08), 38, 38)
    return img


@tile("v7_mark", "droids: a cream plate with a stencilled V7, the paint half gone (its own colours)")
def _():
    img = enamel(CREAM, 4120, 0.12, edge=0.34)
    rim(img)
    small = Ink(48, 30)
    c = (158, 78, 40, 255)
    small.poly([(0, 0), (7, 0), (12, 19), (17, 0), (24, 0), (15, 29), (9, 29)], c)
    small.poly([(28, 0), (47, 0), (47, 7), (38, 29), (31, 29), (39, 7), (28, 7)], c)
    a = small.array()
    # (One stencil bridge in each, and a few chips where the paint has gone.)
    a[20:22, 8:16, 3] = 0
    a[14:16, 32:44, 3] = 0
    a[..., 3] *= (px(4121, 2)[:30, :48] > 0.05)
    paste(img, a, 8, 12)
    ink = Ink()
    script(ink, 9, 49, 6, 9, 4123, (96, 84, 72, 255))
    paste(img, ink.array(), 0, 0, 0.9)
    return img


@tile("v7_copper", "droids: a copper plate: brushed, green in the seams, bright where it is rubbed (its own colours)")
def _():
    img = rough(COPPER, 4130, 0.12, 0.05, 5)
    streak = np.repeat(rng(4131).random((64, 1)), 64, 1)
    mul(img, 1.0 + (streak - 0.5) * 0.12)
    vgrad(img, 1.1, 0.86)
    e = np.minimum(np.minimum(XX, 63 - XX), np.minimum(YY, 63 - YY))
    blend(img, (92, 128, 104), np.clip((6 - e) / 6.0, 0, 1) * (soft(4132, 7) > 0.52) * 0.75)
    blend(img, (232, 160, 104), (soft(4133, 5) > 0.8) * 0.55)
    scratches(img, 4134, 12, 1.28, 12)
    rim(img, 2, 1.28, 0.55)
    for x, y in ((6, 6), (55, 6), (6, 55), (55, 55)):
        screw(img, x, y, (206, 140, 84))
    return img


@tile("v7_door", "droids: the copper door of his treasure box: a worn handle, a scratched star, tally marks (its own colours)")
def _():
    img = rough(COPPER, 4140, 0.12, 0.06, 5)
    vgrad(img, 1.08, 0.86)
    e = np.minimum(np.minimum(XX, 63 - XX), np.minimum(YY, 63 - YY))
    blend(img, (92, 128, 104), np.clip((5 - e) / 5.0, 0, 1) * (soft(4142, 7) > 0.5) * 0.7)
    rim(img, 2, 1.3, 0.52)
    inset(img, 5, 5, 59, 59, 1.22, 0.6)
    # (Rubbed bright round the handle.)
    blend(img, (238, 176, 120), np.clip(1.0 - np.hypot((XX - 32) / 24.0, (YY - 15) / 10.0), 0, 1) * 0.7)
    rect(img, 20, 12, 44, 18, (62, 50, 42))
    rect(img, 21, 13, 43, 16, (120, 112, 104))
    line_h(img, 13, 1.35, 21, 43)
    small = Ink(18, 18, (0, 0, 0, 0))
    small.line([(9, 0), (9, 17)], (246, 200, 150, 255)).line([(0, 9), (17, 9)], (246, 200, 150, 255)).line([(3, 3), (14, 14)], (246, 200, 150, 255)).line([(14, 3), (3, 14)], (246, 200, 150, 255))
    paste(img, small.array(), 12, 30, 0.8)
    for i in range(4):
        rect(img, 38 + i * 4, 32, 39 + i * 4, 42, (244, 196, 146))
    small = Ink(18, 12)
    small.line([(0, 10), (17, 0)], (244, 196, 146, 255))
    paste(img, small.array(), 36, 31)
    return img


@tile("v7_patch", "droids: a plate that was somebody else's: teal, other screws, a weld round it, a strip of tape (its own colours)")
def _():
    img = enamel(TEAL, 4150, 0.2, (150, 148, 142), edge=0.4)
    # A thick weld all round.
    for i in range(0, 64, 3):
        for x, y in ((i, 1), (i, 61), (1, i), (61, i)):
            rect(img, x, y, min(64, x + 3), min(64, y + 3), (112, 106, 100) if (i // 3) % 2 else (150, 142, 132))
    rect(img, 6, 22, 58, 28, (214, 206, 184))
    for x, y in ((9, 9), (52, 11), (10, 52), (50, 51)):
        screw(img, x, y, (196, 170, 96))
    tape = Ink(52, 13)
    tape.rect(0, 0, 51, 12, (218, 208, 168, 255))
    script(tape, 4, 3, 7, 7, 4153, (60, 56, 52, 255))
    a = shaded(tape.array(), 4154, 0.06)
    paste(img, a, 7, 36)
    return img


@tile("v7_grille", "droids: his loudspeaker: deep slots in a copper frame, one bent (its own colours)")
def _():
    img = rough((58, 52, 48), 4160, 0.1, 0.08)
    for y in range(6, 58, 8):
        rect(img, 5, y, 59, y + 5, (14, 13, 14))
        line_h(img, y + 5, 1.9, 5, 59)
        line_h(img, y + 6, 1.4, 5, 59)
    for i in range(20):
        rect(img, 30 + i, 30 + (3 if 4 < i < 16 else 1), 31 + i, 32 + (4 if 4 < i < 16 else 1), (134, 118, 104))
    for x0, y0, x1, y1 in ((0, 0, 64, 5), (0, 59, 64, 64), (0, 0, 5, 64), (59, 0, 64, 64)):
        rect(img, x0, y0, x1, y1, COPPER)
    grain(img, 4161, 0.08)
    rim(img, 1, 1.3, 0.6)
    inset(img, 4, 4, 60, 60, 1.3, 0.5)
    return img


@tile("v7_frame", "droids: what is under the plates: struts, bundles of wire, a board, oil (its own colours)")
def _():
    img = rough((40, 40, 44), 4170, 0.18, 0.12)
    r = rng(4171)
    for x, w in ((3, 5), (30, 6), (56, 5)):
        rect(img, x, 0, x + w, 64, (78, 80, 84))
        line_v(img, x, 1.4)
        line_v(img, x + w - 1, 0.5)
        for y in range(4, 64, 10):
            rect(img, x + 1, y, x + w - 1, y + 3, (26, 27, 30))
    for k, c in enumerate(((168, 62, 44), (196, 156, 62), (70, 112, 142), (60, 58, 60), (92, 126, 84))):
        x = 11 + k * 3
        for y in range(64):
            xx = int(x + 2.4 * math.sin(y / 9.0 + k * 0.4))
            rect(img, xx, y, xx + 2, y + 1, c)
            rect(img, xx + 1, y, xx + 2, y + 1, factor=0.66)
    for y in (12, 34, 52):
        rect(img, 9, y, 28, y + 3, (150, 146, 138))
        line_h(img, y + 2, 0.55, 9, 28)
    rect(img, 39, 8, 54, 34, (44, 84, 62))
    for _ in range(9):
        x, y = int(r.integers(40, 51)), int(r.integers(9, 32))
        rect(img, x, y, x + int(r.integers(1, 4)), y + int(r.integers(1, 3)), (26, 26, 28) if r.random() < 0.6 else (212, 184, 96))
    rect(img, 39, 40, 54, 58, (88, 78, 66))
    for y in range(41, 57, 3):
        line_h(img, y, 0.5, 39, 54)
    stain(img, 4172, 0.6, 5, (0.5, 0.42, 0.36))
    return img


@tile("v7_dome", "droids: a segment of his dome: cream enamel, a copper wedge set into it, a small port (its own colours)")
def _():
    img = enamel(CREAM, 4180, 0.12, PRIMER, 0.3, 0.3)
    small = Ink()
    small.poly([(20, 63), (43, 63), (37, 14), (27, 14)], (*COPPER, 255))
    paste(img, shaded(small.array(), 4181, 0.07), 0, 0)
    small = Ink()
    small.line([(20, 63), (27, 14), (37, 14), (43, 63)], (66, 52, 44, 255), 1)
    paste(img, small.array(), 0, 0)
    disc(img, 32, 44, 5.0, (54, 46, 42))
    disc(img, 32, 44, 3.6, (92, 88, 86))
    disc(img, 31, 43, 1.4, (188, 186, 180))
    line_h(img, 0, 1.2)
    line_h(img, 63, 0.6)
    line_v(img, 0, 0.62)
    line_v(img, 63, 0.62)
    line_v(img, 1, 1.12)
    return img


@tile("v7_dome_b", "droids: another segment of the dome: bare metal where a plate is missing, a seam sewn with rivets (its own colours)")
def _():
    img = enamel(CREAM, 4190, 0.13, PRIMER, 0.3, 0.3)
    m = (soft(4191, 4) + np.clip((24 - np.hypot(XX - 40, YY - 34)) / 24.0, 0, 1)) > 1.02
    metal_ = rough(STEEL, 4192, 0.14, 0.1)
    scratches(metal_, 4193, 16, 1.3, 9)
    img[m] = metal_[m]
    up = m & ~np.roll(m, 1, 0)
    img[up, :3] *= 0.55
    for y in range(5, 62, 7):
        rivet(img, 11, y, 1.25, 0.5)
        rivet(img, 15, y, 1.25, 0.5)
    line_v(img, 13, 0.6)
    line_h(img, 0, 1.2)
    line_h(img, 63, 0.6)
    line_v(img, 0, 0.62)
    line_v(img, 63, 0.62)
    return img


@tile("v7_tire", "droids: a wheel's tread: blocks of rubber, dust of the streets between them (tinted lightly)")
def _():
    img = rough((58, 56, 54), 4200, 0.12, 0.14)
    for y in range(0, 64, 16):
        rect(img, 0, y, 30, y + 5, (24, 23, 23))
        rect(img, 34, y + 8, 64, y + 13, (24, 23, 23))
        line_h(img, y + 5, 1.35, 0, 30)
        line_h(img, y + 13, 1.35, 34, 64)
    rect(img, 30, 0, 34, 64, (26, 25, 25))
    blend(img, (140, 124, 98), (soft(4201, 8) > 0.56) * 0.35)
    return img


@tile("v7_hub", "droids: a wheel from the side: a rubber ring, five spokes, a copper cap (its own colours, cut out)")
def _():
    img = clear()
    d = np.hypot(XX + 0.5 - 32, YY + 0.5 - 32)
    a = np.arctan2(YY + 0.5 - 32, XX + 0.5 - 32)
    img[d < 32] = (0.075, 0.072, 0.07, 1.0)
    rubber = (d < 32) & (d > 22)
    img[rubber, :3] = np.array((52, 50, 49)) / 255.0
    img[rubber & (d > 30), :3] *= 1.3
    img[rubber & (d < 23.4), :3] *= 0.6
    rimmed = (d <= 22) & (d > 18)
    img[rimmed, :3] = np.array((186, 182, 170)) / 255.0
    img[(d <= 22) & (d > 21), :3] *= 0.6
    img[(d <= 19) & (d > 18), :3] *= 0.7
    for k in range(5):
        t = k * math.tau / 5 - math.pi / 2
        across = np.abs(-np.sin(t) * (XX + 0.5 - 32) + np.cos(t) * (YY + 0.5 - 32))
        along = np.cos(t) * (XX + 0.5 - 32) + np.sin(t) * (YY + 0.5 - 32)
        spoke = (across < 3.2) & (along > 5) & (d <= 18.5)
        img[spoke, :3] = np.array((166, 160, 148)) / 255.0
        img[spoke & (across > 2.2), :3] *= 0.7
    disc(img, 32, 32, 8.5, (110, 58, 32))
    disc(img, 32, 32, 7.5, COPPER)
    disc(img, 30, 30, 3.0, (226, 150, 96))
    for k in range(5):
        t = k * math.tau / 5 - math.pi / 2 + math.tau / 10
        disc(img, 32 + 5 * math.cos(t), 32 + 5 * math.sin(t), 0.9, (60, 40, 30))
    # (One mark on the rubber, so that one sees it turn.)
    rect(img, 30, 2, 34, 9, (206, 198, 176))
    g = px(4211)
    img[..., :3] *= (0.9 + 0.2 * g)[..., None]
    img[..., 3] = (d < 31.6)
    return img


@tile("v7_eye", "droids: the glass of his one eye: a deep blue ring round a dark middle, a scratch, the sky in it (its own colours)")
def _():
    img = solid((16, 22, 34))
    d = np.hypot(XX + 0.5 - 32, YY + 0.5 - 32)
    blend(img, (44, 86, 158), np.clip(1.0 - np.abs(d - 19) / 9.0, 0, 1))
    blend(img, (108, 168, 232), np.clip(1.0 - np.abs(d - 21) / 2.6, 0, 1) * 0.75)
    blend(img, (8, 10, 18), np.clip(12.5 - d, 0, 1))
    blend(img, (60, 120, 200), np.clip(5.0 - d, 0, 1) * 0.9)
    small = Ink()
    small.poly([(15, 18), (24, 11), (29, 14), (18, 25)], (226, 240, 252, 235)).rect(38, 41, 42, 44, (188, 214, 240, 190))
    paste(img, small.array(), 0, 0)
    small = Ink()
    small.line([(38, 14), (45, 24), (44, 30)], (182, 206, 226, 150))
    paste(img, small.array(), 0, 0)
    mul(img, np.where(d > 29.5, 0.35, 1.0))
    return img


@tile("v7_soot", "droids: what a night of fire left on his left side, and thanks in chalk upon it (cut out)")
def _():
    img = clear()
    n = soft(4230, 5, 4)
    edge = np.minimum(np.minimum(XX, 63 - XX), np.minimum(YY, 63 - YY)) / 14.0
    m = np.clip(edge, 0, 1) + n * 0.9 > 0.86
    img[..., :3] = np.array(SOOT) / 255.0 * (0.75 + 0.6 * soft(4231, 8))[..., None]
    img[..., 3] = m
    # (Chalk, by a small hand: five signs that climb, the last one back to front, and a line under them.)
    ink = Ink()
    word = Ink()
    script(word, 0, 0, 11, 5, 4233, (226, 224, 214, 255), 2)
    sign = word.array()
    ink_ = clear()
    paste(ink_, sign, 9, 24)
    last = int(np.max(np.nonzero(ink_[..., 3])[1]))
    ink_[:, last - 6:last + 1] = ink_[:, last - 6:last + 1][:, ::-1]
    for x in range(64):
        ink_[:, x] = np.roll(ink_[:, x], -x // 14, 0)
    ink_[..., 3] *= 0.62 + 0.38 * (px(4234) > 0.3)
    paste(img, ink_, 0, 0)
    ink.line([(12, 40), (30, 38), (50, 36)], (214, 212, 202, 200))
    paste(img, ink.array(), 0, 0)
    return img


@tile("v7_drawing", "droids: a child's drawing held by two strips of tape: a circle with two dots and very many lines (its own colours)")
def _():
    img = rough((236, 230, 212), 4240, 0.04, 0.05)
    small = Ink()
    c = (52, 58, 92, 255)
    small.oval(16, 14, 47, 46, None, c, 2).rect(25, 25, 27, 28, c).rect(36, 25, 38, 28, c)
    for k in range(15):
        t = k * math.tau / 15
        r0, r1 = 18, 24 + (k * 7) % 5
        small.line([(31 + r0 * math.cos(t), 30 + r0 * math.sin(t)), (31 + r1 * math.cos(t), 30 + r1 * math.sin(t))], c)
    small.line([(8, 56), (56, 55)], (96, 134, 92, 255), 2)
    paste(img, small.array(), 0, 0)
    for x in (4, 44):
        rect(img, x, 0, x + 16, 7, (206, 186, 128))
        rect(img, x, 6, x + 16, 7, factor=0.8)
    rim(img, 1, 1.05, 0.72)
    return img


# --- The one who writes everything down ------------------------------------------------------------------------------------------


@tile("m31_shell", "droids: black lacquer over steel, rubbed at the edges, a thin red line round it (its own colours)")
def _():
    img = rough((46, 46, 52), 4250, 0.14, 0.08)
    vgrad(img, 1.2, 0.84)
    chipped(img, 4251, 0.07, (118, 116, 116), 0.42, 1.2)
    rect(img, 0, 44, 64, 47, (150, 44, 36))
    line_h(img, 43, 0.6)
    line_h(img, 47, 1.35)
    rim(img, 2, 1.55, 0.5)
    for x, y in ((6, 6), (55, 6), (6, 55), (55, 55)):
        screw(img, x, y)
    blend(img, (150, 132, 104), np.clip((YY - 44) / 20.0, 0, 1) * (soft(4252, 8) > 0.5) * 0.35)
    return img


@tile("m31_top", "droids: the lid of a small black case: ribs, a slot for paper, a brass plate with a number (its own colours)")
def _():
    img = rough((54, 54, 60), 4260, 0.12, 0.08)
    for y in range(6, 34, 6):
        rect(img, 8, y, 56, y + 3, (36, 36, 41))
        line_h(img, y + 3, 1.5, 8, 56)
    rect(img, 12, 40, 52, 56, (164, 134, 74))
    bevel(img, 12, 40, 52, 56, 1.3, 0.6, 1)
    ink = Ink()
    script(ink, 16, 44, 8, 5, 4261, (60, 46, 26, 255))
    paste(img, ink.array(), 0, 0)
    chipped(img, 4262, 0.12, (126, 124, 122), 0.5, 1.2)
    rim(img, 2, 1.5, 0.5)
    return img


# --- For all others ------------------------------------------------------------------------------------------------------------


@tile("shell", "droids: a smooth plate with a panel line and worn edges (tinted)")
def _():
    img = enamel((226, 226, 224), 4300, 0.12, (138, 134, 128), 0.34, 0.5)
    rim(img, 2, 1.12, 0.62)
    line_v(img, 44, 0.68, 2, 62)
    line_v(img, 45, 1.08, 2, 62)
    line_h(img, 20, 0.68, 2, 44)
    line_h(img, 21, 1.08, 2, 44)
    return img


@tile("hatch", "droids: a plate with a screwed cover, a slot and a tiny plate of script (tinted)")
def _():
    img = enamel((224, 224, 222), 4310, 0.13, (138, 134, 128), 0.36, 0.45)
    rim(img, 2, 1.12, 0.62)
    inset(img, 7, 7, 44, 42, 1.12, 0.56)
    for x, y in ((10, 10), (39, 10), (10, 37), (39, 37)):
        screw(img, x, y)
    rect(img, 18, 18, 33, 31, factor=0.8)
    inset(img, 18, 18, 33, 31, 1.16, 0.6)
    for y in range(9, 42, 5):
        rect(img, 49, y, 58, y + 3, (40, 41, 44))
        line_h(img, y + 3, 1.12, 49, 58)
    rect(img, 7, 48, 40, 58, (196, 190, 170))
    ink = Ink()
    script(ink, 10, 50, 6, 6, 4311, (56, 52, 48, 255))
    paste(img, ink.array(), 0, 0)
    return img


@tile("hazard", "droids: black and yellow stripes, half worn away (its own colours)")
def _():
    img = rough((212, 160, 44), 4320, 0.08, 0.06)
    m = ((XX + YY) // 11) % 2 == 0
    dark_ = rough((40, 38, 36), 4321, 0.12, 0.1)
    img[m] = dark_[m]
    chipped(img, 4322, 0.36, (132, 128, 122), 0.35, 1.1)
    rim(img, 1, 1.15, 0.6)
    return img


@tile("hose", "droids: a ribbed hose (tinted)")
def _():
    img = rough((206, 206, 204), 4330, 0.06, 0.08)
    for y in range(0, 64, 8):
        rect(img, 0, y, 64, y + 3, factor=0.5)
        line_h(img, y + 3, 1.2)
        line_h(img, y + 7, 0.8)
    hgrad_round(img, 0.72)
    return img


@tile("bristles", "droids: a round brush from above: bristles in rings, wet at the edge (its own colours, cut out)")
def _():
    img = clear()
    d = np.hypot(XX + 0.5 - 32, YY + 0.5 - 32)
    a = np.arctan2(YY + 0.5 - 32, XX + 0.5 - 32)
    k = np.floor((a + math.pi) / math.tau * 46).astype(int) % 46
    long = 23 + rng(4340).random(46) * 8.5
    c = rng(4341).random(46)
    m = d < long[k]
    img[..., 0] = 0.74 + 0.16 * c[k]
    img[..., 1] = 0.66 + 0.16 * c[k]
    img[..., 2] = 0.44 + 0.12 * c[k]
    img[..., :3] *= (0.55 + 0.45 * np.clip(d / 26.0, 0, 1))[..., None]
    img[(d > 26), :3] *= 0.7
    disc(img, 32, 32, 9, (70, 72, 76))
    disc(img, 32, 32, 3, (170, 170, 166))
    img[..., 3] = m
    return img


@tile("paper", "droids: a strip of paper with lines of script (its own colours)")
def _():
    img = rough((234, 228, 206), 4350, 0.04, 0.05)
    ink = Ink()
    for i, y in enumerate(range(4, 60, 8)):
        script(ink, 8, y, 5, 6 + (i * 5) % 6, 4351 + i, (70, 64, 62, 255))
    paste(img, ink.array(), 0, 0)
    for y in range(2, 64, 8):
        rect(img, 2, y, 4, y + 2, (176, 168, 146))
        rect(img, 60, y, 62, y + 2, (176, 168, 146))
    return img


@tile("dial", "droids: a gauge: a pale face, a red field, a needle (its own colours)")
def _():
    img = solid((62, 58, 52))
    grain(img, 4360, 0.08)
    disc(img, 32, 32, 30, (138, 104, 56))
    disc(img, 32, 32, 26, (232, 226, 206))
    a = np.arctan2(YY + 0.5 - 32, XX + 0.5 - 32)
    d = np.hypot(XX + 0.5 - 32, YY + 0.5 - 32)
    red = (a > -0.75) & (a < 0.5) & (d < 24) & (d > 18)
    img[red, :3] = np.array((188, 62, 46)) / 255.0
    small = Ink()
    for k in range(9):
        t = math.radians(150 + k * 30)
        small.line([(32 + 19 * math.cos(t), 32 + 19 * math.sin(t)), (32 + 24 * math.cos(t), 32 + 24 * math.sin(t))], (52, 46, 42, 255), 2)
    small.line([(32, 32), (46, 17)], (30, 28, 28, 255), 3).oval(28, 28, 36, 36, (70, 60, 50, 255))
    paste(img, small.array(), 0, 0)
    return img


@tile("junk", "droids: a basket of found things: gears, wire, a plate, something that shines (its own colours)")
def _():
    img = rough((52, 46, 42), 4370, 0.2, 0.14)
    r = rng(4371)
    small = Ink()
    for i in range(26):
        x, y, w, h = int(r.integers(-4, 58)), int(r.integers(-4, 58)), int(r.integers(5, 17)), int(r.integers(4, 13))
        c = [(120, 118, 112), (152, 94, 54), (86, 104, 108), (176, 150, 84), (74, 70, 70), (128, 62, 46)][int(r.integers(0, 6))]
        if i % 5 == 0:
            small.oval(x, y, x + w, y + w, (*c, 255), (34, 32, 32, 255)).oval(x + w // 3, y + w // 3, x + 2 * w // 3, y + 2 * w // 3, (34, 32, 32, 255))
        else:
            small.poly([(x, y + h // 3), (x + w, y), (x + w - 2, y + h), (x + 2, y + h - 1)], (*c, 255)).line([(x, y + h // 3), (x + w, y)], (212, 206, 190, 255))
    small.line([(4, 50), (18, 40), (30, 52), (46, 38), (62, 46)], (186, 72, 48, 255), 2)
    paste(img, shaded(small.array(), 4372, 0.1), 0, 0)
    return img


@tile("canvas", "droids: a satchel of stiff cloth: a flap, two buckles, a seal (tinted)")
def _():
    img = rough((222, 216, 200), 4380, 0.08, 0.08)
    mul(img, 1.0 + ((XX + YY) % 2 - 0.5) * 0.1)
    rect(img, 0, 0, 64, 34, factor=1.06)
    rect(img, 0, 34, 64, 36, factor=0.55)
    for x in (12, 44):
        rect(img, x, 16, x + 8, 46, (112, 78, 50))
        rect(img, x, 34, x + 8, 42, (178, 158, 104))
        rect(img, x + 2, 36, x + 6, 40, (92, 64, 42))
    disc(img, 32, 24, 5.5, (168, 52, 42))
    disc(img, 31, 23, 2.0, (208, 96, 78))
    rim(img, 2, 1.1, 0.68)
    stain(img, 4381, 0.4, 4, (0.72, 0.62, 0.5))
    return img
