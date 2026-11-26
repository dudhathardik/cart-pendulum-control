"""Regression against stored outputs captured from the four original C variants.

The originals are not needed to run these tests and are not duplicated here.
"""
import csv
import ctypes
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
FIRMWARE = ROOT / "firmware" / "src"
INCLUDE = ROOT / "simulation" / "include"


class Controllers(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.cc = os.environ.get("CC") or shutil.which("clang") or shutil.which("cc")
        if not cls.cc:
            raise unittest.SkipTest("A C compiler is required")
        (ROOT / "build").mkdir(exist_ok=True)
        cls.temp = tempfile.TemporaryDirectory(prefix="controllers-", dir=ROOT / "build")
        cls.work = Path(cls.temp.name)

    @classmethod
    def tearDownClass(cls):
        cls.temp.cleanup()

    def run_profile(self, kind, deployed):
        variant = "deployed" if deployed else "sil"
        folder = FIRMWARE if deployed else ROOT / "simulation" / (
            "Pos_Cntrl/Pos_ComparisonWith_C_code" if kind == "position"
            else "Speed_Cntrl/Speed_ComparisonWith_C_code")
        stem = "Fixedpt_" + kind.title() + "_Control"
        libpath = self.work / (kind + variant + ".so")
        sources = [folder / (stem + ".c"), FIRMWARE / "control_core.c"]
        if not deployed:
            sources.append(folder / ("spctrl.c" if kind == "position" else "spctrl_Speed.c"))
        subprocess.run([self.cc, "-std=c11", "-O2", "-Wall", "-Wextra", "-Werror",
                        "-shared", "-fPIC", "-I", str(INCLUDE), "-I", str(folder),
                        "-I", str(FIRMWARE), *map(str, sources), "-o", str(libpath)], check=True)
        library = ctypes.CDLL(str(libpath))
        fn = getattr(library, stem)
        fn.argtypes = ([ctypes.c_int32, ctypes.c_int16, ctypes.c_int32]
                       if kind == "position" else [ctypes.c_int32, ctypes.c_int32])
        fn.restype = ctypes.c_int16
        with (ROOT / "tests" / "vectors" / (kind + "_" + variant + ".csv")).open() as fixture:
            rows = list(csv.reader(fixture))
        for index, row in enumerate(rows[1:]):
            values = list(map(int, row))
            self.assertEqual(fn(*values[:-1]), values[-1], f"{kind}/{variant} sample {index}")
        if not deployed:
            reset = library.UPiCtrlInit
            reset.argtypes = [ctypes.c_int32, ctypes.c_int32]
            reset(0, 0)
            for row in rows[1:33]:
                values = list(map(int, row))
                self.assertEqual(fn(*values[:-1]), values[-1], "Reset/replay mismatch")
            wrapper = getattr(library, "spctrl" if kind == "position" else "spctrl_Speed")
            wrapper.argtypes = [ctypes.c_int16] + fn.argtypes
            wrapper.restype = ctypes.c_int16
            self.assertEqual(wrapper(1, *([0] * len(fn.argtypes))), 0)
            for row in rows[1:33]:
                values = list(map(int, row))
                self.assertEqual(wrapper(0, *values[:-1]), values[-1], "S-function adapter mismatch")

    def test_deployed_position_matches_original(self):
        self.run_profile("position", True)

    def test_deployed_speed_matches_original(self):
        self.run_profile("speed", True)

    def test_sil_position_matches_original_and_resets(self):
        self.run_profile("position", False)

    def test_sil_speed_matches_original_and_resets(self):
        self.run_profile("speed", False)

    def test_no_undefined_arithmetic_and_saturation_bounds(self):
        exe = self.work / "sanitize"
        subprocess.run([self.cc, "-std=c11", "-O2", "-Wall", "-Wextra", "-Werror",
                        "-fsanitize=undefined", "-fno-sanitize-recover=all",
                        "-I", str(FIRMWARE), str(ROOT / "tests" / "sanitize_controllers.c"),
                        str(FIRMWARE / "control_core.c"), "-o", str(exe)], check=True)
        subprocess.run([str(exe)], check=True, timeout=30)


if __name__ == "__main__":
    unittest.main()
