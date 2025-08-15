package com.vire.code.scenario.common.entity.form;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.List;

@Data
public class MultiDimRatingSaveRequest {
    @JsonIgnore
    private Long businessId;
    @JsonIgnore
    private int type;
    private List<Rating> ratings;

    @Data
    public static class Rating {
        private Integer dim;
        private Integer rating;
    }

}
