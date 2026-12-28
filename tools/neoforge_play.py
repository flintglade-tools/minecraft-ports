#!/usr/bin/env python3
"""Plays a port in a real NeoForge client: neoforge_play.py <port> <folder with the built jars>

The port's own test mod (src/neoforgeTest) does the playing and prints CHECK passed or CHECK failed."""
import json, os, re, shutil, signal, subprocess, sys, threading, urllib.parse, urllib.request
from pathlib import Path

port, jars = sys.argv[1], Path(sys.argv[2])
props = dict(l.split('=', 1) for l in Path('gradle.properties').read_text().splitlines() if '=' in l and not l.startswith('#'))
mods = Path('client/mods'); mods.mkdir(parents=True, exist_ok=True)
found = [p for p in jars.rglob(f'{port}-neoforge-*.jar')]
if len(found) != 2: sys.exit(f'expected the port and its test, found {found}')
for p in found: shutil.copy(p, mods)

def get(url): return urllib.request.urlopen(urllib.request.Request(url, headers={'User-Agent': 'flintglade-ports/1.0'}), timeout=60)
if 'cloth-config2' in json.loads(Path(f'mods/{port}/src/main/resources/fabric.mod.json').read_text())['depends']:
    want = urllib.parse.quote(json.dumps([props['minecraft_version']]))
    file = next(v['files'][0] for v in json.load(get(f'https://api.modrinth.com/v2/project/cloth-config/version?game_versions={want}')) if 'neoforge' in v['loaders'])
    (mods / file['filename']).write_bytes(get(file['url']).read())

Path('client/options.txt').write_text('onboardAccessibility:false\npauseOnLostFocus:false\ntutorialStep:none\nrenderDistance:4\nmaxFps:30\nsoundCategory_master:0.0\n')
run = subprocess.Popen(['xvfb-run', '-a', '-s', '-screen 0 1280x720x24 +extension GLX +render -noreset', 'portablemc', '--main-dir', 'launcher', 'start',
                        f"neoforge::{props['neoforge_version']}", '--mc-dir', 'client', '--username', 'Tester', '--resolution', '1280x720',
                        '--jvm-arg=-Drenderpearl.vulkan.allowcpudevice=true'],
                       stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, errors='replace', start_new_session=True)
stop = lambda: os.killpg(run.pid, signal.SIGKILL)
limit = threading.Timer(720, stop); limit.start()
passed = False; tail = []
try:
    for line in run.stdout:
        tail = (tail + [line.rstrip()])[-60:]
        if 'CHECK' in line: print(line.rstrip()[-300:], flush=True)
        if 'CHECK passed' in line: passed = True
        if re.search(r'CHECK (passed|failed)', line): break
    try: run.wait(60)
    except subprocess.TimeoutExpired: pass
finally:
    limit.cancel()
    try: stop()
    except ProcessLookupError: pass
if not passed:
    print('\n'.join(tail)); sys.exit(f'{port} did not pass on NeoForge')
print(f"{port} passed on NeoForge {props['neoforge_version']}")
