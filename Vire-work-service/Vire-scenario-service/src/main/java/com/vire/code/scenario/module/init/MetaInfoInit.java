package com.vire.code.scenario.module.init;

import com.vire.code.base.automigration.SchemaHistoryManager;
import com.vire.code.base.automigration.entity.SchemaHistory;
import com.vire.code.base.common.InputStreamMultipartFile;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.scenario.module.service.IModelLibraryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/28 11:35
 */
// 不再使用模型配置数据
//@Component
//@Order(value = 1)
@Slf4j
public class MetaInfoInit implements ApplicationRunner {

    @Autowired
    private IModelLibraryService libraryService;
    @Autowired
    private SchemaHistoryManager historyManager;

    @Override
    public void run(ApplicationArguments args) {
        //使用默认的admin账户
        LoginUtil.cacheUser(1L);
        SchemaHistory history = new SchemaHistory();
        history.setVersion("");
        history.setDescription("模型库配置表.xlsx");
        history.setInstalledBy("system");
        history.setScript("模型库配置表25.01.15.001");
        historyManager.checkScriptThenRunAndSaveHistory(history, () -> {
            ClassPathResource resource = new ClassPathResource("module/metaInfo/模型库状态管理表.xlsx");
            try {
                InputStreamMultipartFile file = new InputStreamMultipartFile("file", resource.getInputStream(), "模型库配置表.xlsx", resource.contentLength());
                libraryService.supplementaryInfo(file);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

}
