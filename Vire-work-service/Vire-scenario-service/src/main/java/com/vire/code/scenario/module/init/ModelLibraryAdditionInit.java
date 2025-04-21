package com.vire.code.scenario.module.init;

import cn.hutool.core.io.IoUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.scenario.module.entity.dto.ComponentInfo;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.entity.model.ModelLibraryCommit;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.enums.ParaModuleIsDeletedEnum;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.function.Consumer;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/28 11:35
 */
//@Component
@Slf4j
@Order(value = 3)
public class ModelLibraryAdditionInit implements ApplicationRunner {

    @Autowired
    private IModelLibraryService modelLibraryService;
    @Autowired
    private IParaModuleService moduleService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            String name = "示例模型库";
            ModelLibrary library = modelLibraryService.lambdaQuery()
                    .eq(ModelLibrary::getName, name)
                    .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                    .one();
            if (library == null) {
                return;
            }

            ModelLibraryCommit modelLibraryCommit = modelLibraryService.addCommit(library.getUniqueId(), "增加演示模型");
            Consumer<ComponentInfo> componentInfoConsumer = moduleService.consumerComponentInfoWhenUpload(null, library.getId(), library.getUniqueId(), modelLibraryCommit.getId(), Collections.emptyMap());
            ClassPathResource classPathResource = new ClassPathResource("module/additional/module/VIRE_NAVIGATION_MODEL.json");
            try (InputStream inputStream = classPathResource.getInputStream()) {
                String paraModuleJson = IoUtil.read(inputStream, false).toString(StandardCharsets.UTF_8);
                ComponentInfo componentInfo = JsonObjectUtil.readValue(paraModuleJson, ComponentInfo.class);

                int count = moduleService.count(new LambdaQueryWrapper<ParaModule>()
                        .eq(ParaModule::getModule, componentInfo.getParaModule().getModule())
                        .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                        .eq(ParaModule::getLibraryId, library.getId()));
                if (count <= 0) {
                    componentInfoConsumer.accept(componentInfo);
                }
            } catch (Exception e) {
                log.error("增加演示模型异常", e);
            }
        } catch (Exception ignore) {

        }
    }

}
