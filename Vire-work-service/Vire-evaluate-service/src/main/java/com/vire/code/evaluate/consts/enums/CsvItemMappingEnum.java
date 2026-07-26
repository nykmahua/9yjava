package com.vire.code.evaluate.consts.enums;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum CsvItemMappingEnum {



    RC("RC", "转速"),
    TARGET_HEIGHT("targetHight", "目标高度"),
    VG_NORTH("VgNorth", "融合北向速度"),
    VG_EAST("VgEast", "融合东向速度"),
    VU("Vu", "融合天向速度"),
    RED_DETECT_BLUE_COUNT("redDetectdBlueCount", "发现数"),
    BLUE_TOTAL_TARGET_COUNT("blueTotalTargetCount", "目标总数"),
    RED_MISSILE_HIT_BLUE_COUNT("redMissileHitBlueCount", "命中数"),
    RED_MISSILE_FILE_COUNT("redMissileFireCount", "投放总数"),

    /** 目前使用的映射 **/
    OilTempPitchScore("OilTempPitchScore", "滑油温度不达标进入桨距标定"),
    OilTempTakeoffScore("OilTempTakeoffScore", "滑油温度不达标即起飞"),
    EnterRunwayScore("EnterRunwayScore", "驶入跑道未确认航线航点"),
    RangingScore("RangingScore", "发动机转速过高"),
    RangingScoreCount("RangingScore-count", "测距工作中直接断电"),
    TrackLostScoreCount("TrackLostScore-count", "统计跟踪丢失次数"),
    TargetRelHeightScore("TargetRelHeightScore", "目标距离小于阈值"),
    TargetRelspeedtScore("TargetRelspeedtScore", "目标速度大于阈值"),
    FindTotal("redDetectdBlueCount", "目标发现率"),
    HitTotal("redMissileHitBlueCount", "打击命中率"),
    DesScore("damageFactor", "毁伤评分"),
    ShaChe("shache", "滑降前未点击刹车增"),
    ShiFang("shifang", "导弹释放速度超限"),
    /** 结尾 **/

    FIND_TARGET_NUM("findTargetNum", "发现目标数量"),
    TARGET_COUNT("targetCount", "目标总数量");

    private final String csvHeaderName;
    private final String itemName;

    CsvItemMappingEnum(String csvHeaderName, String itemName) {
        this.csvHeaderName = csvHeaderName;
        this.itemName = itemName;
    }

    public static Map<String, String> getHeaderItemMap() {
        Map<String, String> headerItemMap = new HashMap<>();
        for (CsvItemMappingEnum value : CsvItemMappingEnum.values()) {
            headerItemMap.put(value.itemName, value.csvHeaderName);
        }
        return headerItemMap;
    }

    public static List<String> getKeys() {
        List<String> keys = new ArrayList<>();
        for (CsvItemMappingEnum value : CsvItemMappingEnum.values()) {
            keys.add(value.csvHeaderName);
        }
        return keys;
    }

}
