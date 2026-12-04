#!/usr/bin/env python3
"""Generates the two mic earcons (bundled UI sounds, not voice recordings).

listen_start.wav: soft rising two-note chime, played right before the mic opens.
listen_end.wav:   the same notes falling, played as soon as the mic closes.

Usage: python3 scripts/make_earcons.py   (writes into composeApp/src/commonMain/composeResources/files/sounds)
"""
import math
import os
import struct
import wave

RATE = 44_100
PEAK = 0.32            # quiet enough to sit under the teacher's voice
NOTE_SECONDS = 0.11
NOTE_GAP = 0.075       # second note starts before the first has faded
ATTACK = 0.006
C6, E6 = 1046.5, 1318.5

OUT = os.path.join(os.path.dirname(__file__), "..", "composeApp", "src", "commonMain", "composeResources", "files", "sounds")


def note(freq):
    n = int(NOTE_SECONDS * RATE)
    out = []
    for i in range(n):
        t = i / RATE
        env = min(1.0, t / ATTACK) * math.exp(-t * 28)
        tone = math.sin(2 * math.pi * freq * t) + 0.18 * math.sin(4 * math.pi * freq * t)
        out.append(env * tone / 1.18)
    return out


def chime(first, second):
    a, b = note(first), note(second)
    offset = int(NOTE_GAP * RATE)
    total = [0.0] * (offset + len(b))
    for i, v in enumerate(a):
        total[i] += v
    for i, v in enumerate(b):
        total[offset + i] += v
    peak = max(abs(v) for v in total)
    return [v / peak * PEAK for v in total]


def write(name, samples):
    os.makedirs(OUT, exist_ok=True)
    with wave.open(os.path.join(OUT, name), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(b"".join(struct.pack("<h", int(v * 32767)) for v in samples))


if __name__ == "__main__":
    write("listen_start.wav", chime(C6, E6))
    write("listen_end.wav", chime(E6, C6))
    print("Wrote earcons to", os.path.normpath(OUT))
