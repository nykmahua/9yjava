package com.vire.code.evaluate.common;

import cn.hutool.core.convert.impl.StringConverter;
import cn.hutool.json.JSONUtil;

import java.util.Map;

/**
 * <p>
 *
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/18 17:18
 */
public class MapStringConverter extends StringConverter {
    @Override
    protected String convertInternal(Object value) {
        if (value instanceof Map) {
            return JSONUtil.toJsonStr(value);
        }
        return super.convertInternal(value);
    }
}
