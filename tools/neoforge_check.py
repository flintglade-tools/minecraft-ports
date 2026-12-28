#!/usr/bin/env python3
"""Starts a NeoForge server with one port in it and asks the game for everything the port contains.

  neoforge_check.py <port> <folder with the jars>
"""
import re, subprocess, sys, threading, time, urllib.request
from pathlib import Path

port, jars = sys.argv[1], Path(sys.argv[2])
version = re.search(r'^neoforge_version=(.+)$', Path('gradle.properties').read_text(), re.M).group(1)
server, data = Path('server'), Path('mods') / port / 'datapack/data'
BAD = re.compile(r"<--\[HERE\]|Unknown |Can't find |There is no |Could not find |Incorrect argument|Invalid |not loaded")
BROKEN = re.compile(r"Failed to load function|Couldn't (parse|load) (data|element|loot|tag)|Failed to parse .* from pack|Failed to load datapacks|Mod loading has failed")

def commands():
    yield 'forceload add -48 -48 79 79'
    for ns in sorted(p for p in data.iterdir() if p.is_dir()):
        def ids(kind, end='.json'): return [f'{ns.name}:{f.relative_to(ns / kind).with_suffix("")}' for f in sorted((ns / kind).rglob('*' + end))]
        yield from (f'schedule function {i} 100000s replace' for i in ids('function', '.mcfunction'))
        yield from (f'execute if predicate {i}' for i in ids('predicate'))
        yield from (f'loot spawn 0 200 0 loot {i}' for i in ids('loot_table'))
        yield from (f'place template {i} 0 100 0' for i in ids('structure', '.nbt'))
        yield from (f'locate structure {i}' for i in ids('worldgen/structure'))
        yield from (f'place feature {i} 0 100 0' for i in ids('worldgen/feature'))

server.mkdir(exist_ok=True); (server / 'mods').mkdir(exist_ok=True)
urllib.request.urlretrieve(f'https://maven.neoforged.net/releases/net/neoforged/neoforge/{version}/neoforge-{version}-installer.jar', server / 'installer.jar')
subprocess.run(['java', '-jar', 'installer.jar', '--installServer', '.'], cwd=server, check=True, stdout=subprocess.DEVNULL)
jar = next(jars.rglob(f'{port}-neoforge-*.jar'))
(server / 'mods' / jar.name).write_bytes(jar.read_bytes())
(server / 'eula.txt').write_text('eula=true\n')
(server / 'server.properties').write_text('online-mode=false\nlevel-seed=5\nview-distance=4\nmax-tick-time=-1\n')
game = subprocess.Popen(['java', '-Xmx3G', '@' + str(next((server / 'libraries').rglob('unix_args.txt')).relative_to(server)), 'nogui'],
                        cwd=server, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
lines = []
threading.Thread(target=lambda: [lines.append(l.rstrip()) for l in game.stdout], daemon=True).start()

def until(text, seconds, start=0):
    end = time.time() + seconds
    while time.time() < end:
        for i in range(start, len(lines)):
            if text in lines[i]: return i
        if game.poll() is not None: break
        time.sleep(.1)
    print('\n'.join(lines[-60:])); sys.exit(f'no "{text}" within {seconds} seconds')

def ask(command, n):
    start = len(lines)
    game.stdin.write(f'{command}\nsay answered {n}\n'); game.stdin.flush()
    end = until(f'answered {n}', 180, start)
    return [re.sub(r'^.*?\]: ', '', l) for l in lines[start:end]]

until('Done (', 400)
faults, asked = [], 0
for asked, command in enumerate(commands(), 1):
    answer = ask(command, asked)
    if command.startswith('locate structure') and 'Could not find' in ' '.join(answer): answer = ask('execute in minecraft:the_nether run ' + command, f'{asked} in the nether')
    if any(BAD.search(l) for l in answer): faults.append(f'{command}: {" / ".join(answer)}')
if port == 'better-lush-caves':   # it changes a biome the game already has, so look at one: grass grows down there only with the port
    x, y, z = map(int, re.search(r'\[(-?\d+), (-?\d+), (-?\d+)\]', ' '.join(ask('locate biome minecraft:lush_caves', 'where'))).groups())
    ask(f'forceload add {x - 48} {z - 48} {x + 47} {z + 47}', 'load'); time.sleep(20)
    grass = 0
    for dx in range(-48, 48, 32):
        for dz in range(-48, 48, 32):
            for ry in range(-60, 36, 32):
                got = re.search(r'filled (\d+)', ' '.join(ask(f'fill {x + dx} {ry} {z + dz} {x + dx + 31} {ry + 31} {z + dz + 31} glass replace grass_block', 'grass')))
                grass += int(got.group(1)) if got else 0
    print(f'{grass} blocks of grass in the lush caves at {x} {y} {z}')
    if not grass: faults.append('the lush caves are the ordinary ones')
if not asked: faults.append('nothing to ask for')
game.stdin.write('stop\n'); game.stdin.flush(); game.wait(120)
faults += [l for l in lines if BROKEN.search(l)]
print(f'{port} on NeoForge {version}: asked for {asked} things, {len(faults)} faults')
if faults: sys.exit('\n'.join(faults[:40]))
