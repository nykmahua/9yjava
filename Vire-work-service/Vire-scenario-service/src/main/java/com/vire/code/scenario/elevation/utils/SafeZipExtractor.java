package com.vire.code.scenario.elevation.utils;

import com.vire.code.exception.ServiceException;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class SafeZipExtractor {

    private static final int MAX_ENTRY_COUNT = 100000;

    private SafeZipExtractor() {
    }

    public static int extract(InputStream inputStream, Path targetDirectory) throws IOException {
        Path normalizedTarget = targetDirectory.toAbsolutePath().normalize();
        Files.createDirectories(normalizedTarget);

        int fileCount = 0;
        int entryCount = 0;
        try (ZipInputStream zipInputStream = new ZipInputStream(new BufferedInputStream(inputStream))) {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                entryCount++;
                if (entryCount > MAX_ENTRY_COUNT) {
                    throw new ServiceException("压缩包内文件数量过多");
                }

                String entryName = entry.getName().replace('\\', '/');
                Path outputPath = normalizedTarget.resolve(entryName).normalize();
                if (!outputPath.startsWith(normalizedTarget)) {
                    throw new ServiceException("压缩包包含非法路径");
                }

                if (entry.isDirectory()) {
                    Files.createDirectories(outputPath);
                } else {
                    Path parent = outputPath.getParent();
                    if (parent != null) {
                        Files.createDirectories(parent);
                    }
                    Files.copy(zipInputStream, outputPath, StandardCopyOption.REPLACE_EXISTING);
                    fileCount++;
                }
                zipInputStream.closeEntry();
            }
        }

        if (fileCount == 0) {
            throw new ServiceException("压缩包中没有可用文件");
        }
        return fileCount;
    }
}
