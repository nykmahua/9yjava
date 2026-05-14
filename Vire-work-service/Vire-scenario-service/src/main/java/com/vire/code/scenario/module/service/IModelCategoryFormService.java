package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.form.ModelCategoryAddForm;
import com.vire.code.scenario.module.entity.form.ModelCategoryVisibilityForm;
import com.vire.code.scenario.module.entity.form.ModelTreeForm;
import com.vire.code.scenario.module.entity.model.ModelCategoryForm;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.vo.ModelCategoryFormTreeVo;
import com.vire.code.scenario.module.entity.vo.ModelCategoryFormVo;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author vire
 * @date 2024-03-21 16:07:07
 */
public interface IModelCategoryFormService extends IService<ModelCategoryForm> {

    ModelCategoryForm topCategory(Long libraryId);

    List<ModelCategoryFormTreeVo> modelTree(ModelTreeForm modelTreeForm);

    Map<String, Object> categoryMap();

    boolean isKeyword(String moduleName);

    ModelCategoryForm findIntegrationCategory(String integrationClassification, Long libraryId);

    List<ModelCategoryFormTreeVo> modelCategoryTree(ModelTreeForm modelTreeForm);

    List<ParaModuleVo> getModelsByLastCategory(Long categoryId);

    List<ModelCategoryFormVo> findByParentId(Long parentId);

    List<ModelCategoryFormVo> findAllModelType(Long libraryId);

    String getEngineClassification(String showClassification, Long libraryId);

    String getShowClassification(String engineClassification, Long libraryId);

    ModelCategoryForm getClassificationByEngineClassification(String engineClassification, Long libraryId);

    ModelCategoryForm getClassificationByShowPath(String showPath, Long libraryId);

    Map<String, String> showToEngineMap(Set<String> showClassificationSet, Long libraryId);

    Map<String, String> engineToShowMap(Set<String> engineClassificationSet, Long libraryId);

    Map<String, ModelCategoryForm> engineToShowMapNew2(Set<String> engineClassificationSet, Long libraryId);

    void initModelCategory(Long libraryId, String libraryUniqueId);

    void saveModelCategoryList(List<ModelCategoryForm> categoryList);

    Set<String> saveSystemCategory(Map<String, Object> categoryMap, Long libraryId, String libraryUniqueId);

    Set<String> saveSystemCategoryWhenImport(Map<String, Object> categoryMap, Long libraryId, String libraryUniqueId);

    ModelCategoryForm findCategory(Long libraryId, String showClassification, String engineClassification, Long currentLevel);

    void add(ModelCategoryAddForm addForm);

    void delete(Long id);

    void update(Long id, String categoryName);

    void changeVisibility(ModelCategoryVisibilityForm form);

    List<ModelCategoryFormTreeVo> modelTreeCountry(ModelTreeForm modelTreeForm);

    /**
     * 删除模型库数据
     * @param uniqueId 模型库唯一 ID
     */
    void deleteByLibraryUniqueId(String uniqueId);
}
