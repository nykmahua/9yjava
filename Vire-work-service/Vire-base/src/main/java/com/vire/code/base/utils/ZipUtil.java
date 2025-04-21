package com.vire.code.base.utils;

import cn.hutool.core.compress.ZipWriter;
import cn.hutool.core.util.CharsetUtil;
import com.vire.code.exception.ServiceException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.function.Function;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/13 14:50
 */
@Slf4j
public class ZipUtil {

    public static <T> void serialFileToZip(OutputStream outputStream, List<T> originDataList, Function<T, List<FileInfo>> consumer) {
        try (
            // ZipWriter的close会确保输出流finish和close
            final ZipWriter zipWriter = new ZipWriter(cn.hutool.core.util.ZipUtil.getZipOutputStream(outputStream, CharsetUtil.defaultCharset()))) {
            for (T originData : originDataList) {
                try {
                    List<FileInfo> applys = consumer.apply(originData);
                    // 输入流会被关闭
                    applys.forEach(it -> {
                        zipWriter.add(it.getPath(), it.getInputStream());
                    });
                } catch (Exception e) {
                    log.error("从文件服务器获取文件输出流异常", e);
                    throw new ServiceException("获取文件异常");
                }
            }
        }
    }

    @Data
    public static class FileInfo {
        private InputStream inputStream;
        private String path;

        public FileInfo(InputStream inputStream, String path) {
            this.inputStream = inputStream;
            this.path = path;
        }
    }
}
