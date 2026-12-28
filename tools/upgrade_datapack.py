#!/usr/bin/env python3
"""Rewrites the JSON files of an older Minecraft datapack to the format used by 26.4 (data pack format 129).

    python3 upgrade_datapack.py path/to/datapack        rewrites in place, prints what changed

Loot tables, item modifiers, predicates and advancement triggers:
  "conditions": [a, b]      -> "condition": {"type": "minecraft:all_of", "terms": [a, b]}   (one entry stays bare)
  "functions": [a, b]       -> "modifier": [a, b]
  {"condition": X, ...}     -> {"type": X, ...}
  {"function": X, ...}      -> {"type": X, ...}
  value_check               -> int_value_check, with "range" renamed to "test"
  {"min": 1, "max": 3}      -> {"type": "minecraft:uniform", ...}  where a number is rolled (not in ranges)
  entity predicates         -> keys carry a namespace, "type" is "minecraft:entity_type"
Files that are already in the new format are left alone.
"""
import json, sys
from pathlib import Path

ROLLED = {'rolls', 'bonus_rolls', 'count', 'levels', 'damage', 'value', 'amount', 'amplifier', 'duration'}
ENTITY = {'components', 'distance', 'effects', 'entity_tags', 'equipment', 'flags', 'location', 'movement', 'movement_affected_by', 'nbt',
          'passenger', 'periodic_tick', 'predicates', 'slots', 'stepping_on', 'targeted_entity', 'team', 'vehicle'}

def ns(name): return name if ':' in name else 'minecraft:' + name

def entity(p):
    out = {}
    for k, v in p.items():
        if k in ('passenger', 'vehicle', 'targeted_entity') and isinstance(v, dict): v = entity(v)
        if k == 'type': out['minecraft:entity_type'] = v
        elif k == 'type_specific':
            v = dict(v); out['minecraft:type_specific/' + v.pop('type').split(':')[-1]] = v
        elif k in ENTITY: out['minecraft:' + k] = v
        else: out[k] = v
    return out

def rolled(v):
    if isinstance(v, dict) and 'type' not in v and set(v) == {'min', 'max'}: return {'type': 'minecraft:uniform', **v}
    return v

def one(terms):
    terms = [cond(t) for t in terms]
    return terms[0] if len(terms) == 1 else {'type': 'minecraft:all_of', 'terms': terms}

def cond(c):
    if isinstance(c, list): return one(c)
    if not isinstance(c, dict): return c                      # a reference to a predicate file
    c = dict(c)
    if 'condition' in c: c = {'type': ns(c.pop('condition')), **c}
    t = ns(c.get('type', ''))
    if t == 'minecraft:reference': return c['name']
    if t == 'minecraft:value_check': c = {'type': 'minecraft:int_value_check', 'value': rolled(c['value']), 'test': c['range']}
    if t == 'minecraft:entity_properties' and 'predicate' in c: c['predicate'] = entity(c['predicate'])
    if 'terms' in c: c['terms'] = [cond(x) for x in c['terms']]
    if 'term' in c: c['term'] = cond(c['term'])
    return c

def loot(o):
    """Loot tables and item modifiers."""
    if isinstance(o, list): return [loot(x) for x in o]
    if not isinstance(o, dict): return o
    out = {}
    if 'function' in o: out['type'] = ns(o['function'])
    for k, v in o.items():
        if k == 'function': continue
        if k == 'conditions': out['condition'] = one(v)
        elif k == 'functions': out['modifier'] = loot(v)
        elif k == 'enchantments' and isinstance(v, dict): out[k] = {ns(e): rolled(n) for e, n in v.items()}
        elif k in ROLLED: out[k] = rolled(v)
        elif k in ('pools', 'entries', 'children', 'modifier', 'modifiers', 'on_pass', 'on_fail'): out[k] = loot(v)
        else: out[k] = v
    return out

# trigger fields that hold a condition about an entity or a place
CONTEXT = {'player', 'entity', 'source', 'victim', 'projectile', 'parent', 'partner', 'child', 'villager', 'zombie', 'lightning', 'bystander', 'location', 'cause'}

def advancement(a):
    a = dict(a); a['criteria'] = {n: dict(c) for n, c in a.get('criteria', {}).items()}
    for c in a['criteria'].values():
        if 'conditions' in c:
            c['conditions'] = {k: cond(v) if k in CONTEXT and (isinstance(v, list) or 'condition' in v) else v for k, v in c['conditions'].items()}
            for k, v in c['conditions'].items():              # the short form: a bare entity predicate
                if k in CONTEXT - {'location'} and isinstance(v, dict) and 'type' not in v and any(x in ENTITY for x in v):
                    c['conditions'][k] = {'type': 'minecraft:entity_properties', 'entity': 'this', 'predicate': entity(v)}
    return a

KINDS = {'loot_table': loot, 'item_modifier': loot, 'predicate': cond, 'advancement': advancement}

def main(root):
    n = 0
    for f in sorted(Path(root).glob('data/*/*/**/*.json')):
        kind = f.relative_to(root).parts[2]
        if kind not in KINDS: continue
        old = json.loads(f.read_text()); new = KINDS[kind](old)
        if new != old: f.write_text(json.dumps(new, indent=2) + '\n'); n += 1; print('updated', f.relative_to(root))
    print(n, 'files updated')

if __name__ == '__main__': main(Path(sys.argv[1]))
