package com.vire.code.scenario.scenario.entity.form;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.PositiveOrZero;
import javax.validation.constraints.Size;

@Data
public class ReplayDurationSaveForm {
    @NotNull
    @Positive
    private Long scenarioId;

    @NotBlank
    @Size(max = 128)
    private String clientId;

    @Positive
    private Double plannedSeconds;

    @PositiveOrZero
    private Double actualSeconds;

    private boolean finalTime;
}
