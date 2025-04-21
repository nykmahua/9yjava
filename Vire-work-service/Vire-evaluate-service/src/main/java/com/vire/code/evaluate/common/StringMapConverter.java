package com.vire.code.evaluate.common;

import cn.hutool.core.convert.impl.MapConverter;
import cn.hutool.json.JSONUtil;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * <p>
 *
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/18 17:01
 */

@SuppressWarnings("rawtypes")
public class StringMapConverter extends MapConverter {
    public StringMapConverter(Type mapType) {
        super(mapType);
    }

    public StringMapConverter(Type mapType, Type keyType, Type valueType) {
        super(mapType, keyType, valueType);
    }

    @Override
    protected Map<?, ?> convertInternal(Object value) {
        if (value instanceof String) {
            try {
                Map map = JSONUtil.toBean(value.toString(), Map.class);
                return map;
            } catch (Exception ignored) {
            }
        }
        return super.convertInternal(value);
    }
}
