package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioModelLibraryLinkAddForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioModelLibraryLink;
import com.vire.code.scenario.core.mapper.scenario.ScenarioModelLibraryLinkMapper;
import com.vire.code.scenario.core.service.IScenarioModelLibraryLinkService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 想定关联模型库表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-29 10:48:46
 */
@Service
public class ScenarioModelLibraryLinkServiceImpl extends ServiceImpl<ScenarioModelLibraryLinkMapper, ScenarioModelLibraryLink> implements IScenarioModelLibraryLinkService {

    @Override
    public void save(ScenarioModelLibraryLinkAddForm scenarioModelLibraryLinkAddForm) {
        LambdaQueryWrapper<ScenarioModelLibraryLink> queryWrapper = buildLambdaQueryWrapper(scenarioModelLibraryLinkAddForm.getScenarioId());
        ScenarioModelLibraryLink scenarioModelLibraryLink = getOne(queryWrapper);

        ScenarioModelLibraryLink modelLibraryLink = BeanUtil.toBean(scenarioModelLibraryLinkAddForm, ScenarioModelLibraryLink.class);

        if (ObjectUtil.isNull(scenarioModelLibraryLink)) {
            save(modelLibraryLink);
        } else {
            modelLibraryLink.setId(scenarioModelLibraryLink.getId());
            updateById(modelLibraryLink);
        }

    }

    private LambdaQueryWrapper<ScenarioModelLibraryLink> buildLambdaQueryWrapper(Long scenarioId) {
        return Wrappers.lambdaQuery(ScenarioModelLibraryLink.class)
                .eq(ScenarioModelLibraryLink::getScenarioId, scenarioId);
    }
}
