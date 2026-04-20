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

package com.vire.code.scenario.plugin.init;

import com.vire.code.base.automigration.SchemaHistoryManager;
import com.vire.code.base.automigration.entity.SchemaHistory;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.scenario.plugin.entity.model.PluginMarket;
import com.vire.code.scenario.plugin.service.IPluginMarketService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@Slf4j
public class InitPlugins implements ApplicationRunner {

    @Autowired
    private SchemaHistoryManager historyManager;

    @Autowired
    private IPluginMarketService pluginMarketService;

    public static final String PLUGIN_SCRIPT = "插件市场数据";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) throws Exception {
        log.info("导入插件市场数据...");

        LoginUtil.cacheUser(CommonConstants.ADMIN_USER_ID);
        SchemaHistory history = new SchemaHistory();
        history.setVersion("");

        history.setDescription("导入插件市场数据");
        history.setInstalledBy("system");
        history.setScript(PLUGIN_SCRIPT);

        historyManager.checkScriptThenRunAndSaveHistory(history, () -> {
            Exception exception = null;
            try {
                importPluginData();
            } catch (Exception e) {
                log.error("插件数据导入失败", e);
                exception = e;
            }
            if (exception != null) {
                throw new RuntimeException(exception);
            }
            log.info("插件市场数据导入成功!");
        });

    }

    private void importPluginData() throws IOException {
        Resource pluginResource = new ClassPathResource("migrationData/plugins.zip");
        if (!pluginResource.exists()) {
            return;
        }

        List<PluginGroup> groups = new ArrayList<>();
        Map<String, String> imagePathMap = new HashMap<>();
        Map<String, String> markdownMap = new HashMap<>();
        try (ZipArchiveInputStream zis = new ZipArchiveInputStream(pluginResource.getInputStream())) {
            ZipArchiveEntry entry;
            while ((entry = zis.getNextZipEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }
                String entryName = entry.getName();
                byte[] data = IOUtils.toByteArray(zis);
                if (entryName.equals("manifest.json")) {
                    groups = JacksonUtil.readListValue(data, PluginGroup.class);
                } else if (StringUtils.endsWithAny(StringUtils.lowerCase(entryName), ".png", ".jpg", ".gif")) {
                    String imagePath = uploadImage(data);
                    imagePathMap.put(entryName, imagePath);
                } else if (StringUtils.endsWithIgnoreCase(entryName, ".md")) {
                    markdownMap.put(entryName, IOUtils.toString(data, "UTF-8"));
                }
            }
        }

        List<PluginMarket> addedPlugins = new ArrayList<>();
        for (PluginGroup group : groups) {
            int sort = 1;
            for (Plugin plugin : group.getPlugins()) {
                PluginMarket p = new PluginMarket();
                p.setName(plugin.getLabel());
                p.setSign(plugin.getValue());
                p.setIcon(plugin.getIcon());
                p.setEnable(plugin.getEnable());
                try {
                    String markdown = markdownMap.get(plugin.getMarkdown());
                    String description = getDescription(markdown, imagePathMap);
                    p.setDescription(description);
                } catch (Exception e) {
                    log.info("插件{}-{}获取描述失败", group.getName(), plugin.getLabel());
                    log.error(e.getMessage(), e);
                }
                p.setReleaseTime(LocalDateTime.parse(plugin.getReleaseTime()));
                p.setPluginType(group.getType());
                p.setSort(sort++);
                p.setIsVisible(p.getEnable());

                addedPlugins.add(p);
            }
        }
        pluginMarketService.saveBatch(addedPlugins);
    }

    private String getDescription(String markdown, Map<String, String> imagePathMap) throws IOException {
        return handleMarkdownImg(markdown, imagePathMap);
    }

    Pattern markdownImgPicRegexp =
            Pattern.compile("!\\[[^]]*]\\((?<filename>.*?)(?=[\")])(?<optionalpart>\".*\")?\\)");

    private String handleMarkdownImg(String text, Map<String, String> imagePathMap) throws IOException {
        StringBuffer sb = new StringBuffer();
        Matcher matcher = markdownImgPicRegexp.matcher(text);
        while (matcher.find()) {
            String filename = matcher.group("filename");
            if (filename == null || StringUtils.startsWithAny(filename, "http", "https", "/")) {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group(0)));
                continue;
            }

            String imagePath = null;
            for (String path : imagePathMap.keySet()) {
                if (filename.endsWith(path)) {
                    imagePath = imagePathMap.get(path);
                }
            }
            if (imagePath == null) {
                continue;
            }

            String newUrl = "/scenario-service/plugin-market/get-image/" + URLEncoder.encode(imagePath, "utf-8");
            String newTag = matcher.group(0).replace(filename, newUrl);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(newTag));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private String uploadImage(byte[] data) {
        MockMultipartFile multipartFile = new MockMultipartFile("file", "image.png",
                "image/png", data);
        return pluginMarketService.upload(multipartFile);
    }

}
