#!/usr/bin/env python3
"""Make a mouth envelope (.env.json) for each teacher audio clip.

The avatar opens its mouth by reading this loudness curve at the audio
player's current position. No audio analysis runs on the phone.

Usage:
    python3 make_envelope.py path/to/audio_folder
    python3 make_envelope.py clip1.mp3 clip2.wav

Writes clip1.env.json next to each clip. Needs ffmpeg on your PATH.
No pip packages.
"""
import json, math, os, subprocess, sys, array

FRAME_MS = 20          # one level every 20 ms
SAMPLE_RATE = 16000
EXTS = (".mp3", ".wav", ".m4a", ".aac", ".ogg", ".opus", ".flac")


def decode(path):
    raw = subprocess.run(
        ["ffmpeg", "-v", "error", "-i", path, "-ac", "1", "-ar", str(SAMPLE_RATE), "-f", "s16le", "-"],
        check=True, capture_output=True).stdout
    samples = array.array("h"); samples.frombytes(raw)
    return samples


def envelope(samples):
    hop = SAMPLE_RATE * FRAME_MS // 1000
    rms = []
    for i in range(0, len(samples), hop):
        chunk = samples[i:i + hop]
        if not chunk: break
        rms.append(math.sqrt(sum(s * s for s in chunk) / len(chunk)) / 32768.0)
    if not rms: return []
    # normalise to the loud parts (95th percentile), gate out noise, soften with sqrt
    peak = sorted(rms)[int(len(rms) * 0.95)] or 1e-6
    out = []
    for r in rms:
        v = r / peak
        v = 0.0 if v < 0.12 else min(1.0, math.sqrt((v - 0.12) / 0.88))
        out.append(round(v, 2))
    return out


def main(args):
    files = []
    for a in args:
        if os.path.isdir(a):
            files += [os.path.join(a, f) for f in sorted(os.listdir(a)) if f.lower().endswith(EXTS)]
        else:
            files.append(a)
    if not files:
        print(__doc__); return 1
    for f in files:
        levels = envelope(decode(f))
        out = os.path.splitext(f)[0] + ".env.json"
        with open(out, "w") as fh:
            json.dump({"format": "alif-mouth-envelope", "version": 1, "frameMs": FRAME_MS, "levels": levels}, fh, separators=(",", ":"))
        print(f"{out}  ({len(levels)} frames, {len(levels) * FRAME_MS / 1000:.1f}s)")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
