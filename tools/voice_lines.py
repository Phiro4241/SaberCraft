"""The spoken lines of the second chapter: cuts the takes into lines, gives each the sound of its place, and writes the list the game reads.

    python3 tools/voice_lines.py TAKES [--only KEY,KEY]

TAKES is a folder outside of the repository:
    raw/<take>.mp3   one recording of one voice in one language; its name begins with the language (de_... or en_...)
    cuts.txt         "take key begin end": which stretch of it is which line (seconds)
    voices.txt       "take name id": which voice spoke it
    paid.txt         the takes that were made on a paid plan, one name a line (the others: on the free one)
    lines.txt        every line of the films, written by PlanetPreview --lines (for the list of what is still missing)

Written into the repository:
    src/client/resources/assets/sabercraft/sounds/voice/<de|en>/<key>.ogg   the lines, mono
    src/client/resources/assets/sabercraft/sounds.json                      their entries (voice.<de|en>.<key>)
    src/main/resources/assets/sabercraft/voices.txt                         key, length in ticks (de, en), mark of the words, how loud it is from tick pair to tick pair
    docs/development/voices.md                                              which lines are spoken, by whom, and which are not

Needs numpy, scipy, soundfile (ogg vorbis) and ffmpeg. Nothing is asked for on the net; no access data is needed.
"""
import glob
import json
import os
import re
import subprocess
import sys

import numpy as np
import soundfile
from scipy import signal

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CLIENT = ROOT + '/src/client/resources/assets/sabercraft'
MAIN = ROOT + '/src/main/resources/assets/sabercraft'
RATE = 44100
TICK = 0.05
LOUD = -19.0  # what is spoken aloud (LUFS-like, by the loud parts of a line)

# Where a line is heard: memories lie in a soft room, the great hall answers longer, a radio is narrow.
# (The first that fits counts.)
PLACES = {
    'dream': (r'm1\.dream|m6\.whistle|m6\.night|m8\.memory|m2\.echo|m3\.seats|m4\.boy|m5\.echo|m9\.isa|s2\.echo', dict(wet=0.16, long=1.1, dark=4200, pre=0.018)),
    'hall': (r'm10\.(hush|rise|fall)', dict(wet=0.13, long=2.2, dark=3400, pre=0.03)),
    'shell': (r'm10\.shell\.[2345]$', dict(wet=0.22, long=0.5, dark=5200, pre=0.008, low=260, high=5200)),
    'hall2': (r'm10\.shell', dict(wet=0.13, long=2.2, dark=3400, pre=0.03)),
    # Shells that remember a voice; the loudspeakers of the town and of the station; the ring of stones, and the hall below.
    'found': (r'shell\.\d', dict(wet=0.24, long=0.5, dark=5200, pre=0.008, low=240, high=5400)),
    'speaker': (r'm7\.voice|m9\.voice|m9\.core\.[34]|m9\.flight\.2', dict(wet=0.34, long=1.0, dark=3600, pre=0.045, low=330, high=4300)),
    'ring': (r'm5\.ring', dict(wet=0.06, long=1.2, dark=3000, pre=0.02)),
    'below': (r'm10\.(jorin|awake|edge|lift|hook)', dict(wet=0.08, long=1.9, dark=3200, pre=0.028)),
}
# (Besides whatever the films and conversations themselves have said over a radio.)
RADIO = ('m6.night.3', 'm6.night.5')
# Spoken by a droid.
DROID = (r's3\.next', r's3\.beat\.6')
# Quiet by nature, loud by nature (dB).
SOFT = {'m1.dream.4': -2.5, 'm3.seats.16': -2, 'm5.echo1.1': -2, 'm4.boy.3': -2.5, 'm4.boy.1': -2, 'm10.shell.8': 3.5, 'm6.night.1': 1.5, 'm6.night.4': 1.0, 'm10.hush.4': -1.5}


def words():
    """Every text of the chapter by its key, as the game reads them (Script.java): the single ones, and the lines of the conversations by their number."""
    texts = {}
    for path in sorted(glob.glob(MAIN + '/voyage/*.txt')):
        talk, says = None, 0
        with open(path, encoding='utf-8') as file:
            for line in file:
                line = line.strip()
                found = re.match(r'\$(\S+)\s*=\s*(.*?)\s*\|\s*(.*?)\s*$', line)
                if found:
                    texts[found[1]] = (found[2], found[3])
                elif line.startswith('=='):
                    talk, says = line[2:].strip(), 0
                elif talk and line and line[0] not in '#$*+@':
                    if line.startswith('['):
                        line = line[line.index(']') + 1:].strip()
                    if line.startswith('->') or line.startswith('<<'):
                        continue
                    line = re.sub(r'<<.*?>>', '', line, count=1).strip()
                    if not talk.startswith('~'):
                        line = line[line.index(':') + 1:]
                    german, _, english = line.partition('|')
                    texts['%s.%d' % (talk, says)] = (german.strip(), english.strip())
                    says += 1
    return texts


def over_radio():
    """What is said over a radio, by the films ({@code .radio(...)}) and by the conversations ({@code who^:}); not what comes out of loudspeakers."""
    keys = set(RADIO)
    for path in glob.glob(ROOT + '/src/main/java/com/phiro/sabercraft/voyage/quest/**/*.java', recursive=True):
        with open(path, encoding='utf-8') as file:
            keys.update(re.findall(r'\.radio\(\d+, "[^"]*", "([^"]+)"\)', file.read()))
    for path in glob.glob(MAIN + '/voyage/*.txt'):
        talk, says = None, 0
        with open(path, encoding='utf-8') as file:
            for line in file:
                line = line.strip()
                if line.startswith('=='):
                    talk, says = line[2:].strip(), 0
                elif talk and line and line[0] not in '#$*+@':
                    line = line[line.index(']') + 1:].strip() if line.startswith('[') else line
                    if not line.startswith('->') and not line.startswith('<<'):
                        if re.match(r'[^\s:]+\^:', line):
                            keys.add('%s.%d' % (talk, says))
                        says += 1
    return {key for key in keys if not re.match(PLACES['speaker'][0], key)}


def mark(texts, key):
    total = 0x811C9DC5
    for one in (texts[key][0] + '|' + texts[key][1]).encode('utf-8'):
        total = ((total ^ one) * 0x01000193) & 0xFFFFFFFF
    return '%08x' % total


def load(path):
    raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', path, '-ac', '1', '-ar', str(RATE), '-f', 'f32le', '-'], capture_output=True, check=True).stdout
    return np.frombuffer(raw, np.float32).astype(np.float64)


def energy(y, step=0.005):
    n = int(RATE * step)
    k = np.pad(y, (0, (-len(y)) % n)).reshape(-1, n)
    return np.sqrt(np.mean(k * k, axis=1)) + 1e-7


def cut(y, begin, end, before, after):
    """The line with a little air round it: cut where it is quietest between its neighbours."""
    e = energy(y)
    s = int(RATE * 0.005) / RATE  # what one step really is: whole samples (else the places drift away in a long take)
    # (Over the length of a deep voice's swing: within one of them it is quiet for a moment, too.)
    e = np.sqrt(np.convolve(e * e, np.ones(5) / 5, 'same'))
    quiet = 0.12 * np.sqrt(np.mean(e[int(begin / s):int(end / s) + 1] ** 2))
    # (Where one is in the middle of a sound between the two marks, they stand a little beside the pause: it is looked for beyond them.)
    for more in (0.0, 0.06, 0.12, 0.2, 0.3):
        lo = max(before - min(more, 0.16) if before is not None else 0.0, begin - 0.22 - more)
        a, b = int(lo / s), max(int(lo / s) + 1, int((begin + 0.02) / s))
        a = a + len(e[a:b]) - 1 - int(np.argmin(e[a:b][::-1]))
        if e[a] < quiet:
            break
    for more in (0.0, 0.06, 0.12):
        hi = min(after + more if after is not None else len(y) / RATE, end + 0.45)
        c, d = int((end - 0.06 - more / 2) / s), max(int((end - 0.06) / s) + 1, int(hi / s))
        d = min(d, len(e))
        c = c + int(np.argmin(e[c:d])) if d > c else len(e)
        if c >= len(e) or e[c] < quiet:
            break
    x = y[int(a * s * RATE):int((c + 1) * s * RATE)].copy()
    # Silence at both ends goes (a voice begins with its picture).
    e = energy(x)
    on = np.nonzero(e > max(e.max() * 0.012, 0.0012))[0]
    if len(on):
        x = x[max(0, int((on[0] * s - 0.025) * RATE)):int(min(len(x), (on[-1] * s + 0.07) * RATE))]
    n = int(0.008 * RATE)
    x[:n] *= np.linspace(0, 1, n)
    m = int(0.03 * RATE)
    x[-m:] *= np.linspace(1, 0, m)
    return x


def loudness(x):
    b, a = signal.butter(2, [120 / (RATE / 2), 9000 / (RATE / 2)], 'band')
    e = energy(signal.lfilter(b, a, x), 0.05)
    loud = np.sort(e)[int(len(e) * 0.4):]
    return 20 * np.log10(np.sqrt(np.mean(loud ** 2)))


def room(x, wet, long, dark, pre, low=None, high=None):
    rng = np.random.default_rng(7)
    n = int(long * RATE)
    t = np.arange(n) / RATE
    tail = rng.standard_normal(n) * np.exp(-6.9 * t / long) * np.minimum(1, t / 0.012)
    b, a = signal.butter(2, dark / (RATE / 2))
    tail = signal.lfilter(b, a, tail)
    b, a = signal.butter(2, 220 / (RATE / 2), 'high')
    tail = signal.lfilter(b, a, tail)
    for at, share in ((0.011, 0.5), (0.019, 0.4), (0.031, 0.33), (0.043, 0.25)):
        tail[int(at * RATE)] += share * 6
    tail /= np.sqrt(np.sum(tail ** 2))
    air = np.concatenate([np.zeros(int(pre * RATE)), tail])
    back = signal.fftconvolve(x, air)
    front = np.concatenate([x, np.zeros(len(back) - len(x))])
    if low:
        b, a = signal.butter(2, [low / (RATE / 2), high / (RATE / 2)], 'band')
        front = signal.lfilter(b, a, front)
    back *= wet * np.sqrt(np.sum(x ** 2) / max(1e-9, np.sum(back ** 2)))
    y = front + back * 1.6
    # The room dies away a good second after the last word at most.
    end = min(len(y), len(x) + int(min(long, 0.9) * RATE))
    y = y[:end]
    m = int(0.35 * RATE)
    y[-m:] *= np.linspace(1, 0, m) ** 2
    return y


def radio(x):
    b, a = signal.butter(4, [330 / (RATE / 2), 3300 / (RATE / 2)], 'band')
    y = np.tanh(signal.lfilter(b, a, x) * 5.0) / 5.0
    noise = np.random.default_rng(3).standard_normal(len(y)) * 0.004
    return y * 1.5 + signal.lfilter(b, a, noise)


def droid(x):
    """A voice out of a small metal chest: narrow, with a short ring in it and a slight buzz."""
    b, a = signal.butter(2, [230 / (RATE / 2), 5200 / (RATE / 2)], 'band')
    y = signal.lfilter(b, a, x)
    late = int(0.0062 * RATE)
    comb = np.zeros(late + 1)
    comb[0], comb[late] = 1.0, -0.52
    y = signal.lfilter([1.0], comb, y)
    t = np.arange(len(y)) / RATE
    return 0.78 * y + 0.3 * y * np.sign(np.sin(2 * np.pi * 62 * t))


def made(x, key, over=()):
    place = next((how for pattern, how in PLACES.values() if re.match(pattern, key)), None)
    b, a = signal.butter(2, 75 / (RATE / 2), 'high')
    x = signal.lfilter(b, a, x)
    x = x * 10 ** ((LOUD + SOFT.get(key, 0.0) - loudness(x)) / 20)
    if any(re.match(pattern, key) for pattern in DROID):
        x = droid(x)
        x = x * 10 ** ((LOUD - loudness(x)) / 20)
    if key in over:
        x = radio(x)
        x = x * 10 ** ((LOUD - loudness(x)) / 20)
    spoken = len(x)
    if place and key not in over:
        x = room(x, **place)
    # Peaks are rounded, never cut.
    top = 0.84
    x = np.where(np.abs(x) > top * 0.7, np.sign(x) * (top * 0.7 + top * 0.3 * np.tanh((np.abs(x) - top * 0.7) / (top * 0.3))), x)
    return x, spoken


def beat(x, spoken):
    """How loud it is, two ticks at a time, as one digit each (0 to 9): what the head of whoever speaks goes by."""
    e = energy(x[:spoken], 2 * TICK)
    return ''.join(str(int(round(9 * min(1.0, v / e.max()) ** 0.7))) for v in e)


def told(takes, by_take, lines, texts):
    """The list for whoever goes on with the voices: who speaks what, and what nobody speaks yet."""
    names = {}
    with open(takes + '/voices.txt', encoding='utf-8') as file:
        for line in file:
            if line.strip():
                take, name, voice = line.split()
                names[take] = (name.replace('_', ' '), voice)
    bought = set()
    if os.path.exists(takes + '/paid.txt'):
        with open(takes + '/paid.txt', encoding='utf-8') as file:
            bought = {line.strip() for line in file if line.strip()}
    spoken = {True: {}, False: {}}
    count = {True: 0, False: 0}
    for take, parts in by_take.items():
        if parts:
            base = max((one for one in names if take.startswith(one)), key=len)
            spoken[take in bought].setdefault((take[:2],) + names[base], []).extend(key for key, _, _ in parts)
            count[take in bought] += len(parts)
    films, seen = [], set()
    with open(takes + '/lines.txt', encoding='utf-8') as file:
        for line in file:
            if 'LINE ' in line:
                film, who, key = line[line.index('LINE ') + 5:].split()
                if key not in seen:
                    seen.add(key)
                    films.append((film, who, key))
    echoes = []
    for path in sorted(glob.glob(ROOT + '/src/main/java/com/phiro/sabercraft/voyage/quest/**/*.java', recursive=True)):
        with open(path, encoding='utf-8') as file:
            for key in re.findall(r'\.say\(\d+, "[^"]*", "([^"]+)"\)', file.read()):
                if key not in seen:
                    seen.add(key)
                    echoes.append(key)
    out = ['# Spoken lines of chapter 2', '',
           'Written by `tools/voice_lines.py`. The recordings are part of the mod and play without a network; no access data is stored anywhere in this repository.', '',
           '- **Made with:** ElevenLabs (elevenlabs.io), model `eleven_v4`. They are **not** covered by the MIT License of the code; the terms of ElevenLabs count, and those depend on the plan a recording was made on:',
           '  - **Paid plan (Starter):** %d recordings. They may be used commercially, too, and need no attribution.' % count[True],
           '  - **Free plan:** %d recordings, made before. Non-commercial use only, with the attribution "elevenlabs.io"; a later subscription does not change that. For any commercial use (paid downloads, content behind a paywall) these have to be recorded anew.' % count[False],
           '  - As long as recordings of the second kind are in the mod, their terms count for the mod as a whole.',
           '- **Who speaks:** adult voices only; the young figures are spoken by young adult voices, as in dubbing. The figure of the player has no voice on purpose.',
           '- **In the game:** `VoyageVoices` plays a line with its picture (films), in the window of a conversation (`TalkScreen`), at the figure that says it (memories, calls), over the radio or out of a shell. Whoever goes on in a conversation before the end of a line ends its recording. Loudness: "Voices" in the music menu, besides the slider for voices of the game itself. Subtitles stay as they are and always last at least as long as the recording.',
           '- **Texts and takes belong together:** `voices.txt` keeps a mark of the words of every line. If a text is changed, its old recording is no longer played (test `VoiceCheck`), and the line belongs on the list below again. In two lines the recording leaves out the name of the player, which no recording can know.', '',
           '## Making more', '',
           '1. Speak the missing lines, one take per voice, with the voices below, so that everybody keeps the voice they have.',
           '2. Put the takes into a folder outside of the repository (`raw/<take>.mp3`), note where each line begins and ends in `cuts.txt`, and which takes were made on a paid plan in `paid.txt`.',
           '3. Run `tools/voice_lines.py FOLDER`: it cuts, evens out the loudness, adds the sound of the place and writes everything the game needs, and this list.', '']
    for paid, title in ((True, 'Spoken: made on the paid plan'), (False, 'Spoken: made on the free plan')):
        if spoken[paid]:
            out += ['## ' + title, '', '| Voice | Language | Lines |', '| --- | --- | --- |']
            for one in sorted(spoken[paid]):
                out.append('| %s (`%s`) | %s | %s |' % (one[1], one[2], one[0], ', '.join('`%s`' % key for key in spoken[paid][one])))
            out.append('')
    for language, title in (('de', 'German'), ('en', 'English')):
        some = [key for key in lines if language not in lines[key]]
        if some:
            out += ['Recorded in the other language, still missing in %s: %s.' % (title, ', '.join('`%s`' % key for key in sorted(some))), '']
    out += ['## Not spoken yet', '', 'These lines are only written (in both languages). `me` is the player and stays without a voice, and so do lines that nobody says, but that are written there or tell what happens.', '']
    by_film = {}
    for film, who, key in films:
        if key not in lines and who not in ('me', '-'):
            by_film.setdefault(film, []).append('`%s`' % key)
    missing = sum(len(keys) for keys in by_film.values())
    out += ['- %s: %s' % (film, ', '.join(keys)) for film, keys in by_film.items()]
    left = [key for key in echoes if key not in lines]
    if left:
        out.append('- memories: ' + ', '.join('`%s`' % key for key in left))
    shells = [key for key in texts if re.fullmatch(r'shell\.\d+\.\d+', key) and key not in lines]
    if shells:
        out.append('- voices in shells: ' + ', '.join('`%s`' % key for key in shells))
    talks = {key.rsplit('.', 1)[0] for key in lines if key.rsplit('.', 1)[1].isdigit() and talk_of(key)}
    out += ['- all conversations but these: ' + ', '.join('`%s`' % talk for talk in sorted(talks)), '- calls in passing (over the radio and in the street), but those above', '']
    out += ['%d lines are spoken; of the films %d are not.' % (len(lines), missing), '']
    with open(ROOT + '/docs/development/voices.md', 'w', encoding='utf-8') as file:
        file.write('\n'.join(out))
    print('not spoken', missing, 'of the films,', len(left), 'of the memories,', len(shells), 'in shells; paid, free:', count)


def talk_of(key):
    """The conversation a line belongs to (None: it is a text of its own)."""
    global CONVERSATIONS
    if CONVERSATIONS is None:
        CONVERSATIONS = set()
        for path in glob.glob(MAIN + '/voyage/*.txt'):
            with open(path, encoding='utf-8') as file:
                CONVERSATIONS.update(line[2:].strip() for line in file if line.startswith('=='))
    talk = key.rsplit('.', 1)[0]
    return talk if talk in CONVERSATIONS else None


CONVERSATIONS = None


def main():
    takes = sys.argv[1]
    only = set(sys.argv[sys.argv.index('--only') + 1].split(',')) if '--only' in sys.argv else None
    texts = words()
    rows = [line.split() for line in open(takes + '/cuts.txt', encoding='utf-8') if line.strip() and not line.startswith('#')]
    by_take = {}
    for take, key, begin, end in rows:
        by_take.setdefault(take, []).append((key, float(begin), float(end)))
    lines = {}
    over = over_radio()
    for take, parts in by_take.items():
        language = take[:2]
        parts.sort(key=lambda part: part[1])
        y = load(takes + '/raw/' + take + '.mp3')
        for key, begin, end in parts:
            # (The same stretch may stand under two keys.)
            before = [part[2] for part in parts if part[2] <= begin + 0.05]
            after = [part[1] for part in parts if part[1] >= end - 0.05]
            x = cut(y, begin, end, max(before) - 0.02 if before else None, min(after) + 0.01 if after else None)
            x, spoken = made(x, key, over)
            lines.setdefault(key, {})[language] = (spoken / RATE, beat(x, spoken))
            if only and key not in only:
                continue
            out = CLIENT + '/sounds/voice/' + language
            os.makedirs(out, exist_ok=True)
            soundfile.write(out + '/' + key + '.ogg', x.astype(np.float32), RATE, format='OGG', subtype='VORBIS', compression_level=0.62)
    path = MAIN + '/voices.txt'
    with open(path, 'w', encoding='utf-8') as file:
        file.write('# Written by tools/voice_lines.py: line, ticks (de, en), mark of its words, how loud from two ticks to two ticks (de, en)\n')
        for key in sorted(lines):
            one = lines[key]
            ticks = [int(np.ceil(one[l][0] / TICK)) if l in one else 0 for l in ('de', 'en')]
            file.write(' '.join([key, str(ticks[0]), str(ticks[1]), mark(texts, key), one['de'][1] if 'de' in one else '-', one['en'][1] if 'en' in one else '-']) + '\n')
    path = CLIENT + '/sounds.json'
    with open(path, encoding='utf-8') as file:
        source = file.read()
    sounds = {key: value for key, value in json.loads(source).items() if not key.startswith('voice.')}
    for key in sorted(lines):
        for language in sorted(lines[key]):
            sounds['voice.%s.%s' % (language, key)] = {'sounds': [{'name': 'sabercraft:voice/%s/%s' % (language, key), 'stream': True, 'attenuation_distance': 34}]}
    with open(path, 'w', encoding='utf-8') as file:
        json.dump(sounds, file, indent=2, ensure_ascii=False)
        file.write('\n')
    total = {l: sum(1 for one in lines.values() if l in one) for l in ('de', 'en')}
    told(takes, by_take, lines, texts)
    print('lines', total, 'seconds', {l: round(sum(one[l][0] for one in lines.values() if l in one)) for l in total})


if __name__ == '__main__':
    main()
