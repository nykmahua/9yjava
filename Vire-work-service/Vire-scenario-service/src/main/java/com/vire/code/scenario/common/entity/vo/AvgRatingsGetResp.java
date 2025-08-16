package com.vire.code.scenario.common.entity.vo;

import lombok.Data;

import java.util.Map;

@Data
public class AvgRatingsGetResp {

    private Map<Long, Rating> avgRatings;

    @Data
    public static class Rating {
        private Long businessId;
        private Integer rating;
        private Integer ratingsUserCount;
    }

}
