package com.vire.code.base.feign.entity.form;

import com.vire.code.base.feign.entity.model.ReplayRecord;
import com.vire.code.base.feign.entity.model.WorkoutLog;
import lombok.Data;

import java.io.Serializable;

/**
 * Request used to restore the replay and workout-log metadata of an
 * exported training-evaluation package.
 */
@Data
public class EvaluationReplayImportRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private ReplayRecord replayRecord;

    private WorkoutLog workoutLog;
}
