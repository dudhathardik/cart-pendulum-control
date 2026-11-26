#!/usr/bin/env python3
"""Build the original Swing GUI with pinned, checksum-verified dependencies."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import urllib.request

ROOT = Path(__file__).resolve().parents[1]


def java_tool(name):
    java_home = os.environ.get("JAVA_HOME")
    if java_home and (Path(java_home) / "bin" / name).is_file():
        return str(Path(java_home) / "bin" / name)
    found = shutil.which(name)
    if not found:
        raise SystemExit("Install a JDK (Java 8 or newer) and set JAVA_HOME.")
    return found


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--offline", action="store_true", help="use already downloaded libraries")
    parser.add_argument("--test", action="store_true", help="run a headless chart/class-loading test")
    parser.add_argument("--run", action="store_true", help="open the real GUI after building")
    args = parser.parse_args()
    build = ROOT / "build" / "gui"
    lib = build / "lib"
    classes = build / "classes"
    lib.mkdir(parents=True, exist_ok=True)
    classes.mkdir(parents=True, exist_ok=True)
    jars = []
    for dep in json.loads((ROOT / "gui" / "dependencies.json").read_text()):
        jar = lib / (dep["artifact"] + "-" + dep["version"] + ".jar")
        if not jar.exists():
            if args.offline:
                raise SystemExit("Missing offline dependency: " + jar.name)
            print("Downloading", jar.name, flush=True)
            with urllib.request.urlopen(dep["url"], timeout=60) as response:
                content = response.read()
            if hashlib.sha256(content).hexdigest() != dep["sha256"]:
                raise SystemExit("Checksum mismatch for " + jar.name)
            jar.write_bytes(content)
        if hashlib.sha256(jar.read_bytes()).hexdigest() != dep["sha256"]:
            raise SystemExit("Checksum mismatch for cached " + jar.name)
        jars.append(str(jar))
    sources = sorted((ROOT / "gui" / "src" / "main" / "java").rglob("*.java"))
    if args.test:
        sources.extend(sorted((ROOT / "gui" / "tests").rglob("*.java")))
    classpath = os.pathsep.join(jars)
    subprocess.run([java_tool("javac"), "-encoding", "UTF-8", "-cp", classpath,
                    "-d", str(classes), *map(str, sources)], check=True)
    print("GUI compiled:", classes, flush=True)
    runtime = os.pathsep.join([str(classes), classpath])
    if args.test:
        subprocess.run([java_tool("java"), "-Djava.awt.headless=true", "-cp", runtime,
                        "prjgui.GuiSmokeTest"], check=True, timeout=30)
    if args.run:
        subprocess.run([java_tool("java"), "-cp", runtime, "prjgui.FpgaCtrlF"], check=True)


if __name__ == "__main__":
    main()
