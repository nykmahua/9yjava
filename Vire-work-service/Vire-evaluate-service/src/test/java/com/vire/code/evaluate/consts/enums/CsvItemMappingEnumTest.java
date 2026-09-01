package com.vire.code.evaluate.consts.enums;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CsvItemMappingEnumTest {

    @Test
    void shouldUseScoreKeysFromCsvProtocol() {
        Assertions.assertEquals("RpmOverScore",
                CsvItemMappingEnum.getHeaderItemMap().get("发动机转速过高"));
        Assertions.assertEquals("TargetRelHeightScore",
                CsvItemMappingEnum.getHeaderItemMap().get("距目标相对高度"));
        Assertions.assertEquals("redDetectdBlueCount",
                CsvItemMappingEnum.getHeaderItemMap().get("目标发现率"));
        Assertions.assertEquals("redMissileHitBlueCount",
                CsvItemMappingEnum.getHeaderItemMap().get("打击命中率"));
        Assertions.assertEquals("damageFactor",
                CsvItemMappingEnum.getHeaderItemMap().get("毁伤评分"));
    }

    @Test
    void shouldCompareCsvKeysIgnoringCaseAndWhitespace() {
        Assertions.assertEquals("reddetectdbluecount",
                CsvItemMappingEnum.normalizeKey("  redDetectdBlueCount "));
        Assertions.assertEquals("redDetectdBlueCount",
                CsvItemMappingEnum.getCanonicalKey("REDDETECTDBLUECOUNT"));
    }
}
