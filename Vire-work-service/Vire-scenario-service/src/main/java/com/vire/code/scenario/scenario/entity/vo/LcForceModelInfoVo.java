package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;


@ApiModel("装备模型信息VO")
@Data
public class LcForceModelInfoVo {

    /**
     * 装备ID
     */
    @ApiModelProperty("装备ID")
    private Long moduleId;

    /**
     * 侦察装备类别
     */
    @ApiModelProperty("侦察装备类别")
    private String scoutType;

    /**
     * 平台一级类型
     */
    @ApiModelProperty("平台一级类型")
    private String firstLevel;

    /**
     * 平台二级类型
     */
    @ApiModelProperty("平台二级类型")
    private String secondLevel;

    /**
     * 装备名称
     */
    @ApiModelProperty("装备名称")
    private String moduleName;

    /**
     * 任务类别
     */
    @ApiModelProperty("任务类别")
    private String taskName;

    /**
     * 标签
     */
    @ApiModelProperty("标签")
    private String label;

    /**
     * 长
     */
    @ApiModelProperty("长")
    private String length;

    /**
     * 宽
     */
    @ApiModelProperty("宽")
    private String width;

    /**
     * 高
     */
    @ApiModelProperty("高")
    private String height;

    /**
     * 机组
     */
    @ApiModelProperty("机组")
    private String airGroup;

    /**
     * 图片
     */
    @ApiModelProperty("图片")
    private String photo;

    /**
     * 波长
     */
    @ApiModelProperty("波长")
    private String bc;

    /**
     * 发射功率
     */
    @ApiModelProperty("发射功率")
    private String fsgl;

    /**
     * 天线尺寸
     */
    @ApiModelProperty("天线尺寸")
    private String txcc;

    /**
     * 天线转速
     */
    @ApiModelProperty("天线转速")
    private String txzs;

    /**
     * 探测距离
     */
    @ApiModelProperty("探测距离")
    private String tcjl;

    /**
     * 探测高度
     */
    @ApiModelProperty("探测高度")
    private String tcgd;

    /**
     * 最大增益
     */
    @ApiModelProperty("最大增益")
    private String zdzf;

    /**
     * 分辨能力
     */
    @ApiModelProperty("分辨能力")
    private String fbnl;

    /**
     * 接收功率
     */
    @ApiModelProperty("接收功率")
    private String jsgl;

    /**
     * 开机时间
     */
    @ApiModelProperty("开机时间")
    private String kjsj;

    /**
     * 探测精度
     */
    @ApiModelProperty("探测精度")
    private String tcjd;

    /**
     * 信噪比
     */
    @ApiModelProperty("信噪比")
    private String xzb;

    /**
     * 虚警率
     */
    @ApiModelProperty("虚警率")
    private String xjl;

    /**
     * 侦收频段-通信信号
     */
    @ApiModelProperty("侦收频段-通信信号")
    private String zspdTxxh;

    /**
     * 侦收频段-雷达信号
     */
    @ApiModelProperty("侦收频段-雷达信号")
    private String zspdLdxh;

    /**
     * 通信信号-侦察能力
     */
    @ApiModelProperty("通信信号-侦察能力")
    private String txxhZcnl;

    /**
     * 雷达信号-侦察能力
     */
    @ApiModelProperty("雷达信号-侦察能力")
    private String ldxhZcnl;

    /**
     * 侧向定位能力
     */
    @ApiModelProperty("侧向定位能力")
    private String cxdwnl;

    /**
     * 三等转二等
     */
    @ApiModelProperty("三等转二等")
    private String sdzed;

    /**
     * 二等转一等
     */
    @ApiModelProperty("二等转一等")
    private String edzyd;

    /**
     * 三等转一等
     */
    @ApiModelProperty("三等转一等")
    private String sdzyd;

    /**
     * 一等转至起飞
     */
    @ApiModelProperty("一等转至起飞")
    private String ydzzqf;

    /**
     * 再次出动准备
     */
    @ApiModelProperty("再次出动准备")
    private String zccdzb;

    /**
     * 吃水
     */
    @ApiModelProperty("吃水")
    private String cs;

    /**
     * 排水量
     */
    @ApiModelProperty("排水量")
    private String psl;

    /**
     * 乘员
     */
    @ApiModelProperty("乘员")
    private String cy;

    /**
     * 系统简介
     */
    @ApiModelProperty("系统简介")
    private String xtjj;

    /**
     * 设备重量
     */
    @ApiModelProperty("设备重量")
    private String sbzl;

    /**
     * 目标侦察能力-能见度条件
     */
    @ApiModelProperty("目标侦察能力-能见度条件")
    private String mbzcnlNjdtj;

    /**
     * 目标侦察能力-侦察识别距离
     */
    @ApiModelProperty("目标侦察能力-侦察识别距离")
    private String mbzcnlZcsbjl;

    /**
     * 测距能力-能见度条件
     */
    @ApiModelProperty("测距能力-能见度条件")
    private String cjnlNjdtj;

    /**
     * 测距能力-最远测距距离
     */
    @ApiModelProperty("测距能力-最远测距距离")
    private String cjnlZytcjl;

    /**
     * 测距能力-测距精度
     */
    @ApiModelProperty("测距能力-测距精度")
    private String cjnlCjjd;

    /**
     * 连续工作时长
     */
    @ApiModelProperty("连续工作时长")
    private String lxgzsc;

    /**
     * 展开和撤收时间
     */
    @ApiModelProperty("展开和撤收时间")
    private String zkhcssj;

    /**
     * 遥控距离
     */
    @ApiModelProperty("遥控距离")
    private String ykjl;
    /**
     * 设备机动速度
     */
    @ApiModelProperty("设备机动速度")
    private String sdjdsd;

    /**
     * 侦察范围
     */
    @ApiModelProperty("侦察范围")
    private String zcfw;

    /**
     * 平时轨道
     */
    @ApiModelProperty("平时轨道")
    private String psgd;

    /**
     * 应急轨道
     */
    @ApiModelProperty("应急轨道")
    private String yjgd;

    /**
     * 重访周期
     */
    @ApiModelProperty("重访周期")
    private String cfzq;

    /**
     * 军队标号
     */
    @ApiModelProperty("军队标号")
    private String jdbh;

    /**
     * 三维模型ID
     */
    @ApiModelProperty("三维模型ID")
    private String swmxId;

    /**
     * 三维模型名称
     */
    @ApiModelProperty("三维模型名称")
    private String swmx;

    /**
     * 国别
     */
    @ApiModelProperty("国别")
    private String country;


//---------------------机动能力---------------------------

    /**
     * 作战半径
     */
    @ApiModelProperty("作战半径")
    private Float combatRadius;

    /**
     * 巡航速度
     */
    @ApiModelProperty("巡航速度")
    private String cruisingSpeed;

    /**
     * 最大速度
     */
    @ApiModelProperty("最大速度")
    private String maxSpeed;

    /**
     * 最大载油
     */
    @ApiModelProperty("最大载油")
    private String maxFuel;

    /**
     * 平均油耗
     */
    @ApiModelProperty("平均油耗")
    private String avgUseFuel;

    /**
     * 最大航程
     */
    @ApiModelProperty("最大航程")
    private String maxRange;

    /**
     * 续航时间
     */
    @ApiModelProperty("续航时间")
    private String enduranceTime;

    /**
     * 实用升限/最大升限
     */
    @ApiModelProperty("实用升限/最大升限")
    private String ceiling;

    /**
     * 最小转弯半径
     */
    @ApiModelProperty("最小转弯半径")
    private String mtr;

    /**
     * 起降条件
     */
    @ApiModelProperty("起降条件")
    private String tolc;

    /**
     * 起飞滑跑距离
     */
    @ApiModelProperty("起飞滑跑距离")
    private String tora;

    /**
     * 降落滑跑距离
     */
    @ApiModelProperty("降落滑跑距离")
    private String lgd;

    /**
     * 续航力
     */
    @ApiModelProperty("续航力")
    private String endurance;

    /**
     * 航速
     */
    @ApiModelProperty("航速")
    private String speed;

    /**
     * 最大升限
     */
    @ApiModelProperty("最大升限")
    private String maxCeiling;

    /**
     * 半长轴
     */
    @ApiModelProperty("半长轴")
    private String semi_major_axis;

    /**
     * 离心率
     */
    @ApiModelProperty("离心率")
    private String eccentricity;

    /**
     * 轨道倾角
     */
    @ApiModelProperty("轨道倾角")
    private String inclination;

    /**
     * 右旋升交点赤经
     */
    @ApiModelProperty("右旋升交点赤经")
    private String raan;

    /**
     * 近地点幅角
     */
    @ApiModelProperty("近地点幅角")
    private String argument_of_periapsis;

    /**
     * 平近地点角
     */
    @ApiModelProperty("平近地点角")
    private String mean_anomaly;

    /**
     * 扩展
     */
    private List<LcForceExpandListVo> expandList = new ArrayList<>();

    private List<LcForcePayloadListVo> payloadCapacityList = new ArrayList<>();
}
