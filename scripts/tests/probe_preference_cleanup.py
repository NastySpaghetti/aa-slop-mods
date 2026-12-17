"""Live isolated-emulator check: failed log capture cannot bypass fixture restoration.

Uses the real lifecycle harness and app UI, injecting only its final logcat
observation failure. Requires the same --adb, --serial, --prefs-file and new
private --evidence-dir arguments as test_preference_preservation.py.
"""
import argparse
import json
from pathlib import Path
import runpy
import subprocess
import sys
from unittest.mock import patch


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--adb', default='adb')
    parser.add_argument('--serial', required=True)
    parser.add_argument('--prefs-file', required=True)
    parser.add_argument('--evidence-dir', type=Path, required=True)
    args = parser.parse_args()
    assert args.serial.startswith('emulator-'), 'Refusing a physical-device fixture'
    adb = [args.adb, '-s', args.serial]
    assert subprocess.check_output(adb + ['shell', 'getprop', 'ro.kernel.qemu'], timeout=10).strip() == b'1'
    assert '/prefs/uk.noammm.aamods/' in args.prefs_file and args.prefs_file.endswith('/settings.xml')
    assert '..' not in args.prefs_file
    original = subprocess.check_output(adb + ['shell', 'cat', args.prefs_file], timeout=10)
    real_check_output = subprocess.check_output

    def injected(command, *positional, **keywords):
        if list(command)[-2:] == ['logcat', '-d']:
            raise subprocess.TimeoutExpired(command, 10)
        return real_check_output(command, *positional, **keywords)

    harness = Path(__file__).resolve().parents[1] / 'test_preference_preservation.py'
    previous_argv = sys.argv
    sys.argv = [str(harness), '--adb', args.adb, '--serial', args.serial,
                '--prefs-file', args.prefs_file, '--evidence-dir', str(args.evidence_dir), '--cases', 'process']
    try:
        try:
            with patch('subprocess.check_output', side_effect=injected):
                runpy.run_path(str(harness), run_name='__main__')
        except RuntimeError as error:
            assert str(error) == 'Preferences restored, but runtime log capture incomplete'
        else:
            raise AssertionError('Injected evidence failure was not reported')
    finally:
        sys.argv = previous_argv
    report = json.loads((args.evidence_dir / 'cleanup-report.json').read_text(encoding='utf-8'))
    assert report['preferencesRestored'] and report['rotationRestored'] and report['appsStopped']
    assert report['captureFailures'] == {'logcat': 'TimeoutExpired'} and not report['cleanupFailures']
    assert subprocess.check_output(adb + ['shell', 'cat', args.prefs_file], timeout=10) == original
    print('PASS logcat timeout reported and original preferences restored byte for byte', flush=True)


if __name__ == '__main__':
    main()
