package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.scenario.entity.dto.ScenarioConfig;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.vo.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 仿真想定表 服务类
 * </p>
 *
 * @author vire
 * @date 2024-05-13 08:55:09
 */
public interface IScenarioService extends IService<Scenario> {

    /**
     * 新增想定
     */
    ScenarioVo saveScenario(ScenarioAddForm scenarioAddForm, Long userId);

    /**
     * 修改想定
     */
    Boolean edit(ScenarioEditForm scenarioEditForm, Long userId);

    /**
     * 删除想定
     */
    Boolean deleteByIds(List<Long> ids, Long userId, boolean force);

    /**
     * 删除想定及其关联的回放记录、评估任务
     */
    Boolean deleteWithRelatedData(List<Long> ids, Long userId);


    /**
     * 组内的场景列表搜索
     */
    Page<ScenarioListInfoVo> listInGroup(ScenarioSearchInGroupForm req);


    @Transactional(rollbackFor = Exception.class)
    ScenarioVo addByFile(Long groupId, String scenarioName, MultipartFile file, Integer isCase) throws IOException;

    ScenarioVo addByFile(Long groupId, String scenarioName, MultipartFile file, Integer isCase, String type) throws IOException;

    /**
     * 查询想定信息
     */
    ScenarioVo info(Long scenarioId);

    /**
     * 查询想定启动文件
     */
    List<String> startUpTxtList(Long scenarioId);


    List<FileTreeVo> readAllTxt(String scenarioEditId, String searchKey);


    String getFileContent(String scenarioEditId, String path);

    void setTerrainPath(String scenarioEditId, String geotiffPath);

    String getTerrainPath(String scenarioEditId);

    void clearTerrainPath(String scenarioEditId, String expectedGeotiffPath);

    /**
     * 查询当前启动文件
     */
    String curStartUpTxt(Long scenarioId);

    /**
     * 设置启动文件
     */
    void setStartUpTxt(SetStartUpTxtPara para);

    String open(Long scenarioId, String startUpFile, String editorServerInstanceId);

    void close(String scenarioEditId, Long userId);

    void close(String scenarioEditId);

    /**
     * 平台类型列表
     */
    List<PlatformTypeVo> platformTypes(String scenarioEditId, String spatialDomain, Boolean ignoreWpn, String searchKey);

    List<PlatformTypeVo> platformTypesForLc(String scenarioEditId, String spatialDomain, String searchKey);

    /**
     * 保存想定到文件
     */
    void saveToFile(String scenarioEditId);

    /**
     * 想定是否打开
     */
    boolean isOpen(Long scenarioId);

    /**
     * 心跳
     */
    void heartBeat(String scenarioEditId);

    /**
     * 组件列表
     */
    ComponentTreeListVo componentList(String scenarioEditId, String searchKey);

    /**
     * 组件参数
     */
    JsonNode componentDetail(String scenarioEditId, String componentType, String componentPath);

    void editGlobalComponent(EditGlobalComponentPara para);

    /**
     * 平台类型详情
     */
    PlatformTypeDetailVo getPlatformTypeDetail(String scenarioEditId, String platType);

    void updateFile(String scenarioEditId, Map<String, String> txtData);

    /**
     * 新增、重命名、删除 文件或文件夹
     */
    void changeFile(String scenarioEditId, FileOptionPara para);

    void editPlatTypeComponent(EditPlatTypeComponentPara para);

    /**
     * 逻辑删除数据
     *
     * @param id
     */
    void clear(Long id);

    void recover(Long id);

    void download(Long scenarioId, HttpServletResponse response, String scenarioEditId, String type) throws IOException;

    void downloadBatch(ScenarioBatchDownloadRequest request, OutputStream output);

    /**
     * 导出带有多样本文件到工程
     */
    void downloadWithSimpleSet(Long scenarioId, Long simpleSetId, int[] simpleIndexArray, String fzsc, HttpServletResponse response);

    ScenarioVo saveAs(ScenarioSaveAsReq req);

    /**
     * 想定编辑修改关联的模型库
     */
    void linkModelLibraryOnEdit(LinkModelLibraryOnEditReq req);

    /**
     * 获取指定用户的可见想定ID列表
     *
     * @param userId
     * @return
     */
    List<Long> canViewScenarioIdCollection(Long userId);

    void setScenarioConfig(ScenarioConfigSetRequest request) throws IOException;

    ScenarioConfig getScenarioConfig(Long scenarioId, String scenarioEditId) throws IOException;

    String getSerialNumbersText(List<Long> scenarioIds);

    void activateMulti(String activationCodeFileText);

    ScenarioReadmeGetResp getReadme(Long id) throws IOException;

    void modifyMarkdown(long id, String markdown) throws IOException;

    String createMarkdownImage(long id, String filename, InputStream is) throws IOException;

    void activate(long id, String activationCode);

    void getFileInScenario(Long id, String path, OutputStream os) throws IOException;

    int saveRating(Long id, ScenarioRatingSaveRequest request);

    void terrainUnZip(MultipartFile file, String scenarioEditId, String pointList);

    void importCsv(MultipartFile file, Long groupId, String scenarioName);

    ScenarioVo scenarioMerge(ScenarioMergePara scenarioMergePara);

    void scenarioMerge2(ScenarioMergePara scenarioMergePara);

    void setDataCollectScheme(DataCollectSchemeSetRequest request) throws IOException;

    PlatAndTypeListVo getPlatformAndTypes(Long id, String startupFile);

    /**
     * 新增文件或文件夹
     *
     * @param scenarioCreateFileForm 新增数据
     */
    void createFile(ScenarioCreateFileForm scenarioCreateFileForm) throws IOException;

    /**
     * 查询想定 TAG 统计数据
     *
     * @param scenarioTagStatisticsForm 查询条件
     * @return 统计数据
     */
    ScenarioTagStatisticsVO scenarioTagStatistics(ScenarioTagStatisticsForm scenarioTagStatisticsForm);

    /**
     * 导出 Excel
     *
     * @param scenarioTagStatisticsForm 导出条件
     * @param response                  响应数据
     */
    void exportExcel(ScenarioTagStatisticsForm scenarioTagStatisticsForm, HttpServletResponse response) throws Exception;

    /**
     * 还原
     * @param editRequest 还原数据
     */
    void restore(ScenarioHistoryEditRequest editRequest);

    /**
     * 结束训练时保存任务
     * @param saveForm
     */
    void saveTaskFromSim(ScenarioTaskSaveForm saveForm);

    /**
     * 设置想定封面
     * @param scenarioId
     * @param file
     */
    void setScenarioImage(Long scenarioId, MultipartFile file);

    String uploadImage(MultipartFile file);
}
