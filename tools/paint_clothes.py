#!/usr/bin/env python3
"""
Makes the clothes of the second chapter (Phase 34): five outfits that are worn over the player's own skin. Every outfit is a
handful of boxes in the game's own pixel size, each with a cut of its own, and one picture of 128 x 128 they are painted on. This
script is the only source of both. Run from the repository root:

    python3 tools/paint_clothes.py            writes src/main/resources/assets/sabercraft/clothes/<name>.json and
                                              src/client/resources/assets/sabercraft/textures/clothes/<name>.png
    python3 tools/paint_clothes.py --look out.png skin.png [slim]   draws all of them on a skin, in several poses

Needs Pillow and numpy. Boxes are in the space of the game's figure: pixels, y downwards from the neck, the face at z < 0, the right
arm at x < 0. Limbs count from their joint. A "flap" hangs at a hip (or a shoulder) and is moved by the legs, see ClothesModel.java.
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

HOME = os.path.join("src", "client", "resources", "assets", "sabercraft")
CUTS = os.path.join("src", "main", "resources", "assets", "sabercraft", "clothes")
SHEET = 128


def rgb(c):
    return np.array([int(c[i:i + 2], 16) for i in (0, 2, 4)], dtype=np.float32)


def mix(a, b, k):
    return rgb(a) * (1 - k) + rgb(b) * k if isinstance(a, str) else a * (1 - k) + b * k


FACES = ("right", "front", "left", "back")


class Sheet:
    """The painted faces of one box."""

    def __init__(self, w, h, d, rng):
        self.w, self.h, self.d, self.rng = w, h, d, rng
        size = {"top": (d, w), "bottom": (d, w), "right": (h, d), "front": (h, w), "left": (h, d), "back": (h, w)}
        self.f = {k: np.zeros((a, b, 4), dtype=np.float32) for k, (a, b) in size.items()}

    def names(self, faces):
        return [faces] if isinstance(faces, str) else faces or ("top", "bottom") + FACES

    def cloth(self, colour, faces=None, weave=0.05, fold=0.0, low=None, edge=0.07):
        """A woven colour: uneven by a few steps, darker to the edges, with folds from top to bottom; `low` is the colour at the hem."""
        top = rgb(colour) if isinstance(colour, str) else colour
        down = top if low is None else rgb(low)

        for name in self.names(faces):
            a = self.f[name]
            h, w = a.shape[:2]
            folds = self.rng.choice([0.0, 0.0, -fold, fold * 0.6], size=w)

            for y in range(h):
                k = y / max(1, h - 1) if name not in ("top", "bottom") else (0.0 if name == "top" else 1.0)
                base = top * (1 - k) + down * k

                for x in range(w):
                    s = 1.0 + self.rng.choice([-weave, 0.0, 0.0, weave * 0.8])
                    s += folds[x] * (0.4 + 0.6 * k)

                    if w > 2 and x in (0, w - 1):
                        s -= edge

                    if h > 3 and y == h - 1:
                        s -= edge

                    a[y, x, :3] = base * s
                    a[y, x, 3] = 255
        return self

    def dot(self, face, x, y, colour):
        a = self.f[face]
        if 0 <= y < a.shape[0] and 0 <= x < a.shape[1]:
            a[y, x, :3] = rgb(colour)
            a[y, x, 3] = 255
        return self

    def box(self, face, x0, y0, x1, y1, colour, weave=0.03):
        for y in range(y0, y1):
            for x in range(x0, x1):
                a = self.f[face]
                if 0 <= y < a.shape[0] and 0 <= x < a.shape[1]:
                    a[y, x, :3] = rgb(colour) * (1 + self.rng.choice([-weave, 0, weave]))
                    a[y, x, 3] = 255
        return self

    def rows(self, y0, y1, colour, faces=FACES, weave=0.04):
        for name in self.names(faces):
            self.box(name, 0, y0, self.f[name].shape[1], y1, colour, weave)
        return self

    def around(self, x, y, colour):
        """A pixel on the strip of the four sides, counted from the back edge of the right side."""
        ring = 2 * (self.w + self.d)
        x %= ring

        for name in FACES:
            n = self.f[name].shape[1]
            if x < n:
                return self.dot(name, x, y, colour)
            x -= n

    def hole(self, face, x0=0, y0=0, x1=99, y1=99):
        self.f[face][y0:y1, x0:x1, 3] = 0
        return self

    def scale(self, face, y0, y1, k):
        self.f[face][y0:y1, :, :3] *= k
        return self


class Clothes:
    def __init__(self, name, seed):
        self.name = name
        self.rng = np.random.default_rng(seed)
        self.sheet = np.zeros((SHEET, SHEET, 4), dtype=np.float32)
        self.pieces = []
        self.flaps = {}
        self.todo = []

    def add(self, bone, o, s, g, paint, arms=None, mirror=False, like=None):
        """A box: its bone, its corner, its size, how much it is puffed up, what paints it; `like`: on the picture of another one."""
        g = (g, g, g) if isinstance(g, (int, float)) else g
        piece = {"bone": bone, "o": list(o), "s": list(s), "g": list(g), "arms": arms, "mirror": mirror}

        if like is None:
            sheet = Sheet(s[0], s[1], s[2], self.rng)
            paint(sheet)
            piece["sheet"] = sheet
        else:
            piece["like"] = like

        self.pieces.append(piece)
        return piece

    def arm(self, y, h, g, paint, sides="both", grow=0):
        """A piece around an arm, for classic and for slim ones. `grow`: wider by so many pixels on each side."""
        for arms, w in (("wide", 4), ("slim", 3)):
            first = None

            for side in ("right", "left"):
                if sides not in ("both", side):
                    continue
                x = (-3 if arms == "wide" else -2) if side == "right" else -1
                first_here = self.add(side + "_arm", (x - grow, y, -2 - grow), (w + 2 * grow, h, 4 + 2 * grow), g, paint, arms, side == "left", first)
                first = first or first_here

    def leg(self, y, h, g, paint):
        first = self.add("right_leg", (-2, y, -2), (4, h, 4), g, paint)
        # (A hair thicker: where the legs cover each other nothing flickers.)
        gx, gy, gz = (g, g, g) if isinstance(g, (int, float)) else g
        self.add("left_leg", (-2, y, -2), (4, h, 4), (gx, gy, gz + 0.04), paint, None, True, first)

    def flap(self, name, kind, side, pivot, o, s, g, paint, mirror=False, like=None):
        """Something that hangs: kind front/back/side goes with the leg of that side, tabard with both, cape with the wind."""
        self.flaps[name] = {"kind": kind, "side": side, "pivot": list(pivot)}
        return self.add(name, o, s, g, paint, None, mirror, like)

    def pack(self):
        """Finds every painted box its place on the picture."""
        own = [p for p in self.pieces if "sheet" in p]
        own.sort(key=lambda p: -(p["s"][1] + p["s"][2]))
        x = y = tall = 0

        for p in own:
            w, h, d = p["s"]
            bw, bh = 2 * (w + d), h + d

            if x + bw > SHEET:
                x, y, tall = 0, y + tall, 0

            if y + bh > SHEET:
                raise SystemExit(self.name + ": the picture is full")

            p["uv"] = [x, y]
            f = p["sheet"].f

            for name, (u, v) in {"top": (d, 0), "bottom": (d + w, 0), "right": (0, d), "front": (d, d), "left": (d + w, d), "back": (2 * d + w, d)}.items():
                a = f[name]
                self.sheet[y + v:y + v + a.shape[0], x + u:x + u + a.shape[1]] = a

            x += bw
            tall = max(tall, bh)

        for p in self.pieces:
            if "like" in p:
                p["uv"] = p["like"]["uv"]

    def cells(self, first):
        """The same boxes (with classic arms) on tiles of 64 x 64, for the stands on the market: [tiles]; each box gets its [tile, x, y]."""
        own = [p for p in self.pieces if "sheet" in p and p["arms"] in (None, "wide")]
        own.sort(key=lambda p: (-(p["s"][1] + p["s"][2]), -(p["s"][0] + p["s"][2])))
        tiles, shelves = [], []

        for p in own:
            w, h, d = p["s"]
            bw, bh = 2 * (w + d), h + d
            # (A pixel between them: from far off the picture gets blurred.)
            for shelf in shelves:
                if shelf[1] + bw <= 64 and bh <= shelf[3]:
                    break
            else:
                n = next((n for n in range(len(tiles)) if sum(0 if t[0] != n else t[3] + 1 for t in shelves) + bh <= 64), None)
                if n is None:
                    tiles.append(np.zeros((64, 64, 4), dtype=np.float32))
                    n = len(tiles) - 1
                shelf = [n, 0, sum(0 if t[0] != n else t[3] + 1 for t in shelves), bh]
                shelves.append(shelf)
            n, x, y, _ = shelf
            p["cell"] = [first + n, x, y]
            shelf[1] += bw + 1
            u, v = p["uv"]
            tiles[n][y:y + bh, x:x + bw] = self.sheet[v:v + bh, u:u + bw]

        for p in self.pieces:
            if "like" in p and p["arms"] in (None, "wide"):
                p["cell"] = p["like"]["cell"]

        return tiles

    def picture(self):
        return Image.fromarray(np.clip(self.sheet, 0, 255).astype(np.uint8), "RGBA")

    def write(self):
        boxes = []

        for p in self.pieces:
            b = {"bone": p["bone"], "at": p["o"], "size": p["s"], "grow": p["g"], "uv": p["uv"]}
            if p["arms"]:
                b["arms"] = p["arms"]
            if p["mirror"]:
                b["mirror"] = True
            if "cell" in p:
                b["cell"] = p["cell"]
            boxes.append(b)

        os.makedirs(CUTS, exist_ok=True)
        os.makedirs(os.path.join(HOME, "textures", "clothes"), exist_ok=True)
        lines = ",\n".join("\t\t" + json.dumps(b) for b in boxes)
        flaps = ",\n".join("\t\t" + json.dumps(k) + ": " + json.dumps(v) for k, v in self.flaps.items())

        with open(os.path.join(CUTS, self.name + ".json"), "w", newline="\n") as out:
            out.write("{\n\t\"flaps\": {\n" + flaps + "\n\t},\n\t\"boxes\": [\n" + lines + "\n\t]\n}\n")

        self.picture().save(os.path.join(HOME, "textures", "clothes", self.name + ".png"), optimize=True)


def boots(c, colour, sole, high, g=0.42, trim=None):
    """Boots from `high` pixels above the floor."""
    def paint(s):
        s.cloth(colour, weave=0.05)
        s.rows(high - 1, high, sole)
        s.box("bottom", 0, 0, 4, 4, sole)
        s.scale("front", high - 3, high - 1, 1.08)
        if trim:
            s.rows(0, 1, trim)
    c.leg(12 - high, high, (g, 0.25, g), paint)


# --- The five ------------------------------------------------------------------------------------------------------------------


def wanderer():
    """Wide and warm: an open sand-coloured robe over a light shirt, a shoulder wrap, a hood down the back, a broad red-brown sash."""
    c = Clothes("wanderer", 11)
    robe, dark, shirt, sash, wrap, trim = "B8935A", "8A6A3E", "E9DDBB", "93452A", "6E4F34", "E2C88E"

    c.add("body", (-4, 0, -2), (8, 12, 4), 0.32, lambda s: (
        s.cloth(shirt, weave=0.03),
        [s.dot("front", x, y, "C9B88E") for x, y in ((2, 0), (3, 1), (3, 2), (4, 3), (5, 0), (5, 1), (4, 2), (4, 4), (5, 5), (5, 6))], s.hole("top")))

    def open_robe(s):
        s.cloth(robe, weave=0.05, fold=0.07)
        s.hole("front", 3, 0, 5, 12)
        for y in range(12):
            s.dot("front", 2, y, trim)
            s.dot("front", 5, y, trim)
        s.hole("top").hole("bottom")
    c.add("body", (-4, 0, -2), (8, 12, 4), 0.56, open_robe)

    def belt(s):
        s.cloth(sash, weave=0.06)
        s.rows(1, 2, "7A3620")
        s.box("front", 5, 0, 7, 3, "A9583A")
        s.hole("top").hole("bottom")
    c.add("body", (-4, 8, -2), (8, 3, 4), 0.78, belt)
    c.add("body", (1, 10, -4), (2, 5, 1), (0.0, 0.0, -0.25), lambda s: (s.cloth("A9583A", fold=0.06), s.rows(4, 5, trim)))

    # The wrap around the shoulders, and the hood that lies on the back.
    def shawl(s):
        s.cloth(wrap, weave=0.06, fold=0.05)
        s.rows(3, 4, trim)
        for x in range(0, 24, 2):
            s.around(x, 3, "93452A")
        s.hole("bottom")
    c.add("body", (-4, 0, -2), (8, 4, 4), (0.95, 0.35, 0.95), shawl)
    c.arm(-2, 4, (0.85, 0.62, 0.85), lambda s: (s.cloth(wrap, fold=0.05), s.rows(3, 4, trim), [s.around(x, 3, "93452A") for x in range(0, 16, 2)], s.hole("bottom")))
    c.add("body", (-4, -1, -2), (8, 2, 4), (1.15, 0.2, 1.25), lambda s: (s.cloth("7C5A3C", weave=0.06), s.hole("top").hole("bottom"), s.hole("front", 3, 0, 5, 1)))
    c.add("body", (-3, -1, 3), (6, 5, 2), (0.2, 0.0, 0.1), lambda s: (s.cloth("7C5A3C", weave=0.05, fold=0.06), s.box("top", 1, 0, 5, 2, "4A3422"), s.rows(4, 5, "5E4229")))

    # Sleeves that open like bells.
    c.arm(-2, 11, 0.3, lambda s: (s.cloth(shirt, weave=0.03), s.rows(10, 11, "C9B88E")))
    c.arm(-2, 8, 0.52, lambda s: (s.cloth(robe, fold=0.06), s.hole("bottom")))
    c.arm(5, 4, (0.95, 0.1, 0.95), lambda s: (s.cloth(robe, fold=0.08), s.rows(3, 4, trim), s.cloth("5E4229", "bottom"), s.hole("top")))

    c.leg(0, 11, 0.24, lambda s: (s.cloth("6B5136"), s.rows(6, 11, "CDBB91"), [s.rows(y, y + 1, "A8946A") for y in (7, 9)]))
    boots(c, "5A3B26", "33221A", 4)

    def panel(s):
        s.cloth(robe, fold=0.09, low=dark)
        s.rows(8, 9, trim)
        for y in range(9):
            s.dot("front", 3, y, trim)
    c.flap("front_right", "front", "right", (-1.9, 11.4, -2.35), (-2, 0, -1), (4, 9, 1), (0.28, 0.0, -0.3), lambda s: (panel(s), s.box("front", 3, 0, 4, 9, trim)))
    c.flap("front_left", "front", "left", (1.9, 11.4, -2.41), (-2, 0, -1), (4, 9, 1), (0.28, 0.0, -0.3), lambda s: (s.cloth(robe, fold=0.09, low=dark), s.rows(8, 9, trim), s.box("front", 0, 0, 1, 9, trim)))
    c.flap("back_right", "back", "right", (-1.9, 11.4, 2.35), (-2, 0, 0), (4, 10, 1), (0.3, 0.0, -0.3), lambda s: (s.cloth(robe, fold=0.09, low=dark), s.rows(9, 10, trim)))
    c.flap("back_left", "back", "left", (1.9, 11.4, 2.41), (-2, 0, 0), (4, 10, 1), (0.3, 0.0, -0.3), lambda s: (s.cloth(robe, fold=0.09, low=dark), s.rows(9, 10, trim)))
    side(c, robe, dark, trim, 9)
    return c


def side(c, colour, low, trim, long, depth=4, g=0.45):
    first = c.flap("side_right", "side", "right", (-4.35, 11.4, 0), (-1, 0, -2), (1, long, 4), (-0.3, 0.0, g), lambda s: (s.cloth(colour, fold=0.08, low=low), s.rows(long - 1, long, trim)))
    c.flap("side_left", "side", "left", (4.35, 11.4, 0), (0, 0, -2), (1, long, 4), (-0.3, 0.0, g), None, True, first)


def scout():
    """Made for the basin: a short waxed jacket, a yellow scarf, rolled sleeves, straps and pouches, big rubber boots."""
    c = Clothes("scout", 22)
    wax, deep, scarf, skin, leather, rubber = "4E8C84", "2C5A56", "E8B64C", "C98F3C", "6E4A30", "D08A2E"

    def jacket(s):
        s.cloth(wax, weave=0.05)
        s.rows(10, 12, deep)
        for y in range(1, 11):
            s.dot("front", 4, y, "D9D2B4" if y % 2 else "A8A387")
        s.box("front", 1, 3, 3, 5, deep)
        s.box("front", 1, 3, 3, 4, "6FB0A6")
        # The strap of the bag, from the right shoulder to the left hip and up the back.
        for y in range(0, 10):
            s.dot("front", min(7, y * 7 // 9), y, leather)
            s.dot("back", max(0, min(7, y * 7 // 9)), y, leather)
        s.box("back", 2, 5, 6, 6, "6FB0A6")
    c.add("body", (-4, 0, -2), (8, 12, 4), (0.5, 0.35, 0.5), jacket)

    c.add("body", (-4, -1, -2), (8, 3, 4), (0.85, 0.3, 0.95), lambda s: (s.cloth(scarf, weave=0.07, fold=0.06), s.rows(1, 2, skin), s.hole("top").hole("bottom")))
    c.flap("scarf", "hang", "left", (2.0, 1.2, -3.2), (-1, 0, 0), (3, 7, 1), (-0.15, 0.0, -0.3), lambda s: (s.cloth(scarf, weave=0.05, fold=0.05), s.rows(4, 5, skin), s.rows(6, 7, "FFF0C0")))

    # Belt, pouches, a bed roll.
    c.add("body", (-4, 9, -2), (8, 2, 4), 0.78, lambda s: (s.cloth(leather), s.box("front", 3, 0, 5, 2, "D9C07A"), s.dot("front", 3, 1, "8E7A44"), s.hole("top").hole("bottom")))
    pouch = lambda s: (s.cloth("8A6242"), s.rows(0, 1, "A77A54"), s.dot("front", s.w // 2, 1, "E2C88E"))
    c.add("body", (-5, 9, -4), (3, 3, 2), (-0.1, 0.0, -0.15), pouch)
    c.add("body", (2, 9, -4), (2, 3, 2), (0.1, 0.0, -0.15), pouch)
    c.add("body", (4, 8, -2), (2, 5, 4), (-0.1, 0.0, 0.2), lambda s: (s.cloth("7A5638"), s.rows(0, 2, "96704C"), s.dot("left", 1, 2, "E2C88E"), s.dot("left", 2, 2, "E2C88E")))
    c.add("body", (-5, 7, 2), (10, 3, 3), (0.0, 0.1, 0.0), lambda s: (
        s.cloth("B9AE8C", weave=0.05), [s.box(f, x, 0, x + 1, 3, leather) for f in ("top", "bottom", "front", "back") for x in (2, 7)],
        [s.box(f, 1, 1, 2, 2, "7D7358") for f in ("left", "right")]))

    # Rolled up over the elbow; the forearm is one's own, then a work glove.
    c.arm(-2, 5, (0.45, 0.3, 0.45), lambda s: (s.cloth(wax), s.box("right", 1, 1, 3, 3, scarf), s.hole("bottom")))
    c.arm(2, 2, (0.75, 0.15, 0.75), lambda s: (s.cloth("D9D2B4", weave=0.04), s.rows(1, 2, "B5AE90")))
    c.arm(6, 4, (0.34, 0.2, 0.34), lambda s: (s.cloth(leather), s.rows(0, 1, "96704C"), s.rows(3, 4, "553722")))

    def trousers(s):
        s.cloth("54605C", weave=0.05, fold=0.05)
        s.box("front", 0, 4, 4, 7, "6E7A72")
        s.box("front", 1, 5, 3, 6, "808C82")
    c.leg(0, 8, 0.36, trousers)
    c.add("right_leg", (-3, 2, -1), (1, 3, 3), (0.1, 0.0, 0.0), lambda s: (s.cloth("465250"), s.rows(0, 1, "6E7A72")))
    c.add("left_leg", (2, 2, -1), (1, 3, 3), (0.1, 0.0, 0.0), lambda s: (s.cloth("465250"), s.rows(0, 1, "6E7A72")))
    boots(c, rubber, "3A3A36", 6, 0.62)
    c.leg(5, 2, (0.95, 0.1, 0.95), lambda s: (s.cloth("F0B450", weave=0.04), s.rows(1, 2, "B5761F"), s.cloth("3A3A36", "top")))
    return c


def sentinel():
    """For long cold watches: a heavy dark-blue coat, closed with two rows of brass buttons, a collar up to the ears, a lamp at the belt."""
    c = Clothes("sentinel", 33)
    coat, deep, brass, light, black = "35496A", "243349", "D9B15A", "4A6288", "23262E"

    def front(s):
        s.cloth(coat, weave=0.04, fold=0.04)
        for y in range(0, 12):
            s.dot("front", 6, y, deep)
        for y in (1, 4, 7):
            for x in (2, 5):
                s.dot("front", x, y, brass)
        s.box("front", 3, 0, 5, 1, "E4D8B4")
        s.dot("front", 2, 0, light).dot("front", 5, 0, light)
        for y in range(4, 12):
            s.dot("back", 4, y, deep)
    c.add("body", (-4, 0, -2), (8, 12, 4), (0.6, 0.3, 0.62), front)

    # The collar stands up; open in front.
    def collar(s):
        s.cloth(coat, weave=0.04)
        s.rows(0, 1, brass)
        s.hole("top").hole("bottom")
        s.hole("front", 2, 0, 6, 4)
        s.rows(3, 4, deep)
        s.hole("front", 3, 0, 5, 4)
    c.add("body", (-4, -3, -3), (8, 4, 7), (1.05, 0.0, 0.85), collar)

    # A short cape over shoulders and back, epaulettes.
    def cape(s):
        s.cloth(light, weave=0.04, fold=0.05, low=coat)
        s.rows(4, 5, brass)
        s.hole("bottom")
        s.hole("front", 1, 0, 7, 5)
    c.add("body", (-4, 0, -2), (8, 5, 4), (0.95, 0.45, 1.05), cape)
    c.arm(-2, 5, (0.88, 0.55, 0.88), lambda s: (s.cloth(light, fold=0.04, low=coat), s.rows(4, 5, brass), s.cloth(brass, "top", edge=0.15), s.hole("bottom")))

    def sleeve(s):
        s.cloth(coat, fold=0.05)
    c.arm(-2, 10, 0.5, sleeve)
    c.arm(4, 4, (0.85, 0.0, 0.85), lambda s: (s.cloth(light), s.rows(0, 1, brass), s.dot("right", 2, 2, brass), s.cloth(deep, ("top", "bottom"))))
    c.arm(7, 3, (0.3, 0.22, 0.3), lambda s: s.cloth(black, weave=0.08))

    c.add("body", (-4, 8, -2), (8, 2, 4), (0.76, 0.05, 0.76), lambda s: (s.cloth("3A2A20"), s.box("front", 3, 0, 5, 2, brass), s.hole("top").hole("bottom")))
    c.add("body", (-4, 9, -5), (2, 1, 2), (-0.2, 0.0, -0.2), lambda s: s.cloth(brass))
    c.add("body", (-4, 10, -5), (2, 3, 2), (0.05, 0.0, 0.05), lambda s: (s.cloth("FFE3A0", weave=0.04), s.rows(0, 1, brass), s.rows(2, 3, "A8843E"), s.cloth(brass, ("top", "bottom"))))

    c.leg(0, 11, 0.22, lambda s: s.cloth("2A2F3C"))
    boots(c, black, "14161B", 7, 0.4, "3A3F4C")

    long = 11
    def panel(s):
        s.cloth(coat, fold=0.07, low=deep)
        s.rows(long - 2, long - 1, brass)
    c.flap("front_right", "front", "right", (-1.9, 11.3, -2.45), (-2, 0, -1), (4, long, 1), (0.32, 0.0, -0.28), lambda s: (panel(s), s.dot("front", 2, 1, brass).dot("front", 2, 4, brass), s.box("front", 3, 0, 4, long, deep)))
    c.flap("front_left", "front", "left", (1.9, 11.3, -2.51), (-2, 0, -1), (4, long, 1), (0.32, 0.0, -0.28), lambda s: (panel(s), s.dot("front", 1, 1, brass).dot("front", 1, 4, brass)))
    c.flap("back_right", "back", "right", (-1.9, 11.3, 2.45), (-2, 0, 0), (4, long, 1), (0.32, 0.0, -0.28), lambda s: (panel(s), s.box("back", 0, 0, 1, long, deep)))
    c.flap("back_left", "back", "left", (1.9, 11.3, 2.51), (-2, 0, 0), (4, long, 1), (0.32, 0.0, -0.28), panel)
    side(c, coat, deep, deep, long, g=0.55)
    return c


def twilight():
    """The evening sky: a fitted robe from violet to orange, cut aslant, half a cape from the left shoulder, a gold clasp, small stars."""
    c = Clothes("twilight", 44)
    night, violet, plum, rose, orange, gold = "3A2A66", "5E3E8C", "8A4A84", "C8648A", "F0A05A", "F2CF7A"

    def stars(s, n, faces=FACES, low=99):
        for _ in range(n):
            face = faces[s.rng.integers(len(faces))]
            h, w = s.f[face].shape[:2]
            s.dot(face, int(s.rng.integers(w)), int(s.rng.integers(min(low, h))), "D8BEE6")

    def robe(s):
        s.cloth(night, weave=0.04, low=plum)
        stars(s, 5, ("back", "right", "left"), low=7)
        # Closed aslant, a gold edge from the left shoulder to the right hip.
        for y in range(0, 9):
            x = 6 - y * 5 // 8
            s.dot("front", x, y, gold)
            for k in range(0, x):
                s.f["front"][y, k, :3] *= 1.12
        s.rows(0, 1, gold)
    c.add("body", (-4, 0, -2), (8, 12, 4), (0.4, 0.28, 0.4), robe)
    c.add("body", (-4, 8, -2), (8, 3, 4), (0.62, 0.0, 0.62), lambda s: (s.cloth(orange, weave=0.05), s.rows(0, 1, gold), s.rows(2, 3, "C8643C"), s.box("front", 1, 0, 3, 3, gold), s.hole("top").hole("bottom")))

    # Narrow sleeves that open from the elbow down into the colours of the sunset.
    c.arm(-2, 9, 0.34, lambda s: (s.cloth(night, low=violet), stars(s, 4)))
    c.arm(3, 2, (0.5, 0.0, 0.5), lambda s: s.cloth(gold, weave=0.05))
    c.arm(4, 5, (0.8, 0.0, 0.8), lambda s: (s.cloth(plum, low=orange, fold=0.06), s.rows(4, 5, gold), s.cloth("5A2A4A", "bottom"), s.hole("top")))

    # The half cape.
    c.arm(-2, 5, (0.9, 0.5, 0.9), lambda s: (s.cloth(violet, low=plum, fold=0.05), s.rows(4, 5, gold), stars(s, 3), s.hole("bottom")), "left")
    c.add("body", (0, 0, -2), (4, 4, 4), (0.75, 0.42, 0.85), lambda s: (s.cloth(violet, low=plum, fold=0.05), s.hole("bottom").hole("right"), s.box("front", 0, 0, 1, 2, gold), s.dot("front", 0, 1, "FFF6D8"), stars(s, 2)))
    def cape(s):
        s.cloth(violet, fold=0.08, low=orange)
        a = s.f["back"]
        for face in ("front", "back"):
            b = s.f[face]
            for y in range(b.shape[0]):
                k = y / (b.shape[0] - 1)
                c0 = mix(violet, rose, min(1, k * 1.5)) if k < 0.66 else mix(rose, orange, (k - 0.66) * 3)
                shade = b[y, :, :3].mean(axis=1, keepdims=True) / max(1.0, b[y, :, :3].mean())
                b[y, :, :3] = c0 * shade * (1.0 if face == "back" else 0.7)
        stars(s, 8, ("back",), 8)
        s.rows(17, 18, gold)
    c.flap("cape", "cape", "left", (1.2, 0.2, 3.0), (-4, 0, 0), (8, 18, 1), (-0.1, 0.0, -0.28), cape)

    c.leg(0, 11, 0.2, lambda s: s.cloth("2E2450"))
    boots(c, "4A2F66", "2A1B3E", 5, 0.38, gold)

    def panel(long):
        def paint(s):
            s.cloth(plum, fold=0.08, low=orange)
            s.rows(long - 1, long, gold)
        return paint
    # Long on the left, short on the right.
    c.flap("front_right", "front", "right", (-1.9, 11.4, -2.35), (-2, 0, -1), (4, 6, 1), (0.28, 0.0, -0.3), panel(6))
    c.flap("front_left", "front", "left", (1.9, 11.4, -2.41), (-2, 0, -1), (4, 11, 1), (0.28, 0.0, -0.3), panel(11))
    c.flap("back_right", "back", "right", (-1.9, 11.4, 2.35), (-2, 0, 0), (4, 8, 1), (0.28, 0.0, -0.3), panel(8))
    c.flap("back_left", "back", "left", (1.9, 11.4, 2.41), (-2, 0, 0), (4, 11, 1), (0.28, 0.0, -0.3), panel(11))
    c.flap("side_right", "side", "right", (-4.25, 11.4, 0), (-1, 0, -2), (1, 7, 4), (-0.3, 0.0, 0.4), panel(7))
    c.flap("side_left", "side", "left", (4.25, 11.4, 0), (0, 0, -2), (1, 11, 4), (-0.3, 0.0, 0.4), panel(11))
    return c


def shadow():
    """All in black: a deep hood, layered pointed shoulders, wrapped arms, a long strip of cloth before and behind, a red sash."""
    c = Clothes("shadow", 55)
    black, soft, grey, red, blood = "24262D", "31343D", "4A4E5A", "B23A30", "7A211E"

    # The hood, open at the face.
    def hood(s):
        s.cloth(black, weave=0.07)
        s.cloth(soft, "top", weave=0.06)
        s.hole("front", 1, 2, 7, 8)
        s.box("front", 0, 1, 8, 2, grey)
        for y in range(2, 8):
            s.dot("front", 0, y, grey).dot("front", 7, y, grey)
        s.hole("front", 2, 1, 6, 2)
        for x in range(2, 6):
            s.dot("front", x, 0, grey)
        s.hole("bottom")
    c.add("head", (-4, -8, -4), (8, 8, 8), (0.95, 0.9, 0.95), hood)
    c.add("head", (-3, -7, 4), (6, 7, 1), (0.4, 0.2, 0.55), lambda s: s.cloth(black, weave=0.07, fold=0.06))

    c.add("body", (-4, 0, -2), (8, 12, 4), 0.34, lambda s: (s.cloth(soft, weave=0.05), [s.around(x, y, black) for y in range(0, 12, 2) for x in range(0, 24)]))
    c.add("body", (-4, -1, -2), (8, 3, 4), (1.0, 0.2, 1.1), lambda s: (s.cloth(black, weave=0.07, fold=0.05), s.rows(2, 3, grey), s.hole("top").hole("bottom")))

    # Pointed shoulders in two layers.
    c.arm(-2, 3, (0.95, 0.5, 0.95), lambda s: (s.cloth(black, weave=0.06), s.rows(2, 3, red), s.cloth(soft, "top"), s.hole("bottom")))
    c.arm(0, 3, (0.66, 0.0, 0.66), lambda s: (s.cloth(soft, weave=0.05), s.rows(2, 3, grey), s.hole("bottom")))
    c.arm(-2, 12, 0.3, lambda s: (s.cloth(black, weave=0.06), s.rows(10, 12, "17181C")))

    def wraps(s):
        s.cloth(soft)
        for y in range(0, 5):
            for x in range(16):
                if (x + y * 3) % 7 == 0:
                    s.around(x, y, black)
        s.rows(0, 1, red)
    c.arm(4, 5, (0.46, 0.0, 0.46), wraps)

    # Sash, and the strip before and behind.
    c.add("body", (-4, 8, -2), (8, 2, 4), (0.72, 0.1, 0.72), lambda s: (s.cloth(red, weave=0.07), s.rows(1, 2, blood), s.hole("top").hole("bottom")))

    def strip(s):
        s.cloth(black, weave=0.06, fold=0.05)
        for face in ("front", "back"):
            for y in range(s.h):
                s.dot(face, 0, y, blood).dot(face, s.w - 1, y, blood)
    c.add("body", (-2, 1, -4), (4, 7, 1), (0.0, 0.0, -0.2), strip)
    c.add("body", (-2, 1, 3), (4, 7, 1), (0.0, 0.0, -0.2), strip)

    def tail(s):
        strip(s)
        s.rows(8, 9, red)
        for face in ("front", "back"):
            s.hole(face, 0, 10, 1, 11).hole(face, 3, 10, 4, 11)
    c.flap("front", "tabard_front", "left", (0, 10.0, -2.95), (-2, 0, -1), (4, 11, 1), (0.1, 0.0, -0.3), tail)
    c.flap("back", "tabard_back", "left", (0, 10.0, 2.95), (-2, 0, 0), (4, 11, 1), (0.1, 0.0, -0.3), tail)
    c.flap("sash", "hang", "right", (-4.0, 9.4, -2.6), (-1, 0, 0), (2, 7, 1), (0.1, 0.0, -0.3), lambda s: (s.cloth(red, fold=0.06, low=blood), s.hole("front", 0, 6, 1, 7), s.hole("back", 1, 6, 2, 7)))

    c.leg(0, 7, 0.5, lambda s: (s.cloth(black, weave=0.06, fold=0.06), s.rows(6, 7, "17181C")))
    c.leg(6, 5, 0.32, lambda s: (s.cloth(grey), [s.rows(y, y + 1, soft) for y in (1, 3)]))
    boots(c, "1B1C21", "101114", 3, 0.45)
    return c


ALL = (wanderer, scout, sentinel, twilight, shadow)


def everything():
    """All of them, painted and packed, and the tiles for the stands."""
    done, tiles = [], []

    for make in ALL:
        c = make()
        c.pack()
        tiles += c.cells(len(tiles))
        done.append(c)

    return done, tiles


# --- A look at them without the game ----------------------------------------------------------------------------------------------


def turn(x=0.0, y=0.0, z=0.0):
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return rz @ ry @ rx


POSES = {
    "stand": {},
    "walk": {"right_leg": ((-1.9, 12, 0), (0.75, 0, 0)), "left_leg": ((1.9, 12, 0), (-0.75, 0, 0)), "right_arm": ((-5, 2, 0), (-0.7, 0, 0)), "left_arm": ((5, 2, 0), (0.7, 0, 0)), "lean": 45.0},
    "sit": {"right_leg": ((-1.9, 12, 0), (-1.414, 0.314, 0.08)), "left_leg": ((1.9, 12, 0), (-1.414, -0.314, -0.08)), "right_arm": ((-5, 2, 0), (-0.63, 0, 0)), "left_arm": ((5, 2, 0), (-0.63, 0, 0)), "sits": True},
    "sneak": {"body": ((0, 3.2, 0), (0.5, 0, 0)), "head": ((0, 4.2, 0), (0, 0, 0)), "right_leg": ((-1.9, 12.2, 4), (0.3, 0, 0)), "left_leg": ((1.9, 12.2, 4), (-0.3, 0, 0)), "right_arm": ((-5, 5.2, 0), (0.4, 0, 0)), "left_arm": ((5, 5.2, 0), (0.4, 0, 0))},
}
REST = {"head": ((0, 0, 0), (0, 0, 0)), "body": ((0, 0, 0), (0, 0, 0)), "right_arm": ((-5, 2, 0), (0, 0, 0.06)), "left_arm": ((5, 2, 0), (0, 0, -0.06)), "right_leg": ((-1.9, 12, 0), (0, 0, 0)), "left_leg": ((1.9, 12, 0), (0, 0, 0))}


def quads(o, s, g, uv, mirror, size):
    x0, y0, z0 = (o[i] - g[i] for i in range(3))
    x1, y1, z1 = (o[i] + s[i] + g[i] for i in range(3))
    if mirror:
        x0, x1 = x1, x0
    u, v = uv
    w, h, d = s
    out = []
    # (corner top-left, top-right, bottom-left as the picture shows it, then the piece of the picture)
    out.append(((x0, y0, z0), (x1, y0, z0), (x0, y1, z0), (u + d, v + d, w, h)))
    out.append(((x0, y0, z1), (x0, y0, z0), (x0, y1, z1), (u, v + d, d, h)))
    out.append(((x1, y0, z0), (x1, y0, z1), (x1, y1, z0), (u + d + w, v + d, d, h)))
    out.append(((x1, y0, z1), (x0, y0, z1), (x1, y1, z1), (u + 2 * d + w, v + d, w, h)))
    out.append(((x0, y0, z1), (x1, y0, z1), (x0, y0, z0), (u + d, v, w, d)))
    out.append(((x0, y1, z1), (x1, y1, z1), (x0, y1, z0), (u + d + w, v, w, d)))
    return out


def skin_boxes(slim, second):
    w = 3 if slim else 4
    rx = -2 if slim else -3
    boxes = [("head", (-4, -8, -4), (8, 8, 8), 0, (0, 0)), ("head", (-4, -8, -4), (8, 8, 8), 0.5, (32, 0)), ("body", (-4, 0, -2), (8, 12, 4), 0, (16, 16)),
             ("right_arm", (rx, -2, -2), (w, 12, 4), 0, (40, 16)), ("left_arm", (-1, -2, -2), (w, 12, 4), 0, (32, 48)),
             ("right_leg", (-2, 0, -2), (4, 12, 4), 0, (0, 16)), ("left_leg", (-2, 0, -2), (4, 12, 4), 0, (16, 48))]
    if second:
        boxes += [("body", (-4, 0, -2), (8, 12, 4), 0.25, (16, 32)), ("right_arm", (rx, -2, -2), (w, 12, 4), 0.25, (40, 32)), ("left_arm", (-1, -2, -2), (w, 12, 4), 0.25, (48, 48)),
                  ("right_leg", (-2, 0, -2), (4, 12, 4), 0.25, (0, 32)), ("left_leg", (-2, 0, -2), (4, 12, 4), 0.25, (0, 48))]
    return boxes


def bones(pose, flaps):
    p = dict(REST)
    p.update({k: v for k, v in pose.items() if k in REST})
    at = {k: (np.array(o, dtype=float), turn(*r)) for k, (o, r) in p.items()}
    lean = pose.get("lean", 0.0)

    for name, f in flaps.items():
        pivot = np.array(f["pivot"], dtype=float)
        kind, legs = f["kind"], {s: p[s + "_leg"] for s in ("right", "left")}
        body_o, body_r = at["body"]

        if kind in ("hang", "cape"):
            tilt = p["body"][1][0]
            a = -tilt if kind == "hang" else (math.radians(6 + lean / 2) - tilt * 0.4)
            at[name] = (body_o + body_r @ pivot, body_r @ turn(a))
            continue

        side_ = f["side"]
        if kind == "tabard_front":
            side_ = min(legs, key=lambda s: legs[s][1][0])
        elif kind == "tabard_back":
            side_ = max(legs, key=lambda s: legs[s][1][0])
        (o, r) = legs[side_]
        o = np.array(o, dtype=float)
        rest = np.array(REST[side_ + "_leg"][0], dtype=float)
        x = r[0]
        front = kind in ("front", "tabard_front")

        if pose.get("sits"):
            a = x
        elif front:
            a = min(x, 0.0) - 0.03
        elif kind == "side":
            a = x * 0.6
        else:
            a = max(x, 0.0) + 0.03 + math.radians(lean) * 0.35
        rot = turn(a, r[1], r[2])
        if kind.startswith("tabard"):
            rest = np.array([0.0, rest[1], rest[2]])
            o = np.array([0.0, o[1], o[2]])
            rot = turn(a)
        at[name] = (o + rot @ (pivot - rest), rot)
    return at


def render(c, skin, slim, pose, yaw, px=11, size=(300, 420)):
    """One figure, seen from a little above."""
    w, h = size
    img = np.full((h, w, 3), (52, 60, 64), dtype=np.float32)
    depth = np.full((h, w), 1e9)
    at = bones(pose, c.flaps if c else {})
    view = turn(math.radians(-12), 0, 0) @ turn(0, math.radians(yaw), 0)
    layers = []

    for bone, o, s, g, uv in skin_boxes(slim, c is None):
        layers.append((skin, bone, quads(o, s, (g, g, g), uv, False, 64)))

    if c:
        for p in c.pieces:
            if p["arms"] in (None, "slim" if slim else "wide"):
                layers.append((np.clip(c.sheet, 0, 255), p["bone"], quads(p["o"], p["s"], p["g"], p["uv"], p["mirror"], SHEET)))

    for tex, bone, qs in layers:
        o, r = at[bone]

        for a, b, d, (u, v, tw, th) in qs:
            pa, pb, pd = ((view @ (o + r @ np.array(q, dtype=float) - np.array([0, 8, 0]))) for q in (a, b, d))
            e1, e2 = pb - pa, pd - pa
            n = np.cross(e1, e2)
            l = np.linalg.norm(n)
            if l < 1e-6:
                continue
            n /= l
            if n[2] > 0:
                n = -n
            light = 0.62 + 0.38 * max(0.0, float(n @ np.array([-0.45, -0.72, -0.53])))
            sx = lambda q: (w / 2 + q[0] * px, h / 2 + q[1] * px)
            (ax, ay), (bx, by), (dx, dy) = sx(pa), sx(pb), sx(pd)
            m = np.array([[bx - ax, dx - ax], [by - ay, dy - ay]])
            det = np.linalg.det(m)
            if abs(det) < 1e-3:
                continue
            inv = np.linalg.inv(m)
            xs = (ax, bx, dx, bx + dx - ax)
            ys = (ay, by, dy, by + dy - ay)
            x0, x1 = max(0, int(min(xs))), min(w - 1, int(max(xs)) + 1)
            y0, y1 = max(0, int(min(ys))), min(h - 1, int(max(ys)) + 1)
            if x0 > x1 or y0 > y1:
                continue
            gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
            fu = inv[0, 0] * (gx - ax) + inv[0, 1] * (gy - ay)
            fv = inv[1, 0] * (gx - ax) + inv[1, 1] * (gy - ay)
            ok = (fu >= 0) & (fu < 1) & (fv >= 0) & (fv < 1)
            tx = np.clip((u + fu * tw).astype(int), 0, tex.shape[1] - 1)
            ty = np.clip((v + fv * th).astype(int), 0, tex.shape[0] - 1)
            t = tex[ty, tx]
            z = pa[2] + fu * e1[2] + fv * e2[2]
            sub = depth[y0:y1 + 1, x0:x1 + 1]
            ok &= (t[..., 3] > 25) & (z < sub)
            sub[ok] = z[ok]
            img[y0:y1 + 1, x0:x1 + 1][ok] = t[..., :3][ok] * light
    return img


def look(out, skin_file, slim, names):
    skin = np.array(Image.open(skin_file).convert("RGBA"), dtype=np.float32)
    rows = []

    for make in ALL:
        if names and make.__name__ not in names:
            continue
        c = make()
        c.pack()
        row = [render(c, skin, slim, POSES["stand"], y) for y in (28, -150)]
        row += [render(c, skin, slim, POSES["walk"], y) for y in (55, -130)]
        row += [render(c, skin, slim, POSES["sit"], 50), render(c, skin, slim, POSES["sneak"], 60)]
        rows.append(np.concatenate(row, axis=1))
    Image.fromarray(np.clip(np.concatenate(rows), 0, 255).astype(np.uint8)).save(out)


def check(c):
    """Faces of two boxes that lie in one plane and cover each other would flicker."""
    found = []

    for arms in ("wide", "slim"):
        at = bones({}, c.flaps)
        faces = []

        for n, p in enumerate(c.pieces):
            if p["arms"] in (None, arms):
                o, r = at[p["bone"]]
                flat = p["bone"].endswith("_arm")
                lo = np.array(p["o"], dtype=float) - p["g"] + o
                hi = np.array(p["o"], dtype=float) + p["s"] + p["g"] + o
                for axis in range(3):
                    for end, v in (("low", lo[axis]), ("high", hi[axis])):
                        others = [i for i in range(3) if i != axis]
                        faces.append((n, axis, end, v, lo[others], hi[others], p, flat))

        for i, a in enumerate(faces):
            for b in faces[i + 1:]:
                if a[1] == 1 and ("leg" in a[6]["bone"] or a[6]["bone"] in c.flaps):
                    continue  # (Tops and soles: under the hem, or on the ground.)
                if a[0] != b[0] and a[1] == b[1] and a[2] == b[2] and abs(a[3] - b[3]) < 0.035 and a[7] == b[7]:
                    if (np.minimum(a[5], b[5]) - np.maximum(a[4], b[4]) > 0.06).all():
                        found.append(f"{c.name} {arms}: {a[6]['bone']} {a[6]['o']} and {b[6]['bone']} {b[6]['o']} share the plane {'xyz'[a[1]]}={a[3]:.2f}")

    return found


def main():
    if len(sys.argv) > 3 and sys.argv[1] == "--look":
        rest = sys.argv[4:]
        look(sys.argv[2], sys.argv[3], "slim" in rest, [r for r in rest if r != "slim"])
        return

    done, tiles = everything()
    print(len(tiles), "tiles for the stands")

    for c in done:
        c.write()
        print(c.name, len(c.pieces), "boxes")

        for line in check(c):
            print("  ", line)


if __name__ == "__main__":
    main()
