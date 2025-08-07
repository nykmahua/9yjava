package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@TableName("LC_FORCE_PAYLOAD_CAPACITY")
public class LcForcePayloadCapacity {

    /**
     * 载荷能力ID
     */
    @TableField(value = "ID")
    private Long id;

    /**
     * 侦察半径 发现距离
     */
    @TableField(value = "SCOUT_RADIUS")
    private Float scoutRadius;

    /**
     * 分辨率
     */
    @TableField(value = "RESOLUTION")
    private String resolution;

    /**
     * 识别距离
     */
    @TableField(value = "RECOGNITION_DISTANCE")
    private Float recognitionDistance;

    /**
     * 视场角范围
     */
    @TableField(value = "SCJFW")
    private String scjfw;

    /**
     * 镜头像元数量
     */
    @TableField(value = "JTXYSL")
    private String jtxysl;

    /**
     * 转动范围
     */
    @TableField(value = "ZDFW")
    private String zdfw;

    /**
     * 定位精度
     */
    @TableField(value = "DWJD")
    private String dwjd;

    /**
     * 载荷模式
     */
    @TableField(value = "ZHMS")
    private String zhms;

    /**
     * 成像幅宽
     */
    @TableField(value = "CXFK")
    private String cxfk;

    /**
     * 成像侦率
     */
    @TableField(value = "CXZL")
    private String cxzl;

    /**
     * 收容范围
     */
    @TableField(value = "SRFW")
    private String srfw;

    /**
     * 收容面积
     */
    @TableField(value = "SRMJ")
    private String srmj;

    /**
     * 载荷挂载类型
     */
    @TableField(value = "PAYLOAD_MOUNTED_TYPE")
    private String payloadMountingType;

    /**
     * 飞行高度
     */
    @TableField(value = "FXGD")
    private String fxgd;

    /**
     * 续航时间
     */
    @TableField(value = "XHSJ")
    private String xhsj;

    /**
     * 接收机工作频段
     */
    @TableField(value = "JSJGZPD")
    private String jsjgzpd;

    /**
     * 功率
     */
    @TableField(value = "GL")
    private String gl;

    /**
     * 天线尺寸
     */
    @TableField(value = "TXCC")
    private String txcc;

    /**
     * 信噪比
     */
    @TableField(value = "XZB")
    private String xzb;

    /**
     * 波长
     */
    @TableField(value = "BC")
    private String bc;

    /**
     * 转动速度
     */
    @TableField(value = "ZDSD")
    private String zdsd;

    /**
     * 同时跟踪批数
     */
    @TableField(value = "TSGZPS")
    private String tsgzps;


}
