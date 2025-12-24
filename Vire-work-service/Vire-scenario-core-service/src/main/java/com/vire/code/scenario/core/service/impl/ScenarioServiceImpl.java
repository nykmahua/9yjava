package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioEditForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.Scenario;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioMapper;
import com.vire.code.scenario.core.service.IScenarioService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 仿真想定表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:01:08
 */
@Service
public class ScenarioServiceImpl extends ServiceImpl<ScenarioMapper, Scenario> implements IScenarioService {

    @Override
    public List<ScenarioVO> selectScenarioVOList(ScenarioSearchForm scenarioSearchForm) {
        List<Scenario> scenarioList = selectListByGroupIdAndIsCase(scenarioSearchForm.getGroupId(), scenarioSearchForm.getIsCase());
        return BeanUtil.copyToList(scenarioList,ScenarioVO.class);
    }


    @Override
    public Long saveScenario(ScenarioAddForm scenarioAddForm) {
        validateNameExist(scenarioAddForm.getScenarioName(),scenarioAddForm.getIsCase(),null);
        Scenario scenario = BeanUtil.toBean(scenarioAddForm, Scenario.class);
        save(scenario);
        return scenario.getId();
    }

    @Override
    public void editScenario(ScenarioEditForm scenarioEditForm) {
        validateNameExist(scenarioEditForm.getScenarioName(),scenarioEditForm.getIsCase(),scenarioEditForm.getId());
        Scenario scenario = BeanUtil.toBean(scenarioEditForm, Scenario.class);
        updateById(scenario);
    }

    @Override
    public void deleteScenario(Long scenarioId) {
        removeById(scenarioId);
    }

    @Override
    public void editUseVersion(Long scenarioId, Long versionId) {
        LambdaUpdateWrapper<Scenario> updateWrapper = Wrappers.lambdaUpdate(Scenario.class)
                .eq(Scenario::getId, scenarioId)
                .set(Scenario::getVersionId, versionId);
        update(updateWrapper);
    }

    @Override
    public Long getUseVersion(Long scenarioId) {
        Scenario scenario = validateExist(scenarioId);
        if (ObjectUtil.isNull(scenario.getVersionId())) {
            throw new ServiceException("想定版本不存在");
        }
        return scenario.getVersionId();
    }

    private List<Scenario> selectListByGroupIdAndIsCase(Long groupId,Integer isCase) {
        LambdaQueryWrapper<Scenario> queryWrapper = buildLambdaQueryWrapper(groupId, isCase);
        return list(queryWrapper);
    }

    private Scenario validateExist(Long scenarioId) {
        Scenario scenario = getById(scenarioId);
        if (Objects.isNull(scenario)) {
            throw new ServiceException("想定不存在");
        }
        return scenario;
    }


    private void validateNameExist(String scenarioName,Integer isCase,Long scenarioId) {

    }

    private LambdaQueryWrapper<Scenario> buildLambdaQueryWrapper(Long groupId,Integer isCase) {
        return  Wrappers.lambdaQuery(Scenario.class)
                .eq(Scenario::getGroupId, groupId)
                .eq(Scenario::getIsCase, isCase);
    }
}
