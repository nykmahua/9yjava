package com.vire.code.scenario.scenario.service;

import com.vire.code.base.entity.vo.PageResult;
import com.vire.code.scenario.scenario.entity.form.SetPluginAutoLoadReq;
import com.vire.code.scenario.scenario.entity.form.UploadPluginResourceReq;
import com.vire.code.scenario.scenario.entity.vo.PluginResourceListVo;

import javax.servlet.http.HttpServletResponse;
import java.nio.file.Path;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/17 17:39
 */
public interface PluginResourceService {
    PageResult<PluginResourceListVo> listAll(String searchKey, Integer current, Integer size);

    void uploadPluginResource(UploadPluginResourceReq req);

    void del(List<Long> id);

    void download(HttpServletResponse response, List<Long> ids, Integer useZip);

    List<PluginResourceListVo> syncLocalPlugin(Path path, List<Long> enablePluginIds, List<Long> disablePluginIds);

    void setPluginAutoLoad(SetPluginAutoLoadReq req);

    List<PluginResourceListVo> getAllEnabledList();

    List<PluginResourceListVo> listByIds(String ids);
}
