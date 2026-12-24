"""Phase 34: small pictures for what is in the air of the second chapter: dust, smoke, sparks, flakes,
feathers. "light" tiles are for the added light layer (their brightness is their colour, black adds
nothing), the others for the see-through layer (white, tinted in the game, alpha = how thick)."""
from gen_interior_textures import *


def _grid():
    yy, xx = np.mgrid[0:TILE, 0:TILE]
    x = (xx + 0.5) / TILE * 2 - 1
    y = (yy + 0.5) / TILE * 2 - 1
    return x, y, np.sqrt(x * x + y * y)


def _light(a):
    img = np.ones((TILE, TILE, 4))
    img[..., :3] = np.clip(a, 0, 1)[..., None]
    return img


def _veil(a, shade_=None):
    img = np.ones((TILE, TILE, 4))
    if shade_ is not None:
        img[..., :3] = np.clip(shade_, 0, 1)[..., None]
    img[..., 3] = np.clip(a, 0, 1)
    return img


@tile("dot", "light: a soft round shine")
def _():
    x, y, r = _grid()
    return _light(np.clip(1 - r, 0, 1) ** 2.2 + 0.7 * np.exp(-(r * 5.0) ** 2))


@tile("star", "light: a spark with four thin rays")
def _():
    x, y, r = _grid()
    rays = np.exp(-np.abs(x) * 26) * np.clip(1 - np.abs(y), 0, 1) ** 2 + np.exp(-np.abs(y) * 26) * np.clip(1 - np.abs(x), 0, 1) ** 2
    return _light(0.75 * rays + np.exp(-(r * 6.5) ** 2) + 0.18 * np.clip(1 - r, 0, 1) ** 2)


@tile("streak", "light: a long thin shine, brightest at the top (a spark's way, a line of speed)")
def _():
    x, y, r = _grid()
    along = (1 - y) / 2
    return _light(np.exp(-(x * 5.0) ** 2) * np.clip(along, 0, 1) ** 1.5 * np.clip((1 + y) * 9, 0, 1))


@tile("ring", "light: a ring")
def _():
    x, y, r = _grid()
    return _light(np.exp(-((r - 0.82) * 11) ** 2) + 0.16 * np.clip(r / 0.82, 0, 1) ** 4 * (r < 0.82))


@tile("flare", "light: a blast's flash, ragged")
def _():
    x, y, r = _grid()
    a = np.arctan2(y, x)
    ragged = 0.62 + 0.20 * np.sin(a * 7 + 1.0) + 0.12 * np.sin(a * 13 + 2.0) + 0.06 * np.sin(a * 23)
    return _light(np.clip(1 - r / ragged, 0, 1) ** 0.8)


def _puff(seed, hole=0.0):
    x, y, r = _grid()
    n = fbm(seed, 4, 3)
    n = (n - n.min()) / (n.max() - n.min())
    # (The noise wraps round: near the rim it is faded, so no edge is seen.)
    a = np.clip(1.10 - r * (1.0 + 0.55 * (1 - n)) - hole * np.clip(0.5 - r, 0, 1), 0, 1)
    a = a * a * (3 - 2 * a) * (0.55 + 0.55 * n)
    a *= np.clip((1 - r) * 5, 0, 1)
    lit = 0.72 + 0.34 * n - 0.16 * y
    return _veil(a, lit)


@tile("puff_a", "a cloud of dust or smoke")
def _():
    return _puff(3401)


@tile("puff_b", "a cloud of dust or smoke")
def _():
    return _puff(3422)


@tile("puff_c", "a thinner cloud, torn")
def _():
    return _puff(3463, 0.8)


@tile("mist", "a very soft wide veil")
def _():
    x, y, r = _grid()
    n = fbm(3477, 3, 2)
    return _veil(np.clip(1 - r, 0, 1) ** 1.6 * (0.55 + 0.7 * n))


@tile("flake", "a crumb of salt or a snow flake")
def _():
    x, y, r = _grid()
    a = np.arctan2(y, x)
    return _veil(np.clip((0.62 + 0.20 * np.cos(a * 6) - r) * 6, 0, 1))


@tile("feather", "a gull's feather")
def _():
    x, y, r = _grid()
    w = 0.34 * np.sqrt(np.clip(1 - (y * 1.08) ** 2, 0, 1)) * (0.72 + 0.28 * (y < 0.35))
    bend = x + 0.14 * y * y - 0.06
    barbs = 0.80 + 0.20 * np.sin((y * 1.0 + np.abs(bend) * 1.2) * 42)
    a = np.clip((w - np.abs(bend)) * 22, 0, 1)
    quill = np.clip(1 - np.abs(bend) * 26, 0, 1) * (y > -0.9)
    return _veil(np.maximum(a, quill), np.clip(barbs * (0.86 + 0.14 * (np.abs(bend) < 0.05)), 0, 1))


@tile("leaf", "a dry leaf of kelp")
def _():
    x, y, r = _grid()
    w = 0.26 * np.sqrt(np.clip(1 - y * y, 0, 1)) + 0.05 * np.sin(y * 15)
    bend = x - 0.22 * np.sin(y * 2.4)
    a = np.clip((w - np.abs(bend)) * 20, 0, 1)
    vein = 1 - 0.35 * np.clip(1 - np.abs(bend) * 24, 0, 1)
    return _veil(a, vein * (0.78 + 0.22 * fbm(3491, 3, 5)))


@tile("bubble", "a bubble: a thin rim and a glint")
def _():
    x, y, r = _grid()
    rim = np.exp(-((r - 0.80) * 13) ** 2) * 0.8
    glint = np.exp(-(((x + 0.34) * 5) ** 2 + ((y + 0.38) * 7) ** 2))
    return _veil(np.clip(rim + glint + 0.07 * (r < 0.8), 0, 1))


@tile("drop", "drops of spray")
def _():
    x, y, r = _grid()
    a = np.zeros((TILE, TILE))
    g = rng(3507)
    for _i in range(13):
        cx, cy = (g.random(2) - 0.5) * 1.5
        s = 0.05 + g.random() * 0.10
        a = np.maximum(a, np.clip((1 - np.sqrt((x - cx) ** 2 + ((y - cy) * 0.7) ** 2) / s) * 2.2, 0, 1))
    return _veil(a)


@tile("shard", "a broken piece (cut out), grey")
def _():
    x, y, r = _grid()
    a = np.arctan2(y, x)
    edge = 0.62 + 0.18 * np.sin(a * 3 + 0.7) + 0.13 * np.sin(a * 5 + 2.1)
    n = fbm(3521, 4, 4)
    img = _veil((r < edge).astype(float), 0.50 + 0.42 * n + 0.10 * (x - y))
    return img
