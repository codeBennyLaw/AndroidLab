"""Check a foreground Debug lesson using real system input; save evidence on the host.

Requires Pillow. Open the lesson first, then run:
python tools/verify_predictive_back.py --serial SERIAL --output tmp/back-check
No APK installation, app-data reset, or device-side files are used.
"""

import argparse
import io
import json
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

from PIL import Image, ImageChops


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--adb', default='adb')
    parser.add_argument('--serial', required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=True)
    package = 'com.example.androidlab.debug'

    def adb(*command):
        return subprocess.check_output([args.adb, '-s', args.serial, *command])

    def tree():
        raw = adb('exec-out', 'uiautomator', 'dump', '/proc/self/fd/1').decode('utf-8')
        root = ET.fromstring(raw[raw.index('<?xml'):raw.index('</hierarchy>') + 12])
        assert any(n.get('package') == package for n in root.iter('node')), 'Debug app must be foreground'
        return root

    def text(root):
        return [n.get('text') for n in root.iter('node') if n.get('text')]

    before_tree = tree()
    assert any(n.get('content-desc') == '返回' for n in before_tree.iter('node')), 'Open a lesson first'
    before_text = text(before_tree)

    def shot(name):
        data = adb('exec-out', 'screencap', '-p')
        (args.output / (name + '.png')).write_bytes(data)
        return Image.open(io.BytesIO(data)).convert('RGB')

    baseline = shot('before')
    width, height = baseline.size
    # Exclude system bars and the edge arrow: a changing arrow alone is not a page preview.
    center = (width // 4, height // 4, width * 3 // 4, height * 3 // 4)
    results = []
    for edge in ('left', 'right'):
        start = 1 if edge == 'left' else width - 2
        direction = 1 if edge == 'left' else -1
        y = str(height // 2)

        def event(kind, fraction):
            adb('shell', 'input', 'touchscreen', 'motionevent', kind,
                str(round(start + direction * width * fraction)), y)

        event('DOWN', 0)
        try:
            for fraction in (.02, .06, .12, .2, .3, .45, .65):
                event('MOVE', fraction)
                time.sleep(.06)
            held = shot(edge + '-held')
            changed = ImageChops.difference(baseline.crop(center), held.crop(center)).getbbox()
            assert changed is not None, 'Lesson content did not change during the held gesture'
        finally:
            # Always release the synthetic pointer, including on capture/assertion errors.
            try:
                for fraction in (.4, .2, .05, 0):
                    event('MOVE', fraction)
            finally:
                event('UP', 0)
        time.sleep(.8)
        after_tree = tree()
        assert text(after_tree) == before_text, 'Cancellation changed lesson content or learning step'
        restored = shot(edge + '-cancelled')
        assert ImageChops.difference(baseline.crop(center), restored.crop(center)).getbbox() is None, \
            'Cancelled preview did not restore the center of the lesson'
        results.append({'edge': edge, 'preview_changes_content': True, 'cancel_restores_content': True})

    # Commit only after both cancellation checks; the system must return to the app home.
    start, direction = 1, 1
    event('DOWN', 0)
    try:
        for fraction in (.02, .08, .2, .4, .65):
            event('MOVE', fraction)
    finally:
        event('UP', .65)
    time.sleep(.8)
    home = tree()
    assert all(label in text(home) for label in ('学习路线', '实验室', '我的')), 'Home tabs missing after commit'
    assert not any(n.get('content-desc') == '返回' for n in home.iter('node')), 'Lesson still open after commit'
    shot('committed-home')
    report = {'serial': args.serial, 'package': package, 'input': 'adb touchscreen motionevent',
              'cancellation': results, 'commit_returns_home': True,
              'limitation': 'Injected input does not establish physical finger gesture behavior.'}
    (args.output / 'result.json').write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding='utf-8')
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == '__main__':
    main()
