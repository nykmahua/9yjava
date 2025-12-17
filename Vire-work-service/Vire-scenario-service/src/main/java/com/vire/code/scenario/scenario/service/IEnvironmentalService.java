package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.EnvironmentalCreateRequest;
import com.vire.code.scenario.scenario.entity.form.EnvironmentalModifyRequest;
import com.vire.code.scenario.scenario.entity.form.SetEnvironmentParamReq;
import com.vire.code.scenario.scenario.entity.model.Environmental;
import com.vire.code.scenario.scenario.entity.vo.EnvironmentParamVo;
import com.vire.code.scenario.scenario.entity.vo.EnvironmentalVo;

import java.util.List;

/**
 * <p>
 * 想定环境模型表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:55:54
 */
public interface IEnvironmentalService extends IService<Environmental> {


    /**
     * 保存环境配置参数
     * @param req 请求参数
     */
    void saveEnvironment(SetEnvironmentParamReq req);

    /**
     * 获取环境数据
     * @param scenarioEditId 想定编辑ID
     * @return
     */
    EnvironmentParamVo getEnvironmental(String scenarioEditId);
}