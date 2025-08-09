package com.vire.code.scenario.scenario.entity.dto.lcImport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForceModuleInfoImport {

    /**
     * 部队装备ID
     */
    @ExcelTitle(column = 0, name = "部队装备ID")
    private Long moduleId;

    /**
     * 侦察装备类别
     */
    @ExcelTitle(column = 1, name = "侦察装备类别")
    private String scoutType;

    /**
     * 平台一级类型
     */
    @ExcelTitle(column = 2, name = "平台一级类型")
    private String firstLevel;

    /**
     * 平台二级类型
     */
    @ExcelTitle(column = 3, name = "平台二级类型")
    private String secondLevel;

    /**
     * 装备名称
     */
    @ExcelTitle(column = 4, name = "装备名称")
    private String moduleName;

    /**
     * 任务类别
     */
    @ExcelTitle(column = 5, name = "任务类别")
    private String taskName;

    /**
     * 标签
     */
    @ExcelTitle(column = 6, name = "标签")
    private String label;

    /**
     * 长
     */
    @ExcelTitle(column = 7, name = "长")
    private String length;

    /**
     * 宽
     */
    @ExcelTitle(column = 8, name = "宽")
    private String width;

    /**
     * 高
     */
    @ExcelTitle(column = 9, name = "高")
    private String height;

    /**
     * 机组
     */
    @ExcelTitle(column = 10, name = "机组")
    private String airGroup;

    /**
     * 图片
     */
    @ExcelTitle(column = 11, name = "图片")
    private String photo;

    /**
     * 波长
     */
    @ExcelTitle(column = 12, name = "波长")
    private String bc;

    /**
     * 发射功率
     */
    @ExcelTitle(column = 13, name = "发射功率")
    private String fsgl;

    /**
     * 天线尺寸
     */
    @ExcelTitle(column = 14, name = "天线尺寸")
    private String txcc;

    /**
     * 天线转速
     */
    @ExcelTitle(column = 15, name = "天线转速")
    private String txzs;

    /**
     * 探测距离
     */
    @ExcelTitle(column = 16, name = "探测距离")
    private String tcjl;

    /**
     * 探测高度
     */
    @ExcelTitle(column = 17, name = "探测高度")
    private String tcgd;

    /**
     * 最大增益
     */
    @ExcelTitle(column = 18, name = "最大增益")
    private String zdzf;

    /**
     * 分辨能力
     */
    @ExcelTitle(column = 19, name = "分辨能力")
    private String fbnl;

    /**
     * 接收功率
     */
    @ExcelTitle(column = 20, name = "接收功率")
    private String jsgl;

    /**
     * 开机时间
     */
    @ExcelTitle(column = 21, name = "开机时间")
    private String kjsj;

    /**
     * 探测精度
     */
    @ExcelTitle(column = 22, name = "探测精度")
    private String tcjd;

    /**
     * 信噪比
     */
    @ExcelTitle(column = 23, name = "信噪比")
    private String xzb;

    /**
     * 虚警率
     */
    @ExcelTitle(column = 24, name = "虚警率")
    private String xjl;

    /**
     * 侦收频段-通信信号
     */
    @ExcelTitle(column = 25, name = "侦收频段-通信信号")
    private String zspdTxxh;

    /**
     * 侦收频段-雷达信号
     */
    @ExcelTitle(column = 26, name = "侦收频段-雷达信号")
    private String zspdLdxh;

    /**
     * 通信信号-侦察能力
     */
    @ExcelTitle(column = 27, name = "通信信号-侦察能力")
    private String txxhZcnl;

    /**
     * 雷达信号-侦察能力
     */
    @ExcelTitle(column = 28, name = "雷达信号-侦察能力")
    private String ldxhZcnl;

    /**
     * 侧向定位能力
     */
    @ExcelTitle(column = 29, name = "侧向定位能力")
    private String cxdwnl;

    /**
     * 三等转二等
     */
    @ExcelTitle(column = 30, name = "三等转二等")
    private String sdzed;

    /**
     * 二等转一等
     */
    @ExcelTitle(column = 31, name = "二等转一等")
    private String edzyd;

    /**
     * 三等转一等
     */
    @ExcelTitle(column = 32, name = "三等转一等")
    private String sdzyd;

    /**
     * 一等转至起飞
     */
    @ExcelTitle(column = 33, name = "一等转至起飞")
    private String ydzzqf;

    /**
     * 再次出动准备
     */
    @ExcelTitle(column = 34, name = "再次出动准备")
    private String zccdzb;

    /**
     * 吃水
     */
    @ExcelTitle(column = 35, name = "吃水")
    private String cs;

    /**
     * 排水量
     */
    @ExcelTitle(column = 36, name = "排水量")
    private String psl;

    /**
     * 乘员
     */
    @ExcelTitle(column = 37, name = "乘员")
    private String cy;

    /**
     * 系统简介
     */
    @ExcelTitle(column = 38, name = "系统简介")
    private String xtjj;

    /**
     * 设备重量
     */
    @ExcelTitle(column = 39, name = "设备重量")
    private String sbzl;

    /**
     * 目标侦察能力-能见度条件
     */
    @ExcelTitle(column = 40, name = "目标侦察能力-能见度条件")
    private String mbzcnlNjdtj;

    /**
     * 目标侦察能力-侦察识别距离
     */
    @ExcelTitle(column = 41, name = "目标侦察能力-侦察识别距离")
    private String mbzcnlZcsbjl;

    /**
     * 测距能力-能见度条件
     */
    @ExcelTitle(column = 42, name = "测距能力-能见度条件")
    private String cjnlNjdtj;

    /**
     * 测距能力-最远测距距离
     */
    @ExcelTitle(column = 43, name = "测距能力-最远测距距离")
    private String cjnlZytcjl;

    /**
     * 测距能力-测距精度
     */
    @ExcelTitle(column = 44, name = "测距能力-测距精度")
    private String cjnlCjjd;

    /**
     * 连续工作时长
     */
    @ExcelTitle(column = 45, name = "连续工作时长")
    private String lxgzsc;

    /**
     * 展开和撤收时间
     */
    @ExcelTitle(column = 46, name = "展开和撤收时间")
    private String zkhcssj;

    /**
     * 遥控距离
     */
    @ExcelTitle(column = 47, name = "遥控距离")
    private String ykjl;
    /**
     * 设备机动速度
     */
    @ExcelTitle(column = 48, name = "设备机动速度")
    private String sdjdsd;

    /**
     * 侦察范围
     */
    @ExcelTitle(column = 49, name = "侦察范围")
    private String zcfw;

    /**
     * 平时轨道
     */
    @ExcelTitle(column = 50, name = "平时轨道")
    private String psgd;

    /**
     * 应急轨道
     */
    @ExcelTitle(column = 51, name = "应急轨道")
    private String yjgd;

    /**
     * 重访周期
     */
    @ExcelTitle(column = 52, name = "重访周期")
    private String cfzq;

    /**
     * 军队标号
     */
    @ExcelTitle(column = 53, name = "军队标号")
    private String jdbh;

    /**
     * 三维模型ID
     */
    @ExcelTitle(column = 54, name = "三维模型ID")
    private String swjmId;

    /**
     * 三维模型名称
     */
    @ExcelTitle(column = 55, name = "三维模型名称")
    private String swmx;

    /**
     * 国别
     */
    @ExcelTitle(column = 56, name = "国别")
    private String country;

}
