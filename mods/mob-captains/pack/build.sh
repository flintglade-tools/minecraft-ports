#!/bin/bash
# Compiles the bolt sources into ../datapack. Needs: pip install beet mecha bolt numpy
set -e
cd "$(dirname "$0")"
beet build
python3 - <<'P'
import json
p = 'build/MobCaptains/pack.mcmeta'
d = json.load(open(p))
d['pack']['min_format'] = d['pack']['max_format'] = [129, 0]
json.dump(d, open(p, 'w'), indent=2)
P
mkdir -p ../datapack && cp -r build/MobCaptains/. ../datapack/
python3 ../../../tools/upgrade_datapack.py ../datapack
