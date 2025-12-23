package com.vire.code.scenario.core.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ZipUtils {

    public static void writeFile(ZipOutputStream zos,String path,String content) throws IOException {

        ZipEntry entry = new ZipEntry(path);
        zos.putNextEntry(entry);

        zos.write(content.getBytes(StandardCharsets.UTF_8));

        zos.closeEntry();
    }
}
