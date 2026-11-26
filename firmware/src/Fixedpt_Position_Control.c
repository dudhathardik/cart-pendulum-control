#include "Fixedpt_Position_Control.h"

s16 Fixedpt_Position_Control(s32 Ref_Pos, s16 Pend_Ang, s32 Cart_Pos)
{
    static CpcPositionState state;
    return cpc_position_step(&state, &CPC_POSITION_DEPLOYED, Ref_Pos, Pend_Ang, Cart_Pos);
}
