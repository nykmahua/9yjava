package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.scenario.core.entity.form.scenario.internal.ScenarioPlatformInternalLinkSaveRequest;
import com.vire.code.scenario.core.entity.model.ScenarioPlatformInternalLink;
import com.vire.code.scenario.core.entity.vo.scenario.internal.ScenarioPlatformInternalLinkInfoVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformInternalLinkMapper;
import com.vire.code.scenario.core.service.IScenarioPlatformInternalLinkService;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import cn.hutool.core.bean.BeanUtil;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 想定平台内部总线表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 18:08:33
 */
@Service
public class ScenarioPlatformInternalLinkServiceImpl extends ServiceImpl<ScenarioPlatformInternalLinkMapper, ScenarioPlatformInternalLink> implements IScenarioPlatformInternalLinkService {

    @Resource
    private ScenarioCache scenarioCache;

    @Override
    public List<ScenarioPlatformInternalLinkInfoVO> getInfo(Long platformId,Long scenarioId) {
        List<ScenarioPlatformInternalLink> platformInternalLinks = selectListByScenarioIdAndPlatformId(scenarioId, platformId);
        return BeanUtil.copyToList(platformInternalLinks,ScenarioPlatformInternalLinkInfoVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ScenarioPlatformInternalLinkSaveRequest request) {
        delete(request.getPlatformId(),request.getScenarioId());

        List<ScenarioPlatformInternalLink> internalLinkList = request.getPlatformInternalLinkSaveInfoList().stream().map(item -> {
            ScenarioPlatformInternalLink internalLink = new ScenarioPlatformInternalLink();
            internalLink.setScenarioId(request.getScenarioId());
            internalLink.setPlatformId(request.getPlatformId());
            internalLink.setComponentId(item.getComponentId());
            internalLink.setComponentName(item.getComponentName());
            internalLink.setLinkComponentId(item.getLinkComponentId());
            internalLink.setLinkComponentName(item.getLinkComponentName());
            return internalLink;
        }).collect(Collectors.toList());
        saveBatch(internalLinkList);
    }
    @Override
    public void delete(Long platformId,Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatformInternalLink> queryWrapper = buildLambdaQueryWrapper(platformId,scenarioId);
        remove(queryWrapper);
    }

    @Override
    public Map<Long, Map<Long, String>> selectMapByScenarioId(Long scenarioId) {
        List<ScenarioPlatformInternalLink> platformInternalLinks = selectListByScenarioId(scenarioId);
        Map<Long, List<ScenarioPlatformInternalLink>> internalLinkMap = CollUtils.groupBy(platformInternalLinks, ScenarioPlatformInternalLink::getPlatformId);

        Map<Long,Map<Long,String>> result = new HashMap<>();
        for (Map.Entry<Long, List<ScenarioPlatformInternalLink>> entry : internalLinkMap.entrySet()) {
            Long key = entry.getKey();
            List<ScenarioPlatformInternalLink> internalLinks = entry.getValue();

            Map<Long,String> internalMap = new HashMap<>();
            for (ScenarioPlatformInternalLink internalLink : internalLinks) {
                internalMap.put(internalLink.getComponentId(),internalLink.getLinkComponentName());
            }
            result.put(key,internalMap);
        }
        return result;
    }

    private List<ScenarioPlatformInternalLink> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatformInternalLink> queryWrapper = buildLambdaQueryWrapper(null, scenarioId);
        return list(queryWrapper);
    }

    private List<ScenarioPlatformInternalLink> selectListByScenarioIdAndPlatformId(Long scenarioId,Long platformId) {
        LambdaQueryWrapper<ScenarioPlatformInternalLink> queryWrapper = buildLambdaQueryWrapper(platformId, scenarioId);
        return list(queryWrapper);
    }

    private LambdaQueryWrapper<ScenarioPlatformInternalLink> buildLambdaQueryWrapper(Long platformId,Long scenarioId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioPlatformInternalLink.class)
                .eq(ObjectUtil.isNotNull(platformId),ScenarioPlatformInternalLink::getPlatformId,platformId)
                .eq(ScenarioPlatformInternalLink::getScenarioId,scenarioId)
                .eq(ScenarioPlatformInternalLink::getVersionId,versionId);
    }
}
