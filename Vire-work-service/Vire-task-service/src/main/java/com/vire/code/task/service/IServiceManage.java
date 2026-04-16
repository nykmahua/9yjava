package com.vire.code.task.service;

import com.vire.code.task.controller.ServiceListVo;
import com.vire.code.task.entity.form.RestartDefaultWithPluginReq;
import com.vire.code.task.entity.form.ServiceInstanceControlReq;
import com.vire.code.task.entity.form.StartNewServiceWithPluginReq;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/18 9:32
 */
public interface IServiceManage {
    List<ServiceListVo> list();

    ServiceListVo getEngineStatus();

    void restartDefaultWithPlugin(RestartDefaultWithPluginReq req);

    void stopServiceInstance(ServiceInstanceControlReq req);

    void startServiceInstance(ServiceInstanceControlReq req);

    void startNewServiceWithPlugin(StartNewServiceWithPluginReq req);

    void restartServiceInstance(ServiceInstanceControlReq req);

    void startAll();

    void stopAll();

}
