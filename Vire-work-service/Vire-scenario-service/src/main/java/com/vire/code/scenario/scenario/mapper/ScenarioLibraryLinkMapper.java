package com.vire.code.scenario.scenario.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.scenario.scenario.entity.model.ScenarioLibraryLink;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 仿真想定表 Mapper 接口
 * </p>
 *
 * @author vire
 * @date 2024-05-13 08:55:09
 */
@Mapper
public interface ScenarioLibraryLinkMapper extends BaseMapper<ScenarioLibraryLink> {

    default List<ScenarioLibraryLink> getByScenarioId(Long scenarioId) {
        return selectList(Wrappers
                .lambdaQuery(ScenarioLibraryLink.class)
                .eq(ScenarioLibraryLink::getScenarioId, scenarioId)
                .orderByAsc(ScenarioLibraryLink::getLibraryId));
    }

    /**
     * 复制模型库关联
     */
    default void copyLibraryLink(Long oldScenarioId, Long newScenarioId) {
        List<ScenarioLibraryLink> linkList = getByScenarioId(oldScenarioId);
        for (ScenarioLibraryLink link : linkList) {
            link.setLibraryLinkId(null);
            link.setScenarioId(newScenarioId);
            insert(link);
        }
    }
}
