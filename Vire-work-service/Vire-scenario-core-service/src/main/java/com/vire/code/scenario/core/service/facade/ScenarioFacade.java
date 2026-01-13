package com.vire.code.scenario.core.service.facade;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioSaveAsForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.Scenario;
import com.vire.code.scenario.core.entity.model.version.Version;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioVO;
import com.vire.code.scenario.core.entity.vo.version.VersionVO;
import com.vire.code.scenario.core.enums.BusinessTypeEnum;
import com.vire.code.scenario.core.service.*;
import com.vire.code.scenario.core.service.AbstractVersionServiceImpl;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;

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

    private final IScenarioPlatformService platformService;

    private final IScenarioEnvironmentalService environmentalService;

    private final IScenarioRoutePlanService routePlanService;

    private final IScenarioAreaPlanService areaPlanService;

    private final IScenarioCommandChainService chainCommandService;

    private final IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService;

    public ScenarioFacade(IScenarioService scenarioService, ScenarioCache scenarioCache, IScenarioPlatformService platformService, IScenarioEnvironmentalService environmentalService, IScenarioRoutePlanService routePlanService, IScenarioAreaPlanService areaPlanService, IScenarioCommandChainService chainCommandService, IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService) {
        this.scenarioService = scenarioService;
        this.scenarioCache = scenarioCache;
        this.platformService = platformService;
        this.environmentalService = environmentalService;
        this.routePlanService = routePlanService;
        this.areaPlanService = areaPlanService;
        this.chainCommandService = chainCommandService;
        this.scenarioSimulationParameterConfigService = scenarioSimulationParameterConfigService;
    }


    @Transactional(rollbackFor = Exception.class)
    public ScenarioInfoVO saveScenario(ScenarioAddForm scenarioAddForm) {
        ScenarioInfoVO scenarioInfoVO = new ScenarioInfoVO();
        scenarioInfoVO.setScenarioName(scenarioAddForm.getScenarioName());
        // 保存想定
        Long businessId = scenarioService.saveScenario(scenarioAddForm);
        // 初始化版本
        Long versionId = initial(businessId, BusinessTypeEnum.SCENARIO.getBusinessType());
        // 更改想定版本
        scenarioService.editUseVersion(businessId,versionId);
        // 添加进缓存
        scenarioCache.setCurrentVersionId(businessId,versionId);

        scenarioInfoVO.setId(businessId);
        return scenarioInfoVO;
    }

    public Map<Long, List<VersionVO>> selectMapByScenarioIdList(List<Long> scenariIdList) {
        LambdaQueryWrapper<Version> queryWrapper = buildLambdaQueryWrapper(scenariIdList, BusinessTypeEnum.SCENARIO.getBusinessType(), null);
        List<Version> list = list(queryWrapper);
        if (CollUtils.isEmpty(list)) {
            return Collections.emptyMap();
        }
        List<VersionVO> versionVOList = BeanUtil.copyToList(list, VersionVO.class);
        return CollUtils.groupBy(versionVOList,VersionVO::getBusinessId);
    }

    @Override
    protected void handler(Long versionId, Long businessId) {
        scenarioService.editUseVersion(businessId,versionId);
    }

    public List<ScenarioVO> selectScenarioVOList(ScenarioSearchForm scenarioSearchForm) {
        List<ScenarioVO> scenarioVOS = scenarioService.selectScenarioVOList(scenarioSearchForm);
        if (CollUtils.isEmpty(scenarioVOS)) {
            return null;
        }
        List<Long> scenarioIdList = CollUtils.mapToList(scenarioVOS, ScenarioVO::getId);
        // 查询想定版本
        Map<Long, List<VersionVO>> versionMap = selectMapByScenarioIdList(scenarioIdList);
        scenarioVOS.forEach(item -> {
            if (versionMap.containsKey(item.getId())) {
                List<VersionVO> versionVOList = versionMap.get(item.getId());
                item.setVersionList(versionVOList);
            }
        });
        return scenarioVOS;
    }

    /**
     * 另存想定
     * @param scenarioSaveAsForm 想定数据
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveAs(ScenarioSaveAsForm scenarioSaveAsForm) {
        Long scenarioId = scenarioSaveAsForm.getScenarioId();
        // 1.保存想定
        Long newScenarioId = scenarioService.copy(scenarioId,scenarioSaveAsForm.getScenarioName());
        // 2.初始化想定版本
        Long versionId = initial(newScenarioId, BusinessTypeEnum.SCENARIO.getBusinessType());
        // 3.保存平台、组件以及属性信息
        platformService.copy(scenarioId,newScenarioId,versionId,null);
        // 4.保存路径规划以及航点
        routePlanService.copy(scenarioId,newScenarioId,versionId,null,null);
        // 5.保存区域规划以及边界点
        areaPlanService.copy(scenarioId,newScenarioId,versionId);
        // 6.保存指挥链以及指挥链平台
        chainCommandService.copy(scenarioId,newScenarioId,versionId);
        // 7.保存环境
        environmentalService.copy(scenarioId,newScenarioId,versionId);
        // 8.保存事件
        scenarioSimulationParameterConfigService.copy(scenarioId,newScenarioId,versionId);
    }

    /**
     * 获取想定想定
     * @param scenarioId 想定 ID
     * @return 想定详细信息
     */
    public ScenarioInfoVO getInfo(Long scenarioId) {
        Scenario scenario = scenarioService.getById(scenarioId);
        return buildScenarioInfoVO(scenario);
    }


    private ScenarioInfoVO buildScenarioInfoVO(Scenario scenario) {
        if (ObjectUtil.isNull(scenario)) {
            return null;
        }
        ScenarioInfoVO scenarioInfoVO = BeanUtil.toBean(scenario, ScenarioInfoVO.class);
        // 查询想定版本
        List<Version> versionList = selectListByBusinessIdAndBusinessType(scenarioInfoVO.getId(),BusinessTypeEnum.SCENARIO.getBusinessType());
        List<VersionVO> versionVOList = BeanUtil.copyToList(versionList, VersionVO.class);
        scenarioInfoVO.setVersions(versionVOList);
        scenarioInfoVO.setStartUpFile(scenario.getStartUpTxt());
        return scenarioInfoVO;
    }
}
