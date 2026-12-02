"""Run against the isolated messageReturnQa APK (never the signed-in forum app)."""
import argparse
import json
import os
import re
import subprocess
import time
from pathlib import Path
from xml.etree import ElementTree

p = argparse.ArgumentParser()
p.add_argument('serial'); p.add_argument('output', type=Path)
p.add_argument('--observe-baseline', action='store_true')
args = p.parse_args(); args.output.mkdir(parents=True, exist_ok=True)
pkg = 'org.linuxdo.android.enhanced.messagereturnqa'
adb = os.environ.get('ADB', 'adb')
events = {}
dumpfile = '/data/local/tmp/linuxdo-message-return.xml'

def dev(*args_):
    return subprocess.check_output([adb, '-s', args.serial, *map(str, args_)], timeout=35)

def snap(label):
    for attempt in range(3):
        dev('shell', 'rm', '-f', dumpfile)
        try:
            dev('shell', 'uiautomator', 'dump', dumpfile)
            break
        except subprocess.CalledProcessError as error:
            # Some MuMu images crash in the dumper's shutdown thread after writing the complete XML.
            if error.returncode == 139 and b'dumped to:' in error.output: break
            if attempt == 2: raise
            time.sleep(.5)
    xml = dev('exec-out', 'cat', dumpfile)
    root = ElementTree.fromstring(xml)
    assert any(n.get('package') == pkg for n in root.iter('node')), 'fixture is not foreground'
    (args.output / (label + '.xml')).write_bytes(xml)
    return root

def named(ui, name):
    return next(n for n in ui.iter('node') if n.get('package') == pkg and n.get('text') == name)

def bounds(node): return tuple(map(int, re.findall(r'-?\d+', node.attrib['bounds'])))

def tap(ui, text):
    l,t,r,b = bounds(named(ui,text)); dev('shell','input','tap',(l+r)//2,(t+b)//2)

def list_bounds(ui):
    return bounds(next(n for n in ui.iter('node') if n.get('scrollable') == 'true' and any(k.get('text','').startswith('Title ') for k in n.iter('node'))))

def titles(ui):
    top = list_bounds(ui)[1]
    return {n.get('text'):bounds(n)[1]-top for n in ui.iter('node') if n.get('text','').startswith('Title ')}

def check(name, ok, **details):
    events[name] = dict(passed=ok, **details); print(name, events[name], flush=True)

def start(): dev('shell','am','start','-S','-W','-n',pkg+'/localqa.MessageReturnActivity')

def swipe(ui, fraction, duration):
    l,t,r,b = list_bounds(ui); x=(l+r)//2; y=t+int((b-t)*.75)
    dev('shell','input','swipe',x,y,x,y-int((b-t)*fraction),duration)

try:
    start(); ui = snap('initial'); full = titles(ui)['Title 1']; header = list_bounds(ui)[1]
    if not args.observe_baseline:
        original_bounds = bounds(named(ui, 'Award notice'))
        tap(ui, 'Award notice')
        dialog = snap('badge-open')
        contents = ' '.join(n.get('text', '') for n in dialog.iter('node'))
        check('badge_explanation_and_grant', all(t in contents for t in (
            'Fixture medal', 'Short description', 'First condition', 'Second condition',
            '可用作头衔', '可多次获得', '已获得 2 次', '2026-12-01', '全站已授予 9 次')))
        tap(dialog, '我知道了')
        ui = snap('badge-dismissed')
        check('badge_returns_in_place', bounds(named(ui, 'Award notice')) == original_bounds)
        tap(ui, 'Award notice')
        named(snap('badge-reopened'), 'Fixture medal')
        dev('shell', 'input', 'keyevent', '4')
        ui = snap('badge-back')
        check('read_badge_can_reopen', bounds(named(ui, 'Award notice')) == original_bounds)
    swipe(ui,.041,850); ui = snap('near-away'); near = titles(ui)
    assert 'Title 1' in near and near['Title 1'] < full-3, (near,full)
    tap(ui,'Details 1'); ui=snap('first-topic'); named(ui,'Detail 1')
    dev('shell','input','keyevent','4'); ui=snap('first-back'); first = titles(ui)
    check('read_first_row_returns_fully_visible', first.get('Title 1') == full and list_bounds(ui)[1] == header,
          clean=full, before=near['Title 1'], returned=first.get('Title 1'), listTop=list_bounds(ui)[1])
    tap(ui,'Title 1'); ui=snap('already-read'); tap(ui,'Insert four'); ui=snap('while-away'); tap(ui,'Back to list'); ui=snap('with-new')
    check('new_head_fully_visible',titles(ui).get('Title -4') == full and list_bounds(ui)[1] == header, returned=titles(ui).get('Title -4'))

    # Use a non-default notification filter, so the re-created screen must retain both filter and viewport.
    tap(ui,'回复'); ui=snap('filter'); swipe(ui,.54,720); ui=snap('history'); before=titles(ui)
    anchor=next(k for k,v in before.items() if 40 < v < 650)
    assert int(anchor.split()[1]) > 1, (anchor,before)
    tap(ui,anchor); ui=snap('from-history'); tap(ui,'Insert four'); ui=snap('history-insert'); tap(ui,'Nested topic'); ui=snap('nested'); named(ui,'Detail 999')
    dev('shell','input','keyevent','4'); ui=snap('nested-back'); named(ui,'Detail '+anchor.split()[1]); tap(ui,'Back to list'); ui=snap('history-back')
    returned=titles(ui); check('history_row_and_offset_after_two_levels',returned.get(anchor)==before[anchor] and list_bounds(ui)[1]==header,
                               anchor=anchor, before=before[anchor], returned=returned.get(anchor), listTop=list_bounds(ui)[1])
    tap(ui,'全部'); ui=snap('switch-filter'); check('explicit_filter_still_resets',titles(ui).get('Title -8')==full,returned=titles(ui).get('Title -8'))
    pid=dev('shell','pidof',pkg).decode().strip()
    logs=dev('logcat','--pid',pid,'-d','-s','MessageReturnQa:I')
    counts=re.findall(rb'refresh=(\d+)',logs)
    check('return_does_not_reload_page_one',bool(counts) and int(counts[-1])==1,refreshes=int(counts[-1]) if counts else None)
finally:
    (args.output/'result.json').write_text(json.dumps(events,indent=2)+'\n',encoding='utf8')
    dev('shell','rm','-f',dumpfile)
if not args.observe_baseline and not all(v['passed'] for v in events.values()): raise SystemExit(1)
