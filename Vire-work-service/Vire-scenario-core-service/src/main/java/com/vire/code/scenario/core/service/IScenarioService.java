package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.scenario.*;
import com.vire.code.scenario.core.entity.model.scenario.Scenario;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioComponentVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioPlatformTypeVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 仿真想定表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:01:08
 */
public interface IScenarioService extends IService<Scenario> {


    /**
     * 获取想定列表
     * @param scenarioSearchForm 想定查询数据
     * @return
     */
    List<ScenarioVO> selectScenarioVOList(ScenarioSearchForm scenarioSearchForm);

    /**
     * 保存想定
     * @param scenarioAddForm 想定添加数据
     */
    Long saveScenario(ScenarioAddForm scenarioAddForm);

    /**
     * 编辑想定
     * @param scenarioEditForm 想定编辑数据
     */
    void editScenario(ScenarioEditForm scenarioEditForm);

    /**
     * 删除想定
     * @param scenarioId 想定 ID
     */
    void deleteScenario(Long scenarioId);

    /**
     * 更改当前想定使用版本
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void editUseVersion(Long scenarioId,Long versionId);

    /**
     * 获取当前想定使用版本ID
     * @param scenarioId 想定ID
     * @return 版本 ID
     */
    Long getUseVersion(Long scenarioId);

    /**
     * copy 想定
     * @param scenarioId 想定
     */
    Long copy(Long scenarioId,String scenarioName);

    /**
     * 获取平台类型
     * @param scenarioGeneralSearchForm 查询数据
     * @return 平台类型数据
     */
    List<ScenarioPlatformTypeVO> getPlatformTypes(ScenarioGeneralSearchForm scenarioGeneralSearchForm);

    /**
     * 获取组件列表
     * @param scenarioGeneralSearchForm 查询数据
     * @return
     */
    Map<String, List<ScenarioComponentVO>> getComponentList(ScenarioGeneralSearchForm scenarioGeneralSearchForm);

    /**
     * 更改文件 ID
     * @param scenarioId 想定 id
     * @param fileId 文件 Id
     * @param startUpFile 启动文件
     */
    void updateScenario(Long scenarioId,Long fileId,String startUpFile);

    /**
     * 下载想定
     * @param scenarioId 想定 ID
     * @param response 响应
     */
    void download(Long scenarioId, HttpServletResponse response) throws IOException;

    /**
     * 打开想定
     * @param scenarioOpenForm 打开想定
     */
    void open(ScenarioOpenForm scenarioOpenForm);

    /**
     * 校验想定名称是否重复
     * @param scenarioName 想定名称
     */
    void validateNameExist(String scenarioName);
}