package com.vire.code.scenario.module.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;

class ZipUtilTest {
    @Test
    void zipFile() throws IOException {
        URL dir = getClass().getClassLoader().getResource("");
        Assertions.assertDoesNotThrow(() -> {
            String path = getClass().getClassLoader().getResource("testData/zipDir").getFile();
            ZipUtil.zipFile(new File(path), Files.newOutputStream(Paths.get(Paths.get(dir.toURI()).toAbsolutePath().toString(), "test.zip")), true);
        });
    }
}