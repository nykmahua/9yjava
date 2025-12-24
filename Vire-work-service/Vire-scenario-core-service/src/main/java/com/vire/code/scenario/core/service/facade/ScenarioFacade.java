package com.vire.code.scenario.core.service.facade;

import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioAddForm;
import com.vire.code.scenario.core.enums.VersionBusinessTypeEnum;
import com.vire.code.scenario.core.service.IScenarioService;
import com.vire.code.scenario.core.service.impl.AbstractVersionServiceImpl;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * 想定服务类
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:44:38
 */

@Service
public class ScenarioFacade extends AbstractVersionServiceImpl {

    private final IScenarioService scenarioService;

    private final ScenarioCache scenarioCache;

    public ScenarioFacade(IScenarioService scenarioService, ScenarioCache scenarioCache) {
        this.scenarioService = scenarioService;
        this.scenarioCache = scenarioCache;
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveScenario(ScenarioAddForm scenarioAddForm) {
        // 保存想定
        Long businessId = scenarioService.saveScenario(scenarioAddForm);
        // 初始化版本
        Long versionId = initial(businessId, VersionBusinessTypeEnum.SCENARIO.getBusinessType());
        // 更改想定版本
        scenarioService.editUseVersion(businessId,versionId);
        // 添加进缓存
        scenarioCache.setCurrentVersionId(businessId,versionId);
    }

    @Override
    protected void handler(Long versionId, Long businessId) {
        scenarioService.editUseVersion(businessId,versionId);
    }
}
