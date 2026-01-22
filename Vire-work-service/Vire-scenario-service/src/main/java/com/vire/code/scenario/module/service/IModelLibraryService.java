package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.excel.LibraryModelInfoImport;
import com.vire.code.scenario.module.entity.form.*;
import com.vire.code.scenario.module.entity.form.para.ParaSaveModelLibrary;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.entity.model.ModelLibraryCommit;
import com.vire.code.scenario.module.entity.vo.AntennaPatternVO;
import com.vire.code.scenario.module.entity.vo.CategoryModelCount;
import com.vire.code.scenario.module.entity.vo.ModelLibraryVersionAggVo;
import com.vire.code.scenario.module.entity.vo.ModelLibraryVo;
import com.vire.code.scenario.scenario.entity.dto.ModelLibraryConfig;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;


public interface IModelLibraryService extends IService<ModelLibrary> {

    void forLock(Long libraryId, Runnable task);

    <T> T forLock(Long libraryId, Supplier<T> task);

    ModelLibrary checkLibrary(Long libraryId);

    void importByFile(Long library, MultipartFile file, MultipartFile infoFile) throws Exception;

    List<LibraryModelInfoImport> dealPlatformCategoryInfoAndDescriptionInModelLibraryDir(String modelLibraryDir, Long libraryId, String libraryUniqueId, Long startCommitId, Long previewId);

    List<LibraryModelInfoImport> dealPlatformCategoryInfoAndDescriptionInModelLibraryDirWhenImport(String modelLibraryDir, Long libraryId, String libraryUniqueId, Long startCommitId);

    List<String> dealPlatformCategoryInfoAndDescriptionInModelLibraryDirWhenExport(String modelLibraryDir, Long libraryId, List<Long> modelIds);

    void supplementaryInfo(MultipartFile file) throws Exception;

    /**
     * 导出模型信息
     */
    void exportModelInfo(HttpServletResponse response);

    ModelLibrary save(ParaSaveModelLibrary addModelLibrary);

    void manualSyncRemote(Long libraryId);

    ModelLibraryVersionAggVo versionHistory(Long libraryId);

    ModelLibraryVersionAggVo versionHistoryOfModel(Long libraryId, Long modelId);

    void releaseVersion(ReleaseVersionAddForm addForm);

    void resetVersion(ResetVersionAddForm addForm);

    void rollbackOfModel(ModelRollbackRequest request);

    void copy(CopyAddForm addForm);

    void del(Long id, Long userId);

    ModelLibraryCommit lastCommit(String libraryUniqueId);

    Long lastCommitId(String libraryUniqueId);

    /**
     * 恢复一个模型库
     *
     * @param id
     */
    void recover(Long id);


    ModelLibraryVo info(Long libraryId);

    void downloadLibrary(Long id, boolean encrypt, HttpServletResponse response);

    void syncLocalToVcsServer(Long libraryId);

    void syncLocalToVcsServer(Long libraryId, String commitMsg);

    void syncLocalToVcsServer(Long libraryId, Long commitId, String commitMsg);

    ModelLibraryCommit addCommit(String libraryUniqueId, String msg);

    String getModuleLibraryLocalPath(Long libraryId);

    void pullIntegrationModelCategory(Long libraryId);

    void clearIntegrationModel(Long libraryId);

    void clearIntegrationModelDir(Long libraryId);

    boolean startSyncing(Long libraryId);

    boolean endSyncing(Long libraryId);

    /**
     * 同步远程的模型库
     *
     * @param libraryId
     */
    void syncRemoteLibrary(Long libraryId) throws ExecutionException, InterruptedException;

    List<ModelLibraryVo> listAll();

    List<ModelLibraryVo> listWithVersion();

    ModelLibraryConfig getConfig(Long libraryId);

    void setConfig(Long libraryId, ModelLibraryConfig config);

    List<CategoryModelCount> getCategoryModelCount(Long libraryId, String parentCategory);

    /**
     * 保存天线方向图
     * @param antennaPatternAddForm 天线方向图数据
     */
    void saveAntennaPattern(AntennaPatternAddForm antennaPatternAddForm) throws IOException;

    /**
     * 获取天线方向图
     * @param platformType 平台类型
     * @param componentName 组件名称
     * @return 天线方向图
     */
    AntennaPatternVO getAntennaPattern(Long libraryId,String platformType, String componentName) throws IOException;
}
