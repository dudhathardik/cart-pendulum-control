# Merge details

The two source trees supply complementary parts. `Cart_Pendulum_Control`
supplies modeling, SIL models, report and result images.
`cart_pendulum_sys` supplies the Vivado design, custom IP, hardware handoff,
Vitis application and Java GUI. Their 12 application files were equivalent
after line-ending normalization.

## Shared code

Only `firmware/src/control_core.c` implements the numerical speed and position
algorithms. Small firmware and SIL adapters select the original settings and
state/reset behavior. The interrupt-driven application and platform code are
unchanged except LF line-ending normalization.

| Parameter | Deployed firmware | Original SIL |
| --- | --- | --- |
| Position feedback vector | -19348, -25061, 17564, 363 | -19343, -25055, 17564, 363 |
| Speed integral limit | 67076096 | 67108864 |
| Speed output limit before shift | 16769024 | 134217728 |
| Speed proportional left shift | 2 | 0 |
| Speed output right shift | 17 | 15 |
| Position KP / KI | 185 / 930 | 185 / 930 |
| Speed KP / KI | 18536 / 198 | 18536 / 198 |

The shared core defines 32-bit wraparound and arithmetic right shifting
explicitly. This avoids signed-overflow and negative-left-shift undefined
behavior in the original C while matching the captured original host outputs.
It does not add position anti-windup, retune gains, or change the existing
referencing state machine. Firmware controller state remains static across
calls, as before. SIL reset wrappers reset their corresponding state.

The original headers mixed `long` and vendor `s32`; a simulation position
prototype also disagreed with the implementation. Adapters now declare the
same fixed-width argument order as the implementations. A single host-only
`simulation/include/xil_types.h` supplies 16/32-bit types for MEX and tests;
Vitis uses its generated vendor BSP instead.

The two MATLAB design scripts differed only in speed `PD_SHIFT` (13 for the
position setup, 15 for the speed setup). They now call one shared design
script while preserving that choice. Their comparison-folder copies are
small path-independent entry scripts, not duplicated design equations.

## Removed duplication and generated material

- One canonical firmware application replaces the two original copies.
- One custom IP source tree replaces Vivado's repeated generated IP copies.
- One hardware XSA replaces repeated exports and bitstreams; its ZIP already
  includes `artyzc_sys_wrapper.bit`.
- The Vitis BSP is regenerated from that XSA; vendor headers and libraries
  are not copied into multiple source directories.
- MATLAB wrappers regenerate MEX/S-function C code; precompiled Windows MEX
  files, generated S-function C, autosaves, `.slxc` and `slprj` are omitted.
- IDE workspaces, Eclipse indexes, logs, `.o`, `.class`, synthesis runs,
  emulation binaries and operating-system metadata are omitted.
- `spctrl.h` and `spctrl1.h` in the old deployed application were unused
  declarations with no implementation/callers there. The actual SIL adapters
  are retained and tested.

The original Vivado/Vitis workspace files contained machine-specific Windows
paths. Portable recreation scripts replace them. All generated projects and
any source copies made by vendor tools live under ignored `build/`.

The original report, figures, six models, hardware design, IP source, GUI
source and one historical ELF are retained. Archived original READMEs are
in `docs/original/`; they describe the original folders and are not the build
instructions for this combined tree.

`source_manifest.json` records source revisions, original/import hashes and
refactored files. `source_inventory.json` accounts for every originally tracked
file as imported, consolidated or omitted generated/obsolete material.
