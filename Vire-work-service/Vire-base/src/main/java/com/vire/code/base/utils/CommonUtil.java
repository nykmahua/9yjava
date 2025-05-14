package com.vire.code.base.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ModifierUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.URLUtil;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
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

    public static Path getTmpPath(String... subNames) {
        return Paths.get(FileUtil.getTmpDirPath(), subNames);
    }


    public static void extraResourceToPath(String resourcePath, Path binPath) {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        try {
            ClassPathResource pathResource = new ClassPathResource(resourcePath);
            if (pathResource.isReadable()) {
                File file = binPath.resolve(Objects.requireNonNull(pathResource.getFilename())).toFile();
                FileUtil.writeFromStream(pathResource.getInputStream(), file);
                return;
            }
            URI uri = pathResource.getURI();
            Path basePath = pathInJar(uri);
            Resource[] resources = resolver.getResources("classpath:" + resourcePath + "/**/*");
            for (Resource resource : resources) {
                Path path = pathInJar(resource.getURI());
                Path filePath = binPath.resolve(basePath.relativize(path));
                if (resource.isReadable()) {
                    FileUtil.writeFromStream(resource.getInputStream(), filePath.toFile());
                } else {
                    FileUtil.mkdir(filePath);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static Path pathInJar(URI uri) {
        if (uri.getScheme().equalsIgnoreCase("jar")) {
            String splitStr = "jar!";
            String uriString = uri.toString();
            return Paths.get(uriString.substring(uriString.indexOf(splitStr) + splitStr.length()));
        } else {
            return Paths.get(uri);
        }
    }

}
