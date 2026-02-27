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
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.springframework.core.io.Resource;

import java.io.*;
import java.nio.file.Files;
import java.util.function.BiConsumer;

@Slf4j
public class XZipUtil {

    public static void unzip(File source, File target) {
        try (InputStream sourceInput = Files.newInputStream(source.toPath())) {
            unzip(sourceInput, target);
        } catch (IOException e) {
            log.error("解压失败", e);
            throw new ServiceException("解压失败");
        }
    }

    public static void unzip(InputStream source, File target) {
        if (!target.isDirectory()) {
            throw new ServiceException("解压目录为文件");
        }
        if (!target.exists()) {
            boolean ok = target.mkdirs();
            if (!ok) {
                throw new ServiceException("创建解压目录失败");
            }
        }
        try (ZipArchiveInputStream zis = new ZipArchiveInputStream(new BufferedInputStream(source, 1 << 20))) {
            ArchiveEntry entry;
            byte[] buf = new byte[1 << 20];
            while ((entry = zis.getNextEntry()) != null) {
                File file = new File(target.getPath() + "/" + entry.getName());
                if (file.exists()) {
                    continue;
                }
                if (entry.isDirectory() && !file.exists()) {
                    Files.createDirectories(file.toPath());
                } else {
                    Files.createDirectories(file.toPath().getParent());
                    try (OutputStream os = new BufferedOutputStream(Files.newOutputStream(file.toPath()), 1 << 20)) {
                        int len;
                        while ((len = zis.read(buf)) != -1) {
                            os.write(buf, 0, len);
                        }
                    }
                }
            }
        } catch (IOException e) {
            log.error("解压失败", e);
            throw new ServiceException("解压失败");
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
