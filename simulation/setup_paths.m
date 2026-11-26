% Run from the repository root: run('simulation/setup_paths.m')
cpc_simroot = fileparts(mfilename('fullpath'));
addpath(cpc_simroot, fullfile(cpc_simroot, 'design'));
addpath(fullfile(cpc_simroot, 'Pos_Cntrl'));
addpath(fullfile(cpc_simroot, 'Speed_Cntrl'));
addpath(fullfile(cpc_simroot, 'Pos_Cntrl', 'Pos_ComparisonWith_C_code'));
addpath(fullfile(cpc_simroot, 'Speed_Cntrl', 'Speed_ComparisonWith_C_code'));
clear cpc_simroot;
