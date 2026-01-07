package com.vire.code.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 平台类型分类枚举
 */
@Getter
@AllArgsConstructor
public enum PlatformTypeCategoryEnum {

    AERIAL_PLATFORM("空中平台","aircraft"),
    SURFACE_PLATFORM("水面平台","aircraft-carrier"),
    UNDERWATER_PLATFORM("水下平台","submarine"),
    GROUND_PLATFORM("地面平台","tank"),
    SPACE_PLATFORM("太空平台","satellite"),
    WEAPON_PLATFORM("武器平台","subassembly-weapon"),
    OTHER_PLATFORM("其他平台","aircraft")
    ;

    private final String categoryName;

    private final String categoryICON;

    public static String getCategoryName(String categoryICON) {
        for (PlatformTypeCategoryEnum value : values()) {
            if (value.categoryICON.equals(categoryICON)) {
                return value.getCategoryName();
            }
        }
        return null;
    }
}
