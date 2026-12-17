"""Mixed-preference regression on an isolated rooted emulator, never a phone.

Backs up/restores the module's actual Vector preference file. Raw evidence must
be outside the checkout. Tests preference preservation, not projection success.
Requires the module installed/enabled, completed onboarding and English UI.
"""
import argparse
import json
from pathlib import Path
import re
import subprocess
import sys
import time
import uuid
import xml.etree.ElementTree as ET

PACKAGE = 'uk.noammm.aamods'
AA = 'com.google.android.projection.gearhead'


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--adb', default='adb')
    parser.add_argument('--serial', required=True)
    parser.add_argument('--prefs-file', required=True)
    parser.add_argument('--evidence-dir', type=Path, required=True)
    parser.add_argument('--cases', nargs='+', choices=['rotation', 'flags', 'phone', 'restart', 'process'],
                        default=['rotation', 'flags', 'phone', 'restart', 'process'])
    args = parser.parse_args()
    repo = Path(__file__).resolve().parent.parent
    evidence = args.evidence_dir.resolve()
    assert args.serial.startswith('emulator-'), 'Refusing a physical-device fixture'
    assert not evidence.is_relative_to(repo), 'Raw evidence must stay outside Git'
    assert '/prefs/' + PACKAGE + '/' in args.prefs_file and args.prefs_file.endswith('/settings.xml')
    assert '..' not in args.prefs_file, 'Unexpected preference path'
    evidence.mkdir(parents=True, exist_ok=True)
    assert not (evidence / 'original.xml').exists(), 'Use a new evidence directory'

    def adb(*command, data=None):
        return subprocess.check_output([args.adb, '-s', args.serial, *command], input=data, timeout=40)

    assert adb('shell', 'getprop', 'ro.kernel.qemu').strip() == b'1', 'Not an emulator'
    assert b'uid=0' in adb('shell', 'id'), 'Run adb root in the isolated emulator first'

    def stop():
        # Stop the reporting host before its provider to avoid reopening a cache
        # during the controlled fixture write. No app data is cleared.
        adb('shell', 'am', 'force-stop', AA)
        adb('shell', 'am', 'force-stop', PACKAGE)

    def decode(data):
        result = {}
        for node in ET.fromstring(data):
            value = tuple(sorted(n.text or '' for n in node)) if node.tag == 'set' else (
                node.text or '' if node.tag == 'string' else node.get('value'))
            result[node.get('name')] = (node.tag, value)
        return result

    def hierarchy():
        for _ in range(4):
            path = '/sdcard/preferences-' + uuid.uuid4().hex + '.xml'
            try:
                if b'dumped to:' in adb('shell', 'uiautomator', 'dump', path):
                    return ET.fromstring(adb('shell', 'cat', path))
            finally:
                adb('shell', 'rm', '-f', path)
        raise AssertionError('No fresh UI hierarchy')

    def tap(node):
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', node.get('bounds')))
        assert x2 > x1 and y2 > y1
        adb('shell', 'input', 'tap', str((x1+x2)//2), str((y1+y2)//2))

    def open_settings():
        # NEW_TASK alone can bring the task's current phone-screen surface to
        # front instead of Settings. Explicitly return to its existing activity.
        adb('shell', 'am', 'start', '-W', '--activity-clear-top', '-n', PACKAGE + '/.SettingsActivity')
        deadline = time.monotonic() + 15
        while time.monotonic() < deadline:
            tree = hierarchy()
            if any(n.get('resource-id') == PACKAGE + ':id/restart' for n in tree.iter('node')):
                return
            time.sleep(.25)
        raise AssertionError('Settings did not expose its restart control after launch')

    def check(label):
        data = adb('shell', 'cat', args.prefs_file)
        (evidence / (label + '.xml')).write_bytes(data)
        observed = decode(data)
        changed = sorted(k for k in expected.keys() | observed.keys() if expected.get(k) != observed.get(k))
        assert not changed, label + ' changed preference keys: ' + ', '.join(changed)
        print('PASS ' + label + ': all mixed values and types preserved', flush=True)

    stop()
    original = adb('shell', 'cat', args.prefs_file)
    (evidence / 'original.xml').write_bytes(original)
    rotation = adb('shell', 'wm', 'user-rotation').decode().strip()
    root = ET.fromstring(original)
    fixture = {
        'no_lockouts': True, 'any_app_launcher': False, 'start_on_launcher': True,
        'recents': True, 'open_apps_layout': False, 'any_car_app': True,
        'no_forced_apps': False, 'ignore_aa_update': False, 'hide_news_weather': True,
        'mute_notifications': True, 'lighter': False, 'no_telemetry': True,
        'custom_tile': False, 'microg': False, 'phone_app_scale': 115,
        'pinned_apps': 'com.google.android.deskclock,com.android.chrome',
        'video_resolution': '480p', 'default_nav': 'com.google.android.apps.maps/com.google.android.maps.MapsActivity',
        'default_media': 'com.google.android.apps.youtube.music/com.google.android.apps.youtube.music.mediabrowser.MusicBrowserService',
        'custom_tile_url': 'https://example.test/preference-sentinel?x=1&y=two',
        'flags': 'AaModsRegression__sentinel=true', 'regression_unknown_text': 'untouched <>& text',
    }
    for node in list(root):
        if node.get('name') in fixture:
            root.remove(node)
    for key, value in fixture.items():
        if isinstance(value, bool):
            ET.SubElement(root, 'boolean', name=key, value=str(value).lower())
        elif isinstance(value, int):
            ET.SubElement(root, 'int', name=key, value=str(value))
        else:
            ET.SubElement(root, 'string', name=key).text = value
    data = ET.tostring(root, encoding='utf-8', xml_declaration=True)
    expected = decode(data)
    (evidence / 'expected.xml').write_bytes(data)
    try:
        adb('shell', 'tee', args.prefs_file, data=data)
        adb('shell', 'wm', 'user-rotation', 'lock', '0')
        open_settings(); check('initial-open')
        if 'rotation' in args.cases:
            for orientation in ('1', '0'):
                adb('shell', 'wm', 'user-rotation', 'lock', orientation)
                assert hierarchy().get('rotation') == orientation, 'Orientation not observed'
                check('rotation-' + orientation)
        if 'flags' in args.cases:
            subprocess.run([sys.executable, str(repo / 'scripts/test_flag_panel.py'),
                            '--adb', args.adb, '--serial', args.serial, '--rotate'], check=True)
            check('flag-edit-lifecycle')
        if 'phone' in args.cases:
            open_settings()
            for _ in range(25):
                tree = hierarchy()
                row = next((n for n in tree.iter('node') if n.get('text') == 'Car screen on this phone'), None)
                if row is not None:
                    tap(row); break
                bounds = list(map(int, re.findall(r'\d+', next(tree.iter('node')).get('bounds'))))
                adb('shell', 'input', 'swipe', str(bounds[2]//2), str(int(bounds[3]*.8)),
                    str(bounds[2]//2), str(int(bounds[3]*.3)), '200')
            else:
                raise AssertionError('Phone projection row unavailable')
            time.sleep(5)
            check('phone-screen-open')
            adb('shell', 'input', 'keyevent', '4')
            open_settings(); check('phone-screen-return')
        if 'restart' in args.cases:
            open_settings()
            button = next(n for n in hierarchy().iter('node') if n.get('resource-id') == PACKAGE + ':id/restart')
            tap(button); time.sleep(3); check('restart-button')
        if 'process' in args.cases:
            adb('shell', 'am', 'force-stop', PACKAGE)
            open_settings(); check('process-restart')
    finally:
        (evidence / 'logcat.txt').write_bytes(adb('logcat', '-d'))
        try:
            ET.ElementTree(hierarchy()).write(evidence / 'final-ui.xml', encoding='utf-8')
        except (AssertionError, subprocess.SubprocessError):
            pass
        stop()
        adb('shell', 'tee', args.prefs_file, data=original)
        assert adb('shell', 'cat', args.prefs_file) == original, 'Fixture restoration failed'
        if rotation == 'free':
            adb('shell', 'wm', 'user-rotation', 'free')
        elif rotation.startswith('lock '):
            adb('shell', 'wm', 'user-rotation', 'lock', rotation.split()[-1])
        print('Restored original isolated preferences and rotation policy', flush=True)


if __name__ == '__main__':
    main()
