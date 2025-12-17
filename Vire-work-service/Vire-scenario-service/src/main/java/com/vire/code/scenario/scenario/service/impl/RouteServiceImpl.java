package com.vire.code.scenario.scenario.service.impl;

import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.scenario.scenario.entity.form.RouteEditForm;
import com.vire.code.scenario.scenario.entity.form.AssignRoutePara;
import com.vire.code.scenario.scenario.entity.form.DeDistributeRoutePara;
import com.vire.code.scenario.scenario.entity.form.RouteAddForm;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;
import com.vire.code.scenario.scenario.entity.vo.RouteVo;
import com.vire.code.scenario.scenario.service.IRoutePlanService;
import com.vire.code.scenario.scenario.service.IRouteService;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 路线表 服务实现类
 * </p>
 *
 * @author vire
 * @date 2024-05-11 09:52:09
 */
@Service
@Slf4j
public class RouteServiceImpl implements IRouteService {

    @Resource
    private IRoutePlanService routePlanService;

    @Override
    public void saveRoute(RouteAddForm routeAddForm) {
        routePlanService.saveRoutePlan(routeAddForm);

//        String jsonString = JacksonUtil.toJsonStr(routeAddForm);
//        String result = ScenarioNativeUtil.getInstance().AddRoute(ScenarioCacheUtil.getNativeId(routeAddForm.getScenarioEditId()), jsonString);
//        LibResultUtil.validate(result);
    }


    /**
     * 修改路径
     */
    @Override
    public void editRoute(RouteEditForm editForm) {
        routePlanService.editRoutePlan(editForm);
//        int nativeId = ScenarioCacheUtil.getNativeId(editForm.getScenarioEditId());
//
//        String jsonString = JacksonUtil.toJsonStr(editForm);
//        String result = ScenarioNativeUtil.getInstance().EditRoute(nativeId, jsonString);
//        LibResultUtil.validate(result);
    }

    @Override
    public void assignRoute(AssignRoutePara assignRoutePara) {
//        int scenarioId = Math.toIntExact(assignRoutePara.getScenarioId());
//        String route = ScenarioNativeUtil.getInstance().AsignRoute(scenarioId, assignRoutePara.getRouteName(), assignRoutePara.getPlatformName());
//        LibResultUtil.validate(route);
//
//        ScenarioNativeUtil.getInstance().SaveScenario(Math.toIntExact(scenarioId));
    }

    @Override
    public List<RouteVo> getRouteInfo(String scenarioEditId) {
        return routePlanService.selectRoutePlan(scenarioEditId);
//        String routeInfo = ScenarioNativeUtil.getInstance().GetRouteInfo(ScenarioCacheUtil.getNativeId(scenarioEditId));
//        List<RouteVo> routeVoList = LibResultUtil.handleList(routeInfo, RouteVo.class);
//        String platforms = ScenarioNativeUtil.getInstance().GetPlatforms(ScenarioCacheUtil.getNativeId(scenarioEditId));
//        List<PlatformVo> platformVoList = LibResultUtil.handleList(platforms, PlatformVo.class)
//                .stream()
//                .filter(p -> p.getRoute() != null)
//                .collect(Collectors.toList());
//        Map<String, PlatformVo> platformVoMap = CommonUtil.toMap(platformVoList, e -> e.getRoute().getRouteName());
//        for (RouteVo routeVo : routeVoList) {
//            PlatformVo platformVo = platformVoMap.get(routeVo.getRouteName());
//            if (platformVo == null) {
//                continue;
//            }
//            routeVo.setPlatformName(platformVo.getName());
//            routeVo.setSide(platformVo.getSide());
//        }
//
//        return routeVoList;
    }

    @Override
    public void deleteRoute(String scenarioEditId, String routeName) {
        String s = ScenarioNativeUtil.getInstance().DeleteRoute(ScenarioCacheUtil.getNativeId(scenarioEditId), routeName);
        LibResultUtil.validate(s);
    }

    @Override
    public void deletePlatformRoute(String scenarioEditId, String platformName) {
        String s = ScenarioNativeUtil.getInstance().DeletePlatRoute(ScenarioCacheUtil.getNativeId(scenarioEditId), platformName);
        LibResultUtil.validate(s);
    }


    @Override
    public void deDistribute(DeDistributeRoutePara para) {
//        ScenarioNativeUtil.getInstance().Dedistribute(Math.toIntExact(para.getScenarioId()), para.getPlatformName(), para.getRouteName());
//        ScenarioNativeUtil.getInstance().SaveScenario(Math.toIntExact(para.getScenarioId()));
    }
}
