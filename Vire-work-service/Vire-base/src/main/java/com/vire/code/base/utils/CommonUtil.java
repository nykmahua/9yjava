package com.vire.code.base.utils;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ModifierUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.URLUtil;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/2 11:01
 */
public class CommonUtil {

    /**
     * 设置下载响应的文件名
     *
     * @param response 响应
     * @param fileName 文件名
     */
    public static void setHeaderFileName(HttpServletResponse response, String fileName) {
        ContentDisposition disposition = ContentDisposition.builder("attachment")
                .filename(URLUtil.encodeAll(fileName))
                .build();
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, disposition.toString());
    }

    /**
     * list转map
     */
    public static <T, K, V> Map<K, V> toMap(Collection<T> data, Function<? super T, ? extends K> keyMapper,
                                            Function<? super T, ? extends V> valueMapper) {
        if (data == null) {
            return Collections.emptyMap();
        }
        HashMap<K, V> map = new HashMap<>(data.size());
        for (T t : data) {
            K k = keyMapper.apply(t);
            V v = valueMapper.apply(t);
            map.put(k, v);
        }
        return map;
    }

    /**
     * list转map
     */
    public static <T, K> Map<K, T> toMap(Collection<T> data, Function<? super T, ? extends K> keyMapper) {
        return toMap(data, keyMapper, e -> e);
    }


    /**
     * 读取资源文件内容
     */
    public static String readResourceFile(String path) {
        ClassPathResource resource = new ClassPathResource(path);
        try (InputStream is = resource.getInputStream()) {
            return IoUtil.readUtf8(is);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 查找对象是否含有非null的属性
     */
    public static <T> boolean hasNonNullField(T bean, String... ignoreFiledNames) {
        if (null == bean) {
            return false;
        }
        for (Field field : ReflectUtil.getFields(bean.getClass())) {
            if (ModifierUtil.isStatic(field)) {
                continue;
            }
            if ((!ArrayUtil.contains(ignoreFiledNames, field.getName()))
                    && null != ReflectUtil.getFieldValue(bean, field)) {
                return true;
            }
        }
        return false;
    }

}
