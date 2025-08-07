package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class LcForceOrgReqVo {

    /**
     * 战区方向
     */
    @ApiModelProperty("战区方向")
    private List<String> theaterList;

    /**
     * 军兵种
     */
    @ApiModelProperty("军兵种")
    private List<String> forceArmsList;

    /**
     * 侦察装备类别
     */
    @ApiModelProperty("侦察装备类别")
    private List<String> scoutTypeList;

    /**
     * 部队层级
     */
    @ApiModelProperty("部队层级")
    private List<String> forceLevelList;

    /**
     * 关键字
     */
    @ApiModelProperty("关键字")
    private String keyword;

    /**
     * 运算符
     */
    @ApiModelProperty("运算符")
    private String flag;

    /**
     * 经纬度数组，区域计算
     */
    @ApiModelProperty("经纬度数组")
    private List<LcForceLocationVo> locationList;

    @Data
    public static class LcForceLocationVo {

        private String lon;

        private String lat;
    }


}
