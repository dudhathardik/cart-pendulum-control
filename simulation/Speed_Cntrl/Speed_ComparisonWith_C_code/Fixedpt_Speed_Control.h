#ifndef CPC_SIL_SPEED_H
#define CPC_SIL_SPEED_H
#include "xil_types.h"
#include "control_core.h"
#define PG_f_Speed CPC_SPEED_KP
#define IG_f_Speed CPC_SPEED_KI
void UPiCtrlInit(s32 pgain, s32 igain);
s16 Fixedpt_Speed_Control(s32 Ref_Velo, s32 Cart_Pos);
s16 spctrl_Speed(s16 reset, s32 RV, s32 CP);
#endif
