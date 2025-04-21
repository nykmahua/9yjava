package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.config.ScenarioConfig;
import com.vire.code.scenario.module.entity.convert.IRecentAccessModuleConvert;
import com.vire.code.scenario.module.entity.form.RecentAccessAddReq;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.RecentAccessParaModule;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import com.vire.code.scenario.module.mapper.RecentAccessModuleMapper;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.module.service.IRecentAccessModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/2 17:23
 */
@Service
public class RecentAccessModuleServiceImpl extends ServiceImpl<RecentAccessModuleMapper, RecentAccessParaModule> implements IRecentAccessModuleService {

    @Autowired
    private IParaModuleService paraModuleService;

    @Autowired
    private IRecentAccessModuleConvert recentAccessModuleConvert;

    @Autowired
    private ScenarioConfig scenarioConfig;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAccess(RecentAccessAddReq req) {
        Long moduleId = req.getModuleId();
        List<RecentAccessParaModule> tmpData = list(new LambdaQueryWrapper<RecentAccessParaModule>()
                .eq(RecentAccessParaModule::getModuleId, moduleId));
        // 如果表中存在该场景记录, 则更新访问时间, 否则新增
        if (CollectionUtil.isNotEmpty(tmpData)) {
            RecentAccessParaModule one = tmpData.get(0);
            RecentAccessParaModule update = new RecentAccessParaModule();
            update.setId(one.getId());
            updateById(update);
        } else {
            RecentAccessParaModule recentAccessScenario = recentAccessModuleConvert.toEntity(req);
            save(recentAccessScenario);
        }

        // 删除多余的记录
        baseMapper.deleteExtraAccess(req.getUserId(), scenarioConfig.getRecent().getRetainCount());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAccess(Long userId, List<Long> moduleIds) {
        if (CollectionUtil.isEmpty(moduleIds)) {
            return;
        }
        LambdaQueryWrapper<RecentAccessParaModule> delete = new LambdaQueryWrapper<RecentAccessParaModule>()
                .eq(RecentAccessParaModule::getAccessBy, userId)
                .in(RecentAccessParaModule::getModuleId, moduleIds);
        remove(delete);
    }

    @Override
    public List<ParaModuleVo> selectRecentList(Long currentUserId) {
        List<RecentAccessParaModule> recentList = list(new LambdaQueryWrapper<RecentAccessParaModule>().select(RecentAccessParaModule::getModuleId)
                .eq(RecentAccessParaModule::getAccessBy, currentUserId)
                .orderByDesc(RecentAccessParaModule::getAccessTime));
        if (CollectionUtil.isEmpty(recentList)) {
            return Collections.emptyList();
        }

        List<Long> moduleIdList = recentList.stream().map(RecentAccessParaModule::getModuleId).collect(Collectors.toList());
        List<ParaModule> list = paraModuleService.list(new QueryWrapper<ParaModule>().lambda().in(ParaModule::getId, moduleIdList));

        // 拼装信息
        return paraModuleService.fillInfo(list);
    }

    @Override
    public void clearRecentAccess(Long userId) {
        LambdaQueryWrapper<RecentAccessParaModule> clearQuery = new LambdaQueryWrapper<RecentAccessParaModule>()
                .eq(RecentAccessParaModule::getAccessBy, userId);
        remove(clearQuery);
    }
}
