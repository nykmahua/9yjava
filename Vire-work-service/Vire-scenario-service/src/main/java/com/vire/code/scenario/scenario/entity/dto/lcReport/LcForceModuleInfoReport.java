package com.vire.code.scenario.scenario.entity.dto.lcReport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class LcForceModuleInfoReport {

    /**
     * 部队装备ID
     */
    @ExcelProperty(value = "部队装备ID", index = 0)
    @ColumnWidth(value = 20)
    private String moduleId;

    /**
     * 侦察装备类别
     */
    @ExcelProperty(value = "侦察装备类别", index = 1)
    @ColumnWidth(value = 20)
    private String scoutType;

    /**
     * 平台一级类型
     */
    @ExcelProperty(value = "平台一级类型", index = 2)
    @ColumnWidth(value = 20)
    private String firstLevel;

    /**
     * 平台二级类型
     */
    @ExcelProperty(value = "平台二级类型", index = 3)
    @ColumnWidth(value = 20)
    private String secondLevel;

    /**
     * 装备名称
     */
    @ExcelProperty(value = "装备名称", index = 4)
    @ColumnWidth(value = 20)
    private String moduleName;

    /**
     * 任务类别
     */
    @ExcelProperty(value = "任务类别", index = 5)
    @ColumnWidth(value = 20)
    private String taskName;

    /**
     * 标签
     */
    @ExcelProperty(value = "标签", index = 6)
    @ColumnWidth(value = 20)
    private String label;

    /**
     * 长
     */
    @ExcelProperty(value = "长", index = 7)
    @ColumnWidth(value = 20)
    private String length;

    /**
     * 宽
     */
    @ExcelProperty(value = "宽", index = 8)
    @ColumnWidth(value = 20)
    private String width;

    /**
     * 高
     */
    @ExcelProperty(value = "高", index = 9)
    @ColumnWidth(value = 20)
    private String height;

    /**
     * 机组
     */
    @ExcelProperty(value = "机组", index = 10)
    @ColumnWidth(value = 20)
    private String airGroup;

    /**
     * 图片
     */
    @ExcelProperty(value = "图片", index = 11)
    @ColumnWidth(value = 20)
    private String photo;

    /**
     * 波长
     */
    @ExcelProperty(value = "波长", index = 12)
    @ColumnWidth(value = 20)
    private String bc;

    /**
     * 发射功率
     */
    @ExcelProperty(value = "发射功率", index = 13)
    @ColumnWidth(value = 20)
    private String fsgl;

    /**
     * 天线尺寸
     */
    @ExcelProperty(value = "天线尺寸", index = 14)
    @ColumnWidth(value = 20)
    private String txcc;

    /**
     * 天线转速
     */
    @ExcelProperty(value = "天线转速", index = 15)
    @ColumnWidth(value = 20)
    private String txzs;

    /**
     * 探测距离
     */
    @ExcelProperty(value = "探测距离", index = 16)
    @ColumnWidth(value = 20)
    private String tcjl;

    /**
     * 探测高度
     */
    @ExcelProperty(value = "探测高度", index = 17)
    @ColumnWidth(value = 20)
    private String tcgd;

    /**
     * 最大增益
     */
    @ExcelProperty(value = "最大增益", index = 18)
    @ColumnWidth(value = 20)
    private String zdzf;

    /**
     * 分辨能力
     */
    @ExcelProperty(value = "分辨能力", index = 19)
    @ColumnWidth(value = 20)
    private String fbnl;

    /**
     * 接收功率
     */
    @ExcelProperty(value = "接收功率", index = 20)
    @ColumnWidth(value = 20)
    private String jsgl;

    /**
     * 开机时间
     */
    @ExcelProperty(value = "开机时间", index = 21)
    @ColumnWidth(value = 20)
    private String kjsj;

    /**
     * 信噪比
     */
    @ExcelProperty(value = "探测精度", index = 22)
    @ColumnWidth(value = 20)
    private String tcjd;

    /**
     * 信噪比
     */
    @ExcelProperty(value = "信噪比", index = 23)
    @ColumnWidth(value = 20)
    private String xzb;

    /**
     * 虚警率
     */
    @ExcelProperty(value = "虚警率", index = 24)
    @ColumnWidth(value = 20)
    private String xjl;

    /**
     * 侦收频段-通信信号
     */
    @ExcelProperty(value = "侦收频段-通信信号", index = 25)
    @ColumnWidth(value = 20)
    private String zspdTxxh;

    /**
     * 侦收频段-雷达信号
     */
    @ExcelProperty(value = "侦收频段-雷达信号", index = 26)
    @ColumnWidth(value = 20)
    private String zspdLdxh;

    /**
     * 通信信号-侦察能力
     */
    @ExcelProperty(value = "通信信号-侦察能力", index = 27)
    @ColumnWidth(value = 20)
    private String txxhZcnl;

    /**
     * 雷达信号-侦察能力
     */
    @ExcelProperty(value = "雷达信号-侦察能力", index = 28)
    @ColumnWidth(value = 20)
    private String ldxhZcnl;

    /**
     * 侧向定位能力
     */
    @ExcelProperty(value = "侧向定位能力", index = 29)
    @ColumnWidth(value = 20)
    private String cxdwnl;

    /**
     * 三等转二等
     */
    @ExcelProperty(value = "三等转二等", index = 30)
    @ColumnWidth(value = 20)
    private String sdzed;

    /**
     * 二等转一等
     */
    @ExcelProperty(value = "二等转一等", index = 31)
    @ColumnWidth(value = 20)
    private String edzyd;

    /**
     * 三等转一等
     */
    @ExcelProperty(value = "三等转一等", index = 32)
    @ColumnWidth(value = 20)
    private String sdzyd;

    /**
     * 一等转至起飞
     */
    @ExcelProperty(value = "一等转至起飞", index = 33)
    @ColumnWidth(value = 20)
    private String ydzzqf;

    /**
     * 再次出动准备
     */
    @ExcelProperty(value = "再次出动准备", index = 34)
    @ColumnWidth(value = 20)
    private String zccdzb;

    /**
     * 吃水
     */
    @ExcelProperty(value = "吃水", index = 35)
    @ColumnWidth(value = 20)
    private String cs;

    /**
     * 排水量
     */
    @ExcelProperty(value = "排水量", index = 36)
    @ColumnWidth(value = 20)
    private String psl;

    /**
     * 乘员
     */
    @ExcelProperty(value = "乘员", index = 37)
    @ColumnWidth(value = 20)
    private String cy;

    /**
     * 系统简介
     */
    @ExcelProperty(value = "系统简介", index = 38)
    @ColumnWidth(value = 20)
    private String xtjj;

    /**
     * 设备重量
     */
    @ExcelProperty(value = "设备重量", index = 39)
    @ColumnWidth(value = 20)
    private String sbzl;

    /**
     * 目标侦察能力-能见度条件
     */
    @ExcelProperty(value = "目标侦察能力-能见度条件", index = 40)
    @ColumnWidth(value = 20)
    private String mbzcnlNjdtj;

    /**
     * 目标侦察能力-侦察识别距离
     */
    @ExcelProperty(value = "目标侦察能力-侦察识别距离", index = 41)
    @ColumnWidth(value = 20)
    private String mbzcnlZcsbjl;

    /**
     * 测距能力-能见度条件
     */
    @ExcelProperty(value = "测距能力-能见度条件", index = 42)
    @ColumnWidth(value = 20)
    private String cjnlNjdtj;

    /**
     * 测距能力-最远测距距离
     */
    @ExcelProperty(value = "测距能力-最远测距距离", index = 43)
    @ColumnWidth(value = 20)
    private String cjnlZytcjl;

    /**
     * 测距能力-测距精度
     */
    @ExcelProperty(value = "测距能力-测距精度", index = 44)
    @ColumnWidth(value = 20)
    private String cjnlCjjd;

    /**
     * 连续工作时长
     */
    @ExcelProperty(value = "连续工作时长", index = 45)
    @ColumnWidth(value = 20)
    private String lxgzsc;

    /**
     * 展开和撤收时间
     */
    @ExcelProperty(value = "展开和撤收时间", index = 46)
    @ColumnWidth(value = 20)
    private String zkhcssj;

    /**
     * 遥控距离
     */
    @ExcelProperty(value = "遥控距离", index = 47)
    @ColumnWidth(value = 20)
    private String ykjl;
    /**
     * 设备机动速度
     */
    @ExcelProperty(value = "设备机动速度", index = 48)
    @ColumnWidth(value = 20)
    private String sdjdsd;

    /**
     * 侦察范围
     */
    @ExcelProperty(value = "侦察范围", index = 49)
    @ColumnWidth(value = 20)
    private String zcfw;

    /**
     * 平时轨道
     */
    @ExcelProperty(value = "平时轨道", index = 50)
    @ColumnWidth(value = 20)
    private String psgd;

    /**
     * 应急轨道
     */
    @ExcelProperty(value = "应急轨道", index = 51)
    @ColumnWidth(value = 20)
    private String yjgd;

    /**
     * 重访周期
     */
    @ExcelProperty(value = "重访周期", index = 52)
    @ColumnWidth(value = 20)
    private String cfzq;

    /**
     * 军队标号
     */
    @ExcelProperty(value = "军队标号", index = 53)
    @ColumnWidth(value = 20)
    private String jdbh;

    /**
     * 三维模型ID
     */
    @ExcelProperty(value = "三维模型ID", index = 54)
    @ColumnWidth(value = 20)
    private String swjmId;

    /**
     * 三维模型名称
     */
    @ExcelProperty(value = "三维模型名称", index = 55)
    @ColumnWidth(value = 20)
    private String swmx;

    /**
     * 国别
     */
    @ExcelProperty(value = "国别", index = 56)
    @ColumnWidth(value = 20)
    private String country;

}
