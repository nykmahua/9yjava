package com.vire.code.evaluate.consts.enums;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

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
    OIL_TEMP_PITCH_SCORE("OilTempPitchScore", "滑油温度不达标进入桨距标定"),
    OIL_TEMP_TAKEOFF_SCORE("OilTempTakeoffScore", "滑油温度不达标即起飞"),
    ENTER_RUNWAY_SCORE("EnterRunwayScore", "驶入跑道未确认航线航点"),
    RPM_OVER_SCORE("RpmOverScore", "发动机转速过高"),
    GLIDE_BRAKING_SCORE("GlideBrakingScore", "滑降前未点击刹车增"),
    RANGING_SCORE("RangingScore", "测距评分"),
    POWER_ON_MANUAL_SCORE("PowerOnManualScore", "上电手动评分"),
    TRACK_LOST_SCORE("TrackLostScore", "统计跟踪丢失次数"),
    TARGET_REL_HEIGHT_SCORE("TargetRelHeightScore", "目标距离小于阈值"),
    SPEED_EXCEEDED_SCORE("SpeedExceededScore", "导弹释放速度超限"),
    ITEM_72_SCORE("Item72Score", "目标速度大于阈值"),
    FIND_TOTAL("redDetectdBlueCount", "目标发现率"),
    HIT_TOTAL("redMissileHitBlueCount", "打击命中率"),
    DAMAGE_FACTOR("damageFactor", "毁伤评分"),
    INCORRECT_SCORE("InCorrectScore", "错误的导弹类型"),
    WORKING_POWER_OFF("WorkingPowerOff", "测距工作中直接断电"),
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
        Set<String> keys = new LinkedHashSet<>();
        for (CsvItemMappingEnum value : CsvItemMappingEnum.values()) {
            keys.add(value.csvHeaderName);
        }
        return new ArrayList<>(keys);
    }

    /**
     * CSV字段名统一使用小写进行比较，兼容大小写和首尾空格不规范的情况。
     */
    public static String normalizeKey(String key) {
        if (key == null) {
            return null;
        }
        return key.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * 根据忽略大小写的字段名获取协议约定的标准字段名。
     */
    public static String getCanonicalKey(String key) {
        String normalizedKey = normalizeKey(key);
        for (CsvItemMappingEnum value : CsvItemMappingEnum.values()) {
            if (normalizeKey(value.csvHeaderName).equals(normalizedKey)) {
                return value.csvHeaderName;
            }
        }
        return key == null ? null : key.trim();
    }

}
