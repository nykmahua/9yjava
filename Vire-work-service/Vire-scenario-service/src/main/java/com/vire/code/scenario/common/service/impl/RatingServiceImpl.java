package com.vire.code.scenario.common.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.scenario.common.entity.form.MultiDimRatingSaveRequest;
import com.vire.code.scenario.common.entity.form.RatingSaveRequest;
import com.vire.code.scenario.common.entity.model.Rating;
import com.vire.code.scenario.common.entity.vo.AvgRatingsGetResp;
import com.vire.code.scenario.common.mapper.RatingMapper;
import com.vire.code.scenario.common.service.IRatingService;
import com.vire.code.scenario.scenario.entity.vo.UserRatingVo;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;


@Service
public class RatingServiceImpl extends ServiceImpl<RatingMapper, Rating>
        implements IRatingService {

    @Override
    public int saveRating(MultiDimRatingSaveRequest request) {
        List<MultiDimRatingSaveRequest.Rating> ratings = request.getRatings();
        if (CollectionUtils.isEmpty(ratings)) {
            return 0;
        }

        for (MultiDimRatingSaveRequest.Rating rating : ratings) {
            RatingSaveRequest ratingSaveRequest = new RatingSaveRequest();
            ratingSaveRequest.setRating(rating.getRating());
            ratingSaveRequest.setType(request.getType());
            ratingSaveRequest.setBusinessId(request.getBusinessId());
            ratingSaveRequest.setDim(rating.getDim());
            saveRating(ratingSaveRequest);
        }

        int ratingSum = ratings.stream().mapToInt(MultiDimRatingSaveRequest.Rating::getRating).sum();

        return Math.round((float) ratingSum / ratings.size());
    }

    @Override
    public void saveRating(RatingSaveRequest request) {
        Long userId = LoginUtil.currentUserId();
        Rating rating = baseMapper.selectOne(Wrappers.<Rating>lambdaQuery()
                .eq(Rating::getType, request.getType())
                .eq(Rating::getBusinessId, request.getBusinessId())
                .eq(Rating::getDim, request.getDim()).
                eq(Rating::getUserId, userId));

        if (rating == null) {
            rating = new Rating();
            rating.setType(request.getType());
            rating.setDim(request.getDim());
            rating.setBusinessId(request.getBusinessId());
            rating.setRating(request.getRating());
            rating.setUserId(userId);
            baseMapper.insert(rating);
        } else {
            rating.setType(request.getType());
            rating.setDim(request.getDim());
            rating.setBusinessId(request.getBusinessId());
            rating.setRating(request.getRating());
            rating.setUserId(userId);
            baseMapper.updateById(rating);
        }
    }

    @Override
    public AvgRatingsGetResp.Rating getAvgRatings(Integer type, long businessId) {
        AvgRatingsGetResp getRatingsResp = getAvgRatings(type, Collections.singletonList(businessId));
        Map<Long, AvgRatingsGetResp.Rating> ratingMap = getRatingsResp.getAvgRatings();

        int ratingNum = 0;
        int ratingUserCount = 0;

        if (ratingMap != null) {
            AvgRatingsGetResp.Rating rating = ratingMap.get(businessId);
            if (rating != null) {
                ratingNum = rating.getRating();
                ratingUserCount = rating.getRatingsUserCount();
            }
        }

        AvgRatingsGetResp.Rating rating = new AvgRatingsGetResp.Rating();
        rating.setBusinessId(businessId);
        rating.setRating(ratingNum);
        rating.setRatingsUserCount(ratingUserCount);

        return rating;
    }

    @Override
    public List<UserRatingVo> getUserRatings(Integer type, long businessId, Long userId) {
        List<Rating> ratings = baseMapper.selectList(
                Wrappers.<Rating>lambdaQuery()
                        .eq(Rating::getType, type)
                        .in(Rating::getBusinessId, businessId)
                        .eq(Rating::getUserId, userId)
                        .orderByAsc(Rating::getDim)
        );

        List<UserRatingVo> userRatings = new ArrayList<>();
        if (CollectionUtils.isEmpty(ratings)) {
            return userRatings;
        }

        for (Rating rating : ratings) {
            UserRatingVo userRatingVo = new UserRatingVo();
            userRatingVo.setDim(rating.getDim());
            userRatingVo.setRating(rating.getRating());
            userRatings.add(userRatingVo);
        }
        return userRatings;
    }

    @Override
    public AvgRatingsGetResp getAvgRatings(Integer type, List<Long> businessIds) {
        Map<Long, AvgRatingsGetResp.Rating> ratingMap = new HashMap<>();

        if (businessIds == null || businessIds.isEmpty()) {
            return null;
        }

        List<Rating> ratings = baseMapper.selectList(
                Wrappers.<Rating>lambdaQuery().eq(Rating::getType, type).in(Rating::getBusinessId, businessIds)
        );

        Map<Long, Set<Long>> userIdMap = new HashMap<>();
        Map<Long, List<Integer>> ratingsMap = new HashMap<>();
        ratings.forEach(rating -> {
            // 获取评分
            List<Integer> ratingList = ratingsMap.get(rating.getBusinessId());
            if (ratingList == null) {
                ratingList = new ArrayList<>();
            }
            ratingList.add(rating.getRating());
            ratingsMap.put(rating.getBusinessId(), ratingList);

            // 获取评分用户
            Set<Long> userIds = userIdMap.get(rating.getBusinessId());
            if (userIds == null) {
                userIds = new HashSet<>();
            }
            userIds.add(rating.getUserId());
            userIdMap.put(rating.getBusinessId(), userIds);
        });

        // 计算平均评分值
        Map<Long, Integer> avgRatingsNumber = new HashMap<>();
        ratingsMap.forEach((s, r) -> {
            int total = r.stream().mapToInt(Integer::intValue).sum();
            if (r.isEmpty()) {
                avgRatingsNumber.put(s, 0);
            }
            avgRatingsNumber.put(s, Math.round((float) total / r.size()));
        });

        // 统计评分用户数量
        Map<Long, Integer> userCountMap = new HashMap<>();
        userIdMap.forEach((businessId, userIds) -> userCountMap.put(businessId, userIds.size()));

        for (Long businessId : businessIds) {
            Integer userCount = userCountMap.getOrDefault(businessId, 0);
            Integer avgRatingNumber = avgRatingsNumber.getOrDefault(businessId, 0);

            AvgRatingsGetResp.Rating rating = new AvgRatingsGetResp.Rating();
            rating.setBusinessId(businessId);
            rating.setRating(avgRatingNumber);
            rating.setRatingsUserCount(userCount);

            ratingMap.put(businessId, rating);
        }

        AvgRatingsGetResp resp = new AvgRatingsGetResp();
        resp.setAvgRatings(ratingMap);

        return resp;
    }


}




