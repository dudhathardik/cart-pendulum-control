# Vivado 2020.1, with Digilent Arty Z7-20 board files installed.
# vivado -mode batch -source hardware/create_project.tcl
# Add -tclargs build to synthesize, implement, and export a fresh XSA.
set root [file normalize [file join [file dirname [info script]] ..]]
set out [file join $root build vivado]
if {[file exists [file join $out cpcbase.xpr]]} {
    error "Project already exists at $out. Open it or remove build/vivado before recreating."
}
file mkdir $out
create_project cpcbase $out -part xc7z020clg400-1
set_property board_part digilentinc.com:arty-z7-20:part0:1.0 [current_project]
set_property target_language VHDL [current_project]
set_property simulator_language VHDL [current_project]
set_property ip_repo_paths [list [file join $root hardware ip_repo]] [current_project]
update_ip_catalog
# Copy the canonical BD into the ignored build project; generated IP stays there.
import_files -norecurse [file join $root hardware design artyzc_sys.bd]
add_files -fileset constrs_1 -norecurse [file join $root hardware constraints artyprion.xdc]
set bd [get_files artyzc_sys.bd]
open_bd_design $bd
validate_bd_design
generate_target all $bd
set wrapper [make_wrapper -files $bd -top]
add_files -norecurse $wrapper
set_property top artyzc_sys_wrapper [current_fileset]
update_compile_order -fileset sources_1
if {[llength $argv] > 0 && [lindex $argv 0] eq "build"} {
    launch_runs impl_1 -to_step write_bitstream -jobs 4
    wait_on_run impl_1
    if {[get_property PROGRESS [get_runs impl_1]] ne "100%"} {
        error "Implementation failed: [get_property STATUS [get_runs impl_1]]"
    }
    open_run impl_1
    write_hw_platform -fixed -include_bit -force -file [file join $root build artyzc_sys_wrapper.xsa]
}
puts "Vivado project: [file join $out cpcbase.xpr]"
