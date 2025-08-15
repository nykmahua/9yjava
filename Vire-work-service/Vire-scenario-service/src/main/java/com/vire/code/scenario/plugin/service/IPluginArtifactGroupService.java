package com.vire.code.scenario.plugin.service;

import com.vire.code.scenario.plugin.entity.form.PluginArtifactGroupCreateRequest;
import com.vire.code.scenario.plugin.entity.form.PluginArtifactGroupModifyRequest;
import com.vire.code.scenario.plugin.entity.model.PluginArtifactGroup;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.plugin.entity.vo.PluginArtifactGroupVo;

import java.util.List;


public interface IPluginArtifactGroupService extends IService<PluginArtifactGroup> {

    List<PluginArtifactGroupVo> getAllGroups();

    long create(PluginArtifactGroupCreateRequest request);

    void modify(long id, PluginArtifactGroupModifyRequest request);

    void remove(long id);

}
