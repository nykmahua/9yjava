package com.vire.code.scenario.scenario.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LcForceCountDTO {

    /**
     * 编制Id
     */
    @ApiModelProperty("编制Id")
    private Long forceId;

    /**
     * 父级Id
     */
    @ApiModelProperty("父级Id")
    private Long parentId;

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
    private String personnelCount;

    @ApiModelProperty("实有人数")
    private String currentlyCount;

    @ApiModelProperty("侦查情报业务人数")
    private String intelligenceCount;

    //------------------装备信息-------------------
    /**
     * 部队装备编制数量
     */
    @ApiModelProperty("部队装备编制数量")
    private String equipmentCount;

    /**
     * 部队装备实有数量
     */
    @ApiModelProperty("部队装备实有数量")
    private String eqCurrentlyCount;

    /**
     * 部队装备堪用数量
     */
    @ApiModelProperty("部队装备堪用数量")
    private String usableCount;
}
