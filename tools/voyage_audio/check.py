"""Phase 34: checks the finished files of the chapter as they lie in the repository (measured by ffmpeg, not by our own code):

    python3 tools/voyage_audio/check.py [name...]

Every event of sounds.json has its file and every file its event; loudness (ebur128), true peak, the seam of the loops, the size.
"""

import json
import os
import re
import subprocess
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

import numpy as np  # noqa: E402

import synth_voyage  # noqa: E402
import synth_voyage_sfx  # noqa: E402
from voyage_audio.core import read_ogg  # noqa: E402

ASSETS = os.path.dirname(synth_voyage_sfx.SOUNDS)


def measure(path):
    text = subprocess.run(["ffmpeg", "-hide_banner", "-nostats", "-i", path, "-af", "ebur128=peak=true", "-f", "null", "-"], capture_output=True, text=True).stderr
    text = text[text.rindex("Summary:"):]
    return float(re.search(r"I:\s+(-?[\d.]+|-inf) LUFS", text)[1]), float(re.search(r"LRA:\s+(-?[\d.]+)", text)[1]), float(re.search(r"Peak:\s+(-?[\d.]+|-inf) dBFS", text)[1])


def main():
    with open(os.path.join(ASSETS, "sounds.json"), encoding="utf-8") as f:
        events = json.load(f)

    named = {s["name"].split(":")[1] for k, e in events.items() if k.startswith(("voyage.", "music.voyage_")) for s in e["sounds"]}
    there = {os.path.relpath(os.path.join(d, f), synth_voyage_sfx.SOUNDS)[:-4] for sub in ("voyage", "music/voyage") for d, _, fs in os.walk(os.path.join(synth_voyage_sfx.SOUNDS, sub)) for f in fs}
    print("without a file:", sorted(named - there), " without an event:", sorted(there - named))
    print("size:", round(sum(os.path.getsize(os.path.join(synth_voyage_sfx.SOUNDS, n + ".ogg")) for n in there) / 2 ** 20, 1), "MiB in", len(there), "files")
    loops = {"voyage/" + n for n, it in synth_voyage_sfx.ALL.items() if it["loop"]}

    for name in sorted(there):
        if sys.argv[1:] and not any(a in name for a in sys.argv[1:]):
            continue

        path = os.path.join(synth_voyage_sfx.SOUNDS, name + ".ogg")
        x = read_ogg(path)
        text = "%-34s %7.2f s %d ch" % (name, x.shape[1] / 44100, x.shape[0])

        if x.shape[1] > 0.4 * 44100:
            text += "  %6.1f LUFS  range %4.1f LU  true peak %5.1f dB" % measure(path)

        if name in loops or name.startswith("music/"):
            # How the step over the seam compares with the steps that are usual in that second.
            near = np.abs(np.diff(np.concatenate([x[:, -22050:], x[:, :22050]], axis=1), axis=1))
            text += "  seam %.1f x the usual step" % (near[:, 22049].max() / (np.sqrt(np.mean(near ** 2)) + 1e-9))

        print(text, flush=True)


if __name__ == "__main__":
    main()
