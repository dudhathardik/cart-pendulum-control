.PHONY: test gui gui-test run-gui hardware firmware

test:
	python3 -m unittest discover -s tests -v

gui:
	python3 tools/build_gui.py

gui-test:
	python3 tools/build_gui.py --test

run-gui:
	python3 tools/build_gui.py --run

hardware:
	vivado -mode batch -source hardware/create_project.tcl -tclargs build

firmware:
	xsct firmware/build.tcl
