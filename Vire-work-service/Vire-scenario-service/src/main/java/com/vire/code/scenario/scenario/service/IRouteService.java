package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.form.RouteEditForm;
import com.vire.code.scenario.scenario.entity.form.AssignRoutePara;
import com.vire.code.scenario.scenario.entity.form.DeDistributeRoutePara;
import com.vire.code.scenario.scenario.entity.form.RouteAddForm;
import com.vire.code.scenario.scenario.entity.vo.RouteVo;

import java.util.List;

/**
 * <p>
 * 路线表 服务类
 * </p>
 *
 * @author vire
 * @date 2024-05-11 09:52:09
 */
public interface IRouteService {

	/**
	 * 新增、修改路线
	 */
	void  saveRoute(RouteAddForm routeAddForm);

    void editRoute(RouteEditForm editForm);

    /**
	 * 分配路径
	 */
	void assignRoute(AssignRoutePara assignRoutePara);

	List<RouteVo> getRouteInfo(String scenarioEditId);

	/**
	 * 删除全局路径
	 */
	void deleteRoute(String scenarioEditId, String routeName);

	/**
	 * 删除平台路径
	 */
    void deletePlatformRoute(String scenarioEditId, String platformName);

    /**
	 * 取消分配
	 */
    void deDistribute(DeDistributeRoutePara para);
}
