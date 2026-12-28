"""Every file the game itself ships is already in the new format, so the converter must leave all of them alone.
   python3 test_upgrade_datapack.py path/to/extracted/client/jar"""
import json, sys
from pathlib import Path
import upgrade_datapack as u

assert u.cond([{'condition': 'entity_properties', 'entity': 'this', 'predicate': {'nbt': '{Health:0f}'}}]) == {
    'type': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'minecraft:nbt': '{Health:0f}'}}
assert u.loot({'rolls': {'min': 1, 'max': 2}, 'conditions': [{'condition': 'minecraft:killed_by_player'}, {'condition': 'random_chance', 'chance': 0.5}]}) == {
    'rolls': {'type': 'minecraft:uniform', 'min': 1, 'max': 2},
    'condition': {'type': 'minecraft:all_of', 'terms': [{'type': 'minecraft:killed_by_player'}, {'type': 'minecraft:random_chance', 'chance': 0.5}]}}
assert u.line('execute as @a run tellraw @s [{"text":"x","clickEvent":{"action":"run_command","value":"/reload"},"hoverEvent":{"action":"show_text","contents":"y"}}]') == (
    'execute as @a run tellraw @s [{"text": "x", "click_event": {"action": "run_command", "command": "/reload"}, "hover_event": {"action": "show_text", "value": "y"}}]')
bad = n = 0
for f in Path(sys.argv[1]).glob('data/minecraft/*/**/*.json') if len(sys.argv) > 1 else []:
    kind = f.relative_to(sys.argv[1]).parts[2]
    if kind in u.KINDS:
        n += 1; d = json.loads(f.read_text()); r = u.KINDS[kind](d)
        if r != d: bad += 1; print('changed', f)
print(n, 'vanilla files checked,', bad, 'changed'); assert not bad
