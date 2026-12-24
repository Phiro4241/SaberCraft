#!/usr/bin/env python3
"""Phase 34: the noise picture behind the planet's air (fog sea, clouds, dust): 256 x 256, tiles without
a seam. Red: soft billows; green: thin wisps (warped ridges); blue: a different random value in each pixel.
Made from nothing but the numbers below: python3 tools/gen_osmara_air.py
"""
import os

import numpy as np
from PIL import Image

N = 256
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/client/resources/assets/sabercraft/textures/planet/air_noise.png")


def lattice(seed, cells, x, y):
    """Smooth value noise with `cells` cells over the picture, wrapping round."""
    g = np.random.default_rng(seed).random((cells, cells))
    fx = x * cells
    fy = y * cells
    ix = np.floor(fx).astype(int)
    iy = np.floor(fy).astype(int)
    tx = fx - ix
    ty = fy - iy
    tx = tx * tx * tx * (tx * (tx * 6 - 15) + 10)
    ty = ty * ty * ty * (ty * (ty * 6 - 15) + 10)
    a = g[iy % cells, ix % cells]
    b = g[iy % cells, (ix + 1) % cells]
    c = g[(iy + 1) % cells, ix % cells]
    d = g[(iy + 1) % cells, (ix + 1) % cells]
    return (a + (b - a) * tx) * (1 - ty) + (c + (d - c) * tx) * ty


def fbm(seed, cells, octaves, x, y, gain=0.5):
    total = np.zeros_like(x)
    weight = 0.0
    amp = 1.0
    for o in range(octaves):
        total += lattice(seed + o * 17, cells << o, x, y) * amp
        weight += amp
        amp *= gain
    return total / weight


def spread(a, low=0.4, high=99.6):
    """To the full range, evenly enough that a threshold means about the same share everywhere."""
    lo, hi = np.percentile(a, [low, high])
    return np.clip((a - lo) / (hi - lo), 0, 1)


def main():
    v, u = np.mgrid[0:N, 0:N] / N
    warp_x = fbm(11, 4, 3, u, v) - 0.5
    warp_y = fbm(23, 4, 3, u, v) - 0.5
    billow = fbm(41, 4, 6, u + warp_x * 0.10, v + warp_y * 0.10, 0.52)
    ridge = 1 - np.abs(fbm(67, 5, 5, u + warp_x * 0.28, v + warp_y * 0.28, 0.55) * 2 - 1) * 2.2
    out = np.zeros((N, N, 3))
    out[..., 0] = spread(billow)
    out[..., 1] = spread(ridge) ** 1.3
    out[..., 2] = np.random.default_rng(5).random((N, N))
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    Image.fromarray((out * 255 + 0.5).astype(np.uint8), "RGB").save(OUT, optimize=True)
    print(OUT, os.path.getsize(OUT), "bytes")


if __name__ == "__main__":
    main()
