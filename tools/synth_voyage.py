#!/usr/bin/env python3
"""Phase 34: writes the music of the second chapter (all of it synthesised here, no samples).

    python3 tools/synth_voyage.py [name...] [--jobs 3] [--look folder] [--out folder] [--list]

Names are exact (``keelhaven``) or with ``*`` (``jorin_*``); none: all pieces. ``--look`` also
draws a spectrogram of each. The instruments, the mixer and the pieces are in ``tools/voyage_audio``.
"""

import fnmatch
import os
import sys
import time

os.environ.setdefault("OPENBLAS_NUM_THREADS", "1")
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import numpy as np  # noqa: E402

from voyage_audio import look  # noqa: E402
from voyage_audio.core import db, limit, read_ogg, true_peaks, write_loop, write_ogg  # noqa: E402
from voyage_audio.themes import PIECES  # noqa: E402

for module in ("harbour", "basin", "empire", "fights", "heart", "shadow"):
    if os.path.exists(os.path.join(os.path.dirname(os.path.abspath(__file__)), "voyage_audio", module + ".py")):
        __import__("voyage_audio." + module)

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/client/resources/assets/sabercraft/sounds/music/voyage")


def render(name, out, pictures):
    begin = time.time()
    made = PIECES[name][0]()
    log = []
    sound = made.finish(log)
    path = os.path.join(out, name + ".ogg")

    for _ in range(3):
        # The encoder rounds waves differently and may overshoot: a little lower then.
        (write_loop if made.loop else write_ogg)(path, sound, made.quality)
        back = read_ogg(path)
        over = 20 * np.log10(true_peaks(back).max()) + 1.6

        if over <= 0:
            break

        sound = limit(sound, np.abs(sound).max() * db(-over - 0.15))

    text = look.report(name, back, made.loop) + f"  | {os.path.getsize(path) / 1024:.0f} KiB, {time.time() - begin:.0f} s"

    if pictures:
        os.makedirs(pictures, exist_ok=True)
        look.spectrogram(sound, os.path.join(pictures, name + ".png"))
        text += "\n" + "\n".join(log)

    return text


def main():
    args = sys.argv[1:]
    options = {"--jobs": "1", "--look": "", "--out": OUT}

    for option in list(options):
        if option in args:
            i = args.index(option)
            options[option] = args[i + 1]
            del args[i:i + 2]

    if "--list" in args:
        for name, (_, key, use) in PIECES.items():
            print(f"{name:18s} {key:20s} {use}")

        return

    names = [n for n in PIECES if not args or any(fnmatch.fnmatch(n, a) for a in args)]

    if not names:
        sys.exit("No such piece. Known: " + " ".join(PIECES))

    if options["--jobs"] == "1" or len(names) == 1:
        for name in names:
            print(render(name, options["--out"], options["--look"]), flush=True)
    else:
        from concurrent.futures import ProcessPoolExecutor, as_completed

        with ProcessPoolExecutor(int(options["--jobs"])) as pool:
            for job in as_completed([pool.submit(render, n, options["--out"], options["--look"]) for n in names]):
                print(job.result(), flush=True)


if __name__ == "__main__":
    main()
