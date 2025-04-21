package com.vire.code.task.enums;

import com.vire.code.base.enums.BaseEnum;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:19
 */
public enum TaskReasonTypeEnum implements BaseEnum<TaskReasonTypeEnum> {

    cNONE(0),             //!< No reason; the simulation is not in a PENDING_COMPLETE or COMPLETE state.
    cEND_TIME_REACHED(1), //!< The simulation has reached the specified end time.
    cRESET(2),            //!< A reset was commanded through a call to WsfSimulation::Reset.
    cTERMINATE(3),        //!< A terminate was commanded through a call to WsfSimulation::Terminate.
    cOTHER(4),          //!< Other reason that can be used by derived classes.
    ;
    private int code;

    TaskReasonTypeEnum(int code) {
        this.code = code;
    }

    @Override
    public int getCode() {
        return code;
    }
}
