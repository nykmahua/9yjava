package com.vire.code.scenario.scenario.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.entity.dto.ScenarioConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

@Slf4j
public class ScenarioArchiveHelper {

    private static final ObjectMapper mapper = JsonObjectUtil.getObjectMapper();

    public static ScenarioConfig readConfig(InputStream is) {
        try {
            byte[] data = readFile("scenario.vconfig", is);

            if (data == null || data.length == 0) {
                return new ScenarioConfig();
            }

            return mapper.readValue(data, ScenarioConfig.class);
        } catch (IOException e) {
            log.error("读取配置文件失败", e);
            throw new ServiceException("读取配置文件失败");
        }
    }

    public static byte[] setConfig(InputStream is, ScenarioConfig scenarioConfig) {
        try {
            byte[] data = mapper.writeValueAsBytes(scenarioConfig);
            return replaceFile(is, "scenario.vconfig", data);
        } catch (IOException e) {
            log.error("设置配置文件失败", e);
            throw new ServiceException("设置配置文件失败");
        }
    }

    private static byte[] readFile(String path, InputStream is) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(is)) {
            ZipEntry entry;
            String topLevelDir = "";
            while ((entry = zis.getNextEntry()) != null) {
                String entryName = entry.getName();

                if (StringUtils.isBlank(topLevelDir)) {
                    String[] pathSplits = StringUtils.split(entryName, "/");
                    topLevelDir = pathSplits[0];
                }

                if (StringUtils.equals(topLevelDir + "/" + path, entryName)) {
                    byte[] data = IOUtils.toByteArray(zis);
                    zis.closeEntry();
                    return data;
                }

                zis.closeEntry();
            }
        }
        return null;
    }

    private static byte[] replaceFile(InputStream oriZipInputStream, String path, byte[] newContent) throws IOException {
        ByteArrayOutputStream newZipOutStream = new ByteArrayOutputStream();
        try (ZipInputStream zis = new ZipInputStream(oriZipInputStream);
             ZipOutputStream zou = new ZipOutputStream(newZipOutStream)) {

            String topLevelDir = "";
            ZipEntry entry;

            while ((entry = zis.getNextEntry()) != null) {
                String entryName = entry.getName();

                if (StringUtils.isBlank(topLevelDir)) {
                    String[] pathSplits = StringUtils.split(entryName, "/");
                    topLevelDir = pathSplits[0];
                }

                if (StringUtils.equals(topLevelDir + "/" + path, entryName)) {
                    zis.closeEntry();
                    continue;
                }

                zou.putNextEntry(new ZipEntry(entryName));
                IOUtils.copy(zis, zou);
                zis.closeEntry();
                zou.closeEntry();
            }

            String filePath = topLevelDir + "/" + path;

            zou.putNextEntry(new ZipEntry(filePath));
            IOUtils.write(newContent, zou);
            zis.closeEntry();
            zou.closeEntry();
        }

        return newZipOutStream.toByteArray();
    }

}
