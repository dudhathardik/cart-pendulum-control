#ifndef CPC_SIL_POSITION_H
#define CPC_SIL_POSITION_H
#include "xil_types.h"
#include "control_core.h"
#define PG_f CPC_POSITION_KP
#define IG_f CPC_POSITION_KI
void UPiCtrlInit(s32 pgain, s32 igain);
s16 Fixedpt_Position_Control(s32 Ref_Pos, s16 Pend_Ang, s32 Cart_Pos);
s16 spctrl(s16 reset, s32 RP, s16 PA, s32 CP);
#endif
