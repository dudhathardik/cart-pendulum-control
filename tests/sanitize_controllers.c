/* Exercise real controller arithmetic, state and both profiles under UBSan. */
#include "control_core.h"
#include <assert.h>
#include <stdint.h>

static uint32_t seed = 0x382e14u;
static int32_t next_value(void)
{
    seed = seed * 1664525u + 1013904223u;
    return seed <= INT32_MAX ? (int32_t)seed : -1 - (int32_t)(UINT32_MAX - seed);
}

int main(void)
{
    CpcPositionState positions[2] = {{0}};
    CpcSpeedState speeds[2] = {{0}};
    const CpcPositionConfig *pc[] = {&CPC_POSITION_DEPLOYED, &CPC_POSITION_SIL};
    const CpcSpeedConfig *sc[] = {&CPC_SPEED_DEPLOYED, &CPC_SPEED_SIL};
    for (unsigned i = 0; i < 100000; ++i) {
        int32_t reference = next_value();
        int32_t position = next_value();
        int16_t angle = (int16_t)(next_value() % 32768);
        for (unsigned p = 0; p < 2; ++p) {
            (void)cpc_position_step(&positions[p], pc[p], reference, angle, position);
            int16_t output = cpc_speed_step(&speeds[p], sc[p], reference, position);
            assert(output <= sc[p]->output_limit / (1 << sc[p]->output_shift));
            /* Arithmetic right shift rounds negatives down, unlike C division. */
            assert(output >= -(sc[p]->output_limit + (1 << sc[p]->output_shift) - 1)
                             / (1 << sc[p]->output_shift));
            assert(speeds[p].integral <= sc[p]->integral_limit);
            assert(speeds[p].integral >= -sc[p]->integral_limit);
        }
    }
    for (unsigned p = 0; p < 2; ++p) {
        cpc_position_reset(&positions[p]);
        cpc_speed_reset(&speeds[p]);
        assert(positions[p].integral == 0 && positions[p].previous_position == 0 && positions[p].previous_angle == 0);
        assert(speeds[p].integral == 0 && speeds[p].previous_position == 0);
        assert(cpc_position_step(&positions[p], pc[p], 0, 0, 0) == 0);
        assert(cpc_speed_step(&speeds[p], sc[p], 0, 0) == 0);
    }
    return 0;
}
