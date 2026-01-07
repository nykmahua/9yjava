package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.scenario.task.*;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioTaskAllocation;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.task.ScenarioTaskAllocationInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.task.ScenarioTaskAllocationVO;
import com.vire.code.scenario.core.feign.BehaviorFeign;
import com.vire.code.scenario.core.feign.vo.Behavior;
import com.vire.code.scenario.core.mapper.scenario.ScenarioTaskAllocationMapper;
import com.vire.code.scenario.core.service.IScenarioPlatformService;
import com.vire.code.scenario.core.service.IScenarioTaskAllocationService;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.FeignUtils;
import com.vire.code.scenario.core.utils.NumberUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


/**
 * <p>
 * 想定任务分配表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-30 11:37:48
 */
@Service
public class ScenarioTaskAllocationServiceImpl extends ServiceImpl<ScenarioTaskAllocationMapper, ScenarioTaskAllocation> implements IScenarioTaskAllocationService {

    @Resource
    private ScenarioCache scenarioCache;

    @Resource
    private IScenarioPlatformService scenarioPlatformService;

    @Resource
    private BehaviorFeign behaviorFeign;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ScenarioTaskAllocationAddForm scenarioTaskAllocationAddForm) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioTaskAllocationAddForm.getScenarioId());
        List<Long> platformIdList = scenarioTaskAllocationAddForm.getPlatformIdList();
        List<ScenarioTaskAllocation> saveList = new ArrayList<>();
        ScenarioTaskAllocation scenarioTaskAllocation;
        for (Long platformId : platformIdList) {
            scenarioTaskAllocation = BeanUtil.toBean(scenarioTaskAllocationAddForm, ScenarioTaskAllocation.class);
            scenarioTaskAllocation.setPlatformId(platformId);
            scenarioTaskAllocation.setVersionId(versionId);
            saveList.add(scenarioTaskAllocation);
        }
        saveBatch(saveList);
    }

    @Override
    public Map<String, List<ScenarioTaskAllocationVO>> selectList(ScenarioTaskAllocationSearchForm scenarioTaskAllocationSearchForm) {
        List<ScenarioTaskAllocation> scenarioTaskAllocations = selectListByScenarioId(scenarioTaskAllocationSearchForm.getScenarioId());
        if (CollUtils.isEmpty(scenarioTaskAllocations)) {
            return Collections.emptyMap();
        }

        // 调用行为服务获取行为 map
        List<Long> behaviorIdList = CollUtils.mapToList(scenarioTaskAllocations, ScenarioTaskAllocation::getBehaviorId);
        Result<Map<Long, Behavior>> result = behaviorFeign.selectMapByIdList(behaviorIdList);
        FeignUtils.validateSuccess(result,"行为服务调用失败");
        Map<Long, Behavior> behaviorMap = result.getData();

        Map<String, List<ScenarioTaskAllocationVO>> resultMap = new HashMap<>();
        Map<Long, List<ScenarioTaskAllocation>> taskAllocationMap = CollUtils.groupBy(scenarioTaskAllocations, ScenarioTaskAllocation::getPlatformId);
        Set<Long> platformIdSet = taskAllocationMap.keySet();
        Map<Long, ScenarioPlatform> platformMap = scenarioPlatformService.selectMapByScenarioIdAndPlatformId(scenarioTaskAllocationSearchForm.getScenarioId(), CollUtils.newArrayList(platformIdSet));
        for (Map.Entry<Long, List<ScenarioTaskAllocation>> entry : taskAllocationMap.entrySet()) {
            Long key = entry.getKey();
            List<ScenarioTaskAllocation> taskAllocations = entry.getValue();
            if (!platformMap.containsKey(key)) {
                continue;
            }
            ScenarioPlatform scenarioPlatform = platformMap.get(key);
            List<ScenarioTaskAllocationVO> taskAllocationVOS = taskAllocations.stream().map(item -> {
                ScenarioTaskAllocationVO taskAllocationVO = new ScenarioTaskAllocationVO();
                taskAllocationVO.setEndTime(NumberUtils.processDecimalScaleFive(item.getEndTime()));
                taskAllocationVO.setPlatformName(scenarioPlatform.getPlatformName());
                taskAllocationVO.setStartTime(NumberUtils.processDecimalScaleFive(item.getStartTime()));
                taskAllocationVO.setBehaviorId(item.getBehaviorId());
                taskAllocationVO.setPlatformId(item.getPlatformId());
                taskAllocationVO.setId(item.getId());

                if (behaviorMap.containsKey(item.getBehaviorId())) {
                    taskAllocationVO.setProcessorName(behaviorMap.get(item.getBehaviorId()).getName());
                }
                return taskAllocationVO;
            }).collect(Collectors.toList());

            resultMap.put(scenarioPlatform.getPlatformName(),taskAllocationVOS);
        }
        return resultMap;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ScenarioTaskAllocationEditForm scenarioTaskAllocationEditForm) {
        ScenarioTaskAllocation scenarioTaskAllocation = BeanUtil.toBean(scenarioTaskAllocationEditForm, ScenarioTaskAllocation.class);
        updateById(scenarioTaskAllocation);

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(ScenarioTaskAllocationDeleteForm scenarioTaskAllocationDeleteForm) {
        LambdaQueryWrapper<ScenarioTaskAllocation> queryWrapper = buildLambdaQueryWrapper(scenarioTaskAllocationDeleteForm.getScenarioId(),scenarioTaskAllocationDeleteForm.getPlatformIdList(),scenarioTaskAllocationDeleteForm.getBehaviorId());
        queryWrapper.in(ScenarioTaskAllocation::getPlatformId,scenarioTaskAllocationDeleteForm.getPlatformIdList());
        remove(queryWrapper);
    }

    @Override
    public ScenarioTaskAllocationInfoVO getInfo(ScenarioTaskAllocationInfoForm scenarioTaskAllocationInfoForm) {
        LambdaQueryWrapper<ScenarioTaskAllocation> queryWrapper = buildLambdaQueryWrapper(scenarioTaskAllocationInfoForm.getScenarioId(), CollUtils.convert(scenarioTaskAllocationInfoForm.getPlatformId()), scenarioTaskAllocationInfoForm.getBehaviorId());
        ScenarioTaskAllocation scenarioTaskAllocation = getOne(queryWrapper);
        ScenarioTaskAllocationInfoVO taskAllocationInfoVO = BeanUtil.toBean(scenarioTaskAllocation, ScenarioTaskAllocationInfoVO.class);

        Result<Behavior> result = behaviorFeign.getInfo(taskAllocationInfoVO.getBehaviorId());
        FeignUtils.validateSuccess(result,"行为服务调用失败");
        Behavior behavior = result.getData();

        ScenarioPlatformInfoVO scenarioPlatformInfoVO = scenarioPlatformService.getScenarioPlatformInfoVO(scenarioTaskAllocationInfoForm.getScenarioId(), scenarioTaskAllocationInfoForm.getPlatformId());
        taskAllocationInfoVO.setPlatName(scenarioPlatformInfoVO.getPlatformName());
        taskAllocationInfoVO.setProcessorName(behavior.getName());
        return taskAllocationInfoVO;
    }

    @Override
    public List<ScenarioTaskAllocation> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioTaskAllocation> queryWrapper = buildLambdaQueryWrapper(scenarioId,null,null);
        return list(queryWrapper);
    }

    private LambdaQueryWrapper<ScenarioTaskAllocation> buildLambdaQueryWrapper(Long scenarioId,List<Long> platformIdList,Long behaviorId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioTaskAllocation.class)
                .eq(ScenarioTaskAllocation::getScenarioId,scenarioId)
                .eq(ScenarioTaskAllocation::getVersionId,versionId)
                .in(CollUtils.isNotEmpty(platformIdList),ScenarioTaskAllocation::getPlatformId,platformIdList)
                .eq(ObjectUtil.isNotNull(behaviorId),ScenarioTaskAllocation::getBehaviorId,behaviorId);
    }
}
