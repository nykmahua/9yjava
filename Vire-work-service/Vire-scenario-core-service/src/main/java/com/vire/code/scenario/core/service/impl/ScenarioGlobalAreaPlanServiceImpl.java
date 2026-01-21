package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddGridForm;
import com.vire.code.scenario.core.entity.form.scenario.global.area.ScenarioGlobalAreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.global.area.ScenarioGlobalAreaPlanAddGridForm;
import com.vire.code.scenario.core.entity.form.scenario.global.area.ScenarioGlobalAreaPlanEditForm;
import com.vire.code.scenario.core.entity.form.scenario.global.area.ScenarioGlobalAreaPlanSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaBoundaryPoint;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaPlan;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioGlobalAreaBoundaryPoint;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioGlobalAreaPlan;
import com.vire.code.scenario.core.entity.vo.scenario.area.ScenarioAreaPlanVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioGlobalAreaPlanMapper;
import com.vire.code.scenario.core.service.IScenarioAreaPlanService;
import com.vire.code.scenario.core.service.IScenarioGlobalAreaBoundaryPointService;
import com.vire.code.scenario.core.service.IScenarioGlobalAreaPlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 全局区域规划表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@Service
public class ScenarioGlobalAreaPlanServiceImpl extends ServiceImpl<ScenarioGlobalAreaPlanMapper, ScenarioGlobalAreaPlan> implements IScenarioGlobalAreaPlanService {

    @Resource
    private IScenarioAreaPlanService scenarioAreaPlanService;

    @Resource
    private IScenarioGlobalAreaBoundaryPointService scenarioGlobalAreaBoundaryPointService;

    @Override
    public List<ScenarioAreaPlanVO> list(ScenarioGlobalAreaPlanSearchForm scenarioGlobalAreaPlanSearchForm) {
        List<ScenarioGlobalAreaPlan> scenarioGlobalAreaPlans = list();
        Map<Long, List<ScenarioGlobalAreaBoundaryPoint>> areaBoundaryPointMap = scenarioGlobalAreaBoundaryPointService.selectMap();
        List<ScenarioAreaPlan> scenarioAreaPlans = BeanUtil.copyToList(scenarioGlobalAreaPlans, ScenarioAreaPlan.class);
        Map<Long,List<ScenarioAreaBoundaryPoint>> pointMap = new HashMap<>();
        for (Map.Entry<Long, List<ScenarioGlobalAreaBoundaryPoint>> entry : areaBoundaryPointMap.entrySet()) {
            Long key = entry.getKey();
            List<ScenarioGlobalAreaBoundaryPoint> value = entry.getValue();
            List<ScenarioAreaBoundaryPoint> scenarioAreaBoundaryPoints = BeanUtil.copyToList(value, ScenarioAreaBoundaryPoint.class);
            pointMap.put(key,scenarioAreaBoundaryPoints);
        }
        return scenarioAreaPlanService.convertScenarioAreaPlanVO(scenarioAreaPlans,pointMap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ScenarioGlobalAreaPlanAddForm scenarioGlobalAreaPlanAddForm) {
        // 保存全局区域规划
        ScenarioAreaPlanAddForm scenarioAreaPlanAddForm = BeanUtil.toBean(scenarioGlobalAreaPlanAddForm, ScenarioAreaPlanAddForm.class);
        ScenarioAreaPlan areaPlan = scenarioAreaPlanService.convertAreaPlan(scenarioAreaPlanAddForm);
        ScenarioGlobalAreaPlan scenarioGlobalAreaPlan = BeanUtil.toBean(areaPlan, ScenarioGlobalAreaPlan.class);
        save(scenarioGlobalAreaPlan);

        // 保存边界点
        List<ScenarioAreaBoundaryPoint> areaBoundaryPointList = scenarioAreaPlanService.convertAreaBoundaryPoint(scenarioGlobalAreaPlanAddForm.getPointLists(),null,scenarioGlobalAreaPlan.getId(),null);
        if (CollUtil.isNotEmpty(areaBoundaryPointList)) {
            List<ScenarioGlobalAreaBoundaryPoint> scenarioGlobalAreaBoundaryPoints = BeanUtil.copyToList(areaBoundaryPointList, ScenarioGlobalAreaBoundaryPoint.class);
            scenarioGlobalAreaBoundaryPointService.saveBatch(scenarioGlobalAreaBoundaryPoints);
        }
    }

    @Override
    public void saveAreaPlanGrid(ScenarioGlobalAreaPlanAddGridForm zoneAddGridForm) {
        ScenarioAreaPlanAddGridForm scenarioAreaPlanAddGridForm = BeanUtil.toBean(zoneAddGridForm, ScenarioAreaPlanAddGridForm.class);
        ScenarioAreaPlan scenarioAreaPlan = scenarioAreaPlanService.buildAreaPlanGrid(scenarioAreaPlanAddGridForm, null);
        ScenarioGlobalAreaPlan scenarioGlobalAreaPlan = BeanUtil.toBean(scenarioAreaPlan, ScenarioGlobalAreaPlan.class);
        save(scenarioGlobalAreaPlan);
    }

    @Override
    public void update(ScenarioGlobalAreaPlanEditForm areaPlanEditForm) {
        validateExist(areaPlanEditForm.getId());
        ScenarioGlobalAreaPlan scenarioGlobalAreaPlan = BeanUtil.toBean(areaPlanEditForm, ScenarioGlobalAreaPlan.class);
        updateById(scenarioGlobalAreaPlan);

        List<ScenarioAreaBoundaryPoint> points = scenarioAreaPlanService.convertAreaBoundaryPoint(areaPlanEditForm.getPointLists(), null, scenarioGlobalAreaPlan.getId(),null);
        List<ScenarioGlobalAreaBoundaryPoint> scenarioGlobalAreaBoundaryPoints = BeanUtil.copyToList(points, ScenarioGlobalAreaBoundaryPoint.class);
        scenarioGlobalAreaBoundaryPointService.update(scenarioGlobalAreaBoundaryPoints,scenarioGlobalAreaPlan.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        removeById(id);
        scenarioGlobalAreaBoundaryPointService.delete(id);
    }

    private void validateExist(@NotNull(message = "ID不能为空") Long id) {
        ScenarioGlobalAreaPlan scenarioGlobalAreaPlan = getById(id);
        if (ObjectUtil.isNull(scenarioGlobalAreaPlan)) {
            throw new ServiceException("全局区域不存在");
        }
    }
}
