package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.form.SetSimParamSettingReq;
import com.vire.code.scenario.scenario.entity.form.SimulationSettingEditForm;
import com.vire.code.scenario.scenario.entity.vo.SimParamSettingVo;
import com.vire.code.scenario.scenario.entity.vo.SimulationSettingVo;

/**
 * <p>
 * 仿真配置表 服务类
 * </p>
 *
 * @author lmj@vire.cn
 * @date 2024-08-16 11:01:00
 */
public interface ISimulationSettingService {

    void set(SimulationSettingEditForm settingEditForm);

    SimulationSettingVo info(String scenarioEditId);

    SimParamSettingVo getSimParamSetting(String scenarioEditId);

    void setSimParamSetting(SetSimParamSettingReq req);
}
