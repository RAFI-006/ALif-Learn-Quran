"""
ALIF letter scorer v1.1 ("sound families") — standalone REFERENCE implementation.

Purpose: the exact scoring logic the mobile app must reproduce (in Dart/Kotlin/Swift/JS).
Inputs:  probs  = model output for ONE clip, shape [frames, vocab] (softmax), from alif_phoneme_int8.onnx
         meta   = alif_model_meta.json      (vocab list, blank index, sample rate, input notes)
         cfg    = alif_letter_scorer.json   (token_to_letter, families, vowels, first_sound_tokens, pass, max tries)
Output:  (score 0–100, "pass"/"fail", sounded_like letter or None, heard phones as text)

Test it in Python against MyDrive/alif/ml_outputs/letter_scorer.csv: same clip → same score/verdict/heard.

NOTE: the notebook's greedy decode used Qari's qari.analyze.decode() + qari.phonemes.norm().
This reference uses plain greedy CTC (argmax per frame → merge repeats → drop blank/specials).
If a clip's "heard" differs from letter_scorer.csv, check those two Qari functions and mirror them.
"""
import json
import numpy as np

SPECIAL = {"<pad>", "<s>", "</s>", "<unk>", "<eos>", "sil", "|", ""}


def load(meta_path="alif_model_meta.json", cfg_path="alif_letter_scorer.json"):
    meta = json.load(open(meta_path, encoding="utf-8"))
    cfg = json.load(open(cfg_path, encoding="utf-8"))
    return meta, cfg


def greedy_decode(probs, vocab, blank):
    ids = probs.argmax(-1)
    out, prev = [], None
    for i in ids:
        if i != prev and i != blank:
            tok = vocab[i]
            if tok not in SPECIAL:
                out.append(tok)
        prev = i
    return out


def first_letter_heard(heard, token_to_letter, vowels):
    # first consonant; a leading hamza "<" only counts if a vowel follows it
    for k, t in enumerate(heard):
        if t in vowels:
            continue
        if t == "<" and k + 1 < len(heard) and heard[k + 1] not in vowels:
            continue
        if t in token_to_letter:
            return token_to_letter[t]
        if len(t) == 2 and t[0] == t[1] and t[0] in token_to_letter:  # doubled token, e.g. "bb"
            return token_to_letter[t[0]]
    return None


def conf(probs, vocab_index, tokens):
    idx = [vocab_index[t] for t in tokens if t in vocab_index]
    return float(probs[:, idx].sum(-1).max()) if idx else 0.0


def letter_score(target, probs, meta, cfg):
    vocab, blank = meta["vocab"], meta["blank"]
    vocab_index = {t: i for i, t in enumerate(vocab)}
    vowels = set(cfg["vowels"])
    families = [set(f) for f in cfg["families"]]
    family_of = lambda g: set().union(*[f for f in families if g in f]) or {g}
    tokens = cfg["first_sound_tokens"]          # letter → its first-sound token(s), e.g. "ب": ["b", "bb"]
    passmark = cfg["pass"]                       # 80

    heard = greedy_decode(probs, vocab, blank)
    h = first_letter_heard(heard, cfg["token_to_letter"], vowels)
    if h is None:                                # nothing heard → app: don't count as a try, ask again
        return 0.0, "fail", None, " ".join(heard)

    pt = conf(probs, vocab_index, tokens[target])
    if h == target:
        score = 90 + 10 * min(1.0, pt)
    else:
        ph = conf(probs, vocab_index, tokens[h])
        share = pt / max(pt + ph, 1e-9)
        score = (80 + 9 * share) if h in family_of(target) else (79 * share)
    score = round(score, 1)
    return score, ("pass" if score >= passmark else "fail"), (None if h == target else h), " ".join(heard)


if __name__ == "__main__":
    # quick self-test with onnxruntime on one wav (16 kHz mono float32)
    import sys, soundfile as sf, onnxruntime as ort
    meta, cfg = load()
    wav, sr = sf.read(sys.argv[1], dtype="float32")
    assert sr == 16000, "resample to 16 kHz first"
    wav = wav - wav.mean()
    wav = wav * (0.9 / max(1e-9, np.abs(wav).max()))          # peak-normalise to 0.9 (see meta "input")
    sess = ort.InferenceSession("alif_phoneme_int8.onnx")
    probs = sess.run(None, {"wav": wav})[0][0]
    print(letter_score(sys.argv[2], probs, meta, cfg))        # e.g. python alif_letter_scorer_reference.py qaaf.wav ق
