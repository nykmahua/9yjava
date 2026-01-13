package com.vire.code.scenario.core.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.vo.ParameterVO;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentParamAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentParamSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentParam;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformParam;
import com.vire.code.scenario.core.entity.vo.scenario.component.ScenarioPlatformComponentParamVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformComponentParamMapper;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentParamService;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 平台参数表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-06 10:25:08
 */
@Service
public class ScenarioPlatformComponentParamServiceImpl extends ServiceImpl<ScenarioPlatformComponentParamMapper, ScenarioPlatformComponentParam> implements IScenarioPlatformComponentParamService {

    @Resource
    private ScenarioCache scenarioCache;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(List<ParameterVO> parameters, Long componentId, Long scenarioId, Long versionId,Long platformId) {
        List<ScenarioPlatformComponentParam> componentParams = BeanUtil.copyToList(parameters, ScenarioPlatformComponentParam.class);
        if (CollUtils.isEmpty(componentParams)) {
            return;
        }
        componentParams.forEach(item -> {
            item.setComponentId(componentId);
            item.setScenarioId(scenarioId);
            item.setVersionId(versionId);
            item.setPlatformId(platformId);
            item.setIsEdit(CommConstants.NO);
        });
        saveBatch(componentParams);
    }

    @Override
    public List<ScenarioPlatformComponentParamVO> selectList(ScenarioPlatformComponentParamSearchForm scenarioPlatformComponentSearchForm) {
        List<ScenarioPlatformComponentParam> platformComponentParams = selectListByScenarioIdAndPlatformIdAndComponentId(scenarioPlatformComponentSearchForm.getScenarioId(), scenarioPlatformComponentSearchForm.getPlatformId(), scenarioPlatformComponentSearchForm.getComponentId());
        return BeanUtil.copyToList(platformComponentParams,ScenarioPlatformComponentParamVO.class);
    }

    @Override
    public Map<Long, List<ScenarioPlatformComponentParamVO>> selectMapByScenarioIdAndPlatformIdAndComponentId(List<Long> componentIdList, Long scenarioId, Long platformId) {
        LambdaQueryWrapper<ScenarioPlatformComponentParam> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId, componentIdList);
        List<ScenarioPlatformComponentParam> platformComponentParams = list(queryWrapper);
        return platformComponentParams.stream()
                .map(item -> BeanUtil.toBean(item,ScenarioPlatformComponentParamVO.class))
                .collect(Collectors.groupingBy(ScenarioPlatformComponentParamVO::getComponentId));
    }

    @Override
    public Map<Long, Map<Long, List<ScenarioPlatformComponentParamVO>>> selectMapByScenarioIdAndPlatformId(Long scenarioId, List<Long> platformIdList) {
        LambdaQueryWrapper<ScenarioPlatformComponentParam> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformIdList, null);
        queryWrapper.eq(ScenarioPlatformComponentParam::getIsEdit,CommConstants.YES);
        List<ScenarioPlatformComponentParam> platformComponentParams = list(queryWrapper);
        return platformComponentParams.stream()
                .map(item -> BeanUtil.toBean(item,ScenarioPlatformComponentParamVO.class))
                .collect(Collectors.groupingBy(ScenarioPlatformComponentParamVO::getPlatformId,Collectors.groupingBy(ScenarioPlatformComponentParamVO::getComponentId)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ScenarioPlatformComponentParamAddForm scenarioPlatformComponentParamAddForm) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioPlatformComponentParamAddForm.getScenarioId());
        LambdaQueryWrapper<ScenarioPlatformComponentParam> queryWrapper = buildLambdaQueryWrapper(scenarioPlatformComponentParamAddForm.getScenarioId(), scenarioPlatformComponentParamAddForm.getPlatformId(), CollUtils.convert(scenarioPlatformComponentParamAddForm.getComponentId()));
        queryWrapper.eq(ScenarioPlatformComponentParam::getName,scenarioPlatformComponentParamAddForm.getName());
        ScenarioPlatformComponentParam platformComponentParam = getOne(queryWrapper);
        if (ObjectUtil.isNull(platformComponentParam)) {
            platformComponentParam = new ScenarioPlatformComponentParam();
        }
        platformComponentParam.setPlatformId(scenarioPlatformComponentParamAddForm.getPlatformId());
        platformComponentParam.setComponentId(scenarioPlatformComponentParamAddForm.getComponentId());
        platformComponentParam.setScenarioId(scenarioPlatformComponentParamAddForm.getScenarioId());
        platformComponentParam.setValue(scenarioPlatformComponentParamAddForm.getValue());
        platformComponentParam.setUnit(scenarioPlatformComponentParamAddForm.getUnit());
        platformComponentParam.setIsEdit(CommConstants.YES);
        platformComponentParam.setVersionId(versionId);
        saveOrUpdate(platformComponentParam);
    }

    @Override
    public Map<Long, List<ScenarioPlatformComponentParam>> selectMapByScenarioIdAndPlatformId(Long scenarioId, Long platformId) {
        LambdaQueryWrapper<ScenarioPlatformComponentParam> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId, null);
        List<ScenarioPlatformComponentParam> platformComponentParams = list(queryWrapper);
        return CollUtils.groupBy(platformComponentParams, ScenarioPlatformComponentParam::getComponentId);
    }

    @Override
    public void delete(Long scenarioId, Long platformId, Long componentId) {
        LambdaQueryWrapper<ScenarioPlatformComponentParam> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId, CollUtils.convert(componentId));
        remove(queryWrapper);
    }

    private List<ScenarioPlatformComponentParam> selectListByScenarioIdAndPlatformIdAndComponentId(Long scenarioId,Long platformId,Long componentId) {
        LambdaQueryWrapper<ScenarioPlatformComponentParam> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId, CollUtils.convert(componentId));
        return list(queryWrapper);
    }

    private LambdaQueryWrapper<ScenarioPlatformComponentParam> buildLambdaQueryWrapper(Long scenarioId,Long platformId,List<Long> componentIdList) {
        return buildLambdaQueryWrapper(scenarioId,CollUtils.convert(platformId),componentIdList);
    }

    private LambdaQueryWrapper<ScenarioPlatformComponentParam> buildLambdaQueryWrapper(Long scenarioId,List<Long> platformIdList,List<Long> componentIdList) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioPlatformComponentParam.class)
                .eq(ScenarioPlatformComponentParam::getScenarioId,scenarioId)
                .eq(ScenarioPlatformComponentParam::getVersionId,versionId)
                .in(CollUtils.isNotEmpty(platformIdList),ScenarioPlatformComponentParam::getPlatformId,platformIdList)
                .in(CollUtils.isNotEmpty(componentIdList),ScenarioPlatformComponentParam::getComponentId,componentIdList);
    }
}
