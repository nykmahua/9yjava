package com.vire.code.scenario.common.service;

import com.vire.code.scenario.common.entity.form.MultiDimRatingSaveRequest;
import com.vire.code.scenario.common.entity.form.RatingSaveRequest;
import com.vire.code.scenario.common.entity.model.Rating;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.common.entity.vo.AvgRatingsGetResp;
import com.vire.code.scenario.scenario.entity.vo.UserRatingVo;

import java.util.List;


public interface IRatingService extends IService<Rating> {

    int saveRating(MultiDimRatingSaveRequest request);

    void saveRating(RatingSaveRequest request);

    AvgRatingsGetResp.Rating getAvgRatings(Integer type, long businessId);

    List<UserRatingVo> getUserRatings(Integer type, long businessId, Long userId);

    AvgRatingsGetResp getAvgRatings(Integer type, List<Long> businessIds);

}
