package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LcForceCountVo {

    /**
     * 军兵种
     */
    @ApiModelProperty("军兵种")
    private String forceArms;

    /**
     * 战区方向
     */
    @ApiModelProperty("战区方向")
    private String theater;

    /**
     * 部队层级
     */
    @ApiModelProperty("部队层级")
    private String forceLevel;

    //------------------人员信息-------------------
    @ApiModelProperty("编制人数")
    private Long personnelCount;

    @ApiModelProperty("实有人数")
    private Long currentlyCount;

    @ApiModelProperty("侦查情报业务人数")
    private Long intelligenceCount;

    //------------------装备信息-------------------
    /**
     * 部队装备编制数量
     */
    @ApiModelProperty("部队装备编制数量")
    private Long equipmentCount;

    /**
     * 部队装备实有数量
     */
    @ApiModelProperty("部队装备实有数量")
    private Long eqCurrentlyCount;

    /**
     * 部队装备堪用数量
     */
    @ApiModelProperty("部队装备堪用数量")
    private Long usableCount;


}
