package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.RecentAccessAddReq;
import com.vire.code.scenario.scenario.entity.model.RecentAccessScenario;
import com.vire.code.scenario.scenario.entity.vo.RecentAccessScenarioListInfo;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/28 18:27
 */
public interface IRecentAccessScenarioService extends IService<RecentAccessScenario> {

    void addAccess(RecentAccessAddReq req);

    /**
     * 查询指定用户最近的想定访问记录
     * @param userId
     * @return
     */
    List<RecentAccessScenarioListInfo> selectRecentList(Long userId);

    void deleteScenarioAccess(Long userId, List<Long> scenarioIds);

    /**
     * 清除用户最近记录
     * @param userId 操作用户
     */
    void clearRecentAccess(Long userId);

}
