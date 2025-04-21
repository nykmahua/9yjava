package com.vire.code.scenario.scenario.service.impl;

import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.scenario.scenario.entity.form.SetSimParamSettingReq;
import com.vire.code.scenario.scenario.entity.form.SimulationSettingEditForm;
import com.vire.code.scenario.scenario.entity.vo.SimParamSettingVo;
import com.vire.code.scenario.scenario.entity.vo.SimulationSettingVo;
import com.vire.code.scenario.scenario.service.ISimulationSettingService;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 仿真配置表 服务实现类
 * </p>
 *
 * @author lmj@vire.cn
 * @date 2024-08-16 11:01:00
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class SimulationSettingServiceImpl implements ISimulationSettingService {

    /**
     * 废弃接口
     */
    @Override
    public void set(SimulationSettingEditForm settingEditForm) {
        String jsonStr = JacksonUtil.toJsonStr(settingEditForm);
        String res = ScenarioNativeUtil.getInstance().SetScenarioData(ScenarioCacheUtil.getNativeId(settingEditForm.getScenarioEditId()), jsonStr);
        LibResultUtil.validate(res);
    }

    /**
     * 废弃接口
     */
    @Override
    public SimulationSettingVo info(String scenarioEditId) {
        String res = ScenarioNativeUtil.getInstance().GetScenarioData(ScenarioCacheUtil.getNativeId(scenarioEditId));
        return LibResultUtil.handleObject(res, SimulationSettingVo.class);
    }


    @Override
    public SimParamSettingVo getSimParamSetting(String scenarioEditId) {
        String res = ScenarioNativeUtil.getInstance().GetSimParamSetting(ScenarioCacheUtil.getNativeId(scenarioEditId));
        return LibResultUtil.handleObject(res, SimParamSettingVo.class);
    }

    @Override
    public void setSimParamSetting(SetSimParamSettingReq req) {
        String jsonStr = JacksonUtil.toJsonStr(req.getParamList());
        int nativeId = ScenarioCacheUtil.getNativeId(req.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().SetSimParamSetting(nativeId, jsonStr);
        LibResultUtil.validate(res);
    }
}
