package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("LC_FORCE_MODULE_INFO")
public class LcForceModuleInfo {

    /**
     * 部队装备ID
     */
    @TableField(value = "MODULE_ID")
    private Long moduleId;

    /**
     * 侦察装备类别
     */
    @TableField(value = "SCOUT_TYPE")
    private String scoutType;

    /**
     * 平台一级类型
     */
    @TableField(value = "FIRST_LEVEL")
    private String firstLevel;

    /**
     * 平台二级类型
     */
    @TableField(value = "SECOND_LEVEL")
    private String secondLevel;

    /**
     * 装备名称
     */
    @TableField(value = "MODULE_NAME")
    private String moduleName;

    /**
     * 任务类别
     */
    @TableField(value = "TASK_NAME")
    private String taskName;

    /**
     * 标签
     */
    @TableField(value = "LABEL")
    private String label;

    /**
     * 长
     */
    @TableField(value = "LENGTH")
    private String length;

    /**
     * 宽
     */
    @TableField(value = "WIDTH")
    private String width;

    /**
     * 高
     */
    @TableField(value = "HEIGHT")
    private String height;

    /**
     * 机组
     */
    @TableField(value = "AIR_GROUP")
    private String airGroup;

    /**
     * 图片
     */
    @TableField(value = "PHOTO")
    private String photo;

    /**
     * 波长
     */
    @TableField(value = "BC")
    private String bc;

    /**
     * 发射功率
     */
    @TableField(value = "FSGL")
    private String fsgl;

    /**
     * 天线尺寸
     */
    @TableField(value = "TXCC")
    private String txcc;

    /**
     * 天线转速
     */
    @TableField(value = "TXZS")
    private String txzs;

    /**
     * 探测距离
     */
    @TableField(value = "TCJL")
    private String tcjl;

    /**
     * 探测高度
     */
    @TableField(value = "TCGD")
    private String tcgd;

    /**
     * 最大增益
     */
    @TableField(value = "ZDZY")
    private String zdzf;

    /**
     * 分辨能力
     */
    @TableField(value = "FBNL")
    private String fbnl;

    /**
     * 接收功率
     */
    @TableField(value = "JSGL")
    private String jsgl;

    /**
     * 开机时间
     */
    @TableField(value = "KJSJ")
    private String kjsj;

    /**
     * 探测精度
     */
    @TableField(value = "TCJD")
    private String tcjd;

    /**
     * 信噪比
     */
    @TableField(value = "XZB")
    private String xzb;

    /**
     * 虚警率
     */
    @TableField(value = "XJL")
    private String xjl;

    /**
     * 侦收频段-通信信号
     */
    @TableField(value = "ZSPD_TXXH")
    private String zspdTxxh;

    /**
     * 侦收频段-雷达信号
     */
    @TableField(value = "ZSPD_LDXH")
    private String zspdLdxh;

    /**
     * 通信信号-侦察能力
     */
    @TableField(value = "TXXH_ZCNL")
    private String txxhZcnl;

    /**
     * 雷达信号-侦察能力
     */
    @TableField(value = "LDXH_ZCNL")
    private String ldxhZcnl;

    /**
     * 侧向定位能力
     */
    @TableField(value = "CXDWNL")
    private String cxdwnl;

    /**
     * 三等转二等
     */
    @TableField(value = "SDZED")
    private String sdzed;

    /**
     * 二等转一等
     */
    @TableField(value = "EDZYD")
    private String edzyd;

    /**
     * 三等转一等
     */
    @TableField(value = "SDZYD")
    private String sdzyd;

    /**
     * 一等转至起飞
     */
    @TableField(value = "YDZZQF")
    private String ydzzqf;

    /**
     * 再次出动准备
     */
    @TableField(value = "ZCCDZB")
    private String zccdzb;

    /**
     * 吃水
     */
    @TableField(value = "CS")
    private String cs;

    /**
     * 排水量
     */
    @TableField(value = "PSL")
    private String psl;

    /**
     * 乘员
     */
    @TableField(value = "CY")
    private String cy;

    /**
     * 系统简介
     */
    @TableField(value = "XTJJ")
    private String xtjj;

    /**
     * 设备重量
     */
    @TableField(value = "SBZL")
    private String sbzl;

    /**
     * 目标侦察能力-能见度条件
     */
    @TableField(value = "MBZCNL_NJDTJ")
    private String mbzcnlNjdtj;

    /**
     * 目标侦察能力-侦察识别距离
     */
    @TableField(value = "MBZCNL_ZCSBJL")
    private String mbzcnlZcsbjl;

    /**
     * 测距能力-能见度条件
     */
    @TableField(value = "CJNL_NJDTJ")
    private String cjnlNjdtj;

    /**
     * 测距能力-最远测距距离
     */
    @TableField(value = "CJNL_ZYTCJL")
    private String cjnlZytcjl;

    /**
     * 测距能力-测距精度
     */
    @TableField(value = "CJNL_CJJD")
    private String cjnlCjjd;

    /**
     * 连续工作时长
     */
    @TableField(value = "LXGZSC")
    private String lxgzsc;

    /**
     * 展开和撤收时间
     */
    @TableField(value = "ZKHCSSJ")
    private String zkhcssj;

    /**
     * 遥控距离
     */
    @TableField(value = "YKJL")
    private String ykjl;
    /**
     * 设备机动速度
     */
    @TableField(value = "SBJDSD")
    private String sdjdsd;

    /**
     * 侦察范围
     */
    @TableField(value = "ZCFW")
    private String zcfw;

    /**
     * 平时轨道
     */
    @TableField(value = "PSGD")
    private String psgd;

    /**
     * 应急轨道
     */
    @TableField(value = "YJGD")
    private String yjgd;

    /**
     * 重访周期
     */
    @TableField(value = "CFZQ")
    private String cfzq;

    /**
     * 军队标号
     */
    @TableField(value = "JDBH")
    private String jdbh;

    /**
     * 三维模型ID
     */
    @TableField(value = "SWMX_ID")
    private String swjmId;

    /**
     * 三维模型名称
     */
    @TableField(value = "SWMX")
    private String swmx;

    /**
     * 国别
     */
    @TableField(value = "COUNTRY")
    private String country;




}
