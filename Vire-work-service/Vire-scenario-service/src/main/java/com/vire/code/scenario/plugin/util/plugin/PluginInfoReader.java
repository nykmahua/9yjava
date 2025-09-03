package com.vire.code.scenario.plugin.util.plugin;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class PluginInfoReader {

    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public static PluginInfo read(InputStream is) throws IOException {
        byte[] data = IOUtils.toByteArray(is);
        PluginInfo pluginInfo = readConfig(data);
        if (pluginInfo != null) {
            String cover = pluginInfo.getCover();
            if (StringUtils.isNotEmpty(cover)) {
                byte[] coverData = readCover(data, cover);
                pluginInfo.setCoverData(coverData);
            }
        }
        return pluginInfo;
    }

    private static PluginInfo readConfig(byte[] pluginData) throws IOException {
        ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(pluginData));
        PluginInfo pluginInfo = new PluginInfo();
        ZipEntry entry;
        while ((entry = zis.getNextEntry()) != null) {
            if (entry.isDirectory()) {
                zis.closeEntry();
                continue;
            }
            String name = entry.getName();
            if (name.equals("plugin.json")) {
                byte[] data = IOUtils.toByteArray(zis);
                pluginInfo = mapper.readValue(data, PluginInfo.class);
                zis.closeEntry();
                break;
            }
        }
        return pluginInfo;
    }

    private static byte[] readCover(byte[] pluginData, String path) throws IOException {
        ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(pluginData));
        ZipEntry entry;
        byte[] coverData = null;
        while ((entry = zis.getNextEntry()) != null) {
            if (entry.isDirectory()) {
                zis.closeEntry();
                continue;
            }
            String name = entry.getName();
            if (name.equals(path)) {
                coverData = IOUtils.toByteArray(zis);
                zis.closeEntry();
                break;
            }
        }
        return coverData;
    }

}
