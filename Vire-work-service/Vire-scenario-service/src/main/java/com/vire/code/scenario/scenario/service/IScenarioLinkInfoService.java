package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkInfoSearchRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkInfoSaveRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkInfoEditRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkInfoDeleteRequest;
import com.vire.code.scenario.scenario.entity.model.ScenarioLinkInfo;
import com.vire.code.scenario.scenario.entity.vo.ScenarioLinkInfoVO;
import com.vire.code.scenario.scenario.entity.vo.ScenarioLinkInfoInfoVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * <p>
 * 想定-链路设置表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-20 15:18:48
 */
public interface IScenarioLinkInfoService extends IService<ScenarioLinkInfo> {


    void update(String scenarioEditId, ScenarioLinkInfoEditRequest request);

    ScenarioLinkInfoVO getInfoFromScenario(Long scenarioId, String scenarioEditId);
}