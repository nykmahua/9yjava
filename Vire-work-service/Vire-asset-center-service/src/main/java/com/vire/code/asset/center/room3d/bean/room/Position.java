package com.vire.code.asset.center.room3d.bean.room;

import lombok.Getter;

/**
 * 位置枚举
 */
@Getter
public enum Position {
    INSIDE("在区域内"), //2D投影在区域内
    ABOVE("在区域上方"),//在区域内但高于区域
    BLOW("在区域下方"), //在区域内但低于区域
    OUTSIDE("在区域外"); //2D投影不在区域内
    private final String desc;
    Position(String desc) {
        this.desc = desc;
    }

}
