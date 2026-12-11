"""Disconnect a local DHU at the native Connected transition; retain raw evidence.

Run only against a controlled rooted lab. Start the native developer service and
configure adb forwarding beforehand. This does not change module scope/settings.
"""
import argparse
import json
import queue
import subprocess
import threading
import time
from pathlib import Path

p = argparse.ArgumentParser(description=__doc__)
for name in ("adb", "dhu", "config", "serial", "prefix"):
    p.add_argument("--" + name, required=True)
a = p.parse_args()
base = Path(a.prefix)
suffixes = ("marker.txt", "dhu.txt", "native.txt", "events.json", "epoch.txt")
if any(Path(str(base) + "-" + s).exists() for s in suffixes):
    raise SystemExit("Refusing to overwrite retained evidence")


def adb(*args, check=True):
    return subprocess.run([a.adb, "-s", a.serial, *args], check=check,
                          stdout=subprocess.PIPE, stderr=subprocess.PIPE,
                          encoding="utf-8", errors="replace").stdout


def save(suffix, value):
    Path(str(base) + "-" + suffix).write_text(value, encoding="utf-8")


marker = adb("shell", "date", "+%s%3N").strip()
save("marker.txt", marker)
for _ in range(20):
    if ":5277" in adb("shell", "ss", "-ltn"):
        break
    time.sleep(1)
else:
    raise SystemExit("No native developer listener; no DHU attempted")
before = adb("shell", "pidof", "com.google.android.projection.gearhead:projection").strip()
log = subprocess.Popen([a.adb, "-s", a.serial, "logcat", "-T", "1", "-v", "epoch",
                        "CAR.SERVICE:I", "*:S"], stdout=subprocess.PIPE,
                       stderr=subprocess.STDOUT, encoding="utf-8", errors="replace")
dhu = None
q = queue.Queue()
streams = {"dhu": [], "native": []}


def read(proc, kind):
    for line in proc.stdout:
        q.put((kind, line))


event = None
try:
    dhu = subprocess.Popen([a.dhu, "-h", "-i", "hybrid", "-c", a.config],
                           stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                           stderr=subprocess.STDOUT, encoding="utf-8", errors="replace")
    for proc, kind in ((dhu, "dhu"), (log, "native")):
        threading.Thread(target=read, args=(proc, kind), daemon=True).start()
    deadline = time.monotonic() + 45
    while time.monotonic() < deadline:
        try:
            kind, line = q.get(timeout=.1)
        except queue.Empty:
            if dhu.poll() is not None:
                break
            continue
        streams[kind].append(line)
        if kind == "native" and "Car connection state changed: PREFLIGHT->CONNECTED" in line:
            # Ignore historical events; logcat -T 1 can include its last line.
            if float(line.split()[0]) * 1000 < int(marker):
                continue
            event = dict(trigger=line.strip(), deviceQuitEpochMillis=adb("shell", "date", "+%s%3N").strip())
            break
    if dhu.poll() is None:
        dhu.stdin.write("quit\n")
        dhu.stdin.flush()
        try:
            dhu.wait(timeout=10)
        except subprocess.TimeoutExpired:
            dhu.terminate()
            dhu.wait(timeout=5)
    time.sleep(3)
finally:
    if dhu is not None and dhu.poll() is None:
        dhu.terminate()
        dhu.wait(timeout=5)
    log.terminate()
    log.wait(timeout=5)
    while not q.empty():
        kind, line = q.get()
        streams[kind].append(line)
    for kind, lines in streams.items():
        save(kind + ".txt", "".join(lines))
    result = dict(beforePid=before,
                  afterPid=adb("shell", "pidof", "com.google.android.projection.gearhead:projection", check=False).strip(),
                  event=event, dhuExit=None if dhu is None else dhu.returncode)
    save("events.json", json.dumps(result, indent=2))
    save("epoch.txt", adb("shell", "logcat", "-b", "all", "-d", "-v", "epoch"))
print(json.dumps(result))
if event is None:
    raise SystemExit("Connected trigger was not observed; this is not a matched probe")
