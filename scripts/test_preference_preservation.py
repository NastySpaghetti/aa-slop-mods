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
    parser.add_argument('--phone-control', choices=['normal', 'missing-ack', 'cancel-startup'], default='normal',
                        help='Isolated negative control: temporarily disable the module bridge, restoring its default state afterward')
    parser.add_argument('--cases', nargs='+', choices=['rotation', 'flags', 'phone', 'restart', 'process'],
                        default=['rotation', 'flags', 'phone', 'restart', 'process'])
    args = parser.parse_args()
    assert args.phone_control == 'normal' or 'phone' in args.cases
    repo = Path(__file__).resolve().parent.parent
    evidence = args.evidence_dir.resolve()
    assert args.serial.startswith('emulator-'), 'Refusing a physical-device fixture'
    assert not evidence.is_relative_to(repo), 'Raw evidence must stay outside Git'
    assert '/prefs/' + PACKAGE + '/' in args.prefs_file and args.prefs_file.endswith('/settings.xml')
    assert '..' not in args.prefs_file, 'Unexpected preference path'
    evidence.mkdir(parents=True, exist_ok=True)
    assert not (evidence / 'original.xml').exists(), 'Use a new evidence directory'

    def adb(*command, data=None, timeout=40):
        return subprocess.check_output([args.adb, '-s', args.serial, *command], input=data, timeout=timeout)

    assert adb('shell', 'getprop', 'ro.kernel.qemu').strip() == b'1', 'Not an emulator'
    assert b'uid=0' in adb('shell', 'id'), 'Run adb root in the isolated emulator first'

    def stop(timeout=40):
        # Stop the reporting host before its provider to avoid reopening a cache
        # during the controlled fixture write. No app data is cleared.
        failures = []
        for package in (AA, PACKAGE):
            try:
                adb('shell', 'am', 'force-stop', package, timeout=timeout)
            except (subprocess.SubprocessError, OSError) as error:
                failures.append(package + ': ' + type(error).__name__)
        if failures:
            raise RuntimeError('Test apps could not be stopped: ' + ', '.join(failures))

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
        adb('shell', 'input', '-d', '0', 'tap', str((x1+x2)//2), str((y1+y2)//2))

    def open_settings(fresh=False):
        # NEW_TASK alone can bring the task's current phone-screen surface to
        # front instead of Settings. Explicitly return to its existing activity.
        flags = ['-f', '0x10008000'] if fresh else ['--activity-clear-top']
        adb('shell', 'am', 'start', '-W', *flags, '-n', PACKAGE + '/.SettingsActivity')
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
    (evidence / 'original-rotation.txt').write_text(rotation + '\n', encoding='utf-8')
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
    bridge = PACKAGE + '/.AndroidAutoBridge'
    bridge_changed = False
    marker = 'PHONE_CONTROL_' + uuid.uuid4().hex

    def control_trace():
        log = adb('logcat', '-d', '-s', 'AAModsPhoneScreen:I', 'AAModsPreferenceTest:I', 'VectorLegacyBridge:I')
        text = log.decode('utf-8', errors='replace')
        assert marker in text, 'Fresh control marker missing; refusing stale failure evidence'
        return text.split(marker)[-1]

    try:
        # Settle the starting orientation while the app is stopped. Start a fresh
        # task only for the baseline: prior task state must not corrupt the
        # fixture before the transition under test. Later recreation stays real.
        adb('shell', 'wm', 'user-rotation', 'lock', '0')
        for _ in range(6):
            if hierarchy().get('rotation') == '0':
                break
            time.sleep(.5)
        else:
            raise AssertionError('Starting portrait orientation not observed')
        adb('shell', 'tee', args.prefs_file, data=data)
        if args.phone_control != 'normal':
            state = adb('shell', 'dumpsys', 'package', PACKAGE).decode('utf-8', errors='replace')
            (evidence / 'package-before.txt').write_text(state, encoding='utf-8')
            assert 'Package [' + PACKAGE + ']' in state, 'Missing package state'
            overrides = re.findall(r'(?m)^      (?:disabled|enabled)Components:\r?\n((?: {10}.+\r?\n)*)', state)
            assert 'AndroidAutoBridge' not in ''.join(overrides), 'Bridge has a pre-existing component override'
            bridge_changed = True
            adb('shell', 'pm', 'disable', '--user', '0', bridge)
        adb('shell', 'wm', 'user-rotation', 'lock', '0')
        open_settings(fresh=True)
        # A forced-landscape activity from the preceding trial can outlive am's
        # return. Observe portrait before counting a portrait-to-phone transition.
        adb('shell', 'wm', 'user-rotation', 'lock', '0')
        for _ in range(6):
            if hierarchy().get('rotation') == '0':
                break
            time.sleep(.5)
        else:
            raise AssertionError('Initial Settings portrait orientation not observed')
        check('initial-open')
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
                    if args.phone_control != 'normal':
                        adb('shell', 'log', '-t', 'AAModsPreferenceTest', marker)
                    tap(row); break
                bounds = list(map(int, re.findall(r'\d+', next(tree.iter('node')).get('bounds'))))
                adb('shell', 'input', '-d', '0', 'swipe', str(bounds[2]//2), str(int(bounds[3]*.8)),
                    str(bounds[2]//2), str(int(bounds[3]*.3)), '200')
            else:
                raise AssertionError('Phone projection row unavailable')
            time.sleep(5)
            check('phone-screen-open')
            if args.phone_control == 'missing-ack':
                deadline = time.monotonic() + 30
                while time.monotonic() < deadline:
                    if 'developer server startup failed: ACK' in control_trace():
                        break
                    time.sleep(.5)
                else:
                    raise AssertionError('No distinct missing-acknowledgement failure')
                (evidence / 'failure-screen.png').write_bytes(adb('exec-out', 'screencap', '-p'))
                check('missing-ack-failure')
                print('PASS missing acknowledgement reported separately from root authorization', flush=True)
            if args.phone_control == 'cancel-startup':
                open_settings()  # Destroy the pending phone-screen activity before its ACK deadline.
                check('cancel-pending-startup')
                time.sleep(23)
                trace = control_trace()
                assert 'phone screen teardown acknowledgement:' in trace, 'Negative control did not intercept acknowledgement'
                assert 'developer server startup failed:' not in trace, 'Cancelled startup emitted a late failure'
                check('after-cancel-deadline')
                print('PASS cancelled startup emits no late failure after the acknowledgement deadline', flush=True)
            if args.phone_control != 'normal':
                (evidence / 'control-log.txt').write_text(control_trace(), encoding='utf-8')
            adb('shell', 'input', '-d', '0', 'keyevent', '4')
            open_settings(); check('phone-screen-return')
        if 'restart' in args.cases:
            open_settings()
            button = next(n for n in hierarchy().iter('node') if n.get('resource-id') == PACKAGE + ':id/restart')
            tap(button); time.sleep(3); check('restart-button')
        if 'process' in args.cases:
            adb('shell', 'am', 'force-stop', PACKAGE)
            open_settings(); check('process-restart')
    finally:
        primary_error = sys.exc_info()[1]
        capture_failures = {}
        cleanup_failures = {}
        stopped = restored = rotation_restored = False
        bridge_restored = not bridge_changed
        try:
            try:
                (evidence / 'logcat.txt').write_bytes(adb('logcat', '-d', timeout=10))
            except (subprocess.SubprocessError, OSError) as error:
                capture_failures['logcat'] = type(error).__name__
            if not capture_failures:
                try:
                    ET.ElementTree(hierarchy()).write(evidence / 'final-ui.xml', encoding='utf-8')
                except (AssertionError, subprocess.SubprocessError, OSError) as error:
                    capture_failures['final-ui'] = type(error).__name__
        finally:
            # Evidence collection must never bypass restoration. If the runtime
            # is unavailable, retain original.xml and explicitly report pending
            # cleanup rather than writing into live preference caches.
            try:
                stop(timeout=10)
                stopped = True
            except Exception as error:
                cleanup_failures['stop'] = type(error).__name__
            if bridge_changed:
                try:
                    adb('shell', 'pm', 'default-state', '--user', '0', bridge, timeout=10)
                    bridge_restored = True
                except Exception as error:
                    cleanup_failures['bridge'] = type(error).__name__
            if stopped:
                try:
                    adb('shell', 'tee', args.prefs_file, data=original, timeout=10)
                    assert adb('shell', 'cat', args.prefs_file, timeout=10) == original, 'Fixture restoration failed'
                    restored = True
                except Exception as error:
                    cleanup_failures['preferences'] = type(error).__name__
            else:
                cleanup_failures['preferences'] = 'Deferred: test apps not confirmed stopped'
            try:
                if rotation == 'free':
                    adb('shell', 'wm', 'user-rotation', 'free', timeout=10)
                elif rotation.startswith('lock '):
                    adb('shell', 'wm', 'user-rotation', 'lock', rotation.split()[-1], timeout=10)
                else:
                    raise ValueError('Unrecognized original rotation policy')
                rotation_restored = True
            except Exception as error:
                cleanup_failures['rotation'] = type(error).__name__
            (evidence / 'cleanup-report.json').write_text(json.dumps({
                'casesFailed': primary_error is not None, 'captureFailures': capture_failures,
                'cleanupFailures': cleanup_failures, 'appsStopped': stopped,
                'preferencesRestored': restored, 'bridgeRestored': bridge_restored,
                'rotationRestored': rotation_restored,
            }, indent=2) + '\n', encoding='utf-8')
            if cleanup_failures:
                raise RuntimeError('Fixture cleanup incomplete; original.xml retained; see private cleanup-report.json') from primary_error
            print('Restored original isolated preferences and rotation policy', flush=True)
        if primary_error is None and 'logcat' in capture_failures:
            raise RuntimeError('Preferences restored, but runtime log capture incomplete')


if __name__ == '__main__':
    main()
