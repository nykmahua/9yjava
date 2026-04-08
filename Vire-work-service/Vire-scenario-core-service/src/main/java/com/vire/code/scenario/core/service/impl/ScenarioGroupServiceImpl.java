package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.scenario.group.ScenarioGroupAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.group.ScenarioGroupEditForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.group.ScenarioGroupSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioGroup;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.group.ScenarioGroupVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioGroupMapper;
import com.vire.code.scenario.core.service.IScenarioGroupService;
import com.vire.code.base.utils.StrUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 * 想定组服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-09 11:49:15
 */
@Service
public class ScenarioGroupServiceImpl extends ServiceImpl<ScenarioGroupMapper, ScenarioGroup> implements IScenarioGroupService {

    public static final String COMMON_SCENARIO_NAME = "我的项目";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ScenarioGroupVO> selectList(ScenarioGroupSearchForm scenarioGroupSearchForm) {
        Long userId = LoginUtil.currentUserId();
        initialCurrentUserScenarioGroup(userId);
        LambdaQueryWrapper<ScenarioGroup> queryWrapper = buildLambdaQueryWrapper(null, scenarioGroupSearchForm.getIsCaseLibrary(), userId);
        List<ScenarioGroup> list = list(queryWrapper);
        return BeanUtil.copyToList(list, ScenarioGroupVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ScenarioGroupAddForm scenarioGroupAddForm) {
        Long userId = LoginUtil.currentUserId();
        validateNameExist(scenarioGroupAddForm.getScenarioGroupName(),scenarioGroupAddForm.getIsCaseLibrary(),userId,null);
        ScenarioGroup scenarioGroup = BeanUtil.toBean(scenarioGroupAddForm, ScenarioGroup.class);
        save(scenarioGroup);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ScenarioGroupEditForm scenarioGroupEditForm) {
        Long userId = LoginUtil.currentUserId();
        validateNameExist(scenarioGroupEditForm.getScenarioGroupName(),scenarioGroupEditForm.getIsCaseLibrary(),userId,scenarioGroupEditForm.getId());
        ScenarioGroup scenarioGroup = BeanUtil.toBean(scenarioGroupEditForm, ScenarioGroup.class);
        updateById(scenarioGroup);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public Long getDefaultGroup(Long userId) {
        LambdaQueryWrapper<ScenarioGroup> queryWrapper = Wrappers.lambdaQuery(ScenarioGroup.class)
                .eq(ScenarioGroup::getCreatedBy, userId)
                .eq(ScenarioGroup::getScenarioGroupName,"我的项目");
        ScenarioGroup scenarioGroup = getOne(queryWrapper);

        if (ObjectUtil.isNotNull(scenarioGroup)) {
            return scenarioGroup.getId();
        }
        return initialCurrentUserScenarioGroup(userId);
    }

    private Long initialCurrentUserScenarioGroup(Long userId) {
        LambdaQueryWrapper<ScenarioGroup> queryWrapper = buildLambdaQueryWrapper(COMMON_SCENARIO_NAME, CommConstants.IS_CASE_NO, userId);
        if (count(queryWrapper) > 0) {
            return 0L;
        }
        ScenarioGroup scenarioGroup = new ScenarioGroup();
        scenarioGroup.setScenarioGroupName(COMMON_SCENARIO_NAME);
        scenarioGroup.setCreatedBy(userId.toString());
        scenarioGroup.setIsCaseLibrary(CommConstants.IS_CASE_NO);
        save(scenarioGroup);
        return scenarioGroup.getId();
    }


    private void validateNameExist(String scenarioGroupName,Integer isCaseLibrary, Long userId, Long scenarioGroupId) {
        LambdaQueryWrapper<ScenarioGroup> queryWrapper = buildLambdaQueryWrapper(scenarioGroupName, isCaseLibrary, userId);
        queryWrapper.ne(ScenarioGroup::getId,scenarioGroupId);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("想定组名称已存在");
        }
    }

    private LambdaQueryWrapper<ScenarioGroup> buildLambdaQueryWrapper(String scenarioGroupName,Integer isCaseLibrary,Long userId) {
        return Wrappers.lambdaQuery(ScenarioGroup.class)
                .eq(StrUtils.isNotBlank(scenarioGroupName),ScenarioGroup::getScenarioGroupName,scenarioGroupName)
                .eq(ObjectUtil.isNotNull(isCaseLibrary),ScenarioGroup::getIsCaseLibrary,isCaseLibrary)
                .eq(ScenarioGroup::getCreatedBy,userId);
    }

}
