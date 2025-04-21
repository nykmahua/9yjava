package com.vire.code.scenario.common.core.type.service;

import cn.hutool.core.collection.CollectionUtil;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.utils.ResultHandleUtil;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 17:48
 */
public abstract class AbstractRecycleTypeService implements RecycleTypeService {

    /**
     * 获取指定userId对应的用户名称
     *
     * @param userIdList
     * @return
     */
    @Override
    public Map<Long, String> getUserName(List<Long> userIdList) {
        if (CollectionUtil.isEmpty(userIdList)) {
            return Collections.emptyMap();
        }

        return ResultHandleUtil.handle(() -> getUserFeign().userNameMap(userIdList), "获取用户信息失败");
    }

    abstract InnerUserFeign getUserFeign();
}
