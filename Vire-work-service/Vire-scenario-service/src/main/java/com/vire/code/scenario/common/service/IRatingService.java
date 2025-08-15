package com.vire.code.scenario.common.service;

import com.vire.code.scenario.common.entity.form.MultiDimRatingSaveRequest;
import com.vire.code.scenario.common.entity.form.RatingSaveRequest;
import com.vire.code.scenario.common.entity.model.Rating;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.common.entity.vo.AvgRatingsGetResp;

import java.util.List;


public interface IRatingService extends IService<Rating> {

    int saveRating(MultiDimRatingSaveRequest request);

    void saveRating(RatingSaveRequest request);

    AvgRatingsGetResp.Rating getAvgRatings(Integer type, long businessId);

    AvgRatingsGetResp getAvgRatings(Integer type, List<Long> businessIds);

}
