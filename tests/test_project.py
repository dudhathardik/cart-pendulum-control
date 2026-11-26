"""Source integrity, hardware references, model packaging and duplicate checks."""
import collections
import hashlib
import json
from pathlib import Path
import re
import shutil
import subprocess
import unittest
import xml.etree.ElementTree as ET
import zipfile

ROOT = Path(__file__).resolve().parents[1]


class ProjectIntegrity(unittest.TestCase):
    def test_imported_unmodified_sources_and_assets(self):
        manifest = json.loads((ROOT / "docs/source_manifest.json").read_text())
        for item in manifest["imported"]:
            with self.subTest(file=item["destination"]):
                path = ROOT / item["destination"]
                self.assertTrue(path.is_file())
                if item.get("transformation") == "copied":
                    self.assertEqual(hashlib.sha256(path.read_bytes()).hexdigest(), item["import_sha256"])

    def test_simulink_packages_are_intact(self):
        models = sorted((ROOT / "simulation").rglob("*.slx"))
        self.assertEqual(len(models), 6)
        for model in models:
            with self.subTest(model=model.name), zipfile.ZipFile(model) as archive:
                self.assertIsNone(archive.testzip())
                for name in archive.namelist():
                    if name.endswith(".xml"):
                        ET.fromstring(archive.read(name))

    def test_ip_metadata_references_existing_sources(self):
        directory = ROOT / "hardware/ip_repo/aprioifn_1.0"
        metadata = ET.parse(directory / "component.xml")
        ns = {"s": "http://www.spiritconsortium.org/XMLSchema/SPIRIT/1685-2009"}
        names = metadata.findall(".//s:file/s:name", ns)
        self.assertTrue(names)
        for item in names:
            self.assertTrue((directory / item.text).is_file(), item.text)

    def test_pin_constraints_match_block_design_ports(self):
        design = json.loads((ROOT / "hardware/design/artyzc_sys.bd").read_text())["design"]
        self.assertEqual(design["design_info"]["device"], "xc7z020clg400-1")
        constraints = (ROOT / "hardware/constraints/artyprion.xdc").read_text()
        ports = re.findall(r"get_ports\s*\{\s*([^}\s]+)", constraints)
        self.assertGreater(len(ports), 30)
        for port in ports:
            self.assertIn(port.split("[")[0], design["ports"])
        self.assertEqual(design["components"]["aprioifn_0"]["vlnv"], "hs-bremerhaven.de:user:aprioifn:1.0")

    def test_prebuilt_handoff_contains_bitstream_and_correct_device(self):
        with zipfile.ZipFile(ROOT / "hardware/prebuilt/artyzc_sys_wrapper.xsa") as archive:
            self.assertIsNone(archive.testzip())
            self.assertIn("artyzc_sys_wrapper.bit", archive.namelist())
            hwh = ET.fromstring(archive.read("artyzc_sys.hwh"))
            self.assertEqual(hwh.find("SYSTEMINFO").attrib["DEVICE"], "7z020")
            self.assertGreater(len(archive.read("artyzc_sys_wrapper.bit")), 1000000)

    def test_no_duplicate_source_files(self):
        groups = collections.defaultdict(list)
        for path in ROOT.rglob("*"):
            if not path.is_file() or set(path.relative_to(ROOT).parts) & {"build", ".git", "__pycache__"}:
                continue
            if path.suffix.lower() in {".c", ".h", ".java", ".m", ".vhd", ".sv", ".tcl"}:
                content = path.read_bytes().replace(b"\r\n", b"\n")
                groups[hashlib.sha256(content).hexdigest()].append(str(path.relative_to(ROOT)))
        self.assertEqual([files for files in groups.values() if len(files) > 1], [])

    def test_no_old_workspaces_or_compiled_source_artifacts(self):
        unwanted = []
        for path in ROOT.rglob("*"):
            relative = path.relative_to(ROOT)
            if relative.parts[0] == ".git":
                continue
            if set(relative.parts) & {"build", "__pycache__"}:
                continue
            if path.name in {".git", ".metadata", ".DS_Store", "desktop.ini", "slprj"}:
                unwanted.append(str(relative))
            if path.suffix in {".o", ".class", ".slxc", ".mexw64"}:
                unwanted.append(str(relative))
        self.assertEqual(unwanted, [])

    def test_tcl_scripts_have_complete_syntax(self):
        tcl = shutil.which("tclsh")
        if not tcl:
            self.skipTest("tclsh not installed; syntax check unavailable")
        for path in (ROOT / "hardware/create_project.tcl", ROOT / "firmware/build.tcl"):
            result = subprocess.run([tcl], input='set f [open {' + str(path) + '} r]\nset s [read $f]\nclose $f\nputs [info complete $s]\n',
                                    text=True, capture_output=True, check=True)
            self.assertEqual(result.stdout.strip(), "1", str(path))

    def test_reference_vector_checksums(self):
        directory = ROOT / "tests/vectors"
        metadata = json.loads((directory / "provenance.json").read_text())
        for profile in metadata["profiles"]:
            self.assertEqual(hashlib.sha256((directory / profile["fixture"]).read_bytes()).hexdigest(), profile["fixture_sha256"])

    def test_build_inputs_are_repository_relative(self):
        for path in (ROOT / "hardware/create_project.tcl", ROOT / "firmware/build.tcl",
                     ROOT / "simulation/cpc_build_legacy.m", ROOT / "tools/build_gui.py"):
            content = path.read_text()
            self.assertNotIn("/Users/", content)
            self.assertNotIn("C:/ProCPC", content)
            self.assertNotIn("Cart_Pendulum_Control/", content)


if __name__ == "__main__":
    unittest.main()
