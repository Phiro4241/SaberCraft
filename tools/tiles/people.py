"""Phase 34: the tiles of the second chapter's people: faces, hair, cloth, garments, boots, metal.

Most are light and nearly grey: the wardrobe tints them (skin, hair, cloth). What must keep its own
colour is painted in it. A garment's front is the whole front of a body from neck to hips; its sides
take the outer strip of the same tile.
"""
from gen_interior_textures import *


# --- Helpers -------------------------------------------------------------------------------------


def light(v=0.86):
    return solid((255 * v, 255 * v, 255 * v))


def clear():
    return np.zeros((TILE, TILE, 4))


def mul(img, mask, amount):
    """Darkens (or brightens) by a soft mask 0..1."""
    img[..., :3] = np.clip(img[..., :3] * (1.0 + mask[..., None] * amount), 0, 1)


def soft_line(img, x0, y0, x1, y1, width, amount):
    """A soft crease from one point to another: darker (amount < 0) with a fine light edge beside it."""
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    dx, dy = x1 - x0, y1 - y0
    ln = max(1e-6, dx * dx + dy * dy)
    t = np.clip(((xs - x0) * dx + (ys - y0) * dy) / ln, 0, 1)
    px, py = x0 + dx * t, y0 + dy * t
    side = ((xs - px) * -dy + (ys - py) * dx) / math.sqrt(ln)
    d = np.hypot(xs - px, ys - py)
    fade = np.clip(np.minimum(t, 1 - t) * 6 + 0.35, 0, 1)
    mul(img, np.clip(1 - d / width, 0, 1) * fade, amount)
    mul(img, np.clip(1 - np.abs(side - width * 0.9) / width, 0, 1) * (d < width * 2) * fade, -amount * 0.35)


def folds(img, seed, lines, depth=0.22):
    r = rng(seed)
    for x0, y0, x1, y1, w in lines:
        soft_line(img, x0 + r.uniform(-1, 1), y0 + r.uniform(-1, 1), x1 + r.uniform(-1, 1), y1 + r.uniform(-1, 1), w, -depth * r.uniform(0.75, 1.15))


def weave(img, amount=0.05, step=2):
    ys, xs = np.mgrid[0:TILE, 0:TILE]
    m = ((xs // (step // 2 or 1) + ys // (step // 2 or 1)) % 2).astype(float) - 0.5
    mul(img, m, amount * 2)


def stitches(img, x0, y0, x1, y1, factor=0.66, gap=3):
    n = int(max(abs(x1 - x0), abs(y1 - y0)))
    for i in range(0, n + 1):
        if i % gap == gap - 1:
            continue
        t = i / max(1, n)
        x, y = int(round(x0 + (x1 - x0) * t)), int(round(y0 + (y1 - y0) * t))
        if 0 <= x < TILE and 0 <= y < TILE:
            img[y, x, :3] *= factor


def button(img, x, y, rgb=(70, 62, 54), r=1.6):
    disc(img, x, y, r, rgb)
    img[int(y - 1), int(x - 1), :3] = np.minimum(1, img[int(y - 1), int(x - 1), :3] * 1.7)


def pocket(img, x0, y0, x1, y1, flap=4):
    rect(img, x0, y0, x1, y1, factor=0.95)
    line_h(img, y1 - 1, 0.7, x0, x1)
    line_v(img, x0, 0.78, y0, y1)
    line_v(img, x1 - 1, 0.72, y0, y1)
    if flap:
        rect(img, x0 - 1, y0, x1 + 1, y0 + flap, factor=1.05)
        line_h(img, y0 + flap, 0.62, x0 - 1, x1 + 1)


def ragged(img, edge, seed, depth=5, up=False):
    """Cuts a worn edge: transparent beyond row {edge} (give or take)."""
    r = rng(seed)
    n = value_noise(seed, 16)[0]
    for x in range(TILE):
        e = int(edge - depth * n[x] - r.integers(0, 2))
        if up:
            img[:TILE - e, x, 3] = 0
        else:
            img[max(0, e):, x, 3] = 0


def wear(img, seed, amount=0.12):
    """Worn lighter on the raised parts, a little grime in patches."""
    n = fbm(seed, 4, 4)
    mul(img, (n - 0.5) * 2, amount)


def cloth(seed, v=0.86, rough=0.05, step=2):
    img = light(v)
    weave(img, rough, step)
    grain(img, seed, 0.05)
    wear(img, seed + 1, 0.05)
    return img


def leather(seed, v=0.8):
    img = light(v)
    grain(img, seed, 0.09, 24)
    n = value_noise(seed + 1, 12)
    mul(img, (n > 0.62).astype(float), -0.08)
    wear(img, seed + 2, 0.12)
    scratches(img, seed + 3, 8, 1.12, 8)
    return img


def metal(seed, v=0.72):
    img = light(v)
    ys = np.mgrid[0:TILE, 0:TILE][0]
    r = rng(seed)
    row = r.random(TILE)
    mul(img, (row[ys] - 0.5), 0.10)
    wear(img, seed + 1, 0.10)
    scratches(img, seed + 2, 12, 1.18, 10)
    return img


def put(img, x, y, rows, colours):
    """Pixel art: rows of characters, each a colour (None or '.': nothing)."""
    for j, row in enumerate(rows):
        for i, ch in enumerate(row):
            c = colours.get(ch)
            if c is not None and 0 <= y + j < TILE and 0 <= x + i < TILE:
                img[y + j, x + i, :3] = [v / 255.0 for v in c[:3]]
                img[y + j, x + i, 3] = 1.0


# --- Faces (tinted by the skin): the eyes, brows and mouth are drawn over them ---------------------------


def face(seed, jaw=0.0, cheeks=0.0, age=0.0, nose=1.0, stubble=0.0, freckles=False, scar=False, gaunt=0.0, chin=True):
    img = light(0.95)
    grain(img, seed, 0.03)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    # The sides turn away, the brow throws a little shade over the eyes, the chin stands out.
    mul(img, np.clip(np.abs(xs - 31.5) / 32, 0, 1) ** 3, -0.20)
    mul(img, np.exp(-((ys - 25) / 4.5) ** 2) * np.clip(1 - np.abs(np.abs(xs - 31.5) - 13.5) / 10, 0, 1), -0.16)
    mul(img, np.clip((ys - 50) / 14, 0, 1), -0.10)
    # The nose: a light ridge, shade at its sides and below.
    if nose > 0:
        mul(img, np.clip(1 - np.abs(xs - 31.5) / 3, 0, 1) * np.clip((ys - 22) / 6, 0, 1) * (ys < 41), 0.08 * nose)
        for s in (-1, 1):
            mul(img, np.exp(-((xs - 31.5 - s * 5) / 1.6) ** 2) * np.exp(-((ys - 36) / 6.0) ** 2), -0.16 * nose)
        rect(img, 28, 41, 36, 43, factor=1 - 0.24 * nose)
        img[41, 29, :3] *= 0.8
        img[41, 34, :3] *= 0.8
    if cheeks:
        for s in (-1, 1):
            m = np.exp(-(((xs - 31.5 - s * 17) / 7) ** 2 + ((ys - 42) / 5) ** 2))
            img[..., 1] *= 1 - 0.14 * cheeks * m
            img[..., 2] *= 1 - 0.12 * cheeks * m
    if chin:
        mul(img, np.exp(-(((xs - 31.5) / 9) ** 2 + ((ys - 58) / 3.5) ** 2)), 0.07)
        mul(img, np.exp(-(((xs - 31.5) / 8) ** 2 + ((ys - 53.5) / 1.4) ** 2)), -0.12)
    if jaw:
        for s in (-1, 1):
            mul(img, np.clip(1 - np.abs((xs - 31.5) * s - 25 + np.maximum(0, ys - 48) * 0.6) / 4, 0, 1) * (ys > 40), -0.14 * jaw)
    if gaunt:
        for s in (-1, 1):
            m = np.exp(-(((xs - 31.5 - s * 18) / 5) ** 2 + ((ys - 46) / 7) ** 2))
            mul(img, m, -0.26 * gaunt)
            mul(img, np.exp(-(((xs - 31.5 - s * 13.5) / 6) ** 2 + ((ys - 34) / 2.2) ** 2)), -0.22 * gaunt)
    if age:
        for y in (14, 18):
            soft_line(img, 20, y, 43, y, 1.3, -0.13 * age)
        for s in (-1, 1):
            # From the nose to the mouth, at the eyes' corners, the bags under them.
            soft_line(img, 31.5 + s * 6, 42, 31.5 + s * 11, 51, 1.6, -0.19 * age)
            soft_line(img, 31.5 + s * 22, 28, 31.5 + s * 27, 26, 1.1, -0.16 * age)
            soft_line(img, 31.5 + s * 22, 31, 31.5 + s * 27, 33, 1.1, -0.16 * age)
            soft_line(img, 31.5 + s * 8, 36, 31.5 + s * 19, 36, 1.5, -0.15 * age)
            mul(img, np.exp(-(((xs - 31.5 - s * 19) / 6) ** 2 + ((ys - 46) / 7) ** 2)), -0.10 * age)
        soft_line(img, 31.5, 21, 31.5, 25, 1.0, -0.12 * age)
    if stubble:
        r = rng(seed + 9).random((TILE, TILE))
        zone = np.clip((ys - 43) / 4, 0, 1) + np.clip((np.abs(xs - 31.5) - 25) / 3, 0, 1) * np.clip((ys - 30) / 6, 0, 1)
        zone = np.clip(zone, 0, 1) * (1 - np.exp(-(((xs - 31.5) / 9) ** 2 + ((ys - 49) / 2.6) ** 2)))
        mul(img, zone * r, -0.16 * stubble)
        mul(img, zone, -0.13 * stubble)
    if freckles:
        r = rng(seed + 5)
        for _i in range(26):
            x = int(31.5 + r.choice((-1, 1)) * r.uniform(5, 23))
            y = int(r.uniform(35, 45))
            img[y, x, :3] *= (0.82, 0.68, 0.6)
    if scar:
        soft_line(img, 42, 14, 50, 46, 1.6, 0.10)
        soft_line(img, 43, 14, 51, 46, 1.0, -0.26)
        for y in (20, 40):
            soft_line(img, 43 + (y - 14) / 4, y + 1, 49 + (y - 14) / 4, y - 1, 0.9, -0.2)
    return img


for _n, _c, _k in (
        ("plain", "an even face", dict(jaw=0.5)),
        ("soft", "a softer face", dict(cheeks=0.7, nose=0.75)),
        ("old", "an old face, lined", dict(age=1.0, jaw=0.4)),
        ("child", "a child's round face, freckles", dict(cheeks=1.0, nose=0.45, freckles=True, chin=False)),
        ("gaunt", "a hollow, tired face", dict(gaunt=1.0, age=0.35, jaw=0.6)),
        ("rough", "a broad face, unshaven", dict(jaw=1.0, stubble=1.0, nose=1.3)),
        ("scar", "a face with an old scar over the left eye", dict(jaw=0.8, scar=True, age=0.4)),
        ("smooth", "a face with hardly a nose (folk from elsewhere)", dict(nose=0.0, chin=False))):
    def _make(k=_k, seed=3400 + len(TILES)):
        return face(seed, **k)
    tile("face_" + _n, "people: %s (tinted by the skin)" % _c)(_make)


@tile("face_ridge", "people: a face of the ridged folk: bony plates over brow and cheeks (tinted)")
def _():
    img = face(3420, nose=0.0, chin=False)
    for i in range(4):
        w = 25 - i * 5
        soft_line(img, 31.5 - w, 10 + i * 4, 31.5, 15 + i * 4, 1.8, -0.34)
        soft_line(img, 31.5 + w, 10 + i * 4, 31.5, 15 + i * 4, 1.8, -0.34)
    for s in (-1, 1):
        for i in range(3):
            soft_line(img, 31.5 + s * (12 + i * 5), 42 + i, 31.5 + s * (16 + i * 5), 58, 1.8, -0.3)
    rect(img, 29, 39, 31, 42, factor=0.45)
    rect(img, 33, 39, 35, 42, factor=0.45)
    return img


@tile("face_gill", "people: a face of the tide folk: smooth, spotted brow, slits on the cheeks (tinted)")
def _():
    img = face(3421, nose=0.3, chin=False)
    r = rng(3422)
    for _i in range(26):
        x, y = int(r.uniform(5, 58)), int(r.uniform(2, 20))
        disc(img, x, y, r.uniform(1, 2.6), factor=0.74)
    for s in (-1, 1):
        for i in range(3):
            soft_line(img, 31.5 + s * (18 + i * 4), 42 + i * 2, 31.5 + s * (21 + i * 4), 53 + i, 1.4, -0.42)
    return img


@tile("skin", "people: bare skin (tinted)")
def _():
    img = light(0.94)
    grain(img, 3430, 0.035)
    wear(img, 3431, 0.04)
    return img


@tile("skin_ear", "people: the side of a head with its ear (tinted)")
def _():
    img = light(0.93)
    grain(img, 3432, 0.035)
    # The ear, a little behind the middle (the face is at the tile's right for the left side: drawn mirrored).
    ellipse(img, 32, 33, 5.5, 8, factor=1.05)
    ellipse(img, 32, 33, 3.4, 5.5, factor=0.72)
    ellipse(img, 33, 34, 1.8, 3.4, factor=1.2)
    soft_line(img, 26, 26, 27, 42, 1.4, -0.2)
    mul(img, np.clip((np.mgrid[0:TILE, 0:TILE][0] - 50) / 14, 0, 1), -0.12)
    return img


@tile("hand", "people: the back of a hand with its fingers pointing down (tinted)")
def _():
    img = light(0.93)
    grain(img, 3434, 0.035)
    for x in (16, 32, 48):
        rect(img, x - 1, 26, x + 1, 64, factor=0.66)
        rect(img, x + 1, 26, x + 2, 64, factor=1.05)
    for x in (8, 24, 40, 56):
        rect(img, x - 4, 40, x + 4, 42, factor=0.86)
        rect(img, x - 3, 57, x + 3, 62, factor=1.08)
    line_h(img, 24, 0.84)
    return img


# --- The small things of a face, in cells of 16 pixels (4 x 4) --------------------------------------------


def _eye(img, cx, cy, rows, white=(244, 243, 236), lash=(52, 40, 36), shade_=(206, 202, 198)):
    put(img, cx, cy, rows, {"w": white, "l": lash, "s": shade_})


@tile("eyes", "people: whites of eyes (cells of 16: open, narrow, wide, tired / hooded, round, blind, slanted)")
def _():
    img = clear()
    full = ["................"] * 3
    # 0 open
    _eye(img, 0, 0, full + ["..llllllllllll..", ".llllllllllllll.", ".lsssssssssssss.", ".wwwwwwwwwwwwww.", ".wwwwwwwwwwwwww.", ".wwwwwwwwwwwwww.", ".wwwwwwwwwwwwww.",
                             ".swwwwwwwwwwwws.", "..ssssssssssss.."])
    # 1 narrow
    _eye(img, 16, 0, full + ["................", ".llllllllllllll.", "llllllllllllllll", ".ssssssssssssss.", ".wwwwwwwwwwwwww.", ".wwwwwwwwwwwwww.", ".swwwwwwwwwwwws.",
                              "..ssssssssssss.."])
    # 2 wide
    _eye(img, 32, 0, ["................", "................", "..llllllllllll..", ".llllllllllllll.", ".lsssssssssssss.", ".wwwwwwwwwwwwww.", ".wwwwwwwwwwwwww.",
                       ".wwwwwwwwwwwwww.", ".wwwwwwwwwwwwww.", ".wwwwwwwwwwwwww.", ".swwwwwwwwwwwws.", "..ssssssssssss.."])
    # 3 tired (a heavy lid, a bag below)
    _eye(img, 48, 0, full + ["................", ".ssssssssssssss.", ".llllllllllllll.", ".lsssssssssssss.", ".wwwwwwwwwwwwww.", ".wwwwwwwwwwwwww.", ".swwwwwwwwwwwws.",
                              "..ssssssssssss.."], (232, 226, 218), (74, 56, 50), (190, 172, 164))
    # 4 round, dark and shining (folk from elsewhere)
    _eye(img, 0, 16, ["....llllllll....", "..llllllllllll..", ".llllllllllllll.", ".llwwllllllllll.", "lllwwlllllllllll", "llllllllllllllll", "llllllllllllllll",
                       "llllllllllllllll", "lllllllllllsslll", ".lllllllllllsll.", ".llllllllllllll.", "..llllllllllll..", "....llllllll...."], (235, 240, 246), (20, 20, 28),
         (86, 96, 116))
    # 5 blind: milky
    _eye(img, 16, 16, full + ["..llllllllllll..", ".llllllllllllll.", ".lsssssssssssss.", ".wwwwwssswwwwww.", ".wwwwsssssswwww.", ".wwwwsssssswwww.", ".wwwwwsssswwwww.",
                               ".swwwwwwwwwwwws.", "..ssssssssssss.."], (226, 230, 230), (96, 80, 74), (200, 208, 212))
    # 6 slanted, lashes
    _eye(img, 32, 16, ["................", "l..............l", "ll..llllllll..ll", ".llllllllllllll.", "..llllllllllll..", ".lsssssssssssss.", ".wwwwwwwwwwwwww.", ".wwwwwwwwwwwwww.",
                        ".wwwwwwwwwwwwww.", "..wwwwwwwwwwww..", "...ssssssssss..."], (246, 245, 240), (40, 30, 30))
    # 7 a yellow eye
    _eye(img, 48, 16, full + ["..llllllllllll..", ".llllllllllllll.", ".lsssssssssssss.", ".wwwwwwwwwwwwww.", ".wwwwwwwwwwwwww.", ".wwwwwwwwwwwwww.", ".wwwwwwwwwwwwww.",
                               ".swwwwwwwwwwwws.", "..ssssssssssss.."], (232, 206, 96), (44, 34, 26), (196, 160, 66))
    # 8 iris with its pupil (tinted), 9 slit pupil, 10 a closed lid (tinted by the skin): a lash line below
    put(img, 0, 32, ["................"] * 4 + ["....iiiiiiii....", "...iiiiiiiiii...", "...iippppppii...", "...ipppppppwi...", "...ippppppwwi...", "...iippppppii...",
                                                    "...iiiiiiiiii...", "....iiiiiiii...."], {"i": (236, 236, 236), "p": (16, 14, 16), "w": (255, 255, 255)})
    put(img, 16, 32, ["................"] * 3 + ["....iiiiiiii....", "...iiiippiiii...", "...iiiippiiii...", "...iiiippiiii...", "...iiiippiiii...", "...iiiippiiii...",
                                                     "...iiiippiiii...", "...iiiippiiii...", "....iiiiiiii...."], {"i": (240, 240, 240), "p": (14, 12, 14)})
    rect(img, 32, 32, 48, 48, (236, 236, 236))
    img[32:48, 32:48, 3] = 1
    rect(img, 32, 33, 48, 35, factor=0.86)
    rect(img, 32, 43, 48, 46, (92, 66, 58))
    return img


@tile("mouths", "people: brows and mouths (cells of 16: brows thin, thick, bushy, fine / mouths line, full, thin, old / open, open wide, moustache, cut)")
def _():
    img = clear()
    b = {"b": (238, 238, 238), "d": (200, 200, 200)}
    put(img, 0, 0, ["................"] * 6 + ["..bbbbbbbbbbbb..", ".bbbbbbbbbbbbbb.", "bbbbbbbbbbbbbbbb", "dd............dd"], b)
    put(img, 16, 0, ["................"] * 5 + [".bbbbbbbbbbbbbb.", "bbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbb", "dddddddddddddddd"], b)
    put(img, 32, 0, ["................"] * 3 + ["..b..b.bb..b....", ".bbbbbbbbbbbbbb.", "bbbbbbbbbbbbbbbb", "bbbbbbbbbbbbbbbb", "bbbdbbbbbdbbbbbb", "dbbbdbbbbbbdbbbd",
                                                     ".d.dd.dd..dd.d.."], b)
    put(img, 48, 0, ["................"] * 7 + [".....bbbbbbb....", "..bbbbbbbbbbbbb.", "bbb..........bb."], b)
    # Mouths: a line, full lips, thin, an old one.
    m = {"l": (120, 62, 56), "p": (196, 122, 112), "h": (222, 152, 140), "s": (168, 116, 104)}
    put(img, 0, 16, ["................"] * 6 + [".llllllllllllll.", "..ssssssssssss.."], m)
    put(img, 16, 16, ["................"] * 4 + ["....pppppppp....", "..pppppppppppp..", ".llllllllllllll.", "..phhhhhhhhhhp..", "...pppppppppp..."], m)
    put(img, 32, 16, ["................"] * 6 + ["..llllllllllll.."], m)
    put(img, 48, 16, ["................"] * 5 + ["s..............s", ".llllllllllllll.", "..ssssssssssss..", "................"], m)
    # Open: teeth above, dark behind; wide open.
    o = {"d": (58, 22, 24), "t": (240, 236, 226), "r": (170, 80, 78), "p": (190, 116, 106)}
    put(img, 0, 32, ["................"] * 3 + ["..pppppppppppp..", ".pttttttttttttp.", ".pddddddddddddp.", ".pddddddddddddp.", ".pdddrrrrrrdddp.", "..pppppppppppp.."], o)
    put(img, 16, 32, ["..pppppppppppp..", ".pttttttttttttp.", ".pttttttttttttp.", ".pddddddddddddp.", ".pddddddddddddp.", ".pddddddddddddp.", ".pddddddddddddp.",
                       ".pdddrrrrrrdddp.", ".pddrrrrrrrrddp.", "..pdrrrrrrrrdp..", "...pppppppppp..."], o)
    # A moustache (tinted by the hair).
    put(img, 32, 32, ["................"] * 3 + ["....bbbb.bbbb...", "..bbbbbbbbbbbbb.", ".bbbbbbbbbbbbbbb", "bbbbbbb..bbbbbbb", "bbbd........dbbb", "dd............dd"], b)
    # A corner of the mouth, moved by a smile.
    put(img, 48, 32, ["llllllllllllllll"] * 16, m)
    return img


# --- Hair (tinted) ------------------------------------------------------------------------------------------


def strands(seed, across=False, amount=0.2, step=3, wave=0.0):
    img = light(0.84)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    a, b = (ys, xs) if across else (xs, ys)
    a = a + np.sin(b / 6.0) * wave
    r = rng(seed).random(TILE * 2)
    idx = np.clip((a / step).astype(int), 0, TILE - 1)
    mul(img, r[idx] - 0.5, amount * 2)
    mul(img, np.sin(a * 2 * np.pi / step) * 0.5, amount * 0.35)
    grain(img, seed + 1, 0.05)
    # A band of shine.
    mul(img, np.exp(-((b - 18 + 3 * np.sin(a / 5)) / 6) ** 2), 0.13)
    return img


@tile("hair", "people: straight hair, falling (tinted)")
def _():
    return strands(3500)


@tile("hair_wavy", "people: wavy hair (tinted)")
def _():
    return strands(3501, wave=2.6, step=4)


@tile("hair_curls", "people: curls (tinted)")
def _():
    img = light(0.72)
    r = rng(3502)
    for _i in range(110):
        x, y, s = r.uniform(0, 64), r.uniform(0, 64), r.uniform(2.6, 4.4)
        disc(img, x, y, s, factor=0.86)
        disc(img, x - 0.8, y - 0.9, s * 0.62, factor=1.24)
    return img


@tile("hair_crop", "people: hair cut short (tinted)")
def _():
    img = light(0.8)
    r = rng(3503).random((TILE, TILE))
    mul(img, r - 0.5, 0.4)
    mul(img, value_noise(3504, 10) - 0.5, 0.2)
    return img


@tile("hair_braid", "people: a braid, hanging (tinted)")
def _():
    img = light(0.5)
    for y in range(-8, 72, 12):
        for s in (-1, 1):
            off = 0 if s < 0 else 6
            for j in range(12):
                x0 = 32 + s * (2 + j * 0.2) if s > 0 else 32 - 26 + j
                x1 = 32 + 26 - j if s > 0 else 32 - 2
                rect(img, int(min(x0, x1)), y + off + j, int(max(x0, x1)), y + off + j + 1, factor=1.75 - j * 0.055)
    for x in range(0, 64, 5):
        line_v(img, x, 0.9)
    grain(img, 3505, 0.06)
    return img


@tile("hair_locks", "people: thick locks, hanging, with rings (tinted)")
def _():
    img = light(0.62)
    for i, x in enumerate(range(0, 64, 11)):
        for k in range(10):
            f = 1.42 - abs(k - 4) * 0.11
            line_v(img, min(63, x + k), f)
        for y in range((i * 5) % 7, 64, 7):
            rect(img, x, y, x + 10, y + 1, factor=0.78)
        rect(img, x + 1, 38 + (i * 13) % 18, x + 9, 42 + (i * 13) % 18, (206, 170, 98) if i % 2 else (176, 186, 190))
    return img


@tile("hair_fringe", "people: a fringe: strands with a ragged lower edge (tinted, cut out)")
def _():
    img = strands(3507)
    r = rng(3508)
    x = 0
    while x < 64:
        w = int(r.integers(3, 8))
        e = int(r.integers(34, 62))
        for k in range(w):
            # Each lock runs to a point.
            img[max(0, e - abs(k - w // 2) * 3):, min(63, x + k), 3] = 0
        line_v(img, min(63, x + w - 1), 0.72)
        x += w
    return img


@tile("beard", "people: a full beard with a ragged lower edge (tinted, cut out)")
def _():
    img = strands(3510, wave=1.5, amount=0.26)
    n = value_noise(3511, 8)[0]
    for x in range(64):
        e = int(62 - abs(x - 31.5) * 0.42 - n[x] * 7)
        img[e:, x, 3] = 0
    return img


# --- Cloth and leather (tinted) -------------------------------------------------------------------------------


@tile("linen", "people: plain cloth (tinted)")
def _():
    img = cloth(3520)
    folds(img, 3521, ((8, 0, 14, 40, 4), (44, 10, 38, 64, 4), (58, 0, 54, 30, 3)), 0.12)
    return img


@tile("canvas", "people: coarse cloth, sailcloth (tinted)")
def _():
    img = cloth(3522, 0.82, 0.10, 4)
    n = rng(3523).random((TILE, TILE))
    mul(img, (n > 0.93).astype(float), -0.18)
    return img


@tile("wool", "people: knitted wool, ribs (tinted)")
def _():
    img = light(0.82)
    ys, xs = np.mgrid[0:TILE, 0:TILE]
    c = xs % 6
    v = (ys + np.abs(c - 3)) % 4
    mul(img, (v == 0).astype(float), -0.26)
    mul(img, (c == 0).astype(float), -0.3)
    mul(img, ((c == 3) & (v == 2)).astype(float), 0.12)
    grain(img, 3525, 0.05)
    return img


@tile("felt", "people: heavy felt (tinted)")
def _():
    img = light(0.8)
    grain(img, 3526, 0.10, 20)
    n = rng(3527).random((TILE, TILE))
    mul(img, n - 0.5, 0.12)
    wear(img, 3528, 0.10)
    return img


@tile("leather", "people: leather, worn (tinted)")
def _():
    return leather(3530)


@tile("oilskin", "people: oilskin: stiff, shiny creases (tinted)")
def _():
    img = light(0.78)
    grain(img, 3532, 0.04)
    folds(img, 3533, ((6, 6, 30, 16, 4), (34, 4, 58, 22, 5), (4, 34, 26, 26, 4), (28, 40, 60, 34, 5), (8, 58, 34, 48, 4), (44, 62, 60, 50, 4)), 0.26)
    for x, y in ((12, 4), (40, 10), (14, 28), (46, 33), (20, 50)):
        soft_line(img, x, y, x + 10, y + 3, 2.0, 0.28)
    return img


@tile("quilt", "people: quilted cloth (tinted)")
def _():
    img = cloth(3534, 0.84, 0.03)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    a = (xs + ys) % 16
    b_ = (xs - ys) % 16
    d = np.minimum(np.minimum(a, 16 - a), np.minimum(b_, 16 - b_))
    mul(img, np.clip(1 - d / 2.2, 0, 1), -0.34)
    mul(img, np.clip(d / 8, 0, 1), 0.09)
    return img


@tile("plaid", "people: checked cloth (tinted)")
def _():
    img = cloth(3536, 0.9, 0.05)
    for k in range(0, 64, 16):
        rect(img, k, 0, k + 6, 64, factor=0.76)
        rect(img, 0, k, 64, k + 6, factor=0.76)
        rect(img, k + 10, 0, k + 11, 64, factor=0.62)
        rect(img, 0, k + 10, 64, k + 11, factor=0.62)
    return img


@tile("stripes", "people: striped cloth, across (tinted)")
def _():
    img = cloth(3537, 0.92, 0.04)
    for y in range(0, 64, 10):
        rect(img, 0, y, 64, y + 5, factor=0.52)
        line_h(img, y + 5, 0.85)
    return img


@tile("patches", "people: cloth mended with patches (tinted)")
def _():
    img = cloth(3538, 0.84, 0.07)
    for (x0, y0, x1, y1), f in (((6, 8, 26, 26), 0.74), ((36, 20, 58, 40), 1.12), ((12, 40, 32, 58), 0.88)):
        rect(img, x0, y0, x1, y1, factor=f)
        for a in ((x0, y0, x1, y0), (x0, y1, x1, y1), (x0, y0, x0, y1), (x1, y0, x1, y1)):
            stitches(img, *a, 0.5, 4)
    return img


@tile("fur", "people: fur (tinted)")
def _():
    img = light(0.8)
    r = rng(3540)
    for _i in range(420):
        x, y = r.uniform(0, 64), r.uniform(-4, 62)
        f = r.uniform(0.72, 1.28)
        for k in range(int(r.uniform(3, 7))):
            xx, yy = int(x + k * 0.25), int(y + k)
            if 0 <= xx < 64 and 0 <= yy < 64:
                img[yy, xx, :3] = np.clip(0.8 * f * (1 - k * 0.05), 0, 1)
    return img


@tile("trim", "people: an embroidered band, three rows (tinted)")
def _():
    img = cloth(3541, 0.62, 0.05)
    for row, y in enumerate((0, 21, 42)):
        rect(img, 0, y, 64, y + 2, factor=1.5)
        rect(img, 0, y + 18, 64, y + 20, factor=1.5)
        for x in range(0, 64, 8):
            if row == 0:
                for k in range(5):
                    rect(img, x + 4 - k, y + 5 + k, x + 5 - k, y + 6 + k, factor=1.6)
                    rect(img, x + 3 + k, y + 5 + k, x + 4 + k, y + 6 + k, factor=1.6)
            elif row == 1:
                for k in range(8):
                    yy = y + 10 + int(4 * math.sin((x + k) * math.pi / 8))
                    rect(img, x + k, yy, x + k + 1, yy + 2, factor=1.6)
            else:
                disc(img, x + 4, y + 10, 2.6, factor=1.6)
                disc(img, x + 4, y + 10, 1.2, factor=0.5)
    return img


@tile("ragged", "people: cloth with a torn lower edge (tinted, cut out)")
def _():
    img = cloth(3543, 0.82, 0.07)
    folds(img, 3544, ((10, 0, 12, 60, 4), (28, 6, 26, 64, 4), (48, 0, 50, 60, 4)), 0.24)
    vgrad(img, 1.04, 0.72)
    ragged(img, 62, 3545, 16)
    return img


@tile("knots", "people: a fringe of knotted threads (tinted, cut out)")
def _():
    img = cloth(3546, 0.84, 0.06)
    for x in range(0, 64, 5):
        img[22:, x + 3:x + 5, 3] = 0
        rect(img, x, 24, x + 3, 28, factor=0.72)
        rect(img, x, 28, x + 3, 64, factor=0.94)
        img[60 - (x * 7) % 11:, x:x + 5, 3] = 0
    line_h(img, 20, 0.7)
    return img


# --- Garments: the front of a body, neck to hips (tinted) ------------------------------------------------------


def torso(seed, v=0.86, rough=0.05, depth=0.2):
    img = cloth(seed, v, rough)
    # Shade under the arms and below the chest, creases drawn to the belt.
    folds(img, seed + 2, ((4, 14, 18, 24, 4), (60, 14, 46, 24, 4), (10, 42, 22, 60, 4), (54, 42, 42, 60, 4), (30, 46, 29, 62, 3)), depth)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    mul(img, np.clip(np.abs(xs - 31.5) / 32, 0, 1) ** 4, -0.16)
    mul(img, np.clip((ys - 52) / 12, 0, 1), -0.10)
    return img


@tile("shirt", "people: a shirt's front: collar, buttons, creases (tinted)")
def _():
    img = torso(3560)
    rect(img, 29, 6, 35, 64, factor=1.05)
    line_v(img, 29, 0.72, 6)
    line_v(img, 35, 0.8, 6)
    for y in range(14, 64, 11):
        button(img, 32, y, (120, 110, 100), 1.4)
    for s in (-1, 1):
        for k in range(9):
            x = 31 + s * (2 + k)
            rect(img, x, 0, x + 1, 9 - abs(k - 4) // 2 - (k // 3), factor=1.1)
        soft_line(img, 32 + s * 1, 9, 32 + s * 11, 5, 1.2, -0.4)
    return img


@tile("tunic", "people: a tunic laced at the neck (tinted)")
def _():
    img = torso(3562, 0.86, 0.08)
    for y in range(0, 20):
        w = max(0, 5 - y // 4)
        rect(img, 32 - w, y, 32 + w, y + 1, factor=0.5)
    for y in range(4, 20, 5):
        soft_line(img, 27, y, 37, y + 4, 1.0, 0.5)
        soft_line(img, 37, y, 27, y + 4, 1.0, 0.5)
    stitches(img, 24, 0, 30, 22, 0.6)
    stitches(img, 40, 0, 34, 22, 0.6)
    return img


@tile("back", "people: the back of a shirt or coat: a seam, creases (tinted)")
def _():
    img = torso(3564, 0.84)
    seam(img, 32, 4, 32, 64, 0.8)
    folds(img, 3565, ((20, 8, 12, 30, 4), (44, 8, 52, 30, 4)), 0.16)
    line_h(img, 10, 0.84, 6, 58)
    return img


@tile("coat_back", "people: the back of a coat: a seam, a half belt with two buttons (tinted)")
def _():
    img = torso(3566, 0.82, 0.04)
    seam(img, 32, 2, 32, 64, 0.72)
    rect(img, 12, 42, 52, 49, factor=1.08)
    line_h(img, 42, 0.68, 12, 52)
    line_h(img, 49, 0.6, 12, 52)
    button(img, 16, 45.5, (60, 54, 48), 1.8)
    button(img, 48, 45.5, (60, 54, 48), 1.8)
    line_h(img, 8, 0.8, 4, 60)
    return img


@tile("vest", "people: a waistcoat over a shirt: open at the neck, buttons, small pockets (tinted; the shirt stays light)")
def _():
    img = torso(3568, 0.62, 0.05)
    for y in range(0, 30):
        w = int(11 - y * 0.38)
        rect(img, 32 - w, y, 32 + w, y + 1, (238, 232, 220))
        rect(img, 32 - w - 1, y, 32 - w + 1, y + 1, factor=0.7)
        rect(img, 32 + w - 1, y, 32 + w + 1, y + 1, factor=0.7)
    line_v(img, 32, 0.8, 4, 29)
    line_v(img, 32, 0.6, 29)
    for y in range(33, 60, 8):
        button(img, 34, y, (196, 168, 110), 1.6)
    pocket(img, 9, 40, 23, 50, 3)
    pocket(img, 41, 40, 55, 50, 3)
    return img


@tile("coat", "people: a double-breasted coat, buttoned: wide lapels, two rows of buttons (tinted)")
def _():
    img = torso(3570, 0.82, 0.04)
    line_v(img, 38, 0.62, 14)
    for s, x in ((-1, 26), (1, 38)):
        for y in range(20, 62, 11):
            button(img, x + (1 if s > 0 else -2), y, (206, 178, 116), 2.0)
    for s in (-1, 1):
        for y in range(0, 18):
            w0 = max(0, 7 - y * 0.45)
            w1 = max(w0, 15 - y * 0.62)
            x0, x1 = sorted((32 + s * w0, 32 + s * w1))
            rect(img, int(x0), y, int(x1), y + 1, factor=1.12)
        soft_line(img, 32 + s * 15, 0, 32 + s * 4, 18, 1.2, -0.45)
        pocket(img, 32 + s * 20 - 7, 46, 32 + s * 20 + 7, 58, 4)
    return img


@tile("jacket", "people: a work jacket: zip, patch pockets, seams over the shoulders (tinted)")
def _():
    img = torso(3572, 0.8, 0.07)
    line_h(img, 13, 0.72)
    stitches(img, 0, 15, 63, 15, 0.7)
    rect(img, 30, 0, 34, 64, (86, 84, 82))
    for y in range(0, 64, 2):
        rect(img, 31, y, 33, y + 1, (190, 188, 180))
    pocket(img, 8, 20, 25, 34, 5)
    pocket(img, 39, 20, 56, 34, 5)
    button(img, 16.5, 23, (70, 64, 58), 1.4)
    button(img, 47.5, 23, (70, 64, 58), 1.4)
    line_h(img, 57, 0.7)
    for x in range(1, 64, 4):
        rect(img, x, 58, x + 1, 64, factor=0.82)
    return img


@tile("jersey", "people: a thick jersey: cables down the front, ribbed hem (tinted)")
def _():
    img = light(0.84)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    mul(img, ((xs % 4) == 0).astype(float), -0.14)
    mul(img, (((ys + np.abs((xs % 4) - 2)) % 3) == 0).astype(float), -0.10)
    for cx in (18, 32, 46):
        for s in (-1, 1):
            for y in range(6, 56):
                x = cx + s * 3.4 * math.sin(y * math.pi / 8)
                front = math.cos(y * math.pi / 8) * s > 0
                rect(img, int(x - 2), y, int(x + 2), y + 1, factor=1.14 if front else 0.82)
        line_v(img, cx - 7, 0.66, 4, 56)
        line_v(img, cx + 6, 0.66, 4, 56)
    rect(img, 0, 56, 64, 64, factor=0.9)
    for x in range(0, 64, 4):
        rect(img, x, 56, x + 1, 64, factor=0.7)
    rect(img, 0, 0, 64, 4, factor=0.88)
    mul(img, np.clip(np.abs(xs - 31.5) / 32, 0, 1) ** 4, -0.18)
    grain(img, 3574, 0.05)
    return img


@tile("bib", "people: dungarees over a shirt: bib, straps with buckles, a tool pocket (tinted; the shirt shows through as it is: cut out)")
def _():
    img = torso(3576, 0.8, 0.09)
    img[:, :, 3] = 0
    for x0, x1, y0, y1 in ((8, 16, 0, 22), (48, 56, 0, 22), (11, 53, 20, 64), (0, 64, 42, 64)):
        img[y0:y1, x0:x1, 3] = 1
    rect(img, 11, 20, 53, 22, factor=0.72)
    line_v(img, 11, 0.7, 20, 42)
    line_v(img, 52, 0.7, 20, 42)
    line_h(img, 42, 0.76)
    pocket(img, 21, 26, 43, 40, 0)
    line_v(img, 34, 0.7, 26, 40)
    for x in (12, 52):
        rect(img, x - 4, 19, x + 4, 26, (188, 164, 104))
        rect(img, x - 2, 21, x + 2, 24, (92, 78, 52))
    stitches(img, 0, 45, 63, 45, 0.62)
    return img


@tile("dress", "people: a bodice, gathered, with a square neck (tinted)")
def _():
    img = torso(3578, 0.87, 0.04, 0.14)
    for x in (20, 32, 44):
        seam(img, x, 14, 32 + (x - 32) * 0.7, 62, 0.8)
    rect(img, 18, 0, 46, 6, factor=0.72)
    rect(img, 17, 6, 47, 8, factor=1.12)
    for x in range(6, 60, 5):
        soft_line(img, x, 48, x + 1, 64, 1.6, -0.2)
    return img


@tile("robe", "people: a robe crossed over the chest, broad bands (tinted)")
def _():
    img = torso(3580, 0.84, 0.05)
    for k in range(5):
        soft_line(img, 14 + k * 5, 0, 44 + k * 2, 62, 2.0, -0.16)
    for y in range(0, 60):
        x = 20 + y * 0.4
        rect(img, int(x), y, int(x) + 8, y + 1, factor=1.15)
        rect(img, int(x) + 8, y, int(x) + 9, y + 1, factor=0.56)
        if y < 30:
            x = 46 - y * 0.42
            if x > 28 + y * 0.4:
                rect(img, int(x), y, int(x) + 6, y + 1, factor=1.08)
                rect(img, int(x) - 1, y, int(x), y + 1, factor=0.66)
    return img


@tile("uniform", "people: a plain uniform tunic: high collar, a hidden seam at the side, a belt line (tinted)")
def _():
    img = torso(3582, 0.84, 0.02, 0.10)
    rect(img, 18, 0, 46, 5, factor=1.08)
    line_h(img, 5, 0.6, 18, 46)
    line_v(img, 32, 0.6, 0, 5)
    soft_line(img, 46, 6, 46, 62, 1.2, -0.42)
    line_h(img, 26, 0.88, 4, 46)
    return img


@tile("labcoat", "people: a long white coat over a grey shirt: open collar, a breast pocket with pens (lightly tinted)")
def _():
    img = torso(3584, 0.95, 0.02, 0.12)
    for y in range(0, 26):
        w = int(9 - y * 0.34)
        rect(img, 32 - w, y, 32 + w, y + 1, (110, 124, 132))
        rect(img, 32 - w - 5, y, 32 - w, y + 1, factor=0.96)
        rect(img, 32 - w - 6, y, 32 - w - 5, y + 1, factor=0.72)
        rect(img, 32 + w, y, 32 + w + 5, y + 1, factor=0.96)
        rect(img, 32 + w + 5, y, 32 + w + 6, y + 1, factor=0.72)
    line_v(img, 32, 0.7, 26)
    pocket(img, 41, 24, 54, 38, 0)
    for x, c in ((43, (180, 60, 50)), (46, (50, 90, 160)), (49, (60, 60, 60))):
        rect(img, x, 20, x + 2, 27, c)
    for y in (34, 46, 58):
        button(img, 34, y, (210, 208, 200), 1.5)
    return img


@tile("gown", "people: a patient's gown: thin, tied, a number on the chest (lightly tinted)")
def _():
    img = torso(3586, 0.93, 0.02, 0.18)
    for y in range(6, 64, 6):
        for x in range((y // 6 % 2) * 4 + 2, 64, 8):
            img[y, x, :3] = (0.55, 0.68, 0.74)
    rect(img, 38, 15, 54, 24, (222, 224, 218))
    for i, x in enumerate((40, 44, 48)):
        rect(img, x, 17, x + 3, 22, (60, 64, 70))
        rect(img, x + 1, 18 + i % 2, x + 2, 20 + i % 2, (222, 224, 218))
    soft_line(img, 46, 0, 52, 14, 1.2, -0.4)
    return img


@tile("overall", "people: a prisoner's overall: a broad stripe, a printed number, dirt (tinted)")
def _():
    img = torso(3588, 0.8, 0.06, 0.24)
    line_v(img, 32, 0.6)
    rect(img, 0, 24, 64, 31, factor=0.55)
    rect(img, 9, 10, 27, 20, (212, 208, 196))
    for x in (11, 16, 21):
        rect(img, x, 12, x + 4, 18, (54, 52, 52))
        rect(img, x + 1, 13, x + 3, 15 if x != 16 else 17, (212, 208, 196))
    stain(img, 3589, 0.35)
    return img


@tile("harness", "people: straps crossed over the chest with a ring (tinted, cut out)")
def _():
    img = leather(3590, 0.78)
    img[:, :, 3] = 0
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    for s in (-1, 1):
        d = np.abs((xs - 31.5) - s * (ys - 30) * 0.9)
        img[d < 4.5, 3] = 1
        mul(img, ((d > 3.2) & (d < 4.5)).astype(float), -0.4)
    disc(img, 31.5, 30, 6, (176, 170, 156))
    disc(img, 31.5, 30, 3.4, (60, 52, 44))
    img[np.hypot(xs - 31.5, ys - 30) < 6, 3] = 1
    return img


@tile("bandolier", "people: a broad strap over one shoulder with pockets (tinted, cut out)")
def _():
    img = leather(3592, 0.78)
    img[:, :, 3] = 0
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    d = (xs - 31.5) - (ys - 32) * 0.95
    img[np.abs(d) < 6.5, 3] = 1
    mul(img, ((np.abs(d) > 5) & (np.abs(d) < 6.5)).astype(float), -0.4)
    for k in range(4):
        cy = 9 + k * 15
        cx = 31.5 + (cy - 32) * 0.95
        rect(img, int(cx - 5), int(cy - 5), int(cx + 5), int(cy + 5), factor=1.12)
        line_h(img, int(cy - 1), 0.55, int(cx - 5), int(cx + 5))
        button(img, cx, cy + 1, (190, 170, 120), 1.2)
        img[int(cy - 5):int(cy + 5), int(max(0, cx - 5)):int(cx + 5), 3] = 1
    return img


@tile("apron", "people: a work apron with a pocket, stains (tinted)")
def _():
    img = cloth(3594, 0.86, 0.09)
    folds(img, 3595, ((12, 6, 16, 60, 4), (50, 4, 46, 60, 4)), 0.18)
    pocket(img, 16, 26, 48, 44, 0)
    line_v(img, 32, 0.74, 26, 44)
    stain(img, 3596, 0.30)
    for a in ((2, 0, 2, 63), (61, 0, 61, 63), (0, 61, 63, 61)):
        stitches(img, *a, 0.7)
    return img


# --- Sleeves and legs (tinted): the upper half is the upper limb ---------------------------------------------------


@tile("sleeve", "people: a sleeve, creased at the elbow, a cuff (tinted)")
def _():
    img = cloth(3600, 0.85)
    folds(img, 3601, ((6, 4, 30, 14, 4), (58, 20, 34, 28, 4), (4, 30, 36, 33, 4), (60, 38, 30, 36, 4), (10, 46, 24, 56, 3)), 0.22)
    hgrad_round(img, 0.86)
    rect(img, 0, 57, 64, 64, factor=0.9)
    line_h(img, 57, 0.66)
    return img


@tile("trousers", "people: a trouser leg, creased at the knee (tinted)")
def _():
    img = cloth(3602, 0.82, 0.07)
    folds(img, 3603, ((8, 2, 24, 14, 4), (56, 2, 42, 12, 4), (6, 28, 32, 32, 4), (60, 34, 30, 36, 4), (10, 50, 20, 62, 4), (54, 48, 46, 62, 4)), 0.24)
    hgrad_round(img, 0.86)
    line_v(img, 60, 0.74)
    stitches(img, 57, 0, 57, 63, 0.8)
    return img


@tile("trousers_patch", "people: work trousers: a patch on the knee, a side pocket (tinted)")
def _():
    img = cloth(3604, 0.8, 0.09)
    folds(img, 3605, ((8, 2, 24, 14, 4), (6, 50, 28, 54, 4), (56, 48, 40, 58, 4)), 0.22)
    hgrad_round(img, 0.86)
    rect(img, 12, 22, 52, 44, factor=0.8)
    for a in ((12, 22, 52, 22), (12, 44, 52, 44), (12, 22, 12, 44), (52, 22, 52, 44)):
        stitches(img, *a, 0.5, 4)
    wear(img, 3606, 0.14)
    return img


@tile("wraps", "people: strips of cloth wound round a limb (tinted)")
def _():
    img = cloth(3607, 0.86, 0.06)
    for y in range(-10, 74, 9):
        soft_line(img, 0, y + 6, 64, y, 2.2, -0.42)
    hgrad_round(img, 0.84)
    grain(img, 3608, 0.05)
    return img


@tile("boot", "people: a boot's shaft: laces, a turned edge (tinted)")
def _():
    img = leather(3610, 0.76)
    hgrad_round(img, 0.82)
    rect(img, 0, 0, 64, 7, factor=1.14)
    line_h(img, 7, 0.55)
    rect(img, 27, 10, 37, 64, factor=0.82)
    for y in range(14, 64, 8):
        soft_line(img, 24, y, 40, y + 5, 1.2, 0.5)
        soft_line(img, 40, y, 24, y + 5, 1.2, 0.5)
    return img


@tile("boot_smooth", "people: a high boot, a strap with a buckle (tinted)")
def _():
    img = leather(3612, 0.74)
    hgrad_round(img, 0.8)
    rect(img, 0, 12, 64, 19, factor=0.72)
    rect(img, 26, 11, 38, 20, (178, 168, 146))
    rect(img, 29, 13, 35, 18, (70, 62, 54))
    folds(img, 3613, ((8, 40, 40, 44, 4), (58, 50, 26, 54, 4)), 0.26)
    return img


@tile("shoe", "people: the upper of a shoe, its toe down (tinted)")
def _():
    img = leather(3614, 0.76)
    line_h(img, 44, 0.66)
    rect(img, 0, 57, 64, 64, factor=0.55)
    for y in range(6, 40, 9):
        soft_line(img, 22, y, 42, y, 1.4, 0.4)
    return img


@tile("glove", "people: a leather glove, fingers down (tinted)")
def _():
    img = leather(3616, 0.76)
    for x in (16, 32, 48):
        rect(img, x - 1, 28, x + 1, 64, factor=0.5)
    line_h(img, 26, 0.7)
    rect(img, 0, 0, 64, 8, factor=1.12)
    line_h(img, 8, 0.6)
    return img


@tile("belt", "people: a belt: leather with a buckle in the middle (upper half), a woven sash with a knot (lower half) (tinted)")
def _():
    img = leather(3618, 0.72)
    line_h(img, 2, 0.7)
    line_h(img, 28, 0.6)
    stitches(img, 0, 5, 63, 5, 1.35)
    stitches(img, 0, 25, 63, 25, 1.35)
    rect(img, 22, 1, 42, 30, (190, 172, 128))
    bevel(img, 22, 1, 42, 30, 1.2, 0.6, 2)
    rect(img, 27, 7, 37, 24, (74, 60, 48))
    rect(img, 30, 13, 44, 17, (214, 196, 150))
    sash = cloth(3619, 0.86, 0.1)[32:, :, :]
    img[32:, :, :] = sash
    for y in (36, 43, 50, 57):
        line_h(img, y, 0.74)
    rect(img, 8, 34, 20, 62, factor=1.12)
    line_v(img, 8, 0.6, 34, 62)
    line_v(img, 20, 0.6, 34, 62)
    return img


@tile("pouch", "people: a leather pouch: a flap, a button (tinted)")
def _():
    img = leather(3620, 0.78)
    bevel(img, 0, 0, 64, 64, 1.15, 0.6, 2)
    rect(img, 0, 0, 64, 30, factor=1.08)
    for x in range(64):
        y = int(30 + 6 * math.sin(x * math.pi / 64))
        img[y:y + 2, x, :3] *= 0.5
    button(img, 32, 32, (196, 170, 110), 3)
    return img


# --- Metal and machines --------------------------------------------------------------------------------------------


@tile("metal", "people: plain metal, scratched (tinted)")
def _():
    return metal(3640)


@tile("plate", "people: a metal plate with a rim and rivets (tinted)")
def _():
    img = metal(3642, 0.76)
    bevel(img, 0, 0, 64, 64, 1.2, 0.55, 3)
    for x, y in ((7, 7), (56, 7), (7, 56), (56, 56)):
        rivet(img, x, y)
    stain(img, 3643, 0.2)
    return img


@tile("arm_metal", "people: a mechanical arm: pistons, a joint, bolts, old paint (its own colours)")
def _():
    img = metal(3644, 0.6)
    rect(img, 6, 2, 58, 26, (92, 118, 116))
    bevel(img, 6, 2, 58, 26, 1.25, 0.6, 2)
    stain(img, 3645, 0.5, 6, (0.8, 0.5, 0.32))
    rect(img, 12, 8, 52, 10, (206, 192, 150))
    rect(img, 0, 27, 64, 37, (58, 56, 56))
    for cx in (16, 32, 48):
        disc(img, cx, 32, 4, (150, 146, 138))
        disc(img, cx, 32, 1.8, (52, 48, 46))
    for x in (8, 26, 44):
        rect(img, x, 38, x + 12, 62, (134, 132, 126))
        rect(img, x + 2, 38, x + 4, 62, (196, 194, 186))
        rect(img, x + 9, 38, x + 12, 62, (84, 82, 80))
        rect(img, x, 48, x + 12, 50, (66, 64, 62))
    return img


@tile("hose", "people: a ribbed hose (tinted)")
def _():
    img = light(0.62)
    for y in range(0, 64, 6):
        rect(img, 0, y, 64, y + 2, factor=0.55)
        rect(img, 0, y + 3, 64, y + 5, factor=1.3)
    hgrad_round(img, 0.7)
    return img


@tile("grille", "people: slots in dark metal")
def _():
    img = solid((58, 60, 64))
    grain(img, 3648, 0.06)
    for y in range(4, 60, 8):
        rect(img, 6, y, 58, y + 4, (16, 16, 18))
        rect(img, 6, y + 4, 58, y + 5, (100, 102, 106))
    return img


@tile("dial", "people: a gauge behind glass (its own colours)")
def _():
    img = solid((64, 58, 50))
    disc(img, 32, 32, 29, (166, 138, 82))
    disc(img, 32, 32, 25, (228, 220, 196))
    for k in range(-5, 6):
        a = math.radians(-90 + k * 25)
        for r_ in range(18, 24):
            img[int(32 + math.sin(a) * r_), int(32 + math.cos(a) * r_), :3] = 0.2
    soft_line(img, 32, 32, 44, 18, 1.6, -0.9)
    disc(img, 32, 32, 3, (120, 40, 30))
    return img


@tile("lens", "people: a dark round lens in a brass ring (goggles)")
def _():
    img = clear()
    disc(img, 31.5, 31.5, 31, (168, 134, 76))
    disc(img, 31.5, 31.5, 26, (92, 70, 40))
    disc(img, 31.5, 31.5, 24, (38, 56, 62))
    disc(img, 31.5, 31.5, 17, (52, 82, 88))
    ellipse(img, 23, 22, 7, 4, (170, 206, 206))
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    img[np.hypot(xs - 31.5, ys - 31.5) <= 31, 3] = 1
    return img


@tile("glow_soft", "people: a soft round light (alpha = brightness; tinted)")
def _():
    img = np.ones((TILE, TILE, 4))
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    d = np.hypot(xs - 31.5, ys - 31.5) / 31.5
    img[..., 3] = np.clip(1 - d, 0, 1) ** 1.8
    return img


@tile("spark", "people: a spark or a mote: a bright grain with a halo (alpha = brightness; tinted)")
def _():
    img = np.ones((TILE, TILE, 4))
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    d = np.hypot(xs - 31.5, ys - 31.5) / 31.5
    img[..., 3] = np.clip(np.clip(1 - d * 3.2, 0, 1) + np.clip(1 - d, 0, 1) ** 3 * 0.5, 0, 1)
    return img


@tile("smoke", "people: a wisp of smoke or steam (see-through; tinted)")
def _():
    img = np.ones((TILE, TILE, 4))
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    d = np.hypot(xs - 31.5, ys - 31.5) / 31.5
    n = fbm(3650, 4, 4)
    img[..., 3] = np.clip((1 - d) * 1.3 * (0.4 + n), 0, 1) * 0.7
    return img


# --- Things in the hand (their own colours) ----------------------------------------------------------------------------


@tile("wood", "people: a wooden handle, worn (tinted)")
def _():
    img = light(0.8)
    n = value_noise(3660, 32)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    g = np.sin((xs + 5 * np.sin(ys / 14.0)) * 0.9) * 0.5
    mul(img, g, 0.2)
    grain(img, 3661, 0.08)
    mul(img, (n > 0.86).astype(float), -0.2)
    return img


@tile("weave", "people: basketwork (tinted)")
def _():
    img = light(0.62)
    for y in range(0, 64, 8):
        for x in range(0, 64, 8):
            up = (x // 8 + y // 8) % 2
            if up:
                rect(img, x + 1, y, x + 7, y + 8, factor=1.32)
                rect(img, x + 6, y, x + 7, y + 8, factor=0.7)
            else:
                rect(img, x, y + 1, x + 8, y + 7, factor=1.2)
                rect(img, x, y + 6, x + 8, y + 7, factor=0.7)
    grain(img, 3662, 0.07)
    return img


@tile("rope", "people: rope, twisted (tinted)")
def _():
    img = light(0.8)
    ys, xs = np.mgrid[0:TILE, 0:TILE].astype(float)
    s = (xs + ys * 1.0) % 12
    mul(img, np.abs(s - 6) / 6 - 0.4, -0.5)
    hgrad_round(img, 0.72)
    grain(img, 3663, 0.1)
    return img


@tile("net", "people: a net (tinted, cut out)")
def _():
    img = light(0.8)
    img[..., 3] = 0
    ys, xs = np.mgrid[0:TILE, 0:TILE]
    a = (xs + ys) % 16
    b_ = (xs - ys) % 16
    line = (a < 2) | (b_ < 2)
    img[line, 3] = 1
    knot = (a < 3) & (b_ < 3)
    img[knot, 3] = 1
    mul(img, knot.astype(float), -0.35)
    return img


@tile("book", "people: a book's cover (left half) and its pages (right half)")
def _():
    img = solid((126, 62, 46))
    grain(img, 3665, 0.10)
    rect(img, 0, 0, 5, 64, factor=0.62)
    rect(img, 9, 6, 29, 58, factor=1.12)
    rect(img, 11, 8, 27, 56, factor=0.86)
    disc(img, 19, 28, 5, (214, 180, 96))
    disc(img, 19, 28, 2.6, (126, 62, 46))
    rect(img, 32, 0, 64, 64, (232, 222, 196))
    r = rng(3666)
    for y in range(7, 58, 4):
        x = 36
        while x < 60:
            w = int(r.integers(2, 6))
            rect(img, x, y, min(60, x + w), y + 1, (112, 100, 86))
            x += w + 1
    rect(img, 32, 0, 34, 64, factor=0.78)
    return img


@tile("drawing", "people: a child's drawing: a house, a lamp, two figures hand in hand")
def _():
    img = solid((236, 228, 206))
    grain(img, 3667, 0.05)
    bl, rd, ye, gr = (52, 74, 126), (176, 62, 48), (222, 172, 50), (70, 116, 80)

    def stroke(x0, y0, x1, y1, c):
        n = int(max(abs(x1 - x0), abs(y1 - y0))) * 2
        for i in range(n + 1):
            t = i / max(1, n)
            x, y = int(x0 + (x1 - x0) * t), int(y0 + (y1 - y0) * t)
            rect(img, x, y, x + 2, y + 2, c)
    for a in ((8, 26, 8, 46), (8, 46, 28, 46), (28, 46, 28, 26), (6, 27, 18, 14), (18, 14, 30, 27), (14, 46, 14, 37), (14, 37, 20, 37), (20, 37, 20, 46)):
        stroke(*a, bl)
    stroke(56, 12, 56, 48, gr)
    disc(img, 56, 11, 5, ye)
    for k in range(8):
        a = k * math.pi / 4
        stroke(56 + 7 * math.cos(a), 11 + 7 * math.sin(a), 56 + 9 * math.cos(a), 11 + 9 * math.sin(a), ye)
    for x, s in ((37, 1.0), (47, 0.7)):
        disc(img, x, 48 - 14 * s, 3.4 * s, rd)
        stroke(x, 48 - 11 * s, x, 48 - 4 * s, rd)
        stroke(x, 48 - 4 * s, x - 3, 49, rd)
        stroke(x, 48 - 4 * s, x + 3, 49, rd)
    stroke(37, 40, 47, 42, rd)
    for x in range(0, 62, 6):
        stroke(x, 54 + (x // 6 % 2) * 2, x + 6, 56 - (x // 6 % 2) * 2, bl)
    return img


@tile("screen", "people: a small screen with lines of text (alpha = brightness)")
def _():
    img = np.ones((TILE, TILE, 4))
    img[..., :3] = (0.62, 0.92, 1.0)
    img[..., 3] = 0.16
    r = rng(3668)
    for y in range(6, 58, 6):
        img[y:y + 2, 6:int(r.integers(24, 58)), 3] = 0.95
    img[34:52, 36:58, 3] = 0.3
    for x in range(37, 58, 3):
        h_ = int(r.integers(3, 16))
        img[52 - h_:52, x:x + 2, 3] = 1.0
    return img


@tile("fish", "people: a fish's side: scales, a pale belly, head to the left (its own colours)")
def _():
    img = solid((118, 140, 146))
    for y in range(0, 64, 6):
        for x in range(0, 70, 8):
            xx = x + (y // 6 % 2) * 4
            ellipse(img, xx, y + 3, 4, 3.4, factor=1.12)
            ellipse(img, xx + 1, y + 3, 3, 2.4, factor=0.92)
    rect(img, 0, 42, 64, 64, factor=1.4)
    rect(img, 0, 0, 64, 12, factor=0.66)
    rect(img, 0, 0, 15, 64, factor=0.86)
    line_v(img, 15, 0.55)
    disc(img, 8, 24, 4, (236, 214, 120))
    disc(img, 8, 24, 2, (16, 16, 18))
    return img


@tile("crate", "people: a crate's side: boards, iron corners, a stencilled mark")
def _():
    img = solid((150, 118, 80))
    grain(img, 3670, 0.12)
    for y in (0, 16, 32, 48):
        line_h(img, y, 0.5)
        line_h(img, y + 1, 1.12)
    rect(img, 0, 0, 7, 64, factor=0.8)
    rect(img, 57, 0, 64, 64, factor=0.8)
    for x0, y0 in ((0, 0), (52, 0), (0, 52), (52, 52)):
        rect(img, x0, y0, x0 + 12, y0 + 12, (92, 88, 84))
        rivet(img, x0 + 6, y0 + 6)
    disc(img, 32, 32, 9, (58, 74, 78))
    disc(img, 32, 32, 6, (150, 118, 80))
    rect(img, 30, 24, 34, 40, (58, 74, 78))
    stain(img, 3671, 0.25)
    return img


@tile("glaze", "people: glazed pottery: a pale upper, a blue band, a brown foot (its own colours)")
def _():
    img = solid((214, 204, 184))
    grain(img, 3672, 0.05)
    rect(img, 0, 18, 64, 34, (70, 106, 124))
    for x in range(0, 64, 8):
        disc(img, x + 4, 26, 2.6, (214, 204, 184))
    rect(img, 0, 50, 64, 64, (124, 84, 56))
    for x in range(64):
        img[50 + int(2 * math.sin(x * 0.5)):52 + int(2 * math.sin(x * 0.5)), x, :3] = (0.62, 0.48, 0.36)
    hgrad_round(img, 0.78)
    return img


@tile("lute", "people: a lute's top: pale wood, a rose, strings (its own colours)")
def _():
    img = solid((196, 148, 88))
    grain(img, 3674, 0.08)
    for x in range(0, 64, 5):
        line_v(img, x, 0.93)
    disc(img, 32, 26, 10, (60, 38, 26))
    disc(img, 32, 26, 8, (128, 88, 50))
    for k in range(6):
        a = k * math.pi / 3
        disc(img, 32 + 4 * math.cos(a), 26 + 4 * math.sin(a), 2, (44, 28, 20))
    rect(img, 20, 48, 44, 52, (74, 46, 30))
    for x in (26, 29, 32, 35, 38):
        line_v(img, x, 1.4, 0, 50)
    bevel(img, 0, 0, 64, 64, 1.1, 0.6, 3)
    return img


@tile("petals", "people: a bunch of flowers (cut out, its own colours)")
def _():
    img = clear()
    r = rng(3676)
    for _i in range(16):
        x = r.uniform(20, 44)
        for y in range(28, 64):
            xx = int(32 + (x - 32) * (64 - y) / 36)
            img[y, xx, :] = (0.32, 0.46, 0.30, 1)
    for _i in range(13):
        x, y = r.uniform(8, 56), r.uniform(7, 36)
        c = ((236, 226, 236), (170, 140, 206), (232, 196, 120))[int(r.integers(0, 3))]
        for k in range(5):
            a = k * 2 * math.pi / 5 + r.uniform(0, 1)
            cx, cy = x + 3.6 * math.cos(a), y + 3.6 * math.sin(a)
            ys, xs = np.mgrid[0:TILE, 0:TILE]
            m = np.hypot(xs - cx, ys - cy) < 2.7
            img[m, :3] = [v / 255 * r.uniform(0.9, 1.0) for v in c]
            img[m, 3] = 1
        disc(img, x, y, 1.7, (214, 160, 50))
    return img
