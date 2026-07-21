package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkRuleSearchRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkRuleSaveRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkRuleEditRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkRuleDeleteRequest;
import com.vire.code.scenario.scenario.entity.model.ScenarioLinkRule;
import com.vire.code.scenario.scenario.entity.vo.ScenarioLinkRuleVO;
import com.vire.code.scenario.scenario.entity.vo.ScenarioLinkRuleInfoVO;
import com.vire.code.scenario.scenario.mapper.ScenarioLinkRuleMapper;
import com.vire.code.scenario.scenario.service.IScenarioLinkRuleService;
import com.vire.code.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.base.utils.PageConvertUtil;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 链路规则表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-20 19:50:38
 */
@Service
public class ScenarioLinkRuleServiceImpl extends ServiceImpl<ScenarioLinkRuleMapper, ScenarioLinkRule> implements IScenarioLinkRuleService {

    @Override
    public Page<ScenarioLinkRuleVO> selectPage(Page<ScenarioLinkRule> page,ScenarioLinkRuleSearchRequest searchRequest) {
        LambdaQueryWrapper<ScenarioLinkRule> queryWrapper = Wrappers.<ScenarioLinkRule>lambdaQuery();
        Page<ScenarioLinkRule> scenarioLinkRulePage = page(page,queryWrapper);
        return PageConvertUtil.convert(scenarioLinkRulePage,ScenarioLinkRuleVO.class);
    }

    @Override
    public List<ScenarioLinkRuleVO> list(ScenarioLinkRuleSearchRequest searchRequest) {
        LambdaQueryWrapper<ScenarioLinkRule> queryWrapper = Wrappers.<ScenarioLinkRule>lambdaQuery();
        List<ScenarioLinkRule> scenarioLinkRuleList = list(queryWrapper);
        return BeanUtil.copyToList(scenarioLinkRuleList,ScenarioLinkRuleVO.class);
    }

    @Override
    public ScenarioLinkRuleInfoVO getInfo(Long id) {
        ScenarioLinkRule scenarioLinkRule = validateExist(id);
        return BeanUtil.toBean(scenarioLinkRule,ScenarioLinkRuleInfoVO.class);
    }

    @Override
    public Long create(ScenarioLinkRuleSaveRequest request) {
        ScenarioLinkRule scenarioLinkRule = BeanUtil.toBean(request,ScenarioLinkRule.class);
        save(scenarioLinkRule);
        return scenarioLinkRule.getId();
    }

    @Override
    public void update(ScenarioLinkRuleEditRequest request) {
        validateExist(request.getId());
        ScenarioLinkRule scenarioLinkRule = BeanUtil.toBean(request,ScenarioLinkRule.class);
        updateById(scenarioLinkRule);
    }

    private void validateNameExist(String name,Long id) {
        LambdaQueryWrapper<ScenarioLinkRule> queryWrapper = Wrappers.lambdaQuery(ScenarioLinkRule.class);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("链路规则表名称已存在");
        }
    }

    private ScenarioLinkRule validateExist(Long id) {
        ScenarioLinkRule scenarioLinkRule = getById(id);
        if (ObjectUtil.isNull(scenarioLinkRule)) {
            throw new ServiceException("链路规则表不存在");
        }
        return scenarioLinkRule;
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public void deleteBatch(ScenarioLinkRuleDeleteRequest request) {
        List<Long> idList = request.getIdList();
        removeByIds(idList);
    }

}
