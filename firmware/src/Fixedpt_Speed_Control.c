#include "Fixedpt_Speed_Control.h"

s16 Fixedpt_Speed_Control(s32 Ref_Velo, s32 Cart_Pos)
{
    static CpcSpeedState state;
    return cpc_speed_step(&state, &CPC_SPEED_DEPLOYED, Ref_Velo, Cart_Pos);
}
