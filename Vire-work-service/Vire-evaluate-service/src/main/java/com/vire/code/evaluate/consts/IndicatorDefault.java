package com.vire.code.evaluate.consts;

import cn.hutool.json.JSONUtil;

import java.util.HashMap;

/**
 * <p>
 * 指标属性默认值
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/16 11:04
 */
public class IndicatorDefault {
    public static final String DEFAULT_PROPERTIES;

    static {
        HashMap<Object, Object> map = new HashMap<>();
        map.put("type", "double");
        //默认无最大最小值
        map.put("min", null);
        map.put("max", null);
        map.put("aimValue", 1d);
        map.put("correlation", 0);
        DEFAULT_PROPERTIES = JSONUtil.toJsonStr(map);
    }
}