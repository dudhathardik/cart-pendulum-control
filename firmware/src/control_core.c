/* Consolidated from the original fixed-point position and speed controllers.
 * Scaling, state updates and saturation order are retained. Explicit 32-bit
 * wrapping replaces signed overflow and left shifts of negative values, to
 * preserve the intended ARM two's-complement arithmetic on host machines.
 */
#include "control_core.h"
#include <limits.h>

const CpcPositionConfig CPC_POSITION_DEPLOYED = {{-19348, -25061, 17564, 363}};
const CpcPositionConfig CPC_POSITION_SIL = {{-19343, -25055, 17564, 363}};
const CpcSpeedConfig CPC_SPEED_DEPLOYED = {67076096, 16769024, 2, 17};
const CpcSpeedConfig CPC_SPEED_SIL = {67108864, 134217728, 0, 15};

static int32_t wrap32(int64_t value)
{
    uint32_t bits = (uint32_t)value;
    return bits <= INT32_MAX ? (int32_t)bits : -1 - (int32_t)(UINT32_MAX - bits);
}

static int32_t arithmetic_right(int32_t value, unsigned shift)
{
    /* The profiles use fixed nonzero shifts 15, 17 and 22. */
    uint32_t bits = (uint32_t)value >> shift;
    if (value < 0) bits |= UINT32_MAX << (32 - shift);
    return wrap32(bits);
}

static int32_t clamp(int32_t value, int32_t limit)
{
    return value > limit ? limit : (value < -limit ? -limit : value);
}

void cpc_position_reset(CpcPositionState *state)
{
    state->integral = 0;
    state->previous_position = 0;
    state->previous_angle = 0;
}

void cpc_speed_reset(CpcSpeedState *state)
{
    state->integral = 0;
    state->previous_position = 0;
}

int16_t cpc_position_step(CpcPositionState *state, const CpcPositionConfig *config,
                         int32_t reference, int16_t angle, int32_t position)
{
    int32_t error = wrap32((int64_t)reference - position);
    int32_t ki = wrap32((int64_t)error * CPC_POSITION_KI);
    int32_t kp = wrap32((int64_t)error * CPC_POSITION_KP * 128);
    int32_t angular = wrap32(((int64_t)angle - state->previous_angle) * 8 * config->feedback[0]);
    int32_t velocity = wrap32(((int64_t)position - state->previous_position) * config->feedback[2]);
    int32_t feedback, output;
    state->integral = wrap32((int64_t)state->integral + ki);
    state->previous_angle = angle;
    state->previous_position = position;
    feedback = wrap32((int64_t)angular + velocity + (int64_t)angle * config->feedback[1]
                      + (int64_t)position * config->feedback[3]);
    feedback = wrap32((int64_t)feedback * 256);
    output = wrap32((int64_t)kp + state->integral - feedback);
    return (int16_t)arithmetic_right(output, 22);
}

int16_t cpc_speed_step(CpcSpeedState *state, const CpcSpeedConfig *config,
                      int32_t reference, int32_t position)
{
    int32_t velocity = wrap32((int64_t)position - state->previous_position);
    int32_t error = wrap32((int64_t)reference - velocity);
    int32_t kp = wrap32((int64_t)error * CPC_SPEED_KP * (INT64_C(1) << config->proportional_shift));
    int32_t ki = wrap32((int64_t)error * CPC_SPEED_KI);
    int32_t output;
    state->previous_position = position;
    state->integral = clamp(wrap32((int64_t)state->integral + ki), config->integral_limit);
    output = clamp(wrap32((int64_t)kp + state->integral), config->output_limit);
    return (int16_t)arithmetic_right(output, config->output_shift);
}
