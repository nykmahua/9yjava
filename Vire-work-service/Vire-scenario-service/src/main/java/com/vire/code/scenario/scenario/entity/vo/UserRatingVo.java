package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;


@Data
@ApiModel(value = "UserRatingVo", description = "用户评分VO")
public class UserRatingVo {

    private Integer dim;

    private Integer rating;

}
