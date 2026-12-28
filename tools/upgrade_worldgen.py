#!/usr/bin/env python3
"""Rewrites the world features and structure processors of an older Minecraft datapack to the format used by 26.4.

    python3 upgrade_worldgen.py path/to/datapack

  worldgen/configured_feature/   -> worldgen/feature/, with the "config" object folded into the feature
  {"Name", "Properties"}         -> {"id", "properties"}
  simple_state_provider          -> the block state itself; weighted_state_provider -> weighted
  dirt_provider (trees)          -> below_trunk_provider
  random_offset                  -> offset with x, y and z
  random_patch, flower, no_bonemeal_flower -> gone: count, offset and the inner placement move into every placed feature that uses it
  block tags that were renamed or split (minecraft:dirt no longer holds grass, moss or mud: minecraft:substrate_overworld does)
Biomes are not touched: compare those by hand with the game's own.
"""
import json, sys
from pathlib import Path

PATCH = {'minecraft:random_patch', 'minecraft:flower', 'minecraft:no_bonemeal_flower'}

TAGS = {'minecraft:' + a: 'minecraft:' + b for a, b in {
    'dirt': 'substrate_overworld', 'big_dripleaf_placeable': 'supports_big_dripleaf', 'small_dripleaf_placeable': 'supports_small_dripleaf',
    'replaceable_plants': 'replaceable_by_trees', 'bamboo_plantable_on': 'supports_bamboo', 'dead_bush_may_place_on': 'supports_dry_vegetation'}.items()}

def ns(name): return name if ':' in name else 'minecraft:' + name

def spread(n): return {'type': 'minecraft:trapezoid', 'min': -n, 'max': n, 'plateau': 0} if n else 0

def tidy(o):
    """Everything that can be rewritten without knowing where it stands."""
    if isinstance(o, list): return [tidy(x) for x in o]
    if not isinstance(o, dict): return o
    if 'Name' in o and set(o) <= {'Name', 'Properties'}:
        return {'id': ns(o['Name']), 'properties': o['Properties']} if o.get('Properties') else {'id': ns(o['Name'])}
    if 'type' in o and isinstance(o.get('config'), dict): o = {'type': ns(o['type']), **o['config']}
    t = ns(o['type']) if isinstance(o.get('type'), str) else ''
    if t == 'minecraft:simple_state_provider': return tidy(o['state'])
    if t == 'minecraft:random_offset': return {'type': 'minecraft:offset', 'x': tidy(o['xz_spread']), 'y': tidy(o['y_spread']), 'z': tidy(o['xz_spread'])}
    if set(o) == {'fallback', 'rules'}: return tidy(o['fallback']) if not o['rules'] else {'type': 'minecraft:rule_based', **{k: tidy(v) for k, v in o.items()}}
    if t == 'minecraft:random_selector' and not o['features'] and isinstance(o['default'], dict) and not o['default']['placement']: return tidy(o['default']['feature'])
    out = {k: tidy(v) for k, v in o.items()}
    if 'tag' in out: out['tag'] = TAGS.get(out['tag'], out['tag'])
    for k in ('blocks', 'replaceable', 'root_replaceable'):
        if isinstance(out.get(k), str) and out[k][1:] in TAGS: out[k] = '#' + TAGS[out[k][1:]]
    if t == 'minecraft:weighted_state_provider': out['type'] = 'minecraft:weighted'
    if t == 'minecraft:root_system': out = {'max_level_deviation': 0, 'level_test_distance': 0, **out}
    if 'dirt_provider' in out: out['below_trunk_provider'] = out.pop('dirt_provider'); out.pop('force_dirt', None)
    return out

def unpatch(f):
    """A feature as (feature, placement). Only patches have a placement of their own."""
    if not isinstance(f, dict) or f.get('type') not in PATCH: return f, []
    inner, more = unpatch(f['feature']['feature'])
    return inner, [{'type': 'minecraft:count', 'count': f.get('tries', 128)},
                   {'type': 'minecraft:offset', 'x': spread(f.get('xz_spread', 7)), 'y': spread(f.get('y_spread', 3)), 'z': spread(f.get('xz_spread', 7))},
                   *f['feature']['placement'], *more]

def main(root):
    base = [p for p in Path(root).glob('data/*/worldgen')]
    features = {}
    for w in base:
        for f in sorted((w / 'configured_feature').rglob('*.json')):
            features[f'{w.parent.name}:{f.relative_to(w / "configured_feature").with_suffix("")}'] = (w, f, tidy(json.loads(f.read_text())))
    moved = {}
    for name, (w, f, new) in features.items():
        inner, placement = unpatch(new)
        moved[name] = (inner if isinstance(inner, str) else name, placement)
        if not isinstance(inner, str):
            to = w / 'feature' / f.relative_to(w / 'configured_feature'); to.parent.mkdir(parents=True, exist_ok=True)
            to.write_text(json.dumps(inner, indent=2) + '\n')
        f.unlink()

    def place(o):
        """Placed features, also the ones written inside other features."""
        if isinstance(o, list): return [place(x) for x in o]
        if not isinstance(o, dict): return o
        o = {k: place(v) for k, v in o.items()}
        if 'feature' in o and isinstance(o.get('placement'), list):
            f, extra = o['feature'], []
            if isinstance(f, str): f, extra = moved.get(ns(f), (f, []))
            else: f, extra = unpatch(f)
            o = {'feature': f, 'placement': o['placement'] + extra}
        return o

    for w in base:
        for f in sorted([f for kind in ('feature', 'placed_feature', 'processor_list') for f in (w / kind).rglob('*.json')]):
            f.write_text(json.dumps(place(tidy(json.loads(f.read_text()))), indent=2) + '\n')
    print(len(features), 'features,', sum(bool(p) for _, p in moved.values()), 'of them patches')

if __name__ == '__main__': main(Path(sys.argv[1]))
