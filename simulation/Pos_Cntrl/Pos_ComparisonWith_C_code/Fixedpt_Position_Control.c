#include "Fixedpt_Position_Control.h"
static CpcPositionState state;

void UPiCtrlInit(s32 pgain, s32 igain)
{
    /* The original accepted these arguments but used compile-time gains. */
    (void)pgain;
    (void)igain;
    cpc_position_reset(&state);
}

s16 Fixedpt_Position_Control(s32 Ref_Pos, s16 Pend_Ang, s32 Cart_Pos)
{
    return cpc_position_step(&state, &CPC_POSITION_SIL, Ref_Pos, Pend_Ang, Cart_Pos);
}
