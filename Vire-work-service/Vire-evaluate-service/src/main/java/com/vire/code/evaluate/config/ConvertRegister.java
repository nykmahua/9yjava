package com.vire.code.evaluate.config;

import cn.hutool.core.convert.ConverterRegistry;
import cn.hutool.core.lang.TypeReference;
import com.vire.code.evaluate.common.MapStringConverter;
import com.vire.code.evaluate.common.StringMapConverter;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.util.Map;

/**
 * <p>
 * 注册hutool类型转化器
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/19 8:19
 */
@Configuration
public class ConvertRegister {
    @PostConstruct
    public static void registerMapConvert() {
        ConverterRegistry instance = ConverterRegistry.getInstance();
        instance.putCustom(String.class, new MapStringConverter());

        TypeReference<Map<String, Object>> t1 = new TypeReference<Map<String, Object>>() {
        };
        TypeReference<Map<String, String>> t2 = new TypeReference<Map<String, String>>() {
        };
        TypeReference<Map<Object, Object>> t3 = new TypeReference<Map<Object, Object>>() {
        };
        TypeReference<Map<?, ?>> t4 = new TypeReference<Map<?, ?>>() {
        };
        instance.putCustom(Map.class, new StringMapConverter(Map.class));
        instance.putCustom(t1.getType(), new StringMapConverter(Map.class));
        instance.putCustom(t2.getType(), new StringMapConverter(Map.class));
        instance.putCustom(t3.getType(), new StringMapConverter(Map.class));
        instance.putCustom(t4.getType(), new StringMapConverter(Map.class));
    }
}
