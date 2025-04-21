package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.form.StartWithPluginReq;
import com.vire.code.scenario.scenario.entity.vo.EditorServerInstanceVo;
import org.springframework.cloud.client.ServiceInstance;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/17 13:50
 */
public interface IEditorServerService {

    EditorServerInstanceVo startWithPlugin(StartWithPluginReq req);

    List<EditorServerInstanceVo> listEditors();

    List<EditorServerInstanceVo> listSelfEditors();

    List<ServiceInstance> listSelfEditorsWithInstance();

    void stopDefaultEditorProcess();

    void restartDefaultEditorProcess();
}
