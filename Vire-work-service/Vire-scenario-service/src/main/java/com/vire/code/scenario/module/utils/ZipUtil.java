package com.vire.code.scenario.module.utils;

import cn.hutool.core.lang.Assert;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.compress.archivers.zip.ZipFile;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/6 16:37
 */
@Slf4j
public class ZipUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(ZipUtil.class);

    public static List<ZipArchiveEntry> unzip(File src, File outDir) {
        return unzip(src, outDir, "GBK");
    }

    public static List<ZipArchiveEntry> unzip(File src, File outDir, String encoding) {

        ArrayList<ZipArchiveEntry> entryList = new ArrayList<>();
        try (ZipFile zipFile = new ZipFile(src, encoding)) {
            //创建文件夹
            if (!outDir.exists()) {
                boolean ok = outDir.mkdirs();
                if (!ok) {
                    throw new ServiceException("创建解压目录失败");
                }
            }
            Enumeration<ZipArchiveEntry> entries = zipFile.getEntries();
            while (entries.hasMoreElements()) {
                ZipArchiveEntry element = entries.nextElement();
                entryList.add(element);
                //解压到目录
                File file = new File(outDir.getPath() + "/" + element.getName());
                if (element.isDirectory() && !file.exists()) {
                    Assert.isTrue(file.mkdirs());
                } else {
                    File parent = new File(file.getParent());
                    if (!parent.exists()) {
                        Assert.isTrue(parent.mkdirs());
                    }
                    if (file.exists()) {
                        continue;
                    }
                    Assert.isTrue(file.createNewFile());
                    try (InputStream inputStream = zipFile.getInputStream(element);
                         OutputStream fos = Files.newOutputStream(file.toPath())) {
                        IOUtils.copy(inputStream, fos);
                    }
                }
            }
            return entryList;
        } catch (IOException e) {
            LOGGER.error("解压失败", e);
        }
        if (StandardCharsets.UTF_8.name().equals(encoding)) {
            return Collections.emptyList();
        }
        LOGGER.info("尝试使用utf8编码进行解压");
        return unzip(src, outDir, StandardCharsets.UTF_8.name());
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
        try (ZipArchiveInputStream zis = new ZipArchiveInputStream(new BufferedInputStream(source, 63 * 1024))) {
            ArchiveEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                File file = new File(target.getPath() + "/" + entry.getName());
                if (file.exists()) {
                    continue;
                }
                if (entry.isDirectory() && !file.exists()) {
                    FileUtils.forceMkdir(file);
                } else {
                    File parent = new File(file.getParent());
                    if (!parent.exists()) {
                        FileUtils.forceMkdir(parent);
                    }
                    try (OutputStream fos = new BufferedOutputStream(Files.newOutputStream(file.toPath()), 64 * 1024)) {
                        IOUtils.copy(zis, fos, 64 * 1024);
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("解压失败", e);
            throw new ServiceException("解压失败");
        }
    }

    public static Path unzipToTemp(InputStream source) {
        Path dir;
        try {
            dir = Files.createTempDirectory("vire-");
        } catch (IOException e) {
            log.error("创建临时目录失败");
            throw new ServiceException("创建临时目录失败");
        }
        unzip(source, dir.toFile());
        return dir;
    }

    public static void zipFile(File src, OutputStream os, boolean skipRoot) throws IOException {
        ZipArchiveOutputStream zout = new ZipArchiveOutputStream(os);
        zout.setEncoding(StandardCharsets.UTF_8.name());
        zipFile(src, zout, "", skipRoot);
        zout.finish();
    }

    private static void zipFile(File src, ZipArchiveOutputStream zos, String basePath, boolean skipRoot) throws IOException {
        String entryName = basePath + src.getName();
        if (src.isDirectory()) {
            if (!(skipRoot && "".equals(basePath))) {
                if (!entryName.endsWith("/")) {
                    entryName += "/";
                }
                ArchiveEntry entry = new ZipArchiveEntry(entryName);
                zos.putArchiveEntry(entry);
                zos.closeArchiveEntry();
            }

            File[] files = src.listFiles();
            if (files == null) {
                return;
            }

            for (File file : files) {
                String nextEntryName = (skipRoot && "".equals(basePath)) ? "" : entryName;
                zipFile(file, zos, nextEntryName, false);
            }
        } else {
            ArchiveEntry entry = new ZipArchiveEntry(src, entryName);
            zos.putArchiveEntry(entry);
            try (InputStream inputStream = Files.newInputStream(src.toPath())) {
                IOUtils.copy(inputStream, zos);
            }
            zos.closeArchiveEntry();
        }
    }

    public static void main(String[] args) {
        File file = new File("C:\\Users\\vire\\Desktop\\upload\\modelLibrary\\vire_model-2.zip");
        File out = new File("C:\\Users\\vire\\Desktop\\upload\\modelLibrary\\extra");
        List<ZipArchiveEntry> unzip = unzip(file, out);
        System.out.println(unzip);
    }

}
