package com.vire.code.scenario.core.mapper.scenario;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 想定平台表 Mapper 接口
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 10:02:03
 */
public interface ScenarioPlatformMapper extends BaseMapper<ScenarioPlatform> {

    /**
     * 查询未分配路径规划的平台
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     * @return
     */
    List<ScenarioPlatform> selectNotAllocatedRoutePlanPlatform(@Param(value = "scenarioId") Long scenarioId, @Param(value = "versionId") Long versionId);
}
