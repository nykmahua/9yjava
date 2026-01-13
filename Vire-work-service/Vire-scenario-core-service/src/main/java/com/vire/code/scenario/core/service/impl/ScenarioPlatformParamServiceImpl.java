package com.vire.code.scenario.core.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.vo.ParameterVO;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformParamAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformParamEditForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformParamSearchForm;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformParamVO;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformParam;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformParamMapper;
import com.vire.code.scenario.core.service.IScenarioPlatformParamService;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.StrUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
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
public class ScenarioPlatformParamServiceImpl extends ServiceImpl<ScenarioPlatformParamMapper, ScenarioPlatformParam> implements IScenarioPlatformParamService {

    @Resource
    private ScenarioCache scenarioCache;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBatch(List<ParameterVO> parameters, Long platformId,Long scenarioId,Long versionId) {
        List<ScenarioPlatformParam> platformParams = BeanUtil.copyToList(parameters, ScenarioPlatformParam.class);
        platformParams.forEach(item -> {
            item.setScenarioId(scenarioId);
            item.setVersionId(versionId);
            item.setPlatformId(platformId);
            item.setIsEdit(CommConstants.NO);
        });
        saveBatch(platformParams);
    }

    @Override
    public List<ScenarioPlatformParamVO> selectList(ScenarioPlatformParamSearchForm scenarioPlatformParamSearchForm) {
        List<ScenarioPlatformParam> platformParamList = selectListByScenarioIdAndPlatformId(scenarioPlatformParamSearchForm.getScenarioId(), scenarioPlatformParamSearchForm.getPlatformId());
        return BeanUtil.copyToList(platformParamList, ScenarioPlatformParamVO.class);
    }

    @Override
    public Map<Long, List<ScenarioPlatformParamVO>> selectMapByScenarioIdAndPlatformId(Long scenarioId, List<Long> platformIdList,String isEdit) {
        LambdaQueryWrapper<ScenarioPlatformParam> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformIdList);
        queryWrapper.eq(StrUtils.isNotBlank(isEdit),ScenarioPlatformParam::getIsEdit,isEdit);
        List<ScenarioPlatformParam> platformParamList = list(queryWrapper);
        return platformParamList.stream()
                .map(item -> BeanUtil.toBean(item, ScenarioPlatformParamVO.class))
                .collect(Collectors.groupingBy(ScenarioPlatformParamVO::getPlatformId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ScenarioPlatformParamAddForm scenarioPlatformParamAddForm) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioPlatformParamAddForm.getScenarioId());
        LambdaQueryWrapper<ScenarioPlatformParam> queryWrapper = buildLambdaQueryWrapper(scenarioPlatformParamAddForm.getScenarioId(), CollUtils.convert(scenarioPlatformParamAddForm.getPlatformId()));
        queryWrapper.eq(ScenarioPlatformParam::getName,scenarioPlatformParamAddForm.getName());
        ScenarioPlatformParam platformParam = getOne(queryWrapper);
        if (ObjectUtil.isNull(platformParam)) {
            platformParam = new ScenarioPlatformParam();
        }
        platformParam.setIsEdit(CommConstants.YES);
        platformParam.setValue(scenarioPlatformParamAddForm.getValue());
        platformParam.setUnit(scenarioPlatformParamAddForm.getUnit());
        platformParam.setVersionId(versionId);
        saveOrUpdate(platformParam);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(Long scenarioId, Long newScenarioId, Long versionId, Long oldPlatformId, Long newPlatformId) {
        LambdaQueryWrapper<ScenarioPlatformParam> queryWrapper = buildLambdaQueryWrapper(scenarioId, CollUtils.convert(oldPlatformId));
        List<ScenarioPlatformParam> platformParamList = list(queryWrapper);
        platformParamList.forEach(item -> {
            item.reset();
            item.setScenarioId(newScenarioId);
            item.setPlatformId(newPlatformId);
            item.setVersionId(versionId);
        });
        saveBatch(platformParamList);
    }

    private List<ScenarioPlatformParam> selectListByScenarioIdAndPlatformId(Long scenarioId,Long platformId) {
        LambdaQueryWrapper<ScenarioPlatformParam> queryWrapper = buildLambdaQueryWrapper(scenarioId, CollUtils.convert(platformId));
        return list(queryWrapper);
    }

    private LambdaQueryWrapper<ScenarioPlatformParam> buildLambdaQueryWrapper(Long scenarioId,List<Long> platformIdList) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioPlatformParam.class)
                .eq(ScenarioPlatformParam::getScenarioId,scenarioId)
                .eq(ScenarioPlatformParam::getVersionId,versionId)
                .in(CollUtils.isNotEmpty(platformIdList),ScenarioPlatformParam::getPlatformId,platformIdList);
    }
}
