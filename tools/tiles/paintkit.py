"""Phase 34: brushes for the prop tiles (common, harbour, home): wood, paint, rust, cloth, stone, small pictures.

Not a group of its own: the groups import it. Everything is painted in code; nothing is taken from films or games.
"""
from gen_interior_textures import *

N = TILE
YY, XX = np.mgrid[0:N, 0:N]


def soft(seed, base=4, octaves=3):
    """Clouds, 0..1, tileable, spread over the whole range."""
    f = fbm(seed, octaves, base)
    return np.clip((f - f.min()) / max(1e-6, f.max() - f.min()), 0, 1)


def px(seed, cell=1):
    """A random number per pixel (or per cell of pixels), 0..1."""
    m = (N + cell - 1) // cell
    return np.repeat(np.repeat(rng(seed * 977 + 5).random((m, m)), cell, 0), cell, 1)[:N, :N]


def mul(img, f):
    img[..., :3] = np.clip(img[..., :3] * (f[..., None] if np.ndim(f) == 2 else f), 0, 1)
    return img


def blend(img, rgb, a):
    a = np.clip(a, 0, 1)
    a = a[..., None] if np.ndim(a) == 2 else a
    img[..., :3] = img[..., :3] * (1 - a) + np.array(rgb) / 255.0 * a
    return img


def steps(f, n=20):
    """Fewer tones: reads as pixels, not as a photograph."""
    return np.round(f * n) / n


def rough(rgb, seed, cloud=0.2, fine=0.1, base=4):
    img = solid(rgb)
    v = 1.0 + (soft(seed, base) - 0.5) * 2 * cloud + (px(seed, 2) - 0.5) * fine + (px(seed + 1) - 0.5) * fine
    return mul(img, steps(v))


def relief(img, h, k=0.9):
    """Light from the upper left on a height field."""
    d = (h - np.roll(np.roll(h, 1, 0), 1, 1)) * k
    return mul(img, np.clip(1.0 + d, 0.4, 1.6))


def cells(seed, points, size=N):
    r = rng(seed)
    p = r.random((points, 2)) * size
    best, second, who = np.full((N, N), 1e9), np.full((N, N), 1e9), np.zeros((N, N), int)
    for k, (py, qx) in enumerate(p):
        dy, dx = np.abs(YY + 0.5 - py), np.abs(XX + 0.5 - qx)
        d = np.hypot(np.minimum(dy, size - dy), np.minimum(dx, size - dx))
        nearer = d < best
        second = np.where(nearer, best, np.minimum(second, d))
        who = np.where(nearer, k, who)
        best = np.where(nearer, d, best)
    return best, second, who


def board(rgb, seed, streak=0.2, knots=2, ends=False):
    """One wide board, the grain along u."""
    img = solid(rgb)
    r = rng(seed)
    rows = np.repeat(r.random((N, 1)), N, 1)
    wave = (soft(seed + 3, 4, 2) - 0.5) * 7
    yy = np.clip(np.floor(YY + wave), 0, N - 1).astype(int)
    lines = rows[yy, 0]
    long = value_noise(seed + 9, 4)
    f = 1.0 + (lines - 0.5) * 2 * streak + (long - 0.5) * streak + (px(seed + 2) - 0.5) * 0.07
    for _ in range(knots):
        cx, cy = r.integers(6, N - 6), r.integers(4, N - 4)
        d = np.hypot((XX - cx) / 2.2, YY - cy)
        f *= np.where(d < 3.2, 0.72 + 0.09 * np.floor(d), 1.0)
        f *= np.where((d >= 3.2) & (d < 4.6), 1.08, 1.0)
    for _ in range(5):  # cracks along the grain
        y, x, l = r.integers(0, N), r.integers(0, N), r.integers(8, 26)
        for i in range(l):
            f[y, (x + i) % N] *= 0.66
            f[(y + 1) % N, (x + i) % N] *= 1.1
    if ends:
        f[:, 0:2] *= 0.8
        f[:, N - 2:] *= 0.8
    return mul(img, steps(f, 24))


def planks(rgb, seed, count=4, streak=0.18, gap=0.42, vary=0.14, nails=True):
    """Boards side by side, the grain along u."""
    img = board(rgb, seed, streak, 3)
    r = rng(seed + 77)
    w = N // count
    f = np.ones((N, N))
    for k in range(count):
        y0 = k * w
        f[y0:y0 + w] *= 1.0 + (r.random() - 0.5) * 2 * vary
        f[y0] *= 1.16
        f[y0 + w - 2] *= 0.86
        f[y0 + w - 1] *= gap
        j = int(r.integers(4, N - 4))
        f[y0:y0 + w - 1, j] *= 0.5
        f[y0:y0 + w - 1, (j + 1) % N] *= 1.12
        if nails:
            for dx in (-3, 4):
                for dy in (3, w - 5):
                    f[y0 + dy, (j + dx) % N] *= 0.45
                    f[y0 + dy - 1, (j + dx) % N] *= 1.15
    return mul(img, f)


def chipped(img, seed, amount, under, edges=0.0, rim=1.25, base=6):
    """Paint gone in flakes: what is under it shows, the flake's upper edge throws a shadow, its lower one shines."""
    f = soft(seed, base, 4)
    if edges:
        e = np.minimum(np.minimum(XX, N - 1 - XX), np.minimum(YY, N - 1 - YY)) / (N * 0.5)
        f = f + np.clip(0.35 - e, 0, 1) * edges
    m = f > 1.0 - amount
    if isinstance(under, tuple):
        base_img = rough(under, seed + 5, 0.25, 0.16)
    else:
        base_img = under
    img[m] = base_img[m]
    up = m & ~np.roll(m, 1, 0)
    down = m & ~np.roll(m, -1, 0)
    img[up, :3] = img[up, :3] * 0.6
    low = np.roll(down, 1, 0) & ~m
    img[low, :3] = np.clip(img[low, :3] * rim, 0, 1)
    return img


def runs(img, seed, count, rgb=(118, 62, 34), strength=0.5, longest=34, width=2):
    """Streaks running down from rusty spots."""
    r = rng(seed)
    a = np.zeros((N, N))
    for _ in range(count):
        x, y, l, w = r.integers(0, N), r.integers(0, N), r.integers(8, longest), r.integers(1, width + 1)
        for i in range(l):
            a[(y + i) % N, [(x + k) % N for k in range(w)]] = np.maximum(a[(y + i) % N, [(x + k) % N for k in range(w)]], (1 - i / l) * (0.6 + r.random() * 0.4))
    return blend(img, rgb, a * strength)


def cloth(rgb, seed, weave=0.07, folds=0.16, dirt=0.12):
    img = solid(rgb)
    f = 1.0 + ((XX + YY) % 2 - 0.5) * weave + ((XX // 2) % 2 - 0.5) * weave * 0.5
    f += (np.repeat(value_noise(seed, 8)[:1, :], N, 0) - 0.5) * folds + (soft(seed + 4, 4) - 0.5) * 2 * dirt
    return mul(img, steps(f, 26))


def rows_h(img, ys, f, light=1.12):
    for y in ys:
        line_h(img, y % N, f)
        line_h(img, (y + 1) % N, light)
    return img


def clear():
    return np.zeros((N, N, 4))


class Ink:
    """A small picture drawn with hard pixels, on nothing; scale 1 = the tile's pixels."""

    def __init__(self, w=N, h=N, back=(0, 0, 0, 0)):
        self.im = Image.new("RGBA", (w, h), back)
        self.d = ImageDraw.Draw(self.im)

    def poly(self, pts, c):
        self.d.polygon([tuple(p) for p in pts], fill=c)
        return self

    def line(self, pts, c, w=1):
        self.d.line([tuple(p) for p in pts], fill=c, width=w)
        return self

    def rect(self, x0, y0, x1, y1, c):
        self.d.rectangle((x0, y0, x1, y1), fill=c)
        return self

    def oval(self, x0, y0, x1, y1, c, o=None, w=1):
        self.d.ellipse((x0, y0, x1, y1), fill=c, outline=o, width=w)
        return self

    def arc(self, x0, y0, x1, y1, a, b, c, w=1):
        self.d.arc((x0, y0, x1, y1), a, b, fill=c, width=w)
        return self

    def array(self):
        return np.asarray(self.im).astype(float) / 255.0


def paste(img, small, x, y, alpha=1.0, keep=False):
    """Lays a small picture onto a tile at x, y; keep: the tile's own holes stay."""
    h, w = small.shape[:2]
    part = img[y:y + h, x:x + w]
    a = small[:part.shape[0], :part.shape[1], 3:4] * alpha
    part[..., :3] = part[..., :3] * (1 - a) + small[:part.shape[0], :part.shape[1], :3] * a
    if not keep:
        part[..., 3:4] = np.maximum(part[..., 3:4], a)
    return img


def shaded(small, seed, grainy=0.12, edge=True):
    """Light and wear on a small drawn picture."""
    h, w = small.shape[:2]
    f = 1.0 + (np.random.default_rng(seed).random((h, w)) - 0.5) * 2 * grainy
    small[..., :3] = np.clip(small[..., :3] * f[..., None], 0, 1)
    if edge:
        m = small[..., 3] > 0.5
        up = m & ~np.roll(m, 1, 0)
        down = m & ~np.roll(m, -1, 0)
        small[up, :3] = np.clip(small[up, :3] * 1.18, 0, 1)
        small[down, :3] *= 0.72
    return small


# The invented script of the harbour: strokes on a line, never a real letter.
def glyph(d, x, y, h, seed, c):
    """One sign of the script, about h * 0.6 wide; returns its width."""
    r = np.random.default_rng(seed * 7919 + 13)
    w = max(2, int(round(h * 0.55)))
    k = int(r.integers(0, 9))
    m = y + h // 2
    if k == 0:
        d.line((x + w // 2, y, x + w // 2, y + h - 1), fill=c); d.line((x + w // 2, m, x + w - 1, m), fill=c); d.point((x, y), fill=c); d.point((x, y + h - 1), fill=c)
    elif k == 1:
        d.line((x, y, x + w - 1, y), fill=c); d.line((x + w - 1, y, x + w - 1, y + h - 1), fill=c); d.point((x, y + h - 1), fill=c)
    elif k == 2:
        d.arc((x, y, x + w - 1, y + h - 1), 90, 360, fill=c)
    elif k == 3:
        d.line((x, y + h - 1, x + w // 2, y), fill=c); d.line((x + w // 2, y, x + w - 1, y + h - 1), fill=c)
    elif k == 4:
        d.line((x, y, x, m), fill=c); d.line((x, m, x + w - 1, m), fill=c); d.line((x + w - 1, m, x + w - 1, y + h - 1), fill=c)
    elif k == 5:
        d.rectangle((x, m, x + w - 1, y + h - 1), outline=c); d.point((x + w // 2, y), fill=c)
    elif k == 6:
        d.line((x + w // 2, y, x + w // 2, y + h - 1), fill=c); d.line((x, y + h - 1, x + w - 1, y + h - 1), fill=c); d.point((x, y), fill=c)
    elif k == 7:
        d.arc((x, y, x + w - 1, y + h - 1), 270, 180, fill=c); d.point((x + w // 2, m), fill=c)
    else:
        d.line((x, y, x + w - 1, y), fill=c); d.line((x + w - 1, m, x + w - 1, y + h - 1), fill=c); d.line((x, y + h - 1, x + w - 1, y + h - 1), fill=c)
    return w


def script(ink, x, y, h, count, seed, c, gap=None):
    """A line of the script; words of two to five signs."""
    r = np.random.default_rng(seed)
    word = int(r.integers(2, 6))
    for i in range(count):
        x += glyph(ink.d, x, y, h, int(r.integers(0, 40)), c) + (gap if gap is not None else max(1, h // 5))
        word -= 1
        if word == 0:
            x += max(1, h // 2)
            word = int(r.integers(2, 6))
    return x
