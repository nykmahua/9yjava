package com.vire.code.scenario.module.service.impl;

import com.vire.code.scenario.module.constant.GlobalConst;
import com.vire.code.scenario.module.entity.excel.LibraryModelInfoImport;
import com.vire.code.scenario.module.entity.model.ModelCategoryForm;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.service.IModelCategoryFormService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

@ExtendWith(MockitoExtension.class)
class ParaModuleServiceImplTest {

    @Mock
    private IModelCategoryFormService modelCategoryFormService;

    @InjectMocks
    private ParaModuleServiceImpl paraModuleService;

    @Test
    void shouldUseDescriptionCategoryWhenCategoryExists() {
        Long libraryId = 1L;
        String showClassification = "装备模型.平台模型.地面平台";
        LibraryModelInfoImport description = new LibraryModelInfoImport();
        description.setClassification(showClassification);
        ParaModule paraModule = new ParaModule();

        Mockito.when(modelCategoryFormService.showToEngineMap(Collections.singleton(showClassification), libraryId))
                .thenReturn(Collections.singletonMap(showClassification, "实体模型.平台模型.地面平台"));

        LibraryModelInfoImport result = paraModuleService.resolveCategoryWhenImport(
                "TANK_M1A2", paraModule, description, libraryId, "library-unique-id"
        );

        assertSame(description, result);
    }

    @Test
    void shouldCreateOtherCategoryWhenDescriptionCategoryDoesNotExist() {
        Long libraryId = 1L;
        String libraryUniqueId = "library-unique-id";
        String showClassification = "装备模型.平台模型.其他";
        String engineClassification = GlobalConst.DEFAULT_OTHER_PLATFORM_ENGINE;

        LibraryModelInfoImport description = new LibraryModelInfoImport();
        description.setClassification(showClassification);
        ParaModule paraModule = new ParaModule();
        paraModule.setClassification(engineClassification);

        ModelCategoryForm platformCategory = new ModelCategoryForm();
        platformCategory.setCategoryId(10L);
        platformCategory.setShowPath("装备模型.平台模型");

        Mockito.when(modelCategoryFormService.showToEngineMap(Collections.singleton(showClassification), libraryId))
                .thenReturn(Collections.singletonMap(showClassification, null));
        Mockito.when(modelCategoryFormService.findCategory(libraryId, null, engineClassification, 2L))
                .thenReturn(null);
        Mockito.when(modelCategoryFormService.findCategory(libraryId, null, GlobalConst.DEFAULT_PLATFORM_ENGINE, 1L))
                .thenReturn(platformCategory);
        Mockito.when(modelCategoryFormService.findCategory(libraryId, null, GlobalConst.DEFAULT_OTHER_PLATFORM_ENGINE, 2L))
                .thenReturn(null);
        Mockito.when(modelCategoryFormService.save(Mockito.any(ModelCategoryForm.class))).thenReturn(true);

        LibraryModelInfoImport result = paraModuleService.resolveCategoryWhenImport(
                "FO_BUD", paraModule, description, libraryId, libraryUniqueId
        );

        assertEquals(showClassification, result.getClassification());
        ArgumentCaptor<ModelCategoryForm> categoryCaptor = ArgumentCaptor.forClass(ModelCategoryForm.class);
        Mockito.verify(modelCategoryFormService).save(categoryCaptor.capture());
        ModelCategoryForm savedCategory = categoryCaptor.getValue();
        assertEquals(GlobalConst.DEFAULT_OTHER_PLATFORM_CATEGORY, savedCategory.getCategoryName());
        assertEquals(GlobalConst.DEFAULT_OTHER_PLATFORM_ENGINE, savedCategory.getEnginePath());
        assertEquals(showClassification, savedCategory.getShowPath());
        assertEquals(libraryId, savedCategory.getLibraryId());
        assertEquals(libraryUniqueId, savedCategory.getLibraryUniqueId());
        assertEquals(platformCategory.getCategoryId(), savedCategory.getParentId());
    }
}
