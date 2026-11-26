#include "Fixedpt_Speed_Control.h"
static CpcSpeedState state;

void UPiCtrlInit(s32 pgain, s32 igain)
{
    /* The original accepted these arguments but used compile-time gains. */
    (void)pgain;
    (void)igain;
    cpc_speed_reset(&state);
}

s16 Fixedpt_Speed_Control(s32 Ref_Velo, s32 Cart_Pos)
{
    return cpc_speed_step(&state, &CPC_SPEED_SIL, Ref_Velo, Cart_Pos);
}
