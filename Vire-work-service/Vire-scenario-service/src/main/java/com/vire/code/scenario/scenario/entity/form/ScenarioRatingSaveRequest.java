package com.vire.code.scenario.scenario.entity.form;

import lombok.Data;

import java.util.List;

@Data
public class ScenarioRatingSaveRequest {
    public List<Rating> ratings;

    @Data
    public static class Rating {
        private Integer dim;
        private Integer rating;
    }

}
