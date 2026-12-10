"""Source-only contrast fixtures; no Pillow or proprietary image needed in CI."""
import importlib.util
from pathlib import Path
import unittest

spec = importlib.util.spec_from_file_location("rail_frame", Path(__file__).parents[1] / "test_rail_frame.py")
rail_frame = importlib.util.module_from_spec(spec)
spec.loader.exec_module(rail_frame)


class Frame:
    size = (100, 100)

    def __init__(self, pixel):
        self.pixel = pixel

    def getpixel(self, position):
        return self.pixel(*position)


class GlyphTests(unittest.TestCase):
    def check_frame(self, pixel):
        return rail_frame.assess_region(Frame(pixel), [0, 0, 100, 100])["passed"]

    def test_white_glyph_on_dark_rail(self):
        self.assertTrue(self.check_frame(lambda x, y: (240,) * 3 if 42 <= x <= 58 and 32 <= y <= 68 else (0,) * 3))

    def test_dark_glyph_on_selected_button(self):
        self.assertTrue(self.check_frame(lambda x, y: (0,) * 3 if 42 <= x <= 58 and 32 <= y <= 68 else (205, 205, 255)))

    def test_blank_dark_and_light_controls_fail(self):
        for color in [(0, 0, 0), (205, 205, 255), (255, 255, 255)]:
            self.assertFalse(self.check_frame(lambda x, y: color))

    def test_focus_ring_without_glyph_fails(self):
        self.assertFalse(self.check_frame(lambda x, y: (205, 205, 255) if 42 ** 2 <= (x - 50) ** 2 + (y - 50) ** 2 <= 49 ** 2 else (0, 0, 0)))

    def test_compression_noise_without_glyph_fails(self):
        self.assertFalse(self.check_frame(lambda x, y: ((x + y) % 12,) * 3))

    def test_single_bright_artifact_is_not_a_glyph(self):
        self.assertFalse(self.check_frame(lambda x, y: (255,) * 3 if x == 50 and y == 50 else (0,) * 3))

    def test_clipped_and_empty_regions_fail(self):
        for bounds in [[-1, 0, 100, 100], [0, 0, 101, 100], [50, 50, 50, 60]]:
            with self.assertRaises(ValueError):
                rail_frame.assess_region(Frame(lambda x, y: (0,) * 3), bounds)


if __name__ == "__main__":
    unittest.main()
