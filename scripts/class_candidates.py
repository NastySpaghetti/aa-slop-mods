"""Rank offline Java class candidates; output is research, never a hook profile.

Run against separately obtained JADX output. Proprietary input/output stays out of Git.
Names, strings and token similarity suggest candidates; signatures and semantics
must be checked independently before accepting a mapping.
"""

import argparse
import collections
import hashlib
import json
import math
from pathlib import Path
import re

KEYWORDS = set("abstract assert boolean break byte case catch char class const continue default do double else enum extends final finally float for goto if implements import instanceof int interface long native new package private protected public return short static strictfp super switch synchronized this throw throws transient try void volatile while true false null".split())
LEX = re.compile(r'"(?:\\.|[^"\\])*"|/\*.*?\*/|//[^\n]*|[\w$]+|[^\s]', re.S)


def features(text, class_names):
    # JADX may render the DEX default package as a synthetic "defpackage".
    # This display alias is not a class correspondence or runtime name.
    text = re.sub(r"(?m)^package defpackage;\s*", "", text)
    text = re.sub(r"\bdefpackage\.", "", text)
    tokens = []
    result = set()
    for token in LEX.findall(text):
        if token.startswith(("/*", "//")):
            continue
        if token.startswith('"'):
            if len(token) > 8:
                result.add("string:" + token)
            tokens.append("STRING")
        elif token in class_names or token.endswith(("Var", "Var2", "Var3")):
            tokens.append("CLASS")
        elif token not in KEYWORDS and re.fullmatch(r"[a-zA-Z]{1,3}\d*", token):
            tokens.append("ID")
        else:
            tokens.append(token)
    for index in range(len(tokens) - 5):
        gram = " ".join(tokens[index:index + 6])
        result.add("gram:" + hashlib.blake2b(gram.encode(), digest_size=8).hexdigest())
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("old_sources", type=Path)
    parser.add_argument("new_sources", type=Path)
    parser.add_argument("entry", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    if args.output.exists():
        parser.error("output already exists; choose a fresh research output")
    old_files = {p.stem: p for p in args.old_sources.glob("*.java")}
    new_files = {p.stem: p for p in args.new_sources.glob("*.java")}
    class_names = set(old_files) | set(new_files)
    required = sorted(set(re.findall(r'"([a-z]{3,6})"', args.entry.read_text())) & set(old_files))
    indexed = {}
    inverted = collections.defaultdict(set)
    for name, path in new_files.items():
        fs = features(path.read_text(encoding="utf-8"), class_names)
        indexed[name] = fs
        for feature in fs:
            inverted[feature].add(name)
    weight = {f: math.log(1 + len(indexed) / len(names)) * (4 if f.startswith("string:") else 1)
              for f, names in inverted.items()}
    norms = {name: sum(weight[f] for f in fs) for name, fs in indexed.items()}
    results = []
    for name in required:
        fs = features(old_files[name].read_text(encoding="utf-8"), class_names)
        scores = collections.Counter()
        for feature in fs:
            for candidate in inverted.get(feature, ()):
                scores[candidate] += weight[feature]
        old_norm = sum(weight.get(f, math.log(1 + len(indexed))) for f in fs)
        ranked = sorted(((value / math.sqrt(old_norm * norms[candidate]), candidate)
                         for candidate, value in scores.items() if old_norm and norms[candidate]), reverse=True)
        results.append({"old": name, "candidates": [{"name": candidate, "similarity": round(score, 4)}
                                                  for score, candidate in ranked[:5]], "status": "unreviewed"})
    args.output.write_text(json.dumps({"warning": "Similarity candidates only; not verified mappings", "classes": results}, indent=2) + "\n")
    for row in results:
        print(row["old"], " ".join(f'{c["name"]}:{c["similarity"]}' for c in row["candidates"][:3]))


if __name__ == "__main__":
    main()
