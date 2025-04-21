package com.vire.code.scenario.common.core.type.service;

import java.util.List;
import java.util.Map;

/**
 * 定义回收类型对应的执行service
 * @author luohuanran@vire.cn
 * @date 2024/10/10 11:27
 */
public interface RecycleTypeService {

    int getType();

    /**
     * 搜索名称包含keyword的来源记录
     * @param keyword
     * @return
     */
    Map<Long, String> searchSourceName(String keyword);

    /**
     * 获取指定sourceId对应的名称
     * @param sourceIdList
     * @return
     */
    Map<Long, String> getSourceName(List<Long> sourceIdList);

    /**
     * 获取指定userId对应的用户名称
     * @param userIdList
     * @return
     */
    Map<Long, String> getUserName(List<Long> userIdList);

    void clear(Long sourceId);

    void recover(Long sourceId);

    default void completeAfterRecover(List<Long> sourceIds) {

    }

}
