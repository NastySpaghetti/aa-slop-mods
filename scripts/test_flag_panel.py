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
from pathlib import Path


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--adb', default='adb')
    parser.add_argument('--serial', required=True)
    parser.add_argument('--rotate', action='store_true', help='Also verify editor draft restoration through rotation')
    parser.add_argument('--draft-only', action='store_true', help='Check draft selection and rotation, cancel without saving')
    parser.add_argument('--validation-only', action='store_true', help='Reject malformed names, unset Booleans and invalid numeric values without saving')
    parser.add_argument('--raw-only', action='store_true', help='Test advanced raw Save/Cancel using an empty isolated flag fixture')
    parser.add_argument('--search-keyboard-capture', metavar='PNG', help='Check a discovered search result above the keyboard and retain a screenshot')
    parser.add_argument('--keyboard-capture', metavar='PNG', help='Capture the editor with IME visible for visual layout review; cancel without saving')
    args = parser.parse_args()
    name = 'AaModsUiTest__' + uuid.uuid4().hex[:8]

    def adb(*command):
        return subprocess.check_output([args.adb, '-s', args.serial, *command],
                                       text=True, encoding='utf-8', errors='replace', timeout=30)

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

    def find(text=None, hint=None, desc=None, resource_id=None, timeout=12):
        deadline = time.monotonic() + timeout
        while time.monotonic() < deadline:
            for node in snapshot().iter('node'):
                if resource_id is not None and node.get('resource-id') == 'uk.noammm.aamods:id/' + resource_id:
                    return node
                if desc is not None and node.get('content-desc') == desc:
                    return node
                if text is not None and node.get('text', '').casefold() == text.casefold():
                    return node
                if hint is not None and node.get('hint') == hint:
                    return node
            time.sleep(.2)
        raise AssertionError('UI element missing: ' + str(text or hint or desc or resource_id))

    def tap(node):
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', node.get('bounds')))
        assert x2 > x1 and y2 > y1
        adb('shell', 'input', 'tap', str((x1 + x2) // 2), str((y1 + y2) // 2))

    def click(text):
        tap(find(text=text))

    def enter(hint, text):
        ids = {'Flag__name': 'flag_name', 'Override value': 'flag_value', 'Search names or saved values': 'flag_search'}
        tap(find(resource_id=ids[hint]))
        adb('shell', 'input', 'text', text)

    def hide_keyboard():
        state = adb('shell', 'dumpsys', 'input_method')
        # The IME service can retain mIsInputViewShown=true while its window is
        # hidden. Use the manager's current visibility, not that cached flag.
        if re.search(r'^\s*mInputShown=true\b', state, re.MULTILINE):
            adb('shell', 'input', 'keyevent', '4')

    def editor_text(text, bottom):
        for _ in range(6):
            tree = snapshot()
            found = [n for n in tree.iter('node') if n.get('text') == text]
            if found:
                return found[0]
            scrolls = [n for n in tree.iter('node') if n.get('class') == 'android.widget.ScrollView' and n.get('scrollable') == 'true']
            assert scrolls, 'Editor text unavailable and no scrollable form: ' + text
            x1, y1, x2, y2 = map(int, re.findall(r'\d+', scrolls[0].get('bounds')))
            x = str((x1 + x2) // 2)
            low, high = str(int(y1 + (y2-y1)*.85)), str(int(y1 + (y2-y1)*.15))
            adb('shell', 'input', 'swipe', x, low if bottom else high, x, high if bottom else low, '200')
        raise AssertionError('Editor text not reachable by scrolling: ' + text)

    def capture_keyboard(png_path, target, extract=False):
        state = adb('shell', 'dumpsys', 'input_method')
        assert re.search(r'^\s*mInputShown=true\b', state, re.MULTILINE), 'IME not shown; keyboard layout was not exercised'
        window_dump = adb('shell', 'dumpsys', 'window', '-a', 'windows')
        Path(png_path + '.window.txt').write_text(window_dump, encoding='utf-8')
        guest = '/sdcard/flags-keyboard-' + uuid.uuid4().hex + '.png'
        try:
            adb('shell', 'screencap', '-p', guest)
            adb('pull', guest, png_path)
        finally:
            adb('shell', 'rm', '-f', guest)
        ime_blocks = [block for block in re.split(r'\n\s*Window #\d+ ', window_dump)
                      if 'InputMethod}' in block.split('\n')[0] and 'isOnScreen=true' in block]
        assert len(ime_blocks) == 1, 'Cannot establish one visible IME window'
        ime_frame = re.search(r'\bframe=\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]', ime_blocks[0])
        ime_content = re.search(r'mGivenContentInsets=\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]', ime_blocks[0])
        assert ime_frame and ime_content, 'IME geometry unavailable; review PNG before accepting'
        ime_top = int(ime_frame[2]) + int(ime_content[2])
        if extract:
            assert re.search(r'\bmIsFullscreen=true\b', state), 'Native full-screen input was not observed'
            assert not re.search(r'\bmExtractViewHidden=true\b', state), 'Native extract editor is hidden'
            print('Captured native full-screen input; verify editable draft in PNG')
            return
        left, top, right, bottom = map(int, re.findall(r'\d+', target.get('bounds')))
        assert right > left and bottom > top and bottom <= ime_top, 'Target overlaps the actual keyboard window'
        print('PASS target above actual IME content; PNG retained for visual review')

    def open_panel():
        adb('shell', 'am', 'force-stop', 'uk.noammm.aamods')
        adb('shell', 'am', 'start', '-n', 'uk.noammm.aamods/.SettingsActivity')
        for _ in range(32):
            tree = snapshot()
            flags = [node for node in tree.iter('node') if node.get('text') == 'Flags' or
                     node.get('text', '').startswith('Search installed flags, add custom overrides')]
            if flags:
                tap(flags[0]); find(text='Add flag'); return
            frame = next(tree.iter('node'))
            x1, y1, x2, y2 = map(int, re.findall(r'\d+', frame.get('bounds')))
            x = str((x1 + x2) // 2)
            adb('shell', 'input', 'swipe', x, str(int(y2 * .8)), x, str(int(y2 * .25)), '200')
        raise AssertionError('Flag settings row missing')

    if args.search_keyboard_capture:
        open_panel()
        try:
            enter('Search names or saved values', 'Cradle')
            target = None
            for _ in range(6):
                rows = [n for n in snapshot().iter('node') if n.get('text', '').startswith('Cradle') and '\n' in n.get('text', '')]
                if rows:
                    target = rows[0]; break
            assert target is not None, 'No discovered search result visible with keyboard open'
            capture_keyboard(args.search_keyboard_capture, target)
        finally:
            hide_keyboard()
        return

    if args.keyboard_capture:
        keyboard_rotation = adb('shell', 'wm', 'user-rotation').strip()
        opened = False
        try:
            open_panel(); click('Add flag'); opened = True
            hide_keyboard()
            if args.rotate:
                # Rotate the active app: the launcher can force portrait if the
                # policy is changed before launching the settings activity.
                adb('shell', 'wm', 'user-rotation', 'lock', '0')
                adb('shell', 'wm', 'user-rotation', 'lock', '1')
                for _ in range(6):
                    if snapshot().get('rotation') == '1': break
                else: raise AssertionError('Landscape rotation was not observed')
                hide_keyboard()
            tap(editor_text('Override value', bottom=True))
            time.sleep(.5)
            ime_state = adb('shell', 'dumpsys', 'input_method')
            extract = bool(re.search(r'\bmIsFullscreen=true\b', ime_state))
            if extract:
                adb('shell', 'input', 'text', 'KeyboardDraft')
                capture_keyboard(args.keyboard_capture, None, extract=True)
                hide_keyboard()
                editor_text('KeyboardDraft', bottom=True)
                find(text='Save')
                print('PASS native full-screen editing retains draft and returns to Save/Cancel')
            else:
                capture_keyboard(args.keyboard_capture, find(text='Save'))
        finally:
            try:
                if opened:
                    hide_keyboard(); click('Cancel')
            finally:
                if args.rotate:
                    if keyboard_rotation == 'free': adb('shell', 'wm', 'user-rotation', 'free')
                    elif keyboard_rotation.startswith('lock '): adb('shell', 'wm', 'user-rotation', 'lock', keyboard_rotation.split()[-1])
        return

    if args.validation_only:
        open_panel()
        click('Add flag'); enter('Flag__name', 'bad=name'); hide_keyboard(); click('Save')
        find(text='Use a name without spaces, # or = (maximum 512 characters)')
        print('PASS invalid name has an inline error and is not saved')
        hide_keyboard(); click('Cancel')
        click('Add flag'); enter('Flag__name', name); hide_keyboard()
        click('Text'); click('Boolean')
        editor_text('Choose true or false', bottom=True)
        assert find(text='Save').get('enabled') == 'false', 'Unset Boolean can be saved'
        print('PASS unset Boolean cannot be saved')
        click('Cancel')
        for kind, invalid in [('Integer', '9223372036854775808'), ('Decimal', 'NaN')]:
            click('Add flag'); enter('Flag__name', name); hide_keyboard()
            click('Text'); click(kind)
            enter('Override value', invalid); hide_keyboard(); click('Save')
            find(text='Invalid ' + kind + ' value')
            print('PASS invalid ' + kind + ' has an inline error and is not saved')
            hide_keyboard(); click('Cancel')
        print('PASS invalid name, unset Boolean, integer overflow and non-finite decimal rejected in UI')
        return

    if args.raw_only:
        created_raw = False
        def raw_text():
            node = find(resource_id='flag_value')
            # UIAutomator exposes an empty EditText's hint as its text.
            return '' if node.get('text') == node.get('hint') else node.get('text', '')
        try:
            open_panel(); click('Advanced')
            original = raw_text()
            assert not original.strip(), 'Raw save smoke requires an empty isolated flag fixture; no changes made'
            enter('Override value', name + '=true'); hide_keyboard(); click('Cancel')
            click('Advanced')
            assert raw_text() == original, 'Cancel changed raw overrides'
            enter('Override value', name + '=true'); hide_keyboard(); click('Save'); created_raw = True
            click('Saved only'); click(name + '\nEnabled: true'); click('Remove'); created_raw = False
            print('PASS advanced raw Cancel, Save, saved-entry visibility and removal')
        finally:
            if created_raw:
                open_panel(); click('Saved only'); click(name + '\nEnabled: true'); click('Remove')
        return

    created = False
    original_rotation = adb('shell', 'wm', 'user-rotation').strip()
    try:
        open_panel()
        click('Add flag')
        enter('Flag__name', name)
        hide_keyboard()
        click('Text'); click('Boolean')
        tap(editor_text('Choose true or false', bottom=True)); click('true')
        editor_text('true', bottom=True)
        assert find(text='Save').get('enabled') == 'true', 'Boolean selection not committed before rotation'
        if args.rotate:
            adb('shell', 'wm', 'user-rotation', 'lock', '1')
            for _ in range(6):
                save_button = find(text='Save')
                if save_button.get('enabled') == 'true': break
                time.sleep(.5)
            assert save_button.get('enabled') == 'true', 'Save unavailable in landscape'
            editor_text(name, bottom=False); editor_text('true', bottom=True)
            assert snapshot().get('rotation') == '1', 'Landscape rotation was not observed'
            adb('shell', 'wm', 'user-rotation', 'lock', '0')
            editor_text(name, bottom=False); editor_text('true', bottom=True)
            assert snapshot().get('rotation') == '0', 'Portrait rotation was not observed'
            print('PASS editor draft restoration through landscape and portrait rotation')
        if args.draft_only:
            click('Cancel')
            panel = snapshot()
            assert not any('Scanning installed Android Auto' in n.get('text', '') for n in panel.iter('node')), 'Cached catalogue remained scanning after rotation'
            assert any(re.search(r'\d+ results · \d+ saved · [1-9]\d* discovered', n.get('text', '')) for n in panel.iter('node')), 'Restored catalogue results missing'
            print('PASS Boolean selection and draft-only cancellation')
            return
        click('Save'); created = True
        click('All namespaces')
        click('AaModsUiTest')
        find(text=name + '\nEnabled: true')
        print('PASS namespace filtering')
        enter('Search names or saved values', name)
        hide_keyboard()
        click(name + '\nEnabled: true')
        click('Enabled')
        click('Save')
        find(text=name + '\nDisabled: true')
        print('PASS add, search, disable and retain value')
        open_panel()
        click('Saved only')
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
            open_panel(); click('Saved only')
            tree = snapshot()
            for node in tree.iter('node'):
                if node.get('text', '').startswith(name + '\n'):
                    tap(node); click('Remove'); break


if __name__ == '__main__':
    main()
