# XSCT/Vitis 2020.1: xsct firmware/build.tcl ?path/to/fresh.xsa?
# Recreates a platform/BSP; the only maintained application sources are src/.
set root [file normalize [file join [file dirname [info script]] ..]]
set workspace [file join $root build vitis]
set xsa [file join $root hardware prebuilt artyzc_sys_wrapper.xsa]
if {[llength $argv] > 0} { set xsa [file normalize [lindex $argv 0]] }
if {![file exists $xsa]} { error "Missing hardware handoff: $xsa" }
if {[file exists [file join $workspace cpcivp]]} {
    error "Application already exists. Rebuild it in Vitis or remove build/vitis before recreating."
}
file mkdir $workspace
setws $workspace
platform create -name artyzcpc_hardware -hw $xsa -proc ps7_cortexa9_0 -os standalone
platform write
platform generate
app create -name cpcivp -platform artyzcpc_hardware -domain standalone_domain -template {Empty Application}
importsources -name cpcivp -path [file join $root firmware src]
# importsources deliberately does not import linker scripts in some versions.
file copy -force [file join $root firmware src lscript.ld] [file join $workspace cpcivp src lscript.ld]
app config -name cpcivp linker-script [file join $workspace cpcivp src lscript.ld]
app config -name cpcivp build-config debug
app build -name cpcivp
puts "Fresh firmware: [file join $workspace cpcivp Debug cpcivp.elf]"
