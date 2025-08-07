package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LcForceEquipmentQueryVo {

    /**
     * 装备实力Id
     */
    @ApiModelProperty("装备实力-装备实力Id")
    private Long moduleId;

    /**
     * 装备实力Id
     */
    @ApiModelProperty("装备实力-装备实力名称")
    private String moduleName;

    /**
     * 装备实力
     */
    @ApiModelProperty("装备实力-部队装备编制数量")
    private String equipmentCount;

    /**
     * 装备实力
     */
    @ApiModelProperty("装备实力-部队装备实有数量")
    private String currentlyCount;

    /**
     * 侦查情报业务人数
     */
    @ApiModelProperty("装备实力-部队装备堪用数量")
    private String usableCount;
}
