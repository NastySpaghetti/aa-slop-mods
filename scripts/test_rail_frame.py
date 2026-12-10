"""Check glyph contrast inside measured rail controls, independently of view bounds.

This detects blank glyphs, not icon identity or pixel-perfect layout. Keep visual
review and the geometry/controller gates. Pillow is needed only for PNG input.
"""
import argparse
import json
from pathlib import Path
from statistics import median


def assess_region(image, bounds):
    left, top, right, bottom = bounds
    width, height = right - left, bottom - top
    if width <= 0 or height <= 0 or left < 0 or top < 0 or right > image.size[0] or bottom > image.size[1]:
        raise ValueError("Control bounds are empty or outside the frame")
    # Exclude the native focus ring. Its presence must not pass a missing glyph.
    inset_x, inset_y = max(1, width // 4), max(1, height // 4)
    x0, y0, x1, y1 = left + inset_x, top + inset_y, right - inset_x, bottom - inset_y
    if x1 <= x0 or y1 <= y0:
        raise ValueError("Control is too small to inspect")
    border = [image.getpixel((x, y))[:3] for x in range(x0, x1) for y in (y0, y1 - 1)]
    border += [image.getpixel((x, y))[:3] for y in range(y0, y1) for x in (x0, x1 - 1)]
    background = [median(pixel[channel] for pixel in border) for channel in range(3)]
    foreground = [(x, y) for x in range(x0, x1) for y in range(y0, y1)
                  if max(abs(image.getpixel((x, y))[c] - background[c]) for c in range(3)) >= 70]
    fraction = len(foreground) / ((x1 - x0) * (y1 - y0))
    span_x = max((x for x, _ in foreground), default=0) - min((x for x, _ in foreground), default=0)
    span_y = max((y for _, y in foreground), default=0) - min((y for _, y in foreground), default=0)
    passed = fraction >= 0.02 and span_x >= width * 0.08 and span_y >= height * 0.08
    return {"passed": passed, "contrastFraction": round(fraction, 4), "span": [span_x, span_y], "bounds": bounds}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--frame", type=Path, required=True)
    parser.add_argument("--controls", type=Path, required=True,
                        help="JSON mapping launcher/recents/microphone to measured [left,top,right,bottom] frame pixels")
    args = parser.parse_args()
    from PIL import Image
    controls = json.loads(args.controls.read_text(encoding="utf-8-sig"))
    if set(controls) != {"launcher", "recents", "microphone"}:
        parser.error("Require all three named controls")
    with Image.open(args.frame) as source:
        image = source.convert("RGB")
        results = {name: assess_region(image, bounds) for name, bounds in controls.items()}
    print(json.dumps({"frame": str(args.frame), "controls": results}, indent=2))
    return 0 if all(result["passed"] for result in results.values()) else 1


if __name__ == "__main__":
    raise SystemExit(main())
