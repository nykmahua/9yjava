package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.scenario.entity.form.EditGlobalComponentPara;
import com.vire.code.scenario.scenario.entity.form.EditPlatTypeComponentPara;
import com.vire.code.scenario.scenario.entity.form.FileOptionPara;
import com.vire.code.scenario.scenario.entity.form.LinkModelLibraryOnEditReq;
import com.vire.code.scenario.scenario.entity.form.ScenarioAddForm;
import com.vire.code.scenario.scenario.entity.form.ScenarioEditForm;
import com.vire.code.scenario.scenario.entity.form.ScenarioSaveAsReq;
import com.vire.code.scenario.scenario.entity.form.ScenarioSearchInGroupForm;
import com.vire.code.scenario.scenario.entity.form.SetStartUpTxtPara;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.vo.ComponentTreeListVo;
import com.vire.code.scenario.scenario.entity.vo.FileTreeVo;
import com.vire.code.scenario.scenario.entity.vo.PlatformTypeDetailVo;
import com.vire.code.scenario.scenario.entity.vo.PlatformTypeVo;
import com.vire.code.scenario.scenario.entity.vo.ScenarioListInfoVo;
import com.vire.code.scenario.scenario.entity.vo.ScenarioVo;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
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
    Boolean deleteByIds(List<Long> ids, Long userId);


    /**
     * 组内的场景列表搜索
     */
    Page<ScenarioListInfoVo> listInGroup(ScenarioSearchInGroupForm req);


    /**
     * 上传想定文件添加想定
     */
    ScenarioVo addByFile(Long groupId, String scenarioName, MultipartFile file, Integer isCase) throws IOException;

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

    /**
     * 查询当前启动文件
     */
    String curStartUpTxt(Long scenarioId);

    /**
     * 设置启动文件
     */
    void setStartUpTxt(SetStartUpTxtPara para);

    String open(Long scenarioId, String startUpFile, String editorServerInstanceId);

    void close(String scenarioEditId);

    /**
     * 平台类型列表
     */
    List<PlatformTypeVo> platformTypes(String scenarioEditId, String spatialDomain, String searchKey);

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

    /**
     * 导出带有多样本文件到工程
     */
    void downloadWithSimpleSet(Long scenarioId, Long designId, HttpServletResponse response);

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

    boolean startSyncingThrowing(Long scenarioId);

    boolean startSyncing(Long scenarioId);

    boolean endSyncing(Long scenarioId);

    void manualSyncRemote(Long scenarioId);

    @Transactional(rollbackFor = Exception.class)
    void syncRemoteScenario(Long scenarioId);

    @Transactional(rollbackFor = Exception.class)
    void syncRemoteScenario(Long scenarioId, String dirPath, String commitHash);
}
