package com.vire.code.scenario.plugin.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.plugin.entity.form.PluginArtifactGroupCreateRequest;
import com.vire.code.scenario.plugin.entity.form.PluginArtifactGroupModifyRequest;
import com.vire.code.scenario.plugin.entity.model.PluginArtifact;
import com.vire.code.scenario.plugin.entity.model.PluginArtifactGroup;
import com.vire.code.scenario.plugin.entity.vo.PluginArtifactGroupVo;
import com.vire.code.scenario.plugin.mapper.PluginArtifactMapper;
import com.vire.code.scenario.plugin.service.IPluginArtifactGroupService;
import com.vire.code.scenario.plugin.mapper.PluginArtifactGroupMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class PluginArtifactGroupServiceImpl extends ServiceImpl<PluginArtifactGroupMapper, PluginArtifactGroup>
        implements IPluginArtifactGroupService {

    @Autowired
    private PluginArtifactMapper pluginArtifactMapper;

    @Override
    public List<PluginArtifactGroupVo> getAllGroups() {
        List<PluginArtifactGroup> eGroups = baseMapper.selectList(Wrappers.emptyWrapper());
        List<PluginArtifactGroupVo> groups = new ArrayList<>();
        for (PluginArtifactGroup eGroup : eGroups) {
            PluginArtifactGroupVo group = new PluginArtifactGroupVo();
            group.setId(eGroup.getId());
            group.setName(eGroup.getName());
            groups.add(group);
        }
        return groups;
    }

    @Override
    public long create(PluginArtifactGroupCreateRequest request) {
        PluginArtifactGroup pluginArtifactGroup = new PluginArtifactGroup();
        pluginArtifactGroup.setName(request.getName());
        baseMapper.insert(pluginArtifactGroup);
        return pluginArtifactGroup.getId();
    }

    @Override
    public void modify(long id, PluginArtifactGroupModifyRequest request) {
        PluginArtifactGroup pluginArtifactGroup = baseMapper.selectById(id);
        if (pluginArtifactGroup == null) {
            throw new ServiceException("插件制品组不存在");
        }
        pluginArtifactGroup.setName(request.getName());
        baseMapper.updateById(pluginArtifactGroup);
    }

    @Override
    public void remove(long id) {
        Integer pluginCount = pluginArtifactMapper.selectCount(Wrappers.<PluginArtifact>lambdaQuery()
                .eq(PluginArtifact::getGroupId, id));
        if (pluginCount > 0) {
            throw new ServiceException("分组下存在插件，无法删除该分组");
        }
        baseMapper.deleteById(id);
    }

}




