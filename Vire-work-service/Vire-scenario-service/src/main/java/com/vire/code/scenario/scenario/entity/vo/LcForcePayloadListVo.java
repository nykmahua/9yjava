package com.vire.code.scenario.scenario.entity.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class LcForcePayloadListVo {

    /**
     * 模型Id
     */
    @ApiModelProperty("模型Id")
    private Long moduleId;

//-------------------载荷挂载----------------------
    /**
     * 载荷挂载ID
     */
    @ApiModelProperty("载荷挂载ID")
    private Long payloadMountingId;

    /**
     * 载荷挂载类型
     */
    @ApiModelProperty("载荷挂载类型")
    private String payloadMountingType;

    /**
     * 载荷挂载名称
     */
    @ApiModelProperty("载荷挂载名称")
    private String payloadMountingName;

//-------------------载荷能力----------------------

    /**
     * 条件id
     */
    @ApiModelProperty("条件Id")
    private Long conditionId;

    /**
     * 载荷能力ID
     */
    @ApiModelProperty("载荷能力ID")
    private Long payloadCapacityId;

    /**
     * 视场角范围
     */
    @ApiModelProperty("视场角范围")
    private String scjfw;

    /**
     * 镜头像元数量
     */
    @ApiModelProperty("镜头像元数量")
    private String jtxysl;

    /**
     * 转动范围
     */
    @ApiModelProperty("转动范围")
    private String zdfw;

    /**
     * 定位精度
     */
    @ApiModelProperty("定位精度")
    private String dwjd;

    /**
     * 侦察目标高度
     */
    @ApiModelProperty("侦察目标高度")
    private String targetAltitude;

    /**
     * 目标显隐状态
     */
    @ApiModelProperty("目标显隐状态")
    private String targetVisibilityState;

    /**
     * 收容范围
     */
    @ApiModelProperty("收容范围")
    private String srfw;

    /**
     * 收容面积
     */
    @ApiModelProperty("收容面积")
    private String srmj;

    /**
     * 飞行高度
     */
    @ApiModelProperty("飞行高度")
    private String fxgd;

    /**
     * 续航时间
     */
    @ApiModelProperty("续航时间")
    private String xhsj;

    /**
     * 接收机工作频段
     */
    @ApiModelProperty("接收机工作频段")
    private String jsjgzpd;

    /**
     * 功率
     */
    @ApiModelProperty("功率")
    private String gl;

    /**
     * 天线尺寸
     */
    @ApiModelProperty("天线尺寸")
    private String txcc;

    /**
     * 信噪比
     */
    @ApiModelProperty("信噪比")
    private String xzb;

    /**
     * 波长
     */
    @ApiModelProperty("波长")
    private String bc;

    /**
     * 转动速度
     */
    @ApiModelProperty("转动速度")
    private String zdsd;

    /**
     * 扩展
     */
    private List<LcForceExpandListVo> expandList = new ArrayList<>();

    /**
     * 应用条件和载荷能力集合
     */
    @ApiModelProperty("应用条件和载荷能力集合")
    private List<PayloadCapacity> payloadList = new ArrayList<>();

    @Data
    public static class PayloadCapacity {
        /**
         * 载荷挂载类型
         */
        @ApiModelProperty("载荷挂载类型")
        private String payloadMountingType;

        //-------------------应用条件----------------------
        /**
         * 应用条件id
         */
        @ApiModelProperty("应用条件id")
        private Long conditionId;

        /**
         * 目标大小
         */
        @ApiModelProperty("目标大小")
        private String targetSize;

        /**
         * 目标类型
         */
        @ApiModelProperty("目标类型")
        private String targetType;
        /**
         * 目标描述
         */
        @ApiModelProperty("目标描述")
        private String targetDesc;
        /**
         * 目标频段
         */
        @ApiModelProperty("目标频段")
        private String targetPd;


        //-------------------载荷能力----------------------

        /**
         * 载荷能力ID
         */
        @ApiModelProperty("载荷能力ID")
        private Long payloadCapacityId;

        /**
         * 侦察半径 发现距离
         */
        @ApiModelProperty("侦察半径/发现距离")
        private Float scoutRadius;

        /**
         * 识别距离
         */
        @ApiModelProperty("识别距离")
        private Float recognitionDistance;

        /**
         * 成像侦率
         */
        @ApiModelProperty("成像侦率")
        private String cxzl;

        /**
         * 载荷模式
         */
        @ApiModelProperty("载荷模式")
        private String zhms;

        /**
         * 分辨率
         */
        @ApiModelProperty("分辨率")
        private String resolution;
        /**
         * 收容范围
         */
        @ApiModelProperty("收容范围")
        private String srfw;

        /**
         * 成像幅宽
         */
        @ApiModelProperty("幅宽")
        private String cxfk;

        /**
         * 收容面积
         */
        @ApiModelProperty("收容面积")
        private String srmj;

        /**
         * 定位精度
         */
        @ApiModelProperty("定位精度")
        private String dwjd;

        /**
         * 同时跟踪批数
         */
        @ApiModelProperty("同时跟踪批数")
        private String tsgzps;

        /**
         * 扩展
         */
        private List<LcForceExpandListVo> expandList = new ArrayList<>();

    }

}
