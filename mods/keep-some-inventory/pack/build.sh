#!/bin/bash
# Compiles the bolt sources into ../datapack. Needs: pip install beet mecha bolt requests
set -e
cd "$(dirname "$0")"
[ "$1" = tags ] && python3 generate_drop_tag.py   # refresh the drop list from the current game version
beet build
python3 - <<'P'
import json
p = 'build/KeepSomeInventory/pack.mcmeta'
d = json.load(open(p))
d['pack']['min_format'] = d['pack']['max_format'] = [129, 0]
json.dump(d, open(p, 'w'), indent=2)
P
mkdir -p ../datapack && cp -r build/KeepSomeInventory/. ../datapack/
python3 ../../../tools/upgrade_datapack.py ../datapack
