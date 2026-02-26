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

package com.vire.code.scenario.common.init;

import com.vire.code.base.automigration.SchemaHistoryManager;
import com.vire.code.base.automigration.entity.SchemaHistory;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.XZipUtil;
import com.vire.code.scenario.scenario.entity.form.DataCollectSchemeCreateRequest;
import com.vire.code.scenario.scenario.service.IDataCollectSchemeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

@Component
@Slf4j
public class InitCollectSchemes implements ApplicationRunner {

    @Autowired
    private SchemaHistoryManager historyManager;

    @Autowired
    private IDataCollectSchemeService collectSchemeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) throws Exception {
        log.info("导入采集脚本数据...");

        LoginUtil.cacheUser(CommonConstants.ADMIN_USER_ID);
        SchemaHistory history = new SchemaHistory();
        history.setVersion("");

        history.setDescription("导入采集脚本数据");
        history.setInstalledBy("system");
        history.setScript("采集脚本数据");

        historyManager.checkScriptThenRunAndSaveHistory(history, () -> {
            Exception exception = null;
            try {
                importData();
            } catch (Exception e) {
                log.error("插件数据导入失败", e);
                exception = e;
            }
            if (exception != null) {
                throw new RuntimeException(exception);
            }
            log.info("采集脚本数据导入成功!");
        });

    }

    public void importData() throws Exception {
        ClassPathResource resource = new ClassPathResource("migrationData/collect_schemes.zip");
        XZipUtil.read(resource, (stream, entry) -> {
            try {
                if (entry.isDirectory()) {
                    return;
                }
                String fileName = entry.getName();
                String template = IOUtils.toString(stream, StandardCharsets.UTF_8);
                if (!fileName.endsWith(".txt")) {
                    return;
                }

                String[] pathNames = StringUtils.split(fileName, "/");
                String name = null;
                if (pathNames.length > 0) {
                    name = pathNames[pathNames.length - 1];
                    name = FilenameUtils.removeExtension(name);
                }
                if (name == null) {
                    return;
                }

                DataCollectSchemeCreateRequest request = new DataCollectSchemeCreateRequest();
                request.setDisplayName(name);
                request.setTemplate(template);
                collectSchemeService.create(request);

                log.info("采集脚本{}导入成功", name);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }
}
