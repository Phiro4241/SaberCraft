"""Phase 34: the clothes of tools/paint_clothes.py as tiles, for the dressed stands on the market (where which box lies says the JSON)."""
import importlib.util
import os

from gen_interior_textures import *

_spec = importlib.util.spec_from_file_location("paint_clothes", os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "paint_clothes.py"))
_clothes = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(_clothes)

for _n, _tile in enumerate(_clothes.everything()[1]):
    tile("clothes_%d" % _n, "clothes on the stands of the market, sheet %d" % _n)(lambda picture=_tile: picture / 255.0)
