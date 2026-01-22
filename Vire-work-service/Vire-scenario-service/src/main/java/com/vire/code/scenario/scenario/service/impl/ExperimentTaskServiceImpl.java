package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.feign.TaskFeignClient;
import com.vire.code.base.feign.entity.para.SimpleSetTaskAddForm;
import com.vire.code.base.utils.XResult;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.convert.IExperimentTaskConvert;
import com.vire.code.scenario.scenario.entity.convert.IExperimentTaskDesignConvert;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskDesignCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskModifyRequest;
import com.vire.code.scenario.scenario.entity.model.ExperimentDesign;
import com.vire.code.scenario.scenario.entity.model.ExperimentTask;
import com.vire.code.scenario.scenario.entity.model.ExperimentTaskDesign;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.vo.ExperimentSimpleSetVo;
import com.vire.code.scenario.scenario.entity.vo.ExperimentTaskDesignVo;
import com.vire.code.scenario.scenario.entity.vo.ExperimentTaskVo;
import com.vire.code.scenario.scenario.mapper.ExperimentDesignMapper;
import com.vire.code.scenario.scenario.mapper.ExperimentTaskDesignMapper;
import com.vire.code.scenario.scenario.mapper.ExperimentTaskMapper;
import com.vire.code.scenario.scenario.mapper.ScenarioMapper;
import com.vire.code.scenario.scenario.service.IExperimentSimpleSetService;
import com.vire.code.scenario.scenario.service.IExperimentTaskService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 想定实验任务服务实现类
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-01-20 10:59:18
 */
@Service
public class ExperimentTaskServiceImpl extends ServiceImpl<ExperimentTaskMapper, ExperimentTask> implements IExperimentTaskService {

    @Autowired
    private IExperimentTaskConvert experimentTaskConvert;

    @Autowired
    private IExperimentTaskDesignConvert experimentTaskDesignConvert;

    @Autowired
    private ExperimentTaskDesignMapper experimentTaskDesignMapper;

    @Autowired
    private IExperimentSimpleSetService experimentSimpleSetService;

    @Autowired
    private TaskFeignClient taskFeignClient;

    @Autowired
    private ScenarioMapper scenarioMapper;

    @Autowired
    private ExperimentDesignMapper expDesignMapper;

    @Override
    public List<ExperimentTaskVo> getList() {
        LambdaQueryWrapper<ExperimentTask> query = Wrappers.lambdaQuery();

        List<ExperimentTask> experimentTaskList = baseMapper.selectList(query);
        List<ExperimentTaskVo> experimentTaskVoList = experimentTaskList.stream()
                .map(e -> experimentTaskConvert.toVo(e))
                .collect(Collectors.toList());

        return experimentTaskVoList;
    }

    @Override
    public ExperimentTaskVo getById(Long id) {
        ExperimentTask experimentTask = baseMapper.selectById(id);
        if (experimentTask == null) {
            throw new ServiceException("想定实验任务不存在");
        }
        ExperimentTaskVo experimentTaskVo = experimentTaskConvert.toVo(experimentTask);

        LambdaQueryWrapper<ExperimentTaskDesign> query = Wrappers.<ExperimentTaskDesign>lambdaQuery()
                .eq(ExperimentTaskDesign::getTaskId, experimentTask.getId());
        List<ExperimentTaskDesign> taskDesigns = experimentTaskDesignMapper.selectList(query);
        if (CollectionUtils.isEmpty(taskDesigns)) {
            return experimentTaskVo;
        }

        List<Long> allSimTaskIds = new ArrayList<>();

        Set<Long> scenarioIds = new HashSet<>();
        Set<Long> expDesignIds = new HashSet<>();
        for (ExperimentTaskDesign taskDesign : taskDesigns) {
            Long scenarioId = taskDesign.getScenarioId();
            if (scenarioId != null) {
                scenarioIds.add(scenarioId);
            }
            Long expDesignId = taskDesign.getExpDesignId();
            if (expDesignId != null) {
                expDesignIds.add(taskDesign.getExpDesignId());
            }

            List<Long> simTaskIds = taskDesign.getSimTaskIds();
            if (CollectionUtils.isNotEmpty(simTaskIds)) {
                allSimTaskIds.addAll(simTaskIds);
            }
        }

        Map<Long, String> scenarioNameMap = getScenarioNameMap(scenarioIds);
        Map<Long, String> expDesignNameMap = getExpDesignNameMap(expDesignIds);

        List<ExperimentTaskDesignVo> taskDesignVoList = taskDesigns.stream()
                .map(e -> {
                    ExperimentTaskDesignVo vo = experimentTaskDesignConvert.toVo(e);
                    vo.setScenarioName(scenarioNameMap.get(vo.getScenarioId()));
                    vo.setExpDesignName(expDesignNameMap.get(vo.getExpDesignId()));
                    return vo;
                })
                .collect(Collectors.toList());
        experimentTaskVo.setDesigns(taskDesignVoList);
        experimentTaskVo.setSimTaskIds(allSimTaskIds);

        return experimentTaskVo;
    }

    private Map<Long, String> getExpDesignNameMap(Set<Long> ids) {
        Map<Long, String> expDesignNameMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(ids)) {
            List<ExperimentDesign> expDesigns = expDesignMapper.selectList(Wrappers.<ExperimentDesign>lambdaQuery()
                    .select(ExperimentDesign::getId, ExperimentDesign::getName)
                    .in(ExperimentDesign::getId, ids)
            );
            for (ExperimentDesign expDesign : expDesigns) {
                expDesignNameMap.put(expDesign.getId(), expDesign.getName());
            }
        }
        return expDesignNameMap;
    }

    private Map<Long, String> getScenarioNameMap(Set<Long> ids) {
        Map<Long, String> scenarioNameMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(ids)) {
            List<Scenario> scenarios = scenarioMapper.selectList(Wrappers.<Scenario>lambdaQuery()
                    .select(Scenario::getId, Scenario::getScenarioName)
                    .in(Scenario::getId, ids)
            );
            for (Scenario scenario : scenarios) {
                scenarioNameMap.put(scenario.getId(), scenario.getScenarioName());
            }
        }
        return scenarioNameMap;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long create(ExperimentTaskCreateRequest request) {
        ExperimentTask experimentTask = experimentTaskConvert.toEntity(request);
        baseMapper.insert(experimentTask);

        List<ExperimentTaskDesignCreateRequest> designs = request.getDesigns();
        if (CollectionUtils.isEmpty(designs)) {
            return experimentTask.getId();
        }

        for (ExperimentTaskDesignCreateRequest design : designs) {
            createDesign(experimentTask.getId(), design);
        }

        return experimentTask.getId();
    }

    @Override
    public Long createDesign(Long id, ExperimentTaskDesignCreateRequest request) {
        ExperimentTaskDesign design = experimentTaskDesignConvert.toEntity(request);
        design.setTaskId(id);
        experimentTaskDesignMapper.insert(design);
        return design.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void modify(Long id, ExperimentTaskModifyRequest request) {
        requireExists(id);
        ExperimentTask experimentTask = experimentTaskConvert.toEntity(request);
        experimentTask.setId(id);
        baseMapper.updateById(experimentTask);

        experimentTaskDesignMapper.delete(
                Wrappers.<ExperimentTaskDesign>lambdaQuery()
                        .eq(ExperimentTaskDesign::getTaskId, id)
        );

        List<ExperimentTaskDesignCreateRequest> designs = request.getDesigns();
        if (CollectionUtils.isEmpty(designs)) {
            return;
        }

        for (ExperimentTaskDesignCreateRequest design : designs) {
            createDesign(experimentTask.getId(), design);
        }
    }

    private void requireExists(Long id) {
        LambdaQueryWrapper<ExperimentTask> query = Wrappers.<ExperimentTask>lambdaQuery()
                .eq(ExperimentTask::getId, id);
        Integer count = baseMapper.selectCount(query);
        if (count == 0) {
            throw new ServiceException("想定实验任务不存在");
        }
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public void removeDesign(Long id) {
        experimentTaskDesignMapper.deleteById(id);
    }

    @Override
    public void run(Long id) {
        LambdaQueryWrapper<ExperimentTaskDesign> query = Wrappers.<ExperimentTaskDesign>lambdaQuery()
                .eq(ExperimentTaskDesign::getTaskId, id);
        List<ExperimentTaskDesign> designs = experimentTaskDesignMapper.selectList(query);
        if (CollectionUtils.isEmpty(designs)) {
            return;
        }

        for (ExperimentTaskDesign design : designs) {
            Long expDesignId = design.getExpDesignId();
            Long scenarioId = design.getScenarioId();

            ExperimentSimpleSetVo simpleSet = experimentSimpleSetService.getLatestSimpleSetByDesignId(expDesignId);

            SimpleSetTaskAddForm form = new SimpleSetTaskAddForm();
            form.setScenarioId(scenarioId);
            form.setSimpleSetId(simpleSet.getId());
            form.setNodeIds(design.getNodeIds());

            int dataSize = NumberUtils.toInt(simpleSet.getDataSize());
            int[] indexes = new int[dataSize];
            for (int i = 0; i < dataSize; i++) {
                indexes[i] = i;
            }
            form.setSimpleIndexes(indexes);

            List<Long> simTaskIds = XResult.unwrap(() -> taskFeignClient.runDesignTask(form), "仿真任务创建失败");
            design.setSimTaskIds(simTaskIds);
            experimentTaskDesignMapper.updateById(design);
        }
    }

}
