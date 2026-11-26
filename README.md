# Cart Pendulum Complete System

Combined source project for the Arty Z7-20 cart-pendulum / overhead-crane test
stand: controller design, fixed-point firmware, FPGA interface, desktop GUI,
and the original report and result figures.

Repository: [dudhathardik/cart-pendulum-control](https://github.com/dudhathardik/cart-pendulum-control).

This folder is self-contained. It does not read files from either original
project, and contains no old Git history. Nothing is uploaded automatically.

## Contents

| Directory | Contents |
| --- | --- |
| `firmware/src/` | One embedded application, platform code, linker script, and shared controller core |
| `hardware/` | Original block design, pin constraints, custom VHDL IP, and project recreation script |
| `simulation/` | All six original Simulink models, shared MATLAB design equations, and SIL adapters |
| `gui/` | Original Swing GUI, chart and serial dependencies pinned with SHA-256 checksums |
| `docs/` | Project report, result images, source credits, merge details, and validation results |
| `tests/` | Portable C regression, arithmetic, source-integrity and reference checks |
| `build/` | Ignored dependencies and generated build outputs; never required in Git |

See [merge details](docs/MERGE_NOTES.md), [source credits](docs/PROVENANCE.md), and
[validation results](docs/VALIDATION.md).

## Run the available tests

Install Python 3.9+ and a C compiler (Clang or GCC). From this folder:

```sh
make test
```

Tests compare the shared controllers with 9,696 stored outputs from the original
four C variants, exercise state reset and both SIL wrappers, and stress the
arithmetic with undefined-behavior sanitization. The hardware references and
Simulink archive structure are also checked. These checks do not simulate the
plant or validate the real-time system on the physical test stand.

## Build and run the GUI

Install a JDK (Java 8 or newer), with `java` and `javac` on your path or
`JAVA_HOME` set. The first build downloads the pinned libraries from Maven
Central into `build/gui/lib/` and verifies their checksums.

```sh
python3 tools/build_gui.py --test
python3 tools/build_gui.py --run
```

After the first download, add `--offline` to build without network access.
The test runs headlessly and does not open a serial port. Running the real GUI
requires a desktop and the board's serial connection (115200 baud, 8-N-1).

## MATLAB and Simulink

The original generated S-functions identify Simulink R2022a. Install MATLAB,
Simulink, Control System Toolbox, and a supported MEX C compiler.
In MATLAB, start in this repository:

```matlab
run('simulation/setup_paths.m');
cpc_Position_Controller;       % position design parameters
cpc_build_legacy('position');  % regenerate the position MEX adapter
open_system('Position_LegacyComparison');

cpc_Speed_Controller;          % speed design parameters
cpc_build_legacy('speed');
open_system('Speed_LegacyComparison');
```

The original SIL and deployed parameter sets are intentionally distinct. Their
shared numerical implementation is `firmware/src/control_core.c`; see the
parameter table in [merge details](docs/MERGE_NOTES.md). The six `.slx` files
are unchanged. MEX binaries and Simulink caches are regenerated locally.

## Recreate the FPGA project

Use Vivado 2020.1 with the Digilent Arty Z7-20 board definition installed.
The original design targets `xc7z020clg400-1`.

```sh
vivado -mode batch -source hardware/create_project.tcl
```

This creates `build/vivado/cpcbase.xpr`. To also synthesize, implement and
export a fresh hardware handoff:

```sh
make hardware
```

The output is `build/artyzc_sys_wrapper.xsa`. Recreating a project refuses to
overwrite an existing generated project; open that project to rebuild it, or
remove only `build/vivado/` before recreating it. Newer Vivado releases may
require IP migration, which has not been tested here.

## Rebuild the embedded firmware

Use Vitis/XSCT 2020.1. The script creates a fresh Cortex-A9 standalone platform
and BSP from the XSA, then builds the canonical firmware sources:

```sh
xsct firmware/build.tcl build/artyzc_sys_wrapper.xsa
```

The output is `build/vitis/cpcivp/Debug/cpcivp.elf`. For an initial build without
rerunning Vivado, `make firmware` uses the original handoff retained in
`hardware/prebuilt/artyzc_sys_wrapper.xsa`. That archive already contains its
bitstream, so a second copy is not stored. `firmware/prebuilt/cpcivp.elf` is an
unchanged historical reference executable, not a build of the consolidated
sources. Rebuild before evaluating the merged firmware on the board.

FPGA implementation, full ARM linking, MATLAB simulation and physical control
validation require the tools/hardware above; their status is recorded honestly
in [validation results](docs/VALIDATION.md).

## Push this folder to a new repository

For an unpublished copy of this folder, use an empty destination repository
without an initial README or `.gitignore`:

```sh
git init -b main
git add .
git diff --cached --stat
git commit -m "Combine cart pendulum firmware, FPGA, simulation and GUI"
git remote add origin https://github.com/dudhathardik/cart-pendulum-control.git
git push -u origin main
```

`build/`, downloaded libraries, generated MEX files, and tool caches are ignored.
Review [source credits](docs/PROVENANCE.md) before choosing a project license.

![Test stand](docs/images/Testbench.jpg)
