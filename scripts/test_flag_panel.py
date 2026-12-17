"""ADB UI smoke test for the flag manager on an isolated Android test runtime.

Requires the module installed, onboarding completed, and English UI. Does not
change other preferences. A unique temporary override is removed in finally.
Run with --adb <executable> --serial <test-device>. Never use a production phone.
"""
import argparse
import re
import subprocess
import time
import uuid
import xml.etree.ElementTree as ET


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--adb', default='adb')
    parser.add_argument('--serial', required=True)
    parser.add_argument('--rotate', action='store_true', help='Also verify editor draft restoration through rotation')
    args = parser.parse_args()
    name = 'AaModsUiTest__' + uuid.uuid4().hex[:8]

    def adb(*command):
        return subprocess.check_output([args.adb, '-s', args.serial, *command], text=True, timeout=30)

    def snapshot():
        for attempt in range(4):
            path = '/sdcard/flags-ui-' + uuid.uuid4().hex + '.xml'
            try:
                result = adb('shell', 'uiautomator', 'dump', path)
                if 'dumped to:' in result:
                    return ET.fromstring(adb('shell', 'cat', path))
            finally:
                adb('shell', 'rm', '-f', path)
            time.sleep(.5)
        raise AssertionError('No fresh UI hierarchy after four attempts')

    def find(text=None, hint=None, timeout=12):
        deadline = time.monotonic() + timeout
        while time.monotonic() < deadline:
            for node in snapshot().iter('node'):
                if text is not None and node.get('text', '').casefold() == text.casefold():
                    return node
                if hint is not None and node.get('hint') == hint:
                    return node
            time.sleep(.2)
        raise AssertionError('UI element missing: ' + str(text or hint))

    def tap(node):
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', node.get('bounds')))
        assert x2 > x1 and y2 > y1
        adb('shell', 'input', 'tap', str((x1 + x2) // 2), str((y1 + y2) // 2))

    def click(text):
        tap(find(text=text))

    def enter(hint, text):
        tap(find(hint=hint))
        adb('shell', 'input', 'text', text)

    def open_panel():
        adb('shell', 'am', 'force-stop', 'uk.noammm.aamods')
        adb('shell', 'am', 'start', '-n', 'uk.noammm.aamods/.SettingsActivity')
        for _ in range(16):
            tree = snapshot()
            flags = [node for node in tree.iter('node') if node.get('text') == 'Flags']
            if flags:
                tap(flags[0]); find(text='Add flag'); return
            frame = next(tree.iter('node'))
            x1, y1, x2, y2 = map(int, re.findall(r'\d+', frame.get('bounds')))
            x = str((x1 + x2) // 2)
            adb('shell', 'input', 'swipe', x, str(int(y2 * .8)), x, str(int(y2 * .25)), '200')
        raise AssertionError('Flag settings row missing')

    created = False
    original_rotation = adb('shell', 'wm', 'user-rotation').strip()
    try:
        open_panel()
        click('Add flag')
        enter('Flag__name', name)
        adb('shell', 'input', 'keyevent', '4')
        click('Text'); click('Boolean')
        enter('Override value', 'true')
        adb('shell', 'input', 'keyevent', '4')  # dismiss IME
        if args.rotate:
            adb('shell', 'wm', 'user-rotation', 'lock', '1')
            find(text=name); find(text='true'); find(text='Save')
            adb('shell', 'wm', 'user-rotation', 'lock', '0')
            find(text=name); find(text='true')
            print('PASS editor draft restoration through landscape and portrait rotation')
        click('Save'); created = True
        click('All namespaces')
        click('AaModsUiTest')
        find(text=name + '\nEnabled: true')
        print('PASS namespace filtering')
        enter('Search names or saved values', name)
        adb('shell', 'input', 'keyevent', '4')
        click(name + '\nEnabled: true')
        click('Enabled')
        click('Save')
        find(text=name + '\nDisabled: true')
        print('PASS add, search, disable and retain value')
        open_panel()
        click('Saved overrides only')
        click(name + '\nDisabled: true')
        click('Enabled'); click('Cancel')
        find(text=name + '\nDisabled: true')
        print('PASS process restart persistence and Cancel without writes')
        click(name + '\nDisabled: true')
        click('Enabled'); click('Save')
        click(name + '\nEnabled: true')
        click('Remove'); created = False
        tree = snapshot()
        assert all(name not in node.get('text', '') for node in tree.iter('node'))
        print('PASS re-enable and removal')
    finally:
        if args.rotate:
            if original_rotation == 'free':
                adb('shell', 'wm', 'user-rotation', 'free')
            elif original_rotation.startswith('lock '):
                adb('shell', 'wm', 'user-rotation', 'lock', original_rotation.split()[-1])
        if created:
            open_panel(); click('Saved overrides only')
            tree = snapshot()
            for node in tree.iter('node'):
                if node.get('text', '').startswith(name + '\n'):
                    tap(node); click('Remove'); break


if __name__ == '__main__':
    main()
