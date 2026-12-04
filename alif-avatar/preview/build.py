#!/usr/bin/env python3
"""Inline rigs, behaviors, avatar.js and a sample envelope into one preview HTML."""
import json, math, os, random
here = os.path.dirname(os.path.abspath(__file__)); root = os.path.dirname(here)
rigs = {n: json.load(open(os.path.join(root, "rigs", n + ".json"))) for n in ("girl", "boy", "child")}
beh = json.load(open(os.path.join(root, "behaviors", "chapter1.json")))
random.seed(3)
levels = []
for word in range(6):                      # six "syllables" with gaps, like a short sentence
    n = random.randint(9, 16)
    levels += [round(max(0, math.sin(math.pi * i / n)) * random.uniform(0.7, 1.0), 2) for i in range(n)]
    levels += [0.0] * random.randint(2, 6)
env = {"format": "alif-mouth-envelope", "version": 1, "frameMs": 20, "levels": levels}
html = open(os.path.join(here, "template.html")).read()
html = (html.replace("__AVATAR_JS__", open(os.path.join(here, "avatar.js")).read())
            .replace("__RIGS__", json.dumps(rigs)).replace("__BEHAVIORS__", json.dumps(beh))
            .replace("__ENVELOPE__", json.dumps(env)))
open(os.path.join(here, "alif-avatar-preview.html"), "w").write(html)
print("ok")
