package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.EditPlatformParamPara;
import com.vire.code.scenario.scenario.entity.form.PlatformAddForm;
import com.vire.code.scenario.scenario.entity.form.PlatformListPara;
import com.vire.code.scenario.scenario.entity.model.ScenarioPlatform;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;

import java.util.List;

/**
 * <p>
 * 想定平台表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 10:02:03
 */
public interface IScenarioPlatformService extends IService<ScenarioPlatform> {

    /**
     * 保存平台信息
     * @param data 数据
     */
    void saveScenarioPlatform(PlatformAddForm data);

    /**
     * 查询想定平台列表
     * @param scenarioEditId 想定编辑 ID
     * @param para 数据
     * @return
     */
    List<PlatformVo> selectScenarioPlatformVO(String scenarioEditId, PlatformListPara para);

    /**
     * 编辑平台参数
     * @param editPara
     */
    void editPlatformParams(EditPlatformParamPara editPara) throws Exception;
}