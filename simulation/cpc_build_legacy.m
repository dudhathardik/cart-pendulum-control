function cpc_build_legacy(kind)
% Rebuild the original model's S-function against the shared controller core.
root = fileparts(mfilename('fullpath'));
firmware = fullfile(root, '..', 'firmware', 'src');
switch kind
    case 'position'
        modeldir = fullfile(root, 'Pos_Cntrl', 'Pos_ComparisonWith_C_code');
        source = 'Fixedpt_Position_Control.c';
        header = 'Fixedpt_Position_Control.h';
        wrapper = 'spctrl.c';
        sfunction = 'ex_sfun_spctrl';
        spec = 'int16 y1 = spctrl(int16 u1, int32 u2, int16 u3, int32 u4)';
    case 'speed'
        modeldir = fullfile(root, 'Speed_Cntrl', 'Speed_ComparisonWith_C_code');
        source = 'Fixedpt_Speed_Control.c';
        header = 'Fixedpt_Speed_Control.h';
        wrapper = 'spctrl_Speed.c';
        sfunction = 'ex_sfun_spsctrl';
        spec = 'int16 y1 = spctrl_Speed(int16 u1, int32 u2, int32 u3)';
    otherwise
        error('CPC:UnknownController', 'Expected position or speed.');
end
previous = pwd;
restore = onCleanup(@() cd(previous));
cd(modeldir);
def = legacy_code('initialize');
def.SourceFiles = {wrapper, source, 'control_core.c'};
def.HeaderFiles = {'xil_types.h', header, 'control_core.h'};
def.IncPaths = {modeldir, fullfile(root, 'include'), firmware};
def.SrcPaths = {modeldir, firmware};
def.SFunctionName = sfunction;
def.OutputFcnSpec = spec;
legacy_code('sfcn_cmex_generate', def);
legacy_code('compile', def);
addpath(modeldir);
end
