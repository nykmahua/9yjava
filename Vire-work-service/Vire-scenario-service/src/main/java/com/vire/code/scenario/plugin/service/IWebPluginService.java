package com.vire.code.scenario.plugin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.plugin.entity.form.WebPluginUploadRequest;
import com.vire.code.scenario.plugin.entity.model.WebPlugin;
import com.vire.code.scenario.plugin.entity.vo.WebPluginVO;

import java.util.List;

/**
 * 网页插件服务。
 */
public interface IWebPluginService extends IService<WebPlugin> {

    List<WebPluginVO> listAll();

    List<WebPluginVO> listEnabled();

    WebPluginVO upload(WebPluginUploadRequest request);

    void enable(Long id);

    void updateVisible(Long id, Integer visible);

    void delete(Long id);

    String getContent(Long id);
}
