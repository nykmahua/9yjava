package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkRuleSearchRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkRuleSaveRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkRuleEditRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkRuleDeleteRequest;
import com.vire.code.scenario.scenario.entity.model.ScenarioLinkRule;
import com.vire.code.scenario.scenario.entity.vo.ScenarioLinkRuleVO;
import com.vire.code.scenario.scenario.entity.vo.ScenarioLinkRuleInfoVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * <p>
 * 链路规则表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-20 19:50:38
 */
public interface IScenarioLinkRuleService extends IService<ScenarioLinkRule> {

    Page<ScenarioLinkRuleVO> selectPage(Page<ScenarioLinkRule> page,ScenarioLinkRuleSearchRequest searchRequest);

    List<ScenarioLinkRuleVO> list(ScenarioLinkRuleSearchRequest searchRequest);

    ScenarioLinkRuleInfoVO getInfo(Long id);

    Long create(ScenarioLinkRuleSaveRequest request);

    void update(ScenarioLinkRuleEditRequest request);

    void delete(Long id);

    void deleteBatch(ScenarioLinkRuleDeleteRequest request);

}