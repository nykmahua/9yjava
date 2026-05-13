package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.scenario.module.entity.dto.ComponentInfo;
import com.vire.code.scenario.module.entity.excel.LibraryModelInfoImport;
import com.vire.code.scenario.module.entity.form.*;
import com.vire.code.scenario.module.entity.form.para.ParaModuleAddForm;
import com.vire.code.scenario.module.entity.form.para.ParaModuleInfoEditForm;
import com.vire.code.scenario.module.entity.model.ModelCategoryForm;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.vo.*;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleInfoAggregationVo;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import com.vire.code.scenario.scenario.entity.dto.ModelLibraryConfig;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * @author vire
 * @create 2021-10-09 09:30:08
 * @describe 参数模型信息服务类
 */
public interface IParaModuleService extends IService<ParaModule> {

    ParaModuleInfoAggregationVo getParaModuleById(Long id, Long userId);

    BehaviorVo behaviorDetail(Long behaviorMapId);

    void savePara(String randomId, ParaModuleInfoEditForm paraModuleEditForm, Long userId);

    ParaModule checkParaModule(Long platformModelId);

    boolean checkDuplicate(String moduleName, String type, Long libraryId, Long moduleId);

    Long addPara(ParaModuleAddForm addForm, Long userId);

    Long saveModelBaseInfo(ParaModuleInfoEditForm paraModuleEditForm, Long userId);

    Boolean delete(Long id, Long userId);

    Long copy(Long id, Long userId, String newName) throws IOException;

    List<UsedPlatformVo> getUsedPlatforms(Long modelId);

    void exportModels(HttpServletResponse response, ExportModelReq req);

    void exportPlatformType(HttpServletResponse response, Long id);

    ModelParseAggVo parseModels(List<MultipartFile> files);

    void importModels(ModelImportAggVo aggVo);

    List<UsedPlatformVo> findUsedPlatforms(String componentName, String componentType, Long libraryId, boolean isNative);

    ResultPage<ParaModuleVo> modelList(ParaModuleListForm linkForm) throws InterruptedException;

    List<ParaModule> findPlatformsWithSameSourceFile(String sourceFile, Long libraryId);

    void deleteModels(Long libraryId, List<ParaModule> models);

    void deleteIntegrationNativeInModelLibraryLocalDir(Long libraryId, List<ModelCategoryForm> integrationCategories);

    List<ParaModuleVo> fillInfo(List<ParaModule> paraModules);

    void dealDisplay(ParaModuleJsonVo vo, Long libraryId);

    ModelArchiveImportResponse importModelArchive(Long libraryId, Path path);

    Consumer<ComponentInfo> consumerComponentInfoWhenUpload(Set<String> keys, Long libraryId, String libraryUniqueId, String libraryDir,
                                                            Map<String, LibraryModelInfoImport> descriptionMap, String authorName);

    void dealModelFromModelLibrary(String jsonFilePath, Long libraryId, String libraryUniqueId, String libraryDir, List<LibraryModelInfoImport> descriptionList);

    String addLiteratureWithModel(ParaModule paraModule, ModelLiteratureAddForm addForm);

    void addModelLiteratureLink(ParaModule paraModule, ModelLiteratureLinkAddForm addForm);

    /**
     * 获取模型相关的文献列表
     *
     * @param id
     * @return
     */
    List<ModelLiteratureMapVo> relatedLiteratures(Long id);

    void removeModelLiteratureLink(ParaModule paraModule, ModelLiteratureRemoveLinkForm removeForm);

    ModelFileTreeGetResponse getFileTree(Long libraryId);

    String getFileContent(ModelFileContentGetRequest request);

    void modifyFileContent(ModelFileContentModifyRequest request) throws IOException;

    String getEntryFile(Long id);

    String getEntryFileByName(String libraryName, String name);

    JsonNode getDefinitions(ModelFileDefinitionLocationGetRequest request) throws IOException;

    void setParamConfig(Long libraryId, ModelLibraryConfig.ParamConfig.Param param);

    void setMultiConfig(Long libraryId, List<ModelLibraryConfig.ParamConfig.Param> params);

    void restoreParamConfig(ModelConfigRestoreRequest request);

    List<ModelLibraryConfig.ParamConfig.Param> getParamConfigByType(Long libraryId, String type);

    /**
     * 查询模型根据模型库ID
     *
     * @param libraryId 模型库 ID
     * @return 模型
     */
    List<ParaModule> selectListByLibraryId(Long libraryId);

    /**
     * 删除数据
     * @param uniqueId 模型库ID
     */
    void deleteByLibraryUniqueId(String uniqueId);
}
