package com.vire.code.scenario.core.service.facade;

import cn.hutool.core.bean.BeanUtil;
import com.vire.code.base.constants.ErrorConstants;
import com.vire.code.base.entity.vo.ModelLibraryVO;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.FeignUtils;
import com.vire.code.base.utils.HTTPUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioAddForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioCommandChain;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponent;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioInfoVO;
import com.vire.code.scenario.core.feign.BehaviorFeign;
import com.vire.code.scenario.core.feign.InnerModelFeign;
import com.vire.code.scenario.core.feign.PlatformTypeFeign;
import com.vire.code.scenario.core.feign.ScenarioCalculationFeign;
import com.vire.code.scenario.core.service.*;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
public class ScenarioAssistant {

    private final IScenarioService scenarioService;

    private final ScenarioCache scenarioCache;

    private final IScenarioGroupService scenarioGroupService;

    private final IScenarioPlatformService platformService;

    private final IScenarioPlatformComponentService scenarioPlatformComponentService;

    private final IScenarioEnvironmentalService environmentalService;

    private final IScenarioRoutePlanService routePlanService;

    private final IScenarioAreaPlanService areaPlanService;

    private final IScenarioCommandChainService commandChainService;

    private final IScenarioTaskAllocationService scenarioTaskAllocationService;

    private final BehaviorFeign behaviorFeign;

    private final InnerModelFeign innerModelFeign;

    private final ScenarioCalculationFeign scenarioCalculationFeign;

    private final IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService;

    private final IScenarioPlatformInternalLinkService scenarioPlatformInternalLinkService;

    private final IScenarioPlatformExternalLinkService scenarioPlatformExternalLinkService;

    private final IScenarioNetworkConfigService scenarioNetworkConfigService;

    private final IGenerateScriptService generateScriptService;

    private final IScenarioPlatformBehaviorService scenarioPlatformBehaviorService;

    private final PlatformTypeFeign platformTypeFeign;

    private final HTTPUtils httpUtils;

    private final ScenarioFacade scenarioFacade;

    @Value("${model_library_name}")
    private String modelLibraryName;

    public ScenarioAssistant(IScenarioService scenarioService, ScenarioCache scenarioCache, IScenarioGroupService scenarioGroupService, IScenarioPlatformService platformService, IScenarioPlatformComponentService scenarioPlatformComponentService, IScenarioEnvironmentalService environmentalService, IScenarioRoutePlanService routePlanService, IScenarioAreaPlanService areaPlanService, IScenarioCommandChainService commandChainService, IScenarioTaskAllocationService scenarioTaskAllocationService, BehaviorFeign behaviorFeign, InnerModelFeign innerModelFeign, ScenarioCalculationFeign scenarioCalculationFeign, IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService, IScenarioPlatformInternalLinkService scenarioPlatformInternalLinkService, IScenarioPlatformExternalLinkService scenarioPlatformExternalLinkService, IScenarioNetworkConfigService scenarioNetworkConfigService, IGenerateScriptService generateScriptService, IScenarioPlatformBehaviorService scenarioPlatformBehaviorService, PlatformTypeFeign platformTypeFeign, HTTPUtils httpUtils, ScenarioFacade scenarioFacade) {
        this.scenarioService = scenarioService;
        this.scenarioCache = scenarioCache;
        this.scenarioGroupService = scenarioGroupService;
        this.platformService = platformService;
        this.scenarioPlatformComponentService = scenarioPlatformComponentService;
        this.environmentalService = environmentalService;
        this.routePlanService = routePlanService;
        this.areaPlanService = areaPlanService;
        this.commandChainService = commandChainService;
        this.scenarioTaskAllocationService = scenarioTaskAllocationService;
        this.behaviorFeign = behaviorFeign;
        this.innerModelFeign = innerModelFeign;
        this.scenarioCalculationFeign = scenarioCalculationFeign;
        this.scenarioSimulationParameterConfigService = scenarioSimulationParameterConfigService;
        this.scenarioPlatformInternalLinkService = scenarioPlatformInternalLinkService;
        this.scenarioPlatformExternalLinkService = scenarioPlatformExternalLinkService;
        this.scenarioNetworkConfigService = scenarioNetworkConfigService;
        this.generateScriptService = generateScriptService;
        this.scenarioPlatformBehaviorService = scenarioPlatformBehaviorService;
        this.platformTypeFeign = platformTypeFeign;
        this.httpUtils = httpUtils;
        this.scenarioFacade = scenarioFacade;
    }

    @Transactional(rollbackFor = Exception.class)
    public ScenarioInfoVO saveCompleteScenario(GenerateScenarioSaveRequest scenarioSaveRequest) throws Exception {
        List<ModelLibraryVO> modelLibraryVOList = FeignUtils.invokeAndGetData(() -> innerModelFeign.selectAllModel(modelLibraryName), ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
        if (CollUtils.isEmpty(modelLibraryVOList)) {
            throw new ServiceException("模型库数据为空");
        }
        // 1.保存想定
        GenerateScenarioSaveRequest.ScenarioModel scenario = scenarioSaveRequest.getScenario();
        ScenarioInfoVO scenarioInfoVO = scenarioFacade.saveScenario(scenario);
        Long scenarioId = scenarioInfoVO.getId();
        Long versionId = scenarioInfoVO.getVersionId();

        // 2.保存平台
        List<GenerateScenarioSaveRequest.PlatformModel> platformList = scenarioSaveRequest.getPlatformList();
        savePlatform(platformList, scenarioId, versionId);

        // 3.保存全局路径规划
        List<GenerateScenarioSaveRequest.RouteModel> routeList = scenarioSaveRequest.getRouteList();
        routePlanService.savePlatformRoutePlan(routeList, null, scenarioId, versionId);

        // 4.保存区域
        List<GenerateScenarioSaveRequest.AreaModel> areaList = scenarioSaveRequest.getAreaList();
        areaPlanService.saveAreaPlan(areaList, scenarioId, versionId);

        // 5.保存环境
        GenerateScenarioSaveRequest.EnvironmentModel environment = scenarioSaveRequest.getEnvironment();
        environmentalService.saveEnvironment(environment, scenarioId, versionId);

        // 6.保存网络
        List<GenerateScenarioSaveRequest.NetworkModel> networkCommList = scenarioSaveRequest.getNetworkCommList();
        Map<String, ScenarioPlatform> platformMap = platformService.selectMapByScenarioId(scenarioId);
//        Map<Long, List<ScenarioPlatformComponent>> platformComponentMap = scenarioPlatformComponentService.selectMapByScenarioId(scenarioId);
//        scenarioNetworkConfigService.saveNetwork(networkCommList, platformMap, platformComponentMap, scenarioId, versionId);

        // 7.保存指挥链
//        List<GenerateScenarioSaveRequest.CommandChainModel> commandChainList = scenarioSaveRequest.getCommandChainList();
//        commandChainService.saveCommandChain(commandChainList, platformMap, scenarioId, versionId);

        // 8.保存外部链接（由于外部链接存在指挥链信息，在保存平台与指挥链后在保存外部链接）
//        Map<String, ScenarioCommandChain> commandChainMap = commandChainService.selectMapByScenario(scenarioId);
//        scenarioPlatformExternalLinkService.savePlatformExternalLink(platformList, platformMap, platformComponentMap, commandChainMap, scenarioId, versionId);

        // 9.保存事件
        GenerateScenarioSaveRequest.EventModel eventModel = scenarioSaveRequest.getEventModel();
        scenarioSimulationParameterConfigService.saveSimulationConfig(eventModel, scenarioId, versionId);

        try {
            generateScriptService.generateScenarioScript(scenarioId);
        } catch (IOException e) {
            throw new ServiceException("生成想定失败");
        }
        return scenarioInfoVO;
    }

    public void savePlatform(List<GenerateScenarioSaveRequest.PlatformModel> platformList, Long scenarioId, Long versionId) throws IOException {
        if (CollUtils.isEmpty(platformList)) {
            return;
        }
        for (GenerateScenarioSaveRequest.PlatformModel platformModel : platformList) {

            ScenarioPlatformAddForm addForm = ScenarioFacade.convertPlatformAddForm(platformModel.getPlatformName(),
                    platformModel.getPlatformTypeName(),
                    platformModel.getCamp(),
                    platformModel.getLatitude(),
                    platformModel.getLongitude(),
                    platformModel.getAltitude(),
                    platformModel.getAltitudeUnit(),
                    platformModel.getAltitudeReference(),
                    platformModel.getHeading(),
                    platformModel.getHeadingUnit(),
                    platformModel.getRoll(),
                    platformModel.getRollUnit(),
                    platformModel.getPitch(),
                    platformModel.getPitchUnit(),
                    null,
                    scenarioId);
            Long platformId = platformService.saveScenarioPlatform(addForm);

            // 保存组件
//            List<GenerateScenarioSaveRequest.PlatformComponentModel> platformComponentList = platformModel.getPlatformComponentList();
//            scenarioPlatformComponentService.savePlatformComponent(platformComponentList, platformId, scenarioId, versionId);
//            Map<String, ScenarioPlatformComponent> platformComponentMap = scenarioPlatformComponentService.selectMapByScenarioIdAndPlatformId(scenarioId, platformId);

            // 保存内部总线
//            List<GenerateScenarioSaveRequest.ComponentInternalLinkModel> componentInternalLinkList = platformModel.getComponentInternalLinkList();
//            scenarioPlatformInternalLinkService.savePlatformInternalLink(componentInternalLinkList, platformComponentMap, platformId, scenarioId, versionId);

            // 保存路径规划
            List<GenerateScenarioSaveRequest.RouteModel> routeList = platformModel.getRouteList();
            routePlanService.savePlatformRoutePlan(routeList, platformId, scenarioId, versionId);

//            // 保存行为
//            List<GenerateScenarioSaveRequest.Behavior> behaviorList = platformModel.getBehaviorList();
//            scenarioTaskAllocationService.saveTaskAllocation(behaviorList,platformId,scenarioId,versionId);
        }
    }

    private void validateModuleNameExist(String platformTypeName, List<String> moduleNameList) {
        if (!moduleNameList.contains(platformTypeName)) {
            throw new ServiceException("模型库中不存在该模型:" + platformTypeName);
        }
    }
}
