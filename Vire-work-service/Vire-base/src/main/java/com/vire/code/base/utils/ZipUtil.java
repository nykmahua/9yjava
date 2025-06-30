package com.vire.code.base.utils;

import cn.hutool.core.compress.ZipWriter;
import cn.hutool.core.exceptions.UtilException;
import cn.hutool.core.util.CharsetUtil;
import com.vire.code.exception.ServiceException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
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

    /**
     * 增加GBK编码尝试解压压缩包
     *
     * @param zipFile
     * @param outFile
     * @return
     * @throws UtilException
     */
    public static File unzip(File zipFile, File outFile) throws UtilException {
        try {
            return cn.hutool.core.util.ZipUtil.unzip(zipFile, outFile);
        } catch (Exception e) {
            // 压缩包编码出现问题, 尝试用GBK再次解压
            if (e instanceof IllegalArgumentException && e.getMessage().contains("MALFORMED")) {
                return cn.hutool.core.util.ZipUtil.unzip(zipFile, outFile, Charset.forName("GBK"));
            } else {
                throw e;
            }
        }
    }
}
