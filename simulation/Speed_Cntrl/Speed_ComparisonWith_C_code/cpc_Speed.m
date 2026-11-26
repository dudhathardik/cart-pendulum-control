% Shared design equations; retain this model's original scaling.
CPC_PD_SHIFT = 15;
run(fullfile(fileparts(mfilename('fullpath')), '..', '..', 'design', 'cpc_design.m'));
clear CPC_PD_SHIFT;
