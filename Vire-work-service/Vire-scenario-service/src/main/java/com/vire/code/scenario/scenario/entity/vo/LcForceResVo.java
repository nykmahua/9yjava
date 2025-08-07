package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class LcForceResVo {

    //-----------------部队编制--------------------

    @ApiModelProperty("部队编制ID")
    private Long forceId;

    /**
     * 部队名称
     */
    @ApiModelProperty("部队编制-部队名称")
    private String forceName;

    /**
     * 部队层级
     */
    @ApiModelProperty("部队编制-部队层级")
    private String forceLevel;

    /**
     * 上级单位ID
     */
    @ApiModelProperty("部队编制-上级单位ID")
    private Long parentId;

    /**
     * 军兵种
     */
    @ApiModelProperty("部队编制-军兵种")
    private String forceArms;

    /**
     * 战区方向
     */
    @ApiModelProperty("部队编制-战区方向")
    private String theater;

    /**
     * 战区方向
     */
    @ApiModelProperty("部队编制-上级单位名称")
    private String parentName;

    /**
     * 战区方向
     */
    @ApiModelProperty("部队编制-层级类型")
    private String type;


//-----------------驻地信息--------------------

    /**
     * 驻地信息ID
     */
    @ApiModelProperty("驻地信息ID")
    private Long locationId;

    /**
     * 经度
     */
    @ApiModelProperty("驻地信息-经度")
    private String lon;

    /**
     * 纬度
     */
    @ApiModelProperty("驻地信息-纬度")
    private String lat;

    /**
     * 驻地名称
     */
    @ApiModelProperty("驻地信息-驻地名称")
    private String locationName;

    /**
     * 驻地类型
     */
    @ApiModelProperty("驻地信息-驻地类型")
    private String locationType;

    /**
     * 驻地地址
     */
    @ApiModelProperty("驻地信息-驻地地址")
    private String locationAddress;

//-----------------人员实力--------------------

    /**
     * 人员实力ID
     */
    @ApiModelProperty("人员实力ID")
    private Long personnelId;

    /**
     * 编制人数
     */
    @ApiModelProperty("人员实力-编制人数")
    private String personnelCount;

    /**
     * 实有人数
     */
    @ApiModelProperty("人员实力-实有人数")
    private String currentlyCount;

    /**
     * 侦查情报业务人数
     */
    @ApiModelProperty("人员实力-侦查情报业务人数")
    private String intelligenceCount;

//-----------------装备实力--------------------

    /**
     * 部队装备信息集合
     */
    @ApiModelProperty("装备实力-部队装备信息集合")
    private List<LcForceResVo.LcForceEquipmentAddVo> equipmentList;

    @Data
    public static class LcForceEquipmentAddVo {

        /**
         * 装备实力Id
         */
        @ApiModelProperty("装备实力-装备实力Id")
        private Long equipmentId;

        /**
         * 装备实力Id
         */
        @ApiModelProperty("装备实力-部队编制Id")
        private Long forceId;

        /**
         * 装备实力Id
         */
        @ApiModelProperty("装备实力-装备Id")
        private Long moduleId;

        /**
         * 装备实力Id
         */
        @ApiModelProperty("装备实力-装备名称")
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

}
