package com.vire.code.scenario.elevation.utils;

import com.vire.code.exception.ServiceException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

class SafeZipExtractorTest {

    @TempDir
    Path tempDirectory;

    @Test
    void shouldExtractFilesInsideTargetDirectory() throws IOException {
        byte[] zip = createZip("terrain/data.tif", "test-data");
        Path target = tempDirectory.resolve("gisTif/demo");

        int fileCount = SafeZipExtractor.extract(new ByteArrayInputStream(zip), target);

        Assertions.assertEquals(1, fileCount);
        Assertions.assertEquals("test-data",
                new String(Files.readAllBytes(target.resolve("terrain/data.tif")), StandardCharsets.UTF_8));
    }

    @Test
    void shouldRejectZipSlipPath() throws IOException {
        byte[] zip = createZip("../outside.tif", "test-data");
        Path target = tempDirectory.resolve("gisTif/demo");

        Assertions.assertThrows(ServiceException.class,
                () -> SafeZipExtractor.extract(new ByteArrayInputStream(zip), target));
        Assertions.assertFalse(Files.exists(tempDirectory.resolve("gisTif/outside.tif")));
    }

    private static byte[] createZip(String entryName, String content) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try (ZipOutputStream zipOutputStream = new ZipOutputStream(outputStream)) {
            zipOutputStream.putNextEntry(new ZipEntry(entryName));
            zipOutputStream.write(content.getBytes(StandardCharsets.UTF_8));
            zipOutputStream.closeEntry();
        }
        return outputStream.toByteArray();
    }
}
