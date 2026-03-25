/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.base.utils;

import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.compress.archivers.zip.ZipFile;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.core.io.Resource;

import java.io.*;
import java.nio.file.Files;
import java.util.Enumeration;
import java.util.function.BiConsumer;

@Slf4j
public class XZipUtil {

    public static void unzip(File source, File target) {
        if (!source.exists()) {
            throw new ServiceException("文件不存在");
        }

        ZipFile zipFile = null;
        try {
            zipFile = new ZipFile(target, "UTF-8");
        } catch (IOException e) {
            log.info("使用UTF-8编码解压失败，尝试使用GBK", e);
            try {
                zipFile = new ZipFile(source, "GBK");
            } catch (IOException ex) {
                log.error("使用GBK编码解压失败", e);
                throw new ServiceException("解压失败");
            }
        }

        try (ZipFile zf = zipFile) {
            Enumeration<ZipArchiveEntry> entries = zf.getEntries();
            while (entries.hasMoreElements()) {
                ZipArchiveEntry entry = entries.nextElement();

                File outFile = new File(target, entry.getName());
                if (entry.isDirectory()) {
                    outFile.mkdirs();
                    continue;
                }

                outFile.getParentFile().mkdirs();

                try (InputStream is = zf.getInputStream(entry);
                     OutputStream os = Files.newOutputStream(outFile.toPath())) {
                    byte[] buffer = new byte[8192];
                    int len;
                    while ((len = is.read()) != -1) {
                        os.write(buffer, 0, len);
                    }
                } catch (IOException e) {
                    log.error("解压失败", e);
                    throw new ServiceException("解压失败");
                }
            }
        } catch (IOException e) {
            log.error("解压失败", e);
            throw new ServiceException("解压失败");
        }
    }

    public static void unzip(InputStream source, File target) {
        File temp = null;
        try {
            temp = File.createTempFile("", ".zip");
            temp.deleteOnExit();

            try (InputStream is = new BufferedInputStream(source);
                 OutputStream os = new BufferedOutputStream(Files.newOutputStream(temp.toPath()))) {
                IOUtils.copy(is, os);
                os.flush();
            } catch (IOException e) {
                log.error("临时文件写入失败", e);
                throw new ServiceException("临时文件写入失败");
            }

            unzip(temp, target);
        } catch (IOException e) {
            log.error("解压失败", e);
            throw new ServiceException("解压失败");
        } finally {
            if (temp != null) {
                FileUtils.deleteQuietly(temp);
            }
        }
    }

    public static void read(Resource source, BiConsumer<InputStream, ZipArchiveEntry> consumer) throws IOException {
        try (InputStream stream = source.getInputStream()) {
            read(stream, consumer);
        }
    }

    public static void read(InputStream source, BiConsumer<InputStream, ZipArchiveEntry> consumer) throws IOException {
        try (ZipArchiveInputStream zis = new ZipArchiveInputStream(new BufferedInputStream(source, 1 << 20))) {
            ZipArchiveEntry entry;
            while ((entry = zis.getNextZipEntry()) != null) {
                consumer.accept(zis, entry);
            }
        }
    }

}
