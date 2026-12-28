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
  flowing_water, flowing_lava -> water, lava
  exploration map targets   -> written as a tag, with the current tag names
  entity predicates         -> keys carry a namespace, "type" is "minecraft:entity_type"
Functions: chat text in tellraw and title commands gets click_event and hover_event (JSON text only).
pack.mcmeta: min_format and max_format 129.
Files that are already in the new format are left alone.
"""
import json, re, sys
from pathlib import Path

ROLLED = {'rolls', 'bonus_rolls', 'count', 'levels', 'damage', 'value', 'amount', 'amplifier', 'duration'}
ENTITY = {'components', 'distance', 'effects', 'entity_tags', 'equipment', 'flags', 'location', 'movement', 'movement_affected_by', 'nbt',
          'passenger', 'periodic_tick', 'predicates', 'slots', 'stepping_on', 'targeted_entity', 'team', 'vehicle'}

TAGS = {'minecraft:on_woodland_explorer_maps': 'minecraft:on_woodland_mansion_maps', 'minecraft:on_ocean_explorer_maps': 'minecraft:on_ocean_monument_maps',
        'minecraft:on_trial_chambers_maps': 'minecraft:on_buried_trial_chambers_maps'}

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

def place(p):
    """Location predicates: flowing water and lava are no longer fluids of their own."""
    if 'fluid' in p and 'fluids' in p['fluid']:
        f = p['fluid']['fluids']; new = [ns(x).replace(':flowing_', ':') if not x.startswith('#') else x for x in ([f] if isinstance(f, str) else f)]
        p = {**p, 'fluid': {**p['fluid'], 'fluids': new[0] if len(set(new)) == 1 else sorted(set(new))}}
    return p

def cond(c):
    if isinstance(c, list): return one(c)
    if not isinstance(c, dict): return c                      # a reference to a predicate file
    c = dict(c)
    if 'condition' in c: c = {'type': ns(c.pop('condition')), **c}
    t = ns(c.get('type', ''))
    if t == 'minecraft:reference': return c['name']
    if t == 'minecraft:value_check': c = {'type': 'minecraft:int_value_check', 'value': rolled(c['value']), 'test': c['range']}
    if t == 'minecraft:entity_properties' and 'predicate' in c: c['predicate'] = entity(c['predicate'])
    if t == 'minecraft:location_check' and 'predicate' in c: c['predicate'] = place(c['predicate'])
    if 'terms' in c:
        c['terms'] = [cond(x) for x in c['terms']]
        if t in ('minecraft:any_of', 'minecraft:all_of'): c['terms'] = [x for i, x in enumerate(c['terms']) if x not in c['terms'][:i]]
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
        elif k == 'destination' and 'function' in o and not v.startswith('#'): out[k] = '#' + TAGS.get(ns(v), ns(v))   # exploration maps: always a tag before
        elif k in ('pools', 'entries', 'children', 'modifier', 'modifiers', 'on_pass', 'on_fail'): out[k] = loot(v)
        else: out[k] = v
    return out

# trigger fields that hold a condition about an entity or a place
CONTEXT = {'player', 'entity', 'source', 'victim', 'projectile', 'parent', 'partner', 'child', 'villager', 'zombie', 'lightning', 'bystander', 'location', 'cause'}

CONDITIONS = {'minecraft:' + n for n in ('all_of any_of inverted entity_properties killed_by_player entity_scores random_chance random_chance_with_enchanted_bonus match_tool '
              'table_bonus survives_explosion damage_source_properties location_check weather_check reference time_check value_check int_value_check '
              'enchantment_active_check environment_attribute_check block_state_property').split()}

def bare(v): return isinstance(v, dict) and 'condition' not in v and (ns(v['type']) not in CONDITIONS if isinstance(v.get('type'), str) else any(x in ENTITY for x in v))

def advancement(a):
    a = dict(a); a['criteria'] = {n: dict(c) for n, c in a.get('criteria', {}).items()}
    for c in a['criteria'].values():
        if 'conditions' in c:
            if c['trigger'].split(':')[-1] in ('recipe_crafted', 'crafter_recipe_crafted'): c['conditions'] = {'recipes' if k == 'recipe_id' else k: v for k, v in c['conditions'].items()}
            c['conditions'] = {k: cond(v) if k in CONTEXT and (isinstance(v, list) or 'condition' in v) else v for k, v in c['conditions'].items()}
            for k, v in c['conditions'].items():              # the short form: a bare entity predicate
                if k in CONTEXT - {'location'} and bare(v):
                    c['conditions'][k] = {'type': 'minecraft:entity_properties', 'entity': 'this', 'predicate': entity(v)}
    return a

EVENT = {'open_url': 'url', 'run_command': 'command', 'suggest_command': 'command', 'change_page': 'page', 'copy_to_clipboard': 'value'}

def text(t):
    """Chat text: clickEvent and hoverEvent were renamed, and so was the field that holds their content."""
    if isinstance(t, list): return [text(x) for x in t]
    if not isinstance(t, dict): return t
    out = {}
    for k, v in t.items():
        if k == 'clickEvent':
            field = EVENT[v['action']]; val = v['value']
            out['click_event'] = {'action': v['action'], field: int(val) if field == 'page' else val}
        elif k == 'hoverEvent' and v['action'] == 'show_text': out['hover_event'] = {'action': 'show_text', 'value': text(v.get('contents', v.get('value')))}
        elif k in ('extra', 'with', 'separator'): out[k] = text(v)
        else: out[k] = v
    return out

def line(l):
    m = re.match(r'^(.*?\b(?:tellraw \S+|title \S+ (?:title|subtitle|actionbar)) )([\[{].*)$', l)
    if not m or 'Event"' not in l: return l
    return m[1] + json.dumps(text(json.loads(m[2])), ensure_ascii=False)

KINDS = {'loot_table': loot, 'item_modifier': loot, 'predicate': cond, 'advancement': advancement}

def main(root):
    n = 0
    for f in sorted(Path(root).glob('data/*/*/**/*.json')):
        kind = f.relative_to(root).parts[2]
        if kind not in KINDS: continue
        old = json.loads(f.read_text()); new = KINDS[kind](old)
        if new != old: f.write_text(json.dumps(new, indent=2) + '\n'); n += 1; print('updated', f.relative_to(root))
    for f in sorted(Path(root).glob('data/*/function/**/*.mcfunction')):
        old = f.read_text(); new = '\n'.join(line(l) for l in old.split('\n'))
        if new != old: f.write_text(new); n += 1; print('updated', f.relative_to(root))
    meta = Path(root) / 'pack.mcmeta'
    if meta.exists():
        d = json.loads(meta.read_text()); p = d['pack']
        if p.get('max_format') != [129, 0]:
            d['pack'] = {'description': p.get('description', ''), 'min_format': [129, 0], 'max_format': [129, 0]}; d.pop('overlays', None)
            meta.write_text(json.dumps(d, indent=2) + '\n'); n += 1; print('updated pack.mcmeta')
    print(n, 'files updated')

if __name__ == '__main__': main(Path(sys.argv[1]))
