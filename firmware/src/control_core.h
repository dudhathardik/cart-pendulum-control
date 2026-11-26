#ifndef CPC_CONTROL_CORE_H
#define CPC_CONTROL_CORE_H
#include <stdint.h>

/* Shared arithmetic; deployment and SIL retain their original parameters. */
typedef struct {
    int32_t integral;
    int32_t previous_position;
    int16_t previous_angle;
} CpcPositionState;
typedef struct {
    int32_t integral;
    int32_t previous_position;
} CpcSpeedState;
typedef struct { int16_t feedback[4]; } CpcPositionConfig;
typedef struct {
    int32_t integral_limit;
    int32_t output_limit;
    unsigned proportional_shift;
    unsigned output_shift;
} CpcSpeedConfig;

#define CPC_POSITION_KP 185
#define CPC_POSITION_KI 930
#define CPC_SPEED_KP 18536
#define CPC_SPEED_KI 198
extern const CpcPositionConfig CPC_POSITION_DEPLOYED;
extern const CpcPositionConfig CPC_POSITION_SIL;
extern const CpcSpeedConfig CPC_SPEED_DEPLOYED;
extern const CpcSpeedConfig CPC_SPEED_SIL;
void cpc_position_reset(CpcPositionState *state);
void cpc_speed_reset(CpcSpeedState *state);
int16_t cpc_position_step(CpcPositionState *state, const CpcPositionConfig *config,
                         int32_t reference, int16_t angle, int32_t position);
int16_t cpc_speed_step(CpcSpeedState *state, const CpcSpeedConfig *config,
                      int32_t reference, int32_t position);
#endif
